package io.github.sabopura.violatv.tools

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string

/**
 * The native player's handler of the stream's timed metadata (the playlist's DATERANGE cues, one
 * JSON object each): stitched ads, their quartiles, client ads, the stream source, picture-by-picture.
 */
private object AdsProbeCueHandler : Fingerprint(
    returnType = "V",
    parameters = listOf("Lorg/json/JSONObject;"),
    filters = listOf(string("twitch-stitched-ad"), string("pbyp-preflight")),
)

/** The React Native player's router of the same cues (Twitch's own player when ViolaTV's native player is off). */
private object AdsProbeRnCueRouter : Fingerprint(
    definingClass = "Lcom/twitchrn/player/PlaybackSlot;",
    name = "routeAdCue",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

/**
 * Only in the gates' ad measurements (gates/ads_probe.py; it never ships): logs every cue the native
 * player receives, unchanged, under the tag ViolaTVProbe, so the gates can count real ad breaks
 * (goal P2) without changing what Twitch does with them. The React Native player's cues are logged too.
 */
@Suppress("unused")
val adsProbePatch = bytecodePatch(name = "ViolaTV gates: log the player's cues", default = false) {
    execute {
        val method = AdsProbeCueHandler.match().method
        val cue = method.implementation!!.registerCount - 1 // the one parameter (p1)
        method.addInstructions(
            0,
            """
                invoke-static {v$cue}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;
                move-result-object v0
                const-string v1, "ViolaTVProbe"
                invoke-static {v1, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
            """,
        )
        // The React Native player hands its router each cue's JSON text (p1 of an instance method).
        val router = AdsProbeRnCueRouter.match().method
        val text = router.implementation!!.registerCount - 1
        router.addInstructions(
            0,
            """
                const-string v0, "ViolaTVProbe"
                invoke-static {v0, v$text}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
            """,
        )
    }
}
