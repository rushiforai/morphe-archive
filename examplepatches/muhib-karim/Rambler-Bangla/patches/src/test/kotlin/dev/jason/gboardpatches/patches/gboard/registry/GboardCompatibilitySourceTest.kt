package dev.jason.gboardpatches.patches.gboard.registry

import app.morphe.patcher.patch.ApkFileType
import dev.jason.gboardpatches.patches.gboard.shared.repoText
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardCompatibilitySourceTest {
    @Test
    fun defaultCompatibilityPreservesExactGboard1854Identity() {
        val constants = repoText("patches/src/main/kotlin/dev/jason/gboardpatches/patches/shared/Constants.kt", false)
        assertEquals(GBOARD_PKG, COMPATIBILITY_GBOARD.packageName)
        assertEquals(ApkFileType.APK, COMPATIBILITY_GBOARD.apkFileType)
        assertEquals(
            setOf("7ce83c1b71f3d572fed04c8d40c5cb10ff75e6d87d9df6fbd53f0468c2905053", "f0fd6c5b410f25cb25c3b53346c8972fae30f8ee7411df910480ad6b2d60db83"),
            COMPATIBILITY_GBOARD.signatures,
        )
        assertEquals(listOf(GBOARD_TARGET_VER), COMPATIBILITY_GBOARD.targets.map { it.version })
        assertTrue(COMPATIBILITY_GBOARD.targets.none { it.isExperimental })
        assertTrue(constants.contains("GboardTargetAdmission.packageName") && constants.contains("GboardTargetAdmission.versionNames"))
        assertFalse(constants.contains("17.0.10"))
    }

    @Test
    fun allPublishedPatchesUseTheSharedCompatibility() {
        val registry = repoText("patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/registry/GboardPatchRegistry.kt", false)
        val blocks = registry.replace(Regex("(?s)/\\*.*?\\*/"), "").split("@Suppress(\"unused\")")
            .filter { Regex("""val\s+gboard[A-Za-z0-9]+Patch\s*=\s*gboardPublicResourcePatch\(""").containsMatchIn(it) }
        assertMatchesPublishedRegistrationCount(blocks.size)
        blocks.forEach { block ->
            assertEquals(1, Regex("""compatibleWith\s*\(\s*COMPATIBILITY_GBOARD\s*\)""").findAll(block).count())
            assertFalse(Regex("""compatibleWith\s*\((?!\s*COMPATIBILITY_GBOARD\s*\))""").containsMatchIn(block))
        }
        assertTrue(registry.contains("import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD"))
    }
}
