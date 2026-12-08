// patches/src/main/kotlin/app/zaxor/patches/instagram/privacy/InstagramPrivacyAndGhostPatches.kt
// Kotlin / Morphe Patcher 2.7 / 18 Privacy & Ghost Mode patches for Instagram X0R

package app.zaxor.patches.instagram.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.instagram.settings.instagramSettingsMenuPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_PRIVACY
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_PREFIX
import app.zaxor.patches.instagram.shared.InstagramConstants.INTERACTION_GUARDS_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.MEDIA_CLASS_IG
import app.zaxor.patches.instagram.shared.InstagramConstants.NETWORK_FEED_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.PRIVACY_DM_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.USER_SESSION
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureShareLinksHook
import app.zaxor.patches.instagram.shared.ensureStorySwipeUpHook
import app.zaxor.patches.instagram.shared.ensureTigonNetworkBlockedHook
import app.zaxor.patches.instagram.shared.igArgRegs
import app.zaxor.patches.instagram.shared.igBranchesToEntry
import app.zaxor.patches.instagram.shared.igEl
import app.zaxor.patches.instagram.shared.igFieldRef
import app.zaxor.patches.instagram.shared.igJumpTargets
import app.zaxor.patches.instagram.shared.igLoadsString
import app.zaxor.patches.instagram.shared.igLocalCount
import app.zaxor.patches.instagram.shared.igMakeClassPublic
import app.zaxor.patches.instagram.shared.igMakeFieldPublic
import app.zaxor.patches.instagram.shared.igMakeMethodPublic
import app.zaxor.patches.instagram.shared.igMethodRef
import app.zaxor.patches.instagram.shared.igParamPReg
import app.zaxor.patches.instagram.shared.igParamVReg
import app.zaxor.patches.instagram.shared.igRegisterList
import app.zaxor.patches.instagram.shared.igReturnNullIf
import app.zaxor.patches.instagram.shared.igReturnStringIf
import app.zaxor.patches.instagram.shared.igReturnVoidIf
import app.zaxor.patches.instagram.shared.igRewriteStaticStub
import app.zaxor.patches.instagram.shared.igRunState
import app.zaxor.patches.instagram.shared.igStringLoadedAt
import app.zaxor.patches.instagram.shared.igWrittenRegs
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import app.zaxor.patches.threads.util.RegisterLiveness
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction

private const val TEXT = "Ljava/lang/String;"
private const val SET_WINDOW_FLAGS = "Landroid/view/Window;->setFlags(II)V"
private const val ADD_WINDOW_FLAGS = "Landroid/view/Window;->addFlags(I)V"

// ── 13. View Stories Anonymously ─────────────────────────────────────────────

@Suppress("unused")
val ghostStoriesPatch = bytecodePatch(
    name = "View stories anonymously",
    description = "Blocks story seen-state requests and reels_tray view telemetry so you never appear in viewer lists. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.GHOST_STORIES)
        ensureTigonNetworkBlockedHook()

        val stateType = Fingerprint(strings = listOf("media/seen/?reel=%s&live_vod=0")).classDefOrNull?.type
        val storeCls = Fingerprint(strings = listOf("PendingReelSeenStateStore.deserializeFromDisk")).classDefOrNull
        if (stateType != null && storeCls != null) {
            val send = storeCls.methods.singleOrNull {
                it.returnType == "V" && it.parameterTypes.map(Any::toString) == listOf(stateType)
            }
            if (send != null) {
                mutableClassDefBy(storeCls).methods.first {
                    it.name == send.name && it.parameterTypes == send.parameterTypes
                }.igReturnVoidIf(PRIVACY_DM_CLASS, "isStorySeenHidden")
            }
        }
        Fingerprint(
            returnType = TEXT,
            parameters = listOf("Ljava/util/Map;"),
            strings = listOf("reel_media_owner_id", "reel_media_creation_seen_at"),
        ).methodOrNull?.igReturnStringIf(PRIVACY_DM_CLASS, "isStorySeenHidden", "[]")
    }
}

// ── 14. View Live Streams Anonymously ────────────────────────────────────────

@Suppress("unused")
val ghostLivePatch = bytecodePatch(
    name = "View live streams anonymously",
    description = "Blocks live viewer heartbeat and join beacons at the Tigon layer when watching broadcasts. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.GHOST_LIVE)
        ensureTigonNetworkBlockedHook()

        // Client-side viewer heartbeat suppression at entry of heartbeat request method (zero mid-method clobbering, zero COROUTINE_SUSPENDED hang)
        var reqMethod: Method? = null
        classDefForEach { cls ->
            if (reqMethod != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "Ljava/lang/Object;") continue
                val p = m.parameterTypes.map(Any::toString)
                if (p.size == 4 && p[0] != "J" && p[0] != "D" && p[1] == "Ljava/lang/Integer;" && p[2] == TEXT &&
                    m.igLoadsString("live_with_eligibility")
                ) {
                    reqMethod = m
                    break
                }
            }
        }
        reqMethod?.let { hbReq ->
            val mutReq = mutableClassDefBy(hbReq.definingClass).methods.single {
                it.name == hbReq.name && it.parameterTypes == hbReq.parameterTypes && it.returnType == hbReq.returnType
            }
            if (mutReq.igLocalCount() >= 1 && !mutReq.igBranchesToEntry()) {
                val broadcastP = mutReq.igParamPReg(2)
                mutReq.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p$broadcastP .. p$broadcastP }, $PRIVACY_DM_CLASS->shouldHoldLiveHeartbeat(Ljava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :ig_orig_live_hb
                        sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
                        return-object v0
                    """.trimIndent(),
                    ExternalLabel("ig_orig_live_hb", mutReq.getInstruction(0)),
                )
            }
        }
    }
}

// ── 15. Hide DM Read Receipts (with Local Unread Sync) ───────────────────────

@Suppress("unused")
val ghostDmSeenPatch = bytecodePatch(
    name = "Hide DM read receipts",
    description = "Blocks outbound IGDirectItemSeenMutation receipts while locally reconciling unread state so chats still look read on your screen. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.GHOST_DM_SEEN)
        ensureTigonNetworkBlockedHook()
        val state = igRunState()
        if (!state.dmSeenHooked) {
            state.dmSeenHooked = true

            // 1) Intercept IGDirectItemSeenMutation sender & complete queued callback locally
            val receipt = Fingerprint(
                returnType = "V",
                strings = listOf("IGDirectItemSeenMutation", "xig_direct_item_seen"),
                custom = { m, _ -> !AccessFlags.STATIC.isSet(m.accessFlags) && m.parameterTypes.size == 3 },
            ).methodOrNull
            if (receipt != null && receipt.igLocalCount() >= 2 && receipt.parameterTypes[1].toString().startsWith("L")) {
                val cbCls = classDefByOrNull(receipt.parameterTypes[1].toString())
                val done = cbCls?.methods?.singleOrNull {
                    it.returnType == "V" &&
                        !AccessFlags.STATIC.isSet(it.accessFlags) &&
                        !AccessFlags.PRIVATE.isSet(it.accessFlags) &&
                        !AccessFlags.CONSTRUCTOR.isSet(it.accessFlags) &&
                        it.parameterTypes.size == 2 &&
                        it.parameterTypes[0].toString() !in setOf("J", "D") &&
                        it.parameterTypes[1].toString() == TEXT
                }
                if (done != null) {
                    val cbParamP = receipt.igParamPReg(1)
                    val doneDesc = "${done.definingClass}->${done.name}(${done.parameterTypes.joinToString("")})V"
                    val isIface = AccessFlags.INTERFACE.isSet(cbCls.accessFlags)
                    val invokeOp = if (isIface) "invoke-interface" else "invoke-virtual"
                    receipt.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static { }, $PRIVACY_DM_CLASS->isDmSeenHidden()Z
                            move-result v0
                            if-eqz v0, :ig_send_seen
                            move-object/from16 v0, p$cbParamP
                            if-eqz v0, :ig_skip_cb
                            const/4 v1, 0x0
                            $invokeOp { v0, v1, v1 }, $doneDesc
                            :ig_skip_cb
                            return-void
                        """.trimIndent(),
                        ExternalLabel("ig_send_seen", receipt.getInstruction(0)),
                    )
                } else {
                    receipt.igReturnVoidIf(PRIVACY_DM_CLASS, "isDmSeenHidden")
                }
            }

            // 2) Record locally read message IDs at "mark_thread_seen-"
            val queued = Fingerprint(
                returnType = "V",
                strings = listOf("mark_thread_seen-"),
                custom = { m, _ -> AccessFlags.STATIC.isSet(m.accessFlags) },
            ).methodOrNull
            if (queued != null && queued.igLocalCount() >= 1) {
                val strIndices = queued.parameterTypes.indices.filter { queued.parameterTypes[it].toString() == TEXT }
                val targetIndices = if (strIndices == listOf(2, 3, 4)) listOf(3) else strIndices
                val calls = targetIndices.joinToString("\n") { idx ->
                    val p = queued.igParamPReg(idx)
                    "invoke-static/range { p$p .. p$p }, $PRIVACY_DM_CLASS->rememberSeenItem(Ljava/lang/String;)V"
                }
                if (calls.isNotEmpty()) {
                    queued.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static { }, $PRIVACY_DM_CLASS->isDmSeenHidden()Z
                            move-result v0
                            if-eqz v0, :ig_queue_seen
                            $calls
                        """.trimIndent(),
                        ExternalLabel("ig_queue_seen", queued.getInstruction(0)),
                    )
                }
            }

            // 3) Reconcile inbox unread state locally via ChatUnreadAnswerFingerprint
            val unread = Fingerprint(
                returnType = "Z",
                parameters = listOf(USER_SESSION),
                custom = { m, _ ->
                    var flags = 0
                    var checks = 0
                    for (ins in m.implementation?.instructions ?: return@Fingerprint false) {
                        val ref = ins.igMethodRef() ?: continue
                        if (ref.definingClass != m.definingClass || ref.returnType != "Z") continue
                        if (ref.parameterTypes.isEmpty()) flags++
                        else if (ref.parameterTypes.map(Any::toString) == listOf(TEXT, TEXT, TEXT)) checks++
                    }
                    flags >= 1 && checks == 1
                },
            ).methodOrNull
            if (unread != null) {
                val seenCheckRef = unread.instructions.mapNotNull { it.igMethodRef() }
                    .singleOrNull {
                        it.definingClass == unread.definingClass && it.returnType == "Z" &&
                            it.parameterTypes.map(Any::toString) == listOf(TEXT, TEXT, TEXT)
                    }
                if (seenCheckRef != null) {
                    val seenMethod = mutableClassDefBy(unread.definingClass).methods.singleOrNull {
                        it.name == seenCheckRef.name && it.returnType == "Z" &&
                            it.parameterTypes.map(Any::toString) == listOf(TEXT, TEXT, TEXT)
                    }
                    if (seenMethod != null && seenMethod.igLocalCount() >= 1) {
                        val msgIdP = seenMethod.igParamPReg(1)
                        seenMethod.addInstructionsWithLabels(
                            0,
                            """
                                invoke-static/range { p$msgIdP .. p$msgIdP }, $PRIVACY_DM_CLASS->isItemSeenLocally(Ljava/lang/String;)Z
                                move-result v0
                                if-eqz v0, :ig_orig_seen
                                const/4 v0, 0x1
                                return v0
                            """.trimIndent(),
                            ExternalLabel("ig_orig_seen", seenMethod.getInstruction(0)),
                        )
                    }
                }
            }
        }
    }
}

// ── 16. Auto-Mark DM Read After Reply ────────────────────────────────────────

@Suppress("unused")
val markReadAfterReplyPatch = bytecodePatch(
    name = "Auto-mark DM read after reply",
    description = "Automatically flushes the held read state once you send a reply inside a thread while Ghost DM Seen is enabled. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch, ghostDmSeenPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.MARK_READ_AFTER_REPLY)
        Fingerprint(
            strings = listOf("DirectThreadFragment.sendTextMessage"),
        ).methodOrNull?.addInstructions(
            0,
            "invoke-static { }, $PRIVACY_DM_CLASS->onDmReplySent()V",
        )
    }
}

// ── 17. Hide Typing Indicator ────────────────────────────────────────────────

@Suppress("unused")
val ghostTypingPatch = bytecodePatch(
    name = "Hide typing indicator",
    description = "Blocks outbound MQTT indicate_activity packets so typing status is never shown to recipients. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.GHOST_TYPING)
        ensureTigonNetworkBlockedHook()
        Fingerprint(
            returnType = "V",
            strings = listOf("indicate_activity"),
            custom = { _, cls -> !cls.type.startsWith(EXTENSION_PREFIX) },
        ).methodOrNull?.igReturnVoidIf(PRIVACY_DM_CLASS, "isTypingHidden")
    }
}

// ── 18. Hide Active Online Status ────────────────────────────────────────────

@Suppress("unused")
val ghostOnlineStatusPatch = bytecodePatch(
    name = "Hide active online status",
    description = "Suppresses presence heartbeat endpoints so your active green dot stays hidden. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.GHOST_ONLINE_STATUS)
        ensureTigonNetworkBlockedHook()

        // One-sided presence spoof inside kept PresenceWriteRequest.<init> (ACTIVE -> IDLE)
        val pModel = "Lcom/facebook/presence/model/upi/"
        val reqCls = mutableClassDefByOrNull("${pModel}PresenceWriteRequest;")
        val statusType = "${pModel}PresenceStatus;"
        val expectedParams = listOf(
            "${pModel}AppState;",
            "${pModel}PresencePollingMode;",
            statusType,
            "${pModel}PresenceWriteRequestType;",
            "Ljava/lang/Long;",
            TEXT,
        )
        val ctor = reqCls?.methods?.singleOrNull {
            it.name == "<init>" && it.returnType == "V" && it.parameterTypes.map(Any::toString) == expectedParams
        }
        if (ctor != null && !ctor.igBranchesToEntry()) {
            val statusP = ctor.igParamPReg(2)
            ctor.addInstructions(
                0,
                """
                    invoke-static/range { p$statusP .. p$statusP }, $PRIVACY_DM_CLASS->spoofPresenceStatus(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object p$statusP
                    check-cast p$statusP, $statusType
                """.trimIndent(),
            )
        }
    }
}

// ── 19. View Instants (QuickSnaps) Anonymously ───────────────────────────────

@Suppress("unused")
val ghostInstantsPatch = bytecodePatch(
    name = "View Instants anonymously",
    description = "Blocks IGQuickSnapUpdateSeenStateMutation so watching a friend's Instant never marks it as seen. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.GHOST_INSTANTS)
        Fingerprint(
            returnType = "Ljava/lang/Object;",
            strings = listOf("IGQuickSnapUpdateSeenStateMutation"),
        ).methodOrNull?.igReturnNullIf(PRIVACY_DM_CLASS, "isInstantsSeenHidden")
    }
}

// ── 20. View Disappearing DM Media Anonymously ───────────────────────────────

@Suppress("unused")
val ghostDmVisualMediaPatch = bytecodePatch(
    name = "View disappearing DM media anonymously",
    description = "Completes visual-item seen mutations locally so Opened receipts are never sent or retried after restart for disappearing chat photos and videos. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.GHOST_DM_VISUAL_MEDIA)
        ensureTigonNetworkBlockedHook()

        // Hook visual seen mutation handler ("direct_v2/visual_threads/%s/item_seen/" + "raven_media")
        // and complete callback(null, null) locally so the persisted mutation queue doesn't retry after restart!
        val visualHandler = Fingerprint(
            returnType = "V",
            strings = listOf("direct_v2/visual_threads/%s/item_seen/"),
            custom = { m, _ ->
                !AccessFlags.STATIC.isSet(m.accessFlags) && m.parameterTypes.size == 3 &&
                    m.parameterTypes.all { it.toString().startsWith("L") } && m.igLoadsString("raven_media")
            },
        ).methodOrNull
        if (visualHandler != null && visualHandler.igLocalCount() >= 2 && !visualHandler.igBranchesToEntry()) {
            fun findVisualComplete(startType: String): Pair<com.android.tools.smali.dexlib2.iface.Method, Boolean>? {
                val seen = HashSet<String>()
                val q = ArrayDeque<String>()
                q += startType
                while (q.isNotEmpty()) {
                    val cur = q.removeFirst()
                    if (!seen.add(cur)) continue
                    val cls = classDefByOrNull(cur) ?: continue
                    val hit = cls.methods.singleOrNull { cm ->
                        AccessFlags.PUBLIC.isSet(cm.accessFlags) &&
                            !AccessFlags.STATIC.isSet(cm.accessFlags) &&
                            !AccessFlags.CONSTRUCTOR.isSet(cm.accessFlags) &&
                            !AccessFlags.SYNTHETIC.isSet(cm.accessFlags) &&
                            !AccessFlags.BRIDGE.isSet(cm.accessFlags) &&
                            cm.returnType == "V" && cm.parameterTypes.size == 2 &&
                            cm.parameterTypes[0].toString().startsWith("L") && cm.parameterTypes[1].toString() == TEXT
                    }
                    if (hit != null) return hit to AccessFlags.INTERFACE.isSet(cls.accessFlags)
                    cls.superclass?.let { if (it.startsWith("L")) q += it }
                    cls.interfaces.forEach { q += it.toString() }
                }
                return null
            }
            val found = findVisualComplete(visualHandler.parameterTypes[1].toString())
            if (found != null) {
                val (complete, isIface) = found
                val cbParamP = visualHandler.igParamPReg(1)
                val invokeOp = if (isIface) "invoke-interface" else "invoke-virtual"
                val completeDesc = "${complete.definingClass}->${complete.name}(${complete.parameterTypes.joinToString("")})V"
                visualHandler.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { }, $PRIVACY_DM_CLASS->isVisualSeenHidden()Z
                        move-result v0
                        if-eqz v0, :ig_orig_vis_seen
                        move-object/from16 v1, p$cbParamP
                        if-eqz v1, :ig_vis_done
                        const/4 v0, 0x0
                        $invokeOp { v1, v0, v0 }, $completeDesc
                        :ig_vis_done
                        return-void
                    """.trimIndent(),
                    ExternalLabel("ig_orig_vis_seen", visualHandler.getInstruction(0)),
                )
            } else {
                visualHandler.igReturnVoidIf(PRIVACY_DM_CLASS, "isVisualSeenHidden")
            }
        }
    }
}

// ── 21. Don't Send Feed & Reels Watch History ────────────────────────────────

@Suppress("unused")
val ghostFeedHistoryPatch = bytecodePatch(
    name = "Block feed and Reels watch history",
    description = "Drops feed and Reels watch-duration impression beacons at the Tigon layer. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.GHOST_FEED_HISTORY)
        ensureTigonNetworkBlockedHook()
    }
}

// ── 22. Block Screenshot & Screen-Recording Detection ────────────────────────

@Suppress("unused")
val blockScreenshotDetectionPatch = bytecodePatch(
    name = "Block screenshot and recording detection",
    description = "Disables both content-observer and folder-observer screenshot detectors so senders are never notified. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.BLOCK_SCREENSHOT_DETECTION)
        ensureTigonNetworkBlockedHook()
        val state = igRunState()
        if (state.screenshotDetectorsHooked) return@execute
        state.screenshotDetectorsHooked = true

        val sessions = ArrayList<Method>()
        val reports = ArrayList<Method>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.igLoadsString("ScreenshotDetectorByContent") && m.igLoadsString("Started new screenshot session")) {
                    sessions += m
                }
                if (m.returnType == "V" && AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.parameterTypes.map(Any::toString).takeLast(2) == listOf(TEXT, "Ljava/util/List;") &&
                    m.igLoadsString("Reporting screenshot: %s -> %s")
                ) {
                    reports += m
                }
            }
        }
        sessions.singleOrNull()?.let { sess ->
            val handoff = classDefBy(sess.definingClass).methods.singleOrNull {
                it.returnType == "V" && !AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null &&
                    it.parameterTypes.map(Any::toString) == listOf("J", TEXT, "Ljava/util/List;")
            }
            if (handoff != null) {
                val mut = mutableClassDefBy(handoff.definingClass).methods.single {
                    it.name == handoff.name && it.returnType == handoff.returnType && it.parameterTypes == handoff.parameterTypes
                }
                if (!mut.igBranchesToEntry() && mut.igLocalCount() >= 1) {
                    mut.igReturnVoidIf(PRIVACY_DM_CLASS, "isScreenshotHidden")
                }
            }
        }
        reports.singleOrNull()?.let { rep ->
            val mut = mutableClassDefBy(rep.definingClass).methods.single {
                it.name == rep.name && it.returnType == rep.returnType && it.parameterTypes == rep.parameterTypes
            }
            if (!mut.igBranchesToEntry() && mut.igLocalCount() >= 1) {
                mut.igReturnVoidIf(PRIVACY_DM_CLASS, "isScreenshotHidden")
            }
        }

        // Also intercept Android 14+ Activity.registerScreenCaptureCallback and Android 15+ WindowManager.addScreenRecordingCallback
        val captureCallbackSig = "Landroid/app/Activity;->registerScreenCaptureCallback(Ljava/util/concurrent/Executor;Landroid/app/Activity\$ScreenCaptureCallback;)V"
        val recordingCallbackSig = "Landroid/view/WindowManager;->addScreenRecordingCallback(Ljava/util/concurrent/Executor;Ljava/util/function/Consumer;)I"
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hits = cls.methods.any { m ->
                m.implementation?.instructions?.any { ins ->
                    ins.opcode != Opcode.INVOKE_SUPER && ins.opcode != Opcode.INVOKE_SUPER_RANGE &&
                        ins.igMethodRef()?.toString().let { it == captureCallbackSig || it == recordingCallbackSig }
                } == true
            }
            if (!hits) return@classDefForEach
            mutableClassDefBy(cls).methods.forEach { m ->
                val code = m.implementation?.instructions?.toList() ?: return@forEach
                code.forEachIndexed { idx, ins ->
                    if (ins.opcode == Opcode.INVOKE_SUPER || ins.opcode == Opcode.INVOKE_SUPER_RANGE) return@forEachIndexed
                    val ref = ins.igMethodRef()?.toString() ?: return@forEachIndexed
                    val target = when (ref) {
                        captureCallbackSig -> "$PRIVACY_DM_CLASS->registerScreenCaptureCallback(Landroid/app/Activity;Ljava/util/concurrent/Executor;Ljava/lang/Object;)V"
                        recordingCallbackSig -> "$PRIVACY_DM_CLASS->addScreenRecordingCallback(Landroid/view/WindowManager;Ljava/util/concurrent/Executor;Ljava/util/function/Consumer;)I"
                        else -> return@forEachIndexed
                    }
                    val isRange = ins.opcode.name.endsWith("_RANGE")
                    m.replaceInstruction(
                        idx,
                        "invoke-static${if (isRange) "/range" else ""} { ${ins.igRegisterList()} }, $target",
                    )
                }
            }
        }
    }
}

// ── 23. Allow Screenshots Everywhere (Conflict-Safe FLAG_SECURE Router) ──────

@Suppress("unused")
val allowScreenshotsPatch = bytecodePatch(
    name = "Allow screenshots everywhere",
    description = "Routes Window.setFlags/addFlags and Instagram's secure-window helper to strip FLAG_SECURE on disappearing media (auto-yields to App Lock Recents shield). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.ALLOW_SCREENSHOTS)
        val state = igRunState()
        if (state.secureWindowHooked) return@execute
        state.secureWindowHooked = true

        // Locate Instagram's secure-window helper before rewriting setFlags
        var helperMethod: Method? = null
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.returnType == "V" && !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.parameterTypes.map(Any::toString) == listOf("Landroid/view/Window;", TEXT)
                ) {
                    val insns = m.implementation?.instructions ?: continue
                    var setsFlags = false
                    var hasSecure = false
                    for (ins in insns) {
                        if (ins.igMethodRef()?.toString() == SET_WINDOW_FLAGS) setsFlags = true
                        if ((ins as? WideLiteralInstruction)?.wideLiteral == 0x2000L) hasSecure = true
                    }
                    if (setsFlags && hasSecure && helperMethod == null) {
                        helperMethod = m
                    }
                }
            }
        }

        val setSurfaceSecureSig = "Landroid/view/SurfaceView;->setSecure(Z)V"
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hits = cls.methods.any { m ->
                m.implementation?.instructions?.any { ins ->
                    ins.opcode != Opcode.INVOKE_SUPER && ins.opcode != Opcode.INVOKE_SUPER_RANGE &&
                        ins.igMethodRef()?.toString().let {
                            it == SET_WINDOW_FLAGS || it == ADD_WINDOW_FLAGS || it == setSurfaceSecureSig
                        }
                } == true
            }
            if (!hits) return@classDefForEach
            mutableClassDefBy(cls).methods.forEach { m ->
                val code = m.implementation?.instructions?.toList() ?: return@forEach
                code.forEachIndexed { idx, ins ->
                    if (ins.opcode == Opcode.INVOKE_SUPER || ins.opcode == Opcode.INVOKE_SUPER_RANGE) return@forEachIndexed
                    val ref = ins.igMethodRef()?.toString() ?: return@forEachIndexed
                    val target = when (ref) {
                        SET_WINDOW_FLAGS -> "$PRIVACY_DM_CLASS->setWindowFlags(Landroid/view/Window;II)V"
                        ADD_WINDOW_FLAGS -> "$PRIVACY_DM_CLASS->addWindowFlags(Landroid/view/Window;I)V"
                        setSurfaceSecureSig -> "$PRIVACY_DM_CLASS->setSurfaceSecure(Landroid/view/SurfaceView;Z)V"
                        else -> return@forEachIndexed
                    }
                    val isRange = ins.opcode.name.endsWith("_RANGE")
                    m.replaceInstruction(
                        idx,
                        "invoke-static${if (isRange) "/range" else ""} { ${ins.igRegisterList()} }, $target",
                    )
                }
            }
        }

        helperMethod?.let { found ->
            val mut = mutableClassDefBy(found.definingClass).methods.single {
                it.name == found.name && it.returnType == found.returnType && it.parameterTypes == found.parameterTypes
            }
            if (!mut.igBranchesToEntry() && mut.igLocalCount() >= 1) {
                mut.igReturnVoidIf(PRIVACY_DM_CLASS, "shouldLiftScreenshotBlock")
            }
        }
    }
}

// ── 24. Sanitize Sharing Links ───────────────────────────────────────────────

@Suppress("unused")
val sanitizeShareLinksPatch = bytecodePatch(
    name = "Sanitize sharing links",
    description = "Strips tracking parameters (igsh, igshid, utm_*, fbclid, si) from copied and shared Instagram links while preserving img_index and comment_id. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SANITIZE_SHARE_LINKS)
        ensureShareLinksHook()
    }
}

// ── 25. Custom Sharing Domain ────────────────────────────────────────────────

@Suppress("unused")
val customSharingDomainPatch = bytecodePatch(
    name = "Custom sharing domain",
    description = "Rewrites copied and shared instagram.com URLs to a validated custom embed domain such as kkinstagram.com or ddinstagram.com. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.CUSTOM_SHARING_DOMAIN)
        ensureShareLinksHook()
    }
}

// ── 26. Open Links in External Browser (Hardened http/https Allowlist) ───────

private val START_ACTIVITY_TARGETS = setOf(
    "Landroid/content/Context;->startActivity(Landroid/content/Intent;)V",
    "Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V",
)

@Suppress("unused")
val openLinksExternallyPatch = bytecodePatch(
    name = "Open links in external browser",
    description = "Bypasses Instagram's in-app browser, unwraps l.instagram.com redirectors with strict URI host parsing, and enforces http/https + CATEGORY_BROWSABLE. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.OPEN_LINKS_EXTERNALLY)
        ensureShareLinksHook()

        // 1) Hook kept BrowserLiteInMainProcessIGActivity.onCreate & onNewIntent right after super
        val iabDesc = "Lcom/instagram/inappbrowser/fragments/BrowserLiteInMainProcessIGActivity;"
        mutableClassDefByOrNull(iabDesc)?.let { iabCls ->
            fun hookIabMethod(methodName: String, paramType: String, helperCall: String, rangeArgs: String) {
                val m = iabCls.methods.singleOrNull {
                    it.name == methodName && it.returnType == "V" &&
                        it.parameterTypes.map(Any::toString) == listOf(paramType) && it.implementation != null
                } ?: return
                val code = m.instructions.toList()
                val superIdx = code.indices.firstOrNull { i ->
                    val ins = code[i]
                    (ins.opcode == Opcode.INVOKE_SUPER || ins.opcode == Opcode.INVOKE_SUPER_RANGE) &&
                        ins.igMethodRef()?.let { r ->
                            r.name == methodName && r.parameterTypes.map(Any::toString) == listOf(paramType)
                        } == true &&
                        // Skip handoff paths that call finish() immediately after super
                        (i + 1 until minOf(i + 40, code.size)).none { j ->
                            code[j].igMethodRef()?.let { r ->
                                r.name == "finish" && r.parameterTypes.isEmpty() && r.returnType == "V"
                            } == true
                        }
                } ?: return
                // Ensure neither p0 (this) nor p1 (Bundle/Intent) is overwritten before superCall
                val thisV = m.igLocalCount()
                val arg1V = m.igParamVReg(0)
                val writtenBeforeSuper = HashSet<Int>()
                for (j in 0 until superIdx) {
                    writtenBeforeSuper.addAll(code[j].igWrittenRegs())
                }
                if (thisV in writtenBeforeSuper || arg1V in writtenBeforeSuper || m.igLocalCount() < 1) return

                // Pick a local v0..v15 NEVER written before superIdx (guaranteed dead at superIdx + 1 regardless of CFG)
                val maxLocal = minOf(m.igLocalCount(), 16)
                val freeReg = (0 until maxLocal).firstOrNull { it !in writtenBeforeSuper } ?: return

                // Find balanced trace close only if every arg of lastClose is defined by (lastClose - 1) or before superIdx
                val tracerCls = (0 until superIdx).firstNotNullOfOrNull { j ->
                    if (code[j].opcode == Opcode.INVOKE_STATIC && code[j].igMethodRef()?.returnType == "I") {
                        code[j].igMethodRef()?.definingClass
                    } else null
                }
                val traceCloseIdx = if (tracerCls != null) {
                    val closes = code.indices.filter { j ->
                        j > superIdx && code[j].opcode == Opcode.INVOKE_STATIC &&
                            code[j].igMethodRef()?.let { it.definingClass == tracerCls && it.returnType == "V" } == true &&
                            code.getOrNull(j + 1)?.opcode == Opcode.RETURN_VOID
                    }
                    val lastClose = closes.lastOrNull()
                    if (lastClose != null && lastClose > superIdx + 1 &&
                        code[lastClose - 1].opcode in setOf(Opcode.CONST, Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST_HIGH16)
                    ) {
                        val setAtPrev = code[lastClose - 1].igWrittenRegs().toSet()
                        val closeArgs = code[lastClose].igArgRegs()
                        val safeArgs = closeArgs.all { arg -> arg in setAtPrev || arg in writtenBeforeSuper }
                        if (safeArgs) lastClose - 1 else null
                    } else null
                } else null

                if (traceCloseIdx != null) {
                    m.addInstructionsWithLabels(
                        superIdx + 1,
                        """
                            invoke-static/range { $rangeArgs }, $helperCall
                            move-result v$freeReg
                            if-nez v$freeReg, :ig_iab_handled
                        """.trimIndent(),
                        ExternalLabel("ig_iab_handled", m.getInstruction(traceCloseIdx)),
                    )
                } else {
                    m.addInstructionsWithLabels(
                        superIdx + 1,
                        """
                            invoke-static/range { $rangeArgs }, $helperCall
                            move-result v$freeReg
                            if-eqz v$freeReg, :ig_iab_keep
                            return-void
                        """.trimIndent(),
                        ExternalLabel("ig_iab_keep", m.getInstruction(superIdx + 1)),
                    )
                }
            }
            hookIabMethod(
                "onCreate",
                "Landroid/os/Bundle;",
                "$PRIVACY_DM_CLASS->redirectInAppBrowserOnCreate(Landroid/app/Activity;)Z",
                "p0 .. p0",
            )
            hookIabMethod(
                "onNewIntent",
                "Landroid/content/Intent;",
                "$PRIVACY_DM_CLASS->redirectInAppBrowser(Landroid/app/Activity;Landroid/content/Intent;)Z",
                "p0 .. p1",
            )
        }

        // 2) Also unwrap redirectors on direct startActivity(Intent) calls across app DEX (including Redex classes)
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX) || cls.type == iabDesc) return@classDefForEach
            val hits = cls.methods.any { m ->
                m.implementation?.instructions?.any { ins ->
                    (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        ins.igMethodRef()?.toString() in START_ACTIVITY_TARGETS
                } == true
            }
            if (!hits) return@classDefForEach
            mutableClassDefBy(cls).methods.forEach { m ->
                val code = m.implementation?.instructions?.toList() ?: return@forEach
                code.forEachIndexed { idx, ins ->
                    if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@forEachIndexed
                    if (ins.igMethodRef()?.toString() !in START_ACTIVITY_TARGETS) return@forEachIndexed
                    val isRange = ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE
                    m.replaceInstruction(
                        idx,
                        "invoke-static${if (isRange) "/range" else ""} { ${ins.igRegisterList()} }, $PRIVACY_DM_CLASS->startActivityChecked(Landroid/content/Context;Landroid/content/Intent;)V",
                    )
                }
            }
        }
    }
}

// ── 27. PIN App Lock & Recents Privacy Shield ────────────────────────────────

private val biometricPermissionResourcePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement ?: return@use
            val perms = root.getElementsByTagName("uses-permission")
            val hasBio = (0 until perms.length).any { i ->
                (perms.item(i) as? org.w3c.dom.Element)?.getAttribute("android:name") == "android.permission.USE_BIOMETRIC"
            }
            if (!hasBio) {
                root.appendChild(manifest.igEl("uses-permission", "android:name" to "android.permission.USE_BIOMETRIC"))
            }
        }
    }
}

@Suppress("unused")
val appBiometricLockPatch = bytecodePatch(
    name = "PIN app lock and recents shield",
    description = "Adds non-root PBKDF2-HMAC-SHA256 PIN app lock across Instagram and the X0R Hub, opt-in Strong Biometric unlock, brute-force lockout, and Recents FLAG_SECURE privacy shielding. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch, biometricPermissionResourcePatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.APP_BIOMETRIC_LOCK)
    }
}

// ── 28. Per-App HTTP / SOCKS5 Proxy Router ───────────────────────────────────

@Suppress("unused")
val appProxyRouterPatch = bytecodePatch(
    name = "Per-app HTTP and SOCKS5 proxy",
    description = "Installs a non-root per-app HTTP/SOCKS5 JVM ProxySelector configurable inside Instagram X0R with automatic secret redaction in JSON backups. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.APP_PROXY_ROUTER)
    }
}

// ── 29. Confirm Before Following (+ Skip Redundant Review Sheet) ─────────────

@Suppress("unused")
val confirmBeforeFollowPatch = bytecodePatch(
    name = "Confirm before following",
    description = "Shows a confirmation dialog before following a new account (letting unfollows pass straight through) and automatically skips Instagram's redundant 'Review before following' prompt. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.CONFIRM_BEFORE_FOLLOW)

        // 1) FollowButtonBase.getHelper() -> helperType -> 9-param follow tap action
        val followBase = classDefByOrNull("Lcom/instagram/user/follow/FollowButtonBase;")
        val helperType = followBase?.methods?.singleOrNull {
            it.name == "getHelper" && it.parameterTypes.isEmpty() && it.returnType.startsWith("L")
        }?.returnType
        if (helperType != null) {
            val helperCls = mutableClassDefByOrNull(helperType)
            val tapMethod = helperCls?.methods?.singleOrNull { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) && !AccessFlags.PRIVATE.isSet(m.accessFlags) &&
                    m.returnType == "V" && m.implementation != null &&
                    m.parameterTypes.size == 9 &&
                    listOf(0, 3, 5, 6).all { i -> m.parameterTypes[i].toString().let { it.startsWith("L") || it.startsWith("[") } } &&
                    m.parameterTypes[1].toString() == USER_SESSION &&
                    m.parameterTypes[2].toString() == MEDIA_CLASS_IG &&
                    m.parameterTypes[4].toString().endsWith("/SearchContext;") &&
                    m.parameterTypes[7].toString() == "Ljava/lang/Double;" &&
                    m.parameterTypes[8].toString() == TEXT
            }
            if (tapMethod != null && tapMethod.igLocalCount() >= 1 && !tapMethod.igBranchesToEntry()) {
                val userType = tapMethod.parameterTypes[6].toString()
                val statusReader = helperCls.methods.singleOrNull { m ->
                    !AccessFlags.STATIC.isSet(m.accessFlags) &&
                        m.parameterTypes.map(Any::toString) == listOf(USER_SESSION, userType) &&
                        m.returnType.startsWith("L") &&
                        classDefByOrNull(m.returnType)?.methods?.any { it.igLoadsString("FollowStatusNotFollowing") } == true
                }
                val btnField = helperCls.fields.singleOrNull { f ->
                    !AccessFlags.STATIC.isSet(f.accessFlags) && f.type.startsWith("L") &&
                        classDefByOrNull(f.type)?.let { fc ->
                            fc.methods.any { it.name == "getHelper" && it.returnType == helperType } &&
                                fc.methods.any { it.name == "getView" && it.returnType == "Landroid/view/View;" }
                        } == true
                }
                val usernameHash = "username".hashCode()
                val treeGetter = helperCls.methods.flatMap { it.implementation?.instructions?.toList().orEmpty() }
                    .let { insns ->
                        insns.indices.firstNotNullOfOrNull { i ->
                            if ((insns[i] as? NarrowLiteralInstruction)?.narrowLiteral == usernameHash) {
                                (i + 1 until minOf(i + 6, insns.size)).firstNotNullOfOrNull { j ->
                                    insns[j].takeIf { it.opcode == Opcode.INVOKE_INTERFACE }?.igMethodRef()?.takeIf { r ->
                                        r.parameterTypes.map(Any::toString) == listOf("I") && r.returnType == TEXT
                                    }
                                }
                            } else null
                        }
                    }
                var userTreeField: com.android.tools.smali.dexlib2.iface.reference.FieldReference? = null
                if (treeGetter != null) {
                    var cur: String? = userType
                    var d = 0
                    while (cur != null && cur.startsWith("L") && d++ < 6) {
                        val uc = classDefByOrNull(cur) ?: break
                        val f = uc.fields.singleOrNull {
                            !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == treeGetter.definingClass
                        }
                        if (f != null) {
                            userTreeField = f
                            break
                        }
                        cur = uc.superclass
                    }
                }
                if (statusReader != null && btnField != null && !AccessFlags.PRIVATE.isSet(statusReader.accessFlags)) {
                    val pTypes = tapMethod.parameterTypes.map(Any::toString)
                    igMakeClassPublic(helperType)
                    igMakeClassPublic(btnField.type)
                    igMakeFieldPublic(btnField)
                    igMakeMethodPublic(statusReader)
                    igMakeMethodPublic(tapMethod)
                    pTypes.forEach(::igMakeClassPublic)
                    val btnViewOp = if (AccessFlags.INTERFACE.isSet(classDefBy(btnField.type).accessFlags)) {
                        "invoke-interface"
                    } else "invoke-virtual"
                    igRewriteStaticStub(
                        INTERACTION_GUARDS_CLASS, "viewOfFollow", listOf("Ljava/lang/Object;"), "Landroid/view/View;", 1,
                        """
                            check-cast p0, $helperType
                            iget-object v0, p0, $btnField
                            if-eqz v0, :null_v
                            $btnViewOp { v0 }, ${btnField.type}->getView()Landroid/view/View;
                            move-result-object v0
                            return-object v0
                            :null_v
                            const/4 v0, 0x0
                            return-object v0
                        """,
                    )
                    igRewriteStaticStub(
                        INTERACTION_GUARDS_CLASS, "statusOfFollow",
                        listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"), "Ljava/lang/Object;", 1,
                        """
                            check-cast p0, $helperType
                            check-cast p1, $USER_SESSION
                            check-cast p2, $userType
                            invoke-virtual { p0, p1, p2 }, $helperType->${statusReader.name}($USER_SESSION$userType)${statusReader.returnType}
                            move-result-object v0
                            return-object v0
                        """,
                    )
                    if (treeGetter != null && userTreeField != null) {
                        igMakeFieldPublic(userTreeField)
                        igMakeClassPublic(treeGetter.definingClass)
                        igRewriteStaticStub(
                            INTERACTION_GUARDS_CLASS, "usernameOfFollow",
                            listOf("Ljava/lang/Object;", "I"), TEXT, 1,
                            """
                                if-eqz p0, :null_u
                                check-cast p0, ${userTreeField.definingClass}
                                iget-object v0, p0, $userTreeField
                                if-eqz v0, :null_u
                                invoke-interface { v0, p1 }, $treeGetter
                                move-result-object v0
                                return-object v0
                                :null_u
                                const/4 v0, 0x0
                                return-object v0
                            """,
                        )
                    }
                    igRewriteStaticStub(
                        INTERACTION_GUARDS_CLASS, "replayFollow",
                        listOf(
                            "Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;",
                            "Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;",
                            "Ljava/lang/Double;", TEXT,
                        ),
                        "V", 0,
                        """
                            check-cast p0, $helperType
                            check-cast p1, ${pTypes[0]}
                            check-cast p2, ${pTypes[1]}
                            check-cast p3, ${pTypes[2]}
                            check-cast p4, ${pTypes[3]}
                            check-cast p5, ${pTypes[4]}
                            check-cast p6, ${pTypes[5]}
                            check-cast p7, ${pTypes[6]}
                            invoke-virtual/range { p0 .. p9 }, $helperType->${tapMethod.name}(${pTypes.joinToString("")})V
                            return-void
                        """,
                    )
                    tapMethod.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static/range { p0 .. p9 }, $INTERACTION_GUARDS_CLASS->holdFollow(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Double;Ljava/lang/String;)Z
                            move-result v0
                            if-eqz v0, :ig_orig_follow
                            return-void
                        """.trimIndent(),
                        ExternalLabel("ig_orig_follow", tapMethod.getInstruction(0)),
                    )
                }
            }
        }

        // 2) Skip "Review this account before following" sheet
        val onClick = "Landroid/content/DialogInterface\$OnClickListener;"
        Fingerprint(
            returnType = "V",
            parameters = listOf("Landroid/content/Context;", onClick, onClick, USER_SESSION, "L", "L"),
            custom = { m, _ ->
                AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.parameterTypes.drop(4).map(Any::toString).none { it.startsWith("Ljava/") || it.startsWith("Landroid/") }
            },
        ).methodOrNull?.apply {
            if (igLocalCount() >= 1 && !igBranchesToEntry()) {
                addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p1 .. p1 }, $INTERACTION_GUARDS_CLASS->skipFollowReviewSheet(Ljava/lang/Object;)Z
                        move-result v0
                        if-eqz v0, :ig_orig_review
                        return-void
                    """.trimIndent(),
                    ExternalLabel("ig_orig_review", getInstruction(0)),
                )
            }
        }
    }
}

// ── 30. Do Not Save Recent Searches ──────────────────────────────────────────

@Suppress("unused")
val dontSaveRecentSearchesPatch = bytecodePatch(
    name = "Do not save recent searches",
    description = "Prevents Instagram from registering search clicks on the server or writing them into the local RecentSearchCache. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.DONT_SAVE_RECENT_SEARCHES)

        // 1) Server registration ("fbsearch/register_recent_search_click/")
        Fingerprint(
            returnType = "V",
            parameters = listOf(USER_SESSION, TEXT, TEXT, "I"),
            custom = { m, _ -> m.igLoadsString("fbsearch/register_recent_search_click/") },
        ).methodOrNull?.igReturnVoidIf(NETWORK_FEED_CLASS, "shouldSkipRecentSearchSave")

        // 2) Local cache writer ("RecentSearchCache" + "Error saving recent searches. Clearing results.")
        var cacheCls: com.android.tools.smali.dexlib2.iface.ClassDef? = null
        classDefForEach { cls ->
            if (cacheCls != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (cls.methods.any { it.igLoadsString("RecentSearchCache") } &&
                cls.methods.any { it.igLoadsString("Error saving recent searches. Clearing results.") }
            ) {
                cacheCls = cls
            }
        }
        cacheCls?.let { cc ->
            mutableClassDefBy(cc).methods.singleOrNull { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" &&
                    m.parameterTypes.map(Any::toString) == listOf("Ljava/lang/Object;") &&
                    m.implementation?.instructions?.any {
                        it.igMethodRef()?.toString() == "Ljava/util/List;->add(ILjava/lang/Object;)V"
                    } == true
            }?.igReturnVoidIf(NETWORK_FEED_CLASS, "shouldSkipRecentSearchSave")
        }
    }
}

// ── 31. Keep Photo Locations From Instagram (Wave 4) ─────────────────────────

private const val IG_MEDIA_LOC_FAILED = "Could not extract media location."
private const val IG_GPS_LATITUDE = "GPSLatitude"
private const val IG_REQUIRE_ORIGINAL = "Landroid/provider/MediaStore;->setRequireOriginal(Landroid/net/Uri;)Landroid/net/Uri;"

@Suppress("unused")
val hideGalleryLocationsPatch = bytecodePatch(
    name = "Keep photo locations from Instagram",
    description = "Prevents Instagram from reading GPS coordinates from gallery photos and videos across all MediaStore.setRequireOriginal callers, gallery items, and EXIF GPS tag readers. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_GALLERY_LOCATIONS)

        fun toMutable(stock: Method): app.morphe.patcher.util.proxy.mutableTypes.MutableMethod {
            val sig = stock.parameterTypes.map(Any::toString)
            return mutableClassDefBy(stock.definingClass).methods.single {
                it.name == stock.name && it.returnType == stock.returnType && it.parameterTypes.map(Any::toString) == sig
            }
        }

        // Route 1: APK-wide 1-for-1 bridge replacing ALL MediaStore.setRequireOriginal(Uri) calls (zero IF_EQZ hazard!)
        val origOwners = linkedSetOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hits = cls.methods.any { m ->
                m.implementation?.instructions?.any { ins ->
                    (ins.opcode == Opcode.INVOKE_STATIC || ins.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                        ins.igMethodRef()?.toString() == IG_REQUIRE_ORIGINAL
                } == true
            }
            if (hits) origOwners += cls.type
        }
        var rewrittenOrigCalls = 0
        for (ownerType in origOwners) {
            val mutCls = mutableClassDefBy(ownerType)
            for (m in mutCls.methods) {
                val code = m.implementation?.instructions?.toList() ?: continue
                code.forEachIndexed { idx, ins ->
                    if ((ins.opcode == Opcode.INVOKE_STATIC || ins.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                        ins.igMethodRef()?.toString() == IG_REQUIRE_ORIGINAL
                    ) {
                        val isRange = ins.opcode == Opcode.INVOKE_STATIC_RANGE
                        m.replaceInstruction(
                            idx,
                            "invoke-static${if (isRange) "/range" else ""} { ${ins.igRegisterList()} }, $PRIVACY_DM_CLASS->filterMediaStoreRequireOriginal(Landroid/net/Uri;)Landroid/net/Uri;",
                        )
                        rewrittenOrigCalls++
                    }
                }
            }
        }
        if (rewrittenOrigCalls == 0) {
            throw PatchException("Keep photo locations: No MediaStore.setRequireOriginal(Uri) call sites matched in APK.")
        }

        // Route 2: Gallery item location reader ("Could not extract media location.", instance (ContentResolver)[D)
        val itemCandidates = mutableListOf<Method>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (!AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "[D" &&
                    m.parameterTypes.map(Any::toString) == listOf("Landroid/content/ContentResolver;") &&
                    m.igLoadsString(IG_MEDIA_LOC_FAILED)
                ) {
                    itemCandidates += m
                }
            }
        }
        val galleryItem = toMutable(
            itemCandidates.singleOrNull()
                ?: throw PatchException("Keep photo locations: Expected 1 gallery item location reader, found ${itemCandidates.size}."),
        )
        if (galleryItem.igLocalCount() < 1 || galleryItem.igBranchesToEntry()) {
            throw PatchException("Keep photo locations: Gallery item reader unsafe for entry guard.")
        }
        galleryItem.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $PRIVACY_DM_CLASS->shouldHideGalleryItemLocation()Z
                move-result v0
                if-eqz v0, :ig_orig_gallery_loc
                const/4 v0, 0x0
                return-object v0
            """.trimIndent(),
            ExternalLabel("ig_orig_gallery_loc", galleryItem.getInstruction(0)),
        )

        // Route 3: Static EXIF GPS tag reader ("GPSLatitude", static (L...)[D)
        val exifCandidates = mutableListOf<Method>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "[D" &&
                    m.parameterTypes.size == 1 &&
                    m.parameterTypes[0].toString().startsWith("L") &&
                    m.igLoadsString(IG_GPS_LATITUDE)
                ) {
                    exifCandidates += m
                }
            }
        }
        val exifReader = toMutable(
            exifCandidates.singleOrNull()
                ?: throw PatchException("Keep photo locations: Expected 1 static EXIF GPS reader, found ${exifCandidates.size}."),
        )
        if (exifReader.igLocalCount() < 1 || exifReader.igBranchesToEntry()) {
            throw PatchException("Keep photo locations: EXIF GPS reader unsafe for entry guard.")
        }
        exifReader.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $PRIVACY_DM_CLASS->shouldHideExifLocation()Z
                move-result v0
                if-eqz v0, :ig_orig_exif_loc
                const/4 v0, 0x0
                return-object v0
            """.trimIndent(),
            ExternalLabel("ig_orig_exif_loc", exifReader.getInstruction(0)),
        )
    }
}

// ── 32. Do Not Report Blend Visits (Wave 4) ──────────────────────────────────

private const val IG_BLEND_MEDIAS = "clips/get_blend_medias/"
private const val IG_BLEND_LAST_VISIT = "UpdateBlendLastVisitedTime"

@Suppress("unused")
val ghostBlendVisitsPatch = bytecodePatch(
    name = "Do not report Blend visits",
    description = "Prevents Instagram from notifying chats when you open a Blend by forcing the quiet visitation flag and skipping UpdateBlendLastVisitedTime beacons. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.GHOST_BLEND_VISITS)

        fun toMutable(stock: Method): app.morphe.patcher.util.proxy.mutableTypes.MutableMethod {
            val sig = stock.parameterTypes.map(Any::toString)
            return mutableClassDefBy(stock.definingClass).methods.single {
                it.name == stock.name && it.returnType == stock.returnType && it.parameterTypes.map(Any::toString) == sig
            }
        }

        // Route 1: clips/get_blend_medias/ static request builder boolean visit flag
        val reqCandidates = mutableListOf<Method>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.implementation != null && m.igLoadsString(IG_BLEND_MEDIAS)) reqCandidates += m
            }
        }
        val reqMut = toMutable(
            reqCandidates.singleOrNull()
                ?: throw PatchException("Do not report Blend visits: Expected 1 method loading \"$IG_BLEND_MEDIAS\", found ${reqCandidates.size}."),
        )
        if (!AccessFlags.STATIC.isSet(reqMut.accessFlags) || reqMut.igBranchesToEntry()) {
            throw PatchException("Do not report Blend visits: Blend request builder ${reqMut.definingClass}->${reqMut.name} not static or branches to entry.")
        }
        val pTypes = reqMut.parameterTypes.map(Any::toString)
        val boolIdx = pTypes.indices.filter { pTypes[it] == "Z" }.singleOrNull()
            ?: throw PatchException("Do not report Blend visits: Blend request builder does not take exactly 1 boolean parameter.")
        val flagReg = reqMut.igParamVReg(boolIdx)
        if (flagReg > 255) {
            throw PatchException("Do not report Blend visits: Visit flag register v$flagReg exceeds 8-bit move-result limit.")
        }
        val reqCode = reqMut.instructions.toList()
        val flagCalls = reqCode.indices.filter { flagReg in reqCode[it].igArgRegs() }
        val flagCallIdx = flagCalls.singleOrNull()
            ?: throw PatchException("Do not report Blend visits: Expected 1 call reading visit flag, found ${flagCalls.size}.")
        val flagCallRef = reqCode[flagCallIdx].igMethodRef()
        val flagCallArgs = reqCode[flagCallIdx].igArgRegs()
        if (flagCallRef == null || flagCallRef.returnType != "V" ||
            flagCallRef.parameterTypes.map(Any::toString) != listOf("Ljava/lang/String;", "Z") ||
            flagCallArgs.size < 2 || flagCallArgs.last() != flagReg ||
            (0 until flagCallIdx).any { flagReg in reqCode[it].igWrittenRegs() }
        ) {
            throw PatchException("Do not report Blend visits: Visit flag usage shape changed in ${reqMut.definingClass}->${reqMut.name}.")
        }
        // Verify the String query parameter key is explicitly "force_disable_visitation_xma" (prevents polarity flip!)
        var traceReg = flagCallArgs[flagCallArgs.size - 2]
        var tracedKey: String? = null
        for (i in flagCallIdx - 1 downTo 0) {
            val ins = reqCode[i]
            if (traceReg !in ins.igWrittenRegs()) continue
            tracedKey = when {
                ins.opcode == Opcode.MOVE_OBJECT || ins.opcode == Opcode.MOVE_OBJECT_FROM16 || ins.opcode == Opcode.MOVE_OBJECT_16 -> {
                    traceReg = (ins as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction).registerB
                    continue
                }
                ins.opcode == Opcode.MOVE_RESULT_OBJECT -> igStringLoadedAt(reqCode, i - 1)
                else -> igStringLoadedAt(reqCode, i)
            }
            break
        }
        if (tracedKey != "force_disable_visitation_xma") {
            throw PatchException("Do not report Blend visits: Expected query key \"force_disable_visitation_xma\" at blend flag call, found \"$tracedKey\".")
        }
        reqMut.addInstructions(
            0,
            """
                invoke-static/range { v$flagReg .. v$flagReg }, $PRIVACY_DM_CLASS->shouldHideBlendVisitFlag(I)Z
                move-result v$flagReg
            """.trimIndent(),
        )

        // Route 2: UpdateBlendLastVisitedTime coroutine step early Unit return (pooled-aware, liveness-checked, enum-safe!)
        val visitCandidates = mutableListOf<Method>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.implementation != null && m.igLoadsString(IG_BLEND_LAST_VISIT)) visitCandidates += m
            }
        }
        val visitMut = toMutable(
            visitCandidates.singleOrNull()
                ?: throw PatchException("Do not report Blend visits: Expected 1 method loading \"$IG_BLEND_LAST_VISIT\", found ${visitCandidates.size}."),
        )
        if (visitMut.returnType != "Ljava/lang/Object;") {
            throw PatchException("Do not report Blend visits: ${visitMut.definingClass}->${visitMut.name} returns ${visitMut.returnType}, expected Object.")
        }
        val vCode = visitMut.instructions.toList()
        val loadIdx = vCode.indices.filter { idx -> igStringLoadedAt(vCode, idx) == IG_BLEND_LAST_VISIT }.singleOrNull()
            ?: throw PatchException("Do not report Blend visits: Expected 1 load of \"$IG_BLEND_LAST_VISIT\".")
        val injectIdx = if (vCode[loadIdx].opcode == Opcode.CONST_STRING || vCode[loadIdx].opcode == Opcode.CONST_STRING_JUMBO) {
            loadIdx
        } else {
            // Pooled call: inject ahead of the preceding const integer argument load
            (loadIdx - 1).coerceAtLeast(0)
        }
        if (injectIdx in visitMut.igJumpTargets()) {
            throw PatchException("Do not report Blend visits: Branch targets \"$IG_BLEND_LAST_VISIT\" load.")
        }
        // Exclude enum classes (e.g. CoroutineSingletons.COROUTINE_SUSPENDED) when resolving Unit.INSTANCE!
        val unitSingletons = vCode.indices.drop(1).mapNotNull { idx ->
            val prev = vCode[idx - 1]
            val f = prev.igFieldRef()
            val ownerCd = f?.let { classDefByOrNull(it.definingClass) }
            val isEnum = ownerCd != null && (AccessFlags.ENUM.isSet(ownerCd.accessFlags) || ownerCd.superclass == "Ljava/lang/Enum;")
            if (prev.opcode == Opcode.SGET_OBJECT && f != null && f.type == f.definingClass && !isEnum &&
                vCode[idx].opcode == Opcode.RETURN_OBJECT &&
                (vCode[idx] as OneRegisterInstruction).registerA == (prev as OneRegisterInstruction).registerA
            ) {
                "${f.definingClass}->${f.name}:${f.type}"
            } else null
        }.distinct()
        val unitField = unitSingletons.singleOrNull()
            ?: throw PatchException("Do not report Blend visits: Expected 1 non-enum Unit singleton return in ${visitMut.definingClass}->${visitMut.name}, found ${unitSingletons.size}.")
        val liveAtInject = RegisterLiveness.of(visitMut).liveInto(injectIdx)
        val candReg = (vCode[loadIdx] as? OneRegisterInstruction)?.registerA
        val deadReg = if (candReg != null && candReg <= 255 && candReg !in liveAtInject) {
            candReg
        } else {
            (0 until minOf(256, visitMut.igLocalCount())).firstOrNull { it !in liveAtInject }
                ?: throw PatchException("Do not report Blend visits: No dead register at ${visitMut.definingClass}->${visitMut.name}@$injectIdx.")
        }
        visitMut.addInstructionsWithLabels(
            injectIdx,
            """
                invoke-static { }, $PRIVACY_DM_CLASS->shouldSkipBlendVisitTime()Z
                move-result v$deadReg
                if-eqz v$deadReg, :ig_send_blend_visit_time
                sget-object v$deadReg, $unitField
                return-object v$deadReg
            """.trimIndent(),
            ExternalLabel("ig_send_blend_visit_time", visitMut.getInstruction(injectIdx)),
        )
    }
}
