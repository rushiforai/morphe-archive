package dev.jason.gboardpatches.extension.settings;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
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

import java.io.InputStream;

import dev.jason.gboardpatches.extension.R;

/**
 * Displays a One UI-styled floating "What's New" dialog with full background blur, matching
 * SBrowserX's release sheet.
 */
final class GboardWhatsNewSheet {
    static final String CURRENT_PATCHES_VERSION = "4.19.0";

    private GboardWhatsNewSheet() {
    }

    static boolean shouldShowForVersion(String lastSeenVersion) {
        return !CURRENT_PATCHES_VERSION.equals(lastSeenVersion);
    }

    static void maybeShow(Activity activity, boolean nightMode) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        if (!GboardPatchesSettings.isUserUnlocked(activity)) {
            return;
        }
        String lastSeen = GboardPatchesSettings.getLastSeenWhatsNewVersion(activity);
        if (!shouldShowForVersion(lastSeen)) {
            return;
        }
        GboardPatchesSettings.setLastSeenWhatsNewVersion(activity, CURRENT_PATCHES_VERSION);
        showDialog(activity, nightMode);
    }

    private static void showDialog(Activity activity, boolean nightMode) {
        try {
            Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCanceledOnTouchOutside(true);

            int outerSurface = nightMode ? 0xFF1B1E24 : 0xFFF8F9FC;
            int outerStroke = nightMode ? 0x26FFFFFF : 0x1A000000;
            int innerCardSurface = nightMode ? 0xFF232730 : 0xFFFFFFFF;
            int innerCardStroke = nightMode ? 0x1FFFFFFF : 0x14000000;
            int textPrimary = nightMode ? 0xFFF1F3F4 : 0xFF191C20;
            int textBody = nightMode ? 0xFFDADCE0 : 0xFF2C2F36;
            int addedTitleColor = nightMode ? 0xFF34C77B : 0xFF1E8E4E;
            int badgeBgColor = 0xFF1A73E8;
            int activeBtnColor = nightMode ? 0xFF4B8BF5 : 0xFF1A73E8;
            int disabledBtnColor = nightMode ? 0xFF2A2E37 : 0xFFE2E6ED;
            int disabledBtnText = nightMode ? 0xFF80868B : 0xFF747775;

            FrameLayout root = new FrameLayout(activity);
            int outerMarginH = dp(activity, 18);
            int outerMarginV = dp(activity, 24);
            root.setPadding(outerMarginH, outerMarginV, outerMarginH, outerMarginV);

            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            int cardPad = dp(activity, 20);
            card.setPadding(cardPad, cardPad, cardPad, cardPad);
            GradientDrawable cardBg = new GradientDrawable();
            cardBg.setColor(outerSurface);
            cardBg.setCornerRadius(dp(activity, 28));
            cardBg.setStroke(dp(activity, 1), outerStroke);
            card.setBackground(cardBg);

            // Header row: Title + v4.18.0 pill badge
            LinearLayout header = new LinearLayout(activity);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams headerLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            headerLp.bottomMargin = dp(activity, 16);

            TextView titleView = new TextView(activity);
            titleView.setText(GboardSettingsText.get(activity, R.string.gboard_patches_whats_new_title));
            titleView.setTextColor(textPrimary);
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
            titleView.setTypeface(Typeface.DEFAULT_BOLD);
            LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            titleLp.rightMargin = dp(activity, 10);
            header.addView(titleView, titleLp);

            TextView badge = new TextView(activity);
            badge.setText("v" + CURRENT_PATCHES_VERSION);
            badge.setTextColor(Color.WHITE);
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            badge.setTypeface(Typeface.DEFAULT_BOLD);
            badge.setPadding(dp(activity, 10), dp(activity, 4), dp(activity, 10), dp(activity, 4));
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setColor(badgeBgColor);
            badgeBg.setCornerRadius(dp(activity, 999));
            badge.setBackground(badgeBg);
            header.addView(badge);
            card.addView(header, headerLp);

            // Scrollable inner card
            ScrollView scroll = new ScrollView(activity);
            scroll.setVerticalScrollBarEnabled(false);

            LinearLayout innerCard = new LinearLayout(activity);
            innerCard.setOrientation(LinearLayout.VERTICAL);
            int innerPad = dp(activity, 16);
            innerCard.setPadding(innerPad, innerPad, innerPad, dp(activity, 12));
            GradientDrawable innerBg = new GradientDrawable();
            innerBg.setColor(innerCardSurface);
            innerBg.setCornerRadius(dp(activity, 18));
            innerBg.setStroke(dp(activity, 1), innerCardStroke);
            innerCard.setBackground(innerBg);

            TextView sectionLabel = new TextView(activity);
            sectionLabel.setText(GboardSettingsText.get(
                    activity, R.string.gboard_patches_whats_new_section_added));
            sectionLabel.setTextColor(addedTitleColor);
            sectionLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            sectionLabel.setTypeface(Typeface.DEFAULT_BOLD);
            LinearLayout.LayoutParams secLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            secLp.bottomMargin = dp(activity, 10);
            innerCard.addView(sectionLabel, secLp);

            int[] itemResIds = new int[] {
                    R.string.gboard_patches_whats_new_item_1,
                    R.string.gboard_patches_whats_new_item_2,
                    R.string.gboard_patches_whats_new_item_3,
                    R.string.gboard_patches_whats_new_item_4,
                    R.string.gboard_patches_whats_new_item_5
            };
            int blockBgColor = nightMode ? 0xFF2B303B : 0xFFF2F5FA;
            int blockStrokeColor = nightMode ? 0x26FFFFFF : 0x18000000;
            for (int i = 0; i < itemResIds.length; i++) {
                LinearLayout block = new LinearLayout(activity);
                block.setOrientation(LinearLayout.VERTICAL);
                int bPad = dp(activity, 14);
                block.setPadding(bPad, dp(activity, 12), bPad, dp(activity, 12));
                GradientDrawable blockBg = new GradientDrawable();
                blockBg.setColor(blockBgColor);
                blockBg.setCornerRadius(dp(activity, 16));
                blockBg.setStroke(dp(activity, 1), blockStrokeColor);
                block.setBackground(blockBg);

                String raw = GboardSettingsText.get(activity, itemResIds[i]);
                int sep = raw.indexOf(':');
                int fullwidthSep = raw.indexOf('：');
                if (fullwidthSep > 0 && (sep < 0 || fullwidthSep < sep)) {
                    sep = fullwidthSep;
                }
                if (sep > 0 && sep + 1 < raw.length()) {
                    TextView blockTitle = new TextView(activity);
                    blockTitle.setText(raw.substring(0, sep).trim());
                    blockTitle.setTextColor(textPrimary);
                    blockTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
                    blockTitle.setTypeface(Typeface.DEFAULT_BOLD);
                    LinearLayout.LayoutParams btLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    btLp.bottomMargin = dp(activity, 5);
                    block.addView(blockTitle, btLp);

                    TextView blockBody = new TextView(activity);
                    blockBody.setText(raw.substring(sep + 1).trim());
                    blockBody.setTextColor(textBody);
                    blockBody.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
                    blockBody.setLineSpacing(dp(activity, 3), 1.0f);
                    block.addView(blockBody);
                } else {
                    TextView blockBody = new TextView(activity);
                    blockBody.setText(raw);
                    blockBody.setTextColor(textBody);
                    blockBody.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
                    blockBody.setLineSpacing(dp(activity, 3), 1.0f);
                    block.addView(blockBody);
                }

                if (i == 0) {
                    addPreviewAsset(activity, block,
                            nightMode ? "settings-previews/whatsnew/shortcuts_dark.jpg"
                                    : "settings-previews/whatsnew/shortcuts_light.jpg");
                    addPreviewAsset(activity, block,
                            nightMode ? "settings-previews/whatsnew/toolbar_dark.jpg"
                                    : "settings-previews/whatsnew/toolbar_light.jpg");
                } else if (i == 4) {
                    addPreviewAsset(activity, block,
                            nightMode ? "settings-previews/whatsnew/clipboard_dark.jpg"
                                    : "settings-previews/whatsnew/clipboard_light.jpg");
                }

                LinearLayout.LayoutParams blockLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                blockLp.bottomMargin = (i == itemResIds.length - 1) ? 0 : dp(activity, 10);
                innerCard.addView(block, blockLp);
            }
            scroll.addView(innerCard);

            DisplayMetrics dm = activity.getResources().getDisplayMetrics();
            int maxCardHeight = Math.round(dm.heightPixels * 0.72f);
            LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            scrollLp.bottomMargin = dp(activity, 14);
            card.addView(scroll, scrollLp);

            // Confirmation checkbox row ("Спасибо, всё понятно" / "Thanks, got it")
            final boolean[] confirmed = new boolean[] { false };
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
                    activity, R.string.gboard_patches_whats_new_confirm));
            confirmLabel.setTextColor(textPrimary);
            confirmLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            confirmRow.addView(confirmLabel);
            card.addView(confirmRow);

            // One UI pill OK button
            Button okButton = new Button(activity);
            okButton.setAllCaps(false);
            okButton.setText(GboardSettingsText.get(activity, R.string.gboard_patches_whats_new_ack));
            okButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            okButton.setTypeface(Typeface.DEFAULT_BOLD);
            okButton.setStateListAnimator(null);
            okButton.setEnabled(false);

            GradientDrawable btnBg = new GradientDrawable();
            btnBg.setCornerRadius(dp(activity, 24));
            btnBg.setColor(disabledBtnColor);
            okButton.setBackground(btnBg);
            okButton.setTextColor(disabledBtnText);

            confirmRow.setOnClickListener(v -> {
                confirmed[0] = !confirmed[0];
                checkDrawable.setChecked(confirmed[0]);
                checkCircle.invalidate();
                okButton.setEnabled(confirmed[0]);
                btnBg.setColor(confirmed[0] ? activeBtnColor : disabledBtnColor);
                okButton.setTextColor(confirmed[0] ? Color.WHITE : disabledBtnText);
            });
            okButton.setOnClickListener(v -> dialog.dismiss());

            LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 48));
            card.addView(okButton, btnLp);

            FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER);
            root.addView(card, cardLp);

            // Cap scroll height if screen is compact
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
            // Never disrupt SettingsActivity startup.
        }
    }


    private static void addPreviewAsset(Activity activity, LinearLayout parent, String assetPath) {
        try (InputStream stream = activity.getAssets().open(assetPath)) {
            Bitmap bitmap = BitmapFactory.decodeStream(stream);
            if (bitmap == null) {
                return;
            }
            ImageView preview = new ImageView(activity);
            preview.setImageBitmap(bitmap);
            preview.setAdjustViewBounds(true);
            preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
            GradientDrawable mask = new GradientDrawable();
            mask.setCornerRadius(dp(activity, 14));
            mask.setColor(Color.TRANSPARENT);
            preview.setBackground(mask);
            preview.setClipToOutline(true);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(activity, 8);
            lp.bottomMargin = dp(activity, 2);
            parent.addView(preview, lp);
        } catch (Throwable ignored) {
            // Never disrupt What's New dialog if preview asset fails to decode.
        }
    }

    private static int dp(Context context, int dp) {
        return Math.round(dp * context.getResources().getDisplayMetrics().density);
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
            float cx = getBounds().exactCenterX();
            float cy = getBounds().exactCenterY();
            float r = Math.min(getBounds().width(), getBounds().height()) * 0.45f;
            if (checked) {
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(activeColor);
                canvas.drawCircle(cx, cy, r, paint);
                paint.setStyle(Paint.Style.STROKE);
                paint.setColor(Color.WHITE);
                paint.setStrokeWidth(Math.max(2f, r * 0.22f));
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setStrokeJoin(Paint.Join.ROUND);
                canvas.drawLine(cx - r * 0.36f, cy + r * 0.02f, cx - r * 0.08f, cy + r * 0.32f, paint);
                canvas.drawLine(cx - r * 0.08f, cy + r * 0.32f, cx + r * 0.40f, cy - r * 0.26f, paint);
            } else {
                paint.setStyle(Paint.Style.STROKE);
                paint.setColor(inactiveStrokeColor);
                paint.setStrokeWidth(Math.max(1.5f, r * 0.16f));
                canvas.drawCircle(cx, cy, r, paint);
            }
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
