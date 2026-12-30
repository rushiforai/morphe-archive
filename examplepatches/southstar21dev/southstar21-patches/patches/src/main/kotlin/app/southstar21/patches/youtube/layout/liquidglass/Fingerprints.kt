package app.southstar21.patches.youtube.layout.liquidglass

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/** Pages end behind the bar, with its height as padding in their lists, instead of above it. */
internal const val PAGES_BEHIND_BAR_FLAG = 45631257L

/** The bar's see-through color. With it the bar says that pages can go behind it. */
internal const val TRANSLUCENT_STYLE_FLAG = 45633329L

/** The bar's own blurred background, on Android 12 and newer. */
internal const val FROSTED_BACKGROUND_FLAG = 45630927L

/** The bar and the pages leave the room for Android's navigation buttons themselves. */
internal const val COVERS_SYSTEM_BUTTONS_FLAG = 45632194L

/**
 * Gives the bar's height on: to the list of heights at the bottom of the screen that the mini
 * player and the messages stay above, and to the pages, as padding below them unless they are
 * behind the bar. Its parameters are that height and whether the bar can be seen through.
 */
internal object BarRoomFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I", "Z"),
    filters = listOf(
        literal(PAGES_BEHIND_BAR_FLAG),
        methodCall(smali = "Landroid/view/ViewGroup;->setPadding(IIII)V"),
    ),
)

internal const val PIVOT_BAR = "Lcom/google/android/libraries/youtube/rendering/ui/pivotbar/PivotBar;"

/** YouTube's bar taking a touch, a real override that keeps its name. */
internal object BarTouchFingerprint : Fingerprint(
    definingClass = PIVOT_BAR,
    name = "dispatchTouchEvent",
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;"),
)

/** Sets the bar as high as its height field and the navigation bar's together. */
internal object BarHeightFingerprint : Fingerprint(
    definingClass = PIVOT_BAR,
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        opcode(Opcode.IGET),
        opcode(Opcode.IGET),
        opcode(Opcode.ADD_INT_2ADDR),
        opcode(Opcode.NEW_INSTANCE),
    ),
)

/** Gives a new bar its height: the size for it, or what its layout says. */
internal object BarSetUpFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(PIVOT_BAR),
    filters = listOf(resourceLiteral(ResourceType.DIMEN, BAR_HEIGHT_SIZE)),
)

/** Slides the bar out of the way, as far as the height it's made with. */
internal object BarSlideFingerprint : Fingerprint(
    name = "<init>",
    filters = listOf(
        resourceLiteral(ResourceType.DIMEN, BAR_HEIGHT_SIZE),
        opcode(Opcode.FLOAT_TO_INT),
        opcode(Opcode.IPUT),
    ),
)

/** A feed that scrolled: past the touch slop, some accounts get the bar slid away, page by page as the server says. */
internal object FeedScrolledFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/support/v7/widget/RecyclerView;", "I", "I"),
    filters = listOf(
        methodCall(smali = "Landroid/view/ViewConfiguration;->getScaledTouchSlop()I"),
        opcode(Opcode.MOVE_RESULT),
    ),
)

/** What can be at the bottom of the screen: the bar, the mini player, messages and more. */
internal object BottomPartsFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(string("PIVOT_BAR"), string("CONVERSATION_UI"), string("MINI_PLAYER")),
)

/** Notes how high one of those is. The ones above it move with that. */
internal object BottomHeightFingerprint : Fingerprint(
    returnType = "V",
    parameters = { listOf(BottomPartsFingerprint.originalClassDef.type, "I") },
    filters = listOf(
        methodCall(smali = "Ljava/util/EnumMap;->put(Ljava/lang/Enum;Ljava/lang/Object;)Ljava/lang/Object;"),
    ),
)

/** A list that scrolled, before those listening to it hear of it. */
internal object ListScrolledFingerprint : Fingerprint(
    definingClass = "Landroid/support/v7/widget/RecyclerView;",
    returnType = "V",
    parameters = listOf("I", "I"),
    filters = listOf(methodCall(smali = "Landroid/support/v7/widget/RecyclerView;->onScrollChanged(IIII)V")),
)

/** The bar's height, which every list and player that keeps clear of it reads by itself. */
internal const val BAR_HEIGHT_SIZE = "pivot_bar_cairo_height"
