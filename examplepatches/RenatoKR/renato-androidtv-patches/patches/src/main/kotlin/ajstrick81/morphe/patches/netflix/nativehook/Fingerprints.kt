package ajstrick81.morphe.patches.netflix.nativehook

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

// ─────────────────────────────────────────────────────────────────────────────
// Application.onCreate — earliest reliable point to load frida-gadget so its
// script (dump_appboot.js) is live before the nrdp runtime fetches/caches the
// appboot UI bundle.
//
// definingClass resolved from base.apk's AndroidManifest.xml
// (<application android:name=".NetflixApplication" …>) →
// Lcom/netflix/ninja/NetflixApplication; — see PORTABILITY-ASSESSMENT.md §3.
// This is the same anchor the assessment named for LoadNativeHookPatch.
//
// VERIFIED against real bytecode (androguard, 2026-08-07) on Netflix
// 13.0.1-25028: the class extends Landroid/app/Application; and defines
// onCreate ()V with PUBLIC access — this fingerprint resolves. onCreate has
// .registers 11 (v10 = this) and its instr 0 is already `const-string v0`, so
// injecting `const-string v0, "gadget"` at index 0 is register-safe (v0 is a
// scratch local the original body immediately reuses; this/v10 untouched), and
// lands before invoke-super onCreate and Netflix's native init.
//
// Re-verify on every version bump: an onCreate fingerprint anchored to the
// wrong class silently won't resolve. If it proves brittle, switch to a
// custom predicate matching the unique Application.onCreate that calls
// super.onCreate() — but keep it anchored to exactly one method so the
// loadLibrary isn't injected twice.
// ─────────────────────────────────────────────────────────────────────────────
object NetflixApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/netflix/ninja/NetflixApplication;",
    name = "onCreate",
    parameters = emptyList(),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

object MainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/netflix/ninja/MainActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

object MainActivityOnStartFingerprint : Fingerprint(
    definingClass = "Lcom/netflix/ninja/MainActivity;",
    name = "onStart",
    parameters = emptyList(),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

object MainActivityOnResumeFingerprint : Fingerprint(
    definingClass = "Lcom/netflix/ninja/MainActivity;",
    name = "onResume",
    parameters = emptyList(),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

object NetflixServiceOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/netflix/ninja/NetflixService;",
    name = "onCreate",
    parameters = emptyList(),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

object NetflixServiceNotifyOnReceiveFingerprint : Fingerprint(
    definingClass = "Lcom/netflix/ninja/NetflixService\$notify;",
    name = "onReceive",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

object NetflixService30OnReceiveFingerprint : Fingerprint(
    definingClass = "Lcom/netflix/ninja/NetflixService\$30;",
    name = "onReceive",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

object NetflixService28OnReceiveFingerprint : Fingerprint(
    definingClass = "Lcom/netflix/ninja/NetflixService\$28;",
    name = "onReceive",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

object NetflixService36OnReceiveFingerprint : Fingerprint(
    definingClass = "Lcom/netflix/ninja/NetflixService\$36;",
    name = "onReceive",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

// Bugsnag Client init helper (obfuscated o/performCreate): its rem-int site
// divides by a package-name-hash-derived register — zero under the renamed
// side-by-side package (com.netflix.ninjz) on the TCL TV (emulator recon
// with the original package name never hit it). Div-sweep only (non-void
// return; the throw helper's epilogue logic assumes RETURN_VOID).
object BugsnagPerformCreateFingerprint : Fingerprint(
    definingClass = "Lo/performCreate;",
    name = "INotificationSideChannelDefault",
    parameters = emptyList(),
    returnType = "Lo/setExitTransition;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

// HDMI plugged-state broadcast receiver (mediaclient/JPlayer): its
// CG-flattened onReceive dereferences invoke-chain results that are null
// under the renamed package (NPE at dex line281 on the sticky
// HDMI_PLUGGED broadcast, TV recon 2026-12-15). HDMI state tracking is
// irrelevant to playback recon; neutralize the entry.
object HdmiPluggedReceiverFingerprint : Fingerprint(
    definingClass = "Lcom/netflix/mediaclient/media/JPlayer/HdmiPluggedStateReceiver;",
    name = "onReceive",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

// NetflixService gibbon startup dispatcher (private cancel(Surface,
// StartupParameters, boolean, int)): builds nativeGibbonStartup args via
// invoke/range v0..v7; the 4th arg (v4) is the result of the CG
// SavedStateHandleController.cancel(String) invoke-chain on the
// MediaBrowserCompatMediaBrowserImplApi212 field — null under the renamed
// package, aborting in JNI GetObjectClass (TV recon, ~5.5s after launch,
// after full service attach). Registers are read from the range invoke at
// patch time; null String args are coalesced to "".
object NetflixServiceGibbonStartupFingerprint : Fingerprint(
    definingClass = "Lcom/netflix/ninja/NetflixService;",
    name = "cancel",
    parameters = listOf(
        "Landroid/view/Surface;",
        "Lcom/netflix/ninja/startup/StartupParameters;",
        "Z",
        "I",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PRIVATE)
)

// o/setFocusOutEnd init overloads (29005): tamper throw RuntimeException
// (String.valueOf(int)) at dex line263 reached from NetflixService.read
// during onCreate under the renamed package. Obfuscated names drift per
// build — optional fingerprints only.
object SetFocusOutEndInit1Fingerprint : Fingerprint(
    definingClass = "Lo/setFocusOutEnd;",
    name = "init",
    parameters = listOf("Lo/setFocusOutEnd\$cancelAll;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

object SetFocusOutEndInit2Fingerprint : Fingerprint(
    definingClass = "Lo/setFocusOutEnd;",
    name = "init",
    parameters = listOf("Lo/setFocusOutEnd\$cancelAll;", "Lo/setFocusOutEnd\$cancel;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

// NetflixService TTS language receiver (GET_LANGUAGE_DETAILS broadcast):
// NPE at dex line5548 under the renamed package (29005 TV recon — fired
// ~20s after launch, after full startup). Voice-search language details
// are irrelevant to playback recon; neutralize the entry.
object NetflixServiceTtsReceiverFingerprint : Fingerprint(
    definingClass = "Lcom/netflix/ninja/NetflixService\$INotificationSideChannelDefault;",
    name = "onReceive",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

// Bugsnag connectivity/event receiver in o.performCreate (29005): OOM
// allocating a package-seed-corrupted huge array at onReceive dex line289
// (~50s after launch on a system broadcast). Entry-neutralize (Bugsnag
// event delivery is irrelevant to recon; the crash reporter class itself
// was already neutralized at init via BugsnagPerformCreateFingerprint).
object BugsnagPerformCreateOnReceiveFingerprint : Fingerprint(
    definingClass = "Lo/performCreate;",
    name = "onReceive",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

// GMS credentials HiddenActivity fragment (zza.onCreate): CG tamper throw
// RuntimeException(int) at dex line23 under the renamed package (~40s
// after launch on TV, when the credentials flow starts). Fragment
// lifecycle — cannot entry-stub (must call super.onCreate), so use the
// guard/throw sweeps like other startup methods.
object GmsZzaOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/api/internal/zza;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)
