package app.syncit.extension;

import android.text.SpannableString;
import android.text.Spanned;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Moves the score line out of a post's description and into the bottom row of the smaller card,
 * with the post's flair right-aligned after the points and comments.
 *
 * <p>Sync builds the author line and the score line as one piece of text, so the layout cannot
 * place the score under the author by itself. The score keeps the spans it was drawn with, which
 * includes the score colour.
 *
 * @noinspection unused
 */
public final class CardScoreReorder {
    private static final String BOTTOM_TAG = "syncit_card_bottom";
    private static final String SCORE_TAG = "syncit_card_score";

    private CardScoreReorder() {}

    /**
     * Called after a post description has been drawn.
     *
     * @param description The description view, holding the author line and possibly a score line.
     */
    public static void split(TextView description) {
        if (description == null || !(description.getParent() instanceof LinearLayout)) {
            return;
        }

        LinearLayout wrapper = (LinearLayout) description.getParent();
        LinearLayout bottom = findBottom(wrapper);
        if (bottom == null) {
            // Not the layout this patch rearranges.
            return;
        }

        TextView scoreView = findScoreView(bottom);
        if (scoreView == null) {
            return;
        }

        CharSequence text = description.getText();
        if (!(text instanceof Spanned)) {
            hide(scoreView, bottom, description, wrapper);
            return;
        }

        Spanned full = (Spanned) text;
        String plain = full.toString();
        int newline = plain.lastIndexOf('\n');
        if (newline < 0 || newline + 1 >= plain.length()) {
            // No score line on this post, or it was turned off.
            hide(scoreView, bottom, description, wrapper);
            return;
        }

        int start = newline + 1;
        int end = plain.length();

        SpannableString score = new SpannableString(full.subSequence(start, end));
        for (Object span : full.getSpans(start, end, Object.class)) {
            int spanStart = Math.max(0, full.getSpanStart(span) - start);
            int spanEnd = Math.min(score.length(), full.getSpanEnd(span) - start);
            if (spanEnd <= spanStart) {
                continue;
            }
            try {
                score.setSpan(span, spanStart, spanEnd, full.getSpanFlags(span));
            } catch (Throwable ignored) {
                // A span this container cannot hold is dropped; the rest still draws.
            }
        }

        // Keep the author line, and everything standing over it, in the description.
        description.setText(full.subSequence(0, newline));

        scoreView.setTextSize(TypedValue.COMPLEX_UNIT_PX, description.getTextSize());
        scoreView.setTypeface(description.getTypeface());
        scoreView.setTextColor(description.getCurrentTextColor());
        scoreView.setPadding(
                description.getPaddingLeft(), 0, description.getPaddingRight(), 0);
        scoreView.setText(score);
        scoreView.setVisibility(View.VISIBLE);

        // The score takes the leftover width, which pushes the flair to the right edge.
        if (scoreView.getLayoutParams() instanceof LinearLayout.LayoutParams) {
            LinearLayout.LayoutParams params =
                    (LinearLayout.LayoutParams) scoreView.getLayoutParams();
            params.width = 0;
            params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            params.weight = 1f;
            scoreView.setLayoutParams(params);
        }
        scoreView.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        bottom.setGravity(Gravity.CENTER_VERTICAL);

        fillHeight(description, wrapper);
    }

    /**
     * Stretches the text block over the whole row, so the title sits at the top, the score and
     * flair at the bottom, and the author line is centered between them.
     */
    private static void fillHeight(TextView description, LinearLayout wrapper) {
        View row = (View) wrapper.getParent();
        if (row == null) {
            return;
        }

        agree(description, true);
        wrapper.setGravity(Gravity.TOP);

        // Measure the row from the content first, then pin the text block to that height.
        ViewGroup.LayoutParams wrapperParams = wrapper.getLayoutParams();
        wrapperParams.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        wrapper.setLayoutParams(wrapperParams);

        row.post(() -> {
            int height = row.getHeight();
            if (height <= 0) {
                return;
            }
            ViewGroup.LayoutParams params = wrapper.getLayoutParams();
            if (params.height != height) {
                params.height = height;
                wrapper.setLayoutParams(params);
            }
        });
    }

    /** Gives a middle line a share of the leftover height, or none. */
    private static void agree(View view, boolean weighted) {
        if (!(view.getLayoutParams() instanceof LinearLayout.LayoutParams)) {
            return;
        }
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) view.getLayoutParams();
        params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        params.weight = weighted ? 1f : 0f;
        view.setLayoutParams(params);
        if (view instanceof TextView) {
            ((TextView) view).setGravity(weighted ? Gravity.CENTER_VERTICAL : Gravity.TOP);
        }
    }

    private static LinearLayout findBottom(ViewGroup wrapper) {
        for (int i = 0; i < wrapper.getChildCount(); i++) {
            View child = wrapper.getChildAt(i);
            if (child instanceof LinearLayout
                    && BOTTOM_TAG.equals(String.valueOf(child.getTag()))) {
                return (LinearLayout) child;
            }
        }
        return null;
    }

    private static TextView findScoreView(ViewGroup bottom) {
        for (int i = 0; i < bottom.getChildCount(); i++) {
            View child = bottom.getChildAt(i);
            if (child instanceof TextView && SCORE_TAG.equals(String.valueOf(child.getTag()))) {
                return (TextView) child;
            }
        }
        return null;
    }

    private static void hide(
            TextView scoreView, LinearLayout bottom, TextView description, LinearLayout wrapper) {
        scoreView.setText("");
        scoreView.setVisibility(View.GONE);
        // With no score to push against, align the flair itself to the right edge.
        bottom.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        releaseHeight(description, wrapper);
    }

    /** Returns the row to its content height when there is no score line to anchor at the bottom. */
    private static void releaseHeight(TextView description, LinearLayout wrapper) {
        agree(description, false);
        wrapper.setGravity(Gravity.CENTER_VERTICAL);

        ViewGroup.LayoutParams params = wrapper.getLayoutParams();
        params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        wrapper.setLayoutParams(params);
    }
}
