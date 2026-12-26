package tools.audit;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.DexFileFactory;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.MethodImplementation;
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload;
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import java.io.File;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.regex.Pattern;

/**
 * Follows the register types through every method, much like Android's own verifier, which rejects a class at run
 * time when they do not fit. It also resolves calls inside the app. It does not know the Android framework, so it
 * reports many correct uses of framework types: only what a patched APK has more than the official one matters.
 */
final class Types {
    private static final Set<String> UNKNOWN = Set.of("?");
    private static final String INT = "I";
    private static final String WIDE = "W";
    private static final String HIGH = "w";
    private static final String ZERO = "0";
    private static final Pattern INT_COMPARE = Pattern.compile("if-(lt|ge|gt|le).*");
    private static final Pattern INT_MATH = Pattern.compile("(add|sub|rsub|mul|div|rem|and|or|xor|shl|shr|ushr|neg|not)-int.*");

    private final Map<String, ClassDef> classes = new HashMap<>();
    private final SortedSet<String> found = new TreeSet<>();

    private Types() {
    }

    /** The findings of a patched APK that the official one does not have. */
    static List<String> added(File input, File output) throws IOException {
        SortedSet<String> before = of(input);
        var added = new ArrayList<String>();
        for (String finding : of(output)) if (!before.contains(finding)) added.add(finding);
        return added;
    }

    private static SortedSet<String> of(File apk) throws IOException {
        var types = new Types();
        var container = DexFileFactory.loadDexContainer(apk, Opcodes.forApi(34));
        for (String name : container.getDexEntryNames()) {
            for (ClassDef type : container.getEntry(name).getDexFile().getClasses()) types.classes.put(type.getType(), type);
        }
        for (ClassDef type : types.classes.values()) {
            for (Method method : type.getMethods()) {
                if (method.getImplementation() != null) types.new Flow(type, method, method.getImplementation()).run();
            }
        }
        return types.found;
    }

    private boolean inherits(String type, String wanted, Set<String> seen) {
        if (type == null || !seen.add(type)) return false;
        if (type.equals(wanted)) return true;
        ClassDef known = classes.get(type);
        if (known == null) return false;
        if (inherits(known.getSuperclass(), wanted, seen)) return true;
        for (String parent : known.getInterfaces()) if (inherits(parent, wanted, seen)) return true;
        return false;
    }

    /** Like Android, this accepts any object where an interface is wanted. */
    private boolean fits(String type, String wanted) {
        if (type.equals(ZERO)) return !kind(wanted).equals(WIDE);
        if (!object(wanted)) return type.equals(kind(wanted));
        if (!object(type)) return false;
        if (wanted.equals("Ljava/lang/Object;")) return true;
        ClassDef known = classes.get(wanted);
        return known != null && AccessFlags.INTERFACE.isSet(known.getAccessFlags()) || inherits(type, wanted, new HashSet<>());
    }

    private static boolean object(String type) {
        return type.startsWith("L") || type.startsWith("[");
    }

    private static String kind(String type) {
        return object(type) ? type : type.equals("J") || type.equals("D") ? WIDE : INT;
    }

    private static String packageOf(String type) {
        return type.substring(0, Math.max(0, type.lastIndexOf('/')));
    }

    /** One method. A register holds the set of types that can reach it, or null when it can be undefined. */
    private final class Flow {
        private final ClassDef owner;
        private final Method method;
        private final MethodImplementation code;
        private final List<Instruction> instructions = new ArrayList<>();
        private final Map<Integer, Integer> indexAt = new HashMap<>();
        private final int[] address;
        private final Set<String>[][] states;
        private final ArrayDeque<Integer> work = new ArrayDeque<>();
        private final String where;

        @SuppressWarnings("unchecked")
        Flow(ClassDef owner, Method method, MethodImplementation code) {
            this.owner = owner;
            this.method = method;
            this.code = code;
            where = owner.getType() + "->" + method.getName() + method.getParameterTypes() + method.getReturnType();
            for (Instruction instruction : code.getInstructions()) instructions.add(instruction);
            address = new int[instructions.size() + 1];
            for (int i = 0; i < instructions.size(); i++) {
                indexAt.put(address[i], i);
                address[i + 1] = address[i] + instructions.get(i).getCodeUnits();
            }
            states = new Set[instructions.size()][];
        }

        void run() {
            states[0] = parameters();
            work.add(0);
            while (!work.isEmpty()) step(work.poll());
        }

        @SuppressWarnings("unchecked")
        private Set<String>[] parameters() {
            var types = new ArrayList<String>();
            if (!AccessFlags.STATIC.isSet(method.getAccessFlags())) types.add(owner.getType());
            for (CharSequence type : method.getParameterTypes()) types.add(type.toString());
            Set<String>[] registers = new Set[code.getRegisterCount()];
            int at = registers.length;
            for (String type : types) at -= kind(type).equals(WIDE) ? 2 : 1;
            for (String type : types) {
                registers[at++] = Set.of(kind(type));
                if (kind(type).equals(WIDE)) registers[at++] = Set.of(HIGH);
            }
            return registers;
        }

        private void step(int i) {
            Instruction instruction = instructions.get(i);
            Opcode opcode = instruction.getOpcode();
            Set<String>[] registers = states[i].clone();
            check(instruction, registers);
            if (opcode.setsRegister()) {
                int target = ((OneRegisterInstruction) instruction).getRegisterA();
                registers[target] = result(i, instruction, registers);
                if (opcode.setsWideRegister()) registers[target + 1] = Set.of(HIGH);
            }
            if (opcode.canContinue() && i + 1 < instructions.size()) merge(i + 1, registers);
            if (instruction instanceof OffsetInstruction jump && opcode != Opcode.FILL_ARRAY_DATA) {
                int target = indexAt.get(address[i] + jump.getCodeOffset());
                if (instructions.get(target) instanceof SwitchPayload payload) {
                    for (var element : payload.getSwitchElements()) merge(indexAt.get(address[i] + element.getOffset()), registers);
                } else {
                    merge(target, registers);
                }
            }
            if (!opcode.canThrow()) return;
            for (var block : code.getTryBlocks()) {
                if (address[i] < block.getStartCodeAddress() || address[i] >= block.getStartCodeAddress() + block.getCodeUnitCount()) continue;
                for (var handler : block.getExceptionHandlers()) merge(indexAt.get(handler.getHandlerCodeAddress()), states[i]);
            }
        }

        private void merge(int to, Set<String>[] registers) {
            if (states[to] == null) {
                states[to] = registers.clone();
                work.add(to);
                return;
            }
            boolean changed = false;
            for (int r = 0; r < registers.length; r++) {
                Set<String> known = states[to][r];
                if (known == null || registers[r] != null && known.containsAll(registers[r])) continue;
                changed = true;
                states[to][r] = null;
                if (registers[r] == null) continue;
                var both = new TreeSet<>(known);
                both.addAll(registers[r]);
                states[to][r] = both;
            }
            if (changed && !work.contains(to)) work.add(to);
        }

        private Set<String> result(int i, Instruction instruction, Set<String>[] registers) {
            Opcode opcode = instruction.getOpcode();
            Object reference = instruction instanceof ReferenceInstruction r ? r.getReference() : null;
            if (opcode.name.startsWith("move-result")) {
                Object called = ((ReferenceInstruction) instructions.get(i - 1)).getReference();
                return Set.of(kind(called instanceof MethodReference m ? m.getReturnType() : called.toString()));
            }
            if (opcode == Opcode.MOVE_EXCEPTION) return caught(address[i]);
            if (opcode.name.startsWith("move")) return registers[((TwoRegisterInstruction) instruction).getRegisterB()];
            if (opcode.name.startsWith("const-string")) return Set.of("Ljava/lang/String;");
            if (opcode == Opcode.CONST_CLASS) return Set.of("Ljava/lang/Class;");
            if (opcode == Opcode.NEW_INSTANCE || opcode == Opcode.CHECK_CAST || opcode == Opcode.NEW_ARRAY) return Set.of(reference.toString());
            if (reference instanceof FieldReference field) return Set.of(kind(field.getType()));
            if (opcode == Opcode.AGET_OBJECT) {
                Set<String> arrays = registers[((ThreeRegisterInstruction) instruction).getRegisterB()];
                var elements = new TreeSet<String>();
                if (arrays != null) for (String type : arrays) elements.add(type.startsWith("[") ? type.substring(1) : type.equals(ZERO) ? ZERO : "?");
                return elements;
            }
            if (opcode.setsWideRegister()) return Set.of(WIDE);
            return Set.of(instruction instanceof WideLiteralInstruction literal && opcode.name.startsWith("const") && literal.getWideLiteral() == 0
                    ? ZERO : INT);
        }

        private Set<String> caught(int handlerAddress) {
            var types = new TreeSet<String>();
            for (var block : code.getTryBlocks()) {
                for (var handler : block.getExceptionHandlers()) {
                    if (handler.getHandlerCodeAddress() != handlerAddress) continue;
                    types.add(handler.getExceptionType() == null ? "Ljava/lang/Throwable;" : handler.getExceptionType());
                }
            }
            return types;
        }

        private void check(Instruction instruction, Set<String>[] registers) {
            Opcode opcode = instruction.getOpcode();
            String name = opcode.name;
            int a = instruction instanceof OneRegisterInstruction r ? r.getRegisterA() : -1;
            Object reference = instruction instanceof ReferenceInstruction r ? r.getReference() : null;
            if (opcode == Opcode.RETURN_OBJECT || opcode == Opcode.RETURN) require(registers, a, method.getReturnType(), "return");
            if (opcode == Opcode.THROW && registers[a] != null) {
                for (String type : registers[a]) if (!object(type) && !type.equals(ZERO)) found.add(where + " throws " + type);
            }
            if (reference instanceof MethodReference called && name.startsWith("invoke")) {
                arguments(instruction, registers, called);
                resolve(called, name.contains("static"));
            }
            if (reference instanceof FieldReference field) {
                if (instruction instanceof TwoRegisterInstruction two) require(registers, two.getRegisterB(), field.getDefiningClass(), "holder of " + field);
                if (name.startsWith("iput") || name.startsWith("sput")) require(registers, a, field.getType(), "value of " + field);
            }
            if ((opcode == Opcode.IF_EQZ || opcode == Opcode.IF_NEZ) && registers[a] == null) found.add(where + " undefined register, " + name);
            if (INT_COMPARE.matcher(name).matches() || INT_MATH.matcher(name).matches()) {
                if (!opcode.setsRegister()) require(registers, a, INT, name);
                if (instruction instanceof TwoRegisterInstruction two) require(registers, two.getRegisterB(), INT, name);
            }
        }

        private void arguments(Instruction instruction, Set<String>[] registers, MethodReference called) {
            var passed = new ArrayList<Integer>();
            if (instruction instanceof FiveRegisterInstruction five) {
                passed.addAll(List.of(five.getRegisterC(), five.getRegisterD(), five.getRegisterE(), five.getRegisterF(), five.getRegisterG())
                        .subList(0, five.getRegisterCount()));
            } else if (instruction instanceof RegisterRangeInstruction range) {
                for (int i = 0; i < range.getRegisterCount(); i++) passed.add(range.getStartRegister() + i);
            }
            var wanted = new ArrayList<String>();
            if (!instruction.getOpcode().name.contains("static")) wanted.add(called.getDefiningClass());
            for (CharSequence type : called.getParameterTypes()) wanted.add(type.toString());
            int at = 0;
            for (String type : wanted) {
                if (at < passed.size()) require(registers, passed.get(at), type, "argument of " + called);
                at += kind(type).equals(WIDE) ? 2 : 1;
            }
            if (at != passed.size()) found.add(where + " wrong number of arguments for " + called);
        }

        private void require(Set<String>[] registers, int register, String wanted, String what) {
            if (registers[register] == null) {
                found.add(where + " undefined register, " + what);
                return;
            }
            if (registers[register].equals(UNKNOWN)) return;
            for (String type : registers[register]) {
                if (!type.equals("?") && !fits(type, wanted)) found.add(where + " " + type + " as " + wanted + ", " + what);
            }
        }

        /** A call to a class of the app must find an accessible method of the right kind. */
        private void resolve(MethodReference called, boolean isStatic) {
            ClassDef target = classes.get(called.getDefiningClass());
            if (target == null) return;
            if (!AccessFlags.PUBLIC.isSet(target.getAccessFlags()) && !near(target.getType())) found.add(where + " cannot access the class of " + called);
            var todo = new ArrayDeque<>(List.of(target.getType()));
            var seen = new HashSet<String>();
            boolean outside = false;
            while (!todo.isEmpty()) {
                String type = todo.poll();
                if (!seen.add(type)) continue;
                ClassDef known = classes.get(type);
                if (known == null) {
                    // An interface has Object as its superclass, but not as a place to find its methods.
                    outside |= !type.equals("Ljava/lang/Object;") || !AccessFlags.INTERFACE.isSet(target.getAccessFlags());
                    continue;
                }
                for (Method candidate : known.getMethods()) {
                    if (!candidate.getName().equals(called.getName()) || !candidate.getReturnType().equals(called.getReturnType())
                            || !candidate.getParameterTypes().toString().equals(called.getParameterTypes().toString())) continue;
                    if (!accessible(type, candidate.getAccessFlags())) found.add(where + " cannot access " + called);
                    if (AccessFlags.STATIC.isSet(candidate.getAccessFlags()) != isStatic) found.add(where + " static and instance differ, " + called);
                    return;
                }
                if (known.getSuperclass() != null) todo.add(known.getSuperclass());
                todo.addAll(known.getInterfaces());
            }
            if (!outside) found.add(where + " no such method " + called);
        }

        private boolean accessible(String type, int flags) {
            if (AccessFlags.PRIVATE.isSet(flags)) return type.equals(owner.getType());
            return AccessFlags.PUBLIC.isSet(flags) || near(type)
                    || AccessFlags.PROTECTED.isSet(flags) && inherits(owner.getType(), type, new HashSet<>());
        }

        private boolean near(String type) {
            return packageOf(type).equals(packageOf(owner.getType()));
        }
    }
}
