package app.morphe.patches.stickerly

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// A marca d'água é desenhada pelo próprio app, no aparelho (não vem do servidor). Em
// ix.f.invokeSuspend, uma flag booleana decide: ligada = bitmap 512x512 branco + logo por
// cima; desligada = o app grava a figurinha original, com a transparência dela. Esse é o
// mesmo caminho que o app já usa quando não há marca d'água, então nada novo é executado.
//
// A flag é lida por um iget-boolean seguido de if-eqz, logo antes do Bitmap.createBitmap.
// Em vez de fixar o nome ofuscado do campo, pega-se o ÚLTIMO iget-boolean anterior ao
// createBitmap (o primeiro, mais acima, é outra flag: "usar o arquivo como está").
// Só entra uma instrução (const/4 zerando o registrador logo depois do iget-boolean);
// nada é apagado e o resto do método continua igual.
@Suppress("unused")
val stickerlyRemoveWatermarkPatch = bytecodePatch(
    name = "Remove Sticker Watermark",
    description = "Removes the watermark added to saved stickers. Works only on version 3.40.1.",
    default = true,
) {
    compatibleWith(STICKERLY_COMPATIBILITY)

    execute {
        val method = StickerWatermarkSaveFingerprint.method
        val instructions = method.instructions

        val createBitmapIndex = instructions.indexOfFirst {
            it.opcode == Opcode.INVOKE_STATIC &&
                it.getReference<MethodReference>()?.let { ref ->
                    ref.definingClass == "Landroid/graphics/Bitmap;" && ref.name == "createBitmap"
                } == true
        }
        if (createBitmapIndex < 0) {
            throw PatchException("Sticker.ly: Bitmap.createBitmap não encontrado no salvamento. Versão diferente de 3.40.1?")
        }

        // Último iget-boolean de campo da própria classe antes do createBitmap = flag da marca d'água.
        val flagIndex = (createBitmapIndex - 1 downTo 0).firstOrNull {
            instructions[it].opcode == Opcode.IGET_BOOLEAN &&
                instructions[it].getReference<FieldReference>()?.definingClass == method.definingClass
        } ?: throw PatchException("Sticker.ly: flag da marca d'água não encontrada. Versão diferente de 3.40.1?")

        // O iget-boolean precisa ser seguido do if-eqz que decide o desenho; se não for,
        // o código não é o esperado e é melhor falhar do que alterar o lugar errado.
        if (instructions[flagIndex + 1].opcode != Opcode.IF_EQZ) {
            throw PatchException("Sticker.ly: estrutura inesperada ao redor da flag da marca d'água.")
        }

        val register = (instructions[flagIndex] as TwoRegisterInstruction).registerA
        if (register > 15) throw PatchException("Sticker.ly: registrador da flag fora do alcance de const/4.")

        method.addInstructions(flagIndex + 1, "const/4 v$register, 0x0")
    }
}
