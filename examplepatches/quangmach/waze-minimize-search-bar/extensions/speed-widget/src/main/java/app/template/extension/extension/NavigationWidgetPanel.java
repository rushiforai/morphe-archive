package app.template.extension.extension;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextUtils;

import java.util.List;

final class NavigationWidgetPanel {
    private static final String DASH = "—";
    private static final int INK = 0xffffffff;
    private static final int MUTED = 0xffaeb4ba;
    private static final int ACCENT = 0xff46c9ee;
    private static final int HEIGHT = 170;

    private final Canvas canvas;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final android.text.TextPaint measure = new android.text.TextPaint(Paint.ANTI_ALIAS_FLAG);

    private NavigationWidgetPanel(Canvas canvas) { this.canvas = canvas; }

    static Bitmap draw(Context context, int turn, int exit, String distance, String street,
                       String speed, String units, String limit, boolean usSign,
                       List<NavigationWidget.Alert> alerts, int width) {
        Bitmap bitmap = Bitmap.createBitmap(width, HEIGHT, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        NavigationWidgetPanel panel = new NavigationWidgetPanel(canvas);
        int guidanceWidth = Math.round(width * .4f);
        int speedWidth = Math.round(width * (270f / 700f));
        int speedEnd = guidanceWidth + speedWidth;
        panel.outlinedBox(0, 5, width, HEIGHT - 5, 46, 0xbf0e0e14, 0xff364258);
        panel.box(guidanceWidth - 1, 47, guidanceWidth + 1, 123, 0, 0x80ffffff);
        panel.box(speedEnd - 1, 47, speedEnd + 1, 123, 0, 0x80ffffff);
        panel.maneuver(turn, exit, distance, street, guidanceWidth);
        String displayedSpeed = DASH.equals(speed) ? "0" : speed;
        panel.text(displayedSpeed, guidanceWidth + speedWidth * (66f / 270f), 89,
                displayedSpeed.length() > 2 ? 50 : 58, INK, true);
        panel.text(units, guidanceWidth + speedWidth * (66f / 270f), 124, 20, MUTED, false);
        panel.speedSign(guidanceWidth + speedWidth * (185f / 270f), 85, 43, limit, usSign);

        float alertStart = speedEnd + 5;
        float alertWidth = width - alertStart - 5;
        if (alerts.isEmpty()) {
            panel.text(DASH, alertStart + alertWidth / 2, 94, 27, MUTED, true);
        } else {
            float cellWidth = alertWidth / alerts.size();
            for (int index = 0; index < alerts.size(); index++) {
                NavigationWidget.Alert alert = alerts.get(index);
                panel.alert(context, alert, alertStart + cellWidth * (index + .5f), units, usSign,
                        Math.min(1f, cellWidth / 55f));
            }
        }
        return bitmap;
    }

    private void maneuver(int turn, int exit, String distance, String street, int width) {
        if (turn <= 0) {
            streetText(street.isEmpty() ? DASH : street, width / 2f, 28, 142, 27,
                    Math.max(1, width - 35), street.isEmpty() ? MUTED : INK, true);
            return;
        }
        String arrow;
        switch (direction(turn)) {
            case "Turn left": arrow = "↰"; break;
            case "Turn right": arrow = "↱"; break;
            case "Keep left": arrow = "↖"; break;
            case "Keep right": arrow = "↗"; break;
            case "U-turn": arrow = "↶"; break;
            case "Roundabout": arrow = "⟳"; break;
            case "Destination": arrow = "⚑"; break;
            default: arrow = "↑"; break;
        }
        float arrowX = width * (58f / 280f);
        float nameX = width * (171f / 280f);
        text(arrow, arrowX, 100, 65, INK, true);
        if (exit > 0) {
            box(arrowX - 19, 96, arrowX + 18, 124, 8, 0xff16283a);
            text(Integer.toString(exit), arrowX, 117, 20, ACCENT, true);
        }
        int nameWidth = Math.max(1, Math.round(width * (160f / 280f)));
        fitText(distance.isEmpty() ? direction(turn) : distance, nameX, street.isEmpty() ? 94 : 72, 29, nameWidth, INK, true);
        if (!street.isEmpty()) streetText(street, nameX, 81, 137, 20, nameWidth, ACCENT, false);
    }

    private void streetText(String value, float center, int top, int bottom, int size, int width, int color, boolean bold) {
        measure.setTypeface(bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        measure.setColor(color);
        StaticLayout layout;
        do {
            measure.setTextSize(size);
            layout = StaticLayout.Builder.obtain(value, 0, value.length(), measure, width)
                    .setAlignment(Layout.Alignment.ALIGN_CENTER).setIncludePad(false).build();
            if (layout.getHeight() <= bottom - top || size <= 10) break;
            size--;
        } while (true);
        float scale = Math.min(1f, (bottom - top) / (float) Math.max(1, layout.getHeight()));
        canvas.save();
        canvas.translate(center - width * scale / 2f, top + (bottom - top - layout.getHeight() * scale) / 2f);
        canvas.scale(scale, scale);
        layout.draw(canvas);
        canvas.restore();
    }

    static String direction(int turn) {
        switch (turn) {
            case 1: case 23: case 27: return "Turn left";
            case 2: case 25: case 28: return "Turn right";
            case 3: case 17: case 22: case 29: return "Keep left";
            case 4: case 18: case 24: case 30: return "Keep right";
            case 16: case 31: return "Destination";
            case 20: return "U-turn";
            default: return turn >= 6 && turn <= 15 ? "Roundabout" : "Continue straight";
        }
    }

    private void alert(Context context, NavigationWidget.Alert alert, float x, String units,
                       boolean usSign, float scale) {
        canvas.save();
        canvas.scale(scale, scale, x, 85);
        Bitmap icon = NavigationWidgetIcons.alert(context, alert, usSign);
        if (icon != null) {
            float size = 52f / Math.max(icon.getWidth(), icon.getHeight());
            float halfWidth = icon.getWidth() * size / 2f;
            float halfHeight = icon.getHeight() * size / 2f;
            paint.setColor(Color.WHITE);
            paint.setFilterBitmap(true);
            canvas.drawBitmap(icon, null,
                    new RectF(x - halfWidth, 67 - halfHeight, x + halfWidth, 67 + halfHeight), paint);
        } else if (alert.limit > 0) {
            speedSign(x, 67, 21, Integer.toString(alert.limit), usSign);
        } else {
            text("!", x, 77, 27, INK, true);
        }
        text(NavigationWidget.formatDistance(alert.meters, units), x, 119, 17, INK, true);
        canvas.restore();
    }

    private void speedSign(float x, float y, float radius, String value, boolean usSign) {
        if (usSign) {
            box(x - radius * .77f, y - radius, x + radius * .77f, y + radius, 6, Color.WHITE);
            box(x - radius * .69f, y - radius * .92f, x + radius * .69f, y + radius * .92f, 4, 0xff172838);
            box(x - radius * .61f, y - radius * .84f, x + radius * .61f, y + radius * .84f, 3, Color.WHITE);
            text("LIMIT", x, y - radius * .3f, radius * .29f, 0xff162537, true);
            text(value, x, y + radius * .53f, radius * .76f, 0xff162537, true);
        } else {
            boolean unknown = value.equals("—") || value.equals("-") || value.isEmpty();
            circle(x, y, radius, unknown ? 0xffb0b0b0 : 0xffff0000);
            circle(x, y, radius * .89f, unknown ? 0xffededed : Color.WHITE);
            text(value, x, y + radius * .33f, radius * (value.length() > 2 ? .86f : 1.03f),
                    unknown ? 0xff6e7479 : Color.BLACK, true);
        }
    }

    private void fitText(String value, float x, float y, int size, int width, int color, boolean bold) {
        measure.setTextSize(size);
        measure.setTypeface(bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        text(TextUtils.ellipsize(value, measure, width, TextUtils.TruncateAt.END).toString(),
                x, y, size, color, bold);
    }

    private void text(String value, float x, float y, float size, int color, boolean bold) {
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        paint.setTextSize(size);
        paint.setColor(color);
        canvas.drawText(value, x, y, paint);
    }

    private void circle(float x, float y, float radius, int color) {
        paint.setColor(color);
        canvas.drawCircle(x, y, radius, paint);
    }

    private void box(float left, float top, float right, float bottom, float radius, int color) {
        paint.setColor(color);
        canvas.drawRoundRect(new RectF(left, top, right, bottom), radius, radius, paint);
    }

    private void outlinedBox(float left, float top, float right, float bottom, float radius,
                             int fill, int stroke) {
        paint.setStyle(Paint.Style.FILL);
        box(left, top, right, bottom, radius, fill);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2);
        box(left + 1, top + 1, right - 1, bottom - 1, radius - 1, stroke);
        paint.setStyle(Paint.Style.FILL);
    }
}
