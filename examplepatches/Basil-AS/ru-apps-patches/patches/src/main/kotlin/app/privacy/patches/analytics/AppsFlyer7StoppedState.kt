package app.privacy.patches.analytics

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.privacy.patches.vpn.appInterfaceHash
import app.shared.intConstant
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.util.ReferenceUtil

internal data class AppsFlyer7Fingerprint(val descriptor: String, val size: Int, val sha256: String)

// AppsFlyer 7.0.1 in the supplied Yandex Maps 31.1.5 / 739740290 APK.
// Pin the state read and its public start/session/request/callback relationships.
// This profile must not be generalized by an obfuscated class name alone.
internal val mapsAppsFlyer7Profile = listOf(
    AppsFlyer7Fingerprint("Lcom/appsflyer/internal/AFf1fSDK;->AFLogger()Z", 14,
        "4b8e7aaef842f1d10c06fad0aa95b66ddaeedaee02e89f44b9d6ad7bd9264edc"),
    AppsFlyer7Fingerprint("Lcom/appsflyer/internal/AFa1tSDK;->isStopped()Z", 6,
        "d53e9ea342c6457696fb7c2c53b95a6bf7b33b60baf21eba01126123db0e2cd5"),
    AppsFlyer7Fingerprint("Lcom/appsflyer/internal/AFa1tSDK;->stop(ZLandroid/content/Context;)V", 22,
        "1dbfaca201b5f2982a7ae3b2909882a11c9c0f41fa83a2dd9a16e4ad2a676b39"),
    AppsFlyer7Fingerprint("Lcom/appsflyer/internal/AFa1tSDK;->start()V", 3,
        "3936ed74c491766d801a66532260ec3205baf6a3bd4f9f7edb24f19a034eec48"),
    AppsFlyer7Fingerprint("Lcom/appsflyer/internal/AFa1tSDK;->start(Lcom/appsflyer/share/attribution/AppsFlyerRequestListener;)V", 2,
        "c9e3772aec8fb8ca1fea408459619b187532cc8e8b15f26e8da0d058bf874fd8"),
    AppsFlyer7Fingerprint("Lcom/appsflyer/internal/AFa1tSDK;->unregisterClient(Lcom/appsflyer/share/attribution/AppsFlyerRequestListener;)V", 71,
        "5185cb21d9eadc422d4de863d126b782e34976536369ba6fc5e4dbf8433e6788"),
    AppsFlyer7Fingerprint("Lcom/appsflyer/internal/AFa1tSDK;->AFKeystoreWrapper(Lcom/appsflyer/share/attribution/AppsFlyerRequestListener;)V", 18,
        "cba5bcc6c448738a1c3a97c15c1a567a5605d006094edbb7f3a58f789cf86407"),
    AppsFlyer7Fingerprint("Lcom/appsflyer/internal/AFe1kSDK;->registerClient()Lcom/appsflyer/internal/AFd1cSDK;", 90,
        "82308bc4e2edde22dc22cd43cdd12b277b6adf44f85284138c2714d467159ec8"),
)

internal fun Method.verifyAppsFlyer7Fingerprint(spec: AppsFlyer7Fingerprint) {
    require(ReferenceUtil.getMethodDescriptor(this) == spec.descriptor &&
        appInterfaceHash(0, spec.size - 1) == spec.sha256) {
        "AppsFlyer 7 fingerprint changed: ${spec.descriptor}"
    }
}

/** Planning is read-only; it must finish for every profile method before mutation. */
internal fun Method.prepareStoppedStateReturn(spec: AppsFlyer7Fingerprint): Pair<Int, Int> {
    verifyAppsFlyer7Fingerprint(spec)
    require(returnType == "Z" && parameterTypes.isEmpty()) { "Expected a boolean AppsFlyer stopped-state getter" }
    val returns = instructionsOrNull!!.mapIndexedNotNull { index, instruction ->
        if (instruction.opcode == Opcode.RETURN) index to (instruction as OneRegisterInstruction).registerA else null
    }.toList()
    require(returns.size == 1) { "Expected one normal AppsFlyer stopped-state return" }
    return returns.single()
}

internal fun MutableMethod.applyStoppedStateReturn(edit: Pair<Int, Int>) {
    val (index, register) = edit
    // Keep every original state/parity side effect and throw path. Preserve the
    // old RETURN's MethodLocation so incoming labels execute the forced value.
    replaceInstruction(index, intConstant(register, 1))
    addInstructions(index + 1, "return v$register")
}
