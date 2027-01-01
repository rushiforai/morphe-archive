package dev.abotmaker.ramblerenhancements;

import static dev.abotmaker.ramblerenhancements.RamblerTestFixtures.*;
import static org.junit.Assert.*;

import android.app.Application;
import android.content.*;
import android.content.pm.ApplicationInfo;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Rect;
import android.graphics.RectF;
import android.inputmethodservice.InputMethodService;
import android.view.*;
import android.widget.*;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFixSettings;
import java.io.*;
import java.lang.reflect.Constructor;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.Normalizer;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.json.JSONObject;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.*;
import org.robolectric.shadows.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerOfflineUxAndHexFormattingTest {
    private Application app;
    private Locale savedLocale;

    @Before public void setUp() {
        app = RuntimeEnvironment.getApplication(); savedLocale = Locale.getDefault(); resetAllRuntimes(app);
        try { GboardRamblerScriptFixSettings.setBanglaDigitsEnabled(app, false); } catch (Throwable ignored) {}
    }

    @After public void tearDown() {
        Locale.setDefault(savedLocale != null ? savedLocale : Locale.US); resetAllRuntimes(app);
        try { GboardRamblerScriptFixSettings.setBanglaDigitsEnabled(app, false); } catch (Throwable ignored) {}
    }

    private ImeHarness harness() {
        ImeHarness h = createImeHarness(app, 1080, 700, null); RamblerOfflineVoiceController.onInputViewStarted(h.service); return h;
    }

    private static void mockBackend(final String finalText, final CountDownLatch latch) {
        RamblerOfflineVoiceController.setSpeechBackend(new RamblerOfflineVoiceController.OfflineSpeechBackend() {
            @Override public boolean isReady(Context c, String e, String l) { return true; }
            @Override public String getMissingModelMessage(Context c, String e, String l) { return ""; }
            @Override public String transcribePartial(Context c, short[] p, int n, String e, String l) { return ""; }
            @Override public String transcribeFinal(Context c, short[] p, int n, String e, String l) { if (latch != null) latch.countDown(); return finalText; }
        });
    }

    private static RamblerDirectAsrEngine.AudioRecorder rec(AtomicInteger extReads, long sleepMs, short val, int limit, Runnable tick) {
        final AtomicInteger reads = extReads != null ? extReads : new AtomicInteger(0);
        return new RamblerDirectAsrEngine.AudioRecorder() {
            @Override public boolean start(int hz) { return true; }
            @Override public int read(short[] b, int off, int max) {
                if (sleepMs > 0) try { Thread.sleep(sleepMs); } catch (InterruptedException ignored) { return -1; }
                int n = Math.min(640, max); Arrays.fill(b, off, off + n, val); if (tick != null) tick.run();
                return limit < Integer.MAX_VALUE ? (reads.incrementAndGet() <= limit ? n : -1) : n;
            }
            @Override public void stopAndRelease() {}
        };
    }

    private void enableOfflineMic() {
        RamblerOfflineVoiceController.setRecordAudioPermissionForTesting(true);
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(true);
        RamblerEnhancementsSettings.writeVoiceTypingMode(app, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE);
        HexOfflineSettings.writeBoolean(app, HexOfflineSettings.PREF_KEY_SOUNDS_ENABLED, false);
    }

    private static void awaitSessionDone() throws InterruptedException {
        for (int i = 0; i < 60 && RamblerOfflineVoiceController.isSessionActive(); i++) { idle(20L); Thread.sleep(10L); }
        idle();
    }

    @Test public void normalizeAndDisplayAllSevenEnginesSafelyUnderTurkishLocale() {
        Locale.setDefault(Locale.forLanguageTag("tr-TR"));
        String[][] cases = {
            {null, HexOfflineSettings.ENGINE_AUTO}, {"unknown", HexOfflineSettings.ENGINE_AUTO},
            {HexOfflineSettings.ENGINE_SENSEVOICE, HexOfflineSettings.ENGINE_AUTO},
            {HexOfflineSettings.ENGINE_SHOBDO_BANGLA, HexOfflineSettings.ENGINE_SHOBDO_BANGLA},
            {HexOfflineSettings.ENGINE_ZIPFORMER_BN, HexOfflineSettings.ENGINE_ZIPFORMER_BN},
            {RamblerOfflineModelCatalog.PACK_ZIPFORMER_BN_V2, HexOfflineSettings.ENGINE_ZIPFORMER_BN},
            {RamblerOfflineModelCatalog.PACK_ZIPFORMER_BN, HexOfflineSettings.ENGINE_ZIPFORMER_BN},
            {HexOfflineSettings.ENGINE_PARAKEET_TDT, HexOfflineSettings.ENGINE_PARAKEET_TDT},
            {"parakeet_fast", HexOfflineSettings.ENGINE_PARAKEET_TDT},
            {RamblerOfflineModelCatalog.PACK_PARAKEET_FAST, HexOfflineSettings.ENGINE_PARAKEET_TDT},
            {HexOfflineSettings.ENGINE_HEX_WHISPER_TINY, HexOfflineSettings.ENGINE_HEX_WHISPER_TINY},
            {HexOfflineSettings.ENGINE_WHISPER_TINY, HexOfflineSettings.ENGINE_HEX_WHISPER_TINY},
            {RamblerOfflineModelCatalog.PACK_HEX_WHISPER_TINY, HexOfflineSettings.ENGINE_HEX_WHISPER_TINY},
            {RamblerOfflineModelCatalog.PACK_WHISPER_TINY, HexOfflineSettings.ENGINE_HEX_WHISPER_TINY},
            {HexOfflineSettings.ENGINE_HEX_WHISPER_BASE, HexOfflineSettings.ENGINE_HEX_WHISPER_BASE},
            {HexOfflineSettings.ENGINE_WHISPER_BASE, HexOfflineSettings.ENGINE_HEX_WHISPER_BASE},
            {RamblerOfflineModelCatalog.PACK_HEX_WHISPER_BASE, HexOfflineSettings.ENGINE_HEX_WHISPER_BASE},
            {HexOfflineSettings.ENGINE_HEX_WHISPER_SMALL, HexOfflineSettings.ENGINE_HEX_WHISPER_SMALL},
            {RamblerOfflineModelCatalog.PACK_HEX_WHISPER_SMALL, HexOfflineSettings.ENGINE_HEX_WHISPER_SMALL}
        };
        for (String[] c : cases) assertEquals(c[1], HexOfflineSettings.normalizeEngine(c[0]));
        for (String id : new String[]{
                HexOfflineSettings.ENGINE_AUTO, HexOfflineSettings.ENGINE_TINYASR_BN, HexOfflineSettings.ENGINE_SHOBDO_BANGLA, HexOfflineSettings.ENGINE_ZIPFORMER_BN,
                HexOfflineSettings.ENGINE_PARAKEET_TDT, HexOfflineSettings.ENGINE_HEX_WHISPER_TINY,
                HexOfflineSettings.ENGINE_HEX_WHISPER_BASE, HexOfflineSettings.ENGINE_HEX_WHISPER_SMALL}) {
            String label = HexOfflineSettings.displayEngineName(id); assertNotNull(label); assertFalse(label.trim().isEmpty());
        }
    }

    @Test public void spokenNumbersHandlesCompoundsDecimalsPercentsOrdinalsAndBengaliSafely() {
        String[][] enCases = {
            {"twenty five", "25"}, {"three hundred and forty two", "342"}, {"two thousand five hundred", "2500"},
            {"one point five", "1.5"}, {"twenty five percent", "25%"}, {"two point five percent", "2.5%"},
            {"twenty dollars", "$20"}, {"March twenty first", "March 21st"},
            {"I have two cats and three dogs.", "I have 2 cats and 3 dogs."}, {"I have one cat and two more.", "I have one cat and two more."}
        };
        for (String[] c : enCases) assertEquals(c[1], HexSpokenNumbers.digits(c[0]));
        assertEquals("২৫% ছাড়", HexSpokenNumbers.digits("পঁচিশ শতাংশ ছাড়", Collections.emptyList(), true));
        assertEquals("25% ছাড়", HexSpokenNumbers.digits("পঁচিশ শতাংশ ছাড়", Collections.emptyList(), false));
        assertEquals("এক শতাংশ জমি", HexSpokenNumbers.digits("এক শতাংশ জমি", Collections.emptyList(), true));
    }

    @Test public void cleanupProtectsBengaliCombiningMarksAndSupportsSymbolsAndCounts() {
        Locale.setDefault(Locale.forLanguageTag("tr-TR"));
        String[][] cleanCases = {
            {"bn", "আমি ধীরে ধীরে বাংলা ভাষা শিখছি।", "আমি ধীরে ধীরে বাংলা ভাষা শিখছি।"},
            {"bn", "বড় বড় ছোট ছোট হাসে হাসে চলে যায়", "বড় বড় ছোট ছোট হাসে হাসে চলে যায়"},
            {"en", "Let us review the the the plan.", "Let us review the plan."},
            {"en", "we had had a plan, bye bye", "we had had a plan, bye bye"}, {"en", "um uh oh, stop", "uh oh, stop"}
        };
        for (String[] c : cleanCases) assertEquals(c[2], HexSpokenCleanup.clean(c[1], c[0], true, true, false, Collections.emptySet()).text);
        assertEquals("alex.doe@example.com", HexSpokenCleanup.symbols("alex dot doe at sign example dot com", "en"));
        assertEquals("alex.doe@example.com", HexSpokenCleanup.symbols("alex dot doe at the rate example dot com", "en"));
        assertEquals("1, 2, 3", HexSpokenCleanup.counts("one two three", "en"));
    }

    @Test public void spokenTextCombiningMarkBoundariesAndLearnedFixesNfcMatch() {
        assertTrue(HexSpokenText.containsBengali("বাংলা")); assertFalse(HexSpokenText.containsBengali("Pure English 123"));
        assertEquals("আমাদের আমগাছ ও কাঁঠাল।", HexSpokenText.replaceWholeTerm("আমাদের আমগাছ ও আম।", "আম", "কাঁঠাল"));
        android.view.inputmethod.EditorInfo ed = textEditor(null);
        HexLearnedFixesStore.FixRule first = HexLearnedFixesStore.recordCorrection(
                app, ed, Normalizer.normalize("খোলা", Normalizer.Form.NFD), Normalizer.normalize("খেলা", Normalizer.Form.NFD), 1000L);
        assertNotNull(first); assertFalse(first.promoted);
        HexLearnedFixesStore.FixRule second = HexLearnedFixesStore.recordCorrection(app, ed, "খোলা", "খেলা", 2000L);
        assertNotNull(second); assertTrue(second.promoted); assertEquals("খোলা", second.heard); assertEquals("খেলা", second.meant);
        assertEquals(1, HexLearnedFixesStore.readActivePromoted(app).size());
    }

    @Test public void backupManagerRoundTripsAllHexOfflineFieldsWithoutLeakingPreview() {
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(true);
        RamblerEnhancementsSettings.writeVoiceTypingMode(app, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE);
        HexOfflineSettings.writeEngine(app, HexOfflineSettings.ENGINE_HEX_WHISPER_BASE);
        HexOfflineSettings.writeStyle(app, HexOfflineSettings.STYLE_NOTES);
        HexOfflineSettings.writeLanguage(app, "fr"); HexOfflineSettings.writeLanguage(app, "bn");
        HexOfflineSettings.writeBoolean(app, HexOfflineSettings.PREF_KEY_VOICE_ONLY_BAR, false);
        HexOfflineSettings.writeBoolean(app, HexOfflineSettings.PREF_KEY_SOUNDS_ENABLED, false);
        String longSig140 = "Best regards, Senior Staff Offline Dictation Signature Block Exceeding 128 Characters Safely With Margin. Extrapadding01234567890123456789012345";
        assertTrue(longSig140.length() > 128);
        HexOfflineSettings.writeString(app, HexOfflineSettings.PREF_KEY_SIGNATURE, longSig140);
        HexOfflineSettings.recordLastSessionMetrics(app, 900L, 120L, 10L, 0.13, "Whisper Base", "SECRET_RAW_PREVIEW_DO_NOT_EXPORT");
        android.view.inputmethod.EditorInfo ed = textEditor(null);
        HexVocabularyStore.addWord(app, "ShobdoEar");
        HexLearnedFixesStore.recordCorrection(app, ed, "shobdo", "Shobdo", 3000L);
        HexLearnedFixesStore.recordCorrection(app, ed, "shobdo", "Shobdo", 4000L);

        String json = RamblerBackupManager.exportJson(app);
        assertFalse(json.contains("SECRET_RAW_PREVIEW_DO_NOT_EXPORT"));
        assertTrue(json.contains(HexOfflineSettings.ENGINE_HEX_WHISPER_BASE) && json.contains("learnedFixes") && json.contains("recentLanguages"));

        app.getSharedPreferences(HexOfflineSettings.PREF_FILE, Context.MODE_PRIVATE).edit().clear().commit();
        RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(app, json);
        assertTrue(res.message, res.success);
        HexOfflineSettings.Snapshot r = HexOfflineSettings.snapshot(app);
        assertEquals(HexOfflineSettings.ENGINE_HEX_WHISPER_BASE, r.engine); assertEquals(HexOfflineSettings.STYLE_NOTES, r.style);
        assertEquals("bn", r.language); assertEquals("fr", r.recentLanguages.get(1));
        assertFalse(r.voiceOnlyBar); assertFalse(r.soundsEnabled); assertEquals(longSig140, r.signature);
        assertTrue(HexVocabularyStore.snapshot(app).words.contains("ShobdoEar")); assertEquals(1, HexLearnedFixesStore.readActivePromoted(app).size());
    }

    @Test public void micCaptureHardeningSilencedEdgesCueMuteAndAudioFocusSafety() {
        RamblerOfflineVoiceController.SilencedTracker silenced = new RamblerOfflineVoiceController.SilencedTracker();
        short[] zeroChunk = new short[640], speechChunk = new short[640], longBuf = new short[32_000], chunk = {500, 600, 700, 800};
        for (int i = 0; i < 37; i++) assertFalse(silenced.update(zeroChunk, 0, zeroChunk.length));
        assertTrue(silenced.update(zeroChunk, 0, zeroChunk.length));
        RamblerOfflineVoiceController.SilencedTracker voiced = new RamblerOfflineVoiceController.SilencedTracker();
        speechChunk[100] = 2500; assertFalse(voiced.update(speechChunk, 0, speechChunk.length)); assertTrue(voiced.isLive());
        for (int i = 0; i < 50; i++) assertFalse(voiced.update(zeroChunk, 0, zeroChunk.length));
        Arrays.fill(longBuf, 10_000, 18_000, (short) 4000);
        assertEquals(14_400, RamblerOfflineVoiceController.SpeechEdgesTracker.trimSilenceWithPadding(longBuf, 10_000, 17_999, 16_000, 200).length);
        assertEquals(8_000, RamblerOfflineVoiceController.SpeechEdgesTracker.trimSilenceWithPadding(new short[8_000], 2_000, 3_000, 16_000, 200).length);
        RamblerOfflineVoiceController.muteStartCueBleed(chunk, 0, 4, 3_198, 3_200); assertArrayEquals(new short[]{0, 0, 700, 800}, chunk);
        RamblerOfflineVoiceController.acquireAudioFocusAndBt(null).release(); RamblerOfflineVoiceController.acquireAudioFocusAndBt(app).release();
    }

    @Test public void silencedRecorderAbortsWithRetryBannerAndPreExistingComposingSurvivesCancel() throws Exception {
        enableOfflineMic(); ImeHarness h = harness(); h.ic.setComposingText("keep_me", 1);
        CountDownLatch finalCalled = new CountDownLatch(1);
        mockBackend("should never run when mic is muted", finalCalled);
        RamblerOfflineVoiceController.setRecorderFactoryForTesting(() -> rec(null, 0L, (short) 0, 45, null));
        assertTrue(RamblerOfflineVoiceController.startSession(app, h.service));
        long deadline = System.currentTimeMillis() + 3000L;
        while (RamblerOfflineVoiceController.isSessionActive() && System.currentTimeMillis() < deadline) { idle(20L); Thread.sleep(10L); }
        idle(50L);
        assertFalse(RamblerOfflineVoiceController.isSessionActive()); assertEquals(1L, finalCalled.getCount()); assertEquals("keep_me", h.ic.composing.toString());
        View overlay = h.decorView.findViewWithTag(RamblerOfflineHeaderBarHost.OVERLAY_TAG); assertNotNull(overlay);
        String txt = collectVisibleText(overlay); assertTrue(txt.contains(RamblerOfflineVoiceController.MIC_MUTED_BANNER) && txt.contains("Retry"));
        RamblerOfflineVoiceController.cancelActive(); idle();
    }

    @Test public void englishDictationNeverConvertsDigitsToBengaliAndPreExistingComposingCommitsCleanly() throws Exception {
        enableOfflineMic(); GboardRamblerScriptFixSettings.setBanglaDigitsEnabled(app, true);
        ImeHarness h = harness(); h.ic.setComposingText("pre ", 1);
        AtomicInteger readIdx = new AtomicInteger(0);
        RamblerOfflineVoiceController.setRecorderFactoryForTesting(() -> rec(readIdx, 0L, (short) 6500, 4, null));
        CountDownLatch fin = new CountDownLatch(1), undo = new CountDownLatch(1), verb = new CountDownLatch(1);
        mockBackend("twenty five", fin); assertTrue(RamblerOfflineVoiceController.startSession(app, h.service));
        assertTrue(fin.await(3, TimeUnit.SECONDS)); awaitSessionDone();
        assertEquals("pre 25. ", h.ic.committed.toString()); assertFalse(h.ic.committed.toString().contains("২৫"));

        RamblerEnhancementsSettings.writeVoiceControlCommandsEnabled(app, true);
        mockBackend("undo", undo); readIdx.set(0); assertTrue(RamblerOfflineVoiceController.startSession(app, h.service));
        assertTrue(undo.await(3, TimeUnit.SECONDS)); awaitSessionDone(); assertEquals("pre ", h.ic.committed.toString());

        HexOfflineSettings.writeStyle(app, HexOfflineSettings.STYLE_VERBATIM);
        mockBackend("um undo wait", verb); readIdx.set(0); assertTrue(RamblerOfflineVoiceController.startSession(app, h.service));
        assertTrue(verb.await(3, TimeUnit.SECONDS)); awaitSessionDone(); assertEquals("pre um undo wait ", h.ic.committed.toString());
    }

    @Test public void flagKeepScreenOnClearedOnCancelAndMidSessionFloatingExitReattachesHeader() {
        enableOfflineMic(); ImeHarness h = harness(); mockBackend("done", null);
        RamblerOfflineVoiceController.setRecorderFactoryForTesting(() -> rec(null, 20L, (short) 4000, Integer.MAX_VALUE, null));
        RamblerVoiceOrbRuntime.enterFloatingMode(app); idle(); assertTrue(RamblerVoiceOrbRuntime.isFloatingModeActive());
        assertTrue(RamblerOfflineVoiceController.startSession(app, h.service)); idle(); assertTrue(RamblerOfflineVoiceController.isSessionActive());
        Window win = h.service.getWindow().getWindow();
        assertTrue((win.getAttributes().flags & WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) != 0);
        assertNull(h.decorView.findViewWithTag(RamblerOfflineHeaderBarHost.OVERLAY_TAG));
        RamblerVoiceOrbRuntime.exitFloatingMode(); idle();
        assertFalse(RamblerVoiceOrbRuntime.isFloatingModeActive()); assertTrue(RamblerOfflineVoiceController.isSessionActive());
        assertNotNull(h.decorView.findViewWithTag(RamblerOfflineHeaderBarHost.OVERLAY_TAG));
        RamblerOfflineVoiceController.cancelActive(); idle();
        assertFalse(RamblerOfflineVoiceController.isSessionActive()); assertTrue((win.getAttributes().flags & WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) == 0);
    }

    @Test public void headerBarHostStopButtonVoiceOnlyBarRtlInsetsAndCommitSweep() {
        assertTrue(HexOfflineSettings.Snapshot.defaults().voiceOnlyBar);
        assertEquals(HexOfflineSettings.LANG_AUTO, HexOfflineSettings.Snapshot.defaults().language);
        ImeHarness h = harness(); AtomicInteger stopClicks = new AtomicInteger(0); RamblerOfflineHeaderBarHost host = new RamblerOfflineHeaderBarHost();
        assertTrue(host.attach(h.service, new RamblerOfflineHeaderBarHost.Listener() {
            @Override public void onCancelClicked() {} @Override public void onMenuClicked() {}
            @Override public void onTranslateChipClicked() {} @Override public void onStopClicked() { stopClicks.incrementAndGet(); }
        }));
        LinearLayout overlayRow = host.getOverlayRowForTesting();
        View defaultWrapper = h.decorView.findViewWithTag(RamblerOfflineHeaderBarHost.OVERLAY_TAG);
        TextView stopBtn = host.getStopButtonForTesting(), statusView = host.getStatusViewForTesting();
        assertTrue(host.isAttached());
        // No header holder in harness -> fallbackMode keeps compact voice-only controls visible.
        assertNotNull(defaultWrapper); assertEquals(View.VISIBLE, defaultWrapper.getVisibility());
        assertEquals(View.VISIBLE, overlayRow.getVisibility());
        assertEquals(View.GONE, statusView.getVisibility()); assertEquals(View.VISIBLE, host.getSpacerViewForTesting().getVisibility());
        assertEquals(View.VISIBLE, stopBtn.getVisibility());

        HexOfflineSettings.writeBoolean(app, HexOfflineSettings.PREF_KEY_VOICE_ONLY_BAR, false); host.refreshFromSettings();
        assertEquals(View.VISIBLE, defaultWrapper.getVisibility()); assertEquals(View.VISIBLE, overlayRow.getVisibility());
        assertNotNull(stopBtn); assertEquals(View.VISIBLE, stopBtn.getVisibility()); assertEquals("Finish offline dictation", stopBtn.getContentDescription().toString());
        assertTrue(stopBtn.getMinimumWidth() >= Math.round(48 * app.getResources().getDisplayMetrics().density));
        assertTrue(stopBtn.getMinimumHeight() >= Math.round(48 * app.getResources().getDisplayMetrics().density));
        assertTrue(overlayRow.getClipToOutline()); assertEquals(View.VISIBLE, statusView.getVisibility());
        stopBtn.performClick(); assertEquals(1, stopClicks.get());

        HexOfflineSettings.writeBoolean(app, HexOfflineSettings.PREF_KEY_VOICE_ONLY_BAR, true); host.refreshFromSettings();
        assertEquals(View.GONE, statusView.getVisibility()); assertEquals(View.VISIBLE, host.getSpacerViewForTesting().getVisibility());
        assertTrue(host.showBanner(h.service, "Mic muted", "Retry", () -> {}, null));
        assertEquals(View.VISIBLE, defaultWrapper.getVisibility()); assertEquals(View.VISIBLE, overlayRow.getVisibility());
        assertEquals(View.GONE, stopBtn.getVisibility()); assertEquals(View.VISIBLE, statusView.getVisibility());
        host.triggerCommitAndDetach(); assertFalse(host.isAttached());

        int savedFlags = app.getApplicationInfo().flags;
        try {
            app.getApplicationInfo().flags |= ApplicationInfo.FLAG_SUPPORTS_RTL;
            Configuration rtlCfg = new Configuration(app.getResources().getConfiguration()); rtlCfg.setLayoutDirection(new Locale("ar"));
            Context rtlCtx = app.createConfigurationContext(rtlCfg); rtlCtx.getApplicationInfo().flags |= ApplicationInfo.FLAG_SUPPORTS_RTL;
            FrameLayout rtlHolder = new FrameLayout(rtlCtx); rtlHolder.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            View leftSlot = new View(rtlCtx), rightSlot = new View(rtlCtx); rightSlot.setVisibility(View.GONE);
            rtlHolder.addView(leftSlot); rtlHolder.addView(rightSlot); assertEquals(0, rtlHolder.getWidth());
            int[] preRtl = RamblerOfflineHeaderBarHost.computeHeaderHorizontalInsets(rtlCtx, rtlHolder, leftSlot, rightSlot); assertTrue(preRtl[1] > preRtl[0]);
            layoutView(rtlHolder, 1080, 120); leftSlot.layout(960, 0, 1080, 120); rightSlot.setVisibility(View.VISIBLE); rightSlot.layout(0, 0, 100, 120);
            int[] laidOutRtl = RamblerOfflineHeaderBarHost.computeHeaderHorizontalInsets(rtlCtx, rtlHolder, leftSlot, rightSlot);
            assertTrue(laidOutRtl[0] >= 100 && laidOutRtl[0] <= 360); assertTrue(laidOutRtl[1] >= 120 && laidOutRtl[1] <= 360);
        } finally { app.getApplicationInfo().flags = savedFlags; }
    }

    @Test public void spacebarHoldFinishVsCancelAndOrbEdgeHandleSafeBounds() throws Exception {
        enableOfflineMic(); RamblerEnhancementsSettings.writeSpacebarLongPressRamblerEnabled(app, true);
        RamblerEnhancementsSettings.writeSpacebarLongPressMode(app, RamblerEnhancementsSettings.SPACEBAR_MODE_HOLD);
        try {
            long[] now = {50_000L}; RamblerSpacebarTrigger.setClockForTesting(() -> now[0]); harness();
            AtomicInteger finalTranscripts = new AtomicInteger(0), seq = new AtomicInteger(0); CountDownLatch finalCommitLatch = new CountDownLatch(1), s2Read = new CountDownLatch(1);
            RamblerOfflineVoiceController.setSpeechBackend(new RamblerOfflineVoiceController.OfflineSpeechBackend() {
                @Override public boolean isReady(Context c, String e, String l) { return true; }
                @Override public String getMissingModelMessage(Context c, String e, String l) { return ""; }
                @Override public String transcribePartial(Context c, short[] p, int n, String e, String l) { return ""; }
                @Override public String transcribeFinal(Context c, short[] p, int n, String e, String l) { finalTranscripts.incrementAndGet(); finalCommitLatch.countDown(); return "finished utterance"; }
            });
            RamblerOfflineVoiceController.setRecorderFactoryForTesting(() -> {
                final int idx = seq.incrementAndGet();
                return rec(null, 15L, (short) 5000, Integer.MAX_VALUE, idx >= 2 ? s2Read::countDown : null);
            });
            FakeSpacebarLangPicker picker = new FakeSpacebarLangPicker(app); FakeSpacebarEvent spaceEvent = new FakeSpacebarEvent(new FakeSpacebarKeyData(-10022, "space"));
            assertTrue(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(picker, spaceEvent)); assertTrue(RamblerOfflineVoiceController.isSessionActive());
            now[0] += 500L; MotionEvent cancelEv = MotionEvent.obtain(0L, now[0], MotionEvent.ACTION_CANCEL, 10f, 10f, 0);
            try { RamblerSpacebarTrigger.onKeyboardTouchEvent(cancelEv); } finally { cancelEv.recycle(); }
            idle(); assertFalse(RamblerOfflineVoiceController.isSessionActive()); assertEquals(0, finalTranscripts.get());

            assertTrue(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(picker, spaceEvent)); assertTrue(RamblerOfflineVoiceController.isSessionActive());
            assertTrue(s2Read.await(3, TimeUnit.SECONDS)); now[0] += 400L;
            MotionEvent upEv = MotionEvent.obtain(0L, now[0], MotionEvent.ACTION_UP, 10f, 10f, 0);
            try { RamblerSpacebarTrigger.onKeyboardTouchEvent(upEv); } finally { upEv.recycle(); }
            assertTrue(finalCommitLatch.await(3, TimeUnit.SECONDS)); awaitSessionDone(); assertEquals(1, finalTranscripts.get());
        } finally { RamblerSpacebarTrigger.resetForTesting(); }
        RectF safe = new RectF(80f, 20f, 1000f, 680f);
        assertEquals(80, RamblerVoiceOrbRuntime.computeEdgeHandleLeftMargin(RamblerVoiceOrbRuntime.EDGE_DOCK_LEFT, safe, 1080, 36));
        assertEquals(964, RamblerVoiceOrbRuntime.computeEdgeHandleLeftMargin(RamblerVoiceOrbRuntime.EDGE_DOCK_RIGHT, safe, 1080, 36));
    }

    @Test public void offlineGateStudioDownloadPreservationAndInlineMenuEngineSelectorWork() throws Exception {
        assertTrue(RamblerEnhancementsSettings.OFFLINE_VOICE_MODE_PUBLIC); assertTrue(RamblerEnhancementsSettings.isOfflineVoiceAvailable(app));
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(false); assertFalse(RamblerEnhancementsSettings.isOfflineVoiceAvailable(app));
        ImeHarness h = harness(); assertFalse(HexInlineMenuView.show(h.service, null));
        Intent intent = new Intent(app, RamblerEnhancementsActivity.class).putExtra(RamblerEnhancementsActivity.EXTRA_SECTION, RamblerEnhancementsActivity.SECTION_OFFLINE_VOICE);
        ActivityController<RamblerEnhancementsActivity> lockedCtrl = Robolectric.buildActivity(RamblerEnhancementsActivity.class, intent).setup();
        idle(); String lockedText = collectVisibleText(lockedCtrl.get().findViewById(android.R.id.content));
        assertTrue(lockedText.contains("Coming soon")); assertFalse(lockedText.contains("Offline readiness"));
        lockedCtrl.pause().stop().destroy();

        RamblerEnhancementsSettings.setDeveloperOptionsEnabledForTesting(true); RamblerEnhancementsSettings.writeOfflineVoiceDevUnlocked(app, true);
        assertTrue(RamblerEnhancementsSettings.isOfflineVoiceAvailable(app)); HexOfflineSettings.writeEngine(app, HexOfflineSettings.ENGINE_HEX_WHISPER_BASE);
        File fakeNativeDir = Files.createTempDirectory("rambler-fake-native").toFile(), fakeLib = new File(fakeNativeDir, RamblerDirectAsrModelManager.NATIVE_LIBRARY_FILE);
        String savedNativeDir = app.getApplicationInfo().nativeLibraryDir;
        ApplicationInfo pkgInfo = Shadows.shadowOf(app.getPackageManager()).getInternalMutablePackageInfo(app.getPackageName()).applicationInfo;
        String savedPkgDir = pkgInfo != null ? pkgInfo.nativeLibraryDir : null;
        try {
            try (FileOutputStream fos = new FileOutputStream(fakeLib)) { fos.write(new byte[]{0x7F, 'E', 'L', 'F'}); }
            app.getApplicationInfo().nativeLibraryDir = fakeNativeDir.getAbsolutePath(); if (pkgInfo != null) pkgInfo.nativeLibraryDir = fakeNativeDir.getAbsolutePath();
            ActivityController<RamblerEnhancementsActivity> studioCtrl = Robolectric.buildActivity(RamblerEnhancementsActivity.class, intent).setup();
            RamblerEnhancementsActivity act = studioCtrl.get(); String studioText = collectVisibleText(act.findViewById(android.R.id.content));
            assertTrue(studioText.contains("Native runtime ready") && (studioText.contains("TinyASR, ONNX Runtime, Sherpa-ONNX & Whisper (arm64-v8a) ready.") || studioText.contains("Isolated worker error:")));
            assertTrue(studioText.contains("Download TinyASR Bangla (Bangla), Parakeet English (English & Mix), or Whisper Small (99 languages) below."));
            assertEquals(5, HexOfflineStudioSection.pickerEngineIds().length); idle();

            Constructor<?> ctor = Class.forName("dev.abotmaker.ramblerenhancements.HexOfflineStudioSection$StudioDownloadCallback")
                    .getDeclaredConstructor(Context.class, HexOfflineStudioSection.SafHost.class, RamblerEnhancementsActivity.class);
            ctor.setAccessible(true); AtomicInteger refreshCount = new AtomicInteger(0);
            HexOfflineStudioSection.SafHost dummyHost = new HexOfflineStudioSection.SafHost() {
                @Override public void launchImportHexWords() {} @Override public void launchExportHexWords() {}
                @Override public void refreshUi() { refreshCount.incrementAndGet(); }
            };
            ((RamblerDirectAsrModelManager.DownloadCallback) ctor.newInstance(app, dummyHost, act))
                    .onCompleted(RamblerOfflineModelCatalog.findPack(RamblerOfflineModelCatalog.PACK_SHOBDO_EAR), app.getFilesDir(), "sha256");
            idle(); assertEquals(HexOfflineSettings.ENGINE_HEX_WHISPER_BASE, HexOfflineSettings.snapshot(app).engine); assertEquals(1, refreshCount.get());
            studioCtrl.pause().stop().destroy();
        } finally {
            app.getApplicationInfo().nativeLibraryDir = savedNativeDir; if (pkgInfo != null) pkgInfo.nativeLibraryDir = savedPkgDir;
            fakeLib.delete(); fakeNativeDir.delete();
        }

        assertTrue(HexInlineMenuView.show(h.service, null));
        View menuOverlay = h.decorView.findViewWithTag(HexInlineMenuView.OVERLAY_TAG); assertNotNull(menuOverlay);
        ViewGroup engineRow = menuOverlay.findViewWithTag(HexInlineMenuView.TAG_ENGINE_ROW); assertNotNull(engineRow);
        assertTrue(collectVisibleText(engineRow).contains("Parakeet"));
        TextView parakeetChip = findTextExact(engineRow, "Parakeet"); assertNotNull(parakeetChip);
        parakeetChip.performClick(); assertEquals(HexOfflineSettings.ENGINE_PARAKEET_TDT, HexOfflineSettings.snapshot(app).engine);
    }

    @Test public void voiceTranslateLaaryUndoNoticeRatioGuardAndSheetGates() throws Exception {
        assertNull(RamblerVoiceTranslateRuntime.extractFinalVoiceTextFromLaaru(new FakeRealLaaru(Arrays.asList(new FakeRealLaaryToken("hello ", true, false), new FakeRealLaaryToken("wo", false, false)))));
        assertNull(RamblerVoiceTranslateRuntime.extractFinalVoiceTextFromLaaru(new FakeRealLaaru(Collections.singletonList(new FakeRealLaaryToken("hello", false, true)))));
        assertEquals("hello world", RamblerVoiceTranslateRuntime.extractFinalVoiceTextFromLaaru(new FakeRealLaaru(Arrays.asList(new FakeRealLaaryToken("hello ", true, false), new FakeRealLaaryToken("world", true, false)))));
        assertEquals("kemon acho", RamblerVoiceTranslateRuntime.extractFinalVoiceTextFromLaaru(new PackagePrivateLaaru(Arrays.asList(new PackagePrivateLaaryToken("kemon ", true, false), new PackagePrivateLaaryToken("acho", true, false)))));
        assertTrue(RamblerVoiceTranslateEngine.finalizeCloudOutput("How are you?", RamblerVoiceTranslateSettings.ENGINE_GEMINI_BYOK, "আমি", "bn", "en").ok);
        assertTrue(RamblerVoiceTranslateEngine.finalizeCloudOutput("How are you doing?", RamblerVoiceTranslateSettings.ENGINE_GEMINI_BYOK, "你好吗", "zh", "en").ok);

        RamblerVoiceTranslateEngine.TranslationResult rejPrefix = RamblerVoiceTranslateEngine.finalizeCloudOutput("Translation: Hola", RamblerVoiceTranslateSettings.ENGINE_GEMINI_BYOK, "Hello", "en", "es");
        assertFalse(rejPrefix.ok); assertEquals(RamblerVoiceTranslateEngine.REASON_LEAKAGE_REJECTED, rejPrefix.reason);
        RamblerVoiceTranslateEngine.TranslationResult rejChatter = RamblerVoiceTranslateEngine.finalizeCloudOutput(
                "Hola mundo, here is a super verbose assistant explanation that far exceeds five times the dictated utterance length!",
                RamblerVoiceTranslateSettings.ENGINE_OPENAI_BYOK, "Hello world", "en", "es");
        assertFalse(rejChatter.ok); assertEquals(RamblerVoiceTranslateEngine.REASON_LEAKAGE_REJECTED, rejChatter.reason);

        ImeHarness h = harness(); RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(true);
        RamblerEnhancementsSettings.writeVoiceTypingMode(app, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE);
        RamblerVoiceTranslateSettings.writeEnabled(app, true); RamblerVoiceTranslateSettings.writeEngine(app, RamblerVoiceTranslateSettings.ENGINE_OFFLINE_ONNX);
        RamblerVoiceTranslateSettings.writeSourceLang(app, "bn"); RamblerVoiceTranslateSettings.writeTargetLang(app, "en");
        RamblerVoiceTranslateEngine.setOfflineBackend(new RamblerVoiceTranslateEngine.OfflineTranslatorBackend() {
            @Override public boolean isPairSupported(Context c, String s, String t) { return true; }
            @Override public String translate(Context c, String text, String s, String t) { return "I am well."; }
        });
        assertEquals("I am well.", RamblerVoiceTranslateRuntime.translateForOfflineCommit(app, h.editorInfo, "আমি ভালো আছি।", HexOfflineSettings.snapshot(app)));
        h.ic.commitText("I am well.", 1); ShadowToast.reset(); assertTrue(RamblerVoiceTranslateRuntime.revertPendingUndo(h.service));
        assertEquals(RamblerVoiceTranslateRuntime.UNDO_CONFIRMED_NOTICE, RamblerVoiceTranslateRuntime.readLastStatusNotice());
        assertEquals(RamblerVoiceTranslateRuntime.UNDO_CONFIRMED_NOTICE, ShadowToast.getTextOfLatestToast());

        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(false); RamblerVoiceTranslateSettings.writeEnabled(app, false);
        RamblerVoiceTranslateSettings.writeEngine(app, RamblerVoiceTranslateSettings.ENGINE_AUTO);
        RamblerVoiceTranslateRuntime.clearLastStatusNotice();
        assertFalse(RamblerVoiceTranslateStripOverlay.shouldShowOverlayPill(app));
        assertTrue(RamblerVoiceTranslateSheet.show(h.service));
        View sheetOverlay = h.decorView.findViewWithTag(RamblerVoiceTranslateSheet.SHEET_OVERLAY_TAG); assertNotNull(sheetOverlay);
        String lockedSheet = collectVisibleText(sheetOverlay);
        assertTrue(lockedSheet.contains("Google Translate") && lockedSheet.contains("On-Device NMT (Coming soon)") && lockedSheet.contains("Settings"));
        assertTrue(lockedSheet.contains("Active: Google Translate"));

        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(true); RamblerVoiceTranslateSettings.writeEnabled(app, true);
        RamblerVoiceTranslateSettings.writeEngine(app, RamblerVoiceTranslateSettings.ENGINE_OFFLINE_ONNX);
        RamblerVoiceTranslateRuntime.notifySettingsChanged(); idle();
        String nmtSheet = collectVisibleText(h.decorView.findViewWithTag(RamblerVoiceTranslateSheet.SHEET_OVERLAY_TAG));
        assertTrue(nmtSheet.contains("Settings") && nmtSheet.contains("Active: On-Device NMT"));
        RamblerVoiceTranslateSheet.dismiss(); assertFalse(RamblerVoiceTranslateSheet.isShowing());
        RamblerVoiceTranslateStripOverlay.onInputViewStarted(h.service); RamblerVoiceOrbRuntime.enterFloatingMode(app); idle();
        RamblerVoiceTranslateStripOverlay.sync(h.service); assertNull(h.decorView.findViewWithTag(RamblerVoiceTranslateStripOverlay.PILL_TAG));

        // Cross-language atomic swap permits wide length ratios while failing closed on caret move or selection.
        RecInputConn swapIc = new RecInputConn(new View(app), "Thank you very much");
        assertTrue(RamblerByokCleanupEngine.applyAtomicTextSwap(swapIc, "Thank you very much", "ধন্যবাদ"));
        assertEquals("ধন্যবাদ", swapIc.committed.toString());
        RecInputConn expandIc = new RecInputConn(new View(app), "Hi");
        assertTrue(RamblerByokCleanupEngine.applyAtomicTextSwap(expandIc, "Hi", "হ্যালো কেমন আছেন"));
        assertEquals("হ্যালো কেমন আছেন", expandIc.committed.toString());
        RecInputConn movedIc = new RecInputConn(new View(app), "Different text");
        assertFalse(RamblerByokCleanupEngine.applyAtomicTextSwap(movedIc, "Hi", "হ্যালো"));
        RecInputConn selIc = new RecInputConn(new View(app), "Hi"); selIc.selected = "Hi";
        assertFalse(RamblerByokCleanupEngine.applyAtomicTextSwap(selIc, "Hi", "হ্যালো"));
    }

    private static byte[] buildWav(int fmt, int channels, int sampleRate, int bps, short[] pcm, byte[] extraChunkId, byte[] extraPayload) throws IOException {
        int extraLen = (extraChunkId != null && extraPayload != null) ? (8 + extraPayload.length + (extraPayload.length & 1)) : 0;
        int dataBytes = pcm.length * 2;
        int riffSize = 4 + 24 + extraLen + 8 + dataBytes;
        ByteBuffer bb = ByteBuffer.allocate(8 + riffSize).order(ByteOrder.LITTLE_ENDIAN);
        bb.put("RIFF".getBytes(StandardCharsets.US_ASCII)).putInt(riffSize).put("WAVE".getBytes(StandardCharsets.US_ASCII));
        bb.put("fmt ".getBytes(StandardCharsets.US_ASCII)).putInt(16).putShort((short) fmt).putShort((short) channels)
                .putInt(sampleRate).putInt(sampleRate * channels * (bps / 8)).putShort((short) (channels * (bps / 8))).putShort((short) bps);
        if (extraLen > 0) {
            bb.put(extraChunkId).putInt(extraPayload.length).put(extraPayload);
            if ((extraPayload.length & 1) != 0) bb.put((byte) 0);
        }
        bb.put("data".getBytes(StandardCharsets.US_ASCII)).putInt(dataBytes);
        for (short s : pcm) bb.putShort(s);
        return bb.array();
    }

    @Test public void offlineSelfTestWavParserConfinementAndJsonOutput() throws Exception {
        short[] expected = {0, 1234, -5678, 32767, -32768};
        assertArrayEquals(expected, RamblerEnhancementsActivity.parseWavPcm16(buildWav(1, 1, 16000, 16, expected, null, null)));
        assertArrayEquals(expected, RamblerEnhancementsActivity.parseWavPcm16(
                buildWav(1, 1, 16000, 16, expected, "JUNK".getBytes(StandardCharsets.US_ASCII), new byte[]{1, 2, 3})));
        assertArrayEquals(expected, RamblerEnhancementsActivity.parseWavPcm16(
                buildWav(1, 1, 16000, 16, expected, "LIST".getBytes(StandardCharsets.US_ASCII), "INFOtest".getBytes(StandardCharsets.US_ASCII))));

        int[][] badHeaders = {{3, 1, 16000, 16}, {1, 2, 16000, 16}, {1, 1, 44100, 16}, {1, 1, 16000, 8}};
        for (int[] bh : badHeaders) {
            try { RamblerEnhancementsActivity.parseWavPcm16(buildWav(bh[0], bh[1], bh[2], bh[3], expected, null, null)); fail("Expected IOException for bad header"); }
            catch (IOException ignored) {}
        }
        try { RamblerEnhancementsActivity.parseWavPcm16(new byte[]{1, 2, 3}); fail("Expected IOException for short header"); }
        catch (IOException ignored) {}

        File filesDir = app.getFilesDir();
        File okFile = RamblerEnhancementsActivity.resolveConfinedFile(filesDir, "sub/selftest.json");
        assertTrue(okFile.getCanonicalPath().startsWith(filesDir.getCanonicalPath() + File.separator));
        for (String badPath : new String[]{"", "../escape.json", "sub/../../escape.json", "/etc/passwd"}) {
            try { RamblerEnhancementsActivity.resolveConfinedFile(filesDir, badPath); fail("Expected confinement rejection for: " + badPath); }
            catch (IOException ignored) {}
        }

        String outRel = "offline-selftest-unit.json";
        File outFile = new File(filesDir, outRel);
        if (outFile.exists()) outFile.delete();
        try {
            JSONObject res = RamblerEnhancementsActivity.runOfflineSelfTestSync(app, null, "auto", "en", null, null, outRel);
            assertTrue(outFile.isFile());
            JSONObject disk = new JSONObject(RamblerIo.readUtf8(outFile, 64 * 1024));
            for (String key : new String[]{"ok", "ping", "packId", "engine", "language", "sampleCount", "asrMs", "rawTranscript", "formattedTranscript", "translatedText", "translateMs", "error"}) {
                assertTrue("Missing key: " + key, res.has(key) && disk.has(key));
            }
            assertEquals("en", disk.getString("language"));
            assertEquals(0, disk.getInt("sampleCount"));
            JSONObject escaped = RamblerEnhancementsActivity.runOfflineSelfTestSync(app, null, "auto", "en", null, null, "../escape-selftest.json");
            assertFalse(escaped.getBoolean("ok"));
            assertFalse(new File(filesDir.getParentFile(), "escape-selftest.json").exists());
        } finally { if (outFile.exists()) outFile.delete(); }
    }

    @Test public void headerBarAndStripPillMountOnDecorAndModalSheetsExpandTouchableInsets() {
        enableOfflineMic();
        final int headerId = 0x7f0b7101, leftId = 0x7f0b7102, rightId = 0x7f0b7103;
        final String pkg = app.getPackageName();
        Resources baseRes = app.getResources();
        final Resources fakeRes = new Resources(baseRes.getAssets(), baseRes.getDisplayMetrics(), baseRes.getConfiguration()) {
            @Override public int getIdentifier(String name, String defType, String defPackage) {
                if ("id".equals(defType) && pkg.equals(defPackage)) {
                    if ("keyboard_header_view_holder".equals(name)) return headerId;
                    if ("key_pos_header_access_points_menu".equals(name)) return leftId;
                    if ("key_pos_header_power_key".equals(name)) return rightId;
                }
                return super.getIdentifier(name, defType, defPackage);
            }
        };
        FrameLayout decor = new FrameLayout(app) { @Override public Resources getResources() { return fakeRes; } };
        LinearLayout col = new LinearLayout(app); col.setOrientation(LinearLayout.VERTICAL);
        View topSpacer = new View(app);
        FrameLayout headerHolder = new FrameLayout(app) {
            @Override public boolean dispatchTouchEvent(MotionEvent ev) { return false; }
        };
        headerHolder.setId(headerId);
        View leftSlot = new View(app); leftSlot.setId(leftId);
        View rightSlot = new View(app); rightSlot.setId(rightId);
        headerHolder.addView(leftSlot, new FrameLayout.LayoutParams(120, 120, Gravity.START | Gravity.TOP));
        headerHolder.addView(rightSlot, new FrameLayout.LayoutParams(120, 120, Gravity.END | Gravity.TOP));
        col.addView(topSpacer, new LinearLayout.LayoutParams(1080, 120));
        col.addView(headerHolder, new LinearLayout.LayoutParams(1080, 120));
        decor.addView(col, new FrameLayout.LayoutParams(1080, 1920));
        layoutView(decor, 1080, 1920);

        FakeImeService svc = Robolectric.buildService(FakeImeService.class).create().get();
        svc.dialog = new android.app.Dialog(app) { @Override public Window getWindow() { return new ForwardingWindow(app, super.getWindow(), decor); } };
        svc.ic = new RecInputConn(topSpacer, ""); svc.editorInfo = textEditor(null);
        RamblerVoiceOrbRuntime.onInputViewStarted(svc, svc.editorInfo);
        RamblerOfflineVoiceController.onInputViewStarted(svc);
        RamblerVoiceTranslateSettings.writeBoolean(app, RamblerVoiceTranslateSettings.PREF_KEY_UNDER_STRIP_BUTTON, true);
        RamblerVoiceTranslateStripOverlay.onInputViewStarted(svc); idle(120L);
        assertFalse(RamblerVoiceTranslateStripOverlay.shouldShowOverlayPill(app));
        assertNull(decor.findViewWithTag(RamblerVoiceTranslateStripOverlay.PILL_TAG));

        RamblerVoiceTranslateSettings.writeEnabled(app, true);
        RamblerVoiceTranslateStripOverlay.sync(svc);
        assertFalse(RamblerVoiceTranslateStripOverlay.shouldShowOverlayPill(app));
        assertNull(decor.findViewWithTag(RamblerVoiceTranslateStripOverlay.PILL_TAG));
        assertNull(headerHolder.findViewWithTag(RamblerVoiceTranslateStripOverlay.PILL_TAG));

        AtomicInteger menuClicks = new AtomicInteger(), cancelClicks = new AtomicInteger(), stopClicks = new AtomicInteger();
        RamblerOfflineHeaderBarHost host = new RamblerOfflineHeaderBarHost();
        assertTrue(host.attach(svc, new RamblerOfflineHeaderBarHost.Listener() {
            @Override public void onCancelClicked() { cancelClicks.incrementAndGet(); }
            @Override public void onMenuClicked() { menuClicks.incrementAndGet(); }
            @Override public void onTranslateChipClicked() {}
            @Override public void onStopClicked() { stopClicks.incrementAndGet(); }
        }));
        View wrapper = decor.findViewWithTag(RamblerOfflineHeaderBarHost.OVERLAY_TAG);
        assertNotNull(wrapper); assertSame(decor, wrapper.getParent()); assertFalse(wrapper.isClickable());
        assertEquals(View.GONE, wrapper.getVisibility());
        assertNull(headerHolder.findViewWithTag(RamblerOfflineHeaderBarHost.OVERLAY_TAG));
        assertNull(decor.findViewWithTag(RamblerVoiceTranslateStripOverlay.PILL_TAG));

        HexOfflineSettings.writeBoolean(app, HexOfflineSettings.PREF_KEY_VOICE_ONLY_BAR, false);
        host.refreshFromSettings();
        assertEquals(View.VISIBLE, wrapper.getVisibility());
        LinearLayout row = host.getOverlayRowForTesting();
        FrameLayout.LayoutParams rlp = (FrameLayout.LayoutParams) row.getLayoutParams();
        assertEquals(120, rlp.topMargin); assertTrue(rlp.leftMargin > 120);
        assertTrue(rlp.width > 0 && rlp.width < 1080 - 240); assertEquals(120, rlp.height);
        host.getStatusViewForTesting().performClick(); host.getCancelButtonForTesting().performClick(); host.getStopButtonForTesting().performClick();
        assertEquals(1, menuClicks.get()); assertEquals(1, cancelClicks.get()); assertEquals(1, stopClicks.get());

        host.detach();
        assertNull(decor.findViewWithTag(RamblerVoiceTranslateStripOverlay.PILL_TAG));
        RamblerVoiceOrbRuntime.enterFloatingMode(app); idle();
        assertNull(decor.findViewWithTag(RamblerVoiceTranslateStripOverlay.PILL_TAG));
        RamblerVoiceOrbRuntime.exitFloatingMode(); idle();
        assertNull(decor.findViewWithTag(RamblerVoiceTranslateStripOverlay.PILL_TAG));

        assertTrue(RamblerVoiceTranslateSheet.show(svc));
        RamblerVoiceTranslateSettings.writeEnabled(app, false);
        RamblerVoiceTranslateSettings.writeEnabled(app, true);
        RamblerVoiceTranslateRuntime.notifySettingsChanged(); idle();
        assertNull(decor.findViewWithTag(RamblerVoiceTranslateStripOverlay.PILL_TAG));
        RamblerVoiceTranslateSheet.dismiss(); idle(200L);
        assertNull(decor.findViewWithTag(RamblerVoiceTranslateStripOverlay.PILL_TAG));

        assertTrue(HexInlineMenuView.show(svc, null));
        InputMethodService.Insets shownInsets = new InputMethodService.Insets();
        shownInsets.contentTopInsets = 1500; shownInsets.visibleTopInsets = 1500;
        shownInsets.touchableInsets = InputMethodService.Insets.TOUCHABLE_INSETS_CONTENT;
        RamblerVoiceOrbRuntime.adjustComputeInsets(svc, shownInsets);
        assertEquals(1500, shownInsets.contentTopInsets); assertEquals(1500, shownInsets.visibleTopInsets);
        assertEquals(InputMethodService.Insets.TOUCHABLE_INSETS_REGION, shownInsets.touchableInsets);
        assertEquals(new Rect(0, 0, 1080, 1920), RamblerVoiceOrbRuntime.getLastTouchableBoundsForTesting());

        HexInlineMenuView.dismiss();
        InputMethodService.Insets closedInsets = new InputMethodService.Insets();
        closedInsets.contentTopInsets = 1500; closedInsets.visibleTopInsets = 1500;
        closedInsets.touchableInsets = InputMethodService.Insets.TOUCHABLE_INSETS_CONTENT;
        RamblerVoiceOrbRuntime.adjustComputeInsets(svc, closedInsets);
        assertEquals(InputMethodService.Insets.TOUCHABLE_INSETS_CONTENT, closedInsets.touchableInsets);
    }

    @Test public void keyboardAlignedEffectiveLanguageAndEngineSwitchDynamically() {
        HexOfflineSettings.Snapshot autoCfg = new HexOfflineSettings.Snapshot(
                HexOfflineSettings.STYLE_POLISHED, HexOfflineSettings.LANG_AUTO, List.of("auto", "bn", "en"),
                HexOfflineSettings.ENGINE_AUTO, true, HexOfflineSettings.HEDGE_CONSERVATIVE, true, true, true, true, true,
                HexOfflineSettings.CASE_SENTENCE, false, "", false, 400, 2500, true, true, true);
        HexOfflineSettings.Snapshot parakeetAutoCfg = new HexOfflineSettings.Snapshot(
                HexOfflineSettings.STYLE_POLISHED, HexOfflineSettings.LANG_AUTO, List.of("auto", "bn", "en"),
                HexOfflineSettings.ENGINE_PARAKEET_TDT, true, HexOfflineSettings.HEDGE_CONSERVATIVE, true, true, true, true, true,
                HexOfflineSettings.CASE_SENTENCE, false, "", false, 400, 2500, true, true, true);
        HexOfflineSettings.Snapshot zipAutoCfg = new HexOfflineSettings.Snapshot(
                HexOfflineSettings.STYLE_POLISHED, HexOfflineSettings.LANG_AUTO, List.of("auto", "bn", "en"),
                HexOfflineSettings.ENGINE_ZIPFORMER_BN, true, HexOfflineSettings.HEDGE_CONSERVATIVE, true, true, true, true, true,
                HexOfflineSettings.CASE_SENTENCE, false, "", false, 400, 2500, true, true, true);
        HexOfflineSettings.Snapshot whisperAutoCfg = new HexOfflineSettings.Snapshot(
                HexOfflineSettings.STYLE_POLISHED, HexOfflineSettings.LANG_AUTO, List.of("auto", "bn", "en"),
                HexOfflineSettings.ENGINE_HEX_WHISPER_SMALL, true, HexOfflineSettings.HEDGE_CONSERVATIVE, true, true, true, true, true,
                HexOfflineSettings.CASE_SENTENCE, false, "", false, 400, 2500, true, true, true);
        HexOfflineSettings.Snapshot lockedBnZipCfg = new HexOfflineSettings.Snapshot(
                HexOfflineSettings.STYLE_POLISHED, "bn", List.of("bn", "en"),
                HexOfflineSettings.ENGINE_ZIPFORMER_BN, true, HexOfflineSettings.HEDGE_CONSERVATIVE, true, true, true, true, true,
                HexOfflineSettings.CASE_SENTENCE, false, "", false, 400, 2500, true, true, true);

        final RamblerVoiceOrbLanguageBridge.LanguageOption[] active = new RamblerVoiceOrbLanguageBridge.LanguageOption[1];
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(new RamblerVoiceOrbLanguageBridge.Backend() {
            @Override public List<RamblerVoiceOrbLanguageBridge.LanguageOption> getEnabledLanguages(Context c) { return Collections.emptyList(); }
            @Override public RamblerVoiceOrbLanguageBridge.LanguageOption getActiveLanguage(Context c) { return active[0]; }
            @Override public boolean switchTo(Context c, RamblerVoiceOrbLanguageBridge.LanguageOption o) { return false; }
            @Override public boolean openNativeVoiceToolbar(Context c) { return false; }
            @Override public boolean exitNativeVoiceToolbar(Context c) { return false; }
        });
        try {
            active[0] = new RamblerVoiceOrbLanguageBridge.LanguageOption(null, "EN", "English", "en-US", "qwerty", true);
            assertEquals("en", RamblerOfflineVoiceController.resolveEffectiveLanguage(app, autoCfg));
            assertEquals(3, com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix.currentLayout3());

            active[0] = new RamblerVoiceOrbLanguageBridge.LanguageOption(null, "বাংলা", "Bangla", "bn-BD", "bengali_bangladesh", true);
            assertEquals("bn", RamblerOfflineVoiceController.resolveEffectiveLanguage(app, autoCfg));
            assertEquals(1, com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix.currentLayout3());

            active[0] = new RamblerVoiceOrbLanguageBridge.LanguageOption(null, "abc→বাং", "Bangla (abc)", "bn-XU", "bengali_transliteration", true);
            assertEquals("bn", RamblerOfflineVoiceController.resolveEffectiveLanguage(app, autoCfg));
            assertEquals(2, com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix.currentLayout3());

            active[0] = new RamblerVoiceOrbLanguageBridge.LanguageOption(null, "EN", "English", "en-US", "qwerty", false);
            assertEquals("bn", RamblerOfflineVoiceController.resolveEffectiveLanguage(app, autoCfg));
            assertEquals(2, GboardRamblerScriptFix.currentLayout3());
            assertEquals(2, GboardRamblerScriptFix.classifyLayout3("bn_BD", "bn-XU", 0));
            assertEquals(2, GboardRamblerScriptFix.classifyLayout3("bn_XU", "", 0));
            assertEquals(3, GboardRamblerScriptFix.classifyLayout3("bn_XA", "bn-XA", 0));

            active[0] = new RamblerVoiceOrbLanguageBridge.LanguageOption(null, "ES", "Spanish", "es-ES", "qwerty", true);
            assertEquals("es", RamblerOfflineVoiceController.resolveEffectiveLanguage(app, autoCfg));
            assertEquals(3, com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix.currentLayout3());
        } finally {
            RamblerVoiceOrbLanguageBridge.setBackendForTesting(null);
            com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix.setActiveGboardKeyboard(null, null);
        }

        assertEquals(HexOfflineSettings.ENGINE_AUTO, RamblerOfflineVoiceController.resolveEffectiveEngine(parakeetAutoCfg, "bn"));
        assertEquals(HexOfflineSettings.ENGINE_PARAKEET_TDT, RamblerOfflineVoiceController.resolveEffectiveEngine(parakeetAutoCfg, "en"));
        assertEquals(HexOfflineSettings.ENGINE_AUTO, RamblerOfflineVoiceController.resolveEffectiveEngine(zipAutoCfg, "en"));
        assertEquals(HexOfflineSettings.ENGINE_ZIPFORMER_BN, RamblerOfflineVoiceController.resolveEffectiveEngine(zipAutoCfg, "bn"));
        assertEquals(HexOfflineSettings.ENGINE_HEX_WHISPER_SMALL, RamblerOfflineVoiceController.resolveEffectiveEngine(whisperAutoCfg, "bn"));
        assertEquals(HexOfflineSettings.ENGINE_ZIPFORMER_BN, RamblerOfflineVoiceController.resolveEffectiveEngine(lockedBnZipCfg, "en"));
    }

    @Test public void mixedLoansPreserveBanglaSuffixesAndAvoidNativeHomographs() {
        assertEquals("আজকে office এই নতুন project নিয়ে meeting আছে, final file টা email করে দিও।",
                GboardRamblerLoanSpell.restoreOfflineMixedLoans("আজকে অফিসেই নতুন প্রজেক্ট নিয়ে meeting আছে, ফাইনাল ফাইলটা ইমেইল করে দিও।"));
        assertEquals("বাংলা বাংলাদেশ কল বাস কার ওকে নাও কথা", GboardRamblerLoanSpell.restoreOfflineMixedLoans("বাংলা বাংলাদেশ কল বাস কার ওকে নাও কথা"));
        assertEquals("report এর link টা আর message গুলো", GboardRamblerLoanSpell.restoreOfflineMixedLoans("রিপোর্টের লিংকটা আর মেসেজগুলো"));
    }

    @Test public void mixedFormattingKeepsSessionLayoutAfterKeyboardSwitch() {
        GboardRamblerScriptFixSettings.setBanglaDigitsEnabled(app, true);
        GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "bengali_bangladesh");
        try {
            String mixed = RamblerOfflineVoiceController.formatOfflineTranscript(app, null, HexOfflineSettings.Snapshot.defaults(),
                    "bn", "আজকে meeting 25 মিনিট", false, 2).formattedText;
            assertTrue(mixed, mixed.contains("meeting") && mixed.contains("25"));
            assertEquals(1, GboardRamblerScriptFix.currentLayout3());
        } finally { GboardRamblerScriptFix.setActiveGboardKeyboard(null, null); }
    }

    @SuppressWarnings("unused") static final class PackagePrivateLaaryToken {
        final String c; final boolean d, e;
        PackagePrivateLaaryToken(String c, boolean d, boolean e) { this.c = c; this.d = d; this.e = e; }
    }
    @SuppressWarnings("unused") static final class PackagePrivateLaaru {
        final List<PackagePrivateLaaryToken> b;
        PackagePrivateLaaru(List<PackagePrivateLaaryToken> b) { this.b = b; }
    }
}
