/**
 * Signs a Morphe patch bundle the way the manager verifies it: an Ed25519 signature
 * appended to the archive comment, over the whole archive.
 *
 * Mirrors app.morphe.patcher.patch.PatchBundleSignature, so the .mpp this repo builds
 * carries the same trust anchor the official bundles do.
 *
 * Usage: java -cp morphe-desktop-all.jar SignBundle.java <bundle.mpp> <private-key.pem>
 * Prints `public_key=<base64>` for the manifest that points at the bundle.
 */
import app.morphe.patcher.patch.PatchBundleSignature;

import java.io.File;
import java.nio.file.Files;
import java.util.Base64;

public class SignBundle {
    public static void main(String[] args) throws Exception {
        if (args.length != 2) {
            System.err.println("usage: SignBundle <bundle.mpp> <private-key.pem>");
            System.exit(2);
        }
        File bundle = new File(args[0]);
        String pem = Files.readString(new File(args[1]).toPath());
        // The key file holds the raw 32-byte seed in base64, options other than that
        // are the seed as hex.
        StringBuilder key = new StringBuilder();
        for (String line : pem.split("\n")) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("-----") || trimmed.startsWith("#")) continue;
            key.append(trimmed);
        }
        String b64 = key.toString();
        if (b64.length() == 64 && b64.matches("[0-9a-fA-F]+")) {
            byte[] raw = new byte[32];
            for (int i = 0; i < 32; i++) raw[i] = (byte) Integer.parseInt(b64.substring(i * 2, i * 2 + 2), 16);
            b64 = Base64.getEncoder().encodeToString(raw);
        }
        System.out.println("public_key=" + PatchBundleSignature.INSTANCE.sign(bundle, b64));
    }
}
