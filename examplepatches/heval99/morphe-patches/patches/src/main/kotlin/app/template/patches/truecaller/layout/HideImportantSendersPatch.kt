package app.template.patches.truecaller.layout

import app.morphe.patcher.patch.PatchException
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.truecaller.controls.TruecallerControlsCategory
import app.template.patches.truecaller.controls.truecallerControls
import app.template.patches.truecaller.shared.toStringFields
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val FEATURE = "truecaller.hide_important_senders"

// A Heval Controls feature: the list builder skips the grid only while it is on. The builder runs
// whenever the Messages tab's list updates, so no restart is needed.
@Suppress("unused")
val hideImportantSendersPatch = truecallerControls.featurePatch(
    HevalFeature(
        id = FEATURE,
        name = "Hide important senders",
        description = "Hides the Important senders section in the Messages tab.",
        category = TruecallerControlsCategory.MESSAGES,
        default = false,
    ),
    default = true,
) {
    // 1. The screen state's importantSenders field, mapped through its toString.
    val state = BusinessHomeScreenStateToStringFingerprint
    val importantSenders = toStringFields(state.method, state.classDef.type)
        .singleOrNull { it.first == "importantSenders" }?.second
        ?: throw PatchException("${state.classDef.type}.toString does not print importantSenders")

    // 2. The Messages tab's list builder adds the Important senders grid as the LazyColumn item
    // "important-senders-header" behind if-lt importantSenders.size(), 6. While the feature is on,
    // the builder jumps past the item. The Categories row, the section titles and Recents are
    // untouched.
    ImportantSendersListFingerprint.method.skipLazyListItem("important-senders-header", FEATURE) { instructions, nearest ->
        // Checks that the call before the move-result at [result] is List.[methodName]() on a register
        // loaded from the importantSenders field.
        fun checkListCall(result: Int, methodName: String) {
            val call = instructions.getOrNull(result - 1)
            val method = (call as? ReferenceInstruction)?.reference as? MethodReference
            if (instructions.getOrNull(result)?.opcode != Opcode.MOVE_RESULT ||
                method?.definingClass != "Ljava/util/List;" || method.name != methodName
            ) {
                throw PatchException("The important senders guard does not test a List.$methodName() result")
            }
            // 26.49.9 keeps the list in a register above v15, so the call is invoke-interface/range
            // with that single register.
            val listRegister = when {
                call is FiveRegisterInstruction && call.registerCount == 1 -> call.registerC
                call is RegisterRangeInstruction && call.registerCount == 1 -> call.startRegister
                else -> null
            } ?: throw PatchException("The important senders list is read by ${call?.opcode}, expected invoke-interface on the list alone")
            // The list register may be a move-object copy of the actual field read (26.47.6
            // loads importantSenders into v12 and copies it into the list register). Follow
            // move-object chains back to the iget that reads importantSenders.
            fun hasImportantSendersRead(register: Int, before: Int): Boolean =
                (before - 1 downTo 0).any { index ->
                    val read = instructions[index]
                    val field = (read as? ReferenceInstruction)?.reference as? FieldReference
                    read.opcode == Opcode.IGET_OBJECT && field == importantSenders &&
                        (read as OneRegisterInstruction).registerA == register
                }

            // The list register may be a move-object copy of importantSenders (26.47.6 loads
            // v12 then moves it to v7). Follow up to eight move-object hops and require that an
            // iget of the state's importantSenders field reaches the list register.
            var readRegister = listRegister
            var before = result - 1
            var matched = false
            var hops = 0
            while (!matched && hops < 8) {
                hops++
                if (hasImportantSendersRead(readRegister, before)) {
                    matched = true
                    break
                }
                val writerIndex = instructions.lastWriter(before, readRegister)
                val writer = instructions.getOrNull(writerIndex)
                if (writer?.opcode !in setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)) {
                    break
                }
                readRegister = (writer as TwoRegisterInstruction).registerB
                before = writerIndex
            }
            if (!matched) {
                throw PatchException(
                    "The important senders guard does not read $importantSenders " +
                        "(list=v$listRegister result=$result readRegister=v$readRegister hops=$hops)",
                )
            }
        }

        // 26.46.7 added an if-nez on List.isEmpty() of the same list between the size guard and the
        // item, jumping to the same skip target. The size guard is the if-lt before it.
        var guard = nearest
        if (instructions[nearest].opcode == Opcode.IF_NEZ) {
            val target = (instructions[nearest] as BuilderOffsetInstruction).target.location.index
            checkListCall(instructions.lastWriter(nearest, (instructions[nearest] as OneRegisterInstruction).registerA), "isEmpty")
            guard = (nearest - 1 downTo 0).firstOrNull { index ->
                instructions[index].opcode.name.startsWith("if-") &&
                    (instructions[index] as BuilderOffsetInstruction).target.location.index == target
            } ?: throw PatchException("The important senders isEmpty test has no size guard before it")
        }
        val branch = instructions[guard]
        if (branch.opcode != Opcode.IF_LT) {
            throw PatchException("The important senders item is guarded by ${branch.opcode}, expected if-lt on the senders count")
        }
        checkListCall(instructions.lastWriter(guard, (branch as TwoRegisterInstruction).registerA), "size")
    }
}
