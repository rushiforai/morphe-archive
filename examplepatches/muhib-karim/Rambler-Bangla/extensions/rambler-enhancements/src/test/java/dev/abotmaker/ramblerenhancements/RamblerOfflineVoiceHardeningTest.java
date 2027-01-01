package dev.abotmaker.ramblerenhancements;

import static dev.abotmaker.ramblerenhancements.RamblerTestFixtures.*;
import static org.junit.Assert.*;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.inputmethodservice.InputMethodService;
import android.os.*;
import android.text.InputType;
import android.view.View;
import android.view.inputmethod.*;
import android.widget.*;
import com.k2fsa.sherpa.onnx.*;
import java.io.*;
import java.lang.reflect.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import org.junit.*;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.*;
import org.robolectric.shadows.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerOfflineVoiceHardeningTest {
    @Rule public final TemporaryFolder tmp = new TemporaryFolder();
    private Application app;

    private void cleanState() {
        ShadowToast.reset(); ShadowStatFs.reset();
        RamblerOfflineVoiceBackendClient.getInstance().resetBindingForTesting(app);
        RamblerOfflineInferenceService.setTranslateDelegate(null); resetAllRuntimes(app); RamblerFlagRuntime.seedApplicationContext(app);
        for (String id : new String[]{RamblerOfflineModelCatalog.PACK_SHOBDO_EAR, RamblerOfflineModelCatalog.PACK_SILERO_VAD, RamblerOfflineModelCatalog.PACK_NMT_BN_EN}) RamblerDirectAsrModelManager.deletePack(app, id);
    }

    @Before public void setUp() { app = RuntimeEnvironment.getApplication(); cleanState(); }
    @After public void tearDown() { cleanState(); }
    private static void assertIse(Runnable r) { assertThrows(IllegalStateException.class, r); }

    @Test public void offlineRecognizerAndVadThrowIllegalStateExceptionOnZeroPtr() {
        assertEquals(42L, OfflineRecognizer.requireCreatedPtr(42L)); assertEquals(42L, Vad.requireCreatedPtr(42L));
        assertIse(() -> OfflineRecognizer.requireCreatedPtr(0L)); assertIse(() -> Vad.requireCreatedPtr(0L));
        OfflineRecognizer rec = OfflineRecognizer.createUninitializedForTesting(); OfflineStream zs = new OfflineStream(0L);
        assertIse(() -> zs.acceptWaveform(new float[8], 16000)); assertIse(() -> zs.setOption("k", "v")); assertIse(() -> zs.getOption("k"));
        assertIse(rec::createStream); assertIse(() -> rec.createStream("hotword")); assertIse(() -> rec.decode(zs));
        assertIse(() -> rec.getResult(zs)); assertIse(() -> rec.setConfig(new OfflineRecognizerConfig())); rec.release();
        Vad vad = Vad.createUninitializedForTesting();
        assertIse(() -> vad.compute(new float[8])); assertIse(() -> vad.acceptWaveform(new float[8]));
        assertIse(vad::empty); assertIse(vad::pop); assertIse(vad::front); assertIse(vad::clear);
        assertIse(vad::isSpeechDetected); assertIse(vad::reset); assertIse(vad::flush); vad.release();
    }

    @Test public void backendClientTranslateFallbackAvoidsNpeAndReusesServiceHolder() throws Exception {
        installStubPack(app, RamblerOfflineModelCatalog.PACK_NMT_BN_EN);
        RamblerOfflineVoiceBackendClient client = RamblerOfflineVoiceBackendClient.getInstance();
        try { client.translate(app, "\u0986\u09AE\u09BF", "bn", "en"); fail("Expected IllegalStateException"); }
        catch (IllegalStateException expected) { assertTrue(expected.getMessage().contains("Native runtime load failed")); }
        AtomicInteger calls = new AtomicInteger(0);
        RamblerOfflineInferenceService.setTranslateDelegate((c, p, t, s, d) -> { assertNotNull(c); assertNotNull(c.getFilesDir()); return "translated-" + calls.incrementAndGet(); });
        assertEquals("translated-1", client.translate(app, "\u0986\u09AE\u09BF", "bn", "en"));
        RamblerOfflineInferenceService first = client.peekFallbackServiceForTesting(); assertNotNull(first);
        assertEquals("translated-2", client.translate(app, "\u09A4\u09C1\u09AE\u09BF", "bn", "en"));
        assertSame(first, client.peekFallbackServiceForTesting());
    }

    @Test public void ensureBoundGuardsMainThreadAndReleasesLatchOnNullOrDeadBinding() throws Exception {
        RamblerOfflineVoiceBackendClient client = RamblerOfflineVoiceBackendClient.getInstance(); AtomicInteger unbinds = new AtomicInteger(0);
        Context pending = new ContextWrapper(app) {
            @Override public Context getApplicationContext() { return this; }
            @Override public boolean bindService(Intent s, ServiceConnection c, int f) { return true; }
            @Override public void unbindService(ServiceConnection c) { unbinds.incrementAndGet(); }
        };
        long t0 = System.currentTimeMillis(); assertNull(client.ensureBound(pending)); assertTrue((System.currentTimeMillis() - t0) < 1_000L);
        client.resetBindingForTesting(pending); assertEquals(1, unbinds.get());

        ExecutorService bg = Executors.newSingleThreadExecutor(), caller = Executors.newSingleThreadExecutor();
        try {
            for (boolean useNull : new boolean[]{true, false}) {
                Context ctx = new ContextWrapper(app) {
                    @Override public Context getApplicationContext() { return this; }
                    @Override public boolean bindService(Intent s, ServiceConnection c, int f) {
                        bg.submit(() -> { try { Thread.sleep(20L); } catch (InterruptedException ignored) {} ComponentName cn = new ComponentName(app, RamblerOfflineInferenceService.class); if (useNull) c.onNullBinding(cn); else c.onBindingDied(cn); });
                        return true;
                    }
                    @Override public void unbindService(ServiceConnection c) { unbinds.incrementAndGet(); }
                };
                long t = System.currentTimeMillis(); assertNull(caller.submit(() -> client.ensureBound(ctx)).get(2_000L, TimeUnit.MILLISECONDS));
                assertTrue((System.currentTimeMillis() - t) < 1_500L); client.resetBindingForTesting(ctx);
            }
            assertTrue(unbinds.get() >= 3);
            installStubPack(app, RamblerOfflineModelCatalog.PACK_NMT_BN_EN);
            Binder live = RamblerOfflineIpc.createServerBinder(new RamblerOfflineIpc.ServiceHandler() {
                @Override public String onPing() { return "{\"ok\":true}"; }
                @Override public void onBeginAudio(String id) {} @Override public void onAppendAudio(String id, byte[] p) {}
                @Override public String onTranscribe(String s, String p, String l, boolean pa, boolean v) { return ""; }
                @Override public void onEndAudio(String id) {} @Override public void onUnloadIdle() {}
                @Override public String onTranslateOffline(String p, String txt, String s, String d) { return "Recovered translation"; }
            });
            IBinder dead = new DeadTestBinder(); AtomicInteger bindCnt = new AtomicInteger(0);
            Context retry = new ContextWrapper(app) {
                @Override public Context getApplicationContext() { return this; }
                @Override public boolean bindService(Intent s, ServiceConnection c, int f) { IBinder b = bindCnt.incrementAndGet() == 1 ? dead : live; bg.submit(() -> c.onServiceConnected(new ComponentName(app, RamblerOfflineInferenceService.class), b)); return true; }
                @Override public void unbindService(ServiceConnection c) { unbinds.incrementAndGet(); }
            };
            assertEquals("Recovered translation", caller.submit(() -> client.translate(retry, "\u0986\u09AE\u09BF", "bn", "en")).get(3_000L, TimeUnit.MILLISECONDS));
            assertEquals(2, bindCnt.get()); client.resetBindingForTesting(retry);
        } finally { caller.shutdownNow(); bg.shutdownNow(); }
        RamblerOfflineVoiceBackendClient.prewarmAsync(null); RamblerOfflineVoiceBackendClient.prewarmAsync(app);
    }

    @Test public void sileroVadStampDetectsChangesAndSherpaResolverThrowsFileNotFound() throws Exception {
        File vadDir = tmp.newFolder("vad-pack"), vad = new File(vadDir, "silero_vad.int8.onnx");
        assertEquals("", RamblerOfflineInferenceService.computeVadStamp(null)); assertEquals("", RamblerOfflineInferenceService.computeVadStamp(vad));
        writeUtf8(vad, "VAD_V1"); String st1 = RamblerOfflineInferenceService.computeVadStamp(vad); assertFalse(st1.isEmpty());
        writeUtf8(vad, "VAD_V2_LONGER"); assertNotEquals(st1, RamblerOfflineInferenceService.computeVadStamp(vad));

        File modelDir = tmp.newFolder("whisper-dir");
        try { RamblerSherpaAsrEngine.resolveFirstExisting(modelDir, "tiny-encoder.int8.onnx", "encoder.int8.onnx"); fail(); }
        catch (FileNotFoundException e) { assertTrue(e.getMessage().contains("tiny-encoder.int8.onnx")); }
        assertTrue(new File(modelDir, "tiny-encoder.int8.onnx").createNewFile());
        try { RamblerSherpaAsrEngine.resolveFirstExisting(modelDir, "tiny-encoder.int8.onnx"); fail(); }
        catch (FileNotFoundException e) { assertTrue(e.getMessage().contains("tiny-encoder.int8.onnx")); }
        File alt = new File(modelDir, "encoder.int8.onnx"); writeUtf8(alt, "ONNX");
        assertEquals(alt.getAbsolutePath(), RamblerSherpaAsrEngine.resolveFirstExisting(modelDir, "tiny-encoder.int8.onnx", "encoder.int8.onnx"));
        for (String[] c : new String[][]{{"bn", "auto"}, {"en-US", "en"}, {"zh-CN", "zh"}, {"ja", "ja"}, {"ko", "ko"}, {"yue", "yue"}, {null, "auto"}}) assertEquals(c[1], RamblerSherpaAsrEngine.clampSenseVoiceLanguage(c[0]));
    }

    @Test public void nativeLoaderMaterializesWithLockReadOnlyAndWarmStampSkip() throws Exception {
        byte[] raw = "ELF-NATIVE-LIB-PAYLOAD".getBytes(StandardCharsets.UTF_8), gz = gzip(raw); String sha = RamblerDirectAsrModelManager.sha256Hex(raw);
        File dir = tmp.newFolder("abi-arm64"), out = RamblerOfflineNativeLoader.materializeLibraryToDir(dir, () -> new ByteArrayInputStream(gz), "libtest.so", sha);
        assertTrue(out.isFile() && !out.canWrite() && new File(dir, "libtest.so.verified").isFile() && new File(dir, ".extract.lock").exists());
        for (File f : dir.listFiles()) assertFalse(f.getName().endsWith(".tmp"));
        File warm = RamblerOfflineNativeLoader.materializeLibraryToDir(dir, () -> { throw new AssertionError("Should skip on warm stamp"); }, "libtest.so", sha);
        assertEquals(out.getAbsolutePath(), warm.getAbsolutePath());
        File stamp = new File(dir, "libtest.so.verified"); writeUtf8(stamp, "0:0:deadbeef\n");
        File repaired = RamblerOfflineNativeLoader.materializeLibraryToDir(dir, () -> new ByteArrayInputStream(gz), "libtest.so", sha);
        assertTrue(repaired.isFile() && RamblerOfflineNativeLoader.matchesVerifiedStamp(repaired, stamp, sha));
    }

    @Test public void audioBufferIsAtLeastTwoSecondsAndShobdoTailRoundsUp() {
        assertEquals(64_000, RamblerDirectAsrEngine.computeRecorderBufferBytes(1280, 16_000));
        assertEquals(80_000, RamblerDirectAsrEngine.computeRecorderBufferBytes(40_000, 16_000));
        for (int[] s : new int[][]{{0, 0}, {1, 1}, {8, 1}, {9, 2}, {33, 5}}) assertEquals(s[1], RamblerShobdoEarEngine.computeExpectedOutputSteps(s[0]));
    }

    @Test public void modelManagerEnforcesStatFsSpaceCheckAndAutoFetchesSileroVad() throws Exception {
        File modelsRoot = RamblerDirectAsrModelManager.getModelsRootDir(app); assertTrue(modelsRoot.exists() || modelsRoot.mkdirs());
        byte[] shobdoZip = buildZip("shobdo-ear-fc22-int8.onnx", "EAR_ONNX".getBytes(StandardCharsets.UTF_8), "shobdo-ear-meta.json", "{}".getBytes(StandardCharsets.UTF_8), "shobdo-ear-kn3-lm.json.gz", gzip("{\"schema_version\":2}".getBytes(StandardCharsets.UTF_8)));
        RamblerDirectAsrModelManager.ModelPackDescriptor shPack = new RamblerDirectAsrModelManager.ModelPackDescriptor(
                RamblerOfflineModelCatalog.PACK_SHOBDO_EAR, "Shobdo Ear FC22 Test", RamblerOfflineModelCatalog.ENGINE_TYPE_SHOBDO_EAR, shobdoZip.length,
                "https://github.com/muhib-karim/shobdo/releases/download/v2.0.0/shobdo-ear-test.zip", RamblerDirectAsrModelManager.sha256Hex(shobdoZip),
                Arrays.asList("shobdo-ear-fc22-int8.onnx", "shobdo-ear-meta.json", "shobdo-ear-kn3-lm.json.gz"), "Test Shobdo");
        ShadowStatFs.registerStats(modelsRoot.getAbsolutePath(), 1000, 10, 10);
        try { RamblerDirectAsrModelManager.downloadAndVerifySync(app, shPack, new AtomicBoolean(false)); fail(); }
        catch (IOException e) { assertTrue(e.getMessage().contains("Insufficient storage space")); } finally { ShadowStatFs.reset(); }

        byte[] vadBytes = "SILERO-VAD-ONNX".getBytes(StandardCharsets.UTF_8);
        RamblerDirectAsrModelManager.setCompanionVadPackOverrideForTesting(new RamblerDirectAsrModelManager.ModelPackDescriptor(
                RamblerOfflineModelCatalog.PACK_SILERO_VAD, "Silero VAD Test", RamblerOfflineModelCatalog.ENGINE_TYPE_VAD, vadBytes.length,
                "https://github.com/k2-fsa/sherpa-onnx/releases/download/asr-models/silero_vad.int8.onnx", RamblerDirectAsrModelManager.sha256Hex(vadBytes), Collections.singletonList("silero_vad.int8.onnx"), "Test VAD"));
        RamblerDirectAsrModelManager.setAvailableStorageBytesOverrideForTesting(512L * 1024L * 1024L);
        RamblerDirectAsrModelManager.setStreamOpenerForTesting((u, c) -> { byte[] p = u.contains("silero_vad") ? vadBytes : shobdoZip; return new RamblerDirectAsrModelManager.OpenedStream(new ByteArrayInputStream(p), p.length, u, null); });
        assertNotNull(RamblerDirectAsrModelManager.downloadAndVerifySync(app, shPack, new AtomicBoolean(false)));
        assertTrue(RamblerDirectAsrModelManager.isPackInstalled(app, RamblerOfflineModelCatalog.PACK_SHOBDO_EAR) && RamblerDirectAsrModelManager.isPackInstalled(app, RamblerOfflineModelCatalog.PACK_SILERO_VAD));
    }

    @Test public void offlineStudioReadinessCardCleanCatalogCollapsibleNmtLiveProgressAndMicIntentWork() {
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(true); Shadows.shadowOf(app).denyPermissions(Manifest.permission.RECORD_AUDIO);
        Intent intent = new Intent(app, RamblerEnhancementsActivity.class).putExtra(RamblerEnhancementsActivity.EXTRA_SECTION, RamblerEnhancementsActivity.SECTION_OFFLINE_VOICE).putExtra(RamblerEnhancementsActivity.EXTRA_REQUEST_MIC_PERMISSION, true);
        ActivityController<RamblerEnhancementsActivity> ctrl = Robolectric.buildActivity(RamblerEnhancementsActivity.class, intent).setup();
        RamblerEnhancementsActivity act = ctrl.get(); idle(); assertFalse(RamblerEnhancementsActivity.hasRecordAudioPermission(act));
        View root = act.findViewById(android.R.id.content); String text = collectVisibleText(root);
        assertFalse(HexOfflineSettings.snapshot(app).vadStreaming);
        assertEquals(0, HexOfflineSettings.DEFAULT_SILENCE_AUTO_STOP_MS);
        assertEquals(0, HexOfflineSettings.Snapshot.defaults().silenceAutoStopMs);
        for (String want : new String[]{"Offline readiness", "Microphone permission", "Grant", "Native runtime ready", "Active ASR packs", "Download below", "TinyASR Bangla", "Parakeet English", "Whisper Small (99 Languages)", "Set up offline dictation", "Active model", "Dictation language", "Auto (Keyboard)", "Advanced options"}) assertTrue(want, text.contains(want));
        for (String drop : new String[]{"Shobdo Ear FC22", "Hex Whisper Tiny Q5_1", "Hex Whisper Base Q5_1", "Whisper Tiny INT8 (Sherpa Legacy", "Shobdo Sense v2", "Parakeet 0.6B", "Silero VAD (INT8", "Voice typing mode", "Voice-only compact bar", "Offline translation packs (optional)", "On-Device NMT packs (optional)", "Translation mode enabled", "Offline NMT: Bangla -> English", "Remove fillers & stutters"}) assertFalse(drop, text.contains(drop));

        act.findViewById(android.R.id.content).findViewWithTag(HexOfflineStudioSection.TAG_ADVANCED_TOGGLE_ROW).performClick(); idle(); assertTrue(HexOfflineStudioSection.isAdvancedExpanded(act));
        String advText = collectVisibleText(act.findViewById(android.R.id.content));
        assertTrue(advText.contains("Remove fillers & stutters") && advText.contains("Show offline controls overlay in header") && advText.contains("Live typing preview (experimental)") && advText.contains("Auto-stop on silence") && advText.contains("Never"));
        assertFalse(advText.contains("Translation mode enabled"));
        Switch sw = findSwitchForRowText(act.findViewById(android.R.id.content), "Show offline controls overlay in header"); assertNotNull(sw); assertFalse(sw.isChecked());
        ((View) sw.getParent().getParent()).performClick(); idle(); assertFalse(HexOfflineSettings.snapshot(act).voiceOnlyBar);

        act.openSectionForTesting(RamblerEnhancementsActivity.SECTION_VOICE_TRANSLATE); idle();
        View vtRoot = act.findViewById(android.R.id.content); String vtText = collectVisibleText(vtRoot);
        for (String want : new String[]{"Auto Translation", "Auto-translate voice dictation", "Bidirectional (A \u21C4 B)", "Translation engine", "Show Translate shortcut in toolbar", "On-Device NMT packs (optional)"}) assertTrue(want, vtText.contains(want));
        vtRoot.findViewWithTag(RamblerVoiceTranslateSheet.TAG_NMT_TOGGLE_ROW).performClick(); idle(); assertTrue(HexOfflineStudioSection.isTranslatePacksExpanded(act));
        String exp = collectVisibleText(act.findViewById(android.R.id.content)); assertTrue(exp.contains("Offline NMT: Bangla -> English") && exp.contains("Offline NMT: English -> Bangla"));
        act.openSectionForTesting(RamblerEnhancementsActivity.SECTION_OFFLINE_VOICE); idle();

        View pCard = act.findViewById(android.R.id.content).findViewWithTag(HexOfflineStudioSection.TAG_PROGRESS_CARD); assertEquals(View.GONE, pCard.getVisibility());
        RamblerDirectAsrModelManager.publishSnapshotForTesting(new RamblerDirectAsrModelManager.DownloadProgressSnapshot(RamblerOfflineModelCatalog.PACK_SHOBDO_EAR, true, false, 42, 420L, 1000L, "Downloading Shobdo Ear... 42%", null, false));
        idle(); assertEquals(View.VISIBLE, pCard.getVisibility()); assertEquals(42, findViews(pCard, ProgressBar.class).get(0).getProgress());
        act.openSectionForTesting(null); idle(); act.openSectionForTesting(RamblerEnhancementsActivity.SECTION_OFFLINE_VOICE); idle();
        RamblerDirectAsrModelManager.publishSnapshotForTesting(new RamblerDirectAsrModelManager.DownloadProgressSnapshot(RamblerOfflineModelCatalog.PACK_SHOBDO_EAR, true, true, 75, 750L, 1000L, "Extracting model... 75%", null, false));
        idle(); View retCard = act.findViewById(android.R.id.content).findViewWithTag(HexOfflineStudioSection.TAG_PROGRESS_CARD);
        assertEquals(View.VISIBLE, retCard.getVisibility()); assertTrue(collectVisibleText(retCard).contains("Extracting model... 75%"));
        assertEquals(75, findViews(retCard, ProgressBar.class).get(0).getProgress());

        RamblerDirectAsrModelManager.publishSnapshotForTesting(null); idle(); Shadows.shadowOf(app).grantPermissions(Manifest.permission.RECORD_AUDIO);
        act.onRequestPermissionsResult(4201, new String[]{Manifest.permission.RECORD_AUDIO}, new int[]{PackageManager.PERMISSION_GRANTED}); idle();
        assertEquals("Microphone permission granted.", ShadowToast.getTextOfLatestToast());
        assertTrue(collectVisibleText(act.findViewById(android.R.id.content)).contains("Granted"));
        Shadows.shadowOf(app).denyPermissions(Manifest.permission.RECORD_AUDIO);
        act.onRequestPermissionsResult(4201, new String[]{Manifest.permission.RECORD_AUDIO}, new int[]{PackageManager.PERMISSION_DENIED}); idle();
        AlertDialog dlg = ShadowAlertDialog.getLatestAlertDialog(); assertNotNull(dlg); dlg.dismiss();
    }

    @Test public void controllerCancelClearsPartialPrivacyFailsClosedMicDeniedGatesAndNoSpaceAfterNewline() throws Exception {
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(true); RamblerEnhancementsSettings.writeVoiceTypingMode(app, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE);
        HexOfflineSettings.writeBoolean(app, HexOfflineSettings.PREF_KEY_VAD_STREAMING, true); HexOfflineSettings.writeInt(app, HexOfflineSettings.PREF_KEY_VAD_PAUSE_MS, 200);
        HexOfflineSettings.writeInt(app, HexOfflineSettings.PREF_KEY_SILENCE_AUTO_STOP_MS, 0); HexOfflineSettings.writeStyle(app, HexOfflineSettings.STYLE_VERBATIM);
        FakeImeService ims = Robolectric.setupService(FakeImeService.class); ims.initBuffer(""); EditorInfo normal = textEditor("com.example.chat"); ims.editorInfo = normal;
        RamblerOfflineVoiceController.onInputViewStarted(ims);

        AtomicInteger starts = new AtomicInteger(0);
        RamblerOfflineVoiceController.setRecorderFactoryForTesting(() -> new RamblerDirectAsrEngine.AudioRecorder() { @Override public boolean start(int hz) { starts.incrementAndGet(); return true; } @Override public int read(short[] b, int o, int m) { return -1; } @Override public void stopAndRelease() {} });
        RamblerOfflineVoiceController.setSpeechBackend(new RamblerOfflineVoiceController.OfflineSpeechBackend() { @Override public boolean isReady(Context c, String e, String l) { return true; } @Override public String getMissingModelMessage(Context c, String e, String l) { return ""; } @Override public String transcribePartial(Context c, short[] p, int n, String e, String l) { return "partial draft"; } @Override public String transcribeFinal(Context c, short[] p, int n, String e, String l) { return "hello"; } });
        RamblerOfflineVoiceController.setRecordAudioPermissionForTesting(false); assertTrue(RamblerOfflineVoiceController.startSession(app, ims)); idle();
        assertFalse(RamblerOfflineVoiceController.isSessionActive()); assertEquals(0, starts.get());

        RamblerOfflineVoiceController.setRecordAudioPermissionForTesting(true);
        ims.editorInfo = editor("com.example.chat", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD, 0);
        assertTrue(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceKeyCode(-10042)); assertFalse(RamblerOfflineVoiceController.isSessionActive()); assertEquals(0, starts.get());
        ims.editorInfo = editor("com.example.chat", InputType.TYPE_CLASS_TEXT, EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
        assertTrue(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceKeyCode(-10042)); assertFalse(RamblerOfflineVoiceController.isSessionActive()); assertEquals(0, starts.get());

        ims.editorInfo = normal; CountDownLatch partialLatch = new CountDownLatch(1);
        RamblerOfflineVoiceController.setSpeechBackend(new RamblerOfflineVoiceController.OfflineSpeechBackend() { @Override public boolean isReady(Context c, String e, String l) { return true; } @Override public String getMissingModelMessage(Context c, String e, String l) { return ""; } @Override public String transcribePartial(Context c, short[] p, int n, String e, String l) { partialLatch.countDown(); return "partial draft"; } @Override public String transcribeFinal(Context c, short[] p, int n, String e, String l) { return "should not commit"; } });
        AtomicInteger reads = new AtomicInteger(0);
        RamblerOfflineVoiceController.setRecorderFactoryForTesting(() -> new RamblerDirectAsrEngine.AudioRecorder() {
            @Override public boolean start(int hz) { starts.incrementAndGet(); return true; }
            @Override public int read(short[] b, int o, int m) {
                int r = reads.incrementAndGet(), n = Math.min(640, m); Arrays.fill(b, o, o + n, r <= 8 ? (short) 7000 : (short) 0);
                try { Thread.sleep(15L); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); return -1; }
                return r <= 200 ? n : -1;
            }
            @Override public void stopAndRelease() {}
        });
        assertTrue(RamblerOfflineVoiceController.startSession(app, ims));
        for (int s = 0; s < 50 && partialLatch.getCount() > 0; s++) { idle(60L); Thread.sleep(15L); }
        assertEquals(0L, partialLatch.getCount());
        for (int s = 0; s < 20 && ims.ic.composing.length() == 0; s++) { idle(20L); Thread.sleep(10L); }
        assertEquals("partial draft", ims.ic.composing.toString());
        RamblerOfflineVoiceController.cancelActive(); idle(50L); Thread.sleep(40L); idle();
        assertFalse(RamblerOfflineVoiceController.isSessionActive()); assertEquals("", ims.ic.committed.toString()); assertEquals("", ims.ic.composing.toString());

        RamblerOfflineVoiceController.AdaptiveVadTracker tr = new RamblerOfflineVoiceController.AdaptiveVadTracker();
        for (int i = 0; i < 5; i++) assertFalse(tr.updateAndDetectSpeech(0.18f));
        assertTrue(tr.currentThreshold() >= 0.25f); assertFalse(tr.updateAndDetectSpeech(0.22f)); assertTrue(tr.updateAndDetectSpeech(0.50f));
        RamblerOfflineVoiceController.AdaptiveVadTracker noisy = new RamblerOfflineVoiceController.AdaptiveVadTracker();
        for (int i = 0; i < 5; i++) assertFalse(noisy.updateAndDetectSpeech(0.38f));
        assertTrue(noisy.currentAmbientFloor() >= 0.35f && noisy.currentThreshold() >= 0.46f);
        assertFalse(noisy.updateAndDetectSpeech(0.42f)); assertTrue(noisy.updateAndDetectSpeech(0.55f));

        ims.initBuffer(""); Class<?> sCls = Class.forName("dev.abotmaker.ramblerenhancements.RamblerOfflineVoiceController$ActiveSession");
        Constructor<?> sCtor = sCls.getDeclaredConstructor(Context.class, InputMethodService.class, EditorInfo.class, HexOfflineSettings.Snapshot.class); sCtor.setAccessible(true);
        Method cm = declaredMethod(RamblerOfflineVoiceController.class, "commitFinalOnMain", sCls, String.class, String.class, boolean.class, int.class);
        cm.invoke(null, sCtor.newInstance(app, ims, normal, HexOfflineSettings.Snapshot.defaults()), "line one\n", "line one\n", false, 0);
        assertEquals("line one\n", ims.ic.committed.toString());
        ims.initBuffer(""); cm.invoke(null, sCtor.newInstance(app, ims, normal, HexOfflineSettings.Snapshot.defaults()), "hello", "hello", false, 0);
        assertEquals("hello ", ims.ic.committed.toString());

        // Simulate Flutter/Compose dropping the composing region mid-session; previous partials must not duplicate.
        ims.initBuffer("");
        Object flutterSess = sCtor.newInstance(app, ims, normal, HexOfflineSettings.Snapshot.defaults());
        java.lang.reflect.Field csField = RamblerOfflineVoiceController.class.getDeclaredField("currentSession");
        csField.setAccessible(true); csField.set(null, flutterSess);
        try {
            Method pm = declaredMethod(RamblerOfflineVoiceController.class, "applyStreamingPartialOnMain", sCls, String.class);
            pm.invoke(null, flutterSess, "Hello");
            // Simulate editor committing "Hello" and clearing composing span unexpectedly.
            ims.ic.finishComposingText();
            pm.invoke(null, flutterSess, "Hello world");
            assertEquals("", ims.ic.beforeBuf.toString());
            assertEquals("Hello world", ims.ic.composing.toString());
            ims.ic.finishComposingText();
            cm.invoke(null, flutterSess, "Hello world.", "Hello world.", false, 0);
            assertEquals("Hello world. ", ims.ic.committed.toString());
        } finally { csField.set(null, null); }
    }

    @Test public void unlimitedOfflineDictationExceeds120sWithRollingFifoCommitsAndNoDropOff() throws Exception {
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(true);
        RamblerEnhancementsSettings.writeVoiceTypingMode(app, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE);
        HexOfflineSettings.writeBoolean(app, HexOfflineSettings.PREF_KEY_SOUNDS_ENABLED, false);
        HexOfflineSettings.writeInt(app, HexOfflineSettings.PREF_KEY_SILENCE_AUTO_STOP_MS, HexOfflineSettings.DEFAULT_SILENCE_AUTO_STOP_MS);
        HexOfflineSettings.writeStyle(app, HexOfflineSettings.STYLE_POLISHED);
        HexOfflineSettings.writeString(app, HexOfflineSettings.PREF_KEY_SIGNATURE, "--sig");
        FakeImeService ims = Robolectric.setupService(FakeImeService.class);
        ims.initBuffer(""); ims.editorInfo = textEditor("com.example.chat");
        RamblerOfflineVoiceController.onInputViewStarted(ims);
        RamblerOfflineVoiceController.setRecordAudioPermissionForTesting(true);

        AtomicInteger callSeq = new AtomicInteger(0);
        List<Integer> seenLengths = Collections.synchronizedList(new ArrayList<>());
        CountDownLatch fourCommitted = new CountDownLatch(4), passed135s = new CountDownLatch(1), releaseStop = new CountDownLatch(1);
        RamblerOfflineVoiceController.setSpeechBackend(new RamblerOfflineVoiceController.OfflineSpeechBackend() {
            @Override public boolean isReady(Context c, String e, String l) { return true; }
            @Override public String getMissingModelMessage(Context c, String e, String l) { return ""; }
            @Override public String transcribePartial(Context c, short[] p, int n, String e, String l) { return ""; }
            @Override public String transcribeFinal(Context c, short[] p, int n, String e, String l) {
                seenLengths.add(n);
                int idx = callSeq.incrementAndGet();
                String out = idx <= 4 ? ("seg-" + idx) : "tail";
                if (idx <= 4) fourCommitted.countDown();
                return out;
            }
        });
        AtomicInteger reads = new AtomicInteger(0);
        final int targetReads = (135 * 16_000) / 640;
        RamblerOfflineVoiceController.setRecorderFactoryForTesting(() -> new RamblerDirectAsrEngine.AudioRecorder() {
            @Override public boolean start(int hz) { return true; }
            @Override public int read(short[] b, int o, int m) {
                int r = reads.incrementAndGet();
                if (r > targetReads) {
                    passed135s.countDown();
                    try { releaseStop.await(5, TimeUnit.SECONDS); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                    return -1;
                }
                int n = Math.min(640, m);
                Arrays.fill(b, o, o + n, (short) 6000);
                return n;
            }
            @Override public void stopAndRelease() {}
        });

        assertTrue(RamblerOfflineVoiceController.startSession(app, ims));
        assertTrue("Capture loop should pass 135 seconds without dropping off", passed135s.await(5, TimeUnit.SECONDS));
        assertTrue("Four rolling segments should be transcribed before Stop", fourCommitted.await(5, TimeUnit.SECONDS));
        idle(60L);
        assertTrue("Session must stay alive past 120s until user taps Stop", RamblerOfflineVoiceController.isSessionActive());
        assertEquals("Offline mode must buffer segments and commit zero text mid-dictation", "", ims.ic.committed.toString());
        assertEquals("Offline mode must leave composing empty when live preview is off", "", ims.ic.composing.toString());

        RamblerOfflineVoiceController.finishActive();
        releaseStop.countDown();
        for (int i = 0; i < 100 && RamblerOfflineVoiceController.isSessionActive(); i++) { idle(20L); Thread.sleep(10L); }
        idle(50L);
        assertFalse(RamblerOfflineVoiceController.isSessionActive());
        assertEquals("Seg-1 seg-2 seg-3 seg-4 tail.\n--sig ", ims.ic.committed.toString());
        assertTrue("Expected 5 backend calls (4 rolling + 1 tail), got " + seenLengths.size(), seenLengths.size() == 5);
        for (int len : seenLengths) {
            assertTrue("Segment exceeded hard cap: " + len, len <= RamblerOfflineVoiceController.SEGMENT_HARD_MAX_SAMPLES);
        }
    }

    @Test public void unlimitedOfflineDictationCancelDiscardsBufferedSegmentsWithZeroOutput() throws Exception {
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(true);
        RamblerEnhancementsSettings.writeVoiceTypingMode(app, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE);
        HexOfflineSettings.writeBoolean(app, HexOfflineSettings.PREF_KEY_SOUNDS_ENABLED, false);
        HexOfflineSettings.writeInt(app, HexOfflineSettings.PREF_KEY_SILENCE_AUTO_STOP_MS, HexOfflineSettings.DEFAULT_SILENCE_AUTO_STOP_MS);
        HexOfflineSettings.writeStyle(app, HexOfflineSettings.STYLE_POLISHED);
        FakeImeService ims = Robolectric.setupService(FakeImeService.class);
        ims.initBuffer(""); ims.editorInfo = textEditor("com.example.chat");
        RamblerOfflineVoiceController.onInputViewStarted(ims);
        RamblerOfflineVoiceController.setRecordAudioPermissionForTesting(true);

        CountDownLatch twoTranscribed = new CountDownLatch(2), passed65s = new CountDownLatch(1), releaseStop = new CountDownLatch(1);
        AtomicInteger callSeq = new AtomicInteger(0);
        RamblerOfflineVoiceController.setSpeechBackend(new RamblerOfflineVoiceController.OfflineSpeechBackend() {
            @Override public boolean isReady(Context c, String e, String l) { return true; }
            @Override public String getMissingModelMessage(Context c, String e, String l) { return ""; }
            @Override public String transcribePartial(Context c, short[] p, int n, String e, String l) { return ""; }
            @Override public String transcribeFinal(Context c, short[] p, int n, String e, String l) {
                int idx = callSeq.incrementAndGet();
                if (idx <= 2) twoTranscribed.countDown();
                return "chunk-" + idx;
            }
        });
        AtomicInteger reads = new AtomicInteger(0);
        final int targetReads = (65 * 16_000) / 640;
        RamblerOfflineVoiceController.setRecorderFactoryForTesting(() -> new RamblerDirectAsrEngine.AudioRecorder() {
            @Override public boolean start(int hz) { return true; }
            @Override public int read(short[] b, int o, int m) {
                int r = reads.incrementAndGet();
                if (r > targetReads) {
                    passed65s.countDown();
                    try { releaseStop.await(5, TimeUnit.SECONDS); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                    return -1;
                }
                int n = Math.min(640, m);
                Arrays.fill(b, o, o + n, (short) 6000);
                return n;
            }
            @Override public void stopAndRelease() {}
        });

        assertTrue(RamblerOfflineVoiceController.startSession(app, ims));
        assertTrue("Capture loop should pass 65 seconds", passed65s.await(5, TimeUnit.SECONDS));
        assertTrue("Two rolling segments should finish transcribing before Cancel", twoTranscribed.await(5, TimeUnit.SECONDS));
        idle(40L);
        assertEquals("", ims.ic.committed.toString());
        assertEquals("", ims.ic.composing.toString());

        RamblerOfflineVoiceController.cancelActive();
        releaseStop.countDown();
        for (int i = 0; i < 60 && RamblerOfflineVoiceController.isSessionActive(); i++) { idle(20L); Thread.sleep(10L); }
        idle(60L);
        assertFalse(RamblerOfflineVoiceController.isSessionActive());
        assertEquals("Cancel must discard all buffered segments with zero committed text", "", ims.ic.committed.toString());
        assertEquals("", ims.ic.composing.toString());
    }

    @Test public void quietSplitIndexPicksLowestEnergyFrameAndExplicitAutoStopStillWorks() throws Exception {
        short[] pcm = new short[32_000];
        Arrays.fill(pcm, (short) 8000);
        Arrays.fill(pcm, 20_480, 20_800, (short) 0);
        assertEquals(20_480, RamblerOfflineVoiceController.findQuietSplitIndex(pcm, pcm.length, 32_000));

        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(true);
        RamblerEnhancementsSettings.writeVoiceTypingMode(app, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE);
        HexOfflineSettings.writeBoolean(app, HexOfflineSettings.PREF_KEY_SOUNDS_ENABLED, false);
        HexOfflineSettings.writeInt(app, HexOfflineSettings.PREF_KEY_SILENCE_AUTO_STOP_MS, 200);
        HexOfflineSettings.writeStyle(app, HexOfflineSettings.STYLE_VERBATIM);
        FakeImeService ims = Robolectric.setupService(FakeImeService.class);
        ims.initBuffer(""); ims.editorInfo = textEditor("com.example.chat");
        RamblerOfflineVoiceController.onInputViewStarted(ims);
        RamblerOfflineVoiceController.setRecordAudioPermissionForTesting(true);
        CountDownLatch fin = new CountDownLatch(1);
        RamblerOfflineVoiceController.setSpeechBackend(new RamblerOfflineVoiceController.OfflineSpeechBackend() {
            @Override public boolean isReady(Context c, String e, String l) { return true; }
            @Override public String getMissingModelMessage(Context c, String e, String l) { return ""; }
            @Override public String transcribePartial(Context c, short[] p, int n, String e, String l) { return ""; }
            @Override public String transcribeFinal(Context c, short[] p, int n, String e, String l) { fin.countDown(); return "auto stopped"; }
        });
        AtomicInteger reads = new AtomicInteger(0);
        RamblerOfflineVoiceController.setRecorderFactoryForTesting(() -> new RamblerDirectAsrEngine.AudioRecorder() {
            @Override public boolean start(int hz) { return true; }
            @Override public int read(short[] b, int o, int m) {
                int r = reads.incrementAndGet(), n = Math.min(640, m);
                Arrays.fill(b, o, o + n, r <= 6 ? (short) 6500 : (short) 0);
                try { Thread.sleep(15L); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); return -1; }
                return r <= 200 ? n : -1;
            }
            @Override public void stopAndRelease() {}
        });
        assertTrue(RamblerOfflineVoiceController.startSession(app, ims));
        for (int i = 0; i < 60 && fin.getCount() > 0; i++) { idle(60L); Thread.sleep(15L); }
        assertEquals("Explicit silenceAutoStopMs should auto-stop", 0L, fin.getCount());
        for (int i = 0; i < 60 && RamblerOfflineVoiceController.isSessionActive(); i++) { idle(20L); Thread.sleep(10L); }
        idle(30L);
        assertFalse(RamblerOfflineVoiceController.isSessionActive());
        assertEquals("auto stopped ", ims.ic.committed.toString());
    }

    private static final class DeadTestBinder implements IBinder {
        @Override public String getInterfaceDescriptor() { return RamblerOfflineIpc.DESCRIPTOR; }
        @Override public boolean pingBinder() { return true; } @Override public boolean isBinderAlive() { return true; }
        @Override public IInterface queryLocalInterface(String d) { return null; }
        @Override public void dump(FileDescriptor f, String[] a) {} @Override public void dumpAsync(FileDescriptor f, String[] a) {}
        @Override public boolean transact(int c, Parcel d, Parcel r, int fl) throws RemoteException { throw new DeadObjectException("Simulated :offline_voice death"); }
        @Override public void linkToDeath(DeathRecipient r, int fl) {} @Override public boolean unlinkToDeath(DeathRecipient r, int fl) { return false; }
    }
}
