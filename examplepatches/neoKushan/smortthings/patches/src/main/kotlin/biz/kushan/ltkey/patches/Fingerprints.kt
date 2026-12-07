package biz.kushan.ltkey.patches

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * `EditDeviceActivity.onCreate(Bundle)` — our single injection site. The package
 * `com.samsung.android.oneconnect.editdevice.view` is not obfuscated in 1.8.52.23 / 1.8.54.23, so
 * class matches directly. If a future build renames/moves it, this fingerprint fails cleanly and
 * the patch simply does not apply (no mis-patch).
 */
object EditDeviceOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/samsung/android/oneconnect/editdevice/view/EditDeviceActivity;",
    name = "onCreate",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/**
 * The app's "is this a Samsung device" gate (`"samsung".equals(Build.MANUFACTURER) &&
 * !MODEL.contains("Nexus")`, cached in a static int). Every sign-in site branches on it: true →
 * the on-device Samsung Account path (which validates the APK signature and so fails for a
 * re-signed app), false → the "Ged" web-OAuth path that works on non-Samsung phones. A sibling
 * class has an identical check, so each slot pins the exact obfuscated class+name (plus its two
 * string constants) to hit only the gate.
 *
 * R8 re-shuffles the obfuscated package letters between builds, so the slot moves: each
 * supported build's slot is pinned separately below, [SamsungLoginPatch] tries them in order,
 * and an unknown slot fails closed. Semantics verified identical by disassembly on both slots.
 */
/** `mm.e.g()` — 1.8.52.23 and 1.8.54.23. */
object IsSamsungDeviceFingerprintMm : Fingerprint(
    definingClass = "Lmm/e;",
    name = "g",
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("samsung", "Nexus"),
)

/** `om.e.g()` — 1.8.55.6 (same gate, package re-shuffled mm → om). */
object IsSamsungDeviceFingerprintOm : Fingerprint(
    definingClass = "Lom/e;",
    name = "g",
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("samsung", "Nexus"),
)

/**
 * `com.osp.app.signin.sasdk.common.Util.isStandAloneSaAppInstalled(Context)` — the bundled Samsung
 * Account SDK's gate for whether to hand sign-in to the on-device Samsung Account app's
 * `WebSdkActivity` (which signature-checks the caller and rejects a re-signed app) or open a browser
 * Custom Tab (which authenticates the user and works for a re-signed app). The SDK keeps its original
 * names, so we pin the full descriptor; it fails closed if a future build ships a different SDK.
 */
object SaSdkStandAloneAppFingerprint : Fingerprint(
    definingClass = "Lcom/osp/app/signin/sasdk/common/Util;",
    name = "isStandAloneSaAppInstalled",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)

/**
 * `com.samsung.android.oneconnect.connectionsupport.util.a.e(Context)` — reads a "high contrast
 * keyboard" accessibility flag by querying Samsung Keyboard's `KeyboardSettingsProvider`, which is
 * guarded by the signature permission `com.samsung.android.honeyboard.permission.KEYBOARD_SETTING`.
 * A re-signed app can't hold it, so the query throws `SecurityException` and crashes the device web
 * plugin on open. It's the only unguarded foreign-provider read on the device-open init path.
 * Pinned by the distinctive string so it hits only this method and fails closed on other builds.
 */
object KeyboardSettingsQueryFingerprint : Fingerprint(
    definingClass = "Lcom/samsung/android/oneconnect/connectionsupport/util/a;",
    name = "e",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("high_contrast_keyboard"),
)

/**
 * `com.smartthings.smartclient.util.ContextUtil.getCurrentProcessName(Context)` — the single source
 * of the current process name that `ProcessConfig` reads to decide which process it is running in.
 * The "Install alongside" patch replaces it so a renamed clone's process names map back to the
 * original package, so the app's hardcoded process-identity checks still pass. Unobfuscated (bundled
 * smartclient library); pinned by full descriptor and fails closed on other builds.
 */
object GetCurrentProcessNameFingerprint : Fingerprint(
    definingClass = "Lcom/smartthings/smartclient/util/ContextUtil;",
    name = "getCurrentProcessName",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Landroid/content/Context;"),
)

/**
 * `GedUpnpHelper.bindASF()` — the AllShare/UPnP (DLNA) discovery bind. It calls
 * `ServiceConnector.createServiceProvider(..., "com.samsung.android.allshare.media")`, catching only
 * `SecurityException`/`IllegalStateException`. On a Samsung phone the re-signed app is denied the
 * hidden `com.sec.android.allshare.iface.Const.DEV_MODE` field, which surfaces as a
 * `NoSuchFieldError` (an `Error`, not caught) — it escapes `bindASF`, kills `DiscoveryHandlerThread`,
 * and all device discovery then times out ("Could not find your device"). AllShare can't work in a
 * re-signed app anyway and is unrelated to OCF onboarding, so the discovery-crash patch no-ops this.
 * Non-obfuscated on 1.8.52.23 / 1.8.54.23; fails closed on other builds.
 */
object GedUpnpBindAsfFingerprint : Fingerprint(
    definingClass = "Lcom/samsung/android/oneconnect/manager/discoveryhelper/upnphelper/GedUpnpHelper;",
    name = "bindASF",
    returnType = "V",
    parameters = emptyList(),
)

/**
 * `SepUpnpHelper.bindASF()` — the Samsung-framework variant of the same AllShare bind, with the same
 * `createServiceProvider` call and the same uncaught-`NoSuchFieldError` crash on a re-signed app.
 * Whichever UPnP helper the device selects, the discovery-crash patch no-ops its `bindASF`.
 * Non-obfuscated on 1.8.52.23 / 1.8.54.23; fails closed on other builds.
 */
object SepUpnpBindAsfFingerprint : Fingerprint(
    definingClass = "Lcom/samsung/android/oneconnect/manager/discoveryhelper/upnphelper/SepUpnpHelper;",
    name = "bindASF",
    returnType = "V",
    parameters = emptyList(),
)
