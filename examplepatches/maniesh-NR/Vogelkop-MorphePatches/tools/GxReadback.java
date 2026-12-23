import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c;
import com.android.tools.smali.dexlib2.iface.reference.*;
import java.util.*;
import java.io.File;

// Follow class definitions and their actual code items; unused DEX data isn't executable.
class GxReadback {
    static Map<String,Integer> read(String path) throws Exception {
        var out = new TreeMap<String,Integer>();
        var dex = DexFileFactory.loadDexContainer(new File(path), Opcodes.getDefault());
        for (String file : dex.getDexEntryNames()) {
            for (var c : dex.getEntry(file).getDexFile().getClasses()) {
                for (var m : c.getMethods()) {
                    if (!m.getName().equals("<clinit>") || m.getImplementation() == null) continue;
                    var ops = new ArrayList<Instruction>();
                    m.getImplementation().getInstructions().forEach(ops::add);
                    if (ops.size() != 7 || ops.get(2).getOpcode() != Opcode.CONST_4 ||
                        !(ops.get(3) instanceof ReferenceInstruction ref) ||
                        !(ref.getReference() instanceof StringReference key) ||
                        !(ops.get(4) instanceof Instruction35c call) ||
                        !(call.getReference() instanceof MethodReference method) ||
                        !method.getDefiningClass().equals("Lgi8;") || !method.getName().equals("<init>") ||
                        !method.getParameterTypes().toString().equals("[Ljava/lang/String;, Lal8;, Z]") ||
                        call.getRegisterCount() != 4 ||
                        call.getRegisterD() != ((OneRegisterInstruction)ops.get(3)).getRegisterA() ||
                        call.getRegisterF() != ((OneRegisterInstruction)ops.get(2)).getRegisterA()) continue;
                    int literal = ((NarrowLiteralInstruction)ops.get(2)).getNarrowLiteral();
                    if (out.put(key.getString(), literal) != null)
                        throw new IllegalStateException("Duplicate live preference: " + key.getString());
                }
            }
        }
        return out;
    }
    public static void main(String[] args) throws Exception {
        var before = read(args[0]);
        var after = read(args[1]);
        if (before.size()<3 || !Objects.equals(before.replace("show_top_sites", 0), 1) ||
            !Objects.equals(before.replace("highlights", 0), 1) ||
            !Objects.equals(before.replace("ad_blocking", 1), 0) ||
            !Objects.equals(before.replace("promotional_notification", 0), 1) ||
            !Objects.equals(before.replace("extended_statistics", 0), 1) ||
            !Objects.equals(before.replace("show_trending", 0), 1) ||
            !before.equals(after)) throw new IllegalStateException("GX preference mismatch: "+before.size()+" / "+after.size());
        System.out.println("PASS GX ad blocking on, promotions, statistics trending, highlights and top sites off, "+(before.size()-6)+" other defaults preserved");
    }
}
