package dev.cliplink.extension.core;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Arrays;

/**
 * The long-term identity of this phone: a device ID, an EC P-256 key, and a self-signed certificate.
 *
 * <p>Files in the directory: {@code device-id.txt}, {@code cert.der}, {@code key.der} (PKCS#8).
 * {@code device-id.txt} is written last. It marks a complete identity. The key file gets
 * owner-only permissions where the platform supports it. The identity never changes after it is
 * created, because a desktop pins the fingerprint.
 */
public final class Identity {
    static final String ID_FILE = "device-id.txt";
    static final String CERT_FILE = "cert.der";
    static final String KEY_FILE = "key.der";
    private static final String COMMON_NAME = "Clipboard Link";

    private final String deviceId;
    private final byte[] certificateDer;
    private final X509Certificate certificate;
    private final PrivateKey privateKey;
    private final String fingerprint;

    private Identity(String deviceId, byte[] certificateDer, X509Certificate certificate,
            PrivateKey privateKey) {
        this.deviceId = deviceId;
        this.certificateDer = certificateDer;
        this.certificate = certificate;
        this.privateKey = privateKey;
        this.fingerprint = Hex.sha256Hex(certificateDer);
    }

    /**
     * Loads the identity from {@code dir}. It creates a new identity when no complete identity is there.
     *
     * @throws IOException when the files are damaged or cannot be written
     */
    public static Identity loadOrCreate(File dir, SecureRandom random) throws IOException {
        if (!dir.isDirectory() && !dir.mkdirs() && !dir.isDirectory()) {
            throw new IOException("cannot create the identity directory");
        }
        restrict(dir);
        File idFile = new File(dir, ID_FILE);
        if (idFile.exists()) {
            return load(dir);
        }
        return create(dir, random);
    }

    private static Identity create(File dir, SecureRandom random) throws IOException {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("EC");
            generator.initialize(new ECGenParameterSpec("secp256r1"), random);
            KeyPair keyPair = generator.generateKeyPair();
            byte[] certDer = X509Builder.selfSigned(keyPair, COMMON_NAME, random);
            String deviceId = DeviceIds.generate(random);
            writeAtomic(new File(dir, KEY_FILE), keyPair.getPrivate().getEncoded());
            writeAtomic(new File(dir, CERT_FILE), certDer);
            writeAtomic(new File(dir, ID_FILE), deviceId.getBytes(StandardCharsets.US_ASCII));
            return load(dir);
        } catch (GeneralSecurityException e) {
            throw new IOException("cannot create the identity: " + e.getMessage(), e);
        }
    }

    private static Identity load(File dir) throws IOException {
        String deviceId = new String(readAll(new File(dir, ID_FILE)), StandardCharsets.US_ASCII).trim();
        if (!DeviceIds.isValid(deviceId)) {
            throw new IOException("the device ID file is damaged");
        }
        byte[] certDer = readAll(new File(dir, CERT_FILE));
        byte[] keyDer = readAll(new File(dir, KEY_FILE));
        try {
            X509Certificate certificate = (X509Certificate) CertificateFactory.getInstance("X.509")
                    .generateCertificate(new ByteArrayInputStream(certDer));
            PrivateKey key = KeyFactory.getInstance("EC").generatePrivate(new PKCS8EncodedKeySpec(keyDer));
            checkPair(certificate, key);
            return new Identity(deviceId, certDer, certificate, key);
        } catch (GeneralSecurityException e) {
            throw new IOException("the identity files are damaged", e);
        } finally {
            Arrays.fill(keyDer, (byte) 0);
        }
    }

    /** Signs a test value with the key and checks it with the certificate. */
    private static void checkPair(X509Certificate certificate, PrivateKey key) throws GeneralSecurityException {
        byte[] probe = "clink-identity-check".getBytes(StandardCharsets.US_ASCII);
        Signature signer = Signature.getInstance("SHA256withECDSA");
        signer.initSign(key);
        signer.update(probe);
        byte[] signature = signer.sign();
        Signature verifier = Signature.getInstance("SHA256withECDSA");
        verifier.initVerify(certificate.getPublicKey());
        verifier.update(probe);
        if (!verifier.verify(signature)) {
            throw new GeneralSecurityException("the key does not match the certificate");
        }
    }

    public String deviceId() {
        return deviceId;
    }

    /** SHA-256 of the certificate DER as 64 lowercase hex characters. */
    public String fingerprint() {
        return fingerprint;
    }

    /** A copy of the certificate DER bytes. */
    public byte[] certificateDer() {
        return certificateDer.clone();
    }

    public X509Certificate certificate() {
        return certificate;
    }

    /** The private key. It must stay inside the process. */
    PrivateKey privateKey() {
        return privateKey;
    }

    @Override
    public String toString() {
        return "Identity(" + deviceId + ")";
    }

    // ---------------------------------------------------------------------------------------
    // File helpers (also used by FilePairedStore)
    // ---------------------------------------------------------------------------------------

    static byte[] readAll(File file) throws IOException {
        if (!file.isFile()) {
            throw new IOException("missing file " + file.getName());
        }
        long length = file.length();
        if (length > 1_000_000L) {
            throw new IOException("file is too large " + file.getName());
        }
        byte[] data = new byte[(int) length];
        java.io.FileInputStream in = new java.io.FileInputStream(file);
        try {
            int done = 0;
            while (done < data.length) {
                int count = in.read(data, done, data.length - done);
                if (count < 0) {
                    throw new IOException("short read " + file.getName());
                }
                done += count;
            }
        } finally {
            in.close();
        }
        return data;
    }

    /** Writes to a temporary file, then renames it. Sets owner-only permissions. */
    static void writeAtomic(File target, byte[] data) throws IOException {
        File temp = new File(target.getParentFile(), target.getName() + ".tmp");
        FileOutputStream out = new FileOutputStream(temp);
        try {
            restrict(temp);
            out.write(data);
            out.getFD().sync();
        } finally {
            out.close();
        }
        if (!temp.renameTo(target)) {
            // Some platforms do not replace an existing file with a rename.
            if (target.exists() && !target.delete()) {
                throw new IOException("cannot replace " + target.getName());
            }
            if (!temp.renameTo(target)) {
                throw new IOException("cannot rename " + temp.getName());
            }
        }
        restrict(target);
    }

    /** Removes access for group and others where the platform supports it. */
    static void restrict(File file) {
        file.setReadable(false, false);
        file.setWritable(false, false);
        file.setExecutable(false, false);
        file.setReadable(true, true);
        file.setWritable(true, true);
        if (file.isDirectory()) {
            file.setExecutable(true, true);
        }
    }
}
