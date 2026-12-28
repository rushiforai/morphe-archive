package app.spotifybyd.extension.widget;

import android.graphics.Path;

import java.util.HashMap;
import java.util.Map;

/** Material icons (Apache 2.0) as 24 x 24 paths. */
final class Icons {
    static final String PLAY = "M8 5v14l11-7z";
    static final String PAUSE = "M6 19h4V5H6v14zm8-14v14h4V5h-4z";
    static final String NEXT = "M6 18l8.5-6L6 6v12zM16 6v12h2V6h-2z";
    static final String PREVIOUS = "M6 6h2v12H6zm3.5 6l8.5 6V6z";
    static final String LIKED = "M1 21h4V9H1v12zm22-11c0-1.1-.9-2-2-2h-6.31l.95-4.57.03-.32c0-.41-.17-.79-.44-1.06L14.17 1 7.59 7.59C7.22 7.95 7 8.45 7 9v10c0 1.1.9 2 2 2h9c.83 0 1.54-.5 1.84-1.22l3.02-7.05c.09-.23.14-.47.14-.73v-2z";
    static final String LIKE = "M9 21h9c.83 0 1.54-.5 1.84-1.22l3.02-7.05c.09-.23.14-.47.14-.73v-2c0-1.1-.9-2-2-2h-6.31l.95-4.57.03-.32c0-.41-.17-.79-.44-1.06L14.17 1 7.58 7.59C7.22 7.95 7 8.45 7 9v10c0 1.1.9 2 2 2zM9 9l4.34-4.34L12 10h9v2l-3 7H9V9zM1 9h4v12H1z";
    static final String SHUFFLE = "M10.59 9.17L5.41 4 4 5.41l5.17 5.17 1.42-1.41zM14.5 4l2.04 2.04L4 18.59 5.41 20 17.96 7.46 20 9.5V4h-5.5zm.33 9.41l-1.41 1.41 3.13 3.13L14.5 20H20v-5.5l-2.04 2.04-3.13-3.13z";
    static final String REPEAT = "M7 7h10v3l4-4-4-4v3H5v6h2V7zm10 10H7v-3l-4 4 4 4v-3h12v-6h-2v4z";
    static final String REPEAT_ONE = "M7 7h10v3l4-4-4-4v3H5v6h2V7zm10 10H7v-3l-4 4 4 4v-3h12v-6h-2v4zm-4-2V9h-1l-2 1v1h1.5v4H13z";
    static final String QUEUE = "M15 6H3v2h12V6zm0 4H3v2h12v-2zM3 16h8v-2H3v2zM17 6v8.18c-.31-.11-.65-.18-1-.18-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3V8h3V6h-5z";
    static final String NOTE = "M12 3v10.55c-.59-.34-1.27-.55-2-.55-2.21 0-4 1.79-4 4s1.79 4 4 4 4-1.79 4-4V7h4V3h-6z";

    private static final Map<String, Path> MADE = new HashMap<>();

    static synchronized Path path(String data) {
        Path p = MADE.get(data);
        if (p == null) MADE.put(data, p = parse(data));
        return p;
    }

    /** The part of SVG's path language that the icons above use. */
    private static Path parse(String d) {
        Path p = new Path();
        int[] at = {0};
        char command = 'M';
        float x = 0, y = 0, startX = 0, startY = 0, controlX = 0, controlY = 0;
        while (skip(d, at)) {
            if (Character.isLetter(d.charAt(at[0]))) command = d.charAt(at[0]++);
            boolean relative = Character.isLowerCase(command);
            float fromX = relative ? x : 0, fromY = relative ? y : 0;
            switch (Character.toUpperCase(command)) {
                case 'M':
                    startX = x = fromX + number(d, at);
                    startY = y = fromY + number(d, at);
                    p.moveTo(x, y);
                    command = relative ? 'l' : 'L';
                    break;
                case 'L':
                    x = fromX + number(d, at);
                    y = fromY + number(d, at);
                    p.lineTo(x, y);
                    break;
                case 'H':
                    x = fromX + number(d, at);
                    p.lineTo(x, y);
                    break;
                case 'V':
                    y = fromY + number(d, at);
                    p.lineTo(x, y);
                    break;
                case 'C':
                case 'S': {
                    float x1 = 2 * x - controlX, y1 = 2 * y - controlY;
                    if (Character.toUpperCase(command) == 'C') {
                        x1 = fromX + number(d, at);
                        y1 = fromY + number(d, at);
                    }
                    controlX = fromX + number(d, at);
                    controlY = fromY + number(d, at);
                    x = fromX + number(d, at);
                    y = fromY + number(d, at);
                    p.cubicTo(x1, y1, controlX, controlY, x, y);
                    continue;
                }
                case 'Z':
                    p.close();
                    x = startX;
                    y = startY;
                    break;
                default:
                    throw new IllegalArgumentException(d);
            }
            controlX = x;
            controlY = y;
        }
        return p;
    }

    private static boolean skip(String d, int[] at) {
        while (at[0] < d.length() && (d.charAt(at[0]) == ' ' || d.charAt(at[0]) == ',')) at[0]++;
        return at[0] < d.length();
    }

    private static float number(String d, int[] at) {
        skip(d, at);
        int from = at[0];
        boolean point = false;
        while (at[0] < d.length()) {
            char c = d.charAt(at[0]);
            if (c == '-' && at[0] > from || c == '.' && point || c != '-' && c != '.' && !Character.isDigit(c)) break;
            point |= c == '.';
            at[0]++;
        }
        return Float.parseFloat(d.substring(from, at[0]));
    }
}
