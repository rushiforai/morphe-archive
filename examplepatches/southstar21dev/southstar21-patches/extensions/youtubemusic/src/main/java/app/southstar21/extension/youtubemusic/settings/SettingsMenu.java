package app.southstar21.extension.youtubemusic.settings;

import android.animation.TimeInterpolator;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.southstar21.extension.shared.community.CommunityApp;
import app.southstar21.extension.shared.community.CommunityPatch;
import app.southstar21.extension.shared.community.Pages;
import app.southstar21.extension.shared.community.Reports;
import app.southstar21.extension.shared.settings.BottomSheet;
import app.southstar21.extension.shared.settings.ColorMath;
import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.HeroView;
import app.southstar21.extension.shared.settings.Motion;
import app.southstar21.extension.shared.settings.RestartSplash;
import app.southstar21.extension.shared.settings.SystemColors;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.southstar21.extension.shared.settings.Tr;
import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;

/**
 * Full-screen southstar21 Patches menu, built like the Instagram patches' menu: it grows out of the
 * button that opened it over a picture of YouTube Music, the first page lists the included
 * patches under the logo and a search over every setting, and a patch's row slides in its page,
 * its icon flying along. Pages slide back with back, the back gesture dragging them as it goes.
 * Always in the dark palette, as YouTube Music is always dark. Built from plain views so it
 * needs no resources.
 * <p>
 * Patches and their settings are declared in {@link Patches}. A patch's page is built from its
 * {@link PatchSettings} groups by {@link MenuPatchPages#buildPatchPage}. The pieces here that pages are made of (frame, cards, rows, sheets)
 * are package-private for them.
 * <p>
 * This class opens and closes the menu, moves between pages and builds their frame and the blocks
 * they're made of; each of its parts is a class of its own, made with the menu: the home
 * ({@link MenuHome}), a patch's page ({@link MenuPatchPages}), search ({@link MenuSearch}), the
 * rows ({@link MenuRows}), the sheets ({@link MenuSheets}), the restart banner ({@link MenuRestart})
 * and the undo bar ({@link MenuUndo}).
 */
@SuppressWarnings("deprecation")
public final class SettingsMenu {
    static final long PUSH_MS = 320;
    /** Press feedback: how far an icon or a row's icon dips, and how far a button or pill does. */
    static final float PRESS_ICON = 0.92f, PRESS_BUTTON = 0.97f;
    /** The gap that stands in for a card's missing heading, on the home and on every page. */
    static final int UNTITLED_GAP_DP = 20;
    /** Line spacing of the small print under a card, on the home and on every page. */
    static final float FOOTNOTE_SPACING = 1.2f;

    final Activity activity;
    final float density;
    /** YouTube Music is always dark. */
    final boolean dark = true;

    Dialog dialog;
    FrameLayout root;
    FrameLayout pages;
    View restartBanner;
    /** Restart settings now different from that value: key to the name shown in the banner. */
    static final Map<String, String> restartChanged = new LinkedHashMap<>();
    /** The "changed" dots on screen, by setting key. */
    private final Map<String, List<View>> dots = new HashMap<>();
    View undoBar;
    /** The key of a row to scroll to and make glow on the next page pushed, after picking it in search. */
    String pendingReveal;
    /** The icon of the row just tapped, flown into the next page's header. */
    View sharedIcon;
    /** The system's predictive back callback (API 34+). */
    private Object backCallback;
    private boolean backRegistered;
    /** The views of the page being dragged back by the predictive back gesture. */
    private View backTop, backBelow;
    /** Open pages, the list at the bottom. */
    private final ArrayDeque<Page> stack = new ArrayDeque<>();
    /** Set while a page slides, so a quick second tap or back press can't mix up the pages. */
    boolean animating;
    /** A back press that came while a page slid: it goes back once the page is in place. */
    /** Lets the rows of the page on top arrive one by one ({@link Motion#cascade}), {@code delayMs} from now. */
    private void cascadeTopPage(long delayMs) {
        if (pages.getChildCount() == 0) return;
        View top = pages.getChildAt(pages.getChildCount() - 1);
        ScrollView scroll = top instanceof ViewGroup ? findScroll((ViewGroup) top) : null;
        if (scroll != null && scroll.getChildAt(0) instanceof ViewGroup) {
            Motion.cascade((ViewGroup) scroll.getChildAt(0), delayMs);
        }
    }

    /** Which way a page slides in from: 1 from the right, -1 from the left when laid out right to left. */
    private float slide() {
        return Dims.menuRtl(activity) ? -1f : 1f;
    }

    private boolean backQueued;
    /** The page sliding away while going back; the page under it is already the one on top. */
    private View leaving;
    /** YouTube Music's own views, zoomed a little behind the menu as it opens. */
    private final List<View> behind = new ArrayList<>();
    /** Shades YouTube Music while the menu covers it. */
    private View scrim;
    boolean closing;
    final MenuHome home;
    final MenuPatchPages patchPages;
    final MenuSearch search;
    final MenuRows rows;
    final MenuSheets sheets;
    final MenuRestart restart;
    final MenuUndo undo;

    /** A page and how to build it again, so a page shows what changed when it's back on top. */
    interface Page {
        View build();
    }

    public static void show(Activity activity) {
        show(activity, null);
    }

    /**
     * Opens the menu from {@code source} (the top bar's button): it grows out of it the way an app
     * opens from its icon on iOS, while YouTube Music zooms in a little behind it.
     */
    public static void show(Activity activity, View source) {
        try {
            // A second tap while the menu is on its way (or open) doesn't stack another one on it.
            SettingsMenu open = current != null ? current.get() : null;
            if (open != null && open.activity == activity && !open.gone) return;
            Settings.init(activity);
            CommunityApp.init(new MusicCommunity());
            HeroView.lighterMenu(Performance.LIGHTER_MENU::get);
            SettingsMenu menu = new SettingsMenu(activity);
            current = new java.lang.ref.WeakReference<>(menu);
            if (source != null && source.isAttachedToWindow()) {
                int[] at = new int[2];
                source.getLocationOnScreen(at);
                // A rounded square, about the size of an app icon, centered on the button.
                float side = Math.min(source.getHeight(), 44 * menu.density);
                float cx = at[0] + source.getWidth() / 2f, cy = at[1] + source.getHeight() / 2f;
                menu.origin = new android.graphics.RectF(cx - side / 2, cy - side / 2, cx + side / 2, cy + side / 2);
            }
            menu.open();
        } catch (Throwable t) {
            current = null;
            Log.e(YouTubeMusicHooks.TAG, "Settings menu failed", t);
        }
    }

    /** Opens the menu on the page of the theme {@code id}, for a link to it. */
    public static void openTheme(Activity activity, String id) {
        show(activity);
        SettingsMenu menu = current != null ? current.get() : null;
        if (menu != null) menu.showTheme(new android.os.Handler(android.os.Looper.getMainLooper()), id, 25);
    }

    /** Once the menu is up, which it is a moment after it's asked to open. */
    private void showTheme(android.os.Handler handler, String id, int tries) {
        handler.postDelayed(() -> {
            if (gone || community() == null || !community().hasThemes()) return;
            if (pages != null && pages.isAttachedToWindow() && !animating && !stack.isEmpty()) community().openLinked(id);
            else if (tries > 0) showTheme(handler, id, tries - 1);
        }, tries == 25 ? 450 : 120);
    }

    /** The menu last opened, while it's on its way or open; weak, so it never keeps an Activity. */
    private static java.lang.ref.WeakReference<SettingsMenu> current;

    /** Whether the menu is open: it covers the screen, so nothing under it needs to move. */
    public static boolean isShowing() {
        SettingsMenu open = current != null ? current.get() : null;
        return open != null && open.dialog != null && open.dialog.isShowing();
    }
    /** Closed, or never shown: a tap on the button may open a new menu. */
    private boolean gone;

    private SettingsMenu(Activity activity) {
        this.activity = activity;
        // The phone's, YouTube Music's or the picked language, read again each time the menu opens.
        Settings.applyMenuLanguage(activity);
        // YouTube Music's bar is always glass, so the menu's switches and sliders are too.
        Fluid.setControlStyle(() -> true);
        this.density = activity.getResources().getDisplayMetrics().density;
        home = new MenuHome(this);
        patchPages = new MenuPatchPages(this);
        search = new MenuSearch(this);
        rows = new MenuRows(this);
        sheets = new MenuSheets(this);
        restart = new MenuRestart(this);
        undo = new MenuUndo(this);
    }

    private Pages community;

    /** Community, its bug reports and suggestions, or null when this build doesn't have the patch for them. */
    Pages community() {
        if (!CommunityPatch.isIncluded()) return null;
        if (community == null) community = MusicCommunity.pages(this);
        return community;
    }

    Reports reports() {
        Pages community = community();
        return community != null ? community.reports : null;
    }

    // region Opening and closing

    /**
     * Takes a picture of YouTube Music first, so the zoom behind the menu moves a picture: zooming
     * YouTube Music itself makes it draw its whole screen, glass bar and all, on every frame.
     */
    private void open() {
        Window app = activity.getWindow();
        View decor = app != null ? app.getDecorView() : null;
        if (android.os.Build.VERSION.SDK_INT >= 26 && decor != null && decor.getWidth() > 0 && decor.getHeight() > 0) {
            try {
                android.graphics.Bitmap shot = android.graphics.Bitmap.createBitmap(decor.getWidth(), decor.getHeight(),
                        android.graphics.Bitmap.Config.ARGB_8888);
                android.view.PixelCopy.request(app, shot,
                        result -> openSafely(result == android.view.PixelCopy.SUCCESS ? shot : null),
                        new android.os.Handler(android.os.Looper.getMainLooper()));
                return;
            } catch (Throwable ignored) {
                // Without the picture.
            }
        }
        open(null);
    }

    /** From the picture's callback, where nothing above catches: a failure never closes YouTube Music. */
    private void openSafely(android.graphics.Bitmap shot) {
        try {
            open(shot);
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Settings menu failed", t);
            gone = true;
            try {
                if (dialog != null) dialog.dismiss();
            } catch (Throwable ignored) {
                // It never came up.
            }
        }
    }

    /** The picture of YouTube Music behind the menu, zoomed in its place; null when there's none. */
    private ImageView backdrop;

    private void open(android.graphics.Bitmap shot) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            gone = true;
            return;
        }
        dialog = new Dialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar) {
            @Override
            public void onBackPressed() {
                if (!pop()) close();
            }
        };
        // The menu's window is see-through: the menu grows over YouTube Music, which zooms in a
        // little under a shade, like the home screen behind an opening app.
        FrameLayout shell = new FrameLayout(activity);
        if (shot != null) {
            backdrop = new ImageView(activity);
            backdrop.setScaleType(ImageView.ScaleType.FIT_XY);
            backdrop.setImageBitmap(shot);
            shell.addView(backdrop, new FrameLayout.LayoutParams(shot.getWidth(), shot.getHeight()));
        }
        scrim = new View(activity) {
            // One fill: its alpha applies to it directly, no layer needed.
            @Override
            public boolean hasOverlappingRendering() {
                return false;
            }
        };
        scrim.setBackgroundColor(Color.BLACK);
        scrim.setAlpha(0f);
        shell.addView(scrim, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        shell.addView(buildRoot(), new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        // Changes from an earlier visit that still wait for a restart.
        if (!restartChanged.isEmpty()) restart.updateRestartBanner();
        Fluid.mirrorText(shell);
        dialog.setContentView(app.southstar21.extension.shared.settings.Dims.inMenuDirection(shell));
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.setStatusBarColor(Color.TRANSPARENT);
            window.setNavigationBarColor(Color.TRANSPARENT);
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setWindowAnimations(0);
            window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        // Turned or resized with the menu open: where things sit is looked up again. The picture is
        // of the old size, so it's stretched to the new one behind the shade.
        shell.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if (ol == or || (r - l == or - ol && b - t == ob - ot)) return;
            shellAt = null;
            pivotsSet = false;
            origin = null;
            if (backdrop == null) return;
            backdrop.post(() -> {
                View under = activity.getWindow().getDecorView();
                ViewGroup.LayoutParams lp = backdrop.getLayoutParams();
                lp.width = under.getWidth();
                lp.height = under.getHeight();
                backdrop.setLayoutParams(lp);
            });
        });
        Window app = activity.getWindow();
        if (backdrop != null) {
            behind.add(backdrop);
        } else if (app != null && app.getDecorView() instanceof ViewGroup) {
            ViewGroup decor = (ViewGroup) app.getDecorView();
            for (int i = 0; i < decor.getChildCount(); i++) behind.add(decor.getChildAt(i));
        }
        dialog.setOnDismissListener(d -> {
            gone = true;
            // However the menu went away, YouTube Music goes back where it was.
            for (View view : behind) {
                view.setScaleX(1f);
                view.setScaleY(1f);
            }
        });
        push(home::buildPatchList, false);
        // The first page's rows arrive one by one as the menu grows open, like any page opened later.
        cascadeTopPage(OPEN_MS / 4);
        root.setAlpha(0f);
        // Rebuilt under it (a new font or display size): the menu goes with its activity, not leaked.
        BottomSheet.dismissWithActivity(activity, dialog);
        dialog.show();
        updateBackCallback();
        root.getViewTreeObserver().addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                root.getViewTreeObserver().removeOnPreDrawListener(this);
                setOpenProgress(0f);
                // The first frame builds the whole menu and its window: start moving once that's
                // done, so the first steps of the animation don't get swallowed by it.
                root.buildLayer();
                android.view.Choreographer c = android.view.Choreographer.getInstance();
                // Not if it's already closing (back pressed this soon).
                c.postFrameCallback(t1 -> c.postFrameCallback(t2 -> {
                    if (!closing) animateOpen(1f, OPEN_MS, Motion.SPRING, null);
                }));
                return true;
            }
        });
    }

    private static final long OPEN_MS = 520;

    /** Where the menu grows from and shrinks back into, on screen; null for the middle of the screen. */
    private android.graphics.RectF origin;
    private final android.graphics.RectF frame = new android.graphics.RectF();
    private final android.graphics.RectF from = new android.graphics.RectF();
    private float frameRadius;

    /** How far the menu has grown: 0 the icon, 1 covering YouTube Music. */
    private float openProgress;
    private android.animation.ValueAnimator openAnimator;

    /** Where the shell sits on screen; it never moves, so it's looked up once. */
    private int[] shellAt;
    private float clipHeight;
    private boolean layered, pivotsSet;

    /** One outline for every frame, reading the frame's size: no new object per frame. */
    private final android.view.ViewOutlineProvider openOutline = new android.view.ViewOutlineProvider() {
        @Override
        public void getOutline(View view, android.graphics.Outline outline) {
            outline.setRoundRect(0, 0, view.getWidth(), Math.round(Math.min(view.getHeight(), clipHeight)), frameRadius);
        }
    };

    /**
     * Places the menu {@code f} of the way from its icon (0) to full screen (1): a rounded card
     * whose frame morphs from the icon's square to the screen, the menu scaled to its width inside.
     * It never gets bigger than the screen.
     */
    private void setOpenProgress(float f) {
        if (f < 1f) unsettle();
        openProgress = f;
        float width = root.getWidth(), height = root.getHeight();
        if (width <= 0 || height <= 0) return;
        if (shellAt == null) {
            shellAt = new int[2];
            ((View) root.getParent()).getLocationOnScreen(shellAt);
        }
        android.graphics.RectF from = this.from;
        if (origin != null) {
            from.set(origin);
            from.offset(-shellAt[0], -shellAt[1]);
        } else {
            float side = 64 * density;
            from.set(width / 2 - side / 2, height / 2 - side / 2, width / 2 + side / 2, height / 2 + side / 2);
        }
        frame.set(ColorMath.lerp(from.left, 0, f), ColorMath.lerp(from.top, 0, f), ColorMath.lerp(from.right, width, f), ColorMath.lerp(from.bottom, height, f));
        float scale = frame.width() / width;
        // Rounded like an icon at first, like the screen's corners on the way, square once it's there.
        float radius = ColorMath.lerp(from.width() * 0.3f, 38 * density, Math.min(1f, f));
        if (f > 0.9f) radius *= Math.max(0f, (1f - f) / 0.1f);
        frameRadius = radius / Math.max(0.01f, scale);
        clipHeight = frame.height() / Math.max(0.01f, scale);

        boolean settled = f >= 1f;
        // While it moves the menu is drawn once into a layer, and each frame only moves, scales
        // and fades that picture: nothing inside is drawn again.
        if (settled == layered) {
            layered = !settled;
            root.setLayerType(layered ? View.LAYER_TYPE_HARDWARE : View.LAYER_TYPE_NONE, null);
            root.setElevation(layered ? 12 * density : 0f);
            root.setClipToOutline(layered);
            root.setOutlineProvider(layered ? openOutline : android.view.ViewOutlineProvider.BACKGROUND);
        }
        root.setPivotX(0f);
        root.setPivotY(0f);
        root.setScaleX(scale);
        root.setScaleY(scale);
        root.setTranslationX(frame.left);
        root.setTranslationY(frame.top);
        // The menu shows through as it leaves the icon.
        root.setAlpha(Math.max(0f, Math.min(1f, f / 0.25f)));
        if (layered) root.invalidateOutline();

        // YouTube Music zooms in toward the icon and dims, like the home screen behind an opening app.
        float zoom = 1f + 0.08f * Math.max(0f, Math.min(1.1f, f));
        if (!pivotsSet) {
            pivotsSet = true;
            float px = origin != null ? origin.centerX() : width / 2, py = origin != null ? origin.centerY() : height / 2;
            if (backdrop != null) {
                // The picture sits where YouTube Music is on screen, which the menu's window may not.
                int[] decorAt = new int[2];
                activity.getWindow().getDecorView().getLocationOnScreen(decorAt);
                backdrop.setTranslationX(decorAt[0] - shellAt[0]);
                backdrop.setTranslationY(decorAt[1] - shellAt[1]);
                backdrop.setPivotX(px - decorAt[0]);
                backdrop.setPivotY(py - decorAt[1]);
            } else {
                for (View view : behind) {
                    view.setPivotX(px - view.getLeft());
                    view.setPivotY(py - view.getTop());
                }
            }
        }
        for (View view : behind) {
            view.setScaleX(zoom);
            view.setScaleY(zoom);
        }
        scrim.setAlpha(0.5f * Math.max(0f, Math.min(1f, f)));
    }

    /**
     * Retakes the picture of YouTube Music, which may have changed under the menu (a new glass
     * style, say), then runs {@code then}. YouTube Music's own window is copied, so the menu isn't in it.
     */
    private void refreshBackdrop(Runnable then) {
        unsettle();
        Window app = activity.getWindow();
        if (backdrop == null || app == null || android.os.Build.VERSION.SDK_INT < 26) {
            if (then != null) then.run();
            return;
        }
        View decor = app.getDecorView();
        try {
            android.graphics.Bitmap shot = android.graphics.Bitmap.createBitmap(decor.getWidth(), decor.getHeight(),
                    android.graphics.Bitmap.Config.ARGB_8888);
            android.view.PixelCopy.request(app, shot, result -> {
                if (result == android.view.PixelCopy.SUCCESS) backdrop.setImageBitmap(shot);
                if (then != null) then.run();
            }, new android.os.Handler(android.os.Looper.getMainLooper()));
        } catch (Throwable t) {
            if (then != null) then.run();
        }
    }

    private void animateOpen(float target, long duration, Runnable end) {
        animateOpen(target, duration, Motion.CLOSE, end);
    }

    private void animateOpen(float target, long duration, android.animation.TimeInterpolator curve, Runnable end) {
        if (openAnimator != null) openAnimator.cancel();
        android.animation.ValueAnimator animator = android.animation.ValueAnimator.ofFloat(openProgress, target);
        animator.setDuration(duration);
        animator.setInterpolator(curve);
        animator.addUpdateListener(a -> setOpenProgress((float) a.getAnimatedValue()));
        animator.addListener(new android.animation.AnimatorListenerAdapter() {
            boolean cancelled;

            @Override
            public void onAnimationCancel(android.animation.Animator animation) {
                cancelled = true;
            }

            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                if (!cancelled && target >= 1f) settled();
                if (!cancelled && end != null) end.run();
            }
        });
        openAnimator = animator;
        animator.start();
    }

    /**
     * The menu is open and covers YouTube Music completely: the picture behind it and the shade
     * aren't drawn under every frame of the menu. {@link #unsettle} brings them back.
     */
    private void settled() {
        if (closing || openProgress < 1f || dialog == null || !dialog.isShowing()) return;
        if (backdrop != null) backdrop.setVisibility(View.GONE);
        scrim.setVisibility(View.GONE);
    }

    private void unsettle() {
        if (backdrop != null && backdrop.getVisibility() != View.VISIBLE) backdrop.setVisibility(View.VISIBLE);
        if (scrim != null && scrim.getVisibility() != View.VISIBLE) scrim.setVisibility(View.VISIBLE);
    }

    /** Shrinks the menu back into its button, YouTube Music coming back with it, then closes it. */
    void close() {
        if (closing) return;
        closing = true;
        endFlight();
        updateBackCallback();
        search.hideKeyboard(root);
        long duration = Math.max(200, Math.round(440 * Math.min(1f, openProgress)));
        refreshBackdrop(() -> animateOpen(0f, duration, () -> {
            if (dialog.isShowing()) dialog.dismiss();
        }));
    }

    private View buildRoot() {
        root = new FrameLayout(activity);
        // The pages' own color, so the strip behind the navigation bar matches them.
        root.setBackgroundColor(pal().bg);

        pages = new FrameLayout(activity);
        root.addView(pages, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        restartBanner = restart.buildRestartBanner();
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        lp.setMargins(dp(12), 0, dp(12), dp(12));
        root.addView(restartBanner, lp);
        restartBanner.setVisibility(View.GONE);

        undoBar = undo.buildUndoBar();
        FrameLayout.LayoutParams undoLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        undoLp.setMargins(dp(12), 0, dp(12), dp(12));
        root.addView(undoBar, undoLp);
        undoBar.setVisibility(View.GONE);

        // The window is drawn edge to edge: keep the content clear of the status and nav bars.
        // The pages run on under the status bar, behind their glass band (see Shell).
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(insets.getSystemWindowInsetLeft(), 0,
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            applyTopInset(insets.getSystemWindowInsetTop());
            return insets.consumeSystemWindowInsets();
        });
        return root;
    }

    // endregion

    // region Navigation

    /** Slides {@code page} in over the one on top. */
    void push(Page page, boolean animate) {
        View from = sharedIcon;
        sharedIcon = null;
        if (animating) return;
        endFlight();
        View previous = pages.getChildCount() > 0 ? pages.getChildAt(pages.getChildCount() - 1) : null;
        View view = page.build();
        stack.push(page);
        pages.addView(view);
        updateBackCallback();
        String reveal = pendingReveal;
        pendingReveal = null;
        if (reveal != null) view.postDelayed(() -> search.revealRow(view, reveal), animate ? PUSH_MS : 60);
        if (!animate || previous == null) return;
        // The rows follow the page in, one by one (only on a forward open, never on back or a rebuild).
        if (reveal == null) cascadeTopPage(PUSH_MS / 5);
        if (from != null) flyIconAfterLayout(view, from, view.findViewWithTag("shared_icon"));

        float width = pages.getWidth() > 0 ? pages.getWidth() : activity.getResources().getDisplayMetrics().widthPixels;
        view.setTranslationX(slide() * width);
        view.setElevation(dp(2));
        animating = true;
        view.animate().translationX(0f).setDuration(PUSH_MS).setInterpolator(ease())
                .withEndAction(() -> {
                    animating = false;
                    runQueuedBack();
                }).start();
        previous.animate().translationX(-slide() * width * 0.3f).alpha(0.6f).setDuration(PUSH_MS).setInterpolator(ease())
                .withEndAction(() -> previous.setVisibility(View.INVISIBLE)).start();
    }

    /** Something to do with the page under once the page on top has slid away. */
    interface AfterPop {
        void run(View page);
    }

    /** Slides the page on top away; @return false if already on the first page. */
    boolean pop() {
        return pop(null);
    }

    /** Slides the page on top away, then runs {@code then} with the page now on top. */
    boolean pop(AfterPop then) {
        if (animating) {
            // Not lost: it goes back once the page sliding now is in place, if there's a page to go back to.
            if (stack.size() > 1 && !closing) backQueued = true;
            return true;
        }
        if (stack.size() <= 1 || pages.getChildCount() < 2) return false;
        // An icon still flying into the page that now leaves lands at once, so the one flying
        // back starts from where the icon really is.
        endFlight();
        stack.pop();
        animating = true;
        View top = pages.getChildAt(pages.getChildCount() - 1);
        View below = pages.getChildAt(pages.getChildCount() - 2);
        leaving = top;
        // Kept as a picture while it slides.
        top.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        search.hideKeyboard(top);

        // Built again, so it shows what changed (e.g. a patch's "2 on").
        Page under = stack.peek();
        int index = pages.indexOfChild(below);
        View fresh = under.build();
        fresh.setTranslationX(below.getTranslationX());
        fresh.setAlpha(below.getAlpha());
        fresh.setVisibility(View.VISIBLE);
        pages.removeView(below);
        pages.addView(fresh, index);
        restoreScroll(below, fresh);
        updateBackCallback();

        // The header icon flies back into its row, when the row is on screen.
        Object key = top.getTag();
        View header = top.findViewWithTag("shared_icon");
        if (key instanceof String && ((String) key).startsWith("page:") && header != null) {
            String rowTag = "row_icon:" + ((String) key).substring(5);
            fresh.getViewTreeObserver().addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
                @Override
                public boolean onPreDraw() {
                    fresh.getViewTreeObserver().removeOnPreDrawListener(this);
                    View row = fresh.findViewWithTag(rowTag);
                    if (row != null) flyIcon(header, row, fresh);
                    return true;
                }
            });
        }

        float width = pages.getWidth();
        fresh.animate().translationX(0f).alpha(1f).setDuration(PUSH_MS).setInterpolator(ease()).start();
        top.animate().translationX(slide() * width).scaleX(Math.min(1f, top.getScaleX())).setDuration(PUSH_MS).setInterpolator(ease())
                .withEndAction(() -> {
                    pages.removeView(top);
                    leaving = null;
                    animating = false;
                    if (then != null) then.run(fresh);
                    runQueuedBack();
                }).start();
        return true;
    }

    /** Goes back for a back press that came while a page slid. */
    private void runQueuedBack() {
        if (!backQueued) return;
        backQueued = false;
        if (!closing) pop();
    }

    /** Another language picked: the page on top is built again in it, and the window turns to its direction. */
    void languageChanged() {
        Dims.turnToMenuDirection(root);
        replaceTop();
    }

    /** Builds the page on top again in place, scrolled where it was, e.g. after a reset. */
    void replaceTop() {
        Page page = stack.peek();
        if (page == null || pages.getChildCount() == 0) return;
        endFlight();
        View old = pages.getChildAt(pages.getChildCount() - 1);
        // Going back (Undo tapped as a page slides away): the page on top is the one under it.
        if (old == leaving && pages.getChildCount() >= 2) old = pages.getChildAt(pages.getChildCount() - 2);
        View fresh = page.build();
        int index = pages.indexOfChild(old);
        pages.removeView(old);
        pages.addView(fresh, index);
        restoreScroll(old, fresh);
    }

    private static void restoreScroll(View from, View to) {
        if (from instanceof ViewGroup && to instanceof ViewGroup) {
            ScrollView a = findScroll((ViewGroup) from), b = findScroll((ViewGroup) to);
            if (a != null && b != null) {
                // Scrolled before the first frame, not after it: no flash of the top of the page,
                // and the row an icon flies back into is already where it will stay.
                int y = a.getScrollY();
                b.getViewTreeObserver().addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
                    @Override
                    public boolean onPreDraw() {
                        b.getViewTreeObserver().removeOnPreDrawListener(this);
                        b.scrollTo(0, y);
                        return true;
                    }
                });
            }
        }
    }

    static ScrollView findScroll(ViewGroup group) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof ScrollView) return (ScrollView) child;
        }
        return null;
    }

    private static TimeInterpolator ease() {
        return Motion.EASE;
    }

    /** Flies {@code from} into {@code to} once {@code page} is laid out, which happens on its first frame. */
    private void flyIconAfterLayout(View page, View from, View to) {
        if (to == null) return;
        page.getViewTreeObserver().addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                page.getViewTreeObserver().removeOnPreDrawListener(this);
                flyIcon(from, to, page);
                return true;
            }
        });
    }

    /** The icon flight running now, if any: there is never more than one. */
    private android.animation.ValueAnimator flight;
    private ImageView flightCopy;
    private View flightFrom, flightTo;

    /** Ends the icon flight running now at once: the copy goes and both real icons show again. */
    private void endFlight() {
        android.animation.ValueAnimator running = flight;
        View copy = flightCopy, from = flightFrom, to = flightTo;
        flight = null;
        flightCopy = null;
        flightFrom = flightTo = null;
        if (running != null) {
            running.removeAllListeners();
            running.removeAllUpdateListeners();
            running.cancel();
        }
        if (copy != null && root != null) root.removeView(copy);
        if (from != null) from.setAlpha(1f);
        if (to != null) to.setAlpha(1f);
    }

    /** How much {@code view} is scaled on screen, its own scale times that of every parent up to the root. */
    private float shownScale(View view) {
        float scale = 1f;
        View v = view;
        while (v != null && v != root) {
            scale *= v.getScaleX();
            android.view.ViewParent parent = v.getParent();
            v = parent instanceof View ? (View) parent : null;
        }
        return scale;
    }

    /**
     * Flies a copy of the icon {@code from} to where {@code to} will be once {@code toPage} has
     * slid into place, hiding both meanwhile so only the copy moves. The target is looked up on
     * every frame, so a page scrolled during the flight still gets the icon landing on its row.
     * The copy starts at the size the icon shows at (a pressed row's icon is dipped, a page
     * dragged by the back gesture is shrunk), so it doesn't jump on its first frame.
     */
    private void flyIcon(View from, View to, View toPage) {
        endFlight();
        if (closing || !(from instanceof ImageView) || root == null || from.getWidth() == 0 || to.getWidth() == 0
                || !from.isAttachedToWindow() || !to.isAttachedToWindow()) return;
        android.graphics.drawable.Drawable d = ((ImageView) from).getDrawable();
        if (d == null) return;
        int[] rootAt = new int[2], fromAt = new int[2], toAt = new int[2];
        root.getLocationInWindow(rootAt);
        from.getLocationInWindow(fromAt);
        to.getLocationInWindow(toAt);
        float fx = fromAt[0] - rootAt[0], fy = fromAt[1] - rootAt[1];
        float tx = toAt[0] - rootAt[0] - toPage.getTranslationX(), ty = toAt[1] - rootAt[1];
        if (ty < -to.getHeight() || ty > root.getHeight()) return;
        // Only an icon you can see flies: one scrolled up under the top bar, or off the screen,
        // would come down from nowhere. Its row's icon then simply stays where it is.
        float shownTop = topInset() + dp(BAR_DP);
        float fromMid = fy + from.getHeight() * shownScale(from) / 2f;
        if (fromMid < shownTop || fromMid > root.getHeight()) return;

        // The dip of a pressed row would otherwise come back on the real icon after landing.
        from.animate().cancel();
        float fromScale = shownScale(from);
        from.setScaleX(1f);
        from.setScaleY(1f);

        ImageView copy = new ImageView(activity);
        copy.setImageDrawable(d.getConstantState() != null ? d.getConstantState().newDrawable() : d);
        root.addView(copy, new FrameLayout.LayoutParams(from.getWidth(), from.getHeight()));
        copy.setPivotX(0f);
        copy.setPivotY(0f);
        copy.setX(fx);
        copy.setY(fy);
        copy.setScaleX(fromScale);
        copy.setScaleY(fromScale);
        copy.setElevation(dp(8));
        from.setAlpha(0f);
        to.setAlpha(0f);
        float[] target = {tx, ty, to.getWidth() / (float) from.getWidth()};
        android.animation.ValueAnimator animator = android.animation.ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(440);
        animator.setInterpolator(Motion.SPRING);
        animator.addUpdateListener(a -> {
            // Where the row is now: it moves if its page is scrolled mid-flight.
            if (to.isAttachedToWindow()) {
                root.getLocationInWindow(rootAt);
                to.getLocationInWindow(toAt);
                target[0] = toAt[0] - rootAt[0] - toPage.getTranslationX();
                target[1] = toAt[1] - rootAt[1];
            }
            float f = (float) a.getAnimatedValue();
            float scale = fromScale + (target[2] - fromScale) * f;
            copy.setX(fx + (target[0] - fx) * f);
            copy.setY(fy + (target[1] - fy) * f);
            copy.setScaleX(scale);
            copy.setScaleY(scale);
        });
        animator.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                if (flight == animator) endFlight();
            }
        });
        flight = animator;
        flightCopy = copy;
        flightFrom = from;
        flightTo = to;
        animator.start();
    }

    /**
     * Lets the system's predictive back gesture drag the top page (Android 14+): it shrinks into a
     * card that follows the finger, with the page underneath sliding in behind it. On the first
     * page the gesture shrinks the whole menu back toward its button.
     */
    private void updateBackCallback() {
        if (android.os.Build.VERSION.SDK_INT < 34 || dialog == null) return;
        boolean want = !closing;
        if (want == backRegistered) return;
        android.window.OnBackInvokedDispatcher dispatcher = dialog.getOnBackInvokedDispatcher();
        if (backCallback == null) backCallback = new android.window.OnBackAnimationCallback() {
            boolean closeDrag;

            @Override
            public void onBackStarted(android.window.BackEvent event) {
                closeDrag = stack.size() <= 1 && !animating;
                if (closeDrag) {
                    refreshBackdrop(null);
                    if (openAnimator != null) openAnimator.cancel();
                } else {
                    startBackDrag();
                }
            }

            @Override
            public void onBackProgressed(android.window.BackEvent event) {
                if (closeDrag) setOpenProgress(1f - 0.55f * event.getProgress());
                else dragBack(event.getProgress(), event.getSwipeEdge() == android.window.BackEvent.EDGE_RIGHT);
            }

            @Override
            public void onBackInvoked() {
                if (closeDrag) {
                    closeDrag = false;
                    close();
                    return;
                }
                backTop = backBelow = null;
                if (!pop()) close();
            }

            @Override
            public void onBackCancelled() {
                if (closeDrag) {
                    closeDrag = false;
                    animateOpen(1f, 300, Motion.SPRING, null);
                } else {
                    cancelBackDrag();
                }
            }
        };
        android.window.OnBackInvokedCallback callback = (android.window.OnBackInvokedCallback) backCallback;
        if (want) dispatcher.registerOnBackInvokedCallback(android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, callback);
        else dispatcher.unregisterOnBackInvokedCallback(callback);
        backRegistered = want;
    }

    private void startBackDrag() {
        if (animating || pages.getChildCount() < 2) return;
        endFlight();
        backTop = pages.getChildAt(pages.getChildCount() - 1);
        backBelow = pages.getChildAt(pages.getChildCount() - 2);
        backBelow.setVisibility(View.VISIBLE);
        backTop.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        backTop.setClipToOutline(true);
    }

    /** The page shrinks a little (never grows) and moves with the finger, rounding its corners. */
    private void dragBack(float progress, boolean fromRight) {
        if (backTop == null) return;
        float width = pages.getWidth();
        float eased = 1f - (1f - progress) * (1f - progress);
        float scale = 1f - 0.1f * eased;
        backTop.setScaleX(scale);
        backTop.setScaleY(scale);
        backTop.setTranslationX((fromRight ? -1 : 1) * dp(40) * eased);
        float radius = dp(28) * eased;
        backTop.setOutlineProvider(new android.view.ViewOutlineProvider() {
            @Override
            public void getOutline(View view, android.graphics.Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
            }
        });
        backBelow.setTranslationX(-slide() * width * 0.3f * (1f - eased * 0.6f));
        backBelow.setAlpha(0.6f + 0.25f * eased);
    }

    private void cancelBackDrag() {
        View top = backTop, below = backBelow;
        backTop = backBelow = null;
        if (top == null) return;
        top.setLayerType(View.LAYER_TYPE_NONE, null);
        float width = pages.getWidth();
        top.animate().scaleX(1f).scaleY(1f).translationX(0f).setDuration(Motion.BASE).setInterpolator(ease())
                .withEndAction(() -> {
                    top.setClipToOutline(false);
                    top.setOutlineProvider(android.view.ViewOutlineProvider.BACKGROUND);
                }).start();
        below.animate().translationX(-slide() * width * 0.3f).alpha(0.6f).setDuration(Motion.BASE).setInterpolator(ease())
                .withEndAction(() -> below.setVisibility(View.INVISIBLE)).start();
    }

    // endregion

    // region Frame

    /** The kit's colors, made once. */
    private Fluid.Palette palette;

    Fluid.Palette pal() {
        if (palette == null) palette = new Fluid.Palette(dark);
        return palette;
    }

    Activity activity() {
        return activity;
    }

    /** The status bar's height: pages run on under it, behind their glass band. -1 until known. */
    private int topInset = -1;

    private int topInset() {
        if (topInset >= 0) return topInset;
        Window w = activity.getWindow();
        android.view.WindowInsets in = w != null ? w.getDecorView().getRootWindowInsets() : null;
        return in != null ? in.getSystemWindowInsetTop() : dp(24);
    }

    /** Sets the status bar's height on every page, as the window reports it. */
    private void applyTopInset(int top) {
        topInset = top;
        if (pages == null) return;
        for (int i = 0; i < pages.getChildCount(); i++) {
            View child = pages.getChildAt(i);
            if (child instanceof Shell) ((Shell) child).setTopInset(top);
        }
    }

    /** How tall the row of round buttons at the top of a page is, under the status bar. */
    private static final int BAR_DP = 52;

    /**
     * A page's frame: the content scrolls on under a band of glass along the top, which holds the
     * round buttons (back, or close on the first page, and any actions) and the page's small title.
     */
    private final class Shell extends FrameLayout {
        final ScrollView scroll;
        final Fluid.Glass band;
        final FrameLayout bar;
        final int extraDp;

        Shell(ScrollView scroll, Fluid.Glass band, FrameLayout bar, int extraDp) {
            super(activity);
            this.scroll = scroll;
            this.band = band;
            this.bar = bar;
            this.extraDp = extraDp;
        }

        void setTopInset(int t) {
            ((FrameLayout.LayoutParams) bar.getLayoutParams()).topMargin = t + dp(4);
            band.getLayoutParams().height = t + dp(BAR_DP + 28 + extraDp);
            scroll.setPadding(0, t + dp(BAR_DP + extraDp), 0, 0);
            requestLayout();
        }
    }

    /**
     * A button for the top of a page, with a thin line icon ({@link PatchIcons#line}) such as
     * "back", "close", "help" or "search". Back and close are round pieces of glass on the page's
     * glass band; the page's other actions are their plain icon.
     */
    View topButton(String kind, String description, Runnable action) {
        Fluid.Palette p = pal();
        FrameLayout b = new FrameLayout(activity);
        // Every round button at the top is the same piece of glass as Back and Close.
        Fluid.floatingDisc(activity, p, b);
        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(PatchIcons.line(kind, p.icon, density, 22, 2.1f));
        b.addView(icon, new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
        b.setContentDescription(Tr.t(description));
        b.setClickable(true);
        b.setFocusable(true);
        b.setOnClickListener(v -> {
            v.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK);
            action.run();
        });
        dipOnPress(b, b, PRESS_ICON);
        return b;
    }

    /** {@code target} dips to {@code scale} while {@code touched} is held and eases back to its size. */
    @android.annotation.SuppressLint("ClickableViewAccessibility")
    static void dipOnPress(View touched, View target, float scale) {
        touched.setOnTouchListener((v, e) -> {
            int action = e.getActionMasked();
            if (action == android.view.MotionEvent.ACTION_DOWN) {
                // A greyed out row doesn't answer a touch at all.
                if (!v.isEnabled()) return false;
                target.animate().scaleX(scale).scaleY(scale).setDuration(Motion.FAST).setInterpolator(Motion.SPRING).start();
            } else if (action == android.view.MotionEvent.ACTION_UP || action == android.view.MotionEvent.ACTION_CANCEL) {
                target.animate().scaleX(1f).scaleY(1f).setDuration(280).setInterpolator(Motion.SPRING).start();
            }
            return false;
        });
    }

    /**
     * Builds a page in its {@link Shell}.
     *
     * @param close    a close button (the first page) rather than back
     * @param barTitle shown small in the band once the page's own title (tagged "bar_anchor") has
     *                 scrolled under it; null for none
     * @param barField a view in the band next to the back button in place of a title (search's
     *                 field), or null
     * @param actions  round buttons at the band's right end, from {@link #topButton}
     */
    View shell(String backLabel, boolean close, String barTitle, LinearLayout content, View barField,
               View... actions) {
        Fluid.Palette p = pal();
        int extra = barField != null ? 12 : 0;

        ScrollView scroll = new ScrollView(activity);
        scroll.setClipToPadding(false);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        scroll.addView(content);

        FrameLayout bar = new FrameLayout(activity);
        bar.setPadding(dp(14), 0, dp(14), 0);
        Fluid.Glass band = new Fluid.Glass(activity, p, Fluid.Glass.BAND);
        band.setSource(scroll);
        Shell page = new Shell(scroll, band, bar, extra);
        page.addView(scroll, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        page.addView(band, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(BAR_DP + 28),
                Gravity.TOP));
        page.setBackgroundColor(p.bg);
        page.setClickable(true); // Don't let touches fall through to the page underneath.

        View back = close
                ? topButton("close", "Close", this::close)
                : topButton("back", backLabel != null ? Tr.f("Back to %s", Tr.t(backLabel)) : "Back", () -> {
                    if (!pop()) close();
                });
        bar.addView(back, new FrameLayout.LayoutParams(dp(48), dp(48), Gravity.START | Gravity.CENTER_VERTICAL));

        int right = 0;
        if (actions.length > 0) {
            LinearLayout row = new LinearLayout(activity);
            row.setGravity(Gravity.CENTER_VERTICAL);
            for (int i = 0; i < actions.length; i++) {
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(48), dp(48));
                if (i > 0) lp.setMarginStart(dp(8));
                row.addView(actions[i], lp);
            }
            right = actions.length * 48 + (actions.length - 1) * 8;
            bar.addView(row, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(48),
                    Gravity.END | Gravity.CENTER_VERTICAL));
        }

        TextView barTitleView = null;
        if (barField != null) {
            FrameLayout.LayoutParams fieldLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48),
                    Gravity.CENTER_VERTICAL);
            fieldLp.setMarginStart(dp(44 + 8));
            fieldLp.setMarginEnd(right > 0 ? dp(right + 8) : 0);
            bar.addView(barField, fieldLp);
        } else if (barTitle != null) {
            // Small, at the start right after the back button.
            barTitleView = Fluid.text(activity, barTitle, 20, p.text, Fluid.SEMIBOLD);
            barTitleView.setSingleLine(true);
            barTitleView.setEllipsize(TextUtils.TruncateAt.END);
            barTitleView.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            barTitleView.setAlpha(0f);
            FrameLayout.LayoutParams titleLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.START | Gravity.CENTER_VERTICAL);
            titleLp.setMarginStart(dp(48 + 12));
            titleLp.setMarginEnd(dp(right + 12));
            bar.addView(barTitleView, titleLp);
        }
        page.addView(bar, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48), Gravity.TOP));
        page.setTopInset(topInset());

        // The small title fades in as the page's own title scrolls under the band.
        TextView titleView = barTitleView;
        View anchor = content.findViewWithTag("bar_anchor");
        if (titleView != null && anchor == null) titleView.setAlpha(1f);
        if (titleView != null && anchor != null) {
            scroll.setOnScrollChangeListener((v, x, y, oldX, oldY) -> {
                int bottom = anchor.getBottom();
                for (View q = (View) anchor.getParent(); q != null && q != content; q = (View) q.getParent()) {
                    bottom += q.getTop();
                }
                float f = Math.max(0f, Math.min(1f, (y - bottom + dp(6)) / (float) dp(22)));
                titleView.setAlpha(f);
                titleView.setTranslationY((1f - f) * dp(6));
            });
        }
        return page;
    }

    /**
     * A page: its round back button, a small title that fades in once the page's own big title
     * (see {@link #bigTitle}) has scrolled under the glass band, and round buttons at the right.
     */
    View page(String backLabel, String barTitle, LinearLayout content, View... actions) {
        return shell(backLabel, false, barTitle, content, null, actions);
    }

    /** A page's column, inset from the sides, with room at the bottom for the floating bars. */
    LinearLayout pageList() {
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(16), 0, dp(16), dp(104));
        return list;
    }

    // endregion

    /** The restart splash in this app: always dark, like YouTube Music. */
    public static final RestartSplash.Host SPLASH = new RestartSplash.Host() {
        @Override
        public boolean dark(Activity activity) {
            return true;
        }

        @Override
        public android.graphics.drawable.Drawable logo(boolean dark) {
            return new GlassLogo(dark);
        }

        @Override
        public void restartApp(Activity activity) {
            SettingsMenu.restartApp(activity);
        }
    };

    /**
     * Relaunches YouTube Music: starts its launcher activity in a new task while it's still in the
     * foreground, then ends the process, so the new task starts in a fresh one.
     */
    static void restartApp(Context context) {
        Intent launch = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (launch == null) return;
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(launch);
        Runtime.getRuntime().exit(0);
    }

    // region Building blocks

    /** A solid card with big round corners, for a group of rows. */
    LinearLayout cardView() {
        // Its room above the first row and below the last goes inside them: a pressed row lights
        // up right to the card's edges.
        LinearLayout cardView = new Fluid.RowCard(activity, dp(4), dp(4));
        cardView.setBackground(Fluid.card(activity, pal(), Fluid.CARD_RADIUS));
        return cardView;
    }

    /** A small grey heading over a card; a gap when there's no title. */
    View sectionHeader(String title) {
        if (TextUtils.isEmpty(title)) {
            View space = new View(activity);
            space.setLayoutParams(new LinearLayout.LayoutParams(1, dp(UNTITLED_GAP_DP)));
            return space;
        }
        TextView header = Fluid.text(activity, title, 14, pal().sub, Fluid.SEMIBOLD);
        header.setPadding(dp(14), dp(24), dp(14), dp(8));
        return header;
    }

    /** Small print under a card. */
    TextView footnote(String value) {
        TextView footer = Fluid.text(activity, value, 13, pal().sub, Typeface.DEFAULT);
        footer.setLineSpacing(0, FOOTNOTE_SPACING);
        footer.setPadding(dp(14), dp(10), dp(14), 0);
        return footer;
    }

    /** The page's large title on the left, with room above it and a line under it. */
    View bigTitle(String title, String sub) {
        Fluid.Palette p = pal();
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(12), dp(Fluid.TITLE_ROOM), dp(12), dp(10));
        TextView name = Fluid.title(activity, title, p);
        name.setTag("bar_anchor");
        box.addView(name);
        if (!TextUtils.isEmpty(sub)) {
            TextView line = Fluid.text(activity, sub, 15, p.sub, Typeface.DEFAULT);
            line.setLineSpacing(0, 1.2f);
            line.setPadding(0, dp(10), 0, 0);
            box.addView(line);
        }
        return box;
    }

    /**
     * A setting's row: a patch's tile when it has one (rows inside a page have no icon), then
     * whatever's added after it: the words and a control at the end.
     */
    LinearLayout settingRow(View lead, int leadDp, int indent) {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(62));
        row.setPaddingRelative(dp((leadDp > 22 ? 16 : 18) + indent), dp(10), dp(20), dp(10));
        if (lead != null) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(leadDp), dp(leadDp));
            lp.setMarginEnd(dp(16));
            row.addView(lead, lp);
        }
        row.setBackground(ripple());
        return row;
    }

    /** A thin line icon in the text color with no backing, for tiles and lists that size it themselves. */
    ImageView plainLineIcon(String kind) {
        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(LineIcons.drawable(activity, kind, pal().icon, 22));
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return icon;
    }

    /**
     * What used to be a row's chevron. Rows that open a page show no arrow now, as in the system's own
     * settings: the whole row is the button. Kept as an empty view so rows lay out as before.
     */
    View chevron() {
        View none = new View(activity);
        none.setVisibility(View.GONE);
        return none;
    }

    static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    LinearLayout labels(String title, String summary, boolean singleLineSummary) {
        return labels(title, summary, singleLineSummary, null);
    }

    /**
     * A row's name and the line under it (tagged "row_sub"). With a {@code setting}: a dot after
     * the name while it's changed, and a "?" when it has help.
     */
    LinearLayout labels(String title, String summary, boolean singleLineSummary, Setting setting) {
        return labels(title, summary, singleLineSummary, setting, true);
    }

    /** @param dot whether the name gets the "changed" dot; its "?" shows either way */
    LinearLayout labels(String title, String summary, boolean singleLineSummary, Setting setting, boolean dot) {
        Fluid.Palette p = pal();
        LinearLayout labels = new LinearLayout(activity);
        labels.setOrientation(LinearLayout.VERTICAL);
        TextView name = setting != null ? new Hug(activity) : new TextView(activity);
        name.setText(Tr.t(title));
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        name.setTextColor(p.text);
        name.setTypeface(Fluid.REGULAR);
        name.setLineSpacing(0, 1.1f);
        name.setIncludeFontPadding(false);
        if (setting != null) {
            LinearLayout titleRow = new LinearLayout(activity);
            titleRow.setGravity(Gravity.CENTER_VERTICAL);
            // A long name wraps rather than squeezing the dot and the "?" after it: the row is as
            // wide as its content, and only the name gives way when that's too wide.
            titleRow.addView(name, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            if (setting.badge != null) {
                LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                badgeLp.setMarginStart(dp(8));
                titleRow.addView(Fluid.badge(activity, p, setting.badge), badgeLp);
            }
            if (!TextUtils.isEmpty(setting.help) && !(setting instanceof IntSetting)) {
                titleRow.addView(helpButton(title, setting));
            }
            // Last, so the "?" sits right by the name; the dot keeps its room even while hidden.
            if (dot) titleRow.addView(changedDot(setting));
            labels.addView(titleRow, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        } else {
            labels.addView(name);
        }
        if (!TextUtils.isEmpty(summary)) {
            TextView s = Fluid.text(activity, summary, 14, p.sub, Typeface.DEFAULT);
            s.setTag("row_sub");
            s.setLineSpacing(0, 1.15f);
            s.setPaddingRelative(0, dp(3), dp(4), 0);
            if (singleLineSummary) {
                s.setSingleLine(true);
                s.setEllipsize(TextUtils.TruncateAt.END);
            }
            labels.addView(s);
        }
        return labels;
    }

    /**
     * A name that wraps only as wide as its longest line, so what follows it (the dot and the
     * "?") sits right after its words rather than at the far end of the row.
     */
    private static final class Hug extends TextView {
        Hug(Context context) {
            super(context);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
            android.text.Layout layout = getLayout();
            if (layout == null || layout.getLineCount() < 2) return;
            float widest = 0f;
            for (int i = 0; i < layout.getLineCount(); i++) widest = Math.max(widest, layout.getLineWidth(i));
            int width = (int) Math.ceil(widest) + getCompoundPaddingLeft() + getCompoundPaddingRight();
            if (width < getMeasuredWidth()) setMeasuredDimension(width, getMeasuredHeight());
        }

        /**
         * Wrapped, what follows the name (the dot and the "?") moves to the end of its last line,
         * rather than beside the middle of the whole block.
         */
        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            super.onLayout(changed, left, top, right, bottom);
            if (!(getParent() instanceof ViewGroup)) return;
            ViewGroup row = (ViewGroup) getParent();
            android.text.Layout layout = getLayout();
            float dx = 0f, dy = 0f;
            if (layout != null && layout.getLineCount() >= 2) {
                int last = layout.getLineCount() - 1;
                // The row centers what follows the name on its own height.
                dy = top + getTotalPaddingTop() + (layout.getLineTop(last) + layout.getLineBottom(last)) / 2f
                        - row.getHeight() / 2f;
                // Right to left the neighbors stay where the row put them.
                if (!Dims.isRtl(this)) {
                    dx = Math.min(0f, getTotalPaddingLeft() + layout.getLineRight(last)
                            - (right - left - getTotalPaddingRight()));
                }
            }
            for (int i = 0; i < row.getChildCount(); i++) {
                View child = row.getChildAt(i);
                if (child == this) continue;
                child.setTranslationX(dx);
                child.setTranslationY(dy);
            }
        }
    }

    /** A small accent dot after a setting's name while it differs from its default. */
    private View changedDot(Setting setting) {
        View dot = Fluid.changedDot(activity, pal().accent, density, setting.isChanged());
        List<View> list = dots.get(setting.key);
        if (list == null) dots.put(setting.key, list = new ArrayList<>());
        list.add(dot);
        return dot;
    }

    /** The pages' pictures, told about each change so they can play it. */
    private final List<java.lang.ref.WeakReference<View>> watching = new ArrayList<>();

    void watch(View art) {
        watching.add(new java.lang.ref.WeakReference<>(art));
    }

    /** Fades the setting's dots in or out as it moves off or back onto its default. */
    void refreshDots(Setting setting) {
        // Lighter settings menu: every picture draws again, still or moving as it now says.
        if (setting == Performance.LIGHTER_MENU) Art.refreshAll();
        for (java.lang.ref.WeakReference<View> ref : new ArrayList<>(watching)) {
            View v = ref.get();
            if (v == null || !v.isAttachedToWindow()) {
                watching.remove(ref);
                continue;
            }
            if (v instanceof Changes) ((Changes) v).changed(setting);
        }
        List<View> list = dots.get(setting.key);
        if (list == null) return;
        boolean changed = setting.isChanged();
        // Dots of rows from pages that were rebuilt are off screen for good: forget them.
        list.removeIf(dot -> !dot.isAttachedToWindow());
        for (View dot : list) Fluid.showDot(dot, changed);
    }

    /** A thin "?" after a setting's name that opens what it does. */
    View helpButton(String title, Setting setting) {
        ImageView help = new ImageView(activity);
        help.setImageDrawable(LineIcons.drawable(activity, "help", pal().sub, 18));
        help.setScaleType(ImageView.ScaleType.CENTER);
        help.setContentDescription(Tr.f("What %s does", Tr.t(title)));
        help.setOnClickListener(v -> sheets.showHelp(setting));
        help.setBackground(ripple());
        LinearLayout.LayoutParams helpLp = new LinearLayout.LayoutParams(dp(30), dp(30));
        helpLp.setMarginStart(dp(2));
        help.setLayoutParams(helpLp);
        extendHitArea(help, 48);
        return help;
    }

    /**
     * Makes {@code target} answer touches within {@code minDp} of its center, without changing how
     * it looks or the room it takes: the touch area is taken from the nearest parent with room for
     * it, once the layout is known.
     */
    private void extendHitArea(View target, int minDp) {
        target.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            int min = dp(minDp);
            for (android.view.ViewParent up = target.getParent(); up instanceof ViewGroup; up = up.getParent()) {
                ViewGroup parent = (ViewGroup) up;
                android.graphics.Rect area = new android.graphics.Rect();
                target.getDrawingRect(area);
                parent.offsetDescendantRectToMyCoords(target, area);
                int growX = Math.max(0, (min - area.width()) / 2), growY = Math.max(0, (min - area.height()) / 2);
                area.inset(-growX, -growY);
                area.intersect(0, 0, parent.getWidth(), parent.getHeight());
                if (area.height() >= min - dp(2) && area.width() >= min - dp(2)) {
                    parent.setTouchDelegate(new android.view.TouchDelegate(area, target));
                    return;
                }
            }
        });
    }

    /** Long pressing a setting's row opens its menu: put just that setting back, or what it does. */
    void attachLongPress(View row, Setting setting) {
        row.setLongClickable(true);
        row.setOnLongClickListener(v -> {
            v.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
            sheets.showSettingMenu(setting);
            return true;
        });
    }

    /**
     * A line between rows, inset 22 from both sides; past a row's icon ({@code leftDp} of 40 or
     * more) it starts where the row's words start.
     */
    View dividerView(int leftDp) {
        View line = new View(activity);
        line.setBackgroundColor(pal().div);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Dims.hairline(density));
        // Rows inside a page have no icon now, so their words start at 18.
        lp.setMarginStart(dp(leftDp >= 40 ? 18 : 22));
        lp.setMarginEnd(dp(22));
        line.setLayoutParams(lp);
        return line;
    }

    /** A soft highlight while pressed, fading out after. */
    android.graphics.drawable.Drawable ripple() {
        android.graphics.drawable.StateListDrawable highlight = new android.graphics.drawable.StateListDrawable();
        highlight.addState(new int[]{android.R.attr.state_pressed}, new ColorDrawable(0x14FFFFFF));
        highlight.addState(new int[]{}, new ColorDrawable(Color.TRANSPARENT));
        highlight.setExitFadeDuration(200);
        return highlight;
    }

    /** A full width pill button: the accent for the main action, a soft grey for the others. */
    TextView pillButton(String label, boolean primary, Runnable action) {
        TextView b = Fluid.button(activity, pal(), label, primary, action);
        if (!primary) b.setBackground(Fluid.pill(pal().idle));
        return b;
    }

    void setEnabled(List<View> views, boolean enabled) {
        for (View view : views) {
            view.animate().alpha(enabled ? 1f : 0.4f).setDuration(Motion.SHORT).setInterpolator(Motion.SPRING).start();
            setEnabledRecursive(view, enabled);
        }
    }

    static void setEnabledRecursive(View view, boolean enabled) {
        view.setEnabled(enabled);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) setEnabledRecursive(group.getChildAt(i), enabled);
        }
    }

    /** The first sentence of a description, for the list: of its translation, which is of all of it. */
    static String shortDescription(String d) {
        if (d == null || d.isEmpty()) return null;
        for (int i = 1; i < d.length() - 1; i++) {
            if (d.charAt(i + 1) == ' ' && endsSentence(d.charAt(i), d.charAt(i - 1))) return d.substring(0, i + 1);
        }
        return d;
    }

    /** A full stop, or Hindi's or Armenian's, which is often typed as a colon. */
    private static boolean endsSentence(char c, char before) {
        return c == '.' || c == '\u0964' || c == '\u0589' || c == ':' && before >= '\u0531' && before <= '\u0587';
    }

    int dp(float value) {
        return Dims.dp(density, value);
    }

    // endregion
}
