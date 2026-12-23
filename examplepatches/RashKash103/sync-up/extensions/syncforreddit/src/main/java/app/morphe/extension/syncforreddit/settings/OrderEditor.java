package app.morphe.extension.syncforreddit.settings;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen;

/**
 * A list to put in order by dragging, in a dialog: each entry with its icon, its name, and a
 * handle to drag it by, with Reset order and Done at the foot.
 *
 * <p>Nothing is reordered while a finger is down. The row being dragged follows the finger and
 * the rows it passes slide aside to show where it will land, and the order is only committed as
 * the finger lifts, by laying the rows out again in it with every translation taken off in the
 * same frame. So the list never jumps under the finger, and a drag let go of where it began
 * changes nothing.
 *
 * <p>Built from plain views, so every style draws it as it draws any dialog of ours.
 */
public final class OrderEditor {
    private OrderEditor() {}

    /** One thing to put in order. */
    public static final class Entry {
        final String key;
        final String name;
        @Nullable final Drawable icon;
        final boolean dimmed;

        /**
         * @param dimmed Drawn faded, for something in the order that is not shown just now:
         *               it keeps its place for when it is turned on again.
         */
        public Entry(String key, String name, @Nullable Drawable icon, boolean dimmed) {
            this.key = key;
            this.name = name;
            this.icon = icon;
            this.dimmed = dimmed;
        }
    }

    /** Hands back the order chosen. */
    public interface Saved {
        void save(List<String> order);
    }

    /**
     * @param first    What the top of the list stands for, such as "Left end", said above it.
     * @param last     What the foot of the list stands for, said below it.
     * @param entries  Everything to put in order, in the order it stands now.
     * @param defaults The keys in the order Reset order puts them back to.
     */
    public static void show(Activity activity, String title, String note, String first,
            String last, List<Entry> entries, List<String> defaults, Saved saved) {
        try {
            open(activity, title, note, first, last, entries, defaults, saved);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "order: could not open the editor: " + ex);
        }
    }

    private static void open(Activity activity, String title, String note, String first,
            String last, List<Entry> entries, List<String> defaults, Saved saved) {
        float density = activity.getResources().getDisplayMetrics().density;
        int text = textColor(activity);

        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        int side = Math.round(20 * density);
        body.setPadding(side, Math.round(4 * density), side, 0);

        TextView words = new TextView(activity);
        words.setText(note);
        words.setTextColor((text & 0x00FFFFFF) | 0xB3000000);
        words.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        words.setPadding(Math.round(4 * density), 0, 0, Math.round(12 * density));
        body.addView(words);

        body.addView(caption(activity, first, text, density));
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setClipChildren(false);
        body.setClipChildren(false);
        body.addView(list);
        body.addView(caption(activity, last, text, density));

        ScrollView scrolling = new ScrollView(activity);
        scrolling.addView(body);

        List<View> rows = new ArrayList<>();
        fill(activity, list, rows, entries, text, density, scrolling);

        AlertDialog dialog = OnScreen.show(new AlertDialog.Builder(activity)
                .setTitle(title)
                .setView(scrolling)
                .setNeutralButton("Reset order", null)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Done", (shown, which) -> saved.save(keysOf(list))));
        // Reset order puts the rows back without closing the dialog, so the result can be seen
        // before it is kept.
        if (dialog == null) return;
        View reset = dialog.getButton(AlertDialog.BUTTON_NEUTRAL);
        if (reset != null) {
            reset.setOnClickListener(tapped -> {
                List<Entry> again = new ArrayList<>();
                for (String key : defaults) {
                    for (Entry entry : entries) if (entry.key.equals(key)) again.add(entry);
                }
                for (Entry entry : entries) if (!again.contains(entry)) again.add(entry);
                fill(activity, list, rows, again, text, density, scrolling);
            });
        }
    }

    private static void fill(Context context, LinearLayout list, List<View> rows,
            List<Entry> entries, int text, float density, ScrollView scrolling) {
        list.removeAllViews();
        rows.clear();
        for (Entry entry : entries) {
            View row = row(context, entry, text, density);
            rows.add(row);
            list.addView(row);
        }
        for (View row : rows) {
            View grip = row.findViewWithTag(GRIP);
            if (grip != null) grip.setOnTouchListener(new Drag(list, row, scrolling, density));
        }
    }

    private static final String GRIP = "sync-up-order-grip";

    /** A small heading saying what an end of the list stands for. */
    private static TextView caption(Context context, String words, int text, float density) {
        TextView caption = new TextView(context);
        caption.setText(words);
        caption.setTextColor((text & 0x00FFFFFF) | 0x99000000);
        caption.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        caption.setAllCaps(true);
        caption.setLetterSpacing(0.08f);
        int pad = Math.round(4 * density);
        caption.setPadding(pad, pad, pad, Math.round(6 * density));
        return caption;
    }

    @SuppressLint("ClickableViewAccessibility")
    private static View row(Context context, Entry entry, int text, float density) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setTag(entry.key);
        int pad = Math.round(12 * density);
        row.setPadding(pad, 0, 0, 0);
        GradientDrawable ground = new GradientDrawable();
        ground.setCornerRadius(14 * density);
        ground.setColor((text & 0x00FFFFFF) | 0x12000000);
        row.setBackground(ground);
        LinearLayout.LayoutParams around = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.round(56 * density));
        around.bottomMargin = Math.round(4 * density);
        row.setLayoutParams(around);

        ImageView icon = new ImageView(context);
        if (entry.icon != null) {
            icon.setImageDrawable(entry.icon);
            icon.setImageTintList(ColorStateList.valueOf(text));
        }
        int size = Math.round(24 * density);
        row.addView(icon, new LinearLayout.LayoutParams(size, size));

        TextView name = new TextView(context);
        name.setText(entry.dimmed ? entry.name + " (off)" : entry.name);
        name.setTextColor(text);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        name.setPadding(Math.round(16 * density), 0, 0, 0);
        row.addView(name, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        ImageView grip = new ImageView(context);
        grip.setTag(GRIP);
        grip.setImageDrawable(new Grip(text, density));
        grip.setContentDescription("Drag to move " + entry.name);
        int touch = Math.round(48 * density);
        row.addView(grip, new LinearLayout.LayoutParams(touch, Math.round(56 * density)));

        if (entry.dimmed) {
            icon.setAlpha(0.45f);
            name.setAlpha(0.45f);
        }
        return row;
    }

    /** The keys of the rows as they stand. */
    private static List<String> keysOf(LinearLayout list) {
        List<String> keys = new ArrayList<>();
        for (int at = 0; at < list.getChildCount(); at++) {
            Object key = list.getChildAt(at).getTag();
            if (key instanceof String) keys.add((String) key);
        }
        return keys;
    }

    /** Moves a row by its handle, showing where it will land, and commits on release. */
    private static final class Drag implements View.OnTouchListener {
        private final LinearLayout list;
        private final View row;
        private final ScrollView scrolling;
        private final float density;
        private float downY;
        private int from;
        private int target;
        private int step;

        Drag(LinearLayout list, View row, ScrollView scrolling, float density) {
            this.list = list;
            this.row = row;
            this.scrolling = scrolling;
            this.density = density;
        }

        @SuppressLint("ClickableViewAccessibility")
        @Override
        public boolean onTouch(View grip, MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downY = event.getRawY();
                    from = list.indexOfChild(row);
                    target = from;
                    ViewGroup.MarginLayoutParams around =
                            (ViewGroup.MarginLayoutParams) row.getLayoutParams();
                    step = row.getHeight() + around.bottomMargin;
                    scrolling.requestDisallowInterceptTouchEvent(true);
                    row.animate().cancel();
                    row.setTranslationZ(6 * density);
                    row.animate().scaleX(1.02f).scaleY(1.02f).setDuration(120).start();
                    grip.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (step <= 0) return true;
                    float moved = event.getRawY() - downY;
                    float least = -from * step;
                    float most = (list.getChildCount() - 1 - from) * step;
                    moved = Math.max(least, Math.min(most, moved));
                    row.setTranslationY(moved);
                    int now = Math.round(from + moved / step);
                    now = Math.max(0, Math.min(list.getChildCount() - 1, now));
                    if (now != target) {
                        target = now;
                        makeRoom();
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    scrolling.requestDisallowInterceptTouchEvent(false);
                    commit();
                    return true;
                default:
                    return false;
            }
        }

        /** The rows between where the dragged row was and where it would land slide aside. */
        private void makeRoom() {
            for (int at = 0; at < list.getChildCount(); at++) {
                View other = list.getChildAt(at);
                if (other == row) continue;
                float shift = 0;
                if (from < target && at > from && at <= target) shift = -step;
                if (target < from && at >= target && at < from) shift = step;
                if (other.getTranslationY() != shift) {
                    other.animate().translationY(shift).setDuration(150).start();
                }
            }
            row.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK);
        }

        /**
         * Lays the rows out in the new order with every translation taken off at once. Once per
         * drag, and after the touch has been dispatched: taking the row out of the list while its
         * own touch is being handed out has Android cancel that touch, which arrives back here.
         */
        private void commit() {
            if (step == 0) return;
            step = 0;
            int to = target;
            int was = from;
            list.post(() -> {
                for (int at = 0; at < list.getChildCount(); at++) {
                    View other = list.getChildAt(at);
                    other.animate().cancel();
                    other.setTranslationY(0);
                }
                row.setTranslationZ(0);
                row.setScaleX(1f);
                row.setScaleY(1f);
                if (to != was && row.getParent() == list) {
                    list.removeView(row);
                    list.addView(row, Math.min(to, list.getChildCount()));
                }
            });
        }
    }

    /** Two short lines, as a list's drag handle is drawn. */
    private static final class Grip extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float density;

        Grip(int color, float density) {
            this.density = density;
            paint.setColor((color & 0x00FFFFFF) | 0xB3000000);
            paint.setStrokeWidth(1.5f * density);
            paint.setStrokeCap(Paint.Cap.ROUND);
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            float cx = getBounds().exactCenterX();
            float cy = getBounds().exactCenterY();
            float half = 8 * density;
            float apart = 3 * density;
            canvas.drawLine(cx - half, cy - apart, cx + half, cy - apart, paint);
            canvas.drawLine(cx - half, cy + apart, cx + half, cy + apart, paint);
        }

        @Override public int getIntrinsicWidth() { return Math.round(24 * density); }
        @Override public int getIntrinsicHeight() { return Math.round(24 * density); }
        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(@Nullable ColorFilter filter) { paint.setColorFilter(filter); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    private static int textColor(Context context) {
        TypedValue value = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.textColorPrimary, value, true)) {
            try {
                return value.resourceId != 0
                        ? context.getColorStateList(value.resourceId).getDefaultColor()
                        : value.data;
            } catch (Throwable ignored) {
                // Fallen back below.
            }
        }
        return 0xFF1C1B1F;
    }
}
