package app.tweakbox.patches.reddit.speed

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val JOB = "Lorg/matrix/android/sdk/internal/session/sync/job/SyncThread\$run"
private const val PAGING = "Lorg/matrix/android/sdk/internal/session/room/paging/PagingRoomSummaryStableSortOrder"
internal const val REDUCE_PINS = "$PAGING\$onPinnedRoomsUpdated\$1\$1;"
internal const val REDUCE_ROOMS = "$PAGING\$processRoomUpdates\$1\$1;"
internal const val LIST = "Ljava/util/List;"

internal object SyncLoopFingerprint : Fingerprint(
    name = "run",
    parameters = emptyList(),
    returnType = "V",
    filters = listOf(
        fieldAccess(type = "J", opcode = Opcode.IGET_WIDE),
        string("Execute sync request with timeout "),
        methodCall(definingClass = "$JOB\$sync\$1;", name = "<init>"),
        opcode(Opcode.INVOKE_STATIC, location = MatchAfterWithin(2)),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        methodCall(definingClass = "$JOB\$6;", name = "<init>"),
        methodCall(parameters = listOf("Lkotlin/jvm/functions/Function2;"), location = MatchAfterImmediately()),
        string("...Continue"),
    ),
)

internal object ChatsPageFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/matrix/domain/usecases/GetPagedChatsUseCase\$invoke\$\$inlined\$flatMapLatest\$1;",
    name = "invokeSuspend",
    filters = listOf(
        fieldAccess(name = "\$membership\$inlined", type = LIST),
        fieldAccess(opcode = Opcode.IGET, type = "I"),
        methodCall(parameters = listOf("I", LIST)),
    ),
)

internal object InitialPinsFingerprint : Fingerprint(
    definingClass = "$PAGING\$loadMore\$2\$1\$1;",
    name = "invokeSuspend",
    filters = listOf(
        fieldAccess(name = "\$\$this\$updateRooms", type = LIST, opcode = Opcode.IGET_OBJECT),
        string("com.reddit.pinned_rooms"),
        fieldAccess(definingClass = "Lorg/matrix/android/sdk/api/session/accountdata/UserAccountDataPinnedRoomsContent;", type = LIST),
        fieldAccess(name = "this\$0", opcode = Opcode.IGET_OBJECT),
        methodCall(definingClass = "$PAGING\$onPinnedRoomsUpdated\$1;", name = "<init>", location = MatchAfterWithin(3)),
    ),
)

internal object InitialPinsLegacyFingerprint : Fingerprint(
    definingClass = "$PAGING\$loadMore\$2\$1\$1;",
    name = "invokeSuspend",
    filters = listOf(
        fieldAccess(name = "\$\$this\$updateRooms", type = LIST, opcode = Opcode.IGET_OBJECT),
        string("com.reddit.pinned_rooms"),
        methodCall(definingClass = "Lorg/matrix/android/sdk/api/session/accountdata/UserAccountDataPinnedRoomsContent;", returnType = LIST),
        fieldAccess(name = "this\$0", opcode = Opcode.IGET_OBJECT),
        methodCall(parameters = listOf(LIST), returnType = "V", location = MatchAfterImmediately()),
    ),
)

internal object PinLookupFingerprint : Fingerprint(
    definingClass = "$PAGING\$onPinnedRoomsUpdated\$1;",
    name = "invokeSuspend",
    filters = listOf(
        methodCall(parameters = listOf("Ljava/lang/Iterable;"), returnType = "L"),
        methodCall(definingClass = REDUCE_PINS, name = "<init>"),
        fieldAccess(type = "Ljava/lang/String;", opcode = Opcode.IGET_OBJECT),
        fieldAccess(type = "Lorg/matrix/android/sdk/internal/database/RoomSessionDatabase;"),
        methodCall(definingClass = "Lorg/matrix/android/sdk/internal/database/RoomSessionDatabase;"),
        methodCall(parameters = listOf("Ljava/util/Set;"), returnType = "Ljava/util/Map;"),
    ),
)
