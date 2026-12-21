import com.android.tools.smali.dexlib2.DexFileFactory;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;
import java.io.File;
import java.util.*;

/**
 * Verify all six blacklist cap/counter sites directly in a patched APK, found by shape rather than by
 * obfuscated name so the same test runs against every supported release.
 */
class BlacklistLimitDexTest {
    private static final String DATA = "Lorg/swiftapps/swiftbackup/blacklist/data/BlacklistData;";

    public static void main(String[] args) throws Exception {
        Map<String, Integer> sites = new TreeMap<>();
        var container = DexFileFactory.loadDexContainer(new File(args[0]), Opcodes.getDefault());
        for (String entry : container.getDexEntryNames()) {
            for (ClassDef cls : container.getEntry(entry).getDexFile().getClasses()) {
                for (Method method : cls.getMethods()) {
                    if (method.getImplementation() == null) continue;
                    String site = site(method);
                    if (site == null) continue;
                    int thousand = 0, hundred = 0;
                    boolean oldMessage = false, newMessage = false;
                    for (Instruction instruction : method.getImplementation().getInstructions()) {
                        if (instruction instanceof NarrowLiteralInstruction literal) {
                            if (literal.getNarrowLiteral() == 1000) thousand++;
                            if (literal.getNarrowLiteral() == 100) hundred++;
                        }
                        if (instruction instanceof ReferenceInstruction reference && reference.getReference() instanceof StringReference text) {
                            if (text.getString().equals(" (100/100)")) oldMessage = true;
                            if (text.getString().equals(" (1000/1000)")) newMessage = true;
                        }
                    }
                    // Same shape but unpatched and unrelated; a missed site shows up in the final count instead.
                    if (thousand == 0 && !oldMessage) continue;
                    if (site.equals("add") && !newMessage && !oldMessage) continue;
                    String where = site + " " + cls.getType() + "->" + method.getName();
                    if (oldMessage) throw new AssertionError(where + ": old message remains");
                    if (site.equals("add") && !newMessage) throw new AssertionError(where + ": new message missing");
                    // Counters may keep an unrelated, shared 100 (percentages); they gain one 1,000 before Const.p.
                    if (thousand != 1 || (!site.equals("counter") && hundred != 0)) {
                        throw new AssertionError(where + ": new=" + thousand + " old=" + hundred);
                    }
                    sites.merge(site, 1, Integer::sum);
                    System.out.println("Verified 1000-app limit: " + where);
                }
            }
        }
        Map<String, Integer> expected = Map.of("storage", 1, "add", 1, "menu", 1, "selection", 1, "counter", 2);
        if (!sites.equals(new TreeMap<>(expected))) throw new AssertionError("Sites " + sites + ", expected " + expected);
    }

    private static boolean calls(Method method, String owner, String name) {
        for (Instruction instruction : method.getImplementation().getInstructions()) {
            if (instruction instanceof ReferenceInstruction reference
                    && reference.getReference() instanceof com.android.tools.smali.dexlib2.iface.reference.MethodReference ref
                    && ref.getDefiningClass().equals(owner) && ref.getName().equals(name)) return true;
        }
        return false;
    }

    private static String site(Method method) {
        List<String> params = new ArrayList<>();
        for (CharSequence type : method.getParameterTypes()) params.add(type.toString());
        String name = method.getName();
        if (params.equals(List.of(DATA)) && method.getReturnType().equals(DATA) && calls(method, DATA, "getItems")) return "storage";
        if (name.equals("onClick") && params.equals(List.of("Landroid/view/View;"))) return "add";
        if (name.equals("invokeSuspend") && calls(method, DATA, "getItems")) return "menu";
        if (name.equals("onClick") && params.equals(List.of("Landroid/content/DialogInterface;", "I", "Z"))) return "selection";
        if (name.equals("invoke") && params.equals(List.of("Ljava/lang/Object;"))
                && calls(method, "Lorg/swiftapps/swiftbackup/common/Const;", "p")) return "counter";
        return null;
    }
}
