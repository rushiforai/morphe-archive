package dev.jason.gboardpatches.extension.settings;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.ImageDecoder;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.AnimatedImageDrawable;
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
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import dev.jason.gboardpatches.extension.R;

/**
 * Displays a One UI-styled floating "What's New" dialog matching SBrowserX's signature design:
 * 4 tinted semi-transparent cards with matching colored borders, an amber-olive collapsible
 * previous versions block with per-release rows, and a purple "From the author" card.
 */
final class GboardWhatsNewSheet {
    static final String CURRENT_PATCHES_VERSION = "4.25.1";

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

    private static final List<ReleaseEntry> RELEASES = Collections.unmodifiableList(Arrays.asList(
            new ReleaseEntry(
                    "4.25.0",
                    0,
                    new int[] {
                            R.string.gboard_patches_whats_new_v425_card_1,
                            R.string.gboard_patches_whats_new_v425_card_2,
                            R.string.gboard_patches_whats_new_v425_card_3,
                            R.string.gboard_patches_whats_new_v425_card_4,
                            R.string.gboard_patches_whats_new_v425_card_5,
                            R.string.gboard_patches_whats_new_v425_card_6,
                            R.string.gboard_patches_whats_new_v425_card_7,
                            R.string.gboard_patches_whats_new_v425_card_8
                    },
                    false),
            new ReleaseEntry(
                    "4.24.0",
                    0,
                    new int[] {
                            R.string.gboard_patches_whats_new_v424_item_1,
                            R.string.gboard_patches_whats_new_v424_item_2,
                            R.string.gboard_patches_whats_new_v424_item_3,
                            R.string.gboard_patches_whats_new_v424_item_4,
                            R.string.gboard_patches_whats_new_v424_item_5,
                            R.string.gboard_patches_whats_new_v424_item_6,
                            R.string.gboard_patches_whats_new_v424_item_7
                    },
                    false),
            new ReleaseEntry(
                    "4.23.0",
                    R.string.gboard_patches_whats_new_v423_summary,
                    new int[] {
                            R.string.gboard_patches_whats_new_v423_item_1,
                            R.string.gboard_patches_whats_new_v423_item_2
                    },
                    false),
            new ReleaseEntry(
                    "4.22.0",
                    R.string.gboard_patches_whats_new_v422_summary,
                    new int[] {
                            R.string.gboard_patches_whats_new_v422_item_1,
                            R.string.gboard_patches_whats_new_v422_item_2,
                            R.string.gboard_patches_whats_new_v422_item_3,
                            R.string.gboard_patches_whats_new_v422_item_4
                    },
                    false),
            new ReleaseEntry(
                    "4.21.0",
                    R.string.gboard_patches_whats_new_v421_summary,
                    new int[] {
                            R.string.gboard_patches_whats_new_v421_item_1,
                            R.string.gboard_patches_whats_new_v421_item_2,
                            R.string.gboard_patches_whats_new_v421_item_3,
                            R.string.gboard_patches_whats_new_v421_item_4
                    },
                    false),
            new ReleaseEntry(
                    "4.20.0",
                    R.string.gboard_patches_whats_new_v420_summary,
                    new int[] {
                            R.string.gboard_patches_whats_new_v420_item_1,
                            R.string.gboard_patches_whats_new_v420_item_2,
                            R.string.gboard_patches_whats_new_v420_item_3,
                            R.string.gboard_patches_whats_new_v420_item_4
                    },
                    false),
            new ReleaseEntry(
                    "4.19.0",
                    R.string.gboard_patches_whats_new_v419_summary,
                    new int[] {
                            R.string.gboard_patches_whats_new_item_1,
                            R.string.gboard_patches_whats_new_item_2,
                            R.string.gboard_patches_whats_new_item_3,
                            R.string.gboard_patches_whats_new_item_4,
                            R.string.gboard_patches_whats_new_item_5
                    },
                    true),
            new ReleaseEntry(
                    "4.18.0",
                    R.string.gboard_patches_whats_new_v418_summary,
                    new int[] {
                            R.string.gboard_patches_whats_new_v418_item_1,
                            R.string.gboard_patches_whats_new_v418_item_2,
                            R.string.gboard_patches_whats_new_v418_item_3
                    },
                    false)
    ));

    // Distinct per-card palette (dark / light)
    private static final int[] CARD_ACCENTS_DARK = {
            0xFFF87171, // Coral-red
            0xFF34D399, // Emerald green
            0xFF60A5FA, // One UI blue
            0xFFC084FC, // Soft purple
            0xFF22D3EE, // Cyan
            0xFFF472B6, // Rose pink
            0xFF818CF8  // Indigo
    };
    private static final int[] CARD_ACCENTS_LIGHT = {
            0xFFDC2626,
            0xFF059669,
            0xFF0381FE,
            0xFF7C3AED,
            0xFF0891B2,
            0xFFDB2777,
            0xFF4F46E5
    };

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
        showDialog(activity, nightMode, lastSeen);
    }

    private static void showDialog(Activity activity, boolean nightMode, String lastSeenVersion) {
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
            int purpleAccent = nightMode ? 0xFFC084FC : 0xFF7C3AED;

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
                if ("4.22.0".equals(latest.version)) {
                    if (i == 0) {
                        addStaticPreview(activity, tintedCard,
                                "settings-previews/whatsnew/autofill_toolbar_key.jpg", 260);
                    } else if (i == 1) {
                        addSideBySidePreviews(activity, tintedCard,
                                "settings-previews/whatsnew/cursor_veil_navbar.jpg",
                                "settings-previews/whatsnew/cursor_translate_clean.jpg");
                    }
                } else if (latest.hasV419Previews) {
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
                    } else if (i == 3) {
                        addStaticPreview(activity, tintedCard,
                                "settings-previews/whatsnew/smooth_suggestions_studio.jpg", 260);
                    }
                }
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.bottomMargin = dp(activity, 10);
                cardsColumn.addView(tintedCard, lp);
            }

            // 2. Fixes, improvements and refinements block
            LinearLayout fixesCard = buildTintedCard(
                    activity,
                    GboardSettingsText.get(activity, R.string.gboard_patches_whats_new_v425_fixes),
                    nightMode ? 0xFF34D399 : 0xFF059669,
                    nightMode,
                    textBody);
            LinearLayout.LayoutParams fxLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            fxLp.bottomMargin = dp(activity, 10);
            cardsColumn.addView(fixesCard, fxLp);

            // 3. Handled & closed issues block
            LinearLayout issuesCard = buildTintedCard(
                    activity,
                    GboardSettingsText.get(activity, R.string.gboard_patches_whats_new_v425_issues),
                    nightMode ? 0xFF60A5FA : 0xFF2563EB,
                    nightMode,
                    textBody);
            LinearLayout.LayoutParams isLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            isLp.bottomMargin = dp(activity, 10);
            cardsColumn.addView(issuesCard, isLp);

            // 4. Amber-olive "Previous versions (tap to expand)" card (placed at the very bottom)
            List<ReleaseEntry> missed = resolveReleasesToDisplay(lastSeenVersion);

            LinearLayout historyCard = new LinearLayout(activity);
            historyCard.setOrientation(LinearLayout.VERTICAL);
            int hPad = dp(activity, 16);
            historyCard.setPadding(hPad, dp(activity, 14), hPad, dp(activity, 10));
            GradientDrawable historyBg = new GradientDrawable();
            historyBg.setColor(withAlpha(amberAccent, nightMode ? 36 : 22));
            historyBg.setCornerRadius(dp(activity, 18));
            historyBg.setStroke(dp(activity, 1), withAlpha(amberAccent, nightMode ? 115 : 85));
            historyCard.setBackground(historyBg);

            TextView historyTitle = new TextView(activity);
            historyTitle.setText(GboardSettingsText.get(
                    activity, R.string.gboard_patches_whats_new_history_header));
            historyTitle.setTextColor(amberAccent);
            historyTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            historyTitle.setTypeface(Typeface.DEFAULT_BOLD);
            LinearLayout.LayoutParams htLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            htLp.bottomMargin = dp(activity, 8);
            historyCard.addView(historyTitle, htLp);

            int dividerColor = withAlpha(amberAccent, nightMode ? 48 : 40);
            for (int r = 1; r < RELEASES.size(); r++) {
                ReleaseEntry old = RELEASES.get(r);
                boolean expandByDefault = false;

                if (r > 1) {
                    View divider = new View(activity);
                    divider.setBackgroundColor(dividerColor);
                    LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 1));
                    historyCard.addView(divider, divLp);
                }

                LinearLayout releaseRow = new LinearLayout(activity);
                releaseRow.setOrientation(LinearLayout.HORIZONTAL);
                releaseRow.setGravity(Gravity.CENTER_VERTICAL);
                releaseRow.setPadding(0, dp(activity, 11), 0, dp(activity, 11));
                releaseRow.setClickable(true);
                releaseRow.setFocusable(true);

                TextView verBadge = new TextView(activity);
                verBadge.setText("v" + old.version);
                verBadge.setTextColor(amberAccent);
                verBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                verBadge.setTypeface(Typeface.DEFAULT_BOLD);
                LinearLayout.LayoutParams vbLp = new LinearLayout.LayoutParams(
                        dp(activity, 54), ViewGroup.LayoutParams.WRAP_CONTENT);
                vbLp.rightMargin = dp(activity, 8);
                releaseRow.addView(verBadge, vbLp);

                TextView summaryView = new TextView(activity);
                String summaryText = old.summaryResId != 0
                        ? GboardSettingsText.get(activity, old.summaryResId)
                        : GboardSettingsText.get(activity, old.itemResIds[0]);
                summaryView.setText(summaryText);
                summaryView.setTextColor(textBody);
                summaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                summaryView.setLineSpacing(dp(activity, 2), 1.0f);
                LinearLayout.LayoutParams sumLp = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                sumLp.rightMargin = dp(activity, 8);
                releaseRow.addView(summaryView, sumLp);

                TextView arrow = new TextView(activity);
                arrow.setText(expandByDefault ? "\u25BE" : "\u25B8");
                arrow.setTextColor(amberAccent);
                arrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
                releaseRow.addView(arrow);

                historyCard.addView(releaseRow);

                LinearLayout detailsBox = new LinearLayout(activity);
                detailsBox.setOrientation(LinearLayout.VERTICAL);
                detailsBox.setPadding(dp(activity, 4), 0, dp(activity, 4), dp(activity, 10));
                detailsBox.setVisibility(expandByDefault ? View.VISIBLE : View.GONE);

                for (int itemRes : old.itemResIds) {
                    TextView row = new TextView(activity);
                    row.setText("\u2022 " + GboardSettingsText.get(activity, itemRes));
                    row.setTextColor(textBody);
                    row.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                    row.setLineSpacing(dp(activity, 2), 1.0f);
                    LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    rLp.bottomMargin = dp(activity, 5);
                    detailsBox.addView(row, rLp);
                }

                releaseRow.setOnClickListener(v -> {
                    boolean open = detailsBox.getVisibility() == View.VISIBLE;
                    detailsBox.setVisibility(open ? View.GONE : View.VISIBLE);
                    arrow.setText(open ? "\u25B8" : "\u25BE");
                });

                historyCard.addView(detailsBox);
            }

            // historyCard added at the very bottom below authorCard

            // 2.5. Community badges block (GitHub & Telegram)
            LinearLayout communityCard = new LinearLayout(activity);
            communityCard.setOrientation(LinearLayout.VERTICAL);
            int cPad = dp(activity, 14);
            communityCard.setPadding(cPad, cPad, cPad, cPad);
            GradientDrawable communityBg = new GradientDrawable();
            communityBg.setColor(nightMode ? 0xFF1C1F26 : 0xFFFFFFFF);
            communityBg.setCornerRadius(dp(activity, 18));
            communityBg.setStroke(dp(activity, 1), outerStroke);
            communityCard.setBackground(communityBg);

            communityCard.addView(buildWhatsNewCommunityBadge(
                    activity,
                    "GitHub (ElectroUndead/GboardSamsung-GigaAM-Patches)",
                    GboardSettingsText.get(activity, R.string.gboard_patches_badge_github_subtitle),
                    nightMode ? 0xFF291F3D : 0xFFF3ECFF,
                    nightMode ? 0xFF7E57C2 : 0xFFC9A7F5,
                    nightMode ? 0xFFC084FC : 0xFF6B21A8,
                    nightMode ? 0xFF94A3B8 : 0xFF475569,
                    nightMode ? 0xFFA78BFA : 0xFF7C3AED,
                    "https://github.com/ElectroUndead/GboardSamsung-GigaAM-Patches"));

            View badgeSpacer = new View(activity);
            badgeSpacer.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 10)));
            communityCard.addView(badgeSpacer);

            communityCard.addView(buildWhatsNewCommunityBadge(
                    activity,
                    "Telegram (@vortex_node)",
                    GboardSettingsText.get(activity, R.string.gboard_patches_badge_telegram_subtitle),
                    nightMode ? 0xFF132B38 : 0xFFE8F6FD,
                    nightMode ? 0xFF29799E : 0xFF8AD0EE,
                    nightMode ? 0xFF38BDF8 : 0xFF0284C7,
                    nightMode ? 0xFF94A3B8 : 0xFF475569,
                    nightMode ? 0xFF38BDF8 : 0xFF0284C7,
                    "https://t.me/vortex_node"));

            LinearLayout.LayoutParams ccLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            ccLp.bottomMargin = dp(activity, 10);
            cardsColumn.addView(communityCard, ccLp);

            // 3. Purple "From the author" card (matching SBrowserX style)
            LinearLayout authorCard = new LinearLayout(activity);
            authorCard.setOrientation(LinearLayout.VERTICAL);
            authorCard.setPadding(dp(activity, 16), dp(activity, 14), dp(activity, 16), dp(activity, 14));
            GradientDrawable authorBg = new GradientDrawable();
            authorBg.setColor(withAlpha(purpleAccent, nightMode ? 40 : 22));
            authorBg.setCornerRadius(dp(activity, 18));
            authorBg.setStroke(dp(activity, 1), withAlpha(purpleAccent, nightMode ? 115 : 85));
            authorCard.setBackground(authorBg);

            TextView authorTitle = new TextView(activity);
            authorTitle.setText(GboardSettingsText.get(
                    activity, R.string.gboard_patches_whats_new_author_title));
            authorTitle.setTextColor(purpleAccent);
            authorTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            authorTitle.setTypeface(Typeface.DEFAULT_BOLD);
            LinearLayout.LayoutParams atLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            atLp.bottomMargin = dp(activity, 6);
            authorCard.addView(authorTitle, atLp);

            TextView authorBody = new TextView(activity);
            authorBody.setText(GboardSettingsText.get(
                    activity, R.string.gboard_patches_whats_new_author_body));
            authorBody.setTextColor(textBody);
            authorBody.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            authorBody.setLineSpacing(dp(activity, 3), 1.0f);
            authorCard.addView(authorBody);

            LinearLayout.LayoutParams acLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            acLp.bottomMargin = dp(activity, 10);
            cardsColumn.addView(authorCard, acLp);

            LinearLayout.LayoutParams hcLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            hcLp.bottomMargin = dp(activity, 4);
            cardsColumn.addView(historyCard, hcLp);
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

    private static LinearLayout buildWhatsNewCommunityBadge(
            Activity activity,
            String title,
            String subtitle,
            int fillColor,
            int strokeColor,
            int titleColor,
            int subtitleColor,
            int arrowColor,
            String url) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int padH = dp(activity, 16);
        int padV = dp(activity, 12);
        row.setPadding(padH, padV, padH, padV);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(fillColor);
        bg.setCornerRadius(dp(activity, 16));
        bg.setStroke(Math.max(1, dp(activity, 1.5f)), strokeColor);
        row.setBackground(bg);
        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(v -> {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                activity.startActivity(intent);
            } catch (Throwable ignored) {
            }
        });

        LinearLayout textCol = new LinearLayout(activity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView titleView = new TextView(activity);
        titleView.setText(title);
        titleView.setTextColor(titleColor);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        textCol.addView(titleView);

        TextView subView = new TextView(activity);
        subView.setText(subtitle);
        subView.setTextColor(subtitleColor);
        subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        subView.setPadding(0, dp(activity, 2), 0, 0);
        textCol.addView(subView);

        row.addView(textCol);

        TextView arrowView = new TextView(activity);
        arrowView.setText("\u2192");
        arrowView.setTextColor(arrowColor);
        arrowView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        arrowView.setTypeface(Typeface.DEFAULT_BOLD);
        arrowView.setPadding(dp(activity, 12), 0, 0, 0);
        row.addView(arrowView);

        return row;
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
        } catch (Throwable ignored) {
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
        } catch (Throwable ignored) {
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
        } catch (Throwable ignored) {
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
