package io.github.wunderwungiel.patches.eduvulcan

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import java.nio.file.Path
import kotlin.test.*
import org.junit.jupiter.api.io.TempDir

class PullToRefreshPatchTest {
    @Test
    fun `patch metadata is selected by default and restricted to the analyzed build`() {
        assertEquals("Add pull-to-refresh", pullToRefreshPatch.name)
        assertEquals("Adds pulling down to refresh Messages, Attendance (week), school announcements, Grades, Homework, Exams, praises/remarks, Calendar and lesson plan.", pullToRefreshPatch.description)
        assertTrue(pullToRefreshPatch.default)
        val compatibility = pullToRefreshPatch.compatibility!!.single()
        assertEquals("pl.edu.vulcan.hebe.ce", compatibility.packageName)
        assertEquals("eduVULCAN", compatibility.name)
        val target = compatibility.targets.single()
        assertEquals("26.09.02 (G)", target.version)
        assertEquals(mapOf(SupportedAbi.ARM64_V8A to 1042), target.versionCodes)
        assertEquals(29, target.minSdk)
        assertFalse(target.isExperimental)
        assertNull(target.description)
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
