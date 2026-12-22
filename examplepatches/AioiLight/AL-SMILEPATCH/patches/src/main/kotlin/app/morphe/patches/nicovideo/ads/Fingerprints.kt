package app.morphe.patches.nicovideo.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/**
 * Fingerprints in this project are anchor-based: they never declare an
 * obfuscated class or method name. Obfuscated types are declared as the
 * bare object type "L" (matches any object type), and methods are pinned
 * down by the non-obfuscated SDK/framework calls, string literals and
 * instruction patterns inside their bodies, which survive the per-build
 * R8 renaming. Every fingerprint below was verified to match exactly one
 * method in both 9.20.0 (485) and 9.21.0 (486), and that method is the
 * intended target in each version (see flexible/REPORT.md).
 */

/**
 * DORMANT: this fingerprint belongs to the removed "Force skip video ads"
 * patch and is not used by any active patch. It is still written in the
 * old name-based style and is kept only for reference.
 *
 * The app's own "which ForceSkip type does this IMA ad get?" decision.
 * Verified in jp.nicovideo.android 9.20.0 (485), classes5.dex:
 *   public static Lu1a; qp8.j(com.google.ads.interactivemedia.v3.api.Ad)
 */
object ForceSkipTypeFingerprint : Fingerprint(
    definingClass = "Lqp8;",
    name = "j",
    returnType = "Lu1a;",
    parameters = listOf("Lcom/google/ads/interactivemedia/v3/api/Ad;"),
)

/**
 * Premium entitlement check used by the settings state (SettingViewModel):
 * a suspend helper that reads the account profile and returns
 * Boolean(profile.isPremium-like flag). Returning true makes the settings
 * treat the user as premium, which is what gates the background-play
 * invitation (and the PiP availability flag computed in the same state
 * update).
 *
 * Anchor design (no obfuscated names anywhere):
 * - Signature: instance method, returns Object, one parameter declared
 *   as bare "L" (the Continuation, whose concrete type is renamed every
 *   build: this is the one part of the old fingerprint that broke in
 *   9.21.0).
 * - The Kotlin coroutine state-machine error string
 *   "call to 'resume' before 'invoke' with coroutine" (present in every
 *   suspend function, so only a first coarse filter).
 * - A call to another method of the same class ("this") taking a single
 *   object parameter and returning Object: the internal fetch of the
 *   account profile. This is the discriminating anchor: of the 16
 *   methods in each version that pass the string + boolean-field +
 *   Boolean.valueOf test, only the premium check also calls its own
 *   class this way before reading the flag.
 * - A check-cast to any object type (the profile object), then an
 *   iget-boolean of a Z field (the premium flag), then
 *   Boolean.valueOf(Z) boxing of the result (java.lang is never
 *   obfuscated).
 *
 * Verified unique in 9.20.0 and 9.21.0 (classes5.dex in both).
 */
object PremiumCheckFingerprint : Fingerprint(
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L"),
    filters = listOf(
        string("call to 'resume' before 'invoke' with coroutine"),
        methodCall(
            definingClass = "this",
            parameters = listOf("L"),
            returnType = "Ljava/lang/Object;",
        ),
        checkCast("L"),
        fieldAccess(
            opcode = Opcode.IGET_BOOLEAN,
            type = "Z",
        ),
        methodCall(
            definingClass = "Ljava/lang/Boolean;",
            name = "valueOf",
            parameters = listOf("Z"),
            returnType = "Ljava/lang/Boolean;",
        ),
    ),
)

/**
 * App entry point for the startup-toast patch.
 * NicovideoApplication is not obfuscated, so the exact class/method name
 * is stable by definition. onCreate has 8 registers (1 used by `this`),
 * so v0/v1 are safe scratch registers at the method head.
 * Verified in 9.20.0 (485) and 9.21.0 (486), classes5.dex.
 */
object ApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Ljp/nicovideo/android/NicovideoApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)

/**
 * The ONLY place in the app that requests an IMA ad: it builds an
 * AdsRequest via ImaSdkFactory.createAdsRequest(), stores the VAST tag
 * URL from the watch data with AdsRequest.setAdTagUrl(), and finally
 * calls AdsLoader.requestAds(). All three are Google IMA SDK interface
 * methods, which are never obfuscated, so the fingerprint is just the
 * ordered sequence of those calls in an instance method returning V
 * with no parameters. The app-side holder class and method name were
 * renamed between 9.20.0 and 9.21.0 and are deliberately not used.
 *
 * Verified unique across all dexes in 9.20.0 and 9.21.0 (the matched
 * method is in classes5.dex in both; the same SDK method names also
 * occur inside the IMA SDK's own dexes, but no SDK method contains
 * this ordered call sequence).
 */
object RequestAdsFingerprint : Fingerprint(
    isStatic = false,
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/google/ads/interactivemedia/v3/api/ImaSdkFactory;",
            name = "createAdsRequest",
        ),
        methodCall(
            definingClass = "Lcom/google/ads/interactivemedia/v3/api/AdsRequest;",
            name = "setAdTagUrl",
        ),
        methodCall(
            definingClass = "Lcom/google/ads/interactivemedia/v3/api/AdsLoader;",
            name = "requestAds",
        ),
    ),
)

/**
 * Gate for automatic PiP when the user leaves the app (home gesture):
 * MainProcessActivity.onUserLeaveHint already routes to
 * PictureInPictureDelegate (enter PiP), but only when a settings-backed
 * callback returns true. That callback is a static ()Z helper that reads
 * a Boolean flag from the settings datastore. Forcing it to true enables
 * the existing auto-PiP path regardless of the stored value.
 *
 * Anchor design: the datastore read has a distinctive shape that does
 * not depend on any obfuscated class or member name:
 * - construction of the datastore key object, <init>(I, I, L)
 *   ("<init>" is never renamed),
 * - a call to a two-object-parameter helper returning Object (the
 *   datastore "get value" primitive; its name was "J" in 9.20.0 and
 *   9.21.0 but was renamed to "I" in 9.22.0, so the name is
 *   deliberately not declared),
 * - a check-cast to java.lang.Boolean,
 * - Boolean.booleanValue() unboxing, in a static method returning Z
 *   with no parameters.
 * The datastore key constant inside the method differs between
 * versions (26 in 9.20.0, 24 in 9.21.0) and is deliberately NOT used
 * as an anchor.
 *
 * Verified unique across all dexes in 9.20.0, 9.21.0 and 9.22.0
 * (classes5.dex in each).
 */
object AutoPipGateFingerprint : Fingerprint(
    isStatic = true,
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            name = "<init>",
            parameters = listOf("I", "I", "L"),
            returnType = "V",
        ),
        methodCall(
            parameters = listOf("L", "L"),
            returnType = "Ljava/lang/Object;",
        ),
        checkCast("Ljava/lang/Boolean;"),
        methodCall(
            definingClass = "Ljava/lang/Boolean;",
            name = "booleanValue",
            returnType = "Z",
        ),
    ),
)
