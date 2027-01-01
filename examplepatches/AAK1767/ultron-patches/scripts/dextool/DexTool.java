import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
import com.android.tools.smali.dexlib2.util.ReferenceUtil;
import java.io.File;
import java.util.*;
import java.util.regex.Pattern;

/** Tiny dex inspector: strings, refs, classes, dump. Run: java -cp ... DexTool <cmd> <dexDir> <arg> [dexFilter] */
public class DexTool {
    static String sig(Method m) {
        StringBuilder b = new StringBuilder(m.getDefiningClass()).append("->").append(m.getName()).append("(");
        for (CharSequence p : m.getParameterTypes()) b.append(p);
        return b.append(")").append(m.getReturnType()).toString();
    }
    static String ins(Instruction i) {
        StringBuilder b = new StringBuilder(i.getOpcode().name);
        List<String> regs = new ArrayList<>();
        if (i instanceof FiveRegisterInstruction f) {
            int n = f.getRegisterCount();
            if (n > 0) regs.add("v" + f.getRegisterC());
            if (n > 1) regs.add("v" + f.getRegisterD());
            if (n > 2) regs.add("v" + f.getRegisterE());
            if (n > 3) regs.add("v" + f.getRegisterF());
            if (n > 4) regs.add("v" + f.getRegisterG());
        } else if (i instanceof RegisterRangeInstruction r) {
            regs.add("v" + r.getStartRegister() + ".." + "v" + (r.getStartRegister() + r.getRegisterCount() - 1));
        } else {
            if (i instanceof OneRegisterInstruction o) regs.add("v" + o.getRegisterA());
            if (i instanceof TwoRegisterInstruction t) regs.add("v" + t.getRegisterB());
            if (i instanceof ThreeRegisterInstruction h) regs.add("v" + h.getRegisterC());
        }
        if (!regs.isEmpty()) b.append(" {").append(String.join(", ", regs)).append("}");
        if (i instanceof ReferenceInstruction r) b.append(", ").append(ReferenceUtil.getReferenceString(r.getReference()));
        else if (i instanceof WideLiteralInstruction w) b.append(", #").append(w.getWideLiteral());
        else if (i instanceof NarrowLiteralInstruction n) b.append(", #").append(n.getNarrowLiteral());
        else if (i instanceof OffsetInstruction o) b.append(", ").append(o.getCodeOffset());
        return b.toString();
    }
    public static void main(String[] a) throws Exception {
        String cmd = a[0]; File dir = new File(a[1]); String arg = a[2];
        Pattern filter = a.length > 3 ? Pattern.compile(a[3]) : null;
        Pattern rx = Pattern.compile(arg, Pattern.CASE_INSENSITIVE);
        File[] dexes = dir.listFiles((d, n) -> n.matches("classes\\d*\\.dex"));
        Arrays.sort(dexes, Comparator.comparing(File::getName));
        for (File f : dexes) {
            if (filter != null && !filter.matcher(f.getName()).find()) continue;
            DexFile dex = DexFileFactory.loadDexFile(f, Opcodes.getDefault());
            for (ClassDef c : dex.getClasses()) {
                String t = c.getType();
                switch (cmd) {
                    case "classes" -> { if (rx.matcher(t).find()) System.out.println(f.getName() + "  " + t + "  extends " + c.getSuperclass() + (c.getInterfaces().isEmpty() ? "" : "  implements " + c.getInterfaces())); }
                    case "strings", "refs" -> {
                        for (Method m : c.getMethods()) {
                            MethodImplementation impl = m.getImplementation(); if (impl == null) continue;
                            int idx = 0;
                            for (Instruction i : impl.getInstructions()) {
                                if (i instanceof ReferenceInstruction r) {
                                    String s = ReferenceUtil.getReferenceString(r.getReference());
                                    boolean isStr = r.getReference() instanceof StringReference;
                                    if ((cmd.equals("strings") == isStr) && rx.matcher(s).find())
                                        System.out.println(f.getName() + "  " + sig(m) + " @" + idx + "  " + i.getOpcode().name + " " + s);
                                }
                                idx++;
                            }
                        }
                    }
                    case "dump" -> {
                        if (!t.equals(arg)) continue;
                        System.out.println("# " + f.getName() + "\n" + t + " extends " + c.getSuperclass() + " implements " + c.getInterfaces() + " flags=0x" + Integer.toHexString(c.getAccessFlags()));
                        for (Field fl : c.getFields()) System.out.println("  field " + fl.getName() + ":" + fl.getType() + " flags=0x" + Integer.toHexString(fl.getAccessFlags()));
                        for (Method m : c.getMethods()) {
                            System.out.println("\n  method " + sig(m) + " flags=0x" + Integer.toHexString(m.getAccessFlags()));
                            MethodImplementation impl = m.getImplementation(); if (impl == null) continue;
                            System.out.println("    registers=" + impl.getRegisterCount());
                            int idx = 0;
                            for (Instruction i : impl.getInstructions()) System.out.println("    " + (idx++) + ": " + ins(i));
                        }
                    }
                    default -> throw new IllegalArgumentException(cmd);
                }
            }
        }
    }
}