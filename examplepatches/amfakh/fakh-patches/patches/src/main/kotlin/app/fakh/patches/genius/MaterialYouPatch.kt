/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.genius

import app.fakh.patches.genius.shared.Constants.COMPATIBILITY_GENIUS
import app.fakh.patches.genius.shared.Constants.MATERIAL_YOU
import app.fakh.patches.shared.featuresPatch
import app.fakh.patches.shared.register
import app.fakhradio.patches.shared.writeColors
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** A Material 3 color: the role of Android 14+ and the tonal palette step Android 12 and 13 use instead. */
private data class Role(val v34: String, val v31: String)

private fun accent(step: Int) = Role("system_accent1_$step", "system_accent1_$step")
private fun accent2(step: Int) = Role("system_accent2_$step", "system_accent2_$step")

private val surfaceLight = Role("system_surface_light", "system_neutral2_50")
private val canvasLight = Role("system_surface_container_low_light", "system_neutral2_100")
private val containerLight = Role("system_surface_container_light", "system_neutral2_100")
private val highLight = Role("system_surface_container_high_light", "system_neutral2_100")
private val borderLight = Role("system_surface_container_highest_light", "system_neutral2_200")
private val textLight = Role("system_on_surface_light", "system_neutral1_900")
private val subtextLight = Role("system_on_surface_variant_light", "system_neutral2_700")
private val outlineLight = Role("system_outline_light", "system_neutral2_500")

private val surfaceDark = Role("system_surface_dark", "system_neutral1_1000")
private val containerDark = Role("system_surface_container_dark", "system_neutral1_900")
private val highDark = Role("system_surface_container_high_dark", "system_neutral2_800")
private val borderDark = Role("system_surface_container_highest_dark", "system_neutral2_700")
private val textDark = Role("system_on_surface_dark", "system_neutral1_100")
private val subtextDark = Role("system_on_surface_variant_dark", "system_neutral2_200")
private val outlineDark = Role("system_outline_dark", "system_neutral2_400")

/** The theme items of `Genius.Base` (light) that Material You replaces. Yellow becomes the accent, black and white the roles. */
private val lightTheme = mapOf(
    "android:textColorPrimary" to textLight,
    "android:textColorSecondary" to subtextLight,
    "android:textColorHint" to outlineLight,
    "android:windowBackground" to surfaceLight,
    "android:windowSplashScreenBackground" to accent(200),
    "annotationBackground" to highLight,
    "annotationBackgroundPressed" to borderLight,
    "annotationBackgroundVerified" to accent(200),
    "annotationBackgroundVerifiedPressed" to accent(300),
    "border" to outlineLight,
    "borderActive" to accent(600),
    "bottomSheetColoredBackground" to accent(200),
    "colorAccent" to accent(600),
    "colorControlNormal" to textLight,
    "colorOnSurface" to textLight,
    "colorOnSurfaceVariant" to subtextLight,
    "colorPrimary" to accent(600),
    "colorPrimaryContainer" to accent(200),
    "colorPrimaryDark" to accent(200),
    "colorSecondary" to accent2(200),
    "colorSecondaryContainer" to Role("system_secondary_container_light", "system_accent2_100"),
    "colorOnSecondaryContainer" to Role("system_on_secondary_container_light", "system_accent2_900"),
    "colorSurface" to surfaceLight,
    "colorSurfaceContainer" to containerLight,
    "colorSurfaceContainerHigh" to highLight,
    "contentBackground" to surfaceLight,
    "fillBackground" to highLight,
    "imageBackground" to canvasLight,
    "overlayedBackground" to canvasLight,
    "solidHorizontalLine" to borderLight,
    "textAndIconsPrimary" to textLight,
    "textAndIconsSecondary" to subtextLight,
    "textAndIconsQuaternary" to outlineLight,
    "textDisabled" to outlineLight,
    "toolbarColor" to accent(200),
    "windowColoredBackground" to accent(200),
)

/** The theme items of `Genius.Dark` that Material You replaces. */
private val darkTheme = mapOf(
    "android:textColorPrimary" to textDark,
    "android:textColorSecondary" to subtextDark,
    "android:windowBackground" to surfaceDark,
    "android:navigationBarColor" to containerDark,
    "android:windowSplashScreenBackground" to accent(200),
    "annotationBackground" to highDark,
    "annotationBackgroundPressed" to borderDark,
    "annotationBackgroundVerified" to accent(200),
    "annotationBackgroundVerifiedPressed" to accent(300),
    "border" to outlineDark,
    "borderActive" to accent(200),
    "bottomSheetColoredBackground" to containerDark,
    "colorAccent" to accent(200),
    "colorControlNormal" to textDark,
    "colorOnPrimary" to accent(800),
    "colorOnSurface" to textDark,
    "colorOnSurfaceVariant" to subtextDark,
    "colorPrimary" to accent(200),
    "colorPrimaryContainer" to accent(200),
    "colorPrimaryDark" to containerDark,
    "colorSecondary" to accent2(200),
    "colorSecondaryContainer" to Role("system_secondary_container_dark", "system_accent2_700"),
    "colorOnSecondaryContainer" to Role("system_on_secondary_container_dark", "system_accent2_100"),
    "colorSurface" to surfaceDark,
    "colorSurfaceContainer" to containerDark,
    "colorSurfaceContainerHigh" to highDark,
    "contentBackground" to surfaceDark,
    "fillBackground" to highDark,
    "imageBackground" to surfaceDark,
    "overlayedBackground" to containerDark,
    "solidHorizontalLine" to borderDark,
    "textAndIconsPrimary" to textDark,
    "textAndIconsSecondary" to subtextDark,
    "textAndIconsQuaternary" to outlineDark,
    "textDisabled" to outlineDark,
    "toolbarColor" to containerDark,
    "windowColoredBackground" to surfaceDark,
)

/** Greys and yellows that layouts and drawables use directly, in the light theme. */
private val lightColors = mapOf(
    "genius_yellow" to accent(200),
    "genius_yellow_dark" to accent(300),
    "grey_1" to canvasLight,
    "grey_2" to highLight,
    "grey_3" to borderLight,
    "grey_4" to outlineLight,
    "grey_5" to subtextLight,
)

/** Greys and yellows that layouts and drawables use directly, in the dark theme. */
private val darkColors = mapOf(
    "genius_yellow" to accent(200),
    "genius_yellow_dark" to accent(300),
    "grey_1" to containerDark,
    "grey_2" to highDark,
    "grey_3" to borderDark,
    "grey_4" to subtextDark,
    "grey_5" to outlineDark,
    "grey_6" to highDark,
    "grey_7" to surfaceDark,
)

/** Returns [style] (a `<style>` block of styles.xml) with [roles] set as its items, adding the ones it lacks. */
private fun restyle(style: String, roles: Map<String, Role>, pick: (Role) -> String): String =
    roles.entries.fold(style) { text, (name, role) ->
        val item = "<item name=\"$name\">@android:color/${pick(role)}</item>"
        val existing = Regex("<item name=\"${Regex.escape(name)}\">[^<]*</item>")
        if (existing.containsMatchIn(text)) text.replace(existing, item) else text.replace("</style>", "    $item\n    </style>")
    }

/**
 * Genius paints with a handful of theme items (`Genius.Base`, `Genius.Dark`) over black, white, gray and one yellow.
 * The themes are copied into the `mcc999` API 31 and 34 resource folders with the items pointed at wallpaper roles, and the
 * grays and the yellow that layouts use directly are redirected the same way. The yellow becomes the accent.
 */
private val materialYouResourcePatch = resourcePatch {
    execute {
        val source = resourceFile("res/values/styles.xml").readText()
        fun block(name: String): String =
            Regex("<style name=\"${Regex.escape(name)}\" parent=\"[^\"]*\">.*?</style>", RegexOption.DOT_MATCHES_ALL)
                .find(source)?.value ?: throw PatchException("Genius: <style name=\"$name\"> not found.")

        val base = block("Genius.Base")
        val dark = block("Genius.Dark")

        // The qualifier `mcc999` matches only while the app sets that mobile country code on its own configuration,
        // which it does while the Material You switch is on, so the switch turns every resource below on and off.
        for ((qualifier, pick) in listOf<Pair<String, (Role) -> String>>(
            "v31" to { it.v31 },
            "v34" to { it.v34 },
        )) {
            val directory = "values-mcc999-$qualifier"
            val styles = resourceFile("res/$directory/styles.xml")
            if (!styles.exists()) {
                styles.parentFile.mkdirs()
                styles.writeText("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources>\n</resources>\n")
            }
            val text = styles.readText()
            // Genius.Dark only applies at night, so its copy can sit in the day folder too.
            styles.writeText(
                text.replace(
                    "</resources>",
                    "    ${restyle(base, lightTheme, pick)}\n    ${restyle(dark, darkTheme, pick)}\n</resources>",
                ),
            )
            writeColors(directory, lightColors.mapValues { pick(it.value) })
            writeColors("values-mcc999-night-$qualifier", darkColors.mapValues { pick(it.value) })
        }
    }
}

/** The Compose palette (black, white, grays, yellow) of one package, which its Compose color scheme is built from. */
private class PaletteFingerprint(`package`: String) : Fingerprint(
    definingClass = "Lcom/genius/android/$`package`/theme/ColorKt;",
    name = "<clinit>",
)

/** The Display section item of the Settings screen: its title, the System Theme link and a divider. */
private object SettingsDisplayFingerprint : Fingerprint(
    definingClass = "Lcom/genius/android/view/composables/settings/SettingsScreenKt;",
    name = "SettingsScreen\$lambda\$19\$2\$0\$0\$4",
)

/** Where every activity of the app gets its base context, which is where the app turns the wallpaper resources on. */
private object AttachBaseContextFingerprint : Fingerprint(
    definingClass = "Landroidx/appcompat/app/AppCompatActivity;",
    name = "attachBaseContext",
)

/** The light gradient under the home header, which fades from the yellow to Compose's own white. */
private object HeroGradientStripFingerprint : Fingerprint(
    definingClass = "Lcom/genius/android/flow/home/HomeHeroCardsKt;",
    name = "HeroGradientStrip-ixp7dh8",
)

/** Palette fields that take a wallpaper color. The color scheme reads them after they are set, so it follows. */
private val paletteFields = listOf(
    "White", "Black", "Contributor", "Editor", "GeniusYellow", "GeniusYellowDark",
    "Grey1", "Grey2", "Grey3", "Grey4", "Grey5", "Grey6", "Grey7", "overlayedBackground", "overlayedBackgroundDark",
)

@Suppress("unused")
val materialYouPatch = patch(
    name = "Material You",
    description = "Uses your wallpaper's colors (Android 12+).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GENIUS)
    category("Theme")
    dependsOn(materialYouResourcePatch, featuresPatch)
    extendWith("extensions/extension.mpe")

    execute {
        register(MATERIAL_YOU)

        AttachBaseContextFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1 }, Lapp/fakh/extension/genius/MaterialYou;->wrap(Landroid/content/Context;)Landroid/content/Context;
                move-result-object p1
            """,
        )

        // The Display section lists the switch after its System Theme row, which ends with a divider.
        val display = SettingsDisplayFingerprint.method
        // The method is static with seven parameters; its composer is the sixth.
        val first = display.implementation!!.registerCount - display.parameterTypes.size
        val divider = display.implementation!!.instructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "MenuHorizontalDivider"
        }
        if (divider < 0) throw PatchException("Genius: the Display section has no divider.")
        display.addInstructions(
            divider + 1,
            """
                move-object/from16 v0, v${first + 5}
                invoke-static { v0 }, Lapp/fakh/extension/genius/MaterialYou;->row(Ljava/lang/Object;)V
            """,
        )

        // The gradient fades into Compose's pure white, so swap it for the palette white, which is the page surface.
        val strip = HeroGradientStripFingerprint.method
        val white = strip.implementation!!.instructions.withIndex().first { (_, instruction) ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.name == "getWhite-0d7_KjU"
        }.index
        strip.replaceInstruction(white, "invoke-static {}, Lcom/genius/android/view/theme/ColorKt;->getWhite()J")

        // Switches are green through `SuccessGreen`, which the vote and success colors use too, so only the switch row changes.
        var switches = 0
        classDefForEach { classDef ->
            if (classDef.type != "Lcom/genius/android/view/composables/common/MenuSwitchItemKt;") return@classDefForEach
            mutableClassDefBy(classDef).methods.forEach { method ->
                val instructions = method.implementation?.instructions ?: return@forEach
                instructions.withIndex().filter { (_, instruction) ->
                    ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.name == "getSuccessGreen"
                }.map { it.index }.forEach {
                    method.replaceInstruction(it, "invoke-static {}, Lapp/fakh/extension/genius/MaterialYou;->switchTrack()J")
                    switches++
                }
            }
        }
        if (switches == 0) throw PatchException("Genius: the switch row does not read SuccessGreen.")

        listOf("view", "comments").forEach { `package` ->
            val clinit = PaletteFingerprint(`package`).method
            val owner = "Lcom/genius/android/$`package`/theme/ColorKt;"
            // Registers are free at the return, so the three below are safe to use.
            clinit.addInstructions(
                clinit.implementation!!.instructions.count() - 1,
                paletteFields.joinToString("\n") {
                    """
                    sget-wide v0, $owner->$it:J
                    const-string v2, "$it"
                    invoke-static { v2, v0, v1 }, Lapp/fakh/extension/genius/MaterialYou;->color(Ljava/lang/String;J)J
                    move-result-wide v0
                    sput-wide v0, $owner->$it:J
                    """.trimIndent()
                },
            )
        }
    }
}
