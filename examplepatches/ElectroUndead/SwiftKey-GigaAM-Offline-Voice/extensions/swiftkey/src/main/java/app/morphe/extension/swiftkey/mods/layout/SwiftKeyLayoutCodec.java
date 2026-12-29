package app.morphe.extension.swiftkey.mods.layout;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.InflaterInputStream;

/**
 * Lossless binary codec for SwiftKey zlib-compressed keyboard layout files
 * ({@code res/raw/keyboard_layout_*.json}).
 * <p>
 * Preserves unknown header/prefix/padding/footer bytes verbatim so unmodified
 * layouts round-trip byte-for-byte identically.
 */
public final class SwiftKeyLayoutCodec {
    private static final int HEADER_SIZE = 32;
    private static final int KEY_PREFIX_SIZE = 34;
    private static final int KEY_MID_SIZE = 2;
    private static final int KEY_TAIL_SIZE = 32;
    private static final int MAX_DECOMPRESSED_BYTES = 8 * 1024 * 1024;
    private static final int MAX_ROWS = 64;
    private static final int MAX_KEYS_PER_ROW = 128;

    private SwiftKeyLayoutCodec() {}

    public static final class Layout {
        public final byte[] header;
        public final List<Row> rows;
        public final byte[] footer;

        public Layout(byte[] header, List<Row> rows, byte[] footer) {
            this.header = header != null ? header : new byte[HEADER_SIZE];
            this.rows = rows != null ? rows : new ArrayList<>();
            this.footer = footer != null ? footer : new byte[0];
        }

        public Layout copy() {
            List<Row> copiedRows = new ArrayList<>(rows.size());
            for (Row row : rows) {
                copiedRows.add(row.copy());
            }
            return new Layout(Arrays.copyOf(header, header.length), copiedRows, Arrays.copyOf(footer, footer.length));
        }

        /** Sets the same clamped row height multiplier (0.50x–1.60x) on every row. */
        public int setAllRowHeights(double height) {
            double clamped = Math.max(0.50, Math.min(1.60, height));
            for (Row row : rows) {
                row.height = clamped;
            }
            return rows.size();
        }
    }

    public static final class Row {
        public int flags;
        public byte reserved;
        public double height;
        public final List<Key> keys;

        public Row(int flags, byte reserved, double height, List<Key> keys) {
            this.flags = flags;
            this.reserved = reserved;
            this.height = height;
            this.keys = keys != null ? keys : new ArrayList<>();
        }

        public Row copy() {
            List<Key> copiedKeys = new ArrayList<>(keys.size());
            for (Key key : keys) {
                copiedKeys.add(key.copy());
            }
            return new Row(flags, reserved, height, copiedKeys);
        }

        public double totalWidth() {
            double sum = 0.0;
            for (Key key : keys) {
                sum += key.width;
            }
            return sum;
        }

        /** Scales all key widths proportionally so they sum to 100.0%. */
        public void normalizeWidths() {
            if (keys.isEmpty()) return;
            double total = totalWidth();
            if (total <= 0.0001) {
                double equal = 100.0 / keys.size();
                for (Key key : keys) {
                    key.width = equal;
                }
                return;
            }
            double scale = 100.0 / total;
            for (Key key : keys) {
                key.width = Math.round(key.width * scale * 100.0) / 100.0;
            }
        }
    }

    public static final class Key {
        public byte[] prefix;
        public String action;
        public byte[] mid;
        public String altLabel;
        public String label;
        public String longPress;
        public double width;
        public byte flag1;
        /** Nullable corner hint string (serialized as 0 + UTF when non-null, 1 when null). */
        public String hint;
        public byte[] tail;

        public Key(
                byte[] prefix,
                String action,
                byte[] mid,
                String altLabel,
                String label,
                String longPress,
                double width,
                byte flag1,
                String hint,
                byte[] tail
        ) {
            this.prefix = prefix != null ? prefix : new byte[KEY_PREFIX_SIZE];
            this.action = action != null ? action : "";
            this.mid = mid != null ? mid : new byte[KEY_MID_SIZE];
            this.altLabel = altLabel != null ? altLabel : "";
            this.label = label != null ? label : "";
            this.longPress = longPress != null ? longPress : "";
            this.width = width;
            this.flag1 = flag1;
            this.hint = hint;
            this.tail = tail != null ? tail : new byte[KEY_TAIL_SIZE];
        }

        public Key copy() {
            return new Key(
                    Arrays.copyOf(prefix, prefix.length),
                    action,
                    Arrays.copyOf(mid, mid.length),
                    altLabel,
                    label,
                    longPress,
                    width,
                    flag1,
                    hint,
                    Arrays.copyOf(tail, tail.length)
            );
        }

        public int keyType() {
            if (prefix.length < 4) return 0;
            return ((prefix[0] & 0xff) << 24)
                    | ((prefix[1] & 0xff) << 16)
                    | ((prefix[2] & 0xff) << 8)
                    | (prefix[3] & 0xff);
        }

        public boolean isSpacebar() {
            return keyType() == 983040 && (label == null || label.isEmpty());
        }

        public boolean isIconKey() {
            return label != null && label.startsWith("icon_");
        }
    }

    public static Layout parseZlib(byte[] zlibBytes) throws IOException {
        if (zlibBytes == null || zlibBytes.length == 0) {
            throw new IOException("Empty layout payload");
        }
        byte[] raw = inflate(zlibBytes);
        return parseRaw(raw);
    }

    public static byte[] serializeZlib(Layout layout) throws IOException {
        byte[] raw = serializeRaw(layout);
        return deflate(raw);
    }

    public static Layout parseRaw(byte[] raw) throws IOException {
        if (raw == null || raw.length < HEADER_SIZE + 1) {
            throw new IOException("Layout binary too short");
        }
        DataInputStream in = new DataInputStream(new ByteArrayInputStream(raw));
        byte[] header = new byte[HEADER_SIZE];
        in.readFully(header);
        int rowCount = in.readUnsignedByte();
        if (rowCount > MAX_ROWS) {
            throw new IOException("Invalid row count: " + rowCount);
        }
        List<Row> rows = new ArrayList<>(rowCount);
        for (int ri = 0; ri < rowCount; ri++) {
            int flags = in.readInt();
            byte reserved = in.readByte();
            double height = in.readDouble();
            int keyCount = in.readInt();
            if (keyCount < 0 || keyCount > MAX_KEYS_PER_ROW) {
                throw new IOException("Invalid key count " + keyCount + " in row " + ri);
            }
            List<Key> keys = new ArrayList<>(keyCount);
            for (int ki = 0; ki < keyCount; ki++) {
                byte[] prefix = new byte[KEY_PREFIX_SIZE];
                in.readFully(prefix);
                String action = readUtf8(in);
                byte[] mid = new byte[KEY_MID_SIZE];
                in.readFully(mid);
                String altLabel = readUtf8(in);
                String label = readUtf8(in);
                String longPress = readUtf8(in);
                double width = in.readDouble();
                byte flag1 = in.readByte();
                int hintFlag = in.readUnsignedByte();
                String hint;
                if (hintFlag == 0) {
                    hint = readUtf8(in);
                } else if (hintFlag == 1) {
                    hint = null;
                } else {
                    throw new IOException("Invalid hint flag " + hintFlag + " at row " + ri + " key " + ki);
                }
                byte[] tail = new byte[KEY_TAIL_SIZE];
                in.readFully(tail);
                keys.add(new Key(prefix, action, mid, altLabel, label, longPress, width, flag1, hint, tail));
            }
            rows.add(new Row(flags, reserved, height, keys));
        }
        int remaining = in.available();
        byte[] footer = new byte[remaining];
        in.readFully(footer);
        return new Layout(header, rows, footer);
    }

    // Older Kirhe layouts mark the full top digit row as mandatory (0).
    // Flag 3 lets SwiftKey itself decide whether to display it. Never edit the source file.
    public static boolean optionalizeNumberRow(Layout layout) {
        if (layout.rows.size() < 4) return false;
        Row top = layout.rows.get(0);
        if (top.flags != 0 || top.keys.size() < 10) return false;
        for (int i = 0; i < 10; i++) {
            if (!Integer.toString((i + 1) % 10).equals(top.keys.get(i).label)) return false;
        }
        for (Row row : layout.rows) if (row.flags == 3) return false;
        top.flags = 3;
        return true;
    }

    public static byte[] serializeRaw(Layout layout) throws IOException {
        if (layout == null) {
            throw new IOException("Layout is null");
        }
        if (layout.rows.size() > 255) {
            throw new IOException("Too many rows: " + layout.rows.size());
        }
        ByteArrayOutputStream baos = new ByteArrayOutputStream(16384);
        DataOutputStream out = new DataOutputStream(baos);
        out.write(layout.header);
        out.writeByte(layout.rows.size());
        for (Row row : layout.rows) {
            out.writeInt(row.flags);
            out.writeByte(row.reserved);
            out.writeDouble(row.height);
            out.writeInt(row.keys.size());
            for (Key key : row.keys) {
                out.write(key.prefix);
                writeUtf8(out, key.action);
                out.write(key.mid);
                writeUtf8(out, key.altLabel);
                writeUtf8(out, key.label);
                writeUtf8(out, key.longPress);
                out.writeDouble(key.width);
                out.writeByte(key.flag1);
                if (key.hint == null) {
                    out.writeByte(1);
                } else {
                    out.writeByte(0);
                    writeUtf8(out, key.hint);
                }
                out.write(key.tail);
            }
        }
        out.write(layout.footer);
        out.flush();
        return baos.toByteArray();
    }

    public static byte[] inflate(byte[] zlibBytes) throws IOException {
        try (InflaterInputStream in = new InflaterInputStream(new ByteArrayInputStream(zlibBytes));
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int total = 0;
            int n;
            while ((n = in.read(buf)) > 0) {
                total += n;
                if (total > MAX_DECOMPRESSED_BYTES) {
                    throw new IOException("Decompressed layout exceeds limit");
                }
                out.write(buf, 0, n);
            }
            return out.toByteArray();
        }
    }

    public static byte[] deflate(byte[] rawBytes) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Deflater deflater = new Deflater(Deflater.BEST_COMPRESSION);
        try (DeflaterOutputStream out = new DeflaterOutputStream(baos, deflater)) {
            out.write(rawBytes);
        } finally {
            deflater.end();
        }
        return baos.toByteArray();
    }

    private static String readUtf8(DataInputStream in) throws IOException {
        int len = in.readUnsignedShort();
        byte[] buf = new byte[len];
        in.readFully(buf);
        return new String(buf, StandardCharsets.UTF_8);
    }

    private static void writeUtf8(DataOutputStream out, String value) throws IOException {
        byte[] bytes = (value != null ? value : "").getBytes(StandardCharsets.UTF_8);
        if (bytes.length > 65535) {
            throw new IOException("UTF-8 string too long: " + bytes.length);
        }
        out.writeShort(bytes.length);
        out.write(bytes);
    }

    /** Human-readable label for preview tiles inside Layout Studio. */
    public static String keyDisplayText(Key key) {
        if (key == null) return "";
        if (key.isSpacebar()) return "␣";
        if (key.action != null && key.action.startsWith("mod:") && key.label != null && !key.label.isEmpty()) {
            return key.label;
        }
        String lbl = key.label != null ? key.label : "";
        String mapped = mapSystemToken(lbl);
        if (mapped != null) return mapped;
        if (lbl.startsWith("icon_")) {
            String trimmed = lbl.substring(5);
            return trimmed.length() > 4 ? trimmed.substring(0, 4) : trimmed;
        }
        if (lbl.startsWith("label_")) {
            String trimmed = lbl.substring(6);
            if (trimmed.length() == 4 && trimmed.startsWith("Num") && Character.isDigit(trimmed.charAt(3))) {
                return String.valueOf(trimmed.charAt(3));
            }
            return trimmed.length() > 4 ? trimmed.substring(0, 4) : trimmed;
        }
        if (key.altLabel != null && !key.altLabel.isEmpty()) {
            return key.altLabel;
        }
        return lbl;
    }

    /** Compact hint preview text (hides internal icon/extras resource names). */
    public static String hintPreviewText(Key key) {
        if (key == null || key.hint == null || key.hint.isEmpty()) return "";
        if (key.hint.startsWith("icon_")) return "";
        String mapped = mapSystemToken(key.hint);
        if (mapped != null) return mapped;
        if (key.hint.startsWith("label_")) {
            if (key.hint.endsWith("Extras")) return "";
            String trimmed = key.hint.substring(6);
            if (trimmed.length() == 4 && trimmed.startsWith("Num") && Character.isDigit(trimmed.charAt(3))) {
                return String.valueOf(trimmed.charAt(3));
            }
            return trimmed.length() > 4 ? trimmed.substring(0, 4) : trimmed;
        }
        return key.hint;
    }

    private static String mapSystemToken(String token) {
        switch (token) {
            case "icon_ShiftKey": return "⇧";
            case "icon_DeleteKey": return "⌫";
            case "icon_leftArrow": return "‹";
            case "icon_rightArrow": return "›";
            case "icon_upArrow": return "↑";
            case "icon_downArrow": return "↓";
            case "icon_IMEGoKey":
            case "icon_IMEGoKeyTop":
            case "icon_EnterKey": return "↵";
            case "icon_SettingsKey": return "⚙";
            case "icon_smiley": return "☺";
            case "icon_LayoutSwitchingKey": return "🌐";
            case "icon_VoiceKey":
            case "icon_MicrophoneKey": return "🎤";
            case "icon_TabKey": return "⇥";
            case "icon_SpaceKey":
            case "icon_SpaceKey_OpenBox": return "␣";
            case "icon_CommaKey":
            case "label_Comma":
            case "label_Comma2": return ",";
            case "label_ABC": return "ABC";
            case "label_Question":
            case "label_Question2": return "?";
            case "label_Exclamation":
            case "label_Exclamation2": return "!";
            case "label_Semicolon":
            case "label_Semicolon2": return ";";
            default: return null;
        }
    }

    /** Returns a friendly short descriptor for a row inside chips, dialogs and tooltips. */
    public static String rowSummary(Row row, int index, boolean russian) {
        int count = row.keys.size();
        if (index == 0) {
            return (russian ? "Ряд 1 · Верх (" : "Row 1 · Top (") + count + ")";
        }
        if (row.flags == 0) {
            return (russian ? "Ряд " : "Row ") + (index + 1) + " (" + count + ")";
        }
        if (row.flags == 0x1) {
            return (russian ? "Ряд " : "Row ") + (index + 1) + " · ↑↓ (" + count + ")";
        }
        StringBuilder tags = new StringBuilder();
        boolean hasSmiley = false, hasGlobe = false, hasCom = false, hasAt = false;
        for (Key k : row.keys) {
            String lbl = k.label != null ? k.label : "";
            if ("icon_smiley".equals(lbl)) hasSmiley = true;
            else if ("icon_LayoutSwitchingKey".equals(lbl)) hasGlobe = true;
            else if (".com".equals(lbl)) hasCom = true;
            else if ("@".equals(lbl)) hasAt = true;
        }
        if (hasSmiley) tags.append(" ☺");
        if (hasGlobe) tags.append(" 🌐");
        if (hasCom) tags.append(" .com");
        if (hasAt) tags.append(" @");
        String prefix = russian ? "Ряд " : "Row ";
        String kind = russian ? " · Нижн." : " · Alt";
        return prefix + (index + 1) + kind + tags + " (" + count + ")";
    }
}
