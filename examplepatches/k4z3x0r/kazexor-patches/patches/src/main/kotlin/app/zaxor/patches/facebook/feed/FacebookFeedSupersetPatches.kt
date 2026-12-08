// patches/src/main/kotlin/app/zaxor/patches/facebook/feed/FacebookFeedSupersetPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 6 Wave M Feed, Reels & AI Superset patches for Facebook X0R
// Adapted from SysAdminDoc/HushFacebook (GPL-3.0) with zero hardcoded Redex class names.

package app.zaxor.patches.facebook.feed

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.facebook.settings.facebookSettingsMenuPatch
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_FEED_AI
import app.zaxor.patches.facebook.shared.FacebookConstants.COMPATIBILITY_FACEBOOK
import app.zaxor.patches.facebook.shared.FacebookConstants.SUPERSET_HOOKS_CLASS
import app.zaxor.patches.facebook.shared.FacebookFeatureId
import app.zaxor.patches.facebook.shared.ensureFacebookFeedFunnelHooked
import app.zaxor.patches.facebook.shared.fbBranchTargets
import app.zaxor.patches.facebook.shared.fbDescriptor
import app.zaxor.patches.facebook.shared.fbEnumConstantRef
import app.zaxor.patches.facebook.shared.fbLocalRegisterCount
import app.zaxor.patches.facebook.shared.fbMethodRef
import app.zaxor.patches.facebook.shared.fbParamRegisterName
import app.zaxor.patches.facebook.shared.fbStringRef
import app.zaxor.patches.facebook.shared.findMutableFbMethod
import app.zaxor.patches.facebook.shared.isClassDefFromZaxor
import app.zaxor.patches.facebook.shared.markFacebookFeatureApplied
import app.zaxor.patches.facebook.shared.methodContainsString
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// ==================== 1. Following Feed on Home ====================

@Suppress("unused")
val facebookFollowingFeedHomePatch = patch(
    name = "Following feed on Home",
    description = "Replaces ranked top_stories Home feed requests with chronological most_recent posts from people, groups, and Pages you follow (opt-in).",
    default = false,
) {
    category(CATEGORY_FEED_AI)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val feedTypeDesc = "Lcom/facebook/api/feedtype/FeedType;"
        val marker = "Companion.setPagedNewsfeedParams"

        val feedTypeClass = classDefByOrNull(feedTypeDesc)
            ?: throw PatchException("Facebook Following Feed: $feedTypeDesc not found.")
        val clinit = feedTypeClass.methods.singleOrNull { it.name == "<clinit>" }
            ?: throw PatchException("Facebook Following Feed: $feedTypeDesc lacks <clinit>.")
        if (!methodContainsString(clinit, "top_stories") || !methodContainsString(clinit, "most_recent")) {
            throw PatchException("Facebook Following Feed: $feedTypeDesc missing top_stories/most_recent constants.")
        }

        val builders = mutableListOf<Pair<Method, Int?>>() // method -> optional fieldReadIdx (null means param 1)
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null || !methodContainsString(m, marker)) continue
                if (m.parameterTypes.getOrNull(1)?.toString() == feedTypeDesc) {
                    builders += m to null
                } else if (!AccessFlags.STATIC.isSet(m.accessFlags)) {
                    val code = m.implementation!!.instructions.toList()
                    val traceIdx = code.indexOfFirst { it.fbStringRef() == marker }
                    val reads = code.indices.filter { idx ->
                        idx < traceIdx &&
                            code[idx].opcode == Opcode.IGET_OBJECT &&
                            ((code[idx] as ReferenceInstruction).reference as? FieldReference)?.let { f ->
                                f.definingClass == m.definingClass && f.type == feedTypeDesc
                            } == true
                    }
                    if (reads.size == 1 && (reads.single() + 1) !in fbBranchTargets(code)) {
                        builders += m to reads.single()
                    }
                }
            }
        }

        val (target, fieldReadIdx) = builders.singleOrNull()
            ?: throw PatchException("Facebook Following Feed: Expected 1 setPagedNewsfeedParams builder, found ${builders.size}.")

        val mut = findMutableFbMethod(target)
        if (fieldReadIdx != null) {
            val reg = (mut.getInstruction(fieldReadIdx) as OneRegisterInstruction).registerA
            mut.addInstructions(
                fieldReadIdx + 1,
                """
                    invoke-static/range { v$reg .. v$reg }, $SUPERSET_HOOKS_CLASS->rewriteHomeFeedType(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$reg
                    check-cast v$reg, $feedTypeDesc
                """.trimIndent(),
            )
        } else {
            if (mut.fbLocalRegisterCount() < 1) {
                throw PatchException("Facebook Following Feed: Builder method lacks 1 local register.")
            }
            val pReg = mut.fbParamRegisterName(1)
            mut.addInstructions(
                0,
                """
                    move-object/from16 v0, $pReg
                    invoke-static { v0 }, $SUPERSET_HOOKS_CLASS->rewriteHomeFeedType(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v0
                    check-cast v0, $feedTypeDesc
                    move-object/from16 $pReg, v0
                """.trimIndent(),
            )
        }

        markFacebookFeatureApplied(FacebookFeatureId.FOLLOWING_FEED_HOME)
    }
}

// ==================== 2. Hide Seen Posts ====================

@Suppress("unused")
val facebookHideSeenPostsPatch = patch(
    name = "Hide seen posts",
    description = "Remembers scrolled-past posts locally for 7 days via ViewportLoggingHandler's dwell gate and drops them on News Feed reloads (opt-in).",
    default = false,
) {
    category(CATEGORY_FEED_AI)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookFeedFunnelHooked()

        val seenTrace = "VPVDLOGGING.ViewportLoggingHandler.persistSeenState"
        val dwellTrace = "VPVDLOGGING.ViewportLoggingHandler.logFeedUnitDurationInternal"

        val seenMethods = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.name == "persistSeenState" &&
                    !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "V" &&
                    m.parameterTypes.size == 2 &&
                    m.implementation != null &&
                    methodContainsString(m, seenTrace) &&
                    m.implementation!!.instructions.any { i ->
                        val ref = i.fbMethodRef()
                        ref != null && ref.name == "getCacheId" && ref.returnType == "Ljava/lang/String;" && ref.parameterTypes.isEmpty()
                    }
                ) {
                    seenMethods += m
                }
            }
        }
        val seenMethod = seenMethods.singleOrNull()
            ?: throw PatchException("Facebook Hide Seen Posts: Expected 1 persistSeenState method, found ${seenMethods.size}.")
        val seenParams = seenMethod.parameterTypes.map { it.toString() }
        if (seenParams[0] != "Lcom/facebook/auth/usersession/FbUserSession;") {
            throw PatchException("Facebook Hide Seen Posts: Unexpected persistSeenState param[0]=${seenParams[0]} (expected FbUserSession).")
        }

        val runners = mutableListOf<Triple<Method, Int, Int>>() // runner, injectIdx, unitReg
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.name != "run" || m.returnType != "V" || m.parameterTypes.isNotEmpty() || m.implementation == null) continue
                if (!methodContainsString(m, dwellTrace)) continue
                val code = m.implementation!!.instructions.toList()
                val callIdx = code.indexOfFirst { i ->
                    val ref = i.fbMethodRef()
                    i.opcode == Opcode.INVOKE_VIRTUAL &&
                        ref != null &&
                        ref.definingClass == seenMethod.definingClass &&
                        ref.name == seenMethod.name &&
                        ref.parameterTypes.map { it.toString() } == seenParams
                }
                if (callIdx < 2) continue
                val invoke = code[callIdx] as? FiveRegisterInstruction ?: continue
                if (invoke.registerCount != 3) continue
                val unitReg = invoke.registerE
                val checkIdx = (callIdx - 1 downTo 1).firstOrNull { code[it].opcode == Opcode.IF_LTZ } ?: continue
                if (code[checkIdx - 1].opcode != Opcode.CMP_LONG) continue
                // Inject directly at callIdx where unitReg is guaranteed initialized as argument 2 to persistSeenState.
                if (callIdx in fbBranchTargets(code)) continue
                runners += Triple(m, callIdx, unitReg)
            }
        }
        val (runner, injectIdx, unitReg) = runners.singleOrNull()
            ?: throw PatchException("Facebook Hide Seen Posts: Expected 1 dwell runner calling persistSeenState, found ${runners.size}.")

        val mutRunner = findMutableFbMethod(runner)
        mutRunner.addInstructions(
            injectIdx,
            "invoke-static/range { v$unitReg .. v$unitReg }, $SUPERSET_HOOKS_CLASS->markFeedUnitSeen(Ljava/lang/Object;)V",
        )

        markFacebookFeatureApplied(FacebookFeatureId.HIDE_SEEN_POSTS)
    }
}

// ==================== 3. Keep Post Dates ====================

@Suppress("unused")
val facebookKeepPostDatesPatch = patch(
    name = "Keep post dates",
    description = "Disables Facebook's rotating subtitle experiment under poster names so post dates stay consistently visible instead of turning blank.",
    default = true,
) {
    category(CATEGORY_FEED_AI)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val logKey = "in_cycling_experiment"
        val countKey = "subtitle_cycling_text_count"
        val matches = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation != null && methodContainsString(m, logKey) && methodContainsString(m, countKey)) {
                    matches += m
                }
            }
        }
        val target = matches.singleOrNull()
            ?: throw PatchException("Facebook Keep Post Dates: Expected 1 cycling subtitle method, found ${matches.size}.")
        val mut = findMutableFbMethod(target)
        val code = mut.instructions.toList()
        val logIdx = code.indices.singleOrNull { code[it].fbStringRef() == logKey }
            ?: throw PatchException("Facebook Keep Post Dates: Expected 1 load of $logKey.")
        val moveRes = code.getOrNull(logIdx - 1)
        if (moveRes?.opcode != Opcode.MOVE_RESULT) {
            throw PatchException("Facebook Keep Post Dates: Expected move-result immediately before $logKey.")
        }
        val reg = (moveRes as OneRegisterInstruction).registerA
        // Replace const-string at logIdx safely so any control-flow jump targeting logIdx enters our hook first!
        mut.replaceInstruction(
            logIdx,
            "invoke-static/range { v$reg .. v$reg }, $SUPERSET_HOOKS_CLASS->keepPostDateSubtitle(Z)Z",
        )
        mut.addInstructions(
            logIdx + 1,
            """
                move-result v$reg
                const-string v${(code[logIdx] as OneRegisterInstruction).registerA}, "$logKey"
            """.trimIndent(),
        )
        markFacebookFeatureApplied(FacebookFeatureId.KEEP_POST_DATES)
    }
}

// ==================== 4. Hide Meta AI Comment Summaries ====================

@Suppress("unused")
val facebookHideMetaAiCommentSummariesPatch = patch(
    name = "Hide Meta AI comment summaries",
    description = "Removes Meta AI comment summaries from the top of comment sheets and inline below posts via plugin socket filtering.",
    default = true,
) {
    category(CATEGORY_FEED_AI)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val sheetSocket = "CommentFlyoutTopContentSocket"
        val postSocket = "FeedStoryBelowUFIFooterSocket"
        val sheetDeepDive =
            "com.facebook.feedback.comments.plugins.flyouttopcontent.genaideepdiveandcommentsummary.GenAIDeepDiveAndCommentSummaryFlyoutTopContentPlugin"
        val sheetSummary =
            "com.facebook.feedback.comments.plugins.flyouttopcontent.genaicommentsummary.GenAICommentSummaryFlyoutTopContentPlugin"
        val postSummary =
            "com.facebook.feed.plugins.belowufifooter.impl.inlinecommentsummarywithgenai.InlineCommentSummaryWithGenAIPlugin"

        fun switchKeys(m: Method): List<Set<Int>> =
            m.implementation?.instructions?.toList().orEmpty()
                .filterIsInstance<SwitchPayload>()
                .map { p -> p.switchElements.map { it.key }.toSet() }

        fun findSocket(socketName: String, primaryPlugin: String, extraPlugin: String? = null): Pair<Method, Method> {
            val tables = mutableListOf<Method>()
            val socketMethods = mutableListOf<Method>()
            classDefForEach { cd ->
                if (isClassDefFromZaxor(cd)) return@classDefForEach
                for (m in cd.methods) {
                    val impl = m.implementation ?: continue
                    if (AccessFlags.STATIC.isSet(m.accessFlags) &&
                        m.returnType == "Ljava/lang/String;" &&
                        m.parameterTypes.map { it.toString() } == listOf("I") &&
                        methodContainsString(m, primaryPlugin) &&
                        (extraPlugin == null || methodContainsString(m, extraPlugin))
                    ) {
                        val first = impl.instructions.firstOrNull()
                        if (first != null &&
                            (first.opcode == Opcode.PACKED_SWITCH || first.opcode == Opcode.SPARSE_SWITCH) &&
                            (first as OneRegisterInstruction).registerA == impl.registerCount - 1
                        ) {
                            tables += m
                        }
                    }
                    if (methodContainsString(m, socketName)) {
                        socketMethods += m
                    }
                }
            }
            val table = tables.distinctBy { it.fbDescriptor() }.singleOrNull()
                ?: throw PatchException("Facebook Meta AI Summaries: Expected 1 name table for $primaryPlugin, found ${tables.size}.")
            val tableDesc = table.fbDescriptor()
            val owner = classDefByOrNull(table.definingClass)
                ?: throw PatchException("Facebook Meta AI Summaries: Missing table owner ${table.definingClass}.")
            val keys = switchKeys(table).singleOrNull()
                ?: throw PatchException("Facebook Meta AI Summaries: Expected 1 switch payload in $tableDesc.")

            val callers = socketMethods.filter { sm ->
                sm.implementation?.instructions?.any { it.fbMethodRef()?.fbDescriptor() == tableDesc } == true
            }
            val calledOnOwner = callers.flatMap { sm ->
                sm.implementation?.instructions?.toList().orEmpty().mapNotNull { it.fbMethodRef() }
                    .filter { it.definingClass == owner.type }
                    .map { it.fbDescriptor() }
            }.toSet()

            val check = owner.methods.singleOrNull { m ->
                AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "Z" &&
                    m.parameterTypes.lastOrNull()?.toString() == "I" &&
                    m.fbDescriptor() in calledOnOwner &&
                    keys in switchKeys(m)
            } ?: throw PatchException("Facebook Meta AI Summaries: Expected 1 plugin check for $socketName.")
            return table to check
        }

        val (sheetTable, sheetCheck) = findSocket(sheetSocket, sheetDeepDive, sheetSummary)
        val (postTable, postCheck) = findSocket(postSocket, postSummary)
        if (sheetCheck.fbDescriptor() == postCheck.fbDescriptor()) {
            throw PatchException("Facebook Meta AI Summaries: Both sockets resolved to identical check method.")
        }

        for ((table, check) in listOf(sheetTable to sheetCheck, postTable to postCheck)) {
            val mut = findMutableFbMethod(check)
            if (mut.fbLocalRegisterCount() < 1) {
                throw PatchException("Facebook Meta AI Summaries: Check ${mut.fbDescriptor()} lacks 1 local register.")
            }
            val numReg = mut.implementation!!.registerCount - 1
            val first = mut.getInstruction(0)
            mut.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { v$numReg .. v$numReg }, ${table.fbDescriptor()}
                    move-result-object v0
                    invoke-static { v0 }, $SUPERSET_HOOKS_CLASS->hideMetaAiCommentSummary(Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :zaxor_ai_sum_keep
                    const/4 v0, 0x0
                    return v0
                """.trimIndent(),
                ExternalLabel("zaxor_ai_sum_keep", first),
            )
        }

        markFacebookFeatureApplied(FacebookFeatureId.HIDE_META_AI_COMMENT_SUMMARIES)
    }
}

// ==================== 5. Hide Carrier Data Banners ====================

@Suppress("unused")
val facebookHideCarrierBannersPatch = patch(
    name = "Hide carrier data banners",
    description = "Hides Facebook Flex carrier Data mode and Free mode banners at the top of the feed (opt-in).",
    default = false,
) {
    category(CATEGORY_FEED_AI)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val switcherStart = "maybe_show_dialtone_manual_switcher_start"
        val switcherEnd = "maybe_show_dialtone_manual_switcher_end"
        val notEnabled = "on_autoflex_banner_not_enabled"
        val sessionDesc = "Lcom/facebook/auth/usersession/FbUserSession;"

        val matches = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.returnType == "V" && m.implementation != null &&
                    methodContainsString(m, switcherStart) &&
                    methodContainsString(m, switcherEnd)
                ) {
                    matches += m
                }
            }
        }
        val target = matches.singleOrNull()
            ?: throw PatchException("Facebook Hide Carrier Banners: Expected 1 Dialtone banner method, found ${matches.size}.")
        val owner = target.definingClass
        val code = target.implementation!!.instructions.toList()
        val loggedIdx = code.indexOfFirst { it.fbStringRef() == notEnabled }
        if (loggedIdx < 1) {
            throw PatchException("Facebook Hide Carrier Banners: Missing $notEnabled log.")
        }
        val hideCall = code[loggedIdx - 1]
        val hideRef = hideCall.fbMethodRef()
        if (hideCall.opcode != Opcode.INVOKE_VIRTUAL || hideRef == null ||
            hideRef.definingClass != owner || hideRef.parameterTypes.isNotEmpty() || hideRef.returnType != "V"
        ) {
            throw PatchException("Facebook Hide Carrier Banners: Unexpected hide call before $notEnabled.")
        }
        val mgrReg = (hideCall as FiveRegisterInstruction).registerC
        val keyReadIdx = code.indices.firstOrNull { idx ->
            val read = code[idx]
            val field = (read as? ReferenceInstruction)?.reference as? FieldReference
            val next = code.getOrNull(idx + 1)
            val callee = next?.fbMethodRef()
            read.opcode == Opcode.IGET_OBJECT &&
                field != null && field.definingClass == owner && field.type == "Ljava/lang/String;" &&
                (read as TwoRegisterInstruction).registerB == mgrReg &&
                next?.opcode == Opcode.INVOKE_STATIC && callee != null && callee.definingClass == owner &&
                callee.returnType == "V" && callee.parameterTypes.size == 4 &&
                callee.parameterTypes[0].toString() == sessionDesc &&
                callee.parameterTypes[2].toString() == owner &&
                callee.parameterTypes[3].toString() == "Ljava/lang/String;" &&
                (next as? FiveRegisterInstruction)?.registerF == read.registerA
        } ?: throw PatchException("Facebook Hide Carrier Banners: Key field read before banner show not found.")

        val keyRead = code[keyReadIdx] as TwoRegisterInstruction
        val keyField = (code[keyReadIdx] as ReferenceInstruction).reference as FieldReference
        val keyReg = keyRead.registerA
        val retIdx = code.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        val exitIdx = retIdx - 1
        if (retIdx < 1 || code[exitIdx].opcode != Opcode.MONITOR_EXIT ||
            (code[exitIdx] as OneRegisterInstruction).registerA != mgrReg
        ) {
            throw PatchException("Facebook Hide Carrier Banners: Expected monitor-exit before return-void.")
        }

        val mut = findMutableFbMethod(target)
        mut.addInstructionsWithLabels(
            keyReadIdx + 1,
            """
                invoke-static/range { v$keyReg .. v$keyReg }, $SUPERSET_HOOKS_CLASS->hideCarrierBanner(Ljava/lang/String;)Z
                move-result v$keyReg
                if-eqz v$keyReg, :zaxor_carrier_keep
                invoke-virtual/range { v$mgrReg .. v$mgrReg }, $hideRef
                goto :zaxor_carrier_exit
                :zaxor_carrier_keep
                iget-object v$keyReg, v$mgrReg, $keyField
            """.trimIndent(),
            ExternalLabel("zaxor_carrier_exit", mut.getInstruction(exitIdx)),
        )

        markFacebookFeatureApplied(FacebookFeatureId.HIDE_CARRIER_BANNERS)
    }
}

// ==================== 6. Hide Reel Interest Prompts ====================

@Suppress("unused")
val facebookHideReelInterestPromptsPatch = patch(
    name = "Hide reel interest prompts",
    description = "Suppresses 'Are you interested in this reel?' overlay bumper prompts interrupting Reels playback.",
    default = true,
) {
    category(CATEGORY_FEED_AI)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val interestPrompt = "INTERESTED_OR_NOT_INTERESTED_BUMPER"
        val tuneAlgo = "TUNE_YOUR_ALGORITHM"

        val enums = mutableListOf<ClassDef>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            if (cd.superclass == "Ljava/lang/Enum;" && cd.methods.any {
                    it.name == "<clinit>" && methodContainsString(it, interestPrompt) && methodContainsString(it, tuneAlgo)
                }
            ) {
                enums += cd
            }
        }
        val overlayEnum = enums.singleOrNull()
            ?: throw PatchException("Facebook Hide Reel Prompts: Expected 1 Reels overlay enum, found ${enums.size}.")
        val promptConst = fbEnumConstantRef(overlayEnum, interestPrompt)
            ?: throw PatchException("Facebook Hide Reel Prompts: Missing $interestPrompt constant on ${overlayEnum.type}.")
        val promptConstStr = promptConst.toString()

        val checks = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.returnType != "Z" || m.parameterTypes.isEmpty() || m.implementation == null) continue
                val reelType = m.parameterTypes.first().toString()
                val code = m.implementation!!.instructions.toList()
                val hit = code.indices.any { idx ->
                    val load = code[idx]
                    if (load.opcode != Opcode.SGET_OBJECT) return@any false
                    val ref = (load as ReferenceInstruction).reference as? FieldReference ?: return@any false
                    if (ref.toString() != promptConstStr) return@any false
                    val next = code.getOrNull(idx + 1) ?: return@any false
                    val call = next.fbMethodRef() ?: return@any false
                    next.opcode.name.startsWith("invoke") &&
                        call.returnType == "Z" &&
                        call.parameterTypes.map { it.toString() } == listOf(ref.type, reelType)
                }
                if (hit) checks += m
            }
        }
        val check = checks.singleOrNull()
            ?: throw PatchException("Facebook Hide Reel Prompts: Expected 1 prompt check method, found ${checks.size}.")

        val mut = findMutableFbMethod(check)
        val insns = mut.instructions.toList()
        val rets = insns.withIndex().filter { (_, i) -> i.opcode == Opcode.RETURN }
        if (rets.isEmpty()) {
            throw PatchException("Facebook Hide Reel Prompts: Check method has no boolean returns.")
        }
        for ((idx, insn) in rets.asReversed()) {
            val reg = (insn as OneRegisterInstruction).registerA
            mut.replaceInstruction(
                idx,
                "invoke-static/range { v$reg .. v$reg }, $SUPERSET_HOOKS_CLASS->keepReelInterestPrompt(Z)Z",
            )
            mut.addInstructions(
                idx + 1,
                """
                    move-result v$reg
                    return v$reg
                """.trimIndent(),
            )
        }

        markFacebookFeatureApplied(FacebookFeatureId.HIDE_REEL_INTEREST_PROMPTS)
    }
}
