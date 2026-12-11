package app.template.extension.zalo.folders;

import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloForm;
import app.template.extension.zalo.ui.ZaloUi;

/** The folder dialogs: pick a conversation's folders, create, rename and delete a folder. */
public final class FolderDialogs {
    private FolderDialogs() { }

    public interface OnCreated {
        void run(String folderId);
    }

    /** "Add to folder": one checkbox per folder for {@code uid}, and a row that creates a folder. */
    public static void pick(Context context, String uid) {
        boolean dark = ZaloUi.isDarkMode(context);
        boolean vi = ZaloEnv.isVietnamese(Folders.PATCH, context);
        FolderStore store = Folders.load(context);
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = ZaloForm.box(context, dark);
        box.addView(ZaloForm.heading(context, dark, vi ? "Thêm vào thư mục" : "Add to folder"));

        LinearLayout rows = new LinearLayout(context);
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.setPadding(0, ZaloUi.px(context, 8), 0, 0);
        List<String> ids = new ArrayList<>(store.folders());
        List<CheckBox> boxes = new ArrayList<>();
        for (String id : ids) {
            CheckBox check = new CheckBox(context);
            check.setText(store.name(id));
            check.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            check.setTextColor(ZaloUi.primaryText(context, dark));
            check.setButtonTintList(ColorStateList.valueOf(ZaloUi.accentColor(dark)));
            check.setChecked(store.contains(id, uid));
            check.setMinHeight(ZaloUi.px(context, 44));
            rows.addView(check);
            boxes.add(check);
        }
        if (ids.isEmpty()) {
            TextView empty = ZaloUi.text(context, vi ? "Bạn chưa có thư mục nào." : "You have no folders yet.", dark);
            empty.setTextColor(ZaloUi.secondaryText(dark));
            empty.setPadding(0, ZaloUi.px(context, 6), 0, ZaloUi.px(context, 6));
            rows.addView(empty);
        }
        TextView create = ZaloUi.text(context, vi ? "+ Tạo thư mục mới" : "+ New folder", dark);
        create.setTextColor(ZaloUi.accentColor(dark));
        create.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        create.setGravity(Gravity.CENTER_VERTICAL);
        create.setMinHeight(ZaloUi.px(context, 44));
        rows.addView(create);
        ScrollView scroll = new ScrollView(context);
        scroll.addView(rows);
        box.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        LinearLayout actions = new LinearLayout(context);
        actions.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        actions.setPadding(0, ZaloUi.px(context, 12), 0, 0);
        TextView cancel = ZaloUi.button(context, vi ? "Hủy" : "Cancel", false, dark);
        TextView save = ZaloUi.button(context, vi ? "Lưu" : "Save", true, dark);
        actions.addView(cancel);
        LinearLayout.LayoutParams saveParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        saveParams.leftMargin = ZaloUi.px(context, 8);
        actions.addView(save, saveParams);
        box.addView(actions);

        cancel.setOnClickListener(view -> dialog.dismiss());
        save.setOnClickListener(view -> {
            // Re-read: a folder may have been created from this dialog meanwhile.
            FolderStore latest = Folders.load(context);
            for (int index = 0; index < ids.size(); index++) latest.setMember(ids.get(index), uid, boxes.get(index).isChecked());
            Folders.save(context, latest);
            dialog.dismiss();
            Folders.refresh();
        });
        create.setOnClickListener(view -> {
            dialog.dismiss();
            create(context, id -> {
                FolderStore latest = Folders.load(context);
                latest.setMember(id, uid, true);
                Folders.save(context, latest);
                Folders.refresh();
                pick(context, uid);
            });
        });
        ZaloForm.showDialog(dialog, box, context);
    }

    /** Asks for a name and adds the folder at the end of the tabs. */
    public static void create(Context context, OnCreated onCreated) {
        boolean dark = ZaloUi.isDarkMode(context);
        boolean vi = ZaloEnv.isVietnamese(Folders.PATCH, context);
        ZaloForm.formDialog(context, dark, vi ? "Tạo thư mục" : "New folder", null,
            new String[] { vi ? "Tên thư mục" : "Folder name" }, new String[] { "" },
            new int[] { InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES }, vi, Folders.PATCH, Folders.TAG,
            values -> {
                FolderStore store = Folders.load(context);
                String problem = problem(store.validateName(values[0], null), vi);
                if (problem != null) return problem;
                String id = store.create(values[0]);
                Folders.save(context, store);
                onCreated.run(id);
                return null;
            });
    }

    public static void rename(Context context, String id, Runnable onDone) {
        boolean dark = ZaloUi.isDarkMode(context);
        boolean vi = ZaloEnv.isVietnamese(Folders.PATCH, context);
        String current = Folders.load(context).name(id);
        if (current == null) return;
        ZaloForm.formDialog(context, dark, vi ? "Đổi tên thư mục" : "Rename folder", null,
            new String[] { vi ? "Tên thư mục" : "Folder name" }, new String[] { current },
            new int[] { InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES }, vi, Folders.PATCH, Folders.TAG,
            values -> {
                FolderStore store = Folders.load(context);
                String problem = problem(store.validateName(values[0], id), vi);
                if (problem != null) return problem;
                store.rename(id, values[0]);
                Folders.save(context, store);
                onDone.run();
                return null;
            });
    }

    /** Confirms, then removes the folder; its conversations stay where they are. */
    public static void delete(Context context, String id, Runnable onDone) {
        boolean dark = ZaloUi.isDarkMode(context);
        boolean vi = ZaloEnv.isVietnamese(Folders.PATCH, context);
        String name = Folders.load(context).name(id);
        if (name == null) return;
        ZaloUi.confirm(context, dark, vi ? "Xóa thư mục \"" + name + "\"?" : "Delete folder \"" + name + "\"?",
            vi ? "Các hội thoại trong thư mục không bị xóa." : "The conversations in it are not deleted.",
            vi ? "Hủy" : "Cancel", vi ? "Xóa" : "Delete", () -> { }, () -> {
                FolderStore store = Folders.load(context);
                store.delete(id);
                Folders.save(context, store);
                onDone.run();
            });
    }

    private static String problem(String code, boolean vi) {
        if (code == null) return null;
        switch (code) {
            case FolderStore.NAME_EMPTY: return vi ? "Nhập tên thư mục" : "Enter a folder name";
            case FolderStore.NAME_TOO_LONG:
                return vi ? "Tối đa " + FolderStore.MAX_NAME + " ký tự" : "Up to " + FolderStore.MAX_NAME + " characters";
            case FolderStore.NAME_TAKEN: return vi ? "Đã có thư mục tên này" : "A folder with this name exists";
            case FolderStore.TOO_MANY:
                return vi ? "Tối đa " + FolderStore.MAX_FOLDERS + " thư mục" : "Up to " + FolderStore.MAX_FOLDERS + " folders";
            default: return code;
        }
    }
}
