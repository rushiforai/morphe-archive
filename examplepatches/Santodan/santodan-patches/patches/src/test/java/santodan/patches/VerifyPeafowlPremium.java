package santodan.patches;

import app.morphe.patcher.util.proxy.mutableTypes.MutableClass;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.immutable.ImmutableDexFile;
import com.android.tools.smali.dexlib2.writer.pool.DexPool;
import java.io.*;
import java.util.*;

/** Integration checks for the Peafowl premium force on the original GMS_28.0.4 DEX. */
public final class VerifyPeafowlPremium {
    private static void require(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    private static DexBackedDexFile read(String path) throws IOException {
        try (InputStream in = new BufferedInputStream(new FileInputStream(path))) {
            return DexBackedDexFile.fromInputStream(null, in);
        }
    }

    private static String key(Instruction i) {
        if (!(i instanceof ReferenceInstruction)) return null;
        Object r = ((ReferenceInstruction) i).getReference();
        if (!(r instanceof FieldReference)) return null;
        FieldReference f = (FieldReference) r;
        return f.getDefiningClass() + "->" + f.getName() + ":" + f.getType();
    }

    private static int countSgets(List<ClassDef> classes, Set<String> keys) {
        int count = 0;
        for (ClassDef c : classes)
            for (Method m : c.getMethods())
                for (Instruction i : PeafowlPremiumPatch.instructions(m))
                    if (i.getOpcode() == Opcode.SGET_BOOLEAN && keys.contains(key(i))) count++;
        return count;
    }

    private static int countSputs(List<Instruction> ins, Set<String> keys) {
        int count = 0;
        for (Instruction i : ins)
            if (i.getOpcode() == Opcode.SPUT_BOOLEAN && keys.contains(key(i))) count++;
        return count;
    }

    private static int countConst4One(List<ClassDef> classes) {
        int count = 0;
        for (ClassDef c : classes)
            for (Method m : c.getMethods())
                for (Instruction i : PeafowlPremiumPatch.instructions(m))
                    if (i.getOpcode() == Opcode.CONST_4 && i instanceof NarrowLiteralInstruction
                        && ((NarrowLiteralInstruction) i).getNarrowLiteral() == 1) count++;
        return count;
    }

    private static int units(Method m) {
        int total = 0;
        for (Instruction i : PeafowlPremiumPatch.instructions(m)) total += i.getCodeUnits();
        return total;
    }

    private static boolean sameMethod(Method a, Method b) {
        return a.getDefiningClass().equals(b.getDefiningClass()) && a.getName().equals(b.getName())
            && a.getReturnType().equals(b.getReturnType())
            && a.getParameterTypes().equals(b.getParameterTypes())
            && a.getAccessFlags() == b.getAccessFlags();
    }

    private static Method findMethod(List<ClassDef> classes, Method wanted) {
        for (ClassDef c : classes)
            for (Method m : c.getMethods())
                if (sameMethod(m, wanted)) return m;
        return null;
    }

    private static void mustReject(List<ClassDef> candidate, String reason) {
        try {
            PeafowlPremiumPatch.findUnique(candidate);
            throw new AssertionError("Did not reject: " + reason);
        } catch (IllegalStateException expected) {
            require(expected.getMessage().startsWith("Unsupported Peafowl bytecode:"),
                "wrong rejection: " + expected.getMessage());
            System.out.println("PASS rejected (" + reason + "): " + expected.getMessage());
        }
    }

    private static void checkWriter(List<ClassDef> classes, PeafowlPremiumPatch.Plan plan) {
        List<Instruction> ins = PeafowlPremiumPatch.instructions(findMethod(classes, plan.writer));
        require(ins.size() >= 2, "writer too short");
        require(ins.get(0).getOpcode() == Opcode.CONST_4 && ins.get(0) instanceof OneRegisterInstruction
            && ((OneRegisterInstruction) ins.get(0)).getRegisterA() == 0
            && ((NarrowLiteralInstruction) ins.get(0)).getNarrowLiteral() == 1, "writer prefix const wrong");
        require(ins.get(1).getOpcode() == Opcode.RETURN_VOID, "writer prefix return wrong");
        System.out.println("PASS writer: short-circuited to sh4.h = true (" + ins.size() + " instructions)");
    }

    private static void checkOwnedSku(List<ClassDef> classes, PeafowlPremiumPatch.Plan plan) {
        List<Instruction> ins = PeafowlPremiumPatch.instructions(findMethod(classes, plan.ownedSku));
        int index = PeafowlPremiumPatch.returnIndex(ins);
        require(index >= 0, "ownedSku has no single return");
        require(ins.get(index) instanceof OneRegisterInstruction, "ownedSku return register changed");
        int reg = ((OneRegisterInstruction) ins.get(index)).getRegisterA();
        require(PeafowlPremiumPatch.forcedOwned(ins, reg), "ownedSku not forced");
        System.out.println("PASS ownedSku: return register v" + reg + " forced to 1 (" + ins.size() + " instructions)");
    }

    public static void main(String[] args) throws Exception {
        DexBackedDexFile dex = read(args[0]);
        List<ClassDef> classes = new ArrayList<>(dex.getClasses());

        // 1. Structure on the original.
        PeafowlPremiumPatch.Plan plan = PeafowlPremiumPatch.findUnique(classes);
        require(plan.readCount > 0, "no premium reads");
        require(plan.affected.contains(PeafowlPremiumPatch.MANAGER), "manager not affected");
        require(plan.affected.contains(PeafowlPremiumPatch.THEME_DIR), "theme dir not affected");
        System.out.println("PASS findUnique: writer=" + plan.writer.getDefiningClass() + "->" + plan.writer.getName()
            + " gate=" + plan.gate.getDefiningClass() + "->" + plan.gate.getName()
            + " ownedSku=" + plan.ownedSku.getDefiningClass() + "->" + plan.ownedSku.getName()
            + " affected=" + plan.affected.size() + " reads=" + plan.readCount);

        // 2. Unrelated APK.
        mustReject(new ArrayList<>(), "unrelated APK");

        // 3. Mutation mirroring the patch execute.
        int originalReads = countSgets(classes, PeafowlPremiumPatch.PREMIUM_READS);
        require(originalReads == plan.readCount, "readCount mismatch");
        int originalRestore = countSgets(classes, Set.of("Lpg4;->g:Z"));
        int originalConst = countConst4One(classes);
        int swept = 0;
        List<ClassDef> mutated = new ArrayList<>(classes);
        for (String type : plan.affected) {
            int index = -1;
            for (int n = 0; n < mutated.size(); n++)
                if (mutated.get(n).getType().equals(type)) { index = n; break; }
            require(index >= 0, "affected class missing: " + type);
            MutableClass cls = new MutableClass(mutated.get(index));
            swept += PeafowlPremiumPatch.sweep(cls);
            if (type.equals(PeafowlPremiumPatch.MANAGER))
                PeafowlPremiumPatch.forceWriter(PeafowlPremiumPatch.mutable(cls.getMethods(), plan.writer));
            if (type.equals(PeafowlPremiumPatch.THEME_DIR))
                PeafowlPremiumPatch.forceOwnedSku(PeafowlPremiumPatch.mutable(cls.getMethods(), plan.ownedSku));
            mutated.set(index, cls);
        }
        require(swept == originalReads, "swept " + swept + " != " + originalReads);
        System.out.println("PASS mutation: swept " + swept + " reads across " + plan.affected.size() + " classes");

        // 4. Patched invariants.
        require(countSgets(mutated, PeafowlPremiumPatch.PREMIUM_READS) == 0, "premium reads remain");
        require(countSgets(mutated, Set.of("Lpg4;->g:Z")) == originalRestore, "pg4.g reads changed");
        require(countConst4One(mutated) == originalConst + 2 * originalReads + 2, "const/4 one delta");

        // 5. Width invariants: only the writer (+2) grows; the sweep and the owned-sku force
        //    replace instructions in place, keeping every try-block address valid.
        for (ClassDef c : classes)
            for (Method m : c.getMethods()) {
                Method after = findMethod(mutated, m);
                require(after != null, "method missing after patch: " + m.getDefiningClass() + "->" + m.getName());
                int expected = sameMethod(m, plan.writer) ? 2 : 0;
                require(units(after) - units(m) == expected,
                    "width drift in " + m.getDefiningClass() + "->" + m.getName());
            }
        System.out.println("PASS width: every method preserved its code units");

        // 6. Gate: reads forced, stores preserved.
        List<Instruction> gb = PeafowlPremiumPatch.instructions(plan.gate);
        List<Instruction> ga = PeafowlPremiumPatch.instructions(findMethod(mutated, plan.gate));
        int gateReplaced = 0;
        for (Instruction i : gb)
            if (i.getOpcode() == Opcode.SGET_BOOLEAN && PeafowlPremiumPatch.PREMIUM_READS.contains(key(i))) gateReplaced++;
        require(gateReplaced > 0, "gate has no premium reads");
        for (Instruction i : ga)
            require(!(i.getOpcode() == Opcode.SGET_BOOLEAN && PeafowlPremiumPatch.PREMIUM_READS.contains(key(i))),
                "gate reads remain");
        require(countSputs(ga, PeafowlPremiumPatch.PREMIUM_READS) == countSputs(gb, PeafowlPremiumPatch.PREMIUM_READS),
            "gate stores changed");
        System.out.println("PASS gate: " + gateReplaced + " reads forced, stores preserved");

        // 7. Writer + owned-sku shape.
        checkWriter(mutated, plan);
        checkOwnedSku(mutated, plan);

        // 8. Already forced.
        mustReject(mutated, "already forced");

        // 9. Ambiguous writer.
        List<ClassDef> duplicated = new ArrayList<>(mutated);
        for (ClassDef c : mutated)
            if (c.getType().equals(PeafowlPremiumPatch.MANAGER)) duplicated.add(new MutableClass(c));
        mustReject(duplicated, "ambiguous writer");

        // 10. Write + round-trip.
        DexPool.writeTo(args[1], new ImmutableDexFile(dex.getOpcodes(), mutated));
        DexBackedDexFile roundTrip = read(args[1]);
        List<ClassDef> reread = new ArrayList<>(roundTrip.getClasses());
        require(reread.size() == mutated.size(), "class count changed");
        require(countSgets(reread, PeafowlPremiumPatch.PREMIUM_READS) == 0, "premium reads remain after round-trip");
        require(countSgets(reread, Set.of("Lpg4;->g:Z")) == originalRestore, "pg4.g changed after round-trip");
        checkWriter(reread, plan);
        checkOwnedSku(reread, plan);
        System.out.println("PASS round-trip: " + reread.size() + " classes written and re-read");
        System.out.println("ALL CHECKS PASSED");
    }
}
