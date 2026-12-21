package app.template.patches.drtv.player

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.intOption
import app.template.patches.shared.Constants.COMPATIBILITY_DRTV
import app.template.patches.shared.addInstructionChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private val COUNTDOWN_SECONDS = 1..60

/**
 * The next-episode countdown on the end board lasts as long as the server's
 * AppConfigPlayback.chainPlayCountdown (seconds), which the PlayerViewModel constructor stores in
 * chainPlayCountdown as milliseconds. The patch loads the chosen length into the same register
 * right before that store, so every reader sees it: the countdown animation (setupChainplay),
 * shouldShowChainplayCountdown, shouldAutoPlayNextEpisode, trackPlayerInteraction and
 * shouldShowEndBoard (the end board opens this long before the end when an episode has no
 * end-credits marker).
 *
 * When the app gets no playback config the store is skipped and chainplay stays off, as in the
 * stock app. Chromecast sessions use their own countdown and are not changed.
 *
 * See COMPATIBILITY_DRTV for the verified version.
 */
@Suppress("unused")
val nextEpisodeCountdownPatch = bytecodePatch(
    name = "Next episode countdown",
    description = "Sets how many seconds the countdown to the next episode lasts.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DRTV)

    val seconds = intOption(
        key = "seconds",
        default = 5,
        values = mapOf("3" to 3, "5" to 5, "10" to 10, "15" to 15),
        title = "Seconds",
        description = "How long the countdown lasts (1 to 60 seconds).",
        required = true,
    ) { it != null && it in COUNTDOWN_SECONDS }

    execute {
        val what = "Next episode countdown"
        val value = seconds.value ?: throw PatchException("$what: no value")
        if (value !in COUNTDOWN_SECONDS) throw PatchException("$what: $value is not between 1 and 60")
        val millis = value * 1000

        val method = PlayerViewModelInitFingerprint.method
        val insns = method.implementation?.instructions?.toList()
            ?: throw PatchException("${method.definingClass}->${method.name} has no implementation")
        val stores = insns.indices.filter { index ->
            val field = (insns[index] as? ReferenceInstruction)?.reference as? FieldReference
            insns[index].opcode == Opcode.IPUT && field?.definingClass == PLAYER_VIEW_MODEL &&
                field.name == "chainPlayCountdown" && field.type == "I"
        }
        val store = stores.singleOrNull() ?: throw PatchException(
            "$what: expected one chainPlayCountdown store in the constructor, found ${stores.size}",
        )
        val register = (insns[store] as TwoRegisterInstruction).registerA
        val convert = insns[store - 1]
        if (convert.opcode != Opcode.LONG_TO_INT || (convert as OneRegisterInstruction).registerA != register) {
            throw PatchException("$what: expected long-to-int v$register before the store, got ${convert.opcode}")
        }

        method.requireNoBranchTargetAt(store, what)
        method.addInstructionChecked(store, "const v$register, $millis")
    }
}
