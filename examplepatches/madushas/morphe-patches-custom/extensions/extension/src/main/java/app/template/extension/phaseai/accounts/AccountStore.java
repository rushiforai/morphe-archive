package app.template.extension.phaseai.accounts;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Encrypted, one-file-per-account snapshot store. File names are validated account ids;
 * file contents are session-cipher output only, never plaintext tokens or labels.
 */
public final class AccountStore {
    private static final int VERSION = 1;
    private static final int MAX_FILE_BYTES = 512 * 1024;
    private static final String TEMP_SUFFIX = ".tmp";

    private final File directory;
    private final SessionCipher cipher;

    public AccountStore(File directory, SessionCipher cipher) {
        this.directory = directory;
        this.cipher = cipher;
    }

    public static final class StoredEntry {
        private final String id;
        private final String label;
        private final String payload;

        StoredEntry(String id, String label, String payload) {
            this.id = id;
            this.label = label;
            this.payload = payload;
        }

        public String id() {
            return id;
        }

        public String label() {
            return label == null ? "" : label;
        }

        public boolean readable() {
            return payload != null;
        }

        public AccountSession session() {
            if (!readable()) return null;
            try {
                return new AccountSession(id, label, payload);
            } catch (IllegalArgumentException failure) {
                return null;
            }
        }
    }

    public synchronized boolean save(AccountSession account) {
        if (account == null) return false;
        if (!directory.isDirectory() && !directory.mkdirs()) return false;
        byte[] encrypted;
        try {
            JSONObject wrapped = new JSONObject();
            wrapped.put("version", VERSION);
            wrapped.put("id", account.id());
            wrapped.put("label", account.label());
            wrapped.put("payload", account.payload());
            encrypted = cipher.encrypt(account.id(), wrapped.toString());
        } catch (JSONException | IOException | GeneralSecurityException | RuntimeException failure) {
            return false;
        }
        File temp = new File(directory, account.id() + TEMP_SUFFIX);
        File target = new File(directory, account.id());
        FileOutputStream output = null;
        try {
            output = new FileOutputStream(temp);
            output.write(encrypted);
            output.flush();
            output.getFD().sync();
            output.close();
            output = null;
            byte[] readBack = readAll(temp);
            JSONObject parsed = parseWrapped(readBack, account.id(), cipher);
            if (parsed == null
                    || !account.payload().equals(parsed.optString("payload", null))) {
                //noinspection ResultOfMethodCallIgnored
                temp.delete();
                return false;
            }
            if (!temp.renameTo(target)) {
                if (target.exists() && !target.delete()) return false;
                if (!temp.renameTo(target)) return false;
            }
            return true;
        } catch (IOException | GeneralSecurityException | RuntimeException failure) {
            return false;
        } finally {
            if (output != null) {
                try {
                    output.close();
                } catch (IOException ignored) {
                    // Best effort cleanup.
                }
            }
            //noinspection ResultOfMethodCallIgnored
            temp.delete();
        }
    }

    public synchronized AccountSession load(String id) {
        if (!AccountSession.isValidId(id)) return null;
        try {
            File file = new File(directory, id);
            if (!file.isFile()) return null;
            JSONObject parsed = parseWrapped(readAll(file), id, cipher);
            if (parsed == null) return null;
            return new AccountSession(
                    parsed.optString("id", null),
                    parsed.optString("label", ""),
                    parsed.optString("payload", null));
        } catch (IOException | GeneralSecurityException | RuntimeException failure) {
            return null;
        }
    }

    public synchronized List<StoredEntry> list() {
        String[] names = directory.list();
        if (names == null || names.length == 0) return Collections.emptyList();
        List<String> ids = new ArrayList<>();
        for (String name : names) {
            if (AccountSession.isValidId(name)) ids.add(name);
        }
        Collections.sort(ids);
        List<StoredEntry> entries = new ArrayList<>(ids.size());
        for (String id : ids) {
            AccountSession session = load(id);
            entries.add(session != null
                    ? new StoredEntry(id, session.label(), session.payload())
                    : new StoredEntry(id, "", null));
        }
        return Collections.unmodifiableList(entries);
    }

    public synchronized boolean delete(String id) {
        if (!AccountSession.isValidId(id)) return false;
        File file = new File(directory, id);
        return !file.exists() || file.delete();
    }

    private static JSONObject parseWrapped(byte[] encrypted, String expectedId, SessionCipher cipher)
            throws GeneralSecurityException, IOException {
        String json = cipher.decrypt(expectedId, encrypted);
        try {
            JSONObject object = new JSONObject(json);
            if (object.optInt("version", 0) != VERSION) return null;
            if (!expectedId.equals(object.optString("id", null))) return null;
            String payload = object.optString("payload", null);
            if (payload == null || payload.isEmpty()) return null;
            Object label = object.opt("label");
            if (label != null && !(label instanceof String)) return null;
            return object;
        } catch (JSONException failure) {
            throw new IOException("Invalid encrypted account record", failure);
        }
    }

    private static byte[] readAll(File file) throws IOException {
        long length = file.length();
        if (length <= 0 || length > MAX_FILE_BYTES) {
            throw new IOException("Invalid saved account size");
        }
        try (FileInputStream input = new FileInputStream(file)) {
            ByteArrayOutputStream output = new ByteArrayOutputStream((int) length);
            byte[] buffer = new byte[4096];
            int read;
            while ((read = input.read(buffer)) >= 0) {
                output.write(buffer, 0, read);
                if (output.size() > MAX_FILE_BYTES) {
                    throw new IOException("Saved account is too large");
                }
            }
            return output.toByteArray();
        }
    }
}
