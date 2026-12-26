package tools.audit;

import java.util.ArrayList;
import java.util.List;

/**
 * A compiled XML document read event by event as ResourceTypes.h (android-14.0.0_r1) lays it out:
 * ResXMLTree_header, the string pool, the resource-ID map, then ResXMLTree_node chunks with their
 * namespace, element, end-element and CDATA extensions. Every chunk is bounded by its parent; every string
 * reference by the pool. The result keeps the event order, the namespace events, each attribute's
 * namespace, name, resource ID, raw value and typed value, and whether a raw value is present.
 */
final class BinaryXml {
    static final int XML = 0x0003;
    static final int RESOURCE_MAP = 0x0180;
    static final int START_NAMESPACE = 0x0100;
    static final int END_NAMESPACE = 0x0101;
    static final int START_ELEMENT = 0x0102;
    static final int END_ELEMENT = 0x0103;
    static final int CDATA = 0x0104;
    static final int TYPE_REFERENCE = 0x01;
    static final int TYPE_STRING = 0x03;

    /** One attribute; {@code string} is the pool string a TYPE_STRING value refers to, else null. */
    record Attribute(String ns, String name, long resourceId, String raw, int type, long data, String string) {
        /** The value as one comparable token: type, data and, for strings, the text instead of the index. */
        String value() {
            return type == TYPE_STRING ? "s:" + string : String.format("t%02x:%08x", type, data);
        }

        String key() {
            return (ns == null ? "" : ns + ":") + name + "#" + Long.toHexString(resourceId);
        }
    }

    /**
     * One event. {@code path} is the tag path from the root (for both element events); {@code attrs},
     * {@code idIndex}, {@code classIndex} and {@code styleIndex} are set on start-element events.
     */
    record Node(int kind, long line, String comment, String prefix, String ns, String name, String path,
                List<Attribute> attrs, int idIndex, int classIndex, int styleIndex, String text, int textType,
                long textData) {
        String describe() {
            return switch (kind) {
                case START_NAMESPACE -> "start-ns " + prefix + "=" + ns;
                case END_NAMESPACE -> "end-ns " + prefix + "=" + ns;
                case START_ELEMENT -> "start " + path + (ns == null ? "" : " ns " + ns);
                case END_ELEMENT -> "end " + path + (ns == null ? "" : " ns " + ns);
                default -> "cdata " + path + " t" + textType + ":" + textData;
            };
        }
    }

    /** The resource-ID map entries: attribute name string i and its resource ID. */
    record MapEntry(String name, long id) {
    }

    final String document;
    final StringPool pool;
    final List<MapEntry> resourceMap;
    final List<Node> nodes;
    /** How many references of the events each pool slot has (the resource-ID map does not count). */
    final int[] uses;

    private BinaryXml(String document, StringPool pool, List<MapEntry> resourceMap, List<Node> nodes, int[] uses) {
        this.document = document;
        this.pool = pool;
        this.resourceMap = resourceMap;
        this.nodes = nodes;
        this.uses = uses;
    }

    int elementCount() {
        int count = 0;
        for (Node node : nodes) if (node.kind == START_ELEMENT) count++;
        return count;
    }

    static BinaryXml read(String document, byte[] bytes) {
        String c = "xml/format " + document;
        Bounded all = Bounded.of(bytes, c);
        AuditFailure.require(all.u16(0) == XML && all.u16(2) == 8, c, "not a ResXMLTree_header");
        long size = all.u32(4);
        AuditFailure.require(size == bytes.length, c, "document size " + size + " but entry has " + bytes.length);
        Bounded doc = all.slice(0, size);
        long at = 8;
        StringPool pool = StringPool.read(doc, at);
        int[] uses = new int[pool.strings.size()];
        at += doc.u32(at + 4);
        List<MapEntry> map = new ArrayList<>();
        if (at + 8 <= size && doc.u16(at) == RESOURCE_MAP) {
            AuditFailure.require(doc.u16(at + 2) == 8, c, "resource map header size");
            long mapSize = doc.u32(at + 4);
            Bounded chunk = doc.slice(at, mapSize);
            AuditFailure.require(mapSize >= 8 && (mapSize - 8) % 4 == 0, c, "resource map size " + mapSize);
            long count = (mapSize - 8) / 4;
            AuditFailure.require(count <= pool.strings.size(), c, "resource map longer than the pool");
            for (long i = 0; i < count; i++) map.add(new MapEntry(pool.strings.get((int) i), chunk.u32(at + 8 + i * 4)));
            at += mapSize;
        }
        List<Node> nodes = new ArrayList<>();
        List<String> stack = new ArrayList<>();
        List<String[]> namespaces = new ArrayList<>();
        while (at < size) {
            int type = doc.u16(at);
            int headerSize = doc.u16(at + 2);
            long chunkSize = doc.u32(at + 4);
            AuditFailure.require(headerSize == 16, c, "node header size " + headerSize + " at " + at);
            AuditFailure.require(chunkSize >= 16, c, "node size " + chunkSize + " at " + at);
            Bounded node = doc.slice(at, chunkSize);
            long line = node.u32(at + 8);
            String comment = use(pool, uses, node.u32(at + 12), c);
            long ext = at + 16;
            if (type != END_NAMESPACE) closeRun(namespaces, c);
            switch (type) {
                case START_NAMESPACE, END_NAMESPACE -> {
                    AuditFailure.require(chunkSize == 24, c, "namespace node size " + chunkSize);
                    String prefix = use(pool, uses, node.u32(ext), c);
                    String uri = use(pool, uses, node.u32(ext + 4), c);
                    if (type == START_NAMESPACE) {
                        namespaces.add(new String[] {prefix, uri, null});
                    } else {
                        // A run of consecutive end-namespace events must close exactly the namespaces opened
                        // last, as a set: the pinned ARSCLib writer emits them in opening order, not reversed.
                        int match = -1;
                        for (int i = namespaces.size() - 1; i >= 0 && match < 0; i--) {
                            String[] open = namespaces.get(i);
                            if (open[2] == null && eq(open[0], prefix) && eq(open[1], uri)) match = i;
                        }
                        AuditFailure.require(match >= 0, c, "unbalanced namespace " + uri);
                        namespaces.get(match)[2] = "closed";
                    }
                    nodes.add(new Node(type, line, comment, prefix, uri, null, null, null, 0, 0, 0, null, 0, 0));
                }
                case START_ELEMENT -> {
                    String ns = use(pool, uses, node.u32(ext), c);
                    String name = use(pool, uses, node.u32(ext + 4), c);
                    AuditFailure.require(name != null, c, "element without name");
                    int attributeStart = node.u16(ext + 8);
                    int attributeSize = node.u16(ext + 10);
                    int attributeCount = node.u16(ext + 12);
                    int idIndex = node.u16(ext + 14);
                    int classIndex = node.u16(ext + 16);
                    int styleIndex = node.u16(ext + 18);
                    AuditFailure.require(attributeStart == 20 && attributeSize == 20, c, "attribute layout of " + name);
                    AuditFailure.require(16 + 20 + attributeCount * 20L == chunkSize, c, "element size of " + name);
                    AuditFailure.require(idIndex <= attributeCount && classIndex <= attributeCount
                            && styleIndex <= attributeCount, c, "special attribute index of " + name);
                    stack.add(name);
                    String path = String.join("/", stack);
                    List<Attribute> attrs = new ArrayList<>();
                    for (int i = 0; i < attributeCount; i++) {
                        long a = ext + 20 + i * 20L;
                        String ans = use(pool, uses, node.u32(a), c);
                        long nameRef = node.u32(a + 4);
                        String aname = use(pool, uses, nameRef, c);
                        AuditFailure.require(aname != null, c, "attribute without name in " + path);
                        long id = nameRef < map.size() ? map.get((int) nameRef).id : 0;
                        long rawRef = node.u32(a + 8);
                        String raw = use(pool, uses, rawRef, c);
                        int valueSize = node.u16(a + 12);
                        AuditFailure.require(valueSize == 8 && node.u8(a + 14) == 0, c, "Res_value header in " + path);
                        int dataType = node.u8(a + 15);
                        long data = node.u32(a + 16);
                        String string = null;
                        if (dataType == TYPE_STRING) {
                            string = use(pool, uses, data, c);
                            AuditFailure.require(string != null, c, "string value without string in " + path);
                            // Where both exist, the raw value and the typed string are the same pool entry.
                            AuditFailure.require(raw == null || rawRef == data, c,
                                    "raw/typed string disagree in " + path + " " + aname);
                        }
                        attrs.add(new Attribute(ans, aname, id, raw, dataType, data, string));
                    }
                    nodes.add(new Node(type, line, comment, null, ns, name, path, List.copyOf(attrs), idIndex,
                            classIndex, styleIndex, null, 0, 0));
                }
                case END_ELEMENT -> {
                    AuditFailure.require(chunkSize == 24, c, "end-element size " + chunkSize);
                    String ns = use(pool, uses, node.u32(ext), c);
                    String name = use(pool, uses, node.u32(ext + 4), c);
                    AuditFailure.require(!stack.isEmpty() && stack.get(stack.size() - 1).equals(name), c,
                            "end-element " + name + " does not close " + stack);
                    String path = String.join("/", stack);
                    stack.remove(stack.size() - 1);
                    nodes.add(new Node(type, line, comment, null, ns, name, path, null, 0, 0, 0, null, 0, 0));
                }
                case CDATA -> {
                    AuditFailure.require(chunkSize == 28, c, "cdata size " + chunkSize);
                    String text = use(pool, uses, node.u32(ext), c);
                    // typedData is a Res_value of size 8, or all zeros (size 0, TYPE_NULL), as three res/8G.xml texts hold it.
                    AuditFailure.require(node.u8(ext + 6) == 0 && (node.u16(ext + 4) == 8 || (node.u16(ext + 4) == 0
                            && node.u8(ext + 7) == 0 && node.u32(ext + 8) == 0)), c, "cdata Res_value");
                    nodes.add(new Node(type, line, comment, null, null, null, String.join("/", stack), null, 0, 0, 0,
                            text, node.u8(ext + 7), node.u32(ext + 8)));
                }
                default -> throw new AuditFailure(c, "unknown chunk type " + Integer.toHexString(type) + " at " + at);
            }
            at += chunkSize;
        }
        AuditFailure.require(at == size, c, "chunks overrun the document");
        closeRun(namespaces, c);
        AuditFailure.require(stack.isEmpty() && namespaces.isEmpty(), c, "unclosed elements or namespaces");
        return new BinaryXml(document, pool, List.copyOf(map), List.copyOf(nodes), uses);
    }

    /** The string at {@code ref} (null for the no-index reference), counted as a use of its slot. */
    private static String use(StringPool pool, int[] uses, long ref, String c) {
        String value = pool.at(ref, c);
        if (value != null) uses[(int) ref]++;
        return value;
    }

    static boolean eq(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    /** Ends a run of end-namespace events: the closed namespaces must be the topmost open ones. */
    private static void closeRun(List<String[]> namespaces, String c) {
        while (!namespaces.isEmpty() && namespaces.get(namespaces.size() - 1)[2] != null) namespaces.remove(namespaces.size() - 1);
        for (String[] open : namespaces) AuditFailure.require(open[2] == null, c, "unbalanced namespace " + open[1]);
    }
}
