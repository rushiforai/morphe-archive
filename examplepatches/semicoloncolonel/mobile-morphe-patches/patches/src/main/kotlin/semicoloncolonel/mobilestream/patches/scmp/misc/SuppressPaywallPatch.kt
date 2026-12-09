package semicoloncolonel.mobilestream.patches.scmp.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import semicoloncolonel.mobilestream.patches.scmp.shared.Constants

// SCMP 7.2.9 and 7.2.10.
//
// Piano Composer injects the metering / paywall template after the GraphQL
// response has already delivered the full article body.
//
// The methods that apply the template emit the log strings
// "[piano-composer-Metering] show template to UI" and
// "[piano-composer-Paywall] show template to UI".
// They live in o8/i0 on 7.2.9 and o8/j0 on 7.2.10; the continuation type
// also changed. Matching on the log string makes the fingerprint version-agnostic.
//
// The native sheet is shown from a lambda in ArticlesActivity. The sheet
// class is obfuscated (ea/d0) and the lambda's parameter type changes between
// versions, but the activity keeps the field name plusPaywallBSDFragment.
// We match the Unit-returning method in that class that reads or writes it.

internal object PianoMeteringTemplateFingerprint : Fingerprint(
    returnType = "Lkotlin/Unit;",
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            instruction.opcode == Opcode.CONST_STRING &&
                (instruction as? ReferenceInstruction)?.reference is StringReference &&
                ((instruction as ReferenceInstruction).reference as StringReference)
                    .string.contains("[piano-composer-Metering] show template to UI")
        } == true
    },
)

internal object PianoPaywallTemplateFingerprint : Fingerprint(
    returnType = "Lkotlin/Unit;",
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            instruction.opcode == Opcode.CONST_STRING &&
                (instruction as? ReferenceInstruction)?.reference is StringReference &&
                ((instruction as ReferenceInstruction).reference as StringReference)
                    .string.contains("[piano-composer-Paywall] show template to UI")
        } == true
    },
)

internal object ShowPaywallFragmentFingerprint : Fingerprint(
    definingClass = "Lcom/scmp/scmpapp/article/view/activity/ArticlesActivity;",
    returnType = "Lkotlin/Unit;",
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            val ref = (instruction as? ReferenceInstruction)?.reference
            ref is FieldReference && ref.name == "plusPaywallBSDFragment"
        } == true
    },
)

@Suppress("unused")
val suppressPianoPaywallPatch = bytecodePatch(
    name = "Suppress Piano paywall",
    description = "Stops Piano from applying the metering and paywall templates after the article body has loaded.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        PianoMeteringTemplateFingerprint.method.addInstructions(
            0,
            "sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;\nreturn-object v0",
        )
        PianoPaywallTemplateFingerprint.method.addInstructions(
            0,
            "sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;\nreturn-object v0",
        )
        ShowPaywallFragmentFingerprint.method.addInstructions(
            0,
            "sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;\nreturn-object v0",
        )
    }
}