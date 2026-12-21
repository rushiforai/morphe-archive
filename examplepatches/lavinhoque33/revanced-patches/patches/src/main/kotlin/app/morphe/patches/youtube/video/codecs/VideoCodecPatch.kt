/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.patches.youtube.video.codecs

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.shared.CurrentAudioVideoFormatToStringFingerprint
import app.morphe.patches.shared.FormatStreamModelToStringFingerprint
import app.morphe.patches.youtube.general.downloads.videoFlyoutMenuHookPatch
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.dismiss.dismissPlayerHookPatch
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.patch.PatchList.VIDEO_CODEC
import app.morphe.patches.youtube.utils.playservice.versionCheckPatch
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.patches.youtube.video.format.hookAdaptiveFormat
import app.morphe.patches.youtube.video.format.videoFormatPatch
import app.morphe.patches.youtube.video.videoid.videoIdPatch
import app.morphe.util.ResourceGroup
import app.morphe.util.Utils.printWarn
import app.morphe.util.copyResources
import app.morphe.util.findMethodFromToString
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val EXTENSION_CLASS = "Lapp/morphe/extension/youtube/patches/videocodec/VideoCodecPatch;"
private const val EXTENSION_PLAYING_FORMAT_INTERFACE =
    $$"Lapp/morphe/extension/youtube/patches/videocodec/VideoCodecPatch$PlayingFormat;"

private val videoCodecResourcePatch = resourcePatch {
    dependsOn(settingsPatch)

    execute {
        copyResources(
            "youtube/videocodec",
            ResourceGroup("drawable", "morphe_ic_video_codec.xml"),
        )
    }
}

@Suppress("unused")
val videoCodecPatch = bytecodePatch(
    VIDEO_CODEC.title,
    VIDEO_CODEC.summary,
) {
    dependsOn(
        videoCodecResourcePatch,
        sharedExtensionPatch,
        settingsPatch,
        versionCheckPatch,
        videoIdPatch,
        // Removes the streams of the codecs that were not chosen.
        videoFormatPatch,
        // The menu item is added to the player menu.
        videoFlyoutMenuHookPatch,
        // Reloads the video when the codec changes.
        dismissPlayerHookPatch,
    )

    compatibleWith(COMPATIBILITY_YOUTUBE)

    execute {
        hookAdaptiveFormat("$EXTENSION_CLASS->filterFormats")

        if (!hookPlayingVideoFormat()) {
            printWarn("Video codec menu: the video format that plays was not found. The menu cannot mark it.")
        }

        setExtensionIsPatchIncluded(EXTENSION_CLASS)

        addPreference(
            arrayOf(
                "PREFERENCE_SCREEN: VIDEO",
                "PREFERENCE_SCREEN: PLAYER",
                "PREFERENCE_SCREENS: FLYOUT_MENU",
                "SETTINGS: VIDEO_CODEC_FLYOUT_BUTTON",
            ),
            VIDEO_CODEC,
        )
    }
}

/**
 * The player publishes the formats it plays in an event, which is where the codec that plays is read.
 * Without it the menu still switches codecs, but it cannot mark the one that plays.
 *
 * @return If the video format that plays is passed to the extension.
 */
context(_: BytecodePatchContext)
private fun hookPlayingVideoFormat(): Boolean {
    if (CurrentAudioVideoFormatToStringFingerprint.matchOrNull() == null) return false

    // The first field the event prints is the video format.
    val videoFormatField = CurrentAudioVideoFormatToStringFingerprint.method.implementation!!.instructions
        .firstOrNull { it.opcode == Opcode.IGET_OBJECT }
        ?.getReference<FieldReference>() ?: return false

    val formatClass = FormatStreamModelToStringFingerprint.classDef
    if (videoFormatField.type != formatClass.type) return false

    val itagMethod = FormatStreamModelToStringFingerprint.originalMethod.findMethodFromToString("itag")
    if (itagMethod.returnType != "I" || itagMethod.parameterTypes.isNotEmpty()) return false

    val eventClass = CurrentAudioVideoFormatToStringFingerprint.classDef
    val writes = eventClass.methods.filter { it.name == "<init>" }.flatMap { constructor ->
        constructor.implementation!!.instructions.withIndex()
            .filter { (_, instruction) ->
                instruction.opcode == Opcode.IPUT_OBJECT &&
                    instruction.getReference<FieldReference>() == videoFormatField
            }
            .map { (index, instruction) ->
                Triple(constructor, index, (instruction as TwoRegisterInstruction).registerA)
            }
    }
    if (writes.isEmpty()) return false

    formatClass.interfaces.add(EXTENSION_PLAYING_FORMAT_INTERFACE)
    formatClass.methods.add(
        ImmutableMethod(
            formatClass.type,
            "patch_getPlayingItag",
            listOf(),
            "I",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            null,
            null,
            MutableMethodImplementation(3),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    invoke-virtual { p0 }, ${itagMethod.definingClass}->${itagMethod.name}()I
                    move-result v0
                    return v0
                """,
            )
        },
    )

    // Later writes first, as each one adds an instruction.
    writes.sortedByDescending { it.second }.forEach { (constructor, index, register) ->
        (constructor as MutableMethod).addInstruction(
            index + 1,
            "invoke-static/range { v$register .. v$register }, " +
                "$EXTENSION_CLASS->onPlayingVideoFormat(Ljava/lang/Object;)V",
        )
    }

    return true
}
