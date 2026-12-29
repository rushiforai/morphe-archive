@file:JvmName("MicrogUpdateNotifier")
@file:Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")

package app.antigravitypatch

import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.app.DialogFragment
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Process
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.lang.ref.WeakReference
import java.net.URL
import java.net.URLEncoder
import java.util.StringTokenizer
import java.util.concurrent.atomic.AtomicBoolean
import java.util.regex.Matcher
import java.util.regex.Pattern
import javax.net.ssl.HttpsURLConnection

private const val PREFS = "morphe_microg_update"
private const val TAG = "morphe.microg.update"
private const val CHECK_INTERVAL = 6L * 60L * 60L * 1000L
private const val PROMPT_INTERVAL = 24L * 60L * 60L * 1000L
private const val MAX_BYTES = 256 * 1024
private const val STABLE_FEED = "https://raw.githubusercontent.com/MorpheApp/morphe-microg/main/microg-release.json"
private const val DEV_FEED = "https://raw.githubusercontent.com/MorpheApp/morphe-microg/dev/microg-release.json"
private const val RELEASES = "https://github.com/MorpheApp/morphe-microg/releases"
private val checking = AtomicBoolean()

// 正規表現は起動時にコンパイルせず、最初のバージョン判定で初期化する。
private object VersionFormat {
    private const val IDENTIFIERS = """[0-9A-Za-z-]+(?:\.[0-9A-Za-z-]+)*+"""
    private val version = Pattern.compile("""\s*([vV]?([0-9]+(?:\.[0-9]+)*+)(?:-($IDENTIFIERS))?(?:\+$IDENTIFIERS)?)\s*""")
    val number = Pattern.compile("0*+([0-9]*+)")

    // 表示とタグ検索には元の表記を残し、比較には数値部分とプレリリースだけを使う。
    fun parse(value: String?): Matcher? {
        if (value == null) return null
        val match = version.matcher(value)
        return if (match.matches()) match else null
    }
}

internal fun isPrereleaseVersion(version: String?): Boolean = VersionFormat.parse(version)?.group(3) != null

private fun compareIdentifier(a: String, b: String): Int {
    val left = VersionFormat.number.matcher(a)
    val right = VersionFormat.number.matcher(b)
    if (!left.matches()) return if (right.matches()) 1 else a.compareTo(b)
    if (!right.matches()) return -1

    // 先頭のゼロを除いた桁数と辞書順で、整数型に収まらない番号も比較する。
    val x = left.group(1) ?: return 0
    val y = right.group(1) ?: return 0
    return if (x.length != y.length) x.length - y.length else x.compareTo(y)
}

private fun compareParts(a: String, b: String, core: Boolean): Int {
    val left = StringTokenizer(a, ".")
    val right = StringTokenizer(b, ".")
    while (left.hasMoreTokens() || right.hasMoreTokens()) {
        if (!core && !left.hasMoreTokens()) return -1
        if (!core && !right.hasMoreTokens()) return 1
        val x = if (left.hasMoreTokens()) left.nextToken() else "0"
        val y = if (right.hasMoreTokens()) right.nextToken() else "0"
        val order = compareIdentifier(x, y)
        if (order != 0) return order
    }
    return 0
}

/** 一方でも解釈できない場合は、新旧を判断せず更新を促さない。 */
internal fun compareVersions(a: String?, b: String?): Int {
    val left = VersionFormat.parse(a) ?: return 0
    val right = VersionFormat.parse(b) ?: return 0
    val core = compareParts(left.group(2) ?: return 0, right.group(2) ?: return 0, true)
    if (core != 0) return core
    val x = left.group(3)
    val y = right.group(3)
    if (x == null) return if (y == null) 0 else 1
    if (y == null) return -1
    return compareParts(x, y, false)
}

internal fun selectCandidateVersion(installed: String?, stableRemote: String?, devRemote: String?): String? {
    val local = VersionFormat.parse(installed) ?: return null
    val stable = VersionFormat.parse(stableRemote)?.group(1)
    if (local.group(3) == null) return if (isPrereleaseVersion(stable)) null else stable
    val dev = VersionFormat.parse(devRemote)?.group(1) ?: return stable
    return if (stable == null || compareVersions(dev, stable) > 0) dev else stable
}

private fun withinInterval(previous: Long, now: Long, interval: Long): Boolean =
    previous > 0L && previous <= now && now - previous < interval

internal fun canReuseUpdateCheck(installed: String, lastInstalled: String?, lastCheckMs: Long, now: Long): Boolean =
    installed.equals(lastInstalled) && withinInterval(lastCheckMs, now, CHECK_INTERVAL)

internal fun shouldNotifyUpdate(
    installed: String?, candidate: String?, ignored: String?,
    lastPromptVersion: String?, lastPromptMs: Long, now: Long
): Boolean {
    if (compareVersions(candidate, installed) <= 0) return false
    if (!isPrereleaseVersion(installed) && isPrereleaseVersion(candidate)) return false
    if (VersionFormat.parse(ignored) != null && compareVersions(candidate, ignored) <= 0) return false
    return !withinInterval(lastPromptMs, now, PROMPT_INTERVAL) ||
        VersionFormat.parse(lastPromptVersion) == null || compareVersions(candidate, lastPromptVersion) != 0
}

private fun installedVersion(context: Context): String? {
    if (!available(context) || isLegacyMicrog()) return null
    return try {
        val name = context.packageManager.getPackageInfo(microgServicePackage(), 0).versionName
        VersionFormat.parse(name)?.group(1)
    } catch (_: PackageManager.NameNotFoundException) {
        null
    } catch (_: SecurityException) {
        null
    }
}

private fun fetchVersion(url: String): String? {
    try {
        val connection = URL(url).openConnection() as? HttpsURLConnection ?: return null
        try {
            connection.instanceFollowRedirects = false
            connection.connectTimeout = 5000
            connection.readTimeout = 10000
            connection.setRequestProperty("User-Agent", "Antigravity-MicroG-Patches")
            if (connection.responseCode != 200 || connection.contentLengthLong > MAX_BYTES) return null
            val input = connection.inputStream
            try {
                val body = ByteArrayOutputStream()
                val buffer = ByteArray(8192)
                while (true) {
                    val count = input.read(buffer, 0, Math.min(buffer.size, MAX_BYTES - body.size() + 1))
                    if (count < 0) break
                    if (body.size() + count > MAX_BYTES) return null
                    body.write(buffer, 0, count)
                }
                return JSONObject(body.toString("UTF-8")).opt("version") as? String
            } finally {
                input.close()
            }
        } finally {
            connection.disconnect()
        }
    } catch (_: Exception) {
        // 片方の取得や解析に失敗しても、もう片方の結果は利用できる。
        return null
    }
}

private fun updatePreferences(context: Context): SharedPreferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

private fun remoteVersion(context: Context, installed: String, prefs: SharedPreferences): String? {
    val lastInstalled = prefs.getString("last_installed_version", null)
    val lastCheck = prefs.getLong("last_check_ms", 0L)
    if (canReuseUpdateCheck(installed, lastInstalled, lastCheck, System.currentTimeMillis())) {
        return prefs.getString("last_remote_version", null)
    }

    val stable = fetchVersion(STABLE_FEED)
    val dev = if (isPrereleaseVersion(installed) && available(context) && !isLegacyMicrog()) fetchVersion(DEV_FEED) else null
    val latest = selectCandidateVersion(installed, stable, dev)
    // 取得失敗時も連続した起動で再試行せず、以前のチャンネルの結果を残さない。
    prefs.edit()
        .putLong("last_check_ms", System.currentTimeMillis())
        .putString("last_installed_version", installed)
        .putString("last_remote_version", latest)
        .apply()
    return latest
}

/** 権限フックとは引数の許容範囲で区別し、両方とも DEX では onCreate(Activity) とする。 */
fun onCreate(activity: Activity?) {
    if (activity == null || isLegacyMicrog()) return
    val reference = WeakReference(activity)
    val handler = Handler(activity.mainLooper)
    handler.postDelayed(Runnable {
        val host = reference.get() ?: return@Runnable
        if (host.isFinishing || host.isDestroyed || !checking.compareAndSet(false, true)) return@Runnable
        val context = host.applicationContext
        try {
            val thread = Thread(Runnable {
                try {
                    Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND)
                    checkForUpdate(context, reference, handler)
                } catch (_: RuntimeException) {
                    // 保存領域などを利用できない場合も本体の処理を続ける。
                } finally {
                    checking.set(false)
                }
            }, "MicrogUpdateCheck")
            thread.isDaemon = true
            thread.start()
        } catch (_: RuntimeException) {
            checking.set(false)
        }
    }, 2500L)
}

private fun checkForUpdate(context: Context, reference: WeakReference<Activity>, handler: Handler) {
    val installed = installedVersion(context) ?: return
    val prefs = updatePreferences(context)
    val latest = remoteVersion(context, installed, prefs) ?: return
    val ignored = prefs.getString("ignored_version", null)
    val lastPrompt = prefs.getString("last_prompt_version", null)
    val lastPromptMs = prefs.getLong("last_prompt_ms", 0L)
    if (!shouldNotifyUpdate(installed, latest, ignored, lastPrompt, lastPromptMs, System.currentTimeMillis())) return

    handler.post(Runnable {
        val host = reference.get() ?: return@Runnable
        if (host.isFinishing || host.isDestroyed || !host.hasWindowFocus()) return@Runnable
        val manager = host.fragmentManager
        if (manager.isDestroyed || manager.isStateSaved || manager.findFragmentByTag(TAG) != null ||
            !installed.equals(installedVersion(host)) || isDialogPendingOrShowing(host)) return@Runnable
        val args = Bundle()
        args.putString("installed", installed)
        args.putString("latest", latest)
        val dialog = `MicrogUpdateNotifier$UpdateDialog`()
        dialog.arguments = args
        dialog.show(manager, TAG)
    })
}

private fun tryOpen(host: Activity, intent: Intent): Boolean {
    return try {
        host.startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: SecurityException) {
        false
    }
}

private fun openUpdater(host: Activity, latest: String) {
    val settings = Intent().setClassName(microgServicePackage(), "org.microg.gms.ui.MainSettingsActivity")
        .putExtra("extra_check_update", true)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
    if (!tryOpen(host, settings)) {
        val tag = URLEncoder.encode(latest, "UTF-8")
        tryOpen(host, Intent(Intent.ACTION_VIEW, Uri.parse("$RELEASES/tag/$tag")))
    }
}

/** 画面回転で復元した場合も、現在の提供元とバージョンを確認してから通知する。 */
class `MicrogUpdateNotifier$UpdateDialog` : DialogFragment(), DialogInterface.OnClickListener {
    private var recordPrompt = false

    override fun onCreateDialog(state: Bundle?): Dialog {
        val host = activity ?: throw IllegalStateException()
        val japanese = "ja".equals(host.resources.configuration.locales[0].language)
        val installed = arguments.getString("installed")
        val latest = arguments.getString("latest")
        val change = "$installed → $latest"
        recordPrompt = state == null
        return AlertDialog.Builder(host)
            .setTitle(if (japanese) "Morphe MicroG の更新" else "Morphe MicroG update")
            .setMessage(
                if (japanese) "新しいバージョンが利用できます。\n\n$change"
                else "A new version is available.\n\n$change"
            )
            .setPositiveButton(if (japanese) "更新する" else "Update", this)
            .setNeutralButton(if (japanese) "このバージョンを無視" else "Skip this version", this)
            .setNegativeButton(if (japanese) "後で" else "Later", this)
            .create()
    }

    override fun onActivityCreated(state: Bundle?) {
        // ダイアログの自動再表示を避け、引数から作った画面を onStart の再確認後に表示する。
        super.onActivityCreated(null)
    }

    private fun stillApplies(host: Activity): Boolean {
        if (host.isFinishing || host.isDestroyed) return false
        val current = installedVersion(host) ?: return false
        return current.equals(arguments.getString("installed")) && compareVersions(arguments.getString("latest"), current) > 0
    }

    override fun onStart() {
        val host = activity
        if (host == null || !stillApplies(host) || isDialogPendingOrShowing(host)) {
            dismissAllowingStateLoss()
            super.onStart()
            return
        }
        super.onStart()
        if (recordPrompt) {
            updatePreferences(host).edit()
                .putString("last_prompt_version", arguments.getString("latest"))
                .putLong("last_prompt_ms", System.currentTimeMillis())
                .apply()
            recordPrompt = false
        }
    }

    override fun onClick(dialog: DialogInterface, which: Int) {
        if (which == DialogInterface.BUTTON_NEGATIVE) return
        val host = activity ?: return
        if (!stillApplies(host)) return
        val latest = arguments.getString("latest") ?: return
        when (which) {
            DialogInterface.BUTTON_POSITIVE -> openUpdater(host, latest)
            DialogInterface.BUTTON_NEUTRAL -> updatePreferences(host).edit().putString("ignored_version", latest).apply()
        }
    }
}
