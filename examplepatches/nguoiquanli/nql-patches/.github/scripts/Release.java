import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.security.Security;
import java.security.interfaces.EdECPrivateKey;
import java.security.interfaces.EdECPublicKey;
import java.util.Base64;

class Release {
    static String secret(String name) {
        String value = System.getenv(name);
        if (value == null || value.isEmpty()) throw new IllegalArgumentException("Missing " + name);
        return value;
    }

    public static void main(String[] args) throws Exception {
        Security.setProperty("keystore.type.compat", "false");
        var store = KeyStore.getInstance("PKCS12");
        char[] password = secret("KEYSTORE_PASSWORD").toCharArray();
        byte[] bytes = Base64.getDecoder().decode(secret("KEYSTORE_B64").replaceAll("\\s", ""));
        store.load(new ByteArrayInputStream(bytes), password);
        String alias = secret("KEYSTORE_ALIAS");
        if (!store.isKeyEntry(alias)) throw new IllegalArgumentException("Missing private key entry");
        var key = store.getKey(alias, password);
        if (!(key instanceof EdECPrivateKey ed) || !ed.getParams().getName().equals("Ed25519")) {
            throw new IllegalArgumentException("Morphe requires Ed25519, found " + key.getAlgorithm());
        }

        // Encode the certificate's point in the raw Ed25519 format used by Morphe.
        var point = ((EdECPublicKey) store.getCertificate(alias).getPublicKey()).getPoint();
        byte[] raw = new byte[32];
        for (int i = 0; i < raw.length; i++) raw[i] = point.getY().shiftRight(i * 8).byteValue();
        if (point.isXOdd()) raw[31] |= (byte) 0x80;
        var encoder = Base64.getEncoder();
        Files.writeString(Path.of("morphe-signing.pub"), encoder.encodeToString(raw) + "\n");

        String seed = encoder.encodeToString(ed.getBytes().orElseThrow());
        System.out.println("::add-mask::" + seed);
        var release = new ProcessBuilder("./gradlew", ":patches:generatePatchesList", ":patches:buildAndroid", "--no-daemon").inheritIO();
        release.environment().keySet().removeIf(name -> name.startsWith("KEYSTORE_"));
        // Internal input of software.morphe.patches, never a repository secret.
        release.environment().put("MORPHE_SIGNING_KEY", seed);
        System.exit(release.start().waitFor());
    }
}
