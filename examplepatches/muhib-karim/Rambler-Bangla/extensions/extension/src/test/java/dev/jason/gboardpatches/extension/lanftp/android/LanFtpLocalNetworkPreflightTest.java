package dev.jason.gboardpatches.extension.lanftp.android;
import java.io.IOException;
import java.net.InetAddress;
import org.junit.*;
import static org.junit.Assert.*;
public final class LanFtpLocalNetworkPreflightTest {
    @Test public void loopbackCannotPassLanListenerPreflight() throws Exception {
        try {
            LanFtpLocalNetworkPreflight.verifyLanListenerAllowed(InetAddress.getLoopbackAddress()); fail("Expected loopback preflight rejection");
        } catch (IOException expected) { assertTrue(expected.getMessage().contains("private Wi-Fi")); }
    }
}
