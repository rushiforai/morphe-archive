package santodan.patches;

import app.morphe.patcher.util.proxy.mutableTypes.*;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.builder.instruction.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.instruction.formats.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef;
import com.android.tools.smali.dexlib2.immutable.reference.*;
import com.android.tools.smali.dexlib2.rewriter.*;
import java.nio.file.*;
import java.util.*;
import java.util.function.*;
import santodan.patches.MonetBytecode.*;

/** Runs the any-version matchers on every Monet build available and compares them with the reviewed patches. */
public final class VerifyMonetAny {
    static final String EXTENSION = MonetCatalogChannelsPatch.EXTENSION;
    static void require(boolean ok, String message) { if (!ok) throw new AssertionError(message); }

    static Plan catalog(List<? extends ClassDef> c) { return MonetCatalogChannelsAny.resolve(c); }
    static Plan cards(List<? extends ClassDef> c) { return MonetDisplayedCardsAny.resolve(c); }
    static String rejected(Runnable run, String expected) {
        try { run.run(); } catch (IllegalStateException e) {
            require(e.getMessage().contains(expected), "Rejected for another reason. Expected \"" + expected + "\", got: " + e.getMessage()); return e.getMessage(); }
        throw new AssertionError("Accepted, but should be rejected: " + expected);
    }

    // ---- Applying a plan or the reviewed edits to copies ----
    static Map<String,MutableMethod> patched(Plan plan) {
        Map<String,MutableMethod> result = new TreeMap<>();
        for (Method m : plan.roles.values()) if (plan.edits.containsKey(m.toString())) { var copy = new MutableMethod(m); Plan.apply(copy, plan.edits.get(m.toString()), new Code(m)); result.put(m.toString(), copy); }
        require(result.keySet().equals(plan.edits.keySet()), "Edit without a role");
        return result;
    }
    static Map<String,MutableMethod> reviewed(Map<String,Method> contracts, List<String> targets, Consumer<MutableMethod> apply) {
        Map<String,MutableMethod> result = new TreeMap<>();
        for (String s : targets) { var copy = new MutableMethod(contracts.get(s)); apply.accept(copy); result.put(s, copy); }
        return result;
    }
    static List<ClassDef> with(List<? extends ClassDef> classes, Map<String,MutableMethod> methods) {
        Map<String,List<MutableMethod>> byType = new HashMap<>(); methods.values().forEach(m -> byType.computeIfAbsent(m.getDefiningClass(), k -> new ArrayList<>()).add(m));
        List<ClassDef> result = new ArrayList<>();
        for (ClassDef c : classes) {
            var changed = byType.get(c.getType()); if (changed == null) { result.add(c); continue; }
            var copy = new MutableClass(c);
            for (var m : changed) { require(copy.getMethods().removeIf(x -> x.toString().equals(m.toString())), "Lost " + m); copy.getMethods().add(m); }
            result.add(copy);
        }
        return result;
    }
    static List<ClassDef> alter(List<? extends ClassDef> classes, String signature, Consumer<MutableMethod> change) {
        String type = signature.substring(0, signature.indexOf("->")); List<ClassDef> result = new ArrayList<>(classes);
        for (int n = 0; n < result.size(); n++) if (result.get(n).getType().equals(type)) {
            var copy = new MutableClass(result.get(n)); change.accept(copy.getMethods().stream().filter(m -> m.toString().equals(signature)).findFirst().orElseThrow()); result.set(n, copy); return result; }
        throw new AssertionError("No class for " + signature);
    }

    // ---- Readable instructions; branch targets are instruction indexes ----
    static List<String> text(Method m) {
        var ins = MonetPremiumPatch.instructions(m); Map<Integer,Integer> index = new HashMap<>(); int[] address = new int[ins.size()]; int at = 0;
        for (int n = 0; n < ins.size(); n++) { address[n] = at; index.put(at, n); at += ins.get(n).getCodeUnits(); }
        List<String> result = new ArrayList<>();
        for (int n = 0; n < ins.size(); n++) {
            Instruction i = ins.get(n); StringBuilder b = new StringBuilder(operands(i, r -> r.toString()));
            if (i instanceof SwitchPayload) for (SwitchElement e : ((SwitchPayload) i).getSwitchElements()) b.append(' ').append(e.getKey());
            else if (i instanceof OffsetInstruction) b.append(" ->").append(index.get(address[n] + ((OffsetInstruction) i).getCodeOffset()) - n);
            result.add(b.toString());
        }
        return result;
    }
    static String operands(Instruction i, Function<Reference,String> name) {
        StringBuilder b = new StringBuilder(i.getOpcode().name);
        if (i instanceof RegisterRangeInstruction || i instanceof FiveRegisterInstruction) b.append(Code.arguments(i));
        else {
            if (i instanceof OneRegisterInstruction) b.append(" v").append(((OneRegisterInstruction) i).getRegisterA());
            if (i instanceof TwoRegisterInstruction) b.append(",v").append(((TwoRegisterInstruction) i).getRegisterB());
            if (i instanceof ThreeRegisterInstruction) b.append(",v").append(((ThreeRegisterInstruction) i).getRegisterC());
        }
        if (i instanceof WideLiteralInstruction) b.append(" #").append(((WideLiteralInstruction) i).getWideLiteral());
        if (i instanceof ReferenceInstruction) b.append(' ').append(name.apply(((ReferenceInstruction) i).getReference()));
        return b.toString();
    }
    static List<String> withoutBranches(List<String> code) { List<String> r = new ArrayList<>(); for (String s : code) r.add(s.replaceAll(" ->-?[0-9]+$", " ->")); return r; }

    /** The reviewed callbacks and their any-version counterparts, reduced to what they do with which registers. */
    static List<String> normal(List<String> code) {
        List<String> r = new ArrayList<>();
        for (String s : withoutBranches(code)) {
            String hook = s.contains(EXTENSION + "->") ? s.substring(s.indexOf("->") + 2, s.indexOf('(')) : ""; String regs = s.startsWith("invoke") ? s.substring(s.indexOf('['), s.indexOf(']') + 1) : "";
            var words = regs.length() < 3 ? List.<String>of() : List.of(regs.substring(1, regs.length() - 1).split(", "));
            if (hook.startsWith("contentPicker")) s = "PICKER" + regs;
            else if (hook.startsWith("rowItems")) s = "ROWITEMS" + regs;
            else if (hook.equals("hidden")) s = "HIDDEN" + words.get(0) + "," + words.get(1);
            else if (hook.equals("hidden1110")) s = "HIDDEN" + words.get(0) + "," + words.get(2);
            else if (hook.equals("allowed") || s.contains("Ljava/util/Map;->containsKey(")) s = "CONTAINS" + regs;
            r.add(s);
        }
        return r;
    }
    static String temporary(List<String> code) {
        int at = 0; while (!code.get(at).contains("->wrap(")) at++; String register = code.get(at + 1).split(" ")[1];
        for (int n = at + 1; n <= at + 3; n++) { require(code.get(n).contains(" " + register), "Flow store " + code.get(n)); code.set(n, code.get(n).replaceFirst(" " + register + "\\b", " FREE")); }
        return register;
    }
    /** Take one hook and its move-result out; returns its index in the method without it. */
    static int take(List<String> code, String marker, List<String> taken) {
        int at = -1; for (int n = 0; n < code.size(); n++) if (code.get(n).contains(marker)) { require(at < 0, "Two hooks " + marker); at = n; }
        require(at >= 0 && code.get(at + 1).startsWith("move-result-object"), "Missing hook " + marker); taken.add(code.remove(at)); taken.add(code.remove(at)); return at;
    }

    /** Each target must be the reviewed one with the same edits; every accepted difference is spelled out here. */
    static void compareCatalog(String version, Plan plan, Map<String,MutableMethod> any, Map<String,MutableMethod> exact) {
        require(any.keySet().equals(exact.keySet()), version + " targets differ: " + any.keySet() + " / " + exact.keySet());
        Set<String> different = new TreeSet<>(); Map<String,String> roles = new HashMap<>(); plan.roles.forEach((r, m) -> roles.put(m.toString(), r));
        for (String s : exact.keySet()) {
            var a = text(any.get(s)); var b = text(exact.get(s)); if (a.equals(b)) continue;
            String role = roles.get(s); different.add(role); a = normal(a); b = normal(b);
            if (role.equals("state")) {
                List<String> x = new ArrayList<>(), y = new ArrayList<>(); int i = take(a, "ROWITEMS", x), j = take(b, "ROWITEMS", y); require(x.equals(y), "Different row item hook: " + x + " / " + y);
                // Both lie before the loop reads the list, at most the loop's new ArrayList() apart.
                for (int n = Math.min(i, j); n < Math.max(i, j); n++) require(a.get(n).contains("Ljava/util/ArrayList;") && !a.get(n).contains(x.get(1).split(" ")[1] + " "), "Row items hook moved across " + a.get(n));
            } else if (role.equals("header")) {
                List<String> x = new ArrayList<>(), y = new ArrayList<>(); int i = take(a, "->contentLabel(", x), j = take(b, "->contentLabel(", y); require(x.equals(y), "Different label hook");
                require(version.equals("1.1.1") && i == 107 && j == 112, "Label hook position " + i + "/" + j);
            } else if (role.equals("model")) {
                // The source flow stays live, so both store through a register nothing reads afterwards; only its number may differ.
                String x = temporary(a), y = temporary(b); System.out.println("      " + version + " flow store uses free register " + x + " (reviewed " + y + ")");
            } else require(role.equals("picker"), version + ": unexplained difference in " + role);
            require(a.equals(b), version + ": edits differ in " + role + " " + firstDifference(a, b));
        }
        Set<String> expected = version.equals("1.1.10") ? Set.of("picker") : version.equals("1.1.2") ? Set.of("picker", "state", "model") : Set.of("picker", "state", "header", "model");
        require(different.equals(expected), version + ": methods with another callback " + different);
        System.out.println("PASS: catalog " + version + ": " + exact.size() + " reviewed targets and sites; identical instructions except " + different);
    }
    static String firstDifference(List<String> a, List<String> b) { for (int n = 0; n < Math.min(a.size(), b.size()); n++) if (!a.get(n).equals(b.get(n))) return n + ": " + a.get(n) + " / " + b.get(n); return "length " + a.size() + "/" + b.size(); }

    // ---- Consistent renaming of every obfuscated class and member ----
    static final class Names {
        final Set<String> keep = new HashSet<>(List.of("get", "add", "put", "run", "set"));
        final Rewriters rewriters;
        Names(List<? extends ClassDef> classes) {
            Set<String> own = new HashSet<>(); classes.forEach(c -> own.add(c.getType()));
            for (ClassDef c : classes) for (Method m : c.getMethods()) {
                if (!c.getType().startsWith("La/")) keep.add(m.getName());
                for (Instruction i : MonetPremiumPatch.instructions(m)) { var r = MonetBytecode.method(i); if (r != null && (!own.contains(r.getDefiningClass()) || !r.getDefiningClass().startsWith("La/"))) keep.add(r.getName()); }
            }
            rewriters = new DexRewriter(new RewriterModule() {
                @Override public Rewriter<String> getTypeRewriter(Rewriters r) { return new TypeRewriter() { @Override protected String rewriteUnwrappedType(String value) { return type(value); } }; }
                @Override public Rewriter<FieldReference> getFieldReferenceRewriter(Rewriters r) { return f -> new ImmutableFieldReference(r.getTypeRewriter().rewrite(f.getDefiningClass()), f.getDefiningClass().startsWith("La/") ? member(f.getName()) : f.getName(), r.getTypeRewriter().rewrite(f.getType())); }
                @Override public Rewriter<MethodReference> getMethodReferenceRewriter(Rewriters r) { return m -> {
                    List<String> p = new ArrayList<>(); for (CharSequence t : m.getParameterTypes()) p.add(r.getTypeRewriter().rewrite(t.toString()));
                    return new ImmutableMethodReference(r.getTypeRewriter().rewrite(m.getDefiningClass()), m.getDefiningClass().startsWith("La/") && !keep.contains(m.getName()) ? member(m.getName()) : m.getName(), p, r.getTypeRewriter().rewrite(m.getReturnType())); }; }
            });
        }
        static String type(String t) { return t.startsWith("La/") ? "Lzz/" + new StringBuilder(t.substring(3, t.length() - 1)).reverse() + "Q;" : t; }
        static String member(String n) { return n.length() <= 3 ? "x" + n + "0" : n; }
        String reference(Reference r) {
            if (r instanceof MethodReference) return rewriters.getMethodReferenceRewriter().rewrite((MethodReference) r).toString();
            if (r instanceof FieldReference) return rewriters.getFieldReferenceRewriter().rewrite((FieldReference) r).toString();
            return r instanceof TypeReference ? rewriters.getTypeRewriter().rewrite(((TypeReference) r).getType()) : r.toString();
        }
        static final Set<String> METHODS = Set.of("functionInvoke", "stateFlow", "stateFlowSet", "combine", "reader", "converter", "sources", "nativeFilter", "generic", "rowSelection");
        String binding(String key, String value) {
            List<String> parts = new ArrayList<>();
            for (String p : value.split(",", -1)) { String[] at = p.split("#"); String c = at[0].startsWith("a.") ? MonetBytecode.name(type("L" + at[0].replace('.', '/') + ";")) : at[0];
                parts.add(at.length == 1 ? c : c + "#" + (METHODS.contains(key) && keep.contains(at[1]) ? at[1] : member(at[1]))); }
            return String.join(",", parts);
        }
        List<ClassDef> classes(List<? extends ClassDef> input) {
            List<ClassDef> result = new ArrayList<>(); for (ClassDef c : input) result.add(ImmutableClassDef.of(rewriters.getClassDefRewriter().rewrite(c))); Collections.reverse(result); return result; }
    }
    static List<String> describe(Plan plan, Names names) {
        List<String> result = new ArrayList<>(); Function<Reference,String> name = r -> names == null ? r instanceof TypeReference ? ((TypeReference) r).getType() : r.toString() : names.reference(r);
        plan.roles.forEach((role, m) -> { result.add(role + " " + name.apply(ImmutableMethodReference.of(m)));
            for (var e : plan.edits.getOrDefault(m.toString(), List.of())) for (var i : e.code) result.add(role + " " + e.index + e.replace + " " + operands(i, name)); });
        plan.bindings.forEach((k, v) -> result.add(k + "=" + (names == null ? v : names.binding(k, v)))); plan.added.forEach(m -> result.add(m.toString()));
        return result;
    }
    static void renamed(String version, List<ClassDef> classes, Plan catalog, Plan cards) {
        Names names = new Names(classes); var copy = names.classes(classes);
        int still = 0; for (ClassDef c : copy) if (c.getType().startsWith("La/")) still++;
        require(still == 0 && copy.size() == classes.size(), "Renaming incomplete");
        require(MonetCatalogChannelsPatch.reviewedLayout(copy) == null && MonetDisplayedCardsPatch.reviewedPicker(copy) == null, "An exact contract accepted renamed classes");
        var expected = describe(catalog, names); var actual = describe(catalog(copy), null); require(actual.equals(expected), "Catalog match depends on names: " + firstDifference(actual, expected));
        if (cards != null) { expected = describe(cards, names); actual = describe(cards(copy), null); require(actual.equals(expected), "Cards match depends on names: " + firstDifference(actual, expected)); }
        System.out.println("PASS: " + version + " with every class and short member renamed and class order reversed: same methods, sites, registers and bindings" + (cards == null ? " (catalog)" : " (catalog, cards)"));
    }

    // ---- Altered input ----
    static int literal(Method m, int value) { var ins = MonetPremiumPatch.instructions(m); int found = -1; for (int n = 0; n < ins.size(); n++) if (ins.get(n) instanceof NarrowLiteralInstruction && ins.get(n).getOpcode().name.startsWith("const") && ((NarrowLiteralInstruction) ins.get(n)).getNarrowLiteral() == value) found = n; return found; }
    static void closed(List<ClassDef> original, Plan catalog, Plan cards) {
        var state = catalog.roles.get("state"); var clamp = cards.roles.get("clamp"); int count = 0;
        String before = fingerprint(original);
        // Catalog.
        rejected(() -> catalog(without(original, catalog.roles.get("reader").getDefiningClass())), ""); count++;
        var twice = new ArrayList<>(original); twice.add(original.get(0)); rejected(() -> catalog(twice), "duplicate class"); rejected(() -> cards(twice), "duplicate class"); count += 2;
        var both = with(original, patched(catalog)); rejected(() -> catalog(both), "already contains this patch"); count++;
        rejected(() -> catalog(alter(original, state.toString(), m -> m.getImplementation().removeInstruction(edit(catalog, state, "matches110")))), "custom media row reducer"); count++;
        int selected = edit(catalog, state, "selection"); int id = ((OneRegisterInstruction) MonetPremiumPatch.instructions(state).get(selected + 1)).getRegisterA();
        rejected(() -> catalog(alter(original, state.toString(), m -> m.getImplementation().addInstruction(selected + 2, new BuilderInstruction35c(Opcode.INVOKE_VIRTUAL, 1, id, 0, 0, 0, 0, new ImmutableMethodReference("Ljava/lang/String;", "length", List.of(), "I"))))), "known use of the row app"); count++;
        rejected(() -> catalog(alter(original, catalog.roles.get("filter").toString(), m -> m.getImplementation().removeInstruction(edit(catalog, catalog.roles.get("filter"), "disabled")))), "disabled app test"); count++;
        rejected(() -> catalog(alter(original, catalog.roles.get("header").toString(), m -> { int at = catalog.edits.get(m.toString()).get(0).index; m.getImplementation().removeInstruction(at - 1); })), "content label"); count++;
        rejected(() -> catalog(copyMethod(original, catalog.roles.get("reader"))), "preview program reader"); count++;
        String owner = "L" + catalog.bindings.get("itemOwner").replace('.', '/').replace("#", ";->");
        rejected(() -> catalog(hide(original, owner)), "public native field"); count++;
        rejected(() -> catalog(alter(original, "Lcom/klevico/monet/MainActivity;->onPause()V", m -> m.setName("onPaused"))), "MainActivity.onPause"); count++;
        // Cards.
        var patchedCards = with(original, patched(cards)); rejected(() -> cards(patchedCards), "already contains this patch"); count++;
        rejected(() -> cards(alter(original, clamp.toString(), m -> set(m, 20, 30))), "clamp"); count++;
        var options = cards.roles.get("options"); rejected(() -> cards(alter(original, options.toString(), m -> { while (literal(m, 20) >= 0) set(m, 20, 21); })), "option list"); count++;
        rejected(() -> cards(copyMethod(original, clamp)), "clamp"); count++;
        var label = cards.roles.get("label"); rejected(() -> cards(alter(original, label.toString(), m -> { int at = cards.edits.get(m.toString()).get(0).index; m.getImplementation().removeInstruction(at); })), "option label"); count++;
        rejected(() -> cards(alterKey(original)), "preset schema entries"); count++;
        require(before.equals(fingerprint(original)), "A rejected match changed its input");
        // Regular and any-version variants refuse each other in both orders.
        rejected(() -> MonetCatalogChannels1110.validate(both), ""); rejected(() -> MonetDisplayedCards1110.validate(patchedCards), "");
        var exactCatalog = with(original, reviewed(MonetCatalogChannels1110.validate(original), MonetCatalogChannels1110.TARGETS, MonetCatalogChannels1110::apply));
        var exactCards = with(original, reviewed(MonetDisplayedCards1110.validate(original), MonetDisplayedCards1110.TARGETS, MonetDisplayedCards1110::apply));
        rejected(() -> catalog(exactCatalog), "already contains this patch"); rejected(() -> cards(exactCards), "already contains this patch"); count += 4;
        System.out.println("PASS: " + count + " altered, incomplete, duplicated or already patched 1.1.10 inputs rejected without changes");
        // The other patch of either kind may already be applied.
        require(describe(catalog(patchedCards), null).equals(describe(catalog, null)) && describe(catalog(exactCards), null).equals(describe(catalog, null)), "Catalog match changed by the cards patch");
        require(describe(cards(both), null).equals(describe(cards, null)) && describe(cards(exactCatalog), null).equals(describe(cards, null)), "Cards match changed by the catalog patch");
        MonetDisplayedCards1110.validate(both); MonetCatalogChannels1110.validate(patchedCards);
        System.out.println("PASS: 1.1.10 cards and catalog match in both orders, with any-version or regular counterpart");
    }
    static String fingerprint(List<ClassDef> classes) { long h = 0; for (ClassDef c : classes) for (Method m : c.getMethods()) h = h * 31 + (m.toString() + MonetPremiumPatch.instructions(m).size()).hashCode(); return Long.toString(h); }
    static int edit(Plan plan, Method m, String hook) { for (var e : plan.edits.get(m.toString())) for (var i : e.code) if (MonetBytecode.method(i) != null && MonetBytecode.method(i).getName().equals(hook)) return e.index; throw new AssertionError(hook); }
    static void set(MutableMethod m, int from, int to) { int at = literal(m, from); require(at >= 0, "No literal " + from); m.getImplementation().replaceInstruction(at, new BuilderInstruction21s(Opcode.CONST_16, ((OneRegisterInstruction) MonetPremiumPatch.instructions(m).get(at)).getRegisterA(), to)); }
    static List<ClassDef> without(List<ClassDef> classes, String type) { var r = new ArrayList<>(classes); require(r.removeIf(c -> c.getType().equals(type)), "No " + type); return r; }
    static List<ClassDef> copyMethod(List<ClassDef> classes, Method m) { var r = new ArrayList<>(classes); for (int n = 0; n < r.size(); n++) if (r.get(n).getType().equals(m.getDefiningClass())) { var c = new MutableClass(r.get(n)); var copy = new MutableMethod(m); copy.setName("second"); c.getMethods().add(copy); r.set(n, c); } return r; }
    static List<ClassDef> hide(List<ClassDef> classes, String field) { var r = new ArrayList<>(classes); String type = field.substring(0, field.indexOf("->")), name = field.substring(field.indexOf("->") + 2);
        for (int n = 0; n < r.size(); n++) if (r.get(n).getType().equals(type)) { var c = new MutableClass(r.get(n)); for (var f : c.getFields()) if (f.getName().equals(name)) f.setAccessFlags(f.getAccessFlags() & ~1 | 2); r.set(n, c); } return r; }
    static List<ClassDef> alterKey(List<ClassDef> classes) {
        List<ClassDef> r = new ArrayList<>(classes);
        for (int n = 0; n < r.size(); n++) { MutableClass c = null; for (Method m : r.get(n).getMethods()) { var ins = MonetPremiumPatch.instructions(m); for (int k = 0; k < ins.size(); k++) if ("live_channel_card_limit".equals(MonetBytecode.string(ins.get(k)))) {
            if (c == null) c = new MutableClass(r.get(n)); int at = k; c.getMethods().stream().filter(x -> x.toString().equals(m.toString())).findFirst().orElseThrow().getImplementation().replaceInstruction(at, new BuilderInstruction21c(Opcode.CONST_STRING, ((OneRegisterInstruction) ins.get(k)).getRegisterA(), new ImmutableStringReference("other_limit"))); } } if (c != null) r.set(n, c); }
        return r;
    }

    // ---- Versions ----
    static void version(String version, List<ClassDef> classes, String[] args) throws Exception {
        String layout = MonetCatalogChannelsPatch.reviewedLayout(classes), picker = MonetDisplayedCardsPatch.reviewedPicker(classes);
        require(Objects.equals(picker, version.equals("1.1.10") ? null : version), version + " picker family " + picker);
        require(Objects.equals(layout, Set.of("1.1.10", "1.1.2").contains(version) ? null : version), version + " catalog layout " + layout);
        if (version.equals("1.0.97")) {
            rejected(() -> catalog(classes), "mediaChannel"); rejected(() -> cards(classes), "option list");
            System.out.println("PASS: 1.0.97 uses the reviewed exact cards and catalog contracts; both structural matchers refuse it"); return;
        }
        Plan catalog = catalog(classes);
        Map<String,MutableMethod> any = patched(catalog), exact;
        if (version.equals("1.1.10")) exact = reviewed(MonetCatalogChannels1110.validate(classes), MonetCatalogChannels1110.TARGETS, MonetCatalogChannels1110::apply);
        else if (version.equals("1.1.2")) exact = reviewed(MonetCatalogChannels112.validate(classes), MonetCatalogChannels112.TARGETS, MonetCatalogChannels112::apply);
        else exact = reviewed(MonetCatalogChannels111.validate(classes), MonetCatalogChannels111.TARGETS, MonetCatalogChannels111::apply);
        compareCatalog(version, catalog, any, exact); bindings(version, catalog);
        for (var m : any.values()) MonetHookTypes.check(m, classes, "Lsoftware/santodan/extension/");
        Plan cards = null;
        if (version.equals("1.1.10")) {
            cards = cards(classes); var mine = patched(cards); var reviewed = reviewed(MonetDisplayedCards1110.validate(classes), MonetDisplayedCards1110.TARGETS, MonetDisplayedCards1110::apply);
            require(mine.keySet().equals(reviewed.keySet()), "Cards targets differ");
            for (String s : mine.keySet()) { require(text(mine.get(s)).equals(text(reviewed.get(s))), "Cards edits differ in " + s + " " + firstDifference(text(mine.get(s)), text(reviewed.get(s)))); MonetHookTypes.check(mine.get(s), classes, "Lsoftware/santodan/extension/"); }
            System.out.println("PASS: cards 1.1.10: 4 reviewed targets; identical instructions");
        } else { rejected(() -> cards(classes), "option list"); System.out.println("PASS: cards " + version + ": reviewed +/- picker contract selected; value selector matcher refuses it"); }
        renamed(version, classes, catalog, cards);
        if (version.equals("1.1.10")) { closed(classes, catalog, cards); runtime(catalog, args); }
    }
    /** Names the reviewed runtime uses for each version, against the names found by structure. */
    static void bindings(String version, Plan plan) {
        String[] keys = {"a.vv0", "a.ip4", "a.vs0", "a.kv1", "a.lv1", "a.mv1", "a.wu1", "a.in1", "a.pt5", "a.do4", "a.gt4", "a.wr4", "a.vr4", "itemKey", "itemOwner", "rowPackages", "programChannel", "programArtwork", "programOwner", "readerItems", "optionId", "optionChannel",
            "channelId", "callbackActions", "callbackRow", "functionInvoke", "actionChannel", "actionPackages", "stateFlow", "stateFlowSet", "combine", "reader", "converter", "sources", "nativeFilter", "generic", "rowSelection"};
        String values = version.equals("1.1.10") ? "a.a61 a.go5 a.r31 a.s82 a.t82 a.u82 a.e82 a.xy1 a.zh7 a.l03 a.g06 a.xr5 a.wr5 a.r31#y a.r31#b a.b61#g a.zh7#c a.zh7#f a.zh7#b a.ja7#a a.g06#a a.wr5#a a.go5#c a.c34#l a.c34#m a.s82#j a.kr3#H a.kr3#P a.es5#A a.k39#j a.g40#y a.fi7#m a.fi7#n a.ym0#s a.cw8#D a.eu4#t1 a.b61#e"
            : version.equals("1.1.2") ? "a.rx0 a.zy4 a.iv0 a.vx1 a.wx1 a.xx1 a.hx1 a.ap1 a.i86 a.sk4 a.h35 a.r15 a.q15 a.iv0#o a.iv0#b a.sx0#g a.i86#c a.i86#f a.i86#b a.e16#a a.h35#a a.q15#a a.zy4#c a.jf3#l a.jf3#m a.vx1#f a.l53#H a.l53#P a.td5#a a.jl7#j a.s39#z a.n86#m a.n86#n a.gf4#z a.ke3#D a.ea4#H1 a.sx0#h"
            : "a.mx0 a.ov4 a.mu0 a.jx1 a.kx1 a.lx1 a.vw1 a.ap1 a.n46 a.ss4 a.lz4 a.by4 a.ay4 a.mu0#n a.mu0#b a.nx0#g a.n46#c a.n46#f a.n46#b a.rx5#a a.lz4#a a.ay4#a a.ov4#c a.nd3#l a.nd3#m a.jx1#f a.o43#F a.o43#M a.lz7#g a.w47#j a.zl0#q a.s46#l a.s46#m a.b42#n a.m42#d0 a.b84#E1 a.nx0#i";
        String[] expected = values.split(" "); require(expected.length == keys.length, "Reviewed name table");
        for (int n = 0; n < keys.length; n++) require(expected[n].equals(plan.bindings.get(keys[n])), version + " binding " + keys[n] + ": " + plan.bindings.get(keys[n]) + " / " + expected[n]);
        require(plan.bindings.size() == keys.length + 3 && plan.bindings.keySet().containsAll(List.of("genericTypes", "pickerRoles", "pickerFlags")), "Binding set " + plan.bindings.keySet());
        System.out.println("PASS: catalog " + version + ": " + keys.length + " runtime names equal the reviewed ones");
    }
    /** Production runtime on the 1.1.10 fixture ABI, with every name taken from the resolved bindings. */
    static void runtime(Plan plan, String[] args) throws Exception {
        String fixture = Files.readString(Path.of(args[7])).replace("\r\n", "\n"); StringBuilder names = new StringBuilder(); plan.bindings.forEach((k, v) -> names.append(k).append('=').append(v).append(';'));
        Map<String,String> changes = new LinkedHashMap<>();
        changes.put("NativeLayout.modern=true;NativeLayout.v1110=true;", "NativeLayout.bindings=\"" + names + "\";");
        changes.put("contentPicker1110(\"Content\",", "contentPickerAny(new Object[]{\"Content\",");
        // The matcher only accepts a screen that leaves the second action unset.
        changes.put("Set.of(),Set.of(),action,callback,(c82)()->null,new r92(),11,22,7968);", "Set.of(),Set.of(),null,callback,(c82)()->null,new r92(),11,22,7968});");
        changes.put("check(eu4.second.a(action).equals(Boolean.TRUE),\"Auxiliary callback not mapped\");", "check(eu4.second==null,\"Unset action changed\");");
        for (var e : changes.entrySet()) { require(fixture.split(java.util.regex.Pattern.quote(e.getKey()), -1).length == 2, "Fixture changed: " + e.getKey()); fixture = fixture.replace(e.getKey(), e.getValue()); }
        Path root = Path.of(args[5], "runtime"); Files.createDirectories(root); Path file = root.resolve("AnyFixture.java"); Files.writeString(file, fixture);
        VerifyMonetCatalog1110Runtime.main(new String[]{args[6], root.toString(), file.toString()});
        System.out.println("PASS: the run above used the any-version runtime path with resolved bindings only");
    }
    // ---- Whole patched apps, used by the bundle check ----
    /** What the four row patches should produce, applied in the given order to plain copies. */
    static List<ClassDef> expected(String version, List<ClassDef> original, List<String> names) {
        List<ClassDef> classes = original; boolean list = version.equals("1.1.10");
        for (String name : names) {
            boolean any = name.endsWith("(Experimental, any version)"), rows = name.startsWith(MonetCatalogChannelsPatch.NAME); List<ClassDef> now = classes;
            Map<String,MutableMethod> changed = rows
                ? any ? patched(catalog(now)) : list ? reviewed(MonetCatalogChannels1110.validate(now), MonetCatalogChannels1110.TARGETS, MonetCatalogChannels1110::apply) : reviewed(MonetCatalogChannels112.validate(now), MonetCatalogChannels112.TARGETS, MonetCatalogChannels112::apply)
                : any && list ? patched(cards(now)) : list ? reviewed(MonetDisplayedCards1110.validate(now), MonetDisplayedCards1110.TARGETS, MonetDisplayedCards1110::apply) : reviewed(MonetDisplayedCards112.validate(now), MonetDisplayedCards112.TARGETS, MonetDisplayedCards112::apply);
            classes = with(classes, changed);
        }
        return classes;
    }
    /** Encoding width only: the DEX writer may choose another goto or string opcode. */
    static List<String> stored(Method m) { List<String> r = new ArrayList<>(); for (String s : text(m)) if (!s.equals("nop")) r.add(s.replaceFirst("^goto/(16|32)", "goto").replaceFirst("^const-string/jumbo", "const-string")); return r; }
    public static void audit(String version, List<ClassDef> original, List<ClassDef> patched, List<String> names) {
        Map<String,Method> want = new HashMap<>(), before = new HashMap<>(); Set<String> types = new HashSet<>(), seen = new HashSet<>(), callbacks = new HashSet<>(), calls = new TreeSet<>(); int changed = 0; Map<String,String> bindings = new HashMap<>();
        for (ClassDef c : expected(version, original, names)) { types.add(c.getType()); for (Method m : c.getMethods()) want.put(m.toString(), m); }
        for (ClassDef c : original) for (Method m : c.getMethods()) before.put(m.toString(), m);
        int count = 0;
        for (ClassDef c : patched) {
            require(seen.add(c.getType()), "Duplicate class " + c.getType()); boolean own = c.getType().startsWith("Lsoftware/santodan/extension/"); require(own || types.contains(c.getType()), "Unexpected class " + c.getType());
            for (Field f : c.getFields()) if (own && f.getName().equals("bindings")) bindings.put(c.getType(), f.getInitialValue() == null ? null : ((com.android.tools.smali.dexlib2.iface.value.StringEncodedValue) f.getInitialValue()).getValue());
            for (Method m : c.getMethods()) {
                if (own) { if ((m.getAccessFlags() & 9) == 9) callbacks.add(m.toString()); continue; }
                Method expected = want.get(m.toString()); require(expected != null, "New native method " + m); count++; var a = stored(m); var b = stored(expected);
                require(a.equals(b) && m.getAccessFlags() == expected.getAccessFlags(), "Packaged method differs: " + m + (a.equals(b) ? "" : " " + firstDifference(a, b)));
                if (expected == before.get(m.toString()) || text(expected).equals(text(before.get(m.toString())))) continue;
                changed++; MonetHookTypes.check(m, patched, "Lsoftware/santodan/extension/");
                for (Instruction i : MonetPremiumPatch.instructions(m)) { var r = MonetBytecode.method(i); if (r != null && r.getDefiningClass().startsWith("Lsoftware/santodan/extension/")) calls.add(r.toString()); }
            }
        }
        require(count == want.size() && seen.containsAll(types), "Native method or class lost"); require(callbacks.containsAll(calls), "Missing runtime callback " + calls);
        String rows = names.stream().filter(n -> n.startsWith(MonetCatalogChannelsPatch.NAME)).findFirst().orElse(null);
        if (rows != null) { StringBuilder text = new StringBuilder(); if (rows.endsWith(")")) catalog(original).bindings.forEach((k, v) -> text.append(k).append('=').append(v).append(';'));
            String set = bindings.get(MonetCatalogChannelsAny.LAYOUT); require((set == null ? "" : set).equals(text.toString()), "Runtime bindings: " + set); }
        System.out.println("PASS: " + version + " " + names + ": " + changed + " changed native methods as resolved, " + (count - changed) + " unchanged; callbacks complete");
    }
    /** 1.1.10 APK, 1.1.2 APK, 1.1.1 catalog output, 1.1.1 cards output, 1.0.97 patched APK, work directory, extension source, 1.1.10 fixture. */
    public static void main(String[] args) throws Exception {
        version("1.1.10", MonetOriginals.apk(Path.of(args[0])), args);
        version("1.1.2", MonetOriginals.apk(Path.of(args[1])), args);
        if (Files.exists(Path.of(args[2])) && Files.exists(Path.of(args[3]))) version("1.1.1", MonetOriginals.recover111(Path.of(args[2]), Path.of(args[3])), args); else System.out.println("SKIPPED: 1.1.1 (no retained outputs)");
        if (Files.exists(Path.of(args[4]))) version("1.0.97", MonetOriginals.recover1097(Path.of(args[4])), args); else System.out.println("SKIPPED: 1.0.97 (no retained APK)");
        System.out.println("NOT VERIFIED: 1.1.0 (no Monet 1.1.0 binary in the workspace)");
    }
}
