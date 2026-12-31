/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.volume

import app.morphe.util.names.origString
import app.morphe.util.names.origDescriptor
import app.morphe.util.names.origName
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.util.names.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.enableCapability
import app.morphe.patches.telegram.misc.extension.enableStatus
import app.morphe.patches.telegram.misc.extension.patchLog
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.telegramExtensionPatch
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.settings.settingsPatch
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefByOrNull

internal const val VOLUME_KEYS = "$EXTENSION_PACKAGE/misc/VolumeKeys;"
internal const val LAUNCH_ACTIVITY = "Lorg/telegram/ui/LaunchActivity;"
internal const val DISPATCH_KEY = "$LAUNCH_ACTIVITY->dispatchKeyEvent(Landroid/view/KeyEvent;)Z"
private const val PLAY_MESSAGE = "Lorg/telegram/messenger/MediaController;->playMessage(Lorg/telegram/messenger/MessageObject;)Z"
private const val NO_SOUND_HINT = "Lorg/telegram/messenger/SharedConfig;->setNoSoundHintShowed(Z)V"
private const val ROUND_VIDEO = "Lorg/telegram/messenger/MessageObject;->isRoundVideo()Z"
private const val SWIPE_BACK = "isSwipeBackEnabled(Landroid/view/MotionEvent;)Z"

@Suppress("unused")
val keepVideosMutedPatch = bytecodePatch(
    name = "Keep videos muted on volume keys",
    description = "Makes the volume keys only change the volume in a chat, instead of playing the video on screen with " +
        "sound. Starts off. Turn it on in HushTelegram settings > Playback.",
    default = true,
) {
    category("Playback")
    dependsOn(settingsPatch, telegramExtensionPatch, externalVideoManifestPatch)
    compatibleWith(*AppCompatibilities.telegram())
    execute {
        val site = resolveKeepVideosMuted()
        val turn = resolveFullScreenTurn()
        val upright = resolveVideoUpright(turn)
        val sound = resolveVideoSound()
        val mute = resolveVideoMuteButton(sound)
        val tracks = resolveVideoTracks()
        val seek = resolveVideoSeek()
        val files = resolveVideoFiles()
        requireExternalVideoRuntime()
        val external = resolveExternalVideo()
        val background = resolveBackgroundVideo()
        val downloads = resolveVideoDownloads()
        // Assembled on a copy first, so a refusal leaves the app untouched.
        site.replace(MutableMethod(ImmutableMethod.of(site.dispatch)))
        turn.rehearse()
        upright.rehearse(this)
        sound.rehearse(this)
        if (mute.missing == null) mute.rehearse(this)
        tracks.rehearse(this)
        seek.rehearse(this)
        writeStub(VOLUME_KEYS, "stockChatTakesKey", 1, """
            check-cast p0, ${site.handler.definingClass}
            invoke-virtual {p0}, ${site.handler}
            move-result p0
            return p0
        """)
        site.replace(site.dispatch)
        enableStatus("keepVideosMuted")
        if (turn.missing == null) {
            turn.apply()
            enableCapability("videoEitherLandscape")
        } else {
            patchLog.warning("Keep videos muted on volume keys: ${turn.missing}. The patch goes on without the full screen turning switches.")
        }
        if (turn.missing == null && upright.missing == null) {
            upright.apply(this)
            enableCapability("videoOnlyFromButton")
        } else if (upright.missing != null && turn.missing == null) {
            patchLog.warning("Keep videos muted on volume keys: ${upright.missing}. The patch goes on without the switch that keeps a video upright.")
        }
        if (sound.missing == null) {
            sound.apply(this)
            enableCapability("videoStartsSilent")
        } else {
            patchLog.warning("Keep videos muted on volume keys: ${sound.missing}. The patch goes on without the switch that starts " +
                "videos without sound and the mute button for videos.")
        }
        // Before the track choice's call, which then goes in ahead of it at the same place.
        if (mute.missing == null) {
            mute.apply(this)
            enableCapability("videoMuteButton")
        } else if (sound.missing == null) {
            patchLog.warning("Keep videos muted on volume keys: ${mute.missing}. The patch goes on without the mute button for videos.")
        }
        if (tracks.missing == null) {
            tracks.apply(this)
            enableCapability("videoTracks")
        } else {
            patchLog.warning("Keep videos muted on volume keys: ${tracks.missing}. The patch goes on without the audio and subtitle track choice.")
        }
        if (seek.missing == null) {
            seek.apply(this)
            enableCapability("videoSeek")
        } else {
            patchLog.warning("Keep videos muted on volume keys: ${seek.missing}. The patch goes on without the double tap skip length.")
        }
        if (files.missing == null) {
            writeVideoFilesStubs()
            files.apply()
            enableCapability("videoFiles")
        } else {
            patchLog.warning("Keep videos muted on volume keys: ${files.missing}. The patch goes on without playing video files in Telegram's player.")
        }
        // Only its stubs: the extension hears from Android when Telegram's last screen is gone.
        if (background.missing == null) {
            writeBackgroundVideoStubs(background.site!!)
            enableCapability("backgroundVideo")
        } else {
            patchLog.warning("Keep videos muted on volume keys: ${background.missing}. The patch goes on without pausing videos when you leave Telegram.")
        }
        // Ahead of the external player, which has to go in last.
        if (downloads.missing == null) {
            writeVideoDownloadsStubs(downloads.refs!!)
            downloads.apply()
            enableCapability("stopVideoDownloads")
        } else {
            patchLog.warning("Keep videos muted on volume keys: ${downloads.missing}. The patch goes on without stopping a video's download when you close it.")
        }
        // Last: it goes in at the top of a method the edits above may also reach further down.
        if (external.missing == null) {
            writeExternalVideoStubs(external.refs!!)
            external.apply()
            enableCapability("externalPlayer")
        } else {
            patchLog.warning("Keep videos muted on volume keys: ${external.missing}. The patch goes on without opening videos in another app.")
        }
    }
}

/** LaunchActivity's key dispatch, which offers a volume key to the chat on screen at [indices] through [handler]. */
internal class KeepVideosMutedSite(val dispatch: MutableMethod, val indices: List<Int>, val handler: MethodReference) {
    /** The same register, the chat, goes to the extension instead. */
    fun replace(target: MutableMethod) {
        val hook = "$VOLUME_KEYS->chatTakesKey(Ljava/lang/Object;)Z"
        for (index in indices) {
            val call = target.getInstruction(index)
            val registers = call.namedRegisters()
            target.replaceInstruction(index, if (call.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
                "invoke-static/range {v${registers.first()} .. v${registers.last()}}, $hook"
            } else {
                "invoke-static {${registers.joinToString { "v$it" }}}, $hook"
            })
        }
    }
}

/**
 * On a volume key, LaunchActivity checks whether the screen on top, on a phone and again on a
 * tablet's side, is a chat without a sheet open, casts it, and asks it whether it takes the key.
 * The chat's answer plays the muted video or round video on screen with sound.
 */
internal fun BytecodePatchContext.resolveKeepVideosMuted(): KeepVideosMutedSite {
    requireStatusMethod("keepVideosMuted")
    controlHook(VOLUME_KEYS, "chatTakesKey", listOf("Ljava/lang/Object;"), "Z")
    controlHook(VOLUME_KEYS, "stockChatTakesKey", listOf("Ljava/lang/Object;"), "Z")

    val launch = tgMutableClassDefByOrNull(LAUNCH_ACTIVITY)
    controlShape(launch != null, "LaunchActivity is missing")
    val dispatch = launch!!.methods.filter { it.origString() == DISPATCH_KEY }.controlSingle("key dispatch")
    val body = dispatch.controlBody()
    val chats = body.filter { it.opcode == Opcode.INSTANCE_OF }.map { ((it as ReferenceInstruction).reference as TypeReference).type }.toSet()
    // Each offer: the chat cast, then asked at once, about nothing, for a yes or no.
    val indices = body.indices.filter { i ->
        val call = (body[i] as? ReferenceInstruction)?.reference as? MethodReference
        i > 0 && body[i].opcode == Opcode.INVOKE_VIRTUAL && call != null && call.origDefiningClass in chats && call.parameterTypes.isEmpty() &&
            call.origReturnType == "Z" && body[i - 1].opcode == Opcode.CHECK_CAST &&
            ((body[i - 1] as ReferenceInstruction).reference as TypeReference).origType == call.origDefiningClass &&
            body[i - 1].namedRegisters() == body[i].namedRegisters()
    }
    controlShape(indices.isNotEmpty(), "the key dispatch no longer offers a volume key to the chat")
    controlShape(indices.all { body.getOrNull(it + 1)?.opcode == Opcode.MOVE_RESULT }, "the key dispatch no longer reads the chat's answer")
    val handler = indices.map { (body[it] as ReferenceInstruction).reference as MethodReference }.distinctBy { it.toString() }
        .controlSingle("chat's volume key answer")

    val chat = tgMutableClassDefByOrNull(handler.definingClass)
    controlShape(chat != null && AccessFlags.PUBLIC.isSet(chat.accessFlags) &&
        chat.methods.any { "${it.origName}${it.origDescriptor}" == SWIPE_BACK },
        "${handler.definingClass} isn't a public screen")
    val answer = chat!!.methods.singleOrNull { it.toString() == handler.toString() }
    controlShape(answer != null && AccessFlags.PUBLIC.isSet(answer.accessFlags) && !AccessFlags.STATIC.isSet(answer.accessFlags),
        "the chat's volume key answer isn't public")
    val refs = answer!!.controlBody().mapNotNull { it.controlRef() }.toSet()
    controlShape(PLAY_MESSAGE in refs && NO_SOUND_HINT in refs && ROUND_VIDEO in refs,
        "the chat's volume key answer no longer plays a video with sound")
    return KeepVideosMutedSite(dispatch, indices, handler)
}
