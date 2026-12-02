package app.morphe.patches.youtube.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import app.morphe.util.indexOfFirstStringInstructionOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction

private const val APP_PROMO_PROPERTY = " appPromoEnabled"

/**
 * `build()` of the AutoValue builder of an in-player ad overlay state
 * (`Laebr;->a()Laebs;` in 21.46.524).
 *
 * The builder has the properties `hidden`, `enabled`, `annotationEnabled`, `appPromoEnabled`,
 * `fullscreen` (booleans set by `(Z)V` setters), `activeButton` (`b(I)V`) and `renderer`.
 * `build()` throws `IllegalStateException("Missing required properties: ...")` when one of them
 * was never set. Each boolean setter records itself with `or-int/lit8 <bit>` in a byte of set
 * flags, and `build()` checks the same bit with `and-int/lit8 <bit>` before naming the missing
 * property, so the bit locates the `appPromoEnabled` setter without relying on obfuscated names.
 *
 * The state belongs to the ad overlay (`Laebk;`, which also holds `adDisclosureBannerState`,
 * `brandInteractionState` and `infoChipState`).
 */
internal object AdOverlayStateBuilderFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    // `Laoaw;->f()` also names `appPromoEnabled`, but R8 merged two builders into that class
    // (its setters reuse the same bits for different properties), so it is not patched.
    // Only this builder has an `activeButton` property.
    strings = listOf(APP_PROMO_PROPERTY, " activeButton", "Missing required properties:"),
)

@Suppress("unused")
val disableAppPromosPatch = patch(
    name = "Disable app promotional popups",
    description = "Turns off the app install promotion (`appPromoEnabled`) of the in-player ad overlay.",
    default = false,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.youtube())

    execute {
        // Before, this returned early from `b(I)V`, which is the setter of the required
        // `activeButton` property. `build()` then threw "Missing required properties: activeButton".
        val build = AdOverlayStateBuilderFingerprint.method
        val propertyIndex = build.indexOfFirstStringInstructionOrThrow(APP_PROMO_PROPERTY)
        val buildInstructions = build.instructions
        val bit = (propertyIndex downTo 0)
            .map { buildInstructions[it] }
            .firstOrNull { it.opcode == Opcode.AND_INT_LIT8 }
            ?.let { (it as NarrowLiteralInstruction).narrowLiteral }
            ?: throw PatchException("The set flag of appPromoEnabled was not found in ${build.definingClass}")

        val setters = AdOverlayStateBuilderFingerprint.classDef.methods.filter { method ->
            method.returnType == "V" &&
                method.parameterTypes.map { it.toString() } == listOf("Z") &&
                method.implementation?.instructions?.any { instruction ->
                    instruction.opcode == Opcode.OR_INT_LIT8 &&
                        (instruction as NarrowLiteralInstruction).narrowLiteral == bit
                } == true
        }
        val setter = setters.singleOrNull() ?: throw PatchException(
            "Expected one appPromoEnabled setter in ${build.definingClass}, found ${setters.size}",
        )

        // The property is still set, so build() does not throw, but always to false.
        setter.addInstruction(0, "const/4 p1, 0x0")
    }
}
