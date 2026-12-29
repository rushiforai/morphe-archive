package santodan.patches;

import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.immutable.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import java.util.stream.*;
import java.util.zip.ZipFile;
import santodan.patches.PilloResolver.Feature;

/**
 * Resolves the any-version contracts on original DEX without telling the resolver which release it reads, then
 * compares names, facts and hooks with the hand-reviewed tables, and checks that altered input is rejected.
 * Arguments: extensions directory, then version/APK pairs.
 */
public final class VerifyPilloAnyVersion {
    private static final Map<String, String[]> SCHEMA = Map.of(
        "0.6.27", new String[]{"53", "0b0400f334f4d39ec5f093b3c677e070"},
        "0.6.30", new String[]{"60", "402ac8fb48b652baa358133379b9940e"},
        "0.6.31", new String[]{"62", "153509f25ddc7be00c7760bb4715c40e"});
    private static int failures;

    public static void main(String[] args) throws Exception {
        for (int i = 1; i < args.length; i += 2) {
            List<ClassDef> classes = read(new File(args[i + 1]));
            if (Pillo627.VERSIONS.contains(args[i])) reviewed(args[i], classes, Path.of(args[0]));
            else legacy(args[i], classes);
        }
        if (failures > 0) throw new AssertionError(failures + " failures");
        System.out.println("PASS: any-version resolution");
    }

    private static void reviewed(String version, List<ClassDef> classes, Path extensions) throws Exception {
        check(!PilloResolver.legacy(classes), version + " must not use the legacy hooks");
        for (Feature feature : Feature.values()) {
            PilloResolver.Table table;
            try { table = PilloResolver.resolve(classes, feature); }
            catch (RuntimeException e) { check(false, version + " " + feature + ": " + e.getMessage()); continue; }
            Pillo627.use(version);
            // The reviewed tables rename the collectAsState owner only together with its method, compared below.
            table.types.forEach((k, v) -> { if (!k.equals("Lkotlin/comparisons/ComparisonsKt;")) same(version + " " + feature + " " + k, Pillo627.t(k), v); });
            table.members.forEach((k, v) -> same(version + " " + feature + " " + k, Pillo627.t(k), v));
            facts(version, feature, table.facts);
            lookups(version, feature, table, extensions);

            Map<String, String> regular = hooks(feature, classes);
            Pillo627.use(table);
            Map<String, String> resolved;
            try { resolved = hooks(feature, classes); }
            catch (RuntimeException e) { check(false, version + " " + feature + ": " + e.getMessage()); continue; }
            check(!regular.isEmpty() && regular.equals(resolved), version + " " + feature + ": hooked methods differ from the regular patch");
            int rejected = altered(version, feature, classes, table);
            System.out.println("PASS: " + version + " " + feature + ": " + table.types.size() + " types, " + table.members.size()
                + " members, " + table.facts.size() + " facts; " + regular.size() + " hooked methods equal; " + rejected + " altered inputs rejected");
        }
    }

    /** The regular summary and progress runtimes use readable names here; export has no 0.6.20 regular patch. */
    private static void legacy(String version, List<ClassDef> classes) {
        check(PilloResolver.legacy(classes), version + " has readable Compose names");
        Pillo627.use((PilloResolver.Table) null);
        Map<Feature, java.util.function.BiConsumer<Pillo627.Source, List<ClassDef>>> hooks = new LinkedHashMap<>();
        hooks.put(Feature.BACKUP, PilloLocalBackupPatch::legacy);
        hooks.put(Feature.IMPORT, PilloWeightImportPatch::legacy);
        hooks.put(Feature.SUMMARY, (s, c) -> { PilloWeightSummaryPatch.validateLegacy(c); PilloWeightSummaryPatch.legacy(s); });
        hooks.put(Feature.PROGRESS, PilloProgressWeightPatch::legacy);
        hooks.forEach((feature, apply) -> {
            try {
                Recorder source = new Recorder(classes);
                apply.accept(source, classes);
                int changed = source.changed(classes).size();
                check(changed > 0, version + " " + feature + " changed nothing");
                System.out.println("PASS: " + version + " " + feature + ": legacy hooks, " + changed + " methods");
            } catch (RuntimeException e) { check(false, version + " " + feature + ": " + e.getMessage()); }
        });
        for (Feature feature : List.of(Feature.NOTIFICATIONS, Feature.EXPORT)) try {
            Pillo627.use(PilloResolver.resolve(classes, feature));
            System.out.println("PASS: " + version + " " + feature + ": resolved, " + hooks(feature, classes).size() + " hooked methods");
        } catch (RuntimeException e) { System.out.println("REJECTED: " + version + " " + feature + ": " + e.getMessage()); }
    }

    private static void facts(String version, Feature feature, Map<String, String> facts) {
        Map<String, String> expected = new TreeMap<>();
        if (feature == Feature.BACKUP) {
            expected.put("schema.version", SCHEMA.get(version)[0]);
            expected.put("schema.identity", SCHEMA.get(version)[1]);
            check(Integer.parseInt(facts.getOrDefault("schema.from", "99")) <= 51, version + " must restore schema 51; from " + facts.get("schema.from"));
            expected.put("schema.from", facts.get("schema.from"));
        }
        if (feature == Feature.IMPORT) expected.putAll(Map.of("event.count", "23", "event.trackerEventId", "0", "event.userProfileId", "2",
            "event.trackerType", "3", "event.isSkipped", "7", "event.recordedAtEpochSec", "8", "event.weightRecord", "14"));
        if (feature == Feature.IMPORT || feature == Feature.EXPORT) {
            boolean inlined = version.equals("0.6.31");
            expected.put("flow.first", inlined ? "iw.z#t" : "xyz.rtrvr.pillo.shared.coroutine.FlowExtensionsKt#firstOnIO");
            expected.put("flow.flowOn", inlined ? "iw.z#y" : "");
            expected.put("flow.io", inlined ? "nw.d#c" : "");
        }
        same(version + " " + feature + " facts", expected.toString(), new TreeMap<>(facts).toString());
    }

    private static final Pattern LOOKUP = Pattern.compile("(NativeNames\\.type|NativeNames\\.member|NativeNames\\.fact|NativeNames\\.number|\\bowner|\\bmember|\\binvoke)\\(((?:[^()]|\\([^()]*\\))*)");
    /** Every name the runtime sources look up must be in the table the patch hands over. */
    private static void lookups(String version, Feature feature, PilloResolver.Table table, Path extensions) throws Exception {
        String file;
        switch (feature) {
            case BACKUP: file = "pillo-local-backup/src/main/java/software/santodan/extension/pillobackup/"; break;
            case IMPORT: file = "pillo-weight-import/src/main/java/software/santodan/extension/pilloweight/PilloWeightImport627.java"; break;
            case EXPORT: file = "pillo-weight-export/src/main/java/software/santodan/extension/weightexport/WeightExport627.java"; break;
            case SUMMARY: file = "pillo-weight-summary/src/main/java/software/santodan/extension/pillosummary/PilloWeightSummary627.java"; break;
            case PROGRESS: file = "pillo-weight-summary/src/main/java/software/santodan/extension/pillosummary/PilloProgressWeight627.java"; break;
            default: return;
        }
        Set<String> keys = new TreeSet<>();
        table.runtime().lines().forEach(line -> keys.add(line.substring(0, line.indexOf('='))));
        List<Path> sources = feature == Feature.BACKUP
            ? List.of(extensions.resolve(file + "PilloLocalBackup627.java"), extensions.resolve(file + "PilloRestoreMigration627.java")) : List.of(extensions.resolve(file));
        int found = 0;
        for (Path source : sources) {
            String text = Files.readString(source).replaceAll("(?m)^\\s*(//|\\*|/\\*).*$", "");
            Map<String, String> constants = new HashMap<>();
            Matcher constant = Pattern.compile("String (\\w+)\\s*=\\s*((?:\\w+\\s*\\+\\s*)?\"[^\"]*\");").matcher(text);
            while (constant.find()) constants.put(constant.group(1), evaluate(constant.group(2), constants));
            Matcher m = LOOKUP.matcher(text);
            while (m.find()) {
                if (text.substring(Math.max(0, m.start() - 24), m.start()).matches("(?s).*(static String|static Object|\\.) ?")) continue;
                String[] a = m.group(2).split(",\\s*");
                List<String> needed = new ArrayList<>();
                switch (m.group(1)) {
                    case "NativeNames.type": needed.add(evaluate(a[0], constants)); break;
                    case "NativeNames.member": needed.add(evaluate(a[0], constants) + "." + evaluate(a[1], constants)); break;
                    case "NativeNames.fact": case "NativeNames.number": needed.add("#" + evaluate(a[0], constants)); break;
                    case "owner": needed.add(evaluate(a[1], constants)); break;
                    case "member": needed.add(evaluate(a[1], constants) + "." + evaluate(a[2], constants)); break;
                    default: String owner = evaluate(a[0], constants); if (owner.startsWith("xyz.rtrvr.")) needed.add(owner);
                }
                for (String key : needed) {
                    found++;
                    if (key.endsWith("ButtonProps$?")) { for (String p : List.of("2", "3")) check(keys.contains(key.replace("?", p)), "Missing " + key); continue; }
                    if (key.contains("?")) { if (!Set.of("?", "?.?").contains(key)) check(false, version + " " + feature + " unreadable lookup " + m.group()); continue; }
                    check(keys.contains(key), version + " " + feature + ": the runtime looks up unresolved " + key);
                }
            }
        }
        check(found > 3, feature + " runtime lookups not found");
    }
    private static String evaluate(String expression, Map<String, String> constants) {
        StringBuilder out = new StringBuilder();
        for (String part : expression.split("\\+")) {
            part = part.trim();
            out.append(part.startsWith("\"") ? part.replace("\"", "") : constants.getOrDefault(part, "?"));
        }
        return out.toString();
    }

    /** Each alteration must be rejected by the same steps the patch runs before it touches the app. */
    private static int altered(String version, Feature feature, List<ClassDef> classes, PilloResolver.Table table) {
        Map<String, List<ClassDef>> inputs = new LinkedHashMap<>();
        Set<String> owners = new TreeSet<>(table.types.values());
        for (String target : table.targets.values()) owners.add(target.substring(0, target.indexOf("->")));
        for (String fact : List.of("flow.first", "flow.flowOn", "flow.io")) if (!table.facts.getOrDefault(fact, "").isEmpty())
            owners.add("L" + table.facts.get(fact).split("#")[0].replace('.', '/') + ";");
        owners.remove("Lxyz/rtrvr/pillo/shared/coroutine/FlowExtensionsKt;"); // Optional: see below.
        if (feature == Feature.NOTIFICATIONS) owners.addAll(List.of(Pillo627Alarm.TARGET, Pillo627Alarm.POWER_UTIL));
        Set<String> parametersOnly = parametersOnly(feature, table);
        for (String owner : owners) {
            ClassDef original = classes.stream().filter(c -> c.getType().equals(owner)).findFirst().orElse(null);
            if (original == null || parametersOnly.contains(owner)) continue;
            inputs.put("without " + owner, classes.stream().filter(c -> c != original).collect(Collectors.toList()));
            inputs.put("duplicate " + owner, plus(classes, original));
        }
        // A second class that satisfies the same structural rule makes the answer ambiguous.
        List<String> structural = new ArrayList<>();
        if (feature == Feature.SUMMARY) structural.addAll(List.of("Lg3/v;", "Ls3/p;"));
        if (feature == Feature.PROGRESS) structural.addAll(List.of("Lg3/v;", "Lg3/q0;", "Lg3/u1;", "Landroidx/lifecycle/j1;", "Lkotlin/comparisons/ComparisonsKt;"));
        for (String key : structural) {
            String actual = table.types.get(key);
            inputs.put("second " + key, plus(classes, clone(classes, actual)));
        }
        if (!table.facts.getOrDefault("flow.flowOn", "").isEmpty()) for (String fact : List.of("flow.first", "flow.io"))
            inputs.put("second " + fact, plus(classes, clone(classes, "L" + table.facts.get(fact).split("#")[0].replace('.', '/') + ";")));
        // The feature's own hooks: an already patched app.
        Pillo627.use(table);
        Recorder source = new Recorder(classes);
        Pillo627.apply(feature, source, classes);
        inputs.put("already patched", source.patched(classes));
        int total = inputs.size();
        if (table.facts.getOrDefault("flow.first", "").endsWith("#firstOnIO")) {
            // A release without the helper must resolve to the two library functions it wrapped.
            var inlined = PilloResolver.resolve(classes.stream().filter(c -> !c.getType().endsWith("/FlowExtensionsKt;")).collect(Collectors.toList()), feature);
            check(!inlined.facts.get("flow.flowOn").isEmpty() && !inlined.facts.get("flow.io").isEmpty(), version + " inlined flow operators");
        }
        // Resolution is pure and slow; only inputs that pass it need the sequential hook rehearsal.
        Set<String> unresolved = inputs.entrySet().parallelStream().filter(input -> {
            try { PilloResolver.rejectInstalled(input.getValue(), feature); PilloResolver.resolve(input.getValue(), feature); return false; }
            catch (IllegalStateException e) { return true; }
        }).map(Map.Entry::getKey).collect(Collectors.toSet());
        inputs.keySet().removeAll(unresolved);
        inputs.entrySet().removeIf(input -> rejected(feature, input.getValue()));
        for (String accepted : inputs.keySet()) check(false, version + " " + feature + " accepted altered input: " + accepted);
        return total - inputs.size();
    }
    /** Types that only occur in signatures the runtime passes null for; nothing is read from them. */
    private static Set<String> parametersOnly(Feature feature, PilloResolver.Table table) {
        Set<String> result = new HashSet<>();
        for (String key : List.of("Lg2/c0;", "Le2/i1;", "Le2/k;", "Ls3/d;", "La2/h2;", "Ly1/b1;", "Lg2/u;", "Lg3/n3;", "Lg3/i2;", "Lmw/w1;",
            "Lmw/l;", "Lg3/q;", "Ls3/s;", "Lg3/l1;")) if (table.types.containsKey(key)) result.add(table.types.get(key));
        return result;
    }
    private static boolean rejected(Feature feature, List<ClassDef> classes) {
        try {
            PilloResolver.rejectInstalled(classes, feature);
            Pillo627.use(PilloResolver.resolve(classes, feature));
            Pillo627.apply(feature, Pillo627.rehearsal(classes), classes);
            return false;
        } catch (IllegalStateException e) { return true; }
    }
    private static List<ClassDef> plus(List<ClassDef> classes, ClassDef extra) {
        List<ClassDef> result = new ArrayList<>(classes); result.add(extra); return result;
    }
    /** The same class under another name, with its self references renamed in signatures and fields. */
    private static ClassDef clone(List<ClassDef> classes, String type) {
        ClassDef c = classes.stream().filter(d -> d.getType().equals(type)).findFirst().orElseThrow();
        String name = "Lzz/Copy;";
        List<ImmutableField> fields = new ArrayList<>();
        for (Field f : c.getFields()) fields.add(new ImmutableField(name, f.getName(), f.getType().equals(type) ? name : f.getType(), f.getAccessFlags(), null, null, null));
        List<ImmutableMethod> methods = new ArrayList<>();
        for (Method m : c.getMethods()) methods.add(new ImmutableMethod(name, m.getName(), ImmutableMethodParameter.immutableListOf(m.getParameters()),
            m.getReturnType(), m.getAccessFlags(), null, null, ImmutableMethodImplementation.of(m.getImplementation())));
        return new ImmutableClassDef(name, c.getAccessFlags(), c.getSuperclass(), c.getInterfaces(), null, null, fields, methods);
    }

    private static Map<String, String> hooks(Feature feature, List<ClassDef> classes) {
        Recorder source = new Recorder(classes);
        Pillo627.apply(feature, source, classes);
        return source.changed(classes);
    }
    /** Copies like the patch's rehearsal, remembered so the outcome can be compared. */
    private static final class Recorder implements Pillo627.Source {
        final Map<String, Collection<MutableMethod>> seen = new TreeMap<>();
        final Pillo627.Source copies;
        Recorder(List<ClassDef> classes) { copies = Pillo627.rehearsal(classes); }
        @Override public Collection<MutableMethod> methods(String owner) {
            Collection<MutableMethod> methods = copies.methods(owner); seen.put(owner, methods); return methods;
        }
        Map<String, String> changed(List<ClassDef> classes) {
            Map<String, String> result = new TreeMap<>();
            for (ClassDef c : classes) if (seen.containsKey(c.getType())) {
                Map<String, String> before = new HashMap<>();
                for (Method m : c.getMethods()) before.put(m.toString(), text(m));
                for (Method m : seen.get(c.getType())) if (!text(m).equals(before.get(m.toString()))) result.put(m.toString(), text(m));
            }
            return result;
        }
        List<ClassDef> patched(List<ClassDef> classes) {
            List<ClassDef> result = new ArrayList<>();
            for (ClassDef c : classes) result.add(!seen.containsKey(c.getType()) ? c : new ImmutableClassDef(c.getType(), c.getAccessFlags(),
                c.getSuperclass(), c.getInterfaces(), c.getSourceFile(), c.getAnnotations(), c.getFields(), seen.get(c.getType())));
            return result;
        }
    }
    private static String text(Method m) {
        if (m.getImplementation() == null) return "";
        StringBuilder out = new StringBuilder().append(m.getImplementation().getRegisterCount());
        for (Instruction i : m.getImplementation().getInstructions()) {
            out.append('\n').append(i.getOpcode());
            if (i instanceof OneRegisterInstruction) out.append(" a").append(((OneRegisterInstruction) i).getRegisterA());
            if (i instanceof TwoRegisterInstruction) out.append(" b").append(((TwoRegisterInstruction) i).getRegisterB());
            if (i instanceof FiveRegisterInstruction) { var r = (FiveRegisterInstruction) i;
                out.append(" n").append(r.getRegisterCount()).append(' ').append(r.getRegisterC()).append(' ').append(r.getRegisterD()).append(' ')
                    .append(r.getRegisterE()).append(' ').append(r.getRegisterF()).append(' ').append(r.getRegisterG()); }
            if (i instanceof RegisterRangeInstruction) out.append(" r").append(((RegisterRangeInstruction) i).getStartRegister()).append('+').append(((RegisterRangeInstruction) i).getRegisterCount());
            if (i instanceof WideLiteralInstruction) out.append(" #").append(((WideLiteralInstruction) i).getWideLiteral());
            if (i instanceof ReferenceInstruction) out.append(' ').append(((ReferenceInstruction) i).getReference());
        }
        return out.toString();
    }

    private static List<ClassDef> read(File apk) throws IOException {
        List<ClassDef> classes = new ArrayList<>();
        try (ZipFile zip = new ZipFile(apk)) {
            for (var entry : Collections.list(zip.entries())) if (entry.getName().matches("classes\\d*\\.dex"))
                try (InputStream in = new BufferedInputStream(zip.getInputStream(entry))) { classes.addAll(DexBackedDexFile.fromInputStream(null, in).getClasses()); }
        }
        return classes;
    }
    private static void same(String what, String expected, String actual) { check(expected.equals(actual), what + ": expected " + expected + ", resolved " + actual); }
    private static void check(boolean ok, String message) {
        if (!ok) { failures++; System.out.println("FAIL: " + message); }
    }
}
