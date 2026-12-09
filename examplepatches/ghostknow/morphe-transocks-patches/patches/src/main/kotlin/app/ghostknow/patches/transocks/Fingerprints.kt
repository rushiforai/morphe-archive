package app.ghostknow.patches.transocks

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * AppPreferences.isVip() — the single reader of the "isVip" SharedPreferences key.
 *
 * Class and method names are not obfuscated (Kotlin preferences class). Every ad gate,
 * the isNeedUseAdLogic AtomicBoolean and all UI visibility checks read through this
 * one method. Forcing it to return true disables all client-side ad logic permanently.
 *
 * Original body:
 *     const-string v0, "isVip"
 *     const/4 v1, 0x0
 *     invoke-virtual {p0, v0, v1}, ...->getPrefBoolean(Ljava/lang/String;Z)Z
 *     move-result v0
 *     return v0
 */
internal object IsVipFingerprint : Fingerprint(
    definingClass = "Lcom/transocks/common/preferences/AppPreferences;",
    name = "isVip",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        string("isVip"),
    ),
)

/**
 * HomeFragment.checkIsNeedShowConnectAd(onAdStatus) — displays a full-screen
 * interstitial ad after connecting to a free line, then calls onAdStatus(DISMISSED)
 * when the user closes it.
 *
 * The same callback (onAdStatus) triggers reportInviteAccelerationSuccess(), which
 * POSTs to api/1/app/invite/accelerate and credits the account with free hours.
 *
 * Class and method names are not obfuscated (Kotlin interface method in HomeFragment).
 *
 * Original body (single line):
 *     invoke-static {p0, p1}, ConnectAction$DefaultImpls;->checkIsNeedShowConnectAd(...)V
 */
internal object SkipConnectAdFingerprint : Fingerprint(
    definingClass = "Lcom/fobwifi/transocks/ui/home/home/HomeFragment;",
    name = "checkIsNeedShowConnectAd",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Lkotlin/jvm/functions/Function1;"),
)
