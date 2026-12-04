package santodan.patches;

import app.morphe.patcher.patch.*;
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference;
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
 * ({@code Le1/D;->e}). This patch validates every one of those descriptors on the target before injecting the
 * {@code attach} call, and is pinned to the reviewed 4.0.0 bytecode.
 */
public final class WeightTrackerImportPatch {
    public static final String NAME = "Simple Weight Tracker - Import weights from JSON";
    static final String PACKAGE = "com.gmail.makasewicz.maciej";
    static final String APP = "Simple Weight Tracker";
    static final String VERSION = "4.0.0";
    static final int MIN_SDK = 29;

    static final String EXTENSION = "Lsoftware/santodan/extension/swtweight/WeightTrackerImport;";
    static final String RECORDS_ACTIVITY = "Lcom/gmail/makasewicz/maciej/ui/activity/RecordsActivity;";
    static final String REALM = "Lio/realm/f;";
    static final String REALM_QUERY = "Lio/realm/n;";
    static final String REALM_MODEL = "Lio/realm/l;";
    static final String WEIGHT = "Lcom/gmail/makasewicz/maciej/model/realm/Weight;";

    private WeightTrackerImportPatch() {}

    @SuppressWarnings("deprecation")
    public static BytecodePatch getWeightTrackerImportPatch() {
        return PatchKt.bytecodePatch(NAME,
            "Adds an Import weights button to the Records screen that reads a weights JSON "
                + "({\"weights\":[{\"date\":<epoch ms>,\"weight\":<kg>}]}) and inserts the records into Simple Weight "
                + "Tracker, skipping timestamps that already exist. Verified bytecode target: " + APP + " " + VERSION + ".",
            false, builder -> {
                builder.compatibleWith(new Compatibility(PACKAGE, APP, null, ApkFileType.XAPK,
                    null, null, List.of(new AppTarget(VERSION, null, false, MIN_SDK, null)), FormFactor.MOBILE, false));
                builder.extendWith(WeightTrackerImportPatch::extensionStream);
                builder.execute(context -> {
                    if (!PACKAGE.equals(context.getPackageMetadata().getPackageName())
                        || !VERSION.equals(context.getPackageMetadata().getVersionName()))
                        throw unsupported("Expected original " + PACKAGE + " " + VERSION);
                    List<ClassDef> classes = new ArrayList<>();
                    context.classDefForEach(c -> { classes.add(c); return Unit.INSTANCE; });
                    validate(classes);
                    MutableMethod onCreate = context.mutableClassDefBy(RECORDS_ACTIVITY).getMethods().stream()
                        .filter(m -> m.getName().equals("onCreate")
                            && m.getReturnType().equals("V")
                            && m.getParameterTypes().size() == 1
                            && "Landroid/os/Bundle;".contentEquals(m.getParameterTypes().get(0)))
                        .findFirst().orElseThrow(() -> unsupported("RecordsActivity.onCreate(Bundle) not found"));
                    inject(onCreate);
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
    static void validate(List<? extends ClassDef> classes) {
        ClassDef realm = classBy(classes, REALM);
        requireMethod(realm, true, "q0", REALM);                       // getDefaultInstance
        requireMethod(realm, false, "i", "V");                          // beginTransaction
        requireMethod(realm, false, "e", "V");                          // commitTransaction
        requireMethod(realm, false, "a", "V");                          // cancelTransaction
        requireMethod(realm, false, "j0", REALM_MODEL, "Ljava/lang/Class;"); // createObject
        requireMethod(realm, false, "K0", REALM_QUERY, "Ljava/lang/Class;"); // where

        ClassDef query = classBy(classes, REALM_QUERY);
        requireMethod(query, false, "e", REALM_QUERY, "Ljava/lang/String;", "Ljava/lang/Long;"); // equalTo
        requireMethod(query, false, "b", "J");                          // count

        ClassDef weight = classBy(classes, WEIGHT);
        requireMethod(weight, false, "setDate", "V", "Ljava/lang/Long;");
        requireMethod(weight, false, "setWeight", "V", "Ljava/lang/Float;");
        requireMethod(weight, false, "setNote", "V", "Ljava/lang/String;");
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
