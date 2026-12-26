package tools.sites;

import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedClassDef;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.ExceptionHandler;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.MethodImplementation;
import com.android.tools.smali.dexlib2.iface.TryBlock;
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.SwitchElement;
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload;
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Admissibility of a Ledger v1 `split` row on the input (ruling resources-5): instruction M loads the row's literal
 * into register r, nothing else writes r (or a wide pair covering r), N is no branch, switch or handler target and no
 * try boundary, and the reads of r before N and from N on are exactly the keep and rename consumers the row's anchor
 * lists as {@code `split-consumers <key> keep=insn/A,... rename=insn/B,...`}.
 */
final class Split {
    private static final Pattern CONSUMERS = Pattern.compile("`split-consumers ([^`]*) keep=(insn/[0-9]+(?:,insn/[0-9]+)*) rename=(insn/[0-9]+(?:,insn/[0-9]+)*)`");

    private Split() {}

    /** The source index M and insertion index N of a split locator `insn/N/from/M`. */
    record Locator(int n, int m) {
        static Locator of(String locator) {
            Matcher matcher = Ledger.SPLIT.matcher(locator);
            if (!matcher.matches()) throw new Ledger.Invalid("split", "bad locator " + locator);
            return new Locator(Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2)));
        }
    }

    /** How routing.md lists the consumers of one split row. */
    static String consumers(Ledger.Site site, Set<Integer> keep, Set<Integer> rename) {
        return "`split-consumers " + String.join(" ", site.dex(), site.cls(), site.member(), site.kind(), site.locator()) + " keep=" + join(keep) + " rename=" + join(rename) + "`";
    }

    /** Verifies one split row against the input DEX and the listing in its anchor [section]. */
    static void verify(Input input, Ledger.Site site, String section) {
        String where = String.join(" ", site.dex(), site.cls(), site.member(), site.locator());
        Locator at = Locator.of(site.locator());
        if (at.n() <= at.m()) throw new Ledger.Invalid("split", "N does not follow M " + where);
        Method method = method(input, site);
        MethodImplementation code = method == null ? null : method.getImplementation();
        if (code == null) throw new Ledger.Invalid("split", "no such method " + where);
        List<Instruction> insns = new ArrayList<>();
        code.getInstructions().forEach(insns::add);
        if (at.n() >= insns.size()) throw new Ledger.Invalid("split", "N outside the method " + where);

        Instruction source = insns.get(at.m());
        Opcode op = source.getOpcode();
        if ((op != Opcode.CONST_STRING && op != Opcode.CONST_STRING_JUMBO)
                || !(((ReferenceInstruction) source).getReference() instanceof StringReference literal)
                || !literal.getString().equals(site.before())) throw new Ledger.Invalid("split", "M does not load the literal " + where);
        int register = ((OneRegisterInstruction) source).getRegisterA();
        if (register >= code.getRegisterCount() - ins(method)) throw new Ledger.Invalid("split", "register is a parameter " + where);
        for (int i = 0; i < insns.size(); i++) {
            if (i != at.m() && writes(insns.get(i), register)) throw new Ledger.Invalid("split", "insn/" + i + " also writes the register " + where);
        }

        int[] address = new int[insns.size() + 1];
        for (int i = 0; i < insns.size(); i++) address[i + 1] = address[i] + insns.get(i).getCodeUnits();
        int n = address[at.n()];
        Set<Integer> targets = targets(insns, address);
        for (TryBlock<? extends ExceptionHandler> block : code.getTryBlocks()) {
            if (block.getStartCodeAddress() == n || block.getStartCodeAddress() + block.getCodeUnitCount() == n) throw new Ledger.Invalid("split", "N is a try boundary " + where);
            for (ExceptionHandler handler : block.getExceptionHandlers()) targets.add(handler.getHandlerCodeAddress());
        }
        if (targets.contains(n)) throw new Ledger.Invalid("split", "N is a branch, switch or handler target " + where);

        TreeSet<Integer> keep = new TreeSet<>();
        TreeSet<Integer> rename = new TreeSet<>();
        for (int i = 0; i < insns.size(); i++) {
            if (reads(insns.get(i), register)) (i < at.n() ? keep : rename).add(i);
        }
        if (!rename.contains(at.n())) throw new Ledger.Invalid("split", "N is not a read of the register " + where);
        if (keep.isEmpty()) throw new Ledger.Invalid("split", "no keep consumer before N " + where);
        Matcher listed = CONSUMERS.matcher(section);
        String key = String.join(" ", site.dex(), site.cls(), site.member(), site.kind(), site.locator());
        boolean found = false;
        while (listed.find()) {
            if (!listed.group(1).equals(key)) continue;
            if (found) throw new Ledger.Invalid("split", "consumers listed twice " + where);
            found = true;
            if (!listed.group(2).equals(join(keep)) || !listed.group(3).equals(join(rename))) {
                throw new Ledger.Invalid("split", "anchor consumers differ from the input: keep=" + join(keep) + " rename=" + join(rename) + " " + where);
            }
        }
        if (!found) throw new Ledger.Invalid("split", "anchor does not list the consumers " + where);
    }

    private static Method method(Input input, Ledger.Site site) {
        DexBackedDexFile dex;
        try {
            dex = DexBackedDexFile.fromInputStream(null, new ByteArrayInputStream(input.entry(site.dex())));
        } catch (IOException e) {
            throw new IllegalStateException("cannot read " + site.dex(), e);
        }
        for (DexBackedClassDef classDef : dex.getClasses()) {
            if (!classDef.getType().equals(site.cls())) continue;
            for (Method method : classDef.getMethods()) {
                String member = method.getName() + "(" + String.join("", method.getParameterTypes()) + ")" + method.getReturnType();
                if (member.equals(site.member())) return method;
            }
        }
        return null;
    }

    /** Number of parameter registers of [method], including `this` unless it is static. */
    private static int ins(Method method) {
        int count = (method.getAccessFlags() & 0x8) != 0 ? 0 : 1;
        for (CharSequence type : method.getParameterTypes()) count += type.toString().equals("J") || type.toString().equals("D") ? 2 : 1;
        return count;
    }

    private static boolean writes(Instruction insn, int register) {
        Opcode op = insn.getOpcode();
        if (!op.setsRegister() || !(insn instanceof OneRegisterInstruction one)) return false;
        int a = one.getRegisterA();
        return a == register || (op.setsWideRegister() && a + 1 == register);
    }

    /** Conservative: every operand register other than a destination, plus the high half of an operand of a wide opcode. */
    private static boolean reads(Instruction insn, int register) {
        Set<Integer> operands = new HashSet<>();
        if (insn instanceof FiveRegisterInstruction five) {
            int[] r = {five.getRegisterC(), five.getRegisterD(), five.getRegisterE(), five.getRegisterF(), five.getRegisterG()};
            for (int i = 0; i < five.getRegisterCount(); i++) operands.add(r[i]);
        } else if (insn instanceof RegisterRangeInstruction range) {
            for (int i = 0; i < range.getRegisterCount(); i++) operands.add(range.getStartRegister() + i);
        } else {
            if (insn instanceof OneRegisterInstruction one && !insn.getOpcode().setsRegister()) operands.add(one.getRegisterA());
            if (insn instanceof TwoRegisterInstruction two) operands.add(two.getRegisterB());
            if (insn instanceof ThreeRegisterInstruction three) operands.add(three.getRegisterC());
        }
        if (operands.contains(register)) return true;
        String name = insn.getOpcode().name;
        return operands.contains(register - 1) && (name.contains("wide") || name.contains("long") || name.contains("double"));
    }

    private static Set<Integer> targets(List<Instruction> insns, int[] address) {
        Set<Integer> targets = new HashSet<>();
        Map<Integer, Integer> switchAt = new HashMap<>();
        for (int i = 0; i < insns.size(); i++) {
            Instruction insn = insns.get(i);
            if (insn instanceof OffsetInstruction offset) {
                int target = address[i] + offset.getCodeOffset();
                targets.add(target);
                if (insn.getOpcode() == Opcode.PACKED_SWITCH || insn.getOpcode() == Opcode.SPARSE_SWITCH) switchAt.put(target, address[i]);
            }
        }
        for (int i = 0; i < insns.size(); i++) {
            if (insns.get(i) instanceof SwitchPayload payload) {
                Integer base = switchAt.get(address[i]);
                if (base == null) continue;
                for (SwitchElement element : payload.getSwitchElements()) targets.add(base + element.getOffset());
            }
        }
        return targets;
    }

    private static String join(Set<Integer> indexes) {
        List<String> out = new ArrayList<>();
        for (int i : indexes) out.add("insn/" + i);
        return String.join(",", out);
    }
}
