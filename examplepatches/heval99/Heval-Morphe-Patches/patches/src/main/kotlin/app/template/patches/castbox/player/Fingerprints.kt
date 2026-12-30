package app.template.patches.castbox.player

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall

internal const val CASTBOX_PLAYER = "Lfm/castbox/audio/radio/podcast/ui/play/episode/CastboxNewPlayerActivity;"

internal object PlayerOnCreateFingerprint : Fingerprint(
    definingClass = CASTBOX_PLAYER,
    name = "onCreate",
    returnType = "V",
    strings = listOf(KEEP_SCREEN_ON_KEY),
)

// Adds FLAG_KEEP_SCREEN_ON (128) every time the player comes to the front, whatever the remote value says.
internal object PlayerOnStartFingerprint : Fingerprint(
    definingClass = CASTBOX_PLAYER,
    name = "onStart",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        literal(128),
        methodCall(definingClass = "Landroid/view/Window;", name = "addFlags", location = MatchAfterImmediately()),
    ),
)
