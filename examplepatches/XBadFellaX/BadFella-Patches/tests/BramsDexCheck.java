import java.util.*;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.*;

/** Compare premium-only to stock, or combined output to the GmsCore-only baseline. */
class BramsDexCheck {
    static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        var before = RemoteAtvDexCheck.classes(args[0]);
        var after = RemoteAtvDexCheck.classes(args[1]);
        require(before.keySet().equals(after.keySet()), "Class inventory changed");
        var targets = new TreeMap<String, Long>();
        String pass, wallet, passOne = null;
        switch (args[2]) {
            case "1.5.29" -> { pass = "LD2/j;->H()Z"; wallet = "LQ1/V5;"; }
            case "1.5.30" -> { pass = "LD2/j;->H()Z"; wallet = "LQ1/j6;"; }
            case "1.5.44" -> { pass = "LD2/k;->B()Z"; wallet = "LQ1/Q6;"; passOne = "LQ1/i3;->e(Landroid/content/Context;)Z"; }
            case "1.5.49" -> { pass = "LD2/k;->B()Z"; wallet = "LQ1/Z6;"; passOne = "LQ1/j3;->e(Landroid/content/Context;)Z"; }
            default -> throw new AssertionError("Unreviewed stock version: " + args[2]);
        }
        targets.put(pass, 1L);
        if (passOne != null) targets.put(passOne, 1L);
        targets.put("LM1/d;->a()Z", 1L);
        targets.put("LL1/u;->b(LL1/u;II)I", (long)Integer.MAX_VALUE);
        var walletMethods = (args[2].equals("1.5.44") || args[2].equals("1.5.49"))
            ? List.of("f", "g") : List.of("d", "e");
        for (var name : walletMethods)
            targets.put(wallet + "->" + name + "(Landroid/content/Context;I)J", (long)Integer.MAX_VALUE);
        for (var signature : List.of("checkLicense(Landroid/content/Context;)V",
                "initializeLicenseCheck()V", "scheduleAppShutdown()V"))
            targets.put("Lcom/pairip/licensecheck/LicenseClient;->" + signature, null);
        var seen = new HashSet<String>();
        int unchanged = 0;
        for (var name : before.keySet()) {
            var a = before.get(name); var b = after.get(name);
            require(a.getAccessFlags() == b.getAccessFlags() &&
                Objects.equals(a.getSuperclass(), b.getSuperclass()) &&
                a.getInterfaces().equals(b.getInterfaces()) && a.getAnnotations().equals(b.getAnnotations()) &&
                RemoteAtvDexCheck.fields(a, false).equals(RemoteAtvDexCheck.fields(b, false)),
                "Class metadata changed: " + name);
            var methods = new TreeMap<String, Method>();
            for (var m : a.getMethods()) methods.put(DexInventory.id(m), m);
            int count = 0;
            for (var m : b.getMethods()) {
                count++;
                String id = DexInventory.id(m);
                var old = methods.get(id);
                require(old != null && old.getAccessFlags() == m.getAccessFlags() &&
                    old.getAnnotations().equals(m.getAnnotations()) &&
                    old.getHiddenApiRestrictions().equals(m.getHiddenApiRestrictions()),
                    "Method metadata changed: " + id);
                if (targets.containsKey(id)) {
                    require(seen.add(id), "Duplicate target: " + id);
                    var ins = new ArrayList<Instruction>();
                    m.getImplementation().getInstructions().forEach(ins::add);
                    Long value = targets.get(id);
                    if (value == null) require(ins.getFirst().getOpcode() == Opcode.RETURN_VOID, id);
                    else {
                        boolean wide = m.getReturnType().equals("J");
                        require(ins.getFirst().getOpcode() == (wide ? Opcode.CONST_WIDE_32 :
                            value == 1 ? Opcode.CONST_4 : Opcode.CONST), "Wrong constant opcode: " + id);
                        require(((WideLiteralInstruction)ins.getFirst()).getWideLiteral() == value &&
                            ((OneRegisterInstruction)ins.getFirst()).getRegisterA() == 0 &&
                            ins.get(1).getOpcode() == (wide ? Opcode.RETURN_WIDE : Opcode.RETURN) &&
                            ((OneRegisterInstruction)ins.get(1)).getRegisterA() == 0,
                            "Wrong return value: " + id);
                    }
                } else {
                    var x = DexInventory.describe(old, Set.of());
                    var y = DexInventory.describe(m, Set.of());
                    x.put("params", old.getParameterTypes().stream().map(Object::toString).toList());
                    y.put("params", m.getParameterTypes().stream().map(Object::toString).toList());
                    require(x.equals(y), "Unrelated method changed: " + id);
                    unchanged++;
                }
            }
            require(count == methods.size(), "Method removed: " + name);
        }
        require(seen.equals(targets.keySet()), "Missing premium edits: " + seen);
        System.out.println("PASS: " + targets.size() + " exact premium edits and " + unchanged + " unrelated methods retained");
    }
}
