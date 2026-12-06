/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.security;

import android.content.Context;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.AtomicFile;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

import app.morphe.extension.shared.Utils;

public final class EncryptedJsonStore {
    // Keep the original Keystore alias so existing encrypted web credentials remain readable.
    private static final String ALIAS = "mix_reddit_web_login_v1";
    private static final int IV_SIZE = 12;

    private EncryptedJsonStore() {}

    private static AtomicFile file(String name) {
        Context context = Utils.getContext();
        return new AtomicFile(new File(context.getNoBackupFilesDir(), name));
    }

    public static JSONObject read(String name, byte[] aad) throws Exception {
        byte[] bytes;
        try {
            bytes = file(name).readFully();
        } catch (FileNotFoundException missing) {
            return new JSONObject();
        }
        if (bytes.length <= IV_SIZE) throw new JSONException("invalid encrypted store");
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, key(), new GCMParameterSpec(128, bytes, 0, IV_SIZE));
        cipher.updateAAD(aad);
        return new JSONObject(new String(cipher.doFinal(bytes, IV_SIZE, bytes.length - IV_SIZE),
                StandardCharsets.UTF_8));
    }

    public static void write(String name, byte[] aad, JSONObject data) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, key());
        byte[] iv = cipher.getIV();
        if (iv.length != IV_SIZE) throw new IllegalStateException("Unexpected GCM IV length");
        cipher.updateAAD(aad);
        byte[] encrypted = cipher.doFinal(data.toString().getBytes(StandardCharsets.UTF_8));
        AtomicFile file = file(name);
        FileOutputStream out = file.startWrite();
        try {
            out.write(iv);
            out.write(encrypted);
            file.finishWrite(out);
        } catch (Exception error) {
            file.failWrite(out);
            throw error;
        }
    }

    private static synchronized SecretKey key() throws Exception {
        KeyStore store = KeyStore.getInstance("AndroidKeyStore");
        store.load(null);
        SecretKey existing = (SecretKey) store.getKey(ALIAS, null);
        if (existing != null) return existing;
        KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        generator.init(new KeyGenParameterSpec.Builder(ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setKeySize(256).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());
        return generator.generateKey();
    }
}
