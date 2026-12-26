package tools.audit;

import com.android.tools.smali.dexlib2.Format;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.ReferenceType;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedClassDef;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedField;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedMethod;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedMethodImplementation;
import com.android.tools.smali.dexlib2.dexbacked.instruction.DexBackedInstruction;
import com.android.tools.smali.dexlib2.dexbacked.reference.DexBackedMethodReference;
import com.android.tools.smali.dexlib2.iface.Annotation;
import com.android.tools.smali.dexlib2.iface.AnnotationElement;
import com.android.tools.smali.dexlib2.iface.ExceptionHandler;
import com.android.tools.smali.dexlib2.iface.Field;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.MethodImplementation;
import com.android.tools.smali.dexlib2.iface.MethodParameter;
import com.android.tools.smali.dexlib2.iface.TryBlock;
import com.android.tools.smali.dexlib2.iface.debug.DebugItem;
import com.android.tools.smali.dexlib2.iface.debug.EndLocal;
import com.android.tools.smali.dexlib2.iface.debug.LineNumber;
import com.android.tools.smali.dexlib2.iface.debug.RestartLocal;
import com.android.tools.smali.dexlib2.iface.debug.SetSourceFile;
import com.android.tools.smali.dexlib2.iface.debug.StartLocal;
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.DualReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.SwitchElement;
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload;
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.formats.ArrayPayload;
import com.android.tools.smali.dexlib2.iface.instruction.formats.UnknownInstruction;
import com.android.tools.smali.dexlib2.iface.reference.CallSiteReference;
import com.android.tools.smali.dexlib2.iface.reference.Reference;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;
import com.android.tools.smali.dexlib2.iface.value.AnnotationEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.ArrayEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.BooleanEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.ByteEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.CharEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.DoubleEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.EncodedValue;
import com.android.tools.smali.dexlib2.iface.value.EnumEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.FieldEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.FloatEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.IntEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.LongEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.MethodEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.MethodHandleEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.MethodTypeEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.NullEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.ShortEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.TypeEncodedValue;
import com.android.tools.smali.dexlib2.util.ReferenceUtil;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.IntUnaryOperator;
import java.util.zip.Adler32;

/**
 * One DEX file, read with dexlib2 after a bounded check of its header (magic and version, file and header
 * size, endian tag, Adler32 and SHA-1, no link section) and of its declared layout ({@link #sections}), then every
 * proto ({@link #protos}), class_def ({@link #classDefs}) and code item of every class ({@link #codeItems}) is
 * checked. Together these are the closed DEX format scope C1–C12 of CONTRACT *Independent audit and signing*
 * (ruling validation-1): C1 to C3 and the call_site_id offsets of C11 in {@link #sections}, C4 and C9 in
 * {@link #codeItems} and {@link #instructions}, C5 in {@link #read}, {@link #classDefs} (members), the normalizer and
 * DexAudit (a class defined in two DEX files of a set),
 * C6 in {@link #protos}, C7, C8, C10 and the rest of C11 in {@link #classDefs}. Each fails as dex/format and names its
 * item. Every walker reads a class's members through {@link #fields} and {@link #methods}, which skip no class_data
 * entry.
 *
 * <p>Each class normalizes on demand ({@link #normalize}), so a whole DEX is never held as tokens: members (Ledger v1 names {@code <class>}, {@code name(params)return},
 * {@code name:type}) hold tokens by locator. Instruction tokens show opcodes, registers, literals and resolved
 * references; branch, switch, try and debug positions are instruction indices, not code-unit offsets, so index
 * and offset changes normalize away while every other change shows. String literals at Ledger v1 physical
 * locators are recorded as occurrences with their kind.
 *
 * <p>Stated limits of the DEX format scope (CONTRACT *Independent audit and signing*, ruling validation-1), not
 * required and not to be raised as findings: (L1) unused 35c/45cc register nibbles, code_item padding, the odd
 * array-payload pad byte, unused map_item/method_handle fields; (L2) unreferenced ids, pool strings and data items;
 * (L3) sort order and uniqueness of string/proto/field/method ids, class_def order, order of annotation sets,
 * elements, try and data items (not annotations_directory entries, C10); (L4) data map count/offset
 * reconciliation, data-offset type membership, overlap of variable-size items, hiddenapi structure beyond decoded
 * flags, wide pairs in debug info; (L5) handler offsets not at handler starts, MUTF-8/utf16_size beyond the decoded
 * string, debug parameter names beyond the parameters; (L6) register types, type flow and ART verification. Each
 * limit cannot change a token, decodes identically for every reader, or is rejected by ART at install (G5 stop).
 *
 * <p>Limitation: a NOP a writer inserts or drops to align a switch or array payload (for example after a
 * const-string widens to const-string/jumbo) shifts the instruction indices after it, so the locators differ and
 * dex/diff fails. That fails closed; met on a real D output it is a stop for a ruling, never a local loosening.
 */
final class DexModel {
    static final List<String> PHYSICAL = List.of("annotation", "call-site", "const-string", "const-string/jumbo", "static-value");
    static final List<String> OBSERVED = List.of("constructed", "reflection");

    /** A string literal at a physical locator. */
    record Occurrence(String className, String member, String kind, String locator, String value) {
    }

    /** One normalized class: member → locator → token, and its string occurrences in traversal order. */
    record ClassModel(Map<String, Map<String, String>> members, List<Occurrence> occurrences) {
    }

    final String name;
    final DexBackedDexFile dex;
    final String version;
    final int methodCount;
    final int typeCount;
    /** Class descriptor → definition, in class_defs order. */
    final Map<String, DexBackedClassDef> classes;
    /** Type index of each class definition, in class_defs order. */
    final int[] classDefTypes;
    private Map<String, Integer> typeIndex;
    /** The raw bytes, for the checks that read a field dexlib2 replaces or skips ({@link #codeItems}). */
    private final Bounded raw;
    /** The data section {@code [dataOff, dataEnd)}, which {@link #sections} proved ends the file. */
    private final long dataOff;
    private final long dataEnd;

    private DexModel(String name, DexBackedDexFile dex, Map<String, DexBackedClassDef> classes, int[] classDefTypes, Bounded raw) {
        this.name = name;
        this.dex = dex;
        this.version = new String(raw.copy(4, 3), java.nio.charset.StandardCharsets.ISO_8859_1);
        this.methodCount = dex.getMethodSection().size();
        this.typeCount = dex.getTypeSection().size();
        this.classes = classes;
        this.classDefTypes = classDefTypes;
        this.raw = raw;
        this.dataOff = raw.u32(0x6C);
        this.dataEnd = dataOff + raw.u32(0x68);
    }

    private boolean inData(long offset) {
        return offset >= dataOff && offset < dataEnd;
    }

    static DexModel read(String name, byte[] bytes) {
        String c = "dex/format";
        AuditFailure.require(bytes.length >= 0x70, c, name + " shorter than a header");
        Bounded b = Bounded.of(bytes, c);
        String magic = new String(bytes, 0, 8, java.nio.charset.StandardCharsets.ISO_8859_1);
        AuditFailure.require(magic.matches("dex\n0[0-9]{2}\u0000"), c, name + " bad magic");
        int version = Integer.parseInt(magic.substring(4, 7));
        AuditFailure.require(version >= 35 && version <= 41, c, name + " unsupported DEX version " + version);
        AuditFailure.require(b.u32(32) == bytes.length, c, name + " file_size " + b.u32(32) + " but " + bytes.length + " bytes");
        AuditFailure.require(b.u32(36) == 0x70, c, name + " header_size");
        AuditFailure.require(b.u32(40) == 0x12345678L, c, name + " endian tag");
        AuditFailure.require(b.u32(44) == 0 && b.u32(48) == 0, c, name + " link section");
        Adler32 adler = new Adler32();
        adler.update(bytes, 12, bytes.length - 12);
        AuditFailure.require(adler.getValue() == b.u32(8), c, name + " Adler32 checksum");
        try {
            MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
            sha1.update(bytes, 32, bytes.length - 32);
            AuditFailure.require(Arrays.equals(sha1.digest(), b.copy(12, 20)), c, name + " SHA-1 signature");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
        sections(b, name, c);
        try {
            DexBackedDexFile dex = new DexBackedDexFile(Opcodes.forDexVersion(version), java.nio.ByteBuffer.wrap(bytes));
            Map<String, Integer> types = new HashMap<>();
            for (int i = 0; i < dex.getTypeSection().size(); i++) {
                AuditFailure.require(types.put(dex.getTypeSection().get(i), i) == null, c, name + " duplicate type id");
            }
            Map<String, DexBackedClassDef> classes = new LinkedHashMap<>();
            int[] defTypes = new int[dex.getClassSection().size()];
            for (int i = 0; i < defTypes.length; i++) {
                DexBackedClassDef def = dex.getClassSection().get(i);
                AuditFailure.require(classes.put(def.getType(), def) == null, c, name + " defines " + def.getType() + " twice");
                defTypes[i] = types.get(def.getType());
            }
            DexModel model = new DexModel(name, dex, classes, defTypes, b);
            model.typeIndex = types;
            model.protos();
            model.classDefs();
            model.codeItems();
            return model;
        } catch (AuditFailure failure) {
            throw failure;
        } catch (RuntimeException e) {
            throw new AuditFailure(c, name + " dexlib2 cannot read it: " + e);
        }
    }

    private static final long NO_INDEX = 0xFFFFFFFFL;
    /** Header field of each id section's size (its offset follows), and the size of one item. */
    private static final int[][] ID_SECTIONS = {{0x38, 4}, {0x40, 4}, {0x48, 12}, {0x50, 8}, {0x58, 8}, {0x60, 32}};
    private static final String[] ID_NAMES = {"string_ids", "type_ids", "proto_ids", "field_ids", "method_ids", "class_defs"};
    /**
     * Map item type → the size of one item, or the minimum encoded size (negative) of a variable-size item, from the
     * DEX format: header, the six id sections, call_site_id, method_handle, map_list (its own count of items is
     * checked separately), type_list, annotation_set_ref_list, annotation_set, class_data, code, string_data,
     * debug_info, annotation, encoded_array, annotations_directory, hiddenapi_class_data.
     */
    private static final Map<Integer, Integer> MAP_ITEMS = Map.ofEntries(Map.entry(0x0000, 0x70), Map.entry(0x0001, 4),
            Map.entry(0x0002, 4), Map.entry(0x0003, 12), Map.entry(0x0004, 8), Map.entry(0x0005, 8), Map.entry(0x0006, 32),
            Map.entry(0x0007, 4), Map.entry(0x0008, 8), Map.entry(0x1000, 4), Map.entry(0x1001, -4), Map.entry(0x1002, -4),
            Map.entry(0x1003, -4), Map.entry(0x2000, -4), Map.entry(0x2001, -16), Map.entry(0x2002, -2), Map.entry(0x2003, -3),
            Map.entry(0x2004, -3), Map.entry(0x2005, -1), Map.entry(0x2006, -16), Map.entry(0xF000, -4));

    /**
     * The declared layout, checked before dexlib2 reads anything: the six id sections are aligned, ordered, do not
     * overlap and end before the data section; the data section ends the file (there is no link section); the map
     * lies in the data section and lists the header, each id section exactly as the header declares it, and every
     * other item in ascending, non-overlapping order with room for its items; and every index and data offset that
     * an id item holds (string data, descriptors, prototypes, names, the class definitions' interfaces,
     * annotations, class data and static values) is in bounds: C1 to C3 of the DEX format scope. C11: every
     * call_site_id offset is in the data section. The rest of C6 to C11 needs dexlib2's reading of the strings and
     * class_data, and follows in {@link #protos}, {@link #classDefs} and {@link #codeItems}.
     */
    private static void sections(Bounded b, String name, String c) {
        long fileSize = b.length();
        long[] sizes = new long[ID_SECTIONS.length];
        long[] offsets = new long[ID_SECTIONS.length];
        long idsEnd = 0x70;
        long dataSize = b.u32(0x68);
        long dataOff = b.u32(0x6C);
        for (int i = 0; i < ID_SECTIONS.length; i++) {
            sizes[i] = b.u32(ID_SECTIONS[i][0]);
            offsets[i] = b.u32(ID_SECTIONS[i][0] + 4);
            String section = name + " " + ID_NAMES[i];
            if (sizes[i] == 0) {
                AuditFailure.require(offsets[i] == 0, c, section + " is empty at offset " + offsets[i]);
                continue;
            }
            AuditFailure.require(offsets[i] % 4 == 0 && offsets[i] >= idsEnd, c, section + " at " + offsets[i]
                    + " is unaligned or overlaps what precedes it (ends at " + idsEnd + ")");
            idsEnd = offsets[i] + sizes[i] * ID_SECTIONS[i][1];
            AuditFailure.require(idsEnd <= dataOff, c, section + " ends at " + idsEnd + ", past data_off " + dataOff);
        }
        AuditFailure.require(sizes[1] <= 0x10000 && sizes[2] <= 0x10000, c, name + " type_ids/proto_ids hold more than 65536 items");
        AuditFailure.require(dataOff % 4 == 0 && dataSize % 4 == 0 && dataOff >= idsEnd && dataOff + dataSize == fileSize, c,
                name + " data section " + dataOff + "+" + dataSize + " does not end the file (" + fileSize + " bytes)");
        long dataEnd = dataOff + dataSize;

        long mapOff = b.u32(0x34);
        AuditFailure.require(mapOff % 4 == 0 && mapOff >= dataOff && mapOff + 4 <= dataEnd, c, name + " map_off " + mapOff
                + " is not in the data section " + dataOff + ".." + dataEnd);
        long count = b.u32(mapOff);
        AuditFailure.require(mapOff + 4 + count * 12 <= dataEnd, c, name + " map list of " + count + " items overruns the data section");
        Map<Integer, long[]> items = new LinkedHashMap<>();
        long previous = -1;
        for (long i = 0; i < count; i++) {
            long at = mapOff + 4 + i * 12;
            int type = b.u16(at);
            long size = b.u32(at + 4);
            long offset = b.u32(at + 8);
            AuditFailure.require(MAP_ITEMS.containsKey(type), c, name + " map item type 0x" + Integer.toHexString(type));
            AuditFailure.require(items.put(type, new long[] {size, offset}) == null, c, name + " map lists type 0x"
                    + Integer.toHexString(type) + " twice");
            AuditFailure.require(offset > previous && size > 0, c, name + " map item 0x" + Integer.toHexString(type)
                    + " at " + offset + " is empty or not after the previous item");
            previous = offset;
        }
        long[] header = items.get(0x0000);
        AuditFailure.require(header != null && header[0] == 1 && header[1] == 0, c, name + " map does not list the header at 0");
        for (int i = 0; i < ID_SECTIONS.length; i++) {
            long[] item = items.get(i + 1);
            AuditFailure.require(sizes[i] == 0 ? item == null : item != null && item[0] == sizes[i] && item[1] == offsets[i], c,
                    name + " map item of " + ID_NAMES[i] + " is not the header's " + sizes[i] + " at " + offsets[i]);
        }
        long[] map = items.get(0x1000);
        AuditFailure.require(map != null && map[0] == 1 && map[1] == mapOff, c, name + " map does not list itself at map_off");
        List<Map.Entry<Integer, long[]>> ordered = new ArrayList<>(items.entrySet());
        for (int i = 0; i < ordered.size(); i++) {
            int type = ordered.get(i).getKey();
            long size = ordered.get(i).getValue()[0];
            long offset = ordered.get(i).getValue()[1];
            long next = i + 1 < ordered.size() ? ordered.get(i + 1).getValue()[1] : fileSize;
            String item = name + " map item 0x" + Integer.toHexString(type) + " (" + size + " at " + offset + ")";
            if (type >= 0x1000) {
                AuditFailure.require(offset >= dataOff && offset < dataEnd, c, item + " is outside the data section");
                next = Math.min(next, dataEnd);
            } else if (type == 0x0007 || type == 0x0008) {
                AuditFailure.require(offset % 4 == 0 && offset >= idsEnd, c, item + " overlaps the id sections");
            }
            int unit = MAP_ITEMS.get(type);
            long needed = type == 0x1000 ? 4 + 12 * count : size * Math.abs(unit);
            AuditFailure.require(needed <= next - offset, c, item + " needs " + needed + " bytes, " + (next - offset) + " before the next item");
        }

        // C11: every call_site_id's offset (dexlib2 reads one only when an instruction names it).
        long[] callSites = items.get(0x0007);
        for (long i = 0; callSites != null && i < callSites[0]; i++) {
            inData(b.u32(callSites[1] + 4 * i), dataOff, dataEnd, false, c, "C11 " + name + " call_site_id " + i);
        }

        // Every index and data offset held by an id item.
        long strings = sizes[0];
        long types = sizes[1];
        long protos = sizes[2];
        for (long i = 0; i < strings; i++) {
            inData(b.u32(offsets[0] + i * 4), dataOff, dataEnd, false, c, name + " string_id " + i + " data");
        }
        for (long i = 0; i < types; i++) {
            index(b.u32(offsets[1] + i * 4), strings, false, c, name + " type_id " + i + " descriptor");
        }
        for (long i = 0; i < protos; i++) {
            long at = offsets[2] + i * 12;
            index(b.u32(at), strings, false, c, name + " proto_id " + i + " shorty");
            index(b.u32(at + 4), types, false, c, name + " proto_id " + i + " return type");
            inData(b.u32(at + 8), dataOff, dataEnd, true, c, name + " proto_id " + i + " parameters");
        }
        for (long i = 0; i < sizes[3]; i++) {
            long at = offsets[3] + i * 8;
            index(b.u16(at), types, false, c, name + " field_id " + i + " class");
            index(b.u16(at + 2), types, false, c, name + " field_id " + i + " type");
            index(b.u32(at + 4), strings, false, c, name + " field_id " + i + " name");
        }
        for (long i = 0; i < sizes[4]; i++) {
            long at = offsets[4] + i * 8;
            index(b.u16(at), types, false, c, name + " method_id " + i + " class");
            index(b.u16(at + 2), protos, false, c, name + " method_id " + i + " prototype");
            index(b.u32(at + 4), strings, false, c, name + " method_id " + i + " name");
        }
        for (long i = 0; i < sizes[5]; i++) {
            long at = offsets[5] + i * 32;
            String def = name + " class_def " + i;
            index(b.u32(at), types, false, c, def + " class");
            index(b.u32(at + 8), types, true, c, def + " superclass");
            inData(b.u32(at + 12), dataOff, dataEnd, true, c, def + " interfaces");
            index(b.u32(at + 16), strings, true, c, def + " source file");
            inData(b.u32(at + 20), dataOff, dataEnd, true, c, def + " annotations");
            inData(b.u32(at + 24), dataOff, dataEnd, true, c, def + " class data");
            inData(b.u32(at + 28), dataOff, dataEnd, true, c, def + " static values");
        }
    }

    private static void index(long value, long size, boolean optional, String c, String what) {
        AuditFailure.require((optional && value == NO_INDEX) || value < size, c, what + " index " + value + " outside " + size);
    }

    private static void inData(long offset, long dataOff, long dataEnd, boolean optional, String c, String what) {
        AuditFailure.require((optional && offset == 0) || (offset >= dataOff && offset < dataEnd), c, what + " offset " + offset
                + " outside the data section " + dataOff + ".." + dataEnd);
    }

    String type(int index) {
        return dex.getTypeSection().get(index);
    }

    /** {@code Lowner;->name(params)return} of method id {@code index}. */
    String methodSignature(int index) {
        return ReferenceUtil.getMethodDescriptor(dex.getMethodSection().get(index));
    }

    String methodOwner(int index) {
        return dex.getMethodSection().get(index).getDefiningClass();
    }

    /** Method signature → method id, for resolving profiles into this DEX. */
    Map<String, Integer> methodIds() {
        Map<String, Integer> ids = new HashMap<>();
        for (int i = 0; i < methodCount; i++) ids.put(methodSignature(i), i);
        return ids;
    }

    Integer typeIndex(String descriptor) {
        return typeIndex.get(descriptor);
    }

    /** Formats whose first code unit has a high byte that must be zero ({@code ØØ|op}). */
    private static final Set<Format> ZERO_HIGH_BYTE = Set.of(Format.Format10x, Format.Format20t, Format.Format30t, Format.Format32x);

    /**
     * The decoded instructions of one code item, for every walker of this tool (normalization, {@link Split},
     * {@link #instruction}, {@link #codeItems}). dexlib2 decodes a reserved opcode (0x3e..0x43, 0x73, 0x79, 0x7a,
     * 0xe3.. and any {@code 0x??00} that is not a payload) as an {@link UnknownInstruction} whose opcode reads as
     * nop, and an odex-only opcode as itself; both are dex/format here, before any walker reads an opcode. So is a
     * nonzero high byte in a format that requires it zero, which the decoder would drop.
     */
    static List<Instruction> instructions(MethodImplementation code, String where) {
        String c = "dex/format";
        List<Instruction> list = new ArrayList<>();
        for (Instruction insn : code.getInstructions()) {
            String at = where + " insn/" + list.size();
            if (insn instanceof UnknownInstruction u) {
                throw new AuditFailure(c, at + " is the unknown opcode 0x" + Integer.toHexString(u.getOriginalOpcode()));
            }
            Opcode op = insn.getOpcode();
            AuditFailure.require(op != null && !op.odexOnly(), c, at + " odex or unknown opcode " + (op == null ? null : op.name));
            if (ZERO_HIGH_BYTE.contains(op.format)) {
                AuditFailure.require(insn instanceof DexBackedInstruction, c, at + " is not read from a DEX file");
                DexBackedInstruction d = (DexBackedInstruction) insn;
                int high = d.dexFile.getDataBuffer().readUbyte(d.instructionStart + 1);
                AuditFailure.require(high == 0, c, at + " " + op.name + " has the reserved byte 0x" + Integer.toHexString(high));
            }
            list.add(insn);
        }
        return list;
    }

    /**
     * Every code item of every class, whether or not a later stage diffs it: its instructions decode
     * ({@link #instructions}); ins_size is at most registers_size; every register an instruction names, the high
     * half of a wide pair included, is below registers_size; and outs_size holds the argument words of every invoke
     * (invoke-kind, /range, polymorphic and custom; a range counts its size): C4 of the DEX format scope. C9: the raw
     * debug_info_off is 0 or in the data section, checked before dexlib2 decodes debug info. C6, C7, C8, C10 and C11
     * run before this, in {@link #protos}, {@link #classDefs} and {@link #sections}. dexlib2 itself fails a last
     * instruction that runs past insns_size; tries_size and the decoded debug info are read into the try and debug
     * tokens the diff compares.
     */
    private void codeItems() {
        String c = "dex/format";
        for (DexBackedClassDef def : classes.values()) {
            for (DexBackedMethod m : methods(def)) {
                DexBackedMethodImplementation code = m.getImplementation();
                if (code == null) continue;
                String where = name + " " + def.getType() + " " + method(m);
                // C9: the raw debug_info_off, before dexlib2 reads debug info (it turns a negative or past-the-end
                // offset into no debug info).
                long debug = raw.u32(code.getInstructionsStartOffset() - 16 + 8);
                AuditFailure.require(debug == 0 || inData(debug), c, "C9 " + where + " debug_info_off " + debug
                        + " is neither 0 nor in the data section " + dataOff + ".." + dataEnd);
                int[] frame = frame(code);
                int registers = frame[0];
                AuditFailure.require(frame[1] <= registers, c, where + " ins_size " + frame[1] + " exceeds registers_size " + registers);
                List<Instruction> insns = instructions(code, where);
                for (int i = 0; i < insns.size(); i++) {
                    Instruction insn = insns.get(i);
                    Set<Integer> named = new java.util.HashSet<>();
                    operands(insn, named, named);
                    for (int r : named) {
                        AuditFailure.require(r < registers, c, where + " insn/" + i + " " + insn.getOpcode().name + " names v" + r
                                + ", registers_size is " + registers);
                    }
                    if (insn.getOpcode().name.startsWith("invoke-")) {
                        int words = insn instanceof FiveRegisterInstruction f ? f.getRegisterCount()
                                : ((RegisterRangeInstruction) insn).getRegisterCount();
                        AuditFailure.require(words <= frame[2], c, where + " outs_size " + frame[2] + " but insn/" + i + " "
                                + insn.getOpcode().name + " passes " + words + " argument words");
                    }
                }
            }
        }
    }

    /**
     * C6: the shorty of every proto_id equals the one derived from its return type and parameters, each {@code V Z B
     * S C I J F D} as itself and every class or array as {@code L} (dexlib2 never reads the shorty).
     */
    private void protos() {
        long protosOff = raw.u32(0x4C);
        for (int i = 0; i < dex.getProtoSection().size(); i++) {
            com.android.tools.smali.dexlib2.dexbacked.reference.DexBackedMethodProtoReference proto = dex.getProtoSection().get(i);
            StringBuilder derived = new StringBuilder().append(shorty(proto.getReturnType()));
            for (CharSequence p : proto.getParameterTypes()) derived.append(shorty(p.toString()));
            long index = raw.u32(protosOff + 12L * i);
            String shorty = dex.getStringSection().get((int) index);
            AuditFailure.require(shorty.equals(derived.toString()), "dex/format", "C6 " + name + " proto_id " + i + " "
                    + ReferenceUtil.getMethodProtoDescriptor(proto) + " shorty_idx " + index + " " + quote(shorty)
                    + " is not the derived " + quote(derived.toString()));
        }
    }

    private static char shorty(String type) {
        char first = type.charAt(0);
        return first == '[' ? 'L' : first;
    }

    /**
     * Every class_def, from every definition its class_data holds ({@link #fields}, {@link #methods}: none skipped).
     * Per definition, in class_data order: C7, the raw field_id or method_id has the class_def's class_idx (dexlib2
     * names the enclosing class as the defining class and never reads that class_idx); C8, a nonzero code_off is
     * 4-aligned and in the data section (dexlib2 reads a code item wherever the offset points); C5, the field_id or
     * method_id is not one the class already defines, in the same or the other list. C10: its
     * annotations_directory ({@link #directory}).
     */
    private void classDefs() {
        String c = "dex/format";
        long defsOff = raw.u32(0x64);
        long fieldIds = raw.u32(0x50);
        long fieldsOff = raw.u32(0x54);
        long methodIds = raw.u32(0x58);
        long methodsOff = raw.u32(0x5C);
        int index = 0;
        for (DexBackedClassDef def : classes.values()) {
            String where = name + " class_def " + index + " " + def.getType();
            long defAt = defsOff + 32L * index++;
            long classIdx = raw.u32(defAt);
            Set<Long> definedFields = new java.util.HashSet<>();
            Set<Long> definedMethods = new java.util.HashSet<>();
            for (DexBackedField f : fields(def)) {
                AuditFailure.require(f.fieldIndex >= 0 && f.fieldIndex < fieldIds, c, "C7 " + where + " defines field_id "
                        + f.fieldIndex + ", outside " + fieldIds);
                int owner = raw.u16(fieldsOff + 8L * f.fieldIndex);
                AuditFailure.require(owner == classIdx, c, "C7 " + where + " defines field_id " + f.fieldIndex + " " + field(f)
                        + " whose class_idx " + owner + " is " + type(owner));
                AuditFailure.require(definedFields.add((long) f.fieldIndex), c, "C5 " + where + " defines field_id " + f.fieldIndex
                        + " " + field(f) + " twice");
            }
            for (DexBackedMethod m : methods(def)) {
                int id = m.getMethodIndex();
                AuditFailure.require(id >= 0 && id < methodIds, c, "C7 " + where + " defines method_id " + id + ", outside " + methodIds);
                int owner = raw.u16(methodsOff + 8L * id);
                AuditFailure.require(owner == classIdx, c, "C7 " + where + " defines method_id " + id + " " + method(m)
                        + " whose class_idx " + owner + " is " + type(owner));
                DexBackedMethodImplementation code = m.getImplementation();
                if (code != null) {
                    long off = code.getInstructionsStartOffset() - 16L;
                    AuditFailure.require(off % 4 == 0 && inData(off), c, "C8 " + name + " " + def.getType() + " " + method(m)
                            + " code_off " + off + " is not 4-aligned in the data section " + dataOff + ".." + dataEnd);
                }
                AuditFailure.require(definedMethods.add((long) id), c, "C5 " + where + " defines method_id " + id + " " + method(m)
                        + " twice");
            }
            // C11: dexlib2 reads a static value per static field and never reads further ones.
            long staticValues = raw.u32(defAt + 28);
            if (staticValues != 0) {
                long classData = raw.u32(defAt + 24);
                long staticFields = classData == 0 ? 0 : uleb128(classData);
                long values = uleb128(staticValues);
                AuditFailure.require(values <= staticFields, c, "C11 " + where + " static_values at " + staticValues + " holds " + values
                        + " values for " + staticFields + " static fields");
            }
            long directory = raw.u32(defAt + 20);
            if (directory != 0) {
                directory(where, directory, classIdx, new long[] {fieldIds, fieldsOff, methodIds, methodsOff}, definedFields,
                        definedMethods);
            }
        }
    }

    /**
     * C10, one annotations_directory (dexlib2 seeks its entries forward only, and skips an entry that is out of order,
     * owned by another class or names a member the class does not define): class_annotations_off is 0 or in the data
     * section; the field, method and parameter entries each have strictly ascending ids, each id owned by the class
     * (its raw class_idx) and naming a field or method the class defines, and a nonzero offset in the data section;
     * every annotation_set_item entry offset is in the data section, and every annotation_set_ref_list entry is 0 or
     * in it.
     */
    private void directory(String where, long at, long classIdx, long[] ids, Set<Long> definedFields, Set<Long> definedMethods) {
        String c = "dex/format";
        String dir = where + " annotations_directory at " + at;
        long classSet = raw.u32(at);
        AuditFailure.require(classSet == 0 || inData(classSet), c, "C10 " + dir + " class_annotations_off " + classSet
                + " is neither 0 nor in the data section " + dataOff + ".." + dataEnd);
        if (classSet != 0) annotationSet("C10 " + dir + " class annotations", classSet);
        long entry = at + 16;
        String[] kinds = {"field", "method", "parameter"};
        for (int k = 0; k < 3; k++) {
            boolean field = k == 0;
            long size = raw.u32(at + 4 + 4L * k);
            long previous = -1;
            for (long i = 0; i < size; i++, entry += 8) {
                long id = raw.u32(entry);
                long off = raw.u32(entry + 4);
                String what = "C10 " + dir + " " + kinds[k] + " entry " + i + " " + (field ? "field_id " : "method_id ") + id;
                AuditFailure.require(id > previous, c, what + " is not after " + previous + " (entries must be strictly ascending)");
                previous = id;
                long count = field ? ids[0] : ids[2];
                AuditFailure.require(id < count, c, what + " is outside " + count);
                String member = field ? ReferenceUtil.getFieldDescriptor(dex.getFieldSection().get((int) id))
                        : ReferenceUtil.getMethodDescriptor(dex.getMethodSection().get((int) id));
                int owner = raw.u16((field ? ids[1] : ids[3]) + 8 * id);
                AuditFailure.require(owner == classIdx, c, what + " " + member + " has class_idx " + owner + " " + type(owner)
                        + ", not the class's " + classIdx);
                AuditFailure.require((field ? definedFields : definedMethods).contains(id), c, what + " " + member
                        + " is not a " + (field ? "field" : "method") + " the class defines");
                AuditFailure.require(off != 0 && inData(off), c, what + " offset " + off + " is not in the data section "
                        + dataOff + ".." + dataEnd);
                if (k < 2) {
                    annotationSet(what, off);
                } else {
                    // C11: dexlib2 reads a set per parameter and drops any further ones.
                    long sets = raw.u32(off);
                    int parameters = dex.getMethodSection().get((int) id).getParameterTypes().size();
                    AuditFailure.require(sets <= parameters, c, "C11" + what.substring(3) + " " + member + " annotation_set_ref_list at "
                            + off + " holds " + sets + " sets for " + parameters + " parameters");
                    for (long j = 0; j < sets; j++) {
                        long set = raw.u32(off + 4 + 4 * j);
                        AuditFailure.require(set == 0 || inData(set), c, what + " annotation_set_ref_list at " + off + " entry " + j
                                + " offset " + set + " is neither 0 nor in the data section " + dataOff + ".." + dataEnd);
                        if (set != 0) annotationSet(what + " parameter " + j, set);
                    }
                }
            }
        }
    }

    /** The uleb128 at {@code at} (at most five bytes), read within the file. */
    private long uleb128(long at) {
        long value = 0;
        for (int i = 0; i < 5; i++) {
            int b = raw.u8(at + i);
            value |= (long) (b & 0x7F) << (7 * i);
            if ((b & 0x80) == 0) return value;
        }
        throw new AuditFailure("dex/format", name + " uleb128 at " + at + " is longer than five bytes");
    }

    /** C10: every entry offset of the annotation_set_item at {@code at} lies in the data section. */
    private void annotationSet(String what, long at) {
        long size = raw.u32(at);
        for (long i = 0; i < size; i++) {
            long entry = raw.u32(at + 4 + 4 * i);
            AuditFailure.require(inData(entry), "dex/format", what + " annotation_set_item at " + at + " entry " + i + " offset "
                    + entry + " is not in the data section " + dataOff + ".." + dataEnd);
        }
    }

    /**
     * The instruction starts of one code item, by code-unit address. C4: a branch, switch, fill-array-data, switch
     * case, handler or try start names an instruction start strictly inside the code ({@link #at}). The code end
     * (insns_size, past the last instruction) is a label only as the exclusive end of a try range ({@link #tryEnd})
     * and as a debug position ({@link #position}); as any other target it fails dex/format.
     */
    static final class Labels {
        private final Map<Integer, Integer> indexOf = new HashMap<>();
        /** The address of each instruction, and at {@code [count]} the code end. */
        final int[] address;
        final int count;

        Labels(List<Instruction> instructions) {
            count = instructions.size();
            address = new int[count + 1];
            int at = 0;
            for (int i = 0; i < count; i++) {
                address[i] = at;
                indexOf.put(at, i);
                at += instructions.get(i).getCodeUnits();
            }
            address[count] = at;
        }

        /** The index of the instruction at {@code target}, which must start an instruction inside the code. */
        int at(int target, String where, String what) {
            Integer index = indexOf.get(target);
            AuditFailure.require(index != null, "dex/format", "C4 " + where + " " + what + " " + target
                    + " is not an instruction start inside the code (" + address[count] + " code units)");
            return index;
        }

        /** The exclusive end of a try range: an instruction start, or the code end. */
        int tryEnd(int target, String where) {
            return target == address[count] ? count : at(target, where, "try end");
        }

        /** A debug item's position: an instruction index, the code end as {@code count}, or null. */
        Integer position(int target) {
            return target == address[count] ? Integer.valueOf(count) : indexOf.get(target);
        }
    }

    /** registers_size, ins_size and outs_size of a code item, the first three u16 of its header. */
    static int[] frame(DexBackedMethodImplementation code) {
        int item = code.getInstructionsStartOffset() - 16;
        com.android.tools.smali.dexlib2.dexbacked.DexBuffer buffer = code.dexFile.getDataBuffer();
        return new int[] {buffer.readUshort(item), buffer.readUshort(item + 2), buffer.readUshort(item + 4)};
    }

    ClassModel normalize(String descriptor) {
        return normalize(descriptor, Map.<String, Remap>of());
    }

    /**
     * How the tokens of one member's code are laid out for an expected output (CONTRACT *Split sites*, *Route
     * records and composed method maps*, *Login-off amendment*, *Caught dispositions, Payment W and GCM lookup
     * stop*). {@code index} maps each input instruction index, and the code end (the instruction count), to its
     * output index, or to -1 where the instruction is deleted; every branch, switch case, try boundary, handler
     * and debug position goes through it. Instructions in {@code skip} are not tokenized (the map puts its own
     * token in their output slot), and their string uses are not occurrences of the expected output. Debug events
     * at a deleted position or a position in {@code dropDebug} are left out. {@code register} renames every
     * register operand (a copied slice). With {@code dropTries} no try token is kept.
     */
    record Remap(IntUnaryOperator index, IntUnaryOperator register, Set<Integer> skip, Set<Integer> dropDebug, boolean dropTries) {
        static final Remap IDENTITY = new Remap(IntUnaryOperator.identity(), IntUnaryOperator.identity(), Set.of(), Set.of(), false);

        /** One instruction inserted before input instruction {@code at} (a split row). */
        static Remap insertion(int at) {
            return new Remap(i -> i >= at ? i + 1 : i, IntUnaryOperator.identity(), Set.of(), Set.of(), false);
        }
    }

    /**
     * {@code remaps} (member → {@link Remap}) lays out those members' code as an expected output would have it.
     * Every member with code has a {@code registers} token (registers_size) and a {@code frame} token (ins_size and
     * outs_size), so the diff compares the whole frame of every member.
     */
    ClassModel normalize(String descriptor, Map<String, Remap> remaps) {
        DexBackedClassDef def = classes.get(descriptor);
        AuditFailure.require(def != null, "dex/format", name + " does not define " + descriptor);
        try {
            List<Occurrence> occurrences = new ArrayList<>();
            Map<String, Map<String, String>> members = new Normalizer(descriptor, occurrences, remaps).classDef(def);
            return new ClassModel(members, occurrences);
        } catch (AuditFailure failure) {
            throw failure;
        } catch (RuntimeException e) {
            throw new AuditFailure("dex/format", name + " " + descriptor + " dexlib2 cannot read it: " + e);
        }
    }

    /** Decoded instruction {@code index} of {@code member}'s code. */
    Instruction instruction(String descriptor, String member, int index) {
        DexBackedClassDef def = classes.get(descriptor);
        AuditFailure.require(def != null, "dex/format", name + " does not define " + descriptor);
        for (Method m : methods(def)) {
            if (!method(m).equals(member) || m.getImplementation() == null) continue;
            List<Instruction> insns = instructions(m.getImplementation(), name + " " + descriptor + " " + member);
            if (index < insns.size()) return insns.get(index);
        }
        throw new AuditFailure("dex/format", name + " " + descriptor + " " + member + " has no instruction " + index);
    }

    /**
     * The registers an instruction reads and writes, wide pairs as both halves. The destination vA is written when
     * the opcode sets a register (and vA+1 when it sets a wide one); vA is also read when the opcode sets none, by a
     * /2addr operation, and by check-cast. A wide source (by the opcode's operand types) is read as both halves;
     * argument lists name every register they pass.
     */
    static void operands(Instruction insn, Set<Integer> read, Set<Integer> written) {
        Opcode op = insn.getOpcode();
        boolean twoAddr = op.name.endsWith("/2addr");
        String base = twoAddr ? op.name.substring(0, op.name.length() - "/2addr".length()) : op.name;
        boolean conversion = base.contains("-to-");
        boolean wideType = !conversion && (base.endsWith("-long") || base.endsWith("-double"));
        boolean shift = base.startsWith("shl-") || base.startsWith("shr-") || base.startsWith("ushr-");
        if (insn instanceof FiveRegisterInstruction f) {
            int[] regs = {f.getRegisterC(), f.getRegisterD(), f.getRegisterE(), f.getRegisterF(), f.getRegisterG()};
            for (int k = 0; k < f.getRegisterCount(); k++) read.add(regs[k]);
        }
        if (insn instanceof RegisterRangeInstruction r) {
            for (int k = 0; k < r.getRegisterCount(); k++) read.add(r.getStartRegister() + k);
        }
        if (insn instanceof OneRegisterInstruction o) {
            int a = o.getRegisterA();
            if (op.setsRegister()) {
                written.add(a);
                if (op.setsWideRegister()) written.add(a + 1);
            }
            if (!op.setsRegister() || twoAddr || op == Opcode.CHECK_CAST) {
                read.add(a);
                boolean wide = base.equals("return-wide") || base.startsWith("aput-wide") || base.startsWith("iput-wide")
                        || base.startsWith("sput-wide") || (twoAddr && wideType);
                if (wide) read.add(a + 1);
            }
        }
        if (insn instanceof TwoRegisterInstruction t) {
            int b = t.getRegisterB();
            read.add(b);
            boolean wide = base.startsWith("move-wide") || (conversion && (base.startsWith("long-") || base.startsWith("double-")))
                    || (wideType && !(twoAddr && shift));
            if (wide) read.add(b + 1);
        }
        if (insn instanceof ThreeRegisterInstruction t) {
            int cc = t.getRegisterC();
            read.add(cc);
            if (wideType && !shift) read.add(cc + 1);
        }
    }

    /** JSON-like quoting, so tokens cannot be confused by their content. */
    static String quote(String s) {
        StringBuilder out = new StringBuilder("\"");
        for (char ch : s.toCharArray()) {
            if (ch == '"' || ch == '\\') out.append('\\').append(ch);
            else if (ch < 0x20 || ch > 0x7e) out.append(String.format("\\u%04x", (int) ch));
            else out.append(ch);
        }
        return out.append('"').toString();
    }

    /** A JSON Pointer path component (RFC 6901): ~ → ~0, / → ~1. */
    static String pointer(String s) {
        return s.replace("~", "~0").replace("/", "~1");
    }

    static String method(Method m) {
        StringBuilder s = new StringBuilder(m.getName()).append('(');
        for (CharSequence p : m.getParameterTypes()) s.append(p);
        return s.append(')').append(m.getReturnType()).toString();
    }

    static String field(Field f) {
        return f.getName() + ":" + f.getType();
    }

    /**
     * Every field a class_def defines, static then instance, as class_data lists them. The pinned dexlib2's default
     * iterators ({@code getStaticFields()}, {@code getInstanceFields()}, {@code getFields()}) skip an entry whose
     * field_idx equals the one before it; these lists skip nothing, so {@link #classDefs} sees a repeated
     * definition (C5) and every walker of this tool reads the same members.
     */
    static List<DexBackedField> fields(DexBackedClassDef def) {
        List<DexBackedField> list = new ArrayList<>();
        for (DexBackedField f : def.getStaticFields(false)) list.add(f);
        for (DexBackedField f : def.getInstanceFields(false)) list.add(f);
        return list;
    }

    /** Every method a class_def defines, direct then virtual, with no entry skipped (see {@link #fields}). */
    static List<DexBackedMethod> methods(DexBackedClassDef def) {
        List<DexBackedMethod> list = new ArrayList<>();
        for (DexBackedMethod m : def.getDirectMethods(false)) list.add(m);
        for (DexBackedMethod m : def.getVirtualMethods(false)) list.add(m);
        return list;
    }

    private static final class Normalizer {
        private final String className;
        private final List<Occurrence> occurrences;
        private final Map<String, Map<String, String>> members = new LinkedHashMap<>();
        private final Map<String, Remap> remaps;
        /** The layout of the method being read. */
        private Remap remap = Remap.IDENTITY;

        Normalizer(String className, List<Occurrence> occurrences, Map<String, Remap> remaps) {
            this.className = className;
            this.occurrences = occurrences;
            this.remaps = remaps;
        }

        /** The output index of input index {@code i}; a target into a deleted instruction has no layout. */
        private int shift(int i, String where) {
            int at = remap.index().applyAsInt(i);
            AuditFailure.require(at >= 0, "dex/map", className + " " + where + " refers to deleted input instruction " + i);
            return at;
        }

        private int reg(int r) {
            return remap.register().applyAsInt(r);
        }

        private Map<String, String> member(String name) {
            Map<String, String> m = members.get(name);
            AuditFailure.require(m == null, "dex/format", className + " has member " + name + " twice");
            m = new TreeMap<>();
            members.put(name, m);
            return m;
        }

        Map<String, Map<String, String>> classDef(DexBackedClassDef def) {
            Map<String, String> header = member("<class>");
            header.put("header", "flags=" + def.getAccessFlags() + " super=" + def.getSuperclass() + " interfaces="
                    + def.getInterfaces() + " source=" + (def.getSourceFile() == null ? null : quote(def.getSourceFile())));
            annotations(header, "<class>", "class", def.getAnnotations());
            List<String> order = new ArrayList<>();
            // No entry skipped (see DexModel.fields); classDefs has already rejected a repeated definition (C5).
            for (Field f : def.getStaticFields(false)) order.add("static " + DexModel.field(f));
            for (Field f : def.getInstanceFields(false)) order.add("instance " + DexModel.field(f));
            for (Method m : def.getDirectMethods(false)) order.add("direct " + DexModel.method(m));
            for (Method m : def.getVirtualMethods(false)) order.add("virtual " + DexModel.method(m));
            header.put("members", order.toString());
            for (Field f : fields(def)) field(f);
            for (Method m : methods(def)) method(m);
            return members;
        }

        private void field(Field f) {
            String name = DexModel.field(f);
            Map<String, String> m = member(name);
            m.put("declaration", "flags=" + f.getAccessFlags() + " hiddenapi=" + f.getHiddenApiRestrictions());
            if (f.getInitialValue() != null) value(m, name, "field", "static-value", f.getInitialValue());
            annotations(m, name, "field", f.getAnnotations());
        }

        private void method(Method method) {
            String name = DexModel.method(method);
            Map<String, String> m = member(name);
            m.put("declaration", "flags=" + method.getAccessFlags() + " hiddenapi=" + method.getHiddenApiRestrictions());
            annotations(m, name, "method", method.getAnnotations());
            List<? extends MethodParameter> parameters = method.getParameters();
            for (int i = 0; i < parameters.size(); i++) {
                annotations(m, name, "param:" + i, parameters.get(i).getAnnotations());
                String pname = parameters.get(i).getName();
                if (pname != null) m.put("param/" + i + "/name", quote(pname));
            }
            MethodImplementation code = method.getImplementation();
            if (code != null) code(m, name, code);
        }

        private void annotations(Map<String, String> m, String member, String owner, java.util.Set<? extends Annotation> set) {
            List<Annotation> sorted = new ArrayList<>(set);
            sorted.sort(Comparator.comparing(Annotation::getType));
            for (Annotation a : sorted) {
                String base = "annotation/" + pointer(owner) + "/" + pointer(a.getType());
                AuditFailure.require(!m.containsKey(base), "dex/format", className + " " + member + " has annotation " + a.getType() + " twice");
                m.put(base, "visibility=" + a.getVisibility());
                elements(m, member, base, a.getElements(), "annotation");
            }
        }

        private void elements(Map<String, String> m, String member, String base, java.util.Set<? extends AnnotationElement> set,
                              String kind) {
            List<AnnotationElement> sorted = new ArrayList<>(set);
            sorted.sort(Comparator.comparing(AnnotationElement::getName));
            List<String> names = new ArrayList<>();
            for (AnnotationElement e : sorted) {
                names.add(e.getName());
                value(m, member, base + "/" + pointer(e.getName()), kind, e.getValue());
            }
            m.put(base + "#elements", names.toString());
        }

        /** Puts the token of {@code v} at {@code locator}; arrays and nested annotations recurse. */
        private void value(Map<String, String> m, String member, String locator, String kind, EncodedValue v) {
            String token;
            if (v instanceof StringEncodedValue s) {
                token = "string " + quote(s.getValue());
                occurrences.add(new Occurrence(className, member, kind, locator, s.getValue()));
            } else if (v instanceof ArrayEncodedValue a) {
                List<? extends EncodedValue> list = a.getValue();
                token = "array " + list.size();
                for (int i = 0; i < list.size(); i++) value(m, member, locator + "/" + i, kind, list.get(i));
            } else if (v instanceof AnnotationEncodedValue a) {
                token = "annotation " + a.getType();
                elements(m, member, locator, a.getElements(), kind);
            } else if (v instanceof TypeEncodedValue t) {
                token = "type " + t.getValue();
            } else if (v instanceof FieldEncodedValue f) {
                token = "field " + ReferenceUtil.getFieldDescriptor(f.getValue());
            } else if (v instanceof EnumEncodedValue e) {
                token = "enum " + ReferenceUtil.getFieldDescriptor(e.getValue());
            } else if (v instanceof MethodEncodedValue me) {
                token = "method " + ReferenceUtil.getMethodDescriptor(me.getValue());
            } else if (v instanceof MethodTypeEncodedValue mt) {
                token = "method-type " + ReferenceUtil.getMethodProtoDescriptor(mt.getValue());
            } else if (v instanceof MethodHandleEncodedValue mh) {
                token = "method-handle " + ReferenceUtil.getMethodHandleString(mh.getValue());
            } else if (v instanceof NullEncodedValue) {
                token = "null";
            } else if (v instanceof BooleanEncodedValue x) {
                token = "boolean " + x.getValue();
            } else if (v instanceof ByteEncodedValue x) {
                token = "byte " + x.getValue();
            } else if (v instanceof ShortEncodedValue x) {
                token = "short " + x.getValue();
            } else if (v instanceof CharEncodedValue x) {
                token = "char " + (int) x.getValue();
            } else if (v instanceof IntEncodedValue x) {
                token = "int " + x.getValue();
            } else if (v instanceof LongEncodedValue x) {
                token = "long " + x.getValue();
            } else if (v instanceof FloatEncodedValue x) {
                token = "float " + Float.floatToRawIntBits(x.getValue());
            } else if (v instanceof DoubleEncodedValue x) {
                token = "double " + Double.doubleToRawLongBits(x.getValue());
            } else {
                throw new AuditFailure("dex/format", className + " " + member + " unknown encoded value " + v.getValueType());
            }
            AuditFailure.require(m.put(locator, token) == null, "dex/format", className + " " + member + " locator " + locator + " twice");
        }

        private void code(Map<String, String> m, String member, MethodImplementation code) {
            remap = remaps.getOrDefault(member, Remap.IDENTITY);
            try {
                instructions(m, member, code);
            } finally {
                remap = Remap.IDENTITY;
            }
            AuditFailure.require(code instanceof DexBackedMethodImplementation, "dex/format", className + " " + member
                    + " code is not read from a DEX file");
            int[] frame = frame((DexBackedMethodImplementation) code);
            m.put("frame", "ins=" + frame[1] + " outs=" + frame[2]);
        }

        private void instructions(Map<String, String> m, String member, MethodImplementation code) {
            String where = className + " " + member;
            List<Instruction> instructions = DexModel.instructions(code, where);
            Labels labels = new Labels(instructions);
            int[] address = labels.address;
            // Every switch that refers to each payload (input indices). Several switches may share one payload; each
            // reads its case offsets relative to its own address, so each switch's token carries its own cases.
            Map<Integer, List<Integer>> switches = new HashMap<>();
            for (int i = 0; i < instructions.size(); i++) {
                Instruction insn = instructions.get(i);
                Opcode op = insn.getOpcode();
                if (op == Opcode.PACKED_SWITCH || op == Opcode.SPARSE_SWITCH) {
                    int payload = labels.at(address[i] + ((OffsetInstruction) insn).getCodeOffset(), where, "switch payload");
                    switches.computeIfAbsent(payload, k -> new ArrayList<>()).add(i);
                }
            }
            m.put("registers", String.valueOf(code.getRegisterCount()));
            for (int i = 0; i < instructions.size(); i++) {
                if (remap.index().applyAsInt(i) < 0 || remap.skip().contains(i)) continue;
                m.put("insn/" + shift(i, "insn/" + i), instruction(m, member, i, instructions, labels, switches));
            }
            List<? extends TryBlock<? extends ExceptionHandler>> tries = remap.dropTries() ? List.of() : code.getTryBlocks();
            for (int t = 0; t < tries.size(); t++) {
                TryBlock<? extends ExceptionHandler> block = tries.get(t);
                StringBuilder s = new StringBuilder("try ")
                        .append(shift(labels.at(block.getStartCodeAddress(), where, "try start"), "try start")).append("..")
                        .append(shift(labels.tryEnd(block.getStartCodeAddress() + block.getCodeUnitCount(), where), "try end"));
                for (ExceptionHandler h : block.getExceptionHandlers()) {
                    s.append(" catch ").append(h.getExceptionType()).append("->")
                            .append(shift(labels.at(h.getHandlerCodeAddress(), where, "handler"), "handler"));
                }
                m.put("try/" + t, s.toString());
            }
            int d = 0;
            for (DebugItem item : code.getDebugItems()) {
                Integer index = labels.position(item.getCodeAddress());
                if (index != null && (remap.index().applyAsInt(index) < 0 || remap.dropDebug().contains(index))) continue;
                String position = index == null ? "u" + item.getCodeAddress() : String.valueOf(shift(index, "debug"));
                String s = "debug " + item.getDebugItemType() + " @" + position;
                if (item instanceof LineNumber l) s += " line " + l.getLineNumber();
                if (item instanceof StartLocal l) s += " r" + reg(l.getRegister()) + " " + quoteOrNull(l.getName()) + " " + l.getType() + " " + quoteOrNull(l.getSignature());
                if (item instanceof EndLocal l) s += " r" + reg(l.getRegister());
                if (item instanceof RestartLocal l) s += " r" + reg(l.getRegister());
                if (item instanceof SetSourceFile f) s += " " + quoteOrNull(f.getSourceFile());
                m.put("debug/" + d++, s);
            }
        }

        private static String quoteOrNull(String s) {
            return s == null ? "null" : quote(s);
        }

        /**
         * The token of instruction {@code i}. A packed-switch or sparse-switch carries its payload's cases as
         * {@code cases key->index ...}, each case resolved from that switch's own address (C4 for every switch that
         * shares a payload); the payload token carries its keys.
         */
        private String instruction(Map<String, String> m, String member, int i, List<Instruction> instructions, Labels labels,
                                   Map<Integer, List<Integer>> switches) {
            Instruction insn = instructions.get(i);
            String where = className + " " + member;
            Opcode op = insn.getOpcode();
            // const-string and const-string/jumbo differ only by string index width: one token family.
            String name = op == Opcode.CONST_STRING_JUMBO ? "const-string" : op.name;
            StringBuilder s = new StringBuilder(name);
            if (insn instanceof OneRegisterInstruction r) s.append(" v").append(reg(r.getRegisterA()));
            if (insn instanceof TwoRegisterInstruction r) s.append(" v").append(reg(r.getRegisterB()));
            if (insn instanceof ThreeRegisterInstruction r) s.append(" v").append(reg(r.getRegisterC()));
            if (insn instanceof FiveRegisterInstruction r) {
                int[] regs = {r.getRegisterC(), r.getRegisterD(), r.getRegisterE(), r.getRegisterF(), r.getRegisterG()};
                s.append(" {");
                for (int k = 0; k < r.getRegisterCount(); k++) s.append(k == 0 ? "v" : ",v").append(reg(regs[k]));
                s.append('}');
            }
            if (insn instanceof RegisterRangeInstruction r) {
                for (int k = 0; k < r.getRegisterCount(); k++) {
                    AuditFailure.require(reg(r.getStartRegister() + k) == r.getStartRegister() + k, "dex/map", className + " "
                            + member + " insn/" + i + " a register range cannot be renamed");
                }
                s.append(" {v").append(r.getStartRegister()).append(" x").append(r.getRegisterCount()).append('}');
            }
            if (insn instanceof WideLiteralInstruction l) s.append(" #").append(l.getWideLiteral());
            else if (insn instanceof NarrowLiteralInstruction l) s.append(" #").append(l.getNarrowLiteral());
            if (insn instanceof OffsetInstruction o) {
                int target = labels.at(labels.address[i] + o.getCodeOffset(), where, "insn/" + i + " target");
                s.append(" ->").append(shift(target, "insn/" + i + " target"));
                if ((op == Opcode.PACKED_SWITCH || op == Opcode.SPARSE_SWITCH) && instructions.get(target) instanceof SwitchPayload p) {
                    s.append(" cases");
                    for (SwitchElement e : p.getSwitchElements()) {
                        s.append(' ').append(e.getKey()).append("->").append(shift(
                                labels.at(labels.address[i] + e.getOffset(), where, "insn/" + i + " switch case"), "insn/" + i + " switch case"));
                    }
                }
            }
            if (insn instanceof ReferenceInstruction r) s.append(' ').append(reference(m, member, shift(i, "insn/" + i), op, r.getReference(), r.getReferenceType()));
            if (insn instanceof DualReferenceInstruction r) s.append(' ').append(ReferenceUtil.getReferenceString(r.getReference2()));
            if (insn instanceof SwitchPayload p) {
                AuditFailure.require(switches.containsKey(i), "dex/format", className + " " + member + " switch payload " + i
                        + " without a switch"); // keyed by input index
                for (SwitchElement e : p.getSwitchElements()) s.append(' ').append(e.getKey());
            }
            if (insn instanceof ArrayPayload p) s.append(" width ").append(p.getElementWidth()).append(' ').append(p.getArrayElements());
            return s.toString();
        }

        private String reference(Map<String, String> m, String member, int i, Opcode op, Reference ref, int type) {
            if (ref instanceof StringReference s) {
                String kind = op == Opcode.CONST_STRING_JUMBO ? "const-string/jumbo" : "const-string";
                AuditFailure.require(op == Opcode.CONST_STRING || op == Opcode.CONST_STRING_JUMBO, "dex/format",
                        className + " " + member + " string reference in " + op.name);
                occurrences.add(new Occurrence(className, member, kind, "insn/" + i, s.getString()));
                return "string " + quote(s.getString());
            }
            if (ref instanceof CallSiteReference cs) {
                m.put("insn/" + i + "/callsite", "call-site " + quote(cs.getMethodName()) + " "
                        + ReferenceUtil.getMethodHandleString(cs.getMethodHandle()) + " "
                        + ReferenceUtil.getMethodProtoDescriptor(cs.getMethodProto()));
                List<? extends EncodedValue> args = cs.getExtraArguments();
                for (int k = 0; k < args.size(); k++) value(m, member, "insn/" + i + "/arg/" + k, "call-site", args.get(k));
                return "call-site #" + args.size();
            }
            AuditFailure.require(type != ReferenceType.STRING, "dex/format", "string reference type without a string");
            return ReferenceUtil.getReferenceString(ref);
        }
    }
}
