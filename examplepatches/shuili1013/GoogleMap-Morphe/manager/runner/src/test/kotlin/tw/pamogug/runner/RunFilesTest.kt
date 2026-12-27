package tw.pamogug.runner

import android.app.ApplicationExitInfo
import java.io.File
import java.io.IOException
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RunFilesTest {
    private val dir = Files.createTempDirectory("run").toFile()
    private val files = RunFiles(dir.resolve("files"), dir.resolve("no_backup"))

    @AfterTest fun clean() { dir.deleteRecursively() }

    @Test fun `a record survives being written and read`() {
        assertNull(files.read())
        val run = RunRecord("a", RunRecord.Status.FAILED, 12, PatchFailure.WRONG_VERSION, listOf("26.44", "多行\n= 26.49"))
        files.write(run)
        assertEquals(run, files.read())
        files.forget()
        assertNull(files.read())
    }

    @Test fun `only the output of a finished run is kept`() {
        fun fill() = listOf(files.output, files.output.resolveSibling("maps-patched.apk.part"), files.work.resolve("a/b"))
            .onEach { it.parentFile!!.mkdirs(); it.writeText("x") }
        for (status in RunRecord.Status.entries) {
            val (output, part, work) = fill()
            files.write(RunRecord("a", status))
            files.cleanUp()
            assertEquals(status == RunRecord.Status.DONE, output.exists(), status.name)
            assertFalse(part.exists() || work.exists())
        }
    }

    @Test fun `the log keeps secrets out`() {
        val file = dir.resolve("log")
        RunLog(file).apply { hide("s3cret"); line("password=s3cret"); error(IOException("s3cret")) }
        assertFalse("s3cret" in file.readText())
        assertTrue("password=***" in file.readText())
    }

    @Test fun `old logs go`() {
        val logs = File(files.newLog().parent)
        repeat(9) { logs.resolve("patch-2026010$it-000000.log").writeText("") }
        val new = files.newLog().apply { writeText("") }
        assertEquals(5, logs.list()!!.size)
        assertEquals(new, files.latestLog)
    }

    @Test fun `tells memory from other ends`() {
        val low = ApplicationExitInfo.REASON_LOW_MEMORY
        val signaled = ApplicationExitInfo.REASON_SIGNALED
        assertEquals(PatchFailure.LOW_MEMORY, PatchFailure.ofExit(low, 0, true))
        assertEquals(PatchFailure.LOW_MEMORY, PatchFailure.ofExit(signaled, 9, false))
        assertEquals(PatchFailure.KILLED, PatchFailure.ofExit(signaled, 9, true))
        assertEquals(PatchFailure.CRASHED, PatchFailure.ofExit(ApplicationExitInfo.REASON_CRASH_NATIVE, 11, true))
        assertEquals(PatchFailure.KILLED, PatchFailure.ofExit(null, 0, true))
        assertTrue(PatchFailure.LOW_MEMORY.outOfMemory && PatchFailure.HEAP_FULL.outOfMemory)
        assertEquals(2, PatchFailure.entries.count { it.outOfMemory })
    }

    @Test fun `describes what a run failed on`() {
        fun of(e: Throwable) = PatcherService.describe(e)
        assertEquals(PatchFailure.HEAP_FULL, of(IllegalStateException("x", RuntimeException(OutOfMemoryError()))).first)
        assertEquals(PatchFailure.NO_SPACE, of(IOException("write failed: ENOSPC (No space left on device)")).first)
        assertEquals(PatchFailure.NOT_MAPS to listOf("a.b"), of(PatchFailureException(PatchFailure.NOT_MAPS, listOf("a.b"))))
        assertEquals(PatchFailure.PATCH_ERROR to listOf("Patch failed: A: not found"), of(IllegalStateException("Patch failed: A", IOException("not found"))))
    }
}
