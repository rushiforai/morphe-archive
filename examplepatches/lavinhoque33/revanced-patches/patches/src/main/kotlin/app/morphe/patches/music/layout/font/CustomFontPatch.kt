/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3718
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Ported to RVX by lavinhoque33, 2026-12-19.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.patches.music.layout.font

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.music.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import app.morphe.patches.music.utils.extension.hooks.applicationInitHook
import app.morphe.patches.music.utils.extension.sharedExtensionPatch
import app.morphe.patches.music.utils.patch.PatchList.CUSTOM_FONT
import app.morphe.patches.music.utils.settings.CategoryType
import app.morphe.patches.music.utils.settings.ResourceUtils.updatePatchStatus
import app.morphe.patches.music.utils.settings.addCustomPreference
import app.morphe.patches.music.utils.settings.addListPreference
import app.morphe.patches.music.utils.settings.settingsPatch
import app.morphe.patches.shared.layout.font.CUSTOM_FONT_EXTENSION_CLASS
import app.morphe.patches.shared.layout.font.FontEnumTypefaceFingerprint
import app.morphe.patches.shared.layout.font.FontResourceLoaderFingerprint
import app.morphe.patches.shared.layout.font.TYPEFACE_TYPE
import app.morphe.patches.shared.layout.font.hookFontEnumTypeface
import app.morphe.patches.shared.layout.font.hookFontResourceLoader
import app.morphe.patches.shared.layout.font.hookPlatformTypefaces
import app.morphe.util.Utils.printWarn

private const val FONT_SOURCE_KEY = "revanced_font_source"
private const val FONT_FILE_TAG = "app.morphe.extension.shared.settings.preference.CustomFontFilePreference"

@Suppress("unused")
val customFontPatch = bytecodePatch(
    CUSTOM_FONT.title,
    CUSTOM_FONT.summary,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    dependsOn(
        sharedExtensionPatch,
        settingsPatch,
    )

    execute {
        // The font is chosen before any view is created. The hook goes after the extension context
        // hook, which is at index 0.
        applicationInitHook.fingerprint.method.addInstruction(
            1,
            "invoke-static { p0 }, $CUSTOM_FONT_EXTENSION_CLASS->initialize(Landroid/content/Context;)V"
        )
        hookPlatformTypefaces()

        // Older versions of the app may not have these, so a custom font then covers the rest of the app.
        hookBundledFonts()

        // The Music font source has no device font choice, so the list only offers the app font and a file.
        addListPreference(
            CategoryType.GENERAL,
            FONT_SOURCE_KEY,
            entriesKey = "revanced_font_source_music_entries",
            entryValuesKey = "revanced_font_source_music_entry_values",
            setSummary = false,
        )
        addCustomPreference(CategoryType.GENERAL, "revanced_custom_font_file", FONT_FILE_TAG)
        // A plain Preference that stays selectable; CustomFontFilePreference.bind() handles the tap.
        addCustomPreference(CategoryType.GENERAL, "revanced_custom_font_reset", "Preference")

        updatePatchStatus(CUSTOM_FONT)
    }
}

private fun BytecodePatchContext.hookBundledFonts() {
    val loader = FontResourceLoaderFingerprint.matchOrNull()?.method
    if (loader == null) {
        printWarn("Custom font: the font resource loader was not found, bundled fonts are not replaced")
    } else {
        hookFontResourceLoader(
            loader,
            "$CUSTOM_FONT_EXTENSION_CLASS->getResourceTypeface(Landroid/content/Context;II)$TYPEFACE_TYPE"
        )
    }

    val enumTypeface = FontEnumTypefaceFingerprint.matchOrNull()?.method
    if (enumTypeface != null) {
        hookFontEnumTypeface(
            enumTypeface,
            "$CUSTOM_FONT_EXTENSION_CLASS->getEnumTypeface(Ljava/lang/Enum;I)$TYPEFACE_TYPE"
        )
    }
}
