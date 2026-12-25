package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * #405: some accounts get Messenger's Status screen where the note screen used to open, and it keeps a 60 of its own,
 * so Write longer notes never reached it. Two numbers make that limit. The screen's view model hands 60 to the screen
 * state it builds, which drives the counter and the check that takes typed text, and the text box builds its text
 * filter from a 60 of its own (591 loads it in the lambdas that make the box and reads it once, right before the
 * filter). Both go through NoteLimit.status, so the counter, the check and the typing move together.
 *
 * The view model keeps its real name. The text box is found by the name its modifier carries, and in it the one int
 * field read that goes straight into a constructor as its last argument.
 */
internal const val LONGER_STATUS = "longer_status"
internal const val LONGER_STATUS_CALL = "Lapp/hushmessenger/extension/NoteLimit;->status(I)I"

internal const val STATUS_VIEW_MODEL = "Lcom/facebook/presence/status/creation/composer/viewmodel/StatusComposerViewModel;"
internal const val STATUS_TEXT_BOX = "StatusBubbleActivityTextInput"
private const val STATUS_STOCK_LIMIT = 60

/** The site's number is in [register] right after the instruction at [at], where the call goes. */
internal class StatusLimitSite(val at: Int, val register: Int)

private fun Instruction.statusReference() = (this as? ReferenceInstruction)?.reference

private fun Instruction.statusArguments(): List<Int> = when (this) {
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    else -> emptyList()
}

private fun Instruction.statusWrites(register: Int): Boolean {
    if (!opcode.setsRegister() || this !is OneRegisterInstruction) return false
    return registerA == register || (opcode.setsWideRegister() && registerA + 1 == register)
}

private val STATUS_OBJECT_MOVES = setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)

/** A constructor call on an object held in [created] that hands it [register]. */
private fun Instruction.buildsWith(created: Set<Int>, register: Int): Boolean {
    if (opcode != Opcode.INVOKE_DIRECT && opcode != Opcode.INVOKE_DIRECT_RANGE) return false
    if ((statusReference() as? MethodReference)?.name != "<init>") return false
    val arguments = statusArguments()
    return arguments.firstOrNull() in created && register in arguments.drop(1)
}

/**
 * The view model's 60 at [loadAt], when it goes straight into the screen state it builds. The new object can be copied
 * first (591's second builder moves it to v18 to start the constructor's register range there), so every copy counts.
 */
private fun stateLimitAt(code: List<Instruction>, loadAt: Int, targets: Set<Int>): StatusLimitSite? {
    val load = code[loadAt]
    if (load.opcode != Opcode.CONST_16 || (load as NarrowLiteralInstruction).narrowLiteral != STATUS_STOCK_LIMIT) return null
    val limit = (load as OneRegisterInstruction).registerA
    val created = mutableSetOf<Int>()
    for (at in loadAt + 1 until code.size) {
        val instruction = code[at]
        if (at in targets || instruction is OffsetInstruction) return null
        if (instruction.buildsWith(created, limit)) return StatusLimitSite(loadAt, limit)
        if (instruction.statusWrites(limit)) return null
        when {
            instruction.opcode == Opcode.NEW_INSTANCE -> {
                created.clear()
                created += (instruction as OneRegisterInstruction).registerA
            }
            instruction.opcode in STATUS_OBJECT_MOVES && (instruction as TwoRegisterInstruction).registerB in created ->
                created += instruction.registerA
            else -> created.removeAll { instruction.statusWrites(it) }
        }
    }
    return null
}

/** The text box's limit read at [readAt], when the next two instructions build the text filter with it. */
private fun boxLimitAt(code: List<Instruction>, readAt: Int, targets: Set<Int>): StatusLimitSite? {
    val read = code[readAt]
    if (read.opcode != Opcode.IGET || (read.statusReference() as? FieldReference)?.type != "I") return null
    val limit = (read as OneRegisterInstruction).registerA
    val createAt = readAt + 1
    if (createAt >= code.size || createAt in targets || code[createAt].opcode != Opcode.NEW_INSTANCE) return null
    val created = (code[createAt] as OneRegisterInstruction).registerA
    // The 478-mapped builds copy an object argument between the new-instance and its constructor call (NDh.A08).
    var buildAt = createAt + 1
    while (buildAt < code.size && code[buildAt].opcode in STATUS_OBJECT_MOVES) {
        val into = (code[buildAt] as OneRegisterInstruction).registerA
        if (buildAt in targets || into == limit || into == created) return null
        buildAt++
    }
    if (buildAt >= code.size || buildAt in targets) return null
    val build = code[buildAt]
    if (!build.buildsWith(setOf(created), limit) || build.statusArguments().last() != limit) return null
    if ((build.statusReference() as MethodReference).parameterTypes.lastOrNull()?.toString() != "I") return null
    return StatusLimitSite(readAt, limit)
}

private fun Method.statusSites(code: List<Instruction>): List<StatusLimitSite> {
    val targets = jumpTargets()
    return if (definingClass == STATUS_VIEW_MODEL) code.indices.mapNotNull { stateLimitAt(code, it, targets) }
    else code.indices.mapNotNull { boxLimitAt(code, it, targets) }
}

/** The one place this method hands Messenger's 60 to the Status screen, or null when it has none or several. */
internal fun Method.statusLimitSite(): StatusLimitSite? {
    val code = implementation?.instructions?.toList() ?: return null
    return statusSites(code).singleOrNull()
}

internal val statusLimitMethods = MethodCheck {
    val box = StringMatch(STATUS_TEXT_BOX)
    val test: MethodTest = { cls, method ->
        (cls.type == STATUS_VIEW_MODEL || box.inCode(method)) && method.statusLimitSite() != null
    }
    test
}

/**
 * The view model's methods that build the screen state and the one text box method, taken only together: with one half
 * missing the counter and the typing would disagree, so neither is hooked.
 */
internal fun findLongerStatus(classes: Iterable<ClassDef>): List<Method> {
    val found = statusLimitMethods.methods(classes)
    val (states, boxes) = found.partition { it.definingClass == STATUS_VIEW_MODEL }
    return if (states.isNotEmpty() && boxes.size == 1) found else emptyList()
}

private fun statusScreenChanged(method: Method): Nothing =
    throw PatchException("Messenger controls: the Status screen's ${method.hookId()} no longer matches the tested build")

internal fun Method.validateLongerStatus() {
    statusLimitSite() ?: statusScreenChanged(this)
}

/** The number's register can be past v15 (the view model's is v29 on 591), so the call takes the range form. */
internal fun MutableMethod.injectLongerStatus() {
    val site = statusLimitSite() ?: statusScreenChanged(this)
    addInstructions(
        site.at + 1,
        """
            invoke-static/range {v${site.register} .. v${site.register}}, $LONGER_STATUS_CALL
            move-result v${site.register}
        """,
    )
}
