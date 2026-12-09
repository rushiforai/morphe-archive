package app.zaxor.patches.maps.offline

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.zaxor.patches.maps.ui.SHAPES
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.markPatched
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS

private const val PICKER = "Lorg/ungoogled/ui/OfflinePicker;"
/** The picker's view model; c = the size cap, h = the selection in window coordinates, a = its Activity. */
private const val MODEL = "Lapbb;"
private const val MODEL_2644 = "Laphb;"
/** 26.47 shifted the picker model's fields: d is the size cap, h the selection state. */
private const val MODEL_2647 = "Laptd;"
/** 26.49 keeps the d cap and f(RectF) setter on apyo, with MutableState swapped to dtm.a(Object). */
private const val MODEL_2649 = "Lapyo;"
/** Compose MutableState.setValue. */
private const val STATE_SET = "Ldyl;->b(Ljava/lang/Object;)V"
private const val STATE_SET_2644 = "Ldzc;->b(Ljava/lang/Object;)V"
private const val STATE_SET_2647 = "Ldtg;->b(Ljava/lang/Object;)V"
private const val STATE_SET_2649 = "Ldtm;->a(Ljava/lang/Object;)V"

/**
 * The live offline area picker's layout callback (a Compose lambda; the old
 * view-based picker has the same clamp but is dead code on this build). It
 * takes the viewport minus an inset, shrinks it to a centred box whose
 * estimate fits under the size cap, then writes the box to a local state
 * (which draws the highlight) and, offset into window coordinates, to the
 * model's `h` (which the size estimate and the download use).
 */
internal object OfflinePickerLayoutFingerprint : Fingerprint(
    name = "a",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_WIDE, definingClass = MODEL, name = "c", type = "J"),
        methodCall(definingClass = "Ljava/lang/Math;", name = "sqrt"),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = MODEL, name = "h", type = "Ldyl;"),
    ),
)

/** 26.44 keeps the same picker model and Compose state under new names. */
internal object OfflinePickerLayoutFingerprint2644 : Fingerprint(
    name = "a",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_WIDE, definingClass = MODEL_2644, name = "c", type = "J"),
        methodCall(definingClass = "Ljava/lang/Math;", name = "sqrt"),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = MODEL_2644, name = "h", type = "Ldzc;"),
    ),
)

/** 26.47's offline picker model, with the cap at d and the Compose state at h. */
internal object OfflinePickerLayoutFingerprint2647 : Fingerprint(
    name = "a",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_WIDE, definingClass = MODEL_2647, name = "d", type = "J"),
        methodCall(definingClass = "Ljava/lang/Math;", name = "sqrt"),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            definingClass = MODEL_2647,
            name = "f",
            parameters = listOf("Landroid/graphics/RectF;"),
        ),
    ),
)

/** 26.49 merged this Compose lambda into a multi-case switch lambda; still reads apyo.d and calls apyo.f(RectF). */
internal object OfflinePickerLayoutFingerprint2649 : Fingerprint(
    name = "a",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_WIDE, definingClass = MODEL_2649, name = "d", type = "J"),
        methodCall(definingClass = "Ljava/lang/Math;", name = "sqrt"),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            definingClass = MODEL_2649,
            name = "f",
            parameters = listOf("Landroid/graphics/RectF;"),
        ),
    ),
)

private fun BuilderInstruction.field(): FieldReference? = (this as? ReferenceInstruction)?.reference as? FieldReference

private fun BuilderInstruction.isStateSet(stateSet: String): Boolean =
    opcode == Opcode.INVOKE_INTERFACE && ((this as ReferenceInstruction).reference as MethodReference).let {
        "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == stateSet
    }

@Suppress("unused")
val betterOfflineMapsPatch = bytecodePatch(
    name = "Better offline maps",
    description = "Reworks the offline area picker: zooming out really selects more instead of being " +
        "shrunk to Google's size cap, the box can be resized by dragging its edges and corners, a large " +
        "area is split into several downloads whose true total size is shown, and areas already " +
        "downloaded are drawn on the map. Can be turned off on the Customization screen.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, activityContextHookPatch)

    execute {
        markPatched("betterOfflinePatched")

        val is2644 = packageMetadata.versionName == "26.44.06.1006895251"
        val is2647 = packageMetadata.versionName == "26.47.00.1022347503"
        val is2649 = packageMetadata.versionName == "26.49.00.1032234246"
        val modelType = when {
            is2644 -> MODEL_2644
            is2647 -> MODEL_2647
            is2649 -> MODEL_2649
            else -> MODEL
        }
        val capField = if (is2647 || is2649) "d" else "c"
        val stateSet = when {
            is2644 -> STATE_SET_2644
            is2647 -> STATE_SET_2647
            is2649 -> STATE_SET_2649
            else -> STATE_SET
        }
        val pickerFingerprint = when {
            is2644 -> OfflinePickerLayoutFingerprint2644
            is2647 -> OfflinePickerLayoutFingerprint2647
            is2649 -> OfflinePickerLayoutFingerprint2649
            else -> OfflinePickerLayoutFingerprint
        }

        if (is2647 || is2649) {
            // 26.47+ writes the window selection through `model.f(RectF)` instead of a state field.
            // 26.49 also merges the lambda into a multi-case switch lambda, so scope searches and
            // liveness analysis to this switch case (capRead..caseEnd).
            pickerFingerprint.method.apply {
                val instructions = implementation!!.instructions
                fun reg(i: Int) = (instructions[i] as OneRegisterInstruction).registerA

                // Only the comparison after the cap read is the cap test; the lambda has an
                // earlier "area > 0" comparison with the same shape.
                val capRead = instructions.indices.filter { i ->
                    instructions[i].field()?.let { f -> f.definingClass == modelType && f.name == capField } == true
                }.singleOrNull() ?: throw PatchException("size cap is not read exactly once")
                val caseEnd = (capRead + 1 until instructions.size).firstOrNull { i ->
                    instructions[i].opcode == Opcode.RETURN_OBJECT
                } ?: (instructions.size - 1)
                val test = (capRead + 1 until caseEnd).firstOrNull { i ->
                    instructions[i].opcode == Opcode.CMPG_DOUBLE &&
                        instructions[i + 1].opcode == Opcode.IF_LEZ &&
                        (instructions[i] as ThreeRegisterInstruction).registerA == reg(i + 1)
                } ?: throw PatchException("area-vs-cap test not found")
                val cmpInsn = instructions[test] as ThreeRegisterInstruction
                val flag = cmpInsn.registerA
                val cmpAliasesFlag = flag == cmpInsn.registerB || flag == cmpInsn.registerB + 1 ||
                    flag == cmpInsn.registerC || flag == cmpInsn.registerC + 1
                val notTooBig = (instructions[test + 1] as BuilderOffsetInstruction).target.location.instruction
                    ?: throw PatchException("area-vs-cap branch has no target")
                val target = instructions.indexOfFirst { it === notTooBig }
                if (target < 0) throw PatchException("area-vs-cap branch target not found")
                val overwrites = listOf(target, target + 1).any { k ->
                    val insn = instructions.getOrNull(k) ?: return@any false
                    (insn.opcode == Opcode.MOVE_OBJECT || insn.opcode == Opcode.MOVE_OBJECT_FROM16) &&
                        (insn as TwoRegisterInstruction).registerA == flag && insn.registerB != flag
                }
                fun isRegDeadRange(regIdx: Int, start: Int, endInclusive: Int): Boolean {
                    for (k in start..endInclusive) {
                        val insn = instructions[k]
                        val op = insn.opcode
                        when (insn) {
                            is com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction -> {
                                val regs = listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG)
                                    .take(insn.registerCount)
                                if (regIdx in regs) return false
                            }
                            is com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction -> {
                                if (regIdx in insn.startRegister until insn.startRegister + insn.registerCount) return false
                            }
                            is ThreeRegisterInstruction -> {
                                val isArrayPut = op.name.startsWith("APUT")
                                if (isArrayPut) {
                                    if (regIdx == insn.registerA || regIdx == insn.registerB || regIdx == insn.registerC) return false
                                } else {
                                    if (regIdx == insn.registerB || regIdx == insn.registerC) return false
                                    if (regIdx == insn.registerA) return true
                                }
                            }
                            is TwoRegisterInstruction -> {
                                val readsBoth = op.name.startsWith("IPUT") || op.name.startsWith("IF_") || op.name.endsWith("_2ADDR")
                                val wideSrc = op.name.startsWith("LONG_TO_") || op.name.startsWith("DOUBLE_TO_") || op.name.startsWith("MOVE_WIDE")
                                val wideDst = op.name.endsWith("_TO_LONG") || op.name.endsWith("_TO_DOUBLE") || op.name.startsWith("MOVE_WIDE")
                                if (readsBoth) {
                                    if (regIdx == insn.registerA || regIdx == insn.registerB) return false
                                } else {
                                    if (regIdx == insn.registerB || (wideSrc && regIdx == insn.registerB + 1)) return false
                                    if (regIdx == insn.registerA || (wideDst && regIdx == insn.registerA + 1)) return true
                                }
                            }
                            is OneRegisterInstruction -> {
                                val writesA = op.name.startsWith("CONST") || op.name.startsWith("SGET") ||
                                    op == Opcode.NEW_INSTANCE || op.name.startsWith("MOVE_RESULT") || op == Opcode.MOVE_EXCEPTION
                                if (writesA) {
                                    if (regIdx == insn.registerA) return true
                                } else {
                                    if (regIdx == insn.registerA) return false
                                }
                            }
                        }
                        if (insn is BuilderOffsetInstruction) return false
                    }
                    return true
                }
                if (!overwrites && !isRegDeadRange(flag, target, caseEnd)) {
                    throw PatchException("the not-too-big path reads the test register v$flag before overwriting it")
                }
                // On 26.49, D8 encodes `cmpg-double v3, v3, v11`, where `flag` (v3) aliases the low half
                // of the live Double operand before `cmpg-double`. Writing `sget-boolean v3` BEFORE `test`
                // causes an ART VerifyError ("v3 has type Boolean but expected Double (Low Half)").
                // Inserting the gate AFTER `if-lez` (at `test + 2`) avoids clobbering the live Double while
                // still skipping the shrink block whenever BETTER_OFFLINE is true.
                val gateInsertAt = if (cmpAliasesFlag) {
                    if (test + 2 >= target) {
                        throw PatchException("area-vs-cap shrink block is empty after cmpg-double")
                    }
                    if (instructions[test + 2].location.labels.isNotEmpty()) {
                        throw PatchException("area-vs-cap shrink entry is a branch target")
                    }
                    if (!isRegDeadRange(flag, test + 2, target - 1)) {
                        throw PatchException("area-vs-cap shrink path reads v$flag before overwriting it")
                    }
                    test + 2
                } else {
                    test
                }

                val localWrites = ((test + 1) until caseEnd).filter { i ->
                    i > 0 && instructions[i].isStateSet(stateSet) && instructions[i - 1].opcode == Opcode.IGET_OBJECT &&
                        instructions[i - 1].field()?.let { f -> f.definingClass == definingClass && f.name == "c" } == true
                }
                val localWrite = localWrites.singleOrNull()
                    ?: throw PatchException("local selection write found ${localWrites.size} times")
                val local = instructions[localWrite] as Instruction35c

                val windowWrites = ((capRead + 1) until caseEnd).filter { i ->
                    val ref = (instructions[i] as? ReferenceInstruction)?.reference as? MethodReference
                    ref != null && ref.definingClass == modelType && ref.name == "f" &&
                        ref.parameterTypes.map(CharSequence::toString) == listOf("Landroid/graphics/RectF;")
                }
                val windowWrite = windowWrites.singleOrNull()
                    ?: throw PatchException("window selection write found ${windowWrites.size} times")
                val window = instructions[windowWrite] as Instruction35c
                val model = window.registerC
                val rect = window.registerD
                val state = local.registerC
                val localRect = local.registerD
                if (state != (instructions[localWrite - 1] as OneRegisterInstruction).registerA) {
                    throw PatchException("local selection write uses another state")
                }
                if (!(test < localWrite && localWrite < windowWrite)) throw PatchException("picker callback changed order")
                if (listOf(state, localRect, model, rect).any { it > 15 }) {
                    throw PatchException("picker registers out of range for invoke-static")
                }
                val paramRegs = 1 + parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
                val localCount = (implementation!!.registerCount - paramRegs).coerceAtLeast(0)
                if (windowWrite + 1 < instructions.size && instructions[windowWrite + 1].location.labels.isNotEmpty()) {
                    throw PatchException("window selection write follower is a branch target")
                }
                val liveAfterWindow = mutableSetOf<Int>()
                for (tail in instructions.subList(windowWrite + 1, caseEnd + 1)) {
                    when (tail) {
                        is com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction -> {
                            listOf(tail.registerC, tail.registerD, tail.registerE, tail.registerF, tail.registerG)
                                .take(tail.registerCount)
                                .forEach(liveAfterWindow::add)
                        }
                        is com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction -> {
                            for (r in tail.startRegister until tail.startRegister + tail.registerCount) {
                                liveAfterWindow.add(r)
                            }
                        }
                        is ThreeRegisterInstruction -> {
                            liveAfterWindow.add(tail.registerA)
                            liveAfterWindow.add(tail.registerB)
                            liveAfterWindow.add(tail.registerC)
                        }
                        is TwoRegisterInstruction -> {
                            liveAfterWindow.add(tail.registerA)
                            liveAfterWindow.add(tail.registerB)
                        }
                        is OneRegisterInstruction -> liveAfterWindow.add(tail.registerA)
                    }
                }
                val used = setOf(flag, model, rect, state, localRect) + liveAfterWindow
                val scratch = (0 until minOf(16, localCount)).firstOrNull { it !in used }
                    ?: throw PatchException("no dead scratch register in 0..${minOf(15, localCount - 1)}")

                // Bottom-up so earlier indices stay valid.
                // On 26.47, window selection is written via model.f(RectF) rather than a Compose state field,
                // so pass `model` as windowState; OfflinePicker.pickerSet dispatches to model.f(RectF).
                addInstructions(
                    windowWrite + 1,
                    """
                        iget-object v$scratch, v$model, $modelType->a:Landroid/app/Activity;
                        invoke-static { v$scratch, v$model, v$rect, v$model }, $PICKER->pickerOverlay(Landroid/app/Activity;Ljava/lang/Object;Landroid/graphics/RectF;Ljava/lang/Object;)V
                    """,
                )
                addInstructions(
                    localWrite,
                    """
                        invoke-static { v$state, v$localRect }, $PICKER->pickerRect(Ljava/lang/Object;Landroid/graphics/RectF;)Landroid/graphics/RectF;
                        move-result-object v$localRect
                    """,
                )
                addInstructionsWithLabels(
                    gateInsertAt,
                    """
                        sget-boolean v$flag, $SHAPES->BETTER_OFFLINE:Z
                        if-nez v$flag, :not_too_big
                    """,
                    ExternalLabel("not_too_big", notTooBig),
                )
            }
            return@execute
        }
        pickerFingerprint.method.apply {
            val instructions = implementation!!.instructions
            fun reg(i: Int) = (instructions[i] as OneRegisterInstruction).registerA

            val capReads = instructions.indices.filter {
                instructions[it].field()?.let { f -> f.definingClass == modelType && f.name == capField } == true
            }
            val capRead = capReads.singleOrNull() ?: throw PatchException("size cap is read ${capReads.size} times")

            // 1. The area-vs-cap test: the first `cmpg-double` after the cap read that feeds
            //    an `if-lez`, with the shrink (Math.sqrt) right behind it.
            val test = (capRead + 1 until instructions.size - 1).firstOrNull {
                instructions[it].opcode == Opcode.CMPG_DOUBLE && instructions[it + 1].opcode == Opcode.IF_LEZ &&
                    (instructions[it] as ThreeRegisterInstruction).registerA == reg(it + 1)
            } ?: throw PatchException("area-vs-cap test not found")
            val shrinks = (test + 2 until minOf(test + 20, instructions.size)).any {
                ((instructions[it] as? ReferenceInstruction)?.reference as? MethodReference)?.name == "sqrt"
            }
            if (!shrinks) throw PatchException("the shrink no longer follows the area-vs-cap test")
            if (instructions[test].location.labels.isNotEmpty()) throw PatchException("area-vs-cap test is a branch target")
            val flag = (instructions[test] as ThreeRegisterInstruction).registerA
            val notTooBig = (instructions[test + 1] as BuilderOffsetInstruction).target.location.instruction
                ?: throw PatchException("area-vs-cap branch has no target")
            // The gate leaves our flag in the test's own result register, which is only
            // safe because the "not too big" path overwrites that register before any read.
            if (notTooBig.opcode !in listOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16) ||
                (notTooBig as TwoRegisterInstruction).registerA != flag || notTooBig.registerB == flag
            ) throw PatchException("the not-too-big path no longer starts by overwriting v$flag")

            // 2. The local state write: `iget-object vS, this.c` then `state.setValue(vR)`.
            val localWrites = instructions.indices.filter {
                it > 0 && instructions[it].isStateSet(stateSet) && instructions[it - 1].opcode == Opcode.IGET_OBJECT &&
                    instructions[it - 1].field()?.let { f -> f.definingClass == definingClass && f.name == "c" } == true
            }
            val localWrite = localWrites.singleOrNull() ?: throw PatchException("local selection write found ${localWrites.size} times")
            val local = instructions[localWrite] as Instruction35c
            if (local.registerC != reg(localWrite - 1)) throw PatchException("local selection write uses another state")
            if (instructions[localWrite].location.labels.isNotEmpty()) throw PatchException("local selection write is a branch target")

            // 3. The window state write: `iget-object vW, vM, model.h` then `state.setValue(vWR)`,
            //    after which the lambda returns Unit.
            val windowWrites = instructions.indices.filter {
                it > 0 && instructions[it].isStateSet(stateSet) && instructions[it - 1].opcode == Opcode.IGET_OBJECT &&
                    instructions[it - 1].field()?.let { f -> f.definingClass == modelType && f.name == "h" } == true
            }
            val windowWrite = windowWrites.singleOrNull() ?: throw PatchException("window selection write found ${windowWrites.size} times")
            val window = instructions[windowWrite] as Instruction35c
            val model = (instructions[windowWrite - 1] as TwoRegisterInstruction).registerB
            if (window.registerC != reg(windowWrite - 1)) throw PatchException("window selection write uses another state")
            if (instructions[windowWrite + 1].opcode != Opcode.SGET_OBJECT ||
                instructions[windowWrite + 2].opcode != Opcode.RETURN_OBJECT ||
                reg(windowWrite + 1) != reg(windowWrite + 2)
            ) throw PatchException("the window selection write no longer ends the method")
            if (!(test < localWrite && localWrite < windowWrite)) throw PatchException("picker callback changed order")

            val used = setOf(window.registerC, window.registerD, model)
            val scratch = (0..15).first { it !in used }
            if (listOf(local.registerC, local.registerD, window.registerC, window.registerD, model).any { it > 15 }) {
                throw PatchException("picker registers out of range for invoke-static")
            }

            // Bottom-up, so the earlier indices stay valid.
            addInstructions(
                windowWrite + 1,
                """
                    iget-object v$scratch, v$model, $modelType->a:Landroid/app/Activity;
                    invoke-static { v$scratch, v${window.registerC}, v${window.registerD}, v$model }, $PICKER->pickerOverlay(Landroid/app/Activity;Ljava/lang/Object;Landroid/graphics/RectF;Ljava/lang/Object;)V
                """,
            )
            addInstructions(
                localWrite,
                """
                    invoke-static { v${local.registerC}, v${local.registerD} }, $PICKER->pickerRect(Ljava/lang/Object;Landroid/graphics/RectF;)Landroid/graphics/RectF;
                    move-result-object v${local.registerD}
                """,
            )
            addInstructionsWithLabels(
                test,
                """
                    sget-boolean v$flag, $SHAPES->BETTER_OFFLINE:Z
                    if-nez v$flag, :not_too_big
                """,
                ExternalLabel("not_too_big", notTooBig),
            )
        }
    }
}
