package dev.jason.gboardpatches.patches.gboard.registry

import dev.jason.gboardpatches.patches.gboard.shared.repoText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardEnglishQwertyPatchRegistrySourceTest {
    @Test
    fun registryRenamesEnglishPatchToUppercaseToggle() {
        val source = registry()
        listOf(
            "val gboardEnglishQwertySlideUppercaseTogglePatch = gboardPublicResourcePatch(",
            "name = \"English QWERTY Up-Flick Uppercase\"",
            "description = \"英文 QWERTY 鍵盤上滑大小寫\\nFlick up on the English QWERTY keyboard to toggle uppercase and lowercase.\"",
        ).forEach { assertTrue(source.contains(it)) }
        listOf("name = \"English QWERTY Slide Uppercase Toggle\"", "name = \"English QWERTY Slide Symbols\"", "slide-up and slide-down symbol input")
            .forEach { assertFalse(source.contains(it)) }
    }

    @Test
    fun englishPatchUsesBindTimeSoftKeyAndPointerImplementationWithoutResourceMutation() {
        val source = registry()
        val wiring = repoText("patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/registry/GboardContributionWiring.kt", false)
        val block = englishBlock(source)
        listOf("gboardAboutPageResourcePatch", "gboardPatchesSettingsPatch", "gboardEnglishUppercaseToggleFeatureMarkerPatch")
            .forEach { assertTrue(block.contains(it)) }
        listOf("gboardEnglishQwertySoftKeyPatch", "gboardEnglishQwertyPointerPatch").forEach { assertTrue(wiring.contains(it)) }
        assertFalse(block.contains("gboardZhuyin"))
        val deps = Regex("""gboard[A-Za-z0-9]+Patch""").findAll(block.substringAfter("dependsOn(").substringBefore(")")).map { it.value }.toSet()
        assertEquals(setOf("gboardAboutPageResourcePatch", "gboardPatchesSettingsPatch", "gboardEnglishUppercaseToggleFeatureMarkerPatch"), deps)
    }

    @Test
    fun englishPatchUsesInAppSettingsInsteadOfManagerPatchOptions() {
        val block = englishBlock(registry())
        listOf("booleanOption(", "title = \"啟用英文鍵盤上滑大寫\"", "\"啟用\" to true").forEach { assertFalse(block.contains(it)) }
    }

    private fun englishBlock(source: String): String {
        val start = source.indexOf("val gboardEnglishQwertySlideUppercaseTogglePatch")
        val end = source.indexOf("val gboardZhuyinQuickTraditionalSimplifiedTogglePatch")
        assertTrue("English QWERTY patch missing", start >= 0)
        assertTrue("Expected following patch boundary", end > start)
        return source.substring(start, end)
    }

    private fun registry() = repoText("patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/registry/GboardPatchRegistry.kt", false)
}
