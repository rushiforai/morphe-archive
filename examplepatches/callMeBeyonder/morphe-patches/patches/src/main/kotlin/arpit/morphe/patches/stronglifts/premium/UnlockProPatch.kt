package arpit.morphe.patches.stronglifts.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.cloneMutable
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import arpit.morphe.patches.stronglifts.pairip.pairIpSideloadBypass
import arpit.morphe.patches.stronglifts.shared.Constants.COMPATIBILITY_STRONGLIFTS
import arpit.morphe.util.requireRootMount
import arpit.morphe.util.requireSideload
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PURCHASE_STATUS =
    "Lcom/stronglifts/app/stronglifts3/purchases/PurchaseStatus;"

private const val PAST_PURCHASE =
    "Lcom/stronglifts/app/stronglifts3/purchases/PastPurchase;"

/**
 * Builds `PurchaseStatus(hasActivePro = true, pastPurchase = POWER_PACK)`.
 *
 * Uses `v0` (result object), `v1` (boolean) and `p0`. Every patched method declares at
 * least two local registers plus `p0`, and `this` (`p0`) is dead once the forced body
 * returns, so the enum can be read into it. [requireLocalRegisters] enforces that at
 * patch time.
 */
private val FORCED_PRO_STATUS_BODY = """
    new-instance v0, $PURCHASE_STATUS
    const/4 v1, 0x1
    sget-object p0, $PAST_PURCHASE->POWER_PACK:$PAST_PURCHASE
    invoke-direct {v0, v1, p0}, $PURCHASE_STATUS-><init>(Z$PAST_PURCHASE)V
    return-object v0
""".trimIndent()

/**
 * Forces the 4.4.2 entitlement model to Pro at its three choke points.
 *
 * `DeveloperSettings.applyTo` only runs inside `PurchaseStatus$Companion.resolve`, while
 * `PremiumStatusRepoImpl.status()` has early `null` returns (missing owner id / missing
 * RevenueCat `CustomerInfo`) that never reach `resolve`. `refresh()` has its own
 * `ownerId() == null` early return *before* it delegates to `status()`, so it needs the
 * forced body as well.
 *
 * Idempotent: a forced body is never applied twice.
 */
private fun BytecodePatchContext.unlockStrongLiftsPro() {
    forceDeveloperSettingsApplyTo()
    PremiumStatusRepoStatusFingerprint.method
        .forceProStatusBody("PremiumStatusRepoImpl.status()")
    PremiumStatusRepoRefreshFingerprint.method
        .forceProStatusBody("PremiumStatusRepoImpl.refresh(Continuation)")
}

/**
 * Replaces `DeveloperSettings.applyTo(PurchaseStatus)` with a method that returns a Pro
 * `PurchaseStatus` instead of the incoming status.
 *
 * The shipped method has `.registers 2`: `p0` is `this` and `p1` is `status`, with no
 * locals. The forced body needs two locals, so the method is cloned with two additional
 * registers (`.registers 4`). `cloneMutable` also re-emits the parameter moves so the
 * discarded original body stays verifier-valid behind the new early return.
 */
private fun BytecodePatchContext.forceDeveloperSettingsApplyTo() {
    val fingerprinted = DeveloperSettingsApplyToFingerprint.method
    val classDef = mutableClassDefBy(fingerprinted.definingClass)
    val original = classDef.methods.firstOrNull {
        it.name == fingerprinted.name &&
            it.returnType == fingerprinted.returnType &&
            it.parameterTypes == fingerprinted.parameterTypes
    } ?: throw PatchException(
        "DeveloperSettings.applyTo(PurchaseStatus) not found in " +
            "${fingerprinted.definingClass}; the 4.4.2 entitlement layout changed."
    )

    if (original.hasForcedProStatusBody()) return

    val replacement = original.cloneMutable(additionalRegisters = 2)
    check(classDef.methods.remove(original)) {
        "Could not replace DeveloperSettings.applyTo(PurchaseStatus); the method set " +
            "changed while patching."
    }
    classDef.methods.add(replacement)
    replacement.forceProStatusBody("DeveloperSettings.applyTo(PurchaseStatus)")
}

/**
 * Prepends the forced Pro return to [owner], leaving the shipped body as unreachable code.
 *
 * `status()` declares `.registers 9` and `refresh()` `.registers 6`; both already provide
 * the two locals and `p0` the body needs, so no clone is required.
 */
private fun MutableMethod.forceProStatusBody(owner: String) {
    if (hasForcedProStatusBody()) return
    requireLocalRegisters(owner, minimum = 2)
    addInstructions(0, FORCED_PRO_STATUS_BODY)
}

/**
 * Fails with the method name when a forced body would address undeclared registers.
 *
 * `p0Register` is the absolute index of `p0`, i.e. exactly the number of local registers
 * below the parameter registers. The body additionally writes `p0` itself, which always
 * exists for an instance method.
 */
private fun MutableMethod.requireLocalRegisters(owner: String, minimum: Int) {
    if (implementation == null) {
        throw PatchException("$owner has no implementation; the 4.4.2 layout changed.")
    }
    val locals = p0Register
    check(locals >= minimum) {
        "$owner has $locals local registers; the forced body needs at least $minimum " +
            "(v0, v1) plus p0."
    }
}

/**
 * True when the method already starts with the forced Pro `PurchaseStatus` construction.
 */
private fun MutableMethod.hasForcedProStatusBody(): Boolean {
    val first = implementation?.instructions?.firstOrNull() ?: return false
    if (first.opcode != Opcode.NEW_INSTANCE) return false
    val reference = (first as? ReferenceInstruction)?.reference as? TypeReference
        ?: return false
    return reference.type == PURCHASE_STATUS
}

/**
 * Unlocks all Pro and PowerPack features in StrongLifts 4.4.2.
 *
 * The entitlement state is a `PurchaseStatus(hasActivePro, pastPurchase)` built by
 * `PurchaseStatus$Companion.resolve(CustomerInfo, now)` and passed through
 * `DeveloperSettings.applyTo`. Forcing that hook plus the repository's `status()` and
 * `refresh()` null paths makes every purchase surface see an active Pro user with the
 * PowerPack tier.
 *
 * Root + mount deployment only: the genuine Play-signed APK stays installed underneath,
 * so PairIP's signature/license checks and its DEX VM keep working and must not be
 * touched. For a normal re-signed sideload use [strongLiftsUnlockProSideloadPatch], which
 * disables PairIP and restores its captured data instead.
 */
@Suppress("unused")
val strongLiftsUnlockProPatch = bytecodePatch(
    name = "Unlock Pro (Root)",
    description = "Unlocks all Pro and PowerPack features by forcing the StrongLifts " +
        "4.4.2 PurchaseStatus entitlement to active Pro with the PowerPack past " +
        "purchase. Requires root and mount: the patched build must be mounted over the " +
        "genuine Play-signed install; a re-signed sideload is not supported.",
    default = true
) {
    compatibleWith(COMPATIBILITY_STRONGLIFTS)

    // Mirrors MacroFactor: only offered for root + MOUNT installs.
    availability(requireRootMount)

    // Deliberately no PairIP dependency. Under root + mount the PairIP VM runs
    // untouched and must keep running to materialize its relocated string literals.
    execute {
        unlockStrongLiftsPro()
    }
}

/**
 * Unlocks all Pro and PowerPack features on a normal re-signed sideload (no root).
 *
 * Same entitlement forcing as [strongLiftsUnlockProPatch], plus the full PairIP bypass:
 * the VM is disabled and its captured string literals (1,416 across 32 holders) and
 * virtualized lifecycle methods (20 stubs) are restored, so the re-signed APK runs
 * without the Play-provisioned keystore key or a mount overlay.
 *
 * Not available for MOUNT installs: there the genuine Play-signed APK stays installed
 * and [strongLiftsUnlockProPatch] must be used instead.
 */
@Suppress("unused")
val strongLiftsUnlockProSideloadPatch = bytecodePatch(
    name = "Unlock Pro (Sideload)",
    description = "Unlocks all Pro and PowerPack features by forcing the StrongLifts " +
        "4.4.2 PurchaseStatus entitlement to active Pro with the PowerPack past " +
        "purchase. For a normal re-signed sideload install (no root): disables PairIP " +
        "and restores its relocated string literals and virtualized lifecycle methods " +
        "from a capture of the genuine build. Not for root + mount installs.",
    default = true
) {
    compatibleWith(COMPATIBILITY_STRONGLIFTS)

    // Normal re-signed install only; mount installs keep PairIP alive and use (Root).
    availability(requireSideload)

    execute {
        pairIpSideloadBypass()
        unlockStrongLiftsPro()
    }
}
