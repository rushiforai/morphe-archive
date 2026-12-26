package tools.audit;

import com.android.apksig.ApkVerifier;
import com.android.apksig.util.DataSources;
import java.nio.ByteBuffer;
import java.security.cert.CertificateEncodingException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.regex.Pattern;

/**
 * Signature rules per output mode (CONTRACT *Independent audit and signing*). JVM output is unsigned: no APK
 * Signing Block, no v1 files. Manager output is verified with apksig from API 26 through the supported maximum:
 * exactly one v2 signer and one resulting signer, no v3/v3.1/v4, no rotation, the APK Signing Block holds only
 * the v2 block and format padding, and the signer's DER SHA-256 equals the reviewed MANAGER_SIGNER_SHA256 pin
 * (never the original release signer). v1 files, if present, are verified separately from API 19 and must name
 * the same single signer; they are the only META-INF files the output may add.
 */
final class Signers {
    static final String ORIGINAL_SIGNER = "9bd06727e62796c0130eb6dab39b73157451582cbd138e86c468acc395d14165";
    static final Pattern PIN = Pattern.compile("[0-9a-f]{64}");
    /** Files of the v1 scheme (JAR signing) anywhere directly under META-INF. */
    static final Pattern V1_FILE = Pattern.compile("META-INF/([^/]+\\.(SF|RSA|DSA|EC)|MANIFEST\\.MF)");
    private static final byte[] MAGIC = "APK Sig Block 42".getBytes(java.nio.charset.StandardCharsets.US_ASCII);
    static final long V2_BLOCK = 0x7109871aL;
    static final long PADDING_BLOCK = 0x42726577L;

    private Signers() {
    }

    /** The JVM output carries no signature of any scheme. */
    static void requireUnsigned(ZipArchive out, Consumer<String> report) {
        AuditFailure.require(out.gap().length == 0, "signer/jvm", "bytes between the entries and the central directory ("
                + out.gap().length + "), such as an APK Signing Block");
        for (String name : out.order) {
            AuditFailure.require(!V1_FILE.matcher(name).matches(), "signer/jvm", "v1 signature file " + name);
        }
        AuditFailure.require(out.commentLength == 0, "signer/jvm", "archive comment of " + out.commentLength + " bytes");
        report.accept("signature (jvm): unsigned, no signing block, no v1 files");
    }

    /**
     * Verifies the Manager output and returns the v1 files it may add (empty when unsigned by v1).
     *
     * @param pin the reviewed MANAGER_SIGNER_SHA256, or null when it is not set
     */
    static Set<String> requireManager(ZipArchive out, String pin, Consumer<String> report) {
        String c = "signer/manager";
        AuditFailure.require(pin != null, "signer/pin", "MANAGER_SIGNER_SHA256 is not set");
        AuditFailure.require(PIN.matcher(pin).matches(), "signer/pin", "MANAGER_SIGNER_SHA256 is not 64 lowercase hex digits");
        AuditFailure.require(!pin.equals(ORIGINAL_SIGNER), "signer/pin", "MANAGER_SIGNER_SHA256 is the original release signer");
        List<Long> blocks = signingBlock(out.gap(), out.dataEnd, c);
        AuditFailure.require(blocks.stream().filter(id -> id == V2_BLOCK).count() == 1, c, "APK Signing Block without exactly one v2 block");
        for (long id : blocks) {
            AuditFailure.require(id == V2_BLOCK || id == PADDING_BLOCK, c, "unknown signing block id 0x" + Long.toHexString(id));
        }
        AuditFailure.require(out.commentLength == 0, c, "archive comment of " + out.commentLength + " bytes");
        ApkVerifier.Result result = verify(out.bytes, 26, c);
        AuditFailure.require(result.isVerified() && !result.containsErrors(), c, "apksig: " + result.getAllErrors());
        AuditFailure.require(result.isVerifiedUsingV2Scheme() && result.getV2SchemeSigners().size() == 1, c,
                "not verified with exactly one v2 signer");
        AuditFailure.require(!result.isVerifiedUsingV3Scheme() && !result.isVerifiedUsingV31Scheme()
                && !result.isVerifiedUsingV4Scheme() && result.getV3SchemeSigners().isEmpty()
                && result.getV31SchemeSigners().isEmpty() && result.getSigningCertificateLineage() == null, c,
                "v3/v3.1/v4 signature or signer rotation");
        AuditFailure.require(result.getSignerCertificates().size() == 1, c,
                "resulting signers: " + result.getSignerCertificates().size());
        AuditFailure.require(!result.isSourceStampVerified(), c, "source stamp");
        X509Certificate signer = result.getSignerCertificates().get(0);
        String actual = fingerprint(signer, c);
        AuditFailure.require(!actual.equals(ORIGINAL_SIGNER), c, "output is signed by the original release signer");
        AuditFailure.require(actual.equals(pin), "signer/pin", "signer " + actual + " does not match MANAGER_SIGNER_SHA256");
        Set<String> v1 = new TreeSet<>();
        for (String name : out.order) if (V1_FILE.matcher(name).matches()) v1.add(name);
        if (!v1.isEmpty()) {
            ApkVerifier.Result legacy = verify(out.bytes, 19, c);
            AuditFailure.require(legacy.isVerified() && !legacy.containsErrors() && legacy.isVerifiedUsingV1Scheme(), c,
                    "v1 files present but v1 does not verify: " + legacy.getAllErrors());
            AuditFailure.require(legacy.getV1SchemeSigners().size() == 1 && legacy.getV1SchemeIgnoredSigners().isEmpty(), c,
                    "v1 signers " + legacy.getV1SchemeSigners().size() + ", ignored " + legacy.getV1SchemeIgnoredSigners().size());
            ApkVerifier.Result.V1SchemeSignerInfo info = legacy.getV1SchemeSigners().get(0);
            AuditFailure.require(fingerprint(info.getCertificate(), c).equals(actual), c, "v1 signer differs from the v2 signer");
            Set<String> expected = new TreeSet<>(List.of("META-INF/MANIFEST.MF", info.getSignatureFileName(),
                    info.getSignatureBlockFileName()));
            AuditFailure.require(v1.equals(expected), c, "v1 files " + v1 + ", verified " + expected);
        }
        report.accept("signature (manager): one v2 signer " + actual + " = MANAGER_SIGNER_SHA256, blocks "
                + hex(blocks) + ", v1 files " + v1);
        return v1;
    }

    private static ApkVerifier.Result verify(byte[] apk, int min, String c) {
        try {
            return new ApkVerifier.Builder(DataSources.asDataSource(ByteBuffer.wrap(apk))).setMinCheckedPlatformVersion(min)
                    .build().verify();
        } catch (Exception e) {
            throw new AuditFailure(c, "apksig cannot verify: " + e);
        }
    }

    static String fingerprint(X509Certificate certificate, String c) {
        try {
            return Pins.sha256(certificate.getEncoded());
        } catch (CertificateEncodingException e) {
            throw new AuditFailure(c, "certificate cannot be encoded");
        }
    }

    /**
     * The ids of the pairs of the APK Signing Block that ends {@code gap}. Before it, only zero padding is
     * allowed, fewer than 4096 bytes, that puts the block on a 4096-byte boundary of the file (apksig pads the
     * entries section so); {@code gapStart} is the file offset of the gap.
     */
    static List<Long> signingBlock(byte[] gap, long gapStart, String c) {
        AuditFailure.require(gap.length >= 32, c, "no APK Signing Block before the central directory");
        Bounded b = Bounded.of(gap, c);
        for (int i = 0; i < 16; i++) AuditFailure.require(gap[gap.length - 16 + i] == MAGIC[i], c, "signing block magic");
        long size = b.u32(gap.length - 24) | b.u32(gap.length - 20) << 32;
        AuditFailure.require(size >= 24 && size + 8 <= gap.length, c, "signing block size " + size + " outside the gap " + gap.length);
        int start = (int) (gap.length - size - 8);
        long head = b.u32(start) | b.u32(start + 4) << 32;
        AuditFailure.require(head == size, c, "signing block sizes disagree");
        for (int i = 0; i < start; i++) AuditFailure.require(gap[i] == 0, c, "non-zero bytes before the signing block");
        AuditFailure.require(start == 0 || (start < 4096 && (gapStart + start) % 4096 == 0), c,
                start + " padding bytes before the signing block do not align it to 4096");
        List<Long> ids = new ArrayList<>();
        long at = start + 8;
        while (at < gap.length - 24) {
            long length = b.u32(at) | b.u32(at + 4) << 32;
            AuditFailure.require(length >= 4 && at + 8 + length <= gap.length - 24, c, "signing block pair out of bounds");
            ids.add(b.u32(at + 8));
            at += 8 + length;
        }
        AuditFailure.require(at == gap.length - 24, c, "signing block pairs overrun");
        return ids;
    }

    private static String hex(List<Long> ids) {
        List<String> out = new ArrayList<>();
        for (long id : ids) out.add("0x" + Long.toHexString(id));
        return out.toString();
    }
}
