import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import java.io.BufferedInputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.zip.ZipFile;

/** Verify the read timeout is applied to the native chain in each supported version. */
public final class VerifyBakusaiReadTimeoutHooks {
    static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
    public static void main(String[] args) throws Exception {
        String chain = switch (args[0]) {
            case "191" -> "Lo/putShortArray;";
            case "226" -> "Lo/MediationNativeListener;";
            case "242" -> "Lo/zzcya;";
            default -> throw new IllegalArgumentException("version");
        };
        String request = switch (args[0]) {
            case "191" -> "Lo/r8lambda17vlhACr7B0IDgCdn1Q67LKhir8;";
            case "226" -> "Lo/zzdA;";
            default -> "Lo/zzcvq;";
        };
        String url = args[0].equals("191") ? "f" : args[0].equals("226") ? "b" : "c";
        String timeout = args[0].equals("191") ? "a" : args[0].equals("226") ? "e" : "c";
        int matches = 0;
        try (var zip = new ZipFile(args[1])) {
            for (var entry : Collections.list(zip.entries())) if (entry.getName().matches("classes[0-9]*\\.dex"))
                try (var in = new BufferedInputStream(zip.getInputStream(entry))) {
                    for (var cls : DexBackedDexFile.fromInputStream(Opcodes.getDefault(), in).getClasses())
                        if (cls.getType().equals(chain)) for (var method : cls.getMethods()) {
                            if (!method.getName().equals("<init>") || method.getImplementation() == null ||
                                method.getParameterTypes().size() != 8 ||
                                !method.getParameterTypes().get(4).toString().equals(request)) continue;
                            var code = new ArrayList<Instruction>();
                            method.getImplementation().getInstructions().forEach(code::add);
                            for (int i = 2; i + 2 < code.size(); i++) {
                                if (!(code.get(i) instanceof ReferenceInstruction ref) ||
                                    !(ref.getReference() instanceof MethodReference target) ||
                                    !target.getDefiningClass().equals("Lapp/morphe/extension/chmate/SiteBoardGateway;") ||
                                    !target.getName().equals("bakusaiReadTimeout")) continue;
                                matches++;
                                check(method.getImplementation().getRegisterCount() == 10, "constructor registers");
                                var read = (TwoRegisterInstruction) code.get(i-1);
                                var field = (FieldReference) ((ReferenceInstruction) code.get(i-1)).getReference();
                                check(code.get(i-1).getOpcode() == Opcode.IGET_OBJECT && read.getRegisterA() == 0 &&
                                    read.getRegisterB() == 6 && field.getDefiningClass().equals(request) &&
                                    field.getName().equals(url), "native request URL");
                                var invoke = (FiveRegisterInstruction) code.get(i);
                                check(invoke.getRegisterCount() == 2 && invoke.getRegisterC() == 0 &&
                                    invoke.getRegisterD() == 8, "original read timeout argument");
                                check(code.get(i+1).getOpcode() == Opcode.MOVE_RESULT &&
                                    ((OneRegisterInstruction) code.get(i+1)).getRegisterA() == 8, "timeout result");
                                var store = (TwoRegisterInstruction) code.get(i+2);
                                var stored = (FieldReference) ((ReferenceInstruction) code.get(i+2)).getReference();
                                check(code.get(i+2).getOpcode() == Opcode.IPUT && store.getRegisterA() == 8 &&
                                    store.getRegisterB() == 1 && stored.getDefiningClass().equals(chain) &&
                                    stored.getName().equals(timeout), "native read timeout field");
                            }
                        }
                }
        }
        check(matches == 1, "expected exactly one hook: " + matches);
        System.out.println("PASS " + args[0] + " Bakusai read timeout");
    }
}
