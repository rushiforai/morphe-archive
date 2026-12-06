package app.southstar21.extension.youtubemusic.settings;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.southstar21.extension.youtubemusic.player.ButtonOrder;

/**
 * The rows no plain row fits, declared with {@link Setting#row}: the two glass styles as cards to
 * pick from, and the buttons under the song as a list to put in order. Built from the menu's
 * pieces, so they look and behave like its other rows: a line icon, the name with its dot and
 * "?", long press for its menu.
 */
final class CustomRows {
    private CustomRows() {
    }

    // region Glass style

    private static final String[] STYLE_ICONS = {"bolt", "glass"};
    private static final String[] STYLE_LINES = {"Smooth on any phone", "For newer, faster phones"};
    private static final String[] STYLE_NOTES = {
            "One blur and simple shading, so it runs smoothly on any phone. Changes apply right away.",
            "Refraction along every edge, a blurred band along the bottom of the screen and liquid buttons in "
                    + "the player. Smoothest on newer, faster phones. Changes apply right away.",
    };

    /** The glass style: two cards side by side, the chosen one ringed, and what it does under them. */
    static View glassStyle(SettingsMenu menu, Setting setting) {
        ChoiceSetting choice = (ChoiceSetting) setting;
        Activity activity = menu.activity();
        Fluid.Palette p = menu.pal();
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, 0, 0, menu.dp(16));

        LinearLayout head = menu.settingRow(menu.lineIcon(LineIcons.forSetting(setting)), 22, 0);
        head.setMinimumHeight(menu.dp(52));
        head.setBackground(null);
        head.addView(menu.labels(setting.title, null, false, setting),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        menu.attachLongPress(head, setting);
        row.addView(head);

        LinearLayout cards = new LinearLayout(activity);
        cards.setPadding(menu.dp(16), menu.dp(2), menu.dp(16), 0);
        TextView note = Fluid.text(activity, STYLE_NOTES[Math.min(1, choice.get())], 13, p.sub, Typeface.DEFAULT);
        note.setLineSpacing(0, 1.2f);
        note.setPadding(menu.dp(20), menu.dp(12), menu.dp(20), 0);
        StyleCard[] styles = new StyleCard[choice.labels.length];
        for (int i = 0; i < choice.labels.length; i++) {
            final int index = i;
            styles[i] = new StyleCard(menu, STYLE_ICONS[Math.min(1, i)], choice.labels[i], STYLE_LINES[Math.min(1, i)]);
            styles[i].setOnClickListener(v -> {
                if (choice.get() == index) return;
                Object before = choice.value();
                choice.set(index, activity);
                for (int k = 0; k < styles.length; k++) styles[k].setChosen(k == index);
                swapText(note, STYLE_NOTES[Math.min(1, index)]);
                menu.changed(choice, before);
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            if (i > 0) lp.leftMargin = menu.dp(10);
            cards.addView(styles[i], lp);
        }
        for (int k = 0; k < styles.length; k++) styles[k].setChosen(k == choice.get());
        row.addView(cards, SettingsMenu.matchWrap());
        row.addView(note, SettingsMenu.matchWrap());
        return row;
    }

    /** Fades {@code view}'s words out, swaps them, and fades the new ones in. Nothing moves or grows. */
    private static void swapText(TextView view, String text) {
        view.animate().cancel();
        view.animate().alpha(0f).setDuration(110).setInterpolator(Motion.EASE).withEndAction(() -> {
            view.setText(text);
            view.animate().alpha(1f).setDuration(180).setInterpolator(Motion.EASE).start();
        }).start();
    }

    /**
     * One style to pick: its line icon and a round mark at the top, its name and a line under
     * them, on a solid tile. The chosen one is ringed in the accent and its mark filled with a
     * tick; the ring is drawn inside the tile, so nothing grows.
     */
    @SuppressLint("ViewConstructor")
    private static final class StyleCard extends LinearLayout {
        private final SettingsMenu menu;
        private final Fluid.Palette p;
        private final GradientDrawable shape = new GradientDrawable();
        private final Tick tick;
        private final String name;

        StyleCard(SettingsMenu menu, String icon, String name, String line) {
            super(menu.activity());
            this.menu = menu;
            this.p = menu.pal();
            this.name = name;
            setOrientation(VERTICAL);
            setPadding(menu.dp(14), menu.dp(14), menu.dp(12), menu.dp(14));
            shape.setColor(p.track);
            shape.setCornerRadius(menu.dp(18));
            setBackground(shape);
            setClickable(true);
            setFocusable(true);

            LinearLayout top = new LinearLayout(getContext());
            top.setGravity(Gravity.CENTER_VERTICAL);
            top.addView(menu.lineIcon(icon), new LayoutParams(menu.dp(24), menu.dp(24)));
            top.addView(new View(getContext()), new LayoutParams(0, 1, 1f));
            tick = new Tick(menu);
            top.addView(tick, new LayoutParams(menu.dp(22), menu.dp(22)));
            addView(top, SettingsMenu.matchWrap());

            TextView title = Fluid.text(getContext(), name, 16, p.text, Fluid.BOLD);
            title.setPadding(0, menu.dp(14), 0, 0);
            addView(title);
            TextView sub = Fluid.text(getContext(), line, 13, p.sub, Typeface.DEFAULT);
            sub.setLineSpacing(0, 1.15f);
            sub.setPadding(0, menu.dp(4), 0, 0);
            addView(sub);
            SettingsMenu.dipOnPress(this, this, 0.97f);
        }

        void setChosen(boolean chosen) {
            shape.setStroke(menu.dp(chosen ? 2 : 1), chosen ? p.accent : p.rim);
            tick.setOn(chosen);
            setContentDescription(name + (chosen ? ", chosen" : ""));
            setSelected(chosen);
        }
    }

    /** A round mark: an empty ring, or filled with the accent and a white tick. */
    @SuppressLint("ViewConstructor")
    private static final class Tick extends View {
        private final Fluid.Palette p;
        private final float density;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path check = new Path();
        private boolean on;

        Tick(SettingsMenu menu) {
            super(menu.activity());
            this.p = menu.pal();
            this.density = getResources().getDisplayMetrics().density;
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void setOn(boolean on) {
            if (this.on == on) return;
            this.on = on;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float cx = getWidth() / 2f, cy = getHeight() / 2f, r = Math.min(cx, cy) - density;
            if (!on) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(1.6f * density);
                paint.setColor(p.sub);
                canvas.drawCircle(cx, cy, r - 0.8f * density, paint);
                return;
            }
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(p.accent);
            canvas.drawCircle(cx, cy, r, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2f * density);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setColor(0xFFFFFFFF);
            float u = r / 10f;
            check.reset();
            check.moveTo(cx - 4.4f * u, cy + 0.2f * u);
            check.lineTo(cx - 1.2f * u, cy + 3.4f * u);
            check.lineTo(cx + 4.6f * u, cy - 3.2f * u);
            canvas.drawPath(check, paint);
        }
    }

    // endregion

    // region Button order

    /** Each button's line icon, by its place in {@link ButtonOrder#KEYS}. */
    private static final String[] BUTTON_ICONS = {"like", "comment", "save", "share", "download", "mix", "lyrics"};

    /**
     * The buttons under the song, in the order they'll show: drag one by the handle on its right
     * to move it. Reset puts back YouTube Music's own order. TalkBack moves them with its actions.
     */
    static View buttonOrder(SettingsMenu menu, Setting setting) {
        CustomSetting order = (CustomSetting) setting;
        Activity activity = menu.activity();
        Fluid.Palette p = menu.pal();
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, 0, 0, menu.dp(4));

        LinearLayout head = menu.settingRow(menu.lineIcon(LineIcons.forSetting(setting)), 22, 0);
        head.setBackground(null);
        LinearLayout labels = menu.labels(setting.title, orderWords(), true, setting);
        head.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView reset = Fluid.text(activity, "Reset", 14, p.text, Fluid.MEDIUM);
        reset.setGravity(Gravity.CENTER);
        reset.setPadding(menu.dp(16), 0, menu.dp(16), 0);
        reset.setBackground(Fluid.pill(p.idle));
        reset.setContentDescription("Reset the button order");
        LinearLayout.LayoutParams resetLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                menu.dp(34));
        resetLp.leftMargin = menu.dp(10);
        head.addView(reset, resetLp);
        menu.attachLongPress(head, setting);
        row.addView(head);

        TextView words = labels.findViewWithTag("row_sub");
        OrderList list = new OrderList(menu, shownKeys(Settings.buttonOrder()));
        Runnable refresh = () -> {
            if (words != null) words.setText(orderWords());
            boolean changed = order.isChanged();
            reset.setAlpha(changed ? 1f : 0.4f);
        };
        list.setListener(keys -> {
            Object before = order.value();
            order.put(stored(keys), activity);
            refresh.run();
            menu.changed(order, before);
        });
        reset.setOnClickListener(v -> {
            if (!order.isChanged()) return;
            Object before = order.value();
            order.put(Collections.<String>emptyList(), activity);
            list.setKeys(shownKeys(Collections.<String>emptyList()));
            refresh.run();
            menu.changed(order, before);
        });
        SettingsMenu.dipOnPress(reset, reset, 0.94f);
        refresh.run();
        row.addView(list, SettingsMenu.matchWrap());
        return row;
    }

    private static String orderWords() {
        return Settings.buttonOrder().isEmpty() ? "YouTube Music's order" : "Your order";
    }

    /** The known buttons in the stored order, then any it doesn't name, in YouTube Music's order. */
    private static List<String> shownKeys(List<String> stored) {
        List<String> keys = new ArrayList<>();
        List<String> known = Arrays.asList(ButtonOrder.KEYS);
        for (String key : stored) if (known.contains(key) && !keys.contains(key)) keys.add(key);
        for (String key : ButtonOrder.KEYS) if (!keys.contains(key)) keys.add(key);
        return keys;
    }

    /**
     * What's stored for {@code keys} as ordered here: the whole list, keeping any stored key this
     * version doesn't know at the end; nothing at all when it's YouTube Music's own order.
     */
    private static List<String> stored(List<String> keys) {
        List<String> unknown = new ArrayList<>();
        List<String> known = Arrays.asList(ButtonOrder.KEYS);
        for (String key : Settings.buttonOrder()) if (!known.contains(key)) unknown.add(key);
        if (unknown.isEmpty() && keys.equals(known)) return Collections.emptyList();
        List<String> all = new ArrayList<>(keys);
        all.addAll(unknown);
        return all;
    }

    /**
     * Rows to put in order. Each sits in a slot of the same height; the lines between the slots
     * stay put. Holding a row's handle lifts it onto a solid tile that follows the finger, the
     * others slide into the slot it leaves, and letting go settles it into the slot it's over.
     * Nothing scales: rows only slide.
     */
    @SuppressLint("ViewConstructor")
    static final class OrderList extends ViewGroup {
        interface Listener {
            void reordered(List<String> keys);
        }

        /** TalkBack's "Move up" and "Move down"; any ids not used by Android's own. */
        private static final int MOVE_UP = 0x7f5a2201, MOVE_DOWN = 0x7f5a2202;

        private final SettingsMenu menu;
        private final Fluid.Palette p;
        private final int rowHeight;
        private final List<String> keys = new ArrayList<>();
        private final List<View> rows = new ArrayList<>();
        private final Paint line = new Paint();
        private Listener listener;
        private View dragged;
        private int from, target;
        private float downY;
        /** Set while a dropped row settles into its slot. */
        private boolean settling;

        OrderList(SettingsMenu menu, List<String> keys) {
            super(menu.activity());
            this.menu = menu;
            this.p = menu.pal();
            this.rowHeight = menu.dp(56);
            line.setColor(p.div);
            setWillNotDraw(false);
            setKeys(keys);
        }

        void setListener(Listener listener) {
            this.listener = listener;
        }

        /** Shows {@code keys} in this order, e.g. after a reset. */
        void setKeys(List<String> keys) {
            removeAllViews();
            rows.clear();
            this.keys.clear();
            this.keys.addAll(keys);
            for (String key : keys) {
                View row = buildRow(key);
                rows.add(row);
                addView(row);
            }
            describe();
        }

        private View buildRow(String key) {
            int known = Arrays.asList(ButtonOrder.KEYS).indexOf(key);
            String name = known >= 0 ? ButtonOrder.NAMES[known] : key;
            LinearLayout row = new LinearLayout(getContext());
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(menu.dp(20), 0, menu.dp(8), 0);
            row.addView(menu.lineIcon(known >= 0 ? BUTTON_ICONS[known] : "buttons"),
                    new LinearLayout.LayoutParams(menu.dp(22), menu.dp(22)));
            TextView title = Fluid.text(getContext(), name, 16, p.text, Fluid.BOLD);
            title.setSingleLine(true);
            title.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            titleLp.leftMargin = menu.dp(14);
            row.addView(title, titleLp);
            ImageView handle = new ImageView(getContext());
            handle.setImageDrawable(LineIcons.drawable(getContext(), "handle", p.sub, 22));
            handle.setScaleType(ImageView.ScaleType.CENTER);
            handle.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            row.addView(handle, new LinearLayout.LayoutParams(menu.dp(48), menu.dp(48)));
            row.setTag(name);
            handle.setOnTouchListener(new HandleTouch(row));
            row.setAccessibilityDelegate(new AccessibilityDelegate() {
                @Override
                public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    int at = rows.indexOf(host);
                    if (at > 0) info.addAction(new AccessibilityNodeInfo.AccessibilityAction(MOVE_UP, "Move up"));
                    if (at >= 0 && at < rows.size() - 1) {
                        info.addAction(new AccessibilityNodeInfo.AccessibilityAction(MOVE_DOWN, "Move down"));
                    }
                }

                @Override
                public boolean performAccessibilityAction(View host, int action, Bundle args) {
                    int at = rows.indexOf(host);
                    int to = action == MOVE_UP ? at - 1 : action == MOVE_DOWN ? at + 1 : -1;
                    if (at < 0 || to < 0 || to >= rows.size() || !isEnabled() || dragged != null || settling) {
                        return super.performAccessibilityAction(host, action, args);
                    }
                    move(at, to);
                    return true;
                }
            });
            row.setFocusable(true);
            return row;
        }

        /** Each row says its name and its place, for TalkBack. */
        private void describe() {
            for (int i = 0; i < rows.size(); i++) {
                rows.get(i).setContentDescription(rows.get(i).getTag() + ", " + (i + 1) + " of " + rows.size());
            }
        }

        /** Moves the row at {@code at} to {@code to}, puts the order to use and lays them out again. */
        private void move(int at, int to) {
            rows.add(to, rows.remove(at));
            keys.add(to, keys.remove(at));
            for (View row : rows) {
                row.animate().cancel();
                row.setTranslationY(0f);
            }
            describe();
            requestLayout();
            if (at != to && listener != null) listener.reordered(new ArrayList<>(keys));
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int width = MeasureSpec.getSize(widthMeasureSpec);
            int exactWidth = MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY);
            int exactHeight = MeasureSpec.makeMeasureSpec(rowHeight, MeasureSpec.EXACTLY);
            for (int i = 0; i < getChildCount(); i++) getChildAt(i).measure(exactWidth, exactHeight);
            setMeasuredDimension(width, rowHeight * rows.size());
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            for (int i = 0; i < rows.size(); i++) rows.get(i).layout(0, i * rowHeight, r - l, (i + 1) * rowHeight);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            // The lines between the slots, from where the names start: they stay while rows slide.
            float hair = Math.max(1f, getResources().getDisplayMetrics().density);
            for (int i = 1; i < rows.size(); i++) {
                float y = i * rowHeight;
                canvas.drawRect(menu.dp(56), y - hair / 2f, getWidth() - menu.dp(20), y + hair / 2f, line);
            }
        }

        private void lift(View row, float rawY) {
            dragged = row;
            from = target = rows.indexOf(row);
            downY = rawY;
            GradientDrawable tile = new GradientDrawable();
            tile.setColor(p.segSel);
            tile.setCornerRadius(menu.dp(16));
            row.setBackground(tile);
            row.setTranslationZ(menu.dp(6));
            row.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
        }

        private void follow(float rawY) {
            if (dragged == null) return;
            float dy = rawY - downY;
            dy = Math.max(-from * rowHeight, Math.min((rows.size() - 1 - from) * rowHeight, dy));
            dragged.setTranslationY(dy);
            int over = Math.max(0, Math.min(rows.size() - 1, Math.round(from + dy / rowHeight)));
            if (over == target) return;
            target = over;
            dragged.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            for (int j = 0; j < rows.size(); j++) {
                if (j == from) continue;
                int slot = j;
                if (from < j && j <= target) slot = j - 1;
                else if (target <= j && j < from) slot = j + 1;
                rows.get(j).animate().translationY((slot - j) * rowHeight).setDuration(200)
                        .setInterpolator(Motion.EASE).start();
            }
        }

        private void drop() {
            View row = dragged;
            if (row == null) return;
            dragged = null;
            settling = true;
            int at = from, to = target;
            row.animate().translationY((to - at) * rowHeight).setDuration(200).setInterpolator(Motion.EASE)
                    .withEndAction(() -> {
                        row.setBackground(null);
                        row.setTranslationZ(0f);
                        settling = false;
                        move(at, to);
                    }).start();
        }

        /** Holding a row's handle drags the row; the page doesn't scroll meanwhile. */
        private final class HandleTouch implements OnTouchListener {
            private final View row;

            HandleTouch(View row) {
                this.row = row;
            }

            @SuppressLint("ClickableViewAccessibility")
            @Override
            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        if (!v.isEnabled() || dragged != null || settling) return false;
                        getParent().requestDisallowInterceptTouchEvent(true);
                        lift(row, e.getRawY());
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        follow(e.getRawY());
                        return true;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        drop();
                        return true;
                    default:
                        return false;
                }
            }
        }
    }

    // endregion
}
