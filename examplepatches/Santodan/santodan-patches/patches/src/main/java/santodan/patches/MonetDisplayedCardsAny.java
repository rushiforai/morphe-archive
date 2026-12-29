package santodan.patches;

import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.builder.BuilderInstruction;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
import java.util.*;
import santodan.patches.MonetBytecode.*;

import static santodan.patches.MonetBytecode.*;

/**
 * Structural match for the value-list selector introduced in Monet 1.1.10. No obfuscated name, register or
 * instruction index is assumed. The older +/- picker is recognised by its reviewed contracts instead.
 */
final class MonetDisplayedCardsAny {
    static final int MINIMUM = 4, MAXIMUM = 20;
    static final List<String> KEYS = List.of("continue_watching_card_limit", "recommendations_card_limit", "live_channel_card_limit");
    private static final String MODEL = MonetDisplayedCardsPatch.MODEL;
    private MonetDisplayedCardsAny() {}

    static Plan resolve(List<? extends ClassDef> classes) {
        Dex dex = new Dex(classes, "Lsoftware/santodan/extension/monetcards/"); Plan plan = new Plan();
        clamp(dex, plan); schema(dex, plan); options(dex, plan); limitUse(dex);
        return plan;
    }

    /** Kotlin's coerceIn, recognised by its own error text. */
    static boolean coerce(Dex dex, MethodReference m) {
        if (!signature(m, "I", "I", "I", "I")) return false;
        Method body = dex.method(m);
        return body != null && isStatic(body) && MonetPremiumPatch.instructions(body).stream().anyMatch(i -> string(i) != null && string(i).startsWith("Cannot coerce value to an empty range"));
    }

    /** {@code static int f(int v) { return v.coerceIn(4, 20) }}: every read and write of a card limit. */
    private static void clamp(Dex dex, Plan plan) {
        Method m = unique(dex.select(x -> isStatic(x) && signature(x, "I", "I") && MonetPremiumPatch.instructions(x).size() <= 8 && clampSite(dex, x) >= 0), "4..20 card limit clamp");
        Code code = dex.code(m); int at = clampSite(dex, m); var args = Code.arguments(code.ins.get(at));
        plan.roles.put("clamp", m);
        plan.replace(m, at, call("Ljava/lang/Math;", "max", List.of("I", "I"), "I", args.get(0), args.get(1)));
    }
    private static int clampSite(Dex dex, Method m) {
        Code code = dex.code(m); var calls = code.calls(r -> true);
        if (calls.size() != 1 || !coerce(dex, method(code.ins.get(calls.get(0))))) return -1;
        int at = calls.get(0); var args = Code.arguments(code.ins.get(at));
        if (!code.fromParameter(at, args.get(0), 0) || !Integer.valueOf(MINIMUM).equals(code.constant(at, args.get(1))) || !Integer.valueOf(MAXIMUM).equals(code.constant(at, args.get(2)))) return -1;
        // The clamped value itself must be returned on the only path.
        for (int n = 0; n < code.ins.size(); n++) if (code.ins.get(n) instanceof OffsetInstruction
            || code.ins.get(n).getOpcode() == Opcode.RETURN && code.call(n, Code.a(code.ins.get(n))) != at) return -1;
        return at;
    }

    /** Theme preset schema: the shared integer entry factory called with the three card limit keys and 4..20. */
    private static void schema(Dex dex, Plan plan) {
        Set<String> factories = new TreeSet<>(); Set<Integer> maxima = new TreeSet<>(), minima = new TreeSet<>(), keys = new TreeSet<>(); Set<String> covered = new TreeSet<>();
        for (Method m : dex.select(x -> MonetPremiumPatch.instructions(x).stream().anyMatch(i -> string(i) != null && KEYS.contains(string(i))))) {
            Code code = dex.code(m);
            for (int at : code.calls(r -> r.getParameterTypes().size() >= 4 && r.getParameterTypes().get(0).toString().equals(STRING) && !r.getReturnType().equals("V") && app(r.getDefiningClass()))) {
                MethodReference target = method(code.ins.get(at)); var args = Code.declared(code.ins.get(at)); var types = parameters(target);
                int origin = code.origin(at, args.get(0)); String key = origin < 0 ? null : string(code.ins.get(origin));
                if (key == null || !KEYS.contains(key)) continue;
                List<Integer> high = new ArrayList<>(), low = new ArrayList<>();
                for (int p = 1; p < types.size(); p++) if (types.get(p).equals("I")) {
                    Integer value = code.constant(at, args.get(p));
                    if (value != null && value == MAXIMUM) high.add(p); else if (value != null && value == MINIMUM) low.add(p);
                }
                if (high.isEmpty() && low.isEmpty()) continue;
                factories.add(target.toString()); keys.add(0); covered.add(key);
                // The default may equal a bound, so keep the positions common to every key.
                if (maxima.isEmpty() && covered.size() == 1) { maxima.addAll(high); minima.addAll(low); } else { maxima.retainAll(high); minima.retainAll(low); }
            }
        }
        require(covered.equals(new TreeSet<>(KEYS)), "preset schema entries for " + KEYS + " (found " + covered + ")");
        String factory = unique(factories, "preset schema integer factory");
        unique(minima, "preset schema minimum parameter"); int maximum = unique(maxima, "preset schema maximum parameter");
        Method m = unique(dex.select(x -> x.toString().equals(factory)), "preset schema factory body");
        require(isStatic(m), "static preset schema factory"); Code code = dex.code(m);
        int key = code.parameter(0), max = code.parameter(maximum);
        plan.roles.put("schema", m);
        var types = List.of(STRING, "I");
        if (key < 16 && max < 16) plan.insert(m, 0, call(MODEL, "schemaMaximum", types, "I", key, max), result(false, max));
        else {
            require(code.firstParameter >= 2, "free registers in the preset schema factory");
            plan.insert(m, 0, move(true, 0, key), move(false, 1, max), call(MODEL, "schemaMaximum", types, "I", 0, 1), result(false, 1), move(false, max, 1));
        }
    }

    /** {@code (4..20).toList()}, its selected value and the lambda that prints one option. */
    private static void options(Dex dex, Plan plan) {
        Map<Method,Integer> found = new LinkedHashMap<>();
        for (Method m : dex.select(x -> true)) {
            boolean range = false; // Cheap filter before data flow: both literals and a toList-shaped call.
            boolean four = false, twenty = false;
            for (Instruction i : MonetPremiumPatch.instructions(m)) {
                if (i instanceof NarrowLiteralInstruction && i.getOpcode().name.startsWith("const")) { int v = ((NarrowLiteralInstruction) i).getNarrowLiteral(); four |= v == MINIMUM; twenty |= v == MAXIMUM; }
                MethodReference r = method(i); range |= r != null && signature(r, LIST, ITERABLE);
            }
            if (!range || !four || !twenty) continue;
            Code code = dex.code(m);
            for (int at : code.calls(r -> signature(r, LIST, ITERABLE) && app(r.getDefiningClass()))) if (range(code, at) >= 0) require(found.put(m, at) == null, "one 4..20 option list per method");
        }
        Method m = unique(found.keySet(), "4..20 displayed cards option list (value selector; no reviewed +/- picker matched either)"); int at = found.get(m);
        Code code = dex.code(m);
        require(code.ins.get(at).getOpcode() == Opcode.INVOKE_STATIC && code.ins.get(at + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT, "option list result");
        // The selector call takes the list, the selected value and the label lambda in that order.
        List<int[]> uses = new ArrayList<>();
        for (int n : code.calls(r -> parameters(r).contains(LIST) && parameters(r).contains(OBJECT))) {
            var types = parameters(method(code.ins.get(n))); int p = types.indexOf(LIST);
            if (code.call(n, Code.declared(code.ins.get(n)).get(p)) == at) uses.add(new int[]{n, p});
        }
        int[] use = unique(uses, "displayed cards selector call"); var args = Code.declared(code.ins.get(use[0])); var types = parameters(method(code.ins.get(use[0])));
        require(use[1] + 2 < types.size() && types.get(use[1] + 1).equals(OBJECT), "selected value after the option list");
        int boxed = code.call(use[0], args.get(use[1] + 1));
        require(boxed >= 0 && method(code.ins.get(boxed)).toString().equals("Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;"), "boxed selected card count");
        int count = Code.arguments(code.ins.get(boxed)).get(0);
        code.sameValue(boxed, at, count, "selected card count at the option list");
        require(selects(dex, method(code.ins.get(use[0])), 2), "selector that finds the current value with List.indexOf");
        int limit = Code.arguments(code.ins.get(range(code, at))).get(range(code, at, MAXIMUM));
        int scratch = code.scratch(at, 1, 16, Set.of(), limit), list = Code.arguments(code.ins.get(at)).get(0);
        require(list < 16 && scratch != list, "option list operands");
        plan.roles.put("options", m);
        List<BuilderInstruction> hook = new ArrayList<>(); int value = scratch;
        hook.add(move(false, scratch, count)); hook.add(call(MODEL, "options", List.of(ITERABLE, "I"), LIST, list, value));
        plan.replace(m, at, hook.toArray(new BuilderInstruction[0]));
        label(dex, plan, code, use[0], args.get(use[1] + 2), types.get(use[1] + 2));
    }
    /** Constructor of the IntRange/IntProgression 4..20 (step 1) consumed at {@code at}, or -1. */
    private static int range(Code code, int at) {
        int register = Code.arguments(code.ins.get(at)).get(0), allocation = code.origin(at, register);
        if (allocation < 0 || code.ins.get(allocation).getOpcode() != Opcode.NEW_INSTANCE) return -1;
        int constructor = code.constructor(allocation); MethodReference m = method(code.ins.get(constructor));
        if (!signature(m, "V", "I", "I", "I") && !signature(m, "V", "I", "I")) return -1;
        if (range(code, at, MINIMUM) != 1 || range(code, at, MAXIMUM) != 2) return -1;
        return m.getParameterTypes().size() == 2 || Integer.valueOf(1).equals(code.constant(constructor, Code.arguments(code.ins.get(constructor)).get(3))) ? constructor : -1;
    }
    private static int range(Code code, int at, int value) {
        int constructor = code.constructor(code.origin(at, Code.arguments(code.ins.get(at)).get(0))); var args = Code.arguments(code.ins.get(constructor));
        for (int n = 1; n < args.size(); n++) if (Integer.valueOf(value).equals(code.constant(constructor, args.get(n)))) return n;
        return -1;
    }
    private static boolean selects(Dex dex, MethodReference reference, int depth) {
        Method m = dex.method(reference); if (m == null || m.getImplementation() == null) return false;
        for (Instruction i : MonetPremiumPatch.instructions(m)) {
            MethodReference r = method(i); if (r == null) continue;
            if (r.toString().equals("Ljava/util/List;->indexOf(Ljava/lang/Object;)I")) return true;
            if (depth > 0 && parameters(r).contains(LIST) && selects(dex, r, depth - 1)) return true;
        }
        return false;
    }

    /** R8 merges lambdas into one class switched on a constructor constant: follow only this option's branch. */
    private static void label(Dex dex, Plan plan, Code caller, int use, int register, String function) {
        int allocation = caller.origin(use, register); String type = caller.created(use, register);
        require(type != null, "option label lambda");
        int constructor = caller.constructor(allocation); MethodReference init = method(caller.ins.get(constructor));
        Method apply = unique(dex.select(x -> x.getDefiningClass().equals(type) && !isStatic(x) && signature(x, OBJECT, OBJECT, OBJECT, OBJECT)
            && dex.classes.get(function) != null && java.util.stream.StreamSupport.stream(dex.classes.get(function).getMethods().spliterator(), false).anyMatch(f -> f.getName().equals(x.getName()) && parameters(f).equals(parameters(x)))), "option label function");
        Code code = dex.code(apply); Integer key = null; String keyField = null;
        if (signature(init, "V", "I")) {
            key = caller.constant(constructor, Code.arguments(caller.ins.get(constructor)).get(1));
            Method body = dex.method(init); require(body != null && key != null, "option label key"); Code b = dex.code(body); List<String> stored = new ArrayList<>();
            for (int n = 0; n < b.ins.size(); n++) if (b.ins.get(n).getOpcode() == Opcode.IPUT && b.fromParameter(n, Code.a(b.ins.get(n)), 0)) stored.add(field(b.ins.get(n)).toString());
            keyField = unique(stored, "option label key field");
        } else require(signature(init, "V"), "option label constructor");
        BitSet reached = branch(code, keyField, key); List<Integer> prints = new ArrayList<>();
        for (int n : code.calls(r -> r.toString().equals("Ljava/lang/String;->valueOf(I)Ljava/lang/String;") || r.toString().equals("Ljava/lang/Integer;->toString(I)Ljava/lang/String;"))) if (reached.get(n)) prints.add(n);
        int at = unique(prints, "option label text"); int value = Code.arguments(code.ins.get(at)).get(0), unboxed = code.call(at, value);
        require(unboxed >= 0 && method(code.ins.get(unboxed)).getName().equals("intValue") && code.fromParameter(unboxed, Code.arguments(code.ins.get(unboxed)).get(0), 0), "option label prints its own value");
        boolean returned = false;
        for (int n = 0; n < code.ins.size(); n++) if (reached.get(n) && code.ins.get(n).getOpcode() == Opcode.RETURN_OBJECT) returned |= code.call(n, Code.a(code.ins.get(n))) == at;
        require(returned, "option label result");
        plan.roles.put("label", apply);
        plan.replace(apply, at, call(MODEL, "summary", List.of("I"), STRING, value));
    }
    /** Instructions reachable when {@code keyField} holds {@code key}. */
    static BitSet branch(Code code, String keyField, Integer key) {
        BitSet reached = new BitSet(); Deque<Integer> work = new ArrayDeque<>(); work.add(0);
        while (!work.isEmpty()) {
            int n = work.remove(); if (reached.get(n)) continue; reached.set(n); Instruction i = code.ins.get(n);
            if (key != null && (i.getOpcode() == Opcode.PACKED_SWITCH || i.getOpcode() == Opcode.SPARSE_SWITCH)) {
                int load = code.origin(n, Code.a(i));
                if (load >= 0 && field(code.ins.get(load)) != null && field(code.ins.get(load)).toString().equals(keyField)) { work.add(switchTarget(code, n, key)); continue; }
            }
            work.addAll(code.next(n));
        }
        return reached;
    }
    private static int switchTarget(Code code, int n, int key) {
        int address = 0; Map<Integer,Integer> index = new HashMap<>(); int base = 0;
        for (int k = 0; k < code.ins.size(); k++) { index.put(address, k); if (k == n) base = address; address += code.ins.get(k).getCodeUnits(); }
        var payload = (SwitchPayload) code.ins.get(index.get(base + ((OffsetInstruction) code.ins.get(n)).getCodeOffset()));
        for (SwitchElement e : payload.getSwitchElements()) if (e.getKey() == key) return index.get(base + e.getOffset());
        return n + 1;
    }

    /** Max is Integer.MAX_VALUE: the media row filter may compare it but never add to it or allocate with it. */
    private static void limitUse(Dex dex) {
        Method m = MonetCatalogChannelsAny.filter(dex); Code code = dex.code(m); int limit = code.parameter(6);
        for (int n = 0; n < code.ins.size(); n++) {
            String op = code.ins.get(n).getOpcode().name; MethodReference r = method(code.ins.get(n));
            boolean math = op.matches("(add|sub|mul|shl|neg)-int.*"), allocates = op.equals("new-array") || r != null && r.getName().equals("<init>") && r.getDefiningClass().startsWith("Ljava/util/");
            if (!math && !allocates) continue;
            for (int register : code.reads(n)) require(!code.origins(n, register).contains(-2 - limit), "row filter that only compares the card limit");
        }
    }
}
