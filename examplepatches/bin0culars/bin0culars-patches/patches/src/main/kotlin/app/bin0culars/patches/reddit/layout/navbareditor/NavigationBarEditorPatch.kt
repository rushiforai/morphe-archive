package app.bin0culars.patches.reddit.layout.navbareditor

import app.bin0culars.patches.reddit.misc.settings.BinocularsModsGroup.NAV_BUTTONS
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection.NAVIGATION
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsString
import app.bin0culars.patches.reddit.misc.settings.binocularsModsSettingsPatch
import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val EXTENSION_CLASS =
    "Lapp/bin0culars/extension/reddit/NavigationBarEditorPatch;"

internal const val EXTENSION_NAVIGATION_TAB_INTERFACE =
    "Lapp/bin0culars/extension/reddit/NavigationBarEditorPatch\$NavigationTabInterface;"

private const val EXTENSION_NAVIGATION_TAB_FACTORY_INTERFACE =
    "Lapp/bin0culars/extension/reddit/NavigationBarEditorPatch\$NavigationTabFactoryInterface;"

internal fun MutableClass.addInterfaceGetter(
    interfaceType: String,
    name: String,
    field: FieldReference,
    returnType: String,
) {
    if (interfaceType !in interfaces) {
        interfaces.add(interfaceType)
    }

    val fieldRef = "${field.definingClass}->${field.name}:${field.type}"
    val body = if (returnType == "I") {
        """
            iget v0, p0, $fieldRef
            return v0
        """
    } else {
        """
            iget-object v0, p0, $fieldRef
            return-object v0
        """
    }

    ImmutableMethod(
        type,
        name,
        emptyList(),
        returnType,
        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
        null,
        null,
        MutableMethodImplementation(2),
    ).toMutable().apply {
        addInstructions(0, body)
    }.also(methods::add)
}

private fun registerEditorSettingsAndStrings() {
    addBinocularsModsSetting(
        BinocularsModsSetting(
            key = "nav_bar_tabs",
            section = NAVIGATION,
            title = "Edit navigation bar",
            summary = "Reorder, remove and add back navigation bar buttons. Restart Reddit to apply.",
            group = NAV_BUTTONS,
            customRow = "app.bin0culars.extension.reddit.NavigationBarEditorDialog",
        ),
    )

    val editorStrings = listOf(
        "bin0culars_nav_bar_tabs_dialog_summary" to
            "Drag to reorder. Home and You can't be removed. Changes apply after restarting Reddit.",
        "bin0culars_nav_bar_tabs_dialog_summary_profile" to
            "Drag to reorder. Home can't be removed. Removing You shows it as an icon in the top bar. Changes apply after restarting Reddit.",
        "bin0culars_nav_bar_tabs_removed" to "Removed",
        "bin0culars_nav_bar_tabs_reset" to "Reset",
        "bin0culars_nav_bar_tabs_save" to "Save",
        "bin0culars_nav_bar_tabs_remove" to "Remove",
        "bin0culars_nav_bar_tabs_add" to "Add",
        "bin0culars_nav_bar_tab_home" to "Home",
        "bin0culars_nav_bar_tab_communities" to "Communities",
        "bin0culars_nav_bar_tab_answers" to "Answers",
        "bin0culars_nav_bar_tab_create" to "Create",
        "bin0culars_nav_bar_tab_chat" to "Chat",
        "bin0culars_nav_bar_tab_inbox" to "Inbox",
        "bin0culars_nav_bar_tab_games" to "Games",
        "bin0culars_nav_bar_tab_profile" to "You",
    )
    for ((name, value) in editorStrings) {
        addBinocularsModsString(name, value)
    }
}

private fun applyTabFactoryRegion(
    tabModelType: String,
    constructorMatch: Match,
    listMatch: Match,
) {
    constructorMatch.classDef.apply {
        val factoryType = type
        val tabModelFields = instanceFields.filter { field -> field.type == tabModelType }

        // Returns every pre-built tab UI model, including the ones the app doesn't show.
        ImmutableMethod(
            factoryType,
            "bin0_getTabModels",
            emptyList(),
            "[Ljava/lang/Object;",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            null,
            null,
            MutableMethodImplementation(4),
        ).toMutable().apply {
            addInstructions(
                0,
                buildString {
                    appendLine("const/16 v0, ${tabModelFields.size}")
                    appendLine("new-array v0, v0, [Ljava/lang/Object;")
                    tabModelFields.forEachIndexed { index, field ->
                        appendLine("iget-object v1, p0, $factoryType->${field.name}:${field.type}")
                        appendLine("const/16 v2, $index")
                        appendLine("aput-object v1, v0, v2")
                    }
                    appendLine("return-object v0")
                },
            )
        }.also(methods::add)

        interfaces.add(EXTENSION_NAVIGATION_TAB_FACTORY_INTERFACE)
    }

    listMatch.method.apply {
        val moveResultIndex = listMatch.instructionMatches.first().index + 1
        val listRegister = getInstruction<OneRegisterInstruction>(moveResultIndex).registerA

        addInstructions(
            moveResultIndex + 1,
            """
                invoke-static/range { v$listRegister .. v$listRegister }, $EXTENSION_CLASS->addHiddenTabModels(Ljava/util/List;)Ljava/util/List;
                move-result-object v$listRegister
            """,
        )

        addInstructions(
            0,
            "invoke-static { p0 }, $EXTENSION_CLASS->setTabFactory(Ljava/lang/Object;)V",
        )
    }
}

@Suppress("unused")
val navigationBarEditorPatch =
    patch(
        name = "Navigation bar editor",
        description = "Adds an editor to reorder, remove and add back navigation bar buttons, and an option to move You to the Home top bar. Turn it on in Settings → bin0culars mods.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_REDDIT)
        dependsOn(binocularsModsSettingsPatch)
        extendWith("extensions/extension.mpe")

        execute {
            registerEditorSettingsAndStrings()

            val listBuilderMatch = BottomNavScreenListBuilderFingerprint.match()
            val tabField = listBuilderMatch.instructionMatches.last().fieldReference
            val tabModelType = tabField.definingClass

            mutableClassDefBy(tabModelType).apply {
                val labelResIdField = instanceFields.first { field -> field.type == "I" }
                addInterfaceGetter(
                    EXTENSION_NAVIGATION_TAB_INTERFACE,
                    "bin0_getTab",
                    tabField,
                    "Ljava/lang/Enum;",
                )
                addInterfaceGetter(
                    EXTENSION_NAVIGATION_TAB_INTERFACE,
                    "bin0_getLabelResId",
                    labelResIdField,
                    "I",
                )
            }

            val listBuilderMethod = listBuilderMatch.method
            val hasParams = listBuilderMethod.parameterTypes.size >= 2
            if (hasParams) {
                listBuilderMethod.addInstructions(
                    0,
                    """
                        invoke-static { p1, p0, p2 }, $EXTENSION_CLASS->editNavigationTabs(Ljava/lang/Iterable;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Iterable;
                        move-result-object p1
                    """,
                )
            } else {
                listBuilderMethod.addInstructions(
                    0,
                    """
                        invoke-static { p1, p0 }, $EXTENSION_CLASS->editNavigationTabs(Ljava/lang/Iterable;Ljava/lang/Object;)Ljava/lang/Iterable;
                        move-result-object p1
                    """,
                )
            }

            val factoryConstructorMatch = BottomNavTabFactoryConstructorFingerprint.matchOrNull()
            val factoryListMatch = if (factoryConstructorMatch != null) {
                BottomNavTabFactoryListFingerprint.matchOrNull()
            } else {
                null
            }
            if (factoryConstructorMatch != null && factoryListMatch != null) {
                applyTabFactoryRegion(tabModelType, factoryConstructorMatch, factoryListMatch)
            }

            if (hasParams) {
                val tabClickMatch = BottomNavTabClickFingerprint.matchOrNull()
                val avatarIconMatch = ProfileTabAvatarIconFingerprint.matchOrNull()
                val accountSlotMatch = HomeTopBarAccountSlotFingerprint.matchOrNull()
                if (tabClickMatch != null && avatarIconMatch != null && accountSlotMatch != null) {
                    applyProfileButtonIfSupported(
                        tabModelType,
                        listBuilderMatch,
                        tabClickMatch,
                        avatarIconMatch,
                        accountSlotMatch,
                    )
                }
            }
        }
    }
