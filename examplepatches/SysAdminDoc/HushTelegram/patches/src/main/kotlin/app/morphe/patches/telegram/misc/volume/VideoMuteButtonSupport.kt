/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.volume

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.requireReachable
import app.morphe.util.ControlFlow
import app.morphe.util.names.addInstructions
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val VIDEO_MUTE_BUTTON = "$EXTENSION_PACKAGE/misc/VideoMuteButton;"
internal const val MUTE_BUTTON_HOOK = "$VIDEO_MUTE_BUTTON->viewer(Ljava/lang/Object;)V"
private const val MUTE_OBJECT = "Ljava/lang/Object;"

/**
 * Where the mute button goes in: a call in the viewer's [signature] at [index] handing over the
 * viewer in [viewer], and the stubs reading the speed and quality button from [settings] and the
 * player from [player]. [missing] is why this build can't have it.
 */
internal class MuteButtonPlan(
    val signature: String?,
    val index: Int,
    val viewer: Int,
    val settings: FieldReference?,
    val player: FieldReference?,
    val missing: String?,
) {
    fun method(context: BytecodePatchContext) = context.tgMutableClassDefBy(PHOTO_VIEWER).methods.single { it.toString() == signature }

    private fun insert(method: MutableMethod) {
        val stock = method.implementation!!.instructions.count { it.opcode != Opcode.NOP }
        method.addInstructions(index, "invoke-static/range {v$viewer .. v$viewer}, $MUTE_BUTTON_HOOK")
        if (method.implementation!!.instructions.count { it.opcode != Opcode.NOP } - stock != 1) {
            throw PatchException("the mute button call in $signature didn't compile whole")
        }
    }

    /** The same call on a copy, so a smali problem refuses before the app is touched. */
    fun rehearse(context: BytecodePatchContext) = insert(MutableMethod(ImmutableMethod.of(method(context))))

    /** The stubs first, then the call. */
    fun apply(context: BytecodePatchContext) {
        writeMuteButtonStubs(context, settings!!, player!!)
        insert(method(context))
    }

    companion object {
        fun missing(why: String) = MuteButtonPlan(null, -1, -1, null, null, why)
    }
}

/**
 * The viewer's speed and quality button sits in its top bar, and its menu is where the viewer
 * adds Loop video, kept on the viewer by id 22. The mute button goes in beside it right after
 * that, from the same place the track choice's rows go in. Muting goes through the player's own
 * mute, which the silent start's hooks reach, so a build without those can't have the button:
 * Telegram tells its player whether to be muted again when a video buffers or shows its first
 * frame, and only those hooks keep the button's mute through that.
 */
internal fun BytecodePatchContext.resolveVideoMuteButton(sound: SoundHooks): MuteButtonPlan {
    controlHook(VIDEO_MUTE_BUTTON, "viewer", listOf(MUTE_OBJECT), "V")
    controlHook(VIDEO_MUTE_BUTTON, "settingsItem", listOf(MUTE_OBJECT), MUTE_OBJECT)
    controlHook(VIDEO_MUTE_BUTTON, "player", listOf(MUTE_OBJECT), MUTE_OBJECT)
    requireStatusMethod("videoMuteButton")
    if (sound.missing != null) return MuteButtonPlan.missing("the video viewer's mute can't be reached")
    val player = sound.key?.player ?: return MuteButtonPlan.missing("the video viewer's player can't be read")

    val viewer = tgClassDefByOrNull(PHOTO_VIEWER) ?: return MuteButtonPlan.missing("the video viewer is missing")
    val loops = viewer.methods.mapNotNull { m -> loopRow(m)?.let { m to it } }
    if (loops.size != 1) {
        return MuteButtonPlan.missing("the video viewer no longer adds Loop video to its speed and quality button in one place (${loops.size})")
    }
    val (build, loop) = loops.single()
    val flow = try {
        ControlFlow.of(build)
    } catch (failed: IllegalArgumentException) {
        return MuteButtonPlan.missing("the video viewer's top bar can't be read (${failed.message})")
    }
    if (flow.normal.withIndex().any { (index, next) -> loop.at in next && index != loop.at - 1 } || flow.exceptional.any { loop.at in it }) {
        return MuteButtonPlan.missing("something jumps into the video viewer's Loop video row")
    }
    try {
        requireReachable(loop.menu.toString(), false)
        requireReachable(player.toString(), false)
    } catch (unreachable: PatchException) {
        return MuteButtonPlan.missing("the video viewer's speed and quality button can't be reached from the extension")
    }
    // A stub Android would refuse takes the whole extension class down with it, so it leaves the button out.
    try {
        writeMuteButtonStubs(this, loop.menu, player, install = false)
    } catch (refused: PatchException) {
        return MuteButtonPlan.missing("the mute button's calls into the viewer wouldn't load (${refused.message})")
    }
    return MuteButtonPlan(build.toString(), loop.at, loop.viewer, loop.menu, player, null)
}

private fun writeMuteButtonStubs(context: BytecodePatchContext, settings: FieldReference, player: FieldReference, install: Boolean = true) {
    context.writeStub(VIDEO_MUTE_BUTTON, "settingsItem", 2, """
        check-cast p0, ${settings.definingClass}
        iget-object v0, p0, ${settings.definingClass}->${settings.name}:${settings.type}
        return-object v0
    """, install)
    context.writeStub(VIDEO_MUTE_BUTTON, "player", 2, """
        check-cast p0, ${player.definingClass}
        iget-object v0, p0, ${player.definingClass}->${player.name}:${player.type}
        return-object v0
    """, install)
}
