package dev.jason.gboardpatches.extension.advancedvoice;
import org.junit.*;
import static org.junit.Assert.*;
public final class GboardVoiceInputModeTest {
    @Test public void masterOffAlwaysSelectsStandard() {
        assertEquals(GboardVoiceInputMode.STANDARD, GboardVoiceInputMode.resolve(false, GboardAdvancedVoiceSettings.BACKEND_ADVANCED));
        assertEquals(GboardVoiceInputMode.STANDARD, GboardVoiceInputMode.resolve(false, GboardAdvancedVoiceSettings.BACKEND_RAMBLER));
    }
    @Test public void enabledMasterSelectsConfiguredBackendAndDefaultsSafely() {
        assertEquals(GboardVoiceInputMode.ADVANCED, GboardVoiceInputMode.resolve(true, GboardAdvancedVoiceSettings.BACKEND_ADVANCED));
        assertEquals(GboardVoiceInputMode.RAMBLER, GboardVoiceInputMode.resolve(true, GboardAdvancedVoiceSettings.BACKEND_RAMBLER));
        assertEquals(GboardVoiceInputMode.ADVANCED, GboardVoiceInputMode.resolve(true, "unknown"));
        assertEquals(GboardVoiceInputMode.ADVANCED, GboardVoiceInputMode.resolve(true, null));
    }
}
