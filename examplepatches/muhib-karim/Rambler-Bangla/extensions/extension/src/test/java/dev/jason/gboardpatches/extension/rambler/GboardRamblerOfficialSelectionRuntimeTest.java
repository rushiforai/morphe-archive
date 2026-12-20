package dev.jason.gboardpatches.extension.rambler;
import org.junit.*;
import static org.junit.Assert.*;
public final class GboardRamblerOfficialSelectionRuntimeTest {
    @After public void tearDown() { GboardRamblerOfficialSelectionRuntime.resetForTests(); }
    @Test public void officialSelectorStateControlsAgenticCapabilityOutsideSettings() {
        GboardRamblerOfficialSelectionRuntime.updateOfficialSelection(false);
        assertFalse(GboardRamblerOfficialSelectionRuntime.shouldEnableAgenticDictation());
        GboardRamblerOfficialSelectionRuntime.updateOfficialSelection(true);
        assertTrue(GboardRamblerOfficialSelectionRuntime.shouldEnableAgenticDictation());
    }
    @Test public void voiceSettingsScopeTemporarilyExposesBothOfficialChoices() {
        GboardRamblerOfficialSelectionRuntime.updateOfficialSelection(false); GboardRamblerOfficialSelectionRuntime.enterVoiceSettingsScope();
        GboardRamblerOfficialSelectionRuntime.enterVoiceSettingsScope(); assertTrue(GboardRamblerOfficialSelectionRuntime.shouldEnableAgenticDictation());
        GboardRamblerOfficialSelectionRuntime.exitVoiceSettingsScope(); assertTrue(GboardRamblerOfficialSelectionRuntime.shouldEnableAgenticDictation());
        GboardRamblerOfficialSelectionRuntime.exitVoiceSettingsScope(); assertFalse(GboardRamblerOfficialSelectionRuntime.shouldEnableAgenticDictation());
    }
    @Test public void defaultSelectionSuppressionWinsAndBalancedExitRestoresOfficialState() {
        GboardRamblerOfficialSelectionRuntime.updateOfficialSelection(true); GboardRamblerOfficialSelectionRuntime.enterVoiceSettingsScope();
        GboardRamblerOfficialSelectionRuntime.enterDefaultSelectionSuppression(); GboardRamblerOfficialSelectionRuntime.enterDefaultSelectionSuppression();
        assertFalse(GboardRamblerOfficialSelectionRuntime.shouldEnableAgenticDictation());
        GboardRamblerOfficialSelectionRuntime.exitDefaultSelectionSuppression();
        assertFalse(GboardRamblerOfficialSelectionRuntime.shouldEnableAgenticDictation());
        GboardRamblerOfficialSelectionRuntime.exitDefaultSelectionSuppression();
        assertTrue(GboardRamblerOfficialSelectionRuntime.shouldEnableAgenticDictation()); GboardRamblerOfficialSelectionRuntime.exitVoiceSettingsScope();
        assertTrue(GboardRamblerOfficialSelectionRuntime.shouldEnableAgenticDictation());
    }
}
