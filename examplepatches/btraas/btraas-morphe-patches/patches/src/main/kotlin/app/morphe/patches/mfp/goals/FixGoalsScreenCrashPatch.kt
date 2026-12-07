package app.morphe.patches.mfp.goals

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patches.mfp.misc.extension.sharedExtensionPatch
import app.morphe.patches.mfp.shared.Constants.COMPATIBILITY_MFP
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val GOALS_VIEW_MODEL = "Lcom/myfitnesspal/feature/goals/viewmodel/GoalsViewModel;"
private const val EXTENSION_CLASS = "Lapp/morphe/extension/mfp/patches/FixGoalsScreenCrashPatch;"

/**
 * Starts the refresh of today's goals when the Goals screen resumes:
 * launch(viewModelScope, context, start, block, defaultsMask).
 */
internal object GoalsRefreshFingerprint : Fingerprint(
    definingClass = GOALS_VIEW_MODEL,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf(GOALS_VIEW_MODEL),
    filters = listOf(
        methodCall(definingClass = "Ljava/util/Date;", name = "<init>"),
        methodCall(
            parameters = listOf(
                "L",
                "Lkotlin/coroutines/CoroutineContext;",
                "Lkotlinx/coroutines/CoroutineStart;",
                "Lkotlin/jvm/functions/Function2;",
                "I",
            ),
        ),
    ),
)

@Suppress("unused")
val fixGoalsScreenCrashPatch = bytecodePatch(
    name = "Fix Goals screen crash",
    description = "Fixes a crash when opening Goals (Manage my goals) while today's goals are not " +
            "yet saved on the phone, such as on a new account.",
) {
    compatibleWith(COMPATIBILITY_MFP)

    dependsOn(sharedExtensionPatch)

    execute {
        // The app refreshes the goals on the main thread, and the refresh can download them,
        // which Android does not allow there. Launch it on the goals' background dispatcher.
        GoalsRefreshFingerprint.method.apply {
            val launchIndex = GoalsRefreshFingerprint.instructionMatches.last().index
            val launch = getInstruction<FiveRegisterInstruction>(launchIndex)
            check(launch.registerCount == 5) { "Unexpected launch call" }
            val maskRegister = launch.registerG

            // The defaults mask is set right before the call: bit 1 means "use the default context".
            val maskIndex = launchIndex - 1
            val maskInstruction = getInstruction(maskIndex)
            check(
                maskInstruction.opcode == Opcode.CONST_4 &&
                    (maskInstruction as OneRegisterInstruction).registerA == maskRegister &&
                    (maskInstruction as NarrowLiteralInstruction).narrowLiteral and 1 == 1
            ) { "Unexpected launch defaults mask" }

            val contextRegister = findFreeRegister(
                maskIndex,
                launch.registerC, launch.registerE, launch.registerF, maskRegister
            )
            val launchReference = (launch as ReferenceInstruction).reference

            replaceInstruction(
                launchIndex,
                "invoke-static { v${launch.registerC}, v$contextRegister, v${launch.registerE}, " +
                    "v${launch.registerF}, v$maskRegister }, $launchReference"
            )
            // After the mask is set: clear the "default context" bit when a context was found.
            addInstructions(
                launchIndex,
                """
                    invoke-static { v$contextRegister, v$maskRegister }, $EXTENSION_CLASS->launchMask(Ljava/lang/Object;I)I
                    move-result v$maskRegister
                """
            )
            // Before the mask is set, while p0 still holds the view model.
            addInstructions(
                maskIndex,
                """
                    invoke-static { p0 }, $EXTENSION_CLASS->backgroundContext(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$contextRegister
                    check-cast v$contextRegister, Lkotlin/coroutines/CoroutineContext;
                """
            )
        }
    }
}
