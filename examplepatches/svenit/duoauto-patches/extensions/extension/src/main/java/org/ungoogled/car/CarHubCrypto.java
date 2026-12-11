package org.ungoogled.car;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/** The DuoAuto server's request signature and its encrypted probe envelope (CHB2, AES-256-GCM). */
final class CarHubCrypto {
    private static final byte[] MAGIC = {'C', 'H', 'B', '2'};
    private static final int HEADER = 10, NONCE = 12;
    private static final SecureRandom RANDOM = new SecureRandom();

    private CarHubCrypto() {
    }

    static String timestamp() {
        return String.valueOf(System.currentTimeMillis() / 1000L);
    }

    /** hex(HMAC-SHA256(secret, timestamp + "." + body)) */
    static String sign(String secret, String timestamp, String body) throws GeneralSecurityException {
        byte[] mac = hmac(secret.getBytes(StandardCharsets.UTF_8),
                (timestamp + "." + body).getBytes(StandardCharsets.UTF_8));
        StringBuilder hex = new StringBuilder(mac.length * 2);
        for (byte b : mac) hex.append(Character.forDigit((b >> 4) & 0xF, 16)).append(Character.forDigit(b & 0xF, 16));
        return hex.toString();
    }

    static byte[] seal(byte[] plain, String token, String deviceId, String timestamp) throws GeneralSecurityException {
        byte[] nonce = new byte[NONCE];
        RANDOM.nextBytes(nonce);
        Cipher cipher = cipher(Cipher.ENCRYPT_MODE, token, nonce, deviceId, timestamp);
        byte[] sealed = cipher.doFinal(plain);
        return ByteBuffer.allocate(HEADER + NONCE + sealed.length).order(ByteOrder.LITTLE_ENDIAN)
                .put(MAGIC).put((byte) 1).put((byte) NONCE).putInt(sealed.length).put(nonce).put(sealed).array();
    }

    static byte[] open(byte[] envelope, String token, String deviceId, String timestamp) throws GeneralSecurityException {
        if (envelope.length < HEADER + NONCE + 16 || !Arrays.equals(Arrays.copyOf(envelope, 4), MAGIC)
                || envelope[4] != 1 || envelope[5] != NONCE) throw new GeneralSecurityException("not a CHB2 envelope");
        int length = ByteBuffer.wrap(envelope, 6, 4).order(ByteOrder.LITTLE_ENDIAN).getInt();
        if (length != envelope.length - HEADER - NONCE) throw new GeneralSecurityException("bad CHB2 length");
        byte[] nonce = Arrays.copyOfRange(envelope, HEADER, HEADER + NONCE);
        return cipher(Cipher.DECRYPT_MODE, token, nonce, deviceId, timestamp)
                .doFinal(envelope, HEADER + NONCE, length);
    }

    private static Cipher cipher(int mode, String token, byte[] nonce, String deviceId, String timestamp)
            throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(mode, new SecretKeySpec(key(token), "AES"), new GCMParameterSpec(128, nonce));
        cipher.updateAAD(("CHB2:" + deviceId + ":" + timestamp).getBytes(StandardCharsets.UTF_8));
        return cipher;
    }

    /** HKDF-SHA256(token, salt "carhub-probe-v2", info "traffic-alerts"), 32 bytes: one expand block. */
    private static byte[] key(String token) throws GeneralSecurityException {
        byte[] prk = hmac("carhub-probe-v2".getBytes(StandardCharsets.US_ASCII), token.getBytes(StandardCharsets.UTF_8));
        byte[] info = "traffic-alerts".getBytes(StandardCharsets.US_ASCII);
        byte[] block = Arrays.copyOf(info, info.length + 1);
        block[info.length] = 1;
        return hmac(prk, block);
    }

    private static byte[] hmac(byte[] key, byte[] data) throws GeneralSecurityException {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key, "HmacSHA256"));
        return mac.doFinal(data);
    }
}
