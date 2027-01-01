package app.mcpengu.extension.sbrpasskey;

import android.app.KeyguardManager;
import android.content.ContentResolver;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.content.pm.SigningInfo;
import android.database.Cursor;
import android.hardware.biometrics.BiometricManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.OpenableColumns;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyInfo;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.SecureRandom;
import java.security.SignatureException;
import java.security.interfaces.ECPublicKey;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.ECPoint;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Encrypted local WebAuthn/Passkey credential vault and FIDO2/COSE/CBOR cryptographic engine.
 *
 * <p>Keys are EC P-256 ({@code secp256r1}, COSE alg {@code -7} ES256), persisted in
 * {@code files/ss_passkeys_v1.enc} wrapped with an {@code AndroidKeyStore} AES-256-GCM
 * master key (with a private-prefs AES-256 fallback if KeyStore is unavailable).
 */
public final class PasskeyCryptoStore {
    private static final String TAG = "app.mcpengu.sbr.Passkey";

    private static final String VAULT_FILE = "ss_passkeys_v1.enc";
    private static final String LEGACY_VAULT_FILE = "morphe_passkeys_v1.enc";
    private static final String AUTOBACKUP_FILE = "ss_passkeys_autobackup.enc";
    private static final String LEGACY_AUTOBACKUP_FILE = "morphe_passkeys_autobackup.enc";
    private static final String KEYSTORE_ALIAS = "ss_passkey_master_v1";
    private static final String LEGACY_KEYSTORE_ALIAS = "morphe_passkey_master_v1";
    private static final String KEYSTORE_ALIAS_SB_V2 = "ss_passkey_master_sb_v2";
    private static final String LEGACY_KEYSTORE_ALIAS_SB_V2 = "morphe_passkey_master_sb_v2";
    private static final String PREFS_NAME = "mcpengu_passkey_prefs";
    private static final String KEY_STORAGE_MODE = "passkey_storage_mode";
    private static final String KEY_HARDWARE_BACKED = "passkey_hardware_backed";
    private static final String KEY_HARDWARE_AUTH_GATE = "passkey_hardware_auth_gate";
    private static final String KEY_CACHED_COUNT = "passkey_cached_count";
    private static final String FALLBACK_PREFS = "ss_passkey_vault_fallback";
    private static final String LEGACY_FALLBACK_PREFS = "morphe_passkey_vault_fallback";
    private static final String FALLBACK_KEY = "aes_key_b64";
    private static final byte VAULT_VERSION = 1;
    private static final byte VAULT_VERSION_SB_V2 = 2;
    private static final int GCM_IV_LEN = 12;
    private static final int GCM_TAG_BITS = 128;

    public static final String STORAGE_MODE_RECOVERABLE = "recoverable";
    public static final String STORAGE_MODE_DEVICE_BOUND = "device-bound";

    public static final String AUTH_BINDING_BIOMETRIC_CRYPTO = "biometric-crypto";
    public static final String AUTH_BINDING_DEVICE_AUTH = "device-auth";
    public static final String AUTH_BINDING_NONE = "none";

    private static final String BACKUP_FORMAT = "ss-passkeys-backup-v1";
    private static final String LEGACY_BACKUP_FORMAT = "morphe-passkeys-backup-v1";
    private static final String KDF_ARGON2ID = "argon2id";
    private static final String KDF_PBKDF2 = "pbkdf2-sha256";
    private static final int ARGON2_MEMORY_KIB = 19_456;
    private static final int ARGON2_ITERATIONS = 3;
    private static final int ARGON2_PARALLELISM = 1;
    private static final int MIN_ARGON2_MEMORY_KIB = 4_096;
    private static final int MAX_ARGON2_MEMORY_KIB = 131_072;
    private static final int MIN_ARGON2_ITERATIONS = 1;
    private static final int MAX_ARGON2_ITERATIONS = 20;
    private static final int MIN_ARGON2_PARALLELISM = 1;
    private static final int MAX_ARGON2_PARALLELISM = 8;
    private static final int PBKDF2_ITERATIONS = 600_000;
    private static final int MIN_PBKDF2_ITERATIONS = 10_000;
    private static final int MAX_PBKDF2_ITERATIONS = 2_000_000;
    private static final int MAX_BACKUP_READ_BYTES = 4 * 1024 * 1024;
    private static final byte[] SUBKEY_DOMAIN =
            "ss-passkey-backup-subkey-v1".getBytes(StandardCharsets.UTF_8);
    private static final byte[] LEGACY_SUBKEY_DOMAIN =
            "morphe-passkey-backup-subkey-v1".getBytes(StandardCharsets.UTF_8);

    private static final Object LOCK = new Object();
    private static final SecureRandom RNG = new SecureRandom();
    private static final ExecutorService VAULT_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "sbx-passkey-vault");
        t.setDaemon(true);
        return t;
    });
    private static final ExecutorService AUTO_BACKUP_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "sbx-passkey-backup");
        t.setDaemon(true);
        return t;
    });

    private static List<PasskeyRecord> sCachedVaultRecords = null;
    private static volatile String sCachedVaultKeyLevel = null;
    private static volatile AutoBackupStatus sCachedAutoBackupStatus = null;
    private static volatile String sCachedSigningCertSha256 = null;
    private static volatile SecretKey sCachedStrongBoxKey = null;
    private static volatile SecretKey sCachedLegacyKey = null;
    private static volatile boolean sCachedLegacyIsHardware = false;
    private static volatile java.lang.reflect.Method sGetSecurityLevelMethod = null;
    private static volatile boolean sGetSecurityLevelChecked = false;

    public static void runOnVaultExecutor(Runnable task) {
        if (task != null) {
            VAULT_EXECUTOR.execute(task);
        }
    }

    private static void persistCachedCount(Context ctx, int count) {
        if (ctx == null) return;
        try {
            ctx.getApplicationContext()
                    .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putInt(KEY_CACHED_COUNT, count)
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    public static boolean isVaultCacheWarm() {
        synchronized (LOCK) {
            return sCachedVaultRecords != null;
        }
    }

    public static int getCachedCount(Context ctx) {
        synchronized (LOCK) {
            if (sCachedVaultRecords != null) {
                return sCachedVaultRecords.size();
            }
        }
        if (ctx == null) return 0;
        Context appCtx = ctx.getApplicationContext();
        File file = vaultFile(appCtx);
        if (!file.isFile() || file.length() < 1 + GCM_IV_LEN + 16) {
            return 0;
        }
        try {
            return appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .getInt(KEY_CACHED_COUNT, -1);
        } catch (Throwable t) {
            return -1;
        }
    }

    public static List<PasskeyRecord> getCachedListIfWarm() {
        synchronized (LOCK) {
            return sCachedVaultRecords != null ? new ArrayList<>(sCachedVaultRecords) : null;
        }
    }

    public static String getCachedVaultKeySecurityLevel(Context ctx) {
        String cached = sCachedVaultKeyLevel;
        if (cached != null) return cached;
        return isStrongBoxSupported(ctx) ? "strongbox" : "tee";
    }

    public static AutoBackupStatus getCachedAutoBackupStatus(Context ctx) {
        AutoBackupStatus cached = sCachedAutoBackupStatus;
        if (cached != null) return cached;
        if (ctx != null && !isAutoBackupConfigured(ctx)) {
            AutoBackupStatus unconfigured = new AutoBackupStatus(false, "", "", 0L, 0, "");
            sCachedAutoBackupStatus = unconfigured;
            return unconfigured;
        }
        return null;
    }

    public static void warmUpAsync(Context ctx, final Runnable onDoneMainThread) {
        if (ctx == null) return;
        final Context appCtx = ctx.getApplicationContext();
        AUTO_BACKUP_EXECUTOR.execute(() -> {
            try {
                listAll(appCtx);
                getVaultKeySecurityLevel(appCtx);
                getAutoBackupStatus(appCtx);
                getRuntimeSigningCertSha256(appCtx);
            } catch (Throwable ignored) {
            }
            if (onDoneMainThread != null) {
                new Handler(Looper.getMainLooper()).post(onDoneMainThread);
            }
        });
    }

    public static final class PasskeyRecord {
        public final String credentialIdB64;
        public final String rpId;
        public final String rpName;
        public final String userIdB64;
        public final String userName;
        public final String userDisplayName;
        public final String privateKeyPkcs8B64;
        public final String publicKeySpkiB64;
        public final String keystoreAlias;
        public final String securityLevel;
        public final String authBinding;
        public long signCount;
        public final long createdAtMs;
        public long lastUsedAtMs;

        public PasskeyRecord(
                String credentialIdB64,
                String rpId,
                String rpName,
                String userIdB64,
                String userName,
                String userDisplayName,
                String privateKeyPkcs8B64,
                String publicKeySpkiB64,
                String keystoreAlias,
                String securityLevel,
                String authBinding,
                long signCount,
                long createdAtMs,
                long lastUsedAtMs) {
            this.credentialIdB64 = credentialIdB64;
            this.rpId = rpId;
            this.rpName = rpName;
            this.userIdB64 = userIdB64;
            this.userName = userName;
            this.userDisplayName = userDisplayName;
            this.privateKeyPkcs8B64 = privateKeyPkcs8B64;
            this.publicKeySpkiB64 = publicKeySpkiB64;
            this.keystoreAlias = keystoreAlias != null ? keystoreAlias : "";
            this.securityLevel = securityLevel != null && !securityLevel.isEmpty()
                    ? securityLevel
                    : (this.keystoreAlias.isEmpty() ? "software-wrapped" : "tee");
            this.authBinding = (authBinding != null && !authBinding.isEmpty())
                    ? authBinding
                    : AUTH_BINDING_NONE;
            this.signCount = signCount;
            this.createdAtMs = createdAtMs;
            this.lastUsedAtMs = lastUsedAtMs;
        }

        public boolean isHardwareBound() {
            return keystoreAlias != null && !keystoreAlias.isEmpty();
        }

        public boolean isBiometricCryptoBound() {
            return AUTH_BINDING_BIOMETRIC_CRYPTO.equals(authBinding) && isHardwareBound();
        }

        public boolean isDeviceAuthBound() {
            return AUTH_BINDING_DEVICE_AUTH.equals(authBinding) && isHardwareBound();
        }

        public boolean isHardwareAuthBound() {
            return isBiometricCryptoBound() || isDeviceAuthBound();
        }

        public String getAuthBindingLabel() {
            if (isBiometricCryptoBound()) {
                return "Biometric CryptoObject (per-use)";
            }
            if (isDeviceAuthBound()) {
                return "Hardware AuthToken (biometric/PIN)";
            }
            return "App-level prompt only";
        }

        public String getSecurityLabel() {
            if ("strongbox".equals(securityLevel)) {
                return "StrongBox (device-bound)";
            }
            if ("tee".equals(securityLevel) || isHardwareBound()) {
                return "Hardware TEE (device-bound)";
            }
            if ("strongbox-vault".equals(securityLevel)) {
                return "Knox Vault (recoverable)";
            }
            if ("tee-vault".equals(securityLevel)) {
                return "Hardware TEE (recoverable)";
            }
            return "Exportable vault";
        }

        public String getFullSecuritySummary() {
            String base = getSecurityLabel();
            if (isBiometricCryptoBound()) {
                return base + " • Biometric CryptoObject";
            }
            if (isDeviceAuthBound()) {
                return base + " • Hardware AuthToken";
            }
            return base;
        }

        public JSONObject toJson() throws Exception {
            JSONObject obj = new JSONObject();
            obj.put("credentialId", credentialIdB64);
            obj.put("rpId", rpId);
            obj.put("rpName", rpName != null ? rpName : rpId);
            obj.put("userId", userIdB64);
            obj.put("userName", userName != null ? userName : "");
            obj.put("userDisplayName", userDisplayName != null ? userDisplayName : "");
            obj.put("privateKeyPkcs8", privateKeyPkcs8B64 != null ? privateKeyPkcs8B64 : "");
            obj.put("publicKeySpki", publicKeySpkiB64);
            obj.put("keystoreAlias", keystoreAlias != null ? keystoreAlias : "");
            obj.put("securityLevel", securityLevel != null ? securityLevel : "software-wrapped");
            obj.put("authBinding", authBinding != null ? authBinding : AUTH_BINDING_NONE);
            obj.put("signCount", signCount);
            obj.put("createdAtMs", createdAtMs);
            obj.put("lastUsedAtMs", lastUsedAtMs);
            return obj;
        }

        public static PasskeyRecord fromJson(JSONObject obj) {
            if (obj == null) return null;
            String credId = obj.optString("credentialId", "");
            String rpId = obj.optString("rpId", "");
            String priv = obj.optString("privateKeyPkcs8", "");
            String pub = obj.optString("publicKeySpki", "");
            String alias = obj.optString("keystoreAlias", "");
            String secLevel = obj.optString("securityLevel", "");
            String auth = obj.optString("authBinding", AUTH_BINDING_NONE);
            if (credId.isEmpty() || rpId.isEmpty() || pub.isEmpty() || (priv.isEmpty() && alias.isEmpty())) {
                return null;
            }
            return new PasskeyRecord(
                    credId,
                    rpId,
                    obj.optString("rpName", rpId),
                    obj.optString("userId", ""),
                    obj.optString("userName", ""),
                    obj.optString("userDisplayName", ""),
                    priv,
                    pub,
                    alias,
                    secLevel,
                    auth,
                    obj.optLong("signCount", 0L),
                    obj.optLong("createdAtMs", 0L),
                    obj.optLong("lastUsedAtMs", 0L));
        }
    }

    private PasskeyCryptoStore() {
    }

    public static String getStorageMode(Context ctx) {
        if (ctx == null) return STORAGE_MODE_RECOVERABLE;
        try {
            String mode = ctx.getApplicationContext()
                    .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .getString(KEY_STORAGE_MODE, STORAGE_MODE_RECOVERABLE);
            return STORAGE_MODE_DEVICE_BOUND.equals(mode)
                    ? STORAGE_MODE_DEVICE_BOUND
                    : STORAGE_MODE_RECOVERABLE;
        } catch (Throwable t) {
            return STORAGE_MODE_RECOVERABLE;
        }
    }

    public static void setStorageMode(Context ctx, String mode) {
        if (ctx == null) return;
        String normalized = STORAGE_MODE_DEVICE_BOUND.equals(mode)
                ? STORAGE_MODE_DEVICE_BOUND
                : STORAGE_MODE_RECOVERABLE;
        try {
            ctx.getApplicationContext()
                    .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_STORAGE_MODE, normalized)
                    .putBoolean(KEY_HARDWARE_BACKED, STORAGE_MODE_DEVICE_BOUND.equals(normalized))
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    public static boolean isHardwareBackedKeysEnabled(Context ctx) {
        return STORAGE_MODE_DEVICE_BOUND.equals(getStorageMode(ctx));
    }

    public static void setHardwareBackedKeysEnabled(Context ctx, boolean enabled) {
        setStorageMode(ctx, enabled ? STORAGE_MODE_DEVICE_BOUND : STORAGE_MODE_RECOVERABLE);
    }

    public static boolean isHardwareAuthGateEnabled(Context ctx) {
        if (ctx == null) return true;
        try {
            return ctx.getApplicationContext()
                    .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .getBoolean(KEY_HARDWARE_AUTH_GATE, true);
        } catch (Throwable t) {
            return true;
        }
    }

    public static void setHardwareAuthGateEnabled(Context ctx, boolean enabled) {
        if (ctx == null) return;
        try {
            ctx.getApplicationContext()
                    .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(KEY_HARDWARE_AUTH_GATE, enabled)
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    public static boolean isDeviceSecure(Context ctx) {
        if (ctx == null) return false;
        try {
            KeyguardManager km = ctx.getSystemService(KeyguardManager.class);
            return km != null && km.isDeviceSecure();
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean canAuthenticateStrongBiometric(Context ctx) {
        if (Build.VERSION.SDK_INT < 30 || ctx == null) return false;
        try {
            if (!isDeviceSecure(ctx)) return false;
            BiometricManager bm = ctx.getSystemService(BiometricManager.class);
            return bm != null
                    && bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                            == BiometricManager.BIOMETRIC_SUCCESS;
        } catch (Throwable t) {
            return false;
        }
    }

    public static String determineHardwareAuthMode(Context ctx) {
        if (Build.VERSION.SDK_INT < 30 || ctx == null) {
            return AUTH_BINDING_NONE;
        }
        if (!isHardwareAuthGateEnabled(ctx) || !isDeviceSecure(ctx)) {
            return AUTH_BINDING_NONE;
        }
        if (canAuthenticateStrongBiometric(ctx)) {
            return AUTH_BINDING_BIOMETRIC_CRYPTO;
        }
        return AUTH_BINDING_DEVICE_AUTH;
    }

    public static boolean isStrongBoxSupported(Context ctx) {
        return Build.VERSION.SDK_INT >= 28
                && ctx != null
                && ctx.getPackageManager().hasSystemFeature(PackageManager.FEATURE_STRONGBOX_KEYSTORE);
    }

    private static String extractSecurityLevelFromKeyInfo(KeyInfo info, boolean requestedStrongBox) {
        if (info == null) {
            return requestedStrongBox ? "strongbox" : "tee";
        }
        if (Build.VERSION.SDK_INT >= 31) {
            try {
                java.lang.reflect.Method m = sGetSecurityLevelMethod;
                if (m == null && !sGetSecurityLevelChecked) {
                    try {
                        m = KeyInfo.class.getMethod("getSecurityLevel");
                        sGetSecurityLevelMethod = m;
                    } finally {
                        sGetSecurityLevelChecked = true;
                    }
                }
                Object res = m != null ? m.invoke(info) : null;
                if (res instanceof Integer) {
                    int lvl = (Integer) res;
                    if (lvl == 2) return "strongbox"; // KeyProperties.SECURITY_LEVEL_STRONGBOX
                    if (lvl == 1) return "tee"; // KeyProperties.SECURITY_LEVEL_TRUSTED_ENVIRONMENT
                    return "software";
                }
            } catch (Throwable ignored) {
            }
        }
        return info.isInsideSecureHardware()
                ? (requestedStrongBox ? "strongbox" : "tee")
                : "software";
    }

    private static KeyInfo getPrivateKeyInfo(PrivateKey priv) {
        if (priv == null) return null;
        try {
            KeyFactory kf = KeyFactory.getInstance(priv.getAlgorithm(), "AndroidKeyStore");
            return kf.getKeySpec(priv, KeyInfo.class);
        } catch (Throwable t) {
            return null;
        }
    }

    private static KeyInfo getSecretKeyInfo(SecretKey key) {
        if (key == null) return null;
        try {
            SecretKeyFactory skf = SecretKeyFactory.getInstance(key.getAlgorithm(), "AndroidKeyStore");
            return (KeyInfo) skf.getKeySpec(key, KeyInfo.class);
        } catch (Throwable t) {
            return null;
        }
    }

    public static String getVaultKeySecurityLevel(Context ctx) {
        String cached = sCachedVaultKeyLevel;
        if (cached != null) return cached;
        if (ctx == null) return "software";
        Context appCtx = ctx.getApplicationContext();
        synchronized (LOCK) {
            cached = sCachedVaultKeyLevel;
            if (cached != null) return cached;
            try {
                File file = vaultFile(appCtx);
                if (file.isFile() && file.length() >= 1 + GCM_IV_LEN + 16) {
                    // Triggers v1 -> v2 StrongBox migration if needed.
                    readVaultLocked(appCtx);
                    if (sCachedVaultKeyLevel != null) {
                        return sCachedVaultKeyLevel;
                    }
                }
                KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
                ks.load(null);
                for (String alias : new String[]{KEYSTORE_ALIAS_SB_V2, LEGACY_KEYSTORE_ALIAS_SB_V2}) {
                    if (ks.containsAlias(alias)) {
                        KeyStore.Entry entry = ks.getEntry(alias, null);
                        if (entry instanceof KeyStore.SecretKeyEntry) {
                            String lvl = extractSecurityLevelFromKeyInfo(
                                    getSecretKeyInfo(((KeyStore.SecretKeyEntry) entry).getSecretKey()), true);
                            sCachedVaultKeyLevel = lvl;
                            return lvl;
                        }
                    }
                }
                for (String alias : new String[]{KEYSTORE_ALIAS, LEGACY_KEYSTORE_ALIAS}) {
                    if (ks.containsAlias(alias)) {
                        KeyStore.Entry entry = ks.getEntry(alias, null);
                        if (entry instanceof KeyStore.SecretKeyEntry) {
                            String lvl = extractSecurityLevelFromKeyInfo(
                                    getSecretKeyInfo(((KeyStore.SecretKeyEntry) entry).getSecretKey()), false);
                            sCachedVaultKeyLevel = lvl;
                            return lvl;
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        String est = isStrongBoxSupported(appCtx) ? "strongbox" : "software";
        sCachedVaultKeyLevel = est;
        return est;
    }

    public static String b64UrlEncode(byte[] bytes) {
        return Base64.encodeToString(bytes, Base64.URL_SAFE | Base64.NO_PADDING | Base64.NO_WRAP);
    }

    public static byte[] b64UrlDecode(String str) {
        if (str == null || str.isEmpty()) return new byte[0];
        return Base64.decode(str, Base64.URL_SAFE | Base64.NO_PADDING | Base64.NO_WRAP);
    }

    // --- Vault Persistence (AndroidKeyStore AES-256-GCM) ---

    private static SecretKey getOrCreateStrongBoxVaultKey(Context ctx) throws Exception {
        if (!isStrongBoxSupported(ctx)) {
            throw new IllegalStateException("StrongBox unavailable");
        }
        SecretKey cached = sCachedStrongBoxKey;
        if (cached != null) return cached;
        KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
        ks.load(null);
        for (String alias : new String[]{KEYSTORE_ALIAS_SB_V2, LEGACY_KEYSTORE_ALIAS_SB_V2}) {
            if (ks.containsAlias(alias)) {
                KeyStore.Entry entry = ks.getEntry(alias, null);
                if (entry instanceof KeyStore.SecretKeyEntry) {
                    SecretKey existing = ((KeyStore.SecretKeyEntry) entry).getSecretKey();
                    if ("strongbox".equals(extractSecurityLevelFromKeyInfo(getSecretKeyInfo(existing), true))) {
                        sCachedStrongBoxKey = existing;
                        return existing;
                    }
                }
            }
        }
        KeyGenerator kg = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        KeyGenParameterSpec sbSpec = new KeyGenParameterSpec.Builder(
                KEYSTORE_ALIAS_SB_V2,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setIsStrongBoxBacked(true)
                .build();
        kg.init(sbSpec);
        SecretKey generated = kg.generateKey();
        String verified = extractSecurityLevelFromKeyInfo(getSecretKeyInfo(generated), true);
        if (!"strongbox".equals(verified)) {
            deleteKeystoreEntryQuietly(KEYSTORE_ALIAS_SB_V2);
            throw new IllegalStateException("StrongBox vault key downgraded to " + verified);
        }
        sCachedStrongBoxKey = generated;
        return generated;
    }

    private static SecretKey getOrCreateLegacyVaultKey(Context ctx) {
        SecretKey cached = sCachedLegacyKey;
        if (cached != null) return cached;
        try {
            KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
            ks.load(null);
            for (String alias : new String[]{KEYSTORE_ALIAS, LEGACY_KEYSTORE_ALIAS}) {
                if (ks.containsAlias(alias)) {
                    KeyStore.Entry entry = ks.getEntry(alias, null);
                    if (entry instanceof KeyStore.SecretKeyEntry) {
                        SecretKey existing = ((KeyStore.SecretKeyEntry) entry).getSecretKey();
                        String lvl = extractSecurityLevelFromKeyInfo(getSecretKeyInfo(existing), false);
                        sCachedLegacyIsHardware = "tee".equals(lvl) || "strongbox".equals(lvl);
                        sCachedLegacyKey = existing;
                        return existing;
                    }
                }
            }
            KeyGenerator kg = KeyGenerator.getInstance(
                    KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
            KeyGenParameterSpec spec = new KeyGenParameterSpec.Builder(
                    KEYSTORE_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build();
            kg.init(spec);
            SecretKey generated = kg.generateKey();
            String lvl = extractSecurityLevelFromKeyInfo(getSecretKeyInfo(generated), false);
            sCachedLegacyIsHardware = "tee".equals(lvl) || "strongbox".equals(lvl);
            sCachedLegacyKey = generated;
            return generated;
        } catch (Throwable t) {
            Log.w(TAG, "AndroidKeyStore unavailable, using private fallback key", t);
            sCachedLegacyIsHardware = false;
            SharedPreferences sp = ctx.getSharedPreferences(FALLBACK_PREFS, Context.MODE_PRIVATE);
            String existing = sp.getString(FALLBACK_KEY, null);
            if (existing == null || existing.isEmpty()) {
                String legacy = ctx.getSharedPreferences(LEGACY_FALLBACK_PREFS, Context.MODE_PRIVATE)
                        .getString(FALLBACK_KEY, null);
                if (legacy != null && !legacy.isEmpty()) {
                    sp.edit().putString(FALLBACK_KEY, legacy).apply();
                    existing = legacy;
                }
            }
            byte[] raw;
            if (existing != null && !existing.isEmpty()) {
                raw = Base64.decode(existing, Base64.NO_WRAP);
            } else {
                raw = new byte[32];
                RNG.nextBytes(raw);
                sp.edit().putString(FALLBACK_KEY, Base64.encodeToString(raw, Base64.NO_WRAP)).apply();
            }
            try {
                SecretKeySpec spec = new SecretKeySpec(raw, "AES");
                sCachedLegacyKey = spec;
                return spec;
            } finally {
                Arrays.fill(raw, (byte) 0);
            }
        }
    }

    private static List<PasskeyRecord> readVaultLocked(Context ctx) {
        if (sCachedVaultRecords != null) {
            return new ArrayList<>(sCachedVaultRecords);
        }
        List<PasskeyRecord> out = new ArrayList<>();
        File file = vaultFile(ctx);
        boolean legacyFile = !VAULT_FILE.equals(file.getName());
        if (!file.isFile() || file.length() < 1 + GCM_IV_LEN + 16) {
            sCachedVaultRecords = new ArrayList<>();
            persistCachedCount(ctx, 0);
            return out;
        }
        byte ver = 0;
        byte[] plain = null;
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] all = new byte[(int) file.length()];
            int read = 0;
            while (read < all.length) {
                int r = fis.read(all, read, all.length - read);
                if (r < 0) break;
                read += r;
            }
            if (read < 1 + GCM_IV_LEN + 16) {
                sCachedVaultRecords = new ArrayList<>();
                persistCachedCount(ctx, 0);
                return out;
            }
            ver = all[0];
            if (ver != VAULT_VERSION && ver != VAULT_VERSION_SB_V2) {
                return out;
            }
            byte[] iv = Arrays.copyOfRange(all, 1, 1 + GCM_IV_LEN);
            byte[] ct = Arrays.copyOfRange(all, 1 + GCM_IV_LEN, read);
            SecretKey key = (ver == VAULT_VERSION_SB_V2)
                    ? getOrCreateStrongBoxVaultKey(ctx)
                    : getOrCreateLegacyVaultKey(ctx);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_BITS, iv));
            plain = cipher.doFinal(ct);
            JSONObject root = new JSONObject(new String(plain, StandardCharsets.UTF_8));
            JSONArray arr = root.optJSONArray("credentials");
            if (arr != null) {
                for (int i = 0; i < arr.length(); i++) {
                    PasskeyRecord rec = PasskeyRecord.fromJson(arr.optJSONObject(i));
                    if (rec != null) out.add(rec);
                }
            }
        } catch (Throwable t) {
            sCachedStrongBoxKey = null;
            sCachedLegacyKey = null;
            Log.w(TAG, "Failed to read passkey vault", t);
            return out;
        } finally {
            if (plain != null) {
                Arrays.fill(plain, (byte) 0);
            }
        }

        byte finalVer = ver;
        boolean wroteNewFile = false;
        if (ver == VAULT_VERSION && isStrongBoxSupported(ctx)) {
            try {
                byte writtenVer = writeVaultLocked(ctx, out);
                wroteNewFile = true;
                if (writtenVer == VAULT_VERSION_SB_V2) {
                    finalVer = VAULT_VERSION_SB_V2;
                    deleteKeystoreEntryQuietly(KEYSTORE_ALIAS);
                    Log.i(TAG, "Migrated passkey vault master key to StrongBox (Knox Vault)");
                }
            } catch (Throwable migrateErr) {
                Log.w(TAG, "StrongBox vault key migration skipped, keeping v1 vault", migrateErr);
            }
        }
        if (legacyFile && !wroteNewFile && !new File(ctx.getFilesDir(), VAULT_FILE).isFile()) {
            try {
                writeVaultLocked(ctx, out);
                wroteNewFile = true;
            } catch (Throwable copyErr) {
                Log.w(TAG, "Failed to migrate legacy passkey vault file", copyErr);
            }
        }
        if (legacyFile && wroteNewFile) {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
        sCachedVaultRecords = new ArrayList<>(out);
        persistCachedCount(ctx, out.size());
        if (sCachedVaultKeyLevel == null) {
            sCachedVaultKeyLevel = (finalVer == VAULT_VERSION_SB_V2)
                    ? "strongbox"
                    : (sCachedLegacyIsHardware ? "tee" : "software");
        }
        return out;
    }

    private static byte writeVaultLocked(Context ctx, List<PasskeyRecord> records) throws Exception {
        JSONArray arr = new JSONArray();
        for (PasskeyRecord rec : records) {
            arr.put(rec.toJson());
        }
        JSONObject root = new JSONObject();
        root.put("version", 1);
        root.put("credentials", arr);
        byte[] plain = root.toString().getBytes(StandardCharsets.UTF_8);

        byte versionToWrite = VAULT_VERSION;
        byte[] iv;
        byte[] ct;
        try {
            SecretKey key = getOrCreateStrongBoxVaultKey(ctx);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key);
            iv = cipher.getIV();
            ct = cipher.doFinal(plain);
            versionToWrite = VAULT_VERSION_SB_V2;
        } catch (Throwable sbErr) {
            if (isStrongBoxSupported(ctx)) {
                Log.w(TAG, "StrongBox AES-GCM unavailable, using legacy vault key", sbErr);
            }
            SecretKey key = getOrCreateLegacyVaultKey(ctx);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key);
            iv = cipher.getIV();
            ct = cipher.doFinal(plain);
            versionToWrite = VAULT_VERSION;
        } finally {
            Arrays.fill(plain, (byte) 0);
        }

        File target = new File(ctx.getFilesDir(), VAULT_FILE);
        File tmp = new File(ctx.getFilesDir(), VAULT_FILE + ".tmp");
        try (FileOutputStream fos = new FileOutputStream(tmp)) {
            fos.write(versionToWrite);
            fos.write(iv);
            fos.write(ct);
            fos.getFD().sync();
        }
        if (!tmp.renameTo(target)) {
            try (FileOutputStream fos = new FileOutputStream(target)) {
                fos.write(versionToWrite);
                fos.write(iv);
                fos.write(ct);
                fos.getFD().sync();
            }
            tmp.delete();
        }
        sCachedVaultRecords = new ArrayList<>(records);
        persistCachedCount(ctx, records.size());
        sCachedVaultKeyLevel = (versionToWrite == VAULT_VERSION_SB_V2)
                ? "strongbox"
                : (sCachedLegacyIsHardware ? "tee" : "software");
        return versionToWrite;
    }

    // --- CRUD & Queries ---

    public static List<PasskeyRecord> listAll(Context ctx) {
        if (ctx == null) return new ArrayList<>();
        synchronized (LOCK) {
            return readVaultLocked(ctx.getApplicationContext());
        }
    }

    public static int count(Context ctx) {
        return listAll(ctx).size();
    }

    private static Set<String> encodeCredentialIdSet(List<byte[]> ids) {
        if (ids == null || ids.isEmpty()) return null;
        Set<String> set = new HashSet<>(ids.size() * 2);
        for (byte[] id : ids) {
            if (id != null && id.length > 0) {
                set.add(b64UrlEncode(id));
            }
        }
        return set;
    }

    public static List<PasskeyRecord> findForRp(Context ctx, String rpId, List<byte[]> allowCredentialIds) {
        List<PasskeyRecord> matches = new ArrayList<>();
        if (ctx == null || rpId == null || rpId.isEmpty()) return matches;
        List<PasskeyRecord> all = listAll(ctx);
        Set<String> allowSet = encodeCredentialIdSet(allowCredentialIds);
        for (PasskeyRecord rec : all) {
            if (!rpId.equalsIgnoreCase(rec.rpId)) continue;
            if (allowSet != null && !allowSet.contains(rec.credentialIdB64)) continue;
            matches.add(rec);
        }
        return matches;
    }

    public static boolean hasExcludedCredential(Context ctx, String rpId, List<byte[]> excludeCredentialIds) {
        if (ctx == null || rpId == null || excludeCredentialIds == null || excludeCredentialIds.isEmpty()) {
            return false;
        }
        Set<String> excludeSet = encodeCredentialIdSet(excludeCredentialIds);
        if (excludeSet == null || excludeSet.isEmpty()) return false;
        List<PasskeyRecord> all = listAll(ctx);
        for (PasskeyRecord rec : all) {
            if (!rpId.equalsIgnoreCase(rec.rpId)) continue;
            if (excludeSet.contains(rec.credentialIdB64)) {
                return true;
            }
        }
        return false;
    }

    private static File vaultFile(Context ctx) {
        File current = new File(ctx.getFilesDir(), VAULT_FILE);
        if (current.isFile()) return current;
        File legacy = new File(ctx.getFilesDir(), LEGACY_VAULT_FILE);
        return legacy.isFile() ? legacy : current;
    }

    private static File autoBackupFile(Context ctx) {
        File current = new File(ctx.getFilesDir(), AUTOBACKUP_FILE);
        if (current.isFile()) return current;
        File legacy = new File(ctx.getFilesDir(), LEGACY_AUTOBACKUP_FILE);
        return legacy.isFile() ? legacy : current;
    }

    private static boolean isSupportedBackupFormat(String fmt) {
        return BACKUP_FORMAT.equals(fmt) || LEGACY_BACKUP_FORMAT.equals(fmt);
    }

    private static void deleteKeystoreEntryQuietly(String alias) {
        if (alias == null || alias.isEmpty()) return;
        try {
            KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
            ks.load(null);
            if (ks.containsAlias(alias)) {
                ks.deleteEntry(alias);
            }
        } catch (Throwable t) {
            Log.w(TAG, "Failed to delete AndroidKeyStore alias", t);
        }
    }

    private static final class GeneratedHardwareKey {
        final KeyPair keyPair;
        final String securityLevel;
        final String authBinding;

        GeneratedHardwareKey(KeyPair keyPair, String securityLevel, String authBinding) {
            this.keyPair = keyPair;
            this.securityLevel = securityLevel;
            this.authBinding = authBinding;
        }
    }

    private static GeneratedHardwareKey generateHardwareEcKeyPair(
            String alias, boolean useStrongBox, String authMode) throws Exception {
        KeyPairGenerator kpg = KeyPairGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_EC, "AndroidKeyStore");
        KeyGenParameterSpec.Builder builder = new KeyGenParameterSpec.Builder(
                alias, KeyProperties.PURPOSE_SIGN)
                .setAlgorithmParameterSpec(new ECGenParameterSpec("secp256r1"))
                .setDigests(KeyProperties.DIGEST_SHA256);
        if (useStrongBox) {
            builder.setIsStrongBoxBacked(true);
        }
        if (Build.VERSION.SDK_INT >= 30) {
            if (AUTH_BINDING_BIOMETRIC_CRYPTO.equals(authMode)) {
                builder.setUserAuthenticationRequired(true)
                        .setUserAuthenticationParameters(0, KeyProperties.AUTH_BIOMETRIC_STRONG)
                        .setInvalidatedByBiometricEnrollment(false);
            } else if (AUTH_BINDING_DEVICE_AUTH.equals(authMode)) {
                builder.setUserAuthenticationRequired(true)
                        .setUserAuthenticationParameters(
                                15,
                                KeyProperties.AUTH_BIOMETRIC_STRONG
                                        | KeyProperties.AUTH_DEVICE_CREDENTIAL)
                        .setInvalidatedByBiometricEnrollment(false);
            }
        }
        kpg.initialize(builder.build());
        KeyPair kp = kpg.generateKeyPair();
        KeyInfo info = getPrivateKeyInfo(kp.getPrivate());
        String verifiedSec = extractSecurityLevelFromKeyInfo(info, useStrongBox);
        if (useStrongBox && !"strongbox".equals(verifiedSec)) {
            deleteKeystoreEntryQuietly(alias);
            throw new IllegalStateException("Expected StrongBox key, got " + verifiedSec);
        }
        String verifiedAuth = authMode;
        if (!AUTH_BINDING_NONE.equals(authMode)
                && (info == null || !info.isUserAuthenticationRequired())) {
            verifiedAuth = AUTH_BINDING_NONE;
        }
        return new GeneratedHardwareKey(kp, verifiedSec, verifiedAuth);
    }

    private static GeneratedHardwareKey tryGenerateHardwareLadder(
            String alias, boolean useStrongBox, String desiredAuth) {
        List<String> authModes = new ArrayList<>();
        authModes.add(desiredAuth);
        if (AUTH_BINDING_BIOMETRIC_CRYPTO.equals(desiredAuth)) {
            authModes.add(AUTH_BINDING_DEVICE_AUTH);
        }
        if (!AUTH_BINDING_NONE.equals(desiredAuth)) {
            authModes.add(AUTH_BINDING_NONE);
        }
        for (String authMode : authModes) {
            try {
                return generateHardwareEcKeyPair(alias, useStrongBox, authMode);
            } catch (Throwable t) {
                deleteKeystoreEntryQuietly(alias);
                Log.w(TAG, "Keygen failed (strongBox=" + useStrongBox + ", auth=" + authMode + ")", t);
            }
        }
        return null;
    }

    public static PasskeyRecord createCredential(
            Context ctx,
            String rpId,
            String rpName,
            byte[] userId,
            String userName,
            String userDisplayName) throws Exception {
        Context appCtx = ctx.getApplicationContext();
        String canonicalRpId = rpId != null ? rpId.trim().toLowerCase(Locale.US) : "";
        byte[] credId = new byte[32];
        RNG.nextBytes(credId);
        String credIdB64 = b64UrlEncode(credId);
        String userIdB64 = b64UrlEncode(userId != null ? userId : new byte[0]);

        String privB64 = "";
        String pubB64;
        String keystoreAlias = "";
        String securityLevel = "software-wrapped";
        String authBinding = AUTH_BINDING_NONE;

        if (STORAGE_MODE_DEVICE_BOUND.equals(getStorageMode(appCtx))) {
            String alias = "ss_pk_" + credIdB64;
            String desiredAuth = determineHardwareAuthMode(appCtx);
            GeneratedHardwareKey hw = null;
            if (isStrongBoxSupported(appCtx)) {
                hw = tryGenerateHardwareLadder(alias, true, desiredAuth);
            }
            if (hw == null) {
                hw = tryGenerateHardwareLadder(alias, false, desiredAuth);
            }
            if (hw == null) {
                throw new IllegalStateException("Hardware-backed device-bound key generation failed");
            }
            keystoreAlias = alias;
            securityLevel = hw.securityLevel;
            authBinding = hw.authBinding;
            pubB64 = b64UrlEncode(hw.keyPair.getPublic().getEncoded());
        } else {
            KeyPairGenerator kpg = KeyPairGenerator.getInstance("EC");
            kpg.initialize(new ECGenParameterSpec("secp256r1"), RNG);
            KeyPair kp = kpg.generateKeyPair();
            byte[] encodedPriv = kp.getPrivate().getEncoded();
            try {
                privB64 = b64UrlEncode(encodedPriv);
            } finally {
                if (encodedPriv != null) Arrays.fill(encodedPriv, (byte) 0);
            }
            pubB64 = b64UrlEncode(kp.getPublic().getEncoded());
            String vaultLvl = getVaultKeySecurityLevel(appCtx);
            if ("strongbox".equals(vaultLvl) || ("software".equals(vaultLvl) && isStrongBoxSupported(appCtx))) {
                securityLevel = "strongbox-vault";
            } else if ("tee".equals(vaultLvl)) {
                securityLevel = "tee-vault";
            } else {
                securityLevel = "software-wrapped";
            }
        }

        long now = System.currentTimeMillis();
        PasskeyRecord rec = new PasskeyRecord(
                credIdB64,
                canonicalRpId,
                (rpName != null && !rpName.isEmpty()) ? rpName : canonicalRpId,
                userIdB64,
                userName != null ? userName : "",
                userDisplayName != null ? userDisplayName : "",
                privB64,
                pubB64,
                keystoreAlias,
                securityLevel,
                authBinding,
                1L,
                now,
                now);

        synchronized (LOCK) {
            List<PasskeyRecord> records = readVaultLocked(appCtx);
            // WebAuthn: replace any existing resident credential with the same (rpId, userId).
            Iterator<PasskeyRecord> it = records.iterator();
            while (it.hasNext()) {
                PasskeyRecord existing = it.next();
                if (rpId.equalsIgnoreCase(existing.rpId) && userIdB64.equals(existing.userIdB64)) {
                    deleteKeystoreEntryQuietly(existing.keystoreAlias);
                    it.remove();
                }
            }
            records.add(0, rec);
            writeVaultLocked(appCtx, records);
        }
        syncAutoBackupAsync(appCtx);
        return rec;
    }

    public static void incrementSignCount(Context ctx, String credentialIdB64) {
        if (ctx == null || credentialIdB64 == null) return;
        Context appCtx = ctx.getApplicationContext();
        synchronized (LOCK) {
            List<PasskeyRecord> records = readVaultLocked(appCtx);
            boolean changed = false;
            for (PasskeyRecord rec : records) {
                if (credentialIdB64.equals(rec.credentialIdB64)) {
                    rec.signCount = Math.max(1L, rec.signCount + 1L);
                    rec.lastUsedAtMs = System.currentTimeMillis();
                    changed = true;
                    break;
                }
            }
            if (changed) {
                try {
                    writeVaultLocked(appCtx, records);
                } catch (Throwable t) {
                    Log.w(TAG, "Failed to update signCount", t);
                    return;
                }
                syncAutoBackupAsync(appCtx);
            }
        }
    }

    public static boolean deleteById(Context ctx, String credentialIdB64) {
        if (ctx == null || credentialIdB64 == null) return false;
        Context appCtx = ctx.getApplicationContext();
        synchronized (LOCK) {
            List<PasskeyRecord> records = readVaultLocked(appCtx);
            Iterator<PasskeyRecord> it = records.iterator();
            boolean removed = false;
            while (it.hasNext()) {
                PasskeyRecord existing = it.next();
                if (credentialIdB64.equals(existing.credentialIdB64)) {
                    deleteKeystoreEntryQuietly(existing.keystoreAlias);
                    it.remove();
                    removed = true;
                }
            }
            if (removed) {
                try {
                    writeVaultLocked(appCtx, records);
                } catch (Throwable t) {
                    Log.w(TAG, "Failed to write vault after delete", t);
                    return false;
                }
                syncAutoBackupAsync(appCtx);
            }
            return removed;
        }
    }

    public static void clearAll(Context ctx) {
        if (ctx == null) return;
        Context appCtx = ctx.getApplicationContext();
        synchronized (LOCK) {
            try {
                for (PasskeyRecord existing : readVaultLocked(appCtx)) {
                    deleteKeystoreEntryQuietly(existing.keystoreAlias);
                }
                writeVaultLocked(appCtx, new ArrayList<>());
            } catch (Throwable t) {
                Log.w(TAG, "Failed to clear passkey vault", t);
                return;
            }
        }
        syncAutoBackupAsync(appCtx);
    }

    // --- WebAuthn Crypto & CBOR Encoding ---

    private static byte[] bigIntToUnsigned32(BigInteger val) {
        byte[] raw = val.toByteArray();
        byte[] out = new byte[32];
        if (raw.length == 32) {
            return raw;
        }
        if (raw.length > 32) {
            System.arraycopy(raw, raw.length - 32, out, 0, 32);
        } else {
            System.arraycopy(raw, 0, out, 32 - raw.length, raw.length);
        }
        return out;
    }

    public static byte[] encodeCoseEc2P256PublicKey(byte[] spkiBytes) throws Exception {
        KeyFactory kf = KeyFactory.getInstance("EC");
        ECPublicKey pub = (ECPublicKey) kf.generatePublic(new X509EncodedKeySpec(spkiBytes));
        ECPoint w = pub.getW();
        byte[] x32 = bigIntToUnsigned32(w.getAffineX());
        byte[] y32 = bigIntToUnsigned32(w.getAffineY());

        ByteArrayOutputStream out = new ByteArrayOutputStream(77);
        out.write(0xA5); // map(5)
        // 1 (kty) -> 2 (EC2)
        out.write(0x01);
        out.write(0x02);
        // 3 (alg) -> -7 (ES256; CBOR negative int: -1 - 6 = 0x26)
        out.write(0x03);
        out.write(0x26);
        // -1 (crv) -> 1 (P-256)
        out.write(0x20);
        out.write(0x01);
        // -2 (x) -> bstr(32)
        out.write(0x21);
        out.write(0x58);
        out.write(0x20);
        out.write(x32);
        // -3 (y) -> bstr(32)
        out.write(0x22);
        out.write(0x58);
        out.write(0x20);
        out.write(y32);
        return out.toByteArray();
    }

    private static void writeUint32Be(ByteArrayOutputStream out, long v) {
        out.write((int) ((v >>> 24) & 0xFF));
        out.write((int) ((v >>> 16) & 0xFF));
        out.write((int) ((v >>> 8) & 0xFF));
        out.write((int) (v & 0xFF));
    }

    public static byte[] buildMakeCredentialAuthData(
            String rpId,
            boolean userVerified,
            boolean backupEligible,
            boolean backupState,
            long signCount,
            byte[] credId,
            byte[] coseKey) throws Exception {
        byte[] rpIdHash = MessageDigest.getInstance("SHA-256")
                .digest(rpId.getBytes(StandardCharsets.UTF_8));
        // UP (0x01) | UV (0x04) | BE (0x08) | BS (0x10) | AT (0x40)
        int flags = 0x41
                | (userVerified ? 0x04 : 0x00)
                | (backupEligible ? 0x08 : 0x00)
                | (backupEligible && backupState ? 0x10 : 0x00);

        ByteArrayOutputStream out = new ByteArrayOutputStream(37 + 18 + credId.length + coseKey.length);
        out.write(rpIdHash);
        out.write(flags);
        writeUint32Be(out, signCount);
        out.write(new byte[16]); // AAGUID = 0000...
        out.write((credId.length >>> 8) & 0xFF);
        out.write(credId.length & 0xFF);
        out.write(credId);
        out.write(coseKey);
        return out.toByteArray();
    }

    public static byte[] buildGetAssertionAuthData(
            String rpId,
            boolean userVerified,
            boolean backupEligible,
            boolean backupState,
            long signCount) throws Exception {
        byte[] rpIdHash = MessageDigest.getInstance("SHA-256")
                .digest(rpId.getBytes(StandardCharsets.UTF_8));
        // UP (0x01) | UV (0x04) | BE (0x08) | BS (0x10)
        int flags = 0x01
                | (userVerified ? 0x04 : 0x00)
                | (backupEligible ? 0x08 : 0x00)
                | (backupEligible && backupState ? 0x10 : 0x00);

        ByteArrayOutputStream out = new ByteArrayOutputStream(37);
        out.write(rpIdHash);
        out.write(flags);
        writeUint32Be(out, signCount);
        return out.toByteArray();
    }

    public static byte[] buildNoneAttestationObject(byte[] authData) {
        ByteArrayOutputStream out = new ByteArrayOutputStream(28 + authData.length);
        out.write(0xA3); // map(3)
        // "fmt": "none"
        out.write(0x63);
        out.write('f');
        out.write('m');
        out.write('t');
        out.write(0x64);
        out.write('n');
        out.write('o');
        out.write('n');
        out.write('e');
        // "attStmt": {}
        out.write(0x67);
        out.write('a');
        out.write('t');
        out.write('t');
        out.write('S');
        out.write('t');
        out.write('m');
        out.write('t');
        out.write(0xA0);
        // "authData": bstr
        out.write(0x68);
        out.write('a');
        out.write('u');
        out.write('t');
        out.write('h');
        out.write('D');
        out.write('a');
        out.write('t');
        out.write('a');
        if (authData.length < 24) {
            out.write(0x40 | authData.length);
        } else if (authData.length < 256) {
            out.write(0x58);
            out.write(authData.length);
        } else {
            out.write(0x59);
            out.write((authData.length >>> 8) & 0xFF);
            out.write(authData.length & 0xFF);
        }
        out.write(authData, 0, authData.length);
        return out.toByteArray();
    }

    public static java.security.Signature initHardwareSignature(PasskeyRecord rec) throws Exception {
        if (rec == null || !rec.isHardwareBound()) {
            throw new IllegalArgumentException("PasskeyRecord is not hardware-bound");
        }
        KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
        ks.load(null);
        PrivateKey priv = (PrivateKey) ks.getKey(rec.keystoreAlias, null);
        if (priv == null) {
            throw new SignatureException("Hardware-bound key missing: " + rec.keystoreAlias);
        }
        java.security.Signature sig = java.security.Signature.getInstance("SHA256withECDSA");
        sig.initSign(priv);
        return sig;
    }

    public static byte[] finishSignature(
            java.security.Signature sig, byte[] authData, byte[] clientDataHash) throws Exception {
        if (sig == null) {
            throw new IllegalArgumentException("Signature is null");
        }
        sig.update(authData);
        sig.update(clientDataHash);
        byte[] der = sig.sign();
        if (der == null || der.length == 0) {
            throw new SignatureException("Empty ECDSA signature");
        }
        return der;
    }

    public static byte[] signEcdsaP256(
            PasskeyRecord rec, byte[] authData, byte[] clientDataHash) throws Exception {
        if (rec == null) {
            throw new IllegalArgumentException("PasskeyRecord is null");
        }
        if (rec.isHardwareBound()) {
            return finishSignature(initHardwareSignature(rec), authData, clientDataHash);
        }
        byte[] pkcs8Bytes = b64UrlDecode(rec.privateKeyPkcs8B64);
        try {
            KeyFactory kf = KeyFactory.getInstance("EC");
            PrivateKey priv = kf.generatePrivate(new PKCS8EncodedKeySpec(pkcs8Bytes));
            java.security.Signature sig = java.security.Signature.getInstance("SHA256withECDSA");
            sig.initSign(priv);
            return finishSignature(sig, authData, clientDataHash);
        } finally {
            Arrays.fill(pkcs8Bytes, (byte) 0);
        }
    }

    // --- Passphrase-Encrypted Backup Export / Import ---

    public static String exportEncryptedBackup(Context ctx, String passphrase) throws Exception {
        if (passphrase == null || passphrase.isEmpty()) {
            throw new IllegalArgumentException("Passphrase is required");
        }
        List<PasskeyRecord> records = listAll(ctx);
        JSONArray arr = new JSONArray();
        for (PasskeyRecord rec : records) {
            if (!rec.isHardwareBound()) {
                arr.put(rec.toJson());
            }
        }
        if (arr.length() == 0) {
            throw new IllegalStateException(
                    "All saved passkeys are hardware-bound (StrongBox/TEE) and cannot be exported.");
        }
        JSONObject payload = new JSONObject();
        payload.put("exportedAtMs", System.currentTimeMillis());
        payload.put("count", arr.length());
        payload.put("credentials", arr);
        byte[] plain = payload.toString().getBytes(StandardCharsets.UTF_8);

        byte[] salt = new byte[16];
        RNG.nextBytes(salt);
        byte[] syncSalt = new byte[16];
        RNG.nextBytes(syncSalt);
        String saltB64 = b64UrlEncode(salt);
        String syncSaltB64 = b64UrlEncode(syncSalt);
        byte[] masterKey = null;
        byte[] subKey = null;
        byte[] iv;
        byte[] ct;
        try {
            masterKey = deriveArgon2KeyBytes(
                    passphrase, salt, ARGON2_MEMORY_KIB, ARGON2_ITERATIONS, ARGON2_PARALLELISM);
            subKey = derivePerSyncAesKey(masterKey, syncSalt, BACKUP_FORMAT);
            iv = new byte[GCM_IV_LEN];
            RNG.nextBytes(iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(
                    Cipher.ENCRYPT_MODE,
                    new SecretKeySpec(subKey, "AES"),
                    new GCMParameterSpec(GCM_TAG_BITS, iv));
            cipher.updateAAD(buildArgon2BackupAad(
                    BACKUP_FORMAT,
                    ARGON2_MEMORY_KIB,
                    ARGON2_ITERATIONS,
                    ARGON2_PARALLELISM,
                    saltB64,
                    syncSaltB64));
            ct = cipher.doFinal(plain);
        } finally {
            Arrays.fill(plain, (byte) 0);
            if (masterKey != null) Arrays.fill(masterKey, (byte) 0);
            if (subKey != null) Arrays.fill(subKey, (byte) 0);
        }

        JSONObject envelope = new JSONObject();
        envelope.put("format", BACKUP_FORMAT);
        envelope.put("kdf", KDF_ARGON2ID);
        envelope.put("mKiB", ARGON2_MEMORY_KIB);
        envelope.put("t", ARGON2_ITERATIONS);
        envelope.put("p", ARGON2_PARALLELISM);
        envelope.put("salt", saltB64);
        envelope.put("syncSalt", syncSaltB64);
        envelope.put("iv", b64UrlEncode(iv));
        envelope.put("ciphertext", b64UrlEncode(ct));
        return envelope.toString(2);
    }

    public static int importEncryptedBackup(Context ctx, String backupJson, String passphrase) throws Exception {
        if (ctx == null || backupJson == null || backupJson.trim().isEmpty()) {
            throw new IllegalArgumentException("Backup JSON is empty");
        }
        if (backupJson.length() > MAX_BACKUP_READ_BYTES) {
            throw new IllegalArgumentException("Backup JSON exceeds 4 MiB limit");
        }
        if (passphrase == null || passphrase.isEmpty()) {
            throw new IllegalArgumentException("Passphrase is required");
        }
        JSONObject envelope = new JSONObject(backupJson.trim());
        String fmt = envelope.optString("format", "");
        if (!isSupportedBackupFormat(fmt)) {
            throw new IllegalArgumentException("Unsupported backup format: " + fmt);
        }
        String kdf = envelope.optString("kdf", KDF_PBKDF2);
        String saltB64 = envelope.getString("salt");
        String syncSaltB64 = envelope.optString("syncSalt", "");
        byte[] salt = b64UrlDecode(saltB64);
        byte[] syncSalt = syncSaltB64.isEmpty() ? null : b64UrlDecode(syncSaltB64);
        byte[] iv = b64UrlDecode(envelope.getString("iv"));
        byte[] ct = b64UrlDecode(envelope.getString("ciphertext"));
        if (salt.length < 16 || iv.length != GCM_IV_LEN || ct.length < 16
                || (syncSalt != null && syncSalt.length < 16)) {
            throw new IllegalArgumentException("Malformed backup cryptographic parameters");
        }

        byte[] masterKey;
        byte[] aad = null;
        if (KDF_ARGON2ID.equals(kdf)) {
            int mKiB = envelope.getInt("mKiB");
            int t = envelope.getInt("t");
            int p = envelope.getInt("p");
            validateArgon2Params(mKiB, t, p);
            if (syncSaltB64.isEmpty()) {
                throw new IllegalArgumentException("Argon2id backup envelope missing syncSalt");
            }
            masterKey = deriveArgon2KeyBytes(passphrase, salt, mKiB, t, p);
            aad = buildArgon2BackupAad(fmt, mKiB, t, p, saltB64, syncSaltB64);
        } else if (KDF_PBKDF2.equals(kdf)) {
            int iterations = envelope.optInt("iterations", PBKDF2_ITERATIONS);
            if (iterations < MIN_PBKDF2_ITERATIONS || iterations > MAX_PBKDF2_ITERATIONS) {
                throw new IllegalArgumentException("Invalid PBKDF2 iteration count: " + iterations);
            }
            masterKey = deriveBackupKeyBytes(passphrase, salt, iterations);
            if (!syncSaltB64.isEmpty()) {
                aad = buildBackupAad(fmt, iterations, saltB64, syncSaltB64);
            }
        } else {
            throw new IllegalArgumentException("Unsupported backup KDF: " + kdf);
        }
        byte[] subKey = null;
        byte[] plain;
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            if (!syncSaltB64.isEmpty()) {
                subKey = derivePerSyncAesKey(masterKey, b64UrlDecode(syncSaltB64), fmt);
                cipher.init(
                        Cipher.DECRYPT_MODE,
                        new SecretKeySpec(subKey, "AES"),
                        new GCMParameterSpec(GCM_TAG_BITS, iv));
                cipher.updateAAD(aad);
            } else {
                cipher.init(
                        Cipher.DECRYPT_MODE,
                        new SecretKeySpec(masterKey, "AES"),
                        new GCMParameterSpec(GCM_TAG_BITS, iv));
            }
            plain = cipher.doFinal(ct);
        } finally {
            Arrays.fill(masterKey, (byte) 0);
            if (subKey != null) Arrays.fill(subKey, (byte) 0);
        }

        JSONObject payload;
        try {
            payload = new JSONObject(new String(plain, StandardCharsets.UTF_8));
        } finally {
            Arrays.fill(plain, (byte) 0);
        }
        JSONArray arr = payload.optJSONArray("credentials");
        if (arr == null) return 0;

        int imported = 0;
        Context appCtx = ctx.getApplicationContext();
        String vaultLvl = getVaultKeySecurityLevel(appCtx);
        String targetSec = ("strongbox".equals(vaultLvl)
                || ("software".equals(vaultLvl) && isStrongBoxSupported(appCtx)))
                ? "strongbox-vault"
                : ("tee".equals(vaultLvl) ? "tee-vault" : "software-wrapped");
        synchronized (LOCK) {
            List<PasskeyRecord> existing = readVaultLocked(appCtx);
            for (int i = 0; i < arr.length(); i++) {
                PasskeyRecord rawRec = PasskeyRecord.fromJson(arr.optJSONObject(i));
                if (rawRec == null) continue;
                if ((rawRec.keystoreAlias != null && !rawRec.keystoreAlias.isEmpty())
                        || rawRec.privateKeyPkcs8B64 == null || rawRec.privateKeyPkcs8B64.isEmpty()) {
                    continue;
                }
                PasskeyRecord rec = new PasskeyRecord(
                        rawRec.credentialIdB64,
                        rawRec.rpId != null ? rawRec.rpId.trim().toLowerCase(Locale.US) : "",
                        rawRec.rpName,
                        rawRec.userIdB64,
                        rawRec.userName,
                        rawRec.userDisplayName,
                        rawRec.privateKeyPkcs8B64,
                        rawRec.publicKeySpkiB64,
                        "",
                        targetSec,
                        AUTH_BINDING_NONE,
                        rawRec.signCount,
                        rawRec.createdAtMs,
                        rawRec.lastUsedAtMs);
                boolean replaced = false;
                for (int j = 0; j < existing.size(); j++) {
                    PasskeyRecord cur = existing.get(j);
                    if (rec.credentialIdB64.equals(cur.credentialIdB64)
                            || (rec.rpId.equalsIgnoreCase(cur.rpId) && rec.userIdB64.equals(cur.userIdB64))) {
                        deleteKeystoreEntryQuietly(cur.keystoreAlias);
                        existing.set(j, rec);
                        replaced = true;
                        break;
                    }
                }
                if (!replaced) {
                    existing.add(rec);
                }
                imported++;
            }
            writeVaultLocked(appCtx, existing);
        }
        syncAutoBackupAsync(appCtx);
        return imported;
    }

    // --- Knox-Vault-Encrypted Auto-Backup & SAF File Restore ---

    public static final class AutoBackupStatus {
        public final boolean configured;
        public final String uriString;
        public final String displayName;
        public final long lastSyncedAtMs;
        public final int lastSyncedCount;
        public final String lastError;

        AutoBackupStatus(
                boolean configured,
                String uriString,
                String displayName,
                long lastSyncedAtMs,
                int lastSyncedCount,
                String lastError) {
            this.configured = configured;
            this.uriString = uriString != null ? uriString : "";
            this.displayName = displayName != null ? displayName : "";
            this.lastSyncedAtMs = lastSyncedAtMs;
            this.lastSyncedCount = lastSyncedCount;
            this.lastError = lastError != null ? lastError : "";
        }
    }

    private static JSONObject readAutoBackupConfigLocked(Context ctx) {
        File file = autoBackupFile(ctx);
        if (!file.isFile() || file.length() < 1 + GCM_IV_LEN + 16) {
            return null;
        }
        byte[] plain = null;
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] all = new byte[(int) file.length()];
            int read = 0;
            while (read < all.length) {
                int r = fis.read(all, read, all.length - read);
                if (r < 0) break;
                read += r;
            }
            if (read < 1 + GCM_IV_LEN + 16) return null;
            byte ver = all[0];
            if (ver != VAULT_VERSION && ver != VAULT_VERSION_SB_V2) return null;
            byte[] iv = Arrays.copyOfRange(all, 1, 1 + GCM_IV_LEN);
            byte[] ct = Arrays.copyOfRange(all, 1 + GCM_IV_LEN, read);
            SecretKey key = (ver == VAULT_VERSION_SB_V2)
                    ? getOrCreateStrongBoxVaultKey(ctx)
                    : getOrCreateLegacyVaultKey(ctx);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_BITS, iv));
            plain = cipher.doFinal(ct);
            return new JSONObject(new String(plain, StandardCharsets.UTF_8));
        } catch (Throwable t) {
            Log.w(TAG, "Failed to read auto-backup config", t);
            return null;
        } finally {
            if (plain != null) Arrays.fill(plain, (byte) 0);
        }
    }

    private static void writeAutoBackupConfigLocked(Context ctx, JSONObject cfg) throws Exception {
        byte[] plain = cfg.toString().getBytes(StandardCharsets.UTF_8);
        byte versionToWrite;
        byte[] iv;
        byte[] ct;
        try {
            SecretKey key = getOrCreateStrongBoxVaultKey(ctx);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key);
            iv = cipher.getIV();
            ct = cipher.doFinal(plain);
            versionToWrite = VAULT_VERSION_SB_V2;
        } catch (Throwable sbErr) {
            SecretKey key = getOrCreateLegacyVaultKey(ctx);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key);
            iv = cipher.getIV();
            ct = cipher.doFinal(plain);
            versionToWrite = VAULT_VERSION;
        } finally {
            Arrays.fill(plain, (byte) 0);
        }

        File target = new File(ctx.getFilesDir(), AUTOBACKUP_FILE);
        File tmp = new File(ctx.getFilesDir(), AUTOBACKUP_FILE + ".tmp");
        try (FileOutputStream fos = new FileOutputStream(tmp)) {
            fos.write(versionToWrite);
            fos.write(iv);
            fos.write(ct);
            fos.getFD().sync();
        }
        if (!tmp.renameTo(target)) {
            try (FileOutputStream fos = new FileOutputStream(target)) {
                fos.write(versionToWrite);
                fos.write(iv);
                fos.write(ct);
                fos.getFD().sync();
            }
            tmp.delete();
        }
    }

    public static boolean isAutoBackupConfigured(Context ctx) {
        if (ctx == null) return false;
        File file = autoBackupFile(ctx.getApplicationContext());
        return file.isFile() && file.length() >= 1 + GCM_IV_LEN + 16;
    }

    public static AutoBackupStatus getAutoBackupStatus(Context ctx) {
        AutoBackupStatus cached = sCachedAutoBackupStatus;
        if (cached != null) return cached;
        if (ctx == null) return new AutoBackupStatus(false, "", "", 0L, 0, "");
        Context appCtx = ctx.getApplicationContext();
        if (!isAutoBackupConfigured(appCtx)) {
            AutoBackupStatus unconfigured = new AutoBackupStatus(false, "", "", 0L, 0, "");
            sCachedAutoBackupStatus = unconfigured;
            return unconfigured;
        }
        synchronized (LOCK) {
            cached = sCachedAutoBackupStatus;
            if (cached != null) return cached;
            JSONObject cfg = readAutoBackupConfigLocked(appCtx);
            if (cfg == null) {
                AutoBackupStatus unconfigured = new AutoBackupStatus(false, "", "", 0L, 0, "");
                sCachedAutoBackupStatus = unconfigured;
                return unconfigured;
            }
            AutoBackupStatus st = new AutoBackupStatus(
                    true,
                    cfg.optString("uri", ""),
                    cfg.optString("displayName", ""),
                    cfg.optLong("lastSyncedAtMs", 0L),
                    cfg.optInt("lastSyncedCount", 0),
                    cfg.optString("lastError", ""));
            sCachedAutoBackupStatus = st;
            return st;
        }
    }

    private static String resolveDisplayName(Context ctx, Uri uri) {
        if (uri == null) return "sbrowser-passkeys-backup.enc";
        try (Cursor c = ctx.getContentResolver().query(
                uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                String name = c.getString(0);
                if (name != null && !name.trim().isEmpty()) return name.trim();
            }
        } catch (Throwable ignored) {
        }
        String seg = uri.getLastPathSegment();
        if (seg != null && !seg.trim().isEmpty()) {
            int slash = seg.lastIndexOf('/');
            return slash >= 0 ? seg.substring(slash + 1) : seg;
        }
        return "sbrowser-passkeys-backup.enc";
    }

    public static AutoBackupStatus configureAutoBackup(
            Context ctx, Uri uri, String passphrase) throws Exception {
        if (ctx == null || uri == null) {
            throw new IllegalArgumentException("Backup file URI is required");
        }
        if (passphrase == null || passphrase.length() < 6) {
            throw new IllegalArgumentException("Passphrase must be at least 6 characters");
        }
        byte[] salt = new byte[16];
        RNG.nextBytes(salt);
        byte[] derivedKey = deriveArgon2KeyBytes(
                passphrase, salt, ARGON2_MEMORY_KIB, ARGON2_ITERATIONS, ARGON2_PARALLELISM);
        try {
            return configureAutoBackupWithArgon2Params(
                    ctx, uri, salt, ARGON2_MEMORY_KIB, ARGON2_ITERATIONS, ARGON2_PARALLELISM, derivedKey);
        } finally {
            Arrays.fill(derivedKey, (byte) 0);
        }
    }

    public static AutoBackupStatus configureAutoBackupWithArgon2Params(
            Context ctx,
            Uri uri,
            byte[] salt,
            int memoryKiB,
            int iterations,
            int parallelism,
            byte[] derivedKey) throws Exception {
        Context appCtx = ctx.getApplicationContext();
        String displayName = resolveDisplayName(appCtx, uri);
        synchronized (LOCK) {
            JSONObject cfg = new JSONObject();
            cfg.put("uri", uri.toString());
            cfg.put("displayName", displayName);
            cfg.put("kdf", KDF_ARGON2ID);
            cfg.put("mKiB", memoryKiB);
            cfg.put("t", iterations);
            cfg.put("p", parallelism);
            cfg.put("salt", b64UrlEncode(salt));
            cfg.put("derivedKey", b64UrlEncode(derivedKey));
            cfg.put("lastSyncedAtMs", 0L);
            cfg.put("lastSyncedCount", 0);
            cfg.put("lastError", "");
            writeAutoBackupConfigLocked(appCtx, cfg);
        }
        return syncAutoBackupNow(appCtx);
    }

    public static AutoBackupStatus configureAutoBackupWithExistingParams(
            Context ctx, Uri uri, byte[] salt, int iterations, byte[] derivedKey) throws Exception {
        Context appCtx = ctx.getApplicationContext();
        String displayName = resolveDisplayName(appCtx, uri);
        synchronized (LOCK) {
            JSONObject cfg = new JSONObject();
            cfg.put("uri", uri.toString());
            cfg.put("displayName", displayName);
            cfg.put("kdf", KDF_PBKDF2);
            cfg.put("salt", b64UrlEncode(salt));
            cfg.put("iterations", iterations);
            cfg.put("derivedKey", b64UrlEncode(derivedKey));
            cfg.put("lastSyncedAtMs", 0L);
            cfg.put("lastSyncedCount", 0);
            cfg.put("lastError", "");
            writeAutoBackupConfigLocked(appCtx, cfg);
        }
        return syncAutoBackupNow(appCtx);
    }

    public static AutoBackupStatus syncAutoBackupNow(Context ctx) {
        if (ctx == null) return new AutoBackupStatus(false, "", "", 0L, 0, "");
        Context appCtx = ctx.getApplicationContext();

        final String uriStr;
        final String displayName;
        final String kdf;
        final byte[] salt;
        final int iterations;
        final byte[] derivedKey;
        final int mKiB;
        final int t;
        final int p;
        final long prevSyncedAtMs;
        final int prevSyncedCount;
        final List<PasskeyRecord> records;

        synchronized (LOCK) {
            JSONObject cfg = readAutoBackupConfigLocked(appCtx);
            if (cfg == null) {
                return new AutoBackupStatus(false, "", "", 0L, 0, "");
            }
            uriStr = cfg.optString("uri", "");
            displayName = cfg.optString("displayName", "");
            kdf = cfg.optString("kdf", KDF_PBKDF2);
            salt = b64UrlDecode(cfg.optString("salt", ""));
            iterations = cfg.optInt("iterations", PBKDF2_ITERATIONS);
            derivedKey = b64UrlDecode(cfg.optString("derivedKey", ""));
            mKiB = cfg.optInt("mKiB", ARGON2_MEMORY_KIB);
            t = cfg.optInt("t", ARGON2_ITERATIONS);
            p = cfg.optInt("p", ARGON2_PARALLELISM);
            prevSyncedAtMs = cfg.optLong("lastSyncedAtMs", 0L);
            prevSyncedCount = cfg.optInt("lastSyncedCount", 0);
            if (uriStr.isEmpty() || salt.length < 16 || derivedKey.length != 32) {
                Arrays.fill(derivedKey, (byte) 0);
                return new AutoBackupStatus(false, "", "", 0L, 0, "Invalid auto-backup config");
            }
            records = readVaultLocked(appCtx);
        }

        try {
            JSONArray arr = new JSONArray();
            for (PasskeyRecord rec : records) {
                if (!rec.isHardwareBound()) {
                    arr.put(rec.toJson());
                }
            }
            JSONObject payload = new JSONObject();
            payload.put("exportedAtMs", System.currentTimeMillis());
            payload.put("count", arr.length());
            payload.put("credentials", arr);
            byte[] plain = payload.toString().getBytes(StandardCharsets.UTF_8);

            byte[] syncSalt = new byte[16];
            RNG.nextBytes(syncSalt);
            String saltB64 = b64UrlEncode(salt);
            String syncSaltB64 = b64UrlEncode(syncSalt);

            boolean useArgon2 = KDF_ARGON2ID.equals(kdf);
            byte[] subKey = null;
            byte[] iv = new byte[GCM_IV_LEN];
            RNG.nextBytes(iv);
            byte[] ct;
            try {
                subKey = derivePerSyncAesKey(derivedKey, syncSalt, BACKUP_FORMAT);
                SecretKeySpec aesKey = new SecretKeySpec(subKey, "AES");
                Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
                cipher.init(Cipher.ENCRYPT_MODE, aesKey, new GCMParameterSpec(GCM_TAG_BITS, iv));
                cipher.updateAAD(useArgon2
                        ? buildArgon2BackupAad(BACKUP_FORMAT, mKiB, t, p, saltB64, syncSaltB64)
                        : buildBackupAad(BACKUP_FORMAT, iterations, saltB64, syncSaltB64));
                ct = cipher.doFinal(plain);
            } finally {
                Arrays.fill(plain, (byte) 0);
                if (subKey != null) Arrays.fill(subKey, (byte) 0);
            }

            JSONObject envelope = new JSONObject();
            envelope.put("format", BACKUP_FORMAT);
            if (useArgon2) {
                envelope.put("kdf", KDF_ARGON2ID);
                envelope.put("mKiB", mKiB);
                envelope.put("t", t);
                envelope.put("p", p);
            } else {
                envelope.put("iterations", iterations);
            }
            envelope.put("salt", saltB64);
            envelope.put("syncSalt", syncSaltB64);
            envelope.put("iv", b64UrlEncode(iv));
            envelope.put("ciphertext", b64UrlEncode(ct));
            byte[] outBytes = envelope.toString(2).getBytes(StandardCharsets.UTF_8);

            Uri uri = Uri.parse(uriStr);
            try (OutputStream os = openTruncatingOutputStream(appCtx.getContentResolver(), uri)) {
                os.write(outBytes);
                os.flush();
            }

            long now = System.currentTimeMillis();
            synchronized (LOCK) {
                JSONObject cfg = readAutoBackupConfigLocked(appCtx);
                if (cfg != null) {
                    cfg.put("lastSyncedAtMs", now);
                    cfg.put("lastSyncedCount", arr.length());
                    cfg.put("lastError", "");
                    writeAutoBackupConfigLocked(appCtx, cfg);
                }
            }
            Log.i(TAG, "Auto-backup synced " + arr.length() + " passkey(s) to " + displayName);
            AutoBackupStatus okStatus =
                    new AutoBackupStatus(true, uriStr, displayName, now, arr.length(), "");
            sCachedAutoBackupStatus = okStatus;
            return okStatus;
        } catch (Throwable errObj) {
            String err = errObj.getMessage() != null ? errObj.getMessage() : errObj.getClass().getSimpleName();
            Log.w(TAG, "Auto-backup sync failed for " + displayName, errObj);
            synchronized (LOCK) {
                try {
                    JSONObject cfg = readAutoBackupConfigLocked(appCtx);
                    if (cfg != null) {
                        cfg.put("lastError", err);
                        writeAutoBackupConfigLocked(appCtx, cfg);
                    }
                } catch (Throwable ignored) {
                }
            }
            AutoBackupStatus errStatus = new AutoBackupStatus(
                    true,
                    uriStr,
                    displayName,
                    prevSyncedAtMs,
                    prevSyncedCount,
                    err);
            sCachedAutoBackupStatus = errStatus;
            return errStatus;
        } finally {
            Arrays.fill(derivedKey, (byte) 0);
        }
    }

    private static OutputStream openTruncatingOutputStream(ContentResolver cr, Uri uri) throws Exception {
        try {
            OutputStream os = cr.openOutputStream(uri, "wt");
            if (os != null) return os;
        } catch (Throwable ignored) {
        }
        try {
            OutputStream os = cr.openOutputStream(uri, "rwt");
            if (os != null) return os;
        } catch (Throwable ignored) {
        }
        OutputStream os = cr.openOutputStream(uri, "w");
        if (os == null) {
            throw new IllegalStateException("Cannot open backup file for writing");
        }
        return os;
    }

    public static void syncAutoBackupAsync(Context ctx) {
        if (ctx == null) return;
        final Context appCtx = ctx.getApplicationContext();
        if (!isAutoBackupConfigured(appCtx)) return;
        AUTO_BACKUP_EXECUTOR.execute(() -> syncAutoBackupNow(appCtx));
    }

    public static void disableAutoBackup(Context ctx) {
        if (ctx == null) return;
        File dir = ctx.getApplicationContext().getFilesDir();
        File file = new File(dir, AUTOBACKUP_FILE);
        File legacy = new File(dir, LEGACY_AUTOBACKUP_FILE);
        synchronized (LOCK) {
            if (file.exists()) {
                file.delete();
            }
            if (legacy.exists()) {
                legacy.delete();
            }
            sCachedAutoBackupStatus = new AutoBackupStatus(false, "", "", 0L, 0, "");
        }
    }

    public static int restoreFromBackupFile(
            Context ctx, Uri uri, String passphrase, boolean enableAutoBackup) throws Exception {
        if (ctx == null || uri == null) {
            throw new IllegalArgumentException("Backup file URI is required");
        }
        if (passphrase == null || passphrase.isEmpty()) {
            throw new IllegalArgumentException("Passphrase is required");
        }
        Context appCtx = ctx.getApplicationContext();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (InputStream is = appCtx.getContentResolver().openInputStream(uri)) {
            if (is == null) {
                throw new IllegalStateException("Cannot open backup file for reading");
            }
            byte[] buf = new byte[8192];
            int total = 0;
            int r;
            while ((r = is.read(buf)) >= 0) {
                total += r;
                if (total > MAX_BACKUP_READ_BYTES) {
                    throw new IllegalArgumentException("Backup file exceeds maximum size");
                }
                baos.write(buf, 0, r);
            }
        }
        String backupJson = new String(baos.toByteArray(), StandardCharsets.UTF_8);
        JSONObject envelope = new JSONObject(backupJson.trim());
        String fmt = envelope.optString("format", "");
        if (!isSupportedBackupFormat(fmt)) {
            throw new IllegalArgumentException("Unsupported backup format: " + fmt);
        }
        String kdf = envelope.optString("kdf", KDF_PBKDF2);
        String saltB64 = envelope.getString("salt");
        String syncSaltB64 = envelope.optString("syncSalt", "");
        byte[] salt = b64UrlDecode(saltB64);
        byte[] iv = b64UrlDecode(envelope.getString("iv"));
        byte[] ct = b64UrlDecode(envelope.getString("ciphertext"));

        byte[] derivedKey;
        byte[] aad = null;
        boolean needsUpgrade = false;
        int mKiB = 0;
        int t = 0;
        int p = 0;
        if (KDF_ARGON2ID.equals(kdf)) {
            mKiB = envelope.getInt("mKiB");
            t = envelope.getInt("t");
            p = envelope.getInt("p");
            validateArgon2Params(mKiB, t, p);
            if (syncSaltB64.isEmpty()) {
                throw new IllegalArgumentException("Argon2id backup envelope missing syncSalt");
            }
            derivedKey = deriveArgon2KeyBytes(passphrase, salt, mKiB, t, p);
            aad = buildArgon2BackupAad(fmt, mKiB, t, p, saltB64, syncSaltB64);
            needsUpgrade = (mKiB < ARGON2_MEMORY_KIB || t < ARGON2_ITERATIONS);
        } else if (KDF_PBKDF2.equals(kdf)) {
            int iterations = envelope.optInt("iterations", PBKDF2_ITERATIONS);
            if (iterations < MIN_PBKDF2_ITERATIONS || iterations > MAX_PBKDF2_ITERATIONS) {
                throw new IllegalArgumentException("Invalid PBKDF2 iteration count: " + iterations);
            }
            derivedKey = deriveBackupKeyBytes(passphrase, salt, iterations);
            if (!syncSaltB64.isEmpty()) {
                aad = buildBackupAad(fmt, iterations, saltB64, syncSaltB64);
            }
            needsUpgrade = true;
        } else {
            throw new IllegalArgumentException("Unsupported backup KDF: " + kdf);
        }
        byte[] subKey = null;
        byte[] plain = null;
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            if (!syncSaltB64.isEmpty()) {
                subKey = derivePerSyncAesKey(derivedKey, b64UrlDecode(syncSaltB64), fmt);
                cipher.init(
                        Cipher.DECRYPT_MODE,
                        new SecretKeySpec(subKey, "AES"),
                        new GCMParameterSpec(GCM_TAG_BITS, iv));
                cipher.updateAAD(aad);
            } else {
                cipher.init(
                        Cipher.DECRYPT_MODE,
                        new SecretKeySpec(derivedKey, "AES"),
                        new GCMParameterSpec(GCM_TAG_BITS, iv));
            }
            plain = cipher.doFinal(ct);

            JSONObject payload = new JSONObject(new String(plain, StandardCharsets.UTF_8));
            JSONArray arr = payload.optJSONArray("credentials");
            int imported = 0;
            if (arr != null) {
                String vaultLvl = getVaultKeySecurityLevel(appCtx);
                String targetSec = ("strongbox".equals(vaultLvl)
                        || ("software".equals(vaultLvl) && isStrongBoxSupported(appCtx)))
                        ? "strongbox-vault"
                        : ("tee".equals(vaultLvl) ? "tee-vault" : "software-wrapped");

                synchronized (LOCK) {
                    List<PasskeyRecord> existing = readVaultLocked(appCtx);
                    for (int i = 0; i < arr.length(); i++) {
                        PasskeyRecord rawRec = PasskeyRecord.fromJson(arr.optJSONObject(i));
                        if (rawRec == null) continue;
                        if ((rawRec.keystoreAlias != null && !rawRec.keystoreAlias.isEmpty())
                                || rawRec.privateKeyPkcs8B64 == null || rawRec.privateKeyPkcs8B64.isEmpty()) {
                            continue;
                        }
                        PasskeyRecord rec = new PasskeyRecord(
                                rawRec.credentialIdB64,
                                rawRec.rpId != null ? rawRec.rpId.trim().toLowerCase(Locale.US) : "",
                                rawRec.rpName,
                                rawRec.userIdB64,
                                rawRec.userName,
                                rawRec.userDisplayName,
                                rawRec.privateKeyPkcs8B64,
                                rawRec.publicKeySpkiB64,
                                "",
                                targetSec,
                                AUTH_BINDING_NONE,
                                rawRec.signCount,
                                rawRec.createdAtMs,
                                rawRec.lastUsedAtMs);
                        boolean replaced = false;
                        for (int j = 0; j < existing.size(); j++) {
                            PasskeyRecord cur = existing.get(j);
                            if (rec.credentialIdB64.equals(cur.credentialIdB64)
                                    || (rec.rpId.equalsIgnoreCase(cur.rpId)
                                            && rec.userIdB64.equals(cur.userIdB64))) {
                                deleteKeystoreEntryQuietly(cur.keystoreAlias);
                                existing.set(j, rec);
                                replaced = true;
                                break;
                            }
                        }
                        if (!replaced) {
                            existing.add(rec);
                        }
                        imported++;
                    }
                    writeVaultLocked(appCtx, existing);
                }
            }
            if (enableAutoBackup) {
                if (needsUpgrade) {
                    configureAutoBackup(appCtx, uri, passphrase);
                } else {
                    configureAutoBackupWithArgon2Params(appCtx, uri, salt, mKiB, t, p, derivedKey);
                }
            }
            return imported;
        } finally {
            Arrays.fill(derivedKey, (byte) 0);
            if (subKey != null) Arrays.fill(subKey, (byte) 0);
            if (plain != null) Arrays.fill(plain, (byte) 0);
        }
    }

    private static void validateArgon2Params(int mKiB, int t, int p) {
        if (mKiB < MIN_ARGON2_MEMORY_KIB || mKiB > MAX_ARGON2_MEMORY_KIB) {
            throw new IllegalArgumentException("Invalid Argon2id memoryKiB: " + mKiB);
        }
        if (t < MIN_ARGON2_ITERATIONS || t > MAX_ARGON2_ITERATIONS) {
            throw new IllegalArgumentException("Invalid Argon2id iterations: " + t);
        }
        if (p < MIN_ARGON2_PARALLELISM || p > MAX_ARGON2_PARALLELISM) {
            throw new IllegalArgumentException("Invalid Argon2id parallelism: " + p);
        }
        if ((long) mKiB * (long) t > 262_144L) {
            throw new IllegalArgumentException("Argon2id cost exceeds limit");
        }
    }

    private static byte[] deriveArgon2KeyBytes(
            String passphrase, byte[] salt, int memoryKiB, int iterations, int parallelism) {
        byte[] pwBytes = passphrase.getBytes(StandardCharsets.UTF_8);
        try {
            return Argon2id.deriveKey(pwBytes, salt, memoryKiB, iterations, parallelism, 32);
        } finally {
            Arrays.fill(pwBytes, (byte) 0);
        }
    }

    private static byte[] derivePerSyncAesKey(byte[] masterKey, byte[] syncSalt, String format)
            throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(masterKey, "HmacSHA256"));
        mac.update(syncSalt);
        mac.update(LEGACY_BACKUP_FORMAT.equals(format) ? LEGACY_SUBKEY_DOMAIN : SUBKEY_DOMAIN);
        return mac.doFinal();
    }

    private static byte[] buildArgon2BackupAad(
            String fmt, int mKiB, int t, int p, String saltB64, String syncSaltB64) {
        return (fmt + ":argon2id:" + mKiB + ":" + t + ":" + p + ":" + saltB64 + ":" + syncSaltB64)
                .getBytes(StandardCharsets.UTF_8);
    }

    private static byte[] buildBackupAad(
            String fmt, int iterations, String saltB64, String syncSaltB64) {
        return (fmt + ":" + iterations + ":" + saltB64 + ":" + syncSaltB64)
                .getBytes(StandardCharsets.UTF_8);
    }

    private static SecretKey deriveBackupKey(String passphrase, byte[] salt) throws Exception {
        return deriveBackupKey(passphrase, salt, PBKDF2_ITERATIONS);
    }

    private static byte[] deriveBackupKeyBytes(String passphrase, byte[] salt, int iterations) throws Exception {
        SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        PBEKeySpec spec = new PBEKeySpec(passphrase.toCharArray(), salt, iterations, 256);
        try {
            return skf.generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }

    private static SecretKey deriveBackupKey(String passphrase, byte[] salt, int iterations) throws Exception {
        return new SecretKeySpec(deriveBackupKeyBytes(passphrase, salt, iterations), "AES");
    }

    // --- Runtime Signing Certificate & Privileged App Allowlist JSON ---

    @SuppressWarnings("deprecation")
    public static String getRuntimeSigningCertSha256(Context ctx) {
        String cached = sCachedSigningCertSha256;
        if (cached != null) return cached;
        if (ctx == null) return "";
        try {
            PackageManager pm = ctx.getPackageManager();
            String pkg = ctx.getPackageName();
            Signature sig = null;
            if (Build.VERSION.SDK_INT >= 28) {
                PackageInfo pi = pm.getPackageInfo(pkg, PackageManager.GET_SIGNING_CERTIFICATES);
                SigningInfo si = pi.signingInfo;
                if (si != null) {
                    Signature[] signers = si.hasMultipleSigners()
                            ? si.getApkContentsSigners()
                            : si.getSigningCertificateHistory();
                    if (signers != null && signers.length > 0) {
                        sig = signers[0];
                    }
                }
            }
            if (sig == null) {
                PackageInfo pi = pm.getPackageInfo(pkg, PackageManager.GET_SIGNATURES);
                if (pi.signatures != null && pi.signatures.length > 0) {
                    sig = pi.signatures[0];
                }
            }
            if (sig == null) return "";
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(sig.toByteArray());
            StringBuilder sb = new StringBuilder(digest.length * 3);
            for (int i = 0; i < digest.length; i++) {
                if (i > 0) sb.append(':');
                sb.append(String.format(java.util.Locale.US, "%02X", digest[i] & 0xFF));
            }
            String out = sb.toString();
            sCachedSigningCertSha256 = out;
            return out;
        } catch (Throwable t) {
            Log.w(TAG, "getRuntimeSigningCertSha256 failed", t);
            return "";
        }
    }

    public static String buildPrivilegedAppJson(Context ctx) {
        String pkg = ctx != null ? ctx.getPackageName() : "";
        String sha = getRuntimeSigningCertSha256(ctx);
        try {
            JSONObject sigObj = new JSONObject();
            sigObj.put("build", "release");
            sigObj.put("cert_fingerprint_sha256", sha);

            JSONArray sigs = new JSONArray();
            sigs.put(sigObj);

            JSONObject info = new JSONObject();
            info.put("package_name", pkg);
            info.put("signatures", sigs);

            JSONObject app = new JSONObject();
            app.put("type", "android");
            app.put("info", info);

            JSONArray apps = new JSONArray();
            apps.put(app);

            JSONObject root = new JSONObject();
            root.put("apps", apps);
            return root.toString(2);
        } catch (Throwable t) {
            return "";
        }
    }
}
