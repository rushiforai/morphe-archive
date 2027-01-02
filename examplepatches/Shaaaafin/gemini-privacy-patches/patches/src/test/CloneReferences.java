import com.android.tools.smali.dexlib2.DexFileFactory;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.MethodImplementation;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;

import java.io.File;
import java.util.Arrays;
import java.util.HashSet;

/** Report live DEX instructions, excluding unused IDs retained by dex merging. */
class CloneReferences {
    // An existing branch to the original return must not skip the injected helper.
    private static void checkProcessName(MethodImplementation body) {
        var jumps = new HashSet<Integer>();
        int offset = 0;
        int helperEnd = -1;
        boolean checked = false;
        for (var insn : body.getInstructions()) {
            if (insn instanceof OffsetInstruction branch) jumps.add(offset + branch.getCodeOffset());
            if (insn instanceof ReferenceInstruction ref && ref.getReference() instanceof MethodReference target
                    && target.getName().endsWith("StripCloneSuffix")) {
                helperEnd = offset + insn.getCodeUnits();
            }
            if (insn.getOpcode() == Opcode.RETURN_OBJECT) {
                if (helperEnd + 1 != offset || jumps.contains(offset) || jumps.contains(helperEnd)) {
                    throw new AssertionError("A process-name return can bypass clone normalization");
                }
                checked = true;
            }
            offset += insn.getCodeUnits();
        }
        if (!checked) throw new AssertionError("Missing process name return");
        System.out.println("PROCESS_NAME_OK");
    }

    public static void main(String[] args) throws Exception {
        var names = new HashSet<>(Arrays.asList(args).subList(1, args.length));
        var apk = DexFileFactory.loadDexContainer(new File(args[0]), Opcodes.forApi(36));
        for (var name : apk.getDexEntryNames()) {
            for (var cls : apk.getEntry(name).getDexFile().getClasses()) {
                for (var method : cls.getMethods()) {
                    var body = method.getImplementation();
                    if (body == null) continue;
                    for (var instruction : body.getInstructions()) {
                        if (instruction instanceof ReferenceInstruction r && r.getReference() instanceof MethodReference m
                                && m.getName().endsWith("StripCloneSuffix")) {
                            checkProcessName(body);
                            break;
                        }
                        if (!(instruction instanceof ReferenceInstruction ref)
                                || !(ref.getReference() instanceof StringReference literal)) continue;
                        var value = literal.getString();
                        if (names.contains(value) || value.startsWith("content://") &&
                                names.contains(value.substring(10).split("[/?#]", 2)[0])) {
                            System.out.println(value);
                        }
                    }
                }
            }
        }
    }
}
