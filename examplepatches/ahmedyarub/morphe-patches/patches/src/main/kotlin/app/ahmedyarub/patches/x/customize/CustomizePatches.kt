package app.ahmedyarub.patches.x.customize

import app.ahmedyarub.patches.shared.Constants.COMPATIBILITY_X
import app.ahmedyarub.patches.x.shared.featureFlagsPatch
import app.ahmedyarub.patches.x.shared.forceFeatureFlag
import app.ahmedyarub.patches.x.shared.xExtensionPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.all.misc.resources.ResourceType
import app.morphe.patches.all.misc.resources.getResourceId
import app.morphe.patches.all.misc.resources.resourceMappingPatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.patch.stringsOption
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.getReference
import app.morphe.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

// region Inline action bar

/** The action bar's state: the entries drawn under a post. */
private object InlineActionBarStateToStringFingerprint : Fingerprint(
    name = "toString",
    strings = listOf("InlineActionBarState(entries="),
)


@Suppress("unused")
val customizeInlineActionBarPatch = bytecodePatch(
    name = "Customize Inline action Bar items",
    description = "Hides actions from the bar under each post.",
) {
    compatibleWith(COMPATIBILITY_X)
    dependsOn(xExtensionPatch)

    val hidden = hideOptions(
        linkedMapOf(
            "reply" to "reply",
            "retweet" to "repost",
            "like" to "like",
            "views" to "views (or dislike, where it replaces views)",
            "bookmark" to "bookmark",
            "share" to "share",
        ),
    )

    execute {
        hidden.writeHidden(CustomiseSetting("inlineActionBarHidden"))

        // The entries are gathered into an ArrayList, then made immutable in one call taking an
        // Iterable. They are filtered just before it. The timeline, the focal post, the media
        // viewer and DM previews all derive their bar from this state.
        // The bar's presenter copies a post's actions into the bar's state: it is the one
        // composable returning that state. (It was found through the payments flag until 12.44;
        // 12.45 moved the flag into the payments config.) 12.48 gave it a trailing `$changed` int.
        val state = InlineActionBarStateToStringFingerprint.classDef.type
        val presenters = mutableListOf<Pair<ClassDef, Method>>()
        classDefForEach { classDef ->
            classDef.methods.filter { method ->
                val params = method.parameterTypes.map { it.toString() }
                method.returnType == state && method.implementation != null &&
                    params.firstOrNull() == "Landroidx/compose/runtime/Composer;" &&
                    params.drop(1).all { it == "I" }
            }.forEach { presenters += classDef to it }
        }
        val (presenterClass, presenter) = presenters.singleOrNull()
            ?: throw PatchException("Expected one action bar presenter, found ${presenters.size}")
        mutableClassDefBy(presenterClass).methods.first {
            it.name == presenter.name && it.parameterTypes == presenter.parameterTypes && it.returnType == presenter.returnType
        }.apply {
            val toImmutable = instructions.first { instruction ->
                instruction.opcode == Opcode.INVOKE_STATIC &&
                    instruction.getReference<MethodReference>()?.parameterTypes?.map { it.toString() } == listOf("Ljava/lang/Iterable;")
            }
            val list = (toImmutable as FiveRegisterInstruction).registerC

            addInstructions(
                toImmutable.location.index,
                "invoke-static/range { v$list .. v$list }, $CUSTOMISE_CLASS->inlineActionBar(Ljava/util/List;)V",
            )
        }
    }
}

// endregion

// region Navigation bar

/** The main landing screen's badge state, built with one entry per bottom bar tab. */
private object LandingTabsFingerprint : Fingerprint(
    name = "<init>",
    strings = listOf("android_webview_grok_tab_enabled"),
    custom = { method, _ ->
        method.parameterTypes.size >= 5 && method.implementation?.instructions?.any {
            it.opcode == Opcode.NEW_INSTANCE && it.getReference<TypeReference>()?.type == "Ljava/util/LinkedHashMap;"
        } == true
    },
)

@Suppress("unused")
val customizeNavigationBarPatch = bytecodePatch(
    name = "Customize Navigation Bar items",
    description = "Hides tabs from the bottom navigation bar. Home always stays.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_X)
    dependsOn(xExtensionPatch, featureFlagsPatch)

    val hidden = hideOptions(
        linkedMapOf(
            "explore" to "Explore",
            "grok" to "Grok",
            "notifications" to "Notifications",
            "dm" to "Messages",
        ),
        defaultOn = setOf("grok"),
    )

    execute {
        hidden.writeHidden(CustomiseSetting("navBarHidden"))
        forceFeatureFlag("android_webview_grok_tab_enabled", false)

        // The tabs are filtered into a list, then a map sized for it is created, then the list is
        // iterated to fill the map. The list is filtered when that iteration starts: the map's
        // creation is the loop exit, a branch target, and code added there would be skipped.
        // The iteration starts with iterator() up to 12.50 and with size() (an indexed loop) from
        // 12.51.
        LandingTabsFingerprint.method.apply {
            val mapCreated = instructions.first { instruction ->
                instruction.opcode == Opcode.INVOKE_DIRECT &&
                    instruction.getReference<MethodReference>()?.let { it.definingClass == "Ljava/util/LinkedHashMap;" && it.name == "<init>" } == true
            }.location.index
            val iteration = instructions.firstOrNull { instruction ->
                instruction.location.index > mapCreated &&
                    instruction.getReference<MethodReference>()?.name in setOf("iterator", "size")
            } ?: throw PatchException("The landing tabs are not iterated after the map is created")
            val tabs = (iteration as FiveRegisterInstruction).registerC

            addInstructions(
                iteration.location.index,
                "invoke-static/range { v$tabs .. v$tabs }, $CUSTOMISE_CLASS->navBar(Ljava/util/List;)V",
            )
        }
    }
}

// endregion

// region Reply sorting

/** The reply sorts a conversation offers: Relevance, Recency and Likes. */
private object ReplySortFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("Relevance", "Recency", "Likes"),
    custom = { method, classDef -> classDef.type.startsWith("Lcom/x/models/") && classDef.superclass == "Ljava/lang/Enum;" },
)

@Suppress("unused")
val customizeReplySortingPatch = bytecodePatch(
    name = "Customize default reply sorting",
    description = "Sets the sort replies open with.",
) {
    compatibleWith(COMPATIBILITY_X)
    dependsOn(xExtensionPatch)

    val sort by stringOption(
        key = "replySort",
        default = "Relevance",
        values = mapOf("Relevance" to "Relevance", "Recent" to "Recency", "Likes" to "Likes"),
        title = "Default sort",
        required = true,
    )

    execute {
        CustomiseSetting("replySortChoice").method.returnEarly(sort!!)

        // The conversation repository takes the post id and then the sort, and the timeline source
        // it loads them through. Which code makes it varies (the conversation itself up to 12.38,
        // a factory from 12.39), and so do the arguments around the id (12.46 added a Boolean
        // first; 12.53 put two arguments between the id and the sort), so it is found by that
        // shape. Other post classes take the id and the sort but no timeline source.
        val sortType = ReplySortFingerprint.classDef.type
        fun sortIndex(method: Method): Int? {
            if (method.name != "<init>") return null
            val params = method.parameterTypes.map { it.toString() }
            val index = (1 until params.size).firstOrNull { params[it] == sortType && "J" in params.subList(0, it) } ?: return null
            return index.takeIf { params.any { it.startsWith("Lcom/x/repositories/urt/") } }
        }
        val repositories = mutableListOf<Pair<ClassDef, Method>>()
        classDefForEach { classDef ->
            if (!classDef.type.startsWith("Lcom/x/repositories/post/")) return@classDefForEach
            classDef.methods.filter { sortIndex(it) != null }.forEach { repositories += classDef to it }
        }
        val (repositoryClass, constructor) = repositories.singleOrNull()
            ?: throw PatchException("Expected one conversation repository taking the post id and the sort, found ${repositories.size}")

        mutableClassDefBy(repositoryClass).methods.first {
            it.name == "<init>" && it.parameterTypes == constructor.parameterTypes
        }.apply {
            // p0 is the receiver; the arguments before the sort fill the registers after it (a
            // long, like the post id, takes two).
            val index = sortIndex(constructor)!!
            val sortRegister = "p${1 + constructor.parameterTypes.take(index).map { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }.sum()}"

            addInstructions(
                0,
                """
                invoke-static/range { $sortRegister .. $sortRegister }, $CUSTOMISE_CLASS->replySort(Ljava/lang/Enum;)Ljava/lang/Enum;
                move-result-object $sortRegister
                check-cast $sortRegister, $sortType
                """,
            )
        }
    }
}

// endregion

// region Explore tabs

private object UrpPageFragmentToStringFingerprint : Fingerprint(
    name = "toString",
    strings = listOf("UrpPageFragment(page_body="),
)

@Suppress("unused")
val customizeExploreTabsPatch = bytecodePatch(
    name = "Customize explore tabs",
    description = "Hides tabs from the Explore page.",
) {
    compatibleWith(COMPATIBILITY_X)
    dependsOn(xExtensionPatch)

    val hidden by stringsOption(
        key = "hiddenExploreTabs",
        default = emptyList(),
        title = "Hidden tabs",
        description = "The ids of the tabs to hide, e.g. trending, news, sports, entertainment. The server names them, " +
            "so they are matched without regard to case, hyphens or underscores.",
    )

    execute {
        CustomiseSetting("exploreTabsHidden").method.returnEarly(
            hidden.orEmpty().map { it.lowercase().replace("_", "").replace("-", "").trim() }.filter { it.isNotEmpty() }.joinToString(","),
        )

        // The server sends the page; one mapper turns its segmented timelines into tabs.
        val pageType = UrpPageFragmentToStringFingerprint.classDef.type
        val mapper = classDefBy { classDef ->
            classDef.methods.any { method ->
                AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "Ljava/util/List;" &&
                    method.parameterTypes.map { it.toString() } == listOf(pageType)
            }
        }

        mutableClassDefBy(mapper).methods.single { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "Ljava/util/List;" &&
                method.parameterTypes.map { it.toString() } == listOf(pageType)
        }.apply {
            // Every return: the tab list's is a loop exit, which a plain insert would not reach.
            instructions.filter { it.opcode == Opcode.RETURN_OBJECT }.map { it.location.index }.sortedDescending().forEach { index ->
                val tabs = getInstruction<OneRegisterInstruction>(index).registerA
                addInstructionsAtControlFlowLabel(
                    index,
                    """
                    invoke-static/range { v$tabs .. v$tabs }, $CUSTOMISE_CLASS->exploreTabs(Ljava/util/List;)Ljava/util/List;
                    move-result-object v$tabs
                    """,
                )
            }
        }
    }
}

// endregion

// region Notification tabs

@Suppress("unused")
val customizeNotificationTabsPatch = bytecodePatch(
    name = "Customize notification tabs",
    description = "Hides tabs from Notifications. At least one tab always stays.",
) {
    compatibleWith(COMPATIBILITY_X)
    dependsOn(xExtensionPatch)

    val hidden = hideOptions(
        linkedMapOf("all" to "All", "mentions" to "Mentions", "verified" to "Verified", "priority" to "Priority"),
    )

    execute {
        hidden.writeHidden(CustomiseSetting("notificationTabsHidden"))
        filterArraysOf(ToStringFingerprint("Tab(notificationTabType=").classDef.type, "notificationTabs")
    }
}

// endregion

// region Search suggestions

private object SearchTypeaheadQueryFingerprint : Fingerprint(
    name = "name",
    returnType = "Ljava/lang/String;",
    strings = listOf("SearchTypeahead"),
)

@Suppress("unused")
val customizeSearchSuggestionsPatch = bytecodePatch(
    name = "Customize search suggestions",
    description = "Hides kinds of suggestion from the search box.",
) {
    compatibleWith(COMPATIBILITY_X)
    dependsOn(xExtensionPatch)

    val hidden = hideOptions(linkedMapOf("users" to "accounts", "suggestions" to "search suggestions"))

    execute {
        hidden.writeHidden(CustomiseSetting("searchSuggestionsHidden"))

        // The typeahead query is only run by the mapper that turns its results into suggestions.
        val queryType = SearchTypeaheadQueryFingerprint.classDef.type
        val mapper = classDefBy { classDef ->
            classDef.methods.any { method ->
                method.implementation?.instructions?.any {
                    it.opcode == Opcode.NEW_INSTANCE && it.getReference<TypeReference>()?.type == queryType
                } == true && method.parameterTypes.lastOrNull()?.toString() == "Lkotlin/coroutines/Continuation;"
            }
        }

        mutableClassDefBy(mapper).methods.single { method ->
            method.implementation?.instructions?.any {
                it.opcode == Opcode.NEW_INSTANCE && it.getReference<TypeReference>()?.type == queryType
            } == true
        }.apply {
            // The suggestions are returned wrapped in a success result: new-instance, then its
            // constructor taking the list, then return.
            val success = instructions.indices.single { index ->
                val constructor = instructions.getOrNull(index + 1)
                instructions[index].opcode == Opcode.NEW_INSTANCE &&
                    constructor?.opcode == Opcode.INVOKE_DIRECT &&
                    constructor.getReference<MethodReference>()?.parameterTypes?.map { it.toString() } == listOf("Ljava/lang/Object;") &&
                    instructions.getOrNull(index + 2)?.opcode == Opcode.RETURN_OBJECT
            }
            val list = getInstruction<FiveRegisterInstruction>(success + 1).registerD

            addInstructions(
                success,
                """
                invoke-static/range { v$list .. v$list }, $CUSTOMISE_CLASS->searchTypeahead(Ljava/util/List;)Ljava/util/List;
                move-result-object v$list
                """,
            )
        }
    }
}

// endregion

// region Search tabs

@Suppress("unused")
val customizeSearchTabsPatch = bytecodePatch(
    name = "Customize search tab items",
    description = "Hides tabs from search results. At least one tab always stays.",
) {
    compatibleWith(COMPATIBILITY_X)
    dependsOn(xExtensionPatch)

    val hidden = hideOptions(
        linkedMapOf("top" to "Top", "latest" to "Latest", "people" to "People", "media" to "Media", "lists" to "Lists"),
    )

    execute {
        hidden.writeHidden(CustomiseSetting("searchTabsHidden"))
        filterArraysOf(ToStringFingerprint("SearchTab(searchType=").classDef.type, "searchTabs")
    }
}

// endregion

// region Side bar

/** The side bar composables. Its pill was renamed from "discount" to "offer" in 12.43. */
private object DrawerFingerprint : Fingerprint(strings = listOf("DrawerOfferPillAlpha"))
private object LegacyDrawerFingerprint : Fingerprint(strings = listOf("DrawerDiscountPillAlpha"))

/** The side bar rows, keyed by option, with the string resources their titles come from. */
private val SIDE_BAR_ROWS = linkedMapOf(
    "premium" to listOf("settings_subscription_title", "settings_subscription_premium_plus_title", "drawer_subscription_title"),
    "money" to listOf("drawer_money_title"),
    "communities" to listOf("drawer_communities_title"),
    "sports" to listOf("drawer_sports_title"),
    "bookmarks" to listOf("bookmarks_title", "drawer_history_title"),
    "communityNotes" to listOf("birdwatch_pivot_header_title"),
    "offlineVideos" to listOf("offline_videos_title"),
    "lists" to listOf("drawer_lists"),
    "boost" to listOf("quick_promote_boost_button_text"),
    "spaces" to listOf("spaces_tab_name"),
    "followRequests" to listOf("follow_requests_title"),
    "monetization" to listOf("monetization_drawer_menu_title"),
    "creatorStudio" to listOf("creator_studio_drawer_menu_title"),
    "analytics" to listOf("subscriptions_drawer_menu_group_analytics"),
    "grok" to listOf(
        "drawer_open_grok", "drawer_get_grok", "drawer_grok_bot_create_a_bot", "drawer_grok_bot_hire_a_bot",
        "drawer_grok_bot_try_grok_bot", "drawer_grok_bot_try_ai_teammate", "drawer_grok_bot_automate_work",
    ),
)

@Suppress("unused")
val customizeSideBarPatch = bytecodePatch(
    name = "Customize side bar items",
    description = "Hides rows from the side bar.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_X)
    dependsOn(xExtensionPatch)

    val hidden = hideOptions(
        linkedMapOf(
            "premium" to "Premium", "money" to "Money", "communities" to "Communities", "sports" to "Sports",
            "bookmarks" to "Bookmarks / History", "communityNotes" to "Community Notes", "offlineVideos" to "Offline videos",
            "lists" to "Lists", "boost" to "Boost", "spaces" to "Spaces", "followRequests" to "Follow requests",
            "monetization" to "Monetization", "creatorStudio" to "Creator Studio", "analytics" to "Analytics",
            "grok" to "Grok",
        ),
        defaultOn = setOf("grok"),
    )

    execute {
        CustomiseSetting("sideBarHidden").method.returnEarly(
            hidden.filterValues { it.value == true }.keys.flatMap { SIDE_BAR_ROWS.getValue(it) }.joinToString(","),
        )

        // The side bar has no list: each row is drawn by a row composable called with its localised
        // title as the first argument. The app has merged these over time (two variants up to 12.41,
        // one from 12.42), so every composable of that shape is guarded rather than a fixed count. A
        // hidden row returns before its composable starts its group.
        val drawer = DrawerFingerprint.classDefOrNull ?: LegacyDrawerFingerprint.classDef
        val rows = mutableClassDefBy(drawer).methods.filter { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
                method.parameterTypes.map { it.toString() }.let { parameters ->
                    parameters.firstOrNull() == "Ljava/lang/String;" &&
                        parameters.getOrNull(2) == "Lkotlin/jvm/functions/Function0;" &&
                        "Landroidx/compose/runtime/Composer;" in parameters
                }
        }
        if (rows.isEmpty()) throw PatchException("Expected the side bar's row composable(s), found none")

        rows.forEach { row ->
            row.addInstructionsWithLabels(
                0,
                """
                invoke-static/range { p0 .. p0 }, $CUSTOMISE_CLASS->hideDrawerItem(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :show
                return-void
                """,
                ExternalLabel("show", row.getInstruction(0)),
            )
        }
    }
}

// endregion

// region Home tabs

/** Rebuilds the home tabs with the pinned lists and communities once they load. */
private object PinnedHomeTabsFingerprint : Fingerprint(
    name = "invokeSuspend",
    strings = listOf("hometimeline_pinned_tabs_special_effects_enabled"),
)

@Suppress("unused")
val customizeTimelineTopBarPatch = bytecodePatch(
    name = "Customize timeline top bar",
    description = "Hides tabs from the top of the home timeline. At least one tab always stays.",
) {
    compatibleWith(COMPATIBILITY_X)
    dependsOn(xExtensionPatch)

    val hidden = hideOptions(
        linkedMapOf(
            "forYou" to "For you",
            "following" to "Following",
            "subscriptions" to "Subscriptions",
            "topicsUpsell" to "the topics suggestion",
            "pinnedLists" to "pinned lists",
            "pinnedCommunities" to "pinned communities",
            "pinnedTopics" to "pinned topics",
        ),
    )

    val hideAddTab by booleanOption(
        key = "hideAddTab",
        default = false,
        title = "Hide the Add tab",
        description = "Hides the + tab that pins a new timeline to the top bar.",
    )

    dependsOn(resourceMappingPatch)

    execute {
        // The + tab is drawn by its own composable, labelled "Add tab". Returning before its
        // group starts draws nothing.
        if (hideAddTab == true) {
            val label = getResourceId(ResourceType.STRING, "add_tab")
            val addTab = classDefBy { classDef ->
                classDef.methods.any { method -> method.isAddTab(label) }
            }
            mutableClassDefBy(addTab).methods.single { it.isAddTab(label) }.addInstructions(0, "return-void")
        }

        hidden.writeHidden(CustomiseSetting("homeTabsHidden")) { it.lowercase() }

        // The default tabs, For you and Following.
        filterArraysOf(ToStringFingerprint("Tab(homeTabType=").classDef.type, "homeTabs")

        // The full list, rebuilt once pinned timelines load, just before the pager is given it. The
        // pager's setter is the method's only virtual call taking just a List. The call before it
        // that hands the list on to navigation changes shape under R8 (a static call taking the list
        // up to 12.42, a lambda capturing it from 12.43), so the list is filtered before its first
        // use in the setter's block.
        PinnedHomeTabsFingerprint.method.apply {
            val setter = instructions.first { instruction ->
                instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                    instruction.getReference<MethodReference>()?.let { reference ->
                        reference.returnType == "V" && reference.parameterTypes.map { it.toString() } == listOf("Ljava/util/List;")
                    } == true
            }
            val tabs = (setter as FiveRegisterInstruction).registerD

            var blockStart = setter.location.index
            while (blockStart > 0 && getInstruction(blockStart - 1) !is OffsetInstruction &&
                getInstruction(blockStart - 1).opcode !in BLOCK_ENDS
            ) blockStart--
            val firstUse = (blockStart..setter.location.index).first { getInstruction(it).reads(tabs) }

            addInstructionsAtControlFlowLabel(
                firstUse,
                "invoke-static/range { v$tabs .. v$tabs }, $CUSTOMISE_CLASS->homeTabsList(Ljava/util/List;)V",
            )
        }
    }
}

// endregion

private val BLOCK_ENDS = setOf(
    Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT, Opcode.THROW,
)

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.reads(register: Int) = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount).contains(register)
    is RegisterRangeInstruction -> register in startRegister until startRegister + registerCount
    else -> false
}

private fun com.android.tools.smali.dexlib2.iface.Method.isAddTab(label: Long) =
    AccessFlags.STATIC.isSet(accessFlags) && returnType == "V" &&
        parameterTypes.map { it.toString() } == listOf("Lkotlin/jvm/functions/Function0;", "Landroidx/compose/runtime/Composer;", "I") &&
        implementation?.instructions?.any {
            (it as? com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction)?.wideLiteral == label
        } == true
