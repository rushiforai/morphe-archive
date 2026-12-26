package app.bettercord.phoenix

import android.app.Activity
import android.app.AlertDialog
import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Button
import android.widget.CompoundButton
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.lang.ref.WeakReference
import java.nio.charset.StandardCharsets
import java.util.ArrayList
import java.util.Arrays
import java.util.Comparator
import java.util.LinkedHashMap
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Dual-mode Bettercord Phoenix bridge & 3-tab Hub.
 *
 * Uses strictly Java/Android APIs (zero Kotlin stdlib / Ref / invokedynamic helpers)
 * so compat_relocate.kt accepts it cleanly inside extensions/diag.mpe.
 */
object BettercordPhoenixBridge {
    private const val DIR_NAME = "bettercord-phoenix"
    private const val DIAG_DIR = "bettercord-files"
    private const val DIAG_FILE = "bettercord-phoenix-diag.txt"
    private const val SAFE_MODE_FLAG = "safe-mode.flag"
    private const val BOOT_COUNT_FILE = "boot-strikes.txt"
    private const val PLUGINS_DIR = "plugins"
    private const val DISABLED_PREFS = "bc_phoenix_disabled"
    private const val ASSET_PLUGINS_DIR = "bettercord-phoenix/plugins"
    private const val PREVIEW_ASSET_FLAG = "bettercord-phoenix/preview-hub.flag"
    private const val TAG_PILL = "bc_phoenix_pill"
    private const val BOOT_STABLE_MS = 10_000L
    private const val MAX_BOOT_STRIKES = 2

    private val BUNDLED_PLUGINS = arrayOf(
        "clean-links.js",
        "fix-embeds.js",
        "reveal-masked-links.js",
        "text-macros.js",
        "word-filter.js",
        "timestamp-builder.js",
        "silent-messages.js",
        "split-messages.js",
        "event-logger.js",
        "anti-tracking-headers.js",
        "quick-replies.js",
        "no-typing-notice.js",
        "format-helpers.js",
        "spoiler-guard.js",
        "smart-quotes.js",
        "code-fence-lang.js",
        "link-preview-hint.js",
        "zalgo-cleaner.js",
        "unicode-confusables.js",
        "invite-sanitizer.js",
        "ping-guard.js",
        "markdown-table-hint.js",
        "shortcodes-extra.js",
        "hidden-chars-strip.js",
        "tone-indicators.js",
        "scam-link-guard.js",
        "calc-cmd.js",
        "unit-convert.js",
        "dice-roll.js",
        "color-hex-preview.js",
        "md-decode-cmd.js",
        "spoiler-count-hint.js"
    )

    private val installed = AtomicBoolean(false)
    private val nativeReady = AtomicBoolean(false)
    private val mainHandler = Handler(Looper.getMainLooper())
    private val pluginStatus = LinkedHashMap<String, String>()
    @Volatile private var activeRef: WeakReference<Activity>? = null
    @Volatile private var keepScreenAwake = false
    @Volatile private var lastError = ""
    @Volatile private var safeMode = false
    @Volatile private var loadedPlugins = 0
    @Volatile private var failedPlugins = 0
    @Volatile private var previewChecked = false
    @Volatile private var previewMode = false
    private var currentTabIndex = 0
    private var dragDownX = 0f
    private var dragDownY = 0f
    private var dragMoved = false

    @JvmStatic
    external fun nativeInit(filesDir: String, appVersion: String, abi: String, sdkInt: Int): Int

    @JvmStatic
    external fun nativeEvalPlugin(pluginId: String, source: String): String

    @JvmStatic
    external fun nativeRunHookBefore(target: String, input: String): String

    @JvmStatic
    external fun nativeDispatchEvent(eventName: String, jsonPayload: String): Int

    @JvmStatic
    external fun nativeRunCommand(name: String, argsJson: String): String

    @JvmStatic
    external fun nativeProbeLibs(): String

    @JvmStatic
    external fun nativeDumpLogs(): String

    @JvmStatic
    external fun nativeStats(): IntArray

    @JvmStatic
    external fun nativeShutdown()

    @JvmStatic
    fun install(app: Application) {
        if (!installed.compareAndSet(false, true)) return
        try {
            app.registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
                override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
                    handleActivity(activity)
                }

                override fun onActivityResumed(activity: Activity) {
                    handleActivity(activity)
                }

                override fun onActivityStarted(activity: Activity) {}
                override fun onActivityPaused(activity: Activity) {}
                override fun onActivityStopped(activity: Activity) {}
                override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
                override fun onActivityDestroyed(activity: Activity) {
                    val cur = activeRef?.get()
                    if (cur === activity) activeRef = null
                }
            })
        } catch (_: Throwable) {}
    }

    @JvmStatic
    fun filterMarkdown(input: String): String {
        if (safeMode || !nativeReady.get() || input.length == 0) return input
        return try {
            nativeRunHookBefore("message.render", input)
        } catch (_: Throwable) {
            input
        }
    }

    private fun sanitize(raw: String, maxLen: Int): String {
        val sb = java.lang.StringBuilder()
        var i = 0
        while (i < raw.length && sb.length < maxLen) {
            val ch = raw[i]
            if (ch == '"' || ch == '\\') {
                sb.append('\'')
            } else if (ch == '\n' || ch == '\r') {
                sb.append(' ')
            } else {
                sb.append(ch)
            }
            i++
        }
        return sb.toString()
    }

    @JvmStatic
    fun recordPhoenixEvent(kind: String, detail: String) {
        if (safeMode || !nativeReady.get()) return
        try {
            val safeKind = sanitize(kind, 32)
            val safeDetail = sanitize(detail, 120)
            nativeDispatchEvent("phoenix.event", "{\"kind\":\"$safeKind\",\"detail\":\"$safeDetail\"}")
        } catch (_: Throwable) {}
    }

    private fun isPreviewEnabled(ctx: Context): Boolean {
        if (!previewChecked) {
            previewChecked = true
            var ins: InputStream? = null
            previewMode = try {
                ins = ctx.assets.open(PREVIEW_ASSET_FLAG)
                true
            } catch (_: Throwable) {
                false
            } finally {
                try { ins?.close() } catch (_: Throwable) {}
            }
        }
        return previewMode
    }

    @JvmStatic
    fun previewHub(activity: Activity) {
        activeRef = WeakReference(activity)
        val ctx = activity.applicationContext
        ensureRuntimeStarted(ctx)
        recordPhoenixEvent("preview", activity.javaClass.simpleName)
        mainHandler.post(object : Runnable {
            override fun run() {
                attachPill(activity)
                showHub(activity)
            }
        })
    }

    private fun isPhoenixActivity(activity: Activity): Boolean {
        val name = (activity.javaClass.name as java.lang.String).toLowerCase(java.util.Locale.US)
        return (name as java.lang.String).indexOf("phoenix") >= 0 ||
            (name as java.lang.String).indexOf("nativeapp") >= 0
    }

    private fun handleActivity(activity: Activity) {
        val ctx = activity.applicationContext
        val isPhoenix = isPhoenixActivity(activity)
        if (!isPhoenix) {
            removePill(activity)
            return
        }
        activeRef = WeakReference(activity)
        ensureRuntimeStarted(ctx)
        recordPhoenixEvent("activity", activity.javaClass.simpleName)
        if (keepScreenAwake) {
            try { activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) } catch (_: Throwable) {}
        }
        mainHandler.post(object : Runnable {
            override fun run() {
                attachPill(activity)
            }
        })
    }

    private fun removePill(activity: Activity) {
        try {
            val decor = activity.window?.decorView as? ViewGroup ?: return
            val existing = decor.findViewWithTag<View>(TAG_PILL) ?: return
            decor.removeView(existing)
        } catch (_: Throwable) {}
    }

    private fun bcDir(ctx: Context): File {
        val f = File(ctx.filesDir, DIR_NAME)
        if (!f.exists()) f.mkdirs()
        return f
    }

    private fun pluginsDir(ctx: Context): File {
        val p = File(bcDir(ctx), PLUGINS_DIR)
        if (!p.exists()) p.mkdirs()
        return p
    }

    private fun diagFile(ctx: Context): File {
        val d = File(ctx.filesDir, DIAG_DIR)
        if (!d.exists()) d.mkdirs()
        return File(d, DIAG_FILE)
    }

    private fun readFileUtf8(file: File): String {
        var fis: FileInputStream? = null
        return try {
            if (!file.isFile) return ""
            fis = FileInputStream(file)
            val baos = ByteArrayOutputStream()
            val buf = ByteArray(4096)
            while (true) {
                val n = fis.read(buf)
                if (n <= 0) break
                baos.write(buf, 0, n)
            }
            String(baos.toByteArray(), StandardCharsets.UTF_8)
        } catch (_: Throwable) {
            ""
        } finally {
            try { fis?.close() } catch (_: Throwable) {}
        }
    }

    private fun writeFileUtf8(file: File, text: String) {
        var fos: FileOutputStream? = null
        try {
            fos = FileOutputStream(file)
            fos.write(text.toByteArray(StandardCharsets.UTF_8))
        } catch (_: Throwable) {
        } finally {
            try { fos?.close() } catch (_: Throwable) {}
        }
    }

    private fun prefs(ctx: Context): SharedPreferences {
        return ctx.getSharedPreferences(DISABLED_PREFS, Context.MODE_PRIVATE)
    }

    private fun isPluginEnabled(ctx: Context, name: String): Boolean {
        return !prefs(ctx).getBoolean(name, false)
    }

    private fun setPluginEnabled(ctx: Context, name: String, enabled: Boolean) {
        prefs(ctx).edit().putBoolean(name, !enabled).apply()
    }

    private fun readStrikes(dir: File): Int {
        return try {
            val s = (readFileUtf8(File(dir, BOOT_COUNT_FILE)) as java.lang.String).trim()
            if (s.length == 0) 0 else Integer.parseInt(s)
        } catch (_: Throwable) { 0 }
    }

    private fun writeStrikes(dir: File, count: Int) {
        writeFileUtf8(File(dir, BOOT_COUNT_FILE), Integer.toString(count))
    }

    private fun currentAbi(): String {
        return try {
            val abis = Build.SUPPORTED_ABIS
            if (abis != null && abis.size > 0) abis[0] else "unknown"
        } catch (_: Throwable) { "unknown" }
    }

    private fun appVersion(ctx: Context): String {
        return try {
            val v = ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName
            if (v != null) v else "unknown"
        } catch (_: Throwable) { "unknown" }
    }

    private fun extractBundledPlugins(ctx: Context) {
        val pDir = pluginsDir(ctx)
        for (name in BUNDLED_PLUGINS) {
            val dest = File(pDir, name)
            if (dest.isFile && dest.length() > 0L) continue
            var ins: InputStream? = null
            var fos: FileOutputStream? = null
            try {
                ins = ctx.assets.open("$ASSET_PLUGINS_DIR/$name")
                fos = FileOutputStream(dest)
                val buf = ByteArray(4096)
                while (true) {
                    val n = ins.read(buf)
                    if (n <= 0) break
                    fos.write(buf, 0, n)
                }
            } catch (_: Throwable) {
            } finally {
                try { ins?.close() } catch (_: Throwable) {}
                try { fos?.close() } catch (_: Throwable) {}
            }
        }
    }

    private fun ensureRuntimeStarted(ctx: Context) {
        if (nativeReady.get()) return
        val dir = bcDir(ctx)
        val flag = File(dir, SAFE_MODE_FLAG)
        val strikes = readStrikes(dir)
        if (flag.exists() || strikes >= MAX_BOOT_STRIKES) {
            safeMode = true
            if (!flag.exists()) writeFileUtf8(flag, "auto-tripped")
            writeDiag(ctx, "safe-mode")
            return
        }

        safeMode = false
        writeStrikes(dir, strikes + 1)
        mainHandler.postDelayed(object : Runnable {
            override fun run() {
                writeStrikes(dir, 0)
            }
        }, BOOT_STABLE_MS)

        try {
            extractBundledPlugins(ctx)
            System.loadLibrary("bcphoenix")
            val rc = nativeInit(dir.absolutePath, appVersion(ctx), currentAbi(), Build.VERSION.SDK_INT)
            if (rc == 0) {
                nativeReady.set(true)
                reloadPlugins(ctx)
                writeDiag(ctx, "running")
            } else {
                lastError = "nativeInit rc=$rc"
                writeDiag(ctx, "init-error")
            }
        } catch (t: Throwable) {
            val m = t.message
            lastError = if (m != null && m.length > 0) m else t.javaClass.simpleName
            writeDiag(ctx, "load-failed")
        }
    }

    private fun sortedJsFiles(ctx: Context): ArrayList<File> {
        val out = ArrayList<File>()
        val raw = pluginsDir(ctx).listFiles() ?: return out
        Arrays.sort(raw, object : Comparator<File> {
            override fun compare(a: File, b: File): Int {
                return a.name.compareTo(b.name)
            }
        })
        for (f in raw) {
            if (f.isFile && (f.name as java.lang.String).endsWith(".js")) out.add(f)
        }
        return out
    }

    private fun reloadPlugins(ctx: Context) {
        pluginStatus.clear()
        val files = sortedJsFiles(ctx)
        if (!nativeReady.get()) {
            for (file in files) {
                pluginStatus[file.name] = "Runtime inactive"
            }
            return
        }
        try {
            nativeShutdown()
            val rc = nativeInit(bcDir(ctx).absolutePath, appVersion(ctx), currentAbi(), Build.VERSION.SDK_INT)
            if (rc != 0) {
                nativeReady.set(false)
                lastError = "nativeInit rc=$rc"
                return
            }
        } catch (t: Throwable) {
            nativeReady.set(false)
            val m = t.message
            lastError = if (m != null && m.length > 0) m else t.javaClass.simpleName
            return
        }
        for (file in files) {
            if (!isPluginEnabled(ctx, file.name)) {
                pluginStatus[file.name] = "Off"
                continue
            }
            try {
                val err = nativeEvalPlugin(file.name, readFileUtf8(file))
                pluginStatus[file.name] = if (err.length == 0) "Active" else "Error: $err"
            } catch (t: Throwable) {
                val m = t.message
                pluginStatus[file.name] = "Error: " + (if (m != null) m else t.javaClass.simpleName)
            }
        }
        updateStats()
    }

    private fun updateStats() {
        if (!nativeReady.get()) return
        try {
            val s = nativeStats()
            if (s.size >= 2) {
                loadedPlugins = s[0]
                failedPlugins = s[1]
            }
        } catch (_: Throwable) {}
    }

    private fun probeLibsSafe(): String {
        if (!nativeReady.get()) return "native runtime not loaded"
        return try { nativeProbeLibs() } catch (_: Throwable) { "probe failed" }
    }

    private fun writeDiag(ctx: Context, status: String) {
        try {
            val sb = java.lang.StringBuilder()
            sb.append("status=").append(status).append('\n')
            sb.append("abi=").append(currentAbi()).append('\n')
            sb.append("appVersion=").append(appVersion(ctx)).append('\n')
            sb.append("sdk=").append(Build.VERSION.SDK_INT).append('\n')
            sb.append("safeMode=").append(safeMode).append('\n')
            sb.append("previewMode=").append(previewMode).append('\n')
            sb.append("pluginsLoaded=").append(loadedPlugins).append('\n')
            sb.append("pluginsFailed=").append(failedPlugins).append('\n')
            if (lastError.length > 0) sb.append("lastError=").append(lastError).append('\n')
            sb.append("--- Native Libraries ---\n")
            sb.append(probeLibsSafe()).append('\n')
            if (nativeReady.get()) {
                sb.append("--- QuickJS-NG Logs ---\n")
                sb.append(nativeDumpLogs())
            }
            writeFileUtf8(diagFile(ctx), sb.toString())
        } catch (_: Throwable) {}
    }

    private fun dp(ctx: Context, v: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), ctx.resources.displayMetrics
        ).toInt()
    }

    private fun isDarkTheme(ctx: Context): Boolean {
        val mode = ctx.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return mode != Configuration.UI_MODE_NIGHT_NO
    }

    private fun cardBg(ctx: Context, dark: Boolean): GradientDrawable {
        val gd = GradientDrawable()
        gd.cornerRadius = dp(ctx, 16).toFloat()
        gd.setColor(if (dark) Color.parseColor("#232428") else Color.parseColor("#F4F5F7"))
        gd.setStroke(dp(ctx, 1), if (dark) Color.parseColor("#2E5865F2") else Color.parseColor("#18000000"))
        return gd
    }

    private fun attachPill(activity: Activity) {
        try {
            val decor = activity.window?.decorView as? ViewGroup ?: return
            if (decor.findViewWithTag<View>(TAG_PILL) != null) return

            val dark = isDarkTheme(activity)
            val pill = TextView(activity)
            pill.tag = TAG_PILL
            pill.text = if (safeMode) "BC Safe" else "BC Hub"
            pill.setTextColor(Color.WHITE)
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            pill.gravity = Gravity.CENTER
            pill.minHeight = dp(activity, 48)
            pill.minWidth = dp(activity, 48)
            pill.setPadding(dp(activity, 14), dp(activity, 8), dp(activity, 14), dp(activity, 8))

            val bg = GradientDrawable()
            bg.cornerRadius = dp(activity, 24).toFloat()
            bg.setColor(if (safeMode) Color.parseColor("#B45309") else if (dark) Color.parseColor("#5865F2") else Color.parseColor("#4752C4"))
            bg.setStroke(dp(activity, 1), Color.parseColor("#44FFFFFF"))
            pill.background = bg
            pill.elevation = dp(activity, 6).toFloat()

            val lp = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM or Gravity.END
            )
            lp.rightMargin = dp(activity, 16)
            lp.bottomMargin = dp(activity, 104)

            pill.setOnTouchListener(object : View.OnTouchListener {
                override fun onTouch(v: View, ev: MotionEvent): Boolean {
                    val act = ev.actionMasked
                    if (act == MotionEvent.ACTION_DOWN) {
                        dragDownX = ev.rawX - v.x
                        dragDownY = ev.rawY - v.y
                        dragMoved = false
                        return true
                    } else if (act == MotionEvent.ACTION_MOVE) {
                        val nx = ev.rawX - dragDownX
                        val ny = ev.rawY - dragDownY
                        if (Math.abs(nx - v.x) > 8f || Math.abs(ny - v.y) > 8f) dragMoved = true
                        val maxX = Math.max(0f, (decor.width - v.width).toFloat())
                        val maxY = Math.max(0f, (decor.height - v.height).toFloat())
                        v.x = Math.max(0f, Math.min(maxX, nx))
                        v.y = Math.max(0f, Math.min(maxY, ny))
                        return true
                        } else if (act == MotionEvent.ACTION_UP) {
                            if (!dragMoved) {
                                showHub(activity)
                            } else {
                                val maxX = Math.max(0f, (decor.width - v.width).toFloat())
                                val margin = dp(activity, 12).toFloat()
                                val snapX = if (v.x + v.width / 2f < decor.width / 2f) {
                                    Math.min(maxX, margin)
                                } else {
                                    Math.max(0f, maxX - margin)
                                }
                                try {
                                    v.animate().x(snapX).setDuration(180L).start()
                                } catch (_: Throwable) {
                                    v.x = snapX
                                }
                                try {
                                    prefs(activity).edit().putFloat("pill_x", snapX).putFloat("pill_y", v.y).apply()
                                } catch (_: Throwable) {}
                            }
                            return true
                        }
                        return false
                    }
                })
            decor.addView(pill, lp)
            pill.post(object : Runnable {
                override fun run() {
                    try {
                        val sp = prefs(activity)
                        if (sp.contains("pill_x") && sp.contains("pill_y")) {
                            val maxX = Math.max(0f, (decor.width - pill.width).toFloat())
                            val maxY = Math.max(0f, (decor.height - pill.height).toFloat())
                            pill.x = Math.max(0f, Math.min(maxX, sp.getFloat("pill_x", pill.x)))
                            pill.y = Math.max(0f, Math.min(maxY, sp.getFloat("pill_y", pill.y)))
                        }
                    } catch (_: Throwable) {}
                }
            })
        } catch (_: Throwable) {}
    }

    private fun stripJsExt(name: String): String {
        val jname = name as java.lang.String
        return if (jname.endsWith(".js")) jname.substring(0, jname.length - 3) else name
    }

    private fun pluginHeader(file: File, tag: String): String {
        return try {
            val text = readFileUtf8(file)
            if (text.length == 0) return ""
            val jtext = text as java.lang.String
            val key = "// " + tag + " "
            val idx = jtext.indexOf(key)
            if (idx < 0) return ""
            val start = idx + key.length
            val end = jtext.indexOf(10, start)
            val raw = if (end >= 0) jtext.substring(start, end) else jtext.substring(start)
            (raw as java.lang.String).trim()
        } catch (_: Throwable) {
            ""
        }
    }

    private fun renderHubTab(
        activity: Activity,
        ctx: Context,
        dark: Boolean,
        fg: Int,
        sub: Int,
        accent: Int,
        tabButtons: ArrayList<Button>,
        contentHolder: FrameLayout,
        index: Int
    ) {
        currentTabIndex = index
        var i = 0
        while (i < tabButtons.size) {
            val selected = i == index
            val bg = GradientDrawable()
            bg.cornerRadius = dp(activity, 10).toFloat()
            bg.setColor(if (selected) accent else if (dark) Color.parseColor("#2B2D31") else Color.parseColor("#E3E5E8"))
            tabButtons[i].background = bg
            tabButtons[i].setTextColor(if (selected) Color.WHITE else fg)
            i++
        }
        contentHolder.removeAllViews()
        val body = LinearLayout(activity)
        body.orientation = LinearLayout.VERTICAL
        body.setPadding(0, dp(activity, 10), 0, dp(activity, 4))

        if (index == 0) {
            val header = makeText(activity, "$loadedPlugins active · $failedPlugins failed · QuickJS-NG", 12f, sub, false)
            header.setPadding(0, 0, 0, dp(activity, 8))
            body.addView(header)

            val pFiles = sortedJsFiles(ctx)

            val bulkRow = LinearLayout(activity)
            bulkRow.orientation = LinearLayout.HORIZONTAL
            val enableAllBtn = makeButton(activity, "Enable All")
            val eaLp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            eaLp.bottomMargin = dp(activity, 8)
            enableAllBtn.layoutParams = eaLp
            enableAllBtn.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View) {
                    var k = 0
                    while (k < pFiles.size) {
                        setPluginEnabled(ctx, pFiles[k].name, true)
                        k++
                    }
                    reloadPlugins(ctx)
                    renderHubTab(activity, ctx, dark, fg, sub, accent, tabButtons, contentHolder, 0)
                }
            })
            val disableAllBtn = makeButton(activity, "Disable All")
            val daLp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            daLp.leftMargin = dp(activity, 6)
            daLp.bottomMargin = dp(activity, 8)
            disableAllBtn.layoutParams = daLp
            disableAllBtn.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View) {
                    var k = 0
                    while (k < pFiles.size) {
                        setPluginEnabled(ctx, pFiles[k].name, false)
                        k++
                    }
                    reloadPlugins(ctx)
                    renderHubTab(activity, ctx, dark, fg, sub, accent, tabButtons, contentHolder, 0)
                }
            })
            bulkRow.addView(enableAllBtn)
            bulkRow.addView(disableAllBtn)
            body.addView(bulkRow)

            for (f in pFiles) {
                val fname = f.name
                val card = LinearLayout(activity)
                card.orientation = LinearLayout.HORIZONTAL
                card.gravity = Gravity.CENTER_VERTICAL
                card.background = cardBg(activity, dark)
                val cp = dp(activity, 12)
                card.setPadding(cp, cp, cp, cp)
                val clp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                clp.bottomMargin = dp(activity, 8)
                card.layoutParams = clp

                val col = LinearLayout(activity)
                col.orientation = LinearLayout.VERTICAL
                col.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                val pTitle = pluginHeader(f, "@name")
                val pDesc = pluginHeader(f, "@description")
                col.addView(makeText(activity, if (pTitle.length > 0) pTitle else stripJsExt(fname), 14f, fg, true))
                if (pDesc.length > 0) {
                    col.addView(makeText(activity, pDesc, 11f, sub, false))
                }
                val st = pluginStatus[fname]
                col.addView(makeText(activity, if (st != null) st else if (isPluginEnabled(ctx, fname)) "Ready" else "Off", 11f, sub, false))
                card.addView(col)

                val sw = Switch(activity)
                sw.isChecked = isPluginEnabled(ctx, fname)
                sw.minHeight = dp(activity, 48)
                sw.minWidth = dp(activity, 48)
                sw.setOnCheckedChangeListener(object : CompoundButton.OnCheckedChangeListener {
                    override fun onCheckedChanged(buttonView: CompoundButton, isChecked: Boolean) {
                        setPluginEnabled(ctx, fname, isChecked)
                        reloadPlugins(ctx)
                        renderHubTab(activity, ctx, dark, fg, sub, accent, tabButtons, contentHolder, currentTabIndex)
                    }
                })
                card.addView(sw)
                body.addView(card)
            }

            val reloadBtn = makeButton(activity, "Reload All Plugins")
            reloadBtn.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View) {
                    reloadPlugins(ctx)
                    toast(ctx, "Reloaded: $loadedPlugins active, $failedPlugins failed")
                    renderHubTab(activity, ctx, dark, fg, sub, accent, tabButtons, contentHolder, 0)
                }
            })
            body.addView(reloadBtn)
        } else if (index == 1) {
            body.addView(makeText(activity, "Live Plugin Pipeline Tester", 14f, fg, true))
            val input = EditText(activity)
            input.setTextColor(fg)
            input.setHintTextColor(sub)
            input.hint = "Paste link/text to test QuickJS-NG hooks"
            input.setText("https://x.com/discord?utm_source=test :shrug: [click](https://evil.example)")
            body.addView(input)

            val output = makeText(activity, "Tap Run Hooks to preview send & render output.", 12f, sub, false)
            output.typeface = Typeface.MONOSPACE
            val op = dp(activity, 10)
            output.setPadding(op, op, op, op)
            output.background = cardBg(activity, dark)
            body.addView(output)

            val runBtn = makeButton(activity, "Run Hooks (message.send + render)")
            runBtn.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View) {
                    if (!nativeReady.get()) {
                        output.text = "Runtime not active (Safe Mode or load error)."
                        return
                    }
                    try {
                        val raw = input.text.toString()
                        val sent = nativeRunHookBefore("message.send", raw)
                        val rendered = nativeRunHookBefore("message.render", sent)
                        output.text = "SEND:\n$sent\n\nRENDER:\n$rendered"
                    } catch (t: Throwable) {
                        val m = t.message
                        output.text = "Error: " + (if (m != null) m else t.javaClass.simpleName)
                    }
                }
            })
            body.addView(runBtn)

            val outRow = LinearLayout(activity)
            outRow.orientation = LinearLayout.HORIZONTAL
            val copyOutBtn = makeButton(activity, "Copy Output")
            val coLp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            coLp.topMargin = dp(activity, 6)
            copyOutBtn.layoutParams = coLp
            copyOutBtn.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View) {
                    copyText(ctx, "Phoenix Hook Output", output.text.toString())
                    toast(ctx, "Output copied")
                }
            })
            val clearOutBtn = makeButton(activity, "Clear")
            val clLp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            clLp.leftMargin = dp(activity, 6)
            clLp.topMargin = dp(activity, 6)
            clearOutBtn.layoutParams = clLp
            clearOutBtn.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View) {
                    input.setText("")
                    output.text = "Cleared."
                }
            })
            outRow.addView(copyOutBtn)
            outRow.addView(clearOutBtn)
            body.addView(outRow)

            val tsBtn = makeButton(activity, "Generate & Copy /ts (+10m)")
            tsBtn.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View) {
                    if (!nativeReady.get()) { toast(ctx, "Runtime not active"); return }
                    val res = try { nativeRunCommand("ts", "{\"offsetSec\":600,\"style\":\"R\"}") } catch (_: Throwable) { "" }
                    if (res.length > 0) {
                        copyText(ctx, "Timestamp", res)
                        toast(ctx, "Copied $res")
                    } else {
                        toast(ctx, "Enable timestamp-builder plugin first")
                    }
                }
            })
            body.addView(tsBtn)

            val qrRow = LinearLayout(activity)
            qrRow.orientation = LinearLayout.HORIZONTAL
            val lennyBtn = makeButton(activity, "Copy /lenny")
            val lnLp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            lnLp.topMargin = dp(activity, 6)
            lennyBtn.layoutParams = lnLp
            lennyBtn.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View) {
                    if (!nativeReady.get()) { toast(ctx, "Runtime not active"); return }
                    val res = try { nativeRunCommand("lenny", "{}") } catch (_: Throwable) { "" }
                    if (res.length > 0) { copyText(ctx, "Lenny", res); toast(ctx, "Copied $res") }
                    else toast(ctx, "Enable format-helpers plugin first")
                }
            })
            val qrBtn = makeButton(activity, "Copy /qr brb")
            val qbLp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            qbLp.leftMargin = dp(activity, 6)
            qbLp.topMargin = dp(activity, 6)
            qrBtn.layoutParams = qbLp
            qrBtn.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View) {
                    if (!nativeReady.get()) { toast(ctx, "Runtime not active"); return }
                    val res = try { nativeRunCommand("qr", "{\"key\":\"brb\"}") } catch (_: Throwable) { "" }
                    if (res.length > 0) { copyText(ctx, "Quick Reply", res); toast(ctx, "Copied: $res") }
                    else toast(ctx, "Enable quick-replies plugin first")
                }
            })
            qrRow.addView(lennyBtn)
            qrRow.addView(qrBtn)
            body.addView(qrRow)

            addExtraQuickCommands(activity, ctx, body)

            val resetPillBtn = makeButton(activity, "Reset Pill Position")
            resetPillBtn.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View) {
                    try { prefs(activity).edit().remove("pill_x").remove("pill_y").apply() } catch (_: Throwable) {}
                    removePill(activity)
                    attachPill(activity)
                    toast(ctx, "Pill reset to default corner")
                }
            })
            body.addView(resetPillBtn)

            val awakeBtn = makeButton(activity, if (keepScreenAwake) "Keep Screen Awake: ON" else "Keep Screen Awake: OFF")
            awakeBtn.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View) {
                    keepScreenAwake = !keepScreenAwake
                    if (keepScreenAwake) activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    else activity.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    awakeBtn.text = if (keepScreenAwake) "Keep Screen Awake: ON" else "Keep Screen Awake: OFF"
                }
            })
            body.addView(awakeBtn)

            val safeBtn = makeButton(activity, if (safeMode) "Disable Safe Mode (next launch)" else "Enable Safe Mode (next launch)")
            safeBtn.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View) {
                    val f = File(bcDir(ctx), SAFE_MODE_FLAG)
                    if (f.exists()) f.delete() else writeFileUtf8(f, "manual")
                    writeStrikes(bcDir(ctx), 0)
                    toast(ctx, if (f.exists()) "Safe Mode ON for next launch" else "Safe Mode OFF for next launch")
                }
            })
            body.addView(safeBtn)

            val classicBtn = makeButton(activity, "Back to Classic Discord")
            classicBtn.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View) {
                    try {
                        val intent = Intent()
                        intent.setClassName(ctx.packageName, "com.discord.main.MainActivity")
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        ctx.startActivity(intent)
                    } catch (_: Throwable) {
                        toast(ctx, "Could not launch MainActivity")
                    }
                }
            })
            body.addView(classicBtn)
        } else {
            addDiagBanner(activity, body, safeMode, nativeReady.get(), loadedPlugins, failedPlugins)

            val sb = java.lang.StringBuilder()
            sb.append("Runtime: ").append(if (safeMode) "Safe Mode" else if (nativeReady.get()) "QuickJS-NG Ready" else "Load failed").append('\n')
            sb.append("ABI: ").append(currentAbi()).append(" · SDK ").append(Build.VERSION.SDK_INT).append('\n')
            sb.append("App: ").append(appVersion(ctx)).append('\n')
            sb.append("Preview mode: ").append(previewMode).append('\n')
            sb.append("Plugins: ").append(loadedPlugins).append(" active, ").append(failedPlugins).append(" failed\n")
            if (lastError.length > 0) sb.append("Error: ").append(lastError).append('\n')
            sb.append('\n').append(probeLibsSafe())

            val infoView = makeText(activity, sb.toString(), 12f, fg, false)
            infoView.typeface = Typeface.MONOSPACE
            infoView.background = cardBg(activity, dark)
            val ip = dp(activity, 12)
            infoView.setPadding(ip, ip, ip, ip)
            body.addView(infoView)

            val logsTitle = makeText(activity, "QuickJS-NG Logs (redacted)", 13f, sub, true)
            logsTitle.setPadding(0, dp(activity, 10), 0, dp(activity, 4))
            body.addView(logsTitle)

            val logText = if (nativeReady.get()) try { nativeDumpLogs() } catch (_: Throwable) { "(unavailable)" } else "(runtime inactive)"
            val logView = makeText(activity, if ((logText as java.lang.String).trim().length == 0) "(no logs yet)" else logText, 11f, sub, false)
            logView.typeface = Typeface.MONOSPACE
            logView.background = cardBg(activity, dark)
            val lp2 = dp(activity, 10)
            logView.setPadding(lp2, lp2, lp2, lp2)
            body.addView(logView)

            val copyBtn = makeButton(activity, "Copy Phoenix Diagnostics")
            copyBtn.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View) {
                    writeDiag(ctx, if (safeMode) "safe-mode" else if (nativeReady.get()) "running" else "load-failed")
                    val text = readFileUtf8(diagFile(ctx))
                    copyText(ctx, "Bettercord Phoenix Diagnostics", if (text.length > 0) text else "unavailable")
                    toast(ctx, "Phoenix diagnostics copied")
                }
            })
            body.addView(copyBtn)
        }
        contentHolder.addView(body)
    }

    private fun hubAccentColor(ctx: Context): Int {
        if (Build.VERSION.SDK_INT >= 31) {
            try {
                val id = ctx.resources.getIdentifier("system_accent1_500", "color", "android")
                if (id != 0) return ctx.resources.getColor(id, ctx.theme)
            } catch (_: Throwable) {}
        }
        return Color.parseColor("#5865F2")
    }

    private fun showHub(activity: Activity) {
        updateStats()
        val ctx = activity.applicationContext
        val dark = isDarkTheme(activity)
        val fg = if (dark) Color.parseColor("#F2F3F5") else Color.parseColor("#1E1F22")
        val sub = if (dark) Color.parseColor("#B5BAC1") else Color.parseColor("#4E5058")
        val accent = hubAccentColor(activity)

        val outer = LinearLayout(activity)
        outer.orientation = LinearLayout.VERTICAL
        val pad = dp(activity, 12)
        outer.setPadding(pad, pad / 2, pad, pad)
        outer.alpha = 0f
        outer.translationY = dp(activity, 18).toFloat()

        val tabRow = LinearLayout(activity)
        tabRow.orientation = LinearLayout.HORIZONTAL
        val tabLabels = arrayOf("Plugins", "Tools", "Diagnostics")
        val tabButtons = ArrayList<Button>()
        val contentHolder = FrameLayout(activity)
        val scroll = ScrollView(activity)
        scroll.addView(contentHolder)

        var i = 0
        while (i < tabLabels.size) {
            val tabIdx = i
            val b = Button(activity)
            b.text = tabLabels[i]
            b.isAllCaps = false
            b.minHeight = dp(activity, 48)
            val blp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            if (i > 0) blp.leftMargin = dp(activity, 6)
            b.layoutParams = blp
            b.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View) {
                    renderHubTab(activity, ctx, dark, fg, sub, accent, tabButtons, contentHolder, tabIdx)
                }
            })
            tabButtons.add(b)
            tabRow.addView(b)
            i++
        }

        outer.addView(tabRow)
        outer.addView(scroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(activity, 380)))
        renderHubTab(activity, ctx, dark, fg, sub, accent, tabButtons, contentHolder, 0)

        AlertDialog.Builder(activity)
            .setTitle("Bettercord Phoenix Hub")
            .setView(outer)
            .setPositiveButton("Close", null)
            .show()
        try {
            outer.animate().alpha(1f).translationY(0f).setDuration(200L).start()
        } catch (_: Throwable) {
            outer.alpha = 1f
            outer.translationY = 0f
        }
    }

    private fun addExtraQuickCommands(activity: Activity, ctx: Context, body: LinearLayout) {
        val extraRow = LinearLayout(activity)
        extraRow.orientation = LinearLayout.HORIZONTAL
        val flipBtn = makeButton(activity, "Copy /tableflip")
        val flLp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        flLp.topMargin = dp(activity, 6)
        flipBtn.layoutParams = flLp
        flipBtn.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View) {
                if (!nativeReady.get()) {
                    toast(ctx, "Runtime not active")
                } else {
                    val res = try { nativeRunCommand("tableflip", "{}") } catch (_: Throwable) { "" }
                    if (res.length > 0) {
                        copyText(ctx, "Tableflip", res)
                        toast(ctx, "Copied tableflip")
                    } else {
                        toast(ctx, "Enable shortcodes-extra plugin first")
                    }
                }
            }
        })
        val lookBtn = makeButton(activity, "Copy /disapprove")
        val lkLp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        lkLp.leftMargin = dp(activity, 6)
        lkLp.topMargin = dp(activity, 6)
        lookBtn.layoutParams = lkLp
        lookBtn.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View) {
                if (!nativeReady.get()) {
                    toast(ctx, "Runtime not active")
                } else {
                    val res = try { nativeRunCommand("disapprove", "{}") } catch (_: Throwable) { "" }
                    if (res.length > 0) {
                        copyText(ctx, "Disapprove", res)
                        toast(ctx, "Copied disapprove")
                    } else {
                        toast(ctx, "Enable shortcodes-extra plugin first")
                    }
                }
            }
        })
        extraRow.addView(flipBtn)
        extraRow.addView(lookBtn)
        body.addView(extraRow)
    }

    private fun addDiagBanner(
        activity: Activity,
        body: LinearLayout,
        safeMode: Boolean,
        ready: Boolean,
        activeCount: Int,
        failedCount: Int
    ) {
        val statusLabel: String
        val statusColor: Int
        if (safeMode) {
            statusLabel = "SAFE MODE ACTIVE"
            statusColor = Color.parseColor("#B45309")
        } else if (ready) {
            statusLabel = "QUICKJS-NG READY"
            statusColor = Color.parseColor("#23A55A")
        } else {
            statusLabel = "RUNTIME LOAD FAILED"
            statusColor = Color.parseColor("#DA373C")
        }
        val textSb = java.lang.StringBuilder()
        textSb.append(statusLabel).append("  ·  ").append(activeCount).append(" active / ").append(failedCount).append(" failed")
        val banner = makeText(activity, textSb.toString(), 12f, Color.WHITE, true)
        banner.gravity = Gravity.CENTER
        val bannerBg = GradientDrawable()
        bannerBg.cornerRadius = dp(activity, 14).toFloat()
        bannerBg.setColor(statusColor)
        bannerBg.setStroke(dp(activity, 1), Color.parseColor("#33FFFFFF"))
        banner.background = bannerBg
        val bp = dp(activity, 12)
        banner.setPadding(bp, bp, bp, bp)
        val bLp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        bLp.bottomMargin = dp(activity, 10)
        banner.layoutParams = bLp
        body.addView(banner)
    }

    private fun makeText(ctx: Context, text: String, sp: Float, color: Int, bold: Boolean): TextView {
        val tv = TextView(ctx)
        tv.text = text
        tv.setTextColor(color)
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp)
        if (bold) tv.setTypeface(tv.typeface, Typeface.BOLD)
        return tv
    }

    private fun makeButton(ctx: Context, label: String): Button {
        val btn = Button(ctx)
        btn.text = label
        btn.isAllCaps = false
        btn.minHeight = dp(ctx, 48)
        val lp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        lp.topMargin = dp(ctx, 8)
        btn.layoutParams = lp
        return btn
    }

    private fun copyText(ctx: Context, label: String, text: String) {
        try {
            val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            cm?.setPrimaryClip(ClipData.newPlainText(label, text))
        } catch (_: Throwable) {}
    }

    private fun toast(ctx: Context, msg: String) {
        mainHandler.post(object : Runnable {
            override fun run() {
                try { Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show() } catch (_: Throwable) {}
            }
        })
    }
}
