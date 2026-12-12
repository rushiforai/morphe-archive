import java.io.*;
import java.util.*;
import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;

/** Emits tab-separated DEX symbols and instruction references for migration audits. */
class DexSymbols {
    static String enc(String s) { return Base64.getEncoder().encodeToString(s.getBytes(java.nio.charset.StandardCharsets.UTF_8)); }
    public static void main(String[] args) throws Exception {
        var container = DexFileFactory.loadDexContainer(new File(args[0]), Opcodes.getDefault());
        for (var entry : container.getDexEntryNames()) for (var type : container.getEntry(entry).getDexFile().getClasses()) {
            System.out.println("C\t" + type.getType() + "\t" + type.getSuperclass());
            for (var field : type.getFields()) System.out.println("F\t" + field + "\t" + field.getAccessFlags());
            for (var method : type.getMethods()) {
                System.out.println("M\t" + method + "\t" + method.getAccessFlags());
                if (method.getImplementation() == null) continue;
                for (var insn : method.getImplementation().getInstructions()) {
                    String ref = insn instanceof ReferenceInstruction r ? r.getReference().toString() : "";
                    String literal = insn instanceof WideLiteralInstruction l ? Long.toString(l.getWideLiteral()) : "";
                    System.out.println("I\t" + insn.getOpcode() + "\t" + enc(ref) + "\t" + literal);
                }
            }
        }
    }
}
