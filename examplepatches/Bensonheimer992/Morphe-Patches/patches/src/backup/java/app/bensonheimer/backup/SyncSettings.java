package app.bensonheimer.backup;

import android.content.Context;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.AtomicFile;
import android.util.Base64;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.util.Objects;
import java.util.Properties;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/** A device owns its role and key. Neither is restored on another phone. */
final class SyncSettings {
    static final String SENDER = "Sender", RECEIVER = "Receiver", OFF = "Off";
    private static final String STORE = "AndroidKeyStore", KEY = "planner-webdav-v1";
    private final AtomicFile file;
    private final Properties values = new Properties();

    SyncSettings(Context context) {
        file = new AtomicFile(new File(context.getNoBackupFilesDir(), "planner-webdav"));
    }

    void load() throws IOException {
        try (FileInputStream in = file.openRead()) {
            values.load(in);
            path(); // Validate the stored file is under the configured root.
            if ((!SENDER.equals(role()) && !RECEIVER.equals(role())) || user().isEmpty()
                    || (minutes() != 0 && minutes() < 15) || lastSync() < 0 || revision() < -1) {
                throw new IOException("Invalid sync settings.");
            }
        } catch (FileNotFoundException absent) {
            // Off until the user explicitly chooses a role.
        }
    }

    String role() { return values.getProperty("role", OFF); }
    String url() { return values.getProperty("url", ""); }
    WebDavPath path() { return WebDavPath.saved(values.getProperty("root"), url()); }
    String user() { return values.getProperty("user", ""); }
    boolean edits() { return Boolean.parseBoolean(values.getProperty("edits", "true")); }
    int minutes() { return Integer.parseInt(values.getProperty("minutes", "15")); }
    String tag() { return values.getProperty("tag"); }
    long revision() { return Long.parseLong(values.getProperty("revision", "-1")); }
    long lastSync() { return Long.parseLong(values.getProperty("last", "0")); }

    boolean canReuse(String root, String user) {
        return !OFF.equals(role()) && user.equals(user()) && root.equals(path().root);
    }

    boolean sameFile(WebDavPath path, String user) {
        return canReuse(path.root, user) && path.url.equals(url());
    }

    boolean timingOnly(String role, WebDavPath path, String user, String password, int minutes, boolean edits) {
        return !OFF.equals(role) && sameFile(path, user) && role.equals(role()) && password.isEmpty()
                && (minutes != minutes() || edits != edits());
    }

    void configure(String role, WebDavPath path, String user, String password, int minutes, boolean edits,
                   String confirmedTag) throws GeneralSecurityException, IOException {
        boolean same = sameFile(path, user);
        // Authenticate the previous location before rebinding a saved password.
        if (password.isEmpty() && (!same || !values.containsKey("root"))) {
            if (!canReuse(path.root, user)) throw new IOException("Enter an app password.");
            password = password();
        }
        if (!same || !role.equals(role()) || (SENDER.equals(role) && !Objects.equals(tag(), confirmedTag))) {
            values.remove("last");
            values.remove("revision");
            values.remove("tag");
            if (SENDER.equals(role) && confirmedTag != null) values.setProperty("tag", confirmedTag);
        }
        values.setProperty("role", role);
        values.setProperty("url", path.url);
        values.setProperty("root", path.root);
        values.setProperty("user", user);
        values.setProperty("minutes", Integer.toString(minutes));
        values.setProperty("edits", Boolean.toString(edits));
        if (!password.isEmpty()) {
            Cipher cipher = cipher(Cipher.ENCRYPT_MODE);
            values.setProperty("iv", encode(cipher.getIV()));
            values.setProperty("password", encode(cipher.doFinal(password.getBytes(StandardCharsets.UTF_8))));
        }
        save(values);
    }

    void success(String tag, long revision) throws IOException {
        Properties updated = new Properties();
        updated.putAll(values);
        updated.setProperty("tag", tag);
        updated.setProperty("revision", Long.toString(revision));
        updated.setProperty("last", Long.toString(System.currentTimeMillis()));
        save(updated);
        values.putAll(updated);
    }

    private void save(Properties settings) throws IOException {
        FileOutputStream out = file.startWrite();
        try {
            settings.store(out, null);
            file.finishWrite(out);
        } catch (IOException | RuntimeException e) {
            file.failWrite(out);
            throw e;
        }
    }

    void forget() throws GeneralSecurityException, IOException {
        file.delete();
        if (file.getBaseFile().exists()) throw new IOException("Unable to turn off WebDAV.");
        values.clear();
        keystore().deleteEntry(KEY);
    }

    String password() throws GeneralSecurityException, IOException {
        return new String(cipher(Cipher.DECRYPT_MODE).doFinal(decode("password")), StandardCharsets.UTF_8);
    }

    private static KeyStore keystore() throws GeneralSecurityException, IOException {
        KeyStore store = KeyStore.getInstance(STORE);
        store.load(null);
        return store;
    }

    private Cipher cipher(int mode) throws GeneralSecurityException, IOException {
        SecretKey key = (SecretKey) keystore().getKey(KEY, null);
        if (key == null) {
            if (mode != Cipher.ENCRYPT_MODE) throw new GeneralSecurityException("Missing key");
            KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, STORE);
            generator.init(new KeyGenParameterSpec.Builder(KEY,
                    KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256).build());
            key = generator.generateKey();
        }
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        if (mode == Cipher.ENCRYPT_MODE) cipher.init(mode, key);
        else cipher.init(mode, key, new GCMParameterSpec(128, decode("iv")));
        // v1.5 bound the password to the file and user. Also authenticate the
        // browsing root so a changed setting cannot expand the credential scope.
        String aad = url() + "\n" + user();
        if (values.containsKey("root")) aad += "\n" + values.getProperty("root");
        cipher.updateAAD(aad.getBytes(StandardCharsets.UTF_8));
        return cipher;
    }

    static String encode(byte[] bytes) { return Base64.encodeToString(bytes, Base64.NO_WRAP); }
    private byte[] decode(String field) { return Base64.decode(values.getProperty(field), Base64.NO_WRAP); }
}
