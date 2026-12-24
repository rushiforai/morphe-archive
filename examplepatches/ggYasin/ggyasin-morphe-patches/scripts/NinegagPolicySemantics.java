/* Bounded interpretation of ACTUAL original/patched DEX ad policy instructions.
 * No app classes are loaded or run. This is not ART/device verification.
 * java --class-path MORPHE.jar NinegagPolicySemantics.java ORIGINAL PATCHED VERSION
 */
import java.io.*;
import java.util.*;
import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;

public class NinegagPolicySemantics {
    record Paid(String type) {}
    record Ent(boolean subscriber, boolean hidden) {}
    record Profile(String policy, String reason, String unresolved, String absent, String present) {
        static Profile of(String version) {
            return switch (version) {
                case "8.26.1" -> new Profile("Lgb;", "Lfa;", "Ln57;", "Lm57;", "Ll57;");
                case "8.30.07" -> new Profile("Lnb;", "Lma;", "Lgk7;", "Lfk7;", "Lek7;");
                default -> throw new IllegalArgumentException("Unaudited policy version " + version);
            };
        }
        String blocker() { return reason + "->a:" + reason; }
    }
    static Map<String,Method> methods(String file, Profile p) throws Exception {
        Map<String,Method> out = new HashMap<>();
        var dc = DexFileFactory.loadDexContainer(new File(file), Opcodes.getDefault());
        for (String e : dc.getDexEntryNames()) for (ClassDef c : dc.getEntry(e).getDexFile().getClasses()) {
            if (!c.getType().equals(p.policy) && !c.getType().equals(p.reason)) continue;
            for (Method m : c.getMethods()) {
                String key = c.getType().equals(p.reason) ? "enum:" + m.getName() : m.getName();
                if (out.put(key, m) != null) throw new AssertionError("Non-unique policy member " + key);
            }
        }
        for (String key : List.of("a", "b", "enum:<clinit>"))
            if (!out.containsKey(key)) throw new AssertionError("Missing " + key);
        return out;
    }
    static boolean zero(Object o) {
        return o == null || Boolean.FALSE.equals(o) || Integer.valueOf(0).equals(o);
    }
    static Object run(Map<String,Method> methods, Profile p, String name, Object... args) {
        Method m = methods.get(name);
        var impl = m.getImplementation();
        Object[] r = new Object[impl.getRegisterCount()];
        System.arraycopy(args, 0, r, r.length - args.length, args.length);
        Map<Integer,Instruction> code = new HashMap<>();
        int at = 0;
        for (Instruction i : impl.getInstructions()) { code.put(at, i); at += i.getCodeUnits(); }
        int pc = 0;
        Object result = null;
        for (int step = 0; step < 100; step++) {
            Instruction i = code.get(pc);
            if (i == null) throw new AssertionError("Invalid instruction target " + pc);
            int next = pc + i.getCodeUnits();
            int a = i instanceof OneRegisterInstruction x ? x.getRegisterA() : -1;
            int b = i instanceof TwoRegisterInstruction x ? x.getRegisterB() : -1;
            switch (i.getOpcode()) {
                case SGET_OBJECT -> {
                    FieldReference f = (FieldReference)((ReferenceInstruction)i).getReference();
                    if (f.getDefiningClass().equals(p.reason)) r[a] = f.toString();
                    else if (f.getDefiningClass().equals(p.absent)) r[a] = new Paid(p.absent);
                    else if (f.getType().equals("Lkotlinx/coroutines/flow/MutableStateFlow;")) r[a] = "unused-flow";
                    else throw new AssertionError("Unmodeled field " + f);
                }
                case CONST_4 -> {
                    int n = ((NarrowLiteralInstruction)i).getNarrowLiteral();
                    r[a] = n == 0 ? null : n;
                }
                case INSTANCE_OF -> r[a] = r[b] instanceof Paid paid &&
                    paid.type.equals(((ReferenceInstruction)i).getReference().toString());
                case IGET_BOOLEAN -> {
                    Ent e = (Ent)r[b];
                    String field = ((FieldReference)((ReferenceInstruction)i).getReference()).getName();
                    r[a] = switch (field) {
                        case "a" -> e.subscriber;
                        case "b" -> e.hidden;
                        default -> throw new AssertionError("Unmodeled entitlement field " + field);
                    };
                }
                case IF_EQZ, IF_NEZ -> {
                    if (zero(r[a]) == (i.getOpcode() == Opcode.IF_EQZ))
                        next = pc + ((OffsetInstruction)i).getCodeOffset();
                }
                case IF_EQ -> { if (Objects.equals(r[a], r[b])) next = pc + ((OffsetInstruction)i).getCodeOffset(); }
                case GOTO -> next = pc + ((OffsetInstruction)i).getCodeOffset();
                case INVOKE_VIRTUAL -> {
                    MethodReference ref = (MethodReference)((ReferenceInstruction)i).getReference();
                    if (!ref.toString().equals("Ljava/lang/Object;->getClass()Ljava/lang/Class;"))
                        throw new AssertionError("Unmodeled virtual call " + ref);
                    var x = (FiveRegisterInstruction)i;
                    result = Objects.requireNonNull(r[x.getRegisterC()]).getClass();
                }
                case INVOKE_STATIC -> {
                    var x = (FiveRegisterInstruction)i;
                    MethodReference ref = (MethodReference)((ReferenceInstruction)i).getReference();
                    if (!ref.getDefiningClass().equals(p.policy) || !ref.getName().equals("b"))
                        throw new AssertionError("Unmodeled static call " + ref);
                    result = run(methods, p, "b", r[x.getRegisterC()], r[x.getRegisterD()], r[x.getRegisterE()]);
                }
                case MOVE_RESULT_OBJECT -> r[a] = result;
                case RETURN_OBJECT -> { return r[a]; }
                default -> throw new AssertionError("Unmodeled opcode " + i.getOpcode());
            }
            pc = next;
        }
        throw new AssertionError("Policy exceeded 100 steps");
    }
    static void enumIdentity(Map<String,Method> methods, Profile p) {
        List<Instruction> ins = new ArrayList<>();
        methods.get("enum:<clinit>").getImplementation().getInstructions().forEach(ins::add);
        if (ins.size() != 34 || ins.get(0).getOpcode() != Opcode.NEW_INSTANCE ||
            !((StringReference)((ReferenceInstruction)ins.get(1)).getReference()).getString().equals("NotInitialized") ||
            ((NarrowLiteralInstruction)ins.get(2)).getNarrowLiteral() != 0 ||
            !((ReferenceInstruction)ins.get(4)).getReference().toString().equals(p.blocker()))
            throw new AssertionError("Enum a is not audited NotInitialized");
    }
    public static void main(String[] args) throws Exception {
        Profile p = Profile.of(args[2]);
        var original = methods(args[0], p);
        var patched = methods(args[1], p);
        enumIdentity(original, p);
        enumIdentity(patched, p);
        int total = 0, enabled = 0, baseTotal = 0, baseEnabled = 0;
        for (boolean init : new boolean[]{false,true}) for (boolean consent : new boolean[]{false,true})
        for (String paid : new String[]{p.unresolved,p.absent,p.present}) for (boolean nsfw : new boolean[]{false,true})
        for (boolean sub : new boolean[]{false,true}) for (boolean hidden : new boolean[]{false,true}) {
            Object[] in = {init, consent, new Paid(paid), nsfw, new Ent(sub, hidden)};
            if (run(original, p, "a", in) == null) enabled++;
            if (!p.blocker().equals(run(patched, p, "a", in))) throw new AssertionError("Patched runtime gate not blocked");
            total++;
        }
        for (boolean consent : new boolean[]{false,true}) for (String paid : new String[]{p.unresolved,p.absent,p.present})
        for (boolean sub : new boolean[]{false,true}) for (boolean hidden : new boolean[]{false,true}) {
            Object[] in = {consent, new Paid(paid), new Ent(sub, hidden)};
            if (run(original, p, "b", in) == null) baseEnabled++;
            if (!p.blocker().equals(run(patched, p, "b", in))) throw new AssertionError("Patched startup gate not blocked");
            baseTotal++;
        }
        if (enabled == 0 || baseEnabled == 0) throw new AssertionError("Original never enabled; vacuous test");
        System.out.println("PASS bounded actual DEX runtime policy: " + total + " combinations; original enabled=" + enabled + "; patched all NotInitialized");
        System.out.println("PASS bounded actual DEX startup policy: " + baseTotal + " combinations; original enabled=" + baseEnabled + "; patched all NotInitialized");
    }
}
