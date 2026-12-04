import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.Reference;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;
import com.android.tools.smali.dexlib2.util.ReferenceUtil;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Read-only DEX references relevant to split installation and native loading. */
public final class ApkInstallationSites {
    private static String category(Reference reference) {
        if (reference instanceof FieldReference field) {
            if (Set.of("Landroid/content/pm/ApplicationInfo;", "Landroid/content/pm/PackageInfo;").contains(field.getDefiningClass())) {
                if (Set.of("splitSourceDirs", "splitPublicSourceDirs", "splitNames").contains(field.getName())) return "split_topology_field";
                if (Set.of("sourceDir", "publicSourceDir", "nativeLibraryDir").contains(field.getName())) return "apk_or_native_path_field";
            }
        } else if (reference instanceof MethodReference method) {
            if (Set.of("getSplitNames", "createContextForSplit").contains(method.getName())) return "split_topology_method";
            if (Set.of("Ljava/lang/System;", "Ljava/lang/Runtime;").contains(method.getDefiningClass())
                    && Set.of("load", "loadLibrary", "load0", "loadLibrary0").contains(method.getName())) return "native_load";
            if (method.getDefiningClass().equals("Landroid/webkit/WebView;")
                    && Set.of("<init>", "getCurrentWebViewPackage").contains(method.getName())) return "webview_init_or_package";
            if (method.getDefiningClass().equals("Landroid/webkit/CookieManager;") && method.getName().equals("getInstance")) return "webview_cookie_init";
        } else if (reference instanceof StringReference string) {
            if (Set.of("splitSourceDirs", "splitPublicSourceDirs", "splitNames", "getSplitNames", "createContextForSplit",
                    "android.webkit.WebViewFactory").contains(string.getString())) return "reflection_name";
        }
        return null;
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 1 || args.length > 2 || (args.length == 2 && !args[1].equals("--private-details"))) {
            throw new IllegalArgumentException("APK [--private-details]");
        }
        boolean details = args.length == 2;
        ApkMethodDiff.each(args[0], (type, method) -> {
            var implementation = method.getImplementation();
            if (implementation == null) return;
            List<String> hits = new ArrayList<>();
            int index = 0;
            for (var instruction : implementation.getInstructions()) {
                if (instruction instanceof ReferenceInstruction ref) {
                    String category = category(ref.getReference());
                    if (category != null) hits.add("{\"index\":" + index + ",\"category\":" + ApkMethodDiff.q(category)
                            + ",\"reference\":" + ApkMethodDiff.q(ReferenceUtil.getReferenceString(ref.getReference())) + "}");
                }
                index++;
            }
            if (!hits.isEmpty()) {
                String canonical = ApkMethodDiff.canonical(method);
                String digest;
                try {
                    digest = java.util.HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(canonical.getBytes(StandardCharsets.UTF_8)));
                } catch (Exception exception) { throw new RuntimeException(exception); }
                System.out.println("{\"method\":" + ApkMethodDiff.q(ApkMethodDiff.desc(method))
                        + ",\"canonical_sha256\":" + ApkMethodDiff.q(digest) + ",\"hits\":[" + String.join(",", hits) + "]"
                        + (details ? ",\"canonical\":" + ApkMethodDiff.q(canonical) : "") + "}");
            }
        });
    }
}
