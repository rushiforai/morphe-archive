package dev.materialtidal.patches.tidal.playback.scrobble

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal object ScrobbleAppOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/aspiro/wamp/App;",
    name = "onCreate",
    parameters = emptyList(),
    returnType = "V",
)

internal object ScrobbleAudioPlayerSingletonFingerprint : Fingerprint(
    definingClass = "Lcom/aspiro/wamp/player/a\$c;",
    parameters = emptyList(),
    returnType = "Lcom/aspiro/wamp/player/a;",
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

internal object ScrobbleBroadcastDispatcherClinitFingerprint : Fingerprint(
    name = "<clinit>",
    parameters = emptyList(),
    returnType = "V",
    strings = listOf(
        ".widget.action.FAVORITE_BUTTON_CLICKED",
        ".player.action.STATE_UPDATED",
    ),
)
