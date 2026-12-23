import app.morphe.patcher.patch.PatchBundleSignature;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

/** Synthetic test inputs only. No project identity or environment key is used. */
class TestSignature {
    public static void main(String[] args) throws Exception {
        var file = Path.of(args[0]).toFile();
        var signature = PatchBundleSignature.INSTANCE;
        var fixture = Base64.getEncoder().encodeToString(new byte[32]);
        String publicKey = signature.sign(file, fixture);
        if (!publicKey.equals(signature.verify(file))) throw new AssertionError("Bad round trip");
        Files.writeString(Path.of(args[1]), publicKey);
    }
}
