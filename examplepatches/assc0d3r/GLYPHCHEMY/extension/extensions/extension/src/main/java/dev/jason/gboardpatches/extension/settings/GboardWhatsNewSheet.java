package dev.jason.gboardpatches.extension.settings;

// Adapted from vortexnode/GboardSamsung (GPL-3.0); attribution is recorded in THIRD-PARTY-NOTICES.md.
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
import android.graphics.ImageDecoder;
import android.graphics.Outline;
import android.graphics.drawable.AnimatedImageDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.ViewOutlineProvider;
import android.widget.ImageView;
import java.io.InputStream;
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

import android.util.Log;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import dev.jason.gboardpatches.extension.R;

/**
 * Displays a One UI-styled floating "What's New" dialog matching SBrowserX's signature design:
 * 4 tinted semi-transparent cards with matching colored borders + a 5th amber-gold collapsible
 * version history accordion (auto-expanded when the user skipped earlier releases).
 */
final class GboardWhatsNewSheet {
    static final String CURRENT_PATCHES_VERSION = "1.0.64";
    private static final String LOG_TAG = "GboardWhatsNewSheet";

    static final class ReleaseEntry {
        final String version;
        final int[] itemResIds;

        ReleaseEntry(String version, int[] itemResIds) {
            this.version = version;
            this.itemResIds = itemResIds;
        }
    }

    private static final List<ReleaseEntry> RELEASES = Collections.unmodifiableList(Arrays.asList(
            new ReleaseEntry(
                    "1.0.64",
                    new int[] {
                            R.string.gboard_patches_whats_new_key_effects,
                            R.string.gboard_patches_whats_new_custom_sounds,
                            R.string.gboard_patches_whats_new_suggestion_ui
                    }),
            new ReleaseEntry(
                    "1.0.63",
                    new int[] {
                            R.string.gboard_patches_second_toolbar_summary,
                            R.string.gboard_patches_pref_clipboard_columns_summary,
                            R.string.gboard_patches_hide_long_press_accents_summary
                    })
    ));

    // SBrowserX signature 4-card palette (dark / light) + 5th amber-gold accordion
    private static final int[] CARD_ACCENTS_DARK = {
            0xFFF87171, // Coral-red (main)
            0xFF34D399, // Emerald green (new features)
            0xFF60A5FA, // One UI blue (sounds & UI)
            0xFFC084FC  // Soft purple (fixes & polish)
    };
    private static final int[] CARD_ACCENTS_LIGHT = {
            0xFFDC2626,
            0xFF059669,
            0xFF0381FE,
            0xFF7C3AED
    };

    private GboardWhatsNewSheet() {
    }

    static boolean shouldShowForVersion(String lastSeenVersion) {
        return lastSeenVersion == null
                || compareVersions(CURRENT_PATCHES_VERSION, lastSeenVersion) > 0;
    }

    static int compareVersions(String a, String b) {
        int[] pa = parseSemver(a);
        int[] pb = parseSemver(b);
        for (int i = 0; i < 3; i++) {
            if (pa[i] != pb[i]) {
                return Integer.compare(pa[i], pb[i]);
            }
        }
        return 0;
    }

    private static int[] parseSemver(String raw) {
        int[] out = new int[] {0, 0, 0};
        if (raw == null || raw.trim().isEmpty()) {
            return out;
        }
        String clean = raw.trim();
        if (clean.startsWith("v") || clean.startsWith("V")) {
            clean = clean.substring(1);
        }
        int dash = clean.indexOf('-');
        if (dash >= 0) {
            clean = clean.substring(0, dash);
        }
        String[] parts = clean.split("\\.");
        for (int i = 0; i < Math.min(3, parts.length); i++) {
            try {
                out[i] = Integer.parseInt(parts[i]);
            } catch (NumberFormatException ignored) {
            }
        }
        return out;
    }

    static List<ReleaseEntry> resolveReleasesToDisplay(String lastSeenVersion) {
        if (lastSeenVersion == null || lastSeenVersion.trim().isEmpty()) {
            return Collections.singletonList(RELEASES.get(0));
        }
        List<ReleaseEntry> missed = new ArrayList<>();
        for (ReleaseEntry entry : RELEASES) {
            if (compareVersions(entry.version, lastSeenVersion) > 0) {
                missed.add(entry);
            }
        }
        if (missed.isEmpty()) {
            return Collections.singletonList(RELEASES.get(0));
        }
        return missed;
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
        showDialog(activity, nightMode, lastSeen);
    }

    private static void showDialog(Activity activity, boolean nightMode, String lastSeenVersion) {
        final View activityDecor = activity.getWindow() == null
                ? null
                : activity.getWindow().getDecorView();
        try {
            Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCanceledOnTouchOutside(true);

            int outerSurface = nightMode ? 0xFF171A21 : 0xFFF8F9FC;
            int outerStroke = nightMode ? 0x26FFFFFF : 0x1A000000;
            int textPrimary = nightMode ? 0xFFF1F3F4 : 0xFF191C20;
            int textBody = nightMode ? 0xFFDADCE0 : 0xFF2C2F36;
            int badgeBgColor = 0xFF0381FE;
            int activeBtnColor = nightMode ? 0xFF4B8BF5 : 0xFF0381FE;
            int disabledBtnColor = nightMode ? 0xFF2A2E37 : 0xFFE2E6ED;
            int disabledBtnText = nightMode ? 0xFF80868B : 0xFF747775;
            int amberAccent = nightMode ? 0xFFFBBF24 : 0xFFD97706;

            FrameLayout root = new FrameLayout(activity);
            int outerMarginH = dp(activity, 16);
            int outerMarginV = dp(activity, 22);
            root.setPadding(outerMarginH, outerMarginV, outerMarginH, outerMarginV);

            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            int cardPad = dp(activity, 18);
            card.setPadding(cardPad, cardPad, cardPad, cardPad);
            GradientDrawable cardBg = new GradientDrawable();
            cardBg.setColor(outerSurface);
            cardBg.setCornerRadius(dp(activity, 28));
            cardBg.setStroke(dp(activity, 1), outerStroke);
            card.setBackground(cardBg);

            // Header row: Title + version pill
            LinearLayout header = new LinearLayout(activity);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams headerLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            headerLp.bottomMargin = dp(activity, 14);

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

            // Scrollable cards list
            ScrollView scroll = new ScrollView(activity);
            scroll.setVerticalScrollBarEnabled(false);

            LinearLayout cardsColumn = new LinearLayout(activity);
            cardsColumn.setOrientation(LinearLayout.VERTICAL);

            // 1. Current release: 4 tinted colored cards (SBrowserX style)
            ReleaseEntry latest = RELEASES.get(0);
            int[] accents = nightMode ? CARD_ACCENTS_DARK : CARD_ACCENTS_LIGHT;
            String uiLang = GboardSettingsText.languageTag(activity);
            boolean useRuMedia = uiLang != null && (uiLang.startsWith("ru") || uiLang.startsWith("uk"));
            for (int i = 0; i < latest.itemResIds.length; i++) {
                int accent = accents[i % accents.length];
                LinearLayout tintedCard = buildTintedCard(
                        activity,
                        GboardSettingsText.get(activity, latest.itemResIds[i]),
                        accent,
                        nightMode,
                        textBody);
                if (i == 0) {
                    addAnimatedPreview(activity, tintedCard,
                            useRuMedia
                                    ? "settings-previews/whatsnew/key_effects_ru.webp"
                                    : "settings-previews/whatsnew/key_effects_en.webp");
                    addSideBySidePreviews(activity, tintedCard,
                            "settings-previews/whatsnew/key_effects_studio_keyboard.jpg",
                            "settings-previews/whatsnew/key_effects_studio_keycolor.jpg");
                } else if (i == 1) {
                    addStaticPreview(activity, tintedCard,
                            "settings-previews/whatsnew/custom_sounds_settings.jpg", 260);
                } else if (i == 2) {
                    addStaticPreview(activity, tintedCard,
                            "settings-previews/whatsnew/smooth_suggestions_studio.jpg", 260);
                }
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.bottomMargin = dp(activity, 10);
                cardsColumn.addView(tintedCard, lp);
            }

            // 2. 5th card: Amber-Gold collapsible Version History accordion (auto-expanded if versions were skipped!)
            List<ReleaseEntry> missed = resolveReleasesToDisplay(lastSeenVersion);
            boolean autoExpandHistory = missed.size() > 1;

            LinearLayout historyCard = new LinearLayout(activity);
            historyCard.setOrientation(LinearLayout.VERTICAL);
            int hPad = dp(activity, 14);
            historyCard.setPadding(hPad, dp(activity, 12), hPad, dp(activity, 12));
            GradientDrawable historyBg = new GradientDrawable();
            historyBg.setColor(withAlpha(amberAccent, nightMode ? 32 : 22));
            historyBg.setCornerRadius(dp(activity, 18));
            historyBg.setStroke(dp(activity, 1), withAlpha(amberAccent, nightMode ? 95 : 85));
            historyCard.setBackground(historyBg);

            LinearLayout historyHeader = new LinearLayout(activity);
            historyHeader.setOrientation(LinearLayout.HORIZONTAL);
            historyHeader.setGravity(Gravity.CENTER_VERTICAL);

            TextView historyTitle = new TextView(activity);
            historyTitle.setText(GboardSettingsText.get(
                    activity, R.string.gboard_patches_whats_new_earlier_releases));
            historyTitle.setTextColor(amberAccent);
            historyTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            historyTitle.setTypeface(Typeface.DEFAULT_BOLD);
            LinearLayout.LayoutParams htLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            historyHeader.addView(historyTitle, htLp);

            TextView chevron = new TextView(activity);
            chevron.setText(autoExpandHistory ? "\u25B4" : "\u25BE");
            chevron.setTextColor(amberAccent);
            chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
            historyHeader.addView(chevron);
            historyCard.addView(historyHeader);

            LinearLayout historyBody = new LinearLayout(activity);
            historyBody.setOrientation(LinearLayout.VERTICAL);
            historyBody.setVisibility(autoExpandHistory ? View.VISIBLE : View.GONE);
            LinearLayout.LayoutParams hbLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            hbLp.topMargin = dp(activity, 10);

            for (int r = 1; r < RELEASES.size(); r++) {
                ReleaseEntry old = RELEASES.get(r);
                TextView verTitle = new TextView(activity);
                verTitle.setText("v" + old.version);
                verTitle.setTextColor(amberAccent);
                verTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                verTitle.setTypeface(Typeface.DEFAULT_BOLD);
                LinearLayout.LayoutParams vtLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                vtLp.topMargin = (r == 1) ? 0 : dp(activity, 10);
                vtLp.bottomMargin = dp(activity, 4);
                historyBody.addView(verTitle, vtLp);

                for (int itemRes : old.itemResIds) {
                    TextView row = new TextView(activity);
                    row.setText("\u2022 " + GboardSettingsText.get(activity, itemRes));
                    row.setTextColor(textBody);
                    row.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.2f);
                    row.setLineSpacing(dp(activity, 2), 1.0f);
                    LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    rLp.bottomMargin = dp(activity, 4);
                    historyBody.addView(row, rLp);
                }
            }

            historyHeader.setOnClickListener(v -> {
                boolean open = historyBody.getVisibility() == View.VISIBLE;
                historyBody.setVisibility(open ? View.GONE : View.VISIBLE);
                chevron.setText(open ? "\u25BE" : "\u25B4");
            });

            historyCard.addView(historyBody, hbLp);
            cardsColumn.addView(historyCard);
            scroll.addView(cardsColumn);

            DisplayMetrics dm = activity.getResources().getDisplayMetrics();
            int maxCardHeight = Math.round(dm.heightPixels * 0.74f);
            LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            scrollLp.bottomMargin = dp(activity, 14);
            card.addView(scroll, scrollLp);

            // Confirmation checkbox row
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

            scroll.post(() -> {
                int usedHeight = card.getHeight() - scroll.getHeight();
                int allowedScroll = Math.max(dp(activity, 180), maxCardHeight - usedHeight);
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
            if (Build.VERSION.SDK_INT >= 31 && activityDecor != null) {
                activityDecor.setRenderEffect(
                        RenderEffect.createBlurEffect(34f, 34f, Shader.TileMode.CLAMP));
                dialog.setOnCancelListener(d -> activityDecor.setRenderEffect(null));
            }
            dialog.setOnDismissListener(d -> {
                if (Build.VERSION.SDK_INT >= 31 && activityDecor != null) {
                    activityDecor.setRenderEffect(null);
                }
                if (!GboardPatchesSettings.setLastSeenWhatsNewVersion(
                        activity, CURRENT_PATCHES_VERSION)) {
                    Log.w(LOG_TAG, "Could not persist the last-seen What's New version.");
                }
            });
            dialog.show();
        } catch (RuntimeException exception) {
            if (Build.VERSION.SDK_INT >= 31 && activityDecor != null) {
                activityDecor.setRenderEffect(null);
            }
            Log.e(LOG_TAG, "Unable to show the What's New sheet.", exception);
        }
    }

    private static LinearLayout buildTintedCard(
            Activity activity, String raw, int accentColor, boolean nightMode, int textBody) {
        LinearLayout block = new LinearLayout(activity);
        block.setOrientation(LinearLayout.VERTICAL);
        int bPad = dp(activity, 14);
        block.setPadding(bPad, dp(activity, 12), bPad, dp(activity, 12));
        GradientDrawable blockBg = new GradientDrawable();
        blockBg.setColor(withAlpha(accentColor, nightMode ? 34 : 22));
        blockBg.setCornerRadius(dp(activity, 18));
        blockBg.setStroke(dp(activity, 1), withAlpha(accentColor, nightMode ? 95 : 80));
        block.setBackground(blockBg);

        int sep = raw.indexOf(':');
        int fullwidthSep = raw.indexOf('：');
        if (fullwidthSep > 0 && (sep < 0 || fullwidthSep < sep)) {
            sep = fullwidthSep;
        }
        if (sep > 0 && sep + 1 < raw.length()) {
            TextView blockTitle = new TextView(activity);
            blockTitle.setText(raw.substring(0, sep).trim());
            blockTitle.setTextColor(accentColor);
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
        return block;
    }


    private static void addAnimatedPreview(Activity activity, LinearLayout parent, String assetPath) {
        try {
            ImageView iv = createRoundedPreviewView(activity);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ImageDecoder.Source src = ImageDecoder.createSource(activity.getAssets(), assetPath);
                Drawable drawable = ImageDecoder.decodeDrawable(src);
                iv.setImageDrawable(drawable);
                if (drawable instanceof AnimatedImageDrawable anim) {
                    anim.setRepeatCount(AnimatedImageDrawable.REPEAT_INFINITE);
                    anim.start();
                }
            } else {
                try (InputStream is = activity.getAssets().open(assetPath)) {
                    Bitmap bmp = BitmapFactory.decodeStream(is);
                    if (bmp == null) return;
                    iv.setImageBitmap(bmp);
                }
            }
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(activity, 10);
            parent.addView(iv, lp);
        } catch (IOException | RuntimeException exception) {
            Log.w(LOG_TAG, "Unable to load animated What's New preview: " + assetPath, exception);
        }
    }

    private static void addStaticPreview(Activity activity, LinearLayout parent, String assetPath, int maxHeightDp) {
        try (InputStream is = activity.getAssets().open(assetPath)) {
            Bitmap bmp = BitmapFactory.decodeStream(is);
            if (bmp == null) return;
            ImageView iv = createRoundedPreviewView(activity);
            iv.setMaxHeight(dp(activity, maxHeightDp));
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            iv.setImageBitmap(bmp);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(activity, 10);
            parent.addView(iv, lp);
        } catch (IOException | RuntimeException exception) {
            Log.w(LOG_TAG, "Unable to load What's New preview: " + assetPath, exception);
        }
    }

    private static void addSideBySidePreviews(
            Activity activity, LinearLayout parent, String leftAsset, String rightAsset) {
        try {
            Bitmap leftBmp;
            Bitmap rightBmp;
            try (InputStream is = activity.getAssets().open(leftAsset)) {
                leftBmp = BitmapFactory.decodeStream(is);
            }
            try (InputStream is = activity.getAssets().open(rightAsset)) {
                rightBmp = BitmapFactory.decodeStream(is);
            }
            if (leftBmp == null || rightBmp == null) return;
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            ImageView leftIv = createRoundedPreviewView(activity);
            leftIv.setImageBitmap(leftBmp);
            ImageView rightIv = createRoundedPreviewView(activity);
            rightIv.setImageBitmap(rightBmp);
            LinearLayout.LayoutParams lLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lLp.rightMargin = dp(activity, 4);
            LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            rLp.leftMargin = dp(activity, 4);
            row.addView(leftIv, lLp);
            row.addView(rightIv, rLp);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rowLp.topMargin = dp(activity, 8);
            parent.addView(row, rowLp);
        } catch (IOException | RuntimeException exception) {
            Log.w(LOG_TAG, "Unable to load side-by-side What's New previews.", exception);
        }
    }

    private static ImageView createRoundedPreviewView(Activity activity) {
        ImageView iv = new ImageView(activity);
        iv.setAdjustViewBounds(true);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        final float radius = dp(activity, 12);
        iv.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
            }
        });
        iv.setClipToOutline(true);
        return iv;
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
