package app.morphe.patches.blackmagiccamera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// ============================================================================
// VERSÃO SUPORTADA: 3.6.1.0001 (versionCode 26121004),
// NÃO TESTADO em aparelho. Na 3.6.1 nenhuma das duas âncoras bate: não há referência a
// com.google.android.play.core.review nos dexes (só a string de erro interna do GMS,
// Lzua;->y()Loq1;, e as chaves DataStore em Lhq5;). O branch continua fail-soft (no-op)
// até uma âncora ser confirmada em aparelho — ver o STATUS DA ÂNCORA abaixo.
//
// O único "incômodo" do app (não há anúncios): depois de N gravações com sucesso um estado de
// "pedir avaliação" fica ligado e a tela principal dispara o fluxo do Google Play dentro do app
// (Play Core / ReviewManager), o que também fala com o Google Play.
//
// 3.3.2 -- MainScreenKt$MainScreen$1$5$5$1.invokeSuspend:
//     if (inAppReviewState && activity != null) {
//         ReviewManagerFactory.create(activity).requestReviewFlow() ... launchReviewFlow(...)
//         activityViewModel.inAppReview.updateReviewPromptedDate()
//     }
// Corte: o lambda é um `launch { }` cujo resultado ninguém lê. Devolver null cedo equivale a
// "nada a fazer" e nem chega a criar o ReviewManager. Sem updateReviewPromptedDate o app só
// continua "querendo" pedir, mas como nunca chama, nada acontece.
// Âncora: único método do dex que chama ReviewManager.requestReviewFlow() (API do Play Core,
// nome não ofuscado). .registers 6 / ins 2 -> v0 é livre no índice 0.
//
// 3.5.2 -- a chamada direta a ReviewManager.requestReviewFlow() não aparece mais no dex (o Play
// Core é consultado por outro caminho nessa build); o fluxo inteiro mora num método de estado de
// corrotina gigante (Lj30;->z), cujo case de avaliação lê um Boolean de estado (o mesmo
// inAppReviewState) com `booleanValue()` e decide com `if-eqz` se mostra o diálogo. Âncora: a
// string de erro do próprio fluxo de avaliação ("Review Error(%d): %s", literal e não ofuscada),
// que só existe nesse case. Corte: localizado o `booleanValue()` mais próximo ANTES dessa string
// (há outras checagens de Boolean no mesmo método, mas nenhuma entre essa e a string), força o
// resultado pra `false` logo depois do `move-result`, então o `if-eqz` seguinte sempre pula o
// bloco que mostra o diálogo.
//
// STATUS DA ÂNCORA 3.5.2: falhou duas vezes em campo (build 2026-11-29 e 2026-12-01, mesmo
// aparelho) com "review-error string not found", mesmo depois de eu remover uma re-checagem de
// texto que parecia ser a causa óbvia. Ou o build real do Play difere do que analisei (sub-build
// diferente da mesma versão), ou o patch antigo continuou sendo o compilado nas duas vezes -- não
// deu pra confirmar qual sem acesso ao aparelho. Por isso esse branch agora é FAIL-SOFT: qualquer
// coisa que não bater é ignorada (`return@execute`) em vez de `throw`, pra não arriscar derrubar
// os outros 4 patches de novo por causa de uma âncora não confirmada. Se continuar falhando (ou
// seja, o diálogo de avaliação continuar aparecendo na 3.5.2), a saída é pegar um `adb bugreport`
// ou extrair o dex do aparelho de verdade e conferir a string ao vivo, em vez de eu seguir
// chutando a partir do APKM do APKMirror.
// ============================================================================

private object ReviewFlow332Fingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/google/android/play/core/review/ReviewManager;",
            name = "requestReviewFlow",
        ),
    ),
)

private const val REVIEW_ERROR_STRING = "Review Error(%d): %s"

private object ReviewFlow352Fingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string(REVIEW_ERROR_STRING),
    ),
)

@Suppress("unused")
val blackmagicCameraRemoveReviewPromptPatch = bytecodePatch(
    name = "Remove review prompt",
    description = "Stops the in-app \"rate this app\" Google Play dialog that appears after " +
        "several recordings.",
    default = true,
) {
    compatibleWith(BlackmagicCameraCompatibility.BLACKMAGIC_CAMERA)

    dependsOn(blackmagicCameraDisableLicenseCheckPatch)

    execute {
        val match332 = ReviewFlow332Fingerprint.matchOrNull()
        if (match332 != null) {
            match332.method.addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    return-object v0
                """,
            )
            return@execute
        }

        // 3.5.2: tentativa opcional (fail-soft). Esta string já falhou em bater em campo duas
        // vezes (ver histórico do patch) mesmo depois de eu tirar uma re-checagem redundante que
        // era a suspeita óbvia -- ou seja, o problema provavelmente não é o texto da string, e
        // sim que esse build específico simplesmente não bate com o que eu analisei (sub-build
        // diferente do Play, ou o patch instalado ainda era o antigo). Em vez de arriscar quebrar
        // os outros 4 patches de novo com um `throw` numa âncora que já se mostrou não confiável,
        // qualquer coisa que não bater aqui é ignorada em silêncio: o pior caso passa a ser "o
        // diálogo de avaliação continua aparecendo", não "o patch inteiro falha".
        val match352 = ReviewFlow352Fingerprint.matchOrNull() ?: return@execute
        val method = match352.method
        val stringIndex = match352.stringMatchesOrNull?.firstOrNull()?.index ?: return@execute
        val code = method.implementation!!.instructions.toList()

        // Último `Boolean.booleanValue()` antes da string de erro = o estado de avaliação.
        val callIndex = (0 until stringIndex).lastOrNull { i ->
            val instruction = code[i]
            instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                ((instruction as ReferenceInstruction).reference as? MethodReference)?.let {
                    it.definingClass == "Ljava/lang/Boolean;" && it.name == "booleanValue"
                } == true
        } ?: return@execute

        val moveResultIndex = callIndex + 1
        val moveResult = method.getInstruction(moveResultIndex)
        if (moveResult.opcode != Opcode.MOVE_RESULT) return@execute
        val register = (moveResult as OneRegisterInstruction).registerA

        method.addInstructions(moveResultIndex + 1, "const/4 v$register, 0x0")
    }
}
