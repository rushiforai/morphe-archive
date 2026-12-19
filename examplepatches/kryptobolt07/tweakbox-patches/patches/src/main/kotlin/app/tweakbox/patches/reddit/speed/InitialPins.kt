package app.tweakbox.patches.reddit.speed

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.registersUsed
import app.tweakbox.patches.reddit.signedout.replaceSignedOutBridge
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val PINS = "Lapp/tweakbox/extension/reddit/ChatPins;"

internal fun wireInitialPins() {
    val legacy = packageMetadata.versionName == "2026.49.0"
    val initial = if (legacy) InitialPinsLegacyFingerprint.match() else InitialPinsFingerprint.match()
    val steps = initial.instructionMatches
    val update = steps[4]
    // The new loader constructs the queued update inline. Read its operands before
    // construction and leave Reddit's original job and continuation untouched.
    val args = update.instruction.registersUsed.toList()
    val loader = args[if (legacy) 0 else 2]
    val ids = args[1]
    val state = (steps[3].instruction as TwoRegisterInstruction).registerB
    val rows = initial.method.findFreeRegister(update.index)
    check(rows != state && listOf(rows, state, loader, ids).all { it in 0..15 }) {
        "Cannot safely prime the pinned room list in ${initial.method}"
    }
    initial.method.addInstructions(update.index, """
        iget-object v$rows, v$state, ${steps[0].fieldReference}
        invoke-static {v$loader, v$ids, v$rows, v$state}, $PINS->prime(Ljava/lang/Object;$LIST${LIST}Ljava/lang/Object;)V
    """)

    val lookup = PinLookupFingerprint.match().instructionMatches
    val toSet = (lookup[0].instruction as ReferenceInstruction).reference
    val id = lookup[2].fieldReference
    val database = lookup[3].fieldReference
    val dao = (lookup[4].instruction as ReferenceInstruction).reference
    val query = (lookup[5].instruction as ReferenceInstruction).reference
    replaceSignedOutBridge(PINS, "id", 0) {
        """
            check-cast p0, ${id.definingClass}
            iget-object p0, p0, $id
            return-object p0
        """
    }
    replaceSignedOutBridge(PINS, "summaries", 0) {
        """
            check-cast p0, ${database.definingClass}
            iget-object p0, p0, $database
            invoke-virtual {p0}, $dao
            move-result-object p0
            invoke-virtual {p0, p1}, $query
            move-result-object p0
            return-object p0
        """
    }
    // Both reducer bodies are synchronous and operate on the loader's existing mutable list.
    for (type in listOf(REDUCE_PINS, REDUCE_ROOMS)) {
        val constructor = Fingerprint(definingClass = type, name = "<init>").match()
        constructor.classDef.setAccessFlags(constructor.classDef.accessFlags or AccessFlags.PUBLIC.value)
        val continuation = constructor.method.parameterTypes.last()
        val invoke = Fingerprint(definingClass = type, name = "invoke", parameters = listOf(LIST, continuation.toString())).match().method
        val pins = type == REDUCE_PINS
        val convert = if (pins) "invoke-static {p1}, $toSet\nmove-result-object p1" else ""
        val arguments = if (pins) "p0, p1" else "p1, p0"
        replaceSignedOutBridge(PINS, if (pins) "applyPins" else "merge", 1) {
            """
                check-cast p0, ${database.definingClass}
                check-cast p3, $continuation
                $convert
                new-instance v0, $type
                invoke-direct {v0, $arguments, p3}, ${constructor.method}
                invoke-virtual {v0, p2, p3}, $invoke
                return-void
            """
        }
    }
}
