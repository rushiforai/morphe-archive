package dev.electroundead.gboardvoice;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.*;

public class VoicePanelConfigTest {

    @Test
    public void defaultConfigMatchesStandardGboardLayout() {
        VoicePanelConfig cfg = VoicePanelConfig.defaultConfig();
        assertEquals(VoicePanelConfig.PRESET_STANDARD, cfg.presetId);
        assertEquals(VoicePanelConfig.HEIGHT_STANDARD, cfg.heightPreset);
        assertEquals(VoicePanelConfig.HAND_FULL, cfg.handMode);
        assertEquals(100, cfg.widthPercent);
        assertEquals(100, cfg.heightScale);
        assertEquals(0, cfg.bottomOffsetDp);
        assertFalse(cfg.isOneHand());
        assertTrue(cfg.showTopBar);
        assertTrue(cfg.showStatus);
        assertTrue(cfg.showWaveform);
        assertTrue(cfg.showTimer);
        assertTrue(cfg.showToolsRow);
        assertEquals(VoicePanelConfig.PAUSE_POS_RIGHT, cfg.pausePosition);
        assertEquals(VoicePanelConfig.PAUSE_SIZE_M, cfg.pauseSize);
        assertEquals(VoicePanelConfig.INDICATOR_CAPSULE, cfg.indicatorStyle);
        assertEquals(VoicePanelConfig.SURFACE_CARD, cfg.surfaceStyle);
        assertEquals(VoicePanelConfig.ACCENT_THEME, cfg.accentColor);
        assertEquals(
                Arrays.asList(
                        VoicePanelConfig.ACTION_SELECT,
                        VoicePanelConfig.ACTION_COPY,
                        VoicePanelConfig.ACTION_CLEAR,
                        VoicePanelConfig.ACTION_NEWLINE),
                cfg.row1);
        assertEquals(
                Arrays.asList(
                        VoicePanelConfig.ACTION_CANCEL,
                        VoicePanelConfig.ACTION_BACKSPACE_WORD,
                        VoicePanelConfig.ACTION_DONE),
                cfg.row2);
    }

    @Test
    public void presetsProduceDistinctValidLayoutsAndRealOneHandDocking() {
        VoicePanelConfig minimal = VoicePanelConfig.fromPreset(VoicePanelConfig.PRESET_MINIMAL);
        assertEquals(VoicePanelConfig.PRESET_MINIMAL, minimal.presetId);
        assertEquals(VoicePanelConfig.HEIGHT_COMPACT, minimal.heightPreset);
        assertEquals(VoicePanelConfig.HEIGHT_SCALE_COMPACT, minimal.heightScale);
        assertFalse(minimal.isOneHand());
        assertFalse(minimal.showToolsRow);
        assertFalse(minimal.showStatus);
        assertEquals(VoicePanelConfig.PAUSE_POS_CENTER, minimal.pausePosition);
        assertEquals(VoicePanelConfig.INDICATOR_AURORA, minimal.indicatorStyle);
        assertEquals(VoicePanelConfig.SURFACE_CAPSULE, minimal.surfaceStyle);
        assertFalse(minimal.row2.isEmpty());

        VoicePanelConfig editor = VoicePanelConfig.fromPreset(VoicePanelConfig.PRESET_EDITOR);
        assertEquals(VoicePanelConfig.PRESET_EDITOR, editor.presetId);
        assertEquals(VoicePanelConfig.HEIGHT_TALL, editor.heightPreset);
        assertEquals(VoicePanelConfig.HEIGHT_SCALE_TALL, editor.heightScale);
        assertEquals(VoicePanelConfig.INDICATOR_MINIMAL, editor.indicatorStyle);
        assertFalse(editor.isOneHand());
        assertTrue(editor.row1.contains(VoicePanelConfig.ACTION_PASTE));
        assertTrue(editor.row2.contains(VoicePanelConfig.ACTION_LANGUAGE));

        VoicePanelConfig oneHand = VoicePanelConfig.fromPreset(VoicePanelConfig.PRESET_ONE_HAND);
        assertEquals(VoicePanelConfig.PRESET_ONE_HAND, oneHand.presetId);
        assertTrue(oneHand.isOneHand());
        assertEquals(VoicePanelConfig.HAND_RIGHT, oneHand.handMode);
        assertEquals(VoicePanelConfig.WIDTH_ONE_HAND_DEFAULT, oneHand.widthPercent);
        assertEquals(VoicePanelConfig.PAUSE_POS_RIGHT, oneHand.pausePosition);
        assertEquals(VoicePanelConfig.PAUSE_SIZE_M, oneHand.pauseSize);
        assertEquals(VoicePanelConfig.INDICATOR_CAPSULE, oneHand.indicatorStyle);
        assertEquals(VoicePanelConfig.SURFACE_GLASS, oneHand.surfaceStyle);
        assertEquals(VoicePanelConfig.ACCENT_EMERALD, oneHand.accentColor);
    }

    @Test
    public void oneHandTransitionsAndSizingBoundsClampSafely() {
        VoicePanelConfig cfg = VoicePanelConfig.defaultConfig();

        cfg.setHandMode(VoicePanelConfig.HAND_RIGHT);
        assertTrue(cfg.isOneHand());
        assertEquals(VoicePanelConfig.HAND_RIGHT, cfg.handMode);
        assertEquals(VoicePanelConfig.WIDTH_ONE_HAND_DEFAULT, cfg.widthPercent);

        cfg.setWidthPercent(74);
        assertEquals(74, cfg.effectiveWidthPercent());
        cfg.setWidthPercent(99); // capped in one-hand mode to keep SwiftKey side rail visible
        assertEquals(VoicePanelConfig.WIDTH_ONE_HAND_MAX, cfg.effectiveWidthPercent());

        cfg.setWidthPercent(76);
        cfg.toggleHandSide();
        assertEquals(VoicePanelConfig.HAND_LEFT, cfg.handMode);
        assertEquals(76, cfg.effectiveWidthPercent());

        cfg.setHandMode(VoicePanelConfig.HAND_FULL);
        assertFalse(cfg.isOneHand());
        assertEquals(100, cfg.widthPercent);

        cfg.setHeightScale(60);
        assertEquals(VoicePanelConfig.HEIGHT_SCALE_MIN, cfg.heightScale);
        assertEquals(VoicePanelConfig.HEIGHT_COMPACT, cfg.heightPreset);

        cfg.setHeightScale(160);
        assertEquals(VoicePanelConfig.HEIGHT_SCALE_MAX, cfg.heightScale);
        assertEquals(VoicePanelConfig.HEIGHT_TALL, cfg.heightPreset);

        cfg.setHeightScale(102);
        assertEquals(102, cfg.heightScale);
        assertEquals(VoicePanelConfig.HEIGHT_STANDARD, cfg.heightPreset);

        cfg.setBottomOffsetDp(99);
        assertEquals(VoicePanelConfig.BOTTOM_OFFSET_MAX, cfg.bottomOffsetDp);
        cfg.setBottomOffsetDp(-10);
        assertEquals(0, cfg.bottomOffsetDp);
    }

    @Test
    public void jsonRoundTripAndLegacyV1MigrationPreserveAllFields() {
        VoicePanelConfig original = VoicePanelConfig.fromPreset(VoicePanelConfig.PRESET_EDITOR);
        original.setHandMode(VoicePanelConfig.HAND_LEFT);
        original.setWidthPercent(78);
        original.setHeightScale(116);
        original.setBottomOffsetDp(24);
        original.showTopBar = false;
        original.showTimer = false;
        original.pausePosition = VoicePanelConfig.PAUSE_POS_LEFT;
        original.pauseSize = VoicePanelConfig.PAUSE_SIZE_S;
        original.indicatorStyle = VoicePanelConfig.INDICATOR_BUTTON;
        original.surfaceStyle = VoicePanelConfig.SURFACE_GLASS;
        original.accentColor = VoicePanelConfig.ACCENT_VIOLET;
        original.addAction(0, VoicePanelConfig.ACTION_ONE_HAND);
        original.markCustom();

        String json = original.toJson();
        VoicePanelConfig restored = VoicePanelConfig.fromJson(json);

        assertEquals(original, restored);
        assertEquals(VoicePanelConfig.HAND_LEFT, restored.handMode);
        assertEquals(78, restored.widthPercent);
        assertEquals(116, restored.heightScale);
        assertEquals(24, restored.bottomOffsetDp);
        assertTrue(restored.row1.contains(VoicePanelConfig.ACTION_ONE_HAND));

        // Legacy v1 JSON without handMode/widthPct/heightScale migrates cleanly
        String legacyOneHand = "{\"v\":1,\"preset\":\"one_hand\",\"height\":\"tall\"}";
        VoicePanelConfig migrated = VoicePanelConfig.fromJson(legacyOneHand);
        assertEquals(VoicePanelConfig.HAND_RIGHT, migrated.handMode);
        assertEquals(VoicePanelConfig.WIDTH_ONE_HAND_DEFAULT, migrated.widthPercent);
        assertEquals(VoicePanelConfig.HEIGHT_SCALE_TALL, migrated.heightScale);
    }

    @Test
    public void malformedOrPartialJsonFallsBackCleanlyWithoutLockout() {
        assertEquals(VoicePanelConfig.defaultConfig(), VoicePanelConfig.fromJson(null));
        assertEquals(VoicePanelConfig.defaultConfig(), VoicePanelConfig.fromJson(""));
        assertEquals(VoicePanelConfig.defaultConfig(), VoicePanelConfig.fromJson("{not-json"));

        String hostile = "{"
                + "\"preset\":\"unknown_preset\","
                + "\"height\":\"giant\","
                + "\"handMode\":\"upside_down\","
                + "\"widthPct\":15,"
                + "\"heightScale\":500,"
                + "\"bottomOffsetDp\":999,"
                + "\"pausePos\":\"floating\","
                + "\"pauseSize\":\"xxl\","
                + "\"surface\":\"wood\","
                + "\"accent\":\"neon\","
                + "\"row1\":[\"copy\",\"bogus\",\"copy\",\"paste\"],"
                + "\"row2\":[\"bogus\"]"
                + "}";
        VoicePanelConfig parsed = VoicePanelConfig.fromJson(hostile);
        assertEquals(VoicePanelConfig.PRESET_CUSTOM, parsed.presetId);
        assertEquals(VoicePanelConfig.HAND_FULL, parsed.handMode);
        assertEquals(VoicePanelConfig.WIDTH_MIN, parsed.widthPercent);
        assertEquals(VoicePanelConfig.HEIGHT_SCALE_MAX, parsed.heightScale);
        assertEquals(VoicePanelConfig.BOTTOM_OFFSET_MAX, parsed.bottomOffsetDp);
        assertEquals(VoicePanelConfig.PAUSE_POS_RIGHT, parsed.pausePosition);
        assertEquals(VoicePanelConfig.PAUSE_SIZE_M, parsed.pauseSize);
        assertEquals(VoicePanelConfig.SURFACE_CARD, parsed.surfaceStyle);
        assertEquals(VoicePanelConfig.ACCENT_THEME, parsed.accentColor);
        assertEquals(Arrays.asList(VoicePanelConfig.ACTION_COPY, VoicePanelConfig.ACTION_PASTE), parsed.row1);
        assertEquals(Collections.singletonList(VoicePanelConfig.ACTION_DONE), parsed.row2);
    }

    @Test
    public void rowMutationsRespectBoundsLockoutGuardAndMarkCustom() {
        VoicePanelConfig cfg = VoicePanelConfig.defaultConfig();

        int moved = cfg.moveAction(0, 0, 1);
        assertEquals(1, moved);
        assertEquals(VoicePanelConfig.ACTION_SELECT, cfg.row1.get(1));
        assertEquals(VoicePanelConfig.PRESET_CUSTOM, cfg.presetId);
        assertEquals(1, cfg.moveAction(0, 1, 99));

        assertTrue(cfg.replaceAction(0, 0, VoicePanelConfig.ACTION_PASTE));
        assertEquals(VoicePanelConfig.ACTION_PASTE, cfg.row1.get(0));
        assertFalse(cfg.replaceAction(0, 0, VoicePanelConfig.ACTION_SELECT));

        assertFalse(cfg.addAction(0, VoicePanelConfig.ACTION_PASTE));
        assertTrue(cfg.addAction(0, VoicePanelConfig.ACTION_SEND));
        assertTrue(cfg.addAction(0, VoicePanelConfig.ACTION_LANGUAGE));
        assertEquals(6, cfg.row1.size());
        assertFalse(cfg.addAction(0, VoicePanelConfig.ACTION_SETTINGS));

        while (!cfg.row1.isEmpty()) {
            assertTrue(cfg.removeAction(0, 0));
        }
        assertTrue(cfg.row1.isEmpty());

        assertTrue(cfg.removeAction(1, 0));
        assertTrue(cfg.removeAction(1, 0));
        assertEquals(1, cfg.row2.size());
        assertFalse(cfg.removeAction(1, 0));
        assertEquals(1, cfg.row2.size());
    }

    @Test
    public void copyIsDeepAndSummaryIncludesLabels() {
        VoicePanelConfig a = VoicePanelConfig.fromPreset(VoicePanelConfig.PRESET_ONE_HAND);
        VoicePanelConfig b = a.copy();
        b.removeAction(0, 0);
        assertNotEquals(a.row1, b.row1);
        assertEquals("Одна рука · Жидкое стекло · Изумруд", a.describeSummary());
        assertEquals("\u2191 В поле", VoicePanelConfig.formatInsertTargetLabel(true));
        assertEquals("\u2193 В окно", VoicePanelConfig.formatInsertTargetLabel(false));
        assertEquals("\u2191 В поле", VoicePanelConfig.getActionMeta(VoicePanelConfig.ACTION_INSERT_TARGET).shortLabel);
        assertEquals("Перенос", VoicePanelEditorController.pickerChipText(
                VoicePanelConfig.getActionMeta(VoicePanelConfig.ACTION_NEWLINE), false));
        assertEquals("\u2713 Слово", VoicePanelEditorController.pickerChipText(
                VoicePanelConfig.getActionMeta(VoicePanelConfig.ACTION_BACKSPACE_WORD), true));
        assertEquals("Знаки . ,", VoicePanelEditorController.pickerChipText(
                VoicePanelConfig.getActionMeta(VoicePanelConfig.ACTION_PUNCTUATION), false));
    }

    @Test
    public void landscapeSplitDecisionAndAdaptiveBodyHeightWorkAcrossScreens() {
        assertFalse(VoicePanelEditorController.isLandscapeSplitDimensions(false, 393, 851));
        assertTrue(VoicePanelEditorController.isLandscapeSplitDimensions(true, 851, 393));
        assertTrue(VoicePanelEditorController.isLandscapeSplitDimensions(true, 780, 360));
        assertFalse(VoicePanelEditorController.isLandscapeSplitDimensions(false, 800, 1280));

        int landH = VoicePanelEditorController.computeBodyHeightDp(true, 393, false);
        assertTrue("Landscape editor body should stay compact enough to keep footer on screen", landH >= 112 && landH <= 184);
        int tightLandH = VoicePanelEditorController.computeBodyHeightDp(true, 320, true);
        assertEquals(146, tightLandH);

        int tallPortraitH = VoicePanelEditorController.computeBodyHeightDp(false, 851, false);
        assertEquals(226, tallPortraitH);
        int smallPortraitH = VoicePanelEditorController.computeBodyHeightDp(false, 600, false);
        assertEquals(180, smallPortraitH);

        int navBarTallPreviewH = VoicePanelEditorController.computeBodyHeightDp(false, 680, true, 48, 135);
        assertTrue("Editor body should stay compact with 48dp navbar and 135% height scale, got " + navBarTallPreviewH,
                navBarTallPreviewH >= 116 && navBarTallPreviewH <= 185);
    }

    @Test
    public void proportionalActionButtonWeightsGiveLongLabelsMoreSpace() {
        float copyW = VoicePanelConfig.computeActionButtonWeight(VoicePanelConfig.ACTION_COPY, "Копировать", true);
        float punctW = VoicePanelConfig.computeActionButtonWeight(VoicePanelConfig.ACTION_PUNCTUATION, ". ,", true);
        float doneW = VoicePanelConfig.computeActionButtonWeight(VoicePanelConfig.ACTION_DONE, "Готово", false);
        assertTrue("Long label should get wider weight than short punctuation", copyW > punctW + 0.35f);
        assertEquals(1.24f, doneW, 0.001f);
        assertEquals("Капсула", VoicePanelConfig.getIndicatorLabel(VoicePanelConfig.INDICATOR_CAPSULE));
        assertEquals("Строка", VoicePanelConfig.getIndicatorLabel(VoicePanelConfig.INDICATOR_MINIMAL));
        assertEquals("Кромка", VoicePanelConfig.getIndicatorLabel(VoicePanelConfig.INDICATOR_AURORA));
        assertEquals("Кнопка", VoicePanelConfig.getIndicatorLabel(VoicePanelConfig.INDICATOR_BUTTON));
    }

    @Test
    public void buttonLabelStyleAndMatchKeyboardHeightRoundTripSafely() {
        VoicePanelConfig cfg = VoicePanelConfig.defaultConfig();
        assertEquals(VoicePanelConfig.BUTTON_STYLE_AUTO, cfg.buttonLabelStyle);
        assertFalse(cfg.matchKeyboardHeight);

        cfg.buttonLabelStyle = VoicePanelConfig.BUTTON_STYLE_ICONS;
        cfg.matchKeyboardHeight = true;
        VoicePanelConfig copy = cfg.copy();
        assertEquals(cfg, copy);
        VoicePanelConfig restored = VoicePanelConfig.fromJson(cfg.toJson());
        assertEquals(VoicePanelConfig.BUTTON_STYLE_ICONS, restored.buttonLabelStyle);
        assertTrue(restored.matchKeyboardHeight);
        assertEquals("Авто", VoicePanelConfig.getButtonStyleLabel(VoicePanelConfig.BUTTON_STYLE_AUTO));
        assertEquals("Текст", VoicePanelConfig.getButtonStyleLabel(VoicePanelConfig.BUTTON_STYLE_TEXT));
        assertEquals("Иконки", VoicePanelConfig.getButtonStyleLabel(VoicePanelConfig.BUTTON_STYLE_ICONS));

        VoicePanelConfig bad = VoicePanelConfig.fromJson("{\"btnStyle\":\"emoji_only\",\"matchKbdH\":true}");
        assertEquals(VoicePanelConfig.BUTTON_STYLE_AUTO, bad.buttonLabelStyle);
        assertTrue(bad.matchKeyboardHeight);
    }

    @Test
    public void gesturesDefaultJsonRoundTripAndClampingWork() {
        VoicePanelConfig cfg = VoicePanelConfig.defaultConfig();
        assertTrue(cfg.gesturesEnabled);
        assertEquals(VoicePanelConfig.GEST_AREA_CENTER, cfg.gestureAreaMode);
        assertFalse(cfg.gestureRectShowBorder);
        assertEquals(VoicePanelConfig.ACTION_DONE, cfg.gestureSwipeLeft);
        assertEquals(VoicePanelConfig.ACTION_BACKSPACE_WORD, cfg.gestureSwipeRight);
        assertEquals(VoicePanelConfig.GEST_NONE, cfg.gestureSwipeUp);
        assertEquals(VoicePanelConfig.ACTION_CANCEL, cfg.gestureSwipeDown);
        assertEquals(VoicePanelConfig.GEST_PAUSE, cfg.gestureTap);
        assertEquals(VoicePanelConfig.GEST_NONE, cfg.gestureLongPress);

        assertTrue(VoicePanelConfig.isValidAction(VoicePanelConfig.ACTION_TTS_SPEAK));
        assertEquals("Озвучить", VoicePanelConfig.getActionMeta(VoicePanelConfig.ACTION_TTS_SPEAK).label);

        cfg.gestureAreaMode = VoicePanelConfig.GEST_AREA_RECT;
        cfg.gestureRectShowBorder = true;
        cfg.gestureRectLeft = 0.90f;
        cfg.gestureRectTop = 0.95f;
        cfg.gestureRectRight = 0.20f;
        cfg.gestureRectBottom = 0.98f;
        cfg.clampGestureRect();
        assertTrue(cfg.gestureRectRight - cfg.gestureRectLeft >= VoicePanelConfig.MIN_GESTURE_RECT_SIZE - 1e-4f);
        assertTrue(cfg.gestureRectBottom - cfg.gestureRectTop >= VoicePanelConfig.MIN_GESTURE_RECT_SIZE - 1e-4f);

        cfg.gestureSwipeUp = VoicePanelConfig.GEST_TTS_SPEAK;
        cfg.gestureLongPress = VoicePanelConfig.GEST_SWITCH_ENGINE;
        VoicePanelConfig restored = VoicePanelConfig.fromJson(cfg.toJson());
        assertEquals(cfg, restored);
        assertEquals(VoicePanelConfig.GEST_AREA_RECT, restored.gestureAreaMode);
        assertTrue(restored.gestureRectShowBorder);
        assertEquals(VoicePanelConfig.GEST_TTS_SPEAK, restored.gestureSwipeUp);
        assertEquals(VoicePanelConfig.GEST_SWITCH_ENGINE, restored.gestureLongPress);

        VoicePanelConfig copyTarget = VoicePanelConfig.defaultConfig();
        copyTarget.copyGesturesFrom(cfg);
        assertEquals(VoicePanelConfig.GEST_AREA_RECT, copyTarget.gestureAreaMode);
        assertEquals(VoicePanelConfig.GEST_TTS_SPEAK, copyTarget.gestureSwipeUp);

        copyTarget.resetGesturesToDefault();
        assertEquals(VoicePanelConfig.GEST_AREA_CENTER, copyTarget.gestureAreaMode);
        assertEquals(VoicePanelConfig.GEST_NONE, copyTarget.gestureSwipeUp);
        assertFalse(copyTarget.gestureRectShowBorder);
    }

    @Test
    public void fitTextSizeShrinksForWideSerifFontsAndPunctuationWeightLeavesRoomForLongLabels() {
        VoiceDictationOverlay.WidthMeasurer wideSerif = sizePx -> 10f * 0.78f * sizePx;
        float fitted = VoiceDictationOverlay.computeFitTextSizePx(210f, 18f, 36f, wideSerif);
        assertTrue("Fitted size must fit within 210px", wideSerif.measure(fitted) <= 210.5f);
        assertTrue("Fitted size should shrink below 30px for wide font", fitted < 30f);
        assertTrue("Fitted size should stay above 25px", fitted > 25f);

        float shortFitted = VoiceDictationOverlay.computeFitTextSizePx(210f, 18f, 36f, sizePx -> 3f * 0.6f * sizePx);
        assertEquals(36f, shortFitted, 0.01f);

        float punctW = VoicePanelConfig.computeActionButtonWeight(VoicePanelConfig.ACTION_PUNCTUATION, ". ,", true);
        float langW = VoicePanelConfig.computeActionButtonWeight(VoicePanelConfig.ACTION_LANGUAGE, "Авто·голос", true);
        assertTrue("Punctuation weight must be smaller than language button", punctW < langW - 0.35f);

        assertTrue(VoiceDictationOverlay.supportsInlineLangProvider(VoiceSettings.PROVIDER_TINYASR, false));
        assertTrue(VoiceDictationOverlay.supportsInlineLangProvider(VoiceSettings.PROVIDER_GIGAAM_DEV, true));
        assertFalse(VoiceDictationOverlay.supportsInlineLangProvider(VoiceSettings.PROVIDER_GIGAAM_DEV, false));
        assertFalse(VoiceDictationOverlay.supportsInlineLangProvider(VoiceSettings.PROVIDER_GROQ, false));
    }

    @Test
    public void gestureControllerClassifierEdgeGuardAndThresholdWork() {
        assertEquals(VoiceOverlayGestureController.DIR_LEFT,
                VoiceOverlayGestureController.classifySwipe(-60f, 5f, 40f));
        assertEquals(VoiceOverlayGestureController.DIR_RIGHT,
                VoiceOverlayGestureController.classifySwipe(60f, -8f, 40f));
        assertEquals(VoiceOverlayGestureController.DIR_UP,
                VoiceOverlayGestureController.classifySwipe(4f, -55f, 40f));
        assertEquals(VoiceOverlayGestureController.DIR_DOWN,
                VoiceOverlayGestureController.classifySwipe(-5f, 55f, 40f));
        assertEquals(VoiceOverlayGestureController.DIR_NONE,
                VoiceOverlayGestureController.classifySwipe(45f, 40f, 40f));
        assertEquals(VoiceOverlayGestureController.DIR_NONE,
                VoiceOverlayGestureController.classifySwipe(20f, 0f, 40f));

        assertTrue(VoiceOverlayGestureController.isNearScreenEdge(4f, 1080, 16f));
        assertTrue(VoiceOverlayGestureController.isNearScreenEdge(1070f, 1080, 16f));
        assertFalse(VoiceOverlayGestureController.isNearScreenEdge(200f, 1080, 16f));

        float compactThresh = VoiceOverlayGestureController.effectiveSwipeThresholdPx(200, 2.0f);
        assertTrue(compactThresh >= VoiceOverlayGestureController.MIN_ADAPTIVE_THRESHOLD_DP * 2.0f - 0.01f);

        VoicePanelConfig cfg = VoicePanelConfig.defaultConfig();
        assertEquals(VoicePanelConfig.ACTION_DONE,
                VoiceOverlayGestureController.resolveActionForDirection(cfg, VoiceOverlayGestureController.DIR_LEFT));
        assertEquals(VoicePanelConfig.GEST_NONE,
                VoiceOverlayGestureController.resolveActionForDirection(cfg, VoiceOverlayGestureController.DIR_UP));
        cfg.gesturesEnabled = false;
        assertEquals(VoicePanelConfig.GEST_NONE,
                VoiceOverlayGestureController.resolveActionForDirection(cfg, VoiceOverlayGestureController.DIR_LEFT));
    }
}
