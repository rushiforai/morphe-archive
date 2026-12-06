package app.southstar21.extension.youtubemusic.settings;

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
import android.view.animation.PathInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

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
 * {@link PatchSettings} groups by {@link #buildPatchPage}. The pieces here that pages are made of (frame, cards, rows, sheets)
 * are package-private for them.
 */
@SuppressWarnings("deprecation")
public final class SettingsMenu {
    private static final long PUSH_MS = 320;

    private final Activity activity;
    private final float density;
    /** YouTube Music is always dark. */
    private final boolean dark = true;

    private Dialog dialog;
    private FrameLayout root;
    private FrameLayout pages;
    private View restartBanner;
    private TextView restartTitle, restartSummary;
    /**
     * Each restart setting's value when it was first changed since YouTube Music started, by key.
     * Kept while the app runs, not just while the menu is open: a change made before the menu was
     * closed still waits for the restart when it opens again. A restart starts them afresh.
     */
    private static final Map<String, Object> restartOriginal = new HashMap<>();
    /** Restart settings now different from that value: key to the name shown in the banner. */
    private static final Map<String, String> restartChanged = new LinkedHashMap<>();
    /** The "changed" dots on screen, by setting key. */
    private final Map<String, List<View>> dots = new HashMap<>();
    private View undoBar;
    private TextView undoText;
    private Runnable undoAction;
    private final Runnable hideUndoLater = this::hideUndo;
    /** What's typed in search, kept so the page comes back with it after opening a result. */
    private String searchQuery = "";
    /** The key of a row to scroll to and make glow on the next page pushed, after picking it in search. */
    private String pendingReveal;
    /** The icon of the row just tapped, flown into the next page's header. */
    private View sharedIcon;
    /** The system's predictive back callback (API 34+). */
    private Object backCallback;
    private boolean backRegistered;
    /** The views of the page being dragged back by the predictive back gesture. */
    private View backTop, backBelow;
    /** Open pages, the list at the bottom. */
    private final ArrayDeque<Page> stack = new ArrayDeque<>();
    /** Set while a page slides, so a quick second tap or back press can't mix up the pages. */
    private boolean animating;
    /** A back press that came while a page slid: it goes back once the page is in place. */
    private boolean backQueued;
    /** The page sliding away while going back; the page under it is already the one on top. */
    private View leaving;
    /** YouTube Music's own views, zoomed a little behind the menu as it opens. */
    private final List<View> behind = new ArrayList<>();
    /** Shades YouTube Music while the menu covers it. */
    private View scrim;
    private boolean closing;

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

    /** The menu last opened, while it's on its way or open; weak, so it never keeps an Activity. */
    private static java.lang.ref.WeakReference<SettingsMenu> current;
    /** Closed, or never shown: a tap on the button may open a new menu. */
    private boolean gone;

    private SettingsMenu(Activity activity) {
        this.activity = activity;
        this.density = activity.getResources().getDisplayMetrics().density;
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
                        result -> open(result == android.view.PixelCopy.SUCCESS ? shot : null),
                        new android.os.Handler(android.os.Looper.getMainLooper()));
                return;
            } catch (Throwable ignored) {
                // Without the picture.
            }
        }
        open(null);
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
        if (!restartChanged.isEmpty()) updateRestartBanner();
        dialog.setContentView(shell);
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
        push(this::buildPatchList, false);
        root.setAlpha(0f);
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
                    if (!closing) animateOpen(1f, OPEN_MS, OPEN_CURVE, null);
                }));
                return true;
            }
        });
    }

    private static final long OPEN_MS = 520;
    /** Quick out of the icon, then settles, never growing past the screen. */
    private static final PathInterpolator OPEN_CURVE = new PathInterpolator(0.25f, 1f, 0.35f, 1f);
    private static final PathInterpolator CLOSE_CURVE = new PathInterpolator(0.3f, 0.8f, 0.3f, 1f);

    /** Where the menu grows from and shrinks back into, on screen; null for the middle of the screen. */
    private android.graphics.RectF origin;
    private final android.graphics.RectF frame = new android.graphics.RectF();
    private final android.graphics.RectF from = new android.graphics.RectF();
    private float frameRadius;

    /** How far the menu has grown: 0 the icon, 1 covering YouTube Music. */
    private float openProgress;
    private android.animation.ValueAnimator openAnimator;

    private static float lerp(float a, float b, float f) {
        return a + (b - a) * f;
    }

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
        frame.set(lerp(from.left, 0, f), lerp(from.top, 0, f), lerp(from.right, width, f), lerp(from.bottom, height, f));
        float scale = frame.width() / width;
        // Rounded like an icon at first, like the screen's corners on the way, square once it's there.
        float radius = lerp(from.width() * 0.3f, 38 * density, Math.min(1f, f));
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
        animateOpen(target, duration, CLOSE_CURVE, end);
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
        hideKeyboard(root);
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

        restartBanner = buildRestartBanner();
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        lp.setMargins(dp(16), 0, dp(16), dp(12));
        root.addView(restartBanner, lp);
        restartBanner.setVisibility(View.GONE);

        undoBar = buildUndoBar();
        FrameLayout.LayoutParams undoLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        undoLp.setMargins(dp(16), 0, dp(16), dp(12));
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
        if (reveal != null) view.postDelayed(() -> revealRow(view, reveal), animate ? PUSH_MS : 60);
        if (!animate || previous == null) return;
        if (from != null) flyIconAfterLayout(view, from, view.findViewWithTag("shared_icon"));

        float width = pages.getWidth() > 0 ? pages.getWidth() : activity.getResources().getDisplayMetrics().widthPixels;
        view.setTranslationX(width);
        view.setElevation(dp(2));
        animating = true;
        view.animate().translationX(0f).setDuration(PUSH_MS).setInterpolator(ease())
                .withEndAction(() -> {
                    animating = false;
                    runQueuedBack();
                }).start();
        previous.animate().translationX(-width * 0.3f).alpha(0.6f).setDuration(PUSH_MS).setInterpolator(ease())
                .withEndAction(() -> previous.setVisibility(View.INVISIBLE)).start();
    }

    /** Something to do with the page under once the page on top has slid away. */
    private interface AfterPop {
        void run(View page);
    }

    /** Slides the page on top away; @return false if already on the first page. */
    boolean pop() {
        return pop(null);
    }

    /** Slides the page on top away, then runs {@code then} with the page now on top. */
    private boolean pop(AfterPop then) {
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
        hideKeyboard(top);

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
        top.animate().translationX(width).scaleX(Math.min(1f, top.getScaleX())).setDuration(PUSH_MS).setInterpolator(ease())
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

    private static ScrollView findScroll(ViewGroup group) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof ScrollView) return (ScrollView) child;
        }
        return null;
    }

    private static PathInterpolator ease() {
        return new PathInterpolator(0.2f, 0.9f, 0.3f, 1f);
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
        animator.setInterpolator(SETTLE);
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
                    animateOpen(1f, 300, OPEN_CURVE, null);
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
        backBelow.setTranslationX(-width * 0.3f * (1f - eased * 0.6f));
        backBelow.setAlpha(0.6f + 0.25f * eased);
    }

    private void cancelBackDrag() {
        View top = backTop, below = backBelow;
        backTop = backBelow = null;
        if (top == null) return;
        top.setLayerType(View.LAYER_TYPE_NONE, null);
        float width = pages.getWidth();
        top.animate().scaleX(1f).scaleY(1f).translationX(0f).setDuration(220).setInterpolator(ease())
                .withEndAction(() -> {
                    top.setClipToOutline(false);
                    top.setOutlineProvider(android.view.ViewOutlineProvider.BACKGROUND);
                }).start();
        below.animate().translationX(-width * 0.3f).alpha(0.6f).setDuration(220).setInterpolator(ease())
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
    /** Presses dip a little and ease back, never past their size. */
    private static final PathInterpolator SETTLE = new PathInterpolator(0.25f, 1f, 0.35f, 1f);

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
     * A round button for the top of a page, on its glass band: a see-through fill with a bright
     * edge, and a thin line icon ({@link PatchIcons#line}) such as "back", "close", "help" or "search".
     */
    View topButton(String kind, String description, Runnable action) {
        Fluid.Palette p = pal();
        FrameLayout b = new FrameLayout(activity);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(p.glassFill);
        bg.setStroke(Math.max(1, dp(1)), p.glassRim);
        b.setBackground(bg);
        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(PatchIcons.line(kind, p.icon, density, 21, 2.1f));
        b.addView(icon, new FrameLayout.LayoutParams(dp(21), dp(21), Gravity.CENTER));
        b.setContentDescription(description);
        b.setClickable(true);
        b.setFocusable(true);
        b.setOnClickListener(v -> {
            v.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK);
            action.run();
        });
        dipOnPress(b, b, 0.92f);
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
                target.animate().scaleX(scale).scaleY(scale).setDuration(120).setInterpolator(SETTLE).start();
            } else if (action == android.view.MotionEvent.ACTION_UP || action == android.view.MotionEvent.ACTION_CANCEL) {
                target.animate().scaleX(1f).scaleY(1f).setDuration(280).setInterpolator(SETTLE).start();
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
    private View shell(String backLabel, boolean close, String barTitle, LinearLayout content, View barField,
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
                : topButton("back", backLabel != null ? "Back to " + backLabel : "Back", () -> {
                    if (!pop()) close();
                });
        bar.addView(back, new FrameLayout.LayoutParams(dp(44), dp(44), Gravity.START | Gravity.CENTER_VERTICAL));

        int right = 0;
        if (actions.length > 0) {
            LinearLayout row = new LinearLayout(activity);
            row.setGravity(Gravity.CENTER_VERTICAL);
            for (int i = 0; i < actions.length; i++) {
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(44), dp(44));
                if (i > 0) lp.leftMargin = dp(8);
                row.addView(actions[i], lp);
            }
            right = actions.length * 44 + (actions.length - 1) * 8;
            bar.addView(row, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(44),
                    Gravity.END | Gravity.CENTER_VERTICAL));
        }

        TextView barTitleView = null;
        if (barField != null) {
            FrameLayout.LayoutParams fieldLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48),
                    Gravity.CENTER_VERTICAL);
            fieldLp.leftMargin = dp(44 + 8);
            fieldLp.rightMargin = right > 0 ? dp(right + 8) : 0;
            bar.addView(barField, fieldLp);
        } else if (barTitle != null) {
            barTitleView = Fluid.text(activity, barTitle, 17, p.text, Fluid.BOLD);
            barTitleView.setSingleLine(true);
            barTitleView.setEllipsize(TextUtils.TruncateAt.END);
            barTitleView.setGravity(Gravity.CENTER);
            barTitleView.setAlpha(0f);
            FrameLayout.LayoutParams titleLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
            titleLp.leftMargin = titleLp.rightMargin = dp(Math.max(44, right) + 12);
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

    // region Home

    private View buildPatchList() {
        LinearLayout list = pageList();
        Fluid.Palette p = pal();

        // southstar21.dev logo, centered, the glass one from the README. Its view is taller than
        // the 26dp lettering, to leave room for the shadow.
        ImageView logo = new ImageView(activity);
        logo.setImageDrawable(new GlassLogo(dark));
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        logo.setContentDescription("southstar21.dev");
        float logoUnit = dp(26) / GlassLogo.HEIGHT;
        LinearLayout.LayoutParams logoParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Math.round((GlassLogo.HEIGHT + GlassLogo.PAD_TOP + GlassLogo.PAD_BOTTOM) * logoUnit));
        logoParams.setMargins(dp(12), Math.max(0, dp(8) - Math.round(GlassLogo.PAD_TOP * logoUnit)), dp(12), 0);
        list.addView(logo, logoParams);

        TextView subtitle = Fluid.text(activity, "southstar21 Patches for YouTube Music", 14, p.sub, Typeface.DEFAULT);
        subtitle.setTag("bar_anchor");
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(dp(4), Math.max(0, dp(8) - Math.round(GlassLogo.PAD_BOTTOM * logoUnit)), dp(4), 0);
        list.addView(subtitle, matchWrap());
        String version = app.southstar21.extension.youtubemusic.BuildConfig.PATCHES_VERSION;
        TextView versionLine = Fluid.text(activity, version.startsWith("v") ? version : "v" + version, 12, p.sub,
                Typeface.DEFAULT);
        versionLine.setGravity(Gravity.CENTER);
        versionLine.setPadding(dp(4), dp(6), dp(4), dp(2));
        list.addView(versionLine, matchWrap());

        int searchable = settingCount(searchIndex());
        if (searchable > 0) {
            View search = searchPill("Search " + searchable + " settings");
            LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
            searchLp.topMargin = dp(14);
            list.addView(search, searchLp);
        }

        List<PatchSettings> patches = Patches.included();
        if (patches.isEmpty()) {
            list.addView(homeHeading(null));
            LinearLayout empty = homeCard();
            TextView message = Fluid.text(activity, "No patches with settings are included in this build.", 15, p.sub,
                    Typeface.DEFAULT);
            message.setPadding(dp(20), dp(16), dp(20), dp(16));
            empty.addView(message);
            list.addView(empty);
        } else {
            int on = 0;
            for (PatchSettings patch : patches) if (patch.isOn()) on++;
            list.addView(homeHeading("Installed patches"));
            LinearLayout patchCard = homeCard();
            for (int i = 0; i < patches.size(); i++) {
                PatchSettings patch = patches.get(i);
                if (i > 0) patchCard.addView(homeDivider(true));
                patchCard.addView(homeRow(PatchIcons.tile(patch.glyph, patch.color, density, 34), true, patch.title,
                        shortDescription(patch.description), patch.statusText(), p.text, true, () -> openPatch(patch)));
            }
            list.addView(patchCard);
            list.addView(homeFootnote(on + " of " + patches.size() + (patches.size() == 1 ? " patch" : " patches")
                    + " on. Patches not selected in Morphe Manager aren't listed."));
        }

        list.addView(homeHeading("App"));
        LinearLayout app = homeCard();
        View buttonRow = switchRow(Patches.MENU_BUTTON_SETTING);
        buttonRow.setTag("setting:" + Patches.MENU_BUTTON_SETTING.key);
        app.addView(buttonRow);
        app.addView(homeDivider(false));
        View restart = homeRow(PatchIcons.line("restart", p.icon, density, 22), false, RESTART_TITLE, null, null,
                p.text, false, () -> RestartSplash.restart(activity));
        restart.setTag("setting:" + RESTART_KEY);
        app.addView(restart);
        if (!patches.isEmpty()) {
            int red = p.danger;
            app.addView(homeDivider(false));
            View reset = homeRow(PatchIcons.line("reset", red, density, 22), false, RESET_ALL_TITLE, null, null,
                    red, false, () -> confirm("Reset all settings?",
                            "Every patch goes back to its defaults, and the menu's button comes back to the top bar.",
                            "Reset", this::resetAll));
            reset.setTag("setting:" + RESET_ALL_KEY);
            app.addView(reset);
        }
        list.addView(app);

        return shell(null, true, "Patches", list, null);
    }

    /** Every included patch and the menu's own settings back to their defaults. */
    private void resetAll() {
        List<Setting> all = new ArrayList<>();
        for (PatchSettings patch : Patches.included()) all.addAll(patch.settings());
        all.add(Patches.MENU_BUTTON_SETTING);
        Map<Setting, Object> before = restartValues(all);
        for (PatchSettings patch : Patches.included()) patch.reset(activity);
        Patches.MENU_BUTTON_SETTING.reset(activity);
        for (Map.Entry<Setting, Object> e : before.entrySet()) trackChange(e.getKey(), e.getValue(), e.getKey().value());
        replaceTop();
    }

    /** Opens a patch's page, its icon flying from its row into the page. */
    void openPatch(PatchSettings patch) {
        push(() -> buildPatchPage(patch), true);
    }

    /** A solid card for the home's rows. */
    private LinearLayout homeCard() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Fluid.card(activity, pal(), 24));
        card.setClipToOutline(true);
        card.setPadding(0, dp(4), 0, dp(4));
        return card;
    }

    /** A small grey heading over a card; an empty space without a title. */
    private View homeHeading(String title) {
        if (TextUtils.isEmpty(title)) {
            View space = new View(activity);
            space.setLayoutParams(new LinearLayout.LayoutParams(1, dp(20)));
            return space;
        }
        TextView t = Fluid.text(activity, title, 14, pal().sub, Fluid.MEDIUM);
        // The list is inset 16dp already: 32dp from the screen's edge, like the cards' text.
        t.setPadding(dp(16), dp(22), dp(16), dp(10));
        return t;
    }

    private View homeFootnote(String value) {
        TextView t = Fluid.text(activity, value, 13, pal().sub, Typeface.DEFAULT);
        t.setLineSpacing(0f, 1.15f);
        t.setPadding(dp(16), dp(10), dp(16), 0);
        return t;
    }

    /** The line between two rows, from where the words start. */
    private View homeDivider(boolean pastTile) {
        View line = new View(activity);
        line.setBackgroundColor(pal().div);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Math.max(1, Math.round(density * 0.75f)));
        lp.leftMargin = dp(pastTile ? 64 : 56);
        lp.rightMargin = dp(20);
        line.setLayoutParams(lp);
        return line;
    }

    /**
     * A row of the home: a patch's colored tile (or a thin line icon), its name and a line under it,
     * a value and a chevron. Its icon flies into the page it opens.
     */
    private View homeRow(android.graphics.drawable.Drawable iconDrawable, boolean tile, String title, String sub,
                         String value, int titleColor, boolean chevron, Runnable onClick) {
        Fluid.Palette p = pal();
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(chevron || sub != null ? 62 : 56));
        row.setPadding(dp(tile ? 16 : 20), dp(8), dp(18), dp(8));

        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(iconDrawable);
        // Only a patch's tile flies to and from its page's header.
        if (tile) icon.setTag("row_icon:" + title);
        int size = tile ? 34 : 22;
        row.addView(icon, new LinearLayout.LayoutParams(dp(size), dp(size)));

        LinearLayout words = new LinearLayout(activity);
        words.setOrientation(LinearLayout.VERTICAL);
        TextView name = Fluid.text(activity, title, 16, titleColor, Fluid.BOLD);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        words.addView(name);
        if (!TextUtils.isEmpty(sub)) {
            TextView line = Fluid.text(activity, sub, 13, p.sub, Typeface.DEFAULT);
            line.setSingleLine(true);
            line.setEllipsize(TextUtils.TruncateAt.END);
            line.setPadding(0, dp(3), 0, 0);
            words.addView(line);
        }
        LinearLayout.LayoutParams wordsLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        wordsLp.leftMargin = dp(14);
        row.addView(words, wordsLp);

        if (!TextUtils.isEmpty(value)) {
            TextView v = Fluid.text(activity, value, 14, p.sub, Typeface.DEFAULT);
            v.setSingleLine(true);
            LinearLayout.LayoutParams valueLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            valueLp.leftMargin = dp(10);
            row.addView(v, valueLp);
        }
        if (chevron) row.addView(chevron());

        row.setBackground(ripple());
        dipOnPress(row, icon, 0.92f);
        row.setOnClickListener(v -> {
            if (animating) return;
            sharedIcon = tile ? icon : null;
            onClick.run();
            sharedIcon = null;
        });
        return row;
    }

    /** The home's search: a rounded field that opens the search page. */
    private View searchPill(String hint) {
        Fluid.Palette p = pal();
        LinearLayout pill = new LinearLayout(activity);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(p.card);
        shape.setCornerRadius(dp(24));
        shape.setStroke(Math.max(1, dp(1)), p.rim);
        pill.setBackground(shape);
        pill.setPadding(dp(18), 0, dp(18), 0);
        ImageView glass = new ImageView(activity);
        glass.setImageDrawable(PatchIcons.line("search", p.sub, density, 20, 2.2f));
        pill.addView(glass, new LinearLayout.LayoutParams(dp(20), dp(20)));
        TextView words = Fluid.text(activity, hint, 16, p.sub, Typeface.DEFAULT);
        words.setSingleLine(true);
        LinearLayout.LayoutParams wordsLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        wordsLp.leftMargin = dp(10);
        pill.addView(words, wordsLp);
        pill.setContentDescription(hint);
        pill.setClickable(true);
        pill.setOnClickListener(v -> {
            if (!animating) push(this::buildSearchPage, true);
        });
        dipOnPress(pill, pill, 0.97f);
        return pill;
    }

    // endregion

    // region Patch pages

    /**
     * A patch's page, built from its {@link PatchSettings}: its big title and description, its
     * switch (or its status) in a card with its icon, its groups of settings, and Reset to defaults.
     */
    View buildPatchPage(PatchSettings patch) {
        pageRefresh = new ArrayList<>();
        pageOn = patch.master == null || patch.master.get();
        LinearLayout list = pageList();
        list.addView(bigTitle(patch.title, patch.description));

        List<View> dependent = new ArrayList<>();
        ImageView tile = new ImageView(activity);
        tile.setImageDrawable(PatchIcons.tile(patch.glyph, patch.color, density, 34));
        LinearLayout main = cardView();
        TextView offHint = null;
        if (patch.master != null) {
            // While it's off: what that means, under its card.
            boolean more = patch.settings().size() > 1;
            TextView hint = footnote("While it's off, YouTube Music works as without the patch."
                    + (more ? " Your settings here are kept." : ""));
            hint.setVisibility(patch.master.get() ? View.GONE : View.VISIBLE);
            offHint = hint;
            // The patch's own switch, with its colored icon and its "?"; the rest greys out while
            // it's off. A long press opens its menu, like any other row's, and doesn't flip it.
            View[] master = new View[1];
            master[0] = switchRow(patch.master, patch.title, patch.master.get() ? "On" : "Off", enabled -> {
                View sub = master[0].findViewWithTag("row_sub");
                if (sub instanceof TextView) ((TextView) sub).setText(enabled ? "On" : "Off");
                pageOn = enabled;
                setEnabled(dependent, enabled);
                if (enabled) Motion.collapse(hint);
                else Motion.expand(hint);
            }, tile, 34, 0, false, true);
            attachLongPress(master[0], patch.master);
            master[0].setTag("setting:" + patch.master.key);
            main.addView(master[0]);
        } else {
            // No switch of its own: its icon and how much of it is on, kept up to date.
            LinearLayout row = settingRow(tile, 34, 0);
            row.setBackground(null);
            LinearLayout words = labels(patch.title, patch.statusText(), true);
            row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            main.addView(row);
            View sub = words.findViewWithTag("row_sub");
            if (sub instanceof TextView) {
                TextView status = (TextView) sub;
                pageRefresh.add(() -> status.setText(patch.statusText()));
            }
        }
        LinearLayout.LayoutParams mainLp = matchWrap();
        mainLp.topMargin = dp(12);
        list.addView(main, mainLp);
        if (offHint != null) list.addView(offHint, matchWrap());

        List<Runnable> statusRefresh = new ArrayList<>(pageRefresh);
        addGroups(list, patch.groups(), dependent);
        pageRefresh.addAll(statusRefresh);
        if (patch.master != null) {
            setEnabled(dependent, patch.master.get());
            // That took every row's input along; the rows greyed out on their own stay so.
            for (Bound b : bound) {
                View row = b.view.findViewWithTag("setting:" + b.setting.key);
                if (row != null && !b.setting.isUsable()) setEnabledRecursive(row, false);
            }
        }

        if (patch.settings().size() > 1 || patch.master == null) {
            list.addView(footnote("A dot marks a setting you changed from its default. Long press a row to reset "
                    + "just that one."));
            View reset = pillButton("Reset to defaults", false, () -> resetWithUndo(patch));
            LinearLayout.LayoutParams resetLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
            resetLp.topMargin = dp(18);
            list.addView(reset, resetLp);
            if (!TextUtils.isEmpty(patch.resetNote)) list.addView(footnote(patch.resetNote));
        }

        View built = TextUtils.isEmpty(patch.aboutWhat)
                ? page("Patches", patch.title, list)
                : page("Patches", patch.title, list, topButton("help", "What " + patch.title + " is",
                () -> push(() -> buildAboutPage(patch), true)));
        return tagged(built, patch.title, tile);
    }

    /** Marks a page and its header icon so the icon can fly to and from the row that opened it. */
    static View tagged(View page, String key, View icon) {
        page.setTag("page:" + key);
        icon.setTag("shared_icon");
        return page;
    }

    /** A setting's row and what decides whether it shows and can be used, to refresh after a change. */
    private static final class Bound {
        final Setting setting;
        final View view;

        Bound(Setting setting, View view) {
            this.setting = setting;
            this.view = view;
        }
    }

    /** The rows on the page last built from groups, refreshed after each change on it. */
    private List<Bound> bound = new ArrayList<>();
    /**
     * What else on that page follows its settings: the patch's status, color swatches drawn from
     * other settings. Run after each change, and while a live slider moves.
     */
    private List<Runnable> pageRefresh = new ArrayList<>();

    /**
     * Adds {@code groups} to {@code list} as titled cards, collecting their views in
     * {@code dependent} so the patch's switch can grey them out. A setting that only shows while a
     * switch above it in the same card is on sits indented under it, and folds away with it.
     */
    void addGroups(LinearLayout list, List<SettingsGroup> groups, List<View> dependent) {
        bound = new ArrayList<>();
        pageRefresh = new ArrayList<>();
        Map<BooleanSetting, List<View>> folds = new HashMap<>();
        for (SettingsGroup group : groups) {
            View headerView = sectionHeader(group.title);
            list.addView(headerView);
            dependent.add(headerView);
            LinearLayout groupCard = cardView();
            if (group.settings.isEmpty() && group.empty != null) {
                TextView none = Fluid.text(activity, group.empty, 15, pal().sub, Typeface.DEFAULT);
                none.setLineSpacing(0, 1.2f);
                none.setPadding(dp(20), dp(14), dp(20), dp(14));
                groupCard.addView(none);
            }
            for (Setting setting : group.settings) {
                boolean child = setting.shownWhen != null && group.settings.contains(setting.shownWhen);
                int indent = child ? CHILD_INDENT : 0;
                View row = settingRow(setting, indent, folds);
                row.setTag("setting:" + setting.key);
                boolean first = groupCard.getChildCount() == 0;
                // The line between rows starts where the words do; a slider has its icon inside.
                View divider = first ? null : dividerView((setting instanceof IntSetting ? 20 : 56) + indent);
                // Divider and row fold together.
                LinearLayout fold = new LinearLayout(activity);
                fold.setOrientation(LinearLayout.VERTICAL);
                if (divider != null) fold.addView(divider);
                fold.addView(row);
                boolean shown = setting.isShown() && (setting.shownWhen == null || setting.shownWhen.get());
                fold.setVisibility(shown ? View.VISIBLE : View.GONE);
                if (setting.shownWhen != null) {
                    List<View> children = folds.get(setting.shownWhen);
                    if (children == null) folds.put(setting.shownWhen, children = new ArrayList<>());
                    children.add(fold);
                }
                groupCard.addView(fold, matchWrap());
                bound.add(new Bound(setting, fold));
                // Greyed out from the start, not only after the next change on the page.
                if (!setting.isUsable()) dim(row, true, false);
            }
            list.addView(groupCard);
            dependent.add(groupCard);
            if (!TextUtils.isEmpty(group.footer)) {
                View footer = footnote(group.footer);
                list.addView(footer);
                dependent.add(footer);
            }
        }
    }

    /**
     * After a change: rows that show or can be used only with some other setting follow it, and so
     * does what else on the page is drawn from the settings.
     */
    private void refreshBound() {
        refreshPage();
        for (Bound b : bound) {
            Setting s = b.setting;
            boolean shown = s.isShown() && (s.shownWhen == null || s.shownWhen.get());
            if (shown && b.view.getVisibility() != View.VISIBLE) Motion.expand(b.view);
            else if (!shown && b.view.getVisibility() == View.VISIBLE) Motion.collapse(b.view);
            View row = b.view.findViewWithTag("setting:" + s.key);
            if (row != null) dim(row, !s.isUsable(), true);
        }
    }

    /** Whether the patch whose page is on top is switched on: while it's off, nothing on it takes input. */
    private boolean pageOn = true;

    private void refreshPage() {
        for (Runnable r : pageRefresh) {
            try {
                r.run();
            } catch (Throwable t) {
                Log.e(YouTubeMusicHooks.TAG, "Page refresh failed", t);
            }
        }
    }

    /** Runs {@code refresh} after each change on the page being built, e.g. to redraw a swatch. */
    void onPageChange(Runnable refresh) {
        pageRefresh.add(refresh);
    }

    /**
     * Notes that a custom row changed {@code setting} from {@code before}: its dot, the restart
     * bar, and the rows and status that follow it.
     */
    void changed(Setting setting, Object before) {
        trackChange(setting, before, setting.value());
        refreshDots(setting);
        refreshBound();
    }

    /**
     * Greys {@code row} out (or back), as for a setting that does nothing with the others as they
     * are: a greyed out row takes no taps, drags or long presses.
     */
    private void dim(View row, boolean dimmed, boolean animate) {
        float alpha = dimmed ? 0.4f : 1f;
        boolean enabled = !dimmed && pageOn;
        if (row.getAlpha() == alpha && row.isEnabled() == enabled) return;
        row.animate().cancel();
        if (animate) row.animate().alpha(alpha).setDuration(180).setInterpolator(SETTLE).start();
        else row.setAlpha(alpha);
        setEnabledRecursive(row, enabled);
    }

    /** How far a setting that only matters with the switch above it sits in, under that switch. */
    private static final int CHILD_INDENT = 14;

    /** The row for a setting, by its kind; its own {@link Setting#row} if it has one. */
    View settingRow(Setting setting, int indent, Map<BooleanSetting, List<View>> folds) {
        if (setting.row != null) {
            try {
                View custom = setting.row.build(this, setting);
                if (custom != null) return custom;
            } catch (Throwable t) {
                Log.e(YouTubeMusicHooks.TAG, "Row of " + setting.key + " failed", t);
            }
        }
        if (setting instanceof IntSetting) return sliderRow((IntSetting) setting, indent);
        if (setting instanceof ChoiceSetting) return choiceRow((ChoiceSetting) setting, indent);
        if (setting instanceof BooleanSetting) {
            // Switching a setting that others depend on unfolds or folds them away.
            BooleanSetting parent = (BooleanSetting) setting;
            return switchRow(parent, setting.title, setting.summary, checked -> {
                List<View> children = folds != null ? folds.get(parent) : null;
                if (children == null) return;
                for (View child : children) {
                    if (checked) Motion.expand(child);
                    else Motion.collapse(child);
                }
            }, lineIcon(LineIcons.forSetting(setting)), 22, indent, true);
        }
        return valueRow(setting, indent);
    }

    /** "What is this?": what a patch does and what it's for, in plain words. */
    View buildAboutPage(PatchSettings patch) {
        LinearLayout list = pageList();
        list.addView(bigTitle(patch.title, "What it does, and what it's for."));
        addAboutSection(list, "What it does", patch.aboutWhat);
        addAboutSection(list, "What it's for", patch.aboutWhy);
        return page(patch.title, patch.title, list);
    }

    private void addAboutSection(LinearLayout list, String title, String body) {
        if (TextUtils.isEmpty(body)) return;
        list.addView(sectionHeader(title));
        LinearLayout section = cardView();
        TextView text = Fluid.text(activity, body, 15, pal().text, Typeface.DEFAULT);
        text.setLineSpacing(0, 1.3f);
        text.setPadding(dp(20), dp(12), dp(20), dp(12));
        section.addView(text);
        list.addView(section);
    }

    // endregion

    // region Search

    /**
     * A setting as search finds it: its patch (null for the menu's own) and its group. Or one of
     * the App card's actions, with no setting: search finds it by its name and shows where it is.
     */
    private static final class Hit {
        final PatchSettings patch;
        final String group;
        final Setting setting;
        final String key, title, summary, help, icon;

        Hit(PatchSettings patch, String group, Setting setting) {
            this.patch = patch;
            this.group = group;
            this.setting = setting;
            this.key = setting.key;
            this.title = setting.title;
            this.summary = setting.summary;
            this.help = setting.help;
            this.icon = PatchIcons.kindFor(setting);
        }

        /** An action on the App card. */
        Hit(String key, String title, String summary, String icon) {
            this.patch = null;
            this.group = "App";
            this.setting = null;
            this.key = key;
            this.title = title;
            this.summary = summary;
            this.help = null;
            this.icon = icon;
        }
    }

    private static final String RESTART_KEY = "app_restart", RESET_ALL_KEY = "app_reset_all";
    private static final String RESTART_TITLE = "Restart YouTube Music", RESET_ALL_TITLE = "Reset all settings";

    /** How many of {@code hits} are settings, not actions. */
    private static int settingCount(List<Hit> hits) {
        int n = 0;
        for (Hit hit : hits) if (hit.setting != null) n++;
        return n;
    }

    /** Every setting listed now, in menu order, each once; the menu's own and the App card's actions last. */
    private static List<Hit> searchIndex() {
        List<Hit> hits = new ArrayList<>();
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (PatchSettings patch : Patches.included()) {
            if (patch.master != null && seen.add(patch.master.key)) hits.add(new Hit(patch, null, patch.master));
            for (SettingsGroup group : patch.groups()) {
                for (Setting s : group.settings) {
                    // One that shows with a choice of another is found either way, so the count
                    // stays the same whatever is chosen.
                    if ((s.isShown() || s.shownWith != null) && seen.add(s.key)) hits.add(new Hit(patch, group.title, s));
                }
            }
        }
        hits.add(new Hit(null, "App", Patches.MENU_BUTTON_SETTING));
        hits.add(new Hit(RESTART_KEY, RESTART_TITLE, "Puts changes that wait for a restart into effect.", "restart"));
        if (!Patches.included().isEmpty()) {
            hits.add(new Hit(RESET_ALL_KEY, RESET_ALL_TITLE, "Every patch back to its defaults.", "reset"));
        }
        return hits;
    }

    /** Search across every setting: by name, by what it does, or by words in its help. */
    private View buildSearchPage() {
        Fluid.Palette p = pal();
        LinearLayout list = pageList();

        // The field sits in the glass band, next to the back button, ringed in the accent.
        LinearLayout box = new LinearLayout(activity);
        box.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(p.track);
        shape.setCornerRadius(dp(24));
        shape.setStroke(Math.max(1, Math.round(1.5f * density)), p.accent);
        box.setBackground(shape);
        box.setPadding(dp(16), 0, dp(6), 0);
        ImageView glass = new ImageView(activity);
        glass.setImageDrawable(PatchIcons.line("search", p.sub, density, 20, 2.2f));
        box.addView(glass, new LinearLayout.LayoutParams(dp(20), dp(20)));
        EditText field = new EditText(activity);
        field.setBackground(null);
        field.setSingleLine(true);
        field.setHint("Search settings");
        field.setHintTextColor(p.sub);
        field.setTextColor(p.text);
        field.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        field.setPadding(dp(10), 0, dp(4), 0);
        field.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            GradientDrawable caret = new GradientDrawable();
            caret.setColor(p.accent);
            caret.setSize(Math.max(2, dp(2)), dp(22));
            field.setTextCursorDrawable(caret);
        }
        field.setHighlightColor((p.accent & 0x00FFFFFF) | 0x4D000000);
        field.setText(searchQuery);
        field.setSelection(field.getText().length());
        box.addView(field, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        FrameLayout clear = new FrameLayout(activity);
        ImageView x = new ImageView(activity);
        x.setImageDrawable(PatchIcons.line("close", p.sub, density, 18, 2.2f));
        clear.addView(x, new FrameLayout.LayoutParams(dp(18), dp(18), Gravity.CENTER));
        clear.setContentDescription("Clear");
        // Cleared, the field is ready for the next words: focused, the keyboard up.
        clear.setOnClickListener(v -> {
            field.setText("");
            field.requestFocus();
            android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager)
                    activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.showSoftInput(field, 0);
        });
        dipOnPress(clear, x, 0.85f);
        box.addView(clear, new LinearLayout.LayoutParams(dp(36), dp(36)));

        LinearLayout results = new LinearLayout(activity);
        results.setOrientation(LinearLayout.VERTICAL);
        list.addView(results);
        renderResults(results, searchQuery);
        clear.setVisibility(searchQuery.isEmpty() ? View.INVISIBLE : View.VISIBLE);
        field.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
                searchQuery = s.toString();
                clear.setVisibility(searchQuery.isEmpty() ? View.INVISIBLE : View.VISIBLE);
                renderResults(results, searchQuery);
            }
        });
        field.setOnEditorActionListener((v, actionId, event) -> {
            hideKeyboard(field);
            return true;
        });

        View page = shell("Patches", false, null, list, box);
        if (searchQuery.isEmpty()) {
            field.postDelayed(() -> {
                field.requestFocus();
                android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager)
                        activity.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) imm.showSoftInput(field, 0);
            }, PUSH_MS);
        }
        return page;
    }

    private void hideKeyboard(View view) {
        if (view == null) return;
        android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager)
                activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    private void renderResults(LinearLayout results, String query) {
        results.removeAllViews();
        String q = query.trim().toLowerCase(java.util.Locale.ROOT);
        List<Hit> all = searchIndex();
        if (q.isEmpty()) {
            int patches = Patches.included().size();
            results.addView(homeFootnote("Search the " + settingCount(all) + " settings of your " + patches
                    + (patches == 1 ? " patch" : " patches") + " by their name, what they do, or words in their help."));
            return;
        }
        // Name matches first, then what it does, then its help, then its patch's name.
        List<Hit> found = new ArrayList<>();
        for (int pass = 0; pass < 4; pass++) {
            for (Hit hit : all) {
                if (found.contains(hit)) continue;
                String text = pass == 0 ? hit.title : pass == 1 ? hit.summary
                        : pass == 2 ? hit.help : hit.patch != null ? hit.patch.title : null;
                if (text != null && text.toLowerCase(java.util.Locale.ROOT).contains(q)) found.add(hit);
            }
        }
        if (found.isEmpty()) {
            results.addView(homeFootnote("Nothing matches “" + query.trim() + "”."));
            return;
        }
        Map<String, List<Hit>> byPatch = new LinkedHashMap<>();
        for (Hit hit : found) {
            String name = hit.patch != null ? hit.patch.title : "App";
            List<Hit> list = byPatch.get(name);
            if (list == null) byPatch.put(name, list = new ArrayList<>());
            list.add(hit);
        }
        boolean anySwitch = false;
        for (Map.Entry<String, List<Hit>> entry : byPatch.entrySet()) {
            results.addView(homeHeading(entry.getKey()));
            LinearLayout card = homeCard();
            List<Hit> hits = entry.getValue();
            for (int i = 0; i < hits.size(); i++) {
                if (i > 0) card.addView(homeDivider(false));
                card.addView(resultRow(hits.get(i), q));
                anySwitch |= flipsHere(hits.get(i));
            }
            results.addView(card);
        }
        results.addView(homeFootnote((found.size() == 1 ? "1 match" : found.size() + " matches")
                + (anySwitch ? ". A switch flips right here; tap a row to open where it lives." : ". Tap one to open where it lives.")));
    }

    /** Whether a result's switch can flip right in the list: a plain switch that can be used now. */
    private static boolean flipsHere(Hit hit) {
        return hit.setting instanceof BooleanSetting && hit.setting.isUsable();
    }

    /**
     * A result: the setting's line icon, its name, where it lives (in the accent) and what it does.
     * A switch flips right here; anything else shows its value and opens where it lives.
     */
    private View resultRow(Hit hit, String q) {
        Fluid.Palette p = pal();
        Setting s = hit.setting;
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(66));
        row.setPadding(dp(20), dp(10), dp(18), dp(10));
        row.setTag("result:" + hit.key);

        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(PatchIcons.line(hit.icon, p.icon, density, 22));
        row.addView(icon, new LinearLayout.LayoutParams(dp(22), dp(22)));

        LinearLayout labels = new LinearLayout(activity);
        labels.setOrientation(LinearLayout.VERTICAL);
        TextView title = Fluid.text(activity, hit.title, 16, p.text, Fluid.BOLD);
        title.setText(highlight(hit.title, q));
        labels.addView(title);
        String where = hit.group != null ? hit.group : hit.patch != null ? hit.patch.title : "App";
        TextView path = Fluid.text(activity, where, 12, p.accentInk, Fluid.BOLD);
        path.setSingleLine(true);
        path.setEllipsize(TextUtils.TruncateAt.END);
        path.setPadding(0, dp(4), 0, 0);
        labels.addView(path);
        String lowerTitle = hit.title.toLowerCase(java.util.Locale.ROOT);
        String summary = hit.summary == null ? "" : hit.summary;
        String about;
        if (!lowerTitle.contains(q) && !summary.toLowerCase(java.util.Locale.ROOT).contains(q) && hit.help != null
                && hit.help.toLowerCase(java.util.Locale.ROOT).contains(q)) {
            about = "In its help: " + snippet(hit.help, q);
        } else {
            about = summary;
        }
        if (s != null && s.shownWhen != null && !s.shownWhen.get()) {
            about += (about.isEmpty() ? "" : " ") + "Shows when " + s.shownWhen.title + " is on.";
        } else if (s != null && s.shownWith != null && !s.isShown()) {
            about += (about.isEmpty() ? "" : " ") + "Shows when " + s.shownWithWords + ".";
        }
        if (!about.isEmpty()) {
            TextView sub = Fluid.text(activity, about, 13, p.sub, Typeface.DEFAULT);
            sub.setText(highlight(about, q));
            sub.setLineSpacing(0f, 1.12f);
            sub.setMaxLines(3);
            sub.setEllipsize(TextUtils.TruncateAt.END);
            sub.setPadding(0, dp(3), 0, 0);
            labels.addView(sub);
        }
        LinearLayout.LayoutParams labelsLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        labelsLp.leftMargin = dp(14);
        labelsLp.rightMargin = dp(10);
        row.addView(labels, labelsLp);

        if (flipsHere(hit)) {
            BooleanSetting setting = (BooleanSetting) s;
            SpringSwitch toggle = new SpringSwitch(activity, dark, p.accent);
            toggle.setChecked(setting.get(), false);
            toggle.setContentDescription(s.title);
            toggle.setListener(checked -> {
                setting.set(checked, activity);
                trackChange(setting, !checked, checked);
                refreshDots(setting);
            });
            row.addView(toggle, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        } else {
            String value = s != null ? s.valueText() : null;
            if (value != null) {
                TextView v = Fluid.text(activity, value, 14, p.sub, Typeface.DEFAULT);
                v.setSingleLine(true);
                row.addView(v);
            }
            row.addView(chevron());
        }
        row.setBackground(ripple());
        dipOnPress(row, icon, 0.9f);
        row.setOnClickListener(v -> {
            if (animating) return;
            hideKeyboard(v);
            if (hit.patch == null) {
                // The menu's own and the App card's actions: on the first page, under search. Shown
                // once search has slid away, on the page then on top.
                pop(home -> revealRow(home, hit.key));
                return;
            }
            // Hidden until another setting's choice: that setting, where it's chosen.
            pendingReveal = s != null && s.shownWith != null && !s.isShown() ? s.shownWith.key : hit.key;
            openPatch(hit.patch);
        });
        return row;
    }

    /** {@code text} with each place {@code q} appears in it tinted. */
    private CharSequence highlight(String text, String q) {
        android.text.SpannableString span = new android.text.SpannableString(text);
        String lower = text.toLowerCase(java.util.Locale.ROOT);
        for (int at = lower.indexOf(q); at >= 0 && !q.isEmpty(); at = lower.indexOf(q, at + q.length())) {
            span.setSpan(new android.text.style.BackgroundColorSpan((pal().accent & 0x00FFFFFF) | 0x66000000),
                    at, at + q.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            span.setSpan(new android.text.style.ForegroundColorSpan(pal().text), at, at + q.length(),
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return span;
    }

    /** A few words of {@code text} around where {@code q} appears. */
    private static String snippet(String text, String q) {
        int at = text.toLowerCase(java.util.Locale.ROOT).indexOf(q);
        if (at < 0) return text;
        int start = Math.max(0, text.lastIndexOf(' ', Math.max(0, at - 24)) + 1);
        int end = Math.min(text.length(), at + q.length() + 40);
        int space = text.indexOf(' ', end);
        if (space > 0 && space < end + 12) end = space;
        return (start > 0 ? "…" : "") + text.substring(start, end) + (end < text.length() ? "…" : "");
    }

    /** Scrolls {@code page} to the row of the setting {@code key} and makes it glow twice, so it's easy to find. */
    private void revealRow(View page, String key) {
        if (!(page instanceof ViewGroup)) return;
        View row = page.findViewWithTag("setting:" + key);
        if (row == null || !row.isShown()) return;
        ScrollView scroll = findScroll((ViewGroup) page);
        if (scroll == null) return;
        int top = row.getTop();
        for (View p = (View) row.getParent(); p != null && p != scroll; p = (View) p.getParent()) top += p.getTop();
        // Clear of the glass band the page scrolls under.
        scroll.smoothScrollTo(0, Math.max(0, top - scroll.getPaddingTop() - dp(96)));
        ColorDrawable glow = new ColorDrawable((pal().accent & 0x00FFFFFF) | 0x40000000);
        glow.setAlpha(0);
        View lit = row;
        lit.setForeground(glow);
        android.animation.ValueAnimator animator = android.animation.ValueAnimator.ofFloat(0f, 1f);
        animator.setStartDelay(250);
        animator.setDuration(1500);
        animator.addUpdateListener(a -> {
            float f = (float) a.getAnimatedValue();
            glow.setAlpha(Math.round(255 * Math.abs((float) Math.sin(f * Math.PI * 2))));
        });
        animator.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                lit.setForeground(null);
            }
        });
        animator.start();
    }

    // endregion

    // region Rows

    interface BooleanListener {
        void onChanged(boolean value);
    }

    /** A setting shown with its value only, for a kind without a plain row of its own. */
    private View valueRow(Setting setting, int indent) {
        LinearLayout row = settingRow(lineIcon(LineIcons.forSetting(setting)), 22, indent);
        row.addView(labels(setting.title, setting.summary, false, setting),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        String value = setting.valueText();
        if (value != null) {
            TextView v = Fluid.text(activity, value, 14, pal().sub, Typeface.DEFAULT);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.leftMargin = dp(10);
            row.addView(v, lp);
        }
        attachLongPress(row, setting);
        return row;
    }

    /** A switch with its line icon, name and line under it. */
    View switchRow(BooleanSetting setting) {
        return switchRow(setting, setting.title, setting.summary, null, lineIcon(LineIcons.forSetting(setting)), 22, 0,
                true);
    }

    /**
     * A switch: its icon, name and line under it, and the switch at the end. Tapping anywhere on
     * the row flips it.
     *
     * @param lead its icon: a thin line icon, or a patch's tile for the patch's own switch
     * @param menu long pressing the row opens its menu, and a dot shows while it's changed
     */
    View switchRow(BooleanSetting setting, String title, String summary, BooleanListener listener, View lead,
                   int leadDp, int indent, boolean menu) {
        return switchRow(setting, title, summary, listener, lead, leadDp, indent, menu, false);
    }

    /** @param help a "?" after the name even without its menu and dot, as on a patch's own switch */
    View switchRow(BooleanSetting setting, String title, String summary, BooleanListener listener, View lead,
                   int leadDp, int indent, boolean menu, boolean help) {
        LinearLayout row = settingRow(lead, leadDp, indent);
        row.addView(menu ? labels(title, summary, false, setting)
                        : help ? labels(title, summary, false, setting, false) : labels(title, summary, false),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        SpringSwitch toggle = new SpringSwitch(activity, dark, pal().accent);
        toggle.setChecked(setting.get(), false);
        toggle.setContentDescription(title);
        toggle.setListener(checked -> {
            setting.set(checked, activity);
            trackChange(setting, !checked, checked);
            refreshDots(setting);
            if (listener != null) listener.onChanged(checked);
            refreshBound();
        });
        LinearLayout.LayoutParams toggleLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        toggleLp.leftMargin = dp(12);
        row.addView(toggle, toggleLp);
        row.setOnClickListener(v -> toggle.toggle());
        // Pressing anywhere on the row holds the knob, as if the switch itself were held.
        row.setOnTouchListener((v, event) -> {
            int action = event.getActionMasked();
            if (action == android.view.MotionEvent.ACTION_DOWN) {
                if (v.isEnabled()) toggle.hold(true);
            }
            else if (action == android.view.MotionEvent.ACTION_UP || action == android.view.MotionEvent.ACTION_CANCEL) {
                toggle.hold(false);
            }
            return false;
        });
        if (menu) attachLongPress(row, setting);
        return row;
    }

    /**
     * A number: a thick pill slider with the setting's icon and name inside and its value at the
     * end (tap the value to type one), its ends and the default under it (tap the default to go
     * back to it), and what it does under that.
     */
    View sliderRow(IntSetting setting, int indent) {
        Fluid.Palette p = pal();
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(16 + indent), dp(8), dp(16), dp(8));
        ValueSlider slider = new ValueSlider(activity, p, setting, setting::format,
                LineIcons.drawable(activity, LineIcons.forSetting(setting), p.text, 19), new ValueSlider.Listener() {
            @Override
            public void moved(int value) {
                // A live one is stored as it moves, so what's drawn from it (a swatch) follows.
                if (!setting.live || value == setting.get()) return;
                setting.store(value);
                refreshPage();
            }

            @Override
            public void set(int before, int after) {
                setting.set(after, activity);
                trackChange(setting, before, after);
                refreshDots(setting);
                refreshBound();
            }
        });
        slider.setContentDescription(setting.title);
        slider.setOnLongPress(() -> showSettingMenu(setting));
        if (TextUtils.isEmpty(setting.help)) {
            row.addView(slider, matchWrap());
        } else {
            // What it does, beside it.
            LinearLayout line = new LinearLayout(activity);
            line.addView(slider, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            View help = helpButton(setting.title, setting);
            LinearLayout.LayoutParams helpLp = new LinearLayout.LayoutParams(dp(40), dp(44));
            helpLp.leftMargin = dp(2);
            help.setLayoutParams(helpLp);
            line.addView(help);
            row.addView(line, matchWrap());
        }
        if (!TextUtils.isEmpty(setting.summary)) {
            TextView about = Fluid.text(activity, setting.summary, 13, p.sub, Typeface.DEFAULT);
            about.setLineSpacing(0, 1.15f);
            about.setPadding(dp(14), dp(4), dp(14), 0);
            row.addView(about);
        }
        attachLongPress(row, setting);
        return row;
    }

    /**
     * A choice: its name with the chosen option's name, then the options: a segmented control
     * when they're words (its pill can be dragged between them), or color swatches (the chosen one
     * ringed).
     */
    View choiceRow(ChoiceSetting setting, int indent) {
        Fluid.Palette p = pal();
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, 0, 0, dp(12));
        LinearLayout head = settingRow(lineIcon(LineIcons.forSetting(setting)), 22, indent);
        head.setMinimumHeight(dp(52));
        head.setBackground(null);
        head.addView(labels(setting.title, setting.summary, false, setting),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView chosen = Fluid.text(activity, setting.valueText(), 14, p.sub, Typeface.DEFAULT);
        LinearLayout.LayoutParams chosenLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        chosenLp.leftMargin = dp(10);
        head.addView(chosen, chosenLp);
        row.addView(head);

        if (setting.colors == null && setting.labels.length <= 5) {
            Fluid.Segmented segmented = new Fluid.Segmented(activity, p, setting.labels, setting.get(), 40, 14);
            segmented.setListener(index -> {
                Object before = setting.value();
                setting.set(index, activity);
                trackChange(setting, before, setting.value());
                refreshDots(setting);
                chosen.setText(setting.valueText());
                refreshBound();
            });
            LinearLayout.LayoutParams segLp = matchWrap();
            segLp.setMargins(dp(16 + indent), dp(2), dp(16), 0);
            row.addView(segmented, segLp);
            attachLongPress(head, setting);
            return row;
        }

        if (setting.colors != null) {
            row.addView(swatches(setting, indent, chosen));
            attachLongPress(head, setting);
            return row;
        }

        LinearLayout options = new LinearLayout(activity);
        options.setGravity(Gravity.CENTER_VERTICAL);
        options.setPadding(dp(50 + indent), 0, dp(16), 0);
        List<View> chips = new ArrayList<>();
        for (int i = 0; i < setting.labels.length; i++) {
            final int index = i;
            TextView chip = Fluid.text(activity, setting.labels[i], 14, p.text, Fluid.MEDIUM);
            chip.setPadding(dp(14), dp(8), dp(14), dp(8));
            LinearLayout.LayoutParams chipLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            chipLp.rightMargin = dp(8);
            chip.setLayoutParams(chipLp);
            chip.setContentDescription(setting.labels[i]);
            chip.setOnClickListener(v -> {
                Object before = setting.value();
                setting.set(index, activity);
                trackChange(setting, before, setting.value());
                refreshDots(setting);
                chosen.setText(setting.valueText());
                markChoice(chips, index);
                refreshBound();
            });
            chips.add(chip);
            options.addView(chip);
        }
        markChoice(chips, setting.get());
        android.widget.HorizontalScrollView scroller = new android.widget.HorizontalScrollView(activity);
        scroller.setHorizontalScrollBarEnabled(false);
        scroller.setClipToPadding(false);
        scroller.addView(options);
        row.addView(scroller, matchWrap());
        attachLongPress(head, setting);
        return row;
    }

    /**
     * The options of a choice of colors, side by side in equal columns: a swatch with its name
     * under it, as the colors can be close (several near black). Each swatch's color is worked
     * out again after every change on the page, so one drawn from other settings follows them.
     */
    private View swatches(ChoiceSetting setting, int indent, TextView chosenName) {
        Fluid.Palette p = pal();
        LinearLayout options = new LinearLayout(activity);
        options.setPadding(dp(12 + indent), dp(4), dp(12), 0);
        List<View> chips = new ArrayList<>();
        List<TextView> names = new ArrayList<>();
        for (int i = 0; i < setting.labels.length; i++) {
            final int index = i;
            LinearLayout column = new LinearLayout(activity);
            column.setOrientation(LinearLayout.VERTICAL);
            column.setGravity(Gravity.CENTER_HORIZONTAL);
            column.setPadding(0, dp(4), 0, dp(4));
            Swatch swatch = new Swatch(setting.colors.color(i));
            swatch.setClickable(false);
            swatch.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            column.addView(swatch, new LinearLayout.LayoutParams(dp(46), dp(46)));
            TextView name = Fluid.text(activity, setting.labels[i], 12, p.sub, Fluid.MEDIUM);
            name.setGravity(Gravity.CENTER);
            name.setMaxLines(2);
            name.setPadding(dp(2), dp(6), dp(2), 0);
            column.addView(name, matchWrap());
            column.setContentDescription(setting.labels[i]);
            column.setClickable(true);
            column.setFocusable(true);
            column.setBackground(ripple());
            column.setOnClickListener(v -> {
                if (setting.get() == index) return;
                Object before = setting.value();
                setting.set(index, activity);
                trackChange(setting, before, setting.value());
                refreshDots(setting);
                chosenName.setText(setting.valueText());
                markSwatches(chips, names, index);
                refreshBound();
            });
            dipOnPress(column, swatch, 0.92f);
            chips.add(swatch);
            names.add(name);
            options.addView(column, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        markSwatches(chips, names, setting.get());
        // A color drawn from other settings (a custom one) follows them, even while they slide.
        onPageChange(() -> {
            for (int i = 0; i < chips.size(); i++) ((Swatch) chips.get(i)).setColor(setting.colors.color(i));
        });
        return options;
    }

    private void markSwatches(List<View> swatches, List<TextView> names, int chosen) {
        markChoice(swatches, chosen);
        Fluid.Palette p = pal();
        for (int i = 0; i < names.size(); i++) {
            names.get(i).setTextColor(i == chosen ? p.text : p.sub);
            ((View) names.get(i).getParent()).setContentDescription(names.get(i).getText()
                    + (i == chosen ? ", chosen" : ""));
        }
    }

    /**
     * A color to pick: a dot inset in its cell, ringed in the accent while it's chosen. Nothing
     * grows: the ring sits inside the cell.
     */
    private final class Swatch extends View {
        private int color;
        private boolean chosen;
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);

        Swatch(int color) {
            super(activity);
            this.color = color;
            setClickable(true);
            setFocusable(true);
        }

        void setColor(int color) {
            if (this.color == color) return;
            this.color = color;
            invalidate();
        }

        void setChosen(boolean chosen) {
            if (this.chosen == chosen) return;
            this.chosen = chosen;
            invalidate();
        }

        @Override
        protected void onDraw(android.graphics.Canvas canvas) {
            Fluid.Palette p = pal();
            float cx = getWidth() / 2f, cy = getHeight() / 2f, outer = Math.min(cx, cy);
            float dot = outer - dp(6);
            if (chosen) {
                paint.setStyle(android.graphics.Paint.Style.STROKE);
                paint.setStrokeWidth(dp(2));
                paint.setColor(p.accent);
                canvas.drawCircle(cx, cy, outer - dp(1), paint);
            }
            paint.setStyle(android.graphics.Paint.Style.FILL);
            paint.setColor(color);
            canvas.drawCircle(cx, cy, dot, paint);
            // A light ring keeps each swatch visible on the dark card, even one as dark as the card.
            float ring = Math.max(1f, 1.5f * density);
            paint.setStyle(android.graphics.Paint.Style.STROKE);
            paint.setStrokeWidth(ring);
            paint.setColor(0x59FFFFFF);
            canvas.drawCircle(cx, cy, dot - ring / 2f, paint);
        }
    }

    /** Rings the chosen swatch, or fills the chosen chip. */
    private void markChoice(List<View> chips, int chosen) {
        Fluid.Palette p = pal();
        for (int i = 0; i < chips.size(); i++) {
            View chip = chips.get(i);
            boolean on = i == chosen;
            if (chip instanceof Swatch) {
                ((Swatch) chip).setChosen(on);
            } else {
                chip.setBackground(Fluid.pill(on ? p.accent : p.idle));
                ((TextView) chip).setTextColor(on ? Color.WHITE : p.text);
            }
        }
    }

    // endregion

    // region Sheets

    /**
     * Slides up a sheet explaining {@code setting}: its name and what it does. Every sheet is a
     * {@link BottomSheet}, in a window of its own.
     */
    void showHelp(Setting setting) {
        showHelp(setting.title, setting.help);
    }

    void showHelp(String title, String help) {
        Fluid.Palette p = pal();
        LinearLayout sheet = sheetCard();
        sheet.addView(sheetTitle(title));
        TextView body = Fluid.text(activity, help, 15, p.text, Typeface.DEFAULT);
        body.setLineSpacing(0, 1.3f);
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        body.setPadding(dp(28), dp(10), dp(28), 0);
        sheet.addView(body);
        Runnable[] close = new Runnable[1];
        TextView done = sheetButton("Got it", true, () -> close[0].run());
        LinearLayout.LayoutParams doneLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        doneLp.setMargins(dp(16), dp(20), dp(16), 0);
        sheet.addView(done, doneLp);
        close[0] = presentSheet(sheet);
    }

    /** Shows {@code content} as the menu's bottom sheet; returns what closes it with its slide down. */
    Runnable presentSheet(View content) {
        return BottomSheet.present(activity, content, 0.45f, dark, false, null);
    }

    /** Asks before something that can't be undone, in the menu's sheet. */
    void confirm(String title, String message, String action, Runnable onConfirm) {
        LinearLayout sheet = sheetCard();
        sheet.addView(sheetTitle(title));
        sheet.addView(sheetText(message));
        Runnable[] close = new Runnable[1];
        sheet.addView(sheetButtons(sheetButton("Cancel", false, () -> close[0].run()),
                sheetButton(action, true, () -> {
                    close[0].run();
                    onConfirm.run();
                })));
        close[0] = presentSheet(sheet);
    }

    /** A row's menu, in the sheet: put this one setting back to its default, or see what it does. */
    private void showSettingMenu(Setting setting) {
        boolean changed = setting.isChanged();
        String now = setting.valueText();
        Object def = setting.defaultValue();
        Object was = setting.value();
        // The default in words: shown by putting it in place for a moment would change it, so
        // the kinds that can say it say it.
        String target = setting instanceof BooleanSetting ? (((BooleanSetting) setting).getDefault() ? "On" : "Off")
                : setting instanceof ChoiceSetting ? ((ChoiceSetting) setting).labels[((ChoiceSetting) setting).getDefault()]
                : setting instanceof IntSetting ? ((IntSetting) setting).format(((IntSetting) setting).getDefault()) : null;
        LinearLayout sheet = sheetCard();
        sheet.addView(sheetTitle(setting.title));
        sheet.addView(sheetText(changed
                ? (now != null ? "Set to " + now + ". " : "Changed. ") + (target != null ? "Its default is " + target + "." : "")
                : (now != null ? "At its default, " + now + "." : "At its default.")));
        Runnable[] close = new Runnable[1];
        TextView reset = sheetButton(changed && target != null ? "Reset to " + target : "Reset", true, () -> {
            setting.put(def, activity);
            trackChange(setting, was, setting.value());
            close[0].run();
            replaceTop();
        });
        if (!changed) {
            reset.setEnabled(false);
            reset.setAlpha(0.4f);
        }
        TextView other = !TextUtils.isEmpty(setting.help)
                ? sheetButton("What it does", false, () -> {
                    close[0].run();
                    // Once this sheet is down, not over it while it slides away.
                    root.postDelayed(() -> {
                        if (!closing && dialog != null && dialog.isShowing()) showHelp(setting);
                    }, 280);
                })
                : sheetButton("Cancel", false, () -> close[0].run());
        sheet.addView(sheetButtons(other, reset));
        close[0] = presentSheet(sheet);
    }

    // Sheets, from the kit's parts (BottomSheet): a grabber, a centered title and a line under it,
    // what the sheet is for, then two pills.

    /** A sheet's card, with its grabber, to fill and hand to {@link #presentSheet}. */
    LinearLayout sheetCard() {
        return BottomSheet.card(activity, pal());
    }

    TextView sheetTitle(String s) {
        return BottomSheet.title(activity, pal(), s);
    }

    TextView sheetText(String s) {
        return BottomSheet.note(activity, pal(), s);
    }

    TextView sheetButton(String label, boolean primary, Runnable action) {
        return primary ? Fluid.button(activity, pal(), label, true, action) : BottomSheet.plain(activity, pal(), label, action);
    }

    /** Two buttons side by side at the bottom of a sheet. */
    View sheetButtons(View left, View right) {
        return BottomSheet.buttons(activity, left, right);
    }

    // endregion

    // region Restart

    /**
     * The floating glass bar at the bottom: how many changes wait for a restart, which ones, and
     * Restart, over the page scrolling under it.
     */
    private View buildRestartBanner() {
        Fluid.Palette kit = pal();
        Fluid.Glass glass = new Fluid.Glass(activity, kit, Fluid.Glass.BAR);
        glass.setSource(pages);
        glass.setPadding(dp(7), dp(7), dp(7), dp(7));
        glass.setClickable(true);
        LinearLayout bar = new LinearLayout(activity);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        glass.addView(bar, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout labels = new LinearLayout(activity);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setPadding(dp(14), 0, 0, 0);
        restartTitle = Fluid.text(activity, "Restart required", 15, kit.text, Fluid.BOLD);
        restartTitle.setSingleLine(true);
        restartTitle.setEllipsize(TextUtils.TruncateAt.END);
        labels.addView(restartTitle);
        restartSummary = Fluid.text(activity, "Some changes apply after YouTube Music restarts.", 12, kit.sub,
                Typeface.DEFAULT);
        restartSummary.setSingleLine(true);
        restartSummary.setEllipsize(TextUtils.TruncateAt.END);
        restartSummary.setPadding(0, dp(3), 0, 0);
        labels.addView(restartSummary);
        bar.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView[] restart = new TextView[1];
        restart[0] = Fluid.button(activity, kit, "Restart", true, () -> {
            // Answers the tap at once: the button says what's happening before the app closes.
            restart[0].setText("Restarting");
            restart[0].setEnabled(false);
            restart[0].postDelayed(() -> RestartSplash.restart(activity), 120);
        });
        restart[0].setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        restart[0].setPadding(dp(22), 0, dp(22), 0);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(46));
        lp.leftMargin = dp(10);
        bar.addView(restart[0], lp);
        return glass;
    }

    /**
     * Notes a change of {@code setting} from {@code before} to {@code after}. A setting that needs a
     * restart counts in the banner until it's back where it was when first changed here.
     */
    void trackChange(Setting setting, Object before, Object after) {
        if (!setting.requiresRestart) return;
        if (!restartOriginal.containsKey(setting.key)) restartOriginal.put(setting.key, before);
        boolean changed;
        if (Objects.equals(restartOriginal.get(setting.key), after)) {
            changed = restartChanged.remove(setting.key) != null;
        } else {
            changed = !restartChanged.containsKey(setting.key);
            restartChanged.put(setting.key, setting.title);
        }
        // A reset goes through every restart setting of a page: one that stays as it was mustn't
        // stop the bar on its way out, or it stays behind, half there and still taking taps.
        if (changed) updateRestartBanner();
    }

    private boolean bannerShown;

    private void updateRestartBanner() {
        int count = restartChanged.size();
        boolean show = count > 0;
        if (count > 0) {
            restartTitle.setText(count == 1 ? "1 change waits for a restart" : count + " changes wait for a restart");
            restartSummary.setText(TextUtils.join(", ", restartChanged.values()));
        } else {
            restartTitle.setText("Restart required");
            restartSummary.setText("Some changes apply after YouTube Music restarts.");
        }
        if (!show && !bannerShown) {
            positionUndoBar();
            return;
        }
        restartBanner.animate().cancel();
        if (show && !bannerShown) {
            restartBanner.setVisibility(View.VISIBLE);
            restartBanner.setAlpha(0f);
            restartBanner.setTranslationY(dp(60));
            restartBanner.animate().alpha(1f).translationY(0f).setDuration(460).setInterpolator(SETTLE).start();
        } else if (show) {
            restartBanner.setAlpha(1f);
            restartBanner.setTranslationY(0f);
            // The count changed: the words blink softly, nothing grows.
            restartTitle.animate().cancel();
            restartTitle.setAlpha(0.35f);
            restartTitle.animate().alpha(1f).setDuration(260).setInterpolator(Motion.EASE).start();
        } else if (bannerShown) {
            restartBanner.animate().alpha(0f).translationY(dp(80)).setDuration(240).setInterpolator(Motion.EASE)
                    .withEndAction(() -> restartBanner.setVisibility(View.GONE)).start();
        }
        bannerShown = show;
        positionUndoBar();
    }

    /** The values now of those of {@code settings} that need a restart, to count a reset's changes. */
    private static Map<Setting, Object> restartValues(List<Setting> settings) {
        Map<Setting, Object> values = new LinkedHashMap<>();
        for (Setting s : settings) if (s.requiresRestart) values.put(s, s.value());
        return values;
    }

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

    // endregion

    // region Undo

    /**
     * The Undo toast: the same floating glass bar as the restart bar, what happened on the left
     * and Undo on a soft pill at the right.
     */
    private View buildUndoBar() {
        Fluid.Palette p = pal();
        Fluid.Glass glass = new Fluid.Glass(activity, p, Fluid.Glass.BAR);
        glass.setSource(pages);
        glass.setPadding(dp(7), dp(7), dp(7), dp(7));
        glass.setClickable(true);
        LinearLayout bar = new LinearLayout(activity);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        glass.addView(bar, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        undoText = Fluid.text(activity, "", 15, p.text, Fluid.MEDIUM);
        undoText.setSingleLine(true);
        undoText.setEllipsize(TextUtils.TruncateAt.END);
        undoText.setPadding(dp(14), 0, 0, 0);
        bar.addView(undoText, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView undo = Fluid.text(activity, "Undo", 15, p.accent, Fluid.BOLD);
        undo.setGravity(Gravity.CENTER);
        undo.setPadding(dp(22), 0, dp(22), 0);
        undo.setBackground(Fluid.pill(0x26FFFFFF));
        undo.setOnClickListener(v -> {
            Runnable action = undoAction;
            hideUndo();
            if (action != null) action.run();
        });
        Fluid.press(undo, 0.96f, 0.96f);
        LinearLayout.LayoutParams undoLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(46));
        undoLp.leftMargin = dp(10);
        bar.addView(undo, undoLp);
        return glass;
    }

    /** Shows {@code message} with an Undo button for four seconds. */
    void showUndo(String message, Runnable undo) {
        undoAction = undo;
        undoText.setText(message);
        root.removeCallbacks(hideUndoLater);
        positionUndoBar();
        undoBar.animate().cancel();
        undoBar.setVisibility(View.VISIBLE);
        undoBar.setAlpha(0f);
        undoBar.setTranslationY(dp(24));
        undoBar.animate().translationY(0f).alpha(1f).setDuration(320).setInterpolator(SETTLE).start();
        root.postDelayed(hideUndoLater, 4000);
    }

    private void hideUndo() {
        root.removeCallbacks(hideUndoLater);
        undoAction = null;
        if (undoBar.getVisibility() != View.VISIBLE) return;
        undoBar.animate().cancel();
        undoBar.animate().translationY(dp(24)).alpha(0f).setDuration(220).setInterpolator(SETTLE)
                .withEndAction(() -> undoBar.setVisibility(View.GONE)).start();
    }

    /** Keeps the Undo bar above the restart banner when both show. */
    private void positionUndoBar() {
        if (undoBar == null) return;
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) undoBar.getLayoutParams();
        int banner = restartBanner.getHeight() > 0 ? restartBanner.getHeight() : dp(64);
        int bottom = bannerShown ? dp(12) + banner + dp(8) : dp(12);
        if (lp.bottomMargin == bottom) return;
        lp.bottomMargin = bottom;
        undoBar.setLayoutParams(lp);
    }

    /**
     * Resets {@code patch} right away, without asking first, and offers to undo it: the values are
     * kept until the Undo bar goes.
     */
    void resetWithUndo(PatchSettings patch) {
        boolean anyChanged = false;
        for (Setting s : patch.settings()) if (s.isChanged()) anyChanged = true;
        if (!anyChanged) {
            // What isn't a setting (the Library's noted filter) still goes, as the reset note says.
            patch.resetExtras();
            Toast.makeText(activity, "Everything here is already at its default.", Toast.LENGTH_SHORT).show();
            return;
        }
        Map<Setting, Object> snapshot = patch.snapshot();
        List<Setting> settings = new ArrayList<>(snapshot.keySet());
        Map<Setting, Object> before = restartValues(settings);
        patch.reset(activity);
        // Counted like any other change: a reset that lands back where a setting started leaves the bar.
        for (Map.Entry<Setting, Object> e : before.entrySet()) trackChange(e.getKey(), e.getValue(), e.getKey().value());
        replaceTop();
        showUndo(patch.title + " reset to defaults", () -> {
            Map<Setting, Object> reset = restartValues(settings);
            patch.restore(snapshot, activity);
            for (Map.Entry<Setting, Object> e : reset.entrySet()) trackChange(e.getKey(), e.getValue(), e.getKey().value());
            replaceTop();
        });
    }

    // endregion

    // region Building blocks

    /** A solid rounded card with a thin light edge, for a group of rows. */
    LinearLayout cardView() {
        LinearLayout cardView = new LinearLayout(activity);
        cardView.setOrientation(LinearLayout.VERTICAL);
        cardView.setBackground(Fluid.card(activity, pal(), 24));
        cardView.setPadding(0, dp(4), 0, dp(4));
        cardView.setClipToOutline(true);
        return cardView;
    }

    /** A small grey heading over a card; a gap when there's no title. */
    View sectionHeader(String title) {
        if (TextUtils.isEmpty(title)) {
            View space = new View(activity);
            space.setLayoutParams(new LinearLayout.LayoutParams(1, dp(16)));
            return space;
        }
        TextView header = Fluid.text(activity, title, 14, pal().sub, Fluid.MEDIUM);
        header.setPadding(dp(16), dp(22), dp(16), dp(10));
        return header;
    }

    /** Small print under a card. */
    TextView footnote(String value) {
        TextView footer = Fluid.text(activity, value, 13, pal().sub, Typeface.DEFAULT);
        footer.setLineSpacing(0, 1.2f);
        footer.setPadding(dp(16), dp(10), dp(16), 0);
        return footer;
    }

    /** The page's big bold title on the left, with a line under it. */
    View bigTitle(String title, String sub) {
        Fluid.Palette p = pal();
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(8), dp(4), dp(8), dp(6));
        TextView name = Fluid.title(activity, title, p);
        name.setTag("bar_anchor");
        box.addView(name);
        if (!TextUtils.isEmpty(sub)) {
            TextView line = Fluid.text(activity, sub, 14, p.sub, Typeface.DEFAULT);
            line.setLineSpacing(0, 1.2f);
            line.setPadding(0, dp(8), 0, 0);
            box.addView(line);
        }
        return box;
    }

    /**
     * A setting's row: its icon (a thin line icon, or a patch's tile), then whatever's added after
     * it: the words and a control at the end.
     */
    LinearLayout settingRow(View lead, int leadDp, int indent) {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(60));
        row.setPadding(dp((leadDp > 22 ? 16 : 20) + indent), dp(8), dp(18), dp(8));
        if (lead != null) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(leadDp), dp(leadDp));
            lp.rightMargin = dp(14);
            row.addView(lead, lp);
        }
        row.setBackground(ripple());
        return row;
    }

    /** A thin line icon in the text color, for a row. */
    ImageView lineIcon(String kind) {
        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(LineIcons.drawable(activity, kind, pal().icon, 22));
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return icon;
    }

    private ImageView chevron() {
        ImageView chev = new ImageView(activity);
        chev.setImageDrawable(PatchIcons.line("chev", 0xFF5A5A64, density, 16, 2.4f));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(16), dp(16));
        lp.leftMargin = dp(10);
        chev.setLayoutParams(lp);
        return chev;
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
    private LinearLayout labels(String title, String summary, boolean singleLineSummary, Setting setting, boolean dot) {
        Fluid.Palette p = pal();
        LinearLayout labels = new LinearLayout(activity);
        labels.setOrientation(LinearLayout.VERTICAL);
        TextView name = setting != null ? new Hug(activity) : new TextView(activity);
        name.setText(title);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        name.setTextColor(p.text);
        name.setTypeface(Fluid.BOLD);
        name.setIncludeFontPadding(false);
        if (setting != null) {
            LinearLayout titleRow = new LinearLayout(activity);
            titleRow.setGravity(Gravity.CENTER_VERTICAL);
            // A long name wraps rather than squeezing the dot and the "?" after it: the row is as
            // wide as its content, and only the name gives way when that's too wide.
            titleRow.addView(name, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            if (dot) titleRow.addView(changedDot(setting));
            if (!TextUtils.isEmpty(setting.help) && !(setting instanceof IntSetting)) {
                titleRow.addView(helpButton(title, setting));
            }
            labels.addView(titleRow, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        } else {
            labels.addView(name);
        }
        if (!TextUtils.isEmpty(summary)) {
            TextView s = Fluid.text(activity, summary, 13, p.sub, Typeface.DEFAULT);
            s.setTag("row_sub");
            s.setLineSpacing(0, 1.15f);
            s.setPadding(0, dp(3), dp(4), 0);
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
    }

    /** A small accent dot after a setting's name while it differs from its default. */
    private View changedDot(Setting setting) {
        View dot = new View(activity);
        dot.setBackground(Fluid.pill(pal().accent));
        dot.setContentDescription("Changed");
        dot.setVisibility(setting.isChanged() ? View.VISIBLE : View.GONE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(7), dp(7));
        lp.leftMargin = dp(7);
        dot.setLayoutParams(lp);
        List<View> list = dots.get(setting.key);
        if (list == null) dots.put(setting.key, list = new ArrayList<>());
        list.add(dot);
        return dot;
    }

    /** Fades the setting's dots in or out as it moves off or back onto its default. */
    void refreshDots(Setting setting) {
        List<View> list = dots.get(setting.key);
        if (list == null) return;
        boolean changed = setting.isChanged();
        for (View dot : list) {
            dot.animate().cancel();
            if (changed) {
                if (dot.getVisibility() == View.VISIBLE && dot.getAlpha() == 1f) continue;
                dot.setVisibility(View.VISIBLE);
                dot.setAlpha(0f);
                dot.animate().alpha(1f).setDuration(200).setInterpolator(SETTLE).start();
            } else if (dot.getVisibility() == View.VISIBLE) {
                dot.animate().alpha(0f).setDuration(160).setInterpolator(SETTLE)
                        .withEndAction(() -> dot.setVisibility(View.GONE)).start();
            }
        }
    }

    /** A thin "?" after a setting's name that opens what it does. */
    private View helpButton(String title, Setting setting) {
        ImageView help = new ImageView(activity);
        help.setImageDrawable(LineIcons.drawable(activity, "help", pal().sub, 18));
        help.setScaleType(ImageView.ScaleType.CENTER);
        help.setContentDescription("What " + title + " does");
        help.setOnClickListener(v -> showHelp(setting));
        help.setBackground(ripple());
        LinearLayout.LayoutParams helpLp = new LinearLayout.LayoutParams(dp(30), dp(30));
        helpLp.leftMargin = dp(2);
        help.setLayoutParams(helpLp);
        return help;
    }

    /** Long pressing a setting's row opens its menu: put just that setting back, or what it does. */
    void attachLongPress(View row, Setting setting) {
        row.setLongClickable(true);
        row.setOnLongClickListener(v -> {
            v.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
            showSettingMenu(setting);
            return true;
        });
    }

    /** A line between rows, from {@code leftDp} in (where the row's words start) to 20 from the right. */
    View dividerView(int leftDp) {
        View line = new View(activity);
        line.setBackgroundColor(pal().div);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Math.max(1, Math.round(density)));
        lp.leftMargin = dp(leftDp);
        lp.rightMargin = dp(20);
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

    private void setEnabled(List<View> views, boolean enabled) {
        for (View view : views) {
            view.animate().alpha(enabled ? 1f : 0.4f).setDuration(180).setInterpolator(SETTLE).start();
            setEnabledRecursive(view, enabled);
        }
    }

    private static void setEnabledRecursive(View view, boolean enabled) {
        view.setEnabled(enabled);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) setEnabledRecursive(group.getChildAt(i), enabled);
        }
    }

    /** The first sentence of a description, for the list. */
    private static String shortDescription(String d) {
        if (TextUtils.isEmpty(d)) return null;
        int end = d.indexOf(". ");
        return end > 0 ? d.substring(0, end + 1) : d;
    }

    int dp(float value) {
        return Math.round(value * density);
    }

    // endregion
}
