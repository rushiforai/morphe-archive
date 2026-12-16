package app.saketh.extension.library;

import app.saketh.extension.library.LibraryBackupFile.Book;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class LibraryBackupFileCheck {
    private static final int HEADER_BYTES = 12;
    private static final int TITLE_LENGTH = HEADER_BYTES + Long.BYTES + Integer.BYTES;
    private static final int TITLE_START = TITLE_LENGTH + Integer.BYTES;
    private static final int MAX_BOOKS = 5_000;

    public static void main(String[] args) throws IOException {
        String longestTitle = "é".repeat(512);
        Book novel = book(Long.MAX_VALUE, 0, "故事 📚");
        Book comic = book(8_000_000_123L, 100, longestTitle);
        Book duplicate = book(novel.id, 200, "Another edition");
        byte[] backup = write(List.of(novel, comic, duplicate));
        List<Book> restored = read(backup);
        if (restored.size() != 3) throw new AssertionError("Codec dropped a book or duplicate");
        sameBook(novel, restored.get(0));
        sameBook(comic, restored.get(1));
        sameBook(duplicate, restored.get(2));
        if (!read(write(List.of())).isEmpty()) throw new AssertionError("Empty library did not round trip");

        for (int length = 0; length < backup.length; length++) {
            reject(Arrays.copyOf(backup, length), "truncated backup at byte " + length);
        }
        reject(Arrays.copyOf(backup, backup.length + 1), "trailing byte");
        reject(withInt(backup, 0, 0), "wrong magic");
        reject(withInt(backup, 4, 2), "unknown version");
        reject(withInt(backup, 8, -1), "negative book count");
        reject(withLong(backup, HEADER_BYTES, 0), "zero book ID");
        reject(withInt(backup, HEADER_BYTES + Long.BYTES, 1), "unknown book type");
        rejectInvalidBook(write(List.of(novel)));
        byte[] invalidUtf8 = backup.clone();
        invalidUtf8[TITLE_START] = (byte) 0x80;
        reject(invalidUtf8, "malformed UTF-8");

        byte[] atStringLimit = write(List.of(comic));
        int titleEnd = TITLE_START + 1024;
        byte[] overStringLimit = Arrays.copyOf(atStringLimit, atStringLimit.length + 1);
        System.arraycopy(atStringLimit, titleEnd, overStringLimit, titleEnd + 1, atStringLimit.length - titleEnd);
        overStringLimit[titleEnd] = 'a';
        reject(withInt(overStringLimit, TITLE_LENGTH, 1025), "overlong UTF-8 string");
        rejectWrite(List.of(book(1, 100, longestTitle + "a")), "overlong UTF-8 string");
        rejectWrite(List.of(book(1, 100, "\ud800")), "malformed Unicode");
        rejectWrite(List.of(book(1, 100, null)), "missing title");
        rejectWrite(List.of(book(1, 100, "\u2003\u00a0")), "blank title");

        byte[] atBookLimit = write(Collections.nCopies(MAX_BOOKS, duplicate));
        if (read(atBookLimit).size() != MAX_BOOKS) throw new AssertionError("Maximum book count did not round trip");
        int rowBytes = (atBookLimit.length - HEADER_BYTES) / MAX_BOOKS;
        byte[] overBookLimit = Arrays.copyOf(atBookLimit, atBookLimit.length + rowBytes);
        System.arraycopy(atBookLimit, HEADER_BYTES, overBookLimit, atBookLimit.length, rowBytes);
        reject(withInt(overBookLimit, 8, MAX_BOOKS + 1), "too many books");
        rejectWrite(Collections.nCopies(MAX_BOOKS + 1, duplicate), "too many books");
        System.out.println("PASS: Library backup round trip, field limits, and malformed files");
    }

    private static void rejectInvalidBook(byte[] bytes) throws IOException {
        int authorLength = TITLE_START + ByteBuffer.wrap(bytes).getInt(TITLE_LENGTH);
        int cover = authorLength + Integer.BYTES; // The test book has no author.
        int offset = cover + 2 * Long.BYTES;
        int scroll = offset + 3 * Long.BYTES;
        for (int position = offset; position < scroll; position += Long.BYTES) {
            reject(withLong(bytes, position, -1), "negative reading position at byte " + position);
            reject(withLong(bytes, position, Integer.MAX_VALUE + 1L), "oversized reading position at byte " + position);
        }
        reject(withInt(bytes, scroll, -1), "negative scroll");
        reject(withInt(bytes, scroll + Integer.BYTES, -1), "negative chapter index");
        reject(withLong(bytes, bytes.length - Long.BYTES, -1), "negative last-read time");
        reject(withLong(bytes, cover, -1), "negative cover ID");
        reject(withLong(bytes, cover + Long.BYTES, -1), "negative chapter ID");
        reject(withInt(bytes, authorLength, -2), "invalid string length");

        byte[] blankTitle = bytes.clone();
        Arrays.fill(blankTitle, TITLE_START, authorLength, (byte) ' ');
        reject(blankTitle, "blank title");
        byte[] missingTitle = ByteBuffer.allocate(bytes.length - (authorLength - TITLE_START))
                .put(bytes, 0, TITLE_LENGTH).putInt(-1)
                .put(bytes, authorLength, bytes.length - authorLength).array();
        reject(missingTitle, "missing title");
    }

    private static Book book(long id, int type, String title) {
        return new Book(id, type, title, null, 9_000_000_002L, 8_000_000_003L, Integer.MAX_VALUE,
                0, 1_500_000_005L, 31, 57, "Chapter 1", 1_800_000_000_006L);
    }

    private static void sameBook(Book expected, Book actual) {
        if (expected.id != actual.id || expected.type != actual.type
                || !Objects.equals(expected.title, actual.title) || !Objects.equals(expected.author, actual.author)
                || expected.coverId != actual.coverId || expected.chapterId != actual.chapterId
                || expected.offset != actual.offset || expected.position3 != actual.position3
                || expected.position4 != actual.position4 || expected.scrollY != actual.scrollY
                || expected.chapterIndex != actual.chapterIndex || !Objects.equals(expected.chapterTitle, actual.chapterTitle)
                || expected.lastReadTime != actual.lastReadTime) {
            throw new AssertionError("Book or reading progress changed: " + expected.id);
        }
    }

    private static byte[] write(List<Book> books) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        LibraryBackupFile.write(output, books);
        return output.toByteArray();
    }

    private static List<Book> read(byte[] bytes) throws IOException {
        return LibraryBackupFile.read(new ByteArrayInputStream(bytes));
    }

    private static byte[] withInt(byte[] bytes, int offset, int value) {
        byte[] copy = bytes.clone();
        ByteBuffer.wrap(copy).putInt(offset, value);
        return copy;
    }

    private static byte[] withLong(byte[] bytes, int offset, long value) {
        byte[] copy = bytes.clone();
        ByteBuffer.wrap(copy).putLong(offset, value);
        return copy;
    }

    private static void reject(byte[] bytes, String reason) throws IOException {
        try {
            read(bytes);
        } catch (IOException expected) {
            return;
        }
        throw new AssertionError("Reader accepted " + reason);
    }

    private static void rejectWrite(List<Book> books, String reason) throws IOException {
        try {
            write(books);
        } catch (IOException expected) {
            return;
        }
        throw new AssertionError("Writer accepted " + reason);
    }
}
