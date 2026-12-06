package app.rimixyz.patches.autoclickerforgames

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_AUTOCLICKER_FOR_GAMES
import app.rimixyz.patches.shared.verifyTarget
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val SD_DECODER = "Lltd/sd/decode/Decoder;"

/**
 * Getters `<x>s5.b(...)` do SDK (ltd.sd): devolvem
 * `Signature.toCharsString()` (hex do DER do certificado de assinatura).
 * Cada Activity recorta um slice dessa string no seu `p()` e compara com
 * um hex fixo; divergência chama `<x>s5.a()` e lança `throw null`
 * (crash proposital). Enumeração estática completa dos sites/getters no
 * workspace de análise (`analysis/integrity-sites.txt`).
 */
private val CERT_CHAR_GETTERS = listOf(
    "at5", "bt5", "cs5", "ct5", "ds5", "dt5", "es5", "et5", "fs5", "ft5",
    "gs5", "gt5", "hs5", "ht5", "is5", "it5", "jt5", "ks5", "kt5", "ls5",
    "ms5", "ns5", "os5", "ps5", "qs5", "rs5", "ss5", "ts5", "us5", "vs5",
    "ws5", "xs5", "zs5",
)

/**
 * Neutraliza as checagens de integridade que bloqueiam builds reassinados
 * (qualquer APK patcheado pelo Morphe):
 *
 * 1) Nativa/diálogo: `Lltd/sd/decode/Decoder;-><clinit>` carrega
 *    `libsecore.so` e grava `Decoder.a` (true no sucesso, false no catch).
 *    O `JNI_OnLoad` retorna `JNI_ERR` com assinatura ≠ original
 *    (confirmado em aparelho), `a` fica false e o `SplashActivity.q`
 *    mostra "Arquivo corrompido, reinstale o aplicativo do Google Play".
 *    O patch troca o `const/4 vX, 0x0` do catch por `0x1`.
 *
 * 2) Slices do certificado: o SDK injeta em cada Activity um helper
 *    `<x>s5` cujo método `b(...)` devolve `Signature.toCharsString()` e
 *    cujo `p()` recorta `substring(begin, end)` comparando com um hex
 *    fixo de 31 chars (ex.: GuideLan 2302/2333 via gt5, Main 1848/1879 via
 *    us5 e 2085/2116 via ks5, ts5.c 1582/1613...). Divergência — inclusive
 *    por comprimento em certificados de reassinatura mais curtos —
 *    chama `<x>s5.a()` e lança `throw null` (crash na abertura de cada
 *    tela, confirmado em aparelho). Todos os slices são recortes do hex
 *    DER do certificado original; o patch faz cada getter `b` devolver
 *    diretamente esse hex (`ORIGINAL_CERT_HEX`), satisfazendo todos os
 *    sites de uma vez — inclusive os métodos `c(...)` de verificação,
 *    que passam a comparar contra o valor esperado.
 *
 * Necessário junto do patch "Remove Ads" em qualquer build reassinado
 * (sem ele o app nem abre). Teste em aparelho real: splash e fluxo
 * inicial abrem sem diálogo/crash após a reassinatura.
 */
@Suppress("unused")
val disableIntegrityCheckPatch = patch(
    name = "Disable integrity check",
    description = "Prevents the splash-screen integrity dialog (\"corrupted file\") on patched builds.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_AUTOCLICKER_FOR_GAMES)

    execute {
        verifyTarget(COMPATIBILITY_AUTOCLICKER_FOR_GAMES)

        // 1) Decoder.<clinit>: catch grava Decoder.a = true em vez de false.
        val method = IntegrityNativeLoadFingerprint.method
        val instructions = method.instructions.toList()

        var targetIndex = -1
        var targetRegister = -1
        for (index in 0 until instructions.lastIndex) {
            val instruction = instructions[index] as? NarrowLiteralInstruction ?: continue
            if (instruction.opcode != Opcode.CONST_4 || instruction.narrowLiteral != 0) continue

            val next = instructions[index + 1] as? ReferenceInstruction ?: continue
            val field = next.reference as? FieldReference ?: continue
            if (field.definingClass == SD_DECODER && field.name == "a" && field.type == "Z") {
                targetIndex = index
                targetRegister = (instruction as OneRegisterInstruction).registerA
                break
            }
        }
        check(targetIndex >= 0) {
            "Disable integrity check: const/4 0x0 do catch de Decoder.<clinit> não encontrado"
        }

        method.replaceInstruction(targetIndex, "const/4 v$targetRegister, 0x1")

        // 2) Getters <x>s5.b: devolvem o hex do certificado original.
        for (getter in CERT_CHAR_GETTERS) {
            val fingerprint = Fingerprint(
                definingClass = "L${getter};",
                name = "b",
                returnType = "Ljava/lang/String;",
                filters = listOf(
                    methodCall(
                        definingClass = "Landroid/content/pm/Signature;",
                        name = "toCharsString",
                        returnType = "Ljava/lang/String;",
                    ),
                ),
            )
            fingerprint.method.returnEarly(ORIGINAL_CERT_HEX)
        }
    }
}
