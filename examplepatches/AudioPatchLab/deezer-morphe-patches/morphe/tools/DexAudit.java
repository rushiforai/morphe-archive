import java.io.File;
import java.util.*;
import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;

/** Reports newly unresolved app-owned DEX references relative to the original APK. */
class DexAudit {
    static Map<ClassDef, Set<String>> members = new IdentityHashMap<>();
    static Set<String> memberNames(ClassDef c) {
        return members.computeIfAbsent(c, key -> {
            var names = new HashSet<String>();
            for (var f : key.getFields()) { var s = f.toString(); names.add(s.substring(s.indexOf("->") + 2)); }
            for (var m : key.getMethods()) { var s = m.toString(); names.add(s.substring(s.indexOf("->") + 2)); }
            return names;
        });
    }
    static Map<String, ClassDef> load(String path) throws Exception {
        var result = new HashMap<String, ClassDef>();
        var container = DexFileFactory.loadDexContainer(new File(path), Opcodes.getDefault());
        for (var entry : container.getDexEntryNames()) for (var c : container.getEntry(entry).getDexFile().getClasses()) {
            if (result.put(c.getType(), c) != null) throw new IllegalStateException("Duplicate class: " + c.getType());
        }
        return result;
    }
    static boolean resolves(Map<String, ClassDef> classes, String owner, String member, Set<String> seen) {
        if (!seen.add(owner)) return false;
        var c = classes.get(owner);
        if (c == null) return false;
        if (memberNames(c).contains(member)) return true;
        if (c.getSuperclass() != null && resolves(classes, c.getSuperclass(), member, seen)) return true;
        for (var i : c.getInterfaces()) if (resolves(classes, i, member, seen)) return true;
        return false;
    }
    static Set<String> unresolved(Map<String, ClassDef> classes, Set<String> appTypes) {
        var result = new TreeSet<String>();
        var checked = new HashSet<String>();
        for (var c : classes.values()) for (var m : c.getMethods()) {
            if (m.getImplementation() == null) continue;
            for (var insn : m.getImplementation().getInstructions()) {
                if (!(insn instanceof ReferenceInstruction r)) continue;
                var ref = r.getReference();
                String owner = ref instanceof MethodReference method ? method.getDefiningClass()
                    : ref instanceof FieldReference field ? field.getDefiningClass() : null;
                if (owner != null && (appTypes.contains(owner) || owner.matches("L[Il]+;"))) {
                    var value = ref.toString();
                    if (!checked.add(value)) continue;
                    if (!resolves(classes, owner, value.substring(value.indexOf("->") + 2), new HashSet<>())) result.add(value);
                } else if (ref instanceof TypeReference t && (appTypes.contains(t.getType()) || t.getType().matches("L[Il]+;")) && !classes.containsKey(t.getType())) {
                    result.add(t.getType());
                }
            }
        }
        return result;
    }
    public static void main(String[] args) throws Exception {
        var original = load(args[0]);
        var patched = load(args[1]);
        var appTypes = new HashSet<>(original.keySet());
        appTypes.addAll(patched.keySet());
        var before = unresolved(original, appTypes);
        var after = unresolved(patched, appTypes);
        after.removeAll(before);
        after.forEach(System.out::println);
        System.out.println("New unresolved app references: " + after.size());
        if (!after.isEmpty()) System.exit(1);
    }
}
