/*
 * Copyright 2026 warleysr.
 * https://github.com/warleysr/reddit-nsfw-blocker
 *
 * Based on Morphe Patches, Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package io.github.warleysr.nsfwblocker.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.instanceOf
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.string
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.warleysr.nsfwblocker.patches.Constants.COMPATIBILITY_REDDIT
import java.util.logging.Logger

/**
 * Full-bleed media viewer (images, galleries, GIFs, videos) overflow menu builder.
 * Matches the Download menu item creation and its addition to the ListBuilder.
 */
private object FullBleedPlayerOverflowDownloadFingerprint : Fingerprint(
    returnType = "Ljava/util/List;",
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Lcom/reddit/fullbleedplayer/composables/IconType;",
            name = "Download"
        ),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            definingClass = "this",
            parameters = listOf(
                "Lkotlin/collections/builders/ListBuilder;",
                "Lcom/reddit/fullbleedplayer/ui/ActionMenuItemUiState;"
            ),
            returnType = "V",
            location = MatchAfterWithin(25)
        )
    )
)

/**
 * ShareActionState(isActionEnabled, isLoading, showBadge) class used by the Share Sheet.
 */
private object ShareActionStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(
        string("ShareActionState(isActionEnabled=")
    )
)

/**
 * Loads the post in the Share Sheet and adds download ActionItems using IconEnum.Download.
 */
private object ShareSheetLoadLinkDownloadFingerprint : Fingerprint(
    definingClass = $$"Lcom/reddit/sharing/actions/handler/ActionsScreenEventHandler$loadLink$1;",
    name = "invokeSuspend",
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Lcom/reddit/ui/compose/icons/IconEnum;",
            name = "Download"
        )
    )
)

/**
 * DownloadCapturedImage share action singleton (used when sharing screenshots / captured images).
 */
private object DownloadCapturedImageFingerprint : Fingerprint(
    filters = listOf(
        string("DownloadCapturedImage")
    )
)

/**
 * Builds the Share Sheet actions for ShareableImageData, including DownloadCapturedImage.
 */
private object ShareableImageActionsFingerprint : Fingerprint(
    returnType = "Ljava/util/List;",
    filters = listOf(
        instanceOf($$"Lcom/reddit/sharing/custom/ShareableData$ShareableImageData;"),
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = { DownloadCapturedImageFingerprint.originalClassDef.type },
            type = { DownloadCapturedImageFingerprint.originalClassDef.type },
            location = MatchAfterWithin(15)
        )
    )
)

/**
 * Returns the URL Reddit downloads a video from. Returning null hides video download options.
 */
private object RedditVideoGetDownloadUrlFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/domain/model/RedditVideo;",
    name = "getDownloadUrl",
    returnType = "Ljava/lang/String;",
    parameters = listOf()
)

@Suppress("unused")
val removeDownloadOptionPatch = patch(
    name = "Remove download option",
    description = "Removes all image and video download buttons from the Reddit app " +
            "(fullscreen media viewer, share sheet, and lightbox menus)."
) {
    compatibleWith(COMPATIBILITY_REDDIT)

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        // 1. Remove Download item from the Full-Bleed Player overflow menu (images, galleries, GIFs, videos).
        FullBleedPlayerOverflowDownloadFingerprint.matchOrNull()?.let { match ->
            val addCallIndex = match.instructionMatches[1].index
            match.method.replaceInstruction(addCallIndex, "nop")
        } ?: logger.warning("Could not find Full-Bleed Player overflow download menu item")

        // 2. Disable Share Sheet download actions (both regular media download and watermarked image download).
        val shareActionStateMatch = ShareActionStateToStringFingerprint.matchOrNull()
        val loadLinkMatch = ShareSheetLoadLinkDownloadFingerprint.matchOrNull()
        if (shareActionStateMatch != null && loadLinkMatch != null) {
            val stateType = shareActionStateMatch.originalClassDef.type
            val instructions = loadLinkMatch.method.implementation?.instructions?.toList().orEmpty()
            val downloadStateGetters = mutableSetOf<MethodReference>()

            for (i in instructions.indices) {
                val ins = instructions[i]
                if (ins is ReferenceInstruction && ins.opcode == Opcode.SGET_OBJECT) {
                    val fieldRef = ins.reference as? FieldReference
                    if (fieldRef?.definingClass == "Lcom/reddit/ui/compose/icons/IconEnum;" &&
                        fieldRef.name == "Download"
                    ) {
                        for (j in (i - 1) downTo maxOf(0, i - 12)) {
                            val prev = instructions[j]
                            if (prev is ReferenceInstruction && prev.opcode == Opcode.INVOKE_VIRTUAL) {
                                val methodRef = prev.reference as? MethodReference
                                if (methodRef != null &&
                                    methodRef.parameterTypes.isEmpty() &&
                                    methodRef.returnType == stateType
                                ) {
                                    downloadStateGetters.add(methodRef)
                                    break
                                }
                            }
                        }
                    }
                }
            }

            if (downloadStateGetters.isEmpty()) {
                logger.warning("Could not find Share Sheet download state getters")
            } else {
                downloadStateGetters.forEach { methodRef ->
                    methodRef.getMutableMethod().addInstructions(
                        0,
                        """
                            new-instance t0, $stateType
                            const/4 t1, 0x0
                            invoke-direct { t0, t1, t1, t1 }, $stateType-><init>(ZZZ)V
                            return-object t0
                        """
                    )
                }
            }
        } else {
            logger.warning("Could not find Share Sheet download action state")
        }

        // 3. Remove DownloadCapturedImage action from the ShareableImageData share sheet.
        ShareableImageActionsFingerprint.matchOrNull()?.let { match ->
            val sgetIndex = match.instructionMatches[1].index
            val register = match.method.getInstruction<OneRegisterInstruction>(sgetIndex).registerA
            match.method.replaceInstruction(sgetIndex, "const/4 v$register, 0x0")
        } ?: logger.warning("Could not find ShareableImageData download action")

        // 4. Return null from RedditVideo.getDownloadUrl() so video download options are never offered.
        RedditVideoGetDownloadUrlFingerprint.matchOrNull()?.method?.returnEarly(null)
            ?: logger.warning("Could not find RedditVideo.getDownloadUrl()")

        // 5. Remove download items from legacy lightbox image and video toolbar menus.
        val menuTargets = listOf(
            "res/menu/menu_lightbox_image.xml" to "/action_download",
            "res/menu/menu_lightbox_video.xml" to "/action_download_gif"
        )
        menuTargets.forEach { (menuPath, idSuffix) ->
            if (!resourceFile(menuPath).exists()) {
                logger.warning("Could not find $menuPath")
                return@forEach
            }

            document(menuPath).use { doc ->
                val items = doc.getElementsByTagName("item")
                val toRemove = mutableListOf<org.w3c.dom.Node>()
                for (i in 0 until items.length) {
                    val item = items.item(i) as? org.w3c.dom.Element ?: continue
                    if (item.getAttribute("android:id").endsWith(idSuffix)) {
                        toRemove.add(item)
                    }
                }
                toRemove.forEach { node -> node.parentNode?.removeChild(node) }
            }
        }
    }
}
