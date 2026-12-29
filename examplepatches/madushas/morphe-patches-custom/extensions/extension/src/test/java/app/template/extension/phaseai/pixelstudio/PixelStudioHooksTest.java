package app.template.extension.phaseai.pixelstudio;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import app.template.extension.phaseai.PhaseAiSettings;
import app.template.extension.phaseai.SettingStore;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.Before;
import org.junit.Test;

public class PixelStudioHooksTest {
    private final FakeStore store = new FakeStore();

    @Before
    public void setUp() {
        PhaseAiSettings.init(store);
        PhaseAiSettings.reset();
        PixelStudioSettingsStatus.setInstalledForTests("telemetry", false);
    }

    @Test
    public void telemetryGateRequiresPatchStatusSettingAndUnpaused() {
        PhaseAiSettings.setBoolean(PhaseAiSettings.TELEMETRY, true);
        assertFalse(PixelStudioHooks.telemetryDisabled());

        PixelStudioSettingsStatus.setInstalledForTests("telemetry", true);
        assertTrue(PixelStudioHooks.telemetryDisabled());

        PhaseAiSettings.setBoolean(PhaseAiSettings.TELEMETRY, false);
        assertFalse(PixelStudioHooks.telemetryDisabled());

        PhaseAiSettings.setBoolean(PhaseAiSettings.TELEMETRY, true);
        PhaseAiSettings.setPaused(true);
        assertFalse(PixelStudioHooks.telemetryDisabled());
    }


    @Test
    public void accountLookupPrefersMicrogProviderAndSkipsAccountManager() {
        final AtomicBoolean managerQueried = new AtomicBoolean(false);
        List<String> result = PixelStudioHooks.resolveAccounts(
                new PixelStudioHooks.AccountQuery<String>() {
                    @Override public List<String> fromMicrogProvider(String accountType) {
                        assertEquals("app.morphe", accountType);
                        return Arrays.asList("account-one");
                    }

                    @Override public List<String> fromAccountManager(String accountType) {
                        managerQueried.set(true);
                        return Collections.emptyList();
                    }
                },
                "app.morphe");
        assertEquals(Arrays.asList("account-one"), result);
        assertFalse(managerQueried.get());
    }

    @Test
    public void accountLookupFallsBackWhenMicrogProviderIsEmptyOrThrows() {
        List<String> emptyFallback = PixelStudioHooks.resolveAccounts(
                new PixelStudioHooks.AccountQuery<String>() {
                    @Override public List<String> fromMicrogProvider(String accountType) {
                        return Collections.emptyList();
                    }

                    @Override public List<String> fromAccountManager(String accountType) {
                        return Arrays.asList("fallback-account");
                    }
                },
                "app.morphe");
        assertEquals(Arrays.asList("fallback-account"), emptyFallback);

        List<String> errorFallback = PixelStudioHooks.resolveAccounts(
                new PixelStudioHooks.AccountQuery<String>() {
                    @Override public List<String> fromMicrogProvider(String accountType) {
                        throw new SecurityException("provider unavailable");
                    }

                    @Override public List<String> fromAccountManager(String accountType) {
                        return Arrays.asList("fallback-account");
                    }
                },
                "app.morphe");
        assertEquals(Arrays.asList("fallback-account"), errorFallback);
    }

    @Test
    public void accountProviderAuthorityFollowsConfiguredGmsCorePackage() {
        assertEquals("app.morphe.android.gms.auth.accounts",
                PixelStudioHooks.accountProviderAuthority());
    }

    @Test
    public void accountTypeFallsBackOnlyWhenRequestHasNoType() {
        assertEquals("app.morphe", PixelStudioHooks.normalizeAccountType("app.morphe"));
        assertEquals("com.google", PixelStudioHooks.normalizeAccountType(null));
        assertEquals("com.google", PixelStudioHooks.normalizeAccountType(""));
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
