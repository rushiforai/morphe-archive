package app.template.patches.wps

import app.morphe.patcher.Fingerprint

// ============================================================================
// WPS Office 26.12.1 (b1661) - privilege gate targets
//
// WPS is *not* obfuscated in this area: the class and method names below are
// stable, readable symbols taken from the stock 26.12.1 APK. They are pinned
// by `COMPATIBILITY_WPS_OFFICE`, so exact-name fingerprints are correct here -
// a fuzzy match would be less safe, not more.
//
// The whole premium system funnels through three layers:
//
//   cn.wps.moffice.main.thirdpayshell.PrivilegeUtil      (thin facade)
//     -> IPrivilegeAssembly / PrivilegeAssembly          (public service, 1.7k call sites)
//          -> cn.wps.kprivilege.impl.KPrivilege           (cache + server protocol)
//
//   cn.wps.moffice.privilege.EnVasPrivilegeUtil          (pay sheet / upgrade UI)
//     -> cn.wps.moffice.KEnVasAssembly                   (pay entry points)
//
// Every boolean reader in those layers is fingerprinted below. Nothing here
// touches the network or the cache objects themselves, so a mistaken patch can
// only produce a wrong *answer*, never a corrupted cache or a failed sign-in.
// ============================================================================

internal const val WPS_PRIVILEGE_ASSEMBLY =
    "Lcn/wpsx/module/communication/vas/service/impl/PrivilegeAssembly;"

internal const val WPS_ENVAS_PRIVILEGE_UTIL = "Lcn/wps/moffice/privilege/EnVasPrivilegeUtil;"

internal const val WPS_KENVAS_ASSEMBLY = "Lcn/wps/moffice/KEnVasAssembly;"

internal const val WPS_MOFFICE_DELEGATE_IMPL = "Lcn/wps/moffice/MofficeDelegateImpl;"

internal const val WPS_SIGNATURE_UTILS = "Lcn/wps/moffice/firebase/SignatureUtils;"

internal const val WPS_CONSUME_PRIVILEGE =
    "Lcn/wpsx/module/communication/vas/bean/ConsumePrivilege;"

internal const val WPS_SUCCESS_RESPONSE =
    "Lcn/wps/moffice/vas/privilege/request/SuccessResponse;"

internal const val WPS_PRIVILEGE_CONTEXT = "Lcn/wps/moffice/vas/privilege/request/VasContext;"

/**
 * `PrivilegeAssembly.checkFromCache(String)Z`
 *
 * The single synchronous "do I own this privilege" shortcut. Every caller that
 * asks without an Activity (ad gate, font/template gates, `ADUtil.j`) lands
 * here. In stock it just calls `KPrivilege.i(..., ex=false)` and looks the id up
 * in the returned map.
 */
internal object WpsCheckFromCacheFingerprint : Fingerprint(
    definingClass = WPS_PRIVILEGE_ASSEMBLY,
    name = "checkFromCache",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
)

/** `PrivilegeAssembly.getAllMemberList()Ljava/util/ArrayList;` - SKU list behind every member badge. */
internal object WpsMemberListFingerprint : Fingerprint(
    definingClass = WPS_PRIVILEGE_ASSEMBLY,
    name = "getAllMemberList",
    returnType = "Ljava/util/ArrayList;",
    parameters = emptyList(),
)

/** `PrivilegeAssembly.getMemberLevel()Ljava/lang/String;` - highest rank from `MEMBER_LEVEL_RANK`. */
internal object WpsMemberLevelFingerprint : Fingerprint(
    definingClass = WPS_PRIVILEGE_ASSEMBLY,
    name = "getMemberLevel",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

internal object WpsBasicVipFingerprint : Fingerprint(
    definingClass = WPS_PRIVILEGE_ASSEMBLY,
    name = "isBasicVip",
    returnType = "Z",
    parameters = emptyList(),
)

internal object WpsSeniorVipFingerprint : Fingerprint(
    definingClass = WPS_PRIVILEGE_ASSEMBLY,
    name = "isSeniorVip",
    returnType = "Z",
    parameters = emptyList(),
)

internal object WpsVipAiFingerprint : Fingerprint(
    definingClass = WPS_PRIVILEGE_ASSEMBLY,
    name = "isVipAi",
    returnType = "Z",
    parameters = emptyList(),
)

/** `EnVasPrivilegeUtil.f()Z` - "is Premium" in build 1661. */
internal object WpsEnVasPremiumFingerprint : Fingerprint(
    definingClass = WPS_ENVAS_PRIVILEGE_UTIL,
    name = "f",
    returnType = "Z",
    parameters = emptyList(),
)

/** `EnVasPrivilegeUtil.h()Z` - "is Pro or Premium" in build 1661. */
internal object WpsEnVasProFingerprint : Fingerprint(
    definingClass = WPS_ENVAS_PRIVILEGE_UTIL,
    name = "h",
    returnType = "Z",
    parameters = emptyList(),
)

/** `EnVasPrivilegeUtil.g(String)Z` - "does this privilege pack apply to me" in build 1661. */
internal object WpsEnVasPackFingerprint : Fingerprint(
    definingClass = WPS_ENVAS_PRIVILEGE_UTIL,
    name = "g",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
)

/** `KEnVasAssembly.isPremiumVipMember()Z`. */
internal object WpsKEnVasPremiumFingerprint : Fingerprint(
    definingClass = WPS_KENVAS_ASSEMBLY,
    name = "isPremiumVipMember",
    returnType = "Z",
    parameters = emptyList(),
)

/** `KEnVasAssembly.isProVipMember()Z`. */
internal object WpsKEnVasProFingerprint : Fingerprint(
    definingClass = WPS_KENVAS_ASSEMBLY,
    name = "isProVipMember",
    returnType = "Z",
    parameters = emptyList(),
)

/** `KEnVasAssembly.hasPremiumVipPrivilege()Z`. */
internal object WpsKEnVasHasPremiumFingerprint : Fingerprint(
    definingClass = WPS_KENVAS_ASSEMBLY,
    name = "hasPremiumVipPrivilege",
    returnType = "Z",
    parameters = emptyList(),
)

/**
 * `MofficeDelegateImpl.isAdPrivilege()Z` - the host-side "ads are disabled" flag
 * the ad-free privilege check ends up in. `ADUtil.j("ads_free_i18n")` reads the
 * same id, so this is the second half of the client ad gate.
 */
internal object WpsAdPrivilegeFingerprint : Fingerprint(
    definingClass = WPS_MOFFICE_DELEGATE_IMPL,
    name = "isAdPrivilege",
    returnType = "Z",
    parameters = emptyList(),
)

/**
 * `SignatureUtils.a(Context)Z` - compares the APK certificate MD5 against a
 * string built from two resources. Only `FbAnalyticsWithGP$1` consumes it, so
 * this is cosmetic (analytics flavour), not a functional gate.
 */
internal object WpsSignatureUtilsFingerprint : Fingerprint(
    definingClass = WPS_SIGNATURE_UTILS,
    name = "a",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)

// ============================================================================
// Optional parity gates (added for the three default-off toggles)
//
// These mirror what the third-party ghost mod touches, but each one is a
// separate opt-in switch and each is written against the stock contract:
// nothing here fabricates state outside the method it replaces.
// ============================================================================

/**
 * `PrivilegeInterceptor.a(InterceptorChain, Continuation)Object`
 *
 * The newer VAS interceptor. Stock validates the privilegeId, resolves
 * `IPrivilegeAssembly` through ServiceManager and suspends on
 * `assembly.check(activity, id, callback)`, turning every failure into a
 * `FailResponse`. Replaced (optionally) with a `SuccessResponse`.
 */
internal object WpsPrivilegeInterceptorFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/vas/privilege/biz/interceptor/PrivilegeInterceptor;",
    name = "a",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Lcn/wps/moffice/vas/privilege/intercept/InterceptorChain;",
        "Lkotlin/coroutines/Continuation;",
    ),
)

/**
 * Scan editor's callback-based membership bridge. The editor save/export
 * coroutine awaits this membership result; if the entitlement service is
 * missing, stock can return without invoking either callback and leave it
 * suspended. This is a scan-specific callback gate, not an export rewrite.
 */
internal object WpsScanPrivilegeCallbackFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/main/scan/bridge/PluginGlobalImpl;",
    name = "j",
    returnType = "V",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Ljava/lang/String;",
        "Ljava/lang/Runnable;",
        "Ljava/lang/Runnable;",
    ),
)

/**
 * Scan premium-effect checkEx coroutine used by EditorPayHelper, including the
 * `remove_handwriting` effect. This is distinct from PluginGlobalImpl.j: it
 * suspends on IPrivilegeAssembly.checkEx and may never receive either callback.
 */
internal object WpsScanPrivilegeWithTrailFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/scan/a/common/MemberHelper\$Companion;",
    name = "c",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Ljava/lang/String;",
        "Lkotlin/coroutines/jvm/internal/ContinuationImpl;",
    ),
)

/**
 * The `pe4.run()` body that builds the PDF shop's "already owned" dialog in
 * build 1661. It is anchored by its exact analytics label as well as its owner.
 */
internal object WpsOwnedPrivilegeDialogFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    custom = { method, _ ->
        method.definingClass == "Lpe4;" && method.name == "run" &&
            method.hasExactString("owned_privilege_dialog")
    },
)

/**
 * `ADUtil.l()Z` - the remote ad gate. Stock returns the negation of the
 * `a_online_a` server toggle, so `true` means "do not request ads"; visitor
 * mode, S2S request building and the ad pre-check all skip on `true`.
 */
internal object WpsAdOnlineGateFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/common/ADUtil;",
    name = "l",
    returnType = "Z",
    parameters = emptyList(),
)

/**
 * The final cloud entitlement callback for the home-page "Compress & Share"
 * flow. On denial, stock opens a WPS Pro+ sheet through
 * `RoamingTipsUtil.d(..., "android_vip_cloud_batch", ...)`. The success callback
 * continues the existing compression/share pipeline via `CompressFileCallback.f()`.
 * Keep this narrowly scoped to this callback; it is not a global VAS bypass.
 */
internal object WpsCompressedSharePrivilegeFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/main/file/compress/view/CompressedBatchSharingView\$2;",
    name = "noHasPrivilege",
    returnType = "V",
    parameters = listOf("I"),
)

// ============================================================================
// The tool-page upsell banner ("Upgrade to WPS Membership" / storage & export
// limit banners).
//
// This is NOT a premium gate and it is NOT what bypassAsyncPrivilegeChecks was
// trying to reach. The path was first reviewed on 26.11.2 and rechecked on 26.12.1:
//
//   UpgradeOrExpandTipsBarProcessor.e(Bundle, CheckShowCallback)  225 units
//     -> UpgradeOrExpandTipsBarMatcher.a(UpgradeType, String)Z    (called once,
//        from this method only)
//          -> FileOutLimitUpgradeTipBarStrategy / SpaceUpgradeTipBarStrategy
//             = cloud-commerce upsells driven by export-size limits and
//               server-configured storage thresholds.
//
// Nothing on that path consults a privilege id, a VIP flag or a member level,
// which is why no amount of premium patching ever removed the banner.
//
// The method already has the exact "do not show this" path we want: when the
// account check fails it calls CheckShowCallback.onResult(false) and returns.
// Replacing the body with that same early return removes the banner, keeps the
// callback contract intact, touches no coroutine and leaves the upsell logic
// untouched for every other caller.
// ============================================================================

internal const val WPS_UPGRADE_TIPS_BAR_PROCESSOR =
    "Lcn/wps/moffice/common/upgradetipsbar/UpgradeOrExpandTipsBarProcessor;"

internal object WpsUpgradeTipsBarFingerprint : Fingerprint(
    definingClass = WPS_UPGRADE_TIPS_BAR_PROCESSOR,
    name = "e",
    returnType = "V",
    parameters = listOf(
        "Landroid/os/Bundle;",
        "Lcn/wps/moffice/common/tooltip/CheckShowCallback;",
    ),
)
