/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3942
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavinhoque33, 2026-11-17: keep the fork setting and update every engagement-panel header bind.
 * Modified by lavinhoque33, 2026-12-11: the section list hook is shared with the unwatched videos toggle.
 */

package app.morphe.patches.youtube.interaction.searchcomments

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.getReference
import app.morphe.patches.shared.litho.addLithoFilter
import app.morphe.patches.youtube.utils.engagement.engagementPanelHookPatch
import app.morphe.patches.youtube.utils.sectionlist.isSectionListHooked
import app.morphe.patches.youtube.utils.sectionlist.sectionListHookPatch
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.shared.litho.lithoFilterPatch
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.patch.PatchList.SEARCH_COMMENTS
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.video.information.videoInformationPatch
import app.morphe.patches.youtube.utils.playservice.is_19_25_or_greater
import app.morphe.patches.youtube.utils.playservice.versionCheckPatch
import app.morphe.util.Utils.printWarn
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_FILTER =
    "Lapp/morphe/extension/youtube/patches/components/CommentsSearchFilter;"

@Suppress("unused")
val searchCommentsPatch = bytecodePatch(
    name = "Search comments",
    description = "Adds a button to the comments to show only the loaded comments that contain the searched words."
) {
    dependsOn(
        sharedExtensionPatch,
        settingsPatch,
        lithoFilterPatch,
        engagementPanelHookPatch,
        sectionListHookPatch,
        videoInformationPatch,
        versionCheckPatch,
        resourcePatch {
            execute {
                copyResources(
                    "searchcomments",
                    ResourceGroup(
                        "drawable",
                        "morphe_search_comments_button.xml",
                        "morphe_search_comments_button_active.xml",
                        "morphe_search_comments_button_bold.xml",
                        "morphe_search_comments_button_active_bold.xml"
                    )
                )
            }
        }
    )

    compatibleWith(COMPATIBILITY_YOUTUBE)

    execute {
        if (!is_19_25_or_greater) {
            printWarn("\"Search comments\" is not supported in this version. Use YouTube 19.28 or greater.")
            return@execute
        }

        if (!isSectionListHooked) {
            printWarn("\"Search comments\" needs the section list hook, which was not found.")
            return@execute
        }

        addPreference(
            arrayOf("PREFERENCE_SCREEN: PLAYER", "SETTINGS: SEARCH_COMMENTS"),
            SEARCH_COMMENTS,
        )

        addLithoFilter(EXTENSION_FILTER)

        // Every panel binds its close button, even when it has no subheader (such as Description).
        PanelSubheaderFingerprint.let {
            it.method.apply {
                val closeButtonLookupIndex = indexOfFirstInstructionOrThrow(it.instructionMatches[1].index) {
                    getReference<MethodReference>()?.name == "findViewById"
                }
                val closeButtonIndex = closeButtonLookupIndex + 1
                val closeButtonRegister = getInstruction<OneRegisterInstruction>(closeButtonIndex).registerA

                addInstruction(
                    closeButtonIndex + 1,
                    "invoke-static { v$closeButtonRegister }, " +
                            "$EXTENSION_FILTER->onPanelHeaderBound(Landroid/view/View;)V"
                )
            }
        }
    }
}
