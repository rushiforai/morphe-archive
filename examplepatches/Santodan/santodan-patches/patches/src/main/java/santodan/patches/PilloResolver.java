package santodan.patches;

import app.morphe.patcher.patch.BytecodePatchContext;
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference;
import java.util.*;
import java.util.function.Predicate;

/**
 * Resolves the reviewed 0.6.27 contracts on an unknown Pillo release for the "any version" patches.
 *
 * <p>Nothing here reads the app version. R8 names are found by matching the native 0.6.27 descriptors against
 * methods whose app/framework parts are not obfuscated ({@link #bind}), or from the shape, constants and call
 * sites described next to each rule. Every rule must have exactly one answer and may not contradict an earlier
 * one; otherwise resolution throws before any app method is changed.
 */
final class PilloResolver {
    static final String ROOT = Pillo627.ROOT;
    private static final String UI = ROOT + "ui/", READING = ROOT + "ui/tracker/reading/";
    private static final String F0 = "Lkotlin/jvm/functions/Function0;", F1 = "Lkotlin/jvm/functions/Function1;",
        F2 = "Lkotlin/jvm/functions/Function2;",
        STRING = "Ljava/lang/String;", OBJECT = "Ljava/lang/Object;", LIST = "Ljava/util/List;",
        CONTINUATION = "Lkotlin/coroutines/Continuation;", CONTEXT = "Landroid/content/Context;";
    static final String LOCALS = "Landroidx/compose/ui/platform/AndroidCompositionLocals_androidKt;";
    /** Matches any reference type; for parameters no contract or runtime lookup needs. */
    private static final String ANY = "L*;";

    enum Feature {
        NOTIFICATIONS(null, null),
        BACKUP("pillobackup/", "pillobackup/"),
        IMPORT("pilloweight/", "pilloweight/"),
        EXPORT("weightexport/", "weightexport/"),
        SUMMARY("pillosummary/", "pillosummary/PilloWeightSummary"),
        PROGRESS("pillosummary/", "pillosummary/PilloProgressWeight"),
        PREMIUM(null, null);
        /** Runtime holder of the resolved names, and the prefix of the hooks this feature installs. */
        final String names, hooks;
        Feature(String names, String hooks) {
            this.names = names == null ? null : "Lsoftware/santodan/extension/" + names + "NativeNames;";
            this.hooks = hooks == null ? null : "Lsoftware/santodan/extension/" + hooks;
        }
    }

    /** 0.6.27 names to the input's names. Member keys are {@code owner;->method(} or {@code owner;->field:}. */
    static final class Table {
        final Map<String, String> types = new TreeMap<>(), members = new TreeMap<>(), facts = new TreeMap<>();
        /** Exact input descriptor of a hooked method, by member key; lambda classes also carry a bridge. */
        final Map<String, String> targets = new TreeMap<>();
        private final PilloResolver resolver;
        private Table(PilloResolver resolver) { this.resolver = resolver; }

        /** Translate a 0.6.27 type or member descriptor. An R8 name without a rule is an error, never a guess. */
        String translate(String descriptor) {
            int arrow = descriptor.indexOf("->");
            if (arrow < 0) return translateTypes(descriptor);
            int end = arrow + 2;
            while (end < descriptor.length() && "(:".indexOf(descriptor.charAt(end)) < 0) end++;
            if (end == descriptor.length()) throw missing("Unsupported descriptor " + descriptor);
            String key = descriptor.substring(0, end + 1), actual = members.get(key), name = descriptor.substring(arrow + 2, end);
            if (actual == null) {
                if (name.matches("[a-z][a-z0-9]{0,2}") || name.contains("$lambda$")) throw missing("No rule for " + key);
                actual = translateTypes(descriptor.substring(0, arrow)) + descriptor.substring(arrow, end + 1);
            }
            return actual + translateTypes(descriptor.substring(end + 1));
        }
        private String translateTypes(String text) {
            var matcher = TYPES.matcher(text);
            StringBuilder out = new StringBuilder();
            while (matcher.find()) matcher.appendReplacement(out, java.util.regex.Matcher.quoteReplacement(type(matcher.group())));
            return matcher.appendTail(out).toString();
        }
        private String type(String nativeType) {
            String actual = types.get(nativeType);
            if (actual != null) return actual;
            if (nativeType.startsWith(ROOT)) return resolver.app(nativeType);
            if (obfuscated(nativeType)) throw missing("No rule for " + nativeType);
            return nativeType;
        }
        /** The runtime's {@code key=value} table: dotted 0.6.27 names, owner.member names and # facts. */
        String runtime() {
            StringBuilder out = new StringBuilder();
            types.forEach((key, value) -> out.append(dotted(key)).append('=').append(dotted(value)).append('\n'));
            members.forEach((key, value) -> out.append(dotted(key.substring(0, key.indexOf("->")))).append('.')
                .append(key, key.indexOf("->") + 2, key.length() - 1).append('=')
                .append(value, value.indexOf("->") + 2, value.length() - 1).append('\n'));
            facts.forEach((key, value) -> out.append('#').append(key).append('=').append(value).append('\n'));
            return out.toString();
        }
    }

    private static final java.util.regex.Pattern TYPES = java.util.regex.Pattern.compile("L[A-Za-z0-9_$/-]+;");
    static boolean obfuscated(String type) { return type.matches("L[a-z0-9/]+;"); }
    private static String dotted(String type) { return type.substring(1, type.length() - 1).replace('/', '.'); }
    static IllegalStateException missing(String reason) {
        return new IllegalStateException("Unsupported Pillo release for the any-version patch: " + reason
            + ". Nothing was changed; use an original app and select only one variant of each Pillo patch.");
    }

    private final List<? extends ClassDef> classes;
    private final Map<String, ClassDef> byType = new HashMap<>();
    private final Map<String, List<String>> bySimpleName = new HashMap<>();
    private final Table table = new Table(this);

    private PilloResolver(List<? extends ClassDef> classes) {
        this.classes = classes;
        for (ClassDef c : classes) {
            if (byType.put(c.getType(), c) != null) throw missing("Duplicate class " + c.getType());
            if (c.getType().startsWith(ROOT)) bySimpleName.computeIfAbsent(simple(c.getType()), k -> new ArrayList<>()).add(c.getType());
        }
    }

    /** Releases with readable Compose names (0.6.20 and older) use the separate legacy hooks and runtime. */
    static boolean legacy(List<? extends ClassDef> classes) {
        return classes.stream().anyMatch(c -> c.getType().equals("Landroidx/compose/runtime/Composer;"));
    }

    static Table resolve(List<? extends ClassDef> classes, Feature feature) {
        PilloResolver r = new PilloResolver(classes);
        switch (feature) {
            case NOTIFICATIONS: r.notifications(); break;
            case BACKUP: r.backup(); break;
            case IMPORT: r.weightImport(); break;
            case EXPORT: r.weightExport(); break;
            case SUMMARY: r.summary(); break;
            case PROGRESS: r.progress(); break;
            case PREMIUM: r.premium(); break;
        }
        return r.table;
    }

    /** The regular patch and its any-version sibling install the same hooks; only one may be applied. */
    static void rejectInstalled(List<? extends ClassDef> classes, Feature feature) {
        if (feature.hooks == null) return; // The alarm and premium validators reject already-patched methods.
        for (ClassDef c : classes) if (c.getType().startsWith(ROOT)) for (Method m : c.getMethods())
            if (m.getImplementation() != null) for (Instruction i : m.getImplementation().getInstructions())
                if (i instanceof ReferenceInstruction && ((ReferenceInstruction) i).getReference() instanceof MethodReference
                    && ((MethodReference) ((ReferenceInstruction) i).getReference()).getDefiningClass().startsWith(feature.hooks))
                    throw missing("This feature is already installed in " + m);
    }

    /** Store the resolved names in the merged runtime; Summary and Progress share one holder. */
    static void writeNames(BytecodePatchContext context, Feature feature, Table table) {
        if (feature.names == null) return;
        writeNames(context.mutableClassDefBy(feature.names).getMethods(), table);
    }
    static void writeNames(Collection<MutableMethod> holder, Table table) {
        var methods = holder.stream().filter(m -> m.getName().equals("table")).collect(java.util.stream.Collectors.toList());
        if (methods.size() != 1) throw missing("The runtime name table is missing");
        var ins = PilloHybridNotificationPatch.instructions(methods.get(0));
        if (ins.size() != 2 || ins.get(0).getOpcode() != Opcode.CONST_STRING || ins.get(1).getOpcode() != Opcode.RETURN_OBJECT)
            throw missing("The runtime name table changed");
        Map<String, String> lines = new TreeMap<>();
        String previous = ((StringReference) ((ReferenceInstruction) ins.get(0)).getReference()).getString();
        for (String line : (previous + table.runtime()).split("\n")) {
            String key = line.substring(0, line.indexOf('=')), value = line.substring(line.indexOf('=') + 1);
            String old = lines.put(key, value);
            if (old != null && !old.equals(value)) throw missing("Contradicting runtime names for " + key);
        }
        StringBuilder text = new StringBuilder();
        lines.forEach((key, value) -> text.append(key).append('=').append(value).append('\n'));
        methods.get(0).getImplementation().replaceInstruction(0, new BuilderInstruction21c(Opcode.CONST_STRING,
            ((OneRegisterInstruction) ins.get(0)).getRegisterA(), new ImmutableStringReference(text.toString())));
    }

    // ---- features ----

    private void premium() {
        String owner = PilloPremiumPatch.OWNER;
        String launchShape = "(Ljw/f0;Lkotlin/coroutines/CoroutineContext;Ljw/h0;" + F2 + "I)Ljw/j2;";
        String prefs = ROOT + "data/persistence/preferences/Preferences;";
        Method callback = bindNamed(owner + "->" + PilloPremiumPatch.PROFILE_CALLBACK + "(" + owner + "ZZ)Lkotlin/Unit;",
            m -> calls(m, ref -> ref.toString().equals(prefs + "->setWatchNotificationEnabled(Z)V")) == 1);
        var unit = unique("profile callback Unit constant", PilloHybridNotificationPatch.instructions(callback),
            i -> i.getOpcode() == Opcode.SGET_OBJECT && i instanceof ReferenceInstruction
                && ((ReferenceInstruction) i).getReference() instanceof FieldReference
                && ((FieldReference) ((ReferenceInstruction) i).getReference()).getDefiningClass().equals("Lkotlin/Unit;")
                && ((FieldReference) ((ReferenceInstruction) i).getReference()).getType().equals("Lkotlin/Unit;"));
        var unitField = (FieldReference) ((ReferenceInstruction) unit).getReference();
        put(table.members, "Lkotlin/Unit;->a:", "Lkotlin/Unit;->" + unitField.getName() + ":");
        for (String name : PilloPremiumPatch.SETTERS) {
            Method setter = bind(owner + "->" + name + "(Z)Ljw/q1;");
            bindCall("Ljw/j0;->v(", launchShape, premiumCall(setter, Opcode.INVOKE_STATIC, launchShape));

            String coroutine = owner.substring(0, owner.length() - 1) + "$" + name + "$1;";
            Method body = bind(coroutine + "->invokeSuspend(" + OBJECT + ")" + OBJECT);
            String emitShape = "(" + OBJECT + ")V";
            bindCall("Lmw/q2;->k(", emitShape, premiumCall(body, Opcode.INVOKE_VIRTUAL, emitShape));
        }
        for (String type : table.types.values())
            if (!byType.containsKey(type)) throw missing("Missing subscription type " + type);
    }

    private MethodReference premiumCall(Method method, Opcode opcode, String shape) {
        List<MethodReference> matches = new ArrayList<>();
        for (Instruction instruction : PilloHybridNotificationPatch.instructions(method)) {
            MethodReference ref = call(instruction);
            if ((instruction.getOpcode() == opcode
                || (opcode == Opcode.INVOKE_VIRTUAL && instruction.getOpcode() == Opcode.INVOKE_INTERFACE))
                && ref != null && matches(shape, ref, new HashMap<>())) matches.add(ref);
        }
        if (matches.size() != 1) throw missing("Expected one subscription call in " + method + "; found " + matches.size());
        return matches.get(0);
    }

    private void bindCall(String key, String shape, MethodReference ref) {
        put(table.types, key.substring(0, key.indexOf("->")), ref.getDefiningClass());
        put(table.members, key, ref.getDefiningClass() + "->" + ref.getName() + "(");
        commit(shape, ref);
        unique(key, methods(ref.getDefiningClass()), method -> method.equals(ref));
    }

    private void notifications() {
        String process = UI + "alarm/process/";
        bind(process + "StartAlarmProcess;->invoke(" + CONTEXT + STRING + ROOT + "models/alarm/Alarm;" + STRING + CONTINUATION + ")" + OBJECT);
        bind(process + "StartFullScreenAlarmProcess;->invoke(" + CONTEXT + STRING + "Z" + LIST + LIST + STRING
            + ROOT + "data/alarm/interrupt/InterruptMethod;" + CONTINUATION + ")" + OBJECT);
        bind(process + "StartLightReminderNotificationAlarmProcess;->invoke(" + CONTEXT + LIST + LIST + ")V");
    }

    private void backup() {
        bind("Landroidx/room/RoomDatabase;->getOpenHelper()Llb/f;");
        bind("Llb/f;->getWritableDatabase()Llb/a;");
        Method menu = bind(Pillo627.MENU + "->rememberChooseRestoreDataOption(" + F0 + F0 + "Lg3/q;I)" + Pillo627.CONTROLLER);
        if (!nullChecked(menu).equals(Map.of("onClickRestoreViaMedisafe", 0, "onClickRestoreViaPilloAccount", 1)))
            throw missing("Onboarding restore callbacks changed");
        // Several settings lambdas may share the shape; only the backup row opens the backup screen.
        bindNamed(Pillo627.SETTINGS + "->" + Pillo627.SETTINGS_ACTION + "(" + F0 + CONTEXT + "Landroidx/activity/ComponentActivity;" + F0 + ")Lkotlin/Unit;",
            m -> references(m, app(PilloLocalBackupPatch.ACTIVITY)));
        singleton("Lkotlin/Unit;", "a");
        schema();
        runtimeClasses("ui/compose/BottomSheetController;", "ui/settings/components/SettingsOtherEntriesKt;",
            "data/persistence/backup/PilloDatabaseBackUpHelper;", "data/persistence/database/AppDatabase;");
    }

    private void weightImport() {
        layout();
        reflective("ButtonM", bind(UI + "components/buttons/ButtonsKt;->ButtonM-jB83MbM(Ls3/s;Z" + STRING + "JJ" + F0 + "Lg3/q;II)V"), false);
        buttonColors();
        hook(UI + "tracker/common/record/layout/weight/TrackerRecordLogLayoutWeightKt;", "LogWeightLayout_Uww_Ezs$lambda$1",
            PilloWeightImportPatch.BOTTOM + "->LoggingBottomBar(Ls3/s;" + F0 + F0 + "ZZ" + STRING + "Lg3/q;II)V", false, m -> true);
        weightFlow();
        event();
        runtimeClasses("ui/tracker/common/components/LoggingBottomBarKt;", "ui/components/buttons/ButtonsKt;",
            "models/entities/tracker/type/weight/WeightTrackerRecord;", "models/entities/tracker/TrackerEvent;");
    }

    private void weightExport() {
        layout();
        // The only button of the reading list screen with this shape is its native "Log" button.
        hook(PilloWeightExportPatch.SCREEN_KT, PilloWeightExportPatch.CONTENT_LAMBDA, PilloWeightExportPatch.LOG_BUTTON, false, m -> true);
        weightFlow();
    }

    /** SpacedColumn names Modifier, Alignment.Horizontal and Composer. */
    private void layout() {
        reflective("SpacedColumn", bind(PilloWeightExportPatch.SPACED_COLUMN), false);
        singleton("Lkotlin/Unit;", "a");
        runtimeClasses("ui/components/layout/SpacedColumnKt;");
    }

    private void summary() {
        String components = UI + "report/tracker/components/", filter = components + "filter/", aggregate = components + "aggregate/";
        bind(filter + "FilterBtnKt;->FilterBtn(Ls3/s;" + STRING + F0 + "Lg3/q;II)V");
        compose();
        bindNamed(filter + "ChooseTakeLastLayoutKt;->rememberChooseTakeLastLayout$lambda$0$0(" + CONTEXT + ")" + LIST,
            m -> m.getName().startsWith("rememberChooseTakeLastLayout$lambda$"));
        bind(aggregate + "LatestValueDisplayKt;->LatestValueDisplay(Ls3/s;" + STRING + STRING + STRING + "Lg3/q;II)V");
        bind(components + "aggregate/AvgMinMaxRowKt;->ValueDisplay(Ls3/s;" + STRING + STRING + STRING + "Lg3/q;II)V");
        bind(UI + "components/row/DividedRowKt;->DividedRow-Ou1YvPQ(Ls3/s;FJLe2/i1;" + F2 + "Lg3/q;II)V");
        emptyModifier();
        // LocalDateTime.toString() must stay ISO: date, 'T', time.
        Method time = bind(ROOT + "models/tracker/weight/WeightRecordDataWithTime;->getTime()Lorg/threeten/bp/j;");
        Method iso = unique("ISO date-time text", methods(time.getReturnType()), m -> m.getName().equals("toString")
            && m.getParameterTypes().isEmpty() && literal(m, 'T') && references(m, "Ljava/lang/StringBuilder;"));
        if (!iso.getDefiningClass().startsWith("Lorg/threeten/bp/")) throw missing("Weight time type changed");

        // List.takeLast is the only collection helper of this shape that walks listIterator(size - n).
        hook(PilloWeightSummaryPatch.VM, "loadWeightRecordData", "Ljv/e;->s1(I" + LIST + ")" + LIST, true,
            m -> calls(m, r -> r.toString().equals(LIST + "->listIterator(I)Ljava/util/ListIterator;")) == 1);
        String content = PilloWeightSummaryPatch.CONTENT;
        hook(content, "WeightChartContent", filter + "ChooseTakeLastLayoutKt;->rememberChooseTakeLastLayout(" + F1 + F0 + F1 + "Lg3/q;II)" + Pillo627.CONTROLLER);
        hook(content, "WeightChartContent$lambda$7$0", filter + "TakeLastFilterBtnKt;->TakeLastFilterBtn(Ls3/s;ZI" + F0 + "Lg3/q;II)V");
        // The card renderer draws both the latest value and the average row; one bridge calls it.
        String latest = app(aggregate + "LatestValueDisplayKt;"), averages = app(aggregate + "AvgMinMaxRowKt;");
        String card = "(" + ROOT + "models/tracker/weight/WeightRecordDataWithTime;" + ROOT + "models/tracker/weight/WeightUnit;"
            + "Ljava/lang/Float;Ljava/lang/Float;Ljava/lang/Float;F" + ANY + "FFFZLg3/m3;Lg3/q;I)Lkotlin/Unit;";
        Method render = bindNamed(Pillo627.CARD + "->" + Pillo627.CARD_RENDER + card, m ->
            calls(m, r -> r.getDefiningClass().equals(latest) && r.getName().equals("LatestValueDisplay")) == 1
                && calls(m, r -> r.getDefiningClass().equals(averages) && r.getName().equals("AvgMinMaxRow")) == 1);
        bindNamed(Pillo627.CARD + "->a" + card, m -> !m.toString().equals(render.toString())
            && calls(m, r -> r.toString().equals(render.toString())) == 1);
        runtimeClasses("ui/report/tracker/components/filter/TakeLastOption;", "ui/report/tracker/components/filter/ChooseTakeLastLayoutKt;",
            "ui/report/tracker/components/filter/FilterBtnKt;", "ui/report/tracker/components/filter/TakeLastFilterBtnKt;",
            "ui/report/tracker/components/aggregate/LatestValueDisplayKt;", "ui/report/tracker/components/aggregate/AvgMinMaxRowKt;",
            "ui/tracker/common/components/weight/WeightLineChartKt;", "ui/components/row/DividedRowKt;", "ui/compose/ModifierExtensionKt;");
    }

    private void progress() {
        layout();
        compose();
        String impl = table.types.get("Lg3/v;");
        // startReplaceGroup(key) = start(key, null, GroupKind.Group = 0, null)
        member("Lg3/v;->d0(", unique("Composer.startReplaceGroup", methods(impl), m -> group(m, "[I]", 0)));
        // endReplaceGroup() = end(isNode = false)
        member("Lg3/v;->t(", unique("Composer.endReplaceGroup", methods(impl), m -> group(m, "[]", 0)));
        Method effect = unique("DisposableEffect", everyMethod(), m -> (m.getAccessFlags() & 8) != 0
            && matches("(" + OBJECT + F1 + "Lg3/q;)V", m, new HashMap<>()) && disposable(m) != null);
        put(table.types, "Lg3/q0;", effect.getDefiningClass());
        member("Lg3/q0;->c(", effect);
        put(table.types, "Lg3/n0;", disposable(effect));

        String vm = READING + "ViewTrackerReadingListViewModel;", metric = ROOT + "models/tracker/chart/TrackerMetricType;";
        bind(vm + "->access$get_selectedUserProfile$p(" + vm + ")Lmw/w1;");
        put(table.types, "Lmw/o2;", getValue("Lmw/w1;", "StateFlow"));
        // collectAsState and collectAsStateWithLifecycle share a signature; only the latter reads the lifecycle.
        Method collect = unique("collectAsStateWithLifecycle", everyMethod(), m -> (m.getAccessFlags() & 8) != 0
            && matches("(Lmw/o2;Lg3/q;I)Lg3/n1;", m, new HashMap<>()) && calls(m, r -> r.getReturnType().startsWith("Landroidx/lifecycle/")) > 0);
        put(table.types, "Lkotlin/comparisons/ComparisonsKt;", collect.getDefiningClass());
        member("Lkotlin/comparisons/ComparisonsKt;->t(", collect);
        bind(vm + "->initialize(Landroidx/activity/ComponentActivity;" + STRING + metric + ")Ljw/q1;");
        member("Ljw/q1;->b(", unique("Job.cancel", methods(table.types.get("Ljw/q1;")), m ->
            matches("(Ljava/util/concurrent/CancellationException;)V", m, new HashMap<>())));

        bindNamed(PilloWeightExportPatch.SCREEN_KT + "->ViewTrackerReadingListContent$lambda$4$0$1$0(" + READING
            + "ViewTrackerReadingListState;Lg3/l1;" + F2 + F1 + "Lg2/u;)Lkotlin/Unit;", m -> m.getName().contains("$lambda$"));
        put(table.types, "Lg3/u1;", uniqueClass("MutableIntState implementation", c -> (c.getAccessFlags() & 0x200) == 0
            && c.getInterfaces().contains(table.types.get("Lg3/l1;")) && constructor(c, "(I)V") != null));
        viewModel();
        // SpacedColumn already fixed Alignment.Horizontal, so a LazyRow cannot match.
        hook(Pillo627.PROGRESS_SCREEN, Pillo627.PROGRESS_CONTENT,
            "Lz0/l;->c(Ls3/s;Lg2/c0;Le2/i1;Le2/k;Ls3/d;La2/h2;ZLy1/b1;" + F1 + "Lg3/q;II)V");
        runtimeClasses("models/tracker/chart/TrackerMetricType;", "models/entities/tracker/TrackerType;",
            "ui/tracker/reading/ViewTrackerReadingListViewModel;", "ui/tracker/reading/ViewTrackerReadingListState;",
            "ui/tracker/reading/ViewTrakcerReadingListScreenKt;", "ui/tracker/log/edit/EditLoggedTrackerEventActivity;");
    }

    /**
     * The runtimes look methods up reflectively by name and argument count, then (when {@code typed}) by argument
     * type, preferring fewer Object parameters. R8 reuses names, so no other overload may win that lookup.
     */
    private void reflective(String key, MethodReference method, boolean typed) {
        for (Method other : methods(method.getDefiningClass())) {
            if (!other.getName().equals(method.getName()) || other.toString().equals(method.toString())
                || other.getParameterTypes().size() != method.getParameterTypes().size()) continue;
            boolean accepts = true;
            long objects = 0, wanted = 0;
            for (int i = 0; typed && i < other.getParameterTypes().size(); i++) {
                String argument = method.getParameterTypes().get(i).toString(), parameter = other.getParameterTypes().get(i).toString();
                if (parameter.equals(OBJECT)) objects++;
                if (argument.equals(OBJECT)) wanted++;
                accepts &= parameter.equals(OBJECT) || parameter.equals(argument) || parents(argument).contains(parameter);
            }
            if (accepts && objects <= wanted) throw missing("Ambiguous runtime call " + key + ": " + other);
        }
    }
    private Set<String> parents(String type) {
        Set<String> result = new HashSet<>();
        Deque<String> pending = new ArrayDeque<>(List.of(type));
        while (!pending.isEmpty()) {
            ClassDef c = byType.get(pending.pop());
            if (c == null || !result.add(c.getType())) continue;
            if (c.getSuperclass() != null) pending.add(c.getSuperclass());
            pending.addAll(c.getInterfaces());
        }
        return result;
    }

    // ---- shared rules ----

    /** ComposerImpl, State, MutableState, LocalContext and Unit; Composer and Modifier are already bound. */
    private void compose() {
        singleton("Lkotlin/Unit;", "a");
        String composer = table.types.get("Lg3/q;");
        String impl = uniqueClass("ComposerImpl", c -> (c.getAccessFlags() & 0x200) == 0 && c.getInterfaces().contains(composer));
        put(table.types, "Lg3/v;", impl);
        bind(UI + "compose/EffectsKt;->rememberMutableStateOf(" + OBJECT + "Lg3/q;I)Lg3/n1;");
        put(table.types, "Lg3/m3;", getValue("Lg3/n1;", "State"));
        // composer.consume(LocalContext), as compiled at the app's own call sites: the result is cast to Context.
        Set<String> fields = new TreeSet<>(), consumers = new TreeSet<>();
        for (ClassDef c : classes) if (c.getType().startsWith(ROOT)) for (Method m : c.getMethods()) {
            List<Instruction> ins = PilloHybridNotificationPatch.instructions(m);
            for (int i = 1; i + 2 < ins.size(); i++) {
                if (ins.get(i + 2).getOpcode() != Opcode.CHECK_CAST || !reference(ins.get(i + 2)).equals(CONTEXT)
                    || ins.get(i + 1).getOpcode() != Opcode.MOVE_RESULT_OBJECT || !(call(ins.get(i)) instanceof MethodReference)) continue;
                MethodReference call = call(ins.get(i));
                if (!call.getDefiningClass().equals(impl) && !call.getDefiningClass().equals(composer)) continue;
                if (call.getParameterTypes().size() != 1 || !call.getReturnType().equals(OBJECT)) continue;
                for (int j = i - 1; j >= Math.max(0, i - 4); j--) if (ins.get(j).getOpcode() == Opcode.SGET_OBJECT) {
                    String field = reference(ins.get(j));
                    if (field.startsWith(LOCALS)) { fields.add(field); consumers.add(call.getName() + "(" + call.getParameterTypes().get(0)); }
                    break;
                }
            }
        }
        if (fields.size() != 1 || consumers.size() != 1) throw missing("Expected one LocalContext read; found " + fields + " " + consumers);
        String field = fields.iterator().next(), consumer = consumers.iterator().next();
        put(table.members, LOCALS + "->b:", field.substring(0, field.indexOf(':') + 1));
        put(table.types, "Lg3/n3;", field.substring(field.indexOf(':') + 1));
        member("Lg3/v;->k(", unique("Composer.consume", methods(impl), m -> m.toString().equals(impl + "->" + consumer + ")" + OBJECT)));
        put(table.types, "Lg3/i2;", consumer.substring(consumer.indexOf('(') + 1));
        runtimeClasses("ui/compose/EffectsKt;");
    }

    /** Modifier.Companion: the self-typed singleton whose text is exactly "Modifier". */
    private void emptyModifier() {
        String type = uniqueClass("Modifier.Companion", c -> c.getInterfaces().contains(table.types.get("Ls3/s;"))
            && methods(c).stream().anyMatch(m -> m.getName().equals("toString") && strings(m).equals(List.of("Modifier"))));
        put(table.types, "Ls3/p;", type);
        singleton("Ls3/p;", "a");
    }

    /** ButtonProps' own defaults: INSTANCE of the lambda used when `color` / `contentColor` is omitted. */
    private void buttonColors() {
        String props = app(UI + "components/buttons/ButtonProps;");
        Method main = unique("ButtonProps constructor", methods(props), m -> m.getName().equals("<init>")
            && nullChecked(m).keySet().containsAll(List.of("color", "contentColor")));
        List<String> parameters = parameters(main), defaulted = new ArrayList<>(parameters);
        defaulted.addAll(List.of("I", "Lkotlin/jvm/internal/DefaultConstructorMarker;"));
        Method defaults = unique("ButtonProps default constructor", methods(props), m -> m.getName().equals("<init>") && parameters(m).equals(defaulted));
        List<Instruction> ins = PilloHybridNotificationPatch.instructions(defaults);
        for (var entry : Map.of("color", "2", "contentColor", "3").entrySet()) {
            int bit = 1 << nullChecked(main).get(entry.getKey());
            Set<String> found = new TreeSet<>();
            for (int i = 0; i + 2 < ins.size(); i++) {
                Opcode op = ins.get(i).getOpcode();
                if ((op == Opcode.AND_INT_LIT8 || op == Opcode.AND_INT_LIT16) && ((NarrowLiteralInstruction) ins.get(i)).getNarrowLiteral() == bit
                    && ins.get(i + 1).getOpcode() == Opcode.IF_EQZ && ins.get(i + 2).getOpcode() == Opcode.SGET_OBJECT) found.add(reference(ins.get(i + 2)));
            }
            if (found.size() != 1) throw missing("ButtonProps default " + entry.getKey());
            String field = found.iterator().next(), owner = field.substring(0, field.indexOf("->"));
            if (!field.equals(owner + "->INSTANCE:" + owner)) throw missing("ButtonProps default " + field);
            put(table.types, UI + "components/buttons/ButtonProps$" + entry.getValue() + ";", owner);
        }
        for (String provider : List.of("2", "3")) bind(UI + "components/buttons/ButtonProps$" + provider + ";->invoke-WaAFU9c(Lg3/q;I)J");
    }

    /** Repository flow, its one-shot read on Dispatchers.IO, and the coroutine singletons the runtime needs. */
    private void weightFlow() {
        bind(ROOT + "data/repository/tracker/TrackerEventRepository;->findTrackedEventsByUserProfileIdAndTrackerType("
            + STRING + ROOT + "models/entities/tracker/TrackerType;)Lmw/l;");
        String helper = ROOT + "shared/coroutine/FlowExtensionsKt;";
        String read = "(Lmw/l;" + CONTINUATION + ")" + OBJECT;
        List<Method> native_ = new ArrayList<>();
        for (String type : bySimpleName.getOrDefault(simple(helper), List.of())) for (Method m : methods(type))
            if (m.getName().equals("firstOnIO") && (m.getAccessFlags() & 8) != 0 && matches(read, m, new HashMap<>())) native_.add(m);
        if (native_.size() > 1) throw missing("Ambiguous firstOnIO");
        Method first; String flowOn = "", io = "";
        if (native_.size() == 1) first = native_.get(0);
        else {
            // The helper was flow.flowOn(Dispatchers.IO).first(): the two operators keep their error texts.
            first = unique("Flow.first", everyMethod(), m -> (m.getAccessFlags() & 8) != 0 && matches(read, m, new HashMap<>())
                && strings(m).contains("Expected at least one element"));
            Method on = unique("Flow.flowOn", everyMethod(), m -> (m.getAccessFlags() & 8) != 0
                && matches("(Lmw/l;Lkotlin/coroutines/CoroutineContext;)Lmw/l;", m, new HashMap<>())
                && strings(m).contains("Flow context cannot contain job in it. Had "));
            // DefaultIoScheduler, not UnlimitedIoScheduler: only the former is an Executor.
            String scheduler = uniqueClass("Dispatchers.IO", c -> c.getInterfaces().contains("Ljava/util/concurrent/Executor;")
                && methods(c).stream().anyMatch(m -> m.getName().equals("toString") && strings(m).equals(List.of("Dispatchers.IO"))));
            reflective("Flow.flowOn", on, true);
            flowOn = dotted(on.getDefiningClass()) + "#" + on.getName();
            io = dotted(scheduler) + "#" + self(scheduler);
        }
        reflective("Flow.first", first, true);
        table.facts.put("flow.first", dotted(first.getDefiningClass()) + "#" + first.getName());
        table.facts.put("flow.flowOn", flowOn);
        table.facts.put("flow.io", io);

        member("Lkotlin/ResultKt;->b(", unique("ResultKt.throwOnFailure", methods("Lkotlin/ResultKt;"), m -> matches("(" + OBJECT + ")V", m, new HashMap<>())));
        singleton("Lkotlin/coroutines/EmptyCoroutineContext;", "a");
        String singletons = "Lkotlin/coroutines/intrinsics/CoroutineSingletons;";
        List<Instruction> ins = PilloHybridNotificationPatch.instructions(unique("CoroutineSingletons", methods(singletons), m -> m.getName().equals("<clinit>")));
        String suspended = null, name = null;
        for (Instruction i : ins) {
            if (i.getOpcode() == Opcode.CONST_STRING) name = reference(i);
            else if (i.getOpcode() == Opcode.SPUT_OBJECT && "COROUTINE_SUSPENDED".equals(name) && suspended == null) suspended = reference(i);
        }
        if (suspended == null || !suspended.endsWith(":" + singletons)) throw missing("COROUTINE_SUSPENDED");
        put(table.members, singletons + "->a:", suspended.substring(0, suspended.indexOf(':') + 1));
        runtimeClasses("data/persistence/database/AppDatabaseManager;", "models/entities/tracker/TrackerType;");
    }

    /** Constructor positions of the values the importer sets; everything else must be a nullable reference. */
    private void event() {
        String type = app(PilloWeightImportPatch.EVENT);
        Method main = unique("TrackerEvent constructor", methods(type), m -> m.getName().equals("<init>")
            // The default-argument and deserialization constructors are synthetic.
            && (m.getAccessFlags() & 0x1001) == 1 && !m.getParameterTypes().isEmpty());
        List<String> parameters = parameters(main);
        Map<Integer, Integer> registers = registers(main);
        Map<String, Integer> fields = new HashMap<>();
        copies(main, (instruction, source) -> {
            if (!instruction.getOpcode().name().startsWith("IPUT")) return;
            Integer parameter = registers.get(source.apply(((TwoRegisterInstruction) instruction).getRegisterA()));
            FieldReference field = (FieldReference) ((ReferenceInstruction) instruction).getReference();
            if (parameter != null) fields.put(field.getName(), parameter);
        });
        Map<String, String> required = new LinkedHashMap<>();
        required.put("trackerEventId", "J");
        required.put("userProfileId", STRING);
        required.put("trackerType", app(ROOT + "models/entities/tracker/TrackerType;"));
        required.put("isSkipped", "Z");
        required.put("recordedAtEpochSec", "Ljava/lang/Long;");
        required.put("weightRecord", app(ROOT + "models/entities/tracker/type/weight/WeightTrackerRecord;"));
        Set<Integer> used = new HashSet<>();
        for (var entry : required.entrySet()) {
            Integer index = fields.get(entry.getKey());
            if (index == null || !used.add(index) || !parameters.get(index).equals(entry.getValue())) throw missing("TrackerEvent " + entry.getKey());
            table.facts.put("event." + entry.getKey(), String.valueOf(index));
        }
        Collection<Integer> nonNull = nullChecked(main).values();
        for (int i = 0; i < parameters.size(); i++)
            if (!used.contains(i) && (parameters.get(i).length() == 1 || nonNull.contains(i))) throw missing("TrackerEvent requires a new value at " + i);
        table.facts.put("event.count", String.valueOf(parameters.size()));
    }

    /** Room identity and version from the generated open delegate; the migration chain from the native getters. */
    private void schema() {
        String database = app(ROOT + "data/persistence/database/AppDatabase;"), generated = database.substring(0, database.length() - 1) + "_Impl";
        Set<String> found = new TreeSet<>();
        for (ClassDef c : classes) if (c.getType().startsWith(generated)) for (Method m : c.getMethods()) {
            Map<Integer, Object> constants = new HashMap<>();
            for (Instruction i : PilloHybridNotificationPatch.instructions(m)) {
                if (i instanceof NarrowLiteralInstruction && i instanceof OneRegisterInstruction && !(i instanceof TwoRegisterInstruction))
                    constants.put(((OneRegisterInstruction) i).getRegisterA(), ((NarrowLiteralInstruction) i).getNarrowLiteral());
                else if (i.getOpcode() == Opcode.CONST_STRING) constants.put(((OneRegisterInstruction) i).getRegisterA(), reference(i));
                else if (i.getOpcode() == Opcode.INVOKE_DIRECT && reference(i).endsWith("-><init>(I" + STRING + STRING + ")V")
                    && reference(i).startsWith("Landroidx/room/")) {
                    FiveRegisterInstruction call = (FiveRegisterInstruction) i;
                    found.add(constants.get(call.getRegisterD()) + " " + constants.get(call.getRegisterE()));
                }
            }
        }
        if (found.size() != 1 || !found.iterator().next().matches("\\d+ [0-9a-f]{32}")) throw missing("Room identity; found " + found);
        String[] identity = found.iterator().next().split(" ");
        int target = Integer.parseInt(identity[0]), from = target;
        Map<String, Method> getters = new HashMap<>();
        for (Method m : methods(database.substring(0, database.length() - 1) + "$Companion;"))
            if (m.getName().matches("getMIGRATION_\\d+_\\d+") && m.getParameterTypes().isEmpty() && migration(m.getReturnType())) getters.put(m.getName(), m);
        while (getters.containsKey("getMIGRATION_" + (from - 1) + "_" + from)) from--;
        if (getters.containsKey("getMIGRATION_" + target + "_" + (target + 1))) throw missing("Migrations continue past schema " + target);
        if (from == target) throw missing("No native migration to schema " + target);
        table.facts.put("schema.version", identity[0]);
        table.facts.put("schema.identity", identity[1]);
        table.facts.put("schema.from", String.valueOf(from));
    }
    private boolean migration(String type) {
        for (int depth = 0; type != null && depth < 4; depth++) {
            if (type.equals("Landroidx/room/migration/Migration;")) return true;
            type = byType.containsKey(type) ? byType.get(type).getSuperclass() : null;
        }
        return false;
    }

    /** ViewModelLazy(class, store, factory, extras), proven by how the reading activity builds its own. */
    private void viewModel() {
        String constructor = "(Lkotlin/reflect/KClass;" + F0 + F0 + F0 + ")V";
        put(table.types, "Landroidx/lifecycle/j1;", uniqueClass("ViewModelLazy",
            c -> c.getInterfaces().contains("Lkotlin/Lazy;") && constructor(c, constructor) != null));
        String activity = app(READING + "ViewTrackerReadingListActivity;"), prefix = activity.substring(0, activity.length() - 1);
        String owner = "Landroidx/activity/ComponentActivity;->", lambdas = "$special$$inlined$viewModels$default$";
        String factory = lambda(prefix, r -> r.toString().startsWith(owner + "getDefaultViewModelProviderFactory()"), "factory");
        String store = lambda(prefix, r -> r.toString().startsWith(owner + "getViewModelStore()"), "store");
        String extras = uniqueClass("viewModels extras", c -> c.getType().startsWith(prefix + lambdas)
            && constructor(c, "(" + F0 + "Landroidx/activity/ComponentActivity;)V") != null);
        put(table.types, READING + "ViewTrackerReadingListActivity" + lambdas + "1;", factory);
        put(table.types, READING + "ViewTrackerReadingListActivity" + lambdas + "2;", store);
        put(table.types, READING + "ViewTrackerReadingListActivity" + lambdas + "3;", extras);
        String lazy = table.types.get("Landroidx/lifecycle/j1;");
        List<List<String>> built = new ArrayList<>();
        for (Method m : methods(activity)) {
            if (!m.getName().equals("<init>")) continue;
            Map<Integer, String> created = new HashMap<>();
            for (Instruction i : PilloHybridNotificationPatch.instructions(m)) {
                if (i.getOpcode() == Opcode.NEW_INSTANCE) created.put(((OneRegisterInstruction) i).getRegisterA(), reference(i));
                else if (i.getOpcode() == Opcode.INVOKE_DIRECT && reference(i).equals(lazy + "-><init>" + constructor)) {
                    FiveRegisterInstruction call = (FiveRegisterInstruction) i;
                    built.add(Arrays.asList(created.get(call.getRegisterE()), created.get(call.getRegisterF()), created.get(call.getRegisterG())));
                }
            }
        }
        if (!built.equals(List.of(List.of(store, factory, extras)))) throw missing("Reading view-model construction changed");
    }
    private String lambda(String prefix, Predicate<MethodReference> target, String role) {
        return uniqueClass("viewModels " + role, c -> c.getType().startsWith(prefix + "$special$$inlined$viewModels$default$")
            && constructor(c, "(Landroidx/activity/ComponentActivity;)V") != null
            && methods(c).stream().anyMatch(m -> m.getName().equals("invoke") && calls(m, target) == 1));
    }

    /** The DisposableEffectResult held by the remembered effect this method creates, or null. */
    private String disposable(Method method) {
        String result = null;
        for (Instruction i : PilloHybridNotificationPatch.instructions(method)) {
            if (i.getOpcode() != Opcode.NEW_INSTANCE) continue;
            ClassDef effect = byType.get(reference(i));
            if (effect == null || constructor(effect, "(" + F1 + ")V") == null) return null;
            for (Field f : effect.getInstanceFields()) {
                ClassDef type = byType.get(f.getType());
                if (type == null || (type.getAccessFlags() & 0x200) == 0) continue;
                List<Method> declared = methods(type);
                if (declared.size() == 1 && declared.get(0).getName().equals("dispose") && matches("()V", declared.get(0), new HashMap<>())) {
                    if (result != null) return null;
                    result = f.getType();
                }
            }
        }
        return result;
    }

    /** Straight-line {@code this.start(key, null, 0, null)} for "[I]", or {@code this.end(false)} for "[]". */
    private static boolean group(Method m, String parameters, int constant) {
        if (!m.getReturnType().equals("V") || !m.getParameterTypes().toString().equals(parameters) || (m.getAccessFlags() & 8) != 0) return false;
        List<Instruction> ins = PilloHybridNotificationPatch.instructions(m);
        if (ins.size() < 3 || ins.get(ins.size() - 1).getOpcode() != Opcode.RETURN_VOID) return false;
        Set<Integer> zeros = new HashSet<>();
        for (Instruction i : ins.subList(0, ins.size() - 2)) {
            if (i.getOpcode() != Opcode.CONST_4 || ((NarrowLiteralInstruction) i).getNarrowLiteral() != constant) return false;
            zeros.add(((OneRegisterInstruction) i).getRegisterA());
        }
        Instruction last = ins.get(ins.size() - 2);
        MethodReference call = call(last);
        if (call == null || !(last instanceof FiveRegisterInstruction) || !call.getDefiningClass().equals(m.getDefiningClass()) || !call.getReturnType().equals("V")) return false;
        FiveRegisterInstruction r = (FiveRegisterInstruction) last;
        int registers = m.getImplementation().getRegisterCount();
        if (parameters.equals("[]")) return call.getParameterTypes().toString().equals("[Z]") && r.getRegisterC() == registers - 1 && zeros.contains(r.getRegisterD());
        return call.getParameterTypes().toString().equals("[I, Ljava/lang/Object;, Ljava/lang/Object;, I]") && r.getRegisterC() == registers - 2
            && r.getRegisterD() == registers - 1 && zeros.containsAll(List.of(r.getRegisterE(), r.getRegisterF(), r.getRegisterG()));
    }

    // ---- matching primitives ----

    /** App class at its 0.6.27 name, or the only app class with that simple name when it moved packages. */
    String app(String nativeType) {
        String known = table.types.get(nativeType);
        if (known != null) return known;
        if (byType.containsKey(nativeType)) return nativeType;
        List<String> moved = bySimpleName.getOrDefault(simple(nativeType), List.of());
        if (moved.size() != 1) throw missing("App class " + nativeType + (moved.isEmpty() ? " is gone" : " is ambiguous: " + moved));
        return moved.get(0);
    }
    private static String simple(String type) { return type.substring(type.lastIndexOf('/') + 1); }
    private void runtimeClasses(String... names) { for (String name : names) put(table.types, ROOT + name, app(ROOT + name)); }

    private void put(Map<String, String> map, String key, String value) {
        String old = map.put(key, value);
        if (old != null && !old.equals(value)) throw missing("Contradicting answers for " + key + ": " + old + " and " + value);
    }
    private void member(String key, Method method) {
        put(table.members, key, method.getDefiningClass() + "->" + method.getName() + "(");
        put(table.targets, key, method.toString());
        reflective(key, method, true);
    }

    /** Match native parameter and result types; R8 names (and moved app classes) bind in {@code trial}. */
    private boolean matches(String shape, MethodReference method, Map<String, String> trial) {
        List<String> expected = split(shape.substring(1, shape.indexOf(')')));
        if (expected.size() != method.getParameterTypes().size()) return false;
        for (int i = 0; i < expected.size(); i++) if (!matchesType(expected.get(i), method.getParameterTypes().get(i).toString(), trial)) return false;
        return matchesType(shape.substring(shape.indexOf(')') + 1), method.getReturnType(), trial);
    }
    private boolean matchesType(String expected, String actual, Map<String, String> trial) {
        if (expected.equals(ANY)) return actual.startsWith("L");
        boolean app = expected.startsWith(ROOT);
        if (!app && !obfuscated(expected)) return expected.equals(actual);
        String known = table.types.getOrDefault(expected, trial.get(expected));
        if (known != null) return known.equals(actual);
        if (app && byType.containsKey(expected)) return expected.equals(actual);
        if (!actual.startsWith("L") || app && !(actual.startsWith(ROOT) && simple(actual).equals(simple(expected)))) return false;
        trial.put(expected, actual);
        return true;
    }
    private static List<String> split(String types) {
        List<String> result = new ArrayList<>();
        for (int i = 0, start = 0; i < types.length(); i++) {
            if (types.charAt(i) == '[') continue;
            if (types.charAt(i) == 'L') i = types.indexOf(';', i);
            result.add(types.substring(start, i + 1));
            start = i + 1;
        }
        return result;
    }

    /** Bind a method that keeps its name on a known owner. */
    private Method bind(String descriptor) { return bind(descriptor, true, m -> true); }
    /** Bind a method whose name varies (Kotlin lambda numbering, R8 bridges) on a known owner. */
    private Method bindNamed(String descriptor, Predicate<Method> rule) { return bind(descriptor, false, rule); }
    private Method bind(String descriptor, boolean named, Predicate<Method> rule) {
        int arrow = descriptor.indexOf("->"), open = descriptor.indexOf('(');
        String nativeOwner = descriptor.substring(0, arrow), name = descriptor.substring(arrow + 2, open), shape = descriptor.substring(open);
        String owner = nativeOwner.startsWith(ROOT) ? app(nativeOwner) : table.types.getOrDefault(nativeOwner, nativeOwner);
        Method method = unique(descriptor, methods(owner), m -> (!named || m.getName().equals(name))
            && (m.getAccessFlags() & 0x40) == 0 && matches(shape, m, new HashMap<>()) && rule.test(m));
        commit(shape, method);
        if (!named) member(descriptor.substring(0, open + 1), method);
        return method;
    }
    private void commit(String shape, MethodReference method) {
        Map<String, String> bound = new HashMap<>();
        matches(shape, method, bound);
        bound.forEach((key, value) -> put(table.types, key, value));
    }

    /** A hooked app method, identified by the one call it makes to {@code callee}; binds both. */
    private void hook(String nativeOwner, String nativeName, String callee) { hook(nativeOwner, nativeName, callee, true, m -> true); }
    private void hook(String nativeOwner, String nativeName, String callee, boolean typed, Predicate<Method> rule) {
        int arrow = callee.indexOf("->"), open = callee.indexOf('(');
        String nativeCallee = callee.substring(0, arrow), name = callee.substring(arrow + 2, open), shape = callee.substring(open);
        boolean app = nativeCallee.startsWith(ROOT);
        String calleeOwner = app ? app(nativeCallee) : null, owner = app(nativeOwner), nested = owner.substring(0, owner.length() - 1) + "$";
        List<Method> callers = new ArrayList<>();
        Map<String, MethodReference> targets = new TreeMap<>();
        for (ClassDef c : classes) {
            // Older compilers keep composable lambdas in nested classes, newer ones as static methods.
            if (!c.getType().equals(owner) && !c.getType().startsWith(nested)) continue;
            for (Method m : c.getMethods()) {
                if (!nativeName.contains("$lambda$") && !m.getName().equals(nativeName)) continue;
                int count = 0;
                for (Instruction i : PilloHybridNotificationPatch.instructions(m)) {
                    MethodReference r = call(i);
                    if (r == null || i.getOpcode() != Opcode.INVOKE_STATIC && i.getOpcode() != Opcode.INVOKE_STATIC_RANGE
                        || app && !(r.getDefiningClass().equals(calleeOwner) && r.getName().equals(name))
                        || !matches(shape, r, new HashMap<>())) continue;
                    if (!app) {
                        ClassDef definition = byType.get(r.getDefiningClass());
                        if (definition == null || methods(definition).stream().noneMatch(d -> d.toString().equals(r.toString()) && rule.test(d))) continue;
                    }
                    count++;
                    targets.put(r.toString(), r);
                }
                if (count > 0) callers.add(m);
                if (count > 1) throw missing("Several calls of " + callee + " in " + m);
            }
        }
        if (callers.size() != 1 || targets.size() != 1)
            throw missing("Expected one call of " + callee + " in " + owner + "; found " + callers);
        MethodReference target = targets.values().iterator().next();
        commit(shape, target);
        reflective(callee, target, typed);
        if (!app) {
            put(table.types, nativeCallee, target.getDefiningClass());
            put(table.members, callee.substring(0, open + 1), target.getDefiningClass() + "->" + target.getName() + "(");
        }
        member(nativeOwner + "->" + nativeName + "(", callers.get(0));
    }

    /** The interface among {@code nativeType} and its parents that declares {@code getValue()}. */
    private String getValue(String nativeType, String role) {
        Deque<String> pending = new ArrayDeque<>(List.of(table.types.get(nativeType)));
        Set<String> seen = new HashSet<>(), found = new TreeSet<>();
        while (!pending.isEmpty()) {
            String type = pending.pop();
            ClassDef c = byType.get(type);
            if (c == null || !seen.add(type)) continue;
            if (methods(c).stream().anyMatch(m -> m.getName().equals("getValue") && matches("()" + OBJECT, m, new HashMap<>()))) found.add(type);
            pending.addAll(c.getInterfaces());
        }
        if (found.size() != 1) throw missing(role + "; found " + found);
        return found.iterator().next();
    }

    private void singleton(String nativeType, String nativeField) {
        String type = table.types.getOrDefault(nativeType, nativeType);
        put(table.members, nativeType + "->" + nativeField + ":", type + "->" + self(type) + ":");
    }
    private String self(String type) {
        ClassDef c = byType.get(type);
        List<String> names = new ArrayList<>();
        if (c != null) for (Field f : c.getStaticFields()) if (f.getType().equals(type)) names.add(f.getName());
        if (names.size() != 1) throw missing("Singleton " + type);
        return names.get(0);
    }

    private static Method constructor(ClassDef c, String shape) {
        for (Method m : c.getMethods()) if (m.toString().equals(c.getType() + "-><init>" + shape)) return m;
        return null;
    }
    private static List<Method> methods(ClassDef c) { List<Method> result = new ArrayList<>(); c.getMethods().forEach(result::add); return result; }
    private List<Method> methods(String type) {
        ClassDef c = byType.get(type);
        if (c == null) throw missing("Class " + type + " is gone");
        return methods(c);
    }
    private Iterable<Method> everyMethod() {
        return () -> classes.stream().flatMap(c -> methods(c).stream()).iterator();
    }
    private <T> T unique(String what, Iterable<T> candidates, Predicate<T> rule) {
        List<T> found = new ArrayList<>();
        for (T m : candidates) if (rule.test(m)) found.add(m);
        if (found.size() != 1) throw missing("Expected one " + what + "; found " + (found.size() > 4 ? found.size() + " matches" : found));
        return found.get(0);
    }
    private String uniqueClass(String what, Predicate<ClassDef> rule) {
        List<String> found = new ArrayList<>();
        for (ClassDef c : classes) if (rule.test(c)) found.add(c.getType());
        if (found.size() != 1) throw missing("Expected one " + what + "; found " + (found.size() > 4 ? found.size() + " matches" : found));
        return found.get(0);
    }

    private static String reference(Instruction i) { return ((ReferenceInstruction) i).getReference().toString(); }
    private static MethodReference call(Instruction i) {
        if (!(i instanceof ReferenceInstruction)) return null;
        Reference reference = ((ReferenceInstruction) i).getReference();
        return reference instanceof MethodReference ? (MethodReference) reference : null;
    }
    private static int calls(Method method, Predicate<MethodReference> target) {
        int count = 0;
        for (Instruction i : PilloHybridNotificationPatch.instructions(method)) if (call(i) != null && target.test(call(i))) count++;
        return count;
    }
    private static boolean references(Method method, String text) {
        for (Instruction i : PilloHybridNotificationPatch.instructions(method))
            if (i instanceof ReferenceInstruction && reference(i).contains(text)) return true;
        return false;
    }
    private static boolean literal(Method method, long value) {
        for (Instruction i : PilloHybridNotificationPatch.instructions(method))
            if (i instanceof WideLiteralInstruction && ((WideLiteralInstruction) i).getWideLiteral() == value) return true;
        return false;
    }
    private static List<String> strings(Method method) {
        List<String> result = new ArrayList<>();
        for (Instruction i : PilloHybridNotificationPatch.instructions(method))
            if (i.getOpcode() == Opcode.CONST_STRING || i.getOpcode() == Opcode.CONST_STRING_JUMBO) result.add(reference(i));
        return result;
    }
    private static List<String> parameters(Method method) {
        List<String> result = new ArrayList<>();
        method.getParameterTypes().forEach(t -> result.add(t.toString()));
        return result;
    }

    /** First register of each parameter to its index. */
    private static Map<Integer, Integer> registers(Method method) {
        Map<Integer, Integer> result = new HashMap<>();
        int words = 0;
        for (String type : parameters(method)) words += type.equals("J") || type.equals("D") ? 2 : 1;
        int register = method.getImplementation().getRegisterCount() - words, index = 0;
        for (String type : parameters(method)) { result.put(register, index++); register += type.equals("J") || type.equals("D") ? 2 : 1; }
        return result;
    }
    /** Visit the straight-line entry block; {@code source} maps a register to the parameter register it copies, or -1. */
    private static void copies(Method method, java.util.function.BiConsumer<Instruction, java.util.function.IntFunction<Integer>> visitor) {
        Map<Integer, Integer> origin = new HashMap<>();
        registers(method).keySet().forEach(r -> origin.put(r, r));
        for (Instruction i : PilloHybridNotificationPatch.instructions(method)) {
            if (i instanceof OffsetInstruction || !i.getOpcode().canContinue()) return;
            visitor.accept(i, r -> origin.getOrDefault(r, -1));
            if (!i.getOpcode().setsRegister() || !(i instanceof OneRegisterInstruction)) continue;
            int target = ((OneRegisterInstruction) i).getRegisterA();
            Integer copied = i.getOpcode().name().startsWith("MOVE") && i instanceof TwoRegisterInstruction ? origin.get(((TwoRegisterInstruction) i).getRegisterB()) : null;
            origin.remove(target);
            if (i.getOpcode().setsWideRegister()) origin.remove(target + 1);
            if (copied != null) origin.put(target, copied);
        }
    }
    /** Kotlin's own non-null parameter checks: source parameter name to index. */
    private static Map<String, Integer> nullChecked(Method method) {
        Map<String, Integer> result = new HashMap<>();
        if (method.getImplementation() == null) return result;
        Map<Integer, Integer> registers = registers(method);
        String[] text = {null};
        copies(method, (i, source) -> {
            if (i.getOpcode() == Opcode.CONST_STRING) text[0] = reference(i);
            MethodReference call = call(i);
            if (call == null || !call.getDefiningClass().equals("Lkotlin/jvm/internal/Intrinsics;") || !call.getParameterTypes().toString().equals("[Ljava/lang/Object;, Ljava/lang/String;]")
                || !(i instanceof FiveRegisterInstruction)) return;
            Integer index = registers.get(source.apply(((FiveRegisterInstruction) i).getRegisterC()));
            if (index != null) result.put(text[0], index);
        });
        return result;
    }
}
