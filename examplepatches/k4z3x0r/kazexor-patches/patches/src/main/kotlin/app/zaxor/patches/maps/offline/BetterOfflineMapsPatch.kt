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
/** Compose MutableState.setValue. */
private const val STATE_SET = "Ldyl;->b(Ljava/lang/Object;)V"
private const val STATE_SET_2644 = "Ldzc;->b(Ljava/lang/Object;)V"
private const val STATE_SET_2647 = "Ldtg;->b(Ljava/lang/Object;)V"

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
        val modelType = if (is2644) MODEL_2644 else if (is2647) MODEL_2647 else MODEL
        val capField = if (is2647) "d" else "c"
        val stateSet = if (is2644) STATE_SET_2644 else if (is2647) STATE_SET_2647 else STATE_SET
        val pickerFingerprint = if (is2644) OfflinePickerLayoutFingerprint2644 else if (is2647) OfflinePickerLayoutFingerprint2647 else OfflinePickerLayoutFingerprint

        if (is2647) {
            // 26.47 keeps the same three beats but writes the window selection through
            // `aptd.f(RectF)` instead of a state field, and the "not too big" path
            // overwrites the test register on its second move rather than its first.
            pickerFingerprint.method.apply {
                val instructions = implementation!!.instructions
                fun reg(i: Int) = (instructions[i] as OneRegisterInstruction).registerA

                // Only the comparison after the cap read is the cap test; the lambda has an
                // earlier "area > 0" comparison with the same shape.
                val capRead = instructions.indices.filter { i ->
                    instructions[i].field()?.let { f -> f.definingClass == modelType && f.name == capField } == true
                }.singleOrNull() ?: throw PatchException("size cap is not read exactly once")
                val test = (capRead + 1 until instructions.size - 1).firstOrNull { i ->
                    instructions[i].opcode == Opcode.CMPG_DOUBLE &&
                        instructions[i + 1].opcode == Opcode.IF_LEZ &&
                        (instructions[i] as ThreeRegisterInstruction).registerA == reg(i + 1)
                } ?: throw PatchException("area-vs-cap test not found")
                val flag = (instructions[test] as ThreeRegisterInstruction).registerA
                val notTooBig = (instructions[test + 1] as BuilderOffsetInstruction).target.location.instruction
                    ?: throw PatchException("area-vs-cap branch has no target")
                val target = instructions.indexOfFirst { it === notTooBig }
                if (target < 0) throw PatchException("area-vs-cap branch target not found")
                val overwrites = listOf(target, target + 1).any { k ->
                    val insn = instructions.getOrNull(k) ?: return@any false
                    (insn.opcode == Opcode.MOVE_OBJECT || insn.opcode == Opcode.MOVE_OBJECT_FROM16) &&
                        (insn as TwoRegisterInstruction).registerA == flag && insn.registerB != flag
                }
                if (!overwrites) throw PatchException("the not-too-big path no longer overwrites the test register")

                val localWrites = instructions.indices.filter { i ->
                    i > 0 && instructions[i].isStateSet(stateSet) && instructions[i - 1].opcode == Opcode.IGET_OBJECT &&
                        instructions[i - 1].field()?.let { f -> f.definingClass == definingClass && f.name == "c" } == true
                }
                val localWrite = localWrites.singleOrNull()
                    ?: throw PatchException("local selection write found ${localWrites.size} times")
                val local = instructions[localWrite] as Instruction35c

                val windowWrites = instructions.indices.filter { i ->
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
                if (state != (instructions[localWrite - 1] as OneRegisterInstruction).registerA) {
                    throw PatchException("local selection write uses another state")
                }
                if (!(test < localWrite && localWrite < windowWrite)) throw PatchException("picker callback changed order")
                val used = setOf(flag, model, rect, state)
                val first = (0..15).firstOrNull { it !in used } ?: throw PatchException("no scratch register")
                val second = (0..15).firstOrNull { it !in used && it != first } ?: throw PatchException("no second scratch register")

                addInstructions(
                    windowWrite + 1,
                    """
                        move-object/from16 v$first, p0
                        iget-object v$first, v$first, $definingClass->c:Ljava/lang/Object;
                        iget-object v$second, v$model, $modelType->a:Landroid/app/Activity;
                        invoke-static { v$second, v$first, v$rect, v$model }, $PICKER->pickerOverlay(Landroid/app/Activity;Ljava/lang/Object;Landroid/graphics/RectF;Ljava/lang/Object;)V
                    """,
                )
                addInstructions(
                    localWrite,
                    """
                        invoke-static { v$state, v$rect }, $PICKER->pickerRect(Ljava/lang/Object;Landroid/graphics/RectF;)Landroid/graphics/RectF;
                        move-result-object v$rect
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
