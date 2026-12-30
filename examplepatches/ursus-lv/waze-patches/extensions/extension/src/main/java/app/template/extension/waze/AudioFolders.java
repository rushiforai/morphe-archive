package app.template.extension.waze;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.media.MediaDescription;
import android.media.browse.MediaBrowser;
import android.util.Log;
import android.view.View;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Opens folders in the list of Waze's audio player.
 *
 * Waze shows the folders of an app as titles, with only the playable items of each. Most apps have
 * more levels, such as Library, Playlists and a playlist. The patch shows the folders in a folder as
 * items, and a tap on one shows it as the only folder of the app, below a "Back" item.
 *
 * Only for the apps that the user picked. Everything runs on the main thread. The class of the items is
 * not minified.
 */
@SuppressWarnings("unused")
public final class AudioFolders {
    private static final String TAG = "AudioFolders";
    private static final String ITEM = "android.support.v4.media.MediaBrowserCompat$MediaItem";
    private static final String BACK = "morphe_back";

    /** The connection that the fields below are for. */
    private static Object connection;
    /** What the app has at its top. */
    private static List<Object> top;
    /** The folders that are shown as items. */
    private static final Map<String, Object> folders = new HashMap<>();
    /** The opened folders, with the one that is shown last. */
    private static final Deque<Object> opened = new ArrayDeque<>();
    /** Whether the patch shows a folder, instead of the app its top. */
    private static boolean isOpening;

    private AudioFolders() {
    }

    /** Called by the patch when Waze gets the top of an app. */
    public static void onTop(Object callback, List<Object> items) {
        if (isOpening || items == null) return;
        try {
            Object current = WazeTypes.property(callback, "TopCallback.connection");
            if (!AudioApps.isActive(current)) return;
            connection = current;
            top = new ArrayList<>(items);
            folders.clear();
            opened.clear();
        } catch (Throwable t) {
            Log.e(TAG, "Could not read the top", t);
        }
    }

    /** Called by the patch when Waze gets what is in a folder. Returns what Waze has to show. */
    public static List<Object> onFolder(Object callback, List<Object> items) {
        try {
            Object current = WazeTypes.property(
                    WazeTypes.property(callback, "FolderCallback.folder"), "Folder.connection");
            if (current != connection || !AudioApps.isActive(current)) return items;
            List<Object> result = new ArrayList<>();
            for (Object item : items) {
                String id = item == null ? null : id(item);
                if (id != null && is(item, "isBrowsable") && !is(item, "isPlayable")) {
                    folders.put(id, item);
                    result.add(playable(describe(item)));
                } else if (item != null) {
                    result.add(item);
                }
            }
            return result;
        } catch (Throwable t) {
            Log.e(TAG, "Could not show the folders", t);
            return items;
        }
    }

    /** Called by the patch when an item is tapped. Returns if that was a folder. */
    public static boolean open(Object listener, View view) {
        try {
            String id = id(WazeTypes.property(listener, "ItemTap.item"));
            boolean isBack = BACK.equals(id);
            Object folder = folders.get(id);
            if (!isBack && folder == null) return false;

            // From the item to its list, and then to the player and its connection.
            Object list = WazeTypes.property(
                    WazeTypes.property(listener, "ItemTap.view"), "ItemView.list");
            Object current = WazeTypes.property(
                    WazeTypes.property(list, "ItemList.player"), "Player.connection");
            if (current == null || current != connection) return isBack;
            // Without a media browser Waze can't ask for the folder.
            if (WazeTypes.property(current, "Connection.browser") == null) return true;

            if (isBack) opened.pollLast();
            else opened.addLast(folder);
            List<Object> level = new ArrayList<>();
            if (opened.isEmpty()) {
                level.addAll(top);
            } else {
                level.add(back());
                level.add(opened.peekLast());
            }
            // The next level starts at its first item.
            if (view.getParent() instanceof View) {
                View scroll = (View) view.getParent();
                if (scroll.canScrollVertically(-1)) scroll.scrollBy(0, -1_000_000);
            }
            show(current, level);
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "Could not open the folder", t);
            return true;
        }
    }

    /** Gives Waze the items as if they were the top of the app. */
    private static void show(Object current, List<Object> level) throws Exception {
        Object callback = WazeTypes.property(current, "Connection.topCallback");
        java.lang.reflect.Method method = callback.getClass()
                .getMethod(WazeNames.get("TopCallback.onItems"), List.class);
        method.setAccessible(true);
        isOpening = true;
        try {
            method.invoke(callback, level);
        } finally {
            isOpening = false;
        }
    }

    private static Object back() throws Exception {
        return playable(new MediaDescription.Builder().setMediaId(BACK).setTitle("Back")
                .setIconBitmap(icon("M 19 12 L 5 12 M 11 6 L 5 12 L 11 18")).build());
    }

    /** Waze keeps the picture of another item for an item without one. */
    private static MediaDescription describe(Object folder) throws Exception {
        Object compat = WazeTypes.call(folder, "getDescription");
        MediaDescription description =
                (MediaDescription) WazeTypes.call(compat, "getMediaDescription");
        if (description.getIconBitmap() != null || description.getIconUri() != null) {
            return description;
        }
        return new MediaDescription.Builder().setMediaId(description.getMediaId())
                .setTitle(description.getTitle()).setIconBitmap(icon(PatchIcon.FOLDER)).build();
    }

    private static Bitmap icon(String shape) {
        int size = 192;
        int space = size / 4;
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(0xFF4A4E55);
        PatchIcon icon = new PatchIcon(shape, 0xFFFFFFFF, size);
        icon.setBounds(space, space, size - space, size - space);
        icon.draw(canvas);
        return bitmap;
    }

    private static Object playable(MediaDescription description) throws Exception {
        return Class.forName(ITEM).getMethod("fromMediaItem", Object.class).invoke(null,
                new MediaBrowser.MediaItem(description, MediaBrowser.MediaItem.FLAG_PLAYABLE));
    }

    private static String id(Object item) throws Exception {
        return (String) WazeTypes.call(item, "getMediaId");
    }

    private static boolean is(Object item, String method) throws Exception {
        return (Boolean) WazeTypes.call(item, method);
    }
}
