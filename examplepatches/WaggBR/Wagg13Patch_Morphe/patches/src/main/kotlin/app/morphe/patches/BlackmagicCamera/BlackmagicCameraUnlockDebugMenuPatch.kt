package app.morphe.patches.blackmagiccamera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

// ============================================================================
// VERSÃO SUPORTADA: 3.6.1.0001 (versionCode 26121004), NÃO TESTADO em aparelho.
//
// A tela de configurações monta a lista de categorias a partir de um enum de categorias de
// settings. Cada categoria tem uma `Availability` (AllBuilds / InternalBuilds / DebugBuilds /
// NotAvailable) e um método `(categoria): Boolean` decide se mostra:
//   AllBuilds -> true | InternalBuilds -> false | DebugBuilds -> false | NotAvailable -> false
// (os dois do meio são `false` fixo no build de loja).
//
// Só UMA categoria usa Availability != AllBuilds para ficar visível: DEBUG (InternalBuilds).
// NotAvailable não é usado por nenhuma categoria, então devolver `true` sempre é equivalente
// a "mostrar tudo" sem efeito colateral.
//
// O painel DEBUG é o que dá valor ao patch (Unlimited Mode, Force Camera DB Reload, Media
// Recorder, Software Encoders, OpenGL Preview and Record, campo de bitrate manual, ...).
//
// Âncora: Lbf0;->f(Ln9e;)Z na 3.6.1 (Lebb;->f(Lie0;)Z na 3.5.2). Ln9e é a classe utilitária
// renomeada pelo R8 que o método recebe; o filtro extra (Enum.ordinal(), usado no switch-map
// gerado sobre o campo `available`) garante que não é outro método (Ln9e;)Z qualquer —
// conferido no dex da 3.6.1: é o único `(Ln9e;)Z` que chama Enum.ordinal().
// .registers 3, ins 2 (1 local: v0).
// ============================================================================

private object CategoryVisible361Fingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Ln9e;"),
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/Enum;", name = "ordinal"),
    ),
)

@Suppress("unused")
val blackmagicCameraUnlockDebugMenuPatch = bytecodePatch(
    name = "Unlock debug menu",
    description = "Shows the hidden advanced camera settings normally reserved for the developers' testing.",
    default = true,
) {
    compatibleWith(BlackmagicCameraCompatibility.BLACKMAGIC_CAMERA)

    dependsOn(blackmagicCameraDisableLicenseCheckPatch)

    execute {
        val method = CategoryVisible361Fingerprint.methodOrNull
            ?: throw PatchException("Blackmagic Camera: settings-category visibility check not found")

        method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )
    }
}
