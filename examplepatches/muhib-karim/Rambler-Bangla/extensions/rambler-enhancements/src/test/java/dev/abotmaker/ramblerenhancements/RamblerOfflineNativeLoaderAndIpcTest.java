package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.content.*;
import android.content.pm.ApplicationInfo;
import android.os.*;

import org.json.JSONObject;
import org.junit.*;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

import java.io.*;
import java.util.concurrent.atomic.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerOfflineNativeLoaderAndIpcTest {
    @Rule public final TemporaryFolder tmp = new TemporaryFolder();
    private Context ctx;

    @Before public void setUp() { ctx = RuntimeEnvironment.getApplication(); reset(); }
    @After public void tearDown() { reset(); RamblerOfflineVoiceBackendClient.getInstance().resetBindingForTesting(ctx); }

    private void reset() {
        RamblerOfflineVoiceController.resetBackendToDefault();
        RamblerOfflineInferenceService.setTranslateDelegate(null);
    }

    @Test
    public void pcmLittleEndianPackingRoundTripsSliceWithExtremes() {
        short[] samples = {999, Short.MIN_VALUE, -1234, 0, 1, Short.MAX_VALUE, -999};
        byte[] packed = RamblerOfflineIpc.shortsToLittleEndianBytes(samples, 1, 5);
        assertEquals(10, packed.length);
        assertArrayEquals(new short[]{Short.MIN_VALUE, -1234, 0, 1, Short.MAX_VALUE}, RamblerOfflineIpc.littleEndianBytesToShorts(packed));
        assertEquals(0, RamblerOfflineIpc.littleEndianBytesToShorts(null).length);
        assertEquals(0, RamblerOfflineIpc.littleEndianBytesToShorts(new byte[]{1}).length);
    }

    @Test
    public void binderProtocolDispatchesAllTransactionsAndPropagatesExceptions() throws RemoteException {
        AtomicReference<String> lastSess = new AtomicReference<>("");
        AtomicBoolean ended = new AtomicBoolean(), unloaded = new AtomicBoolean();
        StringBuilder len = new StringBuilder();
        Binder server = RamblerOfflineIpc.createServerBinder(new RamblerOfflineIpc.ServiceHandler() {
            @Override public String onPing() { return "{\"ok\":true}"; }
            @Override public void onBeginAudio(String s) { lastSess.set(s); }
            @Override public void onAppendAudio(String s, byte[] p) { len.append(s).append(':').append(p.length).append(';'); }
            @Override public String onTranscribe(String s, String p, String l, boolean pa, boolean v) { return p + "|" + l + "|" + pa + "|" + v; }
            @Override public void onEndAudio(String s) { ended.set(s.equals(lastSess.get())); }
            @Override public void onUnloadIdle() { unloaded.set(true); }
            @Override public String onTranslateOffline(String p, String t, String s, String d) {
                if ("fail".equals(p)) throw new UnsupportedOperationException("NMT missing");
                return s + "->" + d + ":" + t;
            }
        });
        assertEquals("{\"ok\":true}", RamblerOfflineIpc.ping(server));
        RamblerOfflineIpc.beginAudio(server, "s-1");
        RamblerOfflineIpc.appendAudioShorts(server, "s-1", new short[]{10, -20, 30}, 0, 3);
        assertEquals("s-1:6;", len.toString());
        assertEquals("shobdo|bn|false|true", RamblerOfflineIpc.transcribe(server, "s-1", "shobdo", "bn", false, true));
        RamblerOfflineIpc.endAudio(server, "s-1"); assertTrue(ended.get());
        RamblerOfflineIpc.unloadIdle(server); assertTrue(unloaded.get());
        assertEquals("bn->en:hello", RamblerOfflineIpc.translateOffline(server, "nmt", "hello", "bn", "en"));
        boolean threw = false;
        try { RamblerOfflineIpc.translateOffline(server, "fail", "hello", "bn", "en"); }
        catch (RuntimeException e) { threw = e.getMessage().contains("NMT missing"); }
        assertTrue(threw);
    }

    @Test
    public void isolatedServiceBinderTracksAudioAndOfflineTranslateDelegate() throws Exception {
        RamblerOfflineInferenceService svc = Robolectric.buildService(RamblerOfflineInferenceService.class).create().get();
        IBinder binder = svc.onBind(new Intent()); assertNotNull(binder);
        JSONObject ping = new JSONObject(RamblerOfflineIpc.ping(binder));
        assertEquals(":offline_voice", ping.getString("process")); assertFalse(ping.getBoolean("ok"));
        RamblerOfflineIpc.beginAudio(binder, "sess-a");
        RamblerOfflineIpc.appendAudioShorts(binder, "sess-a", new short[]{1, 2, 3}, 0, 3);
        RamblerOfflineIpc.endAudio(binder, "sess-a");
        boolean threw = false;
        try { RamblerOfflineIpc.translateOffline(binder, "p", "hi", "en", "bn"); } catch (RuntimeException expected) { threw = true; }
        assertTrue(threw);
        RamblerOfflineInferenceService.setTranslateDelegate((c, pid, t, s, d) -> pid + ":" + s + "->" + d + ":" + t);
        assertEquals("nmt-bn-en:bn->en:hi", RamblerOfflineIpc.translateOffline(binder, "nmt-bn-en", "hi", "bn", "en"));
        svc.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW); svc.onDestroy();
    }

    @Test
    public void controllerBackendResetAndNativeSupportChecksWorkCleanly() throws Exception {
        assertSame(RamblerOfflineVoiceBackendClient.getInstance(), RamblerOfflineVoiceController.getSpeechBackend());
        RamblerOfflineVoiceController.setSpeechBackend(null); assertNull(RamblerOfflineVoiceController.getSpeechBackend());
        RamblerOfflineVoiceController.resetBackendToDefault();
        assertSame(RamblerOfflineVoiceBackendClient.getInstance(), RamblerOfflineVoiceController.getSpeechBackend());

        assertFalse(RamblerOfflineNativeLoader.hasPackagedAssets(null) || RamblerOfflineNativeLoader.hasPackagedAssets(ctx)
                || RamblerOfflineNativeLoader.ensureLoaded(ctx) || RamblerOfflineNativeLoader.isLoaded() || RamblerOfflineNativeLoader.getLastError().isEmpty());

        File natDir = tmp.newFolder("lib-arm64");
        Context natCtx = new ContextWrapper(ctx) {
            @Override public ApplicationInfo getApplicationInfo() {
                ApplicationInfo ai = new ApplicationInfo(super.getApplicationInfo()); ai.nativeLibraryDir = natDir.getAbsolutePath(); return ai;
            }
        };
        assertFalse(RamblerDirectAsrModelManager.hasNativeRuntimeSupport(natCtx));
        try (FileOutputStream fos = new FileOutputStream(new File(natDir, RamblerDirectAsrModelManager.NATIVE_LIBRARY_FILE))) { fos.write(new byte[]{0x7F, 'E', 'L', 'F'}); }
        assertTrue(RamblerDirectAsrModelManager.hasNativeRuntimeSupport(natCtx));

        assertTrue(RamblerOfflineNativeLoader.supportsArm64Abi(new String[]{"x86_64", "arm64-v8a"}));
        assertTrue(RamblerOfflineNativeLoader.supportsArm64Abi(new String[]{"arm64-v8a"}));
        assertFalse(RamblerOfflineNativeLoader.supportsArm64Abi(new String[]{"armeabi-v7a", "x86"}));
        assertTrue(RamblerOfflineNativeLoader.supportsArm64Abi(new String[0]));

        UserManager um = ctx.getSystemService(UserManager.class);
        if (um != null) {
            Shadows.shadowOf(um).setUserUnlocked(false);
            try { assertFalse(RamblerOfflineNativeLoader.ensureLoaded(ctx)); assertTrue(RamblerOfflineNativeLoader.getLastError().toLowerCase().contains("locked")); }
            finally { Shadows.shadowOf(um).setUserUnlocked(true); }
        }
    }
}
