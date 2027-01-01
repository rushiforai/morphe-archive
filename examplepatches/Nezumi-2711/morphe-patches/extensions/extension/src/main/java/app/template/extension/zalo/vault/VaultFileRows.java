package app.template.extension.zalo.vault;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.media.ThumbnailUtils;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.LruCache;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.File;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import app.template.extension.zalo.ui.ZaloUi;

/** The rows of {@link VaultFiles}: a tick box, a picture or icon, name, conversation, date and size. */
final class VaultFileRows extends BaseAdapter {
    private static final int THUMB_PX = 160;

    private final Context context;
    private final boolean dark;
    private final boolean vi;
    private final Runnable onChosen;
    private final Consumer<VaultEntry> onOpen;
    /** Ticked, by object name. */
    final Map<String, VaultEntry> chosen = new LinkedHashMap<>();
    /** Small pictures of files still on this phone. */
    private final LruCache<String, Bitmap> thumbs = new LruCache<>(60);
    private List<VaultEntry> visible = Collections.emptyList();
    private long max = 1;
    /** The page is gone: no more pictures. */
    volatile boolean closed;

    VaultFileRows(Context context, boolean dark, boolean vi, Runnable onChosen, Consumer<VaultEntry> onOpen) {
        this.context = context;
        this.dark = dark;
        this.vi = vi;
        this.onChosen = onChosen;
        this.onOpen = onOpen;
    }

    void show(List<VaultEntry> entries) {
        visible = entries;
        max = 1;
        for (VaultEntry entry : entries) max = Math.max(max, entry.size);
        // Only what can be seen can be ticked.
        chosen.values().retainAll(entries);
        notifyDataSetChanged();
    }

    /** The rows, in their order. */
    List<VaultEntry> visible() {
        return visible;
    }

    boolean allChosen() {
        return chosen.size() == visible.size();
    }

    /** Ticks every row, or none when all are. */
    void toggleAll() {
        if (allChosen()) chosen.clear();
        else for (VaultEntry entry : visible) chosen.put(entry.key, entry);
        notifyDataSetChanged();
    }

    @Override public int getCount() {
        return visible.size();
    }

    @Override public Object getItem(int position) {
        return visible.get(position);
    }

    @Override public long getItemId(int position) {
        return position;
    }

    @Override public View getView(int position, View recycled, ViewGroup parent) {
        Row row = recycled == null ? create() : (Row) recycled.getTag();
        bind(row, visible.get(position));
        return row.view;
    }

    private static final class Row {
        LinearLayout view;
        CheckBox check;
        FrameLayout picture;
        TextView name;
        TextView size;
        TextView chat;
        TextView date;
        FrameLayout track;
        VaultEntry entry;
    }

    private Row create() {
        Row row = new Row();
        row.view = new LinearLayout(context);
        row.view.setTag(row);
        row.view.setGravity(Gravity.CENTER_VERTICAL);
        row.view.setPadding(px(4), px(8), px(14), px(8));
        row.view.setBackground(ZVaultSettings.rounded(ZaloUi.surface(context, dark), 12, context));
        row.check = new CheckBox(context);
        row.check.setButtonTintList(new ColorStateList(new int[][] { { android.R.attr.state_checked }, { } },
            new int[] { ZaloUi.accentColor(dark), ZaloUi.secondaryText(dark) }));
        row.check.setOnClickListener(view -> {
            if (row.check.isChecked()) chosen.put(row.entry.key, row.entry);
            else chosen.remove(row.entry.key);
            onChosen.run();
        });
        row.view.addView(row.check, new LinearLayout.LayoutParams(px(44), px(48)));
        row.picture = new FrameLayout(context);
        ZaloUi.clipRounded(row.picture, px(8));
        LinearLayout.LayoutParams picture = new LinearLayout.LayoutParams(px(44), px(44));
        picture.rightMargin = px(12);
        row.view.addView(row.picture, picture);
        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        LinearLayout top = new LinearLayout(context);
        row.name = VaultViews.text(context, dark, "", 14);
        row.name.setSingleLine(true);
        row.name.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        top.addView(row.name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        row.size = VaultViews.bold(VaultViews.text(context, dark, "", 14));
        row.size.setPadding(px(8), 0, 0, 0);
        top.addView(row.size);
        texts.addView(top);
        LinearLayout meta = new LinearLayout(context);
        meta.setPadding(0, px(2), 0, 0);
        row.chat = VaultViews.iconText(context, dark, "user_circle", "", 12);
        meta.addView(row.chat, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        row.date = VaultViews.iconText(context, dark, "calendar", "", 12);
        row.date.setPadding(px(8), 0, 0, 0);
        meta.addView(row.date);
        texts.addView(meta);
        row.track = new FrameLayout(context);
        row.track.setBackground(ZVaultSettings.rounded(ZaloUi.section(context, dark), 3, context));
        LinearLayout.LayoutParams track = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, px(6));
        track.topMargin = px(5);
        texts.addView(row.track, track);
        row.view.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        row.view.setOnClickListener(view -> onOpen.accept(row.entry));
        return row;
    }

    private void bind(Row row, VaultEntry entry) {
        row.entry = entry;
        VaultEntry.Kind kind = entry.kind();
        row.name.setText(entry.fileName(null));
        row.size.setText(ZVaultSettings.formatSize(entry.size));
        row.chat.setText(VaultLabels.chatName(entry, vi));
        row.date.setText(VaultLabels.date(context, entry));
        row.check.setChecked(chosen.containsKey(entry.key));
        row.check.setContentDescription((vi ? "Chọn " : "Select ") + VaultLabels.kindNames(vi)[kind.ordinal()] + ", "
            + row.name.getText() + ", " + row.chat.getText() + ", " + row.date.getText());
        int color = VaultCharts.kindColors(dark)[kind.ordinal()];
        row.track.removeAllViews();
        View bar = new View(context);
        bar.setBackgroundColor(color);
        row.track.addView(VaultViews.share(bar, (float) entry.size / max, 6));
        row.picture.removeAllViews();
        Bitmap thumb = thumbs.get(entry.key);
        if (thumb != null) {
            picture(row, thumb);
            return;
        }
        row.picture.addView(ZVaultSettings.iconTile(context, VaultLabels.icon(kind), dark, 44, 8,
            ZVaultSettings.blend(color, ZaloUi.surface(context, dark), 0.16f), color, 22),
            VaultViews.fill());
        if (entry.path == null || kind != VaultEntry.Kind.PHOTO && kind != VaultEntry.Kind.VIDEO) return;
        VaultServices.RESTORES.execute(() -> {
            // Scrolled away meanwhile, or the page is closed.
            if (row.entry != entry || closed || !new File(entry.path).isFile()) return;
            Bitmap loaded = kind == VaultEntry.Kind.VIDEO
                ? ThumbnailUtils.createVideoThumbnail(entry.path, MediaStore.Images.Thumbnails.MINI_KIND) : VaultViews.decode(entry.path, THUMB_PX);
            if (loaded == null) return;
            VaultServices.MAIN.post(() -> {
                thumbs.put(entry.key, loaded);
                if (row.entry == entry) picture(row, loaded);
            });
        });
    }

    private void picture(Row row, Bitmap bitmap) {
        row.picture.removeAllViews();
        ImageView image = new ImageView(context);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setImageBitmap(bitmap);
        row.picture.addView(image, VaultViews.fill());
    }

    private int px(float dp) {
        return ZaloUi.px(context, dp);
    }
}
