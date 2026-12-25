import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipFile;

/** Locate candidate voice language coroutines before registering a new Google build. */
public final class FindVoiceLanguages {
    private static final String STORE =
            "Lcom/google/android/apps/search/assistant/surfaces/voice/robin/common/locale/storage/";
    private static final String PAIR = STORE + "RobinLocales;";
    private static final String LOCALE = STORE + "RobinLocale;";

    public static void main(String[] args) throws Exception {
        if (args.length == 0) throw new IllegalArgumentException("Provide original Google APKs");
        for (String apk : args) {
            List<String> matches = new ArrayList<>();
            try (var zip = new ZipFile(apk)) {
                for (var entry : zip.stream().filter(e -> e.getName().matches("classes[0-9]*\\.dex")).toList()) {
                    DexBackedDexFile dex;
                    try (var in = new java.io.BufferedInputStream(zip.getInputStream(entry))) {
                        dex = DexBackedDexFile.fromInputStream(Opcodes.getDefault(), in);
                    }
                    if (!dex.getTypeSection().contains(PAIR)) continue;
                    for (var owner : dex.getClasses()) for (var method : owner.getMethods()) {
                        if (!method.getName().equals("invokeSuspend")
                                || !method.getParameterTypes().equals(List.of("Ljava/lang/Object;"))
                                || !method.getReturnType().equals("Ljava/lang/Object;")) continue;
                        var body = method.getImplementation();
                        if (body == null) continue;
                        boolean primary = false, secondary = false;
                        int returns = 0;
                        for (var instruction : body.getInstructions()) {
                            if (instruction.getOpcode() == Opcode.RETURN_OBJECT) returns++;
                            if (instruction.getOpcode() != Opcode.IGET_OBJECT
                                    || !(instruction instanceof ReferenceInstruction ref)
                                    || !(ref.getReference() instanceof FieldReference field)
                                    || !PAIR.equals(field.getDefiningClass()) || !LOCALE.equals(field.getType())) continue;
                            primary |= "a".equals(field.getName());
                            secondary |= "b".equals(field.getName());
                        }
                        if (primary && secondary && returns == 1) matches.add(owner.getType());
                    }
                }
            }
            if (matches.size() != 1) throw new IllegalStateException(apk + " candidates " + matches);
            System.out.println(apk + "\t" + matches.get(0));
        }
    }
}
