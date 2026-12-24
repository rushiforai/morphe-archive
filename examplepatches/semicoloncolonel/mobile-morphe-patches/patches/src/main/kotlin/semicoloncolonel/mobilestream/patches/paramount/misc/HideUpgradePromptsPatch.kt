package semicoloncolonel.mobilestream.patches.paramount.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import semicoloncolonel.mobilestream.patches.paramount.shared.Constants

// ─────────────────────────────────────────────────────────────────────────────
// Hide upgrade prompts (Paramount+ 17.5.0).
//
// Paramount+ shows its plan-upgrade pop-ups through Redfast, a prompt service.
// Redfast's prompts are stored on the phone, and before the app shows one it
// asks its local database whether a prompt with that id exists for the user
// ("SELECT EXISTS (SELECT 1 FROM prompts WHERE id = ?)"). Two prompts are
// upgrade offers shown on the home screen at launch:
//
//   upgrade_evergreen_adult_launch_home_screen
//   google_tier_upgrade_2024Q3_adult_launch_home_screen
//
// The lookup now answers "no such prompt" for any id that contains "upgrade"
// and ends in "_launch_home_screen", so the app skips both. Every other
// Redfast prompt is untouched: the update-payment notice, the price-change
// notices, the win-back offer for former subscribers, and the prompts shown
// when a stream is refused, such as the stream-limit message.
//
// The lookup is R8-renamed. It is found through the method that checks for the
// evergreen prompt: the first call after that id is loaded is the lookup.
//
// Nothing is unlocked. Premium content, the plan picker, and the upgrade page
// in Account stay as they are.
// ─────────────────────────────────────────────────────────────────────────────

private const val EVERGREEN_PROMPT = "upgrade_evergreen_adult_launch_home_screen"

// The caller: loads the evergreen id and passes it to the lookup, a method
// taking (String, Continuation) and returning Object. The prompt enum's static
// initializer also loads the id, but it calls no such method.
private object EvergreenPromptCheckFingerprint : Fingerprint(
    strings = listOf(EVERGREEN_PROMPT),
    custom = { method, _ ->
        !AccessFlags.CONSTRUCTOR.isSet(method.accessFlags) && method.name != "<clinit>"
    },
)

private fun promptLookupCall(method: Method): MethodReference? {
    val instructions = method.implementation?.instructions?.toList() ?: return null
    val load = instructions.indexOfFirst {
        (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
            ((it as ReferenceInstruction).reference as StringReference).string == EVERGREEN_PROMPT
    }
    if (load < 0) return null
    return instructions.drop(load + 1)
        .firstOrNull { it.opcode == Opcode.INVOKE_VIRTUAL || it.opcode == Opcode.INVOKE_VIRTUAL_RANGE }
        ?.let { (it as ReferenceInstruction).reference as? MethodReference }
        ?.takeIf {
            it.returnType == "Ljava/lang/Object;" &&
                it.parameterTypes.size == 2 &&
                it.parameterTypes[0].toString() == "Ljava/lang/String;"
        }
}

@Suppress("unused")
val hideUpgradePromptsPatch = bytecodePatch(
    name = "Hide upgrade prompts (experimental)",
    description = "Hides the plan-upgrade pop-ups Paramount+ shows on the home screen at launch. " +
        "Experimental and not yet confirmed on a device.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        val lookup = promptLookupCall(EvergreenPromptCheckFingerprint.method)
            ?: throw PatchException("Redfast prompt lookup call not found after $EVERGREEN_PROMPT")

        val method = mutableClassDefBy(lookup.definingClass).methods.firstOrNull {
            it.name == lookup.name &&
                it.returnType == lookup.returnType &&
                it.parameterTypes.map(CharSequence::toString) == lookup.parameterTypes.map(CharSequence::toString)
        } ?: throw PatchException("Redfast prompt lookup ${lookup.definingClass}->${lookup.name} not found")

        val implementation = method.implementation
            ?: throw PatchException("Redfast prompt lookup has no code")
        // Instance method: p0 plus two parameters. v0 is the one scratch register.
        if (implementation.registerCount - 3 < 1) {
            throw PatchException("Redfast prompt lookup has no free register")
        }

        method.addInstructionsWithLabels(
            0,
            """
                if-eqz p1, :mpp_lookup
                const-string v0, "upgrade"
                invoke-virtual {p1, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
                move-result v0
                if-eqz v0, :mpp_lookup
                const-string v0, "_launch_home_screen"
                invoke-virtual {p1, v0}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :mpp_lookup
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object v0
            """.trimIndent(),
            ExternalLabel("mpp_lookup", method.getInstruction(0)),
        )
    }
}
