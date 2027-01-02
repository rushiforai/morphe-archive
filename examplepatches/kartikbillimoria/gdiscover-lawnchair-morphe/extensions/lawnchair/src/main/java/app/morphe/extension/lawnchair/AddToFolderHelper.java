package app.morphe.extension.lawnchair;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Process;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import com.android.launcher3.model.data.AppInfo;
import com.android.launcher3.model.data.ItemInfo;
import com.android.launcher3.popup.SystemShortcut;
import com.android.launcher3.util.ComponentKey;
import com.android.launcher3.views.ActivityContext;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class AddToFolderHelper {
    private static final int CONTAINER_ALL_APPS_PREDICTION = -102;
    private static final int CONTAINER_ALL_APPS = -104;

    private AddToFolderHelper() {
    }

    /**
     * Called from PopupContainerWithArrow.showForIcon() right before populateAndShowRows().
     * Appends the "Add to folder" shortcut for main-profile app drawer icons when custom
     * drawer folders are enabled.
     */
    public static List<SystemShortcut> maybeAppendShortcut(
            Activity launcher,
            ItemInfo itemInfo,
            View icon,
            List<SystemShortcut> existing
    ) {
        try {
            if (launcher == null || itemInfo == null || icon == null || existing == null) {
                return existing;
            }
            if (!(launcher instanceof ActivityContext) || !(itemInfo instanceof AppInfo)) {
                return existing;
            }
            int container = itemInfo.container;
            if (container != CONTAINER_ALL_APPS && container != CONTAINER_ALL_APPS_PREDICTION) {
                return existing;
            }
            if (itemInfo.getTargetComponent() == null) {
                return existing;
            }
            if (!Objects.equals(itemInfo.user, Process.myUserHandle())) {
                return existing;
            }
            SharedPreferences prefs = launcher.getSharedPreferences(
                    LawnchairRoomDb.PREFS_NAME, Context.MODE_PRIVATE);
            if (!prefs.getBoolean(LawnchairRoomDb.PREF_DRAWER_LIST, true)) {
                return existing;
            }

            int iconResId = resolveIconResId(launcher);
            if (iconResId == 0) {
                return existing;
            }

            List<SystemShortcut> result = new ArrayList<>(existing.size() + 1);
            result.addAll(existing);
            result.add(new AddToFolderShortcut(iconResId, (ActivityContext) launcher, itemInfo, icon));
            return result;
        } catch (Throwable t) {
            Log.e(LawnchairRoomDb.TAG, "Failed to append Add to folder shortcut", t);
            return existing;
        }
    }

    private static int resolveIconResId(Context context) {
        Resources res = context.getResources();
        String pkg = context.getPackageName();
        int id = res.getIdentifier("ic_folder", "drawable", pkg);
        return id != 0 ? id : res.getIdentifier("ic_edit", "drawable", pkg);
    }

    static void openDialog(final Activity activity, ItemInfo itemInfo) {
        if (activity == null || itemInfo == null) {
            return;
        }
        ComponentName target = itemInfo.getTargetComponent();
        if (target == null || itemInfo.user == null) {
            return;
        }
        final Context appContext = activity.getApplicationContext();
        final String componentKey = new ComponentKey(target, itemInfo.user).toString();
        final String appLabel = itemInfo.title != null ? itemInfo.title.toString().trim() : "";

        new Thread(() -> loadFoldersAndShow(activity, appContext, componentKey, appLabel),
                "MorpheLoadDrawerFolders").start();
    }

    private static void loadFoldersAndShow(
            final Activity activity,
            final Context appContext,
            final String componentKey,
            final String appLabel
    ) {
        LawnchairRoomDb.DbHandle handle = null;
        final List<Integer> ids = new ArrayList<>();
        final List<String> titleList = new ArrayList<>();
        final Set<Integer> memberFolderIds = new HashSet<>();

        try {
            handle = LawnchairRoomDb.openDatabase(appContext);
            SQLiteDatabase db = handle.db;

            Cursor foldersCursor = db.rawQuery(
                    "SELECT id, title FROM " + LawnchairRoomDb.TABLE_FOLDERS + " ORDER BY rank ASC",
                    null
            );
            try {
                while (foldersCursor.moveToNext()) {
                    ids.add(foldersCursor.getInt(0));
                    String t = foldersCursor.getString(1);
                    titleList.add(t != null ? t : "");
                }
            } finally {
                foldersCursor.close();
            }

            Cursor itemsCursor = db.rawQuery(
                    "SELECT folderId FROM " + LawnchairRoomDb.TABLE_FOLDER_ITEMS + " WHERE item_info = ?",
                    new String[]{componentKey}
            );
            try {
                while (itemsCursor.moveToNext()) {
                    memberFolderIds.add(itemsCursor.getInt(0));
                }
            } finally {
                itemsCursor.close();
            }
        } catch (Throwable t) {
            Log.e(LawnchairRoomDb.TAG, "Failed to load drawer folders", t);
            LawnchairRoomDb.postToast(appContext, "Couldn't load drawer folders");
            return;
        } finally {
            if (handle != null) {
                handle.closeIfOwned();
            }
        }

        final int[] folderIds = new int[ids.size()];
        final String[] titles = new String[titleList.size()];
        final boolean[] checked = new boolean[ids.size()];
        final boolean[] initialChecked = new boolean[ids.size()];
        for (int i = 0; i < ids.size(); i++) {
            folderIds[i] = ids.get(i);
            titles[i] = titleList.get(i);
            boolean member = memberFolderIds.contains(folderIds[i]);
            checked[i] = member;
            initialChecked[i] = member;
        }

        LawnchairRoomDb.MAIN_HANDLER.post(() -> showFoldersDialog(
                activity, appContext, componentKey, appLabel, folderIds, titles, checked, initialChecked
        ));
    }

    private static void showFoldersDialog(
            final Activity activity,
            final Context appContext,
            final String componentKey,
            final String appLabel,
            final int[] folderIds,
            final String[] titles,
            final boolean[] checked,
            final boolean[] initialChecked
    ) {
        if (LawnchairRoomDb.isActivityDead(activity)) {
            return;
        }

        String dialogTitle = appLabel.isEmpty() ? AddToFolderShortcut.LABEL : appLabel;
        AlertDialog.Builder builder = LawnchairRoomDb.newAlertDialogBuilder(activity)
                .setTitle(dialogTitle)
                .setNegativeButton(android.R.string.cancel, null)
                .setNeutralButton("New folder", (dialog, which) ->
                        showNewFolderDialog(activity, appContext, componentKey));

        if (folderIds.length > 0) {
            builder.setMultiChoiceItems(titles, checked, (dialog, which, isChecked) ->
                    checked[which] = isChecked);
            builder.setPositiveButton("Save", (dialog, which) -> {
                boolean anyChanged = false;
                for (int i = 0; i < folderIds.length; i++) {
                    if (checked[i] != initialChecked[i]) {
                        anyChanged = true;
                        break;
                    }
                }
                if (!anyChanged) {
                    return;
                }
                new Thread(() -> saveChanges(
                        appContext, componentKey, folderIds, checked, initialChecked
                ), "MorpheSaveDrawerFolders").start();
            });
        } else {
            builder.setMessage("No drawer folders yet. Tap \"New folder\" to create one.");
        }

        try {
            builder.show();
        } catch (Throwable t) {
            Log.e(LawnchairRoomDb.TAG, "Failed to show folders dialog", t);
        }
    }

    private static void showNewFolderDialog(
            final Activity activity,
            final Context appContext,
            final String componentKey
    ) {
        if (LawnchairRoomDb.isActivityDead(activity)) {
            return;
        }

        AlertDialog.Builder builder = LawnchairRoomDb.newAlertDialogBuilder(activity);
        Context dialogContext = builder.getContext();

        final EditText input = new EditText(dialogContext);
        input.setHint("Folder name");
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);

        int padH = LawnchairRoomDb.dpToPx(dialogContext, 24);
        int padV = LawnchairRoomDb.dpToPx(dialogContext, 12);
        FrameLayout container = new FrameLayout(dialogContext);
        container.setPadding(padH, padV, padH, 0);
        container.addView(input);

        AlertDialog dialog = builder
                .setTitle("New drawer folder")
                .setView(container)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton("Create & add", (d, which) -> {
                    String title = input.getText().toString().trim();
                    if (title.isEmpty()) {
                        LawnchairRoomDb.postToast(appContext, "Folder name can't be empty");
                        return;
                    }
                    new Thread(() -> createFolderAndAdd(appContext, componentKey, title),
                            "MorpheCreateDrawerFolder").start();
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
            Log.e(LawnchairRoomDb.TAG, "Failed to show new folder dialog", t);
        }
    }

    private static void saveChanges(
            Context appContext,
            String componentKey,
            int[] folderIds,
            boolean[] checked,
            boolean[] initialChecked
    ) {
        LawnchairRoomDb.DbHandle handle = null;
        boolean hasHiddenSingleApp = false;
        long now = System.currentTimeMillis();
        boolean hideSingle = appContext.getSharedPreferences(LawnchairRoomDb.PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(LawnchairRoomDb.PREF_HIDE_SINGLE_APP_FOLDERS, true);

        try {
            handle = LawnchairRoomDb.openDatabase(appContext);
            SQLiteDatabase db = handle.db;
            db.beginTransaction();
            try {
                for (int i = 0; i < folderIds.length; i++) {
                    int folderId = folderIds[i];
                    if (checked[i] && !initialChecked[i]) {
                        String idStr = Integer.toString(folderId);
                        db.delete(LawnchairRoomDb.TABLE_FOLDER_ITEMS, "folderId = ? AND item_info = ?",
                                new String[]{idStr, componentKey});
                        int nextRank = LawnchairRoomDb.queryInt(db,
                                "SELECT COALESCE(MAX(rank), -1) + 1 FROM " + LawnchairRoomDb.TABLE_FOLDER_ITEMS
                                        + " WHERE folderId = ?",
                                new String[]{idStr});
                        ContentValues cv = new ContentValues();
                        cv.put("folderId", folderId);
                        cv.put("rank", nextRank);
                        cv.put("item_info", componentKey);
                        cv.put("timestamp", now);
                        db.insert(LawnchairRoomDb.TABLE_FOLDER_ITEMS, null, cv);

                        if (hideSingle && LawnchairRoomDb.queryInt(db,
                                "SELECT COUNT(*) FROM " + LawnchairRoomDb.TABLE_FOLDER_ITEMS
                                        + " WHERE folderId = ?",
                                new String[]{idStr}) == 1) {
                            hasHiddenSingleApp = true;
                        }
                    } else if (!checked[i] && initialChecked[i]) {
                        db.delete(LawnchairRoomDb.TABLE_FOLDER_ITEMS, "folderId = ? AND item_info = ?",
                                new String[]{Integer.toString(folderId), componentKey});
                    }
                }
                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }
        } catch (Throwable t) {
            Log.e(LawnchairRoomDb.TAG, "Failed to update drawer folders", t);
            LawnchairRoomDb.postToast(appContext, "Couldn't update folders");
            return;
        } finally {
            if (handle != null) {
                handle.closeIfOwned();
            }
        }

        LawnchairRoomDb.notifyChanged(appContext);
        if (hasHiddenSingleApp) {
            LawnchairRoomDb.postToast(appContext, "Folders updated (add a 2nd app to show single-app folders)");
        } else {
            LawnchairRoomDb.postToast(appContext, "Folders updated");
        }
    }

    private static void createFolderAndAdd(Context appContext, String componentKey, String title) {
        LawnchairRoomDb.DbHandle handle = null;
        long now = System.currentTimeMillis();
        boolean hideSingle = appContext.getSharedPreferences(LawnchairRoomDb.PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(LawnchairRoomDb.PREF_HIDE_SINGLE_APP_FOLDERS, true);

        try {
            handle = LawnchairRoomDb.openDatabase(appContext);
            SQLiteDatabase db = handle.db;
            db.beginTransaction();
            try {
                int nextRank = LawnchairRoomDb.queryInt(db,
                        "SELECT COALESCE(MAX(rank), -1) + 1 FROM " + LawnchairRoomDb.TABLE_FOLDERS,
                        null);
                ContentValues folderValues = new ContentValues();
                folderValues.put("title", title);
                folderValues.put("hide", 0);
                folderValues.put("rank", nextRank);
                folderValues.put("timestamp", now);
                long newFolderId = db.insert(LawnchairRoomDb.TABLE_FOLDERS, null, folderValues);
                if (newFolderId <= 0) {
                    throw new IllegalStateException("Failed to insert folder row");
                }

                ContentValues itemValues = new ContentValues();
                itemValues.put("folderId", (int) newFolderId);
                itemValues.put("rank", 0);
                itemValues.put("item_info", componentKey);
                itemValues.put("timestamp", now);
                db.insert(LawnchairRoomDb.TABLE_FOLDER_ITEMS, null, itemValues);

                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }
        } catch (Throwable t) {
            Log.e(LawnchairRoomDb.TAG, "Failed to create drawer folder", t);
            LawnchairRoomDb.postToast(appContext, "Couldn't create folder");
            return;
        } finally {
            if (handle != null) {
                handle.closeIfOwned();
            }
        }

        LawnchairRoomDb.notifyChanged(appContext);
        if (hideSingle) {
            LawnchairRoomDb.postToast(appContext, "Created \"" + title + "\" (add 1 more app to show it)");
        } else {
            LawnchairRoomDb.postToast(appContext, "Added to \"" + title + "\"");
        }
    }
}
