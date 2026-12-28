package app.schweizerle.extension.beeper;

import android.content.SharedPreferences;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Region;
import android.graphics.Shader;

import java.util.HashSet;
import java.util.Set;

/**
 * Glass for the app's own surfaces.
 *
 * Transparent Surface markers reveal the window's header or contact image.
 *
 * Shine: shapes filled with one of the translucent surface colors (bubbles, fields, buttons, the
 * navigation pills) get a faint top sheen and a hairline of light along their top edge. Only with
 * the glass material; with the solid one surfaces stay opaque and plain.
 */
@SuppressWarnings("unused")
public final class Surfaces {

    public static final String BARS_CONTACT = "contact";
    public static final String BARS_MIST = "mist";
    public static final String BARS_CLEAR = "clear";
    public static final String BARS_SOLID = "solid";
    public static final String BARS_FADE = "fade";
    public static final String BARS_FLOATING = "floating";
    public static final String MATERIAL_GLASS = "glass";
    public static final String MATERIAL_SOLID = "solid";

    /**
     * The theme's surface colour keeps its own RGB and only gets this reserved alpha. Beeper derives
     * scrims, chips and overlays from it with copy(alpha), so a made-up colour would show up there.
     */
    static final int BAR_ALPHA = 0x01000000;

    /** Buttons and fields (pill shapes of this height) float over content and need a darker base. */
    private static final float CONTROL_MIN_DP = 36f;
    private static final float CONTROL_MAX_DP = 64f;
    private static final float CONTROL_BASE_ALPHA = 0.55f;
    private static final float MIN_SHINE_DP = 20f;
    /** Distance from a corner at which a rounded corner is already outside the shape. */
    private static final float CORNER_PROBE_DP = 1f;
    private static final float SHEEN_ALPHA = 0.08f;
    /** The light edge is half a dp: bright on top, gone by the middle of the shape. */
    private static final float EDGE_TOP_ALPHA = 0.42f;
    private static final float EDGE_DP = 0.5f;
    /** Menus and popups: narrower than this share of the screen, at least this high. */
    private static final float PANEL_MAX_WIDTH = 0.85f;
    private static final float PANEL_MIN_DP = 40f;
    private static final float PANEL_SHEEN_DP = 28f;
    private static final int MAX_GLASS_COLORS = 128;
    /** Sheets and dialogs, and small chips, that Beeper fills with the plain surface colour. */
    private static final float SHEET_ALPHA = .97f;
    private static final float CHIP_ALPHA = .84f;
    private static final int DAY_SHADE = 0xFF16202E;

    private static final Set<Integer> GLASS_COLORS = new HashSet<>();
    private static final Paint FILL = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint SHEEN = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint EDGE = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF RECT = new RectF();
    private static final RectF PATH_BOUNDS = new RectF();
    private static final android.graphics.Matrix MATRIX = new android.graphics.Matrix();
    /** Sheen and edge as unit gradients from 0 to 1; each draw only moves them with a matrix. */
    private static final LinearGradient SHEEN_SHADER = new LinearGradient(0f, 0f, 0f, 1f,
            alpha(Color.WHITE, SHEEN_ALPHA), Color.TRANSPARENT, Shader.TileMode.CLAMP);
    private static final LinearGradient EDGE_SHADER = new LinearGradient(0f, 0f, 1f, 1f,
            new int[]{alpha(Color.WHITE, EDGE_TOP_ALPHA), 0x28FFFFFF, 0x08FFFFFF, 0x34FFFFFF},
            new float[]{0f, .32f, .66f, 1f}, Shader.TileMode.CLAMP);
    /** On a light theme glass catches more light on top and shows a fine shadow line below. */
    private static final LinearGradient DAY_SHEEN_SHADER = new LinearGradient(0f, 0f, 0f, 1f,
            alpha(Color.WHITE, .38f), 0x00FFFFFF, Shader.TileMode.CLAMP);
    private static final LinearGradient DAY_EDGE_SHADER = new LinearGradient(0f, 0f, .35f, 1f,
            new int[]{alpha(Color.WHITE, .95f), alpha(Color.WHITE, .30f), alpha(DAY_SHADE, .05f), alpha(DAY_SHADE, .17f)},
            new float[]{0f, .36f, .68f, 1f}, Shader.TileMode.CLAMP);
    /** Whether a path has only round corners, remembered per path and bounds. */
    private static final java.util.WeakHashMap<Path, float[]> CORNERS = new java.util.WeakHashMap<>();
    private static final Path PATH = new Path();

    private static float glassOpacity;
    private static String barStyle;
    private static Boolean glass;

    static void resetSettings() {
        barStyle = null;
        glass = null;
        // A retained Material scheme still points at these colours after an activity recreation.
        // Discard them only if this edit actually changes translucent roles.
        if (glassOpacity != SchemeColors.surfaceOpacity() || !isGlass()) GLASS_COLORS.clear();
        CORNERS.clear();
    }

    private Surfaces() {
    }

    static String barStyle() {
        if (barStyle == null) {
            SharedPreferences preferences = PatchSettings.preferences();
            if (preferences == null) {
                return BARS_SOLID;
            }
            barStyle = preferences.getString(PatchSettings.KEY_BAR_STYLE, PatchSettings.DEFAULT_BAR_STYLE);
        }
        return barStyle;
    }

    /** True with the glass material: surfaces are see-through and get sheen and a light edge. */
    static boolean isGlass() {
        if (glass == null) {
            SharedPreferences preferences = PatchSettings.preferences();
            if (preferences == null) {
                return true;
            }
            glass = !MATERIAL_SOLID.equals(
                    preferences.getString(PatchSettings.KEY_MATERIAL, PatchSettings.DEFAULT_MATERIAL));
        }
        return glass;
    }

    /**
     * Draws a rectangle filled in a glass surface color that is narrower than the screen: the
     * background of a menu or popup, which Compose draws as a rectangle clipped to its rounded
     * outline. It gets a base below so text stays readable over the list, then sheen and a light
     * line along its top. Returns false for anything else.
     */
    static boolean drawPanel(Canvas canvas, float left, float top, float right, float bottom, Paint paint) {
        if (paint.getShader() != null || paint.getStyle() != Paint.Style.FILL || !isGlass()
                || !isGlassColor(paint.getColor())) {
            return false;
        }
        float density = Resources.getSystem().getDisplayMetrics().density;
        float width = right - left;
        if (width >= Resources.getSystem().getDisplayMetrics().widthPixels * PANEL_MAX_WIDTH
                || bottom - top < PANEL_MIN_DP * density) {
            return false;
        }
        preparePanelBase();
        canvas.drawRect(left, top, right, bottom, FILL);
        canvas.drawRect(left, top, right, bottom, paint);
        MATRIX.setScale(1f, Math.max(1f, PANEL_SHEEN_DP * density));
        MATRIX.postTranslate(0f, top);
        boolean dark = SchemeColors.isDark();
        LinearGradient sheen = dark ? SHEEN_SHADER : DAY_SHEEN_SHADER;
        sheen.setLocalMatrix(MATRIX);
        SHEEN.setShader(sheen);
        canvas.drawRect(left, top, right, bottom, SHEEN);
        FILL.setColor(alpha(Color.WHITE, dark ? .12f : .8f));
        canvas.drawRect(left, top, right, top + Math.max(1f, EDGE_DP * density), FILL);
        return true;
    }

    /** A popup can also be emitted as an already rounded surface above the inbox. */
    private static boolean panelSize(float w, float h, float dp) {
        return h > CONTROL_MAX_DP*dp && w >= 108*dp
                && w < Resources.getSystem().getDisplayMetrics().widthPixels * PANEL_MAX_WIDTH;
    }

    private static void preparePanelBase() {
        FILL.setShader(null);
        FILL.setColor(SchemeColors.baseColor() | 0xff000000);
    }

    static void underlayPath(Canvas c, Path shape, Paint paint) {
        if (paint.getShader() != null || paint.getStyle() != Paint.Style.FILL
                || !isGlassColor(paint.getColor()) || AvatarBackdrop.showsChat()) return;
        shape.computeBounds(PATH_BOUNDS, true);
        float dp = Resources.getSystem().getDisplayMetrics().density;
        if (!panelSize(PATH_BOUNDS.width(), PATH_BOUNDS.height(),dp) || !hasRoundCornersCached(shape,PATH_BOUNDS)) return;
        preparePanelBase();
        c.drawPath(shape,FILL);
    }

    /** Remembers a translucent surface color made by the theme hook, so shapes in it get shine. */
    static synchronized void rememberGlassColor(int argb) {
        glassOpacity = SchemeColors.surfaceOpacity();
        if (GLASS_COLORS.size() < MAX_GLASS_COLORS) {
            GLASS_COLORS.add(argb);
        }
    }

    /** The window owns the entire header. A Compose display list can outlive a route change. */
    static boolean transparentSurface(Paint paint) {
        return paint.getColor() >>> 24 == 1 && paint.getShader() == null;
    }

    /** Bottom sheets, dialogs and chips in the plain surface colour. Only full rectangles stay open. */
    static void drawSheet(Canvas canvas, float left, float top, float right, float bottom, float radius) {
        PATH.rewind();
        RECT.set(left, top, right, bottom);
        PATH.addRoundRect(RECT, radius, radius, Path.Direction.CW);
        drawSheet(canvas, PATH);
    }

    static void drawSheet(Canvas canvas, Path shape) {
        shape.computeBounds(PATH_BOUNDS, true);
        if (PATH_BOUNDS.isEmpty()) return;
        int base = SchemeColors.baseColor(), accent = SchemeColors.primaryColor();
        boolean chip = PATH_BOUNDS.height() < CONTROL_MAX_DP * Resources.getSystem().getDisplayMetrics().density;
        FILL.setShader(null);
        FILL.setColor(alpha(RowGlass.blend(base, accent == 0 ? base : accent, .035f), chip ? CHIP_ALPHA : SHEET_ALPHA));
        canvas.drawPath(shape, FILL);
        if (isGlass()) drawShine(canvas, shape, PATH_BOUNDS);
    }

    public static void previewDock(Canvas canvas, RectF b, float radius, int base, int accent) {
        InboxSurface.dock(canvas, b, radius, 1, base, accent);
    }

    /** Only wide, filled chat controls. A menu, circular button or bubble keeps its own paint. */
    static boolean drawDock(Canvas c, float l, float t, float r, float b, float radius, Paint paint) {
        if (r-l < Resources.getSystem().getDisplayMetrics().widthPixels * .50f
                || !AvatarBackdrop.showsChat() || paint.getShader() != null
                || paint.getStyle() != Paint.Style.FILL || !isGlass() || !isGlassColor(paint.getColor())) return false;
        float dp = Resources.getSystem().getDisplayMetrics().density;
        if (b-t < CONTROL_MIN_DP*dp || b-t > CONTROL_MAX_DP*dp || radius < dp*12) return false;
        RECT.set(l,t,r,b);
        InboxSurface.dock(c, RECT, radius, dp, SchemeColors.baseColor(), SchemeColors.primaryColor());
        FILL.setShader(null);
        FILL.setColor(paint.getColor());
        FILL.setAlpha(Math.round(paint.getAlpha() * .45f));
        c.drawRoundRect(RECT, radius, radius, FILL);
        return true;
    }

    /**
     * Called before a rounded shape is drawn. A glass pill or circle the size of a button or
     * field first gets the theme's background at half strength below it, so it stays readable
     * where the list or chat scrolls underneath it.
     */
    static void underlay(Canvas canvas, float left, float top, float right, float bottom, float radius, Paint paint) {
        if (paint.getShader() != null || paint.getStyle() != Paint.Style.FILL || !isGlass()) {
            return;
        }
        float density = Resources.getSystem().getDisplayMetrics().density;
        float height = bottom - top;
        if (!isGlassColor(paint.getColor())) return;
        if (panelSize(right-left, height, density) && !AvatarBackdrop.showsChat()) {
            preparePanelBase();
            canvas.drawRoundRect(left,top,right,bottom,radius,radius,FILL);
            return;
        }
        if (height < CONTROL_MIN_DP * density || height > CONTROL_MAX_DP * density
                || radius < height / 2f - density) return;
        FILL.setShader(null);
        FILL.setColor(alpha(SchemeColors.baseColor(), CONTROL_BASE_ALPHA));
        RECT.set(left, top, right, bottom);
        canvas.drawRoundRect(RECT, radius, radius, FILL);
    }

    /** Called after a rounded shape was drawn: adds sheen and edge if it was a glass surface. */
    static void shine(Canvas canvas, float left, float top, float right, float bottom, float radius, Paint paint) {
        if (!isShineCandidate(paint, bottom - top)) {
            return;
        }
        PATH.rewind();
        RECT.set(left, top, right, bottom);
        PATH.addRoundRect(RECT, radius, radius, Path.Direction.CW);
        drawShine(canvas, PATH, RECT);
    }

    /** Called after a path was drawn: adds sheen and edge if it was a glass surface (a bubble, say). */
    static void shinePath(Canvas canvas, Path path, Paint paint) {
        if (paint.getShader() != null || paint.getStyle() != Paint.Style.FILL) {
            return;
        }
        path.computeBounds(PATH_BOUNDS, true);
        if (isShineCandidate(paint, PATH_BOUNDS.height()) && hasRoundCornersCached(path, PATH_BOUNDS)) {
            drawShine(canvas, path, PATH_BOUNDS);
        }
    }

    private static boolean hasRoundCornersCached(Path path, RectF bounds) {
        float[] known = CORNERS.get(path);
        if (known != null && known[0] == bounds.left && known[1] == bounds.top
                && known[2] == bounds.right && known[3] == bounds.bottom) {
            return known[4] != 0f;
        }
        boolean round = hasRoundCorners(path, bounds);
        CORNERS.put(path, new float[]{bounds.left, bounds.top, bounds.right, bounds.bottom, round ? 1f : 0f});
        return round;
    }

    /**
     * False for a path with a square corner: a middle or end piece of a grouped list, whose
     * neighbours are plain rectangles. An edge on it alone would draw lines across the group.
     */
    private static boolean hasRoundCorners(Path path, RectF bounds) {
        Region region = new Region();
        region.setPath(path, new Region((int) Math.floor(bounds.left), (int) Math.floor(bounds.top),
                (int) Math.ceil(bounds.right), (int) Math.ceil(bounds.bottom)));
        int probe = Math.round(CORNER_PROBE_DP * Resources.getSystem().getDisplayMetrics().density);
        int left = (int) bounds.left + probe;
        int top = (int) bounds.top + probe;
        int right = (int) bounds.right - probe - 1;
        int bottom = (int) bounds.bottom - probe - 1;
        return !region.contains(left, top) && !region.contains(right, top)
                && !region.contains(left, bottom) && !region.contains(right, bottom);
    }

    private static boolean isShineCandidate(Paint paint, float height) {
        if (paint.getShader() != null || paint.getStyle() != Paint.Style.FILL || !isGlass()) {
            return false;
        }
        float density = Resources.getSystem().getDisplayMetrics().density;
        if (height < MIN_SHINE_DP * density) {
            return false;
        }
        return isGlassColor(paint.getColor());
    }

    static synchronized boolean isGlassColor(int argb) {
        return GLASS_COLORS.contains(argb);
    }

    /**
     * A faint sheen on the top half and a half-dp edge of light that is brightest on top and gone
     * by the middle. The edge is stroked at twice its width inside a clip, so only its inner half
     * shows and the shape keeps its size.
     */
    private static void drawShine(Canvas canvas, Path shape, RectF bounds) {
        drawShine(canvas, shape, bounds, Resources.getSystem().getDisplayMetrics().density);
    }

    /** Preview coordinates are logical dp, the Compose canvas uses device pixels. */
    public static void drawShine(Canvas canvas, Path shape, RectF bounds, float density) {
        MATRIX.setScale(1f, Math.max(1f, bounds.height() / 2f));
        MATRIX.postTranslate(0f, bounds.top);
        boolean dark = SchemeColors.isDark();
        LinearGradient sheen = dark ? SHEEN_SHADER : DAY_SHEEN_SHADER;
        LinearGradient edge = dark ? EDGE_SHADER : DAY_EDGE_SHADER;
        sheen.setLocalMatrix(MATRIX);
        MATRIX.setScale(Math.max(1f, bounds.width()), Math.max(1f, bounds.height()));
        MATRIX.postTranslate(bounds.left, bounds.top);
        edge.setLocalMatrix(MATRIX);
        SHEEN.setShader(sheen);
        EDGE.setStyle(Paint.Style.STROKE);
        EDGE.setStrokeWidth(Math.max(1f, 2 * EDGE_DP * density));
        EDGE.setShader(edge);
        canvas.save();
        canvas.clipPath(shape);
        canvas.drawRect(bounds, SHEEN);
        canvas.drawPath(shape, EDGE);
        canvas.restore();
    }

    private static int alpha(int color, float alpha) {
        return (Math.round(255 * Math.max(0f, Math.min(1f, alpha))) << 24) | (color & 0x00FFFFFF);
    }
}
