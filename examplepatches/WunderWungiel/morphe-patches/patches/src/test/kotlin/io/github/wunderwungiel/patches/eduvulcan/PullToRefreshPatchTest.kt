package io.github.wunderwungiel.patches.eduvulcan

import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import java.nio.file.Path
import kotlin.test.*
import org.junit.jupiter.api.io.TempDir

class PullToRefreshPatchTest {
    @Test
    fun `patch metadata is selected by default and restricted to the analyzed build`() {
        assertEquals("Add pull-to-refresh", pullToRefreshPatch.name)
        assertEquals("Pull down to refresh Messages, Attendance (week, month and year) and school announcements.", pullToRefreshPatch.description)
        assertTrue(pullToRefreshPatch.default)
        val compatibility = pullToRefreshPatch.compatibility!!.single()
        assertEquals("pl.edu.vulcan.hebe.ce", compatibility.packageName)
        assertEquals("eduVULCAN", compatibility.name)
        val target = compatibility.targets.single()
        assertEquals("26.09.01 (G)", target.version)
        assertEquals(mapOf(SupportedAbi.ARM64_V8A to 1037), target.versionCodes)
        assertEquals(32, target.minSdk)
        assertFalse(target.isExperimental)
        assertNull(target.description)
    }

    @Test
    fun `compatibility accepts only the analyzed eduVULCAN metadata`() {
        fun metadata(packageName: String, version: String, code: String): PackageMetadata =
            PackageMetadata::class.java.declaredConstructors.single()
                .newInstance(packageName, version, code, null) as PackageMetadata

        EduVulcanBuild.validate(metadata("pl.edu.vulcan.hebe.ce", "26.09.01 (G)", "1037"))
        for ((packageName, version, code) in listOf(
            Triple("pl.edu.vulcan.hebe.ce.test", "26.09.01 (G)", "1037"),
            Triple("pl.edu.vulcan.hebe.ce", "26.09.02", "1037"),
            Triple("pl.edu.vulcan.hebe.ce", "26.09.01 (G)", "1038"),
        )) {
            assertFailsWith<PatchException> { EduVulcanBuild.validate(metadata(packageName, version, code)) }
        }
    }

    @Test
    fun `reject missing ARM64 and modified inputs`(@TempDir directory: Path) {
        val file = directory.resolve("input").toFile()
        assertFailsWith<PatchException> { EduVulcanBuild.patchNative(file, RefreshEdits::apply) }
        file.writeBytes(byteArrayOf(1))
        assertFailsWith<PatchException> { EduVulcanBuild.patchNative(file, RefreshEdits::apply) }
        assertContentEquals(byteArrayOf(1), file.readBytes())
        assertFailsWith<PatchException> { RefreshEdits.apply(ByteArray(64)) }
    }
}
