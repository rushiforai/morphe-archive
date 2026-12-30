package app.ch4s3r.patches.oebb

import app.ch4s3r.patches.shared.Constants.COMPATIBILITY_OEBB
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode

private const val EXTENSION_CLASS = "Lapp/ch4s3r/extension/oebb/ReservedCoachLocationPatch;"

@Suppress("unused")
val reservedCoachLocationPatch = patch(
    name = "Reserved coach location",
    description = "Shows a live diagram of the train on the platform on tickets departing soon, " +
        "with the reserved coach, its platform sector and the door closest to the reserved seat.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_OEBB)

    extendWith("extensions/extension.mpe")

    execute {
        AccessTokenGetterFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->rememberUserTokens(Ljava/lang/Object;)V",
        )

        TicketInfoCardConstructorFingerprint.method.apply {
            val returnIndices = implementation!!.instructions
                .mapIndexedNotNull { index, instruction -> index.takeIf { instruction.opcode == Opcode.RETURN_VOID } }
            returnIndices.reversed().forEach { returnIndex ->
                addInstructions(
                    returnIndex,
                    "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->rememberTicket(Ljava/lang/Object;)V",
                )
            }
        }

        BindConnectionViewFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p1 }, $EXTENSION_CLASS->showReservedCoaches(Landroid/view/View;Ljava/lang/Object;)V",
        )
    }
}
