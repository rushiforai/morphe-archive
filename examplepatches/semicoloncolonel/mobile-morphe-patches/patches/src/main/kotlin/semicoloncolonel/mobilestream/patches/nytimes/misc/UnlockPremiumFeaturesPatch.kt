package semicoloncolonel.mobilestream.patches.nytimes.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import semicoloncolonel.mobilestream.patches.nytimes.shared.Constants

// Experimental. Forces the local news entitlement check to return true.
// The meter still counts free page views and the server may still withhold
// the full article body.
//
// No return-type or parameter constraints. Matches any method whose name is
// isEntitledForNews or isSubscribedForNews, or that references either string.
// UNLOCK_COMPATIBILITY has no version targets.

internal object IsEntitledForNewsFingerprint : Fingerprint(
    custom = { method, _ ->
        val name = method.name
        name == "isEntitledForNews" || name == "isSubscribedForNews" ||
            method.implementation?.instructions?.any { instruction ->
                instruction.opcode == Opcode.CONST_STRING &&
                    (instruction as? ReferenceInstruction)?.reference is StringReference &&
                    run {
                        val s = ((instruction as ReferenceInstruction).reference as StringReference).string
                        s.contains("isEntitledForNews") || s.contains("isSubscribedForNews")
                    }
            } == true
    },
)

@Suppress("unused")
val unlockPremiumFeaturesPatch = bytecodePatch(
    default = false,
    name = "Unlock premium features",
    description = "Experimental. Forces the local isEntitledForNews check to " +
        "return true on any version. The meter still counts free page views, " +
        "and the server may still withhold the full article body.",
) {
    category("Interface")
    compatibleWith(Constants.UNLOCK_COMPATIBILITY)

    execute {
        IsEntitledForNewsFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )
    }
}
