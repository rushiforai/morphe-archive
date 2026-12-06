package app.voidhack.extension.applemusic.discord;

import android.content.Context;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.AtomicFile;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.util.Arrays;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/** The browser transaction and the account grant are separate atomic, non-backed-up records. */
final class DiscordSecrets {
    private static final String ALIAS = "voidhack_discord_oauth_v1";
    private final AtomicFile file;

    DiscordSecrets(Context context, String name) {
        file = new AtomicFile(new File(context.getNoBackupFilesDir(), "voidhack_discord_" + name));
    }

    JSONObject read() throws IOException {
        byte[] bytes;
        try { bytes = file.readFully(); }
        catch (FileNotFoundException missing) { return new JSONObject(); }
        if (bytes.length < 28) throw new IOException("Invalid OAuth record");
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key(), new GCMParameterSpec(128, Arrays.copyOf(bytes, 12)));
            return new JSONObject(new String(cipher.doFinal(bytes, 12, bytes.length - 12), StandardCharsets.UTF_8));
        } catch (GeneralSecurityException | JSONException error) {
            throw new IOException("Unreadable OAuth record", error);
        }
    }

    void write(JSONObject data) throws IOException {
        if (data.length() == 0) { file.delete(); return; }
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key());
            byte[] encrypted = cipher.doFinal(data.toString().getBytes(StandardCharsets.UTF_8));
            FileOutputStream out = file.startWrite();
            try {
                out.write(cipher.getIV());
                out.write(encrypted);
                file.finishWrite(out);
            } catch (IOException error) {
                file.failWrite(out);
                throw error;
            }
        } catch (GeneralSecurityException error) {
            throw new IOException("Could not protect OAuth record", error);
        }
    }

    private static synchronized SecretKey key() throws GeneralSecurityException, IOException {
        KeyStore store = KeyStore.getInstance("AndroidKeyStore");
        store.load(null);
        SecretKey existing = (SecretKey) store.getKey(ALIAS, null);
        if (existing != null) return existing;
        KeyGenerator generator = KeyGenerator.getInstance("AES", "AndroidKeyStore");
        generator.init(new KeyGenParameterSpec.Builder(ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());
        return generator.generateKey();
    }
}
