import app.morphe.patcher.apk.ApkMerger;
import com.android.apksig.ApkSigner;
import com.android.apksig.ApkVerifier;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Local/CI APK inspection. The keystore password is read from a private file, never printed. */
public final class ApkInspection {
    private static String hex(byte[] value) {
        StringBuilder out = new StringBuilder();
        for (byte b : value) out.append(String.format("%02x", b & 255));
        return out.toString();
    }
    private static String json(Object value) {
        if (value == null) return "null";
        if (value instanceof Boolean || value instanceof Number) return value.toString();
        if (value instanceof Map<?, ?>) {
            List<String> entries = new ArrayList<>();
            for (Map.Entry<?, ?> e : ((Map<?, ?>) value).entrySet()) entries.add(json(e.getKey().toString()) + ":" + json(e.getValue()));
            return "{" + String.join(",", entries) + "}";
        }
        if (value instanceof Iterable<?>) {
            List<String> entries = new ArrayList<>();
            for (Object e : (Iterable<?>) value) entries.add(json(e));
            return "[" + String.join(",", entries) + "]";
        }
        StringBuilder out = new StringBuilder("\"");
        for (char c : value.toString().toCharArray()) {
            if (c == '\\' || c == '"') out.append('\\').append(c);
            else if (c < 32) out.append(String.format("\\u%04x", (int) c));
            else out.append(c);
        }
        return out.append('"').toString();
    }
    private static boolean verify(File apk) throws Exception {
        ApkVerifier.Result result = new ApkVerifier.Builder(apk).build().verify();
        Map<String, Object> output = new LinkedHashMap<>();
        output.put("file", apk.getName()); output.put("verified", result.isVerified());
        output.put("v1", result.isVerifiedUsingV1Scheme()); output.put("v2", result.isVerifiedUsingV2Scheme());
        output.put("v3", result.isVerifiedUsingV3Scheme()); output.put("v31", result.isVerifiedUsingV31Scheme());
        List<String> certs = new ArrayList<>();
        for (X509Certificate cert : result.getSignerCertificates()) certs.add(hex(MessageDigest.getInstance("SHA-256").digest(cert.getEncoded())));
        output.put("certificates", certs);
        List<String> errors = new ArrayList<>(), warnings = new ArrayList<>();
        for (Object error : result.getAllErrors()) errors.add(error.toString());
        for (Object warning : result.getWarnings()) warnings.add(warning.toString());
        output.put("errors", errors); output.put("warnings", warnings);
        System.out.println(json(output));
        return result.isVerified();
    }
    public static void main(String[] args) throws Exception {
        if (args.length < 2) throw new IllegalArgumentException("verify APK... | merge DIRECTORY OUTPUT [validate-resources] | sign INPUT OUTPUT KEYSTORE PASSWORD_FILE [ALIAS]");
        switch (args[0]) {
            case "verify": {
                boolean valid = true;
                for (int i = 1; i < args.length; i++) valid &= verify(new File(args[i]));
                if (!valid) System.exit(2);
                break;
            }
            case "merge": {
                if (args.length < 3 || args.length > 4) throw new IllegalArgumentException("merge DIRECTORY OUTPUT [validate-resources]");
                boolean validateResources = args.length == 4 && Boolean.parseBoolean(args[3]);
                new ApkMerger().merge(new File(args[1]), new File(args[2]), true, null, validateResources, null, null, step -> kotlin.Unit.INSTANCE);
                System.out.println(json(Map.of("merged", true, "file", new File(args[2]).getName(), "validate_resource_paths", validateResources)));
                break;
            }
            case "sign": {
                if (args.length < 5 || args.length > 6) throw new IllegalArgumentException("sign INPUT OUTPUT KEYSTORE PASSWORD_FILE [ALIAS]");
                char[] password = Files.readString(Path.of(args[4])).stripTrailing().toCharArray();
                try {
                    KeyStore store = KeyStore.getInstance("PKCS12");
                    try (var in = Files.newInputStream(Path.of(args[3]))) { store.load(in, password); }
                    String alias = args.length == 6 ? args[5] : "ru-apps-beta";
                    PrivateKey key = (PrivateKey) store.getKey(alias, password);
                    if (key == null) throw new IllegalArgumentException("Signing alias missing");
                    X509Certificate cert = (X509Certificate) store.getCertificate(alias);
                    var config = new ApkSigner.SignerConfig.Builder(alias, key, List.of(cert)).build();
                    new ApkSigner.Builder(List.of(config)).setInputApk(new File(args[1])).setOutputApk(new File(args[2]))
                        .setV1SigningEnabled(true).setV2SigningEnabled(true).setV3SigningEnabled(true).setV4SigningEnabled(false)
                        .setOtherSignersSignaturesPreserved(false).setAlignmentPreserved(false).setLibraryPageAlignmentBytes(16384)
                        .setCreatedBy("RU Apps Patches beta verification").build().sign();
                } finally { Arrays.fill(password, '\0'); }
                if (!verify(new File(args[2]))) System.exit(2);
                break;
            }
            default: throw new IllegalArgumentException("Unknown operation");
        }
    }
}
