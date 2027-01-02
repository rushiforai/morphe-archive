package dev.jason.gboardpatches.extension.spacebargesture;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.RenderEffect;
import android.graphics.Shader;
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

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Centered One UI confirmation dialog (same visual language as the Liquid Glass warning) shown
 * before enabling the experimental per-app language memory. Explains where the feature works and
 * where it intentionally stays inactive. {@code onConfirm} runs only on "Enable"; any other way
 * of closing the dialog runs {@code onCancel} exactly once.
 */
final class GboardPerAppLanguageInfoDialog {
    private GboardPerAppLanguageInfoDialog() {
    }

    static boolean show(Activity activity, Runnable onConfirm, Runnable onCancel) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return false;
        }
        try {
            boolean nightMode = (activity.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;

            Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCanceledOnTouchOutside(true);

            int outerSurface = nightMode ? 0xFF171A21 : 0xFFF8F9FC;
            int outerStroke = nightMode ? 0x26FFFFFF : 0x1A000000;
            int textPrimary = nightMode ? 0xFFF1F3F4 : 0xFF191C20;
            int textBody = nightMode ? 0xFFDADCE0 : 0xFF2C2F36;
            int blueAccent = nightMode ? 0xFF60A5FA : 0xFF0381FE;
            int amberAccent = nightMode ? 0xFFFBBF24 : 0xFFD97706;
            int activeBtnColor = nightMode ? 0xFF4B8BF5 : 0xFF0381FE;

            FrameLayout root = new FrameLayout(activity);
            root.setPadding(dp(activity, 16), dp(activity, 22), dp(activity, 16), dp(activity, 22));

            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            int cardPad = dp(activity, 18);
            card.setPadding(cardPad, cardPad, cardPad, cardPad);
            GradientDrawable cardBg = new GradientDrawable();
            cardBg.setColor(outerSurface);
            cardBg.setCornerRadius(dp(activity, 28));
            cardBg.setStroke(dp(activity, 1), outerStroke);
            card.setBackground(cardBg);

            LinearLayout header = new LinearLayout(activity);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams headerLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            headerLp.bottomMargin = dp(activity, 14);

            TextView titleView = new TextView(activity);
            titleView.setText(GboardSettingsText.get(
                    activity, R.string.gboard_patches_per_app_language_title));
            titleView.setTextColor(textPrimary);
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f);
            titleView.setTypeface(Typeface.DEFAULT_BOLD);
            LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            titleLp.rightMargin = dp(activity, 10);
            header.addView(titleView, titleLp);

            TextView badge = new TextView(activity);
            badge.setText(GboardSettingsText.get(
                    activity, R.string.gboard_patches_per_app_language_section));
            badge.setTextColor(Color.WHITE);
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            badge.setTypeface(Typeface.DEFAULT_BOLD);
            badge.setPadding(dp(activity, 10), dp(activity, 4), dp(activity, 10), dp(activity, 4));
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setColor(activeBtnColor);
            badgeBg.setCornerRadius(dp(activity, 999));
            badge.setBackground(badgeBg);
            header.addView(badge);
            card.addView(header, headerLp);

            ScrollView scroll = new ScrollView(activity);
            scroll.setVerticalScrollBarEnabled(false);
            LinearLayout bodyCol = new LinearLayout(activity);
            bodyCol.setOrientation(LinearLayout.VERTICAL);

            LinearLayout worksCard = buildCard(
                    activity,
                    GboardSettingsText.get(
                            activity, R.string.gboard_patches_per_app_language_dialog_works_title),
                    GboardSettingsText.get(
                            activity, R.string.gboard_patches_per_app_language_dialog_works_body),
                    blueAccent,
                    nightMode,
                    textBody);
            LinearLayout.LayoutParams worksLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            worksLp.bottomMargin = dp(activity, 10);
            bodyCol.addView(worksCard, worksLp);

            LinearLayout limitsCard = buildCard(
                    activity,
                    GboardSettingsText.get(
                            activity, R.string.gboard_patches_per_app_language_dialog_limits_title),
                    GboardSettingsText.get(
                            activity, R.string.gboard_patches_per_app_language_dialog_limits_body),
                    amberAccent,
                    nightMode,
                    textBody);
            bodyCol.addView(limitsCard, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            scroll.addView(bodyCol);

            DisplayMetrics dm = activity.getResources().getDisplayMetrics();
            int maxCardHeight = Math.round(dm.heightPixels * 0.84f);
            LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            scrollLp.bottomMargin = dp(activity, 16);
            card.addView(scroll, scrollLp);

            final boolean[] confirmed = new boolean[] { false };
            final boolean[] finished = new boolean[] { false };

            Button enableButton = new Button(activity);
            enableButton.setAllCaps(false);
            enableButton.setText(GboardSettingsText.get(
                    activity, R.string.gboard_patches_per_app_language_dialog_enable));
            enableButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            enableButton.setTypeface(Typeface.DEFAULT_BOLD);
            enableButton.setStateListAnimator(null);
            GradientDrawable btnBg = new GradientDrawable();
            btnBg.setCornerRadius(dp(activity, 24));
            btnBg.setColor(activeBtnColor);
            enableButton.setBackground(btnBg);
            enableButton.setTextColor(Color.WHITE);
            enableButton.setOnClickListener(v -> {
                confirmed[0] = true;
                dialog.dismiss();
            });
            card.addView(enableButton, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 48)));

            Button cancelButton = new Button(activity);
            cancelButton.setAllCaps(false);
            cancelButton.setText(GboardSettingsText.get(
                    activity, R.string.gboard_patches_per_app_language_dialog_cancel));
            cancelButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            cancelButton.setStateListAnimator(null);
            cancelButton.setBackground(new ColorDrawable(Color.TRANSPARENT));
            cancelButton.setTextColor(blueAccent);
            cancelButton.setOnClickListener(v -> dialog.dismiss());
            LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 44));
            cancelLp.topMargin = dp(activity, 4);
            card.addView(cancelButton, cancelLp);

            FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER);
            root.addView(card, cardLp);

            scroll.post(() -> {
                int usedHeight = card.getHeight() - scroll.getHeight();
                int allowedScroll = Math.max(dp(activity, 160), maxCardHeight - usedHeight);
                if (scroll.getHeight() > allowedScroll) {
                    ViewGroup.LayoutParams lp = scroll.getLayoutParams();
                    lp.height = allowedScroll;
                    scroll.setLayoutParams(lp);
                }
            });

            dialog.setContentView(root);
            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                window.setGravity(Gravity.CENTER);
                window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                WindowManager.LayoutParams attrs = window.getAttributes();
                attrs.dimAmount = nightMode ? 0.55f : 0.38f;
                if (Build.VERSION.SDK_INT >= 31) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
                    attrs.setBlurBehindRadius(45);
                }
                window.setAttributes(attrs);
            }
            final View activityDecor = activity.getWindow() == null
                    ? null
                    : activity.getWindow().getDecorView();
            if (Build.VERSION.SDK_INT >= 31 && activityDecor != null) {
                activityDecor.setRenderEffect(
                        RenderEffect.createBlurEffect(34f, 34f, Shader.TileMode.CLAMP));
            }
            // OnDismiss fires for every close path (button, back, outside tap), so the result
            // callback is delivered exactly once from here.
            dialog.setOnDismissListener(d -> {
                if (Build.VERSION.SDK_INT >= 31 && activityDecor != null) {
                    activityDecor.setRenderEffect(null);
                }
                if (finished[0]) {
                    return;
                }
                finished[0] = true;
                Runnable result = confirmed[0] ? onConfirm : onCancel;
                if (result != null) {
                    try {
                        result.run();
                    } catch (Throwable ignored) {
                    }
                }
            });
            dialog.show();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static LinearLayout buildCard(
            Activity activity,
            String title,
            String body,
            int accentColor,
            boolean nightMode,
            int textBody) {
        LinearLayout block = new LinearLayout(activity);
        block.setOrientation(LinearLayout.VERTICAL);
        block.setPadding(dp(activity, 14), dp(activity, 12), dp(activity, 14), dp(activity, 12));
        GradientDrawable blockBg = new GradientDrawable();
        blockBg.setColor(withAlpha(accentColor, nightMode ? 34 : 22));
        blockBg.setCornerRadius(dp(activity, 18));
        blockBg.setStroke(dp(activity, 1), withAlpha(accentColor, nightMode ? 95 : 80));
        block.setBackground(blockBg);

        TextView blockTitle = new TextView(activity);
        blockTitle.setText(title);
        blockTitle.setTextColor(accentColor);
        blockTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        blockTitle.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams btLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btLp.bottomMargin = dp(activity, 5);
        block.addView(blockTitle, btLp);

        TextView blockBody = new TextView(activity);
        blockBody.setText(body);
        blockBody.setTextColor(textBody);
        blockBody.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        blockBody.setLineSpacing(dp(activity, 3), 1.0f);
        block.addView(blockBody);
        return block;
    }

    private static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | ((Math.max(0, Math.min(255, alpha))) << 24);
    }

    private static int dp(Context context, float value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics()));
    }
}
