package app.template.extension.phaseai.minimax;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import android.app.Activity;

import app.template.extension.phaseai.PhaseAiSettings;
import app.template.extension.phaseai.PhaseAiSettingsActivity;
import app.template.extension.phaseai.SettingStore;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executor;

import org.junit.Before;
import org.junit.Test;

public class MiniMaxHooksTest {
    @Before
    public void setUp() throws Exception {
        PhaseAiSettings.init(new FakeStore());
        PhaseAiSettings.reset();
        MiniMaxSettingsStatus.setInstalledForTests("telemetry", false);
        MiniMaxSettingsStatus.setInstalledForTests("gatedModels", false);
        MiniMaxSettingsStatus.setInstalledForTests("bundledWebAssets", false);
        clearPending();
    }

    @Test
    public void telemetryGatesRequirePatchStatusSavedSettingAndUnpaused() {
        // Uninstalled patch: stock behavior even with saved on values.
        assertFalse(MiniMaxHooks.sensorsDisabled());
        assertFalse(MiniMaxHooks.webTelemetryDisabled());
        assertFalse(MiniMaxHooks.networkLoggingDisabled());

        MiniMaxSettingsStatus.setInstalledForTests("telemetry", true);
        assertTrue(MiniMaxHooks.sensorsDisabled()); // defaults on when installed
        assertTrue(MiniMaxHooks.webTelemetryDisabled());
        assertTrue(MiniMaxHooks.networkLoggingDisabled());
        assertTrue(MiniMaxHooks.telemetryDisabled());

        PhaseAiSettings.setBoolean(PhaseAiSettings.MINIMAX_SENSORS, false);
        assertFalse(MiniMaxHooks.sensorsDisabled());
        assertTrue(MiniMaxHooks.webTelemetryDisabled());
        assertFalse(MiniMaxHooks.telemetryDisabled());

        PhaseAiSettings.setBoolean(PhaseAiSettings.MINIMAX_WEB_TELEMETRY, false);
        PhaseAiSettings.setBoolean(PhaseAiSettings.MINIMAX_NETWORK_LOG, false);
        assertFalse(MiniMaxHooks.webTelemetryDisabled());
        assertFalse(MiniMaxHooks.networkLoggingDisabled());
        assertFalse(MiniMaxHooks.telemetryDisabled());

        PhaseAiSettings.setBoolean(PhaseAiSettings.MINIMAX_SENSORS, true);
        PhaseAiSettings.setBoolean(PhaseAiSettings.MINIMAX_WEB_TELEMETRY, true);
        PhaseAiSettings.setBoolean(PhaseAiSettings.MINIMAX_NETWORK_LOG, true);
        PhaseAiSettings.setPaused(true);
        assertFalse(MiniMaxHooks.telemetryDisabled()); // pause fails open
        PhaseAiSettings.setPaused(false);
        assertTrue(MiniMaxHooks.telemetryDisabled());
    }

    @Test
    public void bundledWebAssetsGateRequiresPatchStatusSavedSettingAndPause() {
        assertFalse(MiniMaxHooks.bundledWebAssetsEnabled()); // patch not installed
        PhaseAiSettings.setBoolean(PhaseAiSettings.MINIMAX_BUNDLED_WEB_ASSETS, true);
        assertFalse(MiniMaxHooks.bundledWebAssetsEnabled());

        MiniMaxSettingsStatus.setInstalledForTests("bundledWebAssets", true);
        assertTrue(MiniMaxHooks.bundledWebAssetsEnabled());
        PhaseAiSettings.setBoolean(PhaseAiSettings.MINIMAX_BUNDLED_WEB_ASSETS, false);
        assertFalse(MiniMaxHooks.bundledWebAssetsEnabled());
        PhaseAiSettings.setBoolean(PhaseAiSettings.MINIMAX_BUNDLED_WEB_ASSETS, true);
        PhaseAiSettings.setPaused(true);
        assertFalse(MiniMaxHooks.bundledWebAssetsEnabled());
        PhaseAiSettings.setPaused(false);
        assertTrue(MiniMaxHooks.bundledWebAssetsEnabled());
    }

    @Test
    public void gatedModelsGateRequiresPatchStatusOptInAndUnpaused() {
        PhaseAiSettings.setBoolean(PhaseAiSettings.GATED_MODELS, true);
        assertFalse(MiniMaxHooks.gatedModelsShown()); // patch not installed

        MiniMaxSettingsStatus.setInstalledForTests("gatedModels", true);
        PhaseAiSettings.setBoolean(PhaseAiSettings.GATED_MODELS, false);
        assertFalse(MiniMaxHooks.gatedModelsShown()); // opt-in default off
        PhaseAiSettings.setBoolean(PhaseAiSettings.GATED_MODELS, true);
        assertTrue(MiniMaxHooks.gatedModelsShown());
        PhaseAiSettings.setPaused(true);
        assertFalse(MiniMaxHooks.gatedModelsShown()); // pause fails open to stock
        PhaseAiSettings.setPaused(false);
        MiniMaxSettingsStatus.setInstalledForTests("gatedModels", false);
        assertFalse(MiniMaxHooks.gatedModelsShown());
    }

    @Test
    public void uninstalledStatusAndUnknownStatusName() {
        PhaseAiSettings.setBoolean(PhaseAiSettings.TELEMETRY, true);
        PhaseAiSettings.setBoolean(PhaseAiSettings.GATED_MODELS, true);
        MiniMaxSettingsStatus.setInstalledForTests("telemetry", false);
        MiniMaxSettingsStatus.setInstalledForTests("gatedModels", false);
        assertFalse(MiniMaxHooks.telemetryDisabled());
        assertFalse(MiniMaxHooks.gatedModelsShown());
        assertFalse(MiniMaxSettingsStatus.telemetry());
        assertFalse(MiniMaxSettingsStatus.gatedModels());
        assertThrows(IllegalArgumentException.class,
                () -> MiniMaxSettingsStatus.setInstalledForTests("unknown", true));
    }

    @Test
    public void settingsActivityIsExposedThroughTheSharedHost() {
        assertEquals(PhaseAiSettingsActivity.class, MiniMaxSettingsActivity.class.getSuperclass());
        assertTrue(Modifier.isPublic(MiniMaxSettingsActivity.class.getModifiers()));
        assertTrue(Modifier.isFinal(MiniMaxSettingsActivity.class.getModifiers()));
        // Null activity is a fail-open no-op, not a crash.
        MiniMaxHooks.decorateSettingsScreen(null);
    }

    @Test
    public void errorCallbackDeliversCanceledAndNoCredentialExceptions() throws Exception {
        RecordingCallback callback = new RecordingCallback();
        setPending(callback, directExecutor());
        MiniMaxHooks.deliverNativeSignInResult(Activity.RESULT_CANCELED, null, "cancelled");

        assertNull(callback.response);
        assertTrue(callback.error instanceof K0.o);
        assertEquals("cancelled", ((Throwable) callback.error).getMessage());
        assertTrue(callback.delivered);
        assertNull(pending("pendingCallback"));

        RecordingCallback okCallback = new RecordingCallback();
        setPending(okCallback, directExecutor());
        MiniMaxHooks.deliverNativeSignInResult(Activity.RESULT_OK, null, null);

        assertNull(okCallback.response);
        assertTrue(okCallback.error instanceof K0.v);
        assertEquals("Google sign-in was not completed", ((Throwable) okCallback.error).getMessage());
        assertNull(pending("pendingCallback"));
    }

    @Test
    public void errorCallbackFallsBackToOnErrorMethodName() throws Exception {
        OnErrorOnlyCallback callback = new OnErrorOnlyCallback();
        setPending(callback, directExecutor());
        MiniMaxHooks.deliverNativeSignInResult(Activity.RESULT_CANCELED, null, "stopped");

        assertTrue(callback.delivered);
        assertTrue(callback.error instanceof K0.o);
        assertEquals("stopped", ((Throwable) callback.error).getMessage());
    }

    @Test
    public void deliveringWithoutPendingRequestIsANoOp() throws Exception {
        MiniMaxHooks.deliverNativeSignInResult(Activity.RESULT_CANCELED, null, "nothing");
        assertNull(pending("pendingCallback"));
        assertEquals(0, pendingCount());
    }

    @Test
    public void nullContextOrCallbackDoesNotStartSignIn() throws Exception {
        MiniMaxHooks.startNativeSignIn(null, null, null, null, null);
        assertNull(pending("pendingCallback"));
        assertNull(pending("pendingExecutor"));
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

    private static final class OnErrorOnlyCallback {
        boolean delivered;
        Object error;

        public void onError(Object error) {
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

    private static void setPending(Object callback, Executor executor) throws Exception {
        setField("pendingCallback", callback);
        setField("pendingExecutor", executor);
        // Keep client id null so the success-log branch (android.util.Log) is not exercised.
        setField("pendingClientId", null);
        setField("pendingNonce", "nonce");
    }

    private static void clearPending() throws Exception {
        setField("pendingCallback", null);
        setField("pendingExecutor", null);
        setField("pendingClientId", null);
        setField("pendingNonce", null);
    }

    private static Object pending(String name) throws Exception {
        Field field = MiniMaxHooks.class.getDeclaredField(name);
        field.setAccessible(true);
        return field.get(null);
    }

    private static int pendingCount() throws Exception {
        int count = 0;
        for (String name : new String[]{
                "pendingCallback", "pendingExecutor", "pendingClientId", "pendingNonce"}) {
            if (pending(name) != null) count++;
        }
        return count;
    }

    private static void setField(String name, Object value) throws Exception {
        Field field = MiniMaxHooks.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(null, value);
    }

    private static final class FakeStore implements SettingStore {
        private final Map<String, Boolean> booleans = new HashMap<>();
        private final Map<String, String> strings = new HashMap<>();

        @Override public boolean getBoolean(String key, boolean fallback) {
            return booleans.containsKey(key) ? booleans.get(key) : fallback;
        }

        @Override public String getString(String key, String fallback) {
            return strings.containsKey(key) ? strings.get(key) : fallback;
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
