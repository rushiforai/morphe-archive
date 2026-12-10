package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.view.View;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.Fields;
import io.github.sabopura.violatv.core.App;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** D20: the moments that drop a stream's video to its audio-only rendition, and the way back to what played. */
public class AudioOnlyTest {
    private PlayerFixture fixture;
    private MockedStatic<AudioOnly> ivs;
    private final Object player = new Object();
    private final Object media = new Object();
    private final Object audio = new Object();
    private final Object hd = new Object();
    private final Object sd = new Object();
    private final Set<Object> qualities = new LinkedHashSet<>(Arrays.asList(hd, sd, audio));
    private final Application app = mock(Application.class);
    private final ConnectivityManager connectivity = mock(ConnectivityManager.class);
    private final SensorManager sensorManager = mock(SensorManager.class);
    private final Sensor motion = mock(Sensor.class);
    private final Sensor proximity = mock(Sensor.class);
    private final Activity activity = mock(Activity.class);
    private View view;
    private Application.ActivityLifecycleCallbacks screens;
    private ConnectivityManager.NetworkCallback networks;
    private Object playing;
    private boolean auto;

    @Before
    public void start() {
        fixture = new PlayerFixture();
        reset();
        Switches.set(Features.PLAYBACK_AUDIO_ONLY, true);
        Fields.write(App.class, "context", app);
        when(app.getApplicationContext()).thenReturn(app);
        when(app.getSystemService(Context.CONNECTIVITY_SERVICE)).thenReturn(connectivity);
        when(app.getSystemService(Context.SENSOR_SERVICE)).thenReturn(sensorManager);
        when(sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)).thenReturn(motion);
        when(sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)).thenReturn(proximity);
        when(motion.getType()).thenReturn(Sensor.TYPE_ACCELEROMETER);
        when(proximity.getType()).thenReturn(Sensor.TYPE_PROXIMITY);
        when(proximity.getMaximumRange()).thenReturn(5f);
        when(fixture.main.post(any(Runnable.class))).thenAnswer(call -> {
            ((Runnable) call.getArgument(0)).run();
            return true;
        });
        ivs = mockStatic(AudioOnly.class, CALLS_REAL_METHODS);
        ivs.when(() -> AudioOnly.qualities(media)).thenReturn(qualities);
        ivs.when(() -> AudioOnly.name(hd)).thenReturn("720p60");
        ivs.when(() -> AudioOnly.name(sd)).thenReturn("360p30");
        ivs.when(() -> AudioOnly.name(audio)).thenReturn("audio_only");
        ivs.when(() -> AudioOnly.height(hd)).thenReturn(720);
        ivs.when(() -> AudioOnly.width(hd)).thenReturn(1280);
        ivs.when(() -> AudioOnly.height(sd)).thenReturn(360);
        ivs.when(() -> AudioOnly.width(sd)).thenReturn(640);
        playing = hd;
        ivs.when(() -> AudioOnly.quality(media)).thenAnswer(call -> playing);
        ivs.when(() -> AudioOnly.autoQuality(media)).thenAnswer(call -> auto);
        ivs.when(() -> AudioOnly.setQuality(eq(media), any(), anyBoolean())).thenAnswer(call -> {
            playing = call.getArgument(1);
            auto = false;
            return null;
        });
        ivs.when(() -> AudioOnly.setAutoQuality(eq(media), anyBoolean())).thenAnswer(call -> {
            auto = call.getArgument(1);
            return null;
        });
        ContextWrapper themed = mock(ContextWrapper.class);
        when(themed.getBaseContext()).thenReturn(activity);
        when(themed.getApplicationContext()).thenReturn(app);
        android.content.res.Resources resources = fixture.context.getResources();
        when(themed.getResources()).thenReturn(resources);
        when(themed.getPackageName()).thenReturn("tv.twitch.android.app");
        view = fixture.theatreView();
        when(view.getContext()).thenReturn(themed);
        fixture.onScreen(player, view, media, 0);
    }

    @After
    public void stop() {
        ivs.close();
        reset();
        Fields.write(App.class, "context", null);
        fixture.close();
    }

    private static void reset() {
        PlayerFixture.write(AudioOnly.class, "dropped", new WeakReference<>(null));
        PlayerFixture.write(AudioOnly.class, "before", null);
        PlayerFixture.write(AudioOnly.class, "wanted", false);
        PlayerFixture.write(AudioOnly.class, "pending", false);
        PlayerFixture.write(AudioOnly.class, "watching", false);
        PlayerFixture.write(AudioOnly.class, "sensors", null);
        PlayerFixture.write(AudioOnly.class, "sensing", false);
        PlayerFixture.write(AudioOnly.class, "downSince", 0L);
        PlayerFixture.write(AudioOnly.class, "down", false);
        PlayerFixture.write(AudioOnly.class, "near", false);
        PlayerFixture.write(AudioOnly.class, "last", 0L);
        PlayerFixture.write(AudioOnly.class, "polls", 0);
        ((Set<?>) PlayerFixture.read(AudioOnly.class, "STARTED")).clear();
    }

    /** The player attaches on screen and the watchers start; they are caught for the test to drive. */
    private void watch() {
        AudioOnly.attached(view);
        ArgumentCaptor<Application.ActivityLifecycleCallbacks> lifecycle = ArgumentCaptor.forClass(Application.ActivityLifecycleCallbacks.class);
        verify(app).registerActivityLifecycleCallbacks(lifecycle.capture());
        screens = lifecycle.getValue();
        ArgumentCaptor<ConnectivityManager.NetworkCallback> callback = ArgumentCaptor.forClass(ConnectivityManager.NetworkCallback.class);
        verify(connectivity).registerDefaultNetworkCallback(callback.capture());
        networks = callback.getValue();
    }

    private void leave() {
        screens.onActivityStopped(activity);
    }

    private void back() {
        screens.onActivityStarted(activity);
    }

    private static SensorEvent event(Sensor sensor, long time, float... values) throws ReflectiveOperationException {
        SensorEvent event = mock(SensorEvent.class);
        Field valuesField = SensorEvent.class.getField("values");
        valuesField.setAccessible(true);
        valuesField.set(event, values);
        SensorEvent.class.getField("sensor").set(event, sensor);
        SensorEvent.class.getField("timestamp").set(event, time);
        return event;
    }

    /** The network turns metered (mobile data), and later not. */
    private void mobile(boolean on) {
        when(connectivity.isActiveNetworkMetered()).thenReturn(on);
        if (on) networks.onCapabilitiesChanged(mock(Network.class), mock(NetworkCapabilities.class));
        else networks.onLost(mock(Network.class));
    }

    @Test
    public void offItWatchesNothingAndChangesNothing() {
        Switches.set(Features.PLAYBACK_AUDIO_ONLY, false);
        AudioOnly.attached(view);
        AudioOnly.tick(view);
        verify(app, never()).registerActivityLifecycleCallbacks(any());
        assertFalse((Boolean) PlayerFixture.read(AudioOnly.class, "watching"));
        AudioOnly.loading(player);
        assertTrue(fixture.posted.isEmpty());
    }

    @Test
    public void onMobileDataTheVideoDropsAndComesBackAsItWasOnWifi() {
        try (MockedStatic<Notice> notices = mockStatic(Notice.class)) {
            watch();
            ivs.verify(() -> AudioOnly.setQuality(any(), any(), anyBoolean()), never());
            mobile(true);
            assertSame(audio, playing);
            ivs.verify(() -> AudioOnly.setAutoQuality(media, false));
            ivs.verify(() -> AudioOnly.setQuality(media, audio, AudioOnly.SMOOTH_DROP));
            assertEquals("720p60", PlayerFixture.read(AudioOnly.class, "before"));
            notices.verify(() -> Notice.show(eq(app), any(), any()));
            mobile(false);
            assertSame(hd, playing);
            ivs.verify(() -> AudioOnly.setQuality(media, hd, AudioOnly.SMOOTH_RESTORE));
        }
    }

    @Test
    public void outOfSightNothingChangesAndTheVideoComesBackOnlyWhenSeen() {
        watch();
        leave();
        mobile(true);
        assertSame("Twitch plays only the audio out of sight itself", hd, playing);
        back();
        assertSame(audio, playing);
        leave();
        mobile(false);
        assertSame("out of sight, nothing comes back yet", audio, playing);
        // Another screen of the app stopping changes nothing; an unknown one neither.
        screens.onActivityStopped(mock(Activity.class));
        screens.onActivityDestroyed(mock(Activity.class));
        assertSame(audio, playing);
        back();
        assertSame(hd, playing);
        mobile(true);
        screens.onActivityDestroyed(activity);
        back();
        assertSame(audio, playing);
    }

    @Test
    public void comingBackOnTwitchsOwnAudioOnlyTheVideoIsDroppedOnceTwitchPlaysIt() {
        watch();
        mobile(true);
        leave();
        // Twitch's own background audio plays the audio-only rendition; showing again, it puts video back a moment later.
        fixture.events.when(() -> PlayerEvents.stateOf(media)).thenReturn("PLAYING");
        back();
        assertEquals(1, fixture.posted.size());
        fixture.runPosted();
        assertSame("still Twitch's audio only", audio, playing);
        assertEquals(1, fixture.posted.size());
        playing = hd;
        fixture.runPosted();
        assertSame(audio, playing);
        assertTrue(fixture.posted.isEmpty());
        mobile(false);
        assertSame(hd, playing);
    }

    @Test
    public void autoComesBackAsAuto() {
        auto = true;
        watch();
        mobile(true);
        assertEquals(AudioOnly.AUTO, PlayerFixture.read(AudioOnly.class, "before"));
        mobile(false);
        assertTrue(auto);
    }

    @Test
    public void aQualityTheVideoNoLongerHasComesBackAsAuto() {
        watch();
        mobile(true);
        qualities.remove(hd);
        mobile(false);
        assertTrue(auto);
    }

    @Test
    public void aWatchOfTheLoadIsOneAtATimeAndGoesWithTheVideoComingBack() {
        // The main thread takes back what was posted, as Android's does.
        org.mockito.Mockito.doAnswer(call -> fixture.posted.removeIf(posted -> posted == call.getArgument(0)))
                .when(fixture.main).removeCallbacks(any(Runnable.class));
        watch();
        mobile(true);
        fixture.events.when(() -> PlayerEvents.stateOf(media)).thenReturn("BUFFERING");
        Object wrapper = PlayerEvents.wrapperOf(player);
        AudioOnly.loading(wrapper);
        AudioOnly.loading(wrapper);
        assertEquals("two loads in a row are watched once", 1, fixture.posted.size());
        mobile(false);
        assertTrue("the video is back: no watch is left behind", fixture.posted.isEmpty());
    }

    @Test
    public void aQualityListGoneForAMomentBringsTheVideoBackAsAuto() {
        watch();
        mobile(true);
        assertSame(audio, playing);
        // A reload: the player still plays the audio, but its list of qualities is gone for a moment.
        ivs.when(() -> AudioOnly.onAudio(media)).thenReturn(true);
        ivs.when(() -> AudioOnly.qualities(media)).thenReturn(null);
        mobile(false);
        assertTrue("the video comes back as auto rather than not at all", auto);
        assertFalse(Guard.failed(Features.PLAYBACK_AUDIO_ONLY));
    }

    @Test
    public void aQualityTheViewerPicksMeanwhileStays() {
        watch();
        mobile(true);
        playing = sd;
        AudioOnly.tick(view);
        assertSame(sd, playing);
        mobile(false);
        assertSame(sd, playing);
        ivs.verify(() -> AudioOnly.setQuality(media, hd, AudioOnly.SMOOTH_RESTORE), never());
    }

    @Test
    public void onlyTheTickedMomentsCount() {
        Switches.tick(Features.CHECK_PLAYBACK_AUDIO_ONLY_MOBILE, false);
        watch();
        mobile(true);
        assertSame(hd, playing);
    }

    @Test
    public void turningTheSwitchOffBringsTheVideoBackEvenOutOfSight() {
        watch();
        mobile(true);
        leave();
        assertSame(audio, playing);
        Switches.set(Features.PLAYBACK_AUDIO_ONLY, false);
        AudioOnly.tick(view);
        assertSame(hd, playing);
    }

    @Test
    public void aPlayerClosedMeanwhileIsNeverTouched() {
        watch();
        mobile(true);
        assertSame(audio, playing);
        Fields.noPlayer();
        mobile(false);
        ivs.verify(() -> AudioOnly.setQuality(media, hd, AudioOnly.SMOOTH_RESTORE), never());
        assertNull(((WeakReference<?>) PlayerFixture.read(AudioOnly.class, "dropped")).get());
    }

    @Test
    public void aPlayerAlreadyOnAudioOnlyIsLeftThereAfterwards() {
        playing = audio;
        watch();
        mobile(true);
        ivs.verify(() -> AudioOnly.setQuality(any(), any(), anyBoolean()), never());
        assertNull(((WeakReference<?>) PlayerFixture.read(AudioOnly.class, "dropped")).get());
        mobile(false);
        assertSame(audio, playing);
    }

    @Test
    public void withoutAnAudioOnlyVersionTheVideoStays() {
        qualities.remove(audio);
        watch();
        mobile(true);
        assertSame(hd, playing);
        assertFalse((Boolean) PlayerFixture.read(AudioOnly.class, "pending"));
    }

    @Test
    public void aDropWaitsForThePlayerToKnowItsQualities() {
        Set<Object> known = new HashSet<>(qualities);
        qualities.clear();
        watch();
        mobile(true);
        assertTrue((Boolean) PlayerFixture.read(AudioOnly.class, "pending"));
        AudioOnly.tick(view);
        assertTrue("still waiting", (Boolean) PlayerFixture.read(AudioOnly.class, "pending"));
        qualities.addAll(known);
        AudioOnly.tick(view);
        assertSame(audio, playing);
        assertFalse((Boolean) PlayerFixture.read(AudioOnly.class, "pending"));
        // With no player at all, nothing is dropped either.
        mobile(false);
        Fields.noPlayer();
        mobile(true);
        assertTrue((Boolean) PlayerFixture.read(AudioOnly.class, "pending"));
        mobile(false);
        assertFalse((Boolean) PlayerFixture.read(AudioOnly.class, "pending"));
    }

    @Test
    public void aNewLoadWhileAMomentHoldsDropsAgainOnceItPlays() {
        watch();
        mobile(true);
        // Twitch puts its own quality back with the new load.
        playing = sd;
        fixture.events.when(() -> PlayerEvents.stateOf(media)).thenReturn("BUFFERING");
        Object wrapper = PlayerEvents.wrapperOf(player);
        assertFalse(PlayerEvents.loading(wrapper));
        assertEquals(1, fixture.posted.size());
        fixture.runPosted();
        assertSame("still loading", sd, playing);
        assertEquals(1, fixture.posted.size());
        fixture.events.when(() -> PlayerEvents.stateOf(media)).thenReturn("PLAYING");
        fixture.runPosted();
        assertSame(audio, playing);
        assertEquals("360p30", PlayerFixture.read(AudioOnly.class, "before"));
        assertTrue(fixture.posted.isEmpty());
        mobile(false);
        assertSame(sd, playing);
    }

    @Test
    public void aLoadIsWatchedForALimitedTimeAndOnlyForThePlayerOnScreen() {
        watch();
        mobile(true);
        fixture.events.when(() -> PlayerEvents.stateOf(media)).thenReturn("BUFFERING");
        Object wrapper = PlayerEvents.wrapperOf(player);
        AudioOnly.loading(wrapper);
        for (int i = 0; i <= AudioOnly.LOAD_POLLS + 1 && !fixture.posted.isEmpty(); i++) fixture.runPosted();
        assertTrue(fixture.posted.isEmpty());
        Object preview = new Object();
        fixture.events.when(() -> PlayerEvents.mediaOf(preview)).thenReturn(new Object());
        AudioOnly.loading(preview);
        AudioOnly.loading(new Object());
        assertTrue(fixture.posted.isEmpty());
        mobile(false);
        AudioOnly.loading(wrapper);
        assertTrue("no moment holds", fixture.posted.isEmpty());
    }

    @Test
    public void faceDownWithTheSensorCoveredDropsAndPickingThePhoneUpBringsItBack() throws ReflectiveOperationException {
        watch();
        ArgumentCaptor<SensorEventListener> listener = ArgumentCaptor.forClass(SensorEventListener.class);
        verify(sensorManager).registerListener(listener.capture(), eq(motion), eq(SensorManager.SENSOR_DELAY_NORMAL));
        verify(sensorManager).registerListener(any(SensorEventListener.class), eq(proximity), eq(SensorManager.SENSOR_DELAY_NORMAL));
        SensorEventListener sensed = listener.getValue();
        sensed.onAccuracyChanged(motion, SensorManager.SENSOR_STATUS_ACCURACY_HIGH);
        sensed.onSensorChanged(event(motion, 1_000, 0f, 0f, -9.8f));
        sensed.onSensorChanged(event(motion, 2_000_000_000L, 0f, 0f, -9.8f));
        assertSame("held above a face: the sensor isn't covered", hd, playing);
        sensed.onSensorChanged(event(proximity, 2_100_000_000L, 0f));
        sensed.onSensorChanged(event(motion, 2_500_000_000L, 0f, 0f, -9.8f));
        assertSame("not down for a second yet", hd, playing);
        sensed.onSensorChanged(event(motion, 3_200_000_000L, 0.3f, 0.2f, -6f));
        assertSame(audio, playing);
        sensed.onSensorChanged(event(motion, 3_400_000_000L, 0f, 0f, -2f));
        assertSame(hd, playing);
        sensed.onSensorChanged(event(motion, 3_500_000_000L, 0f, 0f, -9.8f));
        sensed.onSensorChanged(event(motion, 4_600_000_000L, 0f, 0f, -9.8f));
        assertSame(audio, playing);
        sensed.onSensorChanged(event(proximity, 4_700_000_000L, 5f));
        assertSame(hd, playing);
        // The sensors stop once the player is out of sight, and a broken reading turns the feature off.
        leave();
        verify(sensorManager).unregisterListener(sensed);
        sensed.onSensorChanged(mock(SensorEvent.class));
        assertTrue(Guard.failed(Features.PLAYBACK_AUDIO_ONLY));
    }

    @Test
    public void withoutAProximitySensorLyingFaceDownIsEnough() throws ReflectiveOperationException {
        when(sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)).thenReturn(null);
        watch();
        ArgumentCaptor<SensorEventListener> listener = ArgumentCaptor.forClass(SensorEventListener.class);
        verify(sensorManager, times(1)).registerListener(listener.capture(), any(Sensor.class), anyInt());
        listener.getValue().onSensorChanged(event(motion, 1, 0f, 0f, -9.8f));
        listener.getValue().onSensorChanged(event(motion, 1_000_000_001L, 0f, 0f, -9.8f));
        assertSame(audio, playing);
    }

    @Test
    public void withoutAMotionSensorOrTheTickFaceDownNeverListens() {
        when(sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)).thenReturn(null);
        watch();
        Switches.tick(Features.CHECK_PLAYBACK_AUDIO_ONLY_FACE_DOWN, false);
        when(sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)).thenReturn(motion);
        AudioOnly.tick(view);
        verify(sensorManager, never()).registerListener(any(SensorEventListener.class), any(Sensor.class), anyInt());
    }

    @Test
    public void theWatchStartsOnceAndCopesWithoutANetworkService() {
        when(app.getSystemService(Context.CONNECTIVITY_SERVICE)).thenReturn(null);
        AudioOnly.tick(view);
        AudioOnly.attached(view);
        verify(app, times(1)).registerActivityLifecycleCallbacks(any());
        // A view out of sight when it attaches doesn't count as a started screen.
        reset();
        when(view.getWindowVisibility()).thenReturn(View.INVISIBLE);
        AudioOnly.attached(view);
        assertTrue(((Set<?>) PlayerFixture.read(AudioOnly.class, "STARTED")).isEmpty());
        assertNull(AudioOnly.activity(mock(Context.class)));
    }

    @Test
    public void theScreensCallbacksThatDontMatterDoNothing() {
        watch();
        screens.onActivityCreated(activity, new Bundle());
        screens.onActivityResumed(activity);
        screens.onActivityPaused(activity);
        screens.onActivitySaveInstanceState(activity, new Bundle());
        assertSame(hd, playing);
    }

    @Test
    public void theSharedHooksReachIt() {
        Fields.noPlayer();
        OnScreen.attached(player, view);
        assertTrue((Boolean) PlayerFixture.read(AudioOnly.class, "watching"));
        PlayerFixture.write(OnScreen.class, "ticking", false);
        fixture.onScreen(player, view, media, 0);
        fixture.posted.clear();
        when(connectivity.isActiveNetworkMetered()).thenReturn(true);
        OnScreen.tick();
        assertSame(audio, playing);
    }

    @Test
    public void anErrorTurnsTheFeatureOffAndTwitchGoesOn() {
        ivs.when(() -> AudioOnly.qualities(media)).thenThrow(new IllegalStateException("ivs"));
        watch();
        mobile(true);
        assertTrue(Guard.failed(Features.PLAYBACK_AUDIO_ONLY));
        Switches.reset();
        Switches.set(Features.PLAYBACK_AUDIO_ONLY, true);
        View broken = fixture.view();
        when(broken.getContext()).thenThrow(new IllegalStateException("gone"));
        AudioOnly.attached(broken);
        assertTrue(Guard.failed(Features.PLAYBACK_AUDIO_ONLY));
        Switches.reset();
        Switches.set(Features.PLAYBACK_AUDIO_ONLY, true);
        PlayerFixture.write(AudioOnly.class, "wanted", true);
        fixture.events.when(() -> PlayerEvents.mediaOf(any())).thenThrow(new IllegalStateException("cast"));
        AudioOnly.loading(player);
        assertTrue(Guard.failed(Features.PLAYBACK_AUDIO_ONLY));
        Switches.reset();
        Switches.set(Features.PLAYBACK_AUDIO_ONLY, true);
        PlayerFixture.write(AudioOnly.class, "polls", 3);
        AudioOnly.poll();
        assertTrue(Guard.failed(Features.PLAYBACK_AUDIO_ONLY));
    }

    @Test
    public void nullEntriesInTheQualitiesListAreSkipped() {
        Set<Object> withNull = new LinkedHashSet<>(Arrays.asList(null, hd, audio));
        assertSame(audio, AudioOnly.audioOf(withNull));
        assertSame(hd, AudioOnly.named(withNull, "720p60"));
        assertNull(AudioOnly.named(withNull, "missing"));
    }
}
