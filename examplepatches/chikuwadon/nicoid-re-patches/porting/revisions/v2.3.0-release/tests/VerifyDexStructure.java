import com.android.tools.smali.dexlib2.DexFileFactory;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.iface.MethodImplementation;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import java.io.File;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

/** Bounds and structural checks on all instruction streams, independently of ART. */
public final class VerifyDexStructure {
    private static long methods;
    private static long instructions;
    private static long branches;
    private static long tries;

    public static void main(String[] args) throws Exception {
        var dex = DexFileFactory.loadDexContainer(new File(args[0]), Opcodes.getDefault());
        var classNames = new HashSet<String>();
        for (String entry : dex.getDexEntryNames()) {
            for (var cls : dex.getEntry(entry).getDexFile().getClasses()) {
                if (!classNames.add(cls.getType())) throw new AssertionError("duplicate " + cls.getType());
                for (var method : cls.getMethods()) {
                    var impl = method.getImplementation();
                    if (impl == null) continue;
                    try { verify(impl); }
                    catch (AssertionError error) {
                        throw new AssertionError(cls.getType() + "->" + method.getName() + " " + error.getMessage(), error);
                    }
                }
            }
        }
        System.out.printf("PASS DEX=%d classes=%d method bodies=%d instructions=%d branch/switch targets=%d try regions=%d%n",
            dex.getDexEntryNames().size(), classNames.size(), methods, instructions, branches, tries);
    }

    private static void verify(MethodImplementation impl) {
        int total = 0, registers = impl.getRegisterCount();
        Map<Integer, Instruction> code = new HashMap<>();
        for (Instruction ins : impl.getInstructions()) {
            code.put(total, ins);
            total += ins.getCodeUnits();
            checkRegisters(ins, registers);
        }
        for (var entry : code.entrySet()) {
            Instruction ins = entry.getValue();
            if (!(ins instanceof OffsetInstruction jump)) continue;
            int at = entry.getKey();
            int target = at + jump.getCodeOffset();
            Instruction destination = code.get(target);
            check(destination != null, "branch outside instruction boundaries at " + at);
            switch (ins.getOpcode().name()) {
                case "PACKED_SWITCH", "SPARSE_SWITCH" -> {
                    check(destination instanceof SwitchPayload && target % 2 == 0, "bad switch payload");
                    for (var item : ((SwitchPayload) destination).getSwitchElements()) {
                        checkExecutable(code, at + item.getOffset());
                        branches++;
                    }
                }
                case "FILL_ARRAY_DATA" -> check(destination.getOpcode().name().equals("ARRAY_PAYLOAD") && target % 2 == 0, "bad array payload");
                default -> checkExecutable(code, target);
            }
            branches++;
        }
        for (var region : impl.getTryBlocks()) {
            int start = region.getStartCodeAddress(), end = start + region.getCodeUnitCount();
            check(start < end && (end == total || code.containsKey(end)), "bad try bound");
            checkExecutable(code, start);
            for (var handler : region.getExceptionHandlers()) checkExecutable(code, handler.getHandlerCodeAddress());
            tries++;
        }
        methods++;
        instructions += code.size();
    }

    private static void checkRegisters(Instruction ins, int count) {
        if (ins instanceof RegisterRangeInstruction range) {
            if (range.getRegisterCount() != 0) check(range.getStartRegister() + range.getRegisterCount() <= count, "register range");
        } else if (ins instanceof FiveRegisterInstruction five) {
            int[] registers = {five.getRegisterC(), five.getRegisterD(), five.getRegisterE(), five.getRegisterF(), five.getRegisterG()};
            for (int i = 0; i < five.getRegisterCount(); i++) check(registers[i] < count, "invoke register");
        } else {
            if (ins instanceof OneRegisterInstruction single) check(single.getRegisterA() < count, "register A");
            if (ins instanceof TwoRegisterInstruction two) check(two.getRegisterB() < count, "register B");
            if (ins instanceof ThreeRegisterInstruction three) check(three.getRegisterC() < count, "register C");
        }
    }

    private static void checkExecutable(Map<Integer, Instruction> code, int offset) {
        Instruction target = code.get(offset);
        check(target != null && !target.getOpcode().name().endsWith("_PAYLOAD"), "invalid code target " + offset);
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
