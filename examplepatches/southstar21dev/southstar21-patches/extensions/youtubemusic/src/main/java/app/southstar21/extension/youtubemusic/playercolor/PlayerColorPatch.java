package app.southstar21.extension.youtubemusic.playercolor;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.VectorDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.southstar21.extension.youtubemusic.liquidglass.LiquidGlassNavBarPatch;

import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;
import app.southstar21.extension.youtubemusic.settings.Settings;

/**
 * Disable dynamic player color: the full player's background stays one neutral color instead of
 * taking on each song's album art colors.
 * <p>
 * YouTube Music colors the player in one method of its player page controller, which takes the
 * two colors (top and bottom) and puts them on the page's gradient, the color that fades in while
 * swiping between songs, and the scrims. The patch calls {@link #color(int)} on both at its start.
 * <p>
 * The lyrics (an engagement panel over the player) take the song's color too, with its album
 * art blurred behind them: while they show, {@link #onMainActivityReady} keeps the panel the
 * neutral color and the blurred art hidden, if that's switched on.
 */
@SuppressWarnings("unused")
public final class PlayerColorPatch {
    /** The color choices, in the menu's order: YouTube Music's own default, black, dark grey, your own. */
    public static final String[] COLOR_NAMES = {"YouTube Music", "Black", "Dark grey", "Custom"};
    private static final int BLACK = Color.BLACK;
    private static final int DARK_GREY = 0xFF1C1C1E;

    /** The player page controller and the song's own colors, last time it colored the player. */
    private static WeakReference<Object> player = new WeakReference<>(null);
    private static int lastTop, lastBottom;
    private static boolean seen;
    private static Method colorMethod;
    private static int defaultColor;
    /** The Up next sheet, and the color YouTube Music last gave it. */
    private static WeakReference<View> queueSheet = new WeakReference<>(null);
    private static int lastQueueColor;
    private static boolean queueSeen;

    private PlayerColorPatch() {
    }

    /** The patch makes this return true. */
    public static boolean isIncluded() {
        return false;
    }

    /**
     * Called by the patch at the start of the method that colors the player, with the colors it
     * was given (the song's, or YouTube Music's default between songs).
     */
    public static void onColors(Object controller, int top, int bottom) {
        if (controller != player.get()) {
            player = new WeakReference<>(controller);
            colorMethod = null;
        }
        lastTop = top;
        lastBottom = bottom;
        seen = true;
    }

    /** Called by the patch on each of the two colors: the neutral color while the patch is on. */
    public static int color(int original) {
        try {
            if (!isIncluded() || !Settings.playerColorEnabled()) return original;
            return neutral();
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Player color", t);
            return original;
        }
    }

    /**
     * Called by the patch with the color YouTube Music gives the Up next sheet (the queue, pulled
     * up over the player), which it takes from the song like the player's background: the
     * neutral color while that's switched on too.
     */
    public static int queueColor(View sheet, int original) {
        try {
            if (sheet != null && sheet != queueSheet.get()) queueSheet = new WeakReference<>(sheet);
            lastQueueColor = original;
            queueSeen = true;
            if (!isIncluded() || !Settings.queueColor()) return original;
            return neutral();
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Queue color", t);
            return original;
        }
    }

    /** The chosen neutral color, opaque. */
    public static int neutral() {
        switch (Settings.playerColorChoice()) {
            case 1:
                return BLACK;
            case 2:
                return DARK_GREY;
            case 3:
                return custom(Settings.playerCustomHue(), Settings.playerCustomShade());
            default:
                return youTubeMusicDefault();
        }
    }

    /**
     * The custom color from its hue (0 to 359) and shade (0 to 100, dark to light): a muted,
     * dark color, so white text stays readable on it at any setting.
     */
    public static int custom(int hue, int shade) {
        float value = 0.10f + 0.30f * Math.max(0, Math.min(100, shade)) / 100f;
        return Color.HSVToColor(new float[]{Math.max(0, Math.min(359, hue)), 0.55f, value});
    }

    /**
     * YouTube Music's own background for the player between songs: its theme's
     * playerPageDefaultBackgroundColor, which is ytm_color_grey_12.
     */
    public static int youTubeMusicDefault() {
        if (defaultColor != 0) return defaultColor;
        Context context = Settings.context();
        if (context == null) return 0xFF030303;
        Resources res = context.getResources();
        // Resources keep the original package name even if the app was renamed (GmsCore support).
        int id = res.getIdentifier("ytm_color_grey_12", "color", "com.google.android.apps.youtube.music");
        if (id == 0) id = res.getIdentifier("ytm_color_grey_12", "color", context.getPackageName());
        defaultColor = id != 0 ? (res.getColor(id, context.getTheme()) | 0xFF000000) : 0xFF030303;
        return defaultColor;
    }

    /**
     * The setting changed: colors the player again right away, by running YouTube Music's own
     * method again with the last song's colors (which the patch then maps).
     */
    public static void reapply() {
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                Object controller = player.get();
                if (controller == null || !seen) return;
                Method method = colorMethod;
                if (method == null) {
                    method = findColorMethod(controller.getClass());
                    if (method == null) return;
                    colorMethod = method;
                }
                method.invoke(controller, lastTop, lastBottom, 250L);
            } catch (Throwable t) {
                Log.e(YouTubeMusicHooks.TAG, "Player color reapply", t);
            }
        });
    }

    /** The Up next setting changed: colors the sheet again right away. */
    public static void reapplyQueue() {
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                View sheet = queueSheet.get();
                if (sheet == null || !queueSeen) return;
                sheet.setBackgroundColor(isIncluded() && Settings.queueColor() ? neutral() : lastQueueColor);
            } catch (Throwable t) {
                Log.e(YouTubeMusicHooks.TAG, "Queue color reapply", t);
            }
        });
    }

    /** The controller's only private (int, int, long) void method: the one the patch hooks. */
    private static Method findColorMethod(Class<?> type) {
        Method found = null;
        for (Method m : type.getDeclaredMethods()) {
            Class<?>[] p = m.getParameterTypes();
            if (m.getReturnType() == void.class && p.length == 3 && p[0] == int.class && p[1] == int.class
                    && p[2] == long.class && Modifier.isPrivate(m.getModifiers())) {
                if (found != null) return null; // More than one: don't guess.
                found = m;
            }
        }
        if (found != null) found.setAccessible(true);
        return found;
    }

    // region Lyrics

    private static WeakReference<Activity> installedOn = new WeakReference<>(null);
    private static int panelId, contentId, headerId;
    private static boolean lyricsPending = true;
    private static WeakReference<View> panelRef = new WeakReference<>(null);
    /** The blurred album art behind the lyrics, and the fades over the lyrics' top and bottom. */
    private static WeakReference<View> blurredArt = new WeakReference<>(null);
    private static final List<WeakReference<ImageView>> fades = new ArrayList<>();
    /** The panel's colored backgrounds (the header and the content). */
    private static final List<WeakReference<View>> panelBackgrounds = new ArrayList<>();
    /** The colors and alphas YouTube Music gave what this changed, to give them back. */
    private static final Map<View, Integer> originalColors = new WeakHashMap<>();
    private static final Map<View, Float> originalAlphas = new WeakHashMap<>();
    private static final Map<ImageView, Integer> tinted = new WeakHashMap<>();

    /** Called by YouTubeMusicHooks whenever the main activity gains or loses focus. */
    public static void onMainActivityReady(Activity activity) {
        try {
            if (installedOn.get() == activity) return;
            installedOn = new WeakReference<>(activity);
            panelId = LiquidGlassNavBarPatch.id(activity, "watch_engagement_panel");
            contentId = LiquidGlassNavBarPatch.id(activity, "panel_content");
            headerId = LiquidGlassNavBarPatch.id(activity, "header_container");
            if (panelId == 0 || contentId == 0) return;
            ViewTreeObserver observer = activity.getWindow().getDecorView().getViewTreeObserver();
            observer.addOnGlobalLayoutListener(() -> lyricsPending = true);
            observer.addOnPreDrawListener(() -> {
                lyrics(activity);
                return true;
            });
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Lyrics color", t);
        }
    }

    /** The Lyrics setting changed: applies it, or gives back what this changed. */
    public static void reapplyLyrics() {
        lyricsPending = true;
        Activity activity = installedOn.get();
        if (activity != null) activity.getWindow().getDecorView().invalidate();
    }

    private static void lyrics(Activity activity) {
        try {
            View panel = panelRef.get();
            if (panel == null || !panel.isAttachedToWindow()) {
                panel = activity.getWindow().getDecorView().findViewById(panelId);
                if (panel == null) return;
                panelRef = new WeakReference<>(panel);
            }
            if (!panel.isShown()) return;
            View content = panel.findViewById(contentId);
            if (content == null) return;
            if (lyricsPending) {
                lyricsPending = false;
                findLyricsViews(panel, content);
            }
            View art = blurredArt.get();
            boolean lyrics = art != null && art.isAttachedToWindow() && isInside(art, content);
            boolean on = isIncluded() && Settings.lyricsColor() && lyrics;
            int neutral = neutral();
            boolean changed = false;
            for (WeakReference<View> ref : panelBackgrounds) {
                View view = ref.get();
                if (view != null) changed |= neutralBackground(view, on, neutral);
            }
            // YouTube Music shares one drawable between the header and the content: only the
            // view that set it last hears of a change, so each one is redrawn.
            if (changed) {
                for (WeakReference<View> ref : panelBackgrounds) {
                    View view = ref.get();
                    if (view != null) view.invalidate();
                }
            }
            if (art != null) setArtHidden(art, on);
            for (WeakReference<ImageView> ref : fades) {
                ImageView fade = ref.get();
                if (fade == null) continue;
                Integer tint = tinted.get(fade);
                if (on && (tint == null || tint != neutral)) {
                    // The fade keeps its shape (its alpha), in the neutral color.
                    fade.setColorFilter(neutral, PorterDuff.Mode.SRC_IN);
                    tinted.put(fade, neutral);
                } else if (!on && tinted.remove(fade) != null) {
                    fade.clearColorFilter();
                }
            }
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Lyrics color", t);
        }
    }

    /**
     * The lyrics' blurred art is an image far bigger than the panel, faded (behind the message that
     * there are no lyrics, an image as wide as the panel; in newer panels, a view that also draws
     * the song's color); the fades over the
     * lyrics are images as wide as the panel beside it, drawn in the song's color. The colored
     * backgrounds are the content's and the header's (and its full-width rows').
     */
    private static void findLyricsViews(View panel, View content) {
        blurredArt = new WeakReference<>(null);
        fades.clear();
        panelBackgrounds.clear();
        View art = findBlurredArt(content, content.getWidth(), content.getHeight());
        if (art == null) return;
        blurredArt = new WeakReference<>(art);
        if (art.getParent() instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup) art.getParent();
            for (int i = 0; i < parent.getChildCount(); i++) {
                View child = parent.getChildAt(i);
                if (child == art || !(child instanceof ImageView)) continue;
                Drawable drawable = ((ImageView) child).getDrawable();
                if (child.getWidth() == content.getWidth() && drawable != null
                        && !(drawable instanceof BitmapDrawable) && !(drawable instanceof VectorDrawable)) {
                    fades.add(new WeakReference<>((ImageView) child));
                }
            }
        }
        if (colorOf(content) == null) return;
        panelBackgrounds.add(new WeakReference<>(content));
        View header = headerId == 0 ? null : panel.findViewById(headerId);
        if (header != null) addHeaderRows(header, header.getWidth());
    }

    private static View findBlurredArt(View view, int width, int height) {
        // Only what shows: the panel keeps its other states' views, hidden.
        if (view.getVisibility() != View.VISIBLE) return null;
        // Far wider than the panel behind the lyrics; as wide as it behind "Lyrics not available".
        if (view instanceof ImageView && view.getWidth() >= width - 1 && view.getHeight() > height * 0.8f
                && view.getAlpha() < 1f) {
            return view;
        }
        // Newer lyrics panels draw the song's color and the blurred art in a view of their own.
        if (view.getClass().getName().endsWith("DynamicBackgroundView") && view.getWidth() >= width - 1) {
            return view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findBlurredArt(group.getChildAt(i), width, height);
                if (found != null) return found;
            }
        }
        return null;
    }

    /** The header and its rows as wide as it with a colored background (not its small badges). */
    private static void addHeaderRows(View view, int width) {
        if (colorOf(view) != null && view.getWidth() >= width - 1) panelBackgrounds.add(new WeakReference<>(view));
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) addHeaderRows(group.getChildAt(i), width);
        }
    }

    private static Integer colorOf(View view) {
        if (!(view.getBackground() instanceof GradientDrawable)) return null;
        ColorStateList color = ((GradientDrawable) view.getBackground()).getColor();
        return color == null ? null : color.getDefaultColor();
    }

    /** @return whether the color changed. */
    private static boolean neutralBackground(View view, boolean on, int neutral) {
        if (!(view.getBackground() instanceof GradientDrawable)) return false;
        GradientDrawable background = (GradientDrawable) view.getBackground().mutate();
        Integer current = colorOf(view);
        if (current == null) return false;
        if (on) {
            if (current == neutral) return false;
            // YouTube Music's color for this song, to give back later.
            originalColors.put(view, current);
            background.setColor(neutral);
            return true;
        }
        Integer original = originalColors.remove(view);
        if (original == null || current != neutral) return false;
        background.setColor(original);
        return true;
    }

    private static void setArtHidden(View art, boolean hide) {
        if (hide) {
            if (art.getAlpha() == 0f) return;
            originalAlphas.put(art, art.getAlpha());
            art.setAlpha(0f);
        } else {
            Float original = originalAlphas.remove(art);
            if (original != null && art.getAlpha() == 0f) art.setAlpha(original);
        }
    }

    private static boolean isInside(View view, View ancestor) {
        for (Object p = view.getParent(); p instanceof View; p = ((View) p).getParent()) {
            if (p == ancestor) return true;
        }
        return false;
    }

    // endregion
}
