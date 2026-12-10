package app.morphe.patches.rastreiocorreioslardev

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

// ============================================================================
// VERSÃO SUPORTADA: 3.0.1 (versionCode 84), NÃO TESTADO em aparelho.
//
// O app NÃO usa Google Play Billing nem licença: não existe BillingClient no DEX. "PRO" é uma
// SEGUNDA build do app, publicada com outro applicationId, e a checagem é só o nome do pacote:
//
//   o7.i.c()Z  =  AndroidApplication.o.getApplicationContext().getPackageName().endsWith("pro")
//
// (o botão "Adquirir PRO" leva à página da Play Store dessa outra build.) c() é o único gate:
//   - r7.j.a()      : composable do banner AdMob ("aoCriar"); PRO pula o AdView (p1.l, unit
//                     ca-app-pub-8056140718590557/5131738978)
//   - com.google.android.gms.internal.ads.hd.<init> : wrapper do AdView; PRO não inicializa o MobileAds
//   - r7.j.h/k/y, a1.w, p7.u, i0.l : telas/itens marcados como "só PRO" (CEP e endereço, cálculo de
//                     envio, leitor de código de barras) e itens "só free" (convite para o PRO)
//
// Forçar c() = true derruba o banner, a inicialização do SDK e a oferta do PRO, sem mexer no
// applicationId (que mudaria a identidade do app e quebraria o update por cima da instalação normal).
//
// ATENÇÃO, o que o gate NÃO entrega (crash real no aparelho com só o c() = true):
// as telas "Busca de CEP" e "Cálculo de envio" são `k7.a` e `k7.b`, e nesta build grátis elas
// são classes ABSTRATAS VAZIAS (Lj/f sem nenhum método) que o R8 deixou como stub; o código de
// verdade só existe na build PRO. Com c() = true o menu lateral destrava esses dois itens, o
// clique em `gd.b1.h` faz startActivity(k7.a / k7.b) e o app morre com ActivityNotFoundException
// (não estão no manifest). Também não achei nenhum chamador de app para o leitor de código de
// barras (só o código do próprio ML Kit). Ou seja: nesta build o único recurso PRO que existe de
// fato é "sem anúncios".
//
// Por isso o patch faz dois cortes:
//   1) o7.i.c() = true  -> sem anúncios, sem oferta do PRO.
//   2) enum do menu `r7.f0`: as entradas PRO-only (CALCULO_ENVIO, BUSCA_CEP) passam a ter a flag
//      "esconder quando PRO" ligada. O loop do menu (i0.l.f) pula item com s && c(), então os dois
//      itens somem em vez de abrir uma tela que não existe.
//
// Flags de r7.f0 (construtor <init>(String,I,I,I,e0,I)V, o último I é a máscara de defaults):
//   r (PRO-only)         = !(mask & 0x08)
//   s (esconder se PRO)  = !(mask & 0x10)
// Entradas: ENCOMENDAS/BACKUP/CONFIGURACOES/SOBRE = 0x18 (r=0,s=0); CALCULO_ENVIO/BUSCA_CEP = 0x10
// (r=1,s=0); PRO (a oferta) = 0x08 (r=0,s=1). Queremos s=1 onde r=1: se (mask & 8) == 0, limpar o
// bit 0x10 da máscara. Sem desvio, no índice 0 (regra do BuzzCast), com v0 livre (.locals 3):
//   v0 = (mask & 8) ^ 8     // 8 se r=1, 0 se r=0
//   v0 = ~(v0 << 1)         // ~0x10 se r=1, ~0 (tudo 1) se r=0
//   mask &= v0
//
// Âncora: o literal "pro" é o único const-string "pro" do DEX (conferido no smali), dentro de um
// método ()Z. O enum é achado pelos nomes das constantes ("CALCULO_ENVIO" e "BUSCA_CEP" no
// <clinit>), que o R8 não renomeia; o nome r7.f0 muda entre versões.
//
// REGRA: addInstructions só em índice 0 e sem labels. c() é estático sem parâmetros, .locals 2,
// v0 livre.
//
// Fora do alcance do patch: nada de CEP/frete/leitor. Para ter esses recursos de verdade é preciso
// o APK da build PRO (o patch teria que ser feito em cima dele).
// ============================================================================

/** o7.i.c(): "esta é a build PRO?" Âncora: o literal "pro" do endsWith("pro"). */
private object IsProBuildFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("pro"),
)

/** r7.f0 (enum do menu lateral). Âncora: os nomes das constantes no <clinit>. */
private object MenuEnumFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    parameters = listOf(),
    strings = listOf("CALCULO_ENVIO", "BUSCA_CEP"),
)

@Suppress("unused")
val rastreioCorreiosLardevUnlockPremiumPatch = bytecodePatch(
    name = "Unlock premium",
    description = "Marks the app as the PRO build: removes the banner and hides the PRO offer. Also hides the postal-code (CEP) and shipping options, whose screens are missing from this build.",
    default = true,
) {
    compatibleWith(RastreioCorreiosLardevCompatibility.RASTREIO_CORREIOS_LARDEV)

    execute {
        // "É a build PRO?" -> sempre sim.
        IsProBuildFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )

        // Esconde as entradas PRO-only do menu (telas ausentes nesta build). Ver o cabeçalho.
        val menuConstructor = MenuEnumFingerprint.classDef.methods
            .singleOrNull { it.name == "<init>" }
            ?: throw PatchException("Rastreio Correios (Lardev): could not find the menu enum constructor")

        // Sanidade: (String, int, int, int, Lr7/e0;, int). Se mudar, melhor falhar do que escrever
        // no registrador errado. O último parâmetro é a máscara de defaults (p6).
        val params = menuConstructor.parameterTypes.map { it.toString() }
        if (params.size != 6 || params[0] != "Ljava/lang/String;" || params.drop(1).take(3).any { it != "I" } ||
            params[5] != "I"
        ) {
            throw PatchException("Rastreio Correios (Lardev): unexpected menu enum constructor $params")
        }

        menuConstructor.addInstructions(
            0,
            """
                and-int/lit8 v0, p6, 0x8
                xor-int/lit8 v0, v0, 0x8
                shl-int/lit8 v0, v0, 0x1
                not-int v0, v0
                and-int/2addr p6, v0
            """,
        )
    }
}
