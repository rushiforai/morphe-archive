package app.threadripper.extension.youtube;

import org.junit.Test;
import static org.junit.Assert.*;

public class PathProbeTest {
    @Test public void onlyMatchingResolverReplyIsConsumed() {
        byte[] q = WarpProbe.probe(new byte[]{(byte) 172, 16, 0, 2}, 12345);
        assertEquals(45, q[3]);
        assertEquals(53, q[23]);
        byte[] reply = q.clone();
        System.arraycopy(q, 16, reply, 12, 4);
        System.arraycopy(q, 20, reply, 22, 2);
        reply[20] = 0;
        reply[21] = 53;
        assertFalse(WarpProbe.probeReply(reply, 45, q));
        reply[30] |= (byte) 128;
        assertTrue(WarpProbe.probeReply(reply, 45, q));
        assertFalse(WarpProbe.probeReply(reply, 28, q));
        reply[29]++;
        assertFalse(WarpProbe.probeReply(reply, 45, q));
    }
}
