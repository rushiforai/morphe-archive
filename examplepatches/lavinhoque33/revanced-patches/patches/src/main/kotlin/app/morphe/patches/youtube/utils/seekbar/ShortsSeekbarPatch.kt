/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavinhoque33, 2026-12-05.
 *
 * The seekbar hook was moved out of the SponsorBlock patch (Copyright (C) 2026 anddea)
 * so Shorts swipe gestures can seek without SponsorBlock.
 */

package app.morphe.patches.youtube.utils.seekbar

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.youtube.utils.extension.Constants.SHARED_PATH
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.seekbarFingerprint
import app.morphe.patches.youtube.utils.seekbarOnDrawFingerprint
import app.morphe.util.Utils.printWarn
import app.morphe.util.fingerprint.matchOrNull
import app.morphe.util.updatePatchStatus
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val EXTENSION_SHORTS_SEEKBAR_CLASS_DESCRIPTOR = "$SHARED_PATH/ShortsSeekbar;"
private const val EXTENSION_SHORTS_SEEKBAR_INTERFACE_DESCRIPTOR = "$SHARED_PATH/ShortsSeekbar\$Seekbar;"

private const val ANDROID_VIEW_DESCRIPTOR = "Landroid/view/View;"

/**
 * Whether the Shorts seekbar hook was installed. Read by patches that cannot work without it.
 */
internal val shortsSeekbarHooked
    get() = shortsSeekCompleteMethod != null

private var shortsSeekCompleteMethod: MutableMethod? = null

/**
 * Observes the committed time before dispatch can synchronously update the seekbar.
 */
internal fun hookShortsSeekCommit(observer: String) {
    shortsSeekCompleteMethod?.addInstruction(0, "invoke-static/range { p0 .. p2 }, $observer")
}

/**
 * Lets the extension seek the active Short through the Shorts seekbar and know where that seekbar is.
 * Videos that are not Shorts are unaffected.
 *
 * The patch never fails. If a hook cannot be found, it warns and [shortsSeekbarHooked] stays false.
 */
val shortsSeekbarPatch = bytecodePatch(
    description = "shortsSeekbarPatch"
) {
    dependsOn(sharedExtensionPatch)

    execute {
        shortsSeekCompleteMethod = null

        // Resolve every target before changing any bytecode.
        val seekbarClass = seekbarFingerprint.second.classDefOrNull
        val seekbarOnDrawMethod = seekbarOnDrawFingerprint.matchOrNull(seekbarFingerprint)?.method

        // Resolve the inherited scrub-completion callback without depending on obfuscated names.
        val seekbarParents = seekbarClass?.let { seekbar ->
            generateSequence(seekbar.superclass) { type ->
                if (type == ANDROID_VIEW_DESCRIPTOR) null else classDefByOrNull(type)?.superclass
            }.takeWhile { it != ANDROID_VIEW_DESCRIPTOR }.mapNotNull { classDefByOrNull(it) }.toList()
        }.orEmpty()
        val seekComplete = seekbarParents.firstNotNullOfOrNull {
            shortsSeekCompleteFingerprint.matchOrNull(it)?.method
        }
        val isScrubbing = seekComplete?.let {
            classDefByOrNull(it.definingClass)?.let { owner -> shortsIsScrubbingFingerprint.matchOrNull(owner) }
        }?.method

        if (seekbarClass == null || seekbarOnDrawMethod == null || seekComplete == null || isScrubbing == null) {
            printWarn(
                "Could not hook the Shorts seekbar. " +
                        "Shorts swipe seeking and SponsorBlock in Shorts are unavailable."
            )
            return@execute
        }

        seekbarClass.interfaces.add(EXTENSION_SHORTS_SEEKBAR_INTERFACE_DESCRIPTOR)
        listOf(
            Triple("patch_seekTo", listOf(ImmutableMethodParameter("J", null, null)), "V"),
            Triple("patch_isScrubbing", emptyList(), "Z"),
        ).forEach { (name, parameters, returnType) ->
            seekbarClass.methods.add(
                ImmutableMethod(
                    seekbarClass.type, name, parameters, returnType,
                    AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, null, null,
                    MutableMethodImplementation(3),
                ).toMutable().apply {
                    addInstructions(
                        0, if (returnType == "V") """
                            invoke-virtual {p0, p1, p2}, $seekComplete
                            return-void
                        """ else """
                            invoke-virtual {p0}, $isScrubbing
                            move-result v0
                            return v0
                        """
                    )
                }
            )
        }

        seekbarOnDrawMethod.addInstruction(
            0,
            "invoke-static/range {p0 .. p0}, " +
                    "$EXTENSION_SHORTS_SEEKBAR_CLASS_DESCRIPTOR->setSeekbar($ANDROID_VIEW_DESCRIPTOR)V"
        )

        updatePatchStatus(EXTENSION_SHORTS_SEEKBAR_CLASS_DESCRIPTOR, "isHookInstalled")
        shortsSeekCompleteMethod = seekComplete
    }
}
