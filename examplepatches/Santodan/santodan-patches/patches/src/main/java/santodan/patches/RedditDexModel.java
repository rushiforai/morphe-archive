package santodan.patches;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Field;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;
import java.util.*;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Read-only view of the input classes with the two analyses the Reddit resolver needs: which field
 * holds which Kotlin property, and which field each constructor parameter reaches. Both follow
 * the bytecode, so neither depends on obfuscated names or on the order R8 gives fields.
 */
final class RedditDexModel {
    private static final int MAX_STEPS = 6000;
    private static final Pattern PROPERTY = Pattern.compile("([A-Za-z_$][\\w$]*)=\u0001([^\u0002]+)\u0002");

    final Map<String, ClassDef> classes = new LinkedHashMap<>();
    /** Simple Kotlin class name to the classes whose toString() mentions it. */
    private final Map<String, Set<ClassDef>> labelCandidates = new HashMap<>();

    RedditDexModel(Iterable<? extends ClassDef> input) {
        for (ClassDef type : input) {
            // Merged patch extensions are not part of the target application.
            if (type.getType().startsWith("Lapp/morphe/") || type.getType().startsWith("Lsoftware/santodan/")) continue;
            classes.put(type.getType(), type);
        }
        for (ClassDef type : classes.values()) {
            Method text = toStringMethod(type);
            if (text == null) continue;
            for (Instruction instruction : instructions(text)) {
                String value = string(instruction);
                int open = value == null ? -1 : value.indexOf('(');
                if (open > 0) labelCandidates.computeIfAbsent(value.substring(0, open), k -> new LinkedHashSet<>()).add(type);
            }
        }
    }

    ClassDef get(String type) { return classes.get(type); }

    static List<Instruction> instructions(Method method) { return RedditContentFilterPatch.instructions(method); }

    static boolean isStatic(Method method) { return AccessFlags.STATIC.isSet(method.getAccessFlags()); }

    static List<String> parameters(MethodReference method) {
        List<String> result = new ArrayList<>();
        for (CharSequence type : method.getParameterTypes()) result.add(type.toString());
        return result;
    }

    static String descriptor(MethodReference method) {
        return "(" + String.join("", parameters(method)) + ")" + method.getReturnType();
    }

    static String key(MethodReference method) {
        return method.getDefiningClass() + "->" + method.getName() + descriptor(method);
    }

    static String string(Instruction instruction) {
        if (instruction.getOpcode() != Opcode.CONST_STRING && instruction.getOpcode() != Opcode.CONST_STRING_JUMBO) return null;
        return ((StringReference) ((ReferenceInstruction) instruction).getReference()).getString();
    }

    static MethodReference call(Instruction instruction) {
        if (!(instruction instanceof ReferenceInstruction)) return null;
        Object reference = ((ReferenceInstruction) instruction).getReference();
        return reference instanceof MethodReference ? (MethodReference) reference : null;
    }

    static FieldReference field(Instruction instruction) {
        if (!(instruction instanceof ReferenceInstruction)) return null;
        Object reference = ((ReferenceInstruction) instruction).getReference();
        return reference instanceof FieldReference ? (FieldReference) reference : null;
    }

    static String createdType(Instruction instruction) {
        return instruction.getOpcode() == Opcode.NEW_INSTANCE
            ? ((ReferenceInstruction) instruction).getReference().toString() : null;
    }

    Method find(MethodReference reference) {
        ClassDef owner = classes.get(reference.getDefiningClass());
        if (owner != null) for (Method method : owner.getMethods())
            if (method.getName().equals(reference.getName()) && descriptor(method).equals(descriptor(reference))) return method;
        return null;
    }

    List<Method> methods(Predicate<Method> filter) {
        List<Method> result = new ArrayList<>();
        for (ClassDef type : classes.values()) for (Method method : type.getMethods()) if (filter.test(method)) result.add(method);
        return result;
    }

    /** All interfaces, including inherited ones. */
    Set<String> interfaces(String type) {
        Set<String> result = new LinkedHashSet<>();
        ArrayDeque<String> pending = new ArrayDeque<>();
        pending.add(type);
        Set<String> seen = new HashSet<>();
        while (!pending.isEmpty()) {
            String next = pending.remove();
            ClassDef current = classes.get(next);
            if (current == null || !seen.add(next)) continue;
            for (String parent : current.getInterfaces()) { result.add(parent); pending.add(parent); }
            if (current.getSuperclass() != null) pending.add(current.getSuperclass());
        }
        return result;
    }

    boolean extendsClass(String type, String parent) {
        for (ClassDef current = classes.get(type); current != null; current = classes.get(current.getSuperclass())) {
            if (parent.equals(current.getSuperclass())) return true;
            if (current.getSuperclass() == null) return false;
        }
        return false;
    }

    static Field declared(ClassDef owner, String name) {
        for (Field field : owner.getFields()) if (name.equals(field.getName())) return field;
        return null;
    }

    private static Method toStringMethod(ClassDef type) {
        for (Method method : type.getMethods())
            if ("toString".equals(method.getName()) && method.getParameterTypes().isEmpty()
                && "Ljava/lang/String;".equals(method.getReturnType()) && method.getImplementation() != null) return method;
        return null;
    }

    /** Classes whose toString() is that of the Kotlin class [name] and that print all [properties] from fields. */
    List<ClassDef> labelled(String name, String... properties) {
        List<ClassDef> result = new ArrayList<>();
        for (ClassDef candidate : labelCandidates.getOrDefault(name, Collections.emptySet())) {
            Map<String, String> found = properties(candidate, name);
            if (found != null && found.keySet().containsAll(Arrays.asList(properties))) result.add(candidate);
        }
        return result;
    }

    /** Kotlin property name to declared field name, or null when toString() is not that of [name]. */
    Map<String, String> properties(ClassDef type, String name) {
        String text = text(type);
        if (text == null || !text.startsWith(name + "(")) return null;
        Map<String, String> result = new LinkedHashMap<>();
        Matcher matcher = PROPERTY.matcher(text);
        while (matcher.find()) {
            // A property printed twice or from a foreign field would make the mapping unreliable.
            if (declared(type, matcher.group(2)) == null || result.put(matcher.group(1), matcher.group(2)) != null) return null;
        }
        return new HashSet<>(result.values()).size() == result.size() ? result : null;
    }

    /** The text returned by toString(), with every field value written as \1name\2. */
    String text(ClassDef type) {
        Method method = toStringMethod(type);
        if (method == null) return null;
        Value result = new Simulation(null).run(method, 0);
        return result == null ? null : result.text();
    }

    /** Runs a method along its straight path and reports what it does with its parameters. */
    void trace(Method method, Listener listener) { new Simulation(listener).run(method, 0); }

    /** For each parameter, the own field it is stored in (null when it is not stored). */
    List<String> constructorFields(Method constructor) {
        String[] result = new String[constructor.getParameterTypes().size()];
        trace(constructor, new Listener() {
            @Override void store(Value target, FieldReference field, Value value) {
                if (target.kind == Kind.THIS && value.kind == Kind.PARAMETER && result[value.index] == null
                    && field.getDefiningClass().equals(constructor.getDefiningClass())) result[value.index] = field.getName();
            }
        });
        return Arrays.asList(result);
    }

    abstract static class Listener {
        void store(Value target, FieldReference field, Value value) {}
        void call(MethodReference method, List<Value> arguments, Value result) {}
        void array(Value array, Value value) {}
    }

    enum Kind { THIS, PARAMETER, FIELD, TEXT, BUILDER, UNKNOWN }

    static final class Value {
        final Kind kind;
        final int index;
        final StringBuilder content;

        Value(Kind kind, int index, String content) {
            this.kind = kind; this.index = index;
            this.content = content == null ? null : new StringBuilder(content);
        }
        String text() { return content == null ? "?" : content.toString(); }
    }

    /**
     * Follows one path through a method: object values are assumed to be present, so null checks take
     * the non-null side. Outlined string helpers are entered; every other call is opaque.
     */
    private final class Simulation {
        private final Listener listener;
        private int steps;

        Simulation(Listener listener) { this.listener = listener; }

        private Value unknown() { return new Value(Kind.UNKNOWN, -1, null); }

        Value run(Method method, int depth) {
            int registers = method.getImplementation().getRegisterCount();
            Value[] frame = new Value[registers];
            int slot = registers - words(parameters(method)) - (isStatic(method) ? 0 : 1);
            if (!isStatic(method)) frame[slot++] = new Value(Kind.THIS, -1, null);
            int index = 0;
            for (String type : parameters(method)) {
                frame[slot] = new Value(Kind.PARAMETER, index++, null);
                slot += words(Collections.singletonList(type));
            }
            return run(method, frame, depth);
        }

        private Value run(Method method, Value[] frame, int depth) {
            List<Instruction> code = instructions(method);
            int[] offsets = new int[code.size()];
            Map<Integer, Integer> positions = new HashMap<>();
            int offset = 0;
            for (int i = 0; i < code.size(); i++) {
                offsets[i] = offset; positions.put(offset, i); offset += code.get(i).getCodeUnits();
            }
            Value result = unknown();
            int at = 0;
            while (at < code.size() && steps++ < MAX_STEPS) {
                Instruction instruction = code.get(at);
                String opcode = instruction.getOpcode().name;
                int a = instruction instanceof OneRegisterInstruction ? ((OneRegisterInstruction) instruction).getRegisterA() : -1;
                int b = instruction instanceof TwoRegisterInstruction ? ((TwoRegisterInstruction) instruction).getRegisterB() : -1;
                if (opcode.startsWith("return")) return a < 0 ? null : read(frame, a);
                if (opcode.startsWith("throw")) return null;
                if (opcode.startsWith("goto") || opcode.startsWith("if-nez")) {
                    Integer target = positions.get(offsets[at] + ((OffsetInstruction) instruction).getCodeOffset());
                    if (target == null) return null;
                    at = target;
                    continue;
                }
                if (opcode.startsWith("move-result")) frame[a] = result;
                else if (opcode.startsWith("move") && b >= 0) frame[a] = read(frame, b);
                else if (string(instruction) != null) frame[a] = new Value(Kind.TEXT, -1, string(instruction));
                else if (createdType(instruction) != null) frame[a] = createdType(instruction).equals("Ljava/lang/StringBuilder;")
                    ? new Value(Kind.BUILDER, -1, "") : unknown();
                else if (opcode.startsWith("iget")) {
                    FieldReference field = field(instruction);
                    Value owner = read(frame, b);
                    // A value read out of a property still belongs to that property.
                    frame[a] = owner.kind == Kind.THIS ? new Value(Kind.FIELD, -1, "\u0001" + field.getName() + "\u0002")
                        : owner.kind == Kind.FIELD ? owner : unknown();
                } else if (opcode.startsWith("iput")) {
                    if (listener != null && depth == 0) listener.store(read(frame, b), field(instruction), read(frame, a));
                } else if (opcode.equals("aput-object")) {
                    if (listener != null && depth == 0) listener.array(read(frame, b), read(frame, a));
                } else if (opcode.startsWith("invoke") && call(instruction) != null) {
                    List<Value> arguments = arguments(instruction, frame);
                    result = invoke(call(instruction), arguments, opcode.startsWith("invoke-static"), depth);
                    if (listener != null && depth == 0) listener.call(call(instruction), arguments, result);
                } else if (a >= 0 && instruction.getOpcode().setsRegister() && !opcode.startsWith("check-cast")) frame[a] = unknown();
                at++;
            }
            return null;
        }

        private Value read(Value[] frame, int register) {
            return frame[register] == null ? unknown() : frame[register];
        }

        private List<Value> arguments(Instruction instruction, Value[] frame) {
            List<Integer> registers = new ArrayList<>();
            if (instruction instanceof RegisterRangeInstruction) {
                RegisterRangeInstruction range = (RegisterRangeInstruction) instruction;
                for (int i = 0; i < range.getRegisterCount(); i++) registers.add(range.getStartRegister() + i);
            } else {
                FiveRegisterInstruction five = (FiveRegisterInstruction) instruction;
                int[] all = { five.getRegisterC(), five.getRegisterD(), five.getRegisterE(), five.getRegisterF(), five.getRegisterG() };
                for (int i = 0; i < five.getRegisterCount(); i++) registers.add(all[i]);
            }
            List<Value> result = new ArrayList<>();
            int slot = 0;
            if (!instruction.getOpcode().name.startsWith("invoke-static")) result.add(read(frame, registers.get(slot++)));
            for (String type : parameters(call(instruction))) {
                result.add(read(frame, registers.get(slot)));
                slot += words(Collections.singletonList(type));
            }
            return result;
        }

        private Value invoke(MethodReference method, List<Value> arguments, boolean isStatic, int depth) {
            if (method.getDefiningClass().equals("Ljava/lang/StringBuilder;")) {
                Value builder = arguments.get(0);
                if (builder.kind != Kind.BUILDER) return unknown();
                if (method.getName().equals("toString")) return new Value(Kind.TEXT, -1, builder.text());
                if ((method.getName().equals("append") || method.getName().equals("<init>")) && arguments.size() > 1)
                    builder.content.append(arguments.get(1).text());
                return builder;
            }
            boolean builds = false;
            for (Value value : arguments) builds |= value.kind == Kind.BUILDER || value.kind == Kind.TEXT;
            Method helper = isStatic && builds && depth < 4 ? find(method) : null;
            if (helper != null && helper.getImplementation() != null) {
                Value[] frame = new Value[helper.getImplementation().getRegisterCount()];
                int slot = frame.length - words(parameters(helper));
                for (int i = 0; i < arguments.size(); i++) {
                    frame[slot] = arguments.get(i);
                    slot += words(Collections.singletonList(parameters(helper).get(i)));
                }
                Value result = run(helper, frame, depth + 1);
                return result == null ? unknown() : result;
            }
            if (method.getName().equals("concat") && method.getDefiningClass().equals("Ljava/lang/String;"))
                return new Value(Kind.TEXT, -1, arguments.get(0).text() + arguments.get(1).text());
            // String.valueOf(field), Color.toString(field) and similar conversions keep the property.
            for (Value value : arguments) if (value.kind == Kind.FIELD) return value;
            return unknown();
        }
    }

    static int words(List<String> types) {
        int result = 0;
        for (String type : types) result += type.equals("J") || type.equals("D") ? 2 : 1;
        return result;
    }
}
