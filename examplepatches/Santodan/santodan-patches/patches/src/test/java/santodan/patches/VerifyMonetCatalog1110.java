package santodan.patches;

import app.morphe.patcher.util.proxy.mutableTypes.*;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.builder.instruction.*;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.value.BooleanEncodedValue;
import com.android.tools.smali.dexlib2.immutable.ImmutableDexFile;
import com.android.tools.smali.dexlib2.writer.pool.DexPool;
import java.nio.file.*;
import java.util.*;

public final class VerifyMonetCatalog1110 {
    static void require(boolean ok, String message) { if (!ok) throw new AssertionError(message); }
    static String ref(Instruction i) { return NuvioPlaybackButtonsPatch.reference(i); }
    static void call(List<Instruction> code, int index, String name, int... registers) {
        var i = code.get(index);
        require(i.getOpcode() == Opcode.INVOKE_STATIC && ref(i).startsWith(MonetCatalogChannels1110.EXTENSION + "->" + name + "("), "Wrong callback " + name);
        List<Integer> expected = new ArrayList<>(); for (int r : registers) expected.add(r);
        require(MonetHookTypes.arguments(i).equals(expected), "Wrong registers for " + name);
    }
    static void result(List<Instruction> code, int index, int register) {
        require(code.get(index).getOpcode() == Opcode.MOVE_RESULT_OBJECT && ((OneRegisterInstruction) code.get(index)).getRegisterA() == register, "Wrong result register at " + index);
    }
    /** Check every hook, then undo it and require the exact native method back. */
    static void mutation(Method original, Method patched) {
        var before = MonetPremiumPatch.instructions(original); var after = MonetPremiumPatch.instructions(patched);
        require(original.getAccessFlags() == patched.getAccessFlags()
            && original.getImplementation().getRegisterCount() == patched.getImplementation().getRegisterCount(), "Native flags/registers changed");
        var restored = new MutableMethod(patched); var code = restored.getImplementation();
        var source = new MutableMethod(original).getImplementation().getInstructions();
        String s = original.toString(); int added = 0;
        if (s.equals(MonetCatalogChannels1110.STATE)) {
            added = 2;
            call(after, 910, "selection", 6); call(after, 915, "allowed", 14, 0);
            call(after, 1056, "rowItems1110", 3, 0); result(after, 1057, 3);
            var move = (TwoRegisterInstruction) after.get(1068);
            require(after.get(1068).getOpcode() == Opcode.MOVE_OBJECT_FROM16 && move.getRegisterA() == 12 && move.getRegisterB() == 12, "Item object lost");
            call(after, 1069, "matches", 12, 0); call(after, 1072, "matches110", 12, 0, 2); call(after, 1083, "hidden1110", 0, 13, 6);
            call(after, 1729, "sources", 2, 14, 9, 10); call(after, 1740, "sources", 0, 14, 1, 10);
            require(ref(before.get(910)).equals(MonetCatalogChannels1110.OWNER) && ref(before.get(915)).endsWith("->containsKey(Ljava/lang/Object;)Z")
                && ref(before.get(1066)).equals("La/r31;->b:Ljava/lang/String;") && ref(before.get(1070)).equals(MonetCatalogChannels1110.NATIVE_FILTER)
                && ref(before.get(1081)).equals(MonetCatalogChannels1110.UNION) && ref(before.get(1727)).equals(MonetCatalogChannels1110.SOURCES)
                && ref(before.get(1738)).equals(MonetCatalogChannels1110.SOURCES), "Native state calls moved");
            for (int at : new int[]{1738, 1727, 1081, 1070, 1067, 1066}) code.replaceInstruction(at + 2, source.get(at));
            code.removeInstruction(1057); code.removeInstruction(1056);
            code.replaceInstruction(915, source.get(915)); code.replaceInstruction(910, source.get(910));
        } else if (s.equals(MonetCatalogChannels1110.MODEL)) {
            added = 3;
            call(after, 398, "wrap", 8); result(after, 399, 8);
            require(after.get(400).getOpcode() == Opcode.CHECK_CAST && ref(after.get(400)).equals("La/xy1;")
                && after.get(401).getOpcode() == Opcode.APUT_OBJECT && ((OneRegisterInstruction) after.get(401)).getRegisterA() == 8, "Wrong flow store");
            // v8 may be replaced only because native code redefines it before any further read.
            require(before.get(403).getOpcode() == Opcode.CONST_16 && ((OneRegisterInstruction) before.get(403)).getRegisterA() == 8, "Flow register is live");
            for (int n = 0; n < 3; n++) code.removeInstruction(398);
        } else if (s.equals(MonetCatalogChannels1110.FILTER)) {
            call(after, 67, "disabled", 13, 9); code.replaceInstruction(67, source.get(67));
        } else if (s.equals(MonetCatalogChannels1110.OWNER)) {
            added = 2;
            call(after, 11, "owner", 2); result(after, 12, 2);
            require(after.get(13).getOpcode() == Opcode.RETURN_OBJECT, "Owner result not returned");
            code.removeInstruction(12); code.removeInstruction(11);
        } else if (s.equals(MonetCatalogChannels1110.HEADER)) {
            added = 2;
            call(after, 224, "contentLabel", 13, 4); result(after, 225, 13);
            require(ref(before.get(220)).equals("La/eu4;->C3(La/a61;)I"), "Default label site moved");
            code.removeInstruction(225); code.removeInstruction(224);
        } else if (s.equals(MonetCatalogChannels1110.PICKER)) {
            added = 1;
            var capture = (RegisterRangeInstruction) after.get(421); var picker = (RegisterRangeInstruction) after.get(422);
            require(ref(after.get(421)).contains("->preparePicker(") && capture.getStartRegister() == 26 && capture.getRegisterCount() == 1
                && ref(after.get(422)).contains("->contentPicker1110(") && picker.getStartRegister() == 0 && picker.getRegisterCount() == 16, "Picker hooks/ranges changed");
            require(ref(before.get(421)).equals(MonetCatalogChannels1110.GENERIC), "Native generic picker call changed");
            code.removeInstruction(421); code.replaceInstruction(421, source.get(421));
        } else {
            added = 1;
            boolean reader = s.equals(MonetCatalogChannels1110.READER), programs = s.equals(MonetCatalogChannels1110.PROGRAMS);
            var range = (RegisterRangeInstruction) after.get(0);
            int words = reader ? 4 : 1;
            require(range.getRegisterCount() == words && range.getStartRegister() == original.getImplementation().getRegisterCount() - words, "Wrong entry parameters");
            String name = reader ? "reader" : programs ? "programs" : s.equals(MonetCatalogChannels1110.RESUME) ? "resume" : "pause";
            require(ref(after.get(0)).startsWith((reader || programs ? MonetCatalogChannels1110.EXTENSION : MonetCatalogChannels1110.REFRESH) + "->" + name + "("), "Wrong entry hook");
            code.removeInstruction(0);
        }
        require(after.size() == before.size() + added, "Instruction count changed: " + s);
        require(MonetCatalogChannels1110.fingerprint(restored).equals(MonetCatalogChannels1110.fingerprint(original)), "Unrelated native instructions/branches changed: " + s);
        // Only the reader has exception ranges among entry-hooked methods; its hook must stay outside them.
        if (s.equals(MonetCatalogChannels1110.READER) || s.equals(MonetCatalogChannels1110.PROGRAMS)) {
            int address = 0;
            for (var i : before) {
                require(VerifyMonetCatalog112.handlers(original, address, 0).equals(VerifyMonetCatalog112.handlers(patched, address + 3, 3)), "Exception coverage changed");
                address += i.getCodeUnits();
            }
        }
    }
    static void reject(List<? extends ClassDef> classes) {
        try { MonetCatalogChannels1110.validate(classes); } catch (IllegalStateException expected) { return; }
        throw new AssertionError("Invalid catalog layout accepted");
    }
    static void apply(List<ClassDef> classes, boolean cards) {
        Map<String,Method> contracts = cards ? MonetDisplayedCards1110.validate(classes) : MonetCatalogChannels1110.validate(classes);
        for (String s : cards ? MonetDisplayedCards1110.TARGETS : MonetCatalogChannels1110.TARGETS) {
            String type = contracts.get(s).getDefiningClass();
            int at = 0; while (!classes.get(at).getType().equals(type)) at++;
            if (!(classes.get(at) instanceof MutableClass)) classes.set(at, new MutableClass(classes.get(at)));
            var method = ((MutableClass) classes.get(at)).getMethods().stream().filter(m -> m.toString().equals(s)).findFirst().orElseThrow();
            if (cards) MonetDisplayedCards1110.apply(method); else MonetCatalogChannels1110.apply(method);
            try {
                if (cards) MonetDisplayedCards1110.apply(method); else MonetCatalogChannels1110.apply(method);
            } catch (IllegalStateException expected) { continue; }
            throw new AssertionError("Already patched method accepted: " + s);
        }
    }
    /** Also used for the actual rebuilt APK. */
    public static void audit(List<ClassDef> original, List<ClassDef> patched, boolean cards) {
        var contracts = MonetCatalogChannels1110.validate(original);
        Map<String,ClassDef> byType = new HashMap<>(); original.forEach(c -> byType.put(c.getType(), c));
        Set<String> seen = new HashSet<>(), callbacks = new HashSet<>(), calls = new HashSet<>();
        int hooks = 0, cardHooks = 0, extensions = 0; Map<String,Boolean> layout = new HashMap<>();
        for (ClassDef c : patched) {
            require(seen.add(c.getType()), "Duplicate class " + c.getType());
            var old = byType.get(c.getType());
            if (old == null) {
                require(c.getType().startsWith("Lsoftware/santodan/extension/monetchannels/")
                    || cards && c.getType().startsWith("Lsoftware/santodan/extension/monetcards/"), "Unexpected class " + c.getType());
                extensions++;
                if (c.getType().equals(MonetCatalogChannels1110.LAYOUT)) for (Field f : c.getFields())
                    if (f.getType().equals("Z")) layout.put(f.getName(), f.getInitialValue() != null && ((BooleanEncodedValue) f.getInitialValue()).getValue());
                for (Method m : c.getMethods()) if ((m.getAccessFlags() & 9) == 9) callbacks.add(m.toString());
                continue;
            }
            Map<String,Method> methods = new HashMap<>(); old.getMethods().forEach(m -> methods.put(m.toString(), m));
            int count = 0;
            for (Method m : c.getMethods()) {
                count++; var before = methods.get(m.toString()); require(before != null, "New native method");
                boolean catalog = MonetCatalogChannels1110.TARGETS.contains(m.toString()), card = cards && MonetDisplayedCards1110.TARGETS.contains(m.toString());
                require(!(catalog && card), "Patches share a target");
                if (catalog) { mutation(contracts.get(m.toString()), m); hooks++; }
                else if (card) { VerifyMonetDisplayedCards1110.mutation(before, m); cardHooks++; }
                else if (before.getImplementation() != null)
                    require(MonetCatalogChannels1110.fingerprint(before).equals(MonetCatalogChannels1110.fingerprint(m)), "Unrelated method changed: " + m);
                if (catalog || card) {
                    MonetHookTypes.check(m, patched, "Lsoftware/santodan/extension/");
                    for (Instruction i : MonetPremiumPatch.instructions(m)) if (ref(i).startsWith("Lsoftware/santodan/extension/")) calls.add(ref(i));
                }
            }
            require(count == methods.size(), "Native method lost");
        }
        require(layout.equals(Map.of("modern", true, "v111", false, "v112", false, "v1110", true)), "Wrong layout binding " + layout);
        require(seen.containsAll(byType.keySet()) && hooks == 10 && cardHooks == (cards ? 4 : 0) && extensions > 0, "Incomplete native hooks/classes");
        require(callbacks.containsAll(calls), "Missing runtime callback signature");
        System.out.println("PASS: 1.1.10 ten catalog hooks; cards=" + cards + "; " + byType.size() + " native classes; " + extensions
            + " extension classes; complete callbacks; no duplicate/lost classes or unrelated method changes");
    }
    public static void main(String[] args) throws Exception {
        var original = VerifyMonet.read(args[0]); var contracts = MonetCatalogChannels1110.validate(original);
        var missing = new ArrayList<>(original); missing.removeIf(c -> c.getType().equals("La/fi7;")); reject(missing);
        var duplicate = new ArrayList<>(original); duplicate.add(original.get(0)); reject(duplicate);
        var invalid = new ArrayList<ClassDef>(original);
        var readerClass = original.stream().filter(c -> c.getType().equals("La/fi7;")).findFirst().orElseThrow();
        var altered = new MutableClass(readerClass);
        altered.getMethods().stream().filter(m -> m.toString().equals(MonetCatalogChannels1110.READER)).findFirst().orElseThrow()
            .getImplementation().addInstruction(0, new BuilderInstruction10x(Opcode.NOP));
        invalid.set(original.indexOf(readerClass), altered); reject(invalid);

        var standalone = new ArrayList<ClassDef>(original); apply(standalone, false); reject(standalone);
        List<ClassDef> changed = new ArrayList<>(); for (ClassDef c : standalone) if (c instanceof MutableClass) changed.add(c);
        Path output = Path.of(args[1]); Files.createDirectories(output.getParent());
        DexPool.writeTo(output.toString(), new ImmutableDexFile(com.android.tools.smali.dexlib2.Opcodes.getDefault(), changed));
        int hooks = 0;
        try (var in = new java.io.BufferedInputStream(Files.newInputStream(output))) {
            for (ClassDef c : DexBackedDexFile.fromInputStream(null, in).getClasses()) for (Method m : c.getMethods())
                if (MonetCatalogChannels1110.TARGETS.contains(m.toString())) {
                    mutation(contracts.get(m.toString()), m); MonetHookTypes.check(m, original, "Lsoftware/santodan/extension/"); hooks++;
                }
        }
        require(hooks == 10, "Serialized hooks missing");
        require(Collections.disjoint(MonetCatalogChannels1110.TARGETS, MonetDisplayedCards1110.TARGETS), "Patches share a target");
        for (boolean cardsFirst : new boolean[]{false, true}) {
            var combined = new ArrayList<ClassDef>(original); apply(combined, cardsFirst); apply(combined, !cardsFirst);
        }
        System.out.println("PASS: 1.1.10 catalog native contracts; missing/duplicate/changed/already-patched rejection; registers/branches/exception coverage; DEX write/reload; card patch in both application orders");
    }
}
