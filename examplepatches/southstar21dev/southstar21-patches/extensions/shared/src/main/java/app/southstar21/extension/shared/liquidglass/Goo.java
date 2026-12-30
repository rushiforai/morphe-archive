package app.southstar21.extension.shared.liquidglass;

import java.util.Arrays;

/**
 * Shapes of one liquid: capsules whose edges flow into each other (a smooth union), and the one
 * outline around them. The glass is drawn with it while pieces are joined: the shader gets the
 * shapes themselves ({@link #SHADER}), painted glass gets the outline ({@link #trace}).
 * <p>
 * Plain numbers in px, nothing of Android's. Every array is kept and grows only when it has to,
 * so filling and tracing it on each frame allocates nothing.
 */
public final class Goo {
    /** The most shapes at once: three pieces, two necks of up to two stubs each, one to spare. */
    public static final int MAX = 8;

    /** Where the outline goes, one closed loop after the other. */
    public interface Outline {
        void moveTo(float x, float y);

        void quadTo(float cx, float cy, float x, float y);

        void close();
    }

    public int count;
    /** Per shape: center x and y, half width and half height. */
    public final float[] box = new float[4 * MAX];
    /** Per shape: scale x and y, how far it reaches for the ones before it, and its fill. */
    public final float[] look = new float[4 * MAX];
    /** Per shape: how much its ends are squared off, 0 for a capsule and 1 for sharp corners. */
    public final float[] flat = new float[MAX];

    public void clear() {
        count = 0;
    }

    /**
     * Adds a capsule (a circle when as wide as tall).
     *
     * @param reach how far it flows into the shapes added before it, px; 0 only overlaps them
     */
    public void add(float cx, float cy, float halfWidth, float halfHeight, float sx, float sy, float reach, float fill) {
        if (count >= MAX || !(halfWidth > 0.5f) || !(halfHeight > 0.5f) || !(sx > 0f) || !(sy > 0f)) return;
        flat[count] = 0f;
        int i = 4 * count++;
        box[i] = cx;
        box[i + 1] = cy;
        box[i + 2] = halfWidth;
        box[i + 3] = halfHeight;
        look[i] = sx;
        look[i + 1] = sy;
        look[i + 2] = Math.max(0f, reach);
        look[i + 3] = fill;
    }

    public void add(float cx, float cy, float halfWidth, float halfHeight, float reach, float fill) {
        add(cx, cy, halfWidth, halfHeight, 1f, 1f, reach, fill);
    }

    /** Squares off the ends of the shape added last (see {@link #flat}); 0 leaves it a capsule. */
    public void squared(float by) {
        if (count > 0) flat[count - 1] = Math.max(0f, Math.min(1f, by));
    }

    /** From (x, y) to the edge of the whole, px: negative inside. As {@link #SHADER} works it out. */
    public float distance(float x, float y) {
        float d = 1e4f;
        for (int n = 0, i = 0; n < count; n++, i += 4) {
            float sx = look[i], sy = look[i + 1], k = look[i + 2];
            float hw = box[i + 2], hh = box[i + 3], r = Math.min(hw, hh) * (1f - flat[n]);
            float qx = Math.abs((x - box[i]) / sx) - hw + r, qy = Math.abs((y - box[i + 1]) / sy) - hh + r;
            float ox = Math.max(qx, 0f), oy = Math.max(qy, 0f);
            float e = ox == 0f ? oy : oy == 0f ? ox : (float) Math.sqrt(ox * ox + oy * oy);
            e = (e + Math.min(Math.max(qx, qy), 0f) - r) * Math.min(sx, sy);
            float h = k > 0f ? Math.max(k - Math.abs(d - e), 0f) / k : 0f;
            d = Math.min(d, e) - h * h * k * 0.25f;
        }
        return d;
    }

    /**
     * The same distance in AGSL: {@code goo(p)}, with the shapes in the uniforms {@code gooBox}
     * and {@code gooLook}, their number in {@code gooCount}, and
     * {@link #flat} in {@code gooFlat} (left alone, every shape is a capsule).
     */
    public static final String SHADER =
            "uniform float4 gooBox[" + MAX + "];\n" +
            "uniform float4 gooLook[" + MAX + "];\n" +
            "uniform float gooFlat[" + MAX + "];\n" +
            "uniform float gooCount;\n" +
            "float gooBar(float2 p, float4 b, float4 l, float squared) {\n" +
            "  float r = min(b.z, b.w) * (1.0 - squared);\n" +
            "  float2 q = abs((p - b.xy) / l.xy) - b.zw + r;\n" +
            "  return (length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r) * min(l.x, l.y);\n" +
            "}\n" +
            "float gooDrop(float2 p, float4 b, float4 l) {\n" +
            "  return gooBar(p, b, l, 0.0);\n" +
            "}\n" +
            "float goo(float2 p) {\n" +
            "  float d = 10000.0;\n" +
            "  for (int i = 0; i < " + MAX + "; i++) {\n" +
            "    if (float(i) < gooCount) {\n" +
            "      float e = gooBar(p, gooBox[i], gooLook[i], gooFlat[i]);\n" +
            "      float k = gooLook[i].z;\n" +
            "      float h = k > 0.0 ? max(k - abs(d - e), 0.0) / k : 0.0;\n" +
            "      d = min(d, e) - h * h * k * 0.25;\n" +
            "    }\n" +
            "  }\n" +
            "  return d;\n" +
            "}\n";

    // region Bounds

    public float left, top, right, bottom;

    /** Works out the box around the whole, bulges included, into {@link #left} and the others. */
    public boolean measure() {
        left = top = Float.MAX_VALUE;
        right = bottom = -Float.MAX_VALUE;
        float bulge = 0f;
        for (int n = 0, i = 0; n < count; n++, i += 4) {
            float w = box[i + 2] * look[i], h = box[i + 3] * look[i + 1];
            left = Math.min(left, box[i] - w);
            right = Math.max(right, box[i] + w);
            top = Math.min(top, box[i + 1] - h);
            bottom = Math.max(bottom, box[i + 1] + h);
            // Two edges meeting swell by at most a quarter of the reach.
            bulge += look[i + 2] * 0.25f;
        }
        left -= bulge;
        top -= bulge;
        right += bulge;
        bottom += bulge;
        return count > 0 && right > left && bottom > top;
    }

    // endregion

    // region Outline

    private float[] grid = new float[0];
    /** Per grid edge the outline crosses: the crossing after it plus one, 0 for none; and where it is. */
    private int[] next = new int[0];
    private float[] px = new float[0], py = new float[0];
    private int[] crossed = new int[64];
    private int crossings;
    private int cols, rows;
    private float gridX, gridY, step;

    /**
     * Traces the outline: the grid the shapes lie on is walked cell by cell, the edge is found
     * between each corner inside and its neighbour outside, and a curve is drawn through what's
     * found.
     *
     * @param grow how far outside the edge to go, px (a shadow's outline); negative for inside
     * @param cell the grid's step, px: about 4 dp follows a round end to a fraction of a pixel
     * @return the number of loops: 1 while everything is joined
     */
    public int trace(Outline out, float grow, float cell) {
        if (!measure() || !(cell > 0f)) return 0;
        step = cell;
        float margin = Math.max(0f, grow) + 1.5f * step;
        gridX = left - margin;
        gridY = top - margin;
        cols = (int) Math.ceil((right + margin - gridX) / step) + 1;
        rows = (int) Math.ceil((bottom + margin - gridY) / step) + 1;
        // Never a runaway grid, whatever the numbers were.
        if (cols < 2 || rows < 2 || (long) cols * rows > 60_000) return 0;
        int size = cols * rows;
        if (grid.length < size) grid = new float[size];
        if (next.length < 2 * size) {
            next = new int[2 * size];
            px = new float[2 * size];
            py = new float[2 * size];
        }
        fill(grow);
        crossings = 0;
        for (int j = 0; j < rows - 1; j++) {
            for (int i = 0; i < cols - 1; i++) cell(i, j);
        }
        int loops = 0;
        for (int c = 0; c < crossings; c++) {
            int start = crossed[c];
            if (next[start] == 0) continue;
            if (loop(out, start)) loops++;
        }
        // Only what was used is wiped, for the next frame.
        for (int c = 0; c < crossings; c++) next[crossed[c]] = 0;
        return loops;
    }

    /** The distance at each grid point; far from the edge only its sign is right, which is all it takes. */
    private void fill(float grow) {
        for (int j = 0; j < rows; j++) {
            float y = gridY + j * step;
            int at = j * cols;
            for (int i = 0; i < cols; ) {
                float d = distance(gridX + i * step, y) - grow;
                grid[at + i++] = d;
                // The edge is at least this far away: the points before it are on the same side.
                int skip = (int) (Math.abs(d) / step) - 2;
                if (skip > 0) {
                    int end = Math.min(cols, i + skip);
                    Arrays.fill(grid, at + i, at + end, d);
                    i = end;
                }
            }
        }
    }

    private int across(int i, int j) {
        return j * cols + i;
    }

    private int down(int i, int j) {
        return cols * rows + j * cols + i;
    }

    /** Joins the crossings of one cell, the inside always on the same hand. */
    private void cell(int i, int j) {
        int at = j * cols + i;
        float a = grid[at], b = grid[at + 1], c = grid[at + cols + 1], d = grid[at + cols];
        int mask = (a < 0f ? 1 : 0) | (b < 0f ? 2 : 0) | (c < 0f ? 4 : 0) | (d < 0f ? 8 : 0);
        if (mask == 0 || mask == 15) return;
        int top = across(i, j), right = down(i + 1, j), bottom = across(i, j + 1), left = down(i, j);
        switch (mask) {
            case 1: join(top, left); break;
            case 2: join(right, top); break;
            case 3: join(right, left); break;
            case 4: join(bottom, right); break;
            case 6: join(bottom, top); break;
            case 7: join(bottom, left); break;
            case 8: join(left, bottom); break;
            case 9: join(top, bottom); break;
            case 11: join(right, bottom); break;
            case 12: join(left, right); break;
            case 13: join(top, right); break;
            case 14: join(left, top); break;
            // Two opposite corners: joined through the middle or not, as the middle says.
            case 5:
                if (a + b + c + d < 0f) {
                    join(top, right);
                    join(bottom, left);
                } else {
                    join(top, left);
                    join(bottom, right);
                }
                break;
            default:
                if (a + b + c + d < 0f) {
                    join(right, bottom);
                    join(left, top);
                } else {
                    join(right, top);
                    join(left, bottom);
                }
                break;
        }
    }

    private void join(int from, int to) {
        cross(from);
        next[from] = to + 1;
        if (crossings == crossed.length) crossed = Arrays.copyOf(crossed, crossings * 2);
        crossed[crossings++] = from;
    }

    /** Where the edge crosses the grid edge {@code e}. */
    private void cross(int e) {
        int size = cols * rows;
        boolean vertical = e >= size;
        int at = vertical ? e - size : e;
        int i = at % cols, j = at / cols;
        float a = grid[at], b = grid[vertical ? at + cols : at + 1];
        float t = a / (a - b);
        if (!(t >= 0f && t <= 1f)) t = 0.5f;
        px[e] = gridX + (i + (vertical ? 0f : t)) * step;
        py[e] = gridY + (j + (vertical ? t : 0f)) * step;
    }

    /** Draws the loop through {@code start}: curves from middle to middle, bent towards each crossing. */
    private boolean loop(Outline out, int start) {
        int e = start, second = next[start] - 1;
        if (second < 0) return false;
        out.moveTo((px[start] + px[second]) / 2f, (py[start] + py[second]) / 2f);
        do {
            int n = next[e] - 1;
            next[e] = 0;
            if (n < 0) break;
            int after = next[n] - 1;
            if (after < 0) after = n == start ? second : start;
            out.quadTo(px[n], py[n], (px[n] + px[after]) / 2f, (py[n] + py[after]) / 2f);
            e = n;
        } while (e != start);
        out.close();
        return true;
    }

    // endregion
}
