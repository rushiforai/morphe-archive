import com.android.tools.smali.dexlib2.DexFileFactory;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
import com.android.tools.smali.dexlib2.iface.MultiDexContainer;

import java.io.*;
import java.util.*;

/** Usage: DexIndex <apk> <out.txt>. One line per method: class, signature, strings, calls, fields, types. */
public class DexIndex {
    public static void main(String[] args) throws Exception {
        MultiDexContainer<? extends DexBackedDexFile> c = DexFileFactory.loadDexContainer(new File(args[0]), Opcodes.getDefault());
        try (PrintWriter out = new PrintWriter(new BufferedWriter(new OutputStreamWriter(new FileOutputStream(args[1]), "UTF-8")))) {
            for (String entry : c.getDexEntryNames()) {
                if (!entry.startsWith("classes")) continue;
                DexBackedDexFile dex = c.getEntry(entry).getDexFile();
                for (ClassDef cd : dex.getClasses()) {
                    String cls = cd.getType() + " ext " + cd.getSuperclass() + " impl " + cd.getInterfaces()
                            + " acc 0x" + Integer.toHexString(cd.getAccessFlags());
                    for (Method m : cd.getMethods()) {
                        StringBuilder sb = new StringBuilder();
                        sb.append(cls).append(" | 0x").append(Integer.toHexString(m.getAccessFlags())).append(' ')
                          .append(m.getName()).append('(').append(String.join("", m.getParameterTypes().stream().map(Object::toString).toList()))
                          .append(')').append(m.getReturnType());
                        MethodImplementation impl = m.getImplementation();
                        if (impl != null) {
                            sb.append(" | n=").append(count(impl));
                            for (Instruction ins : impl.getInstructions()) {
                                if (ins instanceof ReferenceInstruction ri) {
                                    Reference r = ri.getReference();
                                    String op = ins.getOpcode().name;
                                    if (r instanceof StringReference s) sb.append(" S:\"").append(s.getString().replace("\n", "\\n")).append('"');
                                    else if (r instanceof MethodReference mr) sb.append(" M:").append(mr.getDefiningClass()).append("->").append(mr.getName())
                                            .append('(').append(String.join("", mr.getParameterTypes().stream().map(Object::toString).toList())).append(')').append(mr.getReturnType());
                                    else if (r instanceof FieldReference fr) sb.append(" F:").append(op).append(':').append(fr.getDefiningClass()).append("->").append(fr.getName()).append(':').append(fr.getType());
                                    else if (r instanceof TypeReference tr) sb.append(" T:").append(op).append(':').append(tr.getType());
                                } else if (ins instanceof WideLiteralInstruction wl && ins.getOpcode().name.startsWith("const")) {
                                    long v = wl.getWideLiteral();
                                    if (v > 0x7f000000L && v < 0x80000000L) sb.append(" L:0x").append(Long.toHexString(v));
                                }
                            }
                        }
                        out.println(sb);
                    }
                }
            }
        }
    }

    static int count(MethodImplementation impl) { int n = 0; for (Instruction i : impl.getInstructions()) n++; return n; }
}
