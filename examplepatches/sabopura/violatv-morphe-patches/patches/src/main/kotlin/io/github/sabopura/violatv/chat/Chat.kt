package io.github.sabopura.violatv.chat

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.Match
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import io.github.sabopura.violatv.TWITCH
import io.github.sabopura.violatv.hooks.Arg
import io.github.sabopura.violatv.hooks.Ext
import io.github.sabopura.violatv.hooks.Hook
import io.github.sabopura.violatv.hooks.Ledger
import io.github.sabopura.violatv.hooks.Result
import io.github.sabopura.violatv.hooks.applyFeature
import io.github.sabopura.violatv.hooks.shared
import io.github.sabopura.violatv.hooks.describe
import io.github.sabopura.violatv.ledgerPatch
import io.github.sabopura.violatv.registry.Group
import io.github.sabopura.violatv.registry.Registry
import io.github.sabopura.violatv.targets.badgeKey
import io.github.sabopura.violatv.targets.badgeModel
import io.github.sabopura.violatv.targets.chatActiveUser
import io.github.sabopura.violatv.targets.chatInputHide
import io.github.sabopura.violatv.targets.chatSend
import io.github.sabopura.violatv.targets.chatSpanGroup
import io.github.sabopura.violatv.targets.liveChatView
import io.github.sabopura.violatv.targets.loggedInUser
import io.github.sabopura.violatv.targets.chatModeration
import io.github.sabopura.violatv.targets.chatConnectionMessage
import io.github.sabopura.violatv.targets.chatChannelInfo
import io.github.sabopura.violatv.targets.chatChannelProperties
import io.github.sabopura.violatv.targets.blockedQuestion
import io.github.sabopura.violatv.targets.liveRepeats
import io.github.sabopura.violatv.targets.chatJoin
import io.github.sabopura.violatv.targets.chatServerLine
import io.github.sabopura.violatv.targets.chatMessageInfo
import io.github.sabopura.violatv.targets.chatMessagesEvent
import io.github.sabopura.violatv.targets.deletedLine
import io.github.sabopura.violatv.targets.addHighlight
import io.github.sabopura.violatv.targets.hypeTrainKind
import io.github.sabopura.violatv.targets.REPLY_PARENT_INFO
import io.github.sabopura.violatv.targets.replyHeader
import io.github.sabopura.violatv.targets.privateCallout
import io.github.sabopura.violatv.targets.privateCalloutReceived
import io.github.sabopura.violatv.targets.delayedCelebration
import io.github.sabopura.violatv.targets.celebrationReceived
import io.github.sabopura.violatv.targets.queueing
import io.github.sabopura.violatv.targets.chatLineBuilder
import io.github.sabopura.violatv.targets.chatImageSize
import io.github.sabopura.violatv.targets.emoteToken
import io.github.sabopura.violatv.targets.mutableMethod
import io.github.sabopura.violatv.targets.callersOf
import io.github.sabopura.violatv.targets.chatList
import io.github.sabopura.violatv.targets.chatRow
import io.github.sabopura.violatv.targets.chatUser
import io.github.sabopura.violatv.targets.descriptor
import io.github.sabopura.violatv.targets.fieldAfter
import io.github.sabopura.violatv.targets.find
import io.github.sabopura.violatv.targets.inTwitch
import io.github.sabopura.violatv.targets.liveChatMessage
import io.github.sabopura.violatv.targets.callIn
import io.github.sabopura.violatv.targets.chatReplay
import io.github.sabopura.violatv.targets.replayCommenter
import io.github.sabopura.violatv.targets.replayMessage
import io.github.sabopura.violatv.targets.resultAfterLiteral

private const val CHAT_INFO = "Lio/github/sabopura/violatv/chat/ChatInfo;"
private const val BADGES = "Lio/github/sabopura/violatv/chat/Badges;"
private const val ITERATOR = "Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;"
private const val FIRST_MESSAGE = "Lio/github/sabopura/violatv/chat/FirstMessage;"
private const val DELETED = "Lio/github/sabopura/violatv/chat/DeletedMessages;"
private const val HIGHLIGHTS = "Lio/github/sabopura/violatv/chat/Highlights;"
private const val REPLIES = "Lio/github/sabopura/violatv/chat/Replies;"
private const val ALERTS = "Lio/github/sabopura/violatv/chat/Alerts;"
private const val CELEBRATION_EVENT = "Ltv/twitch/android/shared/celebrations/model/CelebrationEvent;"
private const val TIMESTAMPS = "Lio/github/sabopura/violatv/chat/Timestamps;"
private const val COMPACT = "Lio/github/sabopura/violatv/chat/Compact;"
private const val MAP_GET = "Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;"
private const val CHAT_LOOK = "Lio/github/sabopura/violatv/chat/ChatLook;"
private const val RECYCLER_VIEW = "Landroidx/recyclerview/widget/RecyclerView;"
private const val CHAT_FILTERS = "Lio/github/sabopura/violatv/chat/ChatFilters;"
private const val RECENT = "Lio/github/sabopura/violatv/chat/RecentMessages;"
private const val CHANNEL_INFO = "Ltv/twitch/android/models/channel/ChannelInfo;"
private const val TUID = "Ltv/twitch/android/models/Tuid;"
private const val VIEW_HOLDER = "Landroidx/recyclerview/widget/i;"
private const val ARRAY_LIST_ADD = "Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z"
private const val SET_TEXT = "Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V"
private const val SET_BACKGROUND_COLOR = "Landroid/view/View;->setBackgroundColor(I)V"
private const val APPEND = "Landroid/text/SpannableStringBuilder;->append(Ljava/lang/CharSequence;)Landroid/text/SpannableStringBuilder;"
private const val SET_BOUNDS = "Landroid/graphics/drawable/Drawable;->setBounds(IIII)V"
private const val INTRINSIC_WIDTH = "Landroid/graphics/drawable/Drawable;->getIntrinsicWidth()I"
private const val MENTIONS = "Lio/github/sabopura/violatv/chat/Mentions;"
private const val NOTES = "Lio/github/sabopura/violatv/chat/StreamerNotes;"
private const val FULL_REPLIES = "Lio/github/sabopura/violatv/chat/FullReplies;"
private const val KEEP_KEYBOARD = "Lio/github/sabopura/violatv/chat/KeepKeyboard;"
private const val SET_MAX_LINES = "Landroid/widget/TextView;->setMaxLines(I)V"
private const val SET_ELLIPSIZE = "Landroid/widget/TextView;->setEllipsize(Landroid/text/TextUtils${'$'}TruncateAt;)V"
private const val MESSAGE_MENU = "Lio/github/sabopura/violatv/chat/MessageMenu;"
private const val TRANSLATE = "Lio/github/sabopura/violatv/chat/Translate;"
private const val CHAT_SEARCH = "Lio/github/sabopura/violatv/chat/ChatSearch;"
private const val USER_NOTES = "Lio/github/sabopura/violatv/chat/UserNotes;"
private const val SHOW_AS_DROP_DOWN = "Landroid/widget/PopupWindow;->showAsDropDown(Landroid/view/View;III)V"
private const val ACTION_ROW = "Ltv/twitch/android/core/ui/kit/patterns/actionsheet/ActionSheetTableRow;"
private const val SET_TYPED_TEXT = "Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;Landroid/widget/TextView${'$'}BufferType;)V"

/** How many calls of [call] (a descriptor) the method makes. */
private fun com.android.tools.smali.dexlib2.iface.Method.calls(call: String) =
    implementation?.instructions?.count { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.descriptor() == call } ?: 0

/** The calls the method makes, as descriptors, in order. */
private fun com.android.tools.smali.dexlib2.iface.Method.callList() =
    implementation?.instructions?.mapNotNull { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.descriptor() }.orEmpty()

/**
 * The live chat's regular rows, as several features find them. A live message (LiveChatMessage) is made into a chat
 * row (MessageRecyclerItem) by one method ([maker]), which one method ([batches]) calls to add new rows to a list. The
 * rows' shared bind of (row, Z) ([shared]) ends the regular row's bind ([holderBind], the bind that sets its message's
 * text). The row keeps the lambda that makes its text ([makerOf]), which holds the live message ([messageOf]).
 * They are found before any feature hooks them (the hooks replace the very calls that find them), and the calls of
 * the regular row's bind are kept as they were then ([holderCalls]).
 */
private class LiveRows(
    val rowType: String,
    val batches: List<MutableMethod>,
    val shared: MutableMethod,
    val holderBind: MutableMethod,
    val makerOf: String,
    val messageOf: String,
    val holderCalls: List<MethodReference>,
)

private fun BytecodePatchContext.liveRows(): LiveRows {
    val message = find(liveChatMessage)
    val messageType = message.method.definingClass
    val row = find(chatRow)
    val rowType = row.method.definingClass
    val makers = Fingerprint(custom = { method, _ ->
        inTwitch(method.definingClass) && method.returnType == rowType && method.parameterTypes.firstOrNull()?.toString() == messageType
    }).matchAllOrNull().orEmpty()
    val maker = makers.singleOrNull()?.method ?: throw PatchException("${makers.size} methods make a chat row from a message")
    val batches = callersOf(maker.descriptor()).filter { caller ->
        caller.implementation!!.instructions.any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.descriptor() == ARRAY_LIST_ADD }
    }
    val rowBinds = Fingerprint(custom = { method, _ ->
        inTwitch(method.definingClass) && method.returnType == "V" && method.parameterTypes.map(CharSequence::toString) == listOf(rowType, "Z")
    }).matchAllOrNull().orEmpty().map { it.method }
    val shared = rowBinds.singleOrNull { candidate -> rowBinds.all { it === candidate || classDefBy(it.definingClass).superclass == candidate.definingClass } }
        ?: throw PatchException("the chat rows share no single bind")
    val regular = rowBinds.filter { it !== shared && it.implementation?.instructions?.any { i ->
        ((i as? ReferenceInstruction)?.reference as? MethodReference)?.let { call -> call.name == "setText" && call.definingClass == "Landroid/widget/TextView;" } == true
    } == true }.map { it.definingClass }.toSet()
    val holderBinds = callersOf(shared.descriptor()).filter { it.definingClass in regular && it.definingClass != shared.definingClass }
    val holderBind = holderBinds.singleOrNull() ?: throw PatchException("${holderBinds.size} regular rows end their bind with the shared one")
    val textMaker = maker.implementation!!.instructions.mapNotNull { i ->
        if (i.opcode != Opcode.NEW_INSTANCE) null else ((i as ReferenceInstruction).reference as TypeReference).type
    }.mapNotNull { type -> classDefByOrNull(type)?.fields?.singleOrNull { it.type == messageType }?.let { type to it } }.singleOrNull()
        ?: throw PatchException("the row maker makes no single lambda over the live message")
    return LiveRows(rowType, batches, shared, holderBind, row.fieldAfter(", messageSpanGroupCreator="),
        "${textMaker.first}->${textMaker.second.name}:$messageType",
        holderBind.implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference })
}

/**
 * The regular row's own bind of its message, a (row, Z)V of its class that its bind calls once. It sets the reply's
 * line ("Replying to ...") to one line or all, and gives the row its background.
 */
private fun LiveRows.ownBind(): MethodReference {
    val owns = holderCalls.filter {
        it.definingClass == holderBind.definingClass && it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(rowType, "Z")
    }
    if (owns.size != 1) throw PatchException("the regular row's bind makes ${owns.size} binds of its own")
    return owns.single()
}

/**
 * The chat line builder's parts. Its line method ([line], returning the line's span group) makes the message first
 * ([message], with the sender) and then loops over the sender's badges with the only Iterable.iterator() in it. Pronouns
 * own the first call (it notes the sender for both), third-party badges the loop. A feature that needs a part the
 * builder lacks fails alone.
 */
private class LineParts(
    val builder: ClassDef,
    val sender: Match,
    private val lineMethod: MutableMethod?,
    private val messageMethod: Method?,
) {
    fun line() = lineMethod ?: throw PatchException("the chat line builder makes no single line")
    fun message() = messageMethod ?: throw PatchException("the chat line builder has no single message builder")
}

private fun BytecodePatchContext.lineParts(builder: ClassDef): LineParts {
    val spanGroup = find(chatSpanGroup).method.definingClass
    val sender = find(chatUser)
    val senderType = sender.method.definingClass
    return LineParts(
        builder, sender,
        mutableClassDefBy(builder.type).methods.singleOrNull { it.returnType == spanGroup },
        builder.methods.singleOrNull {
            it.returnType == "Landroid/text/SpannedString;" && !AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.parameterTypes.map(CharSequence::toString).let { types -> types.size == 11 && types[9] == senderType }
        },
    )
}

@Suppress("unused")
val chatPatch = bytecodePatch(name = Group.CHAT.patchName, description = Group.CHAT.description) {
    compatibleWith(TWITCH)
    dependsOn(ledgerPatch)

    execute {
        // Found once, before the features below hook what finds them; each feature that needs them fails alone.
        val liveRows = shared { liveRows() }
        val builder = shared { classDefBy(find(chatLineBuilder).method.definingClass) }
        val lines = shared { lineParts(builder.get()) }

        applyFeature(Registry.chatLook) {
            // The chat's list view takes its RecyclerView from its layout; ViolaTV follows it from there. A row's
            // place in the list is the RecyclerView's one static (View)I method, whatever R8 named it.
            val list = find(chatList)
            val position = classDefBy(RECYCLER_VIEW).methods.singleOrNull {
                AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "I" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/View;")
            } ?: throw PatchException("RecyclerView has no single static (View)I")
            bridge(Ext(CHAT_LOOK, "positionOf"), "$RECYCLER_VIEW->${position.name}(Landroid/view/View;)I")
            hook(list.method, Hook.ReplaceResult(list.resultAfterLiteral(resourceId(ResourceType.ID, "chat_message_recycler_view")), Ext(CHAT_LOOK, "list")))
        }
        applyFeature(Registry.chatFilters) {
            // A live message (LiveChatMessage) is made into a chat row (MessageRecyclerItem) by one method; the
            // chat adds a batch of rows to a list, or hands a single row over as a one-row list. Both keep their field names in
            // their toStrings, and so does the sender (ChatMessageUser).
            val message = find(liveChatMessage)
            val row = find(chatRow)
            val user = find(chatUser)
            val messageType = message.method.definingClass
            val rowType = row.method.definingClass
            val makers = Fingerprint(custom = { method, _ ->
                inTwitch(method.definingClass) && method.returnType == rowType && method.parameterTypes.firstOrNull()?.toString() == messageType
            }).matchAllOrNull().orEmpty()
            val maker = makers.singleOrNull()?.method ?: throw PatchException("${makers.size} methods make a chat row from a message")
            val batches = callersOf(maker.descriptor()).filter { caller ->
                caller.implementation!!.instructions.any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.descriptor() == ARRAY_LIST_ADD }
            }
            val batch = batches.singleOrNull() ?: throw PatchException("${batches.size} methods add new chat rows to a list")
            // The row's bind shared by every kind of row: the (row, Z)V of the class the others extend.
            val binds = Fingerprint(custom = { method, _ ->
                inTwitch(method.definingClass) && method.returnType == "V" &&
                    method.parameterTypes.map(CharSequence::toString) == listOf(rowType, "Z")
            }).matchAllOrNull().orEmpty().map { it.method }
            val bind = binds.singleOrNull { candidate -> binds.all { it === candidate || classDefBy(it.definingClass).superclass == candidate.definingClass } }
                ?: throw PatchException("the chat rows share no single bind")
            val holder = classDefBy(VIEW_HOLDER).fields.singleOrNull { it.type == "Landroid/view/View;" }
                ?: throw PatchException("a ViewHolder has no single view")
            bridge(Ext(CHAT_FILTERS, "messageId"), message.fieldAfter("LiveChatMessage(messageId="))
            bridge(Ext(CHAT_FILTERS, "sender"), message.fieldAfter(", sender="))
            bridge(Ext(CHAT_FILTERS, "tokens"), message.fieldAfter(", messageTokens="))
            bridge(Ext(CHAT_FILTERS, "tagsOf"), message.fieldAfter(", messageTags="))
            bridge(Ext(CHAT_FILTERS, "username"), user.fieldAfter(", username="))
            bridge(Ext(CHAT_FILTERS, "displayName"), user.fieldAfter(", displayName="))
            bridge(Ext(CHAT_FILTERS, "rowId"), row.fieldAfter("MessageRecyclerItem(messageId="))
            bridge(Ext(CHAT_FILTERS, "itemView"), "$VIEW_HOLDER->${holder.name}:Landroid/view/View;")
            hook(maker, Hook.SkipIf(Ext(CHAT_FILTERS, "message"), listOf(Arg.Param(0)), Result.Null))
            hook(batch, Hook.ReplaceCalls(ARRAY_LIST_ADD, Ext(CHAT_FILTERS, "add")))
            // A message that arrives alone is made into a row and handed to the list as a one-row list.
            val singles = batch.implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                .filter { it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;") && it.returnType == "Ljava/util/List;" }
                .map { it.descriptor() }.distinct()
            val single = singles.singleOrNull() ?: throw PatchException("${singles.size} ways to make a one-row list")
            bridge(Ext(CHAT_FILTERS, "listOf"), single)
            hook(batch, Hook.ReplaceCalls(single, Ext(CHAT_FILTERS, "single")))
            hook(bind, Hook.SkipIf(Ext(CHAT_FILTERS, "bind"), listOf(Arg.This, Arg.Param(0)), Result.Void))

            // A video's chat replay (E12): the page of comments (ChommentModel) leaves hidden ones out; the row maker
            // notes each comment's verdict by its text; the row's bind sets the text, then gives the row a background
            // color of its own, and the highlight goes over it.
            val replay = chatReplay()
            val commentType = replay.comment.method.definingClass
            val pages = Fingerprint(custom = { method, _ ->
                inTwitch(method.definingClass) && method.implementation?.instructions?.let { code ->
                    code.any { it.opcode == Opcode.NEW_INSTANCE && ((it as ReferenceInstruction).reference as TypeReference).type == commentType } &&
                        code.any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.descriptor() == ARRAY_LIST_ADD }
                } == true
            }).matchAllOrNull().orEmpty()
            val page = pages.singleOrNull()?.method ?: throw PatchException("${pages.size} methods read a page of chat replay")
            // The row maker makes each comment's text by one call from the comment to a SpannedString.
            val spans = callIn(replay.rows, listOf(commentType), "Landroid/text/SpannedString;")
            for (call in listOf(SET_TEXT, SET_BACKGROUND_COLOR)) {
                if (replay.bind.implementation!!.instructions.none { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.descriptor() == call }) {
                    throw PatchException("the chat replay row's bind does not call $call")
                }
            }
            bridge(Ext(CHAT_FILTERS, "commenter"), replay.comment.fieldAfter(", commenter="))
            bridge(Ext(CHAT_FILTERS, "commentMessage"), replay.comment.fieldAfter(", message="))
            bridge(Ext(CHAT_FILTERS, "commentBody"), find(replayMessage).fieldAfter("ChommentMessageModel(body="))
            val commenter = find(replayCommenter)
            bridge(Ext(CHAT_FILTERS, "commenterName"), commenter.fieldAfter(", username="))
            bridge(Ext(CHAT_FILTERS, "commenterDisplayName"), commenter.fieldAfter(", displayName="))
            bridge(Ext(CHAT_FILTERS, "spansOf"), spans)
            hook(page, Hook.ReplaceCalls(ARRAY_LIST_ADD, Ext(CHAT_FILTERS, "addComment")))
            hook(replay.rows, Hook.ReplaceCalls(spans, Ext(CHAT_FILTERS, "commentSpans")))
            hook(replay.bind, Hook.ReplaceCalls(SET_TEXT, Ext(CHAT_FILTERS, "commentText")))
            hook(replay.bind, Hook.ReplaceCalls(SET_BACKGROUND_COLOR, Ext(CHAT_FILTERS, "commentBackground")))
        }

        // The line builder makes each badge with one static image helper (the builder, an image, ...) and
        // each emote with one method taking the emote.
        val spannable = "Landroid/text/SpannableString;"

        applyFeature(Registry.hideBadges) {
            val builder = builder.get()
            val helper = builder.methods.singleOrNull {
                AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == spannable && it.parameterTypes.size == 6 &&
                    it.parameterTypes[0].toString() == builder.type
            } ?: throw PatchException("the chat line builder has no single image helper")
            val image = classDefBy(helper.parameterTypes[1].toString())
            val size = image.fields.singleOrNull { field ->
                classDefByOrNull(field.type)?.fields?.any { it.name == "Badge" && AccessFlags.STATIC.isSet(it.accessFlags) } == true
            } ?: throw PatchException("a chat image has no single size class")
            bridge(Ext(COMPACT, "sizeOf"), "${image.type}->${size.name}:${size.type}")
            hook(mutableMethod(helper), Hook.ReplaceReturn(Ext(COMPACT, "image"), listOf(Arg.Value, Arg.Param(1))))
        }

        applyFeature(Registry.emotesAsText) {
            val token = find(emoteToken).method.definingClass
            val emote = builder.get().methods.singleOrNull {
                it.returnType == spannable && it.parameterTypes.any { type -> type.toString() == token }
            } ?: throw PatchException("the chat line builder has no single emote")
            hook(mutableMethod(emote), Hook.ReplaceReturn(Ext(COMPACT, "emote")))
        }

        applyFeature(Registry.hideHighlights) {
            // Highlights arrive at one handler of the highlights' events (the only method taking their base
            // class); an added one holds a model whose kind (hype train, gift sub, ...) has Twitch's ID.
            val add = find(addHighlight)
            val event = classDefBy(add.method.definingClass).superclass ?: throw PatchException("an added highlight has no event class")
            val handlers = Fingerprint(custom = { method, _ ->
                inTwitch(method.definingClass) && method.returnType == "V" && method.parameterTypes.map(CharSequence::toString) == listOf(event)
            }).matchAllOrNull().orEmpty()
            val handler = handlers.singleOrNull()?.method ?: throw PatchException("${handlers.size} handlers take highlight events")
            val modelField = add.fieldAfter("AddCommunityHighlight(model=")
            val modelType = modelField.substringAfter(":")
            val kindType = classDefBy(find(hypeTrainKind).method.definingClass).superclass ?: throw PatchException("the hype train has no kind class")
            val kind = classDefBy(modelType).fields.singleOrNull { it.type == kindType } ?: throw PatchException("a highlight has no single kind")
            val id = classDefBy(kindType).fields.singleOrNull { it.type == "Ljava/lang/String;" } ?: throw PatchException("a highlight's kind has no single ID")
            bridge(Ext(HIGHLIGHTS, "modelOf"), modelField)
            bridge(Ext(HIGHLIGHTS, "kindOf"), "$modelType->${kind.name}:$kindType")
            bridge(Ext(HIGHLIGHTS, "idOf"), "$kindType->${id.name}:Ljava/lang/String;")
            hook(handler, Hook.SkipIf(Ext(HIGHLIGHTS, "add"), listOf(Arg.Param(0)), Result.Void))

            // The leaderboards and the extensions' icons hide by their views' names (Highlights.start, at the app's
            // start), so they come back on the open stream once the switch is off.
        }

        applyFeature(Registry.deletedMessages) {
            // A deleted line is redrawn by copying it up to the end of the name (getSpanEnd of the name's span)
            // and appending the placeholder; a chat clear reads the cleared user's tag, empty for everyone.
            val redraw = find(deletedLine).method
            hook(redraw, Hook.ReplaceCalls("Landroid/text/SpannedString;->getSpanEnd(Ljava/lang/Object;)I", Ext(DELETED, "nameEnd")))
            hook(redraw, Hook.ReplaceCalls(APPEND, Ext(DELETED, "append")))
            hook(find(chatModeration).method, Hook.ReplaceCalls(MAP_GET, Ext(DELETED, "clearTag")))
        }

        applyFeature(Registry.firstMessage) {
            // The regular row's bind ends with the rows' shared bind of (row, Z); the live message, and so its tags,
            // is read through the row's lambda that makes its text.
            val rows = liveRows.get()
            val message = find(liveChatMessage)
            bridge(Ext(FIRST_MESSAGE, "rowBind"), rows.shared.descriptor())
            val holderView = classDefBy(VIEW_HOLDER).fields.singleOrNull { it.type == "Landroid/view/View;" }
                ?: throw PatchException("a ViewHolder has no single view")
            bridge(Ext(FIRST_MESSAGE, "itemView"), "$VIEW_HOLDER->${holderView.name}:Landroid/view/View;")
            bridge(Ext(FIRST_MESSAGE, "makerOf"), rows.makerOf)
            bridge(Ext(FIRST_MESSAGE, "messageOf"), rows.messageOf)
            bridge(Ext(FIRST_MESSAGE, "tagsOf"), message.fieldAfter(", messageTags="))
            hook(rows.holderBind, Hook.ReplaceCalls(rows.shared.descriptor(), Ext(FIRST_MESSAGE, "bind")))
        }

        applyFeature(Registry.timestamps) {
            // A line's parts are joined into its text by one of two methods of its span group, each bind; the group's
            // time is null for a message that arrived while watching. One hook there also serves feature E10. The group
            // alone, as in 1.0.0: the line builder's other parts (the builder, the sender) are no business of the times.
            val spanGroup = find(chatSpanGroup)
            val joins = mutableClassDefBy(spanGroup.method.definingClass).methods.filter {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "Landroid/text/SpannedString;" && it.parameterTypes.isEmpty()
            }
            if (joins.size != 2) throw PatchException("a chat line's parts are joined in ${joins.size} ways")
            bridge(Ext(TIMESTAMPS, "timestampOf"), spanGroup.fieldAfter("ChatMessageSpanGroup(timestampSpan="))
            for (join in joins) hook(join, Hook.ReplaceReturn(Ext(TIMESTAMPS, "joined"), listOf(Arg.Value, Arg.This)))
            // A live line's group is made each bind by the row's maker, a lambda over the live message (its one invoke),
            // which keeps when the message was sent. A part the feature works without (1.0.0 had none): without it, a
            // line gets the time it was first joined, as then (sentKnown stays 0 and the extension never mixes the two).
            part("sent_time") {
                val rows = liveRows.get()
                val makers = mutableClassDefBy(rows.messageOf.substringBefore("->")).methods.filter {
                    it.name == "invoke" && it.returnType == "Ljava/lang/Object;" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;")
                }
                val maker = makers.singleOrNull() ?: throw PatchException("the live line's maker makes its line in ${makers.size} ways")
                bridge(Ext(TIMESTAMPS, "messageOf"), rows.messageOf)
                bridge(Ext(TIMESTAMPS, "secondsOf"), find(liveChatMessage).fieldAfter(", timestampSeconds="))
                bridge(Ext(TIMESTAMPS, "sentKnown"), "=1")
                hook(maker, Hook.ReplaceReturn(Ext(TIMESTAMPS, "made"), listOf(Arg.Value, Arg.This)))
            }
        }

        applyFeature(Registry.pronouns) {
            val parts = lines.get()
            val lineMethod = parts.line()
            val message = parts.message()
            val call = "${parts.builder.type}->${message.name}(${message.parameterTypes.joinToString("")})${message.returnType}"
            val calls = lineMethod.implementation!!.instructions.count { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.descriptor() == call }
            if (calls != 1) throw PatchException("the line method builds its message $calls times")
            bridge(Ext(BADGES, "build"), call)
            bridge(Ext(BADGES, "loginOf"), parts.sender.fieldAfter(", username="))
            hook(lineMethod, Hook.ReplaceCalls(call, Ext(BADGES, "message")))
        }

        applyFeature(Registry.thirdPartyBadges) {
            // Who sent the line comes from chat.pronouns' hook of the message's building, which notes the sender for both.
            usesSharedHooks(Registry.pronouns.id)
            val parts = lines.get()
            val lineMethod = parts.line()
            val iterators = lineMethod.implementation!!.instructions.count { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.descriptor() == ITERATOR }
            if (iterators != 1) throw PatchException("the line method loops $iterators times")
            val badgeType = find(badgeModel).method.definingClass
            bridge(Ext(BADGES, "badge"), "$badgeType-><init>(Ljava/lang/String;Ljava/lang/String;)V")
            bridge(Ext(BADGES, "userOf"), parts.sender.fieldAfter("ChatMessageUser(userId="))
            bridge(Ext(BADGES, "spadeId"), "Ltv/twitch/android/models/Tuid;->toSpadeLong()J")
            hook(lineMethod, Hook.ReplaceCalls(ITERATOR, Ext(BADGES, "iterator")))
        }

        applyFeature(Registry.imageInfo) {
            // A line's images are Twitch's chat images (an address and a size class); its taps are added where the
            // line's parts are joined, in the hook feature E6 owns. Twitch's badge registry finds a badge's image with
            // Map.get on its key.
            val builder = builder.get()
            val helper = builder.methods.singleOrNull {
                AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == spannable && it.parameterTypes.size == 6 &&
                    it.parameterTypes[0].toString() == builder.type
            } ?: throw PatchException("the chat line builder has no single image helper")
            val image = classDefBy(helper.parameterTypes[1].toString())
            val url = image.fields.singleOrNull { it.type == "Ljava/lang/String;" } ?: throw PatchException("a chat image has no single address")
            val size = image.fields.singleOrNull { field ->
                classDefByOrNull(field.type)?.fields?.any { it.name == "Badge" && AccessFlags.STATIC.isSet(it.accessFlags) } == true
            } ?: throw PatchException("a chat image has no single size class")
            val registries = Fingerprint(custom = { method, _ ->
                inTwitch(method.definingClass) && method.returnType == "Ljava/lang/String;" &&
                    method.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ltv/twitch/android/models/Tuid;") &&
                    method.implementation?.instructions?.any {
                        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass == "Ljava/util/concurrent/ConcurrentHashMap;"
                    } == true
            }).matchAllOrNull().orEmpty()
            val registry = registries.singleOrNull()?.method ?: throw PatchException("${registries.size} badge registries")
            val key = find(badgeKey)
            bridge(Ext(CHAT_INFO, "urlOf"), "${image.type}->${url.name}:${url.type}")
            bridge(Ext(CHAT_INFO, "sizeOf"), "${image.type}->${size.name}:${size.type}")
            bridge(Ext(CHAT_INFO, "setOf"), key.fieldAfter("BadgeKey(setId="))
            bridge(Ext(CHAT_INFO, "versionOf"), key.fieldAfter(", version="))
            hook(registry, Hook.ReplaceCalls(MAP_GET, Ext(CHAT_INFO, "badge")))
        }

    }
}
