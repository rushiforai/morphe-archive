// SPDX-License-Identifier: GPL-3.0-only
package app.lensenhanced;

import android.content.Context;
import android.text.TextUtils;
import android.view.Gravity;
import android.widget.TextView;

/** A small inert result. Its click opens a local detail dialog, never an implicit intent. */
final class CodeChip extends TextView {
    CodeChip(Context context) {
        super(context);
        setTextSize(14);
        setTypeface(Appearance.MEDIUM);
        setGravity(Gravity.CENTER);
        setMaxLines(1);
        setEllipsize(TextUtils.TruncateAt.END);
        setMaxWidth(dp(296));
        setMinHeight(dp(48));
        setPadding(dp(16),dp(8),dp(16),dp(8));
        setCompoundDrawablePadding(dp(8));
        setElevation(dp(4));
        setFilterTouchesWhenObscured(true);
        setVisibility(GONE);
        setAccessibilityLiveRegion(ACCESSIBILITY_LIVE_REGION_POLITE);
        Appearance.press(this);
    }
    void style(Appearance a) {
        setTextColor(a.onTone);
        setCompoundDrawablesRelative(new ReviewIcon(ReviewIcon.Symbol.CODE,a.onTone,dp(20)),null,null,null);
        setBackground(a.control(a.tone, a.onTone, dp(28), dp(1)));
    }
    private int dp(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }
    void result(String value) {
        if (TextUtils.isEmpty(value)) {
            setVisibility(GONE);
            setText("");
        } else {
            boolean entering = getVisibility() != VISIBLE;
            setText(value);
            setVisibility(VISIBLE);
            if (entering) Appearance.enter(this);
        }
    }
}
