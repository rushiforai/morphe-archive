package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.content.ComponentCallbacks2;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.ContextWrapper;
import android.os.Binder;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.UserManager;

import org.json.JSONObject;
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
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

import java.io.File;
import java.io.FileOutputStream;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Tests {@link RamblerOfflineIpc}, {@link RamblerOfflineInferenceService},
 * {@link RamblerOfflineNativeLoader}, and {@link RamblerOfflineVoiceController} backend routing.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerOfflineNativeLoaderAndIpcTest {
    @Rule
    public final TemporaryFolder tmp = new TemporaryFolder();

    private Context ctx;

    @Before
    public void setUp() {
        ctx = RuntimeEnvironment.getApplication();
        RamblerOfflineVoiceController.resetBackendToDefault();
        RamblerOfflineInferenceService.setTranslateDelegate(null);
    }

    @After
    public void tearDown() {
        RamblerOfflineVoiceController.resetBackendToDefault();
        RamblerOfflineInferenceService.setTranslateDelegate(null);
        RamblerOfflineVoiceBackendClient.getInstance().resetBindingForTesting(ctx);
    }

    @Test
    public void pcmLittleEndianPackingRoundTripsSliceWithExtremes() {
        short[] samples = {999, Short.MIN_VALUE, -1234, 0, 1, Short.MAX_VALUE, -999};
        byte[] packed = RamblerOfflineIpc.shortsToLittleEndianBytes(samples, 1, 5);
        assertEquals(10, packed.length);

        short[] unpacked = RamblerOfflineIpc.littleEndianBytesToShorts(packed);
        assertArrayEquals(new short[] {Short.MIN_VALUE, -1234, 0, 1, Short.MAX_VALUE}, unpacked);
        assertEquals(0, RamblerOfflineIpc.littleEndianBytesToShorts(null).length);
        assertEquals(0, RamblerOfflineIpc.littleEndianBytesToShorts(new byte[] {1}).length);
    }

    @Test
    public void binderProtocolDispatchesAllTransactionsAndPropagatesExceptions() throws RemoteException {
        AtomicReference<String> lastSession = new AtomicReference<>("");
        AtomicBoolean ended = new AtomicBoolean(false);
        AtomicBoolean unloaded = new AtomicBoolean(false);
        StringBuilder audioLen = new StringBuilder();

        Binder server = RamblerOfflineIpc.createServerBinder(new RamblerOfflineIpc.ServiceHandler() {
            @Override
            public String onPing() {
                return "{\"ok\":true}";
            }

            @Override
            public void onBeginAudio(String sessionId) {
                lastSession.set(sessionId);
            }

            @Override
            public void onAppendAudio(String sessionId, byte[] pcm16Le) {
                audioLen.append(sessionId).append(':').append(pcm16Le.length).append(';');
            }

            @Override
            public String onTranscribe(String sessionId, String packId, String language, boolean isPartial, boolean useVad) {
                return packId + "|" + language + "|" + isPartial + "|" + useVad;
            }

            @Override
            public void onEndAudio(String sessionId) {
                ended.set(sessionId.equals(lastSession.get()));
            }

            @Override
            public void onUnloadIdle() {
                unloaded.set(true);
            }

            @Override
            public String onTranslateOffline(String packId, String text, String sourceLang, String targetLang) {
                if ("fail".equals(packId)) {
                    throw new UnsupportedOperationException("NMT missing");
                }
                return sourceLang + "->" + targetLang + ":" + text;
            }
        });

        assertEquals("{\"ok\":true}", RamblerOfflineIpc.ping(server));
        RamblerOfflineIpc.beginAudio(server, "s-1");
        RamblerOfflineIpc.appendAudioShorts(server, "s-1", new short[] {10, -20, 30}, 0, 3);
        assertEquals("s-1:6;", audioLen.toString());
        assertEquals("shobdo|bn|false|true", RamblerOfflineIpc.transcribe(server, "s-1", "shobdo", "bn", false, true));
        RamblerOfflineIpc.endAudio(server, "s-1");
        assertTrue(ended.get());
        RamblerOfflineIpc.unloadIdle(server);
        assertTrue(unloaded.get());
        assertEquals("bn->en:hello", RamblerOfflineIpc.translateOffline(server, "nmt", "hello", "bn", "en"));

        boolean threw = false;
        try {
            RamblerOfflineIpc.translateOffline(server, "fail", "hello", "bn", "en");
        } catch (RuntimeException expected) {
            threw = expected.getMessage().contains("NMT missing");
        }
        assertTrue("Expected Binder exception message propagation", threw);
    }

    @Test
    public void isolatedServiceBinderTracksAudioAndOfflineTranslateDelegate() throws Exception {
        RamblerOfflineInferenceService service =
                Robolectric.buildService(RamblerOfflineInferenceService.class).create().get();
        IBinder binder = service.onBind(new Intent());
        assertNotNull(binder);

        JSONObject ping = new JSONObject(RamblerOfflineIpc.ping(binder));
        assertEquals(":offline_voice", ping.getString("process"));
        assertFalse(ping.getBoolean("ok"));

        RamblerOfflineIpc.beginAudio(binder, "sess-a");
        RamblerOfflineIpc.appendAudioShorts(binder, "sess-a", new short[] {1, 2, 3}, 0, 3);
        RamblerOfflineIpc.endAudio(binder, "sess-a");

        boolean unsupportedThrew = false;
        try {
            RamblerOfflineIpc.translateOffline(binder, "p", "hi", "en", "bn");
        } catch (RuntimeException expected) {
            unsupportedThrew = true;
        }
        assertTrue(unsupportedThrew);

        RamblerOfflineInferenceService.setTranslateDelegate(
                (c, packId, text, src, dst) -> packId + ":" + src + "->" + dst + ":" + text);
        assertEquals("nmt-bn-en:bn->en:hi", RamblerOfflineIpc.translateOffline(binder, "nmt-bn-en", "hi", "bn", "en"));

        service.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW);
        service.onDestroy();
    }

    @Test
    public void controllerBackendResetAndNativeSupportChecksWorkCleanly() throws Exception {
        assertSame(RamblerOfflineVoiceBackendClient.getInstance(), RamblerOfflineVoiceController.getSpeechBackend());
        RamblerOfflineVoiceController.setSpeechBackend(null);
        assertNull(RamblerOfflineVoiceController.getSpeechBackend());
        RamblerOfflineVoiceController.resetBackendToDefault();
        assertSame(RamblerOfflineVoiceBackendClient.getInstance(), RamblerOfflineVoiceController.getSpeechBackend());

        assertFalse(RamblerOfflineNativeLoader.hasPackagedAssets(null));
        assertFalse(RamblerOfflineNativeLoader.hasPackagedAssets(ctx));
        assertFalse(RamblerOfflineNativeLoader.ensureLoaded(ctx));
        assertFalse(RamblerOfflineNativeLoader.isLoaded());
        assertFalse(RamblerOfflineNativeLoader.getLastError().isEmpty());

        File fakeNativeDir = tmp.newFolder("lib-arm64");
        Context fakeNativeCtx = new ContextWrapper(ctx) {
            @Override
            public ApplicationInfo getApplicationInfo() {
                ApplicationInfo ai = new ApplicationInfo(super.getApplicationInfo());
                ai.nativeLibraryDir = fakeNativeDir.getAbsolutePath();
                return ai;
            }
        };
        assertFalse(RamblerDirectAsrModelManager.hasNativeRuntimeSupport(fakeNativeCtx));
        File fakeSo = new File(fakeNativeDir, RamblerDirectAsrModelManager.NATIVE_LIBRARY_FILE);
        try (FileOutputStream fos = new FileOutputStream(fakeSo)) {
            fos.write(new byte[] {0x7F, 'E', 'L', 'F'});
        }
        assertTrue(RamblerDirectAsrModelManager.hasNativeRuntimeSupport(fakeNativeCtx));

        // ABI list matching (supports x86_64 + arm64-v8a KVM emulators and sparse Robolectric env)
        assertTrue(RamblerOfflineNativeLoader.supportsArm64Abi(new String[] {"x86_64", "arm64-v8a"}));
        assertTrue(RamblerOfflineNativeLoader.supportsArm64Abi(new String[] {"arm64-v8a"}));
        assertFalse(RamblerOfflineNativeLoader.supportsArm64Abi(new String[] {"armeabi-v7a", "x86"}));
        assertTrue(RamblerOfflineNativeLoader.supportsArm64Abi(new String[0]));

        // Direct-Boot locked state returns false cleanly without crashing
        UserManager um = ctx.getSystemService(UserManager.class);
        if (um != null) {
            Shadows.shadowOf(um).setUserUnlocked(false);
            try {
                assertFalse(RamblerOfflineNativeLoader.ensureLoaded(ctx));
                assertTrue(RamblerOfflineNativeLoader.getLastError().toLowerCase().contains("locked"));
            } finally {
                Shadows.shadowOf(um).setUserUnlocked(true);
            }
        }
    }
}
