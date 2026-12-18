package app.morphe.patches.drivvo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

// ============================================================================
// VERSÃO SUPORTADA: 14.3 (versionCode 269). Testado no Moto G6 Play
// (0048503777) em 2026-12-11: app abre, splash roteia para o Login e a
// navegação funciona, sem crash e sem abrir a Play Store (com os patches
// essenciais DrivvoSpoofSignaturePatch + DrivvoDisablePairipPatch, ocultos).
// Premium pós-login não foi exercitado (sem conta de teste no aparelho).
//
// Fonte: análise estática do base.apk (jadx + apktool). Classe de estado de assinatura `l7`,
// que o R8 renomeia para `Ll7;` nesta build.
//
// l7.c(Context) é o "é assinante?" do app inteiro:
//   ma9.f (R.bool.ConfigPrint, false em release) OU (FezLogin && PlanoDrivvoServerDataExpiracao >= hoje)
//
// uw8.b(Context) = !l7.c && carência -> é o portão de todos os anúncios (InicioActivity, y4, vj1).
// Forçar l7.c = true libera os recursos premium e remove os anúncios no mesmo ponto.
// Por isso é um único patch (AGENTS.md: remover anúncios dentro do unlock premium).
//
// l7.q(Context) devolve o nome do plano ("frota"/"pro") ou null. Com premium forçado e sem plano
// salvo no servidor, q devolve null, e lm0.a() faz q(context).toUpperCase() ao montar o
// dispositivo para contato/importação: NullPointerException. Por isso q também devolve "pro".
//
// l7.o / l7.m (limites de veículos e motoristas) também leem o servidor (0 sem plano) e
// bloqueariam o cadastro. Devolvem 10, o teto do plano Pro.
//
// Os hooks são instruções no índice 0, sem labels nem desvios (regra do BuzzCast).
// p0 é o parâmetro Context (ou o único registrador útil), sobrescrito só antes do return.
//
// Fora deste patch (pendência, ver docs/drivvo-notes.md): l7.w (checklist de frota, usa
// PlanoDrivvoServerUsoCorporativo) e o estado de sincronização com o servidor.
//
// Verificação feita: bundle aplicado no APK real pelo CLI (verify-apply OK,
// success:true) e abertura/navegação confirmadas no aparelho (2026-12-11).
// ============================================================================

/** Âncora: `l7.c(Context)Z`, a checagem de assinatura. Strings e a classe garantem que só esta bate. */
private object SubscriptionCheckFingerprint : Fingerprint(
    definingClass = "Ll7;",
    name = "c",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("FezLogin", "PlanoDrivvoServerDataExpiracao"),
)

/** Âncora: `l7.q(Context)String`, o nome do plano. */
private object SubscriptionPlanFingerprint : Fingerprint(
    definingClass = "Ll7;",
    name = "q",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("PlanoDrivvoServerPlano", "frota"),
)

/** Âncora: `l7.o(Context)I`, limite de veículos vindo do servidor (0 sem plano). */
private object VehicleLimitFingerprint : Fingerprint(
    definingClass = "Ll7;",
    name = "o",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("PlanoDrivvoServerVeiculos"),
)

/** Âncora: `l7.m(Context)I`, limite de motoristas vindo do servidor (0 sem plano). */
private object DriverLimitFingerprint : Fingerprint(
    definingClass = "Ll7;",
    name = "m",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("PlanoDrivvoServerColaboradores"),
)

// Teto do plano Pro (l7.y usa T < 10 como limite do Pro). const/16: const/4 só aceita até 7.
private const val PRO_LIMIT_HOOK = """
    const/16 p0, 0xa
    return p0
"""

@Suppress("unused")
val drivvoUnlockPremiumPatch = bytecodePatch(
    name = "Unlock premium",
    description = "Unlocks premium features and removes ads.",
    default = true,
) {
    compatibleWith(DrivvoCompatibility.DRIVVO)

    // PairIP: spoof de assinatura (VM nativa + SignatureCheck) e desligar a
    // checagem de licença/instalador — ver DrivvoSpoofSignaturePatch.kt e
    // DrivvoDisablePairipPatch.kt. Sem os dois o APK reassinado morre na
    // abertura ou cai na tela da Play Store.
    dependsOn(drivvoSpoofSignaturePatch, drivvoDisablePairipPatch)

    execute {
        // Retorna true: assinante. Também desliga os anúncios, pois uw8.b depende disto.
        SubscriptionCheckFingerprint.method.addInstructions(
            0,
            """
                const/4 p0, 0x1
                return p0
            """,
        )

        // Retorna "pro" em vez de null, para o lm0 e as telas de plano não quebrarem sem plano salvo.
        SubscriptionPlanFingerprint.method.addInstructions(
            0,
            """
                const-string p0, "pro"
                return-object p0
            """,
        )

        // Sem plano salvo, os limites vêm como 0 e bloqueariam o cadastro de veículo e motorista.
        VehicleLimitFingerprint.method.addInstructions(0, PRO_LIMIT_HOOK)
        DriverLimitFingerprint.method.addInstructions(0, PRO_LIMIT_HOOK)
    }
}
