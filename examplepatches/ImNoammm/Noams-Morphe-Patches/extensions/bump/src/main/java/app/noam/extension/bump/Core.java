package app.noam.extension.bump;

import android.system.ErrnoException;
import android.system.Os;
import android.system.OsConstants;

import java.io.BufferedReader;
import java.io.FileDescriptor;
import java.io.FileReader;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Bump's core as it's loaded in this app: finding a place in it, and changing one address in this app's own memory. */
final class Core {
    static final int RETURN = 0xD65F03C0;
    static final int LARGEST_OBJECT = 4096;

    private Core() {
    }

    /** The address an adrp + add pair makes at {@code at} of code loaded at {@code start}, or 0 for anything else. */
    static long address(ByteBuffer code, int at, long start) {
        int page = code.getInt(at);
        int add = code.getInt(at + 4);
        if ((page & 0x9F000000) != 0x90000000 || (add & 0xFFC00000) != 0x91000000) return 0;
        if (((add >> 5) & 31) != (page & 31)) return 0;
        long pages = ((long) ((page >> 5) & 0x7FFFF) << 2) | ((page >> 29) & 3);
        pages = pages << 43 >> 43;
        return ((start + at) & ~0xFFFL) + (pages << 12) + ((add >> 10) & 0xFFF);
    }

    static byte[] ascii(String text) {
        return text.getBytes(StandardCharsets.US_ASCII);
    }

    static int indexOf(byte[] bytes, byte[] wanted, int length) {
        outer:
        for (int at = 0; at <= length - wanted.length; at++) {
            for (int i = 0; i < wanted.length; i++) if (bytes[at + i] != wanted[i]) continue outer;
            return at;
        }
        return -1;
    }

    /** A loaded library: its code and constants, and the tables the linker fills in and then locks. */
    static final class Library {
        long base;
        long codeEnd;
        long tables;
        long tablesEnd;

        boolean code(long address) {
            return address >= base && address < codeEnd && (address & 3) == 0;
        }
    }

    /** The libraries loaded from Bump's own files, the largest (its core) first. */
    static List<Library> libraries(Memory memory) throws IOException {
        List<Library> found = new ArrayList<>();
        try (BufferedReader maps = new BufferedReader(new FileReader("/proc/self/maps"))) {
            for (String line; (line = maps.readLine()) != null; ) {
                if (!line.contains("/co.amo.android.location")) continue;
                long base = Long.parseUnsignedLong(line.substring(0, line.indexOf('-')), 16);
                try {
                    ByteBuffer head = memory.read(base, 64);
                    // 64-bit little-endian ELF for arm64.
                    if (head.getInt(0) != 0x464C457F || head.getShort(4) != 0x0102 || head.getShort(18) != 183) continue;
                    int count = head.getShort(56);
                    ByteBuffer parts = memory.read(base + head.getLong(32), count * 56);
                    Library library = new Library();
                    library.base = base;
                    for (int i = 0; i < count; i++) {
                        int type = parts.getInt(i * 56);
                        long address = base + parts.getLong(i * 56 + 16);
                        // The first loaded part, and the part that's locked after linking.
                        if (type == 1 && address == base) library.codeEnd = base + parts.getLong(i * 56 + 32);
                        if (type == 0x6474E552) {
                            library.tables = address;
                            library.tablesEnd = address + (parts.getLong(i * 56 + 32) & ~7L);
                        }
                    }
                    if (library.codeEnd != 0 && library.tables != 0) found.add(library);
                } catch (ErrnoException ignored) {
                    // Not readable, so not a library's start.
                }
            }
        }
        found.sort((a, b) -> Long.compare(b.codeEnd - b.base, a.codeEnd - a.base));
        return found;
    }

    /** This app's own memory. Release apps may only open it while they allow themselves to be examined. */
    static final class Memory implements AutoCloseable {
        private static final int PR_GET_DUMPABLE = 3;
        private static final int PR_SET_DUMPABLE = 4;
        private final FileDescriptor file;

        Memory() throws ErrnoException {
            // One at a time, so nobody takes the permission back while another is still opening.
            synchronized (Memory.class) {
                boolean closed = Os.prctl(PR_GET_DUMPABLE, 0, 0, 0, 0) != 1;
                if (closed) Os.prctl(PR_SET_DUMPABLE, 1, 0, 0, 0);
                try {
                    file = Os.open("/proc/self/mem", OsConstants.O_RDWR, 0);
                } finally {
                    if (closed) Os.prctl(PR_SET_DUMPABLE, 0, 0, 0, 0);
                }
            }
        }

        ByteBuffer read(long address, int length) throws ErrnoException, IOException {
            byte[] bytes = new byte[length];
            for (int done = 0; done < length; ) {
                int count = Os.pread(file, bytes, done, length - done, address + done);
                if (count <= 0) throw new IOException("can't read the core");
                done += count;
            }
            return ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        }

        long word(long address) throws ErrnoException, IOException {
            return read(address, 8).getLong(0);
        }

        void write(long address, long word) throws ErrnoException, IOException {
            byte[] bytes = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(word).array();
            if (Os.pwrite(file, bytes, 0, 8, address) != 8) throw new IOException("can't write the core's table");
        }

        /** The first place the bytes are at, or 0. */
        long find(byte[] wanted, long from, long to) throws ErrnoException, IOException {
            int step = 1 << 20;
            for (long at = from; at < to; at += step) {
                int length = (int) Math.min(step + wanted.length, to - at);
                int found = indexOf(read(at, length).array(), wanted, length);
                if (found >= 0) return at + found;
            }
            return 0;
        }

        @Override
        public void close() throws ErrnoException {
            Os.close(file);
        }
    }
}
