// patches/src/main/kotlin/app/zaxor/patches/instagram/dm/InstagramWaveODmPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 15 Wave O Direct Messages & Privacy patches for Instagram X0R
// Zero hardcoded obfuscated class names and zero hardcoded resource hex IDs.

package app.zaxor.patches.instagram.dm

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.instagram.settings.instagramSettingsMenuPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_DM
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_PRIVACY
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_PREFIX
import app.zaxor.patches.instagram.shared.InstagramConstants.WAVE_O_DM_PROFILE_CLASS
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureInboxSectionsFilterHooked
import app.zaxor.patches.instagram.shared.ensureTigonNetworkBlockedHook
import app.zaxor.patches.instagram.shared.ensureWaveODirectThreadHooks
import app.zaxor.patches.instagram.shared.ensureWaveOStoryLikeHook
import app.zaxor.patches.instagram.shared.igAnswerFlagLoads
import app.zaxor.patches.instagram.shared.igArgRegs
import app.zaxor.patches.instagram.shared.igFindFlagLoads
import app.zaxor.patches.instagram.shared.igFindFreeLocalsAt
import app.zaxor.patches.instagram.shared.igJumpTargets
import app.zaxor.patches.instagram.shared.igLoadsLiteral
import app.zaxor.patches.instagram.shared.igLoadsString
import app.zaxor.patches.instagram.shared.igLocalCount
import app.zaxor.patches.instagram.shared.igMethodRef
import app.zaxor.patches.instagram.shared.igParamVReg
import app.zaxor.patches.instagram.shared.igResourceIdOrNull
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction

private const val CALL_ENTITY_DESC = "Lcom/instagram/rtc/signaling/models/RtcConnectionEntity;"
private const val INCOMING_CALL_ACTION = "rtc_call_activity_intent_action_incoming_call"
private const val SWIPE_CHAT_REELS_FLAG = 0x81148600007260L

// ── 1. Android Chat Bubbles ──────────────────────────────────────────────────

@Suppress("unused")
val chatBubblesPatch = bytecodePatch(
    name = "Android Chat Bubbles",
    description = "Attaches Android 11+ floating Chat Bubble metadata to Direct Message notifications without requiring overlay permissions. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_DM)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveODirectThreadHooks()
        var hooked = 0
        classDefForEach { cd ->
            if (hooked >= 4 || cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            if (!cd.type.contains("direct") && !cd.type.contains("notification")) return@classDefForEach
            for (m in cd.methods) {
                val code = m.implementation?.instructions?.toList() ?: continue
                if (!m.igLoadsString("direct_v2_message") && !m.igLoadsString("ig_direct")) continue
                val buildIdx = code.indexOfFirst { ins ->
                    ins.opcode == Opcode.INVOKE_VIRTUAL &&
                        ins.igMethodRef()?.let { r ->
                            r.definingClass == "Landroid/app/Notification\$Builder;" &&
                                r.name == "build" && r.parameterTypes.isEmpty()
                        } == true
                }
                if (buildIdx <= 0 || buildIdx in m.igJumpTargets()) continue
                val builderReg = code[buildIdx].igArgRegs().firstOrNull() ?: continue
                if (builderReg > 15) continue
                val free = igFindFreeLocalsAt(m, buildIdx, 2, except = listOf(builderReg), highest = 15) ?: continue
                val r0 = free[0]
                val r1 = free[1]
                val mut = mutableClassDefBy(cd.type).methods.single {
                    it.name == m.name && it.returnType == m.returnType &&
                        it.parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
                }
                val strParamIdx = m.parameterTypes.indexOfFirst { it.toString() == "Ljava/lang/String;" }
                val strParamReg = if (strParamIdx >= 0) m.igParamVReg(strParamIdx) else -1
                val strClobbered = strParamReg < 0 || strParamReg == builderReg || (0 until buildIdx).any { i ->
                    val ins = code[i]
                    ins is OneRegisterInstruction && (
                        (ins.opcode.setsRegister() && ins.registerA == strParamReg) ||
                            (ins.opcode.setsWideRegister() && ins.registerA + 1 == strParamReg)
                        )
                }
                val threadArgSetup = if (!strClobbered) {
                    "move-object/from16 v$r0, v$strParamReg"
                } else {
                    "const-string v$r0, \"direct_v2_thread\""
                }
                mut.addInstructions(
                    buildIdx,
                    """
                        $threadArgSetup
                        const/4 v$r1, 0x0
                        invoke-static { v$builderReg, v$r0, v$r1 }, $WAVE_O_DM_PROFILE_CLASS->attachChatBubble(Landroid/app/Notification${'$'}Builder;Ljava/lang/String;Ljava/lang/CharSequence;)V
                    """.trimIndent(),
                )
                hooked++
                break
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.CHAT_BUBBLES)
    }
}

// ── 2. Call Blocker ──────────────────────────────────────────────────────────

@Suppress("unused")
val callBlockerPatch = bytecodePatch(
    name = "Call blocker",
    description = "Silently drops incoming Instagram audio and video calls matching your allowlist/blocklist rules so your phone never rings. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val rings = mutableListOf<Method>()
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null || m.returnType != "V") continue
                if (m.parameterTypes.any { it.toString() == CALL_ENTITY_DESC } && m.igLoadsString(INCOMING_CALL_ACTION)) {
                    rings += m
                }
            }
        }
        rings.firstOrNull()?.let { target ->
            if (target.igLocalCount() >= 1 && 0 !in target.igJumpTargets()) {
                val pIdx = target.parameterTypes.indexOfFirst { it.toString() == CALL_ENTITY_DESC }
                val entityVReg = target.igParamVReg(pIdx)
                val mut = mutableClassDefBy(target.definingClass).methods.single {
                    it.name == target.name && it.returnType == "V" &&
                        it.parameterTypes.map(Any::toString) == target.parameterTypes.map(Any::toString)
                }
                val first = mut.getInstruction(0)
                mut.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { v$entityVReg .. v$entityVReg }, $WAVE_O_DM_PROFILE_CLASS->shouldBlockIncomingCall(Ljava/lang/Object;)Z
                        move-result v0
                        if-eqz v0, :waveo_call_keep
                        return-void
                    """.trimIndent(),
                    ExternalLabel("waveo_call_keep", first),
                )
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.CALL_BLOCKER)
    }
}

// ── 3. Copy Chat Button Links ────────────────────────────────────────────────

@Suppress("unused")
val copyChatButtonLinksPatch = bytecodePatch(
    name = "Copy chat button links",
    description = "Copies hidden URLs behind Direct Message CTA buttons and action cards directly to your clipboard with tracking stripped. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_DM)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveODirectThreadHooks()
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null || m.returnType != "Z") continue
                if (!m.igLoadsString("direct_thread_cta_click") && !m.igLoadsString("cta_link_url")) continue
                val strIdx = m.parameterTypes.indexOfFirst { it.toString() == "Ljava/lang/String;" }
                if (strIdx < 0 || m.igLocalCount() < 2 || 0 in m.igJumpTargets()) continue
                val urlReg = m.igParamVReg(strIdx)
                if (urlReg > 15) continue
                val mut = mutableClassDefBy(cd.type).methods.single {
                    it.name == m.name && it.returnType == "Z" &&
                        it.parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
                }
                val first = mut.getInstruction(0)
                mut.addInstructionsWithLabels(
                    0,
                    """
                        const/4 v0, 0x0
                        const/4 v1, 0x0
                        invoke-static { v0, v1, v$urlReg }, $WAVE_O_DM_PROFILE_CLASS->onChatButtonLinkPicked(Landroid/app/Activity;Ljava/lang/Object;Ljava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :waveo_cta_orig
                        const/4 v0, 0x1
                        return v0
                    """.trimIndent(),
                    ExternalLabel("waveo_cta_orig", first),
                )
                return@classDefForEach
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.COPY_CHAT_BUTTON_LINKS)
    }
}

// ── 4. Block Ghost Actions Guard ─────────────────────────────────────────────

@Suppress("unused")
val blockGhostActionsPatch = bytecodePatch(
    name = "Block ghost-breaking actions",
    description = "Guards accidental likes, story reactions, replies, comments, shares, and posts while Ghost Mode is active so your cover is never blown. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveOStoryLikeHook()
        // Also guard direct thread send-like / reaction methods loading "direct_message_like"
        var guarded = 0
        classDefForEach { cd ->
            if (guarded >= 3 || cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null || m.returnType != "V" || m.igLocalCount() < 1 || 0 in m.igJumpTargets()) continue
                val hookMethod = when {
                    m.igLoadsString("direct_message_like") -> "blockGhostLike"
                    m.igLoadsString("direct_story_reply_send") -> "blockGhostReply"
                    m.igLoadsString("direct_share_sheet_send") -> "blockGhostShare"
                    else -> null
                } ?: continue
                val mut = mutableClassDefBy(cd.type).methods.single {
                    it.name == m.name && it.returnType == "V" &&
                        it.parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
                }
                val first = mut.getInstruction(0)
                val smaliCall = when (hookMethod) {
                    "blockGhostLike" -> "$WAVE_O_DM_PROFILE_CLASS->blockGhostLike()Z"
                    "blockGhostReply" -> "$WAVE_O_DM_PROFILE_CLASS->blockGhostReply()Z"
                    else -> "$WAVE_O_DM_PROFILE_CLASS->blockGhostShare()Z"
                }
                mut.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { }, $smaliCall
                        move-result v0
                        if-eqz v0, :waveo_ghost_allow
                        return-void
                    """.trimIndent(),
                    ExternalLabel("waveo_ghost_allow", first),
                )
                guarded++
                break
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.BLOCK_GHOST_ACTIONS)
    }
}

// ── 5. Frosted Glass Chat & Custom Wallpaper ─────────────────────────────────

@Suppress("unused")
val glassChatAndWallpaperPatch = bytecodePatch(
    name = "Frosted glass chat & wallpaper",
    description = "Applies frosted translucent glass bars and optional custom chat wallpaper styling inside Direct Message threads. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_DM)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveODirectThreadHooks()
        markInstagramFeatureApplied(InstagramFeatureId.GLASS_CHAT_AND_WALLPAPER)
    }
}

// ── 6. Center Chat Header Name ───────────────────────────────────────────────

@Suppress("unused")
val centerChatHeaderPatch = bytecodePatch(
    name = "Center chat header title",
    description = "Centers the recipient title and subtitle cleanly inside the Direct Message thread header bar. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_DM)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveODirectThreadHooks()
        markInstagramFeatureApplied(InstagramFeatureId.CENTER_CHAT_HEADER)
    }
}

// ── 7. Chat History Search, Jump & Export ────────────────────────────────────

@Suppress("unused")
val chatHistoryToolsPatch = bytecodePatch(
    name = "Chat history search & export",
    description = "Captures local thread snippets for instant keyword search, jump-to-date, and offline plain-text export inside Instagram X0R. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_DM)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveODirectThreadHooks()
        markInstagramFeatureApplied(InstagramFeatureId.CHAT_HISTORY_TOOLS)
    }
}

// ── 8. Per-Chat Biometric Lock & Hidden Vault ────────────────────────────────

@Suppress("unused")
val perChatLockAndVaultPatch = bytecodePatch(
    name = "Per-chat biometric lock & vault",
    description = "Locks individual Direct Message conversations behind PIN/biometric verification, hides secret chats, and redacts locked-chat notification previews. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveODirectThreadHooks()
        // Suppress in-app notification banners for locked/hidden chats when banner presenter loads "direct_in_app_notification"
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null || m.returnType != "V" || m.igLocalCount() < 1 || 0 in m.igJumpTargets()) continue
                if (!m.igLoadsString("direct_in_app_notification")) continue
                val mut = mutableClassDefBy(cd.type).methods.single {
                    it.name == m.name && it.returnType == "V" &&
                        it.parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
                }
                val first = mut.getInstruction(0)
                mut.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { }, $WAVE_O_DM_PROFILE_CLASS->shouldBlockInAppBanner()Z
                        move-result v0
                        if-eqz v0, :waveo_banner_ok
                        return-void
                    """.trimIndent(),
                    ExternalLabel("waveo_banner_ok", first),
                )
                return@classDefForEach
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.PER_CHAT_LOCK_AND_VAULT)
    }
}

// ── 9. Swipe Through Reels Sent in Chat ──────────────────────────────────────

@Suppress("unused")
val swipeChatReelsPatch = bytecodePatch(
    name = "Swipe through Reels sent in chat",
    description = "Lets you swipe smoothly between all Reels shared in a DM thread without leaving the player or falling into algorithmic Reels. [Toggle in Settings: Restart]",
    default = true,
) {
    category(CATEGORY_DM)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val loads = igFindFlagLoads("Swipe through Reels sent in chat", SWIPE_CHAT_REELS_FLAG, setOf("Z"), strict = false)
        if (loads.isNotEmpty()) {
            igAnswerFlagLoads(loads.map { it to "$WAVE_O_DM_PROFILE_CLASS->enableSwipeChatReels(I)Z" })
        }
        ensureWaveODirectThreadHooks()
        markInstagramFeatureApplied(InstagramFeatureId.SWIPE_CHAT_REELS)
    }
}

// ── 10. Preview Chats Without Opening ────────────────────────────────────────

@Suppress("unused")
val previewChatsPatch = bytecodePatch(
    name = "Preview chats without opening",
    description = "Enables quick-preview peeking of Direct Message threads without marking messages as read or opening the full conversation. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_DM)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveODirectThreadHooks()
        markInstagramFeatureApplied(InstagramFeatureId.PREVIEW_CHATS)
    }
}

// ── 11. Customize Chat Composer & Plus Menu ──────────────────────────────────

@Suppress("unused")
val customizeChatComposerPatch = bytecodePatch(
    name = "Customize chat composer & plus menu",
    description = "Hides unwanted composer buttons (Meta AI, Stickers, Voice, Camera) and declutters the DM '+' attachment sheet using dynamic resource IDs. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_DM)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveODirectThreadHooks()
        // Resolve composer button IDs dynamically from public.xml (zero hardcoded hex IDs!)
        val metaAiDiscoverId = igResourceIdOrNull(ResourceType.ID, "row_thread_composer_meta_ai_discover")
        val metaAiInvokeId = igResourceIdOrNull(ResourceType.ID, "row_thread_composer_meta_ai_invocation")
        val metaAiVoiceId = igResourceIdOrNull(ResourceType.ID, "row_thread_composer_meta_ai_voice")
        val targetIds = listOfNotNull(metaAiDiscoverId, metaAiInvokeId, metaAiVoiceId).toSet()
        if (targetIds.isNotEmpty()) {
            var hooked = 0
            classDefForEach { cd ->
                if (hooked >= 2 || cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
                for (m in cd.methods) {
                    if (m.implementation == null || m.returnType != "Z" || m.igLocalCount() < 2 || 0 in m.igJumpTargets()) continue
                    val matchedTag = when {
                        metaAiDiscoverId != null && m.igLoadsLiteral(metaAiDiscoverId) -> "META_AI_IMAGINE"
                        metaAiInvokeId != null && m.igLoadsLiteral(metaAiInvokeId) -> "META_AI_IMAGINE"
                        metaAiVoiceId != null && m.igLoadsLiteral(metaAiVoiceId) -> "META_AI_VOICE"
                        else -> null
                    }
                    if (matchedTag != null) {
                        val mut = mutableClassDefBy(cd.type).methods.single {
                            it.name == m.name && it.returnType == "Z" &&
                                it.parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
                        }
                        val first = mut.getInstruction(0)
                        mut.addInstructionsWithLabels(
                            0,
                            """
                                const-string v0, "$matchedTag"
                                const/4 v1, 0x1
                                invoke-static { v0, v1 }, $WAVE_O_DM_PROFILE_CLASS->shouldShowComposerButton(Ljava/lang/Object;I)Z
                                move-result v0
                                if-nez v0, :waveo_comp_orig
                                return v0
                            """.trimIndent(),
                            ExternalLabel("waveo_comp_orig", first),
                        )
                        hooked++
                        break
                    }
                }
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.CUSTOMIZE_CHAT_COMPOSER)
    }
}

// ── 12. Hide Inbox Search Bar & New Message Button ───────────────────────────

@Suppress("unused")
val hideInboxSearchAndComposePatch = bytecodePatch(
    name = "Hide inbox search & compose button",
    description = "Removes the inbox Meta AI search pill and/or top-right New Message button for a minimal Direct inbox. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_DM)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureInboxSectionsFilterHooked()
        ensureWaveODirectThreadHooks()
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_INBOX_SEARCH_AND_COMPOSE)
    }
}

// ── 13. Mark View-Once Media Clearly ─────────────────────────────────────────

@Suppress("unused")
val markViewOnceMediaPatch = bytecodePatch(
    name = "Mark view-once media badges",
    description = "Tags ephemeral view-once and replayable DM photos/videos clearly before you tap so you never accidentally trigger a one-time view. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_DM)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveODirectThreadHooks()
        markInstagramFeatureApplied(InstagramFeatureId.MARK_VIEW_ONCE_MEDIA)
    }
}

// ── 14. Send Keyboard GIFs (Gboard / SwiftKey) ───────────────────────────────

@Suppress("unused")
val sendKeyboardGifsPatch = bytecodePatch(
    name = "Send keyboard GIFs directly",
    description = "Unblocks sending animated GIFs directly from Android keyboards (Gboard, SwiftKey, Samsung Keyboard) inside Instagram DMs. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_DM)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        var hooked = 0
        classDefForEach { cd ->
            if (hooked >= 2 || cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null) continue
                if (m.returnType == "Z" && m.igLoadsString("image/gif") && m.igLoadsString("direct_v2/threads/broadcast/")) {
                    val code = m.implementation!!.instructions.toList()
                    val retIndices = code.indices.filter { code[it].opcode == Opcode.RETURN }.reversed()
                    if (retIndices.isNotEmpty()) {
                        val mut = mutableClassDefBy(cd.type).methods.single {
                            it.name == m.name && it.returnType == "Z" &&
                                it.parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
                        }
                        for (retIdx in retIndices) {
                            val reg = (code[retIdx] as OneRegisterInstruction).registerA
                            mut.replaceInstruction(
                                retIdx,
                                "invoke-static/range { v$reg .. v$reg }, $WAVE_O_DM_PROFILE_CLASS->isUnsupportedGif(Z)Z",
                            )
                            mut.addInstructions(
                                retIdx + 1,
                                """
                                    move-result v$reg
                                    return v$reg
                                """.trimIndent(),
                            )
                        }
                        hooked++
                    }
                }
            }
        }
        ensureWaveODirectThreadHooks()
        markInstagramFeatureApplied(InstagramFeatureId.SEND_KEYBOARD_GIFS)
    }
}

// ── 15. Manual Mark-as-Read, Shorter Active-Now & Hide Spam Folder ───────────

@Suppress("unused")
val manualReadAndInboxToolsPatch = bytecodePatch(
    name = "Manual read, Active-Now timer & hide Spam folder",
    description = "Adds per-chat manual Mark as Read override while Ghost Seen is on, customizable Active-Now online timeout, and hides the inbox Spam folder row. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_DM)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureTigonNetworkBlockedHook()
        ensureWaveODirectThreadHooks()

        // Hook Shorter Active-Now timeout literal (300_000L ms = 5 min threshold in presence helpers)
        val fiveMinMs = 300_000L
        var hookedPresence = 0
        classDefForEach { cd ->
            if (hookedPresence >= 2 || cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            if (!cd.type.contains("presence", ignoreCase = true) && !cd.type.contains("direct", ignoreCase = true)) return@classDefForEach
            for (m in cd.methods) {
                val code = m.implementation?.instructions?.toList() ?: continue
                if (!m.igLoadsString("active_now") && !m.igLoadsString("presence")) continue
                val litIdx = code.indexOfFirst { ins ->
                    (ins.opcode == Opcode.CONST_WIDE || ins.opcode == Opcode.CONST_WIDE_32) &&
                        (ins as? WideLiteralInstruction)?.wideLiteral == fiveMinMs
                }
                if (litIdx < 0 || (litIdx + 1) in m.igJumpTargets()) continue
                val reg = (code[litIdx] as OneRegisterInstruction).registerA
                val mut = mutableClassDefBy(cd.type).methods.single {
                    it.name == m.name && it.returnType == m.returnType &&
                        it.parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
                }
                mut.addInstructions(
                    litIdx + 1,
                    """
                        invoke-static/range { v$reg .. v${reg + 1} }, $WAVE_O_DM_PROFILE_CLASS->activeNowTimeoutMs(J)J
                        move-result-wide v$reg
                    """.trimIndent(),
                )
                hookedPresence++
                break
            }
        }

        // Resolve spam folder layout dynamically from public.xml
        val spamRowLayoutId = igResourceIdOrNull(ResourceType.LAYOUT, "pending_threads_spam_folder_row")
        if (spamRowLayoutId != null) {
            classDefForEach { cd ->
                if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
                for (m in cd.methods) {
                    if (m.implementation == null || m.returnType != "Z" || m.igLocalCount() < 1 || 0 in m.igJumpTargets()) continue
                    if (m.igLoadsLiteral(spamRowLayoutId)) {
                        val mut = mutableClassDefBy(cd.type).methods.single {
                            it.name == m.name && it.returnType == "Z" &&
                                it.parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
                        }
                        val first = mut.getInstruction(0)
                        mut.addInstructionsWithLabels(
                            0,
                            """
                                invoke-static { }, $WAVE_O_DM_PROFILE_CLASS->shouldHideSpamFolderRow()Z
                                move-result v0
                                if-nez v0, :waveo_spam_hide
                                goto :waveo_spam_orig
                                :waveo_spam_hide
                                const/4 v0, 0x0
                                return v0
                            """.trimIndent(),
                            ExternalLabel("waveo_spam_orig", first),
                        )
                        return@classDefForEach
                    }
                }
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.MANUAL_READ_AND_INBOX_TOOLS)
    }
}
