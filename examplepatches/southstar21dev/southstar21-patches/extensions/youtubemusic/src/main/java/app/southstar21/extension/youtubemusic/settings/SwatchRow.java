package app.southstar21.extension.youtubemusic.settings;

import android.content.Context;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * Colors side by side, each with its name under it. No name breaks in the middle of a word: in some
 * languages one is wider than its share of the row. They all get a little smaller then, or its
 * column takes room from the short names' ones.
 */
final class SwatchRow extends LinearLayout {
    /**
     * The names' size, the smallest one with equal columns, and the smallest one at all, for text at
     * its normal size: with a larger one on the phone, that's as small as it would be then.
     */
    private static final float SP = 12f, EVEN_SP = 10.5f, LEAST_SP = 9f, STEP = 0.5f;

    private final List<TextView> names = new ArrayList<>();
    /** No column gets narrower than its color. */
    private final int least;
    private int fitted = -1;

    SwatchRow(Context context, int swatch) {
        super(context);
        least = swatch;
    }

    void add(View column, TextView name) {
        // Two words may go under each other, as "Dark gray" does.
        name.setMaxLines(words(name).length > 1 ? 2 : 1);
        name.setEllipsize(TextUtils.TruncateAt.END);
        names.add(name);
        addView(column, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int room = MeasureSpec.getSize(widthSpec) - getPaddingLeft() - getPaddingRight();
        if (room > 0 && room != fitted && !names.isEmpty()) {
            fitted = room;
            fit(room);
        }
        super.onMeasure(widthSpec, heightSpec);
    }

    private void fit(int room) {
        float[] widths = new float[names.size()];
        int beside = 0;
        for (int i = 0; i < widths.length; i++) {
            TextView name = names.get(i);
            TextPaint paint = new TextPaint(name.getPaint());
            paint.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, SP, getResources().getDisplayMetrics()));
            widths[i] = widest(words(name), paint::measureText);
            // A pixel more: a text's own measuring rounds up.
            beside = name.getPaddingLeft() + name.getPaddingRight() + 1;
        }
        // On a narrow phone, equal columns are all there is room for.
        float least = Math.min(this.least, room / (float) widths.length);
        float size = size(widths, beside, least, room, LEAST_SP / Math.max(1f, getResources().getConfiguration().fontScale));
        float[] columns = columns(widths, beside, least, room, size);
        for (int i = 0; i < widths.length; i++) {
            names.get(i).setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
            LayoutParams lp = (LayoutParams) ((View) names.get(i).getParent()).getLayoutParams();
            lp.width = 0;
            lp.weight = columns[i];
        }
    }

    private static String[] words(TextView name) {
        return name.getText().toString().trim().split("\\s+");
    }

    interface Measure {
        float of(String text);
    }

    /** How wide a name is: on one line, or split over two where that's narrowest. */
    static float widest(String[] words, Measure measure) {
        float best = measure.of(String.join(" ", words));
        for (int i = 1; i < words.length; i++) {
            float first = measure.of(String.join(" ", java.util.Arrays.copyOfRange(words, 0, i)));
            float second = measure.of(String.join(" ", java.util.Arrays.copyOfRange(words, i, words.length)));
            best = Math.min(best, Math.max(first, second));
        }
        return best;
    }

    /** The names' size: {@code widths} are theirs at {@link #SP}, {@code beside} is the room around each. */
    static float size(float[] widths, float beside, float least, float room, float smallest) {
        for (float size = SP; size >= EVEN_SP; size -= STEP) if (even(widths, beside, room, size)) return size;
        for (float size = SP; size > smallest; size -= STEP) if (needed(widths, beside, least, size) <= room) return size;
        return smallest;
    }

    /** Each column's width at {@code size}: equal, or as wide as its name and a share of what's left. */
    static float[] columns(float[] widths, float beside, float least, float room, float size) {
        int n = widths.length;
        float[] columns = new float[n];
        boolean even = even(widths, beside, room, size);
        float needed = needed(widths, beside, least, size);
        for (int i = 0; i < n; i++) {
            float own = own(widths[i], beside, least, size);
            columns[i] = even ? room / n : needed <= room ? own + (room - needed) / n : own * room / needed;
        }
        return columns;
    }

    private static boolean even(float[] widths, float beside, float room, float size) {
        for (float width : widths) if (width * size / SP + beside > room / widths.length) return false;
        return true;
    }

    private static float own(float width, float beside, float least, float size) {
        return Math.max(least, width * size / SP + beside);
    }

    private static float needed(float[] widths, float beside, float least, float size) {
        float all = 0f;
        for (float width : widths) all += own(width, beside, least, size);
        return all;
    }
}
