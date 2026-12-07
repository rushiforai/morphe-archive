// patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramFeedAndFocusPatches.kt
// Kotlin / Morphe Patcher 2.7 / 12 Feed, Home & Distraction-Free patches for Instagram X0R

package app.zaxor.patches.instagram.feed

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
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
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureFeedItemJsonFilterHook
import app.zaxor.patches.instagram.shared.ensurePandoBooleanHook
import app.zaxor.patches.instagram.shared.ensureTigonNetworkBlockedHook
import app.zaxor.patches.instagram.shared.igAddInstructionsAtControlFlowLabel
import app.zaxor.patches.instagram.shared.igBranchTarget
import app.zaxor.patches.instagram.shared.igBranchesToEntry
import app.zaxor.patches.instagram.shared.igFieldRef
import app.zaxor.patches.instagram.shared.igIndexInTryBlock
import app.zaxor.patches.instagram.shared.igLoadsString
import app.zaxor.patches.instagram.shared.igLocalCount
import app.zaxor.patches.instagram.shared.igMakeClassPublic
import app.zaxor.patches.instagram.shared.igMakeFieldPublic
import app.zaxor.patches.instagram.shared.igMakeMethodPublic
import app.zaxor.patches.instagram.shared.igMethodRef
import app.zaxor.patches.instagram.shared.igReturnFalseIf
import app.zaxor.patches.instagram.shared.igReturnVoidIf
import app.zaxor.patches.instagram.shared.igRewriteStaticStub
import app.zaxor.patches.instagram.shared.igStringLoadedAt
import app.zaxor.patches.instagram.shared.igStringRef
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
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
        markInstagramFeatureApplied(InstagramFeatureId.LIMIT_FEED_TO_FOLLOWING)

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
                    }
                }
            }
        }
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
    }
}

// ── 46. Hide Suggested Stories in Tray ───────────────────────────────────────

@Suppress("unused")
val hideSuggestedStoriesPatch = bytecodePatch(
    name = "Hide suggested stories in tray",
    description = "Filters recommended non-followed story tiles out of the Stories tray. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_SUGGESTED_STORIES)
        ensureFeedItemJsonFilterHook()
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
