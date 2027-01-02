package dev.ytmruskippper.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

/**
 * Parses the player response. Its first String getter after the playability check is the video ID,
 * which confirms which track is actually loaded.
 */
internal object PlayerResponseFingerprint : Fingerprint(
    isStatic = false,
    parameters = listOf("L", "Ljava/lang/String;"),
    strings = listOf("Null initialPlayabilityStatus"),
    filters = listOf(
        methodCall(parameters = emptyList(), returnType = "Ljava/lang/String;"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
    ),
)

/** Publishes metadata to the Android media session, whose controller sends Next. */
internal object MediaSessionMetadataFingerprint : Fingerprint(
    isStatic = false,
    returnType = "V",
    parameters = listOf("Landroid/support/v4/media/MediaMetadataCompat;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/media/session/MediaSession;",
            name = "setMetadata",
            parameters = listOf("Landroid/media/MediaMetadata;"),
            returnType = "V",
        ),
    ),
)

/**
 * Updates the media notification from an optional track model. It casts the model, reads the title
 * and the artist credit from it, and publishes both. The model also holds the video ID and the
 * artist byline runs, see NotificationTrack.java.
 */
internal object NotificationTrackFingerprint : Fingerprint(
    isStatic = false,
    returnType = "V",
    parameters = listOf("Lj\$/util/Optional;", "Lj\$/util/Optional;"),
    filters = listOf(
        checkCast("L"),
        methodCall(
            opcode = Opcode.INVOKE_INTERFACE,
            parameters = emptyList(),
            returnType = "Ljava/lang/String;",
            location = MatchAfterWithin(2),
        ),
        methodCall(
            opcode = Opcode.INVOKE_INTERFACE,
            parameters = emptyList(),
            returnType = "Ljava/lang/String;",
            location = MatchAfterWithin(2),
        ),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            parameters = listOf("Ljava/lang/CharSequence;", "Ljava/lang/CharSequence;"),
            returnType = "V",
            location = MatchAfterWithin(2),
        ),
    ),
)

/** onCreate of an Application base class of YouTubeMusicTikTokRoot_Application. */
internal object ApplicationOnCreateFingerprint : Fingerprint(
    name = "onCreate",
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("activity"),
)

private const val YOUTUBE_TEXT_VIEW = "Lcom/google/android/libraries/youtube/common/ui/YouTubeTextView;"

/** The presenter of the Now Playing page. */
private object WatchPagePresenterFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("WatchPagePresenter"),
)

/**
 * Sets the texts of the Now Playing page in a row: title, artist, then their hidden duplicates,
 * which are plain TextViews. The second call sets the visible `artist` view.
 */
internal object NowPlayingArtistFingerprint : Fingerprint(
    classFingerprint = WatchPagePresenterFingerprint,
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = YOUTUBE_TEXT_VIEW,
            name = "setText",
            parameters = listOf("Ljava/lang/CharSequence;"),
        ),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            type = YOUTUBE_TEXT_VIEW,
            location = MatchAfterImmediately(),
        ),
        methodCall(
            definingClass = YOUTUBE_TEXT_VIEW,
            name = "setText",
            parameters = listOf("Ljava/lang/CharSequence;"),
            location = MatchAfterImmediately(),
        ),
    ),
)

/**
 * Builds the app's network requests. The URL is an argument of the first call, and the headers are
 * the map that the last one reads.
 */
internal object BuildRequestFingerprint : Fingerprint(
    isStatic = true,
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            name = "newUrlRequestBuilder",
            parameters = listOf(
                "Ljava/lang/String;",
                "Lorg/chromium/net/UrlRequest\$Callback;",
                "Ljava/util/concurrent/Executor;",
            ),
        ),
        methodCall(
            definingClass = "Lorg/chromium/net/UploadDataProviders;",
            name = "create",
            location = MatchAfterWithin(6),
        ),
        methodCall(
            opcode = Opcode.INVOKE_INTERFACE,
            definingClass = "Ljava/util/Map;",
            name = "entrySet",
            location = MatchAfterWithin(10),
        ),
    ),
)
