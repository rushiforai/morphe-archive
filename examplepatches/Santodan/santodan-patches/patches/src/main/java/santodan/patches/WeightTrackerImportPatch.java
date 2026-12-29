package santodan.patches;

import app.morphe.patcher.patch.*;
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference;
import java.io.InputStream;
import java.util.*;
import kotlin.Unit;

/**
 * Adds an in-app "Import weights" button to Simple Weight Tracker's Records screen that imports a
 * {@code {"weights":[{"date":<epoch_ms>,"weight":<kg>}]}} JSON file (the repo's SWT/Pillo interchange format)
 * as native {@code Weight} records, skipping timestamps that already exist.
 *
 * <p>The merged runtime ({@code software.santodan.extension.swtweight.WeightTrackerImport}) writes through the
 * app's own Realm using the exact facade descriptors the app uses in its native save-weight handler
 * ({@code Le1/F;->b} on 4.3.1, {@code Le1/D;->e} on 4.0.0). This patch validates every one of those
 * descriptors on the target before injecting the {@code attach} call, and is pinned to the reviewed releases.
 */
public final class WeightTrackerImportPatch {
    public static final String NAME = "Simple Weight Tracker - Import weights from JSON";
    /** Same feature without a version pin: Realm names are resolved from the APK being patched. */
    public static final String EXPERIMENTAL_NAME = NAME + " (Experimental, any version)";
    static final String PACKAGE = "com.gmail.makasewicz.maciej";
    static final String APP = "Simple Weight Tracker";
    static final String VERSION = "4.3.1";
    /** Previously supported release; its names are retained, not extended. */
    static final String PREVIOUS_VERSION = "4.0.0";
    static final int MIN_SDK = 29;

    static final String EXTENSION = "Lsoftware/santodan/extension/swtweight/WeightTrackerImport;";
    static final String RECORDS_ACTIVITY = "Lcom/gmail/makasewicz/maciej/ui/activity/RecordsActivity;";
    static final String REALM = "Lio/realm/f;";
    static final String REALM_QUERY = "Lio/realm/n;";
    static final String REALM_MODEL = "Lio/realm/l;";
    static final String WEIGHT = "Lcom/gmail/makasewicz/maciej/model/realm/Weight;";

    private WeightTrackerImportPatch() {}

    public static BytecodePatch getWeightTrackerImportPatch() { return create(false); }
    public static BytecodePatch getWeightTrackerImportExperimentalPatch() { return create(true); }

    @SuppressWarnings("deprecation")
    private static BytecodePatch create(boolean experimental) {
        return PatchKt.bytecodePatch(experimental ? EXPERIMENTAL_NAME : NAME,
            "Adds an Import weights button to the Records screen that reads a weights JSON "
                + "({\"weights\":[{\"date\":<epoch ms>,\"weight\":<kg>}]}) and inserts the records into Simple Weight "
                + "Tracker, skipping timestamps that already exist. " + (experimental
                    ? "Works out the app's database names from the APK, so it is not tied to a version. Stops without "
                        + "changing the app if they cannot be identified. Use it only when the regular patch does not "
                        + "list your version, never together with it."
                    : "Verified bytecode targets: " + APP + " " + VERSION + " and " + PREVIOUS_VERSION + "."),
            false, builder -> {
                builder.compatibleWith(new Compatibility(PACKAGE, APP, null, ApkFileType.XAPK,
                    null, null, experimental ? List.of(new AppTarget(null, null, true, MIN_SDK, null))
                        : List.of(new AppTarget(VERSION, null, false, MIN_SDK, null),
                            new AppTarget(PREVIOUS_VERSION, null, false, MIN_SDK, null)), FormFactor.MOBILE, false));
                builder.extendWith(WeightTrackerImportPatch::extensionStream);
                builder.execute(context -> {
                    String version = context.getPackageMetadata().getVersionName();
                    if (!PACKAGE.equals(context.getPackageMetadata().getPackageName()))
                        throw unsupported("Expected original " + PACKAGE);
                    if (!experimental && !(VERSION.equals(version) || PREVIOUS_VERSION.equals(version)))
                        throw unsupported("Expected original " + PACKAGE + " " + VERSION);
                    List<ClassDef> classes = new ArrayList<>();
                    context.classDefForEach(c -> { classes.add(c); return Unit.INSTANCE; });
                    String names = null;
                    if (experimental) names = resolve(classes); else validate(classes, version);
                    MutableMethod onCreate = context.mutableClassDefBy(RECORDS_ACTIVITY).getMethods().stream()
                        .filter(m -> m.getName().equals("onCreate")
                            && m.getReturnType().equals("V")
                            && m.getParameterTypes().size() == 1
                            && "Landroid/os/Bundle;".contentEquals(m.getParameterTypes().get(0)))
                        .findFirst().orElseThrow(() -> unsupported("RecordsActivity.onCreate(Bundle) not found"));
                    inject(onCreate);
                    if (experimental) setNames(context.mutableClassDefBy(EXTENSION).getMethods(), names);
                    return Unit.INSTANCE;
                });
                return Unit.INSTANCE;
            });
    }

    static IllegalStateException unsupported(String reason) {
        return new IllegalStateException("Unsupported " + APP + " bytecode: " + reason
            + ". Use an original APK.");
    }

    static InputStream extensionStream() {
        InputStream stream = WeightTrackerImportPatch.class.getClassLoader()
            .getResourceAsStream("extensions/swt-weight-import.mpe");
        if (stream == null) throw new IllegalStateException("Missing bundled Simple Weight Tracker import extension");
        return stream;
    }

    // ---- contract validation ----
    static ClassDef classBy(List<? extends ClassDef> classes, String type) {
        ClassDef found = null;
        for (ClassDef c : classes) if (c.getType().equals(type)) {
            if (found != null) throw unsupported("Ambiguous class " + type);
            found = c;
        }
        if (found == null) throw unsupported("Missing class " + type);
        return found;
    }

    static void requireMethod(ClassDef owner, boolean staticMethod, String name, String returnType, String... params) {
        List<String> wanted = Arrays.asList(params);
        int matches = 0;
        for (Method m : owner.getMethods()) {
            if (!m.getName().equals(name) || !m.getReturnType().equals(returnType)) continue;
            boolean isStatic = (m.getAccessFlags() & 8) != 0;
            if (isStatic != staticMethod) continue;
            if (m.getParameterTypes().size() != wanted.size()) continue;
            boolean ok = true;
            for (int i = 0; i < wanted.size(); i++)
                if (!wanted.get(i).contentEquals(m.getParameterTypes().get(i))) { ok = false; break; }
            if (ok) matches++;
        }
        if (matches != 1) throw unsupported("Missing or ambiguous " + owner.getType() + "->" + name
            + " (found " + matches + ")");
    }

    /** Every Realm facade/query descriptor the runtime reflects on, plus the Weight accessors, must exist exactly. */
    static void validate(List<? extends ClassDef> classes, String version) {
        boolean previous = PREVIOUS_VERSION.equals(version);
        ClassDef realm = classBy(classes, REALM);
        // The runtime selects its name table by whether q0() is getDefaultInstance.
        if (!previous) requireMethod(realm, true, "q0", "Ljava/lang/Object;");
        requireMethod(realm, true, previous ? "q0" : "o0", REALM);                       // getDefaultInstance
        requireMethod(realm, false, previous ? "i" : "j", "V");                          // beginTransaction
        requireMethod(realm, false, "e", "V");                          // commitTransaction
        requireMethod(realm, false, "a", "V");                          // cancelTransaction
        requireMethod(realm, false, previous ? "j0" : "g0", REALM_MODEL, "Ljava/lang/Class;"); // createObject
        requireMethod(realm, false, previous ? "K0" : "N0", REALM_QUERY, "Ljava/lang/Class;"); // where

        ClassDef query = classBy(classes, REALM_QUERY);
        requireMethod(query, false, "e", REALM_QUERY, "Ljava/lang/String;", "Ljava/lang/Long;"); // equalTo
        requireMethod(query, false, "b", "J");                          // count

        ClassDef weight = classBy(classes, WEIGHT);
        requireMethod(weight, false, "setDate", "V", "Ljava/lang/Long;");
        requireMethod(weight, false, "setWeight", "V", "Ljava/lang/Float;");
        requireMethod(weight, false, "setNote", "V", "Ljava/lang/String;");
    }

    // ---- version-free resolution ----
    private static final Set<String> BEGIN = Set.of("nativePromoteToWrite", "nativeBeginTransaction");
    private static final Set<String> COMMIT = Set.of("nativeCommitAndContinueAsRead", "nativeCommitTransaction");
    private static final Set<String> CANCEL = Set.of("nativeRollbackAndContinueAsRead", "nativeCancelTransaction");

    private static Method only(String what, List<Method> found) {
        if (found.size() != 1) throw unsupported("Expected one " + what + ", found " + found.size());
        return found.get(0);
    }

    private static List<Method> methods(ClassDef owner, boolean isStatic, String returnType, String... params) {
        List<Method> found = new ArrayList<>();
        for (Method m : owner.getMethods()) {
            if ((m.getAccessFlags() & 1) == 0 || ((m.getAccessFlags() & 8) != 0) != isStatic) continue;
            if (m.getName().startsWith("<") || !m.getReturnType().equals(returnType)) continue;
            List<String> actual = new ArrayList<>();
            for (CharSequence p : m.getParameterTypes()) actual.add(p.toString());
            if (actual.equals(Arrays.asList(params))) found.add(m);
        }
        return found;
    }

    /**
     * Resolves the names listed in the runtime's {@code resolved()} order: Realm class, getDefaultInstance, begin,
     * commit, cancel, createObject, where, equalTo, count. Transactions are told apart by Realm's native methods,
     * whose names cannot be obfuscated. Every match has to be unique.
     */
    static String resolve(List<? extends ClassDef> classes) {
        Map<String, ClassDef> all = new HashMap<>();
        for (ClassDef c : classes) all.putIfAbsent(c.getType(), c);
        ClassDef weight = classBy(classes, WEIGHT);
        requireMethod(weight, false, "setDate", "V", "Ljava/lang/Long;");
        requireMethod(weight, false, "setWeight", "V", "Ljava/lang/Float;");
        requireMethod(weight, false, "setNote", "V", "Ljava/lang/String;");
        String model = weight.getSuperclass();

        List<ClassDef> realms = new ArrayList<>();
        for (ClassDef c : all.values()) if (c.getType().startsWith("Lio/realm/")
            && methods(c, true, c.getType()).size() == 1
            && !methods(c, false, model, "Ljava/lang/Class;").isEmpty()) realms.add(c);
        if (realms.size() != 1) throw unsupported("Expected one Realm class, found " + realms.size());
        ClassDef realm = realms.get(0);
        Method instance = only("Realm.getDefaultInstance", methods(realm, true, realm.getType()));
        Method create = only("Realm.createObject", methods(realm, false, model, "Ljava/lang/Class;"));

        List<Method> wheres = new ArrayList<>();
        for (Method m : realm.getMethods()) {
            ClassDef query = all.get(m.getReturnType());
            if (query != null && methods(realm, false, query.getType(), "Ljava/lang/Class;").contains(m)
                && !methods(query, false, query.getType(), "Ljava/lang/String;", "Ljava/lang/Long;").isEmpty()) wheres.add(m);
        }
        Method where = only("Realm.where", wheres);
        ClassDef query = all.get(where.getReturnType());
        Method equalTo = only("RealmQuery.equalTo",
            methods(query, false, query.getType(), "Ljava/lang/String;", "Ljava/lang/Long;"));
        if (!natives(all, equalTo, 4).contains("nativeEqual")) throw unsupported("RealmQuery.equalTo is not an equality test");
        List<Method> counts = new ArrayList<>();
        for (Method m : methods(query, false, "J")) if (natives(all, m, 3).contains("nativeCount")) counts.add(m);
        Method count = only("RealmQuery.count", counts);
        only("Realm.close", methods(realm, false, "V").stream().filter(m -> m.getName().equals("close"))
            .collect(java.util.stream.Collectors.toList()));

        return String.join(",", realm.getType().substring(1, realm.getType().length() - 1).replace('/', '.'),
            instance.getName(), transaction(all, realm, BEGIN).getName(), transaction(all, realm, COMMIT).getName(),
            transaction(all, realm, CANCEL).getName(), create.getName(), where.getName(), equalTo.getName(), count.getName());
    }

    private static Method transaction(Map<String, ClassDef> all, ClassDef realm, Set<String> natives) {
        Map<String, Method> found = new LinkedHashMap<>();
        for (ClassDef c = realm; c != null; c = all.get(c.getSuperclass()))
            for (Method m : methods(c, false, "V")) {
                if (m.getName().equals("close") || found.containsKey(m.getName())) continue;
                Set<String> reached = natives(all, m, 6);
                reached.retainAll(natives);
                if (!reached.isEmpty()) found.put(m.getName(), m);
            }
        return only("Realm transaction method for " + natives, new ArrayList<>(found.values()));
    }

    /** Native Realm methods reachable from {@code start} through Realm's own code. */
    private static Set<String> natives(Map<String, ClassDef> all, Method start, int depth) {
        Set<String> found = new HashSet<>();
        if ((start.getAccessFlags() & 0x100) != 0) { found.add(start.getName()); return found; }
        if (depth == 0) return found;
        for (Instruction i : instructions(start)) {
            if (!(i instanceof ReferenceInstruction)) continue;
            Object reference = ((ReferenceInstruction) i).getReference();
            if (!(reference instanceof com.android.tools.smali.dexlib2.iface.reference.MethodReference)) continue;
            var call = (com.android.tools.smali.dexlib2.iface.reference.MethodReference) reference;
            if (!call.getDefiningClass().startsWith("Lio/realm/") || call.getName().startsWith("<")) continue;
            // invoke-super names the parent class, so walking up from the named owner finds the called body.
            for (ClassDef c = all.get(call.getDefiningClass()); c != null; c = all.get(c.getSuperclass())) {
                Method target = null;
                for (Method m : c.getMethods()) if (signatureOf(m).equals(signatureOf(call))) target = m;
                if (target == null) continue;
                found.addAll(natives(all, target, depth - 1));
                break;
            }
        }
        return found;
    }

    private static String signatureOf(com.android.tools.smali.dexlib2.iface.reference.MethodReference m) {
        return m.getName() + "(" + String.join("", m.getParameterTypes()) + ")" + m.getReturnType();
    }

    /** Replaces the empty constant returned by the runtime's {@code resolved()} with the resolved names. */
    static void setNames(Iterable<MutableMethod> methods, String names) {
        MutableMethod target = null;
        for (MutableMethod m : methods) if (m.getName().equals("resolved")) {
            if (target != null) throw new IllegalStateException("Ambiguous resolved() in the bundled extension");
            target = m;
        }
        List<Instruction> body = target == null ? List.of() : instructions(target);
        if (body.size() != 2 || body.get(0).getOpcode() != Opcode.CONST_STRING)
            throw new IllegalStateException("Unexpected resolved() in the bundled extension");
        target.getImplementation().replaceInstruction(0, new BuilderInstruction21c(Opcode.CONST_STRING,
            ((OneRegisterInstruction) body.get(0)).getRegisterA(), new ImmutableStringReference(names)));
    }

    // ---- injection ----
    static List<Instruction> instructions(Method m) {
        List<Instruction> result = new ArrayList<>();
        if (m.getImplementation() != null) m.getImplementation().getInstructions().forEach(result::add);
        return result;
    }

    static void inject(MutableMethod onCreate) {
        for (Instruction i : instructions(onCreate))
            if (i instanceof ReferenceInstruction
                && String.valueOf(((ReferenceInstruction) i).getReference()).startsWith(EXTENSION + "->attach("))
                throw unsupported("Importer is already installed");
        if (onCreate.getImplementation() == null) throw unsupported("RecordsActivity.onCreate has no body");
        int registerCount = onCreate.getImplementation().getRegisterCount();
        int parameterWords = 0;
        for (CharSequence type : onCreate.getParameterTypes())
            parameterWords += ("J".contentEquals(type) || "D".contentEquals(type)) ? 2 : 1;
        int thisRegister = registerCount - parameterWords - 1; // instance method: `this` precedes params
        if (thisRegister < 0 || thisRegister > 15)
            throw unsupported("RecordsActivity.onCreate `this` register is not addressable (" + thisRegister + ")");
        // invoke-static {this}, WeightTrackerImport.attach(Activity) at method entry; attach defers its UI work.
        onCreate.getImplementation().addInstruction(0, new BuilderInstruction35c(Opcode.INVOKE_STATIC,
            1, thisRegister, 0, 0, 0, 0,
            new ImmutableMethodReference(EXTENSION, "attach", List.of("Landroid/app/Activity;"), "V")));
    }
}
