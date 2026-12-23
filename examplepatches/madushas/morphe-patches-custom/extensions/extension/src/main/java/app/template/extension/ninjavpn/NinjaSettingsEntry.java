package app.template.extension.ninjavpn;

import android.content.Context;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.template.extension.shared.settings.MorpheFab;
import app.template.extension.shared.settings.MorpheTheme;

/**
 * Adds a native-styled "Morphe settings" row at the top of Ninja VPN's own
 * settings sheet ({@code SheetSettings}). The sheet is a native bottom sheet, so
 * the entry lives inside it rather than as a floating fallback button.
 */
public final class NinjaSettingsEntry {
    public static final String TAG = "morphe_ninja_settings_row";
    public static final String LABEL = "Morphe settings";

    private NinjaSettingsEntry() {
    }

    public static void onSettingsSheetCreated(Object sheet) {
        try {
            if (!(sheet instanceof ViewGroup)) return;
            ViewGroup parent = (ViewGroup) sheet;
            if (parent.findViewWithTag(TAG) != null) return;
            Context context = parent.getContext();
            if (context == null) return;

            MorpheTheme theme = MorpheTheme.fromHostTheme(context);
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setTag(TAG);
            row.setClickable(true);
            row.setFocusable(true);
            row.setContentDescription(LABEL);
            int padH = dp(context, 20);
            int padV = dp(context, 15);
            row.setPadding(padH, padV, padH, padV);
            try {
                TypedValue selectable = new TypedValue();
                if (context.getTheme().resolveAttribute(
                        android.R.attr.selectableItemBackground, selectable, true)) {
                    row.setBackgroundResource(selectable.resourceId);
                }
            } catch (Throwable ignored) {
            }

            TextView title = new TextView(context);
            title.setText(LABEL);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            title.setTextColor(theme.textPrimary);
            row.addView(title, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView chevron = new TextView(context);
            chevron.setText("\u203a");
            chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
            chevron.setTextColor(theme.accent);
            row.addView(chevron, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            row.setOnClickListener(v -> MorpheFab.open(
                    context, NinjaSettingsActivity.class.getName()));
            int index = Math.min(1, parent.getChildCount());
            parent.addView(row, index, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        } catch (Throwable ignored) {
            // Fail open: the settings sheet keeps its stock rows.
        }
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
