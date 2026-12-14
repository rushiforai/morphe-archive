package dev.jason.gboardpatches.patches.gboard.features.swiperightundo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8Release
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8_1

/**
 * Swipe right, after a scrub-delete gesture, to restore what that gesture removed.
 *
 * Gboard already does everything except ask: the scrub-delete state records the text it took, and
 * its `UNDO_MULTI_DELETION` event handler restores it. This patch only turns a rightward finish
 * into that stock event.
 *
 * On 18.8.1 the scrub state is `Laelw;`. Its `a(I)` is the finish entry: the count is positive for
 * a rightward scrub (`e(I)` clamps it with `Math.min(0, count)`), and stock then deletes nothing.
 * `a(I)` is reached only from the IME event dispatcher's scrub-finish branch, so a positive count
 * there is exactly "the finger went right and lifted".
 *
 * The event is built the way stock builds synthetic events: a `Lagmb` key-data with the stock
 * `UNDO_MULTI_DELETION` code (-10137) and maximum priority, wrapped by `Ladan->d`. It is handed to
 * the same sink `Laelw->e(I)` uses for its own `SCRUB_DELETE` event, so the stock dispatcher runs
 * the stock undo handler; no slot field or re-commit method is named here.
 *
 * Returning an empty string is the finish's own "removed nothing" answer.
 */
val gboardSwipeRightUndoPatch = bytecodePatch(
    name = "Swipe Right to Undo",
    description = "向右滑動以還原上一次滑動刪除的文字。\n" +
        "Swipe right after deleting to put the words back, using Gboard's own undo.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8_1())

    execute {
        val sink = resolveSink()
        requireStockFinish()
        applyRightwardUndo(sink)
    }
}

private const val SCRUB_STATE = "Laelw;"
private const val EVENT = "Ladan;"
private const val KEY_DATA = "Lagmb;"
private const val EVENT_FROM_KEY_DATA = "$EVENT->d($KEY_DATA)$EVENT"
private const val KEY_DATA_CTOR = "$KEY_DATA-><init>(ILagma;Ljava/lang/Object;I)V"
private const val UNDO_MULTI_DELETION = -10137
private const val EVENT_PRIORITY = 0x7fffffff
private const val NOT_RIGHTWARD = "jasondev_swipe_right_stock"

private data class Sink(val field: String, val send: String)

private fun BytecodePatchContext.scrubMethod(name: String, parameters: List<String>) =
    mutableClassDefBy(SCRUB_STATE).methods.firstOrNull { method ->
        method.name == name &&
            method.returnType == "Ljava/lang/CharSequence;" &&
            method.parameterTypes == parameters &&
            method.implementation != null
    } ?: error("Gboard scrub-delete $SCRUB_STATE->$name$parameters not found")

private fun BytecodePatchContext.scrubFinish() = scrubMethod("a", listOf("I"))
private fun BytecodePatchContext.scrubDelete() =
    mutableClassDefBy(SCRUB_STATE).methods.firstOrNull { method ->
        method.name == "e" &&
            method.returnType == "V" &&
            method.parameterTypes == listOf("I") &&
            method.implementation != null
    } ?: error("Gboard scrub-delete $SCRUB_STATE->e(I) not found")

/**
 * The event sink is derived from the stock `SCRUB_DELETE` event `e(I)` sends: its last
 * `invoke-interface` carrying a `Ladan;` is the dispatch, and the `iget-object` that loaded that
 * receiver is where the sink is kept.
 */
private fun BytecodePatchContext.resolveSink(): Sink {
    val delete = scrubDelete()
    val body = delete.instructions.toList()
    val sendIndex = body.indexOfLast { instruction ->
        instruction.opcode == Opcode.INVOKE_INTERFACE &&
            (instruction as? ReferenceInstruction)?.reference.let { reference ->
                reference is MethodReference &&
                    reference.returnType == "V" &&
                    reference.parameterTypes == listOf(EVENT)
            }
    }
    check(sendIndex > 0) { "The scrub state sends no $EVENT event from $SCRUB_STATE->e(I)" }
    val send = (body[sendIndex] as ReferenceInstruction).reference.toString()
    val receiver = (body[sendIndex] as com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction)
        .registerC
    val field = (sendIndex - 1 downTo 0).firstNotNullOfOrNull { index ->
        val instruction = body[index]
        if (instruction.opcode == Opcode.IGET_OBJECT &&
            (instruction as? TwoRegisterInstruction)?.registerA == receiver
        ) {
            (instruction as ReferenceInstruction).reference as? FieldReference
        } else {
            null
        }
    } ?: error("Nothing loads the scrub event sink into v$receiver in $SCRUB_STATE->e(I)")
    return Sink(
        field = "${field.definingClass}->${field.name}:${field.type}",
        send = send,
    )
}

private fun BytecodePatchContext.requireStockFinish() {
    val finish = scrubFinish()
    check(finish.implementation!!.registerCount == 7) {
        "Gboard scrub-delete finish register contract changed: " +
            "${finish.implementation!!.registerCount}"
    }
    val body = finish.instructions.toList()
    check(body.first().opcode == Opcode.IGET_BOOLEAN) {
        "Gboard scrub-delete finish no longer starts with its locked-flag read: " +
            "${body.first().opcode.name}"
    }
    check(body.any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        reference?.definingClass == SCRUB_STATE && reference.name == "e" &&
            reference.parameterTypes == listOf("I")
    }) {
        "Gboard scrub-delete finish no longer commits through $SCRUB_STATE->e(I)"
    }
    check(
        mutableClassDefBy(EVENT).methods.any { method ->
            method.name == "d" &&
                method.returnType == EVENT &&
                method.parameterTypes == listOf(KEY_DATA) &&
                method.implementation != null
        },
    ) { "Gboard event factory $EVENT_FROM_KEY_DATA not found" }
    check(
        mutableClassDefBy(KEY_DATA).methods.any { method ->
            method.name == "<init>" &&
                method.returnType == "V" &&
                method.parameterTypes == listOf("I", "Lagma;", "Ljava/lang/Object;", "I")
        },
    ) { "Gboard key-data constructor $KEY_DATA_CTOR not found" }
}

private fun BytecodePatchContext.applyRightwardUndo(sink: Sink) {
    val finish = scrubFinish()
    if (finish.instructions.any { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference?.toString() == EVENT_FROM_KEY_DATA
        }
    ) {
        return
    }
    finish.addInstructionsWithLabels(
        0,
        """
            if-lez v6, :$NOT_RIGHTWARD
            new-instance v0, $KEY_DATA
            const/4 v1, 0x0
            const/4 v2, 0x0
            const v3, $EVENT_PRIORITY
            const/16 v4, $UNDO_MULTI_DELETION
            invoke-direct {v0, v4, v1, v2, v3}, $KEY_DATA_CTOR
            invoke-static {v0}, $EVENT_FROM_KEY_DATA
            move-result-object v0
            iget-object v1, v5, ${sink.field}
            invoke-interface {v1, v0}, ${sink.send}
            const-string v0, ""
            return-object v0
            :$NOT_RIGHTWARD
            nop
        """.trimIndent(),
    )
}

