package app.ayufa.patches.twitch.playback

import app.ayufa.patches.twitch.settings.twitchSettingsPatch
import app.ayufa.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import app.ayufa.patches.twitch.shared.TWITCH_FEATURES
import app.ayufa.patches.twitch.shared.addCheckedInstructions
import app.ayufa.patches.twitch.shared.argumentParam
import app.ayufa.patches.twitch.shared.argumentRegister
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

internal object TheatreRouteDecisionFingerprint : Fingerprint(
    definingClass = "Ltv/twitch/android/feature/discovery/feed/rn/theatre/RNTheatreRouteDecisionKt;",
    name = "rnTheatreRouteDecision",
    returnType = "Ltv/twitch/android/feature/discovery/feed/rn/theatre/RNTheatreRouteDecision;",
)

@Suppress("unused")
val nativePlayerPatch = bytecodePatch(
    name = "Native player for live streams",
    description = "Routes live streams to Twitch's native Android player so native player controls, chat features, and the other Twitch patches work on live content.",
    default = true,
) {
    category("Twitch")
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)

    execute {
        // Route live streams to Twitch's native Android player so live streams get
        // all native player/chat patches (reload button, button hiding, chat state notices, etc.).
        val routeMethod = TheatreRouteDecisionFingerprint.method
        val isLiveReg = routeMethod.argumentRegister(0)
        val isLiveParam = routeMethod.argumentParam(0)
        if (isLiveReg > 255) {
            throw PatchException("Twitch: rnTheatreRouteDecision register v$isLiveReg exceeds move-result range")
        }
        routeMethod.addCheckedInstructions(
            0,
            """
                invoke-static/range { $isLiveParam .. $isLiveParam }, $TWITCH_FEATURES->routeLiveToReactNative(Z)Z
                move-result $isLiveParam
            """,
        )
    }
}
