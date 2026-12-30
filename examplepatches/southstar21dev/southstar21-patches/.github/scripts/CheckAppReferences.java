// Checks a patched app for what would only show as a crash on the phone: every class, method and field
// our extension uses outside itself has to exist in that app, or in Android, with exactly that name
// and type, as what it's used as. Apps rename and strip their libraries, Kotlin's own included, so what the
// extension compiled against proves nothing. Also checked: the abstract methods our classes have to
// implement, classes and methods that became final, and the calls from the app into the extension.
//
// Not seen: names in strings, for reflection.
//
//   java -cp <morphe-cli.jar> CheckAppReferences.java <patched.apk> [<android.jar>]
//
// The CLI's jar has the dex reader. Without an android.jar, the newest platform of the SDK at
// ANDROID_HOME (or ~/Library/Android/sdk) is used. Needs JDK 24 or newer. Exits with 1 when
// something is missing.

import com.android.tools.smali.dexlib2.DexFileFactory;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.iface.Annotation;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.TryBlock;
import com.android.tools.smali.dexlib2.iface.instruction.DualReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.MethodProtoReference;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.Reference;
import com.android.tools.smali.dexlib2.iface.reference.TypeReference;

import java.io.File;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class CheckAppReferences {
    static final String OURS = "Lapp/southstar21/extension/";
    static final int PUBLIC = 1, PRIVATE = 2, PROTECTED = 4, STATIC = 8, FINAL = 16, INTERFACE = 0x200, ABSTRACT = 0x400;

    /** A class of the app or of Android. Members by "name(parameters)result" and "name:type". */
    static final class Type {
        final String name;
        final int flags;
        final String parent;
        final List<String> interfaces;
        final Map<String, Integer> methods = new HashMap<>(), fields = new HashMap<>();

        Type(String name, int flags, String parent, List<String> interfaces) {
            this.name = name;
            this.flags = flags;
            this.parent = parent;
            this.interfaces = interfaces;
        }
    }

    record Found(Type owner, int flags) {
    }

    static final Map<String, Type> types = new HashMap<>();
    static final Map<String, Set<String>> problems = new TreeMap<>();
    static final Set<String> seen = new HashSet<>();

    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.err.println("Usage: java -cp <morphe-cli.jar> CheckAppReferences.java <patched.apk> [<android.jar>]");
            System.exit(2);
        }
        File android = args.length > 1 ? new File(args[1]) : newestPlatform();
        List<ClassDef> ours = new ArrayList<>(), theirs = new ArrayList<>();
        var container = DexFileFactory.loadDexContainer(new File(args[0]), Opcodes.getDefault());
        for (String entry : container.getDexEntryNames()) {
            for (ClassDef c : container.getEntry(entry).getDexFile().getClasses()) {
                if (types.containsKey(c.getType())) continue;
                Type type = new Type(c.getType(), c.getAccessFlags(), c.getSuperclass(), c.getInterfaces());
                for (Method m : c.getMethods()) type.methods.put(key(m), m.getAccessFlags());
                c.getFields().forEach(f -> type.fields.put(f.getName() + ":" + f.getType(), f.getAccessFlags()));
                types.put(type.name, type);
                (type.name.startsWith(OURS) ? ours : theirs).add(c);
            }
        }
        if (ours.isEmpty()) {
            System.err.println("No class of ours in " + args[0]);
            System.exit(1);
        }
        // Android wins over a copy the app brought: the boot class path is asked first.
        int app = types.size();
        try (ZipFile jar = new ZipFile(android)) {
            for (ZipEntry e : (Iterable<ZipEntry>) jar.stream().map(x -> (ZipEntry) x)::iterator) {
                if (e.getName().endsWith(".class")) add(ClassFile.of().parse(jar.getInputStream(e).readAllBytes()));
            }
        }

        for (ClassDef c : ours) check(c);
        for (ClassDef c : theirs) checkCallsIn(c);

        System.out.printf("%d classes of ours, %d in the app, %d outside references checked against it and %s%n",
                ours.size(), app, seen.size(), android.getParentFile().getName());
        problems.forEach((what, where) -> {
            System.out.println("MISSING " + what);
            where.stream().limit(5).forEach(w -> System.out.println("    in " + w));
            if (where.size() > 5) System.out.println("    and " + (where.size() - 5) + " more");
        });
        System.out.println(problems.isEmpty() ? "All there." : problems.size() + " problem(s).");
        System.exit(problems.isEmpty() ? 0 : 1);
    }

    static File newestPlatform() {
        String home = System.getenv("ANDROID_HOME");
        File platforms = new File(home != null ? home : System.getProperty("user.home") + "/Library/Android/sdk", "platforms");
        File[] all = platforms.listFiles(f -> new File(f, "android.jar").exists());
        if (all == null || all.length == 0) throw new IllegalStateException("No android.jar in " + platforms + ", name one");
        return new File(Arrays.stream(all).max(Comparator.comparingDouble(
                f -> Double.parseDouble(f.getName().replaceAll("[^0-9.]", "")))).get(), "android.jar");
    }

    static void add(ClassModel c) {
        Type type = new Type("L" + c.thisClass().asInternalName() + ";", c.flags().flagsMask(),
                c.superclass().map(s -> "L" + s.asInternalName() + ";").orElse(null),
                c.interfaces().stream().map(i -> "L" + i.asInternalName() + ";").toList());
        c.methods().forEach(m -> type.methods.put(m.methodName().stringValue() + m.methodType().stringValue(), m.flags().flagsMask()));
        c.fields().forEach(f -> type.fields.put(f.fieldName().stringValue() + ":" + f.fieldType().stringValue(), f.flags().flagsMask()));
        types.put(type.name, type);
    }

    static String key(MethodReference m) {
        return m.getName() + "(" + String.join("", m.getParameterTypes()) + ")" + m.getReturnType();
    }

    static void problem(String what, String where) {
        problems.computeIfAbsent(what, k -> new TreeSet<>()).add(where);
    }

    // region Our classes

    static void check(ClassDef c) {
        String self = c.getType();
        Type parent = c.getSuperclass() == null ? null : type(c.getSuperclass(), self, self);
        if (parent != null && (parent.flags & FINAL) != 0) problem(parent.name + " is final, and extended", self);
        if (parent != null && (parent.flags & INTERFACE) != 0) problem(parent.name + " is an interface, and extended", self);
        for (String i : c.getInterfaces()) {
            Type type = type(i, self, self);
            if (type != null && (type.flags & INTERFACE) == 0) problem(i + " is not an interface, and implemented", self);
        }
        annotations(c.getAnnotations(), self);
        c.getFields().forEach(f -> {
            type(f.getType(), self, self + "->" + f.getName());
            annotations(f.getAnnotations(), self);
        });
        for (Method m : c.getMethods()) {
            String where = self + "->" + m.getName();
            type(m.getReturnType(), self, where);
            for (CharSequence p : m.getParameterTypes()) type(p.toString(), self, where);
            annotations(m.getAnnotations(), where);
            if ((m.getAccessFlags() & (PRIVATE | STATIC)) == 0 && !m.getName().startsWith("<")) overridesFinal(c, m, where);
            if (m.getImplementation() == null) continue;
            for (Instruction i : m.getImplementation().getInstructions()) instruction(i, self, where, false);
            for (TryBlock<?> t : m.getImplementation().getTryBlocks()) {
                t.getExceptionHandlers().forEach(h -> {
                    if (h.getExceptionType() != null) type(h.getExceptionType(), self, where);
                });
            }
        }
        if ((c.getAccessFlags() & (ABSTRACT | INTERFACE)) == 0) implementsAll(types.get(self));
    }

    static void annotations(Set<? extends Annotation> annotations, String where) {
        // Android skips an annotation it doesn't know. Only the system's own mean something at run time.
        for (Annotation a : annotations) {
            if (a.getType().startsWith("Ldalvik/annotation/")) continue;
            if (a.getVisibility() == 1 && !types.containsKey(a.getType())) System.out.println("note: annotation " + a.getType() + " isn't there, on " + where);
        }
    }

    /** Each abstract method above a class that can be made needs one that isn't. */
    static void implementsAll(Type type) {
        Set<String> above = new HashSet<>();
        above(type.name, above);
        Map<String, String> needed = new TreeMap<>();
        for (String name : above) {
            Type t = types.get(name);
            if (t == null) continue;
            t.methods.forEach((key, flags) -> {
                if ((flags & ABSTRACT) != 0) needed.putIfAbsent(key, name);
            });
        }
        needed.forEach((key, from) -> {
            seen.add("implement " + from + "->" + key);
            for (Type t = type; t != null; t = t.parent == null ? null : types.get(t.parent)) {
                Integer flags = t.methods.get(key);
                if (flags != null && (flags & (ABSTRACT | STATIC)) == 0) {
                    if ((flags & PUBLIC) == 0 && (types.get(from).flags & INTERFACE) != 0) problem(from + "->" + key + " is implemented, but not public", type.name);
                    return;
                }
                // Abstract again further down: what's above it doesn't count.
                if (flags != null) break;
            }
            for (String name : above) {
                Type t = types.get(name);
                if (t == null || (t.flags & INTERFACE) == 0) continue;
                Integer flags = t.methods.get(key);
                if (flags != null && (flags & (ABSTRACT | STATIC | PRIVATE)) == 0) return;
            }
            problem(from + "->" + key + " is abstract, and not implemented", type.name);
        });
    }

    static void above(String name, Set<String> all) {
        Type t = types.get(name);
        if (t == null || !all.add(name)) return;
        if (t.parent != null) above(t.parent, all);
        t.interfaces.forEach(i -> above(i, all));
    }

    static void overridesFinal(ClassDef c, Method m, String where) {
        for (Type t = types.get(c.getSuperclass()); t != null; t = t.parent == null ? null : types.get(t.parent)) {
            Integer flags = t.methods.get(key(m));
            if (flags == null || (flags & PRIVATE) != 0) continue;
            if ((flags & (PUBLIC | PROTECTED)) == 0 && !samePackage(t.name, c.getType())) continue;
            if ((flags & (FINAL | STATIC)) != 0) problem(t.name + "->" + key(m) + " is final or static, and overridden", where);
        }
    }

    // endregion
    // region Code

    /** What the app's own code uses of ours: the hooks. */
    static void checkCallsIn(ClassDef c) {
        for (Method m : c.getMethods()) {
            if (m.getImplementation() == null) continue;
            for (Instruction i : m.getImplementation().getInstructions()) instruction(i, c.getType(), c.getType() + "->" + m.getName(), true);
        }
    }

    static void instruction(Instruction i, String self, String where, boolean onlyOurs) {
        if (!(i instanceof ReferenceInstruction)) return;
        reference(((ReferenceInstruction) i).getReference(), i.getOpcode(), self, where, onlyOurs);
        if (i instanceof DualReferenceInstruction) reference(((DualReferenceInstruction) i).getReference2(), i.getOpcode(), self, where, onlyOurs);
    }

    static void reference(Reference r, Opcode op, String self, String where, boolean onlyOurs) {
        if (r instanceof MethodReference m) {
            if (!onlyOurs || m.getDefiningClass().startsWith(OURS)) method(m, op, self, where);
        } else if (r instanceof FieldReference f) {
            if (!onlyOurs || f.getDefiningClass().startsWith(OURS)) field(f, op, self, where);
        } else if (r instanceof TypeReference t) {
            if (!onlyOurs || t.getType().contains(OURS)) made(type(t.getType(), self, where), op, where);
        } else if (r instanceof MethodProtoReference p && !onlyOurs) {
            type(p.getReturnType(), self, where);
            p.getParameterTypes().forEach(t -> type(t.toString(), self, where));
        }
    }

    static void made(Type type, Opcode op, String where) {
        if (type != null && op == Opcode.NEW_INSTANCE && (type.flags & (ABSTRACT | INTERFACE)) != 0) problem(type.name + " is abstract, and made", where);
    }

    /** The class {@code name} is or is an array of. Null for a plain one like int, or a missing one. */
    static Type type(String name, String self, String where) {
        String base = name.replaceFirst("^\\[+", "");
        if (!base.startsWith("L")) return null;
        note(base);
        Type type = types.get(base);
        if (type == null) problem("class " + base, where);
        else if ((type.flags & PUBLIC) == 0 && !samePackage(base, self)) problem(base + " is not public", where);
        return type;
    }

    static void method(MethodReference m, Opcode op, String self, String where) {
        String name = m.getDefiningClass() + "->" + key(m);
        type(m.getReturnType(), self, where);
        m.getParameterTypes().forEach(p -> type(p.toString(), self, where));
        if (m.getDefiningClass().startsWith("[")) {
            // An array has Object's methods, and its own clone.
            type(m.getDefiningClass(), self, where);
            if (!m.getName().equals("clone") && find("Ljava/lang/Object;", key(m), true) == null) problem(name, where);
            return;
        }
        Type owner = type(m.getDefiningClass(), self, where);
        note(name);
        if (owner == null) return;
        Found found = find(owner.name, key(m), true);
        if (found == null) {
            List<String> same = owner.methods.keySet().stream().filter(k -> k.startsWith(m.getName() + "(")).sorted().toList();
            problem(name + (same.isEmpty() ? "" : ", it has " + same), where);
            return;
        }
        access(found, name, self, where);
        String kind = op.name;
        boolean isStatic = (found.flags & STATIC) != 0, isInterface = (owner.flags & INTERFACE) != 0;
        if (kind.startsWith("invoke-static") != isStatic && kind.startsWith("invoke-")) problem(name + (isStatic ? " is static" : " is not static") + ", with " + kind, where);
        if (kind.startsWith("invoke-interface") && !isInterface) problem(name + " is not an interface's, with " + kind, where);
        if (kind.startsWith("invoke-virtual") && isInterface) problem(name + " is an interface's, with " + kind, where);
        if (kind.startsWith("invoke-super") && (found.flags & ABSTRACT) != 0) problem(name + " is abstract, with " + kind, where);
    }

    static void field(FieldReference f, Opcode op, String self, String where) {
        String name = f.getDefiningClass() + "->" + f.getName() + ":" + f.getType();
        type(f.getType(), self, where);
        Type owner = type(f.getDefiningClass(), self, where);
        note(name);
        if (owner == null) return;
        Found found = find(owner.name, f.getName() + ":" + f.getType(), false);
        if (found == null) {
            List<String> same = owner.fields.keySet().stream().filter(k -> k.startsWith(f.getName() + ":") || k.endsWith(":" + f.getType())).sorted().limit(5).toList();
            problem(name + (same.isEmpty() ? "" : ", it has " + same), where);
            return;
        }
        access(found, name, self, where);
        boolean isStatic = (found.flags & STATIC) != 0;
        if (op.name.startsWith("s") != isStatic) problem(name + (isStatic ? " is static" : " is not static") + ", with " + op.name, where);
        boolean writes = op.name.startsWith("sput") || op.name.startsWith("iput");
        if (writes && (found.flags & FINAL) != 0 && !found.owner.name.equals(self)) problem(name + " is final, and written", where);
    }

    static void access(Found found, String name, String self, String where) {
        if ((found.flags & PUBLIC) != 0 || found.owner.name.equals(self)) return;
        if ((found.flags & PRIVATE) == 0 && samePackage(found.owner.name, self)) return;
        if ((found.flags & PROTECTED) != 0) {
            Set<String> above = new HashSet<>();
            above(self, above);
            if (above.contains(found.owner.name)) return;
        }
        problem(name + " can't be reached: it's not public", where);
    }

    /** A member as Android looks it up: in the class, then in what's above it. */
    static Found find(String name, String key, boolean method) {
        Set<String> interfaces = new HashSet<>();
        for (Type t = types.get(name); t != null; t = t.parent == null ? null : types.get(t.parent)) {
            Integer flags = (method ? t.methods : t.fields).get(key);
            if (flags != null) return new Found(t, flags);
            // Constructors aren't inherited.
            if (key.startsWith("<init>")) return null;
            // MethodHandle and VarHandle take any parameters.
            if (method && (t.name.equals("Ljava/lang/invoke/MethodHandle;") || t.name.equals("Ljava/lang/invoke/VarHandle;"))) return new Found(t, PUBLIC);
            t.interfaces.forEach(i -> above(i, interfaces));
        }
        for (String i : interfaces) {
            Integer flags = (method ? types.get(i).methods : types.get(i).fields).get(key);
            if (flags != null) return new Found(types.get(i), flags);
        }
        // An interface has Object's methods too.
        Type t = types.get(name);
        if (method && t != null && (t.flags & INTERFACE) != 0 && !name.equals("Ljava/lang/Object;")) return find("Ljava/lang/Object;", key, true);
        return null;
    }

    static void note(String name) {
        if (!name.startsWith(OURS)) seen.add(name);
    }

    static boolean samePackage(String a, String b) {
        return a.substring(0, a.lastIndexOf('/') + 1).equals(b.substring(0, b.lastIndexOf('/') + 1));
    }

    // endregion
}
