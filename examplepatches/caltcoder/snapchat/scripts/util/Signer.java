package util;

import org.bouncycastle.crypto.generators.Ed25519KeyPairGenerator;
import org.bouncycastle.crypto.params.Ed25519KeyGenerationParameters;
import org.bouncycastle.crypto.params.Ed25519PrivateKeyParameters;
import org.bouncycastle.crypto.params.Ed25519PublicKeyParameters;
import org.bouncycastle.crypto.signers.Ed25519Signer;
import org.bouncycastle.crypto.AsymmetricCipherKeyPair;
import java.io.*;
import java.security.*;
import java.util.Base64;

public class Signer {
    private static final String MAGIC = "MorpheSig1";
    private static final int EOCD_SIGNATURE = 0x06054b50;
    private static final int EOCD_SIZE = 22;
    private static final int MAX_COMMENT_SIZE = 0xFFFF;
    private static final Base64.Encoder encoder = Base64.getEncoder();
    private static final Base64.Decoder decoder = Base64.getDecoder();

    public static String[] generateKeyPair() {
        Ed25519KeyPairGenerator gen = new Ed25519KeyPairGenerator();
        gen.init(new Ed25519KeyGenerationParameters(new SecureRandom()));
        AsymmetricCipherKeyPair pair = gen.generateKeyPair();
        String priv = encoder.encodeToString(((Ed25519PrivateKeyParameters) pair.getPrivate()).getEncoded());
        String pub = encoder.encodeToString(((Ed25519PublicKeyParameters) pair.getPublic()).getEncoded());
        return new String[]{priv, pub};
    }

    public static String sign(File file, String privateKey) throws Exception {
        try (RandomAccessFile archive = new RandomAccessFile(file, "rw")) {
            Ed25519PrivateKeyParameters key = new Ed25519PrivateKeyParameters(decoder.decode(privateKey.trim()), 0);
            String publicKey = encoder.encodeToString(key.generatePublicKey().getEncoded());

            Long offset = commentOffset(archive);
            if (offset == null || offset != archive.length()) {
                throw new IllegalArgumentException(file + " is already signed or not a zip archive");
            }

            Ed25519Signer signer = new Ed25519Signer();
            signer.init(true, key);
            byte[] msg = message(archive, archive.length());
            signer.update(msg, 0, msg.length);
            byte[] signature = signer.generateSignature();

            byte[] comment = (MAGIC + " " + publicKey + " " + encoder.encodeToString(signature)).getBytes("US-ASCII");
            archive.seek(archive.length() - 2);
            archive.write(comment.length & 0xFF);
            archive.write((comment.length >> 8) & 0xFF);
            archive.write(comment);

            return publicKey;
        }
    }

    public static String verify(File file) throws Exception {
        try (RandomAccessFile archive = new RandomAccessFile(file, "r")) {
            Long offset = commentOffset(archive);
            if (offset == null) throw new IOException(file + " is not a whole zip archive");
            byte[] commentBytes = new byte[(int)(archive.length() - offset)];
            archive.seek(offset);
            archive.readFully(commentBytes);
            String comment = new String(commentBytes, "US-ASCII");
            if (!comment.startsWith(MAGIC + " ")) return null;

            String[] parts = comment.split(" ");
            if (parts.length != 3) throw new SecurityException("Malformed signature");
            Ed25519PublicKeyParameters pub = new Ed25519PublicKeyParameters(decoder.decode(parts[1]), 0);
            byte[] sig = decoder.decode(parts[2]);

            Ed25519Signer verifier = new Ed25519Signer();
            verifier.init(false, pub);
            byte[] msg = message(archive, offset);
            verifier.update(msg, 0, msg.length);
            if (!verifier.verifySignature(sig)) {
                throw new SecurityException("Signature verification failed");
            }
            return parts[1];
        }
    }

    public static String fingerprint(String publicKey) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(decoder.decode(publicKey));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            sb.append(String.format("%02x", digest[i]));
            if (i % 2 == 1 && i < 7) sb.append(" ");
        }
        return sb.toString();
    }

    private static byte[] message(RandomAccessFile archive, long commentOffset) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        archive.seek(0);
        long remaining = commentOffset - 2;
        byte[] buffer = new byte[64 * 1024];
        while (remaining > 0) {
            int read = archive.read(buffer, 0, (int)Math.min(buffer.length, remaining));
            if (read < 0) break;
            digest.update(buffer, 0, read);
            remaining -= read;
        }
        digest.update(new byte[2]);
        byte[] hash = digest.digest();
        byte[] magicBytes = MAGIC.getBytes("US-ASCII");
        byte[] result = new byte[magicBytes.length + hash.length];
        System.arraycopy(magicBytes, 0, result, 0, magicBytes.length);
        System.arraycopy(hash, 0, result, magicBytes.length, hash.length);
        return result;
    }

    private static Long commentOffset(RandomAccessFile archive) throws Exception {
        long length = archive.length();
        if (length < EOCD_SIZE) return null;
        int tailSize = (int)Math.min(length, (long)(EOCD_SIZE + MAX_COMMENT_SIZE));
        byte[] tail = new byte[tailSize];
        archive.seek(length - tailSize);
        archive.readFully(tail);

        for (int start = tailSize - EOCD_SIZE; start >= 0; start--) {
            int sig = getInt(tail, start, 4);
            int commentLen = getInt(tail, start + EOCD_SIZE - 2, 2);
            if (sig == EOCD_SIGNATURE && commentLen == tailSize - start - EOCD_SIZE) {
                return length - tailSize + start + EOCD_SIZE;
            }
        }
        return null;
    }

    private static int getInt(byte[] b, int offset, int bytes) {
        int val = 0;
        for (int i = 0; i < bytes; i++) {
            val |= ((b[offset + i] & 0xFF) << (8 * i));
        }
        return val;
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.out.println("Usage: Signer <keygen|sign|verify|fingerprint> [args...]");
            return;
        }
        String cmd = args[0];
        if ("keygen".equals(cmd)) {
            String[] kp = generateKeyPair();
            File privFile = new File(args[1]);
            File pubFile = new File(args[2]);
            try (FileWriter fw = new FileWriter(privFile)) { fw.write(kp[0] + "\n"); }
            try (FileWriter fw = new FileWriter(pubFile)) { fw.write(kp[1] + "\n"); }
            System.out.println("Public key: " + kp[1]);
            System.out.println("Fingerprint: " + fingerprint(kp[1]));
        } else if ("sign".equals(cmd)) {
            File zip = new File(args[1]);
            String priv = new BufferedReader(new FileReader(args[2])).readLine().trim();
            String pub = sign(zip, priv);
            System.out.println("Signed: " + pub);
            System.out.println("Fingerprint: " + fingerprint(pub));
        } else if ("verify".equals(cmd)) {
            File zip = new File(args[1]);
            String pub = verify(zip);
            System.out.println("Verified: " + pub);
            if (pub != null) System.out.println("Fingerprint: " + fingerprint(pub));
        } else if ("fingerprint".equals(cmd)) {
            System.out.println(fingerprint(args[1]));
        }
    }
}
