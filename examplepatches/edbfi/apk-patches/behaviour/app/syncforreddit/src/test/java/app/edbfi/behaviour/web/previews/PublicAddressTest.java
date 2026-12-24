// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.web.previews;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.IOException;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

public class PublicAddressTest {
    private static final String PAGE = "https://site.example.org/start";

    @Test
    public void refusesPrivateAddresses() throws IOException {
        for (String address : new String[] {
            "127.0.0.1", "10.1.2.3", "172.16.0.1", "172.31.255.255", "192.168.1.1", "169.254.169.254", "100.64.0.1",
            "100.127.255.255", "0.0.0.0", "224.0.0.1", "255.255.255.255", "192.0.0.8", "198.18.0.1",
            "::", "::1", "fe80::1", "fc00::1", "fd12:3456::1", "ff02::1", "::ffff:192.168.1.1", "::ffff:127.0.0.1",
            "64:ff9b::a00:1", "64:ff9b:1::c0a8:101", "2002:c0a8:101::1", "::10.0.0.1",
            // 6to4 leads through a relay to the IPv4 address it holds, whichever that is.
            "2002:808:808::1",
        }) {
            assertFalse(address, PublicAddress.isPublic(InetAddress.getByName(address)));
        }
        for (String address : new String[] {
            "1.1.1.1", "140.82.112.3", "100.63.255.255", "100.128.0.1", "172.32.0.1", "192.169.0.1", "2606:4700::1111",
            "64:ff9b::808:808",
        }) {
            assertTrue(address, PublicAddress.isPublic(InetAddress.getByName(address)));
        }
    }

    @Test
    public void refusesDocumentationTransitionAndNonGlobalRanges() throws IOException {
        for (String address : new String[] {
            "192.0.2.1", "198.51.100.1", "203.0.113.1", "192.88.99.1", "2001:db8::1", "2001::1", "2001:1::1",
            "3ffe::1", "3fff::1", "64:ff9a::808:808", "64:ff9b::1:808:808", "::8.8.8.8", "100::1",
        }) {
            assertFalse(address, PublicAddress.isPublic(InetAddress.getByName(address)));
        }
        // Java reads ::ffff:a.b.c.d as IPv4; an IPv6 one is refused whatever it holds.
        byte[] mapped = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, (byte) 0xff, (byte) 0xff, 8, 8, 8, 8};
        assertFalse(PublicAddress.isPublic(Inet6Address.getByAddress(null, mapped, -1)));
        for (String address : new String[] {"2001:200::1", "2001:4860:4860::8888", "3001::1", "3fff:1000::1", "192.0.3.1"}) {
            assertTrue(address, PublicAddress.isPublic(InetAddress.getByName(address)));
        }
    }

    @Test
    public void refusesPrivateAddressesGivenAsHosts() throws IOException {
        PublicAddress.checkHost("example.org");
        PublicAddress.checkHost("1.1.1.1");
        PublicAddress.checkHost("2606:4700::1111");
        PublicAddress.checkHost("notsyncforreddit.com");
        // OkHttp connects to any host of digits and dots without looking it up: 127.1 and 2130706433 are 127.0.0.1.
        for (String host : new String[] {"127.0.0.1", "192.168.1.50", "::1", "fd00::1", "", "127.1", "10.1", "2130706433",
            "127.0.0.0001", "300.1.1.1", "012.0.0.1", "syncforreddit.com", "ap.syncforreddit.com", "AP.SyncForReddit.com."}) {
            assertRefused(host);
        }
    }

    @Test
    public void readsIpv6LiteralsWithoutALookup() throws IOException {
        PublicAddress.Resolver never = host -> {
            throw new AssertionError("Looked up " + host);
        };
        // Java's getByName would look some of these up, and read the ::ffff: ones as the IPv4 address they hold.
        for (String host : new String[] {"zz:1", "z:1", "example.com:80", "::ffff:8.8.8.8", "::8.8.8.8",
            "::ffff:808:808", "fe80::1%eth0", "fe80::1%1", "2606:4700::1111%1", ":1", "1:", "1::2::3", ":::",
            "1:2:3:4:5:6:7:8:9", "1:2:3:4:5:6:7::8", "12345::", "::1.2.3", "::1.2.3.4.5", "1.2.3.4::", "::0x1",
            "2606:4700::\u0661", "[2606:4700::1111", "[]", "[1.1.1.1]"}) {
            try {
                PublicAddress.lookUp(host, never);
                fail("Expected " + host + " to be refused");
            } catch (Refused expected) {
                // Refused before any lookup.
            }
        }
        for (String host : new String[] {"2606:4700::1111", "[2606:4700::1111]", "2606:4700:0:0:0:0:0:1111",
            "2606:4700::0.0.17.17", "2606:4700:0:0:0:0:0.0.17.17", "2606:4700::1111:0", "2606:4700::"}) {
            PublicAddress.checkHost(host);
        }
    }

    @Test
    public void refusesNamesOnNoPublicNetwork() throws IOException {
        PublicAddress.checkHost("sub_domain.example.org");
        PublicAddress.checkHost("local.example.org");
        PublicAddress.checkHost("test.com");
        for (String host : new String[] {"localhost", "localhost.", "nas", "router.", "app.localhost", "media.local",
            "Printer.LAN", "x.internal", "home.arpa", "multi.home.arpa", "x.test", "x.invalid", "x.example", "x.onion",
            "x.alt"}) {
            assertRefused(host);
        }
    }

    @Test
    public void refusesNamesWithAnyPrivateAddress() throws IOException {
        InetAddress open = InetAddress.getByName("93.184.215.14");
        assertTrue(PublicAddress.allPublic(Collections.singletonList(open)));
        // OkHttp may connect to any of a name's addresses.
        assertFalse(PublicAddress.allPublic(Arrays.asList(open, InetAddress.getByName("10.0.0.1"))));
    }

    @Test
    public void checksDnsAnswers() throws IOException {
        InetAddress first = InetAddress.getByName("8.8.8.8");
        InetAddress ipv6 = InetAddress.getByName("2606:4700:4700::1111");
        InetAddress privateAddress = InetAddress.getByName("10.0.0.1");
        assertEquals(Arrays.asList(first, ipv6), PublicAddress.lookUp("site.example.org", host -> Arrays.asList(first, ipv6)));
        lookUpRefused("site.example.org", Arrays.asList(first, privateAddress));
        lookUpRefused("site.example.org", Collections.emptyList());
    }

    @Test
    public void asksTheResolverOnlyForNamesItMayReach() throws IOException {
        List<String> asked = new ArrayList<>();
        PublicAddress.Resolver resolver = host -> {
            asked.add(host);
            return Collections.singletonList(InetAddress.getByName("8.8.8.8"));
        };
        for (String host : new String[] {"media.local", "nas", "ap.syncforreddit.com"}) {
            try {
                PublicAddress.lookUp(host, resolver);
                fail("Expected " + host + " to be refused");
            } catch (Refused expected) {
                // Refused before any lookup.
            }
        }
        assertTrue(asked.isEmpty());
        // The resolver's own failure is a lost connection, not an answer.
        try {
            PublicAddress.lookUp("site.example.org", host -> {
                throw new UnknownHostException(host);
            });
            fail("Expected the lookup to fail");
        } catch (Refused unexpected) {
            throw new AssertionError("A failed lookup isn't a refusal", unexpected);
        } catch (UnknownHostException expected) {
            // Passed through.
        }
    }

    @Test
    public void checksWellKnownNat64PrefixAndEmbeddedIpv4ForLiteralsAndDns() throws IOException {
        String publicNat64 = "64:ff9b::808:808";
        InetAddress nat64 = InetAddress.getByName(publicNat64);
        InetAddress ipv4 = InetAddress.getByName("8.8.8.8");
        assertTrue(allowed("https://[" + publicNat64 + "]/image"));
        assertEquals(Arrays.asList(ipv4, nat64), PublicAddress.lookUp("site.example.org", host -> Arrays.asList(ipv4, nat64)));

        for (String blocked : new String[] {"64:ff9b::", "64:ff9b::a00:1", "64:ff9b::7f00:1", "64:ff9b::6440:1",
            "64:ff9b::a9fe:1", "64:ff9b::c000:201", "64:ff9b::c612:1", "64:ff9b::e000:1",
            "64:ff9a::808:808", "64:ff9b:1::808:808", "64:ff9b::1:808:808"}) {
            InetAddress address = InetAddress.getByName(blocked);
            assertFalse(blocked, allowed("https://[" + blocked + "]/image"));
            lookUpRefused("site.example.org", Arrays.asList(nat64, address));
            assertFalse(blocked, PublicAddress.isPublic(address));
        }
    }

    @Test
    public void blocksInvalidUrlsBeforeAnyPrivateOrCredentialedRequest() {
        for (String invalid : new String[] {"file:///data/image.png", "https://name:pw@site.example.org/image",
            "https://@site.example.org/image", "https:site.example.org", "https://127.1/a",
            "http://127.0.0.1/a", "http://2130706433/a", "http://192.168.1.1/a", "http://100.100.100.200/a",
            "http://169.254.169.254/a", "http://[::ffff:7f00:1]/a", "http://[64:ff9b::a00:1]/a",
            "https://[fc00::1]/a", "https://media.local/a", "https://multi.home.arpa/a", "https://home.arpa/a"}) {
            // As a link to a page, and as an image a page names.
            assertFalse(invalid, allowed(invalid));
            String image = OpenGraph.absolute(invalid, PAGE);
            assertFalse(invalid, image != null && allowed(image));
        }
    }

    @Test
    public void namesItsOwnHosts() {
        assertEquals("site.example.org", OpenGraph.host("https://user@site.example.org:8443/a"));
        assertEquals("[2606:4700::1111]", OpenGraph.host("https://[2606:4700::1111]/"));
        assertTrue(PublicAddress.onDomain("Thumbs.Gfycat.com.", "gfycat.com"));
        assertFalse(PublicAddress.onDomain("notgfycat.com", "gfycat.com"));
    }

    /** Whether a preview may fetch the link: an https link whose host is allowed, as OkHttp gives it (no brackets). */
    private static boolean allowed(String link) {
        if (!OpenGraph.handles(link)) return false;
        String host = OpenGraph.host(link);
        if (host.startsWith("[") && host.endsWith("]")) host = host.substring(1, host.length() - 1);
        try {
            PublicAddress.checkHost(host);
            return true;
        } catch (Refused refused) {
            return false;
        }
    }

    private static void assertRefused(String host) {
        try {
            PublicAddress.checkHost(host);
        } catch (Refused expected) {
            return;
        }
        throw new AssertionError("Expected " + host + " to be refused");
    }

    private static void lookUpRefused(String host, List<InetAddress> answer) throws IOException {
        try {
            PublicAddress.lookUp(host, name -> answer);
        } catch (Refused expected) {
            return;
        }
        throw new AssertionError("Expected " + answer + " to be refused");
    }
}
