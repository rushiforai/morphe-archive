package app.schweizerle.extension.beeper;

import android.content.SharedPreferences;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.util.LruCache;
import android.graphics.RectF;
import android.graphics.RenderNode;
import android.graphics.Shader;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * Inbox materials and Compose drawing hooks.
 *
 * A row's background color is replaced by a marker: an alpha no theme color uses and, in the RGB
 * bits, the number of a registered style. Compose draws the background as a rectangle through one
 * canvas method, which calls {@link #drawRect}; for a marker it draws the row instead. Drawing
 * happens inside the row's own draw pass, so it moves with the row exactly.
 */
@SuppressWarnings("unused")
public final class RowGlass {

    public static final String LIST_WAVE = "wave";
    public static final String LIST_TRACK = "track";
    public static final String LIST_LENS = "lens";
    public static final String LIST_PLAIN = "plain";
    public static final String LIST_SHEET = "sheet";
    public static final String LIST_AMBIENT = "ambient";
    public static final String LIST_SILK = "silk";
    public static final String LIST_FOCUS = "focus";
    public static final String LIST_OFF = "off";

    /** Alpha of a marker color, 2 of 255: invisible if anything ever drew it as a plain color. */
    private static final int MARKER_ALPHA = 0x02;
    private static final int MAX_STYLES = 0xFFFF;

    /** The canvas the last row was drawn on; a row draws its divider and badge on the same one. */
    private static WeakReference<Canvas> lastRowCanvas = new WeakReference<>(null);
    private static int lastRowTone;
    private static boolean lastRowAmbient;

    private static final Paint BADGE_FILL = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final List<Style> STYLES = new ArrayList<>();
    private static final LruCache<Long, Row> ROWS = new LruCache<>(96);
    private static String listStyle;
    private static int rowBase, rowAccent;

    static void resetSettings() {
        listStyle = null;
        lastRowCanvas.clear();
        lastRowAmbient = false;
        ROWS.evictAll();
        STYLES.clear();
    }

    private RowGlass() {
    }

    private static final class Style {
        final RowTint.Palette palette;
        final boolean unread;
        final float strength, mix;

        Style(RowTint.Palette palette, float strength, float mix, boolean unread) {
            this.palette = palette;
            this.unread = unread;
            this.strength = strength;
            this.mix = mix;
        }
    }

    // Distinct markers even on the first frame, while both colours may still be unknown.
    static long marker(RowTint.Palette palette, float strength, float mix, boolean unread) {
        int id = unread ? palette.unreadId : palette.readId;
        if (id == 0) {
            if (STYLES.size() >= MAX_STYLES) return 0L;
            STYLES.add(new Style(palette,strength,mix,unread));
            id = STYLES.size();
            if (unread) palette.unreadId = id;
            else palette.readId = id;
        }
        return SchemeColors.fromArgb(tag(0) | id);
    }

    /** A colour no theme uses: alpha 2, the family in the top four bits, then the theme generation. */
    static int tag(int family) {
        return (MARKER_ALPHA << 24) | (family << 20) | (SchemeColors.generation() << 16);
    }

    static boolean isTagged(int color, int family) {
        return (color >>> 20) == ((MARKER_ALPHA << 4) | family);
    }

    /** The tag's own number if the paint carries one of the given family, otherwise -1. */
    static int tagged(Paint paint, int family) {
        int color = paint.getColor();
        return isTagged(color, family) && paint.getShader() == null
                && paint.getStyle() == Paint.Style.FILL ? color & 0xFFFF : -1;
    }

    /** Replaces Canvas.drawRect for every rectangle Compose draws. */
    public static void drawRect(Canvas canvas, float left, float top, float right, float bottom, Paint paint) {
        // With square corners set in the studio, Compose draws a rounded shape as a rectangle.
        if (ChatMoments.draw(canvas, left, top, right, bottom, 0, paint)) return;
        if (MenuSurface.draw(canvas,null,left,top,right,bottom,0,paint)) return;
        if (Optics.draw(canvas, null, left, top, right, bottom, 0, paint)) return;
        if (Surfaces.transparentSurface(paint)) {
            return;
        }
        int id = tagged(paint, 0);
        if (id < 1 || id > STYLES.size()) {
            if (!Surfaces.drawPanel(canvas, left, top, right, bottom, paint)) {
                canvas.drawRect(left, top, right, bottom, paint);
            }
            return;
        }
        try {
            Style style = STYLES.get(id - 1);
            row(id, listStyle(), right - left, bottom - top).draw(canvas, left, top);
            lastRowCanvas = new WeakReference<>(canvas);
            lastRowTone = style.palette.primary == 0 ? 0 : blend(SchemeColors.primaryColor(),
                    onPaper(style.palette.primary, SchemeColors.baseColor()), style.mix);
            lastRowAmbient = style.unread && usesAvatar(listStyle());
        } catch (RuntimeException e) {
            // Leave the row plain rather than break drawing.
        }
    }

    /** Replaces Canvas.drawLine: Beeper's own row dividers are left out, the styles draw their own. */
    public static void drawLine(Canvas canvas, float startX, float startY, float stopX, float stopY, Paint paint) {
        if (startY == stopY && canvas == lastRowCanvas.get()) {
            return;
        }
        if (ReplyLine.isLine(paint)) {
            ReplyLine.drawLine(canvas, startX, startY, stopX, stopY);
            return;
        }
        canvas.drawLine(startX, startY, stopX, stopY, paint);
    }

    /** Replaces Canvas.drawPath for every path Compose draws. */
    public static void drawPath(Canvas canvas, android.graphics.Path path, Paint paint) {
        if (ChatMoments.drawPath(canvas, path, paint)) return;
        if (MenuSurface.draw(canvas,path,0,0,0,0,0,paint)) return;
        if (Optics.draw(canvas, path, 0, 0, 0, 0, 0, paint)) return;
        if (Surfaces.transparentSurface(paint)) {
            Surfaces.drawSheet(canvas, path);
            return;
        }
        Surfaces.underlayPath(canvas, path, paint);
        canvas.drawPath(path, paint);
        Surfaces.shinePath(canvas, path, paint);
    }

    /** Replaces Canvas.drawRoundRect for every rounded rectangle Compose draws. */
    public static void drawRoundRect(Canvas canvas, float left, float top, float right, float bottom,
                                     float radiusX, float radiusY, Paint paint) {
        if (isAmbientBadge(canvas, paint, bottom-top, right-left)) {
            drawPreviewBadge(canvas, new RectF(left, top, right, bottom), lastRowTone,
                    SchemeColors.primaryColor(), SchemeColors.baseColor());
            return;
        }
        if (ChatMoments.draw(canvas, left, top, right, bottom, radiusX, paint)) return;
        if (MenuSurface.draw(canvas,null,left,top,right,bottom,radiusX,paint)) return;
        if (Surfaces.transparentSurface(paint)) {
            Surfaces.drawSheet(canvas, left, top, right, bottom, Math.min(radiusX, radiusY));
            return;
        }
        if (radiusX == radiusY && Optics.draw(canvas, null, left, top, right, bottom, radiusX, paint)) return;
        if (Surfaces.drawDock(canvas, left, top, right, bottom, Math.min(radiusX, radiusY), paint)) return;
        Surfaces.underlay(canvas, left, top, right, bottom, Math.min(radiusX, radiusY), paint);
        canvas.drawRoundRect(left, top, right, bottom, radiusX, radiusY, paint);
        Surfaces.shine(canvas, left, top, right, bottom, Math.min(radiusX, radiusY), paint);
    }

    /** Replaces Canvas.drawCircle for every circle Compose draws. */
    public static void drawCircle(Canvas canvas, float centerX, float centerY, float radius, Paint paint) {
        if (isAmbientBadge(canvas, paint, 2*radius, 2*radius)) {
            drawPreviewBadge(canvas, new RectF(centerX - radius, centerY - radius, centerX + radius, centerY + radius),
                    lastRowTone, SchemeColors.primaryColor(), SchemeColors.baseColor());
            return;
        }
        if (ChatMoments.draw(canvas, centerX - radius, centerY - radius, centerX + radius, centerY + radius, radius, paint)) return;
        Surfaces.underlay(canvas, centerX - radius, centerY - radius, centerX + radius, centerY + radius, radius, paint);
        canvas.drawCircle(centerX, centerY, radius, paint);
        Surfaces.shine(canvas, centerX - radius, centerY - radius, centerX + radius, centerY + radius, radius, paint);
    }

    /**
     * The unread count of a row in the ambient style: a plain shape in the theme's primary color
     * on the row's canvas. It takes the tone of the chat, like the row's light.
     */
    private static boolean isAmbientBadge(Canvas canvas, Paint paint, float h, float w) {
        if (!lastRowAmbient || canvas != lastRowCanvas.get()) return false;
        float dp = Resources.getSystem().getDisplayMetrics().density;
        if (h < 6*dp || h > 32*dp || w > 62*dp) return false;
        int primary = SchemeColors.primaryColor();
        return primary != 0 && paint.getShader() == null
                && (paint.getColor() | 0xFF000000) == (primary | 0xFF000000) && paint.getStyle() == Paint.Style.FILL;
    }

    public static boolean usesAvatar(String style) {
        return !LIST_OFF.equals(style);
    }

    /** Mix the contact hue with the theme so Beeper's foreground keeps its contrast. */
    public static void drawPreviewBadge(Canvas c, RectF b, int tone, int accent, int base) {
        int tint = tone == 0 ? accent : blend(accent, tone, .35f);
        int edge = SchemeColors.isDark(base) ? Color.WHITE : 0xff131824;
        BADGE_FILL.setShader(new LinearGradient(0, b.top, 0, b.bottom,
                blend(tint,edge,.24f),tint,Shader.TileMode.CLAMP));
        float r = b.height() * .5f;
        c.drawRoundRect(b, r, r, BADGE_FILL);
    }

    /** One row in the studio. It keeps its gradients for as long as nothing about it changes. */
    public static final class Sample {
        private InboxSurface surface;
        private int state;

        public void draw(Canvas c, float top, float width, float height, String style, int tone, int second,
                         float strength, float mix, boolean unread, int base, int accent) {
            int next = java.util.Objects.hash(width, height, style, tone, second, strength, mix, unread, base, accent);
            if (surface == null || next != state) {
                state = next;
                surface = new InboxSurface(style, tone, second, strength, mix, unread,
                        width, height, 1f, base, accent);
            }
            surface.draw(c, 0, top);
        }
    }

    private static String listStyle() {
        if (listStyle == null) {
            SharedPreferences preferences = PatchSettings.preferences();
            if (preferences == null) {
                return LIST_PLAIN;
            }
            listStyle = preferences.getString(PatchSettings.KEY_LIST_STYLE, PatchSettings.DEFAULT_LIST_STYLE);
        }
        return listStyle;
    }

    /** Re-record only a pending background, even if Compose retains the parent display list. */
    private static final class Row {
        private InboxSurface surface;
        private RenderNode node;
        private int renderedTone;
        private final Style style;
        private final String name;
        private final float width, height;

        Row(Style style, String name, float width, float height) {
            this.style = style;
            this.name = name;
            this.width = width;
            this.height = height;
            surface = build();
        }

        private InboxSurface build() {
            renderedTone = style.palette.primary;
            return new InboxSurface(name, onPaper(renderedTone, rowBase), onPaper(style.palette.secondary, rowBase),
                    style.strength, style.mix, style.unread, width, height,
                    Resources.getSystem().getDisplayMetrics().density, rowBase, rowAccent);
        }

        private void record() {
            Canvas c = node.beginRecording();
            try {
                surface.draw(c,0,0);
            } finally {
                node.endRecording();
            }
        }

        private void ready() {
            surface = build();
            if (node != null) record();
        }

        void draw(Canvas c, float left, float top) {
            if (renderedTone != style.palette.primary) ready();
            if (node == null && style.palette.waiting != null && c.isHardwareAccelerated()
                    && android.os.Build.VERSION.SDK_INT >= 29 && width > 0 && height > 0) {
                node = new RenderNode("Inbox tint");
                node.setPosition(0,0,(int)Math.ceil(width),(int)Math.ceil(height));
                record();
                style.palette.waiting.add(this::ready);
            }
            if (node == null || !c.isHardwareAccelerated()) {
                surface.draw(c,left,top);
            } else {
                if (!node.hasDisplayList()) record();
                c.save();
                c.translate(left,top);
                c.drawRenderNode(node);
                c.restore();
            }
        }
    }

    private static Row row(int id, String style, float width, float height) {
        int base = SchemeColors.baseColor(), accent = SchemeColors.primaryColor();
        if (rowBase != base || rowAccent != accent) {
            ROWS.evictAll();
            rowBase = base;
            rowAccent = accent;
        }
        long key = ((long) id << 40) ^ ((long) Math.round(width) << 20) ^ Math.round(height);
        Row row = ROWS.get(key);
        if (row == null) {
            row = new Row(STYLES.get(id - 1),style,width,height);
            ROWS.put(key, row);
        }
        return row;
    }

    /** Contact colours are pastel, made for dark mode. On a light background they need more pigment. */
    public static int onPaper(int color, int base) {
        if (color == 0 || SchemeColors.isDark(base)) return color;
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        hsv[1] = Math.min(1f, hsv[1] * 1.25f);
        hsv[2] *= .72f;
        return Color.HSVToColor(hsv);
    }

    public static int blend(int from, int to, float amount) {
        return Color.rgb(
                Math.round(Color.red(from) + (Color.red(to) - Color.red(from)) * amount),
                Math.round(Color.green(from) + (Color.green(to) - Color.green(from)) * amount),
                Math.round(Color.blue(from) + (Color.blue(to) - Color.blue(from)) * amount));
    }

    public static int alpha(int color, float alpha) {
        return (Math.round(255 * Math.max(0f, Math.min(1f, alpha))) << 24) | (color & 0x00FFFFFF);
    }
}
