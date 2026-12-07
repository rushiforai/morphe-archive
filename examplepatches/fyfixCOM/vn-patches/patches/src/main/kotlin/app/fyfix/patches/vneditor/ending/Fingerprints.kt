package app.fyfix.patches.vneditor.ending

import app.morphe.patcher.Fingerprint

/*
 * Fingerprints for the "Made with VN" ending card (issue #4).
 *
 * The ending card is a "trailer": a synthetic timeline slice of type
 * VideoSlice.TYPE_TRAILER_IMAGE (3) or TYPE_TRAILER_VIDEO (4) whose visuals
 * come from NewTrailerDrawable (nickname + "ic_trailer_logo"). All hooks
 * below target keep-named classes in com.frontrow.* that survive R8, so the
 * fingerprints are stable across app updates. If VN ever renames them, the
 * patch fails closed with a fingerprint report instead of a broken APK.
 */

/** Draft.hasTrailer()Z — true when a type-3/4 trailer slice exists. */
object DraftHasTrailerFingerprint : Fingerprint(
    definingClass = "Lcom/frontrow/data/bean/Draft;",
    name = "hasTrailer",
    returnType = "Z",
    parameters = listOf(),
)

/** EditorVideoView.setHasEnding(Z)V — enables the trailer overlay on the player. */
object SetHasEndingFingerprint : Fingerprint(
    definingClass = "Lcom/frontrow/videoplayer/EditorVideoView;",
    name = "setHasEnding",
    returnType = "V",
    parameters = listOf("Z"),
)

/**
 * EditorVideoView.setUserNicknameForTrailer(String)V — builds the
 * NewTrailerDrawable ("Made with VN" + nickname) and stores it on the
 * PlayerCoverView. Neutralising this keeps the export generator without a
 * trailer drawable.
 */
object SetUserNicknameForTrailerFingerprint : Fingerprint(
    definingClass = "Lcom/frontrow/videoplayer/EditorVideoView;",
    name = "setUserNicknameForTrailer",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

/** PlayerCoverView.setShowTrailer(Z)V — shows the trailer overlay. */
object SetShowTrailerFingerprint : Fingerprint(
    definingClass = "Lcom/frontrow/videoplayer/widget/PlayerCoverView;",
    name = "setShowTrailer",
    returnType = "V",
    parameters = listOf("Z"),
)

/** PlayerCoverView.setTrailerDrawable(VideoSubtitleDrawable)V — stores the drawable. */
object SetTrailerDrawableFingerprint : Fingerprint(
    definingClass = "Lcom/frontrow/videoplayer/widget/PlayerCoverView;",
    name = "setTrailerDrawable",
    returnType = "V",
    parameters = listOf("Lcom/frontrow/core/subtitle/VideoSubtitleDrawable;"),
)
