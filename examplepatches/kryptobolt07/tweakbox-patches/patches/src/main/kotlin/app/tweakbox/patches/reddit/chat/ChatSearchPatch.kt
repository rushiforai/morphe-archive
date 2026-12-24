package app.tweakbox.patches.reddit.chat

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.readXml
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.registersUsed
import app.tweakbox.patches.reddit.settings.enablePatch
import app.tweakbox.patches.reddit.settings.tweakboxSettingsPatch
import app.tweakbox.patches.shared.Constants.COMPATIBILITY_REDDIT
import app.tweakbox.patches.shared.executeNamed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val SEARCH = "Lapp/tweakbox/extension/reddit/ChatSearch;"
private const val SNAPSHOT = "Lapp/tweakbox/extension/reddit/ChatSearch\$Snapshot;"
private const val SEARCH_INDEX = "Lapp/tweakbox/extension/reddit/ChatSearchIndex;"
private const val VISIBLE_EVENT = "Lapp/tweakbox/extension/reddit/ChatSearchIndex\$VisibleEvent;"

private object SearchResources

/**
 * Shared runtime plumbing used by both `Search chat messages` and `Mark chat messages unread`.
 * Unnamed so it is never offered on its own.
 */
internal val chatCorePatch = patch {
    extendWith("extensions/reddit.mpe")
    dependsOn(tweakboxSettingsPatch, redditImagesPatch)

    executeNamed("Chat support") {
        checkNotNull(SearchResources::class.java.getResourceAsStream("/reddit/chat/values/strings.xml")).use { source ->
            readXml(source).use { strings ->
                resourceXml("res/values/strings.xml").use { destination ->
                    strings.elements("string").forEach { destination.root.appendCopy(it) }
                }
                resourceXml("res/values/plurals.xml").use { destination ->
                    strings.elements("plurals").forEach { destination.root.appendCopy(it) }
                }
            }
        }

        val header = ChatHeaderActionsFingerprint.match()
        val composer = header.instructionMatches[1].instruction.registersUsed.first()
        val firstStateRead = header.instructionMatches[2]
        val state = (firstStateRead.instruction as TwoRegisterInstruction).registerB

        val androidView = ComposeAndroidViewFingerprint.originalMethod
        val composerType = androidView.parameterTypes[3]
        replaceBridge(SEARCH, "renderAndroidView", locals = 6) {
            """
                move-object v0, p0
                const/4 v1, 0x0
                move-object v2, p1
                move-object v3, p2
                check-cast v3, $composerType
                const/4 v4, 0x0
                const/4 v5, 0x2
                invoke-static/range {v0 .. v5}, $androidView
                return-void
            """
        }

        val chat = ChatViewStateFingerprint.match().instructionMatches
        val room = RoomStateFingerprint.match().instructionMatches
        val messages = ContentStateFingerprint.match().instructionMatches[1].fieldReference
        val session = chat[1].fieldReference
        val roomState = chat[3].fieldReference
        val content = chat[5].fieldReference
        val roomId = room[1].fieldReference
        val roomName = room[3].fieldReference
        val membership = room[5].fieldReference
        val roomType = room[7].fieldReference
        // Java decides which chats can be searched. This only hands over the parts of the view state.
        replaceBridge(SEARCH, "readSnapshot", locals = 7) {
            """
                check-cast p0, ${session.definingClass}
                iget-object v0, p0, $roomState
                if-eqz v0, :unsupported
                iget-object v1, p0, $session
                iget-object v2, v0, $roomId
                iget-object v3, v0, $roomName
                iget-object v4, p0, $content
                if-eqz v4, :loading
                iget-object v4, v4, $messages
                :loading
                iget-object v5, v0, $membership
                iget-object v6, v0, $roomType
                invoke-static/range {v1 .. v6}, $SEARCH->snapshot(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/util/List;Ljava/lang/Object;Ljava/lang/Object;)$SNAPSHOT
                move-result-object v0
                return-object v0
                :unsupported
                const/4 v0, 0x0
                return-object v0
            """
        }

        // Jump: the view state builder records its view model; results dispatch the app's own scroll event.
        val viewStateType = ChatViewStateFingerprint.classDef.type
        val builder = Fingerprint(
            definingClass = CHAT_VIEW_MODEL,
            filters = listOf(
                methodCall(definingClass = viewStateType, name = "<init>"),
                opcode(Opcode.RETURN_OBJECT, location = MatchAfterWithin(6)),
            ),
        ).match()
        val stateReturn = builder.instructionMatches[1]
        val builtState = (stateReturn.instruction as OneRegisterInstruction).registerA
        val builderMethod = builder.method
        val modelRegister = builderMethod.p0Register
        val scratchState = builderMethod.findFreeRegister(stateReturn.index, builtState, modelRegister)
        val scratchModel = builderMethod.findFreeRegister(stateReturn.index, builtState, modelRegister, scratchState)
        check(scratchState <= 15 && scratchModel <= 15) { "Scratch registers do not fit a 4-bit invoke" }
        builder.method.addInstructions(
            stateReturn.index,
            """
                move-object/from16 v$scratchState, v$builtState
                move-object/from16 v$scratchModel, p0
                invoke-static {v$scratchState, v$scratchModel}, $SEARCH->bindViewModel(Ljava/lang/Object;Ljava/lang/Object;)V
            """,
        )
        // Both immediate and reloaded timeline jumps build this same native anchor.
        val anchor = ChatAnchorConstructorFingerprint.method
        val scratch = anchor.findFreeRegister(0)
        anchor.addInstructions(0, """
            invoke-static/range {p2 .. p2}, $SEARCH->centerAnchor(Ljava/lang/String;)Z
            move-result v$scratch
            if-eqz v$scratch, :original
            sget-object p3, $SCROLL_ALIGN->Center:$SCROLL_ALIGN
            :original
            nop
        """)
        val scrollEvent = ScrollToMessageFingerprint.classDef.type
        replaceBridge(SEARCH, "newScrollToMessage", locals = 1) {
            """
                new-instance v0, $scrollEvent
                invoke-direct {v0, p0}, $scrollEvent-><init>(Ljava/lang/String;)V
                return-object v0
            """
        }
        replaceBridge(SEARCH, "dispatch", locals = 0) {
            """
                check-cast p0, $COMPOSITION_VIEW_MODEL
                invoke-virtual {p0, p1}, $COMPOSITION_VIEW_MODEL->onEvent(Ljava/lang/Object;)V
                return-void
            """
        }

        val message = VisibleMessageFingerprint.match().instructionMatches
        val timeline = TimelineEventFingerprint.match().instructionMatches
        val event = EventMetadataFingerprint.match().instructionMatches
        val senderMatches = SenderInfoFingerprint.match().instructionMatches
        val senderId = senderMatches[1].fieldReference
        val senderName = senderMatches[2].fieldReference
        val avatar = senderMatches[3].fieldReference
        val timelineEvent = message[1].fieldReference
        val redacted = message[3].fieldReference
        val body = MessageBodyFingerprint.match().instructionMatches[1].fieldReference
        val kind = MessageTypeFingerprint.originalMethod
        val rootEvent = timeline[1].fieldReference
        val eventId = timeline[3].fieldReference
        val senderInfo = timeline[5].fieldReference
        val timestamp = event[1].fieldReference
        val eventRoomId = event[4].fieldReference
        replaceBridge(SEARCH_INDEX, "readMessage", locals = 10) {
            """
                instance-of v0, p0, ${timelineEvent.definingClass}
                if-eqz v0, :skip
                check-cast p0, ${timelineEvent.definingClass}
                iget-object v9, p0, $timelineEvent
                if-eqz v9, :skip
                iget-object v1, v9, $eventId
                if-eqz v1, :skip
                iget-object v2, v9, $rootEvent
                if-eqz v2, :skip
                iget-object v4, v2, $timestamp
                iget-object v2, v2, $eventRoomId
                if-eqz v2, :check_redacted
                invoke-virtual {p1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v2
                if-eqz v2, :skip
                :check_redacted
                iget-boolean v8, p0, $redacted
                if-eqz v8, :read_kind
                const/4 v2, 0x0
                const/4 v3, 0x0
                const-string v5, ""
                const/4 v6, 0x0
                const-string v7, ""
                goto :create
                :read_kind
                invoke-virtual {p0}, $kind
                move-result-object v2
                const-string v7, ""
                sget-object v3, $MESSAGE_TYPE->TEXT:$MESSAGE_TYPE
                if-ne v2, v3, :check_image
                goto :read_body
                :check_image
                sget-object v3, $MESSAGE_TYPE->IMAGE:$MESSAGE_TYPE
                if-ne v2, v3, :check_gif
                const-string v7, "image"
                goto :read_body
                :check_gif
                sget-object v3, $MESSAGE_TYPE->GIF:$MESSAGE_TYPE
                if-ne v2, v3, :check_sticker
                const-string v7, "gif"
                goto :read_body
                :check_sticker
                sget-object v3, $MESSAGE_TYPE->STICKER:$MESSAGE_TYPE
                if-ne v2, v3, :skip
                const-string v7, "sticker"
                :read_body
                iget-object v5, p0, $body
                if-nez v5, :read_sender
                const-string v5, ""
                :read_sender
                const/4 v2, 0x0
                const/4 v3, 0x0
                const/4 v6, 0x0
                iget-object v9, v9, $senderInfo
                if-eqz v9, :create
                iget-object v2, v9, $senderId
                iget-object v3, v9, $senderName
                iget-object v6, v9, $avatar
                :create
                new-instance v0, $VISIBLE_EVENT
                invoke-direct/range {v0 .. v8}, $VISIBLE_EVENT-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Long;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Z)V
                return-object v0
                :skip
                const/4 v0, 0x0
                return-object v0
            """
        }

        val navigator = installChatPeople(builder.classDef.fields, session.type)
        installHomeSearch(androidView, composerType, navigator.navigatorType, navigator.route)
        installHighlights(timelineEvent, eventId)
        header.method.addInstruction(
            firstStateRead.index,
            "invoke-static {v$state, v$composer}, $SEARCH->render(Ljava/lang/Object;Ljava/lang/Object;)V",
        )
    }
}

@Suppress("unused")
val chatSearchPatch = patch(
    name = "Search chat messages",
    description = "Adds search on Chats home and inside conversations, with filters, media gallery and local history options.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    extendWith("extensions/reddit.mpe")
    dependsOn(chatCorePatch)

    executeNamed("Search chat messages") {
        val room = RoomStateFingerprint.match().instructionMatches
        val roomId = room[1].fieldReference
        val roomName = room[3].fieldReference
        // Every reader of the title takes it from this state, so a recovered name belongs in its constructor.
        val titled = Fingerprint(
            classFingerprint = RoomStateFingerprint,
            name = "<init>",
            filters = listOf(
                fieldAccess(definingClass = roomId.definingClass, name = roomId.name, opcode = Opcode.IPUT_OBJECT),
                fieldAccess(definingClass = roomName.definingClass, name = roomName.name, opcode = Opcode.IPUT_OBJECT),
            ),
        ).match()
        val (idRegister, nameRegister) = titled.instructionMatches.map {
            (it.instruction as TwoRegisterInstruction).registerA
        }
        titled.method.addInstructions(
            0,
            """
                invoke-static {v$idRegister, v$nameRegister}, $SEARCH->roomTitle(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$nameRegister
            """,
        )
        installReturnToResults()
        enablePatch("chatSearch")
    }
}

internal fun replaceBridge(owner: String, name: String, locals: Int, smali: () -> String) {
    val match = Fingerprint(definingClass = owner, name = name).match()
    val original = match.method
    val replacement = MutableMethod(
        ImmutableMethod(
            owner, name, original.parameters, original.returnType, original.accessFlags,
            original.annotations, original.hiddenApiRestrictions,
            MutableMethodImplementation(locals + original.parameters.sumOf { if (it.type == "J" || it.type == "D") 2 else 1 }),
        ),
    )
    replacement.addInstructions(0, smali())
    match.classDef.methods.remove(original)
    match.classDef.methods.add(replacement)
}
