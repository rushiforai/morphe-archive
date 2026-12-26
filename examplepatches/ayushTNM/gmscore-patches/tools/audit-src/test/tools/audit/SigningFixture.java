package tools.audit;

import com.android.apksig.ApkSigner;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

/**
 * Test-only ephemeral signers (CONTRACT *Fixture protocol*, synthetic signing): each key pair comes from JDK
 * keytool in a fresh 0700 directory with a random per-run password passed through the child environment
 * only; the key store is deleted right after loading. Signatures use apksig with v3/v4 disabled. Never used
 * on a deployable output.
 */
final class SigningFixture {
    record Signer(PrivateKey key, X509Certificate certificate, String sha256) {
    }

    private SigningFixture() {
    }

    static Signer generate(Path dir, String alias) throws IOException {
        Path work = Files.createTempDirectory(dir, "key", PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rwx------")));
        Path store = work.resolve("test.p12");
        byte[] random = new byte[18];
        new SecureRandom().nextBytes(random);
        String password = HexFormat.of().formatHex(random);
        String keytool = Path.of(System.getProperty("java.home"), "bin", "keytool").toString();
        ProcessBuilder builder = new ProcessBuilder(keytool, "-genkeypair", "-storetype", "PKCS12", "-keystore", store.toString(),
                "-alias", alias, "-keyalg", "RSA", "-keysize", "2048", "-sigalg", "SHA256withRSA", "-validity", "2",
                "-dname", "CN=Fixture", "-storepass:env", "FIXTURE_PASS");
        builder.environment().put("FIXTURE_PASS", password);
        builder.redirectErrorStream(true);
        try {
            Process process = builder.start();
            byte[] output = process.getInputStream().readAllBytes();
            if (process.waitFor() != 0) throw new IOException("keytool failed: " + new String(output));
            KeyStore keyStore = KeyStore.getInstance("PKCS12");
            try (InputStream in = Files.newInputStream(store)) {
                keyStore.load(in, password.toCharArray());
            }
            PrivateKey key = (PrivateKey) keyStore.getKey(alias, password.toCharArray());
            X509Certificate certificate = (X509Certificate) keyStore.getCertificate(alias);
            String sha256 = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(certificate.getEncoded()));
            return new Signer(key, certificate, sha256);
        } catch (IOException e) {
            throw e;
        } catch (Exception e) {
            throw new IOException("cannot create a fixture signer", e);
        } finally {
            Files.deleteIfExists(store);
            Files.deleteIfExists(work);
        }
    }

    /** {@code unsigned} signed by {@code signers}: v2 only (Manager simulation) or v1+v2, min SDK as given. */
    static byte[] sign(Path dir, byte[] unsigned, List<Signer> signers, boolean v1, int minSdk) throws IOException {
        Path in = Files.createTempFile(dir, "unsigned", ".apk");
        Path out = Files.createTempFile(dir, "signed", ".apk");
        try {
            Files.write(in, unsigned);
            List<ApkSigner.SignerConfig> configs = new ArrayList<>();
            int i = 0;
            for (Signer signer : signers) {
                configs.add(new ApkSigner.SignerConfig.Builder("FIXTURE" + (i++ == 0 ? "" : i), signer.key(),
                        List.of(signer.certificate())).build());
            }
            new ApkSigner.Builder(configs).setInputApk(new File(in.toString())).setOutputApk(new File(out.toString()))
                    .setMinSdkVersion(minSdk).setV1SigningEnabled(v1).setV2SigningEnabled(true).setV3SigningEnabled(false)
                    .setV4SigningEnabled(false).build().sign();
            return Files.readAllBytes(out);
        } catch (IOException e) {
            throw e;
        } catch (Exception e) {
            throw new IOException("cannot sign a fixture: " + e, e);
        } finally {
            Files.deleteIfExists(in);
            Files.deleteIfExists(out);
        }
    }

    /**
     * {@code unsigned} signed v2-only by {@code signer}, with the entries named in {@code keep} copied through:
     * apksig drops META-INF signature files from its input, so a forged v1 file inside a valid v2 signature
     * needs an engine that outputs them instead.
     */
    static byte[] signKeeping(Path dir, byte[] unsigned, Signer signer, java.util.Set<String> keep) throws IOException {
        Path in = Files.createTempFile(dir, "unsigned", ".apk");
        Path out = Files.createTempFile(dir, "signed", ".apk");
        try {
            Files.write(in, unsigned);
            com.android.apksig.DefaultApkSignerEngine engine = new com.android.apksig.DefaultApkSignerEngine.Builder(
                    List.of(new com.android.apksig.DefaultApkSignerEngine.SignerConfig.Builder("FIXTURE", signer.key(),
                            List.of(signer.certificate())).build()), 26)
                    .setV1SigningEnabled(false).setV2SigningEnabled(true).setV3SigningEnabled(false).build();
            com.android.apksig.ApkSignerEngine keeping = (com.android.apksig.ApkSignerEngine) java.lang.reflect.Proxy.newProxyInstance(
                    SigningFixture.class.getClassLoader(), new Class<?>[]{com.android.apksig.ApkSignerEngine.class}, (proxy, method, args) -> {
                        if (method.getName().equals("inputJarEntry") && keep.contains((String) args[0])) {
                            return new com.android.apksig.ApkSignerEngine.InputJarEntryInstructions(
                                    com.android.apksig.ApkSignerEngine.InputJarEntryInstructions.OutputPolicy.OUTPUT);
                        }
                        try {
                            return method.invoke(engine, args);
                        } catch (java.lang.reflect.InvocationTargetException e) {
                            throw e.getCause();
                        }
                    });
            // An engine-backed builder signs with the engine's schemes only (no v4).
            new ApkSigner.Builder(keeping).setInputApk(new File(in.toString())).setOutputApk(new File(out.toString()))
                    .build().sign();
            byte[] signed = Files.readAllBytes(out);
            // Certified with the test-only JDK reader, never the checker's.
            java.util.Set<String> names = new java.util.HashSet<>();
            for (ZipFixture.Item item : ZipFixture.read(signed).items) names.add(item.name());
            for (String name : keep) {
                if (!names.contains(name)) throw new IOException("signed fixture lacks " + name);
            }
            return signed;
        } catch (IOException e) {
            throw e;
        } catch (Exception e) {
            throw new IOException("cannot sign a fixture: " + e, e);
        } finally {
            Files.deleteIfExists(in);
            Files.deleteIfExists(out);
        }
    }
}
