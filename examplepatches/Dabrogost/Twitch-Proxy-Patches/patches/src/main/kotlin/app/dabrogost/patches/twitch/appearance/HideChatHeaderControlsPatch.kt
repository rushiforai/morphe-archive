package app.dabrogost.patches.twitch.appearance

import app.dabrogost.patches.shared.Constants.TWITCH_COMPATIBILITY
import app.dabrogost.patches.twitch.common.addHelperMethod
import app.dabrogost.patches.twitch.common.constStrings
import app.dabrogost.patches.twitch.common.fieldRef
import app.dabrogost.patches.twitch.common.findSingleClass
import app.dabrogost.patches.twitch.common.hasToStringLiteral
import app.dabrogost.patches.twitch.common.indexOfFirstInsn
import app.dabrogost.patches.twitch.common.ref
import app.dabrogost.patches.twitch.common.replaceMethodBody
import app.dabrogost.patches.twitch.player.enableRnOverlayHideFlag
import app.dabrogost.patches.twitch.player.rnPlayerOverlayBasePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest

private const val UI_HELPERS_TYPE = "Lapp/dabrogost/extension/twitch/ui/UiFilterHelpers;"
private const val HERMES_MAGIC = 0x1f1903c103bc1fc6L
private const val HERMES_MODERN_HEADER_SIZE = 128
private const val OP_GET_BY_ID: Byte = 0x45
private const val OP_LOAD_CONST_TRUE: Byte = 0x95.toByte()
private const val OP_LOAD_CONST_FALSE: Byte = 0x96.toByte()

private val hideChatHeaderControlsResourcesPatch = resourcePatch {
    compatibleWith(TWITCH_COMPATIBILITY)

    execute {
        patchRnCollapsePortraitSupportBar(get("assets/index.android.bundle", copy = true))
    }
}

@Suppress("unused")
val hideChatHeaderControlsPatch = bytecodePatch(
    name = "Hide Subscribe / Gift Sub / Bits controls above chat",
    description = "Hides Subscribe, Gift a Sub, Upgrade Sub, and Bits buttons above chat, collapses the empty portrait bar so chat extends up to the video, and keeps Follow and Notification controls when tapping the stream.",
    default = true,
) {
    compatibleWith(TWITCH_COMPATIBILITY)
    dependsOn(rnPlayerOverlayBasePatch, hideChatHeaderControlsResourcesPatch)
    extendWith("extensions/twitch.mpe")

    execute {
        enableRnOverlayHideFlag("isHideRnChatHeaderSubControlsEnabled")
        val helpersClass = mutableClassDefBy(UI_HELPERS_TYPE)

        // 1. Chat header Compose button row (Lbv5; + Luw5;)
        val chatHeaderVisible = findSingleClass("ChatHeaderButtonsState.Visible") { cls ->
            cls.hasToStringLiteral("Visible(buttons=") &&
                cls.hasToStringLiteral(", isViewerFollowing=")
        }
        val chatHeaderStateBase = chatHeaderVisible.superclass
            ?: throw PatchException("Superclass missing on ${chatHeaderVisible.type}")
        val chatHeaderHidden = findSingleClass("ChatHeaderButtonsState.Hidden") { cls ->
            cls.superclass == chatHeaderStateBase && cls.hasToStringLiteral("Hidden")
        }
        val hiddenSingletonField = chatHeaderHidden.fields.firstOrNull {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.type == chatHeaderHidden.type
        } ?: throw PatchException("Singleton field missing on ${chatHeaderHidden.type}")
        val visibleButtonsField = chatHeaderVisible.fields.firstOrNull {
            it.type == "Ljava/util/List;"
        } ?: throw PatchException("buttons List field missing on ${chatHeaderVisible.type}")

        val chatHeaderFollowButton = findSingleClass("Chat header FollowButton") { cls ->
            cls.hasToStringLiteral("FollowButton") &&
                cls.methods.any { m -> m.name == "<clinit>" && "follow_button_chat" in m.constStrings() }
        }

        replaceMethodBody(
            targetClass = helpersClass,
            methodName = "shouldKeepChatHeaderButton",
            localsCount = 1,
            smaliBody = """
                instance-of v0, p0, ${chatHeaderFollowButton.type}
                return v0
            """.trimIndent(),
        )

        val chatHeaderVisibleCtor = chatHeaderVisible.methods.firstOrNull {
            it.name == "<init>" && it.parameters.size == 2 && it.parameters[0].type == "Ljava/util/List;"
        } ?: throw PatchException("Constructor not found on ${chatHeaderVisible.type}")
        chatHeaderVisibleCtor.addInstructions(
            0,
            """
            invoke-static/range {p1 .. p1}, $UI_HELPERS_TYPE->filterChatHeaderButtons(Ljava/util/List;)Ljava/util/List;
            move-result-object p1
            """.trimIndent(),
        )

        // Collapse chat_header_buttons_container + spacer to Hidden when all buttons are filtered out.
        val chatHeaderViewDelegate = findSingleClass("ChatHeaderViewDelegate") { cls ->
            cls.superclass == "Ltv/twitch/android/core/mvp/viewdelegate/RxViewDelegate;" &&
                cls.methods.any { m ->
                    m.parameters.size == 1 &&
                        m.parameters[0].type == "Ltv/twitch/android/core/mvp/viewdelegate/ViewDelegateState;" &&
                        m.implementation?.instructions?.any { ins ->
                            ins.opcode == Opcode.IGET_OBJECT && ins.fieldRef()?.type == chatHeaderStateBase
                        } == true
                }
        }
        addHelperMethod(
            targetClass = chatHeaderViewDelegate,
            name = "morpheNormalizeChatHeaderButtons",
            paramTypes = listOf(chatHeaderStateBase),
            returnType = chatHeaderStateBase,
            accessFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            localsCount = 1,
            smaliBody = """
                instance-of v0, p0, ${chatHeaderVisible.type}
                if-eqz v0, :keep
                move-object v0, p0
                check-cast v0, ${chatHeaderVisible.type}
                iget-object v0, v0, ${visibleButtonsField.ref()}
                invoke-interface {v0}, Ljava/util/List;->isEmpty()Z
                move-result v0
                if-eqz v0, :keep
                sget-object p0, ${hiddenSingletonField.ref()}
                :keep
                return-object p0
            """.trimIndent(),
        )
        val chatHeaderRender = chatHeaderViewDelegate.methods.first { m ->
            m.parameters.size == 1 &&
                m.parameters[0].type == "Ltv/twitch/android/core/mvp/viewdelegate/ViewDelegateState;"
        }
        val stateReadIdx = chatHeaderRender.indexOfFirstInsn("read chat header buttons state") { ins ->
            ins.opcode == Opcode.IGET_OBJECT && ins.fieldRef()?.type == chatHeaderStateBase
        }
        val stateReg = (chatHeaderRender.instructions[stateReadIdx] as TwoRegisterInstruction).registerA
        chatHeaderRender.addInstructions(
            stateReadIdx + 1,
            """
            invoke-static/range {v$stateReg .. v$stateReg}, ${chatHeaderViewDelegate.type}->morpheNormalizeChatHeaderButtons($chatHeaderStateBase)$chatHeaderStateBase
            move-result-object v$stateReg
            """.trimIndent(),
        )

        // 2. Player metadata Compose button row (Lgtp;)
        val metadataVisible = findSingleClass("PlayerMetadataButtonsState.Visible") { cls ->
            cls.hasToStringLiteral("Visible(buttons=") &&
                cls.hasToStringLiteral(", onNotificationSettingSelected=")
        }
        val unfollowIcon = findSingleClass("Metadata UnfollowIconButton") {
            it.hasToStringLiteral("UnfollowIconButton")
        }
        val allNotifIcon = findSingleClass("Metadata AllNotificationsIconButton") {
            it.hasToStringLiteral("AllNotificationsIconButton")
        }
        val liveNotifIcon = findSingleClass("Metadata LiveOnlyNotificationsIconButton") {
            it.hasToStringLiteral("LiveOnlyNotificationsIconButton")
        }
        val noneNotifIcon = findSingleClass("Metadata NoneNotificationsIconButton") {
            it.hasToStringLiteral("NoneNotificationsIconButton")
        }
        val personalizedNotifIcon = findSingleClass("Metadata PersonalizedNotificationsIconButton") {
            it.hasToStringLiteral("PersonalizedNotificationsIconButton")
        }
        val iconButtonSuper = unfollowIcon.superclass
            ?: throw PatchException("Superclass missing on ${unfollowIcon.type}")
        val metadataButtonRoot = classDefByOrNull(iconButtonSuper)?.superclass
            ?: throw PatchException("Root button superclass missing on $iconButtonSuper")
        val metadataFollowButton = findSingleClass("Metadata FollowButton") { cls ->
            cls.hasToStringLiteral("FollowButton") &&
                cls.superclass?.let { sc -> classDefByOrNull(sc)?.superclass == metadataButtonRoot } == true
        }

        replaceMethodBody(
            targetClass = helpersClass,
            methodName = "shouldKeepMetadataButton",
            localsCount = 1,
            smaliBody = """
                instance-of v0, p0, ${metadataFollowButton.type}
                if-nez v0, :keep
                instance-of v0, p0, ${unfollowIcon.type}
                if-nez v0, :keep
                instance-of v0, p0, ${allNotifIcon.type}
                if-nez v0, :keep
                instance-of v0, p0, ${liveNotifIcon.type}
                if-nez v0, :keep
                instance-of v0, p0, ${noneNotifIcon.type}
                if-nez v0, :keep
                instance-of v0, p0, ${personalizedNotifIcon.type}
                if-nez v0, :keep
                const/4 v0, 0x0
                return v0
                :keep
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )

        val metadataVisibleCtor = metadataVisible.methods.firstOrNull {
            it.name == "<init>" && it.parameters.size == 2 && it.parameters[0].type == "Ljava/util/ArrayList;"
        } ?: throw PatchException("Constructor not found on ${metadataVisible.type}")
        metadataVisibleCtor.addInstructions(
            0,
            """
            invoke-static/range {p1 .. p1}, $UI_HELPERS_TYPE->filterMetadataButtons(Ljava/util/ArrayList;)Ljava/util/ArrayList;
            move-result-object p1
            """.trimIndent(),
        )
    }
}

/**
 * Dynamically patches React Native's `resolveSupportButtons` inside `assets/index.android.bundle`
 * so Twitch's own Yoga layout collapses `stage-inflow-metadata` / `channel-metadata-persistent-row`
 * to 0 height in collapsed portrait view (both followed and unfollowed channels) while still
 * expanding the full channel metadata card (avatar, title, tags, and Follow / Notification
 * controls without Subscribe or Gift buttons) when the user taps the video stream:
 *
 * ```
 *   GetById rCreator,   rArg0, _, "isCreator"                (6 bytes)
 *   GetById rHasSub,    rArg0, _, "hasSubscriptionProducts"  (6 bytes) <-- LoadConstFalse rHasSub x3
 *   GetById rFollowing, rArg0, _, "isFollowing"              (6 bytes) <-- LoadConstTrue  rFollowing x3
 *   GetById rExpanded,  rArg1, _, "isExpanded"               (6 bytes)
 * ```
 *
 * Only `resolveSupportButtons`'s local descriptor selection uses those two registers; the real
 * `isFollowing` prop is still passed untouched from `TheatreMetadataCard` to `SupportActionRow`
 * and `FollowButton`, so tapping the stream still renders the Follow button on unfollowed channels
 * and the Following heart + Notification bell on followed channels.
 */
private fun patchRnCollapsePortraitSupportBar(bundle: File) {
    if (!bundle.isFile) {
        throw PatchException("Could not find Twitch's React Native bundle")
    }
    val data = bundle.readBytes()
    if (data.size < HERMES_MODERN_HEADER_SIZE + 20) {
        throw PatchException("React Native bundle is unexpectedly small (${data.size} bytes)")
    }

    val bb = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
    val magic = bb.getLong(0)
    if (magic != HERMES_MAGIC) {
        throw PatchException("Unsupported React Native bundle magic: 0x${magic.toString(16)}")
    }
    val version = bb.getInt(8)
    if (version < 97) {
        throw PatchException("Expected modern Hermes bytecode (v97+), found v$version")
    }

    val fnCount = bb.getInt(32 + 2 * 4)
    val strKindCount = bb.getInt(32 + 3 * 4)
    val idCount = bb.getInt(32 + 4 * 4)
    val strCount = bb.getInt(32 + 5 * 4)
    val overflowStrCount = bb.getInt(32 + 6 * 4)

    fun align4(v: Int): Int = (v + 3) and 3.inv()

    var pos = align4(HERMES_MODERN_HEADER_SIZE)
    pos = align4(pos + fnCount * 12)
    pos = align4(pos + strKindCount * 4)
    pos = align4(pos + idCount * 4)
    val smallStrOff = pos
    pos = align4(pos + strCount * 4)
    val overflowStrOff = pos
    pos = align4(pos + overflowStrCount * 8)
    val strStorageOff = pos

    if (strStorageOff <= 0 || strStorageOff >= data.size - 20) {
        throw PatchException("Failed parsing Hermes string table layout (strStorageOff=$strStorageOff)")
    }

    var isCreatorId = -1
    var hasSubProductsId = -1
    var isFollowingId = -1
    var isExpandedId = -1

    for (sid in 0 until strCount) {
        val entry = bb.getInt(smallStrOff + sid * 4)
        if ((entry and 1) != 0) continue // Skip UTF-16 entries
        var off = (entry ushr 1) and 0x7FFFFF
        var len = (entry ushr 24) and 0xFF
        if (len == 0xFF) {
            val ovfIdx = off
            off = bb.getInt(overflowStrOff + ovfIdx * 8)
            len = bb.getInt(overflowStrOff + ovfIdx * 8 + 4)
        }
        if (len != 9 && len != 10 && len != 11 && len != 23) continue
        val absOff = strStorageOff + off
        if (absOff < 0 || absOff + len > data.size - 20) continue
        when (String(data, absOff, len, Charsets.US_ASCII)) {
            "isCreator" -> isCreatorId = sid
            "hasSubscriptionProducts" -> hasSubProductsId = sid
            "isFollowing" -> isFollowingId = sid
            "isExpanded" -> isExpandedId = sid
        }
        if (isCreatorId >= 0 && hasSubProductsId >= 0 && isFollowingId >= 0 && isExpandedId >= 0) break
    }

    if (isCreatorId < 0 || hasSubProductsId < 0 || isFollowingId < 0 || isExpandedId < 0) {
        throw PatchException(
            "Could not resolve Hermes resolveSupportButtons string IDs " +
                "(isCreator=$isCreatorId, hasSubscriptionProducts=$hasSubProductsId, " +
                "isFollowing=$isFollowingId, isExpanded=$isExpandedId)",
        )
    }
    if (isCreatorId > 0xFFFF || hasSubProductsId > 0xFFFF || isFollowingId > 0xFFFF || isExpandedId > 0xFFFF) {
        throw PatchException(
            "Hermes resolveSupportButtons string IDs exceed 16-bit GetById range " +
                "(isCreator=$isCreatorId, hasSubscriptionProducts=$hasSubProductsId, " +
                "isFollowing=$isFollowingId, isExpanded=$isExpandedId)",
        )
    }

    val icLo = (isCreatorId and 0xFF).toByte()
    val icHi = ((isCreatorId ushr 8) and 0xFF).toByte()
    val hsLo = (hasSubProductsId and 0xFF).toByte()
    val hsHi = ((hasSubProductsId ushr 8) and 0xFF).toByte()
    val ifLo = (isFollowingId and 0xFF).toByte()
    val ifHi = ((isFollowingId ushr 8) and 0xFF).toByte()
    val ieLo = (isExpandedId and 0xFF).toByte()
    val ieHi = ((isExpandedId ushr 8) and 0xFF).toByte()

    val hits = mutableListOf<Triple<Int, Byte, Byte>>()
    val scanLimit = data.size - 20 - 24
    var i = strStorageOff
    while (i <= scanLimit) {
        if (data[i] == OP_GET_BY_ID &&
            data[i + 4] == icLo && data[i + 5] == icHi &&
            data[i + 6] == OP_GET_BY_ID &&
            data[i + 8] == data[i + 2] &&
            data[i + 10] == hsLo && data[i + 11] == hsHi &&
            data[i + 12] == OP_GET_BY_ID &&
            data[i + 14] == data[i + 2] &&
            data[i + 16] == ifLo && data[i + 17] == ifHi &&
            data[i + 18] == OP_GET_BY_ID &&
            data[i + 22] == ieLo && data[i + 23] == ieHi
        ) {
            hits += Triple(i + 6, data[i + 7], data[i + 13])
            i += 24
        } else {
            i++
        }
    }

    if (hits.size != 1) {
        throw PatchException(
            "Expected exactly 1 resolveSupportButtons bytecode match in assets/index.android.bundle, found ${hits.size}",
        )
    }

    val (hasSubOff, regHasSub, regFollowing) = hits[0]
    // Replace GetById rHasSub, rArg0, _, "hasSubscriptionProducts" (6 bytes) -> LoadConstFalse rHasSub x3
    data[hasSubOff] = OP_LOAD_CONST_FALSE
    data[hasSubOff + 1] = regHasSub
    data[hasSubOff + 2] = OP_LOAD_CONST_FALSE
    data[hasSubOff + 3] = regHasSub
    data[hasSubOff + 4] = OP_LOAD_CONST_FALSE
    data[hasSubOff + 5] = regHasSub

    // Replace GetById rFollowing, rArg0, _, "isFollowing" (6 bytes) -> LoadConstTrue rFollowing x3
    val followingOff = hasSubOff + 6
    data[followingOff] = OP_LOAD_CONST_TRUE
    data[followingOff + 1] = regFollowing
    data[followingOff + 2] = OP_LOAD_CONST_TRUE
    data[followingOff + 3] = regFollowing
    data[followingOff + 4] = OP_LOAD_CONST_TRUE
    data[followingOff + 5] = regFollowing

    val hashOffset = data.size - 20
    MessageDigest.getInstance("SHA-1").digest(data.copyOfRange(0, hashOffset))
        .copyInto(data, hashOffset)
    bundle.writeBytes(data)
}
