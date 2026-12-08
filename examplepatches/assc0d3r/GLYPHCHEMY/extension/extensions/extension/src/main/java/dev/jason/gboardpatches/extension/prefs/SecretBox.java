package dev.jason.gboardpatches.extension.prefs;

import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * Android Keystore-backed AES-256-GCM for the few preference values that are credentials.
 *
 * <p>Stored values carry an {@code enc1:} prefix followed by Base64(IV || ciphertext || tag).
 * Values without the prefix are returned unchanged, so an upgrade from plaintext is seamless and
 * a Keystore failure can never destroy the stored value: {@link #decrypt(String)} falls back to the
 * stored string, and {@link #encrypt(String)} falls back to plaintext only if the Keystore is
 * unusable on this device.</p>
 *
 * <p>These keys are deliberately excluded from Backup &amp; Restore exports: the ciphertext is
 * bound to this device's Keystore and would be both useless and sensitive elsewhere.</p>
 */
public final class SecretBox {
    private static final String PREFIX = "enc1:";
    private static final String ALIAS = "glyphchemy_secrets_v1";
    private static final String KEYSTORE = "AndroidKeyStore";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int IV_BYTES = 12;
    private static final int TAG_BITS = 128;

    /** Keys whose values must never leave the device in a backup file. */
    private static final Set<String> SECRET_KEYS = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList(
                    "pref_rce_token",
                    "pref_lan_ftp_password",
                    "pref_web_clipboard_loopback_ingress_token")));

    private static final Object KEY_LOCK = new Object();
    private static volatile SecretKey keyOverrideForTests;

    private SecretBox() {
    }

    /** Package-private seam so JVM tests can exercise real AES-GCM without AndroidKeyStore. */
    static void setKeyForTests(SecretKey key) {
        keyOverrideForTests = key;
    }

    static void clearKeyForTests() {
        keyOverrideForTests = null;
    }

    public static boolean isSecretKey(String key) {
        return key != null && SECRET_KEYS.contains(key);
    }

    public static boolean isEncrypted(String value) {
        return value != null && value.startsWith(PREFIX);
    }

    /** Encrypts a value, or returns it unchanged when the Keystore is unavailable. */
    public static String encrypt(String plaintext) {
        if (plaintext == null || plaintext.isEmpty() || isEncrypted(plaintext)) {
            return plaintext;
        }
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, key());
            byte[] iv = cipher.getIV();
            byte[] ciphertext = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
            byte[] packed = new byte[iv.length + ciphertext.length];
            System.arraycopy(iv, 0, packed, 0, iv.length);
            System.arraycopy(ciphertext, 0, packed, iv.length, ciphertext.length);
            return PREFIX + Base64.encodeToString(packed, Base64.NO_WRAP);
        } catch (Throwable ignored) {
            return plaintext;
        }
    }

    /** Decrypts an {@code enc1:} value; plaintext and unreadable ciphertext pass through. */
    public static String decrypt(String stored) {
        if (!isEncrypted(stored)) {
            return stored;
        }
        try {
            byte[] packed = Base64.decode(stored.substring(PREFIX.length()), Base64.NO_WRAP);
            if (packed.length <= IV_BYTES) {
                return stored;
            }
            byte[] iv = Arrays.copyOfRange(packed, 0, IV_BYTES);
            byte[] ciphertext = Arrays.copyOfRange(packed, IV_BYTES, packed.length);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, key(), new GCMParameterSpec(TAG_BITS, iv));
            return new String(cipher.doFinal(ciphertext), StandardCharsets.UTF_8);
        } catch (Throwable ignored) {
            return stored;
        }
    }

    private static SecretKey key() throws Exception {
        SecretKey override = keyOverrideForTests;
        if (override != null) {
            return override;
        }
        synchronized (KEY_LOCK) {
            KeyStore keyStore = KeyStore.getInstance(KEYSTORE);
            keyStore.load(null);
            if (!keyStore.containsAlias(ALIAS)) {
                KeyGenerator generator = KeyGenerator.getInstance(
                        KeyProperties.KEY_ALGORITHM_AES, KEYSTORE);
                generator.init(new KeyGenParameterSpec.Builder(
                        ALIAS, KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                        .setKeySize(256)
                        .build());
                generator.generateKey();
            }
            return (SecretKey) keyStore.getKey(ALIAS, null);
        }
    }
}
