package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.ExceptionHandler;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.TryBlock;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.SwitchElement;
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import static dexdiff.Registers.*;
import static dexdiff.Structure.*;
import static dexdiff.Support.*;

/** Value flow inside one method, and the item scopes built on it. */
final class Flow {
    static final String FEATURE_STRING = "Ljava/lang/String;";
    static final String SUGGESTED_WIRE = "suggested_users";
    static final String KICKSTART_WIRE = "text_app_suggested_users_kickstart_unit";
    static final String STRING_EQUALS = "Ljava/lang/String;->equals(Ljava/lang/Object;)Z";
    static final String CHAINING_WIRE = "suggested_users_chaining_";
    static final String STRING_STARTS_WITH = "Ljava/lang/String;->startsWith(Ljava/lang/String;)Z";
    static final String RECORDED_RAW = "hushthreadsSuggestedUsersRaw";

    record FeatureUse(int index, int register) {}
    record ParsedFeatureValue(int result, String parser) {}

    /** Stock value provenance follows copies and both branch arms; a write kills the old value.
     * Catch edges carry the value before the throwing instruction writes its result. */
    static final class FeatureFlow {
        final Method method;
        final Layout layout;
        final List<List<Integer>> normal = new ArrayList<>(), exceptional = new ArrayList<>();
        /** The handlers of every try each instruction sits in, whether or not it can throw: code a hook puts in front of it can. */
        final List<List<Integer>> guarded = new ArrayList<>();

        FeatureFlow(Method method) {
            this.method = method;
            requireFeature(method.getImplementation() != null, featureSig(method) + " has no body");
            layout = new Layout(method.getImplementation());
            Map<Integer, Integer> indices = new HashMap<>();
            for (int n = 0; n < layout.instructions.size(); n++) indices.put(layout.addresses.get(n), n);
            for (int n = 0; n < layout.instructions.size(); n++) {
                Instruction i = layout.instructions.get(n);
                int address = layout.addresses.get(n);
                List<Integer> targets = new ArrayList<>(), handlers = new ArrayList<>();
                if (i.getOpcode().canContinue()) targets.add(address + i.getCodeUnits());
                if (i instanceof OffsetInstruction && i.getOpcode() != Opcode.FILL_ARRAY_DATA) {
                    int target = address + ((OffsetInstruction) i).getCodeOffset();
                    if (i.getOpcode() == Opcode.PACKED_SWITCH || i.getOpcode() == Opcode.SPARSE_SWITCH) {
                        Instruction payload = layout.byAddress.get(target);
                        requireFeature(payload instanceof SwitchPayload, "stock parser has no switch payload");
                        for (SwitchElement e : ((SwitchPayload) payload).getSwitchElements()) targets.add(address + e.getOffset());
                    } else targets.add(target);
                }
                for (TryBlock<? extends ExceptionHandler> t : method.getImplementation().getTryBlocks()) {
                    if (address < t.getStartCodeAddress() || address >= t.getStartCodeAddress() + t.getCodeUnitCount()) continue;
                    for (ExceptionHandler h : t.getExceptionHandlers()) handlers.add(h.getHandlerCodeAddress());
                }
                List<Integer> caught = handlers.stream().map(indices::get).filter(java.util.Objects::nonNull).distinct().toList();
                normal.add(targets.stream().map(indices::get).filter(java.util.Objects::nonNull).distinct().toList());
                exceptional.add(i.getOpcode().canThrow() ? caught : List.of());
                guarded.add(caught);
            }
        }

        Set<FeatureUse> uses(int definition, int register) {
            if (definition >= 0) register = ((OneRegisterInstruction) layout.instructions.get(definition)).getRegisterA();
            Deque<FeatureUse> work = new ArrayDeque<>();
            if (definition < 0) work.add(new FeatureUse(0, register));
            else for (int next : normal.get(definition)) work.add(new FeatureUse(next, register));
            Set<FeatureUse> visited = new HashSet<>(), used = new HashSet<>();
            while (!work.isEmpty()) {
                FeatureUse use = work.removeFirst();
                if (!visited.add(use)) continue;
                Instruction i = layout.instructions.get(use.index());
                for (int[] read : valueReads(i)) if (read[0] == use.register()) used.add(use);
                if (isPlainInvoke(i.getOpcode())) for (int argument : invokeRegisters(i)) if (argument == use.register()) used.add(use);
                boolean copy = (i.getOpcode() == Opcode.MOVE_OBJECT || i.getOpcode() == Opcode.MOVE_OBJECT_FROM16
                        || i.getOpcode() == Opcode.MOVE_OBJECT_16) && ((TwoRegisterInstruction) i).getRegisterB() == use.register();
                int destination = i.getOpcode().setsRegister() ? ((OneRegisterInstruction) i).getRegisterA() : -1;
                boolean killed = i.getOpcode() != Opcode.CHECK_CAST && (destination == use.register()
                        || i.getOpcode().setsWideRegister() && destination + 1 == use.register());
                for (int next : normal.get(use.index())) {
                    if (!killed) work.add(new FeatureUse(next, use.register()));
                    if (copy) work.add(new FeatureUse(next, ((OneRegisterInstruction) i).getRegisterA()));
                }
                for (int next : exceptional.get(use.index())) work.add(new FeatureUse(next, use.register()));
            }
            return used;
        }

        /** A must-analysis: intersect provenance at joins instead of accepting one alias path. */
        boolean parameterOnEveryPath(int use, int register, int parameter) {
            return sourceOnEveryPath(-1, parameter, use, register, false);
        }

        boolean parsedOnEveryPath(int definition, int use, int register) {
            return sourceOnEveryPath(definition, -1, use, register, true);
        }

        /**
         * Whether [register] holds the boolean [parameter] arrived in at [use] on every path: as it
         * arrived, through narrow moves, or as the 0 or 1 Compose writes when a caller leaves it out.
         */
        boolean booleanOnEveryPath(int use, int register, int parameter) {
            BitSet[] before = new BitSet[layout.instructions.size()];
            before[0] = new BitSet(method.getImplementation().getRegisterCount());
            before[0].set(parameter);
            Deque<Integer> work = new ArrayDeque<>(List.of(0));
            while (!work.isEmpty()) {
                int n = work.removeFirst();
                Instruction i = layout.instructions.get(n);
                BitSet input = before[n], output = (BitSet) input.clone();
                if (i.getOpcode().setsRegister()) {
                    int destination = ((OneRegisterInstruction) i).getRegisterA();
                    boolean copy = i.getOpcode() == Opcode.MOVE || i.getOpcode() == Opcode.MOVE_FROM16 || i.getOpcode() == Opcode.MOVE_16;
                    boolean literal = (i.getOpcode() == Opcode.CONST_4 || i.getOpcode() == Opcode.CONST_16 || i.getOpcode() == Opcode.CONST)
                            && (((WideLiteralInstruction) i).getWideLiteral() == 0 || ((WideLiteralInstruction) i).getWideLiteral() == 1);
                    output.set(destination, literal || copy && input.get(((TwoRegisterInstruction) i).getRegisterB()));
                    if (i.getOpcode().setsWideRegister()) output.clear(destination + 1);
                }
                for (int next : normal.get(n)) if (mergeSource(before, next, output)) work.add(next);
                // A throwing instruction's destination is written only along its normal edge.
                for (int next : exceptional.get(n)) if (mergeSource(before, next, input)) work.add(next);
            }
            return before[use] != null && before[use].get(register);
        }

        List<List<Integer>> into, thrownInto;

        /**
         * The writes of [register] that reach the instruction at [use], -1 standing for a path from
         * the entry that writes none. A throwing instruction writes nothing along its handler edge.
         * It's the patches' ReachingWrites.reaching.
         */
        Set<Integer> reaching(int use, int register) {
            if (into == null) {
                into = new ArrayList<>();
                thrownInto = new ArrayList<>();
                for (int n = 0; n < layout.instructions.size(); n++) { into.add(new ArrayList<>()); thrownInto.add(new ArrayList<>()); }
                for (int n = 0; n < layout.instructions.size(); n++) {
                    for (int next : normal.get(n)) into.get(next).add(n);
                    for (int next : exceptional.get(n)) thrownInto.get(next).add(n);
                }
            }
            Set<Integer> writes = new TreeSet<>();
            Set<List<Integer>> seen = new HashSet<>();
            Deque<List<Integer>> work = new ArrayDeque<>();
            java.util.function.IntConsumer before = at -> {
                if (at == 0) writes.add(-1);
                for (int from : into.get(at)) if (seen.add(List.of(from, 0))) work.add(List.of(from, 0));
                for (int from : thrownInto.get(at)) if (seen.add(List.of(from, 1))) work.add(List.of(from, 1));
            };
            before.accept(use);
            while (!work.isEmpty()) {
                List<Integer> step = work.removeFirst();
                Instruction i = layout.instructions.get(step.get(0));
                boolean writesIt = i.getOpcode().setsRegister() && i instanceof OneRegisterInstruction
                        && (registerA(i) == register || i.getOpcode().setsWideRegister() && registerA(i) + 1 == register);
                if (step.get(1) == 0 && writesIt) writes.add(step.get(0)); else before.accept(step.get(0));
            }
            return writes;
        }

        /**
         * The one instruction whose value [register] holds at [use] on every path, followed back
         * through narrow moves, as {its index, the register it wrote}, or {-1, the register} for the
         * value the method got. Null when paths disagree.
         */
        int[] origin(int use, int register) {
            while (true) {
                Set<Integer> writes = reaching(use, register);
                if (writes.size() != 1) return null;
                int write = writes.iterator().next();
                if (write < 0) return new int[]{-1, register};
                Instruction i = layout.instructions.get(write);
                if (i.getOpcode() != Opcode.MOVE && i.getOpcode() != Opcode.MOVE_FROM16 && i.getOpcode() != Opcode.MOVE_16) return new int[]{write, register};
                use = write;
                register = ((TwoRegisterInstruction) i).getRegisterB();
            }
        }

        /**
         * The instructions that can read [register] once the one at [index] has run, before
         * something writes it again, on every path. Reads are over-counted as Pure black dark
         * mode's patch counts them: a named register is read unless it's the plain destination,
         * and a wide instruction's registers count with the one above. A throwing instruction
         * writes nothing, so its handlers see the value.
         */
        List<Integer> readsAfter(int index, int register) {
            List<Integer> starts = new ArrayList<>(normal.get(index));
            starts.addAll(exceptional.get(index));
            return reads(starts, register, exceptional);
        }

        /**
         * The instructions that can read [register] on a path from the one at [index], that one
         * included, before something writes it again: empty when code put in front of it may
         * write the register for itself. It's the patches' RegisterLiveness.liveInto, which the
         * fixture tests hold each hook's scratch registers to: reads count as [readsAfter] counts
         * them, and inside a try a handler's reads count before an instruction's own write even
         * where it can't throw, since the code put in front of it can.
         */
        List<Integer> readsFrom(int index, int register) {
            return reads(List.of(index), register, guarded);
        }

        /** The reads of [register] on a path from [starts] before a write, a handler in [handlers] seeing the value from before it. */
        List<Integer> reads(List<Integer> starts, int register, List<List<Integer>> handlers) {
            Set<Integer> reads = new TreeSet<>();
            BitSet seen = new BitSet();
            Deque<Integer> work = new ArrayDeque<>();
            for (int next : starts) if (!seen.get(next)) { seen.set(next); work.add(next); }
            while (!work.isEmpty()) {
                int n = work.removeFirst();
                Instruction i = layout.instructions.get(n);
                String name = i.getOpcode().name;
                boolean wide = name.contains("wide") || name.contains("long") || name.contains("double");
                boolean plainWrite = i.getOpcode().setsRegister() && !name.endsWith("/2addr") && i.getOpcode() != Opcode.CHECK_CAST;
                List<Integer> named = namedRegisters(i);
                for (int k = plainWrite ? 1 : 0; k < named.size(); k++) {
                    if (named.get(k) == register || wide && named.get(k) + 1 == register) reads.add(n);
                }
                List<Integer> next = new ArrayList<>(handlers.get(n));
                boolean writes = i.getOpcode().setsRegister() && i instanceof OneRegisterInstruction
                        && (registerA(i) == register || i.getOpcode().setsWideRegister() && registerA(i) + 1 == register);
                if (!writes) next.addAll(normal.get(n));
                for (int k : next) if (!seen.get(k)) { seen.set(k); work.add(k); }
            }
            return new ArrayList<>(reads);
        }

        boolean sourceOnEveryPath(int definition, int parameter, int use, int register, boolean allowNull) {
            BitSet[] before = new BitSet[layout.instructions.size()];
            before[0] = new BitSet(method.getImplementation().getRegisterCount());
            if (parameter >= 0) before[0].set(parameter);
            Deque<Integer> work = new ArrayDeque<>(List.of(0));
            while (!work.isEmpty()) {
                int n = work.removeFirst();
                Instruction i = layout.instructions.get(n);
                BitSet input = before[n], output = (BitSet) input.clone();
                if (i.getOpcode().setsRegister() && i.getOpcode() != Opcode.CHECK_CAST) {
                    int destination = ((OneRegisterInstruction) i).getRegisterA();
                    boolean copy = i.getOpcode() == Opcode.MOVE_OBJECT || i.getOpcode() == Opcode.MOVE_OBJECT_FROM16
                            || i.getOpcode() == Opcode.MOVE_OBJECT_16;
                    boolean explicitNull = allowNull && (i.getOpcode() == Opcode.CONST_4 || i.getOpcode() == Opcode.CONST_16
                            || i.getOpcode() == Opcode.CONST || i.getOpcode() == Opcode.CONST_HIGH16)
                            && ((WideLiteralInstruction) i).getWideLiteral() == 0;
                    output.set(destination, n == definition || explicitNull || copy && input.get(((TwoRegisterInstruction) i).getRegisterB()));
                    if (i.getOpcode().setsWideRegister()) output.clear(destination + 1);
                }
                for (int next : normal.get(n)) if (mergeSource(before, next, output)) work.add(next);
                // A throwing instruction's destination is written only along its normal edge.
                for (int next : exceptional.get(n)) if (mergeSource(before, next, input)) work.add(next);
            }
            return before[use] != null && before[use].get(register);
        }

        /** A missing Raw model supplies a null lookup key; a present model must supply its field. */
        boolean lookupOnEveryPath(int definition, int use, int register, int parameter) {
            BitSet[][] values = new BitSet[layout.instructions.size()][3], nulls = new BitSet[layout.instructions.size()][3];
            values[0][0] = new BitSet();
            nulls[0][0] = new BitSet();
            Deque<int[]> work = new ArrayDeque<>(List.of(new int[]{0, 0}));
            while (!work.isEmpty()) {
                int[] state = work.removeFirst();
                int at = state[0], rawState = state[1]; // 0 unknown, 1 absent, 2 present.
                Instruction instruction = layout.instructions.get(at);
                BitSet input = values[at][rawState], zeroInput = nulls[at][rawState];
                BitSet output = (BitSet) input.clone(), zeroOutput = (BitSet) zeroInput.clone();
                if (instruction.getOpcode().setsRegister() && instruction.getOpcode() != Opcode.CHECK_CAST) {
                    int destination = ((OneRegisterInstruction) instruction).getRegisterA();
                    boolean copy = instruction.getOpcode() == Opcode.MOVE_OBJECT || instruction.getOpcode() == Opcode.MOVE_OBJECT_FROM16
                            || instruction.getOpcode() == Opcode.MOVE_OBJECT_16;
                    boolean zero = (instruction.getOpcode() == Opcode.CONST_4 || instruction.getOpcode() == Opcode.CONST_16
                            || instruction.getOpcode() == Opcode.CONST || instruction.getOpcode() == Opcode.CONST_HIGH16)
                            && ((WideLiteralInstruction) instruction).getWideLiteral() == 0;
                    int source = copy ? ((TwoRegisterInstruction) instruction).getRegisterB() : -1;
                    output.set(destination, at == definition || copy && input.get(source));
                    zeroOutput.set(destination, zero || copy && zeroInput.get(source));
                    if (instruction.getOpcode().setsWideRegister()) {
                        output.clear(destination + 1);
                        zeroOutput.clear(destination + 1);
                    }
                }
                boolean test = (instruction.getOpcode() == Opcode.IF_EQZ || instruction.getOpcode() == Opcode.IF_NEZ)
                        && parameterOnEveryPath(at, ((OneRegisterInstruction) instruction).getRegisterA(), parameter);
                int target = test ? layout.addresses.get(at) + ((OffsetInstruction) instruction).getCodeOffset() : -1;
                for (int next : normal.get(at)) {
                    for (int nextState : test ? new int[]{1, 2} : new int[]{rawState}) {
                        if (test) {
                            if (rawState != 0 && rawState != nextState) continue;
                            boolean jump = (nextState == 1) == (instruction.getOpcode() == Opcode.IF_EQZ);
                            int destination = jump ? target : layout.addresses.get(at) + instruction.getCodeUnits();
                            if (layout.addresses.get(next) != destination) continue;
                        }
                        if (mergeLookup(values, nulls, next, nextState, output, zeroOutput)) work.add(new int[]{next, nextState});
                    }
                }
                for (int next : exceptional.get(at)) {
                    if (mergeLookup(values, nulls, next, rawState, input, zeroInput)) work.add(new int[]{next, rawState});
                }
            }
            boolean reaches = false;
            for (int state = 0; state < 3; state++) if (values[use][state] != null) {
                reaches = true;
                if (!values[use][state].get(register) && !(state == 1 && nulls[use][state].get(register))) return false;
            }
            return reaches;
        }

        static boolean mergeLookup(BitSet[][] values, BitSet[][] nulls, int at, int state, BitSet value, BitSet zero) {
            if (values[at][state] == null) {
                values[at][state] = (BitSet) value.clone();
                nulls[at][state] = (BitSet) zero.clone();
                return true;
            }
            BitSet merged = (BitSet) values[at][state].clone(), zeroMerged = (BitSet) nulls[at][state].clone();
            merged.and(value);
            zeroMerged.and(zero);
            if (merged.equals(values[at][state]) && zeroMerged.equals(nulls[at][state])) return false;
            values[at][state] = merged;
            nulls[at][state] = zeroMerged;
            return true;
        }

        static boolean mergeSource(BitSet[] before, int at, BitSet incoming) {
            if (before[at] == null) {
                before[at] = (BitSet) incoming.clone();
                return true;
            }
            BitSet joined = (BitSet) before[at].clone();
            joined.and(incoming);
            if (joined.equals(before[at])) return false;
            before[at] = joined;
            return true;
        }

        int string(String value) {
            List<Integer> matches = new ArrayList<>();
            for (int n = 0; n < layout.instructions.size(); n++) {
                Instruction i = layout.instructions.get(n);
                if (i instanceof ReferenceInstruction && ((ReferenceInstruction) i).getReference() instanceof StringReference
                        && reference(i).equals(value)) matches.add(n);
            }
            return featureOne(matches, "stock string " + value);
        }

        boolean reachableWithoutEdge(int target, int edgeFrom, int edgeTo) {
            Deque<Integer> work = new ArrayDeque<>(List.of(0));
            Set<Integer> visited = new HashSet<>();
            while (!work.isEmpty()) {
                int at = work.removeFirst();
                if (!visited.add(at)) continue;
                if (at == target) return true;
                for (int next : normal.get(at)) if (at != edgeFrom || next != edgeTo) work.add(next);
                work.addAll(exceptional.get(at));
            }
            return false;
        }

        ParsedFeatureValue parsed(String key, String type) {
            List<Instruction> body = layout.instructions;
            int literal = string(key);
            Set<FeatureUse> keyUses = uses(literal, -1);
            int comparison = featureOne(keyUses.stream().map(FeatureUse::index).distinct()
                    .filter(n -> reference(body.get(n)).equals(STRING_EQUALS)).toList(), key + " comparison");
            int[] arguments = invokeRegisters(body.get(comparison));
            int keyRegister = featureOne(keyUses.stream().filter(use -> use.index() == comparison
                    && Arrays.stream(arguments).anyMatch(register -> register == use.register()))
                    .map(FeatureUse::register).distinct().toList(), key + " comparison key register");
            requireFeature(arguments.length == 2 && sourceOnEveryPath(literal, -1, comparison, keyRegister, false),
                    "JSON key " + key + " does not preserve its exact literal on every comparison path");
            requireFeature(comparison + 3 < body.size() && body.get(comparison + 1).getOpcode() == Opcode.MOVE_RESULT
                    && body.get(comparison + 2).getOpcode() == Opcode.IF_EQZ
                    && ((OneRegisterInstruction) body.get(comparison + 1)).getRegisterA()
                    == ((OneRegisterInstruction) body.get(comparison + 2)).getRegisterA(), key + " has no direct key branch");
            int join = featureOne(normal.get(comparison + 2).stream().filter(n -> n != comparison + 3).toList(), key + " branch join");
            Set<Integer> branch = new HashSet<>();
            Deque<Integer> work = new ArrayDeque<>(List.of(comparison + 3));
            while (!work.isEmpty()) {
                int n = work.removeFirst();
                if (n != join && branch.add(n)) work.addAll(normal.get(n));
            }
            List<ParsedFeatureValue> values = new ArrayList<>();
            for (int n : branch) {
                Instruction i = body.get(n);
                if (!(i instanceof ReferenceInstruction) || !(((ReferenceInstruction) i).getReference() instanceof MethodReference)
                        || !isPlainInvoke(i.getOpcode()) || n + 1 >= body.size() || body.get(n + 1).getOpcode() != Opcode.MOVE_RESULT_OBJECT) continue;
                MethodReference call = (MethodReference) ((ReferenceInstruction) i).getReference();
                if (!call.getParameterTypes().equals(method.getParameterTypes())) continue;
                if (type.equals(FEATURE_STRING)) {
                    if (call.getReturnType().equals(type)) values.add(new ParsedFeatureValue(n + 1, null));
                } else if (n > 0 && n + 2 < body.size() && !isStaticInvoke(i.getOpcode())
                        && call.getName().equals("parseFromJsonParser") && call.getReturnType().equals("Ljava/lang/Object;")
                        && body.get(n + 2).getOpcode() == Opcode.CHECK_CAST && reference(body.get(n + 2)).equals(type)
                        && ((OneRegisterInstruction) body.get(n + 2)).getRegisterA() == ((OneRegisterInstruction) body.get(n + 1)).getRegisterA()
                        && body.get(n - 1).getOpcode() == Opcode.SGET_OBJECT
                        && ((OneRegisterInstruction) body.get(n - 1)).getRegisterA() == invokeRegisters(i)[0]) {
                    FieldReference loader = (FieldReference) ((ReferenceInstruction) body.get(n - 1)).getReference();
                    values.add(new ParsedFeatureValue(n + 1, loader.getType()));
                }
            }
            ParsedFeatureValue value = featureOne(values, "typed JSON value for " + key);
            int reader = value.result() - 1;
            requireFeature(!reachableWithoutEdge(reader, comparison + 2, comparison + 3),
                    "JSON key " + key + " true edge does not control its typed reader");
            requireFeature(method.getParameterTypes().size() == 1 && slots(method.getParameterTypes().get(0)) == 1,
                    key + " has no single JSON input parameter");
            int parameter = method.getImplementation().getRegisterCount() - 1;
            int[] readerArguments = invokeRegisters(body.get(reader));
            int input = isStaticInvoke(body.get(reader).getOpcode()) ? 0 : 1;
            requireFeature(readerArguments.length == input + 1 && parameterOnEveryPath(reader, readerArguments[input], parameter),
                    "JSON key " + key + " typed reader does not preserve the original JSON input on every path");
            return value;
        }
    }

    /** Code that holds the parsed feed item: the parser itself, or a static helper it hands the item to, with the item's uses there. */
    record ItemScope(FeatureFlow flow, Set<FeatureUse> items) {}

    /**
     * The static method [call] makes, with the register each argument arrives in, or null when it
     * isn't one in the app that takes exactly the words the call hands it.
     */
    static Map.Entry<Method, int[]> featureStaticHelper(Map<String, List<Method>> clean, Instruction call) {
        if (!isStaticInvoke(call.getOpcode()) || !(((ReferenceInstruction) call).getReference() instanceof MethodReference reference)) return null;
        List<Method> found = clean.getOrDefault(featureSig(reference), List.of());
        if (found.size() != 1 || !AccessFlags.STATIC.isSet(found.get(0).getAccessFlags()) || found.get(0).getImplementation() == null) return null;
        Method helper = found.get(0);
        int words = helper.getParameterTypes().stream().mapToInt(Registers::slots).sum();
        int[] registers = invokeRegisters(call);
        if (words != registers.length) return null;
        int[] arrivals = new int[words];
        for (int k = 0; k < words; k++) arrivals[k] = helper.getImplementation().getRegisterCount() - words + k;
        return Map.entry(helper, arrivals);
    }

    /**
     * The parser's scope and one for each static helper it hands the item to. 457's Redex moved the
     * parser's last stores into such helpers, and one of them builds the wrapper from the slots it
     * reads back off the item.
     */
    static List<ItemScope> featureItemScopes(Map<String, List<Method>> clean, FeatureFlow root, Set<FeatureUse> receivers) {
        List<ItemScope> scopes = new ArrayList<>(List.of(new ItemScope(root, receivers)));
        Set<String> seen = new HashSet<>();
        List<Instruction> body = root.layout.instructions;
        for (int call = 0; call < body.size(); call++) {
            if (!isStaticInvoke(body.get(call).getOpcode())) continue;
            int[] registers = invokeRegisters(body.get(call));
            List<Integer> itemAt = new ArrayList<>();
            for (int k = 0; k < registers.length; k++) if (receivers.contains(new FeatureUse(call, registers[k]))) itemAt.add(k);
            if (itemAt.isEmpty()) continue;
            Map.Entry<Method, int[]> helper = featureStaticHelper(clean, body.get(call));
            if (helper == null || !seen.add(featureSig(helper.getKey()))) continue;
            FeatureFlow flow = new FeatureFlow(helper.getKey());
            Set<FeatureUse> items = new HashSet<>();
            for (int k : itemAt) items.addAll(flow.uses(-1, helper.getValue()[k]));
            scopes.add(new ItemScope(flow, items));
        }
        return scopes;
    }

    static MethodReference featureWrapper(List<ItemScope> scopes, FieldReference slot, String model) {
        List<MethodReference> wrappers = new ArrayList<>();
        for (ItemScope scope : scopes) {
            FeatureFlow flow = scope.flow();
            for (int n = 0; n < flow.layout.instructions.size(); n++) {
                Instruction i = flow.layout.instructions.get(n);
                if (i.getOpcode() != Opcode.IGET_OBJECT || !reference(i).equals(slot.toString())) continue;
                for (FeatureUse use : flow.uses(n, -1)) {
                    Instruction call = flow.layout.instructions.get(use.index());
                    if (!isPlainInvoke(call.getOpcode()) || !(call instanceof ReferenceInstruction)
                            || !(((ReferenceInstruction) call).getReference() instanceof MethodReference)) continue;
                    MethodReference target = (MethodReference) ((ReferenceInstruction) call).getReference();
                    int[] args = invokeRegisters(call);
                    if (target.getName().equals("<init>") && target.getParameterTypes().equals(List.of(model))
                            && args.length == 2 && args[1] == use.register()) wrappers.add(target);
                }
            }
        }
        return featureOne(wrappers.stream().distinct().toList(), "wrapper consuming " + slot);
    }
}
