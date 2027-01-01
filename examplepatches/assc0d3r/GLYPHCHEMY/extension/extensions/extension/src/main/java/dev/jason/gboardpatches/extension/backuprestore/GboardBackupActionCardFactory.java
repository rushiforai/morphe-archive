package dev.jason.gboardpatches.extension.backuprestore;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;

/**
 * Shared Material 3 / One UI accented button card (tinted fill + crisp stroke + bold accent text)
 * used consistently across Restore Preview and Restore Result screens.
 */
final class GboardBackupActionCardFactory {
    private GboardBackupActionCardFactory() {
    }

    static GboardPatchesSettingsContract.CustomViewRow create(
            String title, String summary, boolean enabled, Runnable onClick) {
        return new GboardPatchesSettingsContract.CustomViewRow(host -> {
            Context ctx = host.getContext();
            boolean dark = (ctx.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;

            LinearLayout wrapper = new LinearLayout(ctx);
            wrapper.setOrientation(LinearLayout.VERTICAL);
            wrapper.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            int outerH = dp(ctx, 12);
            int outerV = dp(ctx, 6);
            wrapper.setPadding(outerH, outerV, outerH, outerV);

            LinearLayout card = new LinearLayout(ctx);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(ctx, 18), dp(ctx, 15), dp(ctx, 18), dp(ctx, 15));

            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.RECTANGLE);
            bg.setCornerRadius(dp(ctx, 18));
            if (enabled) {
                bg.setColor(dark ? 0x264B8BF5 : 0x1A1A73E8);
                bg.setStroke(Math.max(2, dp(ctx, 1)), dark ? 0x9968A8FF : 0x801A73E8);
            } else {
                bg.setColor(dark ? 0x14FFFFFF : 0x0D000000);
                bg.setStroke(dp(ctx, 1), dark ? 0x24FFFFFF : 0x1A000000);
            }
            card.setBackground(bg);
            card.setClickable(enabled);
            card.setFocusable(enabled);
            card.setEnabled(enabled);

            TextView titleView = new TextView(ctx);
            titleView.setText(title);
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            titleView.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            titleView.setTextColor(enabled
                    ? (dark ? 0xFF8AB4F8 : 0xFF1557B0)
                    : (dark ? 0x66FFFFFF : 0x66000000));
            card.addView(titleView);

            if (summary != null && !summary.isEmpty()) {
                TextView subView = new TextView(ctx);
                subView.setText(summary);
                subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                subView.setTextColor(enabled
                        ? (dark ? 0xCCDADCE0 : 0xCC2C2F36)
                        : (dark ? 0x4DFFFFFF : 0x4D000000));
                LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                subLp.topMargin = dp(ctx, 4);
                card.addView(subView, subLp);
            }

            if (enabled && onClick != null) {
                card.setOnClickListener(v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    onClick.run();
                });
            }

            wrapper.addView(card, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            return wrapper;
        });
    }

    private static int dp(Context context, int dp) {
        return Math.max(1, Math.round(dp * context.getResources().getDisplayMetrics().density));
    }
}
