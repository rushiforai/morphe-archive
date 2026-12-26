package tools.sites;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.MethodHandleType;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.builder.BuilderInstruction;
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10t;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction30t;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22c;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22t;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedClassDef;
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.MethodImplementation;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.immutable.ImmutableAnnotation;
import com.android.tools.smali.dexlib2.immutable.ImmutableAnnotationElement;
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef;
import com.android.tools.smali.dexlib2.immutable.ImmutableDexFile;
import com.android.tools.smali.dexlib2.immutable.ImmutableField;
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod;
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableCallSiteReference;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodHandleReference;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodProtoReference;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference;
import com.android.tools.smali.dexlib2.immutable.value.ImmutableArrayEncodedValue;
import com.android.tools.smali.dexlib2.immutable.value.ImmutableStringEncodedValue;
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore;
import com.android.tools.smali.dexlib2.writer.pool.DexPool;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.UnaryOperator;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * `tools/sites selftest APK`: the checker against the committed inventory (positive control), one mutation at a
 * time of the ledger and routing record, DEX drift on a dexlib2-rewritten copy of the input's sixth DEX, and a
 * synthetic DEX that holds every site kind, the scanner rules of ruling Q2, the hashed snapshot, the route, login-off
 * and census records, and the input preconditions on re-encoded classes behind the test-only overlay. Each negative
 * case must fail with its own rule area (and, where the rule has one, its own message), not merely fail.
 */
public final class TestMain {
    private static final Path SITES = Path.of("inventory/0.3.18/sites.json");
    private static final Path ROUTING = Path.of("inventory/routing.md");

    private int passed;
    private final List<String> failed = new ArrayList<>();

    private TestMain() {}

    public static void main(String[] args) throws Exception {
        if (args.length != 2 || !args[0].equals("selftest")) {
            System.err.println("usage: tools/sites selftest APK");
            System.exit(2);
        }
        TestMain test = new TestMain();
        test.run(Path.of(args[1]));
        System.out.println("selftest: passed=" + test.passed + " failed=" + test.failed.size());
        for (String name : test.failed) System.out.println("selftest: FAILED " + name);
        System.exit(test.failed.isEmpty() ? 0 : 1);
    }

    private void run(Path apk) throws Exception {
        Input input = Main.standardInput(apk);
        byte[] committed = Files.readAllBytes(SITES);
        String routing = Files.readString(ROUTING, StandardCharsets.UTF_8);
        Ledger ledger = Ledger.parse(committed);
        Map<String, byte[]> entries = entries(apk);

        // Positive control and canonical form.
        positive("committed inventory", input, ledger, routing);
        expect("canonical serialization", new String(committed, StandardCharsets.UTF_8).equals(write(ledger)));

        Ledger.Site rename = first(ledger, s -> s.decision().equals("rename") && Pins.PHYSICAL.contains(s.kind()));
        Ledger.Site keep = first(ledger, s -> s.decision().equals("keep") && s.kind().equals("const-string") && ledger.sites.stream().filter(o -> o.group().equals(s.group())).count() == 1);
        Ledger.Site observation = first(ledger, s -> s.kind().equals("constructed"));

        // Rows: missing, duplicate, changed, shifted, extra.
        negative("missing site row", "missing", input, edit(ledger, sites -> without(sites, rename)), routing);
        negative("missing observation row", "missing", input, edit(ledger, sites -> without(sites, observation)), routing);
        negative("duplicate site row", "sites", input, writeRaw(ledger, sites -> duplicated(sites, keep)), routing);
        negative("changed before", "changed", input, edit(ledger, sites -> replaced(sites, keep, with(keep, "before", "org.microg.gms", "org.microg.gms"))), routing);
        negative("changed ordinal", "sites", input, edit(ledger, sites -> replaced(sites, keep, with(keep, "ordinal", "7", null))), routing);
        negative("wrong rename target", "target", input, edit(ledger, sites -> replaced(sites, rename, with(rename, "after", "app.revanced.wrong", null))), routing);
        negative("rename turned keep", "counts", input, edit(ledger, sites -> replaced(sites, rename, with(rename, "keep", null, null))), routing);
        negative("wrong derived value", "target", input, edit(ledger, sites -> replaced(sites, observation, with(observation, "after", observation.after() + ".x", null))), routing);
        negative("shifted locator", "missing", input, edit(ledger, sites -> replaced(sites, keep, with(keep, "locator", shift(keep.locator()), null))), routing);
        negative("extra fabricated row", "extra", input, edit(ledger, sites -> added(sites, with(keep, "member", "fabricated()V", null))), routing);
        negative("unsorted rows", "sites", input, writeRaw(ledger, sites -> swapped(sites)), routing);

        // Counts: one row, one value, a whole family, totals.
        negative("missing count row", "counts", input, writeCounts(ledger, counts -> counts.subList(1, counts.size())), routing);
        negative("changed count before", "counts", input, writeCounts(ledger, counts -> bumped(counts, true)), routing);
        negative("changed count after", "counts", input, writeCounts(ledger, counts -> bumped(counts, false)), routing);
        negative("missing count family", "counts", input, writeCounts(ledger, counts -> counts.stream().filter(c -> !c.value().equals("com.google.work")).toList()), routing);
        negative("extra count value", "counts", input, writeCounts(ledger, counts -> withExtraValue(counts)), routing);

        // Schema and JSON strictness.
        String text = write(ledger);
        negative("unknown field", "sites", input, text.replaceFirst("\"evidence\":", "\"extra\":\"x\",\"evidence\":"), routing);
        negative("null value", "json", input, text.replaceFirst("\"reason\":\"[^\"]*\"", "\"reason\":null"), routing);
        negative("duplicate JSON key", "json", input, text.replaceFirst("\"launch\":", "\"launch\":\"unknown\",\"launch\":"), routing);
        negative("empty string", "sites", input, text.replaceFirst("\"reason\":\"[^\"]*\"", "\"reason\":\"\""), routing);
        negative("schema 2", "root", input, text.replaceFirst("\"schema\":1", "\"schema\":2"), routing);
        negative("trailing data", "json", input, text + "{}", routing);
        negative("keep with different after", "sites", input, text.replaceFirst("\"decision\":\"rename\"", "\"decision\":\"keep\""), routing);
        negative("wrong input binding", "binding", input, text.replace(ledger.inputSha256, "0".repeat(64)), routing);
        negative("unknown launch", "sites", input, text.replaceFirst("\"launch\":\"[a-z]+\"", "\"launch\":\"maybe\""), routing);

        // Routing record.
        String anchor = keep.evidence().substring("routing.md#".length());
        negative("missing anchor", "routing", input, text, routing.replace("<a id=\"" + anchor + "\"></a>", ""));
        negative("unlisted row", "routing", input, text, routing.replace(Check.listing(keep.dex(), keep.cls(), keep.member(), keep.kind(), keep.locator()), "`unlisted`"));
        negative("duplicate anchor", "routing", input, text, routing + "\n<a id=\"" + anchor + "\"></a>\n");

        // Split row (ruling resources-5): ledger mutants through the whole check, admissibility mutants directly.
        split(input, ledger, routing, entries);

        // Ruling Q2 regressions, the hashed snapshot, the records and the input preconditions.
        q2(input, ledger, entries);
        snapshot(apk, ledger, routing);
        records(input, text, routing);
        preconditions(input);

        // DEX drift on a rewritten sixth DEX, bound to its own hash by the test only.
        byte[] inserted = rewriteClasses6(entries.get("classes6.dex"), "com.google.android.gms");
        Input drift = replaced(entries, "classes6.dex", inserted);
        String driftText = text.replace(ledger.inputSha256, drift.sha256);
        negative("drift: added site", "missing", drift, driftText, routing);
        Scan driftScan = Scan.of(drift, Domain.of(drift));
        Scan.Found added = driftScan.found.stream().filter(f -> f.dex().equals("classes6.dex")).findFirst().orElseThrow();
        Ledger.Site addedRow = new Ledger.Site(added.dex(), added.cls(), added.member(), added.kind(), 0, added.locator(), "com.google", "com.google", "keep", "test", "unknown", keep.evidence());
        String changedText = write(Ledger.parse(driftText.getBytes(StandardCharsets.UTF_8)), sites -> added(sites, addedRow), null);
        negative("drift: changed value", "changed", drift, changedText, routing);

        // Synthetic DEX with every kind, scanned in place of the sixth DEX.
        synthetic(entries, Domain.of(input));
    }

    // ---- split ----

    private void split(Input input, Ledger ledger, String routing, Map<String, byte[]> entries) throws IOException {
        Ledger.Site split = first(ledger, s -> s.kind().equals(Pins.SPLIT));
        String id = split.evidence().substring("routing.md#".length());
        String section = section(routing, id);
        Ledger.Site source = first(ledger, s -> s.dex().equals(split.dex()) && s.cls().equals(split.cls()) && s.member().equals(split.member()) && s.kind().equals("const-string") && s.locator().equals("insn/21"));

        negative("split: missing row", "split", input, edit(ledger, sites -> without(sites, split)), routing);
        negative("split: wrong from", "split", input, edit(ledger, sites -> replaced(sites, split, with(split, "locator", "insn/141/from/20", null))), routing);
        negative("split: rename consumer before N", "split", input, edit(ledger, sites -> replaced(sites, split, with(split, "locator", "insn/145/from/21", null))), routing);
        negative("split: wrong after", "split", input, edit(ledger, sites -> replaced(sites, split, with(split, "after", "app.revanced.wrong", null))), routing);
        negative("split: source not kept", "split", input, edit(ledger, sites -> without(sites, source)), routing);
        negative("split: consumers not listed", "split", input, write(ledger), routing.replace("keep=insn/55 rename=insn/141,insn/145", "keep=insn/55 rename=insn/141"));

        // The same admissibility rules without the pin, on the input itself, each failing on its own message.
        // The anchor listing names the mutant key, so each case fails on its own rule, not on a missing listing.
        for (String[] c : new String[][] {
                {"wrong from", "insn/141/from/20", "M does not load the literal"},
                {"rename consumer before N", "insn/145/from/21", "anchor consumers differ from the input"},
                {"N not a consumer", "insn/142/from/21", "N is not a read of the register"}}) {
            directSplit("split direct: " + c[0], input, with(split, "locator", c[1], null), section.replace("split insn/141/from/21 ", "split " + c[1] + " "), c[2]);
        }

        // DEX mutants of the split member alone, in a one-class classes5 (ruling Q5), N unshifted in each.
        String[][] mutants = {
                {"none", "one-class control", null},
                {"between", "register write strictly between M and N", "insn/56 also writes the register"},
                {"write", "register write after N", "insn/146 also writes the register"},
                {"wide", "wide write covering the register", "insn/146 also writes the register"},
                {"try", "try boundary at N", "N is a try boundary"},
                {"handler", "handler target at N", "N is a branch, switch or handler target"},
                {"branch", "branch target at N", "N is a branch, switch or handler target"}};
        for (String[] c : mutants) {
            directSplit("split direct: " + c[1], replaced(entries, "classes5.dex", rewriteSplit(entries.get("classes5.dex"), c[0])), split, section, c[2]);
        }
    }

    /** [fragment] null: admissible; otherwise the split area and a message containing [fragment]. */
    private void directSplit(String name, Input input, Ledger.Site site, String section, String fragment) {
        try {
            Split.verify(input, site, section);
            System.out.println("selftest: " + name + " -> admissible");
            expect(name, fragment == null);
        } catch (Ledger.Invalid e) {
            System.out.println("selftest: " + name + " -> " + e.getMessage());
            expect(name, fragment != null && e.area.equals("split") && e.getMessage().contains(fragment));
        }
    }

    private static String section(String routing, String id) {
        String open = "<a id=\"" + id + "\"></a>";
        int start = routing.indexOf(open);
        if (start < 0) throw new IllegalStateException("no anchor " + id);
        int end = routing.indexOf("<a id=\"", start + open.length());
        return routing.substring(start + open.length(), end < 0 ? routing.length() : end);
    }

    /**
     * classes5 reduced to the split member's class, with its member changed by [mode]: `none`; `between` (insn/56, a
     * load of v2, replaced by const/4 v6: indexes unchanged); `write` (const/4 v6 inserted after insn/145); `wide`
     * (const-wide/16 v5 inserted after insn/145); `try` (a catch-all range [141,142) to the handler at insn/89);
     * `handler` (a catch-all range [145,146) whose handler is insn/141); `branch` (goto/32 to insn/141 appended).
     * Only Split reads this copy.
     */
    private static byte[] rewriteSplit(byte[] original, String mode) throws IOException {
        DexBackedDexFile dex = DexBackedDexFile.fromInputStream(null, new ByteArrayInputStream(original));
        for (ClassDef classDef : dex.getClasses()) {
            if (!classDef.getType().equals(Pins.SPLIT_ROW.get(1))) continue;
            List<Method> methods = new ArrayList<>();
            boolean done = false;
            for (Method method : classDef.getMethods()) {
                String member = method.getName() + "(" + String.join("", method.getParameterTypes()) + ")" + method.getReturnType();
                if (!member.equals(Pins.SPLIT_ROW.get(2))) {
                    methods.add(method);
                    continue;
                }
                MutableMethodImplementation mutable = new MutableMethodImplementation(method.getImplementation());
                switch (mode) {
                    case "none" -> {}
                    case "between" -> mutable.replaceInstruction(56, new BuilderInstruction11n(Opcode.CONST_4, 6, 0));
                    case "write" -> mutable.addInstruction(146, new BuilderInstruction11n(Opcode.CONST_4, 6, 0));
                    case "try" -> mutable.addCatch(mutable.newLabelForIndex(141), mutable.newLabelForIndex(142), mutable.newLabelForIndex(89));
                    case "handler" -> mutable.addCatch(mutable.newLabelForIndex(145), mutable.newLabelForIndex(146), mutable.newLabelForIndex(141));
                    case "wide" -> mutable.addInstruction(146, new com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21s(Opcode.CONST_WIDE_16, 5, 0));
                    case "branch" -> mutable.addInstruction(new BuilderInstruction30t(Opcode.GOTO_32, mutable.newLabelForIndex(141)));
                    default -> throw new IllegalArgumentException(mode);
                }
                methods.add(new ImmutableMethod(method.getDefiningClass(), method.getName(), method.getParameters(), method.getReturnType(), method.getAccessFlags(), method.getAnnotations(), method.getHiddenApiRestrictions(), mutable));
                done = true;
            }
            if (!done) throw new IllegalStateException("split member not found");
            ClassDef copy = new ImmutableClassDef(classDef.getType(), classDef.getAccessFlags(), classDef.getSuperclass(), classDef.getInterfaces(), classDef.getSourceFile(), classDef.getAnnotations(), classDef.getFields(), methods);
            return write(List.of(copy), dex.getOpcodes());
        }
        throw new IllegalStateException("split class not found");
    }

    // ---- ruling Q2: scanner rules on the input and on a synthetic DEX ----

    private void q2(Input input, Ledger ledger, Map<String, byte[]> entries) throws IOException {
        Domain domain = Domain.of(input);
        Scan scan = Scan.of(input, domain);

        // (i) UserAgent.getQuicUserAgentIdFrom: its builder escapes, so no constructed row; listed as opaque related.
        String ua = "Lorg/chromium/net/impl/UserAgent;";
        String uaMember = "getQuicUserAgentIdFrom(Landroid/content/Context;)Ljava/lang/String;";
        boolean noRow = scan.found.stream().noneMatch(f -> f.cls().equals(ua) && f.member().equals(uaMember))
                && ledger.sites.stream().noneMatch(s -> s.cls().equals(ua) && s.member().equals(uaMember));
        boolean opaque = scan.related.stream().anyMatch(r -> r.dex().equals("classes5.dex") && r.cls().equals(ua) && r.member().equals(uaMember)
                && r.locator().equals("insn/6") && r.sink().equals("StringBuilder.toString (opaque)"));
        expect("Q2 (i) UserAgent: no constructed row, related opaque at insn/6", noRow && opaque);

        // (ii) SettingsContract: exactly one observation, getAuthority insn/39 from the default at insn/30 and insn/37.
        String sc = "Lorg/microg/gms/settings/SettingsContract;";
        List<String> observations = scan.found.stream().filter(f -> f.cls().equals(sc) && !Pins.PHYSICAL.contains(f.kind()))
                .map(f -> String.join(" ", f.dex(), f.member(), f.kind(), f.locator(), f.before(), parts(f.parts()))).toList();
        List<String> want = List.of(String.join(" ", "classes5.dex", "getAuthority(Landroid/content/Context;)Ljava/lang/String;", "constructed", "insn/39",
                "com.google.android.gms.microg.settings", "default@insn/30=com.google.android.gms+const@insn/37=.microg.settings"));
        expect("Q2 (ii) SettingsContract: exactly the insn/39 observation", observations.equals(want));
        if (!observations.equals(want)) System.out.println("selftest: Q2 (ii) got " + observations);

        // (iii) synthetic: an escaping builder, a followed static appender, a Bundle default, an unresolved receiver.
        String cls = "Ltest/invalid/Rules;";
        String m = "(Landroid/content/Context;)V";
        TreeSet<String> got = new TreeSet<>();
        TreeSet<String> related = new TreeSet<>();
        Scan rules = Scan.of(replaced(entries, "classes6.dex", rulesDex(cls)), domain);
        for (Scan.Found f : rules.found) {
            if (f.dex().equals("classes6.dex") && !Pins.PHYSICAL.contains(f.kind())) got.add(String.join(" ", f.member(), f.kind(), f.locator(), f.before(), parts(f.parts())));
        }
        for (Scan.Related r : rules.related) if (r.dex().equals("classes6.dex")) related.add(r.member() + " " + r.locator() + " " + r.sink());
        String help = ">" + cls + "->help(Ljava/lang/StringBuilder;)V/insn/";
        expect("Q2 (iii) builder to an unresolvable static helper: no observation", got.stream().noneMatch(s -> s.startsWith("escape" + m))
                && related.contains("escape" + m + " insn/8 StringBuilder.toString (opaque)"));
        expect("Q2 (iii) straight-line static appender: concatenated value", got.contains(String.join(" ", "follow" + m, "constructed", "insn/6",
                "com.google.android.gms.fileprovider", "package@insn/2=com.google.android.gms+const@insn/5" + help + "0=.file+const@insn/5" + help + "2=provider")));
        expect("Q2 (iii) Bundle.getString(absent key, getPackageName()) + suffix: observation", got.contains(String.join(" ", "bundle" + m, "constructed", "insn/7",
                "com.google.android.gms.fileprovider", "default@insn/2=com.google.android.gms+const@insn/6=.fileprovider")));
        expect("Q2 (iii) Bundle default of an unresolved receiver: related only", got.stream().noneMatch(s -> s.startsWith("other" + m))
                && related.stream().anyMatch(s -> s.startsWith("other" + m + " insn/4 Bundle.getString default (receiver")));
        if (got.size() != 2) System.out.println("selftest: Q2 (iii) got " + got + " related " + related);
    }

    private static String parts(List<Scan.Part> parts) {
        List<String> out = new ArrayList<>();
        for (Scan.Part p : parts) out.add(p.source() + "@" + p.locator() + "=" + p.value());
        return String.join("+", out);
    }

    /** One class of four methods (receiver `this`, parameter a Context) and the static appender `help`. */
    private static byte[] rulesDex(String cls) throws IOException {
        ImmutableMethodReference init = method("Ljava/lang/StringBuilder;", "<init>", List.of(), "V");
        ImmutableMethodReference append = method("Ljava/lang/StringBuilder;", "append", List.of("Ljava/lang/String;"), "Ljava/lang/StringBuilder;");
        ImmutableMethodReference toText = method("Ljava/lang/StringBuilder;", "toString", List.of(), "Ljava/lang/String;");
        ImmutableMethodReference packageName = method("Landroid/content/Context;", "getPackageName", List.of(), "Ljava/lang/String;");
        ImmutableMethodReference getString = method("Landroid/os/Bundle;", "getString", List.of("Ljava/lang/String;", "Ljava/lang/String;"), "Ljava/lang/String;");
        ImmutableMethodReference concat = method("Ljava/lang/String;", "concat", List.of("Ljava/lang/String;"), "Ljava/lang/String;");
        List<Method> methods = new ArrayList<>();

        // escape: new StringBuilder().append(getPackageName()); Absent.help(sb); sb.append(".fileprovider").toString()
        for (String name : List.of("escape", "follow")) {
            MutableMethodImplementation code = new MutableMethodImplementation(4);
            code.addInstruction(new BuilderInstruction21c(Opcode.NEW_INSTANCE, 0, new ImmutableTypeReference("Ljava/lang/StringBuilder;")));
            code.addInstruction(new BuilderInstruction35c(Opcode.INVOKE_DIRECT, 1, 0, 0, 0, 0, 0, init));
            code.addInstruction(new BuilderInstruction35c(Opcode.INVOKE_VIRTUAL, 1, 3, 0, 0, 0, 0, packageName));
            code.addInstruction(new BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1));
            code.addInstruction(new BuilderInstruction35c(Opcode.INVOKE_VIRTUAL, 2, 0, 1, 0, 0, 0, append));
            String owner = name.equals("escape") ? "Ltest/invalid/Absent;" : cls;
            code.addInstruction(new BuilderInstruction35c(Opcode.INVOKE_STATIC, 1, 0, 0, 0, 0, 0, method(owner, "help", List.of("Ljava/lang/StringBuilder;"), "V")));
            if (name.equals("escape")) {
                code.addInstruction(new BuilderInstruction21c(Opcode.CONST_STRING, 1, new ImmutableStringReference(".fileprovider")));
                code.addInstruction(new BuilderInstruction35c(Opcode.INVOKE_VIRTUAL, 2, 0, 1, 0, 0, 0, append));
            }
            code.addInstruction(new BuilderInstruction35c(Opcode.INVOKE_VIRTUAL, 1, 0, 0, 0, 0, 0, toText));
            code.addInstruction(new BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0));
            code.addInstruction(new BuilderInstruction10x(Opcode.RETURN_VOID));
            methods.add(contextMethod(cls, name, code));
        }
        // help(sb): sb.append(".file"); sb.append("provider")
        MutableMethodImplementation helper = new MutableMethodImplementation(2);
        helper.addInstruction(new BuilderInstruction21c(Opcode.CONST_STRING, 0, new ImmutableStringReference(".file")));
        helper.addInstruction(new BuilderInstruction35c(Opcode.INVOKE_VIRTUAL, 2, 1, 0, 0, 0, 0, append));
        helper.addInstruction(new BuilderInstruction21c(Opcode.CONST_STRING, 0, new ImmutableStringReference("provider")));
        helper.addInstruction(new BuilderInstruction35c(Opcode.INVOKE_VIRTUAL, 2, 1, 0, 0, 0, 0, append));
        helper.addInstruction(new BuilderInstruction10x(Opcode.RETURN_VOID));
        methods.add(new ImmutableMethod(cls, "help", List.of(new ImmutableMethodParameter("Ljava/lang/StringBuilder;", Set.of(), null)), "V",
                AccessFlags.PUBLIC.getValue() | AccessFlags.STATIC.getValue(), Set.of(), Set.of(), helper));

        // bundle: Bundle.EMPTY.getString("test.invalid.absent", getPackageName()).concat(".fileprovider"); other: a new Bundle
        for (String name : List.of("bundle", "other")) {
            MutableMethodImplementation code = new MutableMethodImplementation(5);
            if (name.equals("bundle")) code.addInstruction(new BuilderInstruction21c(Opcode.SGET_OBJECT, 0, new ImmutableFieldReference("Landroid/os/Bundle;", "EMPTY", "Landroid/os/Bundle;")));
            else code.addInstruction(new BuilderInstruction21c(Opcode.NEW_INSTANCE, 0, new ImmutableTypeReference("Landroid/os/Bundle;")));
            code.addInstruction(new BuilderInstruction21c(Opcode.CONST_STRING, 1, new ImmutableStringReference("test.invalid.absent")));
            code.addInstruction(new BuilderInstruction35c(Opcode.INVOKE_VIRTUAL, 1, 4, 0, 0, 0, 0, packageName));
            code.addInstruction(new BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2));
            code.addInstruction(new BuilderInstruction35c(Opcode.INVOKE_VIRTUAL, 3, 0, 1, 2, 0, 0, getString));
            code.addInstruction(new BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0));
            code.addInstruction(new BuilderInstruction21c(Opcode.CONST_STRING, 1, new ImmutableStringReference(".fileprovider")));
            code.addInstruction(new BuilderInstruction35c(Opcode.INVOKE_VIRTUAL, 2, 0, 1, 0, 0, 0, concat));
            code.addInstruction(new BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0));
            code.addInstruction(new BuilderInstruction10x(Opcode.RETURN_VOID));
            methods.add(contextMethod(cls, name, code));
        }
        ClassDef rules = new ImmutableClassDef(cls, AccessFlags.PUBLIC.getValue(), "Ljava/lang/Object;", null, null, Set.of(), List.of(), methods);
        return write(List.of(rules), Opcodes.forDexVersion(38));
    }

    private static ImmutableMethod contextMethod(String cls, String name, MutableMethodImplementation code) {
        return new ImmutableMethod(cls, name, List.of(new ImmutableMethodParameter("Landroid/content/Context;", Set.of(), null)), "V", AccessFlags.PUBLIC.getValue(), Set.of(), Set.of(), code);
    }

    // ---- hashed snapshot ----

    /** The hashed bytes are the parsed bytes: an altered copy carries its own hash and fails the binding. */
    private void snapshot(Path apk, Ledger ledger, String routing) throws IOException {
        byte[] bytes = Files.readAllBytes(apk);
        Files.createDirectories(Path.of("build"));
        Path dir = Files.createTempDirectory(Path.of("build"), "selftest.");
        try {
            Path copy = dir.resolve("altered.apk");
            byte[] altered = java.util.Arrays.copyOf(bytes, bytes.length + 1);
            Files.write(copy, altered);
            Input read = Input.read(copy);
            expect("snapshot: hash of the parsed bytes", read.sha256.equals(Input.sha256(altered)) && !read.sha256.equals(Pins.INPUT_SHA256));
            fails("snapshot: altered copy is not the standard input", "binding", "APK is not the standard input", () -> Main.standardInput(copy));
            fails("snapshot: altered copy against the ledger", "binding", "inputSha256 differs from the scanned APK", () -> Check.run(read, ledger, routing));
            Path link = dir.resolve("link.apk");
            Files.createSymbolicLink(link, apk.toAbsolutePath());
            boolean refused;
            try {
                Input.read(link);
                refused = false;
            } catch (IOException e) {
                refused = e.getMessage().equals("APK is not a regular file");
            }
            expect("snapshot: symbolic link refused", refused);
        } finally {
            try (var files = Files.list(dir)) {
                for (Path p : files.toList()) Files.delete(p);
            }
            Files.delete(dir);
        }
    }

    // ---- route, login-off and census records ----

    private void records(Input input, String text, String routing) {
        Records.Placement placement = Records.check(routing);
        expect("records: committed placement r040-r044, r045, r046", placement.routes().equals(List.of("r040", "r041", "r042", "r043", "r044"))
                && placement.loginOff().equals("r045") && placement.census().equals("r046"));
        List<String> routes = Records.ROUTES;
        String history = routes.get(0);
        String page = routes.get(1);
        String sharing = routes.get(4);
        String login = Records.LOGIN_OFF;

        // Route records: presence, multiplicity, member, index, order, place.
        recordCase("route: missing record", routing.replace(page + "\n", ""), "expected 5 route-v1 lines, found 4");
        recordCase("route: extra record", routing + "\n" + history + "\n", "expected 5 route-v1 lines, found 6");
        recordCase("route: duplicate record", routing.replace(history + "\n", history + "\n" + history + "\n"), "expected 5 route-v1 lines, found 6");
        recordCase("route: record in a code span", routing + "\nsee `" + history + "`\n", "expected 5 route-v1 lines, found 6");
        recordCase("route: wrong member", routing.replace(history, history.replace("onCreate(Landroid/os/Bundle;)V", "onStart()V")), "missing or not first content of a section: " + history);
        recordCase("route: wrong index", routing.replace(history, history.replace("insn/1-26", "insn/1-27")), "missing or not first content of a section: " + history);
        recordCase("route: wrong outcome token", routing.replace(page, page.replace("consume-intent", "end-history")), "missing or not first content of a section: " + page);
        recordCase("route: not first content", routing.replace(page + "\n", "Preamble.\n\n" + page + "\n"), "missing or not first content of a section: " + page);
        recordCase("route: reordered", swap(routing, history, page), "route record out of order: " + page);

        // Sharing record: old form, wrong anchor, member, range, DEX, token.
        recordCase("sharing: old record version", routing.replace(sharing, sharing.replace("route-v1 ", "route-v0 ")), "expected 5 route-v1 lines, found 4");
        recordCase("sharing: wrong range", routing.replace(sharing, sharing.replace("insn/11-36", "insn/11-37")), "missing or not first content of a section: " + sharing);
        recordCase("sharing: wrong member", routing.replace(sharing, sharing.replace("onCreate(Landroid/os/Bundle;)V", "onResume()V")), "missing or not first content of a section: " + sharing);
        recordCase("sharing: wrong DEX", routing.replace(sharing, sharing.replace("classes5.dex", "classes4.dex")), "missing or not first content of a section: " + sharing);
        recordCase("sharing: wrong token", routing.replace(sharing, sharing.replace("end-sharing", "end-history")), "missing or not first content of a section: " + sharing);
        recordCase("sharing: wrong anchor (record moved before Filters)", swap(routing, routes.get(3), sharing), "route record out of order: " + sharing);

        // Login-off record: order, absence, duplicates, wrong token, wrong count shape.
        recordCase("login-off: absent", routing.replace(login + "\n", ""), "expected 1 login-off-v1 lines, found 0");
        recordCase("login-off: duplicate", routing.replace(login + "\n", login + "\n" + login + "\n"), "expected 1 login-off-v1 lines, found 2");
        recordCase("login-off: wrong token", routing.replace(login, login.replace("producer-cancel", "producer-inert")), "does not start with " + login);
        recordCase("login-off: wrong count", routing.replace(login, login.replace("activity-inert 7 1", "activity-inert 8 1")), "does not start with " + login);
        recordCase("login-off: wrong shape", routing.replace(login, login.substring(0, login.length() - 2)), "does not start with " + login);
        recordCase("login-off: not after the fifth route", routing.replace("<a id=\"r045\"></a>", "<a id=\"r998\"></a>\n\nInterposed.\n\n<a id=\"r045\"></a>"), "the section after the fifth route section r998 does not start with");

        // Census records W and GCM.
        String w = Records.PAYMENT;
        String g = Records.GCM;
        recordCase("W: absent", routing.replace(w + "\n", ""), "expected 1 payment-warning-v1 lines, found 0");
        recordCase("W: duplicate", routing.replace(w + "\n", w + "\n" + w + "\n"), "expected 1 payment-warning-v1 lines, found 2");
        recordCase("W: wrong token", routing.replace(w, w.replace(" warn ", " info ")), "census section r046 lacks the standalone W or GCM record");
        recordCase("W: wrong count", routing.replace(w, w.replace("30 38", "30 39")), "census section r046 lacks the standalone W or GCM record");
        recordCase("GCM: absent", routing.replace(g + "\n", ""), "expected 1 gcm-cancel-v2 lines, found 0");
        recordCase("GCM: old version", routing.replace(g, g.replace("gcm-cancel-v2", "gcm-cancel-v1")), "expected 1 gcm-cancel-v2 lines, found 0");
        recordCase("GCM: wrong shape", routing.replace(g, g.substring(0, g.length() - 2)), "census section r046 lacks the standalone W or GCM record");
        recordCase("GCM: wrong count", routing.replace(g, g.replace(" 220 ", " 221 ")), "census section r046 lacks the standalone W or GCM record");
        recordCase("GCM: precedes W", swap(routing, w, g), "GCM record precedes the W record in r046");
        recordCase("census: W outside the census section", routing.replace(w + "\n", "").replace(login + "\n", login + "\n\n" + w + "\n"), "census section r046 lacks the standalone W or GCM record");

        // Placement inside the census (bytecode-6 item 1): W first after the A12 heading, A13 right after the W verdict, GCM first after A13.
        String wGone = routing.replace("\n" + w + "\n", "\n");
        String gGone = routing.replace("\n" + g + "\n", "\n");
        String wVerdict = "Verdicts (W map and row)";
        recordCase("placement: W under A1", afterHeading(wGone, "**A1 — ", w), "displaced W record: not the first line after the A12 row heading");
        recordCase("placement: GCM directly after W", gGone.replace(w + "\n", w + "\n\n" + g + "\n"), "displaced GCM record: not the first line after the A13 row heading");
        recordCase("placement: GCM above the A13 heading", beforeLine(gGone, Records.A13, g), "displaced A13 row heading: it does not directly follow the W row's verdict line");
        recordCase("placement: W moved after its proof", beforeLine(wGone, wVerdict, w), "displaced W record: not the first line after the A12 row heading");
        String a13 = lineStarting(routing, Records.A13);
        recordCase("placement: A13 heading before the W verdict line", beforeLine(routing.replace("\n" + a13 + "\n", "\n"), wVerdict, a13), "displaced A13 row heading: it does not directly follow the W row's verdict line");

        // Malformed record copies (bytecode-6 item 2): indented, list-prefixed and blockquoted duplicates.
        for (String prefix : List.of("  ", "- ", "> ")) {
            String kind = prefix.isBlank() ? "indented" : "'" + prefix.strip() + "'-prefixed";
            recordCase("malformed copy: " + kind + " W", routing.replace(w + "\n", w + "\n" + prefix + w + "\n"), "expected 1 payment-warning-v1 lines, found 2; not standalone");
            recordCase("malformed copy: " + kind + " GCM", routing.replace(g + "\n", g + "\n" + prefix + g + "\n"), "expected 1 gcm-cancel-v2 lines, found 2; not standalone");
        }
        recordCase("malformed copy: list-prefixed route record", routing + "\n1. " + history + "\n", "expected 5 route-v1 lines, found 6; not standalone");

        // The tag is recognised whatever follows it (L3b-1): copies with another separator, bare and '-'/'>'-prefixed.
        Map<String, UnaryOperator<String>> copies = new LinkedHashMap<>();
        copies.put("W", copy -> routing.replace(w + "\n", w + "\n" + copy + "\n"));
        copies.put("GCM", copy -> routing.replace(g + "\n", g + "\n" + copy + "\n"));
        copies.put("route", copy -> routing + "\n" + copy + "\n");
        Map<String, String> records = Map.of("W", w, "GCM", g, "route", history);
        Map<String, String> messages = Map.of("W", "expected 1 payment-warning-v1 lines, found 2; not standalone",
                "GCM", "expected 1 gcm-cancel-v2 lines, found 2; not standalone", "route", "expected 5 route-v1 lines, found 6; not standalone");
        Map<String, String> separators = new LinkedHashMap<>();
        separators.put("TAB", "\t");
        separators.put("double-space", "  ");
        separators.put("NBSP", "\u00a0");
        separators.put("em-space", "\u2003");
        separators.put("ideographic-space", "\u3000");
        for (String kind : copies.keySet()) {
            String record = records.get(kind);
            for (var separator : separators.entrySet()) {
                for (String prefix : List.of("", "- ", "> ")) {
                    String how = prefix.isEmpty() ? "bare" : "'" + prefix.strip() + "'-prefixed";
                    recordCase("separator: " + how + " " + separator.getKey() + " " + kind, copies.get(kind).apply(prefix + record.replace(" ", separator.getValue())), messages.get(kind));
                }
                recordCase("separator: code-span " + separator.getKey() + " " + kind, copies.get(kind).apply("see `" + record.replace(" ", separator.getValue()) + "`"), messages.get(kind));
            }
            // Blank and marker prefixes with a Unicode blank, and a tag run into the next character or ending the line.
            Map<String, String> prefixes = new LinkedHashMap<>();
            prefixes.put("'-' then TAB", "-\t");
            prefixes.put("'*' then NBSP", "*\u00a0");
            prefixes.put("'>' then NBSP", ">\u00a0");
            prefixes.put("TAB indent", "\t");
            prefixes.put("NBSP indent", "\u00a0");
            prefixes.put("ideographic-space indent", "\u3000");
            prefixes.put("BOM indent", "\ufeff");
            for (var prefix : prefixes.entrySet()) recordCase("separator: prefix " + prefix.getKey() + " " + kind, copies.get(kind).apply(prefix.getValue() + record), messages.get(kind));
            String tag = record.substring(0, record.indexOf(' '));
            String rest = record.substring(record.indexOf(' '));
            recordCase("separator: tag alone at end of line " + kind, copies.get(kind).apply(tag), messages.get(kind));
            recordCase("separator: tag run into ':' " + kind, copies.get(kind).apply(tag + ":" + rest.strip()), messages.get(kind));
            recordCase("separator: tag run into 'x' " + kind, copies.get(kind).apply(tag + "x" + rest), messages.get(kind));
            recordCase("separator: code-span tag alone " + kind, copies.get(kind).apply("the `" + tag + "` record"), messages.get(kind));

            // Residual copy shapes (L3a-4): table cell, heading, bold and italic.
            Map<String, String> shapes = new LinkedHashMap<>();
            shapes.put("table cell", "| " + record + " |");
            shapes.put("table cell, no space", "|" + record + "|");
            shapes.put("heading", "# " + record);
            shapes.put("level-3 heading", "### " + record);
            shapes.put("bold", "**" + record + "**");
            shapes.put("italic star", "*" + record + "*");
            shapes.put("italic underscore", "_" + record + "_");
            shapes.put("bold underscore", "__" + record + "__");
            shapes.put("bold in a table cell", "| **" + record + "** |");
            shapes.put("bold list item", "- **" + record + "**");
            for (var shape : shapes.entrySet()) recordCase("shape: " + shape.getKey() + " " + kind, copies.get(kind).apply(shape.getValue()), messages.get(kind));
        }
        // The committed records stay accepted as exact standalone lines, and no other committed line is an occurrence.
        int occurrences = 0;
        boolean onlyRecords = true;
        for (String line : routing.split("\n", -1)) {
            boolean real = Records.ROUTES.contains(line) || line.equals(login) || line.equals(w) || line.equals(g);
            boolean any = false;
            for (String tag : List.of("route-v1", "login-off-v1", "payment-warning-v1", "gcm-cancel-v2")) any |= Records.occurrence(line, tag);
            if (any) occurrences++;
            if (any != real) onlyRecords = false;
        }
        expect("separator: exactly the eight committed record lines are occurrences", onlyRecords && occurrences == 8);

        // Fingerprint listings: hash, duplicate, extra.
        Pre.Fingerprint a1 = Pre.FINGERPRINTS.get(5);
        String span = "`fingerprint " + a1.target().name() + " " + a1.target().dex() + " " + a1.target().cls() + "->" + a1.target().member() + " " + a1.sha256() + "`";
        fails("fingerprint listing: wrong hash", "records", "fingerprint A1 listed 0 times", () -> Records.fingerprints(routing.replace(span, span.replace(a1.sha256(), "0".repeat(64)))));
        fails("fingerprint listing: duplicate", "records", "fingerprint A1 listed 2 times", () -> Records.fingerprints(routing + "\n" + span + "\n"));
        fails("fingerprint listing: extra", "records", "extra fingerprint listing", () -> Records.fingerprints(routing + "\n`fingerprint X classes5.dex La;->b()V " + "0".repeat(64) + "`\n"));
        expect("fingerprint listing: committed count", Records.fingerprints(routing) == Pre.FINGERPRINTS.size());

        // Cited input anchors: wrong index, unknown member.
        String cited = "getQuicUserAgentIdFrom(Landroid/content/Context;)Ljava/lang/String; 2 invoke-virtual {v1}";
        fails("cited anchor: wrong index", "records", "anchor differs from the input", () -> Records.anchors(input, routing.replace(cited, cited.replace("; 2 invoke", "; 3 invoke"))));
        fails("cited anchor: unknown member", "records", "anchor names no unique concrete member", () -> Records.anchors(input, routing.replace(cited, cited.replace("getQuicUserAgentIdFrom", "getQuicUserAgentIdOf"))));

        // Strict citation grammar (bytecode-6 item 3): every span that begins with `insn must parse in full.
        java.util.regex.Matcher anchor = java.util.regex.Pattern.compile("`insn classes[2-6]?\\.dex [^`]*getQuicUserAgentIdFrom\\(Landroid/content/Context;\\)Ljava/lang/String; 2 invoke-virtual \\{v1\\}[^`]*`").matcher(routing);
        if (!anchor.find()) throw new IllegalStateException("control anchor not cited");
        String full = anchor.group();
        String head = full.substring(0, full.indexOf(" L"));
        fails("strict anchor: classes9x.dex", "records", "malformed anchor", () -> Records.anchors(input, routing.replace(full, full.replace(head, "`insn classes9x.dex"))));
        fails("strict anchor: missing index", "records", "malformed anchor", () -> Records.anchors(input, routing.replace(full, full.replace("; 2 invoke", "; invoke"))));
        fails("strict anchor: non-numeric index", "records", "malformed anchor", () -> Records.anchors(input, routing.replace(full, full.replace("; 2 invoke", "; x2 invoke"))));
        fails("strict anchor: truncated member", "records", "malformed anchor", () -> Records.anchors(input, routing.replace(full, full.replace("(Landroid/content/Context;)Ljava/lang/String; 2", "(Landroid/content/Context;) 2"))));
        expect("strict anchor: committed citations parse", Records.anchors(input, routing) > 0);

        // Wired into the whole check.
        negative("records: login-off absent through the check", "records", input, text, routing.replace(login + "\n", ""));
    }

    private void recordCase(String name, String routing, String fragment) {
        fails("records: " + name, "records", fragment, () -> Records.check(routing));
    }

    /** The whole line of [text] that starts with [prefix] (exactly one). */
    private static String lineStarting(String text, String prefix) {
        String found = null;
        for (String line : text.split("\n", -1)) {
            if (!line.startsWith(prefix)) continue;
            if (found != null) throw new IllegalStateException("two lines start with " + prefix);
            found = line;
        }
        if (found == null) throw new IllegalStateException("no line starts with " + prefix);
        return found;
    }

    /** [text] with [line] as its own paragraph right after the line that starts with [prefix]. */
    private static String afterHeading(String text, String prefix, String line) {
        String heading = lineStarting(text, prefix);
        return text.replace(heading + "\n", heading + "\n\n" + line + "\n");
    }

    /** [text] with [line] as its own paragraph right before the line that starts with [prefix]. */
    private static String beforeLine(String text, String prefix, String line) {
        String target = lineStarting(text, prefix);
        return text.replace("\n" + target + "\n", "\n" + line + "\n\n" + target + "\n");
    }

    private static String swap(String text, String a, String b) {
        if (!text.contains(a) || !text.contains(b)) throw new IllegalStateException("swap operands not found");
        return text.replace(a, "\u0000A\u0000").replace(b, a).replace("\u0000A\u0000", b);
    }

    // ---- input preconditions: counts first, then fingerprints ----

    private interface ImplEdit {
        MethodImplementation apply(MethodImplementation original);
    }

    private interface MutableEdit {
        void apply(MutableMethodImplementation code, int unit);
    }

    private void preconditions(Input input) throws IOException {
        Canon.Dexes base = new Canon.Dexes(input);
        Pre.Result result = Pre.run(base);
        expect("pre: committed input passes", result.fingerprints() == Pre.FINGERPRINTS.size());
        String count = Pre.COUNT;
        String value = Pre.VALUE;

        // Re-encoding controls: each class rewritten unchanged keeps every count and fingerprint.
        for (Pre.Target t : List.of(Pre.AUTH, Pre.T_HISTORY, Pre.T_CLIENT, Pre.T_SHARING, Pre.P1, Pre.A1, Pre.W, Pre.G_A, Pre.G_K1)) {
            Canon.Dexes control = methods(base, t.dex(), t.cls(), list -> list);
            pre("control: " + t.cls() + " rewritten unchanged", control, null, null);
        }

        // Class and member presence.
        pre("AuthManager class absent", base.with(Pre.AUTH.dex(), Pre.AUTH.cls(), null), count, "expected 1 actual 0 class " + Pre.AUTH_MANAGER);
        pre("AuthManager class also in classes4", base.with("classes4.dex", Pre.AUTH.cls(), base.cls(Pre.AUTH.dex(), Pre.AUTH.cls())), count, "expected 1 actual 2 class " + Pre.AUTH_MANAGER);
        pre("AuthManager tree-base literal twice", unit(base, Pre.AUTH, null, (code, i) -> code.addInstruction(0, new BuilderInstruction21c(Opcode.CONST_STRING, 0, new ImmutableStringReference(Pre.TREE_BASE)))), count, "expected 1 actual 2 AuthManager tree-base");
        pre("History member absent", without(base, Pre.T_HISTORY), count, "concrete member History");
        pre("Sharing class moved to classes4", base.with(Pre.T_SHARING.dex(), Pre.SHARING, null).with("classes4.dex", Pre.SHARING, base.cls(Pre.T_SHARING.dex(), Pre.SHARING)), count, "expected 1 actual 0 class " + Pre.SHARING);
        pre("W class absent", base.with(Pre.W.dex(), Pre.PAYMENT, null), count, "expected 1 actual 0 class " + Pre.PAYMENT);
        pre("W member absent", without(base, Pre.W), count, "expected 1 actual 0 concrete member W");
        pre("GCM K class absent", base.with(Pre.G_K1.dex(), Pre.GCM_K, null), count, "expected 1 actual 0 class " + Pre.GCM_K);
        pre("GCM R member absent", without(base, Pre.G_R), count, "expected 1 actual 0 concrete member R");
        pre("A7 member absent", without(base, Pre.A7), count, "expected 1 actual 0 concrete member A7");
        pre("A8 present (absence count)", added(base, Pre.A8, List.of("Landroid/content/Intent;"), "V"), count, "expected 0 actual 1 local member A8");
        pre("G present", added(base, Pre.G_G, List.of(Pre.GCM_S, "Landroid/accounts/AccountManager;", "Landroid/accounts/Account;", "Lorg/microg/gms/gcm/NotificationData;"), "Ljava/lang/Object;"),
                count, "expected 0 actual 1 local member G");

        // Route units: missing, duplicated, operand drift, shifted intact; branch, handler, scratch-register and predicate drift.
        pre("History unit missing", unit(base, Pre.T_HISTORY, Pre.U_HISTORY, (code, i) -> code.replaceInstruction(i, nop())), count, "expected 1 actual 0 " + Pre.U_HISTORY.label());
        pre("History unit duplicated", duplicate(base, Pre.U_HISTORY), count, "expected 1 actual 2 " + Pre.U_HISTORY.label());
        pre("History unit operand drift", unit(base, Pre.T_HISTORY, Pre.U_HISTORY, (code, i) -> code.replaceInstruction(i, reregistered(code.getInstructions().get(i), 1, 2))), count, "expected 1 actual 0 " + Pre.U_HISTORY.label());
        pre("History unit shifted intact", shifted(base, Pre.U_HISTORY), value, "fingerprint History ");
        pre("History branch drift", unit(base, Pre.T_HISTORY, null, (code, i) -> retarget(code)), value, "fingerprint History ");
        pre("History predicate drift", unit(base, Pre.T_HISTORY, null, (code, i) -> flip(code)), value, "fingerprint History ");
        pre("History scratch-register drift", implementation(base, Pre.T_HISTORY, code -> new ImmutableMethodImplementation(code.getRegisterCount() + 1, code.getInstructions(), List.copyOf(code.getTryBlocks()), code.getDebugItems())),
                value, "fingerprint History ");
        pre("Page unit operand drift", unit(base, Pre.T_CLIENT, Pre.U_PAGE, (code, i) -> code.replaceInstruction(i, new BuilderInstruction22c(Opcode.IGET_OBJECT, 1, 11, ((ReferenceInstruction) code.getInstructions().get(i)).getReference()))),
                count, "expected 1 actual 0 " + Pre.U_PAGE.label());
        pre("Page parse region lost", unit(base, Pre.T_CLIENT, Pre.unit(Pre.T_CLIENT, "parse", Pre.PARSE), (code, i) -> code.replaceInstruction(i, nop())), count, "expected 1 actual 0 Page parse region");
        pre("View unit missing", unit(base, Pre.T_CLIENT, Pre.U_VIEW, (code, i) -> code.replaceInstruction(i + 4, nop())), count, "expected 1 actual 0 " + Pre.U_VIEW.label());
        pre("History handler drift", unit(base, Pre.T_HISTORY, null, (code, i) -> code.addCatch(code.newLabelForIndex(0), code.newLabelForIndex(1), code.newLabelForIndex(code.getInstructions().size() - 1))), value, "fingerprint History ");

        // Filters window.
        pre("Filters unit missing", unit(base, Pre.T_CLIENT, Pre.U_FILTERS, (code, i) -> code.replaceInstruction(i + 3, nop())), count, "expected 1 actual 0 " + Pre.U_FILTERS.label());
        pre("Filters unit duplicated", duplicate(base, Pre.U_FILTERS), count, "expected 1 actual 2 " + Pre.U_FILTERS.label());
        pre("Filters unit value drift", unit(base, Pre.T_CLIENT, Pre.U_FILTERS, (code, i) -> code.replaceInstruction(i + 2, new BuilderInstruction21c(Opcode.CONST_STRING, 0, new ImmutableStringReference("android.intent.category.DEFAULT")))),
                count, "expected 1 actual 0 " + Pre.U_FILTERS.label());

        // Client controls (bytecode-6 item 4): Page, View and Filters duplicate/value/shifted/lookalike/launch/boundary/mixed.
        String client = "fingerprint client ";
        pre("Page unit duplicated inside the region", duplicate(base, Pre.U_PAGE), count, "expected 1 actual 2 " + Pre.U_PAGE.label());
        pre("Page value-only: 50 return v8 -> v9", unit(base, Pre.T_CLIENT, null, (code, i) -> code.replaceInstruction(50, new BuilderInstruction11x(Opcode.RETURN, 9))), value, client);
        pre("Page second qualifying region (parseUri in [56,72))", unit(base, Pre.T_CLIENT, null, (code, i) -> code.addInstruction(57, new BuilderInstruction35c(Opcode.INVOKE_STATIC, 2, 14, 9, 0, 0, 0,
                method(Pre.INTENT, "parseUri", List.of("Ljava/lang/String;", "I"), Pre.INTENT)))), count, "expected 1 actual 2 Page parse region");
        pre("Page relabeled shifted region (nop before 21)", unit(base, Pre.T_CLIENT, null, (code, i) -> code.addInstruction(21, nop())), value, client);
        pre("Page lookalike-only drift (96-99 window)", unit(base, Pre.T_CLIENT, null, (code, i) -> code.replaceInstruction(99, reregistered(code.getInstructions().get(99), 0, 2))), value, client);
        pre("View unit duplicated", duplicate(base, Pre.U_VIEW), count, "expected 1 actual 2 " + Pre.U_VIEW.label());
        pre("View value-only: 194 goto -> 195", unit(base, Pre.T_CLIENT, null, (code, i) -> code.replaceInstruction(194, new BuilderInstruction10t(Opcode.GOTO, code.newLabelForIndex(195)))), value, client);
        pre("View unit shifted intact", shifted(base, Pre.U_VIEW), value, client);
        Canon.Dexes filtersFlip = unit(base, Pre.T_CLIENT, null, (code, i) -> {
            BuilderInstruction22t branch = (BuilderInstruction22t) code.getInstructions().get(178);
            code.replaceInstruction(178, new BuilderInstruction22t(Opcode.IF_EQ, branch.getRegisterA(), branch.getRegisterB(), branch.getTarget()));
        });
        pre("Filters value-only: 178 if-ne -> if-eq", filtersFlip, value, client);
        pre("Filters unit shifted intact", shifted(base, Pre.U_FILTERS), value, client);
        ImmutableMethodReference activityStart = method("Landroid/app/Activity;", "startActivity", List.of(Pre.INTENT), "V");
        for (int launch : List.of(183, 198)) {
            pre("Filters launch " + launch + " changed", unit(base, Pre.T_CLIENT, null, (code, i) -> code.replaceInstruction(launch, new BuilderInstruction35c(Opcode.INVOKE_VIRTUAL, 2, 0, 1, 0, 0, 0, activityStart))), value, client);
            pre("Filters receiver of " + launch + " changed", unit(base, Pre.T_CLIENT, null, (code, i) -> {
                code.replaceInstruction(launch - 1, new BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2));
                code.replaceInstruction(launch, reregistered(code.getInstructions().get(launch), 0, 2));
            }), value, client);
        }
        pre("Filters [166,182) boundary changed (try [166,178) extended over 178)", unit(base, Pre.T_CLIENT, null,
                (code, i) -> code.addCatch("Ljava/lang/Exception;", code.newLabelForIndex(178), code.newLabelForIndex(179), code.newLabelForIndex(200))), value, client);
        pre("mixed: Filters value drift and a later K1 unit missing (count)", missing(filtersFlip, Pre.GCM_UNITS.get(3)), count, "expected 1 actual 0 " + Pre.GCM_UNITS.get(3).label());

        // Sharing unit: missing, duplicated, operand drift, shifted, mixed count/value precedence.
        pre("Sharing unit missing", unit(base, Pre.T_SHARING, Pre.U_SHARING, (code, i) -> code.replaceInstruction(i, nop())), count, "expected 1 actual 0 " + Pre.U_SHARING.label());
        pre("Sharing unit duplicated", duplicate(base, Pre.U_SHARING), count, "expected 1 actual 2 " + Pre.U_SHARING.label());
        pre("Sharing unit operand drift", unit(base, Pre.T_SHARING, Pre.U_SHARING, (code, i) -> code.replaceInstruction(i, reregistered(code.getInstructions().get(i), 5, 3))), count, "expected 1 actual 0 " + Pre.U_SHARING.label());
        pre("Sharing unit shifted intact", shifted(base, Pre.U_SHARING), value, "fingerprint Sharing ");
        pre("mixed: Sharing shifted (value) and a later GCM unit missing (count)", missing(shifted(base, Pre.U_SHARING), Pre.GCM_UNITS.get(3)), count, Pre.GCM_UNITS.get(3).label());

        // Login-off units.
        for (int k = 0; k < Pre.LOGIN_UNITS.size(); k++) {
            Pre.Unit u = Pre.LOGIN_UNITS.get(k);
            pre("login-off unit missing: " + u.label(), missing(base, u), count, "expected 1 actual 0 " + u.label());
        }
        pre("login-off P1 unit duplicated", duplicate(base, Pre.LOGIN_UNITS.get(0)), count, "expected 1 actual 2 " + Pre.LOGIN_UNITS.get(0).label());
        pre("login-off A1 unit duplicated", duplicate(base, Pre.LOGIN_UNITS.get(2)), count, "expected 1 actual 2 " + Pre.LOGIN_UNITS.get(2).label());
        pre("login-off P2 unit shifted intact", shifted(base, Pre.LOGIN_UNITS.get(1)), value, "fingerprint P2 ");
        pre("login-off A6 unit shifted intact", shifted(base, Pre.LOGIN_UNITS.get(7)), value, "fingerprint A6 ");

        // W and GCM units.
        pre("W unit missing", missing(base, Pre.U_W), count, "expected 1 actual 0 " + Pre.U_W.label());
        pre("W unit duplicated", duplicate(base, Pre.U_W), count, "expected 1 actual 2 " + Pre.U_W.label());
        pre("W unit shifted intact", shifted(base, Pre.U_W), value, "fingerprint W ");
        for (Pre.Unit u : Pre.GCM_UNITS) {
            pre("GCM unit missing: " + u.label(), missing(base, u), count, "expected 1 actual 0 " + u.label());
            pre("GCM unit duplicated: " + u.label(), duplicate(base, u), count, "expected 1 actual 2 " + u.label());
            pre("GCM unit shifted intact: " + u.label(), shifted(base, u), value, "fingerprint " + u.target().name() + " ");
        }
        pre("GCM R10 literal drift", unit(base, Pre.G_R, Pre.GCM_UNITS.get(1), (code, i) -> code.replaceInstruction(i, new com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31i(Opcode.CONST, 2, 252432001))),
                count, "expected 1 actual 0 " + Pre.GCM_UNITS.get(1).label());

        // Order: the earlier count, then the earlier value, wins.
        pre("earlier/later counts: W and S1 units missing", missing(missing(base, Pre.U_W), Pre.GCM_UNITS.get(4)), count, Pre.U_W.label());
        pre("earlier/later counts: A1 and P1 units missing", missing(missing(base, Pre.LOGIN_UNITS.get(2)), Pre.LOGIN_UNITS.get(0)), count, Pre.LOGIN_UNITS.get(0).label());
        pre("earlier/later values: A1 and S1 shifted", shifted(shifted(base, Pre.LOGIN_UNITS.get(2)), Pre.GCM_UNITS.get(4)), value, "fingerprint A1 ");
        pre("earlier/later values: W and History shifted", shifted(shifted(base, Pre.U_W), Pre.U_HISTORY), value, "fingerprint History ");

        // Supplements: the Filters `/`, the erased A2 use, and any other intersection.
        TreeSet<String> domain = new TreeSet<>(Domain.of(input).values);
        Map<String, Integer> supplement = Pre.supplement(input, domain);
        expect("supplement: Filters `/` +1 as classes5 const-string/jumbo", Integer.valueOf(1).equals(supplement.get(String.join("\u0000", "classes5.dex", "const-string/jumbo", "/"))));
        expect("supplement: erased A2 com.google -1 as classes5 const-string", Integer.valueOf(-1).equals(supplement.get(String.join("\u0000", "classes5.dex", "const-string", Pins.BASE))));
        expect("supplement: no `/` of another kind or DEX", supplement.keySet().stream().filter(k -> k.endsWith("\u0000/")).count() == 1);
        TreeSet<String> added = new TreeSet<>(domain);
        added.add("errorCode");
        fails("supplement: added login-off literal in the domain", "counts", "unexpected domain intersection: added use of errorCode", () -> Pre.supplement(input, added));
        TreeSet<String> erased = new TreeSet<>(domain);
        erased.add("account");
        fails("supplement: erased History literal in the domain", "counts", "erased use of account at History", () -> Pre.supplement(input, erased));
    }

    private void pre(String name, Canon.Dexes dexes, String area, String fragment) {
        if (area == null) {
            try {
                Pre.run(dexes);
                expect("pre: " + name, true);
            } catch (RuntimeException e) {
                System.out.println("selftest: pre: " + name + " threw " + e.getMessage());
                expect("pre: " + name, false);
            }
            return;
        }
        fails("pre: " + name, area, fragment, () -> Pre.run(dexes));
    }

    private interface Action {
        void run() throws Exception;
    }

    private void fails(String name, String area, String fragment, Action action) {
        try {
            action.run();
            System.out.println("selftest: " + name + " unexpectedly passed");
            failed.add(name);
        } catch (Ledger.Invalid e) {
            boolean ok = e.area.equals(area) && e.getMessage().contains(fragment);
            System.out.println("selftest: " + (ok ? "ok " : "") + name + " -> " + e.getMessage() + (ok ? "" : " (expected " + area + ": ..." + fragment + "...)"));
            if (ok) passed++;
            else failed.add(name);
        } catch (Exception e) {
            System.out.println("selftest: " + name + " threw " + e);
            failed.add(name);
        }
    }

    // ---- decoded class edits behind the test-only overlay ----

    /** [dexes] with the class of [dex]/[cls] re-encoded from its edited method list, decoded again. */
    private static Canon.Dexes methods(Canon.Dexes dexes, String dex, String cls, UnaryOperator<List<Method>> edit) {
        DexBackedClassDef original = dexes.cls(dex, cls);
        List<Method> list = new ArrayList<>();
        original.getMethods().forEach(list::add);
        ClassDef copy = new ImmutableClassDef(original.getType(), original.getAccessFlags(), original.getSuperclass(), original.getInterfaces(), original.getSourceFile(),
                original.getAnnotations(), original.getFields(), edit.apply(list));
        try {
            byte[] bytes = write(List.of(copy), dexes.files.get(dex).getOpcodes());
            DexBackedDexFile decoded = DexBackedDexFile.fromInputStream(null, new ByteArrayInputStream(bytes));
            return dexes.with(dex, cls, decoded.getClasses().iterator().next());
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Canon.Dexes implementation(Canon.Dexes dexes, Pre.Target t, ImplEdit edit) {
        return methods(dexes, t.dex(), t.cls(), list -> {
            List<Method> out = new ArrayList<>();
            for (Method m : list) {
                if (!Canon.member(m).equals(t.member()) || m.getImplementation() == null) {
                    out.add(m);
                    continue;
                }
                out.add(new ImmutableMethod(m.getDefiningClass(), m.getName(), m.getParameters(), m.getReturnType(), m.getAccessFlags(), m.getAnnotations(), m.getHiddenApiRestrictions(), edit.apply(m.getImplementation())));
            }
            return out;
        });
    }

    /** Edits [t]'s body; [u], when given, is located first (its unique window start is passed to the edit). */
    private static Canon.Dexes unit(Canon.Dexes dexes, Pre.Target t, Pre.Unit u, MutableEdit edit) {
        int at = u == null ? -1 : start(dexes, u);
        return implementation(dexes, t, code -> {
            MutableMethodImplementation mutable = new MutableMethodImplementation(code);
            edit.apply(mutable, at);
            return mutable;
        });
    }

    private static int start(Canon.Dexes dexes, Pre.Unit u) {
        Pre.Target t = u.target();
        Canon.Body body = new Canon.Body(Canon.concrete(dexes.cls(t.dex(), t.cls()), t.member()).get(0).getImplementation());
        for (int i = 0; i + u.insns().size() <= body.insns.size(); i++) {
            boolean match = true;
            for (int k = 0; k < u.insns().size() && match; k++) match = body.render(i + k).equals(u.insns().get(k));
            if (match) return i;
        }
        throw new IllegalStateException("unit not found: " + u.label());
    }

    private static Canon.Dexes missing(Canon.Dexes dexes, Pre.Unit u) {
        return unit(dexes, u.target(), u, (code, i) -> code.replaceInstruction(i + u.insns().size() - 1, nop()));
    }

    private static Canon.Dexes shifted(Canon.Dexes dexes, Pre.Unit u) {
        return unit(dexes, u.target(), u, (code, i) -> code.addInstruction(i, nop()));
    }

    /** A second copy of the whole unit right after it. */
    private static Canon.Dexes duplicate(Canon.Dexes dexes, Pre.Unit u) {
        return unit(dexes, u.target(), u, (code, i) -> {
            int n = u.insns().size();
            List<BuilderInstruction> copies = new ArrayList<>();
            for (int k = 0; k < n; k++) copies.add(copy(code.getInstructions().get(i + k)));
            for (int k = 0; k < n; k++) code.addInstruction(i + n + k, copies.get(k));
        });
    }

    private static Canon.Dexes without(Canon.Dexes dexes, Pre.Target t) {
        return methods(dexes, t.dex(), t.cls(), list -> list.stream().filter(m -> !Canon.member(m).equals(t.member())).toList());
    }

    /** Adds a concrete local member [t] (returning null or void) to its class. */
    private static Canon.Dexes added(Canon.Dexes dexes, Pre.Target t, List<String> parameters, String returns) {
        String name = t.member().substring(0, t.member().indexOf('('));
        return methods(dexes, t.dex(), t.cls(), list -> {
            List<Method> out = new ArrayList<>(list);
            int ins = 1 + parameters.size();
            MutableMethodImplementation code = new MutableMethodImplementation(ins + 1);
            if (returns.equals("V")) code.addInstruction(new BuilderInstruction10x(Opcode.RETURN_VOID));
            else {
                code.addInstruction(new BuilderInstruction11n(Opcode.CONST_4, 0, 0));
                code.addInstruction(new BuilderInstruction11x(Opcode.RETURN_OBJECT, 0));
            }
            List<ImmutableMethodParameter> params = new ArrayList<>();
            for (String p : parameters) params.add(new ImmutableMethodParameter(p, Set.of(), null));
            out.add(new ImmutableMethod(t.cls(), name, params, returns, AccessFlags.PUBLIC.getValue(), Set.of(), Set.of(), code));
            return out;
        });
    }

    private static BuilderInstruction nop() {
        return new BuilderInstruction10x(Opcode.NOP);
    }

    /** The first if-eqz/if-nez of the body with its predicate inverted. */
    private static void flip(MutableMethodImplementation code) {
        List<BuilderInstruction> insns = code.getInstructions();
        for (int k = 0; k < insns.size(); k++) {
            if (insns.get(k) instanceof BuilderInstruction21t branch && (branch.getOpcode() == Opcode.IF_EQZ || branch.getOpcode() == Opcode.IF_NEZ)) {
                code.replaceInstruction(k, new BuilderInstruction21t(branch.getOpcode() == Opcode.IF_EQZ ? Opcode.IF_NEZ : Opcode.IF_EQZ, branch.getRegisterA(), branch.getTarget()));
                return;
            }
        }
        throw new IllegalStateException("no if-eqz/if-nez");
    }

    /** The first if-eqz/if-nez of the body sent to the next instruction instead. */
    private static void retarget(MutableMethodImplementation code) {
        List<BuilderInstruction> insns = code.getInstructions();
        for (int k = 0; k < insns.size(); k++) {
            if (insns.get(k) instanceof BuilderInstruction21t branch && (branch.getOpcode() == Opcode.IF_EQZ || branch.getOpcode() == Opcode.IF_NEZ)) {
                code.replaceInstruction(k, new BuilderInstruction21t(branch.getOpcode(), branch.getRegisterA(), code.newLabelForIndex(k + 1)));
                return;
            }
        }
        throw new IllegalStateException("no if-eqz/if-nez");
    }

    /** A 35c invoke with register [from] replaced by [to]. */
    private static BuilderInstruction reregistered(Instruction insn, int from, int to) {
        FiveRegisterInstruction f = (FiveRegisterInstruction) insn;
        int[] r = {f.getRegisterC(), f.getRegisterD(), f.getRegisterE(), f.getRegisterF(), f.getRegisterG()};
        boolean changed = false;
        for (int k = 0; k < f.getRegisterCount(); k++) {
            if (r[k] == from) {
                r[k] = to;
                changed = true;
            }
        }
        if (!changed) throw new IllegalStateException("register v" + from + " not an operand");
        return new BuilderInstruction35c(insn.getOpcode(), f.getRegisterCount(), r[0], r[1], r[2], r[3], r[4], ((ReferenceInstruction) insn).getReference());
    }

    private static BuilderInstruction copy(Instruction insn) {
        Opcode op = insn.getOpcode();
        return switch (op.format) {
            case Format35c -> reregistered35c(insn);
            case Format21c -> new BuilderInstruction21c(op, ((OneRegisterInstruction) insn).getRegisterA(), ((ReferenceInstruction) insn).getReference());
            case Format22c -> new BuilderInstruction22c(op, ((TwoRegisterInstruction) insn).getRegisterA(), ((TwoRegisterInstruction) insn).getRegisterB(), ((ReferenceInstruction) insn).getReference());
            case Format11n -> new BuilderInstruction11n(op, ((OneRegisterInstruction) insn).getRegisterA(), ((NarrowLiteralInstruction) insn).getNarrowLiteral());
            case Format31i -> new com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31i(op, ((OneRegisterInstruction) insn).getRegisterA(), ((NarrowLiteralInstruction) insn).getNarrowLiteral());
            case Format11x -> new BuilderInstruction11x(op, ((OneRegisterInstruction) insn).getRegisterA());
            case Format10x -> new BuilderInstruction10x(op);
            default -> throw new IllegalStateException("cannot copy " + op.name);
        };
    }

    private static BuilderInstruction reregistered35c(Instruction insn) {
        FiveRegisterInstruction f = (FiveRegisterInstruction) insn;
        return new BuilderInstruction35c(insn.getOpcode(), f.getRegisterCount(), f.getRegisterC(), f.getRegisterD(), f.getRegisterE(), f.getRegisterF(), f.getRegisterG(), ((ReferenceInstruction) insn).getReference());
    }

    // ---- synthetic kinds ----

    private void synthetic(Map<String, byte[]> entries, Domain domain) throws IOException {
        String cls = "Ltest/invalid/Kinds;";
        String gms = "com.google.android.gms";
        List<ImmutableField> fields = List.of(
                new ImmutableField(cls, "PACKAGE", "Ljava/lang/String;", AccessFlags.STATIC.getValue() | AccessFlags.FINAL.getValue(), new ImmutableStringEncodedValue(gms), Set.of(
                        new ImmutableAnnotation(1, "Ltest/invalid/Ann;", Set.of(new ImmutableAnnotationElement("values", new ImmutableArrayEncodedValue(List.of(new ImmutableStringEncodedValue("x"), new ImmutableStringEncodedValue("com.google"))))))), null));

        MutableMethodImplementation code = new MutableMethodImplementation(3);
        code.addInstruction(new BuilderInstruction21c(Opcode.CONST_STRING, 0, new ImmutableStringReference("com.google.work")));
        code.addInstruction(new BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, 0, new ImmutableStringReference("org.microg.gms")));
        // constructed: new StringBuilder().append(getPackageName()).append(".fileprovider").toString()
        code.addInstruction(new BuilderInstruction21c(Opcode.NEW_INSTANCE, 0, new ImmutableTypeReference("Ljava/lang/StringBuilder;")));
        code.addInstruction(new BuilderInstruction35c(Opcode.INVOKE_DIRECT, 1, 0, 0, 0, 0, 0, method("Ljava/lang/StringBuilder;", "<init>", List.of(), "V")));
        code.addInstruction(new BuilderInstruction35c(Opcode.INVOKE_VIRTUAL, 1, 2, 0, 0, 0, 0, method("Landroid/content/Context;", "getPackageName", List.of(), "Ljava/lang/String;")));
        code.addInstruction(new BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1));
        code.addInstruction(new BuilderInstruction35c(Opcode.INVOKE_VIRTUAL, 2, 0, 1, 0, 0, 0, method("Ljava/lang/StringBuilder;", "append", List.of("Ljava/lang/String;"), "Ljava/lang/StringBuilder;")));
        code.addInstruction(new BuilderInstruction21c(Opcode.CONST_STRING, 1, new ImmutableStringReference(".fileprovider")));
        code.addInstruction(new BuilderInstruction35c(Opcode.INVOKE_VIRTUAL, 2, 0, 1, 0, 0, 0, method("Ljava/lang/StringBuilder;", "append", List.of("Ljava/lang/String;"), "Ljava/lang/StringBuilder;")));
        code.addInstruction(new BuilderInstruction35c(Opcode.INVOKE_VIRTUAL, 1, 0, 0, 0, 0, 0, method("Ljava/lang/StringBuilder;", "toString", List.of(), "Ljava/lang/String;")));
        code.addInstruction(new BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0));
        // reflection: Class.forName("org.microg.gms")
        code.addInstruction(new BuilderInstruction21c(Opcode.CONST_STRING, 0, new ImmutableStringReference("org.microg.gms")));
        code.addInstruction(new BuilderInstruction35c(Opcode.INVOKE_STATIC, 1, 0, 0, 0, 0, 0, method("Ljava/lang/Class;", "forName", List.of("Ljava/lang/String;"), "Ljava/lang/Class;")));
        // call-site: invoke-custom whose extra argument is a domain value
        ImmutableCallSiteReference site = new ImmutableCallSiteReference("site", new ImmutableMethodHandleReference(MethodHandleType.INVOKE_STATIC,
                method("Ltest/invalid/Boot;", "boot", List.of("Ljava/lang/invoke/MethodHandles$Lookup;", "Ljava/lang/String;", "Ljava/lang/invoke/MethodType;", "Ljava/lang/String;"), "Ljava/lang/invoke/CallSite;")),
                "run", new ImmutableMethodProtoReference(List.of(), "V"), List.of(new ImmutableStringEncodedValue(gms)));
        code.addInstruction(new BuilderInstruction35c(Opcode.INVOKE_CUSTOM, 0, 0, 0, 0, 0, 0, site));
        code.addInstruction(new BuilderInstruction10x(Opcode.RETURN_VOID));
        ImmutableAnnotation parameterAnnotation =
                new ImmutableAnnotation(1, "Ltest/invalid/Ann;", Set.of(new ImmutableAnnotationElement("value", new ImmutableStringEncodedValue("com.google"))));
        ImmutableMethodParameter context = new ImmutableMethodParameter("Landroid/content/Context;", Set.of(parameterAnnotation), null);
        ImmutableMethod run = new ImmutableMethod(cls, "run", List.of(context), "V", AccessFlags.PUBLIC.getValue(), Set.of(), Set.of(), code);
        ClassDef kinds = new ImmutableClassDef(cls, AccessFlags.PUBLIC.getValue(), "Ljava/lang/Object;", null, null,
                Set.of(new ImmutableAnnotation(1, "Ltest/invalid/Ann;", Set.of(new ImmutableAnnotationElement("value", new ImmutableStringEncodedValue("/"))))), fields, List.of(run));
        byte[] dex = write(List.of(kinds), Opcodes.forDexVersion(38));
        Input synthetic = replaced(entries, "classes6.dex", dex);
        Scan scan = Scan.of(synthetic, domain);
        TreeSet<String> got = new TreeSet<>();
        for (Scan.Found f : scan.found) {
            if (f.dex().equals("classes6.dex")) got.add(String.join(" ", f.cls(), f.member(), f.kind(), Integer.toString(f.ordinal()), f.locator(), f.before()));
        }
        String m = "run(Landroid/content/Context;)V";
        TreeSet<String> want = new TreeSet<>(List.of(
                cls + " <class> annotation 0 annotation/class/Ltest~1invalid~1Ann;/value /",
                cls + " PACKAGE:Ljava/lang/String; static-value 0 field " + gms,
                cls + " PACKAGE:Ljava/lang/String; annotation 0 annotation/field/Ltest~1invalid~1Ann;/values/1 com.google",
                cls + " " + m + " annotation 0 annotation/param:0/Ltest~1invalid~1Ann;/value com.google",
                cls + " " + m + " const-string 0 insn/0 com.google.work",
                cls + " " + m + " const-string/jumbo 0 insn/1 org.microg.gms",
                cls + " " + m + " const-string 0 insn/7 .fileprovider",
                cls + " " + m + " constructed 0 insn/9 " + gms + ".fileprovider",
                cls + " " + m + " const-string 0 insn/11 org.microg.gms",
                cls + " " + m + " reflection 0 insn/12 org.microg.gms",
                cls + " " + m + " call-site 0 insn/13/arg/3 " + gms));
        expect("synthetic kinds and locators", got.equals(want));
        if (!got.equals(want)) {
            System.out.println("selftest: synthetic got " + got);
            System.out.println("selftest: synthetic want " + want);
        }
    }

    private static ImmutableMethodReference method(String owner, String name, List<String> parameters, String returns) {
        return new ImmutableMethodReference(owner, name, parameters, returns);
    }

    // ---- DEX drift ----

    /** Inserts `const-string v0, value` at the start of the first method of classes6 that has code and a register. Never run, only scanned. */
    private static byte[] rewriteClasses6(byte[] original, String value) throws IOException {
        DexBackedDexFile dex = DexBackedDexFile.fromInputStream(null, new ByteArrayInputStream(original));
        List<ClassDef> classes = new ArrayList<>();
        boolean done = false;
        for (ClassDef classDef : dex.getClasses()) {
            if (done) {
                classes.add(classDef);
                continue;
            }
            List<Method> methods = new ArrayList<>();
            for (Method method : classDef.getMethods()) {
                MethodImplementation implementation = method.getImplementation();
                if (!done && implementation != null && implementation.getRegisterCount() > 0 && firstIsPlain(implementation)) {
                    MutableMethodImplementation mutable = new MutableMethodImplementation(implementation);
                    // Only the scanner reads this copy: the load goes to v0 at the first instruction.
                    BuilderInstruction load = new BuilderInstruction21c(Opcode.CONST_STRING, 0, new ImmutableStringReference(value));
                    mutable.addInstruction(0, load);
                    methods.add(new ImmutableMethod(method.getDefiningClass(), method.getName(), method.getParameters(), method.getReturnType(), method.getAccessFlags(), method.getAnnotations(), method.getHiddenApiRestrictions(), mutable));
                    done = true;
                } else {
                    methods.add(method);
                }
            }
            classes.add(new ImmutableClassDef(classDef.getType(), classDef.getAccessFlags(), classDef.getSuperclass(), classDef.getInterfaces(), classDef.getSourceFile(), classDef.getAnnotations(), classDef.getFields(), methods));
        }
        if (!done) throw new IllegalStateException("no method to rewrite in classes6.dex");
        return write(classes, dex.getOpcodes());
    }

    /** True when the method does not start with move-exception, which must stay first in its handler. */
    private static boolean firstIsPlain(MethodImplementation implementation) {
        for (Instruction instruction : implementation.getInstructions()) return instruction.getOpcode() != Opcode.MOVE_EXCEPTION;
        return false;
    }

    private static byte[] write(List<? extends ClassDef> classes, Opcodes opcodes) throws IOException {
        MemoryDataStore store = new MemoryDataStore();
        DexPool.writeTo(store, new ImmutableDexFile(opcodes, classes));
        byte[] buffer = store.getData();
        return java.util.Arrays.copyOf(buffer, store.getSize());
    }

    private static Map<String, byte[]> entries(Path apk) throws IOException {
        Map<String, byte[]> entries = new LinkedHashMap<>();
        try (ZipFile zip = new ZipFile(apk.toFile())) {
            for (Enumeration<? extends ZipEntry> it = zip.entries(); it.hasMoreElements(); ) {
                ZipEntry entry = it.nextElement();
                String name = entry.getName();
                if (Pins.DEX.contains(name) || name.equals("AndroidManifest.xml") || name.equals("resources.arsc") || name.startsWith("res/")) {
                    try (InputStream stream = zip.getInputStream(entry)) {
                        entries.put(name, stream.readAllBytes());
                    }
                }
            }
        }
        return entries;
    }

    /** The input with one entry replaced, bound to a test-only hash of the replacement. */
    private static Input replaced(Map<String, byte[]> entries, String name, byte[] bytes) {
        Map<String, byte[]> copy = new LinkedHashMap<>(entries);
        copy.put(name, bytes);
        return new Input(Input.sha256(("test-only:" + Input.sha256(bytes)).getBytes(StandardCharsets.UTF_8)), copy);
    }

    // ---- assertions ----

    private void positive(String name, Input input, Ledger ledger, String routing) {
        try {
            Check.Summary summary = Check.run(input, ledger, routing);
            System.out.println("selftest: positive " + name + " sites=" + summary.sites() + " renames=" + summary.renames() + " counts=" + summary.counts());
            passed++;
        } catch (RuntimeException e) {
            System.out.println("selftest: positive " + name + " threw " + e.getMessage());
            failed.add(name);
        }
    }

    private void negative(String name, String area, Input input, String json, String routing) {
        try {
            Ledger ledger = Ledger.parse(json.getBytes(StandardCharsets.UTF_8));
            Check.run(input, ledger, routing);
            System.out.println("selftest: " + name + " unexpectedly passed");
            failed.add(name);
        } catch (Ledger.Invalid e) {
            if (e.area.equals(area)) {
                System.out.println("selftest: ok " + name + " -> " + e.getMessage());
                passed++;
            } else {
                System.out.println("selftest: " + name + " failed in area " + e.area + ", expected " + area + ": " + e.getMessage());
                failed.add(name);
            }
        } catch (RuntimeException e) {
            System.out.println("selftest: " + name + " threw " + e);
            failed.add(name);
        }
    }

    private void expect(String name, boolean condition) {
        if (condition) passed++;
        else failed.add(name);
        System.out.println("selftest: " + (condition ? "ok " : "FAILED ") + name);
    }

    // ---- ledger edits ----

    private interface SiteEdit extends UnaryOperator<List<Ledger.Site>> {}

    private interface CountEdit extends UnaryOperator<List<Ledger.Count>> {}

    private static Ledger.Site first(Ledger ledger, java.util.function.Predicate<Ledger.Site> predicate) {
        return ledger.sites.stream().filter(predicate).findFirst().orElseThrow();
    }

    private static String edit(Ledger ledger, SiteEdit edit) {
        return write(ledger, edit, null);
    }

    private static String writeRaw(Ledger ledger, SiteEdit edit) {
        return write(ledger, edit, null);
    }

    private static String writeCounts(Ledger ledger, CountEdit edit) {
        return write(ledger, null, edit);
    }

    private static List<Ledger.Site> without(List<Ledger.Site> sites, Ledger.Site site) {
        List<Ledger.Site> out = new ArrayList<>(sites);
        out.remove(site);
        return out;
    }

    private static List<Ledger.Site> duplicated(List<Ledger.Site> sites, Ledger.Site site) {
        List<Ledger.Site> out = new ArrayList<>(sites);
        out.add(out.indexOf(site) + 1, site);
        return out;
    }

    private static List<Ledger.Site> replaced(List<Ledger.Site> sites, Ledger.Site site, Ledger.Site replacement) {
        List<Ledger.Site> out = new ArrayList<>(sites);
        out.set(out.indexOf(site), replacement);
        return sorted(out);
    }

    private static List<Ledger.Site> added(List<Ledger.Site> sites, Ledger.Site site) {
        List<Ledger.Site> out = new ArrayList<>(sites);
        out.add(site);
        return sorted(out);
    }

    private static List<Ledger.Site> swapped(List<Ledger.Site> sites) {
        List<Ledger.Site> out = new ArrayList<>(sites);
        Ledger.Site a = out.get(0);
        out.set(0, out.get(1));
        out.set(1, a);
        return out;
    }

    private static List<Ledger.Site> sorted(List<Ledger.Site> sites) {
        List<Ledger.Site> out = new ArrayList<>(sites);
        out.sort((a, b) -> Ledger.KEY_ORDER.compare(Ledger.tuple(a), Ledger.tuple(b)));
        return out;
    }

    /** A copy of [site] with one field changed; `keep` turns a rename into a keep with after = before. */
    private static Ledger.Site with(Ledger.Site s, String field, String value, String second) {
        return switch (field) {
            case "before" -> new Ledger.Site(s.dex(), s.cls(), s.member(), s.kind(), s.ordinal(), s.locator(), value, second, "keep", s.reason(), s.launch(), s.evidence());
            case "after" -> new Ledger.Site(s.dex(), s.cls(), s.member(), s.kind(), s.ordinal(), s.locator(), s.before(), value, "rename", s.reason(), s.launch(), s.evidence());
            case "ordinal" -> new Ledger.Site(s.dex(), s.cls(), s.member(), s.kind(), Integer.parseInt(value), s.locator(), s.before(), s.after(), s.decision(), s.reason(), s.launch(), s.evidence());
            case "locator" -> new Ledger.Site(s.dex(), s.cls(), s.member(), s.kind(), s.ordinal(), value, s.before(), s.after(), s.decision(), s.reason(), s.launch(), s.evidence());
            case "member" -> new Ledger.Site(s.dex(), s.cls(), value, s.kind(), s.ordinal(), s.locator(), s.before(), s.after(), s.decision(), s.reason(), s.launch(), s.evidence());
            case "keep" -> new Ledger.Site(s.dex(), s.cls(), s.member(), s.kind(), s.ordinal(), s.locator(), s.before(), s.before(), "keep", s.reason(), s.launch(), s.evidence());
            default -> throw new IllegalArgumentException(field);
        };
    }

    private static String shift(String locator) {
        int n = Integer.parseInt(locator.substring("insn/".length()));
        return "insn/" + (n + 100000);
    }

    private static List<Ledger.Count> bumped(List<Ledger.Count> counts, boolean before) {
        List<Ledger.Count> out = new ArrayList<>(counts);
        for (int i = 0; i < out.size(); i++) {
            Ledger.Count c = out.get(i);
            if (c.before() > 0) {
                out.set(i, before ? new Ledger.Count(c.dex(), c.kind(), c.value(), c.before() + 1, c.after()) : new Ledger.Count(c.dex(), c.kind(), c.value(), c.before(), c.after() + 1));
                return out;
            }
        }
        throw new IllegalStateException("no nonzero count");
    }

    private static List<Ledger.Count> withExtraValue(List<Ledger.Count> counts) {
        List<Ledger.Count> out = new ArrayList<>(counts);
        for (String dex : Pins.DEX) for (String kind : Pins.KINDS) out.add(new Ledger.Count(dex, kind, "test.invalid", 0, 0));
        out.sort((a, b) -> Ledger.KEY_ORDER.compare(new String[] {a.dex(), a.kind(), a.value()}, new String[] {b.dex(), b.kind(), b.value()}));
        return out;
    }

    // ---- canonical writer ----

    private static String write(Ledger ledger) {
        return write(ledger, null, null);
    }

    private static String write(Ledger ledger, SiteEdit sites, CountEdit counts) {
        List<Ledger.Site> siteRows = sites == null ? ledger.sites : sites.apply(ledger.sites);
        List<Ledger.Count> countRows = counts == null ? ledger.counts : counts.apply(ledger.counts);
        StringBuilder out = new StringBuilder("{\n\"schema\":1,\n\"inputSha256\":").append(Json.quote(ledger.inputSha256)).append(",\n\"sites\":[\n");
        for (int i = 0; i < siteRows.size(); i++) {
            Ledger.Site s = siteRows.get(i);
            out.append("{\"dex\":").append(Json.quote(s.dex()))
                    .append(",\"class\":").append(Json.quote(s.cls()))
                    .append(",\"member\":").append(Json.quote(s.member()))
                    .append(",\"kind\":").append(Json.quote(s.kind()))
                    .append(",\"ordinal\":").append(s.ordinal())
                    .append(",\"locator\":").append(Json.quote(s.locator()))
                    .append(",\"before\":").append(Json.quote(s.before()))
                    .append(",\"after\":").append(Json.quote(s.after()))
                    .append(",\"decision\":").append(Json.quote(s.decision()))
                    .append(",\"reason\":").append(Json.quote(s.reason()))
                    .append(",\"launch\":").append(Json.quote(s.launch()))
                    .append(",\"evidence\":").append(Json.quote(s.evidence()))
                    .append(i + 1 < siteRows.size() ? "},\n" : "}\n");
        }
        out.append("],\n\"counts\":[\n");
        for (int i = 0; i < countRows.size(); i++) {
            Ledger.Count c = countRows.get(i);
            out.append("{\"dex\":").append(Json.quote(c.dex()))
                    .append(",\"kind\":").append(Json.quote(c.kind()))
                    .append(",\"value\":").append(Json.quote(c.value()))
                    .append(",\"before\":").append(c.before())
                    .append(",\"after\":").append(c.after())
                    .append(i + 1 < countRows.size() ? "},\n" : "}\n");
        }
        return out.append("]\n}\n").toString();
    }
}
