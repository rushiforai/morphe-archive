package dev.hyzor.patches.snorelab.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import dev.hyzor.patches.shared.signature.spoofCertificateHeaderPatch
import dev.hyzor.patches.snorelab.shared.Constants.SNORELAB

/**
 * SnoreLab keeps the "is this account premium" decision on the device. Up to 2.33.7 the patch
 * forced the two local inputs of the premium repository (`up.h.q()` → `remotePremiumActive`
 * true, and the expiry check in `mp.d` → true), and the merge in `pl.c` produced `Premium`.
 *
 * 2.34.0.8791 kept the same inputs but changed the shape:
 *
 * - `getRemotePremiumActive()` is gone: R8 inlined the delegated property into its readers, so
 *   there is no `()Z` method left to override. The value is now read from the
 *   `remotePremiumActive` preference directly, through the property delegate.
 * - The local cross-platform source (`utb`) still combines that flag with
 *   `remotePremiumExpirationDate` (`jnd.a()`), and the merged status is published as the
 *   `SnoreLabPremiumStatus` data class, whose fields the UI reads directly (303 references).
 * - The subscription row asks the injected premium source for `isFree` (`lg9.a()`, the
 *   inversion of `lg9.d()`), so a source that keeps reporting "free" opens the paywall even
 *   when the status object says premium.
 *
 * The patch therefore forces all three layers, so every reader agrees:
 *
 * 1. `UserDataSharedPreferences.<init>` stores `remotePremiumActive = true`, the flag the
 *    local source reads. (A getter hook is no longer available; writing the preference is the
 *    equivalent of the server having sent the flag.)
 * 2. `getRemotePremiumExpirationDate()` returns "now + 10 years", so the expiry half of the
 *    local source is satisfied without depending on a server-provided date.
 * 3. Every `SnoreLabPremiumStatus` instance is constructed with `subscriptionPremium`,
 *    `legacyPremium`, `legacyExtraFeaturesSubscriptionPremium` and `firebaseSubscription` set,
 *    and both `…Expired` flags cleared, so the fields and the derived getters (`a()`, `b()`,
 *    `c()`) used by the UI all agree.
 *
 * This only changes the client-side decision. Anything that authenticates against SnoreLab's
 * backend still needs a real account, and Play Billing is untouched.
 */
@Suppress("unused")
val enablePremiumPatch = patch(
    name = "Enable Premium",
    description = "Enables app features locked behind the subscription paywall.",
    default = true,
) {
    compatibleWith(SNORELAB)
    dependsOn(spoofCertificateHeaderPatch)

    execute {
        // 1. Persist the cross-platform "premium active" flag. The constructor receives the
        // SharedPreferences as its first parameter; `p1` maps to it directly.
        UserDataSharedPreferencesFingerprint.method.addInstructions(
            0,
            """
                move-object/from16 v0, p1
                invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
                move-result-object v0
                const-string v1, "remotePremiumActive"
                const/4 v2, 0x1
                invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
                invoke-interface {v0}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
            """.trimIndent(),
        )

        // 2. Return a far-future expiry date. The date class is obfuscated, so its "now" and
        // "add" helpers are resolved by shape (`()Ldate;` static, `(J)Ldate;` instance) and the
        // smali is built from the names that resolved. Ten years in days is inside the range of
        // every plus* unit these helpers can be, including plusYears.
        val expiryGetter = RemotePremiumExpirationGetterFingerprint.method
        val dateType = expiryGetter.returnType
        val dateClass = classDefBy(dateType)

        val nowMethods = dateClass.methods.filter { method ->
            method.implementation != null &&
                method.parameterTypes.isEmpty() &&
                method.returnType == dateType &&
                AccessFlags.STATIC.isSet(method.accessFlags)
        }
        if (nowMethods.size != 1) {
            throw PatchException(
                "SnoreLab: expected exactly one static no-argument \"now\" method in the " +
                    "premium expiration date class $dateType but found ${nowMethods.size}. " +
                    "Re-resolve RemotePremiumExpirationGetterFingerprint against the current " +
                    "APK.",
            )
        }
        val nowMethod: Method = nowMethods.single()
        // The date class retains more than one `(J)Ldate;` "plus" helper (2.34.0.8791 keeps
        // plus-days and a plus-in-larger-units variant). Any of them moves the value into the
        // future for a positive argument, so the first is used; a build that kept a `minus*`
        // helper instead would have to be re-checked here.
        val addMethod = dateClass.methods.firstOrNull { method ->
            method.implementation != null &&
                method.parameterTypes.map { it.toString() } == listOf("J") &&
                method.returnType == dateType &&
                !AccessFlags.STATIC.isSet(method.accessFlags)
        } ?: throw PatchException(
            "SnoreLab: the premium expiration date class $dateType has no `(J)L…;` add " +
                "helper. Re-resolve RemotePremiumExpirationGetterFingerprint against the " +
                "current APK.",
        )

        expiryGetter.addInstructions(
            0,
            """
                invoke-static {}, $dateType->${nowMethod.name}()$dateType
                move-result-object v0
                const-wide v1, 0xe42L
                invoke-virtual {v0, v1, v2}, $dateType->${addMethod.name}(J)$dateType
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )

        // 3. Force the merged premium status. p0 is `this`; p1…p6 are the six premium/expiry
        // flags, p7 the expiry date, p8 the order id and p9 `freeTrialAvailable`. Rewriting them
        // here keeps the rest of the constructor (the field stores and the derived `isPremium`
        // flag) intact.
        PremiumStatusConstructorFingerprint.method.addInstructions(
            0,
            """
                const/4 p1, 0x1
                const/4 p2, 0x0
                const/4 p3, 0x1
                const/4 p4, 0x1
                const/4 p5, 0x0
                const/4 p6, 0x1
            """.trimIndent(),
        )
    }
}
