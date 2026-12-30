package app.template.extension.truecaller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.cert.CertPath;
import java.security.cert.CertPathValidatorException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import org.junit.Test;

/** What a failed Drive backup leaves in logcat for a bug report (#268). */
public class DriveBackupLogTest {
    private static final String UPLOAD =
            "https://www.googleapis.com/upload/drive/v3/files?uploadType=resumable&upload_id=ABPtcPqSECRETsecret0123456789";

    /** Made for this test: O=Example Filter, CN=Example Filter CA, signed by itself. */
    private static final String CERTIFICATE = "-----BEGIN CERTIFICATE-----\n"
            + "MIIBnzCCAUagAwIBAgIULjdJnT8nM6n6DPZB2Cm4Ppsu6cYwCgYIKoZIzj0EAwIw\n"
            + "NTEXMBUGA1UECgwORXhhbXBsZSBGaWx0ZXIxGjAYBgNVBAMMEUV4YW1wbGUgRmls\n"
            + "dGVyIENBMCAXDTI2MTIyNzE0MDY1NVoYDzIxMjYxMjAzMTQwNjU1WjA1MRcwFQYD\n"
            + "VQQKDA5FeGFtcGxlIEZpbHRlcjEaMBgGA1UEAwwRRXhhbXBsZSBGaWx0ZXIgQ0Ew\n"
            + "WTATBgcqhkjOPQIBBggqhkjOPQMBBwNCAAQtuYfGVsD5kmCBbVe4i0IcId3NzPBP\n"
            + "rsRmzhExZp7CMD7+6r8t3mSl4HKwjTzlHE4krNr06mX6b9Zu+YXluF9xozIwMDAd\n"
            + "BgNVHQ4EFgQUB6qLyTxIxLgOd0Ky5X1VnpwgoaIwDwYDVR0TAQH/BAUwAwEB/zAK\n"
            + "BggqhkjOPQQDAgNHADBEAiBddsi2zKzAtuvqIlqCRQjLTulhE2AIgxTUiyfzCo6f\n"
            + "VwIgHukBVGQXGWpanXtrJgnBlq7dCwIlgDCZdjgd3dh5RcA=\n"
            + "-----END CERTIFICATE-----\n";

    @Test
    public void aRefusedConnectionNamesItsCertificates() throws Exception {
        CertificateFactory factory = CertificateFactory.getInstance("X.509");
        Certificate certificate = factory.generateCertificate(
                new ByteArrayInputStream(CERTIFICATE.getBytes(StandardCharsets.US_ASCII)));
        String text = DriveBackupLog.describe(new CertificateException(new CertPathValidatorException(
                "Trust anchor for certification path not found.", null,
                factory.generateCertPath(Collections.singletonList(certificate)), -1)));
        assertTrue(text, text.contains("\n    certificate: CN=Example Filter CA,O=Example Filter / signed by: CN=Example Filter CA,O=Example Filter\n"));
        assertEquals("", DriveBackupLog.certificates(null));
        assertEquals("\n    certificate: unreadable", DriveBackupLog.certificates(new CertPath("X.509") {
            @Override
            public Iterator<String> getEncodings() {
                return null;
            }

            @Override
            public byte[] getEncoded() {
                return null;
            }

            @Override
            public byte[] getEncoded(String encoding) {
                return null;
            }

            @Override
            public List<? extends Certificate> getCertificates() {
                throw new IllegalArgumentException("bad name");
            }
        }));
    }

    @Test
    public void anUploadAddressKeepsOnlyItsHost() {
        assertEquals("410 Gone\nPUT https://www.googleapis.com/...", DriveBackupLog.redact("410 Gone\nPUT " + UPLOAD));
        assertEquals("\"location\": \"https://a.example/...\"", DriveBackupLog.redact("\"location\": \"https://a.example/x?y=1\""));
        assertEquals("https://a.example/...", DriveBackupLog.redact("https://a.example?upload_id=1"));
    }

    @Test
    public void mailAddressesAndIdsAreLeftOut() {
        assertEquals("File not found: <id>. for <mail>",
                DriveBackupLog.redact("File not found: 1aBcDeFgHiJkLmNoPqRsTuVwXyZ012345. for some.one@example.com"));
        // A home-made certificate is often named after its user and computer.
        assertEquals("CN=<mail>,O=Home", DriveBackupLog.redact("CN=someone@DESKTOP-ABC123,O=Home"));
        assertEquals("storageQuotaExceeded", DriveBackupLog.redact("storageQuotaExceeded"));
    }

    @Test
    public void causesAreLoggedWithoutTheirAddresses() {
        String text = DriveBackupLog.describe(new RuntimeException("backup failed", new IOException("PUT " + UPLOAD)));
        assertTrue(text.startsWith("java.lang.RuntimeException: backup failed\n    at "));
        assertTrue(text.contains("\nCaused by: java.io.IOException: PUT https://www.googleapis.com/...\n"));
        assertFalse(text.contains("upload_id"));
    }

    @Test
    public void aLongMessageIsCutAndNothingThrows() {
        assertTrue(DriveBackupLog.redact(new String(new char[2000]).replace('\0', ' ')).length() < 700);
        assertEquals("", DriveBackupLog.describe(null));
        DriveBackupLog.failed(null);
    }
}
