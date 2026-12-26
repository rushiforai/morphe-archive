package tools.phase1;

import com.android.apksig.ApkVerifier;
import com.android.apksig.apk.ApkUtils;
import com.android.apksig.util.DataSource;
import com.android.apksig.util.DataSources;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.X509Certificate;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * {@code tools/phase1 signed SIGNED}: the signature of a Manager output, and nothing else (CONTRACT
 * Independent audit and signing, G3). It checks neither the signer's identity nor G1.
 *
 * <p>Accepts exactly one verified v2 signer for Android API 26 and later, in a signing block that holds the
 * one v2 entry and optional format padding; no v3, v3.1 or v4 signature, no rotation, no source stamp, no
 * apksig error or warning, and not the original release signer. A v1 signature is optional: if any v1 file
 * (MANIFEST.MF or a signature file) is present, v1 must verify separately from API 19 with one signer, the
 * same signer, no ignored signer and no apksig error or warning, and the v1 files present must be exactly
 * MANIFEST.MF and that signer's signature and block files (the same predicate as tools/audit). Prints the
 * lowercase SHA-256 of the signer's DER certificate as the only line on stdout.
 */
final class Signed {
    private Signed() {}

    /** A signature that is not exactly one Manager signer; the reason goes to stderr. */
    static final class Rejected extends Exception {
        private static final long serialVersionUID = 1L;

        Rejected(String reason) {
            super(reason, null, false, false);
        }
    }

    /** The APK Signature Scheme v2 block ID. */
    static final int V2_BLOCK = 0x7109871a;
    /** The ID of the padding entry that aligns the block to 4096 bytes. */
    static final int PADDING_BLOCK = 0x42726577;
    /** The lowest Android version the Manager path supports: v2 is checked from here on. */
    static final int MANAGER_MIN_API = 26;
    /** The minimum SDK of the input, from which a retained v1 signature must verify. */
    static final int V1_MIN_API = 19;
    /** The highest Android version that verifies v1 signatures only. */
    static final int V1_ONLY_MAX_API = 23;

    /** Files of the v1 scheme (JAR signing) directly under META-INF, the manifest included. */
    private static final Pattern V1_FILE = Pattern.compile("META-INF/([^/]+\\.(SF|RSA|DSA|EC)|MANIFEST\\.MF)");

    /** The lowercase SHA-256 of the DER certificate of the only signer. */
    static String verify(Path apk) throws Rejected, IOException {
        List<Integer> ids = blockIds(apk);
        if (ids == null) throw new Rejected("unsigned: no APK Signing Block");
        if (ids.stream().filter(id -> id == V2_BLOCK).count() != 1) throw new Rejected("not exactly one v2 signature block entry");
        for (int id : ids) {
            if (id != V2_BLOCK && id != PADDING_BLOCK) throw new Rejected(String.format("unexpected signing block entry 0x%08x", id));
        }

        ApkVerifier.Result result = verifier(apk, MANAGER_MIN_API, Integer.MAX_VALUE);
        if (!result.isVerified() || !result.isVerifiedUsingV2Scheme()) throw new Rejected("v2 signature does not verify: " + result.getAllErrors());
        if (!result.getAllErrors().isEmpty()) throw new Rejected("apksig errors: " + result.getAllErrors());
        if (!warnings(result).isEmpty()) throw new Rejected("apksig warnings: " + warnings(result));
        if (result.isVerifiedUsingV3Scheme() || result.isVerifiedUsingV31Scheme() || result.isVerifiedUsingV4Scheme()
                || !result.getV3SchemeSigners().isEmpty() || !result.getV31SchemeSigners().isEmpty()
                || !result.getV4SchemeSigners().isEmpty()) {
            throw new Rejected("signature scheme other than v1 and v2");
        }
        if (result.getSigningCertificateLineage() != null) throw new Rejected("rotated signer");
        if (result.isSourceStampVerified() || result.getSourceStampInfo() != null) throw new Rejected("source stamp");
        if (result.getV2SchemeSigners().size() != 1) throw new Rejected("v2 signers: " + result.getV2SchemeSigners().size());
        if (result.getSignerCertificates().size() != 1) throw new Rejected("signers: " + result.getSignerCertificates().size());
        if (!result.getV1SchemeIgnoredSigners().isEmpty()) throw new Rejected("ignored v1 signers");
        String signer = sha256(result.getSignerCertificates().get(0));
        if (!signer.equals(sha256(result.getV2SchemeSigners().get(0).getCertificate()))) throw new Rejected("v2 signer differs from the signer");
        if (signer.equals(Pins.SIGNER_SHA256)) throw new Rejected("original release signer");

        Set<String> v1Files = v1Files(apk);
        if (!v1Files.isEmpty()) {
            ApkVerifier.Result v1 = verifier(apk, V1_MIN_API, V1_ONLY_MAX_API);
            if (!v1.isVerified() || !v1.isVerifiedUsingV1Scheme() || !v1.getAllErrors().isEmpty()) {
                throw new Rejected("v1 files " + v1Files + " but v1 does not verify from API " + V1_MIN_API + ": " + v1.getAllErrors());
            }
            if (!warnings(v1).isEmpty()) throw new Rejected("apksig v1 warnings: " + warnings(v1));
            if (v1.getV1SchemeSigners().size() != 1 || !v1.getV1SchemeIgnoredSigners().isEmpty()) {
                throw new Rejected("v1 signers: " + v1.getV1SchemeSigners().size() + " ignored: " + v1.getV1SchemeIgnoredSigners().size());
            }
            ApkVerifier.Result.V1SchemeSignerInfo info = v1.getV1SchemeSigners().get(0);
            if (!signer.equals(sha256(info.getCertificate()))) throw new Rejected("v1 signer differs from the v2 signer");
            Set<String> verified = new TreeSet<>(List.of("META-INF/MANIFEST.MF", info.getSignatureFileName(), info.getSignatureBlockFileName()));
            if (!v1Files.equals(verified)) throw new Rejected("v1 files " + v1Files + ", verified " + verified);
        }
        return signer;
    }

    private static ApkVerifier.Result verifier(Path apk, int min, int max) throws IOException {
        try {
            return new ApkVerifier.Builder(apk.toFile()).setMinCheckedPlatformVersion(min).setMaxCheckedPlatformVersion(max).build().verify();
        } catch (com.android.apksig.apk.ApkFormatException | NoSuchAlgorithmException e) {
            throw new IOException("apksig cannot parse the file", e);
        }
    }

    /** The warnings of the result and of each of its v1 and v2 signers. */
    private static List<ApkVerifier.IssueWithParams> warnings(ApkVerifier.Result result) {
        List<ApkVerifier.IssueWithParams> warnings = new java.util.ArrayList<>(result.getWarnings());
        result.getV1SchemeSigners().forEach(signer -> warnings.addAll(signer.getWarnings()));
        result.getV1SchemeIgnoredSigners().forEach(signer -> warnings.addAll(signer.getWarnings()));
        result.getV2SchemeSigners().forEach(signer -> warnings.addAll(signer.getWarnings()));
        return warnings;
    }

    /** The v1 files of the APK, by entry name. */
    private static Set<String> v1Files(Path apk) throws IOException {
        try (ZipFile zip = new ZipFile(apk.toFile())) {
            return Collections.list(zip.entries()).stream().map(ZipEntry::getName).filter(name -> V1_FILE.matcher(name).matches())
                    .collect(Collectors.toCollection(TreeSet::new));
        }
    }

    /**
     * The IDs of the ID-value pairs of the APK Signing Block, in order, or null if the file has none. The
     * block is read within its own declared bounds: two equal size fields and the magic, then the pairs.
     */
    static List<Integer> blockIds(Path apk) throws Rejected, IOException {
        try (RandomAccessFile file = new RandomAccessFile(apk.toFile(), "r")) {
            DataSource source = DataSources.asDataSource(file);
            ApkUtils.ZipSections sections;
            try {
                sections = ApkUtils.findZipSections(source);
            } catch (com.android.apksig.zip.ZipFormatException e) {
                throw new Rejected("not a ZIP file");
            }
            ApkUtils.ApkSigningBlock block;
            try {
                block = ApkUtils.findApkSigningBlock(source, sections);
            } catch (com.android.apksig.apk.ApkSigningBlockNotFoundException e) {
                return null;
            }
            long size = block.getContents().size();
            if (size < 32 || size > Integer.MAX_VALUE) throw new Rejected("signing block size out of range");
            ByteBuffer bytes = block.getContents().getByteBuffer(0, (int) size).order(ByteOrder.LITTLE_ENDIAN);
            long declared = bytes.getLong(0);
            if (declared != size - 8 || bytes.getLong((int) size - 24) != declared) throw new Rejected("signing block sizes disagree");
            List<Integer> ids = new java.util.ArrayList<>();
            int position = 8;
            int end = (int) size - 24;
            while (position < end) {
                if (end - position < 12) throw new Rejected("truncated signing block entry");
                long length = bytes.getLong(position);
                if (length < 4 || length > end - position - 8) throw new Rejected("signing block entry out of bounds");
                ids.add(bytes.getInt(position + 8));
                position += 8 + (int) length;
            }
            return List.copyOf(ids);
        }
    }

    private static String sha256(X509Certificate certificate) throws Rejected {
        try {
            return Preflight.sha256(certificate.getEncoded());
        } catch (GeneralSecurityException e) {
            throw new Rejected("unreadable signer certificate");
        }
    }
}
