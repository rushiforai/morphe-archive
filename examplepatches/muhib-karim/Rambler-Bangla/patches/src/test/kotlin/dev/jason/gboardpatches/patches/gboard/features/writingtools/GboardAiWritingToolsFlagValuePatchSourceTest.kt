package dev.jason.gboardpatches.patches.gboard.features.writingtools

import dev.jason.gboardpatches.patches.gboard.shared.repoText
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardAiWritingToolsFlagValuePatchSourceTest {
    @Test
    fun aiWritingToolsRegistersItsFlagFamilyAndCurrent1803Routes() {
        val patch = read("GboardAiWritingToolsFlagValuePatch.kt")
        val constants = read("GboardAiWritingToolsPatchConstants.kt")
        listOf("gboardFlagFamilyFeaturePatch(", "GboardFlagFamilyFeature.AI_WRITING_TOOLS", "RuntimeCallId.", "gboardAiWritingTools1803AutoFixRoutePatch", "gboardAiWritingTools1803GenAiRefreshPatch", "findMutableMethodOrThrow")
            .forEach { assertTrue(patch.contains(it)) }
        listOf("GboardFlagFamilyArgumentShape", "GboardVersionBindings", "runCatching", "FLAG_VALUE_CLASS")
            .forEach { assertFalse(patch.contains(it)) }
        assertFalse(constants.contains("FLAG_VALUE_CLASS") || constants.contains("\"Lmky;\""))
    }

    @Test
    fun directFlagGetterMutationRemainsComposerOwned() {
        val source = read("GboardAiWritingToolsFlagValuePatch.kt")
        listOf("gboardFlagFamilyFeaturePatch(", "GboardFlagFamilyFeature.AI_WRITING_TOOLS", "description = \"將 18.0.3 INTENT_AUTO_FIX")
            .forEach { assertTrue(source.contains(it)) }
        assertFalse(source.contains("injectFeatureFlagReturnOverrides(") || source.contains("::buildFlagValueDelegate"))
    }

    private fun read(fileName: String) =
        repoText("patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/features/writingtools/$fileName", false)
}
