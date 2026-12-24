package semicoloncolonel.mobilestream.patches.netflix.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.netflix.shared.Constants

// Forces content-advisory display methods to return early so the maturity
// badge / advisory overlay does not appear at the start of a title. Based on
// contentAdvisory* fields in the 9.x DEX. Only concrete methods are touched.

private val ContentAdvisoryFingerprint = Fingerprint(
    name = "contentAdvisory",
    custom = { method, _ -> method.implementation != null },
)

private val ContentAdvisoryStateFingerprint = Fingerprint(
    name = "contentAdvisoryState",
    custom = { method, _ -> method.implementation != null },
)

@Suppress("unused")
val hideContentAdvisoryPatch = bytecodePatch(
    default = false,
    name = "Hide content advisory",
    description = "Hides the maturity / content advisory overlay at the start of a title.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        ContentAdvisoryFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x0\nreturn-object v0")
        ContentAdvisoryStateFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x0\nreturn-object v0")
    }
}
