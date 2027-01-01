package app.template.extension.zalo.vault;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.TextView;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

import app.template.extension.zalo.ui.ZaloUi;

/**
 * The files on the server ({@link VaultCatalog}): filter by kind and conversation, look at one ({@link VaultPreview}), or
 * tick several and delete them from the server. Message packs are not listed.
 */
final class VaultFiles {
    private final Context context;
    private final boolean dark;
    private final boolean vi;
    /** The bucket, as last listed. */
    private final Supplier<List<VaultEntry>> bucket;
    final Dialog page;
    final LinearLayout chips;
    final ListView list;
    private final TextView chatFilter;
    private final TextView order;
    private final TextView all;
    private final LinearLayout deleteBar;
    private final TextView chosenText;
    final TextView delete;
    final VaultFileRows rows;

    VaultEntry.Kind kind;
    private String owner;
    private boolean oldestFirst;

    /** Opens the list, with {@code kind} and {@code owner} (each may be null) as its filters. */
    static void show(Context context, boolean dark, boolean vi, VaultEntry.Kind kind, String owner, Runnable onClosed) {
        VaultFiles files = new VaultFiles(context, dark, vi, kind, owner, () -> VaultCatalog.entries(context));
        files.page.setOnDismissListener(dialog -> {
            files.rows.closed = true;
            onClosed.run();
        });
        VaultViews.showPage(files.page);
        files.filter();
    }

    VaultFiles(Context context, boolean dark, boolean vi, VaultEntry.Kind kind, String owner,
            Supplier<List<VaultEntry>> bucket) {
        this.context = context;
        this.dark = dark;
        this.vi = vi;
        this.kind = kind;
        this.owner = owner;
        this.bucket = bucket;
        rows = new VaultFileRows(context, dark, vi, this::showChosen,
            this::open);
        page = ZaloUi.page(context, vi ? "Tệp trên S3" : "Files on S3", dark);
        LinearLayout body = VaultViews.replaceBody(page);

        LinearLayout tools = new LinearLayout(context);
        tools.setOrientation(LinearLayout.VERTICAL);
        tools.setBackgroundColor(ZaloUi.surface(context, dark));
        tools.setPadding(px(12), px(8), px(12), px(4));
        HorizontalScrollView scroll = new HorizontalScrollView(context);
        scroll.setHorizontalScrollBarEnabled(false);
        chips = new LinearLayout(context);
        scroll.addView(chips);
        tools.addView(scroll);
        LinearLayout line = new LinearLayout(context);
        line.setGravity(Gravity.CENTER_VERTICAL);
        chatFilter = action();
        chatFilter.setOnClickListener(view -> chooseChat());
        line.addView(chatFilter, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        order = action();
        order.setOnClickListener(view -> {
            oldestFirst = !oldestFirst;
            filter();
        });
        line.addView(order);
        all = action();
        all.setPadding(px(16), 0, 0, 0);
        all.setOnClickListener(view -> {
            rows.toggleAll();
            showChosen();
        });
        line.addView(all);
        tools.addView(line);
        TextView hint = ZVaultSettings.small(context, dark, vi ? "Chạm vào tệp để xem, đánh dấu ô để xoá."
            : "Tap a file to view it, tick the box to delete it.", 12);
        hint.setPadding(0, 0, 0, px(6));
        tools.addView(hint);
        body.addView(tools);

        list = new ListView(context);
        list.setDivider(new ColorDrawable(0));
        list.setDividerHeight(px(6));
        list.setSelector(new ColorDrawable(0));
        list.setClipToPadding(false);
        list.setPadding(px(12), px(10), px(12), px(16));
        list.setAdapter(rows);
        FrameLayout area = new FrameLayout(context);
        area.addView(list);
        TextView empty = ZVaultSettings.small(context, dark, vi ? "Không có tệp nào khớp bộ lọc." : "No file matches the filters.", 14);
        empty.setGravity(Gravity.CENTER);
        area.addView(empty);
        list.setEmptyView(empty);
        body.addView(area, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        deleteBar = new LinearLayout(context);
        deleteBar.setGravity(Gravity.CENTER_VERTICAL);
        deleteBar.setBackgroundColor(ZaloUi.surface(context, dark));
        deleteBar.setPadding(px(16), px(10), px(12), px(10));
        chosenText = VaultViews.text(context, dark, "", 14);
        deleteBar.addView(chosenText, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        delete = VaultDelete.button(context, dark, vi);
        delete.setOnClickListener(view -> VaultDelete.confirm(context, dark, vi, new ArrayList<>(rows.chosen.values()), () -> {
            rows.chosen.clear();
            refresh();
        }));
        deleteBar.addView(delete);
        body.addView(deleteBar);
    }

    private void open(VaultEntry entry) {
        VaultPreview.show(context, entry, rows.visible(), dark, vi, this::refresh);
    }

    private TextView action() {
        TextView text = VaultViews.text(context, dark, "", 14);
        text.setTextColor(ZaloUi.accentColor(dark));
        text.setSingleLine(true);
        text.setEllipsize(TextUtils.TruncateAt.END);
        text.setGravity(Gravity.CENTER_VERTICAL);
        text.setMinHeight(px(44));
        return text;
    }

    // ==================== filters ====================

    private List<VaultEntry> files() {
        List<VaultEntry> out = new ArrayList<>();
        for (VaultEntry entry : bucket.get()) {
            if (entry.kind() != VaultEntry.Kind.MESSAGES) out.add(entry);
        }
        return out;
    }

    /** After a preview or a deletion, which can outlive the page. */
    private void refresh() {
        if (page.isShowing()) filter();
    }

    void filter() {
        List<VaultEntry> visible = new ArrayList<>();
        for (VaultEntry entry : files()) {
            if (kind != null && entry.kind() != kind) continue;
            if (owner != null && !(entry.hasChat() && owner.equals(entry.owner))) continue;
            visible.add(entry);
        }
        Collections.sort(visible, (a, b) -> oldestFirst ? Long.compare(a.time(), b.time()) : Long.compare(b.size, a.size));
        rows.show(visible);
        chips.removeAllViews();
        chip(null, vi ? "Tất cả" : "All", 0);
        String[] names = VaultLabels.kindNames(vi);
        for (VaultEntry.Kind each : VaultEntry.Kind.values()) {
            if (each != VaultEntry.Kind.MESSAGES) chip(each, names[each.ordinal()], VaultCharts.kindColors(dark)[each.ordinal()]);
        }
        String chat = null;
        for (VaultEntry entry : visible) {
            if (owner != null) {
                chat = VaultLabels.chatName(entry, vi);
                break;
            }
        }
        chatFilter.setText((owner == null ? (vi ? "Mọi hội thoại" : "All conversations")
            : chat != null ? chat : ZVaultSettings.displayName(owner, null, vi)) + " ▾");
        order.setText(oldestFirst ? (vi ? "Cũ nhất trước" : "Oldest first") : (vi ? "Lớn nhất trước" : "Largest first"));
        showChosen();
    }

    private void chip(VaultEntry.Kind each, String name, int color) {
        boolean on = each == kind;
        LinearLayout chip = new LinearLayout(context);
        chip.setGravity(Gravity.CENTER_VERTICAL);
        chip.setPadding(px(12), 0, px(12), 0);
        int accent = ZaloUi.accentColor(dark);
        chip.setBackground(ZVaultSettings.rounded(on ? ZVaultSettings.blend(accent, ZaloUi.surface(context, dark), 0.16f)
            : ZaloUi.section(context, dark), 18, context));
        if (color != 0) VaultViews.addDot(chip, color);
        TextView text = VaultViews.text(context, dark, name, 13);
        if (on) VaultViews.bold(text).setTextColor(accent);
        chip.addView(text);
        chip.setSelected(on);
        chip.setOnClickListener(view -> {
            kind = each;
            filter();
        });
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, px(36));
        params.rightMargin = px(6);
        chips.addView(chip, params);
        if (on) chip.post(() -> chip.requestRectangleOnScreen(new Rect(0, 0, chip.getWidth(), chip.getHeight())));
    }

    private void chooseChat() {
        Map<String, String> chats = new LinkedHashMap<>();
        for (VaultEntry entry : files()) {
            if (entry.hasChat()) chats.put(entry.owner, VaultLabels.chatName(entry, vi));
        }
        List<Map.Entry<String, String>> sorted = new ArrayList<>(chats.entrySet());
        Collator collator = Collator.getInstance(new Locale("vi"));
        Collections.sort(sorted, (a, b) -> collator.compare(a.getValue(), b.getValue()));
        PopupMenu menu = new PopupMenu(context, chatFilter);
        menu.getMenu().add(0, 0, 0, vi ? "Mọi hội thoại" : "All conversations");
        for (int index = 0; index < sorted.size(); index++) menu.getMenu().add(0, index + 1, index + 1, sorted.get(index).getValue());
        menu.setOnMenuItemClickListener(item -> {
            owner = item.getItemId() == 0 ? null : sorted.get(item.getItemId() - 1).getKey();
            filter();
            return true;
        });
        menu.show();
    }

    void showChosen() {
        all.setVisibility(rows.isEmpty() ? View.GONE : View.VISIBLE);
        all.setText(rows.allChosen() ? (vi ? "Bỏ chọn" : "Clear") : (vi ? "Chọn hết" : "Select all"));
        deleteBar.setVisibility(rows.chosen.isEmpty() ? View.GONE : View.VISIBLE);
        if (rows.chosen.isEmpty()) return;
        long total = VaultDelete.bytes(bucket.get());
        long bytes = VaultDelete.bytes(rows.chosen.values());
        chosenText.setText(VaultLabels.count(rows.chosen.size(), vi) + " · " + ZVaultSettings.formatSize(bytes) + '\n'
            + (vi ? "Giải phóng " : "Frees ") + (bytes * 100 < total ? "<1" : Math.round(100.0 * bytes / Math.max(1, total))) + (vi ? "% kho" : "% of the vault"));
    }

    private int px(float dp) {
        return ZaloUi.px(context, dp);
    }
}
