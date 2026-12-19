package app.template.extension;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Shader;
import android.text.Layout;
import android.view.View;
import android.widget.TextView;

/** Fit short stories to their natural height; fade the third line only for longer stories. */
final class CollapsibleStory extends TextView {
    private final Paint mask = new Paint();
    private final int lines = Appearance85.get(Preferences84.Option.STORY);
    private boolean expanded;
    private boolean overflow;
    private String story = "";

    CollapsibleStory(Context context) {
        super(context);
        setIncludeFontPadding(false);
        setMaxLines(Integer.MAX_VALUE);
        setEllipsize(null);
        setGravity(android.view.Gravity.TOP | android.view.Gravity.START);
        mask.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
        setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (!overflow) return;
                expanded = !expanded;
                requestLayout();
                invalidate();
            }
        });
        setClickable(false);
        setFocusable(false);
        // GONE also removes the parent LinearLayout's top margin for an empty story.
        setVisibility(View.GONE);
    }

    void setStory(String value) {
        String next = value == null ? "" : value.trim();
        // Unicode spaces can be present in a native description even without visible text.
        boolean blank = true;
        for (int i = 0; i < next.length(); i++) {
            char ch = next.charAt(i);
            if (!Character.isWhitespace(ch) && !Character.isSpaceChar(ch)) {
                blank = false;
                break;
            }
        }
        if (blank) next = "";
        if (next.equals(story)) return;
        story = next;
        setText(story);
        if (story.isEmpty()) {
            expanded = false;
            overflow = false;
            setClickable(false);
            setFocusable(false);
            setVisibility(View.GONE);
        } else {
            setVisibility(View.VISIBLE);
        }
        requestLayout();
    }

    void collapse() {
        if (!expanded) return;
        expanded = false;
        requestLayout();
        invalidate();
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        // Measure the COMPLETE text first, including natural wraps, Arabic/BiDi
        // text, fallback fonts and explicit newlines.
        super.onMeasure(widthSpec, MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
        Layout layout = getLayout();
        overflow = layout != null && lines > 0 && layout.getLineCount() > lines && !story.isEmpty();
        if (!overflow) expanded = false;
        if (isClickable() != overflow) setClickable(overflow);
        if (isFocusable() != overflow) setFocusable(overflow);
        if (overflow && !expanded) {
            // Preserve the existing three-line collapsed slot and fade for long stories.
            int height = getCompoundPaddingTop() + getCompoundPaddingBottom()
                    + Math.round(getLineHeight() * (float)lines);
            // Use actual line bounds when fallback fonts make the three lines taller.
            if (layout != null) height = Math.max(height, getCompoundPaddingTop()
                    + getCompoundPaddingBottom() + layout.getLineTop(Math.min(lines, layout.getLineCount())));
            setMeasuredDimension(getMeasuredWidth(), resolveSize(height, heightSpec));
        } else {
            // Short stories use the actual TextView height (not a three-line minimum).
            // An empty story is GONE; zero is also safe if measured directly.
            setMeasuredDimension(getMeasuredWidth(), resolveSize(story.isEmpty() ? 0 : getMeasuredHeight(), heightSpec));
        }
    }

    @Override protected void onDraw(Canvas canvas) {
        if (expanded || !overflow || getLayout() == null) {
            super.onDraw(canvas);
            return;
        }
        float bottom = getHeight() - getCompoundPaddingBottom();
        float start = getCompoundPaddingTop() + getLayout().getLineTop(lines-1);
        if (bottom <= start || getWidth() == 0) {
            super.onDraw(canvas);
            return;
        }
        // Mask only our text. A background-colour gradient would paint a solid stripe across
        // the backdrop, which is why this uses a transparent alpha mask instead.
        int saved = canvas.saveLayer(0, 0, getWidth(), getHeight(), null);
        try {
            super.onDraw(canvas);
            mask.setShader(new LinearGradient(0, start, 0, bottom,
                    0xFFFFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, getWidth(), getHeight(), mask);
        } finally {
            canvas.restoreToCount(saved);
        }
    }
}
