/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-05.
 */

package app.morphe.patches.youtube.utils.loadvideo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.util.MethodUtil

private const val EXTENSION_LOCAL_QUEUE_CLASS =
    "Lapp/morphe/extension/youtube/patches/LocalQueuePatch;"

private const val EXTENSION_SEQUENCER_INTERFACE =
    $$"Lapp/morphe/extension/youtube/patches/LocalQueuePatch$SequencerInterface;"

/**
 * A method of the playback sequencer, the class that decides which video plays and loads it into the player.
 */
internal object PlaybackSequencerFingerprint : Fingerprint(
    strings = listOf("Initializing a PlaybackSequencer in loaderNavigator, but it does not exist")
)

/**
 * Lets the extension start a video in the playback sequencer, which runs without a started activity.
 *
 * The watch request of an intent is played by the main activity only between its start and its stop, so a video
 * opened with an intent never plays while the app is in the background. YouTube itself starts a video there through
 * the sequencer, as when it resumes a video: the sequencer has a method that takes the item to play, which creates
 * a new sequence and loads the item into the player.
 * This adds a method to the sequencer that takes the watch request of an intent, as the extension creates it, and
 * plays the item inside it.
 *
 * @return If the sequencer was found and patched. Without it a video cannot start in the background.
 */
context(context: BytecodePatchContext)
internal fun queuedVideoStartHook(): Boolean {
    val sequencerType = PlaybackSequencerFingerprint.methodOrNull?.definingClass ?: return false
    val requestType = OpenNewVideoIntentParcelableFingerprint.methodOrNull?.definingClass ?: return false

    val sequencer = context.mutableClassDefBy(sequencerType)
    val playItem = sequencer.methods.singleOrNull { it.delegatesToPlayItem() } ?: return false
    val itemType = playItem.parameterTypes.single().toString()

    // The watch request holds the item to play, in its only field of that type.
    val itemField = context.mutableClassDefBy(requestType).fields.singleOrNull {
        it.type == itemType && !AccessFlags.STATIC.isSet(it.accessFlags)
    } ?: return false

    val constructor = sequencer.methods.singleOrNull { MethodUtil.isConstructor(it) } ?: return false

    sequencer.interfaces.add(EXTENSION_SEQUENCER_INTERFACE)

    sequencer.methods.add(
        ImmutableMethod(
            sequencerType,
            "patch_playQueuedVideo",
            listOf(ImmutableMethodParameter("Landroid/os/Parcelable;", null, null)),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            null,
            null,
            MutableMethodImplementation(3),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    check-cast p1, $requestType
                    iget-object v0, p1, $requestType->${itemField.name}:$itemType
                    invoke-virtual { p0, v0 }, $sequencerType->${playItem.name}($itemType)V
                    return-void
                """
            )
        }
    )

    constructor.returnIndexes().forEach { index ->
        constructor.addInstruction(
            index,
            "invoke-static/range { p0 .. p0 }, " +
                    "$EXTENSION_LOCAL_QUEUE_CLASS->setSequencer($EXTENSION_SEQUENCER_INTERFACE)V"
        )
    }

    return true
}

/**
 * The method of the sequencer that plays an item with the default navigation options:
 * `play(item) { play(item, DEFAULT) }`, which is the only method of the class with that body.
 */
private fun Method.delegatesToPlayItem(): Boolean {
    val itemType = parameterTypes.singleOrNull()?.toString() ?: return false
    if (returnType != "V" || !itemType.startsWith("L")) return false

    val instructions = implementation?.instructions?.toList() ?: return false
    if (instructions.size != 3) return false

    val (loadOptions, call, end) = instructions
    val optionsField = (loadOptions as? ReferenceInstruction)?.reference as? FieldReference ?: return false
    val target = (call as? ReferenceInstruction)?.reference as? MethodReference ?: return false

    return loadOptions.opcode == Opcode.SGET_OBJECT &&
            call.opcode == Opcode.INVOKE_VIRTUAL &&
            end.opcode == Opcode.RETURN_VOID &&
            target.definingClass == definingClass &&
            target.returnType == "V" &&
            target.parameterTypes.map { it.toString() } == listOf(itemType, optionsField.type)
}

/**
 * The indexes of the returns, last first, so inserting before one does not shift the next.
 */
private fun MutableMethod.returnIndexes(): List<Int> =
    implementation!!.instructions
        .withIndex()
        .filter { it.value.opcode == Opcode.RETURN_VOID }
        .map { it.index }
        .reversed()
