package app.template.patches.waze

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/template/extension/waze/PatchSettings;"

/** The class that creates Waze's settings on the phone. There is another one for Android Auto. */
internal object SettingsBuilderFingerprint : Fingerprint(
    name = "<init>",
    strings = listOf("SettingsTreeBuilder", "stringProvider"),
)

/**
 * Creates the main page of Waze's settings, with everything on it.
 */
internal object MainSettingsPageFingerprint : Fingerprint(
    classFingerprint = SettingsBuilderFingerprint,
    returnType = "L",
    strings = listOf("settings_main", "SETTINGS_MAIN_SETTINGS"),
)

/**
 * Draws the rows of Waze's main menu, such as Inbox and Settings.
 */
internal object MainMenuRowsFingerprint : Fingerprint(
    returnType = "V",
    strings = composable("com.waze.ui.main_menu.MainMenuActions"),
)

/** The icon of the "Settings" row. */
private fun settingsIcon() =
    classWithStrings("THUMBS_UP", "CHECKMARK", "SHUTDOWN", "SETTINGS") {
        it.superclass == "Ljava/lang/Enum;"
    }.enumConstant("SETTINGS")

/** The icon of a menu row. */
private fun menuIcon() = dataClass("ActionCellImage", "imageSource")

/**
 * Whether this is the composable of a menu row: text, modifier, two booleans, color, icon,
 * description, tap action. The type of the description differs between versions, and the patch does
 * not change it.
 */
private fun MethodReference.isMenuRow(menuIcon: String) = returnType == "V" && typeList.size == 11 &&
    typeList.take(6) == listOf(STRING, MODIFIER, "Z", "Z", "J", menuIcon) &&
    typeList[7].startsWith("L") && typeList.drop(8) == listOf(COMPOSER, "I", "I")

/** Where the main menu draws the "Settings" row. */
private fun settingsRow(): IndexedValue<MethodReference> {
    val icon = settingsIcon().toString()
    val menuIcon = menuIcon().type
    val instructions = MainMenuRowsFingerprint.originalMethod.instructions
    val iconIndex = instructions.indexOfFirst { it.fieldReference?.toString() == icon }
    return instructions.withIndex().firstOrNull { (index, instruction) ->
        iconIndex in 0..<index && instruction.methodReference?.isMenuRow(menuIcon) == true
    }?.let { (index, instruction) -> IndexedValue(index, instruction.methodReference!!) }
        ?: throw PatchException("Could not find the settings row of Waze's main menu")
}

/** Opens a page of Waze's settings. */
private object OpenSettingsFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf(STRING, STRING, "Z"),
    strings = listOf("pageId"),
)

/** The class that all settings are made of. */
private fun setting() = classDefBy(MainSettingsPageFingerprint.originalMethod.returnType)

/** Any setting: id, type, name for the statistics, title, description, icon, and if it is shown. */
private object SettingConstructorFingerprint : Fingerprint(
    definingClass = { setting().type },
    name = "<init>",
    parameters = listOf(STRING, "L", STRING, "L", "L", "L", "L"),
)

/** Sets if the row of a setting is shown. */
private object SetVisibilityFingerprint : Fingerprint(
    definingClass = { setting().type },
    isStatic = false,
    returnType = "V",
    parameters = listOf("L"),
    strings = listOf("handler"),
)

/** Sets the children of a setting. */
private object SetChildrenFingerprint : Fingerprint(
    superclass = { setting().type },
    returnType = "V",
    parameters = listOf(LIST),
    strings = listOf("children"),
)

/** A switch: id, title, name for the statistics, and what reads and changes the value. */
private object SwitchFingerprint : Fingerprint(
    superclass = { setting().type },
    name = "<init>",
    parameters = listOf(STRING, STRING, STRING, "L"),
    strings = listOf("valueChangedHandler"),
)

/** A text below a setting. */
private object DescriptionFingerprint : Fingerprint(
    name = "<init>",
    parameters = { listOf(STRING, SettingConstructorFingerprint.originalMethod.typeList[3], "Z") },
    custom = { _, classDef -> classDef.superclass == setting().type },
)

/** A row that opens an activity. */
private object ActivityRowFingerprint : Fingerprint(
    name = "<init>",
    parameters = {
        val types = SettingConstructorFingerprint.originalMethod.typeList
        listOf(STRING, STRING, types[3], types[5], "Ljava/lang/Class;")
    },
    strings = listOf("analytic"),
    custom = { _, classDef -> classDef.superclass == setting().type },
)

/** Makes the icon of a setting from a drawable. */
private object IconFromDrawableFingerprint : Fingerprint(
    isStatic = true,
    returnType = { SettingConstructorFingerprint.originalMethod.typeList[5] },
    parameters = listOf("Landroid/graphics/drawable/Drawable;"),
)

/** Makes the title of a setting from a text. */
private object TextFromStringFingerprint : Fingerprint(
    isStatic = true,
    returnType = { SettingConstructorFingerprint.originalMethod.typeList[3] },
    parameters = listOf(STRING),
)

/** The page that contains the settings: id, name for the statistics, title, icon, type, children. */
private fun page(): String {
    val types = SettingConstructorFingerprint.originalMethod.typeList
    val parameters = listOf(STRING, STRING, types[3], types[5], types[1], LIST)
    return MainSettingsPageFingerprint.originalMethod.instructions
        .mapNotNull { it.methodReference }.filter { it.name == "<init>" }
        .map { it.definingClass }.distinct()
        .filter { type ->
            classDefByOrNull(type)?.methods?.any { it.name == "<init>" && it.typeList == parameters } == true
        }.only("the class of a settings page")
}

/** The names that the extension needs for the page with the patch settings and its menu row. */
internal fun settingsNames(): Map<String, String> {
    val setting = setting()
    val settingTypes = SettingConstructorFingerprint.originalMethod.typeList
    val group = SetChildrenFingerprint.originalClassDef
    val inherited = setting.methods.map { it.name }.toSet()
    val icons = IconFromDrawableFingerprint.originalClassDef
    val search = classDefBy("Lcom/waze/search/SearchNativeManager;")
    val menuIcon = menuIcon()
    val menuIconTypes = listOf("imageSource", "imageProperties", "imageSize").map { menuIcon.field(it).type }

    return mapOf(
        "Function0" to settingsRow().value.typeList[7].className,
        "Setting.id" to SettingConstructorFingerprint.originalMethod.parameterFields().getValue(0).name,
        "Setting" to setting.type.className,
        "Setting.setVisibility" to SetVisibilityFingerprint.originalMethod.name,
        "Visibility" to settingTypes[6].className,
        "SettingGroup" to group.type.className,
        // The other method like this overrides one of any setting.
        "SettingGroup.children" to group.method(LIST) { it.name !in inherited }.name,
        "SettingGroup.setChildren" to SetChildrenFingerprint.originalMethod.name,
        "SettingType" to settingTypes[1].className,
        "Page" to page().className,
        "Switch" to SwitchFingerprint.originalClassDef.type.className,
        "SwitchHandler" to SwitchFingerprint.originalMethod.typeList[3].className,
        "Description" to DescriptionFingerprint.originalClassDef.type.className,
        "ActivityRow" to ActivityRowFingerprint.originalClassDef.type.className,
        "Icon" to settingTypes[5].className,
        "Icons" to icons.type.className,
        "Icons.fromDrawable" to IconFromDrawableFingerprint.originalMethod.name,
        "Icons.fromResource" to icons.method(settingTypes[5], "Ljava/lang/Integer;", isStatic = true).name,
        "Text" to settingTypes[3].className,
        "TextFactory" to TextFromStringFingerprint.originalClassDef.type.className,
        "TextFactory.fromString" to TextFromStringFingerprint.originalMethod.name,
        "SettingsOpener" to OpenSettingsFingerprint.originalClassDef.type.className,
        "SettingsOpener.open" to OpenSettingsFingerprint.originalMethod.name,
        "MenuIcon" to menuIcon.type.className,
        "Image" to menuIconTypes[0].className,
        "ImageProperties" to menuIconTypes[1].className,
        "ResourceImage" to dataClass("T1", "resId").type.className,
        "Search.run" to search.method("V", STRING, function1()).name,
    )
}

@Suppress("unused")
val patchSettingsPatch = patch(
    name = "Patch settings",
    description = "Adds \"Ursus patch settings\" to the main menu of Waze. It only has the switches and pages of " +
        "the other selected patches.",
    default = true
) {
    compatibleWith(COMPATIBILITY_WAZE)

    dependsOn(commonNamesPatch)

    extendWith("extensions/extension.mpe")

    execute {
        addNames(settingsNames())
        val (rowIndex, rowMethod) = settingsRow()
        val menuRow = rowMethod.smali
        val menuIcon = rowMethod.typeList[5]
        val function0 = rowMethod.typeList[7]

        // Add a row below "Settings". The registers still hold what the "Settings" row was drawn with,
        // and Waze sets all of them again for the next row.
        MainMenuRowsFingerprint.method.apply {
            val row = implementation!!.instructions.elementAt(rowIndex) as RegisterRangeInstruction
            val title = row.startRegister
            // The color takes two registers.
            val icon = title + 6
            val action = title + 8
            val last = title + row.registerCount - 1

            addInstructions(
                rowIndex + 1,
                """
                    invoke-static { }, $EXTENSION_CLASS->menuTitle()Ljava/lang/String;
                    move-result-object v$title
                    invoke-static/range { v$icon .. v$icon }, $EXTENSION_CLASS->menuIcon(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$icon
                    check-cast v$icon, $menuIcon
                    invoke-static { }, $EXTENSION_CLASS->menuAction()Ljava/lang/Object;
                    move-result-object v$action
                    check-cast v$action, $function0
                    invoke-static/range { v$title .. v$last }, $menuRow
                """
            )
        }

        MainSettingsPageFingerprint.method.apply {
            val returns = implementation!!.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_OBJECT }
            val (index, instruction) = returns.singleOrNull()
                ?: throw PatchException("Could not find where Waze creates its settings page")
            val page = (instruction as OneRegisterInstruction).registerA

            addInstruction(
                index,
                "invoke-static/range { v$page .. v$page }, " +
                    "$EXTENSION_CLASS->addPage(Ljava/lang/Object;)V"
            )
        }
    }
}
