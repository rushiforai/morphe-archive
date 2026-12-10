package app.morphe.patches.glassify

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

// Só insere instruções no índice 0 (nunca apaga), mesma regra do patch do iCSee, para não
// gerar VerifyError por blocos try/catch órfãos.
//
// Os getters são métodos de instância com poucos registradores (1 ou 2): usar p0 (this)
// é seguro porque ele sempre existe e o método retorna logo em seguida.
private const val RETURN_TRUE = """
    const/4 p0, 0x1
    return p0
"""

@Suppress("unused")
val glassifyUnlockProPatch = bytecodePatch(
    name = "Glassify Unlock Pro",
    description = "Unlocks all Pro widgets and features without buying a license.",
    default = true,
) {
    compatibleWith(GLASSIFY_COMPATIBILITY)

    execute {
        val secureModel = SecureModelToStringFingerprint.classDef

        fun findGetter(name: String, params: List<String>) = secureModel.methods.firstOrNull { method ->
            method.name == name &&
                method.returnType == "Z" &&
                method.parameterTypes.map { it.toString() } == params
        }

        // isProUser() e isAppInProMode() são os dois portões que o app consulta para tudo:
        // widgets Pro, temas, limite de widgets e exibição de anúncios (que só aparecem
        // para quem não é Pro). Ninguém lê o campo direto fora da classe.
        val required = listOf("isProUser", "isAppInProMode").map { name ->
            findGetter(name, emptyList())
                ?: throw PatchException(
                    "Glassify: método $name() não encontrado em ${secureModel.type}. " +
                        "Versão do app diferente de 1.6.1?",
                )
        }
        required.forEach { it.addInstructions(0, RETURN_TRUE) }

        // Widgets "exclusivos" (desbloqueados um a um). Fail-soft: se não existir, os
        // portões acima já bastam.
        findGetter("isExclusiveWidgetUnlocked", listOf("I"))?.addInstructions(0, RETURN_TRUE)

        // PairIP: sem isso, uma instalação fora da Play Store abre a tela "baixe pela Play
        // Store" e fecha o app. return-void no início mantém o bytecode válido.
        PairIpCheckLicenseFingerprint.method.addInstructions(0, "return-void")
    }
}
