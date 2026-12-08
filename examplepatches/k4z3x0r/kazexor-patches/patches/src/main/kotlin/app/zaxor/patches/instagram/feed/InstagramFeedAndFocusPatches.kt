// patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramFeedAndFocusPatches.kt
// Kotlin / Morphe Patcher 2.7 / 12 Feed, Home & Distraction-Free patches for Instagram X0R

package app.zaxor.patches.instagram.feed

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.instagram.settings.instagramSettingsMenuPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.APPEARANCE_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_FEED
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_PREFIX
import app.zaxor.patches.instagram.shared.InstagramConstants.INTERACTION_GUARDS_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.MEDIA_CLASS_IG
import app.zaxor.patches.instagram.shared.InstagramConstants.NETWORK_FEED_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.USER_SESSION
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureFeedItemJsonFilterHook
import app.zaxor.patches.instagram.shared.ensurePandoBooleanHook
import app.zaxor.patches.instagram.shared.ensureStoriesTrayCacheAndParserHook
import app.zaxor.patches.instagram.shared.ensureTigonNetworkBlockedHook
import app.zaxor.patches.instagram.shared.igAddInstructionsAtControlFlowLabel
import app.zaxor.patches.instagram.shared.igArgRegs
import app.zaxor.patches.instagram.shared.igBranchTarget
import app.zaxor.patches.instagram.shared.igBranchesToEntry
import app.zaxor.patches.instagram.shared.igFieldRef
import app.zaxor.patches.instagram.shared.igFindFreeLocalsAt
import app.zaxor.patches.instagram.shared.igIndexInTryBlock
import app.zaxor.patches.instagram.shared.igJumpTargets
import app.zaxor.patches.instagram.shared.igLoadsString
import app.zaxor.patches.instagram.shared.igLocalCount
import app.zaxor.patches.instagram.shared.igMakeClassPublic
import app.zaxor.patches.instagram.shared.igMakeFieldPublic
import app.zaxor.patches.instagram.shared.igMakeMethodPublic
import app.zaxor.patches.instagram.shared.igMethodRef
import app.zaxor.patches.instagram.shared.igParamVReg
import app.zaxor.patches.instagram.shared.igReturnFalseIf
import app.zaxor.patches.instagram.shared.igReturnVoidIf
import app.zaxor.patches.instagram.shared.igRewriteStaticStub
import app.zaxor.patches.instagram.shared.igSkipProfileHeaderItemType
import app.zaxor.patches.instagram.shared.igStringLoadedAt
import app.zaxor.patches.instagram.shared.igStringRef
import app.zaxor.patches.instagram.shared.igWrittenRegs
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import app.zaxor.patches.threads.util.ControlFlow
import app.zaxor.patches.threads.util.RegisterLiveness
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

// ── 41. Following-Only Chronological Home Feed ───────────────────────────────

@Suppress("unused")
val limitFeedToFollowingPatch = bytecodePatch(
    name = "Following-only Home feed",
    description = "Rewrites Home timeline pagination headers dynamically so your feed displays only followed accounts. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        var hooked = false

        val headerFinder = Fingerprint(strings = listOf("pagination_source", "FEED_REQUEST_SENT")).methodOrNull
        if (headerFinder != null) {
            val mapFields = headerFinder.instructions.mapNotNull { it.igFieldRef() }
                .filter { it.type == "Ljava/util/Map;" }
            val candidateTypes = mapFields.map { it.definingClass }.toSet()
            var targetCls: com.android.tools.smali.dexlib2.iface.ClassDef? = null
            classDefForEach { cls ->
                if (targetCls != null) return@classDefForEach
                val hasMarkers = cls.methods.any { m ->
                    val strs = m.implementation?.instructions?.mapNotNull { it.igStringRef() }.orEmpty()
                    "Request{mReason=" in strs && ", mInstanceNumber=" in strs
                }
                if (hasMarkers && cls.type in candidateTypes) {
                    targetCls = cls
                }
            }
            targetCls?.let { reqCls ->
                val headerFieldName = mapFields.firstOrNull { it.definingClass == reqCls.type }?.name
                val mutReq = mutableClassDefBy(reqCls)
                val initMethod = mutReq.methods.firstOrNull { m ->
                    m.name == "<init>" && m.implementation?.instructions?.any {
                        it.opcode == Opcode.IPUT_OBJECT && it.igFieldRef()?.name == headerFieldName
                    } == true
                }
                if (headerFieldName != null && initMethod != null) {
                    val store = initMethod.instructions.firstOrNull {
                        it.opcode == Opcode.IPUT_OBJECT && it.igFieldRef()?.name == headerFieldName
                    }
                    if (store != null) {
                        val reg = (store as TwoRegisterInstruction).registerA
                        initMethod.addInstructions(
                            store.location.index,
                            "invoke-static/range { v$reg .. v$reg }, $NETWORK_FEED_CLASS->setFollowingHeader(Ljava/util/Map;)V",
                        )
                        hooked = true
                    }
                }
            }
        }
        if (!hooked) {
            throw PatchException("Instagram limitFeedToFollowingPatch: pagination header map store not found")
        }
        markInstagramFeatureApplied(InstagramFeatureId.LIMIT_FEED_TO_FOLLOWING)
    }
}

// ── 42. Hide Home Feed Completely ────────────────────────────────────────────

@Suppress("unused")
val hideHomeFeedPatch = bytecodePatch(
    name = "Hide Home feed completely",
    description = "Blocks Home timeline loading at the network layer for distraction-free use. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_HOME_FEED)
        ensureTigonNetworkBlockedHook()
        ensureFeedItemJsonFilterHook()

        // Clean parse-level Home feed drop inside HomeFeedResponse parser (avoids network error toasts)
        val feedItemParser = Fingerprint(
            returnType = "Ljava/lang/Object;",
            strings = listOf("media_or_ad", "clips_netego"),
            custom = { m, _ -> m.parameterTypes.size == 1 },
        ).methodOrNull
        val itemType = feedItemParser?.instructions?.firstNotNullOfOrNull { ins ->
            if (ins.opcode == Opcode.NEW_INSTANCE) {
                val t = ((ins as? ReferenceInstruction)?.reference as? TypeReference)?.type
                if (t != null && classDefByOrNull(t)?.fields?.any { it.type == "Lcom/instagram/api/schemas/ClipsNetego;" } == true) t else null
            } else null
        }
        val homeParser = Fingerprint(
            returnType = "Ljava/lang/Object;",
            strings = listOf("pull_to_refresh_window_ms", "feed_items"),
            custom = { m, _ -> m.parameterTypes.size == 1 },
        ).methodOrNull
        if (itemType != null && homeParser != null) {
            val code = homeParser.instructions.toList()
            val sites = code.indices.filter { i ->
                (code[i].opcode == Opcode.INVOKE_STATIC && code[i].igMethodRef()?.returnType == itemType &&
                    code.getOrNull(i + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT) ||
                    (code[i].opcode == Opcode.CHECK_CAST &&
                        ((code[i] as? ReferenceInstruction)?.reference as? TypeReference)?.type == itemType &&
                        i > 0 && code[i - 1].opcode == Opcode.MOVE_RESULT_OBJECT)
            }
            for (i in sites.reversed()) {
                val insertAt = if (code[i].opcode == Opcode.CHECK_CAST) i + 1 else i + 2
                val reg = if (code[i].opcode == Opcode.CHECK_CAST) {
                    (code[i] as OneRegisterInstruction).registerA
                } else {
                    (code[i + 1] as OneRegisterInstruction).registerA
                }
                homeParser.addInstructions(
                    insertAt,
                    """
                        invoke-static/range { v$reg .. v$reg }, $NETWORK_FEED_CLASS->filterHomeFeedItem(Ljava/lang/Object;)Ljava/lang/Object;
                        move-result-object v$reg
                        check-cast v$reg, $itemType
                    """.trimIndent(),
                )
            }
        }
    }
}

// ── 43. Hide Reels Inside Home Feed ──────────────────────────────────────────

@Suppress("unused")
val hideReelsInFeedPatch = bytecodePatch(
    name = "Hide Reels cards inside Home feed",
    description = "Filters inline Reels suggestion shelves out of Home while leaving the Reels tab intact. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_REELS_IN_FEED)
        ensureFeedItemJsonFilterHook()
    }
}

// ── 44. Hide Explore Recommendation Grid ─────────────────────────────────────

@Suppress("unused")
val hideExploreGridPatch = bytecodePatch(
    name = "Hide Explore recommendation grid",
    description = "Blocks the algorithmic Explore grid while keeping Search fully functional. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_EXPLORE_GRID)
        ensureTigonNetworkBlockedHook()

        // Clean parse-level Explore grid clearing (empties sections & clears pagination flags so Explore doesn't spin!)
        var exploreMethod: com.android.tools.smali.dexlib2.iface.Method? = null
        classDefForEach { cls ->
            if (exploreMethod != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.igLoadsString("sectional_items") && m.igLoadsString("session_paging_token")) {
                    exploreMethod = m
                    break
                }
            }
        }
        val expM = exploreMethod
        if (expM != null) {
            val expCode = expM.implementation?.instructions?.toList().orEmpty()
            val secIdx = expCode.indices.firstOrNull { igStringLoadedAt(expCode, it) == "sectional_items" } ?: -1
            val moreIdx = expCode.indices.firstOrNull { igStringLoadedAt(expCode, it) == "more_available" } ?: -1
            val autoIdx = expCode.indices.firstOrNull { igStringLoadedAt(expCode, it) == "auto_load_more_enabled" } ?: -1

            // IG 453-457 parses sectional_items in a static field reader and writes its List field at the loop-exit branch target
            // (455-457 also allocate ArrayList via a static ()Ljava/util/ArrayList; helper instead of new-instance).
            var secField: FieldReference? = null
            if (secIdx >= 0) {
                val nextKey = expCode.indices.firstOrNull { it > secIdx && igStringLoadedAt(expCode, it) != null } ?: expCode.size
                val listAt = (secIdx until nextKey).firstOrNull { j ->
                    val made = expCode[j].opcode == Opcode.NEW_INSTANCE &&
                        ((expCode[j] as? ReferenceInstruction)?.reference as? TypeReference)?.type == "Ljava/util/ArrayList;"
                    val helper = expCode.getOrNull(j - 1)?.takeIf { it.opcode == Opcode.INVOKE_STATIC }?.igMethodRef()
                    made || (expCode[j].opcode == Opcode.MOVE_RESULT_OBJECT && helper != null &&
                        helper.parameterTypes.isEmpty() && helper.returnType == "Ljava/util/ArrayList;")
                }
                if (listAt != null) {
                    val listReg = (expCode[listAt] as OneRegisterInstruction).registerA
                    val branchWrites = (secIdx until nextKey).mapNotNull { b ->
                        if (expCode[b] !is OffsetInstruction) return@mapNotNull null
                        val tgt = expCode.igBranchTarget(b)
                        val w = expCode.getOrNull(tgt) ?: return@mapNotNull null
                        val f = w.igFieldRef() ?: return@mapNotNull null
                        if (w.opcode == Opcode.IPUT_OBJECT && f.type == "Ljava/util/List;" &&
                            (w as TwoRegisterInstruction).registerA == listReg
                        ) f else null
                    }.distinctBy { it.toString() }
                    secField = branchWrites.singleOrNull()
                }
                if (secField == null) {
                    secField = (secIdx + 1 until expCode.size).firstNotNullOfOrNull { j ->
                        expCode[j].takeIf { it.opcode == Opcode.IPUT_OBJECT }?.igFieldRef()?.takeIf { it.type == "Ljava/util/List;" }
                    }
                }
            }
            val moreField = if (moreIdx >= 0) (moreIdx + 1 until expCode.size).firstNotNullOfOrNull { j ->
                expCode[j].takeIf { it.opcode == Opcode.IPUT_BOOLEAN }?.igFieldRef()
            } else null
            val autoField = if (autoIdx >= 0) (autoIdx + 1 until expCode.size).firstNotNullOfOrNull { j ->
                expCode[j].takeIf { it.opcode == Opcode.IPUT_BOOLEAN }?.igFieldRef()
            } else null

            val mutCls = mutableClassDefBy(expM.definingClass)
            val parser = mutCls.methods.firstOrNull {
                it.name == "unsafeParseFromJson" && it.implementation != null && it.returnType.startsWith("L")
            } ?: mutCls.methods.firstOrNull { it.name == expM.name && it.parameterTypes == expM.parameterTypes }
            if (secField != null && parser != null && parser.igLocalCount() >= 2) {
                val pCode = parser.instructions.toList()
                val pageType = secField.definingClass
                val madeIdx = pCode.indices.singleOrNull { j ->
                    pCode[j].opcode == Opcode.NEW_INSTANCE &&
                        ((pCode[j] as? ReferenceInstruction)?.reference as? TypeReference)?.type == pageType
                }
                val retIdx = if (madeIdx != null) {
                    val pageReg = (pCode[madeIdx] as OneRegisterInstruction).registerA
                    pCode.indices.singleOrNull { j ->
                        pCode[j].opcode == Opcode.RETURN_OBJECT && (pCode[j] as OneRegisterInstruction).registerA == pageReg
                    }
                } else {
                    pCode.indices.singleOrNull { pCode[it].opcode == Opcode.RETURN_OBJECT }
                }
                if (retIdx != null && !parser.igIndexInTryBlock(retIdx)) {
                    val retReg = (pCode[retIdx] as OneRegisterInstruction).registerA
                    if (retReg < 16) {
                        val tmp = if (retReg == 0) 1 else 0
                        igMakeClassPublic(pageType)
                        igMakeFieldPublic(secField, clearFinal = true)
                        val clearMore = if (moreField != null && moreField.definingClass == pageType) {
                            igMakeFieldPublic(moreField, clearFinal = true)
                            "iput-boolean v$tmp, v$retReg, $moreField\n"
                        } else ""
                        val clearAuto = if (autoField != null && autoField.definingClass == pageType) {
                            igMakeFieldPublic(autoField, clearFinal = true)
                            "iput-boolean v$tmp, v$retReg, $autoField\n"
                        } else ""
                        parser.igAddInstructionsAtControlFlowLabel(
                            retIdx,
                            """
                                instance-of v$tmp, v$retReg, $pageType
                                if-eqz v$tmp, :ig_ret_explore
                                check-cast v$retReg, $pageType
                                iget-object v$tmp, v$retReg, $secField
                                invoke-static { v$tmp }, $NETWORK_FEED_CLASS->shouldHideExploreGrid(Ljava/lang/Object;)Z
                                move-result v$tmp
                                if-eqz v$tmp, :ig_ret_explore
                                new-instance v$tmp, Ljava/util/ArrayList;
                                invoke-direct { v$tmp }, Ljava/util/ArrayList;-><init>()V
                                iput-object v$tmp, v$retReg, $secField
                                const/4 v$tmp, 0x0
                                $clearMore$clearAuto:ig_ret_explore
                                nop
                            """.trimIndent(),
                        )
                    }
                }
            }
        }
    }
}

// ── 45. Hide Stories Tray on Home ────────────────────────────────────────────

@Suppress("unused")
val hideStoriesTrayPatch = bytecodePatch(
    name = "Hide Stories tray on Home",
    description = "Suppresses the top Stories row on Home for minimalist browsing. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_STORIES_TRAY)
        ensureTigonNetworkBlockedHook()
        ensureStoriesTrayCacheAndParserHook()
    }
}

// ── 46. Hide Suggested Stories in Tray ───────────────────────────────────────

@Suppress("unused")
val hideSuggestedStoriesPatch = bytecodePatch(
    name = "Hide suggested stories in tray",
    description = "Filters recommended non-followed story tiles out of the Stories tray and cold-start tray cache. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_SUGGESTED_STORIES)
        ensureFeedItemJsonFilterHook()
        ensureStoriesTrayCacheAndParserHook()
    }
}

// ── 47. Hide Comments Everywhere ─────────────────────────────────────────────

@Suppress("unused")
val hideCommentsEverywherePatch = bytecodePatch(
    name = "Hide comments everywhere",
    description = "Hides comment buttons on Feed and Reels and blocks opening the comment bottom sheet. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_COMMENTS_EVERYWHERE)

        // 1) Block opening comment sheet
        Fingerprint(
            returnType = "V",
            strings = listOf("launchCommentThreadMvvmBottomsheetFragment"),
        ).methodOrNull?.igReturnVoidIf(NETWORK_FEED_CLASS, "shouldHideComments")

        // 2) Clear isCommentsEnabled / shouldShowCommentCountInUfi on Feed UFI state builders
        val ufiToStr = Fingerprint(
            name = "toString",
            strings = listOf(", isCommentsEnabled=", ", shouldShowCommentCountInUfi="),
        ).matchOrNull()
        if (ufiToStr != null) {
            val stateType = ufiToStr.classDef.type
            val code = ufiToStr.method.instructions.toList()
            fun fieldAfter(label: String): FieldReference? {
                val at = code.indexOfFirst { it.igStringRef() == label }
                if (at < 0) return null
                val append = (at until code.size).firstOrNull {
                    code[it].igMethodRef()?.let { r -> r.name == "append" && r.parameterTypes.firstOrNull()?.toString() == "Z" } == true
                } ?: return null
                val appendInsn = code[append]
                var reg = when (appendInsn) {
                    is FiveRegisterInstruction -> appendInsn.registerD
                    is com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction -> appendInsn.startRegister + 1
                    else -> return null
                }
                for (i in append - 1 downTo 0) {
                    val ins = code[i]
                    if ((ins as? OneRegisterInstruction)?.registerA != reg) continue
                    when (ins.opcode) {
                        Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16 -> reg = (ins as TwoRegisterInstruction).registerB
                        Opcode.IGET_BOOLEAN -> return ins.igFieldRef()
                        else -> break
                    }
                }
                return null
            }
            val commentsEnabled = fieldAfter(", isCommentsEnabled=")
            val commentCount = fieldAfter(", shouldShowCommentCountInUfi=")
            if (commentsEnabled != null && commentCount != null) {
                igMakeClassPublic(stateType)
                igMakeFieldPublic(commentsEnabled, clearFinal = true)
                igMakeFieldPublic(commentCount, clearFinal = true)
                classDefForEach { cls ->
                    val hits = cls.methods.filter { m ->
                        m.returnType == stateType && m.implementation?.instructions?.any {
                            it.opcode == Opcode.NEW_INSTANCE &&
                                ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type == stateType
                        } == true
                    }
                    if (hits.isEmpty()) return@classDefForEach
                    val mutCls = mutableClassDefBy(cls)
                    for (found in hits) {
                        val m = mutCls.methods.first {
                            it.name == found.name && it.parameterTypes == found.parameterTypes && it.returnType == found.returnType
                        }
                        if (m.igLocalCount() < 2) continue
                        m.instructions.filter { it.opcode == Opcode.RETURN_OBJECT }.reversed().forEach { ret ->
                            val reg = (ret as OneRegisterInstruction).registerA
                            val tmp = if (reg == 0) 1 else 0
                            val obj = if (reg > 15) 1 else reg
                            val copy = if (reg > 15) "move-object/from16 v$obj, v$reg\n" else ""
                            val at = ret.location.index
                            m.replaceInstruction(at, "invoke-static { }, $NETWORK_FEED_CLASS->shouldHideComments()Z")
                            m.addInstructionsWithLabels(
                                at + 1,
                                """
                                    move-result v$tmp
                                    if-eqz v$tmp, :ig_keep_comments
                                    ${copy}if-eqz v$obj, :ig_keep_comments
                                    const/4 v$tmp, 0x0
                                    iput-boolean v$tmp, v$obj, $commentsEnabled
                                    iput-boolean v$tmp, v$obj, $commentCount
                                    :ig_keep_comments
                                    return-object v$reg
                                """.trimIndent(),
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── 48. Hide Like Counts ─────────────────────────────────────────────────────

@Suppress("unused")
val hideLikeCountsPatch = bytecodePatch(
    name = "Hide like counts",
    description = "Hides public like counters across posts using Pando LiveTreeJNI model interception. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_LIKE_COUNTS)
        ensurePandoBooleanHook()
    }
}

// ── 49. Disable Double-Tap to Like (Feed, Reels, Comments & DM) ──────────────

@Suppress("unused")
val disableDoubleTapLikePatch = bytecodePatch(
    name = "Disable double-tap to like",
    description = "Blocks accidental double-tap likes across Feed posts, Reels, comments, and Direct chat messages without breaking other gestures. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.DISABLE_DOUBLE_TAP_LIKE)

        // 1) Feed posts ("DefaultMediaHolderGestureDetectorDelegateImpl#onDoubleTapMedia called with null activity")
        val feedHolder = Fingerprint(
            strings = listOf("DefaultMediaHolderGestureDetectorDelegateImpl#onDoubleTapMedia called with null activity"),
        ).methodOrNull
        if (feedHolder != null) {
            val likeRef = feedHolder.instructions.mapNotNull { it.igMethodRef() }.firstOrNull { r ->
                r.returnType == "V" && r.parameterTypes.size >= 2 &&
                    r.parameterTypes[0].toString() == "Landroid/view/View;" &&
                    r.parameterTypes[1].toString() == MEDIA_CLASS_IG
            }
            if (likeRef != null) {
                val targetParams = likeRef.parameterTypes.map(Any::toString)
                val directCls = classDefByOrNull(likeRef.definingClass)
                val directConcrete = directCls?.methods?.singleOrNull {
                    it.name == likeRef.name && it.returnType == "V" && it.implementation != null &&
                        it.parameterTypes.map(Any::toString) == targetParams
                }
                if (directConcrete != null) {
                    mutableClassDefBy(directCls).methods.single {
                        it.name == directConcrete.name && it.parameterTypes == directConcrete.parameterTypes && it.returnType == "V"
                    }.igReturnVoidIf(APPEARANCE_CLASS, "shouldBlockDoubleTapLike")
                } else {
                    // Resolve concrete implementations when likeRef targets an interface/abstract class
                    var implHooked = false
                    classDefForEach { cls ->
                        if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
                        val implementsIt = cls.interfaces.contains(likeRef.definingClass) || cls.superclass == likeRef.definingClass
                        if (!implementsIt) return@classDefForEach
                        val cm = cls.methods.singleOrNull {
                            it.name == likeRef.name && it.returnType == "V" && it.implementation != null &&
                                it.parameterTypes.map(Any::toString) == targetParams
                        } ?: return@classDefForEach
                        mutableClassDefBy(cls).methods.single {
                            it.name == cm.name && it.parameterTypes == cm.parameterTypes && it.returnType == "V"
                        }.igReturnVoidIf(APPEARANCE_CLASS, "shouldBlockDoubleTapLike")
                        implHooked = true
                    }
                    if (!implHooked) {
                        feedHolder.igReturnVoidIf(APPEARANCE_CLASS, "shouldBlockDoubleTapLike")
                    }
                }
            }
        }

        // 2) Reels, Comments & DM double-tap gesture handlers (single pass across DEX, Redex-pool safe)
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            var reelsTarget: com.android.tools.smali.dexlib2.iface.Method? = null
            val commentTargets = ArrayList<com.android.tools.smali.dexlib2.iface.Method>()
            var dmTarget: com.android.tools.smali.dexlib2.iface.Method? = null

            for (m in cls.methods) {
                if (m.implementation == null || AccessFlags.STATIC.isSet(m.accessFlags)) continue
                val isOnDoubleTap = m.name == "onDoubleTap" && m.returnType == "Z" &&
                    m.parameterTypes.map(Any::toString) == listOf("Landroid/view/MotionEvent;")
                if (isOnDoubleTap) {
                    if (m.igLoadsString("fb_comment_double_tap") ||
                        (m.igLoadsString("like_comment") && m.igLoadsString("unlike_comment"))
                    ) {
                        commentTargets += m
                    } else if (m.igLoadsString("double_tap")) {
                        val code = m.implementation!!.instructions.toList()
                        val hasFn4 = code.indices.any { i ->
                            code[i].opcode == Opcode.IGET_OBJECT &&
                                code.getOrNull(i + 1)?.opcode == Opcode.IF_EQZ &&
                                (i + 2 until minOf(i + 9, code.size)).any { j ->
                                    code[j].opcode == Opcode.INVOKE_INTERFACE &&
                                        code[j].igMethodRef()?.let { r -> r.name == "invoke" && r.parameterTypes.size == 4 } == true
                                }
                        }
                        if (hasFn4) reelsTarget = m
                    }
                } else if (m.returnType == "V" &&
                    m.igLoadsString("should_show_like_direct_message_count") && m.igLoadsString("double_tap")
                ) {
                    val hasMsgId = m.implementation!!.instructions.any {
                        it.opcode == Opcode.INVOKE_INTERFACE &&
                            it.igMethodRef()?.parameterTypes?.any { pt ->
                                pt.toString() == "Lcom/instagram/model/direct/messageid/MessageIdentifier;"
                            } == true
                    }
                    if (hasMsgId) dmTarget = m
                }
            }

            if (reelsTarget == null && commentTargets.isEmpty() && dmTarget == null) return@classDefForEach
            val mutCls = mutableClassDefBy(cls)

            reelsTarget?.let { rt ->
                val m = mutCls.methods.single { it.name == rt.name && it.parameterTypes == rt.parameterTypes && it.returnType == rt.returnType }
                val code = m.instructions.toList()
                val idx = code.indices.firstOrNull { i ->
                    code[i].opcode == Opcode.IGET_OBJECT &&
                        code.getOrNull(i + 1)?.opcode == Opcode.IF_EQZ &&
                        (code[i] as TwoRegisterInstruction).registerA == (code[i + 1] as OneRegisterInstruction).registerA &&
                        (i + 2 until minOf(i + 9, code.size)).any { j ->
                            code[j].opcode == Opcode.INVOKE_INTERFACE &&
                                code[j].igMethodRef()?.let { r -> r.name == "invoke" && r.parameterTypes.size == 4 } == true
                        }
                }
                if (idx != null) {
                    val fieldType = code[idx].igFieldRef()!!.type
                    val reg = (code[idx] as TwoRegisterInstruction).registerA
                    m.addInstructions(
                        idx + 1,
                        """
                            invoke-static/range { v$reg .. v$reg }, $APPEARANCE_CLASS->filterDoubleTapAction(Ljava/lang/Object;)Ljava/lang/Object;
                            move-result-object v$reg
                            check-cast v$reg, $fieldType
                        """.trimIndent(),
                    )
                }
            }
            for (ct in commentTargets) {
                val m = mutCls.methods.single { it.name == ct.name && it.parameterTypes == ct.parameterTypes && it.returnType == ct.returnType }
                m.igReturnFalseIf(APPEARANCE_CLASS, "shouldBlockDoubleTapLike")
            }
            dmTarget?.let { dt ->
                val m = mutCls.methods.single { it.name == dt.name && it.parameterTypes == dt.parameterTypes && it.returnType == dt.returnType }
                m.igReturnVoidIf(APPEARANCE_CLASS, "shouldBlockDoubleTapLike")
            }
        }
    }
}

// ── 50. Confirm Before Liking (Feed, Reels & Comments) ───────────────────────

@Suppress("unused")
val confirmBeforeLikePatch = bytecodePatch(
    name = "Confirm before liking",
    description = "Prompts for confirmation before liking or unliking Feed posts, Reels, and comments to prevent accidental mis-taps. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.CONFIRM_BEFORE_LIKE)

        // 1) Feed Like button ("like_media")
        val feedLikeMatch = Fingerprint(
            returnType = "V",
            parameters = listOf(MEDIA_CLASS_IG, "L", "Ljava/lang/String;", "Lkotlin/jvm/functions/Function0;", "I"),
            custom = { m, cls ->
                !AccessFlags.STATIC.isSet(m.accessFlags) && m.igLoadsString("like_media") &&
                    cls.fields.count { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Landroidx/fragment/app/Fragment;" } == 1
            },
        ).matchOrNull()
        if (feedLikeMatch != null) {
            val m = feedLikeMatch.method
            val fragField = feedLikeMatch.classDef.fields.single {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Landroidx/fragment/app/Fragment;"
            }
            if (m.igLocalCount() >= 1 && !m.igBranchesToEntry() && !AccessFlags.PRIVATE.isSet(m.accessFlags)) {
                val pTypes = m.parameterTypes.map(Any::toString)
                igMakeClassPublic(m.definingClass)
                igMakeFieldPublic(fragField)
                igMakeMethodPublic(m)
                pTypes.forEach(::igMakeClassPublic)
                igRewriteStaticStub(
                    INTERACTION_GUARDS_CLASS, "contextOfFeedLike", listOf("Ljava/lang/Object;"), "Landroid/content/Context;", 1,
                    """
                        check-cast p0, ${m.definingClass}
                        iget-object v0, p0, $fragField
                        if-eqz v0, :null_c
                        invoke-virtual { v0 }, Landroidx/fragment/app/Fragment;->getContext()Landroid/content/Context;
                        move-result-object v0
                        return-object v0
                        :null_c
                        const/4 v0, 0x0
                        return-object v0
                    """,
                )
                igRewriteStaticStub(
                    INTERACTION_GUARDS_CLASS, "replayFeedLike",
                    listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/String;", "Ljava/lang/Object;", "I"),
                    "V", 0,
                    """
                        check-cast p0, ${m.definingClass}
                        check-cast p1, ${pTypes[0]}
                        check-cast p2, ${pTypes[1]}
                        check-cast p4, ${pTypes[3]}
                        invoke-virtual/range { p0 .. p5 }, ${m.definingClass}->${m.name}(${pTypes.joinToString("")})V
                        return-void
                    """,
                )
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p0 .. p5 }, $INTERACTION_GUARDS_CLASS->holdFeedLike(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;I)Z
                        move-result v0
                        if-eqz v0, :ig_orig_flike
                        return-void
                    """.trimIndent(),
                    ExternalLabel("ig_orig_flike", m.getInstruction(0)),
                )
            }
        }

        // 2) Reel Like button ("LikeActionHandler" 11-param public instance method)
        var reelLikeMethod: com.android.tools.smali.dexlib2.iface.Method? = null
        classDefForEach { cls ->
            if (reelLikeMethod != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (!cls.methods.any { it.igLoadsString("LikeActionHandler") }) return@classDefForEach
            val cand = cls.methods.singleOrNull { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) && AccessFlags.PUBLIC.isSet(m.accessFlags) &&
                    m.returnType == "V" && m.implementation != null && m.parameterTypes.size == 11 &&
                    m.parameterTypes[0].toString() == "Landroid/view/View;" &&
                    (1..3).all { i -> m.parameterTypes[i].toString().let { it.startsWith("L") || it.startsWith("[") } } &&
                    m.parameterTypes[4].toString() == "Ljava/lang/String;" &&
                    m.parameterTypes[5].toString() == "Ljava/lang/String;" &&
                    m.parameterTypes[6].toString() == "Ljava/lang/String;" &&
                    m.parameterTypes[7].toString() == "Ljava/lang/String;" &&
                    m.parameterTypes[8].toString() == "Lkotlin/jvm/functions/Function1;" &&
                    m.parameterTypes[9].toString() == "Z" &&
                    m.parameterTypes[10].toString() == "Z"
            }
            if (cand != null) reelLikeMethod = cand
        }
        reelLikeMethod?.let { rm ->
            val m = mutableClassDefBy(rm.definingClass).methods.single {
                it.name == rm.name && it.parameterTypes == rm.parameterTypes && it.returnType == rm.returnType
            }
            if (m.igLocalCount() >= 1 && !m.igBranchesToEntry()) {
                val pTypes = m.parameterTypes.map(Any::toString)
                igMakeClassPublic(m.definingClass)
                pTypes.forEach(::igMakeClassPublic)
                igRewriteStaticStub(
                    INTERACTION_GUARDS_CLASS, "replayReelLike",
                    listOf(
                        "Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;",
                        "Ljava/lang/Object;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;",
                        "Ljava/lang/String;", "Ljava/lang/Object;", "Z", "Z",
                    ),
                    "V", 0,
                    """
                        check-cast p0, ${m.definingClass}
                        check-cast p1, ${pTypes[0]}
                        check-cast p2, ${pTypes[1]}
                        check-cast p3, ${pTypes[2]}
                        check-cast p4, ${pTypes[3]}
                        check-cast p9, ${pTypes[8]}
                        invoke-virtual/range { p0 .. p11 }, ${m.definingClass}->${m.name}(${pTypes.joinToString("")})V
                        return-void
                    """,
                )
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p0 .. p11 }, $INTERACTION_GUARDS_CLASS->holdReelLike(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;ZZ)Z
                        move-result v0
                        if-eqz v0, :ig_orig_rlike
                        return-void
                    """.trimIndent(),
                    ExternalLabel("ig_orig_rlike", m.getInstruction(0)),
                )
            }
        }

        // 3) Comment Like button (MediaCommentListRepository holder class)
        var commentLikeMethod: com.android.tools.smali.dexlib2.iface.Method? = null
        classDefForEach { cls ->
            if (commentLikeMethod != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (cls.fields.none { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Lcom/instagram/comments/mvvm/data/MediaCommentListRepository;" }) {
                return@classDefForEach
            }
            val cand = cls.methods.singleOrNull { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) && AccessFlags.PUBLIC.isSet(m.accessFlags) &&
                    m.returnType == "V" && m.implementation != null && m.parameterTypes.size == 4 &&
                    m.parameterTypes[0].toString().let { it.startsWith("L") && it != "Ljava/lang/Boolean;" && it != "Ljava/lang/String;" } &&
                    m.parameterTypes[1].toString() == "Ljava/lang/Boolean;" &&
                    m.parameterTypes[2].toString() == "Ljava/lang/String;" &&
                    m.parameterTypes[3].toString() == "Ljava/lang/String;"
            }
            if (cand != null) commentLikeMethod = cand
        }
        commentLikeMethod?.let { cm ->
            val m = mutableClassDefBy(cm.definingClass).methods.single {
                it.name == cm.name && it.parameterTypes == cm.parameterTypes && it.returnType == cm.returnType
            }
            if (m.igLocalCount() >= 1 && !m.igBranchesToEntry()) {
                val pTypes = m.parameterTypes.map(Any::toString)
                igMakeClassPublic(m.definingClass)
                pTypes.forEach(::igMakeClassPublic)
                igRewriteStaticStub(
                    INTERACTION_GUARDS_CLASS, "replayCommentLike",
                    listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Boolean;", "Ljava/lang/String;", "Ljava/lang/String;"),
                    "V", 0,
                    """
                        check-cast p0, ${m.definingClass}
                        check-cast p1, ${pTypes[0]}
                        invoke-virtual/range { p0 .. p4 }, ${m.definingClass}->${m.name}(${pTypes.joinToString("")})V
                        return-void
                    """,
                )
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p0 .. p4 }, $INTERACTION_GUARDS_CLASS->holdCommentLike(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Boolean;Ljava/lang/String;Ljava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :ig_orig_clike
                        return-void
                    """.trimIndent(),
                    ExternalLabel("ig_orig_clike", m.getInstruction(0)),
                )
            }
        }
    }
}

// ── 51. Stop Swipe to Create (SwipeNavigationContainer.setInternalPosition) ──

@Suppress("unused")
val stopSwipeToCreatePatch = bytecodePatch(
    name = "Stop swipe to create",
    description = "Prevents accidental sideways swipes on Home from sliding open the camera while keeping the + button and swipe-back working normally. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.STOP_SWIPE_TO_CREATE)

        val containerType = "Lcom/instagram/ui/swipenavigation/container/SwipeNavigationContainer;"
        val configType = "Lcom/instagram/ui/swipenavigation/container/PositionConfig;"
        val motionEventType = "Landroid/view/MotionEvent;"
        val container = classDefByOrNull(containerType) ?: return@execute
        val config = classDefByOrNull(configType) ?: return@execute

        val setterRo = container.methods.singleOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.name == "setInternalPosition" &&
                it.returnType == "V" && it.parameterTypes.map(Any::toString) == listOf(configType)
        } ?: return@execute
        val clamped = container.methods.singleOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) && AccessFlags.PRIVATE.isSet(it.accessFlags) &&
                it.name == "getClampedPosition" && it.returnType == "F" && it.parameterTypes.isEmpty()
        } ?: return@execute

        // Discover the reason String field on PositionConfig from onScroll loading "swipe"
        val scroll = container.methods.singleOrNull {
            it.name == "onScroll" &&
                it.parameterTypes.map(Any::toString) == listOf(motionEventType, motionEventType, "F", "F")
        } ?: return@execute
        val scrollCode = scroll.implementation?.instructions?.toList().orEmpty()
        val swipeLoadAt = scrollCode.indices.singleOrNull { igStringLoadedAt(scrollCode, it) == "swipe" } ?: return@execute
        val swipeRegEnd = when (scrollCode[swipeLoadAt].opcode) {
            Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO -> swipeLoadAt
            else -> if (scrollCode.getOrNull(swipeLoadAt + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT) swipeLoadAt + 1 else return@execute
        }
        val swipeReg = (scrollCode[swipeRegEnd] as? OneRegisterInstruction)?.registerA ?: return@execute
        val makeAt = scrollCode.indices.singleOrNull { idx ->
            scrollCode[idx].igMethodRef()?.let { it.definingClass == configType && it.name == "<init>" } == true
        } ?: return@execute
        val scrollJumps = scroll.igJumpTargets()
        val kept = swipeRegEnd < makeAt &&
            (swipeRegEnd + 1..makeAt).none { it in scrollJumps } &&
            (swipeRegEnd + 1 until makeAt).none { swipeReg in scrollCode[it].igWrittenRegs() }
        if (!kept) return@execute
        val makeRef = scrollCode[makeAt].igMethodRef() ?: return@execute
        val passed = scrollCode[makeAt].igArgRegs().drop(1)
        val ctorParams = makeRef.parameterTypes.map(Any::toString)
        val slots = ArrayList<Int>(ctorParams.size + 4)
        ctorParams.forEachIndexed { i, t ->
            slots += i
            if (t == "J" || t == "D") slots += -1
        }
        val reasonParamIdx = passed.indices.filter { passed[it] == swipeReg }
            .map { slots.getOrElse(it) { -1 } }
            .singleOrNull { it >= 0 } ?: return@execute
        if (ctorParams[reasonParamIdx] != "Ljava/lang/String;") return@execute
        val ctor = config.methods.singleOrNull {
            it.name == "<init>" && it.parameterTypes.map(Any::toString) == ctorParams
        } ?: return@execute
        val heldReg = ctor.igParamVReg(reasonParamIdx)
        val ctorCode = ctor.implementation?.instructions?.toList().orEmpty()
        val storeAt = ctorCode.indices.singleOrNull { idx ->
            val ins = ctorCode[idx]
            val f = ins.igFieldRef()
            ins.opcode == Opcode.IPUT_OBJECT && (ins as? TwoRegisterInstruction)?.registerA == heldReg &&
                f?.definingClass == configType && f.type == "Ljava/lang/String;"
        } ?: return@execute
        if ((0 until storeAt).any { heldReg in ctorCode[it].igWrittenRegs() }) return@execute
        val reasonField = ctorCode[storeAt].igFieldRef() ?: return@execute

        // Locate target clamp + animate-flag read sequence inside setInternalPosition
        val mutSetter = mutableClassDefBy(containerType).methods.single {
            it.name == setterRo.name && it.parameterTypes == setterRo.parameterTypes && it.returnType == setterRo.returnType
        }
        val code = mutSetter.instructions.toList()
        val selfReg = mutSetter.igLocalCount()
        val configReg = mutSetter.igParamVReg(0)
        val runIdx = code.indices.singleOrNull { at ->
            val t = code[at]
            val c = code.getOrNull(at + 1)
            val r = code.getOrNull(at + 2)
            val f = code.getOrNull(at + 3)
            val tField = t.igFieldRef()
            val cCall = c?.igMethodRef()
            val fField = f?.igFieldRef()
            t.opcode == Opcode.IGET && tField?.definingClass == configType && tField.type == "F" &&
                (t as? TwoRegisterInstruction)?.registerB == configReg &&
                c?.opcode == Opcode.INVOKE_DIRECT && cCall?.definingClass == containerType &&
                cCall.parameterTypes.map(Any::toString) == listOf("F") && cCall.returnType == "F" &&
                c.igArgRegs() == listOf(selfReg, t.registerA) &&
                r?.opcode == Opcode.MOVE_RESULT &&
                f?.opcode == Opcode.IGET_BOOLEAN && fField?.definingClass == configType &&
                (f as? TwoRegisterInstruction)?.registerB == configReg
        } ?: return@execute
        val at = runIdx + 3
        if (at + 1 !in code.indices) return@execute
        val targets = mutSetter.igJumpTargets()
        if ((runIdx + 1..at + 1).any { it in targets }) return@execute
        val targetReg = (code[runIdx + 2] as OneRegisterInstruction).registerA
        val flagReg = (code[at] as OneRegisterInstruction).registerA
        if (targetReg > 15 || flagReg > 15) return@execute
        if (flagReg == targetReg || flagReg == selfReg || flagReg == configReg) return@execute
        if ((0 until at).any { selfReg in code[it].igWrittenRegs() || configReg in code[it].igWrittenRegs() }) return@execute

        val liveness = try {
            RegisterLiveness.of(mutSetter)
        } catch (_: Throwable) {
            return@execute
        }
        // flagReg is borrowed before readInsn; reject if flagReg is live in an enclosing try handler at `at`
        if (mutSetter.igIndexInTryBlock(at) && flagReg in liveness.liveInto(at)) return@execute
        val live = liveness.liveInto(at) + liveness.liveInto(at + 1)
        val currentReg = (0 until minOf(16, mutSetter.igLocalCount())).firstOrNull {
            it !in live && it != targetReg && it != flagReg
        } ?: return@execute

        igMakeClassPublic(configType)
        igMakeFieldPublic(reasonField)

        val readInsn = mutSetter.getInstruction(at)
        val pastInsn = mutSetter.getInstruction(at + 1)
        val clampInvoke = if (selfReg > 15) {
            "invoke-direct/range { v$selfReg .. v$selfReg }"
        } else {
            "invoke-direct { v$selfReg }"
        }
        mutSetter.addInstructionsWithLabels(
            at,
            """
                invoke-static { }, $APPEARANCE_CLASS->isSwipeToCreateBlocked()I
                move-result v$currentReg
                if-eqz v$currentReg, :ig_swipe_read
                $clampInvoke, $containerType->${clamped.name}()F
                move-result v$currentReg
                move-object/from16 v$flagReg, v$configReg
                iget-object v$flagReg, v$flagReg, $reasonField
                invoke-static { v$targetReg, v$currentReg, v$flagReg }, $APPEARANCE_CLASS->shouldHoldSwipeToCreate(FFLjava/lang/String;)I
                move-result v$currentReg
                if-eqz v$currentReg, :ig_swipe_read
                const/16 v$targetReg, 0x0
                const/16 v$flagReg, 0x0
                goto :ig_swipe_past
            """.trimIndent(),
            ExternalLabel("ig_swipe_read", readInsn),
            ExternalLabel("ig_swipe_past", pastInsn),
        )
    }
}

// ── 52. Hide Suggested Accounts on User Profiles ─────────────────────────────

@Suppress("unused")
val hideProfileSuggestedAccountsPatch = bytecodePatch(
    name = "Hide suggested accounts on profiles",
    description = "Hides the 'Suggested for you' chaining account carousel on user profiles at both ProfileHeaderBinderGroup and network layers without disabling Explore. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_PROFILE_SUGGESTED_ACCOUNTS)
        ensureTigonNetworkBlockedHook()
        igSkipProfileHeaderItemType("ITEM_TYPE_CHAINING", "shouldKeepProfileSuggestedAccounts")
    }
}

// ── 53. Skip Collections Tray on Save (Wave 4) ───────────────────────────────

private const val IG_SAVE_TRAY_COUNT = "direct_collab_collection_feed_creation_nux_impression_count"

@Suppress("unused")
val skipCollectionsTrayPatch = bytecodePatch(
    name = "Skip collections tray on Save",
    description = "Saves posts and Reels directly with the Saved toast instead of popping up the collections creation tray. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SKIP_COLLECTIONS_TRAY)
        val matches = mutableListOf<com.android.tools.smali.dexlib2.iface.Method>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (!AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "Z" &&
                    m.parameterTypes.map(Any::toString) == listOf(USER_SESSION) &&
                    m.igLoadsString(IG_SAVE_TRAY_COUNT)
                ) {
                    matches += m
                }
            }
        }
        val stock = matches.singleOrNull()
            ?: throw PatchException("Skip collections tray: Expected 1 instance (UserSession)Z loading $IG_SAVE_TRAY_COUNT, found ${matches.size}.")
        val sig = stock.parameterTypes.map(Any::toString)
        val mut = mutableClassDefBy(stock.definingClass).methods.single {
            it.name == stock.name && it.returnType == stock.returnType && it.parameterTypes.map(Any::toString) == sig
        }
        if (mut.igLocalCount() < 1 || mut.igBranchesToEntry()) {
            throw PatchException("Skip collections tray: ${mut.definingClass}->${mut.name} unsafe for entry guard.")
        }
        mut.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $NETWORK_FEED_CLASS->shouldSkipCollectionsTray()Z
                move-result v0
                if-eqz v0, :ig_orig_save_tray
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
            ExternalLabel("ig_orig_save_tray", mut.getInstruction(0)),
        )
    }
}

// ── 13. Keep Your Place in Home (Wave 4 — Warm Start + Alarm + App Reset) ────

private const val IG_BACKSTACK_MGR = "Lcom/instagram/mainactivity/appentry/appreset/ActivityBackstackManager;"
private const val IG_HOT_START_TRACE = "MainFeedFragment.onHotStart"
private const val IG_MIN_TIME_AWAY = "MinTimeAway"
private const val IG_BG_REFRESH_FIRED = "bg_refresh_fired"
private const val IG_MS_SINCE_BG = "ms_since_backgrounded"
private val IG_OBJ_MOVE_OPS = setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)

@Suppress("unused")
val keepHomeScrollPlacePatch = bytecodePatch(
    name = "Keep your place in Home",
    description = "Prevents warm-start timers, background refresh alarms, and ActivityBackstackManager app resets from reloading Home and jumping back to the top when returning from background. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.KEEP_HOME_SCROLL_PLACE)

        fun toMutable(stock: com.android.tools.smali.dexlib2.iface.Method): app.morphe.patcher.util.proxy.mutableTypes.MutableMethod {
            val sig = stock.parameterTypes.map(Any::toString)
            return mutableClassDefBy(stock.definingClass).methods.single {
                it.name == stock.name && it.returnType == stock.returnType && it.parameterTypes.map(Any::toString) == sig
            }
        }

        // 1) MainFeedFragment.onHotStart warm-start check (timeAway + settled reload decision)
        val intDesc = "Ljava/lang/Integer;"
        val longDesc = "Ljava/lang/Long;"
        val hotStarts = mutableListOf<com.android.tools.smali.dexlib2.iface.Method>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (!AccessFlags.STATIC.isSet(m.accessFlags) &&
                    (m.returnType == "Z" || m.returnType == "V") &&
                    m.parameterTypes.map(Any::toString) == listOf(intDesc) &&
                    m.implementation != null &&
                    m.igLoadsString(IG_HOT_START_TRACE) &&
                    m.igLoadsString(IG_MIN_TIME_AWAY)
                ) {
                    hotStarts += m
                }
            }
        }
        val hotCheck = toMutable(
            hotStarts.singleOrNull()
                ?: throw PatchException("Keep your place in Home: Expected 1 warm-start check loading $IG_HOT_START_TRACE & $IG_MIN_TIME_AWAY, found ${hotStarts.size}."),
        )
        val hCode = hotCheck.instructions.toList()
        val minTimeCallIdx = hCode.indices.filter { at ->
            val ref = hCode[at].igMethodRef()
            ref != null && ref.returnType == "Z" &&
                ref.parameterTypes.map(Any::toString) == listOf(USER_SESSION, "J")
        }.singleOrNull()
            ?: throw PatchException("Keep your place in Home: Expected 1 (UserSession, J)Z call in ${hotCheck.definingClass}->${hotCheck.name}.")
        val minCallInsn = hCode[minTimeCallIdx]
        if (minCallInsn.opcode != Opcode.INVOKE_VIRTUAL && minCallInsn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
            throw PatchException("Keep your place in Home: Minimum time-away call is not invoke-virtual.")
        }
        val minArgs = minCallInsn.igArgRegs()
        if (minArgs.size != 4 || minArgs[3] != minArgs[2] + 1) {
            throw PatchException("Keep your place in Home: Time-away long is not a register pair.")
        }
        val hotJumps = hotCheck.igJumpTargets()
        if (minTimeCallIdx in hotJumps) {
            throw PatchException("Keep your place in Home: Branch jumps onto minimum time-away call.")
        }

        val logIdx = hCode.indices.filter { at ->
            val ref = hCode[at].igMethodRef()
            val pt = ref?.parameterTypes?.map(Any::toString)
            val isStaticInvoke = hCode[at].opcode == Opcode.INVOKE_STATIC || hCode[at].opcode == Opcode.INVOKE_STATIC_RANGE
            ref != null && ref.returnType == "V" && (
                (!isStaticInvoke && ref.definingClass == hotCheck.definingClass && pt == listOf(intDesc, longDesc) &&
                    hCode[at].igArgRegs().size == 3) ||
                    (isStaticInvoke && pt == listOf(ref.definingClass, intDesc, longDesc))
                )
        }.singleOrNull()
            ?: throw PatchException("Keep your place in Home: Expected 1 (Integer, Long)V decision log call in ${hotCheck.definingClass}->${hotCheck.name}.")
        if (logIdx < minTimeCallIdx || (logIdx + 1) in hotJumps) {
            throw PatchException("Keep your place in Home: Decision log position unsafe in ${hotCheck.definingClass}->${hotCheck.name}.")
        }
        val answerReg = hCode[logIdx].igArgRegs().getOrNull(1)
            ?: throw PatchException("Keep your place in Home: Missing answer register at log call.")
        val cmpIdx = (logIdx + 1 until hCode.size).firstOrNull { at ->
            hCode[at].opcode == Opcode.IF_NE &&
                (hCode[at] as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction).let {
                    it.registerA == answerReg || it.registerB == answerReg
                }
        } ?: throw PatchException("Keep your place in Home: Missing if-ne answer comparison after log call.")
        val cmpInsn = hCode[cmpIdx] as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
        val otherReg = if (cmpInsn.registerA == answerReg) cmpInsn.registerB else cmpInsn.registerA
        val copyBeforeCmp = hCode.getOrNull(cmpIdx - 1)?.takeIf {
            it.opcode in IG_OBJ_MOVE_OPS &&
                (it as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction).registerA == otherReg &&
                cmpIdx !in hotJumps
        } as? com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
        val noneReg = copyBeforeCmp?.registerB ?: otherReg
        if ((logIdx + 1 until cmpIdx).any { answerReg in hCode[it].igWrittenRegs() }) {
            throw PatchException("Keep your place in Home: Answer register mutated between log and compare.")
        }
        val noneWriteIdx = hCode.indices.filter { noneReg in hCode[it].igWrittenRegs() }.singleOrNull()
            ?.takeIf { hCode[it].opcode == Opcode.SGET_OBJECT && hCode[it].igFieldRef()?.type == intDesc }
            ?: throw PatchException("Keep your place in Home: Could not verify single Integer sget-object for nothing-to-do register.")
        val noneField = hCode[noneWriteIdx].igFieldRef()!!
        val timeReg = minArgs[2]
        if (timeReg > 255) {
            throw PatchException("Keep your place in Home: Time-away register v$timeReg exceeds 8-bit move-result-wide limit.")
        }

        // Reload noneField directly via sget-object into a dead low local (immune to CFG non-dominance!) and guard check-cast against try handlers
        val hotLiveness = RegisterLiveness.of(hotCheck)
        val hotFlow = ControlFlow.of(hotCheck)
        val answerLiveInExc = hotFlow.exceptional[logIdx + 1].any { answerReg in hotLiveness.liveInto(it) }
        val needAnswerCopy = answerReg > 15 || answerLiveInExc
        val neededSpares = if (needAnswerCopy) 2 else 1
        val spares = igFindFreeLocalsAt(hotCheck, logIdx + 1, neededSpares, except = listOf(answerReg))
            ?: throw PatchException("Keep your place in Home: Not enough low free locals at logIdx+1 for reload hook.")
        val noneLocal = spares[0]
        val ansLocal = if (needAnswerCopy) spares[1] else answerReg

        // Inject later site (logIdx + 1) first so minTimeCallIdx stays valid
        val reloadSmali = buildString {
            append("sget-object v$noneLocal, ${noneField.definingClass}->${noneField.name}:${noneField.type}\n")
            if (needAnswerCopy) {
                append("move-object/from16 v$ansLocal, v$answerReg\n")
            }
            append("invoke-static { v$ansLocal, v$noneLocal }, $NETWORK_FEED_CLASS->filterHomeReloadDecision(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;\n")
            if (answerLiveInExc) {
                // Route throwing check-cast through dead scratch register so catch handler never sees Object type in v$answerReg!
                append("move-result-object v$noneLocal\n")
                append("check-cast v$noneLocal, $intDesc\n")
                append("move-object/from16 v$answerReg, v$noneLocal")
            } else {
                append("move-result-object v$answerReg\n")
                append("check-cast v$answerReg, $intDesc")
            }
        }
        hotCheck.addInstructions(logIdx + 1, reloadSmali)
        val timeCall = if (timeReg + 1 <= 15) {
            "invoke-static { v$timeReg, v${timeReg + 1} }"
        } else {
            "invoke-static/range { v$timeReg .. v${timeReg + 1} }"
        }
        hotCheck.addInstructions(
            minTimeCallIdx,
            """
                $timeCall, $NETWORK_FEED_CLASS->filterHomeTimeAway(J)J
                move-result-wide v$timeReg
            """.trimIndent(),
        )

        // 2) Background reload alarm onAlarm()V ("bg_refresh_fired" & "ms_since_backgrounded")
        val alarms = mutableListOf<com.android.tools.smali.dexlib2.iface.Method>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (!AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.name == "onAlarm" &&
                    m.returnType == "V" &&
                    m.parameterTypes.isEmpty() &&
                    m.implementation != null &&
                    m.igLoadsString(IG_BG_REFRESH_FIRED) &&
                    m.igLoadsString(IG_MS_SINCE_BG)
                ) {
                    alarms += m
                }
            }
        }
        val alarmMut = toMutable(
            alarms.singleOrNull()
                ?: throw PatchException("Keep your place in Home: Expected 1 background reload onAlarm()V, found ${alarms.size}."),
        )
        if (alarmMut.igLocalCount() < 1 || alarmMut.igBranchesToEntry()) {
            throw PatchException("Keep your place in Home: Background alarm unsafe for entry guard.")
        }
        alarmMut.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $NETWORK_FEED_CLASS->shouldSkipHomeBackgroundReload()Z
                move-result v0
                if-eqz v0, :ig_orig_home_alarm
                return-void
            """.trimIndent(),
            ExternalLabel("ig_orig_home_alarm", alarmMut.getInstruction(0)),
        )

        // 3) ActivityBackstackManager background reset timer & onAppForegrounded()V return reset
        val backstackCls = classDefByOrNull(IG_BACKSTACK_MGR)
            ?: throw PatchException("Keep your place in Home: $IG_BACKSTACK_MGR not found.")
        val timerStock = backstackCls.methods.filter { m ->
            val pt = m.parameterTypes.map(Any::toString)
            AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" && m.implementation != null &&
                pt.size == 3 && pt[0] == IG_BACKSTACK_MGR && pt[1].startsWith("L") && pt[2] == "J"
        }.singleOrNull()
            ?: throw PatchException("Keep your place in Home: Expected 1 static reset timer on $IG_BACKSTACK_MGR.")
        val timerMut = toMutable(timerStock)
        if (timerMut.igLocalCount() < 1 || timerMut.igBranchesToEntry()) {
            throw PatchException("Keep your place in Home: App reset timer unsafe for entry guard.")
        }
        val planType = timerMut.parameterTypes[1].toString()

        val fgStock = backstackCls.methods.singleOrNull { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) && m.name == "onAppForegrounded" &&
                m.returnType == "V" && m.parameterTypes.isEmpty() && m.implementation != null
        } ?: throw PatchException("Keep your place in Home: onAppForegrounded()V not found on $IG_BACKSTACK_MGR.")
        val fgMut = toMutable(fgStock)
        val fgCode = fgMut.instructions.toList()
        val pickIdx = fgCode.indices.filter { at ->
            val ref = fgCode[at].igMethodRef()
            ref != null && ref.returnType == planType && ref.parameterTypes.map(Any::toString) == listOf("D")
        }.singleOrNull()
            ?: throw PatchException("Keep your place in Home: Expected 1 (D)$planType reset-picker call in onAppForegrounded.")
        val pickRes = fgCode.getOrNull(pickIdx + 1)
        if (pickRes?.opcode != Opcode.MOVE_RESULT_OBJECT || (pickIdx + 2) in fgMut.igJumpTargets()) {
            throw PatchException("Keep your place in Home: Unsafe reset-picker result flow in onAppForegrounded.")
        }
        val planReg = (pickRes as OneRegisterInstruction).registerA
        val hasNullGuard = (pickIdx + 2 until fgCode.size).any { at ->
            (fgCode[at].opcode == Opcode.IF_EQZ || fgCode[at].opcode == Opcode.IF_NEZ) &&
                (fgCode[at] as OneRegisterInstruction).registerA == planReg
        }
        if (!hasNullGuard) {
            throw PatchException("Keep your place in Home: onAppForegrounded() does not null-check reset plan v$planReg.")
        }
        val fgFlow = ControlFlow.of(fgMut)
        val fgLiveness = RegisterLiveness.of(fgMut)
        val planLiveInExc = fgFlow.exceptional[pickIdx + 2].any { planReg in fgLiveness.liveInto(it) }
        val fgSmali = if (planLiveInExc) {
            val tmp = igFindFreeLocalsAt(fgMut, pickIdx + 2, 1, except = listOf(planReg), highest = 255)?.single()
                ?: throw PatchException("Keep your place in Home: No dead scratch register for try-safe plan check-cast.")
            """
                invoke-static/range { v$planReg .. v$planReg }, $NETWORK_FEED_CLASS->filterHomeAppResetPlan(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$tmp
                check-cast v$tmp, $planType
                move-object/from16 v$planReg, v$tmp
            """.trimIndent()
        } else {
            """
                invoke-static/range { v$planReg .. v$planReg }, $NETWORK_FEED_CLASS->filterHomeAppResetPlan(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$planReg
                check-cast v$planReg, $planType
            """.trimIndent()
        }

        timerMut.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $NETWORK_FEED_CLASS->shouldSkipHomeAppReset()Z
                move-result v0
                if-eqz v0, :ig_orig_app_reset_timer
                return-void
            """.trimIndent(),
            ExternalLabel("ig_orig_app_reset_timer", timerMut.getInstruction(0)),
        )
        fgMut.addInstructions(pickIdx + 2, fgSmali)
    }
}
