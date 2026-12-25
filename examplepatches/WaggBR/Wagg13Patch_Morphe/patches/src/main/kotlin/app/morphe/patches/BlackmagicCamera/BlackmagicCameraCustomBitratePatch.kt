package app.morphe.patches.blackmagiccamera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.literal
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.intOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

// ============================================================================
// VERSÃO SUPORTADA: 3.6.1.0001 (versionCode 26121004),
// NÃO TESTADO em aparelho.
//
// Cálculo do bitrate da gravação (utils.j.C na 3.3.2, hsc.D na 3.5.2, Lv12.e / campo `a` na
// 3.6.1 — conferido no dex: `sget v5, Lv12;->a I` seguido de `if-lez v5`), na ordem:
//   1. proxy      -> 6 ou 9 Mbps fixos
//   2. live       -> LiveStreamQuality * 1_000_000
//   3. OVERRIDE   -> `sget campo:I ; if-lez ; return` (campo estático, 0 = desligado)
//   4. formula    -> nível (LOW/MED/HIGH/MAX) * resolução * fps, limitado por
//                    min(maxEncoder, 1_600_000_000)
//
// Esse teto de 1.6 Gbps (1_600_000_000) é um literal fixo no bytecode, idêntico nas duas
// versões, e só aparece UMA vez em cada dex (conferido nos dois: só o próprio método bate). É a
// âncora usada aqui porque independe dos nomes de classe/campo que o R8 troca a cada versão
// (utils.j.C / utils.j.a na 3.3.2, hsc.D / hsc.C na 3.5.2) -- dispensa fixar por versão.
//
// O próprio app já tem esse override: o campo de bitrate manual do painel DEBUG grava
// `Integer.parseInt(texto) * 1_000_000` nele. Só que o valor se perde ao fechar o app e o painel
// fica escondido. Este patch troca o `sget` (passo 3) por uma constante, então o valor passa a
// valer sempre, só para a gravação principal (proxy e live continuam como estão).
//
// ATENÇÃO: o override devolve o valor SEM passar pelo `min(maxEncoder, ...)` do passo 4. Se o
// encoder do aparelho não aceitar o bitrate, a gravação falha ao configurar. Comece abaixo do
// limite do aparelho (ex.: 100 Mbps em 4K) e suba.
//
// Injeção: troca 1 instrução (`sget vX, campo`) por `const vX, N`. Mesmo registrador, mesmo
// tamanho de saída (const 32 bits), sem labels novos; o `if-lez` seguinte decide. O `sget` é
// achado como o primeiro, no corpo do método, que lê um campo `I` definido na própria classe do
// método -- em ambas as versões ele vem antes de qualquer outro `sget` desse formato.
// ============================================================================

private object BitrateCalculatorFingerprint : Fingerprint(
    returnType = "I",
    filters = listOf(
        literal(1_600_000_000),
    ),
)

@Suppress("unused")
val blackmagicCameraCustomBitratePatch = bytecodePatch(
    name = "Custom video bitrate",
    description = "Records video at exactly the quality/file-size you choose, instead of the Low/Medium/High presets. Small preview copies are unchanged.",
    default = false,
) {
    val bitrateMbps by intOption(
        key = "bitrateMbps",
        default = 100,
        values = mapOf(
            "50 Mbps" to 50,
            "100 Mbps" to 100,
            "200 Mbps" to 200,
            "400 Mbps" to 400,
        ),
        title = "Bitrate (Mbps)",
        description = "Video bitrate in megabits per second. If the phone's encoder rejects " +
            "the value, recording fails to start: lower it.",
        required = true,
    ) { it != null && it in 1..1600 }

    compatibleWith(BlackmagicCameraCompatibility.BLACKMAGIC_CAMERA)

    dependsOn(blackmagicCameraDisableLicenseCheckPatch)

    execute {
        val method = BitrateCalculatorFingerprint.method
        val ownClass = method.definingClass
        val code = method.implementation!!.instructions.toList()

        val index = code.indexOfFirst { instruction ->
            instruction.opcode == Opcode.SGET &&
                ((instruction as ReferenceInstruction).reference as? FieldReference)?.let {
                    it.definingClass == ownClass && it.type == "I"
                } == true
        }
        if (index < 0) throw PatchException("Blackmagic Camera: bitrate override field read not found")

        // Sanidade: logo depois tem que vir `if-lez` no mesmo registrador (padrão `if (x > 0) return x`).
        val register = (method.getInstruction(index) as OneRegisterInstruction).registerA
        val next = code[index + 1]
        if (next.opcode != Opcode.IF_LEZ || (next as OneRegisterInstruction).registerA != register) {
            throw PatchException("Blackmagic Camera: unexpected bitrate override shape")
        }
        if (register > 255) throw PatchException("Blackmagic Camera: register out of range for const")

        method.replaceInstruction(index, "const v$register, ${bitrateMbps!! * 1_000_000}")
    }
}
