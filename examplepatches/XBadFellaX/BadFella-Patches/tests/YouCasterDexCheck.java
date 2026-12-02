import java.io.*;
import java.util.*;
import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;

/** Verify YouCaster output DEX preserves unrelated classes/methods and sets local Pro state. */
class YouCasterDexCheck {
    static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    static Map<String, ClassDef> classes(String apkPath) throws Exception {
        var map = new TreeMap<String, ClassDef>();
        var dex = DexFileFactory.loadDexFile(new File(apkPath), null);
        for (var cls : dex.getClasses()) {
            map.put(cls.getType(), cls);
        }
        return map;
    }

    static String methodId(Method m) {
        return m.getDefiningClass() + "->" + m.getName() + "(" +
            String.join("", m.getParameterTypes()) + ")" + m.getReturnType();
    }

    static List<String> fields(ClassDef cls) {
        var list = new ArrayList<String>();
        for (var f : cls.getFields()) {
            list.add(f.getName() + ":" + f.getType() + ":" + f.getAccessFlags());
        }
        Collections.sort(list);
        return list;
    }

    static List<Instruction> instructions(Method m) {
        var result = new ArrayList<Instruction>();
        if (m.getImplementation() != null) {
            m.getImplementation().getInstructions().forEach(result::add);
        }
        return result;
    }

    static List<String> methodBody(Method m) {
        var impl = m.getImplementation();
        if (impl == null) return List.of("<abstract>");
        var list = new ArrayList<String>();
        list.add("regs=" + impl.getRegisterCount());
        for (var insn : impl.getInstructions()) {
            String s = insn.getOpcode().name;
            if (insn instanceof ReferenceInstruction ri) {
                s += " " + ri.getReference();
            } else if (insn instanceof NarrowLiteralInstruction nli) {
                s += " " + nli.getNarrowLiteral();
            }
            list.add(s);
        }
        return list;
    }

    public static void main(String[] args) throws Exception {
        var stock = classes(args[0]);
        var output = classes(args[1]);
        check(stock.keySet().equals(output.keySet()), "Class inventory changed");

        String prefsType = "Lcom/plusw/youcaster/data/local/preferences/SubscriptionPreferences;";
        check(output.containsKey(prefsType), "Missing SubscriptionPreferences");
        var prefsOut = output.get(prefsType);
        Method getStatusOut = null;
        for (var m : prefsOut.getMethods()) {
            if (m.getName().equals("getSubscriptionStatus") && m.getParameters().isEmpty()) {
                getStatusOut = m;
                break;
            }
        }
        check(getStatusOut != null, "Missing getSubscriptionStatus()");
        String statusType = getStatusOut.getReturnType();
        check(output.containsKey(statusType), "Missing status class: " + statusType);

        var statusInsns = instructions(getStatusOut);
        check(statusInsns.size() == 8, "Expected 8 instructions in getSubscriptionStatus");
        check(statusInsns.get(0).getOpcode() == Opcode.CONST_STRING &&
            ((StringReference) ((ReferenceInstruction) statusInsns.get(0)).getReference()).getString().equals("PRO"),
            "Expected PRO string in getSubscriptionStatus");
        check(statusInsns.get(1).getOpcode() == Opcode.INVOKE_STATIC, "Expected valueOf invoke");
        check(statusInsns.get(7).getOpcode() == Opcode.RETURN_OBJECT, "Expected return-object");

        var statusOut = output.get(statusType);
        Method isProOut = null;
        for (var m : statusOut.getMethods()) {
            if (m.getParameters().isEmpty() && m.getReturnType().equals("Z")) {
                isProOut = m;
                break;
            }
        }
        check(isProOut != null, "Missing isPro() method");
        var isProInsns = instructions(isProOut);
        check(isProInsns.size() == 2 &&
            isProInsns.get(0).getOpcode() == Opcode.CONST_4 &&
            ((NarrowLiteralInstruction) isProInsns.get(0)).getNarrowLiteral() == 1 &&
            isProInsns.get(1).getOpcode() == Opcode.RETURN,
            "Expected isPro() to return true");

        String edited1 = methodId(getStatusOut);
        String edited2 = methodId(isProOut);
        int unchanged = 0;
        for (var name : stock.keySet()) {
            var before = stock.get(name);
            var after = output.get(name);
            check(before.getAccessFlags() == after.getAccessFlags() &&
                Objects.equals(before.getSuperclass(), after.getSuperclass()) &&
                before.getInterfaces().equals(after.getInterfaces()) &&
                fields(before).equals(fields(after)),
                "Class metadata changed: " + name);
            var oldMethods = new TreeMap<String, Method>();
            var newMethods = new TreeMap<String, Method>();
            before.getMethods().forEach(m -> oldMethods.put(methodId(m), m));
            after.getMethods().forEach(m -> newMethods.put(methodId(m), m));
            check(oldMethods.keySet().equals(newMethods.keySet()), "Methods added/removed: " + name);
            for (var id : oldMethods.keySet()) {
                if (id.equals(edited1) || id.equals(edited2)) {
                    continue;
                }
                check(methodBody(oldMethods.get(id)).equals(methodBody(newMethods.get(id))),
                    "Unrelated method changed: " + id);
                unchanged++;
            }
        }
        System.out.println("Verified YouCaster DEX output: 2 edited methods, " + unchanged + " unchanged methods.");
    }
}
