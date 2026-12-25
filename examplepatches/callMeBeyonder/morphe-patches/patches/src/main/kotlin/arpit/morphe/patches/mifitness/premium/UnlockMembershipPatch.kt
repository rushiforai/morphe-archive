package arpit.morphe.patches.mifitness.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import arpit.morphe.patches.mifitness.shared.Constants.COMPATIBILITY_MIFITNESS
import arpit.morphe.util.requireSideload

/**
 * Flips the client-side membership entitlement checks to an active member.
 *
 * Standard non-root re-signed sideload installs only (`requireSideload`): the patch is
 * unavailable for root mount installs. Signature-gated Xiaomi system services (account
 * token/profile avatar, system Mi Connect service) remain unavailable under non-root
 * re-signing; the local-core device connection patch is what keeps band Connect
 * working without root.
 *
 * Mi Fitness has no billing SDK in this Play build (payment is Xiaomi mibi); membership
 * state comes from `https://watch.iot.mi.com/ops/v1/membership/info` and is cached in
 * `VipInfo` (`active`, `type`, `days`, `expiredAt`, `deprecatedMember`, `watchface`).
 * The patch only removes client-side gates:
 *
 * - `VipInfo.getActive()` is forced to `true`, covering every reader of the active flag
 *   (weight-target template, AQ consultation chat, VIP course start, member-center UI,
 *   member status, analytics).
 * - `MembershipHelperImpl.getVipInfo(Z, Continuation)` returns a synthetic active
 *   `VipInfo(true, TYPE_PAY=0, 365 days, "2099-12-31", deprecatedMember=false,
 *   watchface=false)` at index 0, so call paths that received a null `membership`
 *   object (or no cached value) still get a non-null active entitlement.
 *
 * Constructor and register count were verified in smali:
 * `VipInfo.<init>(ZIILjava/lang/String;ZZ)V` assigns parameters 1..6 to `active`,
 * `type`, `days`, `expiredAt`, `deprecatedMember`, `watchface` respectively; the target
 * method has `.registers 7` (v0..v6 usable for the constructor range) and returns
 * `Ljava/lang/Object;`.
 *
 * Client-side gate bypass ONLY: membership purchase/renewal, paid watch-face
 * entitlements ("premium displays"), VIP course media, ECG VIP analysis and AFlash AI
 * quota are server-side and remain enforced by Xiaomi/partner servers. The only
 * client-side gate still live on this Play build is the weight-target template; AQ and
 * VIP course gates are additionally dead via `isPlayChannel()`/region guards.
 */
@Suppress("unused")
val unlockMembershipPatch = bytecodePatch(
    name = "Unlock membership (client-side)",
    description = "Forces the client-side membership entitlement checks (VipInfo.getActive() " +
        "to true and MembershipHelperImpl.getVipInfo to a synthetic active VipInfo) so " +
        "local VIP gates treat the account as an active member. Client-side gate bypass " +
        "only: server-side memberships, paid watch faces, VIP courses and ECG/AI " +
        "entitlements are not unlocked. For standard non-root re-signed installs only " +
        "(unavailable on root mount installs); signature-gated Xiaomi account and " +
        "system services remain unavailable.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MIFITNESS)

    // Standard non-root re-signed sideload only; never offered for root mount installs.
    availability(requireSideload)

    execute {
        // `VipInfo.getActive()` getter — `.registers 2`, single iget-boolean on `active`;
        // returning early with `true` also leaves all existing call sites untouched.
        VipInfoGetActiveFingerprint.method.returnEarly(true)

        // `MembershipHelperImpl.getVipInfo(Z, Continuation)` — `.registers 7`, so the
        // 7-register range below fits without growing the frame:
        //   v0 = new VipInfo
        //   v1 = active = true
        //   v2 = type = TYPE_PAY (0)
        //   v3 = days = 365 (0x16d)
        //   v4 = expiredAt = "2099-12-31" (non-null required by constructor)
        //   v5 = deprecatedMember = false
        //   v6 = watchface = false
        //   invoke-direct/range {v0 .. v6}, ...-><init>(ZIILjava/lang/String;ZZ)V
        //   return-object v0
        MembershipVipInfoFingerprint.method.addInstructions(
            0,
            """
                new-instance v0, Lcom/xiaomi/fitness/membership/export/data/VipInfo;
                const/4 v1, 0x1
                const/4 v2, 0x0
                const/16 v3, 0x16d
                const-string v4, "2099-12-31"
                const/4 v5, 0x0
                const/4 v6, 0x0
                invoke-direct/range {v0 .. v6}, Lcom/xiaomi/fitness/membership/export/data/VipInfo;-><init>(ZIILjava/lang/String;ZZ)V
                return-object v0
            """,
        )
    }
}
