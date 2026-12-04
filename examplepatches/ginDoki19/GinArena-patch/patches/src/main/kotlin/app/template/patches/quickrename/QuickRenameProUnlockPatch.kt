package app.template.patches.quickrename

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.template.patches.shared.Constants
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * Quick Rename 7.3 (73) — Pro (Smart Rename) entitlement unlock.
 *
 * The freemium decision is a single DataStore-backed boolean flow:
 * `uc0.f` (obfuscated r8 class `Luc0;`) — a packed-switch coroutine state
 * machine whose "entitlement" state reads Preferences["pro_owned"]
 * (`Ly56;->r`), and when that is not TRUE, reads Preferences
 * ["reviewer_pro"] (`Ly56;->s`) and emits their OR:
 *
 *     sget-object p0, Ly56;->r:Lhw2;              # pro_owned key
 *     invoke-virtual {p1, p0}, Lve2;->d(Lhw2;)    # prefs.get
 *     move-result-object p0
 *     sget-object p2, Boolean;->TRUE              # (earlier)
 *     invoke-static {p0, p2}, Lpg1;->f(...)Z      # equals TRUE
 *     move-result p0
 *     if-nez p0, :true_path                       # pro_owned==true -> Pro
 *     sget-object p0, Ly56;->s:Lhw2;              # reviewer_pro key   [anchor]
 *     invoke-virtual {p1, p0}, Lve2;->d(Lhw2;)
 *     move-result-object p0
 *     invoke-static {p0, p2}, Lpg1;->f(...)Z
 *     move-result p0
 *     if-eqz p0, :false_path                      # <- REPLACED WITH NOP
 *     :true_path
 *     move v1, 1                                  # Pro
 *     :false_path
 *     invoke-static {v1}, Boolean.valueOf(Z)
 *
 * NOPing the marked `if-eqz` makes the state ALWAYS fall through to the
 * true path — the flow emits Pro unconditionally, which propagates to
 * RenamePickUiState.isPro (`Lg83;->g:Z`) and every Pro/Smart-Rename gate.
 * `is_pro` (the other Preferences key) is only ever written, never read;
 * "pro_debug_override" is a developer-only override we do not touch. The
 * purchase/billing stack stays intact and truthful — Pro simply always
 * resolves to owned.
 *
 * Fails closed: if the exact 6-instruction pattern is not found, the patch
 * throws instead of guessing.
 */
@Suppress("unused")
val quickRenameProUnlockPatch = bytecodePatch(
    name = "Unlock Quick Rename Pro",
    description = "Forces the DataStore-backed Pro entitlement flow (pro_owned || " +
        "reviewer_pro) to always resolve true, unlocking Smart Rename and every " +
        "Pro-gated feature without touching the billing stack.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_QUICKRENAME)

    execute {
        val method = ProEntitlementReader.methodOrNull ?: throw PatchException(
            "Entitlement reader uc0.f not found — app layout drifted"
        )
        val insns = method.implementation?.instructions?.toList()
            ?: throw PatchException("uc0.f has no code")

        // anchor = last sget-object referencing Ly56;->s:Lhw2; (reviewer_pro read)
        val anchorIdx = insns.indexOfLast { insn ->
            insn is ReferenceInstruction &&
                (insn.reference as? FieldReference)?.toString() == REVIEWER_PRO_FIELD
        }
        if (anchorIdx < 0) {
            throw PatchException("reviewer_pro read (Ly56;->s) not found in uc0.f — layout drifted")
        }

        // expected: anchor+1 invoke-virtual prefs.get, +2 move-result-object,
        // +3 invoke-static equals, +4 move-result, +5 if-eqz (the branch to NOP)
        val b = insns.getOrNull(anchorIdx + 1)?.opcode == Opcode.INVOKE_VIRTUAL
        val c = insns.getOrNull(anchorIdx + 2)?.opcode == Opcode.MOVE_RESULT_OBJECT
        val d = insns.getOrNull(anchorIdx + 3)?.opcode == Opcode.INVOKE_STATIC
        val e = insns.getOrNull(anchorIdx + 4)?.opcode == Opcode.MOVE_RESULT
        val branch = insns.getOrNull(anchorIdx + 5)
        val alreadyPatched = branch?.opcode == Opcode.NOP
        if (!alreadyPatched) {
            if (!(b && c && d && e) || branch?.opcode != Opcode.IF_EQZ) {
                throw PatchException(
                    "Entitlement pattern mismatch at anchor $anchorIdx " +
                        "(+1=$b, +2=$c, +3=$d, +4=$e, +5=${branch?.opcode}) — refusing to patch"
                )
            }
            method.replaceInstruction(anchorIdx + 5, "nop")
        }

        val after = method.implementation?.instructions?.toList()
            ?: throw PatchException("uc0.f lost its implementation after writing")
        val branchAfter = after[anchorIdx + 5]
        if (branchAfter.opcode != Opcode.NOP) {
            throw PatchException("Entitlement unlock post-write verification failed")
        }
        // the fall-through must now be the true path (a move writing the flag register)
        if (after[anchorIdx + 6].opcode != Opcode.MOVE) {
            throw PatchException(
                "Fall-through after unlock is ${after[anchorIdx + 6].opcode}, expected MOVE (true path)"
            )
        }
    }
}

private const val REVIEWER_PRO_FIELD = "Ly56;->s:Lhw2;"
