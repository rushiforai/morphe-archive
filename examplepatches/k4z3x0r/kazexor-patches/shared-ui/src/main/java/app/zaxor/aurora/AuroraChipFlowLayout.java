/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// shared-ui/src/main/java/app/zaxor/aurora/AuroraChipFlowLayout.java
// Java / Android API 26+ / RTL-aware multi-line wrapping chip/pill container (zero horizontal overflow)

package app.zaxor.aurora;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

/**
 * Clean-room flow-wrapping layout for Aurora X0R v6.0 filter chips, telemetry pills, and action badges.
 * Automatically wraps items onto the next row when horizontal space runs out (respecting RTL).
 */
public class AuroraChipFlowLayout extends ViewGroup {

    private int horizontalGapPx;
    private int verticalGapPx;

    public AuroraChipFlowLayout(Context context) {
        super(context);
        float dp = context != null ? context.getResources().getDisplayMetrics().density : 1f;
        this.horizontalGapPx = Math.round(8f * dp);
        this.verticalGapPx = Math.round(8f * dp);
    }

    public void setGapsDp(int horizontalDp, int verticalDp) {
        float dp = getResources().getDisplayMetrics().density;
        this.horizontalGapPx = Math.max(0, Math.round(horizontalDp * dp));
        this.verticalGapPx = Math.max(0, Math.round(verticalDp * dp));
        requestLayout();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int maxWidth = MeasureSpec.getMode(widthMeasureSpec) == MeasureSpec.UNSPECIFIED
                ? Integer.MAX_VALUE
                : Math.max(0, MeasureSpec.getSize(widthMeasureSpec) - getPaddingLeft() - getPaddingRight());

        int lineWidth = 0;
        int lineHeight = 0;
        int totalHeight = getPaddingTop() + getPaddingBottom();
        int maxUsedWidth = 0;

        int childCount = getChildCount();
        for (int i = 0; i < childCount; i++) {
            View child = getChildAt(i);
            if (child.getVisibility() == GONE) continue;
            measureChild(child, widthMeasureSpec, heightMeasureSpec);
            int cw = child.getMeasuredWidth();
            int ch = child.getMeasuredHeight();

            if (lineWidth > 0 && lineWidth + horizontalGapPx + cw > maxWidth) {
                totalHeight += lineHeight + verticalGapPx;
                maxUsedWidth = Math.max(maxUsedWidth, lineWidth);
                lineWidth = cw;
                lineHeight = ch;
            } else {
                if (lineWidth > 0) lineWidth += horizontalGapPx;
                lineWidth += cw;
                lineHeight = Math.max(lineHeight, ch);
            }
        }
        totalHeight += lineHeight;
        maxUsedWidth = Math.max(maxUsedWidth, lineWidth) + getPaddingLeft() + getPaddingRight();

        int finalW = resolveSize(maxUsedWidth, widthMeasureSpec);
        int finalH = resolveSize(totalHeight, heightMeasureSpec);
        setMeasuredDimension(finalW, finalH);
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        boolean rtl = getLayoutDirection() == LAYOUT_DIRECTION_RTL;
        int availWidth = Math.max(0, (r - l) - getPaddingLeft() - getPaddingRight());
        int x = 0;
        int y = getPaddingTop();
        int rowHeight = 0;

        int childCount = getChildCount();
        for (int i = 0; i < childCount; i++) {
            View child = getChildAt(i);
            if (child.getVisibility() == GONE) continue;
            int cw = child.getMeasuredWidth();
            int ch = child.getMeasuredHeight();

            if (x > 0 && x + horizontalGapPx + cw > availWidth) {
                y += rowHeight + verticalGapPx;
                x = 0;
                rowHeight = 0;
            } else if (x > 0) {
                x += horizontalGapPx;
            }

            int childLeft = rtl ? (getPaddingLeft() + availWidth - x - cw) : (getPaddingLeft() + x);
            child.layout(childLeft, y, childLeft + cw, y + ch);
            x += cw;
            rowHeight = Math.max(rowHeight, ch);
        }
    }
}
