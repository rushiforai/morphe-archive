package app.template.patches.brave.menu

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.template.patches.brave.userscripts.MenuActionFingerprint
import app.template.patches.brave.userscripts.MenuItemFactoryFingerprint
import app.template.patches.brave.userscripts.PageMenuBuilderFingerprint
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.util.ReferenceUtil

private fun Instruction.ref() = (this as? ReferenceInstruction)?.reference

/**
 * Adds a row to the page (three dots) menu, before Exit, shared by "Userscripts" and "Fullscreen mode".
 *
 * The row is a verbatim copy of the Exit row's instructions (same registers, field and method references) with
 * only the item id, title and icon replaced, so R8 renumbering and register allocation cannot make it invalid.
 * 2026-12-16 (#250): the Play (Mono) build of 1.101.63 loads the Context from a field and writes the enabled
 * flag inside every row, unlike the GitHub Universal build, so the row is not rebuilt from a fixed template.
 * The copy writes only registers the Exit row itself writes right after, and none the Exit row reads before
 * writing (checked), so the stock row still sees its own inputs. When another patch has changed the Exit row,
 * the last earlier row that still passes these checks is copied instead (the row then sits before that one);
 * a row added by an earlier call is never copied (its title lookup is a second range call), so two rows
 * compose.
 *
 * The patcher cannot resolve ids of resources a patch adds, so [menuId] is a fixed value outside the app's
 * 0x7f resource range (Brave only compares it and turns its entry name into a pref key, which falls back to
 * "shown" on NotFoundException) and the title comes from [titleIdMethod], a static `(Context)I` extension
 * method that looks the string up by name at runtime. The icon is 0 (none).
 */
internal fun BytecodePatchContext.addPageMenuRow(menuId: Int, titleIdMethod: String) {
    val factory = MenuItemFactoryFingerprint.method
    val menu = PageMenuBuilderFingerprint.method
    val menuInsns = menu.instructions.toList()

    val rowCalls = menuInsns.indices.filter {
        val ref = menuInsns[it].ref()
        menuInsns[it].opcode == Opcode.INVOKE_STATIC_RANGE && ref is MethodReference &&
            ref.definingClass == factory.definingClass && ref.name == factory.name
    }
    if (rowCalls.isEmpty()) throw PatchException("${menu.name}: no menu row is made with ${factory.name}")

    fun refString(insn: Instruction) = ReferenceUtil.getReferenceString(insn.ref()!!)
    fun fiveRegs(insn: FiveRegisterInstruction) =
        listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG).take(insn.registerCount)

    fun cloneRow(loadIndex: Int): Pair<Int, String> {
        val start = (0 until loadIndex).lastOrNull { menuInsns[it].opcode == Opcode.NEW_INSTANCE }
            ?: throw PatchException("${menu.name}: no row object is made before index $loadIndex")
        val end = (loadIndex until menuInsns.size).firstOrNull { menuInsns[it].opcode == Opcode.INVOKE_VIRTUAL }
            ?: throw PatchException("${menu.name}: the row at index $loadIndex is never added to the list")
        if (menuInsns.getOrNull(start - 1)?.opcode != Opcode.INVOKE_VIRTUAL) {
            throw PatchException("${menu.name}: the row before the cloned row is not added to the list")
        }
        val call = menuInsns[loadIndex] as RegisterRangeInstruction
        val first = call.startRegister
        if (call.registerCount != 6) throw PatchException("${menu.name}: the row factory at $loadIndex takes ${call.registerCount} registers")
        val idReg = first + 2
        val titleReg = first + 3
        val iconReg = first + 4

        // Registers the row reads before writing them (its inputs) and every register it writes.
        val written = mutableSetOf<Int>()
        val inputs = mutableSetOf<Int>()
        fun reads(vararg regs: Int) = regs.forEach { if (it !in written) inputs += it }
        val constWrites = mutableListOf<Int>()
        val lines = mutableListOf<String>()
        for (index in start..end) {
            val insn = menuInsns[index]
            val op = insn.opcode
            when (op) {
                Opcode.NEW_INSTANCE, Opcode.SGET_OBJECT -> {
                    val a = (insn as OneRegisterInstruction).registerA
                    written += a
                    lines += "${op.name} v$a, ${refString(insn)}"
                }
                Opcode.CONST, Opcode.CONST_16, Opcode.CONST_4, Opcode.CONST_HIGH16 -> {
                    val a = (insn as OneRegisterInstruction).registerA
                    written += a
                    if (index < loadIndex) constWrites += a
                    val value = (insn as NarrowLiteralInstruction).narrowLiteral
                    // Only the factory's arguments are swapped; constants after the call are copied as they are.
                    lines += when (if (index < loadIndex) a else -1) {
                        idReg -> "const v$a, 0x${menuId.toString(16)}"
                        titleReg -> continue // looked up right before the factory call
                        iconReg -> "${op.name} v$a, 0x0" // 0 skips the icon; every const width takes 0
                        else -> "${op.name} v$a, $value"
                    }
                }
                Opcode.IGET_OBJECT, Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16 -> {
                    val two = insn as TwoRegisterInstruction
                    reads(two.registerB)
                    written += two.registerA
                    lines += if (op == Opcode.IGET_OBJECT) {
                        "iget-object v${two.registerA}, v${two.registerB}, ${refString(insn)}"
                    } else {
                        "${op.name} v${two.registerA}, v${two.registerB}"
                    }
                }
                Opcode.INVOKE_STATIC_RANGE -> {
                    if (index != loadIndex) throw PatchException("${menu.name}: a second range call in the menu row at $loadIndex")
                    reads(*(first until first + 6).toList().toIntArray())
                    lines += "invoke-static/range {v$first .. v$first}, $titleIdMethod"
                    lines += "move-result v$titleReg"
                    lines += "invoke-static/range {v$first .. v${first + 5}}, ${refString(insn)}"
                }
                Opcode.MOVE_RESULT_OBJECT -> {
                    if (index != loadIndex + 1) throw PatchException("${menu.name}: the row factory result at $loadIndex is not taken right away")
                    val a = (insn as OneRegisterInstruction).registerA
                    written += a
                    lines += "move-result-object v$a"
                }
                Opcode.INVOKE_DIRECT, Opcode.INVOKE_VIRTUAL -> {
                    val regs = fiveRegs(insn as FiveRegisterInstruction)
                    reads(*regs.toIntArray())
                    lines += "${op.name} {${regs.joinToString(", ") { "v$it" }}}, ${refString(insn)}"
                }
                else -> throw PatchException("${menu.name}: unexpected ${insn.opcode} in the menu row at $loadIndex")
            }
        }
        // The factory's id, title and icon arguments are each set by a constant before the call.
        if (!constWrites.containsAll(listOf(idReg, titleReg, iconReg))) {
            throw PatchException("${menu.name}: the menu row at $loadIndex no longer has the expected shape")
        }
        // The title register is written by the lookup instead of the constant; the stock row writes it too.
        written += titleReg
        // The copy writes only what the stock row writes after it; none of those may be a stock-row input.
        val clobbered = inputs intersect written
        if (clobbered.isNotEmpty()) {
            throw PatchException("${menu.name}: the menu row at $loadIndex reads ${clobbered.sorted().map { "v$it" }} it also writes")
        }
        menu.requireNoBranchTargetAt(start, "menu row")
        return start to lines.joinToString("\n")
    }

    var exitRowFailure: PatchException? = null
    val (start, row) = rowCalls.asReversed().firstNotNullOfOrNull { loadIndex ->
        try {
            cloneRow(loadIndex)
        } catch (failure: PatchException) {
            if (exitRowFailure == null) exitRowFailure = failure
            null
        }
    } ?: throw exitRowFailure!!
    menu.addInstructionsChecked(start, row)
}

/**
 * Handles a row added with [addPageMenuRow]: BraveActivity.onMenuOrKeyboardAction(id, ...) runs [handler]
 * (smali that may use p0, the activity) and returns true when the id is [menuId]; any other id falls through
 * to the code that was there. v0 is a free local at the head (the first original instruction writes it), so
 * blocks of several rows stack at index 0.
 */
internal fun BytecodePatchContext.addPageMenuAction(menuId: Int, handler: String) {
    MenuActionFingerprint.method.addInstructionsWithLabelsChecked(
        0,
        """
            const v0, 0x${menuId.toString(16)}
            if-ne p1, v0, :skip
            $handler
            const/4 v0, 0x1
            return v0
            :skip
            nop
        """.trimIndent(),
    )
}
