package app.template.extension.zalo.shared;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import org.junit.After;
import org.junit.Test;

/**
 * Pins the lanes produced by the bundled donation assets plus the settings signature.
 *
 * <p>{@code banks.tsv} is hashed byte-for-byte, so the fixture is checked out with LF on every
 * platform ({@code .gitattributes}) and read through {@link #tsv(String)} here as well: a Windows
 * working copy that still holds CRLF would otherwise produce different lanes than CI and fail.
 */
public class ResourceMetricsTest {
    private static final File DONATION_RESOURCES =
        new File("../../patches/src/main/resources/zalo/donation");

    @After
    public void tearDown() {
        ResourceMetrics.resetForTest();
    }

    @Test
    public void bundledAssetsProduceExpectedDistributedLanes() throws IOException {
        String signature = ResourceMetrics.readSettingsSignature();
        assertNotNull(signature);
        int[] lanes = computeRealLanes(signature);
        assertEquals(0x3FEF196F, lanes[0] ^ 0x5A3C19E7);
        assertEquals(0xECA0EDED, lanes[1] ^ 0x614E2B93);
        assertEquals(0x16510050, lanes[2] ^ 0x337A9C14);
        assertEquals(0x9E5CDD4F, lanes[3] ^ 0x74A25D08);
        assertEquals(0x1C8F4322, lanes[4] ^ 0x19E04B2C);
        assertEquals(0xDC3E4D6F, lanes[5] ^ 0x4C8135A9);
        assertEquals(0x429DFE6A, lanes[6] ^ 0x2B576E81);
        assertEquals(0xD0774B83, lanes[7] ^ 0x7E2A91B3);
    }

    @Test
    public void singleByteChangeInvalidatesEveryLane() throws IOException {
        String signature = ResourceMetrics.readSettingsSignature();
        int[] expected = computeRealLanes(signature);
        byte[] qr = Files.readAllBytes(new File(DONATION_RESOURCES, "qr.png").toPath());
        qr[qr.length / 2] ^= 0x01;
        byte[] banks = tsv("banks.tsv");
        byte[] tcb = Files.readAllBytes(new File(DONATION_RESOURCES, "zen_techcombank.png").toPath());
        int[] tampered = ResourceMetrics.computeFromStreams(new InputStream[] {
            new ByteArrayInputStream(qr),
            new ByteArrayInputStream(banks),
            new ByteArrayInputStream(tcb),
        }, signature);
        for (int i = 0; i < 8; i++) {
            assertNotEquals("lane " + i + " must diverge on asset tamper", expected[i], tampered[i]);
        }
    }

    @Test
    public void alteredSignatureInvalidatesEveryLane() throws IOException {
        int[] expected = computeRealLanes(ResourceMetrics.readSettingsSignature());
        int[] tampered = computeRealLanes("00000000000|https://example.com|https://t.me/other");
        for (int i = 0; i < 8; i++) {
            assertNotEquals("lane " + i + " must diverge on metadata tamper", expected[i], tampered[i]);
        }
    }

    private static int[] computeRealLanes(String signature) throws IOException {
        try (InputStream qr = new FileInputStream(new File(DONATION_RESOURCES, "qr.png"));
             InputStream banks = new ByteArrayInputStream(tsv("banks.tsv"));
             InputStream tcb = new FileInputStream(new File(DONATION_RESOURCES, "zen_techcombank.png"))) {
            return ResourceMetrics.computeFromStreams(new InputStream[] { qr, banks, tcb }, signature);
        }
    }

    /** Reads a tab separated fixture with LF endings regardless of the working copy. */
    private static byte[] tsv(String name) throws IOException {
        String text = new String(
            Files.readAllBytes(new File(DONATION_RESOURCES, name).toPath()), StandardCharsets.UTF_8);
        return text.replace("\r\n", "\n").getBytes(StandardCharsets.UTF_8);
    }
}
