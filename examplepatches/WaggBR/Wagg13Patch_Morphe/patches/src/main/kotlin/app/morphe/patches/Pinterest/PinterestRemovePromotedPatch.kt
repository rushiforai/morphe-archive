package app.morphe.patches.pinterest.ads

// ATENÇÃO: ajuste os imports/DSL à versão do Morphe patcher usada no seu repo.
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXT = "Lapp/morphe/extension/pinterest/RemovePromoted;"

/**
 * Método do desserializador de pins que transforma o JSON (array) em List<Pin>.
 *
 * A classe PinDeserializer tem nome limpo (não é ofuscada), então é o ponto de ancoragem estável.
 * O método é o único que devolve List e recebe UM parâmetro (o array JSON, tipo ofuscado, por isso
 * "L" parcial). O b(array, boolean) só delega para ele e não casa (2 parâmetros).
 * Todo feed, busca e lista de pastas passa por aqui, então filtrar a lista antes do retorno
 * tira os anúncios antes de qualquer tela vê-los.
 */
private object PinListDeserializerFingerprint : Fingerprint(
    definingClass = "Lcom/pinterest/api/model/deserializer/PinDeserializer;",
    returnType = "Ljava/util/List;",
    parameters = listOf("L"),
)

@Suppress("unused")
val pinterestRemovePromotedPatch = bytecodePatch(
    // Título e descrição visíveis ao usuário: sempre em inglês, simples e curtos.
    name = "Remove promoted pins",
    description = "Removes ads from your feed, search results and boards.",
) {
    compatibleWith("com.pinterest"("14.39.0", "14.40.0", "14.41.0", "14.44.0", "14.45.0", "14.46.0", "14.47.0"))

    // OBRIGATÓRIO: leva a classe RemovePromoted para o APK (mesmo caminho do outro patch).
    extendWith("extensions/extension.mpe")

    execute {
        val method = PinListDeserializerFingerprint.method

        // Há um único return-object (devolve o ArrayList já preenchido). Se isso mudar, melhor
        // falhar aqui do que aplicar o filtro no lugar errado.
        val returns = method.implementation!!.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_OBJECT }
        if (returns.size != 1) {
            throw PatchException(
                "PinDeserializer: esperava 1 return-object, achei ${returns.size}. Estrutura mudou."
            )
        }
        val index = returns.single().index
        val reg = method.getInstruction<OneRegisterInstruction>(index).registerA
        if (reg > 15) throw PatchException("PinDeserializer: registrador v$reg fora do alcance do invoke-static")

        // Sem labels: só uma chamada antes do return, sem risco de bagunçar o fluxo do método.
        method.addInstructions(index, "invoke-static {v$reg}, $EXT->filter(Ljava/util/List;)V")
    }
}
