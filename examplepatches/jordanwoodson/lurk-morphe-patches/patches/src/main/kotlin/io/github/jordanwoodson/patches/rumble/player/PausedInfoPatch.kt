package io.github.jordanwoodson.patches.rumble.player

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.jordanwoodson.patches.rumble.settings.rumbleSettings
import io.github.jordanwoodson.patches.rumble.settings.settingsPatch
import io.github.jordanwoodson.patches.rumble.shared.Constants.COMPATIBILITY_RUMBLE
import io.github.jordanwoodson.patches.rumble.shared.toStringGetter
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.shared.bridge
import io.github.jordanwoodson.patches.shared.compose.constStrings
import io.github.jordanwoodson.patches.shared.compose.parameters
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting

private const val KEY = "remote_paused_info"
private const val PAUSED_INFO = "Lio/github/jordanwoodson/extension/shared/rumble/RumblePausedInfo;"
private const val EXO_PLAYER = "Landroidx/media3/exoplayer/ExoPlayer;"

/**
 * Video info while paused (issue #113): gives RumblePausedInfo's stubs their bodies and registers the switch under
 * Remote control's. It builds on what the Remote control patch matched: the player, its "is playing", its seek
 * forward, the Media3 player view and that view's player getter. It is a patch of its own so that a Rumble version
 * where its lookups fail still gets Remote control.
 *
 * - The video: the one type among the player's fields whose toString() starts with "RumbleVideo(videoId=", read
 *   through the player's plain public getter of it; its title and channel name through the getters of the fields
 *   that toString() prints after ", title=" and ", channelName=".
 * - Position and duration: seek forward is `position + step`, capped at the duration, so it calls exactly two
 *   `()J` methods of the Media3 player, the position first.
 */
@Suppress("unused")
val pausedInfoPatch = bytecodePatch(
    name = "Video info while paused",
    description = "While a TV remote has the video paused (Remote control), shows the video's title, channel, " +
        "position and length with a progress line over the bottom of the video, until it plays again. Rumble's " +
        "own controls only come up after a touch. Starts off. Turn it on in Lurk settings > Playback.",
) {
    compatibleWith(COMPATIBILITY_RUMBLE)
    dependsOn(settingsPatch, remoteControlPatch)

    execute {
        fun fail(what: String): Nothing = throw PatchException("Rumble: $what")
        val remote = remoteControlMatch ?: fail("Video info while paused needs Remote control's matches")
        val player = classDefBy(remote.player)
        val isPlaying = remote.isPlaying
        val seekForward = remote.seekForward
        val playerView = remote.playerView
        val media3Player = remote.media3Player

        val videos = player.fields.map { it.type }.distinct().filter { type ->
            classDefByOrNull(type)?.methods?.any {
                it.name == "toString" && it.parameterTypes.isEmpty() && "RumbleVideo(videoId=" in it.constStrings()
            } == true
        }
        val video = videos.singleOrNull() ?: fail("expected one video type among the player's fields, found ${videos.size}")
        val videoGetters = player.methods.filter { method ->
            val code = method.implementation?.instructions?.toList() ?: return@filter false
            AccessFlags.PUBLIC.isSet(method.accessFlags) && !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.parameterTypes.isEmpty() && method.returnType == video &&
                code.map { it.opcode } == listOf(Opcode.IGET_OBJECT, Opcode.RETURN_OBJECT)
        }
        val videoGetter = videoGetters.singleOrNull()
            ?: fail("expected one plain getter of the player's video, found ${videoGetters.size}")
        val videoClass = classDefBy(video)
        val title = videoClass.toStringGetter(", title=")
        val channel = videoClass.toStringGetter(", channelName=")
        if (!title.endsWith(")Ljava/lang/String;") || !channel.endsWith(")Ljava/lang/String;")) {
            fail("the video's title or channel name is no longer a String")
        }

        val forward = player.methods.singleOrNull {
            it.name == seekForward.name && it.parameters() == listOf("I") && it.returnType == "V"
        } ?: fail("the player's seek forward isn't its own method")
        val times = forward.implementation!!.instructions
            .filter { it.opcode == Opcode.INVOKE_INTERFACE || it.opcode == Opcode.INVOKE_INTERFACE_RANGE }
            .map { (it as ReferenceInstruction).reference as MethodReference }
            .filter {
                it.returnType == "J" && it.parameterTypes.isEmpty() && (it.definingClass == EXO_PLAYER || it.definingClass == media3Player)
            }
        val distinct = times.map { "${it.definingClass}->${it.name}()J" }.distinct()
        // position() + step, then duration() for the cap (read again when the cap applies).
        if (distinct.size != 2 || times.size < 2 || distinct.indexOf("${times[1].definingClass}->${times[1].name}()J") != 1) {
            fail("seek forward no longer reads the position, then the duration (${distinct.joinToString()})")
        }
        val (position, duration) = distinct

        bridge(
            PAUSED_INFO,
            "video",
            """
                check-cast p0, ${player.type}
                invoke-virtual { p0 }, ${player.type}->${videoGetter.name}()$video
                move-result-object p0
                return-object p0
            """,
        )
        mapOf("title" to title, "channel" to channel).forEach { (stub, getter) ->
            bridge(PAUSED_INFO, stub, "check-cast p0, $video\ninvoke-virtual { p0 }, $getter\nmove-result-object p0\nreturn-object p0")
        }
        bridge(PAUSED_INFO, "playing", "check-cast p0, ${player.type}\ninvoke-virtual { p0 }, $isPlaying\nmove-result v0\nreturn v0", locals = 1)
        bridge(
            PAUSED_INFO,
            "media",
            """
                instance-of v0, p0, $playerView
                if-eqz v0, :none
                check-cast p0, $playerView
                invoke-virtual { p0 }, $playerView->${remote.viewPlayer}()$media3Player
                move-result-object v0
                return-object v0
                :none
                const/4 v0, 0x0
                return-object v0
            """,
            locals = 1,
        )
        // The view's player is one of the player's ExoPlayers (Remote control checked), but only as far as the
        // extension knows: anything else answers null instead of failing the cast.
        mapOf("position" to position, "duration" to duration).forEach { (stub, method) ->
            val owner = method.substringBefore("->")
            bridge(
                PAUSED_INFO,
                stub,
                """
                    instance-of v0, p0, $owner
                    if-eqz v0, :none
                    check-cast p0, $owner
                    invoke-interface { p0 }, $method
                    move-result-wide v0
                    invoke-static { v0, v1 }, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
                    move-result-object v0
                    return-object v0
                    :none
                    const/4 v0, 0x0
                    return-object v0
                """,
                locals = 2,
            )
        }

        Locators.record("rumble.remote_paused_info.video", video)
        Locators.record("rumble.remote_paused_info.video_getter", "${player.type}->${videoGetter.name}()$video")
        Locators.record("rumble.remote_paused_info.title", title)
        Locators.record("rumble.remote_paused_info.channel", channel)
        Locators.record("rumble.remote_paused_info.position", position)
        Locators.record("rumble.remote_paused_info.duration", duration)

        rumbleSettings.add(
            SwitchSetting(
                KEY,
                "Video info while paused",
                "While the remote has the video paused, its title, channel, position and length show over it.",
                Section.PLAYBACK,
                default = false,
                parent = remote.settingKey,
            ),
        )
    }
}
