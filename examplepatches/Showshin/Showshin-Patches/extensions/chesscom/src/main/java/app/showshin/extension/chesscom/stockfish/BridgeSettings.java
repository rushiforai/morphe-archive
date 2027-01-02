package app.showshin.extension.chesscom.stockfish;

import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

import app.showshin.extension.chesscom.Features;
import app.showshin.extension.chesscom.Utils;
import app.showshin.extension.chesscom.settings.Strings;

/**
 * The computer's Stockfish bridge: the address sf-bridge listens on, its TLS certificate
 * fingerprint, and the token encrypted via Android Keystore (AES-256-GCM). Set in
 * More → Showshin's Patches → Game Review; a review on the computer asks for none of this
 * if the phone's own Stockfish is picked.
 */
public final class BridgeSettings {
    public static final int DEFAULT_PORT = 7892;

    private static final String HOST = "bridge_host";
    private static final String PORT = "bridge_port";
    private static final String LEGACY_TOKEN = "bridge_token";
    private static final String ENC_TOKEN = "bridge_token_enc";
    private static final String TLS_FINGERPRINT = "bridge_tls_fp";
    private static final String THREADS = "bridge_threads";
    private static final String HASH = "bridge_hash";
    private static final String SAVED = "bridge_saved";
    private static final String AUTO_SCAN = "bridge_auto_scan";
    /** A handful of networks is what one person has; more is noise in a list. */
    private static final int MAX_SAVED = 8;

    private static final String KEY_ALIAS = "morphe_sf_bridge_token_v1";
    private static boolean tokenMigrationWarned;
    private static final String KEYSTORE_PROVIDER = "AndroidKeyStore";
    private static final String CIPHER_MODE = "AES/GCM/NoPadding";
    private static final int GCM_IV_BYTES = 12;
    private static final int GCM_TAG_BITS = 128;

    private BridgeSettings() {}

    /** The computer's address on the network, without a scheme or port ("192.168.1.10"). */
    public static String host() {
        SharedPreferences preferences = Features.preferences();
        String host = preferences == null ? "" : preferences.getString(HOST, "");
        return host == null ? "" : host.trim();
    }

    /** Takes what people paste: "192.168.1.10:7892", "192.168.1.10", or a pasted URL with a scheme. */
    public static void setHost(String address) {
        String host = address == null ? "" : address.trim();
        int scheme = host.indexOf("://");
        if (scheme >= 0) host = host.substring(scheme + 3);
        if (host.contains("/")) host = host.substring(0, host.indexOf('/'));
        // A port belongs in the port field; the address keeps only the host.
        if (host.lastIndexOf(':') > 0) {
            String port = host.substring(host.lastIndexOf(':') + 1);
            host = host.substring(0, host.lastIndexOf(':'));
            try {
                setPort(Integer.parseInt(port));
            } catch (NumberFormatException ignored) {
                // Not a port after all: keep the address as it came.
            }
        }
        put(HOST, host.trim());
    }

    public static int port() {
        SharedPreferences preferences = Features.preferences();
        int port = preferences == null ? 0 : preferences.getInt(PORT, 0);
        return port > 0 && port < 65_536 ? port : DEFAULT_PORT;
    }

    public static void setPort(int port) {
        if (port > 0 && port < 65_536) putInt(PORT, port);
    }

    /**
     * Returns the bridge token, transparently migrating any legacy plaintext {@code bridge_token}
     * entry into Android Keystore encrypted storage ({@code bridge_token_enc}).
     */
    public static String token() {
        SharedPreferences preferences = Features.preferences();
        if (preferences == null) return "";
        String enc = preferences.getString(ENC_TOKEN, "");
        if (enc != null && !enc.isEmpty()) {
            try {
                byte[] blob = Base64.decode(enc, Base64.NO_WRAP);
                return new String(decrypt(blob), StandardCharsets.UTF_8).trim();
            } catch (Throwable t) {
                Utils.logError("Failed to decrypt sf-bridge token", t);
                return "";
            }
        }
        String legacy = preferences.getString(LEGACY_TOKEN, "");
        if (legacy == null) return "";
        String trimmed = legacy.trim();
        if (trimmed.isEmpty()) return "";
        if (!setToken(trimmed)) {
            if (!tokenMigrationWarned) {
                tokenMigrationWarned = true;
                Utils.toast(Strings.t("Could not save the token: secure storage is unavailable."));
            }
            return "";
        }
        return trimmed;
    }

    public static boolean setToken(String token) {
        SharedPreferences preferences = Features.preferences();
        if (preferences == null) return false;
        String trimmed = token == null ? "" : token.trim();
        SharedPreferences.Editor editor = preferences.edit().remove(LEGACY_TOKEN);
        if (trimmed.isEmpty()) {
            editor.remove(ENC_TOKEN).apply();
            return true;
        }
        try {
            byte[] blob = encrypt(trimmed.getBytes(StandardCharsets.UTF_8));
            editor.putString(ENC_TOKEN, Base64.encodeToString(blob, Base64.NO_WRAP)).apply();
            return true;
        } catch (Throwable t) {
            Utils.logError("Android Keystore unavailable for sf-bridge token; refusing plaintext store", t);
            editor.remove(ENC_TOKEN).apply();
            return false;
        }
    }

    /** Normalized 64-char uppercase hex SHA-256 TLS certificate fingerprint, or empty if unpinned. */
    public static String fingerprint() {
        return normalizeFingerprint(getString(TLS_FINGERPRINT, ""));
    }

    public static void setFingerprint(String raw) {
        put(TLS_FINGERPRINT, normalizeFingerprint(raw));
    }

    /** Strips colons/spaces and validates a 64-char SHA-256 hex fingerprint (returns "" if invalid). */
    public static String normalizeFingerprint(String raw) {
        if (raw == null) return "";
        String cleaned = raw.replace(":", "").replace(" ", "").replace("\n", "").replace("\r", "")
            .trim().toUpperCase(Locale.ROOT);
        if (cleaned.length() != 64) return "";
        for (int i = 0; i < cleaned.length(); i++) {
            char c = cleaned.charAt(i);
            boolean hex = (c >= '0' && c <= '9') || (c >= 'A' && c <= 'F');
            if (!hex) return "";
        }
        return cleaned;
    }

    /** Short display form like "40:8F:94:…:B8:74:35". */
    public static String shortFingerprint(String fp) {
        String norm = normalizeFingerprint(fp);
        if (norm.isEmpty()) return "";
        return norm.substring(0, 2) + ":" + norm.substring(2, 4) + ":" + norm.substring(4, 6)
            + "…:" + norm.substring(58, 60) + ":" + norm.substring(60, 62) + ":" + norm.substring(62, 64);
    }

    /** Whether a review can even try the computer: an address and a token are both needed. */
    public static boolean configured() {
        return !host().isEmpty() && !token().isEmpty();
    }

    /** "192.168.1.10:7892", the address as the settings and the saved list show it. */
    public static String address() {
        String host = host();
        return host.isEmpty() ? "" : host + ":" + port();
    }

    /**
     * The addresses a review tries, in order: the one set, then every saved one. A router that hands
     * out addresses by lease can give the computer a different one, and the saved ones are then the
     * only clue where it went.
     */
    public static List<String> candidates() {
        List<String> all = new ArrayList<>();
        String active = address();
        if (!active.isEmpty()) all.add(active);
        for (String saved : saved()) if (!all.contains(saved)) all.add(saved);
        return all;
    }

    /** The addresses a review or a scan actually connected through, newest first. */
    public static List<String> saved() {
        List<String> list = new ArrayList<>();
        String lines = getString(SAVED, "");
        for (String line : lines.split("\n")) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty() && !list.contains(trimmed)) list.add(trimmed);
        }
        return list;
    }

    /** Keeps an address that worked in front of the saved ones. */
    public static void remember(String host, int port) {
        if (host == null || host.trim().isEmpty()) return;
        String entry = host.trim() + ":" + port;
        List<String> list = saved();
        list.remove(entry);
        list.add(0, entry);
        while (list.size() > MAX_SAVED) list.remove(list.size() - 1);
        StringBuilder text = new StringBuilder();
        for (String saved : list) {
            if (text.length() > 0) text.append('\n');
            text.append(saved);
        }
        put(SAVED, text.toString());
    }

    public static void forgetAll() {
        put(SAVED, "");
    }

    /** Makes a saved "host:port" the address reviews start with. */
    public static void use(String address) {
        setHost(address);
    }

    /**
     * Whether a review should look around the network when neither the set address nor a saved one
     * answers. Only with Find the computer on the network, since without it there is nothing to look with.
     */
    public static boolean autoScan() {
        SharedPreferences preferences = Features.preferences();
        return preferences == null || preferences.getBoolean(AUTO_SCAN, true);
    }

    public static void setAutoScan(boolean autoScan) {
        SharedPreferences preferences = Features.preferences();
        if (preferences != null) preferences.edit().putBoolean(AUTO_SCAN, autoScan).apply();
    }

    /**
     * Threads and hash your computer's Stockfish should use, or 0 for Stockfish's own sizing. The
     * computer has the cores and the memory the phone doesn't, so this is the one place a review's
     * search gets bigger than fishnet's single thread and 16 MB.
     */
    public static int threads() {
        SharedPreferences preferences = Features.preferences();
        int threads = preferences == null ? 0 : preferences.getInt(THREADS, 0);
        return threads > 0 ? Math.min(32, threads) : 0;
    }

    public static void setThreads(int threads) {
        putInt(THREADS, threads);
    }

    public static int hashMb() {
        SharedPreferences preferences = Features.preferences();
        if (preferences == null) return 0;
        int hash = preferences.getInt(HASH, 0);
        return hash > 0 ? Math.min(4_096, hash) : 0;
    }

    public static void setHashMb(int hashMb) {
        putInt(HASH, hashMb);
    }

    private static synchronized SecretKey getOrCreateKey() throws Exception {
        KeyStore ks = KeyStore.getInstance(KEYSTORE_PROVIDER);
        ks.load(null);
        if (ks.containsAlias(KEY_ALIAS)) {
            KeyStore.Entry entry = ks.getEntry(KEY_ALIAS, null);
            if (entry instanceof KeyStore.SecretKeyEntry) {
                return ((KeyStore.SecretKeyEntry) entry).getSecretKey();
            }
        }
        KeyGenerator kg = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER);
        KeyGenParameterSpec spec = new KeyGenParameterSpec.Builder(
            KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build();
        kg.init(spec);
        return kg.generateKey();
    }

    private static byte[] encrypt(byte[] plain) throws Exception {
        Cipher cipher = Cipher.getInstance(CIPHER_MODE);
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey());
        byte[] iv = cipher.getIV();
        byte[] ct = cipher.doFinal(plain);
        byte[] out = new byte[1 + iv.length + ct.length];
        out[0] = (byte) iv.length;
        System.arraycopy(iv, 0, out, 1, iv.length);
        System.arraycopy(ct, 0, out, 1 + iv.length, ct.length);
        return out;
    }

    private static byte[] decrypt(byte[] blob) throws Exception {
        if (blob == null || blob.length < 2) throw new IOException("Corrupt token blob");
        int ivLen = blob[0] & 0xFF;
        if (ivLen < GCM_IV_BYTES || blob.length <= 1 + ivLen) throw new IOException("Invalid IV");
        Cipher cipher = Cipher.getInstance(CIPHER_MODE);
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), new GCMParameterSpec(GCM_TAG_BITS, blob, 1, ivLen));
        return cipher.doFinal(blob, 1 + ivLen, blob.length - 1 - ivLen);
    }

    private static String getString(String key, String fallback) {
        SharedPreferences preferences = Features.preferences();
        String value = preferences == null ? null : preferences.getString(key, fallback);
        return value == null ? fallback : value;
    }

    private static void put(String key, String value) {
        SharedPreferences preferences = Features.preferences();
        if (preferences != null) preferences.edit().putString(key, value).apply();
    }

    private static void putInt(String key, int value) {
        SharedPreferences preferences = Features.preferences();
        if (preferences != null) preferences.edit().putInt(key, value).apply();
    }
}
