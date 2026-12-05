// SPDX-License-Identifier: AGPL-3.0-or-later
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import org.bouncycastle.jce.provider.BouncyCastleProvider;

/** Write the empty-password BKS entry used by existing checkouts. */
class LegacyTestKeystore {
    public static void main(String[] args) throws Exception {
        var password = args[2].toCharArray();
        var source = KeyStore.getInstance(Path.of(args[0]).toFile(), password);
        var empty = new char[0];
        var legacy = KeyStore.getInstance("BKS", new BouncyCastleProvider());
        legacy.load(null, empty);
        legacy.setKeyEntry("ReVanced Key", source.getKey(args[3], password), empty, source.getCertificateChain(args[3]));
        try (var output = Files.newOutputStream(Path.of(args[1]))) {
            legacy.store(output, empty);
        }
    }
}
