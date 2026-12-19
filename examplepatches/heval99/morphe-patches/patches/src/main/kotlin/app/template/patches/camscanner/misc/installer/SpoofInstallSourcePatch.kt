package app.template.patches.camscanner.misc.installer

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.template.patches.shared.Constants.COMPATIBILITY_CAMSCANNER
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PACKAGE_MANAGER = "Landroid/content/pm/PackageManager;"
private const val INSTALL_SOURCE_INFO = "Landroid/content/pm/InstallSourceInfo;"
private const val SESSION_INFO = "Landroid/content/pm/PackageInstaller\$SessionInfo;"
private val PACKAGE_NAME_REGEX = Regex("^[a-z]\\w*(\\.[a-z]\\w*)+\$")
private const val PACKAGE_SOURCE_STORE = 2

private val installerPackageNameOption = stringOption(
    key = "installerPackageName",
    default = "com.android.vending",
    values = mapOf(
        "Google Play Store" to "com.android.vending",
        "Samsung Galaxy Store" to "com.sec.android.app.samsungapps",
        "Huawei AppGallery" to "com.huawei.appmarket",
        "Amazon Appstore" to "com.amazon.venezia",
    ),
    title = "Installer package",
    description = "The installer package CamScanner should see. Google Play is the default.",
    required = true,
) { it != null && PACKAGE_NAME_REGEX.matches(it) }

private fun Instruction.methodReferenceOrNull(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

private fun MethodReference.isInstallerNameGetter(): Boolean {
    val params = parameterTypes.map { it.toString() }
    return (definingClass == PACKAGE_MANAGER &&
        name == "getInstallerPackageName" &&
        params == listOf("Ljava/lang/String;") &&
        returnType == "Ljava/lang/String;") ||
        (definingClass == INSTALL_SOURCE_INFO &&
            name in setOf(
                "getInitiatingPackageName",
                "getInstallingPackageName",
                "getOriginatingPackageName",
                "getUpdateOwnerPackageName",
            ) &&
            params.isEmpty() &&
            returnType == "Ljava/lang/String;") ||
        (definingClass == SESSION_INFO &&
            name in setOf(
                "getInstallerPackageName",
                "getInstallInitiatingPackageName",
                "getInstallOriginatingPackageName",
            ) &&
            params.isEmpty() &&
            returnType == "Ljava/lang/String;")
}

private fun MethodReference.isPackageSourceGetter(): Boolean =
    definingClass == INSTALL_SOURCE_INFO &&
        name == "getPackageSource" &&
        parameterTypes.isEmpty() &&
        returnType == "I"

private fun Instruction.isInstallSourceTarget(): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return false
    val call = methodReferenceOrNull() ?: return false
    return call.isInstallerNameGetter() || call.isPackageSourceGetter()
}

/**
 * CamScanner reads the installer package (IntentUtil and its SDKs) and reports it with the
 * server request; a sideloaded/re-signed build reports null or a non-Play installer. This rewrites
 * every present installer getter result to [installerPackageNameOption] (or
 * InstallSourceInfo.PACKAGE_SOURCE_STORE for the int getter), matching the "Spoof install source"
 * part of the build the issue #228 reporter confirmed works. The PackageManager/InstallSourceInfo/
 * SessionInfo getter variants with no call sites in this APK are handled too.
 */
@Suppress("unused")
val spoofInstallSourcePatch = bytecodePatch(
    name = "Spoof install source",
    description = "Makes CamScanner think it was installed from the Play Store, so its cloud scanner accepts the re-signed build.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAMSCANNER)
    installerPackageNameOption()

    execute {
        val targetInstaller = installerPackageNameOption.value ?: "com.android.vending"
        var patchedCalls = 0

        classDefForEach { classDef ->
            val hasTarget = classDef.methods.any { method ->
                method.implementation?.instructions?.any { it.isInstallSourceTarget() } == true
            }
            if (!hasTarget) return@classDefForEach

            mutableClassDefBy(classDef).methods.forEach { method ->
                val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                instructions.forEachIndexed { index, instruction ->
                    if (!instruction.isInstallSourceTarget()) return@forEachIndexed
                    val call = instruction.methodReferenceOrNull()
                        ?: throw PatchException("installer getter reference missing at index $index")
                    val isInt = call.isPackageSourceGetter()
                    val expectedMoveOpcode = if (isInt) Opcode.MOVE_RESULT else Opcode.MOVE_RESULT_OBJECT
                    val next = instructions.getOrNull(index + 1)
                    if (next?.opcode != expectedMoveOpcode) {
                        // A discarded getter result cannot be replaced here; fail only when the
                        // getter actually produced a value that changed shape unexpectedly.
                        if (next?.opcode == Opcode.MOVE_RESULT || next?.opcode == Opcode.MOVE_RESULT_OBJECT) {
                            throw PatchException(
                                "unexpected move opcode ${next.opcode} after $call in ${classDef.type}.${method.name}",
                            )
                        }
                        return@forEachIndexed
                    }
                    val register = (next as OneRegisterInstruction).registerA
                    val replacement = if (isInt) {
                        "const/16 v$register, 0x$PACKAGE_SOURCE_STORE"
                    } else {
                        "const-string v$register, \"$targetInstaller\""
                    }
                    method.replaceInstruction(index + 1, replacement)
                    patchedCalls++
                }
            }
        }

        if (patchedCalls == 0) {
            throw PatchException("no PackageManager/InstallSourceInfo installer getter call sites found")
        }
    }
}
