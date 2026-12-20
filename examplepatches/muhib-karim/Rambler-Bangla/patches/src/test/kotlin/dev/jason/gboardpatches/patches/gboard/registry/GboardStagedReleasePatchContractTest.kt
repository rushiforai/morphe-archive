package dev.jason.gboardpatches.patches.gboard.registry

import dev.jason.gboardpatches.patches.gboard.shared.repoText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardStagedReleasePatchContractTest {
    @Test
    fun formerlyStagedPatchesAreActiveAndPublishedExactlyOnce() {
        val registry = repoText("patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/registry/GboardPatchRegistry.kt", false)
        val active = registry.replace(Regex("(?s)/\\*.*?\\*/"), "")
        val names = generatedPublishedPatches().map { it.get("name").asString }
        assertMatchesPublishedRegistrationCount(names.size)
        listOf(
            "Use Bluetooth Microphone" to "gboardBluetoothMicrophonePatch",
            "Long-Press Editing Shortcuts" to "gboardLongPressQuickActionsPatch",
            "Advanced Voice Typing" to "gboardAdvancedVoiceTypingPatch",
        ).forEach { (name, decl) ->
            assertTrue(registry.contains("val $decl = gboardPublicResourcePatch("))
            assertTrue(active.contains("val $decl = gboardPublicResourcePatch("))
            assertEquals(1, names.count { it == name })
        }
    }
}
