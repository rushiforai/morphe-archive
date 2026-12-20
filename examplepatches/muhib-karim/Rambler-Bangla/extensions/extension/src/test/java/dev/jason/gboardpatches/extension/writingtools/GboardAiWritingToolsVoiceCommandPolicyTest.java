package dev.jason.gboardpatches.extension.writingtools;
import org.junit.*;
import java.util.*;
import static org.junit.Assert.*;
public final class GboardAiWritingToolsVoiceCommandPolicyTest {
    @Test public void requiredLanguagesAreMergedWithoutDeletingOrReorderingStockValues() {
        List<String> stock = new ArrayList<String>(Arrays.asList("en", "fr", "pt"));
        List<String> merged = GboardAiWritingToolsVoiceCommandPolicy.mergeRequiredLanguages(stock);
        assertEquals(Arrays.asList("en", "fr", "pt", "de", "es", "it", "ja"), merged); assertEquals(Arrays.asList("en", "fr", "pt"), stock);
    }
    @Test public void completeAndNullLanguageListsPreserveIdentity() {
        List<String> complete = new ArrayList<String>(Arrays.asList("en", "de", "es", "fr", "it", "ja"));
        assertSame(complete, GboardAiWritingToolsVoiceCommandPolicy.mergeRequiredLanguages(complete));
        assertNull(GboardAiWritingToolsVoiceCommandPolicy.mergeRequiredLanguages(null));
    }
    @Test public void transientClientTypePromotionIsExactAndScopedByFeature() {
        assertTrue(GboardAiWritingToolsVoiceCommandPolicy.shouldPromoteUnknownClientType(true, false, "CLIENT_TYPE_UNKNOWN"));
        assertFalse(GboardAiWritingToolsVoiceCommandPolicy.shouldPromoteUnknownClientType(false, false, "CLIENT_TYPE_UNKNOWN"));
        assertFalse(GboardAiWritingToolsVoiceCommandPolicy.shouldPromoteUnknownClientType(true, true, "CLIENT_TYPE_UNKNOWN"));
        assertFalse(GboardAiWritingToolsVoiceCommandPolicy.shouldPromoteUnknownClientType(true, false, "CLIENT_TYPE_REGULAR_DICTATION"));
    }
    @Test public void genAiRetryRequiresAnExactSmartDictationRefresh() {
        assertTrue(GboardAiWritingToolsVoiceCommandPolicy.isSmartDictationClientType("CLIENT_TYPE_SMART_DICTATION"));
        assertFalse(GboardAiWritingToolsVoiceCommandPolicy.isSmartDictationClientType("CLIENT_TYPE_REGULAR_DICTATION"));
        assertTrue(GboardAiWritingToolsVoiceCommandPolicy.shouldRetryGenAiManager(true, true, true, true, false));
        assertFalse(GboardAiWritingToolsVoiceCommandPolicy.shouldRetryGenAiManager(true, false, true, true, false));
        assertFalse(GboardAiWritingToolsVoiceCommandPolicy.shouldRetryGenAiManager(true, true, false, true, false));
        assertFalse(GboardAiWritingToolsVoiceCommandPolicy.shouldRetryGenAiManager(true, true, true, true, true));
    }
    @Test public void smartEditDependenciesChangeOnlyTheExactMissingValues() {
        assertTrue(GboardAiWritingToolsVoiceCommandPolicy.shouldPromoteModulePredicate(true, "enable_nga_lab_modeless_smartedit", false));
        assertFalse(GboardAiWritingToolsVoiceCommandPolicy.shouldPromoteModulePredicate(true, "unrelated", false));
        assertEquals(Boolean.TRUE, GboardAiWritingToolsVoiceCommandPolicy.maybeOverrideClassifierModelessFlag(true, Boolean.FALSE));
        assertSame(Boolean.TRUE, GboardAiWritingToolsVoiceCommandPolicy.maybeOverrideClassifierModelessFlag(true, Boolean.TRUE));
        assertEquals("v3", GboardAiWritingToolsVoiceCommandPolicy.maybeOverrideRegexVersion(true, ""));
        assertEquals("v4", GboardAiWritingToolsVoiceCommandPolicy.maybeOverrideRegexVersion(true, "v4"));
        assertSame(Boolean.FALSE, GboardAiWritingToolsVoiceCommandPolicy.maybeOverrideRegexVersion(true, Boolean.FALSE));
    }
    @Test public void commandAmbiguityCapabilityOnlyPromotesFalseWhenEnabled() {
        assertTrue(GboardAiWritingToolsVoiceCommandPolicy.shouldPromoteCommandAmbiguityCapability(true, false));
        assertFalse(GboardAiWritingToolsVoiceCommandPolicy.shouldPromoteCommandAmbiguityCapability(false, false));
        assertFalse(GboardAiWritingToolsVoiceCommandPolicy.shouldPromoteCommandAmbiguityCapability(true, true));
    }
}
