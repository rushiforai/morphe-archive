// patches/src/main/kotlin/app/zaxor/patches/snapchat/shared/SnapchatConstants.kt
// Portions derived from josselinonduty/morphe-patches (GPL-3.0).

package app.zaxor.patches.snapchat.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

internal object SnapchatConstants {
    const val PACKAGE_NAME = "com.snapchat.android"
    const val EXTENSION_MPE = "extensions/snapchat.mpe"
    const val RUNTIME_CLASS = "Lapp/zaxor/extension/snapchat/SnapchatRuntime;"
    const val SETTINGS_CLASS = "Lapp/zaxor/extension/snapchat/SnapchatSettings;"
    const val HOOKS_CLASS = "Lapp/zaxor/extension/snapchat/SnapchatHooks;"
    const val SETTINGS_ACTIVITY_NAME = "app.zaxor.extension.snapchat.SnapchatSettingsActivity"

    val COMPATIBILITY_SNAPCHAT = Compatibility(
        name = "Snapchat",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFFFC00,
        targets = listOf(
            AppTarget(version = "14.35.1.0", minSdk = 26),
            AppTarget(version = "14.33.1.0", minSdk = 26),
        ),
    )
}

internal enum class SnapchatFeatureId(val id: String) {
    DISABLE_ADS_BLIZZARD("disable_ads_blizzard"),
    DISABLE_LOCATION("disable_location"),
    DISABLE_SCREENSHOT_DETECTION("disable_screenshot_detection"),
    HIDE_MY_AI_TEAM_SNAP("hide_my_ai_team_snap"),
    SHOW_DISCLAIMER("show_disclaimer"),
    PRIVACY_RECENTS_SHIELD("privacy_recents_shield"),
    DISPLAY_COMFORT("display_comfort"),
    FLOATING_PILL_AND_DIAG("floating_pill_and_diag"),
    CLONE_PACKAGE_BRANDING("clone_package_branding"),
}

internal fun MutableMethod.snapLocalCount(): Int {
    val impl = implementation ?: return 0
    var params = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    for (p in parameterTypes) params += if (p.toString() == "J" || p.toString() == "D") 2 else 1
    return (impl.registerCount - params).coerceAtLeast(0)
}

internal fun markSnapchatFeatureApplied(feature: SnapchatFeatureId) {
    val cls = mutableClassDefByOrNull(SnapchatConstants.RUNTIME_CLASS) ?: return
    val m = cls.methods.firstOrNull { it.name == "onApplicationCreate" && it.parameterTypes.size == 1 && it.implementation != null } ?: return
    if (m.snapLocalCount() < 1) return
    m.addInstructions(0, "const-string v0, \"${feature.id}\"\ninvoke-static { v0 }, ${SnapchatConstants.SETTINGS_CLASS}->markApplied(Ljava/lang/String;)V")
}

internal fun hookSnapEarlyReturnVoid(method: MutableMethod, predicate: String): Boolean {
    if (method.implementation == null || method.snapLocalCount() < 1) return false
    val orig = method.getInstruction(0)
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, ${SnapchatConstants.HOOKS_CLASS}->$predicate()Z
            move-result v0
            if-eqz v0, :zaxor_snap_cont
            return-void
        """.trimIndent(),
        ExternalLabel("zaxor_snap_cont", orig),
    )
    return true
}

internal fun hookSnapReturnBool(method: MutableMethod, filterMethod: String): Boolean {
    val impl = method.implementation ?: return false
    val rets = impl.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN }
    if (rets.isEmpty() || rets.any { ((it.value as? OneRegisterInstruction)?.registerA ?: 999) >= 256 }) return false
    for ((idx, insn) in rets.asReversed()) {
        val reg = (insn as OneRegisterInstruction).registerA
        method.replaceInstruction(idx, "invoke-static/range { v$reg .. v$reg }, ${SnapchatConstants.HOOKS_CLASS}->$filterMethod(Z)Z")
        method.addInstructions(idx + 1, "move-result v$reg\nreturn v$reg")
    }
    return true
}
