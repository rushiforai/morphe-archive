/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5992
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.youtube.layout.restorehomefeed

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patches.shared.misc.bridge.addBridge
import app.morphe.patches.youtube.utils.auth.authHookPatch
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.navigation.addBrowseIdHook
import app.morphe.patches.youtube.utils.navigation.addSearchResultsHook
import app.morphe.patches.youtube.utils.navigation.browseIdHookPatch
import app.morphe.patches.youtube.utils.navigation.navigationBarHookPatch
import app.morphe.patches.youtube.utils.patch.PatchList.RESTORE_HOME_FEED
import app.morphe.patches.youtube.utils.playertype.playerTypeHookPatch
import app.morphe.patches.youtube.utils.sectionlist.isSectionListHooked
import app.morphe.patches.youtube.utils.sectionlist.sectionListHookPatch
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.patches.youtube.utils.toolbar.hookToolBarWithImageView
import app.morphe.patches.youtube.utils.toolbar.toolBarHookPatch
import app.morphe.util.ResourceGroup
import app.morphe.util.Utils.printWarn
import app.morphe.util.copyResources

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/youtube/patches/RestoreHomeFeedPatch;"
private const val FEED_LIST_INTERFACE =
    $$"Lapp/morphe/extension/youtube/patches/RestoreHomeFeedPatch$FeedList;"
private const val FEED_INTERFACE =
    $$"Lapp/morphe/extension/youtube/patches/RestoreHomeFeedPatch$Feed;"

private val restoreHomeFeedResourcePatch = resourcePatch(
    description = "restoreHomeFeedResourcePatch"
) {
    execute {
        copyResources(
            "youtube/restorehomefeed",
            ResourceGroup("drawable", "morphe_restore_home_feed_button.xml")
        )
    }
}

@Suppress("unused")
val restoreHomeFeedPatch = bytecodePatch(
    name = RESTORE_HOME_FEED.title,
    description = RESTORE_HOME_FEED.summary,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    dependsOn(
        sharedExtensionPatch,
        settingsPatch,
        // The kept feeds are only of the signed-in account.
        authHookPatch,
        playerTypeHookPatch,
        navigationBarHookPatch,
        browseIdHookPatch,
        toolBarHookPatch,
        sectionListHookPatch,
        restoreHomeFeedResourcePatch,
    )

    execute {
        if (!isSectionListHooked) {
            printWarn("Restore home feed: the section lists were not found. The feature is not available.")
            return@execute
        }

        val createFeed = addFeedInterface()

        mutableClassDefBy(SectionListPageNameFingerprint.method.definingClass).apply {
            interfaces.add(FEED_LIST_INTERFACE)
            hookShowFeed(createFeed)
            hookAddPage(createFeed)

            // The name is part of the state the app saves when a page is left.
            val listPageNameField = SectionListPageNameFingerprint.instructionMatches.last().fieldReference
            addBridge(
                "patch_getListPageName", listOf(), "Ljava/lang/String;", 2,
                """
                    iget-object v0, p0, $listPageNameField
                    return-object v0
                """
            )
        }

        hookToolBarWithImageView("$EXTENSION_CLASS->onToolbarIcon")
        addBrowseIdHook("$EXTENSION_CLASS->setBrowseId(Ljava/lang/String;)V")
        addSearchResultsHook("$EXTENSION_CLASS->onSearchResultsShown()V")

        addPreference(
            arrayOf(
                "PREFERENCE_SCREEN: FEED",
                "SETTINGS: RESTORE_HOME_FEED"
            ),
            RESTORE_HOME_FEED
        )
    }
}

/**
 * Lets the extension read the message of a feed, which is what is kept to restore it.
 *
 * @return Instructions that wrap the message in p1 as a feed in v1.
 */
context(context: BytecodePatchContext)
private fun addFeedInterface(): String {
    val pageNameMatches = SectionListPageNameFingerprint.instructionMatches
    val messageField = pageNameMatches[0].fieldReference
    val pageNameField = pageNameMatches[1].fieldReference
    val feedClass = messageField.definingClass

    context.mutableClassDefBy(feedClass).apply {
        interfaces.add(FEED_INTERFACE)

        addBridge(
            "patch_getMessage", listOf(), "Ljava/lang/Object;", 2,
            """
                iget-object v0, p0, $messageField
                return-object v0
            """
        )
        addBridge(
            "patch_getPageName", listOf(), "Ljava/lang/String;", 2,
            """
                iget-object v0, p0, $messageField
                iget-object v0, v0, $pageNameField
                return-object v0
            """
        )
    }

    // The wrapper of a message keeps the state of the cells that were shown,
    // so a message is always restored with a new wrapper.
    return """
        check-cast p1, ${messageField.type}
        new-instance v1, $feedClass
        invoke-direct { v1, p1 }, $feedClass-><init>(${messageField.type})V
    """
}

context(_: BytecodePatchContext)
private fun MutableClass.hookShowFeed(createFeed: String) {
    // Without the class, a fingerprint that has a class fingerprint fails instead of returning null.
    val match = SectionListShowFeedFingerprint.matchOrNull(this)
    val showFeed = match?.method ?: SectionListShowFeedLegacyFingerprint.method

    // The feed replaces the content of a list that already has content, as a refresh does.
    val callShowFeed = if (match != null) {
        """
            move-object v0, p0
            const/4 v2, 0x0
            const/4 v3, 0x0
            const/4 v4, 0x0
            const/4 v5, 0x0
            const/4 v6, 0x1
            invoke-direct/range { v0 .. v6 }, $showFeed
        """
    } else {
        """
            const/4 v0, 0x0
            invoke-virtual { p0, v1, v0, v0, v0 }, $showFeed
        """
    }

    addBridge(
        "patch_showFeed", listOf("Ljava/lang/Object;"), "V", 9,
        """
            $createFeed
            $callShowFeed
            return-void
        """
    )

    showFeed.addInstruction(
        0,
        "invoke-static { p0, p1 }, $EXTENSION_CLASS->onFeedShown($FEED_LIST_INTERFACE$FEED_INTERFACE)V"
    )
}

context(_: BytecodePatchContext)
private fun MutableClass.hookAddPage(createFeed: String) {
    val match = SectionListAddPageFingerprint.matchOrNull(this)
    val addPage = match?.method ?: SectionListAddPageLegacyFingerprint.method

    val callAddPage = if (match != null) {
        """
            check-cast p3, ${addPage.parameterTypes.last()}
            invoke-virtual { p0, v1, p2, p3 }, $addPage
        """
    } else {
        "invoke-virtual { p0, v1 }, $addPage"
    }

    addBridge(
        "patch_addPage", listOf("Ljava/lang/Object;", "I", "Ljava/lang/Object;"), "V", 6,
        """
            $createFeed
            $callAddPage
            return-void
        """
    )

    val onPageLoaded = "$EXTENSION_CLASS->" +
            "onPageLoaded($FEED_LIST_INTERFACE${FEED_INTERFACE}ILjava/lang/Object;)V"

    if (match != null) {
        addPage.addInstruction(0, "invoke-static { p0, p1, p2, p3 }, $onPageLoaded")
    } else {
        // The older method has neither a continuation mode nor a reason, so both are given as zero.
        // It sets its only local register first, so the register is free here.
        addPage.addInstructions(
            0,
            """
                const/4 v0, 0x0
                invoke-static { p0, p1, v0, v0 }, $onPageLoaded
            """
        )
    }
}
