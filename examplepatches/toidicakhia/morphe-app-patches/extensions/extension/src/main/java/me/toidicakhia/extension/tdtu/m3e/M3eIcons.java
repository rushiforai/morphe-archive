package me.toidicakhia.extension.tdtu.m3e;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Pure-Android cached geometric vector icon pack for Material 3 Expressive screens.
 * Renders crisp 24x24 grid icons with unified 2dp stroke weight, round caps/joins, and
 * filled variants for active navigation destinations.
 */
public final class M3eIcons {

    public enum Icon {
        HOME,
        CALENDAR,
        BELL,
        EXPLORE,
        PERSON,
        QR,
        BARCODE,
        EXAM,
        WALLET,
        TROPHY,
        TUNE,
        PALETTE,
        SUN,
        MOON,
        SEARCH,
        REFRESH,
        CHEVRON_RIGHT,
        CHEVRON_DOWN,
        BACK,
        CLOSE,
        LOGOUT,
        BOOK,
        SHIELD,
        EXTERNAL,
        CHECK,
        CLOCK,
        ROOM,
        CLASSIC_APP,
        PLUS,
        MENU,
        NEWS,
        SPARKLE,
        EYE,
        EYE_OFF,
        BRIGHTNESS,
        STAR,
        INFO,
        ARROW_UP_RIGHT,
        DOCUMENT,
        SETTINGS,
        ERROR,
        EMPTY,
        GRID,
        LIST,
        FULLSCREEN_ENTER,
        FULLSCREEN_EXIT
    }

    private static final int MAX_CACHE_ENTRIES = 256;
    private static final Map<String, Bitmap> CACHE = new LinkedHashMap<String, Bitmap>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Bitmap> eldest) {
            return size() > MAX_CACHE_ENTRIES;
        }
    };

    private M3eIcons() {
    }

    public static Drawable get(Context ctx, Icon icon, float sizeDp, int color) {
        return render(ctx, icon, sizeDp, color, false);
    }

    public static Drawable getFilled(Context ctx, Icon icon, float sizeDp, int color) {
        return render(ctx, icon, sizeDp, color, true);
    }

    private static Drawable render(Context ctx, Icon icon, float sizeDp, int color, boolean filled) {
        float density = ctx != null && ctx.getResources() != null
                ? ctx.getResources().getDisplayMetrics().density
                : 1f;
        int sizePx = Math.max(1, Math.round(sizeDp * density));
        Icon safeIcon = icon != null ? icon : Icon.INFO;
        String key = safeIcon.ordinal() + ":" + (filled ? 1 : 0) + ":" + sizePx + ":" + color;

        Bitmap bmp;
        synchronized (CACHE) {
            bmp = CACHE.get(key);
            if (bmp == null || bmp.isRecycled()) {
                bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(bmp);
                float scale = sizePx / 24f;
                canvas.save();
                canvas.scale(scale, scale);

                Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
                stroke.setColor(color);
                stroke.setStyle(Paint.Style.STROKE);
                stroke.setStrokeWidth(2.0f);
                stroke.setStrokeCap(Paint.Cap.ROUND);
                stroke.setStrokeJoin(Paint.Join.ROUND);

                Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
                fill.setColor(color);
                fill.setStyle(Paint.Style.FILL);

                drawIcon(canvas, safeIcon, filled, stroke, fill);
                canvas.restore();
                CACHE.put(key, bmp);
            }
        }
        return new BitmapDrawable(ctx != null ? ctx.getResources() : null, bmp);
    }

    private static void drawIcon(Canvas c, Icon icon, boolean filled, Paint s, Paint f) {
        Path p = new Path();
        switch (icon) {
            case HOME: {
                p.moveTo(4f, 10.5f);
                p.lineTo(12f, 4f);
                p.lineTo(20f, 10.5f);
                p.lineTo(20f, 19f);
                p.quadTo(20f, 20f, 19f, 20f);
                p.lineTo(14.5f, 20f);
                p.lineTo(14.5f, 14f);
                p.lineTo(9.5f, 14f);
                p.lineTo(9.5f, 20f);
                p.lineTo(5f, 20f);
                p.quadTo(4f, 20f, 4f, 19f);
                p.close();
                c.drawPath(p, filled ? f : s);
                break;
            }
            case CALENDAR: {
                RectF r = new RectF(3.5f, 5.5f, 20.5f, 20.5f);
                if (filled) {
                    c.drawRoundRect(r, 2.5f, 2.5f, f);
                    Paint cut = new Paint(Paint.ANTI_ALIAS_FLAG);
                    cut.setColor(0x00000000);
                    cut.setXfermode(new android.graphics.PorterDuffXfermode(
                            android.graphics.PorterDuff.Mode.CLEAR));
                    c.drawRect(3.5f, 9.5f, 20.5f, 10.8f, cut);
                } else {
                    c.drawRoundRect(r, 2.5f, 2.5f, s);
                    c.drawLine(3.5f, 10f, 20.5f, 10f, s);
                }
                c.drawLine(8f, 3f, 8f, 7f, s);
                c.drawLine(16f, 3f, 16f, 7f, s);
                if (!filled) {
                    c.drawCircle(8.5f, 14f, 1f, f);
                    c.drawCircle(12f, 14f, 1f, f);
                    c.drawCircle(15.5f, 14f, 1f, f);
                    c.drawCircle(8.5f, 17.3f, 1f, f);
                    c.drawCircle(12f, 17.3f, 1f, f);
                }
                break;
            }
            case BELL: {
                p.moveTo(6f, 10f);
                p.cubicTo(6f, 6.2f, 8.7f, 4f, 12f, 4f);
                p.cubicTo(15.3f, 4f, 18f, 6.2f, 18f, 10f);
                p.lineTo(18f, 14.5f);
                p.lineTo(20f, 17f);
                p.lineTo(4f, 17f);
                p.lineTo(6f, 14.5f);
                p.close();
                c.drawPath(p, filled ? f : s);
                c.drawArc(new RectF(9.5f, 17f, 14.5f, 21f), 0f, 180f, false, s);
                break;
            }
            case EXPLORE: {
                c.drawCircle(12f, 12f, 8.5f, filled ? f : s);
                Path diamond = new Path();
                diamond.moveTo(15.5f, 8.5f);
                diamond.lineTo(13.5f, 13.5f);
                diamond.lineTo(8.5f, 15.5f);
                diamond.lineTo(10.5f, 10.5f);
                diamond.close();
                if (filled) {
                    Paint cut = new Paint(Paint.ANTI_ALIAS_FLAG);
                    cut.setColor(0x00000000);
                    cut.setXfermode(new android.graphics.PorterDuffXfermode(
                            android.graphics.PorterDuff.Mode.CLEAR));
                    c.drawPath(diamond, cut);
                } else {
                    c.drawPath(diamond, s);
                }
                break;
            }
            case PERSON: {
                c.drawCircle(12f, 8f, 3.8f, filled ? f : s);
                if (filled) {
                    RectF body = new RectF(4.8f, 14f, 19.2f, 21.5f);
                    c.drawRoundRect(body, 5.5f, 5.5f, f);
                } else {
                    c.drawArc(new RectF(5f, 14f, 19f, 24.5f), 195f, 150f, false, s);
                }
                break;
            }
            case QR: {
                c.drawRoundRect(new RectF(3.5f, 3.5f, 9.5f, 9.5f), 1.2f, 1.2f, s);
                c.drawRect(5.6f, 5.6f, 7.4f, 7.4f, f);
                c.drawRoundRect(new RectF(14.5f, 3.5f, 20.5f, 9.5f), 1.2f, 1.2f, s);
                c.drawRect(16.6f, 5.6f, 18.4f, 7.4f, f);
                c.drawRoundRect(new RectF(3.5f, 14.5f, 9.5f, 20.5f), 1.2f, 1.2f, s);
                c.drawRect(5.6f, 16.6f, 7.4f, 18.4f, f);
                c.drawRect(14f, 14f, 16.5f, 16.5f, f);
                c.drawRect(18.2f, 14f, 20.5f, 16.5f, f);
                c.drawRect(14f, 18.2f, 16.5f, 20.5f, f);
                c.drawRect(18.2f, 18.2f, 20.5f, 20.5f, f);
                break;
            }
            case BARCODE: {
                c.drawLine(4f, 6f, 4f, 18f, s);
                c.drawLine(7.5f, 6f, 7.5f, 18f, s);
                c.drawRect(10f, 5.5f, 12.2f, 18.5f, f);
                c.drawLine(14.8f, 6f, 14.8f, 18f, s);
                c.drawRect(17f, 5.5f, 18.6f, 18.5f, f);
                c.drawLine(20.6f, 6f, 20.6f, 18f, s);
                break;
            }
            case EXAM: {
                c.drawRoundRect(new RectF(5f, 3.5f, 19f, 20.5f), 2f, 2f, s);
                c.drawLine(8.5f, 8.5f, 15.5f, 8.5f, s);
                c.drawLine(8.5f, 12.5f, 13f, 12.5f, s);
                Path check = new Path();
                check.moveTo(8.5f, 16.5f);
                check.lineTo(10.5f, 18.2f);
                check.lineTo(14.5f, 14.8f);
                c.drawPath(check, s);
                break;
            }
            case WALLET: {
                c.drawRoundRect(new RectF(3.5f, 6f, 20.5f, 19f), 2.5f, 2.5f, s);
                c.drawLine(3.5f, 9.5f, 17f, 6f, s);
                c.drawRoundRect(new RectF(14.5f, 11f, 20.5f, 15f), 1.5f, 1.5f, s);
                c.drawCircle(16.8f, 13f, 0.9f, f);
                break;
            }
            case TROPHY: {
                p.moveTo(7f, 4.5f);
                p.lineTo(17f, 4.5f);
                p.lineTo(16f, 11f);
                p.cubicTo(15.6f, 13.5f, 14f, 15f, 12f, 15f);
                p.cubicTo(10f, 15f, 8.4f, 13.5f, 8f, 11f);
                p.close();
                c.drawPath(p, filled ? f : s);
                c.drawArc(new RectF(4f, 5.5f, 8f, 10.5f), 90f, 180f, false, s);
                c.drawArc(new RectF(16f, 5.5f, 20f, 10.5f), -90f, 180f, false, s);
                c.drawLine(12f, 15f, 12f, 19f, s);
                c.drawLine(8.5f, 19.5f, 15.5f, 19.5f, s);
                break;
            }
            case TUNE: {
                c.drawLine(4f, 7f, 13f, 7f, s);
                c.drawLine(17f, 7f, 20f, 7f, s);
                c.drawCircle(15f, 7f, 2f, s);
                c.drawLine(4f, 12f, 7f, 12f, s);
                c.drawLine(11f, 12f, 20f, 12f, s);
                c.drawCircle(9f, 12f, 2f, s);
                c.drawLine(4f, 17f, 14f, 17f, s);
                c.drawLine(18f, 17f, 20f, 17f, s);
                c.drawCircle(16f, 17f, 2f, s);
                break;
            }
            case PALETTE: {
                c.drawArc(new RectF(3.5f, 3.5f, 20.5f, 20.5f), 90f, 270f, false, s);
                p.moveTo(12f, 20.5f);
                p.cubicTo(13.5f, 20.5f, 14f, 18.8f, 13f, 17.5f);
                p.cubicTo(12.2f, 16.5f, 13f, 14.8f, 14.6f, 14.8f);
                p.lineTo(18f, 14.8f);
                p.cubicTo(19.6f, 14.8f, 20.5f, 13.5f, 20.5f, 12f);
                c.drawPath(p, s);
                c.drawCircle(8.5f, 10f, 1.2f, f);
                c.drawCircle(12f, 7.6f, 1.2f, f);
                c.drawCircle(15.6f, 9.8f, 1.2f, f);
                c.drawCircle(8.2f, 14.2f, 1.2f, f);
                break;
            }
            case SUN: {
                c.drawCircle(12f, 12f, 4.2f, filled ? f : s);
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI * 0.25 * i;
                    c.drawLine(
                            (float) (12 + Math.cos(a) * 6.8),
                            (float) (12 + Math.sin(a) * 6.8),
                            (float) (12 + Math.cos(a) * 9.3),
                            (float) (12 + Math.sin(a) * 9.3),
                            s
                    );
                }
                break;
            }
            case MOON: {
                p.moveTo(14.5f, 3.8f);
                p.cubicTo(9.8f, 4.2f, 6.2f, 8f, 6.2f, 12.6f);
                p.cubicTo(6.2f, 17.4f, 10f, 20.6f, 14.8f, 20.4f);
                p.cubicTo(17.5f, 20.3f, 19.6f, 19f, 20.4f, 16.8f);
                p.cubicTo(16.2f, 17.5f, 12.4f, 14.5f, 12.4f, 10.2f);
                p.cubicTo(12.4f, 7.6f, 13.3f, 5.4f, 14.5f, 3.8f);
                p.close();
                c.drawPath(p, filled ? f : s);
                break;
            }
            case SEARCH: {
                c.drawCircle(10.8f, 10.8f, 6.2f, s);
                c.drawLine(15.4f, 15.4f, 20f, 20f, s);
                break;
            }
            case REFRESH: {
                // Circular arc sweeping clockwise from 35° to 315° (ending top-right),
                // joined to a mathematically tangent filled triangular arrowhead.
                float r = 7.0f;
                c.drawArc(new RectF(12f - r, 12f - r, 12f + r, 12f + r), 35f, 280f, false, s);
                double endRad = Math.toRadians(315.0);
                float cos = (float) Math.cos(endRad);
                float sin = (float) Math.sin(endRad);
                float ex = 12f + r * cos;
                float ey = 12f + r * sin;
                // Clockwise unit tangent (-sin, cos) and outward normal (cos, sin).
                float tx = -sin;
                float ty = cos;
                float nx = cos;
                float ny = sin;
                p.moveTo(ex + tx * 3.4f, ey + ty * 3.4f);
                p.lineTo(ex - nx * 2.9f - tx * 0.5f, ey - ny * 2.9f - ty * 0.5f);
                p.lineTo(ex + nx * 2.9f - tx * 0.5f, ey + ny * 2.9f - ty * 0.5f);
                p.close();
                c.drawPath(p, f);
                break;
            }
            case CHEVRON_RIGHT: {
                p.moveTo(9.2f, 6.2f);
                p.lineTo(15f, 12f);
                p.lineTo(9.2f, 17.8f);
                c.drawPath(p, s);
                break;
            }
            case CHEVRON_DOWN: {
                p.moveTo(6.2f, 9.2f);
                p.lineTo(12f, 15f);
                p.lineTo(17.8f, 9.2f);
                c.drawPath(p, s);
                break;
            }
            case BACK: {
                c.drawLine(19.5f, 12f, 5f, 12f, s);
                p.moveTo(11f, 6f);
                p.lineTo(5f, 12f);
                p.lineTo(11f, 18f);
                c.drawPath(p, s);
                break;
            }
            case CLOSE: {
                c.drawLine(6.2f, 6.2f, 17.8f, 17.8f, s);
                c.drawLine(17.8f, 6.2f, 6.2f, 17.8f, s);
                break;
            }
            case LOGOUT: {
                p.moveTo(10f, 4.5f);
                p.lineTo(6f, 4.5f);
                p.quadTo(4.5f, 4.5f, 4.5f, 6f);
                p.lineTo(4.5f, 18f);
                p.quadTo(4.5f, 19.5f, 6f, 19.5f);
                p.lineTo(10f, 19.5f);
                c.drawPath(p, s);
                c.drawLine(10f, 12f, 19.5f, 12f, s);
                Path arrow = new Path();
                arrow.moveTo(15.5f, 8f);
                arrow.lineTo(19.5f, 12f);
                arrow.lineTo(15.5f, 16f);
                c.drawPath(arrow, s);
                break;
            }
            case BOOK: {
                p.moveTo(4f, 6.5f);
                p.cubicTo(6.5f, 5f, 9.5f, 5f, 12f, 6.8f);
                p.cubicTo(14.5f, 5f, 17.5f, 5f, 20f, 6.5f);
                p.lineTo(20f, 18.5f);
                p.cubicTo(17.5f, 17f, 14.5f, 17f, 12f, 18.8f);
                p.cubicTo(9.5f, 17f, 6.5f, 17f, 4f, 18.5f);
                p.close();
                c.drawPath(p, s);
                c.drawLine(12f, 6.8f, 12f, 18.8f, s);
                break;
            }
            case SHIELD: {
                p.moveTo(12f, 3.5f);
                p.lineTo(19f, 6.5f);
                p.lineTo(19f, 11.8f);
                p.cubicTo(19f, 16f, 15.8f, 19.2f, 12f, 20.6f);
                p.cubicTo(8.2f, 19.2f, 5f, 16f, 5f, 11.8f);
                p.lineTo(5f, 6.5f);
                p.close();
                c.drawPath(p, filled ? f : s);
                break;
            }
            case EXTERNAL: {
                p.moveTo(13.5f, 4.5f);
                p.lineTo(19.5f, 4.5f);
                p.lineTo(19.5f, 10.5f);
                c.drawPath(p, s);
                c.drawLine(19.5f, 4.5f, 11f, 13f, s);
                Path box = new Path();
                box.moveTo(10.5f, 6.5f);
                box.lineTo(6.5f, 6.5f);
                box.quadTo(4.5f, 6.5f, 4.5f, 8.5f);
                box.lineTo(4.5f, 17.5f);
                box.quadTo(4.5f, 19.5f, 6.5f, 19.5f);
                box.lineTo(15.5f, 19.5f);
                box.quadTo(17.5f, 19.5f, 17.5f, 17.5f);
                box.lineTo(17.5f, 13.5f);
                c.drawPath(box, s);
                break;
            }
            case CHECK: {
                p.moveTo(5f, 12.6f);
                p.lineTo(9.8f, 17.4f);
                p.lineTo(19f, 7f);
                c.drawPath(p, s);
                break;
            }
            case CLOCK: {
                c.drawCircle(12f, 12f, 8.5f, s);
                p.moveTo(12f, 7.2f);
                p.lineTo(12f, 12.4f);
                p.lineTo(15.6f, 14.4f);
                c.drawPath(p, s);
                break;
            }
            case ROOM: {
                p.moveTo(12f, 20.5f);
                p.cubicTo(12f, 20.5f, 18.5f, 14.8f, 18.5f, 10f);
                p.cubicTo(18.5f, 6.4f, 15.6f, 3.5f, 12f, 3.5f);
                p.cubicTo(8.4f, 3.5f, 5.5f, 6.4f, 5.5f, 10f);
                p.cubicTo(5.5f, 14.8f, 12f, 20.5f, 12f, 20.5f);
                p.close();
                c.drawPath(p, s);
                c.drawCircle(12f, 10f, 2.3f, s);
                break;
            }
            case CLASSIC_APP: {
                c.drawRoundRect(new RectF(4f, 4f, 10.5f, 10.5f), 2f, 2f, s);
                c.drawRoundRect(new RectF(13.5f, 4f, 20f, 10.5f), 2f, 2f, s);
                c.drawRoundRect(new RectF(4f, 13.5f, 10.5f, 20f), 2f, 2f, s);
                c.drawRoundRect(new RectF(13.5f, 13.5f, 20f, 20f), 2f, 2f, s);
                break;
            }
            case PLUS: {
                c.drawLine(12f, 5f, 12f, 19f, s);
                c.drawLine(5f, 12f, 19f, 12f, s);
                break;
            }
            case MENU: {
                c.drawLine(4.5f, 7f, 19.5f, 7f, s);
                c.drawLine(4.5f, 12f, 19.5f, 12f, s);
                c.drawLine(4.5f, 17f, 19.5f, 17f, s);
                break;
            }
            case NEWS: {
                c.drawRoundRect(new RectF(4f, 5f, 20f, 19f), 2f, 2f, s);
                c.drawLine(8f, 9f, 16f, 9f, s);
                c.drawLine(8f, 12.5f, 16f, 12.5f, s);
                c.drawLine(8f, 16f, 12.5f, 16f, s);
                break;
            }
            case SPARKLE: {
                p.moveTo(12f, 3.5f);
                p.cubicTo(12.5f, 8.8f, 15.2f, 11.5f, 20.5f, 12f);
                p.cubicTo(15.2f, 12.5f, 12.5f, 15.2f, 12f, 20.5f);
                p.cubicTo(11.5f, 15.2f, 8.8f, 12.5f, 3.5f, 12f);
                p.cubicTo(8.8f, 11.5f, 11.5f, 8.8f, 12f, 3.5f);
                p.close();
                c.drawPath(p, filled ? f : s);
                break;
            }
            case EYE: {
                p.moveTo(2.8f, 12f);
                p.cubicTo(5.6f, 7.2f, 8.6f, 5.5f, 12f, 5.5f);
                p.cubicTo(15.4f, 5.5f, 18.4f, 7.2f, 21.2f, 12f);
                p.cubicTo(18.4f, 16.8f, 15.4f, 18.5f, 12f, 18.5f);
                p.cubicTo(8.6f, 18.5f, 5.6f, 16.8f, 2.8f, 12f);
                p.close();
                c.drawPath(p, s);
                c.drawCircle(12f, 12f, 2.8f, s);
                break;
            }
            case EYE_OFF: {
                p.moveTo(2.8f, 12f);
                p.cubicTo(5.6f, 7.2f, 8.6f, 5.5f, 12f, 5.5f);
                p.cubicTo(15.4f, 5.5f, 18.4f, 7.2f, 21.2f, 12f);
                p.cubicTo(18.4f, 16.8f, 15.4f, 18.5f, 12f, 18.5f);
                p.cubicTo(8.6f, 18.5f, 5.6f, 16.8f, 2.8f, 12f);
                p.close();
                c.drawPath(p, s);
                c.drawCircle(12f, 12f, 2.6f, s);
                c.drawLine(4.5f, 4.5f, 19.5f, 19.5f, s);
                break;
            }
            case BRIGHTNESS: {
                // Solid sun disc + 8 evenly spaced detached rays (reads clearly as brightness boost).
                c.drawCircle(12f, 12f, 3.6f, f);
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI * 0.25 * i;
                    c.drawLine(
                            (float) (12 + Math.cos(a) * 6.5),
                            (float) (12 + Math.sin(a) * 6.5),
                            (float) (12 + Math.cos(a) * 9.0),
                            (float) (12 + Math.sin(a) * 9.0),
                            s
                    );
                }
                break;
            }
            case STAR: {
                for (int i = 0; i < 10; i++) {
                    double angle = -Math.PI / 2.0 + i * Math.PI / 5.0;
                    float r = (i % 2 == 0) ? 8.8f : 3.9f;
                    float px = 12f + (float) (Math.cos(angle) * r);
                    float py = 12.2f + (float) (Math.sin(angle) * r);
                    if (i == 0) {
                        p.moveTo(px, py);
                    } else {
                        p.lineTo(px, py);
                    }
                }
                p.close();
                c.drawPath(p, filled ? f : s);
                break;
            }
            case INFO: {
                c.drawCircle(12f, 12f, 8.5f, s);
                c.drawLine(12f, 11f, 12f, 16.2f, s);
                c.drawCircle(12f, 7.8f, 1.0f, f);
                break;
            }
            case ARROW_UP_RIGHT: {
                c.drawLine(6.5f, 17.5f, 17.5f, 6.5f, s);
                p.moveTo(9f, 6.5f);
                p.lineTo(17.5f, 6.5f);
                p.lineTo(17.5f, 15f);
                c.drawPath(p, s);
                break;
            }
            case DOCUMENT: {
                p.moveTo(6.5f, 3.5f);
                p.lineTo(14f, 3.5f);
                p.lineTo(18.5f, 8f);
                p.lineTo(18.5f, 19f);
                p.quadTo(18.5f, 20.5f, 17f, 20.5f);
                p.lineTo(6.5f, 20.5f);
                p.quadTo(5f, 20.5f, 5f, 19f);
                p.lineTo(5f, 5f);
                p.quadTo(5f, 3.5f, 6.5f, 3.5f);
                p.close();
                c.drawPath(p, s);
                c.drawLine(13.8f, 3.5f, 13.8f, 8.2f, s);
                c.drawLine(13.8f, 8.2f, 18.5f, 8.2f, s);
                c.drawLine(8.5f, 12.5f, 15f, 12.5f, s);
                c.drawLine(8.5f, 16f, 13f, 16f, s);
                break;
            }
            case SETTINGS: {
                c.drawCircle(12f, 12f, 3.2f, s);
                c.drawCircle(12f, 12f, 6.8f, s);
                for (int i = 0; i < 8; i++) {
                    double a = i * Math.PI * 0.25;
                    c.drawLine(
                            (float) (12 + Math.cos(a) * 6.9),
                            (float) (12 + Math.sin(a) * 6.9),
                            (float) (12 + Math.cos(a) * 9.5),
                            (float) (12 + Math.sin(a) * 9.5),
                            s
                    );
                }
                break;
            }
            case ERROR: {
                c.drawCircle(12f, 12f, 8.5f, s);
                c.drawLine(12f, 7.6f, 12f, 12.8f, s);
                c.drawCircle(12f, 16.2f, 1.0f, f);
                break;
            }
            case GRID: {
                Paint paint = filled ? f : s;
                c.drawRoundRect(new RectF(3.5f, 3.5f, 10.5f, 10.5f), 2f, 2f, paint);
                c.drawRoundRect(new RectF(13.5f, 3.5f, 20.5f, 10.5f), 2f, 2f, paint);
                c.drawRoundRect(new RectF(3.5f, 13.5f, 10.5f, 20.5f), 2f, 2f, paint);
                c.drawRoundRect(new RectF(13.5f, 13.5f, 20.5f, 20.5f), 2f, 2f, paint);
                break;
            }
            case LIST: {
                float[] rows = {6.5f, 12f, 17.5f};
                for (float y : rows) {
                    if (filled) {
                        c.drawCircle(5f, y, 1.35f, f);
                        c.drawRoundRect(new RectF(8.4f, y - 1.35f, 20.6f, y + 1.35f), 1.35f, 1.35f, f);
                    } else {
                        c.drawCircle(5f, y, 1.2f, f);
                        c.drawLine(9f, y, 20f, y, s);
                    }
                }
                break;
            }
            case FULLSCREEN_ENTER: {
                if (filled) {
                    // Four solid outward corner wedges on 24x24 grid.
                    p.moveTo(4f, 4f);
                    p.lineTo(10f, 4f);
                    p.lineTo(4f, 10f);
                    p.close();
                    c.drawPath(p, f);
                    p.reset();
                    p.moveTo(20f, 4f);
                    p.lineTo(14f, 4f);
                    p.lineTo(20f, 10f);
                    p.close();
                    c.drawPath(p, f);
                    p.reset();
                    p.moveTo(20f, 20f);
                    p.lineTo(14f, 20f);
                    p.lineTo(20f, 14f);
                    p.close();
                    c.drawPath(p, f);
                    p.reset();
                    p.moveTo(4f, 20f);
                    p.lineTo(10f, 20f);
                    p.lineTo(4f, 14f);
                    p.close();
                    c.drawPath(p, f);
                    c.drawLine(5.5f, 5.5f, 9.5f, 9.5f, s);
                    c.drawLine(18.5f, 5.5f, 14.5f, 9.5f, s);
                    c.drawLine(18.5f, 18.5f, 14.5f, 14.5f, s);
                    c.drawLine(5.5f, 18.5f, 9.5f, 14.5f, s);
                } else {
                    p.moveTo(4.5f, 9.5f);
                    p.lineTo(4.5f, 4.5f);
                    p.lineTo(9.5f, 4.5f);
                    c.drawPath(p, s);
                    p.reset();
                    p.moveTo(14.5f, 4.5f);
                    p.lineTo(19.5f, 4.5f);
                    p.lineTo(19.5f, 9.5f);
                    c.drawPath(p, s);
                    p.reset();
                    p.moveTo(19.5f, 14.5f);
                    p.lineTo(19.5f, 19.5f);
                    p.lineTo(14.5f, 19.5f);
                    c.drawPath(p, s);
                    p.reset();
                    p.moveTo(9.5f, 19.5f);
                    p.lineTo(4.5f, 19.5f);
                    p.lineTo(4.5f, 14.5f);
                    c.drawPath(p, s);
                }
                break;
            }
            case FULLSCREEN_EXIT: {
                if (filled) {
                    // Four solid inward corner wedges meeting at center frame.
                    p.moveTo(9.5f, 9.5f);
                    p.lineTo(4f, 9.5f);
                    p.lineTo(9.5f, 4f);
                    p.close();
                    c.drawPath(p, f);
                    p.reset();
                    p.moveTo(14.5f, 9.5f);
                    p.lineTo(20f, 9.5f);
                    p.lineTo(14.5f, 4f);
                    p.close();
                    c.drawPath(p, f);
                    p.reset();
                    p.moveTo(14.5f, 14.5f);
                    p.lineTo(20f, 14.5f);
                    p.lineTo(14.5f, 20f);
                    p.close();
                    c.drawPath(p, f);
                    p.reset();
                    p.moveTo(9.5f, 14.5f);
                    p.lineTo(4f, 14.5f);
                    p.lineTo(9.5f, 20f);
                    p.close();
                    c.drawPath(p, f);
                    c.drawLine(4.5f, 4.5f, 8.2f, 8.2f, s);
                    c.drawLine(19.5f, 4.5f, 15.8f, 8.2f, s);
                    c.drawLine(19.5f, 19.5f, 15.8f, 15.8f, s);
                    c.drawLine(4.5f, 19.5f, 8.2f, 15.8f, s);
                } else {
                    p.moveTo(4.5f, 9.2f);
                    p.lineTo(9.2f, 9.2f);
                    p.lineTo(9.2f, 4.5f);
                    c.drawPath(p, s);
                    p.reset();
                    p.moveTo(14.8f, 4.5f);
                    p.lineTo(14.8f, 9.2f);
                    p.lineTo(19.5f, 9.2f);
                    c.drawPath(p, s);
                    p.reset();
                    p.moveTo(19.5f, 14.8f);
                    p.lineTo(14.8f, 14.8f);
                    p.lineTo(14.8f, 19.5f);
                    c.drawPath(p, s);
                    p.reset();
                    p.moveTo(9.2f, 19.5f);
                    p.lineTo(9.2f, 14.8f);
                    p.lineTo(4.5f, 14.8f);
                    c.drawPath(p, s);
                }
                break;
            }
            case EMPTY:
            default: {
                c.drawRoundRect(new RectF(4.5f, 7f, 19.5f, 18.5f), 2.5f, 2.5f, s);
                p.moveTo(4.5f, 13f);
                p.lineTo(8.8f, 13f);
                p.lineTo(10.2f, 15f);
                p.lineTo(13.8f, 15f);
                p.lineTo(15.2f, 13f);
                p.lineTo(19.5f, 13f);
                c.drawPath(p, s);
                break;
            }
        }
    }
}
