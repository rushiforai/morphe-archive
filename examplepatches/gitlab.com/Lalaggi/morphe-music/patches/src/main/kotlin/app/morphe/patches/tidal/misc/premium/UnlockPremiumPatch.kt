package app.morphe.patches.tidal.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.shared.compat.AppCompatibilities

internal object IsPaidWithDjSubscriptionFingerprint : Fingerprint(
    definingClass = "Lcom/tidal/android/user/usersubscription/data/UserSubscription;",
    name = "isPaidWithDjSubscription",
    returnType = "Z",
)

internal object IsPaidWithoutDjSubscriptionFingerprint : Fingerprint(
    definingClass = "Lcom/tidal/android/user/usersubscription/data/UserSubscription;",
    name = "isPaidWithoutDjSubscription",
    returnType = "Z",
)

internal object IsInValidOfflineModeFingerprint : Fingerprint(
    definingClass = "Lcom/tidal/android/user/usersubscription/data/UserSubscription;",
    name = "isInValidOfflineMode",
    returnType = "Z",
    parameters = listOf("Ljava/util/Date;"),
)

internal object GetHighestSoundQualityFingerprint : Fingerprint(
    definingClass = "Lcom/tidal/android/user/usersubscription/data/UserSubscription;",
    name = "getHighestSoundQuality",
    returnType = "Ljava/lang/String;",
)

internal object IsIntroSubscriptionFingerprint : Fingerprint(
    definingClass = "Lcom/tidal/android/user/usersubscription/data/UserSubscription;",
    name = "isIntroSubscription",
    returnType = "Z",
)

internal object GetAssetPresentationTrackFingerprint : Fingerprint(
    definingClass = "Lcom/tidal/sdk/player/streamingapi/playbackinfo/model/PlaybackInfo${"$"}Track;",
    name = "getAssetPresentation",
    returnType = "Lcom/tidal/sdk/player/common/model/AssetPresentation;",
)

internal object GetAssetPresentationVideoFingerprint : Fingerprint(
    definingClass = "Lcom/tidal/sdk/player/streamingapi/playbackinfo/model/PlaybackInfo${"$"}Video;",
    name = "getAssetPresentation",
    returnType = "Lcom/tidal/sdk/player/common/model/AssetPresentation;",
)

internal object GetAssetPresentationLegacyTrackFingerprint : Fingerprint(
    definingClass = "Lcom/tidal/android/playback/playbackinfo/PlaybackInfo${"$"}Track;",
    name = "getAssetPresentation",
    returnType = "Lcom/tidal/android/playback/AssetPresentation;",
)

internal object GetAssetPresentationLegacyVideoFingerprint : Fingerprint(
    definingClass = "Lcom/tidal/android/playback/playbackinfo/PlaybackInfo${"$"}Video;",
    name = "getAssetPresentation",
    returnType = "Lcom/tidal/android/playback/AssetPresentation;",
)

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock premium",
    description = "Unlocks Tidal premium features including offline downloads, HiFi/Master audio quality, and paid subscription status.",
) {
    compatibleWith(AppCompatibilities.TIDAL)

    execute {
        IsPaidWithDjSubscriptionFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """
        )

        IsPaidWithoutDjSubscriptionFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """
        )

        IsInValidOfflineModeFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """
        )

        GetHighestSoundQualityFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "HI_RES"
                return-object v0
            """
        )

        IsIntroSubscriptionFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )

        GetAssetPresentationTrackFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lcom/tidal/sdk/player/common/model/AssetPresentation;->FULL:Lcom/tidal/sdk/player/common/model/AssetPresentation;
                return-object v0
            """
        )

        GetAssetPresentationVideoFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lcom/tidal/sdk/player/common/model/AssetPresentation;->FULL:Lcom/tidal/sdk/player/common/model/AssetPresentation;
                return-object v0
            """
        )

        GetAssetPresentationLegacyTrackFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lcom/tidal/android/playback/AssetPresentation;->FULL:Lcom/tidal/android/playback/AssetPresentation;
                return-object v0
            """
        )

        GetAssetPresentationLegacyVideoFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lcom/tidal/android/playback/AssetPresentation;->FULL:Lcom/tidal/android/playback/AssetPresentation;
                return-object v0
            """
        )
    }
}
