// Fingerprints verified against smali in this worktree's decompile of YONO SBI
// (com.sbi.lotusintouch) 2.30.01 / versionCode 23010002. See
// analysis/yono-sbi/notes/target-hunt.md for the full call-chain evidence and
// decoy-class rejection reasoning behind each anchor chosen here.

package app.sbi.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * `Lcom/bureau/checkRoot/VerifyRoot;->checkForRootNative()Z`
 * (smali/classes2/com/bureau/checkRoot/VerifyRoot.smali, lines ~2951-3094).
 *
 * This is the sole Java consumer of the JNI-backed, unobfuscated
 * `VerifyRootNative.checkForRoot([Ljava/lang/Object;)I` (confirmed by `grep -rn checkForRoot
 * smali/` across all three dex trees - no other call site exists). Anchoring the `methodCall`
 * filter on that vendor-owned reference, rather than on the (currently unobfuscated, but not
 * guaranteed to stay that way) `VerifyRoot` class name, is deliberate: the call site is unique
 * in the whole app regardless of whether `VerifyRoot` itself gets renamed in a future build.
 */
object BureauCheckForRootNativeInvokeFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/bureau/checkRoot/VerifyRootNative;",
            name = "checkForRoot",
            parameters = listOf("[Ljava/lang/Object;"),
            returnType = "I",
        ),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately()),
    ),
)

/**
 * `Lcom/bureau/devicefingerprint/datacollectors/HookingDetectionProvider;->run()Z`
 * (smali/classes2/com/bureau/devicefingerprint/datacollectors/HookingDetectionProvider.smali,
 * lines 77-86), the public SDK "data collector" entry point that delegates to the private
 * `isFridaPresentInMaps()Z`, the sole caller of `NDKMappers.checkFrida()I`.
 *
 * This app ships a confirmed decoy class with the same simple name
 * (`smali/classes2/HookingDetectionProvider.smali`, no `com/bureau` package) - the `custom`
 * predicate pins the full `Lcom/bureau/devicefingerprint/datacollectors/HookingDetectionProvider;`
 * descriptor so `name = "run"` alone (too common to use as a sole class-selection filter) can
 * never match that decoy.
 */
object BureauHookingDetectionProviderRunFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    custom = { method, classDef ->
        classDef.type == "Lcom/bureau/devicefingerprint/datacollectors/HookingDetectionProvider;" &&
                method.name == "run"
    },
    filters = listOf(
        methodCall(
            definingClass = "Lcom/bureau/devicefingerprint/datacollectors/HookingDetectionProvider;",
            name = "isFridaPresentInMaps",
            returnType = "Z",
        ),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately()),
    ),
)

/**
 * `LGoogleApiAvailabilityLight;->LPT6(Landroid/content/Context;Lio/flutter/plugin/common/MethodChannel$Result;)V`
 * (smali/classes2/GoogleApiAvailabilityLight.smali, lines 359-446), the Flutter
 * `MethodChannel` handler dispatched from Dart's `"isDeveloperModeEnabled"` call.
 *
 * Despite the decoy name (`com.google.android.gms.common.GoogleApiAvailabilityLight` is the
 * real GMS class this impersonates - confirmed present separately at
 * `smali/classes2/com/google/android/gms/common/GoogleApiAvailabilityLight.smali`), the
 * root-package `LGoogleApiAvailabilityLight;` is unrelated app-bundled Flutter plugin code.
 * Anchored on the stable platform API `Settings$Global.getInt` plus the stable literal key
 * string `"development_settings_enabled"`, not on the obfuscated method name `LPT6` - no
 * `classFingerprint`/`custom` class pin is needed because the ordered
 * `string` + two `methodCall`+`opcode` pairs (one per DexGuard opaque-predicate branch) is
 * already distinctive; see analysis/yono-sbi/notes/target-hunt.md Target 1a for the collision
 * check against `org/npci/upi/security/pinactivitycomponent/h.smali` (uses
 * `Settings$Secure;->getString`, not `Settings$Global;->getInt`, so it cannot match here).
 */
object DevModeIsDeveloperModeEnabledFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    parameters = listOf("Landroid/content/Context;", "Lio/flutter/plugin/common/MethodChannel\$Result;"),
    filters = listOf(
        string("development_settings_enabled"),
        methodCall(
            definingClass = "Landroid/provider/Settings\$Global;",
            name = "getInt",
            parameters = listOf("Landroid/content/ContentResolver;", "Ljava/lang/String;", "I"),
            returnType = "I",
        ),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately()),
        methodCall(
            definingClass = "Landroid/provider/Settings\$Global;",
            name = "getInt",
            parameters = listOf("Landroid/content/ContentResolver;", "Ljava/lang/String;", "I"),
            returnType = "I",
        ),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately()),
    ),
)

/**
 * `LGoogleApiAvailabilityLight;->LPT9(Landroid/content/Context;Lio/flutter/plugin/common/MethodChannel$Result;)V`
 * (smali/classes2/GoogleApiAvailabilityLight.smali, lines 2728-2799), the Flutter
 * `MethodChannel` handler dispatched from Dart's `"isUSBDebuggingEnabled"` call.
 *
 * `"adb_enabled"` is a globally unique literal in this APK (the sole `grep` hit anywhere is this
 * file), so the `string`+`methodCall`+`opcode` triple is unambiguous without a class pin. Single
 * call site - unlike `DevModeIsDeveloperModeEnabledFingerprint`, there is no opaque-predicate
 * branch pair here.
 */
object DevModeIsUsbDebuggingEnabledFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    parameters = listOf("Landroid/content/Context;", "Lio/flutter/plugin/common/MethodChannel\$Result;"),
    filters = listOf(
        string("adb_enabled"),
        methodCall(
            definingClass = "Landroid/provider/Settings\$Global;",
            name = "getInt",
            parameters = listOf("Landroid/content/ContentResolver;", "Ljava/lang/String;", "I"),
            returnType = "I",
        ),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately()),
    ),
)

/**
 * `LisGooglePlayServicesUid;->MediaBrowserCompatMediaItem()Z`
 * (smali/classes2/isGooglePlayServicesUid.smali, lines 2915-2948), the Flutter plugin's
 * `screenshotOff()` native handler. This class is a decoy-named (collides with a GMS-style
 * class name) bundled implementation of the open-source Flutter `no_screenshot` plugin's
 * native Android side - unrelated app-own logic, per the same decoy-naming pattern already
 * documented for the Bureau SDK classes above.
 *
 * Anchored on the stable platform APIs `Activity.getWindow()`/`Window.addFlags(I)` plus the
 * stable `WindowManager.LayoutParams.FLAG_SECURE` literal (`0x2000`), not on any obfuscated
 * name. `custom` additionally pins the exact class/method, since `MediaBrowserCompatMediaItem`
 * is overloaded three times in this class at different arities/statics (a static synthetic
 * bridge `()V`, a static private `(Z)V`, and this instance `()Z` method) - legitimate
 * class/descriptor pinning, not a sole-obfuscated-name match (same technique as
 * `BureauHookingDetectionProviderRunFingerprint` above).
 */
object NoScreenshotEnableFlagSecureFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    parameters = emptyList(),
    custom = { method, classDef ->
        classDef.type == "LisGooglePlayServicesUid;" &&
                method.name == "MediaBrowserCompatMediaItem" &&
                method.parameters.isEmpty()
    },
    filters = listOf(
        methodCall(
            definingClass = "Landroid/app/Activity;",
            name = "getWindow",
            returnType = "Landroid/view/Window;",
        ),
        literal(0x2000),
        methodCall(
            definingClass = "Landroid/view/Window;",
            name = "addFlags",
            parameters = listOf("I"),
            returnType = "V",
        ),
    ),
)

/**
 * `LisGooglePlayServicesUid$e1;->onActivityResumed(Landroid/app/Activity;)V`
 * (smali/classes2/isGooglePlayServicesUid$e1.smali, lines 187-309), the `no_screenshot`
 * plugin's `Application$ActivityLifecycleCallbacks` hook that reapplies `FLAG_SECURE` to
 * whichever Activity the user just resumed, across all three of its protection-mode variants
 * (plain, image-overlay, blur-overlay) - each branch shares the single `const/16 v1, 0x2000`
 * declared once near the top of the method.
 *
 * `onActivityResumed` is a platform-mandated interface-override name (inherited from
 * `Application.ActivityLifecycleCallbacks`), not an app/SDK-chosen obfuscated name, so using it
 * in `custom` follows the same reasoning as `BureauHookingDetectionProviderRunFingerprint`'s use
 * of the non-obfuscated vendor name `isFridaPresentInMaps`. The class descriptor
 * `LisGooglePlayServicesUid$e1;` is still pinned via `custom` for uniqueness.
 */
object NoScreenshotReapplyFlagSecureFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Landroid/app/Activity;"),
    custom = { method, classDef ->
        classDef.type == "LisGooglePlayServicesUid\$e1;" && method.name == "onActivityResumed"
    },
    filters = listOf(
        methodCall(
            definingClass = "Lkotlin/jvm/internal/Intrinsics;",
            name = "areEqual",
            returnType = "Z",
        ),
        literal(0x2000),
    ),
)

/**
 * `Lcom/bureau/devicefingerprint/datacollectors/DebuggableInfoProvider;->isDebuggerAttached()Z`
 * (smali/classes2/com/bureau/devicefingerprint/datacollectors/DebuggableInfoProvider.smali,
 * lines 247+). See analysis/yono-sbi/notes/target-hunt.md "Target Hunt 7" for the full call-chain
 * evidence: this method gates its entire decoy branch on
 * `GmsRpc$$ExternalSyntheticLambda0;->LPT9(Ljava/util/List;)I` returning non-zero (`if-eqz v4,
 * :cond_8` immediately after `move-result v4` skips straight to the real, non-decoy
 * `Debug.isDebuggerConnected()` fallback when the result is zero). The non-zero branch does
 * nothing but reflectively resolve and invoke another object's method with a Thread-start-like
 * argument shape, then `throw null` - a dead end with no legitimate return value, matching this
 * repo's documented decoy-reaction shape (see DisableAntiTamperReactionPatch.kt). **Correction**:
 * folding this gate does NOT fix the `invoke.run`/`zzgj.e1->zzgj.invoke->zzgk.LPT6` divide-by-zero
 * crash family - on-device testing (Target Hunt 7) later showed that crash still fires, on a
 * variable delay, with or without this patch, and even on a zero-patches control build. It is
 * DexGuard's signing-certificate tamper-detection reaction (see
 * research/PATCHING_PLAYBOOK.md "DexGuard reaction crashes fire on re-signing alone"), which
 * fundamentally cannot be fixed by folding any one gate since its actual crash site is a
 * runtime-synthesized class with no static presence in any dex shard (confirmed exhaustively,
 * Target Hunt 7). This fingerprint/patch is still worth keeping as a legitimate, narrowly-scoped
 * fold of a real decoy gate - just not a fix for that crash.
 *
 * `GmsRpc$$ExternalSyntheticLambda0;->LPT9(Ljava/util/List;)I` has exactly one call site in all
 * three dex shards (confirmed via `grep -rn` across smali/classes,classes2,classes3), so this is
 * a single pinned fingerprint, not a whole-dex scan like the `$$a` family.
 */
object DebuggableInfoProviderIsDebuggerAttachedDecoyGateFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    custom = { method, classDef ->
        classDef.type == "Lcom/bureau/devicefingerprint/datacollectors/DebuggableInfoProvider;" &&
            method.name == "isDebuggerAttached"
    },
    filters = listOf(
        methodCall(
            definingClass = "Lcom/google/firebase/messaging/GmsRpc\$\$ExternalSyntheticLambda0;",
            name = "LPT9",
            parameters = listOf("Ljava/util/List;"),
            returnType = "I",
        ),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately()),
    ),
)
