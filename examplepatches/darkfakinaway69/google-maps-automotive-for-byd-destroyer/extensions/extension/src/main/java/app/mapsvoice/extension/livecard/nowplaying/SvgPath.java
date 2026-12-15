package app.mapsvoice.extension.livecard.nowplaying;

import android.graphics.Path;

/**
 * An SVG path ("d" attribute), read once into its commands and numbers, drawn into a {@link Path}: the commands
 * Material Symbols use (M L H V C S Q T Z, absolute and relative; no arcs). Two paths with the same commands (a
 * symbol's outline and filled forms from the Material Symbols font, whose fill axis needs them alike) can be blended
 * ({@link #blend}), the way Material animates a symbol filling in.
 */
final class SvgPath {
    /** The commands, one per entry; '#' marks a number (taken in order from {@link #nums}). */
    private final char[] tokens;
    private final float[] nums;

    private SvgPath(char[] tokens, float[] nums) {
        this.tokens = tokens;
        this.nums = nums;
    }

    static SvgPath read(String d) {
        StringBuilder t = new StringBuilder();
        java.util.ArrayList<Float> n = new java.util.ArrayList<>();
        int i = 0;
        while (i < d.length()) {
            char c = d.charAt(i);
            if (c == ' ' || c == ',' || c == '\n' || c == '\t') {
                i++;
            } else if (Character.isLetter(c)) {
                t.append(c);
                i++;
            } else {
                int start = i;
                if (c == '-' || c == '+') i++;
                boolean dot = false;
                while (i < d.length()) {
                    char x = d.charAt(i);
                    if (Character.isDigit(x)) i++;
                    else if (x == '.' && !dot) {
                        dot = true;
                        i++;
                    } else break;
                }
                if (i == start) throw new IllegalArgumentException("SVG path: " + c);
                t.append('#');
                n.add(Float.parseFloat(d.substring(start, i)));
            }
        }
        float[] nums = new float[n.size()];
        for (int k = 0; k < nums.length; k++) nums[k] = n.get(k);
        return new SvgPath(t.toString().toCharArray(), nums);
    }

    static Path parse(String d) {
        Path p = new Path();
        read(d).draw(p, null, 0f);
        return p;
    }

    /** Whether this and [other] can be blended (the same commands). */
    boolean blends(SvgPath other) {
        return other != null && java.util.Arrays.equals(tokens, other.tokens);
    }

    /** This path [t] of the way to [other] (0 = this, 1 = other), into [out]; they must {@link #blends} alike. */
    void blend(SvgPath other, float t, Path out) {
        out.rewind();
        draw(out, other.nums, t);
    }

    private void draw(Path p, float[] to, float t) {
        float x = 0, y = 0, startX = 0, startY = 0, ctrlX = 0, ctrlY = 0;
        char cmd = 0, last = 0;
        int ti = 0;
        int[] ni = {0};
        while (ti < tokens.length) {
            char c = tokens[ti];
            if (c != '#') {
                cmd = c;
                ti++;
                if (Character.toUpperCase(cmd) == 'Z') {
                    p.close();
                    x = startX;
                    y = startY;
                    last = cmd;
                    continue;
                }
            } else if (cmd == 'M') {
                cmd = 'L';   // numbers after a move are lines
            } else if (cmd == 'm') {
                cmd = 'l';
            }
            boolean rel = Character.isLowerCase(cmd);
            float ox = rel ? x : 0, oy = rel ? y : 0;
            int count;
            switch (Character.toUpperCase(cmd)) {
                case 'M':
                    x = ox + num(ni, to, t);
                    y = oy + num(ni, to, t);
                    p.moveTo(x, y);
                    startX = x;
                    startY = y;
                    count = 2;
                    break;
                case 'L':
                    x = ox + num(ni, to, t);
                    y = oy + num(ni, to, t);
                    p.lineTo(x, y);
                    count = 2;
                    break;
                case 'H':
                    x = ox + num(ni, to, t);
                    p.lineTo(x, y);
                    count = 1;
                    break;
                case 'V':
                    y = oy + num(ni, to, t);
                    p.lineTo(x, y);
                    count = 1;
                    break;
                case 'C': {
                    float x1 = ox + num(ni, to, t), y1 = oy + num(ni, to, t);
                    float x2 = ox + num(ni, to, t), y2 = oy + num(ni, to, t);
                    x = ox + num(ni, to, t);
                    y = oy + num(ni, to, t);
                    p.cubicTo(x1, y1, x2, y2, x, y);
                    ctrlX = x2;
                    ctrlY = y2;
                    count = 6;
                    break;
                }
                case 'S': {
                    boolean after = "CcSs".indexOf(last) >= 0;
                    float x1 = after ? 2 * x - ctrlX : x, y1 = after ? 2 * y - ctrlY : y;
                    float x2 = ox + num(ni, to, t), y2 = oy + num(ni, to, t);
                    x = ox + num(ni, to, t);
                    y = oy + num(ni, to, t);
                    p.cubicTo(x1, y1, x2, y2, x, y);
                    ctrlX = x2;
                    ctrlY = y2;
                    count = 4;
                    break;
                }
                case 'Q': {
                    float x1 = ox + num(ni, to, t), y1 = oy + num(ni, to, t);
                    x = ox + num(ni, to, t);
                    y = oy + num(ni, to, t);
                    p.quadTo(x1, y1, x, y);
                    ctrlX = x1;
                    ctrlY = y1;
                    count = 4;
                    break;
                }
                case 'T': {
                    boolean after = "QqTt".indexOf(last) >= 0;
                    float x1 = after ? 2 * x - ctrlX : x, y1 = after ? 2 * y - ctrlY : y;
                    x = ox + num(ni, to, t);
                    y = oy + num(ni, to, t);
                    p.quadTo(x1, y1, x, y);
                    ctrlX = x1;
                    ctrlY = y1;
                    count = 2;
                    break;
                }
                default:
                    throw new IllegalArgumentException("SVG path command " + cmd);
            }
            ti += count;   // the numbers just used
            last = cmd;
        }
    }

    private float num(int[] ni, float[] to, float t) {
        int k = ni[0]++;
        float a = nums[k];
        return to == null ? a : a + (to[k] - a) * t;
    }
}
