import com.android.tools.smali.dexlib2.DexFileFactory;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c;
import com.android.tools.smali.dexlib2.iface.reference.*;
import java.io.File;
import java.util.*;

/** Compare decoded SettingsManager constructor calls in the input and rewritten APK. */
public class QuietOutputCheck {
    static final Set<String> TARGETS = Set.of("enable_trending_searches", "rewards_notifications", "esim_notifications");
    static Map<String, List<Integer>> read(String path) throws Exception {
        var result = new TreeMap<String,List<Integer>>();
        var dex = DexFileFactory.loadDexContainer(new File(path), Opcodes.getDefault());
        for (String name : dex.getDexEntryNames()) {
            for (var cls : dex.getEntry(name).getDexFile().getClasses()) {
                if (!cls.getType().equals("Lcom/opera/android/settings/SettingsManager;")) continue;
                for (var m : cls.getMethods()) {
                    if (!m.getName().equals("<init>") || m.getImplementation() == null) continue;
                    Map<Integer, Integer> literals = new HashMap<>();
                    Instruction last = null;
                    for (Instruction op : m.getImplementation().getInstructions()) {
                        if (op.getOpcode().setsRegister()) {
                            int dst = ((OneRegisterInstruction)op).getRegisterA();
                            literals.remove(dst);
                            if (op.getOpcode().setsWideRegister()) literals.remove(dst + 1);
                            if (op.getOpcode() == Opcode.CONST_4) literals.put(dst, ((NarrowLiteralInstruction)op).getNarrowLiteral());
                        }
                        if (last instanceof OneRegisterInstruction && last instanceof ReferenceInstruction ref && ref.getReference() instanceof StringReference key
                            && op instanceof Instruction35c call && call.getReference() instanceof MethodReference method
                            && method.getDefiningClass().equals("Landroid/os/BaseBundle;") && method.getName().equals("putInt")
                            && call.getRegisterCount() == 3 && call.getRegisterD() == ((OneRegisterInstruction)last).getRegisterA()) {
                            result.computeIfAbsent(key.getString(), k -> new ArrayList<>()).add(literals.get(call.getRegisterE()));
                        }
                        last = op;
                    }
                }
            }
        }
        return result;
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 2 || args.length > 3) throw new IllegalArgumentException("ORIGINAL OUTPUT [quiet|promo|both|privacy|all]");
        String mode = args.length == 3 ? args[2] : "quiet";
        if (!Set.of("quiet", "promo", "both", "privacy", "all").contains(mode)) throw new IllegalArgumentException(mode);
        Set<String> expected = new TreeSet<>();
        if (Set.of("quiet", "both", "all").contains(mode)) expected.addAll(TARGETS);
        if (Set.of("promo", "both", "all").contains(mode)) expected.addAll(Set.of(
            "vpn_pro_in_app_notification",
            "wallpaper_in_app_notification",
            "feedback_in_app_notification",
            "product_and_service_in_app_notification",
            "feature_tips_notification",
            "enable_product_suggestion"));
        if (mode.equals("privacy") || mode.equals("all")) expected.addAll(Set.of(
            "ga_usage_statistics", "enable_suggestion_provider_clipboard",
            "enable_suggestion_provider_recommendations", "enable_suggested_speed_dials"));
        var original = read(args[0]);
        var patched = read(args[1]);
        if (mode.equals("all")) {
            expected.addAll(Set.of("live_scores_enabled", "live_scores_odds_enabled", "enable_rewards"));
            if (!List.of(0).equals(original.remove("ad_blocking")) || !List.of(1).equals(patched.remove("ad_blocking")) ||
                !Collections.singletonList(null).equals(original.remove("enable_newsfeed")) || !List.of(0).equals(patched.remove("enable_newsfeed")))
                throw new IllegalStateException("Unexpected ad blocking or news default");
        }
        for (String key : expected) {
            if (!List.of(1).equals(original.remove(key)) || !List.of(0).equals(patched.remove(key)))
                throw new IllegalStateException("Expected just one 1 to 0 change for " + key);
        }
        if (!original.equals(patched) || original.isEmpty()) throw new IllegalStateException("Other defaults changed or missing");
        System.out.println("DEX READBACK PASS: " + expected.size() + " switched off, " + original.size() + " other adjacent putInt keys matched");
    }
}
