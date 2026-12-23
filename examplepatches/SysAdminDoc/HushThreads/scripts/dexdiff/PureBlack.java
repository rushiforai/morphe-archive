package dexdiff;

import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import static dexdiff.Flow.*;
import static dexdiff.Names.*;
import static dexdiff.Registers.*;
import static dexdiff.Structure.*;
import static dexdiff.Support.*;

/** Pure black dark mode. */
final class PureBlack {
    /**
     * Where Pure black dark mode hooks: the #101010 loads of Threads' theme and of each helper it
     * builds its colors in, by method, and the dark color scheme's constructor call in its holder's
     * static initializer, with the registers of the scheme's #101010 backgrounds.
     */
    record PureBlackSites(Map<Method, List<Integer>> builders, Method initializer, int call, List<Integer> backgrounds) {}

    /** One build of a color scheme: its constructor call, the field it's stored in, and each color it passes, as far as literals tell, with its register. */
    record SchemeBuild(int call, String field, List<Long> colors, List<Integer> registers) {
        /** How light its opaque colors are on average: a dark scheme's are darker. */
        double lightness() {
            return colors.stream().filter(java.util.Objects::nonNull).map(c -> c >>> 32).filter(c -> c >>> 24 == 0xffL)
                    .mapToDouble(c -> 0.2126 * (c >> 16 & 0xff) + 0.7152 * (c >> 8 & 0xff) + 0.0722 * (c & 0xff)).average().orElse(Double.NaN);
        }
    }

    /**
     * Pure black dark mode: every place Threads' theme, or a helper it builds its colors in, loads
     * #101010 hands it to PureBlack.argb right after, on that register, and the dark color scheme's
     * #101010 backgrounds each go through PureBlack.color right before its constructor call. The
     * rest of those methods, the light scheme's build among them, stays as Threads wrote it, and
     * those are the only host calls.
     */
    static void featurePureBlack(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        PureBlackSites sites = featurePureBlackSites(clean);
        Map<String, Integer> loads = new TreeMap<>();
        for (Map.Entry<Method, List<Integer>> e : sites.builders().entrySet()) {
            List<Instruction> body = instructions(e.getKey());
            Map<Integer, Integer> hooks = new TreeMap<>();
            for (int load : e.getValue()) hooks.put(load + 1, registerA(body.get(load)));
            featureBody(e.getKey(), featureMethod(patched, featureSig(e.getKey())), 0, hooks, PURE_ARGB);
            if (!hooks.isEmpty()) loads.put(featureSig(e.getKey()), hooks.size());
        }
        featureHostCalls(patched, PURE_ARGB, loads);
        // Each background asked once, in any order, with nothing between the questions and the call.
        FeatureBlock backgrounds = (body, at) -> {
            Set<Integer> left = new TreeSet<>(sites.backgrounds());
            for (int n = 0; n < sites.backgrounds().size(); n++) {
                int hook = at + 2 * n;
                int[] registers = hook < body.size() && isStaticInvoke(body.get(hook).getOpcode()) ? invokeRegisters(body.get(hook)) : new int[0];
                requireFeature(registers.length > 0 && left.remove(registers[0]), "the dark scheme's backgrounds " + left
                        + " don't each ask " + PURE_COLOR + " right before its constructor, at instruction " + hook);
                featureCall(body, hook, PURE_COLOR, registers[0], registers[0]);
            }
            return 2 * sites.backgrounds().size();
        };
        featureBody(sites.initializer(), featureMethod(patched, featureSig(sites.initializer())), 0, Map.of(), PURE_COLOR, null,
                Map.of(sites.call(), backgrounds));
        featureHostCalls(patched, PURE_COLOR, Map.of(featureSig(sites.initializer()), sites.backgrounds().size()));
    }

    /**
     * Threads' theme, the one method holding its note, and the static calls it makes answering a
     * type it builds itself, with each one's #101010 loads; 450 loads it in one of those helpers,
     * not in the theme. Then the dark scheme: the theme reads a dark and a light one from two static
     * fields of one class, whose static initializer builds each once, straight through. The darker
     * is the dark one, and its backgrounds are the colors it passes as #101010 where the light one
     * passes white. None of them may be read again once the dark scheme is built, or the light one
     * would get the black too.
     */
    static PureBlackSites featurePureBlackSites(Map<String, List<Method>> clean) {
        Method theme = featureTarget(clean, m -> holdsNote(m, BDS_THEME_NOTE), "Threads' theme");
        List<Instruction> body = instructions(theme);
        Set<String> built = new HashSet<>();
        for (Instruction i : body) if (i.getOpcode() == Opcode.NEW_INSTANCE) built.add(reference(i));
        Map<Method, List<Integer>> builders = new LinkedHashMap<>();
        builders.put(theme, featureDarkLoads(theme));
        for (Instruction i : body) {
            if (!isStaticInvoke(i.getOpcode())) continue;
            MethodReference helper = (MethodReference) ((ReferenceInstruction) i).getReference();
            if (!built.contains(helper.getReturnType()) || !clean.containsKey(featureSig(helper))) continue;
            Method m = featureMethod(clean, featureSig(helper));
            if (!builders.containsKey(m)) builders.put(m, featureDarkLoads(m));
        }
        Set<String> schemes = new HashSet<>();
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (m.getName().equals("<init>") && m.getParameterTypes().size() >= SCHEME_COLORS
                    && m.getParameterTypes().stream().allMatch(p -> p.toString().equals("J"))) schemes.add(m.getDefiningClass());
        }
        Map<String, Set<String>> read = new LinkedHashMap<>();
        for (Instruction i : body) if (i.getOpcode() == Opcode.SGET_OBJECT) {
            FieldReference f = (FieldReference) ((ReferenceInstruction) i).getReference();
            if (schemes.contains(f.getType())) read.computeIfAbsent(f.getDefiningClass() + " " + f.getType(), k -> new TreeSet<>()).add(f.getName());
        }
        String pair = featureOne(read.entrySet().stream().filter(e -> e.getValue().size() == 2).map(Map.Entry::getKey).toList(),
                "the class holding Threads' dark and light color schemes");
        String holder = pair.substring(0, pair.indexOf(' ')), type = pair.substring(pair.indexOf(' ') + 1);
        Method initializer = featureMethod(clean, holder + "-><clinit>()V");
        List<Instruction> init = instructions(initializer);
        requireFeature(init.stream().noneMatch(i -> i instanceof OffsetInstruction && i.getOpcode() != Opcode.FILL_ARRAY_DATA),
                holder + " branches while it builds its color schemes");
        List<SchemeBuild> builds = featureSchemeBuilds(init, type).stream().filter(b -> read.get(pair).contains(b.field())).toList();
        requireFeature(builds.size() == 2, holder + " builds " + builds.size() + " of the color schemes Threads' theme reads, not a dark and a light one");
        boolean firstDark = Double.compare(builds.get(0).lightness(), builds.get(1).lightness()) <= 0;
        SchemeBuild dark = builds.get(firstDark ? 0 : 1), light = builds.get(firstDark ? 1 : 0);
        List<Integer> backgrounds = new ArrayList<>(), backgroundParameters = new ArrayList<>();
        for (int p = 0; p < dark.colors().size(); p++) {
            if (Long.valueOf(THREADS_DARK << 32).equals(dark.colors().get(p)) && Long.valueOf(THREADS_WHITE << 32).equals(light.colors().get(p))) {
                backgrounds.add(dark.registers().get(p));
                backgroundParameters.add(p);
            }
        }
        requireFeature(!backgrounds.isEmpty(), "Threads' dark color scheme has no #101010 where its light one has white");
        if (builders.values().stream().allMatch(List::isEmpty)) {
            Method constructor = featureSchemeOnlyTheme(clean, theme, builders.keySet(), type, backgroundParameters);
            // This constructor supplies the field-copy proof and must remain unchanged too.
            builders.put(constructor, List.of());
        }
        FeatureFlow flow = new FeatureFlow(initializer);
        for (int register : backgrounds) {
            List<Integer> later = new ArrayList<>(flow.readsAfter(dark.call(), register));
            later.addAll(flow.readsAfter(dark.call(), register + 1));
            requireFeature(later.isEmpty(), holder + " reads v" + register + " again after building its dark scheme, at " + later);
        }
        return new PureBlackSites(builders, initializer, dark.call(), backgrounds);
    }

    /**
     * 451 copies the Bds background into an inherited Instagram palette. Prove the constructor's
     * parameter-to-field mapping, then follow both halves of the copied color through the CFG.
     * This follows each wide half through the verifier's independent control-flow analysis.
     */
    static Method featureSchemeOnlyTheme(Map<String, List<Method>> clean, Method theme, Set<Method> builders,
            String type, List<Integer> backgroundParameters) {
        List<Method> getters = builders.stream().filter(m -> m != theme).toList();
        requireFeature(getters.size() == 1 && holdsNote(getters.get(0), IG_PALETTE_NOTE),
                "Threads' theme no longer loads #101010 or reads its inherited Instagram palette");
        Method constructor = featureTarget(clean, m -> m.getDefiningClass().equals(type) && m.getName().equals("<init>")
                && m.getParameterTypes().size() >= SCHEME_COLORS && m.getParameterTypes().stream().allMatch(p -> p.toString().equals("J")),
                "the Bds color scheme constructor");
        FeatureFlow stored = new FeatureFlow(constructor);
        int self = constructor.getImplementation().getRegisterCount() - 1 - 2 * constructor.getParameterTypes().size();
        Map<String, Integer> fields = new LinkedHashMap<>();
        Set<String> written = new HashSet<>();
        for (int n = 0; n < stored.layout.instructions.size(); n++) {
            Instruction i = stored.layout.instructions.get(n);
            if (i.getOpcode() != Opcode.IPUT_WIDE) continue;
            FieldReference field = (FieldReference) ((ReferenceInstruction) i).getReference();
            TwoRegisterInstruction store = (TwoRegisterInstruction) i;
            if (!field.getDefiningClass().equals(type) || !field.getType().equals("J") || store.getRegisterB() != self) continue;
            requireFeature(written.add(field.toString()), "the Bds constructor writes " + field + " more than once");
            int[] origin = featureWideOrigin(stored, n, store.getRegisterA());
            if (origin != null && origin[0] == -1 && origin[1] > self && (origin[1] - self - 1) % 2 == 0) {
                fields.put(field.toString(), (origin[1] - self - 1) / 2);
            }
        }
        Set<String> backgrounds = new HashSet<>();
        for (int parameter : backgroundParameters) backgrounds.add(featureOne(fields.entrySet().stream()
                .filter(e -> e.getValue() == parameter).map(Map.Entry::getKey).toList(), "the field storing dark background argument " + parameter));
        requireFeature(backgrounds.size() == backgroundParameters.size(), "dark backgrounds share a Bds field");
        FeatureFlow copied = new FeatureFlow(theme);
        Set<String> built = new HashSet<>();
        for (Instruction i : copied.layout.instructions) if (i.getOpcode() == Opcode.NEW_INSTANCE) built.add(reference(i));
        boolean complete = false;
        for (int n = 0; n < copied.layout.instructions.size(); n++) {
            Instruction i = copied.layout.instructions.get(n);
            if (i.getOpcode() != Opcode.INVOKE_DIRECT_RANGE) continue;
            MethodReference call = (MethodReference) ((ReferenceInstruction) i).getReference();
            // 453 hands the colors to a palette constructor that takes an object first, so a color's
            // register is its word offset rather than twice its index.
            if (!call.getName().equals("<init>") || !built.contains(call.getDefiningClass())
                    || call.getParameterTypes().stream().filter(p -> p.toString().equals("J")).count() < SCHEME_COLORS) continue;
            Set<String> forwarded = new HashSet<>();
            for (int p = 0; p < call.getParameterTypes().size(); p++) {
                if (!call.getParameterTypes().get(p).toString().equals("J")) continue;
                int[] origin = featureWideOrigin(copied, n, ((RegisterRangeInstruction) i).getStartRegister() + 1 + featureWord(call, p));
                if (origin == null || origin[0] < 0) continue;
                Instruction load = copied.layout.instructions.get(origin[0]);
                if (load.getOpcode() == Opcode.IGET_WIDE && backgrounds.contains(reference(load))) forwarded.add(reference(load));
            }
            if (forwarded.containsAll(backgrounds)) complete = true;
        }
        requireFeature(complete, "Threads' theme no longer copies every known dark background into the same inherited palette");
        return constructor;
    }

    /** The wide definition on every path, following wide copies and refusing a clobbered half. */
    static int[] featureWideOrigin(FeatureFlow flow, int use, int register) {
        Set<List<Integer>> visited = new HashSet<>();
        while (visited.add(List.of(use, register))) {
            Set<Integer> low = flow.reaching(use, register), high = flow.reaching(use, register + 1);
            if (low.size() != 1 || !low.equals(high)) return null;
            int write = low.iterator().next();
            if (write == -1) return new int[]{-1, register};
            Instruction i = flow.layout.instructions.get(write);
            if (!i.getOpcode().setsWideRegister() || registerA(i) != register) return null;
            if (i.getOpcode() != Opcode.MOVE_WIDE && i.getOpcode() != Opcode.MOVE_WIDE_FROM16 && i.getOpcode() != Opcode.MOVE_WIDE_16) {
                return new int[]{write, register};
            }
            use = write;
            register = ((TwoRegisterInstruction) i).getRegisterB();
        }
        return null;
    }

    /** Every place [m] loads #101010 as a wide literal. */
    static List<Integer> featureDarkLoads(Method m) {
        List<Instruction> body = instructions(m);
        List<Integer> loads = new ArrayList<>();
        for (int k = 0; k < body.size(); k++) {
            Opcode opcode = body.get(k).getOpcode();
            if ((opcode == Opcode.CONST_WIDE || opcode == Opcode.CONST_WIDE_32 || opcode == Opcode.CONST_WIDE_16 || opcode == Opcode.CONST_WIDE_HIGH16)
                    && ((WideLiteralInstruction) body.get(k)).getWideLiteral() == THREADS_DARK) loads.add(k);
        }
        return loads;
    }

    /**
     * Each construction of a [type] in straight-line [body], with the colors it passes as far as
     * literals, shifts and copies tell them, as Pure black dark mode's patch reads them. A color the
     * code computes some other way is null.
     */
    static List<SchemeBuild> featureSchemeBuilds(List<Instruction> body, String type) {
        Map<Integer, Long> wide = new HashMap<>();
        Map<Integer, Integer> narrow = new HashMap<>();
        List<SchemeBuild> builds = new ArrayList<>();
        for (int k = 0; k < body.size(); k++) {
            Instruction i = body.get(k);
            switch (i.getOpcode()) {
                case CONST_WIDE: case CONST_WIDE_32: case CONST_WIDE_16: case CONST_WIDE_HIGH16:
                    featureClobber(wide, narrow, registerA(i), true);
                    wide.put(registerA(i), ((WideLiteralInstruction) i).getWideLiteral());
                    break;
                case CONST_4: case CONST_16: case CONST: case CONST_HIGH16:
                    featureClobber(wide, narrow, registerA(i), false);
                    narrow.put(registerA(i), (int) ((WideLiteralInstruction) i).getWideLiteral());
                    break;
                case MOVE_WIDE: case MOVE_WIDE_FROM16: case MOVE_WIDE_16: {
                    Long value = wide.get(((TwoRegisterInstruction) i).getRegisterB());
                    featureClobber(wide, narrow, registerA(i), true);
                    if (value != null) wide.put(registerA(i), value);
                    break;
                }
                case SHL_LONG: case SHL_LONG_2ADDR: {
                    boolean three = i instanceof ThreeRegisterInstruction;
                    int target = registerA(i), source = three ? ((ThreeRegisterInstruction) i).getRegisterB() : target;
                    int amount = three ? ((ThreeRegisterInstruction) i).getRegisterC() : ((TwoRegisterInstruction) i).getRegisterB();
                    Long value = wide.get(source);
                    Integer shift = narrow.get(amount);
                    featureClobber(wide, narrow, target, true);
                    if (value != null && shift != null) wide.put(target, value << (shift & 63));
                    break;
                }
                case INVOKE_DIRECT_RANGE: {
                    MethodReference m = (MethodReference) ((ReferenceInstruction) i).getReference();
                    if (!m.getDefiningClass().equals(type) || !m.getName().equals("<init>")) break;
                    int start = ((RegisterRangeInstruction) i).getStartRegister();
                    List<Long> colors = new ArrayList<>();
                    List<Integer> registers = new ArrayList<>();
                    for (int p = 0; p < m.getParameterTypes().size(); p++) {
                        registers.add(start + 1 + 2 * p);
                        colors.add(wide.get(start + 1 + 2 * p));
                    }
                    String field = "";
                    for (int n = k + 1; n < body.size(); n++) if (body.get(n).getOpcode() == Opcode.SPUT_OBJECT && registerA(body.get(n)) == start) {
                        field = ((FieldReference) ((ReferenceInstruction) body.get(n)).getReference()).getName();
                        break;
                    }
                    builds.add(new SchemeBuild(k, field, colors, registers));
                    break;
                }
                default:
                    if (i.getOpcode().setsRegister()) featureClobber(wide, narrow, registerA(i), i.getOpcode().setsWideRegister());
            }
        }
        return builds;
    }

    /** Forget what [register], and the one above when [pair], held, and any wide value that covered either. */
    static void featureClobber(Map<Integer, Long> wide, Map<Integer, Integer> narrow, int register, boolean pair) {
        for (int r = register; r <= (pair ? register + 1 : register); r++) {
            narrow.remove(r);
            wide.remove(r);
            wide.remove(r - 1);
        }
    }
}
