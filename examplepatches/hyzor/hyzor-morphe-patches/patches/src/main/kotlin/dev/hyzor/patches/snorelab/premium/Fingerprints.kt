package dev.hyzor.patches.snorelab.premium

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * `jnd.<init>(Landroid/content/SharedPreferences;L…;)V` — `UserDataSharedPreferences`.
 *
 * The class is matched by the `remotePremiumActive` preference key, which only this class
 * references (the key is also the delegated property's name). The constructor signature pins
 * the `SharedPreferences` parameter, so the obfuscated class name (`jnd` in 2.34.0.8791,
 * `up.h` in 2.33.7) does not matter.
 */
object UserDataSharedPreferencesFingerprint : Fingerprint(
    classFingerprint = Fingerprint(strings = listOf("remotePremiumActive")),
    name = "<init>",
    parameters = listOf("Landroid/content/SharedPreferences;", "L"),
)

/**
 * `jnd.a()Lm87;` — `getRemotePremiumExpirationDate()`.
 *
 * The class has two no-argument reference-returning methods (`a()` for the expiry date and
 * `m()` for the preferences snapshot), so the accessor is pinned by its body: the expiry
 * getter is the one that reads the Kotlin property delegate (`…getValue(owner, property)`).
 * `m()` calls a static helper instead. The return type stays generic (`L`) because the date
 * class is obfuscated and moves between builds; the patch reads the real type from the match.
 */
object RemotePremiumExpirationGetterFingerprint : Fingerprint(
    classFingerprint = Fingerprint(strings = listOf("remotePremiumActive")),
    returnType = "L",
    parameters = emptyList(),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference
            reference is MethodReference && reference.name == "getValue"
        } == true
    },
)

/**
 * `kub.<init>(ZZZZZZLm87;Ljava/lang/String;Z)V` — the `SnoreLabPremiumStatus` data class.
 *
 * 2.34.0.8791 restructured the premium path. In 2.33.x the status was the merge done inside
 * `pl.c` (`BasePremiumRepository`), and the patch forced its two local inputs (`up.h.q()` for
 * `remotePremiumActive` and `mp.d.p(...)` for the expiry check). In 2.34.0 that getter no longer
 * exists as a method — R8 inlined `getRemotePremiumActive()` into its readers — and the merged
 * result is now published as this data class, which is the only object the premium surfaces
 * read (303 references, including direct reads of the individual fields).
 *
 * The class is located through its `toString()`, whose literal survives obfuscation:
 * `SnoreLabPremiumStatus(subscriptionPremium=…`. `toString` cannot be renamed, and the literal
 * is unique in the APK. Only the six booleans, the expiry date and the order id are pinned, so
 * the obfuscated class name and the date/string types can move between builds.
 *
 * The constructor is `(subscriptionPremium, subscriptionPremiumExpired, legacyPremium,
 * legacyExtraFeaturesSubscriptionPremium, legacyExtraFeaturesSubscriptionPremiumExpired,
 * firebaseSubscription, firebaseExpiryDate, subscriptionOrderId, freeTrialAvailable)`; the
 * app's own `isPremium` flags (`c()`/`b()`/`j`) are derived from the first, third, fourth and
 * sixth arguments inside the constructor body.
 */
object PremiumStatusConstructorFingerprint : Fingerprint(
    classFingerprint = Fingerprint(
        name = "toString",
        strings = listOf("SnoreLabPremiumStatus(subscriptionPremium="),
    ),
    name = "<init>",
    parameters = listOf("Z", "Z", "Z", "Z", "Z", "Z", "L", "L", "Z"),
)
