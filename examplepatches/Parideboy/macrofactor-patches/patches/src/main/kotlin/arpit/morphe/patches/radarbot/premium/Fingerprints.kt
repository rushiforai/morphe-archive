package arpit.morphe.patches.radarbot.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * Premium is decided by TWO getters over the same licence array `br.w.r[Z]` in 9.35.9, and
 * the app uses both: `h()` 10 times, `j()` 12 times. Patching one leaves the other gate shut,
 * which looks exactly like "no premium" in the UI.
 *
 * ```
 * .method public static h()Z            // r[1] || r[2]
 *   sget-object v0, Lbr/w;->r:[Z
 *   const/4 v1, 0x1
 *   aget-boolean v2, v0, v1
 *   if-nez v2, :cond_1
 *   const/4 v2, 0x2
 *   aget-boolean v0, v0, v2
 *   const/4 v3, 0x5
 *
 * .method public static j()Z            // any r[i] true
 *   sget-object v0, Lbr/w;->r:[Z
 *   const/4 v5, 0x2
 *   array-length v1, v0
 *   ...
 *   const/4 v5, 0x6
 * ```
 *
 * Filters pin the shape, not the name: an `sget-object` of a boolean array in a no-arg
 * static boolean getter, disambiguated by a literal only that getter uses (`0x5` for `h`,
 * `0x6` for `j`) — so a rename cannot make the patch hit the wrong method.
 */
object PremiumFlagsFingerprint : Fingerprint(
    definingClass = "Lbr/w;",
    name = "h",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT),
        literal(0x2),
        literal(0x5),
    ),
)

/** Second premium getter, `j()Z` = "any licence flag set". See [PremiumFlagsFingerprint]. */
object PremiumAnyFlagFingerprint : Fingerprint(
    definingClass = "Lbr/w;",
    name = "j",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT),
        literal(0x6),
    ),
)
