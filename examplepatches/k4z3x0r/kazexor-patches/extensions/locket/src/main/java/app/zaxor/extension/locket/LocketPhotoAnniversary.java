/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.content.ContentResolver;
import android.database.Cursor;
import android.net.Uri;
import android.os.CancellationSignal;
import android.provider.DocumentsContract;
import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Finds older photos in the immediate children of a folder the user selected. */
final class LocketPhotoAnniversary {
    private static final int SCAN_LIMIT = 5000;
    private static final int RESULT_LIMIT = 60;
    private static final Pattern DATE_IN_NAME = Pattern.compile(
            "(?<![0-9])((?:19|20)[0-9]{2})([-_]?)([0-9]{2})\\2([0-9]{2})(?![0-9])");
    private static final String[] COLUMNS = {
            DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE, DocumentsContract.Document.COLUMN_LAST_MODIFIED
    };

    private LocketPhotoAnniversary() {}

    static final class Photo {
        final String id;
        final String name;
        final LocalDate date;

        Photo(String id, String name, LocalDate date) {
            this.id = id;
            this.name = name;
            this.date = date;
        }
    }

    static final class Results {
        final List<Photo> photos;
        final boolean limited;

        Results(List<Photo> photos, boolean limited) {
            this.photos = photos;
            this.limited = limited;
        }
    }

    static Results scan(ContentResolver resolver, Uri tree, LocalDate today, ZoneId zone,
                        CancellationSignal cancellation) throws IOException {
        Uri children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree));
        try (Cursor rows = resolver.query(children, COLUMNS, null, null, null, cancellation)) {
            if (rows == null) throw new IOException("Photo folder is unavailable");
            return match(rows, today, zone, cancellation);
        }
    }

    static Results match(Cursor rows, LocalDate today, ZoneId zone, CancellationSignal cancellation) throws IOException {
        int idColumn = rows.getColumnIndex(COLUMNS[0]);
        int nameColumn = rows.getColumnIndex(COLUMNS[1]);
        int mimeColumn = rows.getColumnIndex(COLUMNS[2]);
        int dateColumn = rows.getColumnIndex(COLUMNS[3]);
        if (idColumn < 0 || nameColumn < 0 || mimeColumn < 0) throw new IOException("Folder columns unavailable");
        List<Photo> matches = new ArrayList<>();
        boolean limited = false;
        for (int scanned = 0; rows.moveToNext(); scanned++) {
            cancellation.throwIfCanceled();
            if (scanned == SCAN_LIMIT) {
                limited = true;
                break;
            }
            String mime = rows.getString(mimeColumn);
            if (mime == null || !mime.startsWith("image/")) continue;
            String id = rows.getString(idColumn), name = rows.getString(nameColumn);
            if (id == null || id.isEmpty() || name == null || name.isEmpty()) continue;
            long modified = dateColumn >= 0 && !rows.isNull(dateColumn) ? rows.getLong(dateColumn) : 0;
            LocalDate date = localDate(name, modified, zone);
            if (date != null && date.getYear() < today.getYear()
                    && date.getMonthValue() == today.getMonthValue() && date.getDayOfMonth() == today.getDayOfMonth()) {
                matches.add(new Photo(id, name, date));
            }
        }
        matches.sort(Comparator.comparing((Photo p) -> p.date).reversed().thenComparing(p -> p.name));
        if (matches.size() > RESULT_LIMIT) {
            matches.subList(RESULT_LIMIT, matches.size()).clear();
            limited = true;
        }
        return new Results(matches, limited);
    }

    static LocalDate localDate(String name, long modified, ZoneId zone) {
        Matcher match = DATE_IN_NAME.matcher(name);
        if (match.find()) {
            try {
                return LocalDate.of(Integer.parseInt(match.group(1)), Integer.parseInt(match.group(3)),
                        Integer.parseInt(match.group(4)));
            } catch (java.time.DateTimeException invalid) {
                // Continue with the provider timestamp when the filename date is invalid.
            }
        }
        return modified > 0 ? Instant.ofEpochMilli(modified).atZone(zone).toLocalDate() : null;
    }
}
