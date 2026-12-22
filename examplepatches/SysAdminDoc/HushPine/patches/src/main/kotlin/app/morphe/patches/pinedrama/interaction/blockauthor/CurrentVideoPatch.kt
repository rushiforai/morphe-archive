/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 */
package app.morphe.patches.pinedrama.interaction.blockauthor

import app.morphe.patcher.patch.PatchException
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.shared.registerOfParameter
import app.morphe.util.addInstruction

internal const val BLOCK_AUTHOR_ENTRY = "Lapp/morphe/extension/pinedrama/blockauthor/BlockAuthorPatch;"
private const val VIDEO_ITEM_PARAMS = "Lcom/ss/android/ugc/aweme/feed/model/VideoItemParams;"

/**
 * Tells the extension which video is on screen. The bind caches every item the feed prepares,
 * the player's progress names the one that plays, and CurrentVideoAuthor picks it out of the
 * cache. Every patch that acts on the video being watched depends on this one; neither hook
 * changes what PineDrama does.
 */
internal val currentVideoPatch = bytecodePatch {
    dependsOn(sharedExtensionPatch)

    execute {
        VideoAuthorInfoParamsFingerprint.method.apply {
            val params = registerOfParameter(VIDEO_ITEM_PARAMS)
                ?: throw PatchException("Current video: $definingClass->$name has no $VIDEO_ITEM_PARAMS parameter")
            // /range: a parameter register on a method this size sits well above v15.
            addInstruction(0,
                "invoke-static/range { $params .. $params }, $BLOCK_AUTHOR_ENTRY->setCurrentVideoParams(Ljava/lang/Object;)V")
        }
        // An instance method taking the id first: p0 is the controller, p1 the id.
        PlayerProgressAidFingerprint.method.addInstruction(0,
            "invoke-static/range { p0 .. p1 }, $BLOCK_AUTHOR_ENTRY->setPlayingAweme(Ljava/lang/Object;Ljava/lang/String;)V")
    }
}
