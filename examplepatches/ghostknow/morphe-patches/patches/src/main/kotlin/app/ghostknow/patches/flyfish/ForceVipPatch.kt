package app.ghostknow.patches.flyfish

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.ghostknow.patches.shared.Constants.COMPATIBILITY_FLYFISH

/**
 * Always report the account as a high-speed (VIP) member.
 *
 * Fly Fish stores the membership as an integer "MEMBER_TYPE" (2 = Normal, 3 =
 * Temporary, 4/6 = High-speed member, 5 = Ad-free). The type is read from three
 * places, and a real VIP must be forced in all of them or the app reverts to
 * "Normal" whenever the backend answers:
 *
 *  1. com.backcn.ss.cache.g.d(Context) — the SharedPreferences reader. Every
 *     client-side gate (member label, the a0() line-pool choice, the prompt logic)
 *     reads the type through it. Forced to 6 (High-speed member).
 *  2. UserInfoData.getMemberType() — the /asset/v1/u-property model getter.
 *     MainActivity.onSuccess writes getMemberType().intValue() back into the cache
 *     on every refresh, so a "Normal" (2) server response would undo gate 1. Forced
 *     to Integer 6.
 *  3. MainActivity.f0() — the offline fallback (a0()). When the cached member id is
 *     0 it downgrades the in-memory type to 2. Pre-setting the member id makes that
 *     block a no-op so the type stays at 6.
 *
 * With all three forced, the high-speed line pool (e.c()) is always selected and the
 * UI always renders the account as a high-speed member.
 *
 * Note: the backend still authenticates by its own token; the server-distributed
 * machine list is whatever the backend sends. This patch removes the client-side
 * gates only. See the README for the full caveat.
 */
@Suppress("unused")
val forceVipPatch = patch(
    name = "Always high-speed member",
    description = "Reports the account as a high-speed (VIP) member everywhere the app checks, so the high-speed line and VIP UI are always used.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FLYFISH)

    execute {
        // Gate 1: the SharedPreferences reader of MEMBER_TYPE. Force 6 = High-speed member.
        CacheMemberTypeFingerprint.method.returnEarly(6)

        // Gate 2: the API model getter MainActivity persists back into the cache.
        // Force a boxed Integer 6 so a "Normal member" server response cannot downgrade.
        UserInfoMemberTypeFingerprint.method.addInstructions(
            0,
            """
            const/4 v0, 0x6
            invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
            move-result-object v0
            return-object v0
            """.trimIndent(),
        )

        // Gate 3: the offline fallback that downgrades the type to 2 when the cached
        // member id is 0. Pre-set the member id (1607316, the guest default) so its
        // `if (memberId == 0)` block is skipped and the forced type survives.
        MemberTypeDefaultFingerprint.method.addInstructions(
            0,
            """
            const-wide/32 v0, 0x188694
            iput-wide v0, p0, Lcom/backcn/ss/ui/activity/MainActivity;->v:J
            """.trimIndent(),
        )
    }
}
