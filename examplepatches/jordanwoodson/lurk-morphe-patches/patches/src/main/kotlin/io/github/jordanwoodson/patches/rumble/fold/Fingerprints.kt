package io.github.jordanwoodson.patches.rumble.fold

import app.morphe.patcher.Fingerprint

// Named in the manifest and by Hilt, so R8 keeps these names.
internal const val MAIN_ACTIVITY = "Lcom/rumble/battles/landing/RumbleMainActivity;"
internal const val VIDEO_DETAILS = "Lcom/rumble/battles/feed/presentation/videodetails/VideoDetailsViewModel;"

/** Media3's frame around the video surface, a child of its player view. Its name is kept; the player view's isn't. */
internal const val VIDEO_FRAME = "Landroidx/media3/ui/AspectRatioFrameLayout;"

internal object MainActivityCreateFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY, name = "onCreate", returnType = "V", parameters = listOf("Landroid/os/Bundle;"),
)

/**
 * The use case that picks the video page's layout (Compact, Wide or WideWithPanel) from: full screen, a flag of
 * the view model's, the window's width in dp and the orientation. [layout] is the layout enum's type.
 */
/** The video page's state, a data class: its toString starts with its source name. */
internal object PageStateFingerprint : Fingerprint(
    name = "toString", returnType = "Ljava/lang/String;", parameters = emptyList(),
    strings = listOf("VideoDetailsState(isPlayListPlayBackMode=", ", layoutState="),
)

internal fun layoutTypeFingerprint(layout: String) = Fingerprint(
    returnType = layout, parameters = listOf("Z", "Z", "I", "I"),
)
