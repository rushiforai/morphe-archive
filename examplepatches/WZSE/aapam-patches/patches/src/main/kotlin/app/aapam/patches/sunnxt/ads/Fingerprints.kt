package app.aapam.patches.sunnxt.ads

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal object VideoPlaybackOnResumeFingerprint : Fingerprint(
    definingClass = "Lcom/androidtv/myplex/ui/activity/VideoPlaybackActivity;",
    name = "onResume",
    parameters = emptyList(),
    returnType = "V",
)

internal object VideoPlaybackOnStopFingerprint : Fingerprint(
    definingClass = "Lcom/androidtv/myplex/ui/activity/VideoPlaybackActivity;",
    name = "onStop",
    parameters = emptyList(),
    returnType = "V",
)

internal object ExoPlayerBuilderBuildFingerprint : Fingerprint(
    definingClass = "Landroidx/media3/exoplayer/ExoPlayer\$Builder;",
    name = "build",
    parameters = emptyList(),
    returnType = "Landroidx/media3/exoplayer/ExoPlayer;",
)

internal object HlsManifestParserFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf(
        "HlsManifestParser",
        "#EXT-X-CUE-OUT",
        "#EXT-X-CUE-IN",
        "#EXT-OATCLS-SCTE35",
        "#EXT-X-DATERANGE",
        "#EXT-X-PROGRAM-DATE-TIME:",
    ),
)
