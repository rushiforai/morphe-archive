package app.southstar21.extension.youtubemusic.player;

import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

import java.lang.ref.WeakReference;

import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;
import app.southstar21.extension.youtubemusic.settings.Settings;

/**
 * Player tweaks: the size of the covers in Up next, half open or full. The rows are YouTube Music's
 * own views, the cover filling a frame of a fixed size: each row's frame gets the chosen size as the
 * row is added to the list, and the row grows to fit.
 */
final class QueueCovers {
    /** In dp; YouTube Music's is 48. */
    private static final int[] SIZES = {48, 56, 64, 72};
    private static WeakReference<ViewGroup> watched = new WeakReference<>(null);

    private QueueCovers() {
    }

    /** Looks for the list again (it's built as Up next first opens), and sizes the rows it has. */
    static void apply(View root) {
        ViewGroup list = watched.get();
        if (list == null || !list.isAttachedToWindow()) {
            View found = AlbumArt.find(root, PlayerTweaksPatch.queueListId);
            if (!(found instanceof ViewGroup)) return;
            list = (ViewGroup) found;
            watched = new WeakReference<>(list);
            list.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
                @Override
                public void onChildViewAdded(View parent, View row) {
                    size(row);
                }

                @Override
                public void onChildViewRemoved(View parent, View row) {
                }
            });
        }
        for (int i = 0; i < list.getChildCount(); i++) size(list.getChildAt(i));
    }

    private static void size(View row) {
        try {
            View frame = AlbumArt.find(row, PlayerTweaksPatch.queueCoverId);
            ViewGroup.LayoutParams params = frame == null ? null : frame.getLayoutParams();
            if (params == null) return;
            int choice = Settings.queueCoverSize();
            int size = Dims.dp(AlbumArt.density, SIZES[choice >= 0 && choice < SIZES.length ? choice : 0]);
            if (params.width == size && params.height == size || !ours(params.width) || !ours(params.height)) return;
            params.width = size;
            params.height = size;
            frame.setLayoutParams(params);
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Up next covers", t);
        }
    }

    /** Whether it's one of the sizes above, so a row built another way is left alone. */
    private static boolean ours(int size) {
        for (int dp : SIZES) if (Math.abs(size - Dims.dp(AlbumArt.density, dp)) <= 1) return true;
        return false;
    }
}
