package dev.rea.morphe.patches.common

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.Compatibility
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class AppPolicyTest {
    @Test
    fun `pinned compatibility advertises exact known versions only`() {
        assertEquals(
            listOf("1.0", "2.0"),
            compatibilityTargets(SpecMode.PINNED, setOf("2.0", "1.0")).map { it.version },
        )
        val compatibility = compatibility(SpecMode.PINNED, setOf("1.0"))
        assertTrue(compatibility.supports("1.0", null))
        assertFalse(compatibility.supports("2.0", null))
    }

    @Test
    fun `portable compatibility advertises tested versions while supporting any app version`() {
        val targets = compatibilityTargets(SpecMode.PORTABLE, setOf("2.0", "1.0"))
        assertEquals(1, targets.size)
        assertNull(targets.single().version)
        assertEquals("Tested versions: 1.0, 2.0", targets.single().description)

        val compatibility = compatibility(SpecMode.PORTABLE, setOf("1.0"))
        assertTrue(compatibility.supports("1.0", null))
        assertTrue(compatibility.supports("1.1", null))
        assertTrue(compatibility.supports("2.0", null))
    }

    @Test
    fun `version ordering uses numeric version comparison`() {
        assertEquals(
            listOf("1.2.0", "1.10.0"),
            compatibilityTargets(SpecMode.PINNED, setOf("1.10.0", "1.2.0")).map { it.version },
        )
        val portable = compatibilityTargets(SpecMode.PORTABLE, setOf("1.10.0", "1.2.0")).single()
        assertEquals("Tested versions: 1.2.0, 1.10.0", portable.description)
    }

    @Test
    fun `blank and empty known versions are rejected`() {
        for (versions in listOf(emptySet(), setOf(" "), setOf("1.0", ""))) {
            for (mode in SpecMode.entries) {
                assertThrows(IllegalArgumentException::class.java) {
                    compatibilityTargets(mode, versions)
                }
            }
        }
    }

    private fun compatibility(mode: SpecMode, knownVersions: Set<String>): Compatibility = Compatibility(
        packageName = "com.example.demo",
        name = "Demo",
        apkFileType = ApkFileType.APK,
        targets = compatibilityTargets(mode, knownVersions),
    )
}
