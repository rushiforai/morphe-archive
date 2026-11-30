package app.eviepatches.extension;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public final class BackupArchive {
    public static final long MAX_BYTES = 64L * 1024 * 1024;
    public static final String[] ENTRIES = {"prefs.json", "launcher.db", "apps_info.db"};

    private BackupArchive() {}

    public static void copyArchive(InputStream input, OutputStream output) throws IOException {
        copy(input, output, MAX_BYTES + 1024 * 1024);
    }

    private static void copy(InputStream input, OutputStream output, long limit) throws IOException {
        byte[] buffer = new byte[8192];
        long total = 0;
        int count;
        while ((count = input.read(buffer)) != -1) {
            total += count;
            if (total > limit) throw new IOException("Backup exceeds the size limit.");
            output.write(buffer, 0, count);
        }
    }

    public static void write(File directory, File output) throws IOException {
        long total = 0;
        for (String name : ENTRIES) {
            File source = new File(directory, name);
            if (!source.isFile()) throw new IOException("Backup source missing: " + name);
            total += source.length();
            if (total > MAX_BYTES) throw new IOException("Combined backup exceeds the 64 MiB limit.");
        }
        try (ZipOutputStream zip = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(output)))) {
            for (String name : ENTRIES) {
                zip.putNextEntry(new ZipEntry(name));
                try (InputStream input = new BufferedInputStream(new FileInputStream(new File(directory, name)))) {
                    copy(input, zip, MAX_BYTES);
                }
                zip.closeEntry();
            }
        }
    }

    public static void stage(File input, File directory) throws IOException {
        Set<String> expected = new HashSet<>(Arrays.asList(ENTRIES));
        Set<String> found = new HashSet<>();
        long total = 0;
        try (ZipInputStream zip = new ZipInputStream(new BufferedInputStream(new FileInputStream(input)))) {
            ZipEntry entry;
            byte[] buffer = new byte[8192];
            while ((entry = zip.getNextEntry()) != null) {
                String name = entry.getName();
                if (entry.isDirectory() || !expected.contains(name) || !found.add(name)) {
                    throw new IOException("Unexpected or duplicate backup entry: " + name);
                }
                try (OutputStream output = new BufferedOutputStream(new FileOutputStream(new File(directory, name)))) {
                    int count;
                    while ((count = zip.read(buffer)) != -1) {
                        total += count;
                        if (total > MAX_BYTES) throw new IOException("Expanded backup exceeds the 64 MiB limit.");
                        output.write(buffer, 0, count);
                    }
                }
                zip.closeEntry();
            }
        }
        if (!found.equals(expected)) throw new IOException("Backup is missing settings or launcher databases.");
    }
}
