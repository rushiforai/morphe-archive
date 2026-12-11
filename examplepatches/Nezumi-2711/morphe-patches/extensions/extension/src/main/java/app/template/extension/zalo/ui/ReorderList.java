package app.template.extension.zalo.ui;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.ImageView;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Rows in a vertical list, dragged by a ≡ handle to reorder. While a handle is held, the row follows
 * the finger and the rows it passes slide out of its way; on release the row is moved in the layout
 * and the new order is saved.
 */
public final class ReorderList {
    /** Where the rows come from and where the order goes. */
    public interface Rows {
        /** The ids in their current order. */
        List<String> load();

        /** A row for {@code id} as {@link ZaloUi#row} builds it; the handle is put in front of its content. */
        View row(String id);

        void save(List<String> order);
    }

    private final Context context;
    private final LinearLayout container;
    private final Rows source;
    private final boolean darkMode;
    private final String handleLabel;
    private final List<String> order = new ArrayList<>();
    private final List<View> rows = new ArrayList<>();
    private final Map<View, Float> shifts = new HashMap<>();
    private View dragging;
    private int from;
    private int target;
    private float startY;

    public ReorderList(Context context, LinearLayout container, Rows source, boolean darkMode, boolean vietnamese) {
        this.context = context;
        this.container = container;
        this.source = source;
        this.darkMode = darkMode;
        handleLabel = vietnamese ? "Kéo để đổi thứ tự" : "Drag to reorder";
    }

    /** (Re)creates every row from {@link Rows#load()}. */
    public void build() {
        dragging = null;
        container.removeAllViews();
        order.clear();
        rows.clear();
        shifts.clear();
        order.addAll(source.load());
        for (String id : order) {
            View row = source.row(id);
            addHandle(row);
            rows.add(row);
            container.addView(row);
        }
        updateDividers();
    }

    @SuppressLint("ClickableViewAccessibility")
    private void addHandle(View row) {
        LinearLayout content = (LinearLayout) ((ViewGroup) row).getChildAt(0);
        ImageView handle = new ImageView(context);
        handle.setImageDrawable(new HandleDrawable(ZaloUi.secondaryText(darkMode)));
        handle.setScaleType(ImageView.ScaleType.CENTER);
        handle.setContentDescription(handleLabel);
        LinearLayout.LayoutParams handleParams = new LinearLayout.LayoutParams(
            ZaloUi.px(context, 32), ZaloUi.px(context, 40));
        handleParams.leftMargin = -ZaloUi.px(context, 6);
        handleParams.rightMargin = ZaloUi.px(context, 8);
        content.addView(handle, 0, handleParams);
        handle.setOnTouchListener((view, event) -> onTouch(row, event));
    }

    private boolean onTouch(View row, MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (dragging != null) return false;
                dragging = row;
                from = rows.indexOf(row);
                if (from < 0) {
                    dragging = null;
                    return false;
                }
                target = from;
                startY = event.getRawY();
                shifts.clear();
                row.setTranslationZ(ZaloUi.px(context, 6));
                row.setAlpha(0.94f);
                disallowIntercept(true);
                return true;
            case MotionEvent.ACTION_MOVE:
                if (dragging != row) return false;
                View first = rows.get(0);
                View last = rows.get(rows.size() - 1);
                float offset = event.getRawY() - startY;
                offset = Math.max(first.getTop() - row.getTop(), Math.min(last.getBottom() - row.getBottom(), offset));
                row.setTranslationY(offset);
                moveTarget(row.getTop() + offset, row.getBottom() + offset);
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (dragging != row) return false;
                drop();
                return true;
            default:
                return dragging == row;
        }
    }

    /**
     * Slides the rows the dragged row has passed out of its way and records its new index. A row
     * counts as passed once the dragged row's leading edge crosses its centre; comparing centres
     * fails when rows differ in height (a row with a note line is taller, so its centre could never
     * get above a shorter neighbour's while clamped to the list's top).
     */
    private void moveTarget(float top, float bottom) {
        int height = dragging.getHeight();
        int above = 0;
        int below = 0;
        for (int index = 0; index < rows.size(); index++) {
            if (index == from) continue;
            View other = rows.get(index);
            float otherCenter = other.getTop() + other.getHeight() / 2f;
            float shift = 0f;
            if (index < from && top < otherCenter) {
                shift = height;
                above++;
            } else if (index > from && bottom > otherCenter) {
                shift = -height;
                below++;
            }
            Float current = shifts.get(other);
            if (current == null || current != shift) {
                shifts.put(other, shift);
                other.animate().translationY(shift).setDuration(150).start();
            }
        }
        target = from - above + below;
    }

    private void drop() {
        View row = dragging;
        dragging = null;
        disallowIntercept(false);
        for (View other : rows) {
            other.animate().cancel();
            other.setTranslationY(0f);
        }
        shifts.clear();
        row.setTranslationZ(0f);
        row.setAlpha(1f);
        if (target == from) return;
        String id = order.remove(from);
        order.add(target, id);
        rows.remove(from);
        rows.add(target, row);
        container.removeView(row);
        container.addView(row, target);
        source.save(new ArrayList<>(order));
        updateDividers();
    }

    private void disallowIntercept(boolean disallow) {
        ViewParent parent = container.getParent();
        if (parent != null) parent.requestDisallowInterceptTouchEvent(disallow);
    }

    /** Separators between the rows only, not under the last one. */
    private void updateDividers() {
        for (int index = 0; index < rows.size(); index++) {
            View row = rows.get(index);
            if (!(row instanceof ViewGroup) || ((ViewGroup) row).getChildCount() < 2) continue;
            ((ViewGroup) row).getChildAt(1).setVisibility(index == rows.size() - 1 ? View.GONE : View.VISIBLE);
        }
    }

    /** Drag handle: three short horizontal lines. */
    private static final class HandleDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int size;

        HandleDrawable(int color) {
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            size = 24;
        }

        @Override public int getIntrinsicWidth() {
            return Math.round(size * android.content.res.Resources.getSystem().getDisplayMetrics().density);
        }

        @Override public int getIntrinsicHeight() {
            return getIntrinsicWidth();
        }

        @Override public void draw(Canvas canvas) {
            float cx = getBounds().exactCenterX();
            float cy = getBounds().exactCenterY();
            float scale = Math.min(getBounds().width(), getBounds().height()) / 24f;
            paint.setStrokeWidth(1.8f * scale);
            for (int line = -1; line <= 1; line++) {
                float y = cy + line * 5 * scale;
                canvas.drawLine(cx - 7 * scale, y, cx + 7 * scale, y, paint);
            }
        }

        @Override public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
