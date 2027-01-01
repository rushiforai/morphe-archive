package app.voidhack.extension.applemusic.lyrics;

import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Shader;
import android.view.View;

public final class LyricsMask {
    private LyricsMask() {}

    public static void setGradient(View view, Paint paint, float x0, float y0, float x1, float y1,
            int[] colors, float[] stops, Shader.TileMode tile) {
        if (view.isHardwareAccelerated() && LyricsBlur.useHighlightMask(view.getContext())
                && tile == Shader.TileMode.CLAMP && x0 == 0f && x1 > 0f && y0 == y1
                && colors.length == 4 && colors[0] == colors[1] && colors[2] == colors[3]) {
            int from = colors[0], to = colors[3];
            // DST_IN reads only the mask's alpha.
            if (from == to) {
                paint.setShader(null);
                paint.setAlpha(from >>> 24);
                return;
            }
            if (stops != null && stops.length == 4 && stops[0] == 0f && stops[3] == 1f
                    && stops[1] >= 0f && stops[1] < stops[2] && stops[2] <= 1f) {
                Shader current = paint.getShader();
                Highlight highlight;
                if (current instanceof Highlight && ((Highlight) current).from == from
                        && ((Highlight) current).to == to) {
                    highlight = (Highlight) current;
                } else {
                    highlight = new Highlight(from, to);
                }
                highlight.position(x1, stops[1], stops[2]);
                paint.setAlpha(255);
                paint.setShader(highlight);
                return;
            }
        }
        paint.setAlpha(255);
        paint.setShader(new LinearGradient(x0, y0, x1, y1, colors, stops, tile));
    }

    // The two flat ends of the four-stop mask are the clamped ends of this gradient.
    private static final class Highlight extends LinearGradient {
        final int from, to;
        private final Matrix transform = new Matrix();

        Highlight(int from, int to) {
            super(0f, 0f, 1f, 0f, from, to, Shader.TileMode.CLAMP);
            this.from = from;
            this.to = to;
        }

        void position(float width, float start, float end) {
            transform.setScale(width * (end - start), 1f);
            transform.postTranslate(width * start, 0f);
            setLocalMatrix(transform);
        }
    }
}
