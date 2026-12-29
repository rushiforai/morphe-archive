package app.morphe.extension.swiftkey;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;

/**
 * Lightweight procedural monochrome vector icons (24x24 rounded strokes) for
 * Mod Settings, Toolbar Settings, and Layout Studio — zero external resources.
 */
public final class ModUiIcons {

    public enum Icon {
        MIC,
        KEYBOARD,
        SPARKLES,
        GRID,
        PALETTE,
        LAYOUT,
        SLIDERS,
        LAPTOP,
        ARCHIVE,
        INFO,
        GESTURE,
        SEARCH,
        SAVE,
        RESET,
        ADD,
        COPY,
        PASTE,
        CUT,
        SELECT_ALL,
        UNDO,
        REDO,
        DELETE,
        GLOBE,
        ARROW_LEFT,
        ARROW_RIGHT,
        ARROW_UP,
        ARROW_DOWN,
        HOME,
        END,
        TAB,
        EMOJI,
        SETTINGS,
        ENTER,
        SHIFT,
        NUMBERS,
        TEXT,
        EDIT,
        HIDE_KEYBOARD,
        EXPORT,
        IMPORT,
        LOG
    }

    private ModUiIcons() {}

    /** Returns a crisp 24x24-scaled stroked vector Drawable sized to {@code sizeDp}. */
    public static Drawable drawable(Context context, Icon icon, int sizeDp, int color) {
        int px = Math.max(1, ModUiStyle.dp(context, sizeDp));
        VectorIconDrawable d = new VectorIconDrawable(icon, color, px);
        d.setBounds(0, 0, px, px);
        return d;
    }

    /** Returns a 36dp rounded tinted icon badge container with a centered 20dp glyph. */
    public static View badge(Context context, Icon icon, int color) {
        int size = ModUiStyle.dp(context, 36);
        int iconSize = 20;
        FrameLayout box = new FrameLayout(context);
        int bg = (color & 0x00FFFFFF) | 0x24000000;
        box.setBackground(ModUiStyle.roundedRect(bg, ModUiStyle.dp(context, 10), 0, 0));
        box.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);

        ImageView iv = new ImageView(context);
        iv.setImageDrawable(drawable(context, icon, iconSize, color));
        iv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int ipx = ModUiStyle.dp(context, iconSize);
        FrameLayout.LayoutParams ilp = new FrameLayout.LayoutParams(ipx, ipx, Gravity.CENTER);
        box.addView(iv, ilp);
        box.setMinimumWidth(size);
        box.setMinimumHeight(size);
        return box;
    }

    /** Attaches a leading icon to a Button without changing its text label. */
    public static void attachButtonIcon(Button button, Context context, Icon icon, int sizeDp, int tintColor) {
        if (button == null || icon == null) return;
        Drawable d = drawable(context, icon, sizeDp, tintColor);
        button.setCompoundDrawablesWithIntrinsicBounds(d, null, null, null);
        button.setCompoundDrawablePadding(ModUiStyle.dp(context, 8));
        int minPad = ModUiStyle.dp(context, 14);
        int left = Math.max(button.getPaddingLeft(), minPad);
        int right = Math.max(button.getPaddingRight(), minPad);
        if (left != button.getPaddingLeft() || right != button.getPaddingRight()) {
            button.setPadding(left, button.getPaddingTop(), right, button.getPaddingBottom());
        }
    }

    /** Compact variant for dense inline toolbars/pills where horizontal space is tight. */
    public static void attachCompactButtonIcon(Button button, Context context, Icon icon, int sizeDp, int tintColor) {
        if (button == null || icon == null) return;
        Drawable d = drawable(context, icon, sizeDp, tintColor);
        button.setCompoundDrawablesWithIntrinsicBounds(d, null, null, null);
        button.setCompoundDrawablePadding(ModUiStyle.dp(context, 4));
    }

    private static final class VectorIconDrawable extends Drawable {
        private final Icon icon;
        private final int sizePx;
        private final Paint stroke;
        private final Paint fill;

        VectorIconDrawable(Icon icon, int color, int sizePx) {
            this.icon = icon;
            this.sizePx = sizePx;
            this.stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
            this.stroke.setStyle(Paint.Style.STROKE);
            this.stroke.setStrokeWidth(1.9f);
            this.stroke.setStrokeCap(Paint.Cap.ROUND);
            this.stroke.setStrokeJoin(Paint.Join.ROUND);
            this.stroke.setColor(color);

            this.fill = new Paint(Paint.ANTI_ALIAS_FLAG);
            this.fill.setStyle(Paint.Style.FILL);
            this.fill.setColor(color);
        }

        @Override public int getIntrinsicWidth() { return sizePx; }
        @Override public int getIntrinsicHeight() { return sizePx; }

        @Override
        public void setAlpha(int alpha) {
            stroke.setAlpha(alpha);
            fill.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            stroke.setColorFilter(colorFilter);
            fill.setColorFilter(colorFilter);
        }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }

        @Override
        public void draw(Canvas c) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            float s = Math.min(b.width(), b.height()) / 24f;
            int save = c.save();
            c.translate(b.left + (b.width() - 24f * s) / 2f, b.top + (b.height() - 24f * s) / 2f);
            c.scale(s, s);
            drawGlyph(c, icon, stroke, fill);
            c.restoreToCount(save);
        }
    }

    private static void drawGlyph(Canvas c, Icon icon, Paint p, Paint f) {
        Path path = new Path();
        switch (icon) {
            case MIC:
                c.drawRoundRect(new RectF(9, 3, 15, 13), 3, 3, p);
                path.moveTo(5.5f, 11); path.cubicTo(5.5f, 16, 18.5f, 16, 18.5f, 11);
                c.drawPath(path, p);
                c.drawLine(12, 16, 12, 20.5f, p);
                c.drawLine(8.5f, 20.5f, 15.5f, 20.5f, p);
                break;
            case KEYBOARD:
                c.drawRoundRect(new RectF(2.5f, 6, 21.5f, 18), 2.5f, 2.5f, p);
                c.drawLine(6.5f, 10, 7.5f, 10, p);
                c.drawLine(10.5f, 10, 11.5f, 10, p);
                c.drawLine(14.5f, 10, 15.5f, 10, p);
                c.drawLine(17.5f, 10, 18, 10, p);
                c.drawLine(7.5f, 14, 16.5f, 14, p);
                break;
            case SPARKLES:
                path.moveTo(12, 3.5f); path.lineTo(13.8f, 9.2f); path.lineTo(19.5f, 11);
                path.lineTo(13.8f, 12.8f); path.lineTo(12, 18.5f); path.lineTo(10.2f, 12.8f);
                path.lineTo(4.5f, 11); path.lineTo(10.2f, 9.2f); path.close();
                c.drawPath(path, p);
                c.drawLine(18.5f, 4, 18.5f, 7, p);
                c.drawLine(17, 5.5f, 20, 5.5f, p);
                break;
            case GRID:
                c.drawRoundRect(new RectF(4, 4, 10.5f, 10.5f), 1.8f, 1.8f, p);
                c.drawRoundRect(new RectF(13.5f, 4, 20, 10.5f), 1.8f, 1.8f, p);
                c.drawRoundRect(new RectF(4, 13.5f, 10.5f, 20), 1.8f, 1.8f, p);
                c.drawRoundRect(new RectF(13.5f, 13.5f, 20, 20), 1.8f, 1.8f, p);
                break;
            case PALETTE:
                path.moveTo(12, 3.5f);
                path.cubicTo(7, 3.5f, 3.5f, 7.2f, 3.5f, 12);
                path.cubicTo(3.5f, 16.8f, 7, 20.5f, 11.5f, 20.5f);
                path.cubicTo(13.5f, 20.5f, 14.5f, 19.3f, 14.5f, 17.8f);
                path.cubicTo(14.5f, 16.8f, 14, 16, 15, 15.2f);
                path.cubicTo(16, 14.5f, 17.5f, 14.8f, 18.8f, 14.4f);
                path.cubicTo(20, 14, 20.5f, 12.8f, 20.5f, 11.5f);
                path.cubicTo(20.5f, 7, 16.8f, 3.5f, 12, 3.5f);
                c.drawPath(path, p);
                c.drawCircle(8, 10, 1.2f, f);
                c.drawCircle(11.5f, 7.5f, 1.2f, f);
                c.drawCircle(15.5f, 9.5f, 1.2f, f);
                c.drawCircle(8.5f, 14.5f, 1.2f, f);
                break;
            case LAYOUT:
                c.drawRoundRect(new RectF(3.5f, 4.5f, 20.5f, 19.5f), 2, 2, p);
                c.drawLine(3.5f, 9.5f, 20.5f, 9.5f, p);
                c.drawLine(10, 9.5f, 10, 19.5f, p);
                break;
            case SLIDERS:
                c.drawLine(4, 7, 20, 7, p);
                c.drawLine(4, 12, 20, 12, p);
                c.drawLine(4, 17, 20, 17, p);
                c.drawCircle(9, 7, 2.1f, f);
                c.drawCircle(15.5f, 12, 2.1f, f);
                c.drawCircle(10.5f, 17, 2.1f, f);
                break;
            case LAPTOP:
                c.drawRoundRect(new RectF(4.5f, 5, 19.5f, 15.5f), 1.8f, 1.8f, p);
                c.drawLine(2.5f, 18.5f, 21.5f, 18.5f, p);
                break;
            case ARCHIVE:
                c.drawRoundRect(new RectF(3.5f, 4.5f, 20.5f, 8.5f), 1.2f, 1.2f, p);
                path.moveTo(5, 8.5f); path.lineTo(5, 18.5f); path.lineTo(19, 18.5f); path.lineTo(19, 8.5f);
                c.drawPath(path, p);
                c.drawLine(9.5f, 12.5f, 14.5f, 12.5f, p);
                break;
            case INFO:
                c.drawCircle(12, 12, 8.8f, p);
                c.drawCircle(12, 8, 1.15f, f);
                c.drawLine(12, 11.2f, 12, 16.5f, p);
                break;
            case GESTURE:
                c.drawCircle(12, 9, 3.2f, p);
                path.moveTo(5.5f, 17.5f); path.cubicTo(7, 13.5f, 17, 13.5f, 18.5f, 17.5f);
                c.drawPath(path, p);
                break;
            case SEARCH:
                c.drawCircle(10.8f, 10.8f, 6.2f, p);
                c.drawLine(15.4f, 15.4f, 20, 20, p);
                break;
            case SAVE:
                path.moveTo(5, 4.5f); path.lineTo(16.5f, 4.5f); path.lineTo(19.5f, 7.5f);
                path.lineTo(19.5f, 19.5f); path.lineTo(5, 19.5f); path.close();
                c.drawPath(path, p);
                c.drawRect(8.5f, 4.5f, 14.5f, 9, p);
                c.drawRect(8, 13.5f, 16, 19.5f, p);
                break;
            case RESET:
                RectF arc = new RectF(4.8f, 4.8f, 19.2f, 19.2f);
                c.drawArc(arc, -45, 290, false, p);
                path.moveTo(4.5f, 5.5f); path.lineTo(4.5f, 10.2f); path.lineTo(9.2f, 10.2f);
                c.drawPath(path, p);
                break;
            case ADD:
                c.drawLine(12, 5.5f, 12, 18.5f, p);
                c.drawLine(5.5f, 12, 18.5f, 12, p);
                break;
            case COPY:
                c.drawRoundRect(new RectF(8.5f, 8.5f, 19.5f, 20), 2, 2, p);
                path.moveTo(15.5f, 8.5f); path.lineTo(15.5f, 5.5f);
                path.lineTo(5.5f, 5.5f); path.lineTo(5.5f, 16); path.lineTo(8.5f, 16);
                c.drawPath(path, p);
                break;
            case PASTE:
                c.drawRoundRect(new RectF(5, 6, 19, 20.5f), 2, 2, p);
                c.drawRoundRect(new RectF(9, 3.5f, 15, 7), 1.2f, 1.2f, p);
                c.drawLine(8.5f, 12, 15.5f, 12, p);
                c.drawLine(8.5f, 16, 13.5f, 16, p);
                break;
            case CUT:
                c.drawCircle(7.2f, 17, 2.7f, p);
                c.drawCircle(7.2f, 7, 2.7f, p);
                c.drawLine(9.3f, 8.8f, 19.5f, 18.5f, p);
                c.drawLine(9.3f, 15.2f, 19.5f, 5.5f, p);
                break;
            case SELECT_ALL:
                c.drawRoundRect(new RectF(7, 7, 17, 17), 1.5f, 1.5f, p);
                c.drawLine(4, 4, 6.5f, 4, p); c.drawLine(4, 4, 4, 6.5f, p);
                c.drawLine(20, 4, 17.5f, 4, p); c.drawLine(20, 4, 20, 6.5f, p);
                c.drawLine(4, 20, 6.5f, 20, p); c.drawLine(4, 20, 4, 17.5f, p);
                c.drawLine(20, 20, 17.5f, 20, p); c.drawLine(20, 20, 20, 17.5f, p);
                break;
            case UNDO:
                path.moveTo(8, 7.5f); path.lineTo(4.5f, 11); path.lineTo(8, 14.5f);
                c.drawPath(path, p);
                Path u = new Path();
                u.moveTo(5, 11); u.lineTo(14.5f, 11);
                u.cubicTo(19.5f, 11, 19.5f, 18, 14.5f, 18);
                c.drawPath(u, p);
                break;
            case REDO:
                path.moveTo(16, 7.5f); path.lineTo(19.5f, 11); path.lineTo(16, 14.5f);
                c.drawPath(path, p);
                Path r = new Path();
                r.moveTo(19, 11); r.lineTo(9.5f, 11);
                r.cubicTo(4.5f, 11, 4.5f, 18, 9.5f, 18);
                c.drawPath(r, p);
                break;
            case DELETE:
                path.moveTo(4.5f, 12); path.lineTo(9.5f, 6.5f); path.lineTo(20, 6.5f);
                path.lineTo(20, 17.5f); path.lineTo(9.5f, 17.5f); path.close();
                c.drawPath(path, p);
                c.drawLine(12, 9.8f, 16.5f, 14.2f, p);
                c.drawLine(16.5f, 9.8f, 12, 14.2f, p);
                break;
            case GLOBE:
                c.drawCircle(12, 12, 8.6f, p);
                c.drawLine(3.6f, 12, 20.4f, 12, p);
                c.drawOval(new RectF(8.2f, 3.5f, 15.8f, 20.5f), p);
                break;
            case ARROW_LEFT:
                path.moveTo(14.5f, 6.5f); path.lineTo(8.5f, 12); path.lineTo(14.5f, 17.5f);
                c.drawPath(path, p);
                break;
            case ARROW_RIGHT:
                path.moveTo(9.5f, 6.5f); path.lineTo(15.5f, 12); path.lineTo(9.5f, 17.5f);
                c.drawPath(path, p);
                break;
            case ARROW_UP:
                path.moveTo(6.5f, 14.5f); path.lineTo(12, 8.5f); path.lineTo(17.5f, 14.5f);
                c.drawPath(path, p);
                break;
            case ARROW_DOWN:
                path.moveTo(6.5f, 9.5f); path.lineTo(12, 15.5f); path.lineTo(17.5f, 9.5f);
                c.drawPath(path, p);
                break;
            case HOME:
                c.drawLine(6, 6.5f, 6, 17.5f, p);
                path.moveTo(17, 7); path.lineTo(10.5f, 12); path.lineTo(17, 17);
                c.drawPath(path, p);
                break;
            case END:
                c.drawLine(18, 6.5f, 18, 17.5f, p);
                path.moveTo(7, 7); path.lineTo(13.5f, 12); path.lineTo(7, 17);
                c.drawPath(path, p);
                break;
            case TAB:
                c.drawLine(18.5f, 6.5f, 18.5f, 17.5f, p);
                c.drawLine(4.5f, 12, 15.5f, 12, p);
                path.moveTo(11.5f, 8); path.lineTo(15.5f, 12); path.lineTo(11.5f, 16);
                c.drawPath(path, p);
                break;
            case EMOJI:
                c.drawCircle(12, 12, 8.6f, p);
                c.drawCircle(9, 10, 1.1f, f);
                c.drawCircle(15, 10, 1.1f, f);
                c.drawArc(new RectF(8, 10, 16, 17), 20, 140, false, p);
                break;
            case SETTINGS:
                c.drawCircle(12, 12, 3.2f, p);
                c.drawCircle(12, 12, 7.2f, p);
                for (int i = 0; i < 8; i++) {
                    double a = i * Math.PI / 4.0;
                    float x1 = (float) (12 + Math.cos(a) * 7.2);
                    float y1 = (float) (12 + Math.sin(a) * 7.2);
                    float x2 = (float) (12 + Math.cos(a) * 9.5);
                    float y2 = (float) (12 + Math.sin(a) * 9.5);
                    c.drawLine(x1, y1, x2, y2, p);
                }
                break;
            case ENTER:
                path.moveTo(18.5f, 6.5f); path.lineTo(18.5f, 13.5f); path.lineTo(6, 13.5f);
                c.drawPath(path, p);
                Path ah = new Path();
                ah.moveTo(10, 9.5f); ah.lineTo(6, 13.5f); ah.lineTo(10, 17.5f);
                c.drawPath(ah, p);
                break;
            case SHIFT:
                path.moveTo(12, 4.5f); path.lineTo(4.5f, 12.5f); path.lineTo(8.5f, 12.5f);
                path.lineTo(8.5f, 19); path.lineTo(15.5f, 19); path.lineTo(15.5f, 12.5f);
                path.lineTo(19.5f, 12.5f); path.close();
                c.drawPath(path, p);
                break;
            case NUMBERS:
                c.drawLine(5.5f, 9.5f, 18.5f, 9.5f, p);
                c.drawLine(5.5f, 14.5f, 18.5f, 14.5f, p);
                c.drawLine(10, 5.5f, 8.5f, 18.5f, p);
                c.drawLine(15.5f, 5.5f, 14, 18.5f, p);
                break;
            case TEXT:
                c.drawLine(5.5f, 6.5f, 18.5f, 6.5f, p);
                c.drawLine(12, 6.5f, 12, 18.5f, p);
                c.drawLine(8.5f, 18.5f, 15.5f, 18.5f, p);
                break;
            case EDIT:
                path.moveTo(4.5f, 19.5f); path.lineTo(8.5f, 18.5f); path.lineTo(18.5f, 8.5f);
                path.lineTo(15.5f, 5.5f); path.lineTo(5.5f, 15.5f); path.close();
                c.drawPath(path, p);
                break;
            case HIDE_KEYBOARD:
                c.drawRoundRect(new RectF(3.5f, 4.5f, 20.5f, 13.5f), 2, 2, p);
                c.drawLine(8, 9, 16, 9, p);
                path.moveTo(8.5f, 17); path.lineTo(12, 20.2f); path.lineTo(15.5f, 17);
                c.drawPath(path, p);
                break;
            case EXPORT:
                c.drawLine(12, 15, 12, 4.5f, p);
                path.moveTo(8, 8.5f); path.lineTo(12, 4.5f); path.lineTo(16, 8.5f);
                c.drawPath(path, p);
                Path tray = new Path();
                tray.moveTo(4.5f, 14.5f); tray.lineTo(4.5f, 19); tray.lineTo(19.5f, 19); tray.lineTo(19.5f, 14.5f);
                c.drawPath(tray, p);
                break;
            case IMPORT:
                c.drawLine(12, 4.5f, 12, 15, p);
                path.moveTo(8, 11); path.lineTo(12, 15); path.lineTo(16, 11);
                c.drawPath(path, p);
                Path trayIn = new Path();
                trayIn.moveTo(4.5f, 14.5f); trayIn.lineTo(4.5f, 19); trayIn.lineTo(19.5f, 19); trayIn.lineTo(19.5f, 14.5f);
                c.drawPath(trayIn, p);
                break;
            case LOG:
                c.drawRoundRect(new RectF(5, 3.5f, 19, 20.5f), 2, 2, p);
                c.drawLine(8.5f, 8.5f, 15.5f, 8.5f, p);
                c.drawLine(8.5f, 12.2f, 15.5f, 12.2f, p);
                c.drawLine(8.5f, 16, 13, 16, p);
                break;
        }
    }
}
