package app.smartlife.extension;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The GitHub mark, drawn from its SVG path so the extension needs no bundled resources.
 * Path data from Simple Icons (CC0), on a 24 x 24 view box.
 */
final class GitHubIcon extends Drawable {

    private static final float VIEW_BOX = 24f;

    private static final String PATH_DATA = "M12 .297c-6.63 0-12 5.373-12 12 0 5.303 3.438 9.8 "
            + "8.205 11.385.6.113.82-.258.82-.577 0-.285-.01-1.04-.015-2.04-3.338.724-4.042-1.61"
            + "-4.042-1.61C4.422 18.07 3.633 17.7 3.633 17.7c-1.087-.744.084-.729.084-.729 1.205"
            + ".084 1.838 1.236 1.838 1.236 1.07 1.835 2.809 1.305 3.495.998.108-.776.417-1.305"
            + ".76-1.605-2.665-.3-5.466-1.332-5.466-5.93 0-1.31.465-2.38 1.235-3.22-.135-.303"
            + "-.54-1.523.105-3.176 0 0 1.005-.322 3.3 1.23.96-.267 1.98-.399 3-.405 1.02.006 "
            + "2.04.138 3 .405 2.28-1.552 3.285-1.23 3.285-1.23.645 1.653.24 2.873.12 3.176.765"
            + ".84 1.23 1.91 1.23 3.22 0 4.61-2.805 5.625-5.475 5.92.42.36.81 1.096.81 2.22 0 "
            + "1.606-.015 2.896-.015 3.286 0 .315.21.69.825.57C20.565 22.092 24 17.592 24 12.297"
            + "c0-6.627-5.373-12-12-12";

    private static final Pattern TOKEN =
            Pattern.compile("[A-Za-z]|[-+]?(?:\\d*\\.\\d+|\\d+\\.?)(?:[eE][-+]?\\d+)?");

    private final Path path = parse(PATH_DATA);
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int size;

    GitHubIcon(int color, int sizePx) {
        paint.setColor(color);
        size = sizePx;
        setBounds(0, 0, sizePx, sizePx);
    }

    @Override
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        int save = canvas.save();
        canvas.translate(bounds.left, bounds.top);
        canvas.scale(bounds.width() / VIEW_BOX, bounds.height() / VIEW_BOX);
        canvas.drawPath(path, paint);
        canvas.restoreToCount(save);
    }

    @Override public int getIntrinsicWidth() { return size; }
    @Override public int getIntrinsicHeight() { return size; }
    @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); invalidateSelf(); }
    @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); invalidateSelf(); }
    @SuppressWarnings("deprecation")
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }

    /** A minimal SVG path parser: M, L, H, V, C, S and Z, absolute and relative. */
    private static Path parse(String data) {
        List<String> tokens = new ArrayList<>();
        Matcher m = TOKEN.matcher(data);
        while (m.find()) tokens.add(m.group());

        Path p = new Path();
        float x = 0, y = 0, startX = 0, startY = 0, ctrlX = 0, ctrlY = 0;
        char cmd = 'M';
        char last = ' ';
        int i = 0;
        while (i < tokens.size()) {
            String t = tokens.get(i);
            if (Character.isLetter(t.charAt(0))) {
                cmd = t.charAt(0);
                i++;
                if (cmd == 'Z' || cmd == 'z') {
                    p.close();
                    x = startX;
                    y = startY;
                    last = cmd;
                    continue;
                }
            }
            boolean rel = Character.isLowerCase(cmd);
            float ox = rel ? x : 0, oy = rel ? y : 0;
            switch (Character.toUpperCase(cmd)) {
                case 'M':
                    x = ox + num(tokens, i++);
                    y = oy + num(tokens, i++);
                    p.moveTo(x, y);
                    startX = x;
                    startY = y;
                    // Further pairs after a move are line-tos.
                    cmd = rel ? 'l' : 'L';
                    break;
                case 'L':
                    x = ox + num(tokens, i++);
                    y = oy + num(tokens, i++);
                    p.lineTo(x, y);
                    break;
                case 'H':
                    x = ox + num(tokens, i++);
                    p.lineTo(x, y);
                    break;
                case 'V':
                    y = oy + num(tokens, i++);
                    p.lineTo(x, y);
                    break;
                case 'C': {
                    float x1 = ox + num(tokens, i++), y1 = oy + num(tokens, i++);
                    ctrlX = ox + num(tokens, i++);
                    ctrlY = oy + num(tokens, i++);
                    x = ox + num(tokens, i++);
                    y = oy + num(tokens, i++);
                    p.cubicTo(x1, y1, ctrlX, ctrlY, x, y);
                    break;
                }
                case 'S': {
                    char prev = Character.toUpperCase(last);
                    float x1 = prev == 'C' || prev == 'S' ? 2 * x - ctrlX : x;
                    float y1 = prev == 'C' || prev == 'S' ? 2 * y - ctrlY : y;
                    ctrlX = ox + num(tokens, i++);
                    ctrlY = oy + num(tokens, i++);
                    x = ox + num(tokens, i++);
                    y = oy + num(tokens, i++);
                    p.cubicTo(x1, y1, ctrlX, ctrlY, x, y);
                    break;
                }
                default:
                    // Unsupported command: stop rather than draw garbage.
                    return p;
            }
            last = cmd;
        }
        return p;
    }

    private static float num(List<String> tokens, int index) {
        return Float.parseFloat(tokens.get(index));
    }
}
