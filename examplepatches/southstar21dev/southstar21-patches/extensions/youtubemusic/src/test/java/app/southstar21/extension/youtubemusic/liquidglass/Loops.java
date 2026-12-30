package app.southstar21.extension.youtubemusic.liquidglass;

import static org.junit.Assert.assertTrue;

import app.southstar21.extension.shared.liquidglass.Goo;
import java.util.ArrayList;
import java.util.List;

/** Reads an outline back: its loops as points, their size, and whether they are smooth. */
final class Loops implements Goo.Outline {
    final List<List<float[]>> loops = new ArrayList<>();
    private List<float[]> now;

    static Loops of(Goo goo, float grow, float cell) {
        Loops out = new Loops();
        int n = goo.trace(out, grow, cell);
        assertTrue("loops " + n + " drawn " + out.loops.size(), n == out.loops.size());
        return out;
    }

    @Override
    public void moveTo(float x, float y) {
        now = new ArrayList<>();
        loops.add(now);
        point(x, y);
    }

    @Override
    public void quadTo(float cx, float cy, float x, float y) {
        float[] from = now.get(now.size() - 1);
        point(from[0] * 0.25f + cx * 0.5f + x * 0.25f, from[1] * 0.25f + cy * 0.5f + y * 0.25f);
        point(x, y);
    }

    @Override
    public void close() {
        float[] a = now.get(0), b = now.get(now.size() - 1);
        assertTrue("an open loop", Math.hypot(a[0] - b[0], a[1] - b[1]) < 0.01);
    }

    private void point(float x, float y) {
        assertTrue("not a number", !Float.isNaN(x) && !Float.isInfinite(x) && !Float.isNaN(y) && !Float.isInfinite(y));
        now.add(new float[]{x, y});
    }

    /** Along the outline, 3 px at a time, it never turns by more than {@code degrees}: no spikes, no creases. */
    final float[] at = new float[2];

    float sharpest() {
        float worst = 0f;
        for (List<float[]> loop : loops) {
            List<float[]> even = new ArrayList<>();
            float[] last = null;
            for (float[] p : loop) {
                if (last == null || Math.hypot(p[0] - last[0], p[1] - last[1]) >= 8) {
                    even.add(p);
                    last = p;
                }
            }
            int n = even.size();
            for (int i = 0; i < n && n > 6; i++) {
                float[] a = even.get(i), b = even.get((i + 1) % n), c = even.get((i + 2) % n);
                // The last step around may be a short one, whose direction says little.
                if (Math.hypot(b[0] - a[0], b[1] - a[1]) < 6 || Math.hypot(c[0] - b[0], c[1] - b[1]) < 6) continue;
                double t = Math.atan2(c[1] - b[1], c[0] - b[0]) - Math.atan2(b[1] - a[1], b[0] - a[0]);
                while (t > Math.PI) t -= 2 * Math.PI;
                while (t < -Math.PI) t += 2 * Math.PI;
                float turn = (float) Math.toDegrees(Math.abs(t));
                if (turn > worst) {
                    worst = turn;
                    at[0] = b[0];
                    at[1] = b[1];
                }
            }
        }
        return worst;
    }

    float area() {
        float sum = 0f;
        for (List<float[]> loop : loops) {
            for (int i = 0; i < loop.size(); i++) {
                float[] a = loop.get(i), b = loop.get((i + 1) % loop.size());
                sum += (a[0] * b[1] - b[0] * a[1]) / 2f;
            }
        }
        return Math.abs(sum);
    }
}
