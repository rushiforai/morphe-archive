import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import java.io.BufferedInputStream;
import java.util.*;
import java.util.zip.ZipFile;

/** Check the applied DEX hook and its placement immediately before the native warning. */
public final class VerifyDeviceInfoWarning {
    public static void main(String[] args) throws Exception {
        String version = args[0];
        int warning = switch (version) {
            case "191" -> 0x7f120195;
            case "226" -> 0x7f100164;
            case "242" -> 0x7f10016a;
            default -> throw new IllegalArgumentException("version");
        };
        int hooks = 0;
        try (ZipFile zip = new ZipFile(args[1])) {
            for (var entry : Collections.list(zip.entries())) {
                if (!entry.getName().matches("classes[0-9]*[.]dex")) continue;
                try (var in = new BufferedInputStream(zip.getInputStream(entry))) {
                    for (var type : DexBackedDexFile.fromInputStream(Opcodes.getDefault(), in).getClasses()) {
                        if (type.getType().startsWith("Lapp/morphe/extension/")) continue;
                        for (var method : type.getMethods()) {
                            if (!method.getReturnType().equals("Z") || method.getImplementation() == null) continue;
                            var code = new ArrayList<Instruction>();
                            method.getImplementation().getInstructions().forEach(code::add);
                            for (int i = 0; i + 4 < code.size(); i++) {
                                if (!(code.get(i) instanceof ReferenceInstruction ref)
                                        || !(ref.getReference() instanceof MethodReference call)
                                        || !call.getDefiningClass().equals("Lapp/morphe/extension/chmate/Haiagaru;")
                                        || !call.getName().equals("hideDeviceInfoOnlyWarning")) continue;
                                if (code.get(i + 1).getOpcode() != Opcode.MOVE_RESULT
                                        || code.get(i + 2).getOpcode() != Opcode.IF_EQZ)
                                    throw new AssertionError("warning condition missing");
                                boolean found = false;
                                for (int j = i + 3; j < Math.min(i + 12, code.size()); j++)
                                    if (code.get(j) instanceof NarrowLiteralInstruction literal
                                            && literal.getNarrowLiteral() == warning) found = true;
                                if (!found) throw new AssertionError("native warning not adjacent");
                                if (!version.equals("242") && (code.get(i + 3).getOpcode() != Opcode.CONST_4
                                        || ((NarrowLiteralInstruction) code.get(i + 3)).getNarrowLiteral() != 1
                                        || code.get(i + 4).getOpcode() != Opcode.RETURN))
                                    throw new AssertionError("legacy warning bypass does not return true");
                                hooks++;
                            }
                        }
                    }
                }
            }
        }
        if (hooks != 1) throw new AssertionError("expected one native warning hook, got " + hooks);
        System.out.println("PASS " + version + " native warning hook");
    }
}
