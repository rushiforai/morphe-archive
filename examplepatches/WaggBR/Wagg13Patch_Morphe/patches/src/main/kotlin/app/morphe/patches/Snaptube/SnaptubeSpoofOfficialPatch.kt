package app.morphe.patches.snaptube

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

// ============================================================================
// "Not an official version" — o app compara a assinatura instalada com a lista de
// assinaturas oficiais e, quando não bate, mostra o diálogo "atualize para a versão oficial"
// (PiraticalApkWarningDialogFragment) e bloqueia o fluxo de download/upgrade.
//
// Versão alvo: 7.63.0.76330810 (conferido no DEX, classes4.dex).
//
//  o.z3a.c(Context, Z)Z:
//      String sig = b(context, z)                // hash do certificado instalado
//      if (sig vazio ou "unknown") return false;  // sem assinatura = não acusa
//      for (String official : lw0.g)             // lista de assinaturas oficiais
//          if (official.equalsIgnoreCase(sig)) return false;
//      return true;                              // -> "não é oficial"
//
//  Callers (só dois de UI, os dois cobertos):
//   - MeAboutActivity.onCreate: mostra o diálogo ao abrir "Sobre";
//   - BaseUpgradeActivity (tela de atualização): mostra o mesmo diálogo, inclusive quando
//     o download de vídeo encaminha para a atualização.
//  Os outros usos são só telemetria (`is_not_an_official_version`).
//
// Devolver false direto é o mesmo caminho que o app usa quando a assinatura está na lista
// oficial, então nada além da checagem muda. O aviso de atualização continua sendo tratado
// pelo patch "Disable update prompts" (Config.o4() -> false), que faz a checagem manual
// responder "já está na versão mais recente".
//
// Sem `name`: dependência interna. Todo patch visível do Snaptube faz dependsOn nele
// (AGENTS.md, "Patch selection").
// ============================================================================

private object OfficialVersionCheckFingerprint : Fingerprint(
    definingClass = "Lo/z3a;",
    name = "c",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;", "Z"),
)

@Suppress("unused")
val snaptubeSpoofOfficialPatch = bytecodePatch {
    compatibleWith(SNAPTUBE_COMPATIBILITY)

    execute {
        // v0 é local (o método tem 2 parâmetros e .locals >= 1).
        OfficialVersionCheckFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )
    }
}
