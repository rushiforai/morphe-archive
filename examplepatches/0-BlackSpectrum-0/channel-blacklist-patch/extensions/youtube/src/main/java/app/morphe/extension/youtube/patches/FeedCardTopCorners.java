/*
 * Fork addition: rounds the top corners of the cards of the fifth feed card layout.
 */

package app.morphe.extension.youtube.patches;

import android.graphics.Outline;
import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.youtube.patches.utils.FeedVideoCardsPatch;

/**
 * The card is clipped to a rounded rectangle that starts at the top of its thumbnail and ends below the card,
 * so only the top corners are affected. Nothing is painted, so it works with every theme and page color.
 */
@SuppressWarnings("unused")
public final class FeedCardTopCorners implements View.OnAttachStateChangeListener {

    /** Change this if the top corners do not look the same as the bottom ones. */
    private static final int CORNER_RADIUS_DP = 12;
    /** A narrower thumbnail is beside the texts, and is already rounded. */
    private static final float MIN_THUMBNAIL_OF_WIDTH = 0.85f;

    public static final boolean ENABLED = FeedCardLayoutPatch.roundsTopCorners();

    /** Used only on the main thread. */
    private static final Map<View, FeedCardTopCorners> cards = new WeakHashMap<>();

    private final ViewOutlineProvider previousProvider;
    private final boolean previousClip;
    private final Rect thumbnail = new Rect();

    private FeedCardTopCorners(View host) {
        previousProvider = host.getOutlineProvider();
        previousClip = host.getClipToOutline();
        host.addOnAttachStateChangeListener(this);
    }

    /**
     * Injection point, called by {@link FeedVideoCardsPatch} on the main thread after a root card is laid out.
     *
     * @param videoCard If the host is a full width video card.
     */
    public static void onCardLaidOut(ViewGroup host, @Nullable String videoId, boolean videoCard) {
        if (!ENABLED) {
            return;
        }
        try {
            FeedCardTopCorners corners = cards.get(host);
            Rect found = videoCard && videoId != null
                    ? FeedViewCountPatch.findThumbnailFrame(host).thumbnail()
                    : null;
            if (found == null || found.width() < host.getWidth() * MIN_THUMBNAIL_OF_WIDTH) {
                // While the card is laid out again, its video can be not found for a moment.
                if (corners != null && !(videoCard && videoId == null && FeedVideoCardsPatch.isRetryPending(host))) {
                    corners.restore(host);
                    host.removeOnAttachStateChangeListener(corners);
                    cards.remove(host);
                }
                return;
            }
            if (corners == null) {
                corners = new FeedCardTopCorners(host);
                cards.put(host, corners);
            }
            corners.apply(host, found);
        } catch (Exception ex) {
            Logger.printException(() -> "Top corners failure", ex);
        }
    }

    private void apply(View host, Rect bounds) {
        thumbnail.set(bounds);
        final int radius = Math.round(CORNER_RADIUS_DP * host.getResources().getDisplayMetrics().density);
        host.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(thumbnail.left, thumbnail.top, thumbnail.right,
                        view.getHeight() + 2 * radius, radius);
            }
        });
        host.setClipToOutline(true);
        host.invalidateOutline();
    }

    private void restore(View host) {
        host.setOutlineProvider(previousProvider);
        host.setClipToOutline(previousClip);
    }

    @Override
    public void onViewAttachedToWindow(@NonNull View view) {
        // Litho can reuse the view for other content, which is checked before it is clipped again.
        if (view instanceof ViewGroup host) {
            FeedVideoCardsPatch.requestUpdate(host);
        }
    }

    @Override
    public void onViewDetachedFromWindow(@NonNull View view) {
        restore(view);
    }
}
