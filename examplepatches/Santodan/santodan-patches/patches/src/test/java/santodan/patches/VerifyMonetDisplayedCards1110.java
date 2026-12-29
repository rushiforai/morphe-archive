package santodan.patches;

import app.morphe.patcher.util.proxy.mutableTypes.*;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.immutable.ImmutableDexFile;
import com.android.tools.smali.dexlib2.writer.pool.DexPool;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import java.nio.file.*;
import java.util.*;
import software.santodan.extension.monetcards.CardLimit;

public final class VerifyMonetDisplayedCards1110 {
    static void require(boolean value, String message) { if (!value) throw new AssertionError(message); }
    static String ref(Instruction i) { return NuvioPlaybackButtonsPatch.reference(i); }
    static void reject(List<? extends ClassDef> classes) {
        try { MonetDisplayedCards1110.validate(classes); } catch (IllegalStateException expected) { return; }
        throw new AssertionError("Invalid 1.1.10 layout accepted");
    }
    static void operands(Instruction i, int... registers) {
        var call = (FiveRegisterInstruction) i;
        require(call.getRegisterCount() == registers.length && call.getRegisterC() == registers[0]
            && (registers.length == 1 || call.getRegisterD() == registers[1]), "Wrong hook operands");
    }
    /** Check the hook, then undo it and require the exact native method back. */
    static void mutation(Method original, Method patched) {
        require(original.getAccessFlags() == patched.getAccessFlags(), "Flags changed");
        require(original.getImplementation().getRegisterCount() == patched.getImplementation().getRegisterCount(), "Registers changed");
        var before = MonetPremiumPatch.instructions(original); var after = MonetPremiumPatch.instructions(patched);
        var restored = new MutableMethod(patched); var code = restored.getImplementation();
        var source = new MutableMethod(original).getImplementation().getInstructions();
        String s = original.toString(), model = MonetDisplayedCards1110.MODEL;
        if (s.equals(MonetDisplayedCards1110.CLAMP)) {
            require(after.size() == before.size() && ref(after.get(2)).equals("Ljava/lang/Math;->max(II)I"), "Cap not removed");
            operands(after.get(2), 2, 0);
            for (int value : new int[]{Integer.MIN_VALUE,0,3,4,20,30,372,Integer.MAX_VALUE})
                require(VerifyMonetDisplayedCards.evaluate(patched,value) == Math.max(4,value), "Clamp truncation/overflow");
            code.replaceInstruction(2, source.get(2));
        } else if (s.equals(MonetDisplayedCards1110.SCHEMA)) {
            require(after.size() == before.size()+2 && ref(after.get(0)).equals(model+"->schemaMaximum(Ljava/lang/String;I)I"), "Missing schema adapter");
            operands(after.get(0), 7, 11);
            require(((OneRegisterInstruction)after.get(1)).getRegisterA() == 11, "Schema maximum not written back");
            code.removeInstruction(0); code.removeInstruction(0);
        } else if (s.equals(MonetDisplayedCards1110.OPTIONS)) {
            int list = MonetDisplayedCards1110.LIST, scratch = MonetDisplayedCards1110.SCRATCH;
            require(after.size() == before.size()+1 && ref(after.get(list+1)).equals(model+"->options(Ljava/lang/Iterable;I)Ljava/util/List;"), "Missing options adapter");
            var move = (TwoRegisterInstruction) after.get(list);
            require(move.getRegisterA() == scratch && move.getRegisterB() == MonetDisplayedCards1110.COUNT, "Wrong count operand");
            operands(after.get(list+1), 1, scratch);
            // The scratch is redefined by native code before any read, without a branch in between.
            require(after.get(list+4).getOpcode() == Opcode.MOVE_RESULT_OBJECT && after.get(list+5).getOpcode() == Opcode.NEW_INSTANCE
                && ((OneRegisterInstruction)after.get(list+5)).getRegisterA() == scratch, "Scratch register is live");
            code.removeInstruction(list); code.replaceInstruction(list, source.get(list));
        } else {
            int call = MonetDisplayedCards1110.LABEL_CALL;
            require(after.size() == before.size() && ref(after.get(call)).equals(model+"->summary(I)Ljava/lang/String;"), "Missing option label");
            operands(after.get(call), 10);
            code.replaceInstruction(call, source.get(call));
        }
        require(MonetDisplayedCards1110.fingerprint(restored).equals(MonetDisplayedCards1110.fingerprint(original)), "Unrelated native instructions changed");
    }
    /** The options lambda is created with k = 0 and that key must reach the hooked label branch. */
    static void labelBranch(Map<String,Method> contracts) {
        var options = MonetPremiumPatch.instructions(contracts.get(MonetDisplayedCards1110.OPTIONS));
        require(ref(options.get(420)).equals("La/ln2;-><init>(I)V") && ((NarrowLiteralInstruction)options.get(419)).getNarrowLiteral() == 0, "Option label key changed");
        var ins = MonetPremiumPatch.instructions(contracts.get(MonetDisplayedCards1110.LABEL));
        int address = 0, base = -1, target = -1; Map<Integer,Integer> index = new HashMap<>(); int payload = -1;
        for (int n = 0; n < ins.size(); n++) {
            index.put(address, n);
            if (ins.get(n).getOpcode() == Opcode.PACKED_SWITCH) { require(base < 0, "Second switch"); base = address; payload = address + ((OffsetInstruction)ins.get(n)).getCodeOffset(); }
            address += ins.get(n).getCodeUnits();
        }
        for (var e : ((SwitchPayload)ins.get(index.get(payload))).getSwitchElements()) if (e.getKey() == 0) target = index.get(base + e.getOffset());
        require(target == 540, "Label branch moved");
        for (int n = target; n < MonetDisplayedCards1110.LABEL_CALL; n++) require(!(ins.get(n) instanceof OffsetInstruction), "Branch inside label");
    }
    static void model() {
        List<Integer> nativeOptions = new ArrayList<>(); for (int n = 4; n <= 20; n++) nativeOptions.add(n);
        for (int current : new int[]{4, 12, 20, 21, 30, 37, 372, 5000, CardLimit.MAX}) {
            var list = CardLimit.options(nativeOptions, current);
            require(list.subList(0,17).equals(nativeOptions) && list.contains(current) && list.get(list.size()-1) == CardLimit.MAX, "Options lost a value");
            for (int n = 1; n < list.size(); n++) require(list.get(n-1) < list.get(n), "Options unordered or repeated");
            require(list.equals(CardLimit.options(nativeOptions, current)) && list.hashCode() == CardLimit.options(nativeOptions, current).hashCode(), "Options not stable");
        }
        require(CardLimit.summary(CardLimit.MAX).equals("Max") && CardLimit.summary(37).equals("37"), "Wrong label");
        for (String key : List.of("continue_watching_card_limit", "recommendations_card_limit", "live_channel_card_limit"))
            require(CardLimit.schemaMaximum(key, 20) == CardLimit.MAX, "Schema still limited");
        require(CardLimit.schemaMaximum("other", 20) == 20, "Unrelated setting changed");
    }
    /** Also used for the actual rebuilt APK. */
    public static void audit(List<ClassDef> original, List<ClassDef> patched) {
        var contracts = MonetDisplayedCards1110.validate(original);
        Map<String,ClassDef> byType = new HashMap<>(); original.forEach(c->byType.put(c.getType(),c));
        Set<String> seen = new HashSet<>(), callbacks = new HashSet<>(), calls = new HashSet<>();
        int hooks = 0, additions = 0;
        for (ClassDef c : patched) {
            require(seen.add(c.getType()), "Duplicate class " + c.getType());
            var old = byType.get(c.getType());
            if (old == null) {
                require(c.getType().startsWith("Lsoftware/santodan/extension/monetcards/"), "Unexpected extension " + c.getType());
                additions++;
                for (Method m : c.getMethods()) if ((m.getAccessFlags() & 9) == 9) callbacks.add(m.toString());
                continue;
            }
            Map<String,Method> methods = new HashMap<>(); old.getMethods().forEach(m->methods.put(m.toString(),m));
            int count = 0;
            for (Method m : c.getMethods()) {
                count++; var before = methods.get(m.toString()); require(before != null, "Unexpected native method");
                if (MonetDisplayedCards1110.TARGETS.contains(m.toString())) {
                    mutation(contracts.get(m.toString()),m); MonetHookTypes.check(m, patched, "Lsoftware/santodan/extension/"); hooks++;
                    for (Instruction i : MonetPremiumPatch.instructions(m)) if (ref(i).startsWith(MonetDisplayedCards1110.MODEL+"->")) calls.add(ref(i));
                } else if (before.getImplementation() != null) require(MonetDisplayedCards1110.fingerprint(before).equals(MonetDisplayedCards1110.fingerprint(m)), "Unrelated method changed " + m);
            }
            require(count == methods.size(), "Native methods lost");
        }
        require(hooks == 4 && additions == 9 && seen.containsAll(byType.keySet()), "Missing hooks/classes: " + hooks + "/" + additions);
        require(calls.size() == 3 && callbacks.containsAll(calls), "Missing or non-public/static runtime callback signature");
        System.out.println("PASS: 1.1.10 four native card hooks; " + byType.size() + " original classes; " + additions + " extension classes; unrelated methods preserved");
    }
    public static void main(String[] args) throws Exception {
        model();
        var classes = VerifyMonet.read(args[0]); var contracts = MonetDisplayedCards1110.validate(classes);
        labelBranch(contracts);
        // The visible-cards label must still have a single user, or another picker would keep the 20 cap.
        Set<String> users = new TreeSet<>();
        for (ClassDef c : classes) for (Method m : c.getMethods()) for (Instruction i : MonetPremiumPatch.instructions(m))
            if (i instanceof WideLiteralInstruction && ((WideLiteralInstruction)i).getWideLiteral() == 0x7f110378) users.add(m.toString());
        require(users.equals(Set.of(MonetDisplayedCards1110.OPTIONS)), "Visible-cards controls changed: " + users);
        var missing = new ArrayList<>(classes); missing.removeIf(c->c.getType().equals("La/p13;")); reject(missing);
        var duplicate = new ArrayList<>(classes); duplicate.add(classes.get(0)); reject(duplicate);
        List<MutableClass> changed = new ArrayList<>();
        for (ClassDef c : classes) {
            if (MonetDisplayedCards1110.TARGETS.stream().noneMatch(s->s.startsWith(c.getType()+"->"))) continue;
            var copy = new MutableClass(c);
            for (var m : copy.getMethods()) if (MonetDisplayedCards1110.TARGETS.contains(m.toString())) {
                MonetDisplayedCards1110.apply(m); mutation(contracts.get(m.toString()),m);
                try { MonetDisplayedCards1110.apply(m); } catch (IllegalStateException expected) { continue; }
                throw new AssertionError("Already patched accepted");
            }
            changed.add(copy);
        }
        for (MutableClass one : changed) {
            var modified = new ArrayList<ClassDef>(classes); modified.removeIf(c->c.getType().equals(one.getType())); modified.add(one); reject(modified);
        }
        Path output = Path.of(args[1]); Files.createDirectories(output.getParent());
        DexPool.writeTo(output.toString(),new ImmutableDexFile(com.android.tools.smali.dexlib2.Opcodes.getDefault(),changed));
        int hooks = 0;
        try (var in = new java.io.BufferedInputStream(Files.newInputStream(output))) {
            for (ClassDef c : DexBackedDexFile.fromInputStream(null,in).getClasses()) for (Method m : c.getMethods())
                if (MonetDisplayedCards1110.TARGETS.contains(m.toString())) { mutation(contracts.get(m.toString()),m); MonetHookTypes.check(m, classes, "Lsoftware/santodan/extension/"); hooks++; }
        }
        require(hooks == 4, "Serialized hooks missing");
        System.out.println("PASS: 1.1.10 exact native contracts; option list/labels; missing/duplicate/already-patched rejection; complete native restoration; DEX write/reload");
    }
}