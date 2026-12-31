package io.github.jibrilfr.truequeue.patches.queue

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal const val RECYCLER_VIEW = "Landroid/support/v7/widget/RecyclerView;"

/** The page of the player that shows the queue finds its list. */
internal object QueuePageFingerprint : Fingerprint(
    name = "<init>",
    filters = listOf(
        resourceLiteral(ResourceType.ID, "queue_list"),
        methodCall(name = "findViewById", location = MatchAfterWithin(3)),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        checkCast(RECYCLER_VIEW, location = MatchAfterWithin(2)),
    ),
)

internal object AddDecorationFingerprint : Fingerprint(
    definingClass = RECYCLER_VIEW,
    parameters = listOf("L"),
    returnType = "V",
    filters = listOf(string("Cannot add item decoration during a scroll  or layout")),
)

internal object RefreshDecorationsFingerprint : Fingerprint(
    definingClass = RECYCLER_VIEW,
    parameters = emptyList(),
    returnType = "V",
    filters = listOf(string("Cannot invalidate item decorations during a scroll or layout")),
)

internal fun decorationType() = AddDecorationFingerprint.originalMethod.parameterTypes.single().toString()

/** Asks a decoration how much space it needs around a row. */
internal object MeasureDecorationFingerprint : Fingerprint(
    definingClass = { decorationType() },
    parameters = { listOf("Landroid/graphics/Rect;", "Landroid/view/View;", RECYCLER_VIEW, "L") },
    returnType = { "V" },
)

/** Draws every decoration below the rows. The list then draws the rows, and others above them. */
internal object DrawListFingerprint : Fingerprint(
    definingClass = RECYCLER_VIEW,
    name = "onDraw",
    filters = listOf(
        methodCall(definingClass = { decorationType() }, returnType = "V"),
    ),
)

/** Shows an entry of the queue in a row. */
internal object BindRowFingerprint : Fingerprint(
    parameters = { listOf("L", "L", queueItemType()) },
    returnType = { "V" },
    filters = listOf(
        fieldAccess(definingClass = "this", type = { queueItemType() }, opcode = Opcode.IPUT_OBJECT),
    ),
)

internal object RowViewFingerprint : Fingerprint(
    classFingerprint = BindRowFingerprint,
    parameters = emptyList(),
    returnType = "Landroid/view/View;",
)

/** Moves an entry in the list the user sees, while they drag it. The app is only told once they drop it. */
internal object DragFingerprint : Fingerprint(
    classFingerprint = ShownListFingerprint,
    parameters = listOf("I", "I"),
    returnType = "V",
    custom = { method, _ -> method.name == QueueListMoveFingerprint.originalMethod.name },
)
