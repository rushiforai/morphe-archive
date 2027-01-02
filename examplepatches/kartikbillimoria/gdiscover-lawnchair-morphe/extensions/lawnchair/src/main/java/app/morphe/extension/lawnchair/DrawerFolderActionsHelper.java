package app.morphe.extension.lawnchair;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.res.Resources;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.RectF;
import android.text.InputType;
import android.util.Log;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import com.android.launcher3.AbstractFloatingView;
import com.android.launcher3.folder.FolderIcon;
import com.android.launcher3.logging.StatsLogManager;
import com.android.launcher3.views.ActivityContext;
import com.android.launcher3.views.OptionsPopupView;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Adds inline "Rename folder" and "Delete folder" actions to Lawnchair 16's app drawer
 * folder long-press popup, updating Room's live SQLite connection and refreshing the drawer
 * immediately without launching Settings or recreating the launcher.
 */
public final class DrawerFolderActionsHelper {
    private static FolderIcon pendingFolderIcon;
    private static Field optionLabelField;
    private static boolean labelFieldLookedUp;

    private DrawerFolderActionsHelper() {
    }

    public static void setPendingFolder(FolderIcon folderIcon) {
        pendingFolderIcon = folderIcon;
    }

    public static OptionsPopupView showFolderPopup(
            ActivityContext activityContext,
            RectF bounds,
            List<OptionsPopupView.OptionItem> existing,
            boolean shouldMoveToDefaultScreen
    ) {
        FolderIcon folderIcon = pendingFolderIcon;
        pendingFolderIcon = null;

        try {
            if (folderIcon == null || folderIcon.mInfo == null || folderIcon.mInfo.id == -1
                    || !(activityContext instanceof Activity)) {
                return OptionsPopupView.show(activityContext, bounds, existing, shouldMoveToDefaultScreen);
            }

            final Activity activity = (Activity) activityContext;
            final int folderId = folderIcon.mInfo.id;
            final String currentTitle = folderIcon.mInfo.title != null
                    ? folderIcon.mInfo.title.toString().trim()
                    : "";

            Resources res = activity.getResources();
            String pkg = activity.getPackageName();
            int dummyStringRes = res.getIdentifier("edit_folder", "string", pkg);
            int renameIconRes = res.getIdentifier("ic_edit", "drawable", pkg);
            int deleteIconRes = res.getIdentifier("ic_uninstall_no_shadow", "drawable", pkg);
            if (deleteIconRes == 0) {
                deleteIconRes = res.getIdentifier("ic_remove_no_shadow", "drawable", pkg);
            }

            if (dummyStringRes == 0 || renameIconRes == 0) {
                return OptionsPopupView.show(activityContext, bounds, existing, shouldMoveToDefaultScreen);
            }

            List<OptionsPopupView.OptionItem> items = new ArrayList<>(existing.size() + 2);
            items.addAll(existing);

            OptionsPopupView.OptionItem renameItem = createLabeledOption(
                    activity,
                    dummyStringRes,
                    renameIconRes,
                    "Rename folder",
                    v -> {
                        AbstractFloatingView.closeAllOpenViews(activityContext);
                        showRenameDialog(activity, folderId, currentTitle);
                        return true;
                    }
            );
            if (renameItem != null) {
                items.add(renameItem);
            }

            if (deleteIconRes != 0) {
                OptionsPopupView.OptionItem deleteItem = createLabeledOption(
                        activity,
                        dummyStringRes,
                        deleteIconRes,
                        "Delete folder",
                        v -> {
                            AbstractFloatingView.closeAllOpenViews(activityContext);
                            showDeleteDialog(activity, folderId, currentTitle);
                            return true;
                        }
                );
                if (deleteItem != null) {
                    items.add(deleteItem);
                }
            }

            return OptionsPopupView.show(activityContext, bounds, items, shouldMoveToDefaultScreen);
        } catch (Throwable t) {
            Log.e(LawnchairRoomDb.TAG, "Failed to enhance drawer folder popup", t);
            return OptionsPopupView.show(activityContext, bounds, existing, shouldMoveToDefaultScreen);
        }
    }

    private static OptionsPopupView.OptionItem createLabeledOption(
            Activity activity,
            int fallbackLabelRes,
            int iconRes,
            String customLabel,
            android.view.View.OnLongClickListener listener
    ) {
        OptionsPopupView.OptionItem item = new OptionsPopupView.OptionItem(
                activity,
                fallbackLabelRes,
                iconRes,
                StatsLogManager.LauncherEvent.IGNORE,
                listener
        );
        if (!setOptionLabel(item, customLabel)) {
            return null;
        }
        return item;
    }

    private static boolean setOptionLabel(OptionsPopupView.OptionItem item, String label) {
        try {
            if (!labelFieldLookedUp) {
                labelFieldLookedUp = true;
                Field f = OptionsPopupView.OptionItem.class.getDeclaredField("label");
                f.setAccessible(true);
                optionLabelField = f;
            }
            if (optionLabelField == null) {
                return false;
            }
            optionLabelField.set(item, label);
            return true;
        } catch (Throwable t) {
            Log.e(LawnchairRoomDb.TAG, "Failed to set OptionItem.label", t);
            return false;
        }
    }

    private static void showRenameDialog(final Activity activity, final int folderId, final String currentTitle) {
        if (LawnchairRoomDb.isActivityDead(activity)) {
            return;
        }
        final Context appContext = activity.getApplicationContext();

        AlertDialog.Builder builder = LawnchairRoomDb.newAlertDialogBuilder(activity);
        Context dialogContext = builder.getContext();

        final EditText input = new EditText(dialogContext);
        input.setHint("Folder name");
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        input.setText(currentTitle);
        input.setSelection(currentTitle.length());

        int padH = LawnchairRoomDb.dpToPx(dialogContext, 24);
        int padV = LawnchairRoomDb.dpToPx(dialogContext, 12);
        FrameLayout container = new FrameLayout(dialogContext);
        container.setPadding(padH, padV, padH, 0);
        container.addView(input);

        AlertDialog dialog = builder
                .setTitle("Rename folder")
                .setView(container)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton("Rename", (d, which) -> {
                    String newTitle = input.getText().toString().trim();
                    if (newTitle.isEmpty()) {
                        LawnchairRoomDb.postToast(appContext, "Folder name can't be empty");
                        return;
                    }
                    if (newTitle.equals(currentTitle)) {
                        return;
                    }
                    new Thread(() -> renameFolder(appContext, folderId, newTitle),
                            "MorpheRenameDrawerFolder").start();
                })
                .create();

        Window window = dialog.getWindow();
        if (window != null) {
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }

        try {
            dialog.show();
            input.requestFocus();
        } catch (Throwable t) {
            Log.e(LawnchairRoomDb.TAG, "Failed to show rename folder dialog", t);
        }
    }

    private static void showDeleteDialog(final Activity activity, final int folderId, final String currentTitle) {
        if (LawnchairRoomDb.isActivityDead(activity)) {
            return;
        }
        final Context appContext = activity.getApplicationContext();
        String dialogTitle = currentTitle.isEmpty() ? "Delete folder?" : "Delete \"" + currentTitle + "\"?";

        try {
            LawnchairRoomDb.newAlertDialogBuilder(activity)
                    .setTitle(dialogTitle)
                    .setMessage("Apps inside this folder will stay in the app drawer.")
                    .setNegativeButton(android.R.string.cancel, null)
                    .setPositiveButton("Delete", (d, which) ->
                            new Thread(() -> deleteFolder(appContext, folderId, currentTitle),
                                    "MorpheDeleteDrawerFolder").start())
                    .show();
        } catch (Throwable t) {
            Log.e(LawnchairRoomDb.TAG, "Failed to show delete folder dialog", t);
        }
    }

    private static void renameFolder(Context appContext, int folderId, String newTitle) {
        LawnchairRoomDb.DbHandle handle = null;
        try {
            handle = LawnchairRoomDb.openDatabase(appContext);
            SQLiteDatabase db = handle.db;
            ContentValues cv = new ContentValues();
            cv.put("title", newTitle);
            cv.put("timestamp", System.currentTimeMillis());
            db.update(
                    LawnchairRoomDb.TABLE_FOLDERS,
                    cv,
                    "id = ?",
                    new String[]{Integer.toString(folderId)}
            );
        } catch (Throwable t) {
            Log.e(LawnchairRoomDb.TAG, "Failed to rename drawer folder", t);
            LawnchairRoomDb.postToast(appContext, "Couldn't rename folder");
            return;
        } finally {
            if (handle != null) {
                handle.closeIfOwned();
            }
        }
        LawnchairRoomDb.notifyChanged(appContext);
        LawnchairRoomDb.postToast(appContext, "Renamed to \"" + newTitle + "\"");
    }

    private static void deleteFolder(Context appContext, int folderId, String currentTitle) {
        LawnchairRoomDb.DbHandle handle = null;
        try {
            handle = LawnchairRoomDb.openDatabase(appContext);
            SQLiteDatabase db = handle.db;
            String idArg = Integer.toString(folderId);
            db.beginTransaction();
            try {
                // Delete child rows explicitly in case foreign keys are disabled on a fallback connection.
                db.delete(LawnchairRoomDb.TABLE_FOLDER_ITEMS, "folderId = ?", new String[]{idArg});
                db.delete(LawnchairRoomDb.TABLE_FOLDERS, "id = ?", new String[]{idArg});
                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }
        } catch (Throwable t) {
            Log.e(LawnchairRoomDb.TAG, "Failed to delete drawer folder", t);
            LawnchairRoomDb.postToast(appContext, "Couldn't delete folder");
            return;
        } finally {
            if (handle != null) {
                handle.closeIfOwned();
            }
        }
        LawnchairRoomDb.notifyChanged(appContext);
        String msg = currentTitle.isEmpty() ? "Folder deleted" : "Deleted \"" + currentTitle + "\"";
        LawnchairRoomDb.postToast(appContext, msg);
    }
}
