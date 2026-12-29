package santodan.patches;

import app.morphe.patcher.util.proxy.mutableTypes.*;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.builder.instruction.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.value.BooleanEncodedValue;
import com.android.tools.smali.dexlib2.immutable.reference.*;
import java.util.*;

/**
 * Reviewed native channel/filter/picker contracts for Monet 1.1.10 only. No target is shared with
 * {@link MonetDisplayedCards1110}, but that patch reviews FILTER, which this one changes.
 */
final class MonetCatalogChannels1110 {
    static final String EXTENSION = MonetCatalogChannelsPatch.EXTENSION;
    static final String REFRESH = "Lsoftware/santodan/extension/monetchannels/CatalogRefresh;";
    static final String LAYOUT = MonetCatalogChannels112.LAYOUT;
    static final String READER = "La/fi7;->m(Landroid/content/Context;Landroid/net/Uri;ILjava/lang/Long;)La/ja7;";
    static final String PROGRAMS = "La/fi7;->e(Ljava/util/List;)Ljava/util/List;";
    static final String STATE = "La/ym0;->n(Ljava/util/List;Ljava/util/Map;Ljava/util/List;Ljava/util/List;Ljava/util/List;Ljava/util/List;Ljava/util/List;ZZLa/ht3;ZLa/eu;Ljava/util/Locale;La/ec3;Ljava/util/Map;Ljava/util/Map;La/sx9;La/fa;Ljava/util/Set;)La/bv4;";
    static final String FILTER = "La/ym0;->L(Ljava/util/List;Ljava/util/Set;Ljava/util/Set;Ljava/util/Set;Ljava/util/LinkedHashMap;Ljava/util/List;IZZ)La/zr5;";
    static final String SOURCES = "La/ym0;->s(Ljava/util/List;Ljava/util/LinkedHashMap;Ljava/util/Set;Ljava/util/Locale;)Ljava/util/List;";
    static final String RESUME = MonetCatalogChannelsPatch.RESUME, PAUSE = MonetCatalogChannelsPatch.PAUSE;
    static final String OWNER = "La/b61;->e()Ljava/lang/String;";
    static final String HEADER = "La/wn2;->h(La/mm2;La/b61;Ljava/util/List;La/r92;I)V";
    static final String MODEL = "La/zz4;-><init>(Landroid/content/Context;La/ly;La/k04;La/sx;La/kv0;La/kf8;La/gja;La/te0;La/c3a;La/km;La/c7a;La/qj3;)V";
    static final String PICKER = "La/eu4;->P(Ljava/lang/String;La/b61;La/kr3;La/c82;La/r92;I)V";
    static final String GENERIC = "La/eu4;->t1(Ljava/lang/String;Ljava/util/List;Ljava/lang/Object;La/t82;ZLa/t82;La/e82;Ljava/util/Set;Ljava/util/Set;La/e82;La/e82;La/c82;La/r92;III)V";
    static final String NATIVE_FILTER = "La/cw8;->D(La/r31;Ljava/lang/String;La/go5;)Z";
    static final String CONVERTER = "La/fi7;->n(La/zh7;La/l03;Ljava/util/List;JLjava/util/Map;)La/r31;";
    static final String UNION = "La/pe8;->k0(Ljava/util/Set;Ljava/lang/Iterable;)Ljava/util/LinkedHashSet;";
    static final List<String> TARGETS = List.of(READER, PROGRAMS, STATE, FILTER, MODEL, RESUME, PAUSE, OWNER, HEADER, PICKER);
    /** Entry hooks: first register of the method's own parameters. */
    static final Map<String,Integer> ENTRY = Map.of(READER, 38, PROGRAMS, 8, RESUME, 15, PAUSE, 5);

    static final class Contract {
        final int flags; final String fingerprint;
        Contract(int flags, String fingerprint) { this.flags = flags; this.fingerprint = fingerprint; }
    }
    static final Map<String,Contract> CONTRACTS = Map.ofEntries(
        entry(READER, 25, "d153da8727ff57e151c58ed9df63f85e26757416802811ef8feb7273ec60a17a"),
        entry(PROGRAMS, 25, "892ceec075c402c45173dfe5aa7fd34d984f8c264f55432eb3245ddbd2d5a89f"),
        entry(STATE, 25, "1a1d320aaad1c536c2101a996e7d0a735b29d4efc9e47664248c26dd01487e75"),
        entry(FILTER, 25, "b5282118d00e74bf5fc6447358891e369ec7c58f52e1e549d0f240d9f304331d"),
        entry(SOURCES, 25, "ad7b50e92f661955c1d2a1ae7a4e8925ed455f3da02669e8de81dce0fe9f66ec"),
        entry(RESUME, 17, "e66692f64cf783742c61658a00c61f95e5df3146c8d768261fd831527940590d"),
        entry(PAUSE, 17, "22a51d0f6cf6ecf8768998d94ca9fdfc9105c3ee44f8a7a5ca573b8fa0762c91"),
        entry(OWNER, 17, "39a1e9cb426efc0c7493fbdfbc0b013baf70423d07069d2e99346bb7b63a533a"),
        entry(HEADER, 25, "2ef8753917fab660bf55bb8eb7a38b842f154a9ad3bbb59496aa425248e19f96"),
        entry(MODEL, 65537, "dd72ac1041e956081a9da898b44f7d1caf2c7d7469c18981f47f64153621697d"),
        entry(PICKER, 25, "e8a241301daf898dcaa2aeff9d6010862e3fe470f42e89b669e1cd5a2f6dcc35"),
        entry(GENERIC, 25, "f6ae535f8b5a2d690573304a14169fc4959ac7ca9b1ef60ed118c5ee32024d9b"),
        entry(NATIVE_FILTER, 25, "422e4c2f28f6618be8d8bcb66ed66cfad70b9b00400608f4b46eaa3148005be0"),
        entry(CONVERTER, 25, "81f40f0045566c5ac3529927b1ade1bc8b61551cf0958809b2014e9da9041c17"),
        entry(UNION, 9, "a6127cc14149778aad301f2c1f918cda5edc33f3ef7a1e4cf9fcf157ea83e575"),
        entry("La/es5;->A(Ljava/lang/Object;)La/k39;", 25, "ef32efca25e4fae10f403d6b3af0b2dd3a2939ea3dfef7a0d0f4014b6b49f2e1"),
        entry("La/g40;->y(La/xy1;La/xy1;La/xy1;La/u82;)La/pe;", 25, "86e828176d0dd48e9efd601b704066681bc8746d489f70fa7c97f593045b4e94"),
        entry("La/k39;->j(Ljava/lang/Object;)V", 17, "356c3dc96f41e6bf29b628e9655d81b2e761b87a86c43328a2e4fe13b9a7e1cc"),
        entry("La/l03;-><init>(Landroid/content/Context;)V", 65537, "b9bb241787acd2c2399c04b2147cbd2f9fe734367c21adeff5b8a3b17b70593a"),
        entry("La/g06;-><init>(ILjava/lang/String;Ljava/lang/String;Z)V", 65537, "0a9f1726ba83a9c9017aa9780cd815b9aafeaaa6aead123b6dc41f27de882b39"),
        entry("La/xr5;-><init>(La/a61;)V", 65537, "bcbccdcf6b029fe4e914d053b4781fc9e112a3806b6bcec7a12b9401114d44b1"),
        entry("La/c34;->a(Ljava/lang/Object;)Ljava/lang/Object;", 17, "14eda5cb0a901a2e94bcf9c709e8ecedfe2d06b049818f3670f45afd035c7b01"),
        entry("La/kr3;->toString()Ljava/lang/String;", 17, "2bb89c55c7761dc9af7d6f7f5f7eb4372b2db6fb91f84d54d7ffcf6e7b2e373f"),
        entry("La/r31;->a(Z)Ljava/lang/String;", 17, "6de891b3ee0c9642b77b883753732898f0b0ec8e53b1ee8a4f61ef4974cf25f6"));

    private MonetCatalogChannels1110() {}
    private static Map.Entry<String,Contract> entry(String method, int flags, String fingerprint) {
        return Map.entry(method, new Contract(flags, fingerprint));
    }
    static IllegalStateException unsupported(String message) {
        return new IllegalStateException("Unsupported Monet 1.1.10 catalog bytecode: " + message);
    }
    static String fingerprint(Method method) { return NuvioPlaybackButtonsPatch.fingerprint(new MutableMethod(method)); }

    /** For the cards patch: undo exactly our own FILTER call, so either application order works. */
    static MutableMethod withoutFilter(Method method) {
        var copy = new MutableMethod(method);
        if (!method.toString().equals(FILTER)) return copy;
        var ins = MonetPremiumPatch.instructions(copy);
        if (ins.size() <= 67 || !(ins.get(67) instanceof FiveRegisterInstruction) || ins.get(67).getOpcode() != Opcode.INVOKE_STATIC
            || !NuvioPlaybackButtonsPatch.reference(ins.get(67)).equals(EXTENSION + "->disabled(Ljava/util/Set;Ljava/lang/Object;)Z")) return copy;
        var hook = (FiveRegisterInstruction) ins.get(67);
        if (hook.getRegisterCount() != 2 || hook.getRegisterC() != 13 || hook.getRegisterD() != 9) throw unsupported("Catalog filter operands changed");
        copy.getImplementation().replaceInstruction(67, new BuilderInstruction35c(Opcode.INVOKE_INTERFACE, 2, 13, 11, 0, 0, 0,
            new ImmutableMethodReference("Ljava/util/Set;", "contains", List.of("Ljava/lang/Object;"), "Z")));
        return copy;
    }

    static Map<String,Method> validate(List<? extends ClassDef> classes) {
        Map<String,Method> found = new HashMap<>(); Set<String> types = new HashSet<>(), symbols = new HashSet<>();
        for (ClassDef c : classes) {
            if (!types.add(c.getType())) throw unsupported("Duplicate class " + c.getType());
            for (Method m : c.getMethods()) {
                String s = m.toString();
                if ((m.getAccessFlags() & 1) != 0) symbols.add(s);
                Contract contract = CONTRACTS.get(s);
                if (contract == null) continue;
                if (found.put(s, m) != null || m.getAccessFlags() != contract.flags || m.getImplementation() == null
                    || !contract.fingerprint.equals(fingerprint(m))) throw unsupported("Changed or already patched contract " + m);
            }
            for (Field f : c.getFields()) if ((f.getAccessFlags() & 1) != 0) symbols.add(f.toString());
        }
        if (found.size() != CONTRACTS.size()) throw unsupported("Missing native reader/source/state contract");
        for (String symbol : List.of(
            "La/zh7;->c:J", "La/zh7;->b:Ljava/lang/String;", "La/zh7;->f:Ljava/util/List;",
            "La/r31;->y:Ljava/lang/String;", "La/r31;->b:Ljava/lang/String;", "La/ja7;->a:Ljava/util/ArrayList;",
            "La/b61;->g:Ljava/util/List;", "La/b61;->E:Ljava/util/List;", "La/g06;->a:Ljava/lang/String;",
            "La/c34;->l:La/kr3;", "La/c34;->m:Ljava/lang/String;", "La/kr3;->P:La/pd5;", "La/kr3;->H:La/lf5;",
            "La/s82;->j(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",
            "La/t82;->f(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",
            "La/e82;->a(Ljava/lang/Object;)Ljava/lang/Object;",
            "La/u82;->o(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",
            "La/wr5;->a:La/go5;", "La/go5;->c:J", "La/a61;->RECOMMENDATIONS:La/a61;", "La/a61;->BOTH:La/a61;",
            "La/a61;->CONTINUE_WATCHING:La/a61;"))
            if (!symbols.contains(symbol)) throw unsupported("Missing native ABI " + symbol);
        return found;
    }
    static void selectLayout(MutableClass layout) {
        var init = layout.getMethods().stream().filter(m -> m.getName().equals("<clinit>")).findFirst().orElseThrow();
        var code = MonetPremiumPatch.instructions(init);
        var field = layout.getFields().stream().filter(f -> f.getName().equals("v1110")).findFirst().orElseThrow();
        if (code.size() != 1 || code.get(0).getOpcode() != Opcode.RETURN_VOID || field.getAccessFlags() != 9 || !field.getType().equals("Z")
            || !(field.getInitialValue() instanceof BooleanEncodedValue) || ((BooleanEncodedValue) field.getInitialValue()).getValue())
            throw unsupported("Runtime layout initializer changed");
        field.setInitialValue(new app.morphe.patcher.util.proxy.mutableTypes.encodedValue.MutableBooleanEncodedValue(
            com.android.tools.smali.dexlib2.immutable.value.ImmutableBooleanEncodedValue.TRUE_VALUE));
    }
    static BuilderInstruction35c call(String name, List<String> args, String result, int... registers) {
        int[] r = new int[5]; System.arraycopy(registers, 0, r, 0, registers.length);
        return new BuilderInstruction35c(Opcode.INVOKE_STATIC, registers.length, r[0], r[1], r[2], r[3], r[4],
            new ImmutableMethodReference(EXTENSION, name, args, result));
    }
    static BuilderInstruction3rc range(String owner, String name, List<String> args, int start) {
        return new BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, start, args.size(), new ImmutableMethodReference(owner, name, args, "V"));
    }
    static void apply(MutableMethod method) {
        String s = method.toString(), object = "Ljava/lang/Object;", string = "Ljava/lang/String;", list = "Ljava/util/List;", set = "Ljava/util/Set;";
        if (!TARGETS.contains(s) || !CONTRACTS.get(s).fingerprint.equals(fingerprint(method))) throw unsupported("Changed or already patched method " + method);
        var code = method.getImplementation();
        if (s.equals(STATE)) {
            // Original coordinates, applied from the end: row v6 (b61), selection v0, item v12, filter v2.
            var sourceArgs = List.of(list, "Ljava/util/LinkedHashMap;", set, "Ljava/util/Locale;");
            code.replaceInstruction(1738, call("sources", sourceArgs, list, 0, 14, 1, 10));
            code.replaceInstruction(1727, call("sources", sourceArgs, list, 2, 14, 9, 10));
            code.replaceInstruction(1081, call("hidden1110", List.of(set, "Ljava/lang/Iterable;", object), "Ljava/util/LinkedHashSet;", 0, 13, 6));
            code.replaceInstruction(1070, call("matches110", List.of(object, string, object), "Z", 12, 0, 2));
            code.replaceInstruction(1067, call("matches", List.of(object, object), "Z", 12, 0));
            // Same width as the iget-object; the callback needs the item itself.
            code.replaceInstruction(1066, new BuilderInstruction22x(Opcode.MOVE_OBJECT_FROM16, 12, 12));
            // v3 is a native List or ArrayList that is only iterated from here on.
            code.addInstruction(1056, call("rowItems1110", List.of("Ljava/lang/Iterable;", object), "Ljava/lang/Iterable;", 3, 0));
            code.addInstruction(1057, new BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 3));
            code.replaceInstruction(915, call("allowed", List.of("Ljava/util/Map;", object), "Z", 14, 0));
            code.replaceInstruction(910, call("selection", List.of(object), string, 6));
        } else if (s.equals(MODEL)) {
            // Recommendations flow stored in slot 1 of the combined array; v8 is rewritten before its next read.
            code.addInstruction(398, call("wrap", List.of(object), object, 8));
            code.addInstruction(399, new BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 8));
            code.addInstruction(400, new BuilderInstruction21c(Opcode.CHECK_CAST, 8, new ImmutableTypeReference("La/xy1;")));
        } else if (s.equals(FILTER)) {
            code.replaceInstruction(67, call("disabled", List.of(set, object), "Z", 13, 9));
        } else if (s.equals(OWNER)) {
            code.addInstruction(11, call("owner", List.of(string), string, 2));
            code.addInstruction(12, new BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2));
        } else if (s.equals(HEADER)) {
            code.addInstruction(224, call("contentLabel", List.of(string, object), string, 13, 4));
            code.addInstruction(225, new BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 13));
        } else if (s.equals(PICKER)) {
            code.replaceInstruction(421, range(EXTENSION, "contentPicker1110", List.of(string, list, object, object, "Z", object, object,
                set, set, object, object, object, object, "I", "I", "I"), 0));
            code.addInstruction(421, range(EXTENSION, "preparePicker", List.of(object), 26));
        } else if (s.equals(READER)) {
            code.addInstruction(0, range(EXTENSION, "reader", List.of("Landroid/content/Context;", object, "I", object), ENTRY.get(s)));
        } else if (s.equals(PROGRAMS)) {
            code.addInstruction(0, range(EXTENSION, "programs", List.of(list), ENTRY.get(s)));
        } else {
            code.addInstruction(0, range(REFRESH, s.equals(RESUME) ? "resume" : "pause", List.of(object), ENTRY.get(s)));
        }
    }
}
