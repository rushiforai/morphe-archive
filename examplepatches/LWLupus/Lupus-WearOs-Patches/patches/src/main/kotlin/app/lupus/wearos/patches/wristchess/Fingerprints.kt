package app.lupus.wearos.patches.wristchess

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/**
 * Matches the RevenueCat helper that decides whether the "pro" entitlement is active.
 *
 * Compiled form (R8 renamed the class and method):
 *
 * ```smali
 * .method public static d(Lv61;)Z
 *     iget-object p0, p0, Lv61;->c:Lqr1;
 *     const-string v0, "pro"
 *     iget-object p0, p0, Lqr1;->a:Ljava/util/LinkedHashMap;
 *     invoke-virtual {p0, v0}, Ljava/util/LinkedHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;
 *     move-result-object p0
 *     check-cast p0, Lnr1;
 *     if-eqz p0, :cond_0
 *     iget-boolean p0, p0, Lnr1;->a:Z
 *     goto :goto_0
 *     :cond_0
 *     const/4 p0, 0x0
 *     :goto_0
 *     return p0
 * .end method
 * ```
 *
 * The class and method names are obfuscated and change between releases, so the fingerprint
 * anchors on the "pro" entitlement lookup instead of on the class name.
 */
object IsProFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("L"),
    filters = listOf(
        string("pro"),
        methodCall(
            definingClass = "Ljava/util/LinkedHashMap;",
            name = "get",
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        opcode(Opcode.CHECK_CAST, MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        opcode(Opcode.IGET_BOOLEAN, MatchAfterImmediately()),
    ),
)
