package app.morphe.patches.google.common

import app.morphe.patches.google.common.versions.gemini444
import app.morphe.patches.google.common.versions.gemini10995038376
import app.morphe.patches.google.common.versions.gemini101009090390
import app.morphe.patches.google.common.versions.gemini101029085851
import app.morphe.patches.google.common.versions.google178215Sa
import app.morphe.patches.google.common.versions.google178215Ve
import app.morphe.patches.google.common.versions.google178219Ve
import app.morphe.patches.google.common.versions.google178416Ve
import app.morphe.patches.google.common.versions.google178416Sa
import app.morphe.patches.google.common.versions.google178519Ve
import app.morphe.patches.google.common.versions.google178520Ve
import app.morphe.patches.google.common.versions.google178520Sa
import app.morphe.patches.google.common.versions.google178610Sa
import app.morphe.patches.google.common.versions.google178610Ve
import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

enum class HookId(val displayName: String) {
    DEVICE_COMPLIANCE_FEATURE("microGローカル機能無効化の停止"),
    DEVICE_COMPLIANCE_REDIRECT("microG認定画面への転送抑止"),
    WORK_PROFILE_BYPASS("Work Profile 制限バイパス"),
    WORK_PROFILE_ELIGIBILITY("Work Profile 利用資格"),
    MICROG_RUNTIME_PERMISSIONS("microG 初回権限要求"),
    GMS_CORE_REDIRECT("GMS 接続先リダイレクト"),
    GMS_SIGNATURE_BYPASS("GMS 可用性検証"),
    GMS_CERTIFICATE_VERIFIER("GMS 証明書検証"),
    GEMINI_TARGET_REDIRECT("Gemini 連携先"),
    GEMINI_ERROR_LOGO_FALLBACK("Gemini エラー画面の画像フォールバック"),
    SPLIT_RESTRICTION_REMOVAL("Split 制約解除"),
    APP_LABEL_UPDATE("アプリ表示名"),
    PROCESS_NAME_REDIRECT("プロセス名正規化"),
    MAIN_PROCESS_CHECK("アカウントストアのプロセス判定"),
    PACKAGE_CLONE_REDIRECT("クローンパッケージ参照"),
    CONVERSATION_UPDATE_WARNING("会話の更新要求警告"),
    GEMINI_ACCOUNT_AVATAR("アカウントごとのプロフィール表示"),
    GEMINI_PRIMARY_LOCALE("Gemini のメイン言語を端末に保存"),
    GEMINI_VOICE_LANGUAGES("Gemini が聞き取る言語"),
    GEMINI_TASK_SWITCH("Chat / Task切り替えの表示"),
    GEMINI_TASK_HISTORY("GeminiのTask会話履歴"),
    GEMINI_MANAGED_PROFILE_GATE("Geminiの管理プロファイル判定"),
    GEMINI_ASSISTANT_ACTIVATION("Geminiアシスタントオーバーレイの起動判定"),
    GEMINI_DRIVE_SELECTION("Drive の添付ファイル選択"),
    GEMINI_LOCATION_FALLBACK("Geminiの位置情報取得フォールバック"),
    GEMINI_MODEL_POLICY("Geminiのモデル利用条件の更新"),
    GEMINI_NATIVE_UI("Geminiのモデル選択、ナビゲーションとメディアUI"),
    GEMINI_HAPTICS("Geminiの触覚フィードバック"),
    GEMINI_HAPTICS_VIBRATOR("Geminiの波形振動"),
    GEMINI_HAPTICS_COMPOSE("GeminiのCompose設定"),
    GEMINI_HAPTICS_SETTINGS_LIST("Geminiの設定一覧"),
    GEMINI_HAPTICS_GROUPED_SETTINGS("Geminiのカテゴリ付き設定"),
    ACCOUNT_SWITCH_LOCK_BYPASS("無効: アカウントロック省略"),
    ACCOUNT_SYNC_LOOP_FIX("無効: Binder 成功偽装"),
    ACCOUNT_CONVERT_FALLBACK("無効: 固定 AccountId")
}

/** Version-sensitive targets and observed constraints. Algorithms stay in patch files. */
data class TargetSpec(
    val className: String? = null,
    val methodName: String? = null,
    val methodDescriptor: String? = null,
    val fieldName: String? = null,
    val fieldType: String? = null,
    val anchorStrings: List<String> = emptyList(),
    val methodSignatures: List<String> = emptyList(),
    val expectedMatches: Int? = null,
    val integers: Map<String, Int> = emptyMap(),
    val values: Map<String, String> = emptyMap(),
    val enabled: Boolean = true,
    val description: String = ""
) {
    fun int(name: String): Int = integers.getValue(name)
    fun value(name: String): String = values.getValue(name)
    fun matches(method: MethodReference): Boolean =
        (className == null || method.definingClass == className) &&
        (methodName == null || method.name == methodName) &&
        (methodDescriptor == null || "(${method.parameterTypes.joinToString("")})${method.returnType}" == methodDescriptor)
}

data class AppVersionProfile(
    val appName: String,
    val packageName: String,
    val versionName: String,
    val versionCode: String,
    val minSdk: Int,
    val inputSha256: Map<String, String>,
    val validation: List<String>,
    val hooks: Map<HookId, TargetSpec>
)

object VersionHookRegistry {
    // Add a new version file and register it here. Never widen a verified version to .*.
    val profiles: List<AppVersionProfile> = listOf(
        google178215Ve, google178215Sa, google178219Ve,
        google178416Ve, google178416Sa, google178519Ve, google178520Sa, google178520Ve,
        google178610Sa, google178610Ve,
        gemini10995038376, gemini101009090390, gemini101029085851, gemini444
    )

    init {
        check(profiles.map { it.packageName to it.versionName }.distinct().size == profiles.size)
        check(profiles.filter { it.packageName == "com.google.android.googlequicksearchbox" }.all {
            it.hooks[HookId.CONVERSATION_UPDATE_WARNING]?.enabled == true
        }) { "Every supported Google app version needs a conversation update hook" }
    }

    /**
     * Morphe's displayed compatibility uses the same exact versions as the execution guard.
     * Unregistered versions are still refused by [requireProfile] at patch time.
     */
    fun compatibility(vararg packageNames: String, hook: HookId? = null): Array<Compatibility> =
        packageNames.map { packageName ->
            val versions = profiles.filter {
                it.packageName == packageName && (hook == null || it.hooks[hook]?.enabled == true)
            }
            check(versions.isNotEmpty()) { "No verified versions for $packageName" }
            Compatibility(
                packageName = packageName,
                name = APP_NAMES.getValue(packageName),
                targets = versions.map { profile ->
                    val code = profile.versionCode.toInt()
                    if (packageName == "com.google.android.googlequicksearchbox") {
                        AppTarget(
                            version = profile.versionName,
                            versionCodes = mapOf(SupportedAbi.ARM64_V8A to code),
                            minSdk = profile.minSdk,
                        )
                    } else {
                        AppTarget(version = profile.versionName, versionCode = code, minSdk = profile.minSdk)
                    }
                },
            )
        }.toTypedArray()

    private val APP_NAMES = mapOf(
        "com.google.android.googlequicksearchbox" to "Google",
        "com.google.android.apps.bard" to "Gemini",
    )

    fun findProfile(packageName: String, versionName: String): AppVersionProfile? =
        profiles.singleOrNull { it.packageName == packageName && it.versionName == versionName }

    fun requireProfile(packageName: String, versionName: String, versionCode: String? = null): AppVersionProfile =
        (findProfile(packageName, versionName)
            ?: error("No verified hook profile for $packageName $versionName. Add a version file before patching."))
            .also {
                check(versionCode == null || it.versionCode == versionCode) {
                    "Unsupported versionCode $versionCode; expected ${it.versionCode} for ${it.versionName}"
                }
            }

    fun requireProfile(metadata: PackageMetadata): AppVersionProfile =
        requireProfile(metadata.packageName, metadata.versionName, metadata.versionCode)

    fun getTargetSpec(hookId: HookId, packageName: String, versionName: String): TargetSpec =
        requireEnabled(hookId, requireProfile(packageName, versionName).hooks.getValue(hookId))

    fun target(hookId: HookId, metadata: PackageMetadata): TargetSpec =
        requireEnabled(hookId, requireProfile(metadata).hooks.getValue(hookId))

    private fun requireEnabled(id: HookId, spec: TargetSpec): TargetSpec = spec.also {
        check(it.enabled) {
            "Unsupported historical experiment: ${id.name}. Deselect Account ID Fallback for Clone, Account Switch Lock Bypass, and Account Sync Binder Loop Fix. Use the default patches only."
        }
    }

    fun logHook(hookId: HookId, tier: String, status: String, detail: String = "") {
        val detailPart = if (detail.isNotEmpty()) " - $detail" else ""
        patchLogger.info("[HookRegistry] [${hookId.displayName}] [$tier] $status$detailPart")
    }
}
