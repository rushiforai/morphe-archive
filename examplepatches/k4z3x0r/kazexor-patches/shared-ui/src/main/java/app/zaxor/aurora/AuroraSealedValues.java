/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.aurora;

import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/** Mỗi giá trị riêng tư được xác thực cùng tên tùy chọn, bằng khóa riêng của ứng dụng. */
public final class AuroraSealedValues {
    public static final String PREFIX = "kx-sealed-v1:";
    private final String alias;
    private volatile SecretKey cachedKey;

    public AuroraSealedValues(String alias) {
        this.alias = alias;
    }

    private synchronized SecretKey key() throws GeneralSecurityException {
        if (cachedKey != null) return cachedKey;
        KeyStore store = KeyStore.getInstance("AndroidKeyStore");
        try {
            store.load(null);
        } catch (java.io.IOException failure) {
            throw new GeneralSecurityException(failure);
        }
        SecretKey existing = (SecretKey) store.getKey(alias, null);
        if (existing != null) return cachedKey = existing;
        KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        generator.init(new KeyGenParameterSpec.Builder(alias,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256).build());
        return cachedKey = generator.generateKey();
    }

    public String encode(String name, String value) throws GeneralSecurityException {
        if (value == null || value.isEmpty()) return value;
        return seal(name, value, key());
    }

    public static String seal(String name, String value, SecretKey key) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, key);
        cipher.updateAAD(name.getBytes(StandardCharsets.UTF_8));
        byte[] encrypted = cipher.doFinal(value.getBytes(StandardCharsets.UTF_8));
        return PREFIX + Base64.getEncoder().encodeToString(cipher.getIV()) + ":"
                + Base64.getEncoder().encodeToString(encrypted);
    }

    public String decode(String name, String value) throws GeneralSecurityException {
        if (value == null || !value.startsWith(PREFIX)) return value;
        return open(name, value, key());
    }

    public static String open(String name, String value, SecretKey key) throws GeneralSecurityException {
        if (!value.startsWith(PREFIX)) throw new GeneralSecurityException("Missing sealed preference prefix");
        int split = value.indexOf(':', PREFIX.length());
        if (split < 0) throw new GeneralSecurityException("Incomplete sealed preference");
        byte[] iv = Base64.getDecoder().decode(value.substring(PREFIX.length(), split));
        if (iv.length != 12) throw new GeneralSecurityException("Invalid IV");
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, iv));
        cipher.updateAAD(name.getBytes(StandardCharsets.UTF_8));
        return new String(cipher.doFinal(Base64.getDecoder().decode(value.substring(split + 1))),
                StandardCharsets.UTF_8);
    }
}
