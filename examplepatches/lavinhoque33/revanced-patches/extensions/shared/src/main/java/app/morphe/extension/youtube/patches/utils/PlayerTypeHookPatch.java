package app.morphe.extension.youtube.patches.utils;

import android.graphics.Rect;
import android.view.View;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import app.morphe.extension.youtube.shared.PlayerType;
import app.morphe.extension.youtube.shared.ShortsPlayerState;
import app.morphe.extension.youtube.shared.VideoState;

@SuppressWarnings("unused")
public class PlayerTypeHookPatch {

    /**
     * Number of Shorts player views attached to a window. Only accessed on the main thread.
     */
    private static int attachedShortsPlayers;

    /**
     * Shorts player views created so far. A Short next to the visible one is created ahead of time.
     * Only accessed on the main thread.
     */
    private static final List<WeakReference<View>> shortsPlayerViews = new ArrayList<>();
    private static final Rect shortsPlayerVisibleRect = new Rect();

    /**
     * Injection point.
     */
    public static void setPlayerType(@Nullable Enum<?> youTubePlayerType) {
        if (youTubePlayerType == null) return;

        PlayerType.setFromString(youTubePlayerType.name());
    }

    /**
     * Injection point.
     */
    public static void setVideoState(@Nullable Enum<?> youTubeVideoState) {
        if (youTubeVideoState == null) return;

        VideoState.setFromString(youTubeVideoState.name());
    }

    /**
     * Injection point.
     * <p>
     * Add a listener to the shorts player overlay View.
     * Triggered when a shorts player is attached or detached to Windows.
     *
     * @param view shorts player overlay (R.id.reel_watch_player).
     */
    public static void onShortsCreate(View view) {
        addShortsPlayerView(view);

        view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(@Nullable View v) {
                attachedShortsPlayers++;
                ShortsPlayerState.set(ShortsPlayerState.OPEN);
            }

            @Override
            public void onViewDetachedFromWindow(@Nullable View v) {
                // A live Short can attach another player before the first player is detached.
                attachedShortsPlayers = Math.max(0, attachedShortsPlayers - 1);
                ShortsPlayerState.set(attachedShortsPlayers > 0
                        ? ShortsPlayerState.OPEN : ShortsPlayerState.CLOSED);
            }
        });
    }

    private static void addShortsPlayerView(View view) {
        // A created view may not be attached yet, so only drop views that no longer exist.
        Iterator<WeakReference<View>> iterator = shortsPlayerViews.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().get() == null) iterator.remove();
        }

        shortsPlayerViews.add(new WeakReference<>(view));
    }

    /**
     * @return The Shorts player overlay (R.id.reel_watch_player) that shows the most of its area,
     * or null if no Short is visible. Call on the main thread.
     */
    @Nullable
    public static View getVisibleShortsPlayerView() {
        View mostVisible = null;
        long mostVisibleArea = 0;

        for (WeakReference<View> reference : shortsPlayerViews) {
            View view = reference.get();
            if (view == null || !view.isShown() || !view.getGlobalVisibleRect(shortsPlayerVisibleRect)) continue;

            long area = (long) shortsPlayerVisibleRect.width() * shortsPlayerVisibleRect.height();
            if (area > mostVisibleArea) {
                mostVisible = view;
                mostVisibleArea = area;
            }
        }

        return mostVisible;
    }

}

