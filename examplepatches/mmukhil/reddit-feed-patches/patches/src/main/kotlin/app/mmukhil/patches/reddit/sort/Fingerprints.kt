package app.mmukhil.patches.reddit.sort

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal const val SORT_TYPE_CLASS = "Lcom/reddit/listing/model/sort/SortType;"
internal const val TIME_FRAME_CLASS = "Lcom/reddit/listing/model/sort/SortTimeFrame;"
private const val LISTING_TYPE_CLASS = "Lcom/reddit/listing/common/ListingType;"

/**
 * Creates the list of options of the sort menu, which has only Best and New.
 */
internal object SortMenuOptionsFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = SORT_TYPE_CLASS, name = "BEST"),
        methodCall(opcode = Opcode.INVOKE_DIRECT, name = "<init>", parameters = listOf(SORT_TYPE_CLASS, "I")),
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = SORT_TYPE_CLASS, name = "NEW"),
        methodCall(opcode = Opcode.INVOKE_DIRECT, name = "<init>", parameters = listOf(SORT_TYPE_CLASS, "I")),
        opcode(Opcode.FILLED_NEW_ARRAY, MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        opcode(Opcode.INVOKE_STATIC, MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        fieldAccess(
            opcode = Opcode.SPUT_OBJECT,
            type = "Ljava/util/List;",
            location = MatchAfterImmediately()
        )
    )
)

/**
 * Shows the sort menu.
 */
internal object SortMenuFingerprint : Fingerprint(
    classFingerprint = SortMenuOptionsFingerprint,
    returnType = "V",
    parameters = listOf(
        SORT_TYPE_CLASS, // Current sort.
        "Lkotlin/jvm/functions/Function1;",
        "L",
        "I"
    ),
    filters = listOf(
        // Text of the option.
        opcode(Opcode.NEW_INSTANCE),
        // Is the option the current sort.
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = SORT_TYPE_CLASS),
        opcode(Opcode.IF_NE, MatchAfterImmediately()),
        // Click on the option.
        opcode(Opcode.NEW_INSTANCE)
    )
)

/**
 * Checks if the Following tab has a sort menu.
 */
internal object FollowingSortEnabledFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "Lcom/reddit/feedslegacy/switcher/homepager/model/HomePagerScreenTabUiModel;"
        ),
        string("following"),
        // Feature flag.
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, returnType = "Z", parameters = listOf())
    )
)

/**
 * Loads the saved sort of the Following feed for the sort menu.
 */
internal object LoadFollowingSortFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = LISTING_TYPE_CLASS, name = "FOLLOWING"),
        string("following"),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            parameters = listOf("Ljava/lang/String;", LISTING_TYPE_CLASS, "L")
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            type = SORT_TYPE_CLASS,
            location = MatchAfterImmediately()
        )
    )
)

/**
 * Saves the sort picked in the sort menu, without a time range. The class name is not obfuscated.
 */
internal object SaveFollowingSortFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/feedslegacy/switcher/impl/homepager/" +
            "HomePagerScreenPresenter\$onFollowingSortSelected\$1\$1;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "this", name = "\$sortType"),
        methodCall(
            opcode = Opcode.INVOKE_DIRECT,
            name = "<init>",
            parameters = listOf(SORT_TYPE_CLASS, TIME_FRAME_CLASS),
            location = MatchAfterImmediately()
        )
    )
)
