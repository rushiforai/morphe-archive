package santodan.patches;

import app.morphe.patcher.patch.*;
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass;
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Field;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference;
import java.io.*;
import java.net.URI;
import java.util.*;
import java.util.logging.Logger;
import java.util.zip.*;
import kotlin.Unit;

/** Automatically selects Reddit's own browse-logged-out path on the initial welcome screen. */
public final class RedditGuestModePatch {
    public static final String NAME = "Reddit - Start as guest";
    /** Same feature without a version pin: session names are resolved from the APK being patched. */
    public static final String EXPERIMENTAL_NAME = NAME + " (Experimental, any version)";
    static final String PACKAGE = "com.reddit.frontpage";
    static final String VERSION = "2026.52.0";
    static final String PREVIOUS_VERSION = "2026.37.0";
    static final String VIEW_MODEL = "Lcom/reddit/auth/login/screen/welcomev2/WelcomeV2ViewModel;";
    /** Last constructor-assigned WelcomeV2ViewModel field: name and type for each supported version. */
    static final String CALLBACK_FIELD = "j0", CALLBACK_TYPE = "Lwi3;";
    static final String PREVIOUS_CALLBACK_FIELD = "c0", PREVIOUS_CALLBACK_TYPE = "Lb3o0;";
    static final String EXTENSION = "Lsoftware/santodan/extension/redditguest/RedditGuestMode;";
    static final String CREDENTIAL_PICKER = "Lcom/reddit/auth/login/screen/welcomev2/WelcomeV2ViewModel$viewState$2$1$1;";
    private static final Logger LOG = Logger.getLogger("app.morphe.patches.santodan");

    private RedditGuestModePatch() {}

    public static BytecodePatch getRedditGuestModePatch() { return create(false); }
    public static BytecodePatch getRedditGuestModeExperimentalPatch() { return create(true); }

    @SuppressWarnings({"unchecked", "deprecation"})
    private static BytecodePatch create(boolean experimental) {
        return PatchKt.bytecodePatch(experimental ? EXPERIMENTAL_NAME : NAME,
            "Skips the forced startup login screen using Reddit's native browse-logged-out action. Login remains available from the account menu. " + (experimental ? "Works out Reddit's session names from the APK, so it is not tied to a version. Stops without changing the app if they cannot be identified. Use it only when the regular patch does not list your version, never together with it. " : "") + "Already included upstream in Morphe Patches PR #3109: https://github.com/MorpheApp/morphe-patches/pull/3109",
            false, builder -> {
                builder.compatibleWith(new Compatibility(PACKAGE, "Reddit", null, ApkFileType.APK,
                    null, null, experimental ? List.of(new AppTarget(null, null, true, null, null))
                        : Arrays.asList(new AppTarget(VERSION, null, false, null, null),
                            new AppTarget(PREVIOUS_VERSION, null, false, null, null)), app.morphe.patcher.patch.FormFactor.MOBILE, false));
                builder.extendWith(RedditGuestModePatch::extensionStream);
                builder.execute(context -> {
                    String version = context.getPackageMetadata().getVersionName();
                    if (experimental) {
                        if (!PACKAGE.equals(context.getPackageMetadata().getPackageName())) throw unsupported("Expected " + PACKAGE);
                        Map<String, ClassDef> all = new HashMap<>();
                        context.classDefForEach(c -> { all.putIfAbsent(c.getType(), c); return Unit.INSTANCE; });
                        // Resolve everything before the first change.
                        Resolved resolved = resolve(all);
                        hookConstructor(context.mutableClassDefBy(VIEW_MODEL));
                        suppressCredentialPicker(context.mutableClassDefBy(resolved.picker));
                        WeightTrackerImportPatch.setNames(context.mutableClassDefBy(EXTENSION).getMethods(), resolved.names);
                        LOG.info("SantoDan: Reddit " + version + " startup welcome screen now selects native guest browsing.");
                        return Unit.INSTANCE;
                    }
                    if (!PACKAGE.equals(context.getPackageMetadata().getPackageName())
                        || !VERSION.equals(version) && !PREVIOUS_VERSION.equals(version))
                        throw unsupported("Expected " + PACKAGE + " " + VERSION + " or " + PREVIOUS_VERSION);
                    MutableMethod constructor = findConstructor(context.mutableClassDefBy(VIEW_MODEL), version);
                    hookGuestCallback(constructor, version);
                    suppressCredentialPicker(context.mutableClassDefBy(CREDENTIAL_PICKER));
                    LOG.info("SantoDan: Reddit startup welcome screen now selects native guest browsing.");
                    return Unit.INSTANCE;
                });
                return Unit.INSTANCE;
            });
    }

    static final class Resolved {
        /** Runtime names: graph holder, its field, lookup method, accessor class, its field, manager getter, enter method. */
        final String names;
        final String picker;
        Resolved(String names, String picker) { this.names = names; this.picker = picker; }
    }

    static final String EVENT = "Lcom/reddit/session/mode/event/InternalSessionEvent;";
    private static final String SESSION_CHANGE = "Lcom/reddit/session/ui/SessionChangeActivity;";
    private static final String CREDENTIALS = "Lcom/reddit/auth/login/impl/credentialsmanager/GetCredentialsUseCase$";

    /**
     * Resolves the session names from SessionChangeActivity, which fetches the session manager from the dependency
     * graph exactly as the runtime does. Only unique matches are accepted.
     */
    static Resolved resolve(Map<String, ClassDef> all) {
        if (all.get(VIEW_MODEL) == null) throw unsupported("Welcome screen not found");
        constructorAnchor(all.get(VIEW_MODEL).getMethods());
        ClassDef unit = all.get("Lkotlin/Unit;");
        boolean unitInstance = false;
        if (unit != null) for (Field field : unit.getStaticFields())
            unitInstance |= "a".equals(field.getName()) && "Lkotlin/Unit;".equals(field.getType());
        if (!unitInstance) throw unsupported("kotlin.Unit instance not found");
        requireEvent(all);

        Set<String> found = new LinkedHashSet<>();
        if (all.get(SESSION_CHANGE) != null) for (Method method : all.get(SESSION_CHANGE).getMethods()) {
            List<Instruction> code = RedditContentFilterPatch.instructions(method);
            for (int i = 0; i < code.size(); i++) {
                MethodReference getter = call(code.get(i));
                if (code.get(i).getOpcode() != Opcode.INVOKE_INTERFACE || getter == null || !getter.getParameterTypes().isEmpty()
                    || !getter.getReturnType().matches("Lcom/reddit/session/[^/]+;")) continue;
                int lookup = i - 1;
                while (lookup >= 0 && call(code.get(lookup)) == null) lookup--;
                if (lookup < 1 || i - lookup > 4) continue;
                MethodReference resolve = call(code.get(lookup));
                if (code.get(lookup).getOpcode() != Opcode.INVOKE_VIRTUAL || !"Ljava/lang/Object;".equals(resolve.getReturnType())
                    || !"Lkotlin/jvm/functions/Function1;Z".equals(String.join("", resolve.getParameterTypes()))) continue;
                FiveRegisterInstruction registers = (FiveRegisterInstruction) code.get(lookup);
                FieldReference holder = staticLoad(code, lookup, registers.getRegisterC(), resolve.getDefiningClass());
                FieldReference accessor = staticLoad(code, lookup, registers.getRegisterD(), null);
                String manager = enterMethod(all, getter.getReturnType());
                found.add(String.join(",", javaName(holder.getDefiningClass()), holder.getName(), resolve.getName(),
                    javaName(accessor.getDefiningClass()), accessor.getName(), getter.getName(), manager));
            }
        }
        if (found.size() != 1) throw unsupported("Expected one session manager lookup; found " + found.size());

        List<String> pickers = new ArrayList<>();
        String prefix = VIEW_MODEL.substring(0, VIEW_MODEL.length() - 1) + "$viewState$";
        for (ClassDef owner : all.values()) if (owner.getType().startsWith(prefix))
            for (Method method : owner.getMethods()) if ("invokeSuspend".equals(method.getName())) {
                Set<String> reads = new HashSet<>();
                for (Instruction instruction : RedditContentFilterPatch.instructions(method))
                    if (instruction.getOpcode() == Opcode.SGET_OBJECT) {
                        FieldReference field = (FieldReference) ((ReferenceInstruction) instruction).getReference();
                        reads.add(field.getDefiningClass() + field.getName());
                    }
                if (reads.contains(CREDENTIALS + "Source;SignIn") && reads.contains(CREDENTIALS + "NoLogin;PickerNotShown"))
                    pickers.add(owner.getType());
            }
        if (pickers.size() != 1) throw unsupported("Expected one startup credential picker; found " + pickers.size());
        return new Resolved(found.iterator().next(), pickers.get(0));
    }

    /** The runtime builds "enter_incognito" with default mask 482; Reddit must still build one event that way. */
    private static void requireEvent(Map<String, ClassDef> all) {
        String shape = null;
        if (all.get(EVENT) != null) for (Method method : all.get(EVENT).getMethods()) {
            String parameters = String.join("", method.getParameterTypes());
            if ("<init>".equals(method.getName()) && (parameters.equals("Ljava/lang/String;Ljava/lang/String;ZZLjava/lang/String;ZZI")
                || parameters.equals("Ljava/lang/String;Ljava/lang/String;ZZLjava/lang/String;ZI"))) {
                if (shape != null) throw unsupported("Ambiguous session event constructor");
                shape = parameters;
            }
        }
        if (shape == null) throw unsupported("Session event constructor changed");
        for (ClassDef owner : all.values()) for (Method method : owner.getMethods()) {
            if (method.getImplementation() == null) continue;
            boolean mask = false;
            for (Instruction instruction : method.getImplementation().getInstructions()) {
                if (instruction instanceof NarrowLiteralInstruction && ((NarrowLiteralInstruction) instruction).getNarrowLiteral() == 482) mask = true;
                MethodReference target = mask ? call(instruction) : null;
                if (target != null && EVENT.equals(target.getDefiningClass()) && "<init>".equals(target.getName())
                    && shape.equals(String.join("", target.getParameterTypes()))) return;
            }
        }
        throw unsupported("Session event defaults changed");
    }

    private static String enterMethod(Map<String, ClassDef> all, String managerType) {
        List<ClassDef> implementations = new ArrayList<>();
        ClassDef declared = all.get(managerType);
        if (declared == null) throw unsupported("Missing session manager " + managerType);
        if ((declared.getAccessFlags() & 0x400) == 0) implementations.add(declared);
        else for (ClassDef owner : all.values()) if (owner.getInterfaces().contains(managerType)) implementations.add(owner);
        if (implementations.size() != 1) throw unsupported("Expected one session manager; found " + implementations.size());
        List<String> names = new ArrayList<>();
        for (Method method : implementations.get(0).getMethods())
            if ((method.getAccessFlags() & 9) == 1 && "V".equals(method.getReturnType())
                && EVENT.equals(String.join("", method.getParameterTypes()))) {
                // The public entry queues the switch on the main thread; the other one opens SessionChangeActivity itself.
                for (Instruction instruction : RedditContentFilterPatch.instructions(method)) {
                    MethodReference target = call(instruction);
                    if (target != null && "Landroid/os/Handler;".equals(target.getDefiningClass()) && "post".equals(target.getName())) {
                        names.add(method.getName());
                        break;
                    }
                }
            }
        if (names.size() != 1) throw unsupported("Expected one session switch method; found " + names);
        return names.get(0);
    }

    /** The one static object loaded into the register before {@code end}; self-typed when no type is given. */
    private static FieldReference staticLoad(List<Instruction> code, int end, int register, String type) {
        FieldReference match = null;
        for (int i = end - 1; i >= 0; i--) {
            Instruction instruction = code.get(i);
            if (instruction.getOpcode() != Opcode.SGET_OBJECT || ((OneRegisterInstruction) instruction).getRegisterA() != register) continue;
            FieldReference field = (FieldReference) ((ReferenceInstruction) instruction).getReference();
            if (!field.getType().equals(type == null ? field.getDefiningClass() : type)) continue;
            if (match != null && !match.equals(field)) throw unsupported("Ambiguous session lookup argument");
            match = field;
        }
        if (match == null) throw unsupported("Session lookup argument not found");
        return match;
    }

    private static MethodReference call(Instruction instruction) {
        Object reference = instruction instanceof ReferenceInstruction ? ((ReferenceInstruction) instruction).getReference() : null;
        return reference instanceof MethodReference ? (MethodReference) reference : null;
    }

    private static String javaName(String type) { return type.substring(1, type.length() - 1).replace('/', '.'); }

    /** The only constructor and the index after its last field write, where the pinned patch also hooks. */
    static <T extends Method> Map.Entry<T, Integer> constructorAnchor(Iterable<? extends T> methods) {
        T constructor = null;
        for (T method : methods) if ("<init>".equals(method.getName())) {
            if (constructor != null) throw unsupported("Multiple welcome screen constructors");
            constructor = method;
        }
        if (constructor == null) throw unsupported("Welcome screen constructor not found");
        List<Instruction> code = RedditContentFilterPatch.instructions(constructor);
        int index = -1;
        for (int i = 0; i < code.size(); i++) {
            if (call(code.get(i)) != null && EXTENSION.equals(call(code.get(i)).getDefiningClass()))
                throw unsupported("Start as guest is already applied");
            Object reference = code.get(i) instanceof ReferenceInstruction ? ((ReferenceInstruction) code.get(i)).getReference() : null;
            if (code.get(i).getOpcode().name.startsWith("iput") && reference instanceof FieldReference
                && VIEW_MODEL.equals(((FieldReference) reference).getDefiningClass())) index = i + 1;
        }
        if (index < 0) throw unsupported("Guest startup anchor not found");
        return new AbstractMap.SimpleEntry<>(constructor, index);
    }

    static void hookConstructor(MutableClass owner) {
        Map.Entry<MutableMethod, Integer> anchor = constructorAnchor(owner.getMethods());
        addSchedule(anchor.getKey(), anchor.getValue());
    }

    private static void addSchedule(MutableMethod method, int index) {
        method.getImplementation().addInstruction(index,
            new BuilderInstruction35c(Opcode.INVOKE_STATIC, 0, 0, 0, 0, 0, 0,
                new ImmutableMethodReference(EXTENSION, "schedule", Collections.emptyList(), "V")));
    }

    static void suppressCredentialPicker(MutableClass owner) {
        MutableMethod target = null;
        for (MutableMethod method : owner.getMethods())
            if ("invokeSuspend".equals(method.getName()) && "Ljava/lang/Object;".equals(method.getReturnType())
                && method.getParameterTypes().size() == 1) {
                if (target != null) throw unsupported("Multiple startup credential-picker methods found");
                target = method;
            }
        if (target == null || target.getImplementation() == null)
            throw unsupported("Startup credential-picker method not found");
        while (RedditContentFilterPatch.instructions(target).size() > 2)
            target.getImplementation().removeInstruction(2);
        target.getImplementation().replaceInstruction(0,
            new BuilderInstruction21c(Opcode.SGET_OBJECT, 0,
                new ImmutableFieldReference("Lkotlin/Unit;", "a", "Lkotlin/Unit;")));
        target.getImplementation().replaceInstruction(1, new BuilderInstruction11x(Opcode.RETURN_OBJECT, 0));
    }

    static boolean isCallbackField(FieldReference field, String version) {
        boolean previous = PREVIOUS_VERSION.equals(version);
        return VIEW_MODEL.equals(field.getDefiningClass())
            && (previous ? PREVIOUS_CALLBACK_FIELD : CALLBACK_FIELD).equals(field.getName())
            && (previous ? PREVIOUS_CALLBACK_TYPE : CALLBACK_TYPE).equals(field.getType());
    }

    static MutableMethod findConstructor(MutableClass owner, String version) {
        List<MutableMethod> matches = new ArrayList<>();
        for (MutableMethod method : owner.getMethods()) {
            if (!"<init>".equals(method.getName()) || method.getImplementation() == null) continue;
            int writes = 0;
            for (Instruction instruction : method.getImplementation().getInstructions()) {
                if (instruction.getOpcode() != Opcode.IPUT_OBJECT || !(instruction instanceof ReferenceInstruction)) continue;
                Object reference = ((ReferenceInstruction) instruction).getReference();
                if (reference instanceof FieldReference && isCallbackField((FieldReference) reference, version)) writes++;
            }
            if (writes == 1) matches.add(method);
        }
        if (matches.size() != 1) throw unsupported("Expected one WelcomeV2ViewModel constructor with guest callback; found " + matches.size());
        return matches.get(0);
    }

    static void hookGuestCallback(MutableMethod method, String version) {
        List<Instruction> instructions = RedditContentFilterPatch.instructions(method);
        int index = -1;
        for (int i = 0; i < instructions.size(); i++) {
            Instruction instruction = instructions.get(i);
            if (instruction.getOpcode() != Opcode.IPUT_OBJECT || !(instruction instanceof ReferenceInstruction)
                || !(instruction instanceof TwoRegisterInstruction)) continue;
            FieldReference field = (FieldReference) ((ReferenceInstruction) instruction).getReference();
            if (isCallbackField(field, version)) index = i + 1;
        }
        if (index < 0) throw unsupported("Guest startup anchor cannot be safely located");
        addSchedule(method, index);
    }

    static IllegalStateException unsupported(String reason) {
        return new IllegalStateException("Unsupported Reddit guest-mode bytecode: " + reason
            + ". No fallback was applied. Use Reddit " + VERSION + " or " + PREVIOUS_VERSION + ".");
    }

    static InputStream extensionStream() {
        String path = "extensions/reddit-guest.mpe";
        InputStream resource = RedditGuestModePatch.class.getClassLoader().getResourceAsStream(path);
        if (resource != null) return resource;
        try {
            URI source = RedditGuestModePatch.class.getProtectionDomain().getCodeSource().getLocation().toURI();
            try (ZipFile zip = new ZipFile(new File(source))) {
                ZipEntry entry = zip.getEntry(path);
                if (entry == null) throw new FileNotFoundException(path);
                try (InputStream input = zip.getInputStream(entry)) {
                    ByteArrayOutputStream output = new ByteArrayOutputStream();
                    byte[] buffer = new byte[8192]; int count;
                    while ((count = input.read(buffer)) >= 0) output.write(buffer, 0, count);
                    return new ByteArrayInputStream(output.toByteArray());
                }
            }
        } catch (Exception error) {
            throw new IllegalStateException("Cannot load bundled Reddit guest extension", error);
        }
    }
}
