package tools.phase1;

import com.android.apksig.ApkVerifier;
import com.reandroid.arsc.chunk.xml.AndroidManifestBlock;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.cert.X509Certificate;
import java.util.HexFormat;
import java.util.List;
import java.util.zip.ZipFile;

/**
 * External verification of the selected file, outside the patcher: its exact SHA-256, and an apksig
 * verified v1 and v2 signature by the pinned signer alone. Inside the patcher only claims can be read.
 */
final class Preflight {
    private Preflight() {}

    /** What the verified file declares, to match against the bundle's compatibility. */
    record Claims(String packageName, String versionName, long versionCode, String signerSha256, String sha256) {}

    /** Verifies the file in this order: hash, signature, signer. */
    static Claims verify(Path apk) throws Mg1, IOException {
        String sha256 = sha256(apk);
        Mg1.require(Pins.RELEASES.stream().anyMatch(release -> release.sha256().equals(sha256)), "external", "hash");
        ApkVerifier.Result result = verifySignature(apk);
        Mg1.require(signatureVerified(result), "external", "signature");
        Mg1.require(onlyPinnedSigner(result), "external", "signer-pin");

        try (ZipFile zip = new ZipFile(apk.toFile()); InputStream stream = zip.getInputStream(zip.getEntry("AndroidManifest.xml"))) {
            AndroidManifestBlock manifest = AndroidManifestBlock.load(new ByteArrayInputStream(stream.readAllBytes()));
            Integer versionCode = manifest.getVersionCode();
            if (versionCode == null) throw new IOException("The verified file declares no version code");
            return new Claims(manifest.getPackageName(), manifest.getVersionName(), Integer.toUnsignedLong(versionCode), Pins.SIGNER_SHA256, sha256);
        }
    }

    /** Runs apksig on the file. A file apksig cannot parse is an infrastructure failure, not a rejection. */
    static ApkVerifier.Result verifySignature(Path apk) throws IOException {
        try {
            return new ApkVerifier.Builder(apk.toFile()).build().verify();
        } catch (com.android.apksig.apk.ApkFormatException | NoSuchAlgorithmException e) {
            throw new IOException("apksig cannot parse the file", e);
        }
    }

    /** Verified with both v1 and v2, without errors and without v3 or later schemes. */
    static boolean signatureVerified(ApkVerifier.Result result) {
        return result.isVerified()
                && result.isVerifiedUsingV1Scheme()
                && result.isVerifiedUsingV2Scheme()
                && !result.isVerifiedUsingV3Scheme()
                && !result.isVerifiedUsingV31Scheme()
                && !result.isVerifiedUsingV4Scheme()
                && result.getErrors().isEmpty();
    }

    /** Exactly one signer, the pinned one, under v1 and v2 alike. */
    static boolean onlyPinnedSigner(ApkVerifier.Result result) {
        List<X509Certificate> signers = result.getSignerCertificates();
        return signers.size() == 1
                && result.getV1SchemeSigners().size() == 1
                && result.getV2SchemeSigners().size() == 1
                && sha256(encoded(signers.get(0))).equals(Pins.SIGNER_SHA256)
                && sha256(encoded(result.getV1SchemeSigners().get(0).getCertificate())).equals(Pins.SIGNER_SHA256)
                && sha256(encoded(result.getV2SchemeSigners().get(0).getCertificate())).equals(Pins.SIGNER_SHA256);
    }

    private static byte[] encoded(X509Certificate certificate) {
        try {
            return certificate.getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Unreadable signer certificate", e);
        }
    }

    static String sha256(byte[] bytes) {
        return HexFormat.of().formatHex(digest().digest(bytes));
    }

    static String sha256(Path file) throws IOException {
        MessageDigest digest = digest();
        try (InputStream input = Files.newInputStream(file)) {
            byte[] buffer = new byte[1 << 16];
            for (int read; (read = input.read(buffer)) >= 0; ) digest.update(buffer, 0, read);
        }
        return HexFormat.of().formatHex(digest.digest());
    }

    private static MessageDigest digest() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
