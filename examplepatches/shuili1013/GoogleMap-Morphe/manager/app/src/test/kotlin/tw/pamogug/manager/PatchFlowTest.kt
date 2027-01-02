package tw.pamogug.manager

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import tw.pamogug.core.ApkInfo
import tw.pamogug.core.Packages
import tw.pamogug.core.PatchInfo
import tw.pamogug.core.PatchRunner
import tw.pamogug.core.PatchState
import tw.pamogug.core.PatchStep
import tw.pamogug.core.SupportedMaps
import tw.pamogug.manager.flow.InputState
import tw.pamogug.manager.flow.InstallStep
import tw.pamogug.manager.flow.MICROG_PATCH
import tw.pamogug.manager.flow.OpenResult
import tw.pamogug.manager.flow.SaveStep
import tw.pamogug.manager.flow.PatchFlow
import tw.pamogug.manager.flow.PatchTools
import tw.pamogug.manager.flow.PickError
import tw.pamogug.manager.flow.PickedFile
import tw.pamogug.manager.install.AppRecord
import tw.pamogug.manager.install.InstallConflict
import tw.pamogug.manager.install.InstallSource
import tw.pamogug.manager.install.Phone
import tw.pamogug.runner.InputProblem
import tw.pamogug.runner.MapsInput
import java.io.File
import java.io.IOException
import java.io.InputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

private val MAPS = SupportedMaps("26.49.01.1032234246", 1068917329)

private class TestTools(override val runner: TestRunner) : PatchTools {
    var damaged = false
    override fun revision() = if (damaged) throw IOException("damaged") else "r2"
    override fun supported() = if (damaged) throw IOException("damaged") else listOf(MAPS)
    override fun problemOf(file: File, info: ApkInfo, supported: List<SupportedMaps>) = MapsInput.problemOf(info, supported)
}

private class TestRunner(dir: File) : PatchRunner {
    override val state = MutableStateFlow<PatchState>(PatchState.Idle)
    override val log = File(dir, "log")
    val started = mutableListOf<String>()
    override fun inspect(apk: File): ApkInfo {
        val text = apk.readText()
        require(text != "junk") { "junk" }
        return ApkInfo(Packages.STOCK_MAPS, text, MAPS.versionCode, MapsInput.GOOGLE_CERTIFICATES.toList(), true)
    }
    override fun patches() = listOf(PatchInfo("a", null, true), PatchInfo("b", null, false), PatchInfo(MICROG_PATCH, null, false))
    override fun start(input: File, patches: Set<String>?) { started += input.name + " " + patches?.sorted() }
    override fun cancel() {}
}

private class TestPhone : Phone {
    var maps: AppRecord? = null
    var archive: AppRecord? = null
    override fun installed(packageName: String) = maps?.takeIf { it.packageName == packageName }
    var source = InstallSource("a", "b")
    override fun installSource(packageName: String) = source
    override fun archive(apk: File) = archive
}

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class PatchFlowTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val dir = context.filesDir.resolve("input")
    private val runner = TestRunner(context.filesDir.apply { mkdirs() })
    private val tools = TestTools(runner)
    private val phone = TestPhone()
    private val good = MAPS.versionName
    private val app = AppRecord(Packages.PATCHED_MAPS, good, 5, setOf("a"), lastUpdateTime = 100)

    /** A new process: same disk, nothing in memory. The old one is ended with [Job.cancel]. */
    private fun TestScope.process(job: Job = Job()): PatchFlow {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val flow = PatchFlow(
            dir, context.getSharedPreferences("flow", Context.MODE_PRIVATE), tools, phone, CoroutineScope(job + dispatcher), dispatcher,
        )
        advanceUntilIdle()
        return flow
    }

    private fun file(name: String, text: String) = PickedFile(name, text.length.toLong()) { text.byteInputStream() }
    private fun output() = context.filesDir.resolve("patched.apk").apply { writeText("apk") }

    @Test fun `a Maps with other patches than those in this app is to be patched again`() = runTest {
        assertEquals(false, process().state.value.outdated, "nothing installed")
        // Before 2.1.0 there was no mark.
        for ((mark, outdated) in listOf(null to true, "r1" to true, "r2" to false)) {
            phone.maps = app.copy(patches = mark)
            assertEquals(outdated, process().state.value.outdated, "$mark")
        }
        val flow = process()
        phone.maps = app.copy(patches = "r1")
        flow.refresh(); advanceUntilIdle()
        assertEquals(true, flow.state.value.outdated)
        // Nothing can be patched with patches that cannot be read.
        tools.damaged = true
        assertEquals(false, process().state.value.outdated)
    }

    @Test fun `a chosen file is kept for the next process`() = runTest {
        val first = Job()
        process(first).run { pick(file("Maps 26.APKM", good)); advanceUntilIdle() }
        first.cancel()
        val flow = process()
        val input = assertIs<InputState.Ready>(flow.state.value.input)
        assertEquals("Maps 26.APKM", input.name)
        assertNull(input.problem)
        flow.patch(); advanceUntilIdle()
        assertEquals(listOf("maps.apkm [$MICROG_PATCH, a]"), runner.started)
    }

    @Test fun `a file handed over is chosen, checked and not patched by itself`() = runTest {
        val flow = process()
        assertEquals(OpenResult.CHOSEN, flow.open { file("Maps.APKM", "1.0") }); advanceUntilIdle()
        assertIs<InputProblem.WrongVersion>(assertIs<InputState.Ready>(flow.state.value.input).problem)
        assertEquals(OpenResult.CHOSEN, flow.open { file("Maps.apkm", good) }); advanceUntilIdle()
        assertEquals(true, flow.state.value.patchable)
        assertEquals(emptyList(), runner.started)
    }

    @Test fun `a file handed over that is none of ours leaves the present choice`() = runTest {
        val flow = process()
        flow.pick(file("good.apkm", good)); advanceUntilIdle()
        for (name in listOf("film.mp4", "maps.apkm.exe", "apkm", "")) assertEquals(OpenResult.NOT_ARCHIVE, flow.open { PickedFile(name, 1) { error("must not be opened") } })
        assertEquals(OpenResult.UNREADABLE, flow.open { throw SecurityException("no permission") })
        runner.state.value = PatchState.Running(PatchStep.LOADING); advanceUntilIdle()
        assertEquals(OpenResult.BUSY, flow.open { error("must not be asked") })
        advanceUntilIdle()
        assertEquals("good.apkm", assertIs<InputState.Ready>(flow.state.value.input).name)
    }

    @Test fun `with a damaged bundle nothing starts and no version is claimed`() = runTest {
        tools.damaged = true
        val flow = process()
        flow.pick(file("a.apkm", good)); advanceUntilIdle()
        flow.patch(); advanceUntilIdle()
        assertEquals(true, flow.state.value.bundleDamaged)
        assertEquals(emptyList(), flow.state.value.supported)
        assertEquals(emptyList(), runner.started)
    }

    @Test fun `the finished APK can be saved, and a failure is told`() = runTest {
        val flow = process()
        flow.save { error("nothing to save yet") }; advanceUntilIdle()
        assertNull(flow.state.value.save)
        runner.state.value = PatchState.Done(output()); advanceUntilIdle()
        val copy = java.io.ByteArrayOutputStream()
        flow.save { copy }; advanceUntilIdle()
        assertEquals("apk", copy.toString())
        assertEquals(SaveStep.DONE, flow.state.value.save)
        flow.save { null }; advanceUntilIdle()
        assertEquals(SaveStep.FAILED, flow.state.value.save)
    }

    @Test fun `a hostile file name stays inside the folder`() = runTest {
        process().pick(file("../../evil.sh", good)); advanceUntilIdle()
        assertEquals(listOf("maps.apkm"), dir.list()!!.toList())
        assertEquals(false, context.filesDir.resolve("evil.sh").exists())
    }

    @Test fun `an unsupported or unreadable file is not patched`() = runTest {
        val flow = process()
        flow.pick(file("a.apkm", "1.0")); advanceUntilIdle()
        assertIs<InputProblem.WrongVersion>(assertIs<InputState.Ready>(flow.state.value.input).problem)
        flow.patch()
        flow.pick(file("b.apkm", "junk")); advanceUntilIdle()
        assertIs<InputState.Unreadable>(flow.state.value.input)
        flow.patch(); advanceUntilIdle()
        assertEquals(emptyList(), runner.started)
    }

    @Test fun `a copy that breaks off leaves the previous file`() = runTest {
        val flow = process()
        flow.pick(file("good.apkm", good)); advanceUntilIdle()
        flow.pick(PickedFile("bad.apkm", 10) {
            object : InputStream() {
                private var n = 0
                override fun read(): Int = if (n++ < 3) 1 else throw IOException("gone")
            }
        })
        advanceUntilIdle()
        assertEquals(PickError.UNREADABLE, flow.state.value.pickError)
        assertEquals("good.apkm", assertIs<InputState.Ready>(flow.state.value.input).name)
        assertEquals(listOf("maps.apkm"), dir.list()!!.toList())
    }

    @Test fun `a file larger than the free space is refused before copying`() = runTest {
        val flow = process()
        flow.pick(PickedFile("huge.apkm", Long.MAX_VALUE) { error("must not be opened") }); advanceUntilIdle()
        assertEquals(PickError.NO_SPACE, flow.state.value.pickError)
        assertEquals(InputState.None, flow.state.value.input)
    }

    @Test fun `the finished APK outlives the process, a new run drops it`() = runTest {
        val first = Job()
        process(first)
        runner.state.value = PatchState.Done(output()); advanceUntilIdle()
        first.cancel()
        runner.state.value = PatchState.Idle
        val flow = process()
        assertEquals(output(), flow.state.value.output)
        runner.state.value = PatchState.Running(PatchStep.LOADING); advanceUntilIdle()
        assertNull(flow.state.value.output)
        runner.state.value = PatchState.Failed("x"); advanceUntilIdle()
        assertNull(process().state.value.output)
    }

    @Test fun `an update signed by another key is caught before installing`() = runTest {
        phone.maps = app
        phone.archive = app.copy(signers = setOf("b"))
        val flow = process()
        runner.state.value = PatchState.Done(output()); advanceUntilIdle()
        assertEquals(InstallConflict.SIGNATURE, flow.state.value.conflict)
        phone.maps = null
        flow.refresh(); advanceUntilIdle()
        assertNull(flow.state.value.conflict)
    }

    @Test fun `only a changed app counts as installed`() = runTest {
        phone.maps = app
        val flow = process()
        flow.installStarting()
        flow.installReturned(-7); advanceUntilIdle()
        assertEquals(InstallStep.NotInstalled(-7), flow.state.value.install)
        assertEquals(InstallSource("a", "b"), flow.state.value.source)
        // Android's installer may finish after it answered.
        phone.maps = app.copy(lastUpdateTime = 200)
        flow.refresh(); advanceUntilIdle()
        assertEquals(InstallStep.Installed, flow.state.value.install)
        assertEquals(true, flow.state.value.sourceIgnored)
        // Patching again does not change what this phone's installer did.
        runner.state.value = PatchState.Done(File(context.filesDir, "again.apk"))
        advanceUntilIdle()
        assertEquals(true, flow.state.value.sourceIgnored)
        phone.source = InstallSource("com.google.android.packageinstaller", "com.android.vending")
        flow.refresh(); advanceUntilIdle()
        assertEquals(false, flow.state.value.sourceIgnored)
    }

    @Test fun `an install that ends while the app is dead is noticed`() = runTest {
        val first = Job()
        process(first).installStarting()
        first.cancel()
        assertEquals(InstallStep.Waiting, process().state.value.install)
        phone.maps = app
        assertEquals(InstallStep.Installed, process().state.value.install)
        assertEquals(InstallStep.Installed, process().state.value.install)
    }
}
