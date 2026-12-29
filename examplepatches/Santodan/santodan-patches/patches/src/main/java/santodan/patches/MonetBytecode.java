package santodan.patches;

import app.morphe.patcher.patch.BytecodePatchContext;
import app.morphe.patcher.util.proxy.mutableTypes.*;
import app.morphe.patcher.util.proxy.mutableTypes.encodedValue.MutableStringEncodedValue;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.builder.BuilderInstruction;
import com.android.tools.smali.dexlib2.builder.instruction.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue;
import com.android.tools.smali.dexlib2.immutable.reference.*;
import com.android.tools.smali.dexlib2.immutable.value.ImmutableStringEncodedValue;
import java.util.*;
import java.util.function.*;

/**
 * Name-free matching support for the any-version Monet patches: class lookup, data flow on one method and a
 * plan of edits. Matchers only read; nothing is changed until every contract resolved and {@link Plan#commit} runs.
 */
final class MonetBytecode {
    static final String OBJECT = "Ljava/lang/Object;", STRING = "Ljava/lang/String;", LIST = "Ljava/util/List;",
        SET = "Ljava/util/Set;", MAP = "Ljava/util/Map;", LINKED_MAP = "Ljava/util/LinkedHashMap;", ITERABLE = "Ljava/lang/Iterable;";
    private MonetBytecode() {}

    static final class Unsupported extends IllegalStateException {
        Unsupported(String contract) {
            super("Unsupported Monet layout: " + contract + ". Nothing was changed. Use an original Monet APK and select only one variant of each Monet patch.");
        }
    }
    static <T> T unique(Collection<T> found, String contract) {
        if (found.size() != 1) throw new Unsupported(contract + " (expected one match, found " + found.size() + ")");
        return found.iterator().next();
    }
    static void require(boolean ok, String contract) { if (!ok) throw new Unsupported(contract); }

    /** Key of the only layout whose complete exact contract validates, or null. */
    static String reviewed(Map<String,Runnable> layouts) {
        List<String> matches = new ArrayList<>();
        layouts.forEach((name, validate) -> { try { validate.run(); matches.add(name); } catch (RuntimeException other) { /* a different layout; same-named unrelated code can also fail an index */ } });
        require(matches.size() <= 1, "one reviewed layout (found " + matches + ")");
        return matches.isEmpty() ? null : matches.get(0);
    }

    static MethodReference method(Instruction i) {
        return i instanceof ReferenceInstruction && ((ReferenceInstruction) i).getReference() instanceof MethodReference
            ? (MethodReference) ((ReferenceInstruction) i).getReference() : null;
    }
    static FieldReference field(Instruction i) {
        return i instanceof ReferenceInstruction && ((ReferenceInstruction) i).getReference() instanceof FieldReference
            ? (FieldReference) ((ReferenceInstruction) i).getReference() : null;
    }
    static String string(Instruction i) {
        return i instanceof ReferenceInstruction && ((ReferenceInstruction) i).getReference() instanceof StringReference
            ? ((StringReference) ((ReferenceInstruction) i).getReference()).getString() : null;
    }
    static String type(Instruction i) {
        return i instanceof ReferenceInstruction && ((ReferenceInstruction) i).getReference() instanceof TypeReference
            ? ((TypeReference) ((ReferenceInstruction) i).getReference()).getType() : null;
    }
    static List<String> parameters(MethodReference m) {
        List<String> result = new ArrayList<>();
        for (CharSequence p : m.getParameterTypes()) result.add(p.toString());
        return result;
    }
    static boolean signature(MethodReference m, String result, String... parameters) {
        return (result == null || m.getReturnType().equals(result)) && parameters(m).equals(List.of(parameters));
    }
    static boolean isStatic(Method m) { return (m.getAccessFlags() & 8) != 0; }
    static boolean app(String type) { return type.startsWith("L") && !type.startsWith("Ljava/") && !type.startsWith("Landroid/") && !type.startsWith("Lkotlin/"); }

    /** Read-only view of every class, excluding our own extensions. */
    static final class Dex {
        final Map<String,ClassDef> classes = new LinkedHashMap<>();
        final List<Method> methods = new ArrayList<>();
        private final Map<String,Method> bySignature = new HashMap<>();
        private final Map<Method,MonetBytecode.Code> code = new IdentityHashMap<>();
        Dex(List<? extends ClassDef> input, String ownExtension) {
            Set<String> all = new HashSet<>();
            for (ClassDef c : input) {
                require(all.add(c.getType()), "duplicate class " + c.getType());
                if (c.getType().startsWith("Lsoftware/santodan/extension/")) continue;
                classes.put(c.getType(), c);
                for (Method m : c.getMethods()) {
                    methods.add(m); bySignature.put(m.toString(), m);
                    for (Instruction i : MonetPremiumPatch.instructions(m)) {
                        MethodReference call = MonetBytecode.method(i);
                        require(call == null || !call.getDefiningClass().startsWith(ownExtension), "the app already contains this patch (" + m + ")");
                    }
                }
            }
        }
        Method method(MethodReference reference) { return bySignature.get(reference.toString()); }
        Code code(Method m) { return code.computeIfAbsent(m, Code::new); }
        List<Method> select(Predicate<Method> filter) {
            List<Method> result = new ArrayList<>();
            for (Method m : methods) if (m.getImplementation() != null && filter.test(m)) result.add(m);
            return result;
        }
        boolean assignable(String from, String to) {
            for (String type = from; type != null; ) {
                if (type.equals(to)) return true;
                ClassDef c = classes.get(type);
                if (c == null) return false;
                for (String i : c.getInterfaces()) if (assignable(i, to)) return true;
                type = c.getSuperclass();
            }
            return false;
        }
        /** Reflection from the extension needs a public class and a public member. */
        String bind(MethodReference reference) {
            Method m = method(reference);
            require(m != null && (m.getAccessFlags() & 1) != 0 && publicClass(m.getDefiningClass()), "public native method " + reference);
            return name(m.getDefiningClass()) + "#" + m.getName();
        }
        String bind(FieldReference reference) {
            ClassDef c = classes.get(reference.getDefiningClass());
            require(c != null && publicClass(c.getType()), "public native class of " + reference);
            for (Field f : c.getFields()) if (f.toString().equals(reference.toString()) && (f.getAccessFlags() & 1) != 0) return name(c.getType()) + "#" + f.getName();
            throw new Unsupported("public native field " + reference);
        }
        String bind(String type) { require(publicClass(type), "public native class " + type); return name(type); }
        private boolean publicClass(String type) { ClassDef c = classes.get(type); return c != null && (c.getAccessFlags() & 1) != 0; }
        FieldReference uniqueField(String owner, String type, String contract) {
            List<FieldReference> found = new ArrayList<>();
            ClassDef c = classes.get(owner);
            if (c != null) for (Field f : c.getFields()) if ((f.getAccessFlags() & 8) == 0 && f.getType().equals(type)) found.add(f);
            return unique(found, contract);
        }
        /** Data class whose generated toString() contains every one of these texts. */
        Method labelled(String... texts) {
            return unique(select(m -> m.getName().equals("toString") && signature(m, STRING)
                && Arrays.stream(texts).allMatch(text -> MonetPremiumPatch.instructions(m).stream().anyMatch(i -> string(i) != null && string(i).contains(text)))), "data class \"" + texts[0] + "\"");
        }
        /** Object field printed directly after its label in a generated toString(). */
        FieldReference labelledField(Method toString, String label, String type) {
            List<FieldReference> found = new ArrayList<>();
            var ins = MonetPremiumPatch.instructions(toString);
            for (int n = 0; n < ins.size(); n++) {
                String text = string(ins.get(n));
                if (text == null || !text.equals(", " + label + "=") && !text.endsWith("(" + label + "=")) continue;
                for (int k = n + 1; k < ins.size() && string(ins.get(k)) == null; k++) {
                    FieldReference f = field(ins.get(k));
                    if (f == null) continue;
                    if (ins.get(k).getOpcode() == Opcode.IGET_OBJECT && f.getDefiningClass().equals(toString.getDefiningClass())
                        && (type == null ? app(f.getType()) : f.getType().equals(type))) found.add(f);
                    break;
                }
            }
            return unique(found, "field \"" + label + "\" of " + toString.getDefiningClass());
        }
    }
    static String name(String type) { return type.substring(1, type.length() - 1).replace('/', '.'); }

    /** Data flow for one method: reaching definitions, copies, constants and liveness, including exception edges. */
    static final class Code {
        /** Definition index used for a value that arrives as a parameter. */
        static final int ENTRY = -1;
        final Method method; final List<Instruction> ins; final int registers, firstParameter;
        private final int[] address; private final Map<Integer,Integer> index = new HashMap<>();
        private final List<List<Integer>> next = new ArrayList<>(), previous = new ArrayList<>(), handlers = new ArrayList<>(), throwers = new ArrayList<>();
        private final BitSet targets = new BitSet(); private BitSet[] live;
        Code(Method m) {
            method = m; ins = MonetPremiumPatch.instructions(m); registers = m.getImplementation().getRegisterCount();
            int words = isStatic(m) ? 0 : 1; for (String p : parameters(m)) words += width(p);
            firstParameter = registers - words;
            address = new int[ins.size()];
            for (int n = 0, at = 0; n < ins.size(); n++) { address[n] = at; index.put(at, n); at += ins.get(n).getCodeUnits();
                next.add(new ArrayList<>()); previous.add(new ArrayList<>()); handlers.add(new ArrayList<>()); throwers.add(new ArrayList<>()); }
            for (int n = 0; n < ins.size(); n++) {
                Instruction i = ins.get(n);
                if (i instanceof SwitchPayload || i.getOpcode() == Opcode.ARRAY_PAYLOAD) continue;
                if (i.getOpcode().canContinue() && n + 1 < ins.size()) next.get(n).add(n + 1);
                if (i.getOpcode() == Opcode.PACKED_SWITCH || i.getOpcode() == Opcode.SPARSE_SWITCH) {
                    for (SwitchElement e : ((SwitchPayload) ins.get(index.get(address[n] + ((OffsetInstruction) i).getCodeOffset()))).getSwitchElements())
                        next.get(n).add(index.get(address[n] + e.getOffset()));
                } else if (i instanceof OffsetInstruction && i.getOpcode() != Opcode.FILL_ARRAY_DATA)
                    next.get(n).add(index.get(address[n] + ((OffsetInstruction) i).getCodeOffset()));
                for (int k = 0; k < next.get(n).size(); k++) if (next.get(n).get(k) != n + 1 || i instanceof OffsetInstruction && k > 0) targets.set(next.get(n).get(k));
            }
            for (TryBlock<? extends ExceptionHandler> t : m.getImplementation().getTryBlocks()) for (int n = 0; n < ins.size(); n++)
                if (address[n] >= t.getStartCodeAddress() && address[n] < t.getStartCodeAddress() + t.getCodeUnitCount() && ins.get(n).getOpcode().canThrow())
                    for (ExceptionHandler h : t.getExceptionHandlers()) { int at = index.get(h.getHandlerCodeAddress()); handlers.get(n).add(at); throwers.get(at).add(n); targets.set(at); }
            for (int n = 0; n < ins.size(); n++) for (int to : next.get(n)) previous.get(to).add(n);
        }
        static int width(String type) { return type.equals("J") || type.equals("D") ? 2 : 1; }
        /** First register of a declared parameter (not counting the receiver). */
        int parameter(int position) {
            int at = firstParameter + (isStatic(method) ? 0 : 1); var types = parameters(method);
            for (int n = 0; n < position; n++) at += width(types.get(n));
            return at;
        }
        boolean target(int n) { return targets.get(n); }
        List<Integer> next(int n) { return next.get(n); }

        static List<Integer> arguments(Instruction i) {
            List<Integer> result = new ArrayList<>();
            if (i instanceof RegisterRangeInstruction) { var r = (RegisterRangeInstruction) i; for (int n = 0; n < r.getRegisterCount(); n++) result.add(r.getStartRegister() + n); }
            else if (i instanceof FiveRegisterInstruction) { var f = (FiveRegisterInstruction) i;
                int[] all = {f.getRegisterC(), f.getRegisterD(), f.getRegisterE(), f.getRegisterF(), f.getRegisterG()};
                for (int n = 0; n < f.getRegisterCount(); n++) result.add(all[n]); }
            return result;
        }
        /** Register of each declared argument of a call; the receiver is not included. */
        static List<Integer> declared(Instruction i) {
            List<Integer> words = arguments(i), result = new ArrayList<>(); int at = i.getOpcode().name.startsWith("invoke-static") ? 0 : 1;
            for (String p : parameters(MonetBytecode.method(i))) { result.add(words.get(at)); at += width(p); }
            return result;
        }
        static int a(Instruction i) { return ((OneRegisterInstruction) i).getRegisterA(); }
        static int b(Instruction i) { return ((TwoRegisterInstruction) i).getRegisterB(); }
        boolean writes(int n, int register) {
            Opcode op = ins.get(n).getOpcode();
            if (!op.setsRegister() || !(ins.get(n) instanceof OneRegisterInstruction)) return false;
            int a = a(ins.get(n)); return a == register || op.setsWideRegister() && a + 1 == register;
        }
        List<Integer> reads(int n) {
            Instruction i = ins.get(n); Opcode op = i.getOpcode(); String name = op.name;
            if (i instanceof RegisterRangeInstruction || i instanceof FiveRegisterInstruction) return arguments(i);
            List<Integer> result = new ArrayList<>();
            boolean wideValue = name.contains("-wide") && !name.startsWith("const");
            boolean wideMath = name.matches("(add|sub|mul|div|rem|and|or|xor|neg|not)-(long|double)(/2addr)?|cmp.*-(long|double)|(long|double)-to-.*");
            boolean wideShift = name.matches("(shl|shr|ushr)-long(/2addr)?");
            if (i instanceof OneRegisterInstruction && (!op.setsRegister() || op == Opcode.CHECK_CAST || name.endsWith("/2addr"))) {
                result.add(a(i)); if (wideValue || wideMath || wideShift) result.add(a(i) + 1);
            }
            if (i instanceof TwoRegisterInstruction) { result.add(b(i));
                if (name.startsWith("move-wide") || wideMath || wideShift && !name.endsWith("/2addr")) result.add(b(i) + 1); }
            if (i instanceof ThreeRegisterInstruction) { int c = ((ThreeRegisterInstruction) i).getRegisterC(); result.add(c); if (wideMath) result.add(c + 1); }
            return result;
        }
        /** Every definition of {@code register} that can reach the start of {@code n}. */
        Set<Integer> definitions(int n, int register) {
            Set<Integer> result = new TreeSet<>(); BitSet seen = new BitSet(); Deque<Integer> work = new ArrayDeque<>(); work.add(n); seen.set(n);
            while (!work.isEmpty()) {
                int at = work.remove(); if (at == 0) result.add(ENTRY);
                for (int p : previous.get(at)) if (writes(p, register)) result.add(p); else if (!seen.get(p)) { seen.set(p); work.add(p); }
                // An instruction that throws has not written its result.
                for (int p : throwers.get(at)) if (!seen.get(p)) { seen.set(p); work.add(p); }
            }
            return result;
        }
        /** Definitions behind copies and casts. Parameters are returned as {@code -2 - register}. */
        Set<Integer> origins(int n, int register) {
            Set<Integer> result = new TreeSet<>(); Set<List<Integer>> seen = new HashSet<>(); Deque<List<Integer>> work = new ArrayDeque<>(); work.add(List.of(n, register));
            while (!work.isEmpty()) {
                var at = work.remove(); if (!seen.add(at)) continue;
                for (int d : definitions(at.get(0), at.get(1))) {
                    if (d == ENTRY) { if (at.get(1) >= firstParameter) result.add(-2 - at.get(1)); else result.add(ENTRY); continue; }
                    Instruction i = ins.get(d); String name = i.getOpcode().name;
                    if (i.getOpcode() == Opcode.CHECK_CAST) work.add(List.of(d, a(i)));
                    else if (name.startsWith("move") && i instanceof TwoRegisterInstruction) work.add(List.of(d, b(i)));
                    else result.add(d);
                }
            }
            return result;
        }
        /** The single non-copy definition, or {@link Integer#MIN_VALUE}. */
        int origin(int n, int register) { var all = origins(n, register); return all.size() == 1 ? all.iterator().next() : Integer.MIN_VALUE; }
        boolean fromParameter(int n, int register, int position) { return origins(n, register).equals(Set.of(-2 - parameter(position))); }
        /** The call that produced a value, looking through copies and its move-result. */
        int call(int n, int register) {
            int at = origin(n, register);
            return at > 0 && ins.get(at).getOpcode().name.startsWith("move-result") && MonetBytecode.method(ins.get(at - 1)) != null ? at - 1 : Integer.MIN_VALUE;
        }
        Integer constant(int n, int register) {
            Integer value = null;
            for (int d : origins(n, register)) {
                if (d < 0 || !(ins.get(d) instanceof NarrowLiteralInstruction) || !ins.get(d).getOpcode().name.startsWith("const")) return null;
                int literal = ((NarrowLiteralInstruction) ins.get(d)).getNarrowLiteral();
                if (value != null && value != literal) return null;
                value = literal;
            }
            return value;
        }
        /** The class instantiated for a value, or null. */
        String created(int n, int register) { int at = origin(n, register); return at >= 0 && ins.get(at).getOpcode() == Opcode.NEW_INSTANCE ? MonetBytecode.type(ins.get(at)) : null; }
        /** Like {@link #created}, but also accepts Compose's remembered copy of the same object. */
        String remembered(int n, int register) {
            Set<String> made = new TreeSet<>();
            for (int d : origins(n, register)) {
                if (d < 0) return null; Instruction i = ins.get(d);
                if (i.getOpcode() == Opcode.NEW_INSTANCE) made.add(MonetBytecode.type(i));
                else if (i.getOpcode() != Opcode.MOVE_RESULT_OBJECT || !signature(MonetBytecode.method(ins.get(d - 1)), OBJECT)) return null;
            }
            return made.size() == 1 ? made.iterator().next() : null;
        }
        /** Constructor call of the object created at {@code allocation}. */
        int constructor(int allocation) {
            List<Integer> found = new ArrayList<>();
            for (int n = 0; n < ins.size(); n++) {
                MethodReference m = MonetBytecode.method(ins.get(n));
                if (m != null && m.getName().equals("<init>") && origins(n, arguments(ins.get(n)).get(0)).equals(Set.of(allocation))) found.add(n);
            }
            return unique(found, "constructor call in " + method);
        }
        private BitSet[] live() {
            if (live != null) return live;
            BitSet[] in = new BitSet[ins.size()]; for (int n = 0; n < in.length; n++) in[n] = new BitSet();
            Deque<Integer> work = new ArrayDeque<>(); BitSet queued = new BitSet(); for (int n = in.length - 1; n >= 0; n--) { work.add(n); queued.set(n); }
            while (!work.isEmpty()) {
                int n = work.remove(); queued.clear(n); BitSet value = new BitSet();
                for (int to : next.get(n)) value.or(in[to]);
                for (int r = value.nextSetBit(0); r >= 0; r = value.nextSetBit(r + 1)) if (writes(n, r)) value.clear(r);
                for (int r : reads(n)) value.set(r);
                for (int to : handlers.get(n)) value.or(in[to]);
                if (value.equals(in[n])) continue;
                in[n] = value;
                for (List<Integer> from : List.of(previous.get(n), throwers.get(n))) for (int p : from) if (!queued.get(p)) { queued.set(p); work.add(p); }
            }
            return live = in;
        }
        boolean liveBefore(int n, int register) { return live()[n].get(register); }
        /** Could any path after {@code n} still read the value held before or written by it? */
        boolean liveAfter(int n, int register) {
            for (int to : next.get(n)) if (live()[to].get(register)) return true;
            for (int to : handlers.get(n)) if (live()[to].get(register)) return true;
            return false;
        }
        /** {@code size} consecutive registers that nothing reads after {@code n}, preferring {@code first}. */
        int scratch(int n, int size, int limit, Set<Integer> reserved, int first) {
            for (int start = -1; start + size <= Math.min(limit, firstParameter); start++) {
                int at = start < 0 ? first : start; boolean free = at >= 0 && at + size <= Math.min(limit, firstParameter);
                for (int r = at; free && r < at + size; r++) free = !liveAfter(n, r) && !reserved.contains(r);
                if (free) return at;
            }
            throw new Unsupported("no free register at instruction " + n + " of " + method);
        }
        /** Register numbers are only reused where the very same definitions still reach. */
        void sameValue(int from, int to, int register, String contract) { require(definitions(from, register).equals(definitions(to, register)), contract); }
        List<Integer> calls(Predicate<MethodReference> filter) {
            List<Integer> result = new ArrayList<>();
            for (int n = 0; n < ins.size(); n++) { MethodReference m = MonetBytecode.method(ins.get(n)); if (m != null && ins.get(n).getOpcode().name.startsWith("invoke") && filter.test(m)) result.add(n); }
            return result;
        }
    }

    /** Resolved edits. {@code index} always refers to the unmodified method. */
    static final class Plan {
        static final class Edit { final int index; final boolean replace; final List<BuilderInstruction> code;
            Edit(int index, boolean replace, List<BuilderInstruction> code) { this.index = index; this.replace = replace; this.code = code; } }
        final Map<String,List<Edit>> edits = new LinkedHashMap<>();
        final Map<String,String> bindings = new TreeMap<>();
        /** Methods by role, for diagnostics and verification. */
        final Map<String,Method> roles = new LinkedHashMap<>();
        final List<Method> added = new ArrayList<>();
        void replace(Method m, int index, BuilderInstruction... code) { add(m, new Edit(index, true, List.of(code))); }
        void insert(Method m, int index, BuilderInstruction... code) { add(m, new Edit(index, false, List.of(code))); }
        private void add(Method m, Edit edit) {
            var list = edits.computeIfAbsent(m.toString(), k -> new ArrayList<>());
            for (Edit other : list) require(other.index != edit.index, "two hooks share instruction " + edit.index + " of " + m);
            list.add(edit);
        }
        /** Apply one method's edits from the end so original indexes stay valid. */
        static void apply(MutableMethod target, List<Edit> edits, Code before) {
            var code = target.getImplementation(); var ordered = new ArrayList<>(edits); ordered.sort((x, y) -> y.index - x.index);
            for (Edit e : ordered) {
                if (e.replace) { code.replaceInstruction(e.index, e.code.get(0)); for (int n = 1; n < e.code.size(); n++) code.addInstruction(e.index + n, e.code.get(n)); }
                else if (e.index > 0 && before.target(e.index)) {
                    // Labels stay on the location: put the hook there and the native instruction behind it.
                    BuilderInstruction original = code.getInstructions().get(e.index);
                    require(!(original instanceof OffsetInstruction), "hook at a branch instruction of " + target);
                    code.replaceInstruction(e.index, e.code.get(0));
                    for (int n = 1; n < e.code.size(); n++) code.addInstruction(e.index + n, e.code.get(n));
                    code.addInstruction(e.index + e.code.size(), original);
                } else for (int n = 0; n < e.code.size(); n++) code.addInstruction(e.index + n, e.code.get(n));
            }
        }
        /** Find every target first, then mutate: a missing target cannot leave a half-patched app. */
        void commit(BytecodePatchContext context, String layout) {
            Map<String,MutableMethod> targets = new LinkedHashMap<>(); Map<String,Code> before = new HashMap<>();
            for (Method m : roles.values()) if (edits.containsKey(m.toString()) && !targets.containsKey(m.toString())) {
                targets.put(m.toString(), context.mutableClassDefBy(m.getDefiningClass()).getMethods().stream().filter(x -> x.toString().equals(m.toString())).findFirst()
                    .orElseThrow(() -> new Unsupported("missing target " + m)));
                before.put(m.toString(), new Code(m));
            }
            require(targets.keySet().equals(edits.keySet()), "unresolved edit target");
            if (layout != null) select(context.mutableClassDefBy(layout), this);
            for (Method m : added) context.mutableClassDefBy(m.getDefiningClass()).getMethods().add(new MutableMethod(m));
            targets.forEach((s, m) -> apply(m, edits.get(s), before.get(s)));
        }
        /** Hand the resolved native names to the runtime through its one constant. */
        static void select(MutableClass layout, Plan plan) {
            var fields = new ArrayList<MutableField>(); for (var f : layout.getFields()) if (f.getName().equals("bindings")) fields.add(f);
            var field = unique(fields, "runtime binding constant");
            require(field.getType().equals(STRING) && field.getAccessFlags() == 9 && field.getInitialValue() instanceof StringEncodedValue
                && ((StringEncodedValue) field.getInitialValue()).getValue().isEmpty(), "runtime binding constant changed or already set");
            for (var m : layout.getMethods()) if (m.getName().equals("<clinit>")) for (Instruction i : MonetPremiumPatch.instructions(m))
                require(field(i) == null || !field(i).getName().equals("bindings"), "runtime binding constant is assigned in code");
            StringBuilder text = new StringBuilder(); plan.bindings.forEach((k, v) -> text.append(k).append('=').append(v).append(';'));
            field.setInitialValue(new MutableStringEncodedValue(new ImmutableStringEncodedValue(text.toString())));
        }
    }

    /** Static extension call with 35c, or 3rc for one high register. */
    static BuilderInstruction call(String owner, String name, List<String> args, String result, int... r) {
        var reference = new ImmutableMethodReference(owner, name, args, result); boolean low = r.length <= 5;
        for (int x : r) low &= x < 16;
        if (!low) { require(r.length == 1, "operands of " + name + " do not fit"); return new BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, r[0], 1, reference); }
        int[] all = Arrays.copyOf(r, 5);
        return new BuilderInstruction35c(Opcode.INVOKE_STATIC, r.length, all[0], all[1], all[2], all[3], all[4], reference);
    }
    static BuilderInstruction result(boolean object, int register) { return new BuilderInstruction11x(object ? Opcode.MOVE_RESULT_OBJECT : Opcode.MOVE_RESULT, register); }
    static BuilderInstruction cast(int register, String type) { return new BuilderInstruction21c(Opcode.CHECK_CAST, register, new ImmutableTypeReference(type)); }
    static BuilderInstruction move(boolean object, int to, int from) { return new BuilderInstruction22x(object ? Opcode.MOVE_OBJECT_FROM16 : Opcode.MOVE_FROM16, to, from); }
}
