package santodan.patches;

import app.morphe.patcher.patch.BytecodePatch;
import app.morphe.patcher.patch.PatchKt;
import app.morphe.patcher.patch.ApkFileType;
import app.morphe.patcher.patch.AppTarget;
import app.morphe.patcher.patch.Compatibility;
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass;
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;
import java.util.*;
import java.util.logging.Logger;
import kotlin.Unit;

/**
 * Force Peafowl's RevenueCat premium state on GMS_28.0.4 without a purchase.
 *
 * <p>28.0.4 inlines and obfuscates the RevenueCat SDK: the entitlement check is
 * {@code jn2.h} (a {@code purchase_pro} map lookup stored into {@code sh4.h}), the app-wide
 * premium flag is {@code sh4.h}, the configured/restore gates are {@code pg4.h} and
 * {@code pg4.i}, and the per-theme owned-sku check is a monitored {@code Set.contains} method
 * of the {@code u51} theme-directory record. Nai64's universal Unlock Premium patch keys on the
 * unobfuscated {@code com/revenuecat/purchases/} names, which no longer exist, so this patch
 * replaces that approach structurally:
 *
 * <ul>
 *   <li>every {@code SGET_BOOLEAN} of {@code sh4.h}, {@code pg4.h} or {@code pg4.i} becomes
 *       {@code const/4 vA, 1}, padded to the original 21c width so try-block addresses stay
 *       valid. {@code pg4.g}, the transient restore-in-progress UI flag, is excluded;</li>
 *   <li>{@code jn2.h}, the sole writer of {@code sh4.h}, is short-circuited to
 *       {@code sh4.h = true} before any RevenueCat call;</li>
 *   <li>the owned-theme sku check's result move is replaced with {@code const/4, 1} so every
 *       paid theme counts as owned; the check keeps its width, so the monitored body's try
 *       region and catch path stay intact.</li>
 * </ul>
 *
 * <p>The {@code s6} listener post may still be skipped when the products list is empty; the
 * forced reads at every UI site are the source of truth, so premium state is correct either
 * way.
 */
public final class PeafowlPremiumPatch {
    public static final String NAME = "Peafowl - Premium Unlocked (RevenueCat)";
    static final String PACKAGE = "h7.hamzio.emuithemeotg";
    static final String VERSION = "GMS_28.0.4";
    /** RevenueCatBillingManager; sole writer of the app-wide premium flag. */
    static final String MANAGER = "Ljn2;";
    /** Theme-directory record; owns the per-theme owned-sku check. */
    static final String THEME_DIR = "Lu51;";
    static final String IS_PRO = "Lsh4;->h:Z";
    static final String CONFIGURED = "Lpg4;->h:Z";
    static final String RESTORE_OK = "Lpg4;->i:Z";
    static final Set<String> PREMIUM_READS = Set.of(IS_PRO, CONFIGURED, RESTORE_OK);
    static final String PRO_SKU = "purchase_pro";
    private static final Logger LOG = Logger.getLogger("app.morphe.patches.santodan");

    private PeafowlPremiumPatch() {}

    @SuppressWarnings({"unchecked", "deprecation"})
    public static BytecodePatch getPeafowlPremiumPatch() {
        return PatchKt.bytecodePatch(NAME,
            "Force Peafowl's RevenueCat premium state: every premium gate read returns true, the entitlement writer and the owned-theme sku check are short-circuited. GMS_28.0.4.",
            false, builder -> {
                builder.compatibleWith(new Compatibility(
                    PACKAGE,
                    "Peafowl Theme Maker for EMUI",
                    null,
                    ApkFileType.XAPK,
                    null,
                    null,
                    List.of(new AppTarget(VERSION, null, false, null, null)),
                    app.morphe.patcher.patch.FormFactor.MOBILE, false
                ));
                builder.execute(context -> {
                    if (!PACKAGE.equals(context.getPackageMetadata().getPackageName())
                        || !VERSION.equals(context.getPackageMetadata().getVersionName()))
                        throw unsupported("Expected " + PACKAGE + " " + VERSION);
                    List<ClassDef> classes = new ArrayList<>();
                    context.classDefForEach(c -> { classes.add(c); return Unit.INSTANCE; });
                    Plan plan = findUnique(classes);
                    int swept = 0;
                    for (String type : plan.affected) {
                        MutableClass cls = context.mutableClassDefBy(type);
                        swept += sweep(cls);
                        if (type.equals(MANAGER)) forceWriter(mutable(cls.getMethods(), plan.writer));
                        if (type.equals(THEME_DIR)) forceOwnedSku(mutable(cls.getMethods(), plan.ownedSku));
                    }
                    LOG.info("SantoDan: forced " + swept + " premium reads, the RevenueCat entitlement writer and the owned-theme sku check in "
                        + PACKAGE + " " + VERSION + "; premium is active without a purchase.");
                    return Unit.INSTANCE;
                });
                return Unit.INSTANCE;
            });
    }

    static final class Plan {
        final Method writer, gate, ownedSku;
        final Set<String> affected;
        final int readCount;
        Plan(Method writer, Method gate, Method ownedSku, Set<String> affected, int readCount) {
            this.writer = writer;
            this.gate = gate;
            this.ownedSku = ownedSku;
            this.affected = affected;
            this.readCount = readCount;
        }
    }

    static IllegalStateException unsupported(String reason) {
        return new IllegalStateException("Unsupported Peafowl bytecode: " + reason
            + ". No fallback patch was applied. Use the original " + VERSION + " APK.");
    }

    static List<Instruction> instructions(Method method) {
        List<Instruction> result = new ArrayList<>();
        if (method.getImplementation() != null)
            for (Instruction i : method.getImplementation().getInstructions()) result.add(i);
        return result;
    }

    static String key(FieldReference field) {
        return field.getDefiningClass() + "->" + field.getName() + ":" + field.getType();
    }

    static boolean signature(MethodReference m, String result, String... parameters) {
        if (!result.equals(m.getReturnType()) || m.getParameterTypes().size() != parameters.length) return false;
        for (int n = 0; n < parameters.length; n++)
            if (!parameters[n].contentEquals(m.getParameterTypes().get(n))) return false;
        return true;
    }

    static boolean calls(Instruction instruction, String owner, String name, String result, String... parameters) {
        if (!(instruction instanceof ReferenceInstruction)) return false;
        Object r = ((ReferenceInstruction) instruction).getReference();
        if (!(r instanceof MethodReference)) return false;
        MethodReference m = (MethodReference) r;
        return owner.equals(m.getDefiningClass()) && name.equals(m.getName()) && signature(m, result, parameters);
    }

    static boolean string(Instruction i, String text) {
        if (!(i instanceof ReferenceInstruction)) return false;
        Object r = ((ReferenceInstruction) i).getReference();
        return r instanceof StringReference && text.equals(((StringReference) r).getString());
    }

    static MutableMethod mutable(Collection<MutableMethod> methods, Method wanted) {
        return methods.stream().filter(m -> m.equals(wanted)).findFirst()
            .orElseThrow(() -> unsupported("Matched method cannot be made mutable"));
    }

    static Plan findUnique(List<? extends ClassDef> classes) {
        List<Method> writers = new ArrayList<>();
        List<Method> gates = new ArrayList<>();
        List<Method> ownedSkus = new ArrayList<>();
        Set<String> affected = new HashSet<>();
        int readCount = 0;
        for (ClassDef c : classes)
            for (Method m : c.getMethods()) {
                List<Instruction> ins = instructions(m);
                boolean isPro = false, configured = false, restore = false;
                boolean storesIsPro = false, storesConfigured = false, storesRestore = false, purchasePro = false;
                for (Instruction i : ins) {
                    if (string(i, PRO_SKU)) purchasePro = true;
                    if (!(i instanceof ReferenceInstruction)) continue;
                    Object r = ((ReferenceInstruction) i).getReference();
                    if (!(r instanceof FieldReference)) continue;
                    String key = key((FieldReference) r);
                    if (!PREMIUM_READS.contains(key)) continue;
                    if (i.getOpcode() == Opcode.SGET_BOOLEAN) {
                        readCount++;
                        affected.add(c.getType());
                        if (IS_PRO.equals(key)) isPro = true;
                        else if (CONFIGURED.equals(key)) configured = true;
                        else restore = true;
                    } else if (i.getOpcode() == Opcode.SPUT_BOOLEAN) {
                        if (IS_PRO.equals(key)) storesIsPro = true;
                        else if (CONFIGURED.equals(key)) storesConfigured = true;
                        else if (RESTORE_OK.equals(key)) storesRestore = true;
                    }
                }
                if (storesIsPro && purchasePro) writers.add(m);
                if (isPro && configured && restore && storesConfigured && storesRestore) gates.add(m);
            }
        // The entitlement writer: the sole method storing sh4.h while carrying the sku string.
        if (writers.size() != 1) throw unsupported("Expected exactly one RevenueCat entitlement writer; found " + writers.size());
        Method writer = writers.get(0);
        if (forcedPrefix(instructions(writer))) throw unsupported("the RevenueCat entitlement writer is already forced");
        // The gate: the single checkProUser-style method reading all three flags and storing two.
        if (gates.size() != 1) throw unsupported("Expected exactly one premium gate; found " + gates.size());
        // The owned-sku check: the single (String)Z method of the theme-directory record that
        // monitors and Set.contains. GMS_28.0.4 obfuscates the name, so match structurally.
        for (ClassDef c : classes)
            if (THEME_DIR.equals(c.getType()))
                for (Method m : c.getMethods()) {
                    if (!signature(m, "Z", "Ljava/lang/String;")) continue;
                    boolean monitor = false, contains = false;
                    for (Instruction i : instructions(m)) {
                        if (i.getOpcode() == Opcode.MONITOR_ENTER) monitor = true;
                        if (calls(i, "Ljava/util/Set;", "contains", "Z", "Ljava/lang/Object;")) contains = true;
                    }
                    if (monitor && contains) ownedSkus.add(m);
                }
        if (ownedSkus.size() != 1) throw unsupported("Expected exactly one owned-theme sku check; found " + ownedSkus.size());
        Method ownedSku = ownedSkus.get(0);
        List<Instruction> ownedIns = instructions(ownedSku);
        int ownedReturn = returnIndex(ownedIns);
        if (ownedReturn >= 0 && ownedIns.get(ownedReturn) instanceof OneRegisterInstruction
            && forcedOwned(ownedIns, ((OneRegisterInstruction) ownedIns.get(ownedReturn)).getRegisterA()))
            throw unsupported("the owned-theme sku check is already forced");
        affected.add(MANAGER);
        affected.add(THEME_DIR);
        return new Plan(writer, gates.get(0), ownedSku, affected, readCount);
    }

    /** True when the method already starts with {@code const/4 v0, 1} followed by {@code return-void}. */
    static boolean forcedPrefix(List<Instruction> ins) {
        return ins.size() >= 2
            && ins.get(0).getOpcode() == Opcode.CONST_4
            && ins.get(0) instanceof OneRegisterInstruction
            && ((OneRegisterInstruction) ins.get(0)).getRegisterA() == 0
            && ((NarrowLiteralInstruction) ins.get(0)).getNarrowLiteral() == 1
            && ins.get(1).getOpcode() == Opcode.RETURN_VOID;
    }

    /** True when {@code const/4 vN, 1} already appears in the body, i.e. the return register is forced. */
    static boolean forcedOwned(List<Instruction> ins, int reg) {
        for (int n = 0; n < ins.size(); n++) {
            Instruction i = ins.get(n);
            if (i.getOpcode() == Opcode.CONST_4 && i instanceof OneRegisterInstruction
                && ((OneRegisterInstruction) i).getRegisterA() == reg
                && ((NarrowLiteralInstruction) i).getNarrowLiteral() == 1) return true;
        }
        return false;
    }

    /** Index of the method's single {@code return vN}, or -1. */
    static int returnIndex(List<Instruction> ins) {
        int index = -1;
        for (int n = 0; n < ins.size(); n++)
            if (ins.get(n).getOpcode() == Opcode.RETURN) {
                if (index >= 0) return -1;
                index = n;
            }
        return index;
    }

    /** Address 0 must not lie inside a try region, or the prepended return would be misaddressed. */
    static void outsideTry(MutableMethod method) {
        for (var tryBlock : method.getImplementation().getTryBlocks()) {
            int start = tryBlock.getStartCodeAddress(), end = start + tryBlock.getCodeUnitCount();
            if (0 >= start && 0 < end) throw unsupported("the forced return lies inside a try region");
        }
    }

    static int sweep(MutableClass cls) {
        int count = 0;
        for (MutableMethod m : cls.getMethods()) {
            List<Instruction> ins = instructions(m);
            // Reverse order: each replacement adds one instruction, so forward indices would drift.
            for (int n = ins.size() - 1; n >= 0; n--) {
                Instruction i = ins.get(n);
                if (i.getOpcode() != Opcode.SGET_BOOLEAN || !(i instanceof ReferenceInstruction)) continue;
                Object r = ((ReferenceInstruction) i).getReference();
                if (!(r instanceof FieldReference)) continue;
                if (!PREMIUM_READS.contains(key((FieldReference) r))) continue;
                int reg = ((OneRegisterInstruction) i).getRegisterA();
                // sget-boolean is 21c (two code units); two const/4 vA, 1 instructions keep the
                // width identical so every try-block address below stays valid.
                m.getImplementation().replaceInstruction(n, new BuilderInstruction11n(Opcode.CONST_4, reg, 1));
                m.getImplementation().addInstruction(n + 1, new BuilderInstruction11n(Opcode.CONST_4, reg, 1));
                count++;
            }
        }
        return count;
    }

    static void forceWriter(MutableMethod method) {
        List<Instruction> ins = instructions(method);
        if (forcedPrefix(ins)) throw unsupported("the RevenueCat entitlement writer is already forced");
        outsideTry(method);
        // Short-circuit the static writer: sh4.h = true before any RevenueCat call. v0 is the
        // single parameter register and is dead on every path.
        method.getImplementation().addInstruction(0, new BuilderInstruction10x(Opcode.RETURN_VOID));
        method.getImplementation().addInstruction(0, new BuilderInstruction11n(Opcode.CONST_4, 0, 1));
    }

    static void forceOwnedSku(MutableMethod method) {
        List<Instruction> ins = instructions(method);
        int index = returnIndex(ins);
        if (index < 0) throw unsupported("the owned-theme sku check has no single return");
        if (!(ins.get(index) instanceof OneRegisterInstruction))
            throw unsupported("the owned-theme sku check return register changed");
        int reg = ((OneRegisterInstruction) ins.get(index)).getRegisterA();
        if (forcedOwned(ins, reg)) throw unsupported("the owned-theme sku check is already forced");
        // Replace the contains-result move with const/4 vN, 1 instead of touching the return:
        // the move and the const share the 11x/11n width, so the monitored body's try region
        // and the catch path that follows the return keep every address, and return vN yields 1.
        for (int n = 0; n < index; n++) {
            Instruction i = ins.get(n);
            if (i.getOpcode() == Opcode.MOVE_RESULT && i instanceof OneRegisterInstruction
                && ((OneRegisterInstruction) i).getRegisterA() == reg) {
                method.getImplementation().replaceInstruction(n, new BuilderInstruction11n(Opcode.CONST_4, reg, 1));
                return;
            }
        }
        throw unsupported("the owned-theme sku check has no result move");
    }
}
