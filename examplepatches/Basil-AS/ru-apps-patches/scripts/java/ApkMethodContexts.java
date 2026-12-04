import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.util.ReferenceUtil;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

/** Read-only exact method definitions/direct callers. Detailed output is private. */
public final class ApkMethodContexts {
    public static void main(String[] args) throws Exception {
        if (args.length < 2) throw new IllegalArgumentException("APK METHOD_DESCRIPTOR... [--private-details]");
        var targets = new HashSet<>(Arrays.asList(args).subList(1, args.length));
        boolean details = targets.remove("--private-details");
        if (targets.isEmpty()) throw new IllegalArgumentException("At least one exact method descriptor is required");
        ApkMethodDiff.each(args[0], (type, method) -> {
            var implementation = method.getImplementation();
            if (implementation == null) return;
            String descriptor = ApkMethodDiff.desc(method);
            List<String> hits = new ArrayList<>();
            int index = 0;
            for (var instruction : implementation.getInstructions()) {
                if (instruction instanceof ReferenceInstruction ref && ref.getReference() instanceof MethodReference) {
                    String called = ReferenceUtil.getReferenceString(ref.getReference());
                    if (targets.contains(called)) hits.add("{\"index\":" + index + ",\"method\":" + ApkMethodDiff.q(called) + "}");
                }
                index++;
            }
            if (targets.contains(descriptor) || !hits.isEmpty()) {
                String canonical = ApkMethodDiff.canonical(method);
                String digest;
                try {
                    digest = java.util.HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(canonical.getBytes(StandardCharsets.UTF_8)));
                } catch (Exception exception) { throw new RuntimeException(exception); }
                System.out.println("{\"method\":" + ApkMethodDiff.q(descriptor) + ",\"target_definition\":" + targets.contains(descriptor)
                        + ",\"canonical_sha256\":" + ApkMethodDiff.q(digest) + ",\"calls\":[" + String.join(",", hits) + "]"
                        + (details ? ",\"canonical\":" + ApkMethodDiff.q(canonical) : "") + "}");
            }
        });
    }
}
