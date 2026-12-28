/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/7044
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.music.layout.comments

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.music.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import app.morphe.patches.music.utils.extension.sharedExtensionPatch
import app.morphe.patches.music.utils.patch.PatchList.TRANSLATE_COMMENTS
import app.morphe.patches.music.utils.settings.CategoryType
import app.morphe.patches.music.utils.settings.ResourceUtils.updatePatchStatus
import app.morphe.patches.music.utils.settings.addListPreference
import app.morphe.patches.music.utils.settings.addSwitchPreference
import app.morphe.patches.music.utils.settings.settingsPatch
import app.morphe.patches.shared.litho.context.conversionContextPatch
import app.morphe.patches.shared.litho.relayout.lithoRelayoutPatch
import app.morphe.patches.shared.textcomponent.hookStoredTextComponent
import app.morphe.patches.shared.textcomponent.textComponentPatch

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/shared/patches/CommentTranslatePatch;"

@Suppress("unused")
val commentTranslatePatch = bytecodePatch(
    name = TRANSLATE_COMMENTS.title,
    description = TRANSLATE_COMMENTS.summary,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    dependsOn(
        sharedExtensionPatch,
        settingsPatch,
        conversionContextPatch,
        textComponentPatch,
        // Shows the translation in the comments that are already on screen.
        lithoRelayoutPatch,
    )

    execute {
        // Comment bodies are Litho texts, which are replaced when created and when reused.
        hookStoredTextComponent(EXTENSION_CLASS)

        addSwitchPreference(
            CategoryType.PLAYER,
            "morphe_comment_translate",
            "false"
        )
        addListPreference(
            CategoryType.PLAYER,
            "morphe_comment_translate_style",
            "morphe_comment_translate",
            setSummary = false
        )
        addListPreference(
            CategoryType.PLAYER,
            "morphe_comment_translate_language",
            "morphe_comment_translate",
            setSummary = false
        )

        updatePatchStatus(TRANSLATE_COMMENTS)
    }
}
