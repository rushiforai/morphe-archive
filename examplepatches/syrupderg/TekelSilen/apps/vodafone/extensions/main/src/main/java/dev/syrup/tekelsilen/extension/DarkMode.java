package dev.syrup.tekelsilen.extension;

import android.app.Activity;
import android.app.Application;
import android.app.UiModeManager;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.BlendModeColorFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.ColorFilter;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsetsController;
import android.webkit.WebView;
import android.widget.ImageView;

import app.reseam.runtime.Export;

import dev.syrup.tekelsilen.vodafone.settings.AppearanceSettings;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Fills the gaps of Android's automatic darkening, which is used for everything that is made of views.
 *
 * <p>It can not tell text from its background in screens made with Compose, so the colors of those
 * are changed here, while drawing. It also skips most pictures that are used as a background.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class DarkMode {
    /** Paths that are larger are surfaces, smaller ones are icons. In pixels. */
    private static final int SURFACE_WIDTH = 300;
    private static final int SURFACE_HEIGHT = 100;

    /** Colors that are more vivid are kept, like the red of Vodafone. */
    private static final float VIVID = 0.35f;

    /** Also used in the colors for the night. */
    static final int START_BACKGROUND = 0xFF1B1B1B;

    /** Values of AppCompatDelegate. */
    private static final int ALWAYS_LIGHT = 1;
    private static final int NOT_SET = -100;

    private static final ThreadLocal<Paint> PAINT = ThreadLocal.withInitial(Paint::new);

    /** Set on a thread while the app creates its start screen on it. */
    private static final ThreadLocal<Boolean> STARTING = new ThreadLocal<>();

    /** These load web pages that are not texts of the app: ads, captchas and the payment pages of banks. */
    private static final String[] OTHER_PAGES = {
            "com.netmera.", "com.hcaptcha.", "com.vodafone.selfservis.core.payment.",
    };

    private static final Map<Bitmap, Boolean> LIGHT_PICTURES = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Bitmap, Boolean> LIGHT_BACKGROUNDS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Bitmap, Boolean> DARK_ICONS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Bitmap, Bitmap> DARKENED = new WeakHashMap<>();
    /** Texts that are shown as a web page, and whether they are dark now. */
    private static final Map<WebView, Boolean> TEXT_PAGES = new WeakHashMap<>();

    /** Inverts the lightness but keeps the hue. White becomes a dark gray instead of black. */
    private static final ColorMatrixColorFilter INVERT = new ColorMatrixColorFilter(invertLightness(24));

    /** The same for web pages, but white gets the color of the cards and sheets that they are in. */
    private static final ColorMatrixColorFilter INVERT_PAGE = new ColorMatrixColorFilter(invertLightness(36));

    private static final ColorFilter OTHER_FILTER = new ColorMatrixColorFilter(new ColorMatrix());
    private static final Shader OTHER_SHADER = new LinearGradient(0, 0, 1, 1, 0, 0, Shader.TileMode.CLAMP);

    /** @param white what white becomes, from 0 to 255 */
    private static ColorMatrix invertLightness(int white) {
        // Inverts all channels, then turns the hue by 180 degrees.
        ColorMatrix matrix = new ColorMatrix(new float[] {
                -1, 0, 0, 0, 255,
                0, -1, 0, 0, 255,
                0, 0, -1, 0, 255,
                0, 0, 0, 1, 0,
        });
        matrix.postConcat(new ColorMatrix(new float[] {
                -0.574f, 1.430f, 0.144f, 0, 0,
                0.426f, 0.430f, 0.144f, 0, 0,
                0.426f, 1.430f, -0.856f, 0, 0,
                0, 0, 0, 1, 0,
        }));
        float scale = (248 - white) / 255f;
        matrix.postConcat(new ColorMatrix(new float[] {
                scale, 0, 0, 0, white,
                0, scale, 0, 0, white,
                0, 0, scale, 0, white,
                0, 0, 0, 1, 0,
        }));
        return matrix;
    }

    private static boolean isOn() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && isNight(Resources.getSystem()) && isAllowed();
    }

    /** Whether the app may be dark. Since Android 12, the system takes care of that instead. */
    static boolean isAllowed() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S || !LIGHT.equals(selectedMode());
    }

    /** Values of the dark mode setting, as the settings module declares them. */
    private static final String LIGHT = "light";
    private static final String DARK = "dark";

    private static String selectedMode() {
        return AppearanceSettings.darkMode.getValue();
    }

    /** Called when the theme is changed in the settings. Android remembers it and updates all open screens. */
    @Export
    public static void applySetting(Context context) {
        if (context == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return;
        String mode = selectedMode();
        context.getSystemService(UiModeManager.class).setApplicationNightMode(
                LIGHT.equals(mode) ? UiModeManager.MODE_NIGHT_NO
                        : DARK.equals(mode) ? UiModeManager.MODE_NIGHT_YES
                        : UiModeManager.MODE_NIGHT_AUTO);
    }

    /** Whether this screen is shown dark. */
    static boolean isDark(Context context) {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && isAllowed() && isNight(context.getResources());
    }

    private static boolean isNight(Resources resources) {
        return (resources.getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    // Compose

    /** Called before the app shows its start screen, and after it did. */
    @Export
    public static void beginStart() {
        STARTING.set(true);
    }

    @Export
    public static void endStart() {
        STARTING.remove();
    }

    /** Whether a background that is set now belongs to the start screen. */
    @Export
    public static boolean isStarting() {
        return STARTING.get() != null;
    }

    /** The background of the logo while the app starts. Compose keeps colors in the upper half of a long. */
    @Export
    public static long startColor(long red) {
        return isOn() ? (long) START_BACKGROUND << 32 : red;
    }

    /** Rectangles, circles and the like. */
    @Export
    public static Paint shape(Paint paint) {
        if (!isOn()) return paint;
        return paint.getStyle() == Paint.Style.STROKE ? recolor(paint, true, true) : recolor(paint, true, false);
    }

    @Export
    public static Paint line(Paint paint) {
        return isOn() ? recolor(paint, true, true) : paint;
    }

    @Export
    public static Paint path(Path path, Paint paint) {
        if (!isOn()) return paint;
        if (paint.getStyle() == Paint.Style.STROKE) return recolor(paint, true, true);
        RectF bounds = new RectF();
        path.computeBounds(bounds, true);
        boolean surface = bounds.width() >= SURFACE_WIDTH && bounds.height() >= SURFACE_HEIGHT;
        return recolor(paint, surface, !surface);
    }

    @Export
    public static Paint text(Paint paint) {
        return isOn() ? recolor(paint, false, true) : paint;
    }

    @Export
    public static Paint picture(Bitmap bitmap, Paint paint) {
        if (!isOn()) return paint;
        ColorFilter filter = paint == null ? null : paint.getColorFilter();
        if (filter instanceof BlendModeColorFilter) {
            // Icons with a single color.
            BlendModeColorFilter tint = (BlendModeColorFilter) filter;
            int color = adapt(tint.getColor(), false, true);
            if (color == tint.getColor()) return paint;
            return copy(paint, new BlendModeColorFilter(color, tint.getMode()));
        }
        if (filter != null || !(isLargeAndLight(bitmap) || isDarkIcon(bitmap))) return paint;
        return copy(paint, INVERT);
    }

    private static Paint copy(Paint paint, ColorFilter filter) {
        Paint copy = PAINT.get();
        if (paint == null) copy.reset(); else copy.set(paint);
        // Paints pass on a removed filter or shader to the native side when they are used, which a copy misses.
        // It would keep the old one, unless they are changed here.
        copy.setColorFilter(OTHER_FILTER);
        copy.setColorFilter(filter);
        Shader shader = copy.getShader();
        copy.setShader(OTHER_SHADER);
        copy.setShader(shader);
        return copy;
    }

    private static Paint recolor(Paint paint, boolean darken, boolean lighten) {
        if (paint == null || paint.getShader() != null) return paint;
        int color = adapt(paint.getColor(), darken, lighten);
        if (color == paint.getColor()) return paint;
        Paint copy = copy(paint, paint.getColorFilter());
        copy.setColor(color);
        return copy;
    }

    private static int adapt(int color, boolean darken, boolean lighten) {
        int max = Math.max(Color.red(color), Math.max(Color.green(color), Color.blue(color)));
        int min = Math.min(Color.red(color), Math.min(Color.green(color), Color.blue(color)));
        float lightness = (max + min) / 510f;
        float chroma = (max - min) / 255f;
        if (chroma > VIVID) return lighten && !darken ? brighten(color) : color;

        float target;
        if (darken && lightness > 0.5f) {
            // White cards stay a bit lighter than the light gray page behind them.
            target = lightness > 0.97f ? 0.14f : lightness > 0.9f ? 0.09f : 1.08f - lightness;
        } else if (lighten && lightness < 0.6f) {
            target = Math.min(0.95f, 1f - lightness * 0.7f);
        } else {
            return color;
        }
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        hsv[1] = Math.min(hsv[1], 0.3f);
        hsv[2] = target;
        return Color.HSVToColor(Color.alpha(color), hsv);
    }

    /** Dark blue and green text is hard to read on a dark background. Red is fine. */
    private static int brighten(int color) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        if (hsv[0] < 60 || hsv[0] > 320 || hsv[2] > 0.75f) return color;
        hsv[2] = 0.8f;
        hsv[1] *= 0.8f;
        return Color.HSVToColor(Color.alpha(color), hsv);
    }

    // Pictures

    private static boolean isLargeAndLight(Bitmap bitmap) {
        if (bitmap == null || bitmap.isRecycled()) return false;
        if (bitmap.getWidth() < SURFACE_WIDTH || bitmap.getHeight() < SURFACE_HEIGHT) return false;
        Boolean known = LIGHT_PICTURES.get(bitmap);
        if (known == null) {
            // Mostly transparent pictures are drawings on top of something else.
            known = isLight(bitmap, 100);
            LIGHT_PICTURES.put(bitmap, known);
        }
        return known;
    }

    /**
     * Backgrounds can be smaller and have gaps. Android would also darken those, but its guess differs between
     * the left and the right half of the bottom bar with TOBi.
     */
    private static boolean isLightBackground(Bitmap bitmap) {
        if (bitmap == null || bitmap.isRecycled()) return false;
        if (bitmap.getWidth() < SURFACE_HEIGHT || bitmap.getHeight() < SURFACE_HEIGHT) return false;
        Boolean known = LIGHT_BACKGROUNDS.get(bitmap);
        if (known == null) {
            known = isLight(bitmap, 40);
            LIGHT_BACKGROUNDS.put(bitmap, known);
        }
        return known;
    }

    private static boolean isDarkIcon(Bitmap bitmap) {
        if (bitmap == null || bitmap.isRecycled() || bitmap.getConfig() == Bitmap.Config.ALPHA_8) return false;
        if (bitmap.getWidth() > SURFACE_WIDTH || bitmap.getHeight() > SURFACE_WIDTH) return false;
        Boolean known = DARK_ICONS.get(bitmap);
        if (known == null) {
            known = isDark(bitmap);
            DARK_ICONS.put(bitmap, known);
        }
        return known;
    }

    /** Whether everything that is visible is black or dark gray. */
    private static boolean isDark(Bitmap bitmap) {
        Bitmap software = bitmap.getConfig() == Bitmap.Config.HARDWARE
                ? bitmap.copy(Bitmap.Config.ARGB_8888, false) : bitmap;
        if (software == null) return false;
        int width = software.getWidth();
        int[] row = new int[width];
        int dark = 0;
        int visible = 0;
        for (int y = 0; y < software.getHeight(); y += 2) {
            software.getPixels(row, 0, width, 0, y, width, 1);
            for (int color : row) {
                if (Color.alpha(color) < 128) continue;
                visible++;
                int max = Math.max(Color.red(color), Math.max(Color.green(color), Color.blue(color)));
                int min = Math.min(Color.red(color), Math.min(Color.green(color), Color.blue(color)));
                if (max < 130 && max - min < 40) dark++;
            }
        }
        return visible > 0 && dark > visible * 0.9;
    }

    private static boolean isLight(Bitmap bitmap, int minVisible) {
        Bitmap software = bitmap.getConfig() == Bitmap.Config.HARDWARE
                ? bitmap.copy(Bitmap.Config.ARGB_8888, false) : bitmap;
        if (software == null) return false;
        int light = 0;
        int visible = 0;
        for (int y = 0; y < 12; y++) {
            for (int x = 0; x < 12; x++) {
                int color = software.getPixel(
                        (2 * x + 1) * software.getWidth() / 24, (2 * y + 1) * software.getHeight() / 24);
                if (Color.alpha(color) < 40) continue;
                visible++;
                if (Color.luminance(color) > 0.55f) light++;
            }
        }
        return visible > minVisible && light > visible * 0.8;
    }

    private static Bitmap darkened(Bitmap bitmap) {
        Bitmap result = DARKENED.get(bitmap);
        if (result == null) {
            Bitmap source = bitmap.getConfig() == Bitmap.Config.HARDWARE
                    ? bitmap.copy(Bitmap.Config.ARGB_8888, false) : bitmap;
            result = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.ARGB_8888);
            result.setDensity(bitmap.getDensity());
            Paint paint = new Paint();
            paint.setColorFilter(INVERT);
            new Canvas(result).drawBitmap(source, 0, 0, paint);
            DARKENED.put(bitmap, result);
            LIGHT_PICTURES.put(result, false);
            LIGHT_BACKGROUNDS.put(result, false);
        }
        return result;
    }

    // Views

    /** Called when the app starts. Returns the night mode for AppCompat: always light, or like the rest of the app. */
    @Export
    public static int watch(Application application) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q || !isAllowed()) return ALWAYS_LIGHT;
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle state) {
                // Some screens stay open when the theme changes, so this has to work in both directions.
                View root = activity.getWindow().getDecorView();
                SystemBars bars = new SystemBars(activity.getWindow());
                boolean[] wasNight = {false};
                root.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
                    boolean night = isNight(activity.getResources());
                    if (night) {
                        updatePictures(root, true);
                        bars.lighten();
                    } else if (wasNight[0]) {
                        updatePictures(root, false);
                        bars.restore();
                    }
                    updateTextPages();
                    wasNight[0] = night;
                });
            }

            @Override public void onActivityStarted(Activity activity) { }
            @Override public void onActivityResumed(Activity activity) { }
            @Override public void onActivityPaused(Activity activity) { }
            @Override public void onActivityStopped(Activity activity) { }
            @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
            @Override public void onActivityDestroyed(Activity activity) { }
        });
        return NOT_SET;
    }

    /** Makes the clock and the other icons of the system white. */
    private static final class SystemBars {
        private static final int DARK_FLAGS =
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        private static final int DARK_APPEARANCE = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;

        private final Window window;
        private int removedFlags;
        private int removedAppearance;

        SystemBars(Window window) {
            this.window = window;
        }

        void lighten() {
            View root = window.getDecorView();
            int flags = root.getSystemUiVisibility();
            if ((flags & DARK_FLAGS) != 0) {
                removedFlags |= flags & DARK_FLAGS;
                root.setSystemUiVisibility(flags & ~DARK_FLAGS);
            }
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return;
            WindowInsetsController controller = window.getInsetsController();
            if (controller == null) return;
            int appearance = controller.getSystemBarsAppearance() & DARK_APPEARANCE;
            if (appearance != 0) {
                removedAppearance |= appearance;
                controller.setSystemBarsAppearance(0, DARK_APPEARANCE);
            }
        }

        void restore() {
            View root = window.getDecorView();
            if (removedFlags != 0) root.setSystemUiVisibility(root.getSystemUiVisibility() | removedFlags);
            if (removedAppearance != 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                WindowInsetsController controller = window.getInsetsController();
                if (controller != null) controller.setSystemBarsAppearance(removedAppearance, removedAppearance);
            }
            removedFlags = 0;
            removedAppearance = 0;
        }
    }

    /** A darkened picture that remembers what it replaced. */
    private static final class DarkPicture extends BitmapDrawable {
        final BitmapDrawable original;

        DarkPicture(Resources resources, BitmapDrawable original) {
            super(resources, darkened(original.getBitmap()));
            this.original = original;
            setGravity(original.getGravity());
        }

        /** Android may take a picture for an icon and make it light again. It leaves shaders alone. */
        @Override
        public void draw(Canvas canvas) {
            Bitmap bitmap = getBitmap();
            if (getGravity() != Gravity.FILL || getBounds().isEmpty()) {
                super.draw(canvas);
                return;
            }
            Matrix matrix = new Matrix();
            matrix.setRectToRect(new RectF(0, 0, bitmap.getWidth(), bitmap.getHeight()),
                    new RectF(getBounds()), Matrix.ScaleToFit.FILL);
            Shader shader = new BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
            shader.setLocalMatrix(matrix);
            Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
            paint.setAlpha(getAlpha());
            paint.setColorFilter(getColorFilter());
            paint.setShader(shader);
            canvas.drawRect(getBounds(), paint);
        }
    }

    private static void updatePictures(View view, boolean night) {
        Drawable background = replacement(view, view.getBackground(), true, night);
        if (background != null) view.setBackground(background);
        if (view instanceof ImageView) {
            Drawable picture = replacement(view, ((ImageView) view).getDrawable(), false, night);
            if (picture != null) ((ImageView) view).setImageDrawable(picture);
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) updatePictures(group.getChildAt(i), night);
        }
    }

    /** Instead of {@link WebView#loadData}. */
    @Export
    public static void loadData(WebView page, String data, String mimeType, String encoding) {
        page.loadData(data, mimeType, encoding);
        // The video player shows subtitles this way, as the only one that encodes them.
        if (!"base64".equals(encoding) && isAppText()) webText(page);
    }

    /** Instead of {@link WebView#loadDataWithBaseURL}. */
    @Export
    public static void loadDataWithBaseURL(WebView page, String baseUrl, String data, String mimeType,
            String encoding, String historyUrl) {
        page.loadDataWithBaseURL(baseUrl, data, mimeType, encoding, historyUrl);
        if (isAppText()) webText(page);
    }

    /** Whether the page that is being loaded is a text of the app, by the class that loads it. */
    private static boolean isAppText() {
        for (StackTraceElement caller : new Throwable().getStackTrace()) {
            String name = caller.getClassName();
            if (name.equals(DarkMode.class.getName())) continue;
            for (String other : OTHER_PAGES) if (name.startsWith(other)) return false;
            return true;
        }
        return true;
    }

    /** Darkens a text page. Real websites stay as they are, because their photos would be inverted too. */
    private static void webText(WebView page) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return;
        if (!TEXT_PAGES.containsKey(page)) TEXT_PAGES.put(page, false);
        updateTextPages();
    }

    private static void updateTextPages() {
        for (Map.Entry<WebView, Boolean> entry : TEXT_PAGES.entrySet()) {
            WebView page = entry.getKey();
            if (page == null) continue;
            boolean night = isAllowed() && isNight(page.getResources());
            if (night == entry.getValue()) continue;
            Paint paint = new Paint();
            paint.setColorFilter(INVERT_PAGE);
            page.setLayerType(night ? View.LAYER_TYPE_HARDWARE : View.LAYER_TYPE_NONE, night ? paint : null);
            entry.setValue(night);
        }
    }

    /** Null if the picture can stay. */
    private static Drawable replacement(View view, Drawable drawable, boolean isBackground, boolean night) {
        if (!night) {
            if (!(drawable instanceof DarkPicture)) return null;
            BitmapDrawable original = ((DarkPicture) drawable).original;
            // The app may have freed the picture since it was replaced. Drawing it would crash.
            return original.getBitmap().isRecycled() ? null : original;
        }
        if (!(drawable instanceof BitmapDrawable)) return null;
        BitmapDrawable picture = (BitmapDrawable) drawable;
        Bitmap bitmap = picture.getBitmap();
        return (isBackground ? isLightBackground(bitmap) : isLargeAndLight(bitmap)) ? new DarkPicture(view.getResources(), picture) : null;
    }
}
