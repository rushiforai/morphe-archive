package io.github.wunderwungiel.patches.fruitninja

import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import io.github.wunderwungiel.patches.shared.native.NativePatcher
import io.github.wunderwungiel.patches.shared.native.NativeReplacement
import io.github.wunderwungiel.patches.shared.native.hex
import io.github.wunderwungiel.patches.util.AppArchive
import kotlin.test.*
import org.junit.jupiter.api.Assumptions.assumeTrue

class FruitNinjaPatchTest {
    @Test
    fun `compatibility accepts only analyzed Fruit Ninja 2_4_6 ARM64 metadata`() {
        val target = FruitNinjaBuild.compatibility.targets.single()
        assertEquals("2.4.6", target.version)
        assertEquals(mapOf(SupportedAbi.ARM64_V8A to 54474303), target.versionCodes)
        assertEquals(16, target.minSdk)
        assertFalse(target.isExperimental)
        assertNull(target.description)

        fun metadata(packageName: String, version: String, code: String): PackageMetadata =
            PackageMetadata::class.java.declaredConstructors.single()
                .newInstance(packageName, version, code, null) as PackageMetadata

        FruitNinjaBuild.validate(metadata("com.halfbrick.fruitninja", "2.4.6", "54474303"))
        for ((version, code) in listOf("2.4.5" to "54474303", "2.4.6" to "54474302")) {
            assertFailsWith<PatchException> { FruitNinjaBuild.validate(metadata("com.halfbrick.fruitninja", version, code)) }
        }
        assertFailsWith<PatchException> { FruitNinjaBuild.validate(metadata("com.halfbrick.fruitninja2", "2.4.6", "54474303")) }
    }

    @Test
    fun `patch metadata is concise`() {
        assertEquals("Fix high refresh rate speed", fixHighRefreshRatePatch.name)
        assertEquals("Keeps game speed correct on high-refresh-rate displays.", fixHighRefreshRatePatch.description)
        assertTrue(fixHighRefreshRatePatch.default)
    }

    @Test
    fun `unknown and truncated libraries fail closed`() {
        for (bytes in listOf(byteArrayOf(), ByteArray(128), ByteArray(21_733_656))) {
            assertFailsWith<PatchException> { RefreshRateEdits.apply(bytes) }
        }
    }

    @Test
    fun `integration - exact native edits preserve all unrelated bytes`() {
        val path = System.getProperty("fruitninja.test.archive")
        assumeTrue(!path.isNullOrBlank(), "Set FRUITNINJA_TEST_ARCHIVE to the authorized original")
        val original = AppArchive(path!!).use { it.read(FruitNinjaBuild.libraryPath) }
        assertEquals(FruitNinjaBuild.originalSha256, NativePatcher.sha256(original))
        val patched = RefreshRateEdits.apply(original)
        assertEquals(FruitNinjaBuild.patchedSha256, NativePatcher.sha256(patched))
        assertEquals(original.size, patched.size)
        val edits = RefreshRateEdits.build.edits.sortedBy { it.offset }
        assertEquals(2, edits.size)
        for (edit in edits) {
            val start = edit.pattern.find(original, edit.name) + edit.offset
            assertContentEquals(edit.before, original.copyOfRange(start, start + edit.before.size))
            assertContentEquals(
                (edit.replacement as NativeReplacement.Bytes).bytes,
                patched.copyOfRange(start, start + edit.before.size),
            )
        }
        assertContentEquals(original.copyOfRange(0, 0x1334040), patched.copyOfRange(0, 0x1334040))
        assertContentEquals(hex("556a763a6f12833a"), patched.copyOfRange(0x1334040, 0x1334048))
        assertContentEquals(original.copyOfRange(0x1334048, original.size), patched.copyOfRange(0x1334048, patched.size))
        assertFailsWith<PatchException> { RefreshRateEdits.apply(patched) }
        val altered = original.copyOf().also { it[0x1334040] = (it[0x1334040].toInt() xor 1).toByte() }
        assertFailsWith<PatchException> { RefreshRateEdits.apply(altered) }
    }
}
