package app.zaxor.patches.maps.home

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import app.zaxor.patches.maps.ui.SHAPES
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.markPatched
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.shared.addInstructionsAtLabel

internal val hideExploreFeedPatch = bytecodePatch(
    description = "Hides the home tab's Explore feed sheet (\"Local vibe\"). Can be switched back on " +
        "on the Customization screen.",
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, activityContextHookPatch)

    execute {
        markPatched("hideExplorePatched")

        // While the switch is on, overwrite v9 with the HIDDEN enum constant at the
        // point every path that could have set it converges, so no matter which
        // path ran, the sheet starts hidden. That point is a branch target (a time
        // check jumps to it), so the check goes AT its label: an earlier version put
        // the override in front of the label, on the fall-through path only, and the
        // sheet stayed visible whenever the time check jumped past it.
        val resolver = when (packageMetadata.versionName) {
            "26.47.00.1022347503" -> ExploreSheetStateFingerprint2647
            "26.49.00.1032234246" -> ExploreSheetStateFingerprint2649
            else -> ExploreSheetStateFingerprint
        }
        resolver.method.apply {
            val mergePoint = resolver.instructionMatches.last().index
            val merged = implementation!!.instructions[mergePoint]
            if (merged.opcode != Opcode.NEW_INSTANCE) {
                throw PatchException("explore sheet merge point is not the sheet-state construction")
            }
            // The flag borrows the register the merge point itself overwrites (v1 in 26.44,
            // v0 in 26.47), and the sheet state is the destination of the state read right
            // before it (v9 in 26.44, v7 in 26.47), so neither is hardcoded.
            val scratch = (merged as OneRegisterInstruction).registerA
            val stateRead = implementation!!.instructions[mergePoint - 1] as? ReferenceInstruction
                ?: throw PatchException("explore sheet merge point lost its state read")
            val stateField = stateRead.reference as? FieldReference
                ?: throw PatchException("explore sheet merge point's state read is not a field")
            val stateReg = (stateRead as OneRegisterInstruction).registerA
            if (scratch == stateReg) throw PatchException("explore sheet merge point reuses the state register")

            // Issue #28 fix: resolve the actual HIDDEN enum constant from the sheet-state enum's
            // <clinit> (e.g., Lpjb;->a:Lpjb; in 26.49, Lpic;->a:Lpic; in 26.47, Lpfx;->a:Lpfx; in 26.44).
            // Do NOT reuse stateField (e.g., Lagwx;->a:Lpjb;), which holds EXPANDED (75f)
            // and would force the Explore sheet open instead of hiding it.
            val enumType = stateField.type
            val clinit = classDefByOrNull(enumType)?.methods?.firstOrNull { it.name == "<clinit>" }
                ?.implementation?.instructions?.toList()
                ?: throw PatchException("explore sheet state enum $enumType has no <clinit>")
            var hiddenField: FieldReference? = null
            for (i in clinit.indices) {
                val insn = clinit[i]
                if (insn.opcode == Opcode.CONST_STRING &&
                    ((insn as ReferenceInstruction).reference as? StringReference)?.string == "HIDDEN"
                ) {
                    hiddenField = (i + 1 until minOf(clinit.size, i + 10))
                        .asSequence()
                        .filter { clinit[it].opcode == Opcode.SPUT_OBJECT }
                        .mapNotNull { (clinit[it] as ReferenceInstruction).reference as? FieldReference }
                        .firstOrNull { it.definingClass == enumType && it.type == enumType }
                    if (hiddenField != null) break
                }
            }
            val hidden = hiddenField
                ?: throw PatchException("HIDDEN constant not found in explore sheet state enum $enumType")

            addInstructionsAtLabel(mergePoint, "sget-boolean v$scratch, $SHAPES->HIDE_EXPLORE:Z")
            addInstructionsWithLabels(
                mergePoint + 1,
                """
                    if-eqz v$scratch, :keep_state
                    sget-object v$stateReg, ${hidden.definingClass}->${hidden.name}:${hidden.type}
                """,
                ExternalLabel("keep_state", implementation!!.instructions[mergePoint + 1]),
            )
        }
    }
}
