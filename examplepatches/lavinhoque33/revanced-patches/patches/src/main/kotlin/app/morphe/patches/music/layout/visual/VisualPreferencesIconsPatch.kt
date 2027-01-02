/*
 * Copyright (C) 2024-2026 anddea
 *
 * This file is part of the revanced-patches project:
 * https://github.com/anddea/revanced-patches
 *
 * Original author(s):
 * - anddea (https://github.com/anddea)
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Modified by lavinhoque33, 2026-12-08.
 * Modified by lavinhoque33, 2026-12-05.
 * Modified by lavinhoque33, 2026-12-04.
 * Modified by lavinhoque33, 2026-12-02.
 * Modified by lavinhoque33, 2026-11-30.
 * Modified by lavinhoque33, 2026-11-29.
 * Modified by lavinhoque33, 2026-11-28.
 * Modified by lavinhoque33, 2026-11-25.
 *
 * ------------------------------------------------------------------------
 * GPLv3 Section 7 – Additional Terms & Attribution Requirements
 * ------------------------------------------------------------------------
 *
 * This file contains substantial original work by the author(s) listed above.
 *
 * In accordance with Section 7 of the GNU General Public License v3.0,
 * the following additional terms apply to this file:
 *
 * 1. Source Credit Preservation (Section 7(b)): This specific copyright notice
 *    and the list of original authors above must be preserved in any copy
 *    or derivative work. You may add your own copyright notice below it,
 *    but you may not remove the original one.
 *
 * 2. Origin & Modification Marking (Section 7(c)): Modified versions must be
 *    clearly marked as such (e.g., by adding a "Modified by" line or a new
 *    copyright notice) and must not be misrepresented as the original work.
 *
 * 3. Version Control Attribution (Section 7(b)): Any ports or substantial
 *    modifications must retain historical authorship credit in version control
 *    systems (e.g., Git), listing original author(s) appropriately and
 *    modifiers as committers or co-authors.
 *
 * 4. User Interface Attribution (Section 7(b)): Any works containing or
 *    derived from this material must maintain a visible credit or
 *    acknowledgment to the original author(s) within the application's
 *    user interface (e.g., in an "About" or "Credits" section).
 */

package app.morphe.patches.music.layout.visual

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.shared.layout.branding.installDynamicRvxSettingsIcon
import app.morphe.patches.music.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import app.morphe.patches.music.utils.patch.PatchList.VISUAL_PREFERENCES_ICONS_FOR_YOUTUBE_MUSIC
import app.morphe.patches.music.utils.settings.MUSIC_APPEARANCE
import app.morphe.patches.music.utils.settings.MUSIC_BACKUP
import app.morphe.patches.music.utils.settings.MUSIC_CAPTIONS
import app.morphe.patches.music.utils.settings.MUSIC_DOWNLOADS_CATEGORY
import app.morphe.patches.music.utils.settings.ResourceUtils.SETTINGS_HEADER_PATH
import app.morphe.patches.music.utils.settings.ResourceUtils.updatePatchStatus
import app.morphe.patches.music.utils.settings.settingsPatch
import app.morphe.patches.shared.misc.settings.DOWNLOADS_SCREEN
import app.morphe.patches.shared.misc.settings.KEY_ATTRIBUTE
import app.morphe.patches.shared.misc.settings.PRIVACY_SCREEN
import app.morphe.util.*
import app.morphe.util.Utils.trimIndentMultiline
import org.w3c.dom.Element

private const val DEFAULT_ICON = "extension"

private const val REGULAR_ICON_STYLE = "regular"
private const val BOLD_ICON_STYLE = "bold"
private const val BOLD_STOCK_ICON_STYLE = "bold_stock"

/** RVX settings menu icons that cannot be thickened with an outline. */
private val FIXED_WEIGHT_RVX_ICONS = setOf("rvx_letters_bold", "revanced_colored")

@Suppress("unused")
val visualPreferencesIconsPatch = resourcePatch(
    VISUAL_PREFERENCES_ICONS_FOR_YOUTUBE_MUSIC.title,
    VISUAL_PREFERENCES_ICONS_FOR_YOUTUBE_MUSIC.summary,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    dependsOn(settingsPatch)

    val settingsMenuIconOption = stringOption(
        key = "settingsMenuIcon",
        default = DEFAULT_ICON,
        values = mapOf(
            "Extension" to DEFAULT_ICON,
            "Gear" to "gear",
            "YT alt" to "yt_alt",
            "ReVanced" to "revanced",
            "ReVanced Colored" to "revanced_colored",
            "RVX Letters" to "rvx_letters",
            "RVX Letters Bold" to "rvx_letters_bold",
        ),
        title = "RVX settings menu icon",
        description = "The icon for the RVX settings menu.",
        required = true,
    )

    val applyToAll by booleanOption(
        key = "applyToAll",
        default = true,
        title = "Apply to all settings menu",
        description = """
            Add icons to the native settings entry and the RVX settings screens.

            True (default): also add icons to individual settings inside RVX sub-screens.

            False: icons only on parent screens. No sub-setting icons, regardless of Icon style.

            Managers can remember false. Set this option to true to include sub-setting icons.
            """.trimIndentMultiline(),
        required = true
    )

    val iconStyleOption = stringOption(
        key = "iconStyle",
        default = REGULAR_ICON_STYLE,
        values = mapOf(
            "Regular" to REGULAR_ICON_STYLE,
            "Bold" to BOLD_ICON_STYLE,
            "Bold (stock size)" to BOLD_STOCK_ICON_STYLE,
        ),
        title = "Icon style",
        description = "The icon weight and size. Sub-setting icons require Apply to all settings menu = true.",
        required = true,
    )

    execute {
        // Check patch options first.
        val selectedIconType = settingsMenuIconOption
            .underBarOrThrow()
        val iconStyle = iconStyleOption
            .lowerCaseOrThrow()
            .let { style -> if (style.startsWith("bold (stock")) BOLD_STOCK_ICON_STYLE else style }
        val useBoldIcons = iconStyle == BOLD_ICON_STYLE || iconStyle == BOLD_STOCK_ICON_STYLE
        val useStockIconSize = iconStyle == BOLD_STOCK_ICON_STYLE

        if (useBoldIcons) {
            makeSettingsToolbarIconsBold()
            copyResources(
                "music/visual/icons/bold",
                ResourceGroup("drawable", "revanced_toolbar_settings_shortcut_icon_bold.xml"),
            )
        }

        if (applyToAll == true) {
            preferenceKey.putAll(rvxPreferenceKey)
        }

        // region copy shared resources

        copyResourcesWithRename("music/visual/icons", preferenceKey)

        preferenceKey.filterValues { it !in preferenceKey }.keys.forEach { title ->
            val drawable = "res/drawable/${title}_icon.xml"
            if (useBoldIcons) makeBold(drawable)
            if (useStockIconSize) setStockPreferenceIconGeometry(drawable)
        }

        // endregion

        // region copy RVX settings menu icon

        val fallbackIconPath = "music/visual/icons/extension"
        val iconPath = "music/visual/icons/$selectedIconType"
        val resourceGroup = ResourceGroup(
            "drawable",
            "revanced_settings_icon.xml"
        )

        try {
            copyResources(iconPath, resourceGroup)
        } catch (_: Exception) {
            // Ignore if resource copy fails

            // Add a fallback extended icon
            // It's needed if someone provides custom path to icon(s) folder
            // but custom branding icons for Extended setting are predefined,
            // so it won't copy custom branding icon
            // and will raise an error without fallback icon
            copyResources(fallbackIconPath, resourceGroup)
        }

        // Fixed-weight letter icons and the colored logo retain their authored strokes.
        val settingsIconDrawable = "res/drawable/revanced_settings_icon.xml"
        if (useBoldIcons && selectedIconType !in FIXED_WEIGHT_RVX_ICONS) {
            makeBold(settingsIconDrawable)
        }
        if (useStockIconSize) {
            setStockPreferenceIconGeometry(settingsIconDrawable)
        }
        installIconRowLayouts(useStockIconSize)

        installDynamicRvxSettingsIcon("revanced_settings_icon")

        // endregion

        updatePatchStatus(VISUAL_PREFERENCES_ICONS_FOR_YOUTUBE_MUSIC)
    }
}

/** The row of the native settings list, which starts the icon box at the row padding. */
private const val HEADER_ICON_LAYOUT = "revanced_preference_header_icon"

/** The row of the RVX screens, which keeps the icon position of the framework row they used before. */
private const val RVX_ICON_LAYOUT = "revanced_preference_rvx_icon"

/** Music's own row start padding (`item_extra_extra_large_spacing`), which the RVX settings theme repeats. */
private const val ROW_PADDING_START_DP = 24

/** The framework row inflated by the RVX screens starts its icon frame 4 dp before the row padding. */
private const val FRAMEWORK_ICON_FRAME_PULL_DP = 4

/** YouTube's own settings row: a 24 dp icon, then 18 dp to the label. */
private const val STOCK_ICON_LABEL_GAP_DP = 18

/** A 48 dp icon box already holds about 18 dp of air beside its glyph, so the label needs only a thin gutter. */
private const val ICON_BOX_LABEL_GAP_DP = 3

internal data class IconRowGeometry(val paddingStartDp: Int, val titleInsetDp: Int, val iconSizeDp: Int)

/**
 * Music's native row keeps the label 80 dp from the row start whatever the icon size, which leaves a 26 dp
 * (regular, bold) to 35 dp (stock size) gap after the glyph, against 19 dp in YouTube's settings.
 * The icon box stays where it is, and the label follows it after [STOCK_ICON_LABEL_GAP_DP] or
 * [ICON_BOX_LABEL_GAP_DP].
 */
internal fun iconRowGeometry(stockIconSize: Boolean, rvxRow: Boolean): IconRowGeometry {
    val iconSizeDp = if (stockIconSize) STOCK_PREFERENCE_ICON_SIZE_DP else DEFAULT_PREFERENCE_ICON_SIZE_DP
    val labelGapDp = if (stockIconSize) STOCK_ICON_LABEL_GAP_DP else ICON_BOX_LABEL_GAP_DP

    val keepsFrameworkIconPosition = rvxRow && !stockIconSize
    val paddingStartDp =
        if (keepsFrameworkIconPosition) ROW_PADDING_START_DP - FRAMEWORK_ICON_FRAME_PULL_DP else ROW_PADDING_START_DP

    return IconRowGeometry(paddingStartDp, paddingStartDp + iconSizeDp + labelGapDp, iconSizeDp)
}

/**
 * Both rows are installed for every icon style. The 48 dp icons of the regular and bold styles keep the app's own
 * icon view, which draws them (and any launcher icon of the RVX entry) as before; only the stock-size style fixes
 * the 24 dp view and tells the RVX icon about it.
 */
private fun ResourcePatchContext.installIconRowLayouts(stockIconSize: Boolean) {
    val header = iconRowGeometry(stockIconSize, rvxRow = false)
    val rvx = iconRowGeometry(stockIconSize, rvxRow = true)

    val installed = installPreferenceIconLayout(
        layoutName = HEADER_ICON_LAYOUT,
        paddingStartDp = header.paddingStartDp,
        titleInsetDp = header.titleInsetDp,
        iconSizeDp = header.iconSizeDp,
        keepAppIconView = !stockIconSize,
    ) && installPreferenceIconLayout(
        layoutName = RVX_ICON_LAYOUT,
        paddingStartDp = rvx.paddingStartDp,
        titleInsetDp = rvx.titleInsetDp,
        iconSizeDp = rvx.iconSizeDp,
        keepAppIconView = !stockIconSize,
    )

    if (installed && stockIconSize) addStockPreferenceIconSizeDimen()
}

/** Rows under the RVX entry are RVX rows; the entry itself and the native headers use the native row. */
private fun ResourcePatchContext.setIconRowLayout(node: Element) {
    var parent = node.parentNode
    while (parent is Element) {
        if (parent.getAttribute("android:key") == "revanced_settings") {
            setPreferenceIconLayout(node, RVX_ICON_LAYOUT)
            return
        }
        parent = parent.parentNode
    }

    setPreferenceIconLayout(node, HEADER_ICON_LAYOUT)
}

/** Apply icons after all settings finalizers have added their preferences, before the searchable copy. */
internal fun ResourcePatchContext.applyVisualPreferenceIcons() {
    document(SETTINGS_HEADER_PATH).use { document ->
        document.doRecursively loop@{ node ->
            if (node !is Element) return@loop

            node.getAttributeNode("android:key")
                ?.textContent
                ?.removePrefix("@string/")
                ?.let { title ->
                    val drawableName = when (title) {
                        in preferenceKey.keys -> resolvePreferenceIcon(title)

                        // Add custom RVX settings menu icon
                        in intentKey -> intentIcon[title]
                        else -> null
                    }

                    drawableName?.let {
                        node.setAttribute("android:icon", "@drawable/$it")
                    }
                }

            setIconRowLayout(node)
        }
    }

    warnMissingPreferenceIcons(SETTINGS_HEADER_PATH)
}

private val sectionScreenIcons = mapOf(
    MUSIC_APPEARANCE to "morphe_dark_theme",
    MUSIC_BACKUP to "revanced_settings_import_export",
    MUSIC_CAPTIONS to "revanced_disable_auto_captions",
    MUSIC_DOWNLOADS_CATEGORY to "settings_header_downloads_and_storage",
    DOWNLOADS_SCREEN to "settings_header_downloads_and_storage",
    PRIVACY_SCREEN to "settings_header_privacy_and_location",
    "revanced_preference_screen_navigation" to "revanced_preference_screen_navigation",
    "revanced_preference_screen_player" to "revanced_preference_screen_player",
)

/** Decorate screens created after the stock XML has already had its icons applied. */
internal fun ResourcePatchContext.applySectionScreenIcons(root: Element) {
    root.doRecursively { node ->
        if (node !is Element || node.tagName != "PreferenceScreen" || node.hasAttribute("android:icon")) {
            return@doRecursively
        }
        val iconKey = sectionScreenIcons[node.getAttribute(KEY_ATTRIBUTE)] ?: return@doRecursively
        node.setAttribute("android:icon", "@drawable/${resolvePreferenceIcon(iconKey)}")
        setPreferenceIconLayout(node, RVX_ICON_LAYOUT)
    }
}

private fun ResourcePatchContext.resolvePreferenceIcon(title: String): String {
    var iconTitle = title
    val visitedTitles = mutableSetOf<String>()

    while (true) {
        check(visitedTitles.add(iconTitle)) {
            "Missing icon or cyclic preference mapping for $title: $iconTitle"
        }

        val pathData = preferenceKey[iconTitle]
        check(pathData != null) {
            "Missing icon or cyclic preference mapping for $title: $iconTitle"
        }

        if (pathData.isIconPathData()) break

        iconTitle = pathData
    }

    check(get("res/drawable/${iconTitle}_icon.xml").exists()) {
        "Missing icon or cyclic preference mapping for $title: $iconTitle"
    }

    return "${iconTitle}_icon"
}

private fun String.isIconPathData(): Boolean {
    val command = firstOrNull()
    val coordinate = getOrNull(1) ?: return false

    return (command == 'M' || command == 'm') &&
        (coordinate.isWhitespace() || coordinate.isDigit() || coordinate in "+-.")
}

private var preferenceKey = mutableMapOf(
    // YouTube settings
    "pref_key_parent_tools" to "M 677.462 535.154 Q 645.289 535.154 622.645 512.509 Q 600 489.865 600 457.692 Q 600 425.52 622.768 402.875 Q 645.535 380.231 677.077 380.231 Q 709.634 380.231 731.894 402.999 Q 754.154 425.766 754.154 457.308 Q 754.154 489.865 731.894 512.509 Q 709.634 535.154 677.462 535.154 Z M 498.769 744.616 L 498.769 710.539 Q 498.769 691.462 507.333 677.169 Q 515.897 662.877 532.308 656 Q 566.333 640.077 602.359 632.231 Q 638.385 624.385 677.462 624.385 Q 714.98 624.385 751.067 632.115 Q 787.154 639.846 822.615 656 Q 838.192 662.923 846.789 677.192 Q 855.385 691.462 855.385 710.539 L 855.385 744.616 L 498.769 744.616 Z M 384.615 455.154 Q 335.115 455.154 302.173 422.212 Q 269.231 389.269 269.231 339.385 Q 269.231 289.5 302.173 256.942 Q 335.115 224.384 384.615 224.384 Q 434.116 224.384 467.058 256.942 Q 500 289.5 500 339.385 Q 500 389.269 467.058 422.212 Q 434.116 455.154 384.615 455.154 Z M 384.615 339.769 Z M 104.615 744.616 L 104.615 686.769 Q 104.615 660.817 118.923 639.062 Q 133.231 617.308 159.205 606.923 Q 216.538 580.769 271.851 567.308 Q 327.164 553.846 384.315 553.846 Q 407.385 553.846 427 554.923 Q 446.616 556 467.923 559.692 Q 461.327 565.904 454.731 573.269 Q 448.135 580.635 441.539 586.846 Q 428.539 586 414.308 585.308 Q 400.077 584.615 384.615 584.615 Q 331.042 584.615 278.79 595.346 Q 226.539 606.077 173.538 634 Q 158.769 641.769 147.077 655.616 Q 135.385 669.462 135.385 686.769 L 135.385 713.846 L 397.231 713.846 L 397.231 744.616 L 104.615 744.616 Z M 397.231 713.846 Z M 384.615 424.385 Q 420.539 424.385 444.885 400.038 Q 469.231 375.692 469.231 339.769 Q 469.231 303.846 444.885 279.5 Q 420.539 255.154 384.615 255.154 Q 348.692 255.154 324.346 279.5 Q 300 303.846 300 339.769 Q 300 375.692 324.346 400.038 Q 348.692 424.385 384.615 424.385 Z",
    "settings_header_general" to "M 702.308 766.923 Q 652.877 766.923 618.746 732.793 Q 584.615 698.662 584.615 649.231 Q 584.615 599.8 618.746 565.669 Q 652.877 531.538 702.308 531.538 Q 751.739 531.538 785.869 565.669 Q 820 599.8 820 649.231 Q 820 698.662 785.869 732.793 Q 751.739 766.923 702.308 766.923 Z M 702.121 736.154 Q 738.769 736.154 764 711.11 Q 789.231 686.065 789.231 649.417 Q 789.231 612.769 764.187 587.539 Q 739.142 562.308 702.494 562.308 Q 665.846 562.308 640.615 587.352 Q 615.385 612.396 615.385 649.044 Q 615.385 685.692 640.429 710.923 Q 665.473 736.154 702.121 736.154 Z M 181.538 664.616 L 181.538 633.846 L 489.231 633.846 L 489.231 664.616 L 181.538 664.616 Z M 257.692 428.462 Q 208.261 428.462 174.131 394.331 Q 140 360.2 140 310.769 Q 140 261.338 174.131 227.207 Q 208.261 193.077 257.692 193.077 Q 307.123 193.077 341.254 227.207 Q 375.385 261.338 375.385 310.769 Q 375.385 360.2 341.254 394.331 Q 307.123 428.462 257.692 428.462 Z M 257.506 397.692 Q 294.154 397.692 319.385 372.648 Q 344.615 347.604 344.615 310.956 Q 344.615 274.308 319.571 249.077 Q 294.527 223.846 257.879 223.846 Q 221.231 223.846 196 248.89 Q 170.769 273.935 170.769 310.583 Q 170.769 347.231 195.813 372.461 Q 220.858 397.692 257.506 397.692 Z M 470.769 326.154 L 470.769 295.384 L 778.462 295.384 L 778.462 326.154 L 470.769 326.154 Z M 702.308 649.231 Z M 257.692 310.769 Z",
    "settings_header_playback" to "M 404.615 615.077 L 404.615 344.923 L 615.077 480 L 404.615 615.077 Z M 483.154 880 Q 360.615 880 264.077 816.962 Q 167.538 753.923 110.769 637.616 L 110.769 799.769 L 79.999 799.769 L 79.999 584.615 L 293.385 584.615 L 293.385 615.385 L 134.769 615.385 Q 183.308 724.231 276 786.731 Q 368.692 849.231 483.154 849.231 Q 604.923 849.231 701.154 776.423 Q 797.385 703.615 832.308 586.308 L 862.846 592.385 Q 826 721.462 721.346 800.731 Q 616.692 880.001 483.154 880.001 Z M 82 440 Q 89.769 377.385 110.154 328.423 Q 130.538 279.461 169.692 227.461 L 192.692 248.923 Q 159.231 293.154 140.923 336.615 Q 122.615 380.077 112.769 440 L 81.999 440 Z M 248.692 193.692 L 227.461 170.461 Q 276.077 132.615 330.154 111.077 Q 384.231 89.538 441.231 83.538 L 441.231 114.308 Q 392.308 119.308 343.308 139.038 Q 294.308 158.769 248.692 193.692 Z M 709.769 193.692 Q 671.692 161.538 619.769 140.038 Q 567.846 118.538 520 114.308 L 520 83.538 Q 578 88.769 631.192 111.077 Q 684.385 133.384 731.769 171.231 L 709.769 193.692 Z M 845.692 440 Q 839.154 385.154 818.462 336.615 Q 797.769 288.077 763.308 248.461 L 785.308 226 Q 824.385 273.077 847.539 327.115 Q 870.693 381.154 876.462 440 L 845.692 440 Z",
    "settings_header_data_saving" to "M 120 840 L 840 120 L 840 840 L 120 840 Z M 374.462 809.231 L 809.231 809.231 L 809.231 194 L 374.462 628.769 L 374.462 809.231 Z",
    "settings_header_downloads_and_storage" to "M 480 626.231 L 341.615 487.846 L 363.846 466.384 L 464.615 566.384 L 464.615 200 L 495.385 200 L 495.385 566.384 L 596.154 466.384 L 618.385 487.846 L 480 626.231 Z M 255.384 760 Q 232.327 760 216.163 743.837 Q 200 727.673 200 704.616 L 200 597 L 230.769 597 L 230.769 704.616 Q 230.769 713.846 238.461 721.539 Q 246.154 729.231 255.384 729.231 L 704.616 729.231 Q 713.846 729.231 721.539 721.539 Q 729.231 713.846 729.231 704.616 L 729.231 597 L 760 597 L 760 704.616 Q 760 727.673 743.837 743.837 Q 727.673 760 704.616 760 L 255.384 760 Z",
    "settings_header_notifications" to "M 480 110.637 C 503.342 110.637 526.948 118.334 545.21 134.566 C 559.895 147.619 565.836 169.565 569.429 192.157 C 569.55 192.92 570.033 193.577 570.724 193.922 C 664.837 240.915 727.01 334.636 731.968 440.032 C 731.973 440.292 731.973 440.553 731.967 440.813 L 731.966 440.868 L 731.966 556.277 C 731.966 556.376 731.973 556.474 731.985 556.572 C 737.419 600.34 763.117 638.959 801.51 660.701 L 801.513 660.703 C 804.818 662.568 807.413 665.477 808.891 668.973 C 810.369 672.469 810.647 676.358 809.681 680.029 C 808.716 683.7 806.56 686.949 803.553 689.265 C 800.547 691.581 796.856 692.837 793.06 692.834 L 616.963 692.834 C 615.641 692.834 614.569 693.906 614.569 695.228 L 614.569 714.794 C 614.569 758.043 597.701 792.906 572.113 815.651 C 546.511 838.408 513.123 849.363 480 849.363 C 446.877 849.363 413.489 838.408 387.886 815.651 C 362.299 792.906 345.431 758.043 345.431 714.794 L 345.431 695.228 C 345.431 693.906 344.359 692.834 343.037 692.834 L 166.939 692.834 C 163.144 692.837 159.453 691.581 156.447 689.265 C 153.44 686.949 151.284 683.7 150.319 680.029 C 149.353 676.358 149.631 672.469 151.109 668.973 C 152.587 665.477 155.182 662.568 158.487 660.703 L 158.49 660.701 C 196.883 638.959 222.581 600.34 228.015 556.572 C 228.027 556.474 228.034 556.376 228.034 556.277 L 228.034 440.868 L 228.033 440.813 C 228.027 440.557 228.027 440.3 228.032 440.044 C 232.99 334.636 295.163 240.915 389.276 193.922 C 389.967 193.577 390.45 192.92 390.571 192.157 C 394.164 169.565 400.105 147.619 414.79 134.566 C 433.052 118.334 456.658 110.637 480 110.637 Z M 382.169 692.834 C 380.847 692.834 379.775 693.906 379.775 695.228 L 379.775 714.794 C 379.775 749.88 392.271 773.657 410.693 790.032 C 429.095 806.391 454.408 815.019 480 815.019 C 505.592 815.019 530.904 806.391 549.307 790.032 C 567.729 773.657 580.225 749.88 580.225 714.794 L 580.225 695.228 C 580.225 693.906 579.153 692.834 577.831 692.834 L 382.169 692.834 Z M 480 144.981 C 464.185 144.981 448.654 150.355 437.597 160.184 C 426.679 169.889 419.131 183.597 418.913 205.112 C 418.719 205.305 416.576 213.129 415.062 215.629 C 413.564 218.102 411.466 220.157 408.964 221.602 C 323.136 262.226 266.834 346.824 262.382 441.673 L 262.379 441.785 L 262.379 558.259 C 262.377 558.953 262.331 559.646 262.244 560.335 L 262.243 560.346 C 257.801 597.047 238.68 627.966 214.175 654.47 C 213.53 655.168 213.359 656.183 213.74 657.054 C 214.121 657.925 214.982 658.489 215.933 658.489 L 744.067 658.489 C 745.018 658.489 745.879 657.926 746.26 657.054 C 746.641 656.183 746.47 655.168 745.825 654.47 C 721.321 627.966 702.2 597.047 697.757 560.346 L 697.756 560.335 C 697.669 559.646 697.624 558.953 697.622 558.259 L 697.622 441.785 L 697.619 441.673 C 693.165 346.792 636.826 262.169 550.957 221.565 L 550.953 221.563 C 548.011 220.179 545.522 217.988 543.778 215.245 C 542.032 212.502 541.101 209.319 541.092 206.069 C 541.09 184.002 533.482 170.032 522.404 160.185 C 511.346 150.355 495.816 144.981 480 144.981 Z",
    "settings_header_privacy_and_location" to "M 684.729 684.615 Q 710.29 684.615 728.184 666.249 Q 746.077 647.882 746.077 622.905 Q 746.077 597.928 727.959 579.81 Q 709.842 561.692 684.864 561.692 Q 659.887 561.692 641.52 579.493 Q 623.154 597.294 623.154 622.724 Q 623.154 648.154 641.481 666.385 Q 659.808 684.615 684.729 684.615 Z M 684.115 806.539 Q 716.846 806.539 743.462 792.923 Q 770.077 779.308 787.539 754.077 Q 763.077 740.077 737.615 733.077 Q 712.153 726.077 684.654 726.077 Q 657.155 726.077 631.154 733.077 Q 605.154 740.077 581.692 754.077 Q 599.154 779.308 625.269 792.923 Q 651.385 806.539 684.115 806.539 Z M 480 838.462 Q 360.461 803.385 280.231 693.5 Q 200 583.615 200 441.077 L 200 227.461 L 480 122.846 L 760 227.461 L 760 473.615 Q 752.923 471.231 744.231 468.423 Q 735.539 465.615 729.231 464.385 L 729.231 247.923 L 480 156.538 L 230.769 247.923 L 230.769 441.077 Q 230.769 514 253.731 576.077 Q 276.692 638.154 314.308 686.654 Q 351.923 735.154 399.077 767.538 Q 446.231 799.923 495.385 812.385 L 497.692 811.615 Q 500.615 814.385 504.923 819.385 Q 509.231 824.385 511.846 827 Q 503.615 831.231 495.538 833.731 Q 487.462 836.231 480 838.462 Z M 685.947 840 Q 621.893 840 576.908 794.885 Q 531.923 749.769 531.923 686.077 Q 531.923 621.242 576.898 576.082 Q 621.873 530.923 686.447 530.923 Q 750 530.923 795.116 576.082 Q 840.231 621.242 840.231 686.077 Q 840.231 749.769 795.116 794.885 Q 750 840 685.947 840 Z M 480 484.077 Z",
    "settings_header_recommendations" to "M 154.549 522.836 C 141.802 522.76 130.526 518.188 121.587 509.249 C 112.648 500.31 108.076 489.034 108 476.288 L 108 275.82 C 108.018 272.336 108.684 268.793 109.932 265.561 C 111.233 262.309 113.607 258.829 116.76 255.527 L 265.165 107.122 L 266.577 108.636 L 277.46 120.297 C 279.338 122.448 281.014 124.528 282.445 126.484 C 283.964 128.61 284.859 130.909 284.935 132.787 L 284.935 138.502 L 256.798 261.445 L 415.652 261.445 C 429.902 261.515 442.178 266.323 451.606 275.751 C 461.035 285.18 465.843 297.458 465.913 311.705 L 465.913 319.564 C 465.909 323.12 465.613 326.217 465.055 328.622 C 464.496 330.97 463.687 333.457 462.714 335.834 L 390.388 502.885 C 387.809 508.903 383.763 513.903 378.598 517.459 C 373.355 520.95 366.752 522.8 359.348 522.836 Z M 362.98 494.087 L 437.164 321.379 L 437.164 307.993 C 437.232 302.584 435.671 298.552 432.187 295.183 C 428.817 291.698 424.775 290.126 419.364 290.194 L 221.183 290.194 L 248.351 164.585 L 136.749 276.953 L 136.749 476.288 C 136.683 481.703 138.242 485.735 141.725 489.098 C 145.09 492.582 149.134 494.153 154.549 494.087 Z M 693.423 851.364 L 682.539 839.702 C 680.643 837.526 679.027 835.383 677.78 833.395 C 676.49 831.279 675.74 829.041 675.684 827.212 L 675.684 821.502 L 703.214 698.555 L 544.349 698.555 C 530.097 698.485 517.82 693.676 508.393 684.249 C 498.966 674.822 494.157 662.544 494.087 648.294 L 494.087 640.436 C 494.091 636.88 494.387 633.783 494.945 631.377 C 495.503 629.029 496.313 626.546 497.287 624.168 L 569.608 456.505 C 572.092 450.522 576.136 445.614 581.374 442.232 C 586.659 438.938 593.264 437.196 600.652 437.164 L 805.451 437.164 C 818.198 437.24 829.474 441.812 838.413 450.751 C 847.352 459.69 851.924 470.966 852 483.712 L 852 684.18 C 851.982 687.665 851.316 691.206 850.067 694.439 C 848.767 697.69 846.393 701.171 843.24 704.473 L 694.835 852.878 Z M 597.018 465.913 L 522.836 638.002 L 522.836 652.007 C 522.768 657.416 524.329 661.448 527.813 664.817 C 531.183 668.302 535.225 669.874 540.636 669.806 L 739.451 669.806 L 711.693 794.779 L 823.251 683.042 L 823.251 483.711 C 823.319 478.302 821.758 474.27 818.273 470.901 C 814.904 467.416 810.862 465.844 805.451 465.913 Z",
    "settings_header_paid_memberships" to "M 395.77 531.08 L 427.92 427.31 L 344.46 367.46 L 447.17 367.46 L 480 260 L 511.83 367.46 L 615.54 367.46 L 532.85 427.31 L 564 531.08 L 480 467 L 395.77 531.08 Z M 281.69 858.46 L 281.69 596.77 Q 240.54 557.46 220.27 506.08 Q 200 454.69 200 400 Q 200 282.46 281.23 201.23 Q 362.46 120 480 120 Q 597.54 120 678.77 201.23 Q 760 282.46 760 400 Q 760 454.69 739.73 506.08 Q 719.46 557.46 678.31 596.77 L 678.31 858.46 L 480 798.67 L 281.69 858.46 Z M 479.91 649.23 Q 584.38 649.23 656.81 576.9 Q 729.23 504.57 729.23 400.09 Q 729.23 295.62 656.9 223.19 Q 584.57 150.77 480.09 150.77 Q 375.62 150.77 303.19 223.1 Q 230.77 295.43 230.77 399.91 Q 230.77 504.38 303.1 576.81 Q 375.43 649.23 479.91 649.23 Z M 312.46 817.54 L 480 766.38 L 647.54 817.54 L 647.54 622.69 Q 611.38 651.69 568.08 665.85 Q 524.77 680 480 680 Q 435.23 680 391.92 665.85 Q 348.62 651.69 312.46 622.69 L 312.46 817.54 Z M 480 720 Z",
    "settings_header_about_youtube_music" to "M 466.077 660 L 496.846 660 L 496.846 440 L 466.077 440 L 466.077 660 Z M 479.982 386 Q 489 386 495.231 380.069 Q 501.462 374.138 501.462 364.769 Q 501.462 355.319 495.248 349.198 Q 489.035 343.077 480.018 343.077 Q 470.231 343.077 464.385 349.198 Q 458.538 355.319 458.538 364.769 Q 458.538 374.138 464.752 380.069 Q 470.965 386 479.982 386 Z M 480.4 840 Q 405.224 840 340.106 811.661 Q 274.987 783.321 225.859 734.239 Q 176.732 685.157 148.366 620.026 Q 120 554.894 120 479.634 Q 120 405.143 148.339 339.565 Q 176.679 273.987 225.761 225.359 Q 274.843 176.732 339.974 148.366 Q 405.106 120 480.366 120 Q 554.857 120 620.435 148.339 Q 686.013 176.679 734.641 225.261 Q 783.268 273.843 811.634 339.518 Q 840 405.194 840 479.6 Q 840 554.776 811.661 619.894 Q 783.321 685.013 734.739 733.956 Q 686.157 782.9 620.482 811.45 Q 554.806 840 480.4 840 Z M 480.5 809.231 Q 617.385 809.231 713.308 713.192 Q 809.231 617.154 809.231 479.5 Q 809.231 342.615 713.495 246.692 Q 617.76 150.769 480 150.769 Q 342.846 150.769 246.808 246.505 Q 150.769 342.24 150.769 480 Q 150.769 617.154 246.808 713.192 Q 342.846 809.231 480.5 809.231 Z M 480 480 Z",

    // RVX settings
    "revanced_preference_screen_account" to "M 480 455.154 Q 430.5 455.154 397.558 422.212 Q 364.615 389.269 364.615 339.385 Q 364.615 289.5 397.558 256.942 Q 430.5 224.384 480 224.384 Q 529.5 224.384 562.443 256.942 Q 595.385 289.5 595.385 339.385 Q 595.385 389.269 562.443 422.212 Q 529.5 455.154 480 455.154 Z M 200 744.616 L 200 686.769 Q 200 660.308 215.154 639.462 Q 230.307 618.615 254.923 606.923 Q 314.231 580.769 369.938 567.308 Q 425.645 553.846 479.976 553.846 Q 534.308 553.846 589.923 567.423 Q 645.539 581 704.425 607.274 Q 729.872 618.771 744.936 639.54 Q 760 660.308 760 686.769 L 760 744.616 L 200 744.616 Z M 230.769 713.846 L 729.231 713.846 L 729.231 686.769 Q 729.231 671.539 718.962 657.423 Q 708.692 643.308 690.846 634 Q 636.846 607.615 585.241 596.115 Q 533.636 584.615 480 584.615 Q 426.364 584.615 374.144 596.115 Q 321.923 607.615 268.923 634 Q 251.077 643.308 240.923 657.423 Q 230.769 671.539 230.769 686.769 L 230.769 713.846 Z M 480 424.385 Q 515.923 424.385 540.269 400.038 Q 564.615 375.692 564.615 339.769 Q 564.615 303.846 540.269 279.5 Q 515.923 255.154 480 255.154 Q 444.077 255.154 419.731 279.5 Q 395.385 303.846 395.385 339.769 Q 395.385 375.692 419.731 400.038 Q 444.077 424.385 480 424.385 Z M 480 339.769 Z M 480 713.846 Z",
    "revanced_preference_screen_action_bar" to "M 258.308 662.923 L 701.692 662.923 L 701.692 589.461 L 258.308 589.461 L 258.308 662.923 Z M 175.384 760 Q 152.327 760 136.163 743.837 Q 120 727.673 120 704.616 L 120 255.384 Q 120 232.327 136.163 216.163 Q 152.327 200 175.384 200 L 784.616 200 Q 807.673 200 823.837 216.163 Q 840 232.327 840 255.384 L 840 704.616 Q 840 727.673 823.837 743.837 Q 807.673 760 784.616 760 L 175.384 760 Z M 175.384 729.231 L 784.616 729.231 Q 793.846 729.231 801.539 721.539 Q 809.231 713.846 809.231 704.616 L 809.231 255.384 Q 809.231 246.154 801.539 238.461 Q 793.846 230.769 784.616 230.769 L 175.384 230.769 Q 166.154 230.769 158.461 238.461 Q 150.769 246.154 150.769 255.384 L 150.769 704.616 Q 150.769 713.846 158.461 721.539 Q 166.154 729.231 175.384 729.231 Z M 150.769 729.231 L 150.769 230.769 L 150.769 729.231 Z",
    "revanced_preference_screen_ads" to "M 721.539 495.385 L 721.539 464.615 L 846.154 464.615 L 846.154 495.385 L 721.539 495.385 Z M 766.154 758.462 L 665.923 683.846 L 685 659.692 L 785.231 734.308 L 766.154 758.462 Z M 683.385 297 L 664.308 272.846 L 763.077 198.461 L 782.154 222.615 L 683.385 297 Z M 224.615 718.462 L 224.615 566.154 L 169.231 566.154 Q 146.788 566.154 130.317 549.683 Q 113.846 533.212 113.846 510.769 L 113.846 449.231 Q 113.846 426.788 130.317 410.317 Q 146.788 393.846 169.231 393.846 L 327.692 393.846 L 486.154 300 L 486.154 660 L 327.692 566.154 L 255.385 566.154 L 255.385 718.462 L 224.615 718.462 Z M 455.385 605.539 L 455.385 354.461 L 336 424.615 L 169.231 424.615 Q 160 424.615 152.308 432.308 Q 144.615 440 144.615 449.231 L 144.615 510.769 Q 144.615 520 152.308 527.692 Q 160 535.385 169.231 535.385 L 336 535.385 L 455.385 605.539 Z M 556.923 595.539 L 556.923 364.461 Q 577 383.077 589.269 413.346 Q 601.539 443.615 601.539 480 Q 601.539 516.385 589.269 546.654 Q 577 576.923 556.923 595.539 Z M 300 480 Z",
    // Material Symbols: video_library.
    "revanced_preference_screen_feed" to
        "M460,543.08L683.08,400L460,256.92L460,543.08ZM324.62,680Q297,680 278.5,661.5Q260,643 260,615.38" +
        "L260,184.62Q260,157 278.5,138.5Q297,120 324.62,120L755.38,120Q783,120 801.5,138.5Q820,157 820,184.62" +
        "L820,615.38Q820,643 801.5,661.5Q783,680 755.38,680L324.62,680ZM324.62,640L755.38,640" +
        "Q764.62,640 772.31,632.31Q780,624.62 780,615.38L780,184.62Q780,175.38 772.31,167.69" +
        "Q764.62,160 755.38,160L324.62,160Q315.38,160 307.69,167.69Q300,175.38 300,184.62L300,615.38" +
        "Q300,624.62 307.69,632.31Q315.38,640 324.62,640ZM204.62,800Q177,800 158.5,781.5Q140,763 140,735.39" +
        "L140,264.62L180,264.62L180,735.39Q180,744.62 187.69,752.31Q195.38,760 204.62,760L675.38,760" +
        "L675.38,800L204.62,800ZM300,160L300,160Q300,160 300,166.92Q300,173.85 300,184.62L300,615.38" +
        "Q300,626.15 300,633.08Q300,640 300,640L300,640Q300,640 300,633.08Q300,626.15 300,615.38L300,184.62" +
        "Q300,173.85 300,166.92Q300,160 300,160Z",
    "revanced_preference_screen_flyout" to "M 392.385 741.231 L 392.385 710.461 L 800 710.461 L 800 741.231 L 392.385 741.231 Z M 392.385 495.385 L 392.385 464.615 L 800 464.615 L 800 495.385 L 392.385 495.385 Z M 392.385 249.308 L 392.385 218.538 L 800 218.538 L 800 249.308 L 392.385 249.308 Z M 208.299 772.846 Q 188.209 772.846 174.22 759.063 Q 160.231 745.279 160.231 725.577 Q 160.231 705.875 174.13 691.976 Q 188.029 678.077 207.731 678.077 Q 227.433 678.077 241.216 692.451 Q 255 706.825 255 726.462 Q 255 745.273 241.282 759.06 Q 227.563 772.846 208.299 772.846 Z M 208.299 527 Q 188.209 527 174.22 512.92 Q 160.231 498.839 160.231 480 Q 160.231 461.161 174.377 447.08 Q 188.523 433 208.387 433 Q 227.427 433 241.213 447.08 Q 255 461.161 255 480 Q 255 498.839 241.282 512.92 Q 227.563 527 208.299 527 Z M 207.231 280.923 Q 188.391 280.923 174.311 266.843 Q 160.231 252.763 160.231 233.923 Q 160.231 215.084 174.311 201.003 Q 188.391 186.923 207.615 186.923 Q 226.839 186.923 240.92 201.003 Q 255 215.084 255 233.923 Q 255 252.763 240.968 266.843 Q 226.936 280.923 207.231 280.923 Z",
    "revanced_preference_screen_general" to "settings_header_general",
    "revanced_settings_shortcut" to "revanced_preference_screen_settings",
    "revanced_preference_screen_navigation" to "M 160 640 L 160 320 L 800 320 L 800 466.154 L 769.231 466.154 L 769.231 350.769 L 190.769 350.769 L 190.769 609.231 L 601.538 609.231 L 601.538 640 L 160 640 Z M 190.769 609.231 L 190.769 350.769 L 190.769 609.231 Z M 871.692 758.308 L 718.462 605.308 L 718.462 740 L 687.692 740 L 687.692 552.308 L 875.385 552.308 L 875.385 583.077 L 740.462 583.077 L 892.923 737.077 L 871.692 758.308 Z",
    "revanced_preference_screen_player" to "M 401.461 618.462 L 618.462 480 L 401.461 341.538 L 401.461 618.462 Z M 480.134 840 Q 405.692 840 340.34 811.661 Q 274.987 783.321 225.859 734.239 Q 176.732 685.157 148.366 619.866 Q 120 554.575 120 480.134 Q 120 405.461 148.339 339.724 Q 176.679 273.987 225.761 225.359 Q 274.843 176.732 340.134 148.366 Q 405.425 120 479.866 120 Q 554.539 120 620.276 148.339 Q 686.013 176.679 734.641 225.261 Q 783.268 273.843 811.634 339.518 Q 840 405.194 840 479.866 Q 840 554.308 811.661 619.66 Q 783.321 685.013 734.739 734.141 Q 686.157 783.268 620.482 811.634 Q 554.806 840 480.134 840 Z M 480 809.231 Q 617.385 809.231 713.308 713.192 Q 809.231 617.154 809.231 480 Q 809.231 342.615 713.308 246.692 Q 617.385 150.769 480 150.769 Q 342.846 150.769 246.808 246.692 Q 150.769 342.615 150.769 480 Q 150.769 617.154 246.808 713.192 Q 342.846 809.231 480 809.231 Z M 480 480 Z",
    "revanced_preference_screen_settings" to "M 413.38 840 L 397.23 725.54 Q 375.15 718.54 348.77 703.85 Q 322.38 689.15 304.08 672.31 L 198.38 720.15 L 131.54 601.54 L 225.69 531.77 Q 223.69 519.69 222.42 506.27 Q 221.15 492.85 221.15 480.77 Q 221.15 469.46 222.42 456.04 Q 223.69 442.62 225.69 428.23 L 131.54 357.69 L 198.38 241.38 L 303.31 287.69 Q 323.92 270.85 348.77 256.54 Q 373.62 242.23 396.46 235.46 L 413.38 120 L 546.62 120 L 562.77 235.23 Q 587.92 244.54 610.58 257.19 Q 633.23 269.85 653.62 287.69 L 762.38 241.38 L 828.46 357.69 L 731.23 429.31 Q 734.77 443.15 735.65 455.81 Q 736.54 468.46 736.54 480 Q 736.54 490.77 735.27 503.31 Q 734 515.85 731.23 531.23 L 827.69 601.54 L 760.85 720.15 L 653.62 671.54 Q 632.23 689.92 609.42 703.96 Q 586.62 718 562.77 724.77 L 546.62 840 L 413.38 840 Z M 438.31 809.23 L 520.92 809.23 L 535.69 698 Q 566.38 690 592.04 675.31 Q 617.69 660.62 644 635.85 L 746.92 680.31 L 786.92 610.62 L 696 543.15 Q 700 524.62 702.12 509.65 Q 704.23 494.69 704.23 480 Q 704.23 463.77 702.23 449.58 Q 700.23 435.38 696 418.38 L 788.46 349.38 L 748.46 279.69 L 643.23 324.15 Q 624.08 302.77 593.54 284.12 Q 563 265.46 534.92 262 L 521.69 150.77 L 438.31 150.77 L 425.85 261.23 Q 393.38 267.46 366.96 282.54 Q 340.54 297.62 315.23 323.38 L 211.54 279.69 L 171.54 349.38 L 262.46 416.08 Q 257.69 430.77 255.58 446.88 Q 253.46 463 253.46 480.77 Q 253.46 497 255.58 512.35 Q 257.69 527.69 261.69 543.15 L 171.54 610.62 L 211.54 680.31 L 314.46 636.62 Q 338.46 661.38 365.27 676.08 Q 392.08 690.77 425.08 698.77 L 438.31 809.23 Z M 477.69 575.38 Q 517.85 575.38 545.46 547.77 Q 573.08 520.15 573.08 480 Q 573.08 439.85 545.46 412.23 Q 517.85 384.62 477.69 384.62 Q 438.31 384.62 410.31 412.23 Q 382.31 439.85 382.31 480 Q 382.31 520.15 410.31 547.77 Q 438.31 575.38 477.69 575.38 Z M 480 480 Z",
    "revanced_preference_screen_video" to "M 443.231 546.231 L 657.077 409.231 L 443.231 272.231 L 443.231 546.231 Z M 296.923 698.462 Q 273.865 698.462 257.702 682.298 Q 241.538 666.135 241.538 643.077 L 241.538 175.384 Q 241.538 152.327 257.702 136.163 Q 273.865 120 296.923 120 L 764.616 120 Q 787.673 120 803.837 136.163 Q 820 152.327 820 175.384 L 820 643.077 Q 820 666.135 803.837 682.298 Q 787.673 698.462 764.616 698.462 L 296.923 698.462 Z M 296.923 667.693 L 764.616 667.693 Q 773.846 667.693 781.539 660 Q 789.231 652.308 789.231 643.077 L 789.231 175.384 Q 789.231 166.154 781.539 158.461 Q 773.846 150.769 764.616 150.769 L 296.923 150.769 Q 287.692 150.769 280 158.461 Q 272.308 166.154 272.308 175.384 L 272.308 643.077 Q 272.308 652.308 280 660 Q 287.692 667.693 296.923 667.693 Z M 195.384 800 Q 172.327 800 156.163 783.837 Q 140 767.674 140 744.616 L 140 246.154 L 170.769 246.154 L 170.769 744.616 Q 170.769 753.847 178.461 761.539 Q 186.154 769.231 195.384 769.231 L 693.847 769.231 L 693.847 800 L 195.384 800 Z M 272.308 150.769 L 272.308 667.693 L 272.308 150.769 Z",
    "revanced_preference_screen_return_youtube_username" to "M 480 840 Q 405.46 840 339.72 811.66 Q 273.99 783.32 225.36 734.74 Q 176.73 686.16 148.37 620.48 Q 120 554.81 120 480.13 Q 120 405.46 148.34 339.72 Q 176.68 273.99 225.26 225.36 Q 273.84 176.73 339.52 148.37 Q 405.19 120 479.87 120 Q 554.54 120 620.28 148.35 Q 686.01 176.7 734.64 225.3 Q 783.27 273.9 811.63 339.6 Q 840 405.3 840 480 L 840 516.85 Q 840 565.92 805.78 599.81 Q 771.55 633.69 721.69 633.69 Q 685.4 633.69 655.47 612.73 Q 625.54 591.77 613.92 557.46 Q 591.77 593 556.48 613.35 Q 521.2 633.69 480 633.69 Q 416.24 633.69 371.16 588.92 Q 326.08 544.15 326.08 479.6 Q 326.08 415.05 371.16 370.45 Q 416.24 325.85 480 325.85 Q 543.76 325.85 588.84 370.45 Q 633.92 415.06 633.92 480.09 L 633.92 516.85 Q 633.92 552.84 659.88 577.88 Q 685.85 602.92 721.58 602.92 Q 757.31 602.92 783.27 577.88 Q 809.23 552.84 809.23 516.85 L 809.23 480 Q 809.23 342.13 713.57 246.45 Q 617.91 150.77 480.07 150.77 Q 342.24 150.77 246.5 246.43 Q 150.77 342.09 150.77 479.93 Q 150.77 617.76 246.45 713.5 Q 342.13 809.23 480 809.23 L 686.31 809.23 L 686.31 840 L 480 840 Z M 480.1 602.92 Q 531.46 602.92 567.31 567.07 Q 603.15 531.22 603.15 480 Q 603.15 427.92 567.2 392.27 Q 531.25 356.62 479.9 356.62 Q 428.54 356.62 392.69 392.35 Q 356.85 428.08 356.85 480.27 Q 356.85 530.96 392.8 566.94 Q 428.75 602.92 480.1 602.92 Z",
    "revanced_preference_screen_ryd" to "M 699.074 481.004 C 698.563 481.043 698.053 481.102 697.547 481.182 C 681.175 483.76 666.913 493.845 659.026 508.423 L 658.268 509.993 C 657.981 510.654 655.82 515.661 655.65 516.147 L 552.982 809.509 C 550.494 816.617 543.178 820.945 535.75 819.701 L 499.996 813.754 C 443.044 804.239 400.895 754.465 400.895 696.724 C 400.895 688.361 401.779 680.022 403.533 671.846 L 424.913 572.027 C 426.104 566.465 424.718 560.664 421.142 556.241 C 417.567 551.818 412.184 549.249 406.497 549.249 L 266.917 549.249 C 216.923 549.241 173.262 514.231 162.391 465.436 C 155.707 435.053 162.51 403.217 181.029 378.221 C 181.029 378.221 185.968 373.415 185.445 369.345 C 185.87 366.286 183.58 359.867 183.58 359.867 L 183.553 359.755 C 174.778 321.998 186.15 282.272 213.577 254.879 C 213.577 254.879 218.251 250.166 218.313 247.302 C 219.183 245.036 219.101 240.49 219.101 240.49 L 219.419 233.28 C 219.941 227.405 221.116 221.612 222.933 216.007 L 226.37 206.831 C 243.703 166.432 283.635 140.094 327.616 140.087 L 451.39 140.087 L 464.541 140.321 C 524.276 142.292 582.784 157.838 635.617 185.78 L 647.133 192.125 L 656.293 197.35 C 667.839 203.951 680.756 207.842 694.046 208.72 L 694.809 208.755 L 699.755 208.898 L 767.398 208.898 C 785.349 208.898 800.121 223.67 800.121 241.621 L 800.121 447.782 C 800.121 465.733 785.349 480.505 767.398 480.505 L 705.873 480.505 L 699.074 481.004 Z M 626.348 505.839 C 638.156 472.139 670.165 449.437 705.875 449.43 L 750.212 449.43 C 760.613 449.43 769.046 440.998 769.046 430.596 L 769.046 258.808 C 769.046 248.406 760.613 239.974 750.212 239.974 L 699.756 239.974 C 679.092 239.972 658.784 234.574 640.848 224.314 L 631.3 218.836 L 621.228 213.29 C 568.945 185.613 510.676 171.149 451.519 171.162 L 327.58 171.162 C 293.567 171.162 263.335 192.941 252.553 225.286 L 252.075 226.978 C 251.938 227.553 250.907 231.924 250.833 232.354 C 250.402 234.836 250.143 240.006 250.143 240.075 L 250.143 262.237 L 235.484 276.872 C 218.122 294.233 209.668 318.351 212.085 342.424 L 212.273 343.793 L 213.512 351.297 L 213.791 352.736 L 219.717 378.176 L 205.987 396.75 C 196.224 409.803 190.913 425.775 190.913 442.18 C 190.913 483.868 225.217 518.173 266.905 518.173 L 406.477 518.173 C 433.872 518.205 456.396 540.756 456.396 568.15 C 456.396 571.639 456.031 575.119 455.306 578.531 L 433.899 678.316 C 432.605 684.35 431.953 690.505 431.953 696.677 C 431.953 739.296 463.063 776.035 505.099 783.057 L 505.271 783.086 L 512.122 784.228 C 512.122 784.228 522.69 787.048 526.374 782.204 C 529.856 780.169 534.282 768.803 533.196 771.907 L 626.348 505.839 Z",
    "revanced_preference_screen_sb" to "M 480.005 130.15 C 368.854 130.11 259.451 157.66 161.696 210.28 C 141.953 220.92 129.797 241.61 130.157 263.94 C 133.403 492.55 252.34 700.85 448.319 821.11 C 467.813 832.77 492.186 832.77 511.677 821.11 C 707.657 700.82 826.582 492.55 829.843 263.94 C 830.21 241.6 818.052 220.91 798.3 210.27 C 700.548 157.65 591.149 130.11 480.005 130.15 Z M 482.832 160.6 C 587.914 161.07 691.258 187.32 783.7 237.03 C 793.405 242.32 799.392 252.5 799.273 263.5 C 796.079 488.36 675.506 684.81 495.63 795.19 C 486.038 801.03 473.96 801.03 464.37 795.19 C 284.494 684.81 163.918 488.36 160.724 263.5 C 160.604 252.5 166.59 242.32 176.294 237.03 C 270.425 186.4 375.831 160.13 482.832 160.6 Z M 397.267 297.03 L 397.267 588.83 L 651.282 442.93 L 397.267 297.03 Z",
    "revanced_preference_screen_lyrics" to "M 180 544.615 C 188.491 544.615 195.385 551.509 195.385 560 C 195.385 568.491 188.491 575.385 180 575.385 L 80 575.385 C 71.503 575.385 64.615 568.497 64.615 560 L 64.615 280 C 64.615 271.503 71.503 264.615 80 264.615 L 400 264.615 C 408.497 264.615 415.385 271.503 415.385 280 L 415.385 560 C 415.385 614.918 398.347 658.636 365.396 688.841 C 333.036 718.504 284.719 735.385 220 735.385 C 211.509 735.385 204.615 728.491 204.615 720 C 204.615 711.509 211.509 704.615 220 704.615 C 275.282 704.615 316.963 691.497 344.604 666.159 C 371.654 641.363 384.615 605.083 384.615 560 L 384.615 295.385 L 95.385 295.385 L 95.385 544.615 L 180 544.615 Z M 660 544.615 C 668.491 544.615 675.385 551.509 675.385 560 C 675.385 568.491 668.491 575.385 660 575.385 L 560 575.385 C 551.503 575.385 544.615 568.497 544.615 560 L 544.615 280 C 544.615 271.503 551.503 264.615 560 264.615 L 880 264.615 C 888.497 264.615 895.385 271.503 895.385 280 L 895.385 560 C 895.385 614.918 878.347 658.636 845.396 688.841 C 813.036 718.504 764.719 735.385 700 735.385 C 691.509 735.385 684.615 728.491 684.615 720 C 684.615 711.509 691.509 704.615 700 704.615 C 755.282 704.615 796.963 691.497 824.604 666.159 C 851.654 641.363 864.615 605.083 864.615 560 L 864.615 295.385 L 575.385 295.385 L 575.385 544.615 L 660 544.615 Z",
    // Material Symbols "hearing", Apache 2.0, Google, via Morphe's scrobbling screen.
    "revanced_preference_screen_scrobbling" to "M680.77,860Q627.23,860 591.58,829.77Q555.92,799.54 535.69,744.15Q520.23,700.31 500.88,676.08Q481.54,651.85 427.08,608.62Q366.62,560.15 333.69,499.85Q300.77,439.54 300.77,360Q300.77,248.69 375.12,174.35Q449.46,100 560.77,100Q667.46,100 740.27,167.81Q813.08,235.62 819.23,340L779.23,340Q773.08,252.69 710.96,196.35Q648.85,140 560.77,140Q468.08,140 404.42,203.65Q340.77,267.31 340.77,360Q340.77,431.08 372.77,486.38Q404.77,541.69 455.54,580.46Q502.92,616.15 528.46,647.92Q554,679.69 571.85,726.31Q588.92,771.08 613.42,795.54Q637.92,820 680.77,820Q716.08,820 743.42,797.27Q770.77,774.54 777.69,740L819.23,740Q812.31,791.38 773.38,825.69Q734.46,860 680.77,860ZM250.31,640.77Q199.77,585.38 170.27,513.19Q140.77,441 140.77,360Q140.77,278.77 170.27,205.69Q199.77,132.62 250.31,77.23L279.08,104Q232.92,156.31 206.85,221.04Q180.77,285.77 180.77,360Q180.77,432.46 206.85,497.08Q232.92,561.69 279.08,614L250.31,640.77ZM560.77,444.62Q524.92,444.62 500.54,420.12Q476.15,395.62 476.15,360Q476.15,324.15 500.54,299.77Q524.92,275.38 560.77,275.38Q596.62,275.38 621,299.77Q645.38,324.15 645.38,360Q645.38,395.62 621,420.12Q596.62,444.62 560.77,444.62Z",
    // Simple Icons "discord", CC0 1.0, scaled into the 960 icon box.
    "revanced_preference_screen_discord_rpc" to
        "M 729.51 251.09 C 682.83 229.67 633.57 214.39 582.96 205.64 C 582.01 205.46 581.06 205.91 580.6 " +
        "206.75 C 574.27 218.01 567.26 232.69 562.35 244.24 C 507.01 235.95 451.95 235.95 397.75 244.24 C " +
        "392.84 232.44 385.57 218.01 379.22 206.75 C 378.74 205.93 377.8 205.49 376.86 205.64 C 326.25 214.37 " +
        "276.98 229.65 230.31 251.09 C 229.91 251.26 229.57 251.55 229.34 251.92 C 136 391.37 110.43 527.4 " +
        "122.98 661.73 C 123.05 662.4 123.39 663.01 123.91 663.42 C 185.5 708.64 245.15 736.1 303.7 754.3 C " +
        "304.63 754.58 305.64 754.25 306.23 753.47 C 320.07 734.56 332.42 714.62 343 693.64 C 343.3 693.06 " +
        "343.33 692.39 343.09 691.78 C 342.85 691.17 342.37 690.7 341.76 690.47 C 322.17 683.05 303.53 673.99 " +
        "285.59 663.71 C 284.93 663.31 284.5 662.62 284.45 661.85 C 284.41 661.08 284.75 660.34 285.36 659.87 " +
        "C 289.14 657.05 292.91 654.11 296.52 651.13 C 297.17 650.59 298.07 650.47 298.85 650.82 C 416.68 " +
        "704.62 544.25 704.62 660.69 650.82 C 661.46 650.45 662.38 650.56 663.04 651.1 C 666.65 654.07 670.42 " +
        "657.05 674.23 659.87 C 674.84 660.34 675.19 661.07 675.15 661.84 C 675.11 662.61 674.69 663.31 " +
        "674.03 663.7 C 656.08 674.18 637.29 683.13 617.84 690.44 C 617.23 690.68 616.74 691.16 616.51 691.77 " +
        "C 616.28 692.38 616.32 693.06 616.62 693.65 C 627.43 714.59 639.77 734.53 653.37 753.44 C 653.94 " +
        "754.24 654.95 754.59 655.89 754.3 C 714.72 736.1 774.38 708.64 835.96 663.42 C 836.5 663.03 836.84 " +
        "662.42 836.9 661.76 C 851.91 506.45 811.76 371.54 730.45 251.95 C 730.25 251.56 729.91 251.26 729.51 " +
        "251.09 L 729.51 251.09 Z M 360.6 579.94 C 325.12 579.94 295.89 547.37 295.89 507.37 C 295.89 467.37 " +
        "324.56 434.8 360.6 434.8 C 396.93 434.8 425.87 467.66 425.31 507.37 C 425.31 547.37 396.64 579.94 " +
        "360.6 579.94 L 360.6 579.94 Z M 599.84 579.94 C 564.37 579.94 535.14 547.37 535.14 507.37 C 535.14 " +
        "467.37 563.8 434.8 599.84 434.8 C 636.17 434.8 665.12 467.66 664.55 507.37 C 664.55 547.37 636.17 " +
        "579.94 599.84 579.94 L 599.84 579.94 Z",
    "revanced_preference_screen_misc" to "M 658.231 466.308 L 495.231 303.308 L 658.231 140.307 L 821.231 303.308 L 658.231 466.308 Z M 184.615 416.615 L 184.615 184.846 L 415.615 184.846 L 415.615 416.615 L 184.615 416.615 Z M 543.385 775.385 L 543.385 544.385 L 775.154 544.385 L 775.154 775.385 L 543.385 775.385 Z M 184.615 775.385 L 184.615 544.385 L 415.615 544.385 L 415.615 775.385 L 184.615 775.385 Z M 215.384 385.846 L 384.846 385.846 L 384.846 215.615 L 215.384 215.615 L 215.384 385.846 Z M 660.462 425.308 L 780.231 305.538 L 660.462 185 L 539.923 305.538 L 660.462 425.308 Z M 574.154 744.616 L 744.385 744.616 L 744.385 575.154 L 574.154 575.154 L 574.154 744.616 Z M 215.384 744.616 L 384.846 744.616 L 384.846 575.154 L 215.384 575.154 L 215.384 744.616 Z M 384.846 385.846 Z M 539.923 305.538 Z M 384.846 575.154 Z M 574.154 575.154 Z",
)

private val rvxPreferenceKey = mapOf(
    "rvx_runtime_status" to "morphe_music_lyrics_hide_info",
    "morphe_video_effect" to "M 720 328 L 685 250 L 608 215 L 685 181 L 720 103 L 755 181 L 832 215 L 755 250 Z M 720 857 L 685 779 L 608 745 L 685 710 L 720 632 L 755 710 L 832 745 L 755 779 Z M 351 703 L 282 549 L 128 480 L 282 411 L 351 257 L 420 411 L 574 480 L 420 549 Z M 351 606 L 391 520 L 477 480 L 391 440 L 351 354 L 311 440 L 225 480 L 311 520 Z",
    "morphe_video_effects_custom_editor" to "M 200 760 L 243.92 760 L 671.85 332.08 L 627.92 288.15 L 200 716.08 L 200 760 Z M 160 800 L 160 699.23 L 687.23 171.46 Q 693.38 165.98 700.8 162.99 Q 708.23 160 716.29 160 Q 724.35 160 731.91 162.54 Q 739.46 165.08 745.85 171.69 L 788.54 214.62 Q 795.15 221 797.58 228.62 Q 800 236.25 800 243.87 Q 800 252 797.26 259.43 Q 794.52 266.85 788.54 273 L 260.77 800 L 160 800 Z M 760.77 243.69 L 716.31 199.23 L 760.77 243.69 Z M 649.5 310.5 L 627.92 288.15 L 671.85 332.08 L 649.5 310.5 Z",
    "morphe_music_video_effect_menu" to "morphe_video_effect",
    "morphe_music_hide_get_premium_label" to "revanced_hide_premium_promotion",
    "revanced_hide_premium_menu_promotion" to "revanced_hide_premium_promotion",
    "morphe_glass_menus_screen" to "revanced_preference_screen_flyout",
    "morphe_glass_menus" to "revanced_preference_screen_flyout",
    "morphe_glass_menus_opacity" to "revanced_enable_custom_navigation_bar_color",
    "morphe_glass_menus_blur" to "revanced_enable_custom_navigation_bar_color",
    "morphe_glass_menus_dim" to "revanced_enable_custom_navigation_bar_color",
    // Glass uses the same icon aliases and variants as the existing navigation color controls.
    "morphe_music_navigation_bar_bottom_spacing" to "revanced_enable_custom_navigation_bar_color",
    "morphe_music_navigation_bar_miniplayer_gap" to "revanced_enable_custom_navigation_bar_color",
    "morphe_music_navigation_bar_glass" to "revanced_enable_custom_navigation_bar_color",
    "morphe_music_navigation_bar_glass_height" to "revanced_enable_custom_navigation_bar_color",
    "morphe_music_navigation_bar_glass_blur" to "revanced_enable_custom_navigation_bar_color",
    "morphe_music_navigation_bar_glass_light" to "revanced_enable_custom_navigation_bar_color",
    "morphe_music_navigation_bar_glass_album_tint" to "revanced_enable_custom_navigation_bar_color",
    "morphe_music_navigation_bar_glass_hide_indicator" to "revanced_enable_custom_navigation_bar_color",
    "morphe_music_navigation_bar_glass_full_width" to "revanced_enable_custom_navigation_bar_color",
    "morphe_music_navigation_bar_glass_round" to "revanced_enable_custom_navigation_bar_color",
    "morphe_music_miniplayer_glass" to "revanced_enable_custom_navigation_bar_color",
    "morphe_music_miniplayer_glass_merge_navigation_bar" to "revanced_enable_custom_navigation_bar_color",
    "morphe_music_miniplayer_glass_corner_radius" to "revanced_enable_custom_navigation_bar_color",
    "morphe_music_miniplayer_glass_blur" to "revanced_enable_custom_navigation_bar_color",
    "morphe_music_miniplayer_glass_light" to "revanced_enable_custom_navigation_bar_color",
    "morphe_music_miniplayer_glass_album_tint" to "revanced_enable_custom_navigation_bar_color",
    "morphe_music_miniplayer_glass_spinning_artwork" to "revanced_enable_custom_navigation_bar_color",
    "morphe_music_miniplayer_glass_hide_progress_bar" to "revanced_enable_custom_navigation_bar_color",
    "morphe_music_miniplayer_screen" to "revanced_preference_screen_player",
    "morphe_music_apple_music_player" to "revanced_preference_screen_player",
    "morphe_music_animated_artwork_screen" to "revanced_preference_screen_player",
    "morphe_music_spotify_canvas" to "revanced_change_player_background_color",
    "morphe_music_animated_artwork_spotify_token" to "morphe_potoken_provider",
    "morphe_music_apple_music_artwork" to "revanced_change_player_background_color",
    "morphe_music_yandex_music_video_shot" to "revanced_change_player_background_color",
    "morphe_music_animated_artwork_priority" to "revanced_change_player_background_color",
    "morphe_music_artwork_background_brightness" to "revanced_change_player_background_color",
    "morphe_music_glass_action_buttons" to "revanced_preference_screen_player",
    "morphe_music_sharp_album_art_corners" to "revanced_change_player_background_color",
    "morphe_music_fullscreen_animated_player" to "revanced_preference_screen_player",
    "morphe_music_fullscreen_exclude_apple_artwork" to "revanced_change_player_background_color",
    "morphe_music_fullscreen_hide_status_bar" to "revanced_preference_screen_player",
    "morphe_music_animated_artwork_about" to "morphe_music_lyrics_hide_info",
    "revanced_swipe_navigation" to "revanced_enable_swipe_to_dismiss_miniplayer",
    "morphe_spoof_video_streams_sign_in_mweb_about" to "morphe_spoof_video_streams_sign_in_android_vr_about",
    // Internal RVX settings
    // General
    "morphe_custom_branding_name" to "M 597.69 240.77 L 416.15 240.77 Q 407.82 240.77 401.99 234.86 Q 396.15 228.95 396.15 220.52 Q 396.15 212.08 401.99 206.04 Q 407.82 200 416.15 200 L 820 200 Q 828.33 200 834.17 205.91 Q 840 211.81 840 220.25 Q 840 228.69 834.17 234.73 Q 828.33 240.77 820 240.77 L 638.46 240.77 L 638.46 740 Q 638.46 748.33 632.55 754.17 Q 626.65 760 618.21 760 Q 609.77 760 603.73 753.94 Q 597.69 747.88 597.69 739.23 L 597.69 240.77 Z M 243.08 436.92 L 140 436.92 Q 131.67 436.92 125.83 431.02 Q 120 425.11 120 416.67 Q 120 408.23 125.83 402.19 Q 131.67 396.15 140 396.15 L 386.15 396.15 Q 394.49 396.15 400.32 402.06 Q 406.15 407.97 406.15 416.41 Q 406.15 424.85 400.32 430.88 Q 394.49 436.92 386.15 436.92 L 283.08 436.92 L 283.08 740 Q 283.08 748.33 277.17 754.17 Q 271.26 760 262.82 760 Q 254.38 760 248.73 754.17 Q 243.08 748.33 243.08 740 L 243.08 436.92 Z",
    "morphe_custom_branding_icon" to "M 106 573.77 Q 100 567.77 100 559.15 Q 100 550.54 106 544.54 Q 112 538.54 120.62 538.54 Q 129.23 538.54 135.23 544.54 Q 141.23 550.54 141.23 559.15 Q 141.23 567.77 135.23 573.77 Q 129.23 579.77 120.62 579.77 Q 112 579.77 106 573.77 Z M 106 415.46 Q 100 409.46 100 400.85 Q 100 392.23 106 386.23 Q 112 380.23 120.62 380.23 Q 129.23 380.23 135.23 386.23 Q 141.23 392.23 141.23 400.85 Q 141.23 409.46 135.23 415.46 Q 129.23 421.46 120.62 421.46 Q 112 421.46 106 415.46 Z M 216.85 743.15 Q 207.38 733.69 207.38 720 Q 207.38 706.31 216.85 696.85 Q 226.31 687.38 240 687.38 Q 253.69 687.38 263.15 696.85 Q 272.62 706.31 272.62 720 Q 272.62 733.69 263.15 743.15 Q 253.69 752.62 240 752.62 Q 226.31 752.62 216.85 743.15 Z M 216.85 582.69 Q 207.38 573.23 207.38 559.15 Q 207.38 545.08 216.85 535.62 Q 226.31 526.15 240 526.15 Q 253.69 526.15 263.15 535.62 Q 272.62 545.08 272.62 559.15 Q 272.62 573.23 263.15 582.69 Q 253.69 592.15 240 592.15 Q 226.31 592.15 216.85 582.69 Z M 216.85 424.38 Q 207.38 414.92 207.38 400.85 Q 207.38 386.77 216.85 377.31 Q 226.31 367.85 240 367.85 Q 253.69 367.85 263.15 377.31 Q 272.62 386.77 272.62 400.85 Q 272.62 414.92 263.15 424.38 Q 253.69 433.85 240 433.85 Q 226.31 433.85 216.85 424.38 Z M 216.85 263.15 Q 207.38 253.69 207.38 240 Q 207.38 226.31 216.85 216.85 Q 226.31 207.38 240 207.38 Q 253.69 207.38 263.15 216.85 Q 272.62 226.31 272.62 240 Q 272.62 253.69 263.15 263.15 Q 253.69 272.62 240 272.62 Q 226.31 272.62 216.85 263.15 Z M 368.88 591.12 Q 355.69 577.92 355.69 559.15 Q 355.69 540.38 368.88 527.19 Q 382.08 514 400.85 514 Q 419.62 514 432.81 527.19 Q 446 540.38 446 559.15 Q 446 577.92 432.81 591.12 Q 419.62 604.31 400.85 604.31 Q 382.08 604.31 368.88 591.12 Z M 368.88 432.81 Q 355.69 419.62 355.69 400.85 Q 355.69 382.08 368.88 368.88 Q 382.08 355.69 400.85 355.69 Q 419.62 355.69 432.81 368.88 Q 446 382.08 446 400.85 Q 446 419.62 432.81 432.81 Q 419.62 446 400.85 446 Q 382.08 446 368.88 432.81 Z M 377.31 743.15 Q 367.85 733.69 367.85 720 Q 367.85 706.31 377.31 696.85 Q 386.77 687.38 400.85 687.38 Q 414.92 687.38 424.38 696.85 Q 433.85 706.31 433.85 720 Q 433.85 733.69 424.38 743.15 Q 414.92 752.62 400.85 752.62 Q 386.77 752.62 377.31 743.15 Z M 377.31 263.15 Q 367.85 253.69 367.85 240 Q 367.85 226.31 377.31 216.85 Q 386.77 207.38 400.85 207.38 Q 414.92 207.38 424.38 216.85 Q 433.85 226.31 433.85 240 Q 433.85 253.69 424.38 263.15 Q 414.92 272.62 400.85 272.62 Q 386.77 272.62 377.31 263.15 Z M 386.23 854 Q 380.23 848 380.23 839.38 Q 380.23 830.77 386.23 824.77 Q 392.23 818.77 400.85 818.77 Q 409.46 818.77 415.46 824.77 Q 421.46 830.77 421.46 839.38 Q 421.46 848 415.46 854 Q 409.46 860 400.85 860 Q 392.23 860 386.23 854 Z M 386.23 135.23 Q 380.23 129.23 380.23 120.62 Q 380.23 112 386.23 106 Q 392.23 100 400.85 100 Q 409.46 100 415.46 106 Q 421.46 112 421.46 120.62 Q 421.46 129.23 415.46 135.23 Q 409.46 141.23 400.85 141.23 Q 392.23 141.23 386.23 135.23 Z M 527.19 591.12 Q 514 577.92 514 559.15 Q 514 540.38 527.19 527.19 Q 540.38 514 559.15 514 Q 577.92 514 591.12 527.19 Q 604.31 540.38 604.31 559.15 Q 604.31 577.92 591.12 591.12 Q 577.92 604.31 559.15 604.31 Q 540.38 604.31 527.19 591.12 Z M 527.19 432.81 Q 514 419.62 514 400.85 Q 514 382.08 527.19 368.88 Q 540.38 355.69 559.15 355.69 Q 577.92 355.69 591.12 368.88 Q 604.31 382.08 604.31 400.85 Q 604.31 419.62 591.12 432.81 Q 577.92 446 559.15 446 Q 540.38 446 527.19 432.81 Z M 535.62 743.15 Q 526.15 733.69 526.15 720 Q 526.15 706.31 535.62 696.85 Q 545.08 687.38 559.15 687.38 Q 573.23 687.38 582.69 696.85 Q 592.15 706.31 592.15 720 Q 592.15 733.69 582.69 743.15 Q 573.23 752.62 559.15 752.62 Q 545.08 752.62 535.62 743.15 Z M 535.62 263.15 Q 526.15 253.69 526.15 240 Q 526.15 226.31 535.62 216.85 Q 545.08 207.38 559.15 207.38 Q 573.23 207.38 582.69 216.85 Q 592.15 226.31 592.15 240 Q 592.15 253.69 582.69 263.15 Q 573.23 272.62 559.15 272.62 Q 545.08 272.62 535.62 263.15 Z M 547.46 854 Q 541.46 848 541.46 839.38 Q 541.46 830.77 547.46 824.77 Q 553.46 818.77 562.08 818.77 Q 570.69 818.77 576.69 824.77 Q 582.69 830.77 582.69 839.38 Q 582.69 848 576.69 854 Q 570.69 860 562.08 860 Q 553.46 860 547.46 854 Z M 544.54 135.23 Q 538.54 129.23 538.54 120.62 Q 538.54 112 544.54 106 Q 550.54 100 559.15 100 Q 567.77 100 573.77 106 Q 579.77 112 579.77 120.62 Q 579.77 129.23 573.77 135.23 Q 567.77 141.23 559.15 141.23 Q 550.54 141.23 544.54 135.23 Z M 696.85 743.15 Q 687.38 733.69 687.38 720 Q 687.38 706.31 696.85 696.85 Q 706.31 687.38 720 687.38 Q 733.69 687.38 743.15 696.85 Q 752.62 706.31 752.62 720 Q 752.62 733.69 743.15 743.15 Q 733.69 752.62 720 752.62 Q 706.31 752.62 696.85 743.15 Z M 696.85 582.69 Q 687.38 573.23 687.38 559.15 Q 687.38 545.08 696.85 535.62 Q 706.31 526.15 720 526.15 Q 733.69 526.15 743.15 535.62 Q 752.62 545.08 752.62 559.15 Q 752.62 573.23 743.15 582.69 Q 733.69 592.15 720 592.15 Q 706.31 592.15 696.85 582.69 Z M 696.85 424.38 Q 687.38 414.92 687.38 400.85 Q 687.38 386.77 696.85 377.31 Q 706.31 367.85 720 367.85 Q 733.69 367.85 743.15 377.31 Q 752.62 386.77 752.62 400.85 Q 752.62 414.92 743.15 424.38 Q 733.69 433.85 720 433.85 Q 706.31 433.85 696.85 424.38 Z M 696.85 263.15 Q 687.38 253.69 687.38 240 Q 687.38 226.31 696.85 216.85 Q 706.31 207.38 720 207.38 Q 733.69 207.38 743.15 216.85 Q 752.62 226.31 752.62 240 Q 752.62 253.69 743.15 263.15 Q 733.69 272.62 720 272.62 Q 706.31 272.62 696.85 263.15 Z M 824.77 573.77 Q 818.77 567.77 818.77 559.15 Q 818.77 550.54 824.77 544.54 Q 830.77 538.54 839.38 538.54 Q 848 538.54 854 544.54 Q 860 550.54 860 559.15 Q 860 567.77 854 573.77 Q 848 579.77 839.38 579.77 Q 830.77 579.77 824.77 573.77 Z M 824.77 415.46 Q 818.77 409.46 818.77 400.85 Q 818.77 392.23 824.77 386.23 Q 830.77 380.23 839.38 380.23 Q 848 380.23 854 386.23 Q 860 392.23 860 400.85 Q 860 409.46 854 415.46 Q 848 421.46 839.38 421.46 Q 830.77 421.46 824.77 415.46 Z",
    "morphe_dark_theme" to "M 478.46 840 Q 404.92 840 339.62 811.58 Q 274.31 783.15 225.58 734.42 Q 176.85 685.69 148.42 620 Q 120 554.31 120 480 Q 120 404.23 148.92 338.54 Q 177.85 272.85 227.96 224.23 Q 278.08 175.62 345.65 147.81 Q 413.23 120 489.77 120 Q 559.54 120 622.85 143.04 Q 686.15 166.08 734.27 207.69 Q 782.38 249.31 811.19 306.5 Q 840 363.69 840 431.46 Q 840 521 789.69 577.35 Q 739.38 633.69 644.62 633.69 L 573.46 633.69 Q 543.92 633.69 522.46 655 Q 501 676.31 501 705.62 Q 501 738 515.88 753.92 Q 530.77 769.85 530.77 791 Q 530.77 814.38 517.46 827.19 Q 504.15 840 478.46 840 Z M 480 480 Z M 278.54 482.92 Q 289.31 472.15 289.31 458.31 Q 289.31 444.46 278.54 433.69 Q 267.77 422.92 253.92 422.92 Q 240.08 422.92 229.31 433.69 Q 218.54 444.46 218.54 458.31 Q 218.54 472.15 229.31 482.92 Q 240.08 493.69 253.92 493.69 Q 267.77 493.69 278.54 482.92 Z M 401.46 318.31 Q 412.23 307.54 412.23 293.69 Q 412.23 279.85 401.46 269.08 Q 390.69 258.31 376.85 258.31 Q 363 258.31 352.23 269.08 Q 341.46 279.85 341.46 293.69 Q 341.46 307.54 352.23 318.31 Q 363 329.08 376.85 329.08 Q 390.69 329.08 401.46 318.31 Z M 607.77 318.31 Q 618.54 307.54 618.54 293.69 Q 618.54 279.85 607.77 269.08 Q 597 258.31 583.15 258.31 Q 569.31 258.31 558.54 269.08 Q 547.77 279.85 547.77 293.69 Q 547.77 307.54 558.54 318.31 Q 569.31 329.08 583.15 329.08 Q 597 329.08 607.77 318.31 Z M 732.62 482.92 Q 743.38 472.15 743.38 458.31 Q 743.38 444.46 732.62 433.69 Q 721.85 422.92 708 422.92 Q 694.15 422.92 683.38 433.69 Q 672.62 444.46 672.62 458.31 Q 672.62 472.15 683.38 482.92 Q 694.15 493.69 708 493.69 Q 721.85 493.69 732.62 482.92 Z M 478.46 809.23 Q 489.46 809.23 494.73 804.73 Q 500 800.23 500 791 Q 500 777 485.12 764.23 Q 470.23 751.46 470.23 713.54 Q 470.23 668.31 499.85 635.62 Q 529.46 602.92 573.15 602.92 L 644.62 602.92 Q 724.46 602.92 766.85 555.73 Q 809.23 508.54 809.23 431.46 Q 809.23 304.85 712.31 227.81 Q 615.38 150.77 489.77 150.77 Q 346.85 150.77 248.81 246.19 Q 150.77 341.62 150.77 480 Q 150.77 616.38 246.81 712.81 Q 342.85 809.23 478.46 809.23 Z",
    "morphe_settings_menu_filter_screen" to "revanced_preference_screen_settings",
    "revanced_font_source" to "morphe_custom_branding_name",
    "revanced_custom_font_file" to "morphe_custom_branding_name",
    "revanced_custom_font_reset" to "morphe_custom_branding_name",
    "revanced_change_start_page" to "M 160 526.54 L 160 215.38 Q 160 192.33 176.16 176.16 Q 192.33 160 215.38 160 L 444.62 160 L 444.62 526.54 L 160 526.54 Z M 413.85 495.77 Z M 515.38 160 L 744.62 160 Q 767.67 160 783.84 176.16 Q 800 192.33 800 215.64 L 800 361.92 L 515.38 361.92 L 515.38 160 Z M 515.38 800 L 515.38 432.69 L 800 432.69 L 800 744.62 Q 800 767.67 783.84 783.84 Q 767.67 800 744.62 800 L 515.38 800 Z M 160 597.31 L 444.62 597.31 L 444.62 800 L 215.38 800 Q 192.33 800 176.16 783.84 Q 160 767.67 160 744.36 L 160 597.31 Z M 413.85 628.08 Z M 546.15 331.15 Z M 546.15 463.46 Z M 190.77 495.77 L 413.85 495.77 L 413.85 190.77 L 215.38 190.77 Q 204.62 190.77 197.69 197.69 Q 190.77 204.62 190.77 215.38 L 190.77 495.77 Z M 546.15 331.15 L 769.23 331.15 L 769.23 215.38 Q 769.23 204.62 762.31 197.69 Q 755.38 190.77 744.62 190.77 L 546.15 190.77 L 546.15 331.15 Z M 546.15 463.46 L 546.15 769.23 L 744.62 769.23 Q 755.38 769.23 762.31 762.31 Q 769.23 755.38 769.23 744.62 L 769.23 463.46 L 546.15 463.46 Z M 190.77 628.08 L 190.77 744.62 Q 190.77 755.38 197.69 762.31 Q 204.62 769.23 215.38 769.23 L 413.85 769.23 L 413.85 628.08 L 190.77 628.08 Z",
    "revanced_disable_cairo_splash_animation" to "M 548.54 471.54 L 649.38 403.46 Q 661.85 394.35 661.85 379.94 Q 661.85 365.54 649.38 356.54 L 548.54 288.46 Q 534.31 278.46 519.46 286.63 Q 504.62 294.81 504.62 311.15 L 504.62 448.85 Q 504.62 465.19 519.46 473.37 Q 534.31 481.54 548.54 471.54 Z M 346.46 668.92 Q 323.4 668.92 307.24 652.76 Q 291.08 636.6 291.08 613.54 L 291.08 175.38 Q 291.08 152.33 307.24 136.16 Q 323.4 120 346.46 120 L 784.62 120 Q 807.67 120 823.84 136.16 Q 840 152.33 840 175.38 L 840 613.54 Q 840 636.6 823.84 652.76 Q 807.67 668.92 784.62 668.92 L 346.46 668.92 Z M 346.46 638.15 L 784.62 638.15 Q 795.38 638.15 802.31 630.85 Q 809.23 623.54 809.23 613.54 L 809.23 175.38 Q 809.23 164.62 802.31 157.69 Q 795.38 150.77 784.62 150.77 L 346.46 150.77 Q 336.46 150.77 329.15 157.69 Q 321.85 164.62 321.85 175.38 L 321.85 613.54 Q 321.85 623.54 329.15 630.85 Q 336.46 638.15 346.46 638.15 Z M 565.92 394.08 Z M 212.15 806.92 Z M 240.69 834.38 Q 217.23 837.38 199.27 823.65 Q 181.31 809.92 178.31 787.23 L 124.31 370 Q 121.31 347.31 135.59 328.03 Q 149.88 308.75 173.46 307.38 L 204.69 305.15 Q 211.77 304.69 216.15 309.22 Q 220.54 313.75 220.54 320.54 Q 220.54 327.03 216.8 331.55 Q 213.06 336.07 207.62 335.92 L 178.15 338.15 Q 168.15 338.92 162 347.38 Q 155.85 355.85 156.62 365.85 L 209.31 782.31 Q 210.85 793.08 218.92 799.23 Q 227 805.38 237 803.85 L 752.15 740.23 Q 758.77 739 763.66 743.25 Q 768.55 747.49 770 753.54 Q 770.46 759.78 766.71 764.13 Q 762.97 768.48 756.31 770 L 240.69 834.38 Z",
    "revanced_disable_dislike_redirection" to "revanced_preference_screen_ryd",
    "morphe_force_original_audio" to "M 791.794 515.678 C 820.501 485.676 842.887 451.857 859.237 413.47 C 875.575 375.066 883.779 334.716 883.779 292.616 C 883.779 250.514 875.406 210.173 858.734 171.793 C 842.051 133.433 819.502 99.63 790.794 69.629 L 811.614 48.81 C 843.625 81.94 868.25 118.828 885.975 160.533 C 903.713 202.224 912.548 246.131 912.548 292.45 C 912.548 338.771 903.885 382.695 886.521 424.425 C 869.154 466.159 844.686 503.165 812.612 536.496 L 791.794 515.678 Z M 670.064 394.486 L 649.461 373.883 C 659.371 362.671 667.186 350.522 673.197 336.707 C 679.202 322.865 682.241 308.281 682.241 293.154 C 682.241 278.033 679.376 263.295 673.708 249.127 C 668.024 234.964 660.038 222.639 649.49 211.413 L 670.084 191.323 C 683.516 204.625 693.5 219.739 700.502 237.748 C 707.528 255.762 711.01 274.093 711.01 292.923 C 711.01 311.748 707.371 329.943 700.053 347.709 C 692.733 365.48 682.906 380.709 670.064 394.486 Z M 388.462 448 C 412.223 448 431.931 440.039 448.024 423.947 C 464.116 407.854 472.077 388.146 472.077 364.385 C 472.077 340.624 464.145 320.887 448.024 304.822 C 431.959 288.701 412.223 280.769 388.462 280.769 C 364.701 280.769 344.964 288.702 328.899 304.822 C 312.778 320.887 304.846 340.624 304.846 364.385 C 304.846 388.146 312.778 407.883 328.899 423.947 C 344.964 440.068 364.701 448 388.462 448 Z M 636.692 737.462 L 636.692 711.385 C 636.72 699.238 633.237 689.19 626.125 680.917 C 618.991 672.551 609.942 665.45 598.835 659.497 C 570.495 644.093 536.85 632.049 497.782 623.322 C 458.704 614.587 422.3 610.231 388.462 610.231 C 354.624 610.231 318.184 614.664 279.029 623.552 C 239.881 632.433 206.197 644.4 177.855 659.499 C 167.075 664.621 158.131 671.566 150.929 680.428 C 143.732 689.218 140.204 699.432 140.231 711.385 L 140.231 737.462 L 636.692 737.462 Z M 107.461 711.385 C 107.483 691.546 112.513 675.122 122.445 662.421 C 132.375 649.798 145.939 639.155 162.947 630.64 C 195.464 614.822 232.529 601.99 274.039 592.181 C 315.552 582.377 353.732 577.462 388.462 577.462 C 423.193 577.462 461.207 582.374 502.386 592.181 C 543.562 601.987 580.728 614.828 613.755 630.645 C 630.763 639.159 644.354 649.796 654.361 662.418 C 664.37 675.12 669.44 691.545 669.462 711.385 L 669.462 770.231 L 107.461 770.231 L 107.461 711.385 Z M 388.462 480.769 C 355.276 480.769 327.442 469.606 305.312 447.534 C 283.24 425.404 272.077 397.441 272.077 364 C 272.077 330.558 283.242 302.722 305.316 280.847 C 327.446 259.032 355.278 248 388.462 248 C 421.646 248 449.478 259.032 471.607 280.847 C 493.681 302.722 504.846 330.558 504.846 364 C 504.846 397.441 493.712 425.433 471.611 447.534 C 449.51 469.635 421.648 480.769 388.462 480.769 Z",
    "revanced_enable_landscape_mode" to "M 522.15 725.92 L 231.77 436.31 Q 223.61 427.26 219.34 416.47 Q 215.08 405.68 215.08 394.12 Q 215.08 383.13 219.34 372.08 Q 223.61 361.03 232 352.49 L 354.69 230.08 Q 363.74 221.62 374.82 217.12 Q 385.89 212.62 396.88 212.62 Q 407.87 212.62 418.92 217.12 Q 429.97 221.62 439 230.08 L 728.62 520.46 Q 737.55 528.74 741.81 539.82 Q 746.08 550.89 746.08 562.26 Q 746.08 573.64 741.98 584.25 Q 737.88 594.87 728.62 604 L 605.69 725.92 Q 597.41 735.15 586.33 739.27 Q 575.26 743.38 563.89 743.38 Q 552.52 743.38 541.9 739.27 Q 531.29 735.15 522.15 725.92 Z M 546.62 706.15 Q 553.54 713.08 564.31 713.08 Q 575.08 713.08 582 706.15 L 707.85 579.54 Q 714.77 572.62 714.77 561.85 Q 714.77 551.08 707.85 544.15 L 414.54 250.62 Q 407.62 243.69 396.85 243.69 Q 386.08 243.69 379.15 250.62 L 252.54 376.46 Q 245.62 383.38 245.62 394.15 Q 245.62 404.92 252.54 411.85 L 546.62 706.15 Z M 478.77 920.23 Q 388.32 920.23 308.38 886 Q 228.44 851.76 168.59 791.96 Q 108.75 732.17 74.37 652.03 Q 40 571.9 40 481.23 L 70.77 481.23 Q 70.77 565.08 102.73 639.27 Q 134.69 713.46 189.69 768.58 Q 244.69 823.69 318.58 855.62 Q 392.46 887.54 476.85 887.85 L 326.85 738.62 L 349.08 716.38 L 546.31 912.85 Q 529.33 916.77 512.7 918.5 Q 496.08 920.23 478.77 920.23 Z M 889.23 481.23 Q 889.23 396.62 857.77 322.42 Q 826.31 248.23 771.42 193 Q 716.54 137.77 642.77 105.35 Q 569 72.92 484.62 72.62 L 633.38 221.38 L 611.15 243.62 L 414.69 47.15 Q 429.94 43.46 446.51 41.73 Q 463.08 40 478.77 40 Q 570.31 40 650.5 74.54 Q 730.69 109.08 790.81 169.19 Q 850.92 229.31 885.46 309.5 Q 920 389.69 920 481.23 L 889.23 481.23 Z M 480.69 478 Z M 379.6 408.46 Q 391 408.46 398.85 400.43 Q 406.69 392.39 406.69 381.68 Q 406.69 370.31 398.86 362.46 Q 391.02 354.62 378.93 354.62 Q 367.77 354.62 360.31 362.45 Q 352.85 370.29 352.85 381.98 Q 352.85 392.77 360.5 400.62 Q 368.14 408.46 379.6 408.46 Z",
    "revanced_custom_filter" to "M 470.77 760 Q 457.62 760 448.81 751.19 Q 440 742.38 440 729.23 L 440 506.15 L 221 228.85 Q 213.15 220.31 218.92 210.15 Q 224.69 200 234.92 200 L 725.08 200 Q 735.31 200 741.08 210.15 Q 746.85 220.31 739 228.85 L 520 506.15 L 520 729.23 Q 520 742.38 511.19 751.19 Q 502.38 760 489.23 760 L 470.77 760 Z M 480 507.08 L 697.69 230.77 L 262.31 230.77 L 480 507.08 Z M 480 507.08 Z",
    // The Explore shelf holds the Explore buttons, so it uses the compass of the Explore navigation button.
    "revanced_hide_button_shelf" to "revanced_hide_navigation_explore_button",
    // Material Symbols: grid_view.
    "revanced_hide_carousel_shelf" to
        "M160,440L160,160L440,160L440,440L160,440ZM160,800L160,520L440,520L440,800L160,800ZM520,440L520,160" +
        "L800,160L800,440L520,440ZM520,800L520,520L800,520L800,800L520,800ZM200,400L400,400L400,200L200,200" +
        "L200,400ZM560,400L760,400L760,200L560,200L560,400ZM560,760L760,760L760,560L560,560L560,760ZM200,760" +
        "L400,760L400,560L200,560L200,760ZM560,400L560,400L560,400L560,400L560,400ZM560,560L560,560L560,560" +
        "L560,560L560,560ZM400,560L400,560L400,560L400,560L400,560ZM400,400L400,400L400,400L400,400L400,400Z",
    // Material Symbols: view_carousel.
    "morphe_music_hide_horizontal_shelves" to
        "M120,573.08L120,386.92Q120,359.31 139.65,339.65Q159.31,320 186.92,320Q214.54,320 234.19,339.65" +
        "Q253.85,359.31 253.85,386.92L253.85,573.08Q253.85,600.69 234.19,620.35Q214.54,640 186.92,640" +
        "Q159.31,640 139.65,620.35Q120,600.69 120,573.08ZM373.85,720Q346.23,720 327.73,701.5" +
        "Q309.23,683 309.23,655.38L309.23,304.62Q309.23,277 327.73,258.5Q346.23,240 373.85,240L586.15,240" +
        "Q613.77,240 632.27,258.5Q650.77,277 650.77,304.62L650.77,655.38Q650.77,683 632.27,701.5" +
        "Q613.77,720 586.15,720L373.85,720ZM706.15,573.08L706.15,386.92Q706.15,359.31 725.81,339.65" +
        "Q745.46,320 773.08,320Q800.69,320 820.35,339.65Q840,359.31 840,386.92L840,573.08" +
        "Q840,600.69 820.35,620.35Q800.69,640 773.08,640Q745.46,640 725.81,620.35Q706.15,600.69 706.15,573.08" +
        "ZM373.85,680L586.15,680Q596.92,680 603.85,673.08Q610.77,666.15 610.77,655.38L610.77,304.62" +
        "Q610.77,293.85 603.85,286.92Q596.92,280 586.15,280L373.85,280Q363.08,280 356.15,286.92" +
        "Q349.23,293.85 349.23,304.62L349.23,655.38Q349.23,666.15 356.15,673.08Q363.08,680 373.85,680Z" +
        "M480,480Q480,480 480,480Q480,480 480,480L480,480Q480,480 480,480Q480,480 480,480L480,480" +
        "Q480,480 480,480Q480,480 480,480L480,480Q480,480 480,480Q480,480 480,480L480,480Z",
    // Material Symbols: view_list.
    "morphe_music_hide_list_shelves" to
        "M340,720L775.38,720Q784.62,720 792.31,712.31Q800,704.62 800,695.38L800,593L340,593L340,720ZM160,367" +
        "L300,367L300,240L184.62,240Q175.38,240 167.69,247.69Q160,255.38 160,264.62L160,367ZM160,554L300,554" +
        "L300,407L160,407L160,554ZM184.62,720L300,720L300,593L160,593L160,695.38Q160,704.62 167.69,712.31" +
        "Q175.38,720 184.62,720ZM340,554L800,554L800,407L340,407L340,554ZM340,367L800,367L800,264.62" +
        "Q800,255.38 792.31,247.69Q784.62,240 775.38,240L340,240L340,367ZM184.62,760Q157,760 138.5,741.5" +
        "Q120,723 120,695.38L120,264.62Q120,237 138.5,218.5Q157,200 184.62,200L775.38,200Q803,200 821.5,218.5" +
        "Q840,237 840,264.62L840,695.38Q840,723 821.5,741.5Q803,760 775.38,760L184.62,760Z",
    // Material Symbols: fiber_new.
    "morphe_music_hide_new_from_shelf" to
        "M144.62,760Q117,760 98.5,741.5Q80,723 80,695.38L80,264.62Q80,237 98.5,218.5Q117,200 144.62,200" +
        "L815.38,200Q843,200 861.5,218.5Q880,237 880,264.62L880,695.38Q880,723 861.5,741.5Q843,760 815.38,760" +
        "L144.62,760ZM144.62,720L815.38,720Q826.15,720 833.08,713.08Q840,706.15 840,695.38L840,264.62" +
        "Q840,253.85 833.08,246.92Q826.15,240 815.38,240L144.62,240Q133.85,240 126.92,246.92" +
        "Q120,253.85 120,264.62L120,695.38Q120,706.15 126.92,713.08Q133.85,720 144.62,720ZM155.38,587.69" +
        "L188.46,587.69L188.46,427.69L296.62,587.69L330.77,587.69L330.77,372.31L297.69,372.31L297.69,532.31" +
        "L191.54,372.31L155.38,372.31L155.38,587.69ZM392.31,587.69L527.69,587.69L527.69,554.62L427.69,554.62" +
        "L427.69,498.31L527.69,498.31L527.69,465.23L427.69,465.23L427.69,405.38L527.69,405.38L527.69,372.31" +
        "L392.31,372.31L392.31,587.69ZM616.92,587.69L776.92,587.69Q789.31,587.69 796.96,580.04" +
        "Q804.62,572.38 804.62,560L804.62,372.31L771.54,372.31L771.54,552.31L713.69,552.31L713.69,412.31" +
        "L680.62,412.31L680.62,552.31L622.31,552.31L622.31,372.31L589.23,372.31L589.23,560" +
        "Q589.23,572.38 596.88,580.04Q604.54,587.69 616.92,587.69ZM120,720Q120,720 120,713.08" +
        "Q120,706.15 120,695.38L120,264.62Q120,253.85 120,246.92Q120,240 120,240L120,240Q120,240 120,246.92" +
        "Q120,253.85 120,264.62L120,695.38Q120,706.15 120,713.08Q120,720 120,720L120,720Z",
    "revanced_disable_auto_captions" to "revanced_hide_flyout_menu_captions",
    "revanced_hide_samples_shelf" to "revanced_hide_navigation_samples_button",
    "revanced_hide_speed_dial_shelf" to "revanced_hide_flyout_menu_pin_to_speed_dial",
    "morphe_music_hide_your_downloads_shelf" to "settings_header_downloads_and_storage",
    // Material Symbols: autoplay.
    "morphe_music_hide_keep_listening_shelf" to
        "M 400 623.08 v -286.16 L 623.08 480 L 400 623.08 Z M 480 880 q -116.46 0 -210.58 -59.88 Q 175.31 " +
        "760.23 120 651.23 V 800 H 80 v -215.38 h 214.62 v 40 H 152 q 46.38 99.61 133.73 157.5 Q 373.08 840 " +
        "480 840 q 118.85 0 213.5 -71 t 129.58 -184.62 l 39.54 8 q -37.31 129.08 -143.08 208.35 Q 613.77 880 " +
        "480 880 Z M 82 440 q 7.77 -62.38 28.15 -111.96 q 20.39 -49.58 59.77 -100.81 L 199.23 255 q -32 41.77 " +
        "-49.69 84.04 q -17.69 42.27 -27.31 100.96 H 82 Z m 173.23 -240.23 l -27.77 -29.31 q 48.39 -37.84 " +
        "102.08 -59.88 T 440 83.54 v 40 q -48.69 5 -95.85 24.61 q -47.15 19.62 -88.92 51.62 Z m 448.23 0 q " +
        "-36.38 -30.46 -86.73 -51.23 q -50.35 -20.77 -96.73 -25 v -40 q 57 5.23 110.81 27.54 q 53.81 22.3 " +
        "101.19 60.15 l -28.54 28.54 Z m 133 240.23 q -6.54 -55.62 -26.15 -101.35 q -19.62 -45.73 -51.62 " +
        "-82.88 l 28.54 -28.54 q 38.62 45.85 60.92 99.65 q 22.31 53.81 28.31 113.12 h -40 Z",
    // Material Symbols: settings_voice.
    "morphe_music_hide_live_performances_shelf" to
        "M 320 950.77 q -12.38 0 -21.58 -9.19 q -9.19 -9.2 -9.19 -21.58 q 0 -12.38 9.19 -21.58 q 9.2 -9.19 " +
        "21.58 -9.19 q 12.38 0 21.58 9.19 q 9.19 9.2 9.19 21.58 q 0 12.38 -9.19 21.58 q -9.2 9.19 -21.58 9.19 " +
        "Z m 160 0 q -12.38 0 -21.58 -9.19 q -9.19 -9.2 -9.19 -21.58 q 0 -12.38 9.19 -21.58 q 9.2 -9.19 21.58 " +
        "-9.19 q 12.38 0 21.58 9.19 q 9.19 9.2 9.19 21.58 q 0 12.38 -9.19 21.58 q -9.2 9.19 -21.58 9.19 Z m " +
        "160 0 q -12.38 0 -21.58 -9.19 q -9.19 -9.2 -9.19 -21.58 q 0 -12.38 9.19 -21.58 q 9.2 -9.19 21.58 " +
        "-9.19 q 12.38 0 21.58 9.19 q 9.19 9.2 9.19 21.58 q 0 12.38 -9.19 21.58 q -9.2 9.19 -21.58 9.19 Z M " +
        "480 520 q -33.85 0 -56.92 -23.08 Q 400 473.85 400 440 v -240 q 0 -33.85 23.08 -56.92 Q 446.15 120 " +
        "480 120 t 56.92 23.08 Q 560 166.15 560 200 v 240 q 0 33.85 -23.08 56.92 Q 513.85 520 480 520 Z m 0 " +
        "-200 Z m -20 500 v -139.38 q -94 -9.39 -157 -77.89 T 240 440 h 40 q 0 83 58.5 141.5 T 480 640 q 83 0 " +
        "141.5 -58.5 T 680 440 h 40 q 0 94.23 -63 162.73 q -63 68.5 -157 77.89 V 820 h -40 Z m 20 -340 q 17 0 " +
        "28.5 -11.5 T 520 440 v -240 q 0 -17 -11.5 -28.5 T 480 160 q -17 0 -28.5 11.5 T 440 200 v 240 q 0 17 " +
        "11.5 28.5 T 480 480 Z",
    "morphe_music_hide_recaps_shelf" to "revanced_hide_history_button",
    // Material Symbols: live_tv.
    "morphe_music_hide_shows_for_you_shelf" to
        "M 400 583.08 L 623.08 440 L 400 296.92 v 286.16 Z M 360 800 v -80 H 184.62 q -27.62 0 -46.12 -18.5 Q " +
        "120 683 120 655.38 v -430.76 q 0 -27.62 18.5 -46.12 Q 157 160 184.62 160 h 590.76 q 27.62 0 46.12 " +
        "18.5 Q 840 197 840 224.62 v 430.76 q 0 27.62 -18.5 46.12 Q 803 720 775.38 720 H 600 v 80 H 360 Z M " +
        "184.62 680 h 590.76 q 9.24 0 16.93 -7.69 q 7.69 -7.69 7.69 -16.93 v -430.76 q 0 -9.24 -7.69 -16.93 q " +
        "-7.69 -7.69 -16.93 -7.69 H 184.62 q -9.24 0 -16.93 7.69 q -7.69 7.69 -7.69 16.93 v 430.76 q 0 9.24 " +
        "7.69 16.93 q 7.69 7.69 16.93 7.69 Z M 160 680 v -480 v 480 Z",
    "morphe_music_hide_albums_for_you_shelf" to "morphe_music_scrobbling_guess_album",
    // Material Symbols: chat_bubble with a scaled music_note inside.
    "morphe_music_hide_ask_for_music_shelf" to
        "M 120 803.08 v -618.46 q 0 -27.62 18.5 -46.12 Q 157 120 184.62 120 h 590.76 q 27.62 0 46.12 18.5 Q " +
        "840 157 840 184.62 v 430.76 q 0 27.62 -18.5 46.12 Q 803 680 775.38 680 h -532.3 L 120 803.08 Z M 226 " +
        "640 h 549.38 q 9.24 0 16.93 -7.69 q 7.69 -7.69 7.69 -16.93 v -430.76 q 0 -9.24 -7.69 -16.93 q -7.69 " +
        "-7.69 -16.93 -7.69 H 184.62 q -9.24 0 -16.93 7.69 q -7.69 7.69 -7.69 16.93 v 521.15 L 226 640 Z m " +
        "-66 0 v -480 v 480 Z M 453.386 587.386 q -29.7 0 -50.85 -21.15 t -21.15 -50.85 q 0 -29.7 21.15 " +
        "-50.85 t 50.85 -21.15 q 13.8 0 26.19 4.914 q 12.396 4.914 21.81 14.748 v -250.434 h 117.228 v 60.924 " +
        "H 525.386 v 241.848 q 0 29.7 -21.15 50.85 t -50.85 21.15 Z",
    "revanced_hide_cast_button" to "M 259.996 205.175 C 206.155 205.686 158.207 239.934 140.261 290.7 C 138.657 295.273 138.932 300.301 141.024 304.672 C 143.115 309.044 146.859 312.411 151.426 314.031 C 154.46 315.108 157.724 315.366 160.889 314.78 C 164.054 314.194 167.01 312.784 169.457 310.693 C 171.904 308.601 173.757 305.902 174.829 302.866 C 187.668 266.549 221.632 242.243 260.14 241.818 L 699.86 241.818 C 750.671 241.818 791.469 282.615 791.469 333.426 L 791.469 626.574 C 791.469 677.385 750.671 718.182 699.86 718.182 L 589.93 718.182 C 585.073 718.182 580.409 720.114 576.975 723.548 C 573.54 726.983 571.608 731.647 571.608 736.504 C 571.608 741.361 573.54 746.025 576.975 749.459 C 580.409 752.894 585.073 754.826 589.93 754.826 L 699.86 754.826 C 770.475 754.826 828.112 697.188 828.112 626.574 L 828.112 333.426 C 828.112 262.812 770.475 205.175 699.86 205.175 L 260.14 205.175 C 260.092 205.174 260.044 205.174 259.996 205.175 Z M 150.209 425.035 C 145.352 425.035 140.689 426.967 137.254 430.401 C 133.819 433.836 131.888 438.499 131.888 443.357 C 131.888 448.214 133.819 452.877 137.254 456.312 C 140.689 459.747 145.352 461.678 150.209 461.678 C 302.208 461.678 425.035 584.505 425.035 736.504 C 425.035 741.361 426.967 746.025 430.401 749.459 C 433.836 752.894 438.499 754.826 443.357 754.826 C 448.214 754.826 452.877 752.894 456.312 749.459 C 459.747 746.025 461.678 741.361 461.678 736.504 C 461.678 564.701 322.012 425.035 150.209 425.035 Z M 150.209 571.609 C 145.352 571.609 140.689 573.54 137.254 576.975 C 133.819 580.41 131.888 585.073 131.888 589.93 C 131.888 594.788 133.819 599.451 137.254 602.886 C 140.689 606.32 145.352 608.252 150.209 608.252 C 221.258 608.252 278.461 665.455 278.461 736.504 C 278.461 741.361 280.393 746.025 283.828 749.459 C 287.262 752.894 291.926 754.826 296.783 754.826 C 301.64 754.826 306.304 752.894 309.738 749.459 C 313.173 746.025 315.105 741.361 315.105 736.504 C 315.105 645.652 241.062 571.609 150.209 571.609 Z M 150.209 718.182 C 145.352 718.182 140.689 720.114 137.254 723.548 C 133.819 726.983 131.888 731.647 131.888 736.504 C 131.888 741.361 133.819 746.025 137.254 749.459 C 140.689 752.894 145.352 754.826 150.209 754.826 L 150.567 754.826 C 155.425 754.826 160.088 752.894 163.523 749.459 C 166.957 746.025 168.889 741.361 168.889 736.504 C 168.889 731.647 166.957 726.983 163.523 723.548 C 160.088 720.114 155.425 718.182 150.567 718.182 Z",
    "revanced_hide_category_bar" to "M 342.08 364.15 L 456.77 176.38 Q 461 170.15 467.19 167.04 Q 473.38 163.92 480.23 163.92 Q 487.08 163.92 493.65 167.04 Q 500.23 170.15 504.46 176.38 L 619.15 364.15 Q 623.38 371 623.27 378.81 Q 623.15 386.62 619.54 392.85 Q 615.92 399.08 610.02 402.69 Q 604.11 406.31 595.46 406.31 L 365 406.31 Q 356.61 406.31 350.32 402.47 Q 344.03 398.63 341.31 392.85 Q 338.08 386.86 337.96 379.12 Q 337.85 371.38 342.08 364.15 Z M 702.54 849.23 Q 640.46 849.23 598.54 806.92 Q 556.62 764.62 556.62 702.54 Q 556.62 640.46 598.54 598.54 Q 640.46 556.62 702.54 556.62 Q 764.62 556.62 806.92 598.54 Q 849.23 640.46 849.23 702.54 Q 849.23 764.62 806.92 806.92 Q 764.62 849.23 702.54 849.23 Z M 150.77 798.82 L 150.77 603.13 Q 150.77 592.1 158.74 583.86 Q 166.71 575.62 178.49 575.62 L 374.18 575.62 Q 385.96 575.62 393.83 583.96 Q 401.69 592.3 401.69 603.33 L 401.69 799.03 Q 401.69 810.81 393.72 818.67 Q 385.75 826.54 373.97 826.54 L 178.28 826.54 Q 166.5 826.54 158.63 818.57 Q 150.77 810.6 150.77 798.82 Z M 702.99 818.46 Q 750.92 818.46 784.69 784.63 Q 818.46 750.8 818.46 702.48 Q 818.46 654.15 784.63 620.77 Q 750.8 587.38 702.48 587.38 Q 654.15 587.38 620.77 620.91 Q 587.38 654.43 587.38 702.99 Q 587.38 750.92 620.91 784.69 Q 654.43 818.46 702.99 818.46 Z M 181.54 795.77 L 370.92 795.77 L 370.92 606.38 L 181.54 606.38 L 181.54 795.77 Z M 369.77 375.54 L 591.46 375.54 L 480.23 198.38 L 369.77 375.54 Z M 480.23 375.54 Z M 370.92 606.38 Z M 702.92 702.92 Z",
    "revanced_hide_floating_button" to "M 135.38 760 Q 128.85 760 124.42 755.52 Q 120 751.03 120 744.4 Q 120 737.77 124.42 733.5 Q 128.85 729.23 135.38 729.23 L 784.62 729.23 Q 793.85 729.23 801.54 721.54 Q 809.23 713.85 809.23 704.62 L 809.23 215.38 Q 809.23 208.85 813.72 204.42 Q 818.2 200 824.83 200 Q 831.46 200 835.73 204.42 Q 840 208.85 840 215.38 L 840 704.62 Q 840 727.67 823.84 743.84 Q 807.67 760 784.62 760 L 135.38 760 Z M 418.08 624.62 Q 406.31 624.62 398.35 616.65 Q 390.38 608.69 390.38 596.92 L 390.38 416.85 Q 390.38 405.08 398.35 397.12 Q 406.31 389.15 418.08 389.15 L 676.92 389.15 Q 688.69 389.15 696.65 397.12 Q 704.62 405.08 704.62 416.85 L 704.62 596.92 Q 704.62 608.69 696.65 616.65 Q 688.69 624.62 676.92 624.62 L 418.08 624.62 Z",
    "revanced_hide_tap_to_update_button" to "M 482.23 800 Q 415.69 800 357.38 774.58 Q 299.08 749.15 255.35 705.92 Q 211.62 662.69 186.19 604 Q 160.77 545.31 160.77 478.77 Q 160.77 413 186.19 354.92 Q 211.62 296.85 255.35 253.35 Q 299.08 209.85 357.38 184.92 Q 415.69 160 482.23 160 Q 549.92 160 611.42 188.46 Q 672.92 216.92 719.54 266.38 L 719.54 165 L 750.31 165 L 750.31 316.85 L 599 316.85 L 599 286.08 L 695.54 286.08 Q 653.08 242 598.19 216.38 Q 543.31 190.77 482.23 190.77 Q 361.08 190.77 276.31 273.96 Q 191.54 357.15 191.54 477.31 Q 191.54 598.92 276.08 684.08 Q 360.62 769.23 482.23 769.23 Q 596.46 769.23 677.85 691.62 Q 759.23 614 768.46 501.31 L 799.23 501.31 Q 791.54 628.23 700.23 714.12 Q 608.92 800 482.23 800 Z M 612.69 631.46 L 465.62 485.62 L 465.62 278.54 L 496.38 278.54 L 496.38 472.92 L 634.92 609.23 L 612.69 631.46 Z",
    "revanced_hide_history_button" to "M 477 800 Q 350.308 800 259 714.116 Q 167.692 628.231 160 501.308 L 190.769 501.308 Q 200 614 281.385 691.615 Q 362.769 769.231 477 769.231 Q 598.615 769.231 683.154 684.077 Q 767.692 598.923 767.692 477.308 Q 767.692 357.154 682.923 273.961 Q 598.154 190.769 477 190.769 Q 415.923 190.769 361.038 216.385 Q 306.154 242 263.692 286.077 L 360.231 286.077 L 360.231 316.846 L 208.923 316.846 L 208.923 165 L 239.692 165 L 239.692 266.385 Q 286.307 216.923 347.808 188.461 Q 409.308 160 477 160 Q 543.539 160 601.846 184.923 Q 660.154 209.846 703.885 253.346 Q 747.616 296.846 773.039 354.923 Q 798.462 413 798.462 478.769 Q 798.462 545.308 773.039 604 Q 747.616 662.692 703.885 705.923 Q 660.154 749.154 601.846 774.577 Q 543.539 800 477 800 Z M 612.692 631.462 L 465.615 485.615 L 465.615 278.538 L 496.385 278.538 L 496.385 472.923 L 634.923 609.231 L 612.692 631.462 Z",
    "revanced_hide_notification_button" to "settings_header_notifications",
    "revanced_hide_search_button" to "M 793.545 821.183 L 601.814 629.408 C 577.478 651.383 549.139 668.191 516.736 679.649 C 484.347 691.241 451.69 697.008 418.943 697.008 C 340.661 697.008 274.391 670.013 220.131 615.859 C 165.917 561.778 138.787 495.866 138.787 418.063 C 138.787 340.289 165.887 274.317 219.922 220.057 C 273.973 165.948 339.929 138.818 417.658 138.818 C 495.402 138.818 561.583 165.872 616.097 219.953 C 670.685 274.108 697.949 339.99 697.949 417.764 C 697.949 451.481 691.883 484.587 679.753 517.035 C 667.696 549.438 650.815 577.883 629.108 602.114 L 821.213 792.664 L 793.545 821.183 Z M 418.644 659.227 C 486.393 659.227 543.522 635.952 590.147 589.505 C 636.757 543.014 660.108 485.827 660.108 417.928 C 660.108 349.999 636.757 292.782 590.147 246.351 C 543.522 199.815 486.393 176.659 418.644 176.659 C 350.805 176.659 293.453 199.815 246.723 246.351 C 199.979 292.782 176.628 349.999 176.628 417.928 C 176.628 485.827 199.979 543.014 246.723 589.505 C 293.453 635.952 350.805 659.227 418.644 659.227 Z",
    "morphe_music_hide_you_may_also_like_section" to "revanced_hide_search_button",
    "revanced_hide_navigation_search_tab" to "revanced_hide_search_button",
    "revanced_hide_flyout_menu_dont_recommend_artist" to "revanced_hide_flyout_menu_not_interested",
    "revanced_hide_sound_search_button" to "M 388.417 669.23 L 388.417 290.77 C 388.417 286.41 389.91 282.757 392.897 279.81 C 395.883 276.857 399.587 275.38 404.007 275.38 C 407.92 275.38 411.43 276.857 414.537 279.81 C 417.637 282.757 419.187 286.41 419.187 290.77 L 419.187 669.23 C 419.187 673.59 417.57 677.243 414.337 680.19 C 411.097 683.143 407.39 684.62 403.217 684.62 C 399.043 684.62 395.533 683.143 392.687 680.19 C 389.84 677.243 388.417 673.59 388.417 669.23 Z M 692.57 613.462 L 692.571 346.435 C 692.761 342.451 694.675 338.035 697.293 335.18 C 700.149 332.606 704.477 330.684 708.559 330.684 C 712.337 330.684 716.644 332.734 719.509 335.261 C 722.241 338.138 724.076 342.542 724.274 346.538 L 724.272 613.58 C 724.054 617.618 721.993 622.078 719.149 624.944 C 716.174 627.458 711.91 629.316 708.009 629.316 C 704.041 629.316 699.653 627.171 696.91 624.584 C 694.409 621.718 692.74 617.399 692.57 613.462 Z M 235.727 516.92 L 235.727 443.08 C 235.727 438.72 237.22 435.067 240.207 432.12 C 243.2 429.167 246.907 427.69 251.327 427.69 C 255.747 427.69 259.38 429.167 262.227 432.12 C 265.073 435.067 266.497 438.72 266.497 443.08 L 266.497 516.92 C 266.497 521.28 265 524.933 262.007 527.88 C 259.02 530.833 255.317 532.31 250.897 532.31 C 246.477 532.31 242.843 530.833 239.997 527.88 C 237.15 524.933 235.727 521.28 235.727 516.92 Z M 540.347 824.62 L 540.347 135.38 C 540.347 131.027 541.84 127.373 544.827 124.42 C 547.82 121.473 551.527 120 555.947 120 C 560.367 120 564 121.473 566.847 124.42 C 569.687 127.373 571.107 131.027 571.107 135.38 L 571.107 824.62 C 571.107 828.973 569.613 832.627 566.627 835.58 C 563.633 838.527 559.927 840 555.507 840 C 551.087 840 547.453 838.527 544.607 835.58 C 541.767 832.627 540.347 828.973 540.347 824.62 Z",
    "revanced_hide_voice_search_button" to "M 462.175 693.294 C 323.675 683.989 212.625 567.2 212.625 426.525 C 212.625 416.686 220.611 408.7 230.45 408.7 C 240.289 408.7 248.275 416.686 248.275 426.525 C 248.275 553.653 352.872 658.25 480 658.25 C 607.128 658.25 711.725 553.653 711.725 426.525 C 711.725 416.686 719.711 408.7 729.55 408.7 C 739.389 408.7 747.375 416.686 747.375 426.525 C 747.375 567.2 636.325 683.989 497.825 693.294 L 497.825 800.85 L 622.6 800.85 C 632.439 800.85 640.425 808.836 640.425 818.675 C 640.425 828.514 632.439 836.5 622.6 836.5 L 337.4 836.5 C 327.561 836.5 319.575 828.514 319.575 818.675 C 319.575 808.836 327.561 800.85 337.4 800.85 L 462.175 800.85 L 462.175 693.294 Z M 355.225 248.275 C 355.225 179.827 411.552 123.5 480 123.5 C 548.448 123.5 604.775 179.827 604.775 248.275 L 604.775 426.525 C 604.775 494.973 548.448 551.3 480 551.3 C 411.552 551.3 355.225 494.973 355.225 426.525 L 355.225 248.275 Z M 390.875 248.275 L 390.875 426.525 C 390.875 475.401 431.124 515.65 480 515.65 C 528.876 515.65 569.125 475.401 569.125 426.525 L 569.125 248.275 C 569.125 199.399 528.876 159.15 480 159.15 C 431.124 159.15 390.875 199.399 390.875 248.275 Z",

    // Action bar
    "revanced_hide_action_button_like_dislike" to "settings_header_recommendations",
    "revanced_hide_action_button_lyrics" to "revanced_preference_screen_lyrics",
    "revanced_hide_action_button_comment" to "M 123.522 258.227 C 123.522 193.536 176.726 140.332 241.416 140.332 L 718.584 140.332 C 783.274 140.332 836.478 193.536 836.478 258.227 L 836.478 599.061 C 836.478 663.751 783.274 716.955 718.584 716.955 L 554.983 716.955 C 551.848 716.955 548.78 717.773 546.02 719.273 L 372.024 815.933 C 367.627 818.387 362.685 819.682 357.641 819.682 C 341.383 819.682 328.022 806.322 328.022 790.064 L 328.022 735.394 C 328.022 725.203 319.774 716.955 309.583 716.955 L 241.416 716.955 C 176.726 716.955 123.522 663.751 123.522 599.061 L 123.522 258.227 Z M 359.311 685.666 L 359.311 755.878 C 359.311 762.422 362.787 768.455 368.411 771.761 C 374.035 775.067 380.988 775.169 386.714 772 L 530.818 691.904 L 542.1 685.666 L 718.584 685.666 C 766.096 685.666 805.19 646.573 805.19 599.061 L 805.19 258.227 C 805.19 210.714 766.096 171.621 718.584 171.621 L 241.416 171.621 C 193.904 171.621 154.81 210.714 154.81 258.227 L 154.81 599.061 C 154.81 646.573 193.904 685.666 241.416 685.666 L 359.311 685.666 Z M 293.939 496.81 C 293.939 488.221 300.994 481.166 309.583 481.166 L 514.083 481.166 C 522.672 481.166 529.728 488.221 529.728 496.81 C 529.728 505.399 522.672 512.455 514.083 512.455 L 309.583 512.455 C 300.994 512.455 293.939 505.399 293.939 496.81 Z M 309.583 344.833 L 650.417 344.833 C 659.006 344.833 666.061 351.888 666.061 360.477 C 666.061 369.066 659.006 376.121 650.417 376.121 L 309.583 376.121 C 300.994 376.121 293.939 369.066 293.939 360.477 C 293.939 351.888 300.994 344.833 309.583 344.833 Z",
    "revanced_hide_action_button_add_to_playlist" to "M 835.42 506.992 L 689.452 506.992 L 689.452 652.961 L 648.468 652.961 L 648.468 506.992 L 502.501 506.992 L 502.501 466.008 L 648.468 466.008 L 648.468 320.039 L 689.452 320.039 L 689.452 466.008 L 835.42 466.008 L 835.42 506.992 Z M 124.579 598.977 L 410.517 598.977 L 410.517 629.469 L 124.579 629.469 L 124.579 598.977 Z M 124.579 453.008 L 410.517 453.008 L 410.517 483.5 L 124.579 483.5 L 124.579 453.008 Z M 556.485 337.531 L 124.579 337.531 L 124.579 307.039 L 556.485 307.039 L 556.485 337.531 Z",
    "revanced_hide_action_button_details" to "M 175.134 723.655 C 166.776 723.655 160 716.879 160 708.521 L 160 708.019 C 160 699.661 166.776 692.885 175.134 692.885 L 544.866 692.885 C 553.224 692.885 560 699.661 560 708.019 L 560 708.521 C 560 716.879 553.224 723.655 544.866 723.655 L 175.134 723.655 Z M 175.134 571.725 C 171.121 571.725 167.271 570.131 164.433 567.292 C 161.595 564.454 160 560.605 160 556.591 L 160 556.099 C 160 552.085 161.595 548.236 164.433 545.398 C 167.271 542.559 171.121 540.965 175.134 540.965 L 784.866 540.965 C 788.879 540.965 792.729 542.559 795.567 545.398 C 798.405 548.236 800 552.085 800 556.099 L 800 556.591 C 800 560.605 798.405 564.454 795.567 567.292 C 792.729 570.131 788.879 571.725 784.866 571.725 L 175.134 571.725 Z M 175.134 419.035 C 166.776 419.035 160 412.259 160 403.901 L 160 403.399 C 160 395.041 166.776 388.265 175.134 388.265 L 544.866 388.265 C 553.224 388.265 560 395.041 560 403.399 L 560 403.901 C 560 412.259 553.224 419.035 544.866 419.035 L 175.134 419.035 Z M 175.134 267.115 C 171.121 267.115 167.271 265.521 164.433 262.682 C 161.595 259.844 160 255.995 160 251.981 L 160 251.479 C 160 247.465 161.595 243.616 164.433 240.778 C 167.271 237.939 171.121 236.345 175.134 236.345 L 784.866 236.345 C 788.879 236.345 792.729 237.939 795.567 240.778 C 798.405 243.616 800 247.465 800 251.479 L 800 251.981 C 800 255.995 798.405 259.844 795.567 262.682 C 792.729 265.521 788.879 267.115 784.866 267.115 L 175.134 267.115 Z",
    "revanced_hide_action_button_share" to "M 169.623 730.074 C 165.809 734.385 159.67 735.784 154.364 733.553 C 149.058 731.321 145.766 725.954 146.18 720.213 C 146.477 715.636 146.774 711.41 147.05 708.041 L 147.052 708.023 C 158.759 563.875 195.017 464.721 261.103 407.343 C 304.01 370.09 359.366 351.114 427.564 348.312 C 427.828 348.301 428.105 348.29 428.392 348.278 C 438.621 347.857 446.7 339.445 446.707 329.207 C 446.708 328.899 446.708 328.617 446.708 328.365 L 446.708 181.463 C 446.711 173.898 452.936 167.674 460.501 167.674 C 463.763 167.674 466.922 168.832 469.412 170.939 L 800.397 451.018 L 800.406 451.026 C 808.935 458.234 813.855 468.834 813.855 480 C 813.855 491.167 808.935 501.766 800.406 508.974 L 800.397 508.982 L 469.412 789.062 C 466.922 791.169 463.763 792.327 460.501 792.327 C 452.936 792.327 446.711 786.103 446.708 778.538 L 446.708 631.837 C 446.708 626.541 444.604 621.463 440.859 617.719 C 437.114 613.975 432.035 611.873 426.74 611.875 L 426.739 611.875 C 403.441 611.882 380.161 613.185 357.008 615.78 L 356.768 615.808 C 286.956 624.489 242.793 649.501 178.046 720.651 L 177.926 720.783 L 169.69 729.999 L 169.623 730.074 Z M 474.295 328.311 C 474.295 353.826 454.175 374.802 428.682 375.865 L 428.681 375.865 C 339.559 379.559 282.847 411.446 243.62 468.363 C 218.249 505.142 198.006 556.304 185.391 625.489 C 183.897 633.683 176.8 684.213 176.8 684.213 C 176.8 684.213 211.004 649.86 217.506 644.655 C 230.785 634.026 244.991 624.612 259.955 616.526 C 311.424 589.245 364.338 585.024 426.195 584.32 L 426.207 584.32 C 438.908 584.169 451.141 589.109 460.175 598.038 C 469.21 606.966 474.295 619.139 474.295 631.841 L 474.295 705.731 L 474.858 749.841 L 507.152 720.972 L 773.965 495.241 L 773.966 495.24 C 778.449 491.447 781.035 485.873 781.035 480.001 C 781.036 474.129 778.45 468.554 773.968 464.761 L 773.966 464.761 L 507.153 238.996 C 501.219 233.975 474.196 211.125 474.196 211.125 C 474.196 211.125 474.295 246.462 474.295 254.236 L 474.295 328.311 Z",
    "revanced_hide_action_button_download" to "settings_header_downloads_and_storage",
    "revanced_hide_action_button_radio" to "M 422.104 386.98 L 583.72 479.994 L 422.104 573.399 Z M 346.939 350.115 L 325.211 328.692 L 325.212 328.691 C 286.868 367.592 263.417 419.864 263.417 480 C 263.417 540.137 286.859 592.393 325.198 631.293 L 325.197 631.293 L 346.944 609.545 L 346.945 609.546 C 314.561 576.347 294.014 531.493 294.014 480 C 294.014 428.508 314.559 383.655 346.939 350.115 Z M 634.801 328.707 L 634.802 328.707 L 613.055 350.455 L 613.054 350.454 C 645.442 383.655 665.986 428.508 665.986 480 C 665.986 531.493 645.436 576.361 613.045 609.901 L 634.793 631.649 L 634.792 631.65 C 673.135 592.398 696.583 540.137 696.583 480 C 696.583 419.864 673.14 367.607 634.801 328.707 Z M 243.391 246.873 L 221.977 225.152 L 221.978 225.152 C 156.934 290.764 117.029 379.607 117.029 480 C 117.029 580.394 156.94 669.249 221.992 734.863 L 243.736 713.119 L 243.736 713.12 C 184.646 653.203 147.627 571.747 147.627 480 C 147.627 388.254 184.649 306.786 243.391 246.873 Z M 738.009 225.137 L 716.264 246.882 L 716.264 246.881 C 775.353 306.797 812.374 388.254 812.374 480 C 812.374 571.747 775.356 653.2 716.623 713.113 L 715.93 713.82 L 716.623 713.113 L 738.368 734.857 C 803.062 669.243 842.97 580.394 842.97 480 C 842.97 379.607 803.059 290.752 738.009 225.137 Z",
    "revanced_hide_action_button_live_chat_replay" to "M 729.13 720.143 L 729.085 720.188 C 721.029 720.764 714.681 727.473 714.681 735.677 L 714.681 782.111 C 714.681 795.991 703.274 807.398 689.393 807.398 C 685.087 807.398 680.868 806.292 677.114 804.197 L 529.333 722.101 C 527.009 720.837 524.424 720.148 521.783 720.148 L 462.581 720.148 C 462.508 720.148 462.45 720.089 462.45 720.016 L 462.45 693.442 C 462.45 693.368 462.508 693.31 462.581 693.31 L 532.725 693.31 C 532.747 693.31 532.77 693.316 532.789 693.326 L 542.371 698.625 L 664.764 766.653 C 669.587 769.322 675.443 769.236 680.18 766.451 C 684.916 763.667 687.843 758.587 687.843 753.075 L 687.843 693.442 C 687.843 693.368 687.903 693.31 687.975 693.31 L 728.108 693.31 L 729.084 693.306 C 768.923 692.776 801.534 659.84 801.534 619.885 L 801.534 253.354 C 801.534 253.281 801.592 253.223 801.665 253.223 L 828.239 253.223 C 828.312 253.223 828.371 253.281 828.371 253.354 L 828.371 619.885 C 828.371 674.559 783.682 719.586 729.13 720.143 Z M 729.08 720.056 L 729.084 720.141 L 729.085 720.143 L 729.085 720.056 L 729.08 720.056 Z M 131.629 252.867 C 131.629 197.85 176.877 152.602 231.893 152.602 L 637.169 152.602 C 692.185 152.602 737.433 197.85 737.433 252.867 L 737.433 542.35 C 737.433 597.365 692.185 642.613 637.169 642.613 L 498.217 642.613 C 495.576 642.613 492.993 643.302 490.667 644.566 L 342.887 726.662 C 339.133 728.757 334.913 729.863 330.607 729.863 C 316.726 729.863 305.319 718.456 305.319 704.575 L 305.319 658.142 C 305.319 649.56 298.372 642.613 289.79 642.613 L 231.893 642.613 C 176.877 642.613 131.629 597.365 131.629 542.35 L 131.629 252.867 Z M 332.157 615.906 L 332.157 675.54 C 332.157 681.051 335.085 686.132 339.821 688.916 C 344.557 691.701 350.414 691.787 355.236 689.118 L 477.629 621.09 L 487.211 615.791 C 487.231 615.781 487.253 615.775 487.275 615.775 L 637.169 615.775 C 677.451 615.775 710.595 582.631 710.595 542.35 L 710.595 252.867 C 710.595 212.584 677.451 179.441 637.169 179.441 L 231.893 179.441 C 191.611 179.441 158.467 212.584 158.467 252.867 L 158.467 542.35 C 158.467 582.631 191.611 615.775 231.893 615.775 L 332.025 615.775 C 332.098 615.775 332.157 615.833 332.157 615.906 Z",

    // Flyout menu
    "revanced_hide_flyout_menu_like_dislike" to "settings_header_recommendations",
    "revanced_hide_flyout_menu_add_to_queue" to "M 546.4 312.25 L 151 312.25 L 151 284.8 L 546.4 284.8 L 546.4 312.25 Z M 809 374.15 L 675.2 374.15 L 675.2 600.37 L 674.93 600.917 L 674.881 602.426 L 674.87 602.672 C 674.423 623.314 666.047 640.647 651.935 654.022 C 638.147 667.701 620.56 675.2 599.575 675.2 C 578.132 675.2 560.236 667.17 546.108 653.042 C 531.98 638.914 523.95 621.018 523.95 599.575 C 523.95 578.132 531.98 560.236 546.108 546.108 C 560.236 531.98 578.132 523.95 599.575 523.95 C 617.26 523.95 631.904 529.247 644.895 539.369 L 657.75 549.185 L 657.75 289.8 L 809 289.8 L 809 374.15 Z M 412.6 579.85 L 151 579.85 L 151 552.4 L 412.6 552.4 L 412.6 579.85 Z M 412.6 446.05 L 151 446.05 L 151 418.6 L 412.6 418.6 L 412.6 446.05 Z",
    "revanced_hide_flyout_menu_captions" to "M 215.384 760 Q 192.327 760 176.163 743.837 Q 160 727.673 160 704.616 L 160 255.384 Q 160 232.327 176.163 216.163 Q 192.327 200 215.384 200 L 744.616 200 Q 767.673 200 783.837 216.163 Q 800 232.327 800 255.384 L 800 704.616 Q 800 727.673 783.837 743.837 Q 767.673 760 744.616 760 L 215.384 760 Z M 215.384 729.231 L 744.616 729.231 Q 753.846 729.231 761.539 721.539 Q 769.231 713.846 769.231 704.616 L 769.231 255.384 Q 769.231 246.154 761.539 238.461 Q 753.846 230.769 744.616 230.769 L 215.384 230.769 Q 206.154 230.769 198.461 238.461 Q 190.769 246.154 190.769 255.384 L 190.769 704.616 Q 190.769 713.846 198.461 721.539 Q 206.154 729.231 215.384 729.231 Z M 306.154 587.462 L 405.846 587.462 Q 421.654 587.462 432.981 576.135 Q 444.308 564.808 444.308 549 L 444.308 532.385 L 413.538 532.385 L 413.538 544.385 Q 413.538 549 409.692 552.846 Q 405.846 556.692 401.231 556.692 L 310.769 556.692 Q 306.154 556.692 302.308 552.846 Q 298.461 549 298.461 544.385 L 298.461 415.615 Q 298.461 411 302.308 407.154 Q 306.154 403.308 310.769 403.308 L 401.231 403.308 Q 405.846 403.308 409.692 407.154 Q 413.538 411 413.538 415.615 L 413.538 429.154 L 444.308 429.154 L 444.308 411 Q 444.308 395.192 432.981 383.865 Q 421.654 372.538 405.846 372.538 L 306.154 372.538 Q 290.346 372.538 279.019 383.865 Q 267.692 395.192 267.692 411 L 267.692 549 Q 267.692 564.808 279.019 576.135 Q 290.346 587.462 306.154 587.462 Z M 555.154 587.462 L 654.077 587.462 Q 669.923 587.462 681.231 575.76 Q 692.539 564.058 692.539 549 L 692.539 532.385 L 661.769 532.385 L 661.769 544.385 Q 661.769 549 657.923 552.846 Q 654.077 556.692 649.462 556.692 L 559.769 556.692 Q 555.154 556.692 551.308 552.846 Q 547.462 549 547.462 544.385 L 547.462 415.615 Q 547.462 411 551.308 407.154 Q 555.154 403.308 559.769 403.308 L 649.462 403.308 Q 654.077 403.308 657.923 407.154 Q 661.769 411 661.769 415.615 L 661.769 429.154 L 692.539 429.154 L 692.539 411 Q 692.539 395.942 681.231 384.24 Q 669.923 372.538 654.077 372.538 L 555.154 372.538 Q 539.308 372.538 528 384.24 Q 516.692 395.942 516.692 411 L 516.692 549 Q 516.692 564.058 528 575.76 Q 539.308 587.462 555.154 587.462 Z M 190.769 729.231 L 190.769 230.769 L 190.769 729.231 Z",
    "revanced_hide_flyout_menu_delete_playlist" to "M 295.62 800 Q 273.37 800 256.8 783.43 Q 240.23 766.87 240.23 744.62 L 240.23 226.15 L 215.38 226.15 Q 208.85 226.15 204.42 221.67 Q 200 217.18 200 210.55 Q 200 203.92 204.42 199.65 Q 208.85 195.38 215.38 195.38 L 354.15 195.38 Q 354.15 184.69 362.02 176.96 Q 369.88 169.23 380.31 169.23 L 579.69 169.23 Q 590.12 169.23 597.98 177.1 Q 605.85 184.96 605.85 195.38 L 744.62 195.38 Q 751.15 195.38 755.58 199.87 Q 760 204.35 760 210.98 Q 760 217.62 755.58 221.88 Q 751.15 226.15 744.62 226.15 L 719.77 226.15 L 719.77 744.62 Q 719.77 766.87 703.2 783.43 Q 686.63 800 664.38 800 L 295.62 800 Z M 689 226.15 L 271 226.15 L 271 744.62 Q 271 755.38 278.31 762.31 Q 285.62 769.23 295.62 769.23 L 664.38 769.23 Q 674.38 769.23 681.69 762.31 Q 689 755.38 689 744.62 L 689 226.15 Z M 411.06 686.31 Q 417.69 686.31 421.96 681.88 Q 426.23 677.46 426.23 670.92 L 426.23 323.46 Q 426.23 317.67 421.75 312.87 Q 417.26 308.08 410.63 308.08 Q 404 308.08 399.73 312.87 Q 395.46 317.67 395.46 323.46 L 395.46 670.92 Q 395.46 677.46 399.95 681.88 Q 404.43 686.31 411.06 686.31 Z M 549.37 686.31 Q 556 686.31 560.27 681.88 Q 564.54 677.46 564.54 670.92 L 564.54 323.46 Q 564.54 317.67 560.05 312.87 Q 555.57 308.08 548.94 308.08 Q 542.31 308.08 538.04 312.87 Q 533.77 317.67 533.77 323.46 L 533.77 670.92 Q 533.77 677.46 538.25 681.88 Q 542.74 686.31 549.37 686.31 Z M 271 226.15 L 271 769.23 L 271 226.15 Z",
    "revanced_hide_flyout_menu_dismiss_queue" to "M 824.486 638.927 L 793.746 669.666 L 707.078 582.998 L 620.41 669.666 L 589.67 638.927 L 676.339 552.259 L 589.67 465.59 L 620.41 434.851 L 707.078 521.519 L 793.746 434.851 L 824.486 465.59 L 737.817 552.259 L 824.486 638.927 Z M 514.846 624.951 L 104.536 624.951 L 104.536 593.105 L 514.846 593.105 L 514.846 624.951 Z M 514.846 473.566 L 104.536 473.566 L 104.536 441.719 L 514.846 441.719 L 514.846 473.566 Z M 855.463 322.18 L 104.536 322.18 L 104.536 290.334 L 855.463 290.334 L 855.463 322.18 Z",
    "revanced_hide_flyout_menu_download" to "settings_header_downloads_and_storage",
    "revanced_hide_flyout_menu_edit_playlist" to "M 544.005 339.586 L 619.928 415.509 L 620.635 416.216 L 621.342 416.923 L 622.049 417.63 L 622.756 418.337 L 622.049 419.044 L 621.342 419.751 L 620.635 420.458 L 619.928 421.165 L 293.524 747.568 L 293.231 747.861 L 292.938 748.154 L 292.645 748.447 L 292.352 748.74 L 210.774 748.74 L 210.774 667.161 L 211.067 666.868 L 211.36 666.575 L 211.653 666.282 L 211.946 665.989 L 538.349 339.586 M 541.177 302.322 L 186.328 657.17 L 186.328 773.186 L 302.343 773.186 L 657.192 418.337 L 541.177 302.322 Z M 659.187 224.404 L 736.083 301.3 L 736.79 302.007 L 737.497 302.714 L 738.204 303.421 L 738.911 304.128 L 738.204 304.835 L 737.497 305.542 L 736.79 306.249 L 736.083 306.956 L 699.095 343.944 L 698.388 344.651 L 697.681 345.358 L 696.974 346.065 L 696.267 346.772 L 695.56 346.065 L 694.853 345.358 L 694.146 344.651 L 693.439 343.944 L 616.543 267.048 L 615.836 266.341 L 615.129 265.634 L 614.422 264.927 L 613.715 264.22 L 614.422 263.513 L 615.129 262.806 L 615.836 262.099 L 616.543 261.392 L 653.531 224.404 M 656.359 186.815 L 579.279 263.895 L 696.592 381.208 L 773.672 304.128 L 656.359 186.815 Z",
    "revanced_hide_flyout_menu_go_to_album" to "M 480 612.46 Q 536.15 612.46 575.77 574.19 Q 615.38 535.92 615.38 480 Q 615.38 423.62 575.88 384.12 Q 536.38 344.62 480 344.62 Q 424.08 344.62 385.81 384.23 Q 347.54 423.85 347.54 480 Q 347.54 535.92 385.81 574.19 Q 424.08 612.46 480 612.46 Z M 480 520 Q 463 520 451.5 508.5 Q 440 497 440 480 Q 440 463 451.5 451.5 Q 463 440 480 440 Q 497 440 508.5 451.5 Q 520 463 520 480 Q 520 497 508.5 508.5 Q 497 520 480 520 Z M 480.13 840 Q 405.69 840 340.34 811.66 Q 274.99 783.32 225.86 734.24 Q 176.73 685.16 148.37 619.87 Q 120 554.58 120 480.13 Q 120 405.46 148.34 339.72 Q 176.68 273.99 225.76 225.36 Q 274.84 176.73 340.13 148.37 Q 405.42 120 479.87 120 Q 554.54 120 620.28 148.34 Q 686.01 176.68 734.64 225.26 Q 783.27 273.84 811.63 339.52 Q 840 405.19 840 479.87 Q 840 554.31 811.66 619.66 Q 783.32 685.01 734.74 734.14 Q 686.16 783.27 620.48 811.63 Q 554.81 840 480.13 840 Z M 480 809.23 Q 617.38 809.23 713.31 713.19 Q 809.23 617.15 809.23 480 Q 809.23 342.62 713.31 246.69 Q 617.38 150.77 480 150.77 Q 342.85 150.77 246.81 246.69 Q 150.77 342.62 150.77 480 Q 150.77 617.15 246.81 713.19 Q 342.85 809.23 480 809.23 Z M 480 480 Z",
    "revanced_hide_flyout_menu_go_to_artist" to "M 696.27 744.62 Q 660.38 744.62 637.15 721.43 Q 613.92 698.24 613.92 662.35 Q 613.92 626.46 637.12 603.23 Q 660.32 580 696.62 580 Q 712.85 580 726.08 584.77 Q 739.31 589.54 748 599.08 L 748 421.54 Q 748 409.77 756.34 401.81 Q 764.67 393.85 775.69 393.85 L 833.85 393.85 Q 844.27 393.85 852.13 401.42 Q 860 408.99 860 420.19 Q 860 430.69 852.13 438.42 Q 844.27 446.15 833.85 446.15 L 778.54 446.15 L 778.54 661.92 Q 778.54 698.22 755.35 721.42 Q 732.16 744.62 696.27 744.62 Z M 149.23 744.62 Q 137.46 744.62 129.5 736.65 Q 121.54 728.69 121.54 716.92 L 121.54 686.77 Q 121.54 663.23 135.46 641.42 Q 149.38 619.62 176.46 606.92 Q 240.69 578.54 294.05 566.19 Q 347.41 553.85 401.54 553.85 Q 433.46 553.85 461.58 557.58 Q 489.69 561.31 517.77 568.77 Q 525.31 571.46 527.23 576.46 Q 529.15 581.45 528.31 586.42 Q 527.46 591.38 523.46 594.54 Q 519.46 597.69 513.38 596 Q 489 590.31 459.97 587.46 Q 430.93 584.62 401.54 584.62 Q 348.15 584.62 297.92 595.62 Q 247.69 606.62 190.46 634 Q 171.08 642.84 161.69 657.77 Q 152.31 672.7 152.31 686.77 L 152.31 713.85 L 508.92 713.85 Q 516.62 713.85 520.46 718.55 Q 524.31 723.26 524.31 728.91 Q 524.31 734.56 520.21 739.59 Q 516.12 744.62 507.92 744.62 L 149.23 744.62 Z M 401.54 455.15 Q 352.04 455.15 319.1 422.21 Q 286.15 389.27 286.15 339.38 Q 286.15 289.5 319.1 256.94 Q 352.04 224.38 401.54 224.38 Q 451.04 224.38 483.98 256.94 Q 516.92 289.5 516.92 339.38 Q 516.92 389.27 483.98 422.21 Q 451.04 455.15 401.54 455.15 Z M 401.54 424.38 Q 437.46 424.38 461.81 400.04 Q 486.15 375.69 486.15 339.77 Q 486.15 303.85 461.81 279.5 Q 437.46 255.15 401.54 255.15 Q 365.62 255.15 341.27 279.5 Q 316.92 303.85 316.92 339.77 Q 316.92 375.69 341.27 400.04 Q 365.62 424.38 401.54 424.38 Z M 401.54 339.77 Z M 401.54 713.85 Z",
    "revanced_hide_flyout_menu_go_to_episode" to "settings_header_about_youtube_music",
    "revanced_hide_flyout_menu_go_to_podcast" to "M 464.62 824.62 L 464.62 516.31 Q 452.62 511.15 446.31 501.15 Q 440 491.15 440 480 Q 440 463.92 451.96 451.96 Q 463.92 440 480 440 Q 496.08 440 508.04 451.96 Q 520 463.92 520 480 Q 520 491.15 513.69 500.77 Q 507.38 510.38 495.38 516.31 L 495.38 824.62 Q 495.38 831.46 491.12 835.73 Q 486.85 840 480 840 Q 473.15 840 468.88 835.73 Q 464.62 831.46 464.62 824.62 Z M 243.69 730.31 Q 238.54 735.46 231.19 734.69 Q 223.85 733.92 219.69 728.54 Q 173.23 679.15 146.62 616.27 Q 120 553.38 120 480 Q 120 405.46 148.42 339.77 Q 176.85 274.08 225.46 225.46 Q 274.08 176.85 339.77 148.42 Q 405.46 120 480 120 Q 554.54 120 620.23 148.42 Q 685.92 176.85 734.54 225.46 Q 783.15 274.08 811.58 339.77 Q 840 405.46 840 480 Q 840 552.62 813.38 615.88 Q 786.77 679.15 740.31 728.54 Q 735.38 733.92 728.04 734.81 Q 720.69 735.69 716.31 730.54 Q 711.15 725.38 712.54 718.15 Q 713.92 710.92 719.08 705.54 Q 761.38 661.31 785.31 603.92 Q 809.23 546.54 809.23 480 Q 809.23 342.62 713.31 246.69 Q 617.38 150.77 480 150.77 Q 342.62 150.77 246.69 246.69 Q 150.77 342.62 150.77 480 Q 150.77 546.54 174.31 603.92 Q 197.85 661.31 240.15 705.54 Q 245.31 711.69 247.08 718.42 Q 248.85 725.15 243.69 730.31 Z M 356.69 617.31 Q 351.54 622.46 345.08 621.69 Q 338.62 620.92 333.69 616.31 Q 308.46 588.92 294.23 554.65 Q 280 520.38 280 480 Q 280 396.92 338.46 338.46 Q 396.92 280 480 280 Q 563.08 280 621.54 338.46 Q 680 396.92 680 480 Q 680 519.62 665.77 554.27 Q 651.54 588.92 626.31 616.31 Q 621.38 621.69 615.04 622.19 Q 608.69 622.69 603.54 617.54 Q 599.15 612.38 599.15 605.92 Q 599.15 599.46 604.08 594.85 Q 625.15 572.62 637.19 543.08 Q 649.23 513.54 649.23 480 Q 649.23 409.62 599.81 360.19 Q 550.38 310.77 480 310.77 Q 409.62 310.77 360.19 360.19 Q 310.77 409.62 310.77 480 Q 310.77 513.54 322.81 543.08 Q 334.85 572.62 355.92 594.85 Q 360.85 600.23 361.35 606.19 Q 361.85 612.15 356.69 617.31 Z",
    "revanced_hide_flyout_menu_help" to "M 484.043 686.077 Q 494.615 686.077 502.154 678.111 Q 509.692 670.144 509.692 659.572 Q 509.692 649.769 502.111 641.846 Q 494.529 633.923 483.957 633.923 Q 473.385 633.923 465.461 641.89 Q 457.538 649.856 457.538 659.659 Q 457.538 670.231 465.505 678.154 Q 473.471 686.077 484.043 686.077 Z M 463.615 557 L 495.692 557 Q 496.462 534.077 504.5 516.423 Q 512.539 498.769 538.077 476.154 Q 566.769 449.385 579 427.461 Q 591.231 405.538 591.231 379.134 Q 591.231 333.308 561.04 304.384 Q 530.848 275.461 485.231 275.461 Q 445.461 275.461 414.5 296.5 Q 383.538 317.538 368.077 348.231 L 398.769 360.538 Q 410.538 334.846 430.615 320.5 Q 450.692 306.154 482.231 306.154 Q 521.615 306.154 541.846 327.731 Q 562.077 349.308 562.077 379.077 Q 562.077 400.308 550.615 417.885 Q 539.154 435.461 518 454.154 Q 489.538 480.154 476.577 505.269 Q 463.615 530.385 463.615 557 Z M 480.134 840 Q 405.692 840 340.34 811.661 Q 274.987 783.321 225.859 734.239 Q 176.732 685.157 148.366 619.866 Q 120 554.575 120 480.134 Q 120 405.461 148.339 339.724 Q 176.679 273.987 225.761 225.359 Q 274.843 176.732 340.134 148.366 Q 405.425 120 479.866 120 Q 554.539 120 620.276 148.339 Q 686.013 176.679 734.641 225.261 Q 783.268 273.843 811.634 339.518 Q 840 405.194 840 479.866 Q 840 554.308 811.661 619.66 Q 783.321 685.013 734.739 734.141 Q 686.157 783.268 620.482 811.634 Q 554.806 840 480.134 840 Z M 480 809.231 Q 617.385 809.231 713.308 713.192 Q 809.231 617.154 809.231 480 Q 809.231 342.615 713.308 246.692 Q 617.385 150.769 480 150.769 Q 342.846 150.769 246.808 246.692 Q 150.769 342.615 150.769 480 Q 150.769 617.154 246.808 713.192 Q 342.846 809.231 480 809.231 Z M 480 480 Z",
    "revanced_hide_flyout_menu_not_interested" to "M 480.13 120 C 430.35 120 383.547 129.45 339.72 148.34 C 295.9 167.23 257.78 192.87 225.36 225.26 C 192.94 257.65 167.277 295.73 148.37 339.52 C 129.457 383.3 120 430.08 120 479.87 C 120 529.65 129.447 576.45 148.34 620.28 C 167.233 664.1 192.873 702.22 225.26 734.64 C 257.647 767.06 295.733 792.72 339.52 811.63 C 383.3 830.54 430.083 840 479.87 840 C 529.65 840 576.453 830.55 620.28 811.66 C 664.1 792.77 702.22 767.13 734.64 734.74 C 767.06 702.35 792.723 664.27 811.63 620.48 C 830.543 576.7 840 529.92 840 480.13 C 840 430.35 830.553 383.55 811.66 339.72 C 792.767 295.9 767.127 257.78 734.74 225.36 C 702.353 192.94 664.267 167.28 620.48 148.37 C 576.7 129.46 529.917 120 480.13 120 Z M 480 150.77 C 521.68 150.77 561.483 158.12 599.41 172.81 C 637.343 187.5 671.567 208.87 702.08 236.92 L 236.92 702.08 C 209.54 670.9 188.337 636.45 173.31 598.74 C 158.283 561.03 150.77 521.45 150.77 480 C 150.77 388.16 182.68 310.33 246.5 246.5 C 310.327 182.68 388.16 150.77 480 150.77 Z M 722.85 257.92 C 750.077 288.43 771.28 322.66 786.46 360.59 C 801.64 398.52 809.23 438.32 809.23 480 C 809.23 571.84 777.32 649.67 713.5 713.5 C 649.673 777.32 571.84 809.23 480 809.23 C 438.373 809.23 398.493 801.85 360.36 787.08 C 322.22 772.31 288.073 750.9 257.92 722.85 L 722.85 257.92 Z",
    "revanced_hide_flyout_menu_pin_to_speed_dial" to "M 597.08 190.77 L 597.08 512 L 658.69 569.23 Q 661.38 571.15 662.23 574 Q 663.08 576.85 663.08 579.89 L 663.08 588.62 Q 663.08 595.08 658.43 599.73 Q 653.79 604.38 646.92 604.38 L 495.38 604.38 L 495.38 801.92 Q 495.38 808.46 490.9 812.89 Q 486.41 817.31 479.78 817.31 Q 473.15 817.31 468.88 812.89 Q 464.62 808.46 464.62 801.92 L 464.62 604.38 L 313.08 604.38 Q 306.21 604.38 301.57 599.57 Q 296.92 594.75 296.92 588.38 L 296.92 579.77 Q 296.92 576.77 297.77 573.96 Q 298.62 571.15 301.31 569.23 L 360 512 L 360 190.77 L 330.77 190.77 Q 324.23 190.77 319.81 186.28 Q 315.38 181.8 315.38 175.17 Q 315.38 168.54 319.81 164.27 Q 324.23 160 330.77 160 L 626.31 160 Q 632.85 160 637.27 164.48 Q 641.69 168.97 641.69 175.6 Q 641.69 182.23 637.27 186.5 Q 632.85 190.77 626.31 190.77 L 597.08 190.77 Z M 338.69 573.62 L 618.38 573.62 L 566.31 523.23 L 566.31 190.77 L 390.77 190.77 L 390.77 523.23 L 338.69 573.62 Z M 478.54 573.62 Z",
    "revanced_hide_flyout_menu_unpin_from_speed_dial" to "M 566.31 190.77 L 390.77 190.77 L 390.77 302.31 L 281.85 193.38 Q 278.61 190.15 278 187.54 Q 277.38 184.92 277.38 180.69 Q 277.38 172.78 282.11 166.39 Q 286.85 160 296.31 160 L 617.08 160 Q 623.62 160 628.04 164.52 Q 632.46 169.04 632.46 175.71 Q 632.46 182 628.13 185.72 Q 623.79 189.44 617.08 190.77 L 597.08 190.77 L 597.08 470.85 Q 597.08 477.38 592.59 481.81 Q 588.11 486.23 581.48 486.23 Q 574.85 486.23 570.58 481.81 Q 566.31 477.38 566.31 470.85 L 566.31 190.77 Z M 464.62 804.62 L 464.62 604.38 L 347.15 604.38 Q 330.44 604.38 321.72 593.54 Q 313 582.69 313 570.66 Q 313 564.65 315.15 558.99 Q 317.31 553.34 322.69 547.85 L 360 512 L 360 414.15 L 125.23 179.38 Q 120.85 175 120.46 168.77 Q 120.08 162.54 125.4 157.99 Q 129.62 153 135.85 153 Q 142.08 153 146.46 158.15 L 775 786.15 Q 779.38 790.54 779.77 796.77 Q 780.15 803 775 808.38 Q 769.85 813.31 764.07 812.92 Q 758.29 812.54 753 808.15 L 549.23 604.38 L 495.38 604.38 L 495.38 804.62 Q 495.38 811.15 490.9 815.58 Q 486.41 820 479.78 820 Q 473.15 820 468.88 815.58 Q 464.62 811.15 464.62 804.62 Z M 338.69 573.62 L 520 573.62 L 390 445.15 L 390.77 523.23 L 338.69 573.62 Z M 478.54 390.08 Z M 390 445.15 Z",
    "revanced_hide_flyout_menu_taste_match" to "M 445.1891 741.085 C 486.4509 782.3468 535.8777 802.8671 593.4624 802.6528 C 651.0541 802.4315 700.3557 781.8144 741.3608 740.8093 C 782.3659 699.8041 802.8911 650.5945 802.9286 593.1866 C 802.959 535.7858 782.3468 486.4509 741.085 445.1891 C 722.3517 426.4558 701.3739 412.0683 678.1525 402.0273 C 654.9382 391.9793 631.0896 386.3175 606.6216 385.0285 C 604.3751 412.8058 597.4858 439.6596 585.9387 465.6033 C 574.3917 491.5471 557.9373 515.1998 536.5685 536.5685 C 515.1998 557.9373 491.5471 574.3917 465.6033 585.9387 C 439.6596 597.4858 412.8058 604.3751 385.0285 606.6216 C 386.3175 631.0896 391.9793 654.9382 402.0273 678.1525 C 412.0683 701.3739 426.4558 722.3517 445.1891 741.085 Z M 385.1911 574.8089 C 408.7993 573.244 431.7824 567.3772 454.1482 557.2019 C 476.509 547.0217 496.7655 532.8562 514.9028 514.7189 C 533.0472 496.5746 547.1773 476.3535 557.2938 454.0563 C 567.4055 431.7541 573.244 408.7993 574.8089 385.1911 C 551.2007 386.756 528.2176 392.6228 505.8518 402.7981 C 483.491 412.9783 463.2345 427.1438 445.0972 445.2811 C 426.9528 463.4254 412.8227 483.6465 402.7062 505.9437 C 392.5945 528.2459 386.756 551.2007 385.1911 574.8089 Z M 218.915 514.8109 C 237.6483 533.5442 258.6261 547.9317 281.8475 557.9727 C 305.0618 568.0207 328.9104 573.6825 353.3784 574.9715 C 355.6249 547.1942 362.5142 520.3404 374.0613 494.3967 C 385.6083 468.4529 402.0627 444.8002 423.4315 423.4315 C 444.8002 402.0627 468.4529 385.6083 494.3967 374.0613 C 520.3404 362.5142 547.1942 355.6249 574.9715 353.3784 C 573.6825 328.9104 568.0207 305.0618 557.9727 281.8475 C 547.9317 258.6261 533.5442 237.6483 514.8109 218.915 C 473.8786 177.9827 424.6548 157.425 367.1316 157.2482 C 309.6085 157.0714 260.3443 177.4856 219.3392 218.4907 C 178.327 259.5029 157.7714 308.9084 157.6724 366.7074 C 157.5664 424.5133 177.9827 473.8786 218.915 514.8109 Z M 197.1573 536.5685 C 149.9791 489.3904 126.39 432.8218 126.39 366.8629 C 126.39 300.904 149.9791 244.3355 197.1573 197.1573 C 244.3355 149.9791 300.904 126.39 366.8629 126.39 C 432.8218 126.39 489.3904 149.9791 536.5685 197.1573 C 558.5079 219.0967 575.231 243.5838 586.7448 270.6115 C 598.2636 297.6442 604.559 325.5629 605.6458 354.3542 C 634.4371 355.441 662.3558 361.7364 689.3885 373.2552 C 716.4162 384.769 740.9033 401.4921 762.8427 423.4315 C 810.0209 470.6096 833.61 527.1782 833.61 593.1371 C 833.61 659.096 810.0209 715.6645 762.8427 762.8427 C 715.6645 810.0209 659.096 833.61 593.1371 833.61 C 527.1782 833.61 470.6096 810.0209 423.4315 762.8427 C 401.4921 740.9033 384.769 716.4162 373.2552 689.3885 C 361.7364 662.3558 355.441 634.4371 354.3542 605.6458 C 325.5629 604.559 297.6442 598.2636 270.6115 586.7448 C 243.5838 575.231 219.0967 558.5079 197.1573 536.5685 Z",
    "revanced_hide_flyout_menu_play_next" to "M 832.907 300.993 L 127.094 300.993 L 127.094 271.402 L 832.907 271.402 L 832.907 300.993 Z M 590.772 417.657 L 827.843 553.127 L 590.772 688.598 L 590.772 417.657 Z M 512.591 585.718 L 127.094 585.718 L 127.094 556.127 L 512.591 556.127 L 512.591 585.718 Z M 512.591 443.355 L 127.094 443.355 L 127.094 413.765 L 512.591 413.765 L 512.591 443.355 Z",
    "revanced_hide_flyout_menu_quality" to "revanced_preference_screen_settings",
    "revanced_hide_flyout_menu_remove_from_library" to "M 700.333 780.777 L 700.333 811.999 L 148 811.999 L 148 259.666 L 179.222 259.666 L 179.222 780.777 L 700.333 780.777 Z M 811.999 148 L 811.999 700.332 L 259.667 700.332 L 259.667 148 L 811.999 148 Z M 420.816 386.424 L 364.091 443.15 L 479.627 558.686 L 691.941 346.371 L 635.216 289.646 L 479.627 445.235 L 420.816 386.424 Z",
    "revanced_hide_flyout_menu_remove_from_playlist" to "revanced_hide_flyout_menu_delete_playlist",
    "revanced_hide_flyout_menu_report" to "M 240 820 L 240 200 L 519.923 200 L 537.385 282.923 L 760 282.923 L 760 589.077 L 563.231 589.077 L 545.887 506.385 L 270.769 506.385 L 270.769 820 L 240 820 Z M 500 394.154 Z M 590.385 558.308 L 729.231 558.308 L 729.231 313.692 L 510.231 313.692 L 492.769 230.769 L 270.769 230.769 L 270.769 475.615 L 572.923 475.615 L 590.385 558.308 Z",
    "revanced_hide_flyout_menu_save_episode_for_later_save_to_library" to "M 480 676.92 L 317.85 747.08 Q 289.38 758.54 264.69 742.32 Q 240 726.1 240 695.92 L 240 212.69 Q 240 190.23 256.16 173.77 Q 272.33 157.31 295.38 157.31 L 664.62 157.31 Q 687.67 157.31 703.84 173.77 Q 720 190.23 720 212.69 L 720 695.92 Q 720 726.1 695.31 742.32 Q 670.62 758.54 642.15 747.08 L 480 676.92 Z M 480 642.92 L 654.62 717.46 Q 666.92 722.85 678.08 715.54 Q 689.23 708.23 689.23 694.38 L 689.23 212.69 Q 689.23 203.46 681.54 195.77 Q 673.85 188.08 664.62 188.08 L 295.38 188.08 Q 286.15 188.08 278.46 195.77 Q 270.77 203.46 270.77 212.69 L 270.77 694.38 Q 270.77 708.23 281.92 715.54 Q 293.08 722.85 305.38 717.46 L 480 642.92 Z M 480 188.08 L 270.77 188.08 L 689.23 188.08 L 480 188.08 Z",
    "revanced_hide_flyout_menu_save_to_playlist" to "revanced_hide_action_button_add_to_playlist",
    "revanced_hide_flyout_menu_share" to "revanced_hide_action_button_share",
    "revanced_hide_flyout_menu_shuffle_play" to "M 676.173 536.538 L 794.375 654.74 L 676.188 772.926 L 657.858 754.593 L 745.143 667.639 L 703.218 667.639 C 613.531 667.774 531.017 630.041 472.47 563.469 L 492.084 546.694 C 545.31 606.758 621.505 641.702 703.219 641.84 L 745.122 641.84 L 657.868 554.586 L 676.173 536.538 Z M 165.625 317.861 L 165.625 292.055 C 253.245 292.763 333.593 329.038 391.796 394.351 L 372.437 411.389 C 318.941 352.29 245.254 318.827 165.625 317.861 Z M 455.727 464.734 L 432.512 507.346 C 378.685 606.624 277.522 666.763 165.625 667.628 L 165.625 641.82 C 267.306 640.541 360.595 585.195 410.116 494.949 L 433.332 452.337 C 487.158 353.059 590.144 291.833 703.219 292.043 L 745.161 292.043 L 657.862 205.402 L 676.188 187.075 L 794.375 305.261 L 676.188 423.448 L 657.853 405.113 L 745.122 317.843 L 703.217 317.843 C 600.376 318.053 505.249 374.487 455.727 464.734 Z",
    "revanced_hide_flyout_menu_sleep_timer" to "M 619.909 211.686 C 708.837 266.332 766.91 365.444 766.91 472.772 C 766.91 556.761 732.454 633.532 677.278 688.708 C 622.102 743.884 545.331 778.34 461.341 778.34 C 372.969 778.34 290.15 740.045 233.175 675.8 L 231.617 674.041 L 230.058 672.281 L 228.499 670.521 L 230.849 670.619 L 233.199 670.717 L 235.548 670.815 C 243.618 671.152 251.623 671.485 259.629 671.485 C 361.049 671.485 452.416 630.597 518.935 563.985 C 585.547 497.466 626.435 406.098 626.435 304.678 C 626.435 289.304 625.524 274.19 623.683 259.196 C 622.766 251.699 621.623 244.301 620.246 236.914 C 619.556 233.221 618.815 229.564 618.01 225.901 C 617.609 224.069 617.196 222.253 616.765 220.429 C 616.549 219.516 616.332 218.609 616.11 217.701 C 615.887 216.792 615.428 214.956 615.428 214.956 M 727.436 272.364 C 685.26 216.468 630.095 177.263 564.323 156.001 C 586.053 200.723 598.816 248.823 598.816 304.678 C 598.816 398.079 560.616 483.21 499.435 544.484 C 438.162 605.665 353.03 643.866 259.629 643.866 C 225.798 643.866 199.617 640.804 168.464 631.341 C 224.81 735.577 332.06 805.959 461.341 805.959 C 553.517 805.959 636.479 768.853 696.905 708.335 C 757.423 647.911 794.529 564.948 794.529 472.772 C 794.529 397.301 769.69 328.209 727.436 272.364 Z M 458.341 303.664 L 302.152 442.153 L 458.341 442.153 L 458.341 469.772 L 262.629 469.772 L 262.629 440.167 L 418.818 301.678 L 262.629 301.678 L 262.629 274.059 L 458.341 274.059 L 458.341 303.664 Z",
    "revanced_hide_flyout_menu_start_radio" to "revanced_hide_action_button_radio",
    "revanced_hide_flyout_menu_stats_for_nerds" to "M 503.538 860 L 357.769 190.154 L 250 697.308 L 100 697.308 L 100 667.538 L 224.846 667.538 L 336.846 138.769 L 378.231 138.769 L 523.231 808.769 L 619.461 381.923 L 664.385 381.923 L 735.385 667.538 L 860 667.538 L 860 697.308 L 711.692 697.308 L 642.154 424 L 542.462 860 L 503.538 860 Z",
    "revanced_hide_flyout_menu_subscribe" to "settings_header_notifications",
    "revanced_hide_flyout_menu_view_song_credit" to "M 64.62 703.08 Q 54.9 703.08 47.45 695.63 Q 40 688.17 40 678.46 L 40 673.15 Q 40 638.43 78.04 615.37 Q 116.08 592.31 176.53 592.31 Q 184.85 592.31 195.31 593.19 Q 205.77 594.08 216.77 595.73 Q 211.08 610.77 207.85 625.51 Q 204.62 640.25 204.62 655 L 204.62 703.08 L 64.62 703.08 Z M 308.01 703.08 Q 295.71 703.08 287.86 695.13 Q 280 687.17 280 675.38 L 280 658.08 Q 280 633.9 294.04 613.87 Q 308.08 593.85 335.46 579.23 Q 362.85 564.62 399.27 557.31 Q 435.69 550 479.69 550 Q 524.54 550 560.96 557.31 Q 597.38 564.62 624.77 579.23 Q 652.15 593.85 666.08 613.87 Q 680 633.9 680 658.08 L 680 675.38 Q 680 687.17 672.05 695.13 Q 664.1 703.08 652.31 703.08 L 308.01 703.08 Z M 755.38 703.08 L 755.38 655.11 Q 755.38 638.99 752.65 624.11 Q 749.92 609.23 743.46 595.8 Q 756 594.08 766.02 593.19 Q 776.04 592.31 784.62 592.31 Q 845.19 592.31 882.6 614.92 Q 920 637.54 920 673.15 L 920 678.46 Q 920 688.17 912.55 695.63 Q 905.1 703.08 895.38 703.08 L 755.38 703.08 Z M 310 672.31 L 650 672.31 L 650 660.92 Q 652.31 624.69 606.04 602.73 Q 559.77 580.77 480 580.77 Q 401 580.77 354.35 602.73 Q 307.69 624.69 310 661.15 L 310 672.31 Z M 175.52 559.23 Q 154.08 559.23 138.96 543.91 Q 123.85 528.59 123.85 506.92 Q 123.85 485.62 139.17 470.5 Q 154.49 455.38 176.15 455.38 Q 197.46 455.38 212.96 470.5 Q 228.46 485.62 228.46 507.59 Q 228.46 528.23 213.38 543.73 Q 198.31 559.23 175.52 559.23 Z M 784.18 559.23 Q 763.31 559.23 747.81 543.67 Q 732.31 528.11 732.31 507.15 Q 732.31 485.62 747.87 470.5 Q 763.43 455.38 784.76 455.38 Q 806.69 455.38 821.81 470.5 Q 836.92 485.62 836.92 507.36 Q 836.92 528.71 821.9 543.97 Q 806.88 559.23 784.18 559.23 Z M 480.27 520 Q 443.85 520 418.08 494.42 Q 392.31 468.85 392.31 432.31 Q 392.31 395.04 417.88 369.83 Q 443.46 344.61 480 344.61 Q 517.27 344.61 542.48 369.75 Q 567.69 394.88 567.69 432.04 Q 567.69 468.46 542.56 494.23 Q 517.43 520 480.27 520 Z M 480.74 489.23 Q 504.46 489.23 520.69 472.65 Q 536.92 456.07 536.92 431.57 Q 536.92 407.85 520.64 391.61 Q 504.36 375.38 480.35 375.38 Q 456.54 375.38 439.81 391.67 Q 423.08 407.95 423.08 431.96 Q 423.08 455.77 439.66 472.5 Q 456.24 489.23 480.74 489.23 Z M 480 672.31 Z M 480 432.31 Z",
    "revanced_replace_flyout_menu_dismiss_queue" to "M 800.154 630.324 L 774.159 656.318 L 692.902 575.061 L 611.644 656.318 L 585.651 630.324 L 666.908 549.067 L 585.651 467.809 L 611.644 441.815 L 692.902 523.073 L 774.159 441.815 L 800.154 467.809 L 718.896 549.067 L 800.154 630.324 Z M 512.484 617.034 L 128.164 617.034 L 128.164 587.55 L 512.484 587.55 L 512.484 617.034 Z M 512.484 475.1 L 128.164 475.1 L 128.164 445.616 L 512.484 445.616 L 512.484 475.1 Z M 831.837 333.165 L 128.164 333.165 L 128.164 303.681 L 831.837 303.681 L 831.837 333.165 Z",
    "revanced_replace_flyout_menu_report" to "revanced_hide_flyout_menu_report",

    // Navigation bar
    "revanced_hide_navigation_home_button" to "M 230.769 769.231 L 392.308 769.231 L 392.308 529.231 L 567.692 529.231 L 567.692 769.231 L 729.231 769.231 L 729.231 395.385 L 480 206.538 L 230.769 395.128 L 230.769 769.231 Z M 200 800 L 200 380 L 480 168.461 L 760 380 L 760 800 L 536.923 800 L 536.923 560 L 423.077 560 L 423.077 800 L 200 800 Z M 480 487.769 Z",
    "revanced_hide_navigation_samples_button" to "M 183.618 784.954 L 183.618 175.047 L 673.235 480.001 L 183.618 784.954 Z M 217.502 236.037 L 217.502 723.964 L 608.861 480.001 L 217.502 236.037 Z M 420.802 217.401 L 420.802 257.385 L 778.278 480.001 L 420.802 702.616 L 420.802 742.6 L 842.657 480.001 L 420.802 217.401 Z",
    "revanced_hide_navigation_explore_button" to "M 480 520 Q 463 520 451.5 508.5 Q 440 497 440 480 Q 440 463 451.5 451.5 Q 463 440 480 440 Q 497 440 508.5 451.5 Q 520 463 520 480 Q 520 497 508.5 508.5 Q 497 520 480 520 Z M 480.13 840 Q 405.69 840 340.34 811.66 Q 274.99 783.32 225.86 734.24 Q 176.73 685.16 148.37 619.87 Q 120 554.58 120 480.13 Q 120 405.46 148.34 339.72 Q 176.68 273.99 225.76 225.36 Q 274.84 176.73 340.13 148.37 Q 405.42 120 479.87 120 Q 554.54 120 620.28 148.34 Q 686.01 176.68 734.64 225.26 Q 783.27 273.84 811.63 339.52 Q 840 405.19 840 479.87 Q 840 554.31 811.66 619.66 Q 783.32 685.01 734.74 734.14 Q 686.16 783.27 620.48 811.63 Q 554.81 840 480.13 840 Z M 480 809.23 Q 617.38 809.23 713.31 713.19 Q 809.23 617.15 809.23 480 Q 809.23 342.62 713.31 246.69 Q 617.38 150.77 480 150.77 Q 342.85 150.77 246.81 246.69 Q 150.77 342.62 150.77 480 Q 150.77 617.15 246.81 713.19 Q 342.85 809.23 480 809.23 Z M 480 480 Z M 333.77 647 L 528.62 539.77 Q 532.08 538.54 534.81 535.81 Q 537.54 533.08 539.54 528.85 L 646.77 334 Q 652.54 324 644.19 316.12 Q 635.85 308.23 626 313.23 L 431.15 420.46 Q 426.92 422.46 424.19 425.19 Q 421.46 427.92 420.23 431.38 L 313 626.23 Q 307.23 637 315.12 644.88 Q 323 652.77 333.77 647 Z",
    "revanced_hide_navigation_library_button" to "M 443.231 546.231 L 657.077 409.231 L 443.231 272.231 L 443.231 546.231 Z M 296.923 698.462 Q 273.865 698.462 257.702 682.298 Q 241.538 666.135 241.538 643.077 L 241.538 175.384 Q 241.538 152.327 257.702 136.163 Q 273.865 120 296.923 120 L 764.616 120 Q 787.673 120 803.837 136.163 Q 820 152.327 820 175.384 L 820 643.077 Q 820 666.135 803.837 682.298 Q 787.673 698.462 764.616 698.462 L 296.923 698.462 Z M 296.923 667.693 L 764.616 667.693 Q 773.846 667.693 781.539 660 Q 789.231 652.308 789.231 643.077 L 789.231 175.384 Q 789.231 166.154 781.539 158.461 Q 773.846 150.769 764.616 150.769 L 296.923 150.769 Q 287.692 150.769 280 158.461 Q 272.308 166.154 272.308 175.384 L 272.308 643.077 Q 272.308 652.308 280 660 Q 287.692 667.693 296.923 667.693 Z M 195.384 800 Q 172.327 800 156.163 783.837 Q 140 767.674 140 744.616 L 140 246.154 L 170.769 246.154 L 170.769 744.616 Q 170.769 753.847 178.461 761.539 Q 186.154 769.231 195.384 769.231 L 693.847 769.231 L 693.847 800 L 195.384 800 Z M 272.308 150.769 L 272.308 667.693 L 272.308 150.769 Z",
    "revanced_hide_navigation_upgrade_button" to "M 480.13 840 C 430.503 840 383.907 830.553 340.34 811.66 C 296.773 792.767 258.613 766.96 225.86 734.24 C 193.107 701.52 167.277 663.397 148.37 619.87 C 129.457 576.343 120 529.763 120 480.13 C 120 430.35 129.447 383.547 148.34 339.72 C 167.233 295.9 193.04 257.78 225.76 225.36 C 258.48 192.94 296.603 167.277 340.13 148.37 C 383.657 129.457 430.237 120 479.87 120 C 529.65 120 576.453 129.447 620.28 148.34 C 664.1 167.233 702.22 192.873 734.64 225.26 C 767.06 257.647 792.723 295.733 811.63 339.52 C 830.543 383.3 840 430.083 840 479.87 C 840 529.497 830.553 576.093 811.66 619.66 C 792.767 663.227 767.127 701.387 734.74 734.14 C 702.353 766.893 664.267 792.723 620.48 811.63 C 576.7 830.543 529.917 840 480.13 840 Z M 480 809.23 C 571.587 809.23 649.357 777.217 713.31 713.19 C 777.257 649.163 809.23 571.433 809.23 480 C 809.23 388.413 777.257 310.643 713.31 246.69 C 649.357 182.743 571.587 150.77 480 150.77 C 388.567 150.77 310.837 182.743 246.81 246.69 C 182.783 310.643 150.77 388.413 150.77 480 C 150.77 571.433 182.783 649.163 246.81 713.19 C 310.837 777.217 388.567 809.23 480 809.23 Z M 480 480 Z M 424.094 607.092 C 426.644 606.802 429.081 605.814 431.994 603.759 L 603.18 493.856 C 608.821 490.61 610.708 486.835 610.708 480.093 C 610.708 473.363 609.083 469.661 603.358 466.262 L 432.308 356.465 C 429.074 354.183 426.322 353.027 423.415 352.875 C 420.557 352.694 418.272 353.255 415.125 355.23 C 411.887 356.868 409.377 358.833 407.887 361.176 C 406.528 363.56 405.941 366.351 406.133 369.962 L 406.143 589.671 C 405.951 593.279 406.426 596.242 407.743 598.645 C 409.158 600.953 411.291 602.824 414.605 604.477 C 417.669 606.381 420.529 607.317 423.43 607.134 L 424.094 607.092 Z M 480 706.26 C 543.296 706.26 596.269 684.61 640.342 640.268 C 684.628 596.14 706.26 543.188 706.26 480 C 706.26 416.704 684.635 363.73 640.35 319.658 C 596.276 275.37 543.296 253.74 480 253.74 C 416.812 253.74 363.863 275.364 319.739 319.654 C 275.397 363.725 253.74 416.704 253.74 480 C 253.74 543.186 275.395 596.135 319.737 640.261 C 363.862 684.606 416.814 706.26 480 706.26 Z M 480.091 735.78 C 444.985 735.78 411.595 728.964 380.727 715.627 C 349.935 702.238 322.628 683.764 299.427 660.641 C 276.277 637.463 257.794 610.178 244.39 579.415 C 231.038 548.574 224.22 515.203 224.22 480.091 C 224.22 444.88 231.033 411.348 244.369 380.302 C 257.763 349.326 276.244 322.037 299.376 299.062 C 322.548 276.153 349.827 257.79 380.586 244.39 C 411.425 231.036 444.797 224.22 479.909 224.22 C 515.12 224.22 548.651 231.033 579.698 244.369 C 610.669 257.758 637.951 276.119 660.923 299.01 C 683.839 321.958 702.212 349.222 715.612 380.167 C 728.963 411.185 735.78 444.692 735.78 479.909 C 735.78 515.015 728.976 548.408 715.628 579.27 C 702.249 610.064 683.9 637.365 661.005 660.558 C 638.063 683.722 610.783 702.209 579.833 715.613 C 548.816 728.962 515.309 735.78 480.091 735.78 Z",
    "revanced_replace_navigation_samples_button" to "revanced_hide_search_button",
    "revanced_replace_navigation_upgrade_button" to "revanced_preference_screen_settings",
    "revanced_restore_navigation_samples_tab" to "revanced_hide_navigation_samples_button",
    "revanced_hide_toolbar_samples_button" to "revanced_hide_navigation_samples_button",
    "revanced_show_navigation_settings_button" to "revanced_preference_screen_settings",

    // Player
    "revanced_enable_mini_player_next_button" to "M 697.222 722.968 L 697.221 236.93 C 696.994 231.868 698.381 228.676 701.97 225.477 C 705.157 221.957 708.323 220.936 713.62 220.936 C 718.889 220.936 722.074 222.072 725.034 225.545 C 728.438 228.728 729.6 231.893 729.4 237.032 L 729.401 723.07 C 729.628 728.132 728.241 731.324 724.652 734.523 C 721.465 738.043 718.299 739.064 713.002 739.064 C 707.733 739.064 704.547 737.928 701.588 734.453 C 698.183 731.272 697.022 728.107 697.222 722.968 Z M 262.765 671.477 L 547.06 479.638 L 262.765 286.615 L 262.765 671.477 Z M 230.588 669.466 L 230.588 289.723 C 230.36 278.965 233.427 271.537 240.608 265.334 C 247.589 258.658 254.82 256.018 264.343 256.018 C 267.999 256.018 271.174 256.427 274.584 257.401 C 277.809 258.237 280.86 259.881 284.273 262.489 L 561.394 450.918 C 566.825 454.511 570.287 458.262 572.688 463.127 C 575.28 467.896 576.3 472.869 576.3 479.448 C 576.3 486.019 575.227 491.153 572.621 496.071 C 570.222 501.038 566.789 504.757 561.369 508.34 L 284.028 696.927 C 280.628 699.526 277.775 701.009 274.535 701.851 C 271.128 702.828 268.001 703.222 264.343 703.222 C 254.822 703.222 247.505 700.505 240.523 693.827 C 233.341 687.628 230.363 680.228 230.588 669.466 Z",
    "revanced_enable_mini_player_previous_button" to "M 262.778 722.968 L 262.779 236.93 C 263.006 231.868 261.619 228.676 258.03 225.477 C 254.843 221.957 251.677 220.936 246.38 220.936 C 241.111 220.936 237.926 222.072 234.966 225.545 C 231.562 228.728 230.4 231.893 230.6 237.032 L 230.599 723.07 C 230.372 728.132 231.759 731.324 235.348 734.523 C 238.535 738.043 241.701 739.064 246.998 739.064 C 252.267 739.064 255.453 737.928 258.412 734.453 C 261.817 731.272 262.978 728.107 262.778 722.968 Z M 729.412 669.466 L 729.412 289.723 C 729.64 278.965 726.573 271.537 719.392 265.334 C 712.411 258.658 705.18 256.018 695.657 256.018 C 692.001 256.018 688.826 256.427 685.416 257.401 C 682.191 258.237 679.14 259.881 675.727 262.489 L 398.606 450.918 C 393.175 454.511 389.713 458.262 387.312 463.127 C 384.72 467.896 383.7 472.869 383.7 479.448 C 383.7 486.019 384.773 491.153 387.379 496.071 C 389.778 501.038 393.211 504.757 398.631 508.34 L 675.972 696.927 C 679.372 699.526 682.225 701.009 685.465 701.851 C 688.872 702.828 691.999 703.222 695.657 703.222 C 705.178 703.222 712.495 700.505 719.477 693.827 C 726.659 687.628 729.637 680.228 729.412 669.466 Z M 697.235 671.477 L 412.94 479.638 L 697.235 286.615 L 697.235 671.477 Z",
    "revanced_enable_swipe_to_dismiss_mini_player" to "M 196.923 590.231 L 80.923 474.231 L 98.923 456.231 L 179.846 536.923 Q 170.307 499.538 165.154 462.538 Q 160 425.538 160 387.384 Q 160 314.231 183.346 246.461 Q 206.692 178.692 249.846 120 L 268.846 139 Q 229.154 194 207.654 256.961 Q 186.154 319.923 186.154 387.384 Q 186.154 426.769 191.769 465.538 Q 197.385 504.307 208.461 542.461 L 294.923 456.231 L 312.923 474.231 L 196.923 590.231 Z M 646 792.462 Q 629.077 798.923 610.154 798.308 Q 591.231 797.693 573.538 789.231 L 318.077 671.385 L 325.077 653.846 Q 328.538 643.308 336.769 637.077 Q 345 630.846 356.538 629.615 L 484.769 616.231 L 367.769 297.769 Q 365.077 291.154 368.269 285.654 Q 371.461 280.154 378.077 278.231 Q 383.923 275.538 389.538 278.346 Q 395.154 281.154 397.846 287.769 L 528 644.077 L 364.616 659.154 L 586.462 762.154 Q 597.769 767.692 610.846 767.692 Q 623.923 767.692 636 763.923 L 774.231 712.846 Q 817.077 697.308 836.5 656.731 Q 855.923 616.154 840.385 573.308 L 782.231 414.308 Q 779.538 407.692 781.962 402.462 Q 784.385 397.231 791 394.538 Q 797.615 391.846 803.231 394.269 Q 808.846 396.692 811.539 403.308 L 868.693 562.308 Q 889.385 617.615 864.962 669.808 Q 840.539 722 785.231 741.923 L 646 792.462 Z M 579.154 535.769 L 521.923 380.385 Q 519.231 373.769 522.423 368.654 Q 525.615 363.538 532.231 360.846 Q 538.077 358.154 543.577 361.346 Q 549.077 364.538 551.769 370.385 L 608.231 525 L 579.154 535.769 Z M 687.923 495.077 L 645.461 378.462 Q 642.769 371.846 645.577 366.615 Q 648.385 361.385 655 358.692 Q 661.615 356.769 667.115 359.192 Q 672.615 361.615 674.539 368.231 L 718 485.846 L 687.923 495.077 Z M 677.769 612.923 Z",
    "revanced_enable_zen_mode" to "M 267.15 772.31 Q 246.54 772.31 233.38 760.69 Q 220.23 749.08 220.23 729.23 Q 220.23 715.08 227.69 703.96 Q 235.15 692.85 248.31 688.15 L 423.38 618.62 L 423.38 446.77 Q 350.31 533.62 294.58 572.69 Q 238.85 611.77 162.31 622.62 Q 156.46 623.85 151.31 619.08 Q 146.15 614.31 146.15 608.23 Q 146.15 600.85 151.19 596.46 Q 156.23 592.08 162.85 590.85 Q 218.54 583.85 267.92 553.85 Q 317.31 523.85 359.62 473.62 L 416.08 410.92 Q 423 401.23 434.19 395.15 Q 445.38 389.08 458.31 389.08 L 501.69 389.08 Q 514.62 389.08 525.92 395.15 Q 537.23 401.23 544.92 410.92 L 600.62 473.62 Q 644.15 523.38 692.92 553.62 Q 741.69 583.85 797.15 590.85 Q 803.77 592.08 808.81 596.46 Q 813.85 600.85 813.85 608.23 Q 813.85 614.31 808.69 619.08 Q 803.54 623.85 797.69 622.62 Q 721.15 611.77 665.42 572.69 Q 609.69 533.62 536.62 446.77 L 536.62 618.62 L 711.69 688.15 Q 724.85 692.85 732.31 703.96 Q 739.77 715.08 739.77 729.23 Q 739.77 749.08 726.62 760.69 Q 713.46 772.31 692.85 772.31 L 398.31 772.31 L 398.31 770.54 Q 398.31 746.85 411.23 733.54 Q 424.15 720.23 447.85 720.23 L 583.15 720.23 Q 591.92 720.23 597.54 714.62 Q 603.15 709 603.15 700.23 Q 603.15 691.46 597.54 685.85 Q 591.92 680.23 583.15 680.23 L 447.85 680.23 Q 407.69 680.23 383.23 704.92 Q 358.77 729.62 358.77 770.54 L 358.77 772.31 L 267.15 772.31 Z M 480 324.46 Q 453.08 324.46 434.27 305.65 Q 415.46 286.85 415.46 259.92 Q 415.46 233 434.27 214.19 Q 453.08 195.38 480 195.38 Q 506.92 195.38 525.73 214.19 Q 544.54 233 544.54 259.92 Q 544.54 286.85 525.73 305.65 Q 506.92 324.46 480 324.46 Z",
    "revanced_hide_audio_video_switch_toggle" to "M 280 680 Q 196.67 680 138.33 621.72 Q 80 563.44 80 480.18 Q 80 396.92 138.33 338.46 Q 196.67 280 280 280 L 680 280 Q 763.33 280 821.67 338.28 Q 880 396.56 880 479.82 Q 880 563.08 821.67 621.54 Q 763.33 680 680 680 L 280 680 Z M 280 649.23 L 680 649.23 Q 750.56 649.23 799.89 599.93 Q 849.23 550.63 849.23 480.12 Q 849.23 409.62 799.89 360.19 Q 750.56 310.77 680 310.77 L 280 310.77 Q 209.44 310.77 160.11 360.07 Q 110.77 409.37 110.77 479.88 Q 110.77 550.38 160.11 599.81 Q 209.44 649.23 280 649.23 Z M 279.71 571 Q 317.92 571 344.35 544.73 Q 370.77 518.45 370.77 480.15 Q 370.77 441.85 344.5 415.42 Q 318.22 389 280.01 389 Q 241.8 389 214.9 415.27 Q 188 441.55 188 479.85 Q 188 518.15 214.75 544.58 Q 241.5 571 279.71 571 Z M 480 480 Z",
    "revanced_hide_comment_channel_guidelines" to "M 480.35 759.77 Q 363.92 759.77 282.08 678.5 Q 200.23 597.22 200.23 480.12 Q 200.23 362.83 281.95 281.3 Q 363.68 199.77 480.49 199.77 Q 597.31 199.77 678.77 281.18 Q 760.23 362.58 760.23 479.88 Q 760.23 596.98 678.89 678.37 Q 597.55 759.77 480.35 759.77 Z M 481.46 729 Q 584.38 729 656.69 656.44 Q 729 583.88 729 480.23 Q 729 460.91 725.77 442.07 Q 722.54 423.22 716.08 404.46 Q 691.08 408.69 674.38 410.58 Q 657.69 412.46 643.19 412.46 Q 576.15 412.46 514.27 379.62 Q 452.38 346.77 407 289.62 Q 382.54 352.46 337.12 399.5 Q 291.69 446.54 230.54 468.08 Q 229.77 577.54 303.29 653.27 Q 376.8 729 481.46 729 Z M 237.77 430.46 Q 282.15 409.77 327.81 363.88 Q 373.46 318 380.54 251.15 Q 323.62 274.92 286.15 322.35 Q 248.69 369.77 237.77 430.46 Z M 392.69 545.38 Q 376.6 545.38 365.73 534.51 Q 354.85 523.63 354.85 507.54 Q 354.85 491.46 365.73 479.96 Q 376.6 468.46 392.69 468.46 Q 408.77 468.46 420.27 479.96 Q 431.77 491.46 431.77 507.54 Q 431.77 523.63 420.27 534.51 Q 408.77 545.38 392.69 545.38 Z M 647.85 381.69 Q 663.92 381.69 678.27 379.92 Q 692.62 378.15 706.69 374.62 Q 676.77 307.31 614.08 268.92 Q 551.38 230.54 480 230.54 Q 462 230.54 447.31 232.19 Q 432.62 233.85 416.23 238.15 Q 451 312.08 518.81 346.88 Q 586.62 381.69 647.85 381.69 Z M 567.84 545.62 Q 551.76 545.62 540.76 534.67 Q 529.77 523.72 529.77 507.54 Q 529.77 491.36 540.71 479.8 Q 551.66 468.23 567.84 468.23 Q 583.92 468.23 595.42 479.8 Q 606.92 491.36 606.92 507.54 Q 606.92 523.72 595.42 534.67 Q 583.92 545.62 567.84 545.62 Z M 80 236.62 L 80 135.38 Q 80 112.33 96.16 96.16 Q 112.33 80 135.38 80 L 236.62 80 L 236.62 110.77 L 135.38 110.77 Q 126.15 110.77 118.46 118.46 Q 110.77 126.15 110.77 135.38 L 110.77 236.62 L 80 236.62 Z M 236.62 880 L 135.38 880 Q 112.33 880 96.16 863.84 Q 80 847.67 80 824.62 L 80 723.38 L 110.77 723.38 L 110.77 824.62 Q 110.77 833.85 118.46 841.54 Q 126.15 849.23 135.38 849.23 L 236.62 849.23 L 236.62 880 Z M 723.38 880 L 723.38 849.23 L 824.62 849.23 Q 833.85 849.23 841.54 841.54 Q 849.23 833.85 849.23 824.62 L 849.23 723.38 L 880 723.38 L 880 824.62 Q 880 847.67 863.84 863.84 Q 847.67 880 824.62 880 L 723.38 880 Z M 849.23 236.62 L 849.23 135.38 Q 849.23 126.15 841.54 118.46 Q 833.85 110.77 824.62 110.77 L 723.38 110.77 L 723.38 80 L 824.62 80 Q 847.67 80 863.84 96.16 Q 880 112.33 880 135.38 L 880 236.62 L 849.23 236.62 Z M 416.23 238.15 Z M 380.54 251.15 Z",
    "revanced_hide_comment_timestamp_and_emoji_buttons" to "M 615.41 418.54 Q 632.35 418.54 644.63 406.07 Q 656.92 393.6 656.92 376.67 Q 656.92 359.73 644.45 347.44 Q 631.98 335.15 615.05 335.15 Q 598.12 335.15 585.83 347.62 Q 573.54 360.09 573.54 377.03 Q 573.54 393.96 586.01 406.25 Q 598.48 418.54 615.41 418.54 Z M 344.95 418.54 Q 361.88 418.54 374.17 406.07 Q 386.46 393.6 386.46 376.67 Q 386.46 359.73 373.99 347.44 Q 361.52 335.15 344.59 335.15 Q 327.65 335.15 315.37 347.62 Q 303.08 360.09 303.08 377.03 Q 303.08 393.96 315.55 406.25 Q 328.02 418.54 344.95 418.54 Z M 480.13 840 Q 405.46 840 339.72 811.66 Q 273.99 783.32 225.36 734.74 Q 176.73 686.16 148.37 620.48 Q 120 554.81 120 480.13 Q 120 405.46 148.34 339.72 Q 176.68 273.99 225.26 225.36 Q 273.84 176.73 339.52 148.37 Q 405.19 120 479.87 120 Q 554.54 120 620.28 148.34 Q 686.01 176.68 734.64 225.26 Q 783.27 273.84 811.63 339.52 Q 840 405.19 840 479.87 Q 840 554.54 811.66 620.28 Q 783.32 686.01 734.74 734.64 Q 686.16 783.27 620.48 811.63 Q 554.81 840 480.13 840 Z M 480 480 Z M 479.93 809.23 Q 617.76 809.23 713.5 713.57 Q 809.23 617.91 809.23 480.07 Q 809.23 342.24 713.57 246.5 Q 617.91 150.77 480.07 150.77 Q 342.24 150.77 246.5 246.43 Q 150.77 342.09 150.77 479.93 Q 150.77 617.76 246.43 713.5 Q 342.09 809.23 479.93 809.23 Z M 479.32 675.15 Q 528.71 675.15 570.49 653.12 Q 612.28 631.08 639.26 591.52 Q 645.38 582.08 639.79 572.62 Q 634.19 563.15 623.77 563.15 L 336.15 563.15 Q 325.31 563.15 319.96 572.62 Q 314.62 582.08 320.74 591.52 Q 347.63 631.08 389.21 653.12 Q 430.79 675.15 479.32 675.15 Z",
    "revanced_hide_double_tap_overlay_filter" to "M 568.38 840 Q 549.58 840 532.21 832.77 Q 514.85 825.54 501.15 811.85 L 330.31 641.54 L 350.15 620.69 Q 358.54 612.31 369.64 610.23 Q 380.74 608.15 392.62 611.62 L 480 631.54 L 480 336.15 Q 480 329.58 484.38 325.17 Q 488.77 320.77 495.5 320.77 Q 502.23 320.77 506.5 325.17 Q 510.77 329.58 510.77 336.15 L 510.77 672.31 L 370.08 636.54 L 522.62 790.38 Q 531.92 799.92 543.5 804.58 Q 555.08 809.23 568.38 809.23 L 716.92 809.23 Q 760.31 809.23 790.92 778.61 Q 821.54 747.98 821.54 704.62 L 821.54 573.08 Q 821.54 566.5 825.92 562.1 Q 830.31 557.69 837.04 557.69 Q 843.77 557.69 848.04 562.1 Q 852.31 566.5 852.31 573.08 L 852.31 704.62 Q 852.31 761.46 813.04 800.73 Q 773.77 840 716.92 840 L 568.38 840 Z M 593.92 578.46 L 593.92 290 Q 593.92 283.42 598.31 279.02 Q 602.69 274.62 609.42 274.62 Q 616.15 274.62 620.42 279.02 Q 624.69 283.42 624.69 290 L 624.69 578.46 L 593.92 578.46 Z M 707.62 578.46 L 707.62 477.69 Q 707.62 471.12 712 466.71 Q 716.38 462.31 723.12 462.31 Q 729.85 462.31 734.12 466.71 Q 738.38 471.12 738.38 477.69 L 738.38 578.46 L 707.62 578.46 Z M 716.92 809.23 L 522.62 809.23 L 716.92 809.23 Z M 175.38 720 Q 152.33 720 136.16 703.84 Q 120 687.67 120 664.62 L 120 215.38 Q 120 192.33 136.16 176.16 Q 152.33 160 175.38 160 L 744.62 160 Q 767.67 160 783.84 176.16 Q 800 192.33 800 215.38 L 800 362.31 L 769.23 362.31 L 769.23 215.38 Q 769.23 206.15 761.54 198.46 Q 753.85 190.77 744.62 190.77 L 175.38 190.77 Q 166.15 190.77 158.46 198.46 Q 150.77 206.15 150.77 215.38 L 150.77 664.62 Q 150.77 673.85 158.46 681.54 Q 166.15 689.23 175.38 689.23 L 261.46 689.23 L 292 720 L 175.38 720 Z",
    "revanced_hide_overlay_filter" to "revanced_hide_flyout_menu_3_column_component",
    "revanced_hide_player_overlay_filter" to "revanced_change_player_background_color",
    "revanced_hide_comments_information_button" to "settings_header_about_youtube_music",
    "revanced_hide_lyrics_share_button" to "M 143.08 783.08 L 143.08 175.38 Q 143.08 152.94 159.55 136.47 Q 176.02 120 198.46 120 L 607.69 120 Q 630.13 120 646.61 136.47 Q 663.08 152.94 663.08 175.38 L 663.08 205.15 Q 654.54 209.54 647.26 214.62 Q 639.98 219.69 632.31 226.23 L 632.31 175.38 Q 632.31 164.62 625.38 157.69 Q 618.46 150.77 607.69 150.77 L 198.46 150.77 Q 187.69 150.77 180.77 157.69 Q 173.85 164.62 173.85 175.38 L 173.85 709.08 L 232.46 649.23 L 607.69 649.23 Q 618.46 649.23 625.38 642.31 Q 632.31 635.38 632.31 624.62 L 632.31 493.77 Q 639.98 500.31 647.26 505.38 Q 654.54 510.46 663.08 514.85 L 663.08 624.62 Q 663.08 647.06 646.61 663.53 Q 630.13 680 607.69 680 L 246.15 680 L 143.08 783.08 Z M 283.08 535.38 L 403.08 535.38 L 403.08 504.62 L 283.08 504.62 L 283.08 535.38 Z M 744.45 455.38 Q 704.77 455.38 677 427.45 Q 649.23 399.52 649.23 359.84 Q 649.23 320.15 677.17 292.38 Q 705.1 264.62 744.79 264.62 Q 763.85 264.62 778.27 270.69 Q 792.69 276.77 809.23 290.23 L 809.23 60 L 924.62 60 L 924.62 90.77 L 840 90.77 L 840 360 Q 840 399.62 812.07 427.5 Q 784.14 455.38 744.45 455.38 Z M 283.08 415.38 L 523.08 415.38 L 523.08 384.62 L 283.08 384.62 L 283.08 415.38 Z M 283.08 295.38 L 523.08 295.38 L 523.08 264.62 L 283.08 264.62 L 283.08 295.38 Z M 173.85 649.23 L 173.85 150.77 L 173.85 649.23 Z",
    "revanced_hide_fullscreen_share_button" to "revanced_hide_action_button_share",
    "revanced_hide_song_video_toggle" to "M 280 680 Q 196.67 680 138.33 621.72 Q 80 563.44 80 480.18 Q 80 396.92 138.33 338.46 Q 196.67 280 280 280 L 680 280 Q 763.33 280 821.67 338.28 Q 880 396.56 880 479.82 Q 880 563.08 821.67 621.54 Q 763.33 680 680 680 L 280 680 Z M 280 649.23 L 680 649.23 Q 750.56 649.23 799.89 599.93 Q 849.23 550.63 849.23 480.12 Q 849.23 409.62 799.89 360.19 Q 750.56 310.77 680 310.77 L 280 310.77 Q 209.44 310.77 160.11 360.07 Q 110.77 409.37 110.77 479.88 Q 110.77 550.38 160.11 599.81 Q 209.44 649.23 280 649.23 Z M 679.99 571 Q 718.2 571 745.1 544.73 Q 772 518.45 772 480.15 Q 772 441.85 745.25 415.42 Q 718.5 389 680.29 389 Q 642.08 389 615.65 415.27 Q 589.23 441.55 589.23 479.85 Q 589.23 518.15 615.5 544.58 Q 641.78 571 679.99 571 Z M 480 480 Z",
    "revanced_remember_repeat_state" to "M 475.23 402.85 L 444 402.85 C 439.767 402.85 436.247 401.377 433.44 398.43 C 430.633 395.49 429.23 391.797 429.23 387.35 C 429.23 382.91 430.727 379.293 433.72 376.5 C 436.72 373.707 440.48 372.31 445 372.31 L 478.08 372.31 C 485.553 372.31 492.037 374.93 497.53 380.17 C 503.023 385.417 505.77 392.027 505.77 400 L 505.77 571.69 C 505.77 575.923 504.373 579.443 501.58 582.25 C 498.78 585.057 495.16 586.46 490.72 586.46 C 486.28 586.46 482.59 585.037 479.65 582.19 C 476.703 579.337 475.23 575.76 475.23 571.46 L 475.23 402.85 Z M 444.62 706.719 L 247.578 706.719 L 331.038 790.179 C 333.958 793.193 335.508 796.753 335.688 800.859 C 335.868 804.966 334.245 808.759 330.818 812.239 C 327.305 815.713 323.618 817.469 319.758 817.509 C 315.892 817.543 312.242 815.843 308.808 812.409 L 207.188 710.789 C 204.368 707.969 202.292 704.943 200.958 701.709 C 199.625 698.476 198.958 694.939 198.958 691.099 C 198.958 687.253 199.625 683.793 200.958 680.719 C 202.292 677.639 204.368 674.689 207.188 671.869 L 308.808 570.259 C 311.842 567.333 315.445 565.779 319.618 565.599 C 323.792 565.419 327.598 567.086 331.038 570.599 C 334.398 574.106 336.098 577.773 336.138 581.599 C 336.172 585.419 334.472 589.049 331.038 592.489 L 247.578 675.949 L 445.642 675.951 L 593.236 675.951 L 605.643 675.953 C 674.457 675.952 730.241 620.167 730.242 551.353 L 730.242 495.4 C 730.242 486.901 737.142 480 745.642 480 C 754.141 480 761.042 486.901 761.042 495.4 L 761.042 551.353 C 761.041 637.178 691.467 706.753 605.642 706.753 L 445.642 706.753 L 444.62 706.719 Z M 515.38 253.281 L 712.422 253.281 L 628.962 169.821 C 626.042 166.807 624.492 163.247 624.312 159.141 C 624.132 155.034 625.755 151.241 629.182 147.761 C 632.695 144.287 636.382 142.531 640.242 142.491 C 644.108 142.457 647.758 144.157 651.192 147.591 L 752.812 249.211 C 755.632 252.031 757.708 255.057 759.042 258.291 C 760.375 261.524 761.042 265.061 761.042 268.901 C 761.042 272.747 760.375 276.207 759.042 279.281 C 757.708 282.361 755.632 285.311 752.812 288.131 L 651.192 389.741 C 648.158 392.667 644.555 394.221 640.382 394.401 C 636.208 394.581 632.402 392.914 628.962 389.401 C 625.602 385.894 623.902 382.227 623.862 378.401 C 623.828 374.581 625.528 370.951 628.962 367.511 L 712.422 284.051 L 514.358 284.049 L 366.764 284.049 L 354.357 284.047 C 285.543 284.048 229.759 339.833 229.758 408.647 L 229.758 464.6 C 229.758 473.099 222.858 480 214.358 480 C 205.859 480 198.958 473.099 198.958 464.6 L 198.958 408.647 C 198.959 322.822 268.533 253.247 354.358 253.247 L 514.358 253.247 L 515.38 253.281 Z",
    "revanced_remember_shuffle_state" to "revanced_hide_flyout_menu_shuffle_play",
    "revanced_restore_old_comments_popup_panels" to "revanced_hide_action_button_comment",
    "morphe_skip_silence" to "M 415.92 416.23 Q 439.46 392.69 439.46 358.31 Q 439.46 323.92 415.92 299.77 Q 392.38 275.62 358 275.62 Q 323.62 275.62 299.85 299.77 Q 276.08 323.92 276.08 358.31 Q 276.08 392.69 299.85 416.23 Q 323.62 439.77 358 439.77 Q 392.38 439.77 415.92 416.23 Z M 728.08 535.92 Q 722.23 534 718.65 528.88 Q 715.08 523.77 717.77 517.38 Q 733.23 479.38 740.85 439.23 Q 748.46 399.08 748.46 357.08 Q 748.46 316.08 741.23 276.08 Q 734 236.08 718.54 197.31 Q 715.85 191.69 719.15 186.69 Q 722.46 181.69 728.85 179.77 Q 735.69 177.08 741.65 180.5 Q 747.62 183.92 750.31 190.77 Q 765 231.23 772.12 272.69 Q 779.23 314.15 779.23 356.85 Q 779.23 400.31 771.62 442.38 Q 764 484.46 749.31 524.92 Q 746.62 531.77 740.77 535.19 Q 734.92 538.62 728.08 535.92 Z M 845.85 652.92 Q 841 650.23 838.42 645.38 Q 835.85 640.54 838 635.92 Q 873.23 571.38 890.85 501.62 Q 908.46 431.85 908.46 359.08 Q 908.46 285.31 890.23 215.69 Q 872 146.08 836.77 81.54 Q 834.85 76.92 837.42 71.81 Q 840 66.69 844.85 64 Q 851.69 61.85 857.65 64.65 Q 863.62 67.46 866.77 72.77 Q 903 139.23 921.12 211.81 Q 939.23 284.38 939.23 359.85 Q 939.23 434.54 921.5 506 Q 903.77 577.46 868.54 643.15 Q 864.62 649.23 858.27 652.54 Q 851.92 655.85 845.85 652.92 Z M 133.31 747.54 Q 132.54 740.69 128.27 736.04 Q 124 731.38 117.15 731.38 Q 110.31 731.38 105.65 736.04 Q 101 740.69 101 747.54 Q 109.62 796 147.35 827.88 Q 185.08 859.77 235.85 859.77 Q 287.46 859.77 324.08 829.54 Q 360.69 799.31 379.92 747.54 Q 396.85 703.46 418.27 675.35 Q 439.69 647.23 492.92 604.23 Q 555.85 554.31 585.23 495.46 Q 614.62 436.62 614.62 358.31 Q 614.62 246.77 542.08 174.12 Q 469.54 101.46 358 101.46 Q 252.31 101.46 180.08 166.12 Q 107.85 230.77 100.77 332.46 Q 100 339.31 104.65 343.58 Q 109.31 347.85 116.15 347.85 Q 123 347.85 126.88 343.58 Q 130.77 339.31 131.54 332.46 Q 138.62 244.46 202.69 188.35 Q 266.77 132.23 358 132.23 Q 453.38 132.23 518.62 197.58 Q 583.85 262.92 583.85 358.31 Q 583.85 431.08 551.62 488.19 Q 519.38 545.31 461.31 589.69 Q 420 621 396.88 652.31 Q 373.77 683.62 352.77 732.85 Q 334.23 777.15 305.96 803.08 Q 277.69 829 235.85 829 Q 199.31 829 170.23 805.77 Q 141.15 782.54 133.31 747.54 Z",

    // Video
    "revanced_remember_playback_speed_last_selected" to "M 425.461 614.616 Q 443.077 632.616 475.038 630.346 Q 507 628.077 520.846 607.077 L 727.616 312.692 L 433.385 519.385 Q 411.846 534 409.846 565.308 Q 407.846 596.615 425.461 614.616 Z M 478.769 200.231 Q 533.462 200.231 582.385 214.884 Q 631.308 229.538 679.846 262.231 L 654 282.308 Q 613.615 256.154 568.269 243.577 Q 522.923 231 478.961 231 Q 342.121 231 246.445 327.639 Q 150.769 424.278 150.769 561.744 Q 150.769 605.154 162.5 648.462 Q 174.231 691.769 196.667 729.231 L 760.846 729.231 Q 783.615 692.462 795.462 647.923 Q 807.308 603.385 807.308 558.923 Q 807.308 520 795.962 473.423 Q 784.615 426.846 758 388.923 L 778.539 363.077 Q 811.923 416.769 824.385 462.884 Q 836.846 509 838.077 556.769 Q 838.539 609.077 826.846 654.385 Q 815.154 699.692 790.462 743.923 Q 784.616 753.846 777.654 756.923 Q 770.692 760 759.154 760 L 198.154 760 Q 189.511 760 181.14 754.962 Q 172.769 749.923 167.846 740.846 Q 148 705.154 134 661.423 Q 120 617.692 120 561.692 Q 120 487.923 147.978 422.218 Q 175.956 356.513 224.247 307.295 Q 272.538 258.077 338.295 229.154 Q 404.052 200.231 478.769 200.231 Z M 473.615 487.385 Z",
    "revanced_remember_video_quality_last_selected" to "M 592.69 651.08 L 623.46 651.08 L 623.46 589.15 L 655.23 589.15 Q 671.76 589.15 683.57 577.41 Q 695.38 565.66 695.38 549.23 L 695.38 411 Q 695.38 394.47 683.57 382.66 Q 671.76 370.85 655.23 370.85 L 563.08 370.85 Q 546.77 370.85 533.38 382.66 Q 520 394.47 520 411 L 520 549.23 Q 520 565.66 533.38 577.41 Q 546.77 589.15 563.08 589.15 L 592.69 589.15 L 592.69 651.08 Z M 264.62 589.15 L 295.38 589.15 L 295.38 504.77 L 409.23 504.77 L 409.23 589.15 L 440 589.15 L 440 370.85 L 409.23 370.85 L 409.23 474 L 295.38 474 L 295.38 370.85 L 264.62 370.85 L 264.62 589.15 Z M 563.08 558.38 Q 558.46 558.38 554.62 554.54 Q 550.77 550.69 550.77 546.08 L 550.77 413.92 Q 550.77 409.31 554.62 405.46 Q 558.46 401.62 563.08 401.62 L 652.31 401.62 Q 656.92 401.62 660.77 405.46 Q 664.62 409.31 664.62 413.92 L 664.62 546.08 Q 664.62 550.69 660.77 554.54 Q 656.92 558.38 652.31 558.38 L 563.08 558.38 Z M 175.38 760 Q 152.33 760 136.16 743.84 Q 120 727.67 120 704.62 L 120 255.38 Q 120 232.33 136.16 216.16 Q 152.33 200 175.38 200 L 784.62 200 Q 807.67 200 823.84 216.16 Q 840 232.33 840 255.38 L 840 704.62 Q 840 727.67 823.84 743.84 Q 807.67 760 784.62 760 L 175.38 760 Z M 175.38 729.23 L 784.62 729.23 Q 793.85 729.23 801.54 721.54 Q 809.23 713.85 809.23 704.62 L 809.23 255.38 Q 809.23 246.15 801.54 238.46 Q 793.85 230.77 784.62 230.77 L 175.38 230.77 Q 166.15 230.77 158.46 238.46 Q 150.77 246.15 150.77 255.38 L 150.77 704.62 Q 150.77 713.85 158.46 721.54 Q 166.15 729.23 175.38 729.23 Z M 150.77 729.23 L 150.77 230.77 L 150.77 729.23 Z",

    // Misc
    "revanced_settings_import_export" to "M 300.38 743.08 L 258.69 701.38 Q 208.69 649.85 185.27 594.88 Q 161.85 539.92 161.85 484.77 Q 161.85 397.69 206.77 324.96 Q 251.69 252.23 327.31 211.77 Q 333.69 208.85 340.19 209.5 Q 346.69 210.15 349.38 216.54 Q 352.08 222.15 349.5 228.15 Q 346.92 234.15 341.31 237.08 Q 272.46 272.85 232.54 339.27 Q 192.62 405.69 192.62 484.77 Q 192.62 536.77 211.65 584.42 Q 230.69 632.08 272.69 672.38 L 322.69 720.92 L 322.69 606.23 Q 322.69 599.38 326.96 595.12 Q 331.23 590.85 338.08 590.85 Q 344.15 590.85 348.81 595.12 Q 353.46 599.38 353.46 606.23 L 353.46 746.15 Q 353.46 758.38 345.35 766.12 Q 337.23 773.85 325.77 773.85 L 185.85 773.85 Q 179 773.85 174.73 769.58 Q 170.46 765.31 170.46 758.46 Q 170.46 751.62 174.73 747.35 Q 179 743.08 185.85 743.08 L 300.38 743.08 Z M 638.08 239.08 L 638.08 353.77 Q 638.08 360.62 633.42 364.88 Q 628.77 369.15 622.69 369.15 Q 615.85 369.15 611.58 364.88 Q 607.31 360.62 607.31 353.77 L 607.31 213.85 Q 607.31 201.62 615.04 193.88 Q 622.77 186.15 635 186.15 L 774.15 186.15 Q 781 186.15 785.27 190.42 Q 789.54 194.69 789.54 201.54 Q 789.54 208.38 785.27 212.65 Q 781 216.92 774.15 216.92 L 659.38 216.92 L 701.31 258.62 Q 743.92 300.54 766.08 346.69 Q 788.23 392.85 793.31 439.08 L 763.31 439.08 Q 757.46 396.54 739.08 358.42 Q 720.69 320.31 688.08 287.62 L 638.08 239.08 Z M 700.77 832.31 Q 695.54 832.31 691.54 828.81 Q 687.54 825.31 686.54 819.31 L 686.38 803.54 Q 660.23 798.31 640.38 786.42 Q 620.54 774.54 606.77 758.23 L 592.92 766.85 Q 587.92 769.62 582.42 768.62 Q 576.92 767.62 574.69 763.39 L 569.85 756.77 Q 566.08 751.77 567.08 746.38 Q 568.08 741 572.31 737.77 L 586.23 727.31 Q 576.62 701.23 576.62 678.5 Q 576.62 655.77 586.23 629.69 L 572.31 619.23 Q 568.08 616 567.08 610.62 Q 566.08 605.23 569.85 600.23 L 574.69 592.62 Q 576.92 588.38 582.42 587.77 Q 587.92 587.15 592.92 589.92 L 606.77 598.54 Q 620.54 582.69 640.38 570.69 Q 660.23 558.69 686.38 553.46 L 686.54 537.46 Q 687.54 531.46 691.54 527.96 Q 695.54 524.46 700.77 524.46 L 705.31 524.46 Q 710.54 524.46 714.54 527.96 Q 718.54 531.46 719.54 537.46 L 719.69 553.46 Q 745.85 558.69 765.69 570.69 Q 785.54 582.69 799.31 597.77 L 813.92 589.92 Q 818.92 587.15 823.65 587.77 Q 828.38 588.38 831.38 592.62 L 836.23 600.23 Q 840 605.23 839 610.23 Q 838 615.23 833 619.23 L 819.85 629.69 Q 829.46 655.77 829.46 678.12 Q 829.46 700.46 819.85 727.31 L 833.77 737.77 Q 838 741 839 746.38 Q 840 751.77 836.23 756.77 L 831.38 763.39 Q 828.38 767.62 823.27 768.62 Q 818.15 769.62 813.15 766.85 L 799.31 758.23 Q 785.54 774.54 765.69 786.42 Q 745.85 798.31 719.69 803.54 L 719.54 819.31 Q 718.54 825.31 714.54 828.81 Q 710.54 832.31 705.31 832.31 L 700.77 832.31 Z M 702.92 774.23 Q 743.08 774.23 770.92 746.38 Q 798.77 718.54 798.77 678.38 Q 798.77 638.23 770.92 610 Q 743.08 581.77 702.92 581.77 Q 662 581.77 634.15 610 Q 606.31 638.23 606.31 678.38 Q 606.31 718.54 634.15 746.38 Q 662 774.23 702.92 774.23 Z",
    "morphe_settings_new_indicator_days" to "M 434.8 120 C 429.6 120 424.46 121.74 419.4 125.2 C 414.34 128.66 411.4 133 410.6 138.2 L 397.2 234.6 C 382.54 239.26 366.4 246.46 348.8 256.2 C 331.2 265.94 316.26 276.4 304 287.6 L 216.4 247.6 C 211.2 245.6 206 245.34 200.8 246.8 C 195.6 248.26 191.6 251.54 188.8 256.6 L 140 341.6 C 137.34 346.66 136.46 351.66 137.4 356.6 C 138.34 361.54 141.34 365.74 146.4 369.2 L 225.6 428.2 C 224.26 436.2 223.2 444.66 222.4 453.6 C 221.6 462.54 221.2 471 221.2 479 C 221.2 486.6 221.6 494.86 222.4 503.8 C 223.2 512.74 224.26 522 225.6 531.6 L 146.4 590.8 C 141.46 594.26 138.6 598.6 137.8 603.8 C 137 609 138 614.14 140.8 619.2 L 188.8 701.6 C 191.6 706.14 195.6 709.26 200.8 711 C 206 712.74 211.2 712.6 216.4 710.6 L 303.2 672.2 C 316.94 683.4 332.06 693.8 348.6 703.4 C 365.14 713 381 720 396.2 724.4 L 410.4 821.8 C 411.2 827 413.74 831.34 418 834.8 C 422.26 838.26 427.14 840 432.6 840 L 527.6 840 C 532.8 840 537.54 838.26 541.8 834.8 C 546.06 831.34 548.6 827 549.4 821.8 L 562.8 724.8 C 579.6 718.54 595.54 711.2 610.6 702.8 C 625.66 694.4 640 684.26 653.6 672.4 L 744.2 710.8 C 749.4 712.8 754.6 712.94 759.8 711.2 C 765 709.46 768.94 706.34 771.6 701.8 L 820 618.4 C 822.8 613.34 823.66 608.14 822.6 602.8 C 821.54 597.46 818.54 593.4 813.6 590.6 L 748 542.4 C 745.06 539.6 741.54 538.14 737.4 538 C 733.26 537.86 729.54 539.26 726.2 542.2 C 722.74 545.94 721.2 550.2 721.6 555 C 722 559.8 724 563.54 727.6 566.2 L 788.6 610.6 L 748.6 680.2 L 643.4 635.8 C 630.6 650.06 614.06 663.4 593.8 675.8 C 573.54 688.2 553.94 695.6 535 698 L 521.6 809.2 L 438.4 809.2 L 426 698.8 C 404.4 694.66 384.8 687.54 367.2 677.4 C 349.6 667.26 332.34 653.66 315.4 636.6 L 211.8 680.2 L 171.8 610.6 L 262.8 544 C 259.6 534.26 257.34 524 256 513.2 C 254.66 502.4 253.94 491.14 253.8 479.4 C 253.8 468.6 254.54 458.06 256 447.8 C 257.46 437.54 259.54 427.26 262.2 417 L 171.6 349.4 L 211.6 279.8 L 314.6 323.4 C 328.46 309.54 343 297.8 358.2 288.2 C 373.4 278.6 389.74 271.06 407.2 265.6 C 409.2 242.54 413.94 220.66 421.4 200 C 428.86 179.34 438.66 160 450.8 142 C 453.6 137.2 454.06 132.34 452.2 127.4 C 450.34 122.46 447.06 120 442.4 120 L 434.8 120 Z M 477.6 575.4 L 477.6 575.2 C 490.26 575.2 502.46 572.74 514.2 567.8 C 525.94 562.86 536.34 556.26 545.4 548 C 549.14 544.4 551.06 540.34 551.2 535.8 C 551.34 531.26 549.74 527.14 546.4 523.4 C 543.06 520.34 539.26 518.8 535 518.8 C 530.74 518.8 527.46 520.46 525.2 523.8 C 519.06 530.46 511.94 535.6 503.8 539.2 C 495.66 542.8 486.94 544.6 477.6 544.6 C 459.86 544.6 444.66 538.26 432 525.6 C 419.34 512.94 413 497.74 413 480 C 413.26 471.06 415.2 462.4 418.8 454 C 422.4 445.6 427.54 438.4 434.2 432.4 C 437.4 429.6 439.06 426.14 439.2 422 C 439.34 417.86 437.86 414.14 434.8 410.8 C 431.6 407.46 427.66 405.86 423 406 C 418.34 406.14 414.26 408.14 410.8 412 C 401.46 421.34 394.4 431.66 389.6 443 C 384.8 454.34 382.4 466.66 382.4 480 C 382.26 506.8 391.54 529.4 410.2 547.8 C 428.86 566.2 451.34 575.4 477.6 575.4 Z M 584.84 209.06 C 562.42 231.64 551.2 258.9 551.2 290.84 C 551.2 322.76 562.5 349.94 585.08 372.36 C 607.66 394.78 634.92 406 666.84 406 C 698.78 406 725.96 394.7 748.38 372.12 C 770.8 349.54 782 322.28 782 290.36 C 782 258.42 770.72 231.24 748.14 208.82 C 725.56 186.4 698.3 175.2 666.36 175.2 C 634.44 175.2 607.26 186.48 584.84 209.06 Z",
    "morphe_settings_new_indicator_clear" to "morphe_settings_new_indicator_days",
    "revanced_settings_show_slider_summaries" to "M 175.285 555.385 Q 143.665 555.385 121.832 533.485 Q 100 511.586 100 479.87 Q 100 448.154 121.832 426.385 Q 143.665 404.615 175.285 404.615 Q 202.933 404.615 223.312 421.615 Q 243.692 438.615 249.615 464.615 L 860 464.615 L 860 495.385 L 249.615 495.385 Q 243.692 521.385 223.312 538.385 Q 202.933 555.385 175.285 555.385 Z",
    "morphe_app_refresh_rate" to "M 436.31 368.23 L 477.77 258.15 L 480.69 258.15 L 524.69 368.23 L 436.31 368.23 Z M 480.36 549.54 Q 397.62 549.54 341.23 493.33 Q 284.85 437.13 284.85 354.95 Q 284.85 272.77 340.87 216.38 Q 396.89 160 479.64 160 Q 562.38 160 618.77 216.2 Q 675.15 272.41 675.15 354.59 Q 675.15 436.77 619.13 493.15 Q 563.11 549.54 480.36 549.54 Z M 425.64 394.54 L 534.15 394.54 L 556.15 453 Q 557.38 457.46 561.65 460.19 Q 565.92 462.92 570.89 462.92 Q 579.42 462.92 583.67 456.35 Q 587.92 449.77 585.59 442.15 L 492.69 210.77 Q 491.46 208.64 488.97 206.78 Q 486.48 204.92 483.15 204.92 L 476.23 204.92 Q 473.15 204.92 470.46 206.78 Q 467.77 208.64 466.54 210.77 L 376.48 443.68 Q 374.15 449.67 378.41 456.3 Q 382.66 462.92 390.16 462.92 Q 393.92 462.92 397.88 460.61 Q 401.85 458.3 403.08 453.77 L 425.64 394.54 Z M 169.01 860 Q 162.38 860 158.12 855.58 Q 153.85 851.15 153.85 844.62 L 153.85 721.23 Q 153.85 714.69 158.33 710.27 Q 162.82 705.85 169.45 705.85 Q 176.08 705.85 180.35 710.27 Q 184.62 714.69 184.62 721.23 L 184.62 844.62 Q 184.62 851.15 180.13 855.58 Q 175.64 860 169.01 860 Z M 275.04 855.58 Q 270.77 851.15 270.77 844.62 L 270.77 721.23 Q 270.77 714.69 275.25 710.27 Q 279.74 705.85 286.37 705.85 Q 293 705.85 297.27 710.27 Q 301.54 714.69 301.54 721.23 L 301.54 844.62 Q 301.54 851.15 297.05 855.58 Q 292.57 860 285.94 860 Q 279.31 860 275.04 855.58 Z M 391.96 855.58 Q 387.69 851.15 387.69 844.62 L 387.69 721.23 Q 387.69 714.69 392.18 710.27 Q 396.66 705.85 403.29 705.85 Q 409.92 705.85 414.19 710.27 Q 418.46 714.69 418.46 721.23 L 418.46 844.62 Q 418.46 851.15 413.98 855.58 Q 409.49 860 402.86 860 Q 396.23 860 391.96 855.58 Z M 520 860 Q 513.46 860 509.04 855.58 Q 504.62 851.15 504.62 844.62 L 504.62 721.23 Q 504.62 714.69 509.04 710.27 Q 513.46 705.85 520 705.85 L 790.77 705.85 Q 797.31 705.85 801.73 710.27 Q 806.15 714.69 806.15 721.23 L 806.15 844.62 Q 806.15 851.15 801.73 855.58 Q 797.31 860 790.77 860 L 520 860 Z",
    "revanced_bypass_image_region_restrictions" to "M 215.38 800 Q 192.33 800 176.16 783.84 Q 160 767.67 160 744.62 L 160 215.38 Q 160 192.33 176.16 176.16 Q 192.33 160 215.38 160 L 744.62 160 Q 767.67 160 783.84 176.16 Q 800 192.33 800 215.38 L 800 744.62 Q 800 767.67 783.84 783.84 Q 767.67 800 744.62 800 L 215.38 800 Z M 215.38 769.23 L 744.62 769.23 Q 753.85 769.23 761.54 761.54 Q 769.23 753.85 769.23 744.62 L 769.23 215.38 Q 769.23 206.15 761.54 198.46 Q 753.85 190.77 744.62 190.77 L 215.38 190.77 Q 206.15 190.77 198.46 198.46 Q 190.77 206.15 190.77 215.38 L 190.77 744.62 Q 190.77 753.85 198.46 761.54 Q 206.15 769.23 215.38 769.23 Z M 190.77 769.23 L 190.77 190.77 L 190.77 769.23 Z M 326 661.46 L 641.15 661.46 Q 649.27 661.46 652.94 653.85 Q 656.62 646.23 651.62 639 L 567.69 526.85 Q 563.46 520.85 556.85 520.85 Q 550.23 520.85 546 526.85 L 446.77 649.54 L 386.54 575.46 Q 382.31 570.23 375.69 570.23 Q 369.08 570.23 364.85 576.23 L 315.77 639 Q 310.54 646.23 314.21 653.85 Q 317.88 661.46 326 661.46 Z",
    "revanced_change_share_sheet" to "revanced_hide_action_button_share",
    "revanced_disable_drc_audio" to "M 391.85 587.69 L 391.85 372.31 L 513.77 372.31 C 529.617 372.31 542.77 377.54 553.23 388 C 563.69 398.46 568.92 411.61 568.92 427.46 L 568.92 452.31 C 568.92 462.62 565.253 472.92 557.92 483.23 C 550.587 493.54 539.717 500.38 525.31 503.77 L 561.08 587.69 L 529 587.69 L 495.69 507.46 L 421.38 507.46 L 421.38 587.69 L 391.85 587.69 Z M 162.61 558.15 L 255.23 558.15 C 261.383 558.15 267.023 555.59 272.15 550.46 C 277.283 545.33 279.85 539.69 279.85 533.54 L 279.85 426.46 C 279.85 420.31 277.283 414.67 272.15 409.54 C 267.023 404.41 261.383 401.85 255.23 401.85 L 162.61 401.85 L 162.61 558.15 Z M 132.31 587.69 L 132.31 372.31 L 255 372.31 C 270.847 372.31 284 377.54 294.46 388 C 304.92 398.46 310.15 411.61 310.15 427.46 L 310.15 532.54 C 310.15 548.39 304.92 561.54 294.46 572 C 284 582.46 270.847 587.69 255 587.69 L 132.31 587.69 Z M 421.38 477.15 L 514.77 477.15 C 520.923 477.15 526.563 474.59 531.69 469.46 C 536.817 464.33 539.38 458.69 539.38 452.54 L 539.38 426.46 C 539.38 420.31 536.817 414.67 531.69 409.54 C 526.563 404.41 520.923 401.85 514.77 401.85 L 421.38 401.85 L 421.38 477.15 Z M 678.47 587.69 C 670.57 587.69 663.954 585.02 658.62 579.69 C 653.287 574.36 650.62 567.74 650.62 559.85 L 650.62 400.15 C 650.62 392.26 653.287 385.64 658.62 380.31 C 663.954 374.98 670.57 372.31 678.47 372.31 L 798.16 372.31 C 806.06 372.31 812.677 374.98 818.01 380.31 C 823.344 385.64 826.01 392.26 826.01 400.15 L 826.01 440 L 796.47 440 L 796.47 401.85 L 680.16 401.85 L 680.16 558.15 L 796.47 558.15 L 796.47 520 L 826.01 520 L 826.01 559.85 C 826.01 567.74 823.344 574.36 818.01 579.69 C 812.677 585.02 806.06 587.69 798.16 587.69 L 678.47 587.69 Z",
    "revanced_disable_quic_protocol" to "M 701.463 587.69 C 693.203 587.69 686.496 585.023 681.343 579.69 C 676.19 574.357 673.613 567.743 673.613 559.85 L 673.613 400.15 C 673.613 392.257 676.19 385.643 681.343 380.31 C 686.496 374.977 693.203 372.31 701.463 372.31 L 776.773 372.31 C 784.666 372.31 791.28 374.977 796.613 380.31 C 801.946 385.643 804.613 392.267 804.613 400.18 L 804.613 408.92 C 804.613 413.187 803.21 416.717 800.403 419.51 C 797.59 422.297 794.036 423.69 789.743 423.69 C 785.443 423.69 781.923 422.297 779.183 419.51 C 776.443 416.717 775.073 413.187 775.073 408.92 L 775.073 401.85 L 703.153 401.85 L 703.153 558.15 L 775.073 558.15 L 775.073 552.54 C 775.073 547.62 776.48 543.8 779.293 541.08 C 782.1 538.36 785.653 537 789.953 537 C 794.253 537 797.77 538.36 800.503 541.08 C 803.243 543.8 804.613 547.537 804.613 552.29 L 804.613 559.85 C 804.613 567.743 801.946 574.357 796.613 579.69 C 791.28 585.023 784.666 587.69 776.773 587.69 L 701.463 587.69 Z M 198.467 556.92 C 195.387 556.92 192.567 555.64 190.007 553.08 C 187.44 550.513 186.157 547.693 186.157 544.62 L 186.157 412.46 C 186.157 409.387 187.44 406.567 190.007 404 C 192.567 401.44 195.387 400.16 198.467 400.16 L 287.697 400.16 C 290.77 400.16 293.59 401.44 296.157 404 C 298.724 406.567 300.007 409.387 300.007 412.46 L 300.007 544.62 C 300.007 547.693 298.724 550.513 296.157 553.08 C 293.59 555.64 290.77 556.92 287.697 556.92 L 198.467 556.92 Z M 228.077 587.69 L 228.077 634.62 C 228.077 638.92 229.5 642.493 232.347 645.34 C 235.187 648.193 238.75 649.62 243.037 649.62 C 247.324 649.62 251.03 648.193 254.157 645.34 C 257.284 642.493 258.847 638.92 258.847 634.62 L 258.847 587.69 L 290.617 587.69 C 301.637 587.69 311.084 583.777 318.957 575.95 C 326.83 568.117 330.767 558.723 330.767 547.77 L 330.767 409.54 C 330.767 398.52 326.83 389.073 318.957 381.2 C 311.084 373.327 301.637 369.39 290.617 369.39 L 198.467 369.39 C 187.594 369.39 177.694 373.327 168.767 381.2 C 159.847 389.073 155.387 398.52 155.387 409.54 L 155.387 547.77 C 155.387 558.723 159.847 568.117 168.767 575.95 C 177.694 583.777 187.594 587.69 198.467 587.69 L 228.077 587.69 Z M 603.383 587.69 C 607.803 587.69 611.436 586.217 614.283 583.27 C 617.13 580.323 618.553 576.67 618.553 572.31 L 618.553 384.77 C 618.553 380.41 617.056 376.757 614.063 373.81 C 611.076 370.863 607.373 369.39 602.953 369.39 C 598.533 369.39 594.9 370.863 592.053 373.81 C 589.206 376.757 587.783 380.41 587.783 384.77 L 587.783 572.31 C 587.783 576.67 589.276 580.323 592.263 583.27 C 595.256 586.217 598.963 587.69 603.383 587.69 Z M 422.849 587.69 C 412.898 587.474 403.322 583.483 396.251 576.726 C 389.491 569.651 385.598 560.108 385.386 550.164 L 385.391 383.745 C 385.619 380.204 387.416 376.098 389.659 373.551 L 389.726 373.476 L 389.764 373.442 L 389.807 373.403 C 392.36 371.18 396.379 369.39 400.022 369.39 C 403.719 369.39 407.925 371.442 410.4 373.67 L 410.485 373.747 L 410.525 373.794 L 410.558 373.833 C 412.726 376.416 414.251 380.469 414.448 383.936 L 414.445 550.314 C 414.278 552.931 414.659 554.287 416.053 555.678 L 416.085 555.646 L 416.166 555.728 L 416.232 555.661 L 416.841 556.398 L 417.501 557.006 L 417.441 557.069 C 418.83 558.472 420.242 558.785 422.922 558.628 L 497.335 558.631 C 500.001 558.8 501.355 558.41 502.769 556.954 L 502.705 556.883 L 503.363 556.288 L 503.964 555.57 L 504.028 555.635 L 504.358 555.309 C 505.529 554.017 505.788 552.68 505.65 550.154 L 505.655 383.746 C 505.882 380.205 507.682 376.094 509.929 373.545 L 510.026 373.447 L 510.072 373.405 C 512.617 371.198 516.639 369.39 520.288 369.39 C 523.981 369.39 528.187 371.438 530.663 373.67 L 530.753 373.75 L 530.797 373.803 L 530.82 373.831 C 532.992 376.417 534.516 380.468 534.711 383.936 L 534.711 550.227 C 534.495 560.178 530.505 569.753 523.747 576.825 C 516.67 583.587 507.131 587.478 497.184 587.69 L 422.849 587.69 Z",
    "revanced_disable_music_video_in_album" to "M 175.38 760 Q 152.33 760 136.16 743.84 Q 120 727.67 120 704.62 L 120 255.38 Q 120 232.69 136.73 216.35 Q 153.46 200 176.15 200 L 192.31 200 L 339.69 347.38 L 150.77 347.38 L 150.77 704.62 Q 150.77 715.38 157.69 722.31 Q 164.62 729.23 175.38 729.23 L 721.54 729.23 L 752.31 760 L 175.38 760 Z M 813.46 738.23 L 809.23 734 L 809.23 347.38 L 439.54 347.38 L 292.92 200 L 354.77 200 L 414.92 322.77 L 408.77 316.62 L 536.46 316.62 L 479.38 200 L 593.23 200 L 650.31 316.62 L 774.92 316.62 L 717.85 200 L 784.62 200 Q 807.67 200 823.84 216.16 Q 840 232.33 840 255.38 L 840 688.96 Q 840 704.89 832.92 717.56 Q 825.85 730.23 813.46 738.23 Z M 806.85 858.23 L 101.77 153.15 L 124 131.69 L 828.31 836 L 806.85 858.23 Z M 486.15 538.31 Z M 625.15 539.92 Z",
    "revanced_enable_opus_codec" to "M 498.445 225.191 C 409.356 225.838 332.555 239.944 268.01 267.467 C 188.575 301.394 135.618 351.697 109.18 418.362 C 101.242 438.803 96.979 458.062 96.352 476.146 C 88.714 607.252 172.458 681.097 224.169 713.924 C 244.921 727.904 263.372 734.832 263.372 734.832 L 287.071 658.597 L 294.079 639.858 C 325.275 645.791 359.951 649.928 398.303 652.167 C 515.733 659.061 614.148 645.566 693.583 611.631 C 773.017 577.737 825.537 527.842 851.135 461.903 C 876.732 396.008 864.533 342.108 814.505 300.154 L 814.473 300.178 C 775.008 267.112 714.252 244.985 632.37 233.678 L 572.196 426.243 C 570.897 433.312 568.657 441.327 565.19 450.572 C 559.043 466.019 551.647 478.747 542.959 488.769 C 534.258 498.807 524.523 506.634 513.737 512.347 C 502.941 518.017 491.197 521.948 478.518 524.105 C 465.825 526.254 452.715 526.918 439.159 526.125 C 425.585 525.33 414.037 523.471 404.537 520.539 C 395.028 517.61 386.282 512.762 378.304 505.965 C 372.411 499.296 368.985 490.546 368.048 479.692 C 367.107 468.851 369.725 455.441 375.884 439.461 C 381.399 425.573 388.375 413.463 396.83 403.174 C 405.276 392.881 415.157 384.897 426.462 379.237 C 437.255 373.565 448.857 369.761 461.278 367.847 C 473.665 365.944 487.441 365.446 502.556 366.332 C 515.082 367.074 526.741 368.933 537.562 371.95 C 542.691 373.364 547.191 375.238 551.102 377.488 L 597.276 229.622 C 585.876 228.54 574.214 227.586 562.088 226.888 C 540.223 225.599 519.004 225.042 498.445 225.191 Z M 518.855 249.594 C 532.487 249.804 546.427 250.324 560.678 251.16 L 560.698 251.16 C 562.213 251.25 563.612 251.406 565.109 251.5 L 535.4 346.648 C 525.29 344.382 514.888 342.713 503.978 342.062 L 503.954 342.062 C 487.461 341.097 472.038 341.603 457.634 343.816 L 457.626 343.816 C 442.789 346.102 428.615 350.728 415.512 357.582 C 401.195 364.78 388.585 375.037 378.204 387.688 C 367.985 400.129 359.768 414.509 353.446 430.424 L 353.407 430.541 L 353.357 430.663 C 346.385 448.758 342.547 465.348 343.979 481.818 C 345.259 496.642 350.489 511.07 360.254 522.123 L 361.391 523.411 L 362.7 524.521 C 372.993 533.291 384.783 539.883 397.476 543.79 C 409.48 547.489 422.794 549.525 437.751 550.399 C 452.997 551.29 467.958 550.539 482.525 548.071 L 482.54 548.071 C 497.555 545.518 511.798 540.792 524.906 533.909 L 524.946 533.885 L 524.987 533.872 C 538.522 526.703 550.686 516.838 561.168 504.753 C 572.054 492.194 580.69 477.027 587.621 459.617 L 587.714 459.387 L 587.799 459.155 C 591.346 449.699 593.758 441.116 595.389 433.03 L 649.024 261.425 C 717.399 273.095 767.93 292.827 799.018 318.869 L 799.418 319.208 C 820.988 337.418 832.841 356.322 837.627 377.455 C 842.446 398.732 840.147 423.42 828.635 453.052 L 828.635 453.061 C 805.611 512.368 759.271 557.188 684.154 589.241 L 684.147 589.249 C 609.196 621.269 514.533 634.631 399.718 627.888 L 399.71 627.888 C 362.232 625.704 328.564 621.677 298.567 615.969 L 278.621 612.173 L 264.224 650.675 L 248.83 700.171 C 244.984 697.977 241.9 696.607 237.614 693.718 L 237.338 693.538 L 237.059 693.363 C 189.221 662.996 113.458 597.771 120.463 477.563 L 120.487 477.28 L 120.495 476.99 C 121.009 462.165 124.543 445.616 131.66 427.278 C 155.541 367.135 202.398 321.901 277.438 289.85 C 333.686 265.863 400.767 252.328 478.881 249.884 C 491.901 249.475 505.222 249.379 518.855 249.594 Z",
    "revanced_debug" to "M 243.08 447.46 L 243.08 413.51 Q 243.08 352.38 270.69 302.62 Q 298.31 252.85 344.62 220.23 L 281.15 156.77 L 311 126.15 L 382.81 197.85 Q 404.16 187.38 429.23 182.04 Q 454.31 176.69 479.84 176.69 Q 505.38 176.69 530.65 182.04 Q 555.92 187.38 577.31 197.85 L 649 126.15 L 678.85 156.77 L 615.38 220.23 Q 661.69 252.85 689.31 302.67 Q 716.92 352.5 716.92 413.55 L 716.92 447.46 L 243.08 447.46 Z M 581.54 379.77 Q 595.92 379.77 605.65 369.65 Q 615.38 359.54 615.38 345.92 Q 615.38 331.54 605.65 321.81 Q 595.92 312.08 581.54 312.08 Q 567.15 312.08 557.42 321.81 Q 547.69 331.54 547.69 345.92 Q 547.69 359.54 557.42 369.65 Q 567.15 379.77 581.54 379.77 Z M 378.46 379.77 Q 392.85 379.77 402.58 369.65 Q 412.31 359.54 412.31 345.92 Q 412.31 331.54 402.58 321.81 Q 392.85 312.08 378.46 312.08 Q 364.08 312.08 354.35 321.81 Q 344.62 331.54 344.62 345.92 Q 344.62 359.54 354.35 369.65 Q 364.08 379.77 378.46 379.77 Z M 480 853.85 Q 381 853.85 312.04 784.88 Q 243.08 715.92 243.08 616.92 L 243.08 481.31 L 716.92 481.31 L 716.92 617.1 Q 716.92 716.23 647.96 785.04 Q 579 853.85 480 853.85 Z",
    "revanced_external_downloader_action" to "settings_header_downloads_and_storage",
    "morphe_potoken_provider" to "M 480 856.92 L 140 665.54 L 140 288.85 L 480 103.08 L 820 288.85 L 820 665.54 L 480 856.92 Z M 369.08 400.46 Q 389.77 374.38 418.5 359.5 Q 447.23 344.62 480 344.62 Q 512.77 344.62 541.5 359.5 Q 570.23 374.38 590.92 400.46 L 770.85 298.15 L 480 138.46 L 189.15 298.15 L 369.08 400.46 Z M 464.62 812.46 L 464.62 616.23 Q 413.38 606.85 379 569.15 Q 344.62 531.46 344.62 480 Q 344.62 466.69 347.27 454.04 Q 349.92 441.38 354.69 428.08 L 170.77 323.54 L 170.77 647.46 L 464.62 812.46 Z M 554.38 554.38 Q 584.62 524.15 584.62 480 Q 584.62 435.85 554.38 405.62 Q 524.15 375.38 480 375.38 Q 435.85 375.38 405.62 405.62 Q 375.38 435.85 375.38 480 Q 375.38 524.15 405.62 554.38 Q 435.85 584.62 480 584.62 Q 524.15 584.62 554.38 554.38 Z M 495.38 812.46 L 789.23 647.46 L 789.23 323.54 L 605.31 428.08 Q 610.08 441.38 612.73 454.04 Q 615.38 466.69 615.38 480 Q 615.38 531.46 581 569.15 Q 546.62 606.85 495.38 616.23 L 495.38 812.46 Z",
    "morphe_spoof_video_streams" to "M 270.77 793.85 L 270.77 824.62 Q 270.77 833.85 278.46 841.54 Q 286.15 849.23 295.38 849.23 L 664.62 849.23 Q 673.85 849.23 681.54 841.54 Q 689.23 833.85 689.23 824.62 L 689.23 793.85 L 270.77 793.85 Z M 687.54 569.69 Q 669.38 566.69 656.69 558.77 Q 644 550.85 635.46 539.77 L 620.54 547.38 Q 615.54 550.15 610.42 548.77 Q 605.31 547.38 602.31 543.15 L 600.38 540.92 Q 597.38 536.69 598.94 531.55 Q 600.49 526.41 604.38 523.23 L 618.62 512.69 Q 612.08 497.08 612.08 479.54 Q 612.08 462 618.62 445.62 L 604.38 435.08 Q 600.49 432.1 598.94 426.86 Q 597.38 421.62 600.41 416.72 L 602.31 415.15 Q 604.54 410.15 609.65 409.15 Q 614.77 408.15 619.77 410.92 L 635.46 418.54 Q 644 407.46 656.46 399.54 Q 668.92 391.62 687.54 388.62 L 689.23 370.23 Q 689.16 364.45 692.93 360.84 Q 696.71 357.23 702.35 357.23 L 706.46 357.23 Q 711.83 357.23 715.27 360.93 Q 718.7 364.62 719.54 370.23 L 721.23 388.62 Q 739.85 391.62 751.92 399.54 Q 764 407.46 773.31 418.54 L 788.23 410.92 Q 793.23 408.15 798.35 409.54 Q 803.46 410.92 806.46 415.92 L 808.38 417.38 Q 810.62 421.62 809.45 426.86 Q 808.28 432.1 804.38 435.08 L 790.15 445.62 Q 796.69 462 796.69 479.54 Q 796.69 497.08 790.15 512.69 L 804.38 523.23 Q 808.28 527.18 809.45 532.32 Q 810.62 537.46 807.62 541.69 L 805.69 543.92 Q 803.46 548.15 798.35 549.15 Q 793.23 550.15 788.23 547.38 L 773.31 539.77 Q 764 550.85 751.31 558.77 Q 738.62 566.69 721.23 569.69 L 719.54 588.08 Q 718.67 593.34 715.07 596.82 Q 711.46 600.31 706.08 600.31 L 701.85 600.31 Q 696.46 600.31 692.79 596.7 Q 689.13 593.09 689.23 588.08 L 687.54 569.69 Z M 704 543.23 Q 730.85 543.23 749.85 524.62 Q 768.85 506 768.85 479.15 Q 768.85 452.31 749.95 433.69 Q 731.05 415.08 704.38 415.08 Q 677.15 415.08 658.54 433.76 Q 639.92 452.44 639.92 478.77 Q 639.92 506 658.54 524.62 Q 677.15 543.23 704 543.23 Z M 270.77 166.15 L 689.23 166.15 L 689.23 135.38 Q 689.23 126.15 681.54 118.46 Q 673.85 110.77 664.62 110.77 L 295.38 110.77 Q 286.15 110.77 278.46 118.46 Q 270.77 126.15 270.77 135.38 L 270.77 166.15 Z M 270.77 166.15 L 270.77 110.77 L 270.77 166.15 Z M 270.77 793.85 L 270.77 849.23 L 270.77 793.85 Z M 295.38 880 Q 272.94 880 256.47 863.53 Q 240 847.06 240 824.62 L 240 135.38 Q 240 112.94 256.47 96.47 Q 272.94 80 295.38 80 L 664.62 80 Q 687.06 80 703.53 96.47 Q 720 112.94 720 135.38 L 720 246 Q 720 252.58 715.54 256.98 Q 711.08 261.38 704.43 261.38 Q 697.77 261.38 693.5 256.98 Q 689.23 252.58 689.23 246 L 689.23 196.92 L 270.77 196.92 L 270.77 763.08 L 689.23 763.08 L 689.23 714 Q 689.23 707.42 693.69 703.02 Q 698.15 698.62 704.8 698.62 Q 711.46 698.62 715.73 703.02 Q 720 707.42 720 714 L 720 824.62 Q 720 847.06 703.53 863.53 Q 687.06 880 664.62 880 L 295.38 880 Z",
    "morphe_sanitize_sharing_links" to "M 264.874 586.16 C 219.754 586.16 181.294 570.263 149.494 538.47 C 117.694 506.677 101.794 468.227 101.794 423.12 C 101.794 378.013 117.694 339.55 149.494 307.73 C 181.294 275.91 219.754 260 264.874 260 L 395.644 260 C 399.998 260 403.651 261.497 406.604 264.49 C 409.551 267.477 411.024 271.18 411.024 275.6 C 411.024 280.02 409.551 283.653 406.604 286.5 C 403.651 289.347 399.998 290.77 395.644 290.77 L 264.784 290.77 C 228.004 290.77 196.771 303.59 171.084 329.23 C 145.404 354.87 132.564 386.073 132.564 422.84 C 132.564 459.613 145.404 490.9 171.084 516.7 C 196.771 542.493 228.004 555.39 264.784 555.39 L 395.644 555.39 C 399.998 555.39 403.651 556.883 406.604 559.87 C 409.551 562.863 411.024 566.57 411.024 570.99 C 411.024 575.41 409.551 579.043 406.604 581.89 C 403.651 584.737 399.998 586.16 395.644 586.16 L 264.874 586.16 Z M 774.144 538.511 C 771.086 540.683 766.86 540.783 764.544 540.57 C 760.366 540.185 758.078 538.357 754.98 535.666 C 751.882 532.975 751.63 531.654 750.649 528.904 C 750.182 527.596 748.871 524.358 751.415 519.354 C 751.415 519.354 791.024 460.087 791.024 423.32 C 791.024 386.547 778.184 355.26 752.504 329.46 C 726.817 303.667 695.584 290.77 658.804 290.77 L 527.944 290.77 C 523.591 290.77 519.937 289.277 516.984 286.29 C 514.037 283.297 512.564 279.59 512.564 275.17 C 512.564 270.75 514.037 267.117 516.984 264.27 C 519.937 261.423 523.591 260 527.944 260 L 658.714 260 C 703.834 260 742.294 275.897 774.094 307.69 C 805.894 339.483 821.794 377.933 821.794 423.04 C 821.794 468.147 775.114 537.606 774.094 538.43 C 773.074 539.254 774.144 538.511 774.144 538.511 Z M 339.874 438.46 C 335.514 438.46 331.861 436.967 328.914 433.98 C 325.961 430.987 324.484 427.28 324.484 422.86 C 324.484 418.44 325.961 414.807 328.914 411.96 C 331.861 409.12 335.514 407.7 339.874 407.7 L 584.484 407.7 C 588.344 407.7 591.874 409.193 595.074 412.18 C 598.274 415.173 599.874 418.88 599.874 423.3 C 599.874 427.72 598.274 431.353 595.074 434.2 C 591.874 437.04 588.344 438.46 584.484 438.46 L 339.874 438.46 Z M 646.735 588.639 L 693.414 588.639 L 693.414 455.293 C 693.625 448.262 691.73 443.428 686.819 438.764 C 682.285 433.815 677.325 431.938 670.075 431.938 C 662.807 431.938 658.004 433.624 653.477 438.498 C 648.582 443.064 646.523 448.007 646.735 455.196 L 646.735 588.639 Z M 535.979 661.988 L 804.17 661.988 L 804.17 621.073 C 804.243 619.885 804.252 619.077 804.117 618.501 C 803.933 617.98 803.629 617.584 802.916 617.122 L 802.882 617.102 L 802.939 617.136 L 802.837 617.054 L 802.682 616.929 L 802.549 616.765 C 802.173 616.141 801.725 615.567 801.043 615.343 C 800.452 615.148 799.673 615.201 798.63 615.302 L 541.758 615.309 C 540.691 615.221 539.923 615.135 539.324 615.274 C 538.608 615.44 538.111 616 537.717 616.642 L 537.652 616.721 L 537.57 616.815 L 537.447 616.924 C 536.071 617.969 535.788 618.595 535.971 620.804 L 535.979 661.988 Z M 508.72 774.053 L 508.78 774.118 L 508.859 774.245 C 509.474 775.283 509.976 775.881 510.571 776.247 C 511.209 776.521 511.95 776.583 513.159 776.417 L 513.22 776.409 L 513.152 776.418 L 565.057 776.41 L 565.057 732.567 C 565.284 729.457 566.793 725.542 568.823 723.197 L 568.859 723.155 L 568.892 723.117 L 568.98 723.039 C 571.239 721.103 575.188 719.199 578.494 719.199 C 581.796 719.199 585.587 720.982 587.831 722.966 L 587.879 723.011 L 587.933 723.06 L 587.966 723.091 L 588.065 723.203 C 589.949 725.489 591.494 729.213 591.72 732.322 L 591.726 776.41 L 656.742 776.41 L 656.742 732.568 C 656.974 729.451 658.491 725.532 660.502 723.204 L 660.527 723.174 L 660.572 723.122 L 660.672 723.035 C 662.928 721.096 666.87 719.199 670.179 719.199 C 673.482 719.199 677.271 720.98 679.514 722.964 L 679.567 723.014 L 679.616 723.059 L 679.65 723.09 L 679.746 723.198 C 681.629 725.486 683.175 729.217 683.401 732.322 L 683.407 776.41 L 748.423 776.41 L 748.423 732.568 C 748.656 729.451 750.165 725.553 752.17 723.221 L 752.225 723.161 L 752.262 723.12 L 752.344 723.048 C 754.601 721.106 758.552 719.199 761.86 719.199 C 765.214 719.199 768.948 721.002 771.135 722.905 L 771.253 723.013 L 771.299 723.055 L 771.418 723.196 C 773.249 725.43 774.834 729.143 775.085 732.292 L 775.093 776.41 L 826.747 776.41 L 826.743 776.41 C 828.006 776.549 828.813 776.524 829.478 776.288 C 830.101 775.964 830.588 775.454 831.148 774.44 L 831.197 774.357 L 831.239 774.29 L 831.34 774.176 C 832.184 773.282 832.647 772.626 832.853 771.97 C 832.961 771.295 832.846 770.602 832.392 769.542 L 832.395 769.548 L 807.926 684.253 L 532.224 684.253 L 507.807 769.382 L 507.811 769.372 C 507.368 770.472 507.205 771.203 507.272 771.877 C 507.439 772.532 507.826 773.138 508.662 773.991 L 508.72 774.053 Z M 823.872 803.08 L 516.178 803.08 C 505.681 802.767 495.733 797.822 488.81 789.629 C 482.33 780.953 480.227 769.972 482.969 759.447 L 509.309 668.961 L 509.309 623.173 C 509.536 614.027 513.263 605.083 519.403 598.606 C 525.882 592.467 534.786 588.865 543.927 588.639 L 620.065 588.639 L 620.065 455.228 C 620.295 441.882 625.518 429.339 634.704 419.822 C 644.207 410.638 656.692 405.268 670.075 405.268 C 683.46 405.268 696.029 410.726 705.528 419.906 C 714.719 429.427 719.854 441.944 720.084 455.286 L 720.084 588.639 L 796.305 588.639 C 805.448 588.867 814.4 592.6 820.877 598.737 C 827.014 605.213 830.615 614.113 830.84 623.256 L 830.84 668.97 L 857.238 760.388 C 859.706 770.645 857.386 781.446 851.039 789.956 C 844.225 798.038 834.36 802.775 823.872 803.08 Z",
    "revanced_watch_history_type" to "M 477 800 Q 350.308 800 259 714.116 Q 167.692 628.231 160 501.308 L 190.769 501.308 Q 200 614 281.385 691.615 Q 362.769 769.231 477 769.231 Q 598.615 769.231 683.154 684.077 Q 767.692 598.923 767.692 477.308 Q 767.692 357.154 682.923 273.961 Q 598.154 190.769 477 190.769 Q 415.923 190.769 361.038 216.385 Q 306.154 242 263.692 286.077 L 360.231 286.077 L 360.231 316.846 L 208.923 316.846 L 208.923 165 L 239.692 165 L 239.692 266.385 Q 286.307 216.923 347.808 188.461 Q 409.308 160 477 160 Q 543.539 160 601.846 184.923 Q 660.154 209.846 703.885 253.346 Q 747.616 296.846 773.039 354.923 Q 798.462 413 798.462 478.769 Q 798.462 545.308 773.039 604 Q 747.616 662.692 703.885 705.923 Q 660.154 749.154 601.846 774.577 Q 543.539 800 477 800 Z M 612.692 631.462 L 465.615 485.615 L 465.615 278.538 L 496.385 278.538 L 496.385 472.923 L 634.923 609.231 L 612.692 631.462 Z",
    "revanced_translations" to "M 557.85 719.92 L 513.69 830.23 Q 512.23 834.38 507.81 837.19 Q 503.38 840 499 840 Q 490.69 840 485.92 832.77 Q 481.15 825.54 484.85 818.23 L 647.15 411.69 Q 648.85 406.08 653.35 403.04 Q 657.85 400 663.46 400 L 677.85 400 Q 682.69 400 687.58 403.04 Q 692.46 406.08 694.15 411.69 L 856.46 817.46 Q 860.15 825.54 855.38 832.77 Q 850.62 840 842.31 840 Q 836.92 840 832.5 837.19 Q 828.08 834.38 826.62 830 L 782.46 719.92 L 557.85 719.92 Z M 356.85 528.23 L 173 713.38 Q 167.85 717.54 161.62 717.65 Q 155.38 717.77 151 713.38 Q 145.85 708.23 145.85 702.38 Q 145.85 696.54 151 691.38 L 335.62 506 Q 293.85 463 257.04 407.35 Q 220.23 351.69 206.85 310.77 L 241.08 310.77 Q 254 346.08 286.88 395.77 Q 319.77 445.46 357.85 483.77 Q 416.15 424.23 458.23 355.88 Q 500.31 287.54 512.69 230.77 L 110.77 230.77 Q 103.92 230.77 99.65 226.5 Q 95.38 222.23 95.38 215.38 Q 95.38 208.54 99.65 204.27 Q 103.92 200 110.77 200 L 344.62 200 L 344.62 166.15 Q 344.62 159.31 348.88 155.04 Q 353.15 150.77 360 150.77 Q 366.85 150.77 371.12 155.04 Q 375.38 159.31 375.38 166.15 L 375.38 200 L 609.23 200 Q 616.08 200 620.35 204.27 Q 624.62 208.54 624.62 215.38 Q 624.62 222.23 620.35 226.5 Q 616.08 230.77 609.23 230.77 L 546.23 230.77 Q 530 296.46 485.5 370.27 Q 441 444.08 379.08 506.23 L 483.38 613.31 L 470.92 645.54 L 356.85 528.23 Z M 569.62 691.08 L 770.69 691.08 L 670.54 438.46 L 569.62 691.08 Z",

    "morphe_debug_feature_flags_manager" to "revanced_debug",
    "revanced_debug_export_logs_to_file" to "settings_header_downloads_and_storage",
    "morphe_ignore_audio_focus" to "morphe_music_fade_in_enabled",
    "morphe_music_disable_audio_ducking" to "morphe_music_fade_in_enabled",

    // Shared YouTube concepts retain their original 960-unit path data.
    "revanced_remove_viewer_discretion_dialog" to 
        "M 350.62 403.08 L 350.62 571.92 Q 350.62 578.71 355.03 583.2 Q 359.45 587.69 366.11 587.69 Q 372.77 " +
        "587.69 377.08 583.2 Q 381.38 578.71 381.38 571.92 L 381.38 387.31 Q 381.38 380.86 376.89 376.58 Q " +
        "372.4 372.31 365.62 372.31 L 304.15 372.31 Q 297.71 372.31 293.43 376.72 Q 289.15 381.14 289.15 " +
        "387.8 Q 289.15 394.46 293.43 398.77 Q 297.71 403.08 304.15 403.08 L 350.62 403.08 Z M 506 587.69 L " +
        "595.23 587.69 Q 606.92 587.69 616.46 578.15 Q 626 568.62 626 556.92 L 626 403.08 Q 626 391.38 " +
        "616.46 381.85 Q 606.92 372.31 595.23 372.31 L 506 372.31 Q 493.54 372.31 484.38 381.85 Q 475.23 " +
        "391.38 475.23 403.08 L 475.23 556.92 Q 475.23 568.62 484.38 578.15 Q 493.54 587.69 506 587.69 Z M " +
        "506 558.15 L 506 494.15 L 595.23 494.15 L 595.23 558.15 L 506 558.15 Z M 506 465.85 L 506 401.85 L " +
        "595.23 401.85 L 595.23 465.85 L 506 465.85 Z M 215.38 800 Q 192.33 800 176.16 783.84 Q 160 767.67 " +
        "160 744.62 L 160 215.38 Q 160 192.33 176.16 176.16 Q 192.33 160 215.38 160 L 744.62 160 Q 767.67 " +
        "160 783.84 176.16 Q 800 192.33 800 215.38 L 800 744.62 Q 800 767.67 783.84 783.84 Q 767.67 800 " +
        "744.62 800 L 215.38 800 Z M 215.38 769.23 L 744.62 769.23 Q 753.85 769.23 761.54 761.54 Q 769.23 " +
        "753.85 769.23 744.62 L 769.23 215.38 Q 769.23 206.15 761.54 198.46 Q 753.85 190.77 744.62 190.77 L " +
        "215.38 190.77 Q 206.15 190.77 198.46 198.46 Q 190.77 206.15 190.77 215.38 L 190.77 744.62 Q 190.77 " +
        "753.85 198.46 761.54 Q 206.15 769.23 215.38 769.23 Z M 190.77 190.77 L 190.77 769.23 L 190.77 " +
        "190.77 Z",
    "revanced_hide_account_menu" to 
        "M 529.92 430.08 Z M 457.77 502.23 Z M 480 809.23 Q 538.54 809.23 593.81 789.96 T 693.31 731.08 Q " +
        "647.08 695.77 592.8 676.42 Q 538.51 657.08 479.99 657.08 Q 421.46 657.08 366.81 675.65 Q 312.15 " +
        "694.23 267.46 731.08 Q 310.92 770.69 366.19 789.96 Q 421.46 809.23 480 809.23 Z M 561.38 463.31 L " +
        "539.15 441.08 Q 553.08 429.31 560.42 412.18 Q 567.77 395.05 567.77 376.85 Q 567.77 340.23 542.19 " +
        "314.65 Q 516.62 289.08 480 289.08 Q 461.79 289.08 444.67 296.04 Q 427.54 303 415.77 317.69 L 393.54 " +
        "295.46 Q 410.14 277.38 432.58 267.85 Q 455.02 258.31 480.34 258.31 Q 529.31 258.31 563.92 292.92 Q " +
        "598.54 327.54 598.54 376.51 Q 598.54 401.83 589 424.27 Q 579.46 446.71 561.38 463.31 Z M 778.92 " +
        "680.85 L 757.92 659.08 Q 782.31 618.15 795.77 573.27 Q 809.23 528.38 809.23 480 Q 809.23 342.62 " +
        "713.31 246.69 Q 617.38 150.77 480 150.77 Q 431.62 150.77 386.73 163.85 Q 341.85 176.92 301.15 " +
        "203.08 L 279.15 181.08 Q 324.23 150.77 374.98 135.38 Q 425.74 120 480 120 Q 554.7 120 620.4 148.35 " +
        "T 734.7 225.3 Q 783.3 273.9 811.65 339.6 Q 840 405.3 840 480 Q 840 534.26 824.62 585.02 Q 809.23 " +
        "635.77 778.92 680.85 Z M 479.7 840 Q 405.18 840 339.63 811.58 Q 274.08 783.15 225.42 734.58 Q " +
        "176.76 686 148.38 620.33 Q 120 554.66 120 480 Q 120 416.77 141.04 357.04 T 203.92 248.62 L 75.23 " +
        "119.69 L 97.46 97.46 L 872.92 872.92 L 850.69 895.15 L 225.15 269.85 Q 188.23 315.15 169.5 368.88 Q " +
        "150.77 422.62 150.77 480 Q 150.77 544.59 174.58 603.49 Q 198.38 662.38 242 708.85 Q 295.38 672.69 " +
        "355.47 649.5 Q 415.56 626.31 480 626.31 Q 536.77 626.31 590.27 644.62 Q 643.77 662.92 691.92 692.92 " +
        "L 734.31 735.31 Q 683.46 786.92 617.5 813.46 Q 551.54 840 479.7 840 Z",
    "revanced_hide_fullscreen_ads" to 
        "M 303 800 L 303 657 L 160 657 L 160 626.23 L 333.77 626.23 L 333.77 800 L 303 800 Z M 627 800 L 627 " +
        "626.23 L 800.77 626.23 L 800.77 657 L 657.77 657 L 657.77 800 L 627 800 Z M 160 333.77 L 160 303 L " +
        "303 303 L 303 160 L 333.77 160 L 333.77 333.77 L 160 333.77 Z M 627 333.77 L 627 160 L 657.77 160 L " +
        "657.77 303 L 800.77 303 L 800.77 333.77 L 627 333.77 Z",
    "revanced_hide_general_ads" to 
        "M 215.38 800 Q 192.33 800 176.16 783.84 Q 160 767.67 160 744.62 L 160 215.38 Q 160 192.33 176.16 " +
        "176.16 Q 192.33 160 215.38 160 L 744.62 160 Q 767.67 160 783.84 176.16 Q 800 192.33 800 215.38 L " +
        "800 744.62 Q 800 767.67 783.84 783.84 Q 767.67 800 744.62 800 L 215.38 800 Z M 215.38 769.23 L " +
        "744.62 769.23 Q 753.85 769.23 761.54 761.54 Q 769.23 753.85 769.23 744.62 L 769.23 306.23 L 190.77 " +
        "306.23 L 190.77 744.62 Q 190.77 753.85 198.46 761.54 Q 206.15 769.23 215.38 769.23 Z",
    "revanced_hide_paid_promotion_label" to 
        "M 462.54 747.77 L 495.23 747.77 L 495.23 699.62 Q 543.15 698 581.77 670.19 Q 620.38 642.38 620.38 " +
        "588.31 Q 620.38 541.92 592.54 513.77 Q 564.69 485.62 494.15 458.15 Q 428.46 433.38 408.62 415.15 Q " +
        "388.77 396.92 388.77 363.38 Q 388.77 330.85 414.73 309 T 482 287.15 Q 512 287.15 534 300.38 Q 556 " +
        "313.62 571.77 337 L 599 324.77 Q 582 295.92 555.54 279 T 497.23 259.62 L 497.23 212.46 L 464.54 " +
        "212.46 L 464.54 259.62 Q 412 266.62 384.42 295.96 Q 356.85 325.31 356.85 363.38 Q 356.85 407.77 " +
        "384.92 433.69 Q 413 459.62 478.38 484.62 Q 544.62 511.08 566.92 532.04 Q 589.23 553 589.23 588.31 Q " +
        "589.23 630.31 557.35 650.58 Q 525.46 670.85 486.23 670.85 Q 449.54 670.85 419.42 650.38 Q 389.31 " +
        "629.92 372.69 593.46 L 344 605.08 Q 364.23 644.92 393.58 666.42 Q 422.92 687.92 462.54 697.62 L " +
        "462.54 747.77 Z M 480 840 Q 405.69 840 340.38 811.58 Q 275.08 783.15 225.96 734.04 Q 176.85 684.92 " +
        "148.42 619.62 Q 120 554.31 120 480 Q 120 405.46 148.42 339.77 Q 176.85 274.08 225.96 225.46 Q " +
        "275.08 176.85 340.38 148.42 Q 405.69 120 480 120 Q 554.54 120 620.23 148.42 Q 685.92 176.85 734.54 " +
        "225.46 Q 783.15 274.08 811.58 339.77 Q 840 405.46 840 480 Q 840 554.31 811.58 619.62 Q 783.15 " +
        "684.92 734.54 734.04 Q 685.92 783.15 620.23 811.58 Q 554.54 840 480 840 Z M 480 809.23 Q 617.38 " +
        "809.23 713.31 713.19 Q 809.23 617.15 809.23 480 Q 809.23 342.62 713.31 246.69 Q 617.38 150.77 480 " +
        "150.77 Q 342.85 150.77 246.81 246.69 Q 150.77 342.62 150.77 480 Q 150.77 617.15 246.81 713.19 Q " +
        "342.85 809.23 480 809.23 Z M 480 480 Z",
    "revanced_hide_promotion_alert_banner" to 
        "M 721.54 495.38 L 721.54 464.62 L 846.15 464.62 L 846.15 495.38 L 721.54 495.38 Z M 766.15 758.46 L " +
        "665.92 683.85 L 685 659.69 L 785.23 734.31 L 766.15 758.46 Z M 683.38 297 L 664.31 272.85 L 763.08 " +
        "198.46 L 782.15 222.62 L 683.38 297 Z M 224.62 718.46 L 224.62 566.15 L 169.23 566.15 Q 146.79 " +
        "566.15 130.32 549.68 Q 113.85 533.21 113.85 510.77 L 113.85 449.23 Q 113.85 426.79 130.32 410.32 Q " +
        "146.79 393.85 169.23 393.85 L 327.69 393.85 L 486.15 300 L 486.15 660 L 327.69 566.15 L 255.38 " +
        "566.15 L 255.38 718.46 L 224.62 718.46 Z M 455.38 605.54 L 455.38 354.46 L 336 424.62 L 169.23 " +
        "424.62 Q 160 424.62 152.31 432.31 Q 144.62 440 144.62 449.23 L 144.62 510.77 Q 144.62 520 152.31 " +
        "527.69 Q 160 535.38 169.23 535.38 L 336 535.38 L 455.38 605.54 Z M 556.92 595.54 L 556.92 364.46 Q " +
        "577 383.08 589.27 413.35 Q 601.54 443.62 601.54 480 Q 601.54 516.38 589.27 546.65 Q 577 576.92 " +
        "556.92 595.54 Z M 300 480 Z",
    "revanced_hide_navigation_bar" to 
        "M 215.38 800 Q 192.33 800 176.16 783.84 Q 160 767.67 160 744.62 L 160 215.38 Q 160 192.33 176.16 " +
        "176.16 Q 192.33 160 215.38 160 L 744.62 160 Q 767.67 160 783.84 176.16 Q 800 192.33 800 215.38 L " +
        "800 744.62 Q 800 767.67 783.84 783.84 Q 767.67 800 744.62 800 L 215.38 800 Z M 190.77 624.62 L " +
        "769.23 624.62 L 769.23 215.38 Q 769.23 206.15 761.54 198.46 Q 753.85 190.77 744.62 190.77 L 215.38 " +
        "190.77 Q 206.15 190.77 198.46 198.46 Q 190.77 206.15 190.77 215.38 L 190.77 624.62 Z M 190.77 " +
        "655.38 L 190.77 744.62 Q 190.77 753.85 198.46 761.54 Q 206.15 769.23 215.38 769.23 L 744.62 769.23 " +
        "Q 753.85 769.23 761.54 761.54 Q 769.23 753.85 769.23 744.62 L 769.23 655.38 L 190.77 655.38 Z M " +
        "190.77 655.38 L 190.77 769.23 L 190.77 655.38 Z",
    "revanced_hide_navigation_label" to 
        "M 680.38 648.31 L 658.92 626.08 L 761.92 480 L 627.92 290.77 Q 621 280 611.77 275.38 Q 602.54 " +
        "270.77 589.46 270.77 L 302.85 270.77 L 272.08 240 L 584.62 240 Q 608.31 240 627.27 251.65 Q 646.23 " +
        "263.31 659.46 281.77 L 800 480 L 680.38 648.31 Z M 745.85 857.85 L 602.62 714.62 Q 599.92 717.31 " +
        "591 718.65 Q 582.08 720 573.67 720 L 215.38 720 Q 192.38 720 176.19 703.81 Q 160 687.62 160 664.62 " +
        "L 160 304.62 Q 160 297.54 161.85 290.69 Q 163.69 283.85 165.38 277.38 L 86.77 198.77 L 108.77 " +
        "176.77 L 767.85 835.62 L 745.85 857.85 Z M 383.77 497.69 Z M 480 446.92 Z M 577.23 689.23 L 190.77 " +
        "302.77 L 190.77 664.62 Q 190.77 673.85 198.46 681.54 Q 206.15 689.23 215.38 689.23 L 577.23 689.23 Z",
    "revanced_enable_comments_scroll_top" to 
        "M 200 190.77 L 200 160 L 760 160 L 760 190.77 L 200 190.77 Z M 464.62 800 L 464.62 349.08 L 332.85 " +
        "480.85 L 310.62 458.62 L 480 289.23 L 647.69 456.92 L 625.46 479.15 L 495.38 349.08 L 495.38 800 L " +
        "464.62 800 Z",
    "revanced_return_youtube_username_enabled" to 
        "M 175.38 840 Q 152.33 840 136.16 823.84 Q 120 807.67 120 784.62 L 120 375.38 Q 120 352.33 136.16 " +
        "336.16 Q 152.33 320 175.38 320 L 413.85 320 L 413.85 150.77 Q 413.85 138.48 423.11 129.24 Q 432.37 " +
        "120 445.1 120 L 515.12 120 Q 527.85 120 537 129.24 Q 546.15 138.48 546.15 150.77 L 546.15 320 L " +
        "784.62 320 Q 807.67 320 823.84 336.16 Q 840 352.33 840 375.38 L 840 784.62 Q 840 807.67 823.84 " +
        "823.84 Q 807.67 840 784.62 840 L 175.38 840 Z M 175.38 809.23 L 784.62 809.23 Q 795.38 809.23 " +
        "802.31 802.31 Q 809.23 795.38 809.23 784.62 L 809.23 375.38 Q 809.23 364.62 802.31 357.69 Q 795.38 " +
        "350.77 784.62 350.77 L 546.15 350.77 L 546.15 395.38 Q 546.15 409.54 537 417.85 Q 527.85 426.15 " +
        "514.97 426.15 L 445.03 426.15 Q 432.15 426.15 423 417.85 Q 413.85 409.54 413.85 395.38 L 413.85 " +
        "350.77 L 175.38 350.77 Q 164.62 350.77 157.69 357.69 Q 150.77 364.62 150.77 375.38 L 150.77 784.62 " +
        "Q 150.77 795.38 157.69 802.31 Q 164.62 809.23 175.38 809.23 Z M 248.92 693.77 L 463.31 693.77 L " +
        "463.31 689.77 Q 463.31 675.62 456.23 664.31 T 437.46 648 Q 412.38 638.54 393.62 635.04 Q 374.85 " +
        "631.54 357.08 631.54 Q 338.85 631.54 318.5 635.65 Q 298.15 639.77 275.77 648 Q 263.08 653 256 " +
        "664.31 Q 248.92 675.62 248.92 689.77 L 248.92 693.77 Z M 563.38 629.08 L 728 629.08 L 728 598.31 L " +
        "563.38 598.31 L 563.38 629.08 Z M 357.44 598.31 Q 375.69 598.31 388.77 584.87 Q 401.85 571.42 " +
        "401.85 553.15 T 388.77 521.44 Q 375.69 508 357.44 508 T 325.75 521.41 Q 312.31 534.82 312.31 553.54 " +
        "Q 312.31 571.42 325.75 584.87 Q 339.19 598.31 357.44 598.31 Z M 563.38 536.85 L 728 536.85 L 728 " +
        "506.08 L 563.38 506.08 L 563.38 536.85 Z M 444.62 395.38 L 515.38 395.38 L 515.38 150.77 L 444.62 " +
        "150.77 L 444.62 395.38 Z M 480 580 Z",
    "sb_enabled" to 
        "M 464.62 521.23 L 464.62 152.15 L 495.38 152.15 L 495.38 521.23 L 464.62 521.23 Z M 480 801.23 Q " +
        "413.69 801.23 355.5 775.81 Q 297.31 750.38 253.69 707.15 Q 210.08 663.92 185.04 605.35 Q 160 546.77 " +
        "160 481.23 Q 160 408.92 190.92 345.96 Q 221.85 283 276.92 236.69 L 298.15 257.92 Q 247.46 298.62 " +
        "219.12 356.58 Q 190.77 414.54 190.77 481.21 Q 190.77 600.85 275.19 685.65 Q 359.62 770.46 480 " +
        "770.46 Q 600.74 770.46 684.99 685.65 Q 769.23 600.85 769.23 481.21 Q 769.23 414.54 741.27 355.96 T " +
        "663.08 257.92 L 684.54 236.69 Q 739.15 281.54 769.58 345.23 Q 800 408.92 800 481.23 Q 800 546.77 " +
        "774.96 605.35 Q 749.92 663.92 706.42 707.15 Q 662.92 750.38 604.73 775.81 Q 546.54 801.23 480 " +
        "801.23 Z",
    "sb_toast_on_skip" to 
        "M 120 803.08 L 120 175.38 Q 120 152.33 136.16 136.16 Q 152.33 120 175.38 120 L 784.62 120 Q 807.67 " +
        "120 823.84 136.16 Q 840 152.33 840 175.38 L 840 624.62 Q 840 647.67 823.84 663.84 Q 807.67 680 " +
        "784.62 680 L 243.08 680 L 120 803.08 Z M 229.38 649.23 L 784.62 649.23 Q 793.85 649.23 801.54 " +
        "641.54 Q 809.23 633.85 809.23 624.62 L 809.23 175.38 Q 809.23 166.15 801.54 158.46 Q 793.85 150.77 " +
        "784.62 150.77 L 175.38 150.77 Q 166.15 150.77 158.46 158.46 Q 150.77 166.15 150.77 175.38 L 150.77 " +
        "730.77 L 229.38 649.23 Z M 150.77 649.23 L 150.77 150.77 L 150.77 649.23 Z",
    "sb_toast_on_connection_error" to 
        "M 803.46 848.69 L 463.31 507.77 Q 399.31 511.54 341.5 539 T 243.54 609.15 L 212.85 578.46 Q 253.69 " +
        "536.85 307.04 506.92 Q 360.38 477 423.85 467.31 L 266.69 310.92 Q 218.92 329.31 166.92 364.65 Q " +
        "114.92 400 74.54 439.38 L 44.62 408.69 Q 86.77 366.31 136.23 330.85 Q 185.69 295.38 231 275.46 L " +
        "135.92 180.38 L 158.15 158.15 L 826.46 826.46 L 803.46 848.69 Z M 480 813.77 Q 457.08 813.77 440.08 " +
        "797.15 Q 423.08 780.54 423.08 756.85 Q 423.08 733.92 440.08 716.92 T 480 699.92 Q 502.92 699.92 " +
        "519.92 716.92 T 536.92 756.85 Q 536.92 780.54 519.92 797.15 Q 502.92 813.77 480 813.77 Z M 721.85 " +
        "602.23 Q 704.23 585.62 690.31 574.96 Q 676.38 564.31 654.38 553.77 L 586 484.61 Q 625.62 489.69 " +
        "666.58 513.61 Q 707.54 537.54 747.15 576.92 L 721.85 602.23 Z M 885.46 439.38 Q 803.62 359.23 " +
        "700.65 312.69 Q 597.69 266.15 480 266.15 Q 451.46 266.15 424 269.12 Q 396.54 272.08 378.15 277 L " +
        "339.77 239.38 Q 366.08 231.08 401.04 226.31 Q 436 221.54 480 221.54 Q 608.46 221.54 720.04 271.85 Q " +
        "831.62 322.15 916.92 408.69 L 885.46 439.38 Z",
    "sb_api_url" to 
        "M 255.62 760 Q 182.23 760 131.12 708.5 Q 80 657 80 583.62 Q 80 514.85 128.46 462.38 Q 176.92 409.92 " +
        "247 407.92 Q 257.77 318.62 324.46 259.42 Q 391.15 200.23 481.23 200.23 Q 578.62 200.23 646.38 " +
        "270.19 Q 714.15 340.15 714.15 438.77 L 714.15 490.46 L 738.77 490.46 Q 797.69 487.69 838.85 526.58 " +
        "Q 880 565.46 880 624.85 Q 880 680.77 840.38 720.38 Q 800.77 760 744.85 760 L 255.62 760 Z M 255.62 " +
        "729.23 L 744.85 729.23 Q 788.31 729.23 818.77 698.77 T 849.23 624.85 Q 849.23 582.15 818.77 551.69 " +
        "Q 788.31 521.23 744.85 521.23 L 683.38 521.23 L 683.38 438.77 Q 683.38 352.38 623.92 291.69 Q " +
        "564.46 231 478.77 231 Q 393.85 231 333.88 291.69 Q 273.92 352.38 273.92 438.77 L 254.15 438.77 Q " +
        "194.46 438.77 152.62 481.12 Q 110.77 523.46 110.77 584.38 Q 110.77 644.31 153.23 686.77 T 255.62 " +
        "729.23 Z M 480 480 Z",
    "sb_sponsor_color" to 
        "M 462.54 747.77 L 495.23 747.77 L 495.23 699.62 Q 543.15 698 581.77 670.19 Q 620.38 642.38 620.38 " +
        "588.31 Q 620.38 541.92 592.54 513.77 Q 564.69 485.62 494.15 458.15 Q 428.46 433.38 408.62 415.15 Q " +
        "388.77 396.92 388.77 363.38 Q 388.77 330.85 414.73 309 T 482 287.15 Q 512 287.15 534 300.38 Q 556 " +
        "313.62 571.77 337 L 599 324.77 Q 582 295.92 555.54 279 T 497.23 259.62 L 497.23 212.46 L 464.54 " +
        "212.46 L 464.54 259.62 Q 412 266.62 384.42 295.96 Q 356.85 325.31 356.85 363.38 Q 356.85 407.77 " +
        "384.92 433.69 Q 413 459.62 478.38 484.62 Q 544.62 511.08 566.92 532.04 Q 589.23 553 589.23 588.31 Q " +
        "589.23 630.31 557.35 650.58 Q 525.46 670.85 486.23 670.85 Q 449.54 670.85 419.42 650.38 Q 389.31 " +
        "629.92 372.69 593.46 L 344 605.08 Q 364.23 644.92 393.58 666.42 Q 422.92 687.92 462.54 697.62 L " +
        "462.54 747.77 Z M 480 840 Q 405.69 840 340.38 811.58 Q 275.08 783.15 225.96 734.04 Q 176.85 684.92 " +
        "148.42 619.62 Q 120 554.31 120 480 Q 120 405.46 148.42 339.77 Q 176.85 274.08 225.96 225.46 Q " +
        "275.08 176.85 340.38 148.42 Q 405.69 120 480 120 Q 554.54 120 620.23 148.42 Q 685.92 176.85 734.54 " +
        "225.46 Q 783.15 274.08 811.58 339.77 Q 840 405.46 840 480 Q 840 554.31 811.58 619.62 Q 783.15 " +
        "684.92 734.54 734.04 Q 685.92 783.15 620.23 811.58 Q 554.54 840 480 840 Z M 480 809.23 Q 617.38 " +
        "809.23 713.31 713.19 Q 809.23 617.15 809.23 480 Q 809.23 342.62 713.31 246.69 Q 617.38 150.77 480 " +
        "150.77 Q 342.85 150.77 246.81 246.69 Q 150.77 342.62 150.77 480 Q 150.77 617.15 246.81 713.19 Q " +
        "342.85 809.23 480 809.23 Z M 480 480 Z",
    "sb_selfpromo_color" to 
        "M 721.54 495.38 L 721.54 464.62 L 846.15 464.62 L 846.15 495.38 L 721.54 495.38 Z M 766.15 758.46 L " +
        "665.92 683.85 L 685 659.69 L 785.23 734.31 L 766.15 758.46 Z M 683.38 297 L 664.31 272.85 L 763.08 " +
        "198.46 L 782.15 222.62 L 683.38 297 Z M 224.62 718.46 L 224.62 566.15 L 169.23 566.15 Q 146.79 " +
        "566.15 130.32 549.68 Q 113.85 533.21 113.85 510.77 L 113.85 449.23 Q 113.85 426.79 130.32 410.32 Q " +
        "146.79 393.85 169.23 393.85 L 327.69 393.85 L 486.15 300 L 486.15 660 L 327.69 566.15 L 255.38 " +
        "566.15 L 255.38 718.46 L 224.62 718.46 Z M 455.38 605.54 L 455.38 354.46 L 336 424.62 L 169.23 " +
        "424.62 Q 160 424.62 152.31 432.31 Q 144.62 440 144.62 449.23 L 144.62 510.77 Q 144.62 520 152.31 " +
        "527.69 Q 160 535.38 169.23 535.38 L 336 535.38 L 455.38 605.54 Z M 556.92 595.54 L 556.92 364.46 Q " +
        "577 383.08 589.27 413.35 Q 601.54 443.62 601.54 480 Q 601.54 516.38 589.27 546.65 Q 577 576.92 " +
        "556.92 595.54 Z M 300 480 Z",
    "sb_interaction_color" to 
        "M 147.69 390.15 Q 147.69 317.85 176.15 255.54 Q 204.62 193.23 253.92 147.85 L 276.08 169.69 Q " +
        "231.04 211.6 204.75 267.83 Q 178.46 324.07 178.46 390.15 L 147.69 390.15 Z M 781.54 390.15 Q 781.54 " +
        "324.38 755.25 267.65 Q 728.96 210.91 683.92 168.92 L 706.08 147.85 Q 755.38 193.23 783.85 255.49 Q " +
        "812.31 317.76 812.31 390.15 L 781.54 390.15 Z M 200 750.77 L 200 720 L 264.62 720 L 264.62 392.15 Q " +
        "264.62 313.67 313.73 252.87 Q 362.85 192.08 440 178.54 L 440 160 Q 440 143.46 451.73 131.73 T 480 " +
        "120 Q 496.54 120 508.27 131.73 T 520 160 L 520 178.92 Q 597.15 192.08 646.27 252.87 Q 695.38 313.67 " +
        "695.38 392.15 L 695.38 720 L 760 720 L 760 750.77 L 200 750.77 Z M 480 463.38 Z M 480 855.38 Q " +
        "453.15 855.38 434.27 836.5 Q 415.38 817.62 415.38 790.77 L 544.62 790.77 Q 544.62 817.62 525.73 " +
        "836.5 Q 506.85 855.38 480 855.38 Z M 295.38 720 L 664.62 720 L 664.62 392.15 Q 664.62 315.62 610.58 " +
        "261.58 Q 556.54 207.54 480 207.54 Q 403.46 207.54 349.42 261.58 Q 295.38 315.62 295.38 392.15 L " +
        "295.38 720 Z",
    "sb_intro_color" to 
        "M 479.46 800 L 479.46 769.23 L 744.62 769.23 Q 753.85 769.23 761.54 761.54 Q 769.23 753.85 769.23 " +
        "744.62 L 769.23 215.38 Q 769.23 206.15 761.54 198.46 Q 753.85 190.77 744.62 190.77 L 479.46 190.77 " +
        "L 479.46 160 L 744.62 160 Q 767.67 160 783.84 176.16 Q 800 192.33 800 215.38 L 800 744.62 Q 800 " +
        "767.67 783.84 783.84 Q 767.67 800 744.62 800 L 479.46 800 Z M 462.92 609.62 L 439.92 588.15 L " +
        "532.69 495.38 L 160 495.38 L 160 464.62 L 532.23 464.62 L 439.46 371.85 L 461.69 349.62 L 592.31 " +
        "480.62 L 462.92 609.62 Z",
    "sb_outro_color" to 
        "M 215.38 800 Q 192.33 800 176.16 783.84 Q 160 767.67 160 744.62 L 160 215.38 Q 160 192.33 176.16 " +
        "176.16 Q 192.33 160 215.38 160 L 480.54 160 L 480.54 190.77 L 215.38 190.77 Q 206.15 190.77 198.46 " +
        "198.46 Q 190.77 206.15 190.77 215.38 L 190.77 744.62 Q 190.77 753.85 198.46 761.54 Q 206.15 769.23 " +
        "215.38 769.23 L 480.54 769.23 L 480.54 800 L 215.38 800 Z M 670.62 609.62 L 647.62 588.15 L 740.38 " +
        "495.38 L 367.69 495.38 L 367.69 464.62 L 739.92 464.62 L 647.15 371.85 L 669.38 349.62 L 800 480.62 " +
        "L 670.62 609.62 Z",
    "sb_preview_color" to 
        "M 215.38 800 Q 193.13 800 176.57 783.43 Q 160 766.87 160 744.62 L 160 215.38 Q 160 193.13 176.57 " +
        "176.57 Q 193.13 160 215.38 160 L 744.62 160 Q 766.87 160 783.43 176.57 Q 800 193.13 800 215.38 L " +
        "800 744.62 Q 800 766.87 783.43 783.43 Q 766.87 800 744.62 800 L 215.38 800 Z M 215.38 769.23 L " +
        "744.62 769.23 Q 755.38 769.23 762.31 762.31 Q 769.23 755.38 769.23 744.62 L 769.23 270.77 L 190.77 " +
        "270.77 L 190.77 744.62 Q 190.77 755.38 197.69 762.31 Q 204.62 769.23 215.38 769.23 Z M 480.13 " +
        "637.31 Q 416.15 637.31 364.69 604.93 Q 313.23 572.54 286.54 519.97 Q 313.23 467.39 364.56 434.66 Q " +
        "415.89 401.92 479.87 401.92 Q 543.85 401.92 595.31 434.69 T 674.23 520.15 Q 646.77 572.85 595.44 " +
        "605.08 Q 544.11 637.31 480.13 637.31 Z M 480.17 606.54 Q 527.77 606.54 569.82 583.76 Q 611.87 " +
        "560.98 640.77 520 Q 612.13 479.11 569.87 455.9 Q 527.62 432.69 479.92 432.69 Q 432.23 432.69 390.05 " +
        "455.9 Q 347.87 479.11 319.23 520 Q 348.21 560.98 390.39 583.76 Q 432.57 606.54 480.17 606.54 Z M " +
        "480 520 Z M 480.3 560 Q 496.38 560 508.19 547.89 Q 520 535.79 520 519.7 Q 520 503.62 507.89 491.81 " +
        "Q 495.79 480 479.7 480 Q 463.62 480 451.81 492.11 Q 440 504.21 440 520.3 Q 440 536.38 452.11 548.19 " +
        "Q 464.21 560 480.3 560 Z",
    "sb_hook_color" to 
        "M 443.08 800 Q 357.69 800 298.85 738.85 Q 240 677.69 240 591.54 L 240 419.38 L 371.38 553.85 L " +
        "350.15 575.31 L 270.77 492.85 L 270.77 591.54 Q 270.77 665.17 320.45 717.2 Q 370.14 769.23 442.95 " +
        "769.23 Q 515.77 769.23 565.58 717.2 Q 615.38 665.17 615.38 591.54 L 615.38 453.69 Q 583.46 448.08 " +
        "562.5 423.31 T 541.54 366.15 Q 541.54 333.77 562.5 308.62 Q 583.46 283.46 615.38 277.85 L 615.38 " +
        "120 L 646.15 120 L 646.15 277.85 Q 678.08 283.46 699.04 308.62 Q 720 333.77 720 366.15 Q 720 398.54 " +
        "699.04 423.42 Q 678.08 448.31 646.15 453.69 L 646.15 591.54 Q 646.15 677.69 587.31 738.85 Q 528.46 " +
        "800 443.08 800 Z M 630.59 424.62 Q 655.62 424.62 672.42 407.98 Q 689.23 391.35 689.23 366.33 T " +
        "672.6 324.5 Q 655.97 307.69 630.94 307.69 Q 605.92 307.69 589.12 324.32 Q 572.31 340.96 572.31 " +
        "365.98 Q 572.31 391 588.94 407.81 T 630.59 424.62 Z M 630.77 366.15 Z",
    "sb_filler_color" to 
        "M 746.08 284.77 Q 757.37 284.77 766.18 275.92 Q 775 267.08 775 256.62 Q 775 244.55 766.18 236.12 Q " +
        "757.37 227.69 746.08 227.69 Q 734.78 227.69 725.97 236.3 Q 717.15 244.9 717.15 256.62 Q 717.15 " +
        "267.08 725.97 275.92 Q 734.78 284.77 746.08 284.77 Z M 580.16 284.77 Q 591.52 284.77 600.34 275.92 " +
        "Q 609.15 267.08 609.15 256.62 Q 609.15 244.55 600.34 236.12 Q 591.52 227.69 580.16 227.69 T 560.44 " +
        "236.3 Q 552.08 244.9 552.08 256.62 Q 552.08 267.08 560.44 275.92 Q 568.8 284.77 580.16 284.77 Z M " +
        "569 425.38 L 756.85 425.38 Q 753 400.08 725.41 383.88 Q 697.82 367.69 662.95 367.69 Q 626.54 367.69 " +
        "598.92 383.88 Q 571.31 400.08 569 425.38 Z M 297.64 839.77 Q 214.96 839.77 157.48 781.44 Q 100 " +
        "723.1 100 641.92 L 100 408 L 494.15 408 L 494.15 641.92 Q 494.15 723.1 437.24 781.44 Q 380.32 " +
        "839.77 297.64 839.77 Z M 297.3 809 Q 366 809 414.69 759.58 Q 463.38 710.15 463.38 642.3 L 463.38 " +
        "438.77 L 130.77 438.77 L 130.77 642.3 Q 130.77 710.15 179.69 759.58 Q 228.61 809 297.3 809 Z M " +
        "662.92 551 Q 631.79 551 600.66 542.12 Q 569.54 533.23 549 518 L 550.54 482.54 Q 573.77 498.31 " +
        "601.71 509.27 T 662.92 520.23 Q 731.53 520.23 780.38 473.13 Q 829.23 426.04 829.23 358.31 L 829.23 " +
        "150.77 L 495.15 150.77 L 495.15 353.62 L 464.38 353.62 L 464.38 120 L 860 120 L 860 358.31 Q 860 " +
        "438.49 802.52 494.74 Q 745.04 551 662.92 551 Z M 215.22 569.38 Q 226.58 569.38 234.94 561 Q 243.31 " +
        "552.62 243.31 541.23 Q 243.31 529.52 234.94 520.91 Q 226.58 512.31 215.22 512.31 T 195.05 520.83 Q " +
        "186.23 529.34 186.23 540.93 Q 186.23 552.52 195.05 560.95 Q 203.86 569.38 215.22 569.38 Z M 380.93 " +
        "569.38 Q 392.52 569.38 400.95 561 T 409.38 541.23 Q 409.38 529.52 401 520.91 Q 392.62 512.31 381.23 " +
        "512.31 Q 369.52 512.31 360.91 520.83 Q 352.31 529.34 352.31 540.93 Q 352.31 552.52 360.83 560.95 Q " +
        "369.34 569.38 380.93 569.38 Z M 298.51 714.38 Q 334.92 714.38 362.54 698.19 Q 390.15 682 392.46 " +
        "656.69 L 204.62 656.69 Q 206.92 682 234.51 698.19 T 298.51 714.38 Z M 298.08 621.69 Z M 662.69 " +
        "337.31 Z",
    "sb_music_offtopic_color" to 
        "M 779.85 868.62 L 114.69 203.46 L 136.92 181.23 L 802.08 846.38 L 779.85 868.62 Z M 533.69 477.62 L " +
        "502.92 446.85 L 502.92 167.69 L 695.38 167.69 L 695.38 257.31 L 533.69 257.31 L 533.69 477.62 Z M " +
        "418.31 792.31 Q 369.15 792.31 336.04 758.81 Q 302.92 725.31 302.92 676.92 Q 302.92 628.54 336.04 " +
        "595.04 Q 369.15 561.54 418.31 561.54 Q 443.23 561.54 465.35 570.69 Q 487.46 579.85 502.92 597.69 L " +
        "502.92 546.46 L 533.69 577.23 L 533.69 676.92 Q 533.69 725.31 500.19 758.81 T 418.31 792.31 Z",
    "revanced_default_app_settings" to 
        "M 413.384 840 L 397.231 725.539 Q 375.154 718.539 348.769 703.846 Q 322.385 689.154 304.077 672.308 " +
        "L 198.384 720.154 L 131.538 601.538 L 225.692 531.769 Q 223.692 519.692 222.423 506.269 Q 221.154 " +
        "492.846 221.154 480.769 Q 221.154 469.462 222.423 456.038 Q 223.692 442.615 225.692 428.231 L " +
        "131.538 357.692 L 198.384 241.384 L 303.308 287.692 Q 323.923 270.846 348.769 256.538 Q 373.615 " +
        "242.231 396.461 235.461 L 413.384 120 L 546.616 120 L 562.769 235.231 Q 587.923 244.538 610.577 " +
        "257.192 Q 633.231 269.846 653.615 287.692 L 762.385 241.384 L 828.462 357.692 L 731.231 429.308 Q " +
        "734.769 443.154 735.654 455.808 Q 736.539 468.462 736.539 480 Q 736.539 490.769 735.269 503.308 Q " +
        "734 515.846 731.231 531.231 L 827.693 601.538 L 760.846 720.154 L 653.615 671.539 Q 632.231 689.923 " +
        "609.423 703.962 Q 586.616 718 562.769 724.769 L 546.616 840 L 413.384 840 Z M 438.308 809.231 L " +
        "520.923 809.231 L 535.692 698 Q 566.385 690 592.039 675.308 Q 617.692 660.615 644 635.846 L 746.923 " +
        "680.308 L 786.923 610.615 L 696 543.154 Q 700 524.615 702.115 509.654 Q 704.231 494.692 704.231 480 " +
        "Q 704.231 463.769 702.231 449.577 Q 700.231 435.385 696 418.385 L 788.462 349.385 L 748.462 279.692 " +
        "L 643.231 324.154 Q 624.077 302.769 593.539 284.115 Q 563 265.461 534.923 262 L 521.692 150.769 L " +
        "438.308 150.769 L 425.846 261.231 Q 393.385 267.461 366.961 282.538 Q 340.538 297.615 315.231 " +
        "323.385 L 211.538 279.692 L 171.538 349.385 L 262.461 416.077 Q 257.692 430.769 255.577 446.885 Q " +
        "253.461 463 253.461 480.769 Q 253.461 497 255.577 512.346 Q 257.692 527.692 261.692 543.154 L " +
        "171.538 610.615 L 211.538 680.308 L 314.461 636.615 Q 338.461 661.385 365.269 676.077 Q 392.077 " +
        "690.769 425.077 698.769 L 438.308 809.231 Z M 477.692 575.385 Q 517.846 575.385 545.462 547.769 Q " +
        "573.077 520.154 573.077 480 Q 573.077 439.846 545.462 412.231 Q 517.846 384.615 477.692 384.615 Q " +
        "438.308 384.615 410.308 412.231 Q 382.307 439.846 382.307 480 Q 382.307 520.154 410.308 547.769 Q " +
        "438.308 575.385 477.692 575.385 Z M 480 480 Z",
    "morphe_proxy_screen" to 
        "M 701.463 587.69 C 693.203 587.69 686.496 585.023 681.343 579.69 C 676.19 574.357 673.613 567.743 " +
        "673.613 559.85 L 673.613 400.15 C 673.613 392.257 676.19 385.643 681.343 380.31 C 686.496 374.977 " +
        "693.203 372.31 701.463 372.31 L 776.773 372.31 C 784.666 372.31 791.28 374.977 796.613 380.31 C " +
        "801.946 385.643 804.613 392.267 804.613 400.18 L 804.613 408.92 C 804.613 413.187 803.21 416.717 " +
        "800.403 419.51 C 797.59 422.297 794.036 423.69 789.743 423.69 C 785.443 423.69 781.923 422.297 " +
        "779.183 419.51 C 776.443 416.717 775.073 413.187 775.073 408.92 L 775.073 401.85 L 703.153 401.85 L " +
        "703.153 558.15 L 775.073 558.15 L 775.073 552.54 C 775.073 547.62 776.48 543.8 779.293 541.08 C " +
        "782.1 538.36 785.653 537 789.953 537 C 794.253 537 797.77 538.36 800.503 541.08 C 803.243 543.8 " +
        "804.613 547.537 804.613 552.29 L 804.613 559.85 C 804.613 567.743 801.946 574.357 796.613 579.69 C " +
        "791.28 585.023 784.666 587.69 776.773 587.69 L 701.463 587.69 Z M 198.467 556.92 C 195.387 556.92 " +
        "192.567 555.64 190.007 553.08 C 187.44 550.513 186.157 547.693 186.157 544.62 L 186.157 412.46 C " +
        "186.157 409.387 187.44 406.567 190.007 404 C 192.567 401.44 195.387 400.16 198.467 400.16 L 287.697 " +
        "400.16 C 290.77 400.16 293.59 401.44 296.157 404 C 298.724 406.567 300.007 409.387 300.007 412.46 L " +
        "300.007 544.62 C 300.007 547.693 298.724 550.513 296.157 553.08 C 293.59 555.64 290.77 556.92 " +
        "287.697 556.92 L 198.467 556.92 Z M 228.077 587.69 L 228.077 634.62 C 228.077 638.92 229.5 642.493 " +
        "232.347 645.34 C 235.187 648.193 238.75 649.62 243.037 649.62 C 247.324 649.62 251.03 648.193 " +
        "254.157 645.34 C 257.284 642.493 258.847 638.92 258.847 634.62 L 258.847 587.69 L 290.617 587.69 C " +
        "301.637 587.69 311.084 583.777 318.957 575.95 C 326.83 568.117 330.767 558.723 330.767 547.77 L " +
        "330.767 409.54 C 330.767 398.52 326.83 389.073 318.957 381.2 C 311.084 373.327 301.637 369.39 " +
        "290.617 369.39 L 198.467 369.39 C 187.594 369.39 177.694 373.327 168.767 381.2 C 159.847 389.073 " +
        "155.387 398.52 155.387 409.54 L 155.387 547.77 C 155.387 558.723 159.847 568.117 168.767 575.95 C " +
        "177.694 583.777 187.594 587.69 198.467 587.69 L 228.077 587.69 Z M 603.383 587.69 C 607.803 587.69 " +
        "611.436 586.217 614.283 583.27 C 617.13 580.323 618.553 576.67 618.553 572.31 L 618.553 384.77 C " +
        "618.553 380.41 617.056 376.757 614.063 373.81 C 611.076 370.863 607.373 369.39 602.953 369.39 C " +
        "598.533 369.39 594.9 370.863 592.053 373.81 C 589.206 376.757 587.783 380.41 587.783 384.77 L " +
        "587.783 572.31 C 587.783 576.67 589.276 580.323 592.263 583.27 C 595.256 586.217 598.963 587.69 " +
        "603.383 587.69 Z M 422.849 587.69 C 412.898 587.474 403.322 583.483 396.251 576.726 C 389.491 " +
        "569.651 385.598 560.108 385.386 550.164 L 385.391 383.745 C 385.619 380.204 387.416 376.098 389.659 " +
        "373.551 L 389.726 373.476 L 389.764 373.442 L 389.807 373.403 C 392.36 371.18 396.379 369.39 " +
        "400.022 369.39 C 403.719 369.39 407.925 371.442 410.4 373.67 L 410.485 373.747 L 410.525 373.794 L " +
        "410.558 373.833 C 412.726 376.416 414.251 380.469 414.448 383.936 L 414.445 550.314 C 414.278 " +
        "552.931 414.659 554.287 416.053 555.678 L 416.085 555.646 L 416.166 555.728 L 416.232 555.661 L " +
        "416.841 556.398 L 417.501 557.006 L 417.441 557.069 C 418.83 558.472 420.242 558.785 422.922 " +
        "558.628 L 497.335 558.631 C 500.001 558.8 501.355 558.41 502.769 556.954 L 502.705 556.883 L " +
        "503.363 556.288 L 503.964 555.57 L 504.028 555.635 L 504.358 555.309 C 505.529 554.017 505.788 " +
        "552.68 505.65 550.154 L 505.655 383.746 C 505.882 380.205 507.682 376.094 509.929 373.545 L 510.026 " +
        "373.447 L 510.072 373.405 C 512.617 371.198 516.639 369.39 520.288 369.39 C 523.981 369.39 528.187 " +
        "371.438 530.663 373.67 L 530.753 373.75 L 530.797 373.803 L 530.82 373.831 C 532.992 376.417 " +
        "534.516 380.468 534.711 383.936 L 534.711 550.227 C 534.495 560.178 530.505 569.753 523.747 576.825 " +
        "C 516.67 583.587 507.131 587.478 497.184 587.69 L 422.849 587.69 Z",
    "morphe_proxy_enabled" to 
        "M 293.85 286.08 Q 279.08 286.08 268.81 296.42 T 258.54 321.53 Q 258.54 336.31 268.88 346.58 Q " +
        "279.22 356.85 294 356.85 Q 308.77 356.85 319.04 346.5 Q 329.31 336.16 329.31 321.39 T 318.97 296.35 " +
        "Q 308.62 286.08 293.85 286.08 Z M 293.85 643.15 Q 279.08 643.15 268.81 653.5 Q 258.54 663.84 258.54 " +
        "678.61 T 268.88 703.65 Q 279.22 713.92 294 713.92 Q 308.77 713.92 319.04 703.58 T 329.31 678.47 Q " +
        "329.31 663.69 318.97 653.42 Q 308.62 643.15 293.85 643.15 Z M 187.85 184.85 L 772.06 184.85 Q 784 " +
        "184.85 792 192.79 Q 800 200.74 800 213.81 L 800 421.92 Q 800 438.58 792 448.44 Q 784 458.31 772.06 " +
        "458.31 L 187.85 458.31 Q 176 458.31 168 448.44 Q 160 438.58 160 421.92 L 160 213.81 Q 160 200.74 " +
        "168 192.79 Q 176 184.85 187.85 184.85 Z M 190.77 215.62 L 190.77 427.54 L 769.23 427.54 L 769.23 " +
        "215.62 L 190.77 215.62 Z M 187.85 541.69 L 767.92 541.69 Q 781.38 541.69 790.69 552.2 Q 800 562.71 " +
        "800 575.8 L 800 778.23 Q 800 795.92 790.69 805.65 Q 781.38 815.39 767.92 815.39 L 192.08 815.39 Q " +
        "177.62 815.39 168.81 805.65 Q 160 795.92 160 778.23 L 160 575.8 Q 160 562.71 167.19 552.2 Q 174.38 " +
        "541.69 187.85 541.69 Z M 190.77 572.46 L 190.77 784.62 L 769.23 784.62 L 769.23 572.46 L 190.77 " +
        "572.46 Z M 190.77 215.62 L 190.77 427.54 L 190.77 215.62 Z M 190.77 572.46 L 190.77 784.62 L 190.77 " +
        "572.46 Z",
    "morphe_proxy_https" to 
        "M 480 480.77 Z M 480 838.23 Q 359.23 801.69 279.62 690.35 Q 200 579 200 440.85 L 200 227.46 L 480 " +
        "122.85 L 760 227.46 L 760 440.85 Q 760 446.54 759.88 451.85 Q 759.77 457.15 759.31 462.85 Q 753.54 " +
        "462.85 748.85 462.35 Q 744.15 461.85 739.23 461.85 Q 736.49 461.85 733.38 462.58 Q 730.28 463.31 " +
        "727.54 463.77 Q 728.77 457.46 729 452 Q 729.23 446.54 729.23 440.85 L 729.23 248.69 L 480 155.31 L " +
        "230.77 248.69 L 230.77 440.85 Q 230.77 566.46 300.96 668.5 T 480 805.46 Q 495.21 800.99 510.45 " +
        "793.57 Q 525.69 786.15 539.46 776.85 L 539.46 812.92 Q 525.89 821.03 510.59 827.41 Q 495.28 833.8 " +
        "480 838.23 Z M 655 840 Q 640.77 840 628.42 827.27 Q 616.08 814.54 616.08 801.08 L 616.08 693.69 Q " +
        "616.08 679.46 628.42 667.5 Q 640.77 655.54 655 655.54 L 657.31 655.54 L 657.31 615.54 Q 657.31 " +
        "584.92 677.73 563.38 Q 698.15 541.85 728.54 541.85 Q 758.92 541.85 779.23 563.38 Q 799.54 584.92 " +
        "799.54 615.54 L 799.54 655.54 L 802.08 655.54 Q 815.62 655.54 827.81 667.5 Q 840 679.46 840 693.69 " +
        "L 840 801.08 Q 840 814.54 827.81 827.27 T 802.08 840 L 655 840 Z M 688.08 655.54 L 769.77 655.54 L " +
        "769.77 615.54 Q 769.77 597.08 757.88 584.85 Q 746 572.62 728.54 572.62 Q 710.85 572.62 699.46 " +
        "584.85 Q 688.08 597.08 688.08 615.54 L 688.08 655.54 Z",
    "morphe_proxy_auth_enabled" to 
        "M 255.38 840 Q 232.94 840 216.47 823.53 Q 200 807.06 200 784.62 L 200 418.31 Q 200 395.27 216.47 " +
        "379.1 Q 232.94 362.92 255.38 362.92 L 324.62 362.92 L 324.62 275.38 Q 324.62 210.45 369.89 165.23 Q " +
        "415.16 120 480.16 120 Q 545.15 120 590.27 165.23 Q 635.38 210.45 635.38 275.38 L 635.38 362.92 L " +
        "704.62 362.92 Q 727.06 362.92 743.53 379.1 Q 760 395.27 760 418.31 L 760 784.62 Q 760 807.06 743.53 " +
        "823.53 Q 727.06 840 704.62 840 L 255.38 840 Z M 255.38 809.23 L 704.62 809.23 Q 715.38 809.23 " +
        "722.31 802.31 Q 729.23 795.38 729.23 784.62 L 729.23 418.31 Q 729.23 407.54 722.31 400.62 Q 715.38 " +
        "393.69 704.62 393.69 L 255.38 393.69 Q 244.62 393.69 237.69 400.62 Q 230.77 407.54 230.77 418.31 L " +
        "230.77 784.62 Q 230.77 795.38 237.69 802.31 Q 244.62 809.23 255.38 809.23 Z M 480.17 660 Q 504.31 " +
        "660 521.42 642.97 Q 538.54 625.94 538.54 601.92 Q 538.54 578.85 521.26 560.88 Q 503.97 542.92 " +
        "479.83 542.92 T 438.58 560.88 Q 421.46 578.85 421.46 602.42 Q 421.46 626 438.74 643 Q 456.03 660 " +
        "480.17 660 Z M 355.38 362.92 L 604.62 362.92 L 604.62 275.38 Q 604.62 223.46 568.32 187.12 Q 532.02 " +
        "150.77 480.16 150.77 Q 428.31 150.77 391.85 187.12 Q 355.38 223.46 355.38 275.38 L 355.38 362.92 Z " +
        "M 230.77 809.23 L 230.77 393.69 L 230.77 809.23 Z",
    "morphe_proxy_allow_direct_fallback" to 
        "M 464.62 840 L 464.62 691.54 Q 464.62 641.23 449.38 607.54 Q 434.15 573.85 401.15 543.92 L 423.38 " +
        "521.69 Q 437.15 534.23 453.58 555.92 Q 470 577.62 480 599.77 Q 492.38 571.46 512.73 547.08 Q 533.08 " +
        "522.69 554.23 505.08 Q 613.77 455.77 640.42 380.81 Q 667.08 305.85 662.62 179.38 L 567.23 274.77 L " +
        "546 253.54 L 678.77 120 L 812.31 253.54 L 790.31 274.77 L 693.38 177.85 Q 698.38 304.62 671.58 " +
        "384.42 Q 644.77 464.23 575.77 528 Q 535.62 564.92 515.5 597.92 Q 495.38 630.92 495.38 691.54 L " +
        "495.38 840 L 464.62 840 Z M 274.92 323.23 Q 270.15 303.69 267.65 262.65 Q 265.15 221.62 265.62 " +
        "178.85 L 169.69 274.77 L 147.69 253.54 L 281.23 120 L 414 253.54 L 392.77 274.77 L 297.38 179.38 Q " +
        "295.38 220.46 297.54 257.04 Q 299.69 293.62 304.46 316.92 L 274.92 323.23 Z M 348.15 490.38 Q " +
        "333.46 472.38 317.19 445.19 Q 300.92 418 293.77 396.08 L 324.31 388.77 Q 330.23 406.85 342.92 " +
        "429.85 Q 355.62 452.85 370.15 468.38 L 348.15 490.38 Z",

    // Material Symbols Outlined, weight 200, 48px; Google, Apache License 2.0.
    // https://github.com/google/material-design-icons/tree/master/symbols/web
    // Paths use the Music template; the source viewBox is translated from y=-960 to y=0.
    // Material Symbols: screen_lock_portrait.
    "revanced_force_portrait_orientation" to 
        "M 403.08 626.15 q -14.72 0 -24.29 -9.56 -9.56 -9.56 -9.56 -24.28 v -113.85 q 0 -14.72 9.56 -24.28 " +
        "9.57 -9.56 24.29 -9.56 H 410 v -40 q 0 -29.93 20.42 -50.35 20.43 -20.42 50.35 -20.42 t 50.35 20.42 " +
        "q 20.42 20.42 20.42 50.35 v 40 h 6.92 q 13.95 0 23.13 9.56 t 9.18 24.28 v 114.08 q 0 13.98 -9.59 " +
        "23.79 -9.6 9.82 -24.26 9.82 H 403.08 Z m 33.07 -181.53 h 89.23 v -40 q 0 -18.47 -13.07 -30.81 " +
        "-13.08 -12.35 -31.54 -12.35 t -31.54 12.41 q -13.08 12.4 -13.08 30.75 v 40 Z M 295.38 880 q -23.05 " +
        "0 -39.22 -16.16 Q 240 847.67 240 824.62 v -689.24 q 0 -23.05 16.16 -39.22 Q 272.33 80 295.38 80 h " +
        "369.24 q 23.05 0 39.22 16.16 Q 720 112.33 720 135.38 v 689.24 q 0 23.05 -16.16 39.22 Q 687.67 880 " +
        "664.62 880 H 295.38 Z m -24.61 -86.15 v 30.77 q 0 9.23 7.69 16.92 7.69 7.69 16.92 7.69 h 369.24 q " +
        "9.23 0 16.92 -7.69 7.69 -7.69 7.69 -16.92 v -30.77 H 270.77 Z m 0 -30.77 h 418.46 v -566.16 H " +
        "270.77 v 566.16 Z m 0 -596.93 h 418.46 v -30.77 q 0 -9.23 -7.69 -16.92 -7.69 -7.69 -16.92 -7.69 H " +
        "295.38 q -9.23 0 -16.92 7.69 -7.69 7.69 -7.69 16.92 v 30.77 Z m 0 0 V 110.77 v 55.38 Z m 0 627.7 V " +
        "849.23 v -55.38 Z",
    // Material Symbols: podcasts.
    "revanced_hide_podcast_episode_download_button" to 
        "M 464.62 840 v -323.69 q -12 -5.16 -18.31 -14.97 -6.31 -9.82 -6.31 -21.43 0 -15.99 11.96 -27.95 Q " +
        "463.92 440 480 440 t 28.04 11.96 Q 520 463.92 520 479.82 q 0 11.53 -6.31 21.05 -6.31 9.51 -18.31 " +
        "15.44 V 840 h -30.76 Z m -232.16 -98.46 q -52.38 -49.62 -82.42 -116.73 Q 120 557.7 120 480.23 q 0 " +
        "-74.77 28.34 -140.51 28.34 -65.73 76.92 -114.36 48.58 -48.63 114.26 -76.99 Q 405.19 120 479.87 120 " +
        "q 74.67 0 140.41 28.36 65.73 28.36 114.36 76.97 48.63 48.62 76.99 114.34 Q 840 405.39 840 480.11 q " +
        "0 77.43 -30.04 144.24 -30.04 66.8 -82.42 117.19 l -21.46 -22.23 q 47.69 -45.32 75.42 -106.41 27.73 " +
        "-61.08 27.73 -132.9 0 -137.49 -95.85 -233.36 t -233.31 -95.87 q -137.45 0 -233.38 95.87 -95.92 " +
        "95.88 -95.92 233.37 0 71.68 27.73 133.14 27.73 61.47 76.19 106.16 l -22.23 22.23 Z m 113 -113 q " +
        "-30.38 -27.62 -47.92 -65.83 Q 280 524.51 280 480 q 0 -83.33 58.28 -141.67 Q 396.56 280 479.82 280 q " +
        "83.26 0 141.72 58.42 Q 680 396.84 680 480.3 q 0 44.24 -17.54 82.05 -17.54 37.8 -47.92 66.19 l " +
        "-22.23 -22.23 q 26.57 -23.75 41.75 -56.07 15.17 -32.32 15.17 -70.24 0 -70.56 -49.3 -119.89 -49.3 " +
        "-49.34 -119.81 -49.34 -70.5 0 -119.93 49.36 -49.42 49.37 -49.42 119.96 0 38.6 15.17 70.65 15.18 " +
        "32.04 41.75 55.57 l -22.23 22.23 Z",
    // Material Symbols: library_music.
    "revanced_hide_playlist_card_shelf" to 
        "M 481.38 600.08 q 33.31 0 56.54 -22.88 23.23 -22.87 23.23 -55.89 V 277 h 106.77 v -52.31 H 530.38 v " +
        "240.08 q -9.46 -9.77 -22.08 -15.54 -12.63 -5.77 -26.92 -5.77 -32.21 0 -54.53 22.37 -22.31 22.36 " +
        "-22.31 55.84 0 31.95 22.31 55.18 22.32 23.23 54.53 23.23 Z m -184.46 98.38 q -23.05 0 -39.22 -16.16 " +
        "-16.16 -16.17 -16.16 -39.22 v -467.7 q 0 -23.05 16.16 -39.22 Q 273.87 120 296.92 120 h 467.7 q " +
        "23.05 0 39.22 16.16 Q 820 152.33 820 175.38 v 467.7 q 0 23.05 -16.16 39.22 -16.17 16.16 -39.22 " +
        "16.16 h -467.7 Z m 0 -30.77 h 467.7 q 9.23 0 16.92 -7.69 7.69 -7.69 7.69 -16.92 v -467.7 q 0 -9.23 " +
        "-7.69 -16.92 -7.69 -7.69 -16.92 -7.69 h -467.7 q -9.23 0 -16.92 7.69 -7.69 7.69 -7.69 16.92 v 467.7 " +
        "q 0 9.23 7.69 16.92 7.69 7.69 16.92 7.69 Z M 195.38 800 q -23.05 0 -39.22 -16.16 Q 140 767.67 140 " +
        "744.62 v -498.47 h 30.77 v 498.47 q 0 9.23 7.69 16.92 7.69 7.69 16.92 7.69 h 498.47 V 800 H 195.38 " +
        "Z m 76.93 -649.23 v 516.92 -516.92 Z",
    // Material Symbols: shelves.
    "revanced_restore_old_style_library_shelf" to 
        "M 160 883.85 v -806.93 h 30.77 v 83.85 h 578.46 v -83.85 H 800 v 806.93 h -30.77 V 800 H 190.77 v " +
        "83.85 H 160 Z m 30.77 -439 h 118.46 v -150.77 h 181.54 v 150.77 h 278.46 v -253.31 H 190.77 v " +
        "253.31 Z m 0 324.38 h 278.46 v -150.77 h 181.54 v 150.77 h 118.46 v -293.61 H 190.77 v 293.61 Z M " +
        "340 444.85 h 120 v -120 H 340 v 120 Z m 160 324.38 h 120 v -120 H 500 v 120 Z M 340 444.85 h 120 " +
        "-120 Z m 160 324.38 h 120 -120 Z",
    // Material Symbols: history.
    "revanced_spoof_app_version_for_lyrics" to 
        "M 477 800 q -126.69 0 -218 -85.88 -91.31 -85.89 -99 -212.81 h 30.77 Q 200 614 281.38 691.62 q 81.39 " +
        "77.61 195.62 77.61 121.62 0 206.15 -85.15 84.54 -85.16 84.54 -206.77 0 -120.16 -84.77 -203.35 T 477 " +
        "190.77 q -61.08 0 -115.96 25.61 -54.89 25.62 -97.35 69.7 h 96.54 v 30.77 H 208.92 V 165 h 30.77 v " +
        "101.38 q 46.62 -49.46 108.12 -77.92 Q 409.31 160 477 160 q 66.54 0 124.85 24.92 58.3 24.93 102.03 " +
        "68.43 43.74 43.5 69.16 101.57 25.42 58.08 25.42 123.85 0 66.54 -25.42 125.23 t -69.16 101.92 q " +
        "-43.73 43.23 -102.03 68.66 Q 543.54 800 477 800 Z m 135.69 -168.54 L 465.62 485.62 v -207.08 h " +
        "30.76 v 194.38 l 138.54 136.31 -22.23 22.23 Z",
    "revanced_spoof_app_version_for_lyrics_target" to "revanced_spoof_app_version_for_lyrics",
    // Material Symbols: filter_list.
    "revanced_hide_account_menu_filter_strings" to 
        "M 422.31 680 v -30.77 h 114.61 V 680 H 422.31 Z m -150 -184.62 v -30.76 h 414.61 v 30.76 H 272.31 Z " +
        "M 160 310.77 V 280 h 640 v 30.77 H 160 Z",
    // Material Symbols: hide_source.
    "revanced_hide_account_menu_empty_component" to 
        "m 803.77 847.46 -91.92 -91.15 q -46.93 39.07 -105.77 61.38 Q 547.23 840 480 840 q -75.16 0 -140.86 " +
        "-27.73 -65.7 -27.74 -114.69 -76.72 -48.98 -48.99 -76.72 -114.69 Q 120 555.16 120 480 q 0 -67.23 " +
        "22.31 -126.08 22.31 -58.84 61.38 -105.77 l -91.15 -91.92 22.23 -21.46 690.46 690.46 -21.46 22.23 Z " +
        "M 480 809.23 q 60.38 0 114 -19.73 t 96.38 -55.42 L 225.92 269.62 Q 190.23 312.38 170.5 366 q -19.73 " +
        "53.62 -19.73 114 0 138.08 95.58 233.65 95.57 95.58 233.65 95.58 Z m 300.15 -128.92 -22.23 -22.23 q " +
        "24.16 -38.16 37.73 -83.31 13.58 -45.15 13.58 -94.77 0 -138.08 -95.58 -233.65 -95.57 -95.58 -233.65 " +
        "-95.58 -49.62 0 -94.77 13.58 -45.15 13.57 -83.31 37.73 l -22.23 -22.23 q 42.87 -28.47 93.36 -44.16 " +
        "Q 423.54 120 480 120 q 74.93 0 140.63 27.85 65.7 27.85 114.69 76.83 48.98 48.99 76.83 114.69 Q 840 " +
        "405.07 840 480 q 0 56.46 -15.69 106.95 t -44.16 93.36 Z M 529.92 430.08 Z m -72.15 72.15 Z",
    // Material Symbols: contract.
    "revanced_hide_terms_container" to 
        "M 233.46 840 q -30.67 0 -52.07 -21.39 Q 160 797.21 160 766.54 v -117.31 h 120 V 120 h 520 v 646.54 " +
        "q 0 30.67 -21.39 52.07 -21.4 21.39 -51.3 21.39 H 233.46 Z m 493.76 -30.77 q 17.78 0 29.9 -12.27 " +
        "12.11 -12.28 12.11 -30.42 v -615.77 H 310.77 v 498.46 h 373.85 v 117.69 q 0 17.98 12.24 30.15 12.25 " +
        "12.16 30.36 12.16 Z M 375.38 316.92 v -30.77 h 329.24 v 30.77 H 375.38 Z m 0 110.77 v -30.77 h " +
        "329.24 v 30.77 H 375.38 Z m -143.3 381.54 h 421.77 V 680 H 190.77 v 86.54 q 0 18.14 12.23 30.42 " +
        "12.22 12.27 29.08 12.27 Z m 0 0 h -41.31 463.08 -421.77 Z",
    // Material Symbols: switch_video.
    "revanced_hide_action_button_song_video" to 
        "m 308.08 588.92 20.77 -21.54 -74.23 -73.46 h 329.23 l -74.23 73.46 21.53 21.54 109.62 -110.38 " +
        "-109.62 -109.62 -21.53 20.77 74.23 73.46 H 254.62 l 74.23 -73.46 -20.77 -20.77 -110.39 109.62 " +
        "110.39 110.38 Z M 194.62 760 q -23.06 0 -39.23 -16.16 -16.16 -16.17 -16.16 -39.22 v -449.24 q 0 " +
        "-23.05 16.16 -39.22 Q 171.56 200 194.62 200 h 449.23 q 23.05 0 39.22 16.16 16.16 16.17 16.16 39.22 " +
        "v 201.93 l 121.54 -121.54 v 287.69 L 699.23 501.92 v 202.7 q 0 23.05 -16.16 39.22 Q 666.9 760 " +
        "643.85 760 H 194.62 Z m 0 -30.77 h 449.23 q 10.77 0 17.69 -6.92 6.92 -6.93 6.92 -17.69 v -449.24 q " +
        "0 -10.76 -6.92 -17.69 -6.92 -6.92 -17.69 -6.92 H 194.62 q -10.77 0 -17.7 6.92 -6.92 6.93 -6.92 " +
        "17.69 v 449.24 q 0 10.76 6.92 17.69 6.93 6.92 17.7 6.92 Z m -24.62 0 V 230.77 729.23 Z",
    // Material Symbols: block.
    "revanced_hide_action_button_disabled" to 
        "M 480.13 840 q -74.67 0 -140.41 -28.34 -65.73 -28.34 -114.36 -76.92 -48.63 -48.58 -76.99 -114.26 Q " +
        "120 554.81 120 480.13 q 0 -74.67 28.34 -140.41 28.34 -65.73 76.92 -114.36 48.58 -48.63 114.26 " +
        "-76.99 Q 405.19 120 479.87 120 q 74.67 0 140.41 28.34 65.73 28.34 114.36 76.92 48.63 48.58 76.99 " +
        "114.26 Q 840 405.19 840 479.87 q 0 74.67 -28.34 140.41 -28.34 65.73 -76.92 114.36 -48.58 48.63 " +
        "-114.26 76.99 Q 554.81 840 480.13 840 Z m -.13 -30.77 q 62.52 0 119.41 -22.04 56.9 -22.04 102.67 " +
        "-64.11 L 236.92 257.92 q -41.07 46.77 -63.61 103.34 T 150.77 480 q 0 137.76 95.73 233.5 95.74 95.73 " +
        "233.5 95.73 Z m 242.85 -107.15 q 40.84 -45.77 63.61 -102.67 22.77 -56.89 22.77 -119.41 0 -137.76 " +
        "-95.73 -233.5 -95.74 -95.73 -233.5 -95.73 -62.44 0 -119.64 22.15 -57.21 22.16 -102.44 64.23 l " +
        "464.93 464.93 Z",
    // Material Symbols: thumb_up.
    "revanced_replace_action_button_like" to 
        "M 696.77 800 H 293.54 v -436.62 l 249.54 -251.07 12.76 8.81 q 5.31 4.88 8.31 11.96 3 7.07 3 14.69 v " +
        "4.61 l -41.92 211 h 297.46 q 21.39 0 38.39 17 t 17 38.39 v 50.36 q 0 5.56 -.04 11.91 -.04 6.34 " +
        "-2.27 11.81 l -111.39 262.3 q -8.38 19.07 -28.19 31.96 Q 716.38 800 696.77 800 Z m -372.46 -30.77 h " +
        "378.54 q 7.69 0 16.92 -4.61 9.23 -4.62 13.85 -15.39 l 113.69 -269 v -61.46 q 0 -10 -7.31 -17.31 " +
        "-7.31 -7.31 -17.31 -7.31 H 488.92 l 45.31 -231.3 -209.92 214 v 392.38 Z m 0 -392.38 v 392.38 " +
        "-392.38 Z m -30.77 -13.47 v 30.77 h -143 v 375.08 h 143 V 800 H 119.77 v -436.62 h 173.77 Z",
    // Material Symbols: photo_size_select_small.
    "revanced_replace_action_button_like_type" to 
        "M 500 800 H 215.38 q -22.25 0 -38.81 -16.57 Q 160 766.87 160 744.62 V 460 h 340 v 340 Z m -298.54 " +
        "-83.15 h 279.77 l -90.15 -122.62 -67.77 87.23 -49.85 -63.31 -72 98.7 Z M 200 200 h -40 q 0 -15.9 " +
        "12.05 -27.95 Q 184.1 160 200 160 v 40 Z m 110.38 0 v -40 h 40 v 40 h -40 Z M 460 200 v -40 h 40 v " +
        "40 h -40 Z m 150.38 0 v -40 h 40 v 40 h -40 Z m 0 600 v -40 h 40 v 40 h -40 Z M 760 200 v -40 q " +
        "15.9 0 27.95 12.05 Q 800 184.1 800 200 h -40 Z M 160 349.62 v -40 h 40 v 40 h -40 Z M 760 760 h 40 " +
        "q 0 15.9 -12.05 27.95 Q 775.9 800 760 800 v -40 Z m 0 -110.38 v -40 h 40 v 40 h -40 Z M 760 500 v " +
        "-40 h 40 v 40 h -40 Z m 0 -150.38 v -40 h 40 v 40 h -40 Z",
    // Material Symbols: music_off.
    "revanced_hide_music_ads" to 
        "M 779.85 868.62 114.69 203.46 l 22.23 -22.23 665.16 665.15 -22.23 22.24 Z m -246.16 -391 -30.77 " +
        "-30.77 v -279.16 h 192.46 v 89.62 H 533.69 v 220.31 Z M 418.31 792.31 q -49.16 0 -82.27 -33.5 " +
        "-33.12 -33.5 -33.12 -81.89 0 -48.38 33.12 -81.88 33.11 -33.5 82.27 -33.5 24.92 0 47.04 9.15 22.11 " +
        "9.16 37.57 27 v -51.23 l 30.77 30.77 v 99.69 q 0 48.39 -33.5 81.89 t -81.88 33.5 Z",
    // Material Symbols: workspace_premium.
    "revanced_hide_premium_promotion" to 
        "m 395.77 531.08 32.15 -103.77 -83.46 -59.85 h 102.71 L 480 260 l 31.83 107.46 h 103.71 l -82.69 " +
        "59.85 L 564 531.08 480 467 l -84.23 64.08 Z M 281.69 858.46 v -261.69 q -41.15 -39.31 -61.42 -90.69 " +
        "Q 200 454.69 200 400 q 0 -117.54 81.23 -198.77 T 480 120 q 117.54 0 198.77 81.23 T 760 400 q 0 " +
        "54.69 -20.27 106.08 -20.27 51.38 -61.42 90.69 v 261.69 L 480 798.67 l -198.31 59.79 Z m 198.22 " +
        "-209.23 q 104.47 0 176.9 -72.33 72.42 -72.33 72.42 -176.81 0 -104.47 -72.33 -176.9 -72.33 -72.42 " +
        "-176.81 -72.42 -104.47 0 -176.9 72.33 -72.42 72.33 -72.42 176.81 0 104.47 72.33 176.9 72.33 72.42 " +
        "176.81 72.42 Z M 312.46 817.54 480 766.38 l 167.54 51.16 v -194.85 q -36.16 29 -79.46 43.16 Q " +
        "524.77 680 480 680 q -44.77 0 -88.08 -14.15 -43.3 -14.16 -79.46 -43.16 v 194.85 Z M 480 720 Z",
    // Material Symbols: event_repeat.
    "revanced_hide_premium_renewal" to 
        "M 215.38 840 q -23.05 0 -39.22 -16.16 Q 160 807.67 160 784.62 v -538.47 q 0 -23.05 16.16 -39.22 " +
        "16.17 -16.16 39.22 -16.16 h 82.7 v -80 h 35.77 v 80 h 295.38 v -80 h 33.46 v 80 h 81.93 q 23.05 0 " +
        "39.22 16.16 Q 800 223.1 800 246.15 v 255.39 h -30.77 V 420 H 190.77 v 364.62 q 0 9.23 7.69 16.92 " +
        "7.69 7.69 16.92 7.69 h 287.08 V 840 H 215.38 Z M 760 947.69 q -63.77 0 -113.27 -38.57 -49.5 -38.58 " +
        "-66.58 -96.81 h 37.39 q 16.08 44.77 54.11 72.38 Q 709.69 912.31 760 912.31 q 63.38 0 107.85 -44.46 " +
        "44.46 -44.47 44.46 -107.85 0 -63.38 -44.46 -107.85 -44.47 -44.46 -107.85 -44.46 -36.69 0 -70.15 " +
        "17.81 -33.47 17.81 -57.85 46.81 h 75.69 v 35.38 H 572.31 v -135.38 h 35.38 v 73.92 q 28.54 -32.92 " +
        "68.39 -53.42 39.84 -20.5 83.92 -20.5 77.62 0 132.65 55.04 55.04 55.03 55.04 132.65 T 892.65 892.65 " +
        "Q 837.62 947.69 760 947.69 Z M 190.77 389.23 h 578.46 v -143.08 q 0 -9.23 -7.69 -16.92 -7.69 -7.69 " +
        "-16.92 -7.69 H 215.38 q -9.23 0 -16.92 7.69 -7.69 7.69 -7.69 16.92 v 143.08 Z m 0 0 v -167.69 " +
        "167.69 Z",
    // Material Symbols: view_column.
    "revanced_hide_flyout_menu_3_column_component" to 
        "M 160 664.62 v -369.24 q 0 -22.25 16.27 -38.81 Q 192.54 240 215.38 240 h 529.24 q 22.25 0 38.81 " +
        "16.57 Q 800 273.13 800 295.38 v 369.24 q 0 22.25 -16.57 38.81 Q 766.87 720 744.62 720 H 215.38 q " +
        "-22.84 0 -39.11 -16.57 Q 160 686.87 160 664.62 Z m 55.38 24.61 h 147.7 v -418.46 h -147.7 q -9.23 0 " +
        "-16.92 7.69 -7.69 7.69 -7.69 16.92 v 369.24 q 0 9.23 7.69 16.92 7.69 7.69 16.92 7.69 Z m 178.47 0 h " +
        "172.3 v -418.46 h -172.3 v 418.46 Z m 203.07 0 h 147.7 q 9.23 0 16.92 -7.69 7.69 -7.69 7.69 -16.92 " +
        "v -369.24 q 0 -9.23 -7.69 -16.92 -7.69 -7.69 -16.92 -7.69 h -147.7 v 418.46 Z",
    // Material Symbols: lyrics.
    "morphe_music_lyrics_enabled" to 
        "M 173.85 649.23 V 150.77 649.23 Z m -30.77 133.85 v -607.7 q 0 -22.44 16.47 -38.91 Q 176.02 120 " +
        "198.46 120 h 409.23 q 22.44 0 38.92 16.47 16.47 16.47 16.47 38.91 v 29.77 q -8.54 4.39 -15.82 9.47 " +
        "-7.28 5.07 -14.95 11.61 v -50.85 q 0 -10.76 -6.93 -17.69 -6.92 -6.92 -17.69 -6.92 H 198.46 q -10.77 " +
        "0 -17.69 6.92 -6.92 6.93 -6.92 17.69 v 473.85 h 433.84 q 10.77 0 17.69 -6.92 6.93 -6.93 6.93 -17.69 " +
        "v -130.85 q 7.67 6.54 14.95 11.61 7.28 5.08 15.82 9.47 v 109.77 q 0 22.44 -16.47 38.91 Q 630.13 680 " +
        "607.69 680 H 246.15 L 143.08 783.08 Z m 140 -247.7 h 120 v -30.76 h -120 v 30.76 Z m 461.37 -80 q " +
        "-39.68 0 -67.45 -27.93 -27.77 -27.93 -27.77 -67.61 0 -39.69 27.94 -67.46 27.93 -27.76 67.62 -27.76 " +
        "19.06 0 33.48 6.07 14.42 6.08 30.96 19.54 V 60 h 115.39 v 30.77 H 840 V 360 q 0 39.62 -27.93 67.5 " +
        "-27.93 27.88 -67.62 27.88 Z m -461.37 -40 h 240 v -30.76 h -240 v 30.76 Z m 0 -120 h 240 v -30.76 h " +
        "-240 v 30.76 Z",
    // Material Symbols: queue_music.
    "morphe_music_lyrics_source" to 
        "M 632.9 760 q -38.67 0 -66.02 -26.95 -27.34 -26.94 -27.34 -65.44 0 -39.14 26.83 -66.45 26.84 -27.31 " +
        "65.17 -27.31 17.6 0 33.61 6.46 16 6.46 29.77 16.54 V 280 H 840 v 54.08 H 725.69 v 334.23 q 0 38.2 " +
        "-27.06 64.95 Q 671.56 760 632.9 760 Z M 160 590.77 V 560 h 275.23 v 30.77 H 160 Z m 0 -140 V 420 h " +
        "428.38 v 30.77 H 160 Z m 0 -140 V 280 h 428.38 v 30.77 H 160 Z",
    // Material Symbols: regular_expression.
    "morphe_music_lyrics_custom_regex" to 
        "M 230.08 737.92 q -51.7 -52.61 -81.27 -118.96 -29.58 -66.34 -29.58 -139.96 0 -73.85 28.96 -140.58 " +
        "28.96 -66.73 81.89 -118.34 l 23 21.23 q -49.54 47.23 -76.31 108.46 Q 150 411 150 478.23 150 546 " +
        "177.77 607 q 27.77 61 75.31 108.69 l -23 22.23 Z M 380 695.38 q -14.85 0 -25.12 -10.26 -10.26 " +
        "-10.27 -10.26 -25.12 0 -14.85 10.26 -25.12 10.27 -10.26 25.12 -10.26 14.85 0 25.12 10.26 10.26 " +
        "10.27 10.26 25.12 0 14.85 -10.26 25.12 -10.27 10.26 -25.12 10.26 Z m 163.62 -200 v -89.76 l -77 " +
        "45.38 -15.39 -26.62 77 -44.38 -77 -44.38 L 466.62 309 l 77 45.38 v -89.76 h 30.76 v 89.76 l 77 " +
        "-45.38 15.39 26.62 -77 44.38 77 44.38 L 651.38 451 l -77 -45.38 v 89.76 h -30.76 Z m 185.53 242.54 " +
        "-23 -22.23 q 48.54 -46.46 75.81 -107.96 27.27 -61.5 27.27 -129.5 0 -67.23 -27.65 -128.35 -27.66 " +
        "-61.11 -75.43 -108.57 l 23 -21.23 q 51.7 51.84 81.27 118.57 Q 840 405.38 840 479 q 0 73.85 -28.96 " +
        "140.96 -28.96 67.12 -81.89 117.96 Z",
    "morphe_music_lyrics_text_filter" to "revanced_hide_account_menu_filter_strings",
    // Material Symbols: manage_search.
    "morphe_music_lyrics_credit_line_regex" to 
        "M 120 718.46 v -30.77 h 382.31 v 30.77 H 120 Z m 0 -196.15 v -30.77 h 178.46 v 30.77 H 120 Z m 0 " +
        "-196.16 v -30.77 h 178.46 v 30.77 H 120 Z M 818 720 659.54 563.85 q -22.16 17.69 -48.31 27.3 -26.15 " +
        "9.62 -54.31 9.62 -67.35 0 -114.83 -46.58 -47.47 -46.57 -47.47 -113.81 0 -67.23 47.52 -113.8 Q " +
        "489.67 280 557.11 280 q 67.43 0 114.77 46.58 47.35 46.57 47.35 113.42 0 28.15 -9.61 54.31 -9.62 " +
        "26.15 -28.08 47.54 L 840 698 l -22 22 Z M 556.69 570 q 55.35 0 93.56 -37.69 t 38.21 -91.69 q 0 -54 " +
        "-37.97 -91.93 -37.98 -37.92 -93.33 -37.92 t -93.56 37.69 q -38.22 37.68 -38.22 91.69 0 54 37.98 " +
        "91.93 Q 501.34 570 556.69 570 Z",
    // Material Symbols: format_size.
    "morphe_music_lyrics_text_size" to 
        "M 597.69 760 v -519.23 H 396.15 V 200 H 840 v 40.77 H 638.46 V 760 h -40.77 Z m -354.61 0 v -323.08 " +
        "H 120 v -40.77 h 286.15 v 40.77 H 283.08 V 760 h -40 Z",
    // Material Symbols: format_ink_highlighter.
    "morphe_music_lyrics_word_sync" to 
        "M 80 960 v -61.77 h 800 V 960 H 80 Z m 478.69 -465.54 L 449.85 384.85 284 550.69 q -6.92 6.93 -6.92 " +
        "16.93 t 6.92 16.92 l 75.77 75 q 6.92 6.92 16.92 6.92 10 0 16.93 -6.92 l 165.07 -165.08 Z m -86.61 " +
        "-131.84 108.84 109.61 193.7 -193.69 q 6.92 -6.92 6.92 -17.69 0 -10.77 -6.92 -17.7 l -73.47 -73.46 q " +
        "-6.92 -6.92 -17.69 -6.92 -10.77 0 -17.69 6.92 L 472.08 362.62 Z m -33.23 -10.24 153.07 153.08 " +
        "-172.46 171.69 q -16.69 17.47 -43.27 17.47 -26.57 0 -43.27 -17.47 l -13.3 -12.53 -53 54.53 h -90.39 " +
        "l 98.46 -99.23 -7.84 -7.84 q -18.16 -18.16 -17.66 -44.35 t 18.66 -45.11 l 171 -170.24 Z m 0 0 " +
        "206.92 -206.92 q 16.23 -16.23 38.77 -16.23 22.54 0 38.77 16.23 l 74.31 74.31 q 16.23 16.23 16.11 " +
        "40.11 -.11 23.89 -16.35 40.12 L 591.92 505.46 438.85 352.38 Z",
    // Material Symbols: touch_app.
    "morphe_music_lyrics_tap_to_seek" to 
        "M 458.85 840 q -33.62 0 -64.08 -13.54 t -50 -39.61 L 155.46 536.23 l 11.77 -13 q 7.08 -8.08 17.39 " +
        "-10.04 10.3 -1.96 20.23 2.66 l 132.07 63 v -321.93 q 0 -6.54 4.49 -10.96 4.48 -4.42 11.11 -4.42 " +
        "6.63 0 10.9 4.42 4.27 4.42 4.27 10.96 v 369.62 L 202.92 548 372 769.85 q 15.46 20.61 38.55 30 23.09 " +
        "9.38 48.3 9.38 h 165 q 44.15 0 74.77 -30.23 30.61 -30.23 30.61 -74.38 v -146.16 q 0 -28.11 -19.02 " +
        "-47.13 -19.02 -19.02 -47.13 -19.02 H 478.46 v -30.77 H 663 q 40.41 0 68.71 28.27 Q 760 518.08 760 " +
        "558.46 v 146.1 q 0 56.9 -39.77 96.17 Q 680.45 840 623.85 840 h -165 Z M 226.08 329.62 q -9.54 " +
        "-15.68 -14.73 -34.4 -5.2 -18.72 -5.2 -38.54 0 -60.76 42.81 -103.33 42.8 -42.58 103.35 -42.58 t " +
        "103.35 42.81 q 42.8 42.82 42.8 103.52 0 19.75 -5.19 38.33 -5.2 18.58 -14.73 34.19 l -26.62 -15.39 q " +
        "7.77 -12.77 11.77 -27.25 4 -14.49 4 -30.53 0 -47.77 -33.7 -81.34 t -81.85 -33.57 q -48.14 0 -81.68 " +
        "33.65 -33.54 33.66 -33.54 81.74 0 15.76 4 30.15 4 14.38 11.77 27.15 l -26.61 15.39 Z m 240.38 " +
        "305.76 Z",
    // Material Symbols: light_mode.
    "morphe_music_lyrics_keep_screen_on" to 
        "M 480 609.23 q 53.38 0 91.31 -37.92 37.92 -37.93 37.92 -91.31 t -37.92 -91.31 q -37.93 -37.92 " +
        "-91.31 -37.92 t -91.31 37.92 q -37.92 37.93 -37.92 91.31 t 37.92 91.31 q 37.93 37.92 91.31 37.92 Z " +
        "m 0 30.77 q -66.85 0 -113.42 -46.58 Q 320 546.85 320 480 t 46.58 -113.42 Q 413.15 320 480 320 t " +
        "113.42 46.58 Q 640 413.15 640 480 t -46.58 113.42 Q 546.85 640 480 640 Z M 200 495.38 H 60 v -30.76 " +
        "h 140 v 30.76 Z m 700 0 H 760 v -30.76 h 140 v 30.76 Z M 464.62 200 v -140 h 30.76 v 140 h -30.76 Z " +
        "m 0 700 v -140 h 30.76 v 140 h -30.76 Z M 272.77 292.77 l -86.15 -83.92 21.46 -23.23 L 292.54 271 l " +
        "-19.77 21.77 Z m 479.38 481.38 -84.92 -85.38 21 -21.77 85.15 84.15 -21.23 23 Z M 667 271.77 l 84.15 " +
        "-85.15 23.23 21.23 -85.15 84.92 -22.23 -21 Z M 185.85 751.92 271 667 l 20.46 20.46 -83.38 86.69 " +
        "-22.23 -22.23 Z M 480 480 Z",
    "morphe_music_lyrics_hide_played" to "revanced_spoof_app_version_for_lyrics",
    // Material Symbols: update.
    "morphe_music_lyrics_hide_unplayed" to 
        "M 482.23 800 q -66.54 0 -124.85 -25.42 -58.3 -25.43 -102.03 -68.66 -43.73 -43.23 -69.16 -101.92 " +
        "-25.42 -58.69 -25.42 -125.23 0 -65.77 25.42 -123.85 25.43 -58.07 69.16 -101.57 43.73 -43.5 102.03 " +
        "-68.43 Q 415.69 160 482.23 160 q 67.69 0 129.19 28.46 t 108.12 77.92 V 165 h 30.77 v 151.85 H 599 v " +
        "-30.77 h 96.54 q -42.46 -44.08 -97.35 -69.7 -54.88 -25.61 -115.96 -25.61 -121.15 0 -205.92 83.19 " +
        "-84.77 83.19 -84.77 203.35 0 121.61 84.54 206.77 84.54 85.15 206.15 85.15 114.23 0 195.62 -77.61 " +
        "81.38 -77.62 90.61 -190.31 h 30.77 q -7.69 126.92 -99 212.81 -91.31 85.88 -218 85.88 Z m 130.46 " +
        "-168.54 L 465.62 485.62 v -207.08 h 30.76 v 194.38 l 138.54 136.31 -22.23 22.23 Z",
    // Material Symbols: info.
    "morphe_music_lyrics_hide_info" to 
        "M 466.08 660 h 30.77 v -220 h -30.77 v 220 Z m 13.9 -274 q 9.02 0 15.25 -5.93 t 6.23 -15.3 q 0 " +
        "-9.45 -6.21 -15.57 -6.21 -6.12 -15.23 -6.12 -9.79 0 -15.64 6.12 -5.84 6.12 -5.84 15.57 0 9.37 6.21 " +
        "15.3 6.21 5.93 15.23 5.93 Z m .42 454 q -75.18 0 -140.29 -28.34 -65.12 -28.34 -114.25 -77.42 -49.13 " +
        "-49.08 -77.49 -114.21 Q 120 554.89 120 479.63 q 0 -74.49 28.34 -140.07 28.34 -65.57 77.42 -114.2 " +
        "49.08 -48.63 114.21 -76.99 Q 405.11 120 480.37 120 q 74.49 0 140.07 28.34 65.57 28.34 114.2 76.92 " +
        "48.63 48.58 76.99 114.26 Q 840 405.19 840 479.6 q 0 75.18 -28.34 140.29 -28.34 65.12 -76.92 114.07 " +
        "-48.58 48.94 -114.26 77.49 Q 554.81 840 480.4 840 Z m .1 -30.77 q 136.88 0 232.81 -96.04 95.92 " +
        "-96.04 95.92 -233.69 0 -136.88 -95.73 -232.81 -95.74 -95.92 -233.5 -95.92 -137.15 0 -233.19 95.73 " +
        "-96.04 95.74 -96.04 233.5 0 137.15 96.04 233.19 96.04 96.04 233.69 96.04 Z M 480 480 Z",
    // Material Symbols: segment.
    "morphe_music_lyrics_show_section" to 
        "M 400 690.77 V 660 h 400 v 30.77 H 400 Z m 0 -195.39 v -30.76 h 400 v 30.76 H 400 Z M 160 300 v " +
        "-30.77 h 640 V 300 H 160 Z",
    // Material Symbols: content_copy.
    "morphe_music_lyrics_show_copy_button" to 
        "M 336.92 698.46 q -23.05 0 -39.22 -16.16 -16.16 -16.17 -16.16 -39.22 v -467.7 q 0 -23.05 16.16 " +
        "-39.22 Q 313.87 120 336.92 120 h 347.7 q 23.05 0 39.22 16.16 Q 740 152.33 740 175.38 v 467.7 q 0 " +
        "23.05 -16.16 39.22 -16.17 16.16 -39.22 16.16 h -347.7 Z m 0 -30.77 h 347.7 q 9.23 0 16.92 -7.69 " +
        "7.69 -7.69 7.69 -16.92 v -467.7 q 0 -9.23 -7.69 -16.92 -7.69 -7.69 -16.92 -7.69 h -347.7 q -9.23 0 " +
        "-16.92 7.69 -7.69 7.69 -7.69 16.92 v 467.7 q 0 9.23 7.69 16.92 7.69 7.69 16.92 7.69 Z M 235.38 800 " +
        "q -23.05 0 -39.22 -16.16 Q 180 767.67 180 744.62 v -498.47 h 30.77 v 498.47 q 0 9.23 7.69 16.92 " +
        "7.69 7.69 16.92 7.69 h 378.47 V 800 H 235.38 Z m 76.93 -132.31 V 150.77 667.69 Z",
    // Material Symbols: translate.
    "morphe_music_lyrics_show_translate_button" to 
        "m 475.77 840 175.77 -440 h 38.23 l 175.77 440 h -34.23 l -48.85 -120.08 H 557.85 L 509.77 840 h -34 " +
        "Z M 162 724.38 l -22 -22 L 335.62 506 q -41.77 -43 -78.58 -98.65 -36.81 -55.66 -50.19 -96.58 h " +
        "34.23 q 12.92 35.31 45.8 85 32.89 49.69 70.97 88 58.3 -59.54 100.38 -127.89 42.08 -68.34 54.46 " +
        "-125.11 H 95.38 V 200 h 249.24 v -49.23 h 30.76 V 200 h 249.24 v 30.77 h -78.39 Q 530 296.46 485.5 " +
        "370.27 T 379.08 506.23 l 104.3 107.08 -12.46 32.23 -114.07 -117.31 L 162 724.38 Z m 407.62 -33.3 h " +
        "201.07 L 670.54 438.46 569.62 691.08 Z",
    // Material Symbols: language.
    "morphe_music_lyrics_translation_language" to 
        "M 480 840 q -74.77 0 -140.46 -28.42 -65.69 -28.43 -114.69 -77.04 -49 -48.62 -76.93 -114.42 Q 120 " +
        "554.31 120 478.77 q 0 -74.77 27.92 -140.35 27.93 -65.57 76.93 -114.19 49 -48.61 114.69 -76.42 Q " +
        "405.23 120 480 120 q 74.77 0 140.46 27.81 65.69 27.81 114.69 76.42 49 48.62 76.93 114.19 Q 840 404 " +
        "840 478.77 q 0 75.54 -27.92 141.35 -27.93 65.8 -76.93 114.42 -49 48.61 -114.69 77.04 Q 554.77 840 " +
        "480 840 Z m 0 -28.77 q 39.62 -44.46 64.27 -92.11 24.65 -47.66 40.42 -110.12 H 375.54 q 16.31 64.62 " +
        "40.96 112.23 24.65 47.62 63.5 90 Z m -41.92 -4.31 q -31.16 -34.92 -56.46 -87.77 -25.31 -52.84 " +
        "-38.08 -110.15 H 175.08 Q 213.85 693.08 280 742.42 q 66.15 49.35 158.08 64.5 Z m 84.84 -.23 q 85.08 " +
        "-12.23 154.5 -64.38 69.43 -52.16 107.5 -133.31 H 616.69 q -16.84 58.62 -41.65 110.69 -24.81 52.08 " +
        "-52.12 87 Z M 165.85 578.23 h 172.07 q -4.54 -27.77 -6.19 -52.35 -1.65 -24.57 -1.65 -47.11 0 -23.46 " +
        "1.77 -47.19 1.77 -23.73 6.3 -50.04 h -172.3 q -7.77 22.46 -11.43 46.84 -3.65 24.39 -3.65 50.39 0 " +
        "26.77 3.65 51.5 3.66 24.73 11.43 47.96 Z m 203.3 0 h 221.93 q 4.77 -29.46 6.54 -52.42 1.76 -22.96 " +
        "1.76 -47.04 0 -23.08 -1.76 -45.42 -1.77 -22.35 -6.54 -51.81 H 369.15 q -4.77 29.46 -6.53 51.81 " +
        "-1.77 22.34 -1.77 45.42 0 24.08 1.77 47.04 1.76 22.96 6.53 52.42 Z m 252.7 0 h 172.3 q 7.77 -23.23 " +
        "11.43 -47.96 3.65 -24.73 3.65 -51.5 0 -26 -3.65 -50.39 -3.66 -24.38 -11.43 -46.84 h -171.3 q 3.77 " +
        "31.15 5.53 54.27 1.77 23.11 1.77 42.96 0 22.77 -1.88 46.5 -1.89 23.73 -6.42 52.96 Z m -5.39 -227.46 " +
        "h 168.46 q -37.61 -84.39 -105.11 -135.39 -67.5 -51 -157.89 -63.07 31.16 38.54 55.58 89.61 24.42 " +
        "51.08 38.96 108.85 Z m -240.92 0 h 210.15 q -15.61 -59.92 -42 -110.58 -26.38 -50.65 -63.69 -90.96 " +
        "-35.85 35.46 -60.54 83.31 -24.69 47.84 -43.92 118.23 Z m -200.46 0 h 168.69 q 14.08 -57.08 38 " +
        "-107.65 23.92 -50.58 55.31 -90.58 -90.39 12.84 -157.16 63.23 -66.77 50.38 -104.84 135 Z",
    // Material Symbols: text_fields.
    "morphe_music_lyrics_show_romanize_button" to 
        "M 320 764.62 v -529.24 H 115.38 v -40 h 449.24 v 40 H 360 v 529.24 h -40 Z m 360 0 v -329.24 H " +
        "555.38 v -40 h 289.24 v 40 H 720 v 329.24 h -40 Z",
    // Material Symbols: abc.
    "morphe_music_lyrics_romanize_language" to 
        "M 675.46 587.69 q -12.61 0 -20.23 -8 -7.61 -8 -7.61 -19.84 v -159.7 q 0 -11.84 7.61 -19.84 7.62 -8 " +
        "20.23 -8 h 122.85 q 11.84 0 19.84 8 t 8 19.84 V 440 h -29.53 v -38.15 H 677.15 v 156.3 h 119.47 V " +
        "520 h 29.53 v 39.85 q 0 11.84 -8 19.84 t -19.84 8 H 675.46 Z m -283.15 0 v -215.38 H 543 q 12.62 0 " +
        "20.23 8 7.62 8 7.62 19.84 v 55.08 q 0 10.39 -4.5 16.42 -4.5 6.04 -15.66 8.35 11.16 2.31 15.66 8.35 " +
        "4.5 6.03 4.5 16.42 v 55.08 q 0 11.84 -7.62 19.84 -7.61 8 -20.23 8 H 392.31 Z m 29.54 -122.46 h " +
        "119.46 v -63.38 H 421.85 v 63.38 Z m 0 92.92 h 119.46 v -63.38 H 421.85 v 63.38 Z m -288 29.54 v " +
        "-187.54 q 0 -11.84 8 -19.84 t 19.84 -8 h 122.85 q 12.61 0 20.23 8 7.61 8 7.61 19.84 v 187.54 h " +
        "-29.53 v -75.46 H 163.38 v 75.46 h -29.53 Z m 29.53 -105.77 h 119.47 v -80.07 H 163.38 v 80.07 Z",
    // Material Symbols: offline_bolt.
    "morphe_music_lyrics_local_romanization" to 
        "m 480.38 661.62 112.93 -217 H 485.62 v -149.08 L 367.23 515.38 h 113.15 v 146.24 Z M 480.13 840 q " +
        "-74.44 0 -139.79 -28.34 t -114.48 -77.42 q -49.13 -49.08 -77.49 -114.37 Q 120 554.58 120 480.13 q 0 " +
        "-74.67 28.34 -140.41 28.34 -65.73 77.42 -114.36 49.08 -48.63 114.37 -76.99 Q 405.42 120 479.87 120 " +
        "q 74.67 0 140.41 28.34 65.73 28.34 114.36 76.92 48.63 48.58 76.99 114.26 Q 840 405.19 840 479.87 q " +
        "0 74.44 -28.34 139.79 t -76.92 114.48 q -48.58 49.13 -114.26 77.49 Q 554.81 840 480.13 840 Z m -.13 " +
        "-30.77 q 137.38 0 233.31 -96.04 95.92 -96.04 95.92 -233.19 0 -137.38 -95.92 -233.31 -95.93 -95.92 " +
        "-233.31 -95.92 -137.15 0 -233.19 95.92 -96.04 95.93 -96.04 233.31 0 137.15 96.04 233.19 96.04 96.04 " +
        "233.19 96.04 Z M 480 480 Z",
    // Material Symbols: call_split.
    "morphe_music_lyrics_split_background" to 
        "M 465.85 760 v -272.92 L 230.77 252.77 v 139.92 H 200 V 200 h 193.46 v 30.77 H 253 l 243.62 242.85 " +
        "V 760 h -30.77 Z m 86.84 -331.69 -21.23 -22 L 707 230.77 H 567.31 V 200 H 760 v 192.69 h -30.77 v " +
        "-139.92 L 552.69 428.31 Z",
    // Material Symbols: swap_vert.
    "morphe_music_lyrics_swap_trans_roma" to 
        "M 353.77 487.69 v -309.07 L 222 311.15 l -22 -22 L 369.15 120 l 169.16 169.15 -22 22 -131.77 " +
        "-132.53 v 309.07 h -30.77 Z M 590.08 840 420.92 670.85 l 22 -22 131.77 132.53 v -309.07 h 30.77 v " +
        "309.07 L 738 648.85 l 21.23 22 L 590.08 840 Z",
    // Material Symbols: refresh.
    "morphe_music_lyrics_show_refresh_button" to 
        "M 483.32 760 q -116.49 0 -198.37 -81.84 -81.87 -81.84 -81.87 -198.04 0 -116.2 81.87 -198.16 Q " +
        "366.83 200 483.08 200 q 78.84 0 141.3 36.81 62.47 36.81 101.77 100.65 V 200 h 30.77 v 197.08 H " +
        "559.85 v -30.77 h 148 q -34.16 -61.54 -92.39 -98.54 -58.23 -37 -132.38 -37 -104.52 0 -176.87 72.33 " +
        "-72.36 72.33 -72.36 176.81 0 104.47 72.44 176.9 72.44 72.42 177.07 72.42 79.64 0 144.79 -45.58 " +
        "65.16 -45.57 91.39 -120.5 h 32 Q 724.85 652 650.61 706 q -74.24 54 -167.29 54 Z",
    // Material Symbols: settings_ethernet.
    "morphe_music_lyrics_ai_config" to 
        "m 652.31 692.31 -22 -22 L 820.15 480 630.31 289.69 l 22 -22 L 864.62 480 652.31 692.31 Z m -344.62 " +
        "0 L 95.38 480 l 212.31 -212.31 22 22 L 139.85 480 l 189.84 190.31 -22 22 Z m 12.09 -184.23 q -11.47 " +
        "0 -19.66 -8.25 -8.2 -8.25 -8.2 -19.72 0 -11.48 8.25 -20.22 8.25 -8.74 19.72 -8.74 11.48 0 20.22 8.8 " +
        "8.74 8.79 8.74 20.27 0 11.47 -8.8 19.66 -8.79 8.2 -20.27 8.2 Z m 160 0 q -11.47 0 -19.66 -8.25 -8.2 " +
        "-8.25 -8.2 -19.72 0 -11.48 8.25 -20.22 8.25 -8.74 19.72 -8.74 11.48 0 20.22 8.8 8.74 8.79 8.74 " +
        "20.27 0 11.47 -8.8 19.66 -8.79 8.2 -20.27 8.2 Z m 160 0 q -11.47 0 -19.66 -8.25 -8.2 -8.25 -8.2 " +
        "-19.72 0 -11.48 8.25 -20.22 8.25 -8.74 19.72 -8.74 11.48 0 20.22 8.8 8.74 8.79 8.74 20.27 0 11.47 " +
        "-8.8 19.66 -8.79 8.2 -20.27 8.2 Z",
    "morphe_music_lyrics_use_ai_translation" to "morphe_music_lyrics_show_translate_button",
    "morphe_music_lyrics_use_ai_romanization" to "morphe_music_lyrics_show_romanize_button",
    "morphe_music_lyrics_use_ai_section" to "morphe_music_lyrics_show_section",
    // Material Symbols: key.
    "morphe_music_lyrics_transcribe_key" to 
        "M 280.16 523.38 q -18.16 0 -30.85 -12.52 -12.69 -12.53 -12.69 -30.7 0 -18.16 12.52 -30.85 12.53 " +
        "-12.69 30.7 -12.69 18.16 0 30.85 12.52 12.69 12.53 12.69 30.7 0 18.16 -12.52 30.85 -12.53 12.69 " +
        "-30.7 12.69 Z M 280 680 q -83.08 0 -141.54 -58.46 Q 80 563.08 80 480 q 0 -83.08 58.46 -141.54 Q " +
        "196.92 280 280 280 q 63.54 0 113.31 34 t 71.34 93.77 h 370.04 l 76.85 76.85 -121.62 113.76 -71.84 " +
        "-53.23 -76.46 54.77 -66.54 -47.69 H 464.85 q -19.62 55.39 -68.89 91.58 Q 346.69 680 280 680 Z m 0 " +
        "-30.77 q 59.54 0 104.31 -37.73 t 57.08 -90.04 h 144.92 l 55.54 40.39 77.23 -54.54 69.69 52.77 78.85 " +
        "-76.7 -44.85 -44.84 H 441.54 q -11.23 -50.62 -55.62 -89.19 -44.39 -38.58 -105.72 -38.58 -70.58 0 " +
        "-120.01 49.3 -49.42 49.3 -49.42 119.81 0 70.5 49.34 119.93 49.33 49.42 119.89 49.42 Z",
    // Material Symbols: sync_alt.
    "morphe_music_lyrics_offset_ms" to 
        "M 287.92 812.31 120 644.38 l 168.92 -168.92 21.23 22 L 178.62 629 H 800 v 30.77 H 178.62 l 131.3 " +
        "130.54 -22 22 Z m 384.16 -327.77 -22 -22 L 781.38 332 H 160 v -30.77 h 621.38 L 649.85 169.69 l " +
        "21.23 -22 L 840 316.62 672.08 484.54 Z",
    // Material Symbols: shield.
    "morphe_music_lyrics_sb_matching" to 
        "M 480 838.23 q -120.77 -36.54 -200.38 -147.88 Q 200 579 200 440.85 v -213.39 l 280 -104.61 280 " +
        "104.61 v 213.39 q 0 138.15 -79.62 249.5 Q 600.77 801.69 480 838.23 Z m 0 -32.77 q 108.85 -34.92 " +
        "179.04 -136.96 t 70.19 -227.65 v -192.16 L 480 155.31 l -249.23 93.38 v 192.16 q 0 125.61 70.19 " +
        "227.65 T 480 805.46 Z m 0 -324.69 Z",
    // Material Symbols: picture_in_picture_alt.
    "morphe_music_lyrics_miniplayer" to 
        "M 175.38 760 q -23.05 0 -39.22 -16.16 Q 120 727.67 120 704.62 v -449.24 q 0 -23.05 16.16 -39.22 Q " +
        "152.33 200 175.38 200 h 609.24 q 23.05 0 39.22 16.16 Q 840 232.33 840 255.38 v 449.24 q 0 23.05 " +
        "-16.16 39.22 Q 807.67 760 784.62 760 H 175.38 Z m 0 -30.77 h 609.24 q 9.23 0 16.92 -7.69 7.69 -7.69 " +
        "7.69 -16.92 v -449.24 q 0 -9.23 -7.69 -16.92 -7.69 -7.69 -16.92 -7.69 H 175.38 q -9.23 0 -16.92 " +
        "7.69 -7.69 7.69 -7.69 16.92 v 449.24 q 0 9.23 7.69 16.92 7.69 7.69 16.92 7.69 Z m -24.61 0 V 230.77 " +
        "729.23 Z M 455.23 685 h 314.23 v -235.46 H 455.23 V 685 Z M 486 654.23 v -173.92 h 252.69 v 173.92 " +
        "H 486 Z",
    // Material Symbols: lock.
    "morphe_music_lyrics_mediasession" to 
        "M 255.38 840 q -22.44 0 -38.91 -16.47 Q 200 807.06 200 784.62 v -366.31 q 0 -23.04 16.47 -39.21 " +
        "16.47 -16.18 38.91 -16.18 h 69.24 v -87.54 q 0 -64.93 45.27 -110.15 Q 415.16 120 480.16 120 q 64.99 " +
        "0 110.11 45.23 45.11 45.22 45.11 110.15 v 87.54 h 69.24 q 22.44 0 38.91 16.18 Q 760 395.27 760 " +
        "418.31 v 366.31 q 0 22.44 -16.47 38.91 Q 727.06 840 704.62 840 H 255.38 Z m 0 -30.77 h 449.24 q " +
        "10.76 0 17.69 -6.92 6.92 -6.93 6.92 -17.69 v -366.31 q 0 -10.77 -6.92 -17.69 -6.93 -6.93 -17.69 " +
        "-6.93 H 255.38 q -10.76 0 -17.69 6.93 -6.92 6.92 -6.92 17.69 v 366.31 q 0 10.76 6.92 17.69 6.93 " +
        "6.92 17.69 6.92 Z M 480.17 660 q 24.14 0 41.25 -17.03 17.12 -17.03 17.12 -41.05 0 -23.07 -17.28 " +
        "-41.04 -17.29 -17.96 -41.43 -17.96 t -41.25 17.96 q -17.12 17.97 -17.12 41.54 0 23.58 17.28 40.58 " +
        "17.29 17 41.43 17 Z M 355.38 362.92 h 249.24 v -87.54 q 0 -51.92 -36.3 -88.26 -36.3 -36.35 -88.16 " +
        "-36.35 -51.85 0 -88.31 36.35 -36.47 36.34 -36.47 88.26 v 87.54 Z M 230.77 809.23 v -415.54 415.54 Z",
    // Material Symbols: sort_by_alpha.
    "morphe_music_lyrics_display_artist_first" to 
        "m 104.62 663.08 154.3 -366.16 h 30.7 l 151.76 366.16 h -36.07 l -37.23 -95.93 H 178.69 l -41.07 " +
        "95.93 h -33 Z M 189.46 539 H 355 l -80.77 -200.38 h -4 L 189.46 539 Z m 375.46 124.08 v -31.23 l " +
        "222.23 -307.54 H 577.54 v -27.39 h 243.54 v 31.46 L 599.31 635.69 h 223.77 v 27.39 H 564.92 Z m " +
        "-175.54 -481.7 L 480 90.77 l 90.62 90.61 H 389.38 Z M 480 869.23 l -90.62 -90.61 h 181.24 L 480 " +
        "869.23 Z",
    "morphe_comment_translate" to "morphe_music_lyrics_show_translate_button",
    "morphe_comment_translate_language" to "morphe_music_lyrics_translation_language",
    "morphe_comment_translate_style" to "morphe_custom_branding_name",
    "morphe_music_lyrics_about" to "morphe_music_lyrics_hide_info",
    "morphe_music_lyrics_source_advice" to "morphe_music_lyrics_hide_info",
    "morphe_music_lyrics_player_live" to "morphe_music_lyrics_enabled",
    // Clear lyrics cache: the trash icon of Delete playlist.
    "morphe_music_lyrics_clear_cache" to "revanced_hide_flyout_menu_delete_playlist",
    "morphe_music_lyrics_clear_downloaded" to "revanced_hide_flyout_menu_delete_playlist",
    "morphe_music_lyrics_auto_fetch_downloads" to "morphe_music_jam_download",
    "morphe_music_lyrics_auto_translate_downloads" to "morphe_music_lyrics_translation_language",
    "morphe_music_lyrics_download_translation_source" to "morphe_music_lyrics_translation_language",
    "morphe_music_lyrics_allow_transliteration" to "morphe_music_lyrics_romanize_language",
    "morphe_music_lyrics_force_capitalize" to "morphe_music_lyrics_text_size",
    "morphe_music_lyrics_force_center" to "morphe_music_lyrics_text_size",
    "morphe_music_lyrics_line_scale" to "morphe_music_lyrics_text_size",
    "morphe_music_lyrics_mini_encapsulation" to "morphe_music_lyrics_miniplayer",
    "morphe_music_lyrics_mini_instrumental" to "morphe_music_lyrics_miniplayer",
    "morphe_music_lyrics_mini_line_limits" to "morphe_music_lyrics_miniplayer",
    "morphe_music_lyrics_mini_next_offset_ms" to "morphe_music_lyrics_offset_ms",
    "morphe_music_lyrics_mini_track_format" to "morphe_music_lyrics_miniplayer",
    "morphe_music_lyrics_romanization_provider" to "morphe_music_lyrics_romanize_language",
    "morphe_music_lyrics_strip_trailing_punctuation" to "morphe_music_lyrics_text_size",
    "morphe_music_lyrics_translation_provider" to "morphe_music_lyrics_translation_language",
    "morphe_music_lyrics_dynamic_background" to "morphe_music_lyrics_split_background",
    "morphe_music_lyrics_dynamic_background_animated" to "morphe_music_lyrics_split_background",
    "morphe_music_lyrics_ruby_language" to "morphe_music_lyrics_romanize_language",
    "morphe_music_lyrics_han_form" to "morphe_music_lyrics_romanize_language",
    "morphe_music_lyrics_duet_opposite_side" to "morphe_music_lyrics_force_center",
    "morphe_music_lyrics_show_current_button" to "morphe_music_lyrics_tap_to_seek",
    "morphe_music_lyrics_spring_scroll" to "morphe_music_lyrics_line_scale",
    "morphe_music_lyrics_relax_scroll" to "morphe_music_lyrics_line_scale",
    "morphe_music_lyrics_gap_dots" to "morphe_music_lyrics_show_section",
    "morphe_music_lyrics_focus_spotlight" to "morphe_music_lyrics_hide_played",
    "morphe_music_lyrics_blur_inactive" to "morphe_music_lyrics_hide_unplayed",
    "morphe_music_lyrics_word_smooth_sweep" to "morphe_music_lyrics_word_sync",
    "morphe_music_lyrics_mini_char_limit" to "morphe_music_lyrics_miniplayer",
    // Material Symbols: format_color_fill.
    "revanced_enable_custom_navigation_bar_color" to 
        "m 267.31 96.85 21.46 -23 327.69 326.91 q 19.46 20.24 19.46 46.94 0 26.71 -19.15 45.61 L 465.69 " +
        "645.92 q -18.38 18.39 -44 18.39 -25.61 0 -44 -18.39 L 227.38 493.31 q -19.15 -18.93 -19.15 -45.67 0 " +
        "-26.75 19.15 -46.44 l 172.85 -171.43 -132.92 -132.92 Z M 422.46 252 l -179 177.46 q -3.84 3.85 -5 " +
        "8.08 -1.15 4.23 -1.15 8.84 h 369.54 q 0 -4.61 -1.54 -8.84 -1.54 -4.23 -4.62 -8.08 L 422.46 252 Z m " +
        "317.02 455.46 q -23.63 0 -40.02 -16.53 -16.38 -16.54 -16.38 -40.08 0 -16.58 7.23 -31.79 t 17.38 " +
        "-30.83 q 7.23 -10.69 15.66 -21.85 8.42 -11.15 16.34 -21.84 7.93 10.69 16.35 21.84 8.42 11.16 14.88 " +
        "21.85 10.16 15.62 17.39 30.83 7.23 15.21 7.23 31.79 0 23.54 -16.6 40.08 -16.6 16.53 -39.46 16.53 Z " +
        "M 80 960.23 v -61.77 h 800 V 960.23 H 80 Z",
    // Material Symbols: palette.
    "revanced_custom_navigation_bar_color_value" to 
        "M 478.46 840 q -73.54 0 -138.84 -28.42 -65.31 -28.43 -114.04 -77.16 -48.73 -48.73 -77.16 -114.42 Q " +
        "120 554.31 120 480 q 0 -75.77 28.92 -141.46 28.93 -65.69 79.04 -114.31 50.12 -48.61 117.69 -76.42 Q " +
        "413.23 120 489.77 120 q 69.77 0 133.08 23.04 63.3 23.04 111.42 64.65 48.11 41.62 76.92 98.81 Q 840 " +
        "363.69 840 431.46 q 0 89.54 -50.31 145.89 -50.31 56.34 -145.07 56.34 h -71.16 q -29.54 0 -51 21.31 " +
        "T 501 705.62 q 0 32.38 14.88 48.3 14.89 15.93 14.89 37.08 0 23.38 -13.31 36.19 -13.31 12.81 -39 " +
        "12.81 Z M 480 480 Z m -226.08 13.69 q 13.85 0 24.62 -10.77 10.77 -10.77 10.77 -24.61 0 -13.85 " +
        "-10.77 -24.62 -10.77 -10.77 -24.62 -10.77 -13.84 0 -24.61 10.77 t -10.77 24.62 q 0 13.84 10.77 " +
        "24.61 t 24.61 10.77 Z m 122.93 -164.61 q 13.84 0 24.61 -10.77 t 10.77 -24.62 q 0 -13.84 -10.77 " +
        "-24.61 t -24.61 -10.77 q -13.85 0 -24.62 10.77 -10.77 10.77 -10.77 24.61 0 13.85 10.77 24.62 10.77 " +
        "10.77 24.62 10.77 Z m 206.3 0 q 13.85 0 24.62 -10.77 10.77 -10.77 10.77 -24.62 0 -13.84 -10.77 " +
        "-24.61 t -24.62 -10.77 q -13.84 0 -24.61 10.77 t -10.77 24.61 q 0 13.85 10.77 24.62 10.77 10.77 " +
        "24.61 10.77 Z M 708 493.69 q 13.85 0 24.62 -10.77 10.76 -10.77 10.76 -24.61 0 -13.85 -10.76 -24.62 " +
        "-10.77 -10.77 -24.62 -10.77 -13.85 0 -24.62 10.77 -10.76 10.77 -10.76 24.62 0 13.84 10.76 24.61 " +
        "10.77 10.77 24.62 10.77 Z M 478.46 809.23 q 11 0 16.27 -4.5 T 500 791 q 0 -14 -14.88 -26.77 -14.89 " +
        "-12.77 -14.89 -50.69 0 -45.23 29.62 -77.92 29.61 -32.7 73.3 -32.7 h 71.47 q 79.84 0 122.23 -47.19 " +
        "42.38 -47.19 42.38 -124.27 0 -126.61 -96.92 -203.65 -96.93 -77.04 -222.54 -77.04 -142.92 0 -240.96 " +
        "95.42 -98.04 95.43 -98.04 233.81 0 136.38 96.04 232.81 96.04 96.42 231.65 96.42 Z",
    "revanced_replace_navigation_button_about" to "morphe_music_lyrics_hide_info",
    "morphe_music_enable_audio_video_switch" to "revanced_hide_action_button_song_video",
    "morphe_music_auto_song_version" to "revanced_hide_action_button_song_video",
    // Material Symbols: graphic_eq.
    "morphe_music_fade_screen" to 
        "M 312.69 684.62 v -409.24 h 30.77 v 409.24 h -30.77 Z M 464.62 840 v -720 h 30.76 v 720 h -30.76 Z " +
        "M 160 532.31 v -104.62 h 30.77 v 104.62 H 160 Z m 457.31 152.31 v -409.24 h 30.77 v 409.24 h -30.77 " +
        "Z m 151.92 -152.31 v -104.62 H 800 v 104.62 h -30.77 Z",
    // Material Symbols: groups.
    "morphe_music_jam_probe" to 
        "M 40 703.08 v -29.93 q 0 -34.72 38.04 -57.78 38.04 -23.06 98.49 -23.06 8.32 0 18.78 .88 10.46 .89 " +
        "21.46 2.54 -5.69 15.04 -8.92 29.78 -3.23 14.74 -3.23 29.49 v 48.08 H 40 Z m 240 0 v -45 q 0 -24.18 " +
        "14.04 -44.21 14.04 -20.02 41.42 -34.64 27.39 -14.61 63.81 -21.92 36.42 -7.31 80.42 -7.31 44.85 0 " +
        "81.27 7.31 36.42 7.31 63.81 21.92 27.38 14.62 41.31 34.64 Q 680 633.9 680 658.08 v 45 H 280 Z m " +
        "475.38 0 v -47.85 q 0 -16.08 -2.73 -31.04 t -9.19 -28.39 q 12.54 -1.72 22.56 -2.61 10.02 -.88 18.6 " +
        "-.88 60.57 0 97.98 22.61 37.4 22.62 37.4 58.23 v 29.93 H 755.38 Z M 310 672.31 h 340 v -11.39 q " +
        "2.31 -36.23 -43.96 -58.19 T 480 580.77 q -79 0 -125.65 21.96 -46.66 21.96 -44.35 58.42 v 11.16 Z M " +
        "175.52 559.23 q -21.44 0 -36.56 -15.32 -15.11 -15.32 -15.11 -36.99 0 -21.3 15.32 -36.42 15.32 " +
        "-15.12 36.98 -15.12 21.31 0 36.81 15.12 15.5 15.12 15.5 37.09 0 20.64 -15.08 36.14 -15.07 15.5 " +
        "-37.86 15.5 Z m 608.66 0 q -20.87 0 -36.37 -15.56 -15.5 -15.56 -15.5 -36.52 0 -21.53 15.56 -36.65 " +
        "15.56 -15.12 36.89 -15.12 21.93 0 37.05 15.12 15.11 15.12 15.11 36.86 0 21.35 -15.02 36.61 -15.02 " +
        "15.26 -37.72 15.26 Z M 480.27 520 q -36.42 0 -62.19 -25.58 -25.77 -25.57 -25.77 -62.11 0 -37.27 " +
        "25.57 -62.48 25.58 -25.22 62.12 -25.22 37.27 0 62.48 25.14 25.21 25.13 25.21 62.29 0 36.42 -25.13 " +
        "62.19 Q 517.43 520 480.27 520 Z m .47 -30.77 q 23.72 0 39.95 -16.58 16.23 -16.58 16.23 -41.08 0 " +
        "-23.72 -16.28 -39.96 -16.28 -16.23 -40.29 -16.23 -23.81 0 -40.54 16.29 -16.73 16.28 -16.73 40.29 0 " +
        "23.81 16.58 40.54 t 41.08 16.73 Z M 480 672.31 Z m 0 -240 Z",
    // Material Symbols: skip_next.
    "revanced_hide_notification_media_prev_next" to 
        "M 660 664.62 v -369.24 h 30.77 v 369.24 H 660 Z m -390.77 0 v -369.24 L 539.85 480 269.23 664.62 Z " +
        "M 300 480 Z m 0 125.77 L 486.38 480 300 353.46 v 252.31 Z",
    // Material Symbols: linear_scale.
    "revanced_disable_notification_media_seekbar" to 
        "M 686.15 652.31 q -67.07 0 -114.38 -42.77 t -58.23 -114.16 H 269.08 q -5.39 28.24 -27.66 48.74 " +
        "-22.27 20.5 -55.5 20.5 -34.84 0 -59.73 -24.89 -24.88 -24.88 -24.88 -59.73 0 -34.85 24.88 -59.73 " +
        "24.89 -24.89 59.73 -24.89 33.23 0 55.5 20.5 22.27 20.5 27.66 48.74 h 244.46 q 10.92 -71.39 58.23 " +
        "-114.16 47.31 -42.77 114.38 -42.77 71.47 0 121.89 51.19 50.42 51.2 50.42 122.66 0 69.92 -50.42 " +
        "120.34 -50.42 50.43 -121.89 50.43 Z m 0 -30.77 q 59 0 100.27 -41.27 Q 827.69 539 827.69 480 q 0 -59 " +
        "-41.27 -100.27 -41.27 -41.27 -100.27 -41.27 -59 0 -100.27 41.27 Q 544.62 421 544.62 480 q 0 59 " +
        "41.26 100.27 41.27 41.27 100.27 41.27 Z",
    "revanced_add_miniplayer_next_button" to "revanced_hide_notification_media_prev_next",
    // Material Symbols: skip_previous.
    "revanced_add_miniplayer_previous_button" to 
        "M 269.23 664.62 v -369.24 H 300 v 369.24 h -30.77 Z m 421.54 0 L 420.15 480 l 270.62 -184.62 v " +
        "369.24 Z M 660 480 Z m 0 125.77 v -252.31 L 474.38 480 660 605.77 Z",
    "revanced_change_miniplayer_color" to "revanced_enable_custom_navigation_bar_color",
    "revanced_music_change_navigation_bar_color" to "revanced_enable_custom_navigation_bar_color",
    // Material Symbols: wallpaper.
    "revanced_change_player_background_color" to 
        "M 215.38 800 q -23.05 0 -39.22 -16.16 Q 160 767.67 160 744.62 v -229.24 h 30.77 v 229.24 q 0 9.23 " +
        "7.69 16.92 7.69 7.69 16.92 7.69 h 229.24 V 800 H 215.38 Z m 300 0 v -30.77 h 229.24 q 9.23 0 16.92 " +
        "-7.69 7.69 -7.69 7.69 -16.92 v -229.24 H 800 v 229.24 q 0 23.05 -16.16 39.22 Q 767.67 800 744.62 " +
        "800 H 515.38 Z M 298.54 665.85 l 78 -99.7 70.69 87.77 110.46 -137.15 111.62 149.08 H 298.54 Z M 160 " +
        "444.62 v -229.24 q 0 -23.05 16.16 -39.22 Q 192.33 160 215.38 160 h 229.24 v 30.77 H 215.38 q -9.23 " +
        "0 -16.92 7.69 -7.69 7.69 -7.69 16.92 v 229.24 H 160 Z m 609.23 0 v -229.24 q 0 -9.23 -7.69 -16.92 " +
        "-7.69 -7.69 -16.92 -7.69 H 515.38 V 160 h 229.24 q 23.05 0 39.22 16.16 Q 800 192.33 800 215.38 v " +
        "229.24 h -30.77 Z m -155.37 -56.93 q -17.88 0 -29.71 -11.98 -11.84 -11.98 -11.84 -29.85 0 -17.88 " +
        "11.98 -29.71 11.98 -11.84 29.85 -11.84 17.88 0 29.71 11.98 11.84 11.98 11.84 29.85 0 17.88 -11.98 " +
        "29.71 -11.98 11.84 -29.85 11.84 Z",
    "revanced_custom_player_background_color_primary" to "revanced_custom_navigation_bar_color_value",
    // Material Symbols: gradient.
    "revanced_custom_player_background_color_secondary" to 
        "M 438.54 521.23 v -82.92 h 82.69 v 82.92 h -82.69 Z m -82.92 82.15 v -82.15 h 82.92 v 82.15 h " +
        "-82.92 Z m 165.61 0 v -82.15 h 82.15 v 82.15 h -82.15 Z m 82.15 -82.15 v -82.92 h 82.93 v 82.92 h " +
        "-82.93 Z m -329.69 0 v -82.92 h 81.93 v 82.92 h -81.93 Z M 215.38 800 q -22.44 0 -38.91 -16.47 Q " +
        "160 767.06 160 744.62 v -529.24 q 0 -22.44 16.47 -38.91 Q 192.94 160 215.38 160 h 529.24 q 22.44 0 " +
        "38.91 16.47 Q 800 192.94 800 215.38 v 529.24 q 0 22.44 -16.47 38.91 Q 767.06 800 744.62 800 H " +
        "215.38 Z m 58.31 -30.77 h 81.93 v -82.92 h -81.93 v 82.92 Z m 164.85 0 h 82.69 v -82.92 h -82.69 v " +
        "82.92 Z m 330.69 0 v -82.92 82.92 Z m -578.46 -82.92 h 82.92 v -82.93 h 82.26 v 82.93 h 82.26 v " +
        "-82.93 h 83.02 v 82.93 h 82.54 v -82.93 h 82.54 v 82.93 h 82.92 v -82.67 h -82.92 v -82.67 h 82.92 " +
        "V 215.38 q 0 -9.23 -7.69 -16.92 -7.69 -7.69 -16.92 -7.69 H 215.38 q -9.23 0 -16.92 7.69 -7.69 7.69 " +
        "-7.69 16.92 v 305.85 h 82.92 v 82.54 h -82.92 v 82.54 Z m 24.61 82.92 h -24.61 v -578.46 h 24.61 q " +
        "-9.23 0 -16.92 7.69 -7.69 7.69 -7.69 16.92 v 529.24 q 0 9.23 7.69 16.92 7.69 7.69 16.92 7.69 Z m " +
        "553.85 -248 v 82.15 -82.15 Z M 603.38 686.31 v 82.92 h 82.93 v -82.92 h -82.93 Z",
    "revanced_change_seekbar_position" to "morphe_music_lyrics_swap_trans_roma",
    // Material Symbols: swipe.
    "revanced_disable_miniplayer_gesture" to 
        "M 471.54 840 q -19.12 0 -35.95 -7.23 -16.82 -7.23 -31.28 -20.92 l -198.77 -198 12.69 -14.31 q 6.39 " +
        "-8.31 16.19 -11.35 9.81 -3.04 20.35 -.34 L 380 618.46 V 280 q 0 -6.54 4.49 -10.96 4.48 -4.42 11.11 " +
        "-4.42 6.63 0 10.9 4.42 4.27 4.42 4.27 10.96 v 380 l -157.85 -42.23 174 173.22 q 8.93 8.93 20.8 " +
        "13.59 11.87 4.65 23.82 4.65 H 620 q 45.85 0 77.54 -31.69 31.69 -31.69 31.69 -77.54 v -169.23 q 0 " +
        "-6.54 4.49 -10.96 4.48 -4.43 11.11 -4.43 6.63 0 10.9 4.43 4.27 4.42 4.27 10.96 V 700 q 0 58.31 " +
        "-40.85 99.15 -40.84 40.85 -99 40.85 H 471.54 Z m 24.69 -264.62 v -164.61 q 0 -6.58 4.49 -10.98 4.48 " +
        "-4.41 11.11 -4.41 6.63 0 10.9 4.43 4.27 4.42 4.27 10.96 v 164.61 h -30.77 Z m 116.77 0 v -124.61 q " +
        "0 -6.58 4.49 -10.98 4.48 -4.41 11.11 -4.41 6.63 0 10.9 4.43 4.27 4.42 4.27 10.96 v 124.61 H 613 Z m " +
        "-58.31 116.54 Z M 840 286.15 H 673.85 V 260 H 813 q -71.92 -58.85 -155.48 -96.73 -83.55 -37.89 " +
        "-177.34 -37.89 -93.8 0 -177.53 37.89 Q 218.92 201.15 147 260 h 139.15 v 26.15 H 120 V 120 h 26.15 v " +
        "106.08 q 74.16 -55.85 157.66 -91.35 83.5 -35.5 176.19 -35.5 t 176.19 35.5 q 83.5 35.5 157.66 91.35 " +
        "V 120 H 840 v 166.15 Z",
    "revanced_disable_player_gesture" to "revanced_disable_miniplayer_gesture",
    "revanced_enable_forced_miniplayer" to "morphe_music_lyrics_miniplayer",
    // Material Symbols: swipe_down.
    "revanced_enable_swipe_to_dismiss_miniplayer" to 
        "m 196.92 590.23 -116 -116 18 -18 80.93 80.69 q -9.54 -37.38 -14.7 -74.38 -5.15 -37 -5.15 -75.16 0 " +
        "-73.15 23.35 -140.92 23.34 -67.77 66.5 -126.46 l 19 19 q -39.7 55 -61.2 117.96 -21.5 62.96 -21.5 " +
        "130.42 0 39.39 5.62 78.16 5.61 38.77 16.69 76.92 l 86.46 -86.23 18 18 -116 116 Z M 646 792.46 q " +
        "-16.92 6.46 -35.85 5.85 -18.92 -.62 -36.61 -9.08 L 318.08 671.38 l 7 -17.53 q 3.46 -10.54 11.69 " +
        "-16.77 t 19.77 -7.46 l 128.23 -13.39 -117 -318.46 q -2.69 -6.62 .5 -12.12 3.19 -5.5 9.81 -7.42 5.84 " +
        "-2.69 11.46 .12 5.61 2.8 8.31 9.42 L 528 644.08 l -163.38 15.07 221.84 103 q 11.31 5.54 24.39 5.54 " +
        "13.07 0 25.15 -3.77 l 138.23 -51.07 q 42.85 -15.54 62.27 -56.12 t 3.88 -83.42 l -58.15 -159 q -2.69 " +
        "-6.62 -.27 -11.85 2.42 -5.23 9.04 -7.92 6.62 -2.69 12.23 -.27 5.62 2.42 8.31 9.04 l 57.15 159 q " +
        "20.69 55.31 -3.73 107.5 t -79.73 72.11 L 646 792.46 Z m -66.85 -256.69 -57.23 -155.39 q -2.69 -6.61 " +
        ".5 -11.73 3.2 -5.11 9.81 -7.8 5.85 -2.7 11.35 .5 5.5 3.19 8.19 9.03 L 608.23 525 l -29.08 10.77 Z m " +
        "108.77 -40.69 -42.46 -116.62 q -2.69 -6.61 .12 -11.84 2.8 -5.24 9.42 -7.93 6.62 -1.92 12.12 .5 5.5 " +
        "2.43 7.42 9.04 L 718 485.85 l -30.08 9.23 Z m -10.15 117.84 Z",
    // Material Symbols: line_weight.
    "revanced_enable_thick_seekbar" to 
        "M 220 730.77 v -15.39 h 520 v 15.39 H 220 Z m 0 -86.15 v -30.77 h 520 v 30.77 H 220 Z m 0 -101.54 v " +
        "-44.62 h 520 v 44.62 H 220 Z m 0 -116.93 v -196.92 h 520 v 196.92 H 220 Z",
    "morphe_music_playlist_track_tap_action" to "morphe_music_lyrics_tap_to_seek",
    // Material Symbols: shuffle.
    "morphe_music_crossfade_screen" to 
        "M 576.77 760 v -30.77 h 131.54 L 545.85 567 l 21.23 -22.23 162.15 161.69 v -127.15 H 760 V 760 H " +
        "576.77 Z M 222 760 l -22 -22.23 507.23 -507 H 576.77 V 200 H 760 v 180.69 h -30.77 V 253 L 222 760 " +
        "Z m 166.08 -350.69 L 200 221.46 221.46 200 l 188.85 187.85 -22.23 21.46 Z",
    // Material Symbols: volume_up.
    "morphe_music_fade_in_enabled" to 
        "M 563.08 779.77 V 747 q 87 -30.31 140.42 -103.65 Q 756.92 570 756.92 479 t -53.3 -164.85 Q 650.31 " +
        "240.31 563.08 211 v -32.77 q 99.38 31.85 162 114.35 62.61 82.5 62.61 186.42 0 103.92 -62.61 186.42 " +
        "-62.62 82.5 -162 114.35 Z M 172.31 560 v -160 h 136.92 l 143.08 -143.08 v 446.16 L 309.23 560 H " +
        "172.31 Z m 381.54 55.69 v -273.15 q 38.07 19.31 58.27 56.69 20.19 37.39 20.19 80.77 0 43.15 -20.69 " +
        "79.77 -20.7 36.61 -57.77 55.92 Z M 421.54 334.31 l -98.39 96.46 H 203.08 v 98.46 h 120.07 l 98.39 " +
        "96.69 v -291.61 Z M 324.46 480 Z",
    // Material Symbols: timer.
    "morphe_music_fade_in_duration" to 
        "M 375.38 90.77 V 60 h 209.24 v 30.77 H 375.38 Z m 89.24 447.77 h 30.76 v -204.62 h -30.76 v 204.62 " +
        "Z M 480 839.77 q -66.31 0 -124.5 -25.42 -58.19 -25.43 -101.81 -68.66 -43.61 -43.23 -68.65 -101.81 Q " +
        "160 585.31 160 519.38 q 0 -65.92 25.04 -124.11 t 68.65 -101.81 q 43.62 -43.61 101.81 -68.65 58.19 " +
        "-25.04 124.5 -25.04 60.85 0 116 21.73 t 98.85 60.96 l 41 -41.77 22 22 -41.77 41.77 q 37.54 40 60.73 " +
        "94.31 23.19 54.31 23.19 121 0 65.54 -25.04 124.11 -25.04 58.58 -68.65 101.81 -43.62 43.23 -101.81 " +
        "68.66 -58.19 25.42 -124.5 25.42 Z m -.11 -30.77 q 120.49 0 204.92 -84.31 84.42 -84.32 84.42 -204.81 " +
        "0 -120.5 -84.31 -204.92 -84.32 -84.42 -204.81 -84.42 -120.49 0 -204.92 84.31 -84.42 84.32 -84.42 " +
        "204.81 0 120.49 84.31 204.92 Q 359.4 809 479.89 809 Z m .11 -289 Z",
    // Material Symbols: volume_down.
    "morphe_music_fade_out_enabled" to 
        "M 240 560 v -160 h 136.92 L 520 256.92 v 446.16 L 376.92 560 H 240 Z m 381.54 55.69 v -273.15 q " +
        "36.31 19.31 57.38 56.69 Q 700 436.62 700 480 q 0 44.38 -21.08 80.38 -21.07 36 -57.38 55.31 Z M " +
        "489.23 334.31 l -98.38 96.46 H 270.77 v 98.46 h 120.08 l 98.38 96.69 v -291.61 Z M 378.77 480 Z",
    "morphe_music_fade_out_duration" to "morphe_music_fade_in_duration",
    "morphe_music_jam_enabled" to "morphe_music_jam_probe",
    // Material Symbols: download.
    "morphe_music_jam_download" to 
        "M 480 626.23 341.62 487.85 l 22.23 -21.47 100.77 100 V 200 h 30.76 v 366.38 l 100.77 -100 22.23 " +
        "21.47 L 480 626.23 Z M 255.38 760 q -23.05 0 -39.22 -16.16 Q 200 727.67 200 704.62 V 597 h 30.77 v " +
        "107.62 q 0 9.23 7.69 16.92 7.69 7.69 16.92 7.69 h 449.24 q 9.23 0 16.92 -7.69 7.69 -7.69 7.69 " +
        "-16.92 V 597 H 760 v 107.62 q 0 23.05 -16.16 39.22 Q 727.67 760 704.62 760 H 255.38 Z",
    // Material Symbols: tune.
    "morphe_music_jam_controls" to 
        "M 453.92 820 v -193.46 h 30.77 V 708 H 820 v 30.77 H 484.69 V 820 h -30.77 Z M 140 738.77 V 708 h " +
        "203.15 v 30.77 H 140 Z m 172.38 -162.15 v -81.24 H 140 v -30.76 h 172.38 v -81.7 h 30.77 v 193.7 h " +
        "-30.77 Z m 141.54 -81.24 v -30.76 H 820 v 30.76 H 453.92 Z m 162.93 -162.69 V 140 h 30.77 v 81.23 H " +
        "820 V 252 H 647.62 v 80.69 h -30.77 Z M 140 252 v -30.77 h 366.08 V 252 H 140 Z",
    // Material Symbols: package_2.
    "morphe_music_jam_companion_package" to 
        "M 464.62 802.15 v -313.61 L 190.77 330.23 V 630 q 0 6.15 3.08 11.54 3.07 5.38 9.23 9.23 l 261.54 " +
        "151.38 Z m 30.76 0 261.54 -151.38 q 6.16 -3.85 9.23 -9.23 3.08 -5.39 3.08 -11.54 v -300 L 495.38 " +
        "488.54 v 313.61 Z m -43.07 28.23 -264.62 -153 q -13.23 -7.23 -20.46 -20.46 T 160 629.23 v -298.46 q " +
        "0 -14.46 7.23 -27.69 t 20.46 -20.46 l 264.62 -153 q 13.23 -7.24 27.69 -7.24 t 27.69 7.24 l 264.62 " +
        "153 q 13.23 7.23 20.46 20.46 t 7.23 27.69 v 298.46 q 0 14.46 -7.23 27.69 t -20.46 20.46 l -264.62 " +
        "153 q -13.23 7.24 -27.69 7.24 t -27.69 -7.24 Z m 177.84 -455 120.47 -69.76 -258.31 -149.39 q -6.16 " +
        "-3.08 -12.31 -3.08 t -12.31 3.08 l -106.61 61.31 269.07 157.84 Z M 480 462.92 l 120.15 -70.23 " +
        "-270.84 -156.31 -120.16 69.24 L 480 462.92 Z",
    "rvx_music_casting" to "revanced_hide_cast_button",
    "morphe_music_crossfade_enabled" to "morphe_music_crossfade_screen",
    // Material Symbols: show_chart.
    "morphe_music_crossfade_curve" to 
        "m 133.69 712.31 -22.92 -22.93 272.31 -272.3 160 160.23 285.69 -326.54 22 19.46 -306.15 353.23 " +
        "-161.54 -160.54 -249.39 249.39 Z",
    "morphe_music_crossfade_curve_preview" to "morphe_music_crossfade_curve",
    "morphe_music_crossfade_duration" to "morphe_music_fade_in_duration",
    "morphe_music_crossfade_on_skip" to "revanced_hide_notification_media_prev_next",
    // Material Symbols: playlist_play.
    "morphe_music_crossfade_on_auto_advance" to 
        "M 160 626.15 v -30.77 h 274.46 v 30.77 H 160 Z m 0 -162.69 v -30.77 h 435.31 v 30.77 H 160 Z m 0 " +
        "-161.92 v -30.77 h 435.31 v 30.77 H 160 Z M 668.15 800 v -238.92 l 172.62 120.23 L 668.15 800 Z",
    // Material Symbols: settings_input_component.
    "morphe_music_crossfade_session_control" to 
        "M 157.62 880 v -178.46 q -32.47 -8.39 -55.04 -33.27 Q 80 643.38 80 609.84 v -360.99 h 77.62 v " +
        "-153.47 q 0 -7.03 4.18 -11.21 4.18 -4.17 11.23 -4.17 7.05 0 11.2 4.17 4.15 4.18 4.15 11.21 v 153.47 " +
        "H 266 v 360.99 q 0 33.54 -22.46 58.43 -22.46 24.88 -55.16 33.27 V 880 h -30.76 Z m 307 0 v -178.46 " +
        "q -32.47 -8.39 -55.04 -33.27 Q 387 643.38 387 609.84 v -360.99 h 77.62 v -153.47 q 0 -7.03 4.18 " +
        "-11.21 4.18 -4.17 11.23 -4.17 7.05 0 11.2 4.17 4.15 4.18 4.15 11.21 v 153.47 H 573 v 360.99 q 0 " +
        "33.54 -22.46 58.43 -22.46 24.88 -55.16 33.27 V 880 h -30.76 Z m 307 0 v -178.46 q -32.47 -8.39 " +
        "-55.04 -33.27 Q 694 643.38 694 609.84 v -360.99 h 77.62 v -153.47 q 0 -7.03 4.18 -11.21 4.18 -4.17 " +
        "11.23 -4.17 7.05 0 11.2 4.17 4.15 4.18 4.15 11.21 v 153.47 H 880 v 360.99 q 0 33.54 -22.58 58.43 " +
        "-22.57 24.88 -55.04 33.27 V 880 h -30.76 Z M 110.77 279.62 V 479 h 124.46 v -199.38 H 110.77 Z m " +
        "307 0 V 479 h 124.46 v -199.38 H 417.77 Z m 307 0 V 479 h 124.46 v -199.38 H 724.77 Z M 172.62 " +
        "670.69 q 25.46 0 44.03 -18.09 18.58 -18.1 18.58 -42.68 v -100.15 H 110.77 v 100.15 q 0 24.58 18.19 " +
        "42.68 18.19 18.09 43.66 18.09 Z m 307.29 0 q 25.17 0 43.74 -18.09 18.58 -18.1 18.58 -42.68 v " +
        "-100.15 H 417.77 v 100.15 q 0 24.58 18.48 42.68 18.48 18.09 43.66 18.09 Z m 307.09 0 q 25.85 0 " +
        "44.04 -18.09 18.19 -18.1 18.19 -42.68 v -100.15 H 724.77 v 100.15 q 0 24.58 18.51 42.68 18.51 18.09 " +
        "43.72 18.09 Z M 173 494.38 Z m 307 0 Z m 307 0 Z",
    "morphe_music_fade_on_pause_resume" to "morphe_music_fade_out_enabled",
    "morphe_music_fade_on_pause_resume_duration" to "morphe_music_fade_in_duration",
    "morphe_music_crossfade_on_seek" to "morphe_music_lyrics_tap_to_seek",
    "morphe_music_crossfade_on_seek_duration" to "morphe_music_fade_in_duration",
    "morphe_music_crossfade_about" to "morphe_music_lyrics_hide_info",
    "morphe_music_crossfade_about_banner" to "morphe_music_crossfade_screen",
    // Material Symbols: help.
    "morphe_music_crossfade_about_how" to 
        "M 484.04 686.08 q 10.58 0 18.11 -7.97 7.54 -7.97 7.54 -18.54 0 -9.8 -7.58 -17.72 -7.58 -7.93 -18.15 " +
        "-7.93 -10.58 0 -18.5 7.97 t -7.92 17.77 q 0 10.57 7.96 18.49 7.97 7.93 18.54 7.93 Z M 463.62 557 h " +
        "32.07 q .77 -22.92 8.81 -40.58 8.04 -17.65 33.58 -40.27 28.69 -26.77 40.92 -48.69 12.23 -21.92 " +
        "12.23 -48.33 0 -45.82 -30.19 -74.75 -30.19 -28.92 -75.81 -28.92 -39.77 0 -70.73 21.04 t -46.42 " +
        "51.73 l 30.69 12.31 q 11.77 -25.69 31.85 -40.04 20.07 -14.35 51.61 -14.35 39.39 0 59.62 21.58 20.23 " +
        "21.58 20.23 51.35 0 21.23 -11.46 38.8 -11.47 17.58 -32.62 36.27 -28.46 26 -41.42 51.12 -12.96 25.11 " +
        "-12.96 51.73 Z m 16.51 283 q -74.44 0 -139.79 -28.34 t -114.48 -77.42 q -49.13 -49.08 -77.49 " +
        "-114.37 Q 120 554.58 120 480.13 q 0 -74.67 28.34 -140.41 28.34 -65.73 77.42 -114.36 49.08 -48.63 " +
        "114.37 -76.99 Q 405.42 120 479.87 120 q 74.67 0 140.41 28.34 65.73 28.34 114.36 76.92 48.63 48.58 " +
        "76.99 114.26 Q 840 405.19 840 479.87 q 0 74.44 -28.34 139.79 t -76.92 114.48 q -48.58 49.13 -114.26 " +
        "77.49 Q 554.81 840 480.13 840 Z m -.13 -30.77 q 137.38 0 233.31 -96.04 95.92 -96.04 95.92 -233.19 0 " +
        "-137.38 -95.92 -233.31 -95.93 -95.92 -233.31 -95.92 -137.15 0 -233.19 95.92 -96.04 95.93 -96.04 " +
        "233.31 0 137.15 96.04 233.19 96.04 96.04 233.19 96.04 Z M 480 480 Z",
    // Material Symbols: check_circle.
    "morphe_music_crossfade_about_best" to 
        "M 421 635.08 677.08 379 l -23.7 -23.46 L 421 588.69 304.08 471.77 l -22.7 23.46 L 421 635.08 Z M " +
        "480.13 840 q -74.44 0 -139.79 -28.34 t -114.48 -77.42 q -49.13 -49.08 -77.49 -114.37 Q 120 554.58 " +
        "120 480.13 q 0 -74.67 28.34 -140.41 28.34 -65.73 77.42 -114.36 49.08 -48.63 114.37 -76.99 Q 405.42 " +
        "120 479.87 120 q 74.67 0 140.41 28.34 65.73 28.34 114.36 76.92 48.63 48.58 76.99 114.26 Q 840 " +
        "405.19 840 479.87 q 0 74.44 -28.34 139.79 t -76.92 114.48 q -48.58 49.13 -114.26 77.49 Q 554.81 840 " +
        "480.13 840 Z m -.13 -30.77 q 137.38 0 233.31 -96.04 95.92 -96.04 95.92 -233.19 0 -137.38 -95.92 " +
        "-233.31 -95.93 -95.92 -233.31 -95.92 -137.15 0 -233.19 95.92 -96.04 95.93 -96.04 233.31 0 137.15 " +
        "96.04 233.19 96.04 96.04 233.19 96.04 Z M 480 480 Z",
    // Material Symbols: warning.
    "morphe_music_crossfade_about_quirks" to 
        "M 109.23 800 480 160 l 370.77 640 H 109.23 Z m 53.23 -30.77 h 635.08 L 480 221.54 162.46 769.23 Z m " +
        "319.42 -63.15 q 8.58 0 14.2 -5.81 5.61 -5.8 5.61 -14.38 0 -8.58 -5.8 -14.2 -5.81 -5.61 -14.39 -5.61 " +
        "-8.58 0 -14.19 5.8 -5.62 5.81 -5.62 14.39 0 8.58 5.81 14.19 5.8 5.62 14.38 5.62 Z m -15.57 -84.85 h " +
        "30.77 v -211.69 h -30.77 v 211.69 Z M 480 495.38 Z",
    // Material Symbols: bug_report.
    "morphe_music_crossfade_about_known" to 
        "M 480.07 769.23 q 68.85 0 117.55 -48.47 48.69 -48.46 48.69 -117.61 V 440 q 0 -69.14 -48.76 -117.61 " +
        "t -117.62 -48.47 q -68.85 0 -117.55 48.47 -48.69 48.47 -48.69 117.61 v 163.15 q 0 69.15 48.76 " +
        "117.61 48.76 48.47 117.62 48.47 Z M 412.31 620 h 135.38 v -30.77 H 412.31 V 620 Z m 0 -166.08 h " +
        "135.38 v -30.77 H 412.31 v 30.77 Z M 480 521.69 h .12 -.12 .12 -.12 .12 -.12 .12 -.12 Z M 480 800 q " +
        "-54.23 0 -100.23 -26.38 -46 -26.39 -70.69 -73.62 H 200 v -30.77 h 93.54 q -10.08 -32.15 -10.46 " +
        "-65.45 -.39 -33.29 -.39 -66.7 H 200 v -30.77 h 82.69 q 0 -34.39 -.27 -69.04 -.27 -34.65 12.35 -66.5 " +
        "H 200 V 340 h 110.77 q 15.54 -28.77 39.69 -49.38 24.16 -20.62 53.69 -33.08 l -77.77 -76.77 20 " +
        "-19.23 87.85 87.84 q 23.64 -6.92 47.01 -6.92 23.38 0 46.76 6.92 l 88.62 -87.84 20 19.23 -76.77 " +
        "76.77 q 29.53 12.46 52.33 33.54 22.8 21.08 38.51 48.92 H 760 v 30.77 h -94.77 q 13.62 31.85 12.73 " +
        "66.5 -.88 34.65 -.88 69.04 H 760 v 30.77 h -82.92 q 0 33.41 -.27 66.7 -.27 33.3 -10.35 65.45 H 760 " +
        "V 700 H 651.15 q -24.46 48.23 -70.47 74.12 Q 534.66 800 480 800 Z",
    "morphe_music_crossfade_about_unsupported" to "revanced_hide_action_button_disabled",
    // Material Symbols: attribution.
    "morphe_music_crossfade_about_credit" to 
        "M 445.23 719.92 h 69.54 v -164.61 h 52.08 v -156.08 q 0 -18.61 -18.7 -28.96 -18.69 -10.35 -68.15 " +
        "-10.35 -49.46 0 -68.15 10.35 -18.7 10.35 -18.7 28.96 v 156.19 h 52.08 v 164.5 Z M 479.76 840 q " +
        "-74.53 0 -140.11 -27.8 -65.59 -27.8 -114.82 -77.03 -49.23 -49.23 -77.03 -114.82 Q 120 554.77 120 " +
        "480.24 q 0 -75.13 27.92 -140.76 27.93 -65.63 76.93 -114.63 49 -49 114.77 -76.93 Q 405.4 120 479.75 " +
        "120 q 74.96 0 140.68 27.92 65.72 27.93 114.72 76.93 49 49 76.93 114.63 Q 840 405.11 840 480.24 q 0 " +
        "74.53 -27.92 140.22 -27.93 65.69 -76.93 114.69 -49 49 -114.63 76.93 Q 554.89 840 479.76 840 Z m .24 " +
        "-30.77 q 138.08 0 233.65 -95.58 95.58 -95.57 95.58 -233.65 t -95.58 -233.65 Q 618.08 150.77 480 " +
        "150.77 t -233.65 95.58 Q 150.77 341.92 150.77 480 t 95.58 233.65 q 95.57 95.58 233.65 95.58 Z m .14 " +
        "-479.85 q 18.64 0 31.64 -13.13 12.99 -13.14 12.99 -31.78 t -13.14 -31.63 q -13.13 -12.99 -31.77 " +
        "-12.99 t -31.64 13.13 q -12.99 13.14 -12.99 31.78 t 13.14 31.63 q 13.13 12.99 31.77 12.99 Z M 480 " +
        "480 Z",
    // Material Symbols: speed.
    "morphe_music_playback_speed" to 
        "M 425.46 614.62 q 17.62 18 49.58 15.73 31.96 -2.27 45.81 -23.27 l 206.77 -294.39 -294.24 206.69 q " +
        "-21.53 14.62 -23.53 45.93 -2 31.31 15.61 49.31 Z m 53.31 -414.39 q 54.69 0 103.61 14.65 48.93 14.66 " +
        "97.47 47.35 L 654 282.31 q -40.38 -26.16 -85.73 -38.73 Q 522.92 231 478.96 231 q -136.84 0 -232.51 " +
        "96.64 -95.68 96.64 -95.68 234.1 0 43.41 11.73 86.72 t 34.17 80.77 h 564.18 q 22.77 -36.77 34.61 " +
        "-81.31 11.85 -44.54 11.85 -89 0 -38.92 -11.35 -85.5 -11.34 -46.57 -37.96 -84.5 l 20.54 -25.84 q " +
        "33.38 53.69 45.84 99.8 12.47 46.12 13.7 93.89 .46 52.31 -11.23 97.61 -11.7 45.31 -36.39 89.54 -5.84 " +
        "9.93 -12.81 13 -6.96 3.08 -18.5 3.08 h -561 q -8.64 0 -17.01 -5.04 -8.37 -5.04 -13.29 -14.11 Q 148 " +
        "705.15 134 661.42 q -14 -43.73 -14 -99.73 0 -73.77 27.98 -139.47 27.98 -65.71 76.27 -114.92 48.29 " +
        "-49.22 114.05 -78.15 65.75 -28.92 140.47 -28.92 Z m -5.15 287.15 Z",
    // Material Symbols: music_note.
    "morphe_music_playback_speed_change_pitch" to 
        "M 399.15 792.31 q -48.03 0 -81.71 -33.68 -33.67 -33.67 -33.67 -81.71 0 -48.04 33.67 -81.71 33.68 " +
        "-33.67 81.71 -33.67 24.93 0 47.04 9.15 22.12 9.16 37.58 27 v -430 h 192.46 v 89.62 H 514.54 v " +
        "419.61 q 0 48.04 -33.67 81.71 -33.68 33.68 -81.72 33.68 Z",
    // Material Symbols: thumb_down.
    "revanced_ryd_enabled" to 
        "M 262.65 192.31 H 666 v 436.61 L 415.69 880 l -12.09 -8.81 q -5.22 -4.88 -8.22 -11.96 -3 -7.08 -3 " +
        "-15.46 v -3.85 l 41.16 -211 H 136.85 q -21.39 0 -38.39 -17 t -17 -38.38 v -50.36 q 0 -5.56 -.34 " +
        "-11.91 -.35 -6.35 1.88 -11.81 l 112.15 -262.31 q 7.34 -18.94 27.29 -31.89 t 40.21 -12.95 Z m 372.58 " +
        "30.77 H 256.69 q -8.46 0 -17.31 4.61 -8.84 4.62 -13.46 15.39 l -113.69 269 v 61.46 q 0 10 6.92 " +
        "17.31 6.93 7.3 17.7 7.3 h 333.77 l -46.08 231.31 210.69 -214 v -392.38 Z m 0 392.38 v -392.38 " +
        "392.38 Z M 666 628.92 v -30.77 h 143 v -375.07 H 666 v -30.77 h 173.77 v 436.61 H 666 Z",
    // Material Symbols: percent.
    "revanced_ryd_dislike_percentage" to 
        "M 308.31 416.15 q -45 0 -76.66 -31.81 -31.65 -31.8 -31.65 -76.8 t 31.81 -76.66 q 31.81 -31.65 76.81 " +
        "-31.65 t 76.65 31.81 q 31.65 31.81 31.65 76.81 t -31.81 76.65 q -31.81 31.65 -76.8 31.65 Z m -.01 " +
        "-30.77 q 33.01 0 55.43 -22.26 t 22.42 -55.26 q 0 -33.01 -22.26 -55.44 Q 341.63 230 308.62 230 q -33 " +
        "0 -55.43 22.26 -22.42 22.26 -22.42 55.27 0 33.01 22.26 55.43 t 55.27 22.42 Z M 652.15 760 q -45 0 " +
        "-76.65 -31.81 -31.65 -31.81 -31.65 -76.81 t 31.81 -76.65 q 31.8 -31.65 76.8 -31.65 t 76.66 31.81 q " +
        "31.65 31.81 31.65 76.8 0 45 -31.81 76.66 Q 697.15 760 652.15 760 Z m -.01 -30.77 q 33.01 0 55.44 " +
        "-22.26 Q 730 684.71 730 651.7 q 0 -33.01 -22.26 -55.43 t -55.27 -22.42 q -33.01 0 -55.43 22.26 t " +
        "-22.42 55.27 q 0 33 22.26 55.43 22.26 22.42 55.26 22.42 Z m -423.22 23.08 -21.23 -21.23 524.16 " +
        "-524.16 21.23 21.23 -524.16 524.16 Z",
    // Material Symbols: density_small.
    "revanced_ryd_compact_layout" to 
        "M 160 840 v -30.77 h 640 V 840 H 160 Z m 0 -230.08 v -30.77 h 640 v 30.77 H 160 Z m 0 -229.07 v " +
        "-30.77 h 640 v 30.77 H 160 Z m 0 -230.08 V 120 h 640 v 30.77 H 160 Z",
    "revanced_ryd_estimated_like" to "revanced_replace_action_button_like",
    "morphe_spoof_installer" to "settings_header_downloads_and_storage",
    // Material Symbols: wifi.
    "morphe_spoof_wifi" to
        "M 480 813.77 q -22.92 0 -39.92 -16.62 -17 -16.61 -17 -40.3 0 -22.93 17 -39.93 t 39.92 -17 q 22.92 0 " +
        "39.92 17 t 17 39.93 q 0 23.69 -17 40.3 -17 16.62 -39.92 16.62 Z M 262.77 608.54 l -30.69 -30.69 " +
        "q 50 -50.39 113.73 -77.54 63.73 -27.16 134.19 -27.16 t 134.19 27.16 q 63.73 27.15 113.73 77.54 " +
        "l -30.69 30.69 q -43.92 -43.92 -99.92 -68.11 -56 -24.2 -117.31 -24.2 t -117.31 24.2 q -56 24.19 " +
        "-99.92 68.11 Z M 109.38 455.15 l -30.69 -30.69 q 80.16 -81.84 183.77 -126.41 103.62 -44.59 217.54 " +
        "-44.59 t 217.54 44.59 q 103.61 44.57 183.77 126.41 l -30.69 30.69 q -73.85 -74.38 -169.08 -115.5 " +
        "Q 586.31 318.54 480 318.54 t -201.54 41.11 q -95.23 41.12 -169.08 115.5 Z",
    // Material Symbols: wifi_off.
    "revanced_ryd_toast_on_connection_error" to 
        "M 803.46 848.69 463.31 507.77 q -64 3.77 -121.81 31.23 t -97.96 70.15 l -30.69 -30.69 q 40.84 " +
        "-41.61 94.19 -71.54 53.34 -29.92 116.81 -39.61 L 266.69 310.92 q -47.77 18.39 -99.77 53.73 -52 " +
        "35.35 -92.38 74.73 l -29.92 -30.69 q 42.15 -42.38 91.61 -77.84 49.46 -35.47 94.77 -55.39 l -95.08 " +
        "-95.08 22.23 -22.23 668.31 668.31 -23 22.23 Z M 480 813.77 q -22.92 0 -39.92 -16.62 -17 -16.61 -17 " +
        "-40.3 0 -22.93 17 -39.93 t 39.92 -17 q 22.92 0 39.92 17 t 17 39.93 q 0 23.69 -17 40.3 -17 16.62 " +
        "-39.92 16.62 Z m 241.85 -211.54 q -17.62 -16.61 -31.54 -27.27 -13.93 -10.65 -35.93 -21.19 L 586 " +
        "484.61 q 39.62 5.08 80.58 29 40.96 23.93 80.57 63.31 l -25.3 25.31 Z m 163.61 -162.85 q -81.84 " +
        "-80.15 -184.81 -126.69 Q 597.69 266.15 480 266.15 q -28.54 0 -56 2.97 -27.46 2.96 -45.85 7.88 l " +
        "-38.38 -37.62 q 26.31 -8.3 61.27 -13.07 34.96 -4.77 78.96 -4.77 128.46 0 240.04 50.31 111.58 50.3 " +
        "196.88 136.84 l -31.46 30.69 Z",
    "revanced_ryd_attribution" to "morphe_music_lyrics_hide_info",
    // Material Symbols: badge.
    "revanced_return_youtube_username_display_format" to 
        "M 175.38 840 q -23.05 0 -39.22 -16.16 Q 120 807.67 120 784.62 v -409.24 q 0 -23.05 16.16 -39.22 Q " +
        "152.33 320 175.38 320 h 238.47 v -169.23 q 0 -12.29 9.26 -21.53 9.26 -9.24 21.99 -9.24 h 70.02 q " +
        "12.73 0 21.88 9.24 9.15 9.24 9.15 21.53 V 320 h 238.47 q 23.05 0 39.22 16.16 Q 840 352.33 840 " +
        "375.38 v 409.24 q 0 23.05 -16.16 39.22 Q 807.67 840 784.62 840 H 175.38 Z m 0 -30.77 h 609.24 q " +
        "10.76 0 17.69 -6.92 6.92 -6.93 6.92 -17.69 v -409.24 q 0 -10.76 -6.92 -17.69 -6.93 -6.92 -17.69 " +
        "-6.92 H 546.15 v 44.61 q 0 14.16 -9.15 22.47 -9.15 8.3 -22.03 8.3 h -69.94 q -12.88 0 -22.03 -8.3 " +
        "-9.15 -8.31 -9.15 -22.47 v -44.61 H 175.38 q -10.76 0 -17.69 6.92 -6.92 6.93 -6.92 17.69 v 409.24 q " +
        "0 10.76 6.92 17.69 6.93 6.92 17.69 6.92 Z m 73.54 -115.46 h 214.39 v -4 q 0 -14.15 -7.08 -25.46 T " +
        "437.46 648 q -25.08 -9.46 -43.84 -12.96 -18.77 -3.5 -36.54 -3.5 -18.23 0 -38.58 4.11 -20.35 4.12 " +
        "-42.73 12.35 -12.69 5 -19.77 16.31 -7.08 11.31 -7.08 25.46 v 4 Z m 314.46 -64.69 H 728 v -30.77 H " +
        "563.38 v 30.77 Z m -205.94 -30.77 q 18.25 0 31.33 -13.44 13.08 -13.45 13.08 -31.72 t -13.08 -31.71 " +
        "Q 375.69 508 357.44 508 t -31.69 13.41 q -13.44 13.41 -13.44 32.13 0 17.88 13.44 31.33 13.44 13.44 " +
        "31.69 13.44 Z m 205.94 -61.46 H 728 v -30.77 H 563.38 v 30.77 Z M 444.62 395.38 h 70.76 v -244.61 h " +
        "-70.76 v 244.61 Z M 480 580 Z",
    "revanced_return_youtube_username_youtube_data_api_v3_developer_key" to "morphe_music_lyrics_transcribe_key",
    "revanced_return_youtube_username_youtube_data_api_v3_about" to "morphe_music_lyrics_hide_info",
    "sb_about_api" to "morphe_music_lyrics_hide_info",
    // Material Symbols: hearing.
    "morphe_music_listenbrainz_enabled" to 
        "M 684.15 859.77 q -51.61 0 -88.23 -30.23 -36.61 -30.23 -55.84 -82 -16.93 -44.08 -38.35 -72.19 " +
        "-21.42 -28.12 -74.65 -71.12 -62.93 -49.92 -92.31 -108.77 -29.39 -58.84 -29.39 -137.15 0 -111.54 " +
        "72.54 -184.19 72.54 -72.66 184.08 -72.66 105.69 0 177.42 64.66 71.73 64.65 79.81 166.34 h -30.77 q " +
        "-8.08 -88 -71.65 -144.11 -63.58 -56.12 -154.81 -56.12 -95.38 0 -160.62 65.35 -65.23 65.34 -65.23 " +
        "160.73 0 72.77 32.23 129.88 32.24 57.12 90.31 101.5 Q 500 621 523.12 652.31 q 23.11 31.31 44.11 " +
        "80.54 18.54 44.3 46.81 70.23 Q 642.31 829 684.15 829 q 36.54 0 64.73 -23.23 28.2 -23.23 37.81 " +
        "-58.23 H 819 q -9.62 48.46 -46.85 80.34 -37.23 31.89 -88 31.89 Z M 245.92 634.92 q -50.07 -56.84 " +
        "-77.61 -128.04 -27.54 -71.19 -27.54 -150.26 0 -78.85 27.19 -151.43 27.19 -72.57 77.96 -128.19 l " +
        "22.7 19.23 Q 221.23 150 196.38 216.19 q -24.84 66.19 -24.84 140.43 0 72.46 25.34 138.65 25.35 66.19 " +
        "71.74 120.19 l -22.7 19.46 Z M 562 439.77 q -34.38 0 -57.92 -23.54 t -23.54 -57.92 q 0 -34.39 23.54 " +
        "-58.54 T 562 275.62 q 34.38 0 58.15 24.15 23.77 24.15 23.77 58.54 0 34.38 -23.77 57.92 T 562 439.77 " +
        "Z",
    // Material Symbols: account_circle.
    "morphe_music_listenbrainz_account" to 
        "M 242 708.85 q 56.85 -38.62 113.46 -60.58 56.62 -21.96 124.54 -21.96 67.92 0 124.65 21.96 56.73 " +
        "21.96 113.58 60.58 43.23 -47.08 67.12 -104.45 23.88 -57.38 23.88 -124.4 0 -138.08 -95.58 -233.65 " +
        "-95.57 -95.58 -233.65 -95.58 t -233.65 95.58 Q 150.77 341.92 150.77 480 q 0 67.02 24 124.4 24 57.37 " +
        "67.23 104.45 Z m 237.75 -213.47 q -50.06 0 -84.17 -34.36 -34.12 -34.36 -34.12 -84.42 t 34.36 -84.18 " +
        "q 34.37 -34.11 84.43 -34.11 50.06 0 84.17 34.36 34.12 34.36 34.12 84.42 t -34.36 84.18 q -34.37 " +
        "34.11 -84.43 34.11 Z m .72 344.62 q -75.55 0 -141.02 -28.04 -65.47 -28.04 -114.42 -77.15 -48.95 " +
        "-49.12 -76.99 -114.19 Q 120 555.54 120 480.12 q 0 -75.43 28.04 -140.62 t 77.15 -114.31 q 49.12 " +
        "-49.11 114.19 -77.15 Q 404.46 120 479.88 120 q 75.43 0 140.62 28.04 t 114.31 77.15 q 49.11 49.12 " +
        "77.15 114.34 28.04 65.23 28.04 140 0 75.55 -28.04 141.02 -28.04 65.47 -77.15 114.42 -49.12 48.95 " +
        "-114.34 76.99 -65.23 28.04 -140 28.04 Z m -.47 -30.77 q 56.54 0 112.5 -19.46 t 100.81 -58.69 q " +
        "-44.85 -34.46 -99 -54.23 -54.16 -19.77 -114.31 -19.77 -60.15 0 -114.69 19.38 -54.54 19.39 -97.85 " +
        "54.62 44.08 39.23 100.04 58.69 55.96 19.46 112.5 19.46 Z m .11 -344.61 q 37.74 0 62.7 -25.07 t " +
        "24.96 -62.81 q 0 -37.74 -25.07 -62.7 t -62.81 -24.96 q -37.74 0 -62.7 25.07 -24.96 25.06 -24.96 " +
        "62.8 0 37.74 25.07 62.7 25.07 24.97 62.81 24.97 Z m -.11 -87.77 Z m 0 356.3 Z",
    // Material Symbols: play_circle.
    "morphe_music_listenbrainz_now_playing" to 
        "m 401.46 618.46 217 -138.46 -217 -138.46 v 276.92 Z M 480.13 840 q -74.44 0 -139.79 -28.34 t " +
        "-114.48 -77.42 q -49.13 -49.08 -77.49 -114.37 Q 120 554.58 120 480.13 q 0 -74.67 28.34 -140.41 " +
        "28.34 -65.73 77.42 -114.36 49.08 -48.63 114.37 -76.99 Q 405.42 120 479.87 120 q 74.67 0 140.41 " +
        "28.34 65.73 28.34 114.36 76.92 48.63 48.58 76.99 114.26 Q 840 405.19 840 479.87 q 0 74.44 -28.34 " +
        "139.79 t -76.92 114.48 q -48.58 49.13 -114.26 77.49 Q 554.81 840 480.13 840 Z m -.13 -30.77 q " +
        "137.38 0 233.31 -96.04 95.92 -96.04 95.92 -233.19 0 -137.38 -95.92 -233.31 -95.93 -95.92 -233.31 " +
        "-95.92 -137.15 0 -233.19 95.92 -96.04 95.93 -96.04 233.31 0 137.15 96.04 233.19 96.04 96.04 233.19 " +
        "96.04 Z M 480 480 Z",
    // Material Symbols: hourglass_bottom.
    "morphe_music_listenbrainz_min_song_duration" to 
        "M 480 449.54 q 72.77 0 123.15 -51.54 50.39 -51.54 50.39 -124.31 v -122.92 H 306.46 v 122.92 q 0 " +
        "72.77 50.39 124.31 50.38 51.54 123.15 51.54 Z M 200 840 v -30.77 h 75.69 v -123.15 q 0 -79.46 50.77 " +
        "-138.62 50.77 -59.15 129.08 -67.46 -78.31 -9.31 -129.08 -68.85 -50.77 -59.53 -50.77 -137.46 v " +
        "-122.92 H 200 V 120 h 560 v 30.77 h -75.69 v 122.92 q 0 77.93 -50.77 137.46 -50.77 59.54 -129.08 " +
        "68.85 78.31 8.31 129.08 67.46 50.77 59.16 50.77 138.62 v 123.15 H 760 V 840 H 200 Z",
    "morphe_music_listenbrainz_delay_percent" to "revanced_ryd_dislike_percentage",
    "morphe_music_listenbrainz_delay_seconds" to "morphe_music_fade_in_duration",
    // Material Symbols: radio.
    "morphe_music_lastfm_enabled" to 
        "M 175.38 840 q -23.05 0 -39.22 -16.16 Q 120 807.67 120 784.62 v -444.85 q 0 -25.85 17.69 -45.81 t " +
        "42.31 -29.5 l 411.38 -166.15 L 601.92 126 219.85 280 h 564.77 q 23.05 0 39.22 16.16 Q 840 312.33 " +
        "840 335.38 v 449.24 q 0 23.05 -16.16 39.22 Q 807.67 840 784.62 840 H 175.38 Z m 0 -30.77 h 609.24 q " +
        "9.23 0 16.92 -7.69 7.69 -7.69 7.69 -16.92 v -287.7 H 150.77 v 287.7 q 0 9.23 7.69 16.92 7.69 7.69 " +
        "16.92 7.69 Z m 138.51 -75.31 q 34.57 0 58.73 -24.42 24.15 -24.42 24.15 -59 t -24.42 -58.73 q -24.43 " +
        "-24.15 -59 -24.15 -34.58 0 -58.73 24.42 -24.16 24.42 -24.16 59 t 24.43 58.73 q 24.42 24.15 59 24.15 " +
        "Z M 150.77 466.15 h 518.46 v -64.61 H 700 v 64.61 h 109.23 v -130.77 q 0 -9.23 -7.69 -16.92 -7.69 " +
        "-7.69 -16.92 -7.69 H 175.38 q -9.23 0 -16.92 7.69 -7.69 7.69 -7.69 16.92 v 130.77 Z m 0 343.08 v " +
        "-312.31 312.31 Z",
    "morphe_music_lastfm_account" to "morphe_music_listenbrainz_account",
    "morphe_music_lastfm_now_playing" to "morphe_music_listenbrainz_now_playing",
    // Material Symbols: favorite.
    "morphe_music_lastfm_love_on_like" to 
        "m 480 785.92 -22.54 -20.84 q -100.38 -91.74 -165.65 -157.56 -65.27 -65.83 -103.58 -115.94 -38.31 " +
        "-50.12 -53.27 -90.25 T 120 321.62 q 0 -74.44 50.5 -125.03 T 295.38 146 q 54.7 0 101.66 29.31 Q 444 " +
        "204.62 480 261 q 38.92 -57.85 84.66 -86.42 Q 610.39 146 664.62 146 q 74.38 0 124.88 50.59 T 840 " +
        "321.62 q 0 39.58 -14.96 79.71 -14.96 40.13 -53.18 90.08 -38.22 49.95 -103.58 115.94 T 502.54 765.08 " +
        "L 480 785.92 Z m 0 -41.3 q 98.2 -89.58 161.62 -153.47 63.43 -63.89 100.79 -111.67 37.36 -47.79 " +
        "52.09 -84.74 14.73 -36.94 14.73 -72.98 0 -62.3 -41.23 -103.64 -41.23 -41.35 -103.16 -41.35 -50.75 0 " +
        "-92.68 29.58 -41.93 29.57 -78.93 91.96 h -26.69 q -37.54 -62.16 -79.45 -91.85 -41.91 -29.69 -91.93 " +
        "-29.69 -61.16 0 -102.78 41.35 -41.61 41.34 -41.61 104.07 0 35.82 14.85 72.81 14.86 36.99 51.7 84.76 " +
        "36.83 47.78 100.91 111.47 T 480 744.62 Z m 0 -283.93 Z",
    "morphe_music_lastfm_min_song_duration" to "morphe_music_listenbrainz_min_song_duration",
    "morphe_music_lastfm_delay_percent" to "revanced_ryd_dislike_percentage",
    "morphe_music_lastfm_delay_seconds" to "morphe_music_fade_in_duration",
    // Material Symbols: cleaning_services.
    "morphe_music_scrobbling_metadata_cleanup" to 
        "M 160 880 v -239.23 q 0 -71.51 50.4 -121.91 50.4 -50.4 121.91 -50.4 h 60.77 v -332.31 q 0 -22.56 " +
        "16.08 -39.36 Q 425.25 80 447.69 80 h 64.62 q 22.44 0 38.53 16.79 16.08 16.8 16.08 39.36 v 332.31 h " +
        "60 q 71.83 0 122.46 50.4 Q 800 569.26 800 640.77 V 880 H 160 Z m 30.77 -30.77 h 121.92 v -145.38 q " +
        "0 -6.54 4.48 -10.97 4.48 -4.42 11.11 -4.42 5.87 0 10.53 4.42 4.65 4.43 4.65 10.97 v 145.38 h 121.16 " +
        "v -145.38 q 0 -6.54 4.48 -10.97 4.49 -4.42 11.12 -4.42 6.63 0 10.9 4.42 4.26 4.43 4.26 10.97 v " +
        "145.38 h 121.93 v -145.38 q 0 -6.54 4.48 -10.97 4.48 -4.42 11.1 -4.42 5.88 0 10.53 4.42 4.66 4.43 " +
        "4.66 10.97 v 145.38 h 121.15 v -208.46 q 0 -59.62 -41.51 -100.58 -41.5 -40.96 -100.8 -40.96 H " +
        "332.31 q -58.98 0 -100.26 41.28 -41.28 41.28 -41.28 100.26 v 208.46 Z m 345.38 -380.77 v -332.31 q " +
        "0 -10.77 -6.92 -18.07 -6.92 -7.31 -16.92 -7.31 h -64.62 q -10 0 -16.92 7.31 -6.92 7.3 -6.92 18.07 v " +
        "332.31 h 112.3 Z m 0 0 h -112.3 H 536.15 Z",
    "morphe_music_scrobbling_custom_regex" to "morphe_music_lyrics_custom_regex",
    "morphe_music_scrobbling_parse_title" to "morphe_music_lyrics_show_romanize_button",
    // Material Symbols: album.
    "morphe_music_scrobbling_guess_album" to 
        "M 480 612.46 q 56.15 0 95.77 -38.27 39.61 -38.27 39.61 -94.19 0 -56.38 -39.5 -95.88 -39.5 -39.5 " +
        "-95.88 -39.5 -55.92 0 -94.19 39.61 -38.27 39.62 -38.27 95.77 0 55.92 38.27 94.19 38.27 38.27 94.19 " +
        "38.27 Z m 0 -92.46 q -17 0 -28.5 -11.5 T 440 480 q 0 -17 11.5 -28.5 T 480 440 q 17 0 28.5 11.5 T " +
        "520 480 q 0 17 -11.5 28.5 T 480 520 Z m .13 320 q -74.44 0 -139.79 -28.34 t -114.48 -77.42 q -49.13 " +
        "-49.08 -77.49 -114.37 Q 120 554.58 120 480.13 q 0 -74.67 28.34 -140.41 28.34 -65.73 77.42 -114.36 " +
        "49.08 -48.63 114.37 -76.99 Q 405.42 120 479.87 120 q 74.67 0 140.41 28.34 65.73 28.34 114.36 76.92 " +
        "48.63 48.58 76.99 114.26 Q 840 405.19 840 479.87 q 0 74.44 -28.34 139.79 t -76.92 114.48 q -48.58 " +
        "49.13 -114.26 77.49 Q 554.81 840 480.13 840 Z m -.13 -30.77 q 137.38 0 233.31 -96.04 95.92 -96.04 " +
        "95.92 -233.19 0 -137.38 -95.92 -233.31 -95.93 -95.92 -233.31 -95.92 -137.15 0 -233.19 95.92 -96.04 " +
        "95.93 -96.04 233.31 0 137.15 96.04 233.19 96.04 96.04 233.19 96.04 Z M 480 480 Z",
    "morphe_music_scrobbling_about" to "morphe_music_lyrics_hide_info",
    // modified by lavinhoque33, 2026-12-02: Discord Rich Presence rows reuse the scrobbling icons.
    "morphe_music_discord_rpc_enabled" to "morphe_music_listenbrainz_enabled",
    "morphe_music_discord_rpc_account" to "morphe_music_listenbrainz_account",
    "morphe_music_discord_rpc_show_timestamps" to "morphe_music_fade_in_duration",
    "morphe_music_discord_rpc_show_album" to "morphe_music_scrobbling_guess_album",
    "morphe_music_discord_rpc_show_buttons" to "revanced_hide_cast_button",
    "morphe_music_discord_rpc_hide_when_paused" to "morphe_music_listenbrainz_now_playing",
    "morphe_music_discord_rpc_metadata_cleanup" to "morphe_music_scrobbling_metadata_cleanup",
    "morphe_music_discord_rpc_activity_name" to "morphe_music_lyrics_show_romanize_button",
    "morphe_music_discord_rpc_details_template" to "morphe_music_lyrics_custom_regex",
    "morphe_music_discord_rpc_state_template" to "morphe_music_lyrics_custom_regex",
    "morphe_music_discord_rpc_button_label" to "morphe_music_lyrics_custom_regex",
    "morphe_music_discord_rpc_about" to "morphe_music_lyrics_hide_info",
    "morphe_music_play_album_songs" to "morphe_music_scrobbling_guess_album",
    "revanced_app_info" to "morphe_music_lyrics_hide_info",
    // Material Symbols: extension.
    "morphe_custom_branding_apply_to_rvx_settings" to 
        "M 359.85 800 H 190.77 q -12.29 0 -21.53 -9.24 -9.24 -9.24 -9.24 -21.53 v -169.08 q 32.46 -11.92 " +
        "53.19 -39.5 20.73 -27.57 20.73 -62.11 t -20.73 -61.73 q -20.73 -27.19 -53.19 -39.89 v -169.07 q 0 " +
        "-12.29 9.24 -21.53 9.24 -9.24 21.53 -9.24 h 167.77 q 15.61 -33.08 42.58 -52.77 26.96 -19.7 61.19 " +
        "-19.7 t 61.19 19.7 q 26.96 19.69 42.58 52.77 h 166.07 q 12.29 0 21.53 9.24 9.24 9.24 9.24 21.53 v " +
        "166.07 q 33.08 15.62 52.04 43.43 18.96 27.8 18.96 62.03 0 34.24 -18.96 60.47 -18.96 26.23 -52.04 " +
        "41.84 v 167.54 q 0 12.29 -9.24 21.53 -9.24 9.24 -21.53 9.24 H 563.08 q -13.46 -34.92 -41.45 -54.42 " +
        "-27.99 -19.5 -60.35 -19.5 t -60.55 19.5 q -28.19 19.5 -40.88 54.42 Z m -169.08 -30.77 h 153.08 q " +
        "17.3 -37.15 49.25 -55.54 31.95 -18.38 68.39 -18.38 36.43 0 68.36 18.38 31.92 18.39 49.23 55.54 h " +
        "153.07 v -193.46 h 1.93 q 34.61 -4.62 51.84 -26.85 17.23 -22.23 17.23 -49.15 0 -26.92 -17.23 -49.54 " +
        "-17.23 -22.61 -51.84 -27.23 h -1.93 v -195.15 H 538.69 v -3.39 q -4.61 -34.61 -26.84 -51.84 -22.23 " +
        "-17.24 -49.54 -17.24 t -49.54 17.24 q -22.23 17.23 -26.85 51.84 v 3.39 H 190.77 v 150.77 q 35.07 " +
        "16.27 54.5 49.07 19.42 32.8 19.42 71.07 0 38.11 -19.5 71.06 t -54.42 48.64 v 150.77 Z m 271.92 " +
        "-269.46 Z",
    // Material Symbols: photo_size_select_large.
    "morphe_custom_branding_splash_animation_size" to 
        "M 215.38 800 q -22.25 0 -38.81 -16.57 Q 160 766.87 160 744.62 v -435 h 490.38 V 800 h -435 Z m " +
        "31.93 -72.23 H 568 L 459.31 583.23 l -83.59 113.92 -52.03 -70.61 -76.38 101.23 Z M 200 200 h -40 q " +
        "0 -15.9 12.05 -27.95 Q 184.1 160 200 160 v 40 Z m 110.38 0 v -40 h 40 v 40 h -40 Z M 460 200 v -40 " +
        "h 40 v 40 h -40 Z m 150.38 0 v -40 h 40 v 40 h -40 Z M 760 200 v -40 q 15.9 0 27.95 12.05 Q 800 " +
        "184.1 800 200 h -40 Z m 0 560 h 40 q 0 15.9 -12.05 27.95 Q 775.9 800 760 800 v -40 Z m 0 -110.38 v " +
        "-40 h 40 v 40 h -40 Z M 760 500 v -40 h 40 v 40 h -40 Z m 0 -150.38 v -40 h 40 v 40 h -40 Z",
    "morphe_custom_branding_splash_icon" to "morphe_custom_branding_icon",
    // Material Symbols: open_in_new.
    "morphe_custom_branding_use_as_system_splash" to 
        "M 215.38 800 q -23.05 0 -39.22 -16.16 Q 160 767.67 160 744.62 v -529.24 q 0 -23.05 16.16 -39.22 Q " +
        "192.33 160 215.38 160 h 224.39 v 30.77 H 215.38 q -9.23 0 -16.92 7.69 -7.69 7.69 -7.69 16.92 v " +
        "529.24 q 0 9.23 7.69 16.92 7.69 7.69 16.92 7.69 h 529.24 q 9.23 0 16.92 -7.69 7.69 -7.69 7.69 " +
        "-16.92 v -224.39 H 800 v 224.39 q 0 23.05 -16.16 39.22 Q 767.67 800 744.62 800 H 215.38 Z m 171.24 " +
        "-204.38 -22 -22.24 382.61 -382.61 H 541.31 V 160 H 800 v 258.69 h -30.77 V 213 L 386.62 595.62 Z",
    "morphe_dark_theme_custom_color" to "revanced_custom_navigation_bar_color_value",
    "morphe_music_download_method" to "morphe_music_jam_download",
    "morphe_music_download_quality" to "morphe_music_jam_download",
    "morphe_music_download_video_quality" to "morphe_music_jam_download",
    "morphe_music_downloaded_checkmarks" to "morphe_music_jam_download",
    "morphe_music_start_downloaded_in_audio" to "morphe_music_jam_download",
    "morphe_music_prefer_downloaded_song" to "morphe_music_jam_download",
    "morphe_music_save_download_segments" to "morphe_music_jam_download",
    "morphe_music_offline_mixes" to "morphe_music_jam_download",
    "morphe_music_open_downloads" to "morphe_music_jam_download",
    "morphe_music_export_device_files" to "revanced_hide_action_button_share",
    // Stream downloads: the trash icon of Delete playlist, as for Clear stored lyrics.
    "morphe_music_stream_downloads" to "revanced_hide_flyout_menu_delete_playlist",
    "morphe_music_android_auto_downloaded_playlists" to "morphe_music_jam_download",
    // Material Symbols: notifications.
    "morphe_notification_dot_color" to 
        "M 200 750.77 V 720 h 64.62 v -327.85 q 0 -78.48 49.11 -139.28 49.12 -60.79 126.27 -74.33 V 160 q 0 " +
        "-16.67 11.64 -28.33 Q 463.28 120 479.91 120 t 28.36 11.67 Q 520 143.33 520 160 v 18.92 q 77.15 " +
        "13.16 126.27 73.95 49.11 60.8 49.11 139.28 V 720 H 760 v 30.77 H 200 Z m 280 -287.39 Z m -.14 392 q " +
        "-26.71 0 -45.59 -18.98 -18.89 -18.98 -18.89 -45.63 h 129.24 q 0 26.85 -19.03 45.73 -19.02 18.88 " +
        "-45.73 18.88 Z M 295.38 720 h 369.24 v -327.85 q 0 -76.53 -54.04 -130.57 -54.04 -54.04 -130.58 " +
        "-54.04 -76.54 0 -130.58 54.04 -54.04 54.04 -54.04 130.57 V 720 Z",
    // Material Symbols: smart_display.
    "morphe_replace_music_with_youtube" to 
        "m 405.85 617 213.84 -138.23 -213.84 -137.46 V 617 Z M 175.38 760 q -23.05 0 -39.22 -16.16 Q 120 " +
        "727.67 120 704.62 v -449.24 q 0 -23.05 16.16 -39.22 Q 152.33 200 175.38 200 h 609.24 q 23.05 0 " +
        "39.22 16.16 Q 840 232.33 840 255.38 v 449.24 q 0 23.05 -16.16 39.22 Q 807.67 760 784.62 760 H " +
        "175.38 Z m 0 -30.77 h 609.24 q 9.23 0 16.92 -7.69 7.69 -7.69 7.69 -16.92 v -449.24 q 0 -9.23 -7.69 " +
        "-16.92 -7.69 -7.69 -16.92 -7.69 H 175.38 q -9.23 0 -16.92 7.69 -7.69 7.69 -7.69 16.92 v 449.24 q 0 " +
        "9.23 7.69 16.92 7.69 7.69 16.92 7.69 Z m -24.61 0 V 230.77 729.23 Z",
    "morphe_settings_name" to "morphe_music_lyrics_show_romanize_button",
    "morphe_skip_silence_minimum_pause" to "morphe_music_listenbrainz_min_song_duration",
    // Material Symbols: devices.
    "morphe_spoof_video_streams_client_type" to 
        "M 120 760 v -46.15 h 80 v -458.47 q 0 -22.25 16.57 -38.81 Q 233.13 200 255.38 200 H 800 v 30.77 H " +
        "255.38 q -10.76 0 -17.69 6.92 -6.92 6.93 -6.92 17.69 v 458.47 H 450 V 760 H 120 Z m 459.23 0 q " +
        "-11.77 0 -19.73 -7.96 -7.96 -7.96 -7.96 -19.73 v -387.69 q 0 -11.77 7.96 -19.74 7.96 -7.96 19.73 " +
        "-7.96 h 233.85 q 11.77 0 19.73 7.96 7.96 7.97 7.96 19.74 v 387.69 q 0 11.77 -7.96 19.73 -7.96 7.96 " +
        "-19.73 7.96 H 579.23 Z m 3.08 -46.15 H 810 v -366.16 H 582.31 v 366.16 Z m 0 0 H 810 582.31 Z",
    // Material Symbols: fingerprint.
    "morphe_spoof_video_streams_player_js_hash_value" to 
        "M 479.46 184.08 q 105.91 0 200.15 45.61 94.24 45.62 157.24 130.85 3 5 1.73 8.77 -1.27 3.77 -5.04 " +
        "6.77 -3 2.23 -7.85 1.93 -4.85 -.3 -8.15 -5.47 -58.23 -81.23 -147.78 -124.08 -89.55 -42.84 -190.3 " +
        "-42.84 -99.92 0 -188 43.73 T 144.92 372.54 q -4.77 5.77 -9.04 6 -4.26 .23 -8.26 -2.54 -2.85 -2 " +
        "-3.04 -6.12 -.2 -4.11 1.8 -7.34 62 -84.46 154.76 -131.46 92.76 -47 198.32 -47 Z m .04 94.46 q " +
        "133.65 0 230 89.28 t 96.35 219.64 q 0 45.9 -33.81 77.95 -33.82 32.05 -81.42 32.05 -47.47 0 -82.08 " +
        "-32.05 -34.62 -32.05 -34.62 -77.95 0 -37.46 -27.32 -63.08 -27.33 -25.61 -65.6 -25.61 -38.9 0 -66.8 " +
        "25.41 -27.89 25.41 -27.89 63.28 0 102.46 61.46 170.81 61.46 68.35 153.92 95.58 5.65 2.04 7.71 5.28 " +
        "2.06 3.25 1.06 7.63 -1.77 4.86 -5.15 7.62 -3.39 2.77 -9.16 .77 -99.92 -26 -165.65 -102.26 -65.73 " +
        "-76.27 -65.73 -185.43 0 -47 34.11 -78.61 34.12 -31.62 82.17 -31.62 47.29 0 80.96 31.62 33.68 31.61 " +
        "33.68 78.61 0 37.65 28.5 62.67 28.49 25.02 66.19 25.02 38.24 0 65.58 -25.23 27.35 -25.23 27.35 " +
        "-62.46 0 -121.11 -89.43 -203.51 -89.42 -82.41 -214.27 -82.41 -124.84 0 -214.03 82.25 -89.2 82.25 " +
        "-89.2 203.67 0 24.39 6.27 61.92 6.27 37.54 22.73 86.54 2 5 .39 7.89 -1.62 2.88 -6.15 5.65 -4.77 2 " +
        "-8.89 .57 -4.11 -1.44 -6.11 -6.34 -14.54 -41.07 -22.04 -79.04 -7.5 -37.96 -7.5 -77.19 0 -129.67 " +
        "96.1 -219.3 96.11 -89.62 228.32 -89.62 Z m 1.5 -193.92 q 63.22 0 123.98 15.23 60.77 15.23 116.87 45 " +
        "5.77 2.77 7.03 7.15 1.27 4.38 -.73 8.15 -2 3 -5.88 5 -3.89 2 -8.12 0 -53.46 -30.07 -112.67 -44.42 " +
        "-59.21 -14.35 -120.85 -14.35 -60.86 0 -119.09 15.27 -58.23 15.27 -113 43.5 -2.69 .47 -6.35 -.65 " +
        "-3.65 -1.12 -4.88 -4.12 -1.23 -2.76 -1.23 -7.15 0 -4.38 3 -6.38 55.46 -31 117.19 -46.62 Q 418 84.62 " +
        "481 84.62 Z m .04 293.38 q 90.42 0 155.38 60.62 64.96 60.61 64.96 148.84 0 5.23 -2.76 8 -2.77 2.77 " +
        "-8 2.77 -3.47 0 -7.24 -2.77 -3.76 -2.77 -3.76 -8 0 -79.46 -58.56 -133.69 -58.56 -54.23 -140.04 " +
        "-54.23 -81.48 0 -139.83 54.23 Q 282.85 508 282.85 587.4 q 0 84.29 29.5 142.75 29.5 58.47 85.19 " +
        "118.32 4.77 4.91 3.5 9.18 -1.27 4.27 -3.5 6.5 -2.77 2.77 -7.27 3.5 t -8.5 -3.5 q -56.46 -60 -88.58 " +
        "-125.61 -32.11 -65.62 -32.11 -151.1 0 -88.21 64.76 -148.82 Q 390.61 378 481.04 378 Z m -1.97 198.46 " +
        "q 5.16 0 8.05 3.16 2.88 3.15 2.88 7.84 0 80.29 57.58 131.61 57.57 51.31 134.8 51.31 10.31 0 21.7 -1 " +
        "11.38 -1 22.84 -3 3.46 -.23 6.46 1.5 3 1.74 4 6.43 1.77 4.4 -.88 7.51 -2.65 3.1 -7.65 4.1 -11.08 " +
        "3.46 -23.81 4.73 -12.73 1.27 -22.66 1.27 -86.46 0 -150.19 -58.17 -63.73 -58.18 -63.73 -146.29 0 " +
        "-4.69 2.73 -7.84 2.72 -3.16 7.88 -3.16 Z",
    "morphe_spoof_video_streams_sign_in_android_vr_about" to "morphe_music_lyrics_hide_info",
    "revanced_custom_filter_strings" to "revanced_hide_account_menu_filter_strings",
    "revanced_custom_playback_speeds" to "morphe_music_playback_speed",
    // Material Symbols: code.
    "revanced_debug_protobuffer" to 
        "M 320 691.08 107.69 478.77 321.23 266 l 21.46 22.23 -190.54 190.54 190.08 190.08 L 320 691.08 Z m " +
        "318.77 1.23 -21.46 -22.23 190.54 -190.54 -190.08 -190.85 L 640 266.46 l 212.31 212.31 -213.54 " +
        "213.54 Z",
    "revanced_debug_spannable" to "morphe_music_lyrics_show_romanize_button",
    "revanced_patches_update_notice" to "morphe_notification_dot_color",
    "revanced_patches_update_check" to "morphe_notification_dot_color",
    "revanced_disable_music_video_in_album_redirect_type" to "morphe_music_scrobbling_guess_album",
    "revanced_enable_zen_mode_podcast" to "revanced_hide_podcast_episode_download_button",
    "revanced_external_downloader_flyout_menu" to "morphe_music_jam_download",
    "revanced_external_downloader_package_name" to "morphe_music_jam_companion_package",
    // Material Symbols: ad_units.
    "revanced_hide_fullscreen_ads_type" to 
        "M 338.31 283.08 v -30.77 h 283.38 v 30.77 H 338.31 Z M 295.38 880 q -23.05 0 -39.22 -16.16 Q 240 " +
        "847.67 240 824.62 v -689.24 q 0 -23.05 16.16 -39.22 Q 272.33 80 295.38 80 h 369.24 q 23.05 0 39.22 " +
        "16.16 Q 720 112.33 720 135.38 v 689.24 q 0 23.05 -16.16 39.22 Q 687.67 880 664.62 880 H 295.38 Z m " +
        "-24.61 -86.15 v 30.77 q 0 9.23 7.69 16.92 7.69 7.69 16.92 7.69 h 369.24 q 9.23 0 16.92 -7.69 7.69 " +
        "-7.69 7.69 -16.92 v -30.77 H 270.77 Z m 0 -30.77 h 418.46 v -566.16 H 270.77 v 566.16 Z m 0 -596.93 " +
        "h 418.46 v -30.77 q 0 -9.23 -7.69 -16.92 -7.69 -7.69 -16.92 -7.69 H 295.38 q -9.23 0 -16.92 7.69 " +
        "-7.69 7.69 -7.69 16.92 v 30.77 Z m 0 0 V 110.77 v 55.38 Z m 0 627.7 V 849.23 v -55.38 Z",
    "revanced_remember_playback_speed_last_selected_toast" to "morphe_notification_dot_color",
    "revanced_remember_video_quality_last_selected_toast" to "morphe_notification_dot_color",
    // Material Symbols: playlist_remove.
    "revanced_replace_flyout_menu_dismiss_queue_continue_watch" to 
        "m 577.92 852.31 -23 -22.23 108.62 -108.39 -108.62 -108.38 23 -22.23 107.62 108.61 108.38 -108.61 " +
        "22.23 22.23 -108.61 108.38 108.61 108.39 -22.23 22.23 -108.38 -108.62 -107.62 108.62 Z M 143.85 " +
        "615.38 v -30.76 h 289.23 v 30.76 H 143.85 Z m 0 -162.69 v -30.77 h 453.84 v 30.77 H 143.85 Z m 0 " +
        "-161.92 V 260 h 453.84 v 30.77 H 143.85 Z",
    // Material Symbols: flag.
    "revanced_replace_flyout_menu_report_only_player" to 
        "M 240 820 v -620 h 279.92 l 17.46 82.92 H 760 v 306.16 H 563.23 l -17.34 -82.7 H 270.77 V 820 H 240 " +
        "Z m 260 -425.85 Z m 90.38 164.16 h 138.85 v -244.62 h -219 l -17.46 -82.92 h -222 v 244.85 h 302.15 " +
        "l 17.46 82.69 Z",
    "revanced_spoof_client_type" to "morphe_spoof_video_streams_client_type",
    "revanced_spoof_streaming_data_no_sdk_auth_token_about" to "morphe_music_lyrics_hide_info",
    "revanced_spoof_streaming_data_sign_in_android_no_sdk_about" to "morphe_music_lyrics_hide_info",
    "revanced_spoof_streaming_data_sign_in_android_vr_about" to "morphe_music_lyrics_hide_info",
    "revanced_spoof_streaming_data_vr_auth_token_about" to "morphe_music_lyrics_hide_info",
    "revanced_spoof_video_streams_default_client" to "morphe_spoof_video_streams_client_type",
    // Material Symbols: dns.
    "morphe_proxy_host" to 
        "M 293.85 286.08 q -14.77 0 -25.04 10.34 t -10.27 25.11 q 0 14.78 10.34 25.05 10.34 10.27 25.12 " +
        "10.27 14.77 0 25.04 -10.35 10.27 -10.34 10.27 -25.11 t -10.34 -25.04 q -10.35 -10.27 -25.12 -10.27 " +
        "Z m 0 357.07 q -14.77 0 -25.04 10.35 -10.27 10.34 -10.27 25.11 t 10.34 25.04 q 10.34 10.27 25.12 " +
        "10.27 14.77 0 25.04 -10.34 t 10.27 -25.11 q 0 -14.78 -10.34 -25.05 -10.35 -10.27 -25.12 -10.27 Z m " +
        "-106 -458.3 h 584.21 q 11.94 0 19.94 7.94 8 7.95 8 21.02 v 208.11 q 0 16.66 -8 26.52 -8 9.87 -19.94 " +
        "9.87 H 187.85 q -11.85 0 -19.85 -9.87 -8 -9.86 -8 -26.52 v -208.11 q 0 -13.07 8 -21.02 8 -7.94 " +
        "19.85 -7.94 Z m 2.92 30.77 v 211.92 h 578.46 v -211.92 H 190.77 Z m -2.92 326.07 h 580.07 q 13.46 0 " +
        "22.77 10.51 9.31 10.51 9.31 23.6 v 202.43 q 0 17.69 -9.31 27.42 -9.31 9.74 -22.77 9.74 H 192.08 q " +
        "-14.46 0 -23.27 -9.74 -8.81 -9.73 -8.81 -27.42 V 575.8 q 0 -13.09 7.19 -23.6 7.19 -10.51 20.66 " +
        "-10.51 Z m 2.92 30.77 v 212.16 h 578.46 v -212.16 H 190.77 Z m 0 -356.84 v 211.92 -211.92 Z m 0 " +
        "356.84 v 212.16 -212.16 Z",
    "morphe_proxy_port" to "morphe_music_lyrics_ai_config",
    // Material Symbols: person.
    "morphe_proxy_auth_username" to 
        "M 480 455.15 q -49.5 0 -82.44 -32.94 t -32.94 -82.83 q 0 -49.88 32.94 -82.44 32.94 -32.56 82.44 " +
        "-32.56 t 82.44 32.56 q 32.94 32.56 32.94 82.44 0 49.89 -32.94 82.83 T 480 455.15 Z M 200 744.62 v " +
        "-57.85 q 0 -26.46 15.15 -47.31 15.16 -20.84 39.77 -32.54 59.31 -26.15 115.02 -39.61 55.7 -13.46 " +
        "110.04 -13.46 54.33 0 109.94 13.57 55.62 13.58 114.51 39.85 25.44 11.5 40.51 32.27 Q 760 660.31 760 " +
        "686.77 v 57.85 H 200 Z m 30.77 -30.77 h 498.46 v -27.08 q 0 -15.23 -10.27 -29.35 -10.27 -14.11 " +
        "-28.11 -23.42 -54 -26.38 -105.61 -37.88 -51.6 -11.5 -105.24 -11.5 -53.64 0 -105.86 11.5 T 268.92 " +
        "634 q -17.84 9.31 -28 23.42 -10.15 14.12 -10.15 29.35 v 27.08 Z M 480 424.38 q 35.92 0 60.27 -24.34 " +
        "24.35 -24.35 24.35 -60.27 t -24.35 -60.27 q -24.35 -24.35 -60.27 -24.35 t -60.27 24.35 q -24.35 " +
        "24.35 -24.35 60.27 t 24.35 60.27 q 24.35 24.34 60.27 24.34 Z m 0 -84.61 Z m 0 374.08 Z",
    // Material Symbols: password.
    "morphe_proxy_auth_password" to 
        "M 100 740 v -31 h 760 v 31 H 100 Z m 18 -244.77 -25.38 -13.54 41.53 -71.84 H 52.31 v -28.08 h 81.84 " +
        "l -41.53 -70.31 L 118 297.15 l 40.31 70.08 40.31 -70.08 24.61 14.31 -40.77 70.31 h 81.85 v 28.08 h " +
        "-81.85 l 40.77 71.84 -24.61 13.54 -40.31 -70.85 L 118 495.23 Z m 321.69 0 -25.38 -14.77 41.54 " +
        "-71.08 H 374 v -28.84 h 81.85 l -41.54 -70.31 25.38 -13.54 L 480 366 l 40.31 -69.31 25.38 13.54 " +
        "-41.54 70.31 H 586 v 28.84 h -81.85 l 41.54 71.08 -25.38 14.77 L 480 424.38 l -40.31 70.85 Z m " +
        "321.69 0 -24.61 -14.77 40.77 -71.08 h -81.85 v -28.84 h 81.85 l -40.77 -70.31 24.61 -13.54 L 801.69 " +
        "366 842 296.69 l 25.38 13.54 -41.53 70.31 h 81.84 v 28.84 h -81.84 l 41.53 71.08 L 842 495.23 l " +
        "-40.31 -70.85 -40.31 70.85 Z",

    "morphe_music_fifo_add_to_queue" to "revanced_hide_flyout_menu_add_to_queue",
    "morphe_music_playback_source_inspector" to "revanced_hide_flyout_menu_stats_for_nerds",
    "morphe_music_ab_repeat" to "revanced_remember_repeat_state",
    "morphe_music_save_start_time" to "morphe_music_fade_in_duration",
    "morphe_music_player_view_count" to "revanced_hide_flyout_menu_stats_for_nerds",
    "morphe_music_prefer_original_audio_stream" to "revanced_disable_drc_audio",

    // Preferences present only on older versions or added during settings finalization.
    "revanced_change_action_bar_position" to "morphe_music_lyrics_swap_trans_roma",
    "revanced_disable_trim_silence" to "morphe_music_listenbrainz_min_song_duration",
    "revanced_enable_compact_dialog" to "revanced_ryd_compact_layout",
    // Material Symbols: animation.
    "revanced_enable_smooth_transition_animation" to
        "M 357.08 840 q -49.08 0 -92.16 -18.19 -43.07 -18.19 -75.92 -51.04 -32.62 -32.62 -50.81 -75.58 Q 120 " +
        "652.23 120 602.92 q 0 -70.77 37.65 -129.84 37.66 -59.08 103.58 -86.46 18.46 -42.77 50.31 -75 31.84 " +
        "-32.24 75.08 -50.39 28.15 -65.61 84.8 -103.42 Q 528.08 120 603.15 120 q 49.08 0 92.04 18.19 42.96 " +
        "18.19 75.58 51.04 31.85 33.62 50.54 76.08 Q 840 307.77 840 356.85 q 0 74 -35.81 129.96 -35.81 55.96 " +
        "-105.42 86.57 -18.46 44 -49.81 74.97 -31.34 30.96 -75.58 50.42 -27.38 65.61 -84.42 103.42 Q 431.92 " +
        "840 357.08 840 Z m 1.54 -30.77 q 50.38 0 100.34 -25.65 49.96 -25.66 75.19 -73.04 -63 13.15 -120.5 " +
        "-4.81 t -99.96 -58.65 q -41.69 -42.23 -59.54 -99.46 -17.84 -57.24 -4.69 -120.24 -46.84 26.77 -72.77 " +
        "75.2 -25.92 48.42 -25.92 100.34 0 43.46 16 80.93 16 37.46 44.46 65.69 29.23 28.23 66.58 43.96 37.34 " +
        "15.73 80.81 15.73 Z M 480 686.08 q 62.69 0 109.08 -30.16 46.38 -30.15 68.23 -68.54 -63 13.16 " +
        "-120.39 -5.03 -57.38 -18.2 -98.84 -59.89 -42.46 -42.69 -60.54 -99.81 -18.08 -57.11 -3.92 -120.11 " +
        "-44.62 28.77 -71.39 72.73 -26.77 43.96 -26.77 104.73 0 42.46 15.62 79.92 15.61 37.46 44.07 65.93 " +
        "28.23 29 65.31 44.61 37.08 15.62 79.54 15.62 Z m 126.38 -124.39 q 17.77 0 34.89 -3.11 17.11 -3.12 " +
        "35.58 -10.35 21 -59.77 6.61 -115.73 -14.38 -55.96 -56.31 -97.88 -39.69 -39.7 -98.96 -54.7 -59.27 " +
        "-15 -116.34 4.77 -5.77 17 -8.66 34.23 -2.88 17.23 -2.88 37.93 0 42 16 79.46 16 37.46 44.46 66.15 " +
        "28.46 29.69 65.92 44.46 t 79.69 14.77 Z M 714 533.08 q 44.77 -26.7 70 -68.93 25.23 -42.23 25.23 " +
        "-107.3 0 -42.23 -15.61 -79.58 -15.62 -37.35 -44.85 -65.81 -28.69 -29.46 -66.04 -45.08 -37.35 -15.61 " +
        "-79.58 -15.61 -57.46 0 -102.46 25.73 -45 25.73 -76.23 71.5 63 -13.15 121.62 5.04 58.61 18.19 101.54 " +
        "60.11 42.92 42.7 61.61 99.81 18.69 57.12 4.77 120.12 Z",
    // Material Symbols: label_off.
    "revanced_hide_action_button_label" to
        "m 680.38 648.31 -21.46 -22.23 103 -146.08 -134 -189.23 Q 621 280 611.77 275.38 q -9.23 -4.61 -22.31 " +
        "-4.61 H 302.85 L 272.08 240 h 312.54 q 23.69 0 42.65 11.65 18.96 11.66 32.19 30.12 L 800 480 680.38 " +
        "648.31 Z m 65.47 209.54 L 602.62 714.62 q -2.7 2.69 -11.62 4.03 -8.92 1.35 -17.33 1.35 H 215.38 q " +
        "-23 0 -39.19 -16.19 Q 160 687.62 160 664.62 v -360 q 0 -7.08 1.85 -13.93 1.84 -6.84 3.53 -13.31 l " +
        "-78.61 -78.61 22 -22 659.08 658.85 -22 22.23 Z M 383.77 497.69 Z M 480 446.92 Z m 97.23 242.31 L " +
        "190.77 302.77 v 361.85 q 0 9.23 7.69 16.92 7.69 7.69 16.92 7.69 h 361.85 Z",
    "revanced_hide_handle" to
        "M 480 840 Q 405.46 840 339.72 811.66 Q 273.99 783.32 225.36 734.74 Q 176.73 686.16 148.37 620.48 Q " +
        "120 554.81 120 480.13 Q 120 405.46 148.34 339.72 Q 176.68 273.99 225.26 225.36 Q 273.84 176.73 " +
        "339.52 148.37 Q 405.19 120 479.87 120 Q 554.54 120 620.28 148.35 Q 686.01 176.7 734.64 225.3 Q " +
        "783.27 273.9 811.63 339.6 Q 840 405.3 840 480 L 840 516.85 Q 840 565.92 805.78 599.81 Q 771.55 " +
        "633.69 721.69 633.69 Q 685.4 633.69 655.47 612.73 T 613.92 557.46 Q 591.77 593 556.48 613.35 Q " +
        "521.2 633.69 480 633.69 Q 416.24 633.69 371.16 588.92 Q 326.08 544.15 326.08 479.6 Q 326.08 415.05 " +
        "371.16 370.45 Q 416.24 325.85 480 325.85 Q 543.76 325.85 588.84 370.45 Q 633.92 415.06 633.92 " +
        "480.09 L 633.92 516.85 Q 633.92 552.84 659.88 577.88 Q 685.85 602.92 721.58 602.92 Q 757.31 602.92 " +
        "783.27 577.88 T 809.23 516.85 L 809.23 480 Q 809.23 342.13 713.57 246.45 T 480.07 150.77 Q 342.24 " +
        "150.77 246.5 246.43 Q 150.77 342.09 150.77 479.93 Q 150.77 617.76 246.45 713.5 Q 342.13 809.23 480 " +
        "809.23 L 686.31 809.23 L 686.31 840 L 480 840 Z M 480.1 602.92 Q 531.46 602.92 567.31 567.07 Q " +
        "603.15 531.22 603.15 480 Q 603.15 427.92 567.2 392.27 Q 531.25 356.62 479.9 356.62 Q 428.54 356.62 " +
        "392.69 392.35 Q 356.85 428.08 356.85 480.27 Q 356.85 530.96 392.8 566.94 Q 428.75 602.92 480.1 " +
        "602.92 Z",
    "revanced_restore_old_player_background" to "revanced_change_player_background_color",
    // Material Symbols: view_quilt.
    "revanced_restore_old_player_layout" to
        "M 160 664.62 v -369.24 q 0 -22.25 17.17 -38.81 Q 194.35 240 218.46 240 h 523.08 q 24.11 0 41.29 " +
        "16.57 Q 800 273.13 800 295.38 v 369.24 q 0 22.25 -17.17 38.81 Q 765.65 720 741.54 720 H 218.46 q " +
        "-24.11 0 -41.29 -16.57 Q 160 686.87 160 664.62 Z m 226.92 -200 h 382.31 v -169.24 q 0 -9.23 -8.46 " +
        "-16.92 -8.46 -7.69 -19.23 -7.69 H 386.92 v 193.85 Z m 208.23 224.61 h 146.39 q 10.77 0 19.23 -7.69 " +
        "t 8.46 -16.92 v -169.24 H 595.15 v 193.85 Z m -208.23 0 h 174.31 v -193.85 H 386.92 v 193.85 Z m " +
        "-168.46 0 h 137.69 v -418.46 H 218.46 q -10.77 0 -19.23 7.69 t -8.46 16.92 v 369.24 q 0 9.23 8.46 " +
        "16.92 8.46 7.69 19.23 7.69 Z",
    "revanced_spoof_app_version" to
        "M 329.46 750.77 Q 317.35 750.77 308.02 741.44 Q 298.69 732.12 298.69 720 L 298.69 649.23 L 411.92 " +
        "649.23 L 411.92 502.23 Q 371.62 512.15 329 502.12 Q 286.38 492.08 258.69 464.62 L 258.69 402 L " +
        "199.46 402 L 87.69 289.46 Q 122.15 263.92 164.85 247.04 Q 207.54 230.15 252.62 230.15 Q 292.53 " +
        "230.15 334.53 243.5 Q 376.54 256.85 411.92 285.54 L 411.92 203.08 L 800 203.08 L 800 677.31 Q 800 " +
        "708.23 778.73 729.5 Q 757.46 750.77 727.31 750.77 L 329.46 750.77 Z M 442.69 649.23 L 684.62 649.23 " +
        "L 684.62 677.31 Q 684.62 695.77 696.73 707.88 Q 708.85 720 727.31 720 Q 745 720 757.12 707.88 Q " +
        "769.23 695.77 769.23 677.31 L 769.23 233.85 L 442.69 233.85 L 442.69 313.15 L 662.92 533.38 L " +
        "662.92 555.62 L 640.69 555.62 L 513.15 428.85 L 486.15 456.54 Q 475.46 468.46 465.15 475.31 Q " +
        "454.85 482.15 442.69 488.38 L 442.69 649.23 Z M 213.38 371.23 L 289.46 371.23 L 289.46 450.23 Q " +
        "311.08 464.31 330.65 470.19 Q 350.23 476.08 368.31 476.08 Q 396.08 476.08 422.08 463.35 Q 448.08 " +
        "450.62 464.69 433.54 L 490.92 406.62 L 415 330.69 Q 381.45 296.38 339.92 278.65 Q 298.38 260.92 " +
        "252.62 260.92 Q 220.23 260.92 190.54 270.5 Q 160.85 280.08 137.08 294.15 L 213.38 371.23 Z M 653.85 " +
        "680 L 329.46 680 L 329.46 720 L 669.38 720 Q 661.85 713.23 657.85 702.48 Q 653.85 691.73 653.85 680 " +
        "Z M 329.46 720 L 329.46 680 L 329.46 720 Z",
    "revanced_spoof_app_version_target" to "revanced_spoof_app_version_for_lyrics",
    "revanced_gms_show_dialog" to "morphe_notification_dot_color",
    "gms_core_settings" to
        "M 432.54 840 C 427.307 840 422.563 838.283 418.31 834.85 C 414.05 831.41 411.51 827.077 410.69 " +
        "821.85 L 397.23 725.54 C 382.51 720.873 366.357 713.643 348.77 703.85 C 331.177 694.05 316.28 " +
        "683.537 304.08 672.31 L 216.54 712.31 C 211.307 714.257 206.077 714.5 200.85 713.04 C 195.617 " +
        "711.58 191.617 708.31 188.85 703.23 L 140.08 618.46 C 137.307 613.387 136.447 608.36 137.5 603.38 C " +
        "138.553 598.407 141.54 594.203 146.46 590.77 L 225.69 531.77 C 224.357 523.717 223.267 515.217 " +
        "222.42 506.27 C 221.573 497.323 221.15 488.823 221.15 480.77 C 221.15 473.23 221.573 464.987 222.42 " +
        "456.04 C 223.267 447.093 224.357 437.823 225.69 428.23 L 146.46 369.23 C 141.54 365.797 138.68 " +
        "361.463 137.88 356.23 C 137.087 350.997 138.077 345.843 140.85 340.77 L 188.85 258.31 C 191.617 " +
        "253.743 195.617 250.6 200.85 248.88 C 206.077 247.167 211.307 247.283 216.54 249.23 L 303.31 287.69 " +
        "C 317.05 276.463 332.203 266.08 348.77 256.54 C 365.337 247 381.233 239.973 396.46 235.46 L 410.69 " +
        "138.15 C 411.51 132.923 414.05 128.59 418.31 125.15 C 422.563 121.717 427.307 120 432.54 120 L " +
        "527.46 120 C 532.693 120 537.437 121.717 541.69 125.15 C 545.95 128.59 548.49 132.923 549.31 138.15 " +
        "L 562.77 235.23 C 579.537 241.437 595.473 248.757 610.58 257.19 C 625.68 265.63 640.027 275.797 " +
        "653.62 287.69 L 744.23 249.23 C 749.463 247.283 754.657 247.167 759.81 248.88 C 764.963 250.6 " +
        "768.923 253.743 771.69 258.31 L 819.92 341.54 C 822.693 346.613 823.553 351.807 822.5 357.12 C " +
        "821.447 362.427 818.46 366.463 813.54 369.23 L 731.23 429.31 C 733.59 438.537 735.063 447.37 735.65 " +
        "455.81 C 736.243 464.243 736.54 472.307 736.54 480 C 736.54 487.18 736.117 494.95 735.27 503.31 C " +
        "734.423 511.67 733.077 520.977 731.23 531.23 L 811.23 590.77 C 816.157 593.537 819.273 597.573 " +
        "820.58 602.88 C 821.887 608.193 821.153 613.387 818.38 618.46 L 771.15 702.46 C 767.87 707.54 " +
        "763.487 710.81 758 712.27 C 752.513 713.73 747.41 713.487 742.69 711.54 L 653.62 671.54 C 639.36 " +
        "683.793 624.627 694.6 609.42 703.96 C 594.22 713.32 578.67 720.257 562.77 724.77 L 549.31 821.85 C " +
        "548.49 827.077 545.95 831.41 541.69 834.85 C 537.437 838.283 532.693 840 527.46 840 L 432.54 840 Z " +
        "M 438.31 809.23 L 520.92 809.23 L 535.69 698 C 556.15 692.667 574.933 685.103 592.04 675.31 C " +
        "609.14 665.517 626.46 652.363 644 635.85 L 746.92 680.31 L 786.92 610.62 L 696 543.15 C 698.667 " +
        "530.797 700.707 519.63 702.12 509.65 C 703.527 499.677 704.23 489.793 704.23 480 C 704.23 469.18 " +
        "703.563 459.04 702.23 449.58 C 700.897 440.113 698.82 429.713 696 418.38 L 788.46 349.38 L 748.46 " +
        "279.69 L 643.23 324.15 C 630.463 309.897 613.9 296.553 593.54 284.12 C 573.18 271.68 553.64 264.307 " +
        "534.92 262 L 521.69 150.77 L 438.31 150.77 L 425.85 261.23 C 404.203 265.383 384.573 272.487 366.96 " +
        "282.54 C 349.347 292.593 332.103 306.207 315.23 323.38 L 211.54 279.69 L 171.54 349.38 L 262.46 " +
        "416.08 C 259.28 425.873 256.987 436.14 255.58 446.88 C 254.167 457.627 253.46 468.923 253.46 480.77 " +
        "C 253.46 491.59 254.167 502.117 255.58 512.35 C 256.987 522.577 259.023 532.843 261.69 543.15 L " +
        "171.54 610.62 L 211.54 680.31 L 314.46 636.62 C 330.46 653.127 347.397 666.28 365.27 676.08 C " +
        "383.143 685.873 403.08 693.437 425.08 698.77 L 438.31 809.23 Z M 430.15 587.46 L 529.85 587.46 C " +
        "540.384 587.46 549.427 583.683 556.98 576.13 C 564.534 568.583 568.31 559.54 568.31 549 L 568.31 " +
        "544.76 C 568.31 540.353 566.887 536.766 564.04 534 C 561.2 531.233 557.777 529.85 553.77 529.85 L " +
        "551.31 529.85 C 547.23 529.85 543.914 531.27 541.36 534.11 C 538.814 536.95 537.54 540.373 537.54 " +
        "544.38 C 537.54 547.46 536.257 550.283 533.69 552.85 C 531.13 555.41 528.31 556.69 525.23 556.69 L " +
        "434.77 556.69 C 431.69 556.69 428.87 555.41 426.31 552.85 C 423.744 550.283 422.46 547.46 422.46 " +
        "544.38 L 422.46 415.62 C 422.46 412.54 423.744 409.716 426.31 407.15 C 428.87 404.59 431.69 403.31 " +
        "434.77 403.31 L 525.23 403.31 C 528.31 403.31 531.13 404.59 533.69 407.15 C 536.257 409.716 537.54 " +
        "412.54 537.54 415.62 C 537.54 419.72 538.814 423.166 541.36 425.96 C 543.914 428.753 547.23 430.15 " +
        "551.31 430.15 L 553.77 430.15 C 557.777 430.15 561.2 428.766 564.04 426 C 566.887 423.233 568.31 " +
        "419.646 568.31 415.24 L 568.31 411 C 568.31 400.46 564.534 391.416 556.98 383.87 C 549.427 376.316 " +
        "540.384 372.54 529.85 372.54 L 430.15 372.54 C 419.617 372.54 410.574 376.316 403.02 383.87 C " +
        "395.467 391.416 391.69 400.46 391.69 411 L 391.69 549 C 391.69 559.54 395.467 568.583 403.02 576.13 " +
        "C 410.574 583.683 419.617 587.46 430.15 587.46 Z",
)

private val intentKey = setOf(
    "revanced_settings",
)

val intentIcon = intentKey.associateWith { "${it}_icon" }

