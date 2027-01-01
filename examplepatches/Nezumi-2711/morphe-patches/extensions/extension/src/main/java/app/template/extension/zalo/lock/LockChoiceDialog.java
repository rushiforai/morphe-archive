package app.template.extension.zalo.lock;

import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.TextView;

import app.template.extension.zalo.ui.ZaloUi;

/** A small single-choice dialog in Zalo's look: a heading, an optional note and one radio row per choice, at most half the screen high. Picking a row closes it. */
public final class LockChoiceDialog {
    private LockChoiceDialog() { }

    public interface OnChoice {
        void chosen(int index);
    }

    public static void show(Context context, boolean dark, String title, String note, String[] labels, int selected,
            OnChoice onChoice) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        int accent = ZaloUi.accentColor(dark);
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(0, dp(context, 20), 0, dp(context, 12));
        GradientDrawable background = new GradientDrawable();
        background.setColor(ZaloUi.dialogColor(context, dark));
        background.setCornerRadius(dp(context, 12));
        box.setBackground(background);

        TextView heading = ZaloUi.text(context, title, dark);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        heading.setTypeface(Typeface.create(heading.getTypeface(), Typeface.BOLD));
        heading.setPadding(dp(context, 20), 0, dp(context, 20), dp(context, 8));
        box.addView(heading, matchWrap());

        if (note != null && !note.isEmpty()) {
            TextView body = ZaloUi.text(context, note, dark);
            body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            body.setTextColor(ZaloUi.secondaryText(dark));
            body.setPadding(dp(context, 20), 0, dp(context, 20), dp(context, 8));
            box.addView(body, matchWrap());
        }

        LinearLayout rows = new LinearLayout(context);
        rows.setOrientation(LinearLayout.VERTICAL);
        int maxListHeight = context.getResources().getDisplayMetrics().heightPixels / 2;
        ScrollView scroll = new ScrollView(context) {
            @Override
            protected void onMeasure(int widthSpec, int heightSpec) {
                int limit = MeasureSpec.getMode(heightSpec) == MeasureSpec.UNSPECIFIED ? maxListHeight
                    : Math.min(maxListHeight, MeasureSpec.getSize(heightSpec));
                super.onMeasure(widthSpec, MeasureSpec.makeMeasureSpec(limit, MeasureSpec.AT_MOST));
            }
        };
        // Shows that a long list goes on.
        scroll.setVerticalFadingEdgeEnabled(true);
        scroll.setFadingEdgeLength(dp(context, 32));
        scroll.addView(rows);
        // The weight lets a long list shrink to the screen and scroll.
        box.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        for (int index = 0; index < labels.length; index++) {
            final int choice = index;
            LinearLayout row = new LinearLayout(context);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(context, 48));
            row.setPadding(dp(context, 14), dp(context, 4), dp(context, 20), dp(context, 4));
            TypedValue ripple = new TypedValue();
            if (context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, ripple, true)) {
                row.setBackgroundResource(ripple.resourceId);
            }
            RadioButton radio = new RadioButton(context);
            radio.setClickable(false);
            radio.setFocusable(false);
            radio.setChecked(index == selected);
            radio.setButtonTintList(new ColorStateList(
                new int[][] { { android.R.attr.state_checked }, { } },
                new int[] { accent, ZaloUi.secondaryText(dark) }));
            row.addView(radio, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            TextView text = ZaloUi.text(context, labels[index], dark);
            text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            if (index == selected) {
                text.setTextColor(accent);
                text.setTypeface(Typeface.create(text.getTypeface(), Typeface.BOLD));
            }
            LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            textParams.leftMargin = dp(context, 6);
            row.addView(text, textParams);
            row.setOnClickListener(view -> {
                dialog.dismiss();
                if (onChoice != null) onChoice.chosen(choice);
            });
            rows.addView(row, matchWrap());
        }

        dialog.setContentView(box);
        Window window = dialog.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(0x00000000));
        dialog.show();
        int width = Math.min(context.getResources().getDisplayMetrics().widthPixels - dp(context, 48), dp(context, 320));
        window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (selected >= 0 && selected < rows.getChildCount()) {
            View row = rows.getChildAt(selected);
            scroll.post(() -> scroll.scrollTo(0, row.getTop() - (scroll.getHeight() - row.getHeight()) / 2));
        }
    }

    private static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
