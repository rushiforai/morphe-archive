package arpit.morphe.patches.lyfta.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * Matches the local access-state getter (`com.lyfta.util.helpers.Utils.localAccessState`
 * in the 1.599 reference, R8-renamed to `Lvad;->t0()Ljava/lang/String;` in 1.628).
 *
 * The method reads the persisted `"SUBSCRIPTION"` SharedPreferences key (default `null`)
 * and returns it. Every premium gate funnels through this getter: the boolean helpers
 * (`Lvad;->l0()` and `Lz46;->x(Lvad;Ljava/lang/String;)Z`) and the direct callers compare
 * its result with the app's own `SUBSCRIPTION_PREMIUM` value `"premium"`.
 *
 * Verified against `analysis/lyfta/smali/classes/vad.smali:6430-6444`:
 *
 * ```smali
 * .method public static t0()Ljava/lang/String;
 *     .registers 3
 *     sget-object v0, Lvdb;->Companion:Lvdb$a;
 *     const-string v1, "SUBSCRIPTION"
 *     const/4 v2, 0x0
 *     invoke-static {v0, v1, v2}, Lz46;->g(Lvdb$a;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
 *     move-result-object v0
 *     return-object v0
 * .end method
 * ```
 *
 * No obfuscated class or method name is referenced. The SharedPreferences key
 * `"SUBSCRIPTION"` is persisted app data, the exact `public static ()Ljava/lang/String;`
 * signature narrows the candidates, and the ordered filters match the `const-string`
 * followed by the `return-object`. Across all three DEX files in 1.628 this is the only
 * `public static ()Ljava/lang/String;` method containing `"SUBSCRIPTION"`; the other
 * occurrences live in `vad.H0(Ljava/lang/String;)V` (setter), `vad.i()V` (logout clear)
 * and `rc9.c(...)V` (paywall helper).
 */
object LocalAccessStateFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = emptyList(),
    filters = listOf(
        string("SUBSCRIPTION"),
        opcode(Opcode.RETURN_OBJECT),
    ),
)
