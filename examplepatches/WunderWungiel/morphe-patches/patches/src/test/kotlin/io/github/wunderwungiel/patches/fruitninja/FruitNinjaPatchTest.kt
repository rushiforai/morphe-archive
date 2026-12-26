package io.github.wunderwungiel.patches.fruitninja

import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import io.github.wunderwungiel.patches.shared.native.NativePatcher
import io.github.wunderwungiel.patches.shared.native.hex
import io.github.wunderwungiel.patches.util.AppArchive
import java.util.zip.ZipFile
import kotlin.test.*
import org.junit.jupiter.api.Assumptions.assumeTrue

class FruitNinjaPatchTest {
    @Test
    fun `compatibility accepts only analyzed Fruit Ninja 2_4_6 metadata`() {
        val target = FruitNinjaBuild.compatibility.targets.single()
        assertEquals("2.4.6", target.version)
        assertEquals(
            mapOf(SupportedAbi.ARM64_V8A to 54474303, SupportedAbi.ARMEABI_V7A to 54474301),
            target.versionCodes,
        )
        assertEquals(16, target.minSdk)
        assertFalse(target.isExperimental)
        assertNull(target.description)

        fun build(packageName: String, version: String, code: String) = FruitNinjaBuild.forMetadata(
            PackageMetadata::class.java.declaredConstructors.single()
                .newInstance(packageName, version, code, null) as PackageMetadata,
        )

        assertEquals(FruitNinjaBuild.ARM64, build("com.halfbrick.fruitninja", "2.4.6", "54474303"))
        assertEquals(FruitNinjaBuild.ARMV7, build("com.halfbrick.fruitninja", "2.4.6", "54474301"))
        for ((version, code) in listOf("2.4.5" to "54474303", "2.4.5" to "54474301", "2.4.6" to "54474302")) {
            assertFailsWith<PatchException> { build("com.halfbrick.fruitninja", version, code) }
        }
        assertFailsWith<PatchException> { build("com.halfbrick.fruitninja2", "2.4.6", "54474303") }
    }

    @Test
    fun `patch metadata is concise`() {
        assertEquals("Fix high refresh rate speed", fixHighRefreshRatePatch.name)
        assertEquals("Keeps game speed correct on high-refresh-rate displays.", fixHighRefreshRatePatch.description)
        assertTrue(fixHighRefreshRatePatch.default)
    }

    @Test
    fun `unknown and truncated libraries fail closed`() {
        for (build in FruitNinjaBuild.entries) {
            for (bytes in listOf(byteArrayOf(), ByteArray(128), ByteArray(21_733_656), ByteArray(16_587_184))) {
                assertFailsWith<PatchException> { RefreshRateEdits.apply(bytes, build) }
            }
        }
    }

    @Test
    fun `integration - exact native edits preserve all unrelated bytes`() {
        val path = System.getProperty("fruitninja.test.archive")
        assumeTrue(!path.isNullOrBlank(), "Set FRUITNINJA_TEST_ARCHIVE to the ARM64 or ARMv7 original")
        val build = ZipFile(path!!).use { zip ->
            FruitNinjaBuild.entries.single { zip.getEntry(it.libraryPath) != null }
        }
        val at = when (build) {
            FruitNinjaBuild.ARM64 -> 0x1334040
            FruitNinjaBuild.ARMV7 -> 0x7c579c
        }
        val original = AppArchive(path).use { it.read(build.libraryPath) }
        assertEquals(build.originalSha256, NativePatcher.sha256(original))
        val patched = RefreshRateEdits.apply(original, build)
        assertEquals(build.patchedSha256, NativePatcher.sha256(patched))
        assertEquals(original.size, patched.size)
        assertContentEquals(original.copyOfRange(0, at), patched.copyOfRange(0, at))
        assertContentEquals(hex("eba77f3cb9fc873c"), original.copyOfRange(at, at + 8))
        assertContentEquals(hex("556a763a6f12833a"), patched.copyOfRange(at, at + 8))
        assertContentEquals(original.copyOfRange(at + 8, original.size), patched.copyOfRange(at + 8, patched.size))
        assertFailsWith<PatchException> { RefreshRateEdits.apply(patched, build) }
        for (other in FruitNinjaBuild.entries - build) {
            assertFailsWith<PatchException> { RefreshRateEdits.apply(original, other) }
        }
        val altered = original.copyOf().also { it[at] = (it[at].toInt() xor 1).toByte() }
        assertFailsWith<PatchException> { RefreshRateEdits.apply(altered, build) }
    }
}
