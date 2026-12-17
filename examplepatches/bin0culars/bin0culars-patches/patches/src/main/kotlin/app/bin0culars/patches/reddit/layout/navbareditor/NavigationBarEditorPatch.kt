package app.bin0culars.patches.reddit.layout.navbareditor

import app.bin0culars.patches.reddit.misc.settings.BinocularsModsGroup.NAV_BUTTONS
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection.NAVIGATION
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsString
import app.bin0culars.patches.reddit.misc.settings.binocularsModsSettingsPatch
import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.bin0culars.patches.reddit.shared.PatchCategory
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val EXTENSION_CLASS =
    "Lapp/bin0culars/extension/reddit/NavigationBarEditorPatch;"

internal const val EXTENSION_NAVIGATION_TAB_INTERFACE =
    "Lapp/bin0culars/extension/reddit/NavigationBarEditorPatch\$NavigationTabInterface;"

private const val EXTENSION_NAVIGATION_TAB_FACTORY_INTERFACE =
    "Lapp/bin0culars/extension/reddit/NavigationBarEditorPatch\$NavigationTabFactoryInterface;"

private const val EXTENSION_SEARCH_TAB_FACTORY_INTERFACE =
    "Lapp/bin0culars/extension/reddit/NavigationBarEditorPatch\$SearchTabFactoryInterface;"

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

private val EDITOR_STRINGS = listOf(
    "bin0culars_nav_bar_tabs_dialog_summary" to
        "Drag to reorder. Home and You can't be removed. Changes apply after restarting Reddit.",
    "bin0culars_nav_bar_tabs_dialog_summary_profile" to
        "Drag to reorder. Home can't be removed. Removing You shows it as an icon in the top bar. Changes apply after restarting Reddit.",
    "bin0culars_nav_bar_tabs_removed" to "Removed",
    "bin0culars_nav_bar_tabs_reset" to "Reset",
    "bin0culars_nav_bar_tabs_save" to "Save",
    "bin0culars_nav_bar_tabs_remove" to "Remove",
    "bin0culars_nav_bar_tabs_add" to "Add",
    "bin0culars_nav_bar_tabs_full" to "The bar holds up to %d buttons. Remove one to add another.",
    "bin0culars_nav_bar_tab_home" to "Home",
    "bin0culars_nav_bar_tab_communities" to "Communities",
    "bin0culars_nav_bar_tab_answers" to "Answers",
    "bin0culars_nav_bar_tab_create" to "Create",
    "bin0culars_nav_bar_tab_chat" to "Chat",
    "bin0culars_nav_bar_tab_inbox" to "Inbox",
    "bin0culars_nav_bar_tab_games" to "Games",
    "bin0culars_nav_bar_tab_profile" to "You",
    "bin0culars_nav_bar_tab_search" to "Search",
    "bin0culars_nav_shortcut_favourite" to "Favourite",
    "bin0culars_nav_shortcut_chat" to "Chat",
    "bin0culars_nav_shortcut_settings" to "Settings",
    "bin0culars_nav_shortcut_mods" to "Mods",
    "bin0culars_nav_shortcut_popular" to "Popular",
    "bin0culars_nav_shortcut_saved" to "Saved",
    "bin0culars_nav_shortcut_drafts" to "Drafts",
    "bin0culars_nav_shortcut_modqueue" to "Mod queue",
    "bin0culars_nav_shortcut_explore" to "Explore",
    "bin0culars_nav_shortcut_favourite_editor" to "Favourite subreddit",
    "bin0culars_nav_shortcut_chat_editor" to "Chat (shortcut)",
    "bin0culars_nav_shortcut_settings_editor" to "Reddit settings",
    "bin0culars_nav_shortcut_mods_editor" to "bin0culars mods",
    "bin0culars_nav_shortcut_popular_editor" to "r/popular",
    "bin0culars_nav_shortcut_saved_editor" to "Saved posts",
    "bin0culars_nav_shortcut_favourite_title" to "Favourite subreddit",
    "bin0culars_nav_shortcut_favourite_hint" to "Subreddit name, e.g. AndroidApps",
    "bin0culars_nav_shortcut_custom_feed" to "Custom feed",
    "bin0culars_nav_shortcut_custom_feed_editor" to "Custom feed",
    "bin0culars_nav_shortcut_custom_feed_title" to "Custom feed",
    "bin0culars_nav_shortcut_custom_feed_hint" to "Or paste a custom feed link",
    "bin0culars_nav_shortcut_custom_feed_empty" to "Your custom feeds show up here after you open Custom Feeds from Reddit's side menu once. You can also paste a feed link, e.g. reddit.com/user/name/m/feed.",
    "bin0culars_nav_shortcut_custom_feed_forget" to "Remove from list",
    "bin0culars_nav_shortcut_auto_scroll" to "Scroll",
    "bin0culars_nav_shortcut_auto_scroll_editor" to "Feed auto-scroll (play/pause)",
)

private fun registerEditorSettingsAndStrings() {
    addBinocularsModsSetting(
        BinocularsModsSetting(
            key = "nav_bar_tabs",
            section = NAVIGATION,
            title = "Edit navigation bar",
            summary = "Reorder, remove and add back navigation bar buttons, or add shortcuts. Restart Reddit to apply.",
            aiHint = "Hide unwanted tabs like Games or Answers, rearrange buttons and add shortcuts",
            group = NAV_BUTTONS,
            customRow = "app.bin0culars.extension.reddit.NavigationBarEditorDialog",
        ),
    )

    for ((name, value) in EDITOR_STRINGS) {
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
        description = "Adds an editor to reorder, remove and add back navigation bar buttons or add shortcuts, and an option to move You to the Home top bar. Turn it on in Settings → bin0culars mods.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_REDDIT)
        category(PatchCategory.NAVIGATION)
        dependsOn(binocularsModsSettingsPatch)
        extendWith("extensions/extension.mpe")

        execute {
            registerEditorSettingsAndStrings()

            val listBuilderMatch = BottomNavScreenListBuilderFingerprint.match()
            val tabField = listBuilderMatch.instructionMatches.last().fieldReference
            val tabModelType = tabField.definingClass

            val tabModelClass = mutableClassDefBy(tabModelType)
            val labelResIdField = tabModelClass.instanceFields.first { field -> field.type == "I" }
            tabModelClass.apply {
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
                val clickTargets = tabClickMatch?.let { resolveTabClickTargets(tabModelType, it) }
                if (clickTargets != null) {
                    val searchIconMatch = SearchIconFingerprint.matchOrNull()
                    val searchApplied = if (searchIconMatch != null) {
                        applySearchTabIfSupported(clickTargets.tabModelClass, clickTargets.tabModelCtor, searchIconMatch)
                        true
                    } else {
                        false
                    }
                    val shortcutsApplied = applyShortcutTabsIfSupported(
                        clickTargets.tabModelClass,
                        clickTargets.tabModelCtor,
                    )
                    if (shortcutsApplied) {
                        hookShortcutBarLabels(labelResIdField)
                        hookCustomFeedsList()
                        hookShortcutHighlight()
                    }
                    if (searchApplied || shortcutsApplied) {
                        hookSearchTabClick(
                            clickTargets.clickInvokeMethod,
                            clickTargets.tabModelFieldRef,
                            clickTargets.unitFieldRef,
                        )
                    }
                }
            }
        }
    }

private data class TabClickTargets(
    val tabModelClass: MutableClass,
    val tabModelCtor: Method,
    val clickInvokeMethod: MutableMethod,
    val tabModelFieldRef: String,
    val unitFieldRef: String,
)

private val SEARCH_TAB_CTOR_PARAMS = listOf(
    "Lcom/reddit/launch/bottomnav/BottomNavTab;",
    "I",
    "I",
    "Landroidx/compose/runtime/internal/a;",
    "Ljava/lang/Integer;",
    "Ljava/lang/Integer;",
)

private fun findTabModelConstructor(tabModelClass: MutableClass): Method? =
    tabModelClass.methods.firstOrNull { method ->
        method.name == "<init>" &&
            method.parameterTypes.map { it.toString() } == SEARCH_TAB_CTOR_PARAMS
    }

private fun findFieldOfType(
    method: Method,
    opcode: Opcode,
    predicate: (FieldReference) -> Boolean,
): FieldReference? =
    method.implementation
        ?.instructions
        ?.asSequence()
        ?.filter { it.opcode == opcode }
        ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
        ?.firstOrNull(predicate)

internal fun MutableClass.addNewTabMethod(
    interfaceType: String,
    methodName: String,
    extraParamTypes: List<String>,
    registerCount: Int,
    iconSetupSmali: String,
    constructor: Method,
) {
    if (interfaceType !in interfaces) {
        interfaces.add(interfaceType)
    }
    val params = listOf("I", "I") + extraParamTypes
    ImmutableMethod(
        type,
        methodName,
        params.map { ImmutableMethodParameter(it, null, null) },
        "Ljava/lang/Object;",
        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
        null,
        null,
        MutableMethodImplementation(registerCount),
    ).toMutable().apply {
        addInstructions(
            0,
            """
                new-instance v0, $type
                sget-object v1, Lcom/reddit/launch/bottomnav/BottomNavTab;->MyCommunities:Lcom/reddit/launch/bottomnav/BottomNavTab;
                move v2, p1
                move v3, p2
                ${iconSetupSmali.trimIndent()}
                const/4 v5, 0x0
                const/4 v6, 0x0
                invoke-direct/range { v0 .. v6 }, $constructor
                return-object v0
            """,
        )
    }.also(methods::add)
}

private fun hookSearchTabClick(
    invokeMethod: MutableMethod,
    tabModelFieldRef: String,
    unitFieldRef: String,
) {
    invokeMethod.addInstructionsWithLabels(
        0,
        """
            move-object/from16 v0, p0
            iget-object v0, v0, $tabModelFieldRef
            invoke-static { v0 }, $EXTENSION_CLASS->onTabClick(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :run
            sget-object v0, $unitFieldRef
            return-object v0
            :run
            nop
        """,
    )
}

private fun findClickInvokeAndUnit(tabClickMatch: Match): Pair<MutableMethod, FieldReference>? {
    val clickInvokeMethod = tabClickMatch.classDef.methods.firstOrNull { method ->
        method.name == "invoke" &&
            method.parameterTypes.isEmpty() &&
            method.returnType == "Ljava/lang/Object;"
    }
    return clickInvokeMethod?.let { method ->
        findFieldOfType(method, Opcode.SGET_OBJECT) { field ->
            field.definingClass == "Lkotlin/Unit;"
        }?.let { unitField -> method to unitField }
    }
}

private fun resolveTabClickTargets(
    tabModelType: String,
    tabClickMatch: Match,
): TabClickTargets? {
    val tabModelClass = mutableClassDefBy(tabModelType)
    val tabModelCtor = findTabModelConstructor(tabModelClass)
    val tabModelField = findFieldOfType(tabClickMatch.originalMethod, Opcode.IPUT_OBJECT) {
        it.type == tabModelType
    }
    val clickTargets = findClickInvokeAndUnit(tabClickMatch)
    if (tabModelCtor == null || tabModelField == null || clickTargets == null) {
        return null
    }

    val (clickInvokeMethod, unitField) = clickTargets
    return TabClickTargets(
        tabModelClass = tabModelClass,
        tabModelCtor = tabModelCtor,
        clickInvokeMethod = clickInvokeMethod,
        tabModelFieldRef = "${tabModelField.definingClass}->${tabModelField.name}:${tabModelField.type}",
        unitFieldRef = "${unitField.definingClass}->${unitField.name}:${unitField.type}",
    )
}

private fun applySearchTabIfSupported(
    tabModelClass: MutableClass,
    tabModelCtor: Method,
    searchIconMatch: Match,
) {
    val searchIconField = searchIconMatch.instructionMatches.last().fieldReference
    val searchIconFieldRef = "${searchIconField.definingClass}->${searchIconField.name}:${searchIconField.type}"

    tabModelClass.addNewTabMethod(
        interfaceType = EXTENSION_SEARCH_TAB_FACTORY_INTERFACE,
        methodName = "bin0_newSearchTab",
        extraParamTypes = emptyList(),
        registerCount = 10,
        iconSetupSmali = "sget-object v4, $searchIconFieldRef",
        constructor = tabModelCtor,
    )

    Fingerprint(
        definingClass = EXTENSION_CLASS,
        name = "isSearchTabSupported",
    ).method.addInstructions(
        0,
        """
            const/4 v0, 0x1
            return v0
        """,
    )
}
