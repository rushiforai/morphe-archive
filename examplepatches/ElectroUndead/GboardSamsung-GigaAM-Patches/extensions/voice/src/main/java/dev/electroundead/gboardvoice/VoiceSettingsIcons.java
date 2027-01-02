package dev.electroundead.gboardvoice;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

/**
 * Lightweight Material-style 24dp vector icons drawn directly via Canvas/Path.
 * Zero external drawable resources needed; crisp at any DPI and tintable with M3 dynamic colors.
 */
public final class VoiceSettingsIcons {
    public static final int ICON_BACK = 1;
    public static final int ICON_CHEVRON = 2;
    public static final int ICON_ENGINE = 3;
    public static final int ICON_MODEL = 4;
    public static final int ICON_LANGUAGE = 5;
    public static final int ICON_STREAM = 6;
    public static final int ICON_TARGET = 7;
    public static final int ICON_MIC = 8;
    public static final int ICON_FOLDER = 9;
    public static final int ICON_COPY = 10;
    public static final int ICON_HISTORY = 11;
    public static final int ICON_PANEL = 12;
    public static final int ICON_RESET = 13;
    public static final int ICON_SPACEBAR = 14;
    public static final int ICON_MIC_OFF = 15;
    public static final int ICON_CLOUD = 16;
    public static final int ICON_PING = 17;
    public static final int ICON_BOOK = 18;
    public static final int ICON_EYE_OFF = 19;
    public static final int ICON_SPARKLE = 20;
    public static final int ICON_APPS = 21;
    public static final int ICON_EMOJI = 22;
    public static final int ICON_SOUND = 23;
    public static final int ICON_VOLUME = 24;
    public static final int ICON_PLAY = 25;
    public static final int ICON_EXPORT = 26;
    public static final int ICON_IMPORT = 27;
    public static final int ICON_HEART = 28;
    public static final int ICON_LINK = 29;
    public static final int ICON_CODE = 30;
    public static final int ICON_DOWNLOAD = 31;
    public static final int ICON_BOLT = 32;

    private VoiceSettingsIcons() {}

    public static View createIcon(Context ctx, int iconId, int tintColor) {
        return new VectorIconView(ctx, iconId, tintColor);
    }

    private static final class VectorIconView extends View {
        private final int iconId;
        private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF rect = new RectF();

        VectorIconView(Context ctx, int iconId, int color) {
            super(ctx);
            this.iconId = iconId;
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeCap(Paint.Cap.ROUND);
            stroke.setStrokeJoin(Paint.Join.ROUND);
            stroke.setColor(color);
            fill.setStyle(Paint.Style.FILL);
            fill.setColor(color);
        }

        @Override
        protected void onDraw(Canvas c) {
            super.onDraw(c);
            float w = getWidth();
            float h = getHeight();
            if (w <= 0f || h <= 0f) return;
            float s = Math.min(w, h) / 24f;
            float ox = (w - 24f * s) * 0.5f;
            float oy = (h - 24f * s) * 0.5f;
            c.save();
            c.translate(ox, oy);
            c.scale(s, s);
            stroke.setStrokeWidth(2.0f);
            path.reset();

            switch (iconId) {
                case ICON_BACK:
                    path.moveTo(19f, 12f);
                    path.lineTo(5f, 12f);
                    path.moveTo(11f, 6f);
                    path.lineTo(5f, 12f);
                    path.lineTo(11f, 18f);
                    c.drawPath(path, stroke);
                    break;

                case ICON_CHEVRON:
                    stroke.setStrokeWidth(2.1f);
                    path.moveTo(9.5f, 6.5f);
                    path.lineTo(15f, 12f);
                    path.lineTo(9.5f, 17.5f);
                    c.drawPath(path, stroke);
                    break;

                case ICON_ENGINE:
                    rect.set(6f, 6f, 18f, 18f);
                    c.drawRoundRect(rect, 2.5f, 2.5f, stroke);
                    rect.set(9.5f, 9.5f, 14.5f, 14.5f);
                    c.drawRoundRect(rect, 1f, 1f, fill);
                    float[] pins = {9f, 15f};
                    for (float p : pins) {
                        c.drawLine(p, 3f, p, 6f, stroke);
                        c.drawLine(p, 18f, p, 21f, stroke);
                        c.drawLine(3f, p, 6f, p, stroke);
                        c.drawLine(18f, p, 21f, p, stroke);
                    }
                    break;

                case ICON_MODEL:
                    path.moveTo(12f, 3.5f);
                    path.lineTo(20f, 8f);
                    path.lineTo(12f, 12.5f);
                    path.lineTo(4f, 8f);
                    path.close();
                    c.drawPath(path, stroke);
                    path.reset();
                    path.moveTo(4f, 12.5f);
                    path.lineTo(12f, 17f);
                    path.lineTo(20f, 12.5f);
                    path.moveTo(4f, 16.5f);
                    path.lineTo(12f, 21f);
                    path.lineTo(20f, 16.5f);
                    c.drawPath(path, stroke);
                    break;

                case ICON_LANGUAGE:
                    c.drawCircle(12f, 12f, 8.5f, stroke);
                    rect.set(8.2f, 3.5f, 15.8f, 20.5f);
                    c.drawOval(rect, stroke);
                    c.drawLine(4f, 9.2f, 20f, 9.2f, stroke);
                    c.drawLine(4f, 14.8f, 20f, 14.8f, stroke);
                    break;

                case ICON_STREAM:
                    c.drawLine(4f, 12f, 4f, 12f, stroke);
                    c.drawLine(8f, 8f, 8f, 16f, stroke);
                    c.drawLine(12f, 4.5f, 12f, 19.5f, stroke);
                    c.drawLine(16f, 7.5f, 16f, 16.5f, stroke);
                    c.drawLine(20f, 10f, 20f, 14f, stroke);
                    break;

                case ICON_TARGET:
                    rect.set(4f, 5f, 20f, 19f);
                    c.drawRoundRect(rect, 3f, 3f, stroke);
                    c.drawLine(9f, 9f, 9f, 15f, stroke);
                    c.drawLine(13f, 10f, 17f, 10f, stroke);
                    c.drawLine(13f, 14f, 16f, 14f, stroke);
                    break;

                case ICON_MIC:
                    rect.set(9f, 3.5f, 15f, 13.5f);
                    c.drawRoundRect(rect, 3f, 3f, stroke);
                    rect.set(6f, 6.5f, 18f, 16.5f);
                    c.drawArc(rect, 0f, 180f, false, stroke);
                    c.drawLine(12f, 16.5f, 12f, 20.5f, stroke);
                    c.drawLine(8.5f, 20.5f, 15.5f, 20.5f, stroke);
                    break;

                case ICON_MIC_OFF:
                    rect.set(9f, 4f, 15f, 13f);
                    c.drawRoundRect(rect, 3f, 3f, stroke);
                    rect.set(6f, 7f, 18f, 16.5f);
                    c.drawArc(rect, 15f, 150f, false, stroke);
                    c.drawLine(12f, 16.5f, 12f, 20f, stroke);
                    c.drawLine(4.5f, 4.5f, 19.5f, 19.5f, stroke);
                    break;

                case ICON_FOLDER:
                    path.moveTo(3.5f, 7f);
                    path.lineTo(9.5f, 7f);
                    path.lineTo(11.5f, 9.2f);
                    path.lineTo(20.5f, 9.2f);
                    path.lineTo(20.5f, 18.5f);
                    path.lineTo(3.5f, 18.5f);
                    path.close();
                    c.drawPath(path, stroke);
                    break;

                case ICON_COPY:
                    rect.set(8.5f, 8.5f, 19f, 19.5f);
                    c.drawRoundRect(rect, 2f, 2f, stroke);
                    path.moveTo(15.5f, 8.5f);
                    path.lineTo(15.5f, 5.5f);
                    path.lineTo(5f, 5.5f);
                    path.lineTo(5f, 16f);
                    path.lineTo(8.5f, 16f);
                    c.drawPath(path, stroke);
                    break;

                case ICON_HISTORY:
                    rect.set(4f, 4f, 20f, 20f);
                    c.drawArc(rect, -135f, 315f, false, stroke);
                    path.moveTo(4f, 4.5f);
                    path.lineTo(4f, 9f);
                    path.lineTo(8.5f, 9f);
                    c.drawPath(path, stroke);
                    c.drawLine(12f, 8f, 12f, 12.5f, stroke);
                    c.drawLine(12f, 12.5f, 15.5f, 14.5f, stroke);
                    break;

                case ICON_PANEL:
                    rect.set(3.5f, 4.5f, 20.5f, 19.5f);
                    c.drawRoundRect(rect, 3f, 3f, stroke);
                    c.drawLine(3.5f, 10f, 20.5f, 10f, stroke);
                    c.drawLine(10.5f, 10f, 10.5f, 19.5f, stroke);
                    break;

                case ICON_RESET:
                    rect.set(4.5f, 4.5f, 19.5f, 19.5f);
                    c.drawArc(rect, -60f, 290f, false, stroke);
                    path.moveTo(16f, 4f);
                    path.lineTo(19.5f, 7f);
                    path.lineTo(15.5f, 9f);
                    c.drawPath(path, stroke);
                    break;

                case ICON_SPACEBAR:
                    rect.set(3f, 6f, 21f, 18f);
                    c.drawRoundRect(rect, 3f, 3f, stroke);
                    c.drawLine(7f, 14.5f, 17f, 14.5f, stroke);
                    c.drawCircle(7.5f, 10.2f, 1f, fill);
                    c.drawCircle(12f, 10.2f, 1f, fill);
                    c.drawCircle(16.5f, 10.2f, 1f, fill);
                    break;

                case ICON_CLOUD:
                    path.moveTo(7.5f, 18f);
                    path.lineTo(17.5f, 18f);
                    path.quadTo(21f, 18f, 21f, 14.5f);
                    path.quadTo(21f, 11.4f, 17.8f, 11.1f);
                    path.quadTo(17.1f, 6.5f, 12.5f, 6.5f);
                    path.quadTo(8.5f, 6.5f, 7.6f, 10.3f);
                    path.quadTo(3.5f, 10.6f, 3.5f, 14.3f);
                    path.quadTo(3.5f, 18f, 7.5f, 18f);
                    c.drawPath(path, stroke);
                    break;

                case ICON_PING:
                    path.moveTo(3f, 12f);
                    path.lineTo(7.5f, 12f);
                    path.lineTo(10f, 6.5f);
                    path.lineTo(14f, 17.5f);
                    path.lineTo(16.5f, 12f);
                    path.lineTo(21f, 12f);
                    c.drawPath(path, stroke);
                    break;

                case ICON_BOOK:
                    path.moveTo(4.5f, 5.5f);
                    path.quadTo(8.5f, 4.5f, 12f, 6.8f);
                    path.quadTo(15.5f, 4.5f, 19.5f, 5.5f);
                    path.lineTo(19.5f, 18.5f);
                    path.quadTo(15.5f, 17.5f, 12f, 19.5f);
                    path.quadTo(8.5f, 17.5f, 4.5f, 18.5f);
                    path.close();
                    c.drawPath(path, stroke);
                    c.drawLine(12f, 6.8f, 12f, 19.5f, stroke);
                    break;

                case ICON_EYE_OFF:
                    path.moveTo(3.5f, 12f);
                    path.quadTo(12f, 5f, 20.5f, 12f);
                    path.quadTo(12f, 19f, 3.5f, 12f);
                    c.drawPath(path, stroke);
                    c.drawLine(4.5f, 4.5f, 19.5f, 19.5f, stroke);
                    break;

                case ICON_SPARKLE:
                    path.moveTo(12f, 3.5f);
                    path.quadTo(12.5f, 11.5f, 20.5f, 12f);
                    path.quadTo(12.5f, 12.5f, 12f, 20.5f);
                    path.quadTo(11.5f, 12.5f, 3.5f, 12f);
                    path.quadTo(11.5f, 11.5f, 12f, 3.5f);
                    path.close();
                    c.drawPath(path, stroke);
                    break;

                case ICON_APPS:
                    rect.set(4.5f, 4.5f, 10.5f, 10.5f);
                    c.drawRoundRect(rect, 2f, 2f, stroke);
                    rect.set(13.5f, 4.5f, 19.5f, 10.5f);
                    c.drawRoundRect(rect, 2f, 2f, stroke);
                    rect.set(4.5f, 13.5f, 10.5f, 19.5f);
                    c.drawRoundRect(rect, 2f, 2f, stroke);
                    rect.set(13.5f, 13.5f, 19.5f, 19.5f);
                    c.drawRoundRect(rect, 2f, 2f, stroke);
                    break;

                case ICON_EMOJI:
                    c.drawCircle(12f, 12f, 8.5f, stroke);
                    c.drawCircle(9.2f, 10f, 1.1f, fill);
                    c.drawCircle(14.8f, 10f, 1.1f, fill);
                    rect.set(8.2f, 10.5f, 15.8f, 16.5f);
                    c.drawArc(rect, 15f, 150f, false, stroke);
                    break;

                case ICON_SOUND:
                    path.moveTo(9f, 17f);
                    path.lineTo(9f, 7f);
                    path.lineTo(18f, 5f);
                    path.lineTo(18f, 15f);
                    c.drawPath(path, stroke);
                    c.drawCircle(7f, 17f, 2.2f, stroke);
                    c.drawCircle(16f, 15f, 2.2f, stroke);
                    break;

                case ICON_VOLUME:
                    path.moveTo(4.5f, 9.5f);
                    path.lineTo(8.5f, 9.5f);
                    path.lineTo(13.5f, 5.5f);
                    path.lineTo(13.5f, 18.5f);
                    path.lineTo(8.5f, 14.5f);
                    path.lineTo(4.5f, 14.5f);
                    path.close();
                    c.drawPath(path, stroke);
                    rect.set(14.5f, 8.5f, 18.5f, 15.5f);
                    c.drawArc(rect, -55f, 110f, false, stroke);
                    rect.set(16f, 6f, 21f, 18f);
                    c.drawArc(rect, -55f, 110f, false, stroke);
                    break;

                case ICON_PLAY:
                    path.moveTo(7.5f, 5.5f);
                    path.lineTo(18.5f, 12f);
                    path.lineTo(7.5f, 18.5f);
                    path.close();
                    c.drawPath(path, stroke);
                    break;

                case ICON_EXPORT:
                    path.moveTo(12f, 15f);
                    path.lineTo(12f, 4.5f);
                    path.moveTo(8f, 8.5f);
                    path.lineTo(12f, 4.5f);
                    path.lineTo(16f, 8.5f);
                    path.moveTo(5f, 15f);
                    path.lineTo(5f, 19f);
                    path.lineTo(19f, 19f);
                    path.lineTo(19f, 15f);
                    c.drawPath(path, stroke);
                    break;

                case ICON_IMPORT:
                case ICON_DOWNLOAD:
                    path.moveTo(12f, 4.5f);
                    path.lineTo(12f, 15f);
                    path.moveTo(8f, 11f);
                    path.lineTo(12f, 15f);
                    path.lineTo(16f, 11f);
                    path.moveTo(5f, 15f);
                    path.lineTo(5f, 19f);
                    path.lineTo(19f, 19f);
                    path.lineTo(19f, 15f);
                    c.drawPath(path, stroke);
                    break;

                case ICON_HEART:
                    path.moveTo(12f, 19.5f);
                    path.cubicTo(6f, 15.2f, 4f, 11.5f, 4f, 8.5f);
                    path.cubicTo(4f, 6f, 6f, 4.5f, 8.2f, 4.5f);
                    path.cubicTo(9.9f, 4.5f, 11.2f, 5.4f, 12f, 6.8f);
                    path.cubicTo(12.8f, 5.4f, 14.1f, 4.5f, 15.8f, 4.5f);
                    path.cubicTo(18f, 4.5f, 20f, 6f, 20f, 8.5f);
                    path.cubicTo(20f, 11.5f, 18f, 15.2f, 12f, 19.5f);
                    c.drawPath(path, stroke);
                    break;

                case ICON_CODE:
                    path.moveTo(8.5f, 7.5f);
                    path.lineTo(4f, 12f);
                    path.lineTo(8.5f, 16.5f);
                    path.moveTo(15.5f, 7.5f);
                    path.lineTo(20f, 12f);
                    path.lineTo(15.5f, 16.5f);
                    path.moveTo(13.2f, 6f);
                    path.lineTo(10.8f, 18f);
                    c.drawPath(path, stroke);
                    break;

                case ICON_BOLT:
                    path.moveTo(13f, 3.5f);
                    path.lineTo(5.5f, 13.2f);
                    path.lineTo(11.5f, 13.2f);
                    path.lineTo(10.8f, 20.5f);
                    path.lineTo(18.5f, 10.8f);
                    path.lineTo(12.5f, 10.8f);
                    path.close();
                    c.drawPath(path, stroke);
                    break;

                case ICON_LINK:
                default:
                    path.moveTo(10f, 14f);
                    path.lineTo(14f, 10f);
                    path.moveTo(8.5f, 10.5f);
                    path.lineTo(6.5f, 12.5f);
                    path.quadTo(4.2f, 14.8f, 6.5f, 17.1f);
                    path.quadTo(8.8f, 19.4f, 11.1f, 17.1f);
                    path.lineTo(13.1f, 15.1f);
                    path.moveTo(15.5f, 13.5f);
                    path.lineTo(17.5f, 11.5f);
                    path.quadTo(19.8f, 9.2f, 17.5f, 6.9f);
                    path.quadTo(15.2f, 4.6f, 12.9f, 6.9f);
                    path.lineTo(10.9f, 8.9f);
                    c.drawPath(path, stroke);
                    break;
            }
            c.restore();
        }
    }
}
