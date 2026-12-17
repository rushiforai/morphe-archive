/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.vault;

import android.content.Context;
import android.util.Base64;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import app.zaxor.extension.zalo.vault.crypto.Argon2id;

/**
 * Vault key setup and object naming.
 *
 * <p>The bucket holds one plaintext object, {@code chat-file-keeper/salt} ({@code zvault/salt} in
 * vaults created by earlier builds, copied over by {@link #migrateSalt}): a small JSON with the Argon2id
 * parameters, the 16-byte salt and a 16-byte key-check value (HMAC of a constant under the derived
 * key). The first device creates it; later devices fetch it and verify the passphrase against the
 * check before storing the key. Media objects are named
 * {@code hex(sha256(salt || ownerId || 0x00 || globalMsgId || 0x00 || int32be(idx)))}.
 */
final class VaultKeys {
    private VaultKeys() { }

    static final String SALT_OBJECT = "chat-file-keeper/salt";
    /** Salt object name used before the feature was renamed; read as a fallback and copied over. */
    static final String LEGACY_SALT_OBJECT = "zvault/salt";
    // OWASP's Argon2id floor (19 MiB, t=2, p=1): stays far from Zalo's heap limit on low-end phones.
    private static final int MEMORY_KIB = 19456;
    private static final int ITERATIONS = 2;
    private static final int LANES = 1;
    private static final byte[] CHECK_LABEL = "zvault-key-check-v1".getBytes(StandardCharsets.UTF_8);

    /** Thrown when the bucket's key check does not match the entered passphrase. */
    static final class WrongPassphraseException extends GeneralSecurityException {
        WrongPassphraseException() {
            super("wrong passphrase");
        }
    }

    /**
     * Fetches or creates the salt object, derives the key from {@code passphrase} and stores it.
     * Returns true when a new vault was created. Blocking; call off the main thread.
     */
    static boolean setUp(Context context, char[] passphrase) throws IOException, GeneralSecurityException {
        S3Client client = VaultServices.client(context);
        if (client == null) throw new IOException("server settings incomplete");
        byte[] password = new String(passphrase).getBytes(StandardCharsets.UTF_8);
        try {
            byte[] existing = client.getBytes(SALT_OBJECT);
            boolean legacy = false;
            if (existing == null) {
                existing = client.getBytes(LEGACY_SALT_OBJECT);
                legacy = existing != null;
            }
            if (existing != null) {
                JSONObject json = new JSONObject(new String(existing, StandardCharsets.UTF_8));
                if (json.optInt("v") != 1 || !"argon2id".equals(json.optString("kdf"))) {
                    throw new GeneralSecurityException("unsupported vault format");
                }
                byte[] salt = Base64.decode(json.getString("salt"), Base64.NO_WRAP);
                byte[] check = Base64.decode(json.getString("check"), Base64.NO_WRAP);
                validateHeader(salt, check);
                byte[] key;
                try {
                    key = Argon2id.hash(password, salt, json.getInt("t"), json.getInt("m"), json.getInt("p"), 32);
                } catch (IllegalArgumentException badCost) {
                    throw new GeneralSecurityException("unsupported vault work factors", badCost);
                }
                if (!MessageDigest.isEqual(check, keyCheck(key))) throw new WrongPassphraseException();
                if (legacy) client.putBytes(SALT_OBJECT, existing);
                VaultConfig.storeVaultKey(context, key, salt);
                VaultConfig.prefs(context).edit().putBoolean(VaultConfig.SALT_MIGRATED, true).apply();
                return false;
            }
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);
            byte[] key = Argon2id.hash(password, salt, ITERATIONS, MEMORY_KIB, LANES, 32);
            JSONObject json = new JSONObject();
            json.put("v", 1);
            json.put("kdf", "argon2id");
            json.put("m", MEMORY_KIB);
            json.put("t", ITERATIONS);
            json.put("p", LANES);
            json.put("salt", Base64.encodeToString(salt, Base64.NO_WRAP));
            json.put("check", Base64.encodeToString(keyCheck(key), Base64.NO_WRAP));
            client.putBytes(SALT_OBJECT, json.toString().getBytes(StandardCharsets.UTF_8));
            VaultConfig.storeVaultKey(context, key, salt);
            VaultConfig.prefs(context).edit().putBoolean(VaultConfig.SALT_MIGRATED, true).apply();
            return true;
        } catch (JSONException invalid) {
            throw new GeneralSecurityException("unreadable vault salt object", invalid);
        } finally {
            java.util.Arrays.fill(password, (byte) 0);
        }
    }

    /**
     * Once per install: a vault set up by an earlier build only has the legacy salt object; copy it
     * to the current name so new devices and docs only need {@link #SALT_OBJECT}. The legacy object
     * is left in place (the app key cannot be trusted to delete). Worker thread, blocking.
     */
    static void migrateSalt(Context context) throws IOException {
        if (VaultConfig.prefs(context).getBoolean(VaultConfig.SALT_MIGRATED, false)) return;
        S3Client client = VaultServices.client(context);
        if (client == null) return;
        if (!client.exists(SALT_OBJECT)) {
            byte[] legacy = client.getBytes(LEGACY_SALT_OBJECT);
            if (legacy == null) return;
            client.putBytes(SALT_OBJECT, legacy);
        }
        VaultConfig.prefs(context).edit().putBoolean(VaultConfig.SALT_MIGRATED, true).apply();
    }

    static void validateHeader(byte[] salt, byte[] check) throws GeneralSecurityException {
        if (salt.length != 16 || check.length != 16) throw new GeneralSecurityException("invalid vault header");
    }

    static byte[] keyCheck(byte[] key) throws GeneralSecurityException {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key, "HmacSHA256"));
        byte[] full = mac.doFinal(CHECK_LABEL);
        byte[] check = new byte[16];
        System.arraycopy(full, 0, check, 0, 16);
        return check;
    }

    static String objectKey(byte[] salt, String ownerId, String globalMsgId, int idx) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(salt);
            digest.update(ownerId.getBytes(StandardCharsets.UTF_8));
            digest.update((byte) 0);
            digest.update(globalMsgId.getBytes(StandardCharsets.UTF_8));
            digest.update((byte) 0);
            digest.update(new byte[] { (byte) (idx >>> 24), (byte) (idx >>> 16), (byte) (idx >>> 8), (byte) idx });
            return S3Client.hex(digest.digest());
        } catch (GeneralSecurityException impossible) {
            throw new IllegalStateException(impossible);
        }
    }
}
