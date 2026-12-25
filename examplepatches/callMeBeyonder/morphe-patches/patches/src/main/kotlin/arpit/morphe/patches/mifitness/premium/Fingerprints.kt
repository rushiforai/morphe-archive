package arpit.morphe.patches.mifitness.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * Matches `VipInfo.getActive()Z` (`Lcom/xiaomi/fitness/membership/export/data/VipInfo;`,
 * classes9, smali line 379).
 *
 * `VipInfo` is the Gson membership model returned by the Xiaomi membership endpoint
 * (`watch.iot.mi.com/ops/v1/membership/info`), and `getActive()` is the single boolean
 * getter used by every client-side VIP check (weight-target template, AQ chat, course
 * start, member-center UI, analytics status). The class/method/property names are app
 * package names preserved by R8, and the body is a single property read.
 *
 * Verified against `smali/classes9/com/xiaomi/fitness/membership/export/data/VipInfo.smali`
 * — `.method public final getActive()Z`, `.registers 2`, body:
 * `iget-boolean v0, p0, ...->active:Z` at line 382 then `return v0` at line 384.
 */
object VipInfoGetActiveFingerprint : Fingerprint(
    definingClass = "Lcom/xiaomi/fitness/membership/export/data/VipInfo;",
    name = "getActive",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_BOOLEAN,
            definingClass = "this",
            name = "active",
            type = "Z",
        ),
    ),
)

/**
 * Matches `MembershipHelperImpl.getVipInfo(Z, Continuation)Ljava/lang/Object;`
 * (`Lcom/xiaomi/fitness/membership/impl/MembershipHelperImpl;`, classes9, smali line 998).
 *
 * This is the single implementation of the membership gateway returning `VipInfo` to
 * every consumer. The method first returns its cached `vipInfo` field when `p1` (force
 * refresh) is set and the field is non-null, otherwise fetches the result from Xiaomi
 * and stores `VipInfoResult.membership` (nullable) on `this.vipInfo`. Returning a
 * synthetic active `VipInfo` at index 0 covers call paths where the server returns a
 * null `membership`, so consumers never short-circuit on `vipInfo == null`.
 *
 * Verified against `smali/classes9/com/xiaomi/fitness/membership/impl/MembershipHelperImpl.smali`
 * — `.method public getVipInfo(ZLkotlin/coroutines/Continuation;)Ljava/lang/Object;`,
 * `.registers 7` (4 locals + this/boolean/Continuation parameters); filter order:
 * `MembershipRequest.getVipInfo` call at line 1102, then `VipInfoResult.getMembership`
 * call at line 1116.
 */
object MembershipVipInfoFingerprint : Fingerprint(
    definingClass = "Lcom/xiaomi/fitness/membership/impl/MembershipHelperImpl;",
    name = "getVipInfo",
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Z", "Lkotlin/coroutines/Continuation;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/xiaomi/fitness/membership/api/MembershipRequest;",
            name = "getVipInfo",
            returnType = "Ljava/lang/Object;",
        ),
        methodCall(
            definingClass = "Lcom/xiaomi/fitness/membership/export/data/VipInfoResult;",
            name = "getMembership",
            returnType = "Lcom/xiaomi/fitness/membership/export/data/VipInfo;",
        ),
    ),
)
