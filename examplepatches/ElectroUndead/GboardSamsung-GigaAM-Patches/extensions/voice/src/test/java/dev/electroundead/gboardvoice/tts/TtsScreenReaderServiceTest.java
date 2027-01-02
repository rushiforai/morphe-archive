package dev.electroundead.gboardvoice.tts;

import dev.electroundead.gboardvoice.VoiceSettings;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class TtsScreenReaderServiceTest {

    private static List<TtsScreenReaderService.TextSegment> sampleBrowserSegments() {
        // Models a Chromium/WebView page (e.g. Google AI Overview) with:
        // - URL/search bar (editable) at the top
        // - Paragraph 1 split across inline normal + bold + normal segments
        // - Paragraph 2 after a vertical gap
        // - Heading
        // - Paragraph 3
        // - Bottom search input ("Задайте вопрос", editable)
        return Arrays.asList(
                new TtsScreenReaderService.TextSegment("Ирина короткие интере", 120, 80, 900, 140, true, false),
                new TtsScreenReaderService.TextSegment("По вашим запросам самыми известными являются", 40, 320, 1020, 420, false, false),
                new TtsScreenReaderService.TextSegment("Ирина Кудряшова", 40, 425, 520, 470, false, false),
                new TtsScreenReaderService.TextSegment("и её короткие семейные рассказы о жизни.", 525, 425, 1020, 520, false, false),
                new TtsScreenReaderService.TextSegment("Если вас интересуют новые рассказы, уточните пожалуйста.", 40, 590, 1020, 740, false, false),
                new TtsScreenReaderService.TextSegment("Популярные рассказы Ирины Кудряшовой", 40, 810, 1020, 910, false, true),
                new TtsScreenReaderService.TextSegment("Автор сама озвучивает свои истории, которые выходят на её каналах.", 40, 940, 1020, 1080, false, false),
                new TtsScreenReaderService.TextSegment("Задайте вопрос", 120, 1200, 850, 1280, true, false)
        );
    }

    @Test
    public void groupsInlineWebViewSegmentsAndExpandsShortPrefixToFullParagraph() {
        List<TtsScreenReaderService.ScreenBlock> blocks =
                TtsScreenReaderService.groupSegmentsIntoBlocks(sampleBrowserSegments(), 3.0f);

        // Expect 5 logical blocks: top search input, P1 (joined 3 inline segments), P2, Heading, P3, bottom input = 6
        assertEquals(6, blocks.size());
        assertTrue(blocks.get(1).text.contains("По вашим запросам"));
        assertTrue(blocks.get(1).text.contains("Ирина Кудряшова"));
        assertTrue(blocks.get(1).text.contains("семейные рассказы"));

        // Selecting just "По ва" expands to the entire Paragraph 1 (stopping before Paragraph 2)
        String expanded = TtsScreenReaderService.expandSelectionFromBlocks(
                blocks, "По ва", VoiceSettings.TTS_EXPAND_PARAGRAPH, true);
        assertEquals(
                "По вашим запросам самыми известными являются Ирина Кудряшова и её короткие семейные рассказы о жизни.",
                expanded);
    }

    @Test
    public void expandsShortPrefixToFullVisibleScreenWithoutBleedingIntoBottomSearchInput() {
        List<TtsScreenReaderService.ScreenBlock> blocks =
                TtsScreenReaderService.groupSegmentsIntoBlocks(sampleBrowserSegments(), 3.0f);

        String expanded = TtsScreenReaderService.expandSelectionFromBlocks(
                blocks, "По ва", VoiceSettings.TTS_EXPAND_SCREEN, true);
        assertTrue(expanded.startsWith("По вашим запросам самыми известными являются"));
        assertTrue(expanded.contains("Если вас интересуют новые рассказы"));
        assertTrue(expanded.contains("Популярные рассказы Ирины Кудряшовой"));
        assertTrue(expanded.contains("Автор сама озвучивает свои истории"));
        assertFalse("Editable bottom input must not be appended to read-only article",
                expanded.contains("Задайте вопрос"));
        assertFalse("Editable top URL bar must not be matched or appended",
                expanded.contains("Ирина короткие интере"));
    }

    @Test
    public void exactModeAndSingleCharSelectionsDoNotExpand() {
        List<TtsScreenReaderService.ScreenBlock> blocks =
                TtsScreenReaderService.groupSegmentsIntoBlocks(sampleBrowserSegments(), 3.0f);

        assertNull(TtsScreenReaderService.expandSelectionFromBlocks(
                blocks, "По ва", VoiceSettings.TTS_EXPAND_EXACT, true));
        assertNull("Single stray character should not jump to random match",
                TtsScreenReaderService.expandSelectionFromBlocks(
                        blocks, "П", VoiceSettings.TTS_EXPAND_PARAGRAPH, true));
    }

    @Test
    public void prefersNonEditableArticleOverEditableSearchBarOnWebpages() {
        List<TtsScreenReaderService.ScreenBlock> blocks =
                TtsScreenReaderService.groupSegmentsIntoBlocks(sampleBrowserSegments(), 3.0f);

        // "Ирина" appears in BOTH the editable URL bar at top AND inside Paragraph 1.
        // With preferReadOnly=true, it must match Paragraph 1, not the URL bar!
        String expanded = TtsScreenReaderService.expandSelectionFromBlocks(
                blocks, "Ирина", VoiceSettings.TTS_EXPAND_PARAGRAPH, true);
        assertEquals("Ирина Кудряшова и её короткие семейные рассказы о жизни.", expanded);
    }

    @Test
    public void multilineTextViewStopsAtNewlineInParagraphModeAndReadsAllInScreenMode() {
        List<TtsScreenReaderService.ScreenBlock> blocks = Arrays.asList(
                new TtsScreenReaderService.ScreenBlock(
                        "Первая строка сообщения в Telegram.\nВторая строка сообщения.\nТретья строка.",
                        false, false, 100, 400));

        assertEquals("Первая строка сообщения в Telegram.",
                TtsScreenReaderService.expandSelectionFromBlocks(
                        blocks, "Первая", VoiceSettings.TTS_EXPAND_PARAGRAPH, true));

        assertEquals("Первая строка сообщения в Telegram.\nВторая строка сообщения.\nТретья строка.",
                TtsScreenReaderService.expandSelectionFromBlocks(
                        blocks, "Первая", VoiceSettings.TTS_EXPAND_SCREEN, true));
    }

    @Test
    public void expandSelectionInFieldHandlesAllModes() {
        assertEquals("По ва",
                TtsBridge.expandSelectionInField("По ва", "шим запросам\nВторая строка", VoiceSettings.TTS_EXPAND_EXACT));
        assertEquals("По вашим запросам",
                TtsBridge.expandSelectionInField("По ва", "шим запросам\nВторая строка", VoiceSettings.TTS_EXPAND_PARAGRAPH));
        assertEquals("По вашим запросам\nВторая строка",
                TtsBridge.expandSelectionInField("По ва", "шим запросам\nВторая строка", VoiceSettings.TTS_EXPAND_SCREEN));
    }

    @Test
    public void floatingSelectionPopupWindowDoesNotShadowBrowserArticleWindow() {
        // Window 0 (higher Z-order): floating text-selection toolbar with menu labels
        List<TtsScreenReaderService.ScreenBlock> popupWindow = Arrays.asList(
                new TtsScreenReaderService.ScreenBlock(
                        "Копировать Поделиться Выделить все Озвучить Поиск в интернете",
                        false, false, 900, 1020, true));
        // Window 1 (underneath): Brave webpage with the actual article
        List<TtsScreenReaderService.ScreenBlock> browserWindow =
                TtsScreenReaderService.groupSegmentsIntoBlocks(sampleBrowserSegments(), 3.0f);

        String expanded = TtsScreenReaderService.expandSelectionAcrossWindows(
                Arrays.asList(popupWindow, browserWindow),
                "По ва",
                VoiceSettings.TTS_EXPAND_SCREEN,
                true);
        assertTrue(expanded != null && expanded.startsWith("По вашим запросам самыми известными"));
        assertTrue(expanded.contains("Автор сама озвучивает свои истории"));

        List<TtsScreenReaderService.ScreenBlock> richest =
                TtsScreenReaderService.pickRichestWindowBlocks(Arrays.asList(popupWindow, browserWindow));
        assertEquals(browserWindow, richest);
    }

    @Test
    public void chromiumClampedBelowTheFoldParagraphsKeepBoundariesAndContinueArticle() {
        // Models Chromium/Brave where:
        // - Scrolled-above paragraph is clamped at viewport top (y=276..276, group 1)
        // - Paragraph 1 starts visible on screen and wraps onto clamped viewport bottom (y=2156..2156, group 2)
        // - Paragraph 2 is completely below the fold (y=2156..2156, group 3)
        List<TtsScreenReaderService.TextSegment> segs = Arrays.asList(
                new TtsScreenReaderService.TextSegment("Imperial old header above fold.", 70, 276, 900, 276, false, false, 1, false),
                new TtsScreenReaderService.TextSegment("Imperial", 70, 1881, 236, 1941, false, false, 2, true),
                new TtsScreenReaderService.TextSegment("are set to sign felps, according to", 240, 1881, 900, 2151, false, false, 2, true),
                new TtsScreenReaderService.TextSegment("Dust2 Brasil.", 70, 2156, 312, 2156, false, false, 2, false),
                new TtsScreenReaderService.TextSegment("The move would represent a significant overhaul.", 70, 2156, 950, 2156, false, false, 3, false)
        );
        List<TtsScreenReaderService.ScreenBlock> blocks =
                TtsScreenReaderService.groupSegmentsIntoBlocks(segs, 3.0f);

        assertEquals(3, blocks.size());
        // Paragraph mode: anchors on visible Paragraph 1 (NOT scrolled-above header!) and includes clamped tail "Dust2 Brasil."
        String para = TtsScreenReaderService.expandSelectionFromBlocks(
                blocks, "Imperial", VoiceSettings.TTS_EXPAND_PARAGRAPH, true);
        assertEquals("Imperial are set to sign felps, according to Dust2 Brasil.", para);

        // Screen/article mode: continues seamlessly into below-the-fold Paragraph 2!
        String full = TtsScreenReaderService.expandSelectionFromBlocks(
                blocks, "Imperial", VoiceSettings.TTS_EXPAND_SCREEN, true);
        assertTrue(full.startsWith("Imperial are set to sign felps, according to Dust2 Brasil."));
        assertTrue(full.contains("The move would represent a significant overhaul."));
        assertFalse(full.contains("old header above fold"));

        // Quick tile screen reader skips scrolled-above-viewport block and reads visible + below-the-fold
        String screenRead = TtsScreenReaderService.extractReadableScreenText(blocks, 2344);
        assertFalse(screenRead.contains("old header above fold"));
        assertTrue(screenRead.contains("Imperial are set to sign felps"));
        assertTrue(screenRead.contains("The move would represent a significant overhaul."));
    }
}
