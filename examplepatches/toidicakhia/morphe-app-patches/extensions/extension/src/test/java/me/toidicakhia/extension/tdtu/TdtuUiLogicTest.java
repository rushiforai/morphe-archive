package me.toidicakhia.extension.tdtu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eNavigationRail;
import me.toidicakhia.extension.tdtu.m3e.M3ePullRefreshLayout;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;
import me.toidicakhia.extension.tdtu.m3e.screens.M3eScheduleScreen;
import me.toidicakhia.extension.tdtu.m3e.screens.M3eScreenKit;
import me.toidicakhia.extension.tdtu.ui.TdtuExtraDialog;

class TdtuUiLogicTest {

    @BeforeEach
    void setUp() {
        TdtuRuntimeConfig.resetDefaults();
    }

    @AfterEach
    void tearDown() {
        TdtuRuntimeConfig.resetDefaults();
    }

    @Test
    void sanitizeArticleHtmlStripsSlashSeparatedAttrsAndNamedEntities() {
        String dirty = "<img/onerror=alert(1) src=\"https://tdtu.edu.vn/ok.png\">"
                + "<a/href=\"javascript:alert(1)\">slash-js</a>"
                + "<p/style=\"position:fixed;color:red\">styled</p>"
                + "<a href=\"javascript&colon;alert(1)\">colon</a>"
                + "<a href=\"java&tab;script&colon;alert(1)\">tab</a>"
                + "<a href=\"java&newline;script&colon;alert(1)\">nl</a>"
                + "<a href=\"javascript&amp;colon;alert(1)\">double-amp</a>"
                + "<a href=\"javascript&AMP;COLON;alert(1)\">upper</a>"
                + "<a href=\"https://tdtu.edu.vn/ok\">ok</a>"
                + "<a href=\"https://tdtu.edu.vn/item?data=1\">ok2</a>";
        String clean = M3eScreenKit.sanitizeArticleHtml(dirty);
        String lower = clean.toLowerCase();
        assertFalse(lower.contains("onerror"));
        assertFalse(lower.contains("javascript"));
        assertFalse(lower.contains("position:fixed"));
        assertFalse(lower.contains("position: fixed"));
        assertTrue(lower.contains("color:red"));
        assertTrue(clean.contains("https://tdtu.edu.vn/ok.png"));
        assertTrue(clean.contains("https://tdtu.edu.vn/ok"));
        assertTrue(clean.contains("https://tdtu.edu.vn/item?data=1"));
    }

    @Test
    void sanitizeArticleHtmlNeutralizesEncodedCssAndNonAllowlistedUris() {
        String dirty = "<div style=\"position&#58;fixed;top:0;color:blue\">enc</div>"
                + "<div style=\"position:/*comment*/fixed;color:green\">cmt</div>"
                + "<div style=\"background:url(/*c*/javascript:alert(1))\">bg</div>"
                + "<img srcset=\"javascript:alert(1)\" src=\"https://tdtu.edu.vn/a.png\">"
                + "<a ping=\"javascript:alert(1)\" href=\"https://tdtu.edu.vn/page\">link</a>"
                + "<a href=\"customscheme://payload\">custom</a>"
                + "<a href=\"vbscript:msgbox(1)\">vbs</a>"
                + "<a href=\"mailto:info@tdtu.edu.vn\">mail</a>"
                + "<a href=\"tel:+842837755035\">tel</a>"
                + "<a href=\"/relative/path\">rel</a>";
        String clean = M3eScreenKit.sanitizeArticleHtml(dirty);
        String lower = clean.toLowerCase();
        assertFalse(lower.contains("position&#58;fixed"));
        assertFalse(lower.contains("position:fixed"));
        assertFalse(lower.contains("position: fixed"));
        assertFalse(lower.contains("position:/*comment*/fixed"));
        assertFalse(lower.contains("javascript"));
        assertFalse(lower.contains("vbscript"));
        assertFalse(lower.contains("customscheme://"));
        assertFalse(lower.contains("srcset="));
        assertFalse(lower.contains("ping="));
        assertTrue(clean.contains("https://tdtu.edu.vn/a.png"));
        assertTrue(clean.contains("https://tdtu.edu.vn/page"));
        assertTrue(clean.contains("mailto:info@tdtu.edu.vn"));
        assertTrue(clean.contains("tel:+842837755035"));
        assertTrue(clean.contains("https://tdtu.edu.vn/relative/path") || clean.contains("/relative/path"));
    }

    @Test
    void sanitizeArticleHtmlStripsQuoteAdjacentAttrsAndDeeplyNestedDangerousTags() {
        String dirty = "<img src=\"x\"onerror=\"alert(1)\">"
                + "<img src='x'onerror='alert(1)'>"
                + "<img src=\"x\"onerror=\"alert(1)\"onclick=\"alert(2)\">"
                + "<a title=\"x\"href=\"javascript:alert(1)\">bad</a>"
                + "<a title='x'href='javascript:alert(1)'>bad2</a>"
                + "<div title=\"x\"style=\"position:fixed\">fixed</div>"
                + "<div title=\"x\"style=\"position:fixed;color:red\">mixed</div>"
                + "<a href=\"https://tdtu.edu.vn\" title=\"ok\">safe-link</a>"
                + "<img src=\"https://x/a.png\" alt=\"photo\">";
        String clean = M3eScreenKit.sanitizeArticleHtml(dirty);
        String lower = clean.toLowerCase();
        assertFalse(lower.contains("onerror"));
        assertFalse(lower.contains("onclick"));
        assertFalse(lower.contains("javascript:"));
        assertFalse(lower.contains("position:fixed"));
        assertFalse(lower.contains("position: fixed"));
        assertTrue(clean.contains("<img src=\"x\">"));
        assertTrue(clean.contains("<img src='x'>"));
        assertTrue(clean.contains("<a title=\"x\">bad</a>"));
        assertTrue(clean.contains("<a title='x'>bad2</a>"));
        assertTrue(clean.contains("<div title=\"x\"style=\"\">fixed</div>"));
        assertTrue(clean.contains("<div title=\"x\"style=\"color:red\">mixed</div>"));
        assertTrue(clean.contains("<a href=\"https://tdtu.edu.vn\" title=\"ok\">safe-link</a>"));
        assertTrue(clean.contains("<img src=\"https://x/a.png\" alt=\"photo\">"));

        // Nested dangerous paired tags deeper than the previous 4-pass limit.
        String nested = "<script>alert(1)</script>";
        for (int i = 0; i < 10; i++) {
            nested = "<scr" + nested + "ipt>alert(1)</script>";
        }
        String nestedClean = M3eScreenKit.sanitizeArticleHtml("<p>safe</p>" + nested);
        String nestedLower = nestedClean.toLowerCase();
        assertFalse(nestedLower.contains("script"));
        assertFalse(nestedLower.contains("alert(1)"));
        assertTrue(nestedClean.contains("<p>safe</p>"));
    }

    @Test
    void openHttpUrlRejectsNullEmptyUnsafeSchemesAndUserInfo() {
        assertFalse(M3eScreenKit.openHttpUrl(null, "https://tdtu.edu.vn"));
        assertFalse(M3eScreenKit.openHttpUrl(null, null));
        assertFalse(M3eScreenKit.openHttpUrl(null, ""));
        assertFalse(M3eScreenKit.openHttpUrl(null, "javascript:alert(1)"));
        assertFalse(M3eScreenKit.openHttpUrl(null, "file:///etc/passwd"));
        assertFalse(M3eScreenKit.openHttpUrl(null, "data:text/html,<script>alert(1)</script>"));
        assertFalse(M3eScreenKit.openHttpUrl(null, "intent://scan/#Intent;end"));
        assertFalse(M3eScreenKit.isSafeHttpUrl(null));
        assertFalse(M3eScreenKit.isSafeHttpUrl(""));
        assertFalse(M3eScreenKit.isSafeHttpUrl("javascript:alert(1)"));
        assertFalse(M3eScreenKit.isSafeHttpUrl("file:///etc/passwd"));
        assertFalse(M3eScreenKit.isSafeHttpUrl("data:text/html,hi"));
        assertFalse(M3eScreenKit.isSafeHttpUrl("intent://foo"));
        assertFalse(M3eScreenKit.isSafeHttpUrl("https://student.tdtu.edu.vn@evil.com/"));
        assertFalse(M3eScreenKit.isSafeHttpUrl("http://user:pass@tdtu.edu.vn/"));
        assertTrue(M3eScreenKit.isSafeHttpUrl("https://tdtu.edu.vn/news"));
        assertTrue(M3eScreenKit.isSafeHttpUrl("http://tdtu.edu.vn/news"));
    }

    @Test
    void trackedPatchesSummaryCountsOnlyTheSixExtensionBackedBits() {
        assertEquals("0 of 6 runtime patches active", TdtuExtraDialog.formatTrackedPatchesSummary(0, false));
        assertEquals(Collections.emptyList(), TdtuExtraDialog.listTrackedPatches(0, false));

        int allSixBits = TdtuRuntimeConfig.BIT_KEEP_SCREEN_ON
                | TdtuRuntimeConfig.BIT_DISABLE_UPDATES
                | TdtuRuntimeConfig.BIT_NOTIFICATION_FIX
                | TdtuRuntimeConfig.BIT_SETTINGS_MENU
                | TdtuRuntimeConfig.BIT_M3E_UI
                | TdtuRuntimeConfig.BIT_WIDGETS;

        assertEquals("6 of 6 runtime patches active", TdtuExtraDialog.formatTrackedPatchesSummary(allSixBits, false));
        List<String> allLabels = TdtuExtraDialog.listTrackedPatches(allSixBits, false);
        assertEquals(6, allLabels.size());
        assertEquals(Arrays.asList(
                "Keep screen awake",
                "Disable in-app update prompts",
                "Fix notification channels",
                "Patches settings menu",
                "Material 3 Expressive UI",
                "Home screen schedule widgets"
        ), allLabels);

        // Untracked manifest/build-only bits must never inflate the 6-of-6 count
        int untrackedBits = (1 << 3) | (1 << 8) | (1 << 9) | (1 << 12) | (1 << 13);
        assertEquals("0 of 6 runtime patches active", TdtuExtraDialog.formatTrackedPatchesSummary(untrackedBits, false));
        assertEquals("6 of 6 runtime patches active",
                TdtuExtraDialog.formatTrackedPatchesSummary(allSixBits | untrackedBits, false));

        int partialMask = TdtuRuntimeConfig.BIT_DISABLE_UPDATES
                | TdtuRuntimeConfig.BIT_NOTIFICATION_FIX
                | TdtuRuntimeConfig.BIT_SETTINGS_MENU
                | TdtuRuntimeConfig.BIT_M3E_UI;
        assertEquals("4 of 6 runtime patches active", TdtuExtraDialog.formatTrackedPatchesSummary(partialMask, false));
        assertEquals(Arrays.asList(
                "Disable in-app update prompts",
                "Fix notification channels",
                "Patches settings menu",
                "Material 3 Expressive UI"
        ), TdtuExtraDialog.listTrackedPatches(partialMask, false));
    }

    @Test
    void noticesAndNewsStringsAreSymmetricNonEmptyAndEmojiFree() {
        String[] keys = {
                "notices_tab_all",
                "notices_tab_news",
                "notices_topic_all",
                "notices_topic_latest",
                "notices_load_more",
                "notices_empty_all",
                "news_title",
                "news_featured_badge",
                "news_load_more",
                "news_empty",
                "news_toggle_title",
                "news_toggle_sub",
        };
        String previousLang = TdtuM3eStrings.getLanguage();
        try {
            for (String key : keys) {
                TdtuM3eStrings.setLanguage(TdtuM3eStrings.LANG_VI);
                String vi = TdtuM3eStrings.get(key);
                TdtuM3eStrings.setLanguage(TdtuM3eStrings.LANG_EN);
                String en = TdtuM3eStrings.get(key);
                assertFalse(vi.trim().isEmpty(), "Missing VI string for " + key);
                assertFalse(en.trim().isEmpty(), "Missing EN string for " + key);
                assertFalse(containsEmoji(vi), "Unexpected emoji in VI string for " + key);
                assertFalse(containsEmoji(en), "Unexpected emoji in EN string for " + key);
            }
        } finally {
            TdtuM3eStrings.setLanguage(previousLang);
        }
    }

    @Test
    void wavyProgressAnimatesDeterminateAndIndeterminateWavesWhenVisible() {
        assertTrue(M3eComponents.WavyProgressView.shouldAnimateWave(false, 0.85f, true, true, true, true));
        assertTrue(M3eComponents.WavyProgressView.shouldAnimateWave(true, 0f, true, true, true, true));

        assertFalse(M3eComponents.WavyProgressView.shouldAnimateWave(false, 0f, true, true, true, true));
        assertFalse(M3eComponents.WavyProgressView.shouldAnimateWave(false, 0.005f, true, true, true, true));

        assertFalse(M3eComponents.WavyProgressView.shouldAnimateWave(false, 0.85f, true, true, true, false));
        assertFalse(M3eComponents.WavyProgressView.shouldAnimateWave(false, 0.85f, false, true, true, true));
        assertFalse(M3eComponents.WavyProgressView.shouldAnimateWave(false, 0.85f, true, false, true, true));
        assertFalse(M3eComponents.WavyProgressView.shouldAnimateWave(false, 0.85f, true, true, false, true));
        assertFalse(M3eComponents.WavyProgressView.shouldAnimateWave(true, 0f, true, true, true, false));
        assertFalse(M3eComponents.WavyProgressView.shouldAnimateWave(true, 0f, false, true, true, true));
        assertFalse(M3eComponents.WavyProgressView.shouldAnimateWave(true, 0f, true, false, true, true));
        assertFalse(M3eComponents.WavyProgressView.shouldAnimateWave(true, 0f, true, true, false, true));
    }

    @Test
    void expressivePullRefreshMathIsMonotonicBoundedAndThresholdAccurate() {
        float max = 300f;
        assertEquals(0f, M3ePullRefreshLayout.computeDampedPull(0f, max), 1e-6f);
        assertEquals(0f, M3ePullRefreshLayout.computeDampedPull(-40f, max), 1e-6f);

        float p50 = M3ePullRefreshLayout.computeDampedPull(50f, max);
        float p150 = M3ePullRefreshLayout.computeDampedPull(150f, max);
        float p400 = M3ePullRefreshLayout.computeDampedPull(400f, max);
        float p1200 = M3ePullRefreshLayout.computeDampedPull(1200f, max);
        float p10000 = M3ePullRefreshLayout.computeDampedPull(10000f, max);

        assertTrue(p50 > 0f);
        assertTrue(p50 < p150);
        assertTrue(p150 < p400);
        assertTrue(p400 < p1200);
        assertTrue(p1200 < max);
        assertTrue(p10000 < max);

        assertEquals(0f, M3ePullRefreshLayout.computePullProgress(0f, 200f), 1e-6f);
        assertEquals(1.0f, M3ePullRefreshLayout.computePullProgress(200f, 200f), 1e-6f);
        assertTrue(M3ePullRefreshLayout.computePullProgress(260f, 200f) > 1.0f);
        assertEquals(0f, M3ePullRefreshLayout.computePullProgress(100f, 0f), 1e-6f);
    }

    @Test
    void adaptiveLandscapeBreakpointsMatchM3eWindowSizeClasses() {
        assertFalse(M3eComponents.shouldUseNavigationRail(1080, 2374, 3.0f));
        assertFalse(M3eComponents.isCompactLandscapeMetrics(1080, 2374, 3.0f));

        assertTrue(M3eComponents.shouldUseNavigationRail(2374, 1080, 3.0f));
        assertTrue(M3eComponents.isCompactLandscapeMetrics(2374, 1080, 3.0f));

        assertTrue(M3eComponents.shouldUseNavigationRail(1280, 720, 2.0f));
        assertTrue(M3eComponents.isCompactLandscapeMetrics(1280, 720, 2.0f));

        assertFalse(M3eComponents.shouldUseNavigationRail(960, 720, 2.0f));
        assertTrue(M3eComponents.isCompactLandscapeMetrics(960, 720, 2.0f));

        assertTrue(M3eComponents.shouldUseNavigationRail(2560, 1600, 2.0f));
        assertFalse(M3eComponents.isCompactLandscapeMetrics(2560, 1600, 2.0f));

        assertFalse(M3eComponents.shouldUseNavigationRail(0, 0, 0f));
        assertFalse(M3eComponents.isCompactLandscapeMetrics(0, 0, 0f));
        assertFalse(M3eComponents.shouldUseNavigationRail(2374, 1080, -3.0f));
        assertFalse(M3eComponents.isCompactLandscapeMetrics(2374, 1080, -3.0f));
    }

    @Test
    void patchesCreditsMetadataMatchesMaintainersAndUpstreamAttribution() {
        assertEquals("Akira", TdtuExtraDialog.CREDITS_MAINTAINER_NAME);
        assertEquals("@RyuuseiAkira", TdtuExtraDialog.CREDITS_MAINTAINER_HANDLE);
        assertTrue(M3eScreenKit.isSafeHttpUrl(TdtuExtraDialog.CREDITS_MAINTAINER_URL));
        assertEquals("toidicakhia", TdtuExtraDialog.CREDITS_OWNER_NAME);
        assertTrue(M3eScreenKit.isSafeHttpUrl(TdtuExtraDialog.CREDITS_OWNER_URL));
        assertEquals("dinokhoa", TdtuExtraDialog.CREDITS_COLLABORATOR_NAME);
        assertEquals("@n0td1n0kh0a", TdtuExtraDialog.CREDITS_COLLABORATOR_HANDLE);
        assertTrue(M3eScreenKit.isSafeHttpUrl(TdtuExtraDialog.CREDITS_COLLABORATOR_URL));
        assertTrue(M3eScreenKit.isSafeHttpUrl(TdtuExtraDialog.CREDITS_GITHUB_URL));
        assertTrue(TdtuExtraDialog.CREDITS_GITHUB_URL.contains("toidicakhia/morphe-app-patches"));
        assertEquals("Calendula by Jean-Luc Makiola", TdtuExtraDialog.CREDITS_CALENDULA_TITLE);
        assertEquals("https://codeberg.org/jlmakiola/calendula", TdtuExtraDialog.CREDITS_CALENDULA_URL);
        assertEquals("Copyright (C) 2026 Jean-Luc Makiola\ncodeberg.org/jlmakiola/calendula",
                TdtuExtraDialog.CREDITS_CALENDULA_DISPLAY);
        assertTrue(M3eScreenKit.isSafeHttpUrl(TdtuExtraDialog.CREDITS_CALENDULA_URL));
        assertEquals("_4k1ra1310", TdtuExtraDialog.CREDITS_DISCORD_HANDLE);

        String[] keys = {
                "credits_section",
                "credits_maintainer_role",
                "credits_owner_role",
                "credits_collaborator_role",
                "credits_github_title",
                "credits_discord_copied",
                "credits_copy_badge"
        };
        for (String key : keys) {
            String vi = TdtuM3eStrings.get(key, true);
            String en = TdtuM3eStrings.get(key, false);
            assertFalse(vi.trim().isEmpty(), "Missing VI string for " + key);
            assertFalse(en.trim().isEmpty(), "Missing EN string for " + key);
            assertFalse(vi.equals(en), "Expected distinct VI/EN strings for " + key);
        }
    }

    @Test
    void navigationRailLabelDensityAdaptsToShortLandscapeHeights() {
        assertEquals(76, M3eNavigationRail.RAIL_WIDTH_DP);
        assertTrue(M3eNavigationRail.shouldShowRailLabels(960, 3.0f));
        assertFalse(M3eNavigationRail.shouldShowRailLabels(840, 3.0f));
        assertFalse(M3eNavigationRail.shouldShowRailLabels(0, 3.0f));
    }

    @Test
    void agendaSwipeCrossesGapsToTheNearestWeekRegardlessOfServerOrder() {
        List<TdtuM3eModels.WeekData> weeks = Arrays.asList(
                new TdtuM3eModels.WeekData(3, "2027-01-04", "2027-01-10", "", "W3", "", ""),
                new TdtuM3eModels.WeekData(2, "2026-12-21", "", "", "W2", "", ""),
                new TdtuM3eModels.WeekData(1, "2026-12-07", "2026-12-13", "", "W1", "", "")
        );
        M3eScheduleScreen.DayShiftResult forward = M3eScheduleScreen.resolveShiftedTimetableDay(
                weeks, 2, "2026-12-13", 1);
        assertEquals("2026-12-21", forward.dateIso);
        assertEquals(1, forward.weekIndex);
        M3eScheduleScreen.DayShiftResult back = M3eScheduleScreen.resolveShiftedTimetableDay(
                weeks, 0, "2027-01-04", -1);
        assertEquals("2026-12-27", back.dateIso);
        assertEquals(1, back.weekIndex);
    }

    @Test
    void agendaDaySwipeResolvesTimetableDaysWeeksGapsAndBounds() {
        List<TdtuM3eModels.WeekData> weeks = Arrays.asList(
                new TdtuM3eModels.WeekData(1, "2026-12-14", "2026-12-20", "", "W1", "", ""),
                new TdtuM3eModels.WeekData(2, "2026-12-21", "2026-12-27", "", "W2", "", ""),
                // Non-contiguous gap week (skips 2026-12-28..2027-01-03)
                new TdtuM3eModels.WeekData(3, "2027-01-04", "2027-01-10", "", "W3", "", "")
        );

        M3eScheduleScreen.DayShiftResult nextDay = M3eScheduleScreen.resolveShiftedTimetableDay(weeks, 0, "2026-12-15", 1);
        assertTrue(nextDay.changed);
        assertEquals("2026-12-16", nextDay.dateIso);
        assertEquals(0, nextDay.weekIndex);

        M3eScheduleScreen.DayShiftResult crossFwd = M3eScheduleScreen.resolveShiftedTimetableDay(weeks, 0, "2026-12-20", 1);
        assertTrue(crossFwd.changed);
        assertEquals("2026-12-21", crossFwd.dateIso);
        assertEquals(1, crossFwd.weekIndex);

        M3eScheduleScreen.DayShiftResult crossBack = M3eScheduleScreen.resolveShiftedTimetableDay(weeks, 1, "2026-12-21", -1);
        assertTrue(crossBack.changed);
        assertEquals("2026-12-20", crossBack.dateIso);
        assertEquals(0, crossBack.weekIndex);

        M3eScheduleScreen.DayShiftResult gapFwd = M3eScheduleScreen.resolveShiftedTimetableDay(weeks, 1, "2026-12-27", 1);
        assertTrue(gapFwd.changed);
        assertEquals("2027-01-04", gapFwd.dateIso);
        assertEquals(2, gapFwd.weekIndex);

        M3eScheduleScreen.DayShiftResult gapBack = M3eScheduleScreen.resolveShiftedTimetableDay(weeks, 2, "2027-01-04", -1);
        assertTrue(gapBack.changed);
        assertEquals("2026-12-27", gapBack.dateIso);
        assertEquals(1, gapBack.weekIndex);

        M3eScheduleScreen.DayShiftResult atStart = M3eScheduleScreen.resolveShiftedTimetableDay(weeks, 0, "2026-12-14", -1);
        assertFalse(atStart.changed);
        assertEquals("2026-12-14", atStart.dateIso);
        assertEquals(0, atStart.weekIndex);

        M3eScheduleScreen.DayShiftResult atEnd = M3eScheduleScreen.resolveShiftedTimetableDay(weeks, 2, "2027-01-10", 1);
        assertFalse(atEnd.changed);
        assertEquals("2027-01-10", atEnd.dateIso);
        assertEquals(2, atEnd.weekIndex);

        M3eScheduleScreen.DayShiftResult unbounded = M3eScheduleScreen.resolveShiftedTimetableDay(
                Collections.emptyList(), -1, "2026-12-20", 1);
        assertTrue(unbounded.changed);
        assertEquals("2026-12-21", unbounded.dateIso);
        assertEquals(-1, unbounded.weekIndex);
    }

    @Test
    void agendaExamDaySwipeRespectsExamWeekBounds() {
        assertEquals("2026-12-21", M3eScheduleScreen.resolveShiftedExamDay("2026-12-20", "2026-12-14", "2026-12-21", 1));
        assertEquals("2026-12-20", M3eScheduleScreen.resolveShiftedExamDay("2026-12-21", "2026-12-14", "2026-12-21", -1));
        assertNull(M3eScheduleScreen.resolveShiftedExamDay("2026-12-14", "2026-12-14", "2026-12-21", -1));
        assertNull(M3eScheduleScreen.resolveShiftedExamDay("2026-12-27", "2026-12-14", "2026-12-21", 1));
        assertNull(M3eScheduleScreen.resolveShiftedExamDay("2026-12-20", "2026-12-14", "2026-12-21", 0));
    }

    @Test
    void agendaHorizontalSwipeDirectionCommitsDistanceOrAlignedFlingOnly() {
        assertEquals(1, M3eScheduleScreen.resolveHorizontalSwipeDirection(-180f, 0f, 150f, 900f, 24f));
        assertEquals(-1, M3eScheduleScreen.resolveHorizontalSwipeDirection(180f, 0f, 150f, 900f, 24f));
        assertEquals(0, M3eScheduleScreen.resolveHorizontalSwipeDirection(-60f, -200f, 150f, 900f, 24f));
        assertEquals(1, M3eScheduleScreen.resolveHorizontalSwipeDirection(-40f, -1200f, 150f, 900f, 24f));
        assertEquals(-1, M3eScheduleScreen.resolveHorizontalSwipeDirection(40f, 1200f, 150f, 900f, 24f));
        assertEquals(0, M3eScheduleScreen.resolveHorizontalSwipeDirection(40f, -1200f, 150f, 900f, 24f));
        assertEquals(0, M3eScheduleScreen.resolveHorizontalSwipeDirection(-10f, -1200f, 150f, 900f, 24f));
    }

    @Test
    void tabBarRedundantSelectionSkipsAnimatedAndInFlightReentries() {
        assertTrue(M3eComponents.shouldSkipRedundantSelection(2, 2, true, false));
        assertTrue(M3eComponents.shouldSkipRedundantSelection(2, 2, true, true));
        assertTrue(M3eComponents.shouldSkipRedundantSelection(2, 2, false, true));
        assertFalse(M3eComponents.shouldSkipRedundantSelection(2, 2, false, false));
        assertFalse(M3eComponents.shouldSkipRedundantSelection(0, 2, true, true));
        assertFalse(M3eComponents.shouldSkipRedundantSelection(0, 2, false, false));
    }

    @Test
    void liquidPillSpanEndpointsSymmetryStretchAndBoundsHold() {
        android.animation.TimeInterpolator spring = M3eMotion.expressiveSpatial();

        float[] atStart = M3eComponents.computeLiquidPillSpan(
                10f, 110f, 210f, 310f, 0f,
                spring.getInterpolation(M3eComponents.computeLiquidLeadInput(0f)),
                spring.getInterpolation(M3eComponents.computeLiquidTrailInput(0f)),
                48f, 0f, 400f);
        assertEquals(10f, atStart[0], 1e-3f);
        assertEquals(110f, atStart[1], 1e-3f);
        assertEquals(0f, atStart[2], 1e-5f);

        float[] atEnd = M3eComponents.computeLiquidPillSpan(
                10f, 110f, 210f, 310f, 1f,
                spring.getInterpolation(M3eComponents.computeLiquidLeadInput(1f)),
                spring.getInterpolation(M3eComponents.computeLiquidTrailInput(1f)),
                48f, 0f, 400f);
        assertEquals(210f, atEnd[0], 1e-3f);
        assertEquals(310f, atEnd[1], 1e-3f);
        assertEquals(0f, atEnd[2], 1e-5f);

        float tMid = 0.42f;
        float leadMid = spring.getInterpolation(M3eComponents.computeLiquidLeadInput(tMid));
        float trailMid = spring.getInterpolation(M3eComponents.computeLiquidTrailInput(tMid));
        float[] fwdMid = M3eComponents.computeLiquidPillSpan(
                50f, 150f, 250f, 350f, tMid, leadMid, trailMid, 48f, 0f, 400f);
        assertTrue((fwdMid[1] - fwdMid[0]) > 110f, "Expected liquid stretch mid-flight forward");
        assertTrue(fwdMid[2] > 0.05f && fwdMid[2] <= 0.11f);

        float[] revMid = M3eComponents.computeLiquidPillSpan(
                250f, 350f, 50f, 150f, tMid, leadMid, trailMid, 48f, 0f, 400f);
        assertEquals(fwdMid[1] - fwdMid[0], revMid[1] - revMid[0], 0.5f);
        assertEquals(fwdMid[2], revMid[2], 1e-5f);

        float[] clamped = M3eComponents.computeLiquidPillSpan(
                20f, 100f, 320f, 396f, 0.75f, 1.25f, 0.90f, 48f, 4f, 396f);
        assertTrue(clamped[0] >= 4f && clamped[1] <= 396f);
        assertTrue((clamped[1] - clamped[0]) >= 48f);
    }

    private static boolean containsEmoji(String s) {
        for (int i = 0; i < s.length(); ) {
            int cp = s.codePointAt(i);
            i += Character.charCount(cp);
            if ((cp >= 0x1F300 && cp <= 0x1FAFF)
                    || (cp >= 0x2600 && cp <= 0x27BF)
                    || (cp >= 0xFE00 && cp <= 0xFE0F)) {
                return true;
            }
        }
        return false;
    }
}
