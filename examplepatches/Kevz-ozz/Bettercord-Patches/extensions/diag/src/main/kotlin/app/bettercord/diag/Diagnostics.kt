@file:Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN", "DEPRECATION")

package app.bettercord.diag

import android.app.Activity
import android.app.ActivityManager
import android.app.ActivityOptions
import android.app.AlarmManager
import android.app.Application
import android.app.ApplicationExitInfo
import android.app.Dialog
import android.app.PendingIntent
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Debug
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.StatFs
import android.provider.MediaStore
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.facebook.react.bridge.Promise
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.BufferedReader
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.io.InputStreamReader
import java.io.PrintWriter
import java.io.StringWriter
import java.lang.ref.WeakReference
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.URL
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong

/**
 * Crash screen and troubleshooting logs.
 *
 * When Discord crashes (a Java/Kotlin exception, a fatal JavaScript error React Native rethrows as one, and on Android 11
 * or newer also native crashes and "isn't responding"), a report is written to Discord's private files: what was
 * thrown, every cause, every thread, the device, memory, the Bettercord settings that are on, Bettercord's own debug log and
 * this process's logcat. The next time Discord opens, it's shown on a full-screen page with Copy, Share and Export.
 *
 * Bettercord settings reaches the same reports, the device details and logcat through FileModule.clearFolder with a private
 * prefix (Discord only ever passes "cache" or "documents" as the folder). Only Java/Android APIs: the host's Kotlin
 * helpers are obfuscated.
 */
object Diagnostics {
    private const val PREFS = "bettercord-settings.json"
    private const val FOLDER = "bettercord-files"
    private const val PENDING = "crash-pending.txt"
    private const val LAST = "crash-last.txt"
    private const val SEEN = "crash-exit-seen.txt"
    private const val STRINGS = "bettercord-crash-strings.json"
    private const val JS_LOG = "bettercord-log.txt"
    private const val BOOT_GUARD = "boot-guard.txt"
    private const val SAFE_MODE = "safe-mode.flag"
    private const val BOOT_STABLE_MS = 20_000L
    private const val CRASH_WINDOW_MS = 120_000L
    private const val PREFIX = "bettercord-diag-v1:"
    private const val MAX_REPORT = 768 * 1024
    private const val MAX_SHOWN = 160 * 1024
    private const val MAX_SHARED = 180 * 1024
    private const val MAX_CLIP = 700 * 1024

    private const val BG = 0xFF1A1A1E.toInt()
    private const val CARD = 0xFF242429.toInt()
    private const val CARD_EDGE = 0x14FFFFFF
    private const val TEXT = 0xFFF2F3F5.toInt()
    private const val MUTED = 0xFF949BA4.toInt()
    private const val MONO = 0xFFDBDEE1.toInt()
    private const val RED = 0xFFF23F43.toInt()
    private const val BRAND = 0xFF5865F2.toInt()
    private const val NEUTRAL = 0xFF4E5058.toInt()

    @Volatile private var app: Context? = null
    @Volatile private var startedAt = 0L
    @Volatile private var screenOn = true
    @Volatile private var safeMode = false
    @Volatile private var recording = false
    @Volatile private var restarting = false
    @Volatile private var showing = false
    @Volatile private var current: WeakReference<Activity>? = null
    private val main = Handler(Looper.getMainLooper())
    private const val TEST_PORT = 19876
    @Volatile private var testBridgeStarted = false
    @Volatile private var jsBridgeLastPoll = 0L
    private val testSeq = AtomicLong(1L)
    private val testLock = Any()
    private val testQueue = java.util.LinkedList<TestCmd>()
    private val testPending = java.util.HashMap<Long, TestCmd>()

    private class TestCmd(
        val id: Long,
        val json: String,
        val latch: CountDownLatch,
        @Volatile var reply: String? = null
    )

    /** Right after Application.onCreate's super call. Any problem here leaves Discord exactly as it was. */
    @JvmStatic
    fun init(context: Context?) {
        try {
            val c = context?.applicationContext ?: context ?: return
            if (app != null) return
            app = c
            ScrollPerf.init(c)
            startedAt = System.currentTimeMillis()
            screenOn = crashScreenSetting(c)
            safeMode = try { File(folder(c), SAFE_MODE).isFile } catch (_: Throwable) { false }
            val previous = Thread.getDefaultUncaughtExceptionHandler()
            if (previous !is Catcher) Thread.setDefaultUncaughtExceptionHandler(Catcher(previous))
            if (c is Application) c.registerActivityLifecycleCallbacks(Lifecycle())
            // Clear startup crash history once Discord stays alive cleanly past the boot window.
            main.postDelayed(object : Runnable { override fun run() {
                try { File(folder(c), BOOT_GUARD).delete() } catch (_: Throwable) { }
            } }, BOOT_STABLE_MS)
            // Android 11+ remembers why the last process ended: native crashes and ANRs never reach a Java handler.
            if (Build.VERSION.SDK_INT >= 30) Thread(object : Runnable { override fun run() { checkExitReasons(c) } }, "bettercord-exit-reasons").start()
            if (isEmulator()) startTestBridge(c)
        } catch (_: Throwable) { }
    }

    private class Catcher(private val next: Thread.UncaughtExceptionHandler?) : Thread.UncaughtExceptionHandler {
        override fun uncaughtException(thread: Thread, error: Throwable) {
            if (restarting) {
                Process.killProcess(Process.myPid())
                return
            }
            if (!recording) {
                recording = true
                try { recordBootCrash() } catch (_: Throwable) { }
                try { save(javaReport(thread, error)) } catch (_: Throwable) { }
            }
            if (next != null) next.uncaughtException(thread, error)
            else { Process.killProcess(Process.myPid()); System.exit(10) }
        }
    }

    private fun recordBootCrash() {
        val c = app ?: return
        val now = System.currentTimeMillis()
        if (startedAt <= 0L || now - startedAt >= BOOT_STABLE_MS) return
        val dir = folder(c)
        val guard = File(dir, BOOT_GUARD)
        val sb = java.lang.StringBuilder()
        var count = 0
        if (guard.isFile) {
            val raw = try { read(guard) } catch (_: Throwable) { "" }
            val lines = (raw as java.lang.String).split("\\n")
            var i = 0
            while (i < lines.size) {
                val part = (lines[i] as java.lang.String).trim()
                if (part.length > 0) {
                    val ts = try { java.lang.Long.parseLong(part) } catch (_: Throwable) { 0L }
                    val elapsed = now - ts
                    if (ts > 0L && elapsed >= 0L && elapsed <= CRASH_WINDOW_MS) {
                        sb.append(ts).append('\n')
                        count++
                    }
                }
                i++
            }
        }
        sb.append(now).append('\n')
        count++
        write(guard, sb.toString())
        if (count >= 2) {
            safeMode = true
            write(File(dir, SAFE_MODE), java.lang.Long.toString(now))
        }
    }

    private class Lifecycle : Application.ActivityLifecycleCallbacks {
        override fun onActivityCreated(activity: Activity, state: Bundle?) { }
        override fun onActivityStarted(activity: Activity) { }
        override fun onActivityResumed(activity: Activity) {
            current = WeakReference(activity)
            // After Discord's first frames, so the page lands on top of its splash instead of under it.
            main.postDelayed(object : Runnable { override fun run() { showPending() } }, 700)
        }
        override fun onActivityPaused(activity: Activity) { }
        override fun onActivityStopped(activity: Activity) { }
        override fun onActivitySaveInstanceState(activity: Activity, state: Bundle) { }
        override fun onActivityDestroyed(activity: Activity) {
            if (current?.get() === activity) current = null
        }
    }

    // ---------------------------------------------------------------- reports

    private fun folder(c: Context): File {
        val dir = File(c.filesDir, FOLDER)
        if (!dir.isDirectory) dir.mkdirs()
        return dir
    }

    private fun save(report: String) {
        val c = app ?: return
        val text = cap(report, MAX_REPORT)
        write(File(folder(c), LAST), text)
        if (screenOn) write(File(folder(c), PENDING), text)
    }

    private fun javaReport(thread: Thread, error: Throwable): String {
        var root = error
        var depth = 0
        while (depth < 20) {
            val next = root.cause ?: break
            if (next === root) break
            root = next
            depth++
        }
        val where = if (root.stackTrace.size > 0) root.stackTrace[0].toString() else ""
        val out = java.lang.StringBuilder(64 * 1024)
        header(out, if (isJavaScript(error)) "JavaScript error" else "Java crash")
        section(out, "What went wrong")
        out.append(firstLine(root.toString())).append('\n')
        if (where.length > 0) out.append("  at ").append(where).append('\n')
        if (root !== error) out.append("Thrown as: ").append(firstLine(error.toString())).append('\n')
        out.append("Thread: ").append(thread.name).append(" (id ").append(thread.id).append(", priority ").append(thread.priority).append(")\n")
        section(out, "Stack trace")
        val trace = StringWriter()
        error.printStackTrace(PrintWriter(trace))
        out.append(trace.toString())
        details(out)
        threads(out, thread)
        val log = logcat(1500, true)
        section(out, "Logcat (this process, last 1500 lines)")
        out.append(if (log.length > 0) log else "(unavailable)\n")
        return out.toString()
    }

    private fun isJavaScript(error: Throwable): Boolean {
        var e: Throwable? = error
        var depth = 0
        while (e != null && depth < 20) {
            val name = e.javaClass.name as java.lang.String
            if (name.indexOf("JavascriptException") >= 0 || name.indexOf("JSException") >= 0) return true
            e = e.cause; depth++
        }
        return false
    }

    private fun header(out: java.lang.StringBuilder, kind: String) {
        val now = System.currentTimeMillis()
        out.append("Bettercord crash report\n==================\n")
        line(out, "Kind", kind)
        line(out, "When", stamp(now) + " (" + zone() + ")")
        line(out, "Discord open for", duration(now - startedAt))
        val c = app
        if (c != null) {
            line(out, "Bettercord", bettercordRevision(c))
            line(out, "Discord", discordVersion(c))
        }
    }

    private fun section(out: java.lang.StringBuilder, title: String) {
        out.append("\n--- ").append(title).append(" ---\n")
    }

    private fun line(out: java.lang.StringBuilder, key: String, value: Any?) {
        out.append(key).append(": ").append(value?.toString() ?: "unknown").append('\n')
    }

    /** Everything about the phone, Discord and Bettercord that can matter: shared by crash reports and Bettercord's log export. */
    private fun details(out: java.lang.StringBuilder) {
        val c = app ?: return
        section(out, "Discord and Bettercord")
        line(out, "Bettercord", bettercordRevision(c))
        line(out, "Discord", discordVersion(c))
        line(out, "Package", c.packageName)
        line(out, "Installed by", try { installer(c) } catch (_: Throwable) { null })
        line(out, "Process", processName())
        line(out, "Runs as", (if (Build.VERSION.SDK_INT >= 23 && !Process.is64Bit()) "32-bit" else "64-bit") + " (native libraries in " + c.applicationInfo.nativeLibraryDir + ")")
        line(out, "Crash screen", if (screenOn) "on" else "off")
        line(out, "Safe mode", if (safeMode) "on" else "off")
        section(out, "Device")
        line(out, "Model", Build.MANUFACTURER + " " + Build.MODEL + " (" + Build.DEVICE + ", " + Build.PRODUCT + ")")
        line(out, "Brand", Build.BRAND)
        line(out, "Hardware", Build.HARDWARE + ", board " + Build.BOARD)
        if (Build.VERSION.SDK_INT >= 31) line(out, "Chip", Build.SOC_MANUFACTURER + " " + Build.SOC_MODEL)
        line(out, "Android", Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + "), security patch " + Build.VERSION.SECURITY_PATCH)
        line(out, "Build", Build.DISPLAY)
        line(out, "Fingerprint", Build.FINGERPRINT)
        line(out, "ABIs", TextUtils.join(", ", Build.SUPPORTED_ABIS))
        line(out, "Kernel", System.getProperty("os.version"))
        val props = props()
        if (props.length > 0) out.append(props)
        section(out, "Display")
        try {
            val m = c.resources.displayMetrics
            val conf = c.resources.configuration
            line(out, "Density", m.density.toString() + " (" + m.densityDpi + " dpi)" + (if (m.density != Math.round(m.density).toFloat()) ", not a whole number" else ""))
            // Android's Display size setting changes the density from the panel's own: a Poco F3 is 440 dpi, "larger" makes it 461.
            if (Build.VERSION.SDK_INT >= 24) {
                val stable = android.util.DisplayMetrics.DENSITY_DEVICE_STABLE
                line(out, "Display size", if (stable == m.densityDpi) "default (" + stable + " dpi)"
                    else "changed: " + m.densityDpi + " dpi instead of the phone's " + stable + " dpi (" + (if (m.densityDpi > stable) "larger" else "smaller") + ")")
            }
            line(out, "Font scale", conf.fontScale.toString() + " (scaled density " + m.scaledDensity + ")")
            if (Build.VERSION.SDK_INT >= 31) line(out, "Bold text adjustment", conf.fontWeightAdjustment)
            line(out, "Screen", m.widthPixels.toString() + " x " + m.heightPixels + " px, " + conf.screenWidthDp + " x " + conf.screenHeightDp + " dp, smallest " + conf.smallestScreenWidthDp + " dp")
            line(out, "Dark mode", if ((conf.uiMode and 0x30) == 0x20) "on" else "off")
            line(out, "Language", if (Build.VERSION.SDK_INT >= 24) conf.locales.toLanguageTags() else Locale.getDefault().toLanguageTag())
            line(out, "Layout direction", if (conf.layoutDirection == View.LAYOUT_DIRECTION_RTL) "right to left" else "left to right")
            val activity = current?.get()
            if (activity != null && Build.VERSION.SDK_INT >= 30) line(out, "Refresh rate", activity.display?.refreshRate)
        } catch (_: Throwable) { }
        section(out, "Memory and storage")
        try {
            val am = c.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val mi = ActivityManager.MemoryInfo()
            am.getMemoryInfo(mi)
            line(out, "Phone memory", mb(mi.availMem) + " free of " + mb(mi.totalMem) + (if (mi.lowMemory) ", LOW" else "") + ", low at " + mb(mi.threshold))
            line(out, "Low-RAM device", am.isLowRamDevice)
            line(out, "App memory class", am.memoryClass.toString() + " MB (large " + am.largeMemoryClass + " MB)")
            val r = Runtime.getRuntime()
            line(out, "Java heap", mb(r.totalMemory() - r.freeMemory()) + " used, " + mb(r.maxMemory()) + " max")
            line(out, "Native heap", mb(Debug.getNativeHeapAllocatedSize()) + " used of " + mb(Debug.getNativeHeapSize()))
            val pss = Debug.MemoryInfo()
            Debug.getMemoryInfo(pss)
            line(out, "Total PSS", mb(pss.totalPss * 1024L))
            val fs = StatFs(c.filesDir.path)
            line(out, "Storage", mb(fs.availableBytes) + " free of " + mb(fs.totalBytes))
        } catch (_: Throwable) { }
        section(out, "System settings")
        try {
            val power = c.getSystemService(Context.POWER_SERVICE) as android.os.PowerManager
            line(out, "Battery saver", power.isPowerSaveMode)
            line(out, "Ignores battery optimization", power.isIgnoringBatteryOptimizations(c.packageName))
            line(out, "Animation scale", android.provider.Settings.Global.getFloat(c.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f))
            val net = c.getSystemService(Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
            line(out, "Data saver", when (net.restrictBackgroundStatus) { 3 -> "on"; 2 -> "on, Discord allowed"; else -> "off" })
            line(out, "Time zone", zone())
        } catch (_: Throwable) { }
        section(out, "Bettercord settings")
        out.append(bettercordSettings(c))
        section(out, "Bettercord debug log")
        out.append(logText(c))
    }

    private fun threads(out: java.lang.StringBuilder, crashed: Thread?) {
        section(out, "Threads")
        try {
            val all = Thread.getAllStackTraces()
            val mainThread = Looper.getMainLooper().thread
            val order = java.util.ArrayList<Thread>()
            if (all.containsKey(mainThread)) order.add(mainThread)
            if (crashed != null && crashed !== mainThread && all.containsKey(crashed)) order.add(crashed)
            for (t in all.keys) if (t !== mainThread && t !== crashed) order.add(t)
            var shown = 0
            for (t in order) {
                if (shown++ >= 80) { out.append("... ").append(order.size - 80).append(" more threads\n"); break }
                val frames = all.get(t) ?: continue
                out.append('"').append(t.name).append("\" ").append(t.state).append(if (t.isDaemon) " daemon" else "")
                    .append(if (t === crashed) "  <- crashed" else "").append('\n')
                var i = 0
                while (i < frames.size && i < 30) { out.append("    at ").append(frames[i]).append('\n'); i++ }
                if (frames.size > 30) out.append("    ... ").append(frames.size - 30).append(" more\n")
            }
        } catch (_: Throwable) { out.append("(unavailable)\n") }
    }

    /** Discord's own lines from Android's log. An app can only ever read the lines from its own user id. */
    private fun logcat(lines: Int, onlyThisProcess: Boolean): String {
        val args = java.util.ArrayList<String>()
        args.add("logcat"); args.add("-d"); args.add("-v"); args.add("threadtime"); args.add("-b"); args.add("main,system,crash")
        args.add("-t"); args.add(lines.toString())
        if (onlyThisProcess) { args.add("--pid"); args.add(Process.myPid().toString()) }
        return run(args.toArray(arrayOfNulls<String>(0)), 2 * 1024 * 1024)
    }

    /**
     * React Native logs the same SoftException with a 70-line stack trace thousands of times. Those copies filled the
     * report and pushed the minutes around a problem out of it ("82 KB left out"). A stack trace already shown once
     * becomes one line with its time, and a run of identical lines becomes one line with a count.
     */
    private fun squeeze(log: String): String {
        if (log.length == 0) return log
        val text = log as java.lang.String
        val lines = java.util.ArrayList<String>()
        var from = 0
        while (from < text.length) {
            var to = text.indexOf('\n'.code, from)
            if (to < 0) to = text.length
            lines.add(text.substring(from, to))
            from = to + 1
        }
        val out = java.lang.StringBuilder(log.length / 2)
        val seen = java.util.HashMap<String, String>()
        var lastMessage = ""
        var repeats = 0
        var i = 0
        while (i < lines.size) {
            val first = lines.get(i)
            var end = i + 1
            while (end < lines.size && isFrame(lines.get(end))) end++
            if (end - i > 2) {
                val sig = java.lang.StringBuilder()
                var k = i
                while (k < end) { sig.append(shape(message(lines.get(k)))).append('\n'); k++ }
                val key = sig.toString()
                val firstSeen = seen.get(key)
                if (firstSeen != null) {
                    if (repeats > 0) { out.append("    (the line above ").append(repeats).append(" more times)\n"); repeats = 0 }
                    out.append(prefix(first)).append(firstLine(message(first))).append("  (same ").append(end - i - 1)
                        .append("-line stack trace as at ").append(firstSeen).append(")\n")
                    lastMessage = ""
                    i = end
                    continue
                }
                seen.put(key, (prefix(first) as java.lang.String).trim())
            }
            var k = i
            while (k < end) {
                val line = lines.get(k)
                val msg = shape(message(line))
                if (msg.length > 0 && msg == lastMessage) repeats++
                else {
                    if (repeats > 0) { out.append("    (the line above ").append(repeats).append(" more times)\n"); repeats = 0 }
                    out.append(line).append('\n')
                    lastMessage = msg
                }
                k++
            }
            i = end
        }
        if (repeats > 0) out.append("    (the line above ").append(repeats).append(" more times)\n")
        return out.toString()
    }

    /** "11-01 05:05:48.221 25764 25764 E Tag: message" -> "message" (the whole line when it isn't in that form). */
    private fun message(line: String): String {
        val at = (line as java.lang.String).indexOf(": ", 31)
        return if (at < 0) line else line.substring(at + 2)
    }

    private fun prefix(line: String): String {
        val at = (line as java.lang.String).indexOf(": ", 31)
        return if (at < 0 || line.length < 18) "" else line.substring(6, 18) + " " + line.substring(31, at + 2)
    }

    private fun isFrame(line: String): Boolean {
        val m = message(line) as java.lang.String
        return m.startsWith("\tat ") || m.startsWith("\t... ") || m.startsWith("Caused by: ")
    }

    /** The same text with every number as #, so a trace for view tag 4268 and one for 9844 count as the same. */
    private fun shape(text: String): String {
        val out = java.lang.StringBuilder(text.length)
        var digits = false
        var i = 0
        while (i < text.length) {
            val ch = text[i]
            if (ch >= '0' && ch <= '9') { if (!digits) out.append('#'); digits = true } else { out.append(ch); digits = false }
            i++
        }
        return out.toString()
    }

    private fun run(command: Array<out String?>, limit: Int): String = try {
        val p = Runtime.getRuntime().exec(command)
        val text = readAll(p.inputStream, limit)
        try { p.destroy() } catch (_: Throwable) { }
        text
    } catch (_: Throwable) { "" }

    private val PROPS = arrayOf("ro.product.marketname", "ro.miui.ui.version.name", "ro.mi.os.version.name", "ro.mi.os.version.incremental",
        "ro.build.version.oneui", "ro.build.version.emui", "ro.build.version.opporom", "ro.vivo.os.version", "ro.board.platform",
        "ro.hardware.egl", "ro.hardware.vulkan", "debug.hwui.renderer", "ro.sf.lcd_density", "persist.sys.font", "ro.build.characteristics")

    /** ROM details Android's Build doesn't have (MIUI/HyperOS, One UI, the GPU driver), from getprop. */
    private fun props(): String {
        val all = run(arrayOf("getprop"), 512 * 1024) as java.lang.String
        val out = java.lang.StringBuilder()
        for (key in PROPS) {
            val at = all.indexOf("[" + key + "]: [")
            if (at < 0) continue
            val start = at + key.length + 5
            val end = all.indexOf("]", start)
            if (end > start) out.append(key).append(": ").append(all.substring(start, end)).append('\n')
        }
        return out.toString()
    }

    // ---------------------------------------------------------------- native crashes and ANRs (Android 11+)

    private fun checkExitReasons(c: Context) {
        if (Build.VERSION.SDK_INT < 30) return
        try {
            val am = c.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val list = am.getHistoricalProcessExitReasons(c.packageName, 0, 8)
            val seenFile = File(folder(c), SEEN)
            val firstRun = !seenFile.isFile
            var seen = 0L
            if (!firstRun) seen = try { java.lang.Long.parseLong(read(seenFile)) } catch (_: Throwable) { 0L }
            var newest = seen
            var reported = false
            for (info in list) {
                if (info.timestamp > newest) newest = info.timestamp
                if (firstRun || reported || info.timestamp <= seen || info.processName != c.packageName) continue
                val reason = info.reason
                if (reason != ApplicationExitInfo.REASON_CRASH_NATIVE && reason != ApplicationExitInfo.REASON_ANR) continue
                save(exitReport(info))
                reported = true
            }
            write(seenFile, java.lang.Long.toString(newest))
            if (reported) main.postDelayed(object : Runnable { override fun run() { showPending() } }, 400)
        } catch (_: Throwable) { }
    }

    private fun exitReport(info: ApplicationExitInfo): String {
        val anr = info.reason == ApplicationExitInfo.REASON_ANR
        val out = java.lang.StringBuilder(64 * 1024)
        header(out, if (anr) "Discord stopped responding (ANR)" else "Native crash")
        section(out, "What went wrong")
        val description = info.description
        out.append(if (description != null && description.length > 0) description else if (anr) "Application Not Responding" else "Native crash").append('\n')
        line(out, "Happened at", stamp(info.timestamp))
        line(out, "Process", info.processName + " (pid " + info.pid + ")")
        line(out, "Signal or status", info.status)
        line(out, "Memory then", "PSS " + mb(info.pss * 1024L) + ", RSS " + mb(info.rss * 1024L))
        line(out, "Importance", info.importance)
        if (anr) {
            section(out, "Thread dump from Android")
            val traces = try { val input = info.traceInputStream; if (input == null) "" else readAll(input, 400 * 1024) } catch (_: Throwable) { "" }
            out.append(if (traces.length > 0) traces else "(Android didn't keep one)\n")
        } else {
            out.append("Android keeps the native stack as a tombstone only system tools can read; the log below has what Discord's process wrote before it ended.\n")
        }
        details(out)
        section(out, "Logcat (Discord, every process, last 2000 lines)")
        val log = logcat(2000, false)
        out.append(if (log.length > 0) log else "(unavailable)\n")
        return out.toString()
    }

    // ---------------------------------------------------------------- small helpers (Java APIs only)

    private fun stamp(ms: Long): String = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date(ms))

    private fun zone(): String = TimeZone.getDefault().id

    private fun duration(ms: Long): String {
        if (ms < 0 || startedAt == 0L) return "unknown"
        val seconds = ms / 1000
        val h = seconds / 3600
        val m = (seconds % 3600) / 60
        val s = seconds % 60
        return (if (h > 0) h.toString() + " h " else "") + (if (h > 0 || m > 0) m.toString() + " min " else "") + s + " s"
    }

    private fun mb(bytes: Long): String = (bytes / 1048576L).toString() + " MB"

    private fun firstLine(text: String): String {
        val at = (text as java.lang.String).indexOf('\n'.code)
        return if (at < 0) text else text.substring(0, at)
    }

    private fun readAll(input: InputStream, limit: Int): String {
        val buffer = ByteArrayOutputStream()
        val chunk = ByteArray(16 * 1024)
        try {
            while (true) {
                val n = input.read(chunk)
                if (n < 0) break
                if (buffer.size() < limit) buffer.write(chunk, 0, Math.min(n, limit - buffer.size()))
            }
        } finally { try { input.close() } catch (_: Throwable) { } }
        return String(buffer.toByteArray(), StandardCharsets.UTF_8)
    }

    private fun read(file: File): String = readAll(java.io.FileInputStream(file), MAX_REPORT)

    private fun write(file: File, text: String) {
        val out = FileOutputStream(file)
        try { out.write((text as java.lang.String).getBytes(StandardCharsets.UTF_8)) } finally { out.close() }
    }

    /** Keeps the start (what went wrong, the stack) and the end (the newest log lines) of a long text. */
    private fun cap(text: String, max: Int): String {
        if (text.length <= max) return text
        val head = max * 3 / 5
        val tail = max - head
        return text.substring(0, head) + "\n\n... " + ((text.length - max) / 1024) + " KB left out ...\n\n" + text.substring(text.length - tail)
    }

    private fun prefs(c: Context): String? = try {
        val file = File(c.filesDir, PREFS)
        if (file.isFile && file.length() < 4 * 1024 * 1024) read(file) else null
    } catch (_: Throwable) { null }

    private fun crashScreenSetting(c: Context): Boolean {
        val text = prefs(c) ?: return true
        return (text as java.lang.String).indexOf("\"crashScreen\":false") < 0
    }

    /** Which Bettercord features are on and how they're set. Never sign-ins, tokens, accounts or anything else private. */
    private fun bettercordSettings(c: Context): String {
        val text = prefs(c) ?: return "(no settings file yet)\n"
        return try {
            val saved = JSONObject(text)
            val on = java.lang.StringBuilder()
            val options = java.lang.StringBuilder()
            val keys = saved.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val lower = (key as java.lang.String).toLowerCase(Locale.ROOT) as java.lang.String
                val value = saved.opt(key)
                // Account switcher's own switches are plain on/off settings, not accounts; the "account" filter hid them,
                // so the report never said whether Account switcher was on. Saved accounts are never in this file.
                val switcherSwitch = value is Boolean && lower.startsWith("accountswitcher")
                if (!switcherSwitch && (lower.indexOf("auth") >= 0 || lower.indexOf("token") >= 0 || lower.indexOf("account") >= 0 ||
                    lower.indexOf("ids") >= 0 || lower.indexOf("grant") >= 0 || lower.indexOf("seen") >= 0 || lower.indexOf("users") >= 0)) continue
                if (value is Boolean) { if (value) { if (on.length > 0) on.append(", "); on.append(key) } }
                else if (value is Number || (value is String && value.length <= 60)) {
                    if (options.length > 0) options.append(", ")
                    options.append(key).append('=').append(value.toString())
                }
            }
            "On: " + (if (on.length > 0) on.toString() else "nothing") + "\nOptions: " + options + "\n"
        } catch (error: Throwable) { "(couldn't read the settings file: " + error + ")\n" }
    }

    private fun logText(c: Context): String = try {
        val file = File(c.filesDir, JS_LOG)
        if (file.isFile && file.length() > 0) cap(read(file), 400 * 1024) + "\n" else "(Debug logging is off, or nothing was recorded yet)\n"
    } catch (_: Throwable) { "(unavailable)\n" }

    private fun bettercordRevision(c: Context): String = try {
        JSONObject(readAll(c.assets.open("bettercord/injection.json"), 4096)).optString("revision", "unknown")
    } catch (_: Throwable) { "unknown" }

    private fun discordVersion(c: Context): String = try {
        val info = c.packageManager.getPackageInfo(c.packageName, 0)
        info.versionName + " (" + (if (Build.VERSION.SDK_INT >= 28) info.longVersionCode else info.versionCode.toLong()) + ")"
    } catch (_: Throwable) { "unknown" }

    private fun installer(c: Context): String? =
        if (Build.VERSION.SDK_INT >= 30) c.packageManager.getInstallSourceInfo(c.packageName).installingPackageName
        else c.packageManager.getInstallerPackageName(c.packageName)

    private fun processName(): String = if (Build.VERSION.SDK_INT >= 28) Application.getProcessName() else Process.myPid().toString()

    /** The whole troubleshooting report Bettercord settings exports: the phone, Discord, Bettercord's log and Discord's logcat. */
    private fun troubleshootingReport(): String {
        val out = java.lang.StringBuilder(128 * 1024)
        header(out, "Troubleshooting report")
        details(out)
        threads(out, null)
        section(out, "Logcat (this process, last 5000 lines, repeated stack traces shortened)")
        val log = squeeze(logcat(5000, true))
        out.append(if (log.length > 0) log else "(unavailable)\n")
        return cap(out.toString(), MAX_REPORT)
    }

    // ---------------------------------------------------------------- the crash screen

    /** English labels; Bettercord settings sends its own language's (bettercord-crash-strings.json), read when the page opens. */
    private fun labels(c: Context): JSONObject {
        val out = JSONObject()
        out.put("crashed", "Discord crashed")
        out.put("anr", "Discord stopped responding")
        out.put("intro", "Here's what happened. Copy or export it and include it when you report the problem.")
        out.put("what", "What went wrong")
        out.put("report", "Full report")
        out.put("copy", "Copy")
        out.put("share", "Share")
        out.put("export", "Export")
        out.put("close", "Close")
        out.put("copied", "Crash report copied")
        out.put("saved", "Saved to Downloads as {name}")
        out.put("failed", "Couldn't save the file. Try Share instead.")
        out.put("partial", "Showing part of a long report. Export saves all of it.")
        out.put("preview", "Preview")
        try {
            val file = File(folder(c), STRINGS)
            if (file.isFile && file.length() < 64 * 1024) {
                val saved = JSONObject(read(file))
                val keys = saved.keys()
                while (keys.hasNext()) { val key = keys.next(); val value = saved.optString(key, ""); if (value.length > 0 && out.has(key)) out.put(key, value) }
            }
        } catch (_: Throwable) { }
        return out
    }

    private fun showPending() {
        val c = app ?: return
        if (showing) return
        val activity = current?.get() ?: return
        if (activity.isFinishing || activity.isDestroyed) return
        Thread(object : Runnable { override fun run() {
            val file = File(folder(c), PENDING)
            if (!file.isFile) return
            val text = try { read(file) } catch (_: Throwable) { null }
            try { file.delete() } catch (_: Throwable) { }
            if (text == null || text.length == 0 || !screenOn) return
            main.post(object : Runnable { override fun run() {
                val active = current?.get() ?: return
                if (showing || active.isFinishing || active.isDestroyed) return
                show(active, text, false)
            } })
        } }, "bettercord-pending-crash").start()
    }

    private fun field(report: String, key: String): String {
        val raw = report as java.lang.String
        val at = raw.indexOf("\n" + key + ": ")
        if (at < 0) return ""
        val start = at + key.length + 3
        val end = raw.indexOf("\n", start)
        return if (end < 0) report.substring(start) else report.substring(start, end)
    }

    /** The first lines under "What went wrong": the exception and where it was thrown. */
    private fun summary(report: String): String {
        val raw = report as java.lang.String
        val at = raw.indexOf("--- What went wrong ---\n")
        if (at < 0) return ""
        val start = at + 24
        var end = raw.indexOf("\nThread: ", start)
        val next = raw.indexOf("\n--- ", start)
        if (end < 0 || (next >= 0 && next < end)) end = next
        if (end < 0) end = Math.min(report.length, start + 600)
        val text = report.substring(start, end)
        return if (text.length > 600) text.substring(0, 600) + "…" else text
    }

    private fun show(activity: Activity, report: String, preview: Boolean) {
        try {
            showing = true
            val s = labels(activity)
            val density = activity.resources.displayMetrics.density
            fun dp(v: Int): Int = (v * density + 0.5f).toInt()
            fun round(color: Int, radius: Int, edge: Int): GradientDrawable {
                val d = GradientDrawable()
                d.setColor(color)
                d.cornerRadius = dp(radius).toFloat()
                if (edge != 0) d.setStroke(dp(1), edge)
                return d
            }
            fun label(text: String, size: Float, color: Int, bold: Boolean): TextView {
                val t = TextView(activity)
                t.text = text
                t.textSize = size
                t.setTextColor(color)
                t.typeface = if (bold) Typeface.create("sans-serif-medium", Typeface.BOLD) else Typeface.create("sans-serif", Typeface.NORMAL)
                t.includeFontPadding = false
                t.setLineSpacing(dp(3).toFloat(), 1f)
                return t
            }
            val anr = (field(report, "Kind") as java.lang.String).indexOf("ANR") >= 0

            val dialog = Dialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar)
            val root = LinearLayout(activity)
            root.orientation = LinearLayout.VERTICAL
            root.setBackgroundColor(BG)

            // Header: a red badge, the title and when it happened, and Close.
            val header = LinearLayout(activity)
            header.orientation = LinearLayout.HORIZONTAL
            header.gravity = Gravity.CENTER_VERTICAL
            header.setPadding(dp(20), dp(20), dp(12), dp(8))
            val badge = TextView(activity)
            badge.text = "!"
            badge.gravity = Gravity.CENTER
            badge.textSize = 22f
            badge.setTextColor(Color.WHITE)
            badge.typeface = Typeface.DEFAULT_BOLD
            badge.background = round(RED, 24, 0)
            header.addView(badge, LinearLayout.LayoutParams(dp(48), dp(48)))
            val titles = LinearLayout(activity)
            titles.orientation = LinearLayout.VERTICAL
            val titleRow = LinearLayout(activity)
            titleRow.orientation = LinearLayout.HORIZONTAL
            titleRow.gravity = Gravity.CENTER_VERTICAL
            titleRow.addView(label(s.optString(if (anr) "anr" else "crashed"), 20f, TEXT, true))
            if (preview) {
                val tag = label(s.optString("preview"), 11f, Color.WHITE, true)
                tag.background = round(BRAND, 10, 0)
                tag.setPadding(dp(8), dp(3), dp(8), dp(3))
                val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                lp.leftMargin = dp(8)
                titleRow.addView(tag, lp)
            }
            titles.addView(titleRow)
            val whenText = field(report, "When")
            val sub = label(whenText + (if (field(report, "Discord open for").length > 0) " · " + field(report, "Discord open for") else ""), 13f, MUTED, false)
            sub.setPadding(0, dp(4), 0, 0)
            titles.addView(sub)
            val titlesLp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            titlesLp.leftMargin = dp(14)
            header.addView(titles, titlesLp)
            val close = label("✕", 18f, MUTED, true)
            close.gravity = Gravity.CENTER
            close.contentDescription = s.optString("close")
            close.background = RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), null, round(Color.WHITE, 20, 0))
            close.setOnClickListener { dialog.dismiss() }
            header.addView(close, LinearLayout.LayoutParams(dp(40), dp(40)))
            root.addView(header)

            val scroll = ScrollView(activity)
            scroll.isFillViewport = true
            val body = LinearLayout(activity)
            body.orientation = LinearLayout.VERTICAL
            body.setPadding(dp(16), dp(8), dp(16), dp(16))
            val intro = label(s.optString("intro"), 14f, MUTED, false)
            intro.setPadding(dp(4), 0, dp(4), dp(16))
            body.addView(intro)

            // What went wrong: the exception and the line it came from, in a card with a red edge.
            val what = summary(report)
            if (what.length > 0) {
                val card = LinearLayout(activity)
                card.orientation = LinearLayout.VERTICAL
                card.background = round(CARD, 16, 0x40F23F43)
                card.setPadding(dp(16), dp(14), dp(16), dp(16))
                card.addView(label((s.optString("what") as java.lang.String).toUpperCase(Locale.getDefault()), 11f, RED, true))
                val mono = label(what, 13f, TEXT, false)
                mono.typeface = Typeface.MONOSPACE
                mono.setTextIsSelectable(true)
                mono.setPadding(0, dp(8), 0, 0)
                card.addView(mono)
                body.addView(card)
            }

            // Chips: the versions and the phone, so a screenshot alone already says the most important part.
            val chips = LinearLayout(activity)
            chips.orientation = LinearLayout.VERTICAL
            chips.setPadding(0, dp(12), 0, 0)
            for (pair in arrayOf(arrayOf("Bettercord", field(report, "Bettercord")), arrayOf("Discord", field(report, "Discord")),
                    arrayOf(Build.MANUFACTURER, Build.MODEL + " · Android " + Build.VERSION.RELEASE))) {
                if (pair[1].length == 0) continue
                val chip = LinearLayout(activity)
                chip.orientation = LinearLayout.HORIZONTAL
                chip.background = round(CARD, 12, CARD_EDGE)
                chip.setPadding(dp(14), dp(10), dp(14), dp(10))
                chip.addView(label(pair[0], 13f, MUTED, true), LinearLayout.LayoutParams(dp(84), ViewGroup.LayoutParams.WRAP_CONTENT))
                val v = label(pair[1], 13f, TEXT, false)
                v.isSingleLine = true
                v.ellipsize = TextUtils.TruncateAt.END
                chip.addView(v, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
                val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                lp.bottomMargin = dp(6)
                chips.addView(chip, lp)
            }
            body.addView(chips)

            // The full report, monospace and selectable. Very long reports show their start; Export keeps all of it.
            val reportTitle = label((s.optString("report") as java.lang.String).toUpperCase(Locale.getDefault()), 11f, MUTED, true)
            reportTitle.setPadding(dp(4), dp(14), 0, dp(8))
            body.addView(reportTitle)
            if (report.length > MAX_SHOWN) {
                val note = label(s.optString("partial"), 12f, MUTED, false)
                note.setPadding(dp(4), 0, dp(4), dp(8))
                body.addView(note)
            }
            val log = label(if (report.length > MAX_SHOWN) report.substring(0, MAX_SHOWN) + "\n…" else report, 11f, MONO, false)
            log.typeface = Typeface.MONOSPACE
            log.setLineSpacing(dp(2).toFloat(), 1f)
            log.setTextIsSelectable(true)
            log.background = round(0xFF111214.toInt(), 14, CARD_EDGE)
            log.setPadding(dp(14), dp(14), dp(14), dp(14))
            body.addView(log)
            scroll.addView(body)
            root.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

            // Actions: Copy and Share beside each other, Export filled in the brand color.
            val bar = LinearLayout(activity)
            bar.orientation = LinearLayout.HORIZONTAL
            bar.setPadding(dp(16), dp(12), dp(16), dp(16))
            bar.setBackgroundColor(BG)
            fun button(text: String, fill: Int, action: Runnable): TextView {
                val b = label(text, 15f, Color.WHITE, true)
                b.gravity = Gravity.CENTER
                b.background = RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), round(fill, 24, 0), null)
                b.setOnClickListener { try { action.run() } catch (_: Throwable) { } }
                val lp = LinearLayout.LayoutParams(0, dp(48), 1f)
                lp.leftMargin = dp(4); lp.rightMargin = dp(4)
                bar.addView(b, lp)
                return b
            }
            button(s.optString("copy"), NEUTRAL, Runnable {
                val clip = activity.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clip.setPrimaryClip(ClipData.newPlainText("Bettercord crash report", cap(report, MAX_CLIP)))
                if (Build.VERSION.SDK_INT < 33) Toast.makeText(activity, s.optString("copied"), Toast.LENGTH_SHORT).show()
            })
            button(s.optString("share"), NEUTRAL, Runnable { share(activity, report) })
            button(s.optString("export"), BRAND, Runnable {
                val name = export(activity, report)
                Toast.makeText(activity, if (name != null) (s.optString("saved") as java.lang.String).replace("{name}", name) else s.optString("failed"), Toast.LENGTH_LONG).show()
                if (name == null) share(activity, report)
            })
            root.addView(bar)

            root.setOnApplyWindowInsetsListener { view, insets ->
                if (Build.VERSION.SDK_INT >= 30) {
                    val bars = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
                    view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
                } else view.setPadding(insets.systemWindowInsetLeft, insets.systemWindowInsetTop, insets.systemWindowInsetRight, insets.systemWindowInsetBottom)
                insets
            }
            dialog.setContentView(root)
            dialog.setOnDismissListener { showing = false }
            val window = dialog.window
            if (window != null) {
                window.setBackgroundDrawable(ColorDrawable(BG))
                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                if (Build.VERSION.SDK_INT < 35) {
                    @Suppress("DEPRECATION")
                    window.statusBarColor = BG
                    @Suppress("DEPRECATION")
                    window.navigationBarColor = BG
                }
            }
            dialog.show()
            if (window != null && Build.VERSION.SDK_INT >= 30) {
                try {
                    window.insetsController?.setSystemBarsAppearance(
                        0,
                        android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                            android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
                    )
                } catch (_: Throwable) { }
            }
        } catch (_: Throwable) { showing = false }
    }

    private fun share(activity: Activity, report: String) {
        val send = Intent(Intent.ACTION_SEND)
        send.type = "text/plain"
        send.putExtra(Intent.EXTRA_SUBJECT, "Bettercord crash report")
        send.putExtra(Intent.EXTRA_TEXT, cap(report, MAX_SHARED))
        activity.startActivity(Intent.createChooser(send, null))
    }

    /** Saves the whole report as a text file in Downloads (Android 10+), and returns its name, or null when it can't. */
    private fun export(c: Context, report: String): String? {
        if (Build.VERSION.SDK_INT < 29) return null
        return try {
            val name = "bettercord-crash-" + SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date()) + ".txt"
            val values = ContentValues()
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, name)
            values.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain")
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            val uri = c.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return null
            val out = c.contentResolver.openOutputStream(uri) ?: return null
            try { out.write((report as java.lang.String).getBytes(StandardCharsets.UTF_8)) } finally { out.close() }
            name
        } catch (_: Throwable) { null }
    }

    // ---------------------------------------------------------------- bridge for Bettercord settings

    /**
     * FileModule.clearFolder(storageDir, path, promise) with storageDir = "bettercord-diag-v1:<action>". Discord only ever
     * passes "cache" or "documents", so its own calls fall through. Slow work (logcat, getprop) runs off the JS thread.
     */
    @JvmStatic
    fun dispatch(request: String, argument: String?, promise: Promise): Boolean {
        if (!(request as java.lang.String).startsWith(PREFIX)) return false
        val action = request.substring(PREFIX.length)
        val c = app
        if (c == null) { promise.reject("BETTERCORD_DIAG", "Not ready"); return true }
        when (action) {
            "report" -> Thread(object : Runnable { override fun run() {
                try { promise.resolve(troubleshootingReport()) } catch (error: Throwable) { promise.reject("BETTERCORD_DIAG", error.toString()) }
            } }, "bettercord-report").start()
            "last" -> {
                val file = File(folder(c), LAST)
                promise.resolve(try { if (file.isFile) read(file) else "" } catch (_: Throwable) { "" })
            }
            "views" -> main.post(object : Runnable { override fun run() {
                try { promise.resolve(views(argument ?: "")) } catch (error: Throwable) { promise.reject("BETTERCORD_DIAG", error.toString()) }
            } })
            "forget" -> { try { File(folder(c), LAST).delete() } catch (_: Throwable) { }; promise.resolve("ok") }
            "screen:on", "screen:off" -> { screenOn = action == "screen:on"; promise.resolve("ok") }
            "strings" -> {
                try { if (argument != null && argument.length < 64 * 1024) write(File(folder(c), STRINGS), JSONObject(argument).toString()) } catch (_: Throwable) { }
                promise.resolve("ok")
            }
            "show" -> {
                val file = File(folder(c), LAST)
                val sample = try { if (file.isFile) read(file) else "" } catch (_: Throwable) { "" }
                main.post(object : Runnable { override fun run() {
                    val activity = current?.get()
                    if (activity == null || showing) { promise.reject("BETTERCORD_DIAG", "No screen to show it on"); return }
                    show(activity, if (sample.length > 0) sample else sampleReport(), sample.length == 0)
                    promise.resolve("ok")
                } })
            }
            "restart" -> {
                promise.resolve("ok")
                main.postDelayed(object : Runnable { override fun run() { restartApp(c) } }, 180L)
            }
            "trim" -> Thread(object : Runnable { override fun run() {
                try { promise.resolve(trimMemory(c)) } catch (error: Throwable) { promise.reject("BETTERCORD_DIAG", error.toString()) }
            } }, "bettercord-trim").start()
            "upload" -> Thread(object : Runnable { override fun run() {
                try { promise.resolve(uploadPublicImage(c, argument ?: "")) } catch (error: Throwable) { promise.reject("BETTERCORD_UPLOAD", error.message ?: error.toString()) }
            } }, "bettercord-rpc-upload").start()
            "screenshare" -> {
                try { promise.resolve(screenshareState(c)) } catch (error: Throwable) { promise.reject("BETTERCORD_DIAG", error.toString()) }
            }
            "editImage" -> {
                val act = current?.get()
                if (act == null || act.isFinishing || act.isDestroyed) {
                    promise.reject("BETTERCORD_IMGEDIT", "No active screen")
                } else {
                    main.post(object : Runnable {
                        override fun run() {
                            try {
                                ImageEditorDialog.open(act, argument ?: "", object : ImageEditorDialog.Callback {
                                    override fun onResult(json: String) { promise.resolve(json) }
                                })
                            } catch (error: Throwable) {
                                promise.reject("BETTERCORD_IMGEDIT", error.message ?: error.toString())
                            }
                        }
                    })
                }
            }
            "safemode" -> {
                try { promise.resolve(JSONObject().put("active", safeMode).toString()) } catch (error: Throwable) { promise.reject("BETTERCORD_DIAG", error.toString()) }
            }
            "safemode:bootcrash" -> {
                try {
                    recordBootCrash()
                    promise.resolve(JSONObject().put("safeMode", safeMode).toString())
                } catch (error: Throwable) { promise.reject("BETTERCORD_DIAG", error.toString()) }
            }
            "safemode:clear" -> {
                try { File(folder(c), SAFE_MODE).delete() } catch (_: Throwable) { }
                try { File(folder(c), BOOT_GUARD).delete() } catch (_: Throwable) { }
                safeMode = false
                promise.resolve("ok")
            }
            "test:enabled" -> {
                promise.resolve(if (isEmulator()) "1" else "0")
            }
            "test:poll" -> {
                if (!isEmulator()) { promise.reject("BETTERCORD_DIAG", "Emulator only"); return true }
                jsBridgeLastPoll = System.currentTimeMillis()
                val next = synchronized(testLock) { if (testQueue.isEmpty()) null else testQueue.removeFirst() }
                promise.resolve(if (next != null) next.json else "")
            }
            "test:reply" -> {
                if (!isEmulator()) { promise.reject("BETTERCORD_DIAG", "Emulator only"); return true }
                try {
                    val obj = JSONObject(argument ?: "{}")
                    val id = obj.optLong("id", -1L)
                    val cmd = synchronized(testLock) { testPending.remove(id) }
                    if (cmd != null) {
                        cmd.reply = argument ?: "{}"
                        cmd.latch.countDown()
                    }
                    promise.resolve("ok")
                } catch (error: Throwable) {
                    promise.reject("BETTERCORD_DIAG", error.toString())
                }
            }
            else -> promise.reject("BETTERCORD_DIAG", "Unknown request")
        }
        return true
    }

    private fun restartApp(c: Context) {
        restarting = true
        try { File(folder(c), BOOT_GUARD).delete() } catch (_: Throwable) { }
        var scheduled = false
        try {
            val launch = c.packageManager.getLaunchIntentForPackage(c.packageName)
            val component = launch?.component
            val intent = if (component != null) Intent.makeRestartActivityTask(component) else launch
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                val flags = PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_CANCEL_CURRENT or PendingIntent.FLAG_IMMUTABLE
                val opts = if (Build.VERSION.SDK_INT >= 34) {
                    try {
                        val ao = ActivityOptions.makeBasic()
                        ao.javaClass.getMethod("setPendingIntentBackgroundActivityStartMode", Int::class.javaPrimitiveType).invoke(ao, 1)
                        ao.toBundle()
                    } catch (_: Throwable) { null }
                } else null
                val pi = if (opts != null && Build.VERSION.SDK_INT >= 16) {
                    PendingIntent.getActivity(c, 0xBC01, intent, flags, opts)
                } else {
                    PendingIntent.getActivity(c, 0xBC01, intent, flags)
                }
                val am = c.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
                if (am != null && pi != null) {
                    am.set(AlarmManager.ELAPSED_REALTIME_WAKEUP, android.os.SystemClock.elapsedRealtime() + 260L, pi)
                    scheduled = true
                }
                if (!scheduled) c.startActivity(intent)
            }
        } catch (_: Throwable) { }
        try { current?.get()?.finishAffinity() } catch (_: Throwable) { }
        main.postDelayed(object : Runnable { override fun run() {
            try { Runtime.getRuntime().exit(0) } catch (_: Throwable) { }
        } }, 120L)
    }

    private fun trimMemory(c: Context): String {
        val rt = Runtime.getRuntime()
        val beforeJava = rt.totalMemory() - rt.freeMemory()
        val beforeNative = try { android.os.Debug.getNativeHeapAllocatedSize() } catch (_: Throwable) { 0L }
        // Notify Application + Fresco / RN ComponentCallbacks2 listeners on main thread so obfuscated caches evict cleanly.
        val latch = java.util.concurrent.CountDownLatch(1)
        main.post(object : Runnable { override fun run() {
            try {
                if (c is android.app.Application) {
                    c.onTrimMemory(android.content.ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL)
                }
            } catch (_: Throwable) { }
            latch.countDown()
        } })
        try { latch.await(1500L, java.util.concurrent.TimeUnit.MILLISECONDS) } catch (_: Throwable) { }
        var cacheFreed = 0L
        try {
            val dir = c.cacheDir
            val now = System.currentTimeMillis()
            val files = dir?.listFiles()
            if (files != null) {
                var i = 0
                while (i < files.size) {
                    val f = files[i]
                    val name = f.name
                    val stale = (now - f.lastModified()) > 1800000L
                    if (f.isFile && stale && !(name as java.lang.String).startsWith("bettercord-")) {
                        val len = f.length()
                        if (f.delete()) cacheFreed += len
                    }
                    i++
                }
            }
        } catch (_: Throwable) { }
        try { System.gc() } catch (_: Throwable) { }
        val afterJava = rt.totalMemory() - rt.freeMemory()
        val afterNative = try { android.os.Debug.getNativeHeapAllocatedSize() } catch (_: Throwable) { 0L }
        val beforeTotal = beforeJava + beforeNative
        val afterTotal = afterJava + afterNative
        val freed = if (beforeTotal > afterTotal) beforeTotal - afterTotal else 0L
        val obj = JSONObject()
        obj.put("beforeBytes", beforeTotal)
        obj.put("afterBytes", afterTotal)
        obj.put("freedBytes", freed)
        obj.put("cacheFreedBytes", cacheFreed)
        obj.put("trimmed", true)
        return obj.toString()
    }

    private fun hasPerm(c: Context, perm: String): Boolean =
        try { c.checkSelfPermission(perm) == android.content.pm.PackageManager.PERMISSION_GRANTED } catch (_: Throwable) { false }

    /** Live Android ForegroundService + permission snapshot for screenshare troubleshooting & Patch Health. */
    private fun screenshareState(c: Context): String {
        val obj = JSONObject()
        obj.put("sdkInt", Build.VERSION.SDK_INT)
        obj.put("recordAudio", hasPerm(c, "android.permission.RECORD_AUDIO"))
        obj.put("camera", hasPerm(c, "android.permission.CAMERA"))
        obj.put("fgsMediaProjection", if (Build.VERSION.SDK_INT >= 34) hasPerm(c, "android.permission.FOREGROUND_SERVICE_MEDIA_PROJECTION") else true)
        obj.put("fgsMicrophone", if (Build.VERSION.SDK_INT >= 34) hasPerm(c, "android.permission.FOREGROUND_SERVICE_MICROPHONE") else true)
        obj.put("postNotifications", if (Build.VERSION.SDK_INT >= 33) hasPerm(c, "android.permission.POST_NOTIFICATIONS") else true)
        var fgsRunning = false
        var fgsType = "none"
        try {
            val fgsManager = Class.forName("vb.c")
            val refField = fgsManager.getDeclaredField("b")
            refField.isAccessible = true
            val ref = refField.get(null) as? WeakReference<*>
            fgsRunning = ref?.get() != null
            val typeField = fgsManager.getDeclaredField("c")
            typeField.isAccessible = true
            val typeVal = typeField.get(null)
            if (typeVal != null) fgsType = typeVal.toString()
        } catch (_: Throwable) { }
        obj.put("fgsRunning", fgsRunning)
        obj.put("fgsType", fgsType)
        obj.put("activityResumed", current?.get() != null)
        return obj.toString()
    }

    // ---------------------------------------------------------------- native views

    /**
     * The Android views behind something Bettercord drew, found by its accessibility label (Read all's pill sets one), for
     * the debug log. React can reserve room for a view that never reaches the screen (Fabric's "Unable to find viewState
     * for tag"); this says whether it exists natively, whether it's visible, its real colors and every parent that could
     * hide or clip it.
     */
    private fun views(label: String): String {
        if (label.length == 0) return "no label given"
        val activity = current?.get() ?: return "no screen open"
        val root = activity.window?.decorView ?: return "no window"
        val found = java.util.ArrayList<View>()
        val texts = java.util.ArrayList<View>()
        find(root, label, found, texts, 0)
        val out = java.lang.StringBuilder()
        out.append(found.size).append(" native view(s) labelled \"").append(label).append("\", ").append(texts.size).append(" text view(s) showing it")
        var n = 0
        for (v in found) { if (n++ >= 3) break; out.append("\n  labelled: "); describe(out, v); ancestors(out, v) }
        n = 0
        for (v in texts) { if (n++ >= 3) break; out.append("\n  text: "); describe(out, v) }
        return out.toString()
    }

    private fun find(v: View, label: String, found: java.util.ArrayList<View>, texts: java.util.ArrayList<View>, depth: Int) {
        if (depth > 120 || found.size > 8) return
        val d = v.contentDescription
        if (d != null && (d.toString() as java.lang.String).indexOf(label) >= 0) found.add(v)
        if (v is TextView) { val t = v.text; if (t != null && (t.toString() as java.lang.String).equals(label)) texts.add(v) }
        if (v is ViewGroup) { var i = 0; while (i < v.childCount) { val child = v.getChildAt(i); if (child != null) find(child, label, found, texts, depth + 1); i++ } }
    }

    private fun describe(out: java.lang.StringBuilder, v: View) {
        val at = IntArray(2)
        try { v.getLocationOnScreen(at) } catch (_: Throwable) { }
        val rect = android.graphics.Rect()
        val visible = try { v.getGlobalVisibleRect(rect) } catch (_: Throwable) { false }
        out.append(v.javaClass.name).append(" ").append(visibility(v.visibility)).append(" alpha ").append(v.alpha)
            .append(if (v.isShown) " shown" else " NOT shown").append(if (v.isAttachedToWindow) "" else " DETACHED")
            .append(", ").append(v.width).append("x").append(v.height).append(" px at ").append(at[0]).append(",").append(at[1])
            .append(", on screen ").append(if (visible) rect.toShortString() else "NOWHERE")
        if (v.translationX != 0f || v.translationY != 0f) out.append(", moved ").append(v.translationX).append(",").append(v.translationY)
        if (v.scaleX != 1f || v.scaleY != 1f) out.append(", scale ").append(v.scaleX).append("x").append(v.scaleY)
        if (Build.VERSION.SDK_INT >= 18 && v.clipBounds != null) out.append(", clipped to ").append(v.clipBounds.toShortString())
        if (v.willNotDraw()) out.append(", draws nothing itself")
        val bg = v.background
        out.append(", background ").append(if (bg == null) "none" else if (bg is ColorDrawable) "#" + Integer.toHexString(bg.color) else bg.javaClass.simpleName + " alpha " + bg.alpha)
        if (v is TextView) out.append(", text color #").append(Integer.toHexString(v.currentTextColor)).append(", ").append(v.textSize).append(" px, ")
            .append(v.layout?.lineCount ?: -1).append(" line(s)")
        if (v is ViewGroup) out.append(", ").append(v.childCount).append(" children")
    }

    private fun ancestors(out: java.lang.StringBuilder, v: View) {
        var p = v.parent
        var depth = 0
        while (p is View && depth < 14) {
            val g = p as View
            out.append("\n    in ").append(g.javaClass.simpleName).append(" ").append(visibility(g.visibility)).append(" alpha ").append(g.alpha)
                .append(", ").append(g.width).append("x").append(g.height).append(" px")
            if (g.translationX != 0f || g.translationY != 0f) out.append(", moved ").append(g.translationX).append(",").append(g.translationY)
            if (g.scrollX != 0 || g.scrollY != 0) out.append(", scrolled ").append(g.scrollX).append(",").append(g.scrollY)
            if (g is ViewGroup && g.clipChildren) out.append(", clips children")
            if (Build.VERSION.SDK_INT >= 18 && g.clipBounds != null) out.append(", clipped to ").append(g.clipBounds.toShortString())
            p = g.parent
            depth++
        }
    }

    private fun visibility(value: Int): String = if (value == View.VISIBLE) "visible" else if (value == View.INVISIBLE) "INVISIBLE" else "GONE"

    /** What the crash screen looks like, for "Preview" when nothing has crashed yet. Nothing is thrown. */
    private fun sampleReport(): String {
        val out = java.lang.StringBuilder(16 * 1024)
        header(out, "Preview")
        section(out, "What went wrong")
        out.append("java.lang.IllegalStateException: This is a preview. Nothing crashed.\n  at app.bettercord.diag.Diagnostics.preview(Diagnostics.kt)\n")
        details(out)
        return out.toString()
    }

    private fun readImageBytes(c: Context, rawUri: String): ByteArray {
        val trimmed = (rawUri as java.lang.String).trim()
        if (trimmed.length == 0) throw IllegalArgumentException("Empty image URI")
        var stream: InputStream? = null
        try {
            if ((trimmed as java.lang.String).startsWith("content://")) {
                stream = c.contentResolver.openInputStream(Uri.parse(trimmed))
            } else {
                var path = trimmed
                if ((path as java.lang.String).startsWith("file://")) path = path.substring(7)
                else if ((path as java.lang.String).startsWith("file:/")) path = path.substring(5)
                var file = File(path)
                if (!file.isFile) {
                    val decoded = try { URLDecoder.decode(path, "UTF-8") } catch (_: Throwable) { path }
                    file = File(decoded)
                }
                stream = if (file.isFile) FileInputStream(file) else c.contentResolver.openInputStream(Uri.parse(trimmed))
            }
            if (stream == null) throw IllegalStateException("Cannot open selected image")
            val cap = 15 * 1024 * 1024
            val out = ByteArrayOutputStream(32 * 1024)
            val buf = ByteArray(8192)
            var total = 0
            while (true) {
                val n = stream.read(buf)
                if (n <= 0) break
                total += n
                if (total > cap) throw IllegalStateException("Image too large (max 15 MB)")
                out.write(buf, 0, n)
            }
            if (total == 0) throw IllegalStateException("Selected image file is empty")
            return out.toByteArray()
        } finally {
            try { stream?.close() } catch (_: Throwable) { }
        }
    }

    private fun postMultipart(
        endpoint: String,
        extraKey: String?,
        extraVal: String?,
        fileField: String,
        fileName: String,
        mime: String,
        bytes: ByteArray
    ): String {
        val boundary = "----BettercordRPC" + java.lang.Long.toHexString(System.currentTimeMillis())
        val conn = URL(endpoint).openConnection() as HttpURLConnection
        conn.requestMethod = "POST"
        conn.connectTimeout = 15000
        conn.readTimeout = 30000
        conn.doOutput = true
        conn.useCaches = false
        conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
        conn.setRequestProperty("User-Agent", "Bettercord-Android/1.0")
        conn.setRequestProperty("Accept", "*/*")
        try {
            val sb = java.lang.StringBuilder()
            if (extraKey != null && extraVal != null) {
                sb.append("--").append(boundary).append("\r\n")
                sb.append("Content-Disposition: form-data; name=\"").append(extraKey).append("\"\r\n\r\n")
                sb.append(extraVal).append("\r\n")
            }
            sb.append("--").append(boundary).append("\r\n")
            sb.append("Content-Disposition: form-data; name=\"").append(fileField)
                .append("\"; filename=\"").append(fileName).append("\"\r\n")
            sb.append("Content-Type: ").append(mime).append("\r\n\r\n")
            val headBytes = (sb.toString() as java.lang.String).getBytes(StandardCharsets.UTF_8)
            val tailStr = "\r\n--" + boundary + "--\r\n"
            val tailBytes = (tailStr as java.lang.String).getBytes(StandardCharsets.UTF_8)
            val bodyLen = headBytes.size.toLong() + bytes.size.toLong() + tailBytes.size.toLong()
            conn.setFixedLengthStreamingMode(bodyLen)
            val out = BufferedOutputStream(conn.outputStream, 16384)
            try {
                out.write(headBytes)
                out.write(bytes)
                out.write(tailBytes)
                out.flush()
            } finally {
                try { out.close() } catch (_: Throwable) { }
            }
            val code = conn.responseCode
            val stream = if (code >= 400) conn.errorStream else conn.inputStream
            val body = if (stream != null) try { readAll(stream, 64 * 1024) } finally { try { stream.close() } catch (_: Throwable) { } } else ""
            if (code < 200 || code >= 300) throw IllegalStateException("HTTP $code")
            return body
        } finally {
            try { conn.disconnect() } catch (_: Throwable) { }
        }
    }

    private fun uploadPublicImage(c: Context, rawArg: String): String {
        val req = JSONObject(rawArg)
        val uri = req.optString("uri", "")
        val rawName = req.optString("name", "image.png")
        val safeName = (rawName as java.lang.String).replaceAll("[^A-Za-z0-9._-]", "_")
        val mime = req.optString("mime", "image/png")
        val bytes = readImageBytes(c, uri)
        val errs = java.lang.StringBuilder()

        // 1. Primary host: pomf2.lain.la (direct image/* CDN URLs, no Cloudflare 412 blocks)
        try {
            val rawJson = postMultipart("https://pomf2.lain.la/upload.php", null, null, "files[]", safeName, mime, bytes)
            val obj = JSONObject(rawJson)
            val arr = obj.optJSONArray("files")
            val first = if (arr != null && arr.length() > 0) arr.optJSONObject(0) else null
            val url = first?.optString("url", "") ?: ""
            if ((url as java.lang.String).startsWith("https://")) {
                return JSONObject().put("url", url).put("host", "pomf2.lain.la").toString()
            }
            errs.append("pomf2: invalid response")
        } catch (t: Throwable) {
            errs.append("pomf2: ").append(t.message ?: t.javaClass.simpleName)
        }

        // 2. Fallback host: catbox.moe (works in regions/networks where catbox allows direct uploads)
        try {
            val rawUrl = postMultipart("https://catbox.moe/user/api.php", "reqtype", "fileupload", "fileToUpload", safeName, mime, bytes)
            val clean = (rawUrl as java.lang.String).trim()
            if ((clean as java.lang.String).startsWith("https://")) {
                return JSONObject().put("url", clean).put("host", "catbox.moe").toString()
            }
            errs.append("; catbox: invalid response")
        } catch (t: Throwable) {
            errs.append("; catbox: ").append(t.message ?: t.javaClass.simpleName)
        }

        throw IllegalStateException(errs.toString())
    }

    private fun isEmulator(): Boolean {
        val hw = (Build.HARDWARE ?: "") as java.lang.String
        val fp = (Build.FINGERPRINT ?: "") as java.lang.String
        val model = (Build.MODEL ?: "") as java.lang.String
        val prod = (Build.PRODUCT ?: "") as java.lang.String
        return hw.contains("ranchu") || hw.contains("goldfish") ||
            fp.startsWith("generic") || fp.contains("emulator") ||
            model.contains("Emulator") || model.contains("Android SDK built for") ||
            prod.contains("sdk_gphone") || prod.contains("emulator")
    }

    private fun startTestBridge(c: Context) {
        if (testBridgeStarted) return
        testBridgeStarted = true
        val t = Thread(object : Runnable {
            override fun run() {
                var server: ServerSocket? = null
                try {
                    server = ServerSocket(TEST_PORT, 8, InetAddress.getByName("127.0.0.1"))
                    server.reuseAddress = true
                    while (true) {
                        val sock = server.accept()
                        Thread(object : Runnable {
                            override fun run() { handleTestHttp(c, sock) }
                        }, "bettercord-test-req").start()
                    }
                } catch (_: Throwable) {
                    if (server != null) try { server.close() } catch (_: Throwable) { }
                }
            }
        }, "bettercord-test-bridge")
        t.isDaemon = true
        t.start()
    }

    private fun handleTestHttp(c: Context, sock: Socket) {
        try {
            sock.soTimeout = 10000
            val inp = BufferedInputStream(sock.getInputStream())
            val out = sock.getOutputStream()
            val headerBytes = ByteArrayOutputStream()
            var prev3 = 0; var prev2 = 0; var prev1 = 0
            while (headerBytes.size() < 16384) {
                val b = inp.read()
                if (b < 0) break
                headerBytes.write(b)
                if (prev3 == 13 && prev2 == 10 && prev1 == 13 && b == 10) break
                prev3 = prev2; prev2 = prev1; prev1 = b
            }
            val headerText = String(headerBytes.toByteArray(), StandardCharsets.UTF_8)
            val lines = (headerText as java.lang.String).split("\\r?\\n")
            if (lines.isEmpty()) return
            val firstParts = (lines[0] as java.lang.String).split(" ")
            val method = if (firstParts.size > 0) firstParts[0] else "GET"
            val path = if (firstParts.size > 1) firstParts[1] else "/"
            var contentLen = 0
            var i = 1
            while (i < lines.size) {
                val ln = lines[i] as java.lang.String
                val lower = ln.toLowerCase(Locale.US) as java.lang.String
                if (lower.startsWith("content-length:")) {
                    contentLen = try { java.lang.Integer.parseInt((ln.substring(15) as java.lang.String).trim()) } catch (_: Throwable) { 0 }
                }
                i++
            }
            val bodyBuf = if (contentLen > 0 && contentLen <= 256 * 1024) {
                val buf = ByteArray(contentLen)
                var off = 0
                while (off < contentLen) {
                    val n = inp.read(buf, off, contentLen - off)
                    if (n <= 0) break
                    off += n
                }
                String(buf, 0, off, StandardCharsets.UTF_8)
            } else ""

            var status = 200
            var respBody: String
            if (method == "GET" && path == "/health") {
                val now = System.currentTimeMillis()
                val jsAge = if (jsBridgeLastPoll > 0L) now - jsBridgeLastPoll else -1L
                val act = current?.get()
                respBody = JSONObject()
                    .put("ok", true)
                    .put("pid", Process.myPid())
                    .put("emulator", true)
                    .put("uptimeMs", if (startedAt > 0L) now - startedAt else 0L)
                    .put("jsConnected", jsAge >= 0L && jsAge <= 5000L)
                    .put("jsLastPollMsAgo", jsAge)
                    .put("activity", if (act != null) act.javaClass.simpleName else "")
                    .toString()
            } else if (method == "GET" && (path as java.lang.String).startsWith("/logs")) {
                var tail = 80
                val idx = (path as java.lang.String).indexOf("tail=")
                if (idx >= 0) {
                    tail = try { java.lang.Integer.parseInt((path.substring(idx + 5) as java.lang.String).split("&")[0]) } catch (_: Throwable) { 80 }
                }
                respBody = readBridgeLogs(c, tail)
            } else if (method == "POST" && path == "/js") {
                val res = enqueueJsCmd(bodyBuf)
                if (res == null) {
                    status = 504
                    respBody = JSONObject().put("ok", false).put("error", "JS bridge timeout (is Discord foregrounded?)").toString()
                } else {
                    respBody = res
                }
            } else {
                status = 404
                respBody = JSONObject().put("ok", false).put("error", "Not found").toString()
            }

            val payload = (respBody as java.lang.String).getBytes(StandardCharsets.UTF_8)
            val statusText = if (status == 200) "OK" else if (status == 404) "Not Found" else "Gateway Timeout"
            val hdr = "HTTP/1.1 $status $statusText\r\nContent-Type: application/json; charset=utf-8\r\nContent-Length: ${payload.size}\r\nConnection: close\r\n\r\n"
            out.write((hdr as java.lang.String).getBytes(StandardCharsets.UTF_8))
            out.write(payload)
            out.flush()
        } catch (_: Throwable) {
        } finally {
            try { sock.close() } catch (_: Throwable) { }
        }
    }

    private fun enqueueJsCmd(rawJson: String): String? {
        val req = try { JSONObject(if (rawJson.length > 0) rawJson else "{}") } catch (_: Throwable) { JSONObject() }
        val id = testSeq.getAndIncrement()
        req.put("id", id)
        val cmd = TestCmd(id, req.toString(), CountDownLatch(1))
        synchronized(testLock) {
            testPending.put(id, cmd)
            testQueue.addLast(cmd)
            0
        }
        val ok = try { cmd.latch.await(8000L, TimeUnit.MILLISECONDS) } catch (_: Throwable) { false }
        if (!ok) {
            synchronized(testLock) {
                testPending.remove(id)
                testQueue.remove(cmd)
                0
            }
            return null
        }
        return cmd.reply
    }

    private fun readBridgeLogs(c: Context, tail: Int): String {
        val obj = JSONObject()
        try {
            val f = File(c.filesDir, JS_LOG)
            if (f.isFile) {
                val raw = read(f)
                val arr = (raw as java.lang.String).split("\\n")
                val start = if (arr.size > tail) arr.size - tail else 0
                val sb = java.lang.StringBuilder()
                var i = start
                while (i < arr.size) {
                    sb.append(arr[i]).append('\n')
                    i++
                }
                obj.put("jsLog", sb.toString())
            } else {
                obj.put("jsLog", "")
            }
        } catch (_: Throwable) { obj.put("jsLog", "") }
        try {
            val last = File(folder(c), LAST)
            obj.put("lastCrash", if (last.isFile) read(last) else "")
        } catch (_: Throwable) { obj.put("lastCrash", "") }
        return obj.put("ok", true).toString()
    }
}
