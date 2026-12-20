/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5578
 * Modified for bin0culars-patches.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.bin0culars.patches.reddit.layout.theme

import app.bin0culars.patches.reddit.misc.settings.BinocularsModsChoice
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsGroup.APPEARANCE_THEME
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsGroup.THEME_COLORS_ACCENT
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsGroup.THEME_COLORS_BACKGROUNDS
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsGroup.THEME_COLORS_WALLPAPER
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection.APPEARANCE
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection.THEME_COLORS
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsTextChoice
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsString
import app.bin0culars.patches.reddit.misc.settings.binocularsModsSettingsPatch
import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.bin0culars.patches.reddit.shared.PatchCategory
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findInstructionIndicesReversedOrThrow
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private val CUSTOM_COLOR_CHOICE = BinocularsModsTextChoice("custom", "Hex color, e.g. #263756")

private val DARK_BACKGROUND_CHOICES = listOf(
    BinocularsModsChoice("app_default", "App default"),
    BinocularsModsChoice("pure_black", "Pure black"),
    BinocularsModsChoice("material_you_neutral", "Material You (Neutral)"),
    BinocularsModsChoice("material_you_primary", "Material You (Primary)"),
    BinocularsModsChoice("material_you_secondary", "Material You (Secondary)"),
    BinocularsModsChoice("material_you_tertiary", "Material You (Tertiary)"),
    BinocularsModsChoice("catppuccin", "Catppuccin (Mocha)"),
    BinocularsModsChoice("pink", "Dark pink"),
    BinocularsModsChoice("blue", "Dark blue"),
    BinocularsModsChoice("green", "Dark green"),
    BinocularsModsChoice("yellow", "Dark yellow"),
    BinocularsModsChoice("orange", "Dark orange"),
    BinocularsModsChoice("red", "Dark red"),
    BinocularsModsChoice("custom", "Custom"),
)

private val LIGHT_BACKGROUND_CHOICES = listOf(
    BinocularsModsChoice("app_default", "App default"),
    BinocularsModsChoice("material_you_neutral", "Material You (Neutral)"),
    BinocularsModsChoice("material_you_primary", "Material You (Primary)"),
    BinocularsModsChoice("material_you_secondary", "Material You (Secondary)"),
    BinocularsModsChoice("material_you_tertiary", "Material You (Tertiary)"),
    BinocularsModsChoice("catppuccin", "Catppuccin (Latte)"),
    BinocularsModsChoice("pink", "Light pink"),
    BinocularsModsChoice("blue", "Light blue"),
    BinocularsModsChoice("green", "Light green"),
    BinocularsModsChoice("yellow", "Light yellow"),
    BinocularsModsChoice("orange", "Light orange"),
    BinocularsModsChoice("red", "Light red"),
    BinocularsModsChoice("custom", "Custom"),
)

private val ACCENT_CHOICES = listOf(
    BinocularsModsChoice("app_default", "App default"),
    BinocularsModsChoice("material_you_primary", "Material You (Primary)"),
    BinocularsModsChoice("material_you_secondary", "Material You (Secondary)"),
    BinocularsModsChoice("material_you_tertiary", "Material You (Tertiary)"),
    BinocularsModsChoice("custom", "Custom"),
)

private val STRENGTH_CHOICES = listOf(
    BinocularsModsChoice("light", "Light"),
    BinocularsModsChoice("medium", "Medium"),
    BinocularsModsChoice("vivid", "Vivid"),
)

private val WALLPAPER_STRINGS = listOf(
    "bin0culars_theme_wallpaper_summary_on" to "Theme colors follow your wallpaper",
    "bin0culars_theme_wallpaper_summary_off" to "Set the backgrounds and accent color to colors from your wallpaper",
    "bin0culars_theme_wallpaper_applied" to "Theme set to your wallpaper colors",
    "bin0culars_theme_wallpaper_upstream" to "Morphe's Theme patch is also applied. Turn it off in Morphe Manager to use Theme editor",
)

private val PREVIEW_STRINGS = listOf(
    "bin0culars_theme_preview" to "Preview of the theme. Tap a part to change its color",
    "bin0culars_theme_preview_title" to "Preview",
    "bin0culars_theme_preview_light" to "Light",
    "bin0culars_theme_preview_dark" to "Dark",
    "bin0culars_theme_compare" to "Hold to compare",
    "bin0culars_theme_compare_active" to "Showing Reddit",
    "bin0culars_theme_preview_post_title" to "Material You colors finally land in my favorite apps",
    "bin0culars_theme_preview_search" to "Search",
    "bin0culars_theme_preview_home" to "Home",
    "bin0culars_theme_preview_popular" to "Popular",
    "bin0culars_theme_preview_latest" to "Latest",
    "bin0culars_theme_preview_join" to "Join",
    "bin0culars_theme_preview_share" to "Share",
    "bin0culars_theme_preview_indent_off" to "Off",
    "bin0culars_theme_preview_indent_rainbow" to "Rainbow",
    "bin0culars_theme_preview_indent_pastel" to "Pastel",
    "bin0culars_theme_preview_indent_muted" to "Muted",
)

private val EDITOR_STRINGS = listOf(
    "bin0culars_theme_cards_title" to "Themes",
    "bin0culars_theme_cards_hint" to "One tap sets every color",
    "bin0culars_theme_card_theme" to "%s theme",
    "bin0culars_theme_card_reddit" to "Reddit",
    "bin0culars_theme_card_amoled" to "AMOLED",
    "bin0culars_theme_card_wallpaper" to "Wallpaper",
    "bin0culars_theme_card_catppuccin" to "Catppuccin",
    "bin0culars_theme_card_rose" to "Rose",
    "bin0culars_theme_card_ocean" to "Ocean",
    "bin0culars_theme_card_forest" to "Forest",
    "bin0culars_theme_role_canvas" to "Behind the feed",
    "bin0culars_theme_role_background" to "Main background",
    "bin0culars_theme_role_boxes" to "Boxes and buttons",
    "bin0culars_theme_role_accent" to "Accent",
    "bin0culars_theme_role_canvas_hint" to "Top bar, tabs and the area around the posts",
    "bin0culars_theme_role_background_hint" to "The post sheet, posts and comments",
    "bin0culars_theme_role_boxes_hint" to "Images, avatars, community icons and filled fields",
    "bin0culars_theme_role_accent_hint" to "Links, Join, upvote and the selected tab",
    "bin0culars_theme_picker_both" to "%s · light and dark",
    "bin0culars_theme_picker_light" to "%s · light",
    "bin0culars_theme_picker_dark" to "%s · dark",
    "bin0culars_theme_picker_reset" to "↺ Default",
    "bin0culars_theme_picker_default" to "Default",
    "bin0culars_theme_picker_linked" to "Same choice for light and dark",
    "bin0culars_theme_picker_wallpaper" to "From your wallpaper",
    "bin0culars_theme_picker_colors" to "Colors",
    "bin0culars_theme_picker_custom" to "Custom color",
    "bin0culars_theme_picker_custom_value" to "Custom %s",
    "bin0culars_theme_contrast_good" to "✓ Text stays easy to read (%s:1)",
    "bin0culars_theme_contrast_bad" to "! Text may be hard to read (%s:1). The app keeps Reddit's color there",
    "bin0culars_theme_contrast_bad_accent" to "! Text may be hard to read (%s:1)",
    "bin0culars_theme_reset_all" to "Reset all colors",
    "bin0culars_theme_reset_all_title" to "Reset all colors?",
    "bin0culars_theme_reset_all_message" to "Every theme color goes back to Reddit's own. The logo and font settings stay.",
)

@Suppress("unused")
val themeEditorPatch = patch(
    name = "Theme editor",
    description = "Changes the background, canvas, box and accent colors of the light and dark themes, can follow your wallpaper colors, and colors the Reddit logo. Replaces Wallpaper colors. If you also use Morphe's own patches, turn off their Theme patch: Theme editor steps aside while it is applied. Set it up in Settings → bin0culars mods → Appearance.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(PatchCategory.APPEARANCE)
    dependsOn(binocularsModsSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        hasImmutablePalettes = NeutralPaletteToStringFingerprint.matchAll(1..2).size == 2

        registerSettings()

        // Upstream Theme ran first (patches run by name); its hooks win and the extension steps aside at runtime.
        val upstreamThemeApplied = NeutralPaletteToStringFingerprint.matchAll(1..2).any {
            UpstreamThemeHookFingerprint(it.originalClassDef.type).matchOrNull() != null
        }
        if (upstreamThemeApplied) {
            IsPatchIncludedFingerprint.method.returnEarly(true)
            return@execute
        }

        fun Fingerprint.hookResult(matchIndex: Int, descriptor: String) {
            val index = instructionMatches[matchIndex].index
            val register = method.getInstruction<OneRegisterInstruction>(index).registerA
            method.addInstruction(
                index + 1,
                "invoke-static { v$register }, $EXTENSION_CLASS->$descriptor",
            )
        }

        fun Fingerprint.replaceIntResult(matchIndex: Int, methodName: String) {
            val index = instructionMatches[matchIndex].index
            val register = method.getInstruction<OneRegisterInstruction>(index).registerA
            method.addInstructions(
                index + 1,
                """
                    invoke-static { v$register }, $EXTENSION_CLASS->$methodName(I)I
                    move-result v$register
                """,
            )
        }

        fun Fingerprint.replaceColorResult(matchIndex: Int, methodName: String) =
            method.replaceColorResult(instructionMatches[matchIndex].index, methodName)

        // region Compose palettes.

        // Canvas is replaced first while the original background still identifies which palette it is.
        NeutralPaletteToStringFingerprint.matchAll(1..2).forEach { match ->
            NeutralPaletteConstructorFingerprint(match.originalClassDef.type).method.addInstructions(
                0,
                """
                    invoke-static { p1, p2, p3, p4 }, $EXTENSION_CLASS->getCanvasColor(JJ)J
                    move-result-wide p3
                    invoke-static { p1, p2 }, $EXTENSION_CLASS->getBackgroundColor(J)J
                    move-result-wide p1
                    invoke-static { p9, p10 }, $EXTENSION_CLASS->getStrongContainerBackgroundColor(J)J
                    move-result-wide p9
                    invoke-static { p21, p22 }, $EXTENSION_CLASS->getHoveredBackgroundColor(J)J
                    move-result-wide p21
                    invoke-static { p27, p28 }, $EXTENSION_CLASS->getStrongBackgroundColor(J)J
                    move-result-wide p27
                    invoke-static { p31, p32 }, $EXTENSION_CLASS->getWeakBackgroundColor(J)J
                    move-result-wide p31
                """,
            )
        }

        SecondaryPaletteToStringFingerprint.matchAll(1..2).forEach { match ->
            SecondaryPaletteConstructorFingerprint(match.originalClassDef.type).method.addInstructions(
                0,
                """
                    invoke-static { p1, p2 }, $EXTENSION_CLASS->getSecondaryBackgroundColor(J)J
                    move-result-wide p1
                    invoke-static { p3, p4 }, $EXTENSION_CLASS->getSecondaryBackgroundColor(J)J
                    move-result-wide p3
                    invoke-static { p5, p6 }, $EXTENSION_CLASS->getSecondaryBackgroundColor(J)J
                    move-result-wide p5
                """,
            )
        }

        ProfileHeaderColorsConstructorFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p15, p16 }, $EXTENSION_CLASS->getProfileBannerBackgroundColor(J)J
                move-result-wide p15
            """,
        )

        // Last stop first so the earlier instruction index stays valid.
        ProfileBannerGradientFingerprint.replaceColorResult(5, "getProfileBannerBackgroundColor")
        ProfileBannerGradientFingerprint.replaceColorResult(2, "getProfileBannerBackgroundColor")

        ModToolHighlightBackgroundFingerprint.replaceColorResult(4, "getHoveredBackgroundColor")

        // endregion

        // region XML layouts.

        CommunityDrawerOnCreateViewFingerprint.hookResult(1, "setLegacyBackground(Landroid/view/View;)V")

        ProfileAboutInflateFingerprint.hookResult(2, "setProfileAboutBackground(Landroid/view/View;)V")

        CommunityAboutWidgetInflateFingerprint.let {
            val inflateMethod = it.instructionMatches[2].methodReference
            it.method.apply {
                findInstructionIndicesReversedOrThrow(methodCall(reference = inflateMethod)).forEach { index ->
                    val resultIndex = index + 1
                    val register = getInstruction<OneRegisterInstruction>(resultIndex).registerA
                    addInstruction(
                        resultIndex + 1,
                        "invoke-static { v$register }, $EXTENSION_CLASS->setLegacyBackground(Landroid/view/View;)V",
                    )
                }
            }
        }

        CommunityAboutDividerFingerprint.hookResult(
            2,
            "setCommunityAboutDivider(Landroid/graphics/drawable/Drawable;)V",
        )

        LegacyOptionSheetFrameFingerprint.hookResult(3, "setLegacyOptionSheetBackground(Landroid/view/View;)V")

        SheetBackgroundFingerprint.method.addInstruction(
            0,
            "invoke-static { p1 }, $EXTENSION_CLASS->setSheetBackground(Landroid/graphics/drawable/Drawable;)V",
        )

        SheetIndicatorConstructorFingerprint.replaceIntResult(1, "getSheetIndicatorColor")

        // Called after setTheme so branches skipping setTheme skip this call too.
        ThemeDelegateOnCreateFingerprint.let {
            val setThemeMatch = it.instructionMatches.last()
            val contextRegister = setThemeMatch.instruction.registersUsed[0]
            it.method.addInstruction(
                setThemeMatch.index + 1,
                "invoke-static { v$contextRegister }, $EXTENSION_CLASS->setLegacyThemeColors(Landroid/content/Context;)V",
            )
        }

        addLegacyThemeStyles()

        // endregion

        // region Accent.

        ColorPaletteFingerprint.let {
            val colorMethod = it.instructionMatches[1].methodReference
            it.method.apply {
                findInstructionIndicesReversedOrThrow(methodCall(reference = colorMethod)).forEach { index ->
                    val register = getInstruction(index).registersUsed.first()
                    replaceInstruction(
                        index,
                        "invoke-static/range { v$register .. v${register + 1} }, $EXTENSION_CLASS->color(J)J",
                    )
                }
            }
        }

        BrandColorsToStringFingerprint.matchAll(1..2).forEach { paletteMatch ->
            BrandColorGetterFingerprint(paletteMatch.originalClassDef.type).matchAll().forEach { match ->
                match.method.hookReturnWide(match.instructionMatches.last().index, "brandColor")
            }
        }

        PrimaryColorsToStringFingerprint.instructionMatches.first().getMethodCalled().apply {
            findInstructionIndicesReversedOrThrow(opcode(Opcode.RETURN_WIDE)).forEach { index ->
                hookReturnWide(index, "primaryColor")
            }
        }
        if (hasImmutablePalettes) {
            ImmutablePrimaryColorGetterFingerprint.let {
                it.method.hookReturnWide(it.instructionMatches.last().index, "primaryColor")
            }
        }

        // Last color first so the earlier instruction index stays valid.
        TabIndicatorFingerprint.replaceColorResult(3, "primaryColor")
        TabIndicatorFingerprint.replaceColorResult(1, "primaryColor")

        // Bottom bar patches also hook these methods, so clear cached matches around our edits.
        ThemeBottomNavButtonColorFingerprint.clearMatch()
        val labelClasses = ThemeBottomNavButtonColorFingerprint.matchAll().map { match ->
            // Instruction after the selected color is the target of the unselected branch.
            match.method.replaceColorResult(match.instructionMatches[2].index, "primaryColor")
            match.instructionMatches[5].methodReference.definingClass
        }
        ThemeBottomNavButtonColorFingerprint.clearMatch()

        labelClasses.distinct().forEach { labelClass ->
            ThemeBottomNavButtonLabelFingerprint(labelClass).let {
                val selectedColorMethod = it.instructionMatches[0].methodReference
                it.method.apply {
                    findInstructionIndicesReversedOrThrow(
                        methodCall(reference = selectedColorMethod),
                    ).forEach { index ->
                        replaceColorResult(index + 1, "primaryColor")
                    }
                }
            }
        }

        ThemeTopTabContentColorFingerprint.let {
            it.clearMatch()
            it.replaceColorResult(3, "primaryColor")
            it.clearMatch()
        }

        TopAppBarNavigationIconFingerprint.let {
            val iconMatch = it.instructionMatches.last()
            val registers = iconMatch.instruction.registersUsed
            val tintRegister = registers[3]
            val defaultsRegister = registers[8]
            it.method.addInstructions(
                iconMatch.index,
                """
                    invoke-static/range { v$tintRegister .. v${tintRegister + 1} }, $EXTENSION_CLASS->getMenuIconTint(J)J
                    move-result-wide v$tintRegister
                    invoke-static { v$defaultsRegister }, $EXTENSION_CLASS->getMenuIconDefaults(I)I
                    move-result v$defaultsRegister
                """,
            )
        }

        NavigationAvatarRingFingerprint.replaceColorResult(3, "primaryColor")

        IsAccentSupportedFingerprint.method.returnEarly(true)

        // endregion

        // region Reddit logo.

        val logoFingerprints = listOf(
            BrandFullColorLogoFingerprint,
            SnooLogoFingerprint,
            SearchSnooLogoFingerprint,
        )
        logoFingerprints.forEach { it.replaceIntResult(0, "getLogoResource") }
        addAccentLogos(logoFingerprints.map { it.drawableName })

        // endregion

        IsPatchIncludedFingerprint.method.returnEarly(true)
    }
}

private fun backgroundSetting(
    key: String,
    title: String,
    summary: String,
    dark: Boolean,
    aiHint: String,
) = BinocularsModsSetting(
    key = key,
    section = THEME_COLORS,
    group = THEME_COLORS_BACKGROUNDS,
    title = title,
    summary = summary,
    aiHint = aiHint,
    choices = if (dark) DARK_BACKGROUND_CHOICES else LIGHT_BACKGROUND_CHOICES,
    defaultChoice = "app_default",
    textChoice = CUSTOM_COLOR_CHOICE,
)

private val BACKGROUND_SETTINGS = listOf(
    backgroundSetting(
        "theme_dark",
        "Dark theme: main background",
        "Post sheet, posts and comments",
        dark = true,
        "Main background color for dark mode screens and sheets",
    ),
    backgroundSetting(
        "theme_dark_canvas",
        "Dark theme: behind the feed",
        "Top bar, tabs and the area around the post sheet. App default follows the main background",
        dark = true,
        "Outer canvas color behind dark mode feeds and bars",
    ),
    backgroundSetting(
        "theme_dark_secondary",
        "Dark theme: boxes and buttons",
        "Search field, buttons and raised boxes",
        dark = true,
        "Secondary container and button fill color in dark mode",
    ),
    backgroundSetting(
        "theme_light",
        "Light theme: main background",
        "Post sheet, posts and comments",
        dark = false,
        "Main background color for light mode screens and sheets",
    ),
    backgroundSetting(
        "theme_light_canvas",
        "Light theme: behind the feed",
        "Top bar, tabs and the area around the post sheet. App default follows the main background",
        dark = false,
        "Outer canvas color behind light mode feeds and bars",
    ),
    backgroundSetting(
        "theme_light_secondary",
        "Light theme: boxes and buttons",
        "Search field, buttons and raised boxes",
        dark = false,
        "Secondary container and button fill color in light mode",
    ),
)

private fun registerSettings() {
    addBinocularsModsSetting(
        BinocularsModsSetting(
            key = "theme_wallpaper",
            section = THEME_COLORS,
            group = THEME_COLORS_WALLPAPER,
            title = "Use wallpaper colors",
            summary = "",
            aiHint = "Set backgrounds and accent color to match your wallpaper",
            customRow = "app.bin0culars.extension.reddit.ThemeWallpaperRow",
        ),
    )
    addBinocularsModsSetting(
        BinocularsModsSetting(
            key = "theme_material_you_strength",
            section = THEME_COLORS,
            group = THEME_COLORS_WALLPAPER,
            title = "Material You color strength",
            summary = "How strongly Material You choices tint the backgrounds",
            aiHint = "Intensity of Material You background tinting",
            choices = STRENGTH_CHOICES,
            defaultChoice = "medium",
        ),
    )
    (WALLPAPER_STRINGS + PREVIEW_STRINGS + EDITOR_STRINGS).forEach { (name, value) ->
        addBinocularsModsString(name, value)
    }
    BACKGROUND_SETTINGS.forEach(::addBinocularsModsSetting)
    addBinocularsModsSetting(
        BinocularsModsSetting(
            key = "theme_accent",
            section = THEME_COLORS,
            group = THEME_COLORS_ACCENT,
            title = "Accent color",
            summary = "Links, highlights, upvotes and filled buttons",
            aiHint = "Highlight and button accent color across the app",
            choices = ACCENT_CHOICES,
            defaultChoice = "app_default",
            textChoice = CUSTOM_COLOR_CHOICE,
        ),
    )
    addBinocularsModsSetting(
        BinocularsModsSetting(
            key = "theme_logo",
            section = APPEARANCE,
            group = APPEARANCE_THEME,
            title = "Color the Reddit logo",
            summary = "The Reddit logo in the app uses the accent color instead of orange. The home top bar shows your avatar, not the logo. With a custom accent color, it uses your wallpaper's primary color",
            aiHint = "Tint the Reddit Snoo logo with the accent color",
            default = false,
        ),
    )
}

private fun MutableMethod.hookReturnWide(returnIndex: Int, methodName: String) =
    replaceWideColor(returnIndex, returnIndex, methodName)

private fun MutableMethod.replaceColorResult(index: Int, methodName: String) =
    replaceWideColor(index, index + 1, methodName)

private fun MutableMethod.replaceWideColor(registerIndex: Int, insertIndex: Int, methodName: String) {
    val register = getInstruction<OneRegisterInstruction>(registerIndex).registerA
    addInstructions(
        insertIndex,
        """
            invoke-static/range { v$register .. v${register + 1} }, $EXTENSION_CLASS->$methodName(J)J
            move-result-wide v$register
        """,
    )
}
