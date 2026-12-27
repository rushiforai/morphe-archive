package com.turboready.data

import android.content.Context
import android.os.Build
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File
import java.io.OutputStream
import java.io.Writer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Diagnostický log: surová komunikácia s adaptérom + udalosti. Pamäť (1000 r.) + súbor (2 MB, rotácia). */
object DiagLog {
    private const val MAX_MEM = 1000
    private const val MAX_FILE = 2_000_000L
    private val mem = ArrayDeque<String>()
    private var file: File? = null
    private var writer: Writer? = null
    private val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)
    private val _version = MutableStateFlow(0L)
    val version: StateFlow<Long> = _version

    @Synchronized
    fun init(ctx: Context) {
        if (file != null) return
        file = File(ctx.filesDir, "diag.log")
        openWriter()
        add("APP    TurboReady start, Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}), ${Build.MANUFACTURER} ${Build.MODEL}")
    }

    private fun openWriter() {
        writer = file?.let { f -> runCatching { f.appendingWriter() }.getOrNull() }
    }

    private fun File.appendingWriter(): Writer = java.io.FileOutputStream(this, true).bufferedWriter(Charsets.UTF_8)

    fun visible(s: String) = s.replace("\r", "\\r").replace("\n", "\\n")

    fun i(tag: String, msg: String) = add("${tag.padEnd(6)} $msg")

    fun raw(cmd: String, resp: String, ms: Long) =
        add("RAW    ${cmd.trim().ifEmpty { "<CR>" }} → ${visible(resp)}  [${ms} ms]")

    @Synchronized
    private fun add(text: String) {
        val line = fmt.format(Date()) + "  " + text
        mem.addLast(line)
        while (mem.size > MAX_MEM) mem.removeFirst()
        writer?.let {
            runCatching { it.write(line); it.write("\n"); it.flush() }
        }
        rotateIfNeeded()
        _version.value = _version.value + 1
    }

    private fun rotateIfNeeded() {
        val f = file ?: return
        if (f.length() < MAX_FILE) return
        runCatching { writer?.close() }
        val old = File(f.parentFile, "diag.old.log")
        old.delete()
        f.renameTo(old)
        openWriter()
    }

    @Synchronized
    fun lines(): List<String> = mem.toList()

    @Synchronized
    fun exportTo(out: OutputStream, header: String) {
        runCatching { writer?.flush() }
        val w = out.bufferedWriter(Charsets.UTF_8)
        w.write(header)
        w.write("\n\n")
        val f = file
        if (f != null) {
            listOf(File(f.parentFile, "diag.old.log"), f).filter { it.exists() }.forEach { w.write(it.readText()) }
        }
        w.flush()
    }

    @Synchronized
    fun clear() {
        mem.clear()
        runCatching { writer?.close() }
        file?.let { File(it.parentFile, "diag.old.log").delete(); it.delete() }
        openWriter()
        _version.value = _version.value + 1
    }
}
