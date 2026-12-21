package dev.jason.gboardpatches.extension.settings;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;

/**
 * Standalone Version History dialog matching SBrowserX's amber/gold expandable card design.
 */
final class GboardVersionHistoryDialog {
    private GboardVersionHistoryDialog() {
    }

    static void show(Activity activity, boolean nightMode) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        try {
            GboardChangelogLocales.Ui ui = GboardChangelogLocales.ui(activity);
            List<GboardChangelogLocales.HistoryEntry> entries = GboardChangelogLocales.history(activity);

            Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCanceledOnTouchOutside(true);

            int outerSurface = nightMode ? 0xFF161B24 : 0xFFFFFFFF;
            int outerStroke = nightMode ? 0x22FFFFFF : 0x18243348;
            int textPrimary = nightMode ? 0xFFEDF1F7 : 0xFF141820;
            int textBody = nightMode ? 0xFFD3DCE8 : 0xFF2B3442;
            int amberAccent = nightMode ? 0xFFFBBF24 : 0xFFD97706;
            int amberFill = nightMode ? 0x243B2E0D : 0x14F59E0B;
            int amberStroke = nightMode ? 0xAAF59E0B : 0x88D97706;
            int dividerColor = nightMode ? 0x33F59E0B : 0x29D97706;
            int okColor = nightMode ? 0xFF4B8BF5 : 0xFF0A66FF;

            FrameLayout root = new FrameLayout(activity);
            int padH = dp(activity, 16);
            int padV = dp(activity, 22);
            root.setPadding(padH, padV, padH, padV);

            LinearLayout outerCard = new LinearLayout(activity);
            outerCard.setOrientation(LinearLayout.VERTICAL);
            int cardPad = dp(activity, 18);
            outerCard.setPadding(cardPad, cardPad, cardPad, cardPad);
            GradientDrawable outerBg = new GradientDrawable();
            outerBg.setColor(outerSurface);
            outerBg.setCornerRadius(dp(activity, 28));
            outerBg.setStroke(dp(activity, 1), outerStroke);
            outerCard.setBackground(outerBg);

            TextView title = new TextView(activity);
            title.setText(ui.history_row_title);
            title.setTextColor(textPrimary);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            titleLp.bottomMargin = dp(activity, 14);
            outerCard.addView(title, titleLp);

            ScrollView scroll = new ScrollView(activity);
            scroll.setVerticalScrollBarEnabled(false);

            LinearLayout amberCard = new LinearLayout(activity);
            amberCard.setOrientation(LinearLayout.VERTICAL);
            amberCard.setPadding(dp(activity, 14), dp(activity, 14), dp(activity, 14), dp(activity, 10));
            GradientDrawable amberBg = new GradientDrawable();
            amberBg.setColor(amberFill);
            amberBg.setCornerRadius(dp(activity, 18));
            amberBg.setStroke(
                    Math.max(1, Math.round(1.2f * activity.getResources().getDisplayMetrics().density)),
                    amberStroke);
            amberCard.setBackground(amberBg);

            LinearLayout amberHeader = new LinearLayout(activity);
            amberHeader.setOrientation(LinearLayout.HORIZONTAL);
            amberHeader.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams ahLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            ahLp.bottomMargin = dp(activity, 8);

            TextView ahTitle = new TextView(activity);
            ahTitle.setText(ui.history_card_title);
            ahTitle.setTextColor(amberAccent);
            ahTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            ahTitle.setTypeface(Typeface.DEFAULT_BOLD);
            amberHeader.addView(ahTitle, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView ahArrow = new TextView(activity);
            ahArrow.setText("\u25BE");
            ahArrow.setTextColor(amberAccent);
            ahArrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            amberHeader.addView(ahArrow);
            amberCard.addView(amberHeader, ahLp);

            for (int i = 0; i < entries.size(); i++) {
                GboardChangelogLocales.HistoryEntry entry = entries.get(i);
                amberCard.addView(buildExpandableRow(
                        activity, entry, amberAccent, textPrimary, textBody, dividerColor));
                if (i < entries.size() - 1) {
                    View divider = new View(activity);
                    divider.setBackgroundColor(dividerColor);
                    LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(activity, 1)));
                    amberCard.addView(divider, dLp);
                }
            }

            scroll.addView(amberCard);
            LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
            outerCard.addView(scroll, scrollLp);

            Button okBtn = new Button(activity);
            okBtn.setAllCaps(false);
            okBtn.setText(ui.ok);
            okBtn.setTextColor(Color.WHITE);
            okBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            okBtn.setTypeface(Typeface.DEFAULT_BOLD);
            okBtn.setStateListAnimator(null);
            GradientDrawable btnBg = new GradientDrawable();
            btnBg.setColor(okColor);
            btnBg.setCornerRadius(dp(activity, 999));
            okBtn.setBackground(btnBg);
            okBtn.setOnClickListener(v -> dialog.dismiss());

            LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 48));
            btnLp.topMargin = dp(activity, 14);
            outerCard.addView(okBtn, btnLp);

            root.addView(outerCard, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
            dialog.setContentView(root);

            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                DisplayMetrics dm = activity.getResources().getDisplayMetrics();
                int width = Math.min(dm.widthPixels, dp(activity, 480));
                int maxHeight = Math.round(dm.heightPixels * 0.80f);
                window.setLayout(width, maxHeight);
                window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                window.setDimAmount(nightMode ? 0.68f : 0.45f);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
                    window.getAttributes().setBlurBehindRadius(dp(activity, 20));
                }
            }

            dialog.show();
        } catch (Throwable ignored) {
        }
    }

    private static View buildExpandableRow(
            Context context,
            GboardChangelogLocales.HistoryEntry entry,
            int amberAccent,
            int textPrimary,
            int textBody,
            int dividerColor) {
        LinearLayout wrapper = new LinearLayout(context);
        wrapper.setOrientation(LinearLayout.VERTICAL);

        LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(context, 2), dp(context, 12), dp(context, 2), dp(context, 12));
        header.setClickable(true);
        header.setFocusable(true);

        TextView versionTv = new TextView(context);
        versionTv.setText("v" + entry.version);
        versionTv.setTextColor(amberAccent);
        versionTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        versionTv.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams vLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        vLp.rightMargin = dp(context, 12);
        header.addView(versionTv, vLp);

        TextView titleTv = new TextView(context);
        titleTv.setText(entry.title);
        titleTv.setTextColor(textPrimary);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        titleTv.setLineSpacing(dp(context, 2), 1.0f);
        header.addView(titleTv, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView chevron = new TextView(context);
        chevron.setText("\u25B8");
        chevron.setTextColor(amberAccent);
        chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cLp.leftMargin = dp(context, 10);
        header.addView(chevron, cLp);

        LinearLayout body = new LinearLayout(context);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setVisibility(View.GONE);
        body.setPadding(dp(context, 8), 0, dp(context, 6), dp(context, 12));
        for (String item : entry.items) {
            TextView bullet = new TextView(context);
            bullet.setText("\u2022 " + item);
            bullet.setTextColor(textBody);
            bullet.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            bullet.setLineSpacing(dp(context, 2), 1.05f);
            LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            bLp.bottomMargin = dp(context, 5);
            body.addView(bullet, bLp);
        }

        header.setOnClickListener(v -> {
            boolean expand = body.getVisibility() != View.VISIBLE;
            body.setVisibility(expand ? View.VISIBLE : View.GONE);
            chevron.setText(expand ? "\u25BE" : "\u25B8");
        });

        wrapper.addView(header);
        wrapper.addView(body);
        return wrapper;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
