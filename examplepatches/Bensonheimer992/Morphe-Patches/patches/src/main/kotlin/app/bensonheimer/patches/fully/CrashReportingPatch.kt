package app.bensonheimer.patches.fully

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val disableCrashReportingPatch = patch(
    name = "Disable crash reporting",
    description = "Skip Fully's Sentry crash reporter initialization even if a reporting URL is configured.",
    default = false
) {
    compatibleWith(fully)

    execute {
        val startup = Fingerprint(
            definingClass = "Lde/ozerov/fully/MyApplication;",
            name = "onCreate",
            parameters = emptyList(),
            returnType = "V",
            filters = listOf(
                string("crashReportUrl"),
                methodCall(
                    definingClass = "Luz3;",
                    name = "B",
                    returnType = "Ljava/lang/String;"
                ),
                opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
                opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
                methodCall(definingClass = "Lio/sentry/android/core/l1;", name = "b")
            )
        ).match()

        // The existing null branch skips initialization and device metadata collection.
        val result = startup.instructionMatches[2]
        val register = result.getInstruction<OneRegisterInstruction>().registerA
        startup.method.replaceInstruction(result.index, "const/16 v$register, 0x0")
    }
}
