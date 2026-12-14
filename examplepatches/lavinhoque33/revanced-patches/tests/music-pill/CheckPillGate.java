/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavin33, 2026-12-13.
 */
import com.android.tools.smali.dexlib2.DexFileFactory;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;

import java.io.File;
import java.util.HashSet;
import java.util.Map;

/** java -cp cli-2.1.1.jar CheckPillGate.java version downloads-enabled.apk [version apk ...] */
class CheckPillGate {
    private static final Map<String, String> GATES = Map.of(
            "9.50.51", "Lhwi;->f()Z", "9.45.51", "Lhus;->g()Z", "9.40.51", "Lhvr;->g()Z",
            "9.15.51", "Lnjz;->i()Z", "8.30.54", "Lmwg;->h()Z");
    private static final String HOOK = "Lapp/morphe/extension/music/patches/downloads/PillAvailability;"
            + "->onToggleGate(Z)Z";

    public static void main(String[] args) throws Exception {
        if (args.length == 0 || args.length % 2 != 0) throw new IllegalArgumentException("Expected version/APK pairs");
        for (int i = 0; i < args.length; i += 2) {
            String gate = GATES.get(args[i]);
            if (gate == null) throw new IllegalArgumentException(args[i]);
            var dex = DexFileFactory.loadDexContainer(new File(args[i + 1]), Opcodes.getDefault());
            int matches = 0;
            for (String entry : dex.getDexEntryNames()) {
                for (var type : dex.getEntry(entry).getDexFile().getClasses()) {
                    if (!gate.startsWith(type.getType())) continue;
                    for (Method method : type.getMethods()) {
                        if (!gate.equals(method.toString())) continue;
                        checkReturns(method);
                        matches++;
                    }
                }
            }
            if (matches != 1) throw new AssertionError(gate + ": found " + matches + " gates");
            System.out.println(args[i] + ": all Song/Video gate returns use the availability override");
        }
    }

    private static void checkReturns(Method method) {
        var targets = new HashSet<Integer>();
        var protectedOffsets = new HashSet<Integer>();
        int pc = 0;
        Instruction previous = null, before = null;
        for (Instruction step : method.getImplementation().getInstructions()) {
            if (step instanceof OffsetInstruction branch) targets.add(pc + branch.getCodeOffset());
            if (step.getOpcode() == Opcode.RETURN) {
                if (!(before instanceof ReferenceInstruction call) || !HOOK.equals(call.getReference().toString())
                        || previous.getOpcode() != Opcode.MOVE_RESULT
                        || ((OneRegisterInstruction) previous).getRegisterA()
                        != ((OneRegisterInstruction) step).getRegisterA()) {
                    throw new AssertionError(method + ": unhooked return at " + pc);
                }
                protectedOffsets.add(pc - previous.getCodeUnits());
                protectedOffsets.add(pc);
            }
            pc += step.getCodeUnits();
            before = previous;
            previous = step;
        }
        if (protectedOffsets.isEmpty()) throw new AssertionError(method + ": no returns");
        targets.retainAll(protectedOffsets);
        if (!targets.isEmpty()) throw new AssertionError(method + ": branches bypass hook at " + targets);
    }
}
