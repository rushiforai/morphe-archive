@file:JvmName("MicrogPermissions")
@file:Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")

package app.antigravitypatch

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.app.DialogFragment
import android.content.Context
import android.content.DialogInterface
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.content.pm.PermissionInfo
import android.os.Bundle
import android.os.Handler

private const val PREFS = "morphe_microg_permissions"
private const val TAG = "morphe.microg.account.permissions"
private const val REQUEST = 0x6d47

private fun extendedPermission() = microgAccountType() + ".gms.EXTENDED_ACCESS"
private fun decisionKey() = "explanation_decided_v1_" + microgAccountType()

private fun preferences(activity: Activity): SharedPreferences =
    activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

private fun missingPermissions(activity: Activity): Array<String> {
    val access = extendedPermission()
    try {
        val permission = activity.packageManager.getPermissionInfo(access, 0)
        if (!microgServicePackage().equals(permission.packageName) || permission.protection != PermissionInfo.PROTECTION_DANGEROUS) {
            return emptyArray()
        }
    } catch (_: PackageManager.NameNotFoundException) {
        return emptyArray()
    } catch (_: SecurityException) {
        return emptyArray()
    }
    val accounts = activity.checkSelfPermission(Manifest.permission.GET_ACCOUNTS) != PackageManager.PERMISSION_GRANTED
    val extended = activity.checkSelfPermission(access) != PackageManager.PERMISSION_GRANTED
    return when {
        accounts && extended -> arrayOf(Manifest.permission.GET_ACCOUNTS, access)
        accounts -> arrayOf(Manifest.permission.GET_ACCOUNTS)
        extended -> arrayOf(access)
        else -> emptyArray()
    }
}

private fun needsExplanation(activity: Activity?): Boolean =
    activity != null && !activity.isFinishing && !activity.isDestroyed &&
        available(activity) && !preferences(activity).getBoolean(decisionKey(), false) && missingPermissions(activity).size != 0

/** 表示要求がまだフラグメントに反映されていない間も、初回の権限説明を優先する。 */
internal fun isDialogPendingOrShowing(activity: Activity): Boolean =
    activity.fragmentManager.findFragmentByTag(TAG) != null || needsExplanation(activity)

/** 有効な MicroG が権限を提供している場合に限り、提供元ごとに初回の選択を促す。 */
fun onCreate(activity: Activity) {
    // 本体の super.onCreate とフラグメントの復元が済んでから表示する。
    Handler(activity.mainLooper).post(Runnable {
        if (!needsExplanation(activity)) return@Runnable
        val manager = activity.fragmentManager
        if (!manager.isDestroyed && !manager.isStateSaved && manager.findFragmentByTag(TAG) == null) {
            `MicrogPermissions$PermissionDialog`().show(manager, TAG)
        }
    })
}

/** 画面回転後もシステムが同じクラス名と公開の引数なしコンストラクタで復元できるようにする。 */
class `MicrogPermissions$PermissionDialog` : DialogFragment(), DialogInterface.OnClickListener {
    private var shownKey = ""

    override fun onStart() {
        super.onStart()
        if (!needsExplanation(activity) || !shownKey.equals(decisionKey())) dismissAllowingStateLoss()
    }

    override fun onCreateDialog(state: Bundle?): Dialog {
        val host = activity ?: throw IllegalStateException()
        available(host)
        shownKey = decisionKey()
        val service = if (isLegacyMicrog()) "microG RE" else "Morphe MicroG"
        val japanese = "ja".equals(host.resources.configuration.locales[0].language)
        return AlertDialog.Builder(host)
            .setTitle(if (japanese) "Antigravity のアカウントへのアクセス" else "Account access for Antigravity")
            .setMessage(
                if (japanese) "$service で Google アカウントを使うために、次の画面で権限を確認します。Android では「連絡先」や「不明な操作」と表示される場合があります。後からアプリ情報で権限を変更できます。"
                else "Antigravity needs permission to access your Google account through $service. Android may label these permissions Contacts or an unknown action. You can change them later in App info."
            )
            .setPositiveButton(if (japanese) "続行" else "Continue", this)
            .setNegativeButton(if (japanese) "後で" else "Not now", this)
            .create()
    }

    private fun rememberDecision() {
        val host = activity ?: return
        preferences(host).edit().putBoolean(shownKey, true).apply()
    }

    override fun onClick(dialog: DialogInterface, which: Int) {
        rememberDecision()
        val host = activity ?: return
        if (which == DialogInterface.BUTTON_POSITIVE && !host.isFinishing && !host.isDestroyed &&
            available(host) && shownKey.equals(decisionKey())) {
            val missing = missingPermissions(host)
            if (missing.size != 0) host.requestPermissions(missing, REQUEST)
        }
    }

    override fun onCancel(dialog: DialogInterface) {
        rememberDecision()
        super.onCancel(dialog)
    }
}
