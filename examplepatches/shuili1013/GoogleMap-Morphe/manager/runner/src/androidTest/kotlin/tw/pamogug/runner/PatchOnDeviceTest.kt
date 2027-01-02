package tw.pamogug.runner

import android.app.ActivityManager
import android.content.pm.PackageManager
import android.os.Process
import android.os.SystemClock
import android.util.Base64
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import tw.pamogug.core.Packages
import tw.pamogug.core.PatchState
import tw.pamogug.core.PatchStep
import tw.pamogug.engine.KeyException
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Patches a real Maps on a device. Needs the bundle in the test APK (-PtestAssets=<directory with
 * patches.mpp>) and the Maps it was written for at the path of the argument `maps`.
 */
@RunWith(AndroidJUnit4::class)
class PatchOnDeviceTest {
    private val arguments = InstrumentationRegistry.getArguments()
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val maps = File(arguments.getString("maps") ?: "/data/local/tmp/maps.apkm")
    private val files = RunFiles(context)
    private lateinit var runner: AndroidPatchRunner

    @Before fun setUp() { runner = AndroidPatchRunner(context) }

    @After fun tearDown() {
        runner.cancel()
        runCatching { runner.end(30) }
        files.output.delete()
    }

    @Test fun patchesMaps() {
        val steps = LinkedHashSet<PatchStep>()
        val started = SystemClock.elapsedRealtime()
        runner.ballast = arguments.getString("ballast")?.toInt() ?: 0
        runner.start(maps, arguments.getString("patches")?.split(';')?.toSet())
        val watcher = Thread {
            runBlocking { runner.state.first { state -> (state as? PatchState.Running)?.let { steps += it.step }; state !is PatchState.Running } }
        }.apply { start() }
        val result = runner.end(300)
        watcher.join()
        runner.log.readLines().forEach { Log.i(TAG, it) }
        Log.i(TAG, "Took ${SystemClock.elapsedRealtime() - started} ms: $result, $steps")

        val apk = assertIs<PatchState.Done>(result).apk
        assertTrue(PatchStep.MERGING in steps && PatchStep.PATCHING in steps && PatchStep.WRITING in steps, "$steps")
        val info = runner.inspect(apk)
        assertEquals(listOf(assertNotNull(KeyBackup(context).info()).sha256), info.signerSha256)
        assertFalse(info.split)
        val patched = assertNotNull(context.packageManager.getPackageArchiveInfo(apk.path, PackageManager.GET_META_DATA))
        assertEquals(runner.revision(), patched.applicationInfo?.metaData?.getString(Packages.PATCHES_MARK))
        assertFalse(files.work.exists())
        val password = assertNotNull(KeyStorage(files.keys).current()).password
        assertFalse(password in runner.log.readText())
        // For adb to pull and install.
        context.getExternalFilesDir(null)?.let { apk.copyTo(it.resolve("patched.apk"), overwrite = true) }
        // A new instance, as after the app was gone, finds the result.
        assertEquals(result, AndroidPatchRunner(context).let { new -> runBlocking { withTimeout(10_000) { new.state.first { it != PatchState.Idle } } } })
    }

    @Test fun cancelLeavesNothing() {
        runner.start(maps)
        runner.reach(PatchStep.PATCHING)
        val asked = SystemClock.elapsedRealtime()
        runner.cancel()
        assertEquals(PatchState.Idle, runner.end(20))
        Log.i(TAG, "Cancelled in ${SystemClock.elapsedRealtime() - asked} ms")
        assertNoRemains()
        assertNull(patcher())
    }

    @Test fun cancelRightAfterTheStart() {
        runner.start(maps)
        runner.cancel()
        assertEquals(PatchState.Idle, runner.end(40))
        assertNoRemains()
    }

    @Test fun startsAgainAfterACancel() {
        runner.start(maps)
        runner.reach(PatchStep.MERGING)
        runner.cancel()
        assertEquals(PatchState.Idle, runner.end(20))
        runner.start(maps)
        runner.reach(PatchStep.MERGING)
    }

    @Test fun reportsAKilledProcess() {
        runner.start(maps)
        runner.reach(PatchStep.PATCHING)
        Process.killProcess(assertNotNull(patcher()))
        val result = assertIs<PatchState.Failed>(runner.end(30))
        Log.i(TAG, "Killed: $result ${runner.failure}")
        assertTrue(runner.failure == PatchFailure.KILLED || runner.failure == PatchFailure.LOW_MEMORY, "${runner.failure}")
        assertNoRemains()
    }

    @Test fun reportsAFullHeap() {
        val heap = context.getSystemService(ActivityManager::class.java).largeMemoryClass
        runner.ballast = heap - 90
        runner.start(maps)
        val result = assertIs<PatchState.Failed>(runner.end(300))
        Log.i(TAG, "Heap full: $result")
        runner.log.readLines().take(60).forEach { Log.i(TAG, it) }
        assertEquals(PatchFailure.HEAP_FULL, runner.failure)
        assertTrue(result.outOfMemory)
        assertNoRemains()
    }

    @Test fun aSecondInstanceJoinsTheRun() {
        runner.start(maps)
        runner.reach(PatchStep.MERGING)
        val second = AndroidPatchRunner(context)
        second.reach(PatchStep.PATCHING)
        val pid = patcher()
        second.start(maps)
        assertEquals(pid, patcher())
        second.cancel()
        assertEquals(PatchState.Idle, second.end(20))
        assertEquals(PatchState.Idle, runner.end(20))
    }

    @Test fun refusesWrongFiles() {
        val garbage = file("garbage.apkm").apply { writeBytes(ByteArray(100_000) { it.toByte() }) }
        assertRefused(garbage, PatchFailure.UNREADABLE, InputProblem.Unreadable)
        assertRefused(file("missing.apkm"), PatchFailure.UNREADABLE, InputProblem.Unreadable)
        assertRefused(File(context.applicationInfo.sourceDir), PatchFailure.NOT_MAPS, InputProblem.NotMaps(context.packageName))

        val base = file("base.apk")
        ZipFile(maps).use { zip -> zip.getInputStream(zip.getEntry("base.apk")).use { from -> base.outputStream().use(from::copyTo) } }
        assertRefused(base, PatchFailure.MISSING_PARTS, InputProblem.MissingParts(android.os.Build.SUPPORTED_64_BIT_ABIS.first()))

        // One byte inside a signed entry.
        val changed = file("changed.apk")
        base.copyTo(changed, overwrite = true)
        java.io.RandomAccessFile(changed, "rw").use { it.seek(it.length() / 2); val old = it.read(); it.seek(it.length() / 2); it.write(old xor 1) }
        assertRefused(changed, PatchFailure.NOT_GOOGLE_SIGNED, InputProblem.NotGoogleSigned)

        val truncated = file("truncated.apkm")
        maps.inputStream().use { from -> truncated.outputStream().use { to -> to.write(ByteArray(30_000_000).also { java.io.DataInputStream(from).readFully(it) }) } }
        assertRefused(truncated, PatchFailure.UNREADABLE, InputProblem.Unreadable)
        listOf(garbage, base, changed, truncated).forEach(File::delete)
    }

    @Test fun refusesAnotherVersion() {
        val other = File(arguments.getString("otherMaps") ?: return)
        assertIs<InputProblem.WrongVersion>(runner.problemOf(other))
        runner.start(other)
        val failed = assertIs<PatchState.Failed>(runner.end(60))
        Log.i(TAG, "Other version: ${failed.message}")
        assertEquals(PatchFailure.WRONG_VERSION, runner.failure)
    }

    @Test fun keysWorkOnAndroid() {
        val dir = context.cacheDir.resolve("keys").apply { deleteRecursively() }
        val backup = KeyBackup(KeyStorage(dir))
        KeyStorage(dir).ensure()
        val mine = assertNotNull(backup.info())
        val copy = ByteArrayOutputStream().also { backup.export(it, "密碼".toCharArray()) }.toByteArray()

        // Made by keytool of JDK 25, with AES where Android's own Bouncy Castle knows 3DES.
        val keytool = Base64.decode(KEYTOOL_P12, Base64.DEFAULT)
        assertEquals(KeyException.Reason.WRONG_PASSWORD, assertFailsWith<KeyException> { backup.import(keytool.inputStream(), "x".toCharArray()) }.reason)
        assertEquals(mine, backup.info())
        assertFalse(mine.sha256 == backup.import(keytool.inputStream(), "test-pass".toCharArray()).sha256)
        assertEquals(mine, backup.import(copy.inputStream(), "密碼".toCharArray()))
        dir.deleteRecursively()
    }

    private fun assertRefused(input: File, failure: PatchFailure, problem: InputProblem) {
        assertEquals(problem, runner.problemOf(input))
        runner.start(input)
        val failed = assertIs<PatchState.Failed>(runner.end(60))
        Log.i(TAG, "Refused ${input.name}: ${failed.message}")
        assertEquals(failure, runner.failure)
        assertFalse(failed.outOfMemory)
        assertNoRemains()
    }

    private fun assertNoRemains() {
        assertFalse(files.output.exists() || files.work.exists() || files.output.resolveSibling("maps-patched.apk.part").exists())
    }

    private fun file(name: String) = context.cacheDir.resolve(name)

    private fun patcher(): Int? = context.getSystemService(ActivityManager::class.java).runningAppProcesses.orEmpty()
        .firstOrNull { it.processName.endsWith(":patcher") }?.pid

    private fun AndroidPatchRunner.end(seconds: Long): PatchState =
        runBlocking { withTimeout(seconds * 1000) { state.first { it !is PatchState.Running } } }

    private fun AndroidPatchRunner.reach(step: PatchStep) = runBlocking {
        withTimeout(120_000) {
            val state = state.first { it is PatchState.Running && it.step >= step || it is PatchState.Failed || it is PatchState.Done }
            assertIs<PatchState.Running>(state)
        }
    }

    private companion object {
        const val TAG = "PatchOnDevice"
        const val KEYTOOL_P12 = 
            "MIID3gIBAzCCA4gGCSqGSIb3DQEHAaCCA3kEggN1MIIDcTCCASgGCSqGSIb3DQEHAaCCARkEggEVMIIBETCCAQ0GCyqGSIb3DQEMCgECoIG9MI" +
                "G6MGYGCSqGSIb3DQEFDTBZMDgGCSqGSIb3DQEFDDArBBQqweXEepbidu4MuVSPHfOQE4j7lQICJxACASAwDAYIKoZIhvcNAgkFADAdBglghkgB" +
                "ZQMEASoEEGWy3iqSdwMWtIa0fzjBp9AEUInJrOI2N66nHFHWLLDqMwapDw+Xg5sze/zsByZ/fgD7HokHsA8n36EZNAVAt6ySJmA/+323rb0swh" +
                "R2M6UDL1cXTAfTlTcAgz2wPzw3ZK3HMT4wGQYJKoZIhvcNAQkUMQweCgBtAHkAawBlAHkwIQYJKoZIhvcNAQkVMRQEElRpbWUgMTc5ODE4NTQz" +
                "MDYxNzCCAkEGCSqGSIb3DQEHBqCCAjIwggIuAgEAMIICJwYJKoZIhvcNAQcBMGYGCSqGSIb3DQEFDTBZMDgGCSqGSIb3DQEFDDArBBS06iv8IQ" +
                "IRLRdcYKfPpbmeEjmcTgICJxACASAwDAYIKoZIhvcNAgkFADAdBglghkgBZQMEASoEEIzoFzfg24ffzirSHkzd9WaAggGwqwN/9fD5zgad/YxG" +
                "ZtWzFqfhJchXkZy95itsR6rCjdXv6EZxvJiLsNUHQ8jIKDXezK9vhEFHZYYODXrgRpp2P9Y47fHHPUqswhuhAnAh27h/XTYR3oR6hSPH5PihEP" +
                "0VJeEuTSY6KUlV8G+hLYsaXm5bjCh0YufUaZUF1qm93cCPpJnqpkj6msU0gIRM/ky7TIsmv3iCy1KUwVkNZlamm5djTu0BHn8Vo4Tuam9TY9K/" +
                "qB/nN/7O8QW5NyCGoE1NR6Hm6JNmVipZjeGLACB+och7t37ciPPzc+PbdO9KIt+mUurZ9zd0jO797VlSw7lpjP/Dk0IZvDkuMtMEF+YN5jq3qL" +
                "XRkfUyGxuWpoeO/KMA6afr1vOV0LmG5h1QXcpo5illX9N0+rkDzuY9QYiH61U+vWSE3Svb3LyjqMOGzMW7I+IHIbAuss5jKJDVtZVdEJZwJWz6" +
                "NraD0VvJyvJIn7mVlU7yjRjmdWd/bLsJuHaCBWaQpr5YuBhiRzvQCfJ4No4L5xOO6UcFz72z6E5YbvN6J7Uzv2B6YlQhVO1WX9Q0UDPUzQMyLC" +
                "zw3nSFYbhLME0wMTANBglghkgBZQMEAgEFAAQgnFYEjgPfx2rb92EUbds7W+RuR7BsfrGRNRwkcFjWrdMEFF5evwcqDjAFXGx0u2MMI1CPUR76" +
                "AgInEA=="
    }
}
