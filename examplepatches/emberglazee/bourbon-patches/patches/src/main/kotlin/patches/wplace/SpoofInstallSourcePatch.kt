package patches.wplace

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import patches.common.AnchorState
import patches.common.PatchPass
import patches.common.methodRef
import patches.common.planPatchPass

/*
 * live.wplace.twa is a bubblewrap Trusted Web Activity (wplace.live) wrapped in Google Play's PairIP
 * licensing library (`com.pairip.application.Application` -> `LicenseClient.checkLicense(Context)` on
 * every startup; `com.pairip.licensecheck.LicenseClient` + `LicenseActivity`).
 *
 * Sideloaded stock behaviour: `LicenseClient.performLocalInstallerCheck()` asks
 * `PackageManager.getInstallSourceInfo(pkg).getInstallingPackageName()` and only passes when it
 * equals `com.android.vending` (system apps pass earlier via ApplicationInfo flags). A sideloaded
 * (non-Play) install therefore falls through to the full Play licensing service check; a
 * NOT_LICENSED verdict opens `LicenseActivity` in PAYWALL mode, sends Play's paywall PendingIntent
 * (the Play Store listing) and kills the process. On Android < 11 (API < 30) the local check is
 * skipped entirely and the full licensing check always runs.
 *
 * The patch rewrites the single `InstallSourceInfo.getInstallingPackageName()` result in
 * `performLocalInstallerCheck()` from the real PackageManager answer to the constant
 * `com.android.vending`. The local installer check then returns true, the client enters
 * LOCAL_CHECK_OK and the Play licensing / paywall / error-dialog / exit paths are never reached
 * (the background "report successful license check" call still happens, but its failures are
 * ignored once the local check has passed). The edit is dex-only: one instruction, no manifest or
 * resource change.
 *
 * Anchor: the `invoke-virtual {vN}, Landroid/content/pm/InstallSourceInfo;->getInstallingPackageName()Ljava/lang/String;`
 * call inside `LicenseClient.performLocalInstallerCheck()Z` (PairIP's names are un-obfuscated; the
 * class/instruction pair is unique in the 1.0.33 dex) followed by its `move-result-object vN`.
 * Post-patch the move-result is a `const-string vN, "com.android.vending"`; a second round detects
 * that exact shape and logs a skip instead of failing on the vanished move-result.
 */
private const val PATCH_NAME = "Spoof install source (Wplace)"
private const val PAIRIP_LICENSE_CLIENT = "Lcom/pairip/licensecheck/LicenseClient;"
private const val INSTALL_SOURCE_INFO = "Landroid/content/pm/InstallSourceInfo;"
private const val PLAY_STORE_PACKAGE = "com.android.vending"
private const val ANCHOR = "LicenseClient.performLocalInstallerCheck getInstallingPackageName"

@Suppress("unused")
val wplaceSpoofInstallSourcePatch = patch(
    name = PATCH_NAME,
    description = "Skips Wplace's startup \"get this app from Google Play\" check by reporting Google Play as the install source.",
) {
    compatibleWith(COMPATIBILITY_WPLACE)

    execute {
        val client = mutableClassDefByOrNull(PAIRIP_LICENSE_CLIENT)
            ?: error("Wplace: PairIP $PAIRIP_LICENSE_CLIENT not found - unsupported build")
        val checkMethod = client.methods.firstOrNull {
            it.name == "performLocalInstallerCheck" && it.returnType == "Z" &&
                it.parameterTypes.isEmpty()
        } ?: error("Wplace: PairIP LicenseClient.performLocalInstallerCheck()Z not found - unsupported build")

        val insns = checkMethod.instructions
        val invokeIndexes = insns.indices.filter { isInstallingPackageNameCall(insns[it]) }
        check(invokeIndexes.size == 1) {
            "Wplace: expected exactly one InstallSourceInfo.getInstallingPackageName() call in " +
                "performLocalInstallerCheck, found ${invokeIndexes.size}"
        }

        val invokeIndex = invokeIndexes.single()
        val result = insns.getOrNull(invokeIndex + 1)
        val state = when {
            result != null && result.opcode == Opcode.MOVE_RESULT_OBJECT -> AnchorState.STOCK
            result != null && isConstString(result, PLAY_STORE_PACKAGE) -> AnchorState.ALREADY_PATCHED
            else -> AnchorState.UNRECOGNIZED
        }
        if (planPatchPass(PATCH_NAME, mapOf(ANCHOR to state)) == PatchPass.ALREADY_APPLIED) return@execute

        val destination = (result as OneRegisterInstruction).registerA
        // Replace the move-result in place: same instruction slot, same register, stock labels kept.
        checkMethod.replaceInstruction(
            invokeIndex + 1,
            "const-string v$destination, \"$PLAY_STORE_PACKAGE\"",
        )
    }
}

private fun isInstallingPackageNameCall(instruction: Instruction): Boolean {
    val reference = instruction.methodRef() ?: return false
    return reference.definingClass == INSTALL_SOURCE_INFO &&
        reference.name == "getInstallingPackageName" &&
        reference.parameterTypes.isEmpty() &&
        reference.returnType == "Ljava/lang/String;"
}

private fun isConstString(instruction: Instruction, value: String): Boolean {
    if (instruction.opcode != Opcode.CONST_STRING && instruction.opcode != Opcode.CONST_STRING_JUMBO) {
        return false
    }
    val reference = (instruction as? ReferenceInstruction)?.reference as? StringReference ?: return false
    return reference.string == value
}
