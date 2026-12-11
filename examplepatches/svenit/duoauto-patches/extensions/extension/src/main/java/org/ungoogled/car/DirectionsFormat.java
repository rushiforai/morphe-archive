package org.ungoogled.car;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.text.SpannableString;
import android.text.Spanned;

import androidx.car.app.model.CarIcon;
import androidx.car.app.model.CarIconSpan;
import androidx.car.app.navigation.model.Maneuver;
import androidx.core.graphics.drawable.IconCompat;

/**
 * The directions format: how the speed limit goes with each turn instruction the car shows (its
 * screen, instrument cluster and head-up display). Cars draw these differently, so the style is
 * a setting to try them out.
 */
public final class DirectionsFormat {
    public static final int OFF = 0, TEXT = 1, PICTURE = 2, INLINE_SIGN = 3;
    public static final String[] LABELS = {
            "Off", "Text: [40] Turn left", "Picture: speed sign beside the arrow", "Speed sign inside the text"};
    private static final String KEY = "directions_format";
    private static final int SIGN = 128;

    private int cachedLimit = -1, cachedTurn = -1;
    private CarIcon cachedPicture;
    private int cachedSignLimit = -1;
    private CarIcon cachedSign;

    public static int style(Context context) {
        int value = WazeModSource.preferences(context).getInt(KEY, TEXT);
        return value >= OFF && value <= INLINE_SIGN ? value : TEXT;
    }

    public static void setStyle(Context context, int value) {
        WazeModSource.preferences(context).edit().putInt(KEY, value).apply();
    }

    /** The instruction with the limit before it, as {@code style} wants (a CharSequence with spans for INLINE_SIGN). */
    CharSequence cue(int style, int limit, String said) {
        if (limit <= 0 || style == OFF || style == PICTURE) return said;
        if (style == INLINE_SIGN) {
            // one character the sign replaces; hosts without inline icons show it as text
            String text = said.isEmpty() ? String.valueOf(limit) : limit + " " + said;
            SpannableString spanned = new SpannableString(text);
            CarIcon sign = sign(limit);
            spanned.setSpan(CarIconSpan.create(sign, CarIconSpan.ALIGN_CENTER), 0, String.valueOf(limit).length(),
                    Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
            return spanned;
        }
        return said.isEmpty() ? "[" + limit + "]" : "[" + limit + "] " + said;
    }

    /** The maneuver's own picture (the sign, then the arrow), or null to leave the arrow to the car. */
    CarIcon maneuverIcon(int style, int limit, int turn) {
        if (style != PICTURE || limit <= 0) return null;
        if (limit != cachedLimit || turn != cachedTurn || cachedPicture == null) {
            Bitmap b = Bitmap.createBitmap(SIGN * 2 + SIGN / 4, SIGN, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(b);
            drawSign(canvas, 0, limit);
            drawArrow(canvas, SIGN + SIGN / 4, turn);
            // the same object while nothing changes: the trip stays equal and isn't sent again
            cachedPicture = new CarIcon.Builder(IconCompat.createWithBitmap(b)).build();
            cachedLimit = limit;
            cachedTurn = turn;
        }
        return cachedPicture;
    }

    private CarIcon sign(int limit) {
        if (limit != cachedSignLimit || cachedSign == null) {
            Bitmap b = Bitmap.createBitmap(SIGN, SIGN, Bitmap.Config.ARGB_8888);
            drawSign(new Canvas(b), 0, limit);
            cachedSign = new CarIcon.Builder(IconCompat.createWithBitmap(b)).build();
            cachedSignLimit = limit;
        }
        return cachedSign;
    }

    /** A round speed limit sign: white, a red ring, the number in black. */
    private static void drawSign(Canvas canvas, int left, int limit) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float c = SIGN / 2f, ring = SIGN * 0.11f;
        p.setColor(Color.WHITE);
        canvas.drawCircle(left + c, c, c - 1, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(ring);
        p.setColor(Color.rgb(0xD3, 0x2F, 0x2F));
        canvas.drawCircle(left + c, c, c - ring / 2 - 1, p);
        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.BLACK);
        p.setFakeBoldText(true);
        String text = String.valueOf(limit);
        p.setTextSize(SIGN * (text.length() > 2 ? 0.36f : 0.46f));
        p.setTextAlign(Paint.Align.CENTER);
        Paint.FontMetrics m = p.getFontMetrics();
        canvas.drawText(text, left + c, c - (m.ascent + m.descent) / 2, p);
    }

    /** A plain white arrow for the turn: straight, left or right, or a U-turn. */
    private static void drawArrow(Canvas canvas, int left, int turn) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(Color.WHITE);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(SIGN * 0.1f);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        float s = SIGN, x = left, head = s * 0.18f;
        Path line = new Path();
        float tipX, tipY, dx, dy; // the tip and the direction it points
        int side = side(turn);
        if (side == 0) {
            line.moveTo(x + s / 2, s * 0.9f);
            line.lineTo(x + s / 2, s * 0.12f);
            tipX = x + s / 2; tipY = s * 0.12f; dx = 0; dy = -1;
        } else if (Math.abs(side) == 2) {
            // a U-turn: up, around, down on the other side
            boolean leftTurn = side < 0;
            float a = leftTurn ? x + s * 0.7f : x + s * 0.3f, b = leftTurn ? x + s * 0.3f : x + s * 0.7f;
            line.moveTo(a, s * 0.9f);
            line.lineTo(a, s * 0.4f);
            line.cubicTo(a, s * 0.05f, b, s * 0.05f, b, s * 0.4f);
            line.lineTo(b, s * 0.65f);
            tipX = b; tipY = s * 0.65f; dx = 0; dy = 1;
        } else {
            boolean leftTurn = side < 0;
            float stem = leftTurn ? x + s * 0.7f : x + s * 0.3f, end = leftTurn ? x + s * 0.12f : x + s * 0.88f;
            line.moveTo(stem, s * 0.9f);
            line.lineTo(stem, s * 0.35f);
            line.lineTo(end, s * 0.35f);
            tipX = end; tipY = s * 0.35f; dx = leftTurn ? -1 : 1; dy = 0;
        }
        canvas.drawPath(line, p);
        Path tip = new Path();
        tip.moveTo(tipX - dx * head - dy * head, tipY - dy * head + dx * head);
        tip.lineTo(tipX, tipY);
        tip.lineTo(tipX - dx * head + dy * head, tipY - dy * head - dx * head);
        canvas.drawPath(tip, p);
    }

    /** -1 left, 1 right, 0 straight, -2 / 2 U-turn left or right. */
    private static int side(int turn) {
        switch (turn) {
            case Maneuver.TYPE_U_TURN_LEFT:
            case Maneuver.TYPE_ON_RAMP_U_TURN_LEFT:
                return -2;
            case Maneuver.TYPE_U_TURN_RIGHT:
            case Maneuver.TYPE_ON_RAMP_U_TURN_RIGHT:
                return 2;
            case Maneuver.TYPE_TURN_NORMAL_LEFT:
            case Maneuver.TYPE_TURN_SHARP_LEFT:
            case Maneuver.TYPE_TURN_SLIGHT_LEFT:
            case Maneuver.TYPE_KEEP_LEFT:
            case Maneuver.TYPE_FORK_LEFT:
            case Maneuver.TYPE_MERGE_LEFT:
            case Maneuver.TYPE_ON_RAMP_NORMAL_LEFT:
            case Maneuver.TYPE_ON_RAMP_SHARP_LEFT:
            case Maneuver.TYPE_ON_RAMP_SLIGHT_LEFT:
            case Maneuver.TYPE_OFF_RAMP_NORMAL_LEFT:
            case Maneuver.TYPE_OFF_RAMP_SLIGHT_LEFT:
            case Maneuver.TYPE_DESTINATION_LEFT:
                return -1;
            case Maneuver.TYPE_TURN_NORMAL_RIGHT:
            case Maneuver.TYPE_TURN_SHARP_RIGHT:
            case Maneuver.TYPE_TURN_SLIGHT_RIGHT:
            case Maneuver.TYPE_KEEP_RIGHT:
            case Maneuver.TYPE_FORK_RIGHT:
            case Maneuver.TYPE_MERGE_RIGHT:
            case Maneuver.TYPE_ON_RAMP_NORMAL_RIGHT:
            case Maneuver.TYPE_ON_RAMP_SHARP_RIGHT:
            case Maneuver.TYPE_ON_RAMP_SLIGHT_RIGHT:
            case Maneuver.TYPE_OFF_RAMP_NORMAL_RIGHT:
            case Maneuver.TYPE_OFF_RAMP_SLIGHT_RIGHT:
            case Maneuver.TYPE_DESTINATION_RIGHT:
                return 1;
            default:
                return 0;
        }
    }
}
