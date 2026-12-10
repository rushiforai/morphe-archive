package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import android.os.SystemClock;
import android.view.View;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** P19: the native player waits for the network, and a stall plays only the sound until the picture can come back. */
public class WeakNetworkTest {
    private PlayerFixture fixture;
    private MockedStatic<WeakNetwork> ivs;
    private MockedStatic<VodChapters> chapters;
    /** Whether Twitch's video player shows what plays (null: as the length says, like the tests before Q12-R2). */
    private Boolean videoPlayer;
    private MockedStatic<SystemClock> clock;
    /** A video's length: the player waits for the network only while it plays a video. */
    private static final long VIDEO = 3_600_000;
    private long now = 100_000;
    private final Object player = new Object();
    private Object wrapper;
    private final Object media = new Object();
    private final Object audio = new Object();
    private final Object hd = new Object();
    private final Object resume = new Object();
    private final Object none = new Object();
    private final Set<Object> qualities = new LinkedHashSet<>(Arrays.asList(hd, audio));
    private View view;
    private Object playing;
    private boolean auto;
    private String state = "PLAYING";

    @Before
    public void start() {
        fixture = new PlayerFixture();
        reset();
        Switches.set(Features.PLAYBACK_WEAK_NETWORK, true);
        clock = mockStatic(SystemClock.class);
        clock.when(SystemClock::uptimeMillis).thenAnswer(call -> now);
        chapters = mockStatic(VodChapters.class, CALLS_REAL_METHODS);
        chapters.when(() -> VodChapters.videoOf(any())).thenAnswer(call -> {
            boolean video = videoPlayer != null ? videoPlayer : !OnScreen.live(call.getArgument(0));
            if (!video) throw new ClassCastException("a live stream's presenter");
            return new Object();
        });
        ivs = mockStatic(WeakNetwork.class, CALLS_REAL_METHODS);
        ivs.when(WeakNetwork::resume).thenReturn(resume);
        ivs.when(WeakNetwork::none).thenReturn(none);
        ivs.when(() -> WeakNetwork.qualities(media)).thenReturn(qualities);
        ivs.when(() -> WeakNetwork.name(hd)).thenReturn("720p60");
        ivs.when(() -> WeakNetwork.name(audio)).thenReturn("audio_only");
        ivs.when(() -> WeakNetwork.width(hd)).thenReturn(1280);
        ivs.when(() -> WeakNetwork.height(hd)).thenReturn(720);
        playing = hd;
        ivs.when(() -> WeakNetwork.quality(media)).thenAnswer(call -> playing);
        ivs.when(() -> WeakNetwork.autoQuality(media)).thenAnswer(call -> auto);
        ivs.when(() -> WeakNetwork.setQuality(eq(media), any(), anyBoolean())).thenAnswer(call -> {
            playing = call.getArgument(1);
            auto = false;
            return null;
        });
        ivs.when(() -> WeakNetwork.setAutoQuality(eq(media), anyBoolean())).thenAnswer(call -> {
            auto = call.getArgument(1);
            return null;
        });
        view = fixture.theatreView();
        wrapper = fixture.onScreen(player, view, media, VIDEO);
        fixture.events.when(() -> PlayerEvents.stateOf(media)).thenAnswer(call -> state);
        // The player has been on screen a while (the first test starts before it is).
        PlayerFixture.write(WeakNetwork.class, "watched", new WeakReference<>(wrapper));
    }

    @After
    public void stop() {
        ivs.close();
        chapters.close();
        clock.close();
        reset();
        fixture.close();
    }

    private static void reset() {
        PlayerFixture.write(WeakNetwork.class, "loadedAt", 0L);
        PlayerFixture.write(WeakNetwork.class, "watched", new WeakReference<>(null));
        PlayerFixture.write(WeakNetwork.class, "resumes", false);
        PlayerFixture.write(WeakNetwork.class, "dropped", new WeakReference<>(null));
        PlayerFixture.write(WeakNetwork.class, "before", null);
        PlayerFixture.write(WeakNetwork.class, "droppedAt", 0L);
        PlayerFixture.write(WeakNetwork.class, "stalledSince", 0L);
        PlayerFixture.write(WeakNetwork.class, "restoredAt", -WeakNetwork.RELAPSE_MILLIS);
        PlayerFixture.write(WeakNetwork.class, "wait", WeakNetwork.WAIT_MILLIS);
        PlayerFixture.write(AudioOnly.class, "wanted", false);
    }

    /** The player on screen ticks every two seconds until [millis] passed. */
    private void ticks(long millis) {
        for (long end = now + millis; now < end; now += OnScreen.TICK_MILLIS) WeakNetwork.tick(player, view);
        WeakNetwork.tick(player, view);
    }

    private long waitNow() {
        return (Long) PlayerFixture.read(WeakNetwork.class, "wait");
    }

    @Test
    public void thePlayerOnScreenWaitsForTheNetworkAndOffGivesTwitchsNoneBack() {
        PlayerFixture.write(WeakNetwork.class, "watched", new WeakReference<>(null));
        // A native player that isn't on screen (an ad's, a feed preview's) loads: Twitch's NONE stays.
        WeakNetwork.loading(wrapper);
        WeakNetwork.loading(null);
        ivs.verify(() -> WeakNetwork.setRecovery(any(), any()), never());
        ticks(OnScreen.TICK_MILLIS);
        ivs.verify(() -> WeakNetwork.setRecovery(media, resume), times(1));
        // A load may bring a live stream: Twitch's NONE until the next tick reads what plays (Q12-R2).
        WeakNetwork.loading(wrapper);
        ivs.verify(() -> WeakNetwork.setRecovery(media, none), times(1));
        ivs.verify(() -> WeakNetwork.setRecovery(any(), any()), times(2));
        Switches.set(Features.PLAYBACK_WEAK_NETWORK, false);
        WeakNetwork.tick(player, view);
        ivs.verify(() -> WeakNetwork.setRecovery(media, none));
        WeakNetwork.tick(player, view);
        WeakNetwork.loading(wrapper);
        WeakNetwork.loading(new Object());
        ivs.verify(() -> WeakNetwork.setRecovery(any(), any()), times(2));
        // On again: the next tick waits for the network without a load.
        Switches.set(Features.PLAYBACK_WEAK_NETWORK, true);
        WeakNetwork.tick(player, view);
        ivs.verify(() -> WeakNetwork.setRecovery(media, resume), times(2));
        // Off at a load gives it back too.
        Switches.set(Features.PLAYBACK_WEAK_NETWORK, false);
        WeakNetwork.loading(wrapper);
        ivs.verify(() -> WeakNetwork.setRecovery(media, none), times(2));
        // Another player comes on screen: the last one gets Twitch's NONE back, and a released one is never touched.
        Switches.set(Features.PLAYBACK_WEAK_NETWORK, true);
        WeakNetwork.tick(player, view);
        Object other = new Object();
        Object next = fixture.onScreen(player, view, other, VIDEO);
        WeakNetwork.tick(player, view);
        ivs.verify(() -> WeakNetwork.setRecovery(media, none), times(3));
        ivs.verify(() -> WeakNetwork.setRecovery(other, resume));
        fixture.events.when(() -> PlayerEvents.mediaOf(next)).thenReturn(null);
        Switches.set(Features.PLAYBACK_WEAK_NETWORK, false);
        WeakNetwork.tick(player, view);
        ivs.verify(() -> WeakNetwork.setRecovery(other, none), never());
        // A player that isn't IVS's is left alone.
        Switches.set(Features.PLAYBACK_WEAK_NETWORK, true);
        fixture.events.when(() -> PlayerEvents.mediaOf(next)).thenThrow(new ClassCastException("not IVS"));
        WeakNetwork.tick(player, view);
        WeakNetwork.tick(null, view);
        assertFalse(Guard.failed(Features.PLAYBACK_WEAK_NETWORK));
        fixture.events.when(() -> PlayerEvents.mediaOf(any())).thenThrow(new IllegalStateException("released"));
        WeakNetwork.tick(player, view);
        assertTrue(Guard.failed(Features.PLAYBACK_WEAK_NETWORK));
    }

    @Test
    public void anAdsOrAPreviewsPlayerIsNeverSetToWaitAndItsLoadDoesntHoldTheWatch() {
        Object ad = new Object();
        Object adMedia = new Object();
        fixture.events.when(() -> PlayerEvents.mediaOf(ad)).thenReturn(adMedia);
        PlayerFixture.write(WeakNetwork.class, "watched", new WeakReference<>(null));
        ticks(WeakNetwork.LOAD_MILLIS);
        // The stream stalls, and an ad's player loads meanwhile (a client-side ad, a feed preview): the watch goes on.
        state = "BUFFERING";
        now += OnScreen.TICK_MILLIS;
        WeakNetwork.tick(player, view);
        WeakNetwork.loading(ad);
        ticks(WeakNetwork.STALL_MILLIS);
        assertSame(audio, playing);
        // Off: the player on screen gets Twitch's NONE back, and the ad's player was never touched.
        Switches.set(Features.PLAYBACK_WEAK_NETWORK, false);
        WeakNetwork.tick(player, view);
        ivs.verify(() -> WeakNetwork.setRecovery(media, none));
        ivs.verify(() -> WeakNetwork.setRecovery(eq(adMedia), any()), never());
        assertNull(((WeakReference<?>) PlayerFixture.read(WeakNetwork.class, "watched")).get());
    }

    @Test
    public void withNoNetworkAtAllTheVideoWaitsForItAndIsNotDroppedToItsSound() {
        // Q12-new-1: a video in flight mode for 20 s was switched to its sound, whose fetch failed, and stood still for good.
        android.net.ConnectivityManager connectivity = org.mockito.Mockito.mock(android.net.ConnectivityManager.class);
        org.mockito.Mockito.when(view.getContext().getSystemService(android.content.Context.CONNECTIVITY_SERVICE)).thenReturn(connectivity);
        ticks(WeakNetwork.LOAD_MILLIS);
        state = "BUFFERING";
        ticks(2 * WeakNetwork.STALL_MILLIS);
        assertSame(hd, playing);
        // A network Android could not reach out through (a Wi-Fi's login page, one with no way out): the same (QA 1.1.0, Q13b).
        android.net.Network network = org.mockito.Mockito.mock(android.net.Network.class);
        android.net.NetworkCapabilities can = org.mockito.Mockito.mock(android.net.NetworkCapabilities.class);
        org.mockito.Mockito.when(connectivity.getActiveNetwork()).thenReturn(network);
        org.mockito.Mockito.when(connectivity.getNetworkCapabilities(network)).thenReturn(can);
        ticks(2 * WeakNetwork.STALL_MILLIS);
        assertSame(hd, playing);
        // A network that reaches out, but too weak for the picture: the sound plays.
        org.mockito.Mockito.when(can.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_VALIDATED)).thenReturn(true);
        ticks(WeakNetwork.STALL_MILLIS + OnScreen.TICK_MILLIS);
        assertSame(audio, playing);
        // The wait goes by in a tunnel, the sound still playing from what came: the picture isn't asked for with no
        // network to come from (QA 1.1.0, Q13b), and comes once there is one.
        org.mockito.Mockito.when(connectivity.getActiveNetwork()).thenReturn(null);
        state = "PLAYING";
        ticks(waitNow() + OnScreen.TICK_MILLIS);
        assertSame(audio, playing);
        org.mockito.Mockito.when(connectivity.getActiveNetwork()).thenReturn(network);
        ticks(OnScreen.TICK_MILLIS);
        assertSame(hd, playing);
    }

    @Test
    public void aLiveStreamKeepsTwitchsNoneSoTwitchLoadsItAgainOnceTheSignalIsBack() {
        // Q8-8: a live stream that waited for the network after a 20 second gap played its sound on a picture that
        // stood still for good; Twitch's NONE makes Twitch load it again.
        PlayerFixture.write(WeakNetwork.class, "watched", new WeakReference<>(null));
        fixture.onScreen(player, view, media, 0);
        ticks(4 * OnScreen.TICK_MILLIS);
        ivs.verify(() -> WeakNetwork.setRecovery(any(), any()), never());
        // A video's length is known once it has loaded: then it waits for the network, and turned live it gets NONE back.
        fixture.events.when(() -> PlayerEvents.durationOf(media)).thenReturn(VIDEO);
        ticks(OnScreen.TICK_MILLIS);
        ivs.verify(() -> WeakNetwork.setRecovery(media, resume), times(1));
        fixture.events.when(() -> PlayerEvents.durationOf(media)).thenReturn(0L);
        ticks(OnScreen.TICK_MILLIS);
        ivs.verify(() -> WeakNetwork.setRecovery(media, none), times(1));
        // Off, a live stream it never set is left as Twitch has it.
        Switches.set(Features.PLAYBACK_WEAK_NETWORK, false);
        WeakNetwork.tick(player, view);
        ivs.verify(() -> WeakNetwork.setRecovery(any(), any()), times(2));
    }

    @Test
    public void twitchsLoadAfterTheSignalCameBackPutsThePictureBack() {
        // The stall played the sound only; then Twitch loads the stream again (its own reload, once the signal is back).
        ticks(WeakNetwork.LOAD_MILLIS);
        state = "BUFFERING";
        ticks(WeakNetwork.STALL_MILLIS + OnScreen.TICK_MILLIS);
        assertSame(audio, playing);
        WeakNetwork.loading(wrapper);
        assertSame(hd, playing);
        assertNull(((WeakReference<?>) PlayerFixture.read(WeakNetwork.class, "dropped")).get());
        // A load of a player that plays what the viewer picked keeps it.
        playing = audio;
        WeakNetwork.loading(wrapper);
        assertSame(audio, playing);
    }

    @Test
    public void whatPlaysIsReadFromTwitchsOwnPlayerNotFromItsLength() {
        // Q12-R2: an ad of a live stream has a length; the live stream's player keeps Twitch's NONE all the same.
        PlayerFixture.write(WeakNetwork.class, "watched", new WeakReference<>(null));
        videoPlayer = false;
        ticks(3 * OnScreen.TICK_MILLIS);
        ivs.verify(() -> WeakNetwork.setRecovery(any(), any()), never());
        videoPlayer = true;
        fixture.events.when(() -> PlayerEvents.durationOf(media)).thenReturn(0L);
        WeakNetwork.tick(player, view);
        ivs.verify(() -> WeakNetwork.setRecovery(media, resume));
        // A video turned into a live stream on the same player: NONE at its load, and the next tick keeps it.
        videoPlayer = false;
        WeakNetwork.loading(wrapper);
        ivs.verify(() -> WeakNetwork.setRecovery(media, none));
        ticks(2 * OnScreen.TICK_MILLIS);
        ivs.verify(() -> WeakNetwork.setRecovery(any(), any()), times(2));
        // Where video chapters, which reads Twitch's video player, isn't in, the length says it.
        PlayerFixture.write(PlayerEvents.class, "patched", io.github.sabopura.violatv.core.Patched.parse(
                "{\"twitch\":\"32.2.0\",\"applied\":{\"player.hooks\":[]},\"skipped\":{}}"));
        assertFalse(WeakNetwork.video(player));
        fixture.events.when(() -> PlayerEvents.durationOf(media)).thenReturn(VIDEO);
        assertTrue(WeakNetwork.video(player));
    }

    @Test
    public void aLoadPutsThePictureBackOnlyWhereItCanComeAndKeepsTheDropElse() {
        // Q12-R2: a load while Audio only holds (mobile data, face down) or out of sight kept no picture back.
        ticks(WeakNetwork.LOAD_MILLIS);
        state = "BUFFERING";
        ticks(WeakNetwork.STALL_MILLIS + OnScreen.TICK_MILLIS);
        assertSame(audio, playing);
        Switches.set(Features.PLAYBACK_AUDIO_ONLY, true);
        PlayerFixture.write(AudioOnly.class, "wanted", true);
        WeakNetwork.loading(wrapper);
        assertSame("Audio only holds: the sound stays", audio, playing);
        assertSame(media, ((WeakReference<?>) PlayerFixture.read(WeakNetwork.class, "dropped")).get());
        PlayerFixture.write(AudioOnly.class, "wanted", false);
        when(view.getWindowVisibility()).thenReturn(View.GONE);
        WeakNetwork.loading(wrapper);
        assertSame("out of sight: the sound stays", audio, playing);
        // IVS knows no qualities at the load (after an error): the drop is kept too.
        when(view.getWindowVisibility()).thenReturn(View.VISIBLE);
        ivs.when(() -> WeakNetwork.qualities(media)).thenReturn(new LinkedHashSet<>());
        WeakNetwork.loading(wrapper);
        assertSame(media, ((WeakReference<?>) PlayerFixture.read(WeakNetwork.class, "dropped")).get());
        // Then the picture comes back once it can, after the wait.
        ivs.when(() -> WeakNetwork.qualities(media)).thenReturn(qualities);
        state = "PLAYING";
        ticks(WeakNetwork.WAIT_MILLIS + OnScreen.TICK_MILLIS);
        assertSame(hd, playing);
    }

    @Test
    public void offAtALoadPutsThePictureBack() {
        // Q12-R2: switched off while only the sound played, a load before the next tick left the sound only.
        ticks(WeakNetwork.LOAD_MILLIS);
        state = "BUFFERING";
        ticks(WeakNetwork.STALL_MILLIS + OnScreen.TICK_MILLIS);
        assertSame(audio, playing);
        Switches.set(Features.PLAYBACK_WEAK_NETWORK, false);
        WeakNetwork.loading(wrapper);
        assertSame(hd, playing);
        assertNull(((WeakReference<?>) PlayerFixture.read(WeakNetwork.class, "dropped")).get());
    }

    @Test
    public void aStallPlaysTheSoundUntilThePictureCanComeBack() {
        WeakNetwork.loading(wrapper);
        state = "BUFFERING";
        // A load buffers on its own at first.
        ticks(WeakNetwork.LOAD_MILLIS - OnScreen.TICK_MILLIS);
        assertSame(hd, playing);
        ticks(WeakNetwork.STALL_MILLIS + OnScreen.TICK_MILLIS);
        assertSame(audio, playing);
        // Not smooth: what the stall buffered of the picture goes, so IVS fetches the sound at once.
        ivs.verify(() -> WeakNetwork.setQuality(media, audio, false));
        assertEquals("Weak connection: audio only for now. The video comes back by itself.", fixture.notes.get(0));
        // The sound plays for the wait, then the quality it played comes back.
        state = "PLAYING";
        ticks(WeakNetwork.WAIT_MILLIS - 2 * OnScreen.TICK_MILLIS);
        assertSame(audio, playing);
        ticks(2 * OnScreen.TICK_MILLIS);
        assertSame(hd, playing);
        assertEquals("The video is back", fixture.notes.get(1));
        // It stalls again soon after: the sound plays twice as long.
        state = "BUFFERING";
        ticks(WeakNetwork.STALL_MILLIS);
        assertSame(audio, playing);
        assertEquals(2 * WeakNetwork.WAIT_MILLIS, waitNow());
        state = "PLAYING";
        ticks(WeakNetwork.WAIT_MILLIS);
        assertSame(audio, playing);
        ticks(WeakNetwork.WAIT_MILLIS);
        assertSame(hd, playing);
        // A stall long after starts from the first wait again.
        ticks(WeakNetwork.RELAPSE_MILLIS);
        state = "BUFFERING";
        ticks(WeakNetwork.STALL_MILLIS);
        assertEquals(WeakNetwork.WAIT_MILLIS, waitNow());
    }

    @Test
    public void theOldQualityToldRightAfterTheDropIsNoPickOfTheViewers() {
        state = "BUFFERING";
        ticks(WeakNetwork.STALL_MILLIS);
        assertSame(audio, playing);
        // IVS tells the quality it switches from until the sound arrives: that is not the viewer picking it.
        playing = hd;
        ticks(2 * WeakNetwork.STALL_MILLIS);
        playing = audio;
        state = "PLAYING";
        ticks(WeakNetwork.WAIT_MILLIS);
        assertSame(hd, playing);
        assertEquals(Arrays.asList("Weak connection: audio only for now. The video comes back by itself.", "The video is back"),
                fixture.notes);
    }

    @Test
    public void anotherStreamOrANewLoadStartsFromTheFirstWait() {
        state = "BUFFERING";
        ticks(WeakNetwork.STALL_MILLIS);
        state = "PLAYING";
        ticks(WeakNetwork.WAIT_MILLIS);
        state = "BUFFERING";
        ticks(WeakNetwork.STALL_MILLIS);
        assertEquals(2 * WeakNetwork.WAIT_MILLIS, waitNow());
        // The viewer goes to another stream in the same player: its first stall waits the first time, not twice as long.
        WeakNetwork.loading(wrapper);
        assertEquals(WeakNetwork.WAIT_MILLIS, waitNow());
        assertEquals(-WeakNetwork.RELAPSE_MILLIS, (long) (Long) PlayerFixture.read(WeakNetwork.class, "restoredAt"));
        playing = hd;
        ticks(WeakNetwork.LOAD_MILLIS + WeakNetwork.STALL_MILLIS);
        assertSame(audio, playing);
        assertEquals(WeakNetwork.WAIT_MILLIS, waitNow());
        // So does another player on screen.
        state = "PLAYING";
        ticks(WeakNetwork.WAIT_MILLIS);
        state = "BUFFERING";
        ticks(WeakNetwork.STALL_MILLIS);
        assertEquals(2 * WeakNetwork.WAIT_MILLIS, waitNow());
        fixture.onScreen(player, view, media, 0);
        WeakNetwork.tick(player, view);
        assertEquals(WeakNetwork.WAIT_MILLIS, waitNow());
    }

    @Test
    public void thePictureComesBackOnlyWhileTheSoundPlaysOnAScreenThatShows() {
        state = "BUFFERING";
        ticks(WeakNetwork.STALL_MILLIS);
        assertSame(audio, playing);
        // The signal is gone for good (IVS waits, idle), or the viewer paused (ready): the picture waits, without a note.
        state = "IDLE";
        ticks(WeakNetwork.WAIT_MILLIS);
        state = "READY";
        ticks(WeakNetwork.WAIT_MILLIS);
        assertSame(audio, playing);
        assertEquals(1, fixture.notes.size());
        // The screen is off, the sound plays in the background: the picture waits for the screen.
        state = "PLAYING";
        when(view.getWindowVisibility()).thenReturn(View.GONE);
        ticks(WeakNetwork.WAIT_MILLIS);
        assertSame(audio, playing);
        when(view.getWindowVisibility()).thenReturn(View.VISIBLE);
        ticks(OnScreen.TICK_MILLIS);
        assertSame(hd, playing);
        // Out of sight, a stall drops nothing either.
        ticks(WeakNetwork.RELAPSE_MILLIS);
        when(view.getWindowVisibility()).thenReturn(View.INVISIBLE);
        state = "BUFFERING";
        ticks(2 * WeakNetwork.STALL_MILLIS);
        assertSame(hd, playing);
    }

    @Test
    public void whileAudioOnlyHoldsThePictureWaits() {
        state = "BUFFERING";
        ticks(WeakNetwork.STALL_MILLIS);
        assertSame(audio, playing);
        // Mobile data or face down starts while only the sound plays: Audio only holds the player, so no picture.
        Switches.set(Features.PLAYBACK_AUDIO_ONLY, true);
        PlayerFixture.write(AudioOnly.class, "wanted", true);
        state = "PLAYING";
        ticks(2 * WeakNetwork.WAIT_MILLIS);
        assertSame(audio, playing);
        // It no longer holds: the picture comes back.
        PlayerFixture.write(AudioOnly.class, "wanted", false);
        ticks(OnScreen.TICK_MILLIS);
        assertSame(hd, playing);
    }

    @Test
    public void autoComesBackAsAutoAndAPickedQualityStays() {
        auto = true;
        state = "BUFFERING";
        ticks(WeakNetwork.STALL_MILLIS);
        assertSame(audio, playing);
        // Still buffering on audio only: the picture waits.
        ticks(WeakNetwork.WAIT_MILLIS);
        assertFalse(auto);
        state = "PLAYING";
        ticks(OnScreen.TICK_MILLIS);
        assertTrue(auto);
        // The viewer picks a quality while only the sound plays: it is theirs.
        state = "BUFFERING";
        ticks(WeakNetwork.STALL_MILLIS);
        assertSame(audio, playing);
        playing = hd;
        state = "PLAYING";
        ticks(WeakNetwork.WAIT_MILLIS);
        ivs.verify(() -> WeakNetwork.setAutoQuality(media, true), times(1));
        assertFalse(auto);
    }

    @Test
    public void aQualityGoneMeanwhileComesBackAsAuto() {
        state = "BUFFERING";
        ticks(WeakNetwork.STALL_MILLIS);
        assertSame(audio, playing);
        // The stream's list of qualities changed while only the sound played (720p60 is gone): auto brings the picture back.
        qualities.remove(hd);
        state = "PLAYING";
        ticks(WeakNetwork.WAIT_MILLIS);
        assertTrue(auto);
    }

    @Test
    public void aNullInTheQualitiesIsPassedBy() {
        // IVS's list can hold a null (Twitch passes it by): the audio-only version and the quality it played are still found.
        ArrayList<Object> list = new ArrayList<>(Arrays.asList(null, hd, null, audio));
        Set<Object> withNull = new LinkedHashSet<>(list);
        ivs.when(() -> WeakNetwork.qualities(media)).thenReturn(withNull);
        // As on the phone, IVS's Quality.getName() on a null throws.
        ivs.when(() -> WeakNetwork.name(null)).thenThrow(new NullPointerException("null quality"));
        ivs.when(() -> WeakNetwork.width(null)).thenThrow(new NullPointerException("null quality"));
        ivs.when(() -> WeakNetwork.height(null)).thenThrow(new NullPointerException("null quality"));
        state = "BUFFERING";
        ticks(WeakNetwork.STALL_MILLIS);
        assertSame(audio, playing);
        state = "PLAYING";
        ticks(WeakNetwork.WAIT_MILLIS);
        assertSame(hd, playing);
        assertFalse(Guard.failed(Features.PLAYBACK_WEAK_NETWORK));
    }

    @Test
    public void anotherFeaturesAudioOnlyANewLoadOrNoAudioVersionLeaveItAlone() {
        state = "BUFFERING";
        PlayerFixture.write(AudioOnly.class, "wanted", true);
        Switches.set(Features.PLAYBACK_AUDIO_ONLY, true);
        ticks(WeakNetwork.STALL_MILLIS);
        assertSame(hd, playing);
        PlayerFixture.write(AudioOnly.class, "wanted", false);
        playing = audio;
        ticks(WeakNetwork.STALL_MILLIS);
        ivs.verify(() -> WeakNetwork.setQuality(any(), any(), anyBoolean()), never());
        playing = hd;
        qualities.remove(audio);
        ticks(WeakNetwork.STALL_MILLIS);
        assertSame(hd, playing);
        ivs.when(() -> WeakNetwork.qualities(media)).thenReturn(null);
        ticks(WeakNetwork.STALL_MILLIS);
        qualities.add(audio);
        ivs.when(() -> WeakNetwork.qualities(media)).thenReturn(qualities);
        ticks(WeakNetwork.STALL_MILLIS);
        assertSame(audio, playing);
        // Twitch loads the dropped player again: it plays what Twitch loads, which this leaves.
        WeakNetwork.loading(wrapper);
        assertNull(((WeakReference<?>) PlayerFixture.read(WeakNetwork.class, "dropped")).get());
        // Another player comes on screen while one is dropped.
        playing = hd;
        state = "PLAYING";
        ticks(WeakNetwork.LOAD_MILLIS);
        state = "BUFFERING";
        ticks(WeakNetwork.STALL_MILLIS);
        assertSame(audio, playing);
        Object other = new Object();
        fixture.onScreen(player, view, other, 0);
        ticks(OnScreen.TICK_MILLIS);
        assertNull(((WeakReference<?>) PlayerFixture.read(WeakNetwork.class, "dropped")).get());
        fixture.events.when(() -> PlayerEvents.wrapperOf(player)).thenReturn(null);
        ticks(OnScreen.TICK_MILLIS);
    }

    @Test
    public void offPutsThePictureBackAndAFailureStopsOnlyThisFeature() {
        state = "BUFFERING";
        ticks(WeakNetwork.STALL_MILLIS);
        assertSame(audio, playing);
        Switches.set(Features.PLAYBACK_WEAK_NETWORK, false);
        ticks(OnScreen.TICK_MILLIS);
        assertSame(hd, playing);
        ticks(OnScreen.TICK_MILLIS);
        // A player closed meanwhile is never touched.
        Switches.set(Features.PLAYBACK_WEAK_NETWORK, true);
        ticks(WeakNetwork.LOAD_MILLIS + WeakNetwork.STALL_MILLIS);
        assertSame(audio, playing);
        Switches.set(Features.PLAYBACK_WEAK_NETWORK, false);
        fixture.events.when(() -> PlayerEvents.wrapperOf(player)).thenReturn(null);
        WeakNetwork.tick(player, view);
        assertSame(audio, playing);
        Switches.set(Features.PLAYBACK_WEAK_NETWORK, true);
        fixture.events.when(() -> PlayerEvents.wrapperOf(player)).thenThrow(new IllegalStateException("gone"));
        WeakNetwork.tick(player, view);
        assertTrue(Guard.failed(Features.PLAYBACK_WEAK_NETWORK));
    }

    @Test
    public void aFailureAtALoadStopsOnlyThisFeature() {
        clock.when(SystemClock::uptimeMillis).thenThrow(new IllegalStateException("odd clock"));
        WeakNetwork.loading(wrapper);
        assertTrue(Guard.failed(Features.PLAYBACK_WEAK_NETWORK));
    }
}
