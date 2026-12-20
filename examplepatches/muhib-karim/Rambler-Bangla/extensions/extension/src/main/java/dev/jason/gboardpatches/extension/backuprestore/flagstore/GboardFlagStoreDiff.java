package dev.jason.gboardpatches.extension.backuprestore.flagstore;

import org.w3c.dom.*;
import java.io.ByteArrayInputStream;
import java.nio.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import javax.xml.parsers.DocumentBuilderFactory;

/** Complete typed semantic diff for raw Gboard PB and SharedPreferences XML stores. */
public final class GboardFlagStoreDiff {
    public enum Change { ADDED, REMOVED, CHANGED }

    public static final class Difference {
        private final String key, oldValue, newValue; private final Change change;
        Difference(String key, Change change, String oldValue, String newValue) { this.key = key; this.change = change; this.oldValue = oldValue; this.newValue = newValue; }
        public String getKey() { return key; } public Change getChange() { return change; } public String getOldValue() { return oldValue; } public String getNewValue() { return newValue; }
    }

    public static final class Result {
        private final int currentValueCount, replacementValueCount; private final List<Difference> differences;
        Result(int cur, int rep, List<Difference> diffs) { currentValueCount = cur; replacementValueCount = rep; differences = Collections.unmodifiableList(new ArrayList<>(diffs)); }
        public int getCurrentValueCount() { return currentValueCount; } public int getReplacementValueCount() { return replacementValueCount; }
        public List<Difference> getDifferences() { return differences; }
        public int count(Change change) { int n = 0; for (Difference d : differences) if (d.change == change) n++; return n; }
    }

    private static final class TypedValue {
        final String type, display; final Object value;
        TypedValue(String type, Object value, String display) { this.type = type; this.value = value; this.display = display; }
        boolean equalsValue(TypedValue o) { return o != null && type.equals(o.type) && value.equals(o.value); }
    }

    private GboardFlagStoreDiff() { }

    public static Result compare(String canonicalFileName, byte[] current, byte[] replacement) {
        try {
            Map<String, TypedValue> before = decode(canonicalFileName, current), after = decode(canonicalFileName, replacement);
            List<Difference> diffs = new ArrayList<>(); TreeSet<String> keys = new TreeSet<>(before.keySet()); keys.addAll(after.keySet());
            for (String key : keys) {
                TypedValue oldVal = before.get(key), newVal = after.get(key);
                if (oldVal == null) diffs.add(new Difference(key, Change.ADDED, null, newVal.display));
                else if (newVal == null) diffs.add(new Difference(key, Change.REMOVED, oldVal.display, null));
                else if (!oldVal.equalsValue(newVal)) diffs.add(new Difference(key, Change.CHANGED, oldVal.display, newVal.display));
            }
            return new Result(before.size(), after.size(), diffs);
        } catch (Throwable failure) {
            if (failure instanceof IllegalArgumentException invalid) throw invalid;
            throw new IllegalArgumentException("Unable to decode complete flag store", failure);
        }
    }

    private static Map<String, TypedValue> decode(String fileName, byte[] bytes) throws Exception {
        byte[] safe = bytes == null ? new byte[0] : bytes;
        if (safe.length == 0) return Collections.emptyMap();
        return GboardFlagStoreFiles.PROTO_FILE.equals(fileName) ? decodeProto(safe) : decodeXml(safe);
    }

    private static Map<String, TypedValue> decodeXml(byte[] bytes) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance(); factory.setNamespaceAware(false);
        Element root = factory.newDocumentBuilder().parse(new ByteArrayInputStream(bytes)).getDocumentElement();
        if (root == null || !"map".equals(root.getTagName())) throw new IllegalArgumentException("SharedPreferences XML root must be <map>");
        Map<String, TypedValue> values = new TreeMap<>(); NodeList children = root.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            if (!(children.item(i) instanceof Element el)) continue;
            String name = el.getAttribute("name");
            if (name.isEmpty() || values.containsKey(name)) throw new IllegalArgumentException("Invalid or duplicate XML preference key");
            values.put(name, decodeXmlValue(el));
        }
        return values;
    }

    private static TypedValue decodeXmlValue(Element el) {
        String tag = el.getTagName();
        return switch (tag) {
            case "boolean" -> { String v = reqAttr(el, "value"); if (!"true".equals(v) && !"false".equals(v)) throw new IllegalArgumentException("Invalid XML boolean value"); yield typed("boolean", v); }
            case "int" -> typed("int", Integer.toString(Integer.parseInt(reqAttr(el, "value"))));
            case "long" -> typed("long", Long.toString(Long.parseLong(reqAttr(el, "value"))));
            case "float" -> typed("float", Float.toString(Float.parseFloat(reqAttr(el, "value"))));
            case "string" -> typed("string", el.getTextContent());
            case "set" -> {
                TreeSet<String> items = new TreeSet<>(); NodeList children = el.getChildNodes();
                for (int i = 0; i < children.getLength(); i++) {
                    if (children.item(i) instanceof Element child) {
                        if (!"string".equals(child.getTagName())) throw new IllegalArgumentException("XML set contains a non-string");
                        items.add(child.getTextContent());
                    }
                }
                List<String> list = new ArrayList<>(items);
                yield new TypedValue("string_set", list, list.toString());
            }
            default -> throw new IllegalArgumentException("Unsupported SharedPreferences XML value: " + tag);
        };
    }

    private static String reqAttr(Element el, String name) {
        if (!el.hasAttribute(name)) throw new IllegalArgumentException("Missing XML attribute: " + name);
        return el.getAttribute(name);
    }

    private static Map<String, TypedValue> decodeProto(byte[] bytes) {
        Map<String, TypedValue> values = new TreeMap<>(); Cursor outer = new Cursor(bytes); boolean entrySeen = false;
        while (outer.hasRemaining()) {
            long tag = outer.varint(); int field = field(tag), wire = (int) (tag & 7L);
            if (field == 1 && wire == 2) { entrySeen = true; decodeMapEntry(outer.lengthDelimited(), values); } else outer.skip(wire);
        }
        if (!entrySeen) throw new IllegalArgumentException("PB does not contain a Gboard flag map entry");
        return values;
    }

    private static void decodeMapEntry(byte[] bytes, Map<String, TypedValue> values) {
        Cursor entry = new Cursor(bytes); String name = null; byte[] layers = null;
        while (entry.hasRemaining()) {
            long tag = entry.varint(); int field = field(tag), wire = (int) (tag & 7L);
            if (field == 1 && wire == 2) name = new String(entry.lengthDelimited(), StandardCharsets.UTF_8);
            else if (field == 2 && wire == 2) layers = entry.lengthDelimited(); else entry.skip(wire);
        }
        if (name == null || name.isEmpty() || layers == null) throw new IllegalArgumentException("PB flag map entry is incomplete");
        Cursor layerCursor = new Cursor(layers);
        while (layerCursor.hasRemaining()) {
            long tag = layerCursor.varint(); int field = field(tag), wire = (int) (tag & 7L);
            if ((field == 1 || field == 2) && wire == 2) {
                String key = name + " [" + (field == 1 ? "PHENOTYPE" : "OVERRIDE") + "]";
                if (values.put(key, decodeTypedValue(layerCursor.lengthDelimited())) != null) throw new IllegalArgumentException("Duplicate PB flag layer: " + key);
            } else layerCursor.skip(wire);
        }
    }

    private static TypedValue decodeTypedValue(byte[] bytes) {
        Cursor value = new Cursor(bytes); TypedValue decoded = null;
        while (value.hasRemaining()) {
            long tag = value.varint(); int field = field(tag), wire = (int) (tag & 7L);
            if (field == 1 && wire == 0) decoded = typed("boolean", value.varint() == 0 ? "false" : "true");
            else if (field == 2 && wire == 1) decoded = typed("long", Long.toString(value.fixed64()));
            else if (field == 3 && wire == 1) decoded = typed("double", Double.toString(Double.longBitsToDouble(value.fixed64())));
            else if (field == 4 && wire == 2) decoded = typed("string", new String(value.lengthDelimited(), StandardCharsets.UTF_8));
            else if (field == 5 && wire == 2) decoded = typed("bytes", Base64.getEncoder().encodeToString(value.lengthDelimited()));
            else value.skip(wire);
        }
        if (decoded == null) throw new IllegalArgumentException("PB typed value has no supported oneof value");
        return decoded;
    }

    private static TypedValue typed(String type, String display) { return new TypedValue(type, display, display); }
    private static int field(long tag) { int f = (int) (tag >>> 3); if (f <= 0) throw new IllegalArgumentException("PB contains an invalid field number"); return f; }

    private static final class Cursor {
        final byte[] data; int offset;
        Cursor(byte[] data) { this.data = data; }
        boolean hasRemaining() { return offset < data.length; }

        long varint() {
            long result = 0;
            for (int shift = 0; shift < 64; shift += 7) {
                require(1); int next = data[offset++] & 0xff; result |= (long) (next & 0x7f) << shift;
                if ((next & 0x80) == 0) return result;
            }
            throw new IllegalArgumentException("PB varint is malformed");
        }

        long fixed64() { require(8); long res = ByteBuffer.wrap(data, offset, 8).order(ByteOrder.LITTLE_ENDIAN).getLong(); offset += 8; return res; }

        byte[] lengthDelimited() {
            long len = varint(); if (len < 0 || len > Integer.MAX_VALUE) throw new IllegalArgumentException("PB length is invalid");
            require((int) len); byte[] res = Arrays.copyOfRange(data, offset, offset + (int) len); offset += (int) len; return res;
        }

        void skip(int wire) {
            switch (wire) { case 0 -> varint(); case 1 -> advance(8); case 2 -> lengthDelimited(); case 5 -> advance(4); default -> throw new IllegalArgumentException("Unsupported PB wire type: " + wire); }
        }

        void advance(int count) { require(count); offset += count; }
        void require(int count) { if (count < 0 || (long) offset + count > data.length) throw new IllegalArgumentException("PB is truncated"); }
    }
}
