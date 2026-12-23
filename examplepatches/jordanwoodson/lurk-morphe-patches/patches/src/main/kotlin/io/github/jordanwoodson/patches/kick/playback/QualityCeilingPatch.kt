package io.github.jordanwoodson.patches.kick.playback

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import io.github.jordanwoodson.patches.kick.player.AvailableVideoTracksFingerprint
import io.github.jordanwoodson.patches.kick.player.KICK_PLAYER
import io.github.jordanwoodson.patches.kick.player.SetMaxResolutionFingerprint
import io.github.jordanwoodson.patches.kick.player.VIDEO_PLAYER
import io.github.jordanwoodson.patches.kick.player.VIDEO_SIZE
import io.github.jordanwoodson.patches.kick.settings.kickMatch
import io.github.jordanwoodson.patches.kick.settings.kickSettingsPatch
import io.github.jordanwoodson.patches.kick.shared.Constants.COMPATIBILITY_KICK
import io.github.jordanwoodson.patches.kick.shared.kickHermes
import io.github.jordanwoodson.patches.kick.shared.kickHermesPatch
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.shared.addInstructions
import io.github.jordanwoodson.patches.shared.argumentRegister
import io.github.jordanwoodson.patches.shared.bridge
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.parameterRegister
import io.github.jordanwoodson.patches.shared.thisRegister

/** Smali descriptor of the extension's quality class. */
internal const val KICK_QUALITY = "Lio/github/jordanwoodson/extension/shared/kick/KickQuality;"

/**
 * Hands Lurk every quality ceiling on its way to Kick's player, and whether it is a pick. Default video quality (its
 * mobile-data limit) and Keep the chosen quality both use it; without either switched on every size passes unchanged.
 */
internal val qualityCeilingPatch = bytecodePatch {
    compatibleWith(COMPATIBILITY_KICK)
    dependsOn(kickHermesPatch, kickSettingsPatch)

    execute {
        // Every ceiling reaches the player as its maxResolution, a video size: the stream's starting one, Auto and a
        // picked quality. A pick can have the starting ceiling's own height (720p on most streams). The two differ
        // in how the store gets there: setDefaultMaxResolution reads the player's availableVideoTracks and sets the
        // ceiling it reduces them to, in one call; setUserSelectedMaxResolution sets the size it was handed. The read
        // is reported to the extension, and both functions are checked to still be shaped that way.
        val startsFromTracks = kickHermes.function("setDefaultMaxResolution")
        if (kickHermes.instructions(startsFromTracks).count(kickHermes.reads("availableVideoTracks")) != 1) {
            throw PatchException("Kick: setDefaultMaxResolution no longer reads the player's video tracks once")
        }
        val picks = kickHermes.function("setUserSelectedMaxResolution")
        if (kickHermes.instructions(picks).any(kickHermes.reads("availableVideoTracks"))) {
            throw PatchException("Kick: setUserSelectedMaxResolution reads the player's video tracks now")
        }
        AvailableVideoTracksFingerprint.kickMatch("player video tracks getter").method.apply {
            addInstructions(0, invokeStatic("$KICK_PLAYER->onVideoTracksRead(Ljava/lang/Object;)V", parameterRegister(0)))
        }
        SetMaxResolutionFingerprint.kickMatch("player maxResolution setter").method.apply {
            Locators.record("kick.default_video_quality.set_max_resolution", this)
            val size = argumentRegister(0, VIDEO_SIZE)
            addInstructions(0, """
                ${invokeStatic("$KICK_QUALITY->maxResolution(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",
                    thisRegister(), size)}
                move-result-object v$size
                check-cast v$size, $VIDEO_SIZE
            """)
        }
        val videoTrack = "Lcom/kick/mobile/playerv3/records/VideoTrack;"
        bridge(KICK_PLAYER, "playerContext", """
            check-cast p0, $VIDEO_PLAYER
            invoke-virtual { p0 }, $VIDEO_PLAYER->getContext()Landroid/content/Context;
            move-result-object p0
            return-object p0
        """)
        bridge(KICK_PLAYER, "videoTracks", """
            check-cast p0, $VIDEO_PLAYER
            invoke-virtual { p0 }, $VIDEO_PLAYER->getAvailableVideoTracks()Ljava/util/List;
            move-result-object p0
            return-object p0
        """)
        bridge(KICK_PLAYER, "trackHeight", """
            check-cast p0, $videoTrack
            invoke-virtual { p0 }, $videoTrack->getSize()$VIDEO_SIZE
            move-result-object p0
            if-eqz p0, :none
            invoke-virtual { p0 }, $VIDEO_SIZE->getHeight()I
            move-result p0
            return p0
            :none
            const/4 p0, 0x0
            return p0
        """)
        bridge(KICK_PLAYER, "sizeWidth", """
            check-cast p0, $VIDEO_SIZE
            invoke-virtual { p0 }, $VIDEO_SIZE->getWidth()I
            move-result p0
            return p0
        """)
        bridge(KICK_PLAYER, "sizeHeight", """
            check-cast p0, $VIDEO_SIZE
            invoke-virtual { p0 }, $VIDEO_SIZE->getHeight()I
            move-result p0
            return p0
        """)
        bridge(KICK_PLAYER, "videoSize", """
            new-instance v0, $VIDEO_SIZE
            invoke-direct { v0, p0, p1 }, $VIDEO_SIZE-><init>(II)V
            return-object v0
        """, locals = 1)
    }
}
