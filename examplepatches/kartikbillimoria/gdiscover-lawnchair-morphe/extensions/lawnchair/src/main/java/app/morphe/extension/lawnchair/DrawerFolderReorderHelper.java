package app.morphe.extension.lawnchair;

import android.content.ComponentName;
import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import android.view.View;
import com.android.launcher3.model.data.FolderInfo;
import com.android.launcher3.model.data.ItemInfo;
import com.android.launcher3.util.ComponentKey;
import java.util.ArrayList;
import java.util.List;

/**
 * Enables drag-and-drop reordering of icons inside Lawnchair 16 custom app drawer folders.
 *
 * Every method-entry hook captures parameters at instruction index 0 (where DEX guarantees
 * unmodified parameter types under R8). Mid-method and exit hooks use zero-argument or single-
 * scalar-register calls so R8 parameter-register reuse can never trigger an ART VerifyError.
 */
public final class DrawerFolderReorderHelper {
    private static Object activeDragFolder;
    private static int activeFolderId = -1;
    private static List<ItemInfo> originalOrder;
    private static List<String> originalKeys;

    // Per-method main-thread flags set at method entry (index 0).
    private static boolean dragStartBypass;
    private static boolean dropEnabledBypass;
    private static boolean acceptDropBypass;
    private static boolean dragExitBypass;
    private static boolean onDropActive;

    private static boolean hasPendingDropCompleted;
    private static Object pendingDropFolder;
    private static FolderInfo pendingDropInfo;
    private static View pendingDropTarget;
    private static boolean pendingDropSuccess;

    private static boolean hasPendingDragEnd;
    private static Object pendingDragEndFolder;
    private static FolderInfo pendingDragEndInfo;

    private DrawerFolderReorderHelper() {
    }

    /**
     * Patched by LawnchairDrawerFolderReorderPatch.kt to call Folder.close(false).
     */
    private static void closeFolder(Object folder) {
    }

    /**
     * Patched by LawnchairDrawerFolderReorderPatch.kt to call mFolderIcon.onItemsChanged(false).
     */
    private static void notifyFolderIconChanged(Object folder) {
    }

    /**
     * Patched by LawnchairDrawerFolderReorderPatch.kt to call StateManager.goToState(BaseState, J).
     */
    private static void invokeGoToState(Object stateManager, Object state, long delay) {
    }

    public static boolean isReorderableDrawerFolder(FolderInfo info) {
        return info != null && info.container == -1 && info.id > 0;
    }

    // --- Method-entry hooks (index 0) ---

    public static void noteDragStart(Object folder, FolderInfo info, Object dragSource) {
        dragStartBypass = false;
        try {
            if (folder == null || dragSource != folder) {
                return;
            }
            clearActiveState();
            if (!isReorderableDrawerFolder(info)) {
                return;
            }
            ArrayList<ItemInfo> contents = info.getContents();
            if (contents == null || contents.size() < 2) {
                return;
            }
            List<String> keys = extractComponentKeys(contents);
            if (keys.size() != contents.size()) {
                return;
            }
            activeDragFolder = folder;
            activeFolderId = info.id;
            originalOrder = new ArrayList<>(contents);
            originalKeys = keys;
            dragStartBypass = true;
        } catch (Throwable t) {
            Log.e(LawnchairRoomDb.TAG, "Failed to start drawer folder drag reorder", t);
            clearActiveState();
        }
    }

    public static void noteIsDropEnabled(Object folder) {
        dropEnabledBypass = (folder != null && folder == activeDragFolder);
    }

    public static void noteAcceptDrop(Object folder, Object dragSource) {
        acceptDropBypass = (folder != null && folder == activeDragFolder && dragSource == folder);
    }

    public static void noteCompleteDragExit(Object folder) {
        dragExitBypass = (folder != null && folder == activeDragFolder);
    }

    public static void noteOnDrop(Object folder) {
        onDropActive = (folder != null && folder == activeDragFolder);
    }

    public static void noteDropCompleted(
            Object folder,
            FolderInfo info,
            View target,
            boolean success
    ) {
        if (folder != null && folder == activeDragFolder) {
            hasPendingDropCompleted = true;
            pendingDropFolder = folder;
            pendingDropInfo = info;
            pendingDropTarget = target;
            pendingDropSuccess = success;
        } else {
            hasPendingDropCompleted = false;
            pendingDropFolder = null;
            pendingDropInfo = null;
            pendingDropTarget = null;
            pendingDropSuccess = false;
        }
    }

    public static void noteDragEnd(Object folder, FolderInfo info) {
        if (folder != null && folder == activeDragFolder) {
            hasPendingDragEnd = true;
            pendingDragEndFolder = folder;
            pendingDragEndInfo = info;
        } else {
            hasPendingDragEnd = false;
            pendingDragEndFolder = null;
            pendingDragEndInfo = null;
        }
    }

    // --- Single-scalar mid-method filters (no param-reg reads, no temp regs, no labels) ---

    public static boolean filterDragStartDrawer(boolean isDrawer) {
        boolean bypass = dragStartBypass;
        dragStartBypass = false;
        return bypass ? false : isDrawer;
    }

    public static int filterDragStartContainer(int container) {
        boolean bypass = dragStartBypass;
        dragStartBypass = false;
        return (bypass && container == -1) ? 0 : container;
    }

    public static boolean filterDropEnabledDrawer(boolean isDrawer) {
        boolean bypass = dropEnabledBypass;
        dropEnabledBypass = false;
        return bypass ? false : isDrawer;
    }

    public static int filterDropEnabledContainer(int container) {
        boolean bypass = dropEnabledBypass;
        dropEnabledBypass = false;
        return (bypass && container == -1) ? 0 : container;
    }

    public static boolean filterAcceptDropDrawer(boolean isDrawer) {
        boolean bypass = acceptDropBypass;
        acceptDropBypass = false;
        return bypass ? false : isDrawer;
    }

    public static int filterAcceptDropContainer(int container) {
        boolean bypass = acceptDropBypass;
        acceptDropBypass = false;
        return (bypass && container == -1) ? 0 : container;
    }

    public static boolean filterDragExitDrawer(boolean isDrawer) {
        boolean bypass = dragExitBypass;
        dragExitBypass = false;
        return bypass ? false : isDrawer;
    }

    public static int filterDragExitContainer(int container) {
        boolean bypass = dragExitBypass;
        dragExitBypass = false;
        return (bypass && container == -1) ? 0 : container;
    }

    public static boolean filterWorkspaceItemFactory(boolean isFactory) {
        return onDropActive ? false : isFactory;
    }

    public static void maybeGoToState(Object stateManager, Object state, long delay) {
        if (onDropActive) {
            return;
        }
        invokeGoToState(stateManager, state, delay);
    }

    // --- Zero-arg exit hooks (before return-void) ---

    public static void finishOnDrop() {
        onDropActive = false;
    }

    public static void finishDropCompleted() {
        if (!hasPendingDropCompleted) {
            return;
        }
        final Object folder = pendingDropFolder;
        final FolderInfo info = pendingDropInfo;
        final View target = pendingDropTarget;
        final boolean success = pendingDropSuccess;
        hasPendingDropCompleted = false;
        pendingDropFolder = null;
        pendingDropInfo = null;
        pendingDropTarget = null;
        pendingDropSuccess = false;

        if (folder == null || folder != activeDragFolder) {
            return;
        }
        final int folderId = activeFolderId;
        final List<ItemInfo> savedOrder = originalOrder;
        final List<String> savedKeys = originalKeys;
        clearActiveState();

        try {
            if (info == null || savedOrder == null || savedKeys == null || folderId <= 0) {
                return;
            }

            if (target == folder && success) {
                ArrayList<ItemInfo> current = info.getContents();
                if (current == null || current.size() != savedOrder.size()) {
                    restoreFolderContents(folder, info, savedOrder);
                    return;
                }
                List<String> newKeys = extractComponentKeys(current);
                if (newKeys.size() != savedKeys.size()) {
                    restoreFolderContents(folder, info, savedOrder);
                    return;
                }
                for (int i = 0; i < current.size(); i++) {
                    ItemInfo item = current.get(i);
                    if (item != null) {
                        item.rank = i;
                    }
                }
                if (!newKeys.equals(savedKeys) && folder instanceof View) {
                    final Context appContext = ((View) folder).getContext().getApplicationContext();
                    new Thread(
                            () -> persistOrder(appContext, folderId, newKeys),
                            "MorpheReorderDrawerFolder"
                    ).start();
                }
            } else {
                // Drag exited to workspace/uninstall/cancel: keep the item in the drawer folder.
                restoreFolderContents(folder, info, savedOrder);
            }
        } catch (Throwable t) {
            Log.e(LawnchairRoomDb.TAG, "Failed to finalize drawer folder drag reorder", t);
            try {
                if (info != null && savedOrder != null) {
                    restoreFolderContents(folder, info, savedOrder);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    public static void finishDragEnd() {
        if (!hasPendingDragEnd) {
            return;
        }
        final Object folder = pendingDragEndFolder;
        final FolderInfo info = pendingDragEndInfo;
        hasPendingDragEnd = false;
        pendingDragEndFolder = null;
        pendingDragEndInfo = null;

        if (folder == null || folder != activeDragFolder) {
            return;
        }
        final List<ItemInfo> savedOrder = originalOrder;
        clearActiveState();
        try {
            if (info != null && savedOrder != null) {
                restoreFolderContents(folder, info, savedOrder);
            }
        } catch (Throwable t) {
            Log.w(LawnchairRoomDb.TAG, "Failed to restore drawer folder on drag end", t);
        }
    }

    private static void restoreFolderContents(Object folder, FolderInfo info, List<ItemInfo> savedOrder) {
        ArrayList<ItemInfo> contents = info.getContents();
        if (contents != null) {
            contents.clear();
            for (int i = 0; i < savedOrder.size(); i++) {
                ItemInfo item = savedOrder.get(i);
                if (item != null) {
                    item.rank = i;
                }
                contents.add(item);
            }
        }
        try {
            if (folder instanceof View && ((View) folder).getParent() != null) {
                closeFolder(folder);
            }
        } catch (Throwable t) {
            Log.w(LawnchairRoomDb.TAG, "Failed to close drawer folder after restore", t);
        }
        try {
            notifyFolderIconChanged(folder);
        } catch (Throwable t) {
            Log.w(LawnchairRoomDb.TAG, "Failed to refresh drawer folder icon after restore", t);
        }
    }

    private static void clearActiveState() {
        activeDragFolder = null;
        activeFolderId = -1;
        originalOrder = null;
        originalKeys = null;
        dragStartBypass = false;
        dropEnabledBypass = false;
        acceptDropBypass = false;
        dragExitBypass = false;
        onDropActive = false;
    }

    private static List<String> extractComponentKeys(List<ItemInfo> items) {
        List<String> keys = new ArrayList<>(items.size());
        for (int i = 0; i < items.size(); i++) {
            ItemInfo item = items.get(i);
            if (item == null) {
                continue;
            }
            ComponentName target = item.getTargetComponent();
            if (target == null || item.user == null) {
                continue;
            }
            keys.add(new ComponentKey(target, item.user).toString());
        }
        return keys;
    }

    private static void persistOrder(Context appContext, int folderId, List<String> orderedKeys) {
        LawnchairRoomDb.DbHandle handle = null;
        long now = System.currentTimeMillis();
        try {
            handle = LawnchairRoomDb.openDatabase(appContext);
            SQLiteDatabase db = handle.db;
            String folderIdStr = Integer.toString(folderId);
            db.beginTransaction();
            try {
                for (int i = 0; i < orderedKeys.size(); i++) {
                    ContentValues cv = new ContentValues();
                    cv.put("rank", i);
                    cv.put("timestamp", now);
                    db.update(
                            LawnchairRoomDb.TABLE_FOLDER_ITEMS,
                            cv,
                            "folderId = ? AND item_info = ?",
                            new String[]{folderIdStr, orderedKeys.get(i)}
                    );
                }
                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }
        } catch (Throwable t) {
            Log.e(LawnchairRoomDb.TAG, "Failed to persist drawer folder item order", t);
            LawnchairRoomDb.postToast(appContext, "Couldn't save folder order");
            return;
        } finally {
            if (handle != null) {
                handle.closeIfOwned();
            }
        }
        LawnchairRoomDb.notifyChanged(appContext);
    }
}
