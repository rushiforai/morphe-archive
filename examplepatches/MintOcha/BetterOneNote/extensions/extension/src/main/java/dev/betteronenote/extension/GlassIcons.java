package dev.betteronenote.extension;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;

/**
 * Crisp, high-contrast geometric Canvas icons for BetterOneNote actions.
 */
public final class GlassIcons {
    public enum Kind {
        FONT_COLOR,
        HIGHLIGHT,
        TABLE,
        ROW_ABOVE,
        ROW_BELOW,
        COL_LEFT,
        COL_RIGHT,
        DEL_ROW,
        DEL_COL,
        SHADING,
        BORDERS,
        TRASH,
        CALENDAR,
        ZOOM_OUT,
        ZOOM_IN,
        STOP_DRAW,
        PEN_TOOL,
        HIGHLIGHTER_TOOL,
        ERASER_TOOL,
        LASSO_TOOL,
        SHAPES_TOOL,
        PLUS,
        NEW_PAGE,
        SHARE_TEXT,
        CHEVRON_UP,
        CHEVRON_DOWN,
        SYNC_OK,
        SYNC_PENDING,
        SYNC_ACTIVE,
        SYNC_ERROR
    }

    private GlassIcons() {}

    public static Drawable create(Context ctx, Kind kind, int sizeDp, int fgColor, int accentColor) {
        int px = Math.round(sizeDp * ctx.getResources().getDisplayMetrics().density);
        VectorIcon icon = new VectorIcon(kind, px, fgColor, accentColor);
        icon.setBounds(0, 0, px, px);
        return icon;
    }

    private static boolean isLightFg(int fg) {
        int r = (fg >>> 16) & 0xFF;
        int g = (fg >>> 8) & 0xFF;
        int b = fg & 0xFF;
        return (r * 299 + g * 587 + b * 114) > 128000;
    }

    private static final class VectorIcon extends Drawable {
        private final Kind kind;
        private final int size;
        private int fgColor;
        private final int accentColor;

        VectorIcon(Kind kind, int size, int fgColor, int accentColor) {
            this.kind = kind;
            this.size = size;
            this.fgColor = fgColor;
            this.accentColor = accentColor;
        }

        @Override
        public void setTint(int tintColor) {
            this.fgColor = tintColor;
            invalidateSelf();
        }

        @Override
        public int getIntrinsicWidth() { return size; }

        @Override
        public int getIntrinsicHeight() { return size; }

        @Override
        public void draw(Canvas c) {
            float s = getBounds().width() > 0 ? getBounds().width() : size;
            float ox = getBounds().left;
            float oy = getBounds().top;
            c.save();
            c.translate(ox, oy);

            Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeCap(Paint.Cap.ROUND);
            stroke.setStrokeJoin(Paint.Join.ROUND);
            stroke.setStrokeWidth(s * 0.088f);
            stroke.setColor(fgColor);

            Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
            fill.setStyle(Paint.Style.FILL);
            fill.setColor(fgColor);

            Paint accent = new Paint(Paint.ANTI_ALIAS_FLAG);
            accent.setStyle(Paint.Style.FILL);
            accent.setColor(accentColor);

            boolean darkMode = isLightFg(fgColor);

            switch (kind) {
                case FONT_COLOR: {
                    Paint txt = new Paint(Paint.ANTI_ALIAS_FLAG);
                    txt.setColor(fgColor);
                    txt.setTextAlign(Paint.Align.CENTER);
                    txt.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                    txt.setTextSize(s * 0.68f);
                    c.drawText("A", s * 0.50f, s * 0.66f, txt);
                    c.drawRoundRect(new RectF(s * 0.14f, s * 0.77f, s * 0.86f, s * 0.92f), s * 0.06f, s * 0.06f, accent);
                    break;
                }
                case HIGHLIGHT: {
                    Path nib = new Path();
                    nib.moveTo(s * 0.54f, s * 0.14f);
                    nib.lineTo(s * 0.80f, s * 0.40f);
                    nib.lineTo(s * 0.42f, s * 0.74f);
                    nib.lineTo(s * 0.22f, s * 0.70f);
                    nib.lineTo(s * 0.26f, s * 0.50f);
                    nib.close();
                    c.drawPath(nib, stroke);
                    c.drawRoundRect(new RectF(s * 0.14f, s * 0.80f, s * 0.86f, s * 0.93f), s * 0.06f, s * 0.06f, accent);
                    break;
                }
                case TABLE: {
                    RectF r = new RectF(s * 0.14f, s * 0.18f, s * 0.86f, s * 0.82f);
                    c.drawRoundRect(r, s * 0.10f, s * 0.10f, stroke);
                    c.drawLine(s * 0.14f, s * 0.42f, s * 0.86f, s * 0.42f, stroke);
                    c.drawLine(s * 0.14f, s * 0.62f, s * 0.86f, s * 0.62f, stroke);
                    c.drawLine(s * 0.50f, s * 0.18f, s * 0.50f, s * 0.82f, stroke);
                    break;
                }
                case ROW_ABOVE: {
                    Paint muted = new Paint(stroke);
                    muted.setAlpha(115);
                    c.drawRoundRect(new RectF(s * 0.14f, s * 0.54f, s * 0.86f, s * 0.86f), s * 0.08f, s * 0.08f, muted);
                    c.drawLine(s * 0.50f, s * 0.54f, s * 0.50f, s * 0.86f, muted);
                    c.drawRoundRect(new RectF(s * 0.14f, s * 0.14f, s * 0.86f, s * 0.42f), s * 0.08f, s * 0.08f, accent);
                    c.drawRoundRect(new RectF(s * 0.14f, s * 0.14f, s * 0.86f, s * 0.42f), s * 0.08f, s * 0.08f, stroke);
                    break;
                }
                case ROW_BELOW: {
                    Paint muted = new Paint(stroke);
                    muted.setAlpha(115);
                    c.drawRoundRect(new RectF(s * 0.14f, s * 0.14f, s * 0.86f, s * 0.46f), s * 0.08f, s * 0.08f, muted);
                    c.drawLine(s * 0.50f, s * 0.14f, s * 0.50f, s * 0.46f, muted);
                    c.drawRoundRect(new RectF(s * 0.14f, s * 0.58f, s * 0.86f, s * 0.86f), s * 0.08f, s * 0.08f, accent);
                    c.drawRoundRect(new RectF(s * 0.14f, s * 0.58f, s * 0.86f, s * 0.86f), s * 0.08f, s * 0.08f, stroke);
                    break;
                }
                case COL_LEFT: {
                    Paint muted = new Paint(stroke);
                    muted.setAlpha(115);
                    c.drawRoundRect(new RectF(s * 0.54f, s * 0.14f, s * 0.86f, s * 0.86f), s * 0.08f, s * 0.08f, muted);
                    c.drawLine(s * 0.54f, s * 0.50f, s * 0.86f, s * 0.50f, muted);
                    c.drawRoundRect(new RectF(s * 0.14f, s * 0.14f, s * 0.42f, s * 0.86f), s * 0.08f, s * 0.08f, accent);
                    c.drawRoundRect(new RectF(s * 0.14f, s * 0.14f, s * 0.42f, s * 0.86f), s * 0.08f, s * 0.08f, stroke);
                    break;
                }
                case COL_RIGHT: {
                    Paint muted = new Paint(stroke);
                    muted.setAlpha(115);
                    c.drawRoundRect(new RectF(s * 0.14f, s * 0.14f, s * 0.46f, s * 0.86f), s * 0.08f, s * 0.08f, muted);
                    c.drawLine(s * 0.14f, s * 0.50f, s * 0.46f, s * 0.50f, muted);
                    c.drawRoundRect(new RectF(s * 0.58f, s * 0.14f, s * 0.86f, s * 0.86f), s * 0.08f, s * 0.08f, accent);
                    c.drawRoundRect(new RectF(s * 0.58f, s * 0.14f, s * 0.86f, s * 0.86f), s * 0.08f, s * 0.08f, stroke);
                    break;
                }
                case DEL_ROW: {
                    c.drawRoundRect(new RectF(s * 0.14f, s * 0.24f, s * 0.86f, s * 0.54f), s * 0.08f, s * 0.08f, stroke);
                    Paint red = new Paint(stroke);
                    red.setColor(0xFFE05A5A);
                    c.drawLine(s * 0.34f, s * 0.74f, s * 0.66f, s * 0.74f, red);
                    break;
                }
                case DEL_COL: {
                    c.drawRoundRect(new RectF(s * 0.24f, s * 0.14f, s * 0.54f, s * 0.86f), s * 0.08f, s * 0.08f, stroke);
                    Paint red = new Paint(stroke);
                    red.setColor(0xFFE05A5A);
                    c.drawLine(s * 0.68f, s * 0.50f, s * 0.88f, s * 0.50f, red);
                    break;
                }
                case SHADING: {
                    c.drawRoundRect(new RectF(s * 0.16f, s * 0.16f, s * 0.84f, s * 0.84f), s * 0.14f, s * 0.14f, stroke);
                    accent.setAlpha(220);
                    c.drawRoundRect(new RectF(s * 0.28f, s * 0.28f, s * 0.72f, s * 0.72f), s * 0.08f, s * 0.08f, accent);
                    break;
                }
                case BORDERS: {
                    c.drawRoundRect(new RectF(s * 0.16f, s * 0.16f, s * 0.84f, s * 0.84f), s * 0.10f, s * 0.10f, stroke);
                    c.drawLine(s * 0.50f, s * 0.16f, s * 0.50f, s * 0.84f, stroke);
                    c.drawLine(s * 0.16f, s * 0.50f, s * 0.84f, s * 0.50f, stroke);
                    break;
                }
                case TRASH: {
                    Paint red = new Paint(stroke);
                    red.setColor(0xFFE05A5A);
                    c.drawLine(s * 0.18f, s * 0.28f, s * 0.82f, s * 0.28f, red);
                    c.drawLine(s * 0.38f, s * 0.18f, s * 0.62f, s * 0.18f, red);
                    c.drawRoundRect(new RectF(s * 0.26f, s * 0.28f, s * 0.74f, s * 0.84f), s * 0.08f, s * 0.08f, red);
                    c.drawLine(s * 0.42f, s * 0.44f, s * 0.42f, s * 0.68f, red);
                    c.drawLine(s * 0.58f, s * 0.44f, s * 0.58f, s * 0.68f, red);
                    break;
                }
                case CALENDAR: {
                    c.drawRoundRect(new RectF(s * 0.16f, s * 0.22f, s * 0.84f, s * 0.84f), s * 0.10f, s * 0.10f, stroke);
                    c.drawLine(s * 0.16f, s * 0.42f, s * 0.84f, s * 0.42f, stroke);
                    c.drawLine(s * 0.34f, s * 0.14f, s * 0.34f, s * 0.28f, stroke);
                    c.drawLine(s * 0.66f, s * 0.14f, s * 0.66f, s * 0.28f, stroke);
                    c.drawCircle(s * 0.50f, s * 0.62f, s * 0.06f, fill);
                    break;
                }
                case ZOOM_OUT: {
                    c.drawCircle(s * 0.44f, s * 0.44f, s * 0.26f, stroke);
                    c.drawLine(s * 0.64f, s * 0.64f, s * 0.84f, s * 0.84f, stroke);
                    c.drawLine(s * 0.33f, s * 0.44f, s * 0.55f, s * 0.44f, stroke);
                    break;
                }
                case ZOOM_IN: {
                    c.drawCircle(s * 0.44f, s * 0.44f, s * 0.26f, stroke);
                    c.drawLine(s * 0.64f, s * 0.64f, s * 0.84f, s * 0.84f, stroke);
                    c.drawLine(s * 0.33f, s * 0.44f, s * 0.55f, s * 0.44f, stroke);
                    c.drawLine(s * 0.44f, s * 0.33f, s * 0.44f, s * 0.55f, stroke);
                    break;
                }
                case STOP_DRAW: {
                    // Clean I-beam / Text mode icon ("T" with vertical caret)
                    c.drawLine(s * 0.20f, s * 0.22f, s * 0.66f, s * 0.22f, stroke);
                    c.drawLine(s * 0.43f, s * 0.22f, s * 0.43f, s * 0.80f, stroke);
                    c.drawLine(s * 0.31f, s * 0.80f, s * 0.55f, s * 0.80f, stroke);
                    Paint caret = new Paint(stroke);
                    caret.setColor(accentColor);
                    c.drawLine(s * 0.78f, s * 0.18f, s * 0.78f, s * 0.82f, caret);
                    break;
                }
                case PEN_TOOL: {
                    // Crisp, 100% opaque high-contrast vertical stylus with bright barrel & vivid ink tip/collar
                    Paint barrelFill = new Paint(Paint.ANTI_ALIAS_FLAG);
                    barrelFill.setStyle(Paint.Style.FILL);
                    barrelFill.setColor(darkMode ? 0xFFE6E6F0 : 0xFFFFFFFF);

                    Paint barrelOutline = new Paint(stroke);
                    barrelOutline.setStrokeWidth(s * 0.068f);
                    barrelOutline.setColor(darkMode ? 0xFFFFFFFF : 0xFF282832);

                    Paint tipFill = new Paint(Paint.ANTI_ALIAS_FLAG);
                    tipFill.setStyle(Paint.Style.FILL);
                    tipFill.setColor(accentColor | 0xFF000000);

                    Path body = new Path();
                    body.moveTo(s * 0.50f, s * 0.08f);
                    body.lineTo(s * 0.68f, s * 0.36f);
                    body.lineTo(s * 0.68f, s * 0.90f);
                    body.lineTo(s * 0.32f, s * 0.90f);
                    body.lineTo(s * 0.32f, s * 0.36f);
                    body.close();
                    c.drawPath(body, barrelFill);

                    // Vivid ink nib
                    Path tip = new Path();
                    tip.moveTo(s * 0.50f, s * 0.08f);
                    tip.lineTo(s * 0.64f, s * 0.30f);
                    tip.lineTo(s * 0.36f, s * 0.30f);
                    tip.close();
                    c.drawPath(tip, tipFill);

                    // Vivid ink collar band
                    c.drawRect(s * 0.32f, s * 0.42f, s * 0.68f, s * 0.60f, tipFill);

                    // Crisp outer outline
                    c.drawPath(body, barrelOutline);
                    break;
                }
                case HIGHLIGHTER_TOOL: {
                    // Crisp, 100% opaque chisel-tip highlighter with bright barrel & vivid glowing tip/band
                    Paint barrelFill = new Paint(Paint.ANTI_ALIAS_FLAG);
                    barrelFill.setStyle(Paint.Style.FILL);
                    barrelFill.setColor(darkMode ? 0xFFE6E6F0 : 0xFFFFFFFF);

                    Paint barrelOutline = new Paint(stroke);
                    barrelOutline.setStrokeWidth(s * 0.068f);
                    barrelOutline.setColor(darkMode ? 0xFFFFFFFF : 0xFF282832);

                    Paint tipFill = new Paint(Paint.ANTI_ALIAS_FLAG);
                    tipFill.setStyle(Paint.Style.FILL);
                    tipFill.setColor(accentColor | 0xFF000000);

                    Path chisel = new Path();
                    chisel.moveTo(s * 0.38f, s * 0.16f);
                    chisel.lineTo(s * 0.64f, s * 0.08f);
                    chisel.lineTo(s * 0.64f, s * 0.32f);
                    chisel.lineTo(s * 0.38f, s * 0.32f);
                    chisel.close();
                    c.drawPath(chisel, tipFill);

                    Path body = new Path();
                    body.moveTo(s * 0.36f, s * 0.32f);
                    body.lineTo(s * 0.64f, s * 0.32f);
                    body.lineTo(s * 0.72f, s * 0.44f);
                    body.lineTo(s * 0.72f, s * 0.90f);
                    body.lineTo(s * 0.28f, s * 0.90f);
                    body.lineTo(s * 0.28f, s * 0.44f);
                    body.close();
                    c.drawPath(body, barrelFill);
                    c.drawRect(s * 0.28f, s * 0.48f, s * 0.72f, s * 0.66f, tipFill);
                    c.drawPath(body, barrelOutline);
                    break;
                }
                case ERASER_TOOL: {
                    Paint pink = new Paint(Paint.ANTI_ALIAS_FLAG);
                    pink.setStyle(Paint.Style.FILL);
                    pink.setColor(0xFFF5A9C7);
                    Paint white = new Paint(Paint.ANTI_ALIAS_FLAG);
                    white.setStyle(Paint.Style.FILL);
                    white.setColor(darkMode ? 0xFFE6E6F0 : 0xFFFFFFFF);
                    Path body = new Path();
                    body.moveTo(s * 0.48f, s * 0.16f);
                    body.lineTo(s * 0.82f, s * 0.50f);
                    body.lineTo(s * 0.48f, s * 0.84f);
                    body.lineTo(s * 0.26f, s * 0.84f);
                    body.lineTo(s * 0.14f, s * 0.72f);
                    body.lineTo(s * 0.14f, s * 0.50f);
                    body.close();
                    c.drawPath(body, white);
                    Path top = new Path();
                    top.moveTo(s * 0.48f, s * 0.16f);
                    top.lineTo(s * 0.82f, s * 0.50f);
                    top.lineTo(s * 0.56f, s * 0.76f);
                    top.lineTo(s * 0.22f, s * 0.42f);
                    top.close();
                    c.drawPath(top, pink);
                    c.drawPath(body, stroke);
                    c.drawLine(s * 0.30f, s * 0.34f, s * 0.64f, s * 0.68f, stroke);
                    break;
                }
                case LASSO_TOOL: {
                    Paint dash = new Paint(stroke);
                    dash.setPathEffect(new android.graphics.DashPathEffect(new float[]{s * 0.14f, s * 0.10f}, 0f));
                    c.drawOval(new RectF(s * 0.16f, s * 0.18f, s * 0.84f, s * 0.72f), dash);
                    c.drawCircle(s * 0.66f, s * 0.76f, s * 0.08f, stroke);
                    break;
                }
                case SHAPES_TOOL: {
                    c.drawCircle(s * 0.38f, s * 0.40f, s * 0.22f, stroke);
                    c.drawRoundRect(new RectF(s * 0.46f, s * 0.46f, s * 0.84f, s * 0.84f), s * 0.07f, s * 0.07f, stroke);
                    break;
                }
                case PLUS: {
                    c.drawLine(s * 0.50f, s * 0.22f, s * 0.50f, s * 0.78f, stroke);
                    c.drawLine(s * 0.22f, s * 0.50f, s * 0.78f, s * 0.50f, stroke);
                    break;
                }
                case NEW_PAGE: {
                    c.drawRoundRect(new RectF(s * 0.20f, s * 0.14f, s * 0.80f, s * 0.86f), s * 0.09f, s * 0.09f, stroke);
                    c.drawLine(s * 0.50f, s * 0.36f, s * 0.50f, s * 0.64f, stroke);
                    c.drawLine(s * 0.36f, s * 0.50f, s * 0.64f, s * 0.50f, stroke);
                    break;
                }
                case SHARE_TEXT: {
                    c.drawRoundRect(new RectF(s * 0.18f, s * 0.42f, s * 0.82f, s * 0.84f), s * 0.10f, s * 0.10f, stroke);
                    c.drawLine(s * 0.50f, s * 0.58f, s * 0.50f, s * 0.18f, stroke);
                    c.drawLine(s * 0.34f, s * 0.34f, s * 0.50f, s * 0.18f, stroke);
                    c.drawLine(s * 0.66f, s * 0.34f, s * 0.50f, s * 0.18f, stroke);
                    break;
                }
                case CHEVRON_UP: {
                    Path p = new Path();
                    p.moveTo(s * 0.26f, s * 0.62f);
                    p.lineTo(s * 0.50f, s * 0.38f);
                    p.lineTo(s * 0.74f, s * 0.62f);
                    c.drawPath(p, stroke);
                    break;
                }
                case CHEVRON_DOWN: {
                    Path p = new Path();
                    p.moveTo(s * 0.26f, s * 0.38f);
                    p.lineTo(s * 0.50f, s * 0.62f);
                    p.lineTo(s * 0.74f, s * 0.38f);
                    c.drawPath(p, stroke);
                    break;
                }
                case SYNC_OK: {
                    // Clean cloud silhouette with emerald green checkmark inside (stationary)
                    drawCloudPath(c, s, stroke);
                    Paint check = new Paint(stroke);
                    check.setColor(darkMode ? 0xFF34C759 : 0xFF248A3D);
                    check.setStrokeWidth(s * 0.095f);
                    Path ck = new Path();
                    ck.moveTo(s * 0.36f, s * 0.58f);
                    ck.lineTo(s * 0.47f, s * 0.69f);
                    ck.lineTo(s * 0.66f, s * 0.47f);
                    c.drawPath(ck, check);
                    break;
                }
                case SYNC_PENDING: {
                    // Clean cloud silhouette with warm amber upload arrow (unsynced local edits)
                    drawCloudPath(c, s, stroke);
                    Paint amber = new Paint(stroke);
                    amber.setColor(darkMode ? 0xFFFFB340 : 0xFFD97706);
                    amber.setStrokeWidth(s * 0.095f);
                    c.drawLine(s * 0.50f, s * 0.70f, s * 0.50f, s * 0.45f, amber);
                    c.drawLine(s * 0.39f, s * 0.55f, s * 0.50f, s * 0.44f, amber);
                    c.drawLine(s * 0.61f, s * 0.55f, s * 0.50f, s * 0.44f, amber);
                    break;
                }
                case SYNC_ACTIVE: {
                    // Clean dual circular arrows (designed to rotate smoothly while syncing!)
                    Paint active = new Paint(stroke);
                    active.setColor(accentColor);
                    active.setStrokeWidth(s * 0.09f);
                    RectF arc = new RectF(s * 0.18f, s * 0.18f, s * 0.82f, s * 0.82f);
                    c.drawArc(arc, -70f, 130f, false, active);
                    c.drawArc(arc, 110f, 130f, false, active);
                    // Top-right arrowhead
                    c.drawLine(s * 0.78f, s * 0.24f, s * 0.82f, s * 0.40f, active);
                    c.drawLine(s * 0.78f, s * 0.24f, s * 0.64f, s * 0.31f, active);
                    // Bottom-left arrowhead
                    c.drawLine(s * 0.22f, s * 0.76f, s * 0.18f, s * 0.60f, active);
                    c.drawLine(s * 0.22f, s * 0.76f, s * 0.36f, s * 0.69f, active);
                    break;
                }
                case SYNC_ERROR: {
                    // Clean cloud silhouette with warm coral/amber exclamation badge
                    drawCloudPath(c, s, stroke);
                    Paint warn = new Paint(stroke);
                    warn.setColor(0xFFFF6B57);
                    warn.setStrokeWidth(s * 0.095f);
                    c.drawLine(s * 0.50f, s * 0.44f, s * 0.50f, s * 0.60f, warn);
                    Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
                    dot.setColor(0xFFFF6B57);
                    c.drawCircle(s * 0.50f, s * 0.70f, s * 0.048f, dot);
                    break;
                }
            }

            c.restore();
        }

        private static void drawCloudPath(Canvas c, float s, Paint stroke) {
            Path cloud = new Path();
            cloud.moveTo(s * 0.28f, s * 0.78f);
            cloud.lineTo(s * 0.74f, s * 0.78f);
            cloud.cubicTo(s * 0.86f, s * 0.78f, s * 0.90f, s * 0.65f, s * 0.86f, s * 0.55f);
            cloud.cubicTo(s * 0.84f, s * 0.47f, s * 0.76f, s * 0.44f, s * 0.70f, s * 0.44f);
            cloud.cubicTo(s * 0.68f, s * 0.28f, s * 0.54f, s * 0.20f, s * 0.42f, s * 0.24f);
            cloud.cubicTo(s * 0.31f, s * 0.28f, s * 0.27f, s * 0.38f, s * 0.27f, s * 0.46f);
            cloud.cubicTo(s * 0.16f, s * 0.47f, s * 0.11f, s * 0.56f, s * 0.13f, s * 0.66f);
            cloud.cubicTo(s * 0.15f, s * 0.74f, s * 0.21f, s * 0.78f, s * 0.28f, s * 0.78f);
            cloud.close();
            c.drawPath(cloud, stroke);
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter colorFilter) {}
        @Override @SuppressWarnings("deprecation") public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
