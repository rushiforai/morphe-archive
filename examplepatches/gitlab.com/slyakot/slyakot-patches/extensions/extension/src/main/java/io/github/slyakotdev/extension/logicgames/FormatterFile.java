package io.github.slyakotdev.extension.logicgames;

import java.io.IOException;
import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Validate the .NET BinaryFormatter (MS-NRBF) boards of every app but the original LogicGames.
 * BinaryFormatter creates whatever type a file names, so an imported board may only contain the
 * game's own types, lists of them and primitive values.
 */
final class FormatterFile {
    private static final int BOOLEAN = 1, BYTE = 2, CHAR = 3, DOUBLE = 6, INT16 = 7, INT32 = 8, INT64 = 9,
            SBYTE = 10, SINGLE = 11, TIME_SPAN = 12, DATE_TIME = 13, UINT16 = 14, UINT32 = 15, UINT64 = 16;

    // A few bytes can stand for any number of nulls, which the game would then allocate.
    private static final int MAX_ELEMENTS = 1_000_000;

    private final ByteBuffer data;
    private final String assembly;
    private final Map<Integer, Type[]> classes = new HashMap<>();
    private final Set<Integer> libraries = new HashSet<>();
    private boolean board;
    private int elements;

    /** A member's BinaryTypeEnumeration, with its PrimitiveTypeEnumeration where it has one. */
    private static final class Type {
        final int kind, primitive;

        Type(int kind, int primitive) {
            this.kind = kind;
            this.primitive = primitive;
        }
    }

    private FormatterFile(byte[] bytes, String assembly) {
        data = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        this.assembly = assembly;
    }

    static void validate(byte[] bytes, Game game) throws IOException {
        try {
            new FormatterFile(bytes, game.name()).stream();
        } catch (BufferUnderflowException e) {
            throw new IOException("Truncated save", e);
        }
    }

    private void stream() throws IOException {
        check(read() == 0);
        data.getInt(); // root object
        data.getInt(); // header object
        check(data.getInt() == 1 && data.getInt() == 0);
        while (true) {
            int tag = read();
            if (tag == 11) break;
            record(tag, 0);
        }
        check(board && !data.hasRemaining());
    }

    /** Read one record and return how many array elements it stands for. */
    private int record(int tag, int depth) throws IOException {
        check(depth < 32);
        switch (tag) {
            case 1: // the class of an earlier object
                data.getInt();
                Type[] known = classes.get(data.getInt());
                check(known != null);
                members(known, depth);
                return 1;
            case 4: // system class
            case 5: // class in a library
                int id = data.getInt();
                String name = string();
                check(tag == 5 ? own(name) : system(name));
                if (name.equals(assembly + ".PuzzleStatus")) board = true;
                Type[] types = new Type[count(4096)];
                for (int i = 0; i < types.length; i++) string();
                int[] kinds = new int[types.length];
                for (int i = 0; i < kinds.length; i++) kinds[i] = read();
                for (int i = 0; i < kinds.length; i++) types[i] = type(kinds[i]);
                if (tag == 5) check(libraries.contains(data.getInt()));
                classes.put(id, types);
                members(types, depth);
                return 1;
            case 6:
                data.getInt();
                string();
                return 1;
            case 7: // only one-dimensional and jagged arrays without lower bounds
                data.getInt();
                check(read() <= 1 && data.getInt() == 1);
                int length = elements();
                array(type(read()), length, depth);
                return 1;
            case 8:
                primitive(read());
                return 1;
            case 9:
                data.getInt();
                return 1;
            case 10:
                return 1;
            case 12:
                libraries.add(data.getInt());
                check(string().startsWith(assembly + ","));
                return 0;
            case 13:
                return read();
            case 14:
                return count(MAX_ELEMENTS);
            case 15:
                data.getInt();
                int size = elements();
                array(new Type(0, read()), size, depth);
                return 1;
            case 16:
            case 17:
                data.getInt();
                array(new Type(tag == 16 ? 2 : 1, 0), elements(), depth);
                return 1;
            default:
                throw new IOException("Unsupported board record " + tag);
        }
    }

    private void members(Type[] types, int depth) throws IOException {
        for (Type type : types) {
            if (type.kind == 0) primitive(type.primitive);
            else check(value(depth) == 1);
        }
    }

    private void array(Type type, int length, int depth) throws IOException {
        if (type.kind == 0) {
            for (int i = 0; i < length; i++) primitive(type.primitive);
            return;
        }
        while (length > 0) {
            int count = value(depth);
            check(count > 0 && count <= length);
            length -= count;
        }
    }

    /** A library can be declared right before the first object that needs it. */
    private int value(int depth) throws IOException {
        int count;
        do {
            int tag = read();
            count = record(tag, depth + 1);
            check(count > 0 || tag == 12);
        } while (count == 0);
        return count;
    }

    private Type type(int kind) throws IOException {
        check(kind <= 7);
        int primitive = 0;
        if (kind == 0 || kind == 7) primitive = read();
        else if (kind == 3) check(system(string()));
        else if (kind == 4) {
            check(own(string()));
            check(libraries.contains(data.getInt()));
        }
        return new Type(kind, primitive);
    }

    private boolean own(String name) {
        return name.startsWith(assembly + ".") && name.matches("[A-Za-z0-9_.+]+(\\[\\])*");
    }

    private boolean system(String name) {
        String list = "System.Collections.Generic.List`1[[";
        if (name.startsWith(list)) {
            String item = name.substring(list.length());
            int comma = item.indexOf(',');
            return comma > 0 && own(item.substring(0, comma)) && item.startsWith(assembly + ",", comma + 2)
                    && item.endsWith("]]") && item.indexOf('[') < 0 && item.indexOf(']') == item.length() - 2;
        }
        return name.matches("System\\.(Boolean|Byte|SByte|Char|Int16|Int32|Int64|UInt16|UInt32|UInt64|Single|Double"
                + "|String|TimeSpan|DateTime)(\\[\\])*");
    }

    private void primitive(int type) throws IOException {
        switch (type) {
            case BOOLEAN: case BYTE: case SBYTE: skip(1); break;
            case INT16: case UINT16: skip(2); break;
            case INT32: case UINT32: case SINGLE: skip(4); break;
            case INT64: case UINT64: case DOUBLE: case TIME_SPAN: case DATE_TIME: skip(8); break;
            case CHAR:
                // One UTF-16 unit in strict UTF-8, so .NET cannot read a different number of bytes.
                int first = read();
                if (first < 0x80) break;
                check(first >= 0xc2 && first < 0xf0);
                int c = first < 0xe0 ? first & 0x1f : (first & 0x0f) << 6 | continuation();
                c = c << 6 | continuation();
                check(first < 0xe0 || c >= 0x800 && (c < 0xd800 || c > 0xdfff));
                break;
            default: throw new IOException("Unsupported board value " + type);
        }
    }

    /** Read an array length, limiting all the arrays of a file together. */
    private int elements() throws IOException {
        int length = count(MAX_ELEMENTS - elements);
        elements += length;
        return length;
    }

    private int count(int limit) throws IOException {
        int n = data.getInt();
        check(n >= 0 && n <= limit);
        return n;
    }

    private String string() throws IOException {
        int size = 0, shift = 0, b;
        do {
            check(shift < 28);
            b = read();
            size |= (b & 0x7f) << shift;
            shift += 7;
        } while (b >= 0x80);
        check(size <= data.remaining());
        byte[] text = new byte[size];
        data.get(text);
        return new String(text, StandardCharsets.UTF_8);
    }

    private int read() { return data.get() & 0xff; }

    private int continuation() throws IOException {
        int b = read();
        check((b & 0xc0) == 0x80);
        return b & 0x3f;
    }

    private void skip(int size) throws IOException {
        check(size <= data.remaining());
        data.position(data.position() + size);
    }

    private static void check(boolean valid) throws IOException {
        if (!valid) throw new IOException("Unsupported board file");
    }
}
