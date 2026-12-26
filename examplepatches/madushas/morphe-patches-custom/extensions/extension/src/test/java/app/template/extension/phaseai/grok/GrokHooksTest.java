package app.template.extension.phaseai.grok;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import app.template.extension.phaseai.PhaseAiSettings;
import app.template.extension.phaseai.SettingStore;

import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class GrokHooksTest {
    @Before
    public void setUp() {
        PhaseAiSettings.init(new FakeStore());
        PhaseAiSettings.reset();
        for (String status : new String[]{"settings", "debugMenu", "watermark",
                "promotions", "trackers", "sessionReplay", "paywall", "premiumReminders"}) {
            GrokSettingsStatus.setInstalledForTests(status, false);
        }
        GrokSettingsStatus.setInstalledForTests("debugMenu", true);
        GrokSettingsStatus.setInstalledForTests("trackers", true);
        GrokSettingsStatus.setInstalledForTests("sessionReplay", true);
        GrokSettingsStatus.setInstalledForTests("paywall", true);
        GrokSettingsStatus.setInstalledForTests("premiumReminders", true);
    }

    @Test
    public void flagsSupportAutoOnOffUnknownAndPause() {
        assertNull(GrokHooks.flagOverride(GrokHooks.DEBUG_FLAG));

        PhaseAiSettings.setString(PhaseAiSettings.DEBUG_MENU_MODE, "ON");
        assertEquals(Boolean.TRUE, GrokHooks.flagOverride(GrokHooks.DEBUG_FLAG));
        PhaseAiSettings.setString(PhaseAiSettings.DEBUG_MENU_MODE, "OFF");
        assertEquals(Boolean.FALSE, GrokHooks.flagOverride(GrokHooks.DEBUG_FLAG));
        assertNull(GrokHooks.flagOverride("UNRELATED_SERVER_FLAG"));

        PhaseAiSettings.setPaused(true);
        assertNull(GrokHooks.flagOverride(GrokHooks.DEBUG_FLAG));
        assertFalse(GrokHooks.telemetryDisabled());
        assertFalse(GrokHooks.sessionReplayDisabled());
    }

    @Test
    public void unselectedPatchStatusKeepsStockBehavior() {
        GrokSettingsStatus.setInstalledForTests("trackers", false);
        GrokSettingsStatus.setInstalledForTests("sessionReplay", false);
        GrokSettingsStatus.setInstalledForTests("paywall", false);
        assertFalse(GrokHooks.telemetryDisabled());
        assertFalse(GrokHooks.sessionReplayDisabled());
        assertFalse(GrokHooks.appOpenPaywallSuppressed());
    }

    @Test
    public void telemetryDefaultsOffAndQuickSetupsAreSelective() {
        assertTrue(GrokHooks.telemetryDisabled());
        assertTrue(GrokHooks.sessionReplayDisabled());

        GrokHooks.quickSetup("Power user");
        assertEquals("ON", PhaseAiSettings.exportValues().get(PhaseAiSettings.DEBUG_MENU_MODE));
        assertEquals("OFF", PhaseAiSettings.exportValues().get(PhaseAiSettings.WATERMARK_MODE));
        assertTrue(GrokHooks.telemetryDisabled());

        GrokHooks.quickSetup("Stock");
        assertNull(GrokHooks.flagOverride(GrokHooks.DEBUG_FLAG));
        assertFalse(GrokHooks.telemetryDisabled());
    }

    @Test
    public void premiumReminderFlagsAreForcedOffOnlyWhenSelectedAndEnabled() {
        assertEquals(Boolean.FALSE,
                GrokHooks.flagOverride("ANDROID_SUBSCRIBE_UPSELL_TOOLBAR_PILL_ENABLED"));
        assertEquals(Boolean.FALSE,
                GrokHooks.flagOverride("ANDROID_SUPERGROK_SETTINGS_ENABLED"));
        assertEquals(Boolean.FALSE,
                GrokHooks.flagOverride("ANDROID_SUPERGROK_MODELSELECTOR_ENABLED"));

        PhaseAiSettings.setBoolean(PhaseAiSettings.GROK_HIDE_PREMIUM_REMINDERS, false);
        assertNull(GrokHooks.flagOverride("ANDROID_SUBSCRIBE_UPSELL_TOOLBAR_PILL_ENABLED"));

        PhaseAiSettings.setBoolean(PhaseAiSettings.GROK_HIDE_PREMIUM_REMINDERS, true);
        GrokSettingsStatus.setInstalledForTests("premiumReminders", false);
        assertNull(GrokHooks.flagOverride("ANDROID_SUBSCRIBE_UPSELL_TOOLBAR_PILL_ENABLED"));

        GrokSettingsStatus.setInstalledForTests("premiumReminders", true);
        assertTrue(GrokHooks.premiumRemindersHidden());
        assertFalse(GrokHooks.hidePremiumSuggestion(new FakePremiumSuggestion()));
        assertFalse(GrokHooks.hidePremiumSuggestion("ordinary suggestion"));
        assertFalse(GrokHooks.hidePremiumSuggestion(null));
        java.util.List<Object> suggestions = new java.util.ArrayList<>();
        suggestions.add(new SuggestionWithText("Make an image"));
        suggestions.add(new SuggestionWithText("Try Premium"));
        java.util.List<?> filtered = GrokHooks.filterPremiumSuggestions(suggestions);
        assertEquals(1, filtered.size());
        assertEquals("Make an image", ((SuggestionWithText) filtered.get(0)).label);
        PhaseAiSettings.setPaused(true);
        assertNull(GrokHooks.flagOverride("ANDROID_SUBSCRIBE_UPSELL_TOOLBAR_PILL_ENABLED"));
        assertFalse(GrokHooks.premiumRemindersHidden());
    }

    public static final class FakePremiumSuggestion {
        // Runtime class name is checked against Grok's zg.a2; this test only exercises the fail-open path.
    }

    public static final class SuggestionWithText {
        public final String label;
        public SuggestionWithText(String label) { this.label = label; }
    }

    @Test
    public void adaptiveSignInResolutionSupportsOldAndNewShapesAndRejectsDecoys() {
        Method oldDelivery = GrokHooks.findResultDeliveryMethod(OldSignInComponent.class);
        assertNotNull(oldDelivery);
        assertEquals("L", oldDelivery.getName());
        Class<?>[] oldParams = oldDelivery.getParameterTypes();
        assertEquals(OldOption.class, oldParams[0]);
        assertEquals(OldResult.class, oldParams[1]);
        assertEquals(Exception.class, oldParams[2]);

        Method newDelivery = GrokHooks.findResultDeliveryMethod(NewSignInComponent.class);
        assertNotNull(newDelivery);
        assertEquals("x1", newDelivery.getName());
        Class<?>[] newParams = newDelivery.getParameterTypes();
        assertEquals(NewOption.class, newParams[0]);
        assertEquals(NewResult.class, newParams[1]);
        assertEquals(Exception.class, newParams[2]);

        assertNull(GrokHooks.findResultDeliveryMethod(DecoySignInComponent.class));
        assertNull(GrokHooks.findResultDeliveryMethod(null));

        Constructor<?> oldConstructor = GrokHooks.findResultWrapperConstructor(OldResult.class);
        Constructor<?> newConstructor = GrokHooks.findResultWrapperConstructor(NewResult.class);
        assertNotNull(oldConstructor);
        assertNotNull(newConstructor);
        assertNull(GrokHooks.findResultWrapperConstructor(NoListConstructorResult.class));
        assertNull(GrokHooks.findResultWrapperConstructor(null));

        assertNotNull(GrokHooks.resolveCredentialParserMethod(ValidParser.class));
        assertNull(GrokHooks.resolveCredentialParserMethod(EmptyParserDecoy.class));
        assertNull(GrokHooks.resolveCredentialParserMethod(InstanceParserDecoy.class));
        assertNull(GrokHooks.resolveCredentialParserMethod(null));

        assertTrue(Arrays.asList(GrokHooks.CREDENTIAL_PARSER_CLASSES).contains("bu.a"));
        assertTrue(Arrays.asList(GrokHooks.CREDENTIAL_PARSER_CLASSES).contains("a80.d"));
        assertTrue(Arrays.asList(GrokHooks.RESULT_DELIVERY_METHOD_NAMES).contains("x1"));
        assertTrue(Arrays.asList(GrokHooks.RESULT_DELIVERY_METHOD_NAMES).contains("L"));
    }

    public static final class OldOption { }
    public static final class OldResult {
        public OldResult(java.util.List<?> ignored) { }
    }
    public static final class OldSignInComponent {
        public void L(OldOption option, OldResult result, Exception error) { }
    }
    public static final class NewOption { }
    public static final class NewResult {
        public NewResult(java.util.List<?> ignored) { }
    }
    public static final class NewSignInComponent {
        public void x1(NewOption option, NewResult result, Exception error) { }
    }
    public static final class NoListConstructorResult {
        public NoListConstructorResult(String ignored) { }
    }
    public static final class DecoySignInComponent {
        public void x1(String option, NewResult result, Exception error) { }
        public void L(NewOption option, String result, Exception error) { }
        public Object x1(NewOption option, NoListConstructorResult result, Exception error) {
            return null;
        }
    }
    public static final class ValidParser {
        public static Object a(android.os.Bundle bundle) { return bundle; }
    }
    public static final class EmptyParserDecoy { }
    public static final class InstanceParserDecoy {
        public Object a(android.os.Bundle bundle) { return bundle; }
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
