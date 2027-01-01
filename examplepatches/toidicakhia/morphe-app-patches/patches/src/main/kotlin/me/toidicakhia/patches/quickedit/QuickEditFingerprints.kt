package me.toidicakhia.patches.quickedit

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/**
 * BannerPlayer.f(Activity, ViewGroup) creates the mobile-sdk AdView and
 * attaches it to the ad strip. Every banner slot (editor bottom bar, file
 * list, dialogs) goes through this method, so returning before the AdView is
 * built removes the banners without leaving an empty strip behind.
 */
val QuickEditBannerPlayerFingerprint = Fingerprint(
    definingClass = "LrG;",
    name = "f",
    parameters = listOf("Landroid/app/Activity;", "Landroid/view/ViewGroup;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    strings = listOf("ca-app-pub-3310607650977424/3849459878"),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let { reference ->
                reference.definingClass == "Lcom/google/android/libraries/ads/mobile/sdk/banner/AdView;" &&
                    reference.name == "<init>"
            } == true
        } == true
    },
)

/**
 * WQ.d(Context, boolean) requests the native ad (unit 9901515299).
 */
val QuickEditNativeAdLoadFingerprint = Fingerprint(definingClass = "LWQ;", name = "d",
    parameters = listOf("Landroid/content/Context;", "Z"), returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    strings = listOf("ca-app-pub-3310607650977424/9901515299"))

/**
 * WQ.e(Context, boolean) builds the anchor/rect mobile-sdk AdView (unit
 * 3636745455).
 */
val QuickEditRectAdLoadFingerprint = Fingerprint(
    definingClass = "LWQ;",
    name = "e",
    parameters = listOf("Landroid/content/Context;", "Z"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    strings = listOf("ca-app-pub-3310607650977424/3636745455"),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let { reference ->
                reference.definingClass == "Lcom/google/android/libraries/ads/mobile/sdk/banner/AdView;" &&
                    reference.name == "<init>"
            } == true
        } == true
    },
)

/**
 * WQ.b(MainActivity) shows the exit-confirm ad dialog (DialogC0744Xu).
 */
val QuickEditNativeAdDialogFingerprint = Fingerprint(
    definingClass = "LWQ;",
    name = "b",
    parameters = listOf("Lcom/rhmsoft/edit/activity/MainActivity;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? TypeReference)?.type == "LXu;"
        } == true
    },
)

/**
 * WQ.c(MainActivity) picks native versus rect ads using nativeRatioV2 and
 * starts the request when cooldown allows.
 */
val QuickEditNativeAdSelectorFingerprint = Fingerprint(definingClass = "LWQ;", name = "c",
    parameters = listOf("Lcom/rhmsoft/edit/activity/MainActivity;"), returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL), strings = listOf("nativeRatioV2"))

/**
 * lM.a() preloads the AppOpenAd (unit 8554052958).
 */
val QuickEditAppOpenAdPreloadFingerprint = Fingerprint(definingClass = "LlM;", name = "a", parameters = emptyList(),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    strings = listOf("ca-app-pub-3310607650977424/8554052958"))

/**
 * lM.b(Activity) shows the loaded AppOpenAd, or triggers the preload when
 * no ad is ready.
 */
val QuickEditAppOpenAdShowFingerprint = Fingerprint(
    definingClass = "LlM;",
    name = "b",
    parameters = listOf("Landroid/app/Activity;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let { reference ->
                reference.definingClass == "LlM;" && reference.name == "a"
            } == true
        } == true
    },
)

/**
 * NF.a(Context) preloads the interstitial ad (unit 4669296538) shown after a
 * save or when leaving the editor.
 */
val QuickEditInterstitialAdLoadFingerprint = Fingerprint(definingClass = "LNF;", name = "a",
    parameters = listOf("Landroid/content/Context;"), returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC), strings = listOf("ca-app-pub-3310607650977424/4669296538"))

/**
 * NF.b(Activity) shows the loaded interstitial ad or preloads it again.
 */
val QuickEditInterstitialAdShowFingerprint = Fingerprint(
    definingClass = "LNF;",
    name = "b",
    parameters = listOf("Landroid/app/Activity;"),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let { reference ->
                reference.definingClass == "LNF;" && reference.name == "a"
            } == true
        } == true
    },
)

/**
 * qf0.l(Context) returns true for the free build (package name is not
 * com.rhmsoft.edit.pro). Forcing it false switches every Pro check the app
 * makes: the QuickEdit Pro title and the Remove Ads upsell entries disappear.
 */
val QuickEditProCheckFingerprint = Fingerprint(
    definingClass = "Lqf0;",
    name = "l",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("com.rhmsoft.edit.pro"),
)

/**
 * ZN.y(Context) shows the free-version "Rate Now / No thanks / Later"
 * Play Store rating dialog once the local tracker reaches its thresholds.
 */
val QuickEditRatePromptFingerprint = Fingerprint(
    definingClass = "LZN;",
    name = "y",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("tracker", "launches", "hits"),
)

/**
 * BaseApplication.onCreate() updates the local usage tracker (tracker prefs:
 * launches, track_time) that gates the rating dialog.
 */
val QuickEditTrackerLaunchFingerprint = Fingerprint(
    definingClass = "Lcom/rhmsoft/edit/activity/BaseApplication;",
    name = "onCreate",
    parameters = emptyList(),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    strings = listOf("tracker", "launches", "track_time"),
)

/**
 * lv0.n(Context, LXE, LjM) initializes the Google Mobile Ads SDK with the
 * app id and test device configuration built by the startup runnable.
 */
val QuickEditMobileAdsInitFingerprint = Fingerprint(
    definingClass = "Llv0;",
    name = "n",
    parameters = listOf("Landroid/content/Context;", "LXE;", "LjM;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let { reference ->
                reference.definingClass == "Lads_mobile_sdk/z01;" && reference.name == "a"
            } == true
        } == true
    },
)

/**
 * zzj.d(MainActivity, ...) requests the built-in UMP consent info update and
 * shows the consent form when required.
 */
val QuickEditConsentPromptFingerprint = Fingerprint(
    definingClass = "Lcom/google/android/gms/internal/consent_sdk/zzj;",
    name = "d",
    parameters = listOf(
        "Lcom/rhmsoft/edit/activity/MainActivity;",
        "Lnj;",
        "Luj0;",
        "Len0;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let { reference ->
                reference.definingClass == "Lcom/google/android/gms/internal/consent_sdk/zzw;" && reference.name == "c"
            } == true
        } == true
    },
)
