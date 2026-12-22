/*
 * Copyright 2026 Hoo-dles
 * https://github.com/hoo-dles/morphe-patches
 *
 * Ported from the Solid Explorer 3.6.1 "Enable Pro" patch in hoo-dles/morphe-patches
 * (GPLv3), re-resolved for 3.6.4, unchanged in 3.6.5 and re-resolved for 3.7.0b/3.7.2b.
 *
 * The `isPro()` licence-state condition is adapted from the "Unlock Pro" patch in
 * BholeyKaBhakt/android-patches-xtra (GPLv3).
 */

package dev.hyzor.patches.solidexplorer.pro

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import dev.hyzor.patches.solidexplorer.shared.Constants.LICENSE_DETAILS
import dev.hyzor.patches.solidexplorer.shared.Constants.LICENSE_STATE
import dev.hyzor.patches.solidexplorer.shared.Constants.LICENSING_MANAGER
import dev.hyzor.patches.solidexplorer.shared.Constants.SOLID_EXPLORER

/**
 * Solid Explorer keeps the free/paid decision in `LicenseDetails`, an immutable record holding
 * a `LicenseState` plus the trial dates and a revoked reason (named `ff4` in the default
 * package in 3.7.2b, `lc4` in 3.7.0b; its `toString()` still prints `LicenseDetails(…)`).
 *
 * ### Why the constructor
 *
 * Every licensing consumer goes through `LicenseDetails`:
 *
 *  - `FeatureGate.isAccessGranted()` is
 *    `LicenseState.getPRO().contains(LicensingManager.currentLicenseDetails.state)`, and
 *    `getPRO()` is `{SUBSCRIBER, PREMIUM_PRO}`. The Pro gates (folder encryption, storage
 *    analyser, backup sync, icon sets) are all built on it.
 *  - `LicenseDetails.isPro()` (`ff4.b()` in 3.7.2b, `lc4.b()` in 3.7.0b) is the same
 *    predicate.
 *  - The ads and the paywalls read `state == UNLICENSED` and the `LEGACY_PREMIUM` check
 *    directly off the record's field (`ff4.a()` in 3.7.2b, `lc4.a()` in 3.7.0b is `isPro()
 *    || state == LEGACY_PREMIUM`), so the field itself has to be rewritten, not a getter.
 *
 * The record is created in exactly one place — `LicenseDetails.<init>` — from the backend
 * response, from the on-disk cache and from the Play Billing reconciliation alike. Rewriting
 * the state there covers all of them at once, including the code that compares the raw field
 * instead of calling the getters (which is why patching the state getter alone would not
 * remove the ads).
 *
 * ### What it does
 *
 * At the end of the constructor, if `isPro()` is false the state is rewritten to
 * `PREMIUM_PRO`.
 *
 * The condition is `isPro()` rather than the ads check: the ads check only matches
 * `UNLICENSED`, so a record in `ERROR`, `UNKNOWN` or `CHECKING` — the states
 * `LicensingManager` falls back to when billing setup or the backend fails, and the states
 * `isStateResolved()` reports as unresolved — kept the paywall locked. `isPro()` is
 * "not already entitled", which covers those states and `TRIAL` as well, while still
 * leaving `SUBSCRIBER` and `PREMIUM_PRO` untouched so a real subscriber keeps the
 * subscriber UI instead of being relabelled.
 *
 * ### Deriving the names, and the register
 *
 * Three names in this hook are R8's to change, so none of them is hard-coded:
 *
 *  - the `LicenseState` field of `LicenseDetails` (single-letter), taken from the
 *    constructor's own `iput-object`;
 *  - the `isPro()` method name (`b` in 3.7.0b/3.7.2b), taken from
 *    [LicenseDetailsIsProFingerprint], which pins it structurally (the `ordinal()` call
 *    against 5 and 6) rather than by letter;
 *  - the `PREMIUM_PRO` constant's field name (`A` in 3.7.0b/3.7.2b), taken from `LicenseState`'s
 *    own `<clinit>`: the first `sput-object` of a `LicenseState` field after the
 *    `"PREMIUM_PRO"` string that constructs it. The patch fails with an actionable message
 *    if any of the three cannot be derived uniquely.
 *
 * The hook uses `v0` for the `isPro()` result. `v0` is the first *local* register, so if a
 * future build ever compiles the constructor with no locals it would alias `p0` (the record
 * being built) and the injected `move-result` would corrupt `this` — a VerifyError at runtime,
 * not a patch-time failure. The free-register count is therefore checked before injecting.
 *
 * ### Features that wait for the licensing manager to start
 *
 * Forging the state has a side effect that 3.6.6 exposed (upstream
 * [issue](https://github.com/BholeyKaBhakt/android-patches-xtra/issues/83), fixed there by
 * forcing `FeatureGate.isApplicable()` to true): the record now reads as already resolved
 * and Pro from the first seed, so the start-up path that calls
 * `LicensingManager.initialize(...)` is short-circuited — on a patched build the manager
 * never logs a single line — and its `isInitialized` flag stays false. Every feature gated
 * on `FeatureGate.isApplicable()` (which is exactly that flag) then stays hidden instead of
 * merely locked: the paid icon sets are not even iterated into the icon-set list (stock
 * lists eleven sets, a state-only patch lists the five free ones), the storage analyser
 * reports its pre-init plugin types, and the account screen's licensing switch stays
 * invisible.
 *
 * In 3.7.0b/3.7.2b R8 inlined `isApplicable()` away — the call sites read the flag field directly —
 * so there is no method left to force. The equivalent single write is to preset the flag
 * itself: the patch derives its field name from the sole `sput-boolean` in
 * `LicensingManager.initialize(...)` ([LicensingManagerInitializeFingerprint]) and sets it
 * true at the end of `LicensingManager.<clinit>`. Every current reader then sees the same
 * value upstream's fix produces, and `initialize(...)` is unaffected when it is explicitly
 * forced (`!initialized || forceRefresh` still proceeds). Presetting rather than patching
 * each reader also covers readers added by a future build.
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
        val isProName = LicenseDetailsIsProFingerprint.method.name

        // The PREMIUM_PRO constant's field, from the name its static initialiser gives it:
        // the first sput-object of a LicenseState field after the "PREMIUM_PRO" string.
        val licenseStateClinit = mutableClassDefBy(LICENSE_STATE).methods.singleOrNull {
            it.name == "<clinit>"
        } ?: throw PatchException(
            "Solid Explorer: LicenseState has no <clinit> to derive the PREMIUM_PRO " +
                "constant from. Re-derive the Pro hook against this APK version.",
        )
        val clinitInstructions = licenseStateClinit.implementation?.instructions?.toList()
            ?: throw PatchException(
                "Solid Explorer: LicenseState.<clinit> has no implementation to derive " +
                    "the PREMIUM_PRO constant from. Re-derive the Pro hook against this " +
                    "APK version.",
            )
        val premiumProAt = clinitInstructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                "PREMIUM_PRO"
        }
        if (premiumProAt < 0) {
            throw PatchException(
                "Solid Explorer: LicenseState.<clinit> never mentions \"PREMIUM_PRO\", so " +
                    "the constant's field cannot be derived. Re-derive the Pro hook " +
                    "against this APK version.",
            )
        }
        val premiumProField = clinitInstructions.drop(premiumProAt).firstNotNullOfOrNull {
            ((it as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf { field ->
                it.opcode == Opcode.SPUT_OBJECT &&
                    field.definingClass == LICENSE_STATE &&
                    field.type == LICENSE_STATE
            }?.name
        } ?: throw PatchException(
            "Solid Explorer: no LicenseState field is assigned after the \"PREMIUM_PRO\" " +
                "string in LicenseState.<clinit>. Re-derive the Pro hook against this " +
                "APK version.",
        )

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
                invoke-virtual {p0}, $LICENSE_DETAILS->$isProName()Z
                move-result v0
                if-nez v0, :keep
                sget-object v0, $LICENSE_STATE->$premiumProField:$LICENSE_STATE
                iput-object v0, p0, $LICENSE_DETAILS->$stateField:$LICENSE_STATE
            """.trimIndent(),
            ExternalLabel("keep", returnInstruction),
        )

        // Features that wait for the licensing manager to start (see the patch docs):
        // preset its isInitialized flag, whose name is taken from the sole sput-boolean in
        // initialize(...) — the write that sets it when the manager does start.
        val initializedFields = LicensingManagerInitializeFingerprint.method.instructions
            .filter { it.opcode == Opcode.SPUT_BOOLEAN }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            .filter { it.definingClass == LICENSING_MANAGER && it.type == "Z" }
            .distinctBy { it.name }

        if (initializedFields.size != 1) {
            throw PatchException(
                "Solid Explorer: expected LicensingManager.initialize() to write exactly " +
                    "one boolean flag but found ${initializedFields.size} " +
                    "(${initializedFields.joinToString { it.name }}). Re-derive the " +
                    "isInitialized field against this APK version.",
            )
        }
        val initializedField = initializedFields.single().name

        val managerClinit = LicensingManagerClinitFingerprint.method
        val clinitReturn = managerClinit.instructions.last()
        if (clinitReturn.opcode != Opcode.RETURN_VOID) {
            throw PatchException(
                "Solid Explorer: LicensingManager.<clinit> does not end with return-void " +
                    "(found ${clinitReturn.opcode}). Re-derive the isInitialized preset " +
                    "against this APK version.",
            )
        }
        if ((managerClinit.implementation?.registerCount ?: 0) < 1) {
            throw PatchException(
                "Solid Explorer: LicensingManager.<clinit> has no registers for the " +
                    "isInitialized preset (v0). Re-derive the preset against this APK " +
                    "version.",
            )
        }

        managerClinit.addInstructions(
            managerClinit.instructions.size - 1,
            """
                const/4 v0, 0x1
                sput-boolean v0, $LICENSING_MANAGER->$initializedField:Z
            """.trimIndent(),
        )

    }
}
