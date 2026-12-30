// Validate both directions of the TikTok / BlueIT bridge in the final, assembled APK.
// Run with java -cp morphe-desktop.jar scripts/tiktok/VerifyHooks.java patched.apk original.apk
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.Reference;
import java.io.BufferedInputStream;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.zip.ZipFile;

class VerifyHooks {
    private static final String EXT = "Lapp/morphe/extension/";
    private static final String TIKTOK = EXT + "tiktok/";
    private static final Map<String, Integer> definitions = new HashMap<>();
    private static final Map<String, Integer> calls = new TreeMap<>();

    private static final Map<String, ClassDef> classes = new HashMap<>();
    private static final Set<String> duplicateOwners = new HashSet<>();
    private static final Set<String> checked = new TreeSet<>();
    private static final Set<String> unresolved = new TreeSet<>();
    private static final Set<String> errors = new TreeSet<>();

    private static int additions, compared;
    private static boolean host(String type) {
        return type.startsWith("Lcom/ss/android/") || type.startsWith("Lcom/bytedance/");
    }

    private static String descriptor(MethodReference method) {
        return method.getName() + "(" + String.join("", method.getParameterTypes()) + ")" + method.getReturnType();
    }

    // Only direct references into the host. A stub's field name alone is insufficient:
    // DEX field resolution also includes the declared type, and Java methods include the return type.
    private static Integer declared(ClassDef owner, Reference target) {
        if (target instanceof FieldReference ref) {
            for (Field field : owner.getFields()) {
                if (field.getName().equals(ref.getName()) && field.getType().equals(ref.getType()))
                    return field.getAccessFlags();
            }
        } else if (target instanceof MethodReference ref) {
            String signature = descriptor(ref);
            for (Method method : owner.getMethods()) {
                if (method.getName().equals(ref.getName()) && signature.equals(descriptor(method)))
                    return method.getAccessFlags();
            }
        }
        return null;
    }

    private static boolean samePackage(String a, String b) {
        int slash = a.lastIndexOf('/');
        return slash == b.lastIndexOf('/') && a.regionMatches(0, b, 0, slash + 1);
    }

    private static boolean accessible(String caller, String declaring, int flags) {
        if (Modifier.isPublic(flags) || caller.equals(declaring)) return true;
        if (Modifier.isPrivate(flags)) return false;
        if (samePackage(caller, declaring)) return true;
        if (!Modifier.isProtected(flags)) return false;
        Set<String> seen = new HashSet<>();
        for (ClassDef c = classes.get(caller); c != null && seen.add(c.getType());
             c = classes.get(c.getSuperclass())) {
            if (declaring.equals(c.getSuperclass())) return true;
        }
        return false;
    }

    private static void verifyHost(Method caller, Instruction insn, Reference target, boolean added) {
        String owner;
        boolean field = target instanceof FieldReference;
        if (target instanceof FieldReference f) owner = f.getDefiningClass();
        else if (target instanceof MethodReference m) owner = m.getDefiningClass();
        else return;
        if (!added && !host(owner)) return;
        String opcode = insn.getOpcode().name();
        boolean isStatic = field ? opcode.startsWith("S") : opcode.startsWith("INVOKE_STATIC");
        boolean constructor = target instanceof MethodReference m && m.getName().equals("<init>");
        String site = (added ? "NEW " : "") + caller + " " + opcode + " " + target;
        ClassDef cls = classes.get(owner);
        if (cls == null || duplicateOwners.contains(owner)) {
            errors.add("Missing or duplicate host owner: " + site);
            return;
        }
        if (!accessible(caller.getDefiningClass(), owner, cls.getAccessFlags())) {
            errors.add("Inaccessible host owner: " + site);
            return;
        }
        if (!field && !isStatic && !constructor && !opcode.startsWith("INVOKE_SUPER") &&
                opcode.startsWith("INVOKE_INTERFACE") != Modifier.isInterface(cls.getAccessFlags())) {
            errors.add("Host invocation kind mismatch: " + site);
            return;
        }

        // Resolve classes before interface defaults. Interfaces cannot supply instance fields.
        // Never guess a framework member from a name or load classes from the desktop JVM.
        Set<String> visited = new HashSet<>();
        ArrayDeque<String> pending = new ArrayDeque<>();
        pending.add(owner);
        Set<String> unavailable = new TreeSet<>();
        Integer flags = null;
        String declaring = owner;
        while (!pending.isEmpty()) {
            String type = pending.removeFirst();
            if (!visited.add(type)) continue;
            if (type.equals("Ljava/lang/Object;")) {
                if (target instanceof MethodReference m && Set.of("getClass", "toString", "equals",
                        "hashCode", "clone", "finalize", "wait", "notify", "notifyAll").contains(m.getName()))
                    unavailable.add(type);
                continue;
            }
            ClassDef current = classes.get(type);
            if (current == null || duplicateOwners.contains(type)) {
                unavailable.add(type);
                continue;
            }
            Integer candidate = declared(current, target);
            if (candidate != null) {
                if (flags != null && !flags.equals(candidate)) {
                    (added ? errors : unresolved).add("Ambiguous interface declarations: " + site);
                    return;
                }
                flags = candidate;
                declaring = type;
                if (!Modifier.isInterface(current.getAccessFlags()) || type.equals(owner)) break;
                continue;
            }
            if (constructor) break; // Constructors are never inherited.
            if (current.getSuperclass() != null) pending.addFirst(current.getSuperclass());
            if (field ? isStatic : !isStatic) pending.addAll(current.getInterfaces());
        }
        if (flags == null) {
            if (unavailable.isEmpty()) errors.add("Missing host member: " + site);
            else (added ? errors : unresolved).add("Incomplete hierarchy " + unavailable + ": " + site);
            return;
        }
        if (!accessible(caller.getDefiningClass(), declaring, flags)) errors.add("Inaccessible host member: " + site);
        else if (added && !isStatic && opcode.startsWith("INVOKE_DIRECT") !=
                (constructor || Modifier.isPrivate(flags))) errors.add("Invalid direct dispatch: " + site);
        else if (isStatic != Modifier.isStatic(flags)) errors.add("Static/instance mismatch: " + site);
        else if (field && opcode.contains("PUT") && Modifier.isFinal(flags))
            errors.add("Write to final host field: " + site);
        else if (target instanceof MethodReference m && !validInvoke(insn, m, isStatic))
            errors.add("Host invocation width mismatch: " + site);
        else checked.add(target.toString());
    }

    private static boolean validInvoke(Instruction instruction, MethodReference ref, boolean isStatic) {
        int expected = isStatic ? 0 : 1;
        for (CharSequence type : ref.getParameterTypes()) {
            expected += "JD".indexOf(type.charAt(0)) >= 0 ? 2 : 1;
        }
        return instruction instanceof VariableRegisterInstruction registers &&
                registers.getRegisterCount() == expected;
    }

    private static void verify(Method caller, Instruction instruction, MethodReference ref) {
        String key = ref.toString();
        Integer flags = definitions.get(key);
        if (flags == null || !Modifier.isPublic(flags)) {
            throw new IllegalStateException(caller + " calls missing or inaccessible " + ref);
        }
        boolean isStatic = instruction.getOpcode() == Opcode.INVOKE_STATIC ||
                instruction.getOpcode() == Opcode.INVOKE_STATIC_RANGE;
        if (Modifier.isStatic(flags) != isStatic || !validInvoke(instruction, ref, isStatic)) {
            throw new IllegalStateException(caller + " uses wrong invocation for " + ref);
        }
        calls.merge(key, 1, Integer::sum);
    }

    // A reference can be repeated or present in a different caller already. Subtract a
    // multiset per exact caller, ignoring register renumbering and /range re-encoding.
    // Do not retain instructions or caller indexes beyond the current method/class.
    private record Call(String kind, MethodReference ref) {}

    private static Call invocation(Instruction insn) {
        if (!(insn instanceof ReferenceInstruction ri) ||
                !(ri.getReference() instanceof MethodReference ref)) return null;
        String owner = ref.getDefiningClass();
        if (owner.startsWith(EXT) || !(host(owner) || owner.startsWith("LX/") ||
                owner.startsWith("LY/") || classes.containsKey(owner))) return null;
        String kind = insn.getOpcode().name();
        if (!kind.startsWith("INVOKE_")) return null;
        return new Call(kind.endsWith("_RANGE") ? kind.substring(0, kind.length() - 6) : kind, ref);
    }

    private static void scan(ClassDef cls, ClassDef original) {
        boolean extension = cls.getType().startsWith(EXT);
        Map<String, Method> baseline = new HashMap<>();
        if (original != null && !extension) {
            for (Method method : original.getMethods()) baseline.put(descriptor(method), method);
        }
        for (Method method : cls.getMethods()) {
            MethodImplementation body = method.getImplementation();
            if (body == null) continue;
            Method before = baseline.get(descriptor(method));
            MethodImplementation oldBody = before == null ? null : before.getImplementation();
            Map<Call, Integer> remaining = new HashMap<>();
            if (oldBody != null) {
                compared++;
                for (Instruction insn : oldBody.getInstructions()) {
                    Call old = invocation(insn);
                    if (old != null) remaining.merge(old, 1, Integer::sum);
                }
            }
            for (Instruction insn : body.getInstructions()) {
                if (!(insn instanceof ReferenceInstruction ri)) continue;
                if (extension) {
                    verifyHost(method, insn, ri.getReference(), false);
                    continue;
                }
                if (!(ri.getReference() instanceof MethodReference ref)) continue;
                if (ref.getDefiningClass().startsWith(TIKTOK)) {
                    verify(method, insn, ref);
                    continue;
                }
                Call call = invocation(insn);
                if (call == null) continue;
                int count = remaining.getOrDefault(call, 0);
                if (count > 0) {
                    if (count == 1) remaining.remove(call);
                    else remaining.put(call, count - 1);
                    continue;
                }
                additions++;
                System.out.println("NEW_HOST_CALL " + method + " " + call.kind() + " " + ref);
                verifyHost(method, insn, ref, true);
            }
        }
    }

    private static void visit(String path, java.util.function.Consumer<ClassDef> visitor) throws Exception {
        try (ZipFile apk = new ZipFile(path)) {
            for (var entry : Collections.list(apk.entries())) {
                if (!entry.getName().matches("classes[0-9]*\\.dex")) continue;
                try (var input = new BufferedInputStream(apk.getInputStream(entry))) {
                    DexBackedDexFile dex = DexBackedDexFile.fromInputStream(null, input);
                    for (ClassDef cls : dex.getClasses()) visitor.accept(cls);
                }
            }
        }
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 2 && !(args.length == 3 && "--all-tools".equals(args[2]))) throw new IllegalArgumentException("Expected patched.apk original.apk [--all-tools]");
        // Only patched classes remain indexed. Original DEX files are streamed one at a time.
        visit(args[0], cls -> {
            if (classes.putIfAbsent(cls.getType(), cls) != null) duplicateOwners.add(cls.getType());
            if (!cls.getType().startsWith(TIKTOK)) return;
            for (Method method : cls.getMethods()) {
                if (definitions.put(method.toString(), method.getAccessFlags()) != null)
                    throw new IllegalStateException("Duplicate extension method " + method);
            }
        });
        Set<String> pending = new HashSet<>(classes.keySet());
        visit(args[1], original -> {
            String type = original.getType();
            if (pending.remove(type)) scan(classes.get(type), original);
        });
        if (compared == 0) throw new IllegalStateException("No matching original APK methods");
        for (String type : pending) scan(classes.get(type), null);
        System.out.printf("HOST_DIFF METHODS=%d ADDED_CALLS=%d%n", compared, additions);
        unresolved.forEach(w -> System.err.println("HOST_LINKAGE_UNRESOLVED " + w));
        errors.forEach(e -> System.err.println("HOST_LINKAGE_ERROR " + e));
        System.out.printf("HOST_MEMBERS=%d UNRESOLVED=%d ERRORS=%d%n", checked.size(), unresolved.size(), errors.size());
        if (!errors.isEmpty()) throw new IllegalStateException("Host linkage failed at " + errors.size() + " sites");
        if (checked.isEmpty()) throw new IllegalStateException("No direct BlueIT references to host members");
        if (calls.isEmpty()) throw new IllegalStateException("No BlueIT calls in the application");
        if (args.length == 3 && "--all-tools".equals(args[2])) {
            for (String hook : java.util.List.of("BlueTools;->boot(", "BlueTools;->panelCreated(",
                    "BlueTools;->panel(", "BlueTools;->progress(", "BlueTools;->batch(",
                    "social/SocialTools;->shareResult(", "social/SocialTools;->bindContact(",
                    "social/SocialTools;->bindIndexed(", "social/SocialTools;->bindDetailed(")) {
                if (calls.keySet().stream().noneMatch(s -> s.startsWith(TIKTOK + "plus/" + hook)))
                    throw new IllegalStateException("Missing native tool call: " + hook);
            }
            System.out.println("BLUEIT_TOOL_BINDINGS=9/9");
        }
        calls.forEach((name, count) -> System.out.println(count + "\t" + name));
        System.out.printf("HOOKS=PASS TARGETS=%d CALLS=%d%n", calls.size(),
                calls.values().stream().mapToInt(Integer::intValue).sum());
    }
}
