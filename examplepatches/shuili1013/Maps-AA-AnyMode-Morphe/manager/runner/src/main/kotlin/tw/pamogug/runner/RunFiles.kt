package tw.pamogug.runner

import android.content.Context
import java.io.File
import java.io.RandomAccessFile
import java.nio.channels.FileLock

/** Where runs keep their files, and what the app and the patch process know about the run in common. */
internal class RunFiles(files: File, noBackup: File) {
    constructor(context: Context) : this(context.filesDir, context.noBackupFilesDir)

    private val root = noBackup.resolve("patcher")
    val keys = noBackup.resolve("signing")
    val bundles = root.resolve("bundle")
    val work = root.resolve("work")
    /** In a directory of its own, for a FileProvider to share. */
    val output = files.resolve("patched/maps-patched.apk")
    private val logs = files.resolve("logs")
    private val record = root.resolve("run")
    private val lockFile = root.resolve("lock")

    fun newLog(): File {
        logs.mkdirs()
        val old = logs.listFiles().orEmpty().sortedByDescending { it.name }
        old.drop(KEPT_LOGS - 1).forEach(File::delete)
        val stamp = java.text.SimpleDateFormat("yyyyMMdd-HHmmss", java.util.Locale.ROOT).format(java.util.Date())
        return logs.resolve("patch-$stamp.log")
    }

    val latestLog: File get() = logs.listFiles().orEmpty().maxByOrNull { it.name } ?: logs.resolve("patch.log")

    fun read(): RunRecord? = runCatching { record.readProperties()?.let(RunRecord::of) }.getOrNull()
    fun write(run: RunRecord) = record.replaceWith(run.toMap())
    fun forget() { record.delete() }

    /**
     * Held by the patch process for as long as it lives; the kernel lets go of it however the process
     * ends. Null if another process holds it.
     */
    fun tryLock(): FileLock? {
        root.mkdirs()
        val file = RandomAccessFile(lockFile, "rw")
        return file.channel.tryLock() ?: null.also { file.close() }
    }

    /** Whether a patch process is alive. */
    fun isRunning(): Boolean = tryLock()?.let { it.channel().close(); false } ?: true

    /** Deletes what a run that did not finish left. Only without a patch process. */
    fun cleanUp() {
        work.deleteRecursively()
        if (read()?.status != RunRecord.Status.DONE) output.delete()
        output.resolveSibling("${output.name}.part").delete()
    }

    private companion object {
        const val KEPT_LOGS = 5
    }
}

/** What is known about a run on disk, so that either process can end without the other missing the result. */
internal data class RunRecord(
    val id: String,
    val status: Status,
    val pid: Int = 0,
    val failure: PatchFailure? = null,
    val detail: List<String> = emptyList(),
) {
    enum class Status { RUNNING, DONE, FAILED, CANCELLED }

    fun toMap() = buildMap {
        put("id", id)
        put("status", status.name)
        put("pid", pid.toString())
        failure?.let { put("failure", it.name) }
        detail.forEachIndexed { index, text -> put("detail.$index", text) }
    }

    companion object {
        fun of(map: Map<String, String>) = RunRecord(
            id = map.getValue("id"),
            status = Status.valueOf(map.getValue("status")),
            pid = map["pid"]?.toInt() ?: 0,
            failure = map["failure"]?.let(PatchFailure::valueOf),
            detail = generateSequence(0) { it + 1 }.map { map["detail.$it"] }.takeWhile { it != null }.map { it!! }.toList(),
        )
    }
}
