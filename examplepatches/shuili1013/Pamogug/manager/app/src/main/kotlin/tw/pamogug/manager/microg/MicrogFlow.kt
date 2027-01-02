package tw.pamogug.manager.microg

import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tw.pamogug.manager.install.Phone
import tw.pamogug.manager.install.sha256
import java.io.File

/** What is wrong with [file] as a download of [release], or null. */
fun problemOf(file: File, release: Release, phone: Phone): Problem? {
    if (file.length() != release.size || sha256(file) != release.sha256) return Problem.CORRUPT
    val app = phone.archive(file) ?: return Problem.WRONG_APP
    val expected = app.packageName == release.packageName && app.versionCode == release.versionCode && app.signers == setOf(release.signer)
    return if (expected) null else Problem.WRONG_APP
}

sealed interface MicrogStep {
    /** [arrived] bytes of an earlier attempt are still there. */
    data class Idle(val arrived: Long = 0) : MicrogStep
    data class Downloading(val arrived: Long) : MicrogStep
    data object Verifying : MicrogStep
    /** [apk] passed every check. */
    data class Ready(val apk: File) : MicrogStep
    data class Failed(val problem: Problem, val arrived: Long = 0) : MicrogStep
}

/** @param present Null until the phone has been asked. */
data class MicrogState(
    val present: Microg? = null,
    val step: MicrogStep = MicrogStep.Idle(),
    /** [MicrogStep.Ready] was just reached and Android's installer should open. */
    val installNow: Boolean = false,
    /** It has just been installed: time to sign in. */
    val justInstalled: Boolean = false,
)

/** Downloads, checks and hands over the pinned MicroG. Lives as long as the process; call it on the main thread. */
class MicrogFlow(
    private val dir: File,
    private val saved: SharedPreferences,
    private val phone: Phone,
    private val scope: CoroutineScope,
    private val release: Release = MICROG,
    private val io: CoroutineDispatcher = Dispatchers.IO,
    private val downloader: (File) -> Downloader = { Downloader(release, it) },
) {
    private val part = File(dir, "${release.versionCode}.part")
    private val apk = File(dir, "${release.versionCode}.apk")
    private val current = MutableStateFlow(MicrogState(step = MicrogStep.Idle(arrived())))
    val state: StateFlow<MicrogState> = current.asStateFlow()
    private var job: Job? = null
    private var active: Downloader? = null

    private fun arrived() = if (apk.isFile) apk.length() else part.length()

    /** Downloads what is missing, checks the file and asks for its installation. */
    fun start() {
        if (job?.isActive == true) return
        job = scope.launch {
            look()
            if (current.value.present?.installable != true) return@launch
            val step = withContext(io) { fetch() }
            current.update { it.copy(step = step, installNow = step is MicrogStep.Ready) }
        }
    }

    private suspend fun fetch(): MicrogStep = try {
        dir.mkdirs()
        dir.listFiles()?.filter { it != part && it != apk }?.forEach { it.delete() }
        if (!apk.isFile) {
            // Once for the file and once for Android's copy while it installs.
            if (dir.usableSpace < 2 * release.size - part.length()) throw DownloadException(Problem.NO_SPACE)
            // Connecting can take a while, so an earlier failure should not stay on the screen.
            current.update { it.copy(step = MicrogStep.Downloading(part.length())) }
            val from = downloader(part).also { active = it }
            from.run { arrived -> current.update { it.copy(step = MicrogStep.Downloading(arrived)) } }
        }
        current.update { it.copy(step = MicrogStep.Verifying) }
        val file = if (apk.isFile) apk else part
        problemOf(file, release, phone)?.let { throw DownloadException(it) }
        if (file == part && !part.renameTo(apk)) throw DownloadException(Problem.NO_SPACE)
        MicrogStep.Ready(apk)
    } catch (e: DownloadException) {
        if (e.problem != Problem.CONNECTION && e.problem != Problem.NO_SPACE) delete()
        MicrogStep.Failed(e.problem, arrived())
    }

    /** Stops and throws away what has arrived. */
    fun cancel() {
        val running = job ?: return
        scope.launch {
            // First the job, or it would take the closed connection for a broken one and try again.
            running.cancel()
            withContext(io) { active?.close() }
            running.join()
            withContext(io) { delete() }
            current.update { it.copy(step = MicrogStep.Idle(), installNow = false) }
        }
    }

    /** To be called just before Android's installer opens. */
    fun installStarting() {
        saved.edit(commit = true) { putBoolean(INSTALLING, true) }
        current.update { it.copy(installNow = false) }
    }

    /** The installation was not started after all. */
    fun installPostponed() = current.update { it.copy(installNow = false) }

    fun signInSeen() = current.update { it.copy(justInstalled = false) }

    fun refresh() { scope.launch { look() } }

    private suspend fun look() {
        val present = withContext(io) { microgOf(phone.installed(MICROG_7), phone.installed(release.packageName), release) }
        val done = (present is Microg.Current || present is Microg.Both) && job?.isActive != true
        val fresh = done && saved.getBoolean(INSTALLING, false)
        if (done) {
            withContext(io) { delete() }
            saved.edit { remove(INSTALLING) }
        }
        current.update {
            it.copy(present = present, step = if (done) MicrogStep.Idle() else it.step, justInstalled = it.justInstalled || fresh)
        }
    }

    private fun delete() {
        part.delete()
        apk.delete()
    }

    private companion object {
        const val INSTALLING = "microg_installing"
    }
}
