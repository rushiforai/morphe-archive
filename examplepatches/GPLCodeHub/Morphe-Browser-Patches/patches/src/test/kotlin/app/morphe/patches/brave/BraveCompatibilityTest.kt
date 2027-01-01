package app.morphe.patches.brave

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Patch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class BraveCompatibilityTest {
    private val expectedPackages = setOf(
        "com.brave.browser",
        "com.brave.browser_beta",
        "com.brave.browser_nightly",
    )

    private val expectedFileTypes = setOf(
        ApkFileType.APK,
        ApkFileType.APKM,
    )

    private val expectedDisplayNames = listOf(
        "Brave Browser",
        "Brave Browser APKM",
        "Brave Beta",
        "Brave Beta APKM",
        "Brave Nightly",
        "Brave Nightly APKM",
    )

    private fun assertCompleteBraveCompatibility(
        compatibilities: Collection<Compatibility>?,
        stableExperimental: Boolean,
        betaNightlyExperimental: Boolean = true,
        patchLabel: String,
    ) {
        assertNotNull(compatibilities, "$patchLabel must declare compatibility")
        val list = compatibilities.toList()
        assertEquals(6, list.size, "$patchLabel must declare 6 Brave compatibility entries")
        assertEquals(
            expectedDisplayNames,
            list.map { it.name },
            "$patchLabel must keep distinct APK/APKM display names in APK-first order",
        )
        assertEquals(
            expectedPackages,
            list.mapNotNull { it.packageName }.toSet(),
            "$patchLabel must target Stable, Beta, and Nightly",
        )
        for (pkg in expectedPackages) {
            val entriesForPkg = list.filter { it.packageName == pkg }
            assertEquals(
                expectedFileTypes,
                entriesForPkg.mapNotNull { it.apkFileType }.toSet(),
                "$patchLabel must support both APK and APKM for $pkg",
            )
            val expectedExperimental = if (pkg == "com.brave.browser") stableExperimental else betaNightlyExperimental
            for (entry in entriesForPkg) {
                assertEquals(
                    BRAVE_APP_ICON_COLOR,
                    entry.appIconColor,
                    "$patchLabel must preserve Brave appIconColor for ${entry.name}",
                )
                val target = entry.targets.single()
                assertEquals(
                    null,
                    target.version,
                    "$patchLabel must stay version-unpinned for ${entry.name}",
                )
                assertEquals(
                    expectedExperimental,
                    target.isExperimental,
                    "$patchLabel must preserve isExperimental=$expectedExperimental for ${entry.name}",
                )
            }
        }
    }

    @Test
    fun `shared helper covers APK and APKM for all Brave channels`() {
        assertCompleteBraveCompatibility(
            braveCompatibilities(stableExperimental = false),
            stableExperimental = false,
            patchLabel = "braveCompatibilities(stableExperimental = false)",
        )
        assertCompleteBraveCompatibility(
            braveCompatibilities(stableExperimental = true),
            stableExperimental = true,
            patchLabel = "braveCompatibilities(stableExperimental = true)",
        )
        assertCompleteBraveCompatibility(
            braveCompatibilities(stableExperimental = false, betaNightlyExperimental = false),
            stableExperimental = false,
            betaNightlyExperimental = false,
            patchLabel = "braveCompatibilities(stableExperimental = false, betaNightlyExperimental = false)",
        )
    }

    @Test
    fun `every public Brave patch and resource dependency declares full APK and APKM compatibility`() {
        data class Spec(
            val patch: Patch,
            val stableExperimental: Boolean,
            val betaNightlyExperimental: Boolean,
            val hasResourceDependency: Boolean,
        )

        val bravePatches = listOf(
            Spec(braveOriginPatch, false, true, true),
            Spec(braveAmoledThemePatch, false, true, true),
            Spec(braveStartupPerformanceOptimizationPatch, false, true, true),
            Spec(braveNtpFourColumnTilesPatch, true, true, true),
            Spec(customNtpWallpaperPatch, true, true, true),
            Spec(braveQuettaVideoPlayerPatch, false, false, true),
            Spec(braveMorpheSettingsPatch, false, false, true),
        )

        for ((patch, stableExperimental, betaNightlyExperimental, hasResourceDependency) in bravePatches) {
            val patchName = patch.name ?: patch.toString()
            assertCompleteBraveCompatibility(
                patch.compatibility,
                stableExperimental = stableExperimental,
                betaNightlyExperimental = betaNightlyExperimental,
                patchLabel = patchName,
            )
            if (hasResourceDependency) {
                assertTrue(
                    patch.dependencies.isNotEmpty(),
                    "$patchName must declare its resource dependency patch",
                )
                for (dependency in patch.dependencies) {
                    assertCompleteBraveCompatibility(
                        dependency.compatibility,
                        stableExperimental = stableExperimental,
                        betaNightlyExperimental = betaNightlyExperimental,
                        patchLabel = "$patchName -> ${dependency.name ?: dependency}",
                    )
                }
            }
        }
    }
}
