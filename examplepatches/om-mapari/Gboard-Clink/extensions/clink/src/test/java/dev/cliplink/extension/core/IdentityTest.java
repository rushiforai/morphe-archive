package dev.cliplink.extension.core;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.SecureRandom;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.interfaces.ECPublicKey;
import java.security.spec.ECGenParameterSpec;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.TimeZone;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class IdentityTest {
    @Rule
    public TemporaryFolder temp = new TemporaryFolder();

    private final SecureRandom random = new SecureRandom();

    private static KeyPair newKeyPair() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("EC");
        generator.initialize(new ECGenParameterSpec("secp256r1"));
        return generator.generateKeyPair();
    }

    private static X509Certificate parse(byte[] der) throws Exception {
        return (X509Certificate) CertificateFactory.getInstance("X.509")
                .generateCertificate(new ByteArrayInputStream(der));
    }

    // -------------------------------------------------------------------------------------
    // Certificate builder
    // -------------------------------------------------------------------------------------

    @Test
    public void certificateParsesAndVerifiesItsOwnSignature() throws Exception {
        KeyPair pair = newKeyPair();
        byte[] der = X509Builder.selfSigned(pair, "Clipboard Link", random);
        X509Certificate cert = parse(der);
        cert.verify(cert.getPublicKey()); // throws when the signature is wrong
        assertEquals(pair.getPublic(), cert.getPublicKey());
        assertTrue(cert.getPublicKey() instanceof ECPublicKey);
    }

    @Test
    public void certificateHasTheRequiredFields() throws Exception {
        X509Certificate cert = parse(X509Builder.selfSigned(newKeyPair(), "Clipboard Link", random));
        assertEquals(3, cert.getVersion());
        assertEquals("1.2.840.10045.4.3.2", cert.getSigAlgOID());
        assertEquals("CN=Clipboard Link", cert.getSubjectX500Principal().getName());
        assertEquals(cert.getSubjectX500Principal(), cert.getIssuerX500Principal());
        assertTrue(cert.getSerialNumber().signum() > 0);
        assertEquals(127, cert.getSerialNumber().bitLength());
    }

    @Test
    public void certificateValidityIs2000To2100() throws Exception {
        X509Certificate cert = parse(X509Builder.selfSigned(newKeyPair(), "x", random));
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calendar.setTime(cert.getNotBefore());
        assertEquals(2000, calendar.get(Calendar.YEAR));
        assertEquals(Calendar.JANUARY, calendar.get(Calendar.MONTH));
        assertEquals(1, calendar.get(Calendar.DAY_OF_MONTH));
        calendar.setTime(cert.getNotAfter());
        assertEquals(2100, calendar.get(Calendar.YEAR));
        assertEquals(Calendar.JANUARY, calendar.get(Calendar.MONTH));
        assertEquals(1, calendar.get(Calendar.DAY_OF_MONTH));
        cert.checkValidity();
    }

    @Test
    public void certificateKeyUsageIsOnlyDigitalSignature() throws Exception {
        X509Certificate cert = parse(X509Builder.selfSigned(newKeyPair(), "x", random));
        boolean[] usage = cert.getKeyUsage();
        assertEquals(9, usage.length);
        assertTrue(usage[0]); // digitalSignature
        for (int i = 1; i < usage.length; i++) {
            assertFalse("bit " + i, usage[i]);
        }
        assertTrue(cert.getCriticalExtensionOIDs().contains("2.5.29.15"));
    }

    @Test
    public void certificateExtendedKeyUsageHasServerAndClientAuth() throws Exception {
        X509Certificate cert = parse(X509Builder.selfSigned(newKeyPair(), "x", random));
        List<String> eku = cert.getExtendedKeyUsage();
        assertEquals(2, eku.size());
        assertTrue(eku.contains("1.3.6.1.5.5.7.3.1"));
        assertTrue(eku.contains("1.3.6.1.5.5.7.3.2"));
    }

    @Test
    public void certificateHasTheDnsNameAndIsNotACa() throws Exception {
        X509Certificate cert = parse(X509Builder.selfSigned(newKeyPair(), "x", random));
        java.util.Collection<List<?>> names = cert.getSubjectAlternativeNames();
        assertEquals(1, names.size());
        List<?> name = names.iterator().next();
        assertEquals(2, name.get(0)); // dNSName
        assertEquals("clink.local", name.get(1));
        assertEquals(-1, cert.getBasicConstraints());
    }

    @Test
    public void tamperedCertificateFailsTheSignatureCheck() throws Exception {
        byte[] der = X509Builder.selfSigned(newKeyPair(), "Clipboard Link", random);
        int at = new String(der, StandardCharsets.ISO_8859_1).indexOf("Clipboard Link");
        der[at] ^= 0x01;
        X509Certificate cert = parse(der);
        try {
            cert.verify(cert.getPublicKey());
            fail();
        } catch (java.security.GeneralSecurityException expected) {
            // ok
        }
    }

    @Test
    public void twoCertificatesHaveDifferentSerialsAndFingerprints() throws Exception {
        KeyPair pair = newKeyPair();
        byte[] a = X509Builder.selfSigned(pair, "x", random);
        byte[] b = X509Builder.selfSigned(pair, "x", random);
        assertNotEquals(parse(a).getSerialNumber(), parse(b).getSerialNumber());
        assertFalse(Arrays.equals(a, b));
    }

    // -------------------------------------------------------------------------------------
    // Identity persistence
    // -------------------------------------------------------------------------------------

    @Test
    public void identityIsCreatedWithValidFields() throws Exception {
        File dir = new File(temp.getRoot(), "identity");
        Identity id = Identity.loadOrCreate(dir, random);
        assertTrue(DeviceIds.isValid(id.deviceId()));
        assertTrue(Hex.isValid256(id.fingerprint()));
        assertEquals(Hex.sha256Hex(id.certificateDer()), id.fingerprint());
        assertTrue(new File(dir, "device-id.txt").isFile());
        assertTrue(new File(dir, "cert.der").isFile());
        assertTrue(new File(dir, "key.der").isFile());
        assertFalse(new File(dir, "key.der.tmp").exists());
    }

    @Test
    public void secondLoadReturnsTheSameIdentity() throws Exception {
        File dir = new File(temp.getRoot(), "identity");
        Identity first = Identity.loadOrCreate(dir, random);
        Identity second = Identity.loadOrCreate(dir, random);
        assertEquals(first.deviceId(), second.deviceId());
        assertEquals(first.fingerprint(), second.fingerprint());
        assertArrayEquals(first.certificateDer(), second.certificateDer());
    }

    @Test
    public void differentDirectoriesGiveDifferentIdentities() throws Exception {
        Identity a = Identity.loadOrCreate(temp.newFolder("a"), random);
        Identity b = Identity.loadOrCreate(temp.newFolder("b"), random);
        assertNotEquals(a.deviceId(), b.deviceId());
        assertNotEquals(a.fingerprint(), b.fingerprint());
    }

    @Test
    public void incompleteIdentityWithoutIdFileIsCreatedAgain() throws Exception {
        File dir = temp.newFolder("partial");
        write(new File(dir, "key.der"), new byte[] {1, 2, 3});
        write(new File(dir, "cert.der"), new byte[] {4, 5, 6});
        Identity id = Identity.loadOrCreate(dir, random);
        assertTrue(DeviceIds.isValid(id.deviceId()));
    }

    @Test
    public void damagedFilesAreAnErrorAndNotReplaced() throws Exception {
        File dir = temp.newFolder("damaged");
        Identity first = Identity.loadOrCreate(dir, random);
        write(new File(dir, "cert.der"), new byte[] {1, 2, 3});
        try {
            Identity.loadOrCreate(dir, random);
            fail();
        } catch (IOException expected) {
            // ok
        }
        // The id file still holds the old id. The identity was not replaced.
        assertEquals(first.deviceId(), new String(Identity.readAll(new File(dir, "device-id.txt")),
                StandardCharsets.US_ASCII));
    }

    @Test
    public void keyThatDoesNotMatchTheCertificateIsAnError() throws Exception {
        File dir = temp.newFolder("mismatch");
        Identity.loadOrCreate(dir, random);
        write(new File(dir, "key.der"), newKeyPair().getPrivate().getEncoded());
        try {
            Identity.loadOrCreate(dir, random);
            fail();
        } catch (IOException expected) {
            // ok
        }
    }

    @Test
    public void damagedDeviceIdIsAnError() throws Exception {
        File dir = temp.newFolder("badid");
        Identity.loadOrCreate(dir, random);
        write(new File(dir, "device-id.txt"), "not-an-id".getBytes(StandardCharsets.US_ASCII));
        try {
            Identity.loadOrCreate(dir, random);
            fail();
        } catch (IOException expected) {
            // ok
        }
    }

    @Test
    public void keyFileIsOwnerOnlyWhereTheSystemSupportsIt() throws Exception {
        File dir = temp.newFolder("perm");
        Identity.loadOrCreate(dir, random);
        File key = new File(dir, "key.der");
        java.nio.file.attribute.PosixFileAttributeView view = java.nio.file.Files.getFileAttributeView(
                key.toPath(), java.nio.file.attribute.PosixFileAttributeView.class);
        if (view == null) {
            return; // not a POSIX file system, for example Windows
        }
        java.util.Set<java.nio.file.attribute.PosixFilePermission> permissions = view.readAttributes().permissions();
        assertFalse(permissions.contains(java.nio.file.attribute.PosixFilePermission.GROUP_READ));
        assertFalse(permissions.contains(java.nio.file.attribute.PosixFilePermission.OTHERS_READ));
        assertFalse(permissions.contains(java.nio.file.attribute.PosixFilePermission.GROUP_WRITE));
        assertFalse(permissions.contains(java.nio.file.attribute.PosixFilePermission.OTHERS_WRITE));
    }

    @Test
    public void toStringDoesNotShowKeyMaterial() throws Exception {
        Identity id = Identity.loadOrCreate(temp.newFolder("str"), random);
        assertEquals("Identity(" + id.deviceId() + ")", id.toString());
    }

    private static void write(File file, byte[] data) throws IOException {
        FileOutputStream out = new FileOutputStream(file);
        try {
            out.write(data);
        } finally {
            out.close();
        }
    }
}
