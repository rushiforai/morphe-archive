package app.larptok.extension.custom;

import android.app.Activity;
import android.content.res.TypedArray;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.larptok.extension.LarptokApp;
import app.larptok.extension.LarptokSettings;

/**
 * Custom backgrounds for TikTok's screens. A {@link BackgroundView} sits at the bottom of every
 * window, and TikTok's large plain surfaces (the white or black areas of profile, inbox, lists)
 * are made transparent above it, so the chosen color, pattern, picture or video shows through.
 * Areas holding a video are left alone, so the feed looks as before. Choosing "Aus" puts every
 * surface back the way TikTok drew it.
 */
public final class Backgrounds {
    public static final String KEY_TYPE = "bg_type";
    public static final String KEY_COLOR = "bg_color";
    public static final String KEY_COLOR2 = "bg_color2";
    public static final String KEY_PATTERN = "bg_pattern";
    public static final String KEY_FILE = "bg_file";
    public static final String KEY_OPACITY = "bg_opacity";
    public static final String KEY_SCALE = "bg_scale";
    public static final String KEY_DX = "bg_dx";
    public static final String KEY_DY = "bg_dy";

    public static final String[] TYPES = {"none", "color", "pattern", "image", "video"};
    public static final String[] TYPE_LABELS = {"Aus (TikTok)", "Farbe", "Muster", "Bild oder GIF", "Video"};
    public static final String[] PATTERNS = {"dots", "stripes", "checker", "grid", "waves", "diagonal"};
    public static final String[] PATTERN_LABELS = {"Punkte", "Streifen", "Karo", "Raster", "Wellen", "Diagonal"};

    /** How often a window is checked for new TikTok surfaces at most. */
    private static final long SCAN_INTERVAL_MS = 250;
    /** A surface spans most of the width and a real part of the height; smaller ones are cards. */
    private static final float MIN_WIDTH = 0.8f;
    private static final float MIN_HEIGHT = 0.1f;

    private static final Map<Activity, BackgroundView> VIEWS = new WeakHashMap<Activity, BackgroundView>();
    private static final Map<View, Drawable> STRIPPED = new WeakHashMap<View, Drawable>();
    private static final Map<View, Boolean> WATCHED = new WeakHashMap<View, Boolean>();
    private static final Map<View, Window> WINDOWS = new WeakHashMap<View, Window>();
    /** Window -> its status and navigation bar colors before they were made clear. */
    private static final Map<Window, int[]> BARS = new WeakHashMap<Window, int[]>();
    /** Views whose own color fields (a drawer's status bar scrim) were cleared: field -> original. */
    private static final Map<View, Map<Field, Object>> FIELDS = new WeakHashMap<View, Map<Field, Object>>();
    private static final Drawable CLEAR = new ColorDrawable(0);
    /** Compose screens drawn through a filter that clears their surface color: view -> layer type before. */
    private static final Map<View, Integer> FILTERED = new WeakHashMap<View, Integer>();
    /** How sharply the Compose filter tells the surface from what lies on it. */
    private static final float COMPOSE_STEEPNESS = 32f;
    private static final Map<Class<?>, List<Field>> FIELD_CACHE = new HashMap<Class<?>, List<Field>>();
    /** Video pagers that were given the surface color of the container around them. */
    private static final Map<View, Drawable> GIVEN = new WeakHashMap<View, Drawable>();
    /** Edge bars (tab bar, top bar) span the width and touch the top or bottom; this tall at least. */
    private static final float MIN_BAR_HEIGHT = 0.02f;
    /** Whether TikTok's surfaces that were made clear are dark (dark mode). */
    private static volatile Boolean darkSurfaces;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private Backgrounds() {
    }

    public static String type() {
        return LarptokSettings.getString(KEY_TYPE, "none");
    }

    public static boolean active() {
        return !"none".equals(type());
    }

    public static int color() {
        return LarptokSettings.getInt(KEY_COLOR, 0xFF7B2FF7);
    }

    /** The pattern's ground. Unset, it follows the surface it replaces, so TikTok's text stays readable. */
    public static int color2() {
        Boolean dark = darkSurfaces;
        return color2(dark != null ? dark : darkMode());
    }

    /** The pattern's ground over a surface of [surface] (0 when not known yet). */
    public static int color2(int surface) {
        if (surface == 0) return color2();
        return color2(luminance(surface) < 0.5);
    }

    private static int color2(boolean dark) {
        return LarptokSettings.getInt(KEY_COLOR2, dark ? 0xFF161823 : 0xFFF1F1F2);
    }

    private static boolean darkMode() {
        try {
            int mode = LarptokApp.context().getResources().getConfiguration().uiMode
                    & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
            return mode == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        } catch (Throwable t) {
            return false;
        }
    }

    public static String pattern() {
        return LarptokSettings.getString(KEY_PATTERN, "dots");
    }

    /** 10 to 100. */
    public static int opacity() {
        return Math.max(10, Math.min(100, LarptokSettings.getInt(KEY_OPACITY, 100)));
    }

    public static float scale() {
        return Math.max(1f, Math.min(4f, LarptokSettings.getFloat(KEY_SCALE, 1f)));
    }

    /** Shift of the picture or video, in parts of the screen size (-1 to 1). */
    public static float dx() {
        return LarptokSettings.getFloat(KEY_DX, 0f);
    }

    public static float dy() {
        return LarptokSettings.getFloat(KEY_DY, 0f);
    }

    public static File file() {
        String name = LarptokSettings.getString(KEY_FILE, null);
        return name == null ? null : new File(dir(), name);
    }

    /** Where the chosen picture or video lives: files/larptok/background. */
    public static File dir() {
        File dir = new File(LarptokApp.context().getFilesDir(), "larptok/background");
        if (!dir.isDirectory()) dir.mkdirs();
        return dir;
    }

    /** Called whenever an activity is resumed: a background layer under its window's content. */
    public static void attach(Activity activity) {
        if (activity.getClass().getName().endsWith("RestartActivity")) return;
        Window window = activity.getWindow();
        if (window == null || !(window.getDecorView() instanceof ViewGroup)) return;
        final ViewGroup root = (ViewGroup) window.getDecorView();
        WINDOWS.put(root, window);
        BackgroundView view;
        synchronized (VIEWS) {
            view = VIEWS.get(activity);
        }
        if (view == null || view.getParent() != root) {
            view = new BackgroundView(activity);
            root.addView(view, 0, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            synchronized (VIEWS) {
                VIEWS.put(activity, view);
            }
        }
        view.reload();
        watch(root);
        scan(root);
    }

    /** A setting changed: every layer reloads and every window is scanned again. */
    public static void changed() {
        List<BackgroundView> views;
        synchronized (VIEWS) {
            views = new ArrayList<BackgroundView>(VIEWS.values());
        }
        for (BackgroundView view : views) {
            view.reload();
            if (view.getParent() instanceof ViewGroup) scan((ViewGroup) view.getParent());
        }
        if (!active()) restoreAll();
    }

    /** Rescans a window after TikTok lays it out, at most every SCAN_INTERVAL_MS. */
    private static void watch(final ViewGroup root) {
        if (WATCHED.containsKey(root)) return;
        WATCHED.put(root, Boolean.TRUE);
        final long[] last = {0};
        final boolean[] queued = {false};
        root.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                if (!active() || queued[0]) return;
                long wait = Math.max(0, last[0] + SCAN_INTERVAL_MS - SystemClock.uptimeMillis());
                queued[0] = true;
                MAIN.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        queued[0] = false;
                        last[0] = SystemClock.uptimeMillis();
                        scan(root);
                    }
                }, wait);
            }
        });
    }

    /** Makes the window's plain TikTok surfaces transparent (or puts them back when off). */
    static void scan(ViewGroup root) {
        if (!active()) return;
        int width = root.getWidth();
        int height = root.getHeight();
        if (width == 0 || height == 0) return;
        Set<Integer> surfaces = surfaceColors(root);
        Set<View> video = new HashSet<View>();
        findVideo(root, video, width, height);
        strip(root, root, surfaces, video, width, height);
        bars(root);
        fields(root, root, surfaces, video, width, height);
        compose(root, root, video, width, height);
        applySurface(root);
    }

    private static Set<Integer> surfaceColors(View root) {
        Set<Integer> colors = new HashSet<Integer>();
        colors.add(0xFFFFFFFF);
        colors.add(0xFF000000);
        colors.add(0xFF121212);
        colors.add(0xFF161823);
        colors.add(0xFFF8F8F8);
        colors.add(0xFFF5F5F5); // side drawer, light
        colors.add(0xFF1E1E1E); // side drawer, dark
        try {
            TypedArray attrs = root.getContext().obtainStyledAttributes(new int[]{android.R.attr.colorBackground,
                    android.R.attr.windowBackground});
            int background = attrs.getColor(0, 0);
            if (background != 0) colors.add(background | 0xFF000000);
            attrs.recycle();
        } catch (Throwable ignored) {
        }
        Drawable window = root.getBackground();
        if (window instanceof ColorDrawable) colors.add(((ColorDrawable) window).getColor() | 0xFF000000);
        return colors;
    }

    /**
     * Marks every view that holds a shown, large video surface (the feed's player), and its
     * ancestors. Hidden or small surfaces (previews, animations) do not count, else a whole
     * screen holding one would keep its color.
     */
    private static boolean findVideo(View view, Set<View> marked, int width, int height) {
        if (view.getVisibility() != View.VISIBLE || view instanceof BackgroundView) return false;
        boolean has = (view instanceof TextureView || view instanceof SurfaceView)
                && view.getWidth() >= width * 0.4f && view.getHeight() >= height * 0.25f;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                if (findVideo(group.getChildAt(i), marked, width, height)) has = true;
            }
        }
        if (has) marked.add(view);
        return has;
    }

    private static void strip(View view, View root, Set<Integer> surfaces, Set<View> video, int width, int height) {
        if (view instanceof BackgroundView || view.getVisibility() == View.GONE) return;
        if (view != root && video.contains(view) && !GIVEN.containsKey(view)) {
            // The feed: the color moves to the pager, so it stays behind the video but leaves the bars.
            Drawable background = view.getBackground();
            int color = plainColor(background);
            if (color != 0 && (color >>> 24) >= 0xF0 && surfaces.contains(color | 0xFF000000)
                    && view.getWidth() >= width * MIN_WIDTH && view.getHeight() >= height * MIN_HEIGHT) {
                View inner = innerVideo(view, video, height);
                if (inner != null && inner.getBackground() == null) {
                    Drawable given = new ColorDrawable(color);
                    inner.setBackground(given);
                    GIVEN.put(inner, given);
                    STRIPPED.put(view, background);
                    view.setBackground(null);
                    noteSurface(root, color);
                }
            }
        }
        if (view != root && !video.contains(view)) {
            Drawable background = view.getBackground();
            int color = plainColor(background);
            if (color != 0) {
                if ((color >>> 24) >= 0xF0 && surfaces.contains(color | 0xFF000000)
                        && view.getWidth() >= width * MIN_WIDTH && (view.getHeight() >= height * MIN_HEIGHT || edgeBar(view, height))) {
                    STRIPPED.put(view, background);
                    view.setBackground(null);
                    noteSurface(root, color);
                }
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) strip(group.getChildAt(i), root, surfaces, video, width, height);
        }
    }

    /** A full-width bar at the top or bottom of the window (TikTok's tab bar, a top bar). */
    private static boolean edgeBar(View view, int height) {
        if (view.getHeight() < height * MIN_BAR_HEIGHT) return false;
        int[] at = new int[2];
        view.getLocationInWindow(at);
        int bottom = at[1] + view.getHeight();
        return at[1] <= height * 0.08f || bottom >= height * 0.9f;
    }

    /**
     * Tells the window's background layer which surface it replaces: its opacity blends with that
     * color, and an unset pattern ground follows it (dark or light), so TikTok's text stays readable.
     */
    private static void noteSurface(View root, int color) {
        darkSurfaces = luminance(color) < 0.5;
        scanSurface = color; // The last one wins: it is drawn on top. Applied once the scan is done.
    }

    private static int scanSurface;

    private static void applySurface(View root) {
        int color = scanSurface;
        scanSurface = 0;
        if (color == 0 || !(root instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) root;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof BackgroundView) {
                ((BackgroundView) child).setSurface(color);
                return;
            }
        }
    }

    /** Clears the window's status and navigation bar colors, so the background shows there too. */
    private static void bars(View root) {
        Window window = WINDOWS.get(root);
        if (window == null) return;
        try {
            int status = window.getStatusBarColor();
            int nav = window.getNavigationBarColor();
            if (status == 0 && nav == 0) return;
            int[] saved = BARS.get(window);
            if (saved == null) {
                saved = new int[]{0, 0};
                BARS.put(window, saved);
            }
            if (status != 0) {
                saved[0] = status;
                window.setStatusBarColor(0);
            }
            if (nav != 0) {
                saved[1] = nav;
                window.setNavigationBarColor(0);
            }
            if (Build.VERSION.SDK_INT >= 29) window.setNavigationBarContrastEnforced(false);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Some layouts paint a surface themselves from a color drawable they hold (a drawer's status
     * bar scrim). Such fields of TikTok's large views are swapped for a clear drawable.
     */
    private static void fields(View view, View root, Set<Integer> surfaces, Set<View> video, int width, int height) {
        if (view instanceof BackgroundView || view.getVisibility() == View.GONE) return;
        if (view != root && !view.willNotDraw()
                && view.getWidth() >= width * MIN_WIDTH && view.getHeight() >= height * MIN_HEIGHT) {
            boolean changed = false;
            for (Field field : drawableFields(view.getClass())) {
                try {
                    Object value = field.get(view);
                    if (!(value instanceof ColorDrawable) || value == CLEAR) continue;
                    int color = ((ColorDrawable) value).getColor();
                    if ((color >>> 24) < 0xF0 || !surfaces.contains(color | 0xFF000000)) continue;
                    field.set(view, CLEAR);
                    Map<Field, Object> cleared = FIELDS.get(view);
                    if (cleared == null) {
                        cleared = new HashMap<Field, Object>();
                        FIELDS.put(view, cleared);
                    }
                    cleared.put(field, value);
                    noteSurface(root, color);
                    changed = true;
                } catch (Throwable ignored) {
                }
            }
            if (changed) view.invalidate();
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) fields(group.getChildAt(i), root, surfaces, video, width, height);
        }
    }

    /** The instance Drawable fields TikTok's own classes declare (not Android's), cached. */
    private static List<Field> drawableFields(Class<?> start) {
        List<Field> fields = FIELD_CACHE.get(start);
        if (fields != null) return fields;
        fields = new ArrayList<Field>();
        for (Class<?> type = start; type != null; type = type.getSuperclass()) {
            String name = type.getName();
            if (name.startsWith("android.") || name.startsWith("java.")) break;
            try {
                for (Field field : type.getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers()) || field.getType() != Drawable.class) continue;
                    field.setAccessible(true);
                    fields.add(field);
                }
            } catch (Throwable ignored) {
            }
        }
        FIELD_CACHE.put(start, fields);
        return fields;
    }

    /**
     * The first view below [view] on the way to the video that is clearly shorter than it (the
     * feed's pager, without the bars around it), or null.
     */
    private static View innerVideo(View view, Set<View> video, int height) {
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (!video.contains(child)) continue;
            if (child.getHeight() < view.getHeight() - height * 0.02f) return child;
            return innerVideo(child, video, height);
        }
        return null;
    }

    /**
     * Compose screens paint their surface themselves, so there is no background to remove.
     * Instead they are drawn into a layer whose filter turns pixels of the surface's brightness
     * transparent and keeps everything that differs from it (text, cards, icons) opaque.
     */
    private static void compose(View view, View root, Set<View> video, int width, int height) {
        if (view instanceof BackgroundView || view.getVisibility() == View.GONE) return;
        if (view.getClass().getName().equals("androidx.compose.ui.platform.AndroidComposeView")) {
            if (!FILTERED.containsKey(view) && !video.contains(view)
                    && view.getWidth() >= width * MIN_WIDTH && view.getHeight() >= height * 0.5f) {
                int surface = composeSurface(root);
                double light = luminance(surface);
                boolean dark = light < 0.5;
                // alpha' = s * (lum - t * a) on dark surfaces, s * (t * a - lum) on light ones.
                float sign = dark ? 1f : -1f;
                float k = COMPOSE_STEEPNESS * sign;
                float t = (float) light;
                android.graphics.ColorMatrix matrix = new android.graphics.ColorMatrix(new float[]{
                        1, 0, 0, 0, 0,
                        0, 1, 0, 0, 0,
                        0, 0, 1, 0, 0,
                        k * 0.299f, k * 0.587f, k * 0.114f, -k * t, 0});
                android.graphics.Paint paint = new android.graphics.Paint();
                paint.setColorFilter(new android.graphics.ColorMatrixColorFilter(matrix));
                FILTERED.put(view, view.getLayerType());
                view.setLayerType(View.LAYER_TYPE_HARDWARE, paint);
                noteSurface(root, surface);
            }
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) compose(group.getChildAt(i), root, video, width, height);
        }
    }

    /** The color a Compose screen most likely paints as its surface: the window's. */
    private static int composeSurface(View root) {
        Drawable window = root.getBackground();
        if (window instanceof ColorDrawable && (((ColorDrawable) window).getColor() >>> 24) != 0) {
            return ((ColorDrawable) window).getColor() | 0xFF000000;
        }
        try {
            TypedArray attrs = root.getContext().obtainStyledAttributes(new int[]{android.R.attr.colorBackground});
            int color = attrs.getColor(0, 0xFFFFFFFF);
            attrs.recycle();
            return color | 0xFF000000;
        } catch (Throwable t) {
            return 0xFFFFFFFF;
        }
    }

    static double luminance(int color) {
        return (0.299 * ((color >> 16) & 0xFF) + 0.587 * ((color >> 8) & 0xFF) + 0.114 * (color & 0xFF)) / 255d;
    }

    /** The single fill color of a plain background (color, or a one-color shape), else 0. */
    private static int plainColor(Drawable background) {
        if (background instanceof ColorDrawable) return ((ColorDrawable) background).getColor();
        if (android.os.Build.VERSION.SDK_INT >= 24 && background instanceof android.graphics.drawable.GradientDrawable) {
            android.graphics.drawable.GradientDrawable shape = (android.graphics.drawable.GradientDrawable) background;
            if (shape.getColors() != null) return 0; // A real gradient (TikTok's profile theme) stays.
            android.content.res.ColorStateList fill = shape.getColor();
            return fill == null ? 0 : fill.getDefaultColor();
        }
        return 0;
    }

    private static void restoreAll() {
        List<Map.Entry<View, Drawable>> entries = new ArrayList<Map.Entry<View, Drawable>>(STRIPPED.entrySet());
        for (Map.Entry<View, Drawable> entry : entries) {
            View view = entry.getKey();
            if (view != null && view.getBackground() == null) view.setBackground(entry.getValue());
        }
        STRIPPED.clear();
        for (Map.Entry<View, Map<Field, Object>> entry : new ArrayList<Map.Entry<View, Map<Field, Object>>>(FIELDS.entrySet())) {
            View view = entry.getKey();
            if (view == null) continue;
            for (Map.Entry<Field, Object> field : entry.getValue().entrySet()) {
                try {
                    if (field.getKey().get(view) == CLEAR) field.getKey().set(view, field.getValue());
                } catch (Throwable ignored) {
                }
            }
            view.invalidate();
        }
        FIELDS.clear();
        for (Map.Entry<View, Integer> entry : new ArrayList<Map.Entry<View, Integer>>(FILTERED.entrySet())) {
            View view = entry.getKey();
            if (view != null) view.setLayerType(entry.getValue(), null);
        }
        FILTERED.clear();
        for (Map.Entry<View, Drawable> entry : new ArrayList<Map.Entry<View, Drawable>>(GIVEN.entrySet())) {
            View view = entry.getKey();
            if (view != null && view.getBackground() == entry.getValue()) view.setBackground(null);
        }
        GIVEN.clear();
        for (Map.Entry<Window, int[]> entry : new ArrayList<Map.Entry<Window, int[]>>(BARS.entrySet())) {
            Window window = entry.getKey();
            if (window == null) continue;
            try {
                if (entry.getValue()[0] != 0 && window.getStatusBarColor() == 0) window.setStatusBarColor(entry.getValue()[0]);
                if (entry.getValue()[1] != 0 && window.getNavigationBarColor() == 0) window.setNavigationBarColor(entry.getValue()[1]);
            } catch (Throwable ignored) {
            }
        }
        BARS.clear();
    }
}
