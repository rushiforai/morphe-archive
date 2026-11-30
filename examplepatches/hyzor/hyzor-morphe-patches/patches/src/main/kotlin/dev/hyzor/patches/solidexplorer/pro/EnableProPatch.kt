/*
 * Copyright 2026 Hoo-dles
 * https://github.com/hoo-dles/morphe-patches
 *
 * Ported from the Solid Explorer 3.6.1 "Enable Pro" patch in hoo-dles/morphe-patches
 * (GPLv3), re-resolved for 3.6.4 and unchanged in 3.6.5.
 *
 * The `isPro()` licence-state condition is adapted from the "Unlock Pro" patch in
 * BholeyKaBhakt/android-patches-xtra (GPLv3).
 */

package dev.hyzor.patches.solidexplorer.pro

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import dev.hyzor.patches.solidexplorer.shared.Constants.LICENSE_DETAILS
import dev.hyzor.patches.solidexplorer.shared.Constants.LICENSE_STATE
import dev.hyzor.patches.solidexplorer.shared.Constants.SOLID_EXPLORER

/**
 * Solid Explorer keeps the free/paid decision in `LicenseDetails`, an immutable record holding
 * a `LicenseState` plus the trial dates and a revoked reason.
 *
 * ### Why the constructor
 *
 * Every licensing consumer goes through `LicenseDetails`:
 *
 *  - `FeatureGate.isAccessGranted()` is
 *    `LicenseState.getPRO().contains(LicensingManager.currentLicenseDetails.state)`, and
 *    `getPRO()` is `{SUBSCRIBER, PREMIUM_PRO}`. The Pro gates (folder encryption, storage
 *    analyser, backup sync, icon sets) are all built on it.
 *  - `LicenseDetails.isPro()` is the same predicate, compiled as a switch over the enum.
 *  - `adsEnabled()` is `state == UNLICENSED` and decides the ads.
 *  - `isLicensed()`, `isStateResolved()`, `isTrialStarted()` and the paywall screens read the
 *    same field or go through `getState()`.
 *
 * The record is created in exactly one place — `LicenseDetails.<init>` — from the backend
 * response, from the on-disk cache and from the Play Billing reconciliation alike. Rewriting
 * the state there covers all of them at once, including the code that compares the raw field
 * instead of calling the getters (which is why patching `getState()` alone would not remove
 * the ads).
 *
 * ### What it does
 *
 * At the end of the constructor, if `isPro()` is false the state is rewritten to
 * `PREMIUM_PRO`.
 *
 * The condition is `isPro()` rather than `adsEnabled()`: `adsEnabled()` only matches
 * `UNLICENSED`, so a record in `ERROR`, `UNKNOWN` or `CHECKING` — the states
 * `LicensingManager` falls back to when billing setup or the backend fails, and the states
 * `isStateResolved()` reports as unresolved — kept the paywall locked. `isPro()` is
 * "not already entitled", which covers those states and `TRIAL` as well, while still
 * leaving `SUBSCRIBER` and `PREMIUM_PRO` untouched so a real subscriber keeps the
 * subscriber UI instead of being relabelled.
 *
 * ### Deriving the field, and the register
 *
 * The `LicenseState` field of `LicenseDetails` has a single-letter name (`a` in 3.6.5) that R8
 * is free to change, so the field is taken from the constructor's own `iput-object` rather
 * than hard-coded, and the patch fails with an actionable message if there is not exactly one.
 *
 * The hook uses `v0` for the `isPro()` result. `v0` is the first *local* register, so if a
 * future build ever compiles the constructor with no locals it would alias `p0` (the record
 * being built) and the injected `move-result` would corrupt `this` — a VerifyError at runtime,
 * not a patch-time failure. The free-register count is therefore checked before injecting.
 *
 * Only the state is forged: the product id, trial dates and rest of the record stay as the app
 * received them, and nothing server-side changes.
 */
@Suppress("unused")
val enableProPatch = patch(
    name = "Enable Pro",
    description = "Enables the features locked behind the Pro subscription.",
    default = true,
) {
    compatibleWith(SOLID_EXPLORER)

    execute {
        val constructor = LicenseDetailsCtorFingerprint.method

        val stateFields = constructor.instructions
            .filter { it.opcode == Opcode.IPUT_OBJECT }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            .filter { it.type == LICENSE_STATE }
            .distinctBy { it.name }

        if (stateFields.size != 1) {
            throw PatchException(
                "Solid Explorer: expected LicenseDetails.<init> to write exactly one " +
                    "LicenseState field but found ${stateFields.size} " +
                    "(${stateFields.joinToString { it.name }}). Re-derive the licence field " +
                    "against this APK version.",
            )
        }
        val stateField = stateFields.single().name

        val parameterRegisters = 1 + constructor.parameterTypes.sumOf {
            if (it.toString() == "J" || it.toString() == "D") 2 else 1
        }
        val freeRegisters = (constructor.implementation?.registerCount ?: 0) - parameterRegisters
        if (freeRegisters < 1) {
            throw PatchException(
                "Solid Explorer: LicenseDetails.<init> has $freeRegisters free local registers, " +
                    "but the Pro hook needs one (v0). Re-derive the hook against this APK " +
                    "version.",
            )
        }

        val returnInstruction = constructor.instructions.last()
        if (returnInstruction.opcode != Opcode.RETURN_VOID) {
            throw PatchException(
                "Solid Explorer: LicenseDetails.<init> does not end with return-void (found " +
                    "${returnInstruction.opcode}). Re-derive the Pro hook against this APK " +
                    "version.",
            )
        }

        constructor.addInstructionsWithLabels(
            constructor.instructions.size - 1,
            """
                invoke-virtual {p0}, $LICENSE_DETAILS->isPro()Z
                move-result v0
                if-nez v0, :keep
                sget-object v0, $LICENSE_STATE->PREMIUM_PRO:$LICENSE_STATE
                iput-object v0, p0, $LICENSE_DETAILS->$stateField:$LICENSE_STATE
            """.trimIndent(),
            ExternalLabel("keep", returnInstruction),
        )

    }
}
