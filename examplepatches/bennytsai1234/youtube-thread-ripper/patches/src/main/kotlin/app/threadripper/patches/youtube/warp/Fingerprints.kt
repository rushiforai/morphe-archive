package app.threadripper.patches.youtube.warp

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/** onCreate of the app's main activity; activity names are kept, as the manifest refers to them. */
internal object MainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/app/watchwhile/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/** ExoPlayerImplInternal.doSomeWork(), identified by its trace section. */
internal object PlaybackLoopFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(string("doSomeWork")),
)
