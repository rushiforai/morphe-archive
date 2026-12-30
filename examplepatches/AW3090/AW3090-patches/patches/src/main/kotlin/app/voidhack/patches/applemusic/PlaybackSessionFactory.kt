package app.voidhack.patches.applemusic

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

private const val SESSION = "Landroid/media/session/MediaSession;"
private const val CONTEXT_TYPE = "Landroid/content/Context;"

// Media3 has separate platform session factories for the two Android constructor signatures.
internal class PlaybackSessionFactory(constructorParameters: List<String>) : Fingerprint(
    parameters = listOf(CONTEXT_TYPE, "Ljava/lang/String;", "Landroid/os/Bundle;"),
    returnType = SESSION,
    filters = listOf(methodCall(definingClass = SESSION, name = "<init>", parameters = constructorParameters)),
)
