package app.template.patches.hamropatro.ads

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_HAMRO_PATRO
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val disableAdsPatch = patch(
    name = "Disable ads",
    description = "Blocks creatives returned by Hamro Patro's own ad fulfilment client, so " +
        "Hamro-hosted banners, native and interstitial ads have nothing to render. Ad SDKs " +
        "bundled in the app may still show their own ads.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HAMRO_PATRO)

    execute {
        AdFulfilmentResponseFingerprint.let { fingerprint ->
            // The MOVE_RESULT holds ArrayList.isEmpty(). Forcing it non-zero
            // sends the existing branch to the NOCREATIVES response.
            val match = fingerprint.instructionMatches[5]
            val register = match.getInstruction<OneRegisterInstruction>().registerA
            fingerprint.method.replaceInstruction(match.index, "const/4 v$register, 0x1")
        }
    }
}
