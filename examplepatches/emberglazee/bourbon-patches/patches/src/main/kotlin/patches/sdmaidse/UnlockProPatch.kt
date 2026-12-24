package patches.sdmaidse

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import patches.common.AnchorState
import patches.common.PatchPass
import patches.common.fieldRef
import patches.common.isConst4
import patches.common.planPatchPass

/*
 * SD Maid SE ships two entitlement implementations under the same package/version:
 *
 *   - GitHub FOSS (`UpgradeRepoFoss`): an honor-based local DataStore record. `upgradeInfo` maps a
 *     missing record to `Info()` (isPro=false) and an existing record to `Info(isPro=true, ...)`;
 *     UI gates (`isProForUi`) and backend gates (`isProSettled`/`isPro`) read `Info.isPro`.
 *   - Google Play (`UpgradeRepoGplay`): Play Billing-backed subscriptions with a grace window. Its
 *     `Info` data class derives `isPro = upgrades.isNotEmpty() || gracePeriod`; the R8-mapped Play
 *     build renames the data-class fields (2.3.0-rc0: `gracePeriod=a`, `billingData=b`, `error=c`,
 *     `isSettled=d`, `upgrades=e`, `pendingSkus=f`, `isPro=g`, `upgradedAt=h`).
 *
 * The patch supports both flavors on 2.3.0-rc0 (versionCode 20300000):
 *
 *   FOSS — `UpgradeRepoFoss$Info.<init>(Z, Instant, FossUpgrade$Type, Throwable)` writes its boolean
 *   parameter straight into `final isPro`. The fingerprint matches the app-owned class + public
 *   constructor with an `IPUT_BOOLEAN isPro` filter and injects `const/4 v<sourceReg>, 0x1`
 *   immediately before that write. Stock has `invoke-direct Object.<init>` before the write; the
 *   post-patch signature is a preceding `const/4` to the same register with literal 1.
 *
 *   GPLAY — `UpgradeRepoGplay$Info`'s real constructor is the one `<init>` writing exactly three
 *   boolean fields (the two constructor booleans and the derived isPro field). Its last boolean
 *   write is `isPro`; the stock instruction list funnels both branches into a `const/4 0/1` pair
 *   right before that write. The patch replaces the write in place with `const/4 v<valueReg>, 0x1`
 *   (keeping the write's label so every branch target lands on the forced value), then inserts the
 *   original `iput-boolean` one slot later. Post-patch signature is two consecutive `const/4` 1
 *   writes to the same value register before the boolean write (stock has only the branch's single
 *   const 1); a second round logs a skip and leaves the dex byte-identical. Field names are never
 *   hardcoded, so R8 renames of `g`/`a`/`d` do not matter.
 *
 * Supported inputs are the official 2.3.0-rc0 builds only: GitHub FOSS APK or Google Play APKM.
 * Morphe merges Play splits before patching. Older FOSS/Play releases are not targeted.
 */
private const val PATCH_NAME = "Unlock Pro (SD Maid SE)"
private const val FOSS_INFO = "Leu/darken/sdmse/common/upgrade/core/UpgradeRepoFoss\$Info;"
private const val GPLAY_INFO = "Leu/darken/sdmse/common/upgrade/core/UpgradeRepoGplay\$Info;"

private val fossInfoConstructorFingerprint = Fingerprint(
    definingClass = FOSS_INFO,
    name = "<init>",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IPUT_BOOLEAN,
            definingClass = FOSS_INFO,
            name = "isPro",
            type = "Z",
        ),
    ),
)

@Suppress("unused")
val sdmaidSeUnlockProPatch = patch(
    name = PATCH_NAME,
    description = "Unlocks SD Maid SE Pro in both the GitHub FOSS and Google Play builds.",
) {
    compatibleWith(COMPATIBILITY_SDMAIDSE)

    execute {
        val fossInfo = mutableClassDefByOrNull(FOSS_INFO)
        if (fossInfo != null) {
            val ctor = fossInfoConstructorFingerprint.methodOrNull
                ?: error(
                    "SD Maid SE: UpgradeRepoFoss Info constructor not found in the FOSS build",
                )
            val match = fossInfoConstructorFingerprint.instructionMatches.singleOrNull()
                ?: error("SD Maid SE: expected exactly one isPro write in the FOSS Info constructor")

            val insns = ctor.instructions
            val writeIdx = match.index
            val write = insns.getOrNull(writeIdx) as? TwoRegisterInstruction
                ?: error("SD Maid SE: Info.isPro write has an unexpected instruction format")
            val sourceReg = write.registerA
            check(sourceReg in 0..15) {
                "SD Maid SE: Info.isPro source register v$sourceReg does not fit const/4"
            }

            val alreadyPatched = writeIdx > 0 && isConst4(insns[writeIdx - 1], 1, sourceReg)
            val anchor = "UpgradeRepoFoss\$Info.isPro" to
                if (alreadyPatched) AnchorState.ALREADY_PATCHED else AnchorState.STOCK
            if (planPatchPass(PATCH_NAME, mapOf(anchor)) == PatchPass.ALREADY_APPLIED) return@execute

            ctor.addInstructions(writeIdx, "const/4 v$sourceReg, 0x1")
            return@execute
        }

        val gplayInfo = mutableClassDefByOrNull(GPLAY_INFO)
            ?: error(
                "SD Maid SE: neither UpgradeRepoFoss nor UpgradeRepoGplay entitlement class found - " +
                    "unsupported build",
            )
        val gplayCtor = gplayInfo.methods
            .filter { it.name == "<init>" && it.returnType == "V" && it.implementation != null }
            .singleOrNull { m ->
                m.instructions.count { it.opcode == Opcode.IPUT_BOOLEAN } == 3
            }
            ?: error(
                "SD Maid SE: expected one UpgradeRepoGplay Info constructor with three boolean " +
                    "field writes",
            )

        val insns = gplayCtor.instructions
        val writeIdx = insns.indexOfLast { it.opcode == Opcode.IPUT_BOOLEAN }
        val write = insns[writeIdx] as? TwoRegisterInstruction
            ?: error("SD Maid SE: Play Info isPro write has an unexpected instruction format")
        val sourceReg = write.registerA
        val destReg = write.registerB
        val field = insns[writeIdx].fieldRef()
            ?: error("SD Maid SE: Play Info isPro write has no field reference")
        check(sourceReg in 0..15 && destReg in 0..15) {
            "SD Maid SE: Play Info isPro registers do not fit const/4/iput format"
        }

        val alreadyPatched = writeIdx >= 2 &&
            isConst4(insns[writeIdx - 1], 1, sourceReg) &&
            isConst4(insns[writeIdx - 2], 1, sourceReg)
        val anchor = "UpgradeRepoGplay\$Info.<init> isPro" to
            if (alreadyPatched) AnchorState.ALREADY_PATCHED else AnchorState.STOCK
        if (planPatchPass(PATCH_NAME, mapOf(anchor)) == PatchPass.ALREADY_APPLIED) return@execute

        // Replace the write with the forced const (keeps its labels), then reinsert the write after
        // it so every branch path that targeted the original write now lands on a true value.
        gplayCtor.replaceInstruction(writeIdx, "const/4 v$sourceReg, 0x1")
        gplayCtor.addInstructions(
            writeIdx + 1,
            "iput-boolean v$sourceReg, v$destReg, ${field.definingClass}->${field.name}:${field.type}",
        )
    }
}
