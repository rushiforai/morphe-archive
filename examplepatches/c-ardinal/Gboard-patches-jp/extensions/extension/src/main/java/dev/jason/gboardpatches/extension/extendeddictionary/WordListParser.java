package dev.jason.gboardpatches.extension.extendeddictionary;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Parses Gboard's personal dictionary export format (text or ZIP of text entries).
 *
 * <p>One import may span several documents (files picked together, or every entry of a ZIP);
 * the limits apply to the whole import. Rows are handed out in bounded batches by
 * {@link BatchReader}, so the memory an import needs does not grow with the dictionary size.
 */
final class WordListParser {
    /** Rows held in memory at once; also the batch size of one database round. */
    static final int BATCH_ROWS = 100_000;
    /** Matches the Mozc user dictionary cap raised by the Extended Dictionary patch. */
    static final int MAX_ROWS_PER_IMPORT = 1_000_000;
    static final int MAX_FIELD_LENGTH = 256;
    /** Inflated bytes across every document and entry of one import. */
    static final int MAX_INPUT_BYTES = 128 * 1024 * 1024;
    /** Raw bytes of the picked documents together (they are held in memory while importing). */
    static final int MAX_DOCUMENT_BYTES = 32 * 1024 * 1024;
    static final int MAX_LINE_CHARS = 4 * MAX_FIELD_LENGTH + 3;
    static final int MAX_LINES = 1_200_000;
    static final String VERSION_PREFIX = "# Gboard Dictionary version:";
    static final String FORMAT_PREFIX = "# Gboard Dictionary format:";
    private static final String FORMAT_THREE_COLUMNS =
            FORMAT_PREFIX + "shortcut\tword\tlanguage_tag";
    private static final String FORMAT_FOUR_COLUMNS = FORMAT_THREE_COLUMNS + "\tpos_tag";
    private static final int ANY_COLUMN_COUNT = 0;
    private static final Pattern LANGUAGE_TAG =
            Pattern.compile("[A-Za-z]{2,8}(-[A-Za-z0-9]{1,8})*");

    /** Caps of one import; injectable so tests need not build million-row inputs. */
    static final class Limits {
        static final Limits DEFAULT = new Limits(MAX_ROWS_PER_IMPORT, MAX_LINES, MAX_INPUT_BYTES);

        final int maxRows;
        final int maxLines;
        final long maxInputBytes;

        Limits(int maxRows, int maxLines, long maxInputBytes) {
            this.maxRows = maxRows;
            this.maxLines = maxLines;
            this.maxInputBytes = maxInputBytes;
        }
    }

    enum Error {
        INVALID_ENCODING,
        UNSUPPORTED_HEADER,
        WRONG_COLUMN_COUNT,
        INVALID_LANGUAGE_TAG,
        FIELD_TOO_LONG,
        TOO_MANY_ROWS,
        TOO_MANY_LINES,
        LINE_TOO_LONG,
        INPUT_TOO_LARGE,
        UNREADABLE
    }

    static final class Row {
        final String shortcut;
        final String word;
        final String localeTag;
        final String posTag;

        Row(String shortcut, String word, String localeTag, String posTag) {
            this.shortcut = shortcut;
            this.word = word;
            this.localeTag = localeTag;
            this.posTag = posTag;
        }
    }

    static final class ParseException extends Exception {
        final Error error;
        final int lineNumber;
        /** Index of the document the error is in (0 for a single document). */
        final int documentIndex;

        ParseException(Error error, int lineNumber) {
            this(error, lineNumber, 0);
        }

        ParseException(Error error, int lineNumber, int documentIndex) {
            super(error + " at line " + lineNumber + " of document " + documentIndex);
            this.error = error;
            this.lineNumber = lineNumber;
            this.documentIndex = documentIndex;
        }
    }

    private WordListParser() {
    }

    static List<Row> parse(byte[] data) throws ParseException {
        return parse(data, null);
    }

    /** As parse(data); progress (may be null) receives raw input bytes consumed. */
    static List<Row> parse(byte[] data, ExtendedDictionaryImporter.Progress progress)
            throws ParseException {
        return parse(Collections.singletonList(data), Limits.DEFAULT, progress);
    }

    /** Every row of the documents, in order; only for inputs known to be small. */
    static List<Row> parse(List<byte[]> documents, Limits limits,
            ExtendedDictionaryImporter.Progress progress) throws ParseException {
        List<Row> rows = new ArrayList<>();
        try (BatchReader reader = new BatchReader(documents, limits, progress)) {
            List<Row> batch;
            while ((batch = reader.next(BATCH_ROWS)) != null) {
                rows.addAll(batch);
            }
        }
        return Collections.unmodifiableList(rows);
    }

    /**
     * Reads the documents once without keeping rows and returns how many there are, so every
     * format error and limit is reported before anything is written.
     */
    static int validate(List<byte[]> documents, Limits limits,
            ExtendedDictionaryImporter.Progress progress) throws ParseException {
        try (BatchReader reader = new BatchReader(documents, limits, progress)) {
            while (reader.skip(BATCH_ROWS) > 0) {
                // Rows are counted by the reader; nothing is kept.
            }
            return reader.rowCount();
        }
    }

    private static boolean isZip(byte[] data) {
        return data.length >= 4 && data[0] == 'P' && data[1] == 'K'
                && data[2] == 3 && data[3] == 4;
    }

    /**
     * Streams the rows of one or more documents (each a text file or a ZIP of text entries)
     * in order. Each text entry has its own header and line numbers; the limits are shared.
     */
    static final class BatchReader implements java.io.Closeable {
        private final List<byte[]> documents;
        private final Limits limits;
        private final ExtendedDictionaryImporter.Progress progress;
        private final long totalBytes;
        private long bytesBefore;
        private long remainingInputBytes;
        private int lines;
        private int rows;
        private int documentIndex = -1;
        private ByteArrayInputStream raw;
        private ZipInputStream zip;
        private InputBudget input;
        private BufferedReader entry;
        private int lineNumber;
        private int columns;
        private boolean headerAllowed;
        private boolean done;

        BatchReader(List<byte[]> documents, Limits limits,
                ExtendedDictionaryImporter.Progress progress) {
            this.documents = documents;
            this.limits = limits;
            this.progress = progress;
            long total = 0;
            for (byte[] document : documents) {
                total += document.length;
            }
            this.totalBytes = total;
            this.remainingInputBytes = limits.maxInputBytes;
        }

        /** Rows handed out so far. */
        int rowCount() {
            return rows;
        }

        /** Up to max rows, or null when every document has been read. */
        List<Row> next(int max) throws ParseException {
            List<Row> batch = new ArrayList<>(Math.min(max, 1024));
            Row row;
            while (batch.size() < max && (row = nextRow()) != null) {
                batch.add(row);
            }
            return batch.isEmpty() ? null : batch;
        }

        /** As next(max) without keeping the rows; returns how many were read. */
        int skip(int max) throws ParseException {
            int skipped = 0;
            while (skipped < max && nextRow() != null) {
                skipped++;
            }
            return skipped;
        }

        private Row nextRow() throws ParseException {
            try {
                while (!done) {
                    if (entry == null && !openNextEntry()) {
                        done = true;
                        report(totalBytes);
                        return null;
                    }
                    Row row = readRow();
                    if (row != null) {
                        if (rows >= limits.maxRows) {
                            throw new ParseException(Error.TOO_MANY_ROWS, lineNumber,
                                    documentIndex);
                        }
                        rows++;
                        return row;
                    }
                }
                return null;
            } catch (Exceeded exceeded) {
                throw new ParseException(Error.INPUT_TOO_LARGE, 0, documentIndex);
            } catch (IOException | IllegalArgumentException failure) {
                // ZipInputStream throws IllegalArgumentException for non-UTF-8 entry names.
                throw new ParseException(Error.UNREADABLE, 0, documentIndex);
            }
        }

        /** Moves to the next text entry (the next ZIP entry or the next document). */
        private boolean openNextEntry() throws IOException, ParseException {
            while (true) {
                if (zip != null) {
                    ZipEntry next;
                    while ((next = zip.getNextEntry()) != null) {
                        if (!next.isDirectory()) {
                            startEntry();
                            return true;
                        }
                    }
                    closeZip();
                }
                if (raw != null) {
                    bytesBefore += documents.get(documentIndex).length;
                    raw = null;
                }
                if (documentIndex + 1 >= documents.size()) {
                    return false;
                }
                if (documentIndex < 0 && totalBytes > limits.maxInputBytes) {
                    // Rejected before reading anything: the documents alone are over budget.
                    throw new Exceeded();
                }
                byte[] data = documents.get(++documentIndex);
                // A plain document inflates to its own size; a ZIP is held to the budget by
                // InputBudget as it inflates, since its archive size says nothing about that.
                if (!isZip(data) && data.length > remainingInputBytes) {
                    throw new Exceeded();
                }
                raw = new ByteArrayInputStream(data);
                if (isZip(data)) {
                    zip = new ZipInputStream(raw);
                    input = new InputBudget(zip);
                } else {
                    input = new InputBudget(raw);
                    startEntry();
                    // A plain document is one entry: the next call moves past it.
                    return true;
                }
            }
        }

        /** Releases the inflater of the current ZIP, if any; safe to call more than once. */
        @Override
        public void close() {
            closeZip();
            entry = null;
            done = true;
        }

        private void closeZip() {
            ZipInputStream current = zip;
            zip = null;
            if (current != null) {
                try {
                    current.close();
                } catch (IOException ignored) {
                    // Only in-memory streams are involved; nothing is left to release.
                }
            }
        }

        private void startEntry() {
            entry = new BufferedReader(new InputStreamReader(input,
                    StandardCharsets.UTF_8.newDecoder()
                            .onMalformedInput(CodingErrorAction.REPORT)
                            .onUnmappableCharacter(CodingErrorAction.REPORT)));
            lineNumber = 0;
            columns = ANY_COLUMN_COUNT;
            headerAllowed = true;
        }

        /** The next row of the current entry, or null when the entry ends. */
        private Row readRow() throws IOException, ParseException {
            String line;
            while ((line = readLine(lineNumber + 1)) != null) {
                lineNumber++;
                if (headerAllowed && lineNumber == 1 && line.startsWith(VERSION_PREFIX)) {
                    String version = line.substring(VERSION_PREFIX.length());
                    if ("1".equals(version)) {
                        columns = 3;
                        headerAllowed = false;
                    } else if (!"2".equals(version)) {
                        throw new ParseException(Error.UNSUPPORTED_HEADER, lineNumber,
                                documentIndex);
                    } else {
                        String format = readLine(++lineNumber);
                        columns = formatColumns(format, lineNumber, documentIndex);
                        headerAllowed = false;
                    }
                    continue;
                }
                if (headerAllowed && line.startsWith(FORMAT_PREFIX)) {
                    columns = formatColumns(line, lineNumber, documentIndex);
                    headerAllowed = false;
                    continue;
                }
                headerAllowed = false;
                Row row = parseRow(line, columns, lineNumber, documentIndex);
                if (row != null) {
                    return row;
                }
            }
            entry = null;
            if (zip == null) {
                // A plain document has ended; the next openNextEntry moves to the next one.
                input = null;
            }
            return null;
        }

        /** Like BufferedReader.readLine (LF, CR or CRLF) but bounded in length and count. */
        private String readLine(int number) throws IOException, ParseException {
            StringBuilder line = new StringBuilder();
            try {
                int character = entry.read();
                if (character < 0) {
                    return null;
                }
                if (++lines > limits.maxLines) {
                    throw new ParseException(Error.TOO_MANY_LINES, number, documentIndex);
                }
                report(bytesBefore + documents.get(documentIndex).length - raw.available());
                while (character >= 0 && character != '\n' && character != '\r') {
                    if (line.length() >= MAX_LINE_CHARS) {
                        throw new ParseException(Error.LINE_TOO_LONG, number, documentIndex);
                    }
                    line.append((char) character);
                    character = entry.read();
                }
                if (character == '\r') {
                    entry.mark(1);
                    if (entry.read() != '\n') {
                        entry.reset();
                    }
                }
                return line.toString();
            } catch (CharacterCodingException failure) {
                throw new ParseException(Error.INVALID_ENCODING, number, documentIndex);
            }
        }

        private void report(long consumed) {
            if (progress != null) {
                progress.onProgress((int) Math.min(Integer.MAX_VALUE, consumed),
                        (int) Math.min(Integer.MAX_VALUE, totalBytes));
            }
        }

        /** Caps inflated bytes across every entry and document of one import. */
        private final class InputBudget extends FilterInputStream {
            InputBudget(InputStream source) {
                super(source);
            }

            @Override
            public int read() throws IOException {
                int value = super.read();
                if (value >= 0) {
                    consume(1);
                }
                return value;
            }

            @Override
            public int read(byte[] buffer, int offset, int length) throws IOException {
                int count = super.read(buffer, offset, length);
                if (count > 0) {
                    consume(count);
                }
                return count;
            }

            @Override
            public void close() {
            }

            private void consume(int count) throws Exceeded {
                remainingInputBytes -= count;
                if (remainingInputBytes < 0) {
                    throw new Exceeded();
                }
            }
        }
    }

    private static int formatColumns(String format, int lineNumber, int documentIndex)
            throws ParseException {
        String trimmed = format == null ? "" : format.trim();
        if (FORMAT_THREE_COLUMNS.equals(trimmed)) {
            return 3;
        }
        if (FORMAT_FOUR_COLUMNS.equals(trimmed)) {
            return 4;
        }
        throw new ParseException(Error.UNSUPPORTED_HEADER, lineNumber, documentIndex);
    }

    private static Row parseRow(String line, int columns, int lineNumber, int documentIndex)
            throws ParseException {
        if (line.isEmpty() || line.indexOf('\t') < 0) {
            return null;
        }
        String[] fields = line.split("\t", -1);
        boolean validCount = columns == ANY_COLUMN_COUNT
                ? fields.length == 3 || fields.length == 4
                : fields.length == columns;
        if (!validCount) {
            throw new ParseException(Error.WRONG_COLUMN_COUNT, lineNumber, documentIndex);
        }
        String shortcut = fields[0];
        String word = fields[1];
        String localeTag = fields[2];
        String posTag = fields.length == 4 ? fields[3] : "";
        if (word.isEmpty()) {
            return null;
        }
        for (String field : fields) {
            if (field.length() > MAX_FIELD_LENGTH) {
                throw new ParseException(Error.FIELD_TOO_LONG, lineNumber, documentIndex);
            }
        }
        if (!localeTag.isEmpty() && !LANGUAGE_TAG.matcher(localeTag).matches()) {
            throw new ParseException(Error.INVALID_LANGUAGE_TAG, lineNumber, documentIndex);
        }
        return new Row(shortcut, word, localeTag, posTag);
    }

    /** Thrown when an import goes past its inflated byte budget. */
    static final class Exceeded extends IOException {
    }
}
