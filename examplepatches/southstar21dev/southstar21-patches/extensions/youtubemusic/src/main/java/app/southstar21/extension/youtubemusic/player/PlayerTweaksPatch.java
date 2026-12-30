package app.southstar21.extension.youtubemusic.player;

import android.app.Activity;
import android.graphics.Paint;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewTreeObserver;

import java.lang.ref.WeakReference;

import app.southstar21.extension.youtubemusic.Res;
import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;
import app.southstar21.extension.youtubemusic.settings.Settings;

/**
 * Player tweaks: buttons under the song with only their icons, no album art in the player or
 * the mini player, the album art's size in both, bigger times under the seek bar, the player
 * staying open when a mix is started from it, and seeking from the mini player (a long press
 * on its previous and next buttons, or a drag along its progress line).
 * <p>
 * The buttons under the song (like, lyrics, comments, save, share, download, mix) are built by
 * YouTube Music's server driven UI (Litho), which draws the labels itself; there's no label view
 * to hide. Every text it builds passes through {@link #lithoText}, which leaves the labels of
 * this bar empty, and every layout style through {@link #layoutStyle}, which drops the labels'
 * margin and the buttons' minimum width, so each button is laid out around its icon.
 */
@SuppressWarnings("unused")
public final class PlayerTweaksPatch {
    /** The time sizes, in the menu's order. */
    public static final String[] TIME_SIZE_NAMES = {"Default", "Large", "Extra large"};
    public static final String[] PROGRESS_BAR_NAMES = {"Default", "Thick", "Thicker"};

    /** The sizes of the player's buttons, in the menu's order. */
    public static final String[] BUTTON_SIZE_NAMES = {"Small", "Default", "Large"};

    /** The sizes of the covers in Up next, in the menu's order. */
    public static final String[] QUEUE_COVER_NAMES = {"Default", "Large", "Larger", "Largest"};

    /** The album art's sizes in the full player, in the menu's order. */
    public static final String[] COVER_SIZE_NAMES = {"Default", "90%", "80%", "70%"};

    /** The mini player's album art sizes, in the menu's order; YouTube Music's is 48dp. */
    public static final String[] MINI_COVER_SIZE_NAMES = {"Small", "Default", "Large"};

    /** How far a long press on the mini player's previous and next buttons skips. */
    public static final String[] SEEK_NAMES = {"Off", "5 s", "10 s", "15 s"};

    static WeakReference<Activity> installedOn = new WeakReference<>(null);
    static boolean layoutPending = true;

    static int coverId, pagerId, thumbnailId, spacerId, actionBarId, timeBarId;
    static int miniPlayerId, miniPagerId, swipeArtId, previousId, nextId;
    static int fullPreviousId, fullNextId, controlsId, queueListId, queueCoverId, castContainerId, toggleId, watchPlayerId;
    static int scrimTopId, playerPageId;
    static int shuffleId, loopId, topControlsId, collapseId, podcastSpeedId, podcastSpeedTextId;

    /** The player's last state, by its enum name (MINIMIZED, MAXIMIZED_NOW_PLAYING...). */
    static String playerState = "MINIMIZED";

    static WeakReference<View> actionBar = new WeakReference<>(null);
    static final int[] location = new int[2];

    private PlayerTweaksPatch() {
    }

    /** The patch makes this return true. */
    public static boolean isIncluded() {
        return false;
    }

    /** Whether the mini player's album art is hidden (the Liquid Glass dock makes no room for it then). */
    public static boolean miniCoverHidden() {
        return isIncluded() && Settings.hideMiniCover();
    }

    /**
     * The full player is open, with nothing over it. By where it is: YouTube Music 9.51.51 only says
     * so when a tap opens or closes it, not for a swipe.
     */
    static boolean playerOpen() {
        View cover = AlbumArt.cover();
        View page = cover == null ? null : AlbumArt.find(cover.getRootView(), playerPageId);
        View player = page == null ? null : AlbumArt.find(page, watchPlayerId);
        if (player == null) return "MAXIMIZED_NOW_PLAYING".equals(playerState);
        // With the queue pulled all the way up over it, the art is a small one at the top.
        return page.isShown() && down(page) < 0.125f && player.getWidth() > page.getWidth() / 2;
    }

    /** The mini player is at the bottom, with the full player closed. */
    static boolean playerClosed() {
        View mini = AlbumArt.miniPlayer();
        View page = mini == null ? null : AlbumArt.find(mini.getRootView(), playerPageId);
        return page == null ? "MINIMIZED".equals(playerState) : down(page) > 0.5f;
    }

    /** How far down the window {@code page} starts: 0 at its top, 1 at its bottom. */
    private static float down(View page) {
        page.getLocationOnScreen(location);
        int top = location[1];
        View root = page.getRootView();
        root.getLocationOnScreen(location);
        return (top - location[1]) / (float) Math.max(1, root.getHeight());
    }

    /** For Liquid Glass: the chosen size of the player's play, previous and next buttons, against YouTube Music's. */
    public static float buttonScale() {
        return isIncluded() ? ButtonSize.scale() : 1f;
    }

    /** Called by YouTubeMusicHooks whenever the main activity gains or loses focus. */
    public static void onMainActivityReady(Activity activity) {
        try {
            AutoPlay.onFocus(activity);
            SpinningCover.onFocus(activity);
            if (installedOn.get() == activity) return;
            installedOn = new WeakReference<>(activity);
            coverId = Res.id(activity, "watch_fragment_container");
            pagerId = Res.id(activity, "player_view_pager_container");
            thumbnailId = Res.id(activity, "player_thumbnail");
            scrimTopId = Res.id(activity, "player_page_scrim_top");
            playerPageId = Res.id(activity, "player_page");
            spacerId = Res.id(activity, "mini_player_watch_fragment_spacer");
            actionBarId = Res.id(activity, "video_action_bar");
            timeBarId = Res.id(activity, "time_bar");
            miniPlayerId = Res.id(activity, "mini_player");
            miniPagerId = Res.id(activity, "mini_player_view_pager_container");
            // The cover alone in 9.35.54, with nothing around it.
            swipeArtId = Res.firstId(activity, "swipeable_mini_player_thumbnail_container", "swipeable_mini_player_thumbnail");
            // Morphe Patches' buttons (Miniplayer previous and next buttons), if it's included.
            previousId = Res.id(activity, "mini_player_previous_button");
            nextId = Res.id(activity, "mini_player_next_button");
            fullPreviousId = Res.id(activity, "player_control_previous_button");
            fullNextId = Res.id(activity, "player_control_next_button");
            controlsId = Res.id(activity, "controls_container");
            queueListId = Res.id(activity, "queue_list");
            queueCoverId = Res.id(activity, "thumbnail_frame");
            castContainerId = Res.id(activity, "mini_player_media_route_container");
            toggleId = Res.id(activity, "audio_video_switch_toggle");
            watchPlayerId = Res.id(activity, "watch_player");
            shuffleId = Res.id(activity, "playback_queue_shuffle_button_view");
            loopId = Res.id(activity, "playback_queue_loop_button_view");
            topControlsId = Res.id(activity, "player_top_controls");
            collapseId = Res.id(activity, "player_collapse_button");
            podcastSpeedId = Res.id(activity, "playback_rate_button");
            podcastSpeedTextId = Res.id(activity, "playback_rate_text_button");
            AlbumArt.density = activity.getResources().getDisplayMetrics().density;
            ViewTreeObserver observer = activity.getWindow().getDecorView().getViewTreeObserver();
            observer.addOnGlobalLayoutListener(() -> layoutPending = true);
            // A frame that would show a layout this just changed is skipped: the next one shows
            // the new layout (no flash of the art YouTube Music laid out).
            observer.addOnPreDrawListener(() -> !AlbumArt.apply(activity));
            AutoPlay.onActivity(activity);
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Player tweaks", t);
        }
    }

    /** A setting changed: applies it, or gives back what this changed. */
    public static void refresh() {
        Activity activity = installedOn.get();
        if (activity == null) return;
        layoutPending = true;
        SeekBarAndTimes.refreshTimes(activity);
        PlaybackSpeed.refresh();
        View root = activity.getWindow().getDecorView();
        root.requestLayout();
        root.invalidate();
    }

    // Called by the patch, and by the other patches' code: each goes to the part that does it. The
    // ones the patch replaces stay here, where it replaces them.

    public static boolean longPressSeek(View button, boolean forward) {
        return MiniPlayerSeek.longPressSeek(button, forward);
    }

    public static void lithoTextContext(Object context) {
        IconOnlyButtons.lithoTextContext(context);
    }

    public static CharSequence lithoText(CharSequence text) {
        return IconOnlyButtons.lithoText(text);
    }

    /**
     * The layout style's getters, by name: width check, width, height check, height, minimum
     * width check. The patch replaces this with the names it found, or "" if it found none.
     */
    public static String layoutStyleGetters() {
        return "";
    }

    public static Object layoutStyle(Object original, Object node) {
        return IconOnlyButtons.layoutStyle(original, node);
    }

    public static boolean mayHide(Object context) {
        return IconOnlyButtons.mayHide(context);
    }

    public static boolean hide(Object context, byte[] data) {
        return IconOnlyButtons.hide(context, data);
    }

    public static void timeTextPaint(Paint paint) {
        SeekBarAndTimes.timeTextPaint(paint);
    }

    /**
     * Replaced by the patch: gives the time bar's seek bar these heights, at rest and while dragged,
     * in pixels. The last parameter is unused: the patch needs its register.
     */
    public static void seekBarSetUp(View bar, int resting, int dragging, Object unused) {
    }

    // YouTube Music 9.35.54's time bar, which has two styles of seek bar.

    /** Replaced by the patch: whether the seek bar grows while dragged, or is the plain one. */
    public static boolean seekBarGrows(View bar) {
        return false;
    }

    /** Replaced by the patch: as above, with how long the seek bar takes to grow, in milliseconds. */
    public static void seekBarSetUp(View bar, int resting, int dragging, int duration, Object unused) {
    }

    public static int seekBarResting(View bar, int height) {
        return SeekBarAndTimes.seekBarResting(bar, height);
    }

    public static int seekBarDragging(View bar, int height) {
        return SeekBarAndTimes.seekBarDragging(bar, height);
    }

    public static void seekBarDuration(int duration) {
        SeekBarAndTimes.seekBarDuration(duration);
    }

    public static int seekBarPlain(int height) {
        return SeekBarAndTimes.seekBarPlain(height);
    }

    /** The Liquid Glass song bar's touches, before it sees them. True for the ones this keeps. */
    public static boolean onSongBarTouch(MotionEvent event) {
        return isIncluded() && MiniPlayerSeek.onSongBar(event);
    }

    // Any version's.

    public static int seekBarResting(int height) {
        return SeekBarAndTimes.seekBarResting(height);
    }

    public static int seekBarDragging(int height) {
        return SeekBarAndTimes.seekBarDragging(height);
    }

    public static boolean onPlayerTouch(MotionEvent event) {
        return KeepOnMix.onPlayerTouch(event);
    }

    public static boolean allowPlayerState(Object state) {
        return KeepOnMix.allowPlayerState(state);
    }
}
