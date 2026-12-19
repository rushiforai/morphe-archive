package app.fxaccent.patches.firefox.accent

import app.fxaccent.patches.firefox.shared.Constants.COMPATIBILITY_FIREFOX
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31i
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction51l
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.util.function.Supplier
import java.util.logging.Logger

/**
 * Source files (the `.source` attribute is kept by R8) of the classes that declare the purple colors
 * of the Compose UI as literals. Their obfuscated class names change with every release.
 */
private val COLOR_SOURCE_FILES = setOf(
    NOVA_COLORS_SOURCE_FILE,
    "PhotonColors.kt",
    "AcornColors.kt",
    "AcornGradientScheme.kt",
    "ProtectionPanelBanner.kt",
    "AnimationLayer.kt",
)

private const val NOVA_COLORS_SOURCE_FILE = "NovaColors.kt"

/** The Java extension (extensions/accent), in the patches file. */
private const val JAVA_EXTENSION = "extensions/accent.mpe"

/** The colors of tab groups. Not obfuscated. */
private const val TAB_GROUP_PALETTE_CLASS = "Lorg/mozilla/fenix/theme/TabGroupColorPalette;"

/** Colors that are part of the brand, not of the theme, and keep their original value. */
private val BRAND_COLOR_NAMES = setOf("ic_launcher_background")

private val logger = Logger.getLogger("AccentColorPatch")

/** The accent of Firefox (novaViolet50): as the accent color, the colors without system colors are the original ones. */
private const val FIREFOX_PURPLE = "#764EDD"

@Suppress("unused")
val accentColorPatch = patch(
    name = "Custom accent color",
    description = "Replaces the purple accent color of Firefox with a color of your choice, " +
        "in the light, dark and private themes.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FIREFOX)

    // app.fxaccent.FxColors (smali): the setting and the system colors of the views at runtime.
    // app.fxaccent.FxPalette and PaletteActivity (Java, extensions/accent): the palette picked in Settings.
    extendWithAll {
        listOf(
            Supplier<InputStream> { ByteArrayInputStream(RuntimeExtension.dex()) },
            Supplier<InputStream> {
                RuntimeExtension::class.java.getResourceAsStream("/$JAVA_EXTENSION")
                    ?: throw PatchException("$JAVA_EXTENSION is missing from the patches")
            },
        )
    }

    val systemColors by booleanOption(
        key = "systemColors",
        default = true,
        title = "Use Material You colors",
        description = "On Android 12 and newer, take the colors from the system palette, " +
            "like the system settings do: they follow the wallpaper or the colors picked in the system " +
            "settings, without patching again (Settings > Customize > Update colors restarts Firefox with them). " +
            "Settings > Customize > Colors picks another palette or color strength for Firefox. " +
            "Can be turned off in Firefox: Settings > Customize > Material You colors. " +
            "The accent color below is used on older Android versions and when turned off.",
    )

    val accentColor by stringOption(
        key = "accentColor",
        default = FIREFOX_PURPLE,
        values = mapOf(
            "Firefox (original purple)" to FIREFOX_PURPLE,
            "Blue" to "#2F6FE4",
            "Teal" to "#00897B",
            "Green" to "#2E8B3E",
            "Orange" to "#E8590C",
            "Red" to "#D32F2F",
            "Pink" to "#D81B60",
            "Gray" to "#6B6B76",
        ),
        title = "Accent color",
        description = "The color as #RRGGBB. Its hue and saturation are used; the lightness of every " +
            "tone of the Firefox palette is kept, so text stays readable in light and dark themes. " +
            "The default keeps the original colors of Firefox.",
        required = true,
        validator = { parseColorOrNull(it) != null },
    )

    val tintSurfaces by booleanOption(
        key = "tintSurfaces",
        default = true,
        title = "Tint surfaces",
        description = "Also recolor the violet-tinted grays of backgrounds and text, " +
            "including the dark violet background of private browsing and the homepage gradient. " +
            "With system colors, backgrounds, surfaces and the page loading background follow the " +
            "neutral system palette, like the system settings.",
    )

    val keepPurpleTabGroup by booleanOption(
        key = "keepPurpleTabGroup",
        default = true,
        title = "Keep tab group colors",
        description = "Keep the colors of tab groups as they are: the 'purple' group stays purple. " +
            "If disabled, the purple and gray groups follow the theme colors.",
    )

    execute {
        val seed = parseColorOrNull(accentColor) ?: throw PatchException("Invalid accent color: $accentColor")
        val useSystemColors = systemColors != false
        val tint = tintSurfaces != false
        // The neutral grays only change with system colors: their static color is the original one.
        val remapper = ColorRemapper(
            seed and 0xFFFFFF,
            tint,
            includeNeutrals = tint && useSystemColors,
            includeInformation = useSystemColors,
        )
        logger.info { "Accent color ${formatColor(seed)}, palette mapping:\n${remapper.describe()}" }

        val systemColorEntries = recolorResources(remapper, useSystemColors)
        // A surface: like the private mode, it keeps its purple without "Tint surfaces".
        if (tint) recolorOnboardingBackground()

        val (novaFields, host) = recolorCompose(remapper, useSystemColors)
        // The blue tab group reads the information blues of NovaColors: it always stays blue.
        restoreTabGroupColors(
            if (keepPurpleTabGroup != false) novaFields
            else novaFields.filterValues { ((it ushr 32).toInt() and 0xFFFFFF) in PurplePalette.INFORMATION },
        )

        if (useSystemColors) {
            addSystemColorTable(systemColorEntries)
            addSystemColorsSetting()
            installRuntime()
            addRestartPrompt()
            if (tint) {
                recolorPageLoadingCover(host)
                recolorSurfaceBright(host)
                recolorSearchSelector(host)
            }
        }
    }
}

// region Resources (Views: settings, dialogs, system bars, overscroll)

/**
 * The configuration of a values directory, such as `res/values-night-v27/colors.xml`, if it only has the
 * qualifiers the system color table supports (night mode and SDK version). Others have no purple.
 */
private fun configOf(path: String): List<SystemColorTable.Config>? {
    val qualifiers = path.substringAfter("res/values").substringBefore('/').split('-').filter { it.isNotEmpty() }
    var night = false
    var sdk = 0
    qualifiers.forEach { qualifier ->
        when {
            qualifier == "night" -> night = true
            qualifier.matches(Regex("v\\d+")) -> sdk = qualifier.drop(1).toInt()
            else -> return null
        }
    }
    val config = SystemColorTable.Config(night, sdk)
    // The night qualifier implies API 8: a decoder may or may not have dropped that -v8. The loader
    // overrides a color of an equal configuration, or wins with a more specific one, so add both.
    return if (night && sdk < 8) listOf(config, SystemColorTable.Config(true, 8)) else listOf(config)
}

/**
 * Recolors the colors resources statically: the colors of the APK are those without system colors.
 *
 * @return With [useSystemColors], the same colors as references to system colors, for the table that
 * replaces them at runtime.
 */
private fun recolorResources(remapper: ColorRemapper, useSystemColors: Boolean): List<SystemColorTable.Entry> {
    var changed = 0
    val systemColorEntries = mutableListOf<SystemColorTable.Entry>()

    listDecodableFiles("res/values*/colors.xml").forEach { path ->
        resourceXml(path).use { colors ->
            val elements = colors.root.children("color")
            val values = elements.associate { it.attribute("name") to it.text }

            elements.forEach { color ->
                val name = color.attribute("name") ?: return@forEach
                val value = color.text

                if (name in BRAND_COLOR_NAMES) {
                    // Pin the color it resolves to now, before the colors it refers to change.
                    val resolved = resolve(value, values)
                    if (resolved != value && parseColorOrNull(resolved) != null) color.text = resolved
                    return@forEach
                }

                val argb = parseColorOrNull(value) ?: return@forEach
                val recolored = remapper.remap(argb) ?: return@forEach
                if (recolored != argb) {
                    color.text = formatColor(recolored)
                    changed++
                }

                // A color resource cannot add alpha to a reference, so translucent purples
                // keep the accent color also with system colors.
                val configs = configOf(path)
                val palette = SystemColors.paletteOf(argb)
                if (useSystemColors && configs != null && palette != null && (argb ushr 24) == 0xFF) {
                    val entry = (resourceId(ResourceType.COLOR, name) and 0xFFFF).toInt()
                    configs.forEach { config ->
                        systemColorEntries += SystemColorTable.Entry(
                            config,
                            entry,
                            name,
                            SystemColors.resourceId(palette, argb),
                        )
                    }
                    // On Android 16+ backgrounds take the Material surface token instead: a more specific
                    // configuration, which the loader prefers there.
                    val token = SystemColors.surfaceTokenId(argb)?.takeIf { palette == SystemColors.Palette.NEUTRAL }
                    if (token != null) {
                        configs.forEach { config ->
                            systemColorEntries += SystemColorTable.Entry(
                                config.copy(sdk = maxOf(config.sdk, SystemColors.SURFACE_TOKENS_SDK)),
                                entry,
                                name,
                                token,
                            )
                        }
                    }
                }
            }
        }
    }

    logger.info { "Recolored $changed color resources" }
    return systemColorEntries
}

private fun resolve(value: String, values: Map<String?, String>): String {
    var current = value
    repeat(10) {
        if (!current.startsWith("@color/")) return current
        current = values[current.removePrefix("@color/")] ?: return current
    }
    return current
}

/**
 * The background of the onboarding ("Welcome to Firefox" with the terms of use, and the next pages):
 * `OnboardingScreenKt.OnboardingBackground` paints the vector `nova_onboarding_background`. Its base color
 * and the stops of its five gradients (inlined by aapt as `$nova_onboarding_background__0..4`) are literals,
 * in drawable/ (light) and drawable-night/ (dark).
 *
 * Each purple literal becomes a reference to the palette color resource of the closest tone. Those are
 * recolored by [recolorResources] and replaced at runtime by the system color table, so the drawable follows
 * the chosen color, the system colors and the setting. The light clouds (#FCEEDE to white) stay as they are.
 */
private val ONBOARDING_BACKGROUND_COLORS = mapOf(
    // Light: the base, then the wave from its foot to its crest
    0xFCF5F0 to "novaGray5", // the background of Firefox
    0xFAECF1 to "novaVioletDesaturated0",
    0xF5D4F5 to "novaViolet10",
    0xEEAEFC to "novaViolet20",
    // Dark: the base, then the waves and clouds
    0x210340 to "fx_mobile_splashscreen_background", // #210340 itself in the night theme
    0x29074C to "photonInk80",
    0x3E126D to "photonViolet90",
    0x541D8F to "novaViolet60",
)

private fun recolorOnboardingBackground() {
    var changed = 0
    listDecodableFiles("res/drawable*/*nova_onboarding_background*.xml").forEach { path ->
        resourceXml(path).use { xml ->
            xml.elements().forEach { element ->
                // android:fillColor of the vector, android:color of the gradient stops
                listOf("android:fillColor", "android:color").forEach { attribute ->
                    val argb = parseColorOrNull(element.attribute(attribute)) ?: return@forEach
                    if ((argb ushr 24) != 0xFF) return@forEach
                    val name = ONBOARDING_BACKGROUND_COLORS[argb and 0xFFFFFF] ?: return@forEach
                    element.setAttribute(attribute, "@color/$name")
                    changed++
                }
            }
        }
    }
    if (changed == 0) logger.warning("The onboarding background was not found, it is not recolored")
    else logger.info { "Recolored $changed colors of the onboarding background" }
}

/** Writes the colors with system colors to the table [RuntimeExtension] loads. */
private fun addSystemColorTable(entries: List<SystemColorTable.Entry>) {
    if (entries.isEmpty()) throw PatchException("No colors found for system colors")

    val anyId = resourceId(ResourceType.COLOR, entries.first().name)
    val table = SystemColorTable.build(
        packageName = FIREFOX_PACKAGE,
        packageId = (anyId ushr 24).toInt() and 0xFF,
        colorTypeId = (anyId ushr 16).toInt() and 0xFF,
        entries = withNightCopies(entries.distinctBy { it.config to it.entry }),
    )
    resourceFile("assets/${RuntimeExtension.TABLE_ASSET}", copy = false).apply {
        parentFile.mkdirs()
        writeBytes(table)
    }
    logger.info {
        "Added ${entries.map { it.name }.distinct().size} system colors in " +
            "${entries.map { it.config }.distinct().size} configurations (${table.size} bytes)"
    }
}

/**
 * Adds a night copy of the colors that have none: a reference to a system color follows the night mode by
 * itself, but [RuntimeExtension] replaces the references by the colors of a palette picked in Settings, the
 * light or the dark one by the night mode of the configuration. The same references: nothing changes with
 * the system colors.
 */
private fun withNightCopies(entries: List<SystemColorTable.Entry>): List<SystemColorTable.Entry> {
    val withNight = entries.filter { it.config.night }.map { it.entry }.toSet()
    val copies = entries.filter { !it.config.night && it.entry !in withNight }.map {
        // The night qualifier implies API 8.
        it.copy(config = SystemColorTable.Config(night = true, sdk = maxOf(it.config.sdk, 8)))
    }
    return (entries + copies).distinctBy { it.config to it.entry }
}

// endregion

// region Setting (Settings > Customize > Material You colors)

private const val SETTING_TITLE = "fxaccent_system_colors_title"
private const val SETTING_SUMMARY = "fxaccent_system_colors_summary"
private const val RESTART_TITLE = "fxaccent_apply_system_colors_title"
private const val RESTART_SUMMARY = "fxaccent_apply_system_colors_summary"
private const val SETTING_VISIBLE = "fxaccent_system_colors_available"

/** The strings of the palette picker (PaletteActivity), in the order of [PaletteStrings]. */
private val PALETTE_STRINGS = listOf(
    "fxaccent_palette_title", "fxaccent_palette_summary", "fxaccent_palette_device", "fxaccent_palette_other",
    "fxaccent_palette_wallpaper", "fxaccent_palette_strength",
    "fxaccent_palette_neutral", "fxaccent_palette_soft", "fxaccent_palette_bright", "fxaccent_palette_bold",
    "fxaccent_palette_apply", "fxaccent_palette_follow_system",
)


/**
 * Adds a switch for system colors to the theme section of Settings > Customize, shown on Android 12+.
 * The preference screen persists it to the default shared preferences, where [RuntimeExtension] reads it.
 */
private fun addSystemColorsSetting() {
    val names = listOf(
        SETTING_TITLE, SETTING_SUMMARY, RESTART_TITLE, RESTART_SUMMARY,
        RuntimeExtension.PROMPT_MESSAGE, RuntimeExtension.PROMPT_ACTION,
        RuntimeExtension.CONFIRM_TITLE, RuntimeExtension.CONFIRM_MESSAGE, RuntimeExtension.CONFIRM_CANCEL,
    ) + PALETTE_STRINGS
    SettingStrings.BY_QUALIFIER.forEach { (qualifier, settingTexts) ->
        val promptTexts = PromptStrings.BY_QUALIFIER[qualifier]
            ?: throw PatchException("No popup texts for the language '$qualifier'")
        val paletteTexts = PaletteStrings.BY_QUALIFIER[qualifier]
            ?: throw PatchException("No palette texts for the language '$qualifier'")
        check(paletteTexts.size == PALETTE_STRINGS.size) { "Palette texts of '$qualifier'" }
        val texts = settingTexts + promptTexts + paletteTexts
        val path = if (qualifier.isEmpty()) "res/values/strings.xml" else "res/values-$qualifier/strings.xml"
        resourceXml(path, copy = false).use { strings ->
            names.zip(texts).forEach { (name, value) ->
                strings.root.appendChild("string") {
                    setAttribute("name", name)
                    text = SettingStrings.escape(value)
                }
            }
        }
    }
    mapOf("res/values/bools.xml" to "false", "res/values-v31/bools.xml" to "true").forEach { (path, value) ->
        resourceXml(path, copy = false).use { bools ->
            bools.root.appendChild("bool") {
                setAttribute("name", SETTING_VISIBLE)
                text = value
            }
        }
    }

    resourceXml("res/xml/customization_preferences.xml").use { xml ->
        val followDeviceTheme = xml.elements().firstOrNull {
            it.attribute("android:key")?.endsWith("pref_key_follow_device_theme") == true
        } ?: throw PatchException("Theme section not found in the customization settings")
        val themeCategory = followDeviceTheme.parent!!

        themeCategory.appendChild("androidx.preference.SwitchPreferenceCompat") {
            setAttribute("android:key", RuntimeExtension.PREFERENCE_KEY)
            setAttribute("android:defaultValue", "true")
            setAttribute("android:title", "@string/$SETTING_TITLE")
            setAttribute("android:summary", "@string/$SETTING_SUMMARY")
            setAttribute("app:iconSpaceReserved", "true")
            setAttribute("app:isPreferenceVisible", "@bool/$SETTING_VISIBLE")
        }

        // Opens PaletteActivity, the palette picker. Only with system colors on.
        themeCategory.appendChild("androidx.preference.Preference") {
            setAttribute("android:key", "pref_key_fxaccent_palette")
            setAttribute("android:title", "@string/${PALETTE_STRINGS[0]}")
            setAttribute("android:summary", "@string/${PALETTE_STRINGS[1]}")
            setAttribute("android:dependency", RuntimeExtension.PREFERENCE_KEY)
            setAttribute("app:iconSpaceReserved", "true")
            setAttribute("app:isPreferenceVisible", "@bool/$SETTING_VISIBLE")
            appendChild("intent") {
                setAttribute("android:targetPackage", FIREFOX_PACKAGE)
                setAttribute("android:targetClass", RuntimeExtension.PALETTE_ACTIVITY)
            }
        }

        // Opens the dialog that asks before RestartActivity: a preference with an intent starts it when clicked.
        themeCategory.appendChild("androidx.preference.Preference") {
            setAttribute("android:key", "pref_key_fxaccent_apply_system_colors")
            setAttribute("android:title", "@string/$RESTART_TITLE")
            setAttribute("android:summary", "@string/$RESTART_SUMMARY")
            setAttribute("app:iconSpaceReserved", "true")
            setAttribute("app:isPreferenceVisible", "@bool/$SETTING_VISIBLE")
            appendChild("intent") {
                setAttribute("android:targetPackage", FIREFOX_PACKAGE)
                setAttribute("android:targetClass", RuntimeExtension.CONFIRM_ACTIVITY)
            }
        }
    }

    // In its own process, so it outlives the processes of Firefox it stops.
    resourceXml("AndroidManifest.xml").use { manifest ->
        manifest.elements("application").first().appendChild("activity") {
            setAttribute("android:name", RuntimeExtension.RESTART_ACTIVITY)
            setAttribute("android:process", ":fxaccent_restart")
            setAttribute("android:exported", "false")
            setAttribute("android:excludeFromRecents", "true")
            setAttribute("android:noHistory", "true")
            setAttribute("android:theme", "@android:style/Theme.NoDisplay")
        }
        manifest.elements("application").first().appendChild("activity") {
            setAttribute("android:name", RuntimeExtension.CONFIRM_ACTIVITY)
            setAttribute("android:exported", "false")
            setAttribute("android:excludeFromRecents", "true")
            setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
        }
        manifest.elements("application").first().appendChild("activity") {
            setAttribute("android:name", RuntimeExtension.PALETTE_ACTIVITY)
            setAttribute("android:exported", "false")
            setAttribute("android:theme", "@android:style/Theme.DeviceDefault.DayNight")
        }
    }
    logger.info { "Added the system colors setting and the restart to Settings > Customize" }
}

private const val FIREFOX_PACKAGE = "org.mozilla.firefox"

/**
 * Adds `fxShow(View, message, action, onAction)` to Firefox's snackbar delegate, the popup of "Tab closed /
 * Undo": [RuntimeExtension] calls it to offer a restart after the system colors change. The method it calls
 * has a name R8 changes between versions, so it is found by its parameters.
 */
private fun addRestartPrompt() {
    val string = "Ljava/lang/String;"
    val classDef = classDefByOrNull(RuntimeExtension.SNACKBAR_CLASS)
    val show = classDef?.methods?.firstOrNull { method ->
        val parameters = method.parameterTypes.map { it.toString() }
        AccessFlags.PUBLIC.isSet(method.accessFlags) && !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.returnType == "V" && parameters.size == 9 &&
            parameters[0] == "Landroid/view/View;" && parameters[1] == string && parameters[2] == string &&
            parameters[3].startsWith("L") && parameters[4] == "I" && parameters[5] == "Z" &&
            parameters[6] == string && parameters[7] == "Z" && parameters[8] == "Lkotlin/jvm/functions/Function1;"
    }
    val constructor = classDef?.methods?.any {
        it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/View;")
    } == true
    if (classDef == null || show == null || !constructor) {
        logger.warning("Firefox's snackbar was not found: no popup offers a restart after the system colors change")
        return
    }

    val showReference = "${classDef.type}->${show.name}(${show.parameterTypes.joinToString("")})V"
    // Arguments: anchor, message, no second line, no text overflow, long duration (like "Tab closed"),
    // not an error, the action, no close button, the action callback.
    mutableClassDefBy(classDef).addSmaliMethod(
        "public static fxShow(Landroid/view/View;Ljava/lang/String;Ljava/lang/String;Lkotlin/jvm/functions/Function1;)V",
        """
            .registers 14
            new-instance v0, ${classDef.type}
            invoke-direct { v0, p0 }, ${classDef.type}-><init>(Landroid/view/View;)V
            move-object v1, p0
            move-object v2, p1
            const/4 v3, 0x0
            const/4 v4, 0x0
            const/4 v5, 0x0
            const/4 v6, 0x0
            move-object v7, p2
            const/4 v8, 0x0
            move-object v9, p3
            invoke-virtual/range { v0 .. v9 }, $showReference
            return-void
        """,
    )
    logger.info { "Added the popup offering a restart after the system colors change" }
}

/** Calls `FxColors.install(this)` first in `FenixApplication.onCreate()`. */
private fun installRuntime() {
    val application = classDefByOrNull(APPLICATION_CLASS)
        ?: throw PatchException("$APPLICATION_CLASS not found")
    val onCreate = mutableClassDefBy(application).methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
    } ?: throw PatchException("$APPLICATION_CLASS.onCreate() not found")

    // p0 of an instance method is its last register.
    val thisRegister = onCreate.implementation!!.registerCount - 1
    onCreate.addInstructions(0, "invoke-static/range { v$thisRegister .. v$thisRegister }, ${RuntimeExtension.INSTALL}")
}

private const val APPLICATION_CLASS = "Lorg/mozilla/fenix/FenixApplication;"

// endregion

// region Page loading background

private const val ENGINE_VIEW_CLASS = "Lmozilla/components/browser/engine/gecko/GeckoEngineView;"

/**
 * While a page loads, GeckoView is covered with #2A2A2E (dark) or white (light), hard-coded in
 * `GeckoEngineView.setColorScheme`. With system colors, use the color of the background of Firefox:
 * the tone of Nova Gray 75 (dark) and Nova Gray 5 (light) in the neutral system palette.
 */
private fun recolorPageLoadingCover(host: MutableClass) {
    val classDef = classDefByOrNull(ENGINE_VIEW_CLASS) ?: run {
        logger.warning("$ENGINE_VIEW_CLASS not found, the page loading background is not recolored")
        return
    }
    val covers = mapOf(
        0xFF2A2A2E.toInt() to 0xFF1D1B1F.toInt(),
        0xFFFFFFFF.toInt() to 0xFFF7F6FB.toInt(),
    )

    var changed = 0
    mutableClassDefBy(classDef).methods.forEach { method ->
        val instructions = method.implementation?.instructions?.toList() ?: return@forEach
        instructions.withIndex().reversed().forEach { (index, instruction) ->
            val next = instructions.getOrNull(index + 1) ?: return@forEach
            val reference = (next as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEach
            if (reference.name != "coverUntilFirstPaint") return@forEach
            if (instruction.opcode !in setOf(Opcode.CONST, Opcode.CONST_4, Opcode.CONST_16)) return@forEach
            val color = (instruction as NarrowLiteralInstruction).narrowLiteral
            val surface = covers[color] ?: return@forEach
            val register = (instruction as OneRegisterInstruction).registerA

            val helper = SystemColors.addIntHelper(host, SystemColors.dynamicKey(SystemColors.Palette.NEUTRAL, surface))
            method.addInstructions(
                index + 1,
                """
                    invoke-static/range { v$register .. v$register }, $helper
                    move-result v$register
                """,
            )
            changed++
        }
    }
    if (changed == 0) logger.warning("The page loading background was not found, it is not recolored")
    else logger.info { "Recolored $changed page loading backgrounds" }
}

// endregion

// region Cards (surfaceBright)

/** Index (from 0) of `surfaceBright` in the parameters of `lightColorScheme` / `darkColorScheme` of Material 3. */
private const val SURFACE_BRIGHT_PARAMETER = 29

/** `lightColorScheme` / `darkColorScheme` after R8: 36 colors, then the two masks of default arguments. */
private val COLOR_SCHEME_PARAMETERS = List(36) { "J" } + listOf("I", "I")

/**
 * The cards of the main menu, the tab tray and the homepage use `surfaceBright` of the color schemes of
 * AcornColors.kt: white in the light theme, novaGray65 in the dark one. White is not mapped, since text and
 * icons use it too, so only the `surfaceBright` argument of the light and dark scheme builders is replaced:
 * by the system color of cards (surface_bright) on Android 16+, by its own tone before.
 */
private fun recolorSurfaceBright(host: MutableClass) {
    // The color stored into each field of NovaColors: const-wide <ARGB>, Color(J)J, sput-wide <field>.
    // The low 32 bits: the literals already patched for system colors have their key in the high ones.
    val novaColors = mutableMapOf<String, Int>()
    host.methods.firstOrNull { it.name == "<clinit>" }?.implementation?.instructions?.toList()?.let { instructions ->
        instructions.forEachIndexed { index, instruction ->
            if (instruction.opcode !in WIDE_CONST_OPCODES) return@forEachIndexed
            val value = (instruction as WideLiteralInstruction).wideLiteral
            storedField(instructions, index)?.let { novaColors.putIfAbsent(it.name, value.toInt()) }
        }
    }

    val helper = SystemColors.packedHelper(host)
    val patches = mutableListOf<() -> Unit>()
    classDefForEach { classDef ->
        if (classDef.sourceFile != "AcornColors.kt") return@classDefForEach
        classDef.methods.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            instructions.forEachIndexed { index, instruction ->
                if (instruction.opcode != Opcode.INVOKE_STATIC_RANGE) return@forEachIndexed
                val reference = (instruction as ReferenceInstruction).reference as MethodReference
                if (reference.parameterTypes.map { it.toString() } != COLOR_SCHEME_PARAMETERS) return@forEachIndexed

                val register = (instruction as RegisterRangeInstruction).startRegister + 2 * SURFACE_BRIGHT_PARAMETER
                val field = novaFieldIn(instructions, index, register) ?: return@forEachIndexed
                if (field.definingClass != host.type) return@forEachIndexed
                val argb = novaColors[field.name] ?: return@forEachIndexed
                val key = SystemColors.surfaceBrightKey(argb) ?: return@forEachIndexed
                val encoded = (key.toLong() shl 32) or (argb.toLong() and 0xFFFFFFFFL)

                patches += {
                    mutableClassDefBy(classDef).methods.first {
                        it.name == method.name && it.returnType == method.returnType &&
                            it.parameterTypes.map(CharSequence::toString) ==
                            method.parameterTypes.map(CharSequence::toString)
                    }.addInstructions(
                        index,
                        """
                            const-wide v$register, ${encoded}L
                            invoke-static/range { v$register .. v${register + 1} }, $helper
                            move-result-wide v$register
                        """,
                    )
                }
            }
        }
    }

    // The light and the dark scheme. The private scheme has its own violet, already mapped.
    if (patches.size != 2) {
        logger.warning("Found ${patches.size} color schemes with white or gray cards instead of 2, the cards are not recolored")
        return
    }
    patches.forEach { it() }
    logger.info { "Recolored the cards (surfaceBright) of ${patches.size} color schemes" }
}

/**
 * The field whose value is in the wide register [register] at [index]: follows the `move-wide` back to
 * the `sget-wide` that read it.
 */
private fun novaFieldIn(instructions: List<Instruction>, index: Int, register: Int): FieldReference? {
    var wanted = register
    for (i in index - 1 downTo 0) {
        val instruction = instructions[i]
        if (instruction !is OneRegisterInstruction || instruction.registerA != wanted) continue
        when (instruction.opcode) {
            Opcode.MOVE_WIDE, Opcode.MOVE_WIDE_FROM16, Opcode.MOVE_WIDE_16 ->
                wanted = (instruction as TwoRegisterInstruction).registerB
            Opcode.SGET_WIDE -> return (instruction as ReferenceInstruction).reference as FieldReference
            else -> return null
        }
    }
    return null
}

// endregion

// region Search engine button (surfaceContainer)

/** Index (from 0) of `surfaceContainerLowest` in the constructor of the Material 3 `ColorScheme`. */
private const val SURFACE_CONTAINER_LOWEST_FIELD = 35

/** Index (from 0) of `surfaceContainer` in the constructor of the Material 3 `ColorScheme`. */
private const val SURFACE_CONTAINER_FIELD = 31

/** The constructor of `ColorScheme` after R8: 48 colors. */
private val COLOR_SCHEME_FIELDS = List(48) { "J" }

/**
 * The round button of the search engine in the address bar uses `surfaceContainerLowest`: white in the
 * light theme and nearly black in the dark one, the only surface that ignores the system colors. It reads
 * `surfaceContainer` instead, the color of the toolbar around the address field (already recolored): lighter
 * than the field in the light theme, darker in the dark one. Only while system colors are on, so the switch
 * still gives the original button.
 */
private fun recolorSearchSelector(host: MutableClass) {
    // The type of ColorScheme: the return type of the scheme builders that AcornColors.kt calls.
    var schemeType: String? = null
    classDefForEach { classDef ->
        if (schemeType != null || classDef.sourceFile != "AcornColors.kt") return@classDefForEach
        classDef.methods.forEach { method ->
            method.implementation?.instructions?.forEach { instruction ->
                if (instruction.opcode != Opcode.INVOKE_STATIC_RANGE) return@forEach
                val reference = (instruction as ReferenceInstruction).reference as MethodReference
                if (reference.parameterTypes.map { it.toString() } == COLOR_SCHEME_PARAMETERS) {
                    schemeType = reference.returnType
                }
            }
        }
    }
    val scheme = schemeType?.let { classDefByOrNull(it) } ?: run {
        logger.warning("ColorScheme not found, the search engine button is not recolored")
        return
    }

    // The fields in the order of the constructor arguments, which is the order of the properties.
    val fields = scheme.methods.firstOrNull {
        it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == COLOR_SCHEME_FIELDS
    }?.implementation?.instructions
        ?.filter { it.opcode == Opcode.IPUT_WIDE }
        ?.map { ((it as ReferenceInstruction).reference as FieldReference).name }
    if (fields == null || fields.size != COLOR_SCHEME_FIELDS.size) {
        logger.warning("The fields of ColorScheme were not found, the search engine button is not recolored")
        return
    }
    val lowest = fields[SURFACE_CONTAINER_LOWEST_FIELD]
    val surfaceContainer = fields[SURFACE_CONTAINER_FIELD]

    val found = mutableListOf<Pair<ClassDef, Map<Method, List<IndexedValue<Instruction>>>>>()
    classDefForEach { classDef ->
        if (classDef.sourceFile != "SearchSelector.kt") return@classDefForEach
        val reads = classDef.methods.associateWith { method ->
            method.implementation?.instructions?.withIndex()?.filter { (_, instruction) ->
                instruction.opcode == Opcode.IGET_WIDE &&
                    ((instruction as ReferenceInstruction).reference as FieldReference).let {
                        it.definingClass == scheme.type && it.name == lowest
                    }
            }.orEmpty()
        }.filterValues { it.isNotEmpty() }
        if (reads.isNotEmpty()) found += classDef to reads
    }

    // Returns surfaceContainer of the scheme with system colors (Android 12+ and the setting on), else the original.
    host.addSmaliMethod(
        "public static fxSearchSelectorColor(${scheme.type})J",
        """
            .registers 3
            sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
            const/16 v1, 0x1f
            if-lt v0, v1, :original
            invoke-static { }, ${RuntimeExtension.ENABLED}
            move-result v0
            if-eqz v0, :original
            iget-wide v0, p0, ${scheme.type}->$surfaceContainer:J
            return-wide v0
            :original
            iget-wide v0, p0, ${scheme.type}->$lowest:J
            return-wide v0
        """,
    )
    val helper = "${host.type}->fxSearchSelectorColor(${scheme.type})J"

    var count = 0
    found.forEach { (classDef, reads) ->
        val mutableClass = mutableClassDefBy(classDef)
        reads.forEach { (method, indexed) ->
            val mutableMethod = mutableClass.methods.first {
                it.name == method.name && it.returnType == method.returnType &&
                    it.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString)
            }
            // From the last one: inserting shifts the indices after it.
            indexed.sortedByDescending { it.index }.forEach { (index, instruction) ->
                val registers = instruction as TwoRegisterInstruction
                mutableMethod.replaceInstruction(
                    index,
                    "invoke-static/range { v${registers.registerB} .. v${registers.registerB} }, $helper",
                )
                mutableMethod.addInstructions(index + 1, "move-result-wide v${registers.registerA}")
                count++
            }
        }
    }
    if (count == 0) {
        logger.warning("The search engine button was not found, it is not recolored")
        return
    }
    logger.info { "Recolored the search engine button (surfaceContainer), $count place(s)" }
}

// endregion

// region Bytecode (Compose UI)

/**
 * Replaces the purple color literals of the Compose color palettes.
 *
 * With [useSystemColors], every literal is followed by a call that returns the system color of the
 * same tone on Android 12+, and the recolored accent color otherwise.
 *
 * @return The static fields of NovaColors that held a purple, with their original packed Compose color,
 * and NovaColors, which has the helpers.
 */
private fun recolorCompose(
    remapper: ColorRemapper,
    useSystemColors: Boolean,
): Pair<Map<FieldReference, Long>, MutableClass> {
    val classes = mutableListOf<ClassDef>()
    classDefForEach { if (it.sourceFile in COLOR_SOURCE_FILES) classes += it }

    val novaClass = classes.firstOrNull { classDef ->
        classDef.sourceFile == NOVA_COLORS_SOURCE_FILE &&
            classDef.methods.any { findColorLiterals(it, remapper).isNotEmpty() }
    } ?: throw PatchException("No purple colors found in NovaColors. This version of Firefox is not supported.")

    // The helpers are added to NovaColors, which every patched class already uses.
    val host = mutableClassDefBy(novaClass)
    val dynamicColor = if (useSystemColors) SystemColors.addHelpers(host) else null

    val novaFields = mutableMapOf<FieldReference, Long>()
    var novaChanged = 0
    var changed = 0

    classes.forEach { classDef ->
        // Only make a class mutable when it has something to change.
        if (classDef.methods.none { method -> findColorLiterals(method, remapper).isNotEmpty() }) return@forEach

        val isNova = classDef === novaClass

        // A copy: helpers can be added to the class while its methods are patched.
        mutableClassDefBy(classDef).methods.toList().forEach methods@{ method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@methods

            // From the last to the first, so inserted instructions do not move the next ones.
            findColorLiterals(method, remapper).sortedByDescending { it.index }.forEach { literal ->
                if (isNova) {
                    storedField(instructions, literal.index)?.let { novaFields[it] = packed(literal.original) }
                    novaChanged++
                }
                patchLiteral(method, literal, host, dynamicColor)
                changed++
            }
        }

        logger.info { "Recolored ${classDef.type} (${classDef.sourceFile})" }
    }

    logger.info {
        "Recolored $changed color literals, $novaChanged of them in NovaColors" +
            if (useSystemColors) ", with system colors on Android 12+" else ""
    }

    return novaFields to host
}

private fun patchLiteral(
    method: MutableMethod,
    literal: ColorLiteral,
    host: MutableClass,
    dynamicColor: String?,
) {
    val register = literal.register
    val palette = SystemColors.paletteOf(literal.original)

    when (literal.kind) {
        LiteralKind.ARGB_LONG -> {
            if (dynamicColor == null || palette == null) {
                method.replaceInstruction(
                    literal.index,
                    BuilderInstruction51l(Opcode.CONST_WIDE, register, literal.recolored.toLong() and 0xFFFFFFFFL),
                )
                return
            }
            // High 32 bits: the system tone. Low 32 bits: the fallback color.
            val key = SystemColors.dynamicKey(palette, literal.original)
            val encoded = (key.toLong() shl 32) or (literal.recolored.toLong() and 0xFFFFFFFFL)
            method.replaceInstruction(literal.index, BuilderInstruction51l(Opcode.CONST_WIDE, register, encoded))
            method.addInstructions(
                literal.index + 1,
                """
                    invoke-static/range { v$register .. v${register + 1} }, $dynamicColor
                    move-result-wide v$register
                """,
            )
        }

        LiteralKind.ARGB_INT -> {
            method.replaceInstruction(literal.index, BuilderInstruction31i(Opcode.CONST, register, literal.recolored))
            if (dynamicColor == null || palette == null) return

            val helper = SystemColors.addIntHelper(host, SystemColors.dynamicKey(palette, literal.original))
            method.addInstructions(
                literal.index + 1,
                """
                    invoke-static/range { v$register .. v$register }, $helper
                    move-result v$register
                """,
            )
        }

        // Not used by Firefox 162. Recolored without system colors.
        LiteralKind.PACKED -> method.replaceInstruction(
            literal.index,
            BuilderInstruction51l(Opcode.CONST_WIDE, register, packed(literal.recolored)),
        )
    }
}

private val WIDE_CONST_OPCODES = setOf(
    Opcode.CONST_WIDE_16,
    Opcode.CONST_WIDE_32,
    Opcode.CONST_WIDE,
    Opcode.CONST_WIDE_HIGH16,
)

private enum class LiteralKind {
    /** `const-wide vX, 0xAARRGGBB` for `Color(Long)`. */
    ARGB_LONG,

    /** `const vX, 0xAARRGGBB` for `Color(Int)`. */
    ARGB_INT,

    /** `const-wide vX, 0xAARRGGBB00000000`, a Compose color folded by R8. */
    PACKED,
}

private class ColorLiteral(
    val index: Int,
    val register: Int,
    val kind: LiteralKind,
    val original: Int,
    val recolored: Int,
)

/**
 * Finds the color literals of a method that [remapper] recolors.
 *
 * Compose compiles `Color(0xFF764EDD)` to `const-wide vX, 0xff764eddL` followed by a call to
 * `Color(J)J`, and `Color(0x66180E30)` (an Int) to `const vX, 0x66180e30` followed by `Color(I)J`.
 * A color that R8 folded into its packed form (ARGB << 32) is recognized as well.
 */
private fun findColorLiterals(method: Method, remapper: ColorRemapper): List<ColorLiteral> {
    val instructions = method.implementation?.instructions?.toList() ?: return emptyList()

    return instructions.mapIndexedNotNull { index, instruction ->
        val register = (instruction as? OneRegisterInstruction)?.registerA ?: return@mapIndexedNotNull null

        val (kind, argb) = when {
            // NarrowLiteralInstruction extends WideLiteralInstruction in dexlib2: check the opcode,
            // or a 32-bit `const` would be rewritten as a `const-wide` and fail verification.
            instruction.opcode in WIDE_CONST_OPCODES && instruction is WideLiteralInstruction -> {
                val value = instruction.wideLiteral
                when {
                    // 0xAARRGGBB with a visible alpha.
                    value in 0x01000000L..0xFFFFFFFFL -> LiteralKind.ARGB_LONG to value.toInt()
                    value != 0L && (value and 0xFFFFFFFFL) == 0L -> LiteralKind.PACKED to (value ushr 32).toInt()
                    else -> return@mapIndexedNotNull null
                }
            }

            instruction.opcode == Opcode.CONST && instruction is NarrowLiteralInstruction &&
                isColorFromInt(instructions.getOrNull(index + 1)) ->
                LiteralKind.ARGB_INT to instruction.narrowLiteral

            else -> return@mapIndexedNotNull null
        }

        val recolored = remapper.remap(argb) ?: return@mapIndexedNotNull null
        ColorLiteral(index, register, kind, argb, recolored)
    }
}

/** Whether the instruction is a call of `Color(I)J`. */
private fun isColorFromInt(instruction: Instruction?): Boolean {
    if (instruction?.opcode != Opcode.INVOKE_STATIC) return false
    val reference = (instruction as ReferenceInstruction).reference as? MethodReference ?: return false
    return reference.returnType == "J" && reference.parameterTypes.map { it.toString() } == listOf("I")
}

/** The static field the color created at [index] is stored in, if it is stored right after. */
private fun storedField(instructions: List<Instruction>, index: Int): FieldReference? =
    instructions.subList(index + 1, minOf(index + 6, instructions.size))
        .firstOrNull { it.opcode == Opcode.SPUT_WIDE }
        ?.let { (it as ReferenceInstruction).reference as FieldReference }

/** The Compose `Color` value of an sRGB color. */
private fun packed(argb: Int) = (argb.toLong() and 0xFFFFFFFFL) shl 32

/**
 * The tab group palette reads the purple of NovaColors. Puts the original purple back there,
 * so 'purple' tab groups stay purple.
 */
private fun restoreTabGroupColors(novaFields: Map<FieldReference, Long>) {
    val classDef = classDefByOrNull(TAB_GROUP_PALETTE_CLASS) ?: run {
        logger.warning("$TAB_GROUP_PALETTE_CLASS not found, tab group colors are not restored")
        return
    }

    fun originalOf(instruction: Instruction): Long? {
        if (instruction.opcode != Opcode.SGET_WIDE) return null
        val field = (instruction as ReferenceInstruction).reference as FieldReference
        return novaFields.entries.firstOrNull { (novaField, _) ->
            novaField.definingClass == field.definingClass && novaField.name == field.name
        }?.value
    }

    val hasPurple = classDef.methods.any { method ->
        method.implementation?.instructions?.any { originalOf(it) != null } == true
    }
    if (!hasPurple) return

    var restored = 0
    mutableClassDefBy(classDef).methods.forEach { method ->
        val instructions = method.implementation?.instructions?.toList() ?: return@forEach
        instructions.forEachIndexed { index, instruction ->
            val original = originalOf(instruction) ?: return@forEachIndexed
            val register = (instruction as OneRegisterInstruction).registerA
            method.replaceInstruction(index, BuilderInstruction51l(Opcode.CONST_WIDE, register, original))
            restored++
        }
    }

    logger.info { "Kept $restored purple colors of tab groups" }
}

// endregion
