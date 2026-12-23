/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.volume

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlMembers
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.localcontrols.requireReachable
import app.morphe.util.call
import app.morphe.util.names.origDescriptor
import app.morphe.util.names.origName
import app.morphe.util.names.tgClassDefByOrNull
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

internal const val BACKGROUND_VIDEO = "$EXTENSION_PACKAGE/misc/BackgroundVideo;"
private const val BACKGROUND_OBJECT = "Ljava/lang/Object;"
private const val BACKGROUND_MESSAGE = "Lorg/telegram/messenger/MessageObject;"
internal const val SOUND_PLAYER = "Lorg/telegram/messenger/MediaController;"
private const val SOUND_PLAYER_NOW = "$SOUND_PLAYER->getInstance()$SOUND_PLAYER"
private const val SOUND_PAUSE = "pauseMessage(${BACKGROUND_MESSAGE}Z)Z"

/**
 * The player's note to carry on after a call, [resume], and how Telegram asks whether it plays on a
 * TV: the caster's getter [caster] and its answer [casting].
 */
internal class BackgroundVideoSite(val resume: String, val caster: String, val casting: String)

/** What the stubs name in this build, or [missing], why videos can't be paused when Telegram is left. */
internal class BackgroundVideoPlan(val site: BackgroundVideoSite?, val missing: String?)

/** A runtime without the hooks refuses the whole patch before any edit. A changed player only leaves this part out. */
internal fun BytecodePatchContext.resolveBackgroundVideo(): BackgroundVideoPlan {
    requireStatusMethod("backgroundVideo")
    controlHook(BACKGROUND_VIDEO, "playing", emptyList(), BACKGROUND_OBJECT)
    for (name in listOf("video", "pause")) controlHook(BACKGROUND_VIDEO, name, listOf(BACKGROUND_OBJECT), "Z")
    for (name in listOf("casting", "paused")) controlHook(BACKGROUND_VIDEO, name, emptyList(), "Z")
    controlHook(BACKGROUND_VIDEO, "forgetFocus", emptyList(), "V")
    return try {
        BackgroundVideoPlan(backgroundVideoSite().also { writeBackgroundVideoStubs(it, install = false) }, null)
    } catch (unfit: PatchException) {
        BackgroundVideoPlan(null, unfit.message)
    }
}

/**
 * The player keeps the note where its sound focus listener both reads and writes it, and its pause
 * asks the caster whether it plays before it tells it what the message is.
 */
private fun BytecodePatchContext.backgroundVideoSite(): BackgroundVideoSite {
    controlMembers(SOUND_PLAYER, "static getInstance()$SOUND_PLAYER", "playingMessageObject:$BACKGROUND_MESSAGE", "isMessagePaused()Z", SOUND_PAUSE)
    controlMembers(BACKGROUND_MESSAGE, "isRoundVideo()Z", "isVideo()Z")

    val player = tgClassDefByOrNull(SOUND_PLAYER)!!
    val focus = player.methods.filter { "${it.origName}${it.origDescriptor}" == "onAudioFocusChange(I)V" }.controlSingle("the player's sound focus listener")
    val posted = focus.controlBody().filter { it.opcode == Opcode.NEW_INSTANCE }.map { ((it as ReferenceInstruction).reference as TypeReference).type }
        .controlSingle("what the player's sound focus listener posts")
    val change = tgClassDefByOrNull(posted)?.methods?.singleOrNull { it.origName == "run" && it.parameterTypes.isEmpty() }
    controlShape(change != null, "what the player's sound focus listener posts can't run")
    val flags = change!!.controlBody().filter { it.controlField()?.let { f -> f.definingClass == player.type && f.type == "Z" } == true }
    val read = flags.filter { it.opcode == Opcode.IGET_BOOLEAN }.map { it.controlField().toString() }.toSet()
    val resume = flags.filter { it.opcode == Opcode.IPUT_BOOLEAN }.map { it.controlField().toString() }.distinct().filter { it in read }
        .controlSingle("the player's note to carry on after a call")
    requireReachable(resume, false)

    val pause = player.methods.single { "${it.origName}${it.origDescriptor}" == SOUND_PAUSE }.controlBody()
    val asked = pause.indices.filter { i ->
        val caster = pause.getOrNull(i - 2)?.takeIf { it.opcode == Opcode.INVOKE_STATIC }?.call()
        val answer = pause[i].takeIf { it.opcode == Opcode.INVOKE_VIRTUAL }?.call()
        caster != null && answer != null && caster.parameterTypes.isEmpty() && caster.returnType == caster.definingClass &&
            answer.definingClass == caster.definingClass && answer.parameterTypes.isEmpty() && answer.returnType == "Z"
    }.controlSingle("the player's question whether it plays on a TV")
    val site = BackgroundVideoSite(resume, pause[asked - 2].controlRef()!!, pause[asked].controlRef()!!)
    requireReachable(site.caster, true)
    requireReachable(site.casting, false)
    return site
}

/** The stubs' bodies, from the members [site] names. */
internal fun BytecodePatchContext.writeBackgroundVideoStubs(site: BackgroundVideoSite, install: Boolean = true) {
    fun stub(name: String, registers: Int, smali: String) = writeStub(BACKGROUND_VIDEO, name, registers, smali, install)
    stub("playing", 1, """
        invoke-static {}, $SOUND_PLAYER_NOW
        move-result-object v0
        iget-object v0, v0, $SOUND_PLAYER->playingMessageObject:$BACKGROUND_MESSAGE
        return-object v0
    """)
    stub("video", 2, """
        check-cast p0, $BACKGROUND_MESSAGE
        invoke-virtual {p0}, $BACKGROUND_MESSAGE->isRoundVideo()Z
        move-result v0
        if-nez v0, :hush_yes
        invoke-virtual {p0}, $BACKGROUND_MESSAGE->isVideo()Z
        move-result v0
        :hush_yes
        return v0
    """)
    stub("casting", 1, """
        invoke-static {}, ${site.caster}
        move-result-object v0
        invoke-virtual {v0}, ${site.casting}
        move-result v0
        return v0
    """)
    stub("forgetFocus", 2, """
        invoke-static {}, $SOUND_PLAYER_NOW
        move-result-object v0
        const/4 v1, 0x0
        iput-boolean v1, v0, ${site.resume}
        return-void
    """)
    stub("paused", 1, """
        invoke-static {}, $SOUND_PLAYER_NOW
        move-result-object v0
        invoke-virtual {v0}, $SOUND_PLAYER->isMessagePaused()Z
        move-result v0
        return v0
    """)
    stub("pause", 3, """
        invoke-static {}, $SOUND_PLAYER_NOW
        move-result-object v0
        check-cast p0, $BACKGROUND_MESSAGE
        const/4 v1, 0x0
        invoke-virtual {v0, p0, v1}, $SOUND_PLAYER->$SOUND_PAUSE
        move-result v0
        return v0
    """)
}
