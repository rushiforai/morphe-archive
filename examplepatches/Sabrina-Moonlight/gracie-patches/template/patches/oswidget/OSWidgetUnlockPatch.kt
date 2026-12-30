package app.template.patches.oswidget

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.cert.extractApkCertificatePatch
import app.template.patches.shared.firebase.spoofFirebaseCertHashPatch
import app.template.patches.shared.installer.spoofInstallSourcePatch
import app.template.patches.shared.signature.spoofSignatureVerificationPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private val OS_WIDGET = Compatibility(
    name = "OS Widget",
    packageName = "com.oswidget.app",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x2196F3,
    targets = listOf(AppTarget(version = "1.1.11")),
)

private const val OS_WIDGET_APP = "Lcom/oswidget/app/OSWidgetApp;"
private const val PAIRIP_APP = "Lcom/pairip/application/Application;"
private const val SIGNATURE_HOOK = "Lapp/template/extension/extension/SignatureHookApp;"
private const val ANDROID_APP = "Landroid/app/Application;"
private const val CONTEXT_WRAPPER = "Landroid/content/ContextWrapper;"

private object PairipCheckLicenseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

/**
 * OS Widget 1.1.11 — unlock + fix touch offset.
 *
 * Cause of clicks landing left of the finger:
 * 1) spoofSignature setSuperClass(OSWidgetApp → SignatureHookApp) without
 *    rewriting <init>/invoke-super (Application vs ContextWrapper).
 * 2) SignatureHookApp.clearParcelCreators() wipes Parcel.mCreators /
 *    sPairedCreators system-wide; that can desync Window/Insets/Motion
 *    parcelables and shift touch coordinates.
 *
 * This patch runs after shared signature spoof and:
 * - rewrites every OSWidgetApp lifecycle super to SignatureHookApp
 * - nops clearParcelCreators (keep PackageInfo.CREATOR swap only)
 * - fixes PairIP recursive attachBaseContext
 * - nops PairIP license + MobileAds.initialize
 */
@Suppress("unused")
val oSWidgetUnlockPatch = bytecodePatch(
    name = "OS Widget unlock and touch fix",
    description = "Fixes the touch offset, disables PairIP, and removes ads.",
    default = true,
) {
    compatibleWith(OS_WIDGET)

    dependsOn(
        extractApkCertificatePatch,
        spoofFirebaseCertHashPatch,
        spoofInstallSourcePatch,
        spoofSignatureVerificationPatch,
    )

    execute {
        fixOsWidgetAppHierarchy()
        nopClearParcelCreators()
        fixPairipApplicationSuper()
        runCatching { PairipCheckLicenseFingerprint.method.returnEarly() }
        nopMobileAdsInitialize()
    }
}

private fun fixOsWidgetAppHierarchy() {
    val clazz = runCatching { mutableClassDefBy(OS_WIDGET_APP) }.getOrNull() ?: return

    if (clazz.superclass != SIGNATURE_HOOK) {
        clazz.setSuperClass(SIGNATURE_HOOK)
    }

    clazz.methods.forEach { method ->
        when {
            method.name == "<init>" && method.parameterTypes.isEmpty() -> {
                // invoke-direct Application → SignatureHookApp
                rewriteDirectInit(method, ANDROID_APP, SIGNATURE_HOOK)
            }
            method.name == "onCreate" && method.parameterTypes.isEmpty() -> {
                rewriteInvokeSuper(method, ANDROID_APP, SIGNATURE_HOOK)
            }
            method.name == "onConfigurationChanged" -> {
                rewriteInvokeSuper(method, ANDROID_APP, SIGNATURE_HOOK)
            }
            method.name == "attachBaseContext" -> {
                // Stock: invoke-super ContextWrapper — invalid once super is SignatureHookApp
                rewriteInvokeSuper(method, CONTEXT_WRAPPER, SIGNATURE_HOOK)
                rewriteInvokeSuper(method, ANDROID_APP, SIGNATURE_HOOK)
            }
        }
    }
}

/**
 * Keep PackageInfo.CREATOR swap; do not wipe the global Parcel creator maps
 * (those maps are shared with system types used for windows/touch).
 */
private fun nopClearParcelCreators() {
    val clazz = runCatching { mutableClassDefBy(SIGNATURE_HOOK) }.getOrNull() ?: return
    clazz.methods
        .filter { it.name == "clearParcelCreators" }
        .forEach { it.returnEarly() }
}

private fun fixPairipApplicationSuper() {
    val clazz = runCatching { mutableClassDefBy(PAIRIP_APP) }.getOrNull() ?: return
    clazz.methods
        .filter { it.name == "attachBaseContext" }
        .forEach { method ->
            // Self-super recursive call → real parent OSWidgetApp
            rewriteInvokeSuper(method, PAIRIP_APP, OS_WIDGET_APP)
        }
}

private fun nopMobileAdsInitialize() {
    runCatching {
        mutableClassDefBy("Lcom/google/android/gms/ads/MobileAds;")
            .methods
            .filter { it.name == "initialize" }
            .forEach { it.returnEarly() }
    }
}

private fun rewriteDirectInit(method: MutableMethod, fromType: String, toType: String) {
    val impl = method.implementation ?: return
    impl.instructions.forEachIndexed { index, instruction ->
        if (instruction.opcode != Opcode.INVOKE_DIRECT) return@forEachIndexed
        val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            ?: return@forEachIndexed
        if (ref.definingClass == fromType && ref.name == "<init>") {
            method.replaceInstruction(index, "invoke-direct {p0}, $toType-><init>()V")
        }
    }
}

private fun rewriteInvokeSuper(method: MutableMethod, fromType: String, toType: String) {
    val impl = method.implementation ?: return
    impl.instructions.forEachIndexed { index, instruction ->
        if (instruction.opcode != Opcode.INVOKE_SUPER) return@forEachIndexed
        val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            ?: return@forEachIndexed
        if (ref.definingClass != fromType) return@forEachIndexed

        val params = ref.parameterTypes.joinToString("")
        val regs = buildString {
            append("p0")
            var p = 1
            ref.parameterTypes.forEach { type ->
                append(", p$p")
                p += if (type == "J" || type == "D") 2 else 1
            }
        }
        method.replaceInstruction(
            index,
            "invoke-super {$regs}, $toType->${ref.name}($params)${ref.returnType}",
        )
    }
}
