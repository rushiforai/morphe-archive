package app.morphe.patches.tinder.upsells

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import app.morphe.patches.tinder.TinderCompatibility
import app.morphe.patches.tinder.signature.spoofSignaturePatch

/**
 * Observa as abas principais e, quando o backend libera, abre o diálogo
 * "How are you enjoying your experience on Tinder?" (estrelas / avaliação na
 * Play Store). Na 17.43.0 a classe ficou `Lcom/tinder/inappreview/trigger/c;`
 * (as inner classes mantêm o nome `InAppReviewModalLifecycleObserver$...`).
 *
 * `onCreate` só lança a corrotina que coleta o fluxo e chama
 * `showCustomDialog` / `showGooglePlayReviewDialog`; sair no início desliga os
 * dois caminhos sem tocar em nada mais.
 */
/**
 * 17.44.0: observer `Lcom/tinder/inappreview/trigger/c;->onCreate`. Na 17.46.1 o pacote `trigger` não existe
 * mais; o que resta é o composable que desenha o diálogo de avaliação conforme `DialogState`
 * (ShowRating / ShowFeedbackForm). Sem emitir nada, o diálogo (e o fluxo Play Review que ele dispara)
 * nunca aparece. Fingerprint estrutural: o tipo `DialogState` não é ofuscado.
 */
private object InAppReviewDialogFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, classDef ->
        classDef.type.startsWith("Lcom/tinder/inappreview/compose/") &&
            method.parameterTypes.any { it.toString() == "Lcom/tinder/inappreview/compose/DialogState;" }
    },
)

@Suppress("unused")
val tinderRemoveRatePromptPatch = bytecodePatch(
    name = "Tinder Remove Rate Prompt",
    description = "Removes the in-app review prompt that asks you to rate Tinder with stars on the Play Store.",
    default = true,
) {
    compatibleWith(TinderCompatibility.TINDER_17_46_1)
    dependsOn(spoofSignaturePatch)

    execute {
        InAppReviewDialogFingerprint.method.addInstructions(0, "return-void")
    }
}