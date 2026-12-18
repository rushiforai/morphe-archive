package app.aqua.extension.messenger.privacy;

import android.content.Context;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.KeyStore;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

import app.aqua.extension.messenger.shared.MessengerEnv;

/**
 * Persists the text of E2EE messages that were unsent while Keep unsent messages was enabled,
 * sealed with an Android Keystore AES-GCM key so it survives Messenger restarts.
 */
final class MessengerUnsentWords {
    private static final String TAG = "AquaMsgUnsentWords";
    private static final String FILE = "aqua_unsent_words.bin";
    private static final String KEY_ALIAS = "aqua_messenger_unsent_words";
    private static final int MAX_KEPT = 256;
    private static final int MAX_KEY_CHARS = 256;
    private static final int MAX_TEXT_CHARS = 2_000;
    private static final long MAX_FILE_BYTES = 1024L * 1024L;
    private static final int IV_BYTES = 12;
    private static final int TAG_BITS = 128;

    private static final Object LOCK = new Object();
    private static final AtomicBoolean reading = new AtomicBoolean();
    private static Map<String, String> kept;
    private static boolean saving;
    private static boolean loaded;
    private static boolean dirty;

    private static final Executor WORKER = work -> {
        Thread thread = new Thread(work, "aqua-unsent-words");
        thread.setPriority(Thread.MIN_PRIORITY);
        thread.setDaemon(true);
        thread.start();
    };

    private MessengerUnsentWords() { }

    static void warmUp() {
        if (reading.getAndSet(true)) return;
        start(MessengerUnsentWords::load);
    }

    private static void start(Runnable work) {
        try {
            WORKER.execute(work);
        } catch (Throwable failure) {
            Log.w(TAG, "Failed to schedule unsent words worker", failure);
        }
    }

    static String words(String key) {
        if (key == null || key.isEmpty()) return null;
        synchronized (LOCK) {
            return kept == null ? null : kept.get(clip(key, MAX_KEY_CHARS));
        }
    }

    static void keep(String key, String text) {
        if (key == null || key.isEmpty() || text == null || text.isEmpty()) return;
        String id = clip(key, MAX_KEY_CHARS);
        String words = clip(text, MAX_TEXT_CHARS);
        synchronized (LOCK) {
            if (kept == null) kept = new LinkedHashMap<>();
            if (words.equals(kept.get(id))) return;
            kept.put(id, words);
            trim(kept);
            if (!loaded) {
                dirty = true;
                return;
            }
            if (saving) return;
            saving = true;
        }
        start(MessengerUnsentWords::save);
    }

    private static void trim(Map<String, String> words) {
        while (words.size() > MAX_KEPT) {
            Iterator<String> oldest = words.keySet().iterator();
            oldest.next();
            oldest.remove();
        }
    }

    private static void load() {
        Context context = MessengerEnv.appContext();
        if (context == null) {
            reading.set(false);
            return;
        }
        File file = new File(context.getFilesDir(), FILE);
        Map<String, String> read = new LinkedHashMap<>();
        try {
            byte[] plain = open(file);
            if (plain != null) {
                for (String line : new String(plain, StandardCharsets.UTF_8).split("\n", -1)) {
                    if (line.isEmpty()) continue;
                    String[] parts = line.split("\t", -1);
                    if (parts.length < 2) continue;
                    String key = clip(unescape(parts[0]), MAX_KEY_CHARS);
                    String words = clip(unescape(parts[1]), MAX_TEXT_CHARS);
                    if (!key.isEmpty() && !words.isEmpty()) read.put(key, words);
                }
            }
        } catch (Damaged damaged) {
            if (file.exists() && !file.delete()) {
                Log.w(TAG, "Failed to delete unreadable unsent words file", damaged);
            }
            finish(read);
            return;
        } catch (Throwable failure) {
            Log.w(TAG, "Failed to read unsent words", failure);
            finish(read);
            return;
        }
        finish(read);
    }

    private static void finish(Map<String, String> read) {
        boolean write;
        synchronized (LOCK) {
            if (kept == null) {
                kept = read;
            } else {
                for (Map.Entry<String, String> entry : read.entrySet()) {
                    kept.putIfAbsent(entry.getKey(), entry.getValue());
                }
            }
            trim(kept);
            loaded = true;
            write = dirty && !saving;
            if (write) {
                dirty = false;
                saving = true;
            }
        }
        if (write) save();
    }

    private static void save() {
        Context context = MessengerEnv.appContext();
        Map<String, String> snapshot;
        synchronized (LOCK) {
            saving = false;
            if (kept == null || context == null) return;
            snapshot = new LinkedHashMap<>(kept);
        }
        StringBuilder plain = new StringBuilder();
        for (Map.Entry<String, String> entry : snapshot.entrySet()) {
            plain.append(escape(entry.getKey())).append('\t').append(escape(entry.getValue())).append('\n');
        }
        try {
            sealInto(context.getFilesDir(), plain.toString().getBytes(StandardCharsets.UTF_8));
        } catch (Throwable failure) {
            Log.w(TAG, "Failed to persist unsent words", failure);
        }
    }

    private static byte[] open(File file) throws Exception {
        if (!file.exists()) return null;
        if (file.length() > MAX_FILE_BYTES) throw new Damaged("too large: " + file.length(), null);
        byte[] blob = readAll(file);
        if (blob.length == 0) return new byte[0];
        if (blob.length < IV_BYTES + TAG_BITS / 8) throw new Damaged("too short: " + blob.length, null);
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            byte[] iv = new byte[IV_BYTES];
            System.arraycopy(blob, 0, iv, 0, IV_BYTES);
            cipher.init(Cipher.DECRYPT_MODE, key(), new GCMParameterSpec(TAG_BITS, iv));
            return cipher.doFinal(blob, IV_BYTES, blob.length - IV_BYTES);
        } catch (AEADBadTagException wrongKey) {
            throw new Damaged("bad tag", wrongKey);
        }
    }

    private static void sealInto(File dir, byte[] plain) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, key());
        byte[] iv = cipher.getIV();
        byte[] body = cipher.doFinal(plain);
        byte[] blob = new byte[iv.length + body.length];
        System.arraycopy(iv, 0, blob, 0, iv.length);
        System.arraycopy(body, 0, blob, iv.length, body.length);

        File temp = new File(dir, FILE + ".tmp");
        try (FileOutputStream out = new FileOutputStream(temp)) {
            out.write(blob);
            out.getFD().sync();
        }
        try {
            Files.move(temp.toPath(), new File(dir, FILE).toPath(), StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException failed) {
            temp.delete();
            throw failed;
        }
    }

    private static SecretKey key() throws Exception {
        KeyStore store = KeyStore.getInstance("AndroidKeyStore");
        store.load(null);
        KeyStore.Entry entry = store.getEntry(KEY_ALIAS, null);
        if (entry instanceof KeyStore.SecretKeyEntry) {
            return ((KeyStore.SecretKeyEntry) entry).getSecretKey();
        }
        KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        generator.init(new KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build());
        return generator.generateKey();
    }

    private static byte[] readAll(File file) throws IOException, Damaged {
        try (FileInputStream in = new FileInputStream(file)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
                if (out.size() > MAX_FILE_BYTES) throw new Damaged("grew while reading", null);
            }
            return out.toByteArray();
        }
    }

    private static String clip(String value, int max) {
        if (value.length() <= max) return value;
        int end = max - 1;
        if (end > 0 && Character.isHighSurrogate(value.charAt(end - 1))) end--;
        return value.substring(0, end) + "\u2026";
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\n", "\\n").replace("\t", "\\t");
    }

    private static String unescape(String value) {
        StringBuilder out = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\' && i + 1 < value.length()) {
                char next = value.charAt(++i);
                out.append(next == 'n' ? '\n' : next == 't' ? '\t' : next);
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    private static final class Damaged extends Exception {
        Damaged(String why, Throwable cause) {
            super(why, cause);
        }
    }
}
