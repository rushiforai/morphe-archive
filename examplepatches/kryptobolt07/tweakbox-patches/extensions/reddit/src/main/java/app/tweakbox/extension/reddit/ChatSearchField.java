package app.tweakbox.extension.reddit;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;

import static app.tweakbox.extension.reddit.ChatSearchUi.dp;

/** One scrolling surface. The editor uses the free width, then pushes chips out of view. */
final class ChatSearchField extends HorizontalScrollView {
    final LinearLayout chips;
    final EditText editor;
    private boolean reveal;

    ChatSearchField(Context context) {
        super(context);
        setHorizontalScrollBarEnabled(false);
        setOverScrollMode(OVER_SCROLL_NEVER);
        setFadingEdgeLength(dp(context, 14));
        chips = new LinearLayout(context);
        chips.setGravity(Gravity.CENTER_VERTICAL);
        chips.setVisibility(GONE);
        chips.setPaddingRelative(dp(context, 5), 0, dp(context, 6), 0);
        editor = new EditText(context);
        LinearLayout line = new LinearLayout(context) {
            @Override protected void onMeasure(int width, int height) {
                int available = viewport;
                if (available > 0) {
                    int used = 0;
                    if (chips.getVisibility() != GONE) {
                        chips.measure(MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED), height);
                        used = chips.getMeasuredWidth();
                    }
                    int minimum = Math.min(available, dp(context, 88));
                    int textWidth = (int) Math.ceil(editor.getPaint().measureText(editor.getText().toString()))
                            + dp(context, 24);
                    editor.getLayoutParams().width = Math.min(available,
                            Math.max(available - used, Math.max(minimum, textWidth)));
                }
                super.onMeasure(width, height);
            }
        };
        line.setGravity(Gravity.CENTER_VERTICAL);
        line.addView(chips, new LinearLayout.LayoutParams(-2, -2));
        line.addView(editor, new LinearLayout.LayoutParams(-2, -1));
        addView(line, new LayoutParams(-2, -1));
    }

    private int viewport;

    @Override protected void onMeasure(int width, int height) {
        viewport = MeasureSpec.getSize(width);
        super.onMeasure(width, height);
    }

    void revealEditor() {
        reveal = true;
        requestLayout();
    }

    @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        if (!reveal) return;
        reveal = false;
        int x = getLayoutDirection() == View.LAYOUT_DIRECTION_RTL ? 0
                : Math.max(0, getChildAt(0).getWidth() - getWidth());
        if (getScrollX() != x) scrollTo(x, 0);
    }
}
