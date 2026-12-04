// Spoofs this app's own signing-certificate reads so a legitimately re-signed/sideloaded build
// (e.g. this repo's own re-signed test builds, which cannot carry SBI's real signing key) is
// reported the certificate of the genuine Play Store release instead of whatever is actually
// installed.
//
// Context (see analysis/yono-sbi/notes/target-hunt.md "Target Hunt 5" for the full search trail):
// Target Hunt 3 already established that YONO SBI crashes with an unconditional
// `ArithmeticException: divide by zero` inside a reflectively-instantiated, DexGuard-generated
// decoy `Runnable` (`B`/`C`/`D`/`F`/`I`/`J`/`S` in `smali/classes2`) whenever the installed
// signing certificate does not match what the app expects - this reproduces even on a
// zero-patches control build, so it is purely a signature-mismatch reaction, not caused by this
// repo's other 4 patches. Because the reaction is reflection-triggered, static xref search finds
// zero call sites for the decoy classes themselves (the actual documented symptom), so patching
// them individually is pointless - per the task this patch targets, the only viable chokepoint is
// wherever the app (or a bundled SDK on its behalf) *reads* the installed certificate, so that any
// downstream comparison - local or reflective, static or server-reported - sees the expected
// (genuine) certificate no matter what is actually installed.
//
// Target Hunt 5's exhaustive search across all 3 dex shards for every standard Android
// signature-read API (`PackageManager.getPackageInfo`/`getPackageArchiveInfo` with
// GET_SIGNATURES(0x40)/GET_SIGNING_CERTIFICATES(0x8000000), `PackageInfo.signatures`,
// `SigningInfo.getSigningCertificateHistory()`/`getApkContentsSigners()`,
// `PackageManager.checkSignatures`, and `MessageDigest` hashing of `Signature` bytes) found no
// app-owned verdict/comparison call site at all - only (a) one real read of this app's own
// signing certificate, `Lcom/bureau/base/AppInfo` feeding the decoy-named
// `LaddOnContextAvailableListener;->LPT6()[Landroid/content/pm/Signature;` (confirmed in Target
// Hunt 4 to be Bureau SDK's own device-fingerprint *telemetry* collector, not a local gate - but
// still a genuine signature-reading call site this patch's own task explicitly asks to neutralize,
// since Bureau's backend could still act on whatever hash it is sent), and (b) several unrelated
// reads of *other* packages' certificates (AndroidX's `FontProvider` verifying a system font
// provider; GMS verifying its own Play Services package) that must NOT be spoofed, since doing so
// would break those legitimate, unrelated checks rather than fix anything. No call site anywhere
// in the APK calls `PackageManager.checkSignatures`.
//
// Design, following this repo's own banked guidance (research/PATCHING_PLAYBOOK.md, "Banked for
// later") to use Nai64/Nai64ExtraPatches' `SpoofAppSignaturePatch.kt`
// (https://github.com/Nai64/Nai64ExtraPatches, GPL-3.0) as the starting shape for a whole-dex,
// API-level hook rather than a single pinned Fingerprint, since the real tamper reaction has no
// traceable call site of its own to fingerprint: that source was read in full and NOT copied
// verbatim, both because (1) its own `getPackageInfo`/`getPackageArchiveInfo` hook never actually
// rewrites the returned `PackageInfo`'s signature fields (it only handles a package-name
// override), so ported as-is it would not spoof anything, and (2) `checkSignatures` - the only
// call its sibling `SpoofSignatureMatchPatch.kt` folds - has zero call sites in this APK, so
// neither upstream patch would do anything useful for this target on its own. This patch instead
// hooks the two API calls this app and its bundled SDKs actually use to read a `Signature[]`
// (`SigningInfo.getSigningCertificateHistory()`/`getApkContentsSigners()`) and replaces the
// returned array with one built from the *genuine* Play Store release's signing certificate
// (extracted and verified byte-for-byte against `apksigner verify --print-certs`'s independently
// computed SHA-256/SHA-1/MD5 digests of this worktree's pristine, unmodified
// `analysis/yono-sbi/bundle/extracted/base.apk` - see target-hunt.md for the extraction method),
// while skipping any class under a known third-party framework/vendor namespace unrelated to this
// app's own tamper detection (Google/GMS, AndroidX, Chromium, NPCI, Kotlin/OkHttp/Retrofit/Dagger,
// and the bundled Nuclei/HCL/InAppWebView modules) so those libraries' own, unrelated certificate
// checks are left untouched. `PackageManager.checkSignatures` is folded to SIGNATURE_MATCH as
// defense-in-depth for future app updates, matching Nai64ExtraPatches' `SpoofSignatureMatchPatch`
// technique, even though it currently has no call sites in this build.
//
// Limitation (documented, not hidden): this can only neutralize *static* bytecode call sites. If
// the real tamper check reads the certificate via raw reflection (`Method.invoke` on these same
// APIs, specifically to defeat exactly this kind of static-xref patching - a technique this app's
// own decoy `Runnable` classes already use for their own trigger path, per Target Hunt 3), this
// patch cannot intercept that. This was not found to be the case for the one concrete read site
// located, but the broader reaction's own call site also could not be found for the same reason.

package app.sbi.patches.rasp

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addFreeRegisters
import app.morphe.patcher.util.findMutableMethodOf
import app.sbi.patches.shared.Constants.COMPATIBILITY_SBI
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// The genuine Play Store release's X.509 signing certificate (DER, base64), extracted from the
// pristine `analysis/yono-sbi/bundle/extracted/base.apk`'s APK Signing Block v2 and verified to
// match `apksigner verify --print-certs`'s reported digests exactly:
// SHA-256 435776891f2ca214e3ed167c42f60e47d96fa49e0c9ea76dbd9936fa54f15f42
// SHA-1   8d32bdc898ef38d82dd9bfad714d92c99ba97a34
// Subject CN=LOTUS, OU=SBI GITC, O=SBI, L=NAVI MUMBAI, ST=MAHARASHTRA, C=IN
private const val ORIGINAL_CERT_BASE64 =
    "MIIDdTCCAl2gAwIBAgIEXd33uDANBgkqhkiG9w0BAQsFADBqMQswCQYDVQQGEwJJTjEUMBIGA1UE" +
    "CBMLTUFIQVJBU0hUUkExFDASBgNVBAcTC05BVkkgTVVNQkFJMQwwCgYDVQQKEwNTQkkxETAPBgNV" +
    "BAsTCFNCSSBHSVRDMQ4wDAYDVQQDEwVMT1RVUzAgFw0xNzA5MTMxNDA2MjFaGA8yMDY3MDkwMTE0" +
    "MDYyMVowajELMAkGA1UEBhMCSU4xFDASBgNVBAgTC01BSEFSQVNIVFJBMRQwEgYDVQQHEwtOQVZJ" +
    "IE1VTUJBSTEMMAoGA1UEChMDU0JJMREwDwYDVQQLEwhTQkkgR0lUQzEOMAwGA1UEAxMFTE9UVVMw" +
    "ggEiMA0GCSqGSIb3DQEBAQUAA4IBDwAwggEKAoIBAQChmL5m1Kr/UKJSv/+keI92Fh4AysOXlVSA" +
    "zi9UNO2/qcAXRvkjp50Bt3rDRM6IbPPe3qYgHEE4QJA8921f4AYUwLaWl86AyFfFwUODrxvqltv7" +
    "4FNSCWK+5RjS+ggLNbAyTqlkDYmVIG6/4rg0Yc1xVOP9elNM35IbJa7TeDCp+KAulgGpD/8m2+zl" +
    "iG2D/+KRPPQbgB+dWaVWfUQHcN/jknypoHOn7c1WjBcGfLNNekiBQAd/f04a1lykEmcAogJ6Lr2q" +
    "mVkastaDXdPwAVbKI/JB4LAqeqRy+GI6jRVKV1eg6wzOK6Mrxy/DbUHzJ0qFevc8ZtM5BWNGhBT2" +
    "HcpvAgMBAAGjITAfMB0GA1UdDgQWBBSkmzSq8rK6qrne5RyskcAzb1DLPzANBgkqhkiG9w0BAQsF" +
    "AAOCAQEAQyPavRJFhD9O/4SHFELwmqQK0dWPur/eEXtPt/hRVhtj3egFnWV3LHE59eDqaZbU5/Vz" +
    "bkQz1nugacZxnZ2RLeSrdbqLUSYZN6aevyhlDHW66864ak0ZFZgYN26iBbBU3vfy/3pmkL85kDUP" +
    "/m/E4RWZQq8gWkwxqrWRdpVH2wPTqr35zh9V6TjIdvUlyIaTgWM6CUaGPpEwWHejh0ZUDdwxCw80" +
    "DOP+7BiVkElreDQQomH/KxdBwWq+mMX1GUoftUdrTHDNee7yerUOmTYCInqnwiUa1XZ0ZH8HADBI" +
    "+EeE4feV76iY8fzxjfe7BTTHZHBxc9Nt9qHPi/evcCVRaw=="

private val SKIPPED_DEFINING_CLASS_PREFIXES = listOf(
    "Landroid/",
    "Landroidx/",
    "Lcom/google/",
    "Lorg/chromium/",
    "Lorg/npci/",
    "Lin/org/npci/",
    "Lkotlin/",
    "Lkotlinx/",
    "Lokhttp3/",
    "Lokio/",
    "Lretrofit2/",
    "Ldagger/",
    "Lcom/nuclei/",
    "Lcom/hcl/",
    "Lcom/pichillilorenzo/",
)

private fun isInScope(definingClass: String) =
    SKIPPED_DEFINING_CLASS_PREFIXES.none { definingClass.startsWith(it) }

@Suppress("unused")
val disableSignatureTamperCheckPatch = patch(
    name = "Spoof signing certificate for re-signed builds",
    description = "Makes every in-scope read of this app's own signing certificate " +
            "(SigningInfo.getSigningCertificateHistory()/getApkContentsSigners(), " +
            "PackageManager.checkSignatures) report the genuine Play Store release's " +
            "certificate instead of whatever is actually installed. This is needed because this " +
            "APK must be re-signed with a different key to apply any patch at all, which would " +
            "otherwise trip the app's build-tamper detection and crash it immediately on launch " +
            "(a real, working anti-repackaging check, not a false positive) - this patch " +
            "deliberately defeats that check so a legitimately re-signed/sideloaded build runs, " +
            "for users who already know exactly which patched build they are running. It does " +
            "not touch login, payment, or any server-side validation.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SBI)

    execute {
        classDefForEach { classDef ->
            if (!isInScope(classDef.type)) return@classDefForEach

            // Snapshot before iterating: a signatureReads match below calls addFreeRegisters,
            // which replaces the Method object in the class's own method collection to give it
            // more registers - mutating classDef.methods while iterating it live threw
            // ConcurrentModificationException for any class with such a match.
            classDef.methods.toList().forEach { method ->
                val implementation = method.implementation ?: return@forEach
                val instructions = implementation.instructions.toList()

                data class SignatureReadMatch(val callIndex: Int, val moveResultIndex: Int)
                data class CheckSignaturesMatch(val callIndex: Int, val moveResultIndex: Int)

                val signatureReads = mutableListOf<SignatureReadMatch>()
                val checkSignatures = mutableListOf<CheckSignaturesMatch>()

                for ((index, instruction) in instructions.withIndex()) {
                    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                        ?: continue

                    val isSignatureHistoryCall = reference.definingClass == "Landroid/content/pm/SigningInfo;" &&
                            (reference.name == "getSigningCertificateHistory" ||
                                    reference.name == "getApkContentsSigners") &&
                            reference.returnType == "[Landroid/content/pm/Signature;"
                    if (isSignatureHistoryCall) {
                        val next = instructions.getOrNull(index + 1)
                        if (next is OneRegisterInstruction) {
                            signatureReads += SignatureReadMatch(index, index + 1)
                        }
                        continue
                    }

                    val isCheckSignaturesCall = reference.definingClass == "Landroid/content/pm/PackageManager;" &&
                            reference.name == "checkSignatures" &&
                            reference.returnType == "I"
                    if (isCheckSignaturesCall) {
                        val next = instructions.getOrNull(index + 1)
                        if (next is OneRegisterInstruction) {
                            checkSignatures += CheckSignaturesMatch(index, index + 1)
                        }
                    }
                }

                if (signatureReads.isEmpty() && checkSignatures.isEmpty()) return@forEach

                val mutableClass = mutableClassDefBy(classDef)
                var mutableMethod = mutableClass.findMutableMethodOf(method)

                // checkSignatures(..)I -> fold to SIGNATURE_MATCH (0x0), highest index first so
                // earlier indices stay valid while inserting.
                //
                // Uses const/16, not const/4: const/4 is smali format 11n, whose register field is
                // only 4 bits (v0-v15). `register` here is an existing register of the target
                // method, which can be numbered arbitrarily high in a method with many locals -
                // const/16 (format 21s) has an 8-bit register field (v0-v255) and encodes the same
                // constant just as validly, so it is always safe to use instead.
                checkSignatures.sortedByDescending { it.moveResultIndex }.forEach { match ->
                    val register = (instructions[match.moveResultIndex] as OneRegisterInstruction).registerA
                    mutableMethod.addInstructions(
                        match.moveResultIndex + 1,
                        "const/16 v$register, 0x0"
                    )
                }

                // SigningInfo.getSigningCertificateHistory()/getApkContentsSigners() ->
                // replace the returned array with one built from the genuine release certificate.
                // Processed highest index first so earlier matches' indices stay valid.
                //
                // Built entirely with instruction formats that have no 4-bit register-field limit
                // (21c/21s/23x/3rc), and reads/writes the original call site's `register` only via
                // move-object/16 (format 22x, 8-bit destination). `register` is an existing register
                // of the target method and can be numbered arbitrarily high in a method with many
                // locals; non-range invokes (format 35c, e.g. invoke-static/invoke-direct) and
                // new-array/const-4 (formats 22c/11n) only have 4-bit register fields (v0-v15) and
                // would fail to assemble - as they did here before this fix, for some of this app's
                // methods with >16 registers - so every invoke below uses the /range form instead
                // (format 3rc, no per-register limit, only requires consecutive register numbers),
                // array construction goes through reflection (Array.newInstance) instead of
                // new-array to avoid format 22c's 4-bit fields, and 0/1 constants use const/16
                // (format 21s, 8-bit field) instead of const/4 (format 11n, 4-bit field).
                signatureReads.sortedByDescending { it.moveResultIndex }.forEach { match ->
                    val register = (instructions[match.moveResultIndex] as OneRegisterInstruction).registerA

                    val oldRegisterCount = mutableMethod.implementation!!.registerCount
                    val (newMethod, shift) = mutableMethod.addFreeRegisters(3)
                    mutableMethod = newMethod
                    // s0 < s1 < s2: consecutive, so every /range call below can use them in the
                    // exact ascending order its own arguments need.
                    val s0 = oldRegisterCount
                    val s1 = oldRegisterCount + 1
                    val s2 = oldRegisterCount + 2

                    mutableMethod.addInstructions(
                        match.moveResultIndex + 1 + shift,
                        """
                            const-string v$s1, "$ORIGINAL_CERT_BASE64"
                            const/16 v$s2, 0x0
                            invoke-static/range {v$s1 .. v$s2}, Landroid/util/Base64;->decode(Ljava/lang/String;I)[B
                            move-result-object v$s1
                            new-instance v$s0, Landroid/content/pm/Signature;
                            invoke-direct/range {v$s0 .. v$s1}, Landroid/content/pm/Signature;-><init>([B)V
                            const-class v$s1, Landroid/content/pm/Signature;
                            const/16 v$s2, 0x1
                            invoke-static/range {v$s1 .. v$s2}, Ljava/lang/reflect/Array;->newInstance(Ljava/lang/Class;I)Ljava/lang/Object;
                            move-result-object v$s1
                            check-cast v$s1, [Landroid/content/pm/Signature;
                            const/16 v$s2, 0x0
                            aput-object v$s0, v$s1, v$s2
                            move-object/16 v$register, v$s1
                        """.trimIndent()
                    )
                }
            }
        }
    }
}
