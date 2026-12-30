package app.voidhack.extension.applemusic.diagnostics;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

final class PendingExport {
    private static final String PREFIX = "pending_export_";
    private static final String SUFFIX = ".txt";
    private final File file;

    private PendingExport(File file) {
        this.file = file;
    }

    private static boolean isExport(String name) {
        return name != null && name.startsWith(PREFIX) && name.endsWith(SUFFIX)
                && name.indexOf(File.separatorChar) < 0;
    }

    static PendingExport restore(File root, String name) {
        return isExport(name) ? new PendingExport(new File(root, name)) : null;
    }

    static PendingExport create(File root, String content) throws IOException {
        root.mkdirs();
        long cutoff = System.currentTimeMillis() - TimeUnit.HOURS.toMillis(1);
        File[] files = root.listFiles();
        if (files != null) {
            for (File entry : files) {
                if (isExport(entry.getName()) && entry.isFile() && entry.lastModified() < cutoff) entry.delete();
            }
        }
        File file = File.createTempFile(PREFIX, SUFFIX, root);
        try (FileOutputStream output = new FileOutputStream(file)) {
            output.write(LogSanitizer.sanitizeText(content).getBytes(StandardCharsets.UTF_8));
        } catch (IOException | RuntimeException error) {
            file.delete();
            throw error;
        }
        return new PendingExport(file);
    }

    String name() {
        return file.getName();
    }

    void discard() {
        file.delete();
    }

    void exportTo(Callable<OutputStream> destination) throws Exception {
        // Open the snapshot first so a missing file cannot truncate the selected document.
        try (FileInputStream input = new FileInputStream(file);
             OutputStream output = destination.call()) {
            if (output == null) throw new IOException("Cannot open export destination");
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
        } finally {
            discard();
        }
    }
}
