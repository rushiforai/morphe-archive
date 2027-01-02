/*
 * Copyright 2026 Showshin
 * https://github.com/Showshin/Showshin-Patches
 *
 * Ported into hyzor's chess.com patches (GPL-3.0).
 */

package dev.hyzor.extension.chesscom.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

public class NetworkTest {
    private static InetAddress v4(String host, int lastByte) throws Exception {
        return InetAddress.getByAddress(host, new byte[] {1, 2, 3, (byte) lastByte});
    }

    private static InetAddress v6(String host, int lastByte) throws Exception {
        return InetAddress.getByAddress(host,
            new byte[] {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, (byte) lastByte});
    }

    @Test
    public void putsIpv4BeforeIpv6AndKeepsOrder() throws Exception {
        InetAddress v6a = v6("v6a", 1);
        InetAddress v6b = v6("v6b", 2);
        InetAddress v4a = v4("v4a", 1);
        InetAddress v4b = v4("v4b", 2);
        List<InetAddress> ordered = Network.preferIpv4(Arrays.asList(v6a, v4a, v6b, v4b));
        assertEquals(Arrays.asList(v4a, v4b, v6a, v6b), ordered);
    }

    @Test
    public void leavesSingleFamilyAndEmptyListsAlone() throws Exception {
        List<InetAddress> onlyV4 = new ArrayList<>(Arrays.asList(v4("a", 1), v4("b", 2)));
        assertEquals(onlyV4, Network.preferIpv4(onlyV4));
        List<InetAddress> onlyV6 = new ArrayList<>(Arrays.asList(v6("a", 1), v6("b", 2)));
        assertEquals(onlyV6, Network.preferIpv4(onlyV6));
        assertTrue(Network.preferIpv4(Collections.emptyList()).isEmpty());
    }

    @Test
    public void recognisesIpLiterals() {
        assertTrue(Network.isIpLiteral("127.0.0.1"));
        assertTrue(Network.isIpLiteral("2001:db8::1"));
        assertFalse(Network.isIpLiteral("lichess.org"));
        assertFalse(Network.isIpLiteral("1.2.3"));
    }
}
