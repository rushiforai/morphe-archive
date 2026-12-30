package app.southstar21.extension.instagram.menu;

import static app.southstar21.extension.instagram.menu.MenuSearch.searchIndex;

import app.southstar21.extension.instagram.liquidglass.BarCard;
import static app.southstar21.extension.instagram.menu.MenuUndo.restartValues;

import android.animation.TimeInterpolator;
import android.app.Activity;
import android.app.Dialog;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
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

import app.southstar21.extension.instagram.PatchRegistry;
import app.southstar21.extension.shared.settings.BottomSheet;
import app.southstar21.extension.shared.settings.ColorMath;
import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Icons;
import app.southstar21.extension.shared.settings.Motion;
import app.southstar21.extension.shared.settings.RestartSplash;
import app.southstar21.extension.shared.settings.SystemColors;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import app.southstar21.extension.instagram.Health;
import app.southstar21.extension.instagram.InstagramHooks;
import app.southstar21.extension.instagram.compat.Compatibility;
import app.southstar21.extension.instagram.compat.Overlaps;
import app.southstar21.extension.instagram.liquidglass.GlassPresets;
import app.southstar21.extension.instagram.menu.Changelog;
import app.southstar21.extension.instagram.menu.CompatTiles;
import app.southstar21.extension.instagram.menu.MenuPages;
import app.southstar21.extension.instagram.menu.MenuRows;
import app.southstar21.extension.instagram.menu.MenuSearch;
import app.southstar21.extension.instagram.menu.MenuSheets;
import app.southstar21.extension.instagram.menu.MenuUndo;
import app.southstar21.extension.instagram.menu.SettingsMenu;
import app.southstar21.extension.instagram.menu.WhatsNew;
import app.southstar21.extension.instagram.settings.ActionSetting;
import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.ChoiceSetting;
import app.southstar21.extension.instagram.settings.IntSetting;
import app.southstar21.extension.instagram.settings.MenuLanguage;
import app.southstar21.extension.instagram.settings.PatchSettings;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.instagram.settings.Settings;
import app.southstar21.extension.instagram.settings.StringSetting;
import app.southstar21.extension.instagram.settings.TimeSetting;
import app.southstar21.extension.instagram.ui.LineIcons;
import app.southstar21.extension.instagram.ui.Logo;
import app.southstar21.extension.instagram.ui.PatchIcons;
import app.southstar21.extension.instagram.ui.Restart;
import app.southstar21.extension.instagram.ui.StatusNote;
import app.southstar21.extension.instagram.ui.StoppedNote;
import app.southstar21.extension.shared.community.Community;
import app.southstar21.extension.shared.settings.Tr;

/**
 * Full-screen southstar21 Patches menu.
 * <p>
 * The first page lists every included patch; tapping one slides in that patch's own page
 * with its on/off switch and settings. Built from plain views so it needs no resources or
 * manifest entries.
 */
@SuppressWarnings("deprecation")
public final class SettingsMenu {
    static final int GREEN = SystemColors.GREEN_LIGHT;
    static final int RED = SystemColors.RED_LIGHT;
    static final int ORANGE = SystemColors.ORANGE_LIGHT;
    private static final int PURPLE = SystemColors.PURPLE_LIGHT;
    /** Bug reports' own color, as on their tile. */
    private static final int BUG_RED = 0xFFE5484D;
    private static final int IDEA_ORANGE = 0xFFE8590C;
    static final long PUSH_MS = 320;

    final Activity activity;
    final float density;
    final boolean dark;

    Dialog dialog;
    FrameLayout root;
    FrameLayout pages;
    View restartBanner;
    private TextView restartTitle, restartSummary;
    /** Shown since a reset or a fix on the Compatibility page, which can't be undone by switching back. */
    private static boolean restartForced;
    // Static: a change still waits for a restart after the menu is closed and opened again.
    /** Each restart setting's value when it was first changed, by key. */
    private static final Map<String, Object> restartOriginal = new HashMap<>();
    /** Restart settings now different from that value: key to the name shown in the banner. */
    private static final Map<String, String> restartChanged = new LinkedHashMap<>();
    /** The menu that is open or opening, so a second tap on the button doesn't stack another. */
    private static java.lang.ref.WeakReference<SettingsMenu> current;
    /** Names for the banner where a setting's own title says too little, e.g. a patch's "Enabled". */
    final Map<String, String> restartNames = new HashMap<>();
    /** The "changed" dots on screen, by setting key. */
    private final Map<String, List<View>> dots = new HashMap<>();
    /** What's typed in search, kept so the page comes back with it after opening a result. */
    String searchQuery = "";
    /** A setting to scroll to and make glow on the next page pushed, after picking it in search. */
    String pendingReveal;
    /** The icon of the row just tapped, flown into the next page's header. */
    View sharedIcon;
    /** The system's predictive back callback (API 34+), registered while a page can be popped. */
    private Object backCallback;
    private boolean backRegistered;
    /** The views of the page being dragged back by the predictive back gesture. */
    private View backTop, backBelow;
    /** Open pages, the list at the bottom. */
    private final ArrayDeque<Page> stack = new ArrayDeque<>();
    /** Set while a page slides, so a quick second tap or back press can't mix up the pages. */
    boolean animating;
    /** Where the menu was opened from. Only the first page's close button reads it, and that one says "Close". */
    String rootBackLabel;
    /** Instagram's own views, slid along as the menu slides in or out over them. */
    private final List<View> behind = new ArrayList<>();
    /** Shades Instagram while the menu covers it. */
    private View scrim;
    boolean closing;

    /** A page and how to rebuild it, so the list can refresh when you come back to it. */
    interface Page {
        View build();
    }

    /**
     * A page that slides back in as it was left and is built again once it's still, for pages
     * that are heavy to build and draw: Community's, whose bar previews would otherwise all
     * draw their glass again right as the page slides in.
     */
    interface LatePage extends Page {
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
        menu.open();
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
            if (closed) return;
            if (pages != null && pages.isAttachedToWindow() && !animating && !stack.isEmpty()) pageBuilders.openTheme(id);
            else if (tries > 0) showTheme(handler, id, tries - 1);
        }, tries == 25 ? 450 : 120);
    }

    /** Where the menu was when its screen was rebuilt (a theme or font change): "" for Home, else a patch's name. */
    private static String resumePage;
    private static long resumeAt;

    /**
     * After Instagram's screen is rebuilt with the menu open (dark or light mode, font size or
     * display size changed), opens the menu again where it was, so the change doesn't lose the place.
     */
    public static void resume(Activity activity) {
        String page = resumePage;
        if (page == null) return;
        resumePage = null;
        if (System.currentTimeMillis() - resumeAt > 15_000) return;
        try {
            Settings.init(activity);
            for (PatchSettings patch : PatchRegistry.includedPatches()) {
                if (patch.title.equals(page)) {
                    showPatch(activity, patch);
                    return;
                }
            }
            show(activity, null);
        } catch (Throwable t) {
            android.util.Log.e(InstagramHooks.TAG, "Menu didn't reopen", t);
        }
    }

    /** Opens the menu on the changelog, with the patch list behind it. */
    public static void showChangelog(Activity activity) {
        Settings.init(activity);
        SettingsMenu menu = new SettingsMenu(activity);
        menu.startOnChangelog = true;
        menu.open();
    }

    private boolean startOnChangelog;
    /** Set once the menu is gone (or couldn't open), which lets another one open. */
    private boolean closed;

    /** Opens the menu on {@code patch}'s page, with the patch list behind it. */
    public static void showPatch(Activity activity, PatchSettings patch) {
        Settings.init(activity);
        SettingsMenu menu = new SettingsMenu(activity);
        menu.startOnPatch = patch;
        menu.open();
    }

    private PatchSettings startOnPatch;

    /**
     * Opens the menu on a new report about a crash, about the patch titled {@code patch} (null:
     * none it points at), with the patch list behind it. For the crash banner: a crash on the
     * Profile tab takes the menu's own button with it.
     */
    public static void showBugReport(Activity activity, String patch) {
        Settings.init(activity);
        SettingsMenu menu = new SettingsMenu(activity);
        menu.startOnReport = true;
        menu.reportPatch = patch;
        menu.open();
    }

    private boolean startOnReport;
    private String reportPatch;

    /** The menu's parts, each in its own class. */
    final MenuPages pageBuilders = new MenuPages(this);
    final MenuRows rowKit = new MenuRows(this);
    final MenuSearch searchPage = new MenuSearch(this);
    final MenuSheets sheets = new MenuSheets(this);
    final MenuUndo undoStack = new MenuUndo(this);
    final CrashLogs crashLogs = new CrashLogs(this);
    final StylePages stylePages = new StylePages(this);
    final AboutPage about = new AboutPage(this);

    private SettingsMenu(Activity activity) {
        this.activity = activity;
        // The phone's, Instagram's or the picked language, read again each time the menu opens.
        app.southstar21.extension.instagram.settings.MenuLanguage.apply(activity);
        this.density = activity.getResources().getDisplayMetrics().density;
        int mode = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        boolean night = mode == Configuration.UI_MODE_NIGHT_YES;
        this.dark = night;
        // The menu's switches and sliders follow the bar: glass with the Liquid Glass bar, Material
        // with an Expressive one, solid with the solid one (or without the bar's patch).
        Fluid.setControlStyle(() -> app.southstar21.extension.instagram.liquidglass.LiquidGlassNavBarPatch.isIncluded()
                && !app.southstar21.extension.instagram.liquidglass.LiquidGlassNavBarPatch.solidChosen());
        // And their color is the user's: Look's accent while Look is on, else an Expressive bar's,
        // else the menu's blue.
        android.content.Context appContext = activity.getApplicationContext();
        java.util.function.BooleanSupplier look = () -> app.southstar21.extension.instagram.look.LookPatch.isIncluded()
                && app.southstar21.extension.instagram.look.LookPatch.SETTINGS.enabled.get();
        Fluid.setAccentSource(() -> look.getAsBoolean()
                ? app.southstar21.extension.instagram.look.LookSettings.read(appContext).accent
                : app.southstar21.extension.instagram.liquidglass.ExpressiveColors.menuAccent(appContext, night));
        app.southstar21.extension.instagram.liquidglass.ExpressiveColors.forgetControls();
        Fluid.setMaterialControls(theme -> app.southstar21.extension.instagram.liquidglass.ExpressiveColors
                .controls(appContext, theme, look.getAsBoolean()));
    }

    /**
     * Takes a picture of Instagram first, so the zoom behind the menu moves a picture: zooming
     * Instagram itself makes it draw its whole screen, glass bar and all, on every frame.
     */
    private void open() {
        SettingsMenu other = current != null ? current.get() : null;
        if (other != null && other != this && !other.closed) return;
        current = new java.lang.ref.WeakReference<>(this);
        Window app = activity.getWindow();
        View decor = app != null ? app.getDecorView() : null;
        if (decor != null && decor.getWidth() > 0 && decor.getHeight() > 0) {
            try {
                android.graphics.Bitmap shot = android.graphics.Bitmap.createBitmap(decor.getWidth(), decor.getHeight(),
                        android.graphics.Bitmap.Config.ARGB_8888);
                android.view.PixelCopy.request(app, shot,
                        result -> open(result == android.view.PixelCopy.SUCCESS ? shot : null),
                        new android.os.Handler(android.os.Looper.getMainLooper()));
                return;
            } catch (Throwable ignored) {
            }
        }
        open(null);
    }

    /** The picture of Instagram behind the menu, zoomed in its place; null when there's none. */
    private ImageView backdrop;

    private void open(android.graphics.Bitmap shot) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            closed = true;
            if (shot != null) shot.recycle();
            return;
        }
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
        Window app = activity.getWindow();
        if (backdrop != null) {
            behind.add(backdrop);
        } else if (app != null && app.getDecorView() instanceof ViewGroup) {
            ViewGroup decor = (ViewGroup) app.getDecorView();
            for (int i = 0; i < decor.getChildCount(); i++) behind.add(decor.getChildAt(i));
        }
        dialog.setOnDismissListener(d -> {
            closed = true;
            wakeBar();
            if (!closing && activity.isChangingConfigurations() && pages != null && pages.getChildCount() > 0) {
                Object tag = pages.getChildAt(pages.getChildCount() - 1).getTag();
                resumePage = tag instanceof String && ((String) tag).startsWith("page:")
                        ? ((String) tag).substring(5) : "";
                resumeAt = System.currentTimeMillis();
            }
            // The picture of Instagram is about 10MB: let it go with the menu.
            if (backdrop != null) {
                android.graphics.drawable.Drawable shown = backdrop.getDrawable();
                backdrop.setImageDrawable(null);
                if (shown instanceof android.graphics.drawable.BitmapDrawable) {
                    ((android.graphics.drawable.BitmapDrawable) shown).getBitmap().recycle();
                }
            }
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
        push(pageBuilders::buildPatchList, false);
        if (startOnChangelog) push(pageBuilders::buildChangelogPage, false);
        if (startOnPatch != null) {
            PatchSettings patch = startOnPatch;
            push(() -> pageBuilders.buildPatchPage(patch), false);
        }
        if (startOnReport) {
            // Once the menu is up, as a tap on Report a bug would: a page built before the menu's
            // window has its insets sits under the status bar.
            String patch = reportPatch;
            root.postDelayed(() -> {
                if (!closed) pageBuilders.reportCrash(patch);
            }, OPEN_MS);
        }
        // The first page's rows arrive one by one as the menu grows open, like any page opened later.
        cascadeTopPage(OPEN_MS / 4);
        root.setAlpha(0f);
        // Recreated under it (a new system theme): the menu goes with its activity, not leaked.
        BottomSheet.dismissWithActivity(activity, dialog);
        dialog.show();
        updateBackCallback();
        // A change from an earlier visit still waits for its restart.
        if (restartForced || !restartChanged.isEmpty()) updateRestartBanner();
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
    /** Where the menu grows from, in the shell, worked out each frame of the animation. */
    private final android.graphics.RectF from = new android.graphics.RectF();
    private float frameRadius;

    /** How far the menu has slid in: 0 off to the right, 1 covering Instagram. */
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
        if (old == null || app == null) {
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

    /**
     * A copy of part of Instagram as it was when the menu opened over it, {@code rect} in its
     * window's pixels, or null if there's no picture of it (the menu isn't open, or it's gone).
     */
    public static android.graphics.Bitmap copyOfApp(android.graphics.Rect rect) {
        try {
            SettingsMenu menu = current != null ? current.get() : null;
            if (menu == null || menu.backdrop == null) return null;
            android.graphics.drawable.Drawable d = menu.backdrop.getDrawable();
            if (!(d instanceof android.graphics.drawable.BitmapDrawable)) return null;
            android.graphics.Bitmap shot = ((android.graphics.drawable.BitmapDrawable) d).getBitmap();
            if (shot == null || shot.isRecycled()) return null;
            android.graphics.Rect r = new android.graphics.Rect(rect);
            if (!r.intersect(0, 0, shot.getWidth(), shot.getHeight()) || r.isEmpty()) return null;
            return android.graphics.Bitmap.createBitmap(shot, r.left, r.top, r.width(), r.height());
        } catch (Throwable t) {
            return null;
        }
    }

    private void copyBackdrop(Window app, View decor, Runnable then) {
        try {
            android.graphics.Bitmap shot = android.graphics.Bitmap.createBitmap(decor.getWidth(), decor.getHeight(),
                    android.graphics.Bitmap.Config.ARGB_8888);
            android.view.PixelCopy.request(app, shot, result -> {
                if (result == android.view.PixelCopy.SUCCESS) {
                    android.graphics.drawable.Drawable before = backdrop.getDrawable();
                    backdrop.setImageBitmap(shot);
                    // The old picture is let go once the new one has been drawn over it.
                    if (before instanceof android.graphics.drawable.BitmapDrawable) {
                        android.graphics.Bitmap old = ((android.graphics.drawable.BitmapDrawable) before).getBitmap();
                        backdrop.postDelayed(old::recycle, 500);
                    }
                } else {
                    shot.recycle();
                }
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
    void close() {
        closeThen(null);
    }

    /** {@link #close}, then runs {@code then} once the menu is gone (or right away if it's going already). */
    void closeThen(Runnable then) {
        if (closing) {
            if (then != null) root.postDelayed(then, 460);
            return;
        }
        closing = true;
        endFlight();
        updateBackCallback();
        searchPage.hideKeyboard(root);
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
        lp.setMargins(dp(16), 0, dp(16), dp(12));
        root.addView(restartBanner, lp);
        restartBanner.setVisibility(View.GONE);

        undoStack.undoBar = undoStack.buildUndoBar();
        FrameLayout.LayoutParams undoLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        undoLp.setMargins(dp(16), 0, dp(16), dp(12));
        root.addView(undoStack.undoBar, undoLp);
        undoStack.undoBar.setVisibility(View.GONE);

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

    void push(Page page, boolean animate) {
        View from = sharedIcon;
        sharedIcon = null;
        if (animating) return;
        endFlight();
        View previous = pages.getChildCount() > 0 ? pages.getChildAt(pages.getChildCount() - 1) : null;
        boolean keep = stack.peek() instanceof LatePage;
        // Search's keyboard doesn't stay up over the page one of its rows opens.
        if (previous != null) searchPage.hideKeyboard(previous);
        View view = page.build();
        stack.push(page);
        pages.addView(view);
        updateBackCallback();
        String reveal = pendingReveal;
        pendingReveal = null;
        if (reveal != null) view.postDelayed(() -> searchPage.revealSetting(view, reveal), animate ? PUSH_MS : 60);
        if (previous != null && !animate) {
            // Put the page under away at once, so it doesn't stay drawn (and listening) beneath the new one.
            stash(previous, keep);
        }
        if (!animate || previous == null) return;
        // The rows follow the page in, one by one (only on a forward open, never on back or a rebuild).
        if (reveal == null) cascadeTopPage(PUSH_MS / 5);
        if (from != null) flyIconAfterLayout(view, from, view.findViewWithTag("shared_icon"));

        float width = pages.getWidth() > 0 ? pages.getWidth() : activity.getResources().getDisplayMetrics().widthPixels;
        view.setTranslationX(slide() * width);
        view.setElevation(dp(2));
        animating = true;
        // Live bars on the page start as the slide settles, not during it.
        BarCard.slideEndsAt = android.os.SystemClock.uptimeMillis() + PUSH_MS;
        view.animate().translationX(0f).setDuration(PUSH_MS).setInterpolator(ease())
                .withEndAction(this::animationDone).start();
        previous.animate().translationX(-slide() * width * 0.3f).alpha(0.6f).setDuration(PUSH_MS).setInterpolator(ease())
                .withEndAction(() -> stash(previous, keep)).start();
    }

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
    /** The page sliding away on a back press: a rebuild in that time belongs to the page under it. */
    private View leaving;

    private void animationDone() {
        animating = false;
        if (backQueued) {
            backQueued = false;
            if (!pop()) close();
        }
    }

    /** @return false if already on the first page. */
    boolean pop() {
        if (animating) {
            // Back while a page slides: kept, and done once it has landed.
            backQueued = true;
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
        // Back out of search with the top button: the keyboard goes with the page.
        searchPage.hideKeyboard(top);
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
                    if (leaving == top) leaving = null;
                    animationDone();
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
        page.setTranslationX(-slide() * Math.max(pages.getWidth(), page.getWidth()));
        page.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
    }

    /** Shows a page put away by {@link #stash}, where a page under the top one sits. */
    private void unstash(View page) {
        page.setVisibility(View.VISIBLE);
        page.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
        float under = -slide() * pages.getWidth() * 0.3f;
        if (slide() * page.getTranslationX() < slide() * under) page.setTranslationX(under);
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

    static ScrollView findScroll(ViewGroup group) {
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
        // Moving on (a push, Back, a close) finishes a page fade first, so only one page is there.
        endReplaceFade();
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
        endFlight();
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
        backBelow.setTranslationX(-slide() * width * 0.3f * (1f - eased * 0.6f));
        backBelow.setAlpha(0.6f + 0.25f * eased);
    }

    private void cancelBackDrag() {
        View top = backTop, below = backBelow;
        backTop = backBelow = null;
        if (top == null) return;
        stay(top);
        float width = pages.getWidth();
        top.animate().scaleX(1f).scaleY(1f).translationX(0f).setDuration(Motion.BASE).setInterpolator(ease())
                .withEndAction(() -> {
                    top.setClipToOutline(false);
                    top.setOutlineProvider(android.view.ViewOutlineProvider.BACKGROUND);
                }).start();
        below.animate().translationX(-slide() * width * 0.3f).alpha(0.6f).setDuration(Motion.BASE).setInterpolator(ease())
                .withEndAction(() -> stash(below, lateUnder())).start();
    }

    /** The kit's colors for this theme, made again only when a page is refreshed in place. */
    private Fluid.Palette palette;

    Fluid.Palette pal() {
        if (palette == null) palette = new Fluid.Palette(dark);
        return palette;
    }

    /** The style changed, and with it perhaps the menu's own color: read again the next time it's needed. */
    void forgetColors() {
        palette = null;
        if (restartBar != null) addRestartButton(pal());
    }

    /** Refreshes the page if the menu's own color changed, e.g. with the color picked for the bar. */
    void refreshColors() {
        int was = pal().accent;
        palette = null;
        if (pal().accent != was) pages.postDelayed(this::refreshTop, 200);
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
        icon.setImageDrawable(PatchIcons.line(kind, p.icon, density, 22, 2f));
        b.addView(icon, new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
        b.setContentDescription(Tr.t(description));
        b.setClickable(true);
        b.setFocusable(true);
        b.setOnClickListener(v -> {
            v.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK);
            action.run();
        });
        dipOnPress(b, b, 0.92f);
        // Touches just around it count too, up to 48dp.
        Fluid.reach(b);
        return b;
    }

    /** {@code target} dips to {@code scale} while {@code touched} is held and eases back to its size. */
    @android.annotation.SuppressLint("ClickableViewAccessibility")
    static void dipOnPress(View touched, View target, float scale) {
        touched.setOnTouchListener((v, e) -> {
            int action = e.getActionMasked();
            if (action == android.view.MotionEvent.ACTION_DOWN) {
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
    View shell(String backLabel, boolean close, String barTitle, LinearLayout content, View pinned,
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
                : topButton("back", backLabel != null ? Tr.f("Back to %s", Tr.t(backLabel)) : "Back", () -> {
                    if (!pop()) close();
                });
        bar.addView(back, new FrameLayout.LayoutParams(dp(44), dp(44), Gravity.START | Gravity.CENTER_VERTICAL));

        int right = 0;
        if (actions.length > 0) {
            LinearLayout row = new LinearLayout(activity);
            row.setGravity(Gravity.CENTER_VERTICAL);
            for (int i = 0; i < actions.length; i++) {
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(44), dp(44));
                if (i > 0) lp.setMarginStart(dp(8));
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
            titleLp.setMarginStart(dp(44 + 12));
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

    // Home: everything under the logo.

    /**
     * The first page under its logo: the version, search, Community, the patches with their
     * colored icons, then Compatibility, App and Updates.
     */
    void buildHome(LinearLayout list, float logoUnit) {
        Fluid.Palette p = pal();
        String version = app.southstar21.extension.instagram.BuildConfig.PATCHES_VERSION;
        TextView versionLine = Fluid.text(activity, version.startsWith("v") ? version : "v" + version, 12, p.sub,
                Typeface.DEFAULT);
        // The small title fades into the top bar once this has scrolled under it.
        versionLine.setTag("bar_anchor");
        versionLine.setGravity(Gravity.CENTER);
        versionLine.setPadding(dp(4), 0, dp(4), dp(2));
        list.addView(versionLine, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        int searchable = searchIndex().size();
        if (searchable > 0) {
            View search = searchPill(Tr.n(searchable, "Search 1 setting", "Search %s settings"));
            LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
            searchLp.topMargin = dp(14);
            list.addView(search, searchLp);
        }

        // How all of Instagram looks: what most open the menu for.
        if (StylePages.available()) {
            list.addView(homeHeading(null));
            list.addView(stylePages.homeCard());
        }

        // The menu's language next, so it's found without reading the rest.
        list.addView(homeHeading(null));
        LinearLayout language = homeCard();
        language.addView(languageRow());
        list.addView(language);

        // Community next, above the patches.
        list.addView(homeHeading("Community"));
        LinearLayout community = homeCard();
        community.addView(communityRow());
        community.addView(homeDivider(true));
        community.addView(reportRow());
        community.addView(homeDivider(true));
        community.addView(suggestRow());
        // Here, with or without the Community patch: the crashes and their logs.
        community.addView(homeDivider(true));
        community.addView(crashLogsRow());
        list.addView(community);

        // The ones that make up the look have their rows on the Style page.
        List<PatchSettings> included = PatchRegistry.includedPatches(), patches = new ArrayList<>(included);
        patches.removeAll(StylePages.patches());
        if (included.isEmpty()) {
            list.addView(homeHeading(null));
            LinearLayout empty = homeCard();
            TextView message = Fluid.text(activity, "No patches with settings are included in this build.", 15, p.sub,
                    Typeface.DEFAULT);
            message.setPadding(dp(20), dp(16), dp(20), dp(16));
            empty.addView(message);
            list.addView(empty);
        } else if (!patches.isEmpty()) {
            int on = 0;
            for (PatchSettings patch : patches) if (patch.enabled.get()) on++;
            list.addView(homeHeading(patches.size() < included.size() ? "Other patches" : "Installed patches"));
            LinearLayout patchCard = homeCard();
            for (int i = 0; i < patches.size(); i++) {
                PatchSettings patch = patches.get(i);
                if (i > 0) patchCard.addView(homeDivider(true));
                View row = homeRow(PatchIcons.tile(patch, density, 34), true, patch.title, patch.beta,
                        StoppedNote.any(patch.title), shortDescription(patch), patch.stateWord(), p.text, true, () -> {
                            if (patch.studioIsPage) pageBuilders.openStudio(patch, null);
                            else push(() -> pageBuilders.buildPatchPage(patch), true);
                        });
                // My status message on it, if any, under its description.
                View status = StatusNote.homeLine(activity, p, patch.title);
                View words = status != null ? ((ViewGroup) row).getChildAt(1) : null;
                if (words instanceof LinearLayout) ((LinearLayout) words).addView(status);
                patchCard.addView(row);
            }
            list.addView(patchCard);
            list.addView(homeFootnote(Tr.f(patches.size() == 1
                    ? "%1$s of %2$s patch on. Patches not selected in Morphe Manager aren't listed."
                    : "%1$s of %2$s patches on. Patches not selected in Morphe Manager aren't listed.", on, patches.size())));
        }

        list.addView(homeHeading("Compatibility"));
        LinearLayout compat = homeCard();
        compat.addView(homeCompatibilityRow(Compatibility.Source.HUSHGRAM));
        compat.addView(homeDivider(true));
        compat.addView(homeCompatibilityRow(Compatibility.Source.PIKO));
        list.addView(compat);

        list.addView(homeHeading("App"));
        LinearLayout app = homeCard();
        if (Community.healthShown()) {
            app.addView(healthRow());
            app.addView(homeDivider(false));
        }
        View performance = homeRow(PatchIcons.line("bolt", p.icon, density, 22), false, "Performance",
                Performance.LINE, null, p.text, true, () -> push(pageBuilders::buildPerformancePage, true));
        app.addView(wholeLine(performance));
        app.addView(homeDivider(false));
        app.addView(about.row());
        app.addView(homeDivider(false));
        app.addView(restartRow());
        if (!included.isEmpty()) {
            app.addView(homeDivider(false));
            app.addView(resetAllRow());
        }
        list.addView(app);

        // Last: what's new after updates, and every change so far.
        list.addView(homeHeading("Updates"));
        LinearLayout updates = homeCard();
        updates.addView(rowKit.switchRow(WhatsNew.SHOW, WhatsNew.SHOW.title, WhatsNew.SHOW.summary, null));
        updates.addView(homeDivider(false));
        String installed = Changelog.installed();
        updates.addView(homeRow(PatchIcons.line("news", p.icon, density, 22), false, "Changelog", null,
                installed.startsWith("v") ? installed : "v" + installed, p.text, true,
                () -> push(pageBuilders::buildChangelogPage, true)));
        list.addView(updates);
    }

    /** The App card's Health row, on Home and in search: "All working", or how many stopped, in orange. */
    View healthRow() {
        Fluid.Palette p = pal();
        int stopped = Health.stoppedCount();
        int issues = 0;
        for (app.southstar21.extension.instagram.community.HealthMessages.Message m
                : app.southstar21.extension.instagram.community.HealthMessages.all()) {
            if (m.isIssue()) issues++;
        }
        View row = homeRow(PatchIcons.line("pulse", p.icon, density, 22), false, "Health", Health.status(stopped, issues),
                null, p.text, true, () -> push(pageBuilders::buildHealthPage, true));
        if (stopped > 0 || issues > 0) {
            // The line under the name, in the orange of the dot on a stopped patch.
            View words = ((ViewGroup) row).getChildAt(1);
            if (words instanceof ViewGroup && ((ViewGroup) words).getChildCount() > 1) {
                View line = ((ViewGroup) words).getChildAt(1);
                if (line instanceof TextView) ((TextView) line).setTextColor(StoppedNote.color(dark));
            }
        }
        return row;
    }

    /** Home's Community row, also among the search's results, like the two below it. */
    View communityRow() {
        return homeRow(PatchIcons.tile(Icons.Glyph.COMMUNITY, PURPLE, density, 34), true, "Community",
                true, false, app.southstar21.extension.shared.community.CommunityPatch.isIncluded()
                        ? "Glass themes from other people." : "Glass themes from other people. Needs its patch.",
                null, pal().text, true, pageBuilders::openCommunity);
    }

    View reportRow() {
        return wholeLine(homeRow(PatchIcons.tile(Icons.Glyph.BUG, BUG_RED, density, 34), true, "Report a bug",
                true, false, app.southstar21.extension.shared.community.Community.canReport()
                        ? "No account needed. You can follow it here once it's on GitHub."
                        : "Opens an issue form on GitHub.", null, pal().text, true, pageBuilders::openBugReports));
    }

    View suggestRow() {
        return wholeLine(homeRow(PatchIcons.tile(Icons.Glyph.IDEA, IDEA_ORANGE, density, 34), true, "Suggest a feature",
                true, false, app.southstar21.extension.shared.community.Community.canReport()
                        ? "Something these patches should do." : "Opens an issue form on GitHub.",
                null, pal().text, true, pageBuilders::openSuggestion));
    }

    /** Home's Crash logs row, under Report a bug: how many are kept, and when the latest was. */
    View crashLogsRow() {
        Fluid.Palette p = pal();
        return homeRow(PatchIcons.tile(Icons.Glyph.WARNING, SystemColors.ORANGE, density, 34), true, "Crash logs",
                CrashLogs.status(activity), null, p.text, true, () -> push(crashLogs::buildList, true));
    }

    /** The App card's restart row, on Home and in search. */
    View restartRow() {
        Fluid.Palette p = pal();
        return homeRow(PatchIcons.line("restart", p.icon, density, 22), false, "Restart Instagram", null, null,
                p.text, false,
                () -> RestartSplash.restart(activity, Restart.SPLASH, restartForced || !restartChanged.isEmpty()));
    }

    /** The Language row at the top of Home: the menu's language, picked in a sheet. Instagram keeps its own. */
    View languageRow() {
        Fluid.Palette p = pal();
        return homeRow(PatchIcons.line("globe", p.icon, density, 22), false, "Language", null,
                sheets.languageLabelWithFlag(MenuLanguage.choice()), p.text, true,
                () -> sheets.showLanguages(this::languageChanged));
    }

    /** The App card's reset row, on Home and in search. */
    View resetAllRow() {
        Fluid.Palette p = pal();
        List<PatchSettings> patches = PatchRegistry.includedPatches();
        int red = p.danger;
        return homeRow(PatchIcons.line("reset", red, density, 22), false, "Reset all settings", null, null,
                red, false, () -> sheets.confirm(
                        "Reset all settings?",
                        "Every patch goes back to its defaults, switched on or off as it comes.",
                        "Reset", true, () -> {
                            List<Setting> every = new ArrayList<>();
                            for (PatchSettings patch : patches) every.addAll(patch.allSettings());
                            Map<Setting, Object> before = restartValues(every);
                            for (PatchSettings patch : patches) patch.reset();
                            // Glass a look turned on isn't the look's any more.
                            GlassPresets.forget();
                            // Counted like any other change: only what really differs asks for a restart.
                            for (Map.Entry<Setting, Object> e : before.entrySet()) {
                                trackChange(e.getKey(), e.getValue(), currentValue(e.getKey()));
                            }
                            replaceTop();
                        }));
    }

    /** A patch set's row: its letter tile, and how many of its overlaps wait for a pick. */
    private View homeCompatibilityRow(Compatibility.Source source) {
        Fluid.Palette p = pal();
        boolean installed = source.installed();
        String summary;
        String count = null;
        if (!installed) summary = "Not installed";
        else if (source.paused()) summary = "Paused";
        else {
            int overlaps = Overlaps.now(source).size();
            int left = Overlaps.toPick(source);
            if (left > 0) {
                summary = Tr.n(left, "1 overlap to pick", "%s overlaps to pick");
                count = String.valueOf(left);
            } else {
                summary = overlaps == 0 ? "Nothing overlaps" : "All picked";
            }
        }
        android.graphics.drawable.Drawable tile = CompatTiles.letter(source.title.substring(0, 1),
                CompatTiles.colorOf(source.title));
        if (!installed) tile.setAlpha(115);
        return homeRow(tile, true, source.title, summary, count, p.text, true,
                () -> push(() -> pageBuilders.buildCompatibilityPage(source), true));
    }

    /** A solid card for the home's rows. */
    LinearLayout homeCard() {
        LinearLayout card = new Fluid.RowCard(activity, dp(4), dp(4));
        card.setBackground(Fluid.card(activity, pal(), Fluid.CARD_RADIUS));
        return card;
    }

    /** A small grey heading over a card; an empty space without a title. */
    View homeHeading(String title) {
        if (TextUtils.isEmpty(title)) {
            View space = new View(activity);
            space.setLayoutParams(new LinearLayout.LayoutParams(1, dp(20)));
            return space;
        }
        TextView t = Fluid.text(activity, title, 14, pal().heading, Fluid.SEMIBOLD);
        // The list is inset 16dp already: 30dp from the screen's edge.
        t.setPadding(dp(14), dp(24), dp(14), dp(8));
        return t;
    }

    View homeFootnote(String value) {
        TextView t = Fluid.text(activity, value, 13, pal().sub, Typeface.DEFAULT);
        t.setLineSpacing(0f, 1.2f);
        t.setPadding(dp(14), dp(10), dp(14), 0);
        return t;
    }

    /** The line between two rows, from where the words start. */
    View homeDivider(boolean pastTile) {
        View line = new View(activity);
        line.setBackgroundColor(pal().div);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Dims.hairline(density));
        lp.setMarginStart(dp(64));
        lp.setMarginEnd(dp(22));
        line.setLayoutParams(lp);
        return line;
    }

    /** A flat highlight while a row is held, fading out after. */
    android.graphics.drawable.Drawable rowHighlight() {
        android.graphics.drawable.StateListDrawable highlight = new android.graphics.drawable.StateListDrawable();
        highlight.addState(new int[]{android.R.attr.state_pressed}, new ColorDrawable(dark ? 0x14FFFFFF : 0x1A78788C));
        highlight.addState(new int[]{}, new ColorDrawable(Color.TRANSPARENT));
        highlight.setExitFadeDuration(200);
        return highlight;
    }

    /**
     * A row of the home: a patch's colored tile (or a thin line icon on a soft round backing), its
     * name in plain words, and under it its value in the accent or else a grey line. Its tile flies
     * into the page it opens.
     */
    View homeRow(android.graphics.drawable.Drawable iconDrawable, boolean tile, String title, String sub,
                         String value, int titleColor, boolean chevron, Runnable onClick) {
        return homeRow(iconDrawable, tile, title, false, false, sub, value, titleColor, chevron, onClick);
    }

    /**
     * A home row, with a "Beta" badge after its name when {@code beta}, and an orange dot when
     * something of it {@code stopped} working.
     */
    View homeRow(android.graphics.drawable.Drawable iconDrawable, boolean tile, String title, boolean beta,
                         boolean stopped, String sub, String value, int titleColor, boolean chevron, Runnable onClick) {
        Fluid.Palette p = pal();
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(62));
        row.setPaddingRelative(dp(16), dp(10), dp(20), dp(10));

        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(iconDrawable);
        if (tile) {
            // Only a patch's tile flies to and from its page's header.
            icon.setTag("row_icon:" + title);
            row.addView(icon, new LinearLayout.LayoutParams(dp(34), dp(34)));
        } else {
            row.addView(Fluid.iconWell(activity, p, iconDrawable, 34, 18), new LinearLayout.LayoutParams(dp(34), dp(34)));
        }

        LinearLayout words = new LinearLayout(activity);
        words.setOrientation(LinearLayout.VERTICAL);
        TextView name = Fluid.text(activity, title, 17, titleColor, Fluid.REGULAR);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        View head = beta ? withBetaBadge(name) : name;
        words.addView(stopped ? withStoppedDot(head) : head);
        // Rows that open something show no arrow: the whole row is the button.
        if (!TextUtils.isEmpty(value)) {
            TextView v = Fluid.value(activity, value, p);
            v.setSingleLine(true);
            v.setEllipsize(TextUtils.TruncateAt.END);
            words.addView(v);
        } else if (!TextUtils.isEmpty(sub)) {
            TextView line = Fluid.text(activity, sub, 14, p.sub, Typeface.DEFAULT);
            line.setSingleLine(true);
            line.setEllipsize(TextUtils.TruncateAt.END);
            line.setPadding(0, dp(3), 0, 0);
            words.addView(line);
        }
        LinearLayout.LayoutParams wordsLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        wordsLp.setMarginStart(dp(14));
        row.addView(words, wordsLp);

        row.setBackground(rowHighlight());
        if (tile) dipOnPress(row, icon, 0.92f);
        row.setOnClickListener(v -> {
            if (animating) return;
            sharedIcon = tile ? icon : null;
            onClick.run();
            sharedIcon = null;
        });
        return row;
    }

    /** {@code row} from {@link #homeRow} with its grey line in full, on two lines. */
    static View wholeLine(View row) {
        View words = ((ViewGroup) row).getChildAt(1);
        if (words instanceof ViewGroup && ((ViewGroup) words).getChildCount() > 1
                && ((ViewGroup) words).getChildAt(1) instanceof TextView) {
            TextView line = (TextView) ((ViewGroup) words).getChildAt(1);
            line.setSingleLine(false);
            line.setMaxLines(2);
        }
        return row;
    }

    /** The home's search: a rounded field that opens the search page. */
    private View searchPill(String hint) {
        Fluid.Palette p = pal();
        LinearLayout pill = new LinearLayout(activity);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(p.card);
        shape.setCornerRadius(dp(26));
        // The same bright edge as the cards.
        shape.setStroke(Math.max(1, dp(1)), p.rim);
        pill.setBackground(shape);
        pill.setPadding(dp(20), 0, dp(20), 0);
        ImageView glass = new ImageView(activity);
        glass.setImageDrawable(PatchIcons.line("search", p.sub, density, 20, 2.2f));
        pill.addView(glass, new LinearLayout.LayoutParams(dp(20), dp(20)));
        TextView words = Fluid.text(activity, hint, 16, p.sub, Typeface.DEFAULT);
        words.setSingleLine(true);
        LinearLayout.LayoutParams wordsLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        wordsLp.setMarginStart(dp(10));
        pill.addView(words, wordsLp);
        pill.setContentDescription(Tr.t(hint));
        pill.setClickable(true);
        pill.setOnClickListener(v -> {
            if (!animating) push(searchPage::buildSearchPage, true);
        });
        dipOnPress(pill, pill, 0.97f);
        return pill;
    }

    // endregion

    /** Builds the page on top again in place, scrolled where it was. */
    void refreshTop() {
        if (animating || stack.isEmpty() || pages.getChildCount() == 0) return;
        palette = null;
        View old = pages.getChildAt(pages.getChildCount() - 1);
        View fresh = stack.peek().build();
        int index = pages.indexOfChild(old);
        pages.removeView(old);
        pages.addView(fresh, index);
        restoreScroll(old, fresh);
    }
    /** The row for a setting, by its kind. */
    View settingRow(Setting setting, boolean live, int indent, Map<BooleanSetting, List<View>> folds) {
        if (setting instanceof TimeSetting) return rowKit.timeRow((TimeSetting) setting, indent);
        if (setting instanceof StringSetting) return rowKit.textRow((StringSetting) setting, indent);
        if (setting instanceof ActionSetting) return rowKit.buttonRow((ActionSetting) setting, indent);
        if (setting instanceof IntSetting) return rowKit.sliderRow((IntSetting) setting, live, indent);
        if (setting instanceof ChoiceSetting) return rowKit.choiceRow((ChoiceSetting) setting, indent);
        // Switching a setting that others depend on unfolds or folds them away.
        BooleanSetting parent = (BooleanSetting) setting;
        return rowKit.switchRow(parent, setting.title, setting.summary, checked -> {
            List<View> children = folds.get(parent);
            if (children == null) return;
            for (View child : children) {
                if (checked) Motion.expand(child);
                else Motion.collapse(child);
            }
        }, null, 22, indent, true);
    }

    /** Rebuilds the visible page in place, e.g. after a reset. */
    /** The page on top, or null. */
    View topPage() {
        return pages.getChildCount() > 0 ? pages.getChildAt(pages.getChildCount() - 1) : null;
    }

    /** Builds the page on top again and swaps it in at once (a studio closed, an undo). */
    void replaceTop() {
        replaceTop(false);
    }

    /** As {@link #replaceTop()}, the new page fading in over the old (a change of look, like Solid to Liquid Glass). */
    void replaceTopFading() {
        replaceTop(true);
    }

    /** Another language picked: the page on top is built again in it, and the window turns to its direction. */
    private void languageChanged() {
        boolean turned = (root.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL) != Dims.menuRtl(activity);
        Dims.turnToMenuDirection(root);
        // The old page would turn around under the fade.
        replaceTop(!turned);
    }

    private void replaceTop(boolean fading) {
        Page page = stack.peek();
        if (page == null) return;
        endFlight();
        View old = pages.getChildAt(pages.getChildCount() - 1);
        if (old == leaving && pages.getChildCount() > 1) old = pages.getChildAt(pages.getChildCount() - 2);
        int index = pages.indexOfChild(old);
        View fresh = page.build();
        restoreScroll(old, fresh);
        if (!fading || old == null || !android.animation.ValueAnimator.areAnimatorsEnabled()) {
            pages.removeView(old);
            pages.addView(fresh, index);
            return;
        }
        // The page as it is now fades in over the one before (e.g. Solid to Liquid Glass), and only
        // then does the old one go: the screen never dims between them. It's drawn, all but
        // invisible, for a few frames first, so its heavy first frames (a live bar starting) are
        // done before anything moves.
        pages.addView(fresh, index + 1);
        fresh.setAlpha(0.01f);
        View before = old;
        replaced = before;
        replacedBy = fresh;
        android.animation.ValueAnimator fade = android.animation.ValueAnimator.ofFloat(0f, 1f);
        fade.setDuration(320);
        fade.setInterpolator(new android.view.animation.DecelerateInterpolator(1.4f));
        fade.addUpdateListener(a -> {
            float f = (float) a.getAnimatedValue();
            fresh.setAlpha(Math.min(1f, f / 0.6f));
            before.setAlpha(Math.max(0f, Math.min(1f, (1f - f) / 0.4f)));
        });
        fade.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                if (replaceFade == animation) endReplaceFade();
            }
        });
        replaceFade = fade;
        int[] warm = {3};
        Runnable[] wait = new Runnable[1];
        wait[0] = () -> {
            if (replaceFade != fade) return;
            if (--warm[0] > 0) {
                fresh.postOnAnimation(wait[0]);
                return;
            }
            fade.start();
        };
        fresh.postOnAnimation(wait[0]);
    }

    /** The page {@link #replaceTop} is fading out, the one it fades in, and the fade. */
    private View replaced, replacedBy;
    private android.animation.ValueAnimator replaceFade;

    /** Ends a page fade at once: the old page goes, the new one shows fully. */
    private void endReplaceFade() {
        android.animation.ValueAnimator fade = replaceFade;
        replaceFade = null;
        if (fade != null) {
            fade.removeAllListeners();
            fade.removeAllUpdateListeners();
            fade.cancel();
        }
        if (replaced != null) pages.removeView(replaced);
        if (replacedBy != null) replacedBy.setAlpha(1f);
        replaced = replacedBy = null;
    }

    /** Marks a page and its header icon so the icon can fly to and from the row that opened it. */
    static View tagged(View page, String key, View icon) {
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
    View page(String backLabel, String barTitle, LinearLayout content, View pinned) {
        return shell(backLabel, false, barTitle, content, pinned, null);
    }

    /** A page with round buttons at the top right, from {@link #topButton} (e.g. "help"). */
    View page(String backLabel, String barTitle, LinearLayout content, View pinned, View... actions) {
        return shell(backLabel, false, barTitle, content, pinned, null, actions);
    }

    LinearLayout pageList() {
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        // Room at the bottom for the restart banner.
        list.setPadding(dp(16), 0, dp(16), dp(104));
        return list;
    }

    // endregion

    int dp(float value) {
        return Dims.dp(density, value);
    }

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
        labels.setPaddingRelative(dp(14), 0, 0, 0);
        restartTitle = Fluid.text(activity, "Restart required", 15, kit.text, Fluid.SEMIBOLD);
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

        restartBar = bar;
        addRestartButton(kit);
        return glass;
    }

    /** The restart banner's row, and its button. */
    private LinearLayout restartBar;
    private View restartButton;

    /** The banner's button in the menu's color, in place of the one before. */
    private void addRestartButton(Fluid.Palette kit) {
        if (restartButton != null) restartBar.removeView(restartButton);
        TextView[] restart = new TextView[1];
        restart[0] = Fluid.button(activity, kit, "Restart", true, () -> {
            // Answers the tap at once: the button says what's happening before the app closes.
            restart[0].setText(Tr.t("Restarting"));
            restart[0].setEnabled(false);
            restart[0].postDelayed(() -> RestartSplash.restart(activity, Restart.SPLASH), 120);
        });
        restart[0].setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        restart[0].setPadding(dp(22), 0, dp(22), 0);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(46));
        lp.setMarginStart(dp(10));
        restartBar.addView(restart[0], lp);
        restartButton = restart[0];
    }

    /** For changes that can't be undone by switching back, like a reset: the banner stays. */
    void markRestartNeeded() {
        restartForced = true;
        updateRestartBanner();
    }

    /**
     * Notes a change of {@code setting} from {@code before} to {@code after}. A setting that needs a
     * restart counts in the banner until it's back where it was when first changed here.
     */
    void trackChange(Setting setting, Object before, Object after) {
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

    /** Runs {@code change} and notes what it did to {@code settings}, for the restart banner. */
    void tracked(List<Setting> settings, Runnable change) {
        Map<Setting, Object> before = MenuUndo.restartValues(settings);
        change.run();
        for (Map.Entry<Setting, Object> e : before.entrySet()) {
            trackChange(e.getKey(), e.getValue(), currentValue(e.getKey()));
        }
    }

    boolean closed() {
        return closed;
    }

    boolean bannerShown;

    private void updateRestartBanner() {
        int count = restartChanged.size();
        boolean show = restartForced || count > 0;
        if (count > 0) {
            restartTitle.setText(Tr.n(count, "1 change waits for a restart", "%s changes wait for a restart"));
            List<String> changedNames = new ArrayList<>();
            for (String name : restartChanged.values()) changedNames.add(Tr.t(name));
            restartSummary.setText(TextUtils.join(", ", changedNames));
        } else {
            restartTitle.setText(Tr.t("Restart required"));
            restartSummary.setText(Tr.t("Some changes apply after Instagram restarts."));
        }
        // Only a change of state restarts the animation: asking again while it fades out
        // (a reset tracks several settings in a row) must not cut it short.
        if (show || bannerShown) restartBanner.animate().cancel();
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
                    .setInterpolator(Motion.SPRING).start();
        } else if (show) {
            restartBanner.setAlpha(1f);
            restartBanner.setTranslationY(0f);
            // The count changed: the words blink softly, nothing grows.
            restartTitle.animate().cancel();
            restartTitle.setAlpha(0.35f);
            restartTitle.animate().alpha(1f).setDuration(Motion.STANDARD).setInterpolator(Motion.EASE).start();
        } else if (bannerShown) {
            restartBanner.animate().alpha(0f).translationY(dp(80)).setDuration(240).setInterpolator(Motion.EASE)
                    .withEndAction(() -> restartBanner.setVisibility(View.GONE)).start();
        }
        bannerShown = show;
        undoStack.positionUndoBar();
    }

    // endregion

    // region Building blocks

    /** A solid card with big round corners, for a group of rows. */
    LinearLayout cardView() {
        // A little room above the first row and below the last, inside those rows.
        LinearLayout cardView = new Fluid.RowCard(activity, dp(4), dp(4));
        cardView.setBackground(Fluid.card(activity, pal(), Fluid.CARD_RADIUS));
        return cardView;
    }

    /** A small heading over a card; a gap when there's no title. */
    View sectionHeader(String title) {
        if (TextUtils.isEmpty(title)) {
            View space = new View(activity);
            space.setLayoutParams(new LinearLayout.LayoutParams(1, dp(20)));
            return space;
        }
        TextView header = Fluid.text(activity, title, 14, pal().heading, Fluid.SEMIBOLD);
        header.setPadding(dp(14), dp(24), dp(14), dp(8));
        return header;
    }

    View sectionFooter(String value) {
        return footnote(value);
    }

    /** Small print under a card. */
    TextView footnote(String value) {
        TextView footer = Fluid.text(activity, value, 13, pal().sub, Typeface.DEFAULT);
        footer.setLineSpacing(0, 1.2f);
        footer.setPadding(dp(14), dp(10), dp(14), 0);
        return footer;
    }

    /** The page's large title on the left, with room above it and a line under it. */
    View bigTitle(String title, String sub) {
        return bigTitle(title, sub, false);
    }

    /** A page's big title and the line under it, with a "Beta" badge after the title when {@code beta}. */
    View bigTitle(String title, String sub, boolean beta) {
        Fluid.Palette p = pal();
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(12), dp(Fluid.TITLE_ROOM), dp(12), dp(10));
        TextView name = Fluid.title(activity, title, p);
        name.setTag("bar_anchor");
        box.addView(beta ? withBetaBadge(name) : name);
        if (!TextUtils.isEmpty(sub)) {
            TextView line = Fluid.text(activity, sub, 15, p.sub, Typeface.DEFAULT);
            line.setLineSpacing(0, 1.2f);
            line.setPadding(0, dp(10), 0, 0);
            box.addView(line);
        }
        return box;
    }

    TextView betaBadge() {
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
        badgeLp.setMarginStart(dp(8));
        line.addView(betaBadge(), badgeLp);
        line.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return line;
    }

    /** {@code head} (a name, or a name with its badge) with the "Stopped working" dot after it. */
    View withStoppedDot(View head) {
        LinearLayout line;
        if (head instanceof LinearLayout) {
            line = (LinearLayout) head;
        } else {
            line = new LinearLayout(activity);
            line.setGravity(Gravity.CENTER_VERTICAL);
            line.addView(head, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            line.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(7), dp(7), 0f);
        dotLp.leftMargin = dp(7);
        line.addView(StoppedNote.dot(activity, dark), dotLp);
        return line;
    }

    LinearLayout rowContainer(int minHeight) {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(minHeight);
        row.setPaddingRelative(dp(16), dp(10), dp(20), dp(10));
        return row;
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

    View iconView(Icons.Glyph glyph, int color, int sizeDp) {
        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(PatchIcons.tile(glyph, color, density, sizeDp));
        icon.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        return icon;
    }

    /** An arrow that turns as a row folds open or shut: kept, as it shows which way the row is. */
    ImageView disclosure() {
        ImageView chev = new ImageView(activity);
        chev.setImageDrawable(PatchIcons.line("chev", pal().sub, density, 16, 2.4f));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(16), dp(16));
        lp.setMarginStart(dp(10));
        chev.setLayoutParams(lp);
        return chev;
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

    /** {@code setting}'s tag, measured, so a row can keep its room. */
    TextView badge(Setting setting) {
        TextView badge = Fluid.badge(activity, pal(), setting.badge);
        badge.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(badge.getMeasuredWidth(),
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginStart(dp(8));
        badge.setLayoutParams(lp);
        return badge;
    }

    /** The patch whose settings are being laid out, for the rows' "?" buttons. */
    PatchSettings helpPatch;

    /**
     * A row's name and the line under it (tagged "row_sub"). With a {@code setting}: a dot after
     * the name while it's changed, and a "?" when it has help.
     */
    LinearLayout labels(String title, String summary, boolean singleLineSummary, Setting setting) {
        Fluid.Palette p = pal();
        LinearLayout labels = new LinearLayout(activity);
        labels.setOrientation(LinearLayout.VERTICAL);
        TextView name = Fluid.text(activity, title, 17, p.text, Fluid.REGULAR);
        name.setLineSpacing(0, 1.1f);
        if (setting != null) {
            // The dot and the "?" keep their room; a long name wraps in what is left of the row.
            LinearLayout titleRow = new LinearLayout(activity) {
                @Override
                protected void onMeasure(int widthSpec, int heightSpec) {
                    int reserved = 0;
                    for (int i = 0; i < getChildCount(); i++) {
                        View child = getChildAt(i);
                        if (child == name || child.getVisibility() == View.GONE) continue;
                        LinearLayout.LayoutParams clp = (LinearLayout.LayoutParams) child.getLayoutParams();
                        reserved += clp.width + clp.getMarginStart() + clp.getMarginEnd();
                    }
                    int avail = MeasureSpec.getSize(widthSpec);
                    if (avail > 0) name.setMaxWidth(Math.max(dp(60), avail - reserved));
                    super.onMeasure(widthSpec, heightSpec);
                }
            };
            titleRow.setGravity(Gravity.CENTER_VERTICAL);
            titleRow.addView(name, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 0f));
            if (setting.badge != null) titleRow.addView(badge(setting));
            if (!TextUtils.isEmpty(setting.help) && !(setting instanceof IntSetting
                    && !":00".equals(((IntSetting) setting).unit))) {
                titleRow.addView(helpButton(title, setting));
            }
            // Last, so the "?" sits right by the name; the dot keeps its room even while hidden.
            titleRow.addView(changedDot(setting));
            labels.addView(titleRow);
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

    /** A small accent dot after a setting's name while it differs from its default. */
    private View changedDot(Setting setting) {
        View dot = Fluid.changedDot(activity, pal().accent, density, setting.isChanged());
        List<View> list = dots.get(setting.key);
        if (list == null) dots.put(setting.key, list = new ArrayList<>());
        list.add(dot);
        return dot;
    }

    /** The patch page's own switch (its On bar), which says Off, On or Nothing picked. */
    View masterRow;
    PatchSettings masterPatch;

    void updateMasterWord() {
        if (masterRow == null || masterPatch == null) return;
        View sub = masterRow.findViewWithTag(Fluid.ON_BAR_STATE);
        if (sub == null) sub = masterRow.findViewWithTag("row_sub");
        if (sub instanceof TextView) ((TextView) sub).setText(Tr.t(masterPatch.stateWord()));
    }

    /** Rows whose setting only does something in some state, for {@link #refreshApplies}. */
    final Map<View, Setting> appliesRows = new java.util.LinkedHashMap<>();
    PatchSettings appliesPatch;

    /** Greys out the rows that don't apply in the state the settings are in now, and wakes the ones that do. */
    void refreshApplies() {
        updateMasterWord();
        appliesRows.keySet().removeIf(row -> !row.isAttachedToWindow() && row.getParent() == null);
        for (Map.Entry<View, Setting> e : appliesRows.entrySet()) {
            // The patch's own switch is off: the whole page is greyed out already.
            if (appliesPatch != null && !appliesPatch.enabled.get()) continue;
            boolean applies = e.getValue().appliesWhen.getAsBoolean();
            View row = e.getKey();
            if (applies == row.isEnabled() && row.getAlpha() == (applies ? 1f : 0.45f)) continue;
            row.animate().alpha(applies ? 1f : 0.45f).setDuration(Motion.SHORT).setInterpolator(Motion.SPRING).start();
            setEnabledRecursive(row, applies);
        }
    }

    /** Fades the setting's dots in or out as it moves off or back onto its default. */
    /** The patch pages' headers, told about each change so they can play it. */
    private final List<java.lang.ref.WeakReference<View>> scenes = new ArrayList<>();

    void watchScene(View scene) {
        scenes.add(new java.lang.ref.WeakReference<>(scene));
    }

    void refreshDots(Setting setting) {
        for (java.util.Iterator<java.lang.ref.WeakReference<View>> it = scenes.iterator(); it.hasNext(); ) {
            View scene = it.next().get();
            if (scene == null) {
                it.remove();
            } else if (scene instanceof app.southstar21.extension.instagram.preview.Changes) {
                ((app.southstar21.extension.instagram.preview.Changes) scene).changed(setting);
            }
        }
        refreshApplies();
        List<View> list = dots.get(setting.key);
        if (list == null) return;
        boolean changed = setting.isChanged();
        // Pages that were rebuilt leave their dots behind: forget the ones no longer on screen.
        list.removeIf(dot -> !dot.isAttachedToWindow());
        for (View dot : list) Fluid.showDot(dot, changed);
    }

    /** Marks a setting's "?", which stays usable while its patch is off. */
    static final String HELP_TAG = "setting_help";

    /** A thin "?" after a setting's name that opens what it does. */
    View helpButton(String title, Setting setting) {
        ImageView help = new ImageView(activity);
        help.setImageDrawable(LineIcons.drawable(activity, "help", pal().sub, 18));
        help.setScaleType(ImageView.ScaleType.CENTER);
        help.setContentDescription(Tr.f("What %s does", Tr.t(title)));
        help.setTag(HELP_TAG);
        PatchSettings patch = helpPatch;
        help.setOnClickListener(v -> sheets.showHelp(patch, setting));
        // Pressed, a small circle lights up around the "?", not the button's whole wide box.
        android.graphics.drawable.GradientDrawable dot = new android.graphics.drawable.GradientDrawable();
        dot.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        dot.setColor(0xFFFFFFFF);
        help.setBackground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf((pal().text & 0x00FFFFFF) | 0x24000000), null,
                new android.graphics.drawable.InsetDrawable(dot, dp(8), dp(1), dp(8), dp(1))));
        LinearLayout.LayoutParams helpLp = new LinearLayout.LayoutParams(dp(44), dp(30));
        // Wider than it looks, so the "?" is easy to hit; the icon stays where it was.
        helpLp.setMarginStart(dp(-5));
        help.setLayoutParams(helpLp);
        Fluid.reach(help);
        return help;
    }

    /** Long pressing a setting's row opens its menu: put just that setting back, or what it does. */
    void attachLongPress(View row, Setting setting) {
        row.setLongClickable(true);
        row.setOnLongClickListener(v -> {
            v.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
            sheets.showSettingMenu(v, setting);
            return true;
        });
    }

    static Object currentValue(Setting setting) {
        if (setting instanceof BooleanSetting) return ((BooleanSetting) setting).get();
        if (setting instanceof IntSetting) return ((IntSetting) setting).get();
        if (setting instanceof ChoiceSetting) return ((ChoiceSetting) setting).get();
        if (setting instanceof TimeSetting) return ((TimeSetting) setting).get();
        if (setting instanceof StringSetting) return ((StringSetting) setting).get();
        return null;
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

    /** A line between rows, past the icon when the rows have one. */
    View dividerView(boolean pastIcon) {
        return dividerView(pastIcon ? 60 : 20);
    }

    /** A soft highlight while pressed, fading out after. */
    android.graphics.drawable.Drawable ripple() {
        android.graphics.drawable.StateListDrawable highlight = new android.graphics.drawable.StateListDrawable();
        highlight.addState(new int[]{android.R.attr.state_pressed}, new ColorDrawable(dark ? 0x14FFFFFF : 0x1A78788C));
        highlight.addState(new int[]{}, new ColorDrawable(Color.TRANSPARENT));
        highlight.setExitFadeDuration(200);
        return highlight;
    }

    /** Dips a row's icon a little while the row is pressed, easing back to its size on release. */
    static void squeezeOnPress(View row, View icon) {
        row.setOnTouchListener((v, event) -> {
            int action = event.getActionMasked();
            if (action == android.view.MotionEvent.ACTION_DOWN) {
                icon.animate().scaleX(0.92f).scaleY(0.92f).setDuration(Motion.FAST).setInterpolator(Motion.SPRING).start();
            } else if (action == android.view.MotionEvent.ACTION_UP || action == android.view.MotionEvent.ACTION_CANCEL) {
                icon.animate().scaleX(1f).scaleY(1f).setDuration(280).setInterpolator(Motion.SPRING).start();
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
    TextView pillButton(String label, boolean primary, Runnable action) {
        TextView b = Fluid.button(activity, pal(), label, primary, action);
        if (!primary) b.setBackground(Fluid.pill(pal().idle));
        return b;
    }

    void setEnabled(List<View> views, boolean enabled) {
        setEnabled(views, enabled, true);
    }

    /** {@code animate} false when the page is being built: it appears greyed out, not fading to it. */
    void setEnabled(List<View> views, boolean enabled, boolean animate) {
        for (View view : views) {
            if (animate) {
                view.animate().alpha(enabled ? 1f : 0.4f).setDuration(Motion.SHORT).setInterpolator(Motion.SPRING).start();
            } else {
                view.animate().cancel();
                view.setAlpha(enabled ? 1f : 0.4f);
            }
            setEnabledRecursive(view, enabled);
        }
    }

    private static void setEnabledRecursive(View view, boolean enabled) {
        // A "?" keeps working while its patch is off: what an option does is worth reading first.
        if (HELP_TAG.equals(view.getTag())) return;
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

    static String format(IntSetting setting, int value) {
        if (setting.unit == null) return String.valueOf(value);
        // An hour of the day, shown like the times picked with a time picker: "4:00 AM" or "4:00".
        if (":00".equals(setting.unit)) return TimeSetting.format(value * 60);
        // Units like "%" or "×" go straight after the number.
        boolean attached = "%".equals(setting.unit) || setting.unit.startsWith(":") || "×".equals(setting.unit);
        return attached ? value + setting.unit : value + " " + unitWord(setting.unit);
    }

    /** A unit in the menu's language: minutes and seconds are words, dp stays dp. */
    public static String unitWord(String unit) {
        return "min".equals(unit) ? Tr.t("min") : "s".equals(unit) ? Tr.t("s") : unit;
    }

    int dp(int value) {
        return Dims.dp(density, value);
    }

    // endregion
}
