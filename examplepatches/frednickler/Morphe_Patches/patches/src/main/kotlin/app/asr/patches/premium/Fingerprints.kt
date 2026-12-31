package app.asr.patches.premium

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches ASR's central Pro/Premium entitlement resolver (`Lds0;.a(Landroid/content/ContextWrapper;)Lrw8;` in v555).
 *
 * Matched via unobfuscated SKU & license package strings so it survives R8 renaming.
 */
internal object UnlockProFingerprint : Fingerprint(
    parameters = listOf("Landroid/content/ContextWrapper;"),
    strings = listOf(
        "asr_life_time_premium",
        "asr_subscription_annual_premium",
        "com.nll.asr.license",
    ),
)

/**
 * Matches ASR's integrity/tamper check handler (`Lvk6;.m(Ljava/lang/Object;)V` in v555)
 * that launches `com.nll.asr.ui.TemperedActivity` when the APK signature changes.
 */
internal object IntegrityCheckFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf(
        "appIntegrityFailed!!!",
        "observeRecorderServiceConnection() -> isConnected: ",
    ),
)
