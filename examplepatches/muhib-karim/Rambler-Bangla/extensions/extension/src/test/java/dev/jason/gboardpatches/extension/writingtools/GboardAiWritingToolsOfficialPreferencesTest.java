package dev.jason.gboardpatches.extension.writingtools;
import org.junit.*;
import static org.junit.Assert.*;
public final class GboardAiWritingToolsOfficialPreferencesTest {
    @After public void tearDown() { GboardAiWritingToolsOfficialPreferences.clearForTest(); }
    @Test public void observesOnlyTargetNativeWritingToolsPreferences() {
        GboardAiWritingToolsOfficialPreferences.notePreferenceValue(GboardAiWritingToolsOfficialPreferences.PROOFREAD_PREF_KEY, true);
        GboardAiWritingToolsOfficialPreferences.notePreferenceValue(GboardAiWritingToolsOfficialPreferences.WRITING_TOOLS_PREF_KEY, false);
        GboardAiWritingToolsOfficialPreferences.notePreferenceValue(0x7f140001, true);
        GboardAiWritingToolsOfficialPreferences.Snapshot snapshot = GboardAiWritingToolsOfficialPreferences.snapshot();
        assertEquals(Boolean.TRUE, snapshot.proofreadEnabled); assertEquals(Boolean.FALSE, snapshot.writingToolsEnabled);
        assertTrue(snapshot.shouldEnableProofread()); assertFalse(snapshot.shouldEnableWritingTools()); assertTrue(snapshot.shouldEnableAnyFeature());
    }
    @Test public void unknownValuesStayReachableAndBothFalseDisableSharedHelper() {
        GboardAiWritingToolsOfficialPreferences.Snapshot unknown = GboardAiWritingToolsOfficialPreferences.snapshot();
        assertTrue(unknown.shouldEnableProofread()); assertTrue(unknown.shouldEnableWritingTools()); assertTrue(unknown.shouldEnableAnyFeature());
        GboardAiWritingToolsOfficialPreferences.notePreferenceValue(GboardAiWritingToolsOfficialPreferences.PROOFREAD_PREF_KEY, false);
        GboardAiWritingToolsOfficialPreferences.notePreferenceValue(GboardAiWritingToolsOfficialPreferences.WRITING_TOOLS_PREF_KEY, false);
        assertFalse(GboardAiWritingToolsOfficialPreferences.snapshot().shouldEnableAnyFeature());
    }
    @Test public void exposesOnlyTargetNativeKeys() {
        assertEquals(0x7f1409b3, GboardAiWritingToolsOfficialPreferences.PROOFREAD_PREF_KEY);
        assertEquals(0x7f140abd, GboardAiWritingToolsOfficialPreferences.WRITING_TOOLS_PREF_KEY);
        assertEquals(0x7f140cb1, GboardAiWritingToolsOfficialPreferences.WRITING_TOOLS_CATEGORY_KEY);
    }
}
