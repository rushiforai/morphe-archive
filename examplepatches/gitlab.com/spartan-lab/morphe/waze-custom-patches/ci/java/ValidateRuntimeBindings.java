import app.morphe.patcher.patch.PatchException;
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod;
import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.builder.instruction.*;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
import com.android.tools.smali.dexlib2.immutable.*;
import com.android.tools.smali.dexlib2.immutable.reference.*;
import com.android.tools.smali.dexlib2.immutable.instruction.*;
import com.android.tools.smali.dexlib2.rewriter.*;
import local.wazemaps.WazeBindingsKt;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/** Run the production matchers against every pinned DEX, then mutate names and behavior.
 * These in-memory synthetic inputs are never installed or published.
 */
public class ValidateRuntimeBindings {
    static final String NATIVE = "Lcom/waze/NativeManager;", CONFIG = "Lcom/waze/ConfigManager;",
        ACCOUNT = "Lcom/waze/mywaze/MyWazeNativeManager;";
    static void require(boolean value, String message) { if (!value) throw new AssertionError(message); }
    static Map<String, ClassDef> read(byte[] bytes) throws Exception {
        Map<String, ClassDef> classes = new LinkedHashMap<>();
        try (var zip = new ZipInputStream(new ByteArrayInputStream(bytes))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if (entry.getName().equals("base.apk")) classes.putAll(read(zip.readAllBytes()));
                else if (entry.getName().matches("classes[0-9]*\\.dex"))
                    for (var type : DexBackedDexFile.fromInputStream(Opcodes.getDefault(),
                            new BufferedInputStream(new ByteArrayInputStream(zip.readAllBytes()))).getClasses())
                        require(classes.put(type.getType(), type) == null, "Duplicate DEX class");
            }
        }
        return classes;
    }
    static List<ClassDef> hierarchy(Map<String, ClassDef> classes, String type) {
        List<ClassDef> result = new ArrayList<>();
        while (classes.containsKey(type)) { var owner = classes.get(type); result.add(owner); type = owner.getSuperclass(); }
        return result;
    }
    static List<Instruction> code(Method method) {
        List<Instruction> result = new ArrayList<>();
        if (method.getImplementation() != null) method.getImplementation().getInstructions().forEach(result::add);
        return result;
    }
    static List<Method> matches(Map<String, ClassDef> classes) {
        var startup = WazeBindingsKt.nativeStartupMatch(classes.get(NATIVE));
        var result = new ArrayList<Method>(List.of(startup.getFirst(),
            WazeBindingsKt.runtimePostTarget(classes.get(NATIVE), classes),
            WazeBindingsKt.runtimeSingleton(classes.get(NATIVE)),
            WazeBindingsKt.runtimeSingleton(classes.get(CONFIG)),
            WazeBindingsKt.runtimeSingleton(classes.get(ACCOUNT)),
            WazeBindingsKt.runtimeGuestAccessor(ACCOUNT, hierarchy(classes, ACCOUNT)),
            WazeBindingsKt.configSyncCallback(hierarchy(classes, CONFIG))));
        var field = (FieldReference) ((ReferenceInstruction) code(startup.getFirst()).get(startup.getSecond())).getReference();
        require(field.getType().equals("Z") && field.getDefiningClass().equals(NATIVE), "Wrong readiness field");
        return result;
    }
    static ClassDef methods(ClassDef owner, Collection<? extends Method> methods) {
        return new ImmutableClassDef(owner.getType(), owner.getAccessFlags(), owner.getSuperclass(), owner.getInterfaces(),
            owner.getSourceFile(), owner.getAnnotations(), owner.getFields(), methods);
    }
    static Map<String, ClassDef> replace(Map<String, ClassDef> classes, Method original, Method replacement, boolean append) {
        var result = new HashMap<>(classes); var owner = classes.get(original.getDefiningClass());
        List<Method> methods = new ArrayList<>(); owner.getMethods().forEach(methods::add);
        if (!append) methods.remove(original);
        if (replacement != null) methods.add(replacement);
        result.put(owner.getType(), methods(owner, methods)); return result;
    }
    static Method duplicate(Method method) {
        return new ImmutableMethod(method.getDefiningClass(), "ambiguous_" + method.getName(), method.getParameters(), method.getReturnType(),
            method.getAccessFlags(), method.getAnnotations(), method.getHiddenApiRestrictions(), method.getImplementation());
    }
    static void rejected(Runnable action, String label) {
        try { action.run(); }
        catch (Exception expected) { if (expected instanceof PatchException) return; throw new AssertionError("Unexpected error: " + label, expected); }
        throw new AssertionError("Accepted " + label);
    }
    static void negativeCases(Map<String, ClassDef> classes, List<Method> selected) {
        var start = selected.get(0); var post = selected.get(1); var singleton = selected.get(2); var guest = selected.get(5); var sync = selected.get(6);
        var ambiguousStart = replace(classes, start, duplicate(start), true);
        rejected(() -> WazeBindingsKt.nativeStartupMatch(ambiguousStart.get(NATIVE)), "ambiguous startup");
        var ambiguousPost = replace(classes, post, duplicate(post), true);
        rejected(() -> WazeBindingsKt.runtimePostTarget(ambiguousPost.get(NATIVE), ambiguousPost), "ambiguous native queue");
        var ambiguousSingleton = replace(classes, singleton, duplicate(singleton), true);
        rejected(() -> WazeBindingsKt.runtimeSingleton(ambiguousSingleton.get(NATIVE)), "ambiguous singleton");
        var ambiguousGuest = replace(classes, guest, duplicate(guest), true);
        rejected(() -> WazeBindingsKt.runtimeGuestAccessor(ACCOUNT, hierarchy(ambiguousGuest, ACCOUNT)), "ambiguous guest getter");
        var absentSync = replace(classes, sync, null, false);
        rejected(() -> WazeBindingsKt.configSyncCallback(hierarchy(absentSync, CONFIG)), "missing server callback (must not use to-server)");
        var changed = new MutableMethod(start);
        int ready = WazeBindingsKt.nativeStartupMatch(classes.get(NATIVE)).getSecond();
        int register = ((OneRegisterInstruction) code(start).get(ready)).getRegisterA();
        changed.getImplementation().addInstruction(ready, new BuilderInstruction21s(Opcode.CONST_16, register, 0));
        var falseReady = replace(classes, start, changed, false);
        rejected(() -> WazeBindingsKt.nativeStartupMatch(falseReady.get(NATIVE)), "false readiness flag");
        changed = new MutableMethod(start);
        changed.getImplementation().addInstruction(ready, new BuilderInstruction10x(Opcode.NOP));
        changed.getImplementation().addInstruction(ready, new BuilderInstruction22x(Opcode.MOVE_FROM16, register, register));
        var padded = replace(classes, start, changed, false);
        WazeBindingsKt.nativeStartupMatch(padded.get(NATIVE));
        if (AccessFlags.STATIC.isSet(post.getAccessFlags())) {
            var badQueue = new MutableMethod(post);
            var instructions = code(post);
            int invoke = -1;
            for (int i = 0; i < instructions.size(); i++) if (instructions.get(i).getOpcode() == Opcode.INVOKE_VIRTUAL) invoke = i;
            var call = (FiveRegisterInstruction) instructions.get(invoke);
            badQueue.getImplementation().replaceInstruction(invoke, new BuilderInstruction35c(Opcode.INVOKE_VIRTUAL, 2,
                call.getRegisterC(), call.getRegisterC(), 0, 0, 0, ((ReferenceInstruction) call).getReference()));
            require(!WazeBindingsKt.isNativeQueueWrapper(badQueue), "Accepted wrong runnable register");
            var paddedQueue = new MutableMethod(post);
            paddedQueue.getImplementation().addInstruction(0, new BuilderInstruction10x(Opcode.NOP));
            require(WazeBindingsKt.isNativeQueueWrapper(paddedQueue), "Rejected harmless queue padding");
            paddedQueue.getImplementation().addInstruction(6, new BuilderInstruction10x(Opcode.NOP));
            require(WazeBindingsKt.isNativeQueueWrapper(paddedQueue), "Rejected padding at the null-handler branch target");
        } else {
            var badQueue = new MutableMethod(post);
            var instructions = code(post);
            int invoke = instructions.size() - 3;
            var call = (FiveRegisterInstruction) instructions.get(invoke);
            badQueue.getImplementation().replaceInstruction(invoke, new BuilderInstruction35c(Opcode.INVOKE_VIRTUAL,
                call.getRegisterCount(), call.getRegisterC(), call.getRegisterC(), call.getRegisterE(), call.getRegisterF(), call.getRegisterG(),
                ((ReferenceInstruction) call).getReference()));
            var wrongArgument = replace(classes, post, badQueue, false);
            rejected(() -> WazeBindingsKt.runtimePostTarget(wrongArgument.get(NATIVE), wrongArgument), "wrong native dispatcher argument");
        }
    }
    static void controlFlow() {
        for (int other : List.of(0, 1)) {
            var method = new ImmutableMethod("Lfixture/Flow;", "branch", List.of(new ImmutableMethodParameter("I", Set.of(), null)),
                "Z", 9, Set.of(), Set.of(), new ImmutableMethodImplementation(2, List.of(
                    new ImmutableInstruction21t(Opcode.IF_EQZ, 1, 4), new ImmutableInstruction11n(Opcode.CONST_4, 0, 1),
                    new ImmutableInstruction10t(Opcode.GOTO, 2), new ImmutableInstruction11n(Opcode.CONST_4, 0, other),
                    new ImmutableInstruction11x(Opcode.RETURN, 0)), List.of(), List.of()));
            require(Objects.equals(WazeBindingsKt.constantAt(method, 4, 0), other == 1 ? Long.valueOf(1) : null),
                "Constant propagation guessed a branch");
        }
        var throwing = new ImmutableMethod("Lfixture/Flow;", "exception", List.of(), "Z", 9, Set.of(), Set.of(),
            new ImmutableMethodImplementation(2, List.of(new ImmutableInstruction11n(Opcode.CONST_4, 0, 1),
                new ImmutableInstruction35c(Opcode.INVOKE_STATIC, 0, 0, 0, 0, 0, 0, new ImmutableMethodReference("Lfixture/Flow;", "mayThrow", List.of(), "V")),
                new ImmutableInstruction10t(Opcode.GOTO, 3), new ImmutableInstruction11x(Opcode.MOVE_EXCEPTION, 1),
                new ImmutableInstruction11n(Opcode.CONST_4, 0, 0), new ImmutableInstruction11x(Opcode.RETURN, 0)),
                List.of(new ImmutableTryBlock(1, 3, List.of(new ImmutableExceptionHandler(null, 5)))), List.of()));
        require(WazeBindingsKt.constantAt(throwing, 5, 0) == null, "Constant propagation ignored exception path");
    }
    static void renamed(Map<String, ClassDef> classes, List<Method> selected) {
        Map<MethodReference, String> names = new HashMap<>();
        Set<String> owners = new HashSet<>(List.of(NATIVE, CONFIG, ACCOUNT));
        hierarchy(classes, ACCOUNT).forEach(c -> owners.add(c.getType()));
        hierarchy(classes, CONFIG).forEach(c -> owners.add(c.getType()));
        for (var name : owners) for (var method : classes.get(name).getMethods()) {
            if (method.getName().startsWith("<") || method.getName().contains("JNI") || AccessFlags.NATIVE.isSet(method.getAccessFlags())) continue;
            if (method.getParameterTypes().isEmpty() || method.getParameterTypes().equals(List.of("Ljava/lang/Runnable;")))
                names.put(method, "renamed_" + names.size());
        }
        Map<String, String> types = new HashMap<>();
        for (var owner : hierarchy(classes, CONFIG)) if (!owner.getType().equals(CONFIG)) types.put(owner.getType(), "Lfixture/ConfigBase" + types.size() + ";");
        for (var owner : hierarchy(classes, ACCOUNT)) if (!owner.getType().equals(ACCOUNT)) types.put(owner.getType(), "Lfixture/AccountBase" + types.size() + ";");
        var rewriter = new DexRewriter(new RewriterModule() {
            public Rewriter<String> getTypeRewriter(Rewriters rewriters) {
                return new TypeRewriter() { protected String rewriteUnwrappedType(String type) { return types.getOrDefault(type, type); } };
            }
            public Rewriter<MethodReference> getMethodReferenceRewriter(Rewriters rewriters) {
                var delegate = new MethodReferenceRewriter(rewriters);
                return method -> { var ref = delegate.rewrite(method); return new ImmutableMethodReference(ref.getDefiningClass(),
                    names.getOrDefault(method, ref.getName()), ref.getParameterTypes(), ref.getReturnType()); };
            }
            public Rewriter<Method> getMethodRewriter(Rewriters rewriters) {
                return new MethodRewriter(rewriters) { public Method rewrite(Method method) {
                    return new RewrittenMethod(method) { public String getName() { return names.getOrDefault(method, method.getName()); } };
                }};
            }
            public Rewriter<FieldReference> getFieldReferenceRewriter(Rewriters rewriters) {
                var delegate = new FieldReferenceRewriter(rewriters);
                return field -> { var ref = delegate.rewrite(field); return new ImmutableFieldReference(ref.getDefiningClass(),
                    owners.contains(field.getDefiningClass()) ? "renamed_" + field.getName() : ref.getName(), ref.getType()); };
            }
            public Rewriter<Field> getFieldRewriter(Rewriters rewriters) {
                return new FieldRewriter(rewriters) { public Field rewrite(Field field) {
                    return new RewrittenField(field) { public String getName() {
                        return owners.contains(field.getDefiningClass()) ? "renamed_" + field.getName() : field.getName();
                    }};
                }};
            }
        });
        Map<String, ClassDef> mutated = new HashMap<>();
        for (var owner : classes.values()) { var value = rewriter.getClassDefRewriter().rewrite(owner); mutated.put(value.getType(), value); }
        var found = matches(mutated);
        for (int i = 0; i < selected.size(); i++) require(found.get(i).equals(rewriter.getMethodReferenceRewriter().rewrite(selected.get(i))),
            "Rename changed the selected method: " + selected.get(i) + " -> " + found.get(i));
        negativeCases(mutated, found);
        require(names.size() > 30 && types.size() >= 2, "Rename fixture did not exercise sufficient APIs and base classes");
        System.out.println("PASS renamed runtime: " + names.size() + " methods, " + types.size() + " base classes, manager fields; ambiguity/false-ready/wrong-argument guards");
    }
    public static void main(String[] args) throws Exception {
        controlFlow();
        var classes = read(Files.readAllBytes(Path.of(args[0])));
        var selected = matches(classes);
        negativeCases(classes, selected);
        renamed(classes, selected);
        System.out.println("PASS runtime matrix " + args[0] + ": " + selected);
    }
}
