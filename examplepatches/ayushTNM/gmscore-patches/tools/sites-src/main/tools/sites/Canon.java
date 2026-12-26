package tools.sites;

import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedClassDef;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedMethod;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedMethodImplementation;
import com.android.tools.smali.dexlib2.iface.ExceptionHandler;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.MethodImplementation;
import com.android.tools.smali.dexlib2.iface.TryBlock;
import com.android.tools.smali.dexlib2.iface.debug.DebugItem;
import com.android.tools.smali.dexlib2.iface.debug.EndLocal;
import com.android.tools.smali.dexlib2.iface.debug.LineNumber;
import com.android.tools.smali.dexlib2.iface.debug.LocalInfo;
import com.android.tools.smali.dexlib2.iface.debug.RestartLocal;
import com.android.tools.smali.dexlib2.iface.debug.SetSourceFile;
import com.android.tools.smali.dexlib2.iface.debug.StartLocal;
import com.android.tools.smali.dexlib2.iface.instruction.DualReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.SwitchElement;
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.formats.ArrayPayload;
import com.android.tools.smali.dexlib2.iface.instruction.formats.PackedSwitchPayload;
import com.android.tools.smali.dexlib2.iface.instruction.formats.SparseSwitchPayload;
import com.android.tools.smali.dexlib2.iface.reference.Reference;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;
import com.android.tools.smali.dexlib2.util.ReferenceUtil;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Canonical decoded form of input methods, shared by the precondition counts and the fingerprints of {@link Pre}.
 * One instruction renders as its opcode name, then its registers ({@code {v1,v2}} for invoke lists, {@code {v1..v5}}
 * for ranges, {@code v1,v2} otherwise), its literal ({@code #n}), its resolved references and its branch or payload
 * target as a decoded instruction index ({@code ->@n}). Nothing depends on offsets, pool indexes or labels.
 */
final class Canon {
    private Canon() {}

    /**
     * The six DEX of an input, decoded once. A test-only overlay can replace or remove single classes of one DEX
     * (decoded input negatives behind a test boundary); production never sets one.
     */
    static final class Dexes {
        final Map<String, DexBackedDexFile> files = new LinkedHashMap<>();
        private final Map<String, Map<String, DexBackedClassDef>> overlay = new HashMap<>();

        Dexes(Input input) {
            for (String name : Pins.DEX) {
                try {
                    files.put(name, DexBackedDexFile.fromInputStream(null, new ByteArrayInputStream(input.entry(name))));
                } catch (IOException e) {
                    throw new IllegalStateException("cannot decode " + name, e);
                }
            }
        }

        private Dexes(Dexes base) {
            files.putAll(base.files);
            base.overlay.forEach((dex, classes) -> overlay.put(dex, new HashMap<>(classes)));
        }

        /** Test-only: a copy where [type] in [dex] is [replacement], or absent when [replacement] is null. */
        Dexes with(String dex, String type, DexBackedClassDef replacement) {
            Dexes copy = new Dexes(this);
            copy.overlay.computeIfAbsent(dex, d -> new HashMap<>()).put(type, replacement);
            return copy;
        }

        private List<DexBackedClassDef> classes(String dex) {
            List<DexBackedClassDef> out = new ArrayList<>();
            Map<String, DexBackedClassDef> over = overlay.getOrDefault(dex, Map.of());
            for (DexBackedClassDef c : files.get(dex).getClasses()) {
                if (!over.containsKey(c.getType())) out.add(c);
            }
            for (DexBackedClassDef c : over.values()) if (c != null) out.add(c);
            return out;
        }

        /** Definitions of [type] in each DEX, in DEX order. */
        List<String> definitions(String type) {
            List<String> out = new ArrayList<>();
            for (String name : files.keySet()) {
                for (DexBackedClassDef c : classes(name)) if (c.getType().equals(type)) out.add(name);
            }
            return out;
        }

        DexBackedClassDef cls(String dex, String type) {
            for (DexBackedClassDef c : classes(dex)) if (c.getType().equals(type)) return c;
            return null;
        }
    }

    static String member(Method method) {
        return method.getName() + "(" + String.join("", method.getParameterTypes()) + ")" + method.getReturnType();
    }

    /** Concrete methods of [cls] with exactly this name and prototype. */
    static List<DexBackedMethod> concrete(DexBackedClassDef cls, String member) {
        List<DexBackedMethod> out = new ArrayList<>();
        if (cls == null) return out;
        for (DexBackedMethod method : cls.getMethods()) {
            if (member(method).equals(member) && method.getImplementation() != null) out.add(method);
        }
        return out;
    }

    /** Methods of [cls] with this name and prototype, abstract or not. */
    static int declared(DexBackedClassDef cls, String member) {
        int n = 0;
        if (cls == null) return 0;
        for (DexBackedMethod method : cls.getMethods()) if (member(method).equals(member)) n++;
        return n;
    }

    /** A decoded body: instructions with their code-unit addresses. */
    static final class Body {
        final List<Instruction> insns = new ArrayList<>();
        final List<Integer> address = new ArrayList<>();
        final Map<Integer, Integer> index = new HashMap<>();
        final int units;
        final MethodImplementation code;

        Body(MethodImplementation code) {
            this.code = code;
            int a = 0;
            for (Instruction insn : code.getInstructions()) {
                index.put(a, insns.size());
                insns.add(insn);
                address.add(a);
                a += insn.getCodeUnits();
            }
            index.put(a, insns.size());
            units = a;
        }

        int at(int address) {
            Integer i = index.get(address);
            if (i == null) throw new IllegalStateException("address " + address + " is inside an instruction");
            return i;
        }

        String render(int i) {
            return Canon.render(this, i);
        }

        List<String> rendered() {
            List<String> out = new ArrayList<>();
            for (int i = 0; i < insns.size(); i++) out.add(render(i));
            return out;
        }
    }

    static String render(Body body, int i) {
        Instruction insn = body.insns.get(i);
        Opcode op = insn.getOpcode();
        List<String> parts = new ArrayList<>();
        if (insn instanceof PackedSwitchPayload || insn instanceof SparseSwitchPayload) {
            int from = switchOf(body, i);
            StringBuilder s = new StringBuilder();
            for (SwitchElement e : ((com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload) insn).getSwitchElements()) {
                if (s.length() > 0) s.append(',');
                s.append(e.getKey()).append("->@").append(body.at(body.address.get(from) + e.getOffset()));
            }
            return op.name + " {" + s + "}";
        }
        if (insn instanceof ArrayPayload array) {
            return op.name + " width=" + array.getElementWidth() + " " + array.getArrayElements();
        }
        if (insn instanceof FiveRegisterInstruction five) {
            int[] r = {five.getRegisterC(), five.getRegisterD(), five.getRegisterE(), five.getRegisterF(), five.getRegisterG()};
            StringBuilder s = new StringBuilder("{");
            for (int k = 0; k < five.getRegisterCount(); k++) s.append(k == 0 ? "" : ",").append('v').append(r[k]);
            parts.add(s.append('}').toString());
        } else if (insn instanceof RegisterRangeInstruction range) {
            int start = range.getStartRegister();
            parts.add("{v" + start + "..v" + (start + range.getRegisterCount() - 1) + "}");
        } else {
            StringBuilder s = new StringBuilder();
            if (insn instanceof OneRegisterInstruction one) s.append('v').append(one.getRegisterA());
            if (insn instanceof TwoRegisterInstruction two) s.append(",v").append(two.getRegisterB());
            if (insn instanceof ThreeRegisterInstruction three) s.append(",v").append(three.getRegisterC());
            if (s.length() > 0) parts.add(s.toString());
        }
        if (insn instanceof WideLiteralInstruction wide) parts.add("#" + wide.getWideLiteral());
        else if (insn instanceof NarrowLiteralInstruction narrow) parts.add("#" + narrow.getNarrowLiteral());
        if (insn instanceof ReferenceInstruction ref) parts.add(reference(ref.getReference()));
        if (insn instanceof DualReferenceInstruction dual) parts.add(reference(dual.getReference2()));
        if (insn instanceof OffsetInstruction offset) parts.add("->@" + body.at(body.address.get(i) + offset.getCodeOffset()));
        return parts.isEmpty() ? op.name : op.name + " " + String.join(", ", parts);
    }

    private static int switchOf(Body body, int payload) {
        int target = body.address.get(payload);
        for (int k = 0; k < body.insns.size(); k++) {
            Instruction insn = body.insns.get(k);
            if ((insn.getOpcode() == Opcode.PACKED_SWITCH || insn.getOpcode() == Opcode.SPARSE_SWITCH) && insn instanceof OffsetInstruction o
                    && body.address.get(k) + o.getCodeOffset() == target) return k;
        }
        throw new IllegalStateException("payload without switch");
    }

    static String reference(Reference reference) {
        if (reference instanceof StringReference s) return Json.quote(s.getString());
        return ReferenceUtil.getReferenceString(reference);
    }

    /** Raw code item header values: registers, ins, outs, tries, from the data buffer. */
    static int[] raw(MethodImplementation code) {
        if (!(code instanceof DexBackedMethodImplementation backed)) throw new IllegalStateException("not a decoded code item");
        int start = backed.getInstructionsStartOffset();
        var buffer = backed.dexFile.getDataBuffer();
        return new int[] {buffer.readUshort(start - 16), buffer.readUshort(start - 14), buffer.readUshort(start - 12), buffer.readUshort(start - 10)};
    }

    /**
     * Full ordered listing of one input method: entry, flags, prototype, raw registers/ins/outs, instructions with
     * operands, literals, references and symbolic successors, payloads, half-open try ranges with ordered typed
     * handlers, parameter names and debug events at decoded indexes. The fingerprint is the SHA-256 of this text.
     */
    static String listing(String dex, DexBackedMethod method) {
        MethodImplementation code = method.getImplementation();
        Body body = new Body(code);
        StringBuilder out = new StringBuilder();
        int[] raw = raw(code);
        out.append("method ").append(dex).append(' ').append(method.getDefiningClass()).append("->").append(member(method)).append('\n');
        out.append("flags 0x").append(Integer.toHexString(method.getAccessFlags())).append('\n');
        out.append("raw registers=").append(raw[0]).append(" ins=").append(raw[1]).append(" outs=").append(raw[2]).append(" tries=").append(raw[3])
                .append(" instructions=").append(body.insns.size()).append(" units=").append(body.units).append('\n');
        for (int i = 0; i < body.insns.size(); i++) out.append(i).append(' ').append(body.render(i)).append('\n');
        for (TryBlock<? extends ExceptionHandler> t : code.getTryBlocks()) {
            out.append("try [").append(body.at(t.getStartCodeAddress())).append(',').append(body.at(t.getStartCodeAddress() + t.getCodeUnitCount())).append(')');
            for (ExceptionHandler h : t.getExceptionHandlers()) {
                out.append(' ').append(h.getExceptionType() == null ? "<any>" : h.getExceptionType()).append("->@").append(body.at(h.getHandlerCodeAddress()));
            }
            out.append('\n');
        }
        if (code instanceof DexBackedMethodImplementation backed) {
            Iterator<String> names = method.getParameterNames();
            List<String> list = new ArrayList<>();
            while (names.hasNext()) list.add(String.valueOf(names.next()));
            out.append("parameters ").append(list).append('\n');
        }
        for (DebugItem item : code.getDebugItems()) out.append("debug @").append(body.at(item.getCodeAddress())).append(' ').append(debug(item)).append('\n');
        return out.toString();
    }

    private static String debug(DebugItem item) {
        if (item instanceof LineNumber line) return "line " + line.getLineNumber();
        if (item instanceof StartLocal local) return "start-local v" + local.getRegister() + " " + local.getName() + " " + local.getType() + " " + local.getSignature();
        if (item instanceof EndLocal local) return "end-local v" + local.getRegister() + " " + ((LocalInfo) local).getName();
        if (item instanceof RestartLocal local) return "restart-local v" + local.getRegister() + " " + ((LocalInfo) local).getName();
        if (item instanceof SetSourceFile source) return "source " + source.getSourceFile();
        return "type " + item.getDebugItemType();
    }
}
