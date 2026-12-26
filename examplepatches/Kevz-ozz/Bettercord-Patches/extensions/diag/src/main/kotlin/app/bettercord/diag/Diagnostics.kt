@file:Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN", "DEPRECATION")

package app.bettercord.diag

import android.app.Activity
import android.app.ActivityManager
import android.app.ActivityOptions
import android.app.AlarmManager
import android.app.Application
import android.app.ApplicationExitInfo
import android.app.Dialog
import android.app.Fragment
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.pm.ApplicationInfo
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.AdaptiveIconDrawable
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
import android.provider.DocumentsContract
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
import org.json.JSONArray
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
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import java.util.regex.Pattern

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
    private const val LAB_BUILD = "lab85"
    private const val JS_LOG = "bettercord-log.txt"
    private const val BREADCRUMBS_FILE = "bettercord-breadcrumbs.json"
    private const val PHOENIX_DIAG = "phoenix_diag.txt"
    private const val LAST_AUTH_FILE = "bettercord-last-auth.txt"
    @Volatile private var phoenixSaved = false
    @Volatile private var settledSnapSaved = false
    private const val BOOT_GUARD = "boot-guard.txt"
    private const val SAFE_MODE = "safe-mode.flag"
    private const val BOOT_STABLE_MS = 20_000L
    private const val SAF_PREF = "bettercord_saf_prefs"
    private const val SAF_KEY_URI = "tree_uri"
    private const val SAF_REQ_TREE = 0xBC42
    private const val NOTIF_CH_MSG = "bettercord_force_msg"
    private const val NOTIF_CH_CALL = "bettercord_force_call"
    @Volatile private var pendingSafPromise: Promise? = null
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
    private val recording = AtomicBoolean(false)
    @Volatile private var restarting = false
    @Volatile private var showing = false
    @Volatile private var current: WeakReference<Activity>? = null
    private val main = Handler(Looper.getMainLooper())
    private val safeSeq = AtomicLong(1L)
    private val TOKEN_PATTERN = Pattern.compile("[A-Za-z0-9_\\-]{20,}\\.[A-Za-z0-9_\\-]{6}\\.[A-Za-z0-9_\\-]{20,}")
    private val QUERY_KEY_PATTERN = Pattern.compile("([?&](?:key|api_?key|token|auth)=)[^&\\s]+", Pattern.CASE_INSENSITIVE)
    private val BEARER_PATTERN = Pattern.compile("(Bearer\\s+)[A-Za-z0-9._\\-]{12,}", Pattern.CASE_INSENSITIVE)
    private val EMAIL_PATTERN = Pattern.compile("[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}")

    /** Right after Application.onCreate's super call. Any problem here leaves Discord exactly as it was. */
    @JvmStatic
    fun init(context: Context?) {
        try {
            val c = context?.applicationContext ?: context ?: return
            if (isRestartProcess(c)) return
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
        } catch (_: Throwable) { }
    }

    private class Catcher(private val next: Thread.UncaughtExceptionHandler?) : Thread.UncaughtExceptionHandler {
        override fun uncaughtException(thread: Thread, error: Throwable) {
            if (restarting) {
                Process.killProcess(Process.myPid())
                return
            }
            if (recording.compareAndSet(false, true)) {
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
            try {
                val cls = (activity.javaClass.name as java.lang.String).toLowerCase(Locale.US) as String
                val isPhoenixAct = (cls as java.lang.String).indexOf("nativeapp") >= 0 ||
                    (cls as java.lang.String).indexOf("phoenix") >= 0
                if (!phoenixSaved && isPhoenixAct) {
                    phoenixSaved = true
                    val ref = WeakReference(activity)
                    main.postDelayed(object : Runnable {
                        override fun run() {
                            val act = ref.get() ?: return
                            val c = app ?: act.applicationContext ?: return
                            Thread(object : Runnable {
                                override fun run() { savePhoenixSnapshot(c, act) }
                            }, "bettercord-phoenix-snap").start()
                        }
                    }, 2000L)
                }
                if (!settledSnapSaved && (isPhoenixAct || (cls as java.lang.String).indexOf("mainactivity") >= 0)) {
                    settledSnapSaved = true
                    val ref = WeakReference(activity)
                    main.postDelayed(object : Runnable {
                        override fun run() {
                            val act = ref.get() ?: return
                            val c = app ?: act.applicationContext ?: return
                            Thread(object : Runnable {
                                override fun run() { savePhoenixSnapshot(c, act) }
                            }, "bettercord-phoenix-snap-settled").start()
                        }
                    }, 6000L)
                }
            } catch (_: Throwable) { }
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
        val ctx = app
        if (ctx != null) breadcrumbs(out, ctx)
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
            val abi = if (android.os.Build.SUPPORTED_ABIS.isNotEmpty()) android.os.Build.SUPPORTED_ABIS[0] else "unknown"
            line(out, "Lab build", LAB_BUILD + " (pid=" + android.os.Process.myPid() + ", abi=" + abi + ", phoenixMode=" + phoenixSaved + ")")
        }
    }

    private fun section(out: java.lang.StringBuilder, title: String) {
        out.append("\n--- ").append(title).append(" ---\n")
    }

    private fun line(out: java.lang.StringBuilder, key: String, value: Any?) {
        out.append(key).append(": ").append(value?.toString() ?: "unknown").append('\n')
    }

    /** Everything about the phone, Discord and Bettercord that can matter: shared by crash reports and Bettercord's log export. */
    private fun optBool(opts: JSONObject?, key: String, def: Boolean): Boolean = if (opts == null || !opts.has(key)) def else opts.optBoolean(key, def)

    private fun details(out: java.lang.StringBuilder, opts: JSONObject? = null) {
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
        if (optBool(opts, "device", true)) {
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
        }
        if (optBool(opts, "memory", true)) {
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
        }
        if (optBool(opts, "settings", true)) {
            section(out, "Bettercord settings")
            out.append(bettercordSettings(c))
        }
        if (optBool(opts, "debugLog", true)) {
            section(out, "Bettercord debug log")
            out.append(logText(c))
        }
        phoenix(out, c)
    }

    private fun phoenix(out: java.lang.StringBuilder, c: Context) {
        section(out, "Phoenix")
        buildPhoenixSnapshot(out, c, current?.get())
        try {
            val saved = File(folder(c), PHOENIX_DIAG)
            if (saved.isFile && saved.length() > 0L) {
                section(out, "Last Phoenix Session")
                out.append(cap(read(saved), 24 * 1024))
                if (out.length > 0 && out.get(out.length - 1) != '\n') out.append('\n')
            }
        } catch (_: Throwable) { }
        try {
            val primary = File(c.filesDir, LAST_AUTH_FILE)
            val authFile = if (primary.isFile && primary.length() > 0L) primary else File(folder(c), LAST_AUTH_FILE)
            if (authFile.isFile && authFile.length() > 0L) {
                section(out, "Last Auth / Logout Event")
                out.append(cap(read(authFile), 4 * 1024))
                if (out.length > 0 && out.get(out.length - 1) != '\n') out.append('\n')
            }
        } catch (_: Throwable) { }
    }

    private fun savePhoenixSnapshot(c: Context, activity: Activity) {
        try {
            val sb = java.lang.StringBuilder(8192)
            line(sb, "Captured", stamp(System.currentTimeMillis()) + " (" + zone() + ")")
            buildPhoenixSnapshot(sb, c, activity)
            write(File(folder(c), PHOENIX_DIAG), cap(sb.toString(), 24 * 1024))
        } catch (err: Throwable) {
            try {
                write(File(folder(c), PHOENIX_DIAG), "Captured: " + stamp(System.currentTimeMillis()) + "\nError: " + (err.message ?: err.toString()) + "\n")
            } catch (_: Throwable) { }
        }
    }

    private fun buildPhoenixSnapshot(out: java.lang.StringBuilder, c: Context, activity: Activity?) {
        try {
            line(out, "Activity", if (activity != null) activity.javaClass.name else "(none)")
            val buildKind = try {
                val ai = c.packageManager.getApplicationInfo(c.packageName, android.content.pm.PackageManager.GET_META_DATA)
                ai.metaData?.get("com.discord.phoenix.build_kind")?.toString() ?: "(missing)"
            } catch (_: Throwable) { "(unavailable)" }
            line(out, "phoenix.build_kind", buildKind)
            val mainPhoenixState = try {
                val cn = android.content.ComponentName(c.packageName, "com.discord.main.MainPhoenix")
                when (c.packageManager.getComponentEnabledSetting(cn)) {
                    android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DEFAULT -> "DEFAULT"
                    android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> "ENABLED"
                    android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED -> "DISABLED"
                    android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER -> "DISABLED_USER"
                    android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED_UNTIL_USED -> "DISABLED_UNTIL_USED"
                    else -> "UNKNOWN"
                }
            } catch (_: Throwable) { "(unavailable)" }
            line(out, "activity-alias:com.discord.main.MainPhoenix", mainPhoenixState)
            val prefMatches = java.util.TreeSet<String>()
            val keyPat = Pattern.compile("name=\"([^\"]+)\"")
            val hitPat = Pattern.compile("phoenix|fat_client|nativeapp", Pattern.CASE_INSENSITIVE)
            val unhealthyPat = Pattern.compile("name=\"unhealthy_phoenix_launches\"[^>]*?(?:value=\"([^\"]*)\"|>([^<]*)<)")
            var unhealthyPhoenix = "(not set)"
            var prefsTruncated = false
            try {
                val dir = File(c.applicationInfo.dataDir, "shared_prefs")
                val files = dir.listFiles()
                if (files != null) {
                    val ordered = java.util.ArrayList<File>(files.size)
                    for (f in files) if (f.isFile && hitPat.matcher(f.name).find()) ordered.add(f)
                    for (f in files) if (f.isFile && !hitPat.matcher(f.name).find()) ordered.add(f)
                    for (f in ordered) {
                        val fname = f.name
                        if (hitPat.matcher(fname).find()) prefMatches.add(fname)
                        if (f.length() > 512 * 1024L) { prefsTruncated = true; continue }
                        val reader = BufferedReader(InputStreamReader(FileInputStream(f), StandardCharsets.UTF_8))
                        try {
                            var ln = reader.readLine()
                            var count = 0
                            while (ln != null && count < 2000) {
                                if (prefMatches.size < 40) {
                                    val m = keyPat.matcher(ln)
                                    if (m.find()) {
                                        val k = m.group(1)
                                        if (k != null && hitPat.matcher(k).find()) {
                                            prefMatches.add(fname + ":" + k)
                                        }
                                    }
                                } else {
                                    prefsTruncated = true
                                }
                                if (unhealthyPhoenix == "(not set)") {
                                    val um = unhealthyPat.matcher(ln)
                                    if (um.find()) {
                                        val v = um.group(1) ?: um.group(2) ?: ""
                                        if (v.isNotEmpty()) unhealthyPhoenix = v + " (" + fname + ")"
                                    }
                                }
                                ln = reader.readLine()
                                count++
                            }
                            if (ln != null) prefsTruncated = true
                        } finally {
                            try { reader.close() } catch (_: Throwable) { }
                        }
                    }
                }
            } catch (_: Throwable) { }
            line(out, "unhealthy_phoenix_launches", if (unhealthyPhoenix == "(not set)" && prefsTruncated) "(not set; scan truncated)" else unhealthyPhoenix)
            val prefsSummary = if (prefMatches.size > 0) TextUtils.join(", ", prefMatches) + (if (prefsTruncated) " [truncated]" else "") else if (prefsTruncated) "(none; scan truncated)" else "(none)"
            line(out, "Prefs keys (redacted)", prefsSummary)

            val soSet = java.util.TreeSet<String>()
            val soPat = Pattern.compile("discord|discore|phoenix|hermes|reactnative|librn|libapp|worklets|jsi|rive|rust|leyline|folly|reanimated", Pattern.CASE_INSENSITIVE)
            try {
                val maps = BufferedReader(InputStreamReader(FileInputStream(File("/proc/self/maps")), StandardCharsets.UTF_8))
                try {
                    var ln = maps.readLine()
                    while (ln != null) {
                        if ((ln as java.lang.String).indexOf(".so") >= 0) {
                            val slash = (ln as java.lang.String).lastIndexOf(47)
                            val base = if (slash >= 0) ln.substring(slash + 1) else ln
                            val end = (base as java.lang.String).indexOf(32)
                            val name = if (end > 0) base.substring(0, end) else base
                            if ((name as java.lang.String).indexOf(".so") >= 0 && soPat.matcher(name).find()) soSet.add(name)
                        }
                        ln = maps.readLine()
                    }
                } finally {
                    try { maps.close() } catch (_: Throwable) { }
                }
            } catch (_: Throwable) { }
            val soList = ArrayList<String>(soSet)
            val soShown = if (soList.size > 60) soList.subList(0, 60) else soList
            val soText = if (soShown.size > 0) TextUtils.join(", ", soShown) + (if (soList.size > 60) " (+" + (soList.size - 60) + " more)" else "") else "(none)"
            line(out, "Loaded native libs", soText)

            val viewLines = ArrayList<String>()
            if (activity != null && !activity.isFinishing && !activity.isDestroyed) {
                val done = CountDownLatch(1)
                main.post(object : Runnable {
                    override fun run() {
                        try {
                            val root = activity.window?.decorView
                            if (root != null) walkViews(root, 0, 2, viewLines)
                        } catch (_: Throwable) { }
                        done.countDown()
                    }
                })
                try { done.await(400L, TimeUnit.MILLISECONDS) } catch (_: Throwable) { }
            }
            line(out, "View hierarchy (depth<=2)", if (viewLines.size > 0) TextUtils.join(" | ", viewLines) else "(unavailable)")
        } catch (err: Throwable) {
            line(out, "Error", err.message ?: err.toString())
        }
    }

    private fun walkViews(v: View, depth: Int, maxDepth: Int, out: ArrayList<String>) {
        if (out.size >= 40) return
        val indent = if (depth == 0) "" else if (depth == 1) ">" else ">>"
        out.add(indent + v.javaClass.name)
        if (depth >= maxDepth || v !is ViewGroup) return
        val n = v.childCount
        var i = 0
        while (i < n && out.size < 40) {
            val child = v.getChildAt(i)
            if (child != null) walkViews(child, depth + 1, maxDepth, out)
            i++
        }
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

    private fun scrubSecrets(raw: String): String {
        if (raw.length == 0) return raw
        var s = TOKEN_PATTERN.matcher(raw).replaceAll("[redacted-token]")
        s = QUERY_KEY_PATTERN.matcher(s).replaceAll("$1[redacted]")
        s = BEARER_PATTERN.matcher(s).replaceAll("$1[redacted]")
        s = EMAIL_PATTERN.matcher(s).replaceAll("[redacted-email]")
        return s
    }

    /** Discord's own lines from Android's log. An app can only ever read the lines from its own user id. */
    private fun logcat(lines: Int, onlyThisProcess: Boolean): String {
        val args = java.util.ArrayList<String>()
        args.add("logcat"); args.add("-d"); args.add("-v"); args.add("threadtime"); args.add("-b"); args.add("main,system,crash")
        args.add("-t"); args.add(lines.toString())
        if (onlyThisProcess) { args.add("--pid"); args.add(Process.myPid().toString()) }
        return scrubSecrets(run(args.toArray(arrayOfNulls<String>(0)), 2 * 1024 * 1024))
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
        try {
            readAll(p.inputStream, limit)
        } finally {
            try { p.inputStream.close() } catch (_: Throwable) { }
            try { p.errorStream.close() } catch (_: Throwable) { }
            try { p.outputStream.close() } catch (_: Throwable) { }
            try { p.destroy() } catch (_: Throwable) { }
        }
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
            if (!list.isEmpty() || newest > seen) {
                write(seenFile, java.lang.Long.toString(newest))
            }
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
        if (file.isFile && file.length() < 4 * 1024 * 1024) readAll(java.io.FileInputStream(file), 4 * 1024 * 1024) else null
    } catch (_: Throwable) { null }

    private fun crashScreenSetting(c: Context): Boolean {
        val text = prefs(c) ?: return true
        return try {
            JSONObject(text).optBoolean("crashScreen", true)
        } catch (_: Throwable) {
            (text as java.lang.String).indexOf("\"crashScreen\":false") < 0
        }
    }

    /** Which Bettercord features are on and how they're set. Never sign-ins, tokens, accounts, keys or anything private. */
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
                    lower.indexOf("ids") >= 0 || lower.indexOf("grant") >= 0 || lower.indexOf("seen") >= 0 || lower.indexOf("users") >= 0 ||
                    lower.indexOf("key") >= 0 || lower.indexOf("secret") >= 0 || lower.indexOf("password") >= 0 ||
                    lower.indexOf("endpoint") >= 0 || lower.indexOf("url") >= 0 || lower.indexOf("prompt") >= 0 ||
                    lower.indexOf("device") >= 0 || lower.indexOf("map") >= 0 || lower.indexOf("words") >= 0 ||
                    lower.indexOf("uri") >= 0 || lower.indexOf("preset") >= 0)) continue
                if (value is Boolean) { if (value) { if (on.length > 0) on.append(", "); on.append(key) } }
                else if (value is Number || (value is String && value.length <= 60)) {
                    if (options.length > 0) options.append(", ")
                    options.append(key).append('=').append(scrubSecrets(value.toString()))
                }
            }
            "On: " + (if (on.length > 0) on.toString() else "nothing") + "\nOptions: " + options + "\n"
        } catch (error: Throwable) { "(couldn't read the settings file: " + error + ")\n" }
    }

    private fun logText(c: Context): String = try {
        val file = File(c.filesDir, JS_LOG)
        if (file.isFile && file.length() > 0) {
            val raw = cap(read(file), 400 * 1024)
            logFreshness(raw) + raw + "\n"
        } else "(Debug logging is off, or nothing was recorded yet)\n"
    } catch (_: Throwable) { "(unavailable)\n" }

    private fun logFreshness(raw: String): String {
        val r = raw as java.lang.String
        val nl = r.indexOf(10)
        val firstLine = (if (nl > 0) raw.substring(0, nl) else raw) as java.lang.String
        val isCurrent = firstLine.indexOf("0.0.14-$LAB_BUILD ") >= 0 || firstLine.indexOf("+$LAB_BUILD ") >= 0
        return if (isCurrent) "[FRESH: matches $LAB_BUILD, pid=" + android.os.Process.myPid() + "]\n"
        else "[STALE: different build than $LAB_BUILD, pid=" + android.os.Process.myPid() + "]\n"
    }

    private fun breadcrumbs(out: java.lang.StringBuilder, c: Context) {
        section(out, "JS crash breadcrumbs")
        try {
            val f = File(c.filesDir, BREADCRUMBS_FILE)
            if (f.isFile && f.length() > 0L && f.length() < 16 * 1024L) {
                val j = JSONObject(read(f))
                val build = j.optString("labBuild", "")
                val tag = if (build == LAB_BUILD) "FRESH" else "STALE ($build != $LAB_BUILD)"
                line(out, "Build", "$tag")
                line(out, "lastAction", j.optString("lastAction", "(none)"))
                line(out, "lastTimer", j.optString("lastTimer", "(none)"))
                line(out, "lastModuleProbe", j.optString("lastModuleProbe", "(none)"))
                line(out, "lastPatchCallback", j.optString("lastPatchCallback", "(none)"))
                val at = j.optLong("at", 0L)
                if (at > 0L) line(out, "Updated", stamp(at) + " (" + zone() + ")")
            } else {
                out.append("(none recorded yet)\n")
            }
        } catch (_: Throwable) {
            out.append("(unavailable)\n")
        }
    }

    private fun bettercordRevision(c: Context): String = try {
        val j = JSONObject(readAll(c.assets.open("bettercord/injection.json"), 4096))
        val rev = j.optString("revision", "unknown")
        val lab = j.optString("labBuild", "")
        if (lab.isNotEmpty()) "$rev+$lab" else rev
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
    private fun hasAny(line: String, tokens: Array<String>): Boolean {
        val j = line as java.lang.String
        var i = 0
        while (i < tokens.size) {
            if (j.indexOf(tokens[i]) >= 0) return true
            i++
        }
        return false
    }

    private fun filterLogcat(raw: String, bettercordOnly: Boolean, filterNoise: Boolean): String {
        if (raw.length == 0 || (!bettercordOnly && !filterNoise)) return raw
        val out = java.lang.StringBuilder(raw.length)
        val noise = arrayOf("Kumiho-Kumiho:", "AdrenoVK-0", "CCodec", "VRI[", "PlayCore", "BufferQueueProducer", "SurfaceFlinger", "libEGL", "InsetsController", "ImeTracker", "setRequestedFrameRate", "Draw requested for a non-attached controller", "Metric Monitor", "PlayAssetDelivery")
        val bcTags = arrayOf("bettercord", "Bettercord", "ReactNativeJS", "Hermes", "AndroidRuntime", "FATAL EXCEPTION", "BETTERCORD_", "quests.web")
        val lines = (raw as java.lang.String).split("\n")
        var i = 0
        while (i < lines.size) {
            val ln = lines[i]
            if (filterNoise && hasAny(ln, noise)) { i++; continue }
            if (bettercordOnly && !hasAny(ln, bcTags)) { i++; continue }
            out.append(ln).append('\n')
            i++
        }
        return out.toString()
    }

    private fun troubleshootingReport(arg: String? = null): String {
        val opts = try { if (arg != null && arg.length > 0) JSONObject(arg) else null } catch (_: Throwable) { null }
        val out = java.lang.StringBuilder(128 * 1024)
        header(out, "Troubleshooting report")
        details(out, opts)
        if (optBool(opts, "threads", true)) threads(out, null)
        val bcCtx = app
        if (bcCtx != null) breadcrumbs(out, bcCtx)
        if (optBool(opts, "logcat", true)) {
            val bcOnly = optBool(opts, "logcatBettercordOnly", false)
            val stripNoise = optBool(opts, "logcatFilterNoise", true)
            section(out, if (bcOnly) "Logcat (Bettercord-only, filtered)" else if (stripNoise) "Logcat (this process, noise-filtered)" else "Logcat (this process, last 5000 lines)")
            val log = squeeze(filterLogcat(logcat(5000, true), bcOnly, stripNoise))
            out.append(if (log.length > 0) log else "(no matching logcat lines)\n")
        }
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
            if (!preview) {
                try { File(folder(activity), PENDING).delete() } catch (_: Throwable) { }
            }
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
        var uri: Uri? = null
        return try {
            val name = "bettercord-crash-" + SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date()) + ".txt"
            val values = ContentValues()
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, name)
            values.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain")
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            uri = c.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return null
            val out = c.contentResolver.openOutputStream(uri)
            if (out == null) {
                try { c.contentResolver.delete(uri, null, null) } catch (_: Throwable) { }
                return null
            }
            try { out.write((report as java.lang.String).getBytes(StandardCharsets.UTF_8)) } finally { out.close() }
            name
        } catch (_: Throwable) {
            if (uri != null) try { c.contentResolver.delete(uri, null, null) } catch (_: Throwable) { }
            null
        }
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
                try { promise.resolve(troubleshootingReport(argument)) } catch (error: Throwable) { promise.reject("BETTERCORD_DIAG", error.toString()) }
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
            "lock:on" -> { BettercordLock.setEnabled(c, true); promise.resolve("ok") }
            "lock:off" -> { BettercordLock.setEnabled(c, false); promise.resolve("ok") }
            "lock:timeout" -> {
                val sec = try { java.lang.Integer.parseInt(argument ?: "60") } catch (_: Throwable) { 60 }
                BettercordLock.setTimeoutSec(c, sec)
                promise.resolve("ok")
            }
            "lock:status" -> {
                val obj = JSONObject()
                    .put("perm", BettercordLock.hasBiometricPermission(c))
                    .put("secure", BettercordLock.isDeviceSecure(c))
                    .put("enabled", BettercordLock.isEnabled(c))
                    .put("timeoutSec", BettercordLock.getTimeoutSec(c))
                promise.resolve(obj.toString())
            }
            "lock:background" -> { BettercordLock.onBackground(); promise.resolve("ok") }
            "lock:check" -> main.post(object : Runnable { override fun run() {
                if (!BettercordLock.needsAuth(c)) { promise.resolve("skip"); return }
                val activity = current?.get()
                if (activity == null) { promise.resolve("no_activity"); return }
                BettercordLock.prompt(activity, "Unlock Bettercord", "Verify to continue", object : BettercordLock.AuthCallback {
                    override fun onResult(ok: Boolean, reason: String) {
                        promise.resolve(if (ok) "ok" else "denied:" + reason)
                    }
                })
            } })
            "lock:prompt" -> main.post(object : Runnable { override fun run() {
                val activity = current?.get()
                if (activity == null) { promise.resolve("no_activity"); return }
                BettercordLock.prompt(activity, "Unlock Bettercord", "Verify to continue", object : BettercordLock.AuthCallback {
                    override fun onResult(ok: Boolean, reason: String) {
                        promise.resolve(if (ok) "ok" else "denied:" + reason)
                    }
                })
            } })
            "dsp:set" -> { BettercordVoiceDsp.setConfig(c, true, argument ?: "off", 1.0); promise.resolve("ok") }
            "dsp:clear" -> { BettercordVoiceDsp.setConfig(c, false, "off", 1.0); promise.resolve("ok") }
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
                if (argument != null && argument.length > 1) {
                    val saved = flushPrefsSync(c, argument)
                    if (!saved) {
                        promise.reject("BETTERCORD_SAVE", "Could not persist settings before restart")
                        return true
                    }
                }
                try { File(folder(c), BOOT_GUARD).delete() } catch (_: Throwable) { }
                promise.resolve("ok")
                main.postDelayed(object : Runnable { override fun run() { restartApp(c) } }, 80L)
            }
            "trim" -> Thread(object : Runnable { override fun run() {
                try { promise.resolve(trimMemory(c)) } catch (error: Throwable) { promise.reject("BETTERCORD_DIAG", error.toString()) }
            } }, "bettercord-trim").start()
            "cacheStats" -> Thread(object : Runnable { override fun run() {
                try { promise.resolve(cacheStatsJson(c)) } catch (error: Throwable) { promise.reject("BETTERCORD_DIAG", error.toString()) }
            } }, "bettercord-cache-stats").start()
            "clearCache" -> Thread(object : Runnable { override fun run() {
                try { promise.resolve(clearDiskCache(c)) } catch (error: Throwable) { promise.reject("BETTERCORD_DIAG", error.toString()) }
            } }, "bettercord-clear-cache").start()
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
            "notify:status" -> {
                try { promise.resolve(notifyStatus(c)) } catch (error: Throwable) { promise.reject("BETTERCORD_NOTIFY", error.toString()) }
            }
            "notify:post" -> Thread(object : Runnable { override fun run() {
                try { promise.resolve(postForcedNotification(c, argument ?: "{}")) } catch (error: Throwable) { promise.reject("BETTERCORD_NOTIFY", error.toString()) }
            } }, "bettercord-notify").start()
            "notify:cancel" -> {
                try { promise.resolve(cancelForcedNotification(c, argument ?: "{}")) } catch (error: Throwable) { promise.reject("BETTERCORD_NOTIFY", error.toString()) }
            }
            "saf:status" -> {
                try { promise.resolve(safStatus(c)) } catch (error: Throwable) { promise.reject("BETTERCORD_SAF", error.toString()) }
            }
            "saf:clear" -> {
                try { promise.resolve(safClear(c)) } catch (error: Throwable) { promise.reject("BETTERCORD_SAF", error.toString()) }
            }
            "saf:pickTree" -> {
                main.post(object : Runnable { override fun run() {
                    val act = current?.get()
                    if (act == null || act.isFinishing || act.isDestroyed) {
                        promise.reject("BETTERCORD_SAF", "No active screen")
                    } else {
                        launchSafTreePicker(act, promise)
                    }
                } })
            }
            "saf:list" -> Thread(object : Runnable { override fun run() {
                try { promise.resolve(safList(c, argument ?: "")) } catch (error: Throwable) { promise.reject("BETTERCORD_SAF", error.toString()) }
            } }, "bettercord-saf-list").start()
            "saf:readText" -> Thread(object : Runnable { override fun run() {
                try { promise.resolve(safReadText(c, argument ?: "{}")) } catch (error: Throwable) { promise.reject("BETTERCORD_SAF", error.toString()) }
            } }, "bettercord-saf-read").start()
            "saf:writeText" -> Thread(object : Runnable { override fun run() {
                try { promise.resolve(safWriteText(c, argument ?: "{}")) } catch (error: Throwable) { promise.reject("BETTERCORD_SAF", error.toString()) }
            } }, "bettercord-saf-write").start()
            "saf:copyFont" -> Thread(object : Runnable { override fun run() {
                try { promise.resolve(safCopyFont(c, argument ?: "{}")) } catch (error: Throwable) { promise.reject("BETTERCORD_SAF", error.toString()) }
            } }, "bettercord-saf-font").start()
            "ai:status" -> Thread(object : Runnable { override fun run() {
                try { promise.resolve(aiDeviceStatus(c)) } catch (error: Throwable) { promise.reject("BETTERCORD_AI", error.toString()) }
            } }, "bettercord-ai-status").start()
            "ai:nanoDownload" -> Thread(object : Runnable { override fun run() {
                try { promise.resolve(aiNanoInvoke(c, "startDownloadJson", null, 0f)) } catch (error: Throwable) { promise.reject("BETTERCORD_AI", error.toString()) }
            } }, "bettercord-ai-dl").start()
            "ai:nanoGenerate" -> Thread(object : Runnable { override fun run() {
                try {
                    val obj = try { JSONObject(argument ?: "{}") } catch (_: Throwable) { JSONObject() }
                    val prompt = obj.optString("prompt", "")
                    val sysPrompt = obj.optString("systemPrompt", "")
                    val temp = obj.optDouble("temperature", 0.25).toFloat()
                    val maxTok = obj.optInt("maxTokens", 0)
                    promise.resolve(aiNanoInvokeGen(c, prompt, sysPrompt, temp, maxTok))
                } catch (error: Throwable) { promise.reject("BETTERCORD_AI", error.toString()) }
            } }, "bettercord-ai-gen").start()
            "ai:localChat" -> Thread(object : Runnable { override fun run() {
                try { promise.resolve(aiLocalChatRequest(argument ?: "{}")) } catch (error: Throwable) { promise.reject("BETTERCORD_AI", error.toString()) }
            } }, "bettercord-ai-local").start()
            "ai:fetchModels" -> Thread(object : Runnable { override fun run() {
                try { promise.resolve(aiFetchLocalModels(argument ?: "{}")) } catch (error: Throwable) { promise.reject("BETTERCORD_AI", error.toString()) }
            } }, "bettercord-ai-models").start()
            else -> promise.reject("BETTERCORD_DIAG", "Unknown request")
        }
        return true
    }

    private fun isRestartProcess(c: Context): Boolean {
        return try {
            val proc = if (Build.VERSION.SDK_INT >= 28) Application.getProcessName() else {
                val raw = read(File("/proc/self/cmdline"))
                var end = 0
                while (end < raw.length && raw[end] != '\u0000') end++
                raw.substring(0, end)
            }
            (proc as java.lang.String).endsWith(":bettercord_restart")
        } catch (_: Throwable) { false }
    }

    private fun writeAtomicSync(target: File, text: String): Boolean {
        val bytes = (text as java.lang.String).getBytes(StandardCharsets.UTF_8)
        val tmp = File(target.parentFile, target.name + ".tmp")
        return try {
            val fos = java.io.FileOutputStream(tmp)
            try {
                fos.write(bytes)
                fos.flush()
                fos.fd.sync()
            } finally {
                fos.close()
            }
            if (target.exists() && !tmp.renameTo(target)) {
                val direct = java.io.FileOutputStream(target)
                try {
                    direct.write(bytes)
                    direct.flush()
                    direct.fd.sync()
                } finally {
                    direct.close()
                }
                try { tmp.delete() } catch (_: Throwable) { }
            } else if (!target.exists() && !tmp.renameTo(target)) {
                return false
            }
            true
        } catch (_: Throwable) {
            try { tmp.delete() } catch (_: Throwable) { }
            false
        }
    }

    private fun flushPrefsSync(c: Context, rawJson: String): Boolean {
        return try {
            if (rawJson.length > 8 * 1024 * 1024) return false
            val validated = JSONObject(rawJson).toString()
            val dir = c.filesDir ?: return false
            if (!dir.isDirectory) dir.mkdirs()
            val primaryOk = writeAtomicSync(File(dir, PREFS), validated)
            writeAtomicSync(File(dir, PREFS + ".bak"), validated)
            writeAtomicSync(File(dir, "bettercord-settings.bak.json"), validated)
            primaryOk
        } catch (_: Throwable) {
            false
        }
    }

    @JvmStatic
    fun requestRestartFromExtension(context: Context?) {
        val c = app ?: context?.applicationContext ?: context ?: return
        try { File(folder(c), BOOT_GUARD).delete() } catch (_: Throwable) { }
        main.post(object : Runnable { override fun run() { restartApp(c) } })
    }

    private fun restartApp(c: Context) {
        restarting = true
        try { File(folder(c), BOOT_GUARD).delete() } catch (_: Throwable) { }
        try {
            val launch = c.packageManager.getLaunchIntentForPackage(c.packageName)
            val component = launch?.component
            val trampoline = Intent()
            trampoline.setClassName(c.packageName, "app.bettercord.diag.RestartActivity")
            trampoline.putExtra(RestartActivity.EXTRA_TARGET_PID, Process.myPid())
            trampoline.putExtra(RestartActivity.EXTRA_PACKAGE, c.packageName)
            if (component != null) trampoline.putExtra(RestartActivity.EXTRA_COMPONENT, component.className)
            trampoline.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION)
            if (c.packageManager.resolveActivity(trampoline, 0) != null) {
                val act = current?.get()
                if (act != null && !act.isFinishing && !act.isDestroyed) {
                    act.startActivity(trampoline)
                    try { act.overridePendingTransition(0, 0) } catch (_: Throwable) { }
                } else {
                    c.startActivity(trampoline)
                }
                // Safety net only if :bettercord_restart was unable to terminate us within 1.5s.
                main.postDelayed(object : Runnable { override fun run() {
                    try { Process.killProcess(Process.myPid()) } catch (_: Throwable) { }
                } }, 1500L)
                return
            }

            // Fallback when RestartActivity is not in the manifest: launch directly from live foreground Activity.
            val restartIntent = if (component != null) Intent.makeRestartActivityTask(component) else launch
            if (restartIntent != null) {
                restartIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                val act = current?.get()
                var foregroundStarted = false
                if (act != null && !act.isFinishing && !act.isDestroyed) {
                    try {
                        act.startActivity(restartIntent)
                        foregroundStarted = true
                    } catch (_: Throwable) { }
                }
                if (!foregroundStarted) {
                    val flags = PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_CANCEL_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    val opts = if (Build.VERSION.SDK_INT >= 34) {
                        try {
                            val ao = ActivityOptions.makeBasic()
                            ao.javaClass.getMethod("setPendingIntentBackgroundActivityStartMode", Int::class.javaPrimitiveType).invoke(ao, 1)
                            ao.toBundle()
                        } catch (_: Throwable) { null }
                    } else null
                    val pi = if (opts != null && Build.VERSION.SDK_INT >= 16) {
                        PendingIntent.getActivity(c, 0xBC01, restartIntent, flags, opts)
                    } else {
                        PendingIntent.getActivity(c, 0xBC01, restartIntent, flags)
                    }
                    val am = c.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
                    if (am != null && pi != null) {
                        am.set(AlarmManager.ELAPSED_REALTIME_WAKEUP, android.os.SystemClock.elapsedRealtime() + 260L, pi)
                    } else {
                        c.startActivity(restartIntent)
                    }
                }
            }
        } catch (_: Throwable) { }
        try { current?.get()?.finishAffinity() } catch (_: Throwable) { }
        main.postDelayed(object : Runnable { override fun run() {
            try { Runtime.getRuntime().exit(0) } catch (_: Throwable) { }
        } }, 220L)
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
                try {
                    val fresco = Class.forName("com.facebook.drawee.backends.pipeline.Fresco")
                    val pipeline = fresco.getMethod("getImagePipeline").invoke(null)
                    if (pipeline != null) {
                        pipeline.javaClass.getMethod("clearMemoryCaches").invoke(pipeline)
                    }
                } catch (_: Throwable) {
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
                    val isOldEdit = (name as java.lang.String).startsWith("bettercord-edit-")
                    if (f.isFile && stale && (!(name as java.lang.String).startsWith("bettercord-") || isOldEdit)) {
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

    private fun dirSize(f: File?): Long {
        if (f == null || !f.exists()) return 0L
        if (f.isFile) return f.length()
        var total = 0L
        val children = f.listFiles() ?: return 0L
        var i = 0
        while (i < children.size) {
            total += dirSize(children[i])
            i++
        }
        return total
    }

    private fun cacheStatsJson(c: Context): String {
        val cacheBytes = dirSize(c.cacheDir)
        val extBytes = dirSize(c.externalCacheDir)
        val obj = JSONObject()
        obj.put("cacheBytes", cacheBytes)
        obj.put("externalCacheBytes", extBytes)
        obj.put("totalBytes", cacheBytes + extBytes)
        return obj.toString()
    }

    private fun cleanCacheDir(dir: File?) {
        val files = dir?.listFiles() ?: return
        var i = 0
        while (i < files.size) {
            val f = files[i]
            val name = f.name
            if (!(name as java.lang.String).startsWith("bettercord-")) {
                if (f.isDirectory) {
                    cleanCacheDir(f)
                }
                val deleted = try { f.delete() } catch (_: Throwable) { false }
                if (deleted) { /* ok */ }
            }
            i++
        }
    }

    private fun clearDiskCache(c: Context): String {
        val before = dirSize(c.cacheDir) + dirSize(c.externalCacheDir)
        try {
            val fresco = Class.forName("com.facebook.drawee.backends.pipeline.Fresco")
            val pipeline = fresco.getMethod("getImagePipeline").invoke(null)
            if (pipeline != null) {
                pipeline.javaClass.getMethod("clearCaches").invoke(pipeline)
            }
        } catch (_: Throwable) {
        }
        cleanCacheDir(c.cacheDir)
        cleanCacheDir(c.externalCacheDir)
        val after = dirSize(c.cacheDir) + dirSize(c.externalCacheDir)
        val obj = JSONObject()
        obj.put("beforeBytes", before)
        obj.put("afterBytes", after)
        obj.put("freedBytes", if (before > after) before - after else 0L)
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
            val fgsManager = Class.forName("qe.c")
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
                if (n < 0) break
                if (n == 0) continue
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
            val safeKey = if (extraKey != null) (extraKey as java.lang.String).replaceAll("[\\r\\n\"\\\\]+", "_") else null
            val safeField = (fileField as java.lang.String).replaceAll("[\\r\\n\"\\\\]+", "_")
            val safeFile = (fileName as java.lang.String).replaceAll("[\\r\\n\"\\\\]+", "_")
            val safeMime = (mime as java.lang.String).replaceAll("[\\r\\n]+", "")
            val sb = java.lang.StringBuilder()
            if (safeKey != null && extraVal != null) {
                sb.append("--").append(boundary).append("\r\n")
                sb.append("Content-Disposition: form-data; name=\"").append(safeKey).append("\"\r\n\r\n")
                sb.append(extraVal).append("\r\n")
            }
            sb.append("--").append(boundary).append("\r\n")
            sb.append("Content-Disposition: form-data; name=\"").append(safeField)
                .append("\"; filename=\"").append(safeFile).append("\"\r\n")
            sb.append("Content-Type: ").append(safeMime).append("\r\n\r\n")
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

    // ---------------------------------------------------------------- forced mobile notifications (#35)

    private fun ensureNotifChannels(c: Context): NotificationManager? {
        val mgr = c.getSystemService(NotificationManager::class.java) ?: return null
        if (Build.VERSION.SDK_INT >= 26) {
            if (mgr.getNotificationChannel(NOTIF_CH_MSG) == null) {
                val ch = NotificationChannel(NOTIF_CH_MSG, "Forced Message Alerts", NotificationManager.IMPORTANCE_HIGH)
                ch.description = "Mobile alerts triggered locally when desktop sessions are active"
                ch.enableVibration(true)
                mgr.createNotificationChannel(ch)
            }
            if (mgr.getNotificationChannel(NOTIF_CH_CALL) == null) {
                val ch = NotificationChannel(NOTIF_CH_CALL, "Forced Call Alerts", NotificationManager.IMPORTANCE_HIGH)
                ch.description = "Incoming call alerts triggered locally when desktop sessions are active"
                ch.enableVibration(true)
                mgr.createNotificationChannel(ch)
            }
        }
        return mgr
    }

    private fun notifyStatus(c: Context): String {
        val perm = if (Build.VERSION.SDK_INT >= 33) hasPerm(c, "android.permission.POST_NOTIFICATIONS") else true
        val mgr = ensureNotifChannels(c)
        return JSONObject()
            .put("ok", true)
            .put("postNotifications", perm)
            .put("sdkInt", Build.VERSION.SDK_INT)
            .put("channelsReady", mgr != null)
            .toString()
    }

    private fun postForcedNotification(c: Context, rawArg: String): String {
        val obj = try { JSONObject(rawArg) } catch (_: Throwable) { JSONObject() }
        val mgr = ensureNotifChannels(c) ?: return JSONObject().put("ok", false).put("error", "No NotificationManager").toString()
        if (Build.VERSION.SDK_INT >= 33 && !hasPerm(c, "android.permission.POST_NOTIFICATIONS")) {
            return JSONObject().put("ok", false).put("error", "POST_NOTIFICATIONS missing").toString()
        }
        val kind = obj.optString("kind", "message")
        val isCall = (kind as java.lang.String).equals("call")
        val chId = if (isCall) NOTIF_CH_CALL else NOTIF_CH_MSG
        val title = obj.optString("title", if (isCall) "Incoming call" else "New message")
        val body = obj.optString("body", "")
        val sub = obj.optString("subText", "")
        val tagKey = obj.optString("tag", "msg")
        val nid = obj.optInt("id", (tagKey.hashCode() and 0x7fffffff) % 90000 + 7000)

        var intent: Intent? = null
        val link = obj.optString("deepLink", "")
        if (link.length > 0) {
            try {
                val v = Intent(Intent.ACTION_VIEW, Uri.parse(link)).setPackage(c.packageName)
                if (v.resolveActivity(c.packageManager) != null) intent = v
            } catch (_: Throwable) { }
        }
        if (intent == null) intent = c.packageManager.getLaunchIntentForPackage(c.packageName) ?: Intent()
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val pi = PendingIntent.getActivity(c, nid, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

        val b = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(c, chId) else Notification.Builder(c)
        val notifRes = try { c.resources.getIdentifier("ic_notification_24dp", "drawable", c.packageName) } catch (_: Throwable) { 0 }
        var smallIcon = if (notifRes != 0) notifRes else android.R.drawable.stat_notify_chat
        if (notifRes == 0) {
            val appIcon = c.applicationInfo?.icon ?: 0
            if (appIcon != 0) {
                val okIcon = try {
                    val d = c.getDrawable(appIcon)
                    !(Build.VERSION.SDK_INT >= 26 && d is AdaptiveIconDrawable)
                } catch (_: Throwable) { false }
                if (okIcon) smallIcon = appIcon
            }
        }
        b.setSmallIcon(smallIcon)
        b.setContentTitle(title)
        if (body.length > 0) {
            b.setContentText(body)
            b.setStyle(Notification.BigTextStyle().bigText(body))
        }
        if (sub.length > 0) b.setSubText(sub)
        b.setAutoCancel(true)
        b.setWhen(System.currentTimeMillis())
        b.setShowWhen(true)
        b.setContentIntent(pi)
        b.setCategory(if (isCall) Notification.CATEGORY_CALL else Notification.CATEGORY_MESSAGE)
        b.setVisibility(Notification.VISIBILITY_PUBLIC)
        @Suppress("DEPRECATION")
        if (Build.VERSION.SDK_INT < 26) b.setPriority(Notification.PRIORITY_HIGH)
        if (isCall) b.setOngoing(false)
        mgr.notify(tagKey, nid, b.build())
        return JSONObject().put("ok", true).put("id", nid).toString()
    }

    private fun cancelForcedNotification(c: Context, rawArg: String): String {
        val obj = try { JSONObject(rawArg) } catch (_: Throwable) { JSONObject() }
        val mgr = c.getSystemService(NotificationManager::class.java) ?: return JSONObject().put("ok", false).toString()
        val tagKey = obj.optString("tag", "msg")
        val nid = obj.optInt("id", (tagKey.hashCode() and 0x7fffffff) % 90000 + 7000)
        mgr.cancel(tagKey, nid)
        return JSONObject().put("ok", true).toString()
    }

    // ---------------------------------------------------------------- Storage Access Framework (#38, #43)

    private fun safTreeUri(c: Context): Uri? {
        val raw = try { c.getSharedPreferences(SAF_PREF, Context.MODE_PRIVATE).getString(SAF_KEY_URI, null) } catch (_: Throwable) { null }
        if (raw == null || raw.length == 0) return null
        return try { Uri.parse(raw) } catch (_: Throwable) { null }
    }

    private fun safNameForUri(c: Context, treeUri: Uri): String {
        try {
            val docId = DocumentsContract.getTreeDocumentId(treeUri)
            val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
            val cur = c.contentResolver.query(docUri, arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null, null)
            try {
                if (cur != null && cur.moveToFirst()) {
                    val v = cur.getString(0)
                    if (v != null && v.length > 0) return v
                }
            } finally { cur?.close() }
        } catch (_: Throwable) { }
        return treeUri.lastPathSegment ?: "Local Folder"
    }

    private fun safStatus(c: Context): String {
        val uri = safTreeUri(c) ?: return JSONObject().put("linked", false).put("name", "").toString()
        var valid = false
        try {
            val perms = c.contentResolver.persistedUriPermissions
            for (p in perms) {
                if (p.uri == uri && p.isReadPermission) { valid = true; break }
            }
        } catch (_: Throwable) { }
        if (!valid) return JSONObject().put("linked", false).put("name", "").toString()
        return JSONObject()
            .put("linked", true)
            .put("uri", uri.toString())
            .put("name", safNameForUri(c, uri))
            .toString()
    }

    private fun safClear(c: Context): String {
        val uri = safTreeUri(c)
        if (uri != null) {
            try { c.contentResolver.releasePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION) } catch (_: Throwable) { }
        }
        try { c.getSharedPreferences(SAF_PREF, Context.MODE_PRIVATE).edit().remove(SAF_KEY_URI).apply() } catch (_: Throwable) { }
        return JSONObject().put("ok", true).put("linked", false).toString()
    }

    @Suppress("DEPRECATION")
    class SafBridgeFragment : Fragment() {
        @Deprecated("Deprecated in Java")
        override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
            super.onActivityResult(requestCode, resultCode, data)
            if (requestCode != SAF_REQ_TREE) return
            val p = pendingSafPromise
            pendingSafPromise = null
            try { activity?.fragmentManager?.beginTransaction()?.remove(this)?.commitAllowingStateLoss() } catch (_: Throwable) { }
            if (p == null) return
            if (resultCode != Activity.RESULT_OK || data == null || data.data == null) {
                p.resolve(JSONObject().put("ok", false).put("cancelled", true).toString())
                return
            }
            val uri = data.data
            val ctx = activity?.applicationContext ?: context
            if (uri == null || ctx == null) {
                p.resolve(JSONObject().put("ok", false).put("cancelled", true).toString())
                return
            }
            try {
                val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                try { ctx.contentResolver.takePersistableUriPermission(uri, flags) }
                catch (_: Throwable) { ctx.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
                ctx.getSharedPreferences(SAF_PREF, Context.MODE_PRIVATE).edit().putString(SAF_KEY_URI, uri.toString()).apply()
                p.resolve(JSONObject().put("ok", true).put("linked", true).put("uri", uri.toString()).put("name", safNameForUri(ctx, uri)).toString())
            } catch (err: Throwable) {
                p.reject("BETTERCORD_SAF", err.message ?: err.toString())
            }
        }
    }

    private fun launchSafTreePicker(activity: Activity, promise: Promise) {
        val prev = pendingSafPromise
        if (prev != null) try { prev.resolve(JSONObject().put("ok", false).put("cancelled", true).toString()) } catch (_: Throwable) { }
        pendingSafPromise = promise
        try {
            val fm = activity.fragmentManager
            val existing = fm.findFragmentByTag("bettercord_saf")
            val frag = if (existing is SafBridgeFragment) existing else SafBridgeFragment().also {
                fm.beginTransaction().add(it, "bettercord_saf").commitAllowingStateLoss()
                fm.executePendingTransactions()
            }
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)
            intent.addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                    Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION or
                    Intent.FLAG_GRANT_PREFIX_URI_PERMISSION
            )
            frag.startActivityForResult(intent, SAF_REQ_TREE)
        } catch (err: Throwable) {
            pendingSafPromise = null
            promise.reject("BETTERCORD_SAF", err.message ?: err.toString())
        }
    }

    private fun safListChildren(c: Context, treeUri: Uri, parentDocId: String, prefix: String, out: JSONArray, depth: Int) {
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
        val cols = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
            DocumentsContract.Document.COLUMN_SIZE,
            DocumentsContract.Document.COLUMN_LAST_MODIFIED
        )
        val cur = c.contentResolver.query(childrenUri, cols, null, null, null) ?: return
        val dirs = java.util.ArrayList<String>()
        val dirNames = java.util.ArrayList<String>()
        try {
            while (cur.moveToNext() && out.length() < 250) {
                val docId = cur.getString(0) ?: continue
                val name = cur.getString(1) ?: continue
                val mime = cur.getString(2) ?: ""
                val size = cur.getLong(3)
                val mtime = cur.getLong(4)
                if ((mime as java.lang.String).equals(DocumentsContract.Document.MIME_TYPE_DIR)) {
                    if (depth == 0) {
                        val lower = (name as java.lang.String).toLowerCase(Locale.US)
                        if (lower == "themes" || lower == "fonts" || lower == "mods" || lower == "addons") {
                            dirs.add(docId)
                            dirNames.add(lower)
                        }
                    }
                    continue
                }
                val item = JSONObject()
                item.put("docId", docId)
                item.put("name", name)
                item.put("folder", prefix)
                item.put("mime", mime)
                item.put("size", size)
                item.put("lastModified", mtime)
                out.put(item)
            }
        } finally {
            cur.close()
        }
        var di = 0
        while (di < dirs.size && out.length() < 250) {
            safListChildren(c, treeUri, dirs[di], dirNames[di], out, depth + 1)
            di++
        }
    }

    private fun safList(c: Context, arg: String): String {
        val uri = safTreeUri(c) ?: return JSONObject().put("ok", false).put("linked", false).put("files", JSONArray()).toString()
        val arr = JSONArray()
        val rootDocId = DocumentsContract.getTreeDocumentId(uri)
        safListChildren(c, uri, rootDocId, "", arr, 0)
        return JSONObject()
            .put("ok", true)
            .put("linked", true)
            .put("name", safNameForUri(c, uri))
            .put("files", arr)
            .toString()
    }

    private fun safReadText(c: Context, rawArg: String): String {
        val uri = safTreeUri(c) ?: return JSONObject().put("ok", false).put("error", "No folder linked").toString()
        val obj = try { JSONObject(rawArg) } catch (_: Throwable) { JSONObject() }
        val docId = obj.optString("docId", "")
        if (docId.length == 0) return JSONObject().put("ok", false).put("error", "Missing docId").toString()
        val docUri = DocumentsContract.buildDocumentUriUsingTree(uri, docId)
        val inp = c.contentResolver.openInputStream(docUri) ?: return JSONObject().put("ok", false).put("error", "Cannot open file").toString()
        val out = ByteArrayOutputStream()
        var tooLarge = false
        try {
            val buf = ByteArray(8192)
            var total = 0
            while (true) {
                val n = inp.read(buf)
                if (n < 0) break
                if (n == 0) continue
                total += n
                if (total > 2 * 1024 * 1024) {
                    tooLarge = true
                    break
                }
                out.write(buf, 0, n)
            }
        } finally {
            inp.close()
        }
        if (tooLarge) return JSONObject().put("ok", false).put("error", "File too large (max 2 MB)").toString()
        return JSONObject().put("ok", true).put("text", String(out.toByteArray(), StandardCharsets.UTF_8)).toString()
    }

    private fun safFindOrCreateDir(c: Context, treeUri: Uri, parentDocId: String, name: String): String {
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
        val cur = c.contentResolver.query(childrenUri, arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME, DocumentsContract.Document.COLUMN_MIME_TYPE), null, null, null)
        if (cur != null) {
            try {
                while (cur.moveToNext()) {
                    val id = cur.getString(0) ?: continue
                    val dn = cur.getString(1) ?: continue
                    val mm = cur.getString(2) ?: ""
                    if ((mm as java.lang.String).equals(DocumentsContract.Document.MIME_TYPE_DIR) && (dn as java.lang.String).equalsIgnoreCase(name)) {
                        return id
                    }
                }
            } finally { cur.close() }
        }
        val parentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, parentDocId)
        val created = DocumentsContract.createDocument(c.contentResolver, parentUri, DocumentsContract.Document.MIME_TYPE_DIR, name)
            ?: return parentDocId
        return DocumentsContract.getDocumentId(created)
    }

    private fun safWriteText(c: Context, rawArg: String): String {
        val treeUri = safTreeUri(c) ?: return JSONObject().put("ok", false).put("error", "No folder linked").toString()
        val obj = try { JSONObject(rawArg) } catch (_: Throwable) { JSONObject() }
        val fileName = (obj.optString("name", "") as java.lang.String).trim()
        val subDir = (obj.optString("subDir", "") as java.lang.String).trim()
        val mime = obj.optString("mime", "application/json")
        val content = obj.optString("content", "")
        if (fileName.length == 0 || content.length > 2 * 1024 * 1024) {
            return JSONObject().put("ok", false).put("error", "Invalid write payload").toString()
        }
        var targetParentId = DocumentsContract.getTreeDocumentId(treeUri)
        if (subDir.length > 0) targetParentId = safFindOrCreateDir(c, treeUri, targetParentId, subDir)
        var targetDocUri: Uri? = null
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, targetParentId)
        val cur = c.contentResolver.query(childrenUri, arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null, null)
        if (cur != null) {
            try {
                while (cur.moveToNext()) {
                    val id = cur.getString(0) ?: continue
                    val dn = cur.getString(1) ?: continue
                    if ((dn as java.lang.String).equalsIgnoreCase(fileName)) {
                        targetDocUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, id)
                        break
                    }
                }
            } finally { cur.close() }
        }
        if (targetDocUri == null) {
            val parentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, targetParentId)
            targetDocUri = DocumentsContract.createDocument(c.contentResolver, parentUri, mime, fileName)
        }
        if (targetDocUri == null) return JSONObject().put("ok", false).put("error", "Could not create document").toString()
        val os = try {
            c.contentResolver.openOutputStream(targetDocUri, "wt")
        } catch (_: Throwable) {
            null
        } ?: try {
            c.contentResolver.openOutputStream(targetDocUri, "w")
        } catch (_: Throwable) {
            null
        } ?: try {
            c.contentResolver.openOutputStream(targetDocUri)
        } catch (_: Throwable) {
            null
        } ?: return JSONObject().put("ok", false).put("error", "Could not open stream").toString()
        try {
            os.write((content as java.lang.String).getBytes(StandardCharsets.UTF_8))
            os.flush()
        } finally {
            try { os.close() } catch (_: Throwable) { }
        }
        return JSONObject().put("ok", true).put("name", fileName).put("docId", DocumentsContract.getDocumentId(targetDocUri)).toString()
    }

    private fun safCopyFont(c: Context, rawArg: String): String {
        val treeUri = safTreeUri(c) ?: return JSONObject().put("ok", false).put("error", "No folder linked").toString()
        val obj = try { JSONObject(rawArg) } catch (_: Throwable) { JSONObject() }
        val docId = obj.optString("docId", "")
        val rawName = obj.optString("name", "custom.ttf")
        val safeName = (rawName as java.lang.String).replaceAll("[^A-Za-z0-9._-]", "_")
        if (docId.length == 0 || safeName.length == 0) return JSONObject().put("ok", false).put("error", "Missing font doc").toString()
        val extIdx = (safeName as java.lang.String).lastIndexOf(46)
        val ext = if (extIdx >= 0) (safeName.substring(extIdx) as java.lang.String).toLowerCase(Locale.US) else ".ttf"
        val validExt = if (ext == ".ttf" || ext == ".otf" || ext == ".ttc") ext else ".ttf"
        val oldFiles = c.cacheDir.listFiles()
        if (oldFiles != null) {
            var fi = 0
            while (fi < oldFiles.size) {
                val f = oldFiles[fi]
                if ((f.name as java.lang.String).startsWith("bettercord-saf-font")) try { f.delete() } catch (_: Throwable) { }
                fi++
            }
        }
        val dst = File(c.cacheDir, "bettercord-saf-font-" + System.currentTimeMillis() + "-" + safeSeq.incrementAndGet() + validExt)
        val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
        val inp = c.contentResolver.openInputStream(docUri) ?: return JSONObject().put("ok", false).put("error", "Cannot read font").toString()
        val os = FileOutputStream(dst)
        var total = 0L
        var tooLarge = false
        try {
            val buf = ByteArray(16384)
            while (true) {
                val n = inp.read(buf)
                if (n < 0) break
                if (n == 0) continue
                total += n
                if (total > 32L * 1024L * 1024L) {
                    tooLarge = true
                    break
                }
                os.write(buf, 0, n)
            }
            os.flush()
        } finally {
            try { inp.close() } catch (_: Throwable) { }
            try { os.close() } catch (_: Throwable) { }
        }
        if (tooLarge) {
            try { dst.delete() } catch (_: Throwable) { }
            return JSONObject().put("ok", false).put("error", "Font file too large (max 32 MB)").toString()
        }
        return JSONObject().put("ok", true).put("path", dst.absolutePath).put("name", safeName).put("size", total).toString()
    }

    // ---------------------------------------------------------------- on-device AI bridge & loopback detection

    private fun aiPkgInfo(c: Context, pkg: String): JSONObject {
        val out = JSONObject()
        try {
            val pi = c.packageManager.getPackageInfo(pkg, 0)
            val vn = pi.versionName ?: ""
            val ai = pi.applicationInfo
            val enabled = ai?.enabled ?: true
            val isSystem = ai != null && (ai.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val code = if (Build.VERSION.SDK_INT >= 28) pi.longVersionCode else pi.versionCode.toLong()
            val lower = (vn as java.lang.String).toLowerCase(Locale.US) as java.lang.String
            val isStub = !enabled || lower.contains("stub") || vn.length == 0 || vn == "0" || (isSystem && code <= 1L && (vn == "1.0" || vn == "1"))
            out.put("installed", true).put("enabled", enabled).put("version", vn).put("stub", isStub)
        } catch (_: Throwable) {
            out.put("installed", false).put("enabled", false).put("version", "").put("stub", false)
        }
        return out
    }

    private fun aiNanoInvokeGen(c: Context, prompt: String, systemPrompt: String, temperature: Float, maxTokens: Int): String {
        return try {
            val cls = Class.forName("app.bettercord.ai.GeminiNanoBridge")
            try {
                cls.getMethod(
                    "generateJson",
                    Context::class.java,
                    String::class.java,
                    String::class.java,
                    java.lang.Float.TYPE,
                    java.lang.Integer.TYPE
                ).invoke(null, c, prompt, systemPrompt, java.lang.Float.valueOf(temperature), java.lang.Integer.valueOf(maxTokens)) as? String ?: "{}"
            } catch (_: NoSuchMethodException) {
                val combined = if (systemPrompt.length > 0) systemPrompt + "\n\n" + prompt else prompt
                cls.getMethod("generateJson", Context::class.java, String::class.java, java.lang.Float.TYPE)
                    .invoke(null, c, combined, java.lang.Float.valueOf(temperature)) as? String ?: "{}"
            }
        } catch (t: Throwable) {
            val msg = t.cause?.message ?: t.message ?: "GeminiNanoBridge unavailable"
            JSONObject().put("ok", false).put("available", false).put("status", "unavailable").put("error", msg).toString()
        }
    }

    private fun aiNanoInvoke(c: Context, methodName: String, prompt: String?, temperature: Float): String {
        return try {
            val cls = Class.forName("app.bettercord.ai.GeminiNanoBridge")
            if (prompt == null) {
                cls.getMethod(methodName, Context::class.java).invoke(null, c) as? String ?: "{}"
            } else {
                cls.getMethod(methodName, Context::class.java, String::class.java, java.lang.Float.TYPE)
                    .invoke(null, c, prompt, java.lang.Float.valueOf(temperature)) as? String ?: "{}"
            }
        } catch (t: Throwable) {
            val msg = t.cause?.message ?: t.message ?: "GeminiNanoBridge unavailable"
            JSONObject().put("ok", false).put("available", false).put("status", "unavailable").put("error", msg).toString()
        }
    }

    private fun findHeaderSeparator(raw: ByteArray, len: Int): IntArray {
        var i = 0
        while (i + 3 < len) {
            if (raw[i] == 13.toByte() && raw[i + 1] == 10.toByte() && raw[i + 2] == 13.toByte() && raw[i + 3] == 10.toByte()) {
                return intArrayOf(i, 4)
            }
            if (i + 1 < len && raw[i] == 10.toByte() && raw[i + 1] == 10.toByte()) {
                return intArrayOf(i, 2)
            }
            i++
        }
        return intArrayOf(-1, 0)
    }

    private fun aiLoopbackHttp(host: String, port: Int, method: String, path: String, headers: JSONObject?, body: String?, connectMs: Int, readMs: Int): JSONObject {
        val cleanHost = aiUnwrapHost(host)
        val sock = Socket()
        try {
            sock.connect(java.net.InetSocketAddress(cleanHost, port), connectMs)
            sock.soTimeout = readMs
            val bodyBytes = if (body != null) (body as java.lang.String).getBytes(StandardCharsets.UTF_8) else ByteArray(0)
            val safeMethod = (method as java.lang.String).replaceAll("[\\r\\n]+", "")
            val safePath = (path as java.lang.String).replaceAll("[\\r\\n]+", "")
            val hostHdr = if ((cleanHost as java.lang.String).indexOf(':'.code) >= 0) "[$cleanHost]" else cleanHost
            val req = StringBuilder()
            req.append(safeMethod).append(' ').append(safePath).append(" HTTP/1.1\r\n")
            req.append("Host: ").append(hostHdr).append(':').append(port).append("\r\n")
            req.append("Connection: close\r\n")
            if (headers != null) {
                val keys = headers.keys()
                while (keys.hasNext()) {
                    val k = (keys.next() as java.lang.String).replaceAll("[\\r\\n:]+", "")
                    val v = (headers.optString(k, "") as java.lang.String).replaceAll("[\\r\\n]+", " ")
                    if (k.length > 0 && v.length > 0 && !(k as java.lang.String).equalsIgnoreCase("Host") && !(k as java.lang.String).equalsIgnoreCase("Content-Length")) {
                        req.append(k).append(": ").append(v).append("\r\n")
                    }
                }
            }
            if (body != null) {
                req.append("Content-Type: application/json; charset=utf-8\r\n")
                req.append("Content-Length: ").append(bodyBytes.size).append("\r\n")
            }
            req.append("\r\n")
            val out = sock.getOutputStream()
            out.write((req.toString() as java.lang.String).getBytes(StandardCharsets.UTF_8))
            if (bodyBytes.size > 0) out.write(bodyBytes)
            out.flush()

            val inp = BufferedInputStream(sock.getInputStream())
            val rawOut = ByteArrayOutputStream()
            val buf = ByteArray(4096)
            var total = 0
            while (total < 1024 * 1024) {
                val n = inp.read(buf)
                if (n < 0) break
                if (n == 0) continue
                rawOut.write(buf, 0, n)
                total += n
            }
            val rawBytes = rawOut.toByteArray()
            if (rawBytes.size == 0) {
                return JSONObject().put("ok", false).put("status", 0).put("error", "Empty HTTP response")
            }
            val sep = findHeaderSeparator(rawBytes, rawBytes.size)
            val hdrBytes = if (sep[0] >= 0) java.util.Arrays.copyOfRange(rawBytes, 0, sep[0]) else rawBytes
            val hdrPart = String(hdrBytes, StandardCharsets.US_ASCII)
            val bodyStart = if (sep[0] >= 0) sep[0] + sep[1] else rawBytes.size
            val lowerHdr = (hdrPart as java.lang.String).toLowerCase(Locale.US) as java.lang.String
            val decodedBytes = if (bodyStart < rawBytes.size && lowerHdr.contains("transfer-encoding: chunked")) {
                aiDecodeChunkedBytes(rawBytes, bodyStart)
            } else if (bodyStart < rawBytes.size) {
                java.util.Arrays.copyOfRange(rawBytes, bodyStart, rawBytes.size)
            } else ByteArray(0)
            val payload = String(decodedBytes, StandardCharsets.UTF_8)
            val statusLine = (hdrPart as java.lang.String).split("\\r?\\n")[0] as java.lang.String
            val statusParts = statusLine.split(" ")
            val code = if (statusParts.size > 1) try { java.lang.Integer.parseInt(statusParts[1]) } catch (_: Throwable) { -1 } else -1
            return JSONObject().put("ok", code >= 200 && code < 300).put("status", code).put("body", payload)
        } catch (t: Throwable) {
            return JSONObject().put("ok", false).put("status", 0).put("error", t.message ?: t.toString())
        } finally {
            try { sock.close() } catch (_: Throwable) { }
        }
    }

    private fun aiDecodeChunkedBytes(raw: ByteArray, startPos: Int): ByteArray {
        val out = ByteArrayOutputStream()
        var pos = startPos
        val len = raw.size
        while (pos < len) {
            var eol = pos
            while (eol < len && raw[eol] != 10.toByte()) eol++
            if (eol >= len) break
            var lineEnd = eol
            if (lineEnd > pos && raw[lineEnd - 1] == 13.toByte()) lineEnd--
            val line = String(raw, pos, lineEnd - pos, StandardCharsets.US_ASCII) as java.lang.String
            val semi = line.indexOf(';'.code)
            val sizeHex = ((if (semi >= 0) line.substring(0, semi) else line) as java.lang.String).trim()
            val chunkLen = try { java.lang.Integer.parseInt(sizeHex, 16) } catch (_: Throwable) { -1 }
            if (chunkLen <= 0) break
            val dataStart = eol + 1
            val take = Math.min(len - dataStart, chunkLen)
            if (take <= 0) break
            out.write(raw, dataStart, take)
            pos = dataStart + take
            if (pos < len && raw[pos] == 13.toByte()) pos++
            if (pos < len && raw[pos] == 10.toByte()) pos++
        }
        return if (out.size() > 0) out.toByteArray() else java.util.Arrays.copyOfRange(raw, startPos, len)
    }

    private fun aiUnwrapHost(host: String): String {
        val h = (host as java.lang.String).trim() as java.lang.String
        return if (h.startsWith("[") && h.endsWith("]") && h.length > 2) h.substring(1, h.length - 1) else h.toString()
    }

    private fun aiIsPrivateHost(host: String): Boolean {
        val h = (aiUnwrapHost(host) as java.lang.String).toLowerCase(Locale.US) as java.lang.String
        if (h == "127.0.0.1" || h == "localhost" || h == "::1" || h == "0:0:0:0:0:0:0:1") return true
        if (h.startsWith("192.168.") || h.startsWith("10.")) return true
        if (h.startsWith("172.")) {
            val dot2 = h.indexOf('.'.code, 4)
            if (dot2 > 4) {
                val second = try { java.lang.Integer.parseInt(h.substring(4, dot2)) } catch (_: Throwable) { -1 }
                if (second >= 16 && second <= 31) return true
            }
        }
        return false
    }

    private fun aiDeviceStatus(c: Context): String {
        val root = JSONObject().put("ok", true)
        root.put("sdkInt", Build.VERSION.SDK_INT)
        root.put("device", (Build.MANUFACTURER ?: "") + " " + (Build.MODEL ?: ""))
        val soc = if (Build.VERSION.SDK_INT >= 31) {
            try { (Build::class.java.getField("SOC_MODEL").get(null) as? String) ?: "" } catch (_: Throwable) { "" }
        } else ""
        root.put("soc", soc)
        try {
            val am = c.getSystemService(Context.ACTIVITY_SERVICE) as? android.app.ActivityManager
            if (am != null) {
                val mi = android.app.ActivityManager.MemoryInfo()
                am.getMemoryInfo(mi)
                root.put("totalRamMb", mi.totalMem / (1024L * 1024L))
                root.put("availRamMb", mi.availMem / (1024L * 1024L))
            }
        } catch (_: Throwable) { }

        root.put("aicore", aiPkgInfo(c, "com.google.android.aicore"))
        root.put("asi", aiPkgInfo(c, "com.google.android.as"))
        root.put("termux", aiPkgInfo(c, "com.termux"))

        var nanoBridge = false
        try {
            Class.forName("app.bettercord.ai.GeminiNanoBridge")
            nanoBridge = true
        } catch (_: Throwable) { }
        root.put("nanoBridge", nanoBridge)
        if (nanoBridge) {
            val nanoJson = try { JSONObject(aiNanoInvoke(c, "checkStatusJson", null, 0f)) } catch (_: Throwable) { JSONObject() }
            root.put("nano", nanoJson)
        } else {
            root.put("nano", JSONObject().put("available", false).put("status", "unpatched"))
        }

        // Probe local on-device LLM servers on 127.0.0.1 and ::1 in parallel, validating genuine model payloads.
        val probes = arrayOf(
            arrayOf("ollama", "11434", "/api/tags"),
            arrayOf("llamacpp", "8080", "/v1/models"),
            arrayOf("pocketpal", "8081", "/v1/models"),
            arrayOf("lmstudio", "1234", "/v1/models"),
            arrayOf("localai", "5000", "/v1/models")
        )
        val found = arrayOfNulls<JSONObject>(probes.size)
        val latch = CountDownLatch(probes.size)
        var pi = 0
        while (pi < probes.size) {
            val idx = pi
            Thread(object : Runnable {
                override fun run() {
                    try {
                        val kind = probes[idx][0]
                        val port = try { java.lang.Integer.parseInt(probes[idx][1]) } catch (_: Throwable) { 0 }
                        val path = probes[idx][2]
                        var hostUsed = "127.0.0.1"
                        var r = aiLoopbackHttp("127.0.0.1", port, "GET", path, null, null, 250, 900)
                        if (!r.optBoolean("ok", false)) {
                            val r6 = aiLoopbackHttp("::1", port, "GET", path, null, null, 200, 700)
                            if (r6.optBoolean("ok", false)) {
                                r = r6
                                hostUsed = "[::1]"
                            }
                        }
                        if (r.optBoolean("ok", false)) {
                            val bj = try { JSONObject(r.optString("body", "")) } catch (_: Throwable) { null }
                            val models = aiExtractModelIds(bj)
                            if (models != null) {
                                found[idx] = JSONObject().put("kind", kind).put("baseUrl", "http://$hostUsed:$port").put("models", models)
                            }
                        }
                    } catch (_: Throwable) { }
                    latch.countDown()
                }
            }, "bettercord-ai-probe-$idx").start()
            pi++
        }
        try { latch.await(2000L, TimeUnit.MILLISECONDS) } catch (_: Throwable) { }
        val servers = JSONArray()
        var fi = 0
        while (fi < found.size) {
            val item = found[fi]
            if (item != null) servers.put(item)
            fi++
        }
        root.put("localServers", servers)
        return root.toString()
    }

    private fun aiExtractModelIds(bj: JSONObject?): JSONArray? {
        val mArr = bj?.optJSONArray("models") ?: bj?.optJSONArray("data")
        val objType = bj?.optString("object", "") ?: ""
        if (bj == null || (mArr == null && objType != "list")) return null
        val models = JSONArray()
        if (mArr != null) {
            var mi = 0
            while (mi < mArr.length() && mi < 48) {
                val item = mArr.optJSONObject(mi)
                val n1 = if (item != null) item.optString("name", "") else ""
                val id = if (n1.length > 0) n1 else if (item != null) item.optString("id", "") else ""
                if (id.length > 0) models.put(id)
                mi++
            }
        }
        return models
    }

    private fun aiFetchLocalModels(rawArg: String): String {
        val obj = try { JSONObject(rawArg) } catch (_: Throwable) { JSONObject() }
        val baseUrl = (obj.optString("baseUrl", "http://127.0.0.1:11434") as java.lang.String).trim() as String
        val uri = try { Uri.parse(baseUrl) } catch (_: Throwable) { null }
        val rawHost = uri?.host ?: ""
        val host = aiUnwrapHost(rawHost)
        val scheme = uri?.scheme ?: "http"
        if (uri == null || host.length == 0 || !aiIsPrivateHost(host)) {
            return JSONObject().put("ok", false).put("error", "Local model scan allows localhost/LAN hosts only").toString()
        }
        val port = if (uri.port > 0) uri.port else if (scheme == "https") 443 else 11434
        var lastErr = "No response from local server"
        for (path in arrayOf("/api/tags", "/v1/models")) {
            val res = aiLoopbackHttp(host, port, "GET", path, null, null, 1500, 3500)
            if (res.optBoolean("ok", false)) {
                val bj = try { JSONObject(res.optString("body", "")) } catch (_: Throwable) { null }
                val models = aiExtractModelIds(bj)
                if (models != null) {
                    return JSONObject().put("ok", true).put("models", models).put("path", path).toString()
                }
            } else {
                val err = res.optString("error", "")
                if (err.length > 0) lastErr = err
            }
        }
        return JSONObject().put("ok", false).put("models", JSONArray()).put("error", lastErr).toString()
    }

    private fun aiLocalChatRequest(rawArg: String): String {
        val obj = try { JSONObject(rawArg) } catch (_: Throwable) { JSONObject() }
        val urlStr = obj.optString("url", "")
        val body = obj.optString("body", "{}")
        val headers = obj.optJSONObject("headers")
        val timeoutMs = Math.max(3000, Math.min(60000, obj.optInt("timeoutMs", 25000)))
        val uri = try { Uri.parse(urlStr) } catch (_: Throwable) { null }
        val rawHost = uri?.host ?: ""
        val host = aiUnwrapHost(rawHost)
        val scheme = uri?.scheme ?: ""
        if (uri == null || host.length == 0 || !aiIsPrivateHost(host)) {
            return JSONObject().put("ok", false).put("status", 0).put("error", "Local AI requests allow 127.0.0.1/localhost/LAN hosts only").toString()
        }
        val port = if (uri.port > 0) uri.port else if (scheme == "https") 443 else 80
        val path = (uri.encodedPath ?: "/") + (if (uri.encodedQuery != null) "?" + uri.encodedQuery else "")
        var conn: HttpURLConnection? = null
        try {
            conn = URL(urlStr).openConnection() as HttpURLConnection
            conn.instanceFollowRedirects = false
            conn.requestMethod = "POST"
            conn.connectTimeout = 5000
            conn.readTimeout = timeoutMs
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            if (headers != null) {
                val keys = headers.keys()
                while (keys.hasNext()) {
                    val k = (keys.next() as java.lang.String).replaceAll("[\\r\\n:]+", "")
                    val v = (headers.optString(k, "") as java.lang.String).replaceAll("[\\r\\n]+", " ")
                    if (k.length > 0 && v.length > 0) conn.setRequestProperty(k, v)
                }
            }
            val os = conn.outputStream
            try {
                os.write((body as java.lang.String).getBytes(StandardCharsets.UTF_8))
                os.flush()
            } finally {
                try { os.close() } catch (_: Throwable) { }
            }
            val code = conn.responseCode
            val stream = if (code >= 400) conn.errorStream else conn.inputStream
            val txt = if (stream != null) readTextLimited(stream, 1024 * 1024) else ""
            return JSONObject().put("ok", code >= 200 && code < 300).put("status", code).put("body", txt).toString()
        } catch (err: Throwable) {
            if (scheme == "http" && (host == "127.0.0.1" || host == "localhost" || host == "::1")) {
                return aiLoopbackHttp(host, port, "POST", path, headers, body, 4000, timeoutMs).toString()
            }
            return JSONObject().put("ok", false).put("status", 0).put("error", err.message ?: err.toString()).toString()
        } finally {
            if (conn != null) try { conn.disconnect() } catch (_: Throwable) { }
        }
    }

    private fun readTextLimited(inp: java.io.InputStream, maxBytes: Int): String {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(4096)
        var total = 0
        try {
            while (total < maxBytes) {
                val n = inp.read(buf)
                if (n < 0) break
                if (n == 0) continue
                out.write(buf, 0, n)
                total += n
            }
        } finally {
            try { inp.close() } catch (_: Throwable) { }
        }
        return String(out.toByteArray(), StandardCharsets.UTF_8)
    }
}
