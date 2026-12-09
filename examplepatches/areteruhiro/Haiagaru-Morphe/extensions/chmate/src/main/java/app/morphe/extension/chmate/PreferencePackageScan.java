package app.morphe.extension.chmate;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** Finds Android preference files which need a full load during package migration. */
final class PreferencePackageScan {
    private static final byte[] UTF8_DECLARATION =
            "<?xml version='1.0' encoding='utf-8' standalone='yes' ?>".getBytes(StandardCharsets.US_ASCII);

    private PreferencePackageScan() {}

    static boolean mayContainReference(File file, String packageName) {
        // SharedPreferences recovers a pending backup before reading the primary XML.
        if (new File(file.getPath() + ".bak").exists()) return true;
        if (packageName.isEmpty()) return true;
        int overlap = Math.max(1, packageName.length() - 1);
        try (FileInputStream input = new FileInputStream(file)) {
            byte[] buffer = new byte[32768 + overlap];
            int read = input.read(buffer);
            if (read < UTF8_DECLARATION.length) return true;
            for (int i = 0; i < UTF8_DECLARATION.length; i++) {
                if (buffer[i] != UTF8_DECLARATION[i]) return true;
            }
            while (true) {
                // Only ASCII markers matter here. Latin-1 preserves their exact byte positions.
                String window = new String(buffer, 0, read, StandardCharsets.ISO_8859_1);
                if (window.contains(packageName) || window.indexOf(0) >= 0
                        || window.contains("&#") || window.contains("<!")) return true;
                int keep = Math.min(overlap, read);
                System.arraycopy(buffer, read - keep, buffer, 0, keep);
                int next = input.read(buffer, keep, buffer.length - keep);
                if (next == -1) return false;
                read = keep + next;
            }
        } catch (IOException | SecurityException unavailable) {
            return true;
        }
    }
}
