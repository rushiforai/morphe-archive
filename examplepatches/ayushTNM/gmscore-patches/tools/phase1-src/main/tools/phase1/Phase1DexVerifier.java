package tools.phase1;

import app.morphe.patcher.dex.DexVerifier;
import com.android.tools.smali.dexlib2.Format;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.ReferenceType;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedClassDef;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedMethodImplementation;
import com.android.tools.smali.dexlib2.dexbacked.DexBuffer;
import com.android.tools.smali.dexlib2.dexbacked.instruction.DexBackedInstruction;
import com.android.tools.smali.dexlib2.dexbacked.raw.HeaderItem;
import com.android.tools.smali.dexlib2.iface.Annotation;
import com.android.tools.smali.dexlib2.iface.AnnotationElement;
import com.android.tools.smali.dexlib2.iface.ExceptionHandler;
import com.android.tools.smali.dexlib2.iface.Field;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.MethodImplementation;
import com.android.tools.smali.dexlib2.iface.MethodParameter;
import com.android.tools.smali.dexlib2.iface.TryBlock;
import com.android.tools.smali.dexlib2.iface.debug.DebugItem;
import com.android.tools.smali.dexlib2.iface.instruction.DualReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.SwitchElement;
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload;
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.reference.CallSiteReference;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.MethodHandleReference;
import com.android.tools.smali.dexlib2.iface.reference.MethodProtoReference;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.Reference;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;
import com.android.tools.smali.dexlib2.iface.reference.TypeReference;
import com.android.tools.smali.dexlib2.iface.value.AnnotationEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.ArrayEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.EncodedValue;
import com.android.tools.smali.dexlib2.iface.value.EnumEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.FieldEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.MethodEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.MethodHandleEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.MethodTypeEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.TypeEncodedValue;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;
import java.util.zip.Adler32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;

/**
 * Structural DEX verification for the JVM run: header, checksums, the raw structure ({@link DexStructure}), a
 * full traversal of every class with all references resolved and every index, branch and register in bounds
 * (the high register of each wide pair included, and each invoke's argument words within outs_size), and
 * whole-APK ZIP integrity. This is not ART verification.
 *
 * <p>Stated limits (CONTRACT, JVM execution and errors), not checked: reconciling data map counts or start
 * offsets with the records actually reached, membership of a data offset in its own type's section, overlap
 * between variable-size items, hiddenapi_class_data contents, wide pairs in debug info, register types, type
 * flow and ART class or method verification.
 */
final class Phase1DexVerifier implements DexVerifier {
    /** A file that fails verification. */
    static final class Failure extends RuntimeException {
        private static final long serialVersionUID = 1L;

        Failure(String message) {
            super(message);
        }

        Failure(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /**
     * The wide (64-bit pair) source operands of each opcode, from the dex format: A, B and C name the
     * registers vA, vB and vC. Wide destinations come from {@link Opcode#setsWideRegister()}. The shift amount
     * (vC, or vB of /2addr) of shl-long, shr-long and ushr-long is an int, not a pair.
     */
    private static final Map<Opcode, String> WIDE_SOURCES = wideSources();

    private static Map<Opcode, String> wideSources() {
        Map<Opcode, String> sources = new java.util.EnumMap<>(Opcode.class);
        for (Opcode opcode : List.of(Opcode.MOVE_WIDE, Opcode.MOVE_WIDE_FROM16, Opcode.MOVE_WIDE_16)) sources.put(opcode, "B");
        for (Opcode opcode : List.of(Opcode.RETURN_WIDE, Opcode.APUT_WIDE, Opcode.IPUT_WIDE, Opcode.SPUT_WIDE)) sources.put(opcode, "A");
        for (Opcode opcode : List.of(Opcode.CMPL_DOUBLE, Opcode.CMPG_DOUBLE, Opcode.CMP_LONG)) sources.put(opcode, "BC");
        for (Opcode opcode : List.of(Opcode.NEG_LONG, Opcode.NOT_LONG, Opcode.NEG_DOUBLE, Opcode.LONG_TO_INT, Opcode.LONG_TO_FLOAT,
                Opcode.LONG_TO_DOUBLE, Opcode.DOUBLE_TO_INT, Opcode.DOUBLE_TO_LONG, Opcode.DOUBLE_TO_FLOAT)) {
            sources.put(opcode, "B");
        }
        for (Opcode opcode : List.of(Opcode.ADD_LONG, Opcode.SUB_LONG, Opcode.MUL_LONG, Opcode.DIV_LONG, Opcode.REM_LONG, Opcode.AND_LONG,
                Opcode.OR_LONG, Opcode.XOR_LONG, Opcode.ADD_DOUBLE, Opcode.SUB_DOUBLE, Opcode.MUL_DOUBLE, Opcode.DIV_DOUBLE, Opcode.REM_DOUBLE)) {
            sources.put(opcode, "BC");
        }
        for (Opcode opcode : List.of(Opcode.SHL_LONG, Opcode.SHR_LONG, Opcode.USHR_LONG)) sources.put(opcode, "B");
        for (Opcode opcode : List.of(Opcode.ADD_LONG_2ADDR, Opcode.SUB_LONG_2ADDR, Opcode.MUL_LONG_2ADDR, Opcode.DIV_LONG_2ADDR,
                Opcode.REM_LONG_2ADDR, Opcode.AND_LONG_2ADDR, Opcode.OR_LONG_2ADDR, Opcode.XOR_LONG_2ADDR, Opcode.ADD_DOUBLE_2ADDR,
                Opcode.SUB_DOUBLE_2ADDR, Opcode.MUL_DOUBLE_2ADDR, Opcode.DIV_DOUBLE_2ADDR, Opcode.REM_DOUBLE_2ADDR)) {
            sources.put(opcode, "AB");
        }
        for (Opcode opcode : List.of(Opcode.SHL_LONG_2ADDR, Opcode.SHR_LONG_2ADDR, Opcode.USHR_LONG_2ADDR)) sources.put(opcode, "A");
        return Collections.unmodifiableMap(sources);
    }

    private static final Pattern APK_DEX = Pattern.compile("classes([2-9]|[1-9][0-9]+)?\\.dex");
    private static final int HEADER_SIZE = 0x70;
    private static final int ENDIAN_CONSTANT = 0x12345678;

    @Override
    public void verifyDexFile(File file) {
        verifyDex(file.getName(), read(file));
    }

    @Override
    public void verifyDexDirectory(File directory) {
        File[] files = directory.listFiles((dir, name) -> name.endsWith(".dex"));
        if (files == null || files.length == 0) throw new Failure("No DEX file in the directory");
        Arrays.sort(files);
        Set<String> classes = new HashSet<>();
        for (File file : files) {
            if (!file.isFile()) throw new Failure("Not a regular DEX file: " + file.getName());
            for (String type : verifyDex(file.getName(), read(file))) {
                if (!classes.add(type)) throw new Failure("Duplicate class across DEX files: " + type);
            }
        }
    }

    @Override
    public void verifyApkFile(File apk) {
        try {
            Map<String, byte[]> dex = new TreeMap<>(Phase1DexVerifier::compareDexNames);
            checkZip(apk, dex);
            if (dex.isEmpty()) throw new Failure("No DEX entry in the APK");
            Set<String> classes = new HashSet<>();
            for (Map.Entry<String, byte[]> entry : dex.entrySet()) {
                for (String type : verifyDex(entry.getKey(), entry.getValue())) {
                    if (!classes.add(type)) throw new Failure("Duplicate class across DEX entries: " + type);
                }
            }
        } catch (java.util.zip.ZipException | java.io.EOFException e) {
            // The content is not a well-formed ZIP: a corrupt file, not a failure to read it.
            throw new Failure("The APK is not a well-formed ZIP file", e);
        } catch (IOException e) {
            // Opening or reading the file failed: an infrastructure failure, never a verdict on the content.
            throw new java.io.UncheckedIOException(e);
        }
    }

    private static int compareDexNames(String a, String b) {
        return Integer.compare(dexIndex(a), dexIndex(b));
    }

    private static int dexIndex(String name) {
        String digits = name.substring("classes".length(), name.length() - ".dex".length());
        return digits.isEmpty() ? 1 : Integer.parseInt(digits);
    }

    /**
     * Reads every entry through the central directory and again through the local headers: unique names, the
     * same entries in both, sizes and CRC-32 of the actual data matching both records.
     */
    private static void checkZip(File apk, Map<String, byte[]> dex) throws IOException {
        Map<String, ZipEntry> central = new HashMap<>();
        try (ZipFile zip = new ZipFile(apk)) {
            for (ZipEntry entry : Collections.list(zip.entries())) {
                if (central.put(entry.getName(), entry) != null) throw new Failure("Duplicate ZIP entry " + entry.getName());
                byte[] data;
                try (InputStream in = zip.getInputStream(entry)) {
                    data = in.readAllBytes();
                }
                checkEntry(entry, data);
                if (APK_DEX.matcher(entry.getName()).matches()) dex.put(entry.getName(), data);
            }
        }
        Set<String> local = new HashSet<>();
        try (ZipInputStream in = new ZipInputStream(Files.newInputStream(apk.toPath()))) {
            for (ZipEntry entry = in.getNextEntry(); entry != null; entry = in.getNextEntry()) {
                if (!local.add(entry.getName())) throw new Failure("Duplicate local ZIP entry " + entry.getName());
                ZipEntry record = central.get(entry.getName());
                if (record == null) throw new Failure("Local ZIP entry without central record " + entry.getName());
                byte[] data = in.readAllBytes();
                checkEntry(record, data);
                if (entry.getMethod() != record.getMethod()) throw new Failure("Compression differs for " + entry.getName());
            }
        }
        if (!local.equals(central.keySet())) throw new Failure("Central directory and local headers differ");
    }

    private static void checkEntry(ZipEntry entry, byte[] data) {
        java.util.zip.CRC32 crc = new java.util.zip.CRC32();
        crc.update(data);
        if (entry.getSize() != data.length || entry.getCrc() != crc.getValue()) {
            throw new Failure("Size or CRC mismatch for " + entry.getName());
        }
    }

    private static byte[] read(File file) {
        try {
            return Files.readAllBytes(file.toPath());
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    /**
     * Verifies one DEX image.
     *
     * @return The class descriptors it defines.
     */
    static List<String> verifyDex(String name, byte[] bytes) {
        try {
            checkHeader(bytes);
            var handlerTargets = DexStructure.check(bytes);
            DexBackedDexFile dex = DexBackedDexFile.fromInputStream(null, new ByteArrayInputStream(bytes));
            return new Traversal(dex, handlerTargets).run();
        } catch (Failure e) {
            throw new Failure(name + ": " + e.getMessage(), e.getCause());
        } catch (RuntimeException | IOException | StackOverflowError e) {
            throw new Failure(name + ": malformed DEX (" + e.getClass().getSimpleName() + ")", e);
        }
    }

    private static void checkHeader(byte[] bytes) {
        if (bytes.length < HEADER_SIZE) throw new Failure("Shorter than a DEX header");
        if (!HeaderItem.verifyMagic(bytes, 0)) throw new Failure("Bad magic or unsupported version");
        int version = HeaderItem.getVersion(bytes, 0);
        if (version < 35 || version > 39) throw new Failure("Unsupported DEX version " + version);
        ByteBuffer header = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        if (header.getInt(HeaderItem.ENDIAN_TAG_OFFSET) != ENDIAN_CONSTANT) throw new Failure("Bad endian tag");
        if (header.getInt(HeaderItem.HEADER_SIZE_OFFSET) != HEADER_SIZE) throw new Failure("Bad header size");
        if (Integer.toUnsignedLong(header.getInt(HeaderItem.FILE_SIZE_OFFSET)) != bytes.length) throw new Failure("Bad file size");

        Adler32 adler = new Adler32();
        adler.update(bytes, HeaderItem.CHECKSUM_DATA_START_OFFSET, bytes.length - HeaderItem.CHECKSUM_DATA_START_OFFSET);
        if ((int) adler.getValue() != header.getInt(HeaderItem.CHECKSUM_OFFSET)) throw new Failure("Bad Adler32 checksum");

        try {
            MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
            sha1.update(bytes, HeaderItem.SIGNATURE_DATA_START_OFFSET, bytes.length - HeaderItem.SIGNATURE_DATA_START_OFFSET);
            byte[] expected = Arrays.copyOfRange(bytes, HeaderItem.SIGNATURE_OFFSET, HeaderItem.SIGNATURE_OFFSET + HeaderItem.SIGNATURE_SIZE);
            if (!Arrays.equals(sha1.digest(), expected)) throw new Failure("Bad SHA-1 signature");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Walks one DEX file, resolving everything that can be resolved. */
    private static final class Traversal {
        private final DexBackedDexFile dex;
        private final DexBuffer code;
        private final int[] sectionSizes = new int[7];

        private final Map<Integer, Set<Integer>> pendingHandlers;

        Traversal(DexBackedDexFile dex, Map<Integer, Set<Integer>> handlerTargets) {
            this.pendingHandlers = handlerTargets;
            this.dex = dex;
            this.code = dex.getDataBuffer();
            sectionSizes[ReferenceType.STRING] = dex.getStringSection().size();
            sectionSizes[ReferenceType.TYPE] = dex.getTypeSection().size();
            sectionSizes[ReferenceType.FIELD] = dex.getFieldSection().size();
            sectionSizes[ReferenceType.METHOD] = dex.getMethodSection().size();
            sectionSizes[ReferenceType.METHOD_PROTO] = dex.getProtoSection().size();
            sectionSizes[ReferenceType.CALL_SITE] = dex.getCallSiteSection().size();
            sectionSizes[ReferenceType.METHOD_HANDLE] = dex.getMethodHandleSection().size();
        }

        List<String> run() {
            Set<String> types = new HashSet<>();
            List<String> ordered = new java.util.ArrayList<>();
            int count = 0;
            for (DexBackedClassDef classDef : dex.getClasses()) {
                count++;
                String type = classDef.getType();
                descriptor(type);
                if (!types.add(type)) throw new Failure("Duplicate class " + type);
                ordered.add(type);
                if (classDef.getSuperclass() != null) descriptor(classDef.getSuperclass());
                for (String type2 : classDef.getInterfaces()) descriptor(type2);
                classDef.getSourceFile();
                annotations(classDef.getAnnotations());
                for (Field field : classDef.getFields()) field(field);
                for (Method method : classDef.getMethods()) method(method);
            }
            if (count != dex.getClassSection().size()) throw new Failure("Class count differs from the header");
            if (!pendingHandlers.isEmpty()) throw new Failure("Unverified catch handlers");
            return ordered;
        }

        private void field(Field field) {
            field.getDefiningClass();
            if (field.getName().isEmpty()) throw new Failure("Empty field name");
            descriptor(field.getType());
            annotations(field.getAnnotations());
            if (field.getInitialValue() != null) value(field.getInitialValue());
        }

        private void method(Method method) {
            if (method.getName().isEmpty()) throw new Failure("Empty method name");
            descriptor(method.getReturnType());
            annotations(method.getAnnotations());
            for (MethodParameter parameter : method.getParameters()) {
                descriptor(parameter.getType());
                parameter.getName();
                annotations(parameter.getAnnotations());
            }
            MethodImplementation implementation = method.getImplementation();
            if (implementation != null) code(implementation);
        }

        private void code(MethodImplementation implementation) {
            int registers = implementation.getRegisterCount();
            // code_item: registers_size, ins_size, outs_size, tries_size, debug_info_off, insns_size, then insns.
            int codeOffset = ((DexBackedMethodImplementation) implementation).getInstructionsStartOffset() - 16;
            int outs = code.readUshort(codeOffset + 4);
            Map<Integer, Instruction> byAddress = new HashMap<>();
            int address = 0;
            for (Instruction instruction : implementation.getInstructions()) {
                Opcode opcode = instruction.getOpcode();
                // dexlib2 decodes a reserved opcode value as an UnknownInstruction that may report a valid opcode.
                if (instruction instanceof com.android.tools.smali.dexlib2.iface.instruction.formats.UnknownInstruction
                        || opcode == null || opcode.odexOnly() || opcode.format == Format.UnresolvedOdexInstruction
                        || !rawOpcodeMatches(instruction)) {
                    throw new Failure("Unknown or odex-only opcode");
                }
                byAddress.put(address, instruction);
                registers(instruction, registers);
                invokeWords(instruction, outs);
                if (instruction instanceof ReferenceInstruction reference) references(reference);
                address += instruction.getCodeUnits();
            }
            int end = address;
            if (end == 0) throw new Failure("Empty code item");

            for (Map.Entry<Integer, Instruction> entry : byAddress.entrySet()) {
                int at = entry.getKey();
                Instruction instruction = entry.getValue();
                if (!(instruction instanceof OffsetInstruction offset)) continue;
                int target = at + offset.getCodeOffset();
                Instruction targeted = byAddress.get(target);
                Format format = instruction.getOpcode().format;
                switch (instruction.getOpcode()) {
                    case PACKED_SWITCH, SPARSE_SWITCH -> {
                        Format expected = instruction.getOpcode() == Opcode.PACKED_SWITCH ? Format.PackedSwitchPayload : Format.SparseSwitchPayload;
                        if (targeted == null || targeted.getOpcode().format != expected) throw new Failure("Bad switch payload");
                        for (SwitchElement element : ((SwitchPayload) targeted).getSwitchElements()) {
                            branch(byAddress, at + element.getOffset());
                        }
                    }
                    case FILL_ARRAY_DATA -> {
                        if (targeted == null || targeted.getOpcode().format != Format.ArrayPayload) throw new Failure("Bad array payload");
                    }
                    default -> {
                        if (format.isPayloadFormat) throw new Failure("Unexpected payload format");
                        branch(byAddress, target);
                    }
                }
            }

            // dexlib2 exposes only handlers selected by a try_item. Check the entire encoded list once per code_item.
            Set<Integer> targets = pendingHandlers.remove(codeOffset);
            if (targets != null) {
                for (int target : targets) branch(byAddress, target);
            }
            for (TryBlock<? extends ExceptionHandler> tryBlock : implementation.getTryBlocks()) {
                int start = tryBlock.getStartCodeAddress();
                int units = tryBlock.getCodeUnitCount();
                // The exclusive end may be just past the last instruction, but never inside one.
                if (units <= 0 || start < 0 || units > end - start || !byAddress.containsKey(start)
                        || (start + units != end && !byAddress.containsKey(start + units))) {
                    throw new Failure("Bad try range");
                }
                for (ExceptionHandler handler : tryBlock.getExceptionHandlers()) {
                    if (handler.getExceptionType() != null) descriptor(handler.getExceptionType());
                    branch(byAddress, handler.getHandlerCodeAddress());
                }
            }
            for (DebugItem item : implementation.getDebugItems()) {
                int at = item.getCodeAddress();
                if (at < 0 || at > end) throw new Failure("Debug item outside the code");
                if (item instanceof com.android.tools.smali.dexlib2.iface.debug.LocalInfo local) {
                    if (local.getType() != null) descriptor(local.getType());
                    local.getName();
                    local.getSignature();
                }
                if (item instanceof com.android.tools.smali.dexlib2.iface.debug.SetSourceFile source) source.getSourceFile();
            }
        }

        /** The opcode byte in the code is the one this opcode has in this DEX version. Payloads start with 0x00. */
        private boolean rawOpcodeMatches(Instruction instruction) {
            if (!(instruction instanceof DexBackedInstruction backed)) return false;
            int raw = code.readUbyte(backed.instructionStart);
            if (instruction.getOpcode().format.isPayloadFormat) return raw == 0;
            return dex.getOpcodes().getOpcodeByValue(raw) == instruction.getOpcode();
        }

        private static void branch(Map<Integer, Instruction> byAddress, int target) {
            Instruction targeted = byAddress.get(target);
            if (targeted == null || targeted.getOpcode().format.isPayloadFormat) throw new Failure("Branch outside the instructions");
        }

        private static void registers(Instruction instruction, int registers) {
            wideRegisters(instruction, registers);
            if (instruction instanceof OneRegisterInstruction one) register(one.getRegisterA(), registers);
            if (instruction instanceof TwoRegisterInstruction two) register(two.getRegisterB(), registers);
            if (instruction instanceof ThreeRegisterInstruction three) register(three.getRegisterC(), registers);
            if (instruction instanceof FiveRegisterInstruction five) {
                int[] used = {five.getRegisterC(), five.getRegisterD(), five.getRegisterE(), five.getRegisterF(), five.getRegisterG()};
                if (five.getRegisterCount() > 5) throw new Failure("Bad register count");
                for (int i = 0; i < five.getRegisterCount(); i++) register(used[i], registers);
            }
            if (instruction instanceof RegisterRangeInstruction range) {
                if (range.getRegisterCount() > 0) register(range.getStartRegister() + range.getRegisterCount() - 1, registers);
            }
        }

        private static void register(int register, int registers) {
            if (register < 0 || register >= registers) throw new Failure("Register out of range");
        }

        /**
         * The high register (vN+1) of every wide operand vN is in range: the destination of each opcode dexlib2
         * marks as setting a wide register, and the wide sources of {@link #WIDE_SOURCES}.
         */
        private static void wideRegisters(Instruction instruction, int registers) {
            Opcode opcode = instruction.getOpcode();
            if (opcode.setsWideRegister()) wide(((OneRegisterInstruction) instruction).getRegisterA(), registers);
            String operands = WIDE_SOURCES.get(opcode);
            if (operands == null) return;
            if (operands.contains("A")) wide(((OneRegisterInstruction) instruction).getRegisterA(), registers);
            if (operands.contains("B")) wide(((TwoRegisterInstruction) instruction).getRegisterB(), registers);
            if (operands.contains("C")) wide(((ThreeRegisterInstruction) instruction).getRegisterC(), registers);
        }

        private static void wide(int register, int registers) {
            if (register < 0 || register + 1 >= registers) throw new Failure("Wide register pair out of range");
        }

        /** An invoke's argument words (formats 35c, 3rc, 45cc and 4rcc) fit the method's outgoing argument area. */
        private static void invokeWords(Instruction instruction, int outs) {
            if (!instruction.getOpcode().name.startsWith("invoke-")) return;
            int words = switch (instruction.getOpcode().format) {
                case Format35c, Format45cc -> ((FiveRegisterInstruction) instruction).getRegisterCount();
                case Format3rc, Format4rcc -> ((RegisterRangeInstruction) instruction).getRegisterCount();
                default -> 0;
            };
            if (words > outs) throw new Failure("Invoke argument words exceed outs_size");
        }

        /** Checks the raw index of each reference against its section, then resolves it. */
        private void references(ReferenceInstruction instruction) {
            Opcode opcode = instruction.getOpcode();
            int start = ((DexBackedInstruction) instruction).instructionStart;
            switch (opcode.format) {
                case Format21c, Format22c, Format35c, Format3rc -> index(opcode.referenceType, code.readUshort(start + 2));
                case Format31c -> index(opcode.referenceType, code.readSmallUint(start + 2));
                case Format45cc, Format4rcc -> {
                    index(opcode.referenceType, code.readUshort(start + 2));
                    index(opcode.referenceType2, code.readUshort(start + 6));
                }
                default -> throw new Failure("Unexpected reference format " + opcode.format);
            }
            reference(instruction.getReference());
            if (instruction instanceof DualReferenceInstruction dual) reference(dual.getReference2());
        }

        private void index(int referenceType, int index) {
            if (referenceType < 0 || referenceType >= sectionSizes.length) throw new Failure("Unknown reference type");
            if (index < 0 || index >= sectionSizes[referenceType]) throw new Failure("Reference index out of range");
        }

        private void reference(Reference reference) {
            try {
                reference.validateReference();
            } catch (Reference.InvalidReferenceException e) {
                throw new Failure("Invalid reference", e);
            }
            if (reference instanceof StringReference string) {
                string.getString();
            } else if (reference instanceof TypeReference type) {
                descriptor(type.getType());
            } else if (reference instanceof FieldReference field) {
                descriptor(field.getDefiningClass());
                field.getName();
                descriptor(field.getType());
            } else if (reference instanceof MethodReference method) {
                descriptor(method.getDefiningClass());
                method.getName();
                for (CharSequence parameter : method.getParameterTypes()) descriptor(parameter.toString());
                descriptor(method.getReturnType());
            } else if (reference instanceof MethodProtoReference proto) {
                for (CharSequence parameter : proto.getParameterTypes()) descriptor(parameter.toString());
                descriptor(proto.getReturnType());
            } else if (reference instanceof MethodHandleReference handle) {
                reference(handle.getMemberReference());
            } else if (reference instanceof CallSiteReference callSite) {
                callSite.getName();
                reference(callSite.getMethodHandle());
                callSite.getMethodName();
                reference(callSite.getMethodProto());
                for (EncodedValue argument : callSite.getExtraArguments()) value(argument);
            } else {
                throw new Failure("Unknown reference kind");
            }
        }

        private void annotations(Set<? extends Annotation> annotations) {
            for (Annotation annotation : annotations) {
                descriptor(annotation.getType());
                annotation.getVisibility();
                for (AnnotationElement element : annotation.getElements()) {
                    element.getName();
                    value(element.getValue());
                }
            }
        }

        private void value(EncodedValue value) {
            if (value instanceof ArrayEncodedValue array) {
                for (EncodedValue item : array.getValue()) value(item);
            } else if (value instanceof AnnotationEncodedValue annotation) {
                descriptor(annotation.getType());
                for (AnnotationElement element : annotation.getElements()) {
                    element.getName();
                    value(element.getValue());
                }
            } else if (value instanceof StringEncodedValue string) {
                string.getValue();
            } else if (value instanceof TypeEncodedValue type) {
                descriptor(type.getValue());
            } else if (value instanceof FieldEncodedValue field) {
                reference(field.getValue());
            } else if (value instanceof EnumEncodedValue enumValue) {
                reference(enumValue.getValue());
            } else if (value instanceof MethodEncodedValue method) {
                reference(method.getValue());
            } else if (value instanceof MethodTypeEncodedValue methodType) {
                reference(methodType.getValue());
            } else if (value instanceof MethodHandleEncodedValue methodHandle) {
                reference(methodHandle.getValue());
            } else {
                value.hashCode();
            }
        }

        private static void descriptor(String descriptor) {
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
    }
}
