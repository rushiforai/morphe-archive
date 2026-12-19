package app.spicetify.extension.spotify.extensions;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.view.View;
import android.view.ViewGroup;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class AdblockifyTest {
    private final Context context = RuntimeEnvironment.getApplication();
    private FakeAudio audio;
    private AtomicLong now;
    private PlayerBridgeTest.FakeRouter router;

    @Before
    public void setUp() {
        Extensions.preferences(context).edit().clear().commit();
        context.deleteSharedPreferences("spicetify_extensions");
        Extensions.setAppContext(context);
        router = new PlayerBridgeTest.FakeRouter();
        PlayerBridge.attach(router);
        audio = new FakeAudio();
        now = new AtomicLong(100_000L);
        Adblockify.setTestHooks(audio, now::get);
        Extensions.setOn(context, Extensions.ADBLOCKIFY, false);
        Adblockify.setMuteAdsEnabled(context, true);
        Adblockify.setCosmosEnabled(context, true);
        Adblockify.setSkipAdsEnabled(context, false);
        Adblockify.resetCountersForTest();
    }

    @After
    public void tearDown() {
        Extensions.setOn(context, Extensions.ADBLOCKIFY, false);
        Adblockify.setTestHooks(null, null);
        PlayerBridgeTest.attachRouter(false);
    }

    @Test
    public void registersExactDesktopMarketplaceKey() {
        assertEquals(Extensions.ADBLOCKIFY, Extensions.port("rxri/spicetify-extensions/adblock/adblock.js"));
        assertEquals(Extensions.ADBLOCKIFY, Extensions.port("RXRI/spicetify-extensions/Adblock/ADBLOCK.JS"));
        assertTrue(Extensions.hostsPort("rxri/spicetify-extensions"));
        assertFalse(Extensions.androidOnly().contains(Extensions.ADBLOCKIFY));
    }

    @Test
    public void parsesSlotsFromArrayOrObjectShapes() {
        assertEquals(Arrays.asList("preroll", "marquee", "app-open"),
                Adblockify.parseSlotIds("[{\"slotId\":\"preroll\"},{\"slot_id\":\"marquee\"},\"app-open\"]"));
        assertEquals(Arrays.asList("embedded-npv", "stream"),
                Adblockify.parseSlotIds("{\"adSlots\":[{\"slotId\":\"embedded-npv\"},{\"id\":\"stream\"}]}"));
        assertEquals(Collections.singletonList("midroll"),
                Adblockify.parseSlotIds("{\"slots\":[{\"slot_id\":\"midroll\"}]}"));
        assertTrue(Adblockify.parseSlotIds("").isEmpty());
        assertTrue(Adblockify.parseSlotIds("not json").isEmpty());
    }

    @Test
    public void mutesDuringAdsAndRestoresWhenTrackResumes() throws Exception {
        Adblockify.setCosmosEnabled(context, false);
        Extensions.setOn(context, Extensions.ADBLOCKIFY, true);

        PlayerBridgeTest.FakeRequest stream = router.only();
        assertEquals("SUB", stream.action);

        stream.callback.onResponse(200, PlayerStates.of("spotify:ad:1").advertisement(true).bytes());
        PlayerBridgeTest.awaitBridge();
        assertTrue(audio.muted);
        assertEquals(Arrays.asList(true), audio.transitions);
        assertTrue(Extensions.latestStatus(Extensions.ADBLOCKIFY).contains("Muting ad"));

        stream.callback.onResponse(200, PlayerStates.of("spotify:track:1").advertisement(false).bytes());
        PlayerBridgeTest.awaitBridge();
        assertFalse(audio.muted);
        assertEquals(Arrays.asList(true, false), audio.transitions);
        assertTrue(Extensions.latestStatus(Extensions.ADBLOCKIFY).contains("Muted 1 ad"));
    }

    @Test
    public void doesNotUnmuteIfUserAlreadyMutedMediaBeforeAd() throws Exception {
        Adblockify.setCosmosEnabled(context, false);
        audio.muted = true;
        Extensions.setOn(context, Extensions.ADBLOCKIFY, true);

        PlayerBridgeTest.FakeRequest stream = router.only();
        stream.callback.onResponse(200, PlayerStates.of("spotify:ad:2").advertisement(true).bytes());
        PlayerBridgeTest.awaitBridge();
        assertTrue(audio.muted);
        assertTrue("should not touch user mute", audio.transitions.isEmpty());

        stream.callback.onResponse(200, PlayerStates.of("spotify:track:2").advertisement(false).bytes());
        PlayerBridgeTest.awaitBridge();
        assertTrue("must keep user's original mute", audio.muted);
        assertTrue(audio.transitions.isEmpty());
    }

    @Test
    public void turningOffExtensionWhileAdPlaysRestoresVolume() throws Exception {
        Adblockify.setCosmosEnabled(context, false);
        Extensions.setOn(context, Extensions.ADBLOCKIFY, true);
        router.only().callback.onResponse(200, PlayerStates.of("spotify:ad:3").advertisement(true).bytes());
        PlayerBridgeTest.awaitBridge();
        assertTrue(audio.muted);

        Extensions.setOn(context, Extensions.ADBLOCKIFY, false);
        assertFalse(audio.muted);
        assertEquals("Off", Extensions.latestStatus(Extensions.ADBLOCKIFY));
    }

    @Test
    public void sendsCosmosPlaytimeAndSlotsRequestsOnEnableAndHandlesErrors() throws Exception {
        Extensions.setOn(context, Extensions.ADBLOCKIFY, true);
        PlayerBridgeTest.awaitBridge();

        PlayerBridgeTest.FakeRequest sub = router.next();
        assertEquals("SUB", sub.action);
        PlayerBridgeTest.FakeRequest playtime = router.next();
        assertEquals("POST", playtime.action);
        assertEquals(Adblockify.PLAYTIME_URI, playtime.uri);
        assertEquals("{\"value\":-100000000000}", new String(playtime.body, UTF_8));

        playtime.callback.onResponse(200, new byte[0]);
        PlayerBridgeTest.FakeRequest slots = router.next();
        assertEquals("GET", slots.action);
        assertEquals(Adblockify.SLOTS_URI, slots.uri);

        slots.callback.onResponse(200, "{\"adSlots\":[{\"slotId\":\"preroll\"},{\"slotId\":\"marquee\"}]}".getBytes(UTF_8));
        PlayerBridgeTest.awaitBridge();
        assertTrue(Extensions.latestStatus(Extensions.ADBLOCKIFY).contains("playtime reset ok, 2 slot(s)"));
    }

    @Test
    public void optionalSkipSendsAtMostOncePerAdUidAndRespectsForbidden() throws Exception {
        Adblockify.setCosmosEnabled(context, false);
        Adblockify.setSkipAdsEnabled(context, true);
        Extensions.setOn(context, Extensions.ADBLOCKIFY, true);

        PlayerBridgeTest.FakeRequest stream = router.next();
        byte[] adState = PlayerStates.of("spotify:ad:4").advertisement(true).bytes();
        stream.callback.onResponse(200, adState);
        PlayerBridgeTest.FakeRequest skip = router.next();
        assertEquals("sp://esperanto/spotify.player.esperanto.proto.ContextPlayer/SkipNext", skip.uri);
        skip.callback.onResponse(200, new byte[] {0x08, 0x01}); // FORBIDDEN

        // Same ad update arrives again -> must not spam SkipNext.
        stream.callback.onResponse(200, adState);
        PlayerBridgeTest.awaitBridge();
        assertEquals(2, router.requests.size());
        assertTrue(Extensions.latestStatus(Extensions.ADBLOCKIFY).contains("skip refused by Spotify"));
    }

    @Test
    public void settingsRowsToggleOptionsAndRestoreMuteImmediately() throws Exception {
        Adblockify.setCosmosEnabled(context, false);
        Extensions.setOn(context, Extensions.ADBLOCKIFY, true);
        router.only().callback.onResponse(200, PlayerStates.of("spotify:ad:5").advertisement(true).bytes());
        PlayerBridgeTest.awaitBridge();
        assertTrue(audio.muted);

        LinearLayout rows = new LinearLayout(context);
        LinearLayout whileOn = new LinearLayout(context);
        Extensions.settingsRows(Extensions.ADBLOCKIFY, rows, whileOn);

        Switch muteToggle = findSwitch(rows, "Mute audio ads");
        assertTrue(muteToggle.isChecked());
        muteToggle.performClick();
        assertFalse(Adblockify.isMuteAdsEnabled(context));
        assertFalse("toggling mute off restores volume immediately", audio.muted);
    }

    @Test
    public void androidAudioControllerDoesNotCrashUnderRobolectric() {
        assertFalse(Adblockify.ANDROID_AUDIO.isMusicMuted(context));
        assertTrue(Adblockify.ANDROID_AUDIO.setMusicMuted(context, true));
        assertTrue(Adblockify.ANDROID_AUDIO.setMusicMuted(context, false));
    }

    private static Switch findSwitch(View root, String prefix) {
        if (root instanceof Switch && root.getContentDescription() != null
                && root.getContentDescription().toString().startsWith(prefix)) {
            return (Switch) root;
        }
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                Switch found = findSwitch(group.getChildAt(i), prefix);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static final class FakeAudio implements Adblockify.AudioController {
        boolean muted;
        final List<Boolean> transitions = new ArrayList<>();

        @Override
        public boolean isMusicMuted(Context context) {
            return muted;
        }

        @Override
        public boolean setMusicMuted(Context context, boolean mute) {
            muted = mute;
            transitions.add(mute);
            return true;
        }
    }
}
