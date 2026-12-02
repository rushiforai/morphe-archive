import com.android.apksig.ApkSigner;
import com.android.apksig.ApkVerifier;
import java.io.File;
import java.io.FileInputStream;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.util.HexFormat;
import java.util.List;

public class SigningAudit {
    public static void main(String[] args) throws Exception {
        File apk = new File(args[0]);
        if (args.length == 3) {
            KeyStore store = KeyStore.getInstance("PKCS12");
            char[] password = System.getenv("NICOID_AUDIT_KEY_PASS").toCharArray();
            try (var input = new FileInputStream(args[2])) {
                store.load(input, password);
            }
            PrivateKey key = (PrivateKey) store.getKey("audit", password);
            var signer = new ApkSigner.SignerConfig.Builder("audit", key,
                List.of((X509Certificate) store.getCertificate("audit"))).build();
            File output = new File(args[1]);
            new ApkSigner.Builder(List.of(signer)).setInputApk(apk).setOutputApk(output)
                .setV1SigningEnabled(true).setV2SigningEnabled(true).setV3SigningEnabled(true)
                .setV4SigningEnabled(false).build().sign();
            apk = output;
        }
        var result = new ApkVerifier.Builder(apk).build().verify();
        System.out.printf("%s verified=%s v1=%s v2=%s v3=%s%n", apk.getName(), result.isVerified(),
            result.isVerifiedUsingV1Scheme(), result.isVerifiedUsingV2Scheme(), result.isVerifiedUsingV3Scheme());
        for (X509Certificate cert : result.getSignerCertificates()) {
            System.out.println("certificate SHA256=" + HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(cert.getEncoded())));
        }
        result.getAllErrors().forEach(System.out::println);
        if (!result.isVerified()) System.exit(1);
    }
}
