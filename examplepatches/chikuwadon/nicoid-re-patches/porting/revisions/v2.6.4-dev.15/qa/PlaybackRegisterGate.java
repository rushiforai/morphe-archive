import com.android.tools.smali.dexlib2.analysis.*;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import java.util.*;
import java.util.zip.ZipFile;

/** Analyze real DEX register state at each Watch session guard. JVM translation alone
 * is not sufficient: it can preserve a reference in a separate typed JVM local. */
public final class PlaybackRegisterGate {
    static final String OWNER = "Le/e/a/PlaybackRequest217;";
    static final String SESSION = "Le/e/a/SessionCookies194;";
    static void require(boolean valid, String message) {
        if (!valid) throw new IllegalStateException(message);
    }
    public static void main(String[] args) throws Exception {
        require(args.length == 1, "usage: PlaybackRegisterGate mpp-or-apk");
        List<ClassProvider> providers = new ArrayList<>();
        Method target = null;
        try (var zip = new ZipFile(args[0])) {
            boolean mpp = zip.getEntry("nicoid/helpers.mpe") != null;
            for (var entry : Collections.list(zip.entries())) {
                if (!(mpp ? entry.getName().equals("nicoid/helpers.mpe") : entry.getName().matches("classes[0-9]*\\.dex"))) continue;
                var dex = new DexBackedDexFile(null, zip.getInputStream(entry).readAllBytes());
                providers.add(new DexClassProvider(dex));
                for (var cls : dex.getClasses()) if (cls.getType().equals(OWNER)) {
                    for (var method : cls.getMethods()) if (method.getName().equals("request") && method.getParameterTypes().size() == 4) {
                        require(target == null, "duplicate PlaybackRequest217.request"); target = method;
                    }
                }
            }
        }
        require(target != null, "missing request");
        var analyzer = new MethodAnalyzer(new ClassPath(providers), target, null, false);
        require(analyzer.getAnalysisException() == null, "register analysis failed: " + analyzer.getAnalysisException());
        int guards = 0, failures = 0;
        for (var ins : analyzer.getAnalyzedInstructions()) {
            if (!(ins.getInstruction() instanceof ReferenceInstruction ref) || !(ref.getReference() instanceof MethodReference m) || !SESSION.equals(m.getDefiningClass()) || !m.getName().equals("watchStatus314")) continue;
            require(ins.getInstruction() instanceof FiveRegisterInstruction, "unexpected Watch guard encoding");
            var r = (FiveRegisterInstruction) ins.getInstruction();
            require(r.getRegisterCount() == 5, "invalid Watch guard argument count");
            var lo = ins.getPreInstructionRegisterType(r.getRegisterC());
            var hi = ins.getPreInstructionRegisterType(r.getRegisterD());
            var status = ins.getPreInstructionRegisterType(r.getRegisterE());
            var header = ins.getPreInstructionRegisterType(r.getRegisterF());
            var url = ins.getPreInstructionRegisterType(r.getRegisterG());
            boolean valid = lo.category == RegisterType.LONG_LO && hi.category == RegisterType.LONG_HI
                && status.category >= RegisterType.ONE && status.category <= RegisterType.INTEGER
                && header.category == RegisterType.REFERENCE && "Ljava/lang/String;".equals(header.type.getType())
                && url.category == RegisterType.REFERENCE && "Ljava/net/URL;".equals(url.type.getType());
            System.out.printf("Watch guard @0x%x v%d=%s, header=%s epoch=(%s,%s) status=%s %s%n", analyzer.getInstructionAddress(ins),r.getRegisterG(),url,header,lo,hi,status, valid?"PASS":"FAIL");
            ++guards; if (!valid) ++failures;
        }
        require(guards == 3, "Watch guard scope: " + guards);
        require(failures == 0, "invalid DEX register state at " + failures + " Watch guard(s)");
        System.out.println("PASS: actual DEX register flow at all three Watch guards");
    }
}
