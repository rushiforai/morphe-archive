package app.prism.integration.twitter.api;

import android.content.Context;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.security.GeneralSecurityException;
import java.security.Key;
import java.security.KeyStore;
import java.security.ProviderException;
import java.util.Arrays;
import java.util.Objects;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import org.json.JSONException;
import org.json.JSONObject;

/** Stores the local Prism pairing. Use this class on a background thread. */
public final class PrismConnectionStore {
    private static final String NAMESPACE = "app.prism.integration.twitter";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final String UNREADABLE_CONNECTION = "Prism's saved connection cannot be read. Reset it and pair again.";
    private static final byte FORMAT_VERSION = 1;
    private static final int IV_BYTES = 12;
    private static final int TAG_BITS = 128;
    private static final int HEADER_BYTES = 1 + IV_BYTES;
    private static final int MAX_RECORD_BYTES = 4096;
    private static final Object PROCESS_LOCK = new Object();

    private final Path directory;
    private final Path record;
    private final Path pending;
    private final Path lockPath;
    private final Keys keys;

    public PrismConnectionStore(Context context) throws IOException {
        this(storageDirectory(context), new AndroidKeys());
    }

    PrismConnectionStore(Path directory, Keys keys) {
        this.directory = directory;
        this.keys = keys;
        record = directory.resolve("connection.enc");
        pending = directory.resolve("connection.pending");
        lockPath = directory.resolve("connection.lock");
    }

    /** Returns null when there is no local pairing. */
    public PrismConnection load() throws IOException {
        return withLock(() -> {
            byte[] encoded = readRecord();
            if (encoded == null) {
                return null;
            }
            SecretKey key = keys.get();
            if (key == null) {
                throw new IOException(UNREADABLE_CONNECTION);
            }
            byte[] plaintext = null;
            try {
                Cipher cipher = Cipher.getInstance(TRANSFORMATION);
                cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, encoded, 1, IV_BYTES));
                cipher.updateAAD(new byte[]{FORMAT_VERSION});
                plaintext = cipher.doFinal(encoded, HEADER_BYTES, encoded.length - HEADER_BYTES);
                JSONObject stored = new JSONObject(new String(plaintext, StandardCharsets.UTF_8));
                return PrismConnection.verified(PrismHttp.origin(PrismHttp.requiredString(stored, "origin")),
                        PrismHttp.requiredString(stored, "connectionId"), PrismHttp.requiredString(stored, "token"))
                        .withName(stored.optString("name", PrismConnection.DEFAULT_NAME));
            } catch (GeneralSecurityException | JSONException | IllegalArgumentException error) {
                throw new IOException(UNREADABLE_CONNECTION);
            } finally {
                if (plaintext != null) {
                    Arrays.fill(plaintext, (byte) 0);
                }
            }
        });
    }

    /** Atomically replaces the local pairing after the encrypted record has been written. */
    public void save(PrismConnection connection) throws IOException {
        Objects.requireNonNull(connection);
        withLock(() -> {
            SecretKey key = keys.get();
            if (key == null) {
                key = keys.generate();
            }
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, key);
            byte[] iv = cipher.getIV();
            if (iv.length != IV_BYTES) {
                throw new IOException("Prism's credential key returned an unexpected IV size.");
            }
            cipher.updateAAD(new byte[]{FORMAT_VERSION});
            byte[] plaintext = encode(connection);
            byte[] ciphertext;
            try {
                ciphertext = cipher.doFinal(plaintext);
            } finally {
                Arrays.fill(plaintext, (byte) 0);
            }
            if (ciphertext.length + HEADER_BYTES > MAX_RECORD_BYTES) {
                throw new IOException("The Prism connection record exceeds its storage limit.");
            }
            try (FileOutputStream output = new FileOutputStream(pending.toFile())) {
                output.write(FORMAT_VERSION);
                output.write(iv);
                output.write(ciphertext);
                output.getFD().sync();
            }
            Files.move(pending, record, StandardCopyOption.ATOMIC_MOVE);
            return null;
        });
    }

    /** Disconnects locally by removing this store's key and encrypted record. */
    public void clear() throws IOException {
        withLock(() -> {
            keys.delete();
            Files.deleteIfExists(record);
            Files.deleteIfExists(pending);
            return null;
        });
    }

    static Path storageDirectory(Context context) throws IOException {
        Context application = context.getApplicationContext();
        Context storageContext = application == null ? context : application;
        if (storageContext.isDeviceProtectedStorage()) {
            throw new IOException("Prism requires credential-protected app storage.");
        }
        File noBackup = storageContext.getNoBackupFilesDir();
        if (noBackup == null) {
            throw new IOException("Prism's private storage is unavailable.");
        }
        return noBackup.toPath().resolve(NAMESPACE);
    }

    private byte[] readRecord() throws IOException {
        try (FileChannel file = FileChannel.open(record, StandardOpenOption.READ)) {
            long size = file.size();
            if (size <= HEADER_BYTES + TAG_BITS / Byte.SIZE || size > MAX_RECORD_BYTES) {
                throw new IOException(UNREADABLE_CONNECTION);
            }
            byte[] bytes = new byte[(int) size];
            new DataInputStream(Channels.newInputStream(file)).readFully(bytes);
            if (bytes[0] != FORMAT_VERSION) {
                throw new IOException(UNREADABLE_CONNECTION);
            }
            return bytes;
        } catch (NoSuchFileException absent) {
            return null;
        }
    }

    private static byte[] encode(PrismConnection connection) throws IOException {
        try {
            return new JSONObject().put("origin", connection.origin().toString())
                    .put("connectionId", connection.connectionId().toString()).put("token", connection.token())
                    .put("name", connection.name())
                    .toString().getBytes(StandardCharsets.UTF_8);
        } catch (JSONException error) {
            throw new IOException("The Prism connection could not be encoded.");
        }
    }

    private <T> T withLock(StoreOperation<T> operation) throws IOException {
        // File locks coordinate NewX processes. The monitor prevents overlapping JVM locks.
        synchronized (PROCESS_LOCK) {
            Files.createDirectories(directory);
            try (FileChannel lockFile = FileChannel.open(lockPath, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                    FileLock ignored = lockFile.lock()) {
                return operation.run();
            } catch (GeneralSecurityException | ProviderException error) {
                throw new IOException("Prism's credential key is unavailable.", error);
            }
        }
    }

    private interface StoreOperation<T> {
        T run() throws IOException, GeneralSecurityException;
    }

    interface Keys {
        SecretKey get() throws IOException, GeneralSecurityException;

        SecretKey generate() throws GeneralSecurityException;

        void delete() throws IOException, GeneralSecurityException;
    }

    private static final class AndroidKeys implements Keys {
        private static final String PROVIDER = "AndroidKeyStore";
        private static final String ALIAS = NAMESPACE + ".connection.v1";

        @Override
        public SecretKey get() throws IOException, GeneralSecurityException {
            Key key = keyStore().getKey(ALIAS, null);
            if (key != null && !(key instanceof SecretKey)) {
                throw new GeneralSecurityException("Unexpected Prism credential key type.");
            }
            return (SecretKey) key;
        }

        @Override
        public SecretKey generate() throws GeneralSecurityException {
            KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, PROVIDER);
            generator.init(new KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                    .setKeySize(256).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setRandomizedEncryptionRequired(true)
                    .build());
            return generator.generateKey();
        }

        @Override
        public void delete() throws IOException, GeneralSecurityException {
            keyStore().deleteEntry(ALIAS);
        }

        private static KeyStore keyStore() throws IOException, GeneralSecurityException {
            KeyStore store = KeyStore.getInstance(PROVIDER);
            store.load(null);
            return store;
        }
    }
}
