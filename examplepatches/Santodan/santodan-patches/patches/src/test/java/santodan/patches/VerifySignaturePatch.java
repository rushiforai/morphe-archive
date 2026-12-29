package santodan.patches;

import app.morphe.patcher.util.proxy.mutableTypes.MutableClass;
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.immutable.ImmutableDexFile;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference;
import com.android.tools.smali.dexlib2.writer.pool.DexPool;
import java.io.*;
import java.util.*;

/** Integration checks for the Peafowl signature-verification bypass on a real input DEX. */
public final class VerifySignaturePatch {
    private static void require(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
    private static DexBackedDexFile read(String path) throws IOException {
        try (InputStream in = new BufferedInputStream(new FileInputStream(path))) {
            return DexBackedDexFile.fromInputStream(null, in);
        }
    }
    private static int units(List<Instruction> ins) {
        return ins.stream().mapToInt(Instruction::getCodeUnits).sum();
    }
    private static long returns(List<Instruction> ins) {
        return ins.stream().filter(i -> i.getOpcode() == Opcode.RETURN_VOID).count();
    }
    private static void mustReject(List<ClassDef> classes, String reason) {
        try {
            PeafowlSignatureBypassPatch.findUnique(classes);
            throw new AssertionError("Did not reject " + reason);
        } catch (IllegalStateException expected) {
            require(expected.getMessage().startsWith("Unsupported Peafowl bytecode:"), "Wrong rejection reason");
            System.out.println("PASS: rejects " + reason);
        }
    }

    public static void main(String[] args) throws Exception {
        DexBackedDexFile dex = read(args[0]);
        List<ClassDef> classes = new ArrayList<>(dex.getClasses());
        PeafowlSignatureBypassPatch.Match match = PeafowlSignatureBypassPatch.findUnique(classes);
        System.out.println("PASS: unique signature verifier: " + match.method);

        mustReject(Collections.emptyList(), "unrelated APK");

        ClassDef original = classes.stream().filter(c -> c.getType().equals(match.method.getDefiningClass())).findFirst().orElseThrow();
        List<ClassDef> duplicate = new ArrayList<>(classes);
        duplicate.add(original);
        mustReject(duplicate, "ambiguous application class");

        // Corrupt the failure message so the verifier can no longer be fingerprinted.
        MutableClass wrong = new MutableClass(original);
        MutableMethod wrongMethod = wrong.getMethods().stream().filter(m -> m.equals(match.method)).findFirst().orElseThrow();
        List<Instruction> wrongIns = PeafowlSignatureBypassPatch.instructions(wrongMethod);
        int messageIndex = match.throwIndex - 2; // const-string MESSAGE
        int messageRegister = ((OneRegisterInstruction) wrongIns.get(messageIndex)).getRegisterA();
        wrongMethod.getImplementation().replaceInstruction(messageIndex,
            new BuilderInstruction21c(Opcode.CONST_STRING, messageRegister, new ImmutableStringReference("different")));
        List<ClassDef> wrongClasses = new ArrayList<>(classes);
        wrongClasses.set(wrongClasses.indexOf(original), wrong);
        mustReject(wrongClasses, "changed verifier fingerprint");

        MutableClass modified = new MutableClass(original);
        MutableMethod target = modified.getMethods().stream().filter(m -> m.equals(match.method)).findFirst().orElseThrow();
        List<Instruction> before = PeafowlSignatureBypassPatch.instructions(target);
        int registers = target.getImplementation().getRegisterCount();
        require(before.get(match.throwIndex).getOpcode() == Opcode.THROW, "Expected throw at the failure exit");
        require(before.get(0).getOpcode() == Opcode.INVOKE_SUPER, "Expected super.onCreate first");

        PeafowlSignatureBypassPatch.apply(target, match);
        List<Instruction> after = PeafowlSignatureBypassPatch.instructions(target);
        require(registers == target.getImplementation().getRegisterCount(), "Register count changed");
        require(units(before) == units(after), "Code size changed");
        // Every instruction is either untouched or one of the intended replacements.
        int cursor = 0;
        for (int n = 0; n < before.size(); n++) {
            if (match.gates.contains(n)) {
                require(after.get(cursor++).getOpcode() == Opcode.NOP
                    && after.get(cursor++).getOpcode() == Opcode.NOP, "Gate must become two nops");
            } else if (match.gates.isEmpty() && n == match.throwIndex) {
                require(after.get(cursor++).getOpcode() == Opcode.RETURN_VOID, "Failure exit must become return-void");
            } else require(before.get(n) == after.get(cursor++), "Unexpected mutation at " + n);
        }
        require(cursor == after.size(), "Unexpected extra instructions");
        if (match.gates.isEmpty()) {
            System.out.println("PASS: terminal check; one equal-width throw -> return-void");
            int remaining = 0;
            for (int n = 0; n < after.size(); n++)
                if (PeafowlSignatureBypassPatch.securityExceptionThrow(after, n)) remaining++;
            require(remaining == 0, "A SecurityException throw still remains in onCreate");
        } else {
            // Returning early would skip initialization, so no return may be introduced.
            require(returns(before) == returns(after), "Return count changed");
            require(match.gates.size() == 2, "Expected both certificate loop branches");
            System.out.println("PASS: gated initialization; both mismatch branches fall through");
        }
        classes.set(classes.indexOf(original), modified);
        mustReject(classes, "already patched verifier");

        DexPool.writeTo(args[1], new ImmutableDexFile(dex.getOpcodes(), classes));
        DexBackedDexFile roundTrip = read(args[1]);
        require(roundTrip.getClasses().size() == dex.getClasses().size(), "Class count changed");
        int verified = 0;
        for (ClassDef c : roundTrip.getClasses()) if (c.getType().equals(original.getType()))
            for (Method m : c.getMethods()) if (m.equals(match.method)) {
                List<Instruction> ins = PeafowlSignatureBypassPatch.instructions(m);
                require(ins.size() == after.size(), "Patch lost in DEX round trip");
                for (int n = 0; n < ins.size(); n++)
                    require(ins.get(n).getOpcode() == after.get(n).getOpcode(), "Patch lost in DEX round trip at " + n);
                verified++;
            }
        require(verified == 1, "Patched method missing from written DEX");
        System.out.println("PASS: DEX writes/reloads with the neutralized verifier intact");
    }
}
