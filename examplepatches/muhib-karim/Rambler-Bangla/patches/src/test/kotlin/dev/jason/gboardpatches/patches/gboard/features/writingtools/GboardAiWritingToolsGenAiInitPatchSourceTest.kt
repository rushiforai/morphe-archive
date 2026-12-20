package dev.jason.gboardpatches.patches.gboard.features.writingtools

import dev.jason.gboardpatches.patches.gboard.shared.repoText
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardAiWritingToolsGenAiInitPatchSourceTest {
    @Test
    fun `formal 1803 promotes only the transient unknown client at the GenAI init call site`() {
        val source = source()
        listOf(
            "classType = \"Lifn;\"", "name = \"c\"", "Lidr;->j:Lknm;", "Lunb;->cH(Lknm;)Z",
            "AI_WRITING_TOOLS_VOICE_COMMAND_RUNTIME_APPLY_GEN_AI_INIT_CLIENT_TYPE", "gboardAiWritingTools1803GenAiInitPatch",
        ).forEach { assertTrue(source.contains(it)) }
    }

    @Test
    fun `formal 1803 also constructs SmartEdit while the client type is transient unknown`() {
        val source = source()
        listOf(
            "name = \"d\"", "Lunb;->cG(Lknm;)Z",
            "AI_WRITING_TOOLS_VOICE_COMMAND_RUNTIME_APPLY_SMART_EDIT_INIT_CLIENT_TYPE", "gboardAiWritingTools1803SmartEditInitPatch",
        ).forEach { assertTrue(source.contains(it)) }
    }

    @Test
    fun `formal 1803 retries GenAI manager after Smart Dictation client refresh`() {
        val source = source()
        listOf(
            "name = \"e\"",
            "AI_WRITING_TOOLS_VOICE_COMMAND_RUNTIME_REMEMBER_GEN_AI_INIT_CALL",
            "AI_WRITING_TOOLS_VOICE_COMMAND_RUNTIME_BEGIN_GEN_AI_REFRESH",
            "AI_WRITING_TOOLS_VOICE_COMMAND_RUNTIME_OBSERVE_GEN_AI_REFRESH_CLIENT_TYPE",
            "AI_WRITING_TOOLS_VOICE_COMMAND_RUNTIME_FINISH_GEN_AI_REFRESH",
            "gboardAiWritingTools1803GenAiRefreshPatch",
        ).forEach { assertTrue(source.contains(it)) }
    }

    private fun source() = repoText("patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/features/writingtools/GboardAiWritingToolsFlagValuePatch.kt", false)
}
