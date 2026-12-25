package app.stylus.patches.vlc.font

import app.morphe.patcher.Fingerprint

/** LibVLC constructor that accepts the application context and native player options. */
internal object LibVlcConstructorFingerprint : Fingerprint(
    definingClass = "Lorg/videolan/libvlc/LibVLC;",
    name = "<init>",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/util/List;"),
)
