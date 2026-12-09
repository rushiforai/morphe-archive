package app.notknownn.patches.accuweather

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.notknownn.patches.accuweather.Constants.COMPATIBILITY_ACCUWEATHER
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PREMIUM_TIER = "PREMIUM_PLUS"

// kotlin.text.isNullOrBlank wrapper used by the subscription combine, and its descriptor.
private const val IS_NULL_OR_BLANK_CLASS = "Lo4a;"
private const val IS_NULL_OR_BLANK_METHOD = "L"

@Suppress("unused")
val accuPremiumPatch = patch(
    name = "Enable Premium+",
    // Honest: this unlocks the in-app Premium+ surfaces locally. Premium weather content is
    // decided on the server and still requires a real subscription.
    description = "Enables the Premium+ features locally.",
    default = true
) {
    compatibleWith(COMPATIBILITY_ACCUWEATHER)

    execute {
        // Lpi4;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object; - the subscription combine
        // transform. .locals 23.
        val combine = SubscriptionCombineMethodFingerprint.methodOrNull
            ?: throw PatchException(
                "Could not find the AccuWeather subscription combine (Lpi4.invokeSuspend)."
            )
        val instructions = combine.implementation?.instructions
            ?: throw PatchException("The AccuWeather subscription combine lambda has no body.")

        // Locate the single `isNullOrBlank(override)` branch test (pi4.smali:287). It is the only
        // Lo4a->L(CharSequence)Z call in the method.
        val branchIndices = instructions.indices.filter { index ->
            val instruction = instructions[index]
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference != null &&
                (instruction.opcode == Opcode.INVOKE_STATIC ||
                    instruction.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                reference.definingClass == IS_NULL_OR_BLANK_CLASS &&
                reference.name == IS_NULL_OR_BLANK_METHOD &&
                reference.parameterTypes.map { it.toString() } == listOf("Ljava/lang/CharSequence;") &&
                reference.returnType.toString() == "Z"
        }

        if (branchIndices.size != 1) {
            throw PatchException(
                "Expected exactly one isNullOrBlank branch in the AccuWeather subscription " +
                    "combine, found ${branchIndices.size}."
            )
        }
        val branchIndex = branchIndices.single()

        // The tested value lives in one local register. In 21.2.1 it is v14: loaded from
        // Lpi4;->y at :113, moved into v14 at :184, then consumed by Lo8b.valueOf at :321; it is
        // not written again between :184 and :287. Read it from the call itself so a drift to
        // another local still works (`.locals 23` makes v0..v22 valid).
        val register = when (val branchInstruction = instructions[branchIndex]) {
            is FiveRegisterInstruction -> branchInstruction.registerC
            is RegisterRangeInstruction -> branchInstruction.startRegister
            else -> throw PatchException("Could not read the isNullOrBlank register.")
        }

        // Force the app's own SubscriptionOverride path to emit
        // Success{setOf(ActiveSubscription(PREMIUM_PLUS, ""))}. Since that forced set flows
        // pi4 -> bj4.l/m/n -> bj4.d() -> Lpn9, the ad gate returns FALSE on its own: this patch
        // also disables ads, but as a side effect of a different hook. It does NOT edit
        // Lpn9;->a, which is owned solely by the "Disable ads" patch.
        combine.addInstructions(branchIndex, "const-string v$register, \"$PREMIUM_TIER\"")
    }
}
