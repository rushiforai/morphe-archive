// patches/src/main/kotlin/app/zaxor/patches/instagram/dm/InstagramDmPatches.kt
// Kotlin / Morphe Patcher 2.7 / 9 Direct Messages & Chat patches for Instagram X0R

package app.zaxor.patches.instagram.dm

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.instagram.settings.instagramSettingsMenuPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_DM
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_PREFIX
import app.zaxor.patches.instagram.shared.InstagramConstants.INTERACTION_GUARDS_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.PRIVACY_DM_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.USER_SESSION
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureKeepInChatHook
import app.zaxor.patches.instagram.shared.ensureTabListHook
import app.zaxor.patches.instagram.shared.ensureTigonNetworkBlockedHook
import app.zaxor.patches.instagram.shared.igAddInstructionsAtControlFlowLabel
import app.zaxor.patches.instagram.shared.igArgRegs
import app.zaxor.patches.instagram.shared.igBranchesToEntry
import app.zaxor.patches.instagram.shared.igFieldRef
import app.zaxor.patches.instagram.shared.igJumpTargets
import app.zaxor.patches.instagram.shared.igLoadsString
import app.zaxor.patches.instagram.shared.igLocalCount
import app.zaxor.patches.instagram.shared.igMakeClassPublic
import app.zaxor.patches.instagram.shared.igMakeFieldPublic
import app.zaxor.patches.instagram.shared.igMakeMethodPublic
import app.zaxor.patches.instagram.shared.igMethodRef
import app.zaxor.patches.instagram.shared.igParamPReg
import app.zaxor.patches.instagram.shared.igReturnVoidIf
import app.zaxor.patches.instagram.shared.igRewriteStaticStub
import app.zaxor.patches.instagram.shared.igStringRef
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c

// ── 60. Keep DM Scroll Position on Old-Message Reply ─────────────────────────

@Suppress("unused")
val keepDmScrollPositionPatch = bytecodePatch(
    name = "Keep DM scroll position on reply",
    description = "Prevents Instagram Direct from jumping to the bottom when replying to older messages. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_DM)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.KEEP_DM_SCROLL_POSITION)

        val textSend = Fingerprint(strings = listOf("DirectThreadFragment.sendTextMessage")).methodOrNull
        if (textSend != null) {
            // Guaranteed 457 trigger: arm the reply-scroll guard right when sending a reply
            textSend.addInstructions(0, "invoke-static { }, $PRIVACY_DM_CLASS->markReplySentForScroll()V")

            val senderCallbacks = textSend.instructions.mapNotNull { it.igMethodRef() }
                .filter { it.returnType == "V" && it.parameterTypes.size == 4 && it.parameterTypes.last().toString() == "I" }
            val completedMatches = runCatching {
                Fingerprint(
                    returnType = "V",
                    custom = { m, cls ->
                        senderCallbacks.any { cb ->
                            cb.definingClass in cls.interfaces && m.name == cb.name && m.parameterTypes == cb.parameterTypes
                        } && m.implementation?.instructions?.any {
                            it.igMethodRef()?.let { r -> r.definingClass == "Landroid/view/View;" && r.name == "postDelayed" } == true
                        } == true
                    },
                ).matchAll()
            }.getOrDefault(emptyList())
            if (completedMatches.size == 1) {
                val completed = completedMatches.single().method
                val code = completed.instructions.toList()
                val postIdx = code.indexOfFirst {
                    it.igMethodRef()?.let { r -> r.definingClass == "Landroid/view/View;" && r.name == "postDelayed" } == true
                }
                if (postIdx >= 2 && code[postIdx - 1].opcode == Opcode.INT_TO_LONG &&
                    code.getOrNull(postIdx + 1)?.opcode != Opcode.MOVE_RESULT
                ) {
                    val post = code[postIdx] as? Instruction35c
                    val delay = code[postIdx - 1] as? TwoRegisterInstruction
                    val ctor = code[postIdx - 2] as? Instruction35c
                    val ctorRef = ctor?.igMethodRef()
                    if (post != null && delay != null && ctor != null && ctorRef != null &&
                        ctor.opcode == Opcode.INVOKE_DIRECT && ctorRef.name == "<init>" &&
                        ctorRef.parameterTypes.size == 1 && ctor.registerC == post.registerD
                    ) {
                        val controllerType = ctorRef.parameterTypes.single().toString()
                        val controllerReg = ctor.registerD
                        val controllerCls = classDefByOrNull(controllerType)
                        val atLatest = controllerCls?.methods?.singleOrNull { mm ->
                            !com.android.tools.smali.dexlib2.AccessFlags.STATIC.isSet(mm.accessFlags) &&
                                !com.android.tools.smali.dexlib2.AccessFlags.PRIVATE.isSet(mm.accessFlags) &&
                                mm.returnType == "Z" && mm.parameterTypes.isEmpty() &&
                                mm.implementation?.instructions?.any { it.igMethodRef()?.name == "findFirstCompletelyVisibleItemPosition" } == true &&
                                mm.implementation?.instructions?.any { it.igMethodRef()?.name == "findFirstVisibleItemPosition" } == true
                        }
                        val low = delay.registerA
                        val high = low + 1
                        val replyParamOk = completed.parameterTypes.size >= 3 && completed.parameterTypes[2].toString().startsWith("L")
                        if (atLatest != null && replyParamOk && low == post.registerE && high == post.registerF &&
                            high <= 15 && controllerReg <= 15 &&
                            setOf(low, high).intersect(setOf(post.registerC, post.registerD, delay.registerB)).isEmpty()
                        ) {
                            val replyP = completed.igParamPReg(2)
                            completed.addInstructionsWithLabels(
                                postIdx - 1,
                                """
                                    invoke-virtual { v$controllerReg }, $atLatest
                                    move-result v$low
                                    move-object/from16 v$high, p$replyP
                                    invoke-static { v$high, v$low }, $PRIVACY_DM_CLASS->shouldKeepDmScrollPosition(Ljava/lang/Object;Z)Z
                                    move-result v$low
                                    if-eqz v$low, :ig_normal_dm_scroll
                                    invoke-static { v${post.registerC} }, $PRIVACY_DM_CLASS->preserveReplyLayout(Landroid/view/View;)V
                                    goto :ig_skip_dm_scroll
                                """.trimIndent(),
                                ExternalLabel("ig_normal_dm_scroll", completed.getInstruction(postIdx - 1)),
                                ExternalLabel("ig_skip_dm_scroll", completed.getInstruction(postIdx + 1)),
                            )
                        }
                    }
                }
            }
        }

        val viewportMatch = Fingerprint(
            strings = listOf("DirectThreadScrollBottomIntoViewportLayoutHelper.afterLayoutChildren"),
        ).matchOrNull()
        if (viewportMatch != null) {
            val layout = viewportMatch.method
            val code = layout.instructions.toList()
            val sec = code.indexOfFirst { it.igStringRef() == "DirectThreadScrollBottomIntoViewportLayoutHelper.afterLayoutChildren" }
            val visIdx = if (sec >= 0) (sec + 1 until code.size).firstOrNull {
                code[it].igMethodRef()?.name == "findFirstVisibleItemPosition"
            } else null
            val listRef = viewportMatch.classDef.fields.singleOrNull { it.type == "Ljava/lang/ref/WeakReference;" }
            if (visIdx != null && listRef != null && visIdx + 3 < code.size &&
                code[visIdx + 1].opcode == Opcode.MOVE_RESULT &&
                code[visIdx + 2].opcode == Opcode.CONST_4 &&
                (code[visIdx + 2] as? NarrowLiteralInstruction)?.narrowLiteral == -1 &&
                code[visIdx + 3].opcode == Opcode.IF_EQ
            ) {
                val scratch = (code[visIdx + 2] as OneRegisterInstruction).registerA
                val branch = code[visIdx + 3] as OffsetInstruction
                val addrs = code.runningFold(0) { acc, ins -> acc + ins.codeUnits }
                val exitIdx = addrs.indexOf(addrs[visIdx + 3] + branch.codeOffset)
                if (exitIdx > visIdx + 3 && exitIdx < code.size) {
                    layout.addInstructionsWithLabels(
                        visIdx + 2,
                        """
                            move-object/from16 v$scratch, p0
                            iget-object v$scratch, v$scratch, $listRef
                            invoke-static { v$scratch }, $PRIVACY_DM_CLASS->shouldSkipReplyLayoutScroll(Ljava/lang/ref/WeakReference;)Z
                            move-result v$scratch
                            if-nez v$scratch, :ig_skip_nudge
                        """.trimIndent(),
                        ExternalLabel("ig_skip_nudge", layout.getInstruction(exitIdx)),
                    )
                }
            }
        }
    }
}

// ── 70. Hide Notes Tray in Direct Inbox (View & Compose) ─────────────────────

@Suppress("unused")
val hideNotesTrayPatch = bytecodePatch(
    name = "Hide Notes tray in Direct inbox",
    description = "Removes the Notes bubble tray from the Direct inbox across both View and Compose inbox layouts. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_DM)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_NOTES_TRAY)
        ensureTigonNetworkBlockedHook()

        val setup = Fingerprint(
            name = "onCreateView",
            returnType = "Landroid/view/View;",
            strings = listOf("list_setup_start"),
        ).methodOrNull
        if (setup != null) {
            val insns = setup.instructions.toList()
            val at = insns.indexOfFirst { it.igStringRef() == "list_setup_start" }
            val composeGate = insns.drop(at + 1).firstNotNullOfOrNull { ins ->
                ins.igMethodRef()?.takeIf { r ->
                    ins.opcode == Opcode.INVOKE_VIRTUAL && r.returnType == "Z" && r.parameterTypes.isEmpty()
                }
            }
            val gateMethod = composeGate?.let { cg ->
                classDefByOrNull(cg.definingClass)?.methods?.singleOrNull {
                    it.name == cg.name && it.parameterTypes.isEmpty() && it.returnType == "Z"
                }
            }
            val modeField = gateMethod?.implementation?.instructions?.firstNotNullOfOrNull { ins ->
                ins.igFieldRef()?.takeIf { f ->
                    ins.opcode == Opcode.IGET_OBJECT && f.definingClass == composeGate.definingClass
                }
            }
            if (modeField != null) {
                classDefForEach { cls ->
                    if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
                    val hits = cls.methods.any { m ->
                        m.implementation?.instructions?.any {
                            it.opcode == Opcode.IGET_OBJECT && it.igFieldRef()?.toString() == modeField.toString()
                        } == true
                    }
                    if (!hits) return@classDefForEach
                    mutableClassDefBy(cls).methods.forEach { m ->
                        val code = m.implementation?.instructions?.toList() ?: return@forEach
                        val loads = code.indices.filter {
                            code[it].opcode == Opcode.IGET_OBJECT && code[it].igFieldRef()?.toString() == modeField.toString()
                        }
                        for (idx in loads.reversed()) {
                            val unbox = code.getOrNull(idx + 4)
                            val res = code.getOrNull(idx + 5)
                            if (unbox?.igMethodRef()?.let {
                                    it.definingClass == "Ljava/lang/Boolean;" && it.name == "booleanValue"
                                } == true && res?.opcode == Opcode.MOVE_RESULT
                            ) {
                                val reg = (res as OneRegisterInstruction).registerA
                                m.addInstructions(
                                    idx + 6,
                                    """
                                        invoke-static/range { v$reg .. v$reg }, $PRIVACY_DM_CLASS->useComposeInbox(Z)Z
                                        move-result v$reg
                                    """.trimIndent(),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Filter "TRAY" section enum out of InboxViewModelGenerator.calculateAndApplyDiffUpdate section set
        val diffMethod = Fingerprint(
            strings = listOf("InboxViewModelGenerator.calculateAndApplyDiffUpdate"),
        ).methodOrNull
        if (diffMethod != null) {
            fun tryHookSectionInit(m: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod): Boolean {
                val code = m.instructions.toList()
                val initIdx = code.indices.firstOrNull { i ->
                    val ins = code[i]
                    (ins.opcode == Opcode.INVOKE_DIRECT || ins.opcode == Opcode.INVOKE_DIRECT_RANGE) &&
                        ins.igMethodRef()?.let { r ->
                            r.name == "<init>" && r.returnType == "V" && r.parameterTypes.size == 1 &&
                                r.parameterTypes[0].toString().startsWith("[L") &&
                                classDefByOrNull(r.parameterTypes[0].toString().removePrefix("["))?.let { ec ->
                                    ec.superclass == "Ljava/lang/Enum;" &&
                                        ec.methods.any { cm -> cm.name == "<clinit>" && cm.igLoadsString("TRAY") }
                                } == true
                        } == true
                } ?: return false
                val initInsn = code[initIdx]
                val arrType = initInsn.igMethodRef()!!.parameterTypes[0].toString()
                val arrReg = when (initInsn) {
                    is FiveRegisterInstruction -> if (initInsn.registerCount >= 2) initInsn.registerD else -1
                    is RegisterRangeInstruction -> if (initInsn.registerCount >= 2) initInsn.startRegister + 1 else -1
                    else -> -1
                }
                if (arrReg < 0) return false
                m.addInstructions(
                    initIdx,
                    """
                        invoke-static/range { v$arrReg .. v$arrReg }, $PRIVACY_DM_CLASS->filterInboxSections([Ljava/lang/Object;)[Ljava/lang/Object;
                        move-result-object v$arrReg
                        check-cast v$arrReg, $arrType
                    """.trimIndent(),
                )
                return true
            }

            if (!tryHookSectionInit(diffMethod)) {
                // 452+ delegates section-set construction to a static factory helper called from diffMethod
                val staticCalls = diffMethod.instructions.mapNotNull { ins ->
                    if (ins.opcode == Opcode.INVOKE_STATIC || ins.opcode == Opcode.INVOKE_STATIC_RANGE) ins.igMethodRef() else null
                }
                for (ref in staticCalls) {
                    val helperCls = mutableClassDefByOrNull(ref.definingClass) ?: continue
                    val helperM = helperCls.methods.firstOrNull {
                        it.name == ref.name && it.parameterTypes.map(Any::toString) == ref.parameterTypes.map(Any::toString) &&
                            it.returnType == ref.returnType
                    } ?: continue
                    if (tryHookSectionInit(helperM)) break
                }
            }
        }
    }
}

// ── 71. Disable Vanish Mode / Disappearing Messages Swipe-Up ─────────────────

@Suppress("unused")
val disableDisappearingSwipePatch = bytecodePatch(
    name = "Disable Vanish Mode swipe-up",
    description = "Prevents accidental upward drag gestures in Direct threads from activating disappearing messages / Vanish Mode. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_DM)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.DISABLE_DISAPPEARING_SWIPE)
        val refreshParent = "Lcom/instagram/ui/widget/refresh/RefreshableNestedScrollingParent;"
        mutableClassDefByOrNull(refreshParent)?.methods?.firstOrNull {
            it.name == "setRefreshingDistance" && it.returnType == "V"
        }?.igReturnVoidIf(PRIVACY_DM_CLASS, "isDisappearingSwipeBlocked")
    }
}

// ── 72. Unlimited Replay for View Once / Ephemeral Media ─────────────────────

@Suppress("unused")
val makeEphemeralPermanentPatch = bytecodePatch(
    name = "Unlimited replay for View Once media",
    description = "Allows replaying View Once / disappearing DM photos and videos locally. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_DM)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.MAKE_EPHEMERAL_PERMANENT)
        ensureTigonNetworkBlockedHook()
        ensureKeepInChatHook()
    }
}

// ── 64. Hide Suggested Accounts & Channels in DMs ────────────────────────────

@Suppress("unused")
val hideDmSuggestedAccountsPatch = bytecodePatch(
    name = "Hide suggested accounts in DMs",
    description = "Removes Accounts to follow from Direct inbox and More suggestions from Messages search at both client model and network layers while keeping chats and follow requests intact. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_DM)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_DM_SUGGESTED_ACCOUNTS)
        ensureTigonNetworkBlockedHook()

        val unitsParams = listOf("Ljava/util/List;", "Ljava/lang/String;")
        // 1) Inbox "Accounts to follow" section units setter ("recommended_users_prefetched")
        var prefetchedLoader: com.android.tools.smali.dexlib2.iface.Method? = null
        classDefForEach { cls ->
            if (prefetchedLoader != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.igLoadsString("recommended_users_prefetched")) {
                    prefetchedLoader = m
                    break
                }
            }
        }
        prefetchedLoader?.let { loader ->
            val setRef = loader.implementation?.instructions?.mapNotNull { ins ->
                if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@mapNotNull null
                ins.igMethodRef()?.takeIf { it.parameterTypes.map(Any::toString) == unitsParams && it.returnType == "V" }
            }?.distinctBy { it.toString() }?.singleOrNull()
            if (setRef != null) {
                val ownerCls = classDefByOrNull(setRef.definingClass)
                val reqMethods = ownerCls?.methods?.filter { it.igLoadsString("pending_follow_requests") }.orEmpty()
                val target = ownerCls?.methods?.singleOrNull {
                    it.name == setRef.name && it.returnType == "V" && it.parameterTypes.map(Any::toString) == unitsParams &&
                        !AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null
                }
                if (target != null && reqMethods.isNotEmpty() && target !in reqMethods) {
                    val callsReq = target.implementation!!.instructions.mapNotNull { it.igMethodRef() }.any { c ->
                        c.definingClass == ownerCls.type && reqMethods.any { rm ->
                            rm.name == c.name && rm.returnType == c.returnType &&
                                rm.parameterTypes.map(Any::toString) == c.parameterTypes.map(Any::toString)
                        }
                    }
                    if (!callsReq) {
                        val mutTarget = mutableClassDefBy(ownerCls.type).methods.single {
                            it.name == target.name && it.returnType == "V" && it.parameterTypes.map(Any::toString) == unitsParams
                        }
                        val unitsReg = mutTarget.implementation!!.registerCount - 2
                        if (!mutTarget.igBranchesToEntry() && unitsReg < 256) {
                            mutTarget.addInstructions(
                                0,
                                """
                                    invoke-static/range { v$unitsReg .. v$unitsReg }, $PRIVACY_DM_CLASS->filterInboxSuggestedUnits(Ljava/util/List;)Ljava/util/List;
                                    move-result-object v$unitsReg
                                """.trimIndent(),
                            )
                        }
                    }
                }
            }
        }

        // 2) Messages search "More suggestions" sorter ("more_suggestions_removed_users") + section header strip ("SUGGESTED")
        val sortParams = listOf(USER_SESSION, "Ljava/util/List;")
        var sortMethod: com.android.tools.smali.dexlib2.iface.Method? = null
        classDefForEach { cls ->
            if (sortMethod != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "Ljava/util/List;" &&
                    m.parameterTypes.map(Any::toString) == sortParams && m.igLoadsString("more_suggestions_removed_users")
                ) {
                    sortMethod = m
                    break
                }
            }
        }
        sortMethod?.let { sm ->
            if (!sm.igBranchesToEntry()) {
                val mutSort = mutableClassDefBy(sm.definingClass).methods.single {
                    it.name == sm.name && it.returnType == "Ljava/util/List;" && it.parameterTypes.map(Any::toString) == sortParams
                }
                val accReg = mutSort.implementation!!.registerCount - 1
                if (accReg < 256) {
                    mutSort.addInstructions(
                        0,
                        """
                            invoke-static/range { v$accReg .. v$accReg }, $PRIVACY_DM_CLASS->filterDmSearchSuggestions(Ljava/util/List;)Ljava/util/List;
                            move-result-object v$accReg
                        """.trimIndent(),
                    )
                }
            }
            val sortSig = "${sm.definingClass}->${sm.name}(${sortParams.joinToString("")})Ljava/util/List;"
            var secMethod: com.android.tools.smali.dexlib2.iface.Method? = null
            classDefForEach { cls ->
                if (secMethod != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
                for (m in cls.methods) {
                    if (m.igLoadsString("SUGGESTED") && m.igLoadsString("RECENT_QUERIES") &&
                        m.implementation?.instructions?.any { it.igMethodRef()?.toString() == sortSig } == true
                    ) {
                        secMethod = m
                        break
                    }
                }
            }
            secMethod?.let { scm ->
                val mutSec = mutableClassDefBy(scm.definingClass).methods.single {
                    it.name == scm.name && it.returnType == scm.returnType &&
                        it.parameterTypes.map(Any::toString) == scm.parameterTypes.map(Any::toString)
                }
                val code = mutSec.instructions.toList()
                val callIdx = code.indices.singleOrNull { code[it].igMethodRef()?.toString() == sortSig }
                val eqIdx = if (callIdx != null) {
                    (callIdx - 1 downTo 0).firstOrNull { code[it].igMethodRef()?.toString() == "Ljava/lang/String;->equals(Ljava/lang/Object;)Z" }
                } else null
                val eqArgs = if (eqIdx != null) code[eqIdx].igArgRegs().take(2) else emptyList()
                fun findListGetFor(targetReg: Int): Int? = (0 until eqIdx!!).singleOrNull { at ->
                    val r = code[at].igMethodRef()
                    r != null && r.definingClass.startsWith("Ljava/util/") && r.name == "get" &&
                        r.parameterTypes.map(Any::toString) == listOf("I") && r.returnType == "Ljava/lang/Object;" &&
                        code.getOrNull(at + 1)?.let {
                            it.opcode == Opcode.MOVE_RESULT_OBJECT && (it as OneRegisterInstruction).registerA == targetReg
                        } == true
                }
                val getIdx = if (eqIdx != null && eqArgs.size >= 2) {
                    findListGetFor(eqArgs[0]) ?: findListGetFor(eqArgs[1])
                } else null
                val listReg = if (getIdx != null) code[getIdx].igArgRegs().firstOrNull() else null
                val counterOps = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16)
                val sizeIdx = if (getIdx != null && listReg != null) {
                    (getIdx - 1 downTo 1).firstOrNull { at ->
                        val r = code[at].igMethodRef()
                        r != null && r.definingClass.startsWith("Ljava/util/") && r.name == "size" &&
                            r.parameterTypes.isEmpty() && r.returnType == "I" &&
                            code[at].igArgRegs().firstOrNull() == listReg && code[at - 1].opcode in counterOps
                    }
                } else null
                if (sizeIdx != null && listReg != null) {
                    var at = sizeIdx
                    while (at > 0 && code[at - 1].opcode in counterOps && (code[at - 1] as OneRegisterInstruction).registerA != listReg) {
                        at--
                    }
                    if (at < sizeIdx) {
                        mutSec.igAddInstructionsAtControlFlowLabel(
                            at,
                            "invoke-static/range { v$listReg .. v$listReg }, $PRIVACY_DM_CLASS->filterDmSearchSections(Ljava/util/List;)V",
                        )
                    }
                }
            }
        }
    }
}

// ── 65. Direct-Only Focus Mode (Chat Only) ───────────────────────────────────

@Suppress("unused")
val chatOnlyModePatch = bytecodePatch(
    name = "Direct-only focus mode",
    description = "Turns Instagram into a clean messaging-only client by suppressing Feed, Reels, and Explore when enabled. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_DM)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.CHAT_ONLY_MODE)
        ensureTigonNetworkBlockedHook()
        ensureTabListHook()
    }
}

// ── 66. Confirm Before Voice / Video Call ────────────────────────────────────

@Suppress("unused")
val confirmBeforeCallPatch = bytecodePatch(
    name = "Confirm before calling",
    description = "Prevents accidental voice or video calls in Direct chat threads by prompting with a confirmation dialog first. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_DM)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.CONFIRM_BEFORE_CALL)

        val cowatch = "Lcom/instagram/model/rtc/cowatch/RtcStartCoWatchPlaybackArguments;"
        val callMatch = Fingerprint(
            returnType = "V",
            parameters = listOf("L", "L", cowatch, "Z"),
            custom = { m, cls ->
                !AccessFlags.STATIC.isSet(m.accessFlags) && cls.fields.any { f ->
                    !AccessFlags.STATIC.isSet(f.accessFlags) && f.type.startsWith("L") &&
                        classDefByOrNull(f.type)?.methods?.any { dm ->
                            dm.igLoadsString("DirectStartCallDelegate.startCall called while in cleared state. Entry point: %s")
                        } == true
                }
            },
        ).matchOrNull() ?: return@execute

        val starter = callMatch.method
        if (starter.igLocalCount() < 1 || starter.igBranchesToEntry() || AccessFlags.PRIVATE.isSet(starter.accessFlags)) return@execute
        val code = starter.instructions.toList()
        val fragField = code.indices.firstNotNullOfOrNull { i ->
            if (code[i].opcode != Opcode.IGET_OBJECT) return@firstNotNullOfOrNull null
            val f = code[i].igFieldRef() ?: return@firstNotNullOfOrNull null
            if (f.definingClass != starter.definingClass) return@firstNotNullOfOrNull null
            val next = code.getOrNull(i + 1)
            if (next?.igMethodRef()?.toString() == "Landroidx/fragment/app/Fragment;->getContext()Landroid/content/Context;") f else null
        } ?: return@execute

        val pTypes = starter.parameterTypes.map(Any::toString)
        igMakeClassPublic(starter.definingClass)
        igMakeFieldPublic(fragField)
        igMakeMethodPublic(starter)
        pTypes.forEach(::igMakeClassPublic)
        igRewriteStaticStub(
            INTERACTION_GUARDS_CLASS, "contextOfCall", listOf("Ljava/lang/Object;"), "Landroid/content/Context;", 1,
            """
                check-cast p0, ${starter.definingClass}
                iget-object v0, p0, $fragField
                if-eqz v0, :null_ctx
                invoke-virtual { v0 }, Landroidx/fragment/app/Fragment;->getContext()Landroid/content/Context;
                move-result-object v0
                return-object v0
                :null_ctx
                const/4 v0, 0x0
                return-object v0
            """,
        )
        igRewriteStaticStub(
            INTERACTION_GUARDS_CLASS, "replayCall",
            listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;", "Z"),
            "V", 0,
            """
                check-cast p0, ${starter.definingClass}
                check-cast p1, ${pTypes[0]}
                check-cast p2, ${pTypes[1]}
                check-cast p3, ${pTypes[2]}
                invoke-virtual/range { p0 .. p4 }, ${starter.definingClass}->${starter.name}(${pTypes.joinToString("")})V
                return-void
            """,
        )
        starter.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p4 }, $INTERACTION_GUARDS_CLASS->holdCall(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Z)Z
                move-result v0
                if-eqz v0, :ig_orig_call
                return-void
            """.trimIndent(),
            ExternalLabel("ig_orig_call", starter.getInstruction(0)),
        )
    }
}
