package app.sjshb57.patches.tieba.image

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.smali.ExternalLabel
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.hasString
import app.sjshb57.patches.tieba.referenceIndex
import app.sjshb57.patches.tieba.tiebaExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val IMAGE = "Lcom/baidu/tbadk/coreExtra/view/ImageUrlData;"
private const val FILE = "Lcom/baidu/tbadk/core/util/FileHelper;"
private const val CLIENT = "Lcom/baidu/tbadk/core/util/httpNet/WebClient;"
private const val HELPER = "Lapp/sjshb57/extension/tieba/OriginalImage;"

@Suppress("unused")
val saveOriginalImagesPatch = patch(
    name = "Save Original Images",
    description = "Prefers the original image when saving, with the normal save path as a fallback.",
    default = false
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Images")

    dependsOn(tiebaExtensionPatch)

    execute {
        val controller = classDefByStrings("c12173").single { candidate ->
            candidate.methods.any { it.hasString("discover_beauty") && it.hasString("c12173") }
        }
        val start = controller.methods.single { it.hasString("discover_beauty") && it.hasString("c12173") }
        val task = start.implementation!!.instructions.mapNotNull { it.getReference<MethodReference>() }.single {
            it.name == "<init>" && it.parameterTypes == listOf(controller.type, "Ljava/lang/String;", "[B")
        }.definingClass
        val save = mutableClassDefBy(task).methods.single {
            it.returnType == "Ljava/lang/String;" && it.parameterTypes == listOf("[Ljava/lang/String;") &&
                it.implementation?.instructions?.any { instruction ->
                    instruction.getReference<MethodReference>()?.name == "saveImageFileByUser"
                } == true
        }
        val body = save.implementation!!
        val original = save.referenceIndex(Opcode.IGET_OBJECT, "$IMAGE->originalUrl:Ljava/lang/String;")
        val dimensions = save.referenceIndex(Opcode.INVOKE_STATIC, "$FILE->getImageFileWH(Ljava/lang/String;)[I")
        val write = save.referenceIndex(Opcode.INVOKE_STATIC, "$FILE->saveImageFileByUser(Ljava/lang/String;[BLandroid/content/Context;)I")
        val instructions = body.instructions
        val originalRead = instructions[original] as TwoRegisterInstruction
        val writeCall = instructions[write] as FiveRegisterInstruction
        val nameIndex = (dimensions + 2 until write).last {
            val instruction = instructions[it]
            instruction.opcode == Opcode.IGET_OBJECT &&
                (instruction as TwoRegisterInstruction).registerA == writeCall.registerC &&
                instruction.getReference<FieldReference>()?.let { field ->
                    field.definingClass == task && field.type == "Ljava/lang/String;"
                } == true
        }
        val nameRead = instructions[nameIndex].getReference<FieldReference>()!!
        val bytesIndex = nameIndex + 2
        val setup = bytesIndex + 2
        val bytesRead = instructions[bytesIndex]
        check(bytesRead.opcode == Opcode.IGET_OBJECT &&
            (bytesRead as TwoRegisterInstruction).registerA == writeCall.registerD &&
            bytesRead.getReference<FieldReference>()?.type == "[B" &&
            instructions[nameIndex + 1].opcode == Opcode.IF_EQZ &&
            instructions[bytesIndex + 1].opcode == Opcode.IF_EQZ)
        check(instructions[dimensions + 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
            instructions[setup].opcode == Opcode.IGET_OBJECT)
        val size = (instructions[dimensions + 1] as OneRegisterInstruction).registerA

        val reserved = instructions.subList(original, dimensions + 2)
            .flatMap { it.registersUsed }.toSet() + (body.registerCount - 2 until body.registerCount)
        val free = save.getFreeRegisterProvider(original + 1, 2, reserved.toList())
        val url = free.getFreeRegister4Bit()
        val flag = free.getFreeRegister4Bit()
        save.getFreeRegisterProvider(dimensions + 2, 2,
            (0 until body.registerCount).filter { it != url && it != flag })

        save.addInstructions(
            dimensions + 2,
            """
                invoke-static {v$url, v$flag, v$size}, $HELPER->shouldDownload(Ljava/lang/String;Z[I)Z
                move-result v$flag
                if-eqz v$flag, :keep
                new-instance v$flag, $CLIENT
                invoke-direct {v$flag}, $CLIENT-><init>()V
                invoke-virtual {v$flag, v$url}, $CLIENT->downloadImageBytes(Ljava/lang/String;)[B
                move-result-object v$url
                invoke-static {v$url}, $HELPER->isImage([B)Z
                move-result v$flag
                if-eqz v$flag, :keep
                move-object v${writeCall.registerD}, v$url
                iget-object v${writeCall.registerC}, p0, $nameRead
                goto :save
            """,
            ExternalLabel("keep", instructions[dimensions + 2]),
            ExternalLabel("save", instructions[setup])
        )
        save.addInstructions(original + 1, """
            move-object v$url, v${originalRead.registerA}
            iget-boolean v$flag, v${originalRead.registerB}, $IMAGE->isBlockedPic:Z
        """)
    }
}
