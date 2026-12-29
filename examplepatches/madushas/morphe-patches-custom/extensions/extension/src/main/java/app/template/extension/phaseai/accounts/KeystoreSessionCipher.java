package app.template.extension.phaseai.accounts;

import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyStore;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * AES-256-GCM session envelope backed by a non-exportable AndroidKeyStore key.
 * The encryption pattern follows the AndroidKeyStore approach used by hxreborn's
 * DeepSeek account switcher (GPL-3.0), reimplemented for this project's store.
 */
public final class KeystoreSessionCipher implements SessionCipher {
    private static final String PROVIDER = "AndroidKeyStore";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int KEY_SIZE_BITS = 256;
    private static final int NONCE_BYTES = 12;
    private static final int TAG_BITS = 128;

    private final String alias;

    public KeystoreSessionCipher(String namespace) {
        this.alias = "phase_ai_accounts_" + namespace;
    }

    @Override
    public byte[] encrypt(String accountId, String payload)
            throws IOException, GeneralSecurityException {
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, keyOrCreate());
        cipher.updateAAD(associatedData(accountId));
        byte[] nonce = cipher.getIV();
        if (nonce == null || nonce.length != NONCE_BYTES) {
            throw new GeneralSecurityException("Unexpected AES-GCM nonce size");
        }
        byte[] encrypted = cipher.doFinal(payload.getBytes(StandardCharsets.UTF_8));
        return ByteBuffer.allocate(nonce.length + encrypted.length)
                .put(nonce)
                .put(encrypted)
                .array();
    }

    @Override
    public String decrypt(String accountId, byte[] stored)
            throws IOException, GeneralSecurityException {
        if (stored == null || stored.length <= NONCE_BYTES) {
            throw new GeneralSecurityException("Saved session is truncated");
        }
        SecretKey key = existingKey();
        if (key == null) {
            throw new GeneralSecurityException("Session key is missing");
        }
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, stored, 0, NONCE_BYTES));
        cipher.updateAAD(associatedData(accountId));
        return new String(cipher.doFinal(stored, NONCE_BYTES, stored.length - NONCE_BYTES),
                StandardCharsets.UTF_8);
    }

    private byte[] associatedData(String accountId) {
        return (alias + ":" + accountId).getBytes(StandardCharsets.UTF_8);
    }

    private SecretKey keyOrCreate() throws IOException, GeneralSecurityException {
        synchronized (KeystoreSessionCipher.class) {
            SecretKey existing = existingKey();
            if (existing != null) return existing;
            KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, PROVIDER);
            generator.init(new KeyGenParameterSpec.Builder(alias,
                    KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(KEY_SIZE_BITS)
                    .build());
            return generator.generateKey();
        }
    }

    private SecretKey existingKey() throws IOException, GeneralSecurityException {
        KeyStore keyStore = KeyStore.getInstance(PROVIDER);
        keyStore.load(null);
        java.security.Key key = keyStore.getKey(alias, null);
        return key instanceof SecretKey ? (SecretKey) key : null;
    }
}
