package me.toidicakhia.patches.quickedit

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * BannerPlayer.a(Activity, ViewGroup) creates the AdView and attaches it to the
 * editor's ad strip. Every banner slot (editor bottom bar, file list, dialogs)
 * goes through this one method, so returning before the AdView is built removes
 * the banners without leaving an empty strip behind.
 */
val QuickEditBannerPlayerFingerprint = Fingerprint(
    definingClass = "Lff;",
    name = "a",
    parameters = listOf("Landroid/app/Activity;", "Landroid/view/ViewGroup;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    strings = listOf("useBidding"),
)

/**
 * NativePlayer.B(Context, boolean) builds the AdLoader request for the Google
 * native ad and feeds the result into the native ad views.
 */
val QuickEditNativeAdLoadFingerprint = Fingerprint(
    definingClass = "Lej1;",
    name = "B",
    parameters = listOf("Landroid/content/Context;", "Z"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let { reference ->
                reference.definingClass == "Leq0;" && reference.name == "d"
            } == true
        } == true
    },
)

/**
 * NativePlayer.C(Context, boolean) builds the anchor/rect AdView used by the
 * file list and the save dialog.
 */
val QuickEditRectAdLoadFingerprint = Fingerprint(
    definingClass = "Lej1;",
    name = "C",
    parameters = listOf("Landroid/content/Context;", "Z"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    strings = listOf("useBidding"),
)

/**
 * NativePlayer.a(Context) shows the ad dialog (ed0) that wraps a native ad.
 */
val QuickEditNativeAdDialogFingerprint = Fingerprint(
    definingClass = "Lej1;",
    name = "a",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let { reference ->
                reference.definingClass == "Led0;" && reference.name == "<init>"
            } == true
        } == true
    },
)

/**
 * NativePlayer.c() reports whether an ad is currently loaded; the editor uses
 * it to reserve screen space for the ad strip.
 */
val QuickEditHasAdFingerprint = Fingerprint(
    definingClass = "Lej1;",
    name = "c",
    parameters = emptyList(),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC),
)

/**
 * MainApplication.c.h(Context) preloads the AppOpenAd through y9.c(...). The
 * open ad would otherwise cover the editor every time the app returns to the
 * foreground.
 */
val QuickEditAppOpenAdPreloadFingerprint = Fingerprint(
    definingClass = "Lcom/rhmsoft/edit/activity/MainApplication\$c;",
    name = "h",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let { reference ->
                reference.definingClass == "Ly9;" && reference.name == "c"
            } == true
        } == true
    },
)

/**
 * AdConsentManager.a(Activity, ConsentManager.a) asks Google's UMP SDK for the
 * consent status and shows the consent form when one is required. With no ad
 * requests left there is nothing to consent to, and the form is the only
 * remaining Google dialog on first launch.
 */
val QuickEditConsentPromptFingerprint = Fingerprint(
    definingClass = "Lw3;",
    name = "a",
    parameters = listOf("Landroid/app/Activity;", "Lvq\$a;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    strings = listOf("D4B8AFCB5FB97B1ECFCFE3C3C32EDE48"),
)
