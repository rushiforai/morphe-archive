/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.Key;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

import app.hushtelegram.extension.shared.Logger;
import app.hushtelegram.extension.shared.settings.Setting;
import app.hushtelegram.extension.shared.settings.StringSetting;

/**
 * Secrets HushTelegram keeps in preferences, sealed at rest: an AI service's key, the V2Ray links
 * and the local proxy's password, and the addresses of your own proxy lists.
 *
 * <p>A sealed value is {@link #PREFIX} then base64 of a 12-byte IV and the AES-256-GCM ciphertext
 * with its tag, under a key the Android Keystore makes the first time and never lets out; Android
 * draws a new IV for every value. A value saved before sealing is read as it was and sealed in its
 * place. Without a Keystore, as in unit tests, values are kept as they are, so nothing is lost and
 * nothing throws. A sealed value that won't open, as after a restore onto a phone whose Keystore
 * never had the key, reads as unset.
 *
 * <p>The duress passcode's hash is bound to a Keystore HMAC key from here too ({@link #bind}), so a
 * copy of its file can't be tried against guesses anywhere but on this phone.
 */
public final class SecretPrefs {
    private SecretPrefs() {}

    /** What a sealed value starts with. None of the plain secrets it guards does: links, keys, ports and addresses. */
    static final String PREFIX = "sealed:v1:";
    static final String SEALING_ALIAS = "hushtelegram_secret_prefs";
    static final String BINDING_ALIAS = "hushtelegram_duress_hmac";
    static final int IV_BYTES = 12;
    private static final int TAG_BITS = 128;
    private static final String CIPHER = "AES/GCM/NoPadding";
    private static final String KEYSTORE = "AndroidKeyStore";

    /** Where the keys come from. Null from either means there's no Keystore. Tests hand in software keys. */
    interface Keys {
        /**
         * The AES-256-GCM key values are sealed with, made the first time only with [make]. Opening
         * never makes one: a new key can't open what an old one sealed, and would take its place.
         */
        SecretKey sealing(boolean make) throws Exception;

        /** The HMAC-SHA256 key the duress hash is bound to; made the first time only with [make]. */
        SecretKey binding(boolean make) throws Exception;
    }

    static Keys keys = new Keystore();

    // ---- Values ----------------------------------------------------------------------------------

    /** [plain] as it's saved: sealed, or as it is without a Keystore or when sealing fails. Empty stays empty. */
    public static String seal(String plain) {
        if (plain == null || plain.isEmpty()) return plain;
        try {
            SecretKey key = keys.sealing(true);
            if (key == null) return plain;
            Cipher cipher = Cipher.getInstance(CIPHER);
            cipher.init(Cipher.ENCRYPT_MODE, key);
            byte[] iv = cipher.getIV();
            if (iv == null || iv.length != IV_BYTES) throw new GeneralSecurityException("Not a 12-byte IV");
            byte[] sealed = cipher.doFinal(plain.getBytes(StandardCharsets.UTF_8));
            byte[] both = new byte[IV_BYTES + sealed.length];
            System.arraycopy(iv, 0, both, 0, IV_BYTES);
            System.arraycopy(sealed, 0, both, IV_BYTES, sealed.length);
            return PREFIX + Base64.getEncoder().encodeToString(both);
        } catch (Throwable failure) {
            // Kept as it is, it still works, and the next read seals it.
            Logger.printException(() -> "Secret prefs: a value couldn't be sealed and is kept as it was", failure);
            return plain;
        }
    }

    /** A saved value opened: one from before sealing as it is, a sealed one decrypted, "" for one that won't open. */
    public static String open(String saved) {
        if (saved == null || !saved.startsWith(PREFIX)) return saved;
        try {
            SecretKey key = keys.sealing(false);
            if (key == null) throw new GeneralSecurityException("No Keystore key to open a sealed value with");
            byte[] both = Base64.getDecoder().decode(saved.substring(PREFIX.length()));
            if (both.length <= IV_BYTES) throw new GeneralSecurityException("A sealed value too short to hold anything");
            Cipher cipher = Cipher.getInstance(CIPHER);
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, both, 0, IV_BYTES));
            return new String(cipher.doFinal(both, IV_BYTES, both.length - IV_BYTES), StandardCharsets.UTF_8);
        } catch (Throwable failure) {
            Logger.printException(() -> "Secret prefs: a sealed value won't open and reads as unset", failure);
            return "";
        }
    }

    /** [key] in [prefs], opened, and "" when it isn't there. A value from before sealing is sealed in its place. */
    public static String read(SharedPreferences prefs, String key) {
        String saved = prefs.getString(key, "");
        if (saved == null) saved = "";
        String plain = open(saved);
        if (!saved.isEmpty() && !saved.startsWith(PREFIX)) {
            String sealed = seal(saved);
            // Only over the value read: a save that landed since stays.
            if (!sealed.equals(saved) && saved.equals(prefs.getString(key, ""))) prefs.edit().putString(key, sealed).apply();
        }
        return plain;
    }

    /** [setting]'s value, opened. A value from before sealing is sealed in its place. */
    public static String read(StringSetting setting) {
        String saved = setting.get();
        String plain = open(saved);
        if (!saved.isEmpty() && !saved.startsWith(PREFIX)) {
            String sealed = seal(saved);
            // Setting's own lock, the one every save takes: only over the value read, so a save that landed since stays.
            synchronized (Setting.class) {
                if (!sealed.equals(saved) && saved.equals(setting.get())) setting.save(sealed);
            }
        }
        return plain;
    }

    /** Saves [plain] in [setting], sealed. */
    public static boolean save(StringSetting setting, String plain) {
        return setting.save(seal(plain));
    }

    /** Saves [plain] in [setting], sealed, and says whether it reached the disk. */
    public static boolean saveCommitted(StringSetting setting, String plain) {
        return setting.saveCommitted(seal(plain));
    }

    // ---- The duress hash -------------------------------------------------------------------------

    /**
     * [derived] bound to the Keystore's HMAC key: HMAC-SHA256 under a key that never leaves the
     * Keystore. Null when there's no Keystore, or with [make] false when the key isn't there.
     */
    static byte[] bind(byte[] derived, boolean make) throws Exception {
        SecretKey key = keys.binding(make);
        if (key == null) return null;
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(key);
        return mac.doFinal(derived);
    }

    // ---- The Keystore ----------------------------------------------------------------------------

    /** The Android Keystore's keys, looked up once and made when missing. */
    private static final class Keystore implements Keys {
        private SecretKey sealing;
        private SecretKey binding;
        /** Set once the Keystore turns out not to be there, as in unit tests. */
        private boolean absent;

        @Override public synchronized SecretKey sealing(boolean make) throws Exception {
            if (sealing == null) sealing = key(SEALING_ALIAS, make, false);
            return sealing;
        }

        @Override public synchronized SecretKey binding(boolean make) throws Exception {
            if (binding == null) binding = key(BINDING_ALIAS, make, true);
            return binding;
        }

        private SecretKey key(String alias, boolean make, boolean hmac) throws Exception {
            if (absent) return null;
            KeyStore store;
            try {
                store = KeyStore.getInstance(KEYSTORE);
            } catch (KeyStoreException none) {
                absent = true;
                return null;
            }
            store.load(null);
            Key key = store.getKey(alias, null);
            if (key instanceof SecretKey) return (SecretKey) key;
            if (!make) return null;
            KeyGenerator generator;
            if (hmac) {
                generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_HMAC_SHA256, KEYSTORE);
                generator.init(new KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_SIGN).build());
            } else {
                generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE);
                generator.init(new KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                        .setKeySize(256)
                        .build());
            }
            return generator.generateKey();
        }
    }
}
