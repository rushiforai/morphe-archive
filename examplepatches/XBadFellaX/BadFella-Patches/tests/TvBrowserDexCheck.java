import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.immutable.*;
import com.android.tools.smali.dexlib2.immutable.instruction.*;
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore;
import com.android.tools.smali.dexlib2.writer.pool.DexPool;

/** Verify the real output, including every method outside the selected contracts. */
class TvBrowserDexCheck {
    static void check(boolean ok, String message) { if (!ok) throw new AssertionError(message); }
    static String fingerprint(Method m) throws Exception {
        var body = m.getImplementation();
        var copy = new ImmutableMethod(m.getDefiningClass(), m.getName(), m.getParameters(), m.getReturnType(),
            m.getAccessFlags(), m.getAnnotations(), m.getHiddenApiRestrictions(), new ImmutableMethodImplementation(
                body.getRegisterCount(), body.getInstructions(), body.getTryBlocks(), List.of()));
        var cls = new ImmutableClassDef(m.getDefiningClass(), 1, "Ljava/lang/Object;", List.of(), null,
            List.of(), List.of(), List.of(copy));
        var store = new MemoryDataStore();
        DexPool.writeTo(store, new ImmutableDexFile(Opcodes.getDefault(), List.of(cls)));
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(store.getData()));
    }
    static List<Instruction> instructions(Method m) {
        var result = new ArrayList<Instruction>();
        m.getImplementation().getInstructions().forEach(result::add);
        return result;
    }
    public static void main(String[] args) throws Exception {
        var stock = RemoteAtvDexCheck.classes(args[0]); var output = RemoteAtvDexCheck.classes(args[1]);
        var groups = Set.of(args[3].split(","));
        var targets = new TreeMap<String,String[]>();
        for (var line : Files.readAllLines(Path.of(args[2]))) {
            var row = line.split("\t");
            if (groups.contains(row[0])) check(targets.put(row[1], row) == null, "Duplicate contract");
        }
        check(!targets.isEmpty() && stock.keySet().equals(output.keySet()), "Class inventory changed");
        var seen = new HashSet<String>(); int unchanged = 0;
        for (var name : stock.keySet()) {
            var before = stock.get(name); var after = output.get(name);
            check(before.getAccessFlags() == after.getAccessFlags() &&
                Objects.equals(before.getSuperclass(), after.getSuperclass()) &&
                before.getInterfaces().equals(after.getInterfaces()) &&
                before.getAnnotations().equals(after.getAnnotations()) &&
                RemoteAtvDexCheck.fields(before, false).equals(RemoteAtvDexCheck.fields(after, false)),
                "Class metadata changed: " + name);
            var oldMethods = new TreeMap<String,Method>(); var newMethods = new TreeMap<String,Method>();
            before.getMethods().forEach(m -> oldMethods.put(DexInventory.id(m), m));
            after.getMethods().forEach(m -> newMethods.put(DexInventory.id(m), m));
            check(oldMethods.keySet().equals(newMethods.keySet()), "Methods added/removed: " + name);
            for (var id : oldMethods.keySet()) {
                var old = oldMethods.get(id); var patched = newMethods.get(id); var restored = patched;
                check(old.getAccessFlags() == patched.getAccessFlags() &&
                    old.getAnnotations().equals(patched.getAnnotations()) &&
                    old.getHiddenApiRestrictions().equals(patched.getHiddenApiRestrictions()), "Method metadata changed: " + id);
                var contract = targets.get(id);
                if (contract != null) {
                    check(seen.add(id) && fingerprint(old).equals(contract[3]), "Unreviewed stock method: " + id);
                    var code = instructions(patched); var original = instructions(old); var mode = contract[2];
                    check(patched.getImplementation().getRegisterCount() == old.getImplementation().getRegisterCount(), "Registers changed: " + id);
                    if (mode.startsWith("pro-")) {
                        int index = mode.equals("pro-read") ? 15 : 0;
                        int register = mode.equals("pro-read") ? 2 : 6;
                        var edit = code.get(index);
                        check(edit.getOpcode() == (mode.equals("pro-read") ? Opcode.CONST_4 : Opcode.CONST_16) &&
                            ((OneRegisterInstruction)edit).getRegisterA() == register &&
                            ((NarrowLiteralInstruction)edit).getNarrowLiteral() == 1, "Premium value not true: " + id);
                        code.set(index, original.get(index));
                        restored = new ImmutableMethod(patched.getDefiningClass(), patched.getName(), patched.getParameters(),
                            patched.getReturnType(), patched.getAccessFlags(), patched.getAnnotations(), patched.getHiddenApiRestrictions(),
                            new ImmutableMethodImplementation(patched.getImplementation().getRegisterCount(), code,
                                patched.getImplementation().getTryBlocks(), patched.getImplementation().getDebugItems()));
                    } else {
                        check(patched.getImplementation().getTryBlocks().isEmpty(), "Stub retains exception handlers: " + id);
                        if (mode.equals("void")) {
                            check(code.size() == 1 && code.get(0).getOpcode() == Opcode.RETURN_VOID, "Telemetry/ad code remains: " + id);
                        } else {
                            check(code.size() == 2 && ((OneRegisterInstruction)code.get(0)).getRegisterA() == 0 &&
                                ((OneRegisterInstruction)code.get(1)).getRegisterA() == 0, "Invalid return register: " + id);
                            check(code.get(1).getOpcode() == (mode.equals("false") ? Opcode.RETURN : Opcode.RETURN_OBJECT), "Invalid return type: " + id);
                            if (mode.equals("false") || mode.equals("null")) {
                                check(code.get(0).getOpcode() == Opcode.CONST_4 &&
                                    ((NarrowLiteralInstruction)code.get(0)).getNarrowLiteral() == 0, "Return is not false/null: " + id);
                            } else {
                                String ref = mode.equals("unit") ? "Lcf8;->a:Lcf8;" : "Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;";
                                check(code.get(0).getOpcode() == Opcode.SGET_OBJECT &&
                                    ((ReferenceInstruction)code.get(0)).getReference().toString().equals(ref), "Wrong coroutine result: " + id);
                            }
                        }
                        restored = old;
                    }
                } else unchanged++;
                check(DexInventory.describe(RevolutionDexCheck.canonicalTries(old), Set.of()).equals(
                    DexInventory.describe(RevolutionDexCheck.canonicalTries(restored), Set.of())), "Unexpected method change: " + id);
            }
        }
        check(seen.equals(targets.keySet()), "Missing changed methods");
        System.out.println("PASS: " + seen.size() + " reviewed edits; " + unchanged + " unrelated methods and all class/field metadata preserved");
    }
}
