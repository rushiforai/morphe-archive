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

    /** Called by YouTubeMusicHooks whenever the main activity gains or loses focus. */
    public static void onMainActivityReady(Activity activity) {
        try {
            if (installedOn.get() == activity) return;
            installedOn = new WeakReference<>(activity);
            coverId = Res.id(activity, "watch_fragment_container");
            pagerId = Res.id(activity, "player_view_pager_container");
            thumbnailId = Res.id(activity, "player_thumbnail");
            spacerId = Res.id(activity, "mini_player_watch_fragment_spacer");
            actionBarId = Res.id(activity, "video_action_bar");
            timeBarId = Res.id(activity, "time_bar");
            miniPlayerId = Res.id(activity, "mini_player");
            miniPagerId = Res.id(activity, "mini_player_view_pager_container");
            swipeArtId = Res.id(activity, "swipeable_mini_player_thumbnail_container");
            // Morphe Patches' buttons (Miniplayer previous and next buttons), if it's included.
            previousId = Res.id(activity, "mini_player_previous_button");
            nextId = Res.id(activity, "mini_player_next_button");
            AlbumArt.density = activity.getResources().getDisplayMetrics().density;
            ViewTreeObserver observer = activity.getWindow().getDecorView().getViewTreeObserver();
            observer.addOnGlobalLayoutListener(() -> layoutPending = true);
            // A frame that would show a layout this just changed is skipped: the next one shows
            // the new layout (no flash of the art YouTube Music laid out).
            observer.addOnPreDrawListener(() -> !AlbumArt.apply(activity));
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

    /** Replaced by the patch: whether the time bar draws its newer seek bar, which grows while dragged. */
    public static boolean seekBarGrows(View bar) {
        return false;
    }

    /** Replaced by the patch: sets the time bar's seek bar up again, as YouTube Music does when its style changes. */
    public static void seekBarSetUp(View bar) {
    }

    public static int seekBarResting(View bar, int height) {
        return SeekBarAndTimes.seekBarResting(bar, height);
    }

    public static int seekBarDragging(View bar, int height) {
        return SeekBarAndTimes.seekBarDragging(bar, height);
    }

    public static int seekBarPlain(View bar, int height) {
        return SeekBarAndTimes.seekBarPlain(bar, height);
    }

    public static boolean onPlayerTouch(MotionEvent event) {
        return KeepOnMix.onPlayerTouch(event);
    }

    public static boolean allowPlayerState(Object state) {
        return KeepOnMix.allowPlayerState(state);
    }
}
