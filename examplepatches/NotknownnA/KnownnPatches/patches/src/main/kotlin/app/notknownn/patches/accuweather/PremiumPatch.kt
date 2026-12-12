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

// The branch test is kotlin.text.isNullOrBlank(override). Its owning Kotlin-strings class is
// renamed by every R8 build (o4a in 21.2.1, zba in 21.2.2), so the call is located by shape:
// the only static call in the combine method that takes a single CharSequence and returns boolean.
// Count verified on the pristine trees: pi4.smali:287 (v14), jk4.smali:287 (v14).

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

        // Locate the single `isNullOrBlank(override)` branch test: the only static call in the
        // method whose single parameter is a CharSequence and whose return type is boolean.
        val branchIndices = instructions.indices.filter { index ->
            val instruction = instructions[index]
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference != null &&
                (instruction.opcode == Opcode.INVOKE_STATIC ||
                    instruction.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                reference.parameterTypes.map { it.toString() } == listOf("Ljava/lang/CharSequence;") &&
                reference.returnType.toString() == "Z"
        }

        if (branchIndices.size != 1) {
            throw PatchException(
                "Expected exactly one isNullOrBlank(CharSequence):Z branch in the AccuWeather " +
                    "subscription combine, found ${branchIndices.size}."
            )
        }
        val branchIndex = branchIndices.single()

        // The tested value lives in one local register (v14 in both builds): loaded from the
        // combine's `y` field, moved into v14, then consumed by the tier enum's valueOf
        // (Lo8b on 21.2.1, Llfb on 21.2.2) and not written again before the branch. Read it from
        // the call itself so a drift to another local still works (`.locals 23` makes v0..v22 valid).
        val register = when (val branchInstruction = instructions[branchIndex]) {
            is FiveRegisterInstruction -> branchInstruction.registerC
            is RegisterRangeInstruction -> branchInstruction.startRegister
            else -> throw PatchException("Could not read the isNullOrBlank register.")
        }

        // Force the app's own SubscriptionOverride path to emit
        // Success{setOf(ActiveSubscription(PREMIUM_PLUS, ""))}. That set flows combine ->
        // subscription manager -> its flow accessor -> the ad gate lambda, which then returns
        // FALSE on its own: this patch also disables ads, but as a side effect of a different
        // hook. It does NOT edit the ad gate, which is owned solely by the "Disable ads" patch.
        combine.addInstructions(branchIndex, "const-string v$register, \"$PREMIUM_TIER\"")
    }
}
