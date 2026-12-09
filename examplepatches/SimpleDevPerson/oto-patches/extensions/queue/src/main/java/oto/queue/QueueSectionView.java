package oto.queue;

import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

public final class QueueSectionView {
    private static final int SHEET_TITLE_APPEARANCE = 0x7f1503e7;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Map<ViewGroup, Style> lists = new WeakHashMap<>();
    private static final Map<View, Long> rowIds = new WeakHashMap<>();
    private static QueueSections visible = QueueSections.HIDDEN;

    private QueueSectionView() {}

    public static void register(ViewGroup list) {
        lists.put(list, new Style(list));
        // RecyclerView can skip onDraw when no native decoration is installed.
        list.setWillNotDraw(false);
    }

    public static boolean hasSections() {
        return !visible.equals(QueueSections.HIDDEN);
    }

    public static int openingPosition(int current) {
        return hasSections() ? 0 : current;
    }

    static void bind(View row, long id) {
        rowIds.put(row, id);
    }

    static void update(QueueSections sections) {
        if (Looper.myLooper() == MAIN.getLooper()) apply(sections);
        else MAIN.post(() -> apply(sections));
    }

    private static void apply(QueueSections sections) {
        if (visible.equals(sections)) return;
        visible = sections;
        for (Map.Entry<ViewGroup, Style> entry : new ArrayList<>(lists.entrySet())) {
            ViewGroup list = entry.getKey();
            if (list != null) {
                Style style = entry.getValue();
                MAIN.post(() -> style.refresh(list));
            }
        }
    }

    public static void offset(ViewGroup list, View row, Rect offsets) {
        Style style = lists.get(list);
        if (style == null) return;
        long id = rowIds.getOrDefault(row, -1L);
        offsets.top += style.height(visible.before(id));
        offsets.bottom += style.height(visible.after(id));
    }

    public static void draw(ViewGroup list, Canvas canvas) {
        Style style = lists.get(list);
        if (style == null || visible.equals(QueueSections.HIDDEN)) return;
        int save = canvas.save();
        if (list.getClipToPadding()) {
            canvas.clipRect(list.getPaddingLeft(), list.getPaddingTop(),
                    list.getWidth() - list.getPaddingRight(), list.getHeight() - list.getPaddingBottom());
        }
        for (int i = 0; i < list.getChildCount(); i++) {
            View row = list.getChildAt(i);
            long id = rowIds.getOrDefault(row, -1L);
            int before = visible.before(id);
            int after = visible.after(id);
            int left = row.getLeft();
            int right = row.getRight();
            float dy = row.getTranslationY();
            style.draw(canvas, before, left, right, row.getTop() + dy - style.height(before));
            style.draw(canvas, after, left, right, row.getBottom() + dy);
        }
        canvas.restoreToCount(save);
    }

    private static final class Style {
        final Paint heading = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint empty = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint divider = new Paint();
        final Method dirtyInsets;
        final int titleHeight;
        final int dividerHeight;
        final int emptyHeight;
        final int inset;

        Style(ViewGroup list) {
            DisplayMetrics metrics = list.getResources().getDisplayMetrics();
            TextView title = new TextView(list.getContext());
            title.setTextAppearance(SHEET_TITLE_APPEARANCE);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
            heading.set(title.getPaint());
            heading.setColor(title.getCurrentTextColor());

            int[] attrs = {android.R.attr.textColorPrimary, android.R.attr.textColorSecondary};
            TypedArray colors = list.getContext().obtainStyledAttributes(attrs);
            divider.setColor(colors.getColor(0, heading.getColor()));
            empty.setColor(colors.getColor(1, heading.getColor()));
            colors.recycle();
            // Match the native sheet divider's 5% opacity and 1 dp thickness.
            divider.setAlpha(Math.round(divider.getAlpha() * 0.05f));
            empty.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 13, metrics));
            titleHeight = Math.round(heading.getFontSpacing() + 14 * metrics.density);
            dividerHeight = Math.max(1, Math.round(metrics.density));
            emptyHeight = Math.round(empty.getFontSpacing() + 7 * metrics.density);
            inset = Math.round(16 * metrics.density);
            try {
                dirtyInsets = list.getClass().getMethod("a\u0330");
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Queue RecyclerView decoration cache", error);
            }
        }

        void refresh(ViewGroup list) {
            try {
                dirtyInsets.invoke(list);
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Queue RecyclerView decoration cache", error);
            }
            list.requestLayout();
            list.invalidate();
        }

        int height(int sections) {
            int emptyCount = Integer.bitCount(sections & (QueueSections.MANUAL_EMPTY | QueueSections.UPCOMING_EMPTY));
            return Integer.bitCount(sections) * (titleHeight + dividerHeight) + emptyCount * emptyHeight;
        }

        void draw(Canvas canvas, int sections, int left, int right, float top) {
            if ((sections & (QueueSections.MANUAL | QueueSections.MANUAL_EMPTY)) != 0) {
                top = drawHeading(canvas, "Coda", left, right, top);
                if ((sections & QueueSections.MANUAL_EMPTY) != 0) {
                    top = line(canvas, empty, "Nessun brano aggiunto alla coda", left + inset, top, emptyHeight);
                }
            }
            if ((sections & (QueueSections.UPCOMING | QueueSections.UPCOMING_EMPTY)) != 0) {
                top = drawHeading(canvas, "Riproduzione automatica", left, right, top);
                if ((sections & QueueSections.UPCOMING_EMPTY) != 0) {
                    line(canvas, empty, "Nessun brano in riproduzione automatica", left + inset, top, emptyHeight);
                }
            }
        }

        private float drawHeading(Canvas canvas, String label, int left, int right, float top) {
            float dividerTop = line(canvas, heading, label, left + inset, top, titleHeight);
            canvas.drawRect(left, dividerTop, right, dividerTop + dividerHeight, divider);
            return dividerTop + dividerHeight;
        }

        private static float line(Canvas canvas, Paint paint, String label, float x, float top, int height) {
            float baseline = top + (height - paint.ascent() - paint.descent()) / 2;
            canvas.drawText(label, x, baseline, paint);
            return top + height;
        }
    }
}
