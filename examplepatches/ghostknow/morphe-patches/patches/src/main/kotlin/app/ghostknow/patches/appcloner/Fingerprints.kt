package app.ghostknow.patches.appcloner

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * The DexProtector anti-tamper certificate check.
 *
 * App Cloner Premium & Add-ons is packed with DexProtector 17.0.2. The real app
 * classes (MainActivity, PurchaseActivity, the billing/premium logic, ...) live in
 * the encrypted `assets/assets.dat` payload and are decrypted at runtime by
 * `libdexprotector.so`; only two host classes remain visible in the DEX:
 *
 *   - `Lcom/applisto/appcloner/premium/ProtectedMainApplication;`  (the Application)
 *   - `Lcom/applisto/appcloner/premium/ha;`                        (native dispatcher)
 *
 * `ProtectedMainApplication.b()V` is the certificate self-check. It is plain
 * (non-native) bytecode that computes the SHA-256 of the APK's signing certificate
 * and compares it against the hard-coded AppListo certificate digest:
 *
 *     const-string v0, "SHA-256"
 *     ... MessageDigest.getInstance("SHA-256") ...
 *     ... PackageManager.getPackageInfo(packageName, 64).signatures ...
 *     ... new BigInteger(1, digest).toString(16) ...
 *     const-string v0, "f76b40a563b1d9d3f6afbb7944c9fa09e5a20ca84573349c54f33c8c32f5827d"
 *     invoke-virtual {v0, v1}, Ljava/lang/String;->equals(...)Z
 *     move-result v4
 *     if-nez v4, :mismatch        ; v4 == 0 (no match) -> throw
 *     ...
 *     :mismatch
 *     new-instance v4, Ljava/lang/RuntimeException;
 *     ... "Certificate mismatch. Expecting sha256[...] current sha256[...]" ...
 *     throw v4
 *     :ok
 *     return-void
 *
 * `b()` is called from `attachBaseContext()`, so a certificate mismatch aborts the
 * app during Application creation. Because Morphe re-signs the patched APK with its
 * own key, the certificate no longer matches AppListo's and the app would crash with
 * `java.lang.RuntimeException: Certificate mismatch ...` unless this check is
 * neutralised.
 *
 * The fingerprint matches the method purely by shape — a private, non-static, void
 * method with no parameters in the host class whose body loads the AppListo
 * certificate SHA-256 — so it survives DexProtector version bumps that keep the
 * host class name and the certificate digest stable.
 */
internal object CertificateCheckFingerprint : Fingerprint(
    definingClass = "Lcom/applisto/appcloner/premium/ProtectedMainApplication;",
    name = "b",
    // b()V is a plain private instance method (access flags == 0x2, i.e. PRIVATE only:
    // not static, not final, not synthetic). accessFlags compares all bits exactly, so the
    // complete flag set must be declared; isStatic cannot be combined with accessFlags.
    accessFlags = listOf(AccessFlags.PRIVATE),
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        // The hard-coded expected certificate digest the method compares against.
        string("f76b40a563b1d9d3f6afbb7944c9fa09e5a20ca84573349c54f33c8c32f5827d"),
    ),
)