/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 */
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;

import java.io.BufferedInputStream;
import java.nio.file.Path;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeMap;
import java.util.zip.ZipFile;

/** java -cp cli-2.1.1.jar CheckNativeAdmission.java patched-21.49.128.apk [...] */
class CheckNativeAdmission {
    private static final String ELEMENTS = "Lcom/google/android/libraries/multiplatform/elements/";
    private static final String NODE = ELEMENTS + "runtime/NodeTreeProcessorImpl;";
    private static final String CARD = "Lapp/morphe/extension/youtube/patches/utils/NativeFeedCard";
    private static final String LONG = "Ljava/util/concurrent/atomic/AtomicLong;";

    // The two inlined Runnable cases start at their processor lifetime reads, not unrelated switch arms.
    record Route(String owner, String method, boolean parsed, boolean measured, int receiver, int message) {}
    private static final Set<Route> ROUTES = Set.of(
            new Route(NODE, "aa", true, true, 1, 0),
            new Route("Lypf;", "run", false, true, 1, -1),
            new Route("Lyiq;", "run", false, false, 5, -1),
            new Route("Liiy;", "run", true, false, 0, 1));

    static void require(boolean ok, Object detail) {
        if (!ok) throw new AssertionError(detail);
    }

    static boolean call(Instruction insn, String type, String name) {
        return insn instanceof ReferenceInstruction ref && ref.getReference() instanceof MethodReference m
                && m.getDefiningClass().equals(type) && m.getName().equals(name);
    }

    static boolean hook(Instruction insn) {
        return call(insn, CARD + ";", "setElement") || call(insn, CARD + ";", "setParsed");
    }

    static boolean field(Instruction insn, String name) {
        return insn instanceof ReferenceInstruction ref && ref.getReference() instanceof FieldReference f
                && f.getDefiningClass().equals(NODE) && f.getName().equals(name);
    }

    static void checkBridge(Method method, TreeMap<Integer, Instruction> code, Set<String> targets) {
        var body = code.values().toArray(Instruction[]::new);
        require(body.length == 3 && body[0].getOpcode() == Opcode.IGET_WIDE && field(body[0], "c"), method);
        var load = (TwoRegisterInstruction) body[0];
        require(load.getRegisterA() == 0 && load.getRegisterB() == 1, method);
        String params = "J" + String.join("", method.getParameterTypes());
        String target = params.endsWith("IIZ") ? "jniSetElementAndDimensions" : "jniSetElement";
        require(call(body[1], NODE, target) && body[2].getOpcode() == Opcode.RETURN_VOID, method);
        var invoke = (RegisterRangeInstruction) body[1];
        var nativeCall = (MethodReference) ((ReferenceInstruction) invoke).getReference();
        require(invoke.getStartRegister() == 0 && invoke.getRegisterCount() == method.getImplementation()
                .getRegisterCount() && params.equals(String.join("", nativeCall.getParameterTypes())), method);
        require(targets.add(params), method);
    }

    static void checkOperands(Route route, Method method, TreeMap<Integer, Instruction> code, int pc,
                              boolean dimensions) {
        Instruction invoke = code.get(pc);
        var range = (RegisterRangeInstruction) invoke;
        var ref = (MethodReference) ((ReferenceInstruction) invoke).getReference();
        String params = CARD + "$Processor;" + (route.parsed ? "Ljava/lang/Object;JJJZ" : "[BJZ")
                + (dimensions ? "IIZ" : "");
        require(call(invoke, CARD + ";", route.parsed ? "setParsed" : "setElement")
                && params.equals(String.join("", ref.getParameterTypes())), route);
        int expected = route.parsed ? (route.measured ? 14 : 21) : !route.measured ? 10 : dimensions ? 6 : 19;
        require(range.getStartRegister() == expected && range.getRegisterCount() ==
                (route.parsed ? 9 : 5) + (dimensions ? 3 : 0), route);
        boolean receiver = false, message = !route.parsed;
        for (var it : code.headMap(pc, false).descendingMap().values()) {
            if (it.getOpcode() == Opcode.MOVE_OBJECT_FROM16) {
                var move = (TwoRegisterInstruction) it;
                if (route.parsed && move.getRegisterA() == expected + 1) {
                    message = move.getRegisterB() == route.message;
                }
                if (move.getRegisterA() == expected) {
                    receiver = move.getRegisterB() == route.receiver;
                    break;
                }
            }
        }
        require(receiver && message, "Lost processor or parsed owner: " + route);
        require(method.getImplementation().getTryBlocks().stream().anyMatch(t -> t.getStartCodeAddress() <= pc
                && pc < t.getStartCodeAddress() + t.getCodeUnitCount()), "Lost stock catch: " + route);
    }

    enum Admission { CLOSING, DEAD, RETRY_CLOSING, ACCEPT, RETRY_ACCEPT }

    // Follow the encoded lease tests, CAS retry and size/identity decisions. W selects dimensions, not
    // lifetime admission: an old measurement can still install the element with the plain overload.
    static void trace(Route route, Method method, TreeMap<Integer, Instruction> code, Admission admission,
                      boolean dimensions, boolean duplicate) {
        int pc = code.entrySet().stream().filter(e -> field(e.getValue(), "d"))
                .findFirst().orElseThrow().getKey();
        boolean admitted = false, retry = false;
        int sizeDecision = -1;
        int writes = 0, sizes = 0;
        for (int n = 0; n < code.size() * 2; n++) {
            Instruction insn = code.get(pc);
            if (call(insn, LONG, "decrementAndGet") || insn.getOpcode() == Opcode.RETURN_VOID
                    || call(insn, ELEMENTS + "NodeTreeProcessor;", "j")) {
                boolean accepted = admission == Admission.ACCEPT || admission == Admission.RETRY_ACCEPT;
                require(admitted == accepted && writes == (accepted && !duplicate ? 1 : 0)
                        && sizes == (duplicate && dimensions ? 1 : 0), route + " " + admission + " at " + pc);
                require(retry == (admission == Admission.RETRY_ACCEPT || admission == Admission.RETRY_CLOSING), route);
                return;
            }
            if (hook(insn)) {
                require(admitted, "Published before admission: " + route);
                checkOperands(route, method, code, pc, dimensions);
                writes++;
            }
            if (call(insn, NODE, "jniSetDimensions")) sizes++;
            if (call(insn, NODE, "W")) sizeDecision = code.higherKey(code.higherKey(pc));
            if (insn instanceof OffsetInstruction branch) {
                boolean take;
                switch (insn.getOpcode()) {
                    case GOTO, GOTO_16, GOTO_32 -> take = true;
                    case IF_NEZ -> {
                        if (!admitted) take = admission == Admission.CLOSING
                                || retry && admission == Admission.RETRY_CLOSING;
                        else if (pc == sizeDecision) take = dimensions;
                        else take = sizeDecision < 0 || duplicate;
                    }
                    case IF_LEZ -> take = admission == Admission.DEAD;
                    case IF_EQZ -> {
                        if (!admitted) {
                            int cas = code.lowerKey(code.lowerKey(pc));
                            require(call(code.get(cas), LONG, "compareAndSet"), route);
                            take = !retry && (admission == Admission.RETRY_ACCEPT
                                    || admission == Admission.RETRY_CLOSING);
                            retry |= take;
                            admitted = !take;
                        } else take = sizeDecision >= 0 && !duplicate;
                    }
                    case IF_EQ -> take = true;
                    case IF_NE -> take = !duplicate;
                    default -> throw new AssertionError(route + " " + insn.getOpcode());
                }
                if (take) {
                    pc += branch.getCodeOffset();
                    continue;
                }
            }
            pc += insn.getCodeUnits();
        }
        throw new AssertionError("No stock exit: " + route);
    }

    public static void main(String[] args) throws Exception {
        require(args.length > 0, "Pass a patched YouTube 21.49.128 APK");
        for (String file : args) {
            var seen = new HashSet<Route>();
            var targets = new HashSet<String>();
            int wrappers = 0, forwards = 0;
            try (var zip = new ZipFile(file)) {
                for (var entry : Collections.list(zip.entries())) {
                    if (!entry.getName().matches("classes[0-9]*\\.dex")) continue;
                    try (var input = new BufferedInputStream(zip.getInputStream(entry))) {
                        var dex = DexBackedDexFile.fromInputStream(Opcodes.getDefault(), input);
                        for (var type : dex.getClasses()) {
                            String owner = type.getType();
                            if (ROUTES.stream().noneMatch(r -> owner.equals(r.owner))) continue;
                            for (var method : type.getMethods()) {
                                if (method.getImplementation() == null) continue;
                                var code = new TreeMap<Integer, Instruction>();
                                int pc = 0, writes = 0;
                                for (var insn : method.getImplementation().getInstructions()) {
                                    code.put(pc, insn);
                                    pc += insn.getCodeUnits();
                                    if (hook(insn)) writes++;
                                    if (call(insn, NODE, "aa")) forwards++;
                                    if (call(insn, NODE, "jniSetElement")
                                            || call(insn, NODE, "jniSetElementAndDimensions")) {
                                        require(method.getName().equals("rvxSetElement"), method);
                                    }
                                }
                                if (method.getName().equals("rvxSetElement")) checkBridge(method, code, targets);
                                if (owner.equals(NODE) && Set.of("u", "v", "I", "J").contains(method.getName())) {
                                    wrappers++;
                                }
                                var route = ROUTES.stream().filter(r -> owner.equals(r.owner)
                                        && method.getName().equals(r.method)).findFirst().orElse(null);
                                if (route == null) {
                                    require(writes == 0, "Premature publication in " + method);
                                    continue;
                                }
                                require(writes == (route.measured ? 2 : 1), method);
                                for (var a : Admission.values()) trace(route, method, code, a, false, false);
                                if (route.measured) {
                                    trace(route, method, code, Admission.ACCEPT, true, false);
                                    if (!route.parsed) {
                                        trace(route, method, code, Admission.ACCEPT, false, true);
                                        trace(route, method, code, Admission.ACCEPT, true, true);
                                    }
                                }
                                seen.add(route);
                            }
                        }
                    }
                }
            }
            require(seen.equals(ROUTES) && wrappers == 4 && forwards == 2, seen);
            require(targets.equals(Set.of("J[BJZ", "J[BJZIIZ", "JJJJZ", "JJJJZIIZ")), targets);
            System.out.println(Path.of(file).getFileName() + ": six JNI routes, reject/retry and duplicate cases OK");
        }
    }
}
