/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class PinnedLinkHeadTest {
    private static InetAddress address(int a, int b, int c, int d) throws IOException {
        return InetAddress.getByAddress(new byte[]{(byte) a, (byte) b, (byte) c, (byte) d});
    }

    @Test public void eachHopReceivesItsAdmittedAddressAndLogicalHost() throws Exception {
        InetAddress first = address(1, 1, 1, 1);
        InetAddress second = address(8, 8, 8, 8);
        List<String> resolved = new ArrayList<>();
        List<InetAddress> destinations = new ArrayList<>();
        String result = PinnedLinkHead.follow("https://first.example/a#client-only", host -> {
            resolved.add(host);
            return new InetAddress[]{host.startsWith("first") ? first : second};
        }, (uri, address) -> {
            assertNull(uri.getFragment());
            destinations.add(address);
            return uri.getHost().startsWith("first")
                ? new PinnedLinkHead.Response(302, "https://second.example/b")
                : new PinnedLinkHead.Response(200, null);
        });
        assertEquals("https://second.example/b", result);
        assertEquals(List.of("first.example", "second.example"), resolved);
        assertEquals(List.of(first, second), destinations);
    }

    @Test public void refusesMixedAddressAnswersAndUnverifiedDestinations() throws Exception {
        InetAddress publicAddress = address(1, 1, 1, 1);
        InetAddress local = address(127, 0, 0, 1);
        assertNull(PinnedLinkHead.follow("https://first.example/a",
            host -> new InetAddress[]{publicAddress, local},
            (uri, peer) -> { fail("An unadmitted answer set must not be contacted"); return null; }));

        int[] requests = {0};
        assertNull(PinnedLinkHead.follow("https://first.example/a",
            host -> new InetAddress[]{host.startsWith("first") ? publicAddress : local},
            (uri, peer) -> {
                requests[0]++;
                return new PinnedLinkHead.Response(302, "https://second.example/b");
            }));
        assertEquals(1, requests[0]);
    }

    @Test public void rejectsUnsafeRedirectSchemesDowngradeAndLoops() throws Exception {
        InetAddress address = address(1, 1, 1, 1);
        for (String destination : List.of("http://second.example/b", "intent://second.example",
                "https://user@second.example/", "https://second.example:8443/", "/a")) {
            int[] requests = {0};
            assertNull(PinnedLinkHead.follow("https://first.example/a",
                host -> new InetAddress[]{address}, (uri, peer) -> {
                    requests[0]++;
                    return new PinnedLinkHead.Response(302, destination);
                }));
            assertEquals(1, requests[0]);
        }
    }

    @Test public void boundedHeaderParserRejectsAmbiguousAndTruncatedResponses() throws Exception {
        PinnedLinkHead.Response result = parse("HTTP/1.1 302 Found\r\nLocation: /next\r\n\r\n");
        assertEquals(302, result.status);
        assertEquals("/next", result.location);
        assertThrows(IOException.class, () -> parse("HTTP/1.1 302 Found\r\nLocation: /a\r\nLocation: /b\r\n\r\n"));
        assertThrows(IOException.class, () -> parse("HTTP/1.1 200 OK\r\nHeader: incomplete"));
        assertThrows(IOException.class, () -> parse("HTTP/1.1 200 OK\r\nX: " + "x".repeat(4100) + "\r\n\r\n"));
    }

    private static PinnedLinkHead.Response parse(String response) throws IOException {
        return PinnedLinkHead.readResponse(new ByteArrayInputStream(response.getBytes(StandardCharsets.US_ASCII)));
    }
}
