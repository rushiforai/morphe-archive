package app.southstar21.extension.instagram.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.InputFilter;
import android.text.format.DateFormat;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import app.southstar21.extension.instagram.compat.Compatibility;

/**
 * Full-screen southstar21 Patches menu.
 * <p>
 * The first page lists every included patch; tapping one slides in that patch's own page
 * with its on/off switch and settings. Built from plain views so it needs no resources or
 * manifest entries.
 */
@SuppressWarnings("deprecation")
public final class SettingsMenu {
    private static final int GREEN = 0xFF34C759;
    private static final int RED = 0xFFFF3B30;
    private static final int ORANGE = 0xFFFF9500;
    private static final int PURPLE = 0xFFAF52DE;
    /** Bug reports' own color, as on their tile. */
    private static final int BUG_RED = 0xFFE5484D;
    private static final long PUSH_MS = 320;

    private final Activity activity;
    private final float density;
    private final boolean dark;
    private final int background, card, textPrimary, textSecondary, textTertiary, divider, pressed;

    private Dialog dialog;
    private FrameLayout root;
    private FrameLayout pages;
    private View restartBanner;
    private TextView restartTitle, restartSummary;
    /** Shown since a reset or a HushGram fix, which can't be undone by switching back. */
    private boolean restartForced;
    /** Each restart setting's value when it was first changed in this menu, by key. */
    private final Map<String, Object> restartOriginal = new HashMap<>();
    /** Restart settings now different from that value: key to the name shown in the banner. */
    private final Map<String, String> restartChanged = new LinkedHashMap<>();
    /** Names for the banner where a setting's own title says too little, e.g. a patch's "Enabled". */
    private final Map<String, String> restartNames = new HashMap<>();
    /** The "changed" dots on screen, by setting key. */
    private final Map<String, List<View>> dots = new HashMap<>();
    private View undoBar, undoDrain;
    private TextView undoText;
    private Runnable undoAction;
    private final Runnable hideUndoLater = this::hideUndo;
    /** What's typed in search, kept so the page comes back with it after opening a result. */
    private String searchQuery = "";
    /** A setting to scroll to and make glow on the next page pushed, after picking it in search. */
    private String pendingReveal;
    /** The icon of the row just tapped, flown into the next page's header. */
    private View sharedIcon;
    /** The system's predictive back callback (API 34+), registered while a page can be popped. */
    private Object backCallback;
    private boolean backRegistered;
    /** The views of the page being dragged back by the predictive back gesture. */
    private View backTop, backBelow;
    /** Open pages, the list at the bottom. */
    private final ArrayDeque<Page> stack = new ArrayDeque<>();
    /** Set while a page slides, so a quick second tap or back press can't mix up the pages. */
    private boolean animating;
    /** Shown in the first page's back button: where the menu was opened from, or null for none. */
    private String rootBackLabel;
    /** Instagram's own views, slid along as the menu slides in or out over them. */
    private final List<View> behind = new ArrayList<>();
    /** Shades Instagram while the menu covers it. */
    private View scrim;
    private boolean closing;

    /** A page and how to rebuild it, so the list can refresh when you come back to it. */
    private interface Page {
        View build();
    }

    /**
     * A page that slides back in as it was left and is built again once it's still, for pages
     * that are heavy to build and draw: Community's, whose bar previews would otherwise all
     * draw their glass again right as the page slides in.
     */
    private interface LatePage extends Page {
    }

    public static void show(Activity activity) {
        show(activity, null);
    }

    /**
     * Opens the menu from the profile page's button: it grows out of {@code source} the way an
     * app opens from its icon on iOS, while the profile zooms in a little behind it.
     */
    public static void show(Activity activity, View source) {
        show(activity, source, "Profile");
    }

    /** As {@link #show(Activity, View)}, with {@code backLabel} naming the screen it goes back to. */
    static void show(Activity activity, View source, String backLabel) {
        Settings.init(activity);
        SettingsMenu menu = new SettingsMenu(activity);
        menu.rootBackLabel = backLabel;
        if (source != null && source.isAttachedToWindow()) {
            int[] at = new int[2];
            source.getLocationOnScreen(at);
            // A rounded square, about the size of an app icon, centered on the button.
            float side = Math.min(source.getHeight(), 44 * menu.density);
            float cx = at[0] + source.getWidth() / 2f, cy = at[1] + source.getHeight() / 2f;
            menu.origin = new android.graphics.RectF(cx - side / 2, cy - side / 2, cx + side / 2, cy + side / 2);
        }
        menu.open(false);
    }

    /** Opens the menu on the changelog, with the patch list behind it. */
    public static void showChangelog(Activity activity) {
        Settings.init(activity);
        SettingsMenu menu = new SettingsMenu(activity);
        menu.startOnChangelog = true;
        menu.open(false);
    }

    private boolean startOnChangelog;

    /** Opens the menu on {@code patch}'s page, with the patch list behind it. */
    public static void showPatch(Activity activity, PatchSettings patch) {
        Settings.init(activity);
        SettingsMenu menu = new SettingsMenu(activity);
        menu.startOnPatch = patch;
        menu.open(false);
    }

    private PatchSettings startOnPatch;

    /** Opens the menu on the Compatibility page, with the patch list behind it. */
    public static void showCompatibility(Activity activity) {
        Settings.init(activity);
        new SettingsMenu(activity).open(true);
    }

    private SettingsMenu(Activity activity) {
        this.activity = activity;
        this.density = activity.getResources().getDisplayMetrics().density;
        int mode = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        this.dark = mode == Configuration.UI_MODE_NIGHT_YES;
        background = dark ? Color.BLACK : 0xFFF2F2F7;
        card = dark ? 0xFF1C1C1E : Color.WHITE;
        textPrimary = dark ? 0xFFF5F5F5 : Color.BLACK;
        textSecondary = dark ? 0xFF98989F : 0xFF6C6C70;
        textTertiary = dark ? 0xFF636366 : 0xFFAEAEB2;
        divider = dark ? 0xFF38383A : 0xFFE5E5EA;
        pressed = dark ? 0x33FFFFFF : 0x1A000000;
    }

    /**
     * Takes a picture of Instagram first, so the zoom behind the menu moves a picture: zooming
     * Instagram itself makes it draw its whole screen, glass bar and all, on every frame.
     */
    private void open(boolean compatibility) {
        Window app = activity.getWindow();
        View decor = app != null ? app.getDecorView() : null;
        if (android.os.Build.VERSION.SDK_INT >= 26 && decor != null && decor.getWidth() > 0 && decor.getHeight() > 0) {
            try {
                android.graphics.Bitmap shot = android.graphics.Bitmap.createBitmap(decor.getWidth(), decor.getHeight(),
                        android.graphics.Bitmap.Config.ARGB_8888);
                android.view.PixelCopy.request(app, shot,
                        result -> open(compatibility, result == android.view.PixelCopy.SUCCESS ? shot : null),
                        new android.os.Handler(android.os.Looper.getMainLooper()));
                return;
            } catch (Throwable ignored) {
            }
        }
        open(compatibility, null);
    }

    /** The picture of Instagram behind the menu, zoomed in its place; null when there's none. */
    private ImageView backdrop;

    private void open(boolean compatibility, android.graphics.Bitmap shot) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        dialog = new Dialog(activity, dark
                ? android.R.style.Theme_DeviceDefault_NoActionBar
                : android.R.style.Theme_DeviceDefault_Light_NoActionBar) {
            @Override
            public void onBackPressed() {
                if (!pop()) close();
            }
        };
        // The menu's window is see-through: the menu slides in over Instagram, which slides a
        // little to the left under a shade, like a pushed page on iOS.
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
            wakeBar();
            // However the menu went away, Instagram goes back where it was.
            for (View view : behind) {
                view.setScaleX(1f);
                view.setScaleY(1f);
            }
        });
        // However the menu's window goes (also torn down with its activity, when the theme or the
        // font size changes, which never dismisses the dialog), Instagram's bar goes on.
        root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                wakeBar();
            }
        });
        push(this::buildPatchList, false);
        if (compatibility) push(this::buildCompatibilityPage, false);
        if (startOnChangelog) push(this::buildChangelogPage, false);
        if (startOnPatch != null) {
            PatchSettings patch = startOnPatch;
            push(() -> buildPatchPage(patch), false);
        }
        root.setAlpha(0f);
        // Recreated under it (a new system theme): the menu goes with its activity, not leaked.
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
                // Not if it's already closing (back pressed this soon): opening would cancel the
                // close and leave the menu open with back doing nothing.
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
    /** Where the menu grows from, in the shell, worked out each frame of the animation. */
    private final android.graphics.RectF from = new android.graphics.RectF();
    private float frameRadius;

    /** How far the menu has slid in: 0 off to the right, 1 covering Instagram. */
    private float openProgress;
    private android.animation.ValueAnimator openAnimator;

    private static float lerp(float a, float b, float f) {
        return a + (b - a) * f;
    }

    /**
     * Places the menu {@code f} of the way from its icon (0) to full screen (1): a rounded card
     * whose frame morphs from the icon's square to the screen, the menu scaled to its width inside.
     */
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

        // Instagram zooms in toward the icon and dims, like the home screen behind an opening app.
        float zoom = 1f + 0.08f * Math.max(0f, Math.min(1.1f, f));
        if (!pivotsSet) {
            pivotsSet = true;
            float px = origin != null ? origin.centerX() : width / 2, py = origin != null ? origin.centerY() : height / 2;
            if (backdrop != null) {
                // The picture sits where Instagram is on screen, which the menu's window may not.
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
        scrim.setAlpha((dark ? 0.5f : 0.25f) * Math.max(0f, Math.min(1f, f)));
    }

    /**
     * Retakes the picture of Instagram, which may have changed under the menu (a new bar style),
     * then runs {@code then}. Instagram's own window is copied, so the menu isn't in it.
     */
    private void refreshBackdrop(Runnable then) {
        // Instagram is about to show again: its bar catches up first.
        boolean stale = barPaused && app.southstar21.extension.instagram.liquidglass.LiquidGlassNavBarPatch.barDrewWhilePaused();
        unsettle();
        Window app = activity.getWindow();
        android.graphics.drawable.Drawable old = backdrop != null ? backdrop.getDrawable() : null;
        if (old == null || app == null || android.os.Build.VERSION.SDK_INT < 26) {
            if (then != null) then.run();
            return;
        }
        View decor = app.getDecorView();
        if (stale) {
            // Instagram drew while its bar was paused, so its last frame has old glass in it:
            // copy the frame it draws now, with the bar caught up.
            boolean[] done = {false};
            Runnable copy = () -> {
                if (done[0]) return;
                done[0] = true;
                copyBackdrop(app, decor, then);
            };
            if (android.os.Build.VERSION.SDK_INT >= 29) {
                decor.getViewTreeObserver().registerFrameCommitCallback(() -> decor.post(copy));
            }
            decor.postDelayed(copy, 120);
            return;
        }
        copyBackdrop(app, decor, then);
    }

    private void copyBackdrop(Window app, View decor, Runnable then) {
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

    /** Instagram's bar is paused while the settled menu covers it (see {@link #settled}). */
    private boolean barPaused;

    /**
     * The menu is open and covers Instagram completely: the picture of Instagram and the shade
     * behind it aren't drawn under every frame of the menu, and Instagram's bar stops redrawing.
     * {@link #unsettle} brings them back before anything of Instagram shows again.
     */
    private void settled() {
        if (closing || openProgress < 1f || dialog == null || !dialog.isShowing() || !root.isAttachedToWindow()) return;
        if (backdrop != null) backdrop.setVisibility(View.GONE);
        scrim.setVisibility(View.GONE);
        if (!barPaused) {
            barPaused = true;
            app.southstar21.extension.instagram.liquidglass.LiquidGlassNavBarPatch.pauseBar(root, true);
        }
    }

    private void unsettle() {
        if (backdrop != null && backdrop.getVisibility() != View.VISIBLE) backdrop.setVisibility(View.VISIBLE);
        if (scrim != null && scrim.getVisibility() != View.VISIBLE) scrim.setVisibility(View.VISIBLE);
        wakeBar();
    }

    private void wakeBar() {
        if (!barPaused) return;
        barPaused = false;
        app.southstar21.extension.instagram.liquidglass.LiquidGlassNavBarPatch.pauseBar(root, false);
    }

    /** Slides the menu away to the right, Instagram coming back with it, then closes it. */
    private void close() {
        closeThen(null);
    }

    /** {@link #close}, then runs {@code then} once the menu is gone (or right away if it's going already). */
    private void closeThen(Runnable then) {
        if (closing) {
            if (then != null) root.postDelayed(then, 460);
            return;
        }
        closing = true;
        updateBackCallback();
        hideKeyboard(root);
        long duration = Math.max(200, Math.round(440 * Math.min(1f, openProgress)));
        refreshBackdrop(() -> animateOpen(0f, duration, () -> {
            if (dialog.isShowing()) dialog.dismiss();
            if (then != null) then.run();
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
        lp.setMargins(dp(12), 0, dp(12), dp(12));
        root.addView(restartBanner, lp);
        restartBanner.setVisibility(View.GONE);

        undoBar = buildUndoBar();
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

    // region Navigation

    private void push(Page page, boolean animate) {
        View from = sharedIcon;
        sharedIcon = null;
        if (animating) return;
        View previous = pages.getChildCount() > 0 ? pages.getChildAt(pages.getChildCount() - 1) : null;
        boolean keep = stack.peek() instanceof LatePage;
        View view = page.build();
        stack.push(page);
        pages.addView(view);
        updateBackCallback();
        String reveal = pendingReveal;
        pendingReveal = null;
        if (reveal != null) view.postDelayed(() -> revealSetting(view, reveal), animate ? PUSH_MS : 60);
        if (!animate || previous == null) return;
        if (from != null) flyIconAfterLayout(view, from, view.findViewWithTag("shared_icon"));

        float width = pages.getWidth() > 0 ? pages.getWidth() : activity.getResources().getDisplayMetrics().widthPixels;
        view.setTranslationX(width);
        view.setElevation(dp(2));
        animating = true;
        view.animate().translationX(0f).setDuration(PUSH_MS).setInterpolator(ease())
                .withEndAction(() -> animating = false).start();
        previous.animate().translationX(-width * 0.3f).alpha(0.6f).setDuration(PUSH_MS).setInterpolator(ease())
                .withEndAction(() -> stash(previous, keep)).start();
    }

    /** @return false if already on the first page. */
    private boolean pop() {
        if (animating) return true;
        if (stack.size() <= 1 || pages.getChildCount() < 2) return false;
        stack.pop();
        animating = true;
        View top = pages.getChildAt(pages.getChildCount() - 1);
        View below = pages.getChildAt(pages.getChildCount() - 2);
        leave(top);

        Page under = stack.peek();
        boolean late = under instanceof LatePage;
        View fresh;
        if (late) {
            // As it was left; built again once it's in place, below.
            fresh = below;
            unstash(fresh);
        } else {
            // Rebuild the page underneath so it shows what changed (e.g. a patch's On/Off).
            int index = pages.indexOfChild(below);
            fresh = under.build();
            fresh.setTranslationX(below.getTranslationX());
            fresh.setAlpha(below.getAlpha());
            fresh.setVisibility(View.VISIBLE);
            pages.removeView(below);
            pages.addView(fresh, index);
            restoreScroll(below, fresh);
        }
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
                    if (row != null) flyIcon(header, 0f, row, fresh);
                    return true;
                }
            });
        }

        float width = pages.getWidth();
        fresh.animate().translationX(0f).alpha(1f).setDuration(PUSH_MS).setInterpolator(ease()).start();
        top.animate().translationX(width).scaleX(Math.min(1f, top.getScaleX())).setDuration(PUSH_MS).setInterpolator(ease())
                .withEndAction(() -> {
                    pages.removeView(top);
                    animating = false;
                    // A frame later, so the last frame of the slide isn't held up by it.
                    if (late) pages.post(() -> rebuild(under, fresh));
                }).start();
        return true;
    }

    /**
     * Hides a page under the one on top. A {@link LatePage} only moves off screen: hidden, it would
     * drop out of what's drawn, and Android would let go of its drawing, so it would all be drawn
     * again (the bar previews' glass too) as it slides back.
     */
    private void stash(View page, boolean keep) {
        if (!keep) {
            page.setVisibility(View.INVISIBLE);
            return;
        }
        page.setTranslationX(-Math.max(pages.getWidth(), page.getWidth()));
        page.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
    }

    /** Shows a page put away by {@link #stash}, where a page under the top one sits. */
    private void unstash(View page) {
        page.setVisibility(View.VISIBLE);
        page.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
        float under = -pages.getWidth() * 0.3f;
        if (page.getTranslationX() < under) page.setTranslationX(under);
    }

    /**
     * A page on its way out (slid or dragged away) is drawn once and then only moved: its live
     * bar previews hold still, and it's kept as a picture while it slides.
     */
    private void leave(View page) {
        app.southstar21.extension.instagram.liquidglass.Builds.hold(page, true);
        page.setLayerType(View.LAYER_TYPE_HARDWARE, null);
    }

    /** Undoes {@link #leave}: the page stayed after all. */
    private void stay(View page) {
        page.setLayerType(View.LAYER_TYPE_NONE, null);
        app.southstar21.extension.instagram.liquidglass.Builds.hold(page, false);
    }

    /** Whether the page under the top one is a {@link LatePage}. */
    private boolean lateUnder() {
        java.util.Iterator<Page> it = stack.iterator();
        if (!it.hasNext()) return false;
        it.next();
        return it.hasNext() && it.next() instanceof LatePage;
    }

    /** Builds {@code page} again in place of {@code view}, if they're still the page on top. */
    private void rebuild(Page page, View view) {
        if (stack.isEmpty() || stack.peek() != page || pages.getChildCount() == 0
                || pages.getChildAt(pages.getChildCount() - 1) != view) return;
        if (animating || backTop != null) {
            // Not while it's being dragged or slid: once it's still again.
            pages.postDelayed(() -> rebuild(page, view), PUSH_MS);
            return;
        }
        refreshTop();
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
        // A page with a pinned preview keeps its scroll in a column.
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (!(child instanceof ViewGroup)) continue;
            ViewGroup inner = (ViewGroup) child;
            for (int j = 0; j < inner.getChildCount(); j++) {
                if (inner.getChildAt(j) instanceof ScrollView) return (ScrollView) inner.getChildAt(j);
            }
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
                flyIcon(from, 0f, to, page);
                return true;
            }
        });
    }

    /**
     * Flies a copy of the icon {@code from} to where {@code to} will be once {@code toPage} has
     * slid back into place, hiding both meanwhile so only the copy moves. The target is looked up
     * on every frame, so a page scrolled during the flight still gets the icon landing on its row.
     */
    private void flyIcon(View from, float fromShiftX, View to, View toPage) {
        if (!(from instanceof ImageView) || root == null || from.getWidth() == 0 || to.getWidth() == 0) return;
        int[] rootAt = new int[2], fromAt = new int[2], toAt = new int[2];
        root.getLocationInWindow(rootAt);
        from.getLocationInWindow(fromAt);
        to.getLocationInWindow(toAt);
        float fx = fromAt[0] - rootAt[0] - fromShiftX, fy = fromAt[1] - rootAt[1];
        float tx = toAt[0] - rootAt[0] - toPage.getTranslationX(), ty = toAt[1] - rootAt[1];
        if (ty < -to.getHeight() || ty > root.getHeight()) return;

        ImageView copy = new ImageView(activity);
        copy.setImageDrawable(((ImageView) from).getDrawable().getConstantState() != null
                ? ((ImageView) from).getDrawable().getConstantState().newDrawable() : ((ImageView) from).getDrawable());
        root.addView(copy, new FrameLayout.LayoutParams(from.getWidth(), from.getHeight()));
        copy.setPivotX(0f);
        copy.setPivotY(0f);
        copy.setX(fx);
        copy.setY(fy);
        copy.setElevation(dp(8));
        from.setAlpha(0f);
        to.setAlpha(0f);
        float scale = to.getWidth() / (float) from.getWidth();
        android.animation.ValueAnimator flight = android.animation.ValueAnimator.ofFloat(0f, 1f);
        flight.setDuration(440);
        flight.setInterpolator(SETTLE);
        float[] target = {tx, ty};
        flight.addUpdateListener(a -> {
            // Where the row is now: it moves if its page is scrolled mid-flight.
            if (to.isAttachedToWindow()) {
                root.getLocationInWindow(rootAt);
                to.getLocationInWindow(toAt);
                target[0] = toAt[0] - rootAt[0] - toPage.getTranslationX();
                target[1] = toAt[1] - rootAt[1];
            }
            float f = (float) a.getAnimatedValue();
            copy.setX(fx + (target[0] - fx) * f);
            copy.setY(fy + (target[1] - fy) * f);
            copy.setScaleX(1f + (scale - 1f) * f);
            copy.setScaleY(1f + (scale - 1f) * f);
        });
        flight.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                to.setAlpha(1f);
                from.setAlpha(1f);
                root.removeView(copy);
            }
        });
        flight.start();
    }

    /**
     * Lets the system's predictive back gesture drag the top page (Android 14+): it shrinks into a
     * card that follows the finger, with the page underneath sliding in behind it.
     */
    private void updateBackCallback() {
        if (android.os.Build.VERSION.SDK_INT < 34 || dialog == null) return;
        // On the first page the gesture drags the whole menu off, back to Instagram.
        boolean want = !closing;
        if (want == backRegistered) return;
        android.window.OnBackInvokedDispatcher dispatcher = dialog.getOnBackInvokedDispatcher();
        if (backCallback == null) backCallback = new android.window.OnBackAnimationCallback() {
            boolean closeDrag;

            @Override
            public void onBackStarted(android.window.BackEvent event) {
                closeDrag = stack.size() <= 1 && !animating;
                if (closeDrag) refreshBackdrop(null);
                if (closeDrag) {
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
        backTop = pages.getChildAt(pages.getChildCount() - 1);
        backBelow = pages.getChildAt(pages.getChildCount() - 2);
        unstash(backBelow);
        leave(backTop);
        backTop.setClipToOutline(true);
    }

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
        stay(top);
        float width = pages.getWidth();
        top.animate().scaleX(1f).scaleY(1f).translationX(0f).setDuration(220).setInterpolator(ease())
                .withEndAction(() -> {
                    top.setClipToOutline(false);
                    top.setOutlineProvider(android.view.ViewOutlineProvider.BACKGROUND);
                }).start();
        below.animate().translationX(-width * 0.3f).alpha(0.6f).setDuration(220).setInterpolator(ease())
                .withEndAction(() -> stash(below, lateUnder())).start();
    }

    /** The kit's colors for this theme, made once. */
    private Fluid.Palette palette;

    private Fluid.Palette pal() {
        if (palette == null) palette = new Fluid.Palette(dark);
        return palette;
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
     * With a pinned view (a live preview) there's no glass: the content scrolls under the preview.
     */
    private final class Shell extends FrameLayout {
        final ScrollView scroll;
        final Fluid.Glass band;
        final FrameLayout bar;
        final View spacer;
        final int extraDp;

        Shell(ScrollView scroll, Fluid.Glass band, FrameLayout bar, View spacer, int extraDp) {
            super(activity);
            this.scroll = scroll;
            this.band = band;
            this.bar = bar;
            this.spacer = spacer;
            this.extraDp = extraDp;
        }

        void setTopInset(int t) {
            ((FrameLayout.LayoutParams) bar.getLayoutParams()).topMargin = t + dp(4);
            if (band != null) band.getLayoutParams().height = t + dp(BAR_DP + 28 + extraDp);
            if (spacer != null) spacer.getLayoutParams().height = t + dp(BAR_DP + extraDp);
            else scroll.setPadding(0, t + dp(BAR_DP + extraDp), 0, 0);
            requestLayout();
        }
    }

    /**
     * A round button for the top of a page, on its glass band: a see-through fill with a bright
     * edge, and a thin line icon ({@link PatchIcons#line}) such as "back", "close", "help" or "search".
     */
    private View topButton(String kind, String description, Runnable action) {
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
    private static void dipOnPress(View touched, View target, float scale) {
        touched.setOnTouchListener((v, e) -> {
            int action = e.getActionMasked();
            if (action == android.view.MotionEvent.ACTION_DOWN) {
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
    private View shell(String backLabel, boolean close, String barTitle, LinearLayout content, View pinned,
                       View barField, View... actions) {
        Fluid.Palette p = pal();
        int extra = barField != null ? 12 : 0;

        ScrollView scroll = new ScrollView(activity);
        scroll.setClipToPadding(false);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        scroll.addView(content);

        FrameLayout bar = new FrameLayout(activity);
        bar.setPadding(dp(14), 0, dp(14), 0);
        Shell page;
        if (pinned == null) {
            Fluid.Glass band = new Fluid.Glass(activity, p, Fluid.Glass.BAND);
            band.setSource(scroll);
            page = new Shell(scroll, band, bar, null, extra);
            page.addView(scroll, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            page.addView(band, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(BAR_DP + 28),
                    Gravity.TOP));
        } else {
            LinearLayout column = new LinearLayout(activity);
            column.setOrientation(LinearLayout.VERTICAL);
            View spacer = new View(activity);
            column.addView(spacer, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(BAR_DP)));
            LinearLayout.LayoutParams pinnedLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            pinnedLp.setMargins(dp(16), 0, dp(16), dp(4));
            column.addView(pinned, pinnedLp);
            column.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            page = new Shell(scroll, null, bar, spacer, extra);
            page.addView(column, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
        }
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

    // Home: everything under the logo.

    /**
     * The first page under its logo: the version, search, Community, the patches with their
     * colored icons, then Compatibility, App and Updates.
     */
    private void buildHome(LinearLayout list, float logoUnit) {
        Fluid.Palette p = pal();
        TextView subtitle = Fluid.text(activity, "southstar21 Patches for Instagram", 14, p.sub, Typeface.DEFAULT);
        subtitle.setTag("bar_anchor");
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(dp(4), Math.max(0, dp(8) - Math.round(Logo.PAD_BOTTOM * logoUnit)), dp(4), 0);
        list.addView(subtitle, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        String version = app.southstar21.extension.instagram.BuildConfig.PATCHES_VERSION;
        TextView versionLine = Fluid.text(activity, version.startsWith("v") ? version : "v" + version, 12, p.sub,
                Typeface.DEFAULT);
        versionLine.setGravity(Gravity.CENTER);
        versionLine.setPadding(dp(4), dp(6), dp(4), dp(2));
        list.addView(versionLine, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        int searchable = searchIndex().size();
        if (searchable > 0) {
            View search = searchPill("Search " + searchable + " settings");
            LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
            searchLp.topMargin = dp(14);
            list.addView(search, searchLp);
        }

        // Community first, above the patches.
        list.addView(homeHeading("Community"));
        LinearLayout community = homeCard();
        community.addView(homeRow(PatchIcons.tile(Icons.Glyph.COMMUNITY, PURPLE, density, 34), true, "Community",
                true, app.southstar21.extension.instagram.community.CommunityPatch.isIncluded()
                        ? "Glass themes from other people" : "Glass themes from other people. Needs its patch.",
                null, p.text, true, this::openCommunity));
        community.addView(homeDivider(true));
        community.addView(homeRow(PatchIcons.tile(Icons.Glyph.BUG, BUG_RED, density, 34), true, "Report a bug",
                true, app.southstar21.extension.instagram.community.Community.canReport()
                        ? "No account needed. You can follow it here once it's on GitHub."
                        : "Opens an issue form on GitHub", null, p.text, true, this::openBugReports));
        list.addView(community);

        List<PatchSettings> patches = Settings.includedPatches();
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
            for (PatchSettings patch : patches) if (patch.enabled.get()) on++;
            list.addView(homeHeading("Installed patches"));
            LinearLayout patchCard = homeCard();
            for (int i = 0; i < patches.size(); i++) {
                PatchSettings patch = patches.get(i);
                if (i > 0) patchCard.addView(homeDivider(true));
                patchCard.addView(homeRow(PatchIcons.tile(patch, density, 34), true, patch.title, patch.beta,
                        shortDescription(patch), patch.enabled.get() ? "On" : "Off", p.text, true, () -> {
                            if (patch.studioIsPage) openStudio(patch, null);
                            else push(() -> buildPatchPage(patch), true);
                        }));
            }
            list.addView(patchCard);
            list.addView(homeFootnote(on + " of " + patches.size() + (patches.size() == 1 ? " patch" : " patches")
                    + " on. Patches not selected in Morphe Manager aren't listed."));
        }

        list.addView(homeHeading("Compatibility"));
        LinearLayout compat = homeCard();
        compat.addView(homeCompatibilityRow());
        list.addView(compat);

        list.addView(homeHeading("App"));
        LinearLayout app = homeCard();
        app.addView(homeRow(PatchIcons.line("restart", p.icon, density, 22), false, "Restart Instagram", null, null,
                p.text, false, () -> RestartSplash.restart(activity)));
        if (!patches.isEmpty()) {
            int red = p.danger;
            app.addView(homeDivider(false));
            app.addView(homeRow(PatchIcons.line("reset", red, density, 22), false, "Reset all settings", null, null,
                    red, false, () -> confirm(
                            "Reset all settings?",
                            "Every patch goes back to its defaults, switched on or off as it comes.",
                            "Reset", () -> {
                                for (PatchSettings patch : patches) patch.reset();
                                markRestartNeeded();
                                replaceTop();
                            })));
        }
        list.addView(app);

        // Last: what's new after updates, and every change so far.
        list.addView(homeHeading("Updates"));
        LinearLayout updates = homeCard();
        updates.addView(switchRow(WhatsNew.SHOW, WhatsNew.SHOW.title, WhatsNew.SHOW.summary, null));
        updates.addView(homeDivider(false));
        String installed = Changelog.installed();
        updates.addView(homeRow(PatchIcons.line("news", p.icon, density, 22), false, "Changelog", null,
                installed.startsWith("v") ? installed : "v" + installed, p.text, true,
                () -> push(this::buildChangelogPage, true)));
        list.addView(updates);
    }

    /** The HushGram row: a shield while nothing clashes, a warning and the count when something does. */
    private View homeCompatibilityRow() {
        Fluid.Palette p = pal();
        List<Compatibility.Clash> clashes = Compatibility.active();
        String summary;
        if (!Compatibility.hushGramInstalled()) summary = "Not installed. Nothing clashes.";
        else if (Compatibility.hushGramPaused()) summary = "Paused. Nothing clashes.";
        else if (clashes.isEmpty()) summary = "No clashes";
        else summary = clashes.size() == 1 ? "1 of its settings clashes. Tap to see which."
                    : clashes.size() + " of its settings clash. Tap to see which.";
        boolean ok = clashes.isEmpty();
        int warn = dark ? 0xFFFB923C : 0xFFC2410C;
        View row = homeRow(PatchIcons.line(ok ? "shield" : "warning", ok ? p.icon : warn, density, 22), false,
                "HushGram", summary, ok ? null : String.valueOf(clashes.size()), p.text, true,
                () -> push(this::buildCompatibilityPage, true));
        return row;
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

    /** A flat highlight while a row is held, fading out after. */
    private android.graphics.drawable.Drawable rowHighlight() {
        android.graphics.drawable.StateListDrawable highlight = new android.graphics.drawable.StateListDrawable();
        highlight.addState(new int[]{android.R.attr.state_pressed}, new ColorDrawable(dark ? 0x14FFFFFF : 0x1A78788C));
        highlight.addState(new int[]{}, new ColorDrawable(Color.TRANSPARENT));
        highlight.setExitFadeDuration(200);
        return highlight;
    }

    /**
     * A row of the home: a patch's colored tile (or a thin line icon), its name and a line under it,
     * a value and a chevron. Its icon flies into the page it opens.
     */
    private View homeRow(android.graphics.drawable.Drawable iconDrawable, boolean tile, String title, String sub,
                         String value, int titleColor, boolean chevron, Runnable onClick) {
        return homeRow(iconDrawable, tile, title, false, sub, value, titleColor, chevron, onClick);
    }

    /** A home row, with a "Beta" badge after its name when {@code beta}. */
    private View homeRow(android.graphics.drawable.Drawable iconDrawable, boolean tile, String title, boolean beta,
                         String sub, String value, int titleColor, boolean chevron, Runnable onClick) {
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
        words.addView(beta ? withBetaBadge(name) : name);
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
        if (chevron) {
            ImageView chev = new ImageView(activity);
            chev.setImageDrawable(PatchIcons.line("chev", dark ? 0xFF5A5A64 : p.off, density, 16, 2.4f));
            LinearLayout.LayoutParams chevLp = new LinearLayout.LayoutParams(dp(16), dp(16));
            chevLp.leftMargin = dp(10);
            row.addView(chev, chevLp);
        }

        row.setBackground(rowHighlight());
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

    // region Pages

    private View buildPatchList() {
        LinearLayout list = pageList();

        // southstar21.dev logo, centered, the glass one from the README for this theme. Its view
        // is taller than the 26dp lettering, to leave room for the shadow.
        ImageView logo = new ImageView(activity);
        logo.setImageDrawable(new Logo(dark));
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        logo.setContentDescription("southstar21.dev");
        // Holding the logo replays the first-launch welcome.
        logo.setOnLongClickListener(v -> {
            v.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
            WhatsNew.showWelcome(activity, dialog != null ? dialog.getWindow() : activity.getWindow(), this::closeThen);
            return true;
        });
        float logoUnit = dp(26) / Logo.HEIGHT;
        LinearLayout.LayoutParams logoParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Math.round((Logo.HEIGHT + Logo.PAD_TOP + Logo.PAD_BOTTOM) * logoUnit));
        logoParams.setMargins(dp(12), Math.max(0, dp(8) - Math.round(Logo.PAD_TOP * logoUnit)), dp(12), 0);
        list.addView(logo, logoParams);
        buildHome(list, logoUnit);
        return shell(rootBackLabel, true, "Patches", list, null, null,
                topButton("help", "About these patches", () -> WhatsNew.showWelcome(activity,
                        dialog != null ? dialog.getWindow() : activity.getWindow(), this::closeThen)));
    }

    /** Community themes' pages, made the first time Community is opened. */
    private app.southstar21.extension.instagram.community.Pages communityPages;

    private void openCommunity() {
        if (!app.southstar21.extension.instagram.community.CommunityPatch.isIncluded()) {
            push(this::buildCommunityPage, true);
            return;
        }
        communityPages().open();
    }

    /** Report a bug: Community's bug pages, or GitHub's own form without the Community patch. */
    private void openBugReports() {
        if (!app.southstar21.extension.instagram.community.Community.canReport()) {
            app.southstar21.extension.instagram.community.Community.openNewIssue(activity);
            return;
        }
        communityPages().openBugs();
    }

    /** A new bug report about {@code patch}, from the foot of its page. */
    private void reportBug(PatchSettings patch) {
        if (!app.southstar21.extension.instagram.community.Community.canReport()) {
            app.southstar21.extension.instagram.community.Community.openNewIssue(activity);
            return;
        }
        communityPages().reportBug(patch.title);
    }

    private app.southstar21.extension.instagram.community.Pages communityPages() {
        if (communityPages == null) {
            communityPages = app.southstar21.extension.instagram.community.Community.pages(activity,
                    new app.southstar21.extension.instagram.community.Host() {
                        @Override
                        public void push(PageBuilder page) {
                            SettingsMenu.this.push((LatePage) page::build, true);
                        }

                        @Override
                        public void back() {
                            pop();
                        }

                        @Override
                        public void refresh() {
                            refreshTop();
                        }

                        @Override
                        public View frame(String backLabel, String title, LinearLayout content) {
                            return page(backLabel, title, content, null);
                        }

                        @Override
                        public LinearLayout list() {
                            return pageList();
                        }
                    });
        }
        return communityPages;
    }

    /** Builds the page on top again in place, scrolled where it was. */
    private void refreshTop() {
        if (animating || stack.isEmpty() || pages.getChildCount() == 0) return;
        View old = pages.getChildAt(pages.getChildCount() - 1);
        View fresh = stack.peek().build();
        int index = pages.indexOfChild(old);
        pages.removeView(old);
        pages.addView(fresh, index);
        restoreScroll(old, fresh);
    }

    /** Without the Community patch: what it is, and how to get it. */
    private View buildCommunityPage() {
        return app.southstar21.extension.instagram.community.Community.unavailablePage(activity, () -> {
            if (!pop()) close();
        });
    }

    /** Every version's changes for Instagram, newest first, one card each. */
    private View buildChangelogPage() {
        Fluid.Palette p = pal();
        LinearLayout list = pageList();
        list.addView(bigTitle("Changelog", "Instagram changes only"));

        // Pre-releases or releases: opens on the kind that's installed.
        List<Changelog.Version> all = Changelog.all();
        int pre = 0;
        for (Changelog.Version v : all) if (v.name.contains("-")) pre++;
        boolean anyPre = pre > 0, anyRelease = pre < all.size();
        LinearLayout cards = new LinearLayout(activity);
        cards.setOrientation(LinearLayout.VERTICAL);
        int[] shown = {Changelog.installed() != null && Changelog.installed().contains("-") || !anyRelease ? 0 : 1};
        Runnable fill = () -> {
            cards.removeAllViews();
            for (Changelog.Version version : all) {
                if (anyPre && anyRelease && version.name.contains("-") != (shown[0] == 0)) continue;
                LinearLayout.LayoutParams cardLp = matchWrap();
                cardLp.topMargin = dp(12);
                cards.addView(WhatsNew.releaseCard(activity, p, version), cardLp);
            }
        };
        if (anyPre && anyRelease) {
            Fluid.Segmented kinds = new Fluid.Segmented(activity, p, new String[]{"Pre-releases", "Releases"},
                    shown[0], 40, 14);
            kinds.setListener(index -> {
                shown[0] = index;
                // The page keeps its height while the cards change, so it doesn't jump.
                cards.setMinimumHeight(cards.getHeight());
                fill.run();
                cards.post(() -> cards.setMinimumHeight(0));
            });
            LinearLayout.LayoutParams kindsLp = matchWrap();
            kindsLp.topMargin = dp(12);
            list.addView(kinds, kindsLp);
        }
        fill.run();
        list.addView(cards, matchWrap());
        list.addView(sectionFooter("Other apps' changes and the links to commits and issues are left out."));
        return page("Patches", "Changelog", list, null);
    }

    /** Which HushGram settings break these patches, and where in HushGram to turn them off. */
    private View buildCompatibilityPage() {
        LinearLayout list = pageList();
        boolean installed = Compatibility.hushGramInstalled();
        List<Compatibility.Clash> clashes = Compatibility.active();
        boolean ok = clashes.isEmpty();

        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setGravity(Gravity.CENTER_HORIZONTAL);
        header.setPadding(dp(16), dp(8), dp(16), dp(8));
        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(Icons.tile(ok ? Icons.Glyph.CHECK : Icons.Glyph.WARNING, ok ? GREEN : ORANGE, density));
        header.addView(icon, new LinearLayout.LayoutParams(dp(64), dp(64)));
        TextView name = text("HushGram", 24, textPrimary, true);
        name.setTag("bar_anchor");
        name.setGravity(Gravity.CENTER);
        name.setPadding(0, dp(12), 0, 0);
        header.addView(name);
        TextView about = text("Some HushGram settings break these patches when both are on. This page "
                + "lists the ones you have on and turns them off for you.", 15, textSecondary, false);
        about.setGravity(Gravity.CENTER);
        about.setPadding(0, dp(6), 0, 0);
        header.addView(about);
        list.addView(header);

        if (!installed) {
            list.addView(sectionHeader(null));
            LinearLayout card = cardView();
            card.addView(statusRow(Icons.Glyph.CHECK, GREEN, "You're good",
                    "HushGram isn't installed, so nothing clashes."));
            list.addView(card);
            list.addView(sectionFooter("If you also patch Instagram with HushGram, the settings of it that "
                    + "clash with these patches show up here."));
            return tagged(page("Patches", "HushGram", list, null), "HushGram", icon);
        }

        if (Compatibility.hushGramPaused()) {
            list.addView(sectionHeader(null));
            LinearLayout card = cardView();
            card.addView(statusRow(Icons.Glyph.CHECK, GREEN, "HushGram is paused",
                    "All its settings are off until you resume it, so nothing clashes."));
            list.addView(card);
        } else if (ok) {
            list.addView(sectionHeader(null));
            LinearLayout card = cardView();
            card.addView(statusRow(Icons.Glyph.CHECK, GREEN, "You're good",
                    "None of your HushGram settings clash with these patches."));
            list.addView(card);
        } else {
            list.addView(sectionHeader(clashes.size() == 1 ? "Turn this off" : "Turn these off"));
            LinearLayout card = cardView();
            for (int i = 0; i < clashes.size(); i++) {
                Compatibility.Clash clash = clashes.get(i);
                if (i > 0) card.addView(dividerView(false));
                card.addView(clashRow(clash));
            }
            list.addView(card);
            if (clashes.size() > 1) {
                list.addView(sectionHeader(null));
                LinearLayout all = cardView();
                all.addView(actionRow(Icons.Glyph.CHECK, GREEN, "Turn all off", pal().accent,
                        () -> fixed(Compatibility.turnOffAll(clashes))));
                list.addView(all);
            }
            list.addView(sectionFooter("Turn off changes the setting in HushGram. You can also turn it off "
                    + "there, or turn off the patch it breaks in this menu."));
        }

        list.addView(sectionHeader(null));
        LinearLayout open = cardView();
        open.addView(actionRow(Icons.Glyph.PATCH, pal().accent, "Open HushGram settings", pal().accent, () -> {
            dialog.dismiss();
            if (!Compatibility.openHushGramSettings(activity)) {
                Toast.makeText(activity, "Open HushGram settings from the top of Instagram's Settings "
                        + "and activity.", Toast.LENGTH_LONG).show();
            }
        }));
        list.addView(open);
        list.addView(sectionFooter("They also open from the top of Instagram's Settings and activity."));
        return tagged(page("Patches", "HushGram", list, null), "HushGram", icon);
    }

    /** An icon, a title and a summary, with nothing to tap. */
    private View statusRow(Icons.Glyph glyph, int color, String title, String summary) {
        LinearLayout row = rowContainer(dp(60));
        row.addView(iconView(glyph, color, 32));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.leftMargin = dp(12);
        row.addView(labels(title, summary, false), lp);
        return row;
    }

    /** A clashing setting: its name, what it breaks, where it is in HushGram, and a button to turn it off. */
    private View clashRow(Compatibility.Clash clash) {
        Fluid.Palette p = pal();
        LinearLayout row = settingRow(lineIcon("warning", p.warn), 22, 0);
        row.setBackground(null);
        LinearLayout labels = labels(clash.setting, clash.problem, false);
        TextView where = Fluid.text(activity, "In " + clash.where()
                + (clash.restart ? ". Needs a restart." : "."), 13, p.sub, Typeface.DEFAULT);
        where.setPadding(0, dp(6), dp(8), 0);
        labels.addView(where);
        row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView button = Fluid.text(activity, "Turn off", 14, p.accent, Fluid.BOLD);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(14), dp(9), dp(14), dp(9));
        button.setBackground(Fluid.pill(p.idle));
        Fluid.press(button, 0.96f, 0.96f);
        button.setContentDescription("Turn off " + clash.setting + " in HushGram");
        button.setOnClickListener(v -> fixed(Compatibility.turnOff(clash)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(4);
        row.addView(button, lp);
        return row;
    }

    /** After turning HushGram settings off: shows the restart banner if needed, and redraws the page. */
    private void fixed(boolean restart) {
        if (restart) markRestartNeeded();
        replaceTop();
    }

    /** Opens a patch's full screen editor that is its page; the list refreshes once it closes. */
    private void openStudio(PatchSettings patch, Setting focus) {
        try {
            // A patch's row hands over its icon, which flies into the studio.
            View from = sharedIcon;
            sharedIcon = null;
            patch.studio.open(activity, focus, this::replaceTop, from);
        } catch (Throwable t) {
            android.util.Log.e("southstar21", "Editor failed", t);
        }
    }

    private View buildPatchPage(PatchSettings patch) {
        LinearLayout list = pageList();
        list.addView(bigTitle(patch.title, patch.description, patch.beta));

        List<View> dependent = new ArrayList<>();

        // The patch's own switch, in a card of its own, with its colored icon.
        restartNames.put(patch.enabled.key, patch.title);
        TextView offHint = footnote("While it's off, Instagram works as without the patch. Your settings here are kept.");
        offHint.setVisibility(patch.enabled.get() ? View.GONE : View.VISIBLE);
        ImageView tile = new ImageView(activity);
        tile.setImageDrawable(PatchIcons.tile(patch, density, 34));
        View[] master = new View[1];
        master[0] = switchRow(patch.enabled, patch.title, patch.enabled.get() ? "On" : "Off", enabled -> {
            View sub = master[0].findViewWithTag("row_sub");
            if (sub instanceof TextView) ((TextView) sub).setText(enabled ? "On" : "Off");
            setEnabled(dependent, enabled);
            if (enabled) Motion.collapse(offHint);
            else Motion.expand(offHint);
        }, tile, 34, 0, false);
        LinearLayout main = cardView();
        main.addView(master[0]);
        LinearLayout.LayoutParams mainLp = matchWrap();
        mainLp.topMargin = dp(12);
        list.addView(main, mainLp);
        list.addView(offHint, matchWrap());

        if (patch.header != null) {
            View block = null;
            try {
                block = patch.header.create(activity, this::replaceTop);
            } catch (Throwable t) {
                android.util.Log.e("southstar21", "Header failed", t);
            }
            if (block != null) {
                LinearLayout.LayoutParams blockLp = matchWrap();
                blockLp.topMargin = dp(16);
                list.addView(block, blockLp);
                dependent.add(block);
            }
        }

        PatchSettings.CustomizePage page = patch.activeCustomizePage();
        if (page != null && page.preview != null) {
            View space = sectionHeader(null);
            list.addView(space);
            LinearLayout customize = cardView();
            customize.addView(navigationRow(patch.glyph, patch.color, page.title, page.summary,
                    "", () -> push(() -> buildCustomizePage(patch, page), true)));
            list.addView(customize);
            dependent.add(space);
            dependent.add(customize);
        }

        addGroups(list, patch, patch.groups, dependent, false);
        setEnabled(dependent, patch.enabled.get());

        // Nothing to mark or reset on a page that's only the patch's own switch. The reset leaves
        // that switch as it is: a patch that's off by default isn't turned off by it.
        if (!patch.pageSettings().isEmpty()) {
            list.addView(footnote("A dot marks a setting you changed from its default. Long press a row to reset "
                    + "just that one."));
            View reset = pillButton("Reset to defaults", false, () -> resetWithUndo(patch.pageSettings(),
                    patch.title + " reset to defaults", patch::resetSettings));
            LinearLayout.LayoutParams resetLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
            resetLp.topMargin = dp(18);
            list.addView(reset, resetLp);
        }

        addSomethingWrong(list, patch);

        View built = TextUtils.isEmpty(patch.aboutWhat)
                ? page("Patches", patch.title, list, null)
                : page("Patches", patch.title, list, null, topButton("help", "What " + patch.title + " is",
                () -> push(() -> buildAboutPage(patch), true)));
        return tagged(built, patch.title, tile);
    }

    /**
     * The foot of a patch's page, "Something wrong?": a bug report about it, and the issues
     * already open on GitHub for it (how many, once Community's privacy policy is agreed to).
     */
    private void addSomethingWrong(LinearLayout list, PatchSettings patch) {
        try {
            list.addView(sectionHeader("Something wrong?"));
            LinearLayout card = cardView();
            boolean inApp = app.southstar21.extension.instagram.community.Community.canReport();
            card.addView(footerRow("bug", "Report a bug with " + patch.title, inApp
                    ? "Opens a report with this patch and its settings filled in."
                    : "Opens an issue form on GitHub.", null, () -> reportBug(patch)));
            card.addView(dividerView(true));
            TextView[] count = new TextView[1];
            View known = footerRow("list", "Known issues", "Open on GitHub for " + patch.title
                    + ". Yours may be there already.", count, () -> app.southstar21.extension.instagram.community
                    .Community.openKnownIssues(activity, patch.title));
            card.addView(known);
            list.addView(card);
            app.southstar21.extension.instagram.community.Community.knownIssues(patch.title, (open, error) -> {
                if (open == null || !known.isAttachedToWindow() && known.getParent() == null) return;
                View sub = known.findViewWithTag("row_sub");
                if (sub instanceof TextView) {
                    ((TextView) sub).setText((open == 1 ? "1 open" : open + " open") + " on GitHub for "
                            + patch.title + ". Yours may be there already.");
                }
                if (count[0] != null && open > 0) {
                    count[0].setText(open + " open");
                    count[0].setVisibility(View.VISIBLE);
                }
            });
        } catch (Throwable t) {
            android.util.Log.e("southstar21", "Something wrong? failed", t);
        }
    }

    /** A row of "Something wrong?": a line icon, words, a count pill if asked for, and a chevron. */
    private View footerRow(String icon, String title, String summary, TextView[] pill, Runnable onClick) {
        Fluid.Palette p = pal();
        LinearLayout row = settingRow(lineIcon(icon), 22, 0);
        row.setMinimumHeight(dp(62));
        row.addView(labels(title, summary, false), new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (pill != null) {
            TextView count = Fluid.text(activity, "", 12, p.accent, Fluid.BOLD);
            count.setSingleLine(true);
            count.setBackground(Fluid.pill((p.accent & 0x00FFFFFF) | 0x1F000000));
            count.setPadding(dp(9), dp(4), dp(9), dp(4));
            count.setVisibility(View.GONE);
            LinearLayout.LayoutParams countLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            countLp.leftMargin = dp(10);
            row.addView(count, countLp);
            pill[0] = count;
        }
        row.addView(chevron());
        row.setOnClickListener(v -> {
            if (!animating) onClick.run();
        });
        return row;
    }

    /**
     * A patch's customization page: its live preview pinned at the top, under the top bar,
     * and its settings scrolling beneath. Sliders apply while they're dragged, so the preview
     * follows the finger.
     */
    private View buildCustomizePage(PatchSettings patch, PatchSettings.CustomizePage page) {
        LinearLayout list = pageList();
        addGroups(list, patch, page.groups, new ArrayList<>(), true);

        View reset = pillButton("Reset to defaults", false, () -> resetWithUndo(page.settings,
                page.title + " reset to defaults", () -> {
                    for (Setting setting : page.settings) setting.reset();
                }));
        LinearLayout.LayoutParams resetLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        resetLp.topMargin = dp(22);
        list.addView(reset, resetLp);

        View preview = null;
        try {
            preview = page.preview.create(activity, this::replaceTop);
        } catch (Throwable t) {
            android.util.Log.e("southstar21", "Preview failed", t);
        }
        return page(patch.title, page.title, list, preview);
    }

    /**
     * Adds {@code groups} to {@code list} as titled cards, collecting their views in
     * {@code dependent} so the patch's switch can grey them out. A setting that only shows while a
     * switch above it in the same card is on sits indented under it, and folds away with it.
     *
     * @param live sliders save while they're dragged rather than when let go
     */
    private void addGroups(LinearLayout list, PatchSettings patch, List<SettingsGroup> groups,
                           List<View> dependent, boolean live) {
        helpPatch = patch;
        Map<BooleanSetting, List<View>> folds = new HashMap<>();
        for (SettingsGroup group : groups) {
            View headerView = sectionHeader(group.title);
            list.addView(headerView);
            dependent.add(headerView);
            boolean actions = !group.settings.isEmpty();
            for (Setting setting : group.settings) actions &= setting instanceof ActionSetting;
            if (actions) {
                // Only buttons: they sit as pills on the page, two to a line.
                View buttons = actionButtons(group.settings);
                list.addView(buttons);
                dependent.add(buttons);
            } else {
                LinearLayout groupCard = cardView();
                for (Setting setting : group.settings) {
                    boolean child = setting.shownWhen != null && group.settings.contains(setting.shownWhen);
                    int indent = child ? CHILD_INDENT : 0;
                    View row = settingRow(setting, live, indent, folds);
                    row.setTag("setting:" + setting.key);
                    boolean first = groupCard.getChildCount() == 0;
                    // The line between rows starts where the words do; a slider has its icon inside.
                    View divider = first ? null
                            : dividerView((setting instanceof IntSetting && !":00".equals(((IntSetting) setting).unit)
                            ? 20 : 56) + indent);
                    if (setting.shownWhen != null) {
                        // Divider and row fold together.
                        LinearLayout fold = new LinearLayout(activity);
                        fold.setOrientation(LinearLayout.VERTICAL);
                        if (divider != null) fold.addView(divider);
                        fold.addView(row);
                        fold.setVisibility(setting.shownWhen.get() ? View.VISIBLE : View.GONE);
                        List<View> children = folds.get(setting.shownWhen);
                        if (children == null) folds.put(setting.shownWhen, children = new ArrayList<>());
                        children.add(fold);
                        groupCard.addView(fold, matchWrap());
                    } else {
                        if (divider != null) groupCard.addView(divider);
                        groupCard.addView(row);
                    }
                }
                list.addView(groupCard);
                dependent.add(groupCard);
            }
            if (!TextUtils.isEmpty(group.footer)) {
                View footer = sectionFooter(group.footer);
                list.addView(footer);
                dependent.add(footer);
            }
        }
    }

    /** The row for a setting, by its kind. */
    private View settingRow(Setting setting, boolean live, int indent, Map<BooleanSetting, List<View>> folds) {
        if (setting instanceof TimeSetting) return timeRow((TimeSetting) setting, indent);
        if (setting instanceof StringSetting) return textRow((StringSetting) setting, indent);
        if (setting instanceof ActionSetting) return buttonRow((ActionSetting) setting, indent);
        if (setting instanceof IntSetting) return sliderRow((IntSetting) setting, live, indent);
        if (setting instanceof ChoiceSetting) return choiceRow((ChoiceSetting) setting, indent);
        // Switching a setting that others depend on unfolds or folds them away.
        BooleanSetting parent = (BooleanSetting) setting;
        return switchRow(parent, setting.title, setting.summary, checked -> {
            List<View> children = folds.get(parent);
            if (children == null) return;
            for (View child : children) {
                if (checked) Motion.expand(child);
                else Motion.collapse(child);
            }
        }, lineIcon(LineIcons.forSetting(setting)), 22, indent, true);
    }

    /** "What is this?": what a patch does and what it's for, in plain words. */
    private View buildAboutPage(PatchSettings patch) {
        LinearLayout list = pageList();
        list.addView(bigTitle(patch.title, "What it does, and what it's for."));
        addAboutSection(list, "What it does", patch.aboutWhat);
        addAboutSection(list, "What it's for", patch.aboutWhy);
        return page(patch.title, patch.title, list, null);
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

    /** Rebuilds the visible page in place, e.g. after a reset. */
    private void replaceTop() {
        Page page = stack.peek();
        if (page == null) return;
        View old = pages.getChildAt(pages.getChildCount() - 1);
        View fresh = page.build();
        pages.removeView(old);
        pages.addView(fresh);
        restoreScroll(old, fresh);
    }

    /**
     * A page: a top bar with a back button, and the scrolling content. On the first page
     * the back button closes the menu.
     */
    /** Marks a page and its header icon so the icon can fly to and from the row that opened it. */
    private static View tagged(View page, String key, View icon) {
        page.setTag("page:" + key);
        icon.setTag("shared_icon");
        return page;
    }

    /**
     * A page with {@code pinned} (e.g. a live preview) fixed between the top bar and the content.
     *
     * @param barTitle shown small in the top bar once the page's own title (tagged "bar_anchor")
     *                 has scrolled under it; null for none
     */
    private View page(String backLabel, String barTitle, LinearLayout content, View pinned) {
        return shell(backLabel, false, barTitle, content, pinned, null);
    }

    /** A page with round buttons at the top right, from {@link #topButton} (e.g. "help"). */
    private View page(String backLabel, String barTitle, LinearLayout content, View pinned, View... actions) {
        return shell(backLabel, false, barTitle, content, pinned, null, actions);
    }

    private LinearLayout pageList() {
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        // Room at the bottom for the restart banner.
        list.setPadding(dp(16), 0, dp(16), dp(104));
        return list;
    }

    // endregion

    // region Search

    /** A setting as search finds it: its patch, the customization page it's on (or null) and its group. */
    private static final class Hit {
        final PatchSettings patch;
        final PatchSettings.CustomizePage page;
        final String group;
        final Setting setting;
        /** In the patch's full screen editor rather than on a page. */
        final boolean studio;

        Hit(PatchSettings patch, PatchSettings.CustomizePage page, String group, Setting setting) {
            this(patch, page, group, setting, false);
        }

        Hit(PatchSettings patch, PatchSettings.CustomizePage page, String group, Setting setting, boolean studio) {
            this.patch = patch;
            this.page = page;
            this.group = group;
            this.setting = setting;
            this.studio = studio;
        }
    }

    /** Every setting with a row, in menu order, each once. */
    private static List<Hit> searchIndex() {
        List<Hit> hits = new ArrayList<>();
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (PatchSettings patch : Settings.includedPatches()) {
            for (SettingsGroup group : patch.groups) {
                for (Setting s : group.settings) {
                    if (seen.add(s.key)) hits.add(new Hit(patch, null, group.title, s, patch.studioIsPage));
                }
            }
            // A setting in both goes where the patch's page leads now: the editor unless a page is linked.
            boolean studioFirst = patch.studio != null && patch.activeCustomizePage() == null;
            if (studioFirst) addStudioHits(hits, seen, patch);
            for (PatchSettings.CustomizePage page : patch.customizePages) {
                for (SettingsGroup group : page.groups) {
                    for (Setting s : group.settings) {
                        if (seen.add(s.key)) hits.add(new Hit(patch, page, group.title, s));
                    }
                }
            }
            if (!studioFirst && patch.studio != null) addStudioHits(hits, seen, patch);
        }
        return hits;
    }

    private static void addStudioHits(List<Hit> hits, java.util.Set<String> seen, PatchSettings patch) {
        for (SettingsGroup group : patch.studioGroups) {
            for (Setting s : group.settings) {
                if (seen.add(s.key)) hits.add(new Hit(patch, null, group.title, s, true));
            }
        }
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
        clear.setOnClickListener(v -> field.setText(""));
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

        View page = shell("Patches", false, null, list, null, box);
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
        android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager)
                activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    private void renderResults(LinearLayout results, String query) {
        results.removeAllViews();
        String q = query.trim().toLowerCase(java.util.Locale.ROOT);
        List<Hit> all = searchIndex();
        if (q.isEmpty()) {
            int patches = Settings.includedPatches().size();
            results.addView(homeFootnote("Search the " + all.size() + " settings of your " + patches
                    + (patches == 1 ? " patch" : " patches") + " by their name, what they do, or words in their help."));
            return;
        }
        // Name matches first, then what it does, then its help.
        List<Hit> found = new ArrayList<>();
        for (int pass = 0; pass < 3; pass++) {
            for (Hit hit : all) {
                if (found.contains(hit)) continue;
                String text = pass == 0 ? hit.setting.title : pass == 1 ? hit.setting.summary : hit.setting.help;
                if (text != null && text.toLowerCase(java.util.Locale.ROOT).contains(q)) found.add(hit);
            }
        }
        if (found.isEmpty()) {
            results.addView(homeFootnote("No setting matches \u201C" + query.trim() + "\u201D."));
            return;
        }
        Map<PatchSettings, List<Hit>> byPatch = new LinkedHashMap<>();
        for (Hit hit : found) {
            List<Hit> list = byPatch.get(hit.patch);
            if (list == null) byPatch.put(hit.patch, list = new ArrayList<>());
            list.add(hit);
        }
        boolean anySwitch = false;
        for (Map.Entry<PatchSettings, List<Hit>> entry : byPatch.entrySet()) {
            results.addView(homeHeading(entry.getKey().title));
            LinearLayout card = homeCard();
            List<Hit> hits = entry.getValue();
            for (int i = 0; i < hits.size(); i++) {
                if (i > 0) card.addView(homeDivider(false));
                card.addView(resultRow(hits.get(i), q));
                anySwitch |= flipsHere(hits.get(i));
            }
            results.addView(card);
        }
        results.addView(homeFootnote(found.size() + (found.size() == 1 ? " setting matches" : " settings match")
                + (anySwitch ? ". A switch flips right here; tap a row to open where it lives." : ". Tap one to open where it lives.")));
    }

    /** Whether a result's switch can flip right in the list: a plain switch, not one in an editor's draft. */
    private static boolean flipsHere(Hit hit) {
        return hit.setting instanceof BooleanSetting && !hit.studio;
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
        row.setTag("result:" + s.key);

        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(PatchIcons.line(PatchIcons.kindFor(s), p.icon, density, 22));
        row.addView(icon, new LinearLayout.LayoutParams(dp(22), dp(22)));

        LinearLayout labels = new LinearLayout(activity);
        labels.setOrientation(LinearLayout.VERTICAL);
        TextView title = Fluid.text(activity, s.title, 16, p.text, Fluid.BOLD);
        title.setText(highlight(s.title, q));
        labels.addView(title);
        String where = hit.studio ? hit.patch.studioTitle + (hit.group != null ? ", " + hit.group : "")
                : hit.page != null ? hit.page.title + (hit.group != null ? ", " + hit.group : "")
                : (hit.group != null ? hit.group : hit.patch.title);
        TextView path = Fluid.text(activity, where, 12, p.accentInk, Fluid.BOLD);
        path.setSingleLine(true);
        path.setEllipsize(TextUtils.TruncateAt.END);
        path.setPadding(0, dp(4), 0, 0);
        labels.addView(path);
        String lowerTitle = s.title.toLowerCase(java.util.Locale.ROOT);
        String summary = s.summary == null ? "" : s.summary;
        String about;
        if (!lowerTitle.contains(q) && !summary.toLowerCase(java.util.Locale.ROOT).contains(q) && s.help != null) {
            about = "In its help: " + snippet(s.help, q);
        } else {
            about = summary;
        }
        if (s.shownWhen != null && !s.shownWhen.get()) {
            about += (about.isEmpty() ? "" : " ") + "Shows when " + s.shownWhen.title + " is on.";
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
                setting.set(checked);
                trackChange(setting, !checked, checked);
                refreshDots(setting);
            });
            row.addView(toggle, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        } else {
            String value = valueText(s);
            if (value != null) {
                TextView v = Fluid.text(activity, value, 14, p.sub, Typeface.DEFAULT);
                v.setSingleLine(true);
                row.addView(v);
            }
            ImageView chev = new ImageView(activity);
            chev.setImageDrawable(PatchIcons.line("chev", dark ? 0xFF5A5A64 : p.off, density, 16, 2.4f));
            LinearLayout.LayoutParams chevLp = new LinearLayout.LayoutParams(dp(16), dp(16));
            chevLp.leftMargin = dp(10);
            row.addView(chev, chevLp);
        }
        row.setBackground(rowHighlight());
        dipOnPress(row, icon, 0.9f);
        row.setOnClickListener(v -> {
            if (animating) return;
            hideKeyboard(v);
            if (hit.studio && hit.patch.studioIsPage) {
                openStudio(hit.patch, s);
            } else if (hit.studio) {
                // The patch's page, then its editor over it, opened on the setting.
                push(() -> buildPatchPage(hit.patch), true);
                v.postDelayed(() -> {
                    try {
                        hit.patch.studio.open(activity, s, this::replaceTop, null);
                    } catch (Throwable t) {
                        android.util.Log.e("southstar21", "Editor failed", t);
                    }
                }, PUSH_MS);
            } else if (hit.page == null) {
                pendingReveal = s.key;
                push(() -> buildPatchPage(hit.patch), true);
            } else {
                push(() -> buildPatchPage(hit.patch), false);
                pendingReveal = s.key;
                push(() -> buildCustomizePage(hit.patch, hit.page), true);
            }
        });
        return row;
    }

    /** {@code text} with each place {@code q} appears in it tinted. */
    private CharSequence highlight(String text, String q) {
        android.text.SpannableString span = new android.text.SpannableString(text);
        String lower = text.toLowerCase(java.util.Locale.ROOT);
        for (int at = lower.indexOf(q); at >= 0 && !q.isEmpty(); at = lower.indexOf(q, at + q.length())) {
            span.setSpan(new android.text.style.BackgroundColorSpan((pal().accent & 0x00FFFFFF) | (dark ? 0x66000000 : 0x33000000)),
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
        return (start > 0 ? "\u2026" : "") + text.substring(start, end) + (end < text.length() ? "\u2026" : "");
    }

    /** A setting's current value in words, for search results. */
    private String valueText(Setting s) {
        if (s instanceof BooleanSetting) return ((BooleanSetting) s).get() ? "On" : "Off";
        if (s instanceof IntSetting) return format((IntSetting) s, ((IntSetting) s).get());
        if (s instanceof ChoiceSetting) return choiceLabel((ChoiceSetting) s, ((ChoiceSetting) s).get());
        if (s instanceof TimeSetting) return TimeSetting.format(((TimeSetting) s).get());
        return null;
    }

    /** Scrolls {@code page} to the setting's row and makes it glow twice, so it's easy to find. */
    private void revealSetting(View page, String key) {
        View row = page.findViewWithTag("setting:" + key);
        if (row == null || !(page instanceof ViewGroup) || !row.isShown()) return;
        ScrollView scroll = findScroll((ViewGroup) page);
        if (scroll == null) return;
        int top = row.getTop();
        for (View p = (View) row.getParent(); p != null && p != scroll; p = (View) p.getParent()) top += p.getTop();
        // Clear of the glass band the page scrolls under.
        scroll.smoothScrollTo(0, Math.max(0, top - scroll.getPaddingTop() - dp(96)));
        ColorDrawable glow = new ColorDrawable((pal().accent & 0x00FFFFFF) | 0x40000000);
        glow.setAlpha(0);
        row.setForeground(glow);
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
                row.setForeground(null);
            }
        });
        animator.start();
    }

    // endregion

    // region Rows

    private interface BooleanListener {
        void onChanged(boolean value);
    }

    /** How far a setting that only matters with the switch above it sits in, under that switch. */
    private static final int CHILD_INDENT = 14;

    /** A row that opens something: a patch's colored tile, a name and a line under it, a value and a chevron. */
    private View navigationRow(Icons.Glyph glyph, int color, String title, String summary, String status,
                               Runnable onClick) {
        Fluid.Palette p = pal();
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(62));
        row.setPadding(dp(16), dp(8), dp(18), dp(8));
        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(PatchIcons.tile(glyph, color, density, 34));
        icon.setTag("row_icon:" + title);
        row.addView(icon, new LinearLayout.LayoutParams(dp(34), dp(34)));

        LinearLayout labels = labels(title, summary, true);
        LinearLayout.LayoutParams labelsLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        labelsLp.leftMargin = dp(14);
        row.addView(labels, labelsLp);

        if (!TextUtils.isEmpty(status)) {
            boolean beta = "Beta".equals(status);
            TextView value = beta ? betaBadge() : Fluid.text(activity, status, 14, p.sub, Typeface.DEFAULT);
            LinearLayout.LayoutParams valueLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            valueLp.leftMargin = dp(10);
            row.addView(value, valueLp);
        }
        row.addView(chevron());

        row.setBackground(ripple());
        squeezeOnPress(row, icon);
        row.setOnClickListener(v -> {
            if (animating) return;
            sharedIcon = icon;
            onClick.run();
            sharedIcon = null;
        });
        return row;
    }

    private View actionRow(Icons.Glyph glyph, int color, String title, int titleColor, Runnable onClick) {
        LinearLayout row = rowContainer(dp(56));
        row.setPadding(dp(16), dp(8), dp(18), dp(8));
        View icon = iconView(glyph, color, 30);
        row.addView(icon);
        squeezeOnPress(row, icon);
        TextView label = Fluid.text(activity, title, 16, titleColor, Fluid.BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.leftMargin = dp(14);
        row.addView(label, lp);
        row.setBackground(ripple());
        row.setOnClickListener(v -> onClick.run());
        return row;
    }

    /**
     * A setting with a value that opens a sheet: its icon, name and line under it, and the value
     * at the end in a small pill.
     */
    private LinearLayout valueRow(Setting setting, String value, int indent, Runnable onTap) {
        Fluid.Palette p = pal();
        LinearLayout row = settingRow(lineIcon(LineIcons.forSetting(setting)), 22, indent);
        row.addView(labels(setting.title, setting.summary, false, setting),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout chip = new LinearLayout(activity);
        chip.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(dark ? p.segSel : Color.WHITE);
        shape.setCornerRadius(dp(18));
        shape.setStroke(Math.max(1, dp(1)), dark ? 0x14FFFFFF : 0x14000000);
        chip.setBackground(shape);
        chip.setPadding(dp(12), 0, dp(14), 0);
        ImageView clock = new ImageView(activity);
        clock.setImageDrawable(LineIcons.drawable(activity, "clock", p.sub, 16));
        chip.addView(clock, new LinearLayout.LayoutParams(dp(16), dp(16)));
        TextView text = Fluid.text(activity, value, 15, p.text, Fluid.BOLD);
        text.setTag("row_value");
        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        textLp.leftMargin = dp(6);
        chip.addView(text, textLp);
        LinearLayout.LayoutParams chipLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(36));
        chipLp.leftMargin = dp(10);
        row.addView(chip, chipLp);
        row.setOnClickListener(v -> onTap.run());
        squeezeOnPress(row, chip);
        attachLongPress(row, setting);
        return row;
    }

    private View timeRow(TimeSetting setting) {
        return timeRow(setting, 0);
    }

    private View timeRow(TimeSetting setting, int indent) {
        View[] row = new View[1];
        row[0] = valueRow(setting, TimeSetting.format(setting.get()), indent,
                () -> showTimeSheet(setting.title, setting.summary, setting.get(), 0, 23, false, minutes -> {
                    int before = setting.get();
                    if (minutes == before) return;
                    setting.set(minutes);
                    trackChange(setting, before, minutes);
                    refreshDots(setting);
                    setRowValue(row[0], TimeSetting.format(setting.get()));
                }));
        return row[0];
    }

    /** A number that's an hour of the day: a time row whose sheet has only the hours. */
    private View hourRow(IntSetting setting, int indent) {
        View[] row = new View[1];
        row[0] = valueRow(setting, format(setting, setting.get()), indent,
                () -> showTimeSheet(setting.title, setting.summary, setting.get() * 60, setting.min, setting.max, true,
                        minutes -> {
                            int before = setting.get(), after = minutes / 60;
                            if (after == before) return;
                            setting.set(after);
                            trackChange(setting, before, after);
                            refreshDots(setting);
                            setRowValue(row[0], format(setting, setting.get()));
                        }));
        return row[0];
    }

    private void setRowValue(View row, String value) {
        View v = row.findViewWithTag("row_value");
        if (v instanceof TextView) ((TextView) v).setText(value);
    }

    private View textRow(StringSetting setting) {
        return textRow(setting, 0);
    }

    /** A short text: its name, then a field right in the card to type it in, saved once you're done. */
    private View textRow(StringSetting setting, int indent) {
        Fluid.Palette p = pal();
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, 0, 0, dp(10));
        LinearLayout head = settingRow(lineIcon(LineIcons.forSetting(setting)), 22, indent);
        head.setMinimumHeight(dp(52));
        head.setBackground(null);
        head.addView(labels(setting.title, setting.summary, false, setting),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(head);

        LinearLayout box = new LinearLayout(activity);
        box.setGravity(Gravity.CENTER_VERTICAL);
        box.setMinimumHeight(dp(48));
        box.setPadding(dp(18), dp(4), dp(14), dp(4));
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(dark ? 0xFF26262C : 0xFFE9EAEE);
        shape.setCornerRadius(dp(24));
        box.setBackground(shape);
        EditText input = new EditText(activity);
        input.setBackground(null);
        input.setPadding(0, dp(8), 0, dp(8));
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        input.setTextColor(p.text);
        input.setHintTextColor(p.sub);
        input.setHint(setting.hint);
        input.setText(setting.get());
        input.setMaxLines(3);
        input.setHorizontallyScrolling(false);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(setting.maxLength)});
        input.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
        input.setRawInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        input.setContentDescription(setting.title);
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            GradientDrawable cursor = new GradientDrawable();
            cursor.setColor(p.accent);
            cursor.setSize(dp(2), dp(20));
            input.setTextCursorDrawable(cursor);
        }
        box.addView(input, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView count = Fluid.text(activity, setting.get().length() + " / " + setting.maxLength, 12, p.sub,
                Typeface.DEFAULT);
        LinearLayout.LayoutParams countLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        countLp.leftMargin = dp(10);
        box.addView(count, countLp);
        LinearLayout.LayoutParams boxLp = matchWrap();
        boxLp.setMargins(dp(16 + indent), dp(2), dp(16), 0);
        row.addView(box, boxLp);

        input.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int c, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int c) {
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
                count.setText(s.length() + " / " + setting.maxLength);
            }
        });
        // Saved when you're done with it: Done on the keyboard, or tapping elsewhere.
        Runnable save = () -> {
            String now = input.getText().toString().trim();
            String before = setting.get();
            if (now.equals(before)) return;
            setting.set(now);
            trackChange(setting, before, now);
            refreshDots(setting);
        };
        input.setOnFocusChangeListener((v, has) -> {
            shape.setStroke(has ? Math.round(1.5f * density) : 0, p.accent);
            if (!has) {
                save.run();
                hideKeyboard(input);
            }
        });
        input.setOnEditorActionListener((v, action, event) -> {
            input.clearFocus();
            return true;
        });
        box.setOnClickListener(v -> {
            input.requestFocus();
            input.setSelection(input.getText().length());
            android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager)
                    activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.showSoftInput(input, 0);
        });
        attachLongPress(head, setting);
        return row;
    }

    private View buttonRow(ActionSetting setting) {
        return buttonRow(setting, 0);
    }

    /** A button among other settings: its icon and its name in the accent. */
    private View buttonRow(ActionSetting setting, int indent) {
        Fluid.Palette p = pal();
        LinearLayout row = settingRow(lineIcon(LineIcons.forSetting(setting), p.accent), 22, indent);
        LinearLayout labels = labels(setting.title, setting.summary, false);
        ((TextView) labels.getChildAt(0)).setTextColor(p.accent);
        row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.setOnClickListener(v -> runAction(setting));
        return row;
    }

    /** A group of buttons only: pills on the page, two to a line. */
    private View actionButtons(List<Setting> settings) {
        LinearLayout column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        LinearLayout line = null;
        for (int i = 0; i < settings.size(); i++) {
            ActionSetting action = (ActionSetting) settings.get(i);
            boolean alone = i % 2 == 0 && i == settings.size() - 1;
            if (i % 2 == 0) {
                line = new LinearLayout(activity);
                LinearLayout.LayoutParams lineLp = matchWrap();
                if (i > 0) lineLp.topMargin = dp(10);
                column.addView(line, lineLp);
            }
            TextView button = pillButton(action.title, false, () -> runAction(action));
            button.setSingleLine(true);
            button.setEllipsize(TextUtils.TruncateAt.END);
            button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            button.setPadding(dp(12), 0, dp(12), 0);
            if (!TextUtils.isEmpty(action.summary)) button.setContentDescription(action.title + ". " + action.summary);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(alone ? ViewGroup.LayoutParams.MATCH_PARENT : 0,
                    dp(48), alone ? 0f : 1f);
            if (i % 2 == 1) lp.leftMargin = dp(10);
            line.addView(button, lp);
        }
        return column;
    }

    private void runAction(ActionSetting setting) {
        String message = setting.action.run();
        if (message != null) Toast.makeText(activity, message, Toast.LENGTH_SHORT).show();
    }

    private View switchRow(BooleanSetting setting, String title, String summary, BooleanListener listener) {
        return switchRow(setting, title, summary, listener, lineIcon(LineIcons.forSetting(setting)), 22, 0, true);
    }

    /**
     * A switch: its icon, name and line under it, and the switch at the end. Tapping anywhere on
     * the row flips it.
     *
     * @param lead   its icon: a thin line icon, or a patch's tile for the patch's own switch
     * @param menu   long pressing the row opens its menu, and a dot shows while it's changed
     */
    private View switchRow(BooleanSetting setting, String title, String summary, BooleanListener listener,
                           View lead, int leadDp, int indent, boolean menu) {
        LinearLayout row = settingRow(lead, leadDp, indent);
        row.addView(labels(title, summary, false, menu ? setting : null),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        SpringSwitch toggle = new SpringSwitch(activity, dark, pal().accent);
        toggle.setChecked(setting.get(), false);
        toggle.setContentDescription(title);
        toggle.setListener(checked -> {
            setting.set(checked);
            trackChange(setting, !checked, checked);
            refreshDots(setting);
            if (listener != null) listener.onChanged(checked);
        });
        LinearLayout.LayoutParams toggleLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        toggleLp.leftMargin = dp(12);
        row.addView(toggle, toggleLp);
        row.setOnClickListener(v -> toggle.toggle());
        // Pressing anywhere on the row holds the knob, as if the switch itself were held.
        row.setOnTouchListener((v, event) -> {
            int action = event.getActionMasked();
            if (action == android.view.MotionEvent.ACTION_DOWN) toggle.hold(true);
            else if (action == android.view.MotionEvent.ACTION_UP || action == android.view.MotionEvent.ACTION_CANCEL) {
                toggle.hold(false);
            }
            return false;
        });
        if (menu) attachLongPress(row, setting);
        return row;
    }

    private View sliderRow(IntSetting setting) {
        return sliderRow(setting, false);
    }

    /** @param live save while dragging, so a live preview follows the finger */
    private View sliderRow(IntSetting setting, boolean live) {
        return sliderRow(setting, live, 0);
    }

    /**
     * A number: a thick pill slider with the setting's icon and name inside and its value at the
     * end (tap the value to type one), its ends and the default under it (tap the default to go
     * back to it), and what it does under that.
     */
    private View sliderRow(IntSetting setting, boolean live, int indent) {
        if (":00".equals(setting.unit)) return hourRow(setting, indent);
        Fluid.Palette p = pal();
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(16 + indent), dp(8), dp(16), dp(8));
        ValueSlider slider = new ValueSlider(activity, p, setting, v -> format(setting, v),
                LineIcons.drawable(activity, LineIcons.forSetting(setting), p.text, 19), new ValueSlider.Listener() {
            @Override
            public void moved(int value) {
                if (live) setting.set(value);
            }

            @Override
            public void set(int before, int after) {
                setting.set(after);
                trackChange(setting, before, after);
                refreshDots(setting);
            }
        });
        slider.setContentDescription(setting.title);
        slider.setOnLongPress(() -> showSettingMenu(row, setting));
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

    private View choiceRow(ChoiceSetting setting) {
        return choiceRow(setting, 0);
    }

    /**
     * A choice: its name with the chosen option's name, then the options: color swatches (the
     * chosen one ringed), or a segmented control when they're words.
     */
    private View choiceRow(ChoiceSetting setting, int indent) {
        Fluid.Palette p = pal();
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, 0, 0, dp(12));
        LinearLayout head = settingRow(lineIcon(LineIcons.forSetting(setting)), 22, indent);
        head.setMinimumHeight(dp(52));
        head.setBackground(null);
        head.addView(labels(setting.title, setting.summary, false, setting),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView chosen = Fluid.text(activity, choiceLabel(setting, setting.get()), 14, p.sub, Typeface.DEFAULT);
        LinearLayout.LayoutParams chosenLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        chosenLp.leftMargin = dp(10);
        head.addView(chosen, chosenLp);
        row.addView(head);

        if (setting.colors == null && setting.labels.length <= 5) {
            Fluid.Segmented segmented = new Fluid.Segmented(activity, p, setting.labels, setting.get(), 40, 14);
            segmented.setListener(index -> {
                int before = setting.get();
                setting.set(index);
                trackChange(setting, before, index);
                refreshDots(setting);
                chosen.setText(choiceLabel(setting, index));
            });
            LinearLayout.LayoutParams segLp = matchWrap();
            segLp.setMargins(dp(16 + indent), dp(2), dp(16), 0);
            row.addView(segmented, segLp);
            attachLongPress(head, setting);
            return row;
        }

        LinearLayout options = new LinearLayout(activity);
        options.setGravity(Gravity.CENTER_VERTICAL);
        options.setPadding(dp(50 + indent), 0, dp(16), 0);
        List<View> chips = new ArrayList<>();
        for (int i = 0; i < setting.labels.length; i++) {
            final int index = i;
            View chip;
            if (setting.colors != null) {
                chip = new Swatch(setting.isCustom(i) ? setting.getCustomColor() : setting.colors[i], setting.isCustom(i));
                chip.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
            } else {
                TextView label = Fluid.text(activity, setting.labels[i], 14, p.text, Fluid.MEDIUM);
                label.setPadding(dp(14), dp(8), dp(14), dp(8));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.rightMargin = dp(8);
                label.setLayoutParams(lp);
                chip = label;
            }
            chip.setContentDescription(setting.labels[i]);
            chip.setOnClickListener(v -> {
                if (setting.isCustom(index)) {
                    showColorPicker(setting, index, () -> {
                        refreshCustomSwatch(setting, v);
                        chosen.setText(choiceLabel(setting, setting.get()));
                        markChoice(setting, chips, setting.get());
                        refreshDots(setting);
                    });
                    return;
                }
                int before = setting.get();
                setting.set(index);
                trackChange(setting, before, index);
                refreshDots(setting);
                chosen.setText(choiceLabel(setting, index));
                markChoice(setting, chips, index);
            });
            chips.add(chip);
            options.addView(chip);
        }
        markChoice(setting, chips, setting.get());
        android.widget.HorizontalScrollView scroller = new android.widget.HorizontalScrollView(activity);
        scroller.setHorizontalScrollBarEnabled(false);
        scroller.setClipToPadding(false);
        scroller.addView(options);
        row.addView(scroller, matchWrap());
        attachLongPress(head, setting);
        return row;
    }

    /**
     * A color to pick: a dot inset in its cell, ringed in the accent while it's chosen. The custom
     * one is a rainbow ring around the picked color. Nothing grows: the ring sits inside the cell.
     */
    private final class Swatch extends View {
        private int color;
        private final boolean custom;
        private boolean chosen;
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);

        Swatch(int color, boolean custom) {
            super(activity);
            this.color = color;
            this.custom = custom;
            setClickable(true);
            setFocusable(true);
        }

        void setColor(int color) {
            this.color = color;
            invalidate();
        }

        void setChosen(boolean chosen) {
            if (this.chosen == chosen) return;
            this.chosen = chosen;
            invalidate();
        }

        /** The custom swatch's color wheel, made once for its size. */
        private android.graphics.Shader wheel;
        private float wheelX, wheelY;

        @Override
        protected void onDraw(android.graphics.Canvas canvas) {
            Fluid.Palette p = pal();
            float cx = getWidth() / 2f, cy = getHeight() / 2f, outer = Math.min(cx, cy);
            float dot = outer - dp(6);
            paint.setShader(null);
            if (chosen) {
                paint.setStyle(android.graphics.Paint.Style.STROKE);
                paint.setStrokeWidth(dp(2));
                paint.setColor(p.accent);
                canvas.drawCircle(cx, cy, outer - dp(1), paint);
            }
            paint.setStyle(android.graphics.Paint.Style.FILL);
            if (custom) {
                if (wheel == null || wheelX != cx || wheelY != cy) {
                    wheelX = cx;
                    wheelY = cy;
                    wheel = new android.graphics.SweepGradient(cx, cy, new int[]{0xFFFF3B30, 0xFFFFCC00,
                            0xFF34C759, 0xFF32ADE6, 0xFF5856D6, 0xFFFF2D55, 0xFFFF3B30}, null);
                }
                paint.setShader(wheel);
                canvas.drawCircle(cx, cy, dot, paint);
                paint.setShader(null);
                paint.setColor(p.card);
                canvas.drawCircle(cx, cy, dot - dp(3), paint);
                paint.setColor(color);
                canvas.drawCircle(cx, cy, dot - dp(4.5f), paint);
                return;
            }
            paint.setColor(color != 0 ? color : (dark ? 0xFF3A3A42 : 0xFFE4E5EA));
            canvas.drawCircle(cx, cy, dot, paint);
            // A hairline keeps a white swatch visible on a light card.
            if (!dark && isLight(color)) {
                paint.setStyle(android.graphics.Paint.Style.STROKE);
                paint.setStrokeWidth(Math.max(1f, density));
                paint.setColor(0x26000000);
                canvas.drawCircle(cx, cy, dot - density / 2f, paint);
            }
        }
    }

    private int dp(float value) {
        return Math.round(value * density);
    }

    /** Rings the chosen swatch, or fills the chosen chip. */
    private void markChoice(ChoiceSetting setting, List<View> chips, int chosen) {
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

    /** The option's name, with the picked color's hex for the custom one. */
    private static String choiceLabel(ChoiceSetting setting, int index) {
        if (!setting.isCustom(index)) return setting.labels[index];
        return hex(setting.getCustomColor());
    }

    private static String hex(int color) {
        return String.format("#%06X", color & 0xFFFFFF);
    }

    private static boolean isLight(int color) {
        return color != 0 && Color.red(color) + Color.green(color) + Color.blue(color) > 690;
    }

    private void refreshCustomSwatch(ChoiceSetting setting, View chip) {
        if (chip instanceof Swatch) ((Swatch) chip).setColor(setting.getCustomColor());
    }

    /**
     * Slides up a color wheel for {@code setting}'s custom option. The color applies live, so
     * the preview above shows it; Cancel (or a tap outside) puts back what was there before.
     *
     * @param onDone runs after the sheet closes either way, to refresh the row
     */
    private void showColorPicker(ChoiceSetting setting, int customIndex, Runnable onDone) {
        Fluid.Palette p = pal();
        final int previousIndex = setting.get();
        final int previousColor = setting.getCustomColor();
        final boolean[] kept = {false};

        LinearLayout content = sheetCard();
        content.addView(sheetTitle("Custom " + setting.title.toLowerCase(java.util.Locale.ROOT)));
        content.addView(sheetText("It shows on the preview as you pick it."));

        // The color as a swatch and an editable hex code, in a field.
        LinearLayout top = new LinearLayout(activity);
        top.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable fieldShape = new GradientDrawable();
        fieldShape.setColor(dark ? 0xFF26262C : 0xFFE9EAEE);
        fieldShape.setCornerRadius(dp(22));
        top.setBackground(fieldShape);
        top.setPadding(dp(8), 0, dp(16), 0);
        View swatch = new View(activity);
        GradientDrawable swatchShape = new GradientDrawable();
        swatchShape.setShape(GradientDrawable.OVAL);
        swatchShape.setStroke(Math.max(1, dp(1)), dark ? 0x29FFFFFF : 0x1F000000);
        swatch.setBackground(swatchShape);
        top.addView(swatch, new LinearLayout.LayoutParams(dp(30), dp(30)));
        EditText hexInput = new EditText(activity);
        hexInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        hexInput.setTextColor(p.text);
        hexInput.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        hexInput.setSingleLine(true);
        hexInput.setBackground(null);
        hexInput.setPadding(0, 0, 0, 0);
        hexInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(7)});
        hexInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
                | android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        hexInput.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
        hexInput.setContentDescription("Hex code");
        LinearLayout.LayoutParams hexLp = new LinearLayout.LayoutParams(dp(96), ViewGroup.LayoutParams.WRAP_CONTENT);
        hexLp.leftMargin = dp(10);
        top.addView(hexInput, hexLp);
        LinearLayout.LayoutParams topLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(44));
        topLp.gravity = Gravity.CENTER_HORIZONTAL;
        topLp.topMargin = dp(14);
        content.addView(top, topLp);

        ColorWheelView wheel = new ColorWheelView(activity);
        LinearLayout.LayoutParams wheelLp = matchWrap();
        wheelLp.setMargins(dp(20), dp(12), dp(20), 0);
        content.addView(wheel, wheelLp);

        ColorWheelView.BrightnessBar brightness = new ColorWheelView.BrightnessBar(activity);
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        barLp.setMargins(dp(20), dp(8), dp(20), 0);
        content.addView(brightness, barLp);
        wheel.attach(brightness);

        // Set while one of the wheel and the hex field updates the other, so it doesn't echo back.
        final boolean[] syncing = {false};
        wheel.setListener((color, fromUser) -> {
            swatchShape.setColor(color);
            if (!syncing[0]) {
                syncing[0] = true;
                hexInput.setText(hex(color));
                if (hexInput.hasFocus()) hexInput.setSelection(hexInput.getText().length());
                syncing[0] = false;
            }
            if (fromUser) {
                // Live, so the preview above follows the wheel.
                setting.setCustomColor(color);
                if (setting.get() != customIndex) setting.set(customIndex);
            }
        });
        hexInput.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
                if (syncing[0]) return;
                String value = s.toString().trim();
                if (value.startsWith("#")) value = value.substring(1);
                if (value.length() != 6) return;
                int color;
                try {
                    color = 0xFF000000 | Integer.parseInt(value, 16);
                } catch (NumberFormatException e) {
                    return;
                }
                syncing[0] = true;
                wheel.setColor(color);
                syncing[0] = false;
                setting.setCustomColor(color);
                if (setting.get() != customIndex) setting.set(customIndex);
            }
        });
        hexInput.setOnEditorActionListener((v, action, event) -> {
            hexInput.clearFocus();
            hideKeyboard(hexInput);
            return true;
        });
        wheel.setColor(previousColor);
        if (previousIndex != customIndex) setting.set(customIndex); // show it in the preview right away

        Runnable[] close = new Runnable[1];
        content.addView(sheetButtons(sheetButton("Cancel", false, () -> close[0].run()),
                sheetButton("Done", true, () -> {
                    kept[0] = true;
                    setting.setCustomColor(wheel.getColor());
                    setting.set(customIndex);
                    if (setting.requiresRestart) markRestartNeeded();
                    close[0].run();
                })));
        // A light dim, so the live preview at the top of the page stays easy to see.
        close[0] = BottomSheet.present(activity, content, 0.15f, dark, false, () -> {
            if (!kept[0]) {
                setting.setCustomColor(previousColor);
                setting.set(previousIndex);
            }
            onDone.run();
        });
    }

    private interface MinutesListener {
        void picked(int minutes);
    }

    /**
     * The sheet a time opens in: a wheel for the hour and one for the minutes on a band, quick
     * picks of the hours around it, Cancel and Done.
     *
     * @param hourOnly just the hour (from {@code minHour} to {@code maxHour}), for hour settings
     */
    private void showTimeSheet(String title, String sub, int minutes, int minHour, int maxHour, boolean hourOnly,
                               MinutesListener done) {
        Fluid.Palette p = pal();
        LinearLayout sheet = sheetCard();
        sheet.addView(sheetTitle(title));
        if (!TextUtils.isEmpty(sub)) sheet.addView(sheetText(sub));

        boolean h24 = DateFormat.is24HourFormat(activity);
        int count = Math.max(1, maxHour - minHour + 1);
        String[] hours = new String[count];
        for (int i = 0; i < count; i++) {
            int h = minHour + i;
            hours[i] = hourOnly ? TimeSetting.format(h * 60)
                    : h24 ? String.format(java.util.Locale.US, "%02d", h)
                    : (h % 12 == 0 ? 12 : h % 12) + (h < 12 ? " AM" : " PM");
        }
        String[] mins = new String[60];
        for (int i = 0; i < 60; i++) mins[i] = String.format(java.util.Locale.US, "%02d", i);

        FrameLayout wheels = new FrameLayout(activity);
        View band = new View(activity);
        band.setBackground(Fluid.pill(p.track));
        wheels.addView(band, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(44), Gravity.CENTER_VERTICAL));
        LinearLayout cols = new LinearLayout(activity);
        cols.setGravity(Gravity.CENTER_VERTICAL);
        int hour = Math.max(minHour, Math.min(maxHour, minutes / 60));
        WheelPicker hourWheel = new WheelPicker(activity, p, hours, hour - minHour);
        hourWheel.setContentDescription("Hour");
        cols.addView(hourWheel, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final WheelPicker minuteWheel = hourOnly ? null : new WheelPicker(activity, p, mins, minutes % 60);
        if (minuteWheel != null) {
            TextView colon = Fluid.text(activity, ":", 28, p.text, Fluid.BOLD);
            colon.setGravity(Gravity.CENTER);
            cols.addView(colon, new LinearLayout.LayoutParams(dp(20), ViewGroup.LayoutParams.WRAP_CONTENT));
            minuteWheel.setContentDescription("Minutes");
            cols.addView(minuteWheel, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        wheels.addView(cols, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER_VERTICAL));
        LinearLayout.LayoutParams wheelsLp = matchWrap();
        wheelsLp.setMargins(dp(16), dp(10), dp(16), 0);
        sheet.addView(wheels, wheelsLp);

        if (minuteWheel != null) {
            // Quick picks: the hours around the one it's at now.
            int[] picks = new int[4];
            String[] labels = new String[4];
            for (int i = 0; i < 4; i++) {
                picks[i] = ((minutes / 60 + i - 2) % 24 + 24) % 24;
                labels[i] = TimeSetting.format(picks[i] * 60);
            }
            Fluid.Segmented quick = new Fluid.Segmented(activity, p, labels, 2, 36, 13);
            quick.setListener(index -> {
                hourWheel.setPicked(picks[index] - minHour, true);
                minuteWheel.setPicked(0, true);
            });
            quick.setContentDescription("Quick picks");
            LinearLayout.LayoutParams quickLp = matchWrap();
            quickLp.setMargins(dp(16), dp(12), dp(16), 0);
            sheet.addView(quick, quickLp);
        }

        Runnable[] close = new Runnable[1];
        sheet.addView(sheetButtons(sheetButton("Cancel", false, () -> close[0].run()),
                sheetButton("Done", true, () -> {
                    int picked = (minHour + hourWheel.picked()) * 60 + (minuteWheel != null ? minuteWheel.picked() : 0);
                    close[0].run();
                    done.picked(picked);
                })));
        close[0] = presentSheet(sheet, dark ? 0.45f : 0.3f);
    }

    // endregion

    // region Help

    /**
     * Slides up a sheet explaining {@code setting}: its name, a short looping demo of what it
     * changes (the patch's real one, when it has demos) and the explanation.
     */
    private void showHelp(PatchSettings patch, Setting setting) {
        Fluid.Palette p = pal();
        LinearLayout sheet = sheetCard();
        sheet.addView(sheetTitle(setting.title));

        View demo = null;
        if (patch != null && patch.demo != null) {
            try {
                demo = patch.demo.create(activity, setting);
            } catch (Throwable t) {
                android.util.Log.e("southstar21", "Demo failed", t);
            }
        }
        if (demo != null) {
            LinearLayout.LayoutParams demoLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(210));
            demoLp.setMargins(dp(16), dp(16), dp(16), 0);
            sheet.addView(demo, demoLp);
            TextView hint = Fluid.text(activity, "Plays on its own. Touch it to try it yourself.", 12, p.sub,
                    Typeface.DEFAULT);
            hint.setGravity(Gravity.CENTER);
            hint.setPadding(dp(24), dp(8), dp(24), 0);
            sheet.addView(hint);
        }

        TextView body = Fluid.text(activity, setting.help, 15, p.text, Typeface.DEFAULT);
        body.setLineSpacing(0, 1.3f);
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        body.setPadding(dp(28), dp(demo != null ? 14 : 10), dp(28), 0);
        sheet.addView(body);

        Runnable[] close = new Runnable[1];
        TextView done = sheetButton("Got it", true, () -> close[0].run());
        LinearLayout.LayoutParams doneLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        doneLp.setMargins(dp(16), dp(20), dp(16), 0);
        sheet.addView(done, doneLp);
        close[0] = presentSheet(sheet, dark ? 0.45f : 0.3f);
    }

    /** Shows {@code content} as the menu's bottom sheet; returns what closes it with its slide down. */
    private Runnable presentSheet(View content, float dimAmount) {
        return BottomSheet.present(activity, content, dimAmount, dark, false, null);
    }

    // endregion

    // region Restart

    /**
     * The floating glass bar at the bottom: how many changes wait for a restart, which ones, and
     * Restart. The same glass bar as Apply in the Glass studio, over the page scrolling under it.
     */
    private View buildRestartBanner() {
        Fluid.Palette kit = Fluid.Palette.of(activity);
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
        restartSummary = Fluid.text(activity, "Some changes apply after Instagram restarts.", 12, kit.sub,
                android.graphics.Typeface.DEFAULT);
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

    /** For changes that can't be undone by switching back, like a reset: the banner stays. */
    private void markRestartNeeded() {
        restartForced = true;
        updateRestartBanner();
    }

    /**
     * Notes a change of {@code setting} from {@code before} to {@code after}. A setting that needs a
     * restart counts in the banner until it's back where it was when first changed here.
     */
    private void trackChange(Setting setting, Object before, Object after) {
        if (!setting.requiresRestart) return;
        if (!restartOriginal.containsKey(setting.key)) restartOriginal.put(setting.key, before);
        if (Objects.equals(restartOriginal.get(setting.key), after)) {
            restartChanged.remove(setting.key);
        } else {
            String name = restartNames.get(setting.key);
            restartChanged.put(setting.key, name != null ? name : setting.title);
        }
        updateRestartBanner();
    }

    private boolean bannerShown;

    private void updateRestartBanner() {
        int count = restartChanged.size();
        boolean show = restartForced || count > 0;
        if (count > 0) {
            restartTitle.setText(count == 1 ? "1 change waits for a restart" : count + " changes wait for a restart");
            restartSummary.setText(TextUtils.join(", ", restartChanged.values()));
        } else {
            restartTitle.setText("Restart required");
            restartSummary.setText("Some changes apply after Instagram restarts.");
        }
        restartBanner.animate().cancel();
        if (restartBanner.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            // Floats as wide as the studio's Apply bar.
            ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) restartBanner.getLayoutParams();
            if (margins.leftMargin != dp(16) || margins.rightMargin != dp(16)) {
                margins.leftMargin = margins.rightMargin = dp(16);
                restartBanner.setLayoutParams(margins);
            }
        }
        if (show && !bannerShown) {
            restartBanner.setVisibility(View.VISIBLE);
            restartBanner.setAlpha(0f);
            restartBanner.setTranslationY(dp(60));
            restartBanner.animate().alpha(1f).translationY(0f).setDuration(460)
                    .setInterpolator(new PathInterpolator(0.25f, 1f, 0.35f, 1f)).start();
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

    // endregion

    // region Undo

    /**
     * The Undo toast: the same floating glass bar as the restart bar, what happened on the left
     * and Undo on a soft pill at the right.
     */
    private View buildUndoBar() {
        Fluid.Palette p = Fluid.Palette.of(activity);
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
        undo.setBackground(Fluid.pill(p.dark ? 0x26FFFFFF : 0xE6FFFFFF));
        undo.setOnClickListener(v -> {
            Runnable action = undoAction;
            // Taken first: a second tap while the bar fades out does nothing.
            undoAction = null;
            hideUndo();
            if (action != null) action.run();
        });
        Fluid.press(undo, 0.96f, 0.96f);
        LinearLayout.LayoutParams undoLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(46));
        undoLp.leftMargin = dp(10);
        bar.addView(undo, undoLp);
        return glass;
    }

    /**
     * How long the Undo bar stays. Four seconds was too short to read the bar and reach for its
     * button, so a late tap found it gone and the reset stayed. Longer still if the phone's
     * accessibility settings ask for more time to act.
     */
    private int undoTimeoutMs() {
        int base = 8000;
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            android.view.accessibility.AccessibilityManager am = (android.view.accessibility.AccessibilityManager)
                    activity.getSystemService(Context.ACCESSIBILITY_SERVICE);
            if (am != null) {
                return Math.max(base, am.getRecommendedTimeoutMillis(base,
                        android.view.accessibility.AccessibilityManager.FLAG_CONTENT_TEXT
                                | android.view.accessibility.AccessibilityManager.FLAG_CONTENT_CONTROLS));
            }
        }
        return base;
    }

    /** Shows {@code message} with an Undo button for {@link #undoTimeoutMs()}. */
    private void showUndo(String message, Runnable undo) {
        undoAction = undo;
        // As far in from the sides as the restart bar.
        FrameLayout.LayoutParams undoLp = (FrameLayout.LayoutParams) undoBar.getLayoutParams();
        if (undoLp.leftMargin != dp(16) || undoLp.rightMargin != dp(16)) {
            undoLp.leftMargin = undoLp.rightMargin = dp(16);
            undoBar.setLayoutParams(undoLp);
        }
        undoText.setText(message);
        root.removeCallbacks(hideUndoLater);
        positionUndoBar();
        undoBar.animate().cancel();
        undoBar.setVisibility(View.VISIBLE);
        undoBar.setAlpha(0f);
        undoBar.setTranslationY(dp(24));
        undoBar.animate().translationY(0f).alpha(1f).setDuration(320).setInterpolator(SHEET_EASE).start();
        root.postDelayed(hideUndoLater, undoTimeoutMs());
    }

    private void hideUndo() {
        root.removeCallbacks(hideUndoLater);
        if (undoBar.getVisibility() != View.VISIBLE) {
            undoAction = null;
            return;
        }
        // Undo still works while the bar is fading out: it's on screen, so a tap on it counts.
        // Showing it again cancels this, end action included.
        undoBar.animate().cancel();
        undoBar.animate().translationY(dp(24)).alpha(0f).setDuration(220).setInterpolator(SHEET_EASE)
                .withEndAction(() -> {
                    undoAction = null;
                    undoBar.setVisibility(View.GONE);
                }).start();
    }

    /**
     * Saves a text field that's being edited, as leaving it does. Rebuilding the page takes the
     * field away, and losing focus then would save its text over what was just reset or restored.
     */
    private void commitFocusedEdit() {
        View focused = root == null ? null : root.findFocus();
        if (focused != null) focused.clearFocus();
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
     * Resets {@code settings} right away, without asking first, and offers to undo it: their
     * stored values are kept until the Undo bar goes.
     */
    private void resetWithUndo(List<Setting> settings, String message, Runnable reset) {
        commitFocusedEdit();
        boolean anyChanged = false;
        for (Setting s : settings) {
            if (s.isChanged()) anyChanged = true;
        }
        if (!anyChanged) {
            Toast.makeText(activity, "Everything here is already at its default.", Toast.LENGTH_SHORT).show();
            return;
        }
        Motion.Snapshot snapshot = new Motion.Snapshot(settings);
        Map<Setting, Object> before = restartValues(settings);
        reset.run();
        // Counted like any other change: a reset that lands back where a setting started leaves the bar.
        for (Map.Entry<Setting, Object> e : before.entrySet()) trackChange(e.getKey(), e.getValue(), currentValue(e.getKey()));
        replaceTop();
        showUndo(message, () -> {
            commitFocusedEdit();
            Map<Setting, Object> reset2 = restartValues(settings);
            snapshot.restore();
            for (Map.Entry<Setting, Object> e : reset2.entrySet()) trackChange(e.getKey(), e.getValue(), currentValue(e.getKey()));
            replaceTop();
        });
    }

    /** The values now of those of {@code settings} that need a restart, to count a reset's changes. */
    private static Map<Setting, Object> restartValues(List<Setting> settings) {
        Map<Setting, Object> values = new java.util.LinkedHashMap<>();
        for (Setting s : settings) if (s.requiresRestart) values.put(s, currentValue(s));
        return values;
    }

    /**
     * Relaunches Instagram: starts its launcher activity in a fresh task while Instagram is still
     * in front, then ends the process, and Android brings that task back up in a new one. An
     * alarm firing the launch after the process is gone counts as a background start, which
     * newer Android versions block.
     */
    public static void restartApp(Context context) {
        Intent launch = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (launch == null) return;
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(launch);
        Runtime.getRuntime().exit(0);
    }

    // endregion

    // region Building blocks

    /** Eases in fast and lands softly, never past where it stops. */
    private static final PathInterpolator SHEET_EASE = new PathInterpolator(0.25f, 1f, 0.35f, 1f);

    /** Asks before something that can't be undone, in the menu's sheet. */
    private void confirm(String title, String message, String action, Runnable onConfirm) {
        LinearLayout sheet = sheetCard();
        sheet.addView(sheetTitle(title));
        sheet.addView(sheetText(message));
        Runnable[] close = new Runnable[1];
        sheet.addView(sheetButtons(sheetButton("Cancel", false, () -> close[0].run()),
                sheetButton(action, true, () -> {
                    close[0].run();
                    onConfirm.run();
                })));
        close[0] = presentSheet(sheet, dark ? 0.45f : 0.3f);
    }

    /** A solid rounded card with a thin light edge, for a group of rows. */
    private LinearLayout cardView() {
        LinearLayout cardView = new LinearLayout(activity);
        cardView.setOrientation(LinearLayout.VERTICAL);
        cardView.setBackground(Fluid.card(activity, pal(), 24));
        cardView.setPadding(0, dp(4), 0, dp(4));
        cardView.setClipToOutline(true);
        return cardView;
    }

    /** A small grey heading over a card; a gap when there's no title. */
    private View sectionHeader(String title) {
        if (TextUtils.isEmpty(title)) {
            View space = new View(activity);
            space.setLayoutParams(new LinearLayout.LayoutParams(1, dp(16)));
            return space;
        }
        TextView header = Fluid.text(activity, title, 14, pal().sub, Fluid.MEDIUM);
        header.setPadding(dp(16), dp(22), dp(16), dp(10));
        return header;
    }

    private View sectionFooter(String value) {
        return footnote(value);
    }

    /** Small print under a card. */
    private TextView footnote(String value) {
        TextView footer = Fluid.text(activity, value, 13, pal().sub, Typeface.DEFAULT);
        footer.setLineSpacing(0, 1.2f);
        footer.setPadding(dp(16), dp(10), dp(16), 0);
        return footer;
    }

    /** The page's big bold title on the left, with a line under it. */
    private View bigTitle(String title, String sub) {
        return bigTitle(title, sub, false);
    }

    /** A page's big title and the line under it, with a "Beta" badge after the title when {@code beta}. */
    private View bigTitle(String title, String sub, boolean beta) {
        Fluid.Palette p = pal();
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(8), dp(4), dp(8), dp(6));
        TextView name = Fluid.title(activity, title, p);
        name.setTag("bar_anchor");
        box.addView(beta ? withBetaBadge(name) : name);
        if (!TextUtils.isEmpty(sub)) {
            TextView line = Fluid.text(activity, sub, 14, p.sub, Typeface.DEFAULT);
            line.setLineSpacing(0, 1.2f);
            line.setPadding(0, dp(8), 0, 0);
            box.addView(line);
        }
        return box;
    }

    private TextView betaBadge() {
        return Fluid.betaBadge(activity, pal());
    }

    /**
     * {@code name} with a "Beta" badge after it on the same line. The name gives way (ellipsizes)
     * before the badge does.
     */
    private View withBetaBadge(TextView name) {
        LinearLayout line = new LinearLayout(activity);
        line.setGravity(Gravity.CENTER_VERTICAL);
        line.addView(name, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, 0f);
        badgeLp.leftMargin = dp(8);
        line.addView(betaBadge(), badgeLp);
        line.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return line;
    }

    private LinearLayout rowContainer(int minHeight) {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(minHeight);
        row.setPadding(dp(16), dp(8), dp(18), dp(8));
        return row;
    }

    /**
     * A setting's row: its icon (a thin line icon, or a patch's tile), then whatever's added after
     * it: the words and a control at the end.
     */
    private LinearLayout settingRow(View lead, int leadDp, int indent) {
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
    private ImageView lineIcon(String kind) {
        return lineIcon(kind, pal().icon);
    }

    private ImageView lineIcon(String kind, int color) {
        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(LineIcons.drawable(activity, kind, color, 22));
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return icon;
    }

    private View iconView(Icons.Glyph glyph, int color, int sizeDp) {
        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(PatchIcons.tile(glyph, color, density, sizeDp));
        icon.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        return icon;
    }

    private ImageView chevron() {
        ImageView chev = new ImageView(activity);
        chev.setImageDrawable(PatchIcons.line("chev", dark ? 0xFF5A5A64 : pal().off, density, 16, 2.4f));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(16), dp(16));
        lp.leftMargin = dp(10);
        chev.setLayoutParams(lp);
        return chev;
    }

    private static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private LinearLayout labels(String title, String summary, boolean singleLineSummary) {
        return labels(title, summary, singleLineSummary, null);
    }

    /** The patch whose settings are being laid out, for the rows' "?" buttons. */
    private PatchSettings helpPatch;

    /**
     * A row's name and the line under it (tagged "row_sub"). With a {@code setting}: a dot after
     * the name while it's changed, and a "?" when it has help.
     */
    private LinearLayout labels(String title, String summary, boolean singleLineSummary, Setting setting) {
        Fluid.Palette p = pal();
        LinearLayout labels = new LinearLayout(activity);
        labels.setOrientation(LinearLayout.VERTICAL);
        TextView name = Fluid.text(activity, title, 16, p.text, Fluid.BOLD);
        if (setting != null) {
            LinearLayout titleRow = new LinearLayout(activity);
            titleRow.setGravity(Gravity.CENTER_VERTICAL);
            titleRow.addView(name, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 0f));
            titleRow.addView(changedDot(setting));
            if (!TextUtils.isEmpty(setting.help) && !(setting instanceof IntSetting
                    && !":00".equals(((IntSetting) setting).unit))) {
                titleRow.addView(helpButton(title, setting));
            }
            labels.addView(titleRow);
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
    private void refreshDots(Setting setting) {
        List<View> list = dots.get(setting.key);
        if (list == null) return;
        boolean changed = setting.isChanged();
        for (View dot : list) {
            dot.animate().cancel();
            if (changed) {
                if (dot.getVisibility() == View.VISIBLE && dot.getAlpha() == 1f) continue;
                dot.setVisibility(View.VISIBLE);
                dot.setAlpha(0f);
                dot.animate().alpha(1f).setDuration(200).setInterpolator(SHEET_EASE).start();
            } else if (dot.getVisibility() == View.VISIBLE) {
                dot.animate().alpha(0f).setDuration(160).setInterpolator(SHEET_EASE)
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
        PatchSettings patch = helpPatch;
        help.setOnClickListener(v -> showHelp(patch, setting));
        help.setBackground(ripple());
        LinearLayout.LayoutParams helpLp = new LinearLayout.LayoutParams(dp(30), dp(30));
        helpLp.leftMargin = dp(2);
        help.setLayoutParams(helpLp);
        return help;
    }

    /** Long pressing a setting's row opens its menu: put just that setting back, or what it does. */
    private void attachLongPress(View row, Setting setting) {
        row.setLongClickable(true);
        row.setOnLongClickListener(v -> {
            v.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
            showSettingMenu(v, setting);
            return true;
        });
    }

    private static Object currentValue(Setting setting) {
        if (setting instanceof BooleanSetting) return ((BooleanSetting) setting).get();
        if (setting instanceof IntSetting) return ((IntSetting) setting).get();
        if (setting instanceof ChoiceSetting) return ((ChoiceSetting) setting).get();
        if (setting instanceof TimeSetting) return ((TimeSetting) setting).get();
        if (setting instanceof StringSetting) return ((StringSetting) setting).get();
        return null;
    }

    /** What a setting goes back to, in words, e.g. "83%" or "On". */
    private static String defaultText(Setting setting) {
        if (setting instanceof BooleanSetting) return ((BooleanSetting) setting).getDefault() ? "On" : "Off";
        if (setting instanceof IntSetting) {
            IntSetting s = (IntSetting) setting;
            return format(s, s.getDefault());
        }
        if (setting instanceof ChoiceSetting) {
            ChoiceSetting s = (ChoiceSetting) setting;
            return s.labels[s.getDefault()];
        }
        return null;
    }

    /** A setting's value now, in words, e.g. "60 min", "23:00" or "Off". */
    private static String nowText(Setting setting) {
        if (setting instanceof BooleanSetting) return ((BooleanSetting) setting).get() ? "On" : "Off";
        if (setting instanceof IntSetting) return format((IntSetting) setting, ((IntSetting) setting).get());
        if (setting instanceof ChoiceSetting) return choiceLabel((ChoiceSetting) setting, ((ChoiceSetting) setting).get());
        if (setting instanceof TimeSetting) return TimeSetting.format(((TimeSetting) setting).get());
        if (setting instanceof StringSetting) {
            String value = ((StringSetting) setting).get();
            return TextUtils.isEmpty(value) ? null : "\u201C" + value + "\u201D";
        }
        return null;
    }

    /** A row's menu, in the sheet: put this one setting back to its default, or see what it does. */
    private void showSettingMenu(View row, Setting setting) {
        boolean changed = setting.isChanged();
        String target = defaultText(setting);
        String now = nowText(setting);
        LinearLayout sheet = sheetCard();
        sheet.addView(sheetTitle(setting.title));
        sheet.addView(sheetText(changed
                ? (now != null ? "Set to " + now + ". " : "Changed. ") + (target != null ? "Its default is " + target + "." : "")
                : (now != null ? "At its default, " + now + "." : "At its default.")));
        Runnable[] close = new Runnable[1];
        TextView reset = sheetButton(changed ? (target != null ? "Reset to " + target : "Reset") : "Reset", true, () -> {
            Object before = currentValue(setting);
            setting.reset();
            trackChange(setting, before, currentValue(setting));
            close[0].run();
            replaceTop();
        });
        if (!changed) {
            reset.setEnabled(false);
            reset.setAlpha(0.4f);
        }
        PatchSettings patch = helpPatch;
        TextView other = !TextUtils.isEmpty(setting.help)
                ? sheetButton("What it does", false, () -> {
                    close[0].run();
                    // Once this sheet is down, not over it while it slides away.
                    root.postDelayed(() -> showHelp(patch, setting), 280);
                })
                : sheetButton("Cancel", false, () -> close[0].run());
        sheet.addView(sheetButtons(other, reset));
        close[0] = presentSheet(sheet, dark ? 0.45f : 0.3f);
    }

    /** A line between rows, from {@code leftDp} in (where the row's words start) to 20 from the right. */
    private View dividerView(int leftDp) {
        View line = new View(activity);
        line.setBackgroundColor(pal().div);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Math.max(1, Math.round(density)));
        lp.leftMargin = dp(leftDp);
        lp.rightMargin = dp(20);
        line.setLayoutParams(lp);
        return line;
    }

    /** A line between rows, past the icon when the rows have one. */
    private View dividerView(boolean pastIcon) {
        return dividerView(pastIcon ? 60 : 20);
    }

    /** A soft highlight while pressed, fading out after. */
    private android.graphics.drawable.Drawable ripple() {
        android.graphics.drawable.StateListDrawable highlight = new android.graphics.drawable.StateListDrawable();
        highlight.addState(new int[]{android.R.attr.state_pressed}, new ColorDrawable(dark ? 0x14FFFFFF : 0x1A78788C));
        highlight.addState(new int[]{}, new ColorDrawable(Color.TRANSPARENT));
        highlight.setExitFadeDuration(200);
        return highlight;
    }

    /** Dips a row's icon a little while the row is pressed, easing back to its size on release. */
    private static void squeezeOnPress(View row, View icon) {
        row.setOnTouchListener((v, event) -> {
            int action = event.getActionMasked();
            if (action == android.view.MotionEvent.ACTION_DOWN) {
                icon.animate().scaleX(0.92f).scaleY(0.92f).setDuration(120).setInterpolator(SHEET_EASE).start();
            } else if (action == android.view.MotionEvent.ACTION_UP || action == android.view.MotionEvent.ACTION_CANCEL) {
                icon.animate().scaleX(1f).scaleY(1f).setDuration(280).setInterpolator(SHEET_EASE).start();
            }
            return false;
        });
    }

    private TextView text(String value, int sp, int color, boolean bold) {
        TextView view = Fluid.text(activity, value, sp, color, bold ? Fluid.BOLD : Typeface.DEFAULT);
        view.setIncludeFontPadding(true);
        return view;
    }

    /** A full width pill button: the accent for the main action, a soft grey for the others. */
    private TextView pillButton(String label, boolean primary, Runnable action) {
        TextView b = Fluid.button(activity, pal(), label, primary, action);
        if (!primary) b.setBackground(Fluid.pill(pal().idle));
        return b;
    }

    // Sheets, from the kit's parts (BottomSheet): a grabber, a centered title and a line under it,
    // what the sheet is for, then two pills.

    /** A sheet's card, with its grabber, to fill and hand to {@link #presentSheet}. */
    private LinearLayout sheetCard() {
        return BottomSheet.card(activity, pal());
    }

    private TextView sheetTitle(String s) {
        return BottomSheet.title(activity, pal(), s);
    }

    private TextView sheetText(String s) {
        return BottomSheet.note(activity, pal(), s);
    }

    private TextView sheetButton(String label, boolean primary, Runnable action) {
        return primary ? Fluid.button(activity, pal(), label, true, action) : BottomSheet.plain(activity, pal(), label, action);
    }

    /** Two buttons side by side at the bottom of a sheet. */
    private View sheetButtons(View left, View right) {
        return BottomSheet.buttons(activity, left, right);
    }

    private void setEnabled(List<View> views, boolean enabled) {
        for (View view : views) {
            view.animate().alpha(enabled ? 1f : 0.4f).setDuration(180).setInterpolator(SHEET_EASE).start();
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

    /** The first sentence of the description, for the list. */
    private static String shortDescription(PatchSettings patch) {
        String d = patch.description;
        if (TextUtils.isEmpty(d)) return null;
        int end = d.indexOf(". ");
        return end > 0 ? d.substring(0, end + 1) : d;
    }

    private static String format(IntSetting setting, int value) {
        if (setting.unit == null) return String.valueOf(value);
        // An hour of the day, shown like the times picked with a time picker: "4:00 AM" or "4:00".
        if (":00".equals(setting.unit)) return TimeSetting.format(value * 60);
        // Units like "%" or "×" go straight after the number.
        boolean attached = "%".equals(setting.unit) || setting.unit.startsWith(":") || "×".equals(setting.unit);
        return attached ? value + setting.unit : value + " " + setting.unit;
    }

    private int dp(int value) {
        return Math.round(value * density);
    }

    // endregion
}
