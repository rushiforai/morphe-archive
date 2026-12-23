/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.channelbar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions as rawAddInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.localRegisterCount
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.patches.telegram.misc.translate.ChatHeader
import app.morphe.patches.telegram.misc.translate.resolveChatHeader
import app.morphe.util.ControlFlow
import app.morphe.util.RegisterLiveness
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructions
import app.morphe.util.names.addInstructionsWithLabels
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origType
import app.morphe.util.names.replaceInstruction
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.refusedByVerifier
import app.morphe.util.writesReaching
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val CHANNEL_NEWS = "$EXTENSION_PACKAGE/misc/ChannelNews;"
internal const val USE_NEWS_BAR = "$CHANNEL_NEWS->useNewsBar(Z)Z"
internal const val TREAT_AS_NOT_IN_CHAT = "$CHANNEL_NEWS->treatAsNotInChat(Ljava/lang/Object;Z)Z"
internal const val STILL_REQUESTING = "$CHANNEL_NEWS->stillRequesting(Ljava/lang/Object;Z)Z"
internal const val CLASSIC_NEWS_CLICK = "$CHANNEL_NEWS->onClassicNewsJoinClick(Ljava/lang/Object;)Z"
internal const val NEWS_HEADER_MENU = "$CHANNEL_NEWS->headerMenu(Ljava/lang/Object;)V"
internal const val NEWS_HEADER_CLICK = "$CHANNEL_NEWS->headerClick(Ljava/lang/Object;I)Z"

/** Header menu item ID for Add to News / Remove from News (signed byte, clear of -73..-66). */
internal const val CHANNEL_NEWS_ITEM = -74
internal const val STOCK_IS_NEWS_CHANNEL = "hushStockIsNewsChannel"

private const val EDIT_CHANNEL_NEWS = "Lorg/telegram/tgnet/TLRPC\$TL_channels_editChannelNews;"
private const val TL_CHAT = "Lorg/telegram/tgnet/TLRPC\$Chat;"
private const val TL_USER = "Lorg/telegram/tgnet/TLRPC\$User;"
private const val IN_NEWS = "$TL_CHAT->in_news:Z"
private const val NOT_IN_CHAT = "Lorg/telegram/messenger/ChatObject;->isNotInChat($TL_CHAT)Z"
private const val CHANNEL_NOT_MEGA = "Lorg/telegram/messenger/ChatObject;->isChannelAndNotMegaGroup($TL_CHAT)Z"
private const val ARRAY_CONTAINS = "Ljava/util/ArrayList;->contains(Ljava/lang/Object;)Z"
private const val OBJECT = "Ljava/lang/Object;"
private const val STRING = "Ljava/lang/String;"
private const val RUNNABLE = "Ljava/lang/Runnable;"
private const val CONTEXT = "Landroid/content/Context;"
private const val PATCH = "Hide channel bar buttons"
private val OBJECT_MOVES = setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)

internal class StockCallSite(val method: MutableMethod, val at: Int, val receiver: Int)

internal class ClassicChannelBarPlan(
    val chatClass: MutableClass?,
    val isNewsMethod: MutableMethod?,
    val stockCopy: MutableMethod?,
    val newsWrapper: MutableMethod?,
    val stockRedirectSites: List<StockCallSite>,
    val update: MutableMethod?,
    val treatAt: Int,
    val treatSelf: Int,
    val treatRes: Int,
    val stillAt: Int,
    val stillSelf: Int,
    val stillRes: Int,
    val joinClick: MutableMethod?,
    val clickAt: Int,
    val clickSelf: Int,
    val clickTmp: Int,
    val currentChatField: String?,
    val membershipRequestField: String?,
    val joiningChannelsField: String?,
    val isNotInChatRef: String?,
    val getMessagesControllerRef: String?,
    val getUserConfigRef: String?,
    val getCurrentUserRef: String?,
    val getChatRef: String?,
    val addUserToChatRef: String?,
    val showProgressRef: String?,
    val changeChannelNewsRef: String?,
    val updateOverlayRef: String?,
    val header: ChatHeader?,
    val setHeaderVisibilityRef: String?,
    val missing: String?,
) {
    fun rehearse(mute: ChannelMuteBar) {
        if (missing != null) return
        val chat = chatClass ?: return
        val stockRef = "${chat.type}->$STOCK_IS_NEWS_CHANNEL()Z"
        stockRedirectSites.groupBy { it.method }.forEach { (method, calls) ->
            redirectStockCalls(MutableMethod(ImmutableMethod.of(method)), calls, stockRef)
        }
        val updateCopy = MutableMethod(ImmutableMethod.of(update!!))
        applyUpdateHooks(updateCopy) { 0 }
        applyClickHook(MutableMethod(ImmutableMethod.of(joinClick!!)))
        applyHeaderMenu(MutableMethod(ImmutableMethod.of(header!!.visibility)))
        applyHeaderClick(MutableMethod(ImmutableMethod.of(header.delegate)))
    }

    fun apply(context: BytecodePatchContext, mute: ChannelMuteBar) {
        if (missing != null) return
        val chat = chatClass!!
        val stockRef = "${chat.type}->$STOCK_IS_NEWS_CHANNEL()Z"
        chat.methods.remove(isNewsMethod!!)
        chat.methods.add(stockCopy!!)
        chat.methods.add(newsWrapper!!)
        stockRedirectSites.groupBy { it.method }.forEach { (method, calls) ->
            redirectStockCalls(method, calls, stockRef)
        }
        applyUpdateHooks(update!!, mute::updateShift)
        applyClickHook(joinClick!!)
        applyHeaderMenu(header!!.visibility)
        applyHeaderClick(header.delegate)
        writeStubs(context)
    }

    private fun redirectStockCalls(target: MutableMethod, calls: List<StockCallSite>, stockRef: String) {
        calls.sortedByDescending { it.at }.forEach { site ->
            val invoke = if (site.receiver <= 15) {
                "invoke-virtual {v${site.receiver}}, $stockRef"
            } else {
                "invoke-virtual/range {v${site.receiver} .. v${site.receiver}}, $stockRef"
            }
            target.replaceInstruction(site.at, invoke)
        }
    }

    private fun applyUpdateHooks(target: MutableMethod, shift: (Int) -> Int) {
        // Applied after ChannelMuteSupport, so shift original indices by mute's inserts and go high-to-low.
        val inserts = listOf(
            (stillAt + 2 + shift(stillAt + 2)) to """
                invoke-static {v$stillSelf, v$stillRes}, $STILL_REQUESTING
                move-result v$stillRes
            """.trimIndent(),
            (treatAt + 2 + shift(treatAt + 2)) to """
                invoke-static {v$treatSelf, v$treatRes}, $TREAT_AS_NOT_IN_CHAT
                move-result v$treatRes
            """.trimIndent(),
        ).sortedByDescending { it.first }
        inserts.forEach { (at, code) -> target.addInstructions(at, code) }
    }

    private fun applyClickHook(target: MutableMethod) {
        target.addInstructionsWithLabels(
            clickAt,
            """
                invoke-static {v$clickSelf}, $CLASSIC_NEWS_CLICK
                move-result v$clickTmp
                if-eqz v$clickTmp, :hush_stock_news_click
                return-void
            """.trimIndent(),
            ExternalLabel("hush_stock_news_click", target.getInstruction(clickAt)),
        )
    }

    private fun applyHeaderMenu(target: MutableMethod) {
        val self = target.implementation!!.registerCount - 1
        target.addInstructions(0, "invoke-static/range {v$self .. v$self}, $NEWS_HEADER_MENU")
    }

    private fun applyHeaderClick(target: MutableMethod) {
        val first = target.implementation!!.registerCount - 2
        target.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {v$first .. v${first + 1}}, $NEWS_HEADER_CLICK
                move-result v0
                if-eqz v0, :hush_stock_news_header
                return-void
            """.trimIndent(),
            ExternalLabel("hush_stock_news_header", target.getInstruction(0)),
        )
    }

    private fun writeStubs(context: BytecodePatchContext) {
        val chatType = chatClass!!.type
        val hdr = header!!
        context.writeStub(CHANNEL_NEWS, "stockIsNewsChannel", 2, """
            instance-of v0, p0, $chatType
            if-eqz v0, :hush_no
            check-cast p0, $chatType
            invoke-virtual {p0}, $chatType->$STOCK_IS_NEWS_CHANNEL()Z
            move-result v0
            return v0
            :hush_no
            const/4 v0, 0x0
            return v0
        """)
        context.writeStub(CHANNEL_NEWS, "currentChat", 2, """
            instance-of v0, p0, $chatType
            if-eqz v0, :hush_null
            check-cast p0, $chatType
            iget-object v0, p0, $currentChatField
            return-object v0
            :hush_null
            const/4 v0, 0x0
            return-object v0
        """)
        context.writeStub(CHANNEL_NEWS, "isInNews", 2, """
            instance-of v0, p0, $TL_CHAT
            if-eqz v0, :hush_no
            check-cast p0, $TL_CHAT
            iget-boolean v0, p0, $IN_NEWS
            return v0
            :hush_no
            const/4 v0, 0x0
            return v0
        """)
        context.writeStub(CHANNEL_NEWS, "chatId", 3, """
            instance-of v0, p0, $TL_CHAT
            if-eqz v0, :hush_zero
            check-cast p0, $TL_CHAT
            iget-wide v0, p0, $TL_CHAT->id:J
            return-wide v0
            :hush_zero
            const-wide/16 v0, 0x0
            return-wide v0
        """)
        context.writeStub(CHANNEL_NEWS, "isNotInChat", 2, """
            instance-of v0, p0, $TL_CHAT
            if-eqz v0, :hush_yes
            check-cast p0, $TL_CHAT
            invoke-static {p0}, $isNotInChatRef
            move-result v0
            return v0
            :hush_yes
            const/4 v0, 0x1
            return v0
        """)
        context.writeStub(CHANNEL_NEWS, "isMembershipRequesting", 2, """
            instance-of v0, p0, $chatType
            if-eqz v0, :hush_no
            check-cast p0, $chatType
            iget-boolean v0, p0, $membershipRequestField
            return v0
            :hush_no
            const/4 v0, 0x0
            return v0
        """)
        context.writeStub(CHANNEL_NEWS, "isJoiningChannel", 5, """
            instance-of v0, p0, $chatType
            if-eqz v0, :hush_no
            check-cast p0, $chatType
            invoke-virtual {p0}, $getMessagesControllerRef
            move-result-object v0
            if-eqz v0, :hush_no
            iget-object v0, v0, $joiningChannelsField
            if-eqz v0, :hush_no
            invoke-static {p1, p2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
            move-result-object v1
            invoke-virtual {v0, v1}, $ARRAY_CONTAINS
            move-result v0
            return v0
            :hush_no
            const/4 v0, 0x0
            return v0
        """)
        context.writeStub(CHANNEL_NEWS, "changeChannelNews", 5, """
            instance-of v0, p0, $chatType
            if-eqz v0, :hush_done
            check-cast p0, $chatType
            invoke-virtual {p0, p1, p2, p3}, $changeChannelNewsRef
            :hush_done
            return-void
        """)
        context.writeStub(CHANNEL_NEWS, "joinIntoNews", 14, """
            instance-of v0, p0, $chatType
            if-eqz v0, :hush_done
            check-cast p0, $chatType
            iget-object v1, p0, $currentChatField
            if-eqz v1, :hush_done
            const/4 v0, 0x1
            invoke-virtual {p0, v0, v0}, $showProgressRef
            invoke-virtual {p0}, $getMessagesControllerRef
            move-result-object v0
            iget-wide v1, v1, $TL_CHAT->id:J
            invoke-virtual {p0}, $getUserConfigRef
            move-result-object v3
            invoke-virtual {v3}, $getCurrentUserRef
            move-result-object v3
            const/4 v4, 0x0
            const/4 v5, 0x0
            move-object v6, p0
            const/4 v7, 0x0
            move-object v8, p1
            const/4 v9, 0x0
            const/4 v10, 0x0
            const/4 v11, 0x1
            invoke-virtual/range {v0 .. v11}, $addUserToChatRef
            :hush_done
            return-void
        """)
        context.writeStub(CHANNEL_NEWS, "reloadCurrentChat", 4, """
            instance-of v0, p0, $chatType
            if-eqz v0, :hush_null
            check-cast p0, $chatType
            iget-object v0, p0, $currentChatField
            if-eqz v0, :hush_null
            iget-wide v1, v0, $TL_CHAT->id:J
            invoke-virtual {p0}, $getMessagesControllerRef
            move-result-object v0
            invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
            move-result-object v1
            invoke-virtual {v0, v1}, $getChatRef
            move-result-object v0
            if-eqz v0, :hush_null
            iput-object v0, p0, $currentChatField
            return-object v0
            :hush_null
            const/4 v0, 0x0
            return-object v0
        """)
        context.writeStub(CHANNEL_NEWS, "updateBottomOverlay", 2, """
            instance-of v0, p0, $chatType
            if-eqz v0, :hush_done
            check-cast p0, $chatType
            const/4 v0, 0x0
            invoke-virtual {p0, v0}, $updateOverlayRef
            :hush_done
            return-void
        """)
        context.writeStub(CHANNEL_NEWS, "hasHeader", 2, """
            instance-of v0, p0, $chatType
            if-eqz v0, :hush_no
            check-cast p0, $chatType
            iget-object v0, p0, ${hdr.translateItem}
            instance-of v0, v0, ${hdr.translateItem.type}
            return v0
            :hush_no
            const/4 v0, 0x0
            return v0
        """)
        context.writeStub(CHANNEL_NEWS, "addHeaderItem", 5, """
            check-cast p0, $chatType
            iget-object v0, p0, ${hdr.headerItem}
            invoke-virtual {v0, p1, p2, p3}, ${hdr.lazyAdd}
            move-result-object v0
            return-object v0
        """)
        context.writeStub(CHANNEL_NEWS, "setHeaderText", 2, """
            check-cast p0, ${hdr.lazyAdd.returnType}
            invoke-virtual {p0, p1}, ${hdr.setHeaderText}
            return-void
        """)
        context.writeStub(CHANNEL_NEWS, "setHeaderVisibility", 2, """
            check-cast p0, ${hdr.lazyAdd.returnType}
            invoke-virtual {p0, p1}, $setHeaderVisibilityRef
            return-void
        """)
        context.writeStub(CHANNEL_NEWS, "chatOf", 2, """
            check-cast p0, ${hdr.outer.definingClass}
            iget-object v0, p0, ${hdr.outer}
            return-object v0
        """)
    }
}

/**
 * Resolves Telegram 13.4's channel News hooks on ChatActivity:
 * - {@code changeChannelNews(ZZZ)V} (unique creator of {@code TL_channels_editChannelNews})
 * - {@code isNewsChannel()Z}, wrapped to return false when Classic channel bottom bar is on while
 *   keeping {@code changeChannelNews} and notification handlers calling the unhooked copy
 * - {@code updateBottomOverlay} ({@code plan.update}) for {@code in_news} Join presentation
 * - bottom-overlay click handler for moving an {@code in_news} channel into Chats on Join tap
 * - chat header three-dot menu for Add to News / Remove from News
 */
internal fun BytecodePatchContext.resolveClassicChannelBar(plan: ChannelBarPlan): ClassicChannelBarPlan {
    requireStatusMethod("classicChannelBar")
    controlHook(CHANNEL_NEWS, "useNewsBar", listOf("Z"), "Z")
    controlHook(CHANNEL_NEWS, "treatAsNotInChat", listOf(OBJECT, "Z"), "Z")
    controlHook(CHANNEL_NEWS, "stillRequesting", listOf(OBJECT, "Z"), "Z")
    controlHook(CHANNEL_NEWS, "onClassicNewsJoinClick", listOf(OBJECT), "Z")
    controlHook(CHANNEL_NEWS, "headerMenu", listOf(OBJECT), "V")
    controlHook(CHANNEL_NEWS, "headerClick", listOf(OBJECT, "I"), "Z")
    for (name in listOf("stockIsNewsChannel", "isInNews", "isNotInChat", "isMembershipRequesting", "hasHeader")) {
        controlHook(CHANNEL_NEWS, name, listOf(OBJECT), "Z")
    }
    for (name in listOf("currentChat", "reloadCurrentChat", "chatOf")) {
        controlHook(CHANNEL_NEWS, name, listOf(OBJECT), OBJECT)
    }
    controlHook(CHANNEL_NEWS, "chatId", listOf(OBJECT), "J")
    controlHook(CHANNEL_NEWS, "isJoiningChannel", listOf(OBJECT, "J"), "Z")
    controlHook(CHANNEL_NEWS, "changeChannelNews", listOf(OBJECT, "Z", "Z", "Z"), "V")
    controlHook(CHANNEL_NEWS, "joinIntoNews", listOf(OBJECT, RUNNABLE), "V")
    controlHook(CHANNEL_NEWS, "updateBottomOverlay", listOf(OBJECT), "V")
    controlHook(CHANNEL_NEWS, "addHeaderItem", listOf(OBJECT, "I", "I", STRING), OBJECT)
    controlHook(CHANNEL_NEWS, "setHeaderText", listOf(OBJECT, STRING), "V")
    controlHook(CHANNEL_NEWS, "setHeaderVisibility", listOf(OBJECT, "I"), "V")

    fun missing(why: String) = ClassicChannelBarPlan(
        null, null, null, null, emptyList(), null, 0, 0, 0, 0, 0, 0, null, 0, 0, 0,
        null, null, null, null, null, null, null, null, null, null, null, null, null, null, why,
    )

    // 1. Anchor on changeChannelNews(ZZZ)V via TL_channels_editChannelNews.
    val chatType = plan.update.definingClass
    val chatClass = tgMutableClassDefBy(chatType)
    val changeNewsCandidates = chatClass.methods.filter { m ->
        !AccessFlags.STATIC.isSet(m.accessFlags) && m.origParameterTypes == listOf("Z", "Z", "Z") &&
            m.origReturnType == "V" && m.implementation != null &&
            m.controlBody().any { it.opcode == Opcode.NEW_INSTANCE && it.controlRef() == EDIT_CHANNEL_NEWS }
    }
    if (changeNewsCandidates.size != 1) {
        return missing("ChatActivity no longer has one changeChannelNews(ZZZ)V method (${changeNewsCandidates.size})")
    }
    val changeNews = changeNewsCandidates.single()
    if (!AccessFlags.PUBLIC.isSet(changeNews.accessFlags)) {
        return missing("changeChannelNews(ZZZ)V is inaccessible")
    }
    val changeBody = changeNews.controlBody()
    val membershipReqField = changeBody.firstOrNull {
        it.opcode == Opcode.IGET_BOOLEAN && rawField(it)?.definingClass == chatType
    }?.let { rawField(it) } ?: return missing("changeChannelNews no longer reads channelMembershipRequest")
    val isNewsRef = changeBody.firstOrNull {
        it.opcode == Opcode.INVOKE_VIRTUAL && rawMethod(it)?.let { ref ->
            ref.definingClass == chatType && ref.parameterTypes.isEmpty() && ref.returnType == "Z"
        } == true
    }?.let { rawMethod(it) } ?: return missing("changeChannelNews no longer calls isNewsChannel()")
    val showProgressRef = changeBody.firstOrNull {
        it.opcode == Opcode.INVOKE_VIRTUAL && rawMethod(it)?.let { ref ->
            ref.definingClass == chatType && ref.parameterTypes.map { p -> p.toString() } == listOf("Z", "Z") && ref.returnType == "V"
        } == true
    }?.let { rawMethod(it) } ?: return missing("changeChannelNews no longer calls showBottomOverlayProgress(ZZ)V")
    val currentChatField = changeBody.firstOrNull {
        it.opcode == Opcode.IGET_OBJECT && rawField(it)?.let { f -> f.definingClass == chatType && f.type == TL_CHAT } == true
    }?.let { rawField(it) } ?: return missing("changeChannelNews no longer reads currentChat")
    val getMessagesRef = changeBody.firstOrNull {
        it.opcode == Opcode.INVOKE_VIRTUAL && it.call()?.let { c ->
            c.origName == "getMessagesController" && c.parameterTypes.isEmpty()
        } == true
    }?.let { rawMethod(it) } ?: return missing("changeChannelNews no longer calls getMessagesController()")
    val messagesControllerType = getMessagesRef.returnType

    val isNewsMethod = chatClass.methods.singleOrNull {
        it.name == isNewsRef.name && it.parameterTypes.isEmpty() && it.returnType == "Z" &&
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null
    } ?: return missing("isNewsChannel() is missing on ChatActivity")
    if (chatClass.methods.any { it.name == STOCK_IS_NEWS_CHANNEL }) {
        return missing("isNewsChannel() is already wrapped")
    }
    if (isNewsMethod.controlBody().none { it.controlRef() == CHANNEL_NOT_MEGA }) {
        return missing("isNewsChannel() no longer checks ChatObject.isChannelAndNotMegaGroup")
    }
    val rawIsNewsRef = rawMethodString(isNewsRef)

    // 2. Collect internal callers on ChatActivity that must keep calling stock isNewsChannel():
    //    changeChannelNews + didReceivedNotification(I[Ljava/lang/Object;)V methods.
    val notifMethods = chatClass.methods.filter { m ->
        !AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" &&
            m.parameterTypes.map { it.toString() } == listOf("I", "[$OBJECT") &&
            m.implementation != null && m.controlBody().any { rawMethodString(it) == rawIsNewsRef }
    }
    if (notifMethods.size != 2) {
        return missing("ChatActivity no longer checks isNewsChannel() in two notification handlers (${notifMethods.size})")
    }
    val stockRedirectSites = (listOf(changeNews) + notifMethods).flatMap { m ->
        val b = m.controlBody()
        b.indices.filter { b[it].opcode == Opcode.INVOKE_VIRTUAL && rawMethodString(b[it]) == rawIsNewsRef }.map { at ->
            StockCallSite(m, at, b[at].namedRegisters().single())
        }
    }
    if (stockRedirectSites.size != 3) {
        return missing("expected 3 stock isNewsChannel() call sites to preserve, found ${stockRedirectSites.size}")
    }

    // 3. Locate treatAsNotInChat and stillRequesting in plan.update (updateBottomOverlay).
    val updateBody = plan.update.controlBody()
    val updateFlow = ControlFlow.of(plan.update)
    val treatMatches = updateBody.indices.filter { at ->
        updateBody[at].opcode == Opcode.INVOKE_STATIC && updateBody[at].controlRef() == NOT_IN_CHAT &&
            updateBody.getOrNull(at + 1)?.opcode == Opcode.MOVE_RESULT &&
            (at + 2 until minOf(updateBody.size, at + 12)).any { rawMethodString(updateBody[it]) == rawIsNewsRef } &&
            (at + 2 until minOf(updateBody.size, at + 14)).any { updateBody[it].controlRef() == IN_NEWS }
    }
    if (treatMatches.size != 1) {
        return missing("updateBottomOverlay no longer has one isNotInChat + in_news check (${treatMatches.size})")
    }
    val treatAt = treatMatches.single()
    val isNotInChatRef = rawMethodString(rawMethod(updateBody[treatAt])!!)
    val treatRes = updateBody[treatAt + 1].namedRegisters().single()
    val newsInUpdate = (treatAt + 2 until minOf(updateBody.size, treatAt + 12)).first { rawMethodString(updateBody[it]) == rawIsNewsRef }
    val treatSelf = updateBody[newsInUpdate].namedRegisters().single()
    if (treatSelf > 15 || treatRes > 15 || !holdsThis(plan.update, updateBody, updateFlow, treatAt + 2, treatSelf) ||
        predecessorsOf(updateFlow, treatAt + 2) != listOf(treatAt + 1)) {
        return missing("updateBottomOverlay's isNotInChat site cannot safely host treatAsNotInChat")
    }

    val stillMatches = (treatAt + 2 until minOf(updateBody.size, treatAt + 45)).filter { at ->
        updateBody[at].opcode == Opcode.INVOKE_VIRTUAL && rawMethodString(updateBody[at]) == ARRAY_CONTAINS &&
            updateBody.getOrNull(at + 1)?.opcode == Opcode.MOVE_RESULT
    }
    if (stillMatches.size != 1) {
        return missing("updateBottomOverlay no longer checks joiningChannels.contains once in the Join branch (${stillMatches.size})")
    }
    val stillAt = stillMatches.single()
    val stillRes = updateBody[stillAt + 1].namedRegisters().single()
    val listReg = updateBody[stillAt].namedRegisters().first()
    val listWrite = (stillAt - 1 downTo treatAt).firstOrNull { updateBody[it].writes(listReg) }
    val joiningField = listWrite?.takeIf { updateBody[it].opcode == Opcode.IGET_OBJECT }?.let { rawField(updateBody[it]) }
        ?.takeIf { it.definingClass == messagesControllerType && it.type == "Ljava/util/ArrayList;" }
        ?: return missing("updateBottomOverlay no longer reads joiningChannels from MessagesController")
    if (treatSelf > 15 || stillRes > 15 || !holdsThis(plan.update, updateBody, updateFlow, stillAt + 2, treatSelf) ||
        predecessorsOf(updateFlow, stillAt + 2) != listOf(stillAt + 1)) {
        return missing("updateBottomOverlay's joiningChannels check cannot safely host stillRequesting")
    }

    // 4. Locate bottom-overlay click handler (Q8/E9) and addUserToChat / UserConfig / getChat symbols.
    val rawChangeNewsRef = rawMethodString(changeNews)
    val clickCandidates = chatClass.methods.filter { m ->
        !AccessFlags.STATIC.isSet(m.accessFlags) && m.origParameterTypes == listOf(CONTEXT) &&
            m.origReturnType == "V" && m.implementation != null &&
            m.controlBody().let { b ->
                b.any { it.controlRef() == NOT_IN_CHAT } &&
                    b.any { rawMethodString(it) == rawIsNewsRef } &&
                    b.any { it.controlRef() == IN_NEWS }
            }
    }
    if (clickCandidates.size != 1) {
        return missing("ChatActivity no longer has one bottom-overlay click handler (${clickCandidates.size})")
    }
    val joinClick = clickCandidates.single()
    val clickBody = joinClick.controlBody()
    val clickFlow = ControlFlow.of(joinClick)
    val clickNotInChatMatches = clickBody.indices.filter { at ->
        clickBody[at].opcode == Opcode.INVOKE_STATIC && clickBody[at].controlRef() == NOT_IN_CHAT &&
            (at + 2 until minOf(clickBody.size, at + 12)).any { rawMethodString(clickBody[it]) == rawIsNewsRef } &&
            (at + 2 until minOf(clickBody.size, at + 14)).any { clickBody[it].controlRef() == IN_NEWS }
    }
    if (clickNotInChatMatches.size != 1) {
        return missing("the bottom-overlay click handler no longer has one isNotInChat + in_news check (${clickNotInChatMatches.size})")
    }
    val clickAt = clickNotInChatMatches.single()
    val newsInClick = (clickAt + 2 until minOf(clickBody.size, clickAt + 12)).first { rawMethodString(clickBody[it]) == rawIsNewsRef }
    val clickSelf = clickBody[newsInClick].namedRegisters().single()
    if (clickSelf > 15 || !holdsThis(joinClick, clickBody, clickFlow, clickAt, clickSelf) ||
        predecessorsOf(clickFlow, clickAt) != listOf(clickAt - 1)) {
        return missing("the bottom-overlay click site cannot safely host onClassicNewsJoinClick")
    }
    val liveness = RegisterLiveness.of(joinClick)
    val liveAtClick = liveness.liveInto(clickAt) +
        clickFlow.exceptional[clickAt - 1].flatMap { liveness.liveInto(it) }
    val clickTmp = (0 until minOf(16, joinClick.localRegisterCount())).firstOrNull { it != clickSelf && it !in liveAtClick }
        ?: return missing("no free local register is available at the bottom-overlay click site")

    val addUserMatches = (clickAt until minOf(clickBody.size, clickAt + 90)).mapNotNull { at ->
        val ref = rawMethod(clickBody[at]) ?: return@mapNotNull null
        val params = ref.parameterTypes.map { it.toString() }
        if (clickBody[at].opcode == Opcode.INVOKE_VIRTUAL_RANGE &&
            ref.definingClass == messagesControllerType && ref.returnType == "V" &&
            params.size == 10 && params[0] == "J" && params[1] == TL_USER && params[2] == "I" &&
            params[3] == STRING && params[5] == "Z" && params[6] == RUNNABLE && params[9] == "Z"
        ) rawMethodString(ref) else null
    }.distinct()
    if (addUserMatches.size != 1) {
        return missing("the bottom-overlay click handler no longer calls one addUserToChat(..., addToNews) method (${addUserMatches.size})")
    }
    val addUserToChatRef = addUserMatches.single()

    val getUserConfigMatches = (clickAt until minOf(clickBody.size, clickAt + 90)).mapNotNull { at ->
        val c = clickBody[at].call() ?: return@mapNotNull null
        if (clickBody[at].opcode == Opcode.INVOKE_VIRTUAL && c.origName == "getUserConfig" && c.parameterTypes.isEmpty()) {
            rawMethod(clickBody[at])
        } else null
    }.distinctBy { rawMethodString(it) }
    if (getUserConfigMatches.size != 1) {
        return missing("the bottom-overlay click handler no longer calls getUserConfig() once (${getUserConfigMatches.size})")
    }
    val getUserConfigMethod = getUserConfigMatches.single()
    val userConfigType = getUserConfigMethod.returnType
    val getCurrentUserMatches = (clickAt until minOf(clickBody.size, clickAt + 90)).mapNotNull { at ->
        val ref = rawMethod(clickBody[at]) ?: return@mapNotNull null
        if (clickBody[at].opcode == Opcode.INVOKE_VIRTUAL && ref.definingClass == userConfigType &&
            ref.parameterTypes.isEmpty() && ref.returnType == TL_USER
        ) rawMethodString(ref) else null
    }.distinct()
    if (getCurrentUserMatches.size != 1) {
        return missing("the bottom-overlay click handler no longer calls UserConfig.getCurrentUser() once (${getCurrentUserMatches.size})")
    }
    val getCurrentUserRef = getCurrentUserMatches.single()

    val getChatMatches = chatClass.methods.flatMap { m ->
        m.controlBody().mapNotNull { ins ->
            val ref = rawMethod(ins) ?: return@mapNotNull null
            if (ins.opcode == Opcode.INVOKE_VIRTUAL && ref.definingClass == messagesControllerType &&
                ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/Long;") && ref.returnType == TL_CHAT
            ) rawMethodString(ref) else null
        }
    }.distinct()
    if (getChatMatches.size != 1) {
        return missing("ChatActivity no longer resolves one MessagesController.getChat(Long) method (${getChatMatches.size})")
    }
    val getChatRef = getChatMatches.single()

    // 5. Resolve chat header three-dot menu + Item.setVisibility(I)V.
    val header = try {
        resolveChatHeader(chatType, chatClass, PATCH)
    } catch (unfit: PatchException) {
        return missing("chat header menu unavailable: ${unfit.message}")
    }
    val headerClicks = header.delegate.controlBody()
    if (headerClicks.filterIsInstance<SwitchPayload>().any { p -> p.switchElements.any { it.key == CHANNEL_NEWS_ITEM } } ||
        headerClicks.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == CHANNEL_NEWS_ITEM }) {
        return missing("the chat header menu already uses $CHANNEL_NEWS_ITEM")
    }
    val itemType = header.lazyAdd.returnType
    val visCalls = header.visibility.controlBody().mapNotNull { ins ->
        val ref = rawMethod(ins) ?: return@mapNotNull null
        if (ins.opcode == Opcode.INVOKE_VIRTUAL && ref.definingClass == itemType &&
            ref.parameterTypes.map { it.toString() } == listOf("I") && ref.returnType == "V"
        ) rawMethodString(ref) else null
    }.distinct()
    if (visCalls.size != 1) {
        return missing("the header menu item no longer has one setVisibility(I)V call (${visCalls.size})")
    }
    val setHeaderVisibilityRef = visCalls.single()

    // 6. Build stock copy + wrapper for isNewsChannel() and verify with Android's bytecode verifier.
    val stockCopy = MutableMethod(
        ImmutableMethod(
            chatType, STOCK_IS_NEWS_CHANNEL, emptyList(), "Z",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            null, null, isNewsMethod.implementation,
        ),
    )
    val newsWrapper = ImmutableMethod(
        chatType, isNewsMethod.name, isNewsMethod.parameters, isNewsMethod.returnType,
        isNewsMethod.accessFlags, isNewsMethod.annotations, isNewsMethod.hiddenApiRestrictions,
        MutableMethodImplementation(2),
    ).toMutable().apply {
        rawAddInstructions(
            0,
            """
                invoke-virtual {p0}, $chatType->$STOCK_IS_NEWS_CHANNEL()Z
                move-result v0
                invoke-static {v0}, $USE_NEWS_BAR
                move-result v0
                return v0
            """.trimIndent(),
        )
    }
    val refusals = refusedByVerifier(
        newsWrapper,
        { tgClassDefByOrNull(it)?.superclass },
        { tgClassDefByOrNull(it)?.let { found -> AccessFlags.INTERFACE.isSet(found.accessFlags) } },
    )
    if (refusals.isNotEmpty()) {
        return missing("isNewsChannel wrapper failed verifier: ${refusals.joinToString("; ")}")
    }

    return ClassicChannelBarPlan(
        chatClass = chatClass,
        isNewsMethod = isNewsMethod,
        stockCopy = stockCopy,
        newsWrapper = newsWrapper,
        stockRedirectSites = stockRedirectSites,
        update = plan.update,
        treatAt = treatAt,
        treatSelf = treatSelf,
        treatRes = treatRes,
        stillAt = stillAt,
        stillSelf = treatSelf,
        stillRes = stillRes,
        joinClick = joinClick,
        clickAt = clickAt,
        clickSelf = clickSelf,
        clickTmp = clickTmp,
        currentChatField = rawFieldString(currentChatField),
        membershipRequestField = rawFieldString(membershipReqField),
        joiningChannelsField = rawFieldString(joiningField),
        isNotInChatRef = isNotInChatRef,
        getMessagesControllerRef = rawMethodString(getMessagesRef),
        getUserConfigRef = rawMethodString(getUserConfigMethod),
        getCurrentUserRef = getCurrentUserRef,
        getChatRef = getChatRef,
        addUserToChatRef = addUserToChatRef,
        showProgressRef = rawMethodString(showProgressRef),
        changeChannelNewsRef = rawChangeNewsRef,
        updateOverlayRef = rawMethodString(plan.update),
        header = header,
        setHeaderVisibilityRef = setHeaderVisibilityRef,
        missing = null,
    )
}

private fun holdsThis(method: Method, body: List<Instruction>, flow: ControlFlow, use: Int, register: Int): Boolean {
    val self = method.localRegisterCount()
    val writes = flow.writesReaching(use, register)
    if (register == self) return writes == setOf(-1)
    val copy = writes.singleOrNull()?.takeIf { it >= 0 } ?: return false
    return body[copy].opcode in OBJECT_MOVES && body[copy].namedRegisters() == listOf(register, self) &&
        flow.writesReaching(copy, self) == setOf(-1)
}

private fun predecessorsOf(flow: ControlFlow, at: Int): List<Int> =
    flow.normal.indices.filter { from -> at in flow.normal[from] || at in flow.exceptional[from] }

private fun rawMethod(instruction: Instruction): MethodReference? =
    (instruction as? ReferenceInstruction)?.reference as? MethodReference

private fun rawField(instruction: Instruction): FieldReference? =
    (instruction as? ReferenceInstruction)?.reference as? FieldReference

private fun rawMethodString(instruction: Instruction): String? = rawMethod(instruction)?.let(::rawMethodString)

private fun rawMethodString(ref: MethodReference): String =
    "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}"

private fun rawMethodString(m: Method): String =
    "${m.definingClass}->${m.name}(${m.parameterTypes.joinToString("")})${m.returnType}"

private fun rawFieldString(ref: FieldReference): String = "${ref.definingClass}->${ref.name}:${ref.type}"
