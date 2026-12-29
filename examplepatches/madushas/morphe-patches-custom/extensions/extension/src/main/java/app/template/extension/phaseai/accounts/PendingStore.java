package app.template.extension.phaseai.accounts;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** Small pending-action marker written before an app restart and consumed at the next start. */
public final class PendingStore {
    private static final String FILE_NAME = ".pending";
    private static final String TEMP_NAME = ".pending.tmp";
    private static final int MAX_BYTES = 256;

    private final File file;
    private final File temp;

    public PendingStore(File directory) {
        this.file = new File(directory, FILE_NAME);
        this.temp = new File(directory, TEMP_NAME);
    }

    public synchronized boolean write(String value) {
        if (value == null || value.isEmpty()) return false;
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        if (bytes.length > MAX_BYTES) return false;
        File directory = file.getParentFile();
        if (directory == null || (!directory.isDirectory() && !directory.mkdirs())) return false;
        FileOutputStream output = null;
        try {
            output = new FileOutputStream(temp);
            output.write(bytes);
            output.flush();
            output.getFD().sync();
            output.close();
            output = null;
            if (!temp.renameTo(file)) {
                if (file.exists() && !file.delete()) return false;
                if (!temp.renameTo(file)) return false;
            }
            return true;
        } catch (IOException failure) {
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

    public synchronized String read() {
        if (!file.isFile()) return null;
        FileInputStream input = null;
        try {
            long length = file.length();
            if (length <= 0 || length > MAX_BYTES) return null;
            input = new FileInputStream(file);
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[128];
            int read;
            while ((read = input.read(buffer)) >= 0) {
                output.write(buffer, 0, read);
                if (output.size() > MAX_BYTES) return null;
            }
            String value = new String(output.toByteArray(), StandardCharsets.UTF_8);
            return value.isEmpty() ? null : value;
        } catch (IOException failure) {
            return null;
        } finally {
            if (input != null) {
                try {
                    input.close();
                } catch (IOException ignored) {
                    // Ignore close failure.
                }
            }
        }
    }

    public synchronized boolean clear() {
        //noinspection ResultOfMethodCallIgnored
        temp.delete();
        return !file.exists() || file.delete();
    }
}
