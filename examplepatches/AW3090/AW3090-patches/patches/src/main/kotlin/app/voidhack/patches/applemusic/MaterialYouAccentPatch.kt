package app.voidhack.patches.applemusic

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.resource.ResourceType.COLOR
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Element
import kotlin.math.pow

private const val RESOURCES = "Landroid/content/res/Resources;"
private const val ACCENT_HOOK = "Lapp/voidhack/extension/applemusic/appearance/AccentOverride;"
private const val ACCENT_METHOD = "voidhackWithMaterialYouAccent"
private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val ACCENT_FILL = "@color/voidhack_material_you_accent_fill"
private const val SYSTEM_ACCENT_LIGHT = "0x106003f" // android.R.color.system_accent1_600
private const val SYSTEM_ACCENT_DARK = "0x106003b" // android.R.color.system_accent1_200

private val hexColor = Regex("#?[0-9a-fA-F]{6}")

private fun ResourcePatchContext.applySystemAccentColors() {
    for (directory in listOf("values", "values-v31", "values-night-v31")) {
        val path = "$directory/voidhack_material_you_accent.xml"
        val source = checkNotNull(AppleColors::class.java.getResourceAsStream("/applemusic/accent/$path"))
        source.use { input ->
            document(input).use { overlay ->
                document("res/$directory/colors.xml").use { colors ->
                    val entries = overlay.getElementsByTagName("color")
                    for (index in 0 until entries.length) {
                        colors.documentElement.appendChild(colors.importNode(entries.item(index), true))
                    }
                }
            }
        }
    }
}

private fun ResourcePatchContext.applyCustomAccentColors(accent: String) {
    val fill = whiteTextFill(accent)
    val colorsByDirectory = mapOf(
        "values" to mapOf(
            "key_color_light" to accent,
            "key_color_dark" to accent,
            "voidhack_custom_accent" to accent,
            "voidhack_material_you_accent_fill" to fill,
            "entitled_live_bg" to "#0088ff",
        ),
        "values-night" to mapOf("entitled_live_bg" to "#0091ff"),
    )
    for ((directory, replacements) in colorsByDirectory) {
        document("res/$directory/colors.xml").use { colors ->
            val entries = colors.getElementsByTagName("color")
            val byName = (0 until entries.length).map { entries.item(it) as Element }
                .associateBy { it.getAttribute("name") }
            for ((name, value) in replacements) {
                val color = byName[name] ?: colors.createElement("color").apply {
                    setAttribute("name", name)
                    colors.documentElement.appendChild(this)
                }
                color.textContent = value
            }
        }
    }
}

// Keep the selected hue on filled buttons while maintaining 4.5:1 contrast with white labels.
private fun whiteTextFill(accent: String): String {
    val rgb = accent.drop(1).chunked(2).map { it.toInt(16) }.toIntArray()
    fun linear(channel: Int): Double {
        val value = channel / 255.0
        return if (value <= 0.04045) value / 12.92 else ((value + 0.055) / 1.055).pow(2.4)
    }
    while (0.2126 * linear(rgb[0]) + 0.7152 * linear(rgb[1]) + 0.0722 * linear(rgb[2]) > 1.05 / 4.5 - 0.05) {
        for (i in rgb.indices) rgb[i] = rgb[i] * 95 / 100
    }
    return "#%02x%02x%02x".format(rgb[0], rgb[1], rgb[2])
}

private fun materialYouAccentResources(customColor: () -> String?) = resourcePatch {
    execute {
        val accent = customColor()
        if (accent == null) applySystemAccentColors() else applyCustomAccentColors(accent)

        // These selectors use white text, including in the dark theme.
        for (name in listOf(
            "button_a_background",
            "button_a_background_lyrics_search",
            "button_onboard_background",
            "buttonc_bg_selector",
        )) {
            document("res/drawable/$name.xml").use { drawable ->
                val fills = drawable.getElementsByTagName("solid")
                for (index in 0 until fills.length) {
                    val fill = fills.item(index) as Element
                    if (fill.getAttributeNS(ANDROID_NS, "color") in
                        listOf("@color/color_primary", "@color/color_primary_pressed")
                    ) {
                        fill.setAttributeNS(ANDROID_NS, "android:color", ACCENT_FILL)
                    }
                }
            }
        }

        document("res/values/styles.xml").use { styles ->
            val contrastItems = mapOf(
                "ActionModeStyle" to "background",
                "ConcertTooltipStyle" to "android:backgroundTint",
            )
            val entries = styles.getElementsByTagName("style")
            for (index in 0 until entries.length) {
                val style = entries.item(index) as Element
                val itemName = contrastItems[style.getAttribute("name")] ?: continue
                val items = style.getElementsByTagName("item")
                val item = (0 until items.length).map { items.item(it) as Element }
                    .single { it.getAttribute("name") == itemName }
                item.textContent = ACCENT_FILL
            }
        }
        document("res/layout/fragment_dialog_host.xml").use { layout ->
            val views = layout.getElementsByTagName("androidx.constraintlayout.widget.ConstraintLayout")
            val actionMode = (0 until views.length).map { views.item(it) as Element }
                .single { it.getAttributeNS(ANDROID_NS, "id") == "@id/action_mode" }
            actionMode.setAttributeNS(ANDROID_NS, "android:background", ACCENT_FILL)
        }
    }
}

private object AppleColors : Fingerprint(
    name = "toString",
    parameters = emptyList(),
    returnType = "Ljava/lang/String;",
    filters = listOf(string("AppleColors(systemBlack="), string(", keyColor=")),
)

private object LibraryButtonColors : Fingerprint(
    filters = listOf(
        resourceLiteral(COLOR, "color_primary"),
        opcode(Opcode.INVOKE_STATIC, MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT_WIDE, MatchAfterImmediately()),
        resourceLiteral(COLOR, "white", location = MatchAfterImmediately()),
        opcode(Opcode.INVOKE_STATIC, MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT_WIDE, MatchAfterImmediately()),
        methodCall(name = "<init>", parameters = listOf("J", "J", "J", "J")),
    ),
)

private object SearchTabIndicator : Fingerprint(
    returnType = "V",
    filters = listOf(
        literal(-1895596205), // Compose group key for TabRowDefaults.PrimaryIndicator.
        opcode(Opcode.SGET_OBJECT),
        opcode(Opcode.INVOKE_STATIC, MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT_WIDE, MatchAfterImmediately()),
        opcode(Opcode.SGET_OBJECT, MatchAfterImmediately()),
    ),
    custom = { method, _ ->
        method.parameterTypes.size == 7 && method.parameterTypes.take(4) == listOf("F", "F", "I", "J")
    },
)

private fun BytecodePatchContext.patchSearchTabIndicator(button: Match) {
    // Both Search tab rows in 7.1 use Material's primary token for the underline.
    // Reuse Apple's colorResource(color_primary) call before the button fill is darkened.
    val source = button.method.instructions
    val primaryIndex = button.instructionMatches.first().index
    val primary = (source[primaryIndex] as NarrowLiteralInstruction).narrowLiteral
    val colorResource = (source[primaryIndex + 1] as ReferenceInstruction).reference as MethodReference

    val indicator = SearchTabIndicator.method
    val index = SearchTabIndicator.instructionMatches[1].index
    val code = indicator.instructions
    val token = (code[index] as OneRegisterInstruction).registerA
    val call = code[index + 1] as FiveRegisterInstruction
    check(call.registerCount == 2 && call.registerC == token &&
        colorResource.parameterTypes == listOf(indicator.parameterTypes[4], "I") && colorResource.returnType == "J"
    ) { "Unexpected Search tab color lookup." }
    indicator.replaceInstruction(index, "const v$token, $primary")
    indicator.replaceInstruction(index + 1, "invoke-static {v${call.registerD}, v$token}, $colorResource")
}

private object AnthemTheme : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = RESOURCES, name = "getBoolean", parameters = listOf("I"), returnType = "Z"),
        methodCall(definingClass = "Lkotlin/Pair;", name = "component1", parameters = emptyList()),
        methodCall(definingClass = "Lkotlin/Pair;", name = "component2", parameters = emptyList()),
    ),
    custom = { method, _ ->
        val parameters = method.parameterTypes
        parameters.size == 5 && parameters[0] == "Z" && parameters[3] == "I" && parameters[4] == "I"
    },
)

@Suppress("unused")
val materialYouAccentPatch = bytecodePatch(
    name = "Material You accent",
    description = "Sets Apple Music's accent to a custom HEX color or the Android 12+ system palette.",
    default = false,
) {
    dependsOn(recordApplied("Material You accent"))
    category("Appearance")

    compatibleWith(appleMusicCompatibility)
    val customAccentColor by stringOption(
        key = "customAccentColor",
        default = "",
        title = "Custom accent color",
        description = "Enter a six-digit HEX color, such as #12AB67. Leave empty to use Material You.",
        required = false,
        validator = { it.isNullOrBlank() || hexColor.matches(it.trim()) },
    )
    fun accent(): String? = customAccentColor?.trim()?.takeIf { it.isNotEmpty() }
        ?.let { "#" + it.removePrefix("#") }
    extendWith("extensions/extension.mpe")
    dependsOn(appleMusicSettingsPatch, materialYouAccentResources(::accent))

    execute {
        // Lets the user override this at runtime from the app's own Settings > Appearance,
        // without rebuilding the APK. See AccentPreferences / MaterialYouAccent in the extension.
        enableSettingsEntry("materialYouAccent")
        mutableClassDefBy("Lcom/apple/android/music/AppleMusicApplication;")
            .methods.first { it.name == "onCreate" }
            .addInstruction(0, "invoke-static/range {p0 .. p0}, $ACCENT_HOOK->init(Landroid/app/Application;)V")

        val colors = AppleColors.classDef
        val customColor = accent()
        val version = packageMetadata.versionName
        val use710Palette = version == APPLE_MUSIC_710_BETA || version == APPLE_MUSIC_710
        colors.addAccentCopy(customColor, if (use710Palette) 57 else 56)
        AnthemTheme.method.applyMaterialYouAccent(colors.type, if (use710Palette) "v6" else "v5")
        val buttons = LibraryButtonColors.matchAll().toList()
        check(buttons.size >= 3) { "Expected at least 3 Compose accent buttons, found ${buttons.size}." }
        if (use710Palette) patchSearchTabIndicator(buttons.first())
        for (button in buttons) {
            val index = button.instructionMatches.first().index
            val code = button.method.instructions
            // A color picked in settings replaces the result. Added first so the indices below stay valid.
            val wide = (code[index + 2] as OneRegisterInstruction).registerA
            button.method.addInstructions(
                index + 3,
                """
                    invoke-static/range {v$wide .. v${wide + 1}}, $ACCENT_HOOK->composeColor(J)J
                    move-result-wide v$wide
                """,
            )
            if (customColor != null) {
                // A Compose sRGB color stores ARGB in the high 32 bits of a long.
                val result = (code[index + 2] as OneRegisterInstruction).registerA
                val fill = whiteTextFill(customColor).drop(1)
                button.method.replaceInstruction(index + 2, "const-wide v$result, 0xff${fill}00000000L")
                continue
            }
            val register = (code[index] as OneRegisterInstruction).registerA
            // These Compose buttons pair color_primary with white text in both themes.
            button.method.addInstructionsWithLabels(
                index,
                """
                    sget v$register, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
                    add-int/lit8 v$register, v$register, -0x1f
                    if-ltz v$register, :stock
                    const v$register, $SYSTEM_ACCENT_LIGHT
                    goto :readColor
                """,
                ExternalLabel("stock", code[index]),
                ExternalLabel("readColor", code[index + 1]),
            )
        }
    }
}

private fun MutableMethod.applyMaterialYouAccent(palette: String, resourcesRegister: String) {
    val code = instructions
    fun castIndex(type: String) = code.indices.single { index ->
        val instruction = code[index]
        instruction.opcode == Opcode.CHECK_CAST &&
            ((instruction as ReferenceInstruction).reference as TypeReference).type == type
    }

    val resourcesCast = castIndex(RESOURCES)
    val paletteCast = castIndex(palette)
    check(resourcesCast < paletteCast && checkNotNull(implementation).registerCount == 12 &&
        (code[resourcesCast] as OneRegisterInstruction).registerA == 1 &&
        (code[paletteCast] as OneRegisterInstruction).registerA == 1
    ) { "Unexpected Apple Music theme register layout." }

    // The theme already reads Compose's resources. Keep them until the palette is selected.
    addInstructions(
        paletteCast + 1,
        """
            invoke-virtual {v1, $resourcesRegister, p0}, $palette->$ACCENT_METHOD(${RESOURCES}Z)$palette
            move-result-object v1
        """,
    )
    addInstruction(resourcesCast + 1, "move-object $resourcesRegister, v1")
}

private fun MutableClass.addAccentCopy(customColor: String?, toneCount: Int) {
    val constructor = methods.single {
        it.name == "<init>" && it.parameterTypes.size == toneCount && it.parameterTypes.all { type -> type == "J" }
    }
    val colors = constructor.instructions.mapNotNull { instruction ->
        if (instruction.opcode == Opcode.IPUT_WIDE) {
            (instruction as ReferenceInstruction).reference as FieldReference
        } else {
            null
        }
    }
    val keyColor = colors.single { it.name == "J" }
    check(colors.size == constructor.parameterTypes.size && colors.toSet().size == colors.size &&
        colors.all { it.definingClass == type && it.type == "J" }
    ) { "Unexpected Apple Music palette constructor." }

    // Copy each tone to its original constructor slot. Only AppleColors.keyColor is replaced.
    val keyColorArgument = 4 + colors.indexOf(keyColor) * 2
    val colorArguments = colors.mapIndexedNotNull { index, field ->
        if (field == keyColor) return@mapIndexedNotNull null
        val target = 4 + index * 2
        "iget-wide v1, v3, $field\nmove-wide/16 v$target, v1"
    }.joinToString("\n")
    val lastArgument = 3 + colors.size * 2
    val constructorParameters = constructor.parameterTypes.joinToString("")
    val copy = ImmutableMethod(
        type,
        ACCENT_METHOD,
        listOf(RESOURCES, "Z").map { ImmutableMethodParameter(it, null, null) },
        type,
        AccessFlags.PUBLIC.value,
        null,
        null,
        MutableMethodImplementation(lastArgument + 4),
    ).toMutable()
    val resolveColor = if (customColor != null) {
        "const v0, 0xff${customColor.drop(1)}"
    } else {
        """
            sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
            const/16 v1, 0x1f
            if-lt v0, v1, :stock
            move/from16 v2, p2
            if-eqz v2, :light
            const v0, $SYSTEM_ACCENT_DARK
            goto :resolve
            :light
            const v0, $SYSTEM_ACCENT_LIGHT
            :resolve
            move-object/from16 v1, p1
            const/4 v2, 0x0
            invoke-virtual {v1, v0, v2}, $RESOURCES->getColor(ILandroid/content/res/Resources${'$'}Theme;)I
            move-result v0
        """
    }
    copy.addInstructionsWithLabels(
        0,
        """
            move-object/from16 v3, p0
            $resolveColor
            invoke-static {v0}, $ACCENT_HOOK->themeColor(I)I
            move-result v0
            int-to-long v0, v0
            const/16 v2, 0x20
            shl-long/2addr v0, v2
            move-wide/16 v$keyColorArgument, v0
            $colorArguments
            new-instance v3, $type
            invoke-direct/range {v3 .. v$lastArgument}, $type-><init>($constructorParameters)V
            :stock
            return-object v3
        """,
    )
    methods.add(copy)
}
