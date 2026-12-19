// Run in Java source-file mode with Morphe Desktop on the classpath.
import com.android.apksig.ApkVerifier;
import com.android.tools.smali.dexlib2.DexFileFactory;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import java.io.File;
import java.util.*;

class Verify {
    static final String APP = "Lde/ozerov/fully/";
    static final String STATUS = "Lz62;->a0:Z";
    static final List<String> LOCAL = List.of(
        "Lsi;->w", "Lh81;->E", "Ll24;->E", APP + "PinInputActivity;->onCreate",
        APP + "FullyActivity;->onCreate", "Lmy2;->isLicensed", "Lcl2;->c", "Lz3;->F"
    );
    static final List<String> REPORTS = List.of("Lcl2;->d", "Lcl2;->r", "Lju2;->c");
    static final String SHARED = APP + "FullyActivity;->C";
    static final String CLOUD = APP + "CloudService;->b";
    static final String STARTUP = APP + "MyApplication;->onCreate";
    static final String WEB = "Lx25;->a";
    final Map<String, List<Instruction>> methods = new HashMap<>();

    static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }

    Verify(String path) throws Exception {
        File apk = new File(path);
        var result = new ApkVerifier.Builder(apk).build().verify();
        check(result.isVerified(), path + " signature failed " + result.getAllErrors());
        var dex = DexFileFactory.loadDexContainer(apk, null);
        var wanted = new HashSet<>(List.of(SHARED, CLOUD, STARTUP, WEB));
        wanted.addAll(LOCAL);
        wanted.addAll(REPORTS);
        for (String entry : dex.getDexEntryNames()) {
            for (var cls : dex.getEntry(entry).getDexFile().getClasses()) {
                for (var method : cls.getMethods()) {
                    String key = cls.getType() + "->" + method.getName();
                    if (!wanted.contains(key)) continue;
                    var code = new ArrayList<Instruction>();
                    method.getImplementation().getInstructions().forEach(code::add);
                    check(methods.put(key, code) == null, "Duplicate " + key);
                }
            }
        }
        check(methods.keySet().equals(wanted), path + " missing a target method");
        System.out.println("Verified signature and located target methods in " + path);
    }

    static int index(List<Instruction> code, String ref) {
        for (int i = 0; i < code.size(); i++) {
            if (code.get(i) instanceof ReferenceInstruction r && r.getReference().toString().contains(ref)) return i;
        }
        throw new AssertionError("Missing reference " + ref);
    }

    static int reg(Instruction i) {
        return ((OneRegisterInstruction) i).getRegisterA();
    }

    static int value(Instruction i) {
        return ((NarrowLiteralInstruction) i).getNarrowLiteral();
    }

    void compare(Verify original, boolean extras) {
        for (String key : LOCAL) {
            var before = original.methods.get(key);
            int i = index(before, STATUS);
            var replacement = methods.get(key).get(i);
            check(reg(replacement) == reg(before.get(i)) && value(replacement) == 1, key);
        }
        for (String key : REPORTS) {
            var code = methods.get(key);
            int i = index(code, "isLicensed");
            var put = (FiveRegisterInstruction) code.get(i + 2);
            check(index(code, "FullyActivity;->C()") == i - 2 && value(code.get(i + 1)) == 1 &&
                put.getRegisterC() == reg(code.get(i - 1)) && put.getRegisterD() == reg(code.get(i)) &&
                put.getRegisterE() == reg(code.get(i + 1)) &&
                ((ReferenceInstruction) put).getReference().toString().contains("->putBoolean("), key);
        }
        for (String key : List.of(SHARED, CLOUD)) {
            check(index(methods.get(key), STATUS) == index(original.methods.get(key), STATUS), key);
        }

        var startup = methods.get(STARTUP);
        int url = index(startup, "crashReportUrl") + 3;
        var load = startup.get(url);
        check(reg(load) == reg(startup.get(url + 1)), "Crash URL branch register");
        check(extras ? value(load) == 0 : load.getOpcode() == original.methods.get(STARTUP).get(url).getOpcode(),
            "Crash reporting");
        var web = methods.get(WEB);
        for (String setter : List.of("setAllowUniversalAccessFromFileURLs", "setAllowFileAccessFromFileURLs",
                                      "setAcceptThirdPartyCookies", "setMediaPlaybackRequiresUserGesture")) {
            int i = index(web, "->" + setter + "(");
            var call = (FiveRegisterInstruction) web.get(i);
            int flag = call.getRegisterCount() == 3 ? call.getRegisterE() : call.getRegisterD();
            var old = (FiveRegisterInstruction) original.methods.get(WEB).get(i);
            int expected = old.getRegisterCount() == 3 ? old.getRegisterE() : old.getRegisterD();
            if (extras) {
                boolean gesture = setter.equals("setMediaPlaybackRequiresUserGesture");
                var constant = web.get(index(web, gesture ? "touchInteraction" : "enablePostIntercept") + 1);
                check(value(constant) == (gesture ? 1 : 0), setter + " constant");
                expected = reg(constant);
            }
            check(flag == expected, setter);
        }
    }

    public static void main(String[] args) throws Exception {
        var original = new Verify(args[0]);
        new Verify(args[1]).compare(original, false);
        new Verify(args[2]).compare(original, true);
        System.out.println("Local PLUS, shared/cloud reads and optional patches verified.");
    }
}
