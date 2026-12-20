package app.ghostknow.patches.flyfish

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * com.backcn.ss.cache.g.d(Context) — the single reader of the "MEMBER_TYPE"
 * SharedPreferences key.
 *
 * Every client-side VIP gate reads the member type through this method: the main
 * screen member label / expiry, the connect-line pool choice in a0() (VIP 4/6 use
 * the high-speed pool, anything else the free pool) and the ad/subscription prompt
 * logic. The stored default is "2" (Normal member); 4 and 6 are the high-speed
 * (VIP) member types. Forcing this reader to 6 makes the app treat the account as
 * a high-speed member everywhere.
 *
 * Original body:
 *     const-string v0, "MEMBER_TYPE"
 *     const-string v1, "2"
 *     invoke-static {p0, v0, v1}, Lh0/j;->c(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
 *     move-result-object p0
 *     invoke-static {p0}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I
 *     move-result p0
 *     return p0
 */
internal object CacheMemberTypeFingerprint : Fingerprint(
    definingClass = "Lcom/backcn/ss/cache/g;",
    name = "d",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        string("MEMBER_TYPE"),
    ),
)

/**
 * UserInfoData.getMemberType() — the API model getter of the /asset/v1/u-property
 * response.
 *
 * MainActivity.onSuccess writes this value (getMemberType().intValue()) into the
 * in-memory member-type field and back into SharedPreferences on every asset
 * refresh. Without forcing it, a "Normal member" (2) server response would undo the
 * forced VIP on the next launch even though the cache reader is patched.
 *
 * Original body:
 *     iget-object v0, p0, ...->memberType:Ljava/lang/Integer;
 *     return-object v0
 */
internal object UserInfoMemberTypeFingerprint : Fingerprint(
    definingClass = "Lcom/backcn/ss/api2/response/UserInfoData;",
    name = "getMemberType",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/lang/Integer;",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            name = "memberType",
            type = "Ljava/lang/Integer;",
        ),
    ),
)

/**
 * MainActivity.f0() — the fallback run when the backend is unreachable (a0()).
 *
 * When the cached member id is 0 it downgrades the in-memory member type to 2
 * (Normal) and re-renders the screen, undoing the forced VIP. Pre-setting the
 * member id makes the `if (memberId == 0)` block a no-op so the member type stays
 * at the forced VIP value.
 *
 * Original body (abridged):
 *     const/4 v0, 0x0
 *     iput v0, p0, ...->m:I
 *     iget-object v1, p0, ...->b:...ButtonSwitchView;
 *     invoke-virtual {v1, v0}, ...->setStatus(I)V
 *     iget-wide v0, p0, ...->v:J
 *     const-wide/16 v2, 0x0
 *     cmp-long v0, v0, v2
 *     if-nez v0, :cond_0
 *     const-wide/32 v2, 0x188694
 *     iput-wide v2, p0, ...->v:J
 *     const/4 v4, 0x2
 *     iput v4, p0, ...->w:I
 *     ...j0(1607316L, 2, currentTimeMillis())
 *     :cond_0
 *     return-void
 */
internal object MemberTypeDefaultFingerprint : Fingerprint(
    definingClass = "Lcom/backcn/ss/ui/activity/MainActivity;",
    name = "f0",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL, AccessFlags.SYNTHETIC),
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IPUT,
            name = "w",
            type = "I",
        ),
    ),
)

/**
 * MainActivity.V() — decides, when the connect button is pressed while disconnected,
 * whether to show the AdSubsFragment "watch ad / subscribe" dialog (true) or to
 * connect directly (false).
 *
 * Forcing false makes the connect button always connect straight away, skipping the
 * ad prompt dialog entirely.
 *
 * Original body (starts with):
 *     iget-object v0, p0, ...->D:Lcom/backcn/ss/api2/response/AdStrategy;
 *     ...
 */
internal object ShowAdSubsPromptFingerprint : Fingerprint(
    definingClass = "Lcom/backcn/ss/ui/activity/MainActivity;",
    name = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            name = "D",
            type = "Lcom/backcn/ss/api2/response/AdStrategy;",
        ),
    ),
)

/**
 * MainActivity.d() — the f0.a callback fired by the AdSubsFragment / AdExitFragment
 * "watch ad" button.
 *
 * It loads a Google RewardedAd (unit ca-app-pub-5458417846516586/9372745411) and,
 * when the ad loads, shows it; on reward (or on load failure) the inner callback
 * MainActivity$b.c() runs the post-ad continuation: reset the busy flag, hide the
 * loading indicator, set the connecting status and call Y(C) to actually connect.
 *
 * Original body (includes):
 *     const/4 v0, 0x1
 *     iput-boolean v0, p0, ...->o:Z
 *     iget-object v0, p0, ...->l:Landroid/widget/LinearLayout;
 *     const/4 v1, 0x0
 *     invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
 *     ...
 *     const-string v2, "ca-app-pub-5458417846516586/9372745411"
 *     invoke-static {p0, v2, v0, v1}, Lcom/google/android/gms/ads/rewarded/RewardedAd;->load(...)V
 *     return-void
 */
internal object ShowRewardedAdFingerprint : Fingerprint(
    definingClass = "Lcom/backcn/ss/ui/activity/MainActivity;",
    name = "d",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string("ca-app-pub-5458417846516586/9372745411"),
    ),
)
