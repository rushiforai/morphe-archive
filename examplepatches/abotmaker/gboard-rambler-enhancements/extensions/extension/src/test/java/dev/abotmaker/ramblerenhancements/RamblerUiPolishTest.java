package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;
import org.robolectric.shadows.ShadowAlertDialog;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerUiPolishTest {
    private final Map<Field, Boolean> savedFeatures = new LinkedHashMap<Field, Boolean>();

    @Before
    public void setUp() throws Exception {
        RamblerWaveformPreviewView.disableAutoTickForTesting = true;
        RamblerLivePreviewMockupView.disableAutoTickForTesting = true;
        for (Field field : RamblerDynamicConfig.class.getFields()) {
            if (field.getName().startsWith("FEATURE_") && field.getType() == boolean.class) {
                savedFeatures.put(field, field.getBoolean(null));
                field.setBoolean(null, true);
            }
        }
    }

    @After
    public void tearDown() throws Exception {
        for (Map.Entry<Field, Boolean> entry : savedFeatures.entrySet()) {
            entry.getKey().setBoolean(null, entry.getValue());
        }
        Context app = RuntimeEnvironment.getApplication();
        RamblerAppIconCache.clearForTesting();
        RamblerWritingToolsByokClient.setTransportForTesting(null);
        RamblerWritingToolsByokClient.setConfigOverrideForTesting(null);
        RamblerWaveformRuntime.clearForTesting();
        RamblerFlagRuntime.clearForTesting();
        RamblerCustomInstructionRules.clearForTesting();
        RamblerTextPipeline.clearForTesting();
        RamblerDictationStats.clearForTesting();
        RamblerEnhancementsSettings.writeUiLanguage(app, RamblerEnhancementsSettings.UI_LANGUAGE_SYSTEM);
        RamblerEnhancementsSettings.writeUiAccentColor(app, RamblerEnhancementsSettings.UI_ACCENT_SYSTEM);
    }

    private static ActivityController<RamblerEnhancementsActivity> openSection(String section) {
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), RamblerEnhancementsActivity.class);
        if (section != null) {
            intent.putExtra(RamblerEnhancementsActivity.EXTRA_SECTION, section);
        }
        return Robolectric.buildActivity(RamblerEnhancementsActivity.class, intent).setup();
    }

    @Test
    public void m3DialogSwitchRowAndOutlinedInputWorkCleanly() {
        Context ctx = RuntimeEnvironment.getApplication();
        EditText input = new EditText(ctx);
        RamblerUiKit.styleInput(ctx, input);
        assertNotNull("Outlined input should have rounded background", input.getBackground());

        boolean[] callbackValue = {false};
        RamblerUiKit.DialogSwitchRow row = RamblerUiKit.createDialogSwitchRow(
                ctx, "Enable option", false, checked -> callbackValue[0] = checked);
        assertFalse(row.isChecked());
        row.view.performClick();
        assertTrue(row.isChecked());
        assertTrue(callbackValue[0]);
    }

    @Test
    public void appIconCacheBindsCachedIconsAndBuildsIconStripWithOverflowBadge() {
        Context ctx = RuntimeEnvironment.getApplication();
        ColorDrawable fakeIcon = new ColorDrawable(Color.BLUE);
        RamblerAppIconCache.putIconForTesting("com.example.mail", fakeIcon);

        ImageView iconView = RamblerAppIconCache.createIconView(ctx, "com.example.mail", "Mail", 24);
        assertEquals(fakeIcon, iconView.getDrawable());

        List<String> pkgs = Arrays.asList("com.a", "com.b", "com.c", "com.d", "com.e");
        LinearLayout strip = RamblerAppIconCache.createIconStrip(ctx, pkgs, null, 3, 20);
        assertNotNull(strip);
        // 3 icons + 1 "+2" overflow badge
        assertEquals(4, strip.getChildCount());
        assertEquals("+2", ((TextView) strip.getChildAt(3)).getText().toString());
    }

    @Test
    public void livePreviewMockupUpdatesInPlaceAndSubpageSandboxToggles() {
        Context app = RuntimeEnvironment.getApplication();
        RamblerEnhancementsSettings.writeLivePreviewEnabled(app, true);
        RamblerEnhancementsSettings.writeLivePreviewStyle(
                app, RamblerEnhancementsSettings.LIVE_PREVIEW_STYLE_PILL);
        RamblerEnhancementsSettings.writeLivePreviewCompact(app, false);

        ActivityController<RamblerEnhancementsActivity> ctrl =
                openSection(RamblerEnhancementsActivity.SECTION_LIVE_PREVIEW);
        RamblerEnhancementsActivity act = ctrl.get();

        RamblerLivePreviewMockupView mockup =
                act.getContentContainerForTesting().findViewWithTag("live_preview_mockup_view");
        assertNotNull("Live preview page should render interactive mockup", mockup);
        assertFalse(mockup.isDockedMode());
        assertFalse(mockup.isCompactOneLine());

        // Tap "Docked bar" chip and verify mockup updates in place
        ViewGroup styleChips =
                act.getContentContainerForTesting().findViewWithTag("live_preview_style_chips");
        assertNotNull(styleChips);
        styleChips.getChildAt(1).performClick();
        assertTrue("Mockup should switch to docked mode in place", mockup.isDockedMode());

        // Tap "Compact (1 line)" chip and verify mockup updates in place
        ViewGroup lineChips =
                act.getContentContainerForTesting().findViewWithTag("live_preview_lines_chips");
        assertNotNull(lineChips);
        lineChips.getChildAt(1).performClick();
        assertTrue("Mockup should switch to 1-line mode in place", mockup.isCompactOneLine());

        // Quick top-bar "Try" sandbox drawer toggles cleanly on Live Preview subpage
        View root = act.getWindow().getDecorView();
        View tryBtn = root.findViewWithTag("topbar_try_sandbox_btn");
        View drawer = root.findViewWithTag("subpage_sandbox_drawer");
        assertNotNull(tryBtn);
        assertNotNull(drawer);
        assertEquals(View.GONE, drawer.getVisibility());
        tryBtn.performClick();
        assertEquals(View.VISIBLE, drawer.getVisibility());
        tryBtn.performClick();
        assertEquals(View.GONE, drawer.getVisibility());

        ctrl.pause().stop().destroy();
    }

    @Test
    public void spacebarGestureGuideUpdatesWithTogglesAndMode() {
        Context app = RuntimeEnvironment.getApplication();
        RamblerEnhancementsSettings.writeSpacebarLongPressRamblerEnabled(app, true);
        RamblerEnhancementsSettings.writeSpacebarGesturesEnabled(app, true);
        RamblerEnhancementsSettings.writeSpacebarLongPressMode(
                app, RamblerEnhancementsSettings.SPACEBAR_MODE_HYBRID);

        ActivityController<RamblerEnhancementsActivity> ctrl =
                openSection(RamblerEnhancementsActivity.SECTION_BEHAVIOR);
        RamblerEnhancementsActivity act = ctrl.get();

        RamblerSpacebarGestureGuideView guide =
                act.getContentContainerForTesting().findViewWithTag("spacebar_gesture_guide");
        assertNotNull(guide);
        assertEquals(View.VISIBLE, guide.getVisibility());

        // Switching to Hold mode updates the guide caption in place
        ViewGroup modeChips =
                act.getContentContainerForTesting().findViewWithTag("spacebar_mode_chips");
        assertNotNull(modeChips);
        modeChips.getChildAt(1).performClick();
        TextView caption = guide.findViewWithTag("spacebar_gesture_guide_caption");
        assertEquals(
                RamblerText.get(app, R.string.rambler_beh_gesture_mode_hold),
                caption.getText().toString());

        // Turning off spacebar gestures hides the guide in place
        View gesturesRow = act.findRegisteredRowForTesting("spacebar_gestures");
        assertNotNull(gesturesRow);
        gesturesRow.performClick();
        assertEquals(View.GONE, guide.getVisibility());

        ctrl.pause().stop().destroy();
    }

    @Test
    public void waveformThemeToggleSwitchesPreviewToAmoledAndLight() {
        ActivityController<RamblerEnhancementsActivity> ctrl =
                openSection(RamblerEnhancementsActivity.SECTION_WAVEFORM);
        RamblerEnhancementsActivity act = ctrl.get();

        RamblerWaveformPreviewView preview =
                act.getContentContainerForTesting().findViewWithTag("waveform_live_preview");
        ViewGroup themeToggle =
                act.getContentContainerForTesting().findViewWithTag("waveform_preview_theme_toggle");
        assertNotNull(preview);
        assertNotNull(themeToggle);

        // Index 1 = AMOLED, Index 2 = Light
        themeToggle.getChildAt(1).performClick();
        assertEquals(RamblerWaveformPreviewView.PREVIEW_THEME_AMOLED, preview.getPreviewTheme());
        themeToggle.getChildAt(2).performClick();
        assertEquals(RamblerWaveformPreviewView.PREVIEW_THEME_LIGHT, preview.getPreviewTheme());

        // Top-bar sandbox action is present on Waveform subpage
        assertNotNull(act.getWindow().getDecorView().findViewWithTag("topbar_try_sandbox_btn"));

        ctrl.pause().stop().destroy();
    }

    @Test
    public void savedPromptCardUsesCompactActionsAndEditorSupportsInDialogTest() throws Exception {
        Context app = RuntimeEnvironment.getApplication();
        RamblerWritingToolsByokClient.writeConfig(app, new RamblerWritingToolsByokClient.Config(
                true,
                RamblerWritingToolsByokClient.PROVIDER_OPENAI,
                "gsk_test_key_1234",
                RamblerWritingToolsByokClient.GROQ_BASE_URL,
                RamblerWritingToolsByokClient.GROQ_DEFAULT_MODEL));
        RamblerWritingToolsByokClient.setTransportForTesting((url, apiKey, provider, jsonBody) ->
                new RamblerWritingToolsByokClient.HttpResponse(
                        200,
                        "{\"choices\":[{\"message\":{\"content\":\"Can we move our meeting to Thursday afternoon?\"}}]}"));

        RamblerWritingToolsPrompts.SavedPrompt saved = RamblerWritingToolsPrompts.upsertPrompt(
                app, null, "Polish", "Fix grammar and capitalize properly.", true, "");
        assertNotNull(saved);

        ActivityController<RamblerEnhancementsActivity> ctrl =
                openSection(RamblerEnhancementsActivity.SECTION_WRITING_TOOLS);
        RamblerEnhancementsActivity act = ctrl.get();

        // Compact pin star + edit icon button exist on the saved prompt card
        View pinBtn = act.getContentContainerForTesting().findViewWithTag("pin_prompt_" + saved.id);
        View editBtn = act.getContentContainerForTesting().findViewWithTag("edit_prompt_" + saved.id);
        assertNotNull(pinBtn);
        assertNotNull(editBtn);

        // Open editor and click "Test"
        editBtn.performClick();
        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
        assertNotNull(dialog);
        View dialogView = Shadows.shadowOf(dialog).getView();
        View testBtn = dialogView.findViewWithTag("prompt_test_btn");
        TextView outputView = dialogView.findViewWithTag("prompt_test_output");
        assertNotNull(testBtn);
        assertNotNull(outputView);
        assertEquals(View.GONE, outputView.getVisibility());

        testBtn.performClick();
        // Wait briefly for daemon test thread to post back to main looper
        long deadline = System.currentTimeMillis() + 3000L;
        while (outputView.getVisibility() != View.VISIBLE && System.currentTimeMillis() < deadline) {
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            Thread.sleep(20L);
        }
        assertEquals(View.VISIBLE, outputView.getVisibility());
        assertEquals(
                "Can we move our meeting to Thursday afternoon?",
                outputView.getText().toString());

        ctrl.pause().stop().destroy();
    }

    @Test
    public void historyGroupsByDateAndFiltersByAppChip() {
        Context app = RuntimeEnvironment.getApplication();
        long now = System.currentTimeMillis();
        long yesterday = now - 24L * 60L * 60L * 1000L;
        long threeDaysAgo = now - 3L * 24L * 60L * 60L * 1000L;

        RamblerTextPipeline.recordHistory(app, "com.example.chat", "Today chat note", now);
        RamblerTextPipeline.recordHistory(app, "com.example.mail", "Yesterday email draft", yesterday);
        RamblerTextPipeline.recordHistory(app, "com.example.chat", "Older chat note", threeDaysAgo);

        ActivityController<RamblerEnhancementsActivity> ctrl =
                openSection(RamblerEnhancementsActivity.SECTION_HISTORY_LIST);
        RamblerEnhancementsActivity act = ctrl.get();
        LinearLayout content = act.getContentContainerForTesting();

        // App filter bar should be visible since 2 distinct apps exist
        View filters = content.findViewWithTag("history_app_filters");
        assertNotNull(filters);
        assertEquals(View.VISIBLE, filters.getVisibility());

        // Date headers should include Today, Yesterday, Earlier
        LinearLayout listBox = content.findViewWithTag("history_list_box");
        List<String> headers = collectTaggedTexts(listBox, "history_date_header");
        assertTrue(headers.toString(), headers.contains("Today"));
        assertTrue(headers.toString(), headers.contains("Yesterday"));
        assertTrue(headers.toString(), headers.contains("Earlier"));

        // Clicking mail app chip filters down to only the mail entry
        View mailChip = filters.findViewWithTag("history_filter_app_com.example.mail");
        assertNotNull(mailChip);
        mailChip.performClick();
        List<String> filteredHeaders = collectTaggedTexts(listBox, "history_date_header");
        assertEquals(Collections.singletonList("Yesterday"), filteredHeaders);

        // Clicking All restores all 3 buckets
        View allChip = filters.findViewWithTag("history_filter_all");
        assertNotNull(allChip);
        allChip.performClick();
        assertEquals(3, collectTaggedTexts(listBox, "history_date_header").size());

        ctrl.pause().stop().destroy();
    }

    @Test
    public void statsTracksDailyWordsStreakAndRendersSevenDayChartOnFullSubpage() {
        Context app = RuntimeEnvironment.getApplication();
        final long dayMs = 24L * 60L * 60L * 1000L;
        final long baseWall = 1_767_000_000_000L; // fixed reference day
        final long[] wallRef = {baseWall - 2L * dayMs};
        final long[] elapsedRef = {10_000L};

        RamblerDictationStats.setClockForTesting(new RamblerDictationStats.Clock() {
            @Override
            public long elapsedRealtime() {
                return elapsedRef[0];
            }

            @Override
            public long currentTimeMillis() {
                return wallRef[0];
            }
        });

        // Record across 3 consecutive days: 2 days ago, yesterday, today
        RamblerDictationStats.onDictationCommitted(app, "one two three four five");
        wallRef[0] = baseWall - dayMs;
        elapsedRef[0] += 5_000L;
        RamblerDictationStats.onDictationCommitted(app, "six seven eight nine ten eleven");
        wallRef[0] = baseWall;
        elapsedRef[0] += 5_000L;
        RamblerDictationStats.onDictationCommitted(app, "twelve thirteen fourteen");

        RamblerDictationStats.StatsSnapshot snap = RamblerDictationStats.readSnapshot(app);
        assertEquals(3, snap.activeStreakDays(baseWall));
        List<RamblerDictationStats.DayBucket> week = snap.lastSevenDays(baseWall);
        assertEquals(7, week.size());
        assertEquals(5L, week.get(4).words);
        assertEquals(6L, week.get(5).words);
        assertEquals(3L, week.get(6).words);
        assertTrue(week.get(6).isToday);

        // Full Stats subpage renders the 7-day chart and streak badge; compact Hub card does not
        LinearLayout fullCard = RamblerStatsCardView.buildCard(app, false, null, null);
        assertNotNull(fullCard.findViewWithTag("stats_7day_chart"));
        TextView streak = fullCard.findViewWithTag("stats_7day_streak");
        assertNotNull(streak);
        assertEquals("3d streak", streak.getText().toString());

        LinearLayout compactCard = RamblerStatsCardView.buildCard(app, true, null, null);
        assertNull(compactCard.findViewWithTag("stats_7day_chart"));
    }

    @Test
    public void newYearsEveIsYesterdayOnNewYearsDay() {
        Context app = RuntimeEnvironment.getApplication();
        java.util.Calendar day = java.util.Calendar.getInstance();
        day.set(2026, java.util.Calendar.DECEMBER, 30, 20, 0, 0);
        RamblerTextPipeline.recordHistory(app, "com.example", "two days ago", day.getTimeInMillis());
        day.add(java.util.Calendar.DAY_OF_YEAR, 1);
        RamblerTextPipeline.recordHistory(app, "com.example", "new year's eve", day.getTimeInMillis());
        day.set(2027, java.util.Calendar.JANUARY, 1, 10, 0, 0);
        RamblerTextPipeline.recordHistory(app, "com.example", "new year", day.getTimeInMillis());
        long now = day.getTimeInMillis();
        RamblerDictationStats.setClockForTesting(new RamblerDictationStats.Clock() {
            @Override
            public long elapsedRealtime() {
                return 0L;
            }

            @Override
            public long currentTimeMillis() {
                return now;
            }
        });

        List<String> texts = new ArrayList<>();
        collectTexts(openSection(RamblerEnhancementsActivity.SECTION_HISTORY_LIST).get()
                .getContentContainerForTesting().findViewWithTag("history_list_box"), texts);
        List<String> wanted = Arrays.asList(
                RamblerText.get(app, R.string.rambler_hist_group_today), "new year",
                RamblerText.get(app, R.string.rambler_hist_group_yesterday), "new year's eve",
                RamblerText.get(app, R.string.rambler_hist_group_earlier), "two days ago");
        texts.retainAll(wanted);
        assertEquals(wanted, texts);
    }

    private static void collectTexts(View view, List<String> out) {
        if (view instanceof TextView) {
            out.add(((TextView) view).getText().toString());
        } else if (view instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) {
                collectTexts(((ViewGroup) view).getChildAt(i), out);
            }
        }
    }

    @Test
    public void optInKeyboardUxSettingsDefaultOffAndRoundTripInBackupAndDefaults() {
        Context app = RuntimeEnvironment.getApplication();
        assertFalse(RamblerEnhancementsSettings.readLivePreviewActiveBadges(app));
        assertFalse(RamblerEnhancementsSettings.readPostActionBarCountdown(app));
        assertFalse(RamblerEnhancementsSettings.readPauseTranscriptPeek(app));

        RamblerEnhancementsSettings.writeLivePreviewActiveBadges(app, true);
        RamblerEnhancementsSettings.writePostActionBarCountdown(app, true);
        RamblerEnhancementsSettings.writePauseTranscriptPeek(app, true);

        String backup = RamblerBackupManager.exportJson(app);
        assertTrue(RamblerDefaultSettings.restore(app));
        assertFalse(RamblerEnhancementsSettings.readLivePreviewActiveBadges(app));
        assertFalse(RamblerEnhancementsSettings.readPostActionBarCountdown(app));
        assertFalse(RamblerEnhancementsSettings.readPauseTranscriptPeek(app));

        RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(app, backup);
        assertTrue(res.success);
        assertTrue(RamblerEnhancementsSettings.readLivePreviewActiveBadges(app));
        assertTrue(RamblerEnhancementsSettings.readPostActionBarCountdown(app));
        assertTrue(RamblerEnhancementsSettings.readPauseTranscriptPeek(app));
    }

    @Test
    public void livePreviewActiveBadgesAreOptInAndLiveUpdateSettingsMockup() {
        Context app = RuntimeEnvironment.getApplication();
        RamblerWritingToolsByokClient.writeConfig(app, new RamblerWritingToolsByokClient.Config(
                true,
                RamblerWritingToolsByokClient.PROVIDER_OPENAI,
                "gsk_test_key_1234",
                RamblerWritingToolsByokClient.GROQ_BASE_URL,
                RamblerWritingToolsByokClient.GROQ_DEFAULT_MODEL));
        RamblerEnhancementsSettings.writeVoiceTranslateEnabled(app, true);
        RamblerEnhancementsSettings.writeVoiceTranslateDefaultLang(app, "Spanish");
        RamblerCustomInstructionRules.upsertRule(app, new RamblerCustomInstructionRules.Rule(
                "r_chat", "Casual chat", "Keep it relaxed",
                Collections.singletonList("com.example.chat"), false));

        // Default OFF -> no badges resolved
        assertNull(RamblerLivePreviewOverlay.resolveActiveBadges(app, "com.example.chat"));

        // Opt IN -> resolves both translation and per-app style rule
        RamblerEnhancementsSettings.writeLivePreviewActiveBadges(app, true);
        RamblerLivePreviewOverlay.ActiveBadges badges =
                RamblerLivePreviewOverlay.resolveActiveBadges(app, "com.example.chat");
        assertNotNull(badges);
        assertEquals("\u2192 Spanish", badges.translateLabel);
        assertEquals("Style: Casual chat", badges.ruleLabel);

        // Settings page shows inline preview + toggles mockup card in place
        RamblerEnhancementsSettings.writeLivePreviewEnabled(app, true);
        RamblerEnhancementsSettings.writeLivePreviewActiveBadges(app, false);
        ActivityController<RamblerEnhancementsActivity> ctrl =
                openSection(RamblerEnhancementsActivity.SECTION_LIVE_PREVIEW);
        RamblerEnhancementsActivity act = ctrl.get();
        RamblerLivePreviewMockupView mockup =
                act.getContentContainerForTesting().findViewWithTag("live_preview_mockup_view");
        View badgesRow = act.findRegisteredRowForTesting("live_preview_active_badges");
        assertNotNull(mockup);
        assertNotNull(badgesRow);
        assertNotNull(badgesRow.findViewWithTag("live_preview_badges_inline_preview"));
        assertFalse(mockup.isShowingActiveBadges());

        badgesRow.performClick();
        assertTrue(RamblerEnhancementsSettings.readLivePreviewActiveBadges(app));
        assertTrue(mockup.isShowingActiveBadges());

        ctrl.pause().stop().destroy();
    }

    @Test
    public void postBarCountdownAndPausePeekSettingsRenderVisualPreviewsAndFormatPeekText() {
        Context app = RuntimeEnvironment.getApplication();

        // Pause peek preview appears in Dictation settings when Pause & resume is on
        RamblerEnhancementsSettings.writePauseResumeEnabled(app, true);
        ActivityController<RamblerEnhancementsActivity> behCtrl =
                openSection(RamblerEnhancementsActivity.SECTION_BEHAVIOR);
        RamblerEnhancementsActivity beh = behCtrl.get();
        View peekRow = beh.findRegisteredRowForTesting("pause_transcript_peek");
        assertNotNull(peekRow);
        assertEquals(View.VISIBLE, peekRow.getVisibility());
        assertNotNull(peekRow.findViewWithTag("pause_peek_preview"));
        peekRow.performClick();
        assertTrue(RamblerEnhancementsSettings.readPauseTranscriptPeek(app));
        behCtrl.pause().stop().destroy();

        // Pause peek text shows tail when Live Preview is off, and word count when Live Preview is on
        String longText = "We should definitely make sure we roll out the backup option before Friday afternoon";
        RamblerEnhancementsSettings.writeLivePreviewEnabled(app, false);
        String tail = RamblerPauseButton.formatPausedPeekText(app, longText);
        assertTrue(tail, tail.startsWith("\u2026") && tail.endsWith("Friday afternoon"));

        RamblerEnhancementsSettings.writeLivePreviewEnabled(app, true);
        String countText = RamblerPauseButton.formatPausedPeekText(app, longText);
        assertEquals("14 words", countText);

        // Post-bar countdown preview appears in Post-dictation AI when Quick actions are on
        RamblerEnhancementsSettings.writePostActionChipsEnabled(app, true);
        ActivityController<RamblerEnhancementsActivity> postCtrl =
                openSection(RamblerEnhancementsActivity.SECTION_POST_AI);
        RamblerEnhancementsActivity post = postCtrl.get();
        View countdownRow = post.findRegisteredRowForTesting("post_action_bar_countdown");
        assertNotNull(countdownRow);
        assertNotNull(countdownRow.findViewWithTag("post_bar_countdown_preview"));
        countdownRow.performClick();
        assertTrue(RamblerEnhancementsSettings.readPostActionBarCountdown(app));
        postCtrl.pause().stop().destroy();

        // Dark-mode palette where selectedChipFg is dark text (#181B22) must pick bright selectedChipBg
        RamblerWidgetThemeHelper.ToolbarChipPalette darkPal =
                new RamblerWidgetThemeHelper.ToolbarChipPalette(
                        0xFF121212, 0xFF242528, 0xFF121212, 0xFF242528,
                        0xFFE8EAED, 0xFFA8C7FA, 0xFF181B22, 0x26FFFFFF, true);
        assertEquals(0xFFA8C7FA, RamblerPostDictationUndoChip.resolveCountdownColor(app, darkPal));
    }

    @Test
    public void themeAdaptationHandlesAllUserThemesAndMismatchedSystemModes() {
        Context app = RuntimeEnvironment.getApplication();

        // 1. Material You Dark: uses bright theme accent, never dark selectedChipFg
        RamblerWidgetThemeHelper.ToolbarChipPalette monetDark =
                new RamblerWidgetThemeHelper.ToolbarChipPalette(
                        0xFF14171D, 0xFF252A33, 0xFF14171D, 0xFF252A33,
                        0xFFE8EAED, 0xFFA8C7FA, 0xFF181B22, 0x26FFFFFF, true);
        int cMonetDark = RamblerPostDictationUndoChip.resolveCountdownColor(app, monetDark);
        assertEquals(0xFFA8C7FA, cMonetDark);
        assertTrue(RamblerWidgetThemeHelper.contrastRatio(cMonetDark, 0xFF14171D) >= 3.2);

        // 2. Frosted Glass Dark (translucent stackedBarBg + neutral gray fallback selectedChipBg):
        //    must skip dull neutral gray (#55595E) and choose a high-contrast light accent/fg.
        RamblerWidgetThemeHelper.ToolbarChipPalette frostedDark =
                new RamblerWidgetThemeHelper.ToolbarChipPalette(
                        0xFF141518, 0xFF2B2D31, 0x88141518, 0x66303238,
                        0xFFFFFFFF, 0xFF55595E, 0xFFFFFFFF, 0x26FFFFFF, true);
        int cFrostedDark = RamblerPostDictationUndoChip.resolveCountdownColor(app, frostedDark);
        assertTrue(cFrostedDark != 0xFF55595E);
        assertTrue(RamblerWidgetThemeHelper.contrastRatio(cFrostedDark, 0xFF121212) >= 3.2);
        assertTrue(RamblerWidgetThemeHelper.contrastRatio(cFrostedDark, 0xFF141518) >= 3.2);

        // 3. AMOLED Pure Black: crisp contrast over #000000
        RamblerWidgetThemeHelper.ToolbarChipPalette amoled =
                new RamblerWidgetThemeHelper.ToolbarChipPalette(
                        0xFF000000, 0xFF1C1C1E, 0xFF000000, 0xFF1C1C1E,
                        0xFFFFFFFF, 0xFF3A3D42, 0xFFFFFFFF, 0x26FFFFFF, true);
        int cAmoled = RamblerPostDictationUndoChip.resolveCountdownColor(app, amoled);
        assertTrue(RamblerWidgetThemeHelper.contrastRatio(cAmoled, 0xFF000000) >= 3.2);

        // 4. Material You Light: uses deep accent with strong contrast over light bar
        RamblerWidgetThemeHelper.ToolbarChipPalette monetLight =
                new RamblerWidgetThemeHelper.ToolbarChipPalette(
                        0xFFF2F4F8, 0xFFE4E7EC, 0xFFF2F4F8, 0xFFE4E7EC,
                        0xFF1F1F1F, 0xFF1A73E8, 0xFFFFFFFF, 0x26000000, false);
        int cMonetLight = RamblerPostDictationUndoChip.resolveCountdownColor(app, monetLight);
        assertEquals(0xFF1A73E8, cMonetLight);
        assertTrue(RamblerWidgetThemeHelper.contrastRatio(cMonetLight, 0xFFF2F4F8) >= 3.2);

        // 5. Frosted Glass Light (translucent stackedBarBg + neutral gray fallback selectedChipBg)
        RamblerWidgetThemeHelper.ToolbarChipPalette frostedLight =
                new RamblerWidgetThemeHelper.ToolbarChipPalette(
                        0xFFF2F4F8, 0xFFE2E6EE, 0x99F2F4F8, 0x88DCE0E8,
                        0xFF1F1F1F, 0xFFD7DCE4, 0xFF1F1F1F, 0x26000000, false);
        int cFrostedLight = RamblerPostDictationUndoChip.resolveCountdownColor(app, frostedLight);
        assertTrue(cFrostedLight != 0xFFD7DCE4);
        assertTrue(RamblerWidgetThemeHelper.contrastRatio(cFrostedLight, 0xFFF2F4F8) >= 3.2);

        // 6. Custom bold blue Gboard theme: blue accent clashes with blue bar -> falls back to white fg
        RamblerWidgetThemeHelper.ToolbarChipPalette customBlue =
                new RamblerWidgetThemeHelper.ToolbarChipPalette(
                        0xFF1A73E8, 0xFF3383EC, 0xFF1A73E8, 0xFF3383EC,
                        0xFFFFFFFF, 0xFF1A73E8, 0xFFFFFFFF, 0x26FFFFFF, false);
        int cCustomBlue = RamblerPostDictationUndoChip.resolveCountdownColor(app, customBlue);
        assertTrue(RamblerWidgetThemeHelper.contrastRatio(cCustomBlue, 0xFF1A73E8) >= 3.2);

        // 7. Live Preview badge colors strictly follow keyboard polarity (dark vs light),
        //    independent of Android system uiMode
        int[] darkBadge = RamblerLivePreviewOverlay.resolveTranslateBadgeColors(app, true);
        int[] lightBadge = RamblerLivePreviewOverlay.resolveTranslateBadgeColors(app, false);
        assertTrue(RamblerWidgetThemeHelper.relativeLuminance(darkBadge[0]) < 0.25);
        assertTrue(RamblerWidgetThemeHelper.contrastRatio(darkBadge[0], darkBadge[1]) >= 3.5);
        assertTrue(RamblerWidgetThemeHelper.relativeLuminance(lightBadge[0]) > 0.65);
        assertTrue(RamblerWidgetThemeHelper.contrastRatio(lightBadge[0], lightBadge[1]) >= 3.5);
    }

    @Test
    public void uiAccentColorSupportsPresetsCustomHexContrastBackupAndHubPicker() {
        Context app = RuntimeEnvironment.getApplication();
        assertEquals(
                RamblerEnhancementsSettings.UI_ACCENT_SYSTEM,
                RamblerEnhancementsSettings.readUiAccentColor(app));

        // Normalization accepts curated presets and 6-digit hex, rejects invalid input
        assertEquals("teal", RamblerEnhancementsSettings.normalizeUiAccentColor(" TEAL "));
        assertEquals("#4DB6AC", RamblerEnhancementsSettings.normalizeUiAccentColor("4db6ac"));
        assertEquals("#4DB6AC", RamblerEnhancementsSettings.normalizeUiAccentColor("#4db6ac"));
        assertEquals("system", RamblerEnhancementsSettings.normalizeUiAccentColor("not-a-color"));

        // Every preset + extreme custom hexes (#000000, #FFFFFF) preserve >= 4.5 contrast in dark & light
        String[] choices = {"blue", "teal", "emerald", "violet", "rose", "amber", "monochrome", "#000000", "#FFFFFF", "#4DB6AC"};
        RamblerWaveformDialogs.Palette darkBase = RamblerWaveformDialogs.staticPalette(true);
        RamblerWaveformDialogs.Palette lightBase = RamblerWaveformDialogs.staticPalette(false);
        for (String choice : choices) {
            RamblerWaveformDialogs.Palette dp = RamblerWaveformDialogs.applyUiAccentOverride(darkBase, choice);
            RamblerWaveformDialogs.Palette lp = RamblerWaveformDialogs.applyUiAccentOverride(lightBase, choice);
            assertTrue("dark contrast for " + choice,
                    RamblerWidgetThemeHelper.contrastRatio(dp.accent, dp.surface) >= 4.5);
            assertTrue("light contrast for " + choice,
                    RamblerWidgetThemeHelper.contrastRatio(lp.accent, lp.surface) >= 4.5);
            assertTrue("dark onAccent contrast for " + choice,
                    RamblerWidgetThemeHelper.contrastRatio(dp.onAccent, dp.accent) >= 4.5);
            assertTrue("light onAccent contrast for " + choice,
                    RamblerWidgetThemeHelper.contrastRatio(lp.onAccent, lp.accent) >= 4.5);
        }

        // Hub accent picker opens, applies preset and custom hex, and round-trips through backup/defaults
        ActivityController<RamblerEnhancementsActivity> ctrl = openSection(null);
        RamblerEnhancementsActivity hub = ctrl.get();
        View accentRow = hub.findRegisteredRowForTesting(RamblerSettingsCatalog.KEY_UI_ACCENT_COLOR);
        assertNotNull(accentRow);
        accentRow.performClick();

        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
        assertNotNull(dialog);
        View dialogView = Shadows.shadowOf(dialog).getView();
        ViewGroup presetChips = dialogView.findViewWithTag("ui_accent_preset_chips");
        assertNotNull(presetChips);
        // Index 2 = Teal
        presetChips.getChildAt(2).performClick();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        assertEquals(RamblerEnhancementsSettings.UI_ACCENT_TEAL,
                RamblerEnhancementsSettings.readUiAccentColor(app));

        // Backup & default restore round-trip
        String backup = RamblerBackupManager.exportJson(app);
        assertTrue(RamblerDefaultSettings.restore(app));
        assertEquals(RamblerEnhancementsSettings.UI_ACCENT_SYSTEM,
                RamblerEnhancementsSettings.readUiAccentColor(app));
        assertTrue(RamblerBackupManager.importJson(app, backup).success);
        assertEquals(RamblerEnhancementsSettings.UI_ACCENT_TEAL,
                RamblerEnhancementsSettings.readUiAccentColor(app));

        ctrl.pause().stop().destroy();
    }

    private static List<String> collectTaggedTexts(View root, String tag) {
        List<String> out = new ArrayList<String>();
        collectTaggedTextsRecursive(root, tag, out);
        return out;
    }

    private static void collectTaggedTextsRecursive(View view, String tag, List<String> out) {
        if (view == null) {
            return;
        }
        if (tag.equals(view.getTag()) && view instanceof TextView) {
            out.add(((TextView) view).getText().toString());
        }
        if (view instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) view;
            for (int i = 0; i < g.getChildCount(); i++) {
                collectTaggedTextsRecursive(g.getChildAt(i), tag, out);
            }
        }
    }
}
