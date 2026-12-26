package app.patchlab.obsidian;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import org.json.JSONArray;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.SecureRandom;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * Hardware-backed Android Keystore AES-256-GCM secret store for API keys,
 * OAuth tokens, sync credentials, and MCP bearer tokens.
 * Secrets are never stored in plaintext or exposed to community plugin storage.
 */
public final class PatchLabKeystore {
    private static final String ANDROID_KEYSTORE = "AndroidKeyStore";
    private static final String KEY_ALIAS = "patchlab_obsidian_master_v1";
    private static final String SECRETS_PREFS = "patchlab_obsidian_secrets_enc";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final Pattern SECRET_PLACEHOLDER = Pattern.compile("\\{\\{SECRET:([a-zA-Z0-9_.:-]{1,64})\\}\\}");

    private static volatile SharedPreferences secretPrefs;

    private PatchLabKeystore() {}

    public static synchronized void init(Context ctx) {
        if (ctx == null) return;
        Context appCtx = ctx.getApplicationContext();
        if (appCtx == null) appCtx = ctx;
        if (secretPrefs == null) {
            secretPrefs = appCtx.getSharedPreferences(SECRETS_PREFS, Context.MODE_PRIVATE);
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
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT
        )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
                .build();
        kg.init(spec);
        return kg.generateKey();
    }

    public static void putSecret(String key, String value) throws Exception {
        if (secretPrefs == null) throw new IllegalStateException("Keystore not initialized");
        if (key == null || !key.matches("[a-zA-Z0-9_.:-]{1,64}")) {
            throw new IllegalArgumentException("Invalid secret key name");
        }
        if (value == null || value.isEmpty()) {
            secretPrefs.edit().remove(key).apply();
            return;
        }
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey());
        byte[] iv = cipher.getIV();
        byte[] ct = cipher.doFinal(value.getBytes(StandardCharsets.UTF_8));
        String encoded = Base64.encodeToString(iv, Base64.NO_WRAP) + ":" + Base64.encodeToString(ct, Base64.NO_WRAP);
        secretPrefs.edit().putString(key, encoded).apply();
    }

    public static String getSecretInternal(String key) {
        if (secretPrefs == null || key == null) return null;
        String stored = secretPrefs.getString(key, null);
        if (stored == null) return null;
        try {
            int sep = stored.indexOf(':');
            if (sep <= 0) return null;
            byte[] iv = Base64.decode(stored.substring(0, sep), Base64.NO_WRAP);
            byte[] ct = Base64.decode(stored.substring(sep + 1), Base64.NO_WRAP);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), new GCMParameterSpec(128, iv));
            return new String(cipher.doFinal(ct), StandardCharsets.UTF_8);
        } catch (Throwable t) {
            return null;
        }
    }

    public static boolean hasSecret(String key) {
        return secretPrefs != null && key != null && secretPrefs.contains(key);
    }

    public static void deleteSecret(String key) {
        if (secretPrefs != null && key != null) {
            secretPrefs.edit().remove(key).apply();
        }
    }

    public static JSONArray listKeys() {
        JSONArray arr = new JSONArray();
        if (secretPrefs != null) {
            for (Map.Entry<String, ?> e : secretPrefs.getAll().entrySet()) {
                arr.put(e.getKey());
            }
        }
        return arr;
    }

    public static String resolvePlaceholders(String input) {
        if (input == null || !input.contains("{{SECRET:")) return input;
        Matcher m = SECRET_PLACEHOLDER.matcher(input);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            String key = m.group(1);
            String val = getSecretInternal(key);
            m.appendReplacement(sb, Matcher.quoteReplacement(val != null ? val : ""));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    public static String ensureMcpToken() {
        String existing = getSecretInternal("mcp_server_token");
        if (existing != null && existing.length() >= 32) return existing;
        byte[] rnd = new byte[32];
        new SecureRandom().nextBytes(rnd);
        StringBuilder hex = new StringBuilder(64);
        for (byte b : rnd) hex.append(String.format("%02x", b));
        String tok = "plmcp_" + hex.toString();
        try {
            putSecret("mcp_server_token", tok);
        } catch (Throwable ignored) {}
        return tok;
    }

    public static String rotateMcpToken() {
        deleteSecret("mcp_server_token");
        return ensureMcpToken();
    }

    public static String redactText(String text) {
        if (text == null) return "";
        return text
                .replaceAll("(?i)(Bearer\\s+)[A-Za-z0-9._\\-]{8,}", "$1[REDACTED]")
                .replaceAll("(?i)(sk-[A-Za-z0-9_\\-]{12,})", "[REDACTED_KEY]")
                .replaceAll("(?i)(AIza[A-Za-z0-9_\\-]{20,})", "[REDACTED_KEY]")
                .replaceAll("(?i)(gh[pousr]_[A-Za-z0-9]{16,})", "[REDACTED_TOKEN]")
                .replaceAll("(?i)(plmcp_[a-f0-9]{16,})", "[REDACTED_MCP]");
    }
}
