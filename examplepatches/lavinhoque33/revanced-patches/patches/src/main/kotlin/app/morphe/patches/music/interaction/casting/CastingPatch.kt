/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/4891
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04
 */

@file:Suppress("CONTEXT_RECEIVERS_DEPRECATED")

package app.morphe.patches.music.interaction.casting

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.music.interaction.audioducking.AudioFocusChangeFingerprint
import app.morphe.patches.music.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import app.morphe.patches.music.utils.extension.sharedExtensionPatch
import app.morphe.patches.music.utils.patch.PatchList.CASTING
import app.morphe.patches.music.utils.playservice.is_8_12_or_greater
import app.morphe.patches.music.utils.playservice.versionCheckPatch
import app.morphe.patches.music.utils.settings.settingsPatch
import app.morphe.util.Utils.printWarn
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.matchAllMethodIndicesForEach
import app.morphe.util.numberOfParameterRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val EXTENSION_CLASS = "Lapp/morphe/extension/music/patches/casting/CastingPatch;"
private const val LOCAL_NETWORK_PERMISSION = "android.permission.ACCESS_LOCAL_NETWORK"

private const val AVAILABLE = "$EXTENSION_CLASS->isCastButtonAvailable(Z)Z"
private const val CLICK = "$EXTENSION_CLASS->onCastButtonClick(Landroid/view/View;)Z"
private const val VOLUME = "$EXTENSION_CLASS->setVolume(Landroid/media/AudioTrack;F)I"
private const val WRITE = "$EXTENSION_CLASS->writeAudio(Landroid/media/AudioTrack;Ljava/nio/ByteBuffer;II)I"
private const val FOCUS = "$EXTENSION_CLASS->deferAudioFocusChange" +
    "(Landroid/media/AudioManager\$OnAudioFocusChangeListener;I)Z"
private const val METADATA = "$EXTENSION_CLASS->onSetMetadata" +
    "(Landroid/media/session/MediaSession;Landroid/media/MediaMetadata;)V"
private const val PLAYBACK_STATE = "$EXTENSION_CLASS->onSetPlaybackState(Landroid/media/session/PlaybackState;)V"
private const val PLAYBACK_TO_REMOTE = "$EXTENSION_CLASS->setPlaybackToRemote" +
    "(Landroid/media/session/MediaSession;Landroid/media/VolumeProvider;)V"
private const val PLAYBACK_TO_LOCAL = "$EXTENSION_CLASS->setPlaybackToLocal" +
    "(Landroid/media/session/MediaSession;Landroid/media/AudioAttributes;)V"

private val castingResources = resourcePatch {
    dependsOn(versionCheckPatch)

    execute {
        if (!is_8_12_or_greater) return@execute

        document("AndroidManifest.xml").use { manifest ->
            val permissions = manifest.getElementsByTagName("uses-permission")
            val alreadyDeclared = (0 until permissions.length).any {
                (permissions.item(it) as Element).getAttribute("android:name") == LOCAL_NETWORK_PERMISSION
            }
            if (!alreadyDeclared) {
                manifest.documentElement.appendChild(manifest.createElement("uses-permission").apply {
                    setAttribute("android:name", LOCAL_NETWORK_PERMISSION)
                })
            }
        }
    }
}

@Suppress("unused")
val castingPatch = bytecodePatch(CASTING.title, CASTING.summary) {
    dependsOn(sharedExtensionPatch, settingsPatch, versionCheckPatch, castingResources)

    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    execute {
        if (!is_8_12_or_greater) {
            return@execute printWarn("Casting requires YouTube Music 8.12 or newer. Skipping the older audio sink.")
        }

        val hooks = runCatching { prepareCastingHooks() }.getOrElse {
            return@execute printWarn("Casting: incompatible Music playback or Cast routing. Skipping: ${it.message}")
        }

        hooks.forEach { it() }
        addCastingSettings()
    }
}

/** Resolve every native site before installing any hook, including the paired sink write and volume calls. */
private fun BytecodePatchContext.prepareCastingHooks(): List<() -> Unit> {
    val availability = MediaRouteButtonControllerUpdateFingerprint.match()
    val click = MdxMediaRouteButtonPerformClickFingerprint.match().method
    // Other patches insert into these same methods. Resolve current instructions rather than cached offsets.
    AudioFocusChangeFingerprint.clearMatch()
    val focus = AudioFocusChangeFingerprint.match().method
    val write = AudioSinkWriteFingerprint.match()
    val volume = AudioSinkSetVolumeFingerprint.match(write.classDef)
    val metadata = CastingMetadataFingerprint.match()
    val playbackState = CastingPlaybackStateFingerprint.match()

    val availableRegister = availability.instructionMatches[1].getInstruction<OneRegisterInstruction>().registerA
    val availabilityIndex = availability.instructionMatches[2].index
    val availabilityHook = {
        // Branches assigning availability without querying MediaRouter also enter at this instruction.
        availability.method.addInstructionsAtControlFlowLabel(
            availabilityIndex,
            "invoke-static/range { v$availableRegister .. v$availableRegister }, $AVAILABLE\n" +
                "move-result v$availableRegister",
        )
    }

    val clickHook = click.prepareEntryHook("p0 .. p0", CLICK, "return v0")
    val focusHook = focus.prepareEntryHook("p0 .. p1", FOCUS, "return-void")
    val writeHook = write.method.prepareCallHook(write.instructionMatches.first().index, WRITE, 4, replace = true)
    val volumeHook = volume.method.prepareCallHook(volume.instructionMatches.first().index, VOLUME, 2, replace = true)
    val metadataHook = metadata.method.prepareCallHook(metadata.instructionMatches.first().index, METADATA, 2)
    val stateHook = playbackState.method.prepareCallHook(
        playbackState.instructionMatches.first().index, PLAYBACK_STATE, 2, skipReceiver = true,
    )

    return buildList {
        // Prepare replacements first so later insertions cannot shift a native setter's captured index.
        NativePlaybackToRemoteFingerprint.matchAllMethodIndicesForEach(requireMatches = false) { index ->
            add(prepareCallHook(index, PLAYBACK_TO_REMOTE, 2, replace = true))
        }
        NativePlaybackToLocalFingerprint.matchAllMethodIndicesForEach(requireMatches = false) { index ->
            add(prepareCallHook(index, PLAYBACK_TO_LOCAL, 2, replace = true))
        }

        add(availabilityHook)
        add(clickHook)
        add(volumeHook)
        add(writeHook)
        add(focusHook)
        add(metadataHook)
        add(stateHook)
    }
}

private fun MutableMethod.prepareEntryHook(registers: String, hook: String, handledReturn: String): () -> Unit {
    check(!AccessFlags.STATIC.isSet(accessFlags) && implementation!!.registerCount > numberOfParameterRegisters) {
        "$name has no local register for the Casting decision"
    }
    val original = getInstruction(0)
    val smali = """
        invoke-static/range { $registers }, $hook
        move-result v0
        if-eqz v0, :original
        $handledReturn
    """

    // A rejected click continues through the actual native implementation, including the existing GmsCore fixes.
    return { addInstructionsWithLabels(0, smali, ExternalLabel("original", original)) }
}

private fun MutableMethod.prepareCallHook(
    index: Int,
    target: String,
    registerCount: Int,
    replace: Boolean = false,
    skipReceiver: Boolean = false,
): () -> Unit {
    val call = getInstruction(index)
    val registers = call.callRegisters(registerCount)
    val arguments = if (skipReceiver) registers.drop(1) else registers
    val invoke = if (call.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
        "invoke-static/range { v${arguments.first()} .. v${arguments.last()} }, $target"
    } else {
        "invoke-static { ${arguments.joinToString { "v$it" }} }, $target"
    }

    return if (replace) {
        { replaceInstruction(index, invoke) }
    } else {
        { addInstructionsAtControlFlowLabel(index, invoke) }
    }
}

private fun Instruction.callRegisters(expectedCount: Int): List<Int> {
    check(opcode == Opcode.INVOKE_VIRTUAL || opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
        "Unexpected native invoke for ${getReference<MethodReference>()}: $opcode"
    }
    return when (this) {
        is FiveRegisterInstruction -> {
            check(registerCount == expectedCount)
            listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
        }
        is RegisterRangeInstruction -> {
            check(registerCount == expectedCount)
            (startRegister until startRegister + registerCount).toList()
        }
        else -> error("Unsupported native invoke registers")
    }
}
