/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.database.Cursor;
import android.os.CancellationSignal;
import android.provider.DocumentsContract.Document;

import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.io.OutputStream;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/** Selects media from an explicitly granted folder and exports bounded copies. */
final class LocketMonthlyZip {
    static final String[] COLUMNS = {Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME,
            Document.COLUMN_MIME_TYPE, Document.COLUMN_LAST_MODIFIED};
    static final int MAX_FILES = 120;
    static final int MAX_ROWS = 5000;
    static final long MAX_BYTES = 1L << 30;

    static final class Media {
        final String id, extension;
        Media(String id, String extension) { this.id = id; this.extension = extension; }
    }

    interface Opener { InputStream open(Media media) throws IOException; }
    interface Check { void run() throws IOException; }

    private LocketMonthlyZip() { }

    static List<Media> select(Cursor rows, YearMonth month, ZoneId zone, CancellationSignal cancel) throws IOException {
        int idIndex = rows.getColumnIndex(COLUMNS[0]), nameIndex = rows.getColumnIndex(COLUMNS[1]);
        int mimeIndex = rows.getColumnIndex(COLUMNS[2]), dateIndex = rows.getColumnIndex(COLUMNS[3]);
        if (idIndex < 0 || nameIndex < 0 || mimeIndex < 0) throw new IOException("Missing document metadata");
        Set<String> seen = new HashSet<>();
        List<Media> result = new ArrayList<>();
        for (int scanned = 0; rows.moveToNext(); scanned++) {
            cancel.throwIfCanceled();
            if (scanned >= MAX_ROWS) throw new IOException("Folder contains too many entries");
            String extension = extension(rows.getString(mimeIndex));
            String id = rows.getString(idIndex), name = rows.getString(nameIndex);
            if (extension == null || id == null || id.isEmpty() || name == null) continue;
            long changed = dateIndex < 0 || rows.isNull(dateIndex) ? 0 : rows.getLong(dateIndex);
            java.time.LocalDate date = LocketPhotoAnniversary.localDate(name, changed, zone);
            if (date == null || !YearMonth.from(date).equals(month) || !seen.add(id)) continue;
            if (result.size() >= MAX_FILES) throw new IOException("Too many matching files");
            result.add(new Media(id, extension));
        }
        return result;
    }

    private static String extension(String mime) {
        if (mime == null) return null;
        switch (mime) {
            case "image/jpeg": return "jpg";
            case "image/png": return "png";
            case "image/webp": return "webp";
            case "image/heic": return "heic";
            case "image/heif": return "heif";
            case "image/avif": return "avif";
            case "video/mp4": return "mp4";
            case "video/quicktime": return "mov";
            case "video/webm": return "webm";
            default: return null;
        }
    }

    static void write(OutputStream output, List<Media> selected, Opener source, Check check) throws IOException {
        if (output == null || selected.isEmpty() || selected.size() > MAX_FILES) throw new IOException("Invalid archive selection");
        byte[] buffer = new byte[65536];
        long total = 0;
        int sequence = 0;
        try (ZipOutputStream zip = new ZipOutputStream(output)) {
            zip.setLevel(0); // Media is already compressed.
            for (Media item : selected) {
                check.run();
                try (InputStream in = source.open(item)) {
                    if (in == null) throw new IOException("Could not read selected media");
                    String name = String.format(Locale.ROOT, "%03d.%s", ++sequence, item.extension);
                    ZipEntry entry = new ZipEntry(name);
                    zip.putNextEntry(entry);
                    boolean nonempty = false;
                    for (;;) {
                        if (Thread.currentThread().isInterrupted()) throw new InterruptedIOException();
                        check.run();
                        int read = in.read(buffer);
                        if (read < 0) break;
                        if (read == 0) throw new IOException("Media stream made no progress");
                        if ((total += read) > MAX_BYTES) throw new IOException("Archive size limit");
                        zip.write(buffer, 0, read);
                        nonempty = true;
                    }
                    if (!nonempty) throw new IOException("Selected media is empty");
                    zip.closeEntry();
                }
            }
            check.run();
        }
    }
}
