import app.morphe.patcher.patch.PatchBundleSignature;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.Signature;
import java.security.SignatureException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/** Sign the finished Morphe archive, including its native signature, with ML-DSA-87. */
public final class SignBundle {
  public static void main(String[] args) throws Exception {
    if (args.length != 2 || !(args[0].equals("sign") || args[0].equals("verify"))) {
      throw new IllegalArgumentException("Usage: SignBundle sign|verify bundle.mpp");
    }
    var file = Path.of(args[1]);
    var detached = Path.of(file + ".mldsa87");
    var nativeSigner = PatchBundleSignature.INSTANCE;
    var expected = Files.readString(Path.of("morphe-signing.pub")).trim();
    var decoder = Base64.getDecoder();
    var factory = KeyFactory.getInstance("ML-DSA-87");
    var signature = Signature.getInstance("ML-DSA-87");
    var publicKey =
        factory.generatePublic(
            new X509EncodedKeySpec(
                decoder.decode(Files.readString(Path.of("mldsa87.pub")).trim())));
    if (args[0].equals("sign")) {
      var key =
          factory.generatePrivate(
              new PKCS8EncodedKeySpec(decoder.decode(System.getenv("MLDSA_SIGNING_KEY"))));
      nativeSigner.sign(file.toFile(), System.getenv("MORPHE_SIGNING_KEY"));
      signature.initSign(key);
      signature.update(Files.readAllBytes(file));
      Files.write(detached, signature.sign());
    }
    if (!expected.equals(nativeSigner.verify(file.toFile()))) {
      throw new SignatureException("Morphe signature missing or unexpected signing key");
    }
    signature.initVerify(publicKey);
    signature.update(Files.readAllBytes(file));
    if (!signature.verify(Files.readAllBytes(detached))) {
      throw new SignatureException("Invalid ML-DSA-87 signature");
    }
    System.out.println("Verified ML-DSA-87 and Morphe " + nativeSigner.fingerprint(expected));
  }
}
