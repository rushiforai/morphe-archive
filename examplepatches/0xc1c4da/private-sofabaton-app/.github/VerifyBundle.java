import app.morphe.patcher.patch.PatchBundleSignature;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashSet;
import java.util.Locale;
import java.util.jar.Manifest;
import java.util.zip.ZipFile;

/** Inspect, never load or execute, the candidate patches. Omit the key only in unsigned PR CI. */
class VerifyBundle {
    public static void main(String[] args) throws Exception {
        if (args.length != 1 && args.length != 2) {
            throw new IllegalArgumentException("expected bundle.mpp [morphe-signing.pub]");
        }
        File bundle = new File(args[0]);
        if (args.length == 2) {
            String key = Files.readString(Path.of(args[1])).strip();
            if (Base64.getDecoder().decode(key).length != 32 ||
                    !key.equals(PatchBundleSignature.INSTANCE.verify(bundle))) {
                throw new SecurityException("Invalid Morphe signature or unexpected signer");
            }
        }

        try (var zip = new ZipFile(bundle)) {
            var names = new HashSet<String>();
            for (var entry : zip.stream().toList()) {
                String name = entry.getName().toLowerCase(Locale.ROOT);
                if (!names.add(name) || name.startsWith("/") || name.contains("../") ||
                        name.contains("\\") || name.equals("androidmanifest.xml") ||
                        name.matches(".*\\.(apk|apks|aab|xapk|keystore|bks|jks|key|pem|p12|x2backup)")) {
                    throw new SecurityException("Unsafe bundle contents");
                }
            }
            var dex = zip.getEntry("classes.dex");
            if (dex == null || dex.getSize() < 112) throw new SecurityException("Missing Android DEX");
            try (var stream = zip.getInputStream(dex)) {
                var magic = new String(stream.readNBytes(8), java.nio.charset.StandardCharsets.US_ASCII);
                if (!magic.matches("dex\n[0-9]{3}\0")) throw new SecurityException("Invalid DEX header");
            }
            for (String name : new String[]{"LICENSE", "NOTICE"}) {
                var entry = zip.getEntry("META-INF/" + name);
                var original = Files.readAllBytes(Path.of(name));
                if (entry == null || entry.getSize() != original.length)
                    throw new SecurityException("Missing or stale " + name);
                try (var stream = zip.getInputStream(entry)) {
                    if (!Arrays.equals(original, stream.readNBytes(original.length + 1)))
                        throw new SecurityException("Stale " + name);
                }
            }
            try (var stream = zip.getInputStream(zip.getEntry("META-INF/MANIFEST.MF"))) {
                var attributes = new Manifest(stream).getMainAttributes();
                if (!"GNU General Public License v3.0".equals(attributes.getValue("License")))
                    throw new SecurityException("Wrong bundle license");
            }
        }
    }
}
