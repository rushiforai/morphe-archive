package dev.jason.gboardpatches.patches.gboard.features.zhuyinslide

import dev.jason.gboardpatches.patches.gboard.shared.repoPath
import dev.jason.gboardpatches.patches.gboard.shared.repoText
import java.nio.file.Files
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardZhuyinSlidePatchShapeTest {
    @Test
    fun `active slide patch is bind time only and contains no resource mutation`() {
        val dir = repoPath("patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/features/zhuyinslide")
        val sources = Files.list(dir).use { p -> p.filter { it.fileName.toString().endsWith(".kt") }.map(Files::readString).toList().joinToString("\n") }
        assertFalse(Files.exists(dir.resolve("GboardZhuyinSlideResourcePatch.kt")))
        listOf("xml_0x7f17117a", "xml_0x7f171179", "slideup_data", "slidedown_data", "ensureTemplateAction", "setAttribute(")
            .forEach { assertFalse("Found active resource mutation $it", sources.contains(it)) }
        assertTrue(sources.contains("GboardSoftKeyFamilyFeature.ZHUYIN_SLIDE"))
    }

    @Test
    fun `softkey contribution leaves parity ordering to the family composer`() {
        val source = repoText("patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/features/zhuyinslide/GboardZhuyinSlideSoftKeyPatch.kt")
        assertTrue(source.contains("GboardSoftKeyFamilyFeature.ZHUYIN_SLIDE") && source.contains("gboardSoftKeyFamilyFeaturePatch"))
        assertFalse(source.contains("maxOf(") || source.contains("addInstructions"))
    }

    @Test
    fun `public registry depends on extension bind and pointer patches without resource patch`() {
        val registry = repoText("patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/registry/GboardPatchRegistry.kt")
        val wiring = repoText("patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/registry/GboardContributionWiring.kt")
        val start = registry.indexOf("val gboardZhuyinSlideInputPatch")
        val end = registry.indexOf("val gboardEnglishQwertySlideUppercaseTogglePatch", start)
        assertTrue(start >= 0 && end > start)
        val block = registry.substring(start, end)
        assertTrue(block.contains("gboardPatchesExtensionCarrierPatch") && !block.contains("gboardZhuyinSlideResourcePatch"))
        assertTrue(wiring.contains("gboardZhuyinSlideSoftKeyPatch") && wiring.contains("gboardZhuyinSlidePointerAnchorPatch"))
    }
}
