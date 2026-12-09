package semicoloncolonel.mobilestream.patches.bumble.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import semicoloncolonel.mobilestream.patches.bumble.shared.Constants

// Bumble's server sends cards, banners and pop-ups as "promo blocks" whose
// type is a number. The protocol decoder turns it into the PROMO_BLOCK_TYPE_*
// enum (b/orh0 in Bumble 5.495.0, b/Db7 in Bumble For Friends 5.439.0)
// through one static lookup, a packed-switch that returns a constant or null.
// Each of the decoder's 32 calls null-checks the result and drops a block of
// unknown type, which is how the app copes with types newer than itself.
//
// Each return of that lookup goes through PromoBlockFilter, which answers null
// for a deny-list of sales types (see the extension). The enum's names survive
// R8, so the class is found by its <clinit> strings and the list is matched by
// name. Untested on a device: a hidden block may leave an empty slot.

private const val EXTENSION = "Lsemicoloncolonel/mobilestream/extension/bumble/misc/PromoBlockFilter;"

private object PromoBlockTypeFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("PROMO_BLOCK_TYPE_BUMBLE_PREMIUM_FLASHSALE", "PROMO_BLOCK_TYPE_PHOTO_BLUR_CHOICE"),
)

@Suppress("unused")
val hideUpsellsPatch = bytecodePatch(
    name = "Hide upsells",
    description = "Hides offers for Premium, Boost, Spotlight, SuperSwipe and credits, including flash sales, " +
        "discounts and the scratch card game. Safety, verification and account notices are kept. Offers you open " +
        "yourself, such as a paywall, may not show while this is on.",
    default = false,
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY, Constants.BFF_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        val type = PromoBlockTypeFingerprint.classDef.type
        val lookup = mutableClassDefBy(type).methods.singleOrNull {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == type &&
                it.parameterTypes.map(CharSequence::toString) == listOf("I")
        } ?: throw PatchException("No promo block type lookup in $type")

        val returns = lookup.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_OBJECT }
            .map { it.index to (it.value as OneRegisterInstruction).registerA }
        if (returns.isEmpty()) throw PatchException("The promo block type lookup in $type has no return")

        // From the last return backwards, so earlier indexes stay valid. The
        // returned register is reused, so no free register is needed.
        returns.asReversed().forEach { (index, register) ->
            lookup.addInstructions(
                index,
                """
                    invoke-static { v$register }, $EXTENSION->filter(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$register
                    check-cast v$register, $type
                """,
            )
        }
    }
}
