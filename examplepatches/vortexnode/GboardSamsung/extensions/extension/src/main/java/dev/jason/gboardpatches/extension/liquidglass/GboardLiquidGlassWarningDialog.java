package dev.jason.gboardpatches.extension.liquidglass;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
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
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Centered One UI warning dialog with background blur shown whenever the Liquid Glass
 * settings screen is opened.
 */
final class GboardLiquidGlassWarningDialog {
    private GboardLiquidGlassWarningDialog() {
    }

    static void show(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        try {
            if (GboardLiquidGlassSettings.isWarningDismissed(activity)) {
                return;
            }
        } catch (Throwable ignored) {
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

            // Header: title + experimental badge
            LinearLayout header = new LinearLayout(activity);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams headerLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            headerLp.bottomMargin = dp(activity, 14);

            TextView titleView = new TextView(activity);
            titleView.setText(GboardSettingsText.get(
                    activity, R.string.gboard_patches_liquid_glass_title));
            titleView.setTextColor(textPrimary);
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f);
            titleView.setTypeface(Typeface.DEFAULT_BOLD);
            LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            titleLp.rightMargin = dp(activity, 10);
            header.addView(titleView, titleLp);

            TextView badge = new TextView(activity);
            badge.setText(GboardSettingsText.get(
                    activity, R.string.gboard_patches_liquid_glass_warning_badge));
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

            LinearLayout compatCard = buildCard(
                    activity,
                    GboardSettingsText.get(
                            activity, R.string.gboard_patches_liquid_glass_warning_compat_title),
                    GboardSettingsText.get(
                            activity, R.string.gboard_patches_liquid_glass_warning_compat_body),
                    blueAccent,
                    nightMode,
                    textBody);
            LinearLayout.LayoutParams compatLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            compatLp.bottomMargin = dp(activity, 10);
            bodyCol.addView(compatCard, compatLp);

            LinearLayout batteryCard = buildCard(
                    activity,
                    GboardSettingsText.get(
                            activity, R.string.gboard_patches_liquid_glass_warning_battery_title),
                    GboardSettingsText.get(
                            activity, R.string.gboard_patches_liquid_glass_warning_battery_body),
                    amberAccent,
                    nightMode,
                    textBody);
            bodyCol.addView(batteryCard, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            scroll.addView(bodyCol);

            DisplayMetrics dm = activity.getResources().getDisplayMetrics();
            int maxCardHeight = Math.round(dm.heightPixels * 0.84f);
            LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            scrollLp.bottomMargin = dp(activity, 14);
            card.addView(scroll, scrollLp);

            // Confirmation row with checkmark + "Окей, я понял" pill button
            final boolean[] checked = new boolean[] { false };
            LinearLayout confirmRow = new LinearLayout(activity);
            confirmRow.setOrientation(LinearLayout.HORIZONTAL);
            confirmRow.setGravity(Gravity.CENTER_VERTICAL);
            confirmRow.setPadding(dp(activity, 2), dp(activity, 4), dp(activity, 2), dp(activity, 12));

            ImageView checkCircle = new ImageView(activity);
            CheckCircleDrawable checkDrawable = new CheckCircleDrawable(
                    activeBtnColor, nightMode ? 0xFF5F6368 : 0xFFBDC1C6);
            checkCircle.setImageDrawable(checkDrawable);
            LinearLayout.LayoutParams checkLp = new LinearLayout.LayoutParams(
                    dp(activity, 22), dp(activity, 22));
            checkLp.rightMargin = dp(activity, 12);
            confirmRow.addView(checkCircle, checkLp);

            TextView confirmLabel = new TextView(activity);
            confirmLabel.setText(GboardSettingsText.get(
                    activity, R.string.gboard_patches_liquid_glass_warning_dont_show));
            confirmLabel.setTextColor(textPrimary);
            confirmLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            confirmRow.addView(confirmLabel);
            card.addView(confirmRow);

            Button okButton = new Button(activity);
            okButton.setAllCaps(false);
            okButton.setText(GboardSettingsText.get(
                    activity, R.string.gboard_patches_liquid_glass_warning_ack));
            okButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            okButton.setTypeface(Typeface.DEFAULT_BOLD);
            okButton.setStateListAnimator(null);

            GradientDrawable btnBg = new GradientDrawable();
            btnBg.setCornerRadius(dp(activity, 24));
            btnBg.setColor(activeBtnColor);
            okButton.setBackground(btnBg);
            okButton.setTextColor(Color.WHITE);

            confirmRow.setOnClickListener(v -> {
                checked[0] = !checked[0];
                checkDrawable.setChecked(checked[0]);
                checkCircle.invalidate();
            });
            okButton.setOnClickListener(v -> {
                if (checked[0]) {
                    GboardLiquidGlassSettings.writeWarningDismissed(activity, true);
                }
                dialog.dismiss();
            });

            card.addView(okButton, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 48)));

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
                dialog.setOnDismissListener(d -> activityDecor.setRenderEffect(null));
                dialog.setOnCancelListener(d -> activityDecor.setRenderEffect(null));
            }
            dialog.show();
        } catch (Throwable ignored) {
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

    private static final class CheckCircleDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int activeColor;
        private final int inactiveStrokeColor;
        private boolean checked;

        CheckCircleDrawable(int activeColor, int inactiveStrokeColor) {
            this.activeColor = activeColor;
            this.inactiveStrokeColor = inactiveStrokeColor;
        }

        void setChecked(boolean checked) {
            this.checked = checked;
        }

        @Override
        public void draw(Canvas canvas) {
            int w = getBounds().width();
            int h = getBounds().height();
            float cx = w * 0.5f;
            float cy = h * 0.5f;
            float r = Math.min(w, h) * 0.44f;
            if (checked) {
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(activeColor);
                canvas.drawCircle(cx, cy, r, paint);
                paint.setStyle(Paint.Style.STROKE);
                paint.setColor(Color.WHITE);
                paint.setStrokeWidth(Math.max(2f, r * 0.24f));
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setStrokeJoin(Paint.Join.ROUND);
                canvas.drawLine(cx - r * 0.42f, cy + r * 0.02f, cx - r * 0.1f, cy + r * 0.34f, paint);
                canvas.drawLine(cx - r * 0.1f, cy + r * 0.34f, cx + r * 0.46f, cy - r * 0.30f, paint);
            } else {
                paint.setStyle(Paint.Style.STROKE);
                paint.setColor(inactiveStrokeColor);
                paint.setStrokeWidth(Math.max(2f, r * 0.18f));
                canvas.drawCircle(cx, cy, r, paint);
            }
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter colorFilter) { paint.setColorFilter(colorFilter); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
