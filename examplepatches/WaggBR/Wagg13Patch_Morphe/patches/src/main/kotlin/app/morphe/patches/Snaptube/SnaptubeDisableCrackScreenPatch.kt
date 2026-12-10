package app.morphe.patches.snaptube

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

// ============================================================================
// Tela "Por favor instale o Oficial Snaptube" ao baixar um vídeo.
//
// z3a.c (SpoofOfficial) e o SpoofSignature cobrem as telas Sobre/Atualizar. O bloqueio
// do download vem de OUTRO caminho: o ExtractorWrapper (do APK principal E do plugin
// site_extractor baixado em runtime) chama hk7.k(context); quando o detector de
// pirataria diz isPirated, ele devolve buildForbiddenResult(..."forbidden_pirate_apk")
// em vez de extrair, e mostra o Dialog o.hk7 (ScrollView + TextViews + Buttons
// montados em código, com os textos "Por favor instale o Oficial Snaptube", etc.).
//
// O plugin traz sua PRÓPRIA cópia de hk7/l18/ExtractorWrapper e lê a assinatura
// direto do APK Signing Block (getPackageCodePath + RandomAccessFile), então nem o
// SpoofSignature (hook de PackageManager) nem os patches no hk7 do APK principal
// o alcançam. O ponto compartilhado é AppStateManager.getForegroundActivity(), do
// APK principal, que o plugin chama por reflexão para ancorar o Dialog: devolvendo
// null, h.a.c() retorna false, o diálogo não aparece e o extractor segue para
// findSite().extract() -- download desbloqueado. Ver detalhes em
// docs/snaptube-notes.md, "Incidente (2026-12-04)".
//
// Os quatro primeiros abaixo são defesa em profundidade para a cópia do APK
// principal (hk7.k, hk7.a.c, CipherUtil.a -> notifyCrackNative e
// NavigationManager.v -> EXIT_FOR_CRACK). Nenhuma dessas entradas tem outro caller.
//
// Sem `name`: correção obrigatória, puxada por dependsOn de todos os patches
// visíveis do Snaptube (mesmo padrão do SnaptubeSpoofOfficialPatch).
// ============================================================================

private const val RETURN_FALSE = """
    const/4 v0, 0x0
    return v0
"""

// Entrada chamada pelo extractor no momento do download.
private object OfficialInstallGateFingerprint : Fingerprint(
    definingClass = "Lo/hk7;",
    name = "k",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)

// Decisão que agenda a exibição do Dialog o.hk7.
private object OfficialInstallDecisionFingerprint : Fingerprint(
    definingClass = "Lo/hk7\$a;",
    name = "c",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)

private object CrackNativeReportFingerprint : Fingerprint(
    definingClass = "Lcom/wandoujia/base/utils/CipherUtil;",
    name = "a",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

private object CrackExitFingerprint : Fingerprint(
    definingClass = "Lcom/snaptube/premium/NavigationManager;",
    name = "v",
    returnType = "V",
    parameters = listOf(),
)

// Ponto compartilhado com o plugin site_extractor (baixado em runtime para
// /data/user/0/<pkg>/app_plugins/, com seu próprio dex e sua própria cópia de
// hk7/l18/ExtractorWrapper). O plugin NÃO é alcançado pelos patches acima: ele
// detecta a assinatura lendo o APK Signing Block do arquivo do APK (não o
// PackageManager, então o SpoofSignature não basta) e devolve
// EXTRACTOR_TYPE_FORBIDDEN_PIRATE_APK, bloqueando o download e mostrando a tela.
//
// Tanto o hk7 do APK principal quanto o p036z.h do plugin obtêm a Activity para
// ancorar o Dialog por reflexão nesta classe do APK principal:
//   h.a.e(context) -> AppStateManager.getInstance().getForegroundActivity()
//   h.a.c(context) -> if (!j(context) || e(context) == null) return false
// Devolvendo null, c() devolve false: não mostra o diálogo E o ExtractorWrapper
// não entra no ramo buildForbiddenResult(...), então o download segue normal.
// Os demais callers de getForegroundActivity() são do SensorsData (visual/analytics)
// e já tratam null.
private object ForegroundActivityFingerprint : Fingerprint(
    definingClass = "Lcom/sensorsdata/analytics/android/sdk/AppStateManager;",
    name = "getForegroundActivity",
    returnType = "Landroid/app/Activity;",
    parameters = listOf(),
)

// ---------------------------------------------------------------------------
// Guia "Instale o Lark Player" ao reproduzir um vídeo/áudio baixado.
//
// LocalMediaPreviewActivity.onCreate():
//     if (isSecretMedia) d1();                 // player local
//     else if (p22.d() || !W0()) d1();        // player local
// W0() é o "local play guide": quando retorna true ele NÃO cria o fragmento de
// reprodução e, por meio de ds5 (LocalPlayGuideHelper) -> IPlayerGuide.w/h,
// abre a Play Store em com.dywx.larkplayer (strings
// guide_play_trial_play_the_video / "Install Lark Player to Play the Video"),
// mesmo com outros players instalados. p22.d() é o switch_local_play_guide;
// devolver false em W0() tem o mesmo efeito de deixar esse switch ligado:
// cai sempre em d1(), que reproduz com o player interno do app.
//
// onNewIntent() chama ds5.e(...) direto (sem passar por W0), então ele também
// precisa ser neutralizado para não reabrir a Play Store em intents seguintes.
// ---------------------------------------------------------------------------
private object LocalPlayGuideFingerprint : Fingerprint(
    definingClass = "Lcom/snaptube/premium/preview/audio/LocalMediaPreviewActivity;",
    name = "W0",
    returnType = "Z",
    parameters = listOf(),
)

private object LocalPlayGuideNewIntentFingerprint : Fingerprint(
    definingClass = "Lo/ds5;",
    name = "e",
    returnType = "Z",
    parameters = listOf("Lcom/snaptube/player_guide/PlayerGuideAdPos;", "Ljava/util/Map;"),
)

@Suppress("unused")
val snaptubeDisableCrackScreenPatch = bytecodePatch {
    compatibleWith(SNAPTUBE_COMPATIBILITY)

    execute {
        OfficialInstallGateFingerprint.method.addInstructions(0, RETURN_FALSE)
        OfficialInstallDecisionFingerprint.method.addInstructions(0, RETURN_FALSE)
        CrackNativeReportFingerprint.method.addInstructions(0, "return-void")
        CrackExitFingerprint.method.addInstructions(0, "return-void")
        ForegroundActivityFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )
        LocalPlayGuideFingerprint.method.addInstructions(0, RETURN_FALSE)
        LocalPlayGuideNewIntentFingerprint.method.addInstructions(0, RETURN_FALSE)
    }
}
