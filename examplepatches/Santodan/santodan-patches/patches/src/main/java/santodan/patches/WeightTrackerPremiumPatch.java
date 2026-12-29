package santodan.patches;

import app.morphe.patcher.patch.*;
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
import java.util.*;
import kotlin.Unit;

/**
 * Simple Weight Tracker keeps every premium feature, and its purchase prompts, behind one local
 * entitlement manager.
 *
 * <p>The manager is a singleton that caches owned product tiers in a {@link java.util.HashSet}
 * (persisted under the {@code premium_cache} preferences). The tiers are an enum whose values include
 * {@code PLUS} and {@code SUBSCRIPTION}; the manager's {@code contains(tier)} helper reports ownership
 * through {@code HashSet.contains}. Two no-argument {@code ()Z} evaluators drive the UI:
 * <ul>
 *   <li>the <b>premium gate</b> {@code contains(SUBSCRIPTION) || contains(PLUS)} — it short-circuits to
 *       true as soon as SUBSCRIPTION is owned (tested first, with {@code IF_NEZ}). Every premium feature
 *       (main-activity state, chart rendering, data export, the stats fragment) reads it.</li>
 *   <li>the <b>subscriber gate</b> {@code contains(SUBSCRIPTION)} — the paywall surfaces read it: the
 *       insights paywall panel is hidden when it is true, and the premium bottom-sheet shows the owned
 *       state instead of buy buttons. The "discount" upsell is driven by the third evaluator
 *       {@code contains(PLUS) && !contains(SUBSCRIPTION)}, which is only consulted once the paywall is
 *       shown.</li>
 * </ul>
 *
 * <p>Forcing both gates true reproduces exactly a genuine subscriber: features unlock, the paywall panel
 * and buy prompts disappear, and the discount upsell stays false (because the discount evaluator is left
 * untouched and SUBSCRIPTION now reads as owned). The patch binds those contracts structurally, pins the
 * reviewed 4.0.0 descriptors, then writes {@code const/4 <return>, 1} immediately before each gate's sole
 * {@code return} — a spot that in both methods sits just after {@code monitor-exit} and outside every try
 * region, so the synchronized methods stay monitor-balanced and simply return true. Native billing, the
 * {@code premium_cache} store and the discount evaluator are preserved; only the local verdict changes.
 */
public final class WeightTrackerPremiumPatch {
    public static final String NAME = "Simple Weight Tracker - Unlock premium";
    static final String PACKAGE = "com.gmail.makasewicz.maciej";
    static final String APP = "Simple Weight Tracker";
    static final String VERSION = "4.0.0";
    static final String LATEST = "4.3.1";
    static final int MIN_SDK = 29;

    static final String CACHE_STRING = "premium_cache";
    static final String HASHSET = "Ljava/util/HashSet;";
    static final String CONTAINS = "Ljava/util/HashSet;->contains(Ljava/lang/Object;)Z";
    static final String SUBSCRIPTION = "SUBSCRIPTION";
    static final String PLUS = "PLUS";
    // Both reviewed releases have the same gate descriptors.
    static final String REVIEWED_PREMIUM_GATE = "LZ0/f;->e()Z";
    static final String REVIEWED_SUBSCRIBER_GATE = "LZ0/f;->f()Z";

    private WeightTrackerPremiumPatch() {}

    public static BytecodePatch getWeightTrackerPremiumPatch() {
        return create(false);
    }

    public static BytecodePatch getWeightTrackerPremiumExperimentalPatch() {
        return create(true);
    }

    private static BytecodePatch create(boolean experimental) {
        return PatchKt.bytecodePatch(experimental ? NAME + " (Experimental, any version)" : NAME,
            "Unlock Simple Weight Tracker premium features locally and remove the purchase prompts by forcing the "
                + "native entitlement gates to report an active subscription. Native billing and cache paths are left intact. "
                + (experimental ? "No version restriction; requires a unique match for both gates." :
                    "Verified on " + LATEST + " and " + VERSION + "."),
            false, builder -> {
                builder.compatibleWith(new Compatibility(PACKAGE, APP, null, ApkFileType.XAPK,
                    null, null, experimental ? List.of(new AppTarget(null, null, true, MIN_SDK, null)) :
                        List.of(new AppTarget(LATEST, null, false, MIN_SDK, null),
                            new AppTarget(VERSION, null, false, MIN_SDK, null)), FormFactor.MOBILE, false));
                builder.execute(context -> {
                    String version = context.getPackageMetadata().getVersionName();
                    if (!PACKAGE.equals(context.getPackageMetadata().getPackageName())
                        || (!experimental && !VERSION.equals(version) && !LATEST.equals(version)))
                        throw unsupported("Unexpected package/version");
                    List<ClassDef> classes = new ArrayList<>();
                    context.classDefForEach(c -> { classes.add(c); return Unit.INSTANCE; });
                    Gates gates = findUnique(classes);
                    if (!experimental && !REVIEWED_PREMIUM_GATE.equals(gates.premium.toString()))
                        throw unsupported(version + " premium gate " + gates.premium + " differs from the reviewed contract");
                    if (!experimental && !REVIEWED_SUBSCRIBER_GATE.equals(gates.subscriber.toString()))
                        throw unsupported(version + " subscriber gate " + gates.subscriber + " differs from the reviewed contract");
                    MutableMethod premium = mutable(context, gates.premium);
                    MutableMethod subscriber = mutable(context, gates.subscriber);
                    // Validate both forcible before mutating either: a partial edit must never reach the output.
                    forcePlan(premium);
                    forcePlan(subscriber);
                    forceTrue(premium);
                    forceTrue(subscriber);
                    return Unit.INSTANCE;
                });
                return Unit.INSTANCE;
            });
    }

    static MutableMethod mutable(app.morphe.patcher.patch.BytecodePatchContext context, Method wanted) {
        return context.mutableClassDefBy(wanted.getDefiningClass()).getMethods().stream()
            .filter(m -> m.equals(wanted)).findFirst().orElseThrow();
    }

    static IllegalStateException unsupported(String reason) {
        return new IllegalStateException("Unsupported " + APP + " bytecode: " + reason
            + ". Use an original APK and select only one premium patch.");
    }

    static final class Gates {
        final Method premium, subscriber;
        Gates(Method premium, Method subscriber) { this.premium = premium; this.subscriber = subscriber; }
    }

    // ---- instruction helpers ----
    static List<Instruction> instructions(Method m) {
        List<Instruction> result = new ArrayList<>();
        if (m.getImplementation() != null) m.getImplementation().getInstructions().forEach(result::add);
        return result;
    }
    static Object ref(Instruction i) {
        return i instanceof ReferenceInstruction ? ((ReferenceInstruction) i).getReference() : null;
    }
    static boolean string(Instruction i, String value) {
        return ref(i) instanceof StringReference && value.equals(((StringReference) ref(i)).getString());
    }
    static boolean classReferences(ClassDef c, String value) {
        for (Method m : c.getMethods()) for (Instruction i : instructions(m)) if (string(i, value)) return true;
        return false;
    }
    static boolean hasField(ClassDef c, String type) {
        for (Field f : c.getFields()) if (type.equals(f.getType())) return true;
        return false;
    }
    static boolean isContainsCall(Instruction i, MethodReference contains) {
        return (i.getOpcode() == Opcode.INVOKE_VIRTUAL || i.getOpcode() == Opcode.INVOKE_VIRTUAL_RANGE)
            && contains.equals(ref(i));
    }

    /** The premium manager: the one class that caches ownership under {@code premium_cache} and holds a HashSet. */
    static ClassDef manager(List<? extends ClassDef> classes) {
        List<ClassDef> owners = new ArrayList<>();
        for (ClassDef c : classes) if (hasField(c, HASHSET) && classReferences(c, CACHE_STRING)) owners.add(c);
        if (owners.size() != 1) throw unsupported("Expected one premium cache owner; found " + owners.size());
        return owners.get(0);
    }

    /** Map {@code SUBSCRIPTION}/{@code PLUS} enum constant names to their singleton fields, from the enum {@code <clinit>}. */
    static Map<String, FieldReference> tierSingletons(List<? extends ClassDef> classes, String enumType) {
        ClassDef enumClass = null;
        for (ClassDef c : classes) if (c.getType().equals(enumType)) enumClass = c;
        if (enumClass == null || !"Ljava/lang/Enum;".equals(enumClass.getSuperclass()))
            throw unsupported("Entitlement tier type is not an enum: " + enumType);
        Map<String, FieldReference> tiers = new HashMap<>();
        for (Method m : enumClass.getMethods()) if (m.getName().equals("<clinit>")) {
            String lastString = null;
            for (Instruction i : instructions(m)) {
                if (ref(i) instanceof StringReference) lastString = ((StringReference) ref(i)).getString();
                else if (i.getOpcode() == Opcode.SPUT_OBJECT && ref(i) instanceof FieldReference) {
                    FieldReference f = (FieldReference) ref(i);
                    if (f.getDefiningClass().equals(enumType) && f.getType().equals(enumType) && lastString != null)
                        tiers.put(lastString, f);
                }
            }
        }
        if (!tiers.containsKey(SUBSCRIPTION) || !tiers.containsKey(PLUS))
            throw unsupported("Enum " + enumType + " no longer defines SUBSCRIPTION and PLUS");
        return tiers;
    }

    /** The {@code contains(tier)Z} helper: an instance method taking one enum parameter and calling HashSet.contains. */
    static MethodReference containsHelper(ClassDef owner) {
        List<Method> matches = new ArrayList<>();
        for (Method m : owner.getMethods()) {
            if ((m.getAccessFlags() & 8) != 0 || !m.getReturnType().equals("Z")
                || m.getParameterTypes().size() != 1) continue;
            if (instructions(m).stream().anyMatch(i -> CONTAINS.equals(String.valueOf(ref(i))))) matches.add(m);
        }
        if (matches.size() != 1) throw unsupported("Expected one HashSet.contains tier helper; found " + matches.size());
        Method helper = matches.get(0);
        if (!helper.getParameterTypes().get(0).toString().startsWith("L"))
            throw unsupported("Tier helper parameter is not a class type");
        return (MethodReference) helper;
    }

    /** First branch opcode that consumes the MOVE_RESULT of the call at {@code callIndex}, or null. */
    static Opcode branchAfter(List<Instruction> body, int callIndex) {
        if (callIndex + 1 >= body.size() || body.get(callIndex + 1).getOpcode() != Opcode.MOVE_RESULT) return null;
        int resultReg = ((OneRegisterInstruction) body.get(callIndex + 1)).getRegisterA();
        for (int n = callIndex + 2; n < body.size(); n++) {
            Instruction i = body.get(n);
            Opcode op = i.getOpcode();
            if ((op == Opcode.IF_EQZ || op == Opcode.IF_NEZ) && i instanceof OneRegisterInstruction
                && ((OneRegisterInstruction) i).getRegisterA() == resultReg) return op;
            if (i instanceof OneRegisterInstruction && ((OneRegisterInstruction) i).getRegisterA() == resultReg
                && op.setsRegister()) return null; // register reused before any branch
        }
        return null;
    }

    /** Candidate gate: instance, synchronized, no-argument {@code ()Z} on the manager. */
    static boolean candidateGate(Method m) {
        return (m.getAccessFlags() & 8) == 0 && m.getReturnType().equals("Z")
            && m.getParameterTypes().isEmpty() && m.getImplementation() != null
            && !m.getImplementation().getTryBlocks().isEmpty()
            && returnRegister(m) >= 0;
    }

    /** Ordered tier singletons loaded by SGET_OBJECT in {@code body}, limited to SUBSCRIPTION/PLUS. */
    static List<String> tierOrder(List<Instruction> body, FieldReference subscription, FieldReference plus) {
        List<String> order = new ArrayList<>();
        for (Instruction i : body) if (i.getOpcode() == Opcode.SGET_OBJECT && ref(i) instanceof FieldReference) {
            FieldReference f = (FieldReference) ref(i);
            if (subscription.equals(f)) order.add(SUBSCRIPTION);
            else if (plus.equals(f)) order.add(PLUS);
        }
        return order;
    }

    static int containsCalls(List<Instruction> body, MethodReference contains) {
        int n = 0;
        for (Instruction i : body) if (isContainsCall(i, contains)) n++;
        return n;
    }

    /**
     * Locates both gates on the manager, bound to the real SUBSCRIPTION/PLUS singletons and the
     * {@code HashSet.contains} helper.
     * <ul>
     *   <li>premium (OR) gate: loads SUBSCRIPTION first and short-circuits on it with {@code IF_NEZ},
     *       also consulting PLUS — distinct from the PLUS-first discount evaluator.</li>
     *   <li>subscriber gate: consults SUBSCRIPTION alone (one {@code contains} call, no PLUS load).</li>
     * </ul>
     * Each must be unique.
     */
    static Gates findUnique(List<? extends ClassDef> classes) {
        ClassDef owner = manager(classes);
        MethodReference contains = containsHelper(owner);
        String enumType = contains.getParameterTypes().get(0).toString();
        Map<String, FieldReference> tiers = tierSingletons(classes, enumType);
        FieldReference subscription = tiers.get(SUBSCRIPTION), plus = tiers.get(PLUS);

        List<Method> premium = new ArrayList<>(), subscriber = new ArrayList<>();
        for (Method m : owner.getMethods()) {
            if (!candidateGate(m)) continue;
            List<Instruction> body = instructions(m);
            if (containsCalls(body, contains) == 0) continue;
            List<String> order = tierOrder(body, subscription, plus);

            // First branch taken after the first contains() call on the most recently loaded tier.
            Opcode firstBranch = null;
            for (int n = 0; n < body.size() && firstBranch == null; n++)
                if (isContainsCall(body.get(n), contains)) firstBranch = branchAfter(body, n);

            boolean usesSubscriptionFirst = !order.isEmpty() && order.get(0).equals(SUBSCRIPTION);
            if (usesSubscriptionFirst && order.contains(PLUS) && firstBranch == Opcode.IF_NEZ)
                premium.add(m);                                   // e(): SUBSCRIPTION || PLUS
            else if (containsCalls(body, contains) == 1 && order.equals(List.of(SUBSCRIPTION)))
                subscriber.add(m);                                // f(): SUBSCRIPTION alone
        }
        if (premium.size() != 1) throw unsupported("Expected one premium OR gate; found " + premium.size());
        if (subscriber.size() != 1) throw unsupported("Expected one subscriber gate; found " + subscriber.size());
        return new Gates(premium.get(0), subscriber.get(0));
    }

    /** Register returned by the method's single {@code RETURN}, or -1 if absent/ambiguous. */
    static int returnRegister(Method m) {
        int reg = -1;
        for (Instruction i : instructions(m)) if (i.getOpcode() == Opcode.RETURN) {
            if (reg != -1) return -1;
            reg = ((OneRegisterInstruction) i).getRegisterA();
        }
        return reg;
    }

    /** Index of the method's single {@code RETURN}, or -1. */
    static int returnIndex(List<Instruction> body) {
        int index = -1;
        for (int n = 0; n < body.size(); n++) if (body.get(n).getOpcode() == Opcode.RETURN) {
            if (index != -1) return -1;
            index = n;
        }
        return index;
    }

    /**
     * Validates that {@code method} can be forced true and is not already patched. The single {@code return}
     * must sit immediately after a {@code monitor-exit} and outside every try region (so a const inserted
     * before it keeps the monitor balanced), and must not already be preceded by {@code const/4 <ret>, 1}.
     */
    static void forcePlan(MutableMethod method) {
        List<Instruction> body = instructions(method);
        int ret = returnIndex(body);
        int reg = returnRegister(method);
        if (ret <= 0 || reg < 0 || reg > 15) throw unsupported("Gate " + method + " has no forcible return");
        Instruction before = body.get(ret - 1);
        if (before.getOpcode() == Opcode.CONST_4 && before instanceof OneRegisterInstruction
            && ((OneRegisterInstruction) before).getRegisterA() == reg
            && ((NarrowLiteralInstruction) before).getNarrowLiteral() == 1)
            throw unsupported("Gate " + method + " already returns true (already patched)");
        if (before.getOpcode() != Opcode.MONITOR_EXIT)
            throw unsupported("Gate " + method + " return is not preceded by monitor-exit");
        // Return address must lie outside every try region.
        int retAddress = 0;
        for (int n = 0; n < ret; n++) retAddress += body.get(n).getCodeUnits();
        for (var tryBlock : method.getImplementation().getTryBlocks()) {
            int start = tryBlock.getStartCodeAddress(), end = start + tryBlock.getCodeUnitCount();
            if (retAddress >= start && retAddress < end)
                throw unsupported("Gate " + method + " return lies inside a try region");
        }
    }

    /** Insert {@code const/4 <return>, 1} immediately before the sole return, so the gate returns true. */
    static void forceTrue(MutableMethod method) {
        List<Instruction> body = instructions(method);
        int ret = returnIndex(body);
        int reg = returnRegister(method);
        method.getImplementation().addInstruction(ret, new BuilderInstruction11n(Opcode.CONST_4, reg, 1));
    }
}
