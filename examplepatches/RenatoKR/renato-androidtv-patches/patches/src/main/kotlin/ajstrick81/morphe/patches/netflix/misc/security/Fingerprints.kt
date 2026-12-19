package ajstrick81.morphe.patches.netflix.misc.security

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string
import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

// ─────────────────────────────────────────────────────────────────────────────
// DexGuard application CertCheck (anti-tamper).
//
// Netflix is protected by Guardsquare DexGuard, which injects a runtime check
// that reads the APK signing certificate and DELIBERATELY CRASHES the process
// when it isn't Netflix's official cert — so ANY re-signed build (clone or in
// place) dies ~2.5s after launch with, in logcat:
//     E Loader: CertCheck failed, crash!!!
// and a "DexGuardCertCheckException : DexGuard App CertCheck failed !" handled
// exception. Verified on-device (Onn, 13.0.1-25028); see
// experimental/netflix-native-adstrip/HANDOFF.md.
//
// The check lives in an obfuscated Runnable whose run() method:
//   - fetches the expected SHA-256 fingerprint (a hardcoded string literal),
//   - calls an obfuscated verifier returning Z (true = cert matches),
//   - on false: Log.e("Loader", "CertCheck failed, crash!!!") then reflectively
//     invokes a killer that tears the process down.
//
// Obfuscated names (class Lo/setReturnTransition$5;, verifier MoMD214, etc.)
// rotate every build, so we anchor on the ONE stable, unique artifact: the
// literal crash string. Confirmed the only method in the app referencing it.
// ─────────────────────────────────────────────────────────────────────────────
internal object DexGuardCertCheckFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    filters = listOf(string("CertCheck failed, crash!!!", StringComparisonType.CONTAINS)),
)

// ─────────────────────────────────────────────────────────────────────────────
// RASP thread starter (Netflix Runtime Application Self-Protection).
//
// Mapped via jadx on the device-pulled 13.2.5-29003 base.apk: an obfuscated
// singleton (descriptor rotates per build) whose public static final void
// starter creates a daemon thread literally named "RaspChecks" that runs
// root / emulator / virtual-environment probes and reports verdicts as
// "raspThreats" telemetry. The other methods referencing the "RaspChecks"
// string are private instance methods (log tags in the check bodies), so
// PUBLIC+STATIC+FINAL + V/() isolates the starter uniquely.
//
// Why this patch exists: under ARM binary translation (Android emulator on
// x86 hosts) the RASP native probes fault deterministically (SIGSEGV inside
// libndk_translation ~1s after launch), killing the app before any recon can
// happen. Neutralizing the starter prevents the thread from ever running.
// Verified empirically with Morphe CLI 2.3.0 against pulled 29003 and
// APKMirror 27250 APKs (see docs/netflix-autoskip-port-analysis.md).
// ─────────────────────────────────────────────────────────────────────────────
internal object RaspChecksStarterFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    filters = listOf(string("RaspChecks", StringComparisonType.CONTAINS)),
)

// Structural fallback for builds where DexGuard encrypts the "RaspChecks"
// string (e.g. 13.2.2-27250, verified: the literal is absent there): the
// starter is a static void()V method that CAS-guards on an AtomicBoolean and
// spawns a named daemon Thread (Thread.<init>(Runnable, String) + start()).
// Those three references together isolate it without any string anchor.
// Verified empirically with Morphe CLI 2.3.0 on 27250 + 29003.
internal object RaspChecksStarterStructuralFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    custom = { method, _ ->
        AccessFlags.STATIC.isSet(method.accessFlags) &&
            (method.implementation?.instructions?.let { instructions ->
                val refs = instructions.mapNotNull {
                    (it as? ReferenceInstruction)?.reference?.toString()
                }
                refs.any { it.startsWith("Ljava/lang/Thread;-><init>(Ljava/lang/Runnable;Ljava/lang/String;)V") } &&
                    refs.any { it.startsWith("Ljava/lang/Thread;->start()V") } &&
                    refs.any { it.contains("AtomicBoolean;->compareAndSet") }
            } == true)
    },
)

// ─────────────────────────────────────────────────────────────────────────────
// Shared process-destroy utility (the DexGuard kill path on 13.2.5+).
//
// On 13.2.5 the CertCheck crash strings are encrypted at rest (decrypted only
// at runtime), so the legacy string fingerprint above no longer resolves —
// verified with Morphe CLI 2.3.0 on the pulled 29003 APK (hard failure) and
// in the emulator, where a re-signed build with only RASP neutralized still
// dies by SIGKILL ~0.4s after launch. The check's kill path funnels into
// Netflix's shared destroy-process utility (AndroidUtils.write()V: logs
// "Destroying app process ..." then Process.killProcess(myPid)). Anchoring
// on that unique log string + static ()V isolates the utility (the sibling
// cancel(Context, CrashType) overload shares the prefix string but has
// parameters). Neutralizing it makes a failed cert verify non-fatal: the
// checker thread logs and returns instead of tearing the process down.
// Trade-off: other callers of the same utility (crash teardown paths) become
// no-ops too — acceptable for a prerequisite patch whose alternative is an
// instantly-crashing re-signed build. Verified in the emulator against the
// device-pulled 29003 APK (see docs/netflix-autoskip-port-analysis.md).
// ─────────────────────────────────────────────────────────────────────────────
internal object DestroyProcessFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    filters = listOf(string("Destroying app process", StringComparisonType.CONTAINS)),
)

// ─────────────────────────────────────────────────────────────────────────────
// Bugsnag auto-init provider (DexGuard tamper-response tripwire on 13.2.5+).
//
// ContentProviders initialize at process start, before any Activity. On
// 13.2.5 the DexGuard RASP callback detects CERTIFICATE_TAMPER on a re-signed
// build and the tamper response surfaces here as an ArithmeticException
// (divide by zero) inside the heavily obfuscated BugsnagContentProvider
// .onCreate() — verified in the emulator logcat (DexGuardRaspCallbackHandler:
// "RASP threat detected (CERTIFICATE_TAMPER)" immediately followed by the
// FATAL EXCEPTION in BugsnagContentProvider.onCreate). The descriptor is the
// real Bugsnag library class (stable across builds), so anchoring on
// definingClass + onCreate()Z is exact. Returning true immediately skips the
// provider body (Bugsnag auto-init only; the app runs without crash
// reporting) and with it the tripwire arithmetic.
// ─────────────────────────────────────────────────────────────────────────────
internal object BugsnagProviderOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/bugsnag/android/internal/BugsnagContentProvider;",
    name = "onCreate",
    parameters = emptyList(),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC),
)

// Same tripwire pattern in the Firebase auto-init provider (next in init
// order on 13.2.5+): DexGuardRaspCallbackHandler logs CERTIFICATE_TAMPER and
// FirebaseInitProvider.onCreate() dies with a NullPointerException from its
// injected reflective integrity path. The descriptor is the real Firebase
// library class (stable across builds). Returning true skips FirebaseApp
// auto-init from the provider (the app must tolerate FirebaseApp.getInstance()
// being uninitialized — verified in the emulator; see analysis doc).
internal object FirebaseProviderOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/provider/FirebaseInitProvider;",
    name = "onCreate",
    parameters = emptyList(),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC),
)

// The remaining early-init providers from the 13.2.5 manifest (exactly five
// <provider> entries exist: these three plus Bugsnag/Firebase above). Each
// carries the same injected reflective tripwire — verified empirically one
// crash at a time in the emulator (Bugsnag divide-by-zero, then Firebase
// NPE, then PreAppReco NPE, each right after the DexGuardRaspCallbackHandler
// CERTIFICATE_TAMPER log). All are ContentProvider.onCreate()Z auto-init
// entry points; returning true skips their init bodies. Descriptors are the
// real library/app class names from AndroidManifest.xml (aapt2 dump xmltree
// on the pulled 29003 base.apk), stable across builds.
internal object PreAppRecoProviderOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/netflix/mediaclient/preapp/PreAppRecoBuilder\$PreAppRecoContentProvider;",
    name = "onCreate",
    parameters = emptyList(),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC),
)

internal object InitializationProviderOnCreateFingerprint : Fingerprint(
    definingClass = "Landroidx/startup/InitializationProvider;",
    name = "onCreate",
    parameters = emptyList(),
    returnType = "Z",
    // public final (0x11) in the device build — matcher wants the exact set.
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

// Netflix Log gate flags (recon only): Log.<clinit> leaves INotificationSideChannel
// (isLoggable) false and cancelAll derived from a config bit, silencing every
// Log.d/i/v in release builds. The verbose-log recon patch flips both to true
// right after the cancelAll sput in <clinit>.
internal object LogClinitFingerprint : Fingerprint(
    definingClass = "Lcom/netflix/mediaclient/Log;",
    returnType = "V",
    parameters = emptyList(),
    // Declarative name/accessFlags matching does not resolve <clinit>
    // methods in the Morphe matcher (verified: hard failure on 29003);
    // match by name via custom predicate instead.
    custom = { method, _ -> method.name == "<clinit>" },
)

// Sole Netflix consumer of FirebaseInstanceId (verified by jadx sweep over
// com/netflix). With FirebaseInitProvider neutralized above, the default
// FirebaseApp is never initialized and this crashes with
// IllegalStateException during NetflixService init (emulator recon31) —
// neutralizing the registration entry keeps startup alive. Trade-off: no
// GCM push registration (irrelevant for TV playback/UI).
internal object GcmRegistrationFingerprint : Fingerprint(
    definingClass = "Lcom/netflix/mediaclient/service/pushnotification/GCMPushNotificationAgent;",
    name = "doGcmRegistration",
    parameters = emptyList(),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PRIVATE),
)

// NOTE: the fifth manifest <provider> element (authority
// com.amazon.tv.ambient.provider) has no android:name class in the DEX
// (aapt2 dump shows only the authority; `com.netflix.partner.mgk` nearby is
// a <package> visibility query for a crypto API, not a provider class).
// There is nothing to neutralize for it.
