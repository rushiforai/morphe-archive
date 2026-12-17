/*
 * Copyright (C) 2026 anddea
 * https://github.com/anddea/revanced-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavinhoque33, 2026-11-14.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.patches.youtube.layout.widesearchbar

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.shared.mapping.resourceMappingPatch
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.patch.PatchList.WIDE_SEARCH_BAR
import app.morphe.patches.youtube.utils.playservice.is_20_31_or_greater
import app.morphe.patches.youtube.utils.playservice.versionCheckPatch
import app.morphe.patches.youtube.utils.resourceid.sharedResourceIdPatch
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.patches.youtube.utils.toolbar.hookToolBarWithImageView
import app.morphe.patches.youtube.utils.toolbar.toolBarHookPatch
import app.morphe.util.Utils.printWarn
import app.morphe.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/morphe/extension/youtube/patches/WideSearchBarPatch;"

@Suppress("unused")
val wideSearchBarPatch = bytecodePatch(
    WIDE_SEARCH_BAR.title,
    WIDE_SEARCH_BAR.summary,
) {
    dependsOn(
        sharedExtensionPatch,
        resourceMappingPatch,
        sharedResourceIdPatch,
        settingsPatch,
        versionCheckPatch,
        toolBarHookPatch
    )

    compatibleWith(COMPATIBILITY_YOUTUBE)

    execute {
        addPreference(
            arrayOf(
                "PREFERENCE_SCREEN: GENERAL",
                "SETTINGS: ENABLE_WIDE_SEARCH_BAR"
            ),
            WIDE_SEARCH_BAR
        )

        hookToolBarWithImageView("$EXTENSION_CLASS->setSearchButtonView")

        val version = packageMetadata.versionName
        if (COMPATIBILITY_YOUTUBE.targets.any { it.version == version }) {
            hookNativeYouToolbar(EXTENSION_CLASS)
        } else {
            printWarn("Wide search in You is unavailable on $version: the native toolbar has not been verified.")
        }

        if (!is_20_31_or_greater) {
            applyLegacyWideSearchBar()
            return@execute
        }

        ActionbarRingoViewFingerprint.apply {
            // Older layouts return from each branch; 21.42+ joins all branches at one return.
            method.implementation!!.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                .reversed()
                .forEach { (index, instruction) ->
                    val register = (instruction as OneRegisterInstruction).registerA

                    method.addInstructionsAtControlFlowLabel(
                        index,
                        "invoke-static { v$register }, $EXTENSION_CLASS->" +
                                "initializeWideSearchbar(Landroid/view/View;)V"
                    )
                }
        }
    }
}
