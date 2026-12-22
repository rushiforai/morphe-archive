/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.history;

import android.app.Activity;
import android.content.Context;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.widget.Toast;
import me.toidicakhia.extension.locket.LocketFonts;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.ui.LocketComposeBridge;

/**
 * Native 120fps Jetpack Compose filter empty state rendered inside Locket's History Viewer
 * ({@code Lao7.a}) whenever an active Bookmarks or Search filter matches zero moments — zero
 * polling timers, zero UI-thread disk I/O, and zero Android View overlays.
 */
@SuppressWarnings("unused")
public final class LocketHistoryEmptyState {

    // Unique Compose slot-table replace group keys (never collide across siblings).
    private static final int GROUP_HISTORY_EMPTY = 0x51A0C130;
    private static final int GROUP_HISTORY_EMPTY_CONTENT = 0x51A0C131;
    private static final int GROUP_HISTORY_EMPTY_PRIMARY_CTA = 0x51A0C132;
    private static final int GROUP_HISTORY_EMPTY_SECONDARY_CTA = 0x51A0C133;

    // Native Compose filter-empty state color tokens.
    private static final int COLOR_GOLD = 0xFFFFB800;
    private static final int COLOR_EMPTY_EMBLEM_FILL = 0x16FFB800;
    private static final int COLOR_EMPTY_EMBLEM_STROKE = 0x38FFB800;
    private static final int COLOR_EMPTY_SEARCH_LENS_FILL = 0x1EFFB800;
    private static final int COLOR_EMPTY_HEADLINE = 0xF5FFFFFF;
    private static final int COLOR_EMPTY_SUBTITLE = 0x99FFFFFF;
    private static final int COLOR_EMPTY_CTA_BG = 0x22FFFFFF;
    private static final int COLOR_EMPTY_CTA_TEXT = 0xFFFFFFFF;

    // Geometry & typography tokens.
    private static final int EMPTY_QUERY_MAX_CHARS = 26;
    private static final float EMPTY_VERTICAL_LIFT_DP = 16f;
    private static final float EMPTY_EMBLEM_SIZE_DP = 64f;
    private static final float EMPTY_EMBLEM_GAP_DP = 20f;
    private static final float EMPTY_HEADLINE_HEIGHT_DP = 24f;
    private static final float EMPTY_HEADLINE_SP = 19f;
    private static final float EMPTY_HEADLINE_GAP_DP = 8f;
    private static final float EMPTY_SUBTITLE_LINE_HEIGHT_DP = 19f;
    private static final float EMPTY_SUBTITLE_SP = 13.5f;
    private static final float EMPTY_CTA_TOP_GAP_DP = 24f;
    private static final float EMPTY_PRIMARY_CTA_HEIGHT_DP = 40f;
    private static final float EMPTY_PRIMARY_CTA_RADIUS_DP = 20f;
    private static final float EMPTY_PRIMARY_CTA_SP = 14f;
    private static final float EMPTY_PRIMARY_CTA_PAD_H_TOTAL_DP = 44f;
    private static final float EMPTY_CTA_MIN_WIDTH_DP = 168f;
    static final float EMPTY_SECONDARY_CTA_GAP_DP = 5f;
    static final float EMPTY_SECONDARY_CTA_HEIGHT_DP = 44f;
    private static final float EMPTY_SECONDARY_CTA_RADIUS_DP = 22f;
    private static final float EMPTY_SECONDARY_CTA_SP = 13f;
    private static final float EMPTY_SECONDARY_CTA_PAD_H_TOTAL_DP = 32f;

    // Cached font bundle and UI-thread scratch draw primitives (zero per-frame allocs at 120fps).
    private static volatile TypefaceBundle cachedTypefaces;
    private static final ThreadLocal<DrawScratch> DRAW_SCRATCH = ThreadLocal.withInitial(DrawScratch::new);

    private LocketHistoryEmptyState() {}

    // -------------------------------------------------------------------------
    // Pure-JVM deterministic layout, copy, and wrapping helpers
    // -------------------------------------------------------------------------

    /**
     * In a Compose {@code Box(Alignment.Center)}, applying
     * {@code Modifier.padding(top = T, bottom = B).size(w, h)} shifts the inner child's vertical
     * center by {@code (T - B) / 2}. Setting {@code T = max(0, 2 * dy)} and
     * {@code B = max(0, -2 * dy)} shifts the child's center by exactly {@code dy} dp.
     */
    public static float computeCenterTopPaddingDp(float dyFromCenterDp) {
        return dyFromCenterDp > 0f ? dyFromCenterDp * 2f : 0f;
    }

    /**
     * Companion bottom padding for {@link #computeCenterTopPaddingDp(float)}.
     */
    public static float computeCenterBottomPaddingDp(float dyFromCenterDp) {
        return dyFromCenterDp < 0f ? -dyFromCenterDp * 2f : 0f;
    }

    /**
     * Pure-JVM helper computing empty-state content width in dp, clamped safely against narrow
     * containers ({@code availableWidthDp < 220dp}) so text and CTAs never overflow horizontally.
     */
    public static float computeContentWidthDp(float availableWidthDp) {
        float safeAvailable = availableWidthDp > 0f ? availableWidthDp : 360f;
        float maxWidth = Math.max(120f, safeAvailable - 16f);
        float preferred = Math.min(300f, safeAvailable - 48f);
        return Math.min(maxWidth, Math.max(220f, preferred));
    }

    /**
     * Immutable copy bundle for {@link #composeHistoryEmptyState(Object, Object)}.
     */
    public static final class EmptyStateCopy {
        public final boolean showBookmarkEmblem;
        public final String headline;
        public final String subtitle;
        public final String primaryCtaLabel;
        public final String secondaryCtaLabel;

        public EmptyStateCopy(boolean showBookmarkEmblem, String headline, String subtitle,
                String primaryCtaLabel, String secondaryCtaLabel) {
            this.showBookmarkEmblem = showBookmarkEmblem;
            this.headline = headline;
            this.subtitle = subtitle;
            this.primaryCtaLabel = primaryCtaLabel;
            this.secondaryCtaLabel = secondaryCtaLabel;
        }

        public boolean hasSecondaryCta() {
            return secondaryCtaLabel != null && !secondaryCtaLabel.isEmpty();
        }
    }

    /**
     * Pure-JVM helper resolving headline, subtitle, emblem icon, and conditional Vault CTA copy
     * for the native Compose History filter-empty state.
     */
    public static EmptyStateCopy resolveEmptyStateCopy(boolean bmMode, boolean searchActive,
            String query, int vaultCount) {
        boolean bookmarksOnly = bmMode && !searchActive;
        String headline = bookmarksOnly ? "No bookmarked moments" : "No matching moments";
        String subtitle;
        if (bookmarksOnly) {
            subtitle = "Tap the bookmark icon on any moment to save it here.";
        } else {
            String trimmedQuery = query != null ? query.trim() : "";
            if (!trimmedQuery.isEmpty()) {
                subtitle = "No moments matched \"" + ellipsizeQuery(trimmedQuery, EMPTY_QUERY_MAX_CHARS) + "\".";
            } else {
                subtitle = "No moments matched your active filters.";
            }
        }
        String secondaryCta = (bmMode && vaultCount > 0) ? "Open Bookmarks Vault" : null;
        return new EmptyStateCopy(bookmarksOnly, headline, subtitle, "Show all moments", secondaryCta);
    }

    /**
     * Localized counterpart of {@link #resolveEmptyStateCopy(boolean, boolean, String, int)} used
     * by the rendered Compose empty state. Keeps the pure English helper stable for callers/tests.
     */
    public static EmptyStateCopy resolveEmptyStateCopyLocalized(boolean bmMode, boolean searchActive,
            String query, int vaultCount) {
        boolean bookmarksOnly = bmMode && !searchActive;
        String headline = bookmarksOnly
                ? LocketStrings.t("locket.no_bookmarked_moments")
                : LocketStrings.t("locket.no_matching_moments");
        String subtitle;
        if (bookmarksOnly) {
            subtitle = LocketStrings.t("locket.tap_the_bookmark_icon_on_any_moment_to_save_it_here");
        } else {
            String trimmedQuery = query != null ? query.trim() : "";
            if (!trimmedQuery.isEmpty()) {
                subtitle = LocketStrings.t("locket.no_moments_matched_s",
                        ellipsizeQuery(trimmedQuery, EMPTY_QUERY_MAX_CHARS));
            } else {
                subtitle = LocketStrings.t("locket.no_moments_matched_your_active_filters");
            }
        }
        String secondaryCta = (bmMode && vaultCount > 0)
                ? LocketStrings.t("locket.open_bookmarks_vault_cta")
                : null;
        return new EmptyStateCopy(bookmarksOnly, headline, subtitle,
                LocketStrings.t("locket.show_all_moments"), secondaryCta);
    }

    /**
     * Pure-JVM helper truncating a search query to {@code maxChars} with a trailing ellipsis when
     * longer than {@code maxChars}.
     */
    public static String ellipsizeQuery(String query, int maxChars) {
        if (query == null) {
            return "";
        }
        String trimmed = query.trim();
        if (maxChars <= 0 || trimmed.length() <= maxChars) {
            return trimmed;
        }
        if (maxChars == 1) {
            return "\u2026";
        }
        int cut = maxChars - 1;
        if (cut > 0 && cut < trimmed.length() && Character.isHighSurrogate(trimmed.charAt(cut - 1))) {
            cut--;
        }
        String prefix = trimmed.substring(0, cut).trim();
        return prefix + "\u2026";
    }

    @FunctionalInterface
    interface TextWidthMeasurer {
        float measure(String text);
    }

    /**
     * Pure-JVM word wrapper returning at most {@code maxLines} lines, ellipsizing the final line
     * (including single-line inputs when {@code maxLines <= 1}) if content exceeds {@code maxWidthPx}.
     */
    static String[] wrapTextLines(String text, float maxWidthPx, TextWidthMeasurer measurer, int maxLines) {
        if (text == null || text.isEmpty()) {
            return new String[] {""};
        }
        if (maxWidthPx <= 0f || measurer == null || measurer.measure(text) <= maxWidthPx) {
            return new String[] {text};
        }
        if (maxLines <= 1) {
            return new String[] {ellipsizeToWidth(text, maxWidthPx, measurer)};
        }

        String[] words = text.split("\\s+");
        String[] lines = new String[maxLines];
        int lineIdx = 0;
        StringBuilder current = new StringBuilder();

        for (int i = 0; i < words.length; i++) {
            String word = words[i];
            if (word.isEmpty()) {
                continue;
            }
            if (current.length() == 0) {
                current.append(word);
                continue;
            }
            String candidate = current + " " + word;
            if (measurer.measure(candidate) <= maxWidthPx) {
                current.append(' ').append(word);
            } else if (lineIdx + 1 < maxLines) {
                lines[lineIdx++] = current.toString();
                current.setLength(0);
                current.append(word);
            } else {
                // Append remaining text to final line and ellipsize to fit.
                current.append(' ').append(word);
                for (int j = i + 1; j < words.length; j++) {
                    if (!words[j].isEmpty()) {
                        current.append(' ').append(words[j]);
                    }
                }
                break;
            }
        }
        String lastLine = current.toString();
        if (measurer.measure(lastLine) > maxWidthPx) {
            lastLine = ellipsizeToWidth(lastLine, maxWidthPx, measurer);
        }
        lines[lineIdx++] = lastLine;

        if (lineIdx == lines.length) {
            return lines;
        }
        String[] out = new String[lineIdx];
        System.arraycopy(lines, 0, out, 0, lineIdx);
        return out;
    }

    static String ellipsizeToWidth(String text, float maxWidthPx, TextWidthMeasurer measurer) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        final String ellipsis = "\u2026";
        if (measurer.measure(ellipsis) > maxWidthPx) {
            return ellipsis;
        }
        int end = text.length();
        while (end > 1) {
            int safeEnd = end;
            if (safeEnd < text.length() && Character.isHighSurrogate(text.charAt(safeEnd - 1))) {
                safeEnd--;
            }
            String candidate = text.substring(0, safeEnd).trim() + ellipsis;
            if (measurer.measure(candidate) <= maxWidthPx) {
                return candidate;
            }
            end = safeEnd - 1;
        }
        int firstEnd = Character.isHighSurrogate(text.charAt(0)) && text.length() >= 2 ? 2 : 1;
        return text.substring(0, firstEnd) + ellipsis;
    }

    // -------------------------------------------------------------------------
    // Native Compose filter empty state entrypoint
    // -------------------------------------------------------------------------

    /**
     * Hooked inside {@code Lao7.a}'s empty-feed branch whenever a Bookmarks or Search filter is
     * active and matches zero moments. Renders a calm, centered native Compose empty state with
     * warm-amber emblem, Proxima Soft typography, full-capsule {@code "Show all moments"} CTA, and
     * conditional {@code "Open Bookmarks Vault"} shortcut when offline bookmarks exist.
     */
    public static void composeHistoryEmptyState(Object composer, Object boxScope) {
        LocketComposeBridge.composeGroup(composer, GROUP_HISTORY_EMPTY, () -> {
            LocketComposeBridge.observeHistoryTick();

            LocketHistoryBridge.FilterState filter = LocketHistoryBridge.getFilter();
            boolean bmMode = filter != null && filter.bookmarkedOnly;
            boolean searchActive = filter != null && filter.isSearchActive();
            String query = filter != null ? filter.query : "";
            int vaultCount = bmMode ? LocketBookmarksStore.getCountFast() : 0;

            final EmptyStateCopy copy =
                    resolveEmptyStateCopyLocalized(bmMode, searchActive, query, vaultCount);
            Activity activity = LocketComposeBridge.getTrackedActivity();
            float d = resolveDensity(activity);
            float rawScaledD = resolveScaledDensity(activity, d);
            final float effectiveSpScale = rawScaledD > 0f ? Math.min(rawScaledD, d * 1.2f) : d;
            float fontScale = Math.max(1f, effectiveSpScale / d);
            float maxWDp = LocketComposeBridge.boxMaxWidthDp(boxScope);
            float contentWidthDp = computeContentWidthDp(maxWDp);
            float contentWidthPx = contentWidthDp * d;

            final TypefaceBundle fonts = resolveTypefaces(activity);
            DrawScratch measureScratch = DRAW_SCRATCH.get();

            measureScratch.textPaint.setTypeface(fonts.bold);
            measureScratch.textPaint.setTextSize(EMPTY_HEADLINE_SP * effectiveSpScale);
            final String fittedHeadline =
                    wrapTextLines(copy.headline, contentWidthPx, measureScratch.textPaint::measureText, 1)[0];

            measureScratch.textPaint.setTypeface(fonts.regular);
            measureScratch.textPaint.setTextSize(EMPTY_SUBTITLE_SP * effectiveSpScale);
            final String[] subtitleLines =
                    wrapTextLines(copy.subtitle, contentWidthPx, measureScratch.textPaint::measureText, 2);

            float minCtaW = Math.min(contentWidthDp, EMPTY_CTA_MIN_WIDTH_DP);

            measureScratch.textPaint.setTypeface(fonts.semiBold);
            measureScratch.textPaint.setTextSize(EMPTY_PRIMARY_CTA_SP * effectiveSpScale);
            float primaryTextW = measureScratch.textPaint.measureText(copy.primaryCtaLabel) / d;
            float primaryCtaW =
                    Math.max(minCtaW, Math.min(contentWidthDp, primaryTextW + EMPTY_PRIMARY_CTA_PAD_H_TOTAL_DP));
            final String fittedPrimaryLabel = wrapTextLines(copy.primaryCtaLabel, Math.max(40f, primaryCtaW - 16f) * d,
                    measureScratch.textPaint::measureText, 1)[0];

            final boolean showSecondary = copy.hasSecondaryCta();
            float secondaryCtaW = 0f;
            String fittedSecondaryLabel = copy.secondaryCtaLabel;
            if (showSecondary) {
                measureScratch.textPaint.setTypeface(fonts.semiBold);
                measureScratch.textPaint.setTextSize(EMPTY_SECONDARY_CTA_SP * effectiveSpScale);
                float secondaryTextW = measureScratch.textPaint.measureText(copy.secondaryCtaLabel) / d;
                secondaryCtaW = Math.max(minCtaW,
                        Math.min(contentWidthDp, secondaryTextW + EMPTY_SECONDARY_CTA_PAD_H_TOTAL_DP));
                fittedSecondaryLabel = wrapTextLines(copy.secondaryCtaLabel, Math.max(40f, secondaryCtaW - 16f) * d,
                        measureScratch.textPaint::measureText, 1)[0];
            }

            final float headlineHDp = EMPTY_HEADLINE_HEIGHT_DP * fontScale;
            final float subtitleLineHDp = EMPTY_SUBTITLE_LINE_HEIGHT_DP * fontScale;
            float headerBlockH = EMPTY_EMBLEM_SIZE_DP
                    + EMPTY_EMBLEM_GAP_DP
                    + headlineHDp
                    + EMPTY_HEADLINE_GAP_DP
                    + subtitleLines.length * subtitleLineHDp;
            float primaryTop = headerBlockH + EMPTY_CTA_TOP_GAP_DP;
            float primaryBottom = primaryTop + EMPTY_PRIMARY_CTA_HEIGHT_DP;
            float secondaryTop = primaryBottom + EMPTY_SECONDARY_CTA_GAP_DP;
            float totalH = showSecondary ? (secondaryTop + EMPTY_SECONDARY_CTA_HEIGHT_DP) : primaryBottom;

            float stackTopDy = -EMPTY_VERTICAL_LIFT_DP - (totalH * 0.5f);
            float headerDy = stackTopDy + (headerBlockH * 0.5f);
            float primaryDy = stackTopDy + primaryTop + (EMPTY_PRIMARY_CTA_HEIGHT_DP * 0.5f);
            float secondaryDy = stackTopDy + secondaryTop + (EMPTY_SECONDARY_CTA_HEIGHT_DP * 0.5f);

            final float finalSecondaryW = secondaryCtaW;
            final String finalSecondaryLabel = fittedSecondaryLabel;

            LocketComposeBridge.composeGroup(
                    composer,
                    GROUP_HISTORY_EMPTY_CONTENT,
                    () -> emitEmptyStateContent(
                            composer,
                            boxScope,
                            headerDy,
                            contentWidthDp,
                            headerBlockH,
                            headlineHDp,
                            subtitleLineHDp,
                            copy.showBookmarkEmblem,
                            fittedHeadline,
                            subtitleLines,
                            fonts,
                            effectiveSpScale));

            LocketComposeBridge.composeGroup(
                    composer,
                    GROUP_HISTORY_EMPTY_PRIMARY_CTA,
                    () -> emitEmptyStateCta(
                            composer,
                            boxScope,
                            primaryDy,
                            primaryCtaW,
                            EMPTY_PRIMARY_CTA_HEIGHT_DP,
                            EMPTY_PRIMARY_CTA_RADIUS_DP,
                            COLOR_EMPTY_CTA_BG,
                            COLOR_EMPTY_CTA_TEXT,
                            EMPTY_PRIMARY_CTA_SP,
                            fittedPrimaryLabel,
                            fonts.semiBold,
                            effectiveSpScale,
                            LocketHistoryEmptyState::onClearFiltersTap));

            LocketComposeBridge.composeGroup(composer, GROUP_HISTORY_EMPTY_SECONDARY_CTA, () -> {
                if (showSecondary) {
                    emitEmptyStateCta(composer, boxScope, secondaryDy, finalSecondaryW, EMPTY_SECONDARY_CTA_HEIGHT_DP,
                            EMPTY_SECONDARY_CTA_RADIUS_DP, 0, COLOR_GOLD, EMPTY_SECONDARY_CTA_SP, finalSecondaryLabel,
                            fonts.semiBold, effectiveSpScale, LocketHistoryEmptyState::onOpenBookmarksVaultTap);
                }
            });
        });
    }

    // -------------------------------------------------------------------------
    // Native Compose element emitters (120fps RenderNode drawBehind)
    // -------------------------------------------------------------------------

    private static void emitEmptyStateContent(Object composer, Object boxScope, float dyFromCenterDp, float widthDp,
            float heightDp, float headlineHeightDp, float subtitleLineHeightDp, boolean showBookmarkEmblem,
            String headline, String[] subtitleLines, TypefaceBundle fonts, float scaledD) {
        Object mod = LocketComposeBridge.modifierCompanion();
        Object center = LocketComposeBridge.alignmentCenter();
        if (mod == null || center == null) {
            return;
        }
        float topPad = computeCenterTopPaddingDp(dyFromCenterDp);
        float bottomPad = computeCenterBottomPaddingDp(dyFromCenterDp);
        mod = LocketComposeBridge.alignInBox(boxScope, mod, center);
        mod = LocketComposeBridge.padding(mod, 0f, topPad, 0f, bottomPad);
        mod = LocketComposeBridge.size(mod, widthDp, heightDp);
        mod = LocketComposeBridge.drawBehind(mod, (canvas, wPx, hPx, d) -> {
            DrawScratch scratch = DRAW_SCRATCH.get();
            Paint fillPaint = scratch.fillPaint;
            Paint strokePaint = scratch.strokePaint;
            Paint textPaint = scratch.textPaint;
            Path path = scratch.path;

            float cx = wPx * 0.5f;
            float emblemRadius = (EMPTY_EMBLEM_SIZE_DP * 0.5f) * d;
            float emblemCy = emblemRadius;

            // 1. 64dp warm-amber emblem circle (0x16FFB800 fill + 1dp 0x38FFB800 rim)
            fillPaint.setColor(COLOR_EMPTY_EMBLEM_FILL);
            canvas.drawCircle(cx, emblemCy, emblemRadius, fillPaint);

            float rimSw = Math.max(1f, 1f * d);
            strokePaint.setStrokeWidth(rimSw);
            strokePaint.setColor(COLOR_EMPTY_EMBLEM_STROKE);
            canvas.drawCircle(cx, emblemCy, Math.max(0f, emblemRadius - rimSw * 0.5f), strokePaint);

            // 28dp warm-amber emblem glyph
            strokePaint.setStrokeWidth(2.2f * d);
            strokePaint.setColor(COLOR_GOLD);
            if (showBookmarkEmblem) {
                float hw = 7.6f * d;
                float hh = 10.4f * d;
                float notch = 5.4f * d;
                path.reset();
                path.moveTo(cx - hw, emblemCy - hh);
                path.lineTo(cx + hw, emblemCy - hh);
                path.lineTo(cx + hw, emblemCy + hh);
                path.lineTo(cx, emblemCy + hh - notch);
                path.lineTo(cx - hw, emblemCy + hh);
                path.close();
                canvas.drawPath(path, strokePaint);
            } else {
                float r = 7.8f * d;
                float gcx = cx - 2.1f * d;
                float gcy = emblemCy - 2.1f * d;
                fillPaint.setColor(COLOR_EMPTY_SEARCH_LENS_FILL);
                canvas.drawCircle(gcx, gcy, r, fillPaint);
                canvas.drawCircle(gcx, gcy, r, strokePaint);
                float start = r * 0.72f;
                float handleEnd = 9.2f * d;
                canvas.drawLine(gcx + start, gcy + start, cx + handleEnd, emblemCy + handleEnd, strokePaint);
            }

            float drawSpScale = scaledD > 0f ? scaledD : d;

            // 2. Headline (19sp Proxima Soft Bold, 0xF5FFFFFF, fitted to contentWidthPx)
            float headlineCenterY = (EMPTY_EMBLEM_SIZE_DP + EMPTY_EMBLEM_GAP_DP + headlineHeightDp * 0.5f) * d;
            textPaint.setTypeface(fonts.bold);
            textPaint.setColor(COLOR_EMPTY_HEADLINE);
            textPaint.setTextSize(EMPTY_HEADLINE_SP * drawSpScale);
            Paint.FontMetrics headFm = textPaint.getFontMetrics();
            float headBaseline = headlineCenterY - ((headFm.ascent + headFm.descent) * 0.5f);
            canvas.drawText(headline, cx, headBaseline, textPaint);

            // 3. Subtitle (13.5sp Proxima Soft Regular, 0x99FFFFFF, <=2 wrapped lines)
            float subtitleTopPx =
                    (EMPTY_EMBLEM_SIZE_DP + EMPTY_EMBLEM_GAP_DP + headlineHeightDp + EMPTY_HEADLINE_GAP_DP) * d;
            float lineHeightPx = subtitleLineHeightDp * d;
            textPaint.setTypeface(fonts.regular);
            textPaint.setColor(COLOR_EMPTY_SUBTITLE);
            textPaint.setTextSize(EMPTY_SUBTITLE_SP * drawSpScale);
            Paint.FontMetrics subFm = textPaint.getFontMetrics();
            float subBaselineOffset = (lineHeightPx * 0.5f) - ((subFm.ascent + subFm.descent) * 0.5f);
            for (int i = 0; i < subtitleLines.length; i++) {
                canvas.drawText(subtitleLines[i], cx, subtitleTopPx + i * lineHeightPx + subBaselineOffset, textPaint);
            }
        });
        LocketComposeBridge.emitBox(mod, composer);
    }

    private static void emitEmptyStateCta(Object composer, Object boxScope, float dyFromCenterDp, float widthDp,
            float heightDp, float radiusDp, int bgColor, int textColor, float textSp, String label, Typeface typeface,
            float scaledD, Runnable onClick) {
        Object mod = LocketComposeBridge.modifierCompanion();
        Object center = LocketComposeBridge.alignmentCenter();
        if (mod == null || center == null) {
            return;
        }
        float topPad = computeCenterTopPaddingDp(dyFromCenterDp);
        float bottomPad = computeCenterBottomPaddingDp(dyFromCenterDp);
        mod = LocketComposeBridge.alignInBox(boxScope, mod, center);
        mod = LocketComposeBridge.padding(mod, 0f, topPad, 0f, bottomPad);
        mod = LocketComposeBridge.size(mod, widthDp, heightDp);
        mod = LocketComposeBridge.clipRounded(mod, radiusDp);
        mod = LocketComposeBridge.clickable(mod, label, true, onClick);
        mod = LocketComposeBridge.drawBehind(mod, (canvas, wPx, hPx, d) -> {
            DrawScratch scratch = DRAW_SCRATCH.get();
            if (bgColor != 0) {
                float r = radiusDp * d;
                scratch.fillPaint.setColor(bgColor);
                scratch.rectF.set(0f, 0f, wPx, hPx);
                canvas.drawRoundRect(scratch.rectF, r, r, scratch.fillPaint);
            }

            float drawSpScale = scaledD > 0f ? scaledD : d;
            scratch.textPaint.setTypeface(typeface);
            scratch.textPaint.setColor(textColor);
            scratch.textPaint.setTextSize(textSp * drawSpScale);
            Paint.FontMetrics fm = scratch.textPaint.getFontMetrics();
            float baselineY = (hPx * 0.5f) - ((fm.ascent + fm.descent) * 0.5f);
            canvas.drawText(label, wPx * 0.5f, baselineY, scratch.textPaint);
        });
        LocketComposeBridge.emitBox(mod, composer);
    }

    // -------------------------------------------------------------------------
    // CTA handlers
    // -------------------------------------------------------------------------

    private static void onClearFiltersTap() {
        LocketHistoryFilterDialog.clearAllFilters();
        Activity a = LocketComposeBridge.getTrackedActivity();
        if (isAlive(a)) {
            toast(a, LocketStrings.t("locket.filters_cleared"));
        }
        LocketQuickActionPill.refresh();
    }

    private static void onOpenBookmarksVaultTap() {
        Activity a = LocketComposeBridge.getTrackedActivity();
        if (!isAlive(a)) {
            return;
        }
        LocketBookmarksDialog.show(a, LocketQuickActionPill::refresh);
    }

    // -------------------------------------------------------------------------
    // Typography, draw scratch, and display metrics helpers
    // -------------------------------------------------------------------------

    private static final class DrawScratch {
        final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Path path = new Path();
        final RectF rectF = new RectF();

        DrawScratch() {
            fillPaint.setStyle(Paint.Style.FILL);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            strokePaint.setStrokeJoin(Paint.Join.ROUND);
            textPaint.setStyle(Paint.Style.FILL);
            textPaint.setTextAlign(Paint.Align.CENTER);
        }
    }

    private static final class TypefaceBundle {
        final String signature;
        final Typeface bold;
        final Typeface semiBold;
        final Typeface regular;

        TypefaceBundle(String signature, Typeface bold, Typeface semiBold, Typeface regular) {
            this.signature = signature;
            this.bold = bold;
            this.semiBold = semiBold;
            this.regular = regular;
        }
    }

    private static TypefaceBundle resolveTypefaces(Activity activity) {
        String sig;
        try {
            sig = LocketFonts.activeFontSignature();
        } catch (Throwable ignored) {
            sig = "default";
        }
        TypefaceBundle existing = cachedTypefaces;
        if (existing != null && sig.equals(existing.signature)) {
            return existing;
        }
        Context ctx = activity != null ? activity : LocketSettings.getAppContext();
        Typeface bold = Typeface.DEFAULT_BOLD;
        Typeface semiBold = Typeface.DEFAULT_BOLD;
        Typeface regular = Typeface.DEFAULT;
        if (ctx != null) {
            try {
                Typeface resolvedBold = LocketFonts.resolveUiTypeface(ctx, LocketFonts.WEIGHT_BOLD);
                if (resolvedBold != null) {
                    bold = resolvedBold;
                }
                Typeface resolvedSemi = LocketFonts.resolveUiTypeface(ctx, LocketFonts.WEIGHT_SEMIBOLD);
                if (resolvedSemi != null) {
                    semiBold = resolvedSemi;
                }
                Typeface resolvedReg = LocketFonts.resolveUiTypeface(ctx, LocketFonts.WEIGHT_REGULAR);
                if (resolvedReg != null) {
                    regular = resolvedReg;
                }
            } catch (Throwable ignored) {
            }
        }
        TypefaceBundle bundle = new TypefaceBundle(sig, bold, semiBold, regular);
        cachedTypefaces = bundle;
        return bundle;
    }

    private static float resolveDensity(Activity activity) {
        Context ctx = activity != null ? activity : LocketSettings.getAppContext();
        if (ctx != null) {
            try {
                float d = ctx.getResources().getDisplayMetrics().density;
                if (d > 0f) {
                    return d;
                }
            } catch (Throwable ignored) {
            }
        }
        return 3f;
    }

    @SuppressWarnings("deprecation")
    private static float resolveScaledDensity(Activity activity, float fallbackDensity) {
        Context ctx = activity != null ? activity : LocketSettings.getAppContext();
        if (ctx != null) {
            try {
                float sd = ctx.getResources().getDisplayMetrics().scaledDensity;
                if (sd > 0f) {
                    return sd;
                }
            } catch (Throwable ignored) {
            }
        }
        return fallbackDensity;
    }

    private static void toast(Context ctx, String msg) {
        try {
            Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show();
        } catch (RuntimeException ignored) {
        }
    }

    private static boolean isAlive(Activity a) {
        return a != null && !a.isFinishing() && !a.isDestroyed();
    }
}
