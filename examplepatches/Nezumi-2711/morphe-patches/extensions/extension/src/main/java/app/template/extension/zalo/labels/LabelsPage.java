package app.template.extension.zalo.labels;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.template.extension.zalo.navigation.LabelGlassBar;
import app.template.extension.zalo.ui.ReorderList;
import app.template.extension.zalo.settings.SearchIndex;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * "Arrange tabs" in Nezumi's Settings: every Messages tab in order, dragged to reorder, with a switch to
 * hide it ("All" always shows). Labels come from Zalo (create, rename and delete them with its own
 * screens), so a new one appears here at the end, visible. Changes are saved at once and the bar is
 * redrawn when the page closes.
 */
public final class LabelsPage {
    private LabelsPage() { }

    /** The settings row; its note lists the visible tabs. */
    public static View settingsRow(Context context, boolean darkMode, boolean vietnamese) {
        SearchIndex.Entry entry = SearchIndex.of("labels_arrange");
        String title = entry.title(vietnamese);
        View row = SearchIndex.row(context, entry, ZaloUi.icon(context, "tag_horizontal", darkMode), true, darkMode, null);
        TextView label = ZaloUi.rowTitle(row);
        Runnable update = () -> ZaloUi.setRowNote(label, title, summary(context, vietnamese), darkMode);
        update.run();
        row.setOnClickListener(view -> show(context, darkMode, vietnamese, update));
        return row;
    }

    /** "Manage labels": Zalo's own screen. */
    public static View manageRow(Context context, boolean darkMode, boolean vietnamese) {
        View row = SearchIndex.row(context, SearchIndex.of("labels_manage"),
            ZaloUi.icon(context, "tag_horizontal", darkMode), true, darkMode, null);
        row.setOnClickListener(view -> LabelTags.openManage(view.getContext()));
        return row;
    }

    /** "Move old folders": only while the retired folders still wait to be turned into labels. */
    public static View migrateRow(Context context, boolean darkMode, boolean vietnamese) {
        String title = vietnamese ? "Chuyển thư mục cũ" : "Move old folders";
        View row = ZaloUi.row(context, title, ZaloUi.icon(context, "folder_open", darkMode), true, darkMode, null);
        ZaloUi.setRowNote(ZaloUi.rowTitle(row), title, vietnamese
            ? "Biến thư mục tự tạo trước đây thành thẻ phân loại" : "Turn your earlier folders into labels", darkMode);
        row.setOnClickListener(view -> LabelMigration.start(app.template.extension.zalo.shared.ZaloEnv.activityOf(view.getContext())));
        row.setVisibility(LegacyFolders.hasPending(context) ? View.VISIBLE : View.GONE);
        return row;
    }

    private static Map<String, LabelTag> byTab(List<LabelTag> tags) {
        Map<String, LabelTag> map = new HashMap<>();
        for (LabelTag tag : tags) map.put(tag.tabId(), tag);
        return map;
    }

    private static String summary(Context context, boolean vietnamese) {
        List<LabelTag> tags = LabelTags.all();
        Map<String, LabelTag> byTab = byTab(tags);
        StringBuilder value = new StringBuilder();
        for (String id : LabelTabs.load(context).visibleTabs(LabelTags.ids(tags))) {
            if (value.length() > 0) value.append(" · ");
            value.append(LabelGlassBar.label(context, id, byTab, vietnamese));
        }
        return value.toString();
    }

    private static void show(Context context, boolean darkMode, boolean vietnamese, Runnable onClosed) {
        Dialog page = ZaloUi.page(context, vietnamese ? "Sắp xếp tab" : "Arrange tabs", darkMode);
        page.setOnDismissListener(dialog -> {
            onClosed.run();
            LabelTabs.refresh();
        });
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("nezumi-list");

        ZaloUi.addGroup(list, context, vietnamese ? "Các tab" : "Tabs", darkMode);
        TextView note = ZaloUi.text(context, vietnamese
            ? "Kéo biểu tượng ≡ để đổi thứ tự. Mỗi thẻ phân loại của Zalo có một tab riêng; thẻ mới tự động xuất hiện ở cuối. Nhấn giữ một tab thẻ ở tab Tin nhắn để sửa thẻ đó."
            : "Drag the ≡ handle to reorder. Each Zalo label has its own tab; new labels appear at the end by themselves. Long-press a label tab in Messages to edit that label.",
            darkMode);
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        note.setTextColor(ZaloUi.secondaryText(darkMode));
        note.setBackgroundColor(ZaloUi.surface(context, darkMode));
        note.setPadding(ZaloUi.px(context, 16), 0, ZaloUi.px(context, 16), ZaloUi.px(context, 10));
        list.addView(note, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout tabs = new LinearLayout(context);
        tabs.setOrientation(LinearLayout.VERTICAL);
        tabs.setBackgroundColor(ZaloUi.surface(context, darkMode));
        // Let the dragged row draw over its neighbours.
        tabs.setClipChildren(false);
        list.setClipChildren(false);
        list.addView(tabs, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        List<LabelTag> tags = LabelTags.all();
        List<Integer> tagIds = LabelTags.ids(tags);
        Map<String, LabelTag> byTab = byTab(tags);
        ReorderList reorder = new ReorderList(context, tabs, new ReorderList.Rows() {
            @Override
            public List<String> load() {
                return LabelTabs.load(context).order(tagIds);
            }

            @Override
            public View row(String id) {
                return tabRow(context, id, byTab, darkMode, vietnamese);
            }

            @Override
            public void save(List<String> order) {
                LabelTabStore store = LabelTabs.edit(context);
                store.setOrder(order, tagIds);
                LabelTabs.save(context, store);
            }
        }, darkMode, vietnamese);
        reorder.build();

        ZaloUi.trimGroupDividers(list);
        page.show();
        page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    private static View tabRow(Context context, String id, Map<String, LabelTag> byTab, boolean darkMode, boolean vietnamese) {
        LabelTag tag = byTab.get(id);
        String title = LabelGlassBar.label(context, id, byTab, vietnamese);
        Drawable icon = ZaloUi.icon(context, tag != null ? "tag_horizontal" : "chat", darkMode);
        if (tag != null && icon != null) icon.setTint(parse(tag.color));
        View row = ZaloUi.row(context, title, icon, false, darkMode, null);
        LinearLayout content = (LinearLayout) ((ViewGroup) row).getChildAt(0);
        if (LabelTabStore.ALL.equals(id)) {
            ZaloUi.setRowNote(ZaloUi.rowTitle(row), title, vietnamese ? "Luôn hiển thị" : "Always shown", darkMode);
            return row;
        }
        CompoundButton toggle = ZaloUi.switchButton(context, darkMode);
        toggle.setContentDescription(title);
        toggle.setChecked(!LabelTabs.load(context).isHidden(id));
        toggle.setOnCheckedChangeListener((button, checked) -> {
            LabelTabStore latest = LabelTabs.edit(context);
            latest.setHidden(id, !checked);
            LabelTabs.save(context, latest);
        });
        LinearLayout.LayoutParams toggleParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        toggleParams.leftMargin = ZaloUi.px(context, 12);
        content.addView(toggle, toggleParams);
        row.setOnClickListener(view -> toggle.setChecked(!toggle.isChecked()));
        return row;
    }

    static int parse(String color) {
        try {
            return Color.parseColor(color);
        } catch (IllegalArgumentException failure) {
            return 0xFFB9BDC1;
        }
    }
}
