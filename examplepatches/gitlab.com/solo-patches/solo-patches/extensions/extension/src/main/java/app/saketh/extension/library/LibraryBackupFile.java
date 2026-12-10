package app.saketh.extension.library;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CharsetEncoder;
import java.nio.charset.CoderResult;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Version 1 uses big-endian numbers and byte-counted UTF-8 strings (-1 for null). */
public final class LibraryBackupFile {
    private static final int MAGIC = 0x574E4C42; // WNLB
    private static final int VERSION = 1;
    private static final int MAX_BOOKS = 5_000;
    private static final int MAX_STRING_BYTES = 1_024;

    private LibraryBackupFile() {}

    public static final class Book {
        public final long id;
        public final int type;
        public final String title;
        public final String author;
        public final long coverId;
        public final long chapterId;
        public final long offset;
        public final long position3;
        public final long position4;
        public final int scrollY;
        public final int chapterIndex;
        public final String chapterTitle;
        public final long lastReadTime;

        public Book(long id, int type, String title, String author, long coverId, long chapterId, long offset,
                long position3, long position4, int scrollY, int chapterIndex, String chapterTitle, long lastReadTime) {
            this.id = id;
            this.type = type;
            this.title = title;
            this.author = author;
            this.coverId = coverId;
            this.chapterId = chapterId;
            this.offset = offset;
            this.position3 = position3;
            this.position4 = position4;
            this.scrollY = scrollY;
            this.chapterIndex = chapterIndex;
            this.chapterTitle = chapterTitle;
            this.lastReadTime = lastReadTime;
        }
    }

    public static List<Book> read(InputStream input) throws IOException {
        DataInputStream in = new DataInputStream(input);
        if (in.readInt() != MAGIC) throw new IOException("Not a WebNovel Library backup");
        if (in.readInt() != VERSION) throw new IOException("Unsupported Library backup version");
        int count = in.readInt();
        checkCount(count);
        List<Book> books = new ArrayList<>(count);
        if (count > 0) {
            ByteBuffer text = ByteBuffer.allocate(MAX_STRING_BYTES);
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder();
            for (int i = 0; i < count; i++) {
                long id = in.readLong();
                int type = in.readInt();
                String title = readString(in, text, decoder);
                String author = readString(in, text, decoder);
                Book book = new Book(id, type, title, author, in.readLong(), in.readLong(), in.readLong(),
                        in.readLong(), in.readLong(), in.readInt(), in.readInt(), readString(in, text, decoder),
                        in.readLong());
                checkBook(book);
                books.add(book);
            }
        }
        if (in.read() != -1) throw new IOException("Unexpected data after the Library backup");
        return books;
    }

    public static void write(OutputStream output, List<Book> books) throws IOException {
        int count = books.size();
        checkCount(count);
        DataOutputStream out = new DataOutputStream(output);
        out.writeInt(MAGIC);
        out.writeInt(VERSION);
        out.writeInt(count);
        if (count > 0) {
            ByteBuffer text = ByteBuffer.allocate(MAX_STRING_BYTES);
            CharsetEncoder encoder = StandardCharsets.UTF_8.newEncoder();
            for (Book book : books) {
                checkBook(book);
                out.writeLong(book.id);
                out.writeInt(book.type);
                writeString(out, book.title, text, encoder);
                writeString(out, book.author, text, encoder);
                out.writeLong(book.coverId);
                out.writeLong(book.chapterId);
                out.writeLong(book.offset);
                out.writeLong(book.position3);
                out.writeLong(book.position4);
                out.writeInt(book.scrollY);
                out.writeInt(book.chapterIndex);
                writeString(out, book.chapterTitle, text, encoder);
                out.writeLong(book.lastReadTime);
            }
        }
        out.flush();
    }

    private static void checkCount(int count) throws IOException {
        if (count < 0 || count > MAX_BOOKS) throw new IOException("Invalid Library book count");
    }

    private static void checkBook(Book book) throws IOException {
        if (book.id <= 0) throw new IOException("Invalid book ID");
        if (book.type != 0 && book.type != 100 && book.type != 200) throw new IOException("Unsupported book type");
        if (!hasTitle(book.title)) throw new IOException("Missing book title");
        if (book.coverId < 0 || book.chapterId < 0) throw new IOException("Invalid cover or chapter ID");
        if (!validPosition(book.offset) || !validPosition(book.position3) || !validPosition(book.position4)
                || book.scrollY < 0 || book.chapterIndex < 0 || book.lastReadTime < 0) {
            throw new IOException("Invalid reading progress");
        }
    }

    private static boolean hasTitle(String title) {
        if (title == null) return false;
        for (int i = 0; i < title.length(); i++) {
            char ch = title.charAt(i);
            if (!Character.isWhitespace(ch) && !Character.isSpaceChar(ch)) return true;
        }
        return false;
    }

    private static boolean validPosition(long position) {
        return position >= 0 && position <= Integer.MAX_VALUE;
    }

    private static String readString(DataInputStream in, ByteBuffer text, CharsetDecoder decoder) throws IOException {
        int length = in.readInt();
        if (length == -1) return null;
        if (length == 0) return "";
        if (length < 0 || length > MAX_STRING_BYTES) throw new IOException("Invalid Library text length");
        in.readFully(text.array(), 0, length);
        text.position(0);
        text.limit(length);
        return decoder.decode(text).toString();
    }

    private static void writeString(DataOutputStream out, String value, ByteBuffer text, CharsetEncoder encoder)
            throws IOException {
        if (value == null || value.isEmpty()) {
            out.writeInt(value == null ? -1 : 0);
            return;
        }
        text.clear();
        encoder.reset();
        CoderResult result = encoder.encode(CharBuffer.wrap(value), text, true);
        if (result.isUnderflow()) result = encoder.flush(text);
        if (result.isOverflow()) throw new IOException("Library text is too long");
        if (result.isError()) result.throwException();
        out.writeInt(text.position());
        out.write(text.array(), 0, text.position());
    }
}
