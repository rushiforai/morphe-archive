package io.nachtalb.extension.truenas;

import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Log;

import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

/**
 * Wraps the app's settings so the API key is stored encrypted with a key that never leaves the
 * Android Keystore. Every other entry passes through unchanged.
 */
@SuppressWarnings("unused")
public final class EncryptedPrefs implements SharedPreferences {
    private static final String TAG = "EncryptedPrefs";
    private static final String SECRET_ENTRY = "api_key";
    private static final String KEYSTORE = "AndroidKeyStore";
    private static final String KEY_ALIAS = "morphe_api_key";

    private final SharedPreferences prefs;

    private EncryptedPrefs(SharedPreferences prefs) {
        this.prefs = prefs;
    }

    /** Injection point. */
    public static SharedPreferences wrap(SharedPreferences prefs) {
        return prefs instanceof EncryptedPrefs ? prefs : new EncryptedPrefs(prefs);
    }

    private static SecretKey key() throws GeneralSecurityException {
        try {
            KeyStore keyStore = KeyStore.getInstance(KEYSTORE);
            keyStore.load(null);
            SecretKey existing = (SecretKey) keyStore.getKey(KEY_ALIAS, null);
            if (existing != null) return existing;
        } catch (java.io.IOException e) {
            throw new GeneralSecurityException(e);
        }
        KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE);
        generator.init(new KeyGenParameterSpec.Builder(KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build());
        return generator.generateKey();
    }

    /** Never falls back to plain text: a broken Keystore must not leak the key to disk. */
    private static String encrypt(String plain) {
        try {
            return SecretCodec.encrypt(key(), plain);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Cannot encrypt the API key", e);
        }
    }

    private String readSecret(String stored) {
        if (!SecretCodec.isEncrypted(stored)) {
            // Saved by the unpatched app: encrypt it in place.
            prefs.edit().putString(SECRET_ENTRY, encrypt(stored)).apply();
            return stored;
        }
        try {
            return SecretCodec.decrypt(key(), stored);
        } catch (GeneralSecurityException e) {
            // The Keystore key is gone (restored data, cleared credentials): the user must re-enter it.
            Log.e(TAG, "Cannot decrypt the API key", e);
            return null;
        }
    }

    @Override
    public String getString(String key, String defValue) {
        String stored = prefs.getString(key, null);
        if (stored == null) return defValue;
        if (!SECRET_ENTRY.equals(key)) return stored;
        String secret = readSecret(stored);
        return secret == null ? defValue : secret;
    }

    @Override
    public Map<String, ?> getAll() {
        Map<String, Object> all = new HashMap<>(prefs.getAll());
        if (all.get(SECRET_ENTRY) instanceof String) {
            String secret = readSecret((String) all.get(SECRET_ENTRY));
            if (secret == null) all.remove(SECRET_ENTRY);
            else all.put(SECRET_ENTRY, secret);
        }
        return all;
    }

    @Override
    public Set<String> getStringSet(String key, Set<String> defValues) {
        return prefs.getStringSet(key, defValues);
    }

    @Override
    public int getInt(String key, int defValue) {
        return prefs.getInt(key, defValue);
    }

    @Override
    public long getLong(String key, long defValue) {
        return prefs.getLong(key, defValue);
    }

    @Override
    public float getFloat(String key, float defValue) {
        return prefs.getFloat(key, defValue);
    }

    @Override
    public boolean getBoolean(String key, boolean defValue) {
        return prefs.getBoolean(key, defValue);
    }

    @Override
    public boolean contains(String key) {
        return prefs.contains(key);
    }

    @Override
    public Editor edit() {
        return new EncryptingEditor(prefs.edit());
    }

    @Override
    public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
        prefs.registerOnSharedPreferenceChangeListener(listener);
    }

    @Override
    public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
        prefs.unregisterOnSharedPreferenceChangeListener(listener);
    }

    private static final class EncryptingEditor implements Editor {
        private final Editor editor;

        EncryptingEditor(Editor editor) {
            this.editor = editor;
        }

        @Override
        public Editor putString(String key, String value) {
            editor.putString(key, value != null && SECRET_ENTRY.equals(key) ? encrypt(value) : value);
            return this;
        }

        @Override
        public Editor putStringSet(String key, Set<String> values) {
            editor.putStringSet(key, values);
            return this;
        }

        @Override
        public Editor putInt(String key, int value) {
            editor.putInt(key, value);
            return this;
        }

        @Override
        public Editor putLong(String key, long value) {
            editor.putLong(key, value);
            return this;
        }

        @Override
        public Editor putFloat(String key, float value) {
            editor.putFloat(key, value);
            return this;
        }

        @Override
        public Editor putBoolean(String key, boolean value) {
            editor.putBoolean(key, value);
            return this;
        }

        @Override
        public Editor remove(String key) {
            editor.remove(key);
            return this;
        }

        @Override
        public Editor clear() {
            editor.clear();
            return this;
        }

        @Override
        public boolean commit() {
            return editor.commit();
        }

        @Override
        public void apply() {
            editor.apply();
        }
    }
}
