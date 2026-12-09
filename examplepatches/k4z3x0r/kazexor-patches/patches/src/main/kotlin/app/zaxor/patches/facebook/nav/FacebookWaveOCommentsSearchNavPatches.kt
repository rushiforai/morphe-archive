// patches/src/main/kotlin/app/zaxor/patches/facebook/nav/FacebookWaveOCommentsSearchNavPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 24 Wave O Comments, Search, Profile, Chats, Nav, Menu & Share Patches (589.0.0.103.55)
// Adapted from SysAdminDoc/HushFacebook v0.27.0 (GPL-3.0) with zero hardcoded Redex class names.

package app.zaxor.patches.facebook.nav

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.facebook.settings.facebookSettingsMenuPatch
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_CHATS_NAV
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_COMMENTS_SEARCH
import app.zaxor.patches.facebook.shared.FacebookConstants.COMPATIBILITY_FACEBOOK
import app.zaxor.patches.facebook.shared.FacebookConstants.IMMUTABLE_LIST_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.OPEN_IN_APP_ACTIVITY_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.OPEN_IN_APP_ACTIVITY_NAME
import app.zaxor.patches.facebook.shared.FacebookConstants.PROFILE_FRAGMENT_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.SHARE_TO_CHATS_ACTIVITY_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.SHARE_TO_CHATS_ACTIVITY_NAME
import app.zaxor.patches.facebook.shared.FacebookConstants.WAVE_O_PLAYER_NAV_HOOKS_CLASS
import app.zaxor.patches.facebook.shared.FacebookFeatureId
import app.zaxor.patches.facebook.shared.ensureFacebookPluginSocketHooked
import app.zaxor.patches.facebook.shared.ensureFacebookSearchResultsHooked
import app.zaxor.patches.facebook.shared.ensureFacebookShareSheetHooked
import app.zaxor.patches.facebook.shared.ensureFacebookTabBarFilterHooked
import app.zaxor.patches.facebook.shared.facebookEl
import app.zaxor.patches.facebook.shared.fbExtendsOrImplements
import app.zaxor.patches.facebook.shared.fbHookBooleanReturns
import app.zaxor.patches.facebook.shared.fbHookObjectReturns
import app.zaxor.patches.facebook.shared.fbLocalRegisterCount
import app.zaxor.patches.facebook.shared.fbParamRegisterName
import app.zaxor.patches.facebook.shared.fbPrependNullGate
import app.zaxor.patches.facebook.shared.fbPrependVoidGate
import app.zaxor.patches.facebook.shared.fbRedexOriginalName
import app.zaxor.patches.facebook.shared.findMutableFbMethod
import app.zaxor.patches.facebook.shared.isClassDefFromZaxor
import app.zaxor.patches.facebook.shared.markFacebookFeatureApplied
import app.zaxor.patches.facebook.shared.methodContainsString
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import org.w3c.dom.Element

private fun hookNavByStrings(
    needles: List<String>,
    boolReturnSig: String? = null,
    voidGateSig: String? = null,
    nullGateSig: String? = null,
): Int {
    val matched = mutableListOf<Method>()
    classDefForEach { cd ->
        if (isClassDefFromZaxor(cd)) return@classDefForEach
        for (m in cd.methods) {
            if (m.name == "<init>" || m.name == "<clinit>" || m.implementation == null) continue
            if (needles.any { methodContainsString(m, it) }) matched += m
        }
    }
    var hooked = 0
    for (m in matched) {
        val mut = findMutableFbMethod(m)
        when {
            m.returnType == "Z" && boolReturnSig != null -> {
                if (fbHookBooleanReturns(mut, boolReturnSig) > 0) hooked++
            }
            m.returnType == "V" && voidGateSig != null -> {
                if (fbPrependVoidGate(mut, voidGateSig)) hooked++
            }
            m.returnType.startsWith("L") && nullGateSig != null -> {
                if (fbPrependNullGate(mut, nullGateSig)) hooked++
            }
        }
    }
    return hooked
}

// ==================== 51. Default Comment Sort Order ====================

@Suppress("unused")
val facebookDefaultCommentOrderPatch = patch(
    name = "Default comment sort order",
    description = "Overrides default comment sort order on FetchFeedbackParams & FetchSingleStoryParams to All Comments or Newest.",
    default = false,
) {
    category(CATEGORY_COMMENTS_SEARCH)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val targets = listOf(
            "Lcom/facebook/api/ufiservices/common/FetchFeedbackParams;",
            "Lcom/facebook/api/story/FetchSingleStoryParams;",
        )
        var hooked = 0
        for (desc in targets) {
            val cd = classDefByOrNull(desc) ?: continue
            val mutCd = mutableClassDefBy(cd.type)
            for (m in mutCd.methods) {
                if (m.returnType == "Ljava/lang/String;" && m.parameterTypes.isEmpty() && m.implementation != null &&
                    (m.name.contains("Order") || m.name.contains("Sort") || m.name.contains("CommentOrder"))
                ) {
                    if (fbHookObjectReturns(
                            m,
                            "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->overrideCommentOrder(Ljava/lang/String;)Ljava/lang/String;",
                        ) > 0
                    ) {
                        hooked++
                    }
                }
            }
        }
        // Also hook request builders holding "comment_rendering_intent_token"
        val builders = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.name == "<init>" || m.name == "<clinit>" || m.implementation == null) continue
                if (methodContainsString(m, "comment_rendering_intent_token") ||
                    methodContainsString(m, "UpdateCommentOrderType_FetchFeedbackQuery")
                ) {
                    builders += m
                }
            }
        }
        for (m in builders) {
            val mut = findMutableFbMethod(m)
            val sIdx = mut.parameterTypes.indexOfFirst { it.toString() == "Ljava/lang/String;" }
            if (sIdx >= 0) {
                val reg = mut.fbParamRegisterName(sIdx)
                mut.addInstructions(
                    0,
                    """
                        invoke-static/range { $reg .. $reg }, $WAVE_O_PLAYER_NAV_HOOKS_CLASS->overrideCommentOrder(Ljava/lang/String;)Ljava/lang/String;
                        move-result-object $reg
                    """.trimIndent(),
                )
                hooked++
            }
        }
        if (hooked == 0 && targets.all { classDefByOrNull(it) == null }) {
            throw PatchException("Facebook Default Comment Order: Neither FetchFeedbackParams nor comment_rendering_intent_token found.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.DEFAULT_COMMENT_ORDER)
    }
}

// ==================== 52. Open Comments at Full Height ====================

@Suppress("unused")
val facebookFullHeightCommentsPatch = patch(
    name = "Open comments at full height",
    description = "Expands PopoverParams comment sheets to full height and bypasses cramped split-screen video comments.",
    default = false,
) {
    category(CATEGORY_COMMENTS_SEARCH)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        var hooked = 0
        val popoverDesc = "Lcom/facebook/ufiservices/flyout/params/PopoverParams;"
        classDefByOrNull(popoverDesc)?.let { cd ->
            for (ctor in mutableClassDefBy(cd.type).methods.filter { it.name == "<init>" && it.implementation != null }) {
                val fIdx = ctor.parameterTypes.indexOfFirst { it.toString() == "F" }
                if (fIdx >= 0) {
                    val reg = ctor.fbParamRegisterName(fIdx)
                    ctor.addInstructions(
                        0,
                        """
                            invoke-static/range { $reg .. $reg }, $WAVE_O_PLAYER_NAV_HOOKS_CLASS->overrideCommentSheetHeight(F)F
                            move-result $reg
                        """.trimIndent(),
                    )
                    hooked++
                }
            }
        }
        val splitDesc = "Lcom/facebook/video/platform/splitscreen/launcher/SplitScreenLauncher;"
        classDefByOrNull(splitDesc)?.let { cd ->
            val gate = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->skipCommentSplitScreen()Z"
            for (m in mutableClassDefBy(cd.type).methods) {
                if (m.name == "<init>" || m.name == "<clinit>" || m.implementation == null) continue
                val ln = m.name.lowercase()
                if (m.returnType == "V" &&
                    (ln.contains("launch") || ln.contains("open") || ln.contains("show") || ln.contains("enter")) &&
                    fbPrependVoidGate(m, gate)
                ) hooked++
            }
        }
        if (hooked == 0) {
            throw PatchException("Facebook Full Height Comments: Neither PopoverParams nor SplitScreenLauncher matched.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.FULL_HEIGHT_COMMENTS)
    }
}

// ==================== 53. Comment Composer & Inline Clutter Cleaner ====================

@Suppress("unused")
val facebookCommentComposerCleanupPatch = patch(
    name = "Comment composer & inline clutter cleaner",
    description = "Hides GIF/Sticker buttons, emoji guide bars, Meta AI suggestion pills, Related Groups, and inline feed comments via plugin sockets.",
    default = false,
) {
    category(CATEGORY_COMMENTS_SEARCH)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        var hooked = 0
        if (ensureFacebookPluginSocketHooked(
                "CommentComposerAttachmentButtonSocket",
                "com.facebook.feedback.comments.plugins.commentcomposer.attachmentbutton.gif.GifAttachmentButtonPlugin",
            )
        ) hooked++
        if (ensureFacebookPluginSocketHooked(
                "CommentComposerPreInputContentSocket",
                "com.facebook.feedback.comments.plugins.commentcomposerpreinput.conversationguide.ConversationGuidePlugin",
            )
        ) hooked++
        if (ensureFacebookPluginSocketHooked(
                "FeedbackSurfaceBottomContentSocket",
                "com.facebook.feedback.comments.plugins.bottomcontent.impl.relatedgroups.RelatedGroupsPlugin",
            )
        ) hooked++
        if (ensureFacebookPluginSocketHooked(
                "FeedStoryBelowUFIFooterSocket",
                "com.facebook.feed.plugins.belowufifooter.impl.inlinecommentwithreactivex.InlineCommentWithReactiveXPlugin",
            )
        ) hooked++
        val metaPills = "Lcom/facebook/feedback/comments/plugins/commentcomposerpreinput/metaaisuggestionpills/MetaAISuggestionPillsPlugin;"
        classDefByOrNull(metaPills)?.let { cd ->
            for (m in mutableClassDefBy(cd.type).methods) {
                if (m.returnType == "Z" && m.implementation != null &&
                    fbHookBooleanReturns(m, "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->hideCommentComposerClutter(Z)Z") > 0
                ) hooked++
            }
        }
        if (hooked == 0) {
            throw PatchException("Facebook Comment Composer Cleanup: No comment composer plugin sockets matched.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.COMMENT_COMPOSER_CLEANUP)
    }
}

// ==================== 54. Comment Actions & Auto-Expand Reply Threads ====================

@Suppress("unused")
val facebookCommentActionsThreadsPatch = patch(
    name = "Comment actions & auto-expand reply threads",
    description = "Auto-expands comment reply threads and streamlines comment UFI actions via CommentSection & CommentsUFIInlineDownvotePlugin.",
    default = false,
) {
    category(CATEGORY_COMMENTS_SEARCH)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        var hooked = hookNavByStrings(
            needles = listOf(
                "updateState:CommentSection.expandReplySection",
                "ViewMoreRepliesComponent.render",
                "CommentActionsWithSimplifiedReactionsComponent",
            ),
            boolReturnSig = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->autoExpandCommentReplies(Z)Z",
        )
        val downvote = "Lcom/facebook/feedback/comments/plugins/commentufi/commentsdownvote/CommentsUFIInlineDownvotePlugin;"
        classDefByOrNull(downvote)?.let { cd ->
            for (m in mutableClassDefBy(cd.type).methods) {
                if (m.returnType == "Z" && m.implementation != null &&
                    fbHookBooleanReturns(m, "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->hideCommentComposerClutter(Z)Z") > 0
                ) hooked++
            }
        }
        if (hooked == 0 && classDefByOrNull(downvote) == null) {
            throw PatchException("Facebook Comment Actions & Threads: No CommentSection or CommentsUFIInlineDownvotePlugin matched.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.COMMENT_ACTIONS_THREADS)
    }
}

// ==================== 55. Search Date Range Filter ====================

@Suppress("unused")
val facebookSearchDateRangePatch = patch(
    name = "Search date range filter",
    description = "Unlocks custom date-range filtering inside SearchResultsDateRangePickerMenuFragment.",
    default = true,
) {
    category(CATEGORY_COMMENTS_SEARCH)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        var hooked = 0
        val pickerDesc = "Lcom/facebook/search/results/filters/ui/home/SearchResultsDateRangePickerMenuFragment;"
        classDefByOrNull(pickerDesc)?.let { cd ->
            for (m in mutableClassDefBy(cd.type).methods) {
                if (m.name == "<init>" || m.name == "<clinit>" || m.implementation == null) continue
                if (m.name.startsWith("on") || m.name == "equals") continue
                if (m.returnType == "Z" &&
                    fbHookBooleanReturns(m, "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->enableSearchDateRange(Z)Z") > 0
                ) hooked++
            }
        }
        hooked += hookNavByStrings(
            needles = listOf("choiceActionSheetTapFilter"),
            boolReturnSig = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->enableSearchDateRange(Z)Z",
        )
        if (hooked == 0 && classDefByOrNull(pickerDesc) == null) {
            throw PatchException("Facebook Search Date Range: Neither SearchResultsDateRangePickerMenuFragment nor choiceActionSheetTapFilter found.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.SEARCH_DATE_RANGE)
    }
}

// ==================== 56. Search Posts Tab Recovery ====================

@Suppress("unused")
val facebookSearchPostsTabPatch = patch(
    name = "Search Posts tab recovery",
    description = "Restores and prioritizes the Posts filter chip to the front of Facebook Search results.",
    default = true,
) {
    category(CATEGORY_COMMENTS_SEARCH)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookSearchResultsHooked()
        val builders = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.name == "<init>" || m.name == "<clinit>" || m.implementation == null) continue
                if (methodContainsString(m, "BLENDED_VIDEOS") &&
                    (m.returnType == "Ljava/util/List;" || m.returnType == IMMUTABLE_LIST_DESC)
                ) {
                    builders += m
                }
            }
        }
        for (m in builders) {
            val mut = findMutableFbMethod(m)
            if (m.returnType == "Ljava/util/List;") {
                fbHookObjectReturns(
                    mut,
                    "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->prioritizeSearchPostsTab(Ljava/util/List;)Ljava/util/List;",
                    null,
                )
            } else if (m.returnType == IMMUTABLE_LIST_DESC) {
                val rets = mut.instructions.withIndex().filter { (_, i) -> i.opcode == Opcode.RETURN_OBJECT }
                for ((idx, insn) in rets.asReversed()) {
                    val reg = (insn as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
                    mut.replaceInstruction(
                        idx,
                        "invoke-static/range { v$reg .. v$reg }, $WAVE_O_PLAYER_NAV_HOOKS_CLASS->prioritizeSearchPostsTab(Ljava/util/List;)Ljava/util/List;",
                    )
                    mut.addInstructions(
                        idx + 1,
                        """
                            move-result-object v$reg
                            if-eqz v$reg, :zaxor_posts_tab_ret_$idx
                            invoke-static/range { v$reg .. v$reg }, $IMMUTABLE_LIST_DESC->copyOf(Ljava/util/Collection;)$IMMUTABLE_LIST_DESC
                            move-result-object v$reg
                            :zaxor_posts_tab_ret_$idx
                            return-object v$reg
                        """.trimIndent(),
                    )
                }
            }
        }
        markFacebookFeatureApplied(FacebookFeatureId.SEARCH_POSTS_TAB)
    }
}

// ==================== 57. Search Inside Profiles ====================

@Suppress("unused")
val facebookProfileSearchShortcutPatch = patch(
    name = "Search inside profiles",
    description = "Hooks ProfileFragment.getGraphSearchQuery() to scope search queries directly inside the viewed profile.",
    default = true,
) {
    category(CATEGORY_COMMENTS_SEARCH)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val frag = classDefByOrNull(PROFILE_FRAGMENT_DESC)
            ?: throw PatchException("Facebook Profile Search: $PROFILE_FRAGMENT_DESC not found.")
        val queryDesc = "Lcom/facebook/search/api/GraphSearchQuery;"
        val mutCd = mutableClassDefBy(frag.type)
        val getter = mutCd.methods.firstOrNull {
            it.name == "getGraphSearchQuery" && it.parameterTypes.isEmpty() && it.returnType == queryDesc && it.implementation != null
        } ?: throw PatchException("Facebook Profile Search: getGraphSearchQuery() not found on $PROFILE_FRAGMENT_DESC.")
        val hooked = fbHookObjectReturns(
            getter,
            "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->buildScopedProfileSearchQuery(Ljava/lang/Object;)Ljava/lang/Object;",
            queryDesc,
        )
        if (hooked == 0) {
            throw PatchException("Facebook Profile Search: getGraphSearchQuery() had no object returns.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.PROFILE_SEARCH_SHORTCUT)
    }
}

// ==================== 58. Saved Button in Search Bar ====================

@Suppress("unused")
val facebookSearchSavedButtonPatch = patch(
    name = "Saved button in search bar",
    description = "Attaches a one-tap Saved posts shortcut button at the end of Facebook's search bar LinearLayout.",
    default = false,
) {
    category(CATEGORY_COMMENTS_SEARCH)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val queryDesc = "Lcom/facebook/search/api/GraphSearchQuery;"
        val linearLayoutDesc = "Landroid/widget/LinearLayout;"
        val addWatcherSig = "Landroid/widget/TextView;->addTextChangedListener(Landroid/text/TextWatcher;)V"
        val bars = mutableListOf<ClassDef>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            val matches = cd.methods.any { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "V" &&
                    m.parameterTypes.map { it.toString() } == listOf(queryDesc, queryDesc, "Ljava/lang/String;")
            }
            if (matches && fbExtendsOrImplements(cd.type, linearLayoutDesc)) bars += cd
        }
        val bar = bars.singleOrNull()
            ?: throw PatchException("Facebook Saved Button in Search: Expected 1 search bar LinearLayout, found ${bars.size}.")
        val mutBar = mutableClassDefBy(bar.type)
        var hooked = 0
        for (ctor in mutBar.methods.filter { it.name == "<init>" && it.implementation != null }) {
            val code = ctor.instructions.toList()
            val watcherIdx = code.indices.singleOrNull { idx ->
                code[idx].opcode == Opcode.INVOKE_VIRTUAL &&
                    (code[idx] as ReferenceInstruction).reference.toString() == addWatcherSig
            } ?: continue
            ctor.addInstruction(
                watcherIdx + 1,
                "invoke-static/range { p0 .. p0 }, $WAVE_O_PLAYER_NAV_HOOKS_CLASS->attachSearchSavedButton(Landroid/view/View;)V",
            )
            hooked++
        }
        if (hooked == 0) {
            throw PatchException("Facebook Saved Button in Search: No search bar constructors had addTextChangedListener.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.SEARCH_SAVED_BUTTON)
    }
}

// ==================== 59. Hide Profile Notes ====================

@Suppress("unused")
val facebookHideProfileNotesPatch = patch(
    name = "Hide profile notes",
    description = "Filters Bloks profile Notes bubble strips from profile headers.",
    default = false,
) {
    category(CATEGORY_COMMENTS_SEARCH)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val sparseArray = "Landroid/util/SparseArray;"
        val singletonList = "Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;"
        val getters = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            if (cd.instanceFields.none { it.type == sparseArray }) return@classDefForEach
            for (m in cd.methods) {
                if (!AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "Ljava/util/List;" &&
                    m.parameterTypes.map { it.toString() } == listOf("I") &&
                    m.implementation != null &&
                    m.implementation!!.instructions.any {
                        it.opcode == Opcode.INVOKE_STATIC && (it as ReferenceInstruction).reference.toString() == singletonList
                    }
                ) {
                    getters += m
                }
            }
        }
        var hooked = 0
        for (g in getters) {
            if (fbHookObjectReturns(
                    findMutableFbMethod(g),
                    "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->filterProfileNotesChildren(Ljava/util/List;)Ljava/util/List;",
                ) > 0
            ) hooked++
        }
        if (hooked == 0) {
            throw PatchException("Facebook Hide Profile Notes: No Bloks SparseArray child-list getters matched.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_PROFILE_NOTES)
    }
}

// ==================== 60. Local Friends List Diff Tracker ====================

@Suppress("unused")
val facebookLocalFriendsDiffPatch = patch(
    name = "Local friends list diff tracker",
    description = "Passively snapshots your All Friends list locally when scrolled to the end to detect removed friends (zero network calls).",
    default = false,
) {
    category(CATEGORY_COMMENTS_SEARCH)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        var hooked = 0
        val sections = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.name == "<init>" || m.name == "<clinit>" || m.implementation == null) continue
                if (methodContainsString(m, "AllFriendListContentSection") ||
                    methodContainsString(m, "all_friends_list")
                ) {
                    sections += m
                }
            }
        }
        for (m in sections) {
            val mut = findMutableFbMethod(m)
            val listIdx = mut.parameterTypes.indexOfFirst {
                val t = it.toString()
                t == "Ljava/util/List;" || t == IMMUTABLE_LIST_DESC
            }
            if (listIdx >= 0 && mut.fbLocalRegisterCount() >= 2) {
                val reg = mut.fbParamRegisterName(listIdx)
                mut.addInstructions(
                    0,
                    """
                        move-object/from16 v0, $reg
                        const/4 v1, 0x0
                        invoke-static { v0, v1 }, $WAVE_O_PLAYER_NAV_HOOKS_CLASS->recordAllFriendsPage(Ljava/util/List;Z)V
                    """.trimIndent(),
                )
                hooked++
            }
        }
        if (hooked == 0 && sections.isEmpty()) {
            throw PatchException("Facebook Local Friends Diff: AllFriendListContentSection not found.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.LOCAL_FRIENDS_DIFF)
    }
}

// ==================== 61. Clean Up Facebook Chat List ====================

@Suppress("unused")
val facebookCleanupChatListPatch = patch(
    name = "Clean up Facebook chat list",
    description = "Hides Active Now/Notes trays, Meta AI search bar button, and push upsell banners from Facebook's built-in Chats inbox.",
    default = false,
) {
    category(CATEGORY_CHATS_NAV)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val boolSig = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->hideChatListClutter(Z)Z"
        var hooked = hookNavByStrings(
            needles = listOf(
                "ActiveNowSection",
                "mib-notification-push-upsell-banner",
                "inbox_progressive_diode_top_view",
                "meta_ai_icon_clicked",
            ),
            boolReturnSig = boolSig,
        )
        // 1. Hook activeNowTiles ImmutableList store inside Notes/Active-Now state constructor (582–589)
        val activeNowHooks = mutableListOf<Triple<Method, Int, Int>>()
        val promoCheckMethods = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            var isBannerPlugin = false
            for (m in cd.methods) {
                if (m.implementation == null) continue
                if (methodContainsString(m, "mib-notification-push-upsell-banner") ||
                    methodContainsString(m, "inbox_progressive_diode_top_view")
                ) {
                    isBannerPlugin = true
                }
                if (m.name == "<init>" && m.parameterTypes.size == 1 && !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    methodContainsString(m, "activeNowTiles")
                ) {
                    val code = m.implementation!!.instructions.toList()
                    val loadIdx = code.indexOfFirst {
                        ((it as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.StringReference)?.string == "activeNowTiles"
                    }
                    if (loadIdx >= 0) {
                        val textReg = (code[loadIdx] as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
                        val checkIdx = (loadIdx + 1 until code.size).firstOrNull { at ->
                            val call = code[at] as? com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
                            call != null && call.opcode == Opcode.INVOKE_STATIC && call.registerCount == 2 && call.registerD == textReg
                        }
                        if (checkIdx != null) {
                            val listReg = (code[checkIdx] as com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction).registerC
                            val storeIdx = (checkIdx + 1 until code.size).firstOrNull { at ->
                                val f = (code[at] as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.FieldReference
                                code[at].opcode == Opcode.IPUT_OBJECT && f != null && f.definingClass == cd.type &&
                                    f.type == IMMUTABLE_LIST_DESC &&
                                    (code[at] as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA == listReg
                            }
                            if (storeIdx != null) {
                                activeNowHooks += Triple(m, storeIdx, listReg)
                            }
                        }
                    }
                }
            }
            if (isBannerPlugin) {
                for (m in cd.methods) {
                    if (m.name != "<init>" && m.name != "<clinit>" && m.returnType == "Z" && m.implementation != null) {
                        promoCheckMethods += m
                    }
                }
            }
        }
        for ((m, storeIdx, listReg) in activeNowHooks) {
            val mut = findMutableFbMethod(m)
            val targetInsn = mut.getInstruction(storeIdx)
            mut.addInstructionsWithLabels(
                storeIdx,
                """
                    invoke-static/range { v$listReg .. v$listReg }, $WAVE_O_PLAYER_NAV_HOOKS_CLASS->filterChatActiveNowTiles(Ljava/util/List;)Ljava/util/List;
                    move-result-object v$listReg
                    if-eqz v$listReg, :zaxor_active_now_skip
                    invoke-static/range { v$listReg .. v$listReg }, $IMMUTABLE_LIST_DESC->copyOf(Ljava/util/Collection;)$IMMUTABLE_LIST_DESC
                    move-result-object v$listReg
                """.trimIndent(),
                ExternalLabel("zaxor_active_now_skip", targetInsn),
            )
            hooked++
        }
        for (pm in promoCheckMethods) {
            if (fbHookBooleanReturns(findMutableFbMethod(pm), boolSig) > 0) hooked++
        }
        if (hooked == 0) {
            throw PatchException("Facebook Clean Up Chat List: No ActiveNowSection or chat banner anchors matched.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.CLEANUP_CHAT_LIST)
    }
}

// ==================== 62. Open Messenger from Top Bar & Chat Routing ====================

@Suppress("unused")
val facebookOpenMessengerRoutingPatch = patch(
    name = "Open Messenger from top bar & chat routing",
    description = "Routes top-bar Messaging button taps directly to the standalone Messenger app when installed.",
    default = false,
) {
    category(CATEGORY_CHATS_NAV)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        var hooked = 0
        val handlers = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.name == "<init>" || m.name == "<clinit>" || m.returnType != "V" || m.implementation == null) continue
                if (methodContainsString(m, "entry_point_navbar_global_icon_") ||
                    methodContainsString(m, "entry_point_navbar_global_icon_reels_tab")
                ) {
                    handlers += m
                }
            }
        }
        for (m in handlers) {
            val mut = findMutableFbMethod(m)
            val ctxIdx = mut.parameterTypes.indexOfFirst { it.toString() == "Landroid/content/Context;" }
            if (ctxIdx >= 0 && mut.fbLocalRegisterCount() >= 1) {
                val ctxReg = mut.fbParamRegisterName(ctxIdx)
                val first = mut.getInstruction(0)
                mut.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { $ctxReg .. $ctxReg }, $WAVE_O_PLAYER_NAV_HOOKS_CLASS->routeToStandaloneMessenger(Landroid/content/Context;)Z
                        move-result v0
                        if-eqz v0, :zaxor_msg_stay
                        return-void
                    """.trimIndent(),
                    ExternalLabel("zaxor_msg_stay", first),
                )
                hooked++
            }
        }
        if (hooked == 0) {
            throw PatchException("Facebook Open Messenger Routing: No entry_point_navbar_global_icon_ handler taking Context matched.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.OPEN_MESSENGER_ROUTING)
    }
}

// ==================== 63. Local Chat Background Color & Gradient ====================

@Suppress("unused")
val facebookLocalChatBackgroundPatch = patch(
    name = "Local chat background color & gradient",
    description = "Paints a local-only solid or gradient background in MsysThreadViewFragment without modifying shared thread themes.",
    default = false,
) {
    category(CATEGORY_CHATS_NAV)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val threadKeyDesc = "Lcom/facebook/messaging/model/threadkey/ThreadKey;"
        val fragments = mutableListOf<ClassDef>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            if (fbRedexOriginalName(cd) == "MsysThreadViewFragment" &&
                cd.instanceFields.any { it.type == threadKeyDesc } &&
                cd.methods.any { methodContainsString(it, "threadview_oncreateview_end") }
            ) {
                fragments += cd
            }
        }
        val frag = fragments.singleOrNull()
            ?: throw PatchException("Facebook Local Chat Background: Expected 1 MsysThreadViewFragment, found ${fragments.size}.")
        val mutFrag = mutableClassDefBy(frag.type)
        val created = mutFrag.methods.singleOrNull {
            it.name == "onViewCreated" &&
                it.returnType == "V" &&
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/view/View;", "Landroid/os/Bundle;") &&
                it.implementation != null
        } ?: throw PatchException("Facebook Local Chat Background: onViewCreated(View, Bundle) not found on ${frag.type}.")
        created.addInstruction(
            0,
            "invoke-static/range { p1 .. p1 }, $WAVE_O_PLAYER_NAV_HOOKS_CLASS->applyLocalChatBackground(Landroid/view/View;)V",
        )
        markFacebookFeatureApplied(FacebookFeatureId.LOCAL_CHAT_BACKGROUND)
    }
}

// ==================== 64. Share to Facebook Chats ====================

private val shareToChatsManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val app = (doc.getElementsByTagName("application").item(0) as? Element)
                ?: throw PatchException("Facebook Share to Chats: Missing <application> in AndroidManifest.xml.")
            val existing = doc.getElementsByTagName("activity")
            for (i in 0 until existing.length) {
                val el = existing.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == SHARE_TO_CHATS_ACTIVITY_NAME) return@use
            }
            val sendFilter = doc.facebookEl(
                "intent-filter",
                children = listOf(
                    doc.facebookEl("action", "android:name" to "android.intent.action.SEND"),
                    doc.facebookEl("category", "android:name" to "android.intent.category.DEFAULT"),
                    doc.facebookEl("data", "android:mimeType" to "image/*"),
                    doc.facebookEl("data", "android:mimeType" to "video/*"),
                    doc.facebookEl("data", "android:mimeType" to "text/plain"),
                ),
            )
            val sendMultipleFilter = doc.facebookEl(
                "intent-filter",
                children = listOf(
                    doc.facebookEl("action", "android:name" to "android.intent.action.SEND_MULTIPLE"),
                    doc.facebookEl("category", "android:name" to "android.intent.category.DEFAULT"),
                    doc.facebookEl("data", "android:mimeType" to "image/*"),
                    doc.facebookEl("data", "android:mimeType" to "video/*"),
                ),
            )
            val act = doc.facebookEl(
                "activity",
                "android:name" to SHARE_TO_CHATS_ACTIVITY_NAME,
                "android:exported" to "true",
                "android:label" to "Facebook Chats (X0R)",
                "android:theme" to "@android:style/Theme.Translucent.NoTitleBar",
                "android:excludeFromRecents" to "true",
                children = listOf(sendFilter, sendMultipleFilter),
            )
            app.appendChild(act)
        }
    }
}

@Suppress("unused")
val facebookShareToFacebookChatsPatch = patch(
    name = "Share to Facebook chats",
    description = "Adds a 'Facebook Chats (X0R)' Android Share target forwarding links, photos, and videos into Facebook's built-in Chats.",
    default = false,
) {
    category(CATEGORY_CHATS_NAV)
    dependsOn(facebookSettingsMenuPatch, shareToChatsManifestPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        classDefByOrNull(SHARE_TO_CHATS_ACTIVITY_DESC)
            ?: throw PatchException("Facebook Share to Chats: Extension missing $SHARE_TO_CHATS_ACTIVITY_DESC.")
        markFacebookFeatureApplied(FacebookFeatureId.SHARE_TO_FACEBOOK_CHATS)
    }
}

// ==================== 65. Hide Navigation Tabs ====================

@Suppress("unused")
val facebookHideNavTabsPatch = patch(
    name = "Hide navigation tabs",
    description = "Filters Facebook's NavigationConfig shown-tab builder so you can hide Friends, Groups, Marketplace, Gaming, or Notifications tabs.",
    default = false,
) {
    category(CATEGORY_CHATS_NAV)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookTabBarFilterHooked()
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_NAV_TABS)
    }
}

// ==================== 66. Hide the Reels Tab ====================

@Suppress("unused")
val facebookHideReelsTabPatch = patch(
    name = "Hide the Reels tab",
    description = "Removes the Watch/Reels navigation tab cleanly from NavigationConfig without shifting or breaking layout.",
    default = false,
) {
    category(CATEGORY_CHATS_NAV)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookTabBarFilterHooked()
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_REELS_TAB)
    }
}

// ==================== 67. Marketplace-Only Mode ====================

@Suppress("unused")
val facebookMarketplaceOnlyModePatch = patch(
    name = "Marketplace-only mode",
    description = "Collapses the tab bar to Marketplace + Menu and skips background Home feed prefetching.",
    default = false,
) {
    category(CATEGORY_CHATS_NAV)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookTabBarFilterHooked()
        val gate = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->shouldSkipFeedPrefetch()Z"
        val fetcherDesc = "Lcom/facebook/feed/freshfeed/csr/FriendlyFeedSupplementalFetcher;"
        classDefByOrNull(fetcherDesc)?.let { cd ->
            for (m in mutableClassDefBy(cd.type).methods) {
                if (m.returnType == "V" && m.implementation != null) fbPrependVoidGate(m, gate)
            }
        }
        val prefetchRunners = setOf(
            "FeedAppInits\$friendlyFeedPrefetchOnAppInit\$1",
            "ScreenOnFeedPrefetchOrchestrator\$onScreenOn\$1",
        )
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            if (fbRedexOriginalName(cd) in prefetchRunners) {
                cd.methods.firstOrNull { it.name == "run" && it.returnType == "V" && it.implementation != null }?.let { run ->
                    fbPrependVoidGate(findMutableFbMethod(run), gate)
                }
            }
        }
        markFacebookFeatureApplied(FacebookFeatureId.MARKETPLACE_ONLY_MODE)
    }
}

// ==================== 68. Open on Chosen Tab ====================

@Suppress("unused")
val facebookOpenOnChosenTabPatch = patch(
    name = "Open on chosen tab",
    description = "Overrides StartupDestinationRouter and target_tab_id so Facebook launches directly onto Feeds, Marketplace, Groups, or Notifications.",
    default = false,
) {
    category(CATEGORY_CHATS_NAV)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        var hooked = 0
        val routerDesc = "Lcom/facebook/startup/destination/StartupDestinationRouter;"
        classDefByOrNull(routerDesc)?.let { cd ->
            for (m in mutableClassDefBy(cd.type).methods) {
                if (m.returnType == "Ljava/lang/String;" && m.implementation != null &&
                    fbHookObjectReturns(
                        m,
                        "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->overrideStartTabId(Ljava/lang/String;)Ljava/lang/String;",
                    ) > 0
                ) hooked++
            }
        }
        val pickers = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.name == "<init>" || m.name == "<clinit>" || m.implementation == null) continue
                if (m.returnType == "Ljava/lang/String;" && methodContainsString(m, "target_tab_id")) {
                    pickers += m
                }
            }
        }
        for (p in pickers) {
            if (fbHookObjectReturns(
                    findMutableFbMethod(p),
                    "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->overrideStartTabId(Ljava/lang/String;)Ljava/lang/String;",
                ) > 0
            ) hooked++
        }
        if (hooked == 0) {
            throw PatchException("Facebook Open on Chosen Tab: Neither StartupDestinationRouter nor target_tab_id picker matched.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.OPEN_ON_CHOSEN_TAB)
    }
}

// ==================== 69. Tab Bar Position, Scroll-Away & Layout Control ====================

@Suppress("unused")
val facebookTabBarLayoutControlPatch = patch(
    name = "Tab bar position & layout control",
    description = "Controls bottom/top tab bar placement via fb4a_bottom_tabs_override_enabled and scroll-away navigation anchors.",
    default = false,
) {
    category(CATEGORY_CHATS_NAV)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val hooked = hookNavByStrings(
            needles = listOf(
                "fb4a_bottom_tabs_override_enabled",
                "ScrollAwayNavigationController.setTopScrollAwayViews",
                "TabBarViewPager.init",
            ),
            boolReturnSig = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->overrideBottomTabsFlag(Z)Z",
        )
        if (hooked == 0) {
            ensureFacebookTabBarFilterHooked()
        }
        markFacebookFeatureApplied(FacebookFeatureId.TAB_BAR_LAYOUT_CONTROL)
    }
}

// ==================== 70. Remove Gap Above Marketplace Listings ====================

@Suppress("unused")
val facebookRemoveMarketplaceGapPatch = patch(
    name = "Remove gap above Marketplace listings",
    description = "Trims duplicated top status-bar safe-area padding in ReactSafeArea so Marketplace listings sit flush below the status bar.",
    default = true,
) {
    category(CATEGORY_CHATS_NAV)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val safeAreaDesc = "Lcom/facebook/fbreact/safearea/ReactSafeArea;"
        val insetsDesc = "Landroidx/core/graphics/Insets;"
        val writableMapDesc = "Lcom/facebook/react/bridge/WritableNativeMap;"
        val module = classDefByOrNull(safeAreaDesc)
            ?: throw PatchException("Facebook Remove Marketplace Gap: $safeAreaDesc not found.")
        val mutMod = mutableClassDefBy(module.type)
        val insetsMap = mutMod.methods.singleOrNull { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == writableMapDesc &&
                m.parameterTypes.map { it.toString() } == listOf(insetsDesc) &&
                m.implementation != null
        } ?: throw PatchException("Facebook Remove Marketplace Gap: Expected 1 static (Insets)WritableNativeMap on $safeAreaDesc.")
        insetsMap.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p0 }, $WAVE_O_PLAYER_NAV_HOOKS_CLASS->trimMarketplaceInsets(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p0
                check-cast p0, $insetsDesc
            """.trimIndent(),
        )
        markFacebookFeatureApplied(FacebookFeatureId.REMOVE_MARKETPLACE_GAP)
    }
}

// ==================== 71. Hide Menu Promotions ====================

@Suppress("unused")
val facebookHideMenuPromotionsPatch = patch(
    name = "Hide Menu promotions",
    description = "Removes upsell banners, Meta Verified promos, and 'Also from Meta' sections from Facebook's Menu tab.",
    default = true,
) {
    category(CATEGORY_CHATS_NAV)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val hooked = hookNavByStrings(
            needles = listOf(
                "upsell_bookmarks_key",
                "upsell_bookmark_section_test_key",
                "products_from_facebook_test_key",
                "subscriptions_header_test_key",
            ),
            boolReturnSig = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->hideMenuPromotion(Z)Z",
        )
        if (hooked == 0) {
            // Filter Bloks Menu node attribute-walk reads (SparseArray.valueAt(I)Object) + menu list builders
            val sparseArrayDesc = "Landroid/util/SparseArray;"
            val sparseValueAt = "Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;"
            val sparseKeyAt = "Landroid/util/SparseArray;->keyAt(I)I"
            val sparseSize = "Landroid/util/SparseArray;->size()I"
            val singletonList = "Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;"
            val bloksModelTypes = hashSetOf<String>()
            classDefForEach { cd ->
                if (isClassDefFromZaxor(cd)) return@classDefForEach
                if (cd.instanceFields.any { it.type == sparseArrayDesc } &&
                    cd.methods.any { cm ->
                        !AccessFlags.STATIC.isSet(cm.accessFlags) &&
                            cm.returnType == "Ljava/util/List;" &&
                            cm.parameterTypes.map { it.toString() } == listOf("I") &&
                            cm.implementation?.instructions?.any {
                                it.opcode == Opcode.INVOKE_STATIC && (it as ReferenceInstruction).reference.toString() == singletonList
                            } == true
                    }
                ) {
                    bloksModelTypes += cd.type
                }
            }
            val bloksWalkers = mutableListOf<Method>()
            val listBuilders = mutableListOf<Method>()
            classDefForEach { cd ->
                if (isClassDefFromZaxor(cd)) return@classDefForEach
                val isBloksOrBookmark = cd.type in bloksModelTypes ||
                    cd.type.contains("bloks", ignoreCase = true) ||
                    cd.type.contains("bookmark", ignoreCase = true) ||
                    cd.type.contains("menu", ignoreCase = true)
                for (m in cd.methods) {
                    if (m.name == "<init>" || m.name == "<clinit>" || m.implementation == null) continue
                    if (m.returnType == "Ljava/util/List;" &&
                        (methodContainsString(m, "PRODUCTS_FROM_FACEBOOK") || methodContainsString(m, "upsell_bookmarks_key"))
                    ) {
                        listBuilders += m
                    }
                    if (!AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "Z" && m.parameterTypes.size == 1) {
                        val insns = m.implementation!!.instructions
                        var hasValueAt = false
                        var hasKeyAt = false
                        var hasSize = false
                        for (ins in insns) {
                            when ((ins as? ReferenceInstruction)?.reference?.toString()) {
                                sparseValueAt -> hasValueAt = true
                                sparseKeyAt -> hasKeyAt = true
                                sparseSize -> hasSize = true
                            }
                        }
                        if (hasValueAt && (isBloksOrBookmark || m.parameterTypes.any { it.toString() in bloksModelTypes } || (hasKeyAt && hasSize))) {
                            bloksWalkers += m
                        }
                    }
                }
            }
            var listHooked = 0
            for (m in listBuilders) {
                if (fbHookObjectReturns(
                        findMutableFbMethod(m),
                        "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->filterMenuItems(Ljava/util/List;)Ljava/util/List;",
                    ) > 0
                ) listHooked++
            }
            for (bw in bloksWalkers) {
                val mut = findMutableFbMethod(bw)
                val code = mut.instructions.toList()
                val reads = code.withIndex().filter { (_, ins) ->
                    (ins as? ReferenceInstruction)?.reference?.toString() == sparseValueAt
                }.map { it.index }
                for (idx in reads.asReversed()) {
                    val res = code.getOrNull(idx + 1) ?: continue
                    if (res.opcode != Opcode.MOVE_RESULT_OBJECT) continue
                    val reg = (res as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
                    mut.addInstructions(
                        idx + 2,
                        """
                            invoke-static/range { v$reg .. v$reg }, $WAVE_O_PLAYER_NAV_HOOKS_CLASS->filterMenuBloksAttribute(Ljava/lang/Object;)Ljava/lang/Object;
                            move-result-object v$reg
                        """.trimIndent(),
                    )
                    listHooked++
                }
            }
            if (listHooked == 0) {
                throw PatchException("Facebook Hide Menu Promotions: No Menu promotion anchors matched.")
            }
        }
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_MENU_PROMOTIONS)
    }
}

// ==================== 72. Aurora Hub & Quick Shortcuts in Menu ====================

@Suppress("unused")
val facebookMenuAuroraAndShortcutsPatch = patch(
    name = "Aurora Hub & quick shortcuts in Menu",
    description = "Injects an Aurora X0R Settings entry bar directly into Facebook's Bookmarks Menu screen.",
    default = true,
) {
    category(CATEGORY_CHATS_NAV)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        var hooked = 0
        val menuPages = listOf(
            "Lcom/facebook/bookmark/fragment/BloksBookmarksMenuTabFragment;",
            "Lcom/facebook/bookmark/fragment/BookmarksFragmentFactory;",
        )
        for (desc in menuPages) {
            val cd = classDefByOrNull(desc) ?: continue
            val mutCd = mutableClassDefBy(cd.type)
            for (m in mutCd.methods) {
                if (m.name == "onViewCreated" &&
                    m.returnType == "V" &&
                    !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.parameterTypes.map { it.toString() } == listOf("Landroid/view/View;", "Landroid/os/Bundle;") &&
                    m.implementation != null &&
                    m.fbLocalRegisterCount() >= 2
                ) {
                    val first = m.getInstruction(0)
                    m.addInstructionsWithLabels(
                        0,
                        """
                            move-object/from16 v0, p1
                            instance-of v1, v0, Landroid/view/ViewGroup;
                            if-eqz v1, :zaxor_menu_skip
                            check-cast v0, Landroid/view/ViewGroup;
                            invoke-static { v0 }, $WAVE_O_PLAYER_NAV_HOOKS_CLASS->onMenuContainerAttached(Landroid/view/ViewGroup;)V
                        """.trimIndent(),
                        ExternalLabel("zaxor_menu_skip", first),
                    )
                    hooked++
                }
            }
        }
        if (hooked == 0 && menuPages.all { classDefByOrNull(it) == null }) {
            throw PatchException("Facebook Menu Aurora Shortcuts: Neither BloksBookmarksMenuTabFragment nor BookmarksFragmentFactory found.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.MENU_AURORA_AND_SHORTCUTS)
    }
}

// ==================== 73. Open in Facebook from Share Menu ====================

private val openInFacebookManifestPatch = resourcePatch {
    execute {
        val uriHandler = "com.facebook.katana.IntentUriHandler"
        document("AndroidManifest.xml").use { doc ->
            val app = (doc.getElementsByTagName("application").item(0) as? Element)
                ?: throw PatchException("Facebook Open in Facebook: Missing <application> in AndroidManifest.xml.")
            val activities = doc.getElementsByTagName("activity")
            var hasUriHandler = false
            for (i in 0 until activities.length) {
                val el = activities.item(i) as? Element ?: continue
                val n = el.getAttribute("android:name")
                if (n == uriHandler) hasUriHandler = true
                if (n == OPEN_IN_APP_ACTIVITY_NAME) return@use
            }
            if (!hasUriHandler) {
                throw PatchException("Facebook Open in Facebook: AndroidManifest.xml lacks $uriHandler.")
            }
            val filter = doc.facebookEl(
                "intent-filter",
                children = listOf(
                    doc.facebookEl("action", "android:name" to "android.intent.action.SEND"),
                    doc.facebookEl("category", "android:name" to "android.intent.category.DEFAULT"),
                    doc.facebookEl("data", "android:mimeType" to "text/plain"),
                ),
            )
            val act = doc.facebookEl(
                "activity",
                "android:name" to OPEN_IN_APP_ACTIVITY_NAME,
                "android:exported" to "true",
                "android:label" to "Open in Facebook",
                "android:theme" to "@android:style/Theme.Translucent.NoTitleBar",
                "android:excludeFromRecents" to "true",
                "android:noHistory" to "true",
                children = listOf(filter),
            )
            app.appendChild(act)
        }
    }
}

@Suppress("unused")
val facebookOpenInFacebookSharePatch = patch(
    name = "Open in Facebook from share menu",
    description = "Adds 'Open in Facebook' to Android's share sheet to open shared facebook.com / fb.watch URLs straight into Facebook X0R.",
    default = true,
) {
    category(CATEGORY_CHATS_NAV)
    dependsOn(facebookSettingsMenuPatch, openInFacebookManifestPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        classDefByOrNull(OPEN_IN_APP_ACTIVITY_DESC)
            ?: throw PatchException("Facebook Open in Facebook: Extension missing $OPEN_IN_APP_ACTIVITY_DESC.")
        markFacebookFeatureApplied(FacebookFeatureId.OPEN_IN_FACEBOOK_SHARE)
    }
}

// ==================== 74. Share Sheet Items Customizer ====================

@Suppress("unused")
val facebookShareSheetCustomizerPatch = patch(
    name = "Share sheet items customizer",
    description = "Filters unwanted share targets (such as Threads) from Facebook's in-app Share sheet.",
    default = false,
) {
    category(CATEGORY_CHATS_NAV)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookShareSheetHooked()
        markFacebookFeatureApplied(FacebookFeatureId.SHARE_SHEET_CUSTOMIZER)
    }
}
