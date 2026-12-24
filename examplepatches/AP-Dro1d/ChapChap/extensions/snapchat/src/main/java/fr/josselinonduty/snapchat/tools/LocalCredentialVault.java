package fr.josselinonduty.snapchat.tools;

import android.content.Context;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.SecureRandom;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

import fr.josselinonduty.snapchat.Prefs;

/**
 * Local-only saved login passwords for the custom account switcher. Values are AES-256-GCM encrypted
 * with a non-exportable Android Keystore key bound to this app install; nothing is uploaded.
 */
public final class LocalCredentialVault {
    private static final String TAG = "ChapChapAcctSwitch";
    private static final String KEY_ALIAS = "chapchap_local_account_vault_key";
    private static final String STORE_KEY = "chapchap_account_secrets";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";

    private LocalCredentialVault() {}

    public static boolean save(Context ctx, String rawUsername, String password) {
        String user = AccountSwitcher.cleanUsername(rawUsername);
        if (user.isEmpty() || password == null || password.isEmpty()) return false;
        try {
            String enc = encrypt(user, password);
            if (enc == null) return false;
            JSONObject obj = load();
            obj.put(user, enc);
            Prefs.setString(STORE_KEY, obj.toString());
            android.util.Log.i(TAG, "saved local encrypted credential for @" + user);
            return true;
        } catch (Throwable t) {
            android.util.Log.w(TAG, "local credential save failed: " + t);
            return false;
        }
    }

    public static String load(Context ctx, String rawUsername) {
        String user = AccountSwitcher.cleanUsername(rawUsername);
        if (user.isEmpty()) return null;
        try {
            JSONObject obj = load();
            String enc = obj.optString(user, "");
            if (enc == null || enc.isEmpty()) return null;
            return decrypt(user, enc);
        } catch (Throwable t) {
            android.util.Log.w(TAG, "local credential load failed: " + t);
            return null;
        }
    }

    public static boolean has(Context ctx, String rawUsername) {
        String user = AccountSwitcher.cleanUsername(rawUsername);
        if (user.isEmpty()) return false;
        return load().has(user);
    }

    public static void remove(Context ctx, String rawUsername) {
        String user = AccountSwitcher.cleanUsername(rawUsername);
        if (user.isEmpty()) return;
        try {
            JSONObject obj = load();
            if (obj.has(user)) {
                obj.remove(user);
                Prefs.setString(STORE_KEY, obj.toString());
            }
        } catch (Throwable ignored) {
        }
    }

    public static void clearAll(Context ctx) {
        try {
            Prefs.remove(STORE_KEY);
        } catch (Throwable ignored) {
        }
    }

    // Draft slot used while the user types credentials in the in-app signup WebView. It keeps the
    // half-typed password encrypted between keystrokes / process death without creating partial
    // account entries in the vault. Committed under the real username after a short debounce.
    private static final String DRAFT_SLOT = "chapchap.signup.draft";

    public static boolean saveDraft(Context ctx, String password) {
        if (password == null || password.isEmpty()) return false;
        try {
            String enc = encrypt(DRAFT_SLOT, password);
            if (enc == null) return false;
            JSONObject obj = load();
            obj.put(DRAFT_SLOT, enc);
            Prefs.setString(STORE_KEY, obj.toString());
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    public static String loadDraft(Context ctx) {
        try {
            JSONObject obj = load();
            String enc = obj.optString(DRAFT_SLOT, "");
            if (enc == null || enc.isEmpty()) return null;
            return decrypt(DRAFT_SLOT, enc);
        } catch (Throwable t) {
            return null;
        }
    }

    public static void clearDraft(Context ctx) {
        try {
            JSONObject obj = load();
            if (obj.has(DRAFT_SLOT)) {
                obj.remove(DRAFT_SLOT);
                Prefs.setString(STORE_KEY, obj.toString());
            }
        } catch (Throwable ignored) {
        }
    }

    private static JSONObject load() {
        try {
            String raw = Prefs.getString(STORE_KEY, "");
            if (raw == null || raw.trim().isEmpty()) return new JSONObject();
            return new JSONObject(raw);
        } catch (Throwable t) {
            return new JSONObject();
        }
    }

    private static SecretKey getOrCreateKey() throws Exception {
        KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
        ks.load(null);
        if (ks.containsAlias(KEY_ALIAS)) {
            java.security.Key k = ks.getKey(KEY_ALIAS, null);
            if (k instanceof SecretKey) return (SecretKey) k;
        }
        KeyGenerator kg = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        KeyGenParameterSpec spec = new KeyGenParameterSpec.Builder(
                KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build();
        kg.init(spec);
        return kg.generateKey();
    }

    private static String encrypt(String user, String plaintext) {
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey());
            cipher.updateAAD(user.getBytes(StandardCharsets.UTF_8));
            byte[] iv = cipher.getIV();
            byte[] ct = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
            return Base64.encodeToString(iv, Base64.NO_WRAP) + ":" + Base64.encodeToString(ct, Base64.NO_WRAP);
        } catch (Throwable t) {
            android.util.Log.w(TAG, "credential encrypt failed: " + t);
            return null;
        }
    }

    private static String decrypt(String user, String encoded) throws Exception {
        int idx = encoded.indexOf(':');
        if (idx <= 0) return null;
        byte[] iv = Base64.decode(encoded.substring(0, idx), Base64.NO_WRAP);
        byte[] ct = Base64.decode(encoded.substring(idx + 1), Base64.NO_WRAP);
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), new GCMParameterSpec(128, iv));
        cipher.updateAAD(user.getBytes(StandardCharsets.UTF_8));
        return new String(cipher.doFinal(ct), StandardCharsets.UTF_8);
    }
}
