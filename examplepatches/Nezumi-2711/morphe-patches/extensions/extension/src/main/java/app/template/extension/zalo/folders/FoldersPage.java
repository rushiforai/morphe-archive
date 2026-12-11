package app.template.extension.zalo.folders;

import android.app.Dialog;
import android.content.Context;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

import app.template.extension.zalo.navigation.FolderGlassBar;
import app.template.extension.zalo.ui.ReorderList;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * "Manage folders" in Nezumi's Settings: every Messages tab in order, dragged to reorder, with a
 * switch to hide the built-in ones ("All" always shows); a folder row renames it on tap and has a
 * delete button. Changes are saved at once and the bar is redrawn when the page closes.
 */
public final class FoldersPage {
    private FoldersPage() { }

    /** The settings row; its note lists the visible tabs. */
    public static View settingsRow(Context context, boolean darkMode, boolean vietnamese) {
        String title = vietnamese ? "Quản lý thư mục" : "Manage folders";
        View row = ZaloUi.row(context, title, ZaloUi.zdsIcon(context, "tag_horizontal", darkMode), true, darkMode, null);
        TextView label = ZaloUi.rowTitle(row);
        Runnable update = () -> ZaloUi.setRowNote(label, title, summary(context, vietnamese), darkMode);
        update.run();
        row.setOnClickListener(view -> show(context, darkMode, vietnamese, update));
        return row;
    }

    private static String summary(Context context, boolean vietnamese) {
        FolderStore store = Folders.load(context);
        StringBuilder value = new StringBuilder();
        for (String id : store.visibleTabs()) {
            if (value.length() > 0) value.append(" · ");
            value.append(FolderGlassBar.label(context, store, id, vietnamese));
        }
        return value.toString();
    }

    private static void show(Context context, boolean darkMode, boolean vietnamese, Runnable onClosed) {
        Dialog page = ZaloUi.page(context, vietnamese ? "Thư mục hội thoại" : "Conversation folders", darkMode);
        page.setOnDismissListener(dialog -> {
            onClosed.run();
            Folders.refresh();
        });
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("nezumi-list");

        ZaloUi.addGroup(list, context, vietnamese ? "Các tab" : "Tabs", darkMode);
        TextView note = ZaloUi.text(context, vietnamese
            ? "Kéo biểu tượng ≡ để đổi thứ tự. Chạm vào thư mục để đổi tên. Nhấn giữ một hội thoại ở tab Tin nhắn để thêm vào thư mục."
            : "Drag the ≡ handle to reorder. Tap a folder to rename it. Long-press a conversation in Messages to add it to a folder.",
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
        ReorderList[] reorder = { null };
        Runnable rebuild = () -> reorder[0].build();
        reorder[0] = new ReorderList(context, tabs, new ReorderList.Rows() {
            @Override
            public List<String> load() {
                return Folders.load(context).order();
            }

            @Override
            public View row(String id) {
                return tabRow(context, id, darkMode, vietnamese, rebuild);
            }

            @Override
            public void save(List<String> order) {
                FolderStore store = Folders.load(context);
                store.setOrder(order);
                Folders.save(context, store);
            }
        }, darkMode, vietnamese);
        reorder[0].build();

        View spacer = new View(context);
        spacer.setBackgroundColor(ZaloUi.section(context, darkMode));
        list.addView(spacer, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ZaloUi.px(context, 8)));
        View add = ZaloUi.row(context, vietnamese ? "Tạo thư mục mới" : "New folder",
            ZaloUi.zdsIcon(context, "plus", darkMode), false, darkMode, null);
        add.setOnClickListener(view -> FolderDialogs.create(context, id -> rebuild.run()));
        list.addView(add);

        ZaloUi.trimGroupDividers(list);
        page.show();
        page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    private static View tabRow(Context context, String id, boolean darkMode, boolean vietnamese, Runnable rebuild) {
        FolderStore store = Folders.load(context);
        String title = FolderGlassBar.label(context, store, id, vietnamese);
        boolean folder = store.isFolder(id);
        View row = ZaloUi.row(context, title, ZaloUi.zdsIcon(context, folder ? "tag_horizontal" : "chat", darkMode),
            false, darkMode, null);
        LinearLayout content = (LinearLayout) ((ViewGroup) row).getChildAt(0);
        if (FolderStore.ALL.equals(id)) {
            ZaloUi.setRowNote(ZaloUi.rowTitle(row), title, vietnamese ? "Luôn hiển thị" : "Always shown", darkMode);
            return row;
        }
        if (folder) {
            ImageView delete = new ImageView(context);
            delete.setImageDrawable(ZaloUi.zdsIcon(context, "delete", darkMode));
            delete.setContentDescription(vietnamese ? "Xóa thư mục" : "Delete folder");
            int padding = ZaloUi.px(context, 8);
            delete.setPadding(padding, padding, padding, padding);
            delete.setOnClickListener(view -> FolderDialogs.delete(context, id, rebuild));
            content.addView(delete, new LinearLayout.LayoutParams(ZaloUi.px(context, 40), ZaloUi.px(context, 40)));
            row.setOnClickListener(view -> FolderDialogs.rename(context, id, rebuild));
        }
        CompoundButton toggle = ZaloUi.switchButton(context, darkMode);
        toggle.setContentDescription(title);
        toggle.setChecked(!store.isHidden(id));
        toggle.setOnCheckedChangeListener((button, checked) -> {
            FolderStore latest = Folders.load(context);
            latest.setHidden(id, !checked);
            Folders.save(context, latest);
        });
        LinearLayout.LayoutParams toggleParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        toggleParams.leftMargin = ZaloUi.px(context, 12);
        content.addView(toggle, toggleParams);
        if (!folder) row.setOnClickListener(view -> toggle.setChecked(!toggle.isChecked()));
        return row;
    }
}
