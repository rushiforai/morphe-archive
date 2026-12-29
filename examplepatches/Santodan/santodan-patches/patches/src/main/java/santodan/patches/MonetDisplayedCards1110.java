package santodan.patches;

import app.morphe.patcher.util.proxy.mutableTypes.*;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.builder.instruction.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.immutable.reference.*;
import java.util.*;

/**
 * Reviewed 1.1.10 layout. The +/- number picker is gone: Displayed Cards is now a list of values, so the
 * patch extends that list instead of drawing extra buttons and needs no Compose bindings.
 */
final class MonetDisplayedCards1110 {
    static final String CLAMP = "La/jt3;->o(I)I";
    static final String SCHEMA = "La/nk8;->x(Ljava/lang/String;IIIILa/e82;)La/pk8;";
    static final String OPTIONS = "La/wn2;->m(ILa/e82;Ljava/lang/Boolean;ZLa/e82;ILa/e82;Ljava/lang/Boolean;La/e82;Ljava/lang/Boolean;Ljava/lang/String;La/e82;ZLa/c82;La/r92;I)V";
    static final String LABEL = "La/ln2;->f(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;";
    static final List<String> TARGETS = List.of(CLAMP, SCHEMA, OPTIONS, LABEL);
    static final String MODEL = MonetDisplayedCardsPatch.MODEL;
    /** The 4..20 list conversion, the count parameter and a scratch the next native instruction redefines. */
    static final int LIST = 414, COUNT = 50, SCRATCH = 6;
    /** String.valueOf(int) in the ln2 branch (k == 0) that labels the card options. */
    static final int LABEL_CALL = 548;
    private static final class Contract {
        final int flags; final String fingerprint;
        Contract(int flags, String fingerprint) { this.flags = flags; this.fingerprint = fingerprint; }
    }
    static final Map<String,Contract> CONTRACTS = Map.ofEntries(
        Map.entry(CLAMP, new Contract(25, "86dd6aba1c90f738d9c13a3953384eb19052962b708c9100303761ecd241032a")),
        Map.entry(SCHEMA, new Contract(4105, "f9dc673ec435f0cb126fa0b4a526387acb6331e2d96a7c6a3514fa3889df16c5")),
        Map.entry(OPTIONS, new Contract(25, "9f647345a2415e8e8fd03e5dbfaed797dee9d051130272966838bfca6688fc1a")),
        Map.entry(LABEL, new Contract(17, "e5dbbb6367ece66b33a3eb6cdcb4f98dc3ef1654c31971d35498dddbd52f8cba")),
        Map.entry("La/jz5;->L(III)I", new Contract(9, "7bf4f41e28248448b45344032ed4a6fa8447b57a3ffeafa4b0059a5c1a9c3fc0")),
        Map.entry("La/nk8;->w(Ljava/lang/String;IIIILa/e82;La/e82;)La/pk8;", new Contract(9, "424f594d39dfb8e4c0a6c0158726dd07ec92e1dec653dbf293ca2b2e88e391b1")),
        Map.entry("La/ln2;-><init>(I)V", new Contract(69633, "1974646f1c68415822fdfe204632f7d08d036e6b5f2047be5770e31907015afe")),
        Map.entry("La/p13;-><init>(III)V", new Contract(65537, "c7f5fce8319c54b5afe720e29fb42170229898bace777a4c33b3a1792c7cd382")),
        Map.entry("La/p13;->iterator()Ljava/util/Iterator;", new Contract(17, "8fdcbbfa676ae2b5e9a8de5aa8de6c53f2a10b976d9425d1ff7d4f2090934da5")),
        // The selector looks the current value up with List.indexOf and remembers its state by list equality.
        Map.entry("La/ni8;->i(Ljava/util/List;Ljava/lang/Object;ZLa/e82;La/r92;II)La/l03;", new Contract(25, "d741f3d30fb437e72641e38c37e43f737a2a2f785832073a26f7acd324482462")),
        // Row filter and take(limit): both compare against list sizes and never add to the limit.
        Map.entry("La/ym0;->L(Ljava/util/List;Ljava/util/Set;Ljava/util/Set;Ljava/util/Set;Ljava/util/LinkedHashMap;Ljava/util/List;IZZ)La/zr5;", new Contract(25, "b5282118d00e74bf5fc6447358891e369ec7c58f52e1e549d0f240d9f304331d")),
        Map.entry("La/d7a;->C(Ljava/util/List;I)Ljava/util/List;", new Contract(25, "e0a797d0838bcf16632dfdee852c337daffbc2e84f281a8b471fb843d3da3ae1")));
    private MonetDisplayedCards1110() {}
    static IllegalStateException unsupported(String message) {
        return new IllegalStateException("Unsupported Monet 1.1.10 displayed cards bytecode: " + message);
    }
    static String fingerprint(Method method) {
        return NuvioPlaybackButtonsPatch.fingerprint(new MutableMethod(method));
    }
    static Map<String,Method> validate(List<? extends ClassDef> classes) {
        Map<String,Method> found = new HashMap<>();
        Set<String> types = new HashSet<>();
        for (ClassDef c : classes) {
            if (!types.add(c.getType())) throw unsupported("Duplicate class " + c.getType());
            for (Method m : c.getMethods()) {
                Contract contract = CONTRACTS.get(m.toString());
                if (contract == null) continue;
                if (found.put(m.toString(), m) != null || m.getAccessFlags() != contract.flags || m.getImplementation() == null
                    || !contract.fingerprint.equals(fingerprint(MonetCatalogChannels1110.withoutFilter(m)))) throw unsupported("Changed or already patched contract " + m);
            }
        }
        if (found.size() != CONTRACTS.size()) throw unsupported("Missing native contract");
        return found;
    }
    static void apply(MutableMethod method) {
        String signature = method.toString();
        if (!TARGETS.contains(signature) || !CONTRACTS.get(signature).fingerprint.equals(fingerprint(method)))
            throw unsupported("Changed or already patched method " + method);
        var code = method.getImplementation();
        if (signature.equals(CLAMP)) {
            code.replaceInstruction(2, new BuilderInstruction35c(Opcode.INVOKE_STATIC, 2, 2, 0, 0, 0, 0,
                new ImmutableMethodReference("Ljava/lang/Math;", "max", List.of("I", "I"), "I")));
        } else if (signature.equals(SCHEMA)) {
            code.addInstruction(0, new BuilderInstruction35c(Opcode.INVOKE_STATIC, 2, 7, 11, 0, 0, 0,
                new ImmutableMethodReference(MODEL, "schemaMaximum", List.of("Ljava/lang/String;", "I"), "I")));
            code.addInstruction(1, new BuilderInstruction11x(Opcode.MOVE_RESULT, 11));
        } else if (signature.equals(OPTIONS)) {
            code.replaceInstruction(LIST, new BuilderInstruction35c(Opcode.INVOKE_STATIC, 2, 1, SCRATCH, 0, 0, 0,
                new ImmutableMethodReference(MODEL, "options", List.of("Ljava/lang/Iterable;", "I"), "Ljava/util/List;")));
            code.addInstruction(LIST, new BuilderInstruction22x(Opcode.MOVE_FROM16, SCRATCH, COUNT));
        } else {
            code.replaceInstruction(LABEL_CALL, new BuilderInstruction35c(Opcode.INVOKE_STATIC, 1, 10, 0, 0, 0, 0,
                new ImmutableMethodReference(MODEL, "summary", List.of("I"), "Ljava/lang/String;")));
        }
    }
}