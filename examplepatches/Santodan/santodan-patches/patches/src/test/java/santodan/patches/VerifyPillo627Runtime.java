package santodan.patches;

import software.santodan.extension.pillobackup.LocalArchive;
import software.santodan.extension.pillosummary.PilloWeightSummary627;
import java.io.*;
import java.lang.reflect.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;
import javax.tools.ToolProvider;

/** Host checks for version isolation, renderer cleanup, and observer lifecycle. */
public final class VerifyPillo627Runtime {
    static void check(boolean condition, String message) { if (!condition) throw new AssertionError(message); }
    public static final class Job {
        int cancelled;
        public void b(java.util.concurrent.CancellationException ignored) { cancelled++; }
    }
    public static final class Model {
        final Job job = new Job();
        int starts;
        boolean fail;
        public Job initialize(android.content.Context host, String profile, Object metric) {
            starts++;
            if (fail) throw new IllegalStateException("native initialize failed");
            return job;
        }
    }
    public static final class Profile {
        final String id;
        Profile(String id) { this.id = id; }
        public String getUserProfileId() { return id; }
    }
    static void source(Path root, String name, String text) throws IOException {
        Path file = root.resolve(name); Files.createDirectories(file.getParent()); Files.writeString(file, text);
    }
    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory(Path.of(args[0]), "pillo-627-runtime-");
        try {
            Path database = root.resolve("pillo.db"); Files.writeString(database, "database bytes");
            Map<String, File> roots = Map.of("database", database.toFile());
            File archive = root.resolve("backup.zip").toFile();
            LocalArchive.write(archive, roots, "0.6.27");
            File stage = root.resolve("restore").toFile();
            check(LocalArchive.extract(archive, stage, "0.6.27").getString("appVersion").equals("0.6.27"), "Wrong backup version");
            check(Files.readString(stage.toPath().resolve("data/database")).equals("database bytes"), "Archive bytes changed");
            File wrong = root.resolve("wrong-version").toFile();
            try { LocalArchive.extract(archive, wrong, "0.6.20"); throw new AssertionError("Accepted incompatible archive"); }
            catch (IOException expected) { check(!wrong.exists(), "Rejected archive left staged files"); }
            File legacy = root.resolve("legacy.zip").toFile();
            LocalArchive.write(legacy, roots, "0.6.20");
            File legacyStage = root.resolve("legacy-stage").toFile();
            check(LocalArchive.extract(legacy, legacyStage, "0.6.27", "0.6.20").getString("appVersion").equals("0.6.20"), "Approved migration source rejected");
            check(Files.readString(legacyStage.toPath().resolve("data/database")).equals("database bytes"), "Migration extraction changed source bytes");
            File unsupported = root.resolve("unsupported.zip").toFile();
            LocalArchive.write(unsupported, roots, "0.6.19");
            File unsupportedStage = root.resolve("unsupported-stage").toFile();
            try { LocalArchive.extract(unsupported, unsupportedStage, "0.6.27", "0.6.20"); throw new AssertionError("Accepted unsupported source version"); }
            catch (IOException expected) { check(!unsupportedStage.exists(), "Unsupported source left staged files"); }
            System.out.println("PASS: 0.6.27 archive round-trip, version isolation, rejected staging cleanup");

            verifyAnyVersion(archive, root);

            Path stubs = root.resolve("stubs"); Files.createDirectories(stubs);
            source(stubs, "g3/n0.java", "package g3; public interface n0 { void dispose(); }");
            source(stubs, "xyz/rtrvr/pillo/ui/tracker/common/components/weight/WeightLineChartKt.java",
                "package xyz.rtrvr.pillo.ui.tracker.common.components.weight; public class WeightLineChartKt {" +
                "public static Runnable callback; public static Object WeightLineChart_TN_CM5M$lambda$12$0(" +
                "Object a,Object b,Object c,Object d,Object e,float f,Object g,float h,float i,float j,boolean k,Object l,Object m,int n) {" +
                "callback.run(); return null; }}");
            Pillo627ImportFixture.prepare(stubs);
            List<String> compile = new ArrayList<>(List.of("-d", stubs.toString(), "-classpath", System.getProperty("java.class.path")));
            try (var paths = Files.walk(stubs)) { paths.filter(p -> p.toString().endsWith(".java")).forEach(p -> compile.add(p.toString())); }
            int result = ToolProvider.getSystemJavaCompiler().run(null, null, null, compile.toArray(new String[0]));
            check(result == 0, "Native stub compilation failed");
            Pillo627ImportFixture.renameUiMethods(stubs);
            URL classes = PilloWeightSummary627.class.getProtectionDomain().getCodeSource().getLocation();
            try (URLClassLoader loader = new URLClassLoader(new URL[]{stubs.toUri().toURL(), classes}, VerifyPillo627Runtime.class.getClassLoader()) {
                @Override protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
                    if (Pillo627ImportFixture.child(name) || name.endsWith(".NativeNames") || name.contains("PilloWeightSummary627") || name.contains("PilloProgressWeight627") || name.equals("g3.n0") || name.endsWith("WeightLineChartKt")) {
                        Class<?> type = findLoadedClass(name);
                        if (type == null) type = findClass(name);
                        if (resolve) resolveClass(type);
                        return type;
                    }
                    return super.loadClass(name, resolve);
                }
            }) {
                Class<?> progress = loader.loadClass("software.santodan.extension.pillosummary.PilloProgressWeight627");
                Method observer = progress.getDeclaredMethod("observer", Object.class, android.content.Context.class, Object.class, String.class);
                observer.setAccessible(true);
                Model model = new Model();
                Object effect = observer.invoke(null, model, null, new Object(), "g3.n0");
                Object disposable = Class.forName("kotlin.jvm.functions.Function1").getMethod("invoke", Object.class).invoke(effect, new Object());
                check(model.starts == 1, "Observer did not initialize native reading model");
                Method dispose = loader.loadClass("g3.n0").getMethod("dispose");
                dispose.invoke(disposable); dispose.invoke(disposable);
                check(model.job.cancelled == 1, "Observer cancellation was not idempotent");
                model.fail = true;
                try { Class.forName("kotlin.jvm.functions.Function1").getMethod("invoke", Object.class).invoke(effect, new Object()); throw new AssertionError("Swallowed native failure"); }
                catch (InvocationTargetException expected) { /* Failure reaches the composition caller. */ }
                Method profile = progress.getDeclaredMethod("chartProfileId", Object.class); profile.setAccessible(true);
                check(profile.invoke(null, new Object[]{null}) == null, "Null profile changed");
                check(profile.invoke(null, new Profile("family")).equals("family"), "Selected profile lost");
                try { profile.invoke(null, new Profile("")); throw new AssertionError("Accepted empty profile sentinel"); }
                catch (InvocationTargetException expected) { }
                System.out.println("PASS: native observer initialization/failure, one-time cancellation, selected-profile contract");
                verifyRenamedNames(summary(loader));

                Class<?> summary = loader.loadClass("software.santodan.extension.pillosummary.PilloWeightSummary627");
                Field rendering = summary.getDeclaredField("rendering"); rendering.setAccessible(true);
                @SuppressWarnings("unchecked") ThreadLocal<Object> state = (ThreadLocal<Object>) rendering.get(null);
                Object previous = new Object(), records = new Object(), unit = new Object(); state.set(previous);
                Class<?> chart = loader.loadClass("xyz.rtrvr.pillo.ui.tracker.common.components.weight.WeightLineChartKt");
                chart.getField("callback").set(null, (Runnable) () -> {
                    Object[] captured = (Object[]) state.get();
                    check(captured[0] == records && captured[1] == unit, "Renderer lost native state/unit");
                    throw new IllegalStateException("native render failed");
                });
                Method render = Arrays.stream(summary.getMethods()).filter(m -> m.getName().equals("render")).findFirst().orElseThrow();
                try { render.invoke(null, null, unit, null, null, null, 0f, null, 0f, 0f, 0f, false, records, null, 0); throw new AssertionError("Swallowed render failure"); }
                catch (InvocationTargetException expected) { }
                check(state.get() == previous, "Renderer leaked profile state after exception"); state.remove();
                check(PilloWeightSummary627.format(PilloWeightSummary627.delta(List.of(110.7, 105.0), false)).equals("-5.7"), "Signed total changed");
                check(PilloWeightSummary627.takeLast(2, List.of(1,2,3)).equals(List.of(2,3)), "Reordered native takeLast arguments changed history");
                System.out.println("PASS: explicit render captures, exception cleanup, signed totals, reordered takeLast ABI");
                Class<?> importer = loader.loadClass("software.santodan.extension.pilloweight.PilloWeightImport627");
                verifyWeightFooter(loader, importer);
                Method save = importer.getDeclaredMethod("importEntries", List.class, String.class); save.setAccessible(true);
                var entries = software.santodan.extension.pilloweight.WeightBackup.parse("{\"weights\":[{\"date\":1751583600000,\"weight\":105},{\"date\":1751683600000,\"weight\":104}]}", true);
                check(save.invoke(null, entries, "owner").equals(2), "Asynchronous import failed");
                check(save.invoke(null, entries, "owner").equals(0), "Reimport duplicated records");
                check(save.invoke(null, entries, "family").equals(2), "Family profile did not remain separate");
                Object repository = loader.loadClass("xyz.rtrvr.pillo.data.persistence.database.AppDatabaseManager").getField("repo").get(null);
                Class<?> repo = repository.getClass();
                repo.getField("failAfter").setInt(repository, 5);
                try { save.invoke(null, entries, "partial"); throw new AssertionError("Partial failure swallowed"); }
                catch (InvocationTargetException expected) { check(expected.getCause().getMessage().contains("Saved 1 of 2"), "Partial progress lost"); }
                repo.getField("failAfter").setInt(repository, 999);
                check(save.invoke(null, entries, "partial").equals(1), "Retry did not skip saved record");
                repo.getField("reject").setBoolean(repository, true);
                try { save.invoke(null, entries, "rejected"); throw new AssertionError("Unconfirmed write accepted"); }
                catch (InvocationTargetException expected) { check(expected.getCause().getMessage().contains("Saved 0 of 2"), "Write rejection lost"); }
                System.out.println("PASS: 0.6.27 firstOnIO/suspend ABI, asynchronous writes, duplicates, profiles, partial retry and write rejection");
            }
        } finally { LocalArchive.delete(root.toFile()); }
    }
    /** The version-free restore accepts any version tag and leaves the decision to the staged schema. */
    private static void verifyAnyVersion(File archive, Path root) throws Exception {
        Method extract = LocalArchive.class.getDeclaredMethod("extractAny", File.class, File.class); extract.setAccessible(true);
        File future = root.resolve("future.zip").toFile();
        LocalArchive.write(future, Map.of("database", root.resolve("pillo.db").toFile()), "9.8.7");
        Object manifest = extract.invoke(null, future, root.resolve("future-stage").toFile());
        check(((org.json.JSONObject) manifest).getString("appVersion").equals("9.8.7"), "Unknown version tag rejected");
        Class<?> migration = Class.forName("software.santodan.extension.pillobackup.PilloRestoreMigration627");
        Method upgradable = migration.getDeclaredMethod("requireUpgradable", String.class, int.class, int.class, int.class); upgradable.setAccessible(true);
        for (int source : new int[]{51, 60, 62}) upgradable.invoke(null, "x", source, 51, 62);
        for (int source : new int[]{50, 63}) try { upgradable.invoke(null, "x", source, 51, 62); throw new AssertionError("Accepted schema " + source); }
            catch (InvocationTargetException expected) { check(expected.getCause() instanceof IOException, "Schema rejection type"); }
        for (String runtime : List.of("pillobackup", "pilloweight", "pillosummary")) {
            Class<?> names = Class.forName("software.santodan.extension." + runtime + ".NativeNames");
            Method type = names.getDeclaredMethod("type", String.class), member = names.getDeclaredMethod("member", String.class, String.class);
            type.setAccessible(true); member.setAccessible(true);
            check(type.invoke(null, "g3.v").equals("g3.v") && member.invoke(null, "g3.v", "k").equals("k"), "Empty table changed a name");
            Field table = names.getDeclaredField("names"); table.setAccessible(true);
            Method parse = names.getDeclaredMethod("parse", String.class); parse.setAccessible(true);
            Object previous = table.get(null);
            table.set(null, parse.invoke(null, "g3.v=q.z\ng3.v.k=w\n#schema.version=70\n"));
            try {
                check(type.invoke(null, "g3.v").equals("q.z") && member.invoke(null, "g3.v", "k").equals("w"), "Resolved name ignored");
                try { type.invoke(null, "g3.q"); throw new AssertionError("Unresolved name guessed"); }
                catch (InvocationTargetException expected) { check(expected.getCause() instanceof IllegalStateException, "Unresolved name type"); }
            } finally { table.set(null, previous); }
        }
        System.out.println("PASS: any-version archive tags, schema range, resolved names and unresolved-name failure");
    }
    private static Class<?> summary(ClassLoader loader) throws Exception {
        return loader.loadClass("software.santodan.extension.pillosummary.PilloWeightSummary627");
    }
    /** The release is identified by the native ComposerImpl name; unknown runtimes fail closed. */
    private static void verifyRenamedNames(Class<?> summary) throws Exception {
        Method owner = summary.getDeclaredMethod("owner", Object.class, String.class); owner.setAccessible(true);
        Method member = summary.getDeclaredMethod("member", Object.class, String.class, String.class); member.setAccessible(true);
        Object old = new g3.v();
        Method names = summary.getDeclaredMethod("names", String.class); names.setAccessible(true);
        // 0.6.30 and 0.6.31 share the ComposerImpl name; the type of the local-context field differs.
        Map<?, ?> v630 = (Map<?, ?>) names.invoke(null, "e3.k3"), v631 = (Map<?, ?>) names.invoke(null, "e3.l3");
        String[][] owners = {{"g3.q0", "e3.p0"}, {"g3.u1", "e3.t1"}, {"g3.n0", "e3.m0"}, {"s3.p", "q3.p"},
            {"z0.l", "k0.h"}, {"kotlin.comparisons.ComparisonsKt", "l8.d"}};
        for (String[] pair : owners) {
            check(owner.invoke(null, old, pair[0]).equals(pair[0]), "0.6.27 owner changed: " + pair[0]);
            check(pair[1].equals(v630.get(pair[0])), "0.6.30 owner not renamed: " + pair[0]);
        }
        check(member.invoke(null, old, "z0.l", "c").equals("c") && "b".equals(v630.get("z0.l.c")), "LazyColumn name");
        check(member.invoke(null, old, "kotlin.comparisons.ComparisonsKt", "t").equals("t")
            && "v".equals(v630.get("kotlin.comparisons.ComparisonsKt.t")), "collectAsState name");
        // An e3 composer without readable native locals must fail closed, not guess a release.
        try { owner.invoke(null, new e3.v(), "g3.q0"); throw new AssertionError("Guessed a release"); }
        catch (InvocationTargetException expected) { check(expected.getCause() instanceof IllegalStateException, "Missing locals error type"); }
        check(v630.get("z0.l").equals("k0.h") && v631.get("z0.l").equals("i4.c") && v631.get("z0.l.c").equals("a"), "0.6.31 LazyColumn name");
        check(v631.get("kotlin.comparisons.ComparisonsKt").equals("jx.a")
            && v631.get("kotlin.comparisons.ComparisonsKt.t").equals("q"), "0.6.31 collectAsState name");
        for (String same : List.of("g3.q0", "g3.u1", "g3.n0", "s3.p")) check(v631.get(same).equals(v630.get(same)), "0.6.31 " + same);
        try { names.invoke(null, "e3.m3"); throw new AssertionError("Accepted unknown Compose locals"); }
        catch (InvocationTargetException expected) { check(expected.getCause() instanceof IllegalStateException, "Unknown locals error type"); }
        try { owner.invoke(null, new Object(), "g3.q0"); throw new AssertionError("Accepted an unknown Compose runtime"); }
        catch (InvocationTargetException expected) { check(expected.getCause() instanceof IllegalStateException, "Unknown runtime error type"); }
        System.out.println("PASS: 0.6.27 names unchanged, 0.6.30/0.6.31 R8 renames selected by the Compose runtime, unknown runtime rejected");
    }
    private static void verifyWeightFooter(ClassLoader loader, Class<?> importer) throws Exception {
        Method footer = importer.getMethod("footer", Object.class, Object.class, Object.class,
            boolean.class, boolean.class, String.class, Object.class, int.class, int.class);
        Class<?> button = loader.loadClass("xyz.rtrvr.pillo.ui.components.buttons.ButtonsKt");
        Class<?> bar = loader.loadClass("xyz.rtrvr.pillo.ui.tracker.common.components.LoggingBottomBarKt");
        Object modifier = new Object(), composer = new Object();
        int[] clicks = {0, 0};
        kotlin.jvm.functions.Function0<Object> back = () -> { clicks[0]++; return null; };
        kotlin.jvm.functions.Function0<Object> next = () -> { clicks[1]++; return null; };
        for (boolean previous : List.of(false, true)) for (boolean enabled : List.of(false, true)) {
            footer.invoke(null, modifier, back, next, previous, enabled, "Save weight", composer, 123456, 17);
            Object[] args = (Object[]) bar.getField("args").get(null);
            check(args[0] == modifier && args[1] == back && args[2] == next && args[6] == composer,
                "Footer lost native modifier, callbacks or composition context");
            check(args[3].equals(previous) && args[4].equals(enabled) && args[5].equals("Save weight")
                && args[7].equals(0) && args[8].equals(17), "Footer changed native logging state/defaults");
            ((kotlin.jvm.functions.Function0<?>) args[1]).invoke();
            ((kotlin.jvm.functions.Function0<?>) args[2]).invoke();
            Object importClick = button.getField("click").get(null);
            check(((kotlin.jvm.functions.Function0<?>) importClick).invoke() != null, "Missing import action Unit");
        }
        check(button.getField("draws").getInt(null) == 4 && bar.getField("draws").getInt(null) == 4
            && clicks[0] == 4 && clicks[1] == 4, "Footer or native actions did not render/run on recomposition");
        RuntimeException failure = new IllegalStateException("native button failure");
        button.getField("failure").set(null, failure);
        try {
            footer.invoke(null, modifier, back, next, false, true, "Save weight", composer, 0, 0);
            throw new AssertionError("Swallowed native rendering failure");
        } catch (InvocationTargetException expected) {
            Throwable cause = expected;
            while (cause.getCause() != null) cause = cause.getCause();
            check(cause == failure, "Rendering failure lost its original cause");
        }
        check(bar.getField("draws").getInt(null) == 4, "Rendered native bar after button failure");
        System.out.println("PASS: weight footer renders text-only button with native colors; recomposition, native enabled/back/save state and failure propagation");
    }
}
