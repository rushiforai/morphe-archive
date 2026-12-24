package app.tweakbox.patches.reddit.chat

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal const val EVENT = "Lorg/matrix/android/sdk/api/session/events/model/Event;"
internal const val TIMELINE_EVENT = "Lorg/matrix/android/sdk/api/session/room/timeline/TimelineEvent;"
internal const val SENDER_INFO = "Lorg/matrix/android/sdk/api/session/room/sender/SenderInfo;"
internal const val MEMBERSHIP = "Lorg/matrix/android/sdk/api/session/room/model/Membership;"
internal const val ROOM_TYPE = "Lcom/reddit/matrix/domain/model/RoomType;"
internal const val MESSAGE_TYPE = "Lcom/reddit/matrix/domain/model/MessageType;"
internal const val FUNCTION_1 = "Lkotlin/jvm/functions/Function1;"
internal const val CHAT_VIEW_MODEL = "Lcom/reddit/matrix/feature/chat/ChatViewModel;"
internal const val COMPOSITION_VIEW_MODEL = "Lcom/reddit/screen/presentation/CompositionViewModel;"
internal const val CHAT_HOME_SCREEN = "Lcom/reddit/matrix/feature/home/ChatHomeScreen;"
internal const val CHAT_V2_HOME_SCREEN = "Lcom/reddit/matrix/feature/home/v2/ChatV2HomeScreen;"
internal const val CHAT_HOME_VIEW_MODEL = "Lcom/reddit/matrix/feature/home/ChatHomeViewModel;"
internal const val CHAT_V2_HOME_VIEW_MODEL = "Lcom/reddit/matrix/feature/home/v2/ChatV2HomeViewModel;"
internal const val CREDENTIALS = "Lorg/matrix/android/sdk/api/auth/data/Credentials;"

internal const val CHAT_SCREEN = "Lcom/reddit/matrix/feature/chat/ChatScreen;"

// Every way out of a screen removes its entry here: the header arrow, the back button and a finished swipe.
internal object RemoveScreenFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/navstack/NavStackHostImpl\$removeEntryAt\$2;",
    name = "invokeSuspend",
    filters = listOf(
        methodCall(definingClass = "Ljava/util/List;", name = "get"),
        opcode(Opcode.CHECK_CAST, location = MatchAfterWithin(4)),
        fieldAccess(opcode = Opcode.IGET_OBJECT, location = MatchAfterWithin(2)),
    ),
)

// A swipe back shows the screen below from its first movement.
internal object StartBackSwipeFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf(),
    filters = listOf(
        methodCall(definingClass = "Lkotlin/Pair;", name = "component1"),
        opcode(Opcode.CHECK_CAST, location = MatchAfterWithin(3)),
        methodCall(definingClass = "Lkotlin/Pair;", name = "component2"),
        opcode(Opcode.CHECK_CAST, location = MatchAfterWithin(3)),
        methodCall(returnType = "V", parameters = listOf(), location = MatchAfterWithin(3)),
        fieldAccess(
            definingClass = "Lcom/reddit/navstack/AttachLifecycleCallCoordinator\$PredictiveBackDestinationState;",
            name = "InProgress",
        ),
    ),
)

internal object ChatScreenModelFingerprint : Fingerprint(
    definingClass = CHAT_SCREEN,
    returnType = CHAT_VIEW_MODEL,
    parameters = listOf(),
)

// Compose group keys for the pinned build. The first object field read follows the skip branch.
internal object ChatHeaderActionsFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        literal(0x2968529c),
        methodCall(parameters = listOf("I"), location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_OBJECT),
        literal(-0x5cd57260),
    ),
)

internal object ComposeAndroidViewFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(FUNCTION_1, "L", FUNCTION_1, "L", "I", "I"),
    filters = listOf(literal(-0x6a521d79)),
)

internal object FillMaxWidthFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    filters = listOf(
        fieldAccess(
            definingClass = "Landroidx/compose/foundation/layout/Direction;",
            name = "Horizontal",
            opcode = Opcode.SGET_OBJECT,
        ),
        fieldAccess(opcode = Opcode.SPUT_OBJECT, location = MatchAfterWithin(4)),
    ),
)

internal object ChatHomeViewStateFingerprint : Fingerprint(
    strings = listOf("ChatHomeViewState(tabsViewState="),
)

internal object ChatV2HomeViewStateFingerprint : Fingerprint(
    strings = listOf("ChatV2HomeViewState(tabsViewState="),
)

internal object ChatHomeScreenRenderFingerprint : Fingerprint(
    definingClass = CHAT_HOME_SCREEN,
    returnType = "V",
    // A composable: the composer and Compose's changed flags.
    parameters = listOf("L", "I"),
    filters = listOf(
        methodCall(definingClass = CHAT_HOME_SCREEN, returnType = CHAT_HOME_VIEW_MODEL),
    ),
)

internal object ChatV2HomeScreenRenderFingerprint : Fingerprint(
    definingClass = CHAT_V2_HOME_SCREEN,
    returnType = "V",
    // A composable: the composer and Compose's changed flags.
    parameters = listOf("L", "I"),
    filters = listOf(
        methodCall(definingClass = CHAT_V2_HOME_SCREEN, returnType = CHAT_V2_HOME_VIEW_MODEL),
    ),
)

internal object ChatHomeHeaderColumnFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        literal(0x78faf403),
        methodCall(parameters = listOf("I"), location = MatchAfterImmediately()),
        fieldAccess(type = "Lkotlin/jvm/functions/Function2;", opcode = Opcode.SGET_OBJECT),
        fieldAccess(opcode = Opcode.IGET_OBJECT, location = MatchAfterWithin(4)),
    ),
)

internal object ChatV2HomeHeaderColumnFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        literal(0x7247e621),
        methodCall(parameters = listOf("I"), location = MatchAfterImmediately()),
        string("chat_inbox_tabs"),
        fieldAccess(opcode = Opcode.IGET_OBJECT, location = MatchAfterWithin(5)),
    ),
)

internal object HomeSessionChainFingerprint : Fingerprint(
    definingClass = CHAT_V2_HOME_VIEW_MODEL,
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT),
        fieldAccess(opcode = Opcode.IGET_OBJECT, location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_OBJECT, location = MatchAfterImmediately()),
        newInstance(
            "Lcom/reddit/matrix/data/repository/MatrixBadgingRepositoryImpl\$invitesCountFlow\$\$inlined\$flatMapLatest\$1;",
            location = MatchAfterImmediately(),
        ),
    ),
)

internal object SessionParamsFingerprint : Fingerprint(
    strings = listOf("SessionParams(credentials="),
)

internal object CredentialsFingerprint : Fingerprint(
    definingClass = CREDENTIALS,
    filters = listOf(
        string(", accessToken="),
        string("Credentials(userId="),
        nextObjectField("Ljava/lang/String;"),
        nextObjectField("Ljava/lang/String;"),
    ),
)

internal object ChatViewStateFingerprint : Fingerprint(
    filters = listOf(
        string("ChatViewState(session="), nextObjectField(),
        string(", room="), nextObjectField(),
        string(", content="), nextObjectField(),
    ),
)

// The chat event the app sends for its own event_id deep links: scroll to the message and flash it.
internal object ScrollToMessageFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    strings = listOf("ScrollToMessage(eventId="),
)

// R8 batches toString constants so displayName is read immediately after ", directUserId=".
internal object RoomStateFingerprint : Fingerprint(
    filters = listOf(
        string("RoomSummaryViewState(roomId="), nextObjectField("Ljava/lang/String;"),
        string(", directUserId="), nextObjectField("Ljava/lang/String;"),
        string(", membership="), nextObjectField(MEMBERSHIP),
        string(", roomType="), nextObjectField(ROOM_TYPE),
    ),
)

internal object ContentStateFingerprint : Fingerprint(
    filters = listOf(string("ContentViewState(messages="), nextObjectField("Ljava/util/List;")),
)

internal object VisibleMessageFingerprint : Fingerprint(
    strings = listOf("Message(moderationStatus="),
    filters = listOf(
        string(", timelineEvent="), nextObjectField(TIMELINE_EVENT),
        string(", isRedactedContent="),
        fieldAccess(type = "Z", opcode = Opcode.IGET_BOOLEAN, location = MatchAfterWithin(6)),
    ),
)

internal object MessageBodyFingerprint : Fingerprint(
    classFingerprint = VisibleMessageFingerprint,
    name = "<init>",
    filters = listOf(
        methodCall(name = "getBody", returnType = "Ljava/lang/String;"),
        fieldAccess(type = "Ljava/lang/String;", opcode = Opcode.IPUT_OBJECT, location = MatchAfterWithin(5)),
    ),
)

internal object MessageTypeFingerprint : Fingerprint(
    classFingerprint = VisibleMessageFingerprint,
    returnType = MESSAGE_TYPE,
    filters = listOf(fieldAccess(definingClass = MESSAGE_TYPE, name = "TEXT", opcode = Opcode.SGET_OBJECT)),
)

internal object TimelineEventFingerprint : Fingerprint(
    definingClass = TIMELINE_EVENT,
    filters = listOf(
        string("TimelineEvent(root="), nextObjectField(EVENT),
        string(", eventId="), nextObjectField("Ljava/lang/String;"),
        string(", senderInfo="), nextObjectField(SENDER_INFO),
    ),
)

internal object EventMetadataFingerprint : Fingerprint(
    definingClass = EVENT,
    filters = listOf(
        string(", originServerTs="), nextObjectField("Ljava/lang/Long;"),
        string(", roomId="), nextObjectField("Ljava/lang/String;"),
        fieldAccess(type = "Ljava/lang/String;", opcode = Opcode.IGET_OBJECT, location = MatchAfterImmediately()),
    ),
)

internal object SenderInfoFingerprint : Fingerprint(
    definingClass = SENDER_INFO,
    filters = listOf(
        string("SenderInfo(userId="), nextObjectField("Ljava/lang/String;"),
        fieldAccess(type = "Ljava/lang/String;", opcode = Opcode.IGET_OBJECT, location = MatchAfterImmediately()),
        nextObjectField("Ljava/lang/String;"),
    ),
)

private fun nextObjectField(type: String? = null) =
    fieldAccess(type = type, opcode = Opcode.IGET_OBJECT, location = MatchAfterWithin(7))

internal object MemberFingerprint : Fingerprint(
    filters = listOf(
        string("RoomMemberSummary(membership="), nextObjectField(MEMBERSHIP),
        string(", userId="), nextObjectField("Ljava/lang/String;"),
        string(", displayName="), nextObjectField("Ljava/lang/String;"),
        string(", avatarUrl="), nextObjectField("Ljava/lang/String;"),
    ),
)

internal object PowerLevelFingerprint : Fingerprint(
    parameters = listOf("Ljava/lang/String;"),
    returnType = "I",
    filters = listOf(
        fieldAccess(type = "Lorg/matrix/android/sdk/api/session/room/model/PowerLevelsContent;"),
        methodCall(definingClass = "Ljava/util/Map;", name = "get"),
    ),
)

internal object JoinedMembersFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/matrix/data/repository/RoomRepositoryImpl\$setupRoomObservers\$8;",
    name = "invokeSuspend",
    filters = listOf(
        fieldAccess(name = "this\$0", opcode = Opcode.IGET_OBJECT),
        fieldAccess(opcode = Opcode.IGET_OBJECT, location = MatchAfterImmediately()),
        methodCall(parameters = listOf("Ljava/lang/Object;"), location = MatchAfterImmediately()),
    ),
)

internal object PinnedMessagesObserverFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/matrix/data/repository/RoomRepositoryImpl\$setupRoomObservers\$6;",
    name = "invokeSuspend",
    filters = listOf(
        fieldAccess(name = "this\$0", opcode = Opcode.IGET_OBJECT),
        fieldAccess(opcode = Opcode.IGET_OBJECT, location = MatchAfterImmediately()),
        newInstance("Ljava/util/ArrayList;", location = MatchAfterImmediately()),
    ),
)

internal object ProfileFingerprint : Fingerprint(
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = "Lcom/reddit/matrix/feature/user/presentation/UserActionsScreen\$Args;", name = "<init>"),
        string("screen_args"),
    ),
)

internal object AvatarUrlFingerprint : Fingerprint(
    parameters = listOf("L", "Ljava/lang/String;", "I"),
    returnType = "Ljava/lang/String;",
    strings = listOf("mxc://", "&height=", "&method="),
)

internal const val SCROLL_ALIGN = "Lcom/reddit/matrix/feature/chat/ScrollToAlign;"

private object ChatAnchorFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    strings = listOf("AnchorToEvent(id="),
)

internal object ChatAnchorConstructorFingerprint : Fingerprint(
    classFingerprint = ChatAnchorFingerprint,
    name = "<init>",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", SCROLL_ALIGN, "I"),
    filters = listOf(methodCall(definingClass = "Ljava/util/UUID;", name = "randomUUID")),
)
