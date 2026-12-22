package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.color;
import static app.tweakbox.extension.reddit.ChatSearchUi.dp;
import static app.tweakbox.extension.reddit.ChatSearchUi.text;

import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

/**
 * Sticky day divider pinned at the top of message and media search lists while scrolling,
 * pushing smoothly out of the way when the next day's divider meets it.
 */
final class ChatStickyDate extends LinearLayout {
    private final TextView heading;

    ChatStickyDate(Context context, int background) {
        super(context);
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);
        setBackgroundColor(background);
        setPaddingRelative(dp(context, 16), dp(context, 8), dp(context, 16), dp(context, 8));
        setClickable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        setVisibility(INVISIBLE);

        int lineColor = color(context, "rdt_line_color");
        int metaColor = color(context, "rdt_meta_text_color");
        int ruleH = Math.max(1, dp(context, 1) / 2);

        View left = new View(context);
        left.setBackgroundColor(lineColor);
        addView(left, new LayoutParams(0, ruleH, 1f));

        heading = text(context, "Body.Small");
        heading.setTypeface(heading.getTypeface(), Typeface.BOLD);
        heading.setTextColor(metaColor);
        heading.setPadding(dp(context, 12), 0, dp(context, 12), 0);
        addView(heading, new LayoutParams(-2, -2));

        View right = new View(context);
        right.setBackgroundColor(lineColor);
        addView(right, new LayoutParams(0, ruleH, 1f));
    }

    /**
     * Hidden means invisible, not gone: the heading keeps its size, so showing it needs no layout pass and it appears
     * in the same frame as the rows below it.
     */
    void update(ListView list, ChatSearchRows rows, boolean enabled) {
        if (!enabled || list == null || rows == null || rows.getCount() == 0 || list.getVisibility() != VISIBLE) {
            setVisibility(INVISIBLE);
            return;
        }
        int first = list.getFirstVisiblePosition();
        if (first < 0 || first >= rows.getCount()) {
            setVisibility(INVISIBLE);
            return;
        }
        ChatSearchRows.Item topItem = rows.getItem(first);
        if (!dated(topItem)) {
            setVisibility(INVISIBLE);
            return;
        }
        View firstChild = list.getChildAt(0);
        // When the top message's own divider is fully visible at rest, avoid showing a duplicate.
        if (topItem.showDayHeading && firstChild != null && firstChild.getTop() >= 0) {
            setVisibility(INVISIBLE);
            return;
        }
        String label = rows.formatDayHeading(topItem.match.message.timestamp);
        if (!label.contentEquals(heading.getText())) heading.setText(label);
        setVisibility(VISIBLE);

        float shift = 0f;
        if (first + 1 < rows.getCount() && list.getChildCount() > 1) {
            ChatSearchRows.Item nextItem = rows.getItem(first + 1);
            if (dated(nextItem) && nextItem.showDayHeading) {
                int nextTop = list.getChildAt(1).getTop();
                int height = getHeight() > 0 ? getHeight() : dp(getContext(), 32);
                if (nextTop < height) shift = nextTop - height;
            }
        }
        setTranslationY(shift);
    }

    /** Day-grouped messages, a media day divider or a block of that day's media. */
    private static boolean dated(ChatSearchRows.Item item) {
        if (item.match == null) return false;
        return item.type == ChatSearchRows.TYPE_MESSAGE ? item.selected
                : item.type == ChatSearchRows.TYPE_DAY || item.type == ChatSearchRows.TYPE_MEDIA_ROW;
    }

    /** Lays the heading out now, at its place, so a changed date is drawn in this frame rather than the next. */
    void settle() {
        if (getVisibility() != VISIBLE || getWidth() <= 0) return;
        measure(MeasureSpec.makeMeasureSpec(getWidth(), MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
        layout(getLeft(), getTop(), getRight(), getTop() + getMeasuredHeight());
    }
}
