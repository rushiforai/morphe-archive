/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.voice

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.findFreeRegister
import app.morphe.util.getFreeRegisterProvider
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.origString
import app.morphe.util.names.origType
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val PROFILE_MUSIC = "$EXTENSION_PACKAGE/misc/ProfileMusic;"
internal const val PROFILE_MUSIC_KEEP = "$PROFILE_MUSIC->keepPlaying(Ljava/lang/Object;I)Z"
internal const val PM_PROFILE = "Lorg/telegram/ui/ProfileActivity;"
internal const val PM_SAVED_MUSIC = "Lorg/telegram/tgnet/TLRPC\$UserFull;->saved_music:Lorg/telegram/tgnet/TLRPC\$Document;"
internal const val PM_PLAYER = "$MEDIA_CONTROLLER->getInstance()$MEDIA_CONTROLLER"
internal const val PM_CLEANUP = "$MEDIA_CONTROLLER->cleanup()V"
private const val PM_MESSAGE = "Lorg/telegram/messenger/MessageObject;"
private val PM_INVOKES = setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE, Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE)

/**
 * The hook in the music tap of a profile, [method], or [missing], why this build can't take it.
 * The tap stops the player and plays the profile's track unless that track is already playing,
 * then opens the player. The hook goes in front of the stop, at [at], and on the runtime's yes
 * jumps to [opens], where the player opens, skipping the stop, the new playlist and the play.
 * [player] and [message] are registers nothing reads before writing from [at] on.
 */
internal class ProfileMusicTap(
    val method: MutableMethod?,
    val at: Int,
    val opens: Int,
    val player: Int,
    val message: Int,
    val missing: String?,
) {
    /** The same edit on a copy, so a smali problem refuses before the app is touched. */
    fun rehearse() = insert(MutableMethod(ImmutableMethod.of(method!!)))

    fun apply() = insert(method!!)

    private fun insert(target: MutableMethod) = target.addInstructionsAtControlFlowLabel(at, """
        invoke-static {}, $PM_PLAYER
        move-result-object v$player
        iget-object v$message, v$player, $PLAYING_MESSAGE
        iget-boolean v$player, v$player, $PLAYER_PAUSED
        invoke-static {v$message, v$player}, $PROFILE_MUSIC_KEEP
        move-result v$player
        if-nez v$player, :hush_keep_playing
    """.trimIndent(), ExternalLabel("hush_keep_playing", target.getInstruction(opens)))

    companion object {
        fun missing(why: String) = ProfileMusicTap(null, -1, -1, -1, -1, why)
    }
}

/**
 * Keep my music playing when I tap a profile's track. ProfileActivity's tap on the music row (one
 * caller, the row's click listener) builds the profile's saved music list, and unless the player
 * is already on that list's first track it calls the player's cleanup, swaps in the profile's
 * playlist and plays the track, then shows the player. The hook asks the runtime first, handing it
 * what the player holds and whether that's paused, and a yes goes straight to showing the player.
 *
 * A build whose tap changed keeps Play voice messages one at a time and gets no switch.
 */
internal fun BytecodePatchContext.resolveProfileMusicTap(): ProfileMusicTap {
    controlHook(PROFILE_MUSIC, "keepPlaying", listOf("Ljava/lang/Object;", "I"), "Z")
    val profile = tgClassDefByOrNull(PM_PROFILE) ?: return ProfileMusicTap.missing("ProfileActivity is missing")
    val controller = tgClassDefByOrNull(MEDIA_CONTROLLER) ?: return ProfileMusicTap.missing("MediaController is missing")
    if (!controller.keeps("playingMessageObject", PM_MESSAGE) || !controller.keeps("isPaused", "Z")) {
        return ProfileMusicTap.missing("the player no longer keeps its message and paused flag")
    }
    val taps = profile.methods.filter { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.isEmpty() && method.returnType == "V" &&
            method.controlBody().let { body ->
                body.any { it.opcode == Opcode.IGET_OBJECT && it.controlRef() == PM_SAVED_MUSIC } &&
                    body.any { it.opcode in PM_INVOKES && it.controlRef() == PLAY_MESSAGE_PLAIN } &&
                    body.any { it.opcode in PM_INVOKES && it.controlRef() == PM_CLEANUP }
            }
    }
    if (taps.size != 1) return ProfileMusicTap.missing("the profile no longer has one music tap (${taps.size})")
    val tap = taps.single()
    val body = tap.controlBody()
    val stops = body.indices.filter { body[it].opcode in PM_INVOKES && body[it].controlRef() == PM_CLEANUP }
    val plays = body.indices.filter { body[it].opcode in PM_INVOKES && body[it].controlRef() == PLAY_MESSAGE_PLAIN }
    if (stops.size != 1 || plays.size != 1 || plays.single() < stops.single()) {
        return ProfileMusicTap.missing("the music tap no longer stops the player before it plays the track")
    }
    val stop = stops.single()
    val play = plays.single()
    // The stop is called on the player just fetched in front of it, which is where the hook goes.
    val at = stop - 2
    if (at < 0 || body[at].opcode != Opcode.INVOKE_STATIC || body[at].controlRef() != PM_PLAYER ||
        body[at + 1].opcode != Opcode.MOVE_RESULT_OBJECT || body[stop].namedRegisters().firstOrNull() != body[at + 1].namedRegisters().single()) {
        return ProfileMusicTap.missing("the music tap no longer fetches the player right before stopping it")
    }
    // Nothing takes the play's answer, and the player opens right after it.
    val opens = play + 1
    if (opens >= body.size || body[opens].opcode in setOf(Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_OBJECT) ||
        (opens until body.size).none { body[it].opcode in PM_INVOKES && body[it].opensDialog() }) {
        return ProfileMusicTap.missing("the music tap no longer opens the player after the play")
    }
    val free = try {
        tap.getFreeRegisterProvider(at, 2).let { listOf(it.getFreeRegister4Bit(), it.getFreeRegister4Bit()) }
    } catch (taken: RuntimeException) {
        return ProfileMusicTap.missing("the music tap has no two registers the hook can borrow")
    }
    // The hook's jump brings them to where the player opens, so nothing there may read them first either.
    val count = tap.implementation!!.registerCount
    if (free.any { register -> !freeAt(tap, opens, register, count) }) {
        return ProfileMusicTap.missing("the registers the hook borrows are read where the player opens")
    }
    val key = tap.origString()
    val found = ProfileMusicTap(tgMutableClassDefBy(PM_PROFILE).methods.single { it.origString() == key },
        at, opens, free[0], free[1], null)
    // A jump that would bring a register to a read that can't take it refuses here, on a copy.
    return try {
        found.rehearse()
        found
    } catch (refused: Exception) {
        ProfileMusicTap.missing("the hook can't skip to the player (${refused.message})")
    }
}

/** Whether [register] is written before anything reads it, on every path on from [index]. */
private fun freeAt(method: com.android.tools.smali.dexlib2.iface.Method, index: Int, register: Int, count: Int) = try {
    method.findFreeRegister(index, (0 until count).filter { it != register }) == register
} catch (taken: IllegalArgumentException) {
    false
}

private fun ClassDef.keeps(name: String, type: String) =
    fields.any { it.origName == name && it.origType == type && !AccessFlags.STATIC.isSet(it.accessFlags) }

/** A screen's showDialog, which takes the player sheet. */
private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.opensDialog(): Boolean {
    val called = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return called.name == "showDialog" && called.parameterTypes.map { it.toString() } == listOf("Landroid/app/Dialog;")
}
