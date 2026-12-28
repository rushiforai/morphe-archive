/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/7044
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.youtube.layout.comments

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.shared.litho.context.conversionContextPatch
import app.morphe.patches.shared.litho.relayout.lithoRelayoutPatch
import app.morphe.patches.shared.textcomponent.hookStoredTextComponent
import app.morphe.patches.shared.textcomponent.textComponentPatch
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.litho.rendernext.disableRenderNextPatch
import app.morphe.patches.youtube.utils.patch.PatchList.TRANSLATE_COMMENTS
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.settingsPatch

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/shared/patches/CommentTranslatePatch;"

@Suppress("unused")
val commentTranslatePatch = bytecodePatch(
    name = TRANSLATE_COMMENTS.title,
    description = TRANSLATE_COMMENTS.summary,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    dependsOn(
        sharedExtensionPatch,
        settingsPatch,
        conversionContextPatch,
        textComponentPatch,
        // Comments drawn by RenderNext have no text component. From 21.49 YouTube chooses the renderer.
        disableRenderNextPatch,
        // Shows the translation in the comments that are already on screen.
        lithoRelayoutPatch,
    )

    execute {
        // Comment bodies are Litho texts, which are replaced when created and when reused.
        hookStoredTextComponent(EXTENSION_CLASS)

        addPreference(
            arrayOf("PREFERENCE_SCREEN: PLAYER", "SETTINGS: TRANSLATE_COMMENTS"),
            TRANSLATE_COMMENTS,
        )
    }
}
