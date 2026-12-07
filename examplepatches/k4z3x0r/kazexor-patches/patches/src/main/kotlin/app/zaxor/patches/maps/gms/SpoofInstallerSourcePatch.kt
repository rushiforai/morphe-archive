package app.zaxor.patches.maps.gms

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.ownExtensionClass
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val INSTALLER_SPOOF = "Lapp/zaxor/extension/maps/MapsInstallerSpoof;"
private const val SHIM_SIG =
    "$INSTALLER_SPOOF->getInstallerPackageName(Landroid/content/pm/PackageManager;Ljava/lang/String;)Ljava/lang/String;"
private const val SHIM_INFO_SIG =
    "$INSTALLER_SPOOF->getInstallSourceInfo(Landroid/content/pm/PackageManager;Ljava/lang/String;)Landroid/content/pm/InstallSourceInfo;"

/**
 * Shims PackageManager.getInstallerPackageName(String) across Google Maps so sideloaded
 * patched builds report "com.android.vending" (Google Play Store) for Maps' own package.
 */
@Suppress("unused")
val spoofInstallerSourcePatch = bytecodePatch(
    name = "Spoof Play Store installer",
    description = "Reports com.android.vending (Google Play Store) to Maps' internal installer checks " +
        "so sideloaded installs avoid non-Play degradation paths. Live-toggleable in Customization.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch)

    execute {
        val sites = mutableListOf<Pair<String, Method>>()
        classDefForEach { cls ->
            if (ownExtensionClass(cls.type)) return@classDefForEach
            for (m in cls.methods) {
                if (m.implementation?.instructions?.any { it.isGetInstallerPackageName() || it.isGetInstallSourceInfo() } == true) {
                    sites += cls.type to m
                }
            }
        }
        if (sites.isEmpty()) {
            throw PatchException("Spoof Play Store installer: no getInstallerPackageName call found")
        }

        var replaced = 0
        for ((type, found) in sites) {
            val method = mutableClassDefBy(type).methods.single {
                it.name == found.name && it.returnType == found.returnType &&
                    it.parameterTypes.map(CharSequence::toString) == found.parameterTypes.map(CharSequence::toString)
            }
            val code = method.implementation!!.instructions
            for (idx in code.indices.filter { code[it].isGetInstallerPackageName() || code[it].isGetInstallSourceInfo() }) {
                val ins = code[idx]
                val targetSig = if (ins.isGetInstallSourceInfo()) SHIM_INFO_SIG else SHIM_SIG
                val replacement = when (ins) {
                    is RegisterRangeInstruction ->
                        "invoke-static/range { v${ins.startRegister} .. v${ins.startRegister + 1} }, $targetSig"
                    is FiveRegisterInstruction ->
                        "invoke-static { v${ins.registerC}, v${ins.registerD} }, $targetSig"
                    else -> throw PatchException("Spoof Play Store installer: unexpected call shape in $type->${method.name}")
                }
                method.replaceInstruction(idx, replacement)
                replaced++
            }
        }
        if (replaced == 0) {
            throw PatchException("Spoof Play Store installer: failed to rewrite any call site")
        }
        markZaxorPatched("installerSpoofPatched")
    }
}

private fun Instruction.isGetInstallerPackageName(): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return false
    val mr = (this as ReferenceInstruction).reference as? MethodReference ?: return false
    return mr.definingClass == "Landroid/content/pm/PackageManager;" &&
        mr.name == "getInstallerPackageName" &&
        mr.returnType == "Ljava/lang/String;" &&
        mr.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
}

private fun Instruction.isGetInstallSourceInfo(): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return false
    val mr = (this as ReferenceInstruction).reference as? MethodReference ?: return false
    return mr.definingClass == "Landroid/content/pm/PackageManager;" &&
        mr.name == "getInstallSourceInfo" &&
        mr.returnType == "Landroid/content/pm/InstallSourceInfo;" &&
        mr.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
}
