package dev.jason.gboardpatches.extension.rambler;
import org.junit.*;
import static org.junit.Assert.*;
public final class GboardRamblerStockPolicyTest {
    @After public void tearDown() { GboardRamblerOfficialSelectionRuntime.resetForTests(); }
    @Test public void formalBooleanAndLongFlagsRetainTheirTypes() {
        assertSame(Boolean.TRUE, GboardRamblerStockPolicy.maybeForceStockRouteValue(GboardRamblerStockPolicy.SHOW_RAMBLER_DICT_SETTINGS_FLAG, Boolean.FALSE));
        assertEquals(Long.valueOf(2L), GboardRamblerStockPolicy.maybeForceStockRouteValue(GboardRamblerStockPolicy.AD_ACTIVATION_TYPE_FLAG, Long.valueOf(0L)));
        Integer wrongType = Integer.valueOf(2);
        assertSame(wrongType, GboardRamblerStockPolicy.maybeForceStockRouteValue(GboardRamblerStockPolicy.AD_ACTIVATION_TYPE_FLAG, wrongType));
    }
    @Test public void deactivationDelayIsRaisedToTheRotationGrace() {
        String flag = GboardRamblerStockPolicy.AGENTIC_DICTATION_DEACTIVATION_DELAY_MS_FLAG; assertTrue(GboardRamblerStockPolicy.isTargetFlagName(flag));
        assertEquals(Long.valueOf(250L), GboardRamblerStockPolicy.maybeForceStockRouteValue(flag, Long.valueOf(0L)));
        assertEquals(Long.valueOf(400L), GboardRamblerStockPolicy.maybeForceStockRouteValue(flag, Long.valueOf(400L)));
    }
    @Test public void ramblerSelectionIsKeptForTheProcessAndIgnoredInVoiceSettings() {
        GboardRamblerOfficialSelectionRuntime.updateOfficialSelection(true); GboardRamblerOfficialSelectionRuntime.enterVoiceSettingsScope();
        try {
            assertFalse(GboardRamblerOfficialSelectionRuntime.isRamblerSelectedForProcess());
        } finally { GboardRamblerOfficialSelectionRuntime.exitVoiceSettingsScope(); }
        assertTrue(GboardRamblerOfficialSelectionRuntime.isRamblerSelectedForProcess());
        GboardRamblerOfficialSelectionRuntime.updateOfficialSelection(false);
        assertTrue(GboardRamblerOfficialSelectionRuntime.isRamblerSelectedForProcess());
    }
    @Test public void unknownSelectionDoesNotPermanentlyLatchFalseBeforeOfficialReadingArrives() {
        assertFalse(GboardRamblerOfficialSelectionRuntime.isRamblerSelectedForProcess());
        GboardRamblerOfficialSelectionRuntime.updateOfficialSelection(true);
        assertTrue(GboardRamblerOfficialSelectionRuntime.isRamblerSelectedForProcess());
        // Once latched from a real reading, subsequent switches stay latched for the process.
        GboardRamblerOfficialSelectionRuntime.updateOfficialSelection(false);
        assertTrue(GboardRamblerOfficialSelectionRuntime.isRamblerSelectedForProcess());
    }
    @Test public void explicitFalseSelectionLatchesForTheProcess() {
        GboardRamblerOfficialSelectionRuntime.updateOfficialSelection(false);
        assertFalse(GboardRamblerOfficialSelectionRuntime.isRamblerSelectedForProcess());
        GboardRamblerOfficialSelectionRuntime.updateOfficialSelection(true);
        assertFalse(GboardRamblerOfficialSelectionRuntime.isRamblerSelectedForProcess());
    }
    @Test public void agenticCapabilityStaysEnabledForImmediateRamblerActivation() {
        GboardRamblerOfficialSelectionRuntime.updateOfficialSelection(false);
        assertSame(Boolean.TRUE, GboardRamblerStockPolicy.maybeForceStockRouteValue(GboardRamblerStockPolicy.ENABLE_AGENTIC_DICTATION_FLAG, Boolean.FALSE));
        GboardRamblerOfficialSelectionRuntime.enterVoiceSettingsScope();
        assertSame(Boolean.TRUE, GboardRamblerStockPolicy.maybeForceStockRouteValue(GboardRamblerStockPolicy.ENABLE_AGENTIC_DICTATION_FLAG, Boolean.FALSE));
        GboardRamblerOfficialSelectionRuntime.exitVoiceSettingsScope(); GboardRamblerOfficialSelectionRuntime.updateOfficialSelection(true);
        assertSame(Boolean.TRUE, GboardRamblerStockPolicy.maybeForceStockRouteValue(GboardRamblerStockPolicy.ENABLE_AGENTIC_DICTATION_FLAG, Boolean.FALSE));
        GboardRamblerOfficialSelectionRuntime.enterDefaultSelectionSuppression();
        assertSame(Boolean.TRUE, GboardRamblerStockPolicy.maybeForceStockRouteValue(GboardRamblerStockPolicy.ENABLE_AGENTIC_DICTATION_FLAG, Boolean.FALSE));
    }
}
