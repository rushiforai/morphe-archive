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
 * AppCache.isVip() — the boxed java.lang.Boolean reader of the in-memory VIP cache.
 *
 * Since 4.4.6 the app caches the VIP flag in AppCache.isVip:Ljava/lang/Boolean;,
 * written by UserRepository from GetMiscInfoResponse.expired / LoginResponse.expired
 * and read back through this method. Newer UI gates read through it instead of
 * AppPreferences.isVip():
 *
 *  - RouterProxyControlFragment.showRouterIsNotVipDialog (路由器控制页 "非VIP" 弹窗)
 *  - LineItem.dealItemSelect (线路选择弹窗)
 *  - ConnectAction.dealSelectLine (auto-VIP line toast)
 *  - ConnectionLogManager (isVIP log field)
 *
 * The cache itself may hold FALSE even for patched accounts, so the reader is
 * forced to Boolean.TRUE directly.
 *
 * Original body (starts with):
 *     iget-object v0, p0, ...->isVip:Ljava/lang/Boolean;
 *     if-nez v0, :cond_0
 *     ...
 */
internal object AppCacheIsVipFingerprint : Fingerprint(
    definingClass = "Lcom/transocks/common/cache/AppCache;",
    name = "isVip",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Boolean;",
    parameters = listOf(),
)

/**
 * GetMiscInfoResponse.getExpired() — the api/1/app/user/miscinfo model getter.
 *
 * The UI compares the result against Boolean.FALSE directly (not through
 * AppCache/AppPreferences), e.g. AccountFragment and RouterProxyControlFragment
 * render "已過期" vs "将于 xxx 到期" from it, and UserRepository writes
 * AppCache.setVip(expired == false) from it. Forcing FALSE (not expired) makes
 * every direct consumer render the account as VIP.
 *
 * Original body:
 *     iget-object v0, p0, ...->expired:Ljava/lang/Boolean;
 *     return-object v0
 */
internal object GetMiscInfoExpiredFingerprint : Fingerprint(
    definingClass = "Lcom/transocks/common/repo/model/GetMiscInfoResponse;",
    name = "getExpired",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Boolean;",
    parameters = listOf(),
)

/**
 * LoginResponse.getExpired() — the login/refresh response getter, a plain boolean.
 * UserRepository.saveAndUpdateAccount() writes AppCache.setVip(!getExpired()),
 * so forcing FALSE persists TRUE into the cache on every login/refresh.
 *
 * Original body:
 *     iget-boolean v0, p0, ...->expired:Z
 *     return v0
 */
internal object LoginResponseExpiredFingerprint : Fingerprint(
    definingClass = "Lcom/transocks/common/repo/model/LoginResponse;",
    name = "getExpired",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(),
)

/**
 * LoginResponse.isVip() — computed as !expired in the same model.
 * EmailLoginFragment / PhoneCodeLoginFragment use it after login to render the
 * selected line info. Kept consistent with the forced getExpired() == false.
 *
 * Original body:
 *     iget-boolean v0, p0, ...->expired:Z
 *     xor-int/lit8 v0, v0, 0x1
 *     return v0
 */
internal object LoginResponseIsVipFingerprint : Fingerprint(
    definingClass = "Lcom/transocks/common/repo/model/LoginResponse;",
    name = "isVip",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(),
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
