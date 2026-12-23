package app.morphe.extension.syncforreddit.ui.expressive;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * The sort chip as Material 3 Expressive's split button, where chosen: a 2dp cut in the screen's
 * color parts the sort from the arrow at the chip's end, so it reads as two joined buttons.
 */
final class SplitSort {
    private SplitSort() {}

    private static final String CHIP = "chip_sort";

    private static final Map<View, Drawable> had = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    static boolean nothingWorn() {
        return had.isEmpty();
    }

    static void dress(View root, boolean on, boolean dark, float density) {
        for (View chip : ExpressiveLook.all(root, CHIP)) {
            Drawable now = chip.getForeground();
            if (on) {
                if (now instanceof Cut) {
                    ((Cut) now).color(Colors.surface(dark));
                    continue;
                }
                if (!had.containsKey(chip)) had.put(chip, now);
                Cut cut = new Cut(chip, density);
                cut.color(Colors.surface(dark));
                chip.setForeground(cut);
            } else if (had.containsKey(chip)) {
                chip.setForeground(had.remove(chip));
            }
        }
    }

    /** How far in from the chip's end its arrow begins. */
    private static final float ARROW_DP = 23f;

    private static final class Cut extends Drawable {
        private final Paint paint = new Paint();
        private final java.lang.ref.WeakReference<View> chip;
        private final float density;

        Cut(View chip, float density) {
            this.chip = new java.lang.ref.WeakReference<>(chip);
            this.density = density;
        }

        void color(int color) {
            if (paint.getColor() != color) {
                paint.setColor(color);
                invalidateSelf();
            }
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            Rect bounds = getBounds();
            // Midway between the end of the words and the arrow, which takes its 18dp and a
            // little padding at the chip's end. A fixed distance from the end cut through the
            // last letter of a short sort such as Hot.
            float arrow = bounds.right - ARROW_DP * density;
            float words = wordsEnd();
            // A chip whose words reach where the arrow would be has no arrow: a search's sort,
            // which Sync draws without one. A cut there went through the last letter.
            if (!Float.isNaN(words) && words > arrow - density) return;
            float at = Float.isNaN(words) ? arrow - 2 * density : (words + arrow) / 2f;
            canvas.drawRect(at - density, bounds.top, at + density, bounds.bottom, paint);
        }

        /** Where the chip's words end, in its own coordinates, or nothing where unknown. */
        private float wordsEnd() {
            View view = chip.get();
            if (!(view instanceof android.widget.TextView)) return Float.NaN;
            android.widget.TextView text = (android.widget.TextView) view;
            android.text.Layout layout = text.getLayout();
            if (layout == null || layout.getLineCount() == 0) return Float.NaN;
            return text.getTotalPaddingLeft() + layout.getLineRight(0) - text.getScrollX();
        }

        @Override
        public void setAlpha(int alpha) {}

        @Override
        public void setColorFilter(@Nullable ColorFilter filter) {}

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
