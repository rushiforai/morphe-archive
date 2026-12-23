package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.ExceptionHandler;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.TryBlock;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.SwitchElement;
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload;
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.Reference;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static dexdiff.Dex.*;
import static dexdiff.RegisterFlow.*;

/** Executable successors, including switch cases and only the handlers an instruction can reach. */
final class FeatureFlow {
    final Layout layout;
    final int registers;
    final Map<Integer, Object> parameters = new HashMap<>();
    final List<List<Integer>> normal = new ArrayList<>();
    final List<List<Integer>> handlers = new ArrayList<>();
    final Map<Integer, Integer> indexAt = new HashMap<>();
    final BitSet loopEntries = new BitSet();

    FeatureFlow(Method m) {
        layout = new Layout(m.getImplementation());
        registers = m.getImplementation().getRegisterCount();
        int parameter = registers;
        List<? extends CharSequence> types = m.getParameterTypes();
        for (int n = types.size() - 1; n >= 0; n--) {
            String type = types.get(n).toString();
            boolean wide = type.equals("J") || type.equals("D");
            parameter -= wide ? 2 : 1;
            if (parameter < 0) break; // Structural validation reports malformed parameter layouts.
            if (wide) {
                parameters.put(parameter, new WideValue(null, parameter));
                parameters.put(parameter + 1, new HighHalf(parameter));
            } else if (type.startsWith("L") || type.startsWith("[")) parameters.put(parameter, new ObjectValue(parameter, false));
        }
        if (!AccessFlags.STATIC.isSet(m.getAccessFlags()) && parameter > 0) parameters.put(parameter - 1, new ObjectValue(parameter - 1, true));
        for (int at = 0; at < layout.instructions.size(); at++) indexAt.put(layout.addresses.get(at), at);
        for (int at = 0; at < layout.instructions.size(); at++) {
            Instruction i = layout.instructions.get(at);
            int address = layout.addresses.get(at);
            List<Integer> next = new ArrayList<>();
            List<Integer> caught = new ArrayList<>();
            if (i.getOpcode().canContinue()) add(next, address + i.getCodeUnits());
            if (i instanceof OffsetInstruction && i.getOpcode() != Opcode.FILL_ARRAY_DATA) {
                int target = address + ((OffsetInstruction) i).getCodeOffset();
                if (i.getOpcode() == Opcode.PACKED_SWITCH || i.getOpcode() == Opcode.SPARSE_SWITCH) {
                    Instruction payload = layout.byAddress.get(target);
                    if (payload instanceof SwitchPayload) for (SwitchElement element : ((SwitchPayload) payload).getSwitchElements())
                        add(next, address + element.getOffset());
                } else add(next, target);
            }
            if (i.getOpcode().canThrow()) for (TryBlock<? extends ExceptionHandler> block : m.getImplementation().getTryBlocks()) {
                if (address < block.getStartCodeAddress() || address >= block.getStartCodeAddress() + block.getCodeUnitCount()) continue;
                for (ExceptionHandler handler : block.getExceptionHandlers()) add(caught, handler.getHandlerCodeAddress());
            }
            normal.add(next);
            handlers.add(caught);
            for (int target : next) if (target <= at) loopEntries.set(target);
        }
    }

    void add(List<Integer> into, int address) {
        Integer index = indexAt.get(address);
        if (index != null && !isPayload(layout.instructions.get(index))) into.add(index);
    }

    BitSet reachable(int start, boolean exceptions) {
        BitSet reached = new BitSet();
        Deque<Integer> work = new ArrayDeque<>();
        if (start >= 0 && start < normal.size()) work.add(start);
        while (!work.isEmpty()) {
            int at = work.poll();
            if (reached.get(at)) continue;
            reached.set(at);
            work.addAll(normal.get(at));
            if (exceptions) work.addAll(handlers.get(at));
        }
        return reached;
    }

    private record ObjectValue(int alias, boolean nonNull) {}
    private record WideValue(Long bits, int alias) {}
    private record HighHalf(int low) {}
    private record ControlState(int at, Map<Integer, Object> values, boolean controlled) {}
    private record ControlPoint(int at, boolean controlled) {}

    static int valueRegister(Instruction i) { return ((OneRegisterInstruction) i).getRegisterA(); }

    /** Normal paths after this control answers false. Unknown inputs explore both arms, not a proof of all paths. */
    BitSet afterControl(int call) {
        List<Instruction> body = layout.instructions;
        Reference ref = reference(body.get(call));
        if (!(ref instanceof MethodReference) || !((MethodReference) ref).getReturnType().equals("Z")
                || call + 1 >= body.size() || body.get(call + 1).getOpcode() != Opcode.MOVE_RESULT)
            return reachable(call + 1, false);
        BitSet reached = new BitSet();
        Set<ControlState> seen = new HashSet<>();
        Map<ControlPoint, Map<Integer, Object>> loops = new HashMap<>();
        Deque<ControlState> work = new ArrayDeque<>();
        work.add(new ControlState(0, Map.copyOf(parameters), false));
        while (!work.isEmpty()) {
            ControlState state = work.poll();
            if (loopEntries.get(state.at)) {
                ControlPoint point = new ControlPoint(state.at, state.controlled);
                Map<Integer, Object> previous = loops.get(point);
                // A changing loop value becomes unknown once and stays unknown. Stable booleans survive.
                Map<Integer, Object> joined = new HashMap<>(previous == null ? state.values : previous);
                Map<Integer, Object> incoming = state.values;
                joined.entrySet().removeIf(entry -> {
                    Object before = entry.getValue(), after = incoming.get(entry.getKey());
                    if (before.equals(after)) return false;
                    if ((before instanceof ObjectValue || Integer.valueOf(0).equals(before))
                            && (after instanceof ObjectValue || Integer.valueOf(0).equals(after))) {
                        entry.setValue(new ObjectValue(-1, before instanceof ObjectValue a && a.nonNull
                                && after instanceof ObjectValue b && b.nonNull));
                        return false;
                    }
                    if (before instanceof WideValue && after instanceof WideValue) {
                        entry.setValue(new WideValue(null, -1));
                        return false;
                    }
                    return true;
                });
                Map<Integer, Object> values = Map.copyOf(joined);
                loops.put(point, values);
                state = new ControlState(state.at, values, state.controlled);
            }
            if (!seen.add(state)) continue;
            int at = state.at;
            Instruction i = body.get(at);
            boolean controlled = state.controlled || at == call + 1;
            if (controlled) reached.set(at);
            Map<Integer, Object> values = state.values;
            if (i.getOpcode().setsRegister()) {
                // A widened value is initialized but has no stable identity. Give a copied
                // source a fresh identity before clobbering overlapping destinations.
                if (i instanceof TwoRegisterInstruction copy) {
                    int source = copy.getRegisterB();
                    Object value = values.get(source), replacement = null;
                    if (i.getOpcode().name.startsWith("move-object") && value instanceof ObjectValue object && object.alias < 0)
                        replacement = new ObjectValue(nextAlias(values), object.nonNull);
                    if (i.getOpcode().name.startsWith("move-wide") && wide(values, source) instanceof WideValue wide
                            && wide.bits == null && wide.alias < 0)
                        replacement = new WideValue(null, nextAlias(values));
                    if (replacement != null) {
                        values = new HashMap<>(values);
                        values.put(source, replacement);
                    }
                }
                int destination = valueRegister(i);
                Map<Integer, Object> written = new HashMap<>(values);
                forget(written, destination);
                if (i.getOpcode().setsWideRegister()) {
                    forget(written, destination + 1);
                    WideValue value = wideValue(i, values);
                    if (value == null && !i.getOpcode().name.startsWith("move-wide")) value = new WideValue(null, nextAlias(values));
                    if (value != null && destination >= 0 && destination + 1 < registers) {
                        written.put(destination, value);
                        written.put(destination + 1, new HighHalf(destination));
                    }
                } else if (at == call + 1) written.put(destination, 0);
                else if (copiesConflict(i.getOpcode())) {
                    int sourceRegister = ((TwoRegisterInstruction) i).getRegisterB();
                    Object source = values.get(sourceRegister);
                    boolean objectMove = i.getOpcode().name.startsWith("move-object");
                    if (objectMove ? source instanceof ObjectValue || Integer.valueOf(0).equals(source)
                            : source instanceof Integer) written.put(destination, source);
                } else if (i instanceof NarrowLiteralInstruction && i.getOpcode().name.startsWith("const"))
                    written.put(destination, ((NarrowLiteralInstruction) i).getNarrowLiteral());
                else if (i.getOpcode() == Opcode.CHECK_CAST) {
                    if (values.containsKey(destination)) written.put(destination, values.get(destination));
                } else if (i.getOpcode().name.contains("object") || i.getOpcode() == Opcode.NEW_INSTANCE
                        || i.getOpcode() == Opcode.NEW_ARRAY || i.getOpcode() == Opcode.CONST_STRING
                        || i.getOpcode() == Opcode.CONST_STRING_JUMBO || i.getOpcode() == Opcode.CONST_CLASS)
                    written.put(destination, new ObjectValue(nextAlias(values), i.getOpcode().name.startsWith("new-") || i.getOpcode().name.startsWith("const-")));
                else {
                    Integer value = integerValue(i, values);
                    if (value != null) written.put(destination, value);
                }
                values = Map.copyOf(written);
            }
            if ((i.getOpcode().name.startsWith("div-int") || i.getOpcode().name.startsWith("rem-int"))
                    && Integer.valueOf(0).equals(integerRight(i, state.values))) continue;
            Integer chosen = null;
            Boolean taken = branchTaken(i, values);
            if (taken != null) chosen = taken
                    ? indexAt.getOrDefault(layout.addresses.get(at) + ((OffsetInstruction) i).getCodeOffset(), -1) : at + 1;
            else if ((i.getOpcode() == Opcode.PACKED_SWITCH || i.getOpcode() == Opcode.SPARSE_SWITCH) && integer(values.get(valueRegister(i))) != null) {
                chosen = at + 1;
                Instruction payload = layout.byAddress.get(layout.addresses.get(at) + ((OffsetInstruction) i).getCodeOffset());
                if (payload instanceof SwitchPayload) for (SwitchElement element : ((SwitchPayload) payload).getSwitchElements())
                    if (element.getKey() == integer(values.get(valueRegister(i)))) chosen = indexAt.getOrDefault(layout.addresses.get(at) + element.getOffset(), -1);
            }
            for (int next : normal.get(at)) if (chosen == null || chosen == next)
                work.add(new ControlState(next, values, controlled));
        }
        return reached;
    }

    /** Alias numbers name equal values within one state, never object allocation sites across iterations. */
    static int nextAlias(Map<Integer, Object> values) {
        Set<Integer> used = new HashSet<>();
        for (Object value : values.values()) {
            if (value instanceof ObjectValue object) used.add(object.alias);
            if (value instanceof WideValue wide && wide.bits == null) used.add(wide.alias);
        }
        int next = 0;
        while (used.contains(next)) next++;
        return next;
    }

    static void forget(Map<Integer, Object> values, int register) {
        Object old = values.remove(register);
        if (old instanceof WideValue) values.remove(register + 1);
        if (old instanceof HighHalf high) values.remove(high.low);
    }

    static WideValue wide(Map<Integer, Object> values, int register) {
        return values.get(register) instanceof WideValue value && new HighHalf(register).equals(values.get(register + 1)) ? value : null;
    }

    static WideValue wideValue(Instruction i, Map<Integer, Object> values) {
        if (i.getOpcode().name.startsWith("const-wide")) return new WideValue(((WideLiteralInstruction) i).getWideLiteral(), -1);
        if (i instanceof TwoRegisterInstruction pair) {
            if (i.getOpcode().name.startsWith("move-wide")) return wide(values, pair.getRegisterB());
            Integer source = integer(values.get(pair.getRegisterB()));
            if (source != null && i.getOpcode() == Opcode.INT_TO_LONG) return new WideValue(source.longValue(), -1);
            if (source != null && i.getOpcode() == Opcode.INT_TO_DOUBLE) return new WideValue(Double.doubleToRawLongBits(source.doubleValue()), -1);
        }
        return null;
    }

    static Integer integer(Object value) { return value instanceof Integer scalar ? scalar : null; }

    static Integer integerRight(Instruction i, Map<Integer, Object> values) {
        if (i instanceof NarrowLiteralInstruction) return ((NarrowLiteralInstruction) i).getNarrowLiteral();
        if (i instanceof ThreeRegisterInstruction) return integer(values.get(((ThreeRegisterInstruction) i).getRegisterC()));
        return i instanceof TwoRegisterInstruction ? integer(values.get(((TwoRegisterInstruction) i).getRegisterB())) : null;
    }

    /** Exact 32-bit scalar operations. Unsupported writes and unknown operands discard the destination. */
    static Integer integerValue(Instruction i, Map<Integer, Object> values) {
        if (i.getOpcode() == Opcode.CMP_LONG || i.getOpcode() == Opcode.CMPL_DOUBLE || i.getOpcode() == Opcode.CMPG_DOUBLE) {
            ThreeRegisterInstruction comparison = (ThreeRegisterInstruction) i;
            WideValue first = wide(values, comparison.getRegisterB()), second = wide(values, comparison.getRegisterC());
            if (first == null || second == null) return null;
            if (i.getOpcode() == Opcode.CMP_LONG && (comparison.getRegisterB() == comparison.getRegisterC()
                    || first.equals(second) && (first.bits != null || first.alias >= 0))) return 0;
            if (first.bits == null || second.bits == null) return null;
            if (i.getOpcode() == Opcode.CMP_LONG) return Long.compare(first.bits, second.bits);
            double a = Double.longBitsToDouble(first.bits), b = Double.longBitsToDouble(second.bits);
            if (Double.isNaN(a) || Double.isNaN(b)) return i.getOpcode() == Opcode.CMPL_DOUBLE ? -1 : 1;
            return a == b ? 0 : a < b ? -1 : 1;
        }
        if (i instanceof TwoRegisterInstruction) {
            Integer source = integer(values.get(((TwoRegisterInstruction) i).getRegisterB()));
            if (source != null) switch (i.getOpcode()) {
                case NEG_INT: return -source;
                case NOT_INT: return ~source;
                case INT_TO_BYTE: return (int) (byte) source.intValue();
                case INT_TO_CHAR: return (int) (char) source.intValue();
                case INT_TO_SHORT: return (int) (short) source.intValue();
                default: break;
            }
        }
        int leftRegister;
        if (i instanceof ThreeRegisterInstruction) leftRegister = ((ThreeRegisterInstruction) i).getRegisterB();
        else if (i instanceof TwoRegisterInstruction && i.getOpcode().name.endsWith("/2addr")) leftRegister = valueRegister(i);
        else if (i instanceof TwoRegisterInstruction && i instanceof NarrowLiteralInstruction)
            leftRegister = ((TwoRegisterInstruction) i).getRegisterB();
        else return null;
        Integer first = integer(values.get(leftRegister));
        Integer second = integerRight(i, values);
        String operation = i.getOpcode().name.split("/", 2)[0];
        if (operation.equals("and-int") && (Integer.valueOf(0).equals(first) || Integer.valueOf(0).equals(second))) return 0;
        if (operation.equals("or-int") && (Integer.valueOf(-1).equals(first) || Integer.valueOf(-1).equals(second))) return -1;
        if ((operation.equals("xor-int") || operation.equals("sub-int")) && !(i instanceof NarrowLiteralInstruction)) {
            int rightRegister = i instanceof ThreeRegisterInstruction ? ((ThreeRegisterInstruction) i).getRegisterC()
                    : ((TwoRegisterInstruction) i).getRegisterB();
            if (leftRegister == rightRegister) return 0;
        }
        if (first == null || second == null) return null;
        return switch (operation) {
            case "add-int" -> first + second;
            case "sub-int" -> first - second;
            case "rsub-int" -> second - first;
            case "mul-int" -> first * second;
            case "div-int" -> second == 0 ? null : first / second;
            case "rem-int" -> second == 0 ? null : first % second;
            case "and-int" -> first & second;
            case "or-int" -> first | second;
            case "xor-int" -> first ^ second;
            case "shl-int" -> first << second;
            case "shr-int" -> first >> second;
            case "ushr-int" -> first >>> second;
            default -> null;
        };
    }

    static Boolean branchTaken(Instruction i, Map<Integer, Object> values) {
        if (!i.getOpcode().name.startsWith("if-")) return null;
        Object firstValue = values.get(valueRegister(i));
        Object secondValue = i instanceof TwoRegisterInstruction ? values.get(((TwoRegisterInstruction) i).getRegisterB()) : Integer.valueOf(0);
        if (i.getOpcode() == Opcode.IF_EQ || i.getOpcode() == Opcode.IF_EQZ || i.getOpcode() == Opcode.IF_NE || i.getOpcode() == Opcode.IF_NEZ) {
            Boolean equal = null;
            if (firstValue instanceof ObjectValue first && secondValue instanceof ObjectValue second
                    && (first.alias >= 0 && first.alias == second.alias || i instanceof TwoRegisterInstruction pair
                    && pair.getRegisterA() == pair.getRegisterB())) equal = true;
            else if (firstValue instanceof ObjectValue first && first.nonNull && Integer.valueOf(0).equals(secondValue)
                    || secondValue instanceof ObjectValue second && second.nonNull && Integer.valueOf(0).equals(firstValue)) equal = false;
            if (equal != null) return (i.getOpcode() == Opcode.IF_EQ || i.getOpcode() == Opcode.IF_EQZ) == equal;
        }
        Integer first = integer(firstValue), second = integer(secondValue);
        if (first == null || second == null) return null;
        int compared = Integer.compare(first, second);
        return switch (i.getOpcode()) {
            case IF_EQ, IF_EQZ -> compared == 0;
            case IF_NE, IF_NEZ -> compared != 0;
            case IF_LT, IF_LTZ -> compared < 0;
            case IF_LE, IF_LEZ -> compared <= 0;
            case IF_GT, IF_GTZ -> compared > 0;
            case IF_GE, IF_GEZ -> compared >= 0;
            default -> null;
        };
    }
}
