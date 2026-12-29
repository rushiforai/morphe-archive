package santodan.patches;

import app.morphe.patcher.patch.BytecodePatch;
import app.morphe.patcher.patch.PatchKt;
import app.morphe.patcher.patch.ApkFileType;
import app.morphe.patcher.patch.AppTarget;
import app.morphe.patcher.patch.Compatibility;
import app.morphe.patcher.patch.FormFactor;
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;
import com.android.tools.smali.dexlib2.iface.reference.TypeReference;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import kotlin.Unit;

/**
 * Let a resigned Peafowl build start by neutralizing the app's own launch-time
 * signing-certificate check in {@code PeafowlApplication.onCreate}.
 *
 * <p>That method runs {@code super.onCreate()} and then verifies the app's signing
 * certificate (SHA-256 of {@code signingInfo}/legacy {@code signatures}) against a
 * built-in list; the check's success exit is {@code return-void} and its failure exit
 * is {@code throw new SecurityException("Application signature verification failed.")}.
 * Re-signing with a custom key makes the check fail, so the app aborts before any UI.
 * The two supported layouts need different edits, and neither changes Pairip/license code
 * or spoofs a certificate:
 * <ul>
 * <li>GMS_27.5.2: the check is the last thing {@code onCreate} does, so that terminal
 * {@code throw} becomes an equal-width {@code return-void}.</li>
 * <li>GMS_28.0.4: the app's initialization (SharedPreferences, RevenueCat) runs only after a
 * certificate matches. Returning early would leave it uninitialized and crash the first
 * activity, so the two "mismatch, try the next certificate" branches become {@code nop}s
 * and every certificate takes the success path.</li>
 * </ul>
 */
public final class PeafowlSignatureBypassPatch {
    public static final String NAME = "Peafowl - Bypass Signature Verification (Experimental)";
    static final String PACKAGE = "h7.hamzio.emuithemeotg";
    static final String VERSION = "GMS_28.0.4";
    /** Previously supported release; its layout is retained, not extended. */
    static final String PREVIOUS_VERSION = "GMS_27.5.2";
    static final String APPLICATION = "Lh7/hamzio7/peafowl/PeafowlApplication;";
    static final String MESSAGE = "Application signature verification failed.";
    private static final Logger LOG = Logger.getLogger("app.morphe.patches.santodan");

    private PeafowlSignatureBypassPatch() {}

    @SuppressWarnings({"unchecked", "deprecation"})
    public static BytecodePatch getPeafowlSignatureBypassPatch() {
        return PatchKt.bytecodePatch(NAME,
            "Allow a resigned Peafowl build to launch by neutralizing its own signing-certificate "
                + "check. Required because GMS_28.0.4 verifies its signature at startup. Experimental.",
            false, builder -> {
                builder.compatibleWith(new Compatibility(
                    PACKAGE,
                    "Peafowl Theme Maker for EMUI",
                    null,
                    ApkFileType.XAPK,
                    null,
                    null,
                    List.of(new AppTarget(VERSION, null, false, null, null),
                        new AppTarget(PREVIOUS_VERSION, null, false, null, null)),
                    FormFactor.MOBILE, false
                ));
                builder.execute(context -> {
                    String version = context.getPackageMetadata().getVersionName();
                    if (!PACKAGE.equals(context.getPackageMetadata().getPackageName())
                        || !(VERSION.equals(version) || PREVIOUS_VERSION.equals(version)))
                        throw unsupported("Expected " + PACKAGE + " " + VERSION);
                    List<ClassDef> classes = new ArrayList<>();
                    context.classDefForEach(c -> { classes.add(c); return Unit.INSTANCE; });
                    Match match = findUnique(classes);
                    if (match.gates.isEmpty() == VERSION.equals(version))
                        throw unsupported("Signature verifier layout does not match " + version);
                    MutableMethod target = null;
                    for (MutableMethod m : context.mutableClassDefBy(match.method.getDefiningClass()).getMethods())
                        if (m.equals(match.method)) { target = m; break; }
                    if (target == null) throw unsupported("Matched signature verifier cannot be made mutable");
                    apply(target, match);
                    LOG.info("SantoDan: neutralized Peafowl signing-certificate self-check in "
                        + target + (match.gates.isEmpty()
                            ? "; a signature mismatch now returns instead of throwing."
                            : "; a signature mismatch now continues app initialization."));
                    return Unit.INSTANCE;
                });
                return Unit.INSTANCE;
            });
    }

    static final class Match {
        final Method method;
        final int throwIndex;
        /** Mismatch branches guarding the initialization; empty when the check is terminal. */
        final List<Integer> gates;
        Match(Method method, int throwIndex, List<Integer> gates) {
            this.method = method;
            this.throwIndex = throwIndex;
            this.gates = gates;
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

    static boolean string(Instruction i, String text) {
        if (!(i instanceof ReferenceInstruction)) return false;
        Object r = ((ReferenceInstruction) i).getReference();
        return r instanceof StringReference && text.equals(((StringReference) r).getString());
    }

    static boolean type(Instruction i, String descriptor) {
        if (!(i instanceof ReferenceInstruction)) return false;
        Object r = ((ReferenceInstruction) i).getReference();
        return r instanceof TypeReference && descriptor.equals(((TypeReference) r).getType());
    }

    static boolean callsSuperOnCreate(Instruction i) {
        if (i.getOpcode() != Opcode.INVOKE_SUPER || !(i instanceof ReferenceInstruction)) return false;
        Object r = ((ReferenceInstruction) i).getReference();
        if (!(r instanceof MethodReference)) return false;
        MethodReference m = (MethodReference) r;
        return "Landroid/app/Application;".equals(m.getDefiningClass())
            && "onCreate".equals(m.getName()) && "V".equals(m.getReturnType())
            && m.getParameterTypes().isEmpty();
    }

    static Match findUnique(List<? extends ClassDef> classes) {
        List<Match> matches = new ArrayList<>();
        for (ClassDef c : classes) {
            if (!APPLICATION.equals(c.getType())) continue;
            for (Method m : c.getMethods()) {
                if (!"onCreate".equals(m.getName()) || !"V".equals(m.getReturnType())
                    || !m.getParameterTypes().isEmpty()) continue;
                List<Instruction> ins = instructions(m);
                if (ins.isEmpty() || !callsSuperOnCreate(ins.get(0))) continue;
                if (ins.stream().noneMatch(i -> string(i, MESSAGE))
                    || ins.stream().noneMatch(i -> string(i, "SHA-256"))) continue;
                // The verifier ends with: new-instance SecurityException; const-string MESSAGE;
                // invoke-direct <init>(String); throw. That throw is the only failure exit.
                int throwIndex = -1;
                for (int n = 3; n < ins.size(); n++) {
                    if (!securityExceptionThrow(ins, n)) continue;
                    if (throwIndex != -1) throw unsupported("Multiple SecurityException throws in the verifier");
                    throwIndex = n;
                }
                if (throwIndex == -1) continue;
                List<Integer> gates = gates(ins);
                if (gates == null) continue;
                matches.add(new Match(m, throwIndex, gates));
            }
        }
        if (matches.size() != 1) throw unsupported("Expected exactly one signature verifier; found " + matches.size());
        return matches.get(0);
    }

    /** True when ins[n] throws the SecurityException built by the three instructions before it. */
    static boolean securityExceptionThrow(List<Instruction> ins, int n) {
        if (n < 3 || ins.get(n).getOpcode() != Opcode.THROW
            || ins.get(n - 1).getOpcode() != Opcode.INVOKE_DIRECT
            || !string(ins.get(n - 2), MESSAGE)
            || ins.get(n - 3).getOpcode() != Opcode.NEW_INSTANCE
            || !type(ins.get(n - 3), "Ljava/lang/SecurityException;")) return false;
        return ((OneRegisterInstruction) ins.get(n)).getRegisterA()
            == ((OneRegisterInstruction) ins.get(n - 3)).getRegisterA();
    }

    /** True when ins[n] is {@code if-eqz} on the result of the boolean static call before it. */
    static boolean testsStaticResult(List<Instruction> ins, int n) {
        if (n < 2 || ins.get(n).getOpcode() != Opcode.IF_EQZ
            || ins.get(n - 1).getOpcode() != Opcode.MOVE_RESULT
            || ins.get(n - 2).getOpcode() != Opcode.INVOKE_STATIC) return false;
        Object r = ((ReferenceInstruction) ins.get(n - 2)).getReference();
        return r instanceof MethodReference && "Z".equals(((MethodReference) r).getReturnType())
            && ((OneRegisterInstruction) ins.get(n)).getRegisterA()
                == ((OneRegisterInstruction) ins.get(n - 1)).getRegisterA();
    }

    static boolean comparesDigests(Instruction i) {
        if (i.getOpcode() != Opcode.INVOKE_STATIC) return false;
        Object r = ((ReferenceInstruction) i).getReference();
        return r instanceof MethodReference
            && "Ljava/security/MessageDigest;".equals(((MethodReference) r).getDefiningClass())
            && "isEqual".equals(((MethodReference) r).getName());
    }

    /**
     * Classify the layout by the digest comparison's branch. A forward branch is the terminal
     * check (no gates). A backward branch loops to the next certificate, so initialization
     * follows the success path and both such branches are returned. Null when unrecognized,
     * which includes an already patched method.
     */
    static List<Integer> gates(List<Instruction> ins) {
        int digest = -1;
        List<Integer> loops = new ArrayList<>();
        List<Integer> targets = new ArrayList<>();
        int address = 0;
        for (int n = 0; n < ins.size(); n++) {
            if (testsStaticResult(ins, n)) {
                if (comparesDigests(ins.get(n - 2))) {
                    if (digest != -1) return null;
                    digest = n;
                }
                int offset = ((OffsetInstruction) ins.get(n)).getCodeOffset();
                if (offset < 0) {
                    loops.add(n);
                    targets.add(address + offset);
                }
            }
            address += ins.get(n).getCodeUnits();
        }
        if (digest == -1) return null;
        if (((OffsetInstruction) ins.get(digest)).getCodeOffset() > 0) return List.of();
        return loops.size() == 2 && targets.get(0).equals(targets.get(1)) ? loops : null;
    }

    static void apply(MutableMethod target, Match match) {
        if (!match.gates.isEmpty()) {
            // Backwards, so the second nop does not shift the earlier index.
            for (int n = match.gates.size() - 1; n >= 0; n--) {
                int gate = match.gates.get(n);
                if (instructions(target).get(gate).getOpcode() != Opcode.IF_EQZ)
                    throw unsupported("Signature verifier changed before patch execution");
                // Two one-unit nops keep every address of the two-unit branch.
                target.getImplementation().replaceInstruction(gate, new BuilderInstruction10x(Opcode.NOP));
                target.getImplementation().addInstruction(gate + 1, new BuilderInstruction10x(Opcode.NOP));
            }
            return;
        }
        Instruction thrown = instructions(target).get(match.throwIndex);
        if (thrown.getOpcode() != Opcode.THROW)
            throw unsupported("Signature verifier changed before patch execution");
        // Equal-width (one code unit) replacement: a failed verification returns cleanly
        // instead of throwing SecurityException. Every other instruction is preserved.
        target.getImplementation().replaceInstruction(match.throwIndex,
            new BuilderInstruction10x(Opcode.RETURN_VOID));
    }
}
