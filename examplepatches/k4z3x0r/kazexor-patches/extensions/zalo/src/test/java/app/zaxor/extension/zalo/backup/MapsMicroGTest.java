package app.zaxor.extension.zalo.backup;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class MapsMicroGTest {
    private static byte[] hex(String s) {
        byte[] out = new byte[s.length() / 2];
        for (int i = 0; i < s.length(); i += 2) {
            out[i / 2] = (byte) Integer.parseInt(s.substring(i, i + 2), 16);
        }
        return out;
    }

    @Test
    public void pinnedOfficialMicroGCertsPassAndSpoofedFailClosed() {
        // Official ReVanced GmsCore (O=ReVanced)
        assertTrue(MapsMicroG.isTrustedCertDigest(
            hex("d732e4055c97f8d7a43170a6dc737dc71b6f3e0410940e1b3706c6ade1ff3488")));
        // Official MicroG-RE (MorpheApp / WSTxda)
        assertTrue(MapsMicroG.isTrustedCertDigest(
            hex("0b6c9515afb195fac59601696ba0a7907a0b217ccf720b43148427ccf64343e7")));
        // Arbitrary / spoofed / malformed digests must fail closed
        assertFalse(MapsMicroG.isTrustedCertDigest(null));
        assertFalse(MapsMicroG.isTrustedCertDigest(new byte[16]));
        assertFalse(MapsMicroG.isTrustedCertDigest(new byte[32]));
        assertFalse(MapsMicroG.isTrustedCertDigest(
            hex("0000000000000000000000000000000000000000000000000000000000000001")));
    }
}
