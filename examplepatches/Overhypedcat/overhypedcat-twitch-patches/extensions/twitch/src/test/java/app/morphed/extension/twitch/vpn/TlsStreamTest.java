package app.morphed.extension.twitch.vpn;

import static org.junit.Assert.assertNotSame;

import org.junit.Test;

import javax.net.ssl.SSLContext;

/** The tunnel's TLS sessions are its own. */
public class TlsStreamTest {
    @Test
    public void eachTunnelHasItsOwnSessionsApartFromTheApps() throws Exception {
        SSLContext one = TlsStream.newContext();
        SSLContext other = TlsStream.newContext();
        assertNotSame(one.getClientSessionContext(), other.getClientSessionContext());
        assertNotSame(SSLContext.getDefault().getClientSessionContext(), one.getClientSessionContext());
    }
}
