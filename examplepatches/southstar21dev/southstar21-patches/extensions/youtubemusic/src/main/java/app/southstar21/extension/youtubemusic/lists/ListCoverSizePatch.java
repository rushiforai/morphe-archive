package app.southstar21.extension.youtubemusic.lists;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import android.util.Log;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;

import java.lang.ref.WeakReference;

import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;
import app.southstar21.extension.youtubemusic.settings.Settings;

/**
 * List cover size: the covers on the left of songs in playlists (and of the other rows built the
 * same way, like the library's list) are bigger.
 * <p>
 * Rows in a list keep their layout's cover size (two_column_item_image_size, 48 dp). Each time
 * one is filled in, the cover's frame and its overlay (the play button and the playing bars) get
 * the chosen size; the image follows the frame and the row grows to fit. Rows in carousels,
 * which have a fixed width and a size of their own, are left alone, and so are rows in search
 * (its suggestions and its results, the Downloads tab included), which keep YouTube Music's size.
 */
@SuppressWarnings("unused")
public final class ListCoverSizePatch {
    /** The choices, by their size against YouTube Music's own (48 dp). */
    public static final String[] SIZE_NAMES = {"Default", "Large", "Larger", "Largest"};
    private static final float[] SCALES = {1f, 56f / 48f, 64f / 48f, 72f / 48f};
    private static final String PACKAGE = "com.google.android.apps.youtube.music";

    private static boolean resolved;
    private static int coverId;
    private static int overlayId;
    private static int defaultSize;
    /** Search's suggestions, and its results page's top bar (with the results' tabs below it). */
    private static int suggestionsId, resultsId;
    /** The search views last found, and when the window was last looked through for them. */
    private static WeakReference<View> suggestions = new WeakReference<>(null);
    private static WeakReference<View> results = new WeakReference<>(null);
    private static long lastLook;
    /** How often, at most, the window is looked through for search's lists. */
    private static final long LOOK_MS = 300;

    private ListCoverSizePatch() {
    }

    /** The patch makes this return true. */
    public static boolean isIncluded() {
        return false;
    }

    /** Called by the patch on the UI thread once a song row is filled in, with the row. */
    public static void onRowBound(View row) {
        try {
            if (!isIncluded() || row == null) return;
            ViewGroup.LayoutParams rowParams = row.getLayoutParams();
            if (rowParams != null && rowParams.width != ViewGroup.LayoutParams.MATCH_PARENT) return;
            if (!resolve(row.getContext())) return;
            int choice = Settings.listCoverSize();
            if (choice < 0 || choice >= SCALES.length) choice = 0;
            // Search keeps YouTube Music's size (a row may come back from another list).
            if (choice != 0 && inSearch(row)) choice = 0;
            int size = Math.round(defaultSize * SCALES[choice]);
            resize(row.findViewById(coverId), size);
            resizeTree(row.findViewById(overlayId), size, 3);
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "List cover size", t);
        }
    }

    /** Gives the view the size, if it has one of the sizes this hands out (else it's a row of another kind). */
    private static void resize(View view, int size) {
        if (view == null) return;
        ViewGroup.LayoutParams params = view.getLayoutParams();
        if (params == null || params.width == size && params.height == size) return;
        if (!isOurs(params.width) || !isOurs(params.height)) return;
        params.width = size;
        params.height = size;
        view.setLayoutParams(params);
    }

    /**
     * The overlay's frame and what YouTube Music puts in it (the play button, the playing bars),
     * which it sizes to the cover's default size.
     */
    private static void resizeTree(View view, int size, int depth) {
        if (view == null) return;
        resize(view, size);
        if (depth <= 1 || !(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) resizeTree(group.getChildAt(i), size, depth - 1);
    }

    /**
     * Whether the row is in one of search's lists: whether search (its suggestions, or its
     * results page) is on screen. A row is mostly filled in before it's added to its list, and
     * no other list fills in rows meanwhile. (The results' list has an id other pages use too.)
     */
    private static boolean inSearch(View row) {
        if (onScreen(suggestions.get()) || onScreen(results.get())) return true;
        // Looked for again now and then: each look walks the window's views.
        long now = SystemClock.uptimeMillis();
        if (now - lastLook < LOOK_MS) return false;
        lastLook = now;
        Activity activity = activityOf(row.getContext());
        if (activity == null) return false;
        View decor = activity.getWindow().getDecorView();
        View found = suggestionsId == 0 ? null : decor.findViewById(suggestionsId);
        if (found != null) suggestions = new WeakReference<>(found);
        boolean shown = onScreen(found);
        found = resultsId == 0 ? null : decor.findViewById(resultsId);
        if (found != null) results = new WeakReference<>(found);
        return shown || onScreen(found);
    }

    private static boolean onScreen(View view) {
        return view != null && view.isAttachedToWindow() && view.isShown();
    }

    private static Activity activityOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    private static boolean isOurs(int size) {
        for (float scale : SCALES) {
            if (size == Math.round(defaultSize * scale)) return true;
        }
        return false;
    }

    private static boolean resolve(Context context) {
        if (resolved) return defaultSize > 0;
        resolved = true;
        Resources resources = context.getResources();
        String renamed = context.getPackageName();
        coverId = identifier(resources, renamed, "thumbnail_parent", "id");
        overlayId = identifier(resources, renamed, "thumbnail_overlay_parent", "id");
        suggestionsId = identifier(resources, renamed, "suggestions_container", "id");
        resultsId = identifier(resources, renamed, "search_result_toolbar", "id");
        int dimen = identifier(resources, renamed, "two_column_item_image_size", "dimen");
        if (coverId == 0 || overlayId == 0 || dimen == 0) return false;
        defaultSize = resources.getDimensionPixelSize(dimen);
        return defaultSize > 0;
    }

    /** Resources may keep the original package name when the app was renamed (GmsCore support). */
    private static int identifier(Resources resources, String renamed, String name, String type) {
        int id = resources.getIdentifier(name, type, PACKAGE);
        return id != 0 ? id : resources.getIdentifier(name, type, renamed);
    }
}
