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
    definingClass = "LqG;",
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
 * VQ.d(Context, boolean) requests the native ad (unit 9901515299).
 */
val QuickEditNativeAdLoadFingerprint = Fingerprint(
    definingClass = "LVQ;",
    name = "d",
    parameters = listOf("Landroid/content/Context;", "Z"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    strings = listOf("ca-app-pub-3310607650977424/9901515299"),
)

/**
 * VQ.e(Context, boolean) builds the anchor/rect mobile-sdk AdView (unit
 * 3636745455).
 */
val QuickEditRectAdLoadFingerprint = Fingerprint(
    definingClass = "LVQ;",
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
 * VQ.b(MainActivity) shows the exit-confirm ad dialog (DialogC0744Xu).
 */
val QuickEditNativeAdDialogFingerprint = Fingerprint(
    definingClass = "LVQ;",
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
 * VQ.c(MainActivity) picks native versus rect ads using nativeRatioV2 and
 * starts the request when cooldown allows.
 */
val QuickEditNativeAdSelectorFingerprint = Fingerprint(
    definingClass = "LVQ;",
    name = "c",
    parameters = listOf("Lcom/rhmsoft/edit/activity/MainActivity;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    strings = listOf("nativeRatioV2"),
)

/**
 * C4126kM.a() preloads the AppOpenAd (unit 8554052958).
 */
val QuickEditAppOpenAdPreloadFingerprint = Fingerprint(
    definingClass = "LkM;",
    name = "a",
    parameters = emptyList(),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    strings = listOf("ca-app-pub-3310607650977424/8554052958"),
)

/**
 * C4126kM.b(Activity) shows the loaded AppOpenAd, or triggers the preload when
 * no ad is ready.
 */
val QuickEditAppOpenAdShowFingerprint = Fingerprint(
    definingClass = "LkM;",
    name = "b",
    parameters = listOf("Landroid/app/Activity;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let { reference ->
                reference.definingClass == "LkM;" && reference.name == "a"
            } == true
        } == true
    },
)

/**
 * MF.a(Context) preloads the interstitial ad (unit 4669296538) shown after a
 * save or when leaving the editor.
 */
val QuickEditInterstitialAdLoadFingerprint = Fingerprint(
    definingClass = "LMF;",
    name = "a",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    strings = listOf("ca-app-pub-3310607650977424/4669296538"),
)

/**
 * MF.b(Activity) shows the loaded interstitial ad or preloads it again.
 */
val QuickEditInterstitialAdShowFingerprint = Fingerprint(
    definingClass = "LMF;",
    name = "b",
    parameters = listOf("Landroid/app/Activity;"),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let { reference ->
                reference.definingClass == "LMF;" && reference.name == "a"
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
        "Ltj0;",
        "Ldn0;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let { reference ->
                reference.definingClass == "Lcom/google/android/gms/internal/consent_sdk/zzw;" &&
                    reference.name == "c"
            } == true
        } == true
    },
)
