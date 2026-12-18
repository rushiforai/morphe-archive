package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.Manifest;
import android.app.AlertDialog;
import android.app.Application;
import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.inputmethodservice.InputMethodService;
import android.os.DeadObjectException;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import android.os.Binder;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.BaseInputConnection;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Switch;
import android.widget.TextView;

import com.k2fsa.sherpa.onnx.OfflineRecognizer;
import com.k2fsa.sherpa.onnx.OfflineRecognizerConfig;
import com.k2fsa.sherpa.onnx.OfflineStream;
import com.k2fsa.sherpa.onnx.Vad;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowStatFs;
import org.robolectric.shadows.ShadowToast;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileDescriptor;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.zip.GZIPOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Comprehensive hardening tests covering JNI null-pointer guards, :offline_voice IPC/fallback
 * reliability, cross-process native loader locking &amp; verification stamps, audio buffer &amp;
 * Shobdo tail step math, downloader StatFs + Silero VAD auto-fetch, Offline Studio UI &amp; mic
 * permission flow, and {@link RamblerOfflineVoiceController} fail-closed safety guarantees.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerOfflineVoiceHardeningTest {
    @Rule
    public final TemporaryFolder tmp = new TemporaryFolder();

    private Application app;

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        ShadowToast.reset();
        ShadowStatFs.reset();
        RamblerFlagRuntime.clearForTesting();
        RamblerFlagRuntime.seedApplicationContext(app);
        RamblerOfflineVoiceSelectorRuntime.resetVoiceIconStateForTesting();
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(null);
        RamblerEnhancementsSettings.preferencesOrNull(app).edit().clear().commit();
        HexOfflineSettings.preferencesOrNull(app).edit().clear().commit();
        RamblerDirectAsrModelManager.resetForTesting();
        RamblerOfflineInferenceService.setTranslateDelegate(null);
        RamblerOfflineVoiceBackendClient.getInstance().resetBindingForTesting(app);
        RamblerOfflineVoiceController.resetForTesting();
        RamblerVoiceOrbRuntime.resetForTesting();
        RamblerDirectAsrModelManager.deletePack(app, RamblerOfflineModelCatalog.PACK_SHOBDO_EAR);
        RamblerDirectAsrModelManager.deletePack(app, RamblerOfflineModelCatalog.PACK_SILERO_VAD);
        RamblerDirectAsrModelManager.deletePack(app, RamblerOfflineModelCatalog.PACK_NMT_BN_EN);
    }

    @After
    public void tearDown() {
        ShadowToast.reset();
        ShadowStatFs.reset();
        RamblerFlagRuntime.clearForTesting();
        RamblerFlagRuntime.seedApplicationContext(app);
        RamblerOfflineVoiceSelectorRuntime.resetVoiceIconStateForTesting();
        RamblerOfflineVoiceController.resetForTesting();
        RamblerVoiceOrbRuntime.resetForTesting();
        RamblerOfflineVoiceBackendClient.getInstance().resetBindingForTesting(app);
        RamblerOfflineInferenceService.setTranslateDelegate(null);
        RamblerDirectAsrModelManager.resetForTesting();
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(null);
        RamblerDirectAsrModelManager.deletePack(app, RamblerOfflineModelCatalog.PACK_SHOBDO_EAR);
        RamblerDirectAsrModelManager.deletePack(app, RamblerOfflineModelCatalog.PACK_SILERO_VAD);
        RamblerDirectAsrModelManager.deletePack(app, RamblerOfflineModelCatalog.PACK_NMT_BN_EN);
    }

    // -------------------------------------------------------------------------
    // 1. JNI ptr == 0L SIGSEGV Guards (OfflineRecognizer & Vad)
    // -------------------------------------------------------------------------

    @Test
    public void offlineRecognizerAndVadThrowIllegalStateExceptionOnZeroPtr() {
        assertEquals(42L, OfflineRecognizer.requireCreatedPtr(42L));
        assertEquals(42L, Vad.requireCreatedPtr(42L));

        assertThrowsIllegalState(() -> OfflineRecognizer.requireCreatedPtr(0L));
        assertThrowsIllegalState(() -> Vad.requireCreatedPtr(0L));

        OfflineRecognizer rec = OfflineRecognizer.createUninitializedForTesting();
        OfflineStream zeroStream = new OfflineStream(0L);
        assertThrowsIllegalState(() -> zeroStream.acceptWaveform(new float[8], 16000));
        assertThrowsIllegalState(() -> zeroStream.setOption("k", "v"));
        assertThrowsIllegalState(() -> zeroStream.getOption("k"));
        assertThrowsIllegalState(rec::createStream);
        assertThrowsIllegalState(() -> rec.createStream("hotword"));
        assertThrowsIllegalState(() -> rec.decode(zeroStream));
        assertThrowsIllegalState(() -> rec.getResult(zeroStream));
        assertThrowsIllegalState(() -> rec.setConfig(new OfflineRecognizerConfig()));
        rec.release(); // Must safely no-op without calling native delete(0L)

        Vad vad = Vad.createUninitializedForTesting();
        assertThrowsIllegalState(() -> vad.compute(new float[8]));
        assertThrowsIllegalState(() -> vad.acceptWaveform(new float[8]));
        assertThrowsIllegalState(vad::empty);
        assertThrowsIllegalState(vad::pop);
        assertThrowsIllegalState(vad::front);
        assertThrowsIllegalState(vad::clear);
        assertThrowsIllegalState(vad::isSpeechDetected);
        assertThrowsIllegalState(vad::reset);
        assertThrowsIllegalState(vad::flush);
        vad.release(); // Must safely no-op without calling native delete(0L)
    }

    // -------------------------------------------------------------------------
    // 2. IPC & Fallback Fixes (No NPE, Reuse Holder, Latch Release, DeadObject Retry)
    // -------------------------------------------------------------------------

    @Test
    public void backendClientTranslateFallbackAvoidsNpeAndReusesServiceHolder() throws Exception {
        installStubPack(app, RamblerOfflineModelCatalog.PACK_NMT_BN_EN);
        RamblerOfflineVoiceBackendClient client = RamblerOfflineVoiceBackendClient.getInstance();

        // Even with NO delegate and NO native library, fallback must NOT throw NPE (Service mBase == null)
        try {
            client.translate(app, "\u0986\u09AE\u09BF", "bn", "en");
            fail("Expected IllegalStateException when native library is missing");
        } catch (IllegalStateException expected) {
            assertTrue(expected.getMessage().contains("Native runtime load failed"));
        }

        // With delegate, verify non-null Context is supplied and single fallback service is reused
        AtomicInteger calls = new AtomicInteger(0);
        RamblerOfflineInferenceService.setTranslateDelegate((c, packId, text, src, dst) -> {
            assertNotNull("Fallback translate must receive non-null Context", c);
            assertNotNull("Context.getFilesDir must be non-null", c.getFilesDir());
            calls.incrementAndGet();
            return "translated-" + calls.get();
        });

        assertEquals("translated-1", client.translate(app, "\u0986\u09AE\u09BF", "bn", "en"));
        RamblerOfflineInferenceService firstHolder = client.peekFallbackServiceForTesting();
        assertNotNull(firstHolder);

        assertEquals("translated-2", client.translate(app, "\u09A4\u09C1\u09AE\u09BF", "bn", "en"));
        assertSame(firstHolder, client.peekFallbackServiceForTesting());
    }

    @Test
    public void ensureBoundGuardsMainThreadAndReleasesLatchOnNullOrDeadBinding() throws Exception {
        RamblerOfflineVoiceBackendClient client = RamblerOfflineVoiceBackendClient.getInstance();
        AtomicInteger unbindCalls = new AtomicInteger(0);

        Context pendingBindCtx = new ContextWrapper(app) {
            @Override public Context getApplicationContext() { return this; }
            @Override public boolean bindService(Intent service, ServiceConnection conn, int flags) { return true; }
            @Override public void unbindService(ServiceConnection conn) { unbindCalls.incrementAndGet(); }
        };

        // Main-thread guard: returns null immediately instead of blocking 5 seconds
        long t0 = System.currentTimeMillis();
        assertNull(client.ensureBound(pendingBindCtx));
        assertTrue("Main-thread guard must not stall 5s", (System.currentTimeMillis() - t0) < 1_000L);
        client.resetBindingForTesting(pendingBindCtx);
        assertEquals(1, unbindCalls.get());

        ExecutorService bg = Executors.newSingleThreadExecutor();
        ExecutorService callerPool = Executors.newSingleThreadExecutor();
        try {
            // onNullBinding releases latch immediately & unbinds
            Context nullBindCtx = new ContextWrapper(app) {
                @Override public Context getApplicationContext() { return this; }
                @Override
                public boolean bindService(Intent service, ServiceConnection conn, int flags) {
                    bg.submit(() -> {
                        try { Thread.sleep(20L); } catch (InterruptedException ignored) {}
                        conn.onNullBinding(new ComponentName(app, RamblerOfflineInferenceService.class));
                    });
                    return true;
                }
                @Override public void unbindService(ServiceConnection conn) { unbindCalls.incrementAndGet(); }
            };
            long tNull = System.currentTimeMillis();
            Future<IBinder> nullFuture = callerPool.submit(() -> client.ensureBound(nullBindCtx));
            assertNull(nullFuture.get(2_000L, TimeUnit.MILLISECONDS));
            assertTrue("onNullBinding must release latch promptly", (System.currentTimeMillis() - tNull) < 1_500L);
            assertTrue(unbindCalls.get() >= 2);
            client.resetBindingForTesting(nullBindCtx);

            // onBindingDied releases latch immediately & unbinds
            Context diedBindCtx = new ContextWrapper(app) {
                @Override public Context getApplicationContext() { return this; }
                @Override
                public boolean bindService(Intent service, ServiceConnection conn, int flags) {
                    bg.submit(() -> {
                        try { Thread.sleep(20L); } catch (InterruptedException ignored) {}
                        conn.onBindingDied(new ComponentName(app, RamblerOfflineInferenceService.class));
                    });
                    return true;
                }
                @Override public void unbindService(ServiceConnection conn) { unbindCalls.incrementAndGet(); }
            };
            long tDied = System.currentTimeMillis();
            Future<IBinder> diedFuture = callerPool.submit(() -> client.ensureBound(diedBindCtx));
            assertNull(diedFuture.get(2_000L, TimeUnit.MILLISECONDS));
            assertTrue("onBindingDied must release latch promptly", (System.currentTimeMillis() - tDied) < 1_500L);
            assertTrue(unbindCalls.get() >= 3);
            client.resetBindingForTesting(diedBindCtx);

            // DeadObjectException retry: first binder throws DeadObjectException -> rebinds cleanly & succeeds
            installStubPack(app, RamblerOfflineModelCatalog.PACK_NMT_BN_EN);
            Binder liveServer = RamblerOfflineIpc.createServerBinder(new RamblerOfflineIpc.ServiceHandler() {
                @Override public String onPing() { return "{\"ok\":true}"; }
                @Override public void onBeginAudio(String sessionId) {}
                @Override public void onAppendAudio(String sessionId, byte[] pcm16Le) {}
                @Override public String onTranscribe(String s, String p, String l, boolean pa, boolean v) { return ""; }
                @Override public void onEndAudio(String sessionId) {}
                @Override public void onUnloadIdle() {}
                @Override public String onTranslateOffline(String packId, String text, String src, String dst) {
                    return "Recovered translation";
                }
            });
            IBinder deadBinder = new DeadTestBinder();
            AtomicInteger bindCount = new AtomicInteger(0);
            Context retryCtx = new ContextWrapper(app) {
                @Override public Context getApplicationContext() { return this; }
                @Override
                public boolean bindService(Intent service, ServiceConnection conn, int flags) {
                    int n = bindCount.incrementAndGet();
                    IBinder b = (n == 1) ? deadBinder : liveServer;
                    bg.submit(() -> conn.onServiceConnected(
                            new ComponentName(app, RamblerOfflineInferenceService.class), b));
                    return true;
                }
                @Override public void unbindService(ServiceConnection conn) { unbindCalls.incrementAndGet(); }
            };
            Future<String> txFuture = callerPool.submit(
                    () -> client.translate(retryCtx, "\u0986\u09AE\u09BF", "bn", "en"));
            assertEquals("Recovered translation", txFuture.get(3_000L, TimeUnit.MILLISECONDS));
            assertEquals(2, bindCount.get());
            client.resetBindingForTesting(retryCtx);
        } finally {
            callerPool.shutdownNow();
            bg.shutdownNow();
        }

        // prewarmAsync must never block or throw on main thread
        RamblerOfflineVoiceBackendClient.prewarmAsync(null);
        RamblerOfflineVoiceBackendClient.prewarmAsync(app);
    }

    @Test
    public void sileroVadStampDetectsChangesAndSherpaResolverThrowsFileNotFound() throws Exception {
        File vadDir = tmp.newFolder("vad-pack");
        File vadFile = new File(vadDir, "silero_vad.int8.onnx");
        assertEquals("", RamblerOfflineInferenceService.computeVadStamp(null));
        assertEquals("", RamblerOfflineInferenceService.computeVadStamp(vadFile));

        try (FileOutputStream fos = new FileOutputStream(vadFile)) {
            fos.write("VAD_V1".getBytes(StandardCharsets.UTF_8));
        }
        String stamp1 = RamblerOfflineInferenceService.computeVadStamp(vadFile);
        assertFalse(stamp1.isEmpty());

        try (FileOutputStream fos = new FileOutputStream(vadFile)) {
            fos.write("VAD_V2_LONGER".getBytes(StandardCharsets.UTF_8));
        }
        String stamp2 = RamblerOfflineInferenceService.computeVadStamp(vadFile);
        assertFalse(stamp1.equals(stamp2));

        File modelDir = tmp.newFolder("whisper-dir");
        try {
            RamblerSherpaAsrEngine.resolveFirstExisting(modelDir, "tiny-encoder.int8.onnx", "encoder.int8.onnx");
            fail("Expected FileNotFoundException when model files do not exist");
        } catch (FileNotFoundException expected) {
            assertTrue(expected.getMessage().contains("tiny-encoder.int8.onnx"));
        }

        File emptyZero = new File(modelDir, "tiny-encoder.int8.onnx");
        assertTrue(emptyZero.createNewFile());
        try {
            RamblerSherpaAsrEngine.resolveFirstExisting(modelDir, "tiny-encoder.int8.onnx");
            fail("Expected FileNotFoundException for 0-byte model file");
        } catch (FileNotFoundException expected) {
            assertTrue(expected.getMessage().contains("tiny-encoder.int8.onnx"));
        }

        File validAlt = new File(modelDir, "encoder.int8.onnx");
        try (FileOutputStream fos = new FileOutputStream(validAlt)) {
            fos.write("ONNX".getBytes(StandardCharsets.UTF_8));
        }
        assertEquals(validAlt.getAbsolutePath(),
                RamblerSherpaAsrEngine.resolveFirstExisting(modelDir, "tiny-encoder.int8.onnx", "encoder.int8.onnx"));

        assertEquals("auto", RamblerSherpaAsrEngine.clampSenseVoiceLanguage("bn"));
        assertEquals("en", RamblerSherpaAsrEngine.clampSenseVoiceLanguage("en-US"));
        assertEquals("zh", RamblerSherpaAsrEngine.clampSenseVoiceLanguage("zh-CN"));
        assertEquals("ja", RamblerSherpaAsrEngine.clampSenseVoiceLanguage("ja"));
        assertEquals("ko", RamblerSherpaAsrEngine.clampSenseVoiceLanguage("ko"));
        assertEquals("yue", RamblerSherpaAsrEngine.clampSenseVoiceLanguage("yue"));
        assertEquals("auto", RamblerSherpaAsrEngine.clampSenseVoiceLanguage(null));
    }

    // -------------------------------------------------------------------------
    // 3. Cross-Process Safe Native Loader & Stamp Fast-Path
    // -------------------------------------------------------------------------

    @Test
    public void nativeLoaderMaterializesWithLockReadOnlyAndWarmStampSkip() throws Exception {
        byte[] rawSo = "ELF-NATIVE-LIB-PAYLOAD".getBytes(StandardCharsets.UTF_8);
        String expectedSha = RamblerDirectAsrModelManager.sha256Hex(rawSo);
        byte[] gzBytes = gzip(rawSo);

        File abiDir = tmp.newFolder("abi-arm64");
        File out = RamblerOfflineNativeLoader.materializeLibraryToDir(
                abiDir, () -> new ByteArrayInputStream(gzBytes), "libtest.so", expectedSha);

        assertTrue(out.isFile());
        assertFalse("Extracted native library must be read-only", out.canWrite());
        assertTrue(new File(abiDir, "libtest.so.verified").isFile());
        assertTrue(new File(abiDir, ".extract.lock").exists());

        File[] files = abiDir.listFiles();
        assertNotNull(files);
        for (File f : files) {
            assertFalse("No leftover .tmp file allowed: " + f.getName(), f.getName().endsWith(".tmp"));
        }

        // Warm restart: verified stamp matches size+mtime+sha -> skips re-extraction even if opener throws
        File warm = RamblerOfflineNativeLoader.materializeLibraryToDir(
                abiDir,
                () -> { throw new AssertionError("Should not re-open gzip on warm verified stamp"); },
                "libtest.so",
                expectedSha);
        assertEquals(out.getAbsolutePath(), warm.getAbsolutePath());

        // Corrupted stamp -> falls back to full SHA-256 verification & repairs stamp
        File stampFile = new File(abiDir, "libtest.so.verified");
        try (FileOutputStream fos = new FileOutputStream(stampFile, false)) {
            fos.write("0:0:deadbeef\n".getBytes(StandardCharsets.UTF_8));
        }
        File repaired = RamblerOfflineNativeLoader.materializeLibraryToDir(
                abiDir, () -> new ByteArrayInputStream(gzBytes), "libtest.so", expectedSha);
        assertTrue(repaired.isFile());
        assertTrue(RamblerOfflineNativeLoader.matchesVerifiedStamp(repaired, stampFile, expectedSha));
    }

    // -------------------------------------------------------------------------
    // 4. Audio Buffer & Shobdo Ear Tail Fix
    // -------------------------------------------------------------------------

    @Test
    public void audioBufferIsAtLeastTwoSecondsAndShobdoTailRoundsUp() {
        assertEquals(64_000, RamblerDirectAsrEngine.computeRecorderBufferBytes(1280, 16_000));
        assertEquals(80_000, RamblerDirectAsrEngine.computeRecorderBufferBytes(40_000, 16_000));

        assertEquals(0, RamblerShobdoEarEngine.computeExpectedOutputSteps(0));
        assertEquals(1, RamblerShobdoEarEngine.computeExpectedOutputSteps(1));
        assertEquals(1, RamblerShobdoEarEngine.computeExpectedOutputSteps(8));
        assertEquals(2, RamblerShobdoEarEngine.computeExpectedOutputSteps(9));
        assertEquals(5, RamblerShobdoEarEngine.computeExpectedOutputSteps(33));
    }

    // -------------------------------------------------------------------------
    // 5. StatFs Storage Check & Auto-Fetching Silero VAD
    // -------------------------------------------------------------------------

    @Test
    public void modelManagerEnforcesStatFsSpaceCheckAndAutoFetchesSileroVad() throws Exception {
        File modelsRoot = RamblerDirectAsrModelManager.getModelsRootDir(app);
        assertNotNull(modelsRoot);
        assertTrue(modelsRoot.exists() || modelsRoot.mkdirs());

        byte[] shobdoZip = buildTestZip(
                "shobdo-ear-fc22-int8.onnx", "EAR_ONNX".getBytes(StandardCharsets.UTF_8),
                "shobdo-ear-meta.json", "{}".getBytes(StandardCharsets.UTF_8),
                "shobdo-ear-kn3-lm.json.gz", gzip("{\"schema_version\":2}".getBytes(StandardCharsets.UTF_8)));
        String shobdoSha = RamblerDirectAsrModelManager.sha256Hex(shobdoZip);
        RamblerDirectAsrModelManager.ModelPackDescriptor testShobdoPack =
                new RamblerDirectAsrModelManager.ModelPackDescriptor(
                        RamblerOfflineModelCatalog.PACK_SHOBDO_EAR,
                        "Shobdo Ear FC22 Test",
                        RamblerOfflineModelCatalog.ENGINE_TYPE_SHOBDO_EAR,
                        shobdoZip.length,
                        "https://github.com/muhib-karim/shobdo/releases/download/v2.0.0/shobdo-ear-test.zip",
                        shobdoSha,
                        Arrays.asList(
                                "shobdo-ear-fc22-int8.onnx",
                                "shobdo-ear-meta.json",
                                "shobdo-ear-kn3-lm.json.gz"),
                        "Test Shobdo pack");

        // StatFs insufficient space check
        ShadowStatFs.registerStats(modelsRoot.getAbsolutePath(), 1000, 10, 10);
        try {
            RamblerDirectAsrModelManager.downloadAndVerifySync(app, testShobdoPack, new AtomicBoolean(false));
            fail("Expected IOException when StatFs reports insufficient storage");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("Insufficient storage space"));
        } finally {
            ShadowStatFs.reset();
        }

        // Sufficient space: downloading Shobdo Ear auto-downloads & verifies companion Silero VAD
        byte[] vadBytes = "SILERO-VAD-ONNX".getBytes(StandardCharsets.UTF_8);
        String vadSha = RamblerDirectAsrModelManager.sha256Hex(vadBytes);
        String vadUrl = "https://github.com/k2-fsa/sherpa-onnx/releases/download/asr-models/silero_vad.int8.onnx";
        RamblerDirectAsrModelManager.ModelPackDescriptor testVadPack =
                new RamblerDirectAsrModelManager.ModelPackDescriptor(
                        RamblerOfflineModelCatalog.PACK_SILERO_VAD,
                        "Silero VAD Test",
                        RamblerOfflineModelCatalog.ENGINE_TYPE_VAD,
                        vadBytes.length,
                        vadUrl,
                        vadSha,
                        Collections.singletonList("silero_vad.int8.onnx"),
                        "Test VAD pack");
        RamblerDirectAsrModelManager.setCompanionVadPackOverrideForTesting(testVadPack);
        RamblerDirectAsrModelManager.setAvailableStorageBytesOverrideForTesting(512L * 1024L * 1024L);
        RamblerDirectAsrModelManager.setStreamOpenerForTesting((url, cancel) -> {
            byte[] payload = url.contains("silero_vad") ? vadBytes : shobdoZip;
            return new RamblerDirectAsrModelManager.OpenedStream(
                    new ByteArrayInputStream(payload), payload.length, url, null);
        });

        File installed = RamblerDirectAsrModelManager.downloadAndVerifySync(
                app, testShobdoPack, new AtomicBoolean(false));
        assertNotNull(installed);
        assertTrue(RamblerDirectAsrModelManager.isPackInstalled(app, RamblerOfflineModelCatalog.PACK_SHOBDO_EAR));
        assertTrue("Companion silero-vad-int8 must auto-install alongside ASR pack",
                RamblerDirectAsrModelManager.isPackInstalled(app, RamblerOfflineModelCatalog.PACK_SILERO_VAD));
    }

    // -------------------------------------------------------------------------
    // 6. Clean Offline Studio & Mic Permission Flow
    // -------------------------------------------------------------------------

    @Test
    public void offlineStudioReadinessCardCleanCatalogCollapsibleNmtLiveProgressAndMicIntentWork() {
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(true);
        Shadows.shadowOf(app).denyPermissions(Manifest.permission.RECORD_AUDIO);

        Intent intent = new Intent(app, RamblerEnhancementsActivity.class)
                .putExtra(RamblerEnhancementsActivity.EXTRA_SECTION,
                        RamblerEnhancementsActivity.SECTION_OFFLINE_VOICE)
                .putExtra(RamblerEnhancementsActivity.EXTRA_REQUEST_MIC_PERMISSION, true);

        ActivityController<RamblerEnhancementsActivity> ctrl =
                Robolectric.buildActivity(RamblerEnhancementsActivity.class, intent).setup();
        RamblerEnhancementsActivity act = ctrl.get();
        ShadowLooper.idleMainLooper();

        assertFalse(RamblerEnhancementsActivity.hasRecordAudioPermission(act));

        View root = act.findViewById(android.R.id.content);
        String text = collectAllText(root);
        assertTrue(text.contains("Offline readiness"));
        assertTrue(text.contains("Microphone permission"));
        assertTrue(text.contains("Grant"));
        assertTrue(text.contains("Native runtime ready"));
        assertTrue(text.contains("Active ASR packs"));
        assertTrue(text.contains("Download below"));

        // Curated 6 ASR packs rendered; no Shobdo Sense / Parakeet 0.6B / manual Silero VAD / legacy Whisper
        assertTrue(text.contains("Shobdo Ear FC22"));
        assertTrue(text.contains("Zipformer Bangla Streaming"));
        assertTrue(text.contains("Parakeet TDT-CTC 110M"));
        assertTrue(text.contains("Hex Whisper Tiny Q5_1"));
        assertTrue(text.contains("Hex Whisper Base Q5_1"));
        assertTrue(text.contains("Hex Whisper Small Q5_1"));
        assertFalse(text.contains("Whisper Tiny INT8 (Sherpa Legacy"));
        assertFalse(text.contains("Shobdo Sense v2"));
        assertFalse(text.contains("Parakeet 0.6B"));
        assertFalse(text.contains("Silero VAD (INT8"));

        // No 3-way voice mode selector and no confusing "Voice-only compact bar" copy
        assertFalse(text.contains("Voice typing mode"));
        assertFalse(text.contains("Voice-only compact bar"));
        assertTrue(text.contains("Show live partial text in header"));

        // NMT packs collapsed initially, expandable and remembered across refreshUi
        assertTrue(text.contains("Offline translation packs (optional)"));
        assertFalse(text.contains("Offline NMT: Bangla -> English"));
        View nmtToggle = root.findViewWithTag(HexOfflineStudioSection.TAG_NMT_TOGGLE_ROW);
        assertNotNull(nmtToggle);
        nmtToggle.performClick();
        ShadowLooper.idleMainLooper();

        assertTrue(HexOfflineStudioSection.isTranslatePacksExpanded(act));
        String expandedText = collectAllText(act.findViewById(android.R.id.content));
        assertTrue(expandedText.contains("Offline NMT: Bangla -> English"));
        assertTrue(expandedText.contains("Offline NMT: English -> Bangla"));

        // Toggling "Show live partial text in header" OFF writes voiceOnlyBar = true
        Switch partialSwitch = findSwitchForRowText(act.findViewById(android.R.id.content),
                "Show live partial text in header");
        assertNotNull(partialSwitch);
        assertTrue(partialSwitch.isChecked());
        ((View) partialSwitch.getParent().getParent()).performClick();
        ShadowLooper.idleMainLooper();
        assertTrue(HexOfflineSettings.snapshot(act).voiceOnlyBar);

        // Live ProgressBar updates via ProgressListener even after leaving & returning to Studio
        View progressCard = act.findViewById(android.R.id.content)
                .findViewWithTag(HexOfflineStudioSection.TAG_PROGRESS_CARD);
        assertNotNull(progressCard);
        assertEquals(View.GONE, progressCard.getVisibility());

        RamblerDirectAsrModelManager.publishSnapshotForTesting(
                new RamblerDirectAsrModelManager.DownloadProgressSnapshot(
                        RamblerOfflineModelCatalog.PACK_SHOBDO_EAR, true, false, 42, 420L, 1000L,
                        "Downloading Shobdo Ear... 42%", null, false));
        ShadowLooper.idleMainLooper();
        assertEquals(View.VISIBLE, progressCard.getVisibility());
        ProgressBar pb = findFirstProgressBar(progressCard);
        assertNotNull(pb);
        assertEquals(42, pb.getProgress());

        // Navigate away to Hub and return to Studio -> progress listener re-subscribes and keeps updating
        act.openSectionForTesting(null);
        ShadowLooper.idleMainLooper();
        act.openSectionForTesting(RamblerEnhancementsActivity.SECTION_OFFLINE_VOICE);
        ShadowLooper.idleMainLooper();
        RamblerDirectAsrModelManager.publishSnapshotForTesting(
                new RamblerDirectAsrModelManager.DownloadProgressSnapshot(
                        RamblerOfflineModelCatalog.PACK_SHOBDO_EAR, true, true, 75, 750L, 1000L,
                        "Extracting model... 75%", null, false));
        ShadowLooper.idleMainLooper();
        View returnedProgressCard = act.findViewById(android.R.id.content)
                .findViewWithTag(HexOfflineStudioSection.TAG_PROGRESS_CARD);
        assertNotNull(returnedProgressCard);
        assertEquals(View.VISIBLE, returnedProgressCard.getVisibility());
        assertTrue(collectAllText(returnedProgressCard).contains("Extracting model... 75%"));
        ProgressBar returnedPb = findFirstProgressBar(returnedProgressCard);
        assertNotNull(returnedPb);
        assertEquals(75, returnedPb.getProgress());

        // Clear progress snapshot before testing permission UI
        RamblerDirectAsrModelManager.publishSnapshotForTesting(null);
        ShadowLooper.idleMainLooper();

        // Test onRequestPermissionsResult grant & permanent denial branches
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.RECORD_AUDIO);
        act.onRequestPermissionsResult(
                4201,
                new String[] {Manifest.permission.RECORD_AUDIO},
                new int[] {PackageManager.PERMISSION_GRANTED});
        ShadowLooper.idleMainLooper();
        assertEquals("Microphone permission granted.", ShadowToast.getTextOfLatestToast());
        assertTrue(collectAllText(act.findViewById(android.R.id.content)).contains("Granted"));

        Shadows.shadowOf(app).denyPermissions(Manifest.permission.RECORD_AUDIO);
        act.onRequestPermissionsResult(
                4201,
                new String[] {Manifest.permission.RECORD_AUDIO},
                new int[] {PackageManager.PERMISSION_DENIED});
        ShadowLooper.idleMainLooper();
        AlertDialog permDialog = ShadowAlertDialog.getLatestAlertDialog();
        assertNotNull("Expected App Settings fallback dialog on permanent denial", permDialog);
        permDialog.dismiss();
    }

    // -------------------------------------------------------------------------
    // 7. RamblerOfflineVoiceController Hardening
    // -------------------------------------------------------------------------

    @Test
    public void controllerCancelClearsPartialPrivacyFailsClosedMicDeniedGatesAndNoSpaceAfterNewline()
            throws Exception {
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(true);
        RamblerEnhancementsSettings.writeVoiceTypingMode(app, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE);
        HexOfflineSettings.writeBoolean(app, HexOfflineSettings.PREF_KEY_VAD_STREAMING, true);
        HexOfflineSettings.writeInt(app, HexOfflineSettings.PREF_KEY_VAD_PAUSE_MS, 200);
        HexOfflineSettings.writeInt(app, HexOfflineSettings.PREF_KEY_SILENCE_AUTO_STOP_MS, 0);
        HexOfflineSettings.writeStyle(app, HexOfflineSettings.STYLE_VERBATIM);

        TestImeService ims = Robolectric.setupService(TestImeService.class);
        ims.initBuffer("");
        EditorInfo normalField = makeEditorInfo(InputType.TYPE_CLASS_TEXT, 0);
        ims.currentEditorInfo = normalField;
        RamblerOfflineVoiceController.onInputViewStarted(ims);

        AtomicInteger recorderStarts = new AtomicInteger(0);
        RamblerOfflineVoiceController.setRecorderFactoryForTesting(() -> new RamblerDirectAsrEngine.AudioRecorder() {
            @Override public boolean start(int sampleRateHz) { recorderStarts.incrementAndGet(); return true; }
            @Override public int read(short[] buffer, int offset, int maxSamples) { return -1; }
            @Override public void stopAndRelease() {}
        });

        RamblerOfflineVoiceController.OfflineSpeechBackend readyBackend =
                new RamblerOfflineVoiceController.OfflineSpeechBackend() {
                    @Override public boolean isReady(Context ctx, String e, String l) { return true; }
                    @Override public String getMissingModelMessage(Context ctx, String e, String l) { return ""; }
                    @Override public String transcribePartial(Context ctx, short[] p, int c, String e, String l) {
                        return "partial draft";
                    }
                    @Override public String transcribeFinal(Context ctx, short[] p, int c, String e, String l) {
                        return "hello";
                    }
                };
        RamblerOfflineVoiceController.setSpeechBackend(readyBackend);

        // 1. RECORD_AUDIO denied gate -> clean prompt, never activates recording session
        RamblerOfflineVoiceController.setRecordAudioPermissionForTesting(false);
        assertTrue(RamblerOfflineVoiceController.startSession(app, ims));
        ShadowLooper.idleMainLooper();
        assertFalse(RamblerOfflineVoiceController.isSessionActive());
        assertEquals(0, recorderStarts.get());

        // 2. Password & incognito fail-closed -> consumes -10042 without starting session
        RamblerOfflineVoiceController.setRecordAudioPermissionForTesting(true);
        ims.currentEditorInfo = makeEditorInfo(
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD, 0);
        assertTrue(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceKeyCode(-10042));
        assertFalse(RamblerOfflineVoiceController.isSessionActive());
        assertEquals(0, recorderStarts.get());

        ims.currentEditorInfo = makeEditorInfo(
                InputType.TYPE_CLASS_TEXT, EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
        assertTrue(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceKeyCode(-10042));
        assertFalse(RamblerOfflineVoiceController.isSessionActive());
        assertEquals(0, recorderStarts.get());

        // 3. Cancel clears partial composing text instead of committing it
        ims.currentEditorInfo = normalField;
        CountDownLatch partialEmitted = new CountDownLatch(1);
        RamblerOfflineVoiceController.setSpeechBackend(new RamblerOfflineVoiceController.OfflineSpeechBackend() {
            @Override public boolean isReady(Context ctx, String e, String l) { return true; }
            @Override public String getMissingModelMessage(Context ctx, String e, String l) { return ""; }
            @Override public String transcribePartial(Context ctx, short[] p, int c, String e, String l) {
                partialEmitted.countDown();
                return "partial draft";
            }
            @Override public String transcribeFinal(Context ctx, short[] p, int c, String e, String l) {
                return "should not commit";
            }
        });
        AtomicInteger cancelReads = new AtomicInteger(0);
        RamblerOfflineVoiceController.setRecorderFactoryForTesting(() -> new RamblerDirectAsrEngine.AudioRecorder() {
            @Override public boolean start(int sampleRateHz) { recorderStarts.incrementAndGet(); return true; }
            @Override
            public int read(short[] buffer, int offset, int maxSamples) {
                int r = cancelReads.incrementAndGet();
                int n = Math.min(640, maxSamples);
                // First 8 reads: loud speech; then silence to trigger VAD pause partial (>200ms)
                short val = r <= 8 ? (short) 7000 : (short) 0;
                for (int i = 0; i < n; i++) buffer[offset + i] = val;
                try { Thread.sleep(15L); } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    return -1;
                }
                return r <= 200 ? n : -1;
            }
            @Override public void stopAndRelease() {}
        });

        assertTrue(RamblerOfflineVoiceController.startSession(app, ims));
        for (int step = 0; step < 50 && partialEmitted.getCount() > 0; step++) {
            ShadowLooper.idleMainLooper(60, TimeUnit.MILLISECONDS);
            Thread.sleep(15L);
        }
        assertEquals("Expected partial emission before cancel", 0L, partialEmitted.getCount());
        for (int step = 0; step < 20 && ims.ic.composing.length() == 0; step++) {
            ShadowLooper.idleMainLooper(20, TimeUnit.MILLISECONDS);
            Thread.sleep(10L);
        }
        assertEquals("partial draft", ims.ic.composing.toString());

        RamblerOfflineVoiceController.cancelActive();
        ShadowLooper.idleMainLooper(50, TimeUnit.MILLISECONDS);
        Thread.sleep(40L);
        ShadowLooper.idleMainLooper();
        assertFalse(RamblerOfflineVoiceController.isSessionActive());
        assertEquals("Cancel must NEVER commit partial composing text", "", ims.ic.committed.toString());
        assertEquals("", ims.ic.composing.toString());

        // 4. Calibrated AdaptiveVadTracker rejects ambient noise & detects speech
        RamblerOfflineVoiceController.AdaptiveVadTracker tracker =
                new RamblerOfflineVoiceController.AdaptiveVadTracker();
        for (int i = 0; i < 5; i++) {
            assertFalse("Ambient noise 0.18f must not falsely trigger speech", tracker.updateAndDetectSpeech(0.18f));
        }
        assertTrue("Calibrated threshold must exceed ambient floor + margin", tracker.currentThreshold() >= 0.25f);
        assertFalse(tracker.updateAndDetectSpeech(0.22f));
        assertTrue("Speech RMS 0.50f must trigger speech", tracker.updateAndDetectSpeech(0.50f));

        // 5. Commit trailing newline without adding an extra trailing space
        ims.initBuffer("");
        Class<?> sessionCls = Class.forName(
                "dev.abotmaker.ramblerenhancements.RamblerOfflineVoiceController$ActiveSession");
        Constructor<?> sessionCtor = sessionCls.getDeclaredConstructor(
                Context.class, InputMethodService.class, EditorInfo.class, HexOfflineSettings.Snapshot.class);
        sessionCtor.setAccessible(true);
        Object newlineSession = sessionCtor.newInstance(
                app, ims, normalField, HexOfflineSettings.Snapshot.defaults());
        Method commitMethod = RamblerOfflineVoiceController.class.getDeclaredMethod(
                "commitFinalOnMain", sessionCls, String.class, String.class, boolean.class, int.class);
        commitMethod.setAccessible(true);
        commitMethod.invoke(null, newlineSession, "line one\n", "line one\n", false, 0);
        assertEquals("line one\n", ims.ic.committed.toString());

        // And non-whitespace ending commits with a trailing space
        ims.initBuffer("");
        Object spaceSession = sessionCtor.newInstance(
                app, ims, normalField, HexOfflineSettings.Snapshot.defaults());
        commitMethod.invoke(null, spaceSession, "hello", "hello", false, 0);
        assertEquals("hello ", ims.ic.committed.toString());
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static final class DeadTestBinder implements IBinder {
        @Override public String getInterfaceDescriptor() { return RamblerOfflineIpc.DESCRIPTOR; }
        @Override public boolean pingBinder() { return true; }
        @Override public boolean isBinderAlive() { return true; }
        @Override public IInterface queryLocalInterface(String descriptor) { return null; }
        @Override public void dump(FileDescriptor fd, String[] args) {}
        @Override public void dumpAsync(FileDescriptor fd, String[] args) {}
        @Override
        public boolean transact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            throw new DeadObjectException("Simulated :offline_voice death");
        }
        @Override public void linkToDeath(DeathRecipient recipient, int flags) {}
        @Override public boolean unlinkToDeath(DeathRecipient recipient, int flags) { return false; }
    }

    private static void assertThrowsIllegalState(Runnable action) {
        try {
            action.run();
            fail("Expected IllegalStateException");
        } catch (IllegalStateException expected) {
            assertNotNull(expected.getMessage());
        }
    }

    private static byte[] gzip(byte[] raw) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gz = new GZIPOutputStream(baos)) {
            gz.write(raw);
        }
        return baos.toByteArray();
    }

    private static byte[] buildTestZip(Object... nameAndBytesPairs) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(baos)) {
            for (int i = 0; i + 1 < nameAndBytesPairs.length; i += 2) {
                String entryName = (String) nameAndBytesPairs[i];
                byte[] content = (byte[]) nameAndBytesPairs[i + 1];
                zos.putNextEntry(new ZipEntry(entryName));
                zos.write(content);
                zos.closeEntry();
            }
        }
        return baos.toByteArray();
    }

    private static void installStubPack(Context ctx, String packId) throws Exception {
        RamblerDirectAsrModelManager.ModelPackDescriptor pack = RamblerOfflineModelCatalog.findPack(packId);
        assertNotNull(pack);
        File dir = RamblerDirectAsrModelManager.getPackDir(ctx, pack.id);
        assertNotNull(dir);
        assertTrue(dir.exists() || dir.mkdirs());
        for (String rel : pack.requiredFiles) {
            File out = new File(dir, rel);
            try (FileOutputStream fos = new FileOutputStream(out)) {
                fos.write("stub".getBytes(StandardCharsets.UTF_8));
            }
        }
    }

    private static String collectAllText(View view) {
        if (view == null) return "";
        StringBuilder sb = new StringBuilder();
        collectTextRecursive(view, sb);
        return sb.toString();
    }

    private static void collectTextRecursive(View view, StringBuilder sb) {
        if (view == null || view.getVisibility() == View.GONE) return;
        if (view instanceof TextView tv && tv.getText() != null) {
            sb.append(tv.getText()).append('\n');
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectTextRecursive(vg.getChildAt(i), sb);
            }
        }
    }

    private static ProgressBar findFirstProgressBar(View view) {
        if (view instanceof ProgressBar pb) return pb;
        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                ProgressBar hit = findFirstProgressBar(vg.getChildAt(i));
                if (hit != null) return hit;
            }
        }
        return null;
    }

    private static Switch findSwitchForRowText(View view, String needle) {
        if (view instanceof LinearLayout ll) {
            String rowText = collectAllText(ll);
            if (rowText.contains(needle) && ll.getChildCount() >= 1) {
                for (int i = 0; i < ll.getChildCount(); i++) {
                    View c = ll.getChildAt(i);
                    if (c instanceof ViewGroup rowTop) {
                        for (int j = 0; j < rowTop.getChildCount(); j++) {
                            if (rowTop.getChildAt(j) instanceof Switch sw) {
                                return sw;
                            }
                        }
                    }
                }
            }
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                Switch found = findSwitchForRowText(vg.getChildAt(i), needle);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static EditorInfo makeEditorInfo(int inputType, int imeOptions) {
        EditorInfo info = new EditorInfo();
        info.packageName = "com.example.chat";
        info.fieldId = 42;
        info.inputType = inputType;
        info.imeOptions = imeOptions;
        return info;
    }

    public static final class TestImeService extends InputMethodService {
        EditorInfo currentEditorInfo;
        RecordingInputConnection ic;

        void initBuffer(String initialText) {
            ic = new RecordingInputConnection(new View(this), initialText);
        }

        @Override
        public InputConnection getCurrentInputConnection() {
            return ic;
        }

        @Override
        public EditorInfo getCurrentInputEditorInfo() {
            return currentEditorInfo;
        }
    }

    private static final class RecordingInputConnection extends BaseInputConnection {
        final StringBuilder committed;
        final StringBuilder composing = new StringBuilder();

        RecordingInputConnection(View targetView, String initialText) {
            super(targetView, false);
            this.committed = new StringBuilder(initialText == null ? "" : initialText);
        }

        @Override public boolean beginBatchEdit() { return true; }
        @Override public boolean endBatchEdit() { return true; }

        @Override
        public boolean setComposingText(CharSequence text, int newCursorPosition) {
            composing.setLength(0);
            if (text != null) composing.append(text);
            return true;
        }

        @Override
        public boolean finishComposingText() {
            if (composing.length() > 0) {
                committed.append(composing);
                composing.setLength(0);
            }
            return true;
        }

        @Override
        public boolean commitText(CharSequence text, int newCursorPosition) {
            composing.setLength(0);
            if (text != null) committed.append(text);
            return true;
        }

        @Override
        public CharSequence getTextBeforeCursor(int n, int flags) {
            if (n <= 0) return "";
            int len = committed.length();
            return committed.substring(Math.max(0, len - n), len);
        }

        @Override
        public CharSequence getTextAfterCursor(int n, int flags) {
            return "";
        }
    }
}
