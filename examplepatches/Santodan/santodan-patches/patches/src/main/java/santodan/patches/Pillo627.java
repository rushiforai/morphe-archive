package santodan.patches;

import app.morphe.patcher.patch.BytecodePatchContext;
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.builder.instruction.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
import com.android.tools.smali.dexlib2.immutable.reference.*;
import java.util.*;
import kotlin.Unit;

/**
 * Exact 0.6.27 contracts, also applied to 0.6.30 and 0.6.31 through {@link #t(String)}: both keep
 * every app-named hook but R8 renamed the obfuscated Compose/coroutine/Room library classes they use.
 * Historical (0.6.20 and older) patches and their runtime remain separate.
 */
final class Pillo627 {
    static final String PACKAGE = "xyz.rtrvr.pillo";
    /** Lowest Android API of the inspected releases, declared by the any-version variants. */
    static final int MIN_SDK = 28;
    static final String EXPERIMENTAL = " (Experimental, any version)";
    /** Description suffix shared by the any-version variants. */
    static final String EXPERIMENTAL_NOTE = " No version restriction: every app contract is resolved from the selected APK, and a release"
        + " whose layout cannot be resolved is rejected unchanged. Select either this or the regular patch, not both.";
    static final String V627 = "0.6.27";
    static final String V630 = "0.6.30";
    static final String V631 = "0.6.31";
    /** Releases served by these contracts, newest first. */
    static final List<String> VERSIONS = List.of(V631, V630, V627);
    /** Release being patched; selected at the start of every Pillo patch execution. */
    private static String version = V627;
    /** Names resolved from the input itself; set only while an any-version patch runs. */
    private static PilloResolver.Table resolved;

    /** 0.6.27 R8 class name -> 0.6.30 name, for every obfuscated type the contracts use. */
    private static final Map<String, String> TYPES_630 = new HashMap<>();
    /** 0.6.27 member prefix (owner;->name) -> 0.6.30 prefix, applied before type renames. */
    private static final Map<String, String> MEMBERS_630 = new LinkedHashMap<>();
    static {
        String[] types = {
            "g3/q", "e3/q", "g3/v", "e3/v", "g3/n1", "e3/m1", "g3/m3", "e3/j3", "g3/n3", "e3/k3",
            "g3/i2", "e3/h2", "g3/l1", "e3/k1", "g3/n0", "e3/m0", "g3/q0", "e3/p0", "g3/u1", "e3/t1",
            "s3/s", "q3/s", "s3/d", "q3/d", "s3/p", "q3/p",
            "jw/q1", "fw/p1", "jw/f0", "fw/f0", "jw/h0", "fw/h0", "jw/j0", "fw/j0", "jw/j2", "fw/i2",
            "mw/l", "iw/m", "mw/o2", "iw/p2", "mw/q2", "iw/r2", "mw/w1", "iw/x1",
            "lb/a", "jb/a", "lb/f", "jb/f",
            "e2/i1", "c2/n1", "e2/k", "c2/m", "g2/c0", "e2/f0", "g2/u", "e2/u", "a2/h2", "y1/o1",
            "y1/b1", "w1/e1", "z0/l", "k0/h", "jv/e", "fv/g"};
        for (int i = 0; i < types.length; i += 2) TYPES_630.put("L" + types[i] + ";", "L" + types[i + 1] + ";");
        MEMBERS_630.put("Ljv/e;->s1(", "Lfv/g;->G1(");                         // takeLast(int, List)
        MEMBERS_630.put("Lkotlin/comparisons/ComparisonsKt;->t(", "Ll8/d;->v(");  // collectAsState
        MEMBERS_630.put("Lz0/l;->c(", "Lk0/h;->b(");                          // LazyColumn
        MEMBERS_630.put("Lxyz/rtrvr/pillo/ui/report/ProgressScreenKt;->ProgressScreen$lambda$5(",
            "Lxyz/rtrvr/pillo/ui/report/ProgressScreenKt;->ProgressScreen$lambda$6(");
    }
    /** 0.6.31 names: the 0.6.30 table plus the symbols R8 renamed again. */
    private static final Map<String, String> TYPES_631 = new HashMap<>(TYPES_630);
    private static final Map<String, String> MEMBERS_631 = new LinkedHashMap<>(MEMBERS_630);
    static {
        String[] types = {
            "g3/m3", "e3/k3", "g3/n3", "e3/l3", "mw/o2", "iw/n2", "mw/q2", "iw/p2", "mw/w1", "iw/v1",
            "e2/i1", "c2/m1", "g2/c0", "e2/e0", "g2/u", "e2/v", "y1/b1", "w1/g1", "z0/l", "i4/c", "jv/e", "fv/f"};
        for (int i = 0; i < types.length; i += 2) TYPES_631.put("L" + types[i] + ";", "L" + types[i + 1] + ";");
        MEMBERS_631.put("Ljv/e;->s1(", "Lfv/f;->C1(");                         // takeLast(int, List)
        MEMBERS_631.put("Lkotlin/comparisons/ComparisonsKt;->t(", "Ljx/a;->q(");  // collectAsState
        MEMBERS_631.put("Lz0/l;->c(", "Li4/c;->a(");                          // LazyColumn
        // App class moved between packages; the runtime reaches it through PilloApp's getter.
        MEMBERS_631.put("Lxyz/rtrvr/pillo/domain/audit/AlarmAuditScheduler;", "Lxyz/rtrvr/pillo/data/audit/AlarmAuditScheduler;");
    }
    /** A whole lowercase R8 class descriptor; it may follow a primitive (FLs3/d;) but not a name part. */
    private static final java.util.regex.Pattern TYPE =java.util.regex.Pattern.compile("(?<![a-z0-9_$/])L[a-z0-9/]+;");

    static final String ROOT = "Lxyz/rtrvr/pillo/";
    static final String BACKUP = "Lsoftware/santodan/extension/pillobackup/PilloLocalBackup627;";
    static final String IMPORT = "Lsoftware/santodan/extension/pilloweight/PilloWeightImport627;";
    static final String SUMMARY = "Lsoftware/santodan/extension/pillosummary/PilloWeightSummary627;";
    static final String PROGRESS = "Lsoftware/santodan/extension/pillosummary/PilloProgressWeight627;";
    static final String SETTINGS = ROOT + "ui/settings/components/SettingsOtherEntriesKt;";
    static final String SETTINGS_ACTION = "SettingsOtherEntries$lambda$0$2$2$0";
    static final String MENU = ROOT + "ui/onboarding/components/ChooseRestoreDataOptionContentKt;";
    static final String CONTROLLER = ROOT + "ui/compose/BottomSheetController;";
    static final String CARD = ROOT + "ui/tracker/common/components/weight/WeightLineChartKt;";
    static final String CARD_RENDER = "WeightLineChart_TN_CM5M$lambda$12$0";
    static final String PROGRESS_SCREEN = ROOT + "ui/report/ProgressScreenKt;";
    static final String PROGRESS_CONTENT = "ProgressScreen$lambda$5";

    /** Select the release from the input metadata; any other Pillo release keeps 0.6.27 names. */
    static String select(BytecodePatchContext context) {
        String selected = context.getPackageMetadata().getVersionName();
        version = selected;
        resolved = null;
        return selected;
    }
    /** True when the input is a release served by these contracts. */
    static boolean supports(BytecodePatchContext context) {
        return PACKAGE.equals(context.getPackageMetadata().getPackageName()) && VERSIONS.contains(select(context));
    }
    /** For verifiers: select the release whose original DEX is being checked. */
    static void use(String selected) {
        if (!VERSIONS.contains(selected)) throw new IllegalArgumentException(selected);
        version = selected;
        resolved = null;
    }
    /** Translate through names resolved from the input instead of a reviewed release; null ends that mode. */
    static void use(PilloResolver.Table table) {
        version = "any version";
        resolved = table;
    }
    static String version() { return version; }
    /** True while names come from {@link PilloResolver} instead of a reviewed release. */
    static boolean resolved() { return resolved != null; }
    /** Translate a 0.6.27 descriptor (type, member or signature) to the selected release. */
    static String t(String descriptor) {
        if (resolved != null) return resolved.translate(descriptor);
        if (!V630.equals(version) && !V631.equals(version)) return descriptor;
        var types = V631.equals(version) ? TYPES_631 : TYPES_630;
        var members = V631.equals(version) ? MEMBERS_631 : MEMBERS_630;
        for (var member : members.entrySet()) descriptor = descriptor.replace(member.getKey(), member.getValue());
        var matcher = TYPE.matcher(descriptor);
        StringBuilder out = new StringBuilder();
        while (matcher.find()) matcher.appendReplacement(out,
            java.util.regex.Matcher.quoteReplacement(types.getOrDefault(matcher.group(), matcher.group())));
        return matcher.appendTail(out).toString();
    }
    /** Translate a 0.6.27 method name on its owner. */
    static String name(String owner, String name) {
        String member = t(owner + "->" + name + "(");
        return member.substring(member.indexOf("->") + 2, member.length() - 1);
    }

    /** Translate a 0.6.27 field name on its owner. */
    static String fieldName(String owner, String name) {
        String member = t(owner + "->" + name + ":");
        return member.substring(member.indexOf("->") + 2, member.length() - 1);
    }

    static List<ClassDef> classes(BytecodePatchContext context) {
        List<ClassDef> result = new ArrayList<>();
        context.classDefForEach(c -> { result.add(c); return Unit.INSTANCE; });
        return result;
    }
    static IllegalStateException unsupported(String reason) {
        return new IllegalStateException("Unsupported Pillo " + version + " bytecode: " + reason);
    }
    /** The methods hooks are written to: the patched app, or copies while an any-version patch rehearses. */
    interface Source { Collection<MutableMethod> methods(String owner); }
    static Source source(BytecodePatchContext context) { return owner -> context.mutableClassDefBy(owner).getMethods(); }
    static Source rehearsal(List<? extends ClassDef> classes) {
        Map<String, List<MutableMethod>> copies = new HashMap<>();
        return owner -> copies.computeIfAbsent(owner, type -> {
            List<MutableMethod> methods = new ArrayList<>();
            for (var c : classes) if (c.getType().equals(type)) for (var m : c.getMethods())
                methods.add(new MutableMethod(com.android.tools.smali.dexlib2.immutable.ImmutableMethod.of(m)));
            if (methods.isEmpty()) throw unsupported("Missing class " + type);
            return methods;
        });
    }
    static MutableMethod method(BytecodePatchContext context, String nativeOwner, String nativeName) {
        return method(source(context), nativeOwner, nativeName);
    }
    static MutableMethod method(Source source, String nativeOwner, String nativeName) {
        String member = t(nativeOwner + "->" + nativeName + "("), owner = member.substring(0, member.indexOf("->"));
        String name = member.substring(member.indexOf("->") + 2, member.length() - 1);
        // A resolved lambda class also carries a bridge with the same name; take the matched method.
        String exact = resolved == null ? null : resolved.targets.get(nativeOwner + "->" + nativeName + "(");
        var methods = source.methods(owner).stream().filter(m -> m.getName().equals(name) && (exact == null || m.toString().equals(exact)))
            .collect(java.util.stream.Collectors.toList());
        if (methods.size() != 1) throw unsupported("Missing or ambiguous " + owner + "->" + name);
        return methods.get(0);
    }
    static void require(List<? extends ClassDef> classes, String nativeDescriptor) {
        String descriptor = t(nativeDescriptor);
        String owner = descriptor.substring(0, descriptor.indexOf("->"));
        long count = classes.stream().filter(c -> c.getType().equals(owner)).flatMap(c -> {
            List<Method> ms = new ArrayList<>(); c.getMethods().forEach(ms::add); return ms.stream();
        }).filter(m -> m.toString().equals(descriptor)).count();
        if (count != 1) throw unsupported("Missing or ambiguous contract " + descriptor);
    }
    static void requireField(List<? extends ClassDef> classes, String nativeDescriptor, boolean isStatic) {
        String descriptor = t(nativeDescriptor);
        String owner = descriptor.substring(0, descriptor.indexOf("->"));
        long count = classes.stream().filter(c -> c.getType().equals(owner)).flatMap(c -> {
            List<Field> fields = new ArrayList<>(); c.getFields().forEach(fields::add); return fields.stream();
        }).filter(f -> f.toString().equals(descriptor) && ((f.getAccessFlags() & 8) != 0) == isStatic).count();
        if (count != 1) throw unsupported("Missing or ambiguous field " + descriptor);
    }
    /**
     * The runtime's Flow.first() on Dispatchers.IO. 0.6.31 dropped the app helper, so the runtime calls
     * the two library functions that helper wrapped (flowOn, first).
     */
    static void requireFirstOnIo(List<? extends ClassDef> classes) {
        if (resolved != null) return; // The resolver found the helper, or both functions it wrapped.
        if (V631.equals(version)) {
            require(classes, "Liw/z;->y(Liw/m;Lkotlin/coroutines/CoroutineContext;)Liw/m;");
            require(classes, "Liw/z;->t(Liw/m;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;");
            requireField(classes, "Lnw/d;->c:Lnw/d;", true);
        } else require(classes, ROOT + "shared/coroutine/FlowExtensionsKt;->firstOnIO(Lmw/l;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;");
    }
    /**
     * The any-version variants: resolve every name from the input, validate the same contracts, rehearse the same
     * hooks on copies, and only then change the app. {@code legacy} handles releases with readable Compose names.
     */
    static void anyVersion(BytecodePatchContext context, PilloResolver.Feature feature,
                           java.util.function.BiConsumer<Source, List<ClassDef>> legacy) {
        use((PilloResolver.Table) null);
        if (!PACKAGE.equals(context.getPackageMetadata().getPackageName())) throw unsupported("Expected " + PACKAGE);
        try {
            var classes = classes(context);
            PilloResolver.rejectInstalled(classes, feature);
            if (legacy != null && PilloResolver.legacy(classes)) {
                legacy.accept(rehearsal(classes), classes);
                legacy.accept(source(context), classes);
                return;
            }
            var table = PilloResolver.resolve(classes, feature);
            use(table);
            apply(feature, rehearsal(classes), classes);
            PilloResolver.writeNames(context, feature, table);
            apply(feature, source(context), classes);
        } finally { use((PilloResolver.Table) null); }
    }
    static void apply(PilloResolver.Feature feature, Source source, List<ClassDef> classes) {
        switch (feature) {
            case NOTIFICATIONS: hybridNotification(source, classes); break;
            case BACKUP: localBackup(source, classes); break;
            case IMPORT: weightImport(source, classes); break;
            case EXPORT: PilloWeightExportPatch.apply(source, classes); break;
            case SUMMARY: Pillo627Summary.apply(source, classes); break;
            case PROGRESS: Pillo627Progress.apply(source, classes); break;
            case PREMIUM: PilloPremiumPatch.apply(source, classes); break;
        }
    }
    static void hybridNotification(BytecodePatchContext context) { hybridNotification(source(context), classes(context)); }
    static void hybridNotification(Source source, List<ClassDef> classes) {
        require(classes, Pillo627Alarm.POWER_UTIL + "->isTrulyInteractive(Landroid/content/Context;)Z");
        requireField(classes, Pillo627Alarm.POWER_UTIL + "->INSTANCE:" + Pillo627Alarm.POWER_UTIL, true);
        var match = Pillo627Alarm.findUnique(classes);
        var target = source.methods(t(Pillo627Alarm.TARGET)).stream()
            .filter(m -> m.equals(match.method)).findFirst().orElseThrow();
        Pillo627Alarm.apply(target, match);
    }
    static void checkNotInstalled(MutableMethod method) {
        for (var i : PilloHybridNotificationPatch.instructions(method))
            if (i instanceof ReferenceInstruction && ((ReferenceInstruction)i).getReference().toString()
                .startsWith("Lsoftware/santodan/extension/pillo")) throw unsupported("Hook already installed: " + method);
    }
    static void lifecycle(MutableMethod method, String extension, String hook, String parameter, boolean early) {
        checkNotInstalled(method);
        var ins = PilloHybridNotificationPatch.instructions(method);
        int register = method.getImplementation().getRegisterCount() - method.getParameterTypes().size() - 1;
        if (hook.equals("beforeAttach")) register++;
        if (register < 0 || register > 65535) throw unsupported("Lifecycle registers changed");
        int index = early ? 0 : ins.size() - 1;
        if (!early && (ins.get(index).getOpcode() != Opcode.RETURN_VOID
            || ins.stream().filter(i -> i.getOpcode() == Opcode.RETURN_VOID).count() != (hook.equals("afterCreate") ? 2 : 1)))
            throw unsupported("Lifecycle return layout changed");
        method.getImplementation().addInstruction(index, new BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE,
            register, 1, new ImmutableMethodReference(extension, hook, List.of(parameter), "V")));
    }
    static void localBackup(BytecodePatchContext context) { localBackup(source(context), classes(context)); }
    static void localBackup(Source source, List<ClassDef> classes) {
        validateBackup(classes);
        var screen = method(source, PilloLocalBackupPatch.ACTIVITY, "onCreate");
        var early = method(source, PilloLocalBackupPatch.APP, "attachBaseContext");
        var ready = method(source, PilloLocalBackupPatch.APP, "onCreate");
        var onboarding = method(source, PilloLocalBackupPatch.ONBOARDING, "onCreate");
        var settings = method(source, SETTINGS, SETTINGS_ACTION);
        var menu = method(source, MENU, "rememberChooseRestoreDataOption");
        for (var m : List.of(screen, early, ready, onboarding, settings, menu)) checkNotInstalled(m);
        var ins = PilloHybridNotificationPatch.instructions(menu);
        if (ins.get(ins.size()-1).getOpcode() != Opcode.RETURN_OBJECT
            || ins.stream().filter(i -> i.getOpcode() == Opcode.RETURN_OBJECT).count() != 1)
            throw unsupported("Onboarding menu return changed");
        int returned = ((OneRegisterInstruction)ins.get(ins.size()-1)).getRegisterA();
        // p0 is reused for the result; capture callbacks before native code runs.
        int start = menu.getImplementation().getRegisterCount() - 4;
        menu.getImplementation().addInstruction(0, new BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE,
            start, 2, new ImmutableMethodReference(BACKUP, "rememberRestoreCallbacks",
                List.of("Ljava/lang/Object;", "Ljava/lang/Object;"), "V")));
        int end = PilloHybridNotificationPatch.instructions(menu).size() - 1;
        menu.getImplementation().addInstruction(end++, new BuilderInstruction35c(Opcode.INVOKE_STATIC, 1,
            returned, 0, 0, 0, 0, new ImmutableMethodReference(BACKUP, "onboardingChoice",
                List.of("Ljava/lang/Object;"), "Ljava/lang/Object;")));
        menu.getImplementation().addInstruction(end++, new BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, returned));
        menu.getImplementation().addInstruction(end, new BuilderInstruction21c(Opcode.CHECK_CAST, returned,
            new ImmutableTypeReference(t(CONTROLLER))));
        var body = settings.getImplementation();
        var nativeEntry = body.newLabelForIndex(0);
        int first = body.getRegisterCount() - 4;
        body.addInstruction(0, new BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, first, 4,
            new ImmutableMethodReference(BACKUP, "chooseTransport", List.of("Ljava/lang/Object;",
                "Landroid/content/Context;", "Landroid/app/Activity;", "Ljava/lang/Object;"), "Z")));
        body.addInstruction(1, new BuilderInstruction11x(Opcode.MOVE_RESULT, 0));
        body.addInstruction(2, new BuilderInstruction21t(Opcode.IF_EQZ, 0, nativeEntry));
        body.addInstruction(3, new BuilderInstruction21c(Opcode.SGET_OBJECT, 0,
            new ImmutableFieldReference("Lkotlin/Unit;", fieldName("Lkotlin/Unit;", "a"), "Lkotlin/Unit;")));
        body.addInstruction(4, new BuilderInstruction11x(Opcode.RETURN_OBJECT, 0));
        lifecycle(screen, BACKUP, "attach", "Landroid/app/Activity;", false);
        lifecycle(early, BACKUP, "beforeAttach", "Landroid/content/Context;", true);
        lifecycle(ready, BACKUP, "afterCreate", "Landroid/content/Context;", false);
        lifecycle(onboarding, BACKUP, "attachOnboarding", "Landroid/app/Activity;", true);
    }
    static void validateBackup(List<? extends ClassDef> classes) {
        require(classes, "Landroidx/room/Room;->databaseBuilder(Landroid/content/Context;Ljava/lang/Class;Ljava/lang/String;)Landroidx/room/RoomDatabase$Builder;");
        require(classes, "Landroidx/room/RoomDatabase$Builder;->addMigrations([Landroidx/room/migration/Migration;)Landroidx/room/RoomDatabase$Builder;");
        require(classes, "Landroidx/room/RoomDatabase$Builder;->build()Landroidx/room/RoomDatabase;");
        require(classes, "Landroidx/room/RoomDatabase;->getOpenHelper()Llb/f;");
        require(classes, "Landroidx/room/RoomDatabase;->close()V");
        require(classes, "Llb/f;->getWritableDatabase()Llb/a;");
        require(classes, "Llb/a;->query(Ljava/lang/String;)Landroid/database/Cursor;");
        requireField(classes, ROOT + "data/persistence/database/AppDatabase;->Companion:" + ROOT + "data/persistence/database/AppDatabase$Companion;", true);
        if (resolved == null) validateSchema(classes); // Otherwise read from the input by the resolver.
        require(classes, MENU + "->rememberChooseRestoreDataOption(Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;Lg3/q;I)" + CONTROLLER);
        require(classes, CONTROLLER + "->open(Ljava/lang/Object;)V");
        require(classes, CONTROLLER + "->close()V");
        require(classes, SETTINGS + "->" + SETTINGS_ACTION + "(Lkotlin/jvm/functions/Function0;Landroid/content/Context;Landroidx/activity/ComponentActivity;Lkotlin/jvm/functions/Function0;)Lkotlin/Unit;");
        require(classes, ROOT + "data/persistence/backup/PilloDatabaseBackUpHelper;->doBackup(Ljava/io/File;Ljava/lang/String;Lkotlin/jvm/functions/Function3;)V");
        require(classes, ROOT + "data/persistence/backup/PilloDatabaseBackUpHelper;-><init>()V");
        requireField(classes, "Lkotlin/Unit;->a:Lkotlin/Unit;", true);
        require(classes, ROOT + "PilloApp;->getAlarmAuditScheduler()" + ROOT + "domain/audit/AlarmAuditScheduler;");
        require(classes, ROOT + "domain/audit/AlarmAuditScheduler;->schedule()V");
        String identity = resolved != null ? resolved.facts.get("schema.identity") : V631.equals(version) ? "153509f25ddc7be00c7760bb4715c40e" : V630.equals(version) ? "402ac8fb48b652baa358133379b9940e" : "0b0400f334f4d39ec5f093b3c677e070";
        boolean schema = false, name = false, prefs = false;
        for (var c : classes) {
            if (!c.getType().startsWith(ROOT + "data/persistence/database/AppDatabase_Impl")
                && !c.getType().equals(t(ROOT + "data/persistence/database/AppDatabaseManager;"))
                && !c.getType().equals(t(ROOT + "di/PersistenceModule;"))) continue;
            for (var m : c.getMethods()) for (var i : PilloHybridNotificationPatch.instructions(m)) {
            if (!(i instanceof ReferenceInstruction) || !(((ReferenceInstruction)i).getReference() instanceof StringReference)) continue;
            String value = ((StringReference)((ReferenceInstruction)i).getReference()).getString();
            if (c.getType().startsWith(ROOT + "data/persistence/database/AppDatabase_Impl") && value.equals(identity)) schema = true;
            if (c.getType().equals(t(ROOT + "data/persistence/database/AppDatabaseManager;")) && value.equals("pillo.db")) name = true;
            if (c.getType().equals(t(ROOT + "di/PersistenceModule;")) && value.equals("pillo_preferences")) prefs = true;
        }
        }
        if (!schema || !name || !prefs) throw unsupported("Database identity or stores changed");
    }
    private static void validateSchema(List<? extends ClassDef> classes) {
        // Restore upgrades older archives with every native migration up to the current schema.
        int target = V631.equals(version) ? 62 : V630.equals(version) ? 60 : 53;
        for (int from = 51; from < target; from++) {
            String step = from + "_" + (from + 1);
            String migration = ROOT + "data/persistence/database/migrations/Migration" + step.replace("_", "To") + ";";
            require(classes, ROOT + "data/persistence/database/AppDatabase$Companion;->getMIGRATION_" + step + "()" + migration);
            require(classes, migration + "->migrate(Llb/a;)V");
        }
    }
    static void weightImport(BytecodePatchContext context) { weightImport(source(context), classes(context)); }
    static void weightImport(Source source, List<ClassDef> classes) {
        Pillo627Import.validate(classes);
        var activity = method(source, PilloWeightImportPatch.ACTIVITY, "onCreate");
        var footer = method(source, ROOT + "ui/tracker/common/record/layout/weight/TrackerRecordLogLayoutWeightKt;", "LogWeightLayout_Uww_Ezs$lambda$1");
        redirect(footer, PilloWeightImportPatch.BOTTOM, "LoggingBottomBar", IMPORT, "footer");
        lifecycle(activity, IMPORT, "attach", "Landroid/app/Activity;", false);
    }
    static void redirect(MutableMethod method, String nativeOwner, String nativeName, String extension, String hook) {
        String name = name(nativeOwner, nativeName), owner = t(nativeOwner);
        var ins = PilloHybridNotificationPatch.instructions(method);
        List<Integer> matches = new ArrayList<>();
        for (int i = 0; i < ins.size(); i++) if (ins.get(i) instanceof ReferenceInstruction) {
            var ref = ((ReferenceInstruction)ins.get(i)).getReference();
            if (ref instanceof MethodReference && ((MethodReference)ref).getDefiningClass().equals(owner)
                && ((MethodReference)ref).getName().equals(name)) matches.add(i);
        }
        if (matches.size() != 1) throw unsupported("Missing/ambiguous/already patched " + owner + "->" + name);
        int index = matches.get(0);
        var instruction = ins.get(index);
        var ref = (MethodReference)((ReferenceInstruction)instruction).getReference();
        List<String> parameters = new ArrayList<>();
        ref.getParameterTypes().forEach(t -> parameters.add(t.toString().startsWith("L")
            && !t.toString().equals("Ljava/lang/String;") && !t.toString().equals("Ljava/util/List;") ? "Ljava/lang/Object;" : t.toString()));
        String result = (hook.equals("rememberFilter") || hook.equals("render")) ? "Ljava/lang/Object;" : ref.getReturnType();
        var replacement = new ImmutableMethodReference(extension, hook, parameters, result);
        if (instruction.getOpcode() == Opcode.INVOKE_STATIC_RANGE) {
            var call = (RegisterRangeInstruction)instruction;
            method.getImplementation().replaceInstruction(index, new BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE,
                call.getStartRegister(), call.getRegisterCount(), replacement));
        } else if (instruction.getOpcode() == Opcode.INVOKE_STATIC) {
            var call = (FiveRegisterInstruction)instruction;
            method.getImplementation().replaceInstruction(index, new BuilderInstruction35c(Opcode.INVOKE_STATIC,
                call.getRegisterCount(), call.getRegisterC(), call.getRegisterD(), call.getRegisterE(), call.getRegisterF(), call.getRegisterG(), replacement));
        } else throw unsupported("Unexpected hook invocation " + instruction.getOpcode());
        if (hook.equals("rememberFilter") || hook.equals("render")) {
            int register = ((OneRegisterInstruction)ins.get(index+1)).getRegisterA();
            method.getImplementation().addInstruction(index+2, new BuilderInstruction21c(Opcode.CHECK_CAST,
                register, new ImmutableTypeReference(ref.getReturnType())));
        }
    }
    static void weightSummary(BytecodePatchContext context) {
        Pillo627Summary.apply(source(context), classes(context));
    }
    static void progressWeight(BytecodePatchContext context) {
        Pillo627Progress.apply(source(context), classes(context));
    }
}
