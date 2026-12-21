package app.ghostknow.patches.atvtools

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXmlOrNull
import app.ghostknow.patches.shared.Constants.COMPATIBILITY_ATVTOOLS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Remove every ad from atvTools.
 *
 * 1. **Interstitial** — `MainActivity.n()` loads and shows the interstitial
 *    after a device action; it is made to return immediately, so nothing
 *    pops up anymore.
 *
 * 2. **Native ad widget** — the Compose ad slot in `r8/d.a(I, Li0/s;)V`
 *    renders only when the readiness probe `i0/s.R(I Z)Z` returns true. The
 *    probe result is forced to false, so the widget skips rendering and the
 *    slot collapses.
 *
 * 3. **Manifest** — the ad-only permissions (`AD_ID`,
 *    `ACCESS_ADSERVICES_*`) and the adservices library are removed.
 *
 * The bytecode targets are located by stable string constants and
 * instruction shapes (the app is R8-obfuscated), and the patch fails fast
 * with a clear error if a shape changes.
 */
@Suppress("unused")
val disableAdsPatch = patch(
    name = "Disable ads",
    description = "Removes all ads: the interstitial never shows, the native ad widget never renders, and the ad-only permissions are dropped from the manifest.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ATVTOOLS)
    execute {
        noopInterstitial()
        skipNativeAdWidget()
        stripAdPermissionsFromManifest()
    }
}

/**
 * 1. Make the interstitial loader/shower return immediately.
 */
private fun noopInterstitial() {
    val mutableMainActivity = mutableClassDefBy("Ldev/vodik7/atvtools/MainActivity;")
    val interstitial = mutableMainActivity.methods.firstOrNull { method ->
        method.name == "n" && method.returnType == "V" && method.parameterTypes.isEmpty()
    } ?: throw PatchException("MainActivity.n() was not found.")
    interstitial.addInstructions(0, "return-void")
}

/**
 * 2. Force the native-ad readiness probe to false so the ad widget never
 * renders.
 */
private fun skipNativeAdWidget() {
    val mutableAdHost = mutableClassDefBy("Lr8/d;")
    val adRenderer = mutableAdHost.methods.firstOrNull { method ->
        method.name == "a" && method.parameterTypes == listOf("I", "Li0/s;")
    } ?: throw PatchException("r8/d.a(I, Li0/s;)V was not found.")

    val instructions = adRenderer.instructions
    val probeIndex = instructions.indexOfFirst { instruction ->
        instruction is ReferenceInstruction &&
            instruction.opcode == Opcode.INVOKE_VIRTUAL &&
            (instruction.reference as? MethodReference)?.let { reference ->
                reference.definingClass == "Li0/s;" && reference.name == "R"
            } == true
    }
    if (probeIndex < 0) {
        throw PatchException("Could not locate the readiness probe (i0/s.R) in r8/d.a.")
    }
    val moveIndex = probeIndex + 1
    val moveInstruction = instructions[moveIndex]
    if (moveInstruction.opcode != Opcode.MOVE_RESULT_OBJECT && moveInstruction.opcode != Opcode.MOVE_RESULT) {
        throw PatchException("Unexpected instruction after the readiness probe.")
    }
    val register = (moveInstruction as OneRegisterInstruction).registerA
    adRenderer.replaceInstruction(moveIndex, "const/4 v$register, 0x0")
}

/**
 * 3. Drop the ad-only permissions and the adservices library from the
 * manifest.
 */
private fun stripAdPermissionsFromManifest() {
    val manifest = resourceXmlOrNull("AndroidManifest.xml")
        ?: throw PatchException("AndroidManifest.xml not found.")
    manifest.use { document ->
        val removedExact = setOf(
            "com.google.android.gms.permission.AD_ID",
            "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
            "android.permission.ACCESS_ADSERVICES_AD_ID",
            "android.permission.ACCESS_ADSERVICES_TOPICS",
            "android.ext.adservices",
        )
        for (element in document.elements("uses-permission").toList()) {
            if (removedExact.contains(element.attribute("android:name"))) element.remove()
        }
        for (element in document.elements("uses-library").toList()) {
            if (removedExact.contains(element.attribute("android:name"))) element.remove()
        }
    }
}