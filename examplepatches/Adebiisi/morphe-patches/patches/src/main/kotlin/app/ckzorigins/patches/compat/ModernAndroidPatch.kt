package app.ckzorigins.patches.compat

import app.ckzorigins.patches.mono.LICENSE_CHECKER
import app.ckzorigins.patches.mono.gluBackupPatch
import app.ckzorigins.patches.mono.stubMobileAppTrackerDeviceIds
import app.ckzorigins.patches.nativelib.NativeEdits
import app.ckzorigins.patches.shared.Constants.COMPATIBILITY
import app.ckzorigins.patches.shared.Constants.ORIGINAL_APK
import app.adebisi.patches.shared.applyByteEdits
import app.adebisi.patches.shared.makeBindExplicit
import app.adebisi.patches.shared.requireStockNative
import app.adebisi.patches.shared.setTargetSdk
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * targetSdk 25, TEXTREL, GetSerialID, and the Play Store bindService setPackage belong together:
 * from 21 an implicit Intent throws, from 23 the linker refuses a text relocation, and from 10
 * TelephonyManager.getDeviceId throws for third-party apps.
 */
@Suppress("unused")
val modernAndroidPatch = patch(
    name = "Modern Android compatibility",
    description = "Fixes the crash at launch on current Android and targets API 25 so that Android 14 and later " +
        "install the game normally.",
) {
    compatibleWith(COMPATIBILITY)
    dependsOn(gluBackupPatch)

    execute {
        requireStockNative(NativeEdits.UNITY, NativeEdits.UNITY_SHA256, "Glu", ORIGINAL_APK)
        applyByteEdits(NativeEdits.UNITY, NativeEdits.TEXTREL, ORIGINAL_APK)
        requireStockNative(NativeEdits.GWALLET, NativeEdits.GWALLET_SHA256, "Glu", ORIGINAL_APK)
        applyByteEdits(NativeEdits.GWALLET, NativeEdits.SERIAL_ID + NativeEdits.JNI_GUARDS, ORIGINAL_APK)
        makeBindExplicit(BindMarketBillingServiceFingerprint)
        makeLicenseBindExplicitIfPresent()
        stubMobileAppTrackerDeviceIds()
        UnityDeviceIdFingerprint.method.returnEarly("")
        zeroPlayHavenWorldWritableIfPresent()

        document("AndroidManifest.xml").use { setTargetSdk(it) }
    }
}

/**
 * Disable telemetry deletes Play LVL, so [LicenseCheckAccessFingerprint] would miss.
 * Billing still needs the setPackage bind; licensing does not. Skip when the class is gone.
 */
internal fun makeLicenseBindExplicitIfPresent() {
    mutableClassDefByOrNull(LICENSE_CHECKER) ?: return
    makeBindExplicit(LicenseCheckAccessFingerprint)
}

/**
 * Disable telemetry deletes PlayHaven, so PHAPIRequest is gone and the
 * MODE_WORLD_WRITEABLE write cannot run. When telemetry is off the original method is
 * still here and needs const/4 2 -> 0 (MODE_PRIVATE).
 * `mutableClassDefBy` throws if the class is missing; this lookup must be nullable.
 */
internal fun zeroPlayHavenWorldWritableIfPresent() {
    val init = mutableClassDefByOrNull("Lcom/playhaven/src/common/PHAPIRequest;")?.methods?.find {
        it.name == "<init>" &&
            it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/content/Context;") &&
            it.implementation != null
    } ?: return
    zeroWorldWritableMode(init)
}

/** MODE_WORLD_WRITEABLE (2) becomes MODE_PRIVATE (0). */
private fun zeroWorldWritableMode(method: MutableMethod) {
    val insns = method.implementation?.instructions
        ?: throw PatchException("${method.definingClass}->${method.name} has no code")
    val hits = insns.indices.filter { i ->
        val insn = insns[i]
        insn.opcode == Opcode.CONST_4 && (insn as NarrowLiteralInstruction).narrowLiteral == 2
    }
    val index = hits.singleOrNull()
        ?: throw PatchException(
            "${method.definingClass}->${method.name}: ${hits.size} const/4 2, expected 1",
        )
    val dest = (insns[index] as OneRegisterInstruction).registerA
    method.replaceInstruction(index, "const/4 v$dest, 0x0")
}
