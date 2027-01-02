package tw.pamogug.manager.flow

import android.content.ContentResolver
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.edit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tw.pamogug.core.ApkInfo
import tw.pamogug.core.Packages
import tw.pamogug.core.PatchState
import tw.pamogug.core.SupportedMaps
import tw.pamogug.manager.install.AppRecord
import tw.pamogug.manager.install.InstallConflict
import tw.pamogug.manager.install.InstallSource
import tw.pamogug.manager.install.Phone
import tw.pamogug.manager.install.conflictOf
import tw.pamogug.runner.InputProblem
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

/** A file the user picked, wherever it lives. */
class PickedFile(val name: String, val size: Long?, val open: () -> InputStream)

/**
 * The file another app asks to have opened, or null. The intent can come from any app, so nothing this app alone
 * could read is taken: no paths, and nothing of its own providers.
 */
fun Intent.fileToOpen(ownPackage: String): Uri? = data?.takeIf {
    action == Intent.ACTION_VIEW && flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY == 0 &&
        // An authority can name a user before an @, which getHost leaves out as well.
        it.scheme == ContentResolver.SCHEME_CONTENT && it.host?.startsWith(ownPackage) == false
}

fun ContentResolver.pickedFile(uri: Uri): PickedFile {
    var name = uri.lastPathSegment.orEmpty()
    var size: Long? = null
    query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use {
        if (it.moveToFirst()) {
            if (!it.isNull(0)) name = it.getString(0)
            if (!it.isNull(1)) size = it.getLong(1)
        }
    }
    return PickedFile(name, size) { requireNotNull(openInputStream(uri)) { "Provider returned no data" } }
}

sealed interface InputState {
    data object None : InputState
    data class Copying(val name: String, val copied: Long, val total: Long?) : InputState
    data class Inspecting(val name: String) : InputState
    data class Ready(val name: String, val info: ApkInfo, val problem: InputProblem?) : InputState
    data class Unreadable(val name: String, val message: String) : InputState
}

enum class PickError { NO_SPACE, UNREADABLE }

enum class OpenResult { CHOSEN, BUSY, NOT_ARCHIVE, UNREADABLE }

sealed interface InstallStep {
    data object None : InstallStep
    /** Handed to Android; nothing has changed yet. */
    data object Waiting : InstallStep
    /** [code] is Android's own, null when the user cancelled or it gave none. */
    data class NotInstalled(val code: Int?) : InstallStep
    /** A new version went in; the car has to be connected again. */
    data object Installed : InstallStep
}

enum class SaveStep { RUNNING, DONE, FAILED }

data class FlowState(
    /** The Maps builds the bundled patches were written for; empty until read, or if that failed. */
    val supported: List<SupportedMaps> = emptyList(),
    /** The patches in this app cannot be read, so nothing can be patched. */
    val bundleDamaged: Boolean = false,
    /** The names of the patches a run applies; empty until read. */
    val patches: List<String> = emptyList(),
    /** A run was asked for and is not heard of yet. */
    val starting: Boolean = false,
    val input: InputState = InputState.None,
    val pickError: PickError? = null,
    /** A finished APK that can be installed. */
    val output: File? = null,
    /** Saving a copy of [output] outside this app. */
    val save: SaveStep? = null,
    val conflict: InstallConflict? = null,
    val installed: AppRecord? = null,
    val source: InstallSource? = null,
    /** The Maps now on the phone was installed by this app. */
    val installedByApp: Boolean = false,
    val install: InstallStep = InstallStep.None,
    /** What a Maps patched now would be marked with; null until read, or if that failed. */
    val revision: String? = null,
) {
    /** The Maps on the phone was patched with other patches than those in this app, as after an update of the app. */
    val outdated: Boolean get() = installed != null && revision != null && installed.patches != revision

    /** Whether the chosen file can be patched. */
    val patchable: Boolean get() = input is InputState.Ready && input.problem == null && !bundleDamaged

    /**
     * This app installed Maps and Android Auto's rule still fails: the phone's installer ignored the
     * requested source, as it would the next time.
     */
    val sourceIgnored: Boolean get() = installedByApp && source?.acceptedByAndroidAuto == false
}

/**
 * Pick, patch, install, verify. It lives as long as the process, so rotation does not touch it, and
 * keeps on disk what a new process needs: the chosen file, the finished APK and an unfinished install.
 * Call it on the main thread.
 */
class PatchFlow(
    private val inputDir: File,
    private val saved: SharedPreferences,
    private val tools: PatchTools,
    private val phone: Phone,
    private val scope: CoroutineScope,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) {
    private val current = MutableStateFlow(FlowState(output = saved.getString(OUTPUT, null)?.let(::File)?.takeIf { it.isFile }))
    val state: StateFlow<FlowState> = current.asStateFlow()
    private val runner = tools.runner
    val run: StateFlow<PatchState> = runner.state
    val log: File get() = runner.log
    /** The log of the run before the one asked for last; the runner still names it for a moment. */
    @Volatile private var oldLog: File? = null
    private var loading: Job? = null
    private val builds = scope.async {
        val found = withContext(io) { runCatching(tools::supported) }
        val names = withContext(io) { runCatching { chosenOf(runner.patches()) }.getOrDefault(emptySet()) }
        // The runner applies them in this order.
        val sorted = names.sortedWith(compareBy({ it == MICROG_PATCH }, { it }))
        val revision = withContext(io) { runCatching(tools::revision).getOrNull() }
        current.update { it.copy(revision = revision, supported = found.getOrDefault(emptyList()), bundleDamaged = found.isFailure, patches = sorted) }
        found.getOrDefault(emptyList())
    }

    init {
        if (saved.contains(BASELINE)) current.update { it.copy(install = InstallStep.Waiting) }
        else if (saved.getBoolean(RECONNECT, false)) current.update { it.copy(install = InstallStep.Installed) }
        loading = scope.launch { inspectKept() }
        scope.launch {
            runner.state.collect { run ->
                if (run != PatchState.Idle) current.update { it.copy(starting = false) }
                when (run) {
                    is PatchState.Running -> setOutput(null)
                    is PatchState.Done -> if (run.apk.isFile) setOutput(run.apk)
                    else -> {}
                }
                refresh()
            }
        }
    }

    /** Copies [file] into private storage. The previous choice is kept until the copy is complete. */
    fun pick(file: PickedFile) {
        if (run.value is PatchState.Running) return
        loading?.cancel()
        loading = scope.launch {
            current.update { it.copy(input = InputState.Copying(file.name, 0, file.size), pickError = null) }
            val error = withContext(io) { copy(file) }
            if (error == null) saved.edit(commit = true) { putString(NAME, file.name) }
            inspectKept()
            current.update { it.copy(pickError = error) }
        }
    }

    /**
     * Chooses a file another app handed over. Such apps offer this one for any file of unknown type, so one that
     * is no archive by its name is left alone, and with it the present choice.
     */
    suspend fun open(file: () -> PickedFile): OpenResult {
        if (run.value is PatchState.Running || state.value.starting) return OpenResult.BUSY
        // Asks the other app, which may be slow or refuse.
        val picked = withContext(io) { runCatching(file).getOrNull() } ?: return OpenResult.UNREADABLE
        if (picked.name.substringAfterLast('.', "").lowercase() !in EXTENSIONS) return OpenResult.NOT_ARCHIVE
        pick(picked)
        return OpenResult.CHOSEN
    }

    fun patch() {
        if (!state.value.patchable) return
        val input = kept() ?: return
        saved.edit { remove(BASELINE).remove(RECONNECT) }
        current.update { it.copy(install = InstallStep.None, starting = true) }
        scope.launch {
            // Named one by one: left to itself the runner would leave out the microG patch.
            val patches = withContext(io) { runCatching { chosenOf(runner.patches()) } }
            oldLog = withContext(io) { runner.log }
            patches.onSuccess { runner.start(input, it) }.onFailure { current.update { it.copy(bundleDamaged = true) } }
            // The runner has answered by its state, also if it refused.
            current.update { it.copy(starting = false) }
        }
    }

    /** What the log of the present or last run tells, and the present in its time. Reads a file. */
    fun timeline(): Pair<RunTimeline, Double> {
        val log = runner.log
        if (log == oldLog || !log.isFile) return RunTimeline() to 0.0
        val timeline = runCatching { log.useLines { RunTimeline.of(it) } }.getOrDefault(RunTimeline())
        return timeline to timeline.last + (System.currentTimeMillis() - log.lastModified()).coerceAtLeast(0) / 1000.0
    }

    fun cancel() = runner.cancel()

    /** Copies the finished APK to a place of the user's choice: to go back to it later, or for another installer. */
    fun save(open: () -> OutputStream?) {
        val apk = state.value.output ?: return
        if (state.value.save == SaveStep.RUNNING) return
        current.update { it.copy(save = SaveStep.RUNNING) }
        scope.launch {
            val saved = withContext(io) {
                runCatching {
                    val to = open() ?: throw IOException("no output")
                    to.use { apk.inputStream().use { from -> from.copyTo(it) } }
                }
            }
            // A new run may have replaced the APK meanwhile; then this result is about nothing on screen.
            current.update { if (it.output == apk) it.copy(save = if (saved.isSuccess) SaveStep.DONE else SaveStep.FAILED) else it }
        }
    }

    /** To be called just before Android's installer opens. */
    fun installStarting() {
        saved.edit(commit = true) {
            putLong(BASELINE, phone.installed(Packages.PATCHED_MAPS)?.lastUpdateTime ?: 0).remove(RECONNECT)
        }
        current.update { it.copy(install = InstallStep.Waiting) }
    }

    /** Android's installer closed. What it says only explains a failure; success is read from the phone. */
    fun installReturned(code: Int?) {
        scope.launch {
            look()
            if (state.value.install == InstallStep.Waiting) current.update { it.copy(install = InstallStep.NotInstalled(code)) }
        }
    }

    /** Looks at the phone again, after the user may have changed something outside the app. */
    fun refresh() { scope.launch { look() } }

    private suspend fun look() {
        val output = state.value.output
        val (installed, source, conflict) = withContext(io) {
            val installed = phone.installed(Packages.PATCHED_MAPS)
            Triple(
                installed,
                installed?.let { phone.installSource(it.packageName) },
                output?.let(phone::archive)?.let { apk -> conflictOf(phone.installed(apk.packageName), apk) },
            )
        }
        current.update { it.copy(installed = installed, source = source, conflict = if (it.output == output) conflict else it.conflict) }
        // The baseline stays after a cancelled install, in case Android's installer finishes later after all.
        if (saved.contains(BASELINE) && installed != null && installed.lastUpdateTime > saved.getLong(BASELINE, 0)) {
            saved.edit(commit = true) { remove(BASELINE).putBoolean(RECONNECT, true).putLong(OURS, installed.lastUpdateTime) }
            current.update { it.copy(install = InstallStep.Installed) }
        }
        val ours = installed != null && installed.lastUpdateTime == saved.getLong(OURS, -1)
        current.update { it.copy(installedByApp = ours) }
    }

    private fun setOutput(apk: File?) {
        if (apk == state.value.output) return
        saved.edit { if (apk == null) remove(OUTPUT) else putString(OUTPUT, apk.path) }
        current.update { it.copy(output = apk, conflict = null, save = null) }
    }

    private fun kept(): File? = inputDir.listFiles()?.firstOrNull { it.nameWithoutExtension == KEPT }

    private suspend fun inspectKept() {
        val file = kept() ?: return current.update { it.copy(input = InputState.None) }
        val name = saved.getString(NAME, null) ?: file.name
        current.update { it.copy(input = InputState.Inspecting(name)) }
        val supported = builds.await()
        val input = withContext(io) {
            try {
                val info = runner.inspect(file)
                InputState.Ready(name, info, tools.problemOf(file, info, supported))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                InputState.Unreadable(name, e.message ?: e.javaClass.simpleName)
            }
        }
        current.update { it.copy(input = input) }
    }

    private suspend fun copy(file: PickedFile): PickError? {
        inputDir.mkdirs()
        val part = File(inputDir, "incoming.part")
        try {
            if (file.size != null && file.size > inputDir.usableSpace) return PickError.NO_SPACE
            file.open().use { from ->
                part.outputStream().use { to ->
                    val buffer = ByteArray(1 shl 18)
                    var copied = 0L
                    while (true) {
                        val n = from.read(buffer)
                        if (n < 0) break
                        kotlin.coroutines.coroutineContext.ensureActive()
                        to.write(buffer, 0, n)
                        copied += n
                        current.update { it.copy(input = InputState.Copying(file.name, copied, file.size)) }
                    }
                }
            }
            val extension = file.name.substringAfterLast('.', "").lowercase().takeIf { it in EXTENSIONS } ?: "apkm"
            inputDir.listFiles()?.filter { it != part }?.forEach { it.delete() }
            return if (part.renameTo(File(inputDir, "$KEPT.$extension"))) null else PickError.UNREADABLE
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return if (inputDir.usableSpace < 1 shl 20) PickError.NO_SPACE else PickError.UNREADABLE
        } finally {
            part.delete()
        }
    }

    private companion object {
        const val KEPT = "maps"
        val EXTENSIONS = setOf("apkm", "apks", "xapk", "apk")
        const val NAME = "input_name"
        const val OUTPUT = "output"
        const val BASELINE = "install_baseline"
        const val RECONNECT = "reconnect"
        /** Update time of the Maps this app installed last. */
        const val OURS = "own_install"
    }
}
