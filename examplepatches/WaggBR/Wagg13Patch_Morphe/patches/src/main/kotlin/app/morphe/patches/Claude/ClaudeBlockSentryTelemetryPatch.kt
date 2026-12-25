package app.morphe.patches.claude

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.util.findMutableMethodOf
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// ============================================================================
// Claude inicializa o Sentry manualmente (io.sentry.auto-init=false no manifest) e no fim do
// configurador grava o DSN real (ingest.us.sentry.io). Sem DSN o próprio SDK do Sentry se
// desliga: capture(), tracing e envelopes viram no-op.
//
// O configurador é ofuscado e muda de forma entre versões (1.261119.19: Lk10/c0;->d;
// 1.261120.19: Lp10/e0;->d), então não ancoramos em nome nem em assinatura: procuramos o próprio
// DSN em qualquer classe, no formato
//   https://<chave>@<org>.ingest.<região>.sentry.io/<projeto>
// As URLs de documentação (docs.sentry.io/platforms/...) não têm "@" e são preservadas.
//
// Se nenhum DSN existir na versão, o Sentry já está inerte: o patch apenas registra e segue,
// em vez de abortar o build inteiro.
// ============================================================================

private fun isSentryDsn(value: String): Boolean =
    value.startsWith("https://") && '@' in value && ".sentry.io/" in value

@Suppress("unused")
val claudeBlockSentryTelemetryPatch = bytecodePatch(
    name = "Block Sentry telemetry",
    description = "Stops the app sending reports about crashes and errors to an outside service.",
    default = true,
) {
    compatibleWith(CLAUDE_COMPATIBILITY)

    execute {
        var cleared = 0

        getAllClassesWithStrings().forEach { classDef ->
            val mutableClass by lazy { mutableClassDefBy(classDef) }

            classDef.methods.forEach { method ->
                val mutableMethod by lazy { mutableClass.findMutableMethodOf(method) }

                method.implementation?.instructions?.forEachIndexed { index, instruction ->
                    val value = instruction.getReference<StringReference>()?.string ?: return@forEachIndexed
                    if (!isSentryDsn(value)) return@forEachIndexed

                    val register = (instruction as OneRegisterInstruction).registerA
                    mutableMethod.replaceInstruction(index, "const-string v$register, \"\"")
                    cleared++
                }
            }
        }

        if (cleared == 0) {
            println("Block Sentry telemetry: no DSN literal found — Sentry already disabled in this version.")
        }
    }
}