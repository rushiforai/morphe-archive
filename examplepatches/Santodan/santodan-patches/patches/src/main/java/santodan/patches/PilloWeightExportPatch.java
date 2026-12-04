package santodan.patches;

import app.morphe.patcher.patch.ApkFileType;
import app.morphe.patcher.patch.AppTarget;
import app.morphe.patcher.patch.BytecodePatch;
import app.morphe.patcher.patch.Compatibility;
import app.morphe.patcher.patch.FormFactor;
import app.morphe.patcher.patch.PatchKt;
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import kotlin.Unit;

/**
 * Adds an "Export weights" button to Pillo's weight "Add record" screen that writes the selected profile's
 * weight records to a JSON file in the {@code {"weights":[{"date":<epoch_ms>,"weight":<kg>}]}} interchange
 * format consumed by the Simple Weight Tracker importer.
 *
 * <p>The merged runtime ({@code software.santodan.extension.weightexport.WeightExport627}) adds an "Export"
 * button to the weight reading-list screen, above the native "Log weight" button, reads records through Pillo's
 * native repository, and converts epoch seconds/pounds to epoch milliseconds and the chosen unit. This patch
 * validates the read-path contracts the weight importer already proves on 0.6.27, then injects the
 * {@code attach} call at the start of {@code ViewTrackerReadingListActivity.onCreate} (index 0). The button is
 * added only when the screen's view-model reports the WEIGHT tracker type.
 */
public final class PilloWeightExportPatch {
    public static final String NAME = "Pillo - Export weight history to JSON";
    static final String PACKAGE = "xyz.rtrvr.pillo";
    static final String EXTENSION = "Lsoftware/santodan/extension/weightexport/WeightExport627;";
    static final String ROOT = "Lxyz/rtrvr/pillo/";
    // The weight "menu" (reading list) screen that hosts the native "Log weight" button.
    static final String READING_ACTIVITY = ROOT + "ui/tracker/reading/ViewTrackerReadingListActivity;";
    static final String READING_VM = ROOT + "ui/tracker/reading/ViewTrackerReadingListViewModel;";
    // The screen composable (note Pillo's "Trakcer" typo) and the native "Log weight" FAB component.
    static final String SCREEN_KT = ROOT + "ui/tracker/reading/ViewTrakcerReadingListScreenKt;";
    static final String CONTENT_LAMBDA = "ViewTrackerReadingListContent$lambda$4";
    static final String LOG_BUTTON = "Ls;->a(ZLjava/lang/String;Lkotlin/jvm/functions/Function0;Ls3/s;ZZLg3/q;II)V";
    static final String SPACED_COLUMN =
        "Lxyz/rtrvr/pillo/ui/components/layout/SpacedColumnKt;->SpacedColumn-DzVHIIc(Ls3/s;FLs3/d;Lkotlin/jvm/functions/Function3;Lg3/q;II)V";

    private PilloWeightExportPatch() {}

    @SuppressWarnings("deprecation")
    public static BytecodePatch getPilloWeightExportPatch() {
        return PatchKt.bytecodePatch(NAME,
            "Adds an Export weights button to Pillo's Weight > Add record screen that saves the selected profile's "
                + "weight history to a JSON file ({\"weights\":[{\"date\":<epoch ms>,\"weight\":<kg>}]}), the format the "
                + "Simple Weight Tracker importer reads. Epoch seconds and pounds are converted to epoch milliseconds "
                + "and kilograms. For Pillo " + String.join(" and ", Pillo627.VERSIONS) + ".",
            false, builder -> {
                builder.compatibleWith(new Compatibility(PACKAGE, "Pillo", null, ApkFileType.APK,
                    null, null, List.of(new AppTarget(Pillo627.V630, null, false, null, null), new AppTarget(Pillo627.V627, null, false, null, null)), FormFactor.MOBILE, false));
                builder.extendWith(PilloWeightExportPatch::extensionStream);
                builder.execute(context -> {
                    if (!Pillo627.supports(context))
                        throw unsupported("Expected original " + PACKAGE + " " + String.join(" or ", Pillo627.VERSIONS));
                    validate(Pillo627.classes(context));
                    // 1) store the host activity + add the file-picker fragment.
                    inject(Pillo627.method(context, READING_ACTIVITY, "onCreate"));
                    // 2) replace the native "Log weight" FAB call with our wrapper that renders an identical
                    //    "Export" button above it (reusing the same component).
                    Pillo627.redirect(Pillo627.method(context, SCREEN_KT, CONTENT_LAMBDA), "Ls;", "a", EXTENSION, "logButton");
                    return Unit.INSTANCE;
                });
                return Unit.INSTANCE;
            });
    }

    static IllegalStateException unsupported(String reason) {
        return new IllegalStateException("Unsupported Pillo weight export bytecode: " + reason);
    }

    static InputStream extensionStream() {
        InputStream stream = PilloWeightExportPatch.class.getClassLoader()
            .getResourceAsStream("extensions/pillo-weight-export.mpe");
        if (stream == null) throw new IllegalStateException("Missing bundled Pillo weight export extension");
        return stream;
    }

    /** The read path the exporter reflects on, plus the coroutine plumbing the suspend helper needs. */
    static void validate(List<? extends ClassDef> classes) {
        Pillo627.require(classes, "Lxyz/rtrvr/pillo/shared/coroutine/FlowExtensionsKt;->firstOnIO(Lmw/l;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;");
        Pillo627.require(classes, "Lkotlin/ResultKt;->b(Ljava/lang/Object;)V");
        Pillo627.require(classes, "Lkotlin/coroutines/Continuation;->getContext()Lkotlin/coroutines/CoroutineContext;");
        Pillo627.require(classes, "Lkotlin/coroutines/Continuation;->resumeWith(Ljava/lang/Object;)V");
        Pillo627.requireField(classes, "Lkotlin/coroutines/EmptyCoroutineContext;->a:Lkotlin/coroutines/EmptyCoroutineContext;", true);
        Pillo627.requireField(classes, "Lkotlin/coroutines/intrinsics/CoroutineSingletons;->a:Lkotlin/coroutines/intrinsics/CoroutineSingletons;", true);
        Pillo627.requireField(classes, "Lxyz/rtrvr/pillo/models/entities/tracker/TrackerType;->WEIGHT:Lxyz/rtrvr/pillo/models/entities/tracker/TrackerType;", true);
        Pillo627.requireField(classes, "Lxyz/rtrvr/pillo/data/persistence/database/AppDatabaseManager;->Companion:Lxyz/rtrvr/pillo/data/persistence/database/AppDatabaseManager$Companion;", true);

        String type = ROOT + "models/entities/tracker/TrackerType;";
        String record = ROOT + "models/entities/tracker/type/weight/WeightTrackerRecord;";
        String repo = ROOT + "data/repository/tracker/TrackerEventRepository;";
        String profile = ROOT + "models/profile/UserProfile;";
        // Weight reading-list screen: its onCreate is the hook, its VM reports the tracker type (so the button
        // only appears for weight), and it holds the viewed profile in a `userProfile` field.
        PilloWeightImportPatch.requireMethod(classes, READING_ACTIVITY, "onCreate", "V", "Landroid/os/Bundle;");
        PilloWeightImportPatch.requireMethod(classes, READING_ACTIVITY, "getVm", READING_VM);
        PilloWeightImportPatch.requireMethod(classes, READING_VM, "getLoggableTrackerType", type);
        Pillo627.requireField(classes, READING_ACTIVITY + "->userProfile:" + profile, false);
        PilloWeightImportPatch.requireMethod(classes, profile, "getUserProfileId", "Ljava/lang/String;");
        Pillo627.requireField(classes, type + "->WEIGHT:" + type, true);
        // The native "Log weight" FAB component and the column used to stack the Export button above it.
        Pillo627.require(classes, LOG_BUTTON);
        Pillo627.require(classes, SPACED_COLUMN);
        PilloWeightImportPatch.requireMethod(classes, ROOT + "data/persistence/database/AppDatabaseManager$Companion;",
            "getInstance", ROOT + "data/persistence/database/AppDatabaseManager;");
        PilloWeightImportPatch.requireMethod(classes, ROOT + "data/persistence/database/AppDatabaseManager;",
            "getTrackerEventRepository", repo);
        PilloWeightImportPatch.requireMethod(classes, repo, "findTrackedEventsByUserProfileIdAndTrackerType", "Lmw/l;",
            "Ljava/lang/String;", type);
        PilloWeightImportPatch.requireMethod(classes, record, "getWeightLbs", "F");
        PilloWeightImportPatch.requireMethod(classes, PilloWeightImportPatch.EVENT, "getRecordedAtEpochSec", "Ljava/lang/Long;");
        PilloWeightImportPatch.requireMethod(classes, PilloWeightImportPatch.EVENT, "getWeightRecord", record);
    }

    static List<Instruction> instructions(Method m) {
        List<Instruction> result = new ArrayList<>();
        if (m.getImplementation() != null) m.getImplementation().getInstructions().forEach(result::add);
        return result;
    }

    /** Inject {@code invoke-static {this}, PilloWeightExport627.attach(Activity)} at method entry. */
    static void inject(MutableMethod onCreate) {
        for (Instruction i : instructions(onCreate))
            if (i instanceof ReferenceInstruction
                && String.valueOf(((ReferenceInstruction) i).getReference()).startsWith(EXTENSION + "->attach("))
                throw unsupported("Exporter is already installed");
        if (onCreate.getImplementation() == null) throw unsupported("LogTrackerEventAsNeededActivity.onCreate has no body");
        int parameterWords = 0;
        for (CharSequence t : onCreate.getParameterTypes())
            parameterWords += ("J".contentEquals(t) || "D".contentEquals(t)) ? 2 : 1;
        int thisRegister = onCreate.getImplementation().getRegisterCount() - parameterWords - 1;
        if (thisRegister < 0 || thisRegister > 65535) throw unsupported("onCreate `this` register is not addressable");
        onCreate.getImplementation().addInstruction(0, new BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE,
            thisRegister, 1, new ImmutableMethodReference(EXTENSION, "attach", List.of("Landroid/app/Activity;"), "V")));
    }
}
