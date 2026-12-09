// patches/src/main/kotlin/app/zaxor/patches/reddit/ui/RedditUiAndNavigationPatches.kt
// Kotlin / Morphe Patcher 2.7 / 13 Interface & Navigation patches for Reddit X0R
// Portions derived from jkennethcarino/adobo & bin0culars/bin0culars-patches (GPL-3.0).

package app.zaxor.patches.reddit.ui

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.reddit.settings.redditSettingsMenuPatch
import app.zaxor.patches.reddit.shared.RedditConstants.CATEGORY_UI
import app.zaxor.patches.reddit.shared.RedditConstants.COMPATIBILITY_REDDIT
import app.zaxor.patches.reddit.shared.RedditConstants.HOOKS_CLASS
import app.zaxor.patches.reddit.shared.RedditFeatureId
import app.zaxor.patches.reddit.shared.RedditLinkToStringFingerprint
import app.zaxor.patches.reddit.shared.findFirstUnitFieldInMethod
import app.zaxor.patches.reddit.shared.hookRedditEarlyReturnBool
import app.zaxor.patches.reddit.shared.hookRedditEarlyReturnNull
import app.zaxor.patches.reddit.shared.hookRedditEarlyReturnVoid
import app.zaxor.patches.reddit.shared.hookRedditReturnFilterBool
import app.zaxor.patches.reddit.shared.hookRedditReturnFilterInt
import app.zaxor.patches.reddit.shared.hookRedditReturnFilterObj
import app.zaxor.patches.reddit.shared.markRedditFeatureApplied
import app.zaxor.patches.reddit.shared.overrideRedditFieldLive
import app.zaxor.patches.reddit.shared.redditLocalRegisterCount
import app.zaxor.patches.reddit.shared.redditTypeRef
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

// 1. Hide Awards & Gold UI
@Suppress("unused")
val redditHideAwardsPatch = patch(
    name = "Hide awards",
    description = "Live-toggleable hiding of Reddit awards and Gold entry points on posts and comments (GPL-3.0 credit: jkennethcarino/adobo).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(CATEGORY_UI)
    dependsOn(redditSettingsMenuPatch)

    execute {
        markRedditFeatureApplied(RedditFeatureId.HIDE_AWARDS)
        var hooked = 0
        setOf(
            "PostActionScoreBarElement(linkId=" to ", showAwardEntryPoint=",
            "PostContentFragment(__typename=" to ", isGildable=",
        ).forEach { (cls, fld) ->
            val fp = Fingerprint(
                returnType = "Ljava/lang/String;",
                parameters = emptyList(),
                filters = listOf(string(cls), string(fld), opcode(Opcode.INVOKE_VIRTUAL, MatchAfterImmediately()), opcode(Opcode.IGET_BOOLEAN)),
            )
            if (fp.overrideRedditFieldLive("filterHideAwardsBool", true)) hooked++
        }
        Fingerprint(name = "isGildable", returnType = "Z", parameters = emptyList()).matchAllOrNull()?.forEach { match ->
            if (match.method.instructionsOrNull != null && hookRedditEarlyReturnBool(match.method, "isHideAwardsActive", false)) hooked++
        }
        if (hooked == 0) throw PatchException("Reddit: Could not locate award/gildable targets.")
    }
}

// 2. Hide Crosspost Button
@Suppress("unused")
val redditHideCrosspostPatch = patch(
    name = "Hide crosspost",
    description = "Live-toggleable hiding of the Crosspost/Repost button on Reddit posts (GPL-3.0 credit: jkennethcarino/adobo).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(CATEGORY_UI)
    dependsOn(redditSettingsMenuPatch)

    execute {
        markRedditFeatureApplied(RedditFeatureId.HIDE_CROSSPOST)
        var hooked = 0
        setOf(
            "PostActionScoreBarElement(linkId=" to ", isCrosspostable=",
            "PostContentFragment(__typename=" to ", isCrosspostable=",
        ).forEach { (cls, fld) ->
            val fp = Fingerprint(
                returnType = "Ljava/lang/String;",
                parameters = emptyList(),
                filters = listOf(
                    string(cls),
                    string(fld),
                    anyInstruction(opcode(Opcode.INVOKE_VIRTUAL), opcode(Opcode.IGET_OBJECT), location = MatchAfterImmediately()),
                    opcode(Opcode.IGET_BOOLEAN),
                ),
            )
            if (fp.overrideRedditFieldLive("filterHideCrosspostBool", true)) hooked++
        }
        Fingerprint(
            classFingerprint = RedditLinkToStringFingerprint,
            name = "shouldAllowCrossposts",
            returnType = "Z",
        ).methodOrNull?.let { if (hookRedditEarlyReturnBool(it, "isHideCrosspostActive", false)) hooked++ }

        if (hooked == 0) throw PatchException("Reddit: Could not locate crosspost button targets.")
    }
}

// 3. Hide Upvote Scores
@Suppress("unused")
val redditHideScoresPatch = patch(
    name = "Hide upvote scores",
    description = "Live-toggleable hiding of upvote scores on posts and comments (GPL-3.0 credit: jkennethcarino/adobo).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(CATEGORY_UI)
    dependsOn(redditSettingsMenuPatch)

    execute {
        markRedditFeatureApplied(RedditFeatureId.HIDE_SCORES)
        var hooked = 0
        Fingerprint(classFingerprint = RedditLinkToStringFingerprint, name = "getScore", returnType = "I", parameters = emptyList())
            .methodOrNull?.let { if (hookRedditReturnFilterInt(it, "isHideScoresActive", "filterHideScoresInt", 0)) hooked++ }
        Fingerprint(classFingerprint = RedditLinkToStringFingerprint, name = "getHideScore", returnType = "Z", parameters = emptyList())
            .methodOrNull?.let { if (hookRedditReturnFilterBool(it, "isHideScoresActive", "filterHideScoresBool", true)) hooked++ }

        listOf(
            Fingerprint(
                returnType = "Ljava/lang/String;",
                parameters = emptyList(),
                filters = listOf(
                    string(", isScoreHidden="),
                    string("ActionCellFragment(id="),
                    opcode(Opcode.IGET_OBJECT, MatchAfterImmediately()),
                    opcode(Opcode.IGET_BOOLEAN, MatchAfterImmediately()),
                ),
            ),
            Fingerprint(
                returnType = "Ljava/lang/String;",
                parameters = emptyList(),
                filters = listOf(
                    string("PostPreviewVoteInfoFragment(score="),
                    string(", isScoreHidden="),
                    opcode(Opcode.INVOKE_VIRTUAL, MatchAfterImmediately()),
                    opcode(Opcode.IGET_BOOLEAN, MatchAfterImmediately()),
                ),
            ),
            Fingerprint(
                returnType = "Ljava/lang/String;",
                parameters = emptyList(),
                filters = listOf(
                    string("MetricCellFragment(id="),
                    string(", isScoreHidden="),
                    opcode(Opcode.IGET),
                    opcode(Opcode.IGET_BOOLEAN, MatchAfterImmediately()),
                ),
            ),
        ).forEach { fp ->
            if (fp.overrideRedditFieldLive("filterHideScoresBool", true)) hooked++
        }

        setOf("PostContentFragment(__typename=", "SearchPostContentFragment(__typename=").forEach { prefix ->
            val fp = Fingerprint(
                returnType = "Ljava/lang/String;",
                parameters = emptyList(),
                filters = listOf(
                    string(prefix),
                    string(", score="),
                    opcode(Opcode.INVOKE_VIRTUAL, MatchAfterImmediately()),
                    opcode(Opcode.IGET_OBJECT, MatchAfterImmediately()),
                ),
            )
            if (fp.overrideRedditFieldLive("filterHideScoresObj", false)) hooked++
        }

        setOf("getScoreHidden", "isScoreHidden").forEach { name ->
            Fingerprint(interfaces = listOf("/AnalyticableComment;"), name = name).matchAllOrNull()?.forEach { match ->
                if (match.method.instructionsOrNull != null && hookRedditReturnFilterBool(match.method, "isHideScoresActive", "filterHideScoresBool", true)) hooked++
            }
        }
        if (hooked == 0) throw PatchException("Reddit: Could not locate score targets.")
    }
}

// 4. Hide Share Count
@Suppress("unused")
val redditHideShareCountPatch = patch(
    name = "Hide share count",
    description = "Live-toggleable hiding of numeric share counters on posts (GPL-3.0 credit: jkennethcarino/adobo).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(CATEGORY_UI)
    dependsOn(redditSettingsMenuPatch)

    execute {
        markRedditFeatureApplied(RedditFeatureId.HIDE_SHARE_COUNT)
        var hooked = 0
        setOf("ActionCellFragment(id=", "PostActionScoreBarElement(linkId=").forEach { marker ->
            val fp = Fingerprint(
                returnType = "Ljava/lang/String;",
                parameters = emptyList(),
                filters = listOf(string(marker), string(", shareCount="), fieldAccess(type = "Ljava/lang/Integer;")),
            )
            if (fp.overrideRedditFieldLive("filterHideShareCountObj", false)) hooked++
        }
        Fingerprint(classFingerprint = RedditLinkToStringFingerprint, name = "getShareCount", returnType = "Ljava/lang/Long;", parameters = emptyList())
            .methodOrNull?.let { if (hookRedditEarlyReturnNull(it, "isHideShareCountActive")) hooked++ }
        if (hooked == 0) throw PatchException("Reddit: Could not locate share-count targets.")
    }
}

// 5. Hide User Community Badges
@Suppress("unused")
val redditHideCommunityBadgesPatch = patch(
    name = "Hide user community badges",
    description = "Live-toggleable hiding of user achievement badges on comments (GPL-3.0 credit: jkennethcarino/adobo).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(CATEGORY_UI)
    dependsOn(redditSettingsMenuPatch)

    execute {
        markRedditFeatureApplied(RedditFeatureId.HIDE_COMMUNITY_BADGES)
        val commentToStr = Fingerprint(
            returnType = "Ljava/lang/String;",
            parameters = emptyList(),
            filters = listOf(string("Comment(id="), string(", authorAchievementsBadge=")),
        )
        val m = Fingerprint(
            classFingerprint = commentToStr,
            name = "getAuthorAchievementsBadge",
            returnType = "L",
            parameters = emptyList(),
        ).methodOrNull ?: throw PatchException("Reddit: Comment.getAuthorAchievementsBadge not found.")
        if (!hookRedditReturnFilterObj(m, "isHideCommunityBadgesActive", "filterHideCommunityBadgesObj")) {
            throw PatchException("Reddit: getAuthorAchievementsBadge could not be hooked.")
        }
    }
}

// 6. Hide User Flairs
@Suppress("unused")
val redditHideUserFlairsPatch = patch(
    name = "Hide user flairs",
    description = "Live-toggleable hiding of user flairs next to usernames in comments (GPL-3.0 credit: jkennethcarino/adobo).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(CATEGORY_UI)
    dependsOn(redditSettingsMenuPatch)

    execute {
        markRedditFeatureApplied(RedditFeatureId.HIDE_USER_FLAIRS)
        var hooked = 0
        val flairFields = setOf(", authorFlairText=", ", authorFlairRichText=")
        flairFields.forEach { fld ->
            val pmFp = Fingerprint(
                returnType = "Ljava/lang/String;",
                parameters = emptyList(),
                filters = listOf(
                    string("CommentPresentationModel(id="),
                    string(fld),
                    anyInstruction(opcode(Opcode.INVOKE_VIRTUAL), opcode(Opcode.IGET_OBJECT), location = MatchAfterImmediately()),
                    opcode(Opcode.IGET_OBJECT, MatchAfterImmediately()),
                ),
            )
            if (pmFp.overrideRedditFieldLive("filterHideUserFlairsObj", false)) hooked++

            val cmFp = Fingerprint(
                returnType = "Ljava/lang/String;",
                parameters = emptyList(),
                filters = listOf(
                    string("Comment(commentId="),
                    string(fld),
                    anyInstruction(opcode(Opcode.INVOKE_VIRTUAL), opcode(Opcode.CONST_STRING), location = MatchAfterImmediately()),
                    opcode(Opcode.IGET_OBJECT, MatchAfterImmediately()),
                ),
            )
            if (cmFp.overrideRedditFieldLive("filterHideUserFlairsObj", false)) hooked++
        }
        setOf("getAuthorFlairText" to "Ljava/lang/String;", "getAuthorFlairRichText" to "Ljava/util/List;").forEach { (name, ret) ->
            Fingerprint(name = name, returnType = ret, parameters = emptyList()).matchAllOrNull()?.forEach { match ->
                if (match.method.instructionsOrNull != null && hookRedditReturnFilterObj(match.method, "isHideUserFlairsActive", "filterHideUserFlairsObj")) hooked++
            }
        }
        if (hooked == 0) throw PatchException("Reddit: Could not locate user flair getters.")
    }
}

// 7. Hide Community Highlights
@Suppress("unused")
val redditHideCommunityHighlightsPatch = patch(
    name = "Hide community highlights",
    description = "Live-toggleable hiding of the pinned Community Highlights carousel in subreddits (GPL-3.0 credit: jkennethcarino/adobo).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(CATEGORY_UI)
    dependsOn(redditSettingsMenuPatch)

    execute {
        markRedditFeatureApplied(RedditFeatureId.HIDE_COMMUNITY_HIGHLIGHTS)
        var hooked = 0
        val infoFp = Fingerprint(
            returnType = "Ljava/lang/String;",
            parameters = emptyList(),
            filters = listOf(string("SubredditInfoById(__typename="), string(", highlightedPostsModeratorsInfoFragment="), fieldAccess(type = "L")),
        )
        if (infoFp.overrideRedditFieldLive("filterHideCommunityHighlightsObj", false)) hooked++

        val invokeFp = Fingerprint(
            name = "invoke",
            filters = listOf(string("collapse_expand_highlight"), string("content caret")),
        )
        val loadedFp = Fingerprint(
            returnType = "Ljava/lang/String;",
            parameters = emptyList(),
            filters = listOf(string("Loaded(highlightedItems=")),
        )
        val invM = invokeFp.methodOrNull
        val loadedIf = loadedFp.matchOrNull()?.classDef?.interfaces?.firstOrNull()?.toString()
        if (invM != null && loadedIf != null && invM.redditLocalRegisterCount() >= 2) {
            val idx = invM.instructions.indexOfFirst { it.opcode == Opcode.CHECK_CAST && it.redditTypeRef()?.type == loadedIf }
            if (idx >= 0) {
                val unit = findFirstUnitFieldInMethod(invM)
                val orig = invM.getInstruction(idx)
                invM.addInstructionsWithLabels(
                    idx,
                    """
                        invoke-static {}, $HOOKS_CLASS->isHideCommunityHighlightsActive()Z
                        move-result v1
                        if-eqz v1, :zaxor_hl_keep
                        sget-object v1, $unit
                        return-object v1
                    """.trimIndent(),
                    ExternalLabel("zaxor_hl_keep", orig),
                )
                hooked++
            }
        }
        if (hooked == 0) throw PatchException("Reddit: Could not locate community highlights targets.")
    }
}

// 8. Hide Community Menu Badge
@Suppress("unused")
val redditHideCommunityMenuBadgePatch = patch(
    name = "Hide community menu badge",
    description = "Live-toggleable hiding of the red unread badge on the community drawer menu button (GPL-3.0 credit: jkennethcarino/adobo).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(CATEGORY_UI)
    dependsOn(redditSettingsMenuPatch)

    execute {
        markRedditFeatureApplied(RedditFeatureId.HIDE_COMMUNITY_MENU_BADGE)
        val fp = Fingerprint(
            filters = listOf(
                opcode(Opcode.IF_EQZ),
                fieldAccess(definingClass = "/BadgeSentiment;", name = "Brand", location = MatchAfterImmediately()),
                string("community_menu_badge", MatchAfterImmediately()),
            ),
        )
        val match = fp.matchOrNull() ?: throw PatchException("Reddit: community_menu_badge check not found.")
        val ifIdx = match.instructionMatches.first().index
        val reg = (match.method.getInstruction(ifIdx) as OneRegisterInstruction).registerA
        if (reg < 16) {
            match.method.addInstructions(
                ifIdx,
                """
                    invoke-static { v$reg }, $HOOKS_CLASS->filterCommunityMenuBadgeBool(Z)Z
                    move-result v$reg
                """.trimIndent(),
            )
        } else {
            match.method.addInstruction(ifIdx, "const/16 v$reg, 0x0")
        }
    }
}

// 9. Hide Reddit Answers Preview & Ask Button
@Suppress("unused")
val redditHideAnswersAndAskPatch = patch(
    name = "Hide Reddit Answers & Ask button",
    description = "Live-toggleable removal of the Reddit Answers AI preview and trailing Ask search bar button (GPL-3.0 credit: jkennethcarino/adobo).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(CATEGORY_UI)
    dependsOn(redditSettingsMenuPatch)

    execute {
        markRedditFeatureApplied(RedditFeatureId.HIDE_ANSWERS_AND_ASK)
        var hooked = 0

        Fingerprint(
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
            returnType = "V",
            filters = listOf(string("trailing_ask_button"), string("search_ask_icon"), string("search_ask_label")),
        ).methodOrNull?.let { if (hookRedditEarlyReturnVoid(it, "isHideAnswersAndAskActive")) hooked++ }

        Fingerprint(
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
            returnType = "V",
            filters = listOf(string("search-ask-button-border")),
        ).methodOrNull?.let { if (hookRedditEarlyReturnVoid(it, "isHideAnswersAndAskActive")) hooked++ }

        listOf(
            "SearchAnswersPreviewStreamingSection(viewState=" to -0x5ccf1694,
            "SearchAnswersPreviewSection(viewState=" to -0xce97450,
        ).forEach { (marker, lit) ->
            val clsFp = Fingerprint(returnType = "Ljava/lang/String;", parameters = emptyList(), filters = listOf(string(marker)))
            Fingerprint(classFingerprint = clsFp, returnType = "V", filters = listOf(literal(lit)))
                .methodOrNull?.let { if (hookRedditEarlyReturnVoid(it, "isHideAnswersAndAskActive")) hooked++ }
        }

        if (hooked == 0) throw PatchException("Reddit: Could not locate Reddit Answers / Ask button targets.")
    }
}

// 10. Disable Bottom Navigation Bar Auto-Hide
@Suppress("unused")
val redditDisableBottomNavAutoHidePatch = patch(
    name = "Disable bottom navigation bar auto-hide",
    description = "Live-toggleable pin keeping the bottom navigation bar visible while scrolling feeds (GPL-3.0 credit: jkennethcarino/adobo, bin0culars/bin0culars-patches).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(CATEGORY_UI)
    dependsOn(redditSettingsMenuPatch)

    execute {
        markRedditFeatureApplied(RedditFeatureId.DISABLE_BOTTOM_NAV_AUTOHIDE)
        val m = Fingerprint(
            definingClass = "/BottomNavScreen;",
            returnType = "V",
            parameters = listOf("F"),
            filters = listOf(
                fieldAccess(definingClass = "/BottomNavScreen;"),
                newInstance("/BottomNavScreen\$onNavBarStateChange"),
            ),
        ).methodOrNull ?: throw PatchException("Reddit: BottomNavScreen.onNavBarStateChange not found.")
        if (!hookRedditEarlyReturnVoid(m, "isDisableBottomNavAutoHideActive")) {
            throw PatchException("Reddit: BottomNavScreen.onNavBarStateChange lacks local register.")
        }
    }
}

// 11. Disable Home Feed Swipe
@Suppress("unused")
val redditDisableHomeSwipePatch = patch(
    name = "Disable home feed swipe",
    description = "Disables the horizontal page swipe gesture between Home and Popular feeds (GPL-3.0 credit: jkennethcarino/adobo).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(CATEGORY_UI)
    dependsOn(redditSettingsMenuPatch)

    execute {
        markRedditFeatureApplied(RedditFeatureId.DISABLE_HOME_SWIPE)
        val fp = Fingerprint(
            definingClass = "Lcom/reddit/ui/compose/pager/",
            filters = listOf(
                opcode(Opcode.OR_INT_2ADDR),
                literal(0x6000, opcodes = listOf(Opcode.AND_INT_LIT16), location = MatchAfterImmediately()),
                opcode(Opcode.MOVE_FROM16, MatchAfterWithin(1)),
            ),
        )
        val match = fp.matchOrNull() ?: throw PatchException("Reddit: ComposePagerScroll target not found.")
        val idx = match.instructionMatches.last().index
        val reg = (match.method.getInstruction(idx) as TwoRegisterInstruction).registerB
        match.method.addInstruction(0, "const/16 v$reg, 0x0")
    }
}

// 12. Disable Post Detail Swipe
@Suppress("unused")
val redditDisablePostDetailSwipePatch = patch(
    name = "Disable post detail swipe",
    description = "Disables horizontal swiping between adjacent posts on the post detail screen (GPL-3.0 credit: jkennethcarino/adobo).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(CATEGORY_UI)
    dependsOn(redditSettingsMenuPatch)

    execute {
        markRedditFeatureApplied(RedditFeatureId.DISABLE_POST_SWIPE)
        val pagerCls = Fingerprint(
            name = "canScrollHorizontally",
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            returnType = "Z",
            parameters = listOf("I"),
            filters = listOf(methodCall(definingClass = "Landroid/view/View;", name = "isEnabled")),
        ).methodOrNull?.definingClass ?: throw PatchException("Reddit: Post detail ScreenPager class not found.")

        val setAdapterFp = Fingerprint(
            name = "invoke",
            filters = listOf(
                methodCall(definingClass = "Landroid/view/ViewGroup;", name = "removeView"),
                methodCall(definingClass = "Landroid/view/View;", name = "findViewById"),
                methodCall(definingClass = pagerCls, name = "setAdapter"),
            ),
        )
        val match = setAdapterFp.matchOrNull() ?: throw PatchException("Reddit: ScreenPager setAdapter call site not found.")
        val idx = match.instructionMatches.last().index
        val insn = match.method.getInstruction(idx) as FiveRegisterInstruction
        val pagerReg = insn.registerC
        val valReg = insn.registerD
        match.method.addInstructions(
            idx + 1,
            """
                const/4 v$valReg, 0x0
                invoke-virtual { v$pagerReg, v$valReg }, $pagerCls->setEnabled(Z)V
                const/4 v$valReg, 0x1
                invoke-virtual { v$pagerReg, v$valReg }, $pagerCls->setNestedScrollingEnabled(Z)V
            """.trimIndent(),
        )
    }
}

// 13. Make System Navigation Bar Transparent
@Suppress("unused")
val redditTransparentNavBarPatch = patch(
    name = "Make system navigation bar transparent",
    description = "Makes the Android system navigation bar fully transparent edge-to-edge (GPL-3.0 credit: jkennethcarino/adobo).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(CATEGORY_UI)
    dependsOn(redditSettingsMenuPatch)

    execute {
        markRedditFeatureApplied(RedditFeatureId.TRANSPARENT_NAV_BAR)
        val fp = Fingerprint(
            filters = listOf(
                methodCall(definingClass = "Landroid/view/Window;", name = "setNavigationBarColor"),
                methodCall(definingClass = "Landroid/view/Window;", name = "setStatusBarContrastEnforced", location = MatchAfterImmediately()),
                methodCall(definingClass = "Landroid/view/Window;", name = "setNavigationBarContrastEnforced"),
            ),
        )
        val match = fp.matchOrNull() ?: throw PatchException("Reddit: EdgeToEdge setup target not found.")
        val m = match.method
        val contrastIdx = match.instructionMatches.last().index
        val contrastReg = (m.getInstruction(contrastIdx) as FiveRegisterInstruction).registerD
        val colorIdx = match.instructionMatches.first().index
        val colorReg = (m.getInstruction(colorIdx) as FiveRegisterInstruction).registerD
        m.addInstruction(contrastIdx, "const/4 v$contrastReg, 0x0")
        m.addInstruction(colorIdx, "const/4 v$colorReg, 0x0")
    }
}
