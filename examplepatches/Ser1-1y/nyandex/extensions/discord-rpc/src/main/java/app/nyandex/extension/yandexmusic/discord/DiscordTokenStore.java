/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 *
 * Discord status. The OAuth2 login, the Discord app connection and the presence rules are adapted
 * from Morphe (https://github.com/MorpheApp/morphe-patches, GPL-3.0); see NOTICE.
 */

package app.nyandex.extension.yandexmusic.discord;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import android.util.Log;

import java.nio.charset.StandardCharsets;
import java.security.KeyStore;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * The OAuth tokens of the Discord login, in the app's private preferences. The access and refresh
 * tokens are encrypted with an AES key that lives in the Android Keystore and never leaves it, so
 * a backup of the preferences is useless without it. Tokens are never logged.
 */
final class DiscordTokenStore {
    private static final String TAG = "NyandexDiscord";
    static final String PREFERENCES = "nyandex-discord";
    private static final String TOKENS_KEY = "oauth";
    private static final String EXPIRY_KEY = "expiry";
    private static final String USERNAME_KEY = "username";
    private static final String EXPIRED_KEY = "expired";
    /** The user-token login of earlier test builds; removed on sight. */
    private static final String OLD_TOKEN_KEY = "token";
    private static final String KEY_ALIAS = "nyandex-discord-token";
    private static final String KEYSTORE = "AndroidKeyStore";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";

    private DiscordTokenStore() {
    }

    private static SharedPreferences preferences(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
        if (preferences.contains(OLD_TOKEN_KEY)) {
            preferences.edit().remove(OLD_TOKEN_KEY).remove(USERNAME_KEY).commit();
        }
        return preferences;
    }

    static boolean hasTokens(Context context) {
        return preferences(context).contains(TOKENS_KEY);
    }

    /** The keystore cannot be used right now (busy after boot and the like); try again later. */
    static final class TemporarilyUnreadable extends Exception {
        TemporarilyUnreadable(Throwable cause) {
            super(cause.getClass().getSimpleName());
        }
    }

    /** The key of the stored login does not exist. */
    private static final class NoKey extends Exception {
    }

    /**
     * The tokens, or null if none are stored or they can never be decrypted again (the key is
     * gone or does not match).
     *
     * @throws TemporarilyUnreadable if the keystore failed in a way that may pass
     */
    static DiscordCore.Tokens load(Context context) throws TemporarilyUnreadable {
        SharedPreferences preferences = preferences(context);
        String stored = preferences.getString(TOKENS_KEY, null);
        if (stored == null) return null;
        try {
            byte[] data = Base64.decode(stored, Base64.NO_WRAP);
            int ivLength = data[0];
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, key(false), new GCMParameterSpec(128, data, 1, ivLength));
            String plain = new String(cipher.doFinal(data, 1 + ivLength, data.length - 1 - ivLength),
                    StandardCharsets.UTF_8);
            int split = plain.indexOf('\n');
            if (split <= 0) return null;
            return new DiscordCore.Tokens(plain.substring(0, split), plain.substring(split + 1),
                    preferences.getLong(EXPIRY_KEY, 0));
        } catch (Throwable throwable) {
            if (!isPermanent(throwable)) {
                Log.w(TAG, "Keystore not usable now: " + throwable.getClass().getSimpleName());
                throw new TemporarilyUnreadable(throwable);
            }
            // The key is gone or does not match (data restored on another device, keystore
            // reset, broken data): log in again.
            Log.w(TAG, "Stored Discord login cannot be read: " + throwable.getClass().getSimpleName());
            return null;
        }
    }

    private static boolean isPermanent(Throwable throwable) {
        return throwable instanceof NoKey
                || throwable instanceof javax.crypto.AEADBadTagException
                || throwable instanceof java.security.UnrecoverableKeyException
                || throwable instanceof android.security.keystore.KeyPermanentlyInvalidatedException
                || throwable instanceof IllegalArgumentException
                || throwable instanceof IndexOutOfBoundsException;
    }

    /** Encrypt and store; false if the keystore is not usable (then nothing is stored). */
    static boolean save(Context context, DiscordCore.Tokens tokens) {
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, key(true));
            byte[] iv = cipher.getIV();
            byte[] sealed = cipher.doFinal((tokens.accessToken + "\n" + tokens.refreshToken)
                    .getBytes(StandardCharsets.UTF_8));
            byte[] data = new byte[1 + iv.length + sealed.length];
            data[0] = (byte) iv.length;
            System.arraycopy(iv, 0, data, 1, iv.length);
            System.arraycopy(sealed, 0, data, 1 + iv.length, sealed.length);
            return preferences(context).edit()
                    .putString(TOKENS_KEY, Base64.encodeToString(data, Base64.NO_WRAP))
                    .putLong(EXPIRY_KEY, tokens.expiresAtMs)
                    .remove(EXPIRED_KEY)
                    .commit();
        } catch (Throwable throwable) {
            Log.w(TAG, "Cannot encrypt the Discord login: " + throwable.getClass().getSimpleName());
            return false;
        }
    }

    /** Make the next use refresh the access token. */
    static void expireAccessToken(Context context) {
        preferences(context).edit().putLong(EXPIRY_KEY, 0).commit();
    }

    static String username(Context context) {
        return preferences(context).getString(USERNAME_KEY, null);
    }

    static void setUsername(Context context, String username) {
        if (username != null) preferences(context).edit().putString(USERNAME_KEY, username).apply();
    }

    /** Whether the authorization was removed on Discord's side, so the user has to log in again. */
    static boolean expired(Context context) {
        return preferences(context).getBoolean(EXPIRED_KEY, false);
    }

    /** Forget the login; {@code expired} records that Discord no longer accepts it. */
    static void clear(Context context, boolean expired) {
        SharedPreferences.Editor editor = preferences(context).edit()
                .remove(TOKENS_KEY).remove(EXPIRY_KEY).remove(USERNAME_KEY);
        if (expired) {
            editor.putBoolean(EXPIRED_KEY, true);
        } else {
            editor.remove(EXPIRED_KEY);
        }
        editor.commit();
        try {
            KeyStore keyStore = KeyStore.getInstance(KEYSTORE);
            keyStore.load(null);
            keyStore.deleteEntry(KEY_ALIAS);
        } catch (Throwable ignored) {
        }
    }

    private static SecretKey key(boolean create) throws Exception {
        KeyStore keyStore = KeyStore.getInstance(KEYSTORE);
        keyStore.load(null);
        KeyStore.Entry entry = keyStore.getEntry(KEY_ALIAS, null);
        if (entry instanceof KeyStore.SecretKeyEntry) return ((KeyStore.SecretKeyEntry) entry).getSecretKey();
        if (!create) throw new NoKey();
        KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE);
        generator.init(new KeyGenParameterSpec.Builder(KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build());
        return generator.generateKey();
    }
}
