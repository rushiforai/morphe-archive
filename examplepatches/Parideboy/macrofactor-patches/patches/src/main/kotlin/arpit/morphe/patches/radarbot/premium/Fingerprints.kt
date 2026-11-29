package arpit.morphe.patches.radarbot.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * Matches the premium getter, `br.w.h()Z` in 9.35.9:
 *
 * ```
 * sget-object v0, Lbr/w;->r:[Z      // licence flag array
 * const/4 v1, 0x1                   // premium index
 * aget-boolean v2, v0, v1
 * if-nez v2, :cond_1
 * const/4 v2, 0x2                   // second premium index
 * aget-boolean v0, v0, v2
 * const/4 v3, 0x5
 * ...
 * ```
 *
 * `r[1]` / `r[2]` are the two premium slots filled from the licence and RevenueCat state.
 * Pinned by shape (`[Z` static read + literals 1/2/5 in a no-arg boolean getter) so a
 * rename cannot silently patch the wrong method; `0x5` is what separates this getter from
 * the neighbouring `j()Z` in the same class.
 */
object PremiumGetterFingerprint : Fingerprint(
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
