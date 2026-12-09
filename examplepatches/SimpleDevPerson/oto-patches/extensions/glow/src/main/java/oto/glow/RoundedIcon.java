package oto.glow;

import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Font Awesome Free solid glyphs, drawn as paths without runtime XML inflation. */
final class RoundedIcon extends DrawableWrapper {
    enum Shape { PREVIOUS, NEXT, FAVOURITE, SHUFFLE, REPEAT }

    private static final String STEP_BACKWARD =
            "M31.1 64.03c-17.67 0-31.1 14.33-31.1 32v319.9c0 17.67 14.33 32 32 32C49.67 447.1 64 433.6 64 415.1V96.03C64 78.36 49.67 64.03 31.1 64.03zM267.5 71.41l-192 159.1C67.82 237.8 64 246.9 64 256c0 9.094 3.82 18.18 11.44 24.62l192 159.1c20.63 17.12 52.51 2.75 52.51-24.62v-319.9c0-27.37-31.88-41.75-52.51-24.62z";
    private static final String SHUFFLE_PATH =
            "M403.8 34.4c12-5 25.7-2.2 34.9 6.9l64 64c6 6 9.4 14.1 9.4 22.6s-3.4 16.6-9.4 22.6l-64 64c-9.2 9.2-22.9 11.9-34.9 6.9s-19.8-16.6-19.8-29.6l0-32-32 0c-10.1 0-19.6 4.7-25.6 12.8L284 229.3 244 176l31.2-41.6C293.3 110.2 321.8 96 352 96l32 0 0-32c0-12.9 7.8-24.6 19.8-29.6zM164 282.7L204 336l-31.2 41.6C154.7 401.8 126.2 416 96 416l-64 0c-17.7 0-32-14.3-32-32s14.3-32 32-32l64 0c10.1 0 19.6-4.7 25.6-12.8L164 282.7zm274.6 188c-9.2 9.2-22.9 11.9-34.9 6.9s-19.8-16.6-19.8-29.6l0-32-32 0c-30.2 0-58.7-14.2-76.8-38.4L121.6 172.8c-6-8.1-15.5-12.8-25.6-12.8l-64 0c-17.7 0-32-14.3-32-32s14.3-32 32-32l64 0c30.2 0 58.7 14.2 76.8 38.4L326.4 339.2c6 8.1 15.5 12.8 25.6 12.8l32 0 0-32c0-12.9 7.8-24.6 19.8-29.6s25.7-2.2 34.9 6.9l64 64c6 6 9.4 14.1 9.4 22.6s-3.4 16.6-9.4 22.6l-64 64z";
    private static final String REPEAT_PATH =
            "M470.6 118.6c12.5-12.5 12.5-32.8 0-45.3l-64-64c-9.2-9.2-22.9-11.9-34.9-6.9S352 19.1 352 32l0 32-160 0C86 64 0 150 0 256 0 273.7 14.3 288 32 288s32-14.3 32-32c0-70.7 57.3-128 128-128l160 0 0 32c0 12.9 7.8 24.6 19.8 29.6s25.7-2.2 34.9-6.9l64-64zM41.4 393.4c-12.5 12.5-12.5 32.8 0 45.3l64 64c9.2 9.2 22.9 11.9 34.9 6.9S160 492.9 160 480l0-32 160 0c106 0 192-86 192-192 0-17.7-14.3-32-32-32s-32 14.3-32 32c0 70.7-57.3 128-128 128l-160 0 0-32c0-12.9-7.8-24.6-19.8-29.6s-25.7-2.2-34.9 6.9l-64 64z";
    private static final String HEART_PATH =
            "M47.6 300.4L228.3 469.1c7.5 7 17.4 10.9 27.7 10.9s20.2-3.9 27.7-10.9L464.4 300.4c30.4-28.3 47.6-68 47.6-109.5v-5.8c0-69.9-50.5-129.5-119.4-141C347 36.5 300.6 51.4 268 84L256 96 244 84c-32.6-32.6-79-47.5-124.6-39.9C50.5 55.6 0 115.2 0 185.1v5.8c0 41.5 17.2 81.2 47.6 109.5z";
    private static final Pattern TOKEN = Pattern.compile("([A-Za-z])|([-+]?(?:\\d*\\.\\d+|\\d+\\.?\\d*)(?:[eE][-+]?\\d+)?)");

    private final Shape shape;
    private final Path path;
    private final float viewportWidth;
    private final float viewportHeight = 512f;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private ColorStateList colors = ColorStateList.valueOf(Color.WHITE);
    private ColorFilter colorFilter;

    RoundedIcon(Drawable original, Shape shape) {
        super(original);
        this.shape = shape;
        String data;
        viewportWidth = shape == Shape.PREVIOUS || shape == Shape.NEXT ? 320f : 512f;
        switch (shape) {
            case PREVIOUS:
            case NEXT: data = STEP_BACKWARD; break;
            case SHUFFLE: data = SHUFFLE_PATH; break;
            case REPEAT: data = REPEAT_PATH; break;
            default: data = HEART_PATH;
        }
        path = parsePath(data);
    }

    @Override public void draw(Canvas canvas) {
        if (!GlowPlayback.useRoundedIcons() || path == null) {
            super.draw(canvas);
            return;
        }
        Rect bounds = getBounds();
        if (bounds.isEmpty()) return;
        int color = colors.getColorForState(getState(), colors.getDefaultColor());
        paint.setColor(color);
        paint.setAlpha(Math.round(Color.alpha(color) * (getDrawable().getAlpha() / 255f)));
        paint.setColorFilter(colorFilter);
        float scale = Math.min(bounds.width() / viewportWidth, bounds.height() / viewportHeight);
        float dx = bounds.left + (bounds.width() - viewportWidth * scale) / 2f;
        float dy = bounds.top + (bounds.height() - viewportHeight * scale) / 2f;
        canvas.save();
        canvas.translate(dx, dy);
        canvas.scale(scale, scale);
        if (shape == Shape.NEXT) {
            canvas.translate(viewportWidth, 0);
            canvas.scale(-1, 1);
        }
        canvas.drawPath(path, paint);
        canvas.restore();
    }

    @Override public void setTintList(ColorStateList tint) {
        super.setTintList(tint);
        colors = tint == null ? ColorStateList.valueOf(Color.WHITE) : tint;
        invalidateSelf();
    }

    @Override public boolean isStateful() { return colors.isStateful() || super.isStateful(); }

    @Override protected boolean onStateChange(int[] state) {
        boolean changed = super.onStateChange(state);
        invalidateSelf();
        return changed || colors.isStateful();
    }

    @Override public void setColorFilter(ColorFilter filter) {
        super.setColorFilter(filter);
        colorFilter = filter;
        invalidateSelf();
    }

    private static Path parsePath(String data) {
        Matcher matcher = TOKEN.matcher(data);
        ArrayList<String> tokens = new ArrayList<>();
        while (matcher.find()) tokens.add(matcher.group());
        Path out = new Path();
        int index = 0;
        char command = 0;
        char previousOperation = 0;
        float previousControlX = 0f, previousControlY = 0f;
        float x = 0f, y = 0f, startX = 0f, startY = 0f;
        while (index < tokens.size()) {
            String token = tokens.get(index);
            if (isCommand(token)) {
                command = token.charAt(0);
                index++;
                if (command == 'z' || command == 'Z') {
                    out.close(); x = startX; y = startY; command = 0; previousOperation = 'Z';
                    continue;
                }
            } else if (command == 0) {
                throw new IllegalArgumentException("Path data is missing a command");
            }
            boolean relative = Character.isLowerCase(command);
            char op = Character.toUpperCase(command);
            if (op == 'M' || op == 'L') {
                float nx = number(tokens, index++), ny = number(tokens, index++);
                if (relative) { nx += x; ny += y; }
                if (op == 'M') { out.moveTo(nx, ny); startX = nx; startY = ny; command = relative ? 'l' : 'L'; }
                else out.lineTo(nx, ny);
                x = nx; y = ny;
                previousOperation = op;
            } else if (op == 'C') {
                float x1 = number(tokens, index++), y1 = number(tokens, index++);
                float x2 = number(tokens, index++), y2 = number(tokens, index++);
                float nx = number(tokens, index++), ny = number(tokens, index++);
                if (relative) { x1 += x; y1 += y; x2 += x; y2 += y; nx += x; ny += y; }
                out.cubicTo(x1, y1, x2, y2, nx, ny); x = nx; y = ny;
                previousControlX = x2; previousControlY = y2; previousOperation = 'C';
            } else if (op == 'S') {
                float x1 = (previousOperation == 'C' || previousOperation == 'S') ? 2f * x - previousControlX : x;
                float y1 = (previousOperation == 'C' || previousOperation == 'S') ? 2f * y - previousControlY : y;
                float x2 = number(tokens, index++), y2 = number(tokens, index++);
                float nx = number(tokens, index++), ny = number(tokens, index++);
                if (relative) { x2 += x; y2 += y; nx += x; ny += y; }
                out.cubicTo(x1, y1, x2, y2, nx, ny); x = nx; y = ny;
                previousControlX = x2; previousControlY = y2; previousOperation = 'S';
            } else if (op == 'H') {
                float nx = number(tokens, index++); if (relative) nx += x; out.lineTo(nx, y); x = nx; previousOperation = 'H';
            } else if (op == 'V') {
                float ny = number(tokens, index++); if (relative) ny += y; out.lineTo(x, ny); y = ny; previousOperation = 'V';
            } else {
                throw new IllegalArgumentException("Unsupported Font Awesome path command: " + command);
            }
        }
        return out;
    }

    private static boolean isCommand(String token) { return token.length() == 1 && Character.isLetter(token.charAt(0)); }
    private static float number(ArrayList<String> tokens, int index) {
        if (index >= tokens.size() || isCommand(tokens.get(index))) throw new IllegalArgumentException("Incomplete Font Awesome path");
        return Float.parseFloat(tokens.get(index));
    }
}
