package io.github.jordanwoodson.patches.kick.player

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.all.misc.hermes.HERMES_BUNDLE_PATH
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import io.github.jordanwoodson.patches.kick.settings.kickMatch
import io.github.jordanwoodson.patches.kick.settings.kickSettings
import io.github.jordanwoodson.patches.kick.shared.Constants.COMPATIBILITY_KICK
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.shared.addInstructionsWithLabels
import io.github.jordanwoodson.patches.shared.bridge
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting

private const val KEY = "refresh_stream"
private const val RELOAD = "lurkReload"
private const val ADDRESS = "lurkAddress"
private const val SHARED_OBJECT = "Lexpo/modules/kotlin/sharedobjects/SharedObject;"

/** The event of Kick's player on which its JavaScript fetches the stream's address again and loads that. */
private const val RELOAD_REQUESTED = "sourceReloadRequested"

/** Only reads Kick's JavaScript, so unlike the patches that edit it this doesn't turn its updates off. */
internal val reloadRequestPatch = rawResourcePatch {
    compatibleWith(COMPATIBILITY_KICK)

    execute {
        if (RELOAD_REQUESTED !in get(HERMES_BUNDLE_PATH, true).readBytes().toString(Charsets.ISO_8859_1)) {
            throw PatchException("Kick: its JavaScript no longer listens for $RELOAD_REQUESTED")
        }
    }
}

@Suppress("unused")
val refreshStreamPatch = bytecodePatch(
    name = "Refresh stream",
    description = "Hold the video to reload a stream or resume a recording at the same spot.",
) {
    compatibleWith(COMPATIBILITY_KICK)
    // The long press is read in MainActivity's dispatchTouchEvent (kickPlayerTouchPatch), on Kick's player view.
    dependsOn(kickPlayerTouchPatch, reloadRequestPatch)

    execute {
        // Kick's player keeps the source React Native last loaded (its committed source) and loads a new one through
        // prepare(), with the source set as its uncommitted one, which builds the Media3 source with Kick's own data
        // source, headers and live configuration. Loading the committed source again is the reload. The getter is
        // private, so the patch gives the player a method that does it.
        val prepare = PlayerPrepareFingerprint.kickMatch("player prepare").method
        val player = mutableClassDefBy(prepare.definingClass)
        fun has(name: String, returnType: String, parameters: List<String>) = player.methods.any {
            it.name == name && it.returnType == returnType && it.parameterTypes.map(Any::toString) == parameters
        }
        if (!has("getCommitedSource", VIDEO_SOURCE, emptyList()) || !has("setUncommittedSource", "V", listOf(VIDEO_SOURCE))) {
            throw PatchException("Kick: the player no longer keeps a committed and an uncommitted source")
        }
        if (player.methods.any { it.name == RELOAD || it.name == ADDRESS }) {
            throw PatchException("Kick: the player already has $RELOAD or $ADDRESS")
        }
        // v0, then this (v1).
        player.methods.add(
            ImmutableMethod(
                player.type, RELOAD, emptyList(), "Z", AccessFlags.PUBLIC.value, null, null,
                MutableMethodImplementation(2),
            ).toMutable().apply {
                addInstructionsWithLabels(0, """
                    invoke-direct { p0 }, $VIDEO_PLAYER->getCommitedSource()$VIDEO_SOURCE
                    move-result-object v0
                    if-eqz v0, :none
                    invoke-virtual { p0, v0 }, $VIDEO_PLAYER->setUncommittedSource($VIDEO_SOURCE)V
                    invoke-virtual { p0 }, $VIDEO_PLAYER->prepare()V
                    const/4 v0, 0x1
                    return v0
                    :none
                    const/4 v0, 0x0
                    return v0
                """)
            },
        )
        // A live stream's address expires, and only Kick's JavaScript can get another.
        player.methods.add(
            ImmutableMethod(
                player.type, ADDRESS, emptyList(), "Ljava/lang/String;", AccessFlags.PUBLIC.value, null, null,
                MutableMethodImplementation(2),
            ).toMutable().apply {
                addInstructionsWithLabels(0, """
                    invoke-direct { p0 }, $VIDEO_PLAYER->getCommitedSource()$VIDEO_SOURCE
                    move-result-object v0
                    if-eqz v0, :none
                    invoke-virtual { v0 }, $VIDEO_SOURCE->getUri()Landroid/net/Uri;
                    move-result-object v0
                    if-eqz v0, :none
                    invoke-virtual { v0 }, Landroid/net/Uri;->toString()Ljava/lang/String;
                    move-result-object v0
                    return-object v0
                    :none
                    const/4 v0, 0x0
                    return-object v0
                """)
            },
        )
        val emits = classDefByOrNull(SHARED_OBJECT)?.methods?.any {
            it.name == "emit" && it.parameterTypes.map(Any::toString) == listOf("Ljava/lang/String;", "Ljava/lang/Object;")
        }
        if (emits != true || player.superclass != SHARED_OBJECT) {
            throw PatchException("Kick: the player no longer sends events to its JavaScript as Expo's shared object")
        }
        Locators.record("kick.refresh_stream.prepare", prepare)
        bridge(KICK_TOUCH, "address", """
            check-cast p0, $PLAYER_VIEW
            invoke-virtual { p0 }, $PLAYER_VIEW->getVideoPlayer()$VIDEO_PLAYER
            move-result-object v0
            if-eqz v0, :none
            invoke-virtual { v0 }, $VIDEO_PLAYER->$ADDRESS()Ljava/lang/String;
            move-result-object v0
            return-object v0
            :none
            const/4 v0, 0x0
            return-object v0
        """, locals = 1)
        bridge(KICK_TOUCH, "askForAddress", """
            check-cast p0, $PLAYER_VIEW
            invoke-virtual { p0 }, $PLAYER_VIEW->getVideoPlayer()$VIDEO_PLAYER
            move-result-object v0
            if-eqz v0, :none
            const-string v1, "$RELOAD_REQUESTED"
            invoke-virtual { v0, v1, p1 }, $VIDEO_PLAYER->emit(Ljava/lang/String;Ljava/lang/Object;)V
            :none
            return-void
        """, locals = 2)

        // The view's player, then its ExoPlayer (Media3 keeps its names): a video's duration, unless it's live; the
        // position; a seek. Media3 reports C.TIME_UNSET for a duration it doesn't know, which KickTouch treats as live.
        bridge(KICK_TOUCH, "reload", """
            check-cast p0, $PLAYER_VIEW
            invoke-virtual { p0 }, $PLAYER_VIEW->getVideoPlayer()$VIDEO_PLAYER
            move-result-object v0
            if-eqz v0, :none
            invoke-virtual { v0 }, $VIDEO_PLAYER->$RELOAD()Z
            move-result v0
            return v0
            :none
            const/4 v0, 0x0
            return v0
        """, locals = 1)
        bridge(KICK_TOUCH, "duration", """
            check-cast p0, $PLAYER_VIEW
            invoke-virtual { p0 }, $PLAYER_VIEW->getVideoPlayer()$VIDEO_PLAYER
            move-result-object v0
            if-eqz v0, :none
            invoke-virtual { v0 }, $VIDEO_PLAYER->getPlayer()$EXO_PLAYER
            move-result-object v0
            invoke-interface { v0 }, $MEDIA3_PLAYER->isCurrentMediaItemLive()Z
            move-result v1
            if-nez v1, :none
            invoke-interface { v0 }, $MEDIA3_PLAYER->getDuration()J
            move-result-wide v0
            invoke-static { v0, v1 }, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
            move-result-object v0
            return-object v0
            :none
            const/4 v0, 0x0
            return-object v0
        """, locals = 2)
        bridge(KICK_TOUCH, "position", """
            check-cast p0, $PLAYER_VIEW
            invoke-virtual { p0 }, $PLAYER_VIEW->getVideoPlayer()$VIDEO_PLAYER
            move-result-object v0
            if-eqz v0, :none
            invoke-virtual { v0 }, $VIDEO_PLAYER->getPlayer()$EXO_PLAYER
            move-result-object v0
            invoke-interface { v0 }, $MEDIA3_PLAYER->getCurrentPosition()J
            move-result-wide v0
            const-wide/16 v2, 0x3e8
            div-long/2addr v0, v2
            long-to-int v0, v0
            return v0
            :none
            const/4 v0, 0x0
            return v0
        """, locals = 4)
        bridge(KICK_TOUCH, "seek", """
            check-cast p0, $PLAYER_VIEW
            invoke-virtual { p0 }, $PLAYER_VIEW->getVideoPlayer()$VIDEO_PLAYER
            move-result-object v0
            if-eqz v0, :none
            invoke-virtual { v0 }, $VIDEO_PLAYER->getPlayer()$EXO_PLAYER
            move-result-object v0
            const-wide v2, 0x408f400000000000L    # 1000.0
            mul-double/2addr v2, p1
            double-to-long v2, v2
            invoke-interface { v0, v2, v3 }, $MEDIA3_PLAYER->seekTo(J)V
            :none
            return-void
        """, locals = 4)

        kickSettings.add(
            SwitchSetting(
                KEY,
                "Refresh stream",
                "Long-press the video to reload a stuck stream; a video picks up where it was.",
                Section.PLAYBACK,
                default = true,
            ),
        )
    }
}
