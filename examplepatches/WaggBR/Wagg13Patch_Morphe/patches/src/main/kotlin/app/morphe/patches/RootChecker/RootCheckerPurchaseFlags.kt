package app.morphe.patches.rootchecker

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode

// ============================================================================
// VERSÃO SUPORTADA: 6.5.13 (versionCode 212), NÃO TESTADO em aparelho.
//
// O estado de compra do Root Checker vive em quatro booleans estáticos de Llk0; (R8), todos false no
// <clinit> e só gravados como true depois (Play Billing: lk0$case$for e companhia). Nada grava false.
//   try  = "Remove Ads" comprado. Lido em pf0.for() (intersticial: preload e exibição), h2 (nativo e
//          "mostrar anúncio e continuar"), v80 (banner), MainActivity/z22 (fluxo de consentimento UMP),
//          f22, kk0$for e e2. Todo caminho de anúncio passa por ele.
//   else = Root Checker Pro, case = Verify BusyBox.
//   goto = Bundle (else + case + try). Decide o modo das abas em NewView.loadFragments (modo BUNDLE
//          esconde as ofertas de upgrade) e é o que NewView.isBundleLoaded() devolve.
// O tema escuro só liga com goto == true (i91.static: preferência && isBundleLoaded()).
//
// Por isso o patch liga as flags no fim do <clinit>: vale desde o primeiro acesso à classe e não depende
// do Play Billing responder. Um único ponto de injeção; v0 é livre (.locals 13) e o ponto é logo antes
// do return-void, sem label.
// ============================================================================

/** Llk0;-><clinit>: zera as quatro flags de compra. Âncora: classe + nome (R8, travado em 6.5.13). */
internal object PurchaseFlagsFingerprint : Fingerprint(
    definingClass = "Llk0;",
    name = "<clinit>",
    returnType = "V",
    parameters = listOf(),
)

/** Liga as flags de [fields] no fim de Llk0;-><clinit>. */
internal fun MutableMethod.setPurchaseFlags(vararg fields: String) {
    val returnIndex = instructions.toList().indexOfLast { it.opcode == Opcode.RETURN_VOID }
    if (returnIndex < 0) throw PatchException("Root Checker: return-void não encontrado em Llk0;-><clinit>")

    val smali = buildString {
        appendLine("const/4 v0, 0x1")
        fields.forEach { appendLine("sput-boolean v0, Llk0;->$it:Z") }
    }
    addInstructions(returnIndex, smali)
}
