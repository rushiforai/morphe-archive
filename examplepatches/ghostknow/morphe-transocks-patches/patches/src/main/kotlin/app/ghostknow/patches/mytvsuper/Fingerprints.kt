package app.ghostknow.patches.mytvsuper

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * UserSubscriptionManager.isFreeAdUser() — the single gateway for every ad decision.
 *
 * Returns BossUserAccount.getAdFree(), which the Boss API sets to true only for
 * paying subscribers. The return value flows into RemoteConfigAdManager.needCallAd():
 *
 *  - true  → user is ad-free (subscriber) → needCallAd returns false → all ads skipped
 *  - false → free user                    → needCallAd returns true  → ads shown
 *
 * Class and method names are not obfuscated (Kotlin manager class).
 *
 * Original body:
 *     sget-object v0, ...UserAccountHelper$Companion;
 *     invoke-virtual {v0}, ...getCurrentBossAccount()...
 *     move-result-object v0
 *     if-nez v0, :cond_0
 *     const/4 v0, 0x0
 *     return v0
 *     :cond_0
 *     invoke-virtual {v0}, ...BossUserAccount;->getAdFree()Z
 *     move-result v0
 *     return v0
 */
internal object IsFreeAdUserFingerprint : Fingerprint(
    definingClass = "Lcom/quickplay/tvbmytv/manager/UserSubscriptionManager;",
    name = "isFreeAdUser",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        string("getCurrentBossAccount"),
    ),
)
