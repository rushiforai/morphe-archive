package app.southstar21.extension.youtubemusic.liquidglass;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

import app.southstar21.extension.shared.settings.Dims;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import app.southstar21.extension.youtubemusic.Res;
import app.southstar21.extension.youtubemusic.compat.Compatibility;

/**
 * Liquid Glass patch for YouTube Music: entry point. The patch options (blur, refraction,
 * style) are baked into the methods below; the settings menu only switches between
 * lightweight and full glass.
 */
@SuppressWarnings("unused")
public final class LiquidGlassNavBarPatch {
    static final String TAG = "LiquidGlass";

    /**
     * The bars the glass is on. Only the bars, weakly: a controller holds its bar, so as a value
     * here it kept every old bar (and its activity) alive after the activity was recreated.
     */
    private static final Set<View> installed = Collections.newSetFromMap(new WeakHashMap<>());

    /** Whether the glass stays off for this launch because Morphe Patches' glass bar is on; null until known. */
    private static Boolean standDown;

    /** Whether the glass stays off for this launch because Morphe Patches' own glass bar is on. */
    public static boolean standingDown() {
        return Boolean.TRUE.equals(standDown);
    }

    /**
     * Whether the glass bar is in this YouTube Music and not standing down for Morphe Patches'
     * own: the docked mini player and the settings that go with it. Before the main screen
     * first shows, while that isn't known yet, true when the patch is in.
     */
    public static boolean active() {
        return isIncluded() && !standingDown();
    }

    /** How far the mini player shows, as the glass goes by: 1 at rest, 0 with the player open. */
    public static float miniPlayerShown() {
        return Dock.shown;
    }

    /**
     * The progress ring the docked mini player has around its album art, for one drawn elsewhere.
     * {@code ring} is the middle of its line.
     */
    public static void drawCoverRing(Canvas canvas, Paint paint, RectF ring, float density, float progress, float alpha) {
        MiniPlayerBackground.drawRing(canvas, paint, ring, density, GlassLook.RING_RED, progress, alpha);
    }

    /** Set once the glass bar is up: from then on the content runs on under the bar. */
    private static volatile boolean contentBehindBar;

    /** The patch makes this return true. */
    public static boolean isIncluded() {
        return false;
    }

    // The methods below are overwritten by the patch with the chosen option values.

    public static int blurRadiusDp() {
        return 4;
    }

    public static int refractionPercent() {
        return 60;
    }

    public static boolean southstar21Style() {
        return true;
    }

    /**
     * Called by the patch from WatchWhileLayout.onMeasure, which sizes the content (everything
     * but the player) to the screen less the tab bar. With the glass bar up the content keeps
     * the full height instead, so it scrolls on behind the glass.
     *
     * @param withoutBar the height YouTube Music wants: {@code full} less the bar's height
     * @param full       the whole layout's height
     */
    public static int contentHeight(int withoutBar, int full) {
        return contentBehindBar ? full : withoutBar;
    }

    /** YouTube Music's tab bar once the glass is on it. */
    private static java.lang.ref.WeakReference<View> glassBar;
    /** The player page the mini player glass is on: the player only docks once it is. */
    private static java.lang.ref.WeakReference<View> glassPage;
    private static float density;

    /**
     * Called by the patch from WatchWhileLayout.onMeasure, which rests the player (a bottom
     * sheet) at the mini player's height plus the tab bar's. With the glass bar up the player
     * rests lower instead, so the mini player sits in the tab bar's row, docked next to the
     * tabs (see {@link Dock}).
     *
     * @param miniPlayer the mini player's height
     * @param bar        the tab bar's height, with its bottom margin
     * @return the part of the player's resting height above the tab bar
     */
    public static int miniPlayerHeight(int miniPlayer, int bar) {
        try {
            View view = glassBar == null ? null : glassBar.get();
            View page = glassPage == null ? null : glassPage.get();
            // Not the bar's visibility: YouTube Music hides the bar while the full player is
            // open, and undocking for that redid the whole layout on every open and close. A
            // hidden bar keeps its measured height; one with none has no row to dock in. Nor
            // without the mini player's glass: YouTube Music's own would lie over the tabs.
            if (!contentBehindBar || view == null || page == null || bar < Dims.dp(density, 40)) {
                Dock.resting = false;
                return miniPlayer;
            }
            Dock.resting = true;
            // The mini player's glass (4dp below its top) lines up with the bar's pill, in the
            // middle of it where the look made the pill taller or shorter than the 64dp glass.
            float extra = (NavbarStyle.get().heightDp - 64) / 2f;
            return Math.round((Dock.TOP_INSET_DP - extra) * density) - Dock.barPadTop;
        } catch (Throwable t) {
            Log.e(TAG, "miniPlayerHeight", t);
            return miniPlayer;
        }
    }

    /**
     * The top on screen of the glass bar above the docked player (title and buttons), or
     * {@link Integer#MAX_VALUE} while it isn't shown: labels for the mini player go above it.
     */
    public static int songBarTop() {
        return Dock.songBarTop;
    }

    /** The song's title in the glass bar above the tabs, or null. */
    public static View songTitle() {
        return songTitle.get();
    }

    static java.lang.ref.WeakReference<View> songTitle = new java.lang.ref.WeakReference<>(null);

    /** Called by YouTubeMusicHooks whenever the main activity gains or loses focus. */
    public static void onMainActivityReady(Activity activity) {
        try {
            // Morphe Patches' own glass bar is on: theirs shows, and this one stays off (see
            // Compatibility). Decided once per launch, like their setting, which applies on a
            // restart: turned off from the menu, theirs stays on screen until then.
            if (standDown == null) standDown = Compatibility.morpheGlassBarOn();
            if (standDown) return;
            View bar = findView(activity, "pivot_bar");
            if (!(bar instanceof ViewGroup) || installed.contains(bar)) return;
            if (!(bar.getParent() instanceof ViewGroup)) return;

            LiquidGlassController controller = new LiquidGlassController((ViewGroup) bar, null, true);
            controller.install();
            installed.add(bar);
            density = bar.getResources().getDisplayMetrics().density;
            glassBar = new java.lang.ref.WeakReference<>(bar);
            glassPage = null;
            contentBehindBar = true;
            View layout = findView(activity, "watch_while_layout");
            if (layout != null) layout.requestLayout();
            if (!installMiniPlayer(activity, bar, controller.lens())) retryMiniPlayer(activity, bar, controller.lens());
            WarmUp.start(activity.getWindow().getDecorView());
            Log.d(TAG, "Installed on " + bar);
        } catch (Throwable t) {
            // Never take the app down over a cosmetic patch.
            Log.e(TAG, "Failed to install liquid glass tab bar", t);
        }
    }

    /** The mini player's glass now: only one on a page, or two would wrap each other's background. */
    private static java.lang.ref.WeakReference<MiniPlayerGlass> miniPlayerGlass;

    /**
     * The mini player above the bar gets the same glass. False if the player page isn't there
     * yet: some layouts of YouTube Music's only inflate it when it's first needed.
     */
    private static boolean installMiniPlayer(Activity activity, View bar, View lens) {
        try {
            View page = findView(activity, "player_page");
            int miniPlayerId = Res.id(activity, "mini_player");
            if (!(page instanceof ViewGroup) || miniPlayerId == 0) return false;
            int artId = Res.id(activity, "watch_fragment_container");
            MiniPlayerGlass before = miniPlayerGlass == null ? null : miniPlayerGlass.get();
            if (before != null && before.isOn(page)) before.remove();
            MiniPlayerGlass glass = new MiniPlayerGlass(activity, (ViewGroup) page, miniPlayerId, artId);
            miniPlayerGlass = new java.lang.ref.WeakReference<>(glass);
            glass.install(bar, lens);
            // Without the album art's view there's nothing to dock: the mini player stays a glass
            // card above the bar.
            if (artId != 0) glassPage = new java.lang.ref.WeakReference<>(page);
            // The player rests in the bar's row from now on.
            View layout = findView(activity, "watch_while_layout");
            if (layout != null) layout.requestLayout();
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "Failed to install mini player glass", t);
            // Not tried again: it would fail the same way on every layout pass.
            return true;
        }
    }

    /** Tries again after each layout pass until the player page is there. */
    private static void retryMiniPlayer(Activity activity, View bar, View lens) {
        android.view.ViewTreeObserver observer = bar.getViewTreeObserver();
        observer.addOnGlobalLayoutListener(new android.view.ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                // A bar from an older activity: the new one has its own.
                boolean stale = glassBar == null || glassBar.get() != bar;
                if (stale || installMiniPlayer(activity, bar, lens)) {
                    bar.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                }
            }
        });
    }

    /** Goes up as the stored glass changes, for the menu's own picture of it (see StageForGarage). */
    static int changes;

    /**
     * The settings menu switched between lightweight and full glass: every view is drawn again
     * (the glass reads the setting as it draws), and the bar's cast shadow follows.
     */
    public static void onGlassModeChanged(Activity activity) {
        changes++;
        try {
            View bar = glassBar == null ? null : glassBar.get();
            if (bar != null) bar.invalidateOutline();
            invalidateAll(activity.getWindow().getDecorView());
        } catch (Throwable t) {
            Log.e(TAG, "Glass mode change", t);
        }
    }

    /** Another look was stored: the bar and the mini player take it, without a restart. */
    public static void onLookChanged(Activity activity) {
        try {
            NavbarStyle.reload();
            onGlassModeChanged(activity);
            View layout = findView(activity, "watch_while_layout");
            if (layout != null) layout.requestLayout();
        } catch (Throwable t) {
            Log.e(TAG, "Glass look change", t);
        }
    }

    private static void invalidateAll(View view) {
        view.invalidate();
        if (view.getBackground() != null) view.getBackground().invalidateSelf();
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) invalidateAll(group.getChildAt(i));
        }
    }

    static View findView(Activity activity, String name) {
        int id = Res.id(activity, name);
        return id == 0 ? null : activity.findViewById(id);
    }
}
