package dev.jason.gboardpatches.extension.settings;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Path;
import android.graphics.Paint;
import android.graphics.Canvas;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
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
import android.widget.VideoView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Displays the One UI 8 "What's New" dialog backed by GboardChangelogLocales:
 * rounded dark/light container, blue version badge, color-tinted bordered cards,
 * inline expandable screenshots and hero video, Telegram/GitHub links card,
 * verbatim author note card, and sticky blue OK button.
 */
public final class GboardWhatsNewSheet {
    static final String CURRENT_PATCHES_VERSION = GboardChangelogLocales.CURRENT_VERSION;

    public static String getCurrentPatchesVersion() {
        return CURRENT_PATCHES_VERSION;
    }

    public static String getGboardBaseVersion() {
        return GboardChangelogLocales.GBOARD_BASE_VERSION;
    }

    private static final String GITHUB_URL = "https://github.com/ElectroUndead/GboardSamsung-GigaAM-Patches";
    private static final String TELEGRAM_URL = "https://t.me/vortex_node";

    private static final String ASSET_HERO_VIDEO =
            "settings-previews/whatsnew/amoled_keys_cafe.mp4";
    private static final String ASSET_DIAG_LOG_ENTRY =
            "settings-previews/whatsnew/diagnostics_log_entry_en.webp";
    private static final String ASSET_DIAG_LOG_SETTINGS =
            "settings-previews/whatsnew/diagnostics_log_settings_en.webp";
    private static final String ASSET_LIQUID_POPUP_DENSITY =
            "settings-previews/whatsnew/liquid_glass_popup_density_en.webp";
    private static final String ASSET_CUSTOM_SOUNDS_PREVIEW =
            "settings-previews/whatsnew/custom_sounds_preview_en.webp";
    private static final String ASSET_SHIFT_CASE_ENTRY =
            "settings-previews/whatsnew/shift_case_entry_en.webp";
    private static final String ASSET_SHIFT_CASE_SETTINGS =
            "settings-previews/whatsnew/shift_case_settings_en.webp";
    private static final String ASSET_HAPTICS_ENTRY =
            "settings-previews/whatsnew/samsung_haptics_entry_en.webp";
    private static final String ASSET_HAPTICS_SETTINGS =
            "settings-previews/whatsnew/samsung_haptics_settings_en.webp";
    private static final String ASSET_CURSOR_HAPTIC =
            "settings-previews/whatsnew/samsung_cursor_haptic_en.webp";
    private static final String ASSET_DELETE_HOLD_HAPTIC =
            "settings-previews/whatsnew/samsung_haptics_delete_cursor_en.webp";

    static final class ReleaseEntry {
        final String version;
        final int summaryResId;
        final int[] itemResIds;
        final boolean hasV419Previews;

        ReleaseEntry(String version, int summaryResId, int[] itemResIds, boolean hasV419Previews) {
            this.version = version;
            this.summaryResId = summaryResId;
            this.itemResIds = itemResIds;
            this.hasV419Previews = hasV419Previews;
        }
    }

    // Preserved for unit-test compatibility (GboardV418UnitTest, GboardV420UnitTest).
    private static final List<ReleaseEntry> RELEASES = Collections.unmodifiableList(Arrays.asList(
            new ReleaseEntry("4.25.0", 0, new int[0], false),
            new ReleaseEntry("4.24.0", 0, new int[0], false),
            new ReleaseEntry("4.23.0", 0, new int[0], false),
            new ReleaseEntry("4.22.0", 0, new int[0], false),
            new ReleaseEntry("4.21.0", 0, new int[0], false),
            new ReleaseEntry("4.20.0", 0, new int[0], false),
            new ReleaseEntry("4.19.0", 0, new int[0], true),
            new ReleaseEntry("4.18.0", 0, new int[0], false)
    ));

    private GboardWhatsNewSheet() {
    }

    static boolean shouldShowForVersion(String lastSeenVersion) {
        return !CURRENT_PATCHES_VERSION.equals(lastSeenVersion);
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
        GboardPatchesSettings.setLastSeenWhatsNewVersion(activity, CURRENT_PATCHES_VERSION);
        show(activity, nightMode);
    }

    public static void show(Activity activity, boolean nightMode) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        try {
            GboardChangelogLocales.Ui ui = GboardChangelogLocales.ui(activity);
            GboardChangelogLocales.CurrentRelease release =
                    GboardChangelogLocales.currentRelease(activity);

            Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCanceledOnTouchOutside(true);

            List<VideoView> inlineVideos = new ArrayList<>();

            int outerSurface = nightMode ? 0xFF161B24 : 0xFFFFFFFF;
            int outerStroke = nightMode ? 0x22FFFFFF : 0x18243348;
            int textPrimary = nightMode ? 0xFFEDF1F7 : 0xFF141820;
            int textBody = nightMode ? 0xFFD3DCE8 : 0xFF2B3442;
            int badgeBgColor = nightMode ? 0xFF2F6FE4 : 0xFF0A66FF;
            int okBtnColor = nightMode ? 0xFF4B8BF5 : 0xFF0A66FF;

            FrameLayout root = new FrameLayout(activity);
            int padH = dp(activity, 14);
            int padV = dp(activity, 20);
            root.setPadding(padH, padV, padH, padV);

            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            int cardPad = dp(activity, 16);
            card.setPadding(cardPad, cardPad, cardPad, cardPad);
            GradientDrawable cardBg = new GradientDrawable();
            cardBg.setColor(outerSurface);
            cardBg.setCornerRadius(dp(activity, 28));
            cardBg.setStroke(dp(activity, 1), outerStroke);
            card.setBackground(cardBg);

            // Header: title + blue rounded version badge
            LinearLayout header = new LinearLayout(activity);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams headerLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            headerLp.bottomMargin = dp(activity, 14);

            TextView titleView = new TextView(activity);
            titleView.setText(ui.whats_new_dialog_title);
            titleView.setTextColor(textPrimary);
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18.5f);
            titleView.setTypeface(Typeface.DEFAULT_BOLD);
            LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            titleLp.rightMargin = dp(activity, 10);
            header.addView(titleView, titleLp);

            TextView badge = new TextView(activity);
            badge.setText("v" + CURRENT_PATCHES_VERSION);
            badge.setTextColor(Color.WHITE);
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            badge.setTypeface(Typeface.DEFAULT_BOLD);
            badge.setPadding(dp(activity, 10), dp(activity, 4), dp(activity, 10), dp(activity, 4));
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setColor(badgeBgColor);
            badgeBg.setCornerRadius(dp(activity, 999));
            badge.setBackground(badgeBg);
            header.addView(badge);
            card.addView(header, headerLp);

            // Scrollable tinted cards
            ScrollView scroll = new ScrollView(activity);
            scroll.setVerticalScrollBarEnabled(false);

            LinearLayout cardsColumn = new LinearLayout(activity);
            cardsColumn.setOrientation(LinearLayout.VERTICAL);

            // 0. Platinum card: Thank-you note (very first card for 4.27.0)
            if (CURRENT_PATCHES_VERSION.startsWith("4.27.0")) {
                String[] supportThanks = resolveSupportThanks(GboardSettingsText.languageTag(activity));
                LinearLayout platinumCard = buildPlatinumCard(
                        activity,
                        supportThanks[0],
                        supportThanks[1],
                        nightMode,
                        textBody);
                cardsColumn.addView(platinumCard, cardMarginLp(activity, 12));
            }

            // 1. Coral-red card: Highlights
            boolean hasHighlights = release.highlights != null && !release.highlights.isEmpty();
            if (hasHighlights) {
                LinearLayout heroCard = makeCardBox(
                        activity,
                        nightMode ? 0x24F87171 : 0x14DC2626,
                        nightMode ? 0x99F87171 : 0x77DC2626);
                heroCard.addView(makeSectionTitle(
                        activity,
                        ui.section_highlights,
                        nightMode ? 0xFFF87171 : 0xFFDC2626));

                TextView heroTv = new TextView(activity);
                heroTv.setText(release.highlights);
                heroTv.setTextColor(textPrimary);
                heroTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
                heroTv.setLineSpacing(dp(activity, 3), 1.08f);
                heroCard.addView(heroTv, cardMarginLp(activity, 0));
                cardsColumn.addView(heroCard, cardMarginLp(activity, 12));
            }

            // 2. Emerald green card: New features + inline screenshots & video
            boolean hasFeatures = release.features != null && release.features.length > 0;
            if (hasFeatures) {
                LinearLayout greenCard = makeCardBox(
                        activity,
                        nightMode ? 0x220E5E4B : 0x14059669,
                        nightMode ? 0xAA10B981 : 0x77059669);
                greenCard.addView(makeSectionTitle(
                        activity,
                        ui.section_features,
                        nightMode ? 0xFF34D399 : 0xFF059669));
                boolean isV4270Media = CURRENT_PATCHES_VERSION.startsWith("4.27.0");
                for (int i = 0; i < release.features.length; i++) {
                    TextView tv = makeBulletText(activity, release.features[i], textBody);
                    boolean hasMedia = isV4270Media && (i >= 0 && i <= 5);
                    greenCard.addView(tv, cardMarginLp(
                            activity, hasMedia ? 8 : (i < release.features.length - 1 ? 10 : 0)));

                    if (!isV4270Media) {
                        continue;
                    }
                    if (i == 0) {
                        // AMOLED Black + Keys Cafe demo video
                        View amoledVideo = buildInlineVideoCard(
                                activity, nightMode, ASSET_HERO_VIDEO, ui.tap_to_expand, inlineVideos);
                        if (amoledVideo != null) {
                            LinearLayout.LayoutParams avLp = new LinearLayout.LayoutParams(
                                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                            avLp.gravity = Gravity.CENTER_HORIZONTAL;
                            avLp.bottomMargin = dp(activity, 12);
                            greenCard.addView(amoledVideo, avLp);
                        }
                    } else if (i == 1) {
                        // Diagnostic Log screen: entry + settings
                        View entryImg = buildInlineImageCard(
                                activity, nightMode, ASSET_DIAG_LOG_ENTRY, ui.tap_to_expand, 120);
                        if (entryImg != null) {
                            greenCard.addView(entryImg, centeredMediaLp(activity, 8));
                        }
                        View settingsImg = buildInlineImageCard(
                                activity, nightMode, ASSET_DIAG_LOG_SETTINGS, ui.tap_to_expand, 240);
                        if (settingsImg != null) {
                            greenCard.addView(settingsImg, centeredMediaLp(activity, 12));
                        }
                    } else if (i == 2) {
                        // Liquid Glass key popup density (#88)
                        View popupImg = buildInlineImageCard(
                                activity, nightMode, ASSET_LIQUID_POPUP_DENSITY, ui.tap_to_expand, 200);
                        if (popupImg != null) {
                            greenCard.addView(popupImg, centeredMediaLp(activity, 12));
                        }
                    } else if (i == 3) {
                        // Custom key sounds volume & preview button
                        View soundsImg = buildInlineImageCard(
                                activity, nightMode, ASSET_CUSTOM_SOUNDS_PREVIEW, ui.tap_to_expand, 260);
                        if (soundsImg != null) {
                            greenCard.addView(soundsImg, centeredMediaLp(activity, 12));
                        }
                    } else if (i == 4) {
                        // Samsung One UI vibration & haptics: entry + settings
                        View hapEntryImg = buildInlineImageCard(
                                activity, nightMode, ASSET_HAPTICS_ENTRY, ui.tap_to_expand, 110);
                        if (hapEntryImg != null) {
                            greenCard.addView(hapEntryImg, centeredMediaLp(activity, 8));
                        }
                        View hapSettingsImg = buildInlineImageCard(
                                activity, nightMode, ASSET_HAPTICS_SETTINGS, ui.tap_to_expand, 260);
                        if (hapSettingsImg != null) {
                            greenCard.addView(hapSettingsImg, centeredMediaLp(activity, 12));
                        }
                    } else if (i == 5) {
                        // Cursor swipe vibration ported from Samsung Keyboard
                        View cursorImg = buildInlineImageCard(
                                activity, nightMode, ASSET_CURSOR_HAPTIC, ui.tap_to_expand, 120);
                        if (cursorImg != null) {
                            greenCard.addView(cursorImg, centeredMediaLp(activity, 0));
                        }
                    }
                }
                cardsColumn.addView(greenCard, cardMarginLp(activity, 12));
            }

            // 3. One UI blue card: Fixes & improvements + inline screenshots
            if (release.fixes != null && release.fixes.length > 0) {
                LinearLayout blueCard = makeCardBox(
                        activity,
                        nightMode ? 0x241E3A6E : 0x140381FE,
                        nightMode ? 0xAA3B82F6 : 0x770381FE);
                blueCard.addView(makeSectionTitle(
                        activity, ui.section_fixes, nightMode ? 0xFF60A5FA : 0xFF0381FE));
                boolean isV4270FixMedia = CURRENT_PATCHES_VERSION.startsWith("4.27.0");
                for (int i = 0; i < release.fixes.length; i++) {
                    TextView tv = makeBulletText(activity, release.fixes[i], textBody);
                    boolean hasMedia = isV4270FixMedia && ((i == 0) || (i == 2));
                    blueCard.addView(tv, cardMarginLp(
                            activity, hasMedia ? 8 : (i < release.fixes.length - 1 ? 10 : 0)));

                    if (!isV4270FixMedia) {
                        continue;
                    }
                    if (i == 0) {
                        // Shift Case Cycling (#89, #96): default-off + selection-only toggle
                        View entryImg = buildInlineImageCard(
                                activity, nightMode, ASSET_SHIFT_CASE_ENTRY, ui.tap_to_expand, 120);
                        if (entryImg != null) {
                            blueCard.addView(entryImg, centeredMediaLp(activity, 8));
                        }
                        View settingsImg = buildInlineImageCard(
                                activity, nightMode, ASSET_SHIFT_CASE_SETTINGS, ui.tap_to_expand, 240);
                        if (settingsImg != null) {
                            blueCard.addView(settingsImg, centeredMediaLp(activity, 12));
                        }
                    } else if (i == 2) {
                        // Moved repeat haptic while holding Delete
                        View delImg = buildInlineImageCard(
                                activity, nightMode, ASSET_DELETE_HOLD_HAPTIC, ui.tap_to_expand, 110);
                        if (delImg != null) {
                            blueCard.addView(delImg, centeredMediaLp(activity, 12));
                        }
                    }
                }
                cardsColumn.addView(blueCard, cardMarginLp(activity, 12));
            }

            // 4. Amber-gold card: Closed issues (distinct from emerald green)
            if (release.issues != null && release.issues.length > 0) {
                cardsColumn.addView(buildBulletsCard(
                        activity,
                        ui.section_issues,
                        release.issues,
                        nightMode ? 0xFFFBBF24 : 0xFFD97706,
                        nightMode ? 0x22F59E0B : 0x14D97706,
                        nightMode ? 0x99F59E0B : 0x77D97706,
                        textBody),
                        cardMarginLp(activity, 12));
            }

            // 4. Channel & source code card: Telegram + GitHub buttons
            cardsColumn.addView(buildChannelCard(activity, ui, nightMode, textBody),
                    cardMarginLp(activity, 12));

            // 4b. One-release-only thank-you card (4.26.0 cycle only, all 20 locales)
            if (CURRENT_PATCHES_VERSION.startsWith("4.26.0")) {
                String[] thanks = resolveReleaseThanks(java.util.Locale.getDefault().getLanguage());
                cardsColumn.addView(buildTextCard(
                        activity,
                        thanks[0],
                        thanks[1],
                        nightMode ? 0xFFF472B6 : 0xFFDB2777,
                        nightMode ? 0x24DB2777 : 0x14DB2777,
                        nightMode ? 0x99F472B6 : 0x77DB2777,
                        textBody),
                        cardMarginLp(activity, 12));
            }

            // 5. Purple card: Author note
            if (release.authorNote != null && !release.authorNote.isEmpty()) {
                cardsColumn.addView(buildTextCard(
                        activity,
                        ui.section_author,
                        release.authorNote,
                        nightMode ? 0xFFC084FC : 0xFF7C3AED,
                        nightMode ? 0x284C1D95 : 0x147C3AED,
                        nightMode ? 0x99A855F7 : 0x777C3AED,
                        textBody),
                        cardMarginLp(activity, 0));
            }

            scroll.addView(cardsColumn);
            LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
            card.addView(scroll, scrollLp);

            // Sticky blue OK button
            Button okBtn = new Button(activity);
            okBtn.setAllCaps(false);
            okBtn.setText(ui.ok);
            okBtn.setTextColor(Color.WHITE);
            okBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            okBtn.setTypeface(Typeface.DEFAULT_BOLD);
            okBtn.setStateListAnimator(null);
            GradientDrawable btnBg = new GradientDrawable();
            btnBg.setColor(okBtnColor);
            btnBg.setCornerRadius(dp(activity, 999));
            okBtn.setBackground(btnBg);
            okBtn.setOnClickListener(v -> dialog.dismiss());

            LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 48));
            btnLp.topMargin = dp(activity, 14);
            card.addView(okBtn, btnLp);

            dialog.setOnDismissListener(d -> {
                for (VideoView vv : inlineVideos) {
                    try {
                        vv.stopPlayback();
                    } catch (Throwable ignored) {
                    }
                }
                inlineVideos.clear();
            });

            root.addView(card, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
            dialog.setContentView(root);

            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                DisplayMetrics dm = activity.getResources().getDisplayMetrics();
                int width = Math.min(dm.widthPixels, dp(activity, 480));
                int maxHeight = Math.round(dm.heightPixels * 0.86f);
                window.setLayout(width, maxHeight);
                window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                window.setDimAmount(nightMode ? 0.72f : 0.48f);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
                    window.getAttributes().setBlurBehindRadius(dp(activity, 20));
                }
            }

            dialog.show();
        } catch (Throwable ignored) {
        }
    }

    private static View buildChannelCard(
            Activity activity,
            GboardChangelogLocales.Ui ui,
            boolean nightMode,
            int bodyColor) {
        LinearLayout box = makeCardBox(
                activity,
                nightMode ? 0x220C3A4E : 0x140284C7,
                nightMode ? 0xAA0EA5E9 : 0x770284C7);
        box.addView(makeSectionTitle(
                activity, ui.section_channel_title, nightMode ? 0xFF38BDF8 : 0xFF0284C7));

        TextView body = new TextView(activity);
        body.setText(ui.section_channel_body);
        body.setTextColor(bodyColor);
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        body.setLineSpacing(dp(activity, 2), 1.06f);
        box.addView(body, cardMarginLp(activity, 12));

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);

        Button tgBtn = makeActionButton(
                activity, ui.btn_telegram, nightMode ? 0xFF0EA5E9 : 0xFF0284C7,
                () -> openUrl(activity, TELEGRAM_URL));
        LinearLayout.LayoutParams tgLp = new LinearLayout.LayoutParams(
                0, dp(activity, 42), 1f);
        tgLp.rightMargin = dp(activity, 6);
        row.addView(tgBtn, tgLp);

        Button ghBtn = makeActionButton(
                activity, ui.btn_github, nightMode ? 0xFF7C3AED : 0xFF6D28D9,
                () -> openUrl(activity, GITHUB_URL));
        LinearLayout.LayoutParams ghLp = new LinearLayout.LayoutParams(
                0, dp(activity, 42), 1f);
        ghLp.leftMargin = dp(activity, 6);
        row.addView(ghBtn, ghLp);

        box.addView(row);
        return box;
    }

    private static Button makeActionButton(
            Context context, String label, int bgColor, Runnable onClick) {
        Button btn = new Button(context);
        btn.setAllCaps(false);
        btn.setText(label);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setStateListAnimator(null);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(context, 999));
        btn.setBackground(bg);
        btn.setOnClickListener(v -> onClick.run());
        return btn;
    }

    private static View buildInlineImageCard(
            Activity activity,
            boolean nightMode,
            String assetPath,
            String expandLabel,
            int maxHeightDp) {
        Bitmap bitmap = decodeAssetBitmap(activity, assetPath);
        if (bitmap == null) {
            return null;
        }
        int bw = bitmap.getWidth();
        int bh = bitmap.getHeight();
        DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        int maxW = Math.max(dp(activity, 160), Math.min(dm.widthPixels, dp(activity, 480)) - dp(activity, 92));
        int maxH = dp(activity, maxHeightDp);
        float scale = (bw > 0 && bh > 0) ? Math.min((float) maxW / bw, (float) maxH / bh) : 1f;
        int targetW = (bw > 0) ? Math.max(dp(activity, 64), Math.round(bw * scale)) : maxW;
        int targetH = (bh > 0) ? Math.max(dp(activity, 40), Math.round(bh * scale)) : maxH;

        FrameLayout frame = new FrameLayout(activity);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(nightMode ? 0xFF0E131B : 0xFFF1F5F9);
        bg.setCornerRadius(dp(activity, 16));
        bg.setStroke(dp(activity, 1), nightMode ? 0x33FFFFFF : 0x22000000);
        frame.setBackground(bg);
        frame.setClipToOutline(true);
        frame.setClickable(true);
        frame.setFocusable(true);

        ImageView iv = new ImageView(activity);
        iv.setImageBitmap(bitmap);
        iv.setScaleType(ImageView.ScaleType.FIT_XY);
        iv.setContentDescription(expandLabel);
        FrameLayout.LayoutParams ivLp = new FrameLayout.LayoutParams(
                targetW, targetH, Gravity.CENTER);
        frame.addView(iv, ivLp);

        frame.addView(makeExpandBadge(activity), makeExpandBadgeLp(activity));
        frame.setOnClickListener(v -> showFullscreenImage(activity, assetPath));
        return frame;
    }

    private static LinearLayout.LayoutParams centeredMediaLp(Context context, int bottomDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.CENTER_HORIZONTAL;
        lp.bottomMargin = dp(context, bottomDp);
        return lp;
    }

    private static View buildInlineVideoCard(
            Activity activity,
            boolean nightMode,
            String assetPath,
            String expandLabel,
            List<VideoView> inlineVideos) {
        File cacheFile = materializeVideoAsset(activity, assetPath);
        if (cacheFile == null) {
            return null;
        }
        int initialSide = dp(activity, 260);
        FrameLayout frame = new FrameLayout(activity);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(nightMode ? 0xFF0B0F16 : 0xFF111827);
        bg.setCornerRadius(dp(activity, 16));
        bg.setStroke(dp(activity, 1), nightMode ? 0x44FFFFFF : 0x33000000);
        frame.setBackground(bg);
        frame.setClipToOutline(true);
        frame.setClickable(true);
        frame.setFocusable(true);

        VideoView vv = new VideoView(activity);
        vv.setVideoURI(Uri.fromFile(cacheFile));
        vv.setContentDescription(expandLabel);
        vv.setOnPreparedListener(mp -> {
            try {
                mp.setVolume(0f, 0f);
                mp.setLooping(true);
                int vw = mp.getVideoWidth();
                int vh = mp.getVideoHeight();
                if (vw > 0 && vh > 0) {
                    frame.post(() -> {
                        View parent = (View) frame.getParent();
                        int maxW = parent != null && parent.getWidth() > 0
                                ? parent.getWidth() - parent.getPaddingLeft() - parent.getPaddingRight()
                                : dp(activity, 300);
                        int maxH = dp(activity, 280);
                        float scale = Math.min((float) maxW / vw, (float) maxH / vh);
                        int targetW = Math.max(dp(activity, 140), Math.round(vw * scale));
                        int targetH = Math.max(dp(activity, 140), Math.round(vh * scale));
                        ViewGroup.LayoutParams fLp = frame.getLayoutParams();
                        if (fLp != null) {
                            fLp.width = targetW;
                            fLp.height = targetH;
                            frame.setLayoutParams(fLp);
                        }
                        ViewGroup.LayoutParams vLp = vv.getLayoutParams();
                        if (vLp != null) {
                            vLp.width = targetW;
                            vLp.height = targetH;
                            vv.setLayoutParams(vLp);
                        }
                    });
                }
                vv.start();
            } catch (Throwable ignored) {
            }
        });
        vv.setOnErrorListener((mp, what, extra) -> true);

        FrameLayout.LayoutParams vvLp = new FrameLayout.LayoutParams(
                initialSide, initialSide, Gravity.CENTER);
        frame.addView(vv, vvLp);
        frame.addView(makeExpandBadge(activity), makeExpandBadgeLp(activity));

        inlineVideos.add(vv);
        frame.setOnClickListener(v -> showFullscreenVideo(activity, cacheFile, inlineVideos));
        return frame;
    }

    private static View makeExpandBadge(Context context) {
        float density = context.getResources().getDisplayMetrics().density;
        View icon = new View(context) {
            private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            {
                strokePaint.setColor(Color.WHITE);
                strokePaint.setStyle(Paint.Style.STROKE);
                strokePaint.setStrokeWidth(2.0f * density);
                strokePaint.setStrokeCap(Paint.Cap.ROUND);
                strokePaint.setStrokeJoin(Paint.Join.ROUND);
            }
            @Override
            protected void onDraw(Canvas canvas) {
                super.onDraw(canvas);
                float w = getWidth();
                float h = getHeight();
                float cx = w * 0.5f;
                float cy = h * 0.5f;
                float reach = Math.min(w, h) * 0.25f;
                float gap = Math.min(w, h) * 0.065f;
                float head = Math.min(w, h) * 0.135f;

                // Top-right arrow
                float x1 = cx + gap;
                float y1 = cy - gap;
                float x2 = cx + reach;
                float y2 = cy - reach;
                canvas.drawLine(x1, y1, x2, y2, strokePaint);
                Path topHead = new Path();
                topHead.moveTo(x2 - head, y2);
                topHead.lineTo(x2, y2);
                topHead.lineTo(x2, y2 + head);
                canvas.drawPath(topHead, strokePaint);

                // Bottom-left arrow
                float x3 = cx - gap;
                float y3 = cy + gap;
                float x4 = cx - reach;
                float y4 = cy + reach;
                canvas.drawLine(x3, y3, x4, y4, strokePaint);
                Path botHead = new Path();
                botHead.moveTo(x4 + head, y4);
                botHead.lineTo(x4, y4);
                botHead.lineTo(x4, y4 - head);
                canvas.drawPath(botHead, strokePaint);
            }
        };
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xCC0F172A);
        bg.setCornerRadius(dp(context, 999));
        bg.setStroke(Math.max(1, Math.round(1.0f * density)), 0x88FFFFFF);
        icon.setBackground(bg);
        return icon;
    }

    private static FrameLayout.LayoutParams makeExpandBadgeLp(Context context) {
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                dp(context, 34), dp(context, 34),
                Gravity.BOTTOM | Gravity.END);
        lp.rightMargin = dp(context, 8);
        lp.bottomMargin = dp(context, 8);
        return lp;
    }

    private static void showFullscreenImage(Activity activity, String assetPath) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        Bitmap bitmap = decodeAssetBitmap(activity, assetPath);
        if (bitmap == null) {
            return;
        }
        try {
            Dialog viewer = new Dialog(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
            viewer.requestWindowFeature(Window.FEATURE_NO_TITLE);
            FrameLayout root = new FrameLayout(activity);
            root.setBackgroundColor(0xE6000000);
            root.setPadding(dp(activity, 12), dp(activity, 24), dp(activity, 12), dp(activity, 24));

            ImageView iv = new ImageView(activity);
            iv.setImageBitmap(bitmap);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            root.addView(iv, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.CENTER));

            root.addView(makeCloseOverlayButton(activity, viewer), makeCloseOverlayLp(activity));
            root.setOnClickListener(v -> viewer.dismiss());
            viewer.setContentView(root);
            Window window = viewer.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            }
            viewer.show();
        } catch (Throwable ignored) {
        }
    }

    private static void showFullscreenVideo(
            Activity activity, File cacheFile, List<VideoView> inlineVideos) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        for (VideoView vv : inlineVideos) {
            try {
                vv.pause();
            } catch (Throwable ignored) {
            }
        }
        try {
            Dialog viewer = new Dialog(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
            viewer.requestWindowFeature(Window.FEATURE_NO_TITLE);
            FrameLayout root = new FrameLayout(activity);
            root.setBackgroundColor(0xF0000000);
            root.setPadding(dp(activity, 8), dp(activity, 24), dp(activity, 8), dp(activity, 24));

            VideoView vv = new VideoView(activity);
            vv.setVideoURI(Uri.fromFile(cacheFile));
            vv.setOnPreparedListener(mp -> {
                try {
                    mp.setVolume(0f, 0f);
                    mp.setLooping(true);
                    vv.start();
                } catch (Throwable ignored) {
                }
            });
            vv.setOnErrorListener((mp, what, extra) -> true);
            root.addView(vv, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));

            root.addView(makeCloseOverlayButton(activity, viewer), makeCloseOverlayLp(activity));
            root.setOnClickListener(v -> viewer.dismiss());
            viewer.setOnDismissListener(d -> {
                try {
                    vv.stopPlayback();
                } catch (Throwable ignored) {
                }
                for (VideoView inline : inlineVideos) {
                    try {
                        inline.start();
                    } catch (Throwable ignored) {
                    }
                }
            });
            viewer.setContentView(root);
            Window window = viewer.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            }
            viewer.show();
        } catch (Throwable ignored) {
        }
    }

    private static View makeCloseOverlayButton(Context context, Dialog dialog) {
        TextView close = new TextView(context);
        close.setText("\u2715");
        close.setTextColor(Color.WHITE);
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        close.setTypeface(Typeface.DEFAULT_BOLD);
        close.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0x991E293B);
        bg.setCornerRadius(dp(context, 999));
        close.setBackground(bg);
        close.setOnClickListener(v -> dialog.dismiss());
        return close;
    }

    private static FrameLayout.LayoutParams makeCloseOverlayLp(Context context) {
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                dp(context, 40), dp(context, 40), Gravity.TOP | Gravity.END);
        lp.topMargin = dp(context, 16);
        lp.rightMargin = dp(context, 16);
        return lp;
    }

    private static Bitmap decodeAssetBitmap(Context context, String assetPath) {
        try (InputStream is = context.getAssets().open(assetPath)) {
            return BitmapFactory.decodeStream(is);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static File materializeVideoAsset(Context context, String assetPath) {
        try (InputStream is = context.getAssets().open(assetPath)) {
            File dir = new File(context.getCacheDir(), "whatsnew-media");
            if (!dir.exists() && !dir.mkdirs()) {
                return null;
            }
            String fileName = assetPath.substring(assetPath.lastIndexOf('/') + 1);
            File out = new File(dir, fileName);
            try (FileOutputStream fos = new FileOutputStream(out, false)) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = is.read(buf)) >= 0) {
                    if (n > 0) {
                        fos.write(buf, 0, n);
                    }
                }
            }
            return out;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void openUrl(Activity activity, String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(intent);
        } catch (Throwable ignored) {
        }
    }

    private static View buildTextCard(
            Context context,
            String sectionTitle,
            String bodyText,
            int accent,
            int fill,
            int stroke,
            int bodyColor) {
        LinearLayout box = makeCardBox(context, fill, stroke);
        box.addView(makeSectionTitle(context, sectionTitle, accent));
        TextView body = new TextView(context);
        body.setText(bodyText);
        body.setTextColor(bodyColor);
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        body.setLineSpacing(dp(context, 3), 1.08f);
        box.addView(body);
        return box;
    }

    private static View buildBulletsCard(
            Context context,
            String sectionTitle,
            String[] items,
            int accent,
            int fill,
            int stroke,
            int bodyColor) {
        LinearLayout box = makeCardBox(context, fill, stroke);
        box.addView(makeSectionTitle(context, sectionTitle, accent));
        for (int i = 0; i < items.length; i++) {
            box.addView(makeBulletText(context, items[i], bodyColor),
                    cardMarginLp(context, i < items.length - 1 ? 8 : 0));
        }
        return box;
    }

    private static TextView makeBulletText(Context context, String text, int bodyColor) {
        TextView tv = new TextView(context);
        tv.setText(formatBulletSpannable(text));
        tv.setTextColor(bodyColor);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        tv.setLineSpacing(dp(context, 3), 1.08f);
        return tv;
    }

    private static CharSequence formatBulletSpannable(String text) {
        if (text == null || !text.contains("**")) {
            return "\u2022 " + (text == null ? "" : text);
        }
        android.text.SpannableStringBuilder sb = new android.text.SpannableStringBuilder("\u2022 ");
        int pos = 0;
        int len = text.length();
        while (pos < len) {
            int start = text.indexOf("**", pos);
            if (start < 0) {
                sb.append(text, pos, len);
                break;
            }
            int end = text.indexOf("**", start + 2);
            if (end < 0) {
                sb.append(text, pos, len);
                break;
            }
            if (start > pos) {
                sb.append(text, pos, start);
            }
            int spanStart = sb.length();
            sb.append(text, start + 2, end);
            int spanEnd = sb.length();
            if (spanEnd > spanStart) {
                sb.setSpan(
                        new android.text.style.StyleSpan(Typeface.BOLD),
                        spanStart,
                        spanEnd,
                        android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            pos = end + 2;
        }
        return sb;
    }

    private static LinearLayout makeCardBox(Context context, int fill, int stroke) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(context, 16), dp(context, 14), dp(context, 16), dp(context, 14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(fill);
        bg.setCornerRadius(dp(context, 18));
        bg.setStroke(
                Math.max(1, Math.round(1.2f * context.getResources().getDisplayMetrics().density)),
                stroke);
        box.setBackground(bg);
        return box;
    }

    private static TextView makeSectionTitle(Context context, String title, int color) {
        TextView tv = new TextView(context);
        tv.setText(title);
        tv.setTextColor(color);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(context, 8);
        tv.setLayoutParams(lp);
        return tv;
    }

    private static LinearLayout.LayoutParams cardMarginLp(Context context, int bottomDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(context, bottomDp);
        return lp;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static String[] resolveReleaseThanks(String rawLang) {
        String lang = rawLang == null ? "en" : rawLang.toLowerCase(java.util.Locale.ROOT);
        if ("in".equals(lang)) lang = "id";
        switch (lang) {
            case "ru":
                return new String[] {
                    "Благодарность",
                    "Отдельное спасибо Konstantin Pertsev за помощь и содействие в подготовке этого выпуска. Очень ценю время, свежие идеи и поддержку, благодаря этому 4.26.0 получился заметно лучше!"
                };
            case "uk":
                return new String[] {
                    "Подяка",
                    "Окреме спасибі Konstantin Pertsev за допомогу та сприяння у підготовці цього випуску. Дуже ціную час, свіжі ідеї та підтримку, завдяки цьому 4.26.0 вийшов помітно кращим!"
                };
            case "es":
                return new String[] {
                    "Agradecimiento especial",
                    "Muchas gracias a Konstantin Pertsev por su ayuda y apoyo en la preparación de esta versión. Valoro mucho el tiempo, las ideas y la colaboración que hicieron que 4.26.0 sea mucho mejor."
                };
            case "pt":
                return new String[] {
                    "Agradecimento especial",
                    "Um grande obrigado a Konstantin Pertsev pela ajuda e apoio na preparação desta versão. Agradeço muito o tempo, as ideias e a colaboração que tornaram a 4.26.0 muito melhor."
                };
            case "de":
                return new String[] {
                    "Besonderer Dank",
                    "Ein herzliches Dankeschön an Konstantin Pertsev für die Hilfe und Unterstützung bei dieser Version. Ich schätze die Zeit, die Ideen und den Einsatz sehr, die 4.26.0 deutlich besser gemacht haben."
                };
            case "fr":
                return new String[] {
                    "Remerciements",
                    "Un grand merci à Konstantin Pertsev pour son aide et sa contribution à cette version. J'apprécie vraiment le temps, les idées et le soutien qui ont rendu 4.26.0 nettement meilleur."
                };
            case "it":
                return new String[] {
                    "Ringraziamento speciale",
                    "Un grande grazie a Konstantin Pertsev per l'aiuto e il supporto nella preparazione di questa versione. Apprezzo molto il tempo, le idee e la collaborazione che hanno reso 4.26.0 decisamente migliore."
                };
            case "pl":
                return new String[] {
                    "Podziękowania",
                    "Szczególne podziękowania dla Konstantin Pertsev za pomoc i wsparcie w przygotowaniu tego wydania. Bardzo doceniam poświęcony czas, pomysły i zaangażowanie, dzięki którym 4.26.0 jest znacznie lepszy."
                };
            case "tr":
                return new String[] {
                    "Özel teşekkür",
                    "Bu sürümün hazırlanmasındaki yardımı ve desteği için Konstantin Pertsev'e çok teşekkürler. 4.26.0 sürümünü çok daha iyi hale getiren zaman, fikirler ve destek için gerçekten minnettarım."
                };
            case "ar":
                return new String[] {
                    "شكر خاص",
                    "شكر خاص لـ Konstantin Pertsev على مساعدته ودعمه في إعداد هذا الإصدار. أقدّر كثيراً الوقت والأفكار والدعم الذي جعل 4.26.0 أفضل بشكل ملحوظ."
                };
            case "fa":
                return new String[] {
                    "سپاس ویژه",
                    "سپاس ویژه از Konstantin Pertsev برای کمک و همراهی در آماده‌سازی این نسخه. از زمان، ایده‌ها و پشتیبانی او که باعث شد 4.26.0 بسیار بهتر شود صمیمانه قدردانی می‌کنم."
                };
            case "hi":
                return new String[] {
                    "विशेष धन्यवाद",
                    "इस रिलीज़ की तैयारी में मदद और सहयोग के लिए Konstantin Pertsev का बहुत धन्यवाद। समय, नए विचारों और समर्थन की मैं दिल से सराहना करता हूँ, जिनकी वजह से 4.26.0 और भी बेहतर बना।"
                };
            case "zh":
                return new String[] {
                    "特别致谢",
                    "特别感谢 Konstantin Pertsev 在本版本准备过程中的帮助与支持。非常感谢投入的时间、想法和协助，让 4.26.0 变得明显更好。"
                };
            case "ja":
                return new String[] {
                    "スペシャルサンクス",
                    "このリリースの準備に協力し支えてくれた Konstantin Pertsev に心より感謝します。4.26.0 をより良いものにできた時間、アイデア、サポートにとても感謝しています。"
                };
            case "ko":
                return new String[] {
                    "특별 감사",
                    "이번 릴리스 준비에 도움과 지원을 아끼지 않은 Konstantin Pertsev에게 진심으로 감사드립니다. 4.26.0을 훨씬 더 좋게 만들어 준 시간과 아이디어, 응원에 깊이 감사합니다."
                };
            case "id":
                return new String[] {
                    "Terima kasih khusus",
                    "Terima kasih banyak kepada Konstantin Pertsev atas bantuan dan dukungannya dalam menyiapkan rilis ini. Saya sangat menghargai waktu, ide, dan dukungan yang membuat 4.26.0 jauh lebih baik."
                };
            case "vi":
                return new String[] {
                    "Lời cảm ơn đặc biệt",
                    "Xin chân thành cảm ơn Konstantin Pertsev đã giúp đỡ và đồng hành trong bản phát hành này. Tôi rất trân trọng thời gian, ý tưởng và sự hỗ trợ giúp 4.26.0 hoàn thiện hơn nhiều."
                };
            case "nl":
                return new String[] {
                    "Speciale dank",
                    "Hartelijk dank aan Konstantin Pertsev voor de hulp en steun bij deze release. Ik waardeer de tijd, ideeën en inzet enorm waarmee 4.26.0 merkbaar beter is geworden."
                };
            case "sw":
                return new String[] {
                    "Shukrani za pekee",
                    "Shukrani nyingi kwa Konstantin Pertsev kwa msaada na ushirikiano katika kuandaa toleo hili. Ninathamini sana muda, mawazo na msaada uliolifanya 4.26.0 kuwa bora zaidi."
                };
            default:
                return new String[] {
                    "Special thanks",
                    "A big thank you to Konstantin Pertsev for his help and contribution to this release. I really appreciate the time, ideas, and support that helped make 4.26.0 noticeably better!"
                };
        }
    }

    private static LinearLayout buildPlatinumCard(
            Context context,
            String title,
            String body,
            boolean nightMode,
            int bodyColor) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(context, 16), dp(context, 14), dp(context, 16), dp(context, 14));
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                nightMode
                        ? new int[] {0x3AE2E8F0, 0x2294A3B8, 0x34CBD5E1}
                        : new int[] {0x2CCBD5E1, 0x16F8FAFC, 0x2E94A3B8});
        bg.setCornerRadius(dp(context, 20));
        bg.setStroke(
                Math.max(1, Math.round(1.2f * context.getResources().getDisplayMetrics().density)),
                nightMode ? 0xC4E2E8F0 : 0xAA64748B);
        box.setBackground(bg);

        box.addView(makeSectionTitle(context, title, nightMode ? 0xFFF1F5F9 : 0xFF334155));

        TextView tv = new TextView(context);
        tv.setText(body);
        tv.setTextColor(bodyColor);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.7f);
        tv.setLineSpacing(dp(context, 3), 1.08f);
        box.addView(tv);
        return box;
    }

    private static String[] resolveSupportThanks(String rawLang) {
        String lang = rawLang == null ? "en" : rawLang.toLowerCase(java.util.Locale.ROOT);
        int dash = lang.indexOf('-');
        if (dash > 0) lang = lang.substring(0, dash);
        int under = lang.indexOf('_');
        if (under > 0) lang = lang.substring(0, under);
        if ("in".equals(lang)) lang = "id";
        switch (lang) {
            case "ru":
                return new String[] {
                    "Благодарность",
                    "Отдельное спасибо всем, кто поддерживает проект на Boosty или криптовалютой, а также всем, кто помогает идеями, отзывами и тестами. Для меня любая такая поддержка значит гораздо больше, чем просто деньги: это знак того, что время и усилия, которые я вкладываю в GboardSamsung, действительно не напрасны. Это сильно мотивирует развивать проект дальше и делать клавиатуру ещё лучше. Очень ценю каждого из вас! 🙏"
                };
            case "uk":
                return new String[] {
                    "Подяка",
                    "Окреме спасибі всім, хто підтримує проєкт на Boosty або криптовалютою, а також усім, хто допомагає ідеями, відгуками та тестами. Для мене будь-яка така підтримка означає набагато більше, ніж просто гроші: це знак того, що час і зусилля, які я вкладаю в GboardSamsung, справді не марні. Це сильно мотивує розвивати проєкт далі та робити клавіатуру ще кращою. Дуже ціную кожного з вас! 🙏"
                };
            case "es":
                return new String[] {
                    "Agradecimiento",
                    "Un agradecimiento especial a todos los que apoyan el proyecto en Boosty o con criptomonedas, y a quienes ayudan con ideas, comentarios y pruebas. Para mí, este apoyo significa mucho más que dinero: es señal de que el tiempo y esfuerzo que dedico a GboardSamsung realmente valen la pena. Me motiva mucho a seguir mejorando el teclado. ¡Aprecio de corazón a cada uno de ustedes! 🙏"
                };
            case "pt":
                return new String[] {
                    "Agradecimento",
                    "Um agradecimento especial a todos que apoiam o projeto no Boosty ou com criptomoedas, e a todos que ajudam com ideias, feedback e testes. Para mim, esse apoio significa muito mais do que dinheiro: é sinal de que o tempo e o esforço que dedico ao GboardSamsung realmente valem a pena. Isso me motiva muito a continuar evoluindo o teclado. Sou muito grato a cada um de vocês! 🙏"
                };
            case "de":
                return new String[] {
                    "Dankeschön",
                    "Ein besonderer Dank an alle, die das Projekt über Boosty oder mit Kryptowährungen unterstützen, sowie an alle, die mit Ideen, Feedback und Tests helfen. Für mich bedeutet diese Unterstützung viel mehr als nur Geld: Sie zeigt mir, dass die Zeit und Mühe, die ich in GboardSamsung stecke, sich wirklich lohnen. Das motiviert mich enorm, die Tastatur immer weiter zu verbessern. Ich schätze jeden einzelnen von euch! 🙏"
                };
            case "fr":
                return new String[] {
                    "Merci",
                    "Un merci tout particulier à toutes les personnes qui soutiennent le projet sur Boosty ou en crypto, ainsi qu'à celles qui aident avec des idées, des retours et des tests. Pour moi, ce soutien signifie bien plus que de l'argent : c'est le signe que le temps et les efforts consacrés à GboardSamsung comptent vraiment. Cela me motive à faire évoluer le clavier encore plus loin. J'apprécie sincèrement chacun de vous ! 🙏"
                };
            case "it":
                return new String[] {
                    "Ringraziamento",
                    "Un ringraziamento speciale a tutti coloro che sostengono il progetto su Boosty o con criptovalute, e a chi aiuta con idee, feedback e test. Per me questo supporto significa molto più del denaro: è il segno che il tempo e l'impegno che dedico a GboardSamsung contano davvero. Mi motiva molto a continuare a migliorare la tastiera. Apprezzo sinceramente ognuno di voi! 🙏"
                };
            case "pl":
                return new String[] {
                    "Podziękowania",
                    "Szczególne podziękowania dla wszystkich, którzy wspierają projekt na Boosty lub kryptowalutami, a także dla tych, którzy pomagają pomysłami, opiniami i testami. Dla mnie takie wsparcie znaczy o wiele więcej niż pieniądze: to znak, że czas i wysiłek wkładane w GboardSamsung naprawdę mają sens. Bardzo mnie to motywuje do dalszego rozwijania klawiatury. Doceniam każdego z Was! 🙏"
                };
            case "tr":
                return new String[] {
                    "Teşekkürler",
                    "Projeyi Boosty veya kripto ile destekleyen herkese ve fikirleri, geri bildirimleri ve testleriyle katkıda bulunan herkese özel teşekkürler. Benim için bu destek paradan çok daha fazlasını ifade ediyor: GboardSamsung için harcadığım zaman ve emeğin gerçekten değerli olduğunun bir göstergesi. Klavyeyi daha da geliştirmek için bana büyük motivasyon veriyor. Her birinize içtenlikle teşekkür ederim! 🙏"
                };
            case "ar":
                return new String[] {
                    "شكر وتقدير",
                    "شكر خاص لكل من يدعم المشروع عبر Boosty أو العملات الرقمية، ولكل من يساعد بالأفكار والملاحظات والتجارب. بالنسبة لي، هذا الدعم يعني أكثر بكثير من مجرد المال: إنه دليل على أن الوقت والجهد اللذين أبذلهما في GboardSamsung يستحقان العناء حقاً، ويحفزني كثيراً على مواصلة تطوير لوحة المفاتيح. أقدّر كل واحد منكم من أعماق قلبي! 🙏"
                };
            case "fa":
                return new String[] {
                    "سپاسگزاری",
                    "سپاس ویژه از همه کسانی که از طریق Boosty یا رمزارز از پروژه حمایت می‌کنند و همچنین از همه عزیزانی که با ایده‌ها، بازخوردها و تست‌ها کمک می‌کنند. برای من این حمایت خیلی بیشتر از پول ارزش دارد: نشانه‌ای است که زمان و تلاشی که برای GboardSamsung می‌گذارم واقعاً ارزشمند است و انگیزه زیادی برای بهتر کردن صفحه‌کلید می‌دهد. قدردان تک‌تک شما هستم! 🙏"
                };
            case "hi":
                return new String[] {
                    "धन्यवाद",
                    "Boosty या क्रिप्टो से प्रोजेक्ट का समर्थन करने वाले सभी लोगों, और विचारों, सुझावों व टेस्टिंग से मदद करने वाले हर एक व्यक्ति का विशेष धन्यवाद। मेरे लिए यह समर्थन सिर्फ पैसों से कहीं बढ़कर है: यह इस बात का संकेत है कि GboardSamsung में लगाया गया मेरा समय और मेहनत वास्तव में सार्थक है। इससे मुझे कीबोर्ड को और बेहतर बनाने की बड़ी प्रेरणा मिलती है। मैं आप सभी की दिल से सराहना करता हूँ! 🙏"
                };
            case "zh":
                return new String[] {
                    "感谢",
                    "特别感谢所有通过 Boosty 或加密货币支持本项目的朋友，也感谢每一位提供想法、反馈和参与测试的用户。对我来说，这份支持远不止金钱本身：它证明了我投入在 GboardSamsung 上的时间与努力真的很有意义，也给了我持续打磨这款输入法的巨大动力。衷心感谢你们每一个人！🙏"
                };
            case "ja":
                return new String[] {
                    "感謝",
                    "Boosty や暗号資産でプロジェクトを支援してくださる皆さま、そしてアイデアやフィードバック、テストで協力してくださる皆さまに心より感謝します。私にとってこの支援は単なるお金以上の意味があり、GboardSamsung に注いでいる時間と努力が本当に価値あるものだと実感させてくれます。キーボードをさらに良くしていく大きな励みになります。皆さん一人ひとりに心から感謝します！🙏"
                };
            case "ko":
                return new String[] {
                    "감사합니다",
                    "Boosty나 암호화폐로 프로젝트를 후원해 주시는 모든 분들과 아이디어, 피드백, 테스트로 도움을 주시는 모든 분들께 진심으로 감사드립니다. 저에게 이런 응원은 단순한 금전적 지원 그 이상입니다. GboardSamsung에 들인 시간과 노력이 정말 가치 있다는 신호이며, 키보드를 계속 더 좋게 만드는 큰 원동력이 됩니다. 여러분 한 분 한 분께 진심으로 감사드립니다! 🙏"
                };
            case "id":
                return new String[] {
                    "Terima kasih",
                    "Terima kasih khusus kepada semua yang mendukung proyek ini melalui Boosty atau kripto, serta semua yang membantu dengan ide, masukan, dan pengujian. Bagi saya, dukungan seperti ini berarti jauh lebih dari sekadar uang: ini tanda bahwa waktu dan usaha yang saya curahkan untuk GboardSamsung benar-benar berarti dan sangat memotivasi saya untuk terus membuat papan ketik ini lebih baik. Saya sangat menghargai kalian semua! 🙏"
                };
            case "vi":
                return new String[] {
                    "Lời cảm ơn",
                    "Cảm ơn đặc biệt đến tất cả những ai đã ủng hộ dự án qua Boosty hoặc tiền mã hóa, cũng như mọi người đã đóng góp ý tưởng, phản hồi và kiểm thử. Với tôi, sự ủng hộ này còn ý nghĩa hơn nhiều so với tiền bạc: đó là dấu hiệu cho thấy thời gian và công sức tôi dành cho GboardSamsung thực sự xứng đáng, tiếp thêm động lực lớn để tôi hoàn thiện bàn phím tốt hơn nữa. Trân trọng từng người trong các bạn! 🙏"
                };
            case "nl":
                return new String[] {
                    "Dankwoord",
                    "Speciale dank aan iedereen die het project steunt via Boosty of crypto, en aan iedereen die helpt met ideeën, feedback en testen. Voor mij betekent die steun veel meer dan geld alleen: het is een teken dat de tijd en moeite die ik in GboardSamsung steek echt waardevol zijn. Het motiveert me enorm om het toetsenbord steeds beter te maken. Ik waardeer ieder van jullie enorm! 🙏"
                };
            case "sw":
                return new String[] {
                    "Shukrani",
                    "Shukrani za pekee kwa kila mtu anayeunga mkono mradi huu kupitia Boosty au sarafu za kidijitali, pamoja na wote wanaosaidia kwa mawazo, maoni na majaribio. Kwangu mimi, msaada huu una maana kubwa zaidi kuliko pesa: ni ishara kwamba muda na juhudi ninazoweka kwenye GboardSamsung zina thamani kweli na hunipa motisha kubwa ya kuendelea kuiboresha kibodi hii. Nawathamini nyote kwa dhati! 🙏"
                };
            default:
                return new String[] {
                    "Thank you",
                    "A special thank you to everyone who supports the project on Boosty or with crypto, as well as everyone who helps with ideas, feedback, and testing. For me, this kind of support means much more than just money: it is a sign that the time and effort I put into GboardSamsung truly matter. It really motivates me to keep pushing the project forward and making the keyboard even better. I genuinely appreciate every single one of you! 🙏"
                };
        }
    }
}
