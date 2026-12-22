package app.morphe.patches.rustore

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private val appVersionInfoListFingerprint = methodFingerprint(
    definingClass = "Lid2/q;",
    name = "c",
    returnType = "Ljava/io/Serializable;",
    parameters = listOf("Lid2/q;", "Ljava/lang/String;", "Lqp0/d;"),
)

@Suppress("unused")
val excludeGooglePlayAppsPatch = bytecodePatch(
    name = "Исключение приложений Google Play из обновлений",
    description = "Исключает приложения, установленные из Google Play (com.android.vending), из списка проверки обновлений RuStore.",
    default = true,
) {
    compatibleWith(RUSTORE_COMPATIBILITY)

    execute {
        appVersionInfoListFingerprint.method.apply {
            val instructions = implementation!!.instructions
            val equalsIndex = instructions.withIndex().single { (_, instruction) ->
                (instruction as? ReferenceInstruction)?.reference?.toString() ==
                    "Ljava/lang/Object;->equals(Ljava/lang/Object;)Z"
            }.index
            val equalsResult = instructions[equalsIndex + 1]
            require(equalsResult.opcode == Opcode.MOVE_RESULT)
            val equalsRegister = (equalsResult as OneRegisterInstruction).registerA

            addInstruction(
                equalsIndex + 2,
                "xor-int/lit8 v$equalsRegister, v$equalsRegister, 0x1",
            )
            addInstruction(0, "const-string p1, \"com.android.vending\"")
        }
    }
}
