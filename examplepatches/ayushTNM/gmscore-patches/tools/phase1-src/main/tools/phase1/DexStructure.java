package tools.phase1;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import tools.phase1.Phase1DexVerifier.Failure;

/**
 * The raw structure of one DEX image, checked from its bytes before dexlib2 parses it, which resolves
 * lazily and does not check every record it never reads. Every section the header and the map list name,
 * every item offset and every index the format defines is bounded: string, type, proto, field, method,
 * call site and method handle ids, class defs, class data, code items with their tries and handlers, debug
 * info, annotation directories, sets and items, type lists and encoded values. A definition must belong to
 * its class: the class_idx of the field_id or method_id of each defined or annotated member is the class
 * that defines it. The id tables must be sorted and unique as the format requires. The count of each
 * variable-size map item, times the minimum encoded size of its type, fits before the next map item.
 *
 * <p>Stated limits (CONTRACT, JVM execution and errors), not checked: reconciling data map counts or start
 * offsets with the records actually reached, membership of a data offset in its own type's section, overlap
 * between variable-size items, hiddenapi_class_data contents, wide pairs in debug info, register types, type
 * flow and ART class or method verification.
 */
final class DexStructure {
    private static final int HEADER_SIZE = 0x70;
    private static final int NO_INDEX = -1;
    private static final int ACC_PRIVATE = 0x2;
    private static final int ACC_STATIC = 0x8;
    private static final int ACC_NATIVE = 0x100;
    private static final int ACC_ABSTRACT = 0x400;
    private static final int ACC_CONSTRUCTOR = 0x10000;
    private static final int MAX_VALUE_DEPTH = 64;

    private final Map<Integer, Set<Integer>> handlerTargets = new HashMap<>();
    private final byte[] b;
    private final int length;
    private int dataStart;
    private int dataEnd;

    private int stringCount;
    private int typeCount;
    private int protoCount;
    private int fieldCount;
    private int methodCount;
    private int callSiteCount;
    private int methodHandleCount;
    private int stringIdsOff;
    private int typeIdsOff;
    private int protoIdsOff;
    private int fieldIdsOff;
    private int methodIdsOff;
    private int classDefsOff;
    private int classDefCount;
    private int callSiteIdsOff;
    private int methodHandlesOff;

    private String[] strings;
    private String[] types;

    private DexStructure(byte[] bytes) {
        this.b = bytes;
        this.length = bytes.length;
    }

    /** Returns all encoded handler targets by code_item offset for instruction-boundary validation. */
    static Map<Integer, Set<Integer>> check(byte[] bytes) {
        DexStructure structure = new DexStructure(bytes);
        structure.run();
        return structure.handlerTargets;
    }

    private void run() {
        header();
        map();
        strings();
        typeIds();
        protoIds();
        fieldIds();
        methodIds();
        methodHandles();
        callSites();
        classDefs();
    }

    // Header and map list.

    private void header() {
        if (u32(0x2c) != 0 || u32(0x30) != 0) throw new Failure("Link section present");
        stringCount = count(0x38);
        stringIdsOff = section(0x38, 4, "string_ids");
        typeCount = count(0x40);
        typeIdsOff = section(0x40, 4, "type_ids");
        protoCount = count(0x48);
        protoIdsOff = section(0x48, 12, "proto_ids");
        fieldCount = count(0x50);
        fieldIdsOff = section(0x50, 8, "field_ids");
        methodCount = count(0x58);
        methodIdsOff = section(0x58, 8, "method_ids");
        classDefCount = count(0x60);
        classDefsOff = section(0x60, 32, "class_defs");
        if (typeCount > 0x10000 || protoCount > 0x10000) throw new Failure("Too many type or proto ids");
        long dataSize = Integer.toUnsignedLong(u32(0x68));
        long dataOff = Integer.toUnsignedLong(u32(0x6c));
        if (dataOff < HEADER_SIZE || dataOff + dataSize > length) throw new Failure("data section out of bounds");
        dataStart = (int) dataOff;
        dataEnd = (int) (dataOff + dataSize);
    }

    private int count(int at) {
        long count = Integer.toUnsignedLong(u32(at));
        if (count > Integer.MAX_VALUE / 32) throw new Failure("Section size out of bounds");
        return (int) count;
    }

    /** The offset of an id section of the header, bounded and aligned. */
    private int section(int at, int itemSize, String name) {
        long size = Integer.toUnsignedLong(u32(at));
        long off = Integer.toUnsignedLong(u32(at + 4));
        if (size == 0) {
            if (off != 0) throw new Failure(name + " offset without items");
            return 0;
        }
        if (off < HEADER_SIZE || off % 4 != 0 || off + size * itemSize > length) throw new Failure(name + " section out of bounds");
        return (int) off;
    }

    private void map() {
        int mapOff = u32(0x34);
        if (mapOff % 4 != 0 || !inData(mapOff)) throw new Failure("map_list out of bounds");
        int items = u32(mapOff);
        if (items <= 0 || (long) mapOff + 4 + 12L * items > dataEnd) throw new Failure("map_list out of bounds");
        java.util.Set<Integer> seen = new java.util.HashSet<>();
        long previous = -1;
        int[][] entries = new int[items][];
        for (int i = 0; i < items; i++) {
            int at = mapOff + 4 + 12 * i;
            int type = u16(at);
            int size = u32(at + 4);
            int off = u32(at + 8);
            if (!seen.add(type)) throw new Failure("Duplicate map item type");
            if (size <= 0) throw new Failure("Empty map item");
            if (Integer.toUnsignedLong(off) <= previous) throw new Failure("Map items out of order");
            previous = Integer.toUnsignedLong(off);
            entries[i] = new int[] {type, size, off};
        }
        for (int i = 0; i < items; i++) {
            int type = entries[i][0];
            int size = entries[i][1];
            int off = entries[i][2];
            long next = i + 1 < items ? Integer.toUnsignedLong(entries[i + 1][2]) : length;
            int fixed = switch (type) {
                case 0x0000 -> HEADER_SIZE;
                case 0x0001, 0x0002, 0x0007 -> 4;
                case 0x0004, 0x0005, 0x0008 -> 8;
                case 0x0003 -> 12;
                case 0x0006 -> 32;
                case 0x1000 -> 4 + 12 * items;
                case 0x1001, 0x1002, 0x1003, 0x2000, 0x2001, 0x2002, 0x2003, 0x2004, 0x2005, 0x2006, 0xf000 -> 0;
                default -> throw new Failure("Unknown map item type");
            };
            if (fixed > 0 && Integer.toUnsignedLong(off) + (long) fixed * (type == 0x1000 ? 1 : size) > next) {
                throw new Failure("Map item overlaps the next");
            }
            // A variable-size item: its count of minimum encodings fits before the next item or the end of data.
            int minimum = switch (type) {
                case 0x2002 -> 2;
                case 0x1001, 0x1002, 0x1003, 0x2000, 0xf000 -> 4;
                case 0x2001, 0x2006 -> 16;
                case 0x2003, 0x2004 -> 3;
                case 0x2005 -> 1;
                default -> 0;
            };
            long space = (i + 1 < items ? next : Integer.toUnsignedLong(dataEnd)) - Integer.toUnsignedLong(off);
            if (minimum > 0 && (long) minimum * size > space) throw new Failure("map_list item count exceeds its space");
            switch (type) {
                case 0x0000 -> {
                    if (off != 0 || size != 1) throw new Failure("Bad header map item");
                }
                case 0x0001 -> mapped(size, off, stringCount, stringIdsOff);
                case 0x0002 -> mapped(size, off, typeCount, typeIdsOff);
                case 0x0003 -> mapped(size, off, protoCount, protoIdsOff);
                case 0x0004 -> mapped(size, off, fieldCount, fieldIdsOff);
                case 0x0005 -> mapped(size, off, methodCount, methodIdsOff);
                case 0x0006 -> mapped(size, off, classDefCount, classDefsOff);
                case 0x0007 -> {
                    if (off % 4 != 0 || off < HEADER_SIZE || (long) off + 4L * size > length) throw new Failure("call_site_ids out of bounds");
                    callSiteCount = size;
                    callSiteIdsOff = off;
                }
                case 0x0008 -> {
                    if (off % 4 != 0 || off < HEADER_SIZE || (long) off + 8L * size > length) throw new Failure("method_handles out of bounds");
                    methodHandleCount = size;
                    methodHandlesOff = off;
                }
                case 0x1000 -> {
                    if (off != mapOff || size != 1) throw new Failure("Bad map_list map item");
                }
                default -> {
                    if (!inData(off)) throw new Failure("Data map item outside the data section");
                }
            }
        }
        for (int[] required : new int[][] {{0x0000, 1}, {0x1000, 1}, {0x0001, stringCount}, {0x0002, typeCount}, {0x0003, protoCount},
                {0x0004, fieldCount}, {0x0005, methodCount}, {0x0006, classDefCount}}) {
            if (required[1] > 0 && !seen.contains(required[0])) throw new Failure("Section missing from the map");
        }
    }

    private static void mapped(int size, int off, int headerSize, int headerOff) {
        if (size != headerSize || off != headerOff) throw new Failure("Map item differs from the header");
    }

    // Id tables.

    private void strings() {
        strings = new String[stringCount];
        for (int i = 0; i < stringCount; i++) {
            int off = u32(stringIdsOff + 4 * i);
            if (!inData(off)) throw new Failure("string_data out of bounds");
            strings[i] = mutf8(off);
            if (i > 0 && strings[i - 1].compareTo(strings[i]) >= 0) throw new Failure("string_ids not sorted and unique");
        }
    }

    private String mutf8(int off) {
        Cursor c = new Cursor(off);
        long size = c.uleb();
        StringBuilder text = new StringBuilder();
        while (true) {
            int first = c.u8();
            if (first == 0) break;
            if ((first & 0x80) == 0) {
                text.append((char) first);
            } else if ((first & 0xe0) == 0xc0) {
                text.append((char) ((first & 0x1f) << 6 | continuation(c)));
            } else if ((first & 0xf0) == 0xe0) {
                int second = continuation(c);
                text.append((char) ((first & 0x0f) << 12 | second << 6 | continuation(c)));
            } else {
                throw new Failure("Bad MUTF-8 string");
            }
        }
        if (text.length() != size) throw new Failure("String length differs from its data");
        return text.toString();
    }

    private static int continuation(Cursor c) {
        int next = c.u8();
        if ((next & 0xc0) != 0x80) throw new Failure("Bad MUTF-8 string");
        return next & 0x3f;
    }

    private void typeIds() {
        types = new String[typeCount];
        int previous = -1;
        for (int i = 0; i < typeCount; i++) {
            int descriptor = u32(typeIdsOff + 4 * i);
            string(descriptor, "type_id descriptor");
            if (descriptor <= previous) throw new Failure("type_ids not sorted and unique");
            previous = descriptor;
            types[i] = strings[descriptor];
            descriptor(types[i]);
        }
    }

    private void protoIds() {
        long previous = -1;
        int[] previousParameters = null;
        for (int i = 0; i < protoCount; i++) {
            int at = protoIdsOff + 12 * i;
            String shorty = strings[string(u32(at), "proto_id shorty")];
            int returnType = type(u32(at + 4), "proto_id return type");
            int[] parameters = typeList(u32(at + 8), "proto_id parameters");
            if (shorty.length() != parameters.length + 1 || shorty.charAt(0) != shorty(types[returnType])) {
                throw new Failure("proto_id shorty differs from its types");
            }
            for (int p = 0; p < parameters.length; p++) {
                if (types[parameters[p]].equals("V") || shorty.charAt(p + 1) != shorty(types[parameters[p]])) {
                    throw new Failure("proto_id shorty differs from its types");
                }
            }
            if (returnType < previous || returnType == previous && compare(previousParameters, parameters) >= 0) {
                throw new Failure("proto_ids not sorted and unique");
            }
            previous = returnType;
            previousParameters = parameters;
        }
    }

    private static int compare(int[] a, int[] b) {
        for (int i = 0; i < Math.min(a.length, b.length); i++) if (a[i] != b[i]) return Integer.compare(a[i], b[i]);
        return Integer.compare(a.length, b.length);
    }

    private static char shorty(String descriptor) {
        char first = descriptor.charAt(0);
        return first == '[' ? 'L' : first;
    }

    private void fieldIds() {
        int[] previous = null;
        for (int i = 0; i < fieldCount; i++) {
            int at = fieldIdsOff + 8 * i;
            int owner = type(u16(at), "field_id class");
            int type = type(u16(at + 2), "field_id type");
            int name = string(u32(at + 4), "field_id name");
            if (types[owner].charAt(0) != 'L' || types[type].equals("V")) throw new Failure("field_id with a bad class or type");
            int[] key = {owner, name, type};
            if (previous != null && compare(previous, key) >= 0) throw new Failure("field_ids not sorted and unique");
            previous = key;
        }
    }

    private void methodIds() {
        int[] previous = null;
        for (int i = 0; i < methodCount; i++) {
            int at = methodIdsOff + 8 * i;
            int owner = type(u16(at), "method_id class");
            int proto = proto(u16(at + 2), "method_id proto");
            int name = string(u32(at + 4), "method_id name");
            if (types[owner].charAt(0) != 'L' && types[owner].charAt(0) != '[') throw new Failure("method_id with a bad class");
            int[] key = {owner, name, proto};
            if (previous != null && compare(previous, key) >= 0) throw new Failure("method_ids not sorted and unique");
            previous = key;
        }
    }

    private void methodHandles() {
        for (int i = 0; i < methodHandleCount; i++) {
            int at = methodHandlesOff + 8 * i;
            int kind = u16(at);
            int member = u16(at + 4);
            if (kind > 8) throw new Failure("Bad method handle type");
            if (kind <= 3) field(member, "method handle field"); else method(member, "method handle method");
        }
    }

    private void callSites() {
        for (int i = 0; i < callSiteCount; i++) {
            int off = u32(callSiteIdsOff + 4 * i);
            if (!inData(off)) throw new Failure("call_site out of bounds");
            Cursor c = new Cursor(off);
            long size = c.uleb();
            if (size < 3) throw new Failure("Call site with fewer than three values");
            int[] required = {0x16, 0x17, 0x15};
            for (int value = 0; value < size; value++) {
                if (value < 3 && (b[c.at] & 0x1f) != required[value]) throw new Failure("Call site with bad leading values");
                value(c, 0);
            }
        }
    }

    // Class definitions and what they point to.

    private void classDefs() {
        for (int i = 0; i < classDefCount; i++) {
            int at = classDefsOff + 32 * i;
            int owner = type(u32(at), "class_def class");
            if (types[owner].charAt(0) != 'L') throw new Failure("class_def of a non-class type");
            int superclass = u32(at + 8);
            if (superclass != NO_INDEX && types[type(superclass, "class_def superclass")].charAt(0) != 'L') throw new Failure("Bad superclass");
            for (int type : typeList(u32(at + 12), "class_def interfaces")) {
                if (types[type].charAt(0) != 'L') throw new Failure("Bad interface");
            }
            int sourceFile = u32(at + 16);
            if (sourceFile != NO_INDEX) string(sourceFile, "class_def source file");
            int annotations = u32(at + 20);
            if (annotations != 0) annotationsDirectory(annotations, owner);
            int classData = u32(at + 24);
            int staticFields = classData == 0 ? 0 : classData(classData, owner);
            int staticValues = u32(at + 28);
            if (staticValues != 0) {
                if (!inData(staticValues)) throw new Failure("static values out of bounds");
                Cursor c = new Cursor(staticValues);
                if (encodedArray(c, 0) > staticFields) throw new Failure("More static values than static fields");
            }
        }
    }

    /** @return The number of static fields. */
    private int classData(int off, int owner) {
        if (!inData(off)) throw new Failure("class_data out of bounds");
        Cursor c = new Cursor(off);
        int staticFields = size(c);
        int instanceFields = size(c);
        int directMethods = size(c);
        int virtualMethods = size(c);
        java.util.Set<Integer> fields = new java.util.HashSet<>();
        java.util.Set<Integer> methods = new java.util.HashSet<>();
        members(c, staticFields, owner, true, true, fields);
        members(c, instanceFields, owner, true, false, fields);
        members(c, directMethods, owner, false, true, methods);
        members(c, virtualMethods, owner, false, false, methods);
        return staticFields;
    }

    private static int size(Cursor c) {
        long size = c.uleb();
        if (size > 0x10000) throw new Failure("class_data list too long");
        return (int) size;
    }

    /** One list of class_data: each member is an id of this class, in ascending order. */
    private void members(Cursor c, int count, int owner, boolean fields, boolean first, java.util.Set<Integer> defined) {
        long index = 0;
        for (int i = 0; i < count; i++) {
            long diff = c.uleb();
            if (i > 0 && diff == 0) throw new Failure("class_data members not sorted and unique");
            index += diff;
            int flags = (int) c.uleb();
            if (fields) {
                int field = field(index, "class_data field");
                if (!defined.add(field)) throw new Failure("Member defined twice");
                if (u16(fieldIdsOff + 8 * field) != owner) throw new Failure("Field defined by another class");
                if (((flags & ACC_STATIC) != 0) != first) throw new Failure("Static flag differs from the field list");
            } else {
                int method = method(index, "class_data method");
                if (!defined.add(method)) throw new Failure("Member defined twice");
                if (u16(methodIdsOff + 8 * method) != owner) throw new Failure("Method defined by another class");
                boolean direct = (flags & (ACC_STATIC | ACC_PRIVATE | ACC_CONSTRUCTOR)) != 0;
                if (direct != first) throw new Failure("Method in the wrong method list");
                long code = c.uleb();
                boolean bodiless = (flags & (ACC_ABSTRACT | ACC_NATIVE)) != 0;
                if (bodiless != (code == 0)) throw new Failure("Code presence differs from the access flags");
                if (code != 0) codeItem(code, method, (flags & ACC_STATIC) != 0);
            }
        }
    }

    private void codeItem(long offset, int method, boolean isStatic) {
        if (offset % 4 != 0 || offset > Integer.MAX_VALUE || !inData((int) offset)) throw new Failure("code_item out of bounds");
        int off = (int) offset;
        int registers = u16(off);
        int ins = u16(off + 2);
        int tries = u16(off + 6);
        int debug = u32(off + 8);
        long units = Integer.toUnsignedLong(u32(off + 12));
        long end = off + 16L + 2 * units;
        if (units == 0 || end > dataEnd) throw new Failure("code_item instructions out of bounds");
        if (ins > registers || ins != parameterWords(method) + (isStatic ? 0 : 1)) throw new Failure("code_item ins_size differs from the method");
        if (debug != 0) debugInfo(debug, registers);
        if (tries == 0) return;
        int at = (int) (end % 4 == 0 ? end : end + 2);
        if ((long) at + 8L * tries > dataEnd) throw new Failure("code_item tries out of bounds");
        int handlers = at + 8 * tries;
        Cursor c = new Cursor(handlers);
        long lists = c.uleb();
        if (lists == 0 || lists > 0x10000) throw new Failure("Bad catch handler list");
        Set<Integer> starts = new HashSet<>();
        Set<Integer> targets = handlerTargets.computeIfAbsent(off, ignored -> new HashSet<>());
        for (long list = 0; list < lists; list++) {
            starts.add(c.at - handlers);
            long size = c.sleb();
            if (Math.abs(size) > 0x10000) throw new Failure("Bad catch handler list");
            for (long h = 0; h < Math.abs(size); h++) {
                type(c.uleb(), "catch type");
                targets.add(handlerTarget(c, units));
            }
            if (size <= 0) targets.add(handlerTarget(c, units));
        }
        long previousEnd = 0;
        for (int i = 0; i < tries; i++) {
            long start = Integer.toUnsignedLong(u32(at + 8 * i));
            int count = u16(at + 8 * i + 4);
            int handler = u16(at + 8 * i + 6);
            if (start < previousEnd || count == 0 || start + count > units) throw new Failure("Bad try item");
            if (!starts.contains(handler)) throw new Failure("Try item without its handler");
            previousEnd = start + count;
        }
    }

    private static int handlerTarget(Cursor c, long units) {
        long target = c.uleb();
        if (target >= units) throw new Failure("Catch handler outside the code");
        return (int) target;
    }

    private int parameterWords(int method) {
        int proto = u16(methodIdsOff + 8 * method + 2);
        int words = 0;
        for (int type : typeList(u32(protoIdsOff + 12 * proto + 8), "proto_id parameters")) {
            String descriptor = types[type];
            words += descriptor.equals("J") || descriptor.equals("D") ? 2 : 1;
        }
        return words;
    }

    private void debugInfo(int off, int registers) {
        if (!inData(off)) throw new Failure("debug_info out of bounds");
        Cursor c = new Cursor(off);
        c.uleb();
        long parameters = c.uleb();
        if (parameters > 0x10000) throw new Failure("Bad debug_info");
        for (long i = 0; i < parameters; i++) optionalString(c.uleb() - 1, "debug parameter name");
        while (true) {
            int opcode = c.u8();
            switch (opcode) {
                case 0x00 -> {
                    return;
                }
                case 0x01 -> c.uleb();
                case 0x02 -> c.sleb();
                case 0x03, 0x04 -> {
                    debugRegister(c.uleb(), registers);
                    optionalString(c.uleb() - 1, "debug local name");
                    long type = c.uleb() - 1;
                    if (type != NO_INDEX) type(type, "debug local type");
                    if (opcode == 0x04) optionalString(c.uleb() - 1, "debug local signature");
                }
                case 0x05, 0x06 -> debugRegister(c.uleb(), registers);
                case 0x09 -> optionalString(c.uleb() - 1, "debug source file");
                default -> {
                    // 0x07, 0x08 and the special opcodes have no operands.
                }
            }
        }
    }

    private static void debugRegister(long register, int registers) {
        if (register >= registers) throw new Failure("Debug register out of range");
    }

    private void annotationsDirectory(int off, int owner) {
        if (off % 4 != 0 || !inData(off)) throw new Failure("annotations_directory out of bounds");
        int classAnnotations = u32(off);
        int fields = u32(off + 4);
        int methods = u32(off + 8);
        int parameters = u32(off + 12);
        if (fields < 0 || methods < 0 || parameters < 0 || (long) off + 16 + 8L * ((long) fields + methods + parameters) > dataEnd) {
            throw new Failure("annotations_directory out of bounds");
        }
        if (classAnnotations != 0) annotationSet(classAnnotations);
        int at = off + 16;
        long previous = -1;
        for (int i = 0; i < fields; i++, at += 8) {
            int field = field(u32(at), "annotated field");
            if (u16(fieldIdsOff + 8 * field) != owner) throw new Failure("Annotated field of another class");
            if (field <= previous) throw new Failure("Annotated fields not sorted and unique");
            previous = field;
            annotationSet(u32(at + 4));
        }
        previous = -1;
        for (int i = 0; i < methods; i++, at += 8) {
            int method = method(u32(at), "annotated method");
            if (u16(methodIdsOff + 8 * method) != owner) throw new Failure("Annotated method of another class");
            if (method <= previous) throw new Failure("Annotated methods not sorted and unique");
            previous = method;
            annotationSet(u32(at + 4));
        }
        previous = -1;
        for (int i = 0; i < parameters; i++, at += 8) {
            int method = method(u32(at), "annotated parameters");
            if (u16(methodIdsOff + 8 * method) != owner) throw new Failure("Annotated parameters of another class");
            if (method <= previous) throw new Failure("Annotated parameters not sorted and unique");
            previous = method;
            int list = u32(at + 4);
            if (list % 4 != 0 || !inData(list)) throw new Failure("annotation_set_ref_list out of bounds");
            int size = u32(list);
            if (size < 0 || (long) list + 4 + 4L * size > dataEnd) throw new Failure("annotation_set_ref_list out of bounds");
            for (int p = 0; p < size; p++) {
                int set = u32(list + 4 + 4 * p);
                if (set != 0) annotationSet(set);
            }
        }
    }

    private void annotationSet(int off) {
        if (off % 4 != 0 || !inData(off)) throw new Failure("annotation_set out of bounds");
        int size = u32(off);
        if (size < 0 || (long) off + 4 + 4L * size > dataEnd) throw new Failure("annotation_set out of bounds");
        long previous = -1;
        for (int i = 0; i < size; i++) {
            int item = u32(off + 4 + 4 * i);
            if (!inData(item)) throw new Failure("annotation_item out of bounds");
            if (u8(item) > 2) throw new Failure("Bad annotation visibility");
            Cursor c = new Cursor(item + 1);
            int type = encodedAnnotation(c, 0);
            if (type <= previous) throw new Failure("annotation_set not sorted and unique");
            previous = type;
        }
    }

    /** @return The type of the annotation. */
    private int encodedAnnotation(Cursor c, int depth) {
        int type = type(c.uleb(), "annotation type");
        long size = c.uleb();
        if (size > 0x10000) throw new Failure("Bad encoded annotation");
        long previous = -1;
        for (long i = 0; i < size; i++) {
            int name = string(c.uleb(), "annotation element name");
            if (name <= previous) throw new Failure("Annotation elements not sorted and unique");
            previous = name;
            value(c, depth + 1);
        }
        return type;
    }

    /** @return The number of values. */
    private int encodedArray(Cursor c, int depth) {
        long size = c.uleb();
        if (size > 0x100000) throw new Failure("Bad encoded array");
        for (long i = 0; i < size; i++) value(c, depth + 1);
        return (int) size;
    }

    private void value(Cursor c, int depth) {
        if (depth > MAX_VALUE_DEPTH) throw new Failure("Encoded value nested too deep");
        int header = c.u8();
        int kind = header & 0x1f;
        int arg = header >>> 5;
        switch (kind) {
            case 0x00 -> fixed(c, arg, 0);
            case 0x02, 0x03 -> fixed(c, arg, 1);
            case 0x04, 0x10 -> fixed(c, arg, 3);
            case 0x06, 0x11 -> fixed(c, arg, 7);
            case 0x15 -> proto(index(c, arg), "encoded method type");
            case 0x16 -> {
                if (index(c, arg) >= methodHandleCount) throw new Failure("encoded method handle out of range");
            }
            case 0x17 -> string(index(c, arg), "encoded string");
            case 0x18 -> type(index(c, arg), "encoded type");
            case 0x19, 0x1b -> field(index(c, arg), "encoded field");
            case 0x1a -> method(index(c, arg), "encoded method");
            case 0x1c -> {
                if (arg != 0) throw new Failure("Bad encoded value");
                encodedArray(c, depth);
            }
            case 0x1d -> {
                if (arg != 0) throw new Failure("Bad encoded value");
                encodedAnnotation(c, depth);
            }
            case 0x1e -> {
                if (arg != 0) throw new Failure("Bad encoded value");
            }
            case 0x1f -> {
                if (arg > 1) throw new Failure("Bad encoded value");
            }
            default -> throw new Failure("Bad encoded value type");
        }
    }

    private static void fixed(Cursor c, int arg, int maxArg) {
        if (arg > maxArg) throw new Failure("Bad encoded value");
        for (int i = 0; i <= arg; i++) c.u8();
    }

    private static long index(Cursor c, int arg) {
        if (arg > 3) throw new Failure("Bad encoded value");
        long value = 0;
        for (int i = 0; i <= arg; i++) value |= (long) c.u8() << (8 * i);
        return value;
    }

    private int[] typeList(int off, String what) {
        if (off == 0) return new int[0];
        if (off % 4 != 0 || !inData(off)) throw new Failure(what + " type_list out of bounds");
        int size = u32(off);
        if (size <= 0 || (long) off + 4 + 2L * size > dataEnd) throw new Failure(what + " type_list out of bounds");
        int[] list = new int[size];
        for (int i = 0; i < size; i++) list[i] = type(u16(off + 4 + 2 * i), what);
        return list;
    }

    // Index bounds.

    private int string(long index, String what) {
        return bounded(index, stringCount, what);
    }

    private void optionalString(long index, String what) {
        if (index != NO_INDEX) string(index, what);
    }

    private int type(long index, String what) {
        return bounded(index, typeCount, what);
    }

    private int proto(long index, String what) {
        return bounded(index, protoCount, what);
    }

    private int field(long index, String what) {
        return bounded(index, fieldCount, what);
    }

    private int method(long index, String what) {
        return bounded(index, methodCount, what);
    }

    private static int bounded(long index, int count, String what) {
        long unsigned = index < 0 && index != NO_INDEX ? index & 0xffffffffL : index;
        if (unsigned < 0 || unsigned >= count) throw new Failure(what + " index out of range");
        return (int) unsigned;
    }

    /** A type descriptor: a primitive, a class or an array of either, at most 255 dimensions. */
    static void descriptor(String descriptor) {
        if (descriptor == null || descriptor.isEmpty()) throw new Failure("Empty type descriptor");
        int i = 0;
        while (i < descriptor.length() && descriptor.charAt(i) == '[') i++;
        if (i > 255) throw new Failure("Array type too deep");
        String base = descriptor.substring(i);
        boolean valid = base.length() == 1
                ? "VZBSCIJFD".contains(base) && !(i > 0 && base.equals("V"))
                : base.length() > 2 && base.charAt(0) == 'L' && base.endsWith(";") && base.indexOf(';') == base.length() - 1;
        if (!valid) throw new Failure("Bad type descriptor");
    }

    // Reads.

    private boolean inData(int off) {
        return off >= dataStart && off < dataEnd;
    }

    private int u8(int at) {
        if (at < 0 || at >= length) throw new Failure("Read past the end of the DEX");
        return b[at] & 0xff;
    }

    private int u16(int at) {
        return u8(at) | u8(at + 1) << 8;
    }

    private int u32(int at) {
        return u16(at) | u16(at + 2) << 16;
    }

    private final class Cursor {
        int at;

        Cursor(int at) {
            this.at = at;
        }

        int u8() {
            if (at >= dataEnd) throw new Failure("Read past the end of the data section");
            return DexStructure.this.u8(at++);
        }

        long uleb() {
            long value = 0;
            for (int i = 0; i < 5; i++) {
                int next = u8();
                value |= (long) (next & 0x7f) << (7 * i);
                if ((next & 0x80) == 0) {
                    if (value > 0xffffffffL) throw new Failure("Bad LEB128 value");
                    return value;
                }
            }
            throw new Failure("Bad LEB128 value");
        }

        long sleb() {
            long value = 0;
            int shift = 0;
            for (int i = 0; i < 5; i++) {
                int next = u8();
                value |= (long) (next & 0x7f) << shift;
                shift += 7;
                if ((next & 0x80) == 0) {
                    if ((next & 0x40) != 0 && shift < 64) value |= -1L << shift;
                    return (int) value;
                }
            }
            throw new Failure("Bad LEB128 value");
        }
    }
}
