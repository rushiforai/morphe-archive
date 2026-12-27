package app.turboready.patches.music

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.turboready.patches.music.Constants.EXTENSION_CLASS

/**
 * Every call of the framework method MediaSession.setMetadata(MediaMetadata) in the app.
 * androidx MediaSessionCompat and Media3 end up here, and Android Auto and the media
 * notification read their title/artist from this metadata.
 *
 * Calls made by extension code (ours, or Morphe's) are skipped: they set metadata on purpose.
 */
internal object SetMetadataCallFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Landroid/media/session/MediaSession;",
            name = "setMetadata",
            parameters = listOf("Landroid/media/MediaMetadata;")
        )
    ),
    custom = { _, classDef -> !isExtension(classDef.type) }
)

/** Every MediaSession.setPlaybackState(PlaybackState) call: our picture/panel button is added there. */
internal object SetPlaybackStateCallFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Landroid/media/session/MediaSession;",
            name = "setPlaybackState",
            parameters = listOf("Landroid/media/session/PlaybackState;")
        )
    ),
    custom = { _, classDef -> !isExtension(classDef.type) }
)

/** MediaSession.setCallback(Callback): the callback is wrapped to receive the button press. */
internal object SetCallbackCallFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Landroid/media/session/MediaSession;",
            name = "setCallback",
            parameters = listOf("Landroid/media/session/MediaSession\$Callback;")
        )
    ),
    custom = { _, classDef -> !isExtension(classDef.type) }
)

/** MediaSession.setCallback(Callback, Handler), as androidx MediaSessionCompat calls it. */
internal object SetCallbackHandlerCallFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Landroid/media/session/MediaSession;",
            name = "setCallback",
            parameters = listOf("Landroid/media/session/MediaSession\$Callback;", "Landroid/os/Handler;")
        )
    ),
    custom = { _, classDef -> !isExtension(classDef.type) }
)

private fun isExtension(type: String) = type.startsWith("Lapp/morphe/") || type.startsWith("Lapp/turboready/")

/** TurboStatus.isAutoPanel(), switched to false by the option "Engine panel automatically". */
internal object AutoPanelFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "isAutoPanel",
    returnType = "Z",
    parameters = listOf()
)

/** TurboStatus.isEngineAfterArtist(), switched to true by the option "Engine text after the artist". */
internal object EngineAfterArtistFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "isEngineAfterArtist",
    returnType = "Z",
    parameters = listOf()
)

/** TurboStatus.isTestMode(), switched to true by the "Test mode" option. */
internal object TestModeFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "isTestMode",
    returnType = "Z",
    parameters = listOf()
)
