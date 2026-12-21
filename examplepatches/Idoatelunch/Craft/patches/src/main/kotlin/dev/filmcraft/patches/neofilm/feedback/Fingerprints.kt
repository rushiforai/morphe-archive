package dev.filmcraft.patches.neofilm.feedback

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

internal object PlayShutterSoundFingerprint : Fingerprint(
    definingClass = "Lcom/zerodev/neofilm/data/sound/SoundManagerImpl;",
    name = "playShutterSound",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Lcom/zerodev/neofilm/data/camera/ShutterSoundStyle;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/media/SoundPool;",
            name = "play",
            parameters = listOf("I", "F", "F", "I", "I", "F"),
            returnType = "I"
        )
    )
)

internal object PreviewShutterSoundFingerprint : Fingerprint(
    definingClass = "Lcom/zerodev/neofilm/data/sound/SoundManagerImpl;",
    name = "previewShutterSound",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Lcom/zerodev/neofilm/data/camera/ShutterSoundStyle;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/media/SoundPool;",
            name = "play",
            parameters = listOf("I", "F", "F", "I", "I", "F"),
            returnType = "I"
        )
    )
)

internal object PlayReloadSoundFingerprint : Fingerprint(
    definingClass = "Lcom/zerodev/neofilm/data/sound/SoundManagerImpl;",
    name = "playReloadSound",
    isStatic = false,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/media/SoundPool;",
            name = "play",
            parameters = listOf("I", "F", "F", "I", "I", "F"),
            returnType = "I"
        )
    )
)

internal object MechanicalHapticHelperFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf("Landroid/view/View;"),
    filters = listOf(
        string("view"),
        literal(30),
        literal(12),
        methodCall(
            definingClass = "Landroid/view/View;",
            name = "performHapticFeedback",
            parameters = listOf("I", "I"),
            returnType = "Z"
        ),
        literal(3)
    )
)
