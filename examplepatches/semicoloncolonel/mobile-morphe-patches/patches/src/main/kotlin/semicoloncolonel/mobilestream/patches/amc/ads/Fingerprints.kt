package semicoloncolonel.mobilestream.patches.amc.ads

import app.morphe.patcher.Fingerprint

// AMC+ phone build 1.8.62.1 (versionCode 179216108).
//
// VideoPlayerComponent.setVideoToPlayer(model, video, isOffline) decides how a
// Brightcove Video reaches the player. Live and offline videos go straight to
// BaseVideoView.add(). Everything else is wrapped in a new Brightcove
// SSAIComponent (obfuscated to com.brightcove.ssai.q), whose processVideo
// (q.W) fetches the VMAP and plays the ad-stitched stream. AMC+'s own classes
// keep their names in this build.
object SetVideoToPlayerFingerprint : Fingerprint(
    definingClass = "Lcom/amcn/microapp/video_player/player/VideoPlayerComponent;",
    name = "setVideoToPlayer",
    parameters = listOf(
        "Lcom/amcn/microapp/video_player/model/VideoPlayerModel;",
        "Lcom/brightcove/player/model/Video;",
        "Z",
    ),
    returnType = "V",
)

// AMC+ 3.10.0 (versionCode 200000306) and later: a React Native rewrite on
// DICE's Doris player, whose classes keep their names.

// The player. Its constructor builds the DorisAdHandler that every ad
// extension (Yospace, MediaTailor, IMA) reports its ad events to.
object ExoDorisConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/diceplatform/doris/ExoDoris;",
    name = "<init>",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.size > 10 },
)

// DorisAdHandler.handleAdEvent(DorisAdEvent): the single sink for ad events.
object HandleAdEventFingerprint : Fingerprint(
    definingClass = "Lcom/diceplatform/doris/internal/DorisAdHandler;",
    name = "handleAdEvent",
    parameters = listOf("Lcom/diceplatform/doris/entity/DorisAdEvent;"),
    returnType = "V",
)

// Vesper's AdConfig(imaCsai, yoSsai, amtSsai), built from the playback API's
// ad units. IMA client-side ads are used only when there is no SSAI provider,
// and Doris cannot skip them, so their properties are dropped here.
object AdConfigConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/vesper/sdk/android/source/ad/AdConfig;",
    name = "<init>",
    parameters = listOf(
        "Lcom/diceplatform/doris/entity/ImaCsaiProperties;",
        "Lcom/diceplatform/doris/entity/YoSsaiProperties;",
        "Lcom/diceplatform/doris/entity/AmtSsaiProperties;",
    ),
    returnType = "V",
)
