package app.patchlab.youtube.dubbing;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.security.KeyStore;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * Hardware-backed Android Keystore (AES-256-GCM) credential store for YouTube AI Voice Dubbing.
 * Stored in a dedicated SharedPreferences file strictly excluded from PatchLab backup exports.
 */
public final class DubbingSecurity {
    private static final String ANDROID_KEYSTORE = "AndroidKeyStore";
    private static final String KEY_ALIAS = "patchlab_yt_dubbing_master_v1";
    private static final String SECRETS_PREFS = "patchlab_dubbing_secrets_enc";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int GCM_TAG_BITS = 128;

    public static final String SLOT_GEMINI_KEY = "gemini_api_key";
    public static final String SLOT_DEEPGRAM_KEY = "deepgram_api_key";

    private static volatile SharedPreferences secretPrefs;

    private DubbingSecurity() {}

    public static synchronized void init(Context ctx) {
        if (ctx == null) return;
        Context app = ctx.getApplicationContext();
        if (app == null) app = ctx;
        if (secretPrefs == null) {
            secretPrefs = app.getSharedPreferences(SECRETS_PREFS, Context.MODE_PRIVATE);
        }
    }

    private static synchronized SecretKey getOrCreateKey() throws Exception {
        KeyStore ks = KeyStore.getInstance(ANDROID_KEYSTORE);
        ks.load(null);
        if (ks.containsAlias(KEY_ALIAS)) {
            KeyStore.Entry entry = ks.getEntry(KEY_ALIAS, null);
            if (entry instanceof KeyStore.SecretKeyEntry) {
                return ((KeyStore.SecretKeyEntry) entry).getSecretKey();
            }
        }
        KeyGenerator kg = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE);
        KeyGenParameterSpec spec = new KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
                .build();
        kg.init(spec);
        return kg.generateKey();
    }

    public static boolean saveSecret(Context ctx, String slot, String rawKey) {
        init(ctx);
        if (secretPrefs == null || slot == null || slot.isEmpty()) return false;
        String clean = rawKey == null ? "" : rawKey.trim();
        if (clean.isEmpty()) {
            deleteSecret(ctx, slot);
            return true;
        }
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey());
            byte[] iv = cipher.getIV();
            byte[] ct = cipher.doFinal(clean.getBytes(StandardCharsets.UTF_8));
            String encoded = "v1:" + Base64.encodeToString(iv, Base64.NO_WRAP)
                    + ":" + Base64.encodeToString(ct, Base64.NO_WRAP);
            secretPrefs.edit().putString(slot, encoded).apply();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static String getSecret(Context ctx, String slot) {
        init(ctx);
        if (secretPrefs == null || slot == null) return null;
        String stored = secretPrefs.getString(slot, null);
        if (stored == null || !stored.startsWith("v1:")) return null;
        try {
            String[] parts = stored.split(":");
            if (parts.length != 3) return null;
            byte[] iv = Base64.decode(parts[1], Base64.NO_WRAP);
            byte[] ct = Base64.decode(parts[2], Base64.NO_WRAP);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), new GCMParameterSpec(GCM_TAG_BITS, iv));
            return new String(cipher.doFinal(ct), StandardCharsets.UTF_8);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean hasSecret(Context ctx, String slot) {
        init(ctx);
        if (secretPrefs == null || slot == null) return false;
        String s = secretPrefs.getString(slot, null);
        return s != null && s.startsWith("v1:");
    }

    public static void deleteSecret(Context ctx, String slot) {
        init(ctx);
        if (secretPrefs != null && slot != null) {
            secretPrefs.edit().remove(slot).apply();
        }
    }

    public static String getMasked(Context ctx, String slot) {
        String key = getSecret(ctx, slot);
        if (key == null || key.isEmpty()) return "";
        if (key.length() <= 8) return "••••••••";
        return key.substring(0, 4) + "••••••••" + key.substring(key.length() - 4);
    }

    public static String sanitizeForPrompt(String raw, int maxLen) {
        if (raw == null) return "";
        String cleaned = raw.replaceAll("[\\r\\n\\t]+", " ").replaceAll("\\s+", " ").trim();
        if (cleaned.length() > maxLen) cleaned = cleaned.substring(0, maxLen);
        return cleaned;
    }
}