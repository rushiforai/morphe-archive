// patches/src/main/kotlin/app/zaxor/patches/facebook/privacy/FacebookPrivacySupersetPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 7 Wave M Privacy & Anti-Tracking Superset patches for Facebook X0R
// Adapted from SysAdminDoc/HushFacebook (GPL-3.0) with zero hardcoded Redex class names.

package app.zaxor.patches.facebook.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.facebook.settings.facebookSettingsMenuPatch
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_PRIVACY
import app.zaxor.patches.facebook.shared.FacebookConstants.COMPATIBILITY_FACEBOOK
import app.zaxor.patches.facebook.shared.FacebookConstants.SUPERSET_HOOKS_CLASS
import app.zaxor.patches.facebook.shared.FacebookFeatureId
import app.zaxor.patches.facebook.shared.ensureFacebookAnalyticsEventsHooked
import app.zaxor.patches.facebook.shared.fbBranchTargets
import app.zaxor.patches.facebook.shared.fbCallRegisters
import app.zaxor.patches.facebook.shared.fbDescriptor
import app.zaxor.patches.facebook.shared.fbFindFreeLocalAt
import app.zaxor.patches.facebook.shared.fbLocalRegisterCount
import app.zaxor.patches.facebook.shared.fbMethodRef
import app.zaxor.patches.facebook.shared.fbRedexOriginalName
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
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val MAILBOX_FEATURE_DESC = "Lcom/facebook/msys/mca/MailboxFeature;"

// ==================== 1. Hide Chat Read Receipts ====================

@Suppress("unused")
val facebookHideChatReadReceiptsPatch = patch(
    name = "Hide chat read receipts",
    description = "Prevents in-app Facebook chats from sending Mailbox markAsReadThreadWithThreadIdentifier receipts while returning a valid future.",
    default = false,
) {
    category(CATEGORY_PRIVACY)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val markReadMarker = "markAsReadThreadWithThreadIdentifier"
        val found = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags) || !m.returnType.startsWith("L")) continue
                if (m.parameterTypes.map { it.toString() } != listOf("Ljava/lang/Number;", "Ljava/lang/String;", "Ljava/lang/String;")) {
                    continue
                }
                val code = m.implementation?.instructions ?: continue
                val hasMarker = code.any { it.fbStringRef() == markReadMarker }
                val readsMailbox = code.any {
                    ((it as? ReferenceInstruction)?.reference as? FieldReference)?.definingClass == MAILBOX_FEATURE_DESC
                }
                if (hasMarker && readsMailbox) found += m
            }
        }
        val target = found.singleOrNull()
            ?: throw PatchException("Facebook Hide Chat Read Receipts: Expected 1 Mailbox mark-read method, found ${found.size}.")

        val mut = findMutableFbMethod(target)
        val code = mut.implementation!!.instructions.toList()
        val rets = code.filter { it.opcode == Opcode.RETURN_OBJECT }
        val futureReg = (rets.singleOrNull() as? OneRegisterInstruction)?.registerA
            ?: throw PatchException("Facebook Hide Chat Read Receipts: Expected 1 return-object, found ${rets.size}.")

        val made = code.indexOfFirst {
            (it.opcode == Opcode.MOVE_RESULT_OBJECT || it.opcode == Opcode.NEW_INSTANCE) &&
                (it as OneRegisterInstruction).registerA == futureReg
        }
        if (made < 0) {
            throw PatchException("Facebook Hide Chat Read Receipts: Never initializes future register v$futureReg.")
        }
        val readyIdx = if (code[made].opcode == Opcode.NEW_INSTANCE) {
            val newType = ((code[made] as ReferenceInstruction).reference as TypeReference).type
            if (newType != mut.returnType) {
                throw PatchException("Facebook Hide Chat Read Receipts: Unexpected new-instance type $newType.")
            }
            val after = code.drop(made + 1)
            val initOff = after.indexOfFirst { insn ->
                val ref = insn.fbMethodRef()
                val recv = when (insn) {
                    is FiveRegisterInstruction -> insn.registerC
                    is RegisterRangeInstruction -> insn.startRegister
                    else -> null
                }
                (insn.opcode == Opcode.INVOKE_DIRECT || insn.opcode == Opcode.INVOKE_DIRECT_RANGE) &&
                    ref?.name == "<init>" && ref.definingClass == mut.returnType && recv == futureReg
            }
            if (initOff < 0) {
                throw PatchException("Facebook Hide Chat Read Receipts: Missing <init> for new future.")
            }
            made + 1 + initOff + 1
        } else {
            val makerRet = code.getOrNull(made - 1)?.fbMethodRef()?.returnType
            if (makerRet != mut.returnType) {
                throw PatchException("Facebook Hide Chat Read Receipts: Future producer returns $makerRet != ${mut.returnType}.")
            }
            made + 1
        }

        val scratch = mut.fbFindFreeLocalAt(readyIdx, highest = 255)
            ?: throw PatchException("Facebook Hide Chat Read Receipts: No free local register at index $readyIdx.")
        val afterReady = mut.getInstruction(readyIdx)
        mut.addInstructionsWithLabels(
            readyIdx,
            """
                invoke-static { }, $SUPERSET_HOOKS_CLASS->holdChatReadReceipt()Z
                move-result v$scratch
                if-eqz v$scratch, :zaxor_read_send
                return-object v$futureReg
            """.trimIndent(),
            ExternalLabel("zaxor_read_send", afterReady),
        )

        markFacebookFeatureApplied(FacebookFeatureId.HIDE_CHAT_READ_RECEIPTS)
    }
}

// ==================== 2. Hide Typing Indicator ====================

@Suppress("unused")
val facebookHideTypingIndicatorPatch = patch(
    name = "Hide typing indicator",
    description = "Hides typing indicators in in-app Facebook chats and comment boxes via Mailbox setter and Redex-annotated typing runnables.",
    default = false,
) {
    category(CATEGORY_PRIVACY)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val mailboxTyping = "setTypingIndicatorForThreadWithThreadIdentifier"
        val chatRunnableName = "ConversationTypingContext\$sendActiveStateRunnable\$1"
        val commentRunnableName = "CommentTypingContext\$sendActiveStateRunnable\$1"
        val targetRunnableNames = setOf(chatRunnableName, commentRunnableName)

        val setters = mutableListOf<Method>()
        val runnables = mutableMapOf<String, MutableList<ClassDef>>()

        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            val orig = fbRedexOriginalName(cd)
            if (orig in targetRunnableNames) {
                runnables.getOrPut(orig!!) { mutableListOf() } += cd
                return@classDefForEach
            }
            for (m in cd.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags)) continue
                if (m.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;", "Z")) continue
                val code = m.implementation?.instructions ?: continue
                if (code.any { it.fbStringRef() == mailboxTyping } &&
                    code.any { ((it as? ReferenceInstruction)?.reference as? FieldReference)?.definingClass == MAILBOX_FEATURE_DESC }
                ) {
                    setters += m
                }
            }
        }

        val setter = setters.singleOrNull()
            ?: throw PatchException("Facebook Hide Typing Indicator: Expected 1 Mailbox typing setter, found ${setters.size}.")
        val mutSetter = findMutableFbMethod(setter)
        val flagReg = mutSetter.implementation!!.registerCount - 1
        mutSetter.addInstructions(
            0,
            """
                invoke-static/range { v$flagReg .. v$flagReg }, $SUPERSET_HOOKS_CLASS->filterChatTypingState(Z)Z
                move-result v$flagReg
            """.trimIndent(),
        )

        for (origName in listOf(chatRunnableName, commentRunnableName)) {
            val cd = runnables[origName].orEmpty().singleOrNull()
                ?: throw PatchException("Facebook Hide Typing Indicator: Expected 1 class for $origName, found ${runnables[origName]?.size ?: 0}.")
            val run = cd.methods.singleOrNull {
                it.name == "run" && it.returnType == "V" && it.parameterTypes.isEmpty() && it.implementation != null
            } ?: throw PatchException("Facebook Hide Typing Indicator: Missing run()V on ${cd.type}.")
            val mutRun = findMutableFbMethod(run)
            if (mutRun.fbLocalRegisterCount() < 1) {
                throw PatchException("Facebook Hide Typing Indicator: ${mutRun.fbDescriptor()} lacks 1 local register.")
            }
            val first = mutRun.getInstruction(0)
            mutRun.addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $SUPERSET_HOOKS_CLASS->holdTypingRunnable()Z
                    move-result v0
                    if-eqz v0, :zaxor_typing_send
                    return-void
                """.trimIndent(),
                ExternalLabel("zaxor_typing_send", first),
            )
        }

        markFacebookFeatureApplied(FacebookFeatureId.HIDE_TYPING_INDICATOR)
    }
}

// ==================== 3. Don't Save Search History ====================

@Suppress("unused")
val facebookDontSaveSearchHistoryPatch = patch(
    name = "Don't save search history",
    description = "Prevents Facebook from saving typed queries and opened profile visits to your search history and Recent list.",
    default = false,
) {
    category(CATEGORY_PRIVACY)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookAnalyticsEventsHooked()

        val marker = "FB4ASearchTypeaheadAddRecentSearch"
        val mapPut = "Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"
        val absMapPut = "Ljava/util/AbstractMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"

        val saves = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation != null &&
                    m.returnType == "Ljava/lang/String;" &&
                    m.parameterTypes.size >= 2 &&
                    m.parameterTypes.takeLast(2).map { it.toString() } == listOf("Z", "Z") &&
                    methodContainsString(m, marker)
                ) {
                    saves += m
                }
            }
        }
        val save = saves.distinctBy { it.fbDescriptor() }.singleOrNull()
            ?: throw PatchException("Facebook Don't Save Search History: Expected 1 recent-search saver, found ${saves.size}.")

        val types = save.parameterTypes.map { it.toString() }
        val impl = save.implementation!!
        val totalParamWords = types.sumOf { if (it == "J" || it == "D") 2 else 1 }
        val skipReg = impl.registerCount - totalParamWords + types.dropLast(2).sumOf { if (it == "J" || it == "D") 2 else 1 }
        val code = impl.instructions.toList()
        if (code.none { it.opcode == Opcode.IF_NEZ && (it as OneRegisterInstruction).registerA == skipReg }) {
            throw PatchException("Facebook Don't Save Search History: ${save.fbDescriptor()} never tests skip flag v$skipReg.")
        }

        // Optional in-memory Recent map put hook
        val landings = fbBranchTargets(code)
        val mapPuts = code.indices.filter { idx ->
            val put = code[idx]
            val refStr = (put as? ReferenceInstruction)?.reference?.toString()
            val expectedFieldType = when {
                (put.opcode == Opcode.INVOKE_INTERFACE || put.opcode == Opcode.INVOKE_INTERFACE_RANGE) && refStr == mapPut -> "Ljava/util/Map;"
                (put.opcode == Opcode.INVOKE_VIRTUAL || put.opcode == Opcode.INVOKE_VIRTUAL_RANGE) && refStr == absMapPut -> "Ljava/util/EnumMap;"
                else -> null
            } ?: return@filter false
            if (code.getOrNull(idx + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT) return@filter false
            val regs = put.fbCallRegisters()
            if (regs.size != 3) return@filter false
            val mapReg = regs[0]
            val loadIdx = (idx - 1 downTo maxOf(0, idx - 4)).firstOrNull { before ->
                val insn = code[before]
                val targetReg = (insn as? OneRegisterInstruction)?.registerA
                insn.opcode.setsRegister() && targetReg != null &&
                    (targetReg == mapReg || (insn.opcode.setsWideRegister() && targetReg + 1 == mapReg))
            } ?: return@filter false
            if ((loadIdx + 1..idx).any { it in landings }) return@filter false
            val field = (code[loadIdx] as? ReferenceInstruction)?.reference as? FieldReference
            code[loadIdx].opcode == Opcode.IGET_OBJECT &&
                field != null && field.definingClass == save.definingClass && field.type == expectedFieldType
        }

        val mut = findMutableFbMethod(save)
        mapPuts.singleOrNull()?.let { putIdx ->
            val insn = mut.getInstruction(putIdx)
            val regs = insn.fbCallRegisters()
            val call = if (insn is RegisterRangeInstruction) {
                "invoke-static/range { v${regs.first()} .. v${regs.last()} }"
            } else {
                "invoke-static { ${regs.joinToString(", ") { "v$it" }} }"
            }
            mut.replaceInstruction(
                putIdx,
                "$call, $SUPERSET_HOOKS_CLASS->putRecentSearch(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)V",
            )
        }
        mut.addInstructions(
            0,
            """
                invoke-static/range { v$skipReg .. v$skipReg }, $SUPERSET_HOOKS_CLASS->skipSaveSearch(Z)Z
                move-result v$skipReg
            """.trimIndent(),
        )

        markFacebookFeatureApplied(FacebookFeatureId.DONT_SAVE_SEARCH_HISTORY)
    }
}

// ==================== 4. Don't Send Reel Watch History ====================

@Suppress("unused")
val facebookDontSendReelWatchHistoryPatch = patch(
    name = "Don't send reel watch history",
    description = "Blocks FbShortsSeenStateMutation, SfdVideoPositionWatchedMutation, view-time beacons, and media_playback_compound Falco events.",
    default = false,
) {
    category(CATEGORY_PRIVACY)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookAnalyticsEventsHooked()

        val seenMutation = "FbShortsSeenStateMutation"
        val videoIds = "video_ids"
        val seenSendRedex = "FbShortsSeenStateMutationHelper\$sendFbShortsSeenStateMutation\$1"
        val execDesc = "Ljava/util/concurrent/Executor;"
        val runDesc = "Ljava/lang/Runnable;"

        fun Instruction.isExecutorExecute(): Boolean {
            if (opcode != Opcode.INVOKE_INTERFACE && opcode != Opcode.INVOKE_INTERFACE_RANGE) return false
            val ref = fbMethodRef() ?: return false
            return ref.definingClass == execDesc && ref.name == "execute" && ref.returnType == "V" &&
                ref.parameterTypes.map { it.toString() } == listOf(runDesc)
        }

        val seenPoints = mutableListOf<Pair<Method, Int>>()
        val posSenders = mutableListOf<Method>()
        val viewTimeSenders = mutableListOf<Method>()

        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                val impl = m.implementation ?: continue
                if (m.returnType == "V" && AccessFlags.STATIC.isSet(m.accessFlags)) {
                    if (methodContainsString(m, "SfdVideoPositionWatchedMutation") && methodContainsString(m, "position_ms")) {
                        posSenders += m
                    }
                    if (methodContainsString(m, "client_vdd_position") && methodContainsString(m, "vvt")) {
                        viewTimeSenders += m
                    }
                }
                if (m.returnType == "V" && !AccessFlags.STATIC.isSet(m.accessFlags) && methodContainsString(m, seenMutation)) {
                    val code = impl.instructions.toList()
                    val namedIdx = code.indices.singleOrNull { code[it].fbStringRef() == seenMutation } ?: continue
                    val fillsVideoIds = methodContainsString(m, videoIds) || (0 until namedIdx).any { idx ->
                        val insn = code[idx]
                        if (insn.opcode != Opcode.INVOKE_DIRECT && insn.opcode != Opcode.INVOKE_DIRECT_RANGE) return@any false
                        val ref = insn.fbMethodRef() ?: return@any false
                        if (ref.name != "<init>") return@any false
                        val p = ref.parameterTypes.map { it.toString() }
                        val ctor = classDefByOrNull(ref.definingClass)?.methods?.singleOrNull {
                            it.name == "<init>" && it.parameterTypes.map { t -> t.toString() } == p
                        } ?: return@any false
                        methodContainsString(ctor, videoIds)
                    }
                    if (!fillsVideoIds) continue
                    val sendIdx = code.indices.singleOrNull { code[it].isExecutorExecute() } ?: continue
                    if (sendIdx < namedIdx) continue
                    val runnableReg = code[sendIdx].fbCallRegisters().getOrNull(1) ?: continue
                    val originIdx = (sendIdx - 1 downTo 0).firstOrNull { idx ->
                        code[idx].opcode == Opcode.NEW_INSTANCE && (code[idx] as OneRegisterInstruction).registerA == runnableReg
                    } ?: continue
                    val senderType = ((code[originIdx] as ReferenceInstruction).reference as TypeReference).type
                    val senderClass = classDefByOrNull(senderType) ?: continue
                    if (fbRedexOriginalName(senderClass) == seenSendRedex &&
                        senderClass.interfaces.any { it.toString() == runDesc }
                    ) {
                        seenPoints += m to sendIdx
                    }
                }
            }
        }

        val (flushMethod, execIdx) = seenPoints.singleOrNull()
            ?: throw PatchException("Facebook Reel Watch History: Expected 1 FbShortsSeenStateMutation execute site, found ${seenPoints.size}.")
        val posSender = posSenders.singleOrNull()
            ?: throw PatchException("Facebook Reel Watch History: Expected 1 SfdVideoPositionWatchedMutation sender, found ${posSenders.size}.")
        val viewSender = viewTimeSenders.singleOrNull()
            ?: throw PatchException("Facebook Reel Watch History: Expected 1 client_vdd_position sender, found ${viewTimeSenders.size}.")

        val mutFlush = findMutableFbMethod(flushMethod)
        val execInsn = mutFlush.getInstruction(execIdx)
        val regs = execInsn.fbCallRegisters()
        val invoke = if (execInsn is RegisterRangeInstruction) {
            "invoke-static/range { v${regs[0]} .. v${regs[1]} }"
        } else {
            "invoke-static { v${regs[0]}, v${regs[1]} }"
        }
        mutFlush.replaceInstruction(
            execIdx,
            "$invoke, $SUPERSET_HOOKS_CLASS->executeSeenStateSend($execDesc$runDesc)V",
        )

        for ((sender, hookName) in listOf(
            posSender to "holdReelWatchPosition",
            viewSender to "holdReelViewTime",
        )) {
            val mut = findMutableFbMethod(sender)
            if (mut.fbLocalRegisterCount() < 1) {
                throw PatchException("Facebook Reel Watch History: ${mut.fbDescriptor()} lacks 1 local register.")
            }
            val first = mut.getInstruction(0)
            mut.addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $SUPERSET_HOOKS_CLASS->$hookName()Z
                    move-result v0
                    if-eqz v0, :zaxor_reel_send
                    return-void
                """.trimIndent(),
                ExternalLabel("zaxor_reel_send", first),
            )
        }

        markFacebookFeatureApplied(FacebookFeatureId.DONT_SEND_REEL_WATCH_HISTORY)
    }
}

// ==================== 5. Skip Location Prompts ====================

@Suppress("unused")
val facebookSkipLocationPromptsPatch = patch(
    name = "Skip location prompts",
    description = "Suppresses Facebook's full-screen Location Services promotional interstitial while preserving manual GPS features.",
    default = true,
) {
    category(CATEGORY_PRIVACY)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val expectedParams = listOf(
            "Lcom/facebook/auth/usersession/FbUserSession;",
            "Lcom/facebook/interstitial/triggers/InterstitialTrigger;",
            "Lcom/facebook/quickpromotion/model/QuickPromotionDefinition\$ContextualFilter;",
            "Lcom/facebook/quickpromotion/model/QuickPromotionDefinition;",
        )
        val filters = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (!AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "Z" &&
                    m.implementation != null &&
                    m.parameterTypes.map { it.toString() } == expectedParams &&
                    methodContainsString(m, "location_service") &&
                    methodContainsString(m, "pass_word_change")
                ) {
                    filters += m
                }
            }
        }
        val filter = filters.singleOrNull()
            ?: throw PatchException("Facebook Skip Location Prompts: Expected 1 location promotion filter, found ${filters.size}.")

        val mut = findMutableFbMethod(filter)
        if (mut.fbLocalRegisterCount() < 1) {
            throw PatchException("Facebook Skip Location Prompts: ${mut.fbDescriptor()} lacks 1 local register.")
        }
        val triggerReg = mut.implementation!!.registerCount - 3
        val first = mut.getInstruction(0)
        mut.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { v$triggerReg .. v$triggerReg }, $SUPERSET_HOOKS_CLASS->skipLocationPrompt(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :zaxor_loc_allow
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
            ExternalLabel("zaxor_loc_allow", first),
        )

        markFacebookFeatureApplied(FacebookFeatureId.SKIP_LOCATION_PROMPTS)
    }
}

// ==================== 6. View Stories Anonymously ====================

@Suppress("unused")
val facebookViewStoriesAnonymouslyPatch = patch(
    name = "View stories anonymously",
    description = "Prevents Facebook from sending DirectSeenMutation story-view reports and fb_stories_visit_profile events so you stay off viewers lists.",
    default = false,
) {
    category(CATEGORY_PRIVACY)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookAnalyticsEventsHooked()

        val seenMutation = "DirectSeenMutation"
        val seenRoot = "direct_message_thread_update_seen_state"
        val storyIds = "story_ids_list"
        val setDesc = "Ljava/util/Set;"
        val javaClassDesc = "Ljava/lang/Class;"
        val stringDesc = "Ljava/lang/String;"

        fun makesSeenQuery(m: Method): Boolean {
            val code = m.implementation?.instructions?.toList() ?: return false
            for ((loadIdx, insn) in code.withIndex()) {
                if (insn.fbStringRef() != seenMutation) continue
                val nameReg = (insn as OneRegisterInstruction).registerA
                for (at in loadIdx + 1 until code.size) {
                    val cur = code[at]
                    val ref = cur.fbMethodRef()
                    if ((cur.opcode == Opcode.INVOKE_DIRECT || cur.opcode == Opcode.INVOKE_DIRECT_RANGE) &&
                        ref != null && ref.name == "<init>"
                    ) {
                        val regs = cur.fbCallRegisters()
                        val created = code.subList(0, at).lastOrNull {
                            it.opcode == Opcode.NEW_INSTANCE && (it as OneRegisterInstruction).registerA == regs.firstOrNull()
                        }
                        val params = ref.parameterTypes.map { it.toString() }
                        val firstNonClass = params.indexOfFirst { it != javaClassDesc }
                        if (firstNonClass >= 1 &&
                            params[firstNonClass] == stringDesc &&
                            regs.getOrNull(1 + firstNonClass) == nameReg &&
                            ((created as? ReferenceInstruction)?.reference as? TypeReference)?.type == ref.definingClass
                        ) {
                            return true
                        }
                    }
                    if (cur.opcode.setsRegister()) {
                        val written = (cur as? OneRegisterInstruction)?.registerA
                        if (written == nameReg || (cur.opcode.setsWideRegister() && written != null && written + 1 == nameReg)) {
                            break
                        }
                    }
                }
            }
            return false
        }

        // First see if there's an explicit DirectSeenMutation query class (577–585) or inline builder (586–589+)
        var mutationClass: String? = null
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            if (cd.methods.any { it.name == "<init>" && methodContainsString(it, seenMutation) && methodContainsString(it, seenRoot) }) {
                mutationClass = cd.type
            }
        }

        val senders = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            val builders = cd.methods.filter { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType.startsWith("L") &&
                    m.implementation != null &&
                    methodContainsString(m, storyIds) &&
                    if (mutationClass == null) {
                        makesSeenQuery(m)
                    } else {
                        m.implementation!!.instructions.any {
                            it.opcode == Opcode.NEW_INSTANCE &&
                                ((it as ReferenceInstruction).reference as TypeReference).type == mutationClass
                        }
                    }
            }
            val builder = builders.singleOrNull() ?: return@classDefForEach
            val builderDesc = builder.fbDescriptor()
            val callers = cd.methods.filter { m ->
                m.fbDescriptor() != builderDesc &&
                    m.implementation?.instructions?.count { it.fbMethodRef()?.fbDescriptor() == builderDesc } == 1
            }
            val sender = callers.singleOrNull() ?: return@classDefForEach
            if (sender.returnType == "V" &&
                !AccessFlags.STATIC.isSet(sender.accessFlags) &&
                sender.parameterTypes.any { it.toString() == setDesc }
            ) {
                senders += sender
            }
        }

        val sender = senders.singleOrNull()
            ?: throw PatchException("Facebook View Stories Anonymously: Expected 1 DirectSeenMutation sender, found ${senders.size}.")
        val mut = findMutableFbMethod(sender)
        if (mut.fbLocalRegisterCount() < 1) {
            throw PatchException("Facebook View Stories Anonymously: ${mut.fbDescriptor()} lacks 1 local register.")
        }
        val first = mut.getInstruction(0)
        mut.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $SUPERSET_HOOKS_CLASS->blockStorySeenSend()Z
                move-result v0
                if-eqz v0, :zaxor_story_send
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_story_send", first),
        )

        markFacebookFeatureApplied(FacebookFeatureId.VIEW_STORIES_ANONYMOUSLY)
    }
}

// ==================== 7. Original Quality Chat Media ====================

@Suppress("unused")
val facebookOriginalChatMediaPatch = patch(
    name = "Original quality chat media",
    description = "Sends JPEG photos and videos up to 25 MB in in-app Facebook chats without re-compression via DefaultMediaTranscoder.",
    default = false,
) {
    category(CATEGORY_PRIVACY)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val transcoderDesc = "Lcom/facebook/msys/mci/transcoder/DefaultMediaTranscoder;"
        val imageParams = "Ljava/lang/String;DDLjava/lang/String;Ljava/util/Map;"
        val videoCheckName = "extractMimeTypeAndCheckCanSkipVideoTranscoding"

        val transcoder = classDefByOrNull(transcoderDesc)
            ?: throw PatchException("Facebook Original Chat Media: $transcoderDesc not found.")

        val photoMethod = transcoder.methods.singleOrNull { m ->
            m.name == "transcodeImage" &&
                m.returnType == "[B" &&
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.parameterTypes.joinToString("") { it.toString() } == imageParams &&
                m.implementation != null
        } ?: throw PatchException("Facebook Original Chat Media: transcodeImage not found on $transcoderDesc.")

        val videoMethod = transcoder.methods.singleOrNull { m ->
            val types = m.parameterTypes.map { it.toString() }
            m.name == videoCheckName &&
                m.implementation != null &&
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                types.size == 10 &&
                types[0] == "Ljava/lang/String;" &&
                types[3] == "Landroid/net/Uri;" &&
                types[7] == "J" &&
                types[8] == "I" &&
                types[9] == "I"
        } ?: throw PatchException("Facebook Original Chat Media: $videoCheckName not found on $transcoderDesc.")

        val vCode = videoMethod.implementation!!.instructions.toList()
        val sizeCmpIdx = (9 until vCode.size - 1).filter { c ->
            vCode[c].opcode == Opcode.CMP_LONG &&
                vCode[c + 1].opcode == Opcode.IF_LTZ &&
                vCode[c - 1].opcode == Opcode.ADD_LONG_2ADDR &&
                vCode[c - 2].opcode == Opcode.INT_TO_LONG &&
                vCode[c - 3].opcode == Opcode.MUL_INT_LIT16 &&
                (vCode[c - 3] as? WideLiteralInstruction)?.wideLiteral == 1000L &&
                vCode[c - 4].opcode == Opcode.DIV_LONG_2ADDR &&
                vCode[c - 5].opcode == Opcode.CONST_WIDE_16 &&
                (vCode[c - 5] as? WideLiteralInstruction)?.wideLiteral == 8000L
        }.singleOrNull()
            ?: throw PatchException("Facebook Original Chat Media: Expected 1 video size CMP_LONG check in $videoCheckName.")

        val cmp = vCode[sizeCmpIdx] as ThreeRegisterInstruction
        val resReg = cmp.registerA
        val sizeReg = cmp.registerB
        val branch = vCode[sizeCmpIdx + 1] as OneRegisterInstruction
        if (branch.registerA != resReg || (sizeCmpIdx + 1) in fbBranchTargets(vCode)) {
            throw PatchException("Facebook Original Chat Media: Unexpected IF_LTZ register or branch target after CMP_LONG.")
        }
        if (resReg > 15 || sizeReg + 1 > 15 || resReg == sizeReg || resReg == sizeReg + 1) {
            throw PatchException("Facebook Original Chat Media: Video size check registers out of range.")
        }

        val mutPhoto = findMutableFbMethod(photoMethod)
        if (mutPhoto.fbLocalRegisterCount() < 1) {
            throw PatchException("Facebook Original Chat Media: transcodeImage lacks 1 local register.")
        }
        val firstPhoto = mutPhoto.getInstruction(0)
        mutPhoto.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p1 .. p7 }, $SUPERSET_HOOKS_CLASS->originalChatPhoto($imageParams)[B
                move-result-object v0
                if-eqz v0, :zaxor_chat_photo_stock
                return-object v0
            """.trimIndent(),
            ExternalLabel("zaxor_chat_photo_stock", firstPhoto),
        )

        val mutVideo = findMutableFbMethod(videoMethod)
        mutVideo.addInstructions(
            sizeCmpIdx + 1,
            """
                invoke-static { v$resReg, v$sizeReg, v${sizeReg + 1} }, $SUPERSET_HOOKS_CLASS->originalChatVideoSizeCmp(IJ)I
                move-result v$resReg
            """.trimIndent(),
        )

        markFacebookFeatureApplied(FacebookFeatureId.ORIGINAL_CHAT_MEDIA)
    }
}
