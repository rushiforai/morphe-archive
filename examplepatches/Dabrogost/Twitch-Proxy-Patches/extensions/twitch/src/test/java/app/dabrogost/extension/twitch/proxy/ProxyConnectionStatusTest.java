package app.dabrogost.extension.twitch.proxy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public final class ProxyConnectionStatusTest {
    private boolean prevEnabled;
    private String prevUrl;

    @Before
    public void setUp() {
        prevEnabled = ProxyConfig.isEnabledFlag();
        prevUrl = ProxyConfig.getConfiguredUrl();
        ProxyConnectionStatus.resetForTesting();
        ProxyConfig.saveSettings(false, "");
    }

    @After
    public void tearDown() {
        ProxyConnectionStatus.resetForTesting();
        ProxyConfig.saveSettings(prevEnabled, prevUrl);
    }

    @Test
    public void configLifecycleTransitionsBetweenDisabledStandbyConnectedError() {
        List<ProxyConnectionStatus.State> observed = new ArrayList<>();
        ProxyConnectionStatus.Listener listener = snapshot -> observed.add(snapshot.state);
        ProxyConnectionStatus.addListener(listener);

        assertEquals(ProxyConnectionStatus.State.DISABLED, ProxyConnectionStatus.getSnapshot().state);

        ProxyConfig.saveSettings(true, "https://proxy.example.com:443");
        ProxyConfig.ParsedProxy active = ProxyConfig.getActiveProxy();
        assertEquals(ProxyConnectionStatus.State.STANDBY, ProxyConnectionStatus.getSnapshot().state);
        assertEquals("proxy.example.com", ProxyConnectionStatus.getSnapshot().proxyHost);
        assertEquals("HTTPS", ProxyConnectionStatus.getSnapshot().protocolLabel);

        ProxyConnectionStatus.recordSuccess(active);
        assertEquals(ProxyConnectionStatus.State.CONNECTED, ProxyConnectionStatus.getSnapshot().state);

        // Repeated success on the same proxy must not spam listeners
        ProxyConnectionStatus.recordSuccess(active);

        ProxyConnectionStatus.recordFailure(active, new SocketTimeoutException("connect timed out"));
        assertEquals(ProxyConnectionStatus.State.ERROR, ProxyConnectionStatus.getSnapshot().state);
        assertEquals("connect timed out", ProxyConnectionStatus.getSnapshot().errorSummary);

        // Recovering returns to CONNECTED
        ProxyConnectionStatus.recordSuccess(active);
        assertEquals(ProxyConnectionStatus.State.CONNECTED, ProxyConnectionStatus.getSnapshot().state);
        assertNull(ProxyConnectionStatus.getSnapshot().errorSummary);

        // Disabling clears to DISABLED
        ProxyConfig.saveSettings(false, "https://proxy.example.com:443");
        assertEquals(ProxyConnectionStatus.State.DISABLED, ProxyConnectionStatus.getSnapshot().state);

        assertEquals(
                java.util.Arrays.asList(
                        ProxyConnectionStatus.State.STANDBY,
                        ProxyConnectionStatus.State.CONNECTED,
                        ProxyConnectionStatus.State.ERROR,
                        ProxyConnectionStatus.State.CONNECTED,
                        ProxyConnectionStatus.State.DISABLED
                ),
                observed
        );
    }

    @Test
    public void ignoresCanceledErrorsAndStaleProxyCompletions() {
        ProxyConfig.saveSettings(true, "https://proxy-a.example.com:443");
        ProxyConfig.ParsedProxy proxyA = ProxyConfig.getActiveProxy();
        ProxyConnectionStatus.recordSuccess(proxyA);
        assertEquals(ProxyConnectionStatus.State.CONNECTED, ProxyConnectionStatus.getSnapshot().state);

        // Canceled call must not flip CONNECTED -> ERROR
        ProxyConnectionStatus.recordFailure(proxyA, new IOException("Canceled"));
        ProxyConnectionStatus.recordFailure(proxyA, new IOException("Socket closed"));
        assertEquals(ProxyConnectionStatus.State.CONNECTED, ProxyConnectionStatus.getSnapshot().state);

        // Switching proxy resets to STANDBY and ignores stale completion/failure from proxyA
        ProxyConfig.saveSettings(true, "socks5h://proxy-b.example.com:1080");
        assertEquals(ProxyConnectionStatus.State.STANDBY, ProxyConnectionStatus.getSnapshot().state);
        assertEquals("SOCKS5H", ProxyConnectionStatus.getSnapshot().protocolLabel);

        ProxyConnectionStatus.recordSuccess(proxyA);
        ProxyConnectionStatus.recordFailure(proxyA, new IOException("old tunnel died"));
        assertEquals(ProxyConnectionStatus.State.STANDBY, ProxyConnectionStatus.getSnapshot().state);
    }
}
