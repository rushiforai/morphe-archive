/*
 * Wispr Flow (com.wispr.flowapp) - disable the PairIP licence check.
 *
 * SYMPTOM
 *   On a device without the Play Store (or without Google Play services) the app starts, logs
 *   "LicenseClient: Error while checking license: ... Could not bind with the licensing service:
 *   com.android.vending.licensing.ILicensingService", retries, then calls
 *   System.exit(0) ~4 s after process start: "System.exit called, status: 0" /
 *   "VM exiting with result code 0, cleanup skipped."
 *
 * WHY IT HAPPENS
 *   The manifest's android:name is not the real Application class but Google's PairIP shell:
 *   com.pairip.application.Application (classes2.dex), which extends the app's own
 *   com.wispr.flowapp.MainApplication and overrides attachBaseContext() with a single
 *   LicenseClient.checkLicense(Context) call. The check binds to Play's licensing service;
 *   when that is missing it fails out and terminates the process.
 *
 * FIX
 *   Remove that one invoke-static from com.pairip.application.Application.attachBaseContext,
 *   so the shell only delegates to super.attachBaseContext() exactly as before. The rest of
 *   the PairIP stub is left intact; no app bytecode is touched.
 *
 * ANCHORING
 *   Both the shell class name (Lcom/pairip/application/Application;) and the checked method
 *   (Lcom/pairip/licensecheck/LicenseClient;->checkLicense(Landroid/content/Context;)V) are
 *   PairIP SDK names from the manifest, not R8-obfuscated app code. anchors assert exactly one
 *   such invoke in attachBaseContext so a different SDK layout fails loudly instead of silently
 *   patching the wrong call.
 */
package app.morphe.patches.wisprflow

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PAIRIP_APPLICATION_TYPE = "Lcom/pairip/application/Application;"

private const val PAIRIP_CHECK_LICENSE =
    "Lcom/pairip/licensecheck/LicenseClient;->checkLicense(Landroid/content/Context;)V"

private const val ATTACH_BASE_CONTEXT = "attachBaseContext"
private const val CONTEXT_TYPE = "Landroid/content/Context;"

private fun Instruction.isCheckLicenseInvoke(): Boolean {
    if (opcode != Opcode.INVOKE_STATIC) return false
    val reference = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return "${reference.definingClass}->${reference.name}" +
        reference.parameterTypes.joinToString("", "(", ")") + reference.returnType == PAIRIP_CHECK_LICENSE
}

private fun BytecodePatchContext.pairipAttachBaseContext(): MutableMethod {
    val clazz = mutableClassDefBy(PAIRIP_APPLICATION_TYPE)
    return clazz.methods.firstOrNull {
        it.name == ATTACH_BASE_CONTEXT && it.parameterTypes.toList() == listOf(CONTEXT_TYPE)
    } ?: error("no attachBaseContext(Context) in $PAIRIP_APPLICATION_TYPE - unsupported build")
}

@Suppress("unused")
val disableLicenseCheck: Patch = bytecodePatch(
    name = "Disable license check",
    description = "Removes the PairIP licence check from the app's Application shell " +
        "com.pairip.application.Application. The app no longer binds to the Play licensing " +
        "service or terminates itself when the Play Store is missing, so it runs on " +
        "de-Googled devices and emulators without Play services.",
) {
    compatibleWith(COMPATIBILITY_WISPR_FLOW)

    execute {
        val method = pairipAttachBaseContext()
        val hits = method.instructions
            .withIndex()
            .filter { it.value.isCheckLicenseInvoke() }
            .map { it.index }
        check(hits.size == 1) {
            "expected exactly one LicenseClient.checkLicense invoke in " +
                "$PAIRIP_APPLICATION_TYPE.$ATTACH_BASE_CONTEXT, found ${hits.size} - unsupported build"
        }
        method.removeInstruction(hits.single())
    }
}
