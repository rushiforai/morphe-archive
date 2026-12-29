package santodan.patches;

import app.morphe.patcher.patch.*;
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.builder.instruction.*;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference;
import java.util.*;
import kotlin.Unit;

public final class PilloWeightSummaryPatch {
    public static final String NAME = "Pillo - Weight change summaries";
    public static final String EXPERIMENTAL = NAME + Pillo627.EXPERIMENTAL;
    static final String EXT = "Lsoftware/santodan/extension/pillosummary/PilloWeightSummary;";
    static final String VM = "Lxyz/rtrvr/pillo/ui/report/tracker/components/weight/WeightChartViewModel;";
    static final String CONTENT = "Lxyz/rtrvr/pillo/ui/report/tracker/components/weight/WeightChartContentKt;";
    static final String CARD = "Lxyz/rtrvr/pillo/ui/tracker/common/components/weight/WeightLineChartKt$WeightLineChart$2$1;";
    static final String FILTER = "Lxyz/rtrvr/pillo/ui/report/tracker/components/filter/";
    private PilloWeightSummaryPatch() {}
    // Weight in Progress depends on the same instance the bundle exposes.
    private static final BytecodePatch PATCH = createPatch(false);
    private static final BytecodePatch EXPERIMENTAL_PATCH = createPatch(true);

    public static BytecodePatch getPilloWeightSummaryPatch() {
        return PATCH;
    }
    public static BytecodePatch getPilloWeightSummaryExperimentalPatch() {
        return EXPERIMENTAL_PATCH;
    }

    private static BytecodePatch createPatch(boolean experimental) {
        return PatchKt.bytecodePatch(experimental ? EXPERIMENTAL : NAME,
            "Adds signed Total weight change, an All default filter, a selectable comparison date, and Last 30 days / Last 15 days / Change summaries using full profile history."
                + (experimental ? Pillo627.EXPERIMENTAL_NOTE : ""),
            false, builder -> {
                builder.compatibleWith(new Compatibility("xyz.rtrvr.pillo", "Pillo", null, ApkFileType.APK,
                    null, null, experimental ? Collections.singletonList(new AppTarget(null, null, true, Pillo627.MIN_SDK, null)) : List.of(new AppTarget("0.6.31", null, false, null, null), new AppTarget("0.6.30", null, false, null, null), new AppTarget("0.6.27", null, false, null, null), new AppTarget("0.6.20", null, false, null, null)), app.morphe.patcher.patch.FormFactor.MOBILE, false));
                builder.extendWith(() -> {
                    var stream = PilloWeightSummaryPatch.class.getClassLoader().getResourceAsStream("extensions/pillo-weight-summary.mpe");
                    if (stream == null) throw new IllegalStateException("Missing Pillo weight summary extension");
                    return stream;
                });
                builder.execute(context -> {
                    if (experimental) {
                        Pillo627.anyVersion(context, PilloResolver.Feature.SUMMARY, (source, classes) -> {
                            validateLegacy(classes);
                            legacy(source);
                        });
                        return Unit.INSTANCE;
                    }
                    if (Pillo627.supports(context)) {
                        Pillo627.weightSummary(context);
                        return Unit.INSTANCE;
                    }
                    if (!"xyz.rtrvr.pillo".equals(context.getPackageMetadata().getPackageName())
                        || !"0.6.20".equals(context.getPackageMetadata().getVersionName()))
                        throw new IllegalStateException("Expected Pillo 0.6.20");
                    legacy(Pillo627.source(context));
                    return Unit.INSTANCE;
                });
                return Unit.INSTANCE;
            });
    }
    /** Original 0.6.20 hooks and runtime, for releases with readable Compose names. */
    static void legacy(Pillo627.Source source) {
        var vm = source.methods(VM);
        defaultAll(vm.stream().filter(m -> m.getName().equals("<init>")).findFirst().orElseThrow());
        redirect(vm.stream().filter(m -> m.getName().equals("loadWeightRecordData")).findFirst().orElseThrow(),
            "Lkotlin/collections/CollectionsKt;", "takeLast", "takeLast");
        var content = source.methods(CONTENT);
        redirect(content.stream().filter(m -> m.getName().equals("WeightChartContent")).findFirst().orElseThrow(),
            FILTER + "ChooseTakeLastLayoutKt;", "rememberChooseTakeLastLayout", "rememberFilter");
        var button = source.methods(CONTENT.substring(0, CONTENT.length() - 1) + "$WeightChartContent$3$1;");
        redirect(button.stream().filter(m -> PilloHybridNotificationPatch.signature(m, "V",
            "Landroidx/compose/foundation/layout/RowScope;", "Landroidx/compose/runtime/Composer;", "I")).findFirst().orElseThrow(),
            FILTER + "TakeLastFilterBtnKt;", "TakeLastFilterBtn", "filterButton");
        var card = source.methods(CARD);
        redirect(card.stream().filter(m -> PilloHybridNotificationPatch.signature(m, "Ljava/lang/Object;",
            "Ljava/lang/Object;", "Ljava/lang/Object;")).findFirst().orElseThrow(), CARD, "invoke", "render");
        var render = card.stream().filter(m -> PilloHybridNotificationPatch.signature(m, "V",
            "Landroidx/compose/runtime/Composer;", "I")).findFirst().orElseThrow();
        redirect(render, "Lxyz/rtrvr/pillo/ui/report/tracker/components/aggregate/LatestValueDisplayKt;", "LatestValueDisplay", "latest");
        redirect(render, "Lxyz/rtrvr/pillo/ui/report/tracker/components/aggregate/AvgMinMaxRowKt;", "AvgMinMaxRow", "averages");
    }
    /** Names the 0.6.20 runtime calls by reflection; the regular patch pins the release instead. */
    static void validateLegacy(List<? extends ClassDef> classes) {
        String composer = "Landroidx/compose/runtime/Composer;", modifier = "Landroidx/compose/ui/Modifier;", text = "Ljava/lang/String;",
            f0 = "Lkotlin/jvm/functions/Function0;", f1 = "Lkotlin/jvm/functions/Function1;", time = "Lorg/threeten/bp/LocalDateTime;",
            aggregate = "Lxyz/rtrvr/pillo/ui/report/tracker/components/aggregate/", models = "Lxyz/rtrvr/pillo/models/tracker/weight/",
            weight = "Lxyz/rtrvr/pillo/utils/WeightUtil$Weight;";
        require(classes, FILTER + "TakeLastOption;", "<init>", "V", "I", text);
        require(classes, FILTER + "ChooseTakeLastLayoutKt;", "rememberChooseTakeLastLayout$lambda$2$lambda$1", "Ljava/util/List;", "Landroid/content/Context;");
        require(classes, FILTER + "ChooseTakeLastLayoutKt;", "rememberChooseTakeLastLayout", PilloLocalBackupPatch.CONTROLLER, f1, f0, f1, composer, "I", "I");
        require(classes, FILTER + "FilterBtnKt;", "FilterBtn", "V", modifier, text, f0, composer, "I", "I");
        require(classes, FILTER + "TakeLastFilterBtnKt;", "TakeLastFilterBtn", "V", modifier, "Z", "I", f0, composer, "I", "I");
        require(classes, aggregate + "LatestValueDisplayKt;", "LatestValueDisplay", "V", modifier, text, text, text, composer, "I", "I");
        require(classes, aggregate + "AvgMinMaxRowKt;", "access$ValueDisplay", "V", modifier, text, text, text, composer, "I", "I");
        require(classes, models + "WeightRecordDataWithTime;", "getWeight", weight);
        require(classes, models + "WeightRecordDataWithTime;", "getTime", time);
        require(classes, weight, "changeUnit", weight, models + "WeightUnit;");
        require(classes, weight, "getValueWithPrecision", "F", "I");
        require(classes, time, "now", time);
        require(classes, time, "minusDays", time, "J");
        for (String name : List.of("getYear", "getMonthValue", "getDayOfMonth")) require(classes, time, name, "I");
        for (String name : List.of("isBefore", "isAfter")) require(classes, time, name, "Z", "Lorg/threeten/bp/chrono/ChronoLocalDateTime;");
        require(classes, "Landroidx/compose/ui/platform/AndroidCompositionLocals_androidKt;", "getLocalContext", "Landroidx/compose/runtime/ProvidableCompositionLocal;");
        require(classes, composer, "consume", "Ljava/lang/Object;", "Landroidx/compose/runtime/CompositionLocal;");
        require(classes, "Lxyz/rtrvr/pillo/ui/compose/EffectsKt;", "rememberMutableStateOf", "Landroidx/compose/runtime/MutableState;", "Ljava/lang/Object;", composer, "I");
        Pillo627.requireField(classes, modifier + "->Companion:Landroidx/compose/ui/Modifier$Companion;", true);
        Pillo627.requireField(classes, "Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;", true);
        require(classes, "Landroidx/compose/foundation/layout/PaddingKt;", "PaddingValues-YgX7TsA$default", "Landroidx/compose/foundation/layout/PaddingValues;",
            "F", "F", "I", "Ljava/lang/Object;");
        require(classes, "Landroidx/compose/foundation/ClickableKt;", "clickable-XHw0xAI$default", modifier, modifier, "Z", text,
            "Landroidx/compose/ui/semantics/Role;", f0, "I", "Ljava/lang/Object;");
        require(classes, "Lxyz/rtrvr/pillo/ui/components/row/DividedRowKt;", "DividedRow-Ou1YvPQ", "V", modifier, "F", "J",
            "Landroidx/compose/foundation/layout/PaddingValues;", "Lkotlin/jvm/functions/Function2;", composer, "I", "I");
    }
    private static void require(List<? extends ClassDef> classes, String owner, String name, String result, String... parameters) {
        PilloWeightImportPatch.requireMethod(classes, owner, name, result, parameters);
    }
    static void defaultAll(MutableMethod method) {
        var instructions = PilloHybridNotificationPatch.instructions(method);
        int matches = 0;
        for (int i = 0; i < instructions.size() - 1; i++) {
            var instruction = instructions.get(i);
            if (instruction instanceof NarrowLiteralInstruction
                && ((NarrowLiteralInstruction) instruction).getNarrowLiteral() == 5
                && PilloHybridNotificationPatch.calls(instructions.get(i + 1), "Ljava/lang/Integer;", "valueOf", "Ljava/lang/Integer;", "I")) {
                method.getImplementation().replaceInstruction(i, new BuilderInstruction31i(Opcode.CONST,
                    ((OneRegisterInstruction) instruction).getRegisterA(), Integer.MAX_VALUE));
                matches++;
            }
        }
        if (matches != 1) throw new IllegalStateException("Weight default filter changed or already patched");
    }
    static void redirect(MutableMethod method, String owner, String name, String replacement) {
        var instructions = PilloHybridNotificationPatch.instructions(method);
        int matches = 0;
        for (int i = 0; i < instructions.size(); i++) {
            var instruction = instructions.get(i);
            if (!(instruction instanceof ReferenceInstruction)) continue;
            var reference = ((ReferenceInstruction) instruction).getReference();
            if (!(reference instanceof MethodReference)) continue;
            var target = (MethodReference) reference;
            if (!target.getDefiningClass().equals(owner) || !target.getName().equals(name)) continue;
            List<String> parameters = new ArrayList<>();
            if (instruction.getOpcode() == Opcode.INVOKE_VIRTUAL) parameters.add("Ljava/lang/Object;");
            target.getParameterTypes().forEach(t -> parameters.add(t.toString().startsWith("L")
                && !t.toString().equals("Ljava/lang/String;") && !t.toString().equals("Ljava/util/List;") ? "Ljava/lang/Object;" : t.toString()));
            String result = replacement.equals("rememberFilter") ? "Ljava/lang/Object;" : target.getReturnType();
            var redirected = new ImmutableMethodReference(EXT, replacement, parameters, result);
            if (instruction instanceof RegisterRangeInstruction) {
                var call = (RegisterRangeInstruction) instruction;
                method.getImplementation().replaceInstruction(i, new BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE,
                    call.getStartRegister(), call.getRegisterCount(), redirected));
            } else {
                var call = (FiveRegisterInstruction) instruction;
                method.getImplementation().replaceInstruction(i, new BuilderInstruction35c(Opcode.INVOKE_STATIC,
                    call.getRegisterCount(), call.getRegisterC(), call.getRegisterD(), call.getRegisterE(), call.getRegisterF(), call.getRegisterG(), redirected));
            }
            // The native controller is returned as Object by the reflection-based extension.
            if (replacement.equals("rememberFilter")) {
                int register = ((OneRegisterInstruction) instructions.get(i + 1)).getRegisterA();
                method.getImplementation().addInstruction(i + 2, new BuilderInstruction21c(Opcode.CHECK_CAST, register,
                    new com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference(target.getReturnType())));
            }
            matches++;
        }
        if (matches != 1) throw new IllegalStateException("Missing or ambiguous weight hook: " + owner + "->" + name);
    }
}
