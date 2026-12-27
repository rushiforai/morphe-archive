package io.github.slyakotdev.extension.logicgames;

import java.io.IOException;
import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;

/** Validate the MessagePack save format of LogicGames 1.2.4.2 without deserializing arbitrary objects. */
final class BoardFile {
    private final ByteBuffer data;

    private BoardFile(byte[] bytes) {
        data = ByteBuffer.wrap(bytes);
    }

    static void validate(byte[] bytes, Game game) throws IOException {
        if (game != Game.LogicGames) {
            FormatterFile.validate(bytes, game);
            return;
        }
        try {
            new BoardFile(bytes).board();
        } catch (BufferUnderflowException e) {
            throw new IOException("Truncated save", e);
        }
    }

    private void board() throws IOException {
        expect(0x85);
        key("History");
        int tag = read();
        int count = tag == 0xdc ? data.getShort() & 0xffff : tag == 0xdd ? data.getInt() : tag - 0x90;
        check((tag == 0xdc || tag == 0xdd || (tag & 0xf0) == 0x90) && count >= 0);
        for (int i = 0; i < count; i++) {
            int depth = 0;
            int status = read();
            do {
                check(status == 0x84 && ++depth <= 32);
                key("TileIndex");
                integer(read());
                key("ContentIndex");
                integer(read());
                key("ExtraValue");
                extra(0);
                key("PreviousStatus");
                status = read();
            } while (status != 0xc0);
        }
        key("UndoCount");
        integer(read());
        key("Solved");
        int solved = read();
        check(solved == 0xc2 || solved == 0xc3);
        key("HintsAsked");
        integer(read());
        key("TimeToSolve");
        integer(read());
        check(!data.hasRemaining());
    }

    // ExtraValue is game-specific. Bound containers and reject extension objects.
    private void extra(int depth) throws IOException {
        check(depth < 32);
        int tag = read();
        if (tag == 0xc0 || tag == 0xc2 || tag == 0xc3) return;
        if ((tag & 0xe0) == 0xa0) {
            skip(tag & 31);
        } else if (tag >= 0x80 && tag <= 0x9f || tag >= 0xdc && tag <= 0xdf) {
            int n = tag < 0xdc ? tag & 15 : (tag & 1) == 0 ? data.getShort() & 0xffff : data.getInt();
            check(n >= 0 && n <= 65535);
            if (tag < 0x90 || tag >= 0xde) n *= 2;
            for (int i = 0; i < n; i++) extra(depth + 1);
        } else if (tag == 0xd9 || tag == 0xc4) skip(read());
        else if (tag == 0xda || tag == 0xc5) skip(data.getShort() & 0xffff);
        else if (tag == 0xdb || tag == 0xc6) skip(data.getInt());
        else if (tag == 0xca || tag == 0xcb) skip(tag == 0xca ? 4 : 8);
        else integer(tag);
    }

    private void integer(int tag) throws IOException {
        if (tag <= 0x7f || tag >= 0xe0) return;
        check(tag >= 0xcc && tag <= 0xd3);
        skip(1 << (tag & 3));
    }

    private void key(String name) throws IOException {
        expect(0xa0 + name.length());
        for (int i = 0; i < name.length(); i++) expect(name.charAt(i));
    }

    private int read() { return data.get() & 0xff; }
    private void expect(int value) throws IOException { check(read() == value); }

    private void skip(int size) throws IOException {
        check(size >= 0 && size <= data.remaining());
        data.position(data.position() + size);
    }

    private static void check(boolean valid) throws IOException {
        if (!valid) throw new IOException("Unsupported board file");
    }
}
