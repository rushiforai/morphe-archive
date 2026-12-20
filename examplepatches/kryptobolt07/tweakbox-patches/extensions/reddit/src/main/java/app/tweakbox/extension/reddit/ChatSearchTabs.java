package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.accent;
import static app.tweakbox.extension.reddit.ChatSearchUi.attribute;
import static app.tweakbox.extension.reddit.ChatSearchUi.color;
import static app.tweakbox.extension.reddit.ChatSearchUi.dp;
import static app.tweakbox.extension.reddit.ChatSearchUi.text;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.text.Layout;
import android.view.Gravity;
import android.view.View;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

final class ChatSearchTabs {
    static <T> void render(Activity activity, HorizontalScrollView tabScroller, LinearLayout tabStrip,
                           TextView singleTabHeading, List<T> tabs, T activeTab, boolean reveal,
                           Function<T, String> tabLabel, Consumer<T> selectTab) {
        if (tabs.size() <= 1) {
            tabScroller.setVisibility(View.GONE);
            singleTabHeading.setVisibility(View.VISIBLE);
            singleTabHeading.setText(tabs.isEmpty() ? "" : tabLabel.apply(tabs.get(0)));
            return;
        }
        singleTabHeading.setVisibility(View.GONE);
        tabScroller.setVisibility(View.VISIBLE);
        boolean reuse = tabStrip.getChildCount() == tabs.size();
        for (int i = 0; reuse && i < tabs.size(); i++) {
            reuse = tabStrip.getChildAt(i).getTag() == tabs.get(i);
        }
        if (!reuse) tabStrip.removeAllViews();

        // Tabs that fit share the whole width, each title centred in its share. Tabs that do not fit scroll
        // at their natural widths (search contract I13).
        tabScroller.setFillViewport(true);
        tabStrip.setPaddingRelative(dp(activity, 8), 0, dp(activity, 8), 0);

        View selectedView = null;

        for (int i = 0; i < tabs.size(); i++) {
            T tab = tabs.get(i);
            TabItem item;
            if (reuse) {
                item = (TabItem) tabStrip.getChildAt(i);
            } else {
                item = new TabItem(activity);
                item.setTag(tab);
                if (Diagnostics.RECORDING) Diagnostics.watch(item, "search.tab");
                item.setOnClickListener(v -> selectTab.accept(tab));
                tabStrip.addView(item, new LinearLayout.LayoutParams(-2, dp(activity, 48), 1f));
            }
            boolean selected = tab == activeTab;
            item.update(tabLabel.apply(tab), selected);
            if (selected) selectedView = item;
        }

        ((Strip) tabStrip).recolor();
        tabStrip.invalidate();

        final View revealTarget = selectedView;
        if (reveal && revealTarget != null) {
            tabScroller.post(() -> {
                if (!tabStrip.isAttachedToWindow() || revealTarget.getParent() != tabStrip) return;
                int targetLeft = revealTarget.getLeft();
                int targetRight = revealTarget.getRight();
                int scrollX = tabScroller.getScrollX();
                int width = tabScroller.getWidth();
                if (width <= 0) return;
                if (targetLeft < scrollX) {
                    tabScroller.smoothScrollTo(Math.max(0, targetLeft - dp(activity, 16)), 0);
                } else if (targetRight > scrollX + width) {
                    tabScroller.smoothScrollTo(targetRight - width + dp(activity, 24), 0);
                }
            });
        }
    }

    /** The sections side by side, with one underline that travels between them. */
    static final class Strip extends LinearLayout {
        private final Paint indicator = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final ArgbEvaluator blend = new ArgbEvaluator();
        private final int thickness, active, idle;
        private Object from;
        private float remaining;

        Strip(Context context) {
            super(context);
            setOrientation(HORIZONTAL);
            indicator.setColor(accent(context));
            thickness = dp(context, 3);
            active = color(context, "rdt_body_text_color");
            idle = color(context, "rdt_meta_text_color");
        }

        private TabItem item(Object tag) {
            for (int i = 0; tag != null && i < getChildCount(); i++) {
                if (tag.equals(getChildAt(i).getTag())) return (TabItem) getChildAt(i);
            }
            return null;
        }

        private TabItem selected() {
            for (int i = 0; i < getChildCount(); i++) {
                if (getChildAt(i).isSelected()) return (TabItem) getChildAt(i);
            }
            return null;
        }

        void move(Object tag, float part) {
            from = part > 0f ? tag : null;
            remaining = part;
            recolor();
            invalidate();
        }

        private void recolor() {
            TabItem previous = item(from), current = selected();
            for (int i = 0; i < getChildCount(); i++) {
                TabItem item = (TabItem) getChildAt(i);
                float strength = item == current ? previous == null ? 1f : 1f - remaining
                        : item == previous ? remaining : 0f;
                item.label.setTextColor((int) blend.evaluate(strength, idle, active));
            }
        }

        @Override protected void dispatchDraw(Canvas canvas) {
            super.dispatchDraw(canvas);
            TabItem current = selected(), previous = item(from);
            if (current == null || current.label.getLayout() == null) return;
            float left = current.lineLeft(), right = current.lineRight();
            if (previous != null && previous.label.getLayout() != null) {
                left += (previous.lineLeft() - left) * remaining;
                right += (previous.lineRight() - right) * remaining;
            }
            canvas.drawRoundRect(left, getHeight() - thickness, right, getHeight(),
                    thickness / 2f, thickness / 2f, indicator);
        }
    }

    static void move(LinearLayout strip, Object from, float remaining) { ((Strip) strip).move(from, remaining); }

    private static final class TabItem extends LinearLayout {
        private final TextView label;
        private final int thickness;
        /** Room the indicator keeps on each side of the title. */
        private int margin;
        private final int minimum;
        private final int extra;
        private ValueAnimator resize;

        TabItem(Activity activity) {
            super(activity);
            setOrientation(VERTICAL);
            setGravity(Gravity.CENTER_HORIZONTAL);
            int pad = dp(activity, 12);
            setPaddingRelative(pad, 0, pad, 0);
            setBackgroundResource(attribute(activity, android.R.attr.selectableItemBackground));
            minimum = dp(activity, 68);
            extra = dp(activity, 8);
            label = text(activity, "Body.Small");
            label.setTypeface(label.getTypeface(), Typeface.BOLD);
            label.setSingleLine(true);
            label.setPadding(0, 0, 0, 0);
            addView(label, new LayoutParams(-1, -1));
            thickness = dp(activity, 3);
            // Keeps the title where it was, above the indicator.
            label.setPadding(0, 0, 0, thickness);
        }

        /** Follow the title as it is drawn, so the underline is centred under it at every size and in every font. */
        private float origin() {
            return getLeft() + label.getLeft() + label.getTotalPaddingLeft() - label.getScrollX();
        }

        float lineLeft() { return origin() + label.getLayout().getLineLeft(0) - margin; }
        float lineRight() { return origin() + label.getLayout().getLineRight(0) + margin; }

        void update(String title, boolean selected) {
            setSelected(selected);
            if (title.contentEquals(label.getText())) return;
            if (resize != null) resize.cancel();
            int suffix = title.lastIndexOf(" (");
            int base = (int) Math.ceil(label.getPaint().measureText(suffix < 0 ? title : title.substring(0, suffix)));
            int width = Math.max(minimum, base + extra);
            int end = width + (int) Math.ceil(label.getPaint().measureText(title)) - base;
            label.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            margin = (width - base) / 2;
            label.setPaddingRelative(margin, 0, 0, thickness);
            label.setText(title);
            int start = label.getLayoutParams().width;
            if (!isLaidOut() || !ValueAnimator.areAnimatorsEnabled() || start == end) {
                resizeTo(end);
                return;
            }
            resize = ValueAnimator.ofInt(start, end);
            resize.setDuration(120);
            resize.addUpdateListener(a -> resizeTo((int) a.getAnimatedValue()));
            resize.start();
        }

        private void resizeTo(int width) {
            label.getLayoutParams().width = width;
            requestLayout();
        }
    }
}
