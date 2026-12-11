package dev.zioyre.ramblercustomendpoint;

import android.util.Base64;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * SecretBox encryption for token storage - preserves v1.1.0 encryption scheme.
 * Uses AES-256-GCM with PBKDF2 key derivation.
 */
public final class SecretBox {
    private static final String TAG = "SecretBox";
    private static final String MASTER_KEY_ALIAS = "rambler_master_key";
    private static final int KEY_SIZE = 256;
    private static final int ITERATIONS = 100000;
    private static final int SALT_LENGTH = 16;
    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH = 16;
    private static final String PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final String AES_GCM = "AES/GCM/NoPadding";

    private static volatile SecretKey sMasterKey;

    private SecretBox() {}

    private static @NonNull SecretKey getMasterKey() {
        if (sMasterKey == null) {
            synchronized (SecretBox.class) {
                if (sMasterKey == null) {
                    sMasterKey = deriveMasterKey();
                }
            }
        }
        return sMasterKey;
    }

    private static @NonNull SecretKey deriveMasterKey() {
        try {
            // Use a fixed salt derived from package name for deterministic key derivation
            byte[] salt = "dev.zioyre.ramblercustomendpoint".getBytes(StandardCharsets.UTF_8);
            PBEKeySpec spec = new PBEKeySpec(
                MASTER_KEY_ALIAS.toCharArray(),
                salt,
                ITERATIONS,
                KEY_SIZE
            );
            SecretKeyFactory factory = SecretKeyFactory.getInstance(PBKDF2_ALGORITHM);
            byte[] keyBytes = factory.generateSecret(spec).getEncoded();
            return new SecretKeySpec(keyBytes, "AES");
        } catch (GeneralSecurityException e) {
            throw new RuntimeException("Failed to derive master key", e);
        }
    }

    public static @NonNull String encrypt(@NonNull String plaintext) {
        try {
            SecretKey key = getMasterKey();
            SecureRandom random = new SecureRandom();
            byte[] iv = new byte[IV_LENGTH];
            random.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(AES_GCM);
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH * 8, iv));

            byte[] plaintextBytes = plaintext.getBytes(StandardCharsets.UTF_8);
            byte[] ciphertext = cipher.doFinal(plaintextBytes);

            // Format: salt(16) + iv(12) + ciphertext+tag
            byte[] result = new byte[SALT_LENGTH + IV_LENGTH + ciphertext.length];
            System.arraycopy(iv, 0, result, 0, IV_LENGTH);
            System.arraycopy(ciphertext, 0, result, IV_LENGTH, ciphertext.length);

            return Base64.encodeToString(result, Base64.NO_WRAP);
        } catch (GeneralSecurityException e) {
            throw new RuntimeException("Encryption failed", e);
        }
    }

    public static @Nullable String decrypt(@NonNull String ciphertextB64) {
        try {
            byte[] data = Base64.decode(ciphertextB64, Base64.NO_WRAP);
            if (data.length < IV_LENGTH + TAG_LENGTH) {
                return null;
            }

            byte[] iv = new byte[IV_LENGTH];
            System.arraycopy(data, 0, iv, 0, IV_LENGTH);

            byte[] ciphertext = new byte[data.length - IV_LENGTH];
            System.arraycopy(data, IV_LENGTH, ciphertext, 0, ciphertext.length);

            SecretKey key = getMasterKey();
            Cipher cipher = Cipher.getInstance(AES_GCM);
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH * 8, iv));

            byte[] plaintext = cipher.doFinal(ciphertext);
            return new String(plaintext, StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            Log.w(TAG, "Decryption failed", e);
            return null;
        }
    }
}