package app.czyeru.patches.simpletimetracker

import app.czyeru.patches.shared.Constants.COMPATIBILITY_SIMPLE_TIME_TRACKER
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val MATERIAL_YOU = "Lapp/czyeru/extension/simpletimetracker/MaterialYou;"
private const val MORPHE_SETTINGS = "Lapp/czyeru/extension/simpletimetracker/MorpheSettings;"

/** Theme attribute to its stock value and its expressive value. */
private val CORNERS = mapOf(
    "morpheCornerCard" to ("@dimen/record_type_card_corner_radius" to "16dp"),
    "morpheCornerButton" to ("@dimen/button_corner_radius" to "20dp"),
    "morpheCornerInput" to ("@dimen/input_field_corner_radius" to "16dp"),
    // Settings cards are drawn as 14dp end caps, so a larger radius would be cut off.
    "morpheCornerSettings" to ("8dp" to "14dp"),
)

/** Layout corner attributes that read a stock dimen, rewritten to read the matching theme attribute. */
private val LAYOUT_CORNER = Regex(
    "((?:cardCornerRadius|cornerRadius)=\")@dimen/(record_type_card_corner_radius|button_corner_radius|input_field_corner_radius)\""
)
private val LAYOUT_ATTR = mapOf(
    "record_type_card_corner_radius" to "morpheCornerCard",
    "button_corner_radius" to "morpheCornerButton",
    "input_field_corner_radius" to "morpheCornerInput",
)

/** Overlay name to items, written to values-v31 because system_accent and system_neutral need Android 12. */
private val DYNAMIC_OVERLAYS = mapOf(
    "MorpheYouAccentLight" to mapOf(
        "colorPrimary" to "accent1_600",
        "colorPrimaryVariant" to "accent1_700",
        "colorSecondary" to "accent2_600",
        "appActiveColor" to "accent1_700",
        "appActiveGradientEndColor" to "accent1_600",
        "appFabBackgroundColor" to "accent1_100",
        "appFabContentColor" to "accent1_700",
        "appTabSelectedColor" to "accent1_600",
        "appTabUnselectedColor" to "neutral2_400",
        "appInactiveColor" to "neutral2_300",
        "appUntrackedColor" to "neutral2_300",
        "appControlColor" to "neutral2_300",
        "morpheDialogButtonColor" to "accent2_600",
    ),
    "MorpheYouAccentDark" to mapOf(
        "colorPrimary" to "accent1_200",
        "colorPrimaryVariant" to "accent1_300",
        "colorSecondary" to "accent2_200",
        "appActiveColor" to "accent1_800",
        "appActiveGradientEndColor" to "accent1_700",
        "appFabBackgroundColor" to "accent2_800",
        "appFabContentColor" to "accent1_100",
        "appTabSelectedColor" to "accent1_200",
        "appTabUnselectedColor" to "neutral2_500",
        "appInactiveColor" to "neutral2_700",
        "appUntrackedColor" to "neutral2_700",
        "appControlColor" to "neutral2_700",
        "morpheDialogButtonColor" to "accent2_200",
    ),
    "MorpheYouSurfaceLight" to mapOf(
        "android:colorBackground" to "neutral1_10",
        "appBackgroundColor" to "neutral1_10",
        "appBackgroundDialogColor" to "neutral1_10",
        "appCardBackgroundColor" to "neutral2_50",
        "appButtonOnCardBackgroundColor" to "neutral1_10",
        "appDividerColor" to "neutral2_100",
        "appLegendColor" to "neutral2_200",
        "appLegendSecondaryColor" to "neutral2_100",
        "appPieChartDividerColor" to "neutral1_50",
    ),
    "MorpheYouSurfaceDark" to mapOf(
        "android:colorBackground" to "neutral1_900",
        "appBackgroundColor" to "neutral1_900",
        "appBackgroundDialogColor" to "neutral1_800",
        "appCardBackgroundColor" to "neutral1_800",
        "appButtonOnCardBackgroundColor" to "neutral1_900",
        "appLegendColor" to "neutral1_800",
        "appLegendSecondaryColor" to "neutral2_900",
        "appPieChartDividerColor" to "neutral1_900",
    ),
)

/** Starting window color per values dir. The system draws it before app code runs, so no switch can reach it. */
private val SPLASH_COLORS = mapOf(
    "res/values-v31/colors.xml" to "neutral1_10",
    "res/values-night-v31/colors.xml" to "neutral1_900",
)

/** Notification managers that inflate views through ContextThemeWrapper(context, AppTheme), with call counts. */
private val NOTIFICATION_MANAGERS = mapOf(
    "activity/manager/NotificationActivityManager" to 1,
    "inactivity/manager/NotificationInactivityManager" to 1,
    "pomodoro/manager/NotificationPomodoroManager" to 1,
    "activitySwitch/manager/NotificationControlsManager" to 2,
    "activitySwitch/manager/NotificationActivitySwitchManager" to 1,
    "recordType/manager/NotificationTypeManager" to 1,
    "goalTime/manager/NotificationGoalTimeManager" to 2,
).mapKeys { "Lcom/example/util/simpletimetracker/feature_notification/${it.key};" }

private fun Document.styles() = getElementsByTagName("style").let { nodes ->
    (0 until nodes.length).map { nodes.item(it) as Element }
}

private fun Element.setItem(name: String, value: String) {
    val items = getElementsByTagName("item")
    val item = (0 until items.length).map { items.item(it) as Element }.firstOrNull { it.getAttribute("name") == name }
        ?: ownerDocument.createElement("item").also {
            it.setAttribute("name", name)
            appendChild(it)
        }
    item.textContent = value
}

private fun Document.addStyle(name: String, items: Map<String, String>) {
    documentElement.appendChild(createElement("style").apply {
        setAttribute("name", name)
        setAttribute("parent", "")
        items.forEach { (key, value) -> setItem(key, value) }
    })
}

private val materialYouResourcePatch = resourcePatch {
    execute {
        fun ensureValues(path: String) {
            if (get(path, false).exists()) return
            get(path).apply {
                parentFile.mkdirs()
                writeText("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources>\n</resources>\n")
            }
        }

        document("res/values/attrs.xml").use { doc ->
            CORNERS.keys.forEach { name ->
                doc.documentElement.appendChild(doc.createElement("attr").apply {
                    setAttribute("name", name)
                    setAttribute("format", "dimension")
                })
            }
            doc.documentElement.appendChild(doc.createElement("attr").apply {
                setAttribute("name", "morpheDialogButtonColor")
                setAttribute("format", "color")
            })
        }

        // Stock corner values on every theme a layout can be inflated with (AppThemeStarting is the application
        // theme, used by widgets), then Material 3 clones of the two activity themes.
        var themes = 0
        var dialogButtons = 0
        for (path in listOf("res/values/styles.xml", "res/values-v29/styles.xml")) {
            if (!get(path, false).exists()) continue
            document(path).use { doc ->
                for (style in doc.styles()) {
                    val name = style.getAttribute("name")
                    if (name !in setOf("AppTheme", "AppThemeDark", "AppThemeStarting")) continue
                    CORNERS.forEach { (attr, values) -> style.setItem(attr, values.first) }
                    if (name == "AppThemeStarting") continue
                    themes++
                    style.setItem("morpheDialogButtonColor", "@color/colorSecondary")

                    val clone = style.cloneNode(true) as Element
                    val dark = name == "AppThemeDark"
                    val cloneName = if (dark) "AppThemeDarkMorpheM3" else "AppThemeMorpheM3"
                    clone.setAttribute("name", cloneName)
                    clone.setAttribute(
                        "parent",
                        if (dark) "@style/Theme.Material3.Dark.NoActionBar" else "@style/Theme.Material3.Light.NoActionBar"
                    )
                    clone.setItem("appCurrentTheme", "@style/$cloneName")
                    // The M3 default card style is outlined; the app's cards are designed as elevated.
                    clone.setItem("materialCardViewStyle", "@style/Widget.Material3.CardView.Elevated")
                    style.parentNode.insertBefore(clone, style.nextSibling)
                }

                for (style in doc.styles()) {
                    when (style.getAttribute("name")) {
                        "SettingsCard" -> style.setItem("cardCornerRadius", "?attr/morpheCornerSettings")
                        // The dialog theme's MDC parent resets colorSecondary to teal, so the buttons read an attr
                        // only the activity theme and the accent overlay set.
                        "AppTheme.DialogButton", "AppTheme.DialogButton.Dark" -> {
                            style.setItem("android:textColor", "?attr/morpheDialogButtonColor")
                            dialogButtons++
                        }
                    }
                }

                if (path == "res/values/styles.xml") {
                    doc.addStyle("MorpheExpressiveShapes", CORNERS.mapValues { it.value.second })
                    // Empty fallbacks so the overlay names resolve below Android 12; the extension skips them there.
                    DYNAMIC_OVERLAYS.keys.forEach { doc.addStyle(it, emptyMap()) }
                }
            }
        }
        if (themes < 2) throw PatchException("AppTheme and AppThemeDark not found in res/values/styles.xml.")
        if (dialogButtons != 2) throw PatchException("Expected 2 AppTheme.DialogButton styles, found $dialogButtons.")

        val v31 = "res/values-v31/styles.xml"
        ensureValues(v31)
        document(v31).use { doc ->
            DYNAMIC_OVERLAYS.forEach { (name, items) ->
                doc.addStyle(name, items.mapValues { "@android:color/system_${it.value}" })
            }
        }

        SPLASH_COLORS.forEach { (path, tone) ->
            ensureValues(path)
            document(path).use { doc ->
                doc.documentElement.appendChild(doc.createElement("color").apply {
                    setAttribute("name", "colorSplashBackground")
                    textContent = "@android:color/system_$tone"
                })
            }
        }

        var rewritten = 0
        get("res").listFiles { file -> file.isDirectory && file.name.startsWith("layout") }.orEmpty()
            .flatMap { it.listFiles { file -> file.extension == "xml" }.orEmpty().toList() }
            .forEach { file ->
                val text = file.readText()
                val patched = LAYOUT_CORNER.replace(text) { "${it.groupValues[1]}?attr/${LAYOUT_ATTR[it.groupValues[2]]}\"" }
                if (patched != text) {
                    file.writeText(patched)
                    rewritten++
                }
            }
        if (rewritten == 0) throw PatchException("No layout corner radius references found.")
    }
}

@Suppress("unused")
val morpheSettingsPatch = bytecodePatch(
    name = "Morphe settings",
    description = "Adds a Morphe row to Settings, in place of Rate Us, to turn the theme patches on and off.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SIMPLE_TIME_TRACKER)

    // The row reuses SettingsBlock.RateUs: the list keys rows by block, so the Rate Us row must be gone.
    dependsOn(hideRateUsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        SettingsRatingExecuteFingerprint.method.apply {
            val returns = instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }
            if (returns.isEmpty()) throw PatchException("SettingsRatingViewDataInteractor.execute has no return-object.")
            returns.reversed().forEach { (index, insn) ->
                val register = (insn as OneRegisterInstruction).registerA
                addInstruction(index, "invoke-static {v$register}, $MORPHE_SETTINGS->addEntry(Ljava/util/List;)V")
            }
        }

        SettingsRatingOnRateClickFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $MORPHE_SETTINGS->open()V
                return-void
            """
        )
    }
}

@Suppress("unused")
val materialYouPatch = bytecodePatch(
    name = "Material You",
    description = "Wallpaper colors on Android 12+ (including dialogs, charts, notifications and the splash screen), " +
        "Material 3 components and expressive shapes. Each part except the splash color can be turned off " +
        "in Settings > Morphe.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SIMPLE_TIME_TRACKER)

    dependsOn(materialYouResourcePatch, morpheSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        fun MethodReference?.isCall(name: String) = this?.name == name

        ThemeManagerSetThemeFingerprint.method.apply {
            val calls = instructions.withIndex().filter { (_, insn) ->
                insn.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((insn as ReferenceInstruction).reference as? MethodReference).isCall("setTheme")
            }
            if (calls.size != 2) throw PatchException("Expected 2 setTheme calls in ThemeManager, found ${calls.size}.")
            calls.forEach { (index, insn) ->
                insn as FiveRegisterInstruction
                replaceInstruction(
                    index,
                    "invoke-static {v${insn.registerC}, v${insn.registerD}}, " +
                        "$MATERIAL_YOU->setTheme(Landroid/app/Activity;I)V"
                )
            }
        }

        ResourceRepoGetThemedAttrFingerprint.method.apply {
            val index = instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((insn as ReferenceInstruction).reference as? MethodReference).isCall("getTheme")
            }
            if (index < 0) throw PatchException("ResourceRepo.getThemedAttr getTheme call not found.")
            val wrapper = (instructions[index] as FiveRegisterInstruction).registerC
            addInstruction(
                index,
                "invoke-static {v$wrapper}, $MATERIAL_YOU->prepareThemedContext(Landroid/content/Context;)V"
            )
        }

        // Notification icons are drawn by views built on ContextThemeWrapper(context, AppTheme): theme them like
        // ResourceRepo does, right after each wrapper is constructed and before the view reads it.
        NOTIFICATION_MANAGERS.forEach { (type, expected) ->
            val classDef = mutableClassDefBy(type)
            var found = 0
            classDef.methods.forEach { method ->
                method.instructions.withIndex().filter { (_, insn) ->
                    insn.opcode == Opcode.INVOKE_DIRECT &&
                        ((insn as ReferenceInstruction).reference as? MethodReference).let {
                            it?.definingClass == "Landroid/view/ContextThemeWrapper;" && it.name == "<init>"
                        }
                }.reversed().forEach { (index, insn) ->
                    val wrapper = (insn as FiveRegisterInstruction).registerC
                    method.addInstruction(
                        index + 1,
                        "invoke-static {v$wrapper}, $MATERIAL_YOU->prepareThemedContext(Landroid/content/Context;)V"
                    )
                    found++
                }
            }
            if (found != expected) throw PatchException("Expected $expected ContextThemeWrapper in $type, found $found.")
        }
    }
}
