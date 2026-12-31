package app.morphe.patches.connect.fingerprints

import app.morphe.patcher.Fingerprint

/** Fingerprint for YouTube Music's MusicActivity.onCreate, used to hook ConnectActivity.install.
 * The morphe-patches-library jar does not expose app.morphe.patches.music.shared.MusicActivityOnCreateFingerprint,
 * so this is kept inline. */
val MusicActivityOnCreateFingerprint = Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/music/activities/MusicActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)
