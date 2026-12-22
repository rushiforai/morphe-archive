/*
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 */
package app.hushpinterest.bundle;

import org.gradle.api.GradleException;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.Signature;
import java.security.spec.EdECPrivateKeySpec;
import java.security.spec.NamedParameterSpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/** What buildAndroid does to the release copy of the bundle once the Morphe plugin has built it. */
public final class BundleFile {
    /** The fixed length of a zip's end of central directory record, whose last two bytes are the comment's length. */
    private static final int END_RECORD = 22;

    /** A raw Ed25519 public key's fixed X.509 prefix, which Java's KeyFactory needs in front of it. */
    private static final byte[] ED25519_X509_PREFIX =
            {0x30, 0x2a, 0x30, 0x05, 0x06, 0x03, 0x2b, 0x65, 0x70, 0x03, 0x21, 0x00};

    private static final Pattern TIMESTAMP = Pattern.compile("(?m)^Timestamp: [0-9]+");

    private BundleFile() {
    }

    private record Entry(String name, byte[] content, long time, int method) {
    }

    /**
     * Rewrites the bundle with the timestamp pinned, leaving everything else as it was.
     *
     * <p>Every entry is written again rather than copied compressed, because the zip API offers no
     * way to move compressed bytes across without decoding them. That makes the output differ from
     * what the plugin first wrote, which does not matter: what matters is that two runs of this
     * produce the same bytes, and they do, because nothing here reads a clock.
     *
     * <p>Every entry also gets the manifest entry's time. Gradle writes all of the jar's entries
     * at one fixed time, but the patches plugin (2.2.0 and later) adds
     * META-INF/morphe/patch-classes to the finished jar stamped with the clock, which kept the
     * build time in the bundle and gave two builds of one commit different hashes.
     */
    public static void pinTimestamp(File bundle, long epochSeconds) throws IOException {
        String manifestName = "META-INF/MANIFEST.MF";
        List<Entry> entries = new ArrayList<>();
        Entry manifest = null;
        try (ZipFile zip = new ZipFile(bundle)) {
            for (ZipEntry stored : Collections.list(zip.entries())) {
                byte[] content = zip.getInputStream(stored).readAllBytes();
                Entry entry = new Entry(stored.getName(), content, stored.getTime(), stored.getMethod());
                entries.add(entry);
                if (entry.name.equals(manifestName)) manifest = entry;
            }
        }
        if (manifest == null) throw new GradleException("The bundle has no " + manifestName + ": " + bundle);

        String stamp = "Timestamp: " + epochSeconds * 1000L;
        String pinned = TIMESTAMP.matcher(new String(manifest.content, StandardCharsets.UTF_8)).replaceAll(stamp);
        if (!pinned.contains(stamp)) {
            throw new GradleException("The bundle manifest has no Timestamp line to pin: " + bundle);
        }

        ByteArrayOutputStream rebuilt = new ByteArrayOutputStream();
        try (ZipOutputStream out = new ZipOutputStream(rebuilt)) {
            for (Entry entry : entries) {
                byte[] content = entry == manifest ? pinned.getBytes(StandardCharsets.UTF_8) : entry.content;
                ZipEntry written = new ZipEntry(entry.name);
                written.setTime(manifest.time);
                written.setMethod(entry.method);
                if (entry.method == ZipEntry.STORED) {
                    CRC32 crc = new CRC32();
                    crc.update(content);
                    written.setSize(content.length);
                    written.setCrc(crc.getValue());
                }
                out.putNextEntry(written);
                out.write(content);
                out.closeEntry();
            }
        }
        Files.write(bundle.toPath(), rebuilt.toByteArray());
    }

    /**
     * Signs the bundle with MorpheSig1, the signature morphe-patcher's PatchBundleSignature checks and
     * Morphe Manager pins per source: Ed25519 over "MorpheSig1" and the SHA-256 of the archive with an
     * empty comment, stored in the zip comment as "MorpheSig1 &lt;public key&gt; &lt;signature&gt;".
     *
     * <p>pinTimestamp rewrites the release copy, so it's signed after the pin and before its
     * checksum. The key is the Base64 raw private seed in HUSHPINTEREST_BUNDLE_SIGNING_KEY (the User
     * variable scripts/release/release.ps1 imports) or else MORPHE_SIGNING_KEY. It's never a file in
     * the tree. Without one the bundle stays unsigned, and the release refuses that. Any earlier
     * comment is dropped before hashing, so a rerun never signs stale bytes, and Ed25519 is
     * deterministic, so a rebuild gets the same bytes. A key that isn't the one morphe-signing.pub
     * publishes stops the build, since Manager would pin it for good.
     */
    public static void sign(File bundle, String privateKey, String publicKey)
            throws IOException, GeneralSecurityException {
        byte[] bytes = Files.readAllBytes(bundle.toPath());
        int end = endRecord(bytes);
        if (end < 0) throw new GradleException(bundle + " is not a zip archive");
        byte[] unsigned = Arrays.copyOf(bytes, end + END_RECORD);
        unsigned[end + 20] = 0;
        unsigned[end + 21] = 0;
        if (privateKey == null || privateKey.isBlank()) {
            if (unsigned.length != bytes.length) Files.write(bundle.toPath(), unsigned);
            return;
        }

        byte[] message = join("MorpheSig1".getBytes(StandardCharsets.US_ASCII),
                MessageDigest.getInstance("SHA-256").digest(unsigned));
        byte[] seed;
        try {
            seed = Base64.getDecoder().decode(privateKey.trim());
        } catch (IllegalArgumentException notBase64) {
            throw new GradleException("The bundle signing key is not Base64");
        }
        if (seed.length != 32) throw new GradleException("The bundle signing key is not a raw Ed25519 key");
        KeyFactory keys = KeyFactory.getInstance("Ed25519");
        Signature signer = Signature.getInstance("Ed25519");
        signer.initSign(keys.generatePrivate(new EdECPrivateKeySpec(NamedParameterSpec.ED25519, seed)));
        signer.update(message);
        byte[] signature = signer.sign();

        Signature check = Signature.getInstance("Ed25519");
        check.initVerify(keys.generatePublic(new X509EncodedKeySpec(
                join(ED25519_X509_PREFIX, Base64.getDecoder().decode(publicKey)))));
        check.update(message);
        if (!check.verify(signature)) {
            throw new GradleException("The bundle signing key is not the key morphe-signing.pub publishes");
        }

        byte[] comment = ("MorpheSig1 " + publicKey + " " + Base64.getEncoder().encodeToString(signature))
                .getBytes(StandardCharsets.US_ASCII);
        unsigned[end + 20] = (byte) comment.length;
        unsigned[end + 21] = (byte) (comment.length >> 8);
        Files.write(bundle.toPath(), join(unsigned, comment));
    }

    /** Where the end of central directory record starts: the last one whose comment reaches the end, or -1. */
    private static int endRecord(byte[] bytes) {
        for (int at = bytes.length - END_RECORD; at >= Math.max(0, bytes.length - END_RECORD - 0xFFFF); at--) {
            if (bytes[at] == 0x50 && bytes[at + 1] == 0x4b && bytes[at + 2] == 5 && bytes[at + 3] == 6
                    && ((bytes[at + 20] & 0xFF) | (bytes[at + 21] & 0xFF) << 8) == bytes.length - at - END_RECORD) {
                return at;
            }
        }
        return -1;
    }

    private static byte[] join(byte[] first, byte[] second) {
        byte[] joined = Arrays.copyOf(first, first.length + second.length);
        System.arraycopy(second, 0, joined, first.length, second.length);
        return joined;
    }
}
