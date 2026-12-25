/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5754
 *
 * Ported from Morphe commits ced778eb2c8037d5fd076c5fcd4aa6477229224e (perajoke) and
 * dd97d93628a3feb7bc8758139b01fbe42a532778 (RAMiK).
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavinhoque33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches;

import static app.morphe.extension.shared.utils.StringRef.str;
import static app.morphe.extension.youtube.settings.YouTubeActivityHook.useBoldFlyoutIcons;

import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.View;

import androidx.annotation.Nullable;

import com.facebook.litho.ComponentHost;

import java.util.Collections;
import java.util.List;

import app.morphe.extension.shared.patches.WatchHistoryPatch.WatchHistoryType;
import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceType;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.MarkAsWatchedFlyoutPolicy.Evidence;
import app.morphe.extension.youtube.patches.MarkAsWatchedMenuTracker.Click;
import app.morphe.extension.youtube.patches.components.PlayerFlyoutMenuFilter;
import app.morphe.extension.youtube.patches.general.DownloadActionsPatch;
import app.morphe.extension.youtube.patches.utils.FeedVideoCardsPatch;
import app.morphe.extension.youtube.patches.utils.NativeFeedCard;
import app.morphe.extension.youtube.patches.utils.FlyoutUtils;
import app.morphe.extension.youtube.patches.utils.requests.MarkWatchedRequest;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.RootView;

/**
 * Mark as watched item of the menu of feed videos. Tapping it adds the video of the menu to the watch history of
 * the account without playing it, the same request the downloads use.
 * <p>
 * The item is only added to the menu that the menu button of a video card opened. The app sends the video of
 * a feed button before it knows if a menu follows, so the click is followed to the first menu that is created
 * after it, see {@link MarkAsWatchedMenuTracker}, and the video of the click must be the video the card shows,
 * see {@link MarkAsWatchedFlyoutPolicy}. When the menu cannot be tied to its click, there is no item.
 * <p>
 * The signed in, incognito, Ghost and blocked watch history rules are those of {@link MarkWatchedRequest},
 * which decides again when the item is tapped.
 */
public final class MarkAsWatchedFlyoutButton {

    private static final String BROWSE_ID_HISTORY = "FEhistory";

    private static final String ICON_NAME = "yt_outline_check_circle_black_24";
    private static final String BOLD_ICON_NAME = "yt_outline_experimental_check_circle_vd_theme_24";

    private static final MarkAsWatchedMenuTracker tracker = new MarkAsWatchedMenuTracker();

    /**
     * The switch has no effect while the watch history is blocked, because the request is never sent then.
     */
    public static final class SwitchAvailability implements Setting.Availability {
        @Override
        public boolean isAvailable() {
            return BaseSettings.WATCH_HISTORY_TYPE.get() != WatchHistoryType.BLOCK;
        }

        @Override
        public List<Setting<?>> getParentSettings() {
            return Collections.singletonList(BaseSettings.WATCH_HISTORY_TYPE);
        }
    }

    private MarkAsWatchedFlyoutButton() {
    }

    public static boolean isEnabled() {
        return FeedVideoActionsPatch.isPatchIncluded() && Settings.MARK_AS_WATCHED_FLYOUT_BUTTON.get();
    }

    /**
     * Called by {@link FlyoutUtils} when the payload of a feed button starts, before its ids are found.
     */
    public static void onPayloadStart() {
        if (isEnabled()) {
            tracker.onPayloadStart();
        }
    }

    /**
     * Called by {@link FlyoutUtils} when the payload is the buffer of a feed element.
     * The payloads of the full watch history and of playlists are typed messages, which never call this.
     */
    public static void onPayloadBuffer() {
        if (isEnabled()) {
            tracker.onPayloadBuffer();
        }
    }

    /**
     * Called by {@link FeedVideoActionsPatch} when a feed button was clicked and its ids are found.
     * Not every such button opens a menu, such as the comment button of posts.
     */
    public static void onFeedClick(@Nullable View sender) {
        if (!isEnabled()) return;
        String id = DownloadActionsPatch.getFlyoutVideoId();
        View nativeRoot = NativeFeedCard.consumeMenu(id);
        if (nativeRoot != null) {
            tracker.onPayloadBuffer();
            tracker.onClick(nativeRoot, id, SystemClock.uptimeMillis());
        } else if (sender != null && !(sender instanceof NativeFeedCard.Owner)) {
            tracker.onClick(sender, id, SystemClock.uptimeMillis());
        }
    }

    /**
     * Called by {@link FlyoutUtils} when a menu or a bottom sheet is created, which can be any of the app.
     * The menu is bound to its click if everything says it is the menu of that video, and bound to nothing otherwise.
     */
    public static void onFlyoutCreated(Object flyoutPanel) {
        if (!isEnabled()) {
            return;
        }
        try {
            Click click = tracker.consumeClick(SystemClock.uptimeMillis());
            if (click == null) {
                Logger.printDebug(() -> "Mark as watched: the menu has no feed click");
                return;
            }

            Evidence evidence = new Evidence(
                    click.videoId(),
                    DownloadActionsPatch.getFlyoutVideoId(),
                    click.feedPayload(),
                    cardShowsVideo(click.sender(), click.videoId()),
                    click.ageMs()
            );
            if (MarkAsWatchedFlyoutPolicy.isConfirmed(evidence)) {
                tracker.bind(flyoutPanel, click.videoId());
            } else {
                Logger.printDebug(() -> "Mark as watched: the menu is not confirmed: " + evidence);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "onFlyoutCreated failure", ex);
        }
    }

    /**
     * Called by {@link FlyoutUtils} when the last menu is gone.
     */
    public static void onFlyoutsReset() {
        tracker.clearBinding();
    }

    /**
     * Called by {@link FlyoutUtils} for every menu, before the menu items are added.
     * The click uses the video of the menu, never the one that plays.
     *
     * @param shortsMenu If the payload of the menu is of a Short.
     * @return The index of the next item, which is the given one if no item was added.
     */
    public static int addFlyoutButton(Object flyoutPanel, int index, boolean shortsMenu) {
        try {
            final String videoId = DownloadActionsPatch.getFlyoutVideoId();
            if (!tracker.isBound(flyoutPanel, videoId)) {
                return index;
            }
            if (shortsMenu || RootView.isShortsActive() || PlayerFlyoutMenuFilter.getTopFlyoutMenuVisible()) {
                return index;
            }
            // Videos of the watch history are watched already.
            if (DownloadActionsPatch.isMyTabHistoryFlyout() || BROWSE_ID_HISTORY.equals(RootView.getBrowseId())) {
                return index;
            }
            if (!MarkWatchedRequest.canMarkManually(videoId)) {
                return index;
            }

            final int nextIndex = FlyoutUtils.addFlyoutButton(
                    flyoutPanel,
                    getIcon(),
                    str("morphe_mark_as_watched_flyout_action"),
                    v -> markAsWatched(videoId),
                    index
            );
            return nextIndex < 0 ? index : nextIndex;
        } catch (Exception ex) {
            Logger.printException(() -> "addFlyoutButton failure", ex);
            return index;
        }
    }

    private static void markAsWatched(String videoId) {
        FlyoutUtils.dismissFlyout();

        // The request decides again with the state of now, the menu can be open for a while.
        MarkWatchedRequest.markManually(videoId, marked -> Utils.showToastShort(str(marked
                ? "morphe_mark_as_watched_done"
                : "morphe_mark_as_watched_failed")));
    }

    /**
     * @param sender The view of the click, which must be the menu button of a card of one video that shows
     *               the video of the click. The card is found by its own texts, which are not the ids
     *               of the payload. Posts with an image are shaped like videos, and the buttons below the
     *               image are not the menu. Mixes and playlists show no duration, so they are no video.
     */
    private static boolean cardShowsVideo(@Nullable Object sender, String videoId) {
        if (!(sender instanceof View view) || !view.isAttachedToWindow()) {
            return false;
        }

        if (view instanceof NativeFeedCard.Owner) return videoId.equals(NativeFeedCard.id(view));
        ComponentHost root = FeedVideoCardsPatch.findTappedRootHost(view);
        if (root == null || !FeedVideoCardsPatch.isVideoShaped(root)
                || !FeedVideoActionsPatch.isMenuButton(root, view)) {
            return false;
        }

        String cardVideoId = FeedVideoCardsPatch.findVideoId(root);
        if (cardVideoId == null) {
            // The texts of the card are not drawn, but its description is.
            cardVideoId = FeedVideoCardsPatch.findVideoIdByDescription(root);
        }
        return videoId.equals(cardVideoId);
    }

    /**
     * The bold icon is not in every app version that uses bold icons, the regular one is.
     */
    @Nullable
    private static Drawable getIcon() {
        if (useBoldFlyoutIcons() && ResourceUtils.getIdentifier(BOLD_ICON_NAME, ResourceType.DRAWABLE) != 0) {
            return ResourceUtils.getDrawable(BOLD_ICON_NAME);
        }
        return ResourceUtils.getDrawable(ICON_NAME);
    }
}
