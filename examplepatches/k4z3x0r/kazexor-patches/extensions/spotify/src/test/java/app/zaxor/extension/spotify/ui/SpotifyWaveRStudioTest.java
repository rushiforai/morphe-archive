package app.zaxor.extension.spotify.ui;

import org.junit.Before;
import org.junit.Test;

import java.net.Proxy;
import java.net.URI;
import java.util.List;

import app.zaxor.extension.spotify.SpotifyPatchFeature;
import app.zaxor.extension.spotify.SpotifySettings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SpotifyWaveRStudioTest {

    @Before
    public void setUp() {
        SpotifySettings.clearForTests();
    }

    @Test
    public void trackNotesVaultAndProxyLanBypassWorkCleanly() throws Exception {
        assertTrue(SpotifyWaveRStudio.addTrackNote("Midnight City", "M83", "Synth chorus at 2:10"));
        assertEquals(1, SpotifyWaveRStudio.listTrackNotes().size());
        assertTrue(SpotifyWaveRStudio.exportNotesPlainText().contains("Midnight City"));

        SpotifySettings.markApplied("per_app_proxy_router");
        SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.PER_APP_PROXY_ROUTER, true);
        SpotifyWaveRStudio.configureProxy("socks", "10.9.8.7", 1080);

        List<Proxy> ext = SpotifyWaveRStudio.resolveProxy(new URI("https://api.spotify.com/"), null);
        assertEquals(Proxy.Type.SOCKS, ext.get(0).type());
        assertTrue(SpotifyWaveRStudio.isLanOrLocalHost("192.168.0.15"));
        assertTrue(SpotifyWaveRStudio.isLanOrLocalHost("127.0.0.1"));
        assertFalse(SpotifyWaveRStudio.isLanOrLocalHost("api.spotify.com"));
        List<Proxy> lan = SpotifyWaveRStudio.resolveProxy(new URI("http://192.168.0.15:4070/"), null);
        assertEquals(Proxy.NO_PROXY, lan.get(0));
    }
}
