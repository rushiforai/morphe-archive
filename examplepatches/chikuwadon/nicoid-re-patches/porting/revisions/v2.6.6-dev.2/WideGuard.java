import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import java.io.BufferedInputStream;
import java.util.*;
import java.util.zip.ZipFile;

/** May-analysis of wide register writes reaching reference uses, including catch edges. */
public final class WideGuard {
    private final Map<Integer, BitSet> states = new HashMap<>();
    private final Queue<Integer> pending = new ArrayDeque<>();
    private final Set<String> findings = new TreeSet<>();
    private int inspected;
    private int owners;

    private void merge(int pc, BitSet incoming) {
        BitSet prior = states.get(pc);
        if (prior == null) {
            states.put(pc, (BitSet) incoming.clone());
            pending.add(pc);
        } else {
            int size = prior.cardinality();
            prior.or(incoming);
            if (prior.cardinality() != size) pending.add(pc);
        }
    }

    private static List<Integer> references(Instruction ins, String op) {
        List<Integer> refs = new ArrayList<>();
        if (op.startsWith("iget") || op.startsWith("iput") || op.startsWith("aget") ||
            op.startsWith("aput") || op.startsWith("move-object") || op.equals("instance-of") ||
            op.equals("array-length")) refs.add(((TwoRegisterInstruction) ins).getRegisterB());
        if (op.startsWith("monitor-") || op.equals("throw") || op.equals("return-object") ||
            op.equals("check-cast") || op.equals("fill-array-data") || op.startsWith("iput-object") ||
            op.startsWith("sput-object") || op.startsWith("aput-object"))
            refs.add(((OneRegisterInstruction) ins).getRegisterA());
        if (op.startsWith("invoke-") && ins instanceof ReferenceInstruction ri &&
            ri.getReference() instanceof MethodReference method && !op.contains("polymorphic")) {
            int[] regs;
            if (ins instanceof FiveRegisterInstruction f) {
                regs = new int[]{f.getRegisterC(), f.getRegisterD(), f.getRegisterE(),
                                 f.getRegisterF(), f.getRegisterG()};
            } else {
                var range = (RegisterRangeInstruction) ins;
                regs = new int[range.getRegisterCount()];
                for (int i = 0; i < regs.length; i++) regs[i] = range.getStartRegister() + i;
            }
            int k = 0;
            if (!op.startsWith("invoke-static")) refs.add(regs[k++]);
            for (CharSequence type : method.getParameterTypes()) {
                char c = type.charAt(0);
                if (c == 'L' || c == '[') refs.add(regs[k]);
                k += c == 'J' || c == 'D' ? 2 : 1;
            }
        }
        return refs;
    }

    private void scan(Method method) {
        var body = method.getImplementation();
        if (body == null) return;
        boolean wide = false;
        for (var ins : body.getInstructions()) {
            if (ins.getOpcode().setsWideRegister()) { wide = true; break; }
        }
        if (!wide) return;
        inspected++;
        String id = method.getDefiningClass() + "->" + method.getName();
        if (id.equals("Le/e/a/CacheHls;->download")) owners++;
        states.clear();
        Map<Integer, Instruction> code = new HashMap<>();
        int offset = 0;
        for (var ins : body.getInstructions()) {
            code.put(offset, ins);
            offset += ins.getCodeUnits();
        }
        merge(0, new BitSet());
        while (!pending.isEmpty()) {
            int pc = pending.remove();
            Instruction ins = code.get(pc);
            var opcode = ins.getOpcode();
            String op = opcode.name;
            BitSet regs = (BitSet) states.get(pc).clone();
            // A throwing instruction has not committed its destination.
            if (opcode.canThrow()) for (var block : body.getTryBlocks()) {
                int start = block.getStartCodeAddress();
                if (pc >= start && pc < start + block.getCodeUnitCount())
                    for (var handler : block.getExceptionHandlers())
                        merge(handler.getHandlerCodeAddress(), regs);
            }
            for (int v : references(ins, op))
                if (regs.get(v)) findings.add(id + " @" + Integer.toHexString(pc) + " " + op + " v" + v);
            if (opcode.setsRegister()) {
                int v = ((OneRegisterInstruction) ins).getRegisterA();
                regs.clear(v);
                if (opcode.setsWideRegister()) regs.set(v, v + 2);
            }
            if (opcode.canContinue()) merge(pc + ins.getCodeUnits(), regs);
            if (ins instanceof OffsetInstruction branch) {
                int dest = pc + branch.getCodeOffset();
                if (op.startsWith("goto") || op.startsWith("if-")) merge(dest, regs);
                if (op.endsWith("-switch"))
                    for (var item : ((SwitchPayload) code.get(dest)).getSwitchElements())
                        merge(pc + item.getOffset(), regs);
            }
        }
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 2 || !Set.of("parent", "candidate").contains(args[0]))
            throw new IllegalArgumentException("parent|candidate MPP_OR_APK");
        WideGuard audit = new WideGuard();
        try (ZipFile z = new ZipFile(args[1])) {
            for (var entry : Collections.list(z.entries())) {
                if (!entry.getName().matches(".*[.](dex|mpe)")) continue;
                try (var stream = new BufferedInputStream(z.getInputStream(entry))) {
                    var dex = DexBackedDexFile.fromInputStream(Opcodes.forApi(28), stream);
                    for (var c : dex.getClasses()) for (var method : c.getMethods()) audit.scan(method);
                }
            }
            String offset = z.getEntry("nicoid/helpers.mpe") == null ? "e6" : "e2";
            Set<String> expected = args[0].equals("parent") ?
                Set.of("Le/e/a/CacheHls;->download @" + offset + " invoke-virtual v7") : Set.of();
            System.out.println(args[0] + " wide methods=" + audit.inspected + " findings=" + audit.findings);
            if (audit.owners != 1 || !audit.findings.equals(expected))
                throw new AssertionError("Missing cache owner or unexpected wide/reference flow");
        }
    }
}
