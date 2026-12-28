package app.tubestream.extension.stremio;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import org.json.JSONArray;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executors;

/**
 * Lightweight addon URL store using Android's built-in org.json (0 KB extra dependency)
 * and hardware-backed Android Keystore AES-256-GCM encryption.
 */
public final class AddonStore {
    public static final String CINEMETA_URL = "https://v3-cinemeta.strem.io/manifest.json";
    private static final String PREF_NAME = "tubestream_addons_private";
    private static final String KEY_PAYLOAD = "manifest_urls_v1";
    private static final String KEY_DISABLED = "disabled_urls_v1";
    private static final String KEY_DEFAULTS_SEEDED = "defaults_seeded_v1";
    private static final String KEYSTORE_ALIAS = "tubestream_stremio_master_key";
    private static final boolean ENCRYPT_ENABLED = true;
    private static volatile AddonStore instance;

    private static final java.util.concurrent.ExecutorService INIT_POOL = Executors.newSingleThreadExecutor();
    private volatile boolean initializedAsync = false;

    private final SharedPreferences prefs;
    private List<String> cachedUrls;
    private Set<String> cachedDisabled;
    private volatile boolean decryptError = false;

    private AddonStore(Context context) {
        this.prefs = context.getApplicationContext()
            .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static AddonStore getInstance(Context context) {
        if (instance == null) {
            synchronized (AddonStore.class) {
                if (instance == null) instance = new AddonStore(context);
            }
        }
        return instance;
    }

    public void ensureInitializedAsync() {
        if (initializedAsync) return;
        initializedAsync = true;
        INIT_POOL.execute(this::getManifestUrls);
    }

    /** Returns true once if encrypted addon storage could not be decrypted (e.g. Keystore invalidated). */
    public boolean consumeDecryptError() {
        boolean had = decryptError;
        decryptError = false;
        return had;
    }

    /** Resets unreadable encrypted addon storage and restores the default Cinemeta addon. */
    public synchronized void resetEncryptedStore() {
        decryptError = false;
        cachedDisabled = new HashSet<>();
        List<String> defaults = new ArrayList<>();
        defaults.add(CINEMETA_URL);
        prefs.edit()
            .putBoolean(KEY_DEFAULTS_SEEDED, true)
            .remove(KEY_DISABLED)
            .apply();
        save(defaults);
    }

    public synchronized List<String> getManifestUrls() {
        if (cachedUrls != null) return new ArrayList<>(cachedUrls);
        String raw = prefs.getString(KEY_PAYLOAD, null);
        boolean seeded = prefs.getBoolean(KEY_DEFAULTS_SEEDED, false);
        if (raw == null || raw.isEmpty()) {
            if (!seeded) {
                List<String> defaults = new ArrayList<>();
                defaults.add(CINEMETA_URL);
                prefs.edit().putBoolean(KEY_DEFAULTS_SEEDED, true).apply();
                save(defaults);
                return new ArrayList<>(defaults);
            }
            cachedUrls = new ArrayList<>();
            return new ArrayList<>();
        }
        if (!seeded) {
            prefs.edit().putBoolean(KEY_DEFAULTS_SEEDED, true).apply();
        }
        try {
            String json = ENCRYPT_ENABLED ? decrypt(raw) : raw;
            JSONArray arr = new JSONArray(json);
            List<String> list = new ArrayList<>(arr.length());
            for (int i = 0; i < arr.length(); i++) {
                String url = arr.optString(i, "");
                if (!url.isEmpty()) list.add(url);
            }
            cachedUrls = list;
            return new ArrayList<>(list);
        } catch (Throwable t) {
            decryptError = true;
            cachedUrls = new ArrayList<>();
            return Collections.emptyList();
        }
    }

    public synchronized void addManifestUrl(String manifestUrl) {
        String normalized = normalizeManifestUrl(manifestUrl);
        if (normalized.isEmpty()) return;
        List<String> list = getManifestUrls();
        if (!list.contains(normalized)) {
            list.add(normalized);
            save(list);
        }
        setEnabled(normalized, true);
    }

    public synchronized void removeManifestUrl(String manifestUrl) {
        if (manifestUrl == null) return;
        String targetNorm = normalizeManifestUrl(manifestUrl);
        List<String> list = getManifestUrls();
        list.removeIf(u -> u.equals(manifestUrl) || (!targetNorm.isEmpty() && normalizeManifestUrl(u).equals(targetNorm)));
        prefs.edit().putBoolean(KEY_DEFAULTS_SEEDED, true).apply();
        save(list);
        setEnabled(manifestUrl, true);
        if (!targetNorm.isEmpty() && !targetNorm.equals(manifestUrl)) {
            setEnabled(targetNorm, true);
        }
    }

    private Set<String> getDisabledSetInternal() {
        if (cachedDisabled == null) {
            cachedDisabled = new HashSet<>(prefs.getStringSet(KEY_DISABLED, Collections.emptySet()));
        }
        return cachedDisabled;
    }

    public synchronized Set<String> getDisabledUrls() {
        return new HashSet<>(getDisabledSetInternal());
    }

    public synchronized boolean isEnabled(String manifestUrl) {
        if (manifestUrl == null) return false;
        Set<String> disabled = getDisabledSetInternal();
        if (disabled.contains(manifestUrl)) return false;
        String norm = normalizeManifestUrl(manifestUrl);
        return norm.isEmpty() || !disabled.contains(norm);
    }

    public synchronized void setEnabled(String manifestUrl, boolean enabled) {
        if (manifestUrl == null) return;
        String norm = normalizeManifestUrl(manifestUrl);
        String key = norm.isEmpty() ? manifestUrl : norm;
        Set<String> disabled = new HashSet<>(getDisabledSetInternal());
        if (enabled) {
            disabled.remove(manifestUrl);
            disabled.remove(key);
        } else {
            disabled.remove(manifestUrl);
            disabled.add(key);
        }
        cachedDisabled = disabled;
        prefs.edit().putStringSet(KEY_DISABLED, disabled).apply();
    }

    public synchronized void moveManifestUrl(int fromIndex, int toIndex) {
        List<String> list = getManifestUrls();
        if (fromIndex < 0 || fromIndex >= list.size() || toIndex < 0 || toIndex >= list.size() || fromIndex == toIndex) return;
        String moved = list.remove(fromIndex);
        list.add(toIndex, moved);
        save(list);
    }

    public static String normalizeManifestUrl(String raw) {
        if (raw == null) return "";
        String trimmed = raw.trim().replaceFirst("^stremio://", "https://");
        if (trimmed.isEmpty()) return "";
        if (!trimmed.startsWith("https://") && !trimmed.startsWith("http://")) return "";
        int qIdx = trimmed.indexOf('?');
        String pathPart = qIdx >= 0 ? trimmed.substring(0, qIdx) : trimmed;
        String queryPart = qIdx >= 0 ? trimmed.substring(qIdx) : "";
        if (!pathPart.endsWith("/manifest.json")) {
            pathPart = pathPart.replaceAll("/+$", "") + "/manifest.json";
        }
        return pathPart + queryPart;
    }

    private void save(List<String> urls) {
        cachedUrls = new ArrayList<>(urls);
        try {
            JSONArray arr = new JSONArray();
            for (String u : urls) arr.put(u);
            String stored = ENCRYPT_ENABLED ? encrypt(arr.toString()) : arr.toString();
            prefs.edit().putString(KEY_PAYLOAD, stored).apply();
        } catch (Throwable ignored) {}
    }

    private SecretKey getOrCreateKey() throws Exception {
        KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
        ks.load(null);
        if (ks.containsAlias(KEYSTORE_ALIAS)) {
            return (SecretKey) ks.getKey(KEYSTORE_ALIAS, null);
        }
        KeyGenerator generator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore"
        );
        generator.init(new KeyGenParameterSpec.Builder(
            KEYSTORE_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build());
        return generator.generateKey();
    }

    private String encrypt(String plain) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey());
        byte[] iv = cipher.getIV();
        byte[] ct = cipher.doFinal(plain.getBytes(StandardCharsets.UTF_8));
        byte[] combined = new byte[iv.length + ct.length];
        System.arraycopy(iv, 0, combined, 0, iv.length);
        System.arraycopy(ct, 0, combined, iv.length, ct.length);
        return Base64.encodeToString(combined, Base64.NO_WRAP);
    }

    private String decrypt(String encoded) throws Exception {
        byte[] combined = Base64.decode(encoded, Base64.NO_WRAP);
        if (combined.length <= 12) return "[]";
        byte[] iv = new byte[12];
        byte[] ct = new byte[combined.length - 12];
        System.arraycopy(combined, 0, iv, 0, 12);
        System.arraycopy(combined, 12, ct, 0, ct.length);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), new GCMParameterSpec(128, iv));
        return new String(cipher.doFinal(ct), StandardCharsets.UTF_8);
    }

    public static String redactForDisplay(String url) {
        if (url == null || url.isEmpty()) return "";
        try {
            java.net.URI uri = new java.net.URI(url.trim());
            String scheme = uri.getScheme();
            String host = uri.getHost();
            if (scheme == null || host == null) {
                return url.replaceAll("\\?.*$", "?••••");
            }
            StringBuilder out = new StringBuilder();
            out.append(scheme).append("://");
            if (uri.getRawUserInfo() != null && !uri.getRawUserInfo().isEmpty()) {
                out.append("••••@");
            }
            out.append(host);
            if (uri.getPort() > 0) out.append(':').append(uri.getPort());
            String rawPath = uri.getRawPath();
            if (rawPath != null && !rawPath.isEmpty()) {
                String[] parts = rawPath.split("/");
                for (String seg : parts) {
                    if (seg.isEmpty()) continue;
                    out.append('/');
                    if (shouldMaskPathSegment(seg)) {
                        String prefix = seg.length() >= 4 ? seg.substring(0, 4) : "";
                        out.append(prefix).append("••••");
                    } else {
                        out.append(seg);
                    }
                }
            }
            if (uri.getRawQuery() != null && !uri.getRawQuery().isEmpty()) {
                out.append("?••••");
            }
            return out.toString();
        } catch (Throwable ignored) {
            return url.replaceAll("([A-Za-z0-9_=%:-]{24,})", "••••").replaceAll("\\?.*$", "?••••");
        }
    }

    private static boolean shouldMaskPathSegment(String seg) {
        if ("manifest.json".equalsIgnoreCase(seg)) return false;
        if (seg.length() >= 24) return true;
        if (seg.contains("=") || seg.contains("|") || seg.contains(":") || seg.contains("%")) return true;
        if (seg.matches("(?i)[0-9a-f]{16,}")) return true;
        if (seg.matches("(?i)[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")) return true;
        return false;
    }
}
