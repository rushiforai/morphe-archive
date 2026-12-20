package dev.jason.gboardpatches.patches.gboard.registry

import dev.jason.gboardpatches.patches.gboard.shared.repoText
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardZhuyinBottomRowPatchRegistrySourceTest {
    @Test
    fun registryDefinesIndependentZhuyinBottomRowPatch() {
        val source = registry()
        listOf(
            "val gboardZhuyinBottomRowWeightPatch = gboardPublicResourcePatch(",
            "name = \"Zhuyin Bottom Row Key Sizes\"",
            "gboardPatchesSettingsPatch", "gboardZhuyinBottomRowWeightFeatureMarkerPatch", "gboardZhuyinBottomRowWeightSoftKeyPatch",
        ).forEach { assertTrue(source.contains(it)) }
    }

    @Test
    fun zhuyinBottomRowPatchStaysIndependentFromOtherKeyboardFamilies() {
        val source = registry()
        val start = source.indexOf("val gboardZhuyinBottomRowWeightPatch")
        val end = source.indexOf("val gboardPackageRenamePatch")
        assertTrue("Zhuyin bottom row patch missing", start >= 0)
        assertTrue("Expected following patch boundary", end > start)
        val block = source.substring(start, end)
        assertFalse(block.contains("gboardTopRowSwipe") || block.contains("gboardClipboard"))
    }

    private fun registry() = repoText("patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/registry/GboardPatchRegistry.kt", false)
}
