/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.pinterest.settings.SettingsStatus;
import app.hushpinterest.extension.shared.Logger;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.BooleanSetting;

/**
 * Paints the bottom bar black in dark mode. Pinterest fills it with the same warm gray theme color
 * its menus, popovers and floating buttons use, so the color is changed on the bar's own views
 * rather than in the theme. Only opaque solid colors change: the bar's background, the plain row
 * that holds its tabs, each tab's rounded background where the bar shows its tabs apart, and the
 * search pill where a tab is one. Where those
 * tabs are frosted glass they have no fill, and the color Pinterest washes the glass with is
 * answered black instead. The search pill is the one see-through fill that changes: on a phone
 * that doesn't blur it carries that wash as its own fill. Gradients stay, so the shadow strip above
 * the bar and the scrim behind a floating bar keep their look, and so do the icons, each tab's
 * outline and the selected-tab marker. The strip Pinterest draws behind the gesture handle keeps
 * its color under the bar, as it does stock, so only the tray of tabs turns black (#56). Pinterest
 * restyles a tab or the pill on its own, after a pin's menu closes or as search results come in,
 * and only that view redraws, so a bar on show is looked at again before each frame (#48).
 *
 * <p>The strip and the window's navigation bar band over it have a switch of their own, Black
 * gesture strip. With it on in dark mode both are black from the main screen's first frame (#48),
 * and the bar's draws find a strip Pinterest adds late. Transparent gesture bar wins over it.
 * Under Pinterest's launch logo the bands take the color of the logo's frame, so no line crosses
 * the launch screen. With Black bottom bar on in dark mode the main screen looks for its bar
 * before each frame as it starts, so the tabs are black on their first frame, and a bar under the
 * launch logo stays out of sight until the logo leaves (#48).
 *
 * <p>Transparent gesture bar and Transparent status bar let the page show through behind the
 * system bars. Pinterest answers its own see-through experiment for the gesture bar, yet on
 * Android 14 and older still gives the window opaque bar colors, so with either switch on each
 * window's bars are looked after before every frame: the window's band clear, Android's contrast
 * scrim off and Pinterest's own band there see-through, with the clock and icons kept readable.
 * With the switches off or paused nothing of the bars changes (#56, #59, #64). A pin page with
 * Transparent status bar on also scrolls up under the clock: Pinterest's top inset moves from the
 * page to its list, and the floating back button bar moves down to where it was (#56). Pages whose
 * header stays pinned at the top keep Pinterest's layout.
 *
 * <p>The comments sheet, a pin's menu and the Save to sheet carry the same gray, each behind its own switch. They are
 * painted as Pinterest finishes building them and again after their layout passes, on the views
 * that hold the fill and nothing else, so their text, icons and dividers stay as they are. A pin's
 * menu also shows See more and See less on rounded cards of their own, built before the sheet holds
 * them, so each card is painted as it's built and follows the pin menu's switch. Where Pinterest's
 * theme makes their gray see-through, they still turn black. The Save to sheet's board tiles and
 * its Profile tile are looked at before each of its frames, since Pinterest fills a tile's empty
 * slots as it binds the tile with no layout pass to catch it (#31). The Save to sheet Pinterest
 * opens as a list, and the sheet for picking a board's section, follow the Save to sheet's switch
 * too, with the reds in their search field kept (#48). The
 * strip behind the gesture handle draws over a sheet's last rows, so it is black while a black
 * sheet is open and gets its page's color back when the sheet leaves. The window's own navigation
 * bar band, drawn over the strip, goes with it. Pinterest colors both again whenever it likes, so
 * while a black sheet still wants them, their next frame turns them back. The comments screen
 * fills the window and leaves the band under the status bar to the window's own dark gray, so a
 * black screen also covers that band in black, drawn over the screen itself and gone with it.
 *
 * <p>The other sheets and menus that slide up carry the gray too, behind a switch of their own
 * (14.44.0, #39): Pinterest's Gestalt sheets (Create, a board's Board view and sort sheets, Add
 * collaborators) as each is set up, and its older lego menus (a board's Options, a profile's sort
 * menu) as each is built. A sheet with a switch of its own keeps it, so the Save to sheet, also a
 * Gestalt sheet, follows Black Save to sheet. The drawer a pin's chevron slides up follows the same
 * switch (14.45.0, #21). Their buttons and Create's tiles keep their gray. A last switch takes the gray bar that floats over a board, the filter buttons on a profile and the
 * empty header card on Edit board. The bar is a card whose tint changes. The filter buttons are
 * drawn by Compose with no fill on a view, so they're drawn through a layer that maps Pinterest's
 * dark grays to black and keeps white white.
 */
public final class AmoledBlack {
    private AmoledBlack() {}

    /** The fill or tint each painted view had before, so off, Pause or light mode gives it back. */
    private static final Map<GradientDrawable, ColorStateList> shapes = new WeakHashMap<>();
    private static final Map<GradientDrawable, int[]> fades = new WeakHashMap<>();
    private static final Map<ColorDrawable, Integer> colors = new WeakHashMap<>();
    private static final Map<View, ColorStateList> tints = new WeakHashMap<>();
    /**
     * The bars drawn so far, each with whether it was painted black last. Each one repaints after
     * its layout passes and before its frames, and glass under one washes black.
     */
    private static final Map<View, Boolean> bars = new WeakHashMap<>();
    /** The strips and window bands painted black at least once, each watched before every frame from then on. */
    private static final Map<View, Boolean> kept = new WeakHashMap<>();
    /** The gesture strip found under each window's root view. */
    private static final Map<View, WeakReference<View>> strips = new WeakHashMap<>();
    /** How many bar draws found no strip under each root view so far. */
    private static final Map<View, Integer> misses = new WeakHashMap<>();
    /** Bar draws that look for a strip Pinterest may add after the bar's first draw, before a window counts as having none. */
    private static final int SEARCHES = 8;
    /** Each Save to sheet tile slot turned black: the background Pinterest gave it, then the one it shows now. */
    private static final Map<View, Drawable[]> slots = new WeakHashMap<>();
    /** The layer type each Profile tile had before it was drawn through the levels. */
    private static final Map<View, Integer> layered = new WeakHashMap<>();
    /** The sheets handed over so far. Each one repaints after its layout passes. */
    private static final Map<View, Sheet> sheets = new WeakHashMap<>();
    /** The board and profile pieces handed over so far, each repainted after its layout passes. */
    private static final Map<View, Piece> pieces = new WeakHashMap<>();
    /** The tint each board tool bar had before it turned black, null when it had none. */
    private static final Map<View, ColorStateList> cards = new WeakHashMap<>();
    /** The background each board header image had before it turned black. */
    private static final Map<View, Drawable> headerFills = new WeakHashMap<>();
    /**
     * The lightest gray the profile's filter buttons turn black from. Their gray is #222226 at night
     * (14.44.0); each channel is stretched so this level lands on black and white stays white.
     */
    static final int DARKEST_KEPT = 64;

    // Pinterest's ids, read by name the first time: -1 before that, 0 when this build has none.
    static int tabRoot = -1;
    static int searchText = -1;
    static int searchContainer = -1;
    static int gestureStrip = -1;
    static int launchLogo = -1;
    static int launchIcon = -1;
    static int statusStrip = -1;

    /**
     * Pinterest fills the row again, styles its tabs and builds new ones whenever the screen above
     * the bar changes, and each of those asks for a layout. A change inside the bar redraws only
     * the view that changed, so the bar's own draw doesn't run again and a new tab would keep
     * Pinterest's gray. The layout pass comes before that tab's first frame.
     */
    private static final View.OnLayoutChangeListener REPAINT =
            (bar, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
                try {
                    boolean black = wanted(bar);
                    paintBar(bar, black);
                    veil(bar, black);
                } catch (Throwable failure) {
                    HookStatus.threw(FamilyNames.AMOLED_BLACK, "bottom bar layout", failure);
                }
            };

    /**
     * Called as the bar starts drawing its children. A ViewGroup with no background of its own skips
     * draw() but never dispatchDraw(). The tab row draws after this, so its fill changes in the same
     * frame. The bar's own background was drawn already, and setColor asks for the next frame.
     */
    public static void bottomBar(View bar) {
        try {
            if (bar == null) return;
            if (!bars.containsKey(bar)) {
                bar.addOnLayoutChangeListener(REPAINT);
                EveryFrame.watch(bar, "bottom bar frame", AmoledBlack::barFrame);
            }
            boolean black = UiHooks.enabled(FamilyNames.AMOLED_BLACK, Settings.BLACK_BOTTOM_BAR) && night(bar);
            paintBar(bar, black);
            veil(bar, black);
            View strip = gestureStrip(bar);
            if (strip != null) paintStrip(strip, stripWanted(bar.getRootView(), null));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, "bottom bar", failure);
        }
    }

    /**
     * How long after Pinterest's main screen starts its window bands are watched while no bottom
     * bar has drawn. The bar's first frame takes about a second on a Galaxy S25 (#48); a screen
     * that never shows one, like signing in, is left to the bands' own keepers after this.
     */
    static final long START_HOLD_MS = 5000;
    /**
     * How long Pinterest's launch logo holds a window's bands at Pinterest's color once it shows, and
     * how long after a window's first band paint a logo can still turn up. Pinterest animates the logo
     * away in about half a second; these keep one it never hides from holding the bands for good.
     */
    static final long LAUNCH_HOLD_MS = 3000;
    static final long LAUNCH_WATCH_MS = 10000;
    /** Each window's launch logo, looked for until it has come and gone or the watch runs out. */
    private static final Map<View, Launch> launches = new WeakHashMap<>();
    private static boolean startWatched;
    /** Main screens whose bands are watched until their bar draws, so each gets one listener. */
    private static final Map<View, Boolean> starting = new WeakHashMap<>();

    /**
     * Called as Pinterest starts. On a cold start the window's navigation bar band and the strip
     * behind the gesture handle show Pinterest's gray until the bottom bar's first frame, so with
     * Black gesture strip on the main screen is watched from its start (#48). Each screen's window
     * is handed over as it starts too, for the bottom bar's first frame and the see-through bars.
     */
    public static void install(Context context) {
        try {
            if (startWatched || !(context instanceof Application) || !SettingsStatus.amoledBlack()) return;
            ((Application) context).registerActivityLifecycleCallbacks(new StartWatcher());
            startWatched = true;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, "main screen start", failure);
        }
    }

    /**
     * Pinterest's main screen is starting. In dark mode with Black gesture strip on and no bar in
     * its window yet, its bands turn black before each frame until the bar draws or the hold runs out.
     */
    static void mainScreenStarting(Activity activity) {
        try {
            if (activity == null || !"MainActivity".equals(activity.getClass().getSimpleName())) return;
            View root = activity.getWindow() == null ? null : activity.getWindow().peekDecorView();
            if (root == null || starting.containsKey(root) || barIn(root)) return;
            if (!UiHooks.enabled(FamilyNames.AMOLED_BLACK, Settings.BLACK_GESTURE_STRIP) || !blackStrip() || !night(root)) return;
            starting.put(root, Boolean.TRUE);
            root.getViewTreeObserver().addOnPreDrawListener(new StartBand(root));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, "main screen start", failure);
        }
    }

    /** Whether a bottom bar has drawn in this window. */
    private static boolean barIn(View root) {
        for (View bar : bars.keySet()) if (bar != null && bar.getRootView() == root) return true;
        return false;
    }

    /**
     * Before each frame of a starting main screen: its bands black until the bar's draws take them
     * over. Each band painted here is kept black by its own keeper from then on, as the bar's are.
     */
    private static final class StartBand implements ViewTreeObserver.OnPreDrawListener {
        private final WeakReference<View> root;
        private final long until = SystemClock.uptimeMillis() + START_HOLD_MS;

        StartBand(View root) {
            this.root = new WeakReference<>(root);
        }

        @Override public boolean onPreDraw() {
            View window = root.get();
            try {
                if (window == null) return true;
                if (barIn(window) || SystemClock.uptimeMillis() > until
                        || !UiHooks.enabled(FamilyNames.AMOLED_BLACK, Settings.BLACK_GESTURE_STRIP) || !blackStrip()) {
                    done(window);
                    return true;
                }
                paintBand(window.findViewById(android.R.id.navigationBarBackground), true, "Window navigation bar");
                paintBand(stripIn(window), true, "Gesture strip");
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.AMOLED_BLACK, "main screen start", failure);
                if (window != null) done(window);
            }
            return true;
        }

        private void done(View window) {
            window.getViewTreeObserver().removeOnPreDrawListener(this);
            starting.remove(window);
        }
    }

    /** Hands each of Pinterest's screens to [mainScreenStarting] and [windowStarting] as it starts. */
    private static final class StartWatcher implements Application.ActivityLifecycleCallbacks {
        @Override public void onActivityStarted(Activity activity) {
            mainScreenStarting(activity);
            windowStarting(activity);
        }

        @Override public void onActivityCreated(Activity activity, Bundle saved) {}
        @Override public void onActivityResumed(Activity activity) {}
        @Override public void onActivityPaused(Activity activity) {}
        @Override public void onActivityStopped(Activity activity) {}
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
        @Override public void onActivityDestroyed(Activity activity) {}
    }

    /**
     * Before each frame of a bar on show. Pinterest tints a tab again after a pin's menu closes, and
     * fills the search pill again as search results come in, with no layout pass and no draw of the
     * bar itself, since only the view that changed redraws (#48, Galaxy S22, 14.45.0). A bar that
     * isn't black and wasn't last time is left alone, so off costs one check of the switch.
     */
    private static void barFrame(View bar) {
        if (!visible(bar)) return;
        boolean black = wanted(bar);
        veil(bar, black);
        if (black || Boolean.TRUE.equals(bars.get(bar))) paintBar(bar, black);
    }

    /**
     * Pinterest's frosted-glass view is about to wash its blurred backdrop with a color, the last
     * thing it draws on every frame. Where the bar's tabs and search pill are glass, that wash is
     * their gray. Glass under a bottom bar is washed black in dark mode with the switch on. Any
     * other glass, and the bar's own with the switch off or paused, keeps Pinterest's color.
     */
    public static int blurFill(View glass, int color) {
        try {
            return glass != null && underBar(glass) && wanted(glass) ? Color.BLACK : color;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, "bottom bar glass", failure);
            return color;
        }
    }

    /**
     * Pinterest can give a sheet another background after it has handed the sheet over, and off or
     * Pause should give the gray back while the sheet is still open. Both come with a layout pass.
     */
    private static final View.OnLayoutChangeListener REPAINT_SHEET =
            (sheet, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
                try {
                    Sheet known = sheets.get(sheet);
                    if (known != null) paintSheet(sheet, known, Utils.settingsReady() && switchOf(sheet, known).get() && night(sheet));
                } catch (Throwable failure) {
                    HookStatus.threw(FamilyNames.AMOLED_BLACK, "sheet layout", failure);
                }
            };

    /**
     * Called with the comments screen as Pinterest finishes building it. The sheet that slides up,
     * the bar that holds the reply box and the comment floating over the list each carry the gray.
     * So do the two reactions headers, the one above the list and the one laid over its top, which
     * Pinterest shows while the comments load and hides once they're in, in a gray of their own
     * (#222226 on a video pin, #12). The quick replies above the reply box (the emoji and "Love it!"
     * buttons) are small buttons in that same gray, a rounded shape under a ripple (14.43.0, #21).
     * Pinterest adds them to their row after the screen is built and swaps them out as it likes,
     * so each one is painted on the screen's layout passes.
     */
    public static void comments(View sheet) {
        built(sheet, Settings.BLACK_COMMENTS, false, false, true, false, "comment_starters", null, "comments",
                "comments_feed", "comment_bottom_bar", "floating_comment_view", "comment_reaction_header",
                "community_insight_comment_header");
    }

    /**
     * Called with a pin's menu as Pinterest finishes building it, before it is shown. Its rounded
     * header and the scrolling list under it carry the gray.
     */
    public static void pinMenu(View sheet) {
        built(sheet, Settings.BLACK_PIN_MENU, false, false, false, false, null, null, "pin menu", "modal_header", "modal_container");
    }

    /**
     * Called with the Save to sheet as its fragment starts laying it out, before the sheet has its
     * background. The sheet that slides up carries the gray as a two-layer drawable, a rounded card
     * while it's part way up and a square one all the way up (14.44.0), and its header can take a
     * gray of its own. Both arrive after this call, so they turn black on the sheet's layout passes.
     * The footer row holding the red Create new board button has a gray of its own (#222226 on a
     * Galaxy S25, 14.44.0), set as a plain color when the footer is built. Its board tiles and its
     * Profile tile follow before each of its frames.
     */
    public static void saveSheet(View sheet) {
        built(sheet, Settings.BLACK_SAVE_SHEET, false, false, false, false, null, null, "Save to sheet", "draggable_sheet",
                "gestalt_sheet_header", "gestalt_sheet_container", "sheet_overlay_container", "sheet_scroll_view",
                "sheet_scroll_inner_layout", "footer_container");
        try {
            if (sheet != null && tiled.put(sheet, Boolean.TRUE) == null) {
                EveryFrame.watch(sheet, "Save to sheet tiles", AmoledBlack::tilesFrame);
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, "Save to sheet tiles", failure);
        }
    }

    /**
     * Called with the Save to sheet Pinterest opens as a list, and with the sheet for picking one of
     * a board's sections, as each one's view is built (#48, Android 15). Their background, header,
     * list, empty-state footer and loading frame carry the gray, as plain colors or a rounded card.
     * The search field at the top carries it as a shape and as the tints of its parts, and only its
     * grays turn black: a part Pinterest tints light red keeps its red, and the red Create board
     * button sits outside every view painted here.
     */
    public static void listSaveSheet(View sheet) {
        built(sheet, Settings.BLACK_SAVE_SHEET, false, false, false, true, "board_picker_search_bar",
                "board_picker_search_bar", "list Save to sheet", "board_picker_bottom_sheet_view", "bottom_sheet_view",
                "header_view", "fl_empty_state_footer_text", "p_recycler_view", "loading_container", "section_picker_wrapper");
    }

    /** The windows whose system bars are looked after before each frame, each with what it changed. */
    private static final Map<View, SeeThrough> seeThrough = new WeakHashMap<>();
    /** Main screens searched for their bottom bar before each frame until it turns up. */
    private static final Map<View, Boolean> barsStarting = new WeakHashMap<>();
    /** The bars kept out of sight under Pinterest's launch logo, each with its alpha before. */
    private static final Map<View, Float> veiled = new WeakHashMap<>();
    /** Pinterest's bottom bar, told apart by its simple name. */
    private static final String BOTTOM_BAR = "FloatingBottomNavBar";

    /**
     * Called as each of Pinterest's screens starts. With Transparent gesture bar or Transparent
     * status bar on, its window's system bars are looked after from then on (#56, #59). With Black
     * bottom bar on in dark mode, the main screen looks for its bar before each frame, so the bar is
     * black on its first (#48).
     */
    static void windowStarting(Activity activity) {
        try {
            Window window = activity == null ? null : activity.getWindow();
            View root = window == null ? null : window.peekDecorView();
            if (root == null) return;
            if (!seeThrough.containsKey(root) && (UiHooks.enabled(FamilyNames.AMOLED_BLACK, Settings.TRANSPARENT_GESTURE_BAR)
                    || UiHooks.enabled(FamilyNames.AMOLED_BLACK, Settings.TRANSPARENT_STATUS_BAR))) {
                SeeThrough bars = new SeeThrough(window, root);
                seeThrough.put(root, bars);
                root.getViewTreeObserver().addOnPreDrawListener(bars);
                bars.apply();
            }
            barStarting(activity, root);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, "window start", failure);
        }
    }

    /**
     * One window's system bars while Transparent gesture bar or Transparent status bar is on. Before
     * each frame the bar's band in the window is clear on Android 14 and older (Android 15 and up
     * draw every window edge to edge and ignore the color), Android's contrast scrim is off, and the
     * band Pinterest draws there itself is see-through, keeping its color. Pinterest colors them
     * again as pages change, so its latest color is the one given back. Under the status bar the
     * clock and icons stay readable, light over a dark page and dark over a light one, and the
     * headers keep their top inset. Off or paused, each goes back as Pinterest last set it.
     */
    @SuppressWarnings("deprecation") // The window's bar colors and light-icon flag are what Android 14 and older draw.
    private static final class SeeThrough implements ViewTreeObserver.OnPreDrawListener {
        private final WeakReference<Window> window;
        private final WeakReference<View> root;
        /** Pinterest's latest color for each of the window's bands while it's cleared, null otherwise. */
        private Integer navColor, statusColor;
        /** Whether Android's contrast scrim behind each bar was turned off here. */
        private boolean navContrast, statusContrast;
        /** Pinterest's light-icon look under the status bar before it changed here, null while unchanged. */
        private Integer lightIcons;
        /** The status bar's light-icon look needs no change. Both looks are 0 or a positive flag. */
        private static final int UNCHANGED = -1;
        /** Pinterest's own bands made see-through, each with its alpha before. */
        private final Map<View, Float> navFaded = new WeakHashMap<>(), statusFaded = new WeakHashMap<>();

        SeeThrough(Window window, View root) {
            this.window = new WeakReference<>(window);
            this.root = new WeakReference<>(root);
        }

        @Override public boolean onPreDraw() {
            try {
                apply();
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.AMOLED_BLACK, "see-through bars", failure);
            }
            return true;
        }

        void apply() {
            Window bars = window.get();
            View decor = root.get();
            if (bars == null || decor == null) return;
            boolean ready = Utils.settingsReady();
            nav(bars, decor, ready && Settings.TRANSPARENT_GESTURE_BAR.get());
            status(bars, decor, ready && Settings.TRANSPARENT_STATUS_BAR.get());
        }

        private void nav(Window bars, View decor, boolean on) {
            if (on) {
                if (Build.VERSION.SDK_INT < 35) {
                    int color = bars.getNavigationBarColor();
                    if (color != Color.TRANSPARENT) {
                        navColor = color;
                        bars.setNavigationBarColor(Color.TRANSPARENT);
                    }
                }
                if (bars.isNavigationBarContrastEnforced()) {
                    navContrast = true;
                    bars.setNavigationBarContrastEnforced(false);
                }
                fade(navFaded, stripIn(decor));
                return;
            }
            if (navColor != null) {
                if (bars.getNavigationBarColor() == Color.TRANSPARENT) bars.setNavigationBarColor(navColor);
                navColor = null;
            }
            if (navContrast) {
                navContrast = false;
                bars.setNavigationBarContrastEnforced(true);
            }
            unfade(navFaded);
        }

        private void status(Window bars, View decor, boolean on) {
            if (on) {
                if (Build.VERSION.SDK_INT < 35) {
                    int color = bars.getStatusBarColor();
                    if (color != Color.TRANSPARENT) {
                        statusColor = color;
                        bars.setStatusBarColor(Color.TRANSPARENT);
                    }
                }
                if (bars.isStatusBarContrastEnforced()) {
                    statusContrast = true;
                    bars.setStatusBarContrastEnforced(false);
                }
                if (statusStrip < 0) statusStrip = id(decor, "status_bar_background");
                fade(statusFaded, statusStrip == 0 ? null : decor.findViewById(statusStrip));
                icons(bars, decor, true);
                return;
            }
            if (statusColor != null) {
                if (bars.getStatusBarColor() == Color.TRANSPARENT) bars.setStatusBarColor(statusColor);
                statusColor = null;
            }
            if (statusContrast) {
                statusContrast = false;
                bars.setStatusBarContrastEnforced(true);
            }
            unfade(statusFaded);
            if (lightIcons != null) icons(bars, decor, false);
        }

        /**
         * The clock and icons light over a dark page and dark over a light one, or Pinterest's look back.
         * Android 11 and up keep the look on the insets controller, Android 10 in the decor's flag. The
         * controller's calls sit right under their own SDK check: a check kept in a boolean proves nothing
         * to the device build's host-reference verifier, which refused them on minSdk 29.
         */
        private void icons(Window bars, View decor, boolean on) {
            if (Build.VERSION.SDK_INT >= 30) {
                WindowInsetsController controller = bars.getInsetsController();
                if (controller == null) return;
                int light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS;
                int want = lookWanted(controller.getSystemBarsAppearance() & light, light, decor, on);
                if (want != UNCHANGED) controller.setSystemBarsAppearance(want, light);
                return;
            }
            int light = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            int want = lookWanted(decor.getSystemUiVisibility() & light, light, decor, on);
            if (want != UNCHANGED) decor.setSystemUiVisibility((decor.getSystemUiVisibility() & ~light) | want);
        }

        /**
         * The light-icon bit to give the status bar, from the bit it has now, or UNCHANGED. Turning on
         * keeps Pinterest's latest look to give back, and turning off hands that look back once.
         */
        private int lookWanted(int now, int light, View decor, boolean on) {
            int want;
            if (on) {
                want = night(decor) ? 0 : light;
                if (now == want) return UNCHANGED;
                lightIcons = now;
            } else {
                want = lightIcons;
                lightIcons = null;
                if (now == want) return UNCHANGED;
            }
            return want;
        }

        private static void fade(Map<View, Float> faded, View band) {
            if (band == null) return;
            if (!faded.containsKey(band)) faded.put(band, band.getAlpha());
            if (band.getAlpha() != 0f) band.setAlpha(0f);
        }

        private static void unfade(Map<View, Float> faded) {
            if (faded.isEmpty()) return;
            for (Map.Entry<View, Float> entry : faded.entrySet()) {
                View band = entry.getKey();
                if (band != null && band.getAlpha() == 0f) band.setAlpha(entry.getValue());
            }
            faded.clear();
        }
    }

    // A pin page's ids, read by name the first time like the ones above.
    static int pinFrame = -1;
    static int pinContainer = -1;
    static int pinList = -1;
    static int pinScroller = -1;
    static int pinTopBar = -1;
    static int pinGradient = -1;
    static int pinOverflowStub = -1;
    static int pinOverflow = -1;

    /** The window's top inset as a test sets it, or below zero to read the window's own. */
    static int pinWindowTopForTests = -1;

    /** The pin pages watched so far. */
    private static final Map<View, PinPage> pinPages = new WeakHashMap<>();

    /**
     * Called with a pin page's whole view first thing in its onViewCreated, before Pinterest pads it
     * for the status bar. With Transparent status bar on, the pin scrolls up under the clock (#56):
     * Pinterest's top inset moves off the page onto the top padding of the list inside it, which the
     * list draws past, and the floating bar with the back button, the gradient behind it and the
     * "..." button move down by as much. The page looks as Pinterest lays it out until it scrolls.
     * Pages whose header stays pinned at the top (Home, Search, a profile) keep Pinterest's layout.
     */
    public static void pinPage(View page) {
        try {
            if (page == null || pinPages.containsKey(page)
                    || !UiHooks.enabled(FamilyNames.AMOLED_BLACK, Settings.TRANSPARENT_STATUS_BAR)) return;
            if (pinFrame < 0) {
                pinFrame = id(page, "fragment_pin");
                pinContainer = id(page, "lego_closeup_container");
                pinList = id(page, "closeup_recycler_view");
                pinScroller = id(page, "recycler_adapter_view");
                pinTopBar = id(page, "closeup_floating_top_bar");
                pinGradient = id(page, "status_bar_gradient");
                pinOverflowStub = id(page, "viewstub_closeup_floating_overflow_button");
                pinOverflow = id(page, "overflow_button_container");
            }
            if (pinFrame == 0 || pinContainer == 0 || pinList == 0 || pinScroller == 0) return;
            View frame = page.findViewById(pinFrame);
            View container = frame == null ? null : frame.findViewById(pinContainer);
            View list = container == null ? null : container.findViewById(pinList);
            // The drawer a pin can open in keeps its list in a sheet of its own, and stays as it is.
            if (list == null || list.getParent() != container) return;
            PinPage watch = new PinPage(page, frame, (ViewGroup) container, list);
            pinPages.put(page, watch);
            page.addOnAttachStateChangeListener(watch);
            if (page.isAttachedToWindow()) watch.onViewAttachedToWindow(page);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, "pin page", failure);
        }
    }

    /**
     * One pin page while Transparent status bar is on. Pinterest puts the status bar's height on
     * the page's top padding, or on fragment_pin's top margin under its swipe-down-to-close layout,
     * and does it again each time the window's insets come in. Before each frame that height is
     * taken off again and held by the list and the floating pieces instead, and a frame that would
     * still show Pinterest's padding is skipped for the next one. Pinterest's own padding on the
     * list and margins on the pieces are kept under it. Off or paused, Pinterest's padding goes back
     * where Pinterest put it, and the list and the pieces lose what was added. In a window with no
     * inset at its top (full screen, the lower half of a split screen) Pinterest pads by nothing,
     * so nothing is held there either.
     */
    private static final class PinPage implements View.OnAttachStateChangeListener, ViewTreeObserver.OnPreDrawListener {
        private final WeakReference<View> page, pin, list;
        private final WeakReference<ViewGroup> container;
        /** The page's top padding and fragment_pin's top margin before Pinterest added the inset. */
        private final int padTop, marginTop;
        /** What Pinterest added to each, taken off here and given to the list and the pieces. */
        private int padInset, marginInset;
        /** The list that scrolls, inside Pinterest's list view, with its own top padding and what was added to it. */
        private WeakReference<View> scroller = new WeakReference<>(null);
        private int scrollerTop, scrollerAdded;
        /** Each floating piece's layout, with its own top margin and what was added to it. */
        private final Map<ViewGroup.LayoutParams, int[]> shifted = new WeakHashMap<>();
        private ViewTreeObserver observer;
        /** The frame before was skipped here, so this one draws whatever it holds. */
        private boolean skipped;

        PinPage(View page, View pin, ViewGroup container, View list) {
            this.page = new WeakReference<>(page);
            this.pin = new WeakReference<>(pin);
            this.container = new WeakReference<>(container);
            this.list = new WeakReference<>(list);
            padTop = page.getPaddingTop();
            ViewGroup.MarginLayoutParams margins = margins(pin);
            marginTop = margins == null ? 0 : margins.topMargin;
        }

        @Override public void onViewAttachedToWindow(View view) {
            stop();
            observer = view.getViewTreeObserver();
            observer.addOnPreDrawListener(this);
        }

        @Override public void onViewDetachedFromWindow(View view) {
            stop();
        }

        private void stop() {
            if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(this);
            observer = null;
        }

        @Override public boolean onPreDraw() {
            try {
                View root = page.get();
                if (root != null && moved(root) && !skipped) {
                    skipped = true;
                    return false;
                }
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.AMOLED_BLACK, "pin page frame", failure);
            }
            skipped = false;
            return true;
        }

        /** Moves the inset or gives it back, and answers whether anything moved. */
        private boolean moved(View root) {
            View frame = pin.get();
            if (frame == null) return false;
            ViewGroup.MarginLayoutParams margins = margins(frame);
            boolean changed = false;
            if (Utils.settingsReady() && Settings.TRANSPARENT_STATUS_BAR.get() && seeThrough.containsKey(root.getRootView())) {
                int pad = root.getPaddingTop() - padTop;
                int margin = margins == null ? 0 : margins.topMargin - marginTop;
                if (pad != 0 || margin != 0) {
                    // Pinterest's inset came in, the first time or again: it's taken off.
                    padInset = pad;
                    marginInset = margin;
                    if (pad != 0) topPadding(root, padTop);
                    if (margin != 0) {
                        margins.topMargin = marginTop;
                        frame.setLayoutParams(margins);
                    }
                    changed = true;
                } else if ((padInset != 0 || marginInset != 0) && noTopInset(root)) {
                    // The window lost its top inset since, and Pinterest padded by nothing: the
                    // list and the pieces give up what they held for the last one.
                    padInset = 0;
                    marginInset = 0;
                }
            } else if (padInset != 0 || marginInset != 0) {
                if (padInset != 0 && root.getPaddingTop() == padTop) topPadding(root, padTop + padInset);
                if (marginInset != 0 && margins != null && margins.topMargin == marginTop) {
                    margins.topMargin = marginTop + marginInset;
                    frame.setLayoutParams(margins);
                }
                padInset = 0;
                marginInset = 0;
                changed = true;
            }
            int inset = padInset + marginInset;
            changed |= padScroller(inset);
            ViewGroup pieces = container.get();
            if (pieces != null) for (int i = 0; i < pieces.getChildCount(); i++) {
                View piece = pieces.getChildAt(i);
                int id = piece.getId();
                if (id != View.NO_ID && (id == pinTopBar || id == pinGradient || id == pinOverflowStub || id == pinOverflow)) {
                    changed |= shift(piece, inset);
                }
            }
            return changed;
        }

        /** True when the window [view] is in has no inset at its top. Not known yet counts as having one. */
        @SuppressWarnings("deprecation")
        private static boolean noTopInset(View view) {
            if (pinWindowTopForTests >= 0) return pinWindowTopForTests == 0;
            WindowInsets insets = view.getRootWindowInsets();
            if (insets == null) return false;
            int top = Build.VERSION.SDK_INT >= 30
                    ? insets.getInsets(WindowInsets.Type.statusBars() | WindowInsets.Type.displayCutout()).top
                    : insets.getSystemWindowInsetTop();
            return top == 0;
        }

        /** The list that scrolls gets its own top padding plus [inset]. Pinterest's list view draws it past its padding. */
        private boolean padScroller(int inset) {
            View scrolling = scroller.get();
            if (scrolling == null) {
                View holder = list.get();
                scrolling = holder == null ? null : holder.findViewById(pinScroller);
                if (scrolling == null) return false;
                scroller = new WeakReference<>(scrolling);
                scrollerTop = scrolling.getPaddingTop();
                scrollerAdded = 0;
            }
            int top = scrolling.getPaddingTop();
            if (top != scrollerTop + scrollerAdded) {
                // Pinterest padded the list itself since.
                scrollerTop = top;
                scrollerAdded = 0;
            }
            if (scrollerAdded == inset) return false;
            scrollerAdded = inset;
            topPadding(scrolling, scrollerTop + inset);
            return true;
        }

        /** A floating piece gets its own top margin plus [inset]. A stub's layout goes on to the view it brings in. */
        private boolean shift(View piece, int inset) {
            ViewGroup.MarginLayoutParams params = margins(piece);
            if (params == null) return false;
            int[] kept = shifted.get(params);
            // Pinterest set a margin of its own since.
            if (kept != null && params.topMargin != kept[0] + kept[1]) kept = null;
            if ((kept == null ? 0 : kept[1]) == inset) return false;
            if (kept == null) {
                kept = new int[] {params.topMargin, 0};
                shifted.put(params, kept);
            }
            kept[1] = inset;
            params.topMargin = kept[0] + inset;
            piece.setLayoutParams(params);
            return true;
        }

        private static void topPadding(View view, int top) {
            view.setPaddingRelative(view.getPaddingStart(), top, view.getPaddingEnd(), view.getPaddingBottom());
        }

        private static ViewGroup.MarginLayoutParams margins(View view) {
            return view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams
                    ? (ViewGroup.MarginLayoutParams) view.getLayoutParams() : null;
        }
    }

    /**
     * Pinterest's main screen is starting in dark mode with Black bottom bar on and no bar drawn in
     * its window yet. The bar was painted in its own first draw, so its tabs showed Pinterest's gray
     * for a moment as Pinterest started (#48). Before each frame the window is searched for the bar,
     * which is handed over the moment it turns up, before its first frame, until the hold runs out.
     */
    private static void barStarting(Activity activity, View root) {
        if (!"MainActivity".equals(activity.getClass().getSimpleName()) || barsStarting.containsKey(root) || barIn(root)) return;
        if (!UiHooks.enabled(FamilyNames.AMOLED_BLACK, Settings.BLACK_BOTTOM_BAR) || !night(root)) return;
        barsStarting.put(root, Boolean.TRUE);
        root.getViewTreeObserver().addOnPreDrawListener(new BarStart(root));
    }

    private static final class BarStart implements ViewTreeObserver.OnPreDrawListener {
        private final WeakReference<View> root;
        private final long until = SystemClock.uptimeMillis() + START_HOLD_MS;

        BarStart(View root) {
            this.root = new WeakReference<>(root);
        }

        @Override public boolean onPreDraw() {
            View window = root.get();
            try {
                if (window == null) return true;
                if (barIn(window) || SystemClock.uptimeMillis() > until || !wanted(window)) {
                    done(window);
                    return true;
                }
                View bar = barUnder(window);
                if (bar == null) return true;
                done(window);
                bottomBar(bar);
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.AMOLED_BLACK, "bottom bar start", failure);
                if (window != null) done(window);
            }
            return true;
        }

        private void done(View window) {
            window.getViewTreeObserver().removeOnPreDrawListener(this);
            barsStarting.remove(window);
        }
    }

    /** Pinterest's bottom bar in this view or under it, or null. */
    private static View barUnder(View view) {
        if (BOTTOM_BAR.equals(view.getClass().getSimpleName())) return view;
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int index = 0; index < group.getChildCount(); index++) {
            View child = group.getChildAt(index);
            View bar = child == null ? null : barUnder(child);
            if (bar != null) return bar;
        }
        return null;
    }

    /**
     * A black bar under Pinterest's launch logo is kept out of sight until the logo leaves, since the
     * bar drew over the logo on a cold start (#48). Anything else shows it again as it was.
     */
    private static void veil(View bar, boolean black) {
        if (black && launchScreenUp(bar)) {
            if (!veiled.containsKey(bar)) veiled.put(bar, bar.getAlpha());
            if (bar.getAlpha() != 0f) bar.setAlpha(0f);
            return;
        }
        Float alpha = veiled.remove(bar);
        if (alpha != null && bar.getAlpha() == 0f) bar.setAlpha(alpha);
    }

    /** The Save to sheets watched before each frame for their tiles. */
    private static final Map<View, Boolean> tiled = new WeakHashMap<>();

    /**
     * Before each frame of an open Save to sheet (#31, #48). Pinterest binds a board tile as the
     * list scrolls, with no layout pass of the sheet, and fills each empty slot of its cover with
     * its secondary gray (#494943 on a Galaxy S22, 14.45.0). The Profile tile shows that gray too.
     * Pinterest's names for both are looked for, so a build that renames them keeps its gray.
     * Off with nothing black left costs one check of the switch.
     */
    private static void tilesFrame(View sheet) {
        boolean black = Utils.settingsReady() && Settings.BLACK_SAVE_SHEET.get() && night(sheet);
        if (black || !slots.isEmpty() || !layered.isEmpty()) paintTiles(sheet, black);
    }

    private static void paintTiles(View view, boolean black) {
        String name = view.getClass().getSimpleName();
        if ("BoardRep".equals(name)) {
            paintSlots(view, black);
            return;
        }
        if ("BoardPickerProfileSaveRowView".equals(name)) {
            paintLevels(view, black);
            return;
        }
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int index = 0; index < group.getChildCount(); index++) {
            View child = group.getChildAt(index);
            if (child != null) paintTiles(child, black);
        }
    }

    /** A board tile's cover slots, Pinterest's rounded image views, wherever they sit in the tile. */
    private static void paintSlots(View view, boolean black) {
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int index = 0; index < group.getChildCount(); index++) {
            View child = group.getChildAt(index);
            if (child == null) continue;
            if ("WebImageView".equals(child.getClass().getSimpleName())) paintSlot(child, black);
            else paintSlots(child, black);
        }
    }

    /**
     * Pinterest gives a cover slot its gray as a plain color each time it binds the tile, and its
     * rounded image view turns any background into a small rounded bitmap with no color to change,
     * so the whole background is swapped for black. A picture loaded into the slot draws over it.
     * The black one is known by the background the view shows right after the swap, so a gray
     * Pinterest binds in again turns black on the next frame, and off gives back its latest gray.
     */
    private static void paintSlot(View image, boolean black) {
        Drawable shown = image.getBackground();
        Drawable[] known = slots.get(image);
        boolean ours = known != null && known[1] == shown;
        if (!black) {
            if (known == null) return;
            slots.remove(image);
            if (ours) image.setBackground(known[0]);
            return;
        }
        if (ours || shown == null) return;
        image.setBackground(new ColorDrawable(Color.BLACK));
        slots.put(image, new Drawable[] {shown, image.getBackground()});
    }

    /** The lightest gray the Profile tile's levels send to black, above its #494943. */
    static final int TILE_BLACK = 0x50;

    /**
     * The Profile tile is drawn by Compose with no fill on a view, so the whole tile is drawn through
     * a layer whose levels send Pinterest's dark grays to black and keep white white: its icon, its
     * label and its check box keep their look. Off gives the tile its own layer back.
     */
    private static void paintLevels(View tile, boolean black) {
        Integer was = layered.get(tile);
        if (!black) {
            if (was == null) return;
            layered.remove(tile);
            tile.setLayerType(was, null);
            return;
        }
        if (was != null) return;
        layered.put(tile, tile.getLayerType());
        Paint levels = new Paint();
        levels.setColorFilter(new ColorMatrixColorFilter(tileLevels()));
        tile.setLayerType(View.LAYER_TYPE_HARDWARE, levels);
    }

    /** Each color channel stretched so [TILE_BLACK] and below land on black and white stays white. */
    static ColorMatrix tileLevels() {
        float scale = 255f / (255 - TILE_BLACK), shift = -TILE_BLACK * scale;
        return new ColorMatrix(new float[] {
                scale, 0, 0, 0, shift,
                0, scale, 0, 0, shift,
                0, 0, scale, 0, shift,
                0, 0, 0, 1, 0});
    }

    /**
     * Called with each of Pinterest's Gestalt sheets as it's set up, the whole sheet already built:
     * Create, a board's Board view and sort sheets, Add collaborators and the others that slide up
     * (14.44.0, #39). The sheet is a rounded card in the gray, and the footer holding its buttons
     * carries it too (#222226 on a Galaxy S22). Add collaborators shows the board as a card in the
     * see-through secondary gray, which reads as the sheet's gray over the sheet and as #222226 over
     * black (Galaxy S25), so it turns black with the sheet. The buttons and Create's tiles keep their
     * own gray. The Save to sheet and the comments sheet hand themselves over first, and a sheet
     * handed over by its own switch, or one inside or around it, keeps that switch.
     */
    public static void gestaltSheet(View sheet) {
        built(sheet, Settings.BLACK_SHEETS, true, false, false, false, null, "collab_board_rep", "sheet", "draggable_sheet", "gestalt_sheet_header",
                "gestalt_sheet_container", "sheet_overlay_container", "sheet_scroll_view", "sheet_scroll_inner_layout",
                "gestalt_sheet_footer", "footer_container");
    }

    /**
     * Called with each of Pinterest's lego menus right after it becomes a menu: a board's Options,
     * the sort menus on a profile and the others built the older way (14.44.0, #39). The menu is
     * itself a rounded card in the gray, around a scrolling list and the row that holds Close. Its
     * own fills arrive later in the build, so they turn black on its layout passes. The Close button
     * keeps its gray.
     */
    public static void legoModal(View menu) {
        built(menu, Settings.BLACK_SHEETS, true, true, false, false, null, null, "menu", "modal_header", "modal_container",
                "lego_modal_scroll_view", "lego_modal_container", "lego_modal_content_container", "lego_close_container",
                "lego_close_container_sticky");
    }

    /**
     * Called with the drawer a pin's chevron slides up, as soon as its layout is inflated (14.45.0,
     * #21). The sheet and the strip with its drag handle are rounded shapes in the sheet's gray, the
     * footer holds Visit site and Save, and a fade runs from the gray to clear above the footer. The
     * buttons keep their gray.
     */
    public static void pinDetails(View drawer) {
        built(drawer, Settings.BLACK_SHEETS, true, false, false, false, null, null, "pin details", "metadata_drawer_bottom_sheet",
                "drag_handle_container", "metadata_drawer_footer", "footer_container", "metadata_drawer_footer_fade");
    }

    /** The views' fills and tints, which off, Pause or light mode give back, follow on their layout passes. */
    private static final View.OnLayoutChangeListener REPAINT_PIECE =
            (view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
                try {
                    Piece piece = pieces.get(view);
                    if (piece != null) paintPiece(view, piece, Utils.settingsReady() && Settings.BLACK_BOARDS.get() && night(view));
                } catch (Throwable failure) {
                    HookStatus.threw(FamilyNames.AMOLED_BLACK, "board and profile buttons layout", failure);
                }
            };

    /**
     * Called with the bar that floats over a board (Organize, Add and the others) right after it
     * becomes a card (14.44.0, #39). A card's rounded fill takes the color of a tint over it, so the
     * tint is what changes, and off, Pause or light mode give back the tint it had, none included.
     */
    public static void boardToolBar(View bar) {
        handedOver(bar, Piece.TOOL_BAR, "board tool bar");
    }

    /**
     * Called with each of the filter buttons on a profile (the sort button, Group, Private and the
     * rest) right after it becomes a Compose view (14.44.0, #39). Compose puts Pinterest's button
     * toggles in later, each a rounded fill under a tint, so each button's tint is what changes:
     * Pinterest's dark grays go black and a picked button's white stays white. A row on show
     * checks its buttons before each frame, since Pinterest tints a button again when it's picked.
     * Their labels and icons keep their look.
     */
    public static void profileFilters(View row) {
        handedOver(row, Piece.FILTERS, "profile filters");
    }

    /**
     * Called with a board's header image right after it becomes a layout, before its views are in.
     * With no image picked, Edit board shows the header as an empty card in Pinterest's secondary
     * gray (#333339 over the page at night, 14.44.0, #39), the color behind the image and behind its blurred
     * copy. Both turn black on the header's layout passes. A picked image draws over that color, and
     * the wash Pinterest lays over a picked image stays.
     */
    public static void boardHeader(View header) {
        handedOver(header, Piece.HEADER, "board header");
    }

    /** What a board or profile piece is, which says how it's painted. */
    private enum Piece { TOOL_BAR, FILTERS, HEADER }

    private static void handedOver(View view, Piece piece, String what) {
        try {
            if (view == null) return;
            if (pieces.put(view, piece) == null) {
                view.addOnLayoutChangeListener(REPAINT_PIECE);
                if (piece == Piece.FILTERS) {
                    EveryFrame.watch(view, "profile filters frame",
                            row -> tintButtons(row, Utils.settingsReady() && Settings.BLACK_BOARDS.get() && night(row)));
                }
            }
            paintPiece(view, piece, UiHooks.enabled(FamilyNames.AMOLED_BLACK, Settings.BLACK_BOARDS) && night(view));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, what, failure);
        }
    }

    private static void paintPiece(View view, Piece piece, boolean black) {
        switch (piece) {
            case TOOL_BAR:
                paintCard(view, black);
                break;
            case FILTERS:
                tintButtons(view, black);
                break;
            default:
                if (headerImage < 0) headerImage = id(view, "board_header_image");
                if (headerBlur < 0) headerBlur = id(view, "board_header_image_blur");
                if (headerImage != 0) paintHeaderFill(view.findViewById(headerImage), black);
                if (headerBlur != 0) paintHeaderFill(view.findViewById(headerBlur), black);
        }
    }

    /**
     * The header's gray is sema_color_background_secondary, at night a light gray at 30% (#4D72727E
     * in 14.44.0) that reads #333339 over the page. Pinterest's image view hands its background to
     * the rounded image inside it, which turns any fill into a small bitmap with no color to change
     * (seen on a Galaxy S25, #39), so the whole background is swapped for black and given back.
     */
    private static void paintHeaderFill(View view, boolean black) {
        if (view == null) return;
        if (!black) {
            Drawable original = headerFills.remove(view);
            if (original != null) view.setBackground(original);
            return;
        }
        Drawable background = view.getBackground();
        if (background == null || headerFills.containsKey(view)) return;
        headerFills.put(view, background);
        view.setBackground(new ColorDrawable(Color.BLACK));
    }

    /** board_header_image's and board_header_image_blur's ids, read once, 0 for a build without one. */
    static int headerImage = -1, headerBlur = -1;

    /** A tint Pinterest set since the bar turned black is the one off gives back. */
    private static void paintCard(View card, boolean black) {
        if (!black) {
            if (cards.containsKey(card)) card.setBackgroundTintList(cards.remove(card));
            return;
        }
        ColorStateList tint = card.getBackgroundTintList();
        if (card.getBackground() == null || tint != null && isBlack(tint)) return;
        cards.put(card, tint);
        card.setBackgroundTintList(ColorStateList.valueOf(Color.BLACK));
    }

    /**
     * Every button in the row that has a fill under a tint takes Pinterest's tint through the
     * levels curve, or gets Pinterest's own tint back. The row's labels and icons stay as they are.
     */
    private static void tintButtons(View view, boolean black) {
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) tintButtons(group.getChildAt(index), black);
        }
        ColorStateList tint = view.getBackgroundTintList();
        if (tint == null || view.getBackground() == null) return;
        if (!black) {
            if (tint instanceof LeveledTint) view.setBackgroundTintList(((LeveledTint) tint).original);
            return;
        }
        if (tint instanceof LeveledTint) return;
        view.setBackgroundTintList(new LeveledTint(tint));
        Logger.printDebug(() -> "Profile filter " + view.getClass().getSimpleName() + " tinted black");
    }

    /** The lightest a channel of a button gray gets over black for Black buttons to take it. */
    static final int DARK_GRAY_MOST = 0x80;
    /** How far apart a button gray's channels may be, so red, blue and the rest keep their look. */
    static final int GRAY_SPREAD = 0x20;

    /**
     * Called with every Gestalt button right after Pinterest styles it, at the same spot Hide closeup
     * buttons hands the Save button over, in whichever order the two patches went in (#48). With
     * Black buttons on in dark mode, a button Pinterest fills with
     * one of its dark grays, such as Message, Edit profile and Following on a profile, takes that
     * gray through the levels curve the way the profile filters do, so its fill turns black and its
     * label stays. Red, white and see-through buttons keep their look, and so does a button wearing
     * the Save color. Pinterest puts its colors on only when they change, so off, Pause or light mode
     * give Pinterest's own tint back on the button's next look.
     */
    public static void gestaltButton(View button) {
        try {
            if (button == null) return;
            ColorStateList tint = button.getBackgroundTintList();
            boolean black = UiHooks.enabled(FamilyNames.AMOLED_BLACK, Settings.BLACK_BUTTONS) && night(button);
            if (tint instanceof LeveledTint) {
                if (!black) CloseupButtons.tint(button, ((LeveledTint) tint).original);
                return;
            }
            if (!black || tint == null || CloseupButtons.painted(button) || !darkGray(tint.getDefaultColor())) return;
            CloseupButtons.tint(button, new LeveledTint(tint));
            HookStatus.counted(FamilyNames.AMOLED_BLACK, "button tinted black");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, "button", failure);
        }
    }

    /**
     * Called with each of Pinterest's search guides, the chips over search results such as Filter
     * and the rows of suggested searches, right after Pinterest puts its look on (#48). The chip's
     * fill is a shape of its own in Pinterest's secondary gray, sometimes under an outline in a
     * layer. With Black buttons on in dark mode, a fill in one of Pinterest's dark grays turns pure
     * black ({@link BlackFill}) and the chip's text and icons stay. A picked chip's light fill, a
     * colored one and a gradient keep their look. Pinterest builds a new shape each time the chip
     * changes, and off, Pause or light mode give the gray back on its next look.
     */
    public static void searchGuide(View guide) {
        try {
            if (guide == null) return;
            Drawable background = guide.getBackground();
            if (background instanceof LayerDrawable && ((LayerDrawable) background).getNumberOfLayers() > 0)
                background = ((LayerDrawable) background).getDrawable(0);
            if (!(background instanceof GradientDrawable)) return;
            GradientDrawable shape = (GradientDrawable) background;
            ColorStateList fill = shape.getColor();
            boolean black = UiHooks.enabled(FamilyNames.AMOLED_BLACK, Settings.BLACK_BUTTONS) && night(guide);
            if (fill instanceof BlackFill) {
                if (!black) shape.setColor(((BlackFill) fill).original);
                return;
            }
            if (!black || fill == null || shape.getColors() != null || !darkGray(fill.getDefaultColor())) return;
            shape.setColor(new BlackFill(fill));
            HookStatus.counted(FamilyNames.AMOLED_BLACK, "search guide tinted black");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, "search guide", failure);
        }
    }

    /**
     * Called with the rounded row a suggested search sits on in a "Refine your search" list, its
     * picture and text inside, right after Pinterest gives the row its background (14.45.0, #48).
     * The row is a shape in Pinterest's opaque scrim gray (#3A3A36 on a Galaxy S22) loaded from a
     * resource, which every row shares until one is made its own. With Black buttons on in dark
     * mode, a fill in one of Pinterest's dark grays turns pure black ({@link BlackFill}) and the
     * picture and text stay. Pinterest keeps each row and reuses it as the results scroll, so the
     * row is looked at again on its layout passes, where off, Pause or light mode give the gray back.
     */
    public static void searchBubble(View row) {
        try {
            if (row == null) return;
            row.addOnLayoutChangeListener(REPAINT_BUBBLE);
            paintBubble(row, UiHooks.enabled(FamilyNames.AMOLED_BLACK, Settings.BLACK_BUTTONS) && night(row));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, "search bubble", failure);
        }
    }

    /** A Refine your search row's next layout pass paints it for the switch as it stands. */
    private static final View.OnLayoutChangeListener REPAINT_BUBBLE =
            (row, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
                try {
                    paintBubble(row, Utils.settingsReady() && Settings.BLACK_BUTTONS.get() && night(row));
                } catch (Throwable failure) {
                    HookStatus.threw(FamilyNames.AMOLED_BLACK, "search bubble layout", failure);
                }
            };

    private static void paintBubble(View row, boolean black) {
        Drawable background = row.getBackground();
        if (!(background instanceof GradientDrawable)) return;
        GradientDrawable shape = (GradientDrawable) background;
        ColorStateList fill = shape.getColor();
        if (fill instanceof BlackFill) {
            if (!black) shape.setColor(((BlackFill) fill).original);
            return;
        }
        if (!black || fill == null || shape.getColors() != null || !darkGray(fill.getDefaultColor())) return;
        // Shapes loaded from one resource share their fill until one is mutated.
        shape.mutate();
        shape.setColor(new BlackFill(fill));
        HookStatus.counted(FamilyNames.AMOLED_BLACK, "search bubble tinted black");
    }

    /**
     * Called with the account card at the top of Pinterest's own settings (Your account: your photo,
     * name, View profile and Share profile) right after Pinterest builds it (14.45.0, #48). The card
     * is an androidx CardView in Pinterest's subtle gray (#242421 on a Galaxy S22), drawn by
     * CardView's own rounded shape, which takes a tint, so with Black buttons on in dark mode a
     * black tint turns the card black and keeps its corners. Its two buttons are Black buttons' own.
     * The card is looked at again on its layout passes, where off, Pause or light mode give the gray back.
     */
    public static void settingsCard(View card) {
        try {
            if (card == null) return;
            card.addOnLayoutChangeListener(REPAINT_SETTINGS_CARD);
            paintCard(card, UiHooks.enabled(FamilyNames.AMOLED_BLACK, Settings.BLACK_BUTTONS) && night(card));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, "settings card", failure);
        }
    }

    /** The account card's next layout pass paints it for the switch as it stands. */
    private static final View.OnLayoutChangeListener REPAINT_SETTINGS_CARD =
            (card, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
                try {
                    paintCard(card, Utils.settingsReady() && Settings.BLACK_BUTTONS.get() && night(card));
                } catch (Throwable failure) {
                    HookStatus.threw(FamilyNames.AMOLED_BLACK, "settings card layout", failure);
                }
            };

    /**
     * Whether [color] is one of Pinterest's button grays as it shows over black: next to no color
     * in it, and no lighter than {@link #DARK_GRAY_MOST}. None at all stays out.
     */
    static boolean darkGray(int color) {
        int alpha = Color.alpha(color);
        if (alpha == 0) return false;
        int red = Color.red(color) * alpha / 255, green = Color.green(color) * alpha / 255, blue = Color.blue(color) * alpha / 255;
        int most = Math.max(red, Math.max(green, blue)), least = Math.min(red, Math.min(green, blue));
        return most <= DARK_GRAY_MOST && most - least <= GRAY_SPREAD;
    }

    /**
     * [color] as it shows over black, each channel stretched so DARKEST_KEPT and below land on
     * black and white stays white, drawn solid. Pinterest's button gray at night is a light gray at
     * 30% (#4D72727E in 14.44.0), which the curve alone would only lighten. No color stays none.
     */
    static int leveled(int color) {
        int alpha = Color.alpha(color);
        if (alpha == 0) return color;
        return Color.rgb(level(Color.red(color), alpha), level(Color.green(color), alpha), level(Color.blue(color), alpha));
    }

    private static int level(int channel, int alpha) {
        float overBlack = channel * alpha / 255f;
        return Math.max(0, Math.min(255, Math.round((overBlack - DARKEST_KEPT) * 255f / (255 - DARKEST_KEPT))));
    }

    /**
     * Pinterest's tint with each color through the levels curve, state by state: a picked button's
     * white still white. Its gray at rest goes pure black when it's one of the dark button grays,
     * which the curve alone only darkens when it's opaque (14.45.0's #494943 to #0C0C04), and a
     * pressed or picked color keeps the curve. Off, Pause or light mode give back [original].
     */
    static final class LeveledTint extends ColorStateList {
        final ColorStateList original;

        LeveledTint(ColorStateList original) {
            super(new int[][] {new int[0]}, new int[] {atRest(original.getDefaultColor())});
            this.original = original;
        }

        private static int atRest(int color) {
            return darkGray(color) ? Color.BLACK : leveled(color);
        }

        @Override public int getColorForState(int[] stateSet, int defaultColor) {
            int color = original.getColorForState(stateSet, defaultColor);
            return color == original.getDefaultColor() ? atRest(color) : leveled(color);
        }

        @Override public int getDefaultColor() {
            return atRest(original.getDefaultColor());
        }

        @Override public boolean isStateful() {
            return original.isStateful();
        }

        @Override public boolean isOpaque() {
            return original.isOpaque();
        }

        @Override public int getChangingConfigurations() {
            return original.getChangingConfigurations();
        }

        @Override public ColorStateList withAlpha(int alpha) {
            return new LeveledTint(original.withAlpha(alpha));
        }
    }

    /**
     * A search guide's fill: Pinterest's gray at rest pure black, the way the cards built from the
     * same secondary gray go, which the levels curve alone only darkens (#494943 to #0C0C04). Any
     * other state's color goes through the curve. Off, Pause or light mode give back [original].
     */
    static final class BlackFill extends ColorStateList {
        final ColorStateList original;

        BlackFill(ColorStateList original) {
            super(new int[][] {new int[0]}, new int[] {Color.BLACK});
            this.original = original;
        }

        @Override public int getColorForState(int[] stateSet, int defaultColor) {
            int color = original.getColorForState(stateSet, defaultColor);
            return color == original.getDefaultColor() ? Color.BLACK : leveled(color);
        }

        @Override public int getDefaultColor() {
            return Color.BLACK;
        }

        @Override public boolean isStateful() {
            return original.isStateful();
        }

        @Override public boolean isOpaque() {
            return true;
        }

        @Override public int getChangingConfigurations() {
            return original.getChangingConfigurations();
        }

        @Override public ColorStateList withAlpha(int alpha) {
            return new BlackFill(original.withAlpha(alpha));
        }
    }

    /** What runs on a watched view before each of its window's frames. */
    private interface Frame {
        void paint(View view);
    }

    /**
     * Before each frame while a view is in a window, [frame] runs on it. Pinterest recolors some
     * views with no layout pass to catch it, a profile filter button as it's picked for one, and a
     * view that changes redraws on its own, so the draw of the view around it doesn't run either.
     */
    private static final class EveryFrame implements View.OnAttachStateChangeListener, ViewTreeObserver.OnPreDrawListener {
        private final WeakReference<View> watched;
        private final String what;
        private final Frame frame;
        private ViewTreeObserver observer;

        private EveryFrame(View watched, String what, Frame frame) {
            this.watched = new WeakReference<>(watched);
            this.what = what;
            this.frame = frame;
        }

        static void watch(View view, String what, Frame frame) {
            EveryFrame keeper = new EveryFrame(view, what, frame);
            view.addOnAttachStateChangeListener(keeper);
            if (view.isAttachedToWindow()) keeper.onViewAttachedToWindow(view);
        }

        @Override public void onViewAttachedToWindow(View view) {
            stop();
            observer = view.getViewTreeObserver();
            observer.addOnPreDrawListener(this);
        }

        @Override public void onViewDetachedFromWindow(View view) {
            stop();
        }

        private void stop() {
            if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(this);
            observer = null;
        }

        @Override public boolean onPreDraw() {
            try {
                View view = watched.get();
                if (view != null) frame.paint(view);
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.AMOLED_BLACK, what, failure);
            }
            return true;
        }
    }

    /** Off or Pause gives a card its gray back while the menu is still open, on the card's next layout pass. */
    private static final View.OnLayoutChangeListener REPAINT_CARD =
            (card, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
                try {
                    paintFill(card, Utils.settingsReady() && Settings.BLACK_PIN_MENU.get() && night(card), true);
                } catch (Throwable failure) {
                    HookStatus.threw(FamilyNames.AMOLED_BLACK, "pin menu card layout", failure);
                }
            };

    /**
     * Called with each card a pin's menu shows See more or See less on, as Pinterest builds it. The
     * card is a rounded shape in Pinterest's secondary gray under a ripple. Seen on 14.42.0 (#21),
     * where some of Pinterest's themes make that gray see-through, so the sheet's own color shows
     * through it as a lighter gray. A see-through card turns black too.
     */
    public static void pinMenuCard(View card) {
        try {
            if (card == null) return;
            card.addOnLayoutChangeListener(REPAINT_CARD);
            paintFill(card, UiHooks.enabled(FamilyNames.AMOLED_BLACK, Settings.BLACK_PIN_MENU) && night(card), true);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, "pin menu card", failure);
        }
    }

    /**
     * Pinterest's ids are read by name each time a sheet is built, which is once per time it opens.
     * [chips] names a row whose every child is painted, see-through grays included, or is null.
     * [card] names one view painted the same way, or is null. A [generic] sheet is any sheet or menu, and one with a switch of its own, the same view or
     * one inside or around it, keeps that switch: the generic one follows it, whichever was handed
     * over first. An [own] sheet carries the gray on its own fill as well. A [grayOnly] sheet's row
     * and card turn black only where they're gray, so a red in them keeps its red.
     */
    private static void built(View sheet, BooleanSetting setting, boolean generic, boolean own, boolean topBand,
                              boolean grayOnly, String chips, String card, String what, String... fills) {
        try {
            if (sheet == null) return;
            Sheet before = sheets.get(sheet);
            if (generic && before != null && !before.generic) return;
            int[] ids = new int[fills.length];
            for (int index = 0; index < fills.length; index++) ids[index] = id(sheet, fills[index]);
            Sheet known = new Sheet(setting, generic, own, topBand, grayOnly, ids, chips == null ? 0 : id(sheet, chips),
                    card == null ? 0 : id(sheet, card));
            sheets.put(sheet, known);
            if (before == null) {
                sheet.addOnLayoutChangeListener(REPAINT_SHEET);
                sheet.addOnAttachStateChangeListener(LEAVING);
            } else {
                known.band = before.band;
                if (before.generic && !generic) paintSheet(sheet, before, false);
            }
            boolean black = UiHooks.enabled(FamilyNames.AMOLED_BLACK, switchOf(sheet, known)) && night(sheet);
            paintSheet(sheet, known, black);
            if (generic) return;
            List<View> around = new ArrayList<>();
            for (Map.Entry<View, Sheet> open : sheets.entrySet()) {
                View other = open.getKey();
                if (other != null && other != sheet && open.getValue().generic && related(other, sheet)) around.add(other);
            }
            for (View other : around) paintSheet(other, sheets.get(other), black);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, what, failure);
        }
    }

    /** The switch a sheet follows: its own, or for a generic sheet, that of a sheet with one inside or around it. */
    private static BooleanSetting switchOf(View sheet, Sheet known) {
        if (!known.generic) return known.setting;
        for (Map.Entry<View, Sheet> open : sheets.entrySet()) {
            View other = open.getKey();
            if (other != null && other != sheet && !open.getValue().generic && related(other, sheet)) return open.getValue().setting;
        }
        return known.setting;
    }

    /** Whether one view holds the other. */
    private static boolean related(View one, View other) {
        return holds(one, other) || holds(other, one);
    }

    private static boolean holds(View outer, View inner) {
        for (ViewParent parent = inner.getParent(); parent instanceof View; parent = parent.getParent()) {
            if (parent == outer) return true;
        }
        return false;
    }

    private static void paintSheet(View sheet, Sheet known, boolean black) {
        if (known.own) paintFill(sheet, black, false);
        for (int id : known.fills) {
            View fill = id == 0 ? null : sheet.findViewById(id);
            if (fill != null) paintFill(fill, black, false);
        }
        View row = known.chips == 0 ? null : sheet.findViewById(known.chips);
        if (row instanceof ViewGroup) {
            ViewGroup chips = (ViewGroup) row;
            for (int index = 0; index < chips.getChildCount(); index++) {
                View chip = chips.getChildAt(index);
                if (chip != null) paintPart(chip, known, black);
            }
        }
        View card = known.card == 0 ? null : sheet.findViewById(known.card);
        if (card != null) paintPart(card, known, black);
        if (known.topBand) band(sheet, known, black);
        View root = sheet.getRootView();
        View strip = stripIn(root);
        if (strip == null) return;
        known.strip = new WeakReference<>(strip);
        // With Transparent gesture bar on, the page shows through there and nothing paints over it (#59).
        paintStrip(strip, !seeThroughNav() && (black || stripWanted(root, sheet)));
    }

    /**
     * A part of a sheet's row or its card, see-through grays included. On a [Sheet#grayOnly] sheet a
     * part only turns black while it's gray: a part Pinterest tints another color keeps that color,
     * and the gray it had before isn't given back over it.
     */
    private static void paintPart(View part, Sheet known, boolean black) {
        if (!black || !known.grayOnly || grayFilled(part)) {
            paintFill(part, black, true);
            return;
        }
        tints.remove(part);
        Drawable fill = part.getBackground();
        if (fill instanceof GradientDrawable) shapes.remove(fill);
        else if (fill instanceof ColorDrawable) colors.remove(fill);
    }

    /**
     * Whether a part carries one of Pinterest's grays, as its tint, its plain color or its shape's
     * color. A fill this can't read counts as gray, as a sheet's own fills do.
     */
    private static boolean grayFilled(View part) {
        ColorStateList tint = part.getBackgroundTintList();
        if (tint != null) return darkGray(tint.getDefaultColor());
        Drawable fill = part.getBackground();
        if (fill instanceof ColorDrawable) return darkGray(((ColorDrawable) fill).getColor());
        if (fill instanceof GradientDrawable) {
            ColorStateList color = ((GradientDrawable) fill).getColor();
            return color == null || darkGray(color.getDefaultColor());
        }
        return true;
    }

    /**
     * The comments screen keeps the status bar's height as its top padding and draws nothing there,
     * so the window's dark gray shows through above a black list. The band lives in the screen's
     * overlay, sized to that padding on every layout pass, and goes when black isn't wanted or the
     * screen gets a background of its own.
     */
    private static void band(View sheet, Sheet known, boolean black) {
        int top = sheet.getPaddingTop();
        if (!black || top <= 0 || sheet.getBackground() != null) {
            if (known.band != null) sheet.getOverlay().remove(known.band);
            known.band = null;
            return;
        }
        if (known.band == null) {
            known.band = new ColorDrawable(Color.BLACK);
            sheet.getOverlay().add(known.band);
        }
        known.band.setBounds(0, 0, sheet.getWidth(), top);
        known.band.invalidateSelf();
    }

    /**
     * The strip behind the gesture handle draws over the bottom of whatever is open, in the page's
     * gray, so a black sheet ended in a gray band. A black sheet's layout pass paints it, and the
     * sheet leaving the window gives its color back, unless another black sheet in that window
     * or Black gesture strip still wants it. A sheet that leaves at the end of an animation has no
     * parent by then, so the strip is the one its last layout pass found.
     */
    private static final View.OnAttachStateChangeListener LEAVING = new View.OnAttachStateChangeListener() {
        @Override public void onViewAttachedToWindow(View sheet) {}

        @Override public void onViewDetachedFromWindow(View sheet) {
            try {
                Sheet known = sheets.get(sheet);
                View strip = known == null || known.strip == null ? null : known.strip.get();
                if (strip != null) paintStrip(strip, stripWanted(strip.getRootView(), sheet));
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.AMOLED_BLACK, "sheet leaving", failure);
            }
        }
    };

    /**
     * The strip, black or back to its page's color, and the window's own navigation bar band with
     * it. Seen on a Galaxy S25 with three-button navigation: Pinterest also gives the window's
     * navigation bar its page's gray, and the window draws that band over the strip, so a black
     * strip still ended in a gray band. Pinterest colors both again as pages and sheets change, so
     * each band painted black once is checked before every frame from then on.
     */
    private static void paintStrip(View strip, boolean black) {
        if (strip == null) return;
        paintBand(strip, black, "Gesture strip");
        paintBand(strip.getRootView().findViewById(android.R.id.navigationBarBackground), black, "Window navigation bar");
    }

    private static void paintBand(View band, boolean black, String what) {
        if (band == null) return;
        if (!black) {
            uncover(band);
            paint(band, false);
            return;
        }
        String was = colorOf(band);
        // Under the launch logo the band takes the logo's frame color, and its keeper paints it once the logo leaves.
        boolean waits = launchScreenUp(band);
        if (waits) {
            underLaunch(band, true);
        } else {
            uncover(band);
            paint(band, true);
        }
        if (kept.put(band, Boolean.TRUE) != null) return;
        Logger.printDebug(() -> what + " " + was + (waits ? " waits for the launch logo to leave" : " painted black"));
        band.getViewTreeObserver().addOnPreDrawListener(new Keeper(band, what));
    }

    /** Before each frame: a band Pinterest colored again turns black while Black gesture strip or a black sheet still wants it. */
    private static final class Keeper implements ViewTreeObserver.OnPreDrawListener {
        private final WeakReference<View> band;
        private final String what;
        private boolean noted;

        Keeper(View band, String what) {
            this.band = new WeakReference<>(band);
            this.what = what;
        }

        @Override public boolean onPreDraw() {
            try {
                View view = band.get();
                if (view == null) return true;
                if (launchScreenUp(view)) {
                    underLaunch(view, stripWanted(view.getRootView(), null));
                    return true;
                }
                uncover(view);
                if (showsBlack(view) || !stripWanted(view.getRootView(), null)) return true;
                if (!noted) {
                    noted = true;
                    String was = colorOf(view);
                    Logger.printDebug(() -> what + " colored " + was + " again by Pinterest, painted black");
                }
                paint(view, true);
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.AMOLED_BLACK, "gesture strip", failure);
            }
            return true;
        }
    }

    /**
     * Whether a launch screen still covers this band's window. On a cold start Android hands its
     * launch screen to the main screen, then Pinterest shows its own logo and animates it away in a
     * frame of the launch screen's color. The strip and the window's band draw over that frame, so a
     * black band showed as a black line across the bottom of the launch screen, and one in
     * Pinterest's gray as a gray line (#48, 14.45.0 and 14.46.0). The launch lasts until Pinterest's
     * logo has come and gone: the moment between Android's screen and Pinterest's logo ended it.
     */
    static boolean launchScreenUp(View band) {
        View root = band.getRootView();
        Launch launch = launches.get(root);
        if (launch == null) {
            launch = new Launch(root);
            launches.put(root, launch);
        }
        return launch.up(root);
    }

    /** One window's launch: up while a launch screen shows, then over for good once Pinterest's logo leaves or the hold runs out. */
    private static final class Launch {
        private final WeakReference<View> logo;
        private final long watchUntil = SystemClock.uptimeMillis() + LAUNCH_WATCH_MS;
        private long holdUntil;
        /** Whether Android's own launch screen was seen in the window. */
        private boolean androidShown;
        private boolean over;

        Launch(View root) {
            if (launchLogo < 0) launchLogo = id(root, "splash_screen_animation_container");
            logo = new WeakReference<>(launchLogo == 0 ? null : root.findViewById(launchLogo));
        }

        boolean up(View root) {
            if (over) return false;
            long now = SystemClock.uptimeMillis();
            if (ownShows()) {
                if (holdUntil == 0) holdUntil = now + LAUNCH_HOLD_MS;
                if (now > holdUntil) over = true;
                return !over;
            }
            if (androidShows(root)) {
                androidShown = true;
                if (now > watchUntil) over = true;
                return !over;
            }
            // Past the launch: Pinterest's logo came and went, Android's screen left a window with no
            // logo of Pinterest's to follow, or nothing turned up in time.
            if (holdUntil != 0 || (androidShown && logo.get() == null) || now > watchUntil) over = true;
            return false;
        }

        /** The color of the frame Pinterest's logo shows on, while it shows, or 0 when that isn't a plain solid color. */
        int cover() {
            View own = logo.get();
            if (!ownShows()) return 0;
            Drawable frame = own.getBackground();
            if (!(frame instanceof ColorDrawable)) return 0;
            int color = ((ColorDrawable) frame).getColor();
            return opaque(color) ? color : 0;
        }

        private boolean ownShows() {
            View own = logo.get();
            return own != null && own.isAttachedToWindow() && visible(own);
        }

        private static boolean androidShows(View root) {
            if (!(root instanceof ViewGroup)) return false;
            ViewGroup decor = (ViewGroup) root;
            for (int i = 0; i < decor.getChildCount(); i++) {
                View child = decor.getChildAt(i);
                if (child != null && child.getVisibility() == View.VISIBLE && launchScreen(child)) return true;
            }
            return false;
        }
    }

    /** Each band given the launch frame's color: the color it was given, then the one it had before. */
    private static final Map<ColorDrawable, int[]> covers = new WeakHashMap<>();

    /**
     * A band under a launch screen. Black wanted, it takes the color of the frame Pinterest's logo
     * shows on, so no line crosses the launch screen. Otherwise, or under Android's own screen, it
     * keeps Pinterest's color.
     */
    private static void underLaunch(View band, boolean wanted) {
        Launch launch = wanted ? launches.get(band.getRootView()) : null;
        int color = launch == null ? 0 : launch.cover();
        if (color == 0) uncover(band);
        paint(band, false);
        if (color != 0) cover(band, color);
    }

    private static void cover(View band, int color) {
        if (!(band.getBackground() instanceof ColorDrawable)) return;
        ColorDrawable fill = (ColorDrawable) band.getBackground();
        if (fill.getColor() == color) return;
        fill.mutate();
        covers.put(fill, new int[] {color, fill.getColor()});
        fill.setColor(color);
    }

    /** The band's own color back, unless Pinterest colored it since. */
    private static void uncover(View band) {
        if (covers.isEmpty() || !(band.getBackground() instanceof ColorDrawable)) return;
        ColorDrawable fill = (ColorDrawable) band.getBackground();
        int[] covered = covers.remove(fill);
        if (covered != null && fill.getColor() == covered[0]) fill.setColor(covered[1]);
    }

    /** Android's launch screen in the window: its own view on Android 12 and up, androidx's on older versions. */
    private static boolean launchScreen(View view) {
        if ("SplashScreenView".equals(view.getClass().getSimpleName())) return true;
        if (!(view instanceof ViewGroup) || ((ViewGroup) view).getChildCount() != 1) return false;
        if (launchIcon < 0) launchIcon = id(view, "splashscreen_icon_view");
        View only = ((ViewGroup) view).getChildAt(0);
        return launchIcon != 0 && only != null && only.getId() == launchIcon;
    }

    /** Whether the strip shows black now, or carries a background this class never paints. */
    private static boolean showsBlack(View strip) {
        ColorStateList tint = strip.getBackgroundTintList();
        if (tint != null) return isBlack(tint);
        Drawable fill = strip.getBackground();
        return !(fill instanceof ColorDrawable) || ((ColorDrawable) fill).getColor() == Color.BLACK;
    }

    private static String colorOf(View strip) {
        Drawable fill = strip.getBackground();
        return fill instanceof ColorDrawable ? "#" + Integer.toHexString(((ColorDrawable) fill).getColor()) : String.valueOf(fill);
    }

    private static View stripIn(View root) {
        if (gestureStrip < 0) gestureStrip = id(root, "navigation_bar_background");
        return gestureStrip == 0 ? null : root.findViewById(gestureStrip);
    }

    /**
     * The strip Pinterest draws behind the gesture handle in the bar's window, kept once found. A
     * window that shows none on the bar's first draws is searched again on its next few, then counts
     * as having none.
     */
    private static View gestureStrip(View bar) {
        View root = bar.getRootView();
        WeakReference<View> found = strips.get(root);
        View known = found == null ? null : found.get();
        if (known != null) return known;
        Integer missed = misses.get(root);
        if (missed != null && missed >= SEARCHES) return null;
        View strip = stripIn(root);
        if (strip != null) {
            strips.put(root, new WeakReference<>(strip));
            misses.remove(root);
        } else {
            misses.put(root, missed == null ? 1 : missed + 1);
        }
        return strip;
    }

    /**
     * Whether the strip in this window is wanted black: Black gesture strip in dark mode, or a black
     * sheet other than [except] on show. A black bar alone doesn't count, so with only Black bottom
     * bar on the strip keeps Pinterest's color under the black tabs (#56). Transparent gesture bar
     * wins over both: a black sheet painted the strip on Android 11 with it on, so the page had no
     * room to show through (#59).
     */
    private static boolean stripWanted(View root, View except) {
        if (seeThroughNav()) return false;
        return (Utils.settingsReady() && blackStrip() && night(root)) || blackElsewhere(root, except);
    }

    /** Transparent gesture bar on and running: the page shows through behind the gesture handle. */
    private static boolean seeThroughNav() {
        return Utils.settingsReady() && Settings.TRANSPARENT_GESTURE_BAR.get();
    }

    /**
     * Black gesture strip on, and Transparent gesture bar off: with both on, the page showing
     * through behind the gesture handle wins and nothing is painted over it.
     */
    private static boolean blackStrip() {
        return Settings.BLACK_GESTURE_STRIP.get() && !Settings.TRANSPARENT_GESTURE_BAR.get();
    }

    /** Whether a black sheet other than this one, on show, shares the window. */
    private static boolean blackElsewhere(View root, View except) {
        for (Map.Entry<View, Sheet> open : sheets.entrySet()) {
            View sheet = open.getKey();
            if (sheet == null || sheet == except || sheet.getRootView() != root || !visible(sheet)) continue;
            if (Utils.settingsReady() && switchOf(sheet, open.getValue()).get() && night(sheet)) return true;
        }
        return false;
    }

    /** A pin's page keeps the bar in the window and hides it. */
    private static boolean visible(View view) {
        for (View current = view; current != null;) {
            if (current.getVisibility() != View.VISIBLE) return false;
            current = current.getParent() instanceof View ? (View) current.getParent() : null;
        }
        return true;
    }

    /**
     * Called with each toast as Pinterest's container builds it, before it's shown. Every toast is
     * a new view, so nothing has to go back when the switch goes off. In dark mode Pinterest's toast
     * is white with dark words, so the words and icons turn white with it. A picture, an avatar and
     * a button keep their own colors.
     */
    public static void toast(View toast) {
        try {
            if (toast == null || !UiHooks.enabled(FamilyNames.AMOLED_BLACK, Settings.BLACK_TOASTS) || !night(toast)) return;
            paintToast(toast);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, "toast", failure);
        }
    }

    private static void paintToast(View view) {
        String name = view.getClass().getName();
        if (view instanceof Button || name.endsWith(".GestaltThumbnail") || name.endsWith(".GestaltAvatar")) return;
        paintFill(view, true, true);
        if (view instanceof TextView) {
            ((TextView) view).setTextColor(Color.WHITE);
        } else if (view instanceof ImageView && name.startsWith("com.pinterest.gestalt.icon")) {
            ((ImageView) view).setImageTintList(ColorStateList.valueOf(Color.WHITE));
        }
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int index = 0; index < group.getChildCount(); index++) paintToast(group.getChildAt(index));
    }

    /**
     * A view that holds a sheet's gray, whether as its own fill or as a layer of one. A ripple is a
     * layer list too. [washes] also takes a layer's see-through gray, as [paint] does for a shape.
     * A tint draws over every layer's own color (14.43.0's Gestalt buttons, #21), so it's the tint
     * that changes then.
     */
    private static void paintFill(View fill, boolean black, boolean washes) {
        if (fill.getBackgroundTintList() != null || tints.containsKey(fill)) {
            tint(fill, black, washes);
            return;
        }
        Drawable background = fill.getBackground();
        if (background instanceof LayerDrawable) paint((LayerDrawable) background, black, washes);
        else if (background instanceof GradientDrawable) {
            GradientDrawable shape = (GradientDrawable) background;
            if (!washes && (shape.getColors() != null || fades.containsKey(shape))) paintFade(shape, black);
            else paint(shape, black, washes);
        }
        else if (background instanceof ColorDrawable) paint((ColorDrawable) background, black, washes);
    }

    /** A sheet's fade into its buttons, a gradient from the sheet's gray to clear: the same fade, from black. */
    private static void paintFade(GradientDrawable fade, boolean black) {
        if (!black) {
            int[] original = fades.remove(fade);
            if (original != null) fade.setColors(original);
            return;
        }
        int[] stops = fade.getColors();
        if (stops == null || fades.containsKey(fade)) return;
        int[] dark = new int[stops.length];
        for (int index = 0; index < stops.length; index++) dark[index] = stops[index] & 0xFF000000;
        if (Arrays.equals(dark, stops)) return;
        fade.mutate();
        fades.put(fade, stops);
        fade.setColors(dark);
    }

    /**
     * A sheet's rounded card is a solid shape layered over a clear one. Layers loaded from one
     * resource share their shapes until the whole drawable is mutated, and Pinterest's other
     * sheets load the same one.
     */
    private static void paint(LayerDrawable layers, boolean black, boolean washes) {
        if (black) layers.mutate();
        for (int index = 0; index < layers.getNumberOfLayers(); index++) {
            Drawable layer = layers.getDrawable(index);
            if (layer instanceof GradientDrawable) paint((GradientDrawable) layer, black, washes);
        }
    }

    /** The switch that paints a sheet and the ids of the views that carry its gray, 0 for one this build has none of. */
    private static final class Sheet {
        final BooleanSetting setting;
        /** Whether it's any sheet or menu, which follows a sheet with a switch of its own inside or around it. */
        final boolean generic;
        /** Whether the sheet's own fill carries the gray too. */
        final boolean own;
        /** Whether the band under the status bar turns black with the sheet. */
        final boolean topBand;
        /** Whether its row and card turn black only where they're gray. */
        final boolean grayOnly;
        final int[] fills;
        /** The row whose children each carry the gray, 0 for none. */
        final int chips;
        /** A view inside the sheet that carries the gray, see-through or not, 0 for none. */
        final int card;
        /** The strip behind the gesture handle in the window the sheet was last laid out in. */
        WeakReference<View> strip;
        /** The black band over the sheet's top padding while it's drawn, null otherwise. */
        ColorDrawable band;

        Sheet(BooleanSetting setting, boolean generic, boolean own, boolean topBand, boolean grayOnly, int[] fills, int chips, int card) {
            this.setting = setting;
            this.generic = generic;
            this.own = own;
            this.topBand = topBand;
            this.grayOnly = grayOnly;
            this.fills = fills;
            this.chips = chips;
            this.card = card;
        }
    }

    private static boolean underBar(View view) {
        if (bars.isEmpty()) return false;
        for (ViewParent parent = view.getParent(); parent instanceof View; parent = parent.getParent()) {
            if (bars.containsKey(parent)) return true;
        }
        return false;
    }

    /**
     * The switch read again for a layout pass or a frame of glass, which come far more often than
     * the bar's own draw, so it isn't counted as another call.
     */
    private static boolean wanted(View view) {
        return Utils.settingsReady() && Settings.BLACK_BOTTOM_BAR.get() && night(view);
    }

    /** The bar, its tab row and its tabs. The strip behind the gesture handle is no part of it (#56). */
    private static void paintBar(View bar, boolean black) {
        bars.put(bar, black);
        paint(bar, black);
        if (!(bar instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) bar;
        for (int index = 0; index < group.getChildCount(); index++) {
            View child = group.getChildAt(index);
            // The tab row is a plain LinearLayout. Pinterest's own views beside it keep their colors.
            if (child == null || child.getClass() != LinearLayout.class) continue;
            paint(child, black);
            tabs((ViewGroup) child, black);
        }
    }

    /**
     * Where the bar shows its tabs apart, each tab tints its own rounded background gray. A search
     * tab is a plain frame around Pinterest's search pill instead, and the pill carries the gray
     * itself or on the container inside it.
     */
    private static void tabs(ViewGroup row, boolean black) {
        if (tabRoot < 0) tabRoot = id(row, "tab_item_root");
        if (searchText < 0) searchText = id(row, "static_search_text");
        if (searchContainer < 0) searchContainer = id(row, "static_search_bar_container");
        for (int index = 0; index < row.getChildCount(); index++) {
            View tab = row.getChildAt(index);
            if (tab == null) continue;
            View background = tabRoot == 0 ? null : tab.findViewById(tabRoot);
            if (background != null) {
                paint(background, black);
                continue;
            }
            View text = searchText == 0 ? null : tab.findViewById(searchText);
            if (text == null) continue;
            paintPill(childHolding(tab, text), black);
            if (searchContainer != 0) paintPill(tab.findViewById(searchContainer), black);
        }
    }

    /**
     * Where the bar floats over the page and the phone doesn't blur, the pill is a shape filled
     * with Pinterest's half see-through wash, and that wash is its gray. A pill with no fill at
     * all sits over glass and is left alone.
     */
    private static void paintPill(View pill, boolean black) {
        if (pill == null) return;
        Drawable background = pill.getBackground();
        boolean tinted = pill.getBackgroundTintList() != null || tints.containsKey(pill);
        if (!tinted && background instanceof GradientDrawable) paint((GradientDrawable) background, black, true);
        else paint(pill, black);
    }

    /** The direct child of the tab that the inner view sits in, or null when that view isn't under the tab. */
    private static View childHolding(View tab, View inner) {
        View child = inner;
        while (child != null && child.getParent() != tab) {
            child = child.getParent() instanceof View ? (View) child.getParent() : null;
        }
        return child;
    }

    private static int id(View view, String name) {
        return view.getResources().getIdentifier(name, "id", view.getContext().getPackageName());
    }

    static boolean night(View view) {
        return (view.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    private static void paint(View view, boolean black) {
        if (view == null) return;
        // A tint colors the whole background over its own fill, so the tint is what changes.
        if (view.getBackgroundTintList() != null || tints.containsKey(view)) {
            tint(view, black);
            return;
        }
        Drawable background = view.getBackground();
        if (background instanceof GradientDrawable) paint((GradientDrawable) background, black);
        else if (background instanceof ColorDrawable) paint((ColorDrawable) background, black);
    }

    private static void paint(GradientDrawable shape, boolean black) {
        paint(shape, black, false);
    }

    /** [washes] also takes a fill that is partly see-through, never one that is fully clear. */
    private static void paint(GradientDrawable shape, boolean black, boolean washes) {
        if (!black) {
            ColorStateList original = shapes.remove(shape);
            if (original != null) shape.setColor(original);
            return;
        }
        ColorStateList fill = shape.getColor();
        if (fill == null || shape.getColors() != null || isBlack(fill)) return;
        int alpha = Color.alpha(fill.getDefaultColor());
        if (washes ? alpha == 0 : alpha != 0xFF) return;
        // Drawables loaded from one resource share their state until one is mutated, and the bar's
        // shape comes from a resource other views could load too.
        shape.mutate();
        shapes.put(shape, fill);
        shape.setColor(Color.BLACK);
    }

    private static void tint(View view, boolean black) {
        tint(view, black, false);
    }

    /** [washes] also takes a tint that is partly see-through, never one that is fully clear. */
    private static void tint(View view, boolean black, boolean washes) {
        if (!black) {
            ColorStateList original = tints.remove(view);
            if (original != null) view.setBackgroundTintList(original);
            return;
        }
        ColorStateList tint = view.getBackgroundTintList();
        if (tint == null || isBlack(tint)) return;
        int alpha = Color.alpha(tint.getDefaultColor());
        if (washes ? alpha == 0 : alpha != 0xFF) return;
        tints.put(view, tint);
        view.setBackgroundTintList(ColorStateList.valueOf(Color.BLACK));
    }

    private static void paint(ColorDrawable fill, boolean black) {
        paint(fill, black, false);
    }

    /** [washes] also takes a fill that is partly see-through, never one that is fully clear. */
    private static void paint(ColorDrawable fill, boolean black, boolean washes) {
        if (!black) {
            Integer original = colors.remove(fill);
            // Pinterest gives the strip each page's own color, and a color it set since isn't ours to undo.
            if (original != null && fill.getColor() == Color.BLACK) fill.setColor(original);
            return;
        }
        int color = fill.getColor();
        int alpha = Color.alpha(color);
        if ((washes ? alpha == 0 : alpha != 0xFF) || color == Color.BLACK) return;
        fill.mutate();
        colors.put(fill, color);
        fill.setColor(Color.BLACK);
    }

    private static boolean opaque(int color) {
        return Color.alpha(color) == 0xFF;
    }

    private static boolean isBlack(ColorStateList fill) {
        return !fill.isStateful() && fill.getDefaultColor() == Color.BLACK;
    }
}
