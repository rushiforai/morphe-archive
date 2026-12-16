/*
 * Copyright (C) 2026 anddea
 *
 * This file is part of the revanced-patches project:
 * https://github.com/anddea/revanced-patches
 *
 * Original author(s):
 * - anddea (https://github.com/anddea)
 * - inotia00 (https://github.com/inotia00)
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 *
 * ------------------------------------------------------------------------
 * GPLv3 Section 7 – Additional Terms & Attribution Requirements
 * ------------------------------------------------------------------------
 *
 * This file contains substantial original work by the author(s) listed above.
 *
 * In accordance with Section 7 of the GNU General Public License v3.0,
 * the following additional terms apply to this file:
 *
 * 1. Source Credit Preservation (Section 7(b)): This specific copyright notice
 *    and the list of original authors above must be preserved in any copy
 *    or derivative work. You may add your own copyright notice below it,
 *    but you may not remove the original one.
 *
 * 2. Origin & Modification Marking (Section 7(c)): Modified versions must be
 *    clearly marked as such (e.g., by adding a "Modified by" line or a new
 *    copyright notice) and must not be misrepresented as the original work.
 *
 * 3. Version Control Attribution (Section 7(b)): Any ports or substantial
 *    modifications must retain historical authorship credit in version control
 *    systems (e.g., Git), listing original author(s) appropriately and
 *    modifiers as committers or co-authors.
 *
 * 4. User Interface Attribution (Section 7(b)): Any works containing or
 *    derived from this material must maintain a visible credit or
 *    acknowledgment to the original author(s) within the application's
 *    user interface (e.g., in an "About" or "Credits" section).
 */

package app.morphe.patches.music.misc.album

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.music.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import app.morphe.patches.music.utils.extension.Constants.MISC_PATH
import app.morphe.patches.music.utils.patch.PatchList.DISABLE_MUSIC_VIDEO_IN_ALBUM
import app.morphe.patches.music.utils.resourceid.sharedResourceIdPatch
import app.morphe.patches.music.utils.settings.CategoryType
import app.morphe.patches.music.utils.settings.ResourceUtils.updatePatchStatus
import app.morphe.patches.music.utils.settings.addListPreference
import app.morphe.patches.music.utils.settings.addSwitchPreference
import app.morphe.patches.music.utils.settings.settingsPatch
import app.morphe.patches.music.video.information.videoIdHook
import app.morphe.patches.music.video.information.videoInformationPatch
import app.morphe.patches.music.video.playerresponse.Hook
import app.morphe.patches.music.video.playerresponse.addPlayerResponseMethodHook
import app.morphe.patches.music.video.playerresponse.playerResponseMethodHookPatch
import app.morphe.util.Utils.printWarn
import app.morphe.util.fingerprint.matchOrNull
import app.morphe.util.fingerprint.methodOrNull
import app.morphe.util.indexOfFirstInstruction
import app.morphe.util.indexOfFirstInstructionReversed
import app.morphe.util.numberOfParameterRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS_DESCRIPTOR =
    "$MISC_PATH/AlbumMusicVideoPatch;"

@Suppress("unused")
val albumMusicVideoPatch = bytecodePatch(
    DISABLE_MUSIC_VIDEO_IN_ALBUM.title,
    DISABLE_MUSIC_VIDEO_IN_ALBUM.summary,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    dependsOn(
        settingsPatch,
        sharedResourceIdPatch,
        videoInformationPatch,
        playerResponseMethodHookPatch,
    )

    execute {
        if (!installAlbumActions()) {
            return@execute printWarn(
                "Disable music video in album: this Music version has no compatible Song/Video toggle. Skipping."
            )
        }

        addPlayerResponseMethodHook(
            Hook.VideoIdAndPlaylistId(
                "$EXTENSION_CLASS_DESCRIPTOR->newPlayerResponse(Ljava/lang/String;Ljava/lang/String;I)V"
            ),
        )
        videoIdHook("$EXTENSION_CLASS_DESCRIPTOR->newVideoLoaded(Ljava/lang/String;)V")

        addSwitchPreference(
            CategoryType.MISC,
            "revanced_disable_music_video_in_album",
            "false"
        )
        addListPreference(
            CategoryType.MISC,
            "revanced_disable_music_video_in_album_redirect_type",
            "revanced_disable_music_video_in_album"
        )

        updatePatchStatus(DISABLE_MUSIC_VIDEO_IN_ALBUM)
    }
}

context(_: BytecodePatchContext)
private fun installAlbumActions(): Boolean {
    val toggle = audioVideoSwitchToggleConstructorFingerprint.methodOrNull() ?: return false
    val clickIndex = indexOfAudioVideoSwitchSetOnClickListenerInstruction(toggle)
    if (clickIndex < 0) return false

    val clickRegistration = toggle.getInstruction<FiveRegisterInstruction>(clickIndex)
    val toggleViewType = clickRegistration.getReference<MethodReference>()?.definingClass ?: return false
    val click = findToggleClick(toggle, clickIndex, clickRegistration.registerD) ?: return false

    hookNativePillTouch(toggleViewType)
    hookToggle(toggle, clickIndex, clickRegistration.registerC, click, toggleViewType)

    // Snackbar suppression is cosmetic. If it's unavailable, leave the stock snackbar alone.
    snackBarFingerprint.matchOrNull(snackBarAttributeFingerprint)?.method?.let(::hookSnackbar)
    return true
}

context(context: BytecodePatchContext)
private fun findToggleClick(toggle: MutableMethod, clickIndex: Int, listenerRegister: Int): MutableMethod? {
    val constructorIndex = toggle.indexOfFirstInstructionReversed(clickIndex) {
        opcode == Opcode.INVOKE_DIRECT &&
                this is FiveRegisterInstruction && registerC == listenerRegister &&
                getReference<MethodReference>()?.name == "<init>"
    }
    if (constructorIndex < 0) return null

    val listenerType = toggle.getInstruction<ReferenceInstruction>(constructorIndex)
        .getReference<MethodReference>()?.definingClass
        ?: return null
    if (context.classDefByOrNull(listenerType) == null) return null

    return context.mutableClassDefBy(listenerType).methods.singleOrNull { method ->
        method.name == "onClick" && method.returnType == "V" &&
                method.parameterTypes.singleOrNull()?.toString() == "Landroid/view/View;" &&
                method.implementation?.let { it.registerCount > method.numberOfParameterRegisters } == true
    }
}

context(context: BytecodePatchContext)
private fun hookNativePillTouch(toggleViewType: String) {
    val touch = context.mutableClassDefBy(toggleViewType).methods.singleOrNull { method ->
        method.name == "onTouchEvent" && method.returnType == "Z" &&
                method.parameterTypes.singleOrNull()?.toString() == "Landroid/view/MotionEvent;"
    } ?: return
    val clickIndex = touch.indexOfFirstInstruction {
        val reference = getReference<MethodReference>()
        opcode == Opcode.INVOKE_VIRTUAL && reference?.name == "performClick" &&
                reference.definingClass == toggleViewType && reference.returnType == "Z" &&
                reference.parameterTypes.isEmpty()
    }
    if (clickIndex < 0) return

    // Older builds can delegate touch to View. Hook the stock gesture-controller path only.
    val viewRegister = touch.implementation!!.registerCount - touch.numberOfParameterRegisters
    val index = touch.indexOfFirstInstruction {
        opcode == Opcode.IGET_OBJECT && this is TwoRegisterInstruction &&
                registerB == viewRegister && registerA < viewRegister &&
                getReference<FieldReference>()?.definingClass == toggleViewType
    }
    if (index < 0) {
        printWarn("Disable music video in album: the native Song/Video hold hook is unavailable.")
        return
    }

    // Keep stock release/drag cleanup. Only a click generated by a claimed hold should be skipped.
    val clickedView = touch.getInstruction<FiveRegisterInstruction>(clickIndex).registerC
    touch.replaceInstruction(
        clickIndex,
        "invoke-static { v$clickedView }, $EXTENSION_CLASS_DESCRIPTOR->performNativeToggleClick(Landroid/view/View;)Z"
    )

    val scratch = "v${touch.getInstruction<TwoRegisterInstruction>(index).registerA}"
    val callback = "$EXTENSION_CLASS_DESCRIPTOR->onNativeToggleTouch(Landroid/view/View;Landroid/view/MotionEvent;)Z"
    touch.addInstructionsWithLabels(
        index,
        """
            invoke-static/range { p0 .. p1 }, $callback
            move-result $scratch
            if-eqz $scratch, :stock
            return $scratch
        """,
        ExternalLabel("stock", touch.getInstruction(index)),
    )
}

private fun hookToggle(
    toggle: MutableMethod,
    clickIndex: Int,
    viewRegister: Int,
    click: MutableMethod,
    toggleViewType: String,
) {
    toggle.addInstruction(
        clickIndex + 1,
        "invoke-static/range { v$viewRegister .. v$viewRegister }, $EXTENSION_CLASS_DESCRIPTOR->" +
                "setAudioVideoSwitchToggleOnLongClickListener(Landroid/view/View;)V"
    )

    click.addInstructionsWithLabels(
        0,
        """
            move-object/from16 v0, p1
            instance-of v0, v0, $toggleViewType
            if-eqz v0, :stock
            invoke-static {}, $EXTENSION_CLASS_DESCRIPTOR->openMusic()Z
            move-result v0
            if-eqz v0, :stock
            return-void
        """,
        ExternalLabel("stock", click.getInstruction(0)),
    )
}

private fun hookSnackbar(snackBar: MutableMethod) {
    if (snackBar.implementation!!.registerCount <= snackBar.numberOfParameterRegisters) return

    snackBar.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $EXTENSION_CLASS_DESCRIPTOR->hideSnackBar()Z
            move-result v0
            if-eqz v0, :stock
            return-void
        """,
        ExternalLabel("stock", snackBar.getInstruction(0)),
    )
}
