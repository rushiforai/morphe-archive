package com.waze.gw;

import android.content.Context;
import android.graphics.BitmapFactory;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.IOException;
import java.io.InputStream;

/** All choices participate in the page's vertical scroll, including the selected one. */
final class SettingsPreviewGrid extends ViewGroup {
    private static final int GAP_DP = 10;
    private final float ratio;
    private final int gap;
    private int columns, cellWidth, cellHeight;

    static void add(LinearLayout parent, float ratio, Card... choices) {
        SettingsPreviewGrid grid = new SettingsPreviewGrid(parent.getContext(), ratio);
        for (Card choice : choices) grid.addView(choice);
        parent.addView(grid, LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
    }

    private SettingsPreviewGrid(Context context, float ratio) {
        super(context);
        this.ratio = ratio;
        gap = dp(GAP_DP);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    // Use the detail pane's actual width. Four choices form two pairs until all four fit.
    static int columnCount(int count, float widthDp, float fontScale, boolean panorama) {
        float scale = Math.max(1f, fontScale);
        if (count == 4 && widthDp >= 4 * 140 * scale + 3 * GAP_DP) return 4;
        if (count == 3) return widthDp >= 3 * 102 * scale + 2 * GAP_DP ? 3 : 1;
        float minimum = panorama ? 264 : 124;
        return count >= 2 && widthDp >= 2 * minimum * scale + GAP_DP ? 2 : 1;
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec);
        float widthDp = width / getResources().getDisplayMetrics().density;
        int count = getChildCount();
        columns = columnCount(count, widthDp, getResources().getConfiguration().fontScale, ratio > 2f);
        cellWidth = Math.max(1, (width - (columns - 1) * gap) / columns);
        int spec = MeasureSpec.makeMeasureSpec(cellWidth, MeasureSpec.EXACTLY);
        int maxPreview = dp(ratio > 2f ? 220 : 134);
        int previewHeight = Math.min(maxPreview, Math.max(dp(60), Math.round((cellWidth - dp(16)) / ratio)));

        // Measure wrapped captions before equalizing the cards. Large text never covers the image.
        cellHeight = 0;
        for (int i = 0; i < count; i++) {
            Card card = (Card) getChildAt(i);
            card.preview.getLayoutParams().height = previewHeight;
            card.measure(spec, MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
            cellHeight = Math.max(cellHeight, card.getMeasuredHeight());
        }
        for (int i = 0; i < count; i++)
            getChildAt(i).measure(spec, MeasureSpec.makeMeasureSpec(cellHeight, MeasureSpec.EXACTLY));
        int rows = (count + columns - 1) / columns;
        setMeasuredDimension(width, resolveSize(rows * cellHeight + Math.max(0, rows - 1) * gap, heightSpec));
    }

    @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
        for (int i = 0; i < getChildCount(); i++) {
            int column = i % columns;
            if (getLayoutDirection() == LAYOUT_DIRECTION_RTL) column = columns - 1 - column;
            int left = column * (cellWidth + gap);
            int top = (i / columns) * (cellHeight + gap);
            getChildAt(i).layout(left, top, left + cellWidth, top + cellHeight);
        }
    }

    static final class Card extends FrameLayout {
        private final SettingsTheme theme;
        private final ImageView preview;
        private final TextView check;

        Card(Context context, SettingsTheme theme, String asset, String label, boolean rounded) {
            super(context);
            this.theme = theme;
            setClickable(true);
            setFocusable(true);
            setContentDescription(label);
            LinearLayout content = new LinearLayout(context);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            content.setPadding(theme.dp(8), theme.dp(8), theme.dp(8), theme.dp(10));
            preview = new ImageView(context);
            preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
            if (rounded) {
                preview.setClipToOutline(true);
                preview.setOutlineProvider(new ViewOutlineProvider() {
                    @Override public void getOutline(View v, Outline outline) {
                        outline.setRoundRect(0, 0, v.getWidth(), v.getHeight(), theme.dp(10));
                    }
                });
            }
            try (InputStream stream = context.getAssets().open(asset)) {
                preview.setImageBitmap(BitmapFactory.decodeStream(stream));
            } catch (IOException ignored) { }
            content.addView(preview, LayoutParams.MATCH_PARENT, 0);

            TextView caption = new TextView(context);
            caption.setText(label);
            caption.setTextSize(14);
            caption.setTextColor(theme.text);
            caption.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            caption.setGravity(Gravity.CENTER);
            caption.setPadding(0, theme.dp(8), 0, 0);
            content.addView(caption, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT,
                    LayoutParams.WRAP_CONTENT, 1f));
            addView(content, LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);

            check = new TextView(context);
            check.setText("✓");
            check.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16);
            check.setTextColor(theme.onPrimary);
            check.setTypeface(Typeface.DEFAULT_BOLD);
            check.setGravity(Gravity.CENTER);
            check.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            GradientDrawable dot = new GradientDrawable();
            dot.setShape(GradientDrawable.OVAL);
            dot.setColor(theme.primary);
            dot.setStroke(theme.dp(2), theme.surface);
            check.setBackground(dot);
            LayoutParams lp = new LayoutParams(theme.dp(26), theme.dp(26), Gravity.TOP | Gravity.END);
            lp.topMargin = theme.dp(5);
            lp.setMarginEnd(theme.dp(5));
            addView(check, lp);
        }

        void mark(boolean selected) {
            setSelected(selected);
            GradientDrawable bg = theme.shape(theme.surface, 16, 16);
            bg.setStroke(theme.dp(selected ? 3 : 1), selected ? theme.primary : theme.outline);
            setBackground(bg);
            setPadding(0, 0, 0, 0);
            check.setVisibility(selected ? VISIBLE : GONE);
        }
    }
}
