package io.github.forsigh.waze.extension.audioapps;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.media.MediaDescription;
import android.media.browse.MediaBrowser;
import android.util.Log;
import android.view.View;
import android.view.ViewParent;

import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Folders in Waze's "Show list" for the picked apps.
 *
 * Waze reads two levels of an app's library: the folders at its top level become groups, and a group
 * keeps only the items that can be played. A media app built for Android Auto nests deeper (Library >
 * Playlists > a playlist > its songs), so most groups came up empty. Here a sub-folder is kept as a
 * row; a tap on it shows that folder in the same list, with a "Back" row on top.
 *
 * The items are Waze's own copy of the support library's MediaBrowserCompat.MediaItem, whose public
 * API Waze keeps unobfuscated; they are reached by reflection since the extension cannot link to it.
 */
public final class Folders {

    private static final String TAG = "AudioApps";
    private static final String COMPAT_ITEM = "android.support.v4.media.MediaBrowserCompat$MediaItem";
    /** Media id of the Back row; no app uses it. */
    static final String BACK_ID = "io.github.forsigh.waze.audioapps.back";

    private static final Object LOCK = new Object();
    /** The folders shown as rows, by media id: the app's original (browsable) item. */
    private static final Map<String, Object> ROWS = new HashMap<>();
    /** The folders opened, innermost last. Empty: the app's own top level is shown. */
    private static final ArrayDeque<Object> PATH = new ArrayDeque<>();
    /** The app's top level as it last loaded, to come back to. */
    private static List<Object> top;
    /** The app whose folders are in {@link #ROWS}. */
    private static String app;
    /** The Back row's picture (a row without one keeps the picture of the row its view showed before). */
    private static Bitmap backIcon;

    private Folders() {
    }

    /**
     * A group's content arrived (Waze then drops what cannot be played). For a picked app, each
     * sub-folder comes back as a playable copy, which Waze lists as a row.
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static List folderRows(String packageName, List children) {
        if (children == null || !AudioApps.isCustom(packageName)) return children;
        try {
            List out = new ArrayList(children.size());
            for (Object item : children) {
                if (item != null && is(item, "isBrowsable") && !is(item, "isPlayable")) {
                    Object row = copy(describe(item), MediaBrowser.MediaItem.FLAG_PLAYABLE);
                    synchronized (LOCK) {
                        ROWS.put(mediaId(item), item);
                    }
                    out.add(row);
                } else {
                    out.add(item);
                }
            }
            return out;
        } catch (Throwable t) {
            Log.w(TAG, "folders: rows kept as Waze has them", t);
            return children;
        }
    }

    /**
     * The list's top level arrived. One of ours (it starts with the Back row) goes through as it is;
     * the app's own is kept to come back to, and shows its top level again. Another app's top level
     * forgets the folders known so far: it may use the same media ids.
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static List topLoaded(String packageName, List children) {
        if (children == null || !AudioApps.isCustom(packageName)) return children;
        if (!children.isEmpty() && BACK_ID.equals(safeId(children.get(0)))) return children;
        synchronized (LOCK) {
            top = new ArrayList<>(children);
            PATH.clear();
            if (!packageName.equals(app)) ROWS.clear();
            app = packageName;
        }
        return children;
    }

    /**
     * A row of the list was tapped. Returns the top level to show instead of playing it (a folder row
     * or the Back row), or null to let Waze play the item. The list then scrolls back to its top, where
     * the Back row is.
     */
    public static List tap(Object item, View row) {
        List level = open(item);
        if (level != null) scrollToTop(row);
        return level;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static List open(Object item) {
        String id = safeId(item);
        if (id == null) return null;
        try {
            synchronized (LOCK) {
                Object folder;
                if (BACK_ID.equals(id)) {
                    PATH.pollLast();
                    folder = PATH.peekLast();
                    if (folder == null) return top != null ? new ArrayList(top) : null;
                } else {
                    folder = ROWS.get(id);
                    if (folder == null) return null;
                    PATH.addLast(folder);
                }
                // The folder becomes the only group, under the Back row (a playable item, which Waze
                // puts in its untitled group on top).
                List level = new ArrayList(2);
                level.add(back());
                level.add(folder);
                return level;
            }
        } catch (Throwable t) {
            Log.w(TAG, "folders: cannot open " + id, t);
            return null;
        }
    }

    /** Scrolls the list holding the row (its nearest RecyclerView) to its top; nothing else moves. */
    private static void scrollToTop(View row) {
        try {
            for (ViewParent parent = row == null ? null : row.getParent(); parent instanceof View;
                 parent = parent.getParent()) {
                if (!isRecyclerView(parent.getClass())) continue;
                View list = (View) parent;
                if (list.canScrollVertically(-1)) list.scrollBy(0, -1_000_000);
                return;
            }
        } catch (Throwable t) {
            Log.w(TAG, "folders: list not scrolled up", t);
        }
    }

    private static boolean isRecyclerView(Class<?> type) {
        for (; type != null; type = type.getSuperclass()) {
            if (type.getName().endsWith(".RecyclerView")) return true;
        }
        return false;
    }

    // region media items

    private static Object back() throws Exception {
        MediaDescription description = new MediaDescription.Builder()
                .setMediaId(BACK_ID)
                .setTitle(Texts.back())
                .setIconBitmap(backIcon())
                .build();
        return copy(description, MediaBrowser.MediaItem.FLAG_PLAYABLE);
    }

    /** A left arrow on the grey of Waze's own placeholder. */
    private static synchronized Bitmap backIcon() {
        if (backIcon != null) return backIcon;
        int size = 192;
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(Color.rgb(0x5B, 0x5B, 0x5B));
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(size / 12f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        Path arrow = new Path();
        arrow.moveTo(size * 0.70f, size / 2f);
        arrow.lineTo(size * 0.30f, size / 2f);
        arrow.moveTo(size * 0.46f, size * 0.34f);
        arrow.lineTo(size * 0.30f, size / 2f);
        arrow.lineTo(size * 0.46f, size * 0.66f);
        canvas.drawPath(arrow, paint);
        backIcon = bitmap;
        return bitmap;
    }

    /** The framework description behind a support item. */
    private static MediaDescription describe(Object item) throws Exception {
        Object description = item.getClass().getMethod("getDescription").invoke(item);
        return (MediaDescription) description.getClass().getMethod("getMediaDescription").invoke(description);
    }

    /** A support item (Waze's class) from a framework description and flags. */
    private static Object copy(MediaDescription description, int flags) throws Exception {
        Method from = Class.forName(COMPAT_ITEM).getMethod("fromMediaItem", Object.class);
        return from.invoke(null, new MediaBrowser.MediaItem(description, flags));
    }

    private static boolean is(Object item, String flag) throws Exception {
        return (Boolean) item.getClass().getMethod(flag).invoke(item);
    }

    private static String mediaId(Object item) throws Exception {
        return (String) item.getClass().getMethod("getMediaId").invoke(item);
    }

    private static String safeId(Object item) {
        try {
            return item == null ? null : mediaId(item);
        } catch (Throwable t) {
            return null;
        }
    }

    // endregion
}
