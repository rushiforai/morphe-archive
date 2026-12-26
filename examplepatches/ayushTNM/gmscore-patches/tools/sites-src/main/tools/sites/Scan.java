package tools.sites;

import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedClassDef;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.Annotation;
import com.android.tools.smali.dexlib2.iface.AnnotationElement;
import com.android.tools.smali.dexlib2.iface.ExceptionHandler;
import com.android.tools.smali.dexlib2.iface.Field;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.MethodImplementation;
import com.android.tools.smali.dexlib2.iface.MethodParameter;
import com.android.tools.smali.dexlib2.iface.TryBlock;
import com.android.tools.smali.dexlib2.iface.debug.DebugItem;
import com.android.tools.smali.dexlib2.iface.debug.LocalInfo;
import com.android.tools.smali.dexlib2.iface.debug.SetSourceFile;
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.SwitchElement;
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.reference.CallSiteReference;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;
import com.android.tools.smali.dexlib2.iface.reference.TypeReference;
import com.android.tools.smali.dexlib2.iface.value.AnnotationEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.ArrayEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.EncodedValue;
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Read-only scan of the six source DEX (Ledger v1): every physical occurrence of a counts-domain value as a
 * `const-string`, `const-string/jumbo`, static value, annotation value or call-site argument, plus derived
 * `constructed` and `reflection` observations at assembly and reflective sinks whose value a block-local constant
 * resolution proves to be a domain value. It reports pool-only domain strings and every assembly that mixes a domain
 * part with anything else, so the inventory can explain them. It writes nothing.
 */
final class Scan {
    /** A part of a resolved string: a `const-string` at an instruction, or the app's runtime package name. */
    record Part(String source, String locator, String value) {
        static final String CONST = "const";
        static final String PACKAGE = "package";
        /** The application ID as the default argument of a resolved `Bundle.getString(key, default)` (ruling bytecode-1 Q2 rule 2). */
        static final String DEFAULT = "default";
    }

    /** One site or observation the scan found. `ordinal` follows traversal order per (dex, class, member, kind, before). */
    record Found(String dex, String cls, String member, String kind, int ordinal, String locator, String before, List<Part> parts) {
        String key() {
            return Ledger.key(dex, cls, member, kind, locator);
        }
    }

    /** An assembly or reflective sink that touches the domain but is not an observation, for the routing record. */
    record Related(String dex, String cls, String member, String locator, String sink, String resolved, List<Part> parts) {}

    final List<Found> found = new ArrayList<>();
    final List<Related> related = new ArrayList<>();
    /** Per DEX: domain strings in the string pool with no physical site there, and whether debug info names them. */
    final Map<String, TreeMap<String, String>> poolOnly = new TreeMap<>();

    private final Domain domain;
    private final Set<String> values;
    private final Map<String, String> superclasses = new HashMap<>();
    /** Direct and static methods of the six DEX by `Lcls;->name(params)ret`, for following a builder argument (rule 1). */
    private final Map<String, Method> methods = new HashMap<>();
    /** Rule switches for the mutation proofs; always true in production. */
    static boolean builderEscapeRule = true;
    static boolean defaultInputRule = true;

    private Scan(Domain domain) {
        this.domain = domain;
        this.values = domain.values;
    }

    static Scan of(Input input, Domain domain) throws IOException {
        Scan scan = new Scan(domain);
        List<DexBackedDexFile> files = new ArrayList<>();
        for (String name : Pins.DEX) {
            DexBackedDexFile dex = DexBackedDexFile.fromInputStream(null, new ByteArrayInputStream(input.entry(name)));
            files.add(dex);
            for (DexBackedClassDef classDef : dex.getClasses()) {
                scan.superclasses.putIfAbsent(classDef.getType(), classDef.getSuperclass());
                for (Method method : classDef.getDirectMethods()) {
                    scan.methods.putIfAbsent(classDef.getType() + "->" + method.getName() + "(" + String.join("", method.getParameterTypes()) + ")" + method.getReturnType(), method);
                }
            }
        }
        for (int i = 0; i < files.size(); i++) scan.dex(Pins.DEX.get(i), files.get(i));
        return scan;
    }

    private void dex(String dex, DexBackedDexFile file) {
        Map<String, Integer> ordinals = new HashMap<>();
        Set<String> siteValues = new HashSet<>();
        Set<String> debugStrings = new HashSet<>();
        for (DexBackedClassDef classDef : file.getClasses()) {
            String cls = classDef.getType();
            annotations(dex, cls, "<class>", "class", classDef.getAnnotations(), ordinals, siteValues);
            for (Field field : classDef.getFields()) {
                String member = field.getName() + ":" + field.getType();
                EncodedValue initial = field.getInitialValue();
                if (initial != null) encoded(dex, cls, member, "static-value", "field", initial, ordinals, siteValues);
                annotations(dex, cls, member, "field", field.getAnnotations(), ordinals, siteValues);
            }
            for (Method method : classDef.getMethods()) {
                String member = method.getName() + "(" + String.join("", method.getParameterTypes()) + ")" + method.getReturnType();
                annotations(dex, cls, member, "method", method.getAnnotations(), ordinals, siteValues);
                List<? extends MethodParameter> parameters = method.getParameters();
                for (int p = 0; p < parameters.size(); p++) {
                    annotations(dex, cls, member, "param:" + p, parameters.get(p).getAnnotations(), ordinals, siteValues);
                }
                MethodImplementation implementation = method.getImplementation();
                if (implementation == null) continue;
                code(dex, cls, member, implementation, ordinals, siteValues);
                for (DebugItem item : implementation.getDebugItems()) {
                    if (item instanceof LocalInfo local) {
                        if (local.getName() != null) debugStrings.add(local.getName());
                        if (local.getSignature() != null) debugStrings.add(local.getSignature());
                    }
                    if (item instanceof SetSourceFile source && source.getSourceFile() != null) debugStrings.add(source.getSourceFile());
                }
            }
            if (classDef.getSourceFile() != null) debugStrings.add(classDef.getSourceFile());
        }
        TreeMap<String, String> pool = new TreeMap<>();
        for (String string : file.getStringSection()) {
            if (values.contains(string) && !siteValues.contains(string)) {
                pool.put(string, debugStrings.contains(string) ? "debug" : "unreferenced-by-code");
            }
        }
        poolOnly.put(dex, pool);
    }

    private void add(String dex, String cls, String member, String kind, String locator, String before, List<Part> parts, Map<String, Integer> ordinals, Set<String> siteValues) {
        String group = String.join("\u0000", dex, cls, member, kind, before);
        int ordinal = ordinals.merge(group, 1, Integer::sum) - 1;
        found.add(new Found(dex, cls, member, kind, ordinal, locator, before, List.copyOf(parts)));
        if (Pins.PHYSICAL.contains(kind)) siteValues.add(before);
    }

    private void annotations(String dex, String cls, String member, String owner, Set<? extends Annotation> annotations, Map<String, Integer> ordinals, Set<String> siteValues) {
        for (Annotation annotation : annotations) {
            String path = "annotation/" + Ledger.escape(owner) + "/" + Ledger.escape(annotation.getType());
            for (AnnotationElement element : sortedElements(annotation.getElements())) {
                encoded(dex, cls, member, "annotation", path + "/" + Ledger.escape(element.getName()), element.getValue(), ordinals, siteValues);
            }
        }
    }

    private static List<AnnotationElement> sortedElements(Set<? extends AnnotationElement> elements) {
        List<AnnotationElement> sorted = new ArrayList<>(elements);
        sorted.sort((a, b) -> a.getName().compareTo(b.getName()));
        return sorted;
    }

    /** Visits [value] recursively: arrays by index, nested annotations by type and element name. */
    private void encoded(String dex, String cls, String member, String kind, String locator, EncodedValue value, Map<String, Integer> ordinals, Set<String> siteValues) {
        if (value instanceof StringEncodedValue string) {
            if (values.contains(string.getValue())) {
                add(dex, cls, member, kind, locator, string.getValue(), List.of(new Part(Part.CONST, locator, string.getValue())), ordinals, siteValues);
            }
        } else if (value instanceof ArrayEncodedValue array) {
            List<? extends EncodedValue> items = array.getValue();
            for (int i = 0; i < items.size(); i++) encoded(dex, cls, member, kind, locator + "/" + i, items.get(i), ordinals, siteValues);
        } else if (value instanceof AnnotationEncodedValue nested) {
            String path = locator + "/" + Ledger.escape(nested.getType());
            for (AnnotationElement element : sortedElements(nested.getElements())) {
                encoded(dex, cls, member, kind, path + "/" + Ledger.escape(element.getName()), element.getValue(), ordinals, siteValues);
            }
        }
    }

    // ---- code ----

    /** A tracked register value: a resolved string (parts, null when unknown) or a StringBuilder object. */
    private record Value(List<Part> parts, Integer builder) {}

    private void code(String dex, String cls, String member, MethodImplementation implementation, Map<String, Integer> ordinals, Set<String> siteValues) {
        List<Instruction> instructions = new ArrayList<>();
        for (Instruction instruction : implementation.getInstructions()) instructions.add(instruction);
        Map<Integer, Integer> indexAt = new HashMap<>();
        int[] addresses = new int[instructions.size()];
        int address = 0;
        for (int i = 0; i < instructions.size(); i++) {
            addresses[i] = address;
            indexAt.put(address, i);
            address += instructions.get(i).getCodeUnits();
        }
        Set<Integer> boundaries = boundaries(instructions, addresses, indexAt, implementation);

        Map<Integer, Value> registers = new HashMap<>();
        Map<Integer, List<Part>> builders = new HashMap<>();
        opaque.clear();
        Value result = null;
        Flow flow = new Flow(instructions, addresses, indexAt, implementation);
        int nextBuilder = 0;
        for (int i = 0; i < instructions.size(); i++) {
            Instruction instruction = instructions.get(i);
            Opcode opcode = instruction.getOpcode();
            String locator = "insn/" + i;
            if (boundaries.contains(i)) {
                registers.clear();
                builders.clear();
                opaque.clear();
                result = null;
            }
            Value pending = null;
            switch (opcode) {
                case CONST_STRING, CONST_STRING_JUMBO -> {
                    String value = ((StringReference) ((ReferenceInstruction) instruction).getReference()).getString();
                    String kind = opcode == Opcode.CONST_STRING ? "const-string" : "const-string/jumbo";
                    if (values.contains(value)) add(dex, cls, member, kind, locator, value, List.of(new Part(Part.CONST, locator, value)), ordinals, siteValues);
                    registers.put(((OneRegisterInstruction) instruction).getRegisterA(), new Value(List.of(new Part(Part.CONST, locator, value)), null));
                    continue;
                }
                case NEW_INSTANCE -> {
                    String type = ((TypeReference) ((ReferenceInstruction) instruction).getReference()).getType();
                    int register = ((OneRegisterInstruction) instruction).getRegisterA();
                    if (type.equals("Ljava/lang/StringBuilder;")) {
                        builders.put(nextBuilder, null);
                        registers.put(register, new Value(null, nextBuilder++));
                    } else {
                        registers.remove(register);
                    }
                    continue;
                }
                case MOVE_OBJECT, MOVE_OBJECT_FROM16, MOVE_OBJECT_16 -> {
                    TwoRegisterInstruction move = (TwoRegisterInstruction) instruction;
                    Value value = registers.get(move.getRegisterB());
                    if (value == null) registers.remove(move.getRegisterA());
                    else registers.put(move.getRegisterA(), value);
                    continue;
                }
                case MOVE_RESULT_OBJECT -> {
                    int register = ((OneRegisterInstruction) instruction).getRegisterA();
                    if (result == null) registers.remove(register);
                    else registers.put(register, result);
                    result = null;
                    continue;
                }
                case INVOKE_CUSTOM, INVOKE_CUSTOM_RANGE -> {
                    CallSiteReference site = (CallSiteReference) ((ReferenceInstruction) instruction).getReference();
                    callSite(dex, cls, member, locator, site, ordinals, siteValues);
                    for (int register : arguments(instruction)) escape(registers, builders, register, null);
                }
                case RETURN_OBJECT -> escape(registers, builders, ((OneRegisterInstruction) instruction).getRegisterA(), null);
                case IPUT_OBJECT, SPUT_OBJECT, APUT_OBJECT, IPUT_OBJECT_VOLATILE, SPUT_OBJECT_VOLATILE -> escape(registers, builders, ((OneRegisterInstruction) instruction).getRegisterA(), null);
                case FILLED_NEW_ARRAY, FILLED_NEW_ARRAY_RANGE -> {
                    for (int register : arguments(instruction)) escape(registers, builders, register, null);
                }
                default -> {
                    if (instruction instanceof ReferenceInstruction reference && reference.getReference() instanceof MethodReference method && opcode.name.startsWith("invoke")) {
                        int[] args = arguments(instruction);
                        escapeArguments(dex, cls, member, locator, opcode, method, args, registers, builders);
                        pending = invoke(dex, cls, member, locator, i, flow, method, args, registers, builders, ordinals, siteValues);
                    }
                }
            }
            if (opcode.setsRegister() && instruction instanceof OneRegisterInstruction written) {
                registers.remove(written.getRegisterA());
                if (opcode.setsWideRegister()) registers.remove(written.getRegisterA() + 1);
            }
            result = pending;
        }
    }

    /** Instruction indexes where block-local state must be dropped: jump, switch and handler targets. */
    private static Set<Integer> boundaries(List<Instruction> instructions, int[] addresses, Map<Integer, Integer> indexAt, MethodImplementation implementation) {
        Set<Integer> out = new HashSet<>();
        for (int i = 0; i < instructions.size(); i++) {
            Instruction instruction = instructions.get(i);
            if (instruction instanceof OffsetInstruction offset) {
                int target = addresses[i] + offset.getCodeOffset();
                Integer index = indexAt.get(target);
                if (instruction.getOpcode() == Opcode.PACKED_SWITCH || instruction.getOpcode() == Opcode.SPARSE_SWITCH) {
                    if (index != null && instructions.get(index) instanceof SwitchPayload payload) {
                        for (SwitchElement element : payload.getSwitchElements()) {
                            Integer to = indexAt.get(addresses[i] + element.getOffset());
                            if (to != null) out.add(to);
                        }
                    }
                } else if (index != null) {
                    out.add(index);
                }
                if (i + 1 < instructions.size()) out.add(i + 1);
            }
        }
        for (TryBlock<? extends ExceptionHandler> block : implementation.getTryBlocks()) {
            for (ExceptionHandler handler : block.getExceptionHandlers()) {
                Integer index = indexAt.get(handler.getHandlerCodeAddress());
                if (index != null) out.add(index);
            }
        }
        return out;
    }

    private static int[] arguments(Instruction instruction) {
        if (instruction instanceof FiveRegisterInstruction five) {
            int[] all = {five.getRegisterC(), five.getRegisterD(), five.getRegisterE(), five.getRegisterF(), five.getRegisterG()};
            int[] out = new int[five.getRegisterCount()];
            System.arraycopy(all, 0, out, 0, out.length);
            return out;
        }
        RegisterRangeInstruction range = (RegisterRangeInstruction) instruction;
        int[] out = new int[range.getRegisterCount()];
        for (int k = 0; k < out.length; k++) out[k] = range.getStartRegister() + k;
        return out;
    }

    // ---- rule 1: builder escape ----

    /** Opaque builders of the current block and their parts known when they became opaque (null when none were). */
    private final Map<Integer, List<Part>> opaque = new HashMap<>();

    private static boolean ownBuilderCall(String owner, String signature) {
        return owner.equals("Ljava/lang/StringBuilder;")
                && (signature.startsWith("<init>(") || signature.startsWith("append(") || signature.equals("toString()Ljava/lang/String;"));
    }

    /**
     * A builder that is an argument of any invoke other than its own `<init>`, `append*` and `toString` escapes: the
     * scan follows a direct or static callee of the six DEX whose effect on that parameter is a straight-line append of
     * resolvable values, or else makes the builder opaque.
     */
    private void escapeArguments(String dex, String cls, String member, String locator, Opcode opcode, MethodReference method, int[] args, Map<Integer, Value> registers, Map<Integer, List<Part>> builders) {
        String owner = method.getDefiningClass();
        String signature = method.getName() + "(" + String.join("", method.getParameterTypes()) + ")" + method.getReturnType();
        boolean own = ownBuilderCall(owner, signature);
        for (int k = 0; k < args.length; k++) {
            if (own && k == 0) continue;
            Value value = registers.get(args[k]);
            if (value == null || value.builder == null) continue;
            if (!builderEscapeRule) continue;
            List<Part> followed = null;
            if (!opaque.containsKey(value.builder) && builders.get(value.builder) != null
                    && (opcode == Opcode.INVOKE_STATIC || opcode == Opcode.INVOKE_STATIC_RANGE || opcode == Opcode.INVOKE_DIRECT || opcode == Opcode.INVOKE_DIRECT_RANGE)) {
                followed = follow(owner + "->" + signature, method, k, opcode == Opcode.INVOKE_STATIC || opcode == Opcode.INVOKE_STATIC_RANGE, locator);
            }
            if (followed != null) builders.put(value.builder, concat(builders.get(value.builder), followed));
            else escape(registers, builders, args[k], null);
        }
    }

    /** Makes the builder held by [register], if any, opaque. */
    private void escape(Map<Integer, Value> registers, Map<Integer, List<Part>> builders, int register, List<Part> known) {
        if (!builderEscapeRule) return;
        Value value = registers.get(register);
        if (value == null || value.builder == null) return;
        if (!opaque.containsKey(value.builder)) opaque.put(value.builder, known != null ? known : builders.get(value.builder));
        builders.put(value.builder, null);
    }

    /**
     * The parts a callee appends to its builder parameter [argument] when its whole body is straight-line (no branch,
     * switch or try) and every use of that parameter is `append` of a resolvable string with the parameter as receiver;
     * null otherwise (depth 1: the callee's own builder arguments are never followed further).
     */
    private List<Part> follow(String key, MethodReference reference, int argument, boolean isStatic, String callLocator) {
        Method callee = methods.get(key);
        if (callee == null || callee.getImplementation() == null) return null;
        MethodImplementation body = callee.getImplementation();
        if (body.getTryBlocks().iterator().hasNext()) return null;
        int[] words = new int[reference.getParameterTypes().size() + (isStatic ? 0 : 1)];
        int w = 0;
        int position = 0;
        if (!isStatic) words[position++] = w++;
        for (CharSequence type : reference.getParameterTypes()) {
            words[position++] = w;
            w += (type.charAt(0) == 'J' || type.charAt(0) == 'D') ? 2 : 1;
        }
        int parameter = body.getRegisterCount() - w + words[argument];
        Map<Integer, Part> constants = new HashMap<>();
        List<Part> out = new ArrayList<>();
        int index = 0;
        boolean afterAppend = false;
        for (Instruction instruction : body.getInstructions()) {
            String at = callLocator + ">" + key + "/insn/" + index;
            index++;
            Opcode opcode = instruction.getOpcode();
            if (instruction instanceof OffsetInstruction || opcode == Opcode.THROW) return null;
            if (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) {
                int register = ((OneRegisterInstruction) instruction).getRegisterA();
                if (register == parameter) return null;
                constants.put(register, new Part(Part.CONST, at, ((StringReference) ((ReferenceInstruction) instruction).getReference()).getString()));
                afterAppend = false;
                continue;
            }
            if (opcode == Opcode.MOVE_RESULT_OBJECT && afterAppend) {
                int register = ((OneRegisterInstruction) instruction).getRegisterA();
                if (register == parameter) { afterAppend = false; continue; }
                return null;
            }
            afterAppend = false;
            if (instruction instanceof ReferenceInstruction ri && ri.getReference() instanceof MethodReference m && opcode.name.startsWith("invoke")) {
                int[] args = arguments(instruction);
                boolean uses = false;
                for (int a : args) if (a == parameter) uses = true;
                String signature = m.getName() + "(" + String.join("", m.getParameterTypes()) + ")" + m.getReturnType();
                if (uses) {
                    if (!m.getDefiningClass().equals("Ljava/lang/StringBuilder;") || !signature.startsWith("append(Ljava/lang/") || args.length != 2 || args[0] != parameter || args[1] == parameter) return null;
                    Part part = constants.get(args[1]);
                    if (part == null) return null;
                    out.add(part);
                    afterAppend = true;
                    continue;
                }
                for (int a : args) constants.remove(a);
                continue;
            }
            if (opcode == Opcode.RETURN_VOID) continue;
            if (opcode == Opcode.RETURN_OBJECT && ((OneRegisterInstruction) instruction).getRegisterA() == parameter) continue;
            for (int register : registersOf(instruction)) if (register == parameter) return null;
            if (opcode.setsRegister() && instruction instanceof OneRegisterInstruction written) {
                constants.remove(written.getRegisterA());
                if (opcode.setsWideRegister()) constants.remove(written.getRegisterA() + 1);
            }
        }
        return out;
    }

    private static List<Integer> registersOf(Instruction instruction) {
        List<Integer> out = new ArrayList<>();
        if (instruction instanceof FiveRegisterInstruction || instruction instanceof RegisterRangeInstruction) {
            for (int r : arguments(instruction)) out.add(r);
            return out;
        }
        if (instruction instanceof OneRegisterInstruction one) out.add(one.getRegisterA());
        if (instruction instanceof TwoRegisterInstruction two) out.add(two.getRegisterB());
        if (instruction instanceof com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction three) out.add(three.getRegisterC());
        return out;
    }

    // ---- rule 2: defaults as inputs ----

    /** Receiver classes of a `Bundle.getString(key, default)` receiver, from its reaching definitions. */
    enum Source { OWN_META, EMPTY, NULL, FAILURE, OTHER }

    /** Reaching definitions of one register over the method CFG, with exception edges from every instruction in a try range. */
    static final class Flow {
        final List<Instruction> instructions;
        final List<List<Integer>> predecessors = new ArrayList<>();

        Flow(List<Instruction> instructions, int[] addresses, Map<Integer, Integer> indexAt, MethodImplementation implementation) {
            this.instructions = instructions;
            for (int i = 0; i < instructions.size(); i++) predecessors.add(new ArrayList<>());
            for (int i = 0; i < instructions.size(); i++) {
                Instruction instruction = instructions.get(i);
                Opcode opcode = instruction.getOpcode();
                if (instruction instanceof SwitchPayload || opcode.name.endsWith("-payload")) continue;
                boolean falls = !(opcode == Opcode.GOTO || opcode == Opcode.GOTO_16 || opcode == Opcode.GOTO_32 || opcode == Opcode.THROW || opcode.name.startsWith("return"));
                if (falls && i + 1 < instructions.size()) predecessors.get(i + 1).add(i);
                if (instruction instanceof OffsetInstruction offset) {
                    int target = addresses[i] + offset.getCodeOffset();
                    Integer index = indexAt.get(target);
                    if (opcode == Opcode.PACKED_SWITCH || opcode == Opcode.SPARSE_SWITCH) {
                        if (index != null && instructions.get(index) instanceof SwitchPayload payload) {
                            for (SwitchElement element : payload.getSwitchElements()) {
                                Integer to = indexAt.get(addresses[i] + element.getOffset());
                                if (to != null) predecessors.get(to).add(i);
                            }
                        }
                    } else if (index != null) {
                        predecessors.get(index).add(i);
                    }
                }
            }
            for (TryBlock<? extends ExceptionHandler> block : implementation.getTryBlocks()) {
                int start = block.getStartCodeAddress();
                int end = start + block.getCodeUnitCount();
                for (ExceptionHandler handler : block.getExceptionHandlers()) {
                    Integer to = indexAt.get(handler.getHandlerCodeAddress());
                    if (to == null) continue;
                    for (int i = 0; i < instructions.size(); i++) if (addresses[i] >= start && addresses[i] < end) predecessors.get(to).add(i);
                }
            }
        }

        /** Indexes of the instructions that may define [register] as read by instruction [at]; -1 for method entry. */
        Set<Integer> definitions(int at, int register) {
            Set<Integer> out = new TreeSet<>();
            Set<Integer> seen = new HashSet<>();
            java.util.ArrayDeque<Integer> work = new java.util.ArrayDeque<>(predecessors.get(at));
            if (at == 0) out.add(-1);
            while (!work.isEmpty()) {
                int p = work.poll();
                if (!seen.add(p)) continue;
                Instruction instruction = instructions.get(p);
                if (writes(instruction, register)) {
                    out.add(p);
                    continue;
                }
                if (p == 0) out.add(-1);
                work.addAll(predecessors.get(p));
            }
            return out;
        }

        private static boolean writes(Instruction instruction, int register) {
            Opcode opcode = instruction.getOpcode();
            if (!opcode.setsRegister() || !(instruction instanceof OneRegisterInstruction one)) return false;
            return one.getRegisterA() == register || (opcode.setsWideRegister() && one.getRegisterA() + 1 == register);
        }
    }

    /** The classes of value [register] may hold when instruction [at] reads it. */
    private Set<Source> sources(Flow flow, int at, int register, int depth) {
        Set<Source> out = new TreeSet<>();
        if (depth > 12) {
            out.add(Source.OTHER);
            return out;
        }
        for (int d : flow.definitions(at, register)) {
            if (d < 0) {
                out.add(Source.OTHER);
                continue;
            }
            Instruction def = flow.instructions.get(d);
            Opcode opcode = def.getOpcode();
            switch (opcode) {
                case SGET_OBJECT -> {
                    String field = com.android.tools.smali.dexlib2.util.ReferenceUtil.getFieldDescriptor((com.android.tools.smali.dexlib2.iface.reference.FieldReference) ((ReferenceInstruction) def).getReference());
                    out.add(field.equals("Landroid/os/Bundle;->EMPTY:Landroid/os/Bundle;") ? Source.EMPTY : Source.OTHER);
                }
                case CONST_4, CONST_16, CONST, CONST_HIGH16 -> out.add(((com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction) def).getNarrowLiteral() == 0 ? Source.NULL : Source.OTHER);
                case MOVE_OBJECT, MOVE_OBJECT_FROM16, MOVE_OBJECT_16 -> out.addAll(sources(flow, d, ((TwoRegisterInstruction) def).getRegisterB(), depth + 1));
                case CHECK_CAST -> {
                    Set<Source> in = sources(flow, d, register, depth + 1);
                    String type = ((TypeReference) ((ReferenceInstruction) def).getReference()).getType();
                    // A kotlin.Result.Failure cannot pass a cast to Bundle: that path throws, it supplies no receiver.
                    if (type.equals("Landroid/os/Bundle;")) in.remove(Source.FAILURE);
                    out.addAll(in);
                }
                case MOVE_RESULT_OBJECT -> {
                    Instruction call = d > 0 ? flow.instructions.get(d - 1) : null;
                    String target = call instanceof ReferenceInstruction ri && ri.getReference() instanceof MethodReference m
                            ? m.getDefiningClass() + "->" + m.getName() + "(" + String.join("", m.getParameterTypes()) + ")" + m.getReturnType()
                            : "";
                    if (target.equals("Lkotlin/Result;->constructor-impl(Ljava/lang/Object;)Ljava/lang/Object;")) out.addAll(sources(flow, d - 1, arguments(call)[0], depth + 1));
                    else if (target.equals("Lkotlin/ResultKt;->createFailure(Ljava/lang/Throwable;)Ljava/lang/Object;")) out.add(Source.FAILURE);
                    else out.add(Source.OTHER);
                }
                case IGET_OBJECT -> {
                    String field = com.android.tools.smali.dexlib2.util.ReferenceUtil.getFieldDescriptor((com.android.tools.smali.dexlib2.iface.reference.FieldReference) ((ReferenceInstruction) def).getReference());
                    boolean meta = field.equals("Landroid/content/pm/ApplicationInfo;->metaData:Landroid/os/Bundle;") || field.equals("Landroid/content/pm/PackageItemInfo;->metaData:Landroid/os/Bundle;");
                    out.add(meta && ownApplicationInfo(flow, d, ((TwoRegisterInstruction) def).getRegisterB()) ? Source.OWN_META : Source.OTHER);
                }
                default -> out.add(Source.OTHER);
            }
        }
        return out;
    }

    /** True when every definition of [register] at [at] is `getApplicationInfo(<own getPackageName()>, flags)`. */
    private boolean ownApplicationInfo(Flow flow, int at, int register) {
        Set<Integer> defs = flow.definitions(at, register);
        if (defs.isEmpty()) return false;
        for (int d : defs) {
            if (d < 1 || flow.instructions.get(d).getOpcode() != Opcode.MOVE_RESULT_OBJECT) return false;
            Instruction call = flow.instructions.get(d - 1);
            if (!(call instanceof ReferenceInstruction ri && ri.getReference() instanceof MethodReference m)) return false;
            String signature = m.getName() + "(" + String.join("", m.getParameterTypes()) + ")" + m.getReturnType();
            if (!m.getDefiningClass().equals("Landroid/content/pm/PackageManager;") || !signature.equals("getApplicationInfo(Ljava/lang/String;I)Landroid/content/pm/ApplicationInfo;")) return false;
            if (!ownPackageName(flow, d - 1, arguments(call)[1])) return false;
        }
        return true;
    }

    private boolean ownPackageName(Flow flow, int at, int register) {
        Set<Integer> defs = flow.definitions(at, register);
        if (defs.isEmpty()) return false;
        for (int d : defs) {
            if (d < 1 || flow.instructions.get(d).getOpcode() != Opcode.MOVE_RESULT_OBJECT) return false;
            Instruction call = flow.instructions.get(d - 1);
            if (!(call instanceof ReferenceInstruction ri && ri.getReference() instanceof MethodReference m)) return false;
            if (!(m.getName() + "()" + m.getReturnType()).equals("getPackageName()Ljava/lang/String;") || !m.getParameterTypes().isEmpty() || !isContext(m.getDefiningClass())) return false;
        }
        return true;
    }

    /**
     * Rule 2 at `Bundle.getString(key, default)`: the default is the value when every receiver source is the own
     * application meta-data Bundle or `Bundle.EMPTY` and the key is absent from the input manifest; otherwise the
     * result is unresolved (listed as related when the default touches the domain).
     */
    private Value bundleDefault(String dex, String cls, String member, String locator, int index, Flow flow, int[] args, Map<Integer, Value> registers) {
        List<Part> key = string(registers, args[1]);
        List<Part> fallback = string(registers, args[2]);
        if (!defaultInputRule) return null;
        Set<Source> sources = sources(flow, index, args[0], 0);
        sources.remove(Source.NULL);
        sources.remove(Source.FAILURE);
        boolean own = !sources.isEmpty() && sources.stream().allMatch(s -> s == Source.OWN_META || s == Source.EMPTY);
        String keyText = key == null ? null : text(key);
        if (own && keyText != null && fallback != null && !domain.metaDataKeyMayExist(keyText)) {
            if (fallback.size() == 1 && fallback.get(0).source.equals(Part.PACKAGE)) {
                return new Value(List.of(new Part(Part.DEFAULT, fallback.get(0).locator, fallback.get(0).value)), null);
            }
            return new Value(fallback, null);
        }
        if (fallback != null && touchesDomain(fallback)) {
            String why = !own ? "Bundle.getString default (receiver " + sources + ": unresolved)" : keyText == null ? "Bundle.getString default (key unresolved)" : "Bundle.getString default (key " + keyText + " may exist in the manifest: unresolved)";
            relate(dex, cls, member, locator, why, null, fallback);
        }
        return null;
    }

    private Value invoke(String dex, String cls, String member, String locator, int index, Flow flow, MethodReference method, int[] args, Map<Integer, Value> registers, Map<Integer, List<Part>> builders, Map<String, Integer> ordinals, Set<String> siteValues) {
        String owner = method.getDefiningClass();
        String signature = method.getName() + "(" + String.join("", method.getParameterTypes()) + ")" + method.getReturnType();
        if (owner.equals("Landroid/os/Bundle;") && signature.equals("getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;")) {
            return bundleDefault(dex, cls, member, locator, index, flow, args, registers);
        }
        if (signature.equals("getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;") || signature.equals("getStringExtra(Ljava/lang/String;)Ljava/lang/String;")) {
            if (args.length == 3) relateArgument(dex, cls, member, locator, owner + "->" + method.getName() + " default (unresolved source)", registers, args[2]);
            return null;
        }
        if (owner.equals("Ljava/lang/StringBuilder;")) {
            Value receiver = registers.get(args[0]);
            Integer builder = receiver == null ? null : receiver.builder;
            if (builder != null && opaque.containsKey(builder)) {
                if (signature.equals("toString()Ljava/lang/String;")) {
                    List<Part> known = opaque.get(builder);
                    if (known != null && touchesDomain(known)) relate(dex, cls, member, locator, "StringBuilder.toString (opaque)", null, known);
                    return null;
                }
                for (int k = 1; k < args.length; k++) relateArgument(dex, cls, member, locator, "StringBuilder." + method.getName() + " (opaque)", registers, args[k]);
                return signature.startsWith("append(") ? receiver : null;
            }
            switch (signature) {
                case "<init>()V", "<init>(I)V" -> {
                    if (builder != null) builders.put(builder, List.of());
                    return null;
                }
                case "<init>(Ljava/lang/String;)V", "<init>(Ljava/lang/CharSequence;)V" -> {
                    if (builder != null) builders.put(builder, string(registers, args[1]));
                    return null;
                }
                case "append(Ljava/lang/String;)Ljava/lang/StringBuilder;", "append(Ljava/lang/CharSequence;)Ljava/lang/StringBuilder;", "append(Ljava/lang/Object;)Ljava/lang/StringBuilder;" -> {
                    List<Part> part = string(registers, args[1]);
                    if (builder == null) {
                        if (part != null && touchesDomain(part)) relate(dex, cls, member, locator, "StringBuilder.append", null, part);
                        return null;
                    }
                    List<Part> before = builders.get(builder);
                    builders.put(builder, before == null || part == null ? null : concat(before, part));
                    if (before != null && part == null && touchesDomain(before)) relate(dex, cls, member, locator, "StringBuilder.append", null, before);
                    if (before == null && part != null && touchesDomain(part)) relate(dex, cls, member, locator, "StringBuilder.append", null, part);
                    return receiver;
                }
                case "toString()Ljava/lang/String;" -> {
                    if (builder == null) return null;
                    List<Part> parts = builders.get(builder);
                    if (parts == null) return null;
                    sink(dex, cls, member, locator, "StringBuilder.toString", parts, ordinals, siteValues);
                    return new Value(parts, null);
                }
                default -> {
                    if (builder != null) {
                        List<Part> before = builders.get(builder);
                        if (before != null && touchesDomain(before)) relate(dex, cls, member, locator, "StringBuilder." + method.getName(), null, before);
                        if (builderEscapeRule && !opaque.containsKey(builder)) opaque.put(builder, before);
                        builders.put(builder, null);
                    }
                    for (int k = 1; k < args.length; k++) relateArgument(dex, cls, member, locator, "StringBuilder." + method.getName(), registers, args[k]);
                    return null;
                }
            }
        }
        if (owner.equals("Ljava/lang/String;") && signature.equals("concat(Ljava/lang/String;)Ljava/lang/String;")) {
            return twoPart(dex, cls, member, locator, "String.concat", registers, args[0], args[1], ordinals, siteValues);
        }
        if (owner.equals("Lkotlin/jvm/internal/Intrinsics;") && signature.equals("stringPlus(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/String;")) {
            return twoPart(dex, cls, member, locator, "Intrinsics.stringPlus", registers, args[0], args[1], ordinals, siteValues);
        }
        if (owner.equals("Ljava/lang/String;") && signature.equals("valueOf(Ljava/lang/Object;)Ljava/lang/String;")) {
            List<Part> parts = string(registers, args[0]);
            return parts == null ? null : new Value(parts, null);
        }
        if (signature.equals("getPackageName()Ljava/lang/String;") && isContext(owner)) {
            return new Value(List.of(new Part(Part.PACKAGE, locator, domain.packageName)), null);
        }
        int reflective = reflectiveArgument(owner, signature);
        if (reflective >= 0) {
            List<Part> parts = string(registers, args[reflective]);
            if (parts != null) {
                String value = text(parts);
                if (values.contains(value)) {
                    observe(dex, cls, member, locator, "reflection", value, parts, ordinals, siteValues);
                } else if (touchesDomain(parts)) {
                    relate(dex, cls, member, locator, owner + "->" + method.getName(), value, parts);
                }
            }
        }
        return null;
    }

    private Value twoPart(String dex, String cls, String member, String locator, String sink, Map<Integer, Value> registers, int a, int b, Map<String, Integer> ordinals, Set<String> siteValues) {
        List<Part> left = string(registers, a);
        List<Part> right = string(registers, b);
        if (left == null || right == null) {
            if (left != null && touchesDomain(left)) relate(dex, cls, member, locator, sink, null, left);
            if (right != null && touchesDomain(right)) relate(dex, cls, member, locator, sink, null, right);
            return null;
        }
        List<Part> parts = concat(left, right);
        sink(dex, cls, member, locator, sink, parts, ordinals, siteValues);
        return new Value(parts, null);
    }

    /** An assembly result: an observation when it resolves to a domain value, else related when it touches one. */
    private void sink(String dex, String cls, String member, String locator, String sink, List<Part> parts, Map<String, Integer> ordinals, Set<String> siteValues) {
        String value = text(parts);
        boolean assembled = parts.size() >= 2 || parts.stream().anyMatch(p -> p.source.equals(Part.PACKAGE) || p.source.equals(Part.DEFAULT));
        if (assembled && values.contains(value)) {
            observe(dex, cls, member, locator, "constructed", value, parts, ordinals, siteValues);
        } else if (assembled && touchesDomain(parts)) {
            relate(dex, cls, member, locator, sink, value, parts);
        }
    }

    private void observe(String dex, String cls, String member, String locator, String kind, String value, List<Part> parts, Map<String, Integer> ordinals, Set<String> siteValues) {
        // One observation per distinct identity per sink; a sink resolves to one identity here, so no `/N` suffix.
        add(dex, cls, member, kind, locator, value, parts, ordinals, siteValues);
    }

    private void relateArgument(String dex, String cls, String member, String locator, String sink, Map<Integer, Value> registers, int register) {
        List<Part> parts = string(registers, register);
        if (parts != null && touchesDomain(parts)) relate(dex, cls, member, locator, sink, null, parts);
    }

    private void relate(String dex, String cls, String member, String locator, String sink, String resolved, List<Part> parts) {
        related.add(new Related(dex, cls, member, locator, sink, resolved, List.copyOf(parts)));
    }

    /** True when a part is the runtime package name or a domain value. */
    private boolean touchesDomain(List<Part> parts) {
        for (Part part : parts) if (part.source.equals(Part.PACKAGE) || part.source.equals(Part.DEFAULT) || values.contains(part.value)) return true;
        return false;
    }

    private static List<Part> string(Map<Integer, Value> registers, int register) {
        Value value = registers.get(register);
        return value == null ? null : value.parts;
    }

    private static List<Part> concat(List<Part> a, List<Part> b) {
        List<Part> out = new ArrayList<>(a);
        out.addAll(b);
        return out;
    }

    static String text(List<Part> parts) {
        StringBuilder out = new StringBuilder();
        for (Part part : parts) out.append(part.value);
        return out.toString();
    }

    /** Index of the string argument of a reflective lookup, or -1. */
    private static int reflectiveArgument(String owner, String signature) {
        if (owner.equals("Ljava/lang/Class;")) {
            if (signature.startsWith("forName(Ljava/lang/String;")) return 0;
            if (signature.startsWith("getMethod(") || signature.startsWith("getDeclaredMethod(") || signature.startsWith("getField(") || signature.startsWith("getDeclaredField(")) return 1;
        }
        if (owner.equals("Ljava/lang/ClassLoader;") && signature.startsWith("loadClass(Ljava/lang/String;")) return 1;
        return -1;
    }

    /** True when [type] is android.content.Context or extends it through classes of the input or the framework. */
    private boolean isContext(String type) {
        Set<String> seen = new HashSet<>();
        for (String current = type; current != null && seen.add(current); current = superclasses.get(current)) {
            if (FRAMEWORK_CONTEXTS.contains(current)) return true;
        }
        return false;
    }

    private static final Set<String> FRAMEWORK_CONTEXTS =
            Set.of(
                    "Landroid/content/Context;",
                    "Landroid/content/ContextWrapper;",
                    "Landroid/view/ContextThemeWrapper;",
                    "Landroid/app/Application;",
                    "Landroid/app/Activity;",
                    "Landroid/app/Service;",
                    "Landroid/app/IntentService;",
                    "Landroid/app/backup/BackupAgent;",
                    "Landroid/app/backup/BackupAgentHelper;",
                    "Landroid/accounts/AccountAuthenticatorActivity;",
                    "Landroid/preference/PreferenceActivity;",
                    "Landroid/app/ListActivity;",
                    "Landroid/app/job/JobService;",
                    "Landroid/service/notification/NotificationListenerService;",
                    "Landroid/inputmethodservice/InputMethodService;",
                    "Landroid/accessibilityservice/AccessibilityService;",
                    "Landroid/app/NativeActivity;",
                    "Landroid/app/TabActivity;",
                    "Landroid/app/ActivityGroup;",
                    "Landroid/app/ExpandableListActivity;",
                    "Landroid/app/AliasActivity;",
                    "Landroid/app/LauncherActivity;");

    private void callSite(String dex, String cls, String member, String locator, CallSiteReference site, Map<String, Integer> ordinals, Set<String> siteValues) {
        // Encoded call-site array order: method handle, method name, method type, then the extra arguments.
        if (values.contains(site.getMethodName())) {
            String at = locator + "/arg/1";
            add(dex, cls, member, "call-site", at, site.getMethodName(), List.of(new Part(Part.CONST, at, site.getMethodName())), ordinals, siteValues);
        }
        List<? extends EncodedValue> extra = site.getExtraArguments();
        for (int k = 0; k < extra.size(); k++) encoded(dex, cls, member, "call-site", locator + "/arg/" + (k + 3), extra.get(k), ordinals, siteValues);
    }

    /** Physical counts per (dex, kind, value) and observation counts, from what the scan found. */
    Map<String, Integer> beforeCounts() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Found f : found) counts.merge(String.join("\u0000", f.dex, f.kind, f.before), 1, Integer::sum);
        return counts;
    }

    /** Distinct site literals. */
    Set<String> literals() {
        Set<String> out = new TreeSet<>();
        for (Found f : found) out.add(f.before);
        return out;
    }
}
