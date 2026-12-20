package dev.jason.gboardpatches.extension.webclipboard;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.InMemoryPrefs;
import org.junit.*;
import static org.junit.Assert.*;
public final class WebClipboardTileControllerTest {
    @Test public void toggleEnabledFlipsStoredPreference() {
        InMemoryPrefs preferences = new InMemoryPrefs(); assertFalse(WebClipboardTileController.isEnabled(preferences));
        boolean enabled = WebClipboardTileController.toggle(preferences); assertTrue(enabled);
        assertTrue(WebClipboardTileController.isEnabled(preferences)); boolean disabled = WebClipboardTileController.toggle(preferences);
        assertFalse(disabled); assertFalse(WebClipboardTileController.isEnabled(preferences));
    }
    @Test public void setEnabledAndReadBackUseDedicatedPreferenceKeys() {
        InMemoryPrefs preferences = new InMemoryPrefs(); WebClipboardTileController.setEnabled(preferences, true);
        assertTrue(preferences.getBoolean(WebClipboardPreferences.PREF_KEY_ENABLED, false)); assertTrue(WebClipboardTileController.isEnabled(preferences));
    }
    @Test public void setRuntimeActiveAndReadBackUseDedicatedPreferenceKeys() {
        InMemoryPrefs preferences = new InMemoryPrefs(); WebClipboardTileController.setRuntimeActive(preferences, true);
        assertTrue(preferences.getBoolean(WebClipboardPreferences.PREF_KEY_RUNTIME_ACTIVE, false));
        assertTrue(WebClipboardTileController.isRuntimeActive(preferences));
    }
    @Test public void tileStateTrustsRuntimeActiveWhenServiceProbeIsStale() {
        InMemoryPrefs preferences = new InMemoryPrefs(); WebClipboardTileController.setEnabled(preferences, true);
        WebClipboardTileController.setRuntimeActive(preferences, true); assertTrue(WebClipboardTileController.isTileActive(preferences, false));
        assertTrue(WebClipboardTileController.shouldRestoreService(preferences, false));
    }
    @Test public void tileStateBecomesActiveOnlyWhenPreferenceRuntimeAndServiceAllAgree() {
        InMemoryPrefs preferences = new InMemoryPrefs(); WebClipboardTileController.setEnabled(preferences, true);
        WebClipboardTileController.setRuntimeActive(preferences, true); assertTrue(WebClipboardTileController.isTileActive(preferences, true));
        assertFalse(WebClipboardTileController.shouldRestoreService(preferences, true));
    }
    @Test public void defaultPortIs8080() {
        InMemoryPrefs preferences = new InMemoryPrefs(); assertEquals(8080, WebClipboardPreferences.getPort(preferences));
    }
    @Test public void statusSubtitleShowsCurrentHttpEndpoint() {
        assertEquals("http://192.168.1.23:8090/", WebClipboardTileController.buildStatusSubtitle(java.util.List.of("https://192.168.1.23:8091/", "http://192.168.1.23:8090/")));
    }
    @Test public void pairingCodeIsRequiredByDefaultAndUsesFourDigitsWhenEnabled() {
        InMemoryPrefs preferences = new InMemoryPrefs(); assertTrue(WebClipboardPreferences.isPairingRequired(preferences));
        assertTrue(WebClipboardPreferences.getPairingCode(preferences).matches("\\d{4}"));
        String generatedCode = WebClipboardPreferences.getPairingCode(preferences); WebClipboardPreferences.setPairingRequired(preferences, true);
        // A code shorter than four characters is not stored and is not padded either.
        WebClipboardPreferences.setPairingCode(preferences, "42"); assertTrue(WebClipboardPreferences.isPairingRequired(preferences));
        assertEquals(generatedCode, WebClipboardPreferences.getPairingCode(preferences));
    }
    @Test public void regeneratingPairingCodeStoresFourDigitNumericCode() {
        InMemoryPrefs preferences = new InMemoryPrefs(); String code = WebClipboardPreferences.regeneratePairingCode(preferences);
        assertTrue(code.matches("\\d{4}"));
        assertEquals(code, WebClipboardPreferences.getPairingCode(preferences));
    }
}
