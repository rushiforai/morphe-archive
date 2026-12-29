package app.template.patches.pdb.limits

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.pdb.PdbAnchors
import app.template.patches.pdb.PdbVisitorLimitFingerprint
import app.template.patches.shared.Constants.PDB_COMPATIBILITY
import app.template.patches.shared.enablePhaseAiStatus
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.Label
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22t

/**
 * Pdb's visitor screen keeps `visitsViewCount` and `visitsCardClickCount` in
 * MMKV over a rolling one-hour window and shows its "slow down" sheet when
 * either reaches 3. The state lambda is found structurally by the two MMKV
 * keys it owns (`visitPopupDate`, `visitPopupCount`); its comparison is the
 * only `const/4 3; if-ge; if-lt` triple in that method.
 *
 * We replace the two comparisons with a call to `PdbLimits.visitorLimitReached`,
 * which reads the runtime `NO_VISITOR_LIMIT` flag set by `PdbStartup` from
 * Morphe settings. The patch ships inert until the switch is turned on; the
 * switch defaults off. This is client-side only: server-side Soul filters and
 * paid budgets are not touched.
 */
@Suppress("unused")
val pdbVisitorLimitPatch = bytecodePatch(
    name = "No profile-visitor limit",
    description = "Lifts Pdb's client-side cap of 3 profile-visitor views/card clicks per hour " +
        "('slow down' sheet). Switchable in Morphe settings (default off); client-side only — " +
        "server-side premium Soul filters and paid budgets stay server-enforced.",
    default = true,
) {
    category("Quality of life")
    compatibleWith(PDB_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        enablePhaseAiStatus("${PdbAnchors.EXTENSION_PREFIX}PdbSettingsStatus;", "visitorLimit")
        val limitMethod = PdbVisitorLimitFingerprint.method
            ?: throw PatchException("Pdb visitor-limit lambda not found (visitPopupDate/Count) — re-audit")
        val impl = limitMethod.implementation
            ?: throw PatchException("Pdb visitor-limit lambda has no body")

        val instructions = impl.instructions.toList()
        var limitIndex = -1
        for (i in 0..instructions.size - 3) {
            val constant = instructions[i]
            val viewCheck = instructions[i + 1]
            val clickCheck = instructions[i + 2]
            if (constant.opcode == Opcode.CONST_4 &&
                (constant as? BuilderInstruction11n)?.narrowLiteral == 3 &&
                viewCheck.opcode == Opcode.IF_GE &&
                clickCheck.opcode == Opcode.IF_LT
            ) {
                limitIndex = i
                break
            }
        }
        if (limitIndex < 0) {
            throw PatchException("Pdb visitor-limit comparison (const/4 3 + if-ge + if-lt) not found — re-audit")
        }

        val viewCheck = instructions[limitIndex + 1] as BuilderInstruction22t
        val clickCheck = instructions[limitIndex + 2] as BuilderInstruction22t
        val viewCount = viewCheck.registerA
        val clickCount = clickCheck.registerA
        val scratch = viewCheck.registerB
        val noLimitInstruction = (clickCheck.target as? Label)?.location?.instruction
            ?: throw PatchException("Pdb visitor-limit branch target is not resolvable — re-audit")

        limitMethod.removeInstructions(limitIndex + 1, 2)
        limitMethod.addInstructionsWithLabels(
            limitIndex + 1,
            """
                invoke-static {v$viewCount, v$clickCount}, ${PdbAnchors.EXTENSION_PREFIX}PdbLimits;->visitorLimitReached(II)Z
                move-result v$scratch
                if-nez v$scratch, :morphe_no_visitor_limit_${PdbAnchors.VERSION_CODE}
            """.trimIndent(),
            ExternalLabel("morphe_no_visitor_limit_${PdbAnchors.VERSION_CODE}", noLimitInstruction),
        )
    }
}
