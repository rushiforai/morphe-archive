package app.template.extension.phaseai.kimi;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;

import app.template.extension.phaseai.PhaseAiSettings;
import app.template.extension.phaseai.SettingStore;

import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executor;

public class KimiHooksTest {
    @Before
    public void setUp() throws Exception {
        PhaseAiSettings.init(new FakeStore());
        PhaseAiSettings.reset();
        for (String status : new String[]{"trackers", "gatedModels", "abFeatures",
                "debugPanels", "asrProvider"}) {
            KimiSettingsStatus.setInstalledForTests(status, false);
        }
        com.moonshot.kimichat.abconfig.b.reset();
        clearPending();
    }

    @Test
    public void googleSignInRequestDetectionOnlyMatchesGoogleIdOptions() {
        assertFalse(KimiHooks.isKimiGoogleSignInRequest(null));
        assertFalse(KimiHooks.isKimiGoogleSignInRequest(new Object()));
        assertTrue(KimiHooks.isKimiGoogleSignInRequest(new FakeRequest(Collections.singletonList(
                new com.google.android.libraries.identity.googleid.FakeOption()))));
        assertFalse(KimiHooks.isKimiGoogleSignInRequest(new FakeRequest(
                Collections.singletonList(new Object()))));
        assertFalse(KimiHooks.isKimiGoogleSignInRequest(new FakeRequest(Collections.emptyList())));
    }

    @Test
    public void handleGoogleSignInRejectsMissingContextOrCallback() throws Exception {
        assertFalse(KimiHooks.handleGoogleSignIn(null, null, null, null, null));
        assertFalse(KimiHooks.handleGoogleSignIn(null, null, null, null, new RecordingCallback()));
        assertNull(pending("pendingCallback"));
        assertNull(pending("pendingExecutor"));
        assertNull(pending("pendingClientId"));
        assertNull(pending("pendingNonce"));
    }

    @Test
    public void responseClassMatchesKimiReleaseLayouts() {
        assertEquals("h6.q", KimiHooks.responseClassName("h6.n"));
        assertEquals("h6.r", KimiHooks.responseClassName("h6.o"));
        assertEquals("h6.r", KimiHooks.responseClassName("some.other.Credential"));
    }

    @Test
    public void findCredentialClassPrefersTheBundleStringCredential() throws Exception {
        assertEquals("h6.n", KimiHooks.findCredentialClass().getName());
    }

    @Test
    public void deliverErrorUsesNew3_2_6CallbackMethodAndClearsPending() throws Exception {
        RecordingCallback callback = new RecordingCallback();
        setPending(callback, directExecutor(), "client.apps.googleusercontent.com", "nonce");
        KimiHooks.deliverNativeSignInResult(Activity.RESULT_CANCELED, null, "cancelled");

        assertTrue(callback.delivered);
        assertNull(callback.response);
        assertTrue(callback.error instanceof i6.d);
        assertEquals("cancelled", ((Throwable) callback.error).getMessage());
        assertPendingCleared();
    }

    @Test
    public void deliverNoCredentialUsesNonCanceledException() throws Exception {
        RecordingCallback callback = new RecordingCallback();
        setPending(callback, directExecutor(), "client.apps.googleusercontent.com", "nonce");
        KimiHooks.deliverNativeSignInResult(Activity.RESULT_OK, null, null);

        assertTrue(callback.delivered);
        assertTrue(callback.error instanceof i6.j);
        assertEquals("Google sign-in was not completed", ((Throwable) callback.error).getMessage());
        assertPendingCleared();
    }

    @Test
    public void legacyCallbackDStillReceivesError() throws Exception {
        LegacyCallback callback = new LegacyCallback();
        setPending(callback, directExecutor(), "client.apps.googleusercontent.com", "nonce");
        KimiHooks.deliverNativeSignInResult(Activity.RESULT_CANCELED, null, "stopped");

        assertTrue(callback.delivered);
        assertTrue(callback.error instanceof i6.d);
        assertEquals("stopped", ((Throwable) callback.error).getMessage());
    }

    @Test
    public void resultCallbackReceivesCredentialResponse() throws Exception {
        Method invokeResult = KimiHooks.class.getDeclaredMethod(
                "invokeResult", Object.class, Object.class);
        invokeResult.setAccessible(true);
        RecordingCallback callback = new RecordingCallback();
        Object response = new Object();
        invokeResult.invoke(null, callback, response);

        assertTrue(callback.delivered);
        assertNull(callback.error);
        assertSame(response, callback.response);
    }

    @Test
    public void deliveringWithoutPendingRequestIsANoOp() throws Exception {
        KimiHooks.deliverNativeSignInResult(Activity.RESULT_CANCELED, null, "nothing");
        assertNull(pending("pendingCallback"));
    }

    private static final class FakeRequest {
        @SuppressWarnings("unused")
        private final List<Object> options;

        FakeRequest(List<Object> options) {
            this.options = options;
        }
    }

    private static final class RecordingCallback {
        boolean delivered;
        Object response;
        Object error;

        public void a(Object error) {
            this.delivered = true;
            this.error = error;
        }

        public void onResult(Object response) {
            this.delivered = true;
            this.response = response;
        }
    }

    private static final class LegacyCallback {
        boolean delivered;
        Object error;

        public void d(Object error) {
            this.delivered = true;
            this.error = error;
        }
    }

    private static Executor directExecutor() {
        return new Executor() {
            @Override public void execute(Runnable command) {
                command.run();
            }
        };
    }

    private static void setPending(
            Object callback, Executor executor, String clientId, String nonce) throws Exception {
        setField("pendingCallback", callback);
        setField("pendingExecutor", executor);
        setField("pendingClientId", clientId);
        setField("pendingNonce", nonce);
    }

    private static void clearPending() throws Exception {
        setField("pendingCallback", null);
        setField("pendingExecutor", null);
        setField("pendingClientId", null);
        setField("pendingNonce", null);
    }

    private static void assertPendingCleared() throws Exception {
        assertNull(pending("pendingCallback"));
        assertNull(pending("pendingExecutor"));
        assertNull(pending("pendingClientId"));
        assertNull(pending("pendingNonce"));
    }

    private static Object pending(String name) throws Exception {
        Field field = KimiHooks.class.getDeclaredField(name);
        field.setAccessible(true);
        return field.get(null);
    }

    private static void setField(String name, Object value) throws Exception {
        Field field = KimiHooks.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(null, value);
    }

    @Test
    public void duplicateHookForSameRequestKeepsPendingAndDoesNotSupersede() throws Exception {
        RecordingCallback callback = new RecordingCallback();
        assertFalse(KimiHooks.registerPendingRequest(
                callback, directExecutor(), "client.apps.googleusercontent.com", "nonce"));
        assertTrue(KimiHooks.registerPendingRequest(
                callback, directExecutor(), "client.apps.googleusercontent.com", "nonce"));

        assertFalse(callback.delivered);
        assertSame(callback, pending("pendingCallback"));
        assertEquals("client.apps.googleusercontent.com", pending("pendingClientId"));
        assertEquals("nonce", pending("pendingNonce"));
    }

    @Test
    public void newRequestSupersedesOldCallbackWithCanceledError() throws Exception {
        RecordingCallback oldCallback = new RecordingCallback();
        RecordingCallback newCallback = new RecordingCallback();
        assertFalse(KimiHooks.registerPendingRequest(
                oldCallback, directExecutor(), "client.apps.googleusercontent.com", "old"));
        assertFalse(KimiHooks.registerPendingRequest(
                newCallback, directExecutor(), "client.apps.googleusercontent.com", "new"));

        assertTrue(oldCallback.delivered);
        assertTrue(oldCallback.error instanceof i6.d);
        assertEquals("Google sign-in was superseded by a newer request",
                ((Throwable) oldCallback.error).getMessage());
        assertFalse(newCallback.delivered);
        assertSame(newCallback, pending("pendingCallback"));
        assertEquals("new", pending("pendingNonce"));
    }

    @Test
    public void googleRequestDoesNotGetStockPathWhenHookHandlesIt() throws Exception {
        // Mirrors the smali gate: if-eqz v0, :kimi_stock_credential; return-void.
        String source = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(
                "src/main/java/app/template/extension/phaseai/kimi/KimiHooks.java")),
                java.nio.charset.StandardCharsets.UTF_8);
        assertTrue(source.contains("if (registerPendingRequest(callback, callbackExecutor,"));
        assertTrue(source.contains("Duplicate Google sign-in hook for in-flight request; ignoring"));
    }

    @Test
    public void unselectedPatchesKeepStockBehaviorEvenWithSavedSettings() {
        for (String key : new String[]{
                PhaseAiSettings.KIMI_CLAW_GROUP,
                PhaseAiSettings.KIMI_PLUGINS,
                PhaseAiSettings.KIMI_AUDIO_TRANSCRIPTION,
                PhaseAiSettings.KIMI_DEBUG_PANEL,
                PhaseAiSettings.KIMI_ASR_DEBUG,
                PhaseAiSettings.KIMI_ASR_PROVIDER,
                PhaseAiSettings.GATED_MODELS,
        }) {
            PhaseAiSettings.setBoolean(key, true);
        }

        assertFalse(KimiHooks.telemetryDisabled());
        assertFalse(KimiHooks.gatedModelsShown());
        assertFalse(KimiHooks.clawGroupEnabled());
        assertFalse(KimiHooks.pluginListEnabled());
        assertFalse(KimiHooks.audioTranscriptionEnabled());
        assertFalse(KimiHooks.debugPanelEnabled());
        assertFalse(KimiHooks.asrDebugPanelEnabled());

        KimiHooks.applyAsrOverride();
        assertNull(com.moonshot.kimichat.abconfig.b.lastKey);
    }

    @Test
    public void featureTogglesDefaultOffAndRequireInstalledPatch() {
        KimiSettingsStatus.setInstalledForTests("gatedModels", true);
        KimiSettingsStatus.setInstalledForTests("abFeatures", true);
        KimiSettingsStatus.setInstalledForTests("debugPanels", true);

        assertFalse(KimiHooks.gatedModelsShown());
        assertFalse(KimiHooks.clawGroupEnabled());
        assertFalse(KimiHooks.pluginListEnabled());
        assertFalse(KimiHooks.audioTranscriptionEnabled());
        assertFalse(KimiHooks.debugPanelEnabled());
        assertFalse(KimiHooks.asrDebugPanelEnabled());

        PhaseAiSettings.setBoolean(PhaseAiSettings.GATED_MODELS, true);
        PhaseAiSettings.setBoolean(PhaseAiSettings.KIMI_CLAW_GROUP, true);
        PhaseAiSettings.setBoolean(PhaseAiSettings.KIMI_PLUGINS, true);
        PhaseAiSettings.setBoolean(PhaseAiSettings.KIMI_AUDIO_TRANSCRIPTION, true);
        PhaseAiSettings.setBoolean(PhaseAiSettings.KIMI_DEBUG_PANEL, true);
        PhaseAiSettings.setBoolean(PhaseAiSettings.KIMI_ASR_DEBUG, true);

        assertTrue(KimiHooks.gatedModelsShown());
        assertTrue(KimiHooks.clawGroupEnabled());
        assertTrue(KimiHooks.pluginListEnabled());
        assertTrue(KimiHooks.audioTranscriptionEnabled());
        assertTrue(KimiHooks.debugPanelEnabled());
        assertTrue(KimiHooks.asrDebugPanelEnabled());

        PhaseAiSettings.setPaused(true);
        assertFalse(KimiHooks.gatedModelsShown());
        assertFalse(KimiHooks.clawGroupEnabled());
        assertFalse(KimiHooks.pluginListEnabled());
        assertFalse(KimiHooks.audioTranscriptionEnabled());
        assertFalse(KimiHooks.debugPanelEnabled());
        assertFalse(KimiHooks.asrDebugPanelEnabled());
        PhaseAiSettings.setPaused(false);
    }

    @Test
    public void telemetryDefaultsOnWhenTrackersPatchInstalled() {
        KimiSettingsStatus.setInstalledForTests("trackers", true);
        assertTrue(KimiHooks.telemetryDisabled());

        PhaseAiSettings.setBoolean(PhaseAiSettings.TELEMETRY, false);
        assertFalse(KimiHooks.telemetryDisabled());

        PhaseAiSettings.setBoolean(PhaseAiSettings.TELEMETRY, true);
        PhaseAiSettings.setPaused(true);
        assertFalse(KimiHooks.telemetryDisabled());
    }

    @Test
    public void asrOverrideWritesAliyunOnAndResetsToTencentOff() {
        KimiSettingsStatus.setInstalledForTests("asrProvider", true);
        assertEquals("0", KimiHooks.asrVendorValue(false));
        assertEquals("1", KimiHooks.asrVendorValue(true));

        PhaseAiSettings.setBoolean(PhaseAiSettings.KIMI_ASR_PROVIDER, true);
        KimiHooks.applyAsrOverride();
        assertEquals("a", com.moonshot.kimichat.abconfig.b.lastMethod);
        assertEquals("asr_ali_android", com.moonshot.kimichat.abconfig.b.lastKey);
        assertEquals("1", com.moonshot.kimichat.abconfig.b.lastValue);

        com.moonshot.kimichat.abconfig.b.reset();
        PhaseAiSettings.setBoolean(PhaseAiSettings.KIMI_ASR_PROVIDER, false);
        KimiHooks.applyAsrOverride();
        assertEquals("a", com.moonshot.kimichat.abconfig.b.lastMethod);
        assertEquals("asr_ali_android", com.moonshot.kimichat.abconfig.b.lastKey);
        assertEquals("0", com.moonshot.kimichat.abconfig.b.lastValue);

        com.moonshot.kimichat.abconfig.b.reset();
        PhaseAiSettings.setPaused(true);
        PhaseAiSettings.setBoolean(PhaseAiSettings.KIMI_ASR_PROVIDER, true);
        KimiHooks.applyAsrOverride();
        assertEquals("0", com.moonshot.kimichat.abconfig.b.lastValue);
    }

    @Test
    public void asrSetterFallsBackToOlderMethodName() throws Exception {
        KimiHooks.invokeAsrSetter(LegacySetter.class, "1");
        assertEquals("asr_ali_android", LegacySetter.key);
        assertEquals("1", LegacySetter.value);
    }

    public static final class LegacySetter {
        static String key;
        static String value;

        public static void b(String key, String value) {
            LegacySetter.key = key;
            LegacySetter.value = value;
        }
    }

    private static final class FakeStore implements SettingStore {
        private final Map<String, Boolean> booleans = new HashMap<>();
        private final Map<String, String> strings = new HashMap<>();

        @Override public boolean getBoolean(String key, boolean fallback) {
            return booleans.getOrDefault(key, fallback);
        }

        @Override public String getString(String key, String fallback) {
            return strings.getOrDefault(key, fallback);
        }

        @Override public void putBoolean(String key, boolean value) {
            booleans.put(key, value);
        }

        @Override public void putString(String key, String value) {
            strings.put(key, value);
        }

        @Override public void putAll(Map<String, Boolean> booleanValues, Map<String, String> stringValues) {
            booleans.putAll(booleanValues);
            strings.putAll(stringValues);
        }

        @Override public void remove(String key) {
            booleans.remove(key);
            strings.remove(key);
        }

        @Override public Set<String> keys() {
            Set<String> keys = new HashSet<>(booleans.keySet());
            keys.addAll(strings.keySet());
            return keys;
        }

        @Override public void clear() {
            booleans.clear();
            strings.clear();
        }
    }
}
