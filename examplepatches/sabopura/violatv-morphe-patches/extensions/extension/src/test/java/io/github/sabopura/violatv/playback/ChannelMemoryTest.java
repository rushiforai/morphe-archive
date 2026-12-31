package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.view.View;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** P4: each channel's volume (Twitch's own player volume) and video speed come back when it is on screen. */
public class ChannelMemoryTest {
    private PlayerFixture fixture;
    private MockedStatic<SystemClock> clock;
    private long elapsed = 120_000L;
    private MockedStatic<ChannelMemory> bridges;
    private final Store store = new Store();
    private final Object presenter = new Object();
    private final Object media = new Object();
    private final Object stream = new Object();
    private final Object video = new Object();
    private Object wrapper;
    private View view;
    private float volume = 1f;
    private Float rate;
    private String channel = "Nightowl";

    /** SharedPreferences in memory. */
    static final class Store implements SharedPreferences {
        final Map<String, Object> values = new HashMap<>();

        @Override public Map<String, ?> getAll() {
            return new HashMap<>(values);
        }

        @Override public String getString(String key, String fallback) {
            return values.containsKey(key) ? (String) values.get(key) : fallback;
        }

        @Override public Set<String> getStringSet(String key, Set<String> fallback) {
            return fallback;
        }

        @Override public int getInt(String key, int fallback) {
            return fallback;
        }

        @Override public long getLong(String key, long fallback) {
            return fallback;
        }

        @Override public float getFloat(String key, float fallback) {
            return fallback;
        }

        @Override public boolean getBoolean(String key, boolean fallback) {
            return fallback;
        }

        @Override public boolean contains(String key) {
            return values.containsKey(key);
        }

        @Override public Editor edit() {
            Map<String, Object> changes = new HashMap<>();
            return new Editor() {
                @Override public Editor putString(String key, String value) {
                    changes.put(key, value);
                    return this;
                }

                @Override public Editor putStringSet(String key, Set<String> value) {
                    return this;
                }

                @Override public Editor putInt(String key, int value) {
                    return this;
                }

                @Override public Editor putLong(String key, long value) {
                    return this;
                }

                @Override public Editor putFloat(String key, float value) {
                    return this;
                }

                @Override public Editor putBoolean(String key, boolean value) {
                    return this;
                }

                @Override public Editor remove(String key) {
                    changes.put(key, null);
                    return this;
                }

                @Override public Editor clear() {
                    return this;
                }

                @Override public boolean commit() {
                    apply();
                    return true;
                }

                @Override public void apply() {
                    for (Map.Entry<String, Object> change : changes.entrySet()) {
                        if (change.getValue() == null) values.remove(change.getKey());
                        else values.put(change.getKey(), change.getValue());
                    }
                }
            };
        }

        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
        }

        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
        }
    }

    @Before
    public void start() {
        fixture = new PlayerFixture();
        clock = mockStatic(SystemClock.class);
        clock.when(SystemClock::elapsedRealtime).thenAnswer(call -> elapsed);
        view = fixture.theatreView();
        wrapper = fixture.onScreen(presenter, view, media, 0L);
        when(fixture.context.getSharedPreferences(ChannelMemory.FILE, Context.MODE_PRIVATE)).thenReturn(store);
        fixture.events.when(() -> PlayerEvents.volumeOf(media)).thenAnswer(call -> volume);
        fixture.events.when(() -> PlayerEvents.rateOf(presenter)).thenAnswer(call -> rate);
        fixture.events.when(() -> PlayerEvents.setRate(eq(presenter), any())).thenAnswer(call -> rate = call.getArgument(1));
        bridges = mockStatic(ChannelMemory.class, CALLS_REAL_METHODS);
        bridges.when(() -> ChannelMemory.streamOf(presenter)).thenReturn(stream);
        bridges.when(() -> ChannelMemory.streamChannel(stream)).thenAnswer(call -> channel);
        bridges.when(() -> ChannelMemory.setVolume(eq(wrapper), anyFloat())).thenAnswer(call -> volume = call.getArgument(1));
        PlayerFixture.write(ChannelMemory.class, "leveled", new java.lang.ref.WeakReference<>(null));
        PlayerFixture.write(ChannelMemory.class, "watched", new java.lang.ref.WeakReference<>(null));
        PlayerFixture.write(ChannelMemory.class, "video", null);
        ChannelMemory.LOADED.clear();
        PlayerFixture.write(ChannelMemory.class, "seen", 0f);
        PlayerFixture.write(ChannelMemory.class, "chose", false);
        PlayerFixture.write(ChannelMemory.class, "danmakuOverridden", false);
        PlayerFixture.write(ChannelMemory.class, "globalDanmaku", false);
        PlayerFixture.write(ChannelMemory.class, "appliedDanmaku", false);
        PlayerFixture.write(ChannelMemory.class, "syncedChannel", null);
        when(fixture.main.post(any(Runnable.class))).thenAnswer(call -> fixture.posted.add(call.getArgument(0)));
    }

    /**
     * Twitch's mute as the native player keeps it: while muted, its volume (j0) only sets the level its unmute gives
     * back; its button tells the mute.
     */
    private final class Mute implements AutoCloseable {
        final MockedStatic<TouchLock> button = mockStatic(TouchLock.class, CALLS_REAL_METHODS);
        boolean on;
        float behind = 1f;

        Mute() {
            button.when(TouchLock::muted).thenAnswer(call -> on);
            bridges.when(() -> ChannelMemory.setVolume(eq(wrapper), anyFloat())).thenAnswer(call -> {
                if (on) behind = call.getArgument(1);
                else volume = call.getArgument(1);
                return null;
            });
        }

        void mute() {
            on = true;
            behind = volume;
            volume = 0f;
        }

        void unmute() {
            on = false;
            volume = behind;
        }

        /** Twitch loads the stream again: its level behind the mute is 100%, and its volume too unless muted. */
        void load() {
            behind = 1f;
            volume = on ? 0f : 1f;
        }

        @Override
        public void close() {
            button.close();
        }
    }

    /** The native player about to load holds the IVS player [loading]. */
    private Object nativePlayer(Object loading) {
        Object player = new Object();
        fixture.events.when(() -> PlayerEvents.mediaOf(player)).thenReturn(loading);
        return player;
    }

    @After
    public void stop() {
        bridges.close();
        fixture.close();
        clock.close();
    }

    private void tick() {
        ChannelMemory.tick(presenter, fixture.context);
    }

    /** The presenter on screen holds a video of [name] with the id [id]. */
    private void aVideo(String name, String id) {
        bridges.when(() -> ChannelMemory.streamOf(presenter)).thenThrow(new ClassCastException("a video's presenter"));
        bridges.when(() -> ChannelMemory.vodOf(presenter)).thenReturn(video);
        bridges.when(() -> ChannelMemory.vodChannel(video)).thenReturn(name);
        bridges.when(() -> ChannelMemory.vodId(video)).thenReturn(id);
        fixture.events.when(() -> PlayerEvents.durationOf(media)).thenReturn(3_600_000L);
    }

    /** The video came on screen long enough ago that its speed is the viewer's. */
    private void settled() {
        elapsed += ChannelMemory.SETTLE_MILLIS + 1;
    }

    @Test
    public void aChannelsVolumeComesBackEachTimeTwitchSetsItTo100() {
        tick();
        bridges.verify(() -> ChannelMemory.setVolume(any(), anyFloat()), never());
        ChannelMemory.picked(fixture.context, presenter, "nightowl", 0.55f);
        assertEquals(0.55f, volume, 0.001f);
        assertEquals(0.55f, ChannelMemory.kept(store, "nightowl")[0], 0.001f);
        // Twitch loads the stream again (or another app's sound stopped ducking it): 100% again.
        volume = 1f;
        tick();
        assertEquals(0.55f, volume, 0.001f);
        // Muted, or ducked by another app: Twitch's own level is left alone.
        volume = 0f;
        tick();
        volume = 0.2f;
        tick();
        assertEquals(0.2f, volume, 0.001f);
        bridges.verify(() -> ChannelMemory.setVolume(any(), anyFloat()), times(2));
    }

    @Test
    public void offTheLevelGoesBackTo100UnlessItMovedSince() {
        ChannelMemory.picked(fixture.context, presenter, "nightowl", 0.7f);
        Switches.set(Features.PLAYBACK_CHANNEL_MEMORY, false);
        tick();
        assertEquals(1f, volume, 0.001f);
        tick();
        Switches.set(Features.PLAYBACK_CHANNEL_MEMORY, true);
        ChannelMemory.picked(fixture.context, presenter, "nightowl", 0.7f);
        volume = 0f;
        Switches.set(Features.PLAYBACK_CHANNEL_MEMORY, false);
        tick();
        assertEquals("a mute since is the viewer's", 0f, volume, 0.001f);
        Switches.set(Features.PLAYBACK_CHANNEL_MEMORY, true);
        ChannelMemory.picked(fixture.context, presenter, "nightowl", 0.7f);
        fixture.events.when(() -> PlayerEvents.mediaOf(wrapper)).thenThrow(new ClassCastException("not IVS"));
        Switches.set(Features.PLAYBACK_CHANNEL_MEMORY, false);
        tick();
        assertEquals(0.7f, volume, 0.001f);
    }

    @Test
    public void aVideosSpeedIsKeptForItsChannelAndItsNextVideoStartsAtIt() {
        aVideo("Nightowl", "v1");
        rate = null;
        tick();
        settled();
        rate = 1.5f;
        tick();
        assertEquals(1.5f, ChannelMemory.kept(store, "nightowl")[1], 0.001f);
        tick();
        // The next video: Twitch loads it at 1x; the channel's speed is put back during its first seconds.
        bridges.when(() -> ChannelMemory.vodId(video)).thenReturn("v2");
        rate = 1f;
        tick();
        assertEquals(1.5f, rate, 0.001f);
        rate = 1f;
        tick();
        assertEquals(1.5f, rate, 0.001f);
        assertEquals(1.5f, ChannelMemory.kept(store, "nightowl")[1], 0.001f);
        // Another channel never set keeps Twitch's speed, and a change in its first seconds is not kept.
        aVideo("Quietfern", "v3");
        rate = 1.25f;
        tick();
        assertEquals(0f, ChannelMemory.kept(store, "quietfern")[1], 0.001f);
        settled();
        tick();
        assertFalse(store.contains("quietfern"));
    }

    @Test
    public void returningToNormalSpeedAfterTheLoadIsAViewerChoice() {
        ChannelMemory.save(store, "nightowl", 1f, 1.5f);
        aVideo("Nightowl", "v1");
        rate = 1f;
        tick();
        assertEquals(1.5f, rate, 0.001f);
        elapsed += ChannelMemory.SETTLE_MILLIS;
        rate = 1f;
        tick();
        assertEquals(1f, rate, 0.001f);
        assertEquals(1f, ChannelMemory.kept(store, "nightowl")[1], 0.001f);
    }

    @Test
    public void aLoadLateOnASlowNetworkIsNotTakenForTheViewersSpeed() {
        ChannelMemory.save(store, "nightowl", 1f, 1.5f);
        aVideo("Nightowl", "v1");
        rate = 1f;
        tick();
        assertEquals(1.5f, rate, 0.001f);
        // The first seconds went by before the load came (a slow network); the load sets 1x.
        settled();
        ChannelMemory.loading(nativePlayer(new Object()));
        ChannelMemory.loading(nativePlayer(media));
        for (Runnable posted : new java.util.ArrayList<>(fixture.posted)) posted.run();
        fixture.posted.clear();
        rate = 1f;
        tick();
        assertEquals("put back, as the load started its seconds again", 1.5f, rate, 0.001f);
        assertEquals(1.5f, ChannelMemory.kept(store, "nightowl")[1], 0.001f);
    }

    @Test
    public void rightAfterALoadTheLevelIsBackNotAtTheNextTick() {
        ChannelMemory.save(store, "nightowl", 0.55f, 0f);
        Object player = nativePlayer(media);
        // Twitch's load reaches it through the shared hook.
        PlayerEvents.loading(player);
        volume = 1f;
        fixture.runPosted();
        assertEquals(0.55f, volume, 0.001f);
        // A preview's player loading, or one that isn't IVS, leaves the player on screen alone.
        volume = 1f;
        ChannelMemory.loading(nativePlayer(new Object()));
        fixture.runPosted();
        fixture.events.when(() -> PlayerEvents.mediaOf(player)).thenThrow(new ClassCastException("not IVS"));
        ChannelMemory.loading(player);
        assertTrue(fixture.posted.isEmpty());
        assertEquals(1f, volume, 0.001f);
        // Off: nothing waits on a load.
        Switches.set(Features.PLAYBACK_CHANNEL_MEMORY, false);
        ChannelMemory.loading(nativePlayer(media));
        assertTrue(fixture.posted.isEmpty());
        assertFalse(Guard.failed(Features.PLAYBACK_CHANNEL_MEMORY));
    }

    @Test
    public void aPlayerComingOnScreenGetsItsLevelAtOnce() {
        ChannelMemory.save(store, "nightowl", 0.4f, 0f);
        OnScreen.attached(presenter, view);
        assertEquals(0.4f, volume, 0.001f);
        Switches.set(Features.PLAYBACK_CHANNEL_MEMORY, false);
        volume = 1f;
        ChannelMemory.volume(presenter, fixture.context);
        assertEquals(1f, volume, 0.001f);
    }

    @Test
    public void aLoadWhileMutedPutsTheLevelBehindTheMute() {
        try (Mute mute = new Mute()) {
            ChannelMemory.picked(fixture.context, presenter, "nightowl", 0.55f);
            mute.mute();
            tick();
            mute.load();
            ChannelMemory.loading(nativePlayer(media));
            fixture.runPosted();
            assertEquals(0f, volume, 0.001f);
            assertEquals("unmuted, it plays at the channel's level, never at 100%", 0.55f, mute.behind, 0.001f);
            mute.behind = 0.3f;
            tick();
            assertEquals("set once per load: the mute's own level is Twitch's after it", 0.3f, mute.behind, 0.001f);
            // A load while Twitch's mute can't be told: nothing is set behind it, and the tick puts it back on unmute.
            mute.button.when(TouchLock::muted).thenReturn(null);
            mute.load();
            ChannelMemory.loading(nativePlayer(media));
            fixture.runPosted();
            assertEquals(1f, mute.behind, 0.001f);
            mute.unmute();
            tick();
            assertEquals(0.55f, volume, 0.001f);
        }
    }

    /**
     * Another player loads (Home's autoplay, a preload) before the player on screen got its level back: the one on
     * screen still gets its level behind the mute (QA 1.1.0, Q11).
     */
    @Test
    public void anotherPlayersLoadInBetweenKeepsTheLoadOnScreen() {
        try (Mute mute = new Mute()) {
            ChannelMemory.picked(fixture.context, presenter, "nightowl", 0.55f);
            mute.mute();
            tick();
            mute.load();
            ChannelMemory.loading(nativePlayer(media));
            ChannelMemory.loading(nativePlayer(new Object()));
            fixture.runPosted();
            assertEquals("unmuted, it plays at the channel's level, never at 100%", 0.55f, mute.behind, 0.001f);
        }
    }

    @Test
    public void offWhileMutedTheLevelBehindTheMuteGoesBackTo100() {
        try (Mute mute = new Mute()) {
            ChannelMemory.picked(fixture.context, presenter, "nightowl", 0.7f);
            mute.mute();
            Switches.set(Features.PLAYBACK_CHANNEL_MEMORY, false);
            tick();
            mute.unmute();
            assertEquals(1f, volume, 0.001f);
            // The player a level was put on is no longer on screen: its mute can't be read, so it is left.
            Switches.set(Features.PLAYBACK_CHANNEL_MEMORY, true);
            ChannelMemory.picked(fixture.context, presenter, "nightowl", 0.7f);
            mute.mute();
            io.github.sabopura.violatv.Fields.noPlayer();
            Switches.set(Features.PLAYBACK_CHANNEL_MEMORY, false);
            tick();
            assertEquals(0.7f, mute.behind, 0.001f);
        }
    }

    @Test
    public void aSpeedTheViewerChoosesInTheFirstSecondsIsKept() {
        ChannelMemory.save(store, "nightowl", 1f, 1.5f);
        aVideo("Nightowl", "v1");
        rate = 1f;
        tick();
        assertEquals(1.5f, rate, 0.001f);
        rate = 1.25f;
        tick();
        assertEquals("not put back", 1.25f, rate, 0.001f);
        assertEquals(1.25f, ChannelMemory.kept(store, "nightowl")[1], 0.001f);
        tick();
        assertEquals(1.25f, rate, 0.001f);
        // A channel never set: a speed chosen in the first seconds is kept too.
        aVideo("Quietfern", "v3");
        rate = 1f;
        tick();
        rate = 1.75f;
        tick();
        assertEquals(1.75f, ChannelMemory.kept(store, "quietfern")[1], 0.001f);
    }

    @Test
    public void aChannelBackAt100WithNoSpeedKeepsNothing() {
        ChannelMemory.save(store, "nightowl", 0.4f, 0f);
        ChannelMemory.save(store, "nightowl", 1f, 0f);
        assertFalse(store.contains("nightowl"));
        ChannelMemory.save(store, "nightowl", 1f, 1f);
        assertTrue(store.contains("nightowl"));
    }

    @Test
    public void anErrorAfterALoadOrOnScreenTurnsTheFeatureOff() {
        ChannelMemory.loading(nativePlayer(media));
        bridges.when(() -> ChannelMemory.streamChannel(stream)).thenThrow(new IllegalStateException("broken"));
        fixture.runPosted();
        assertTrue(Guard.failed(Features.PLAYBACK_CHANNEL_MEMORY));
        Switches.reset();
        Switches.set(Features.PLAYBACK_CHANNEL_MEMORY, true);
        ChannelMemory.volume(presenter, fixture.context);
        assertTrue(Guard.failed(Features.PLAYBACK_CHANNEL_MEMORY));
        Object broken = new Object();
        fixture.events.when(() -> PlayerEvents.mediaOf(broken)).thenThrow(new IllegalStateException("broken"));
        Switches.reset();
        Switches.set(Features.PLAYBACK_CHANNEL_MEMORY, true);
        ChannelMemory.loading(broken);
        assertTrue(Guard.failed(Features.PLAYBACK_CHANNEL_MEMORY));
    }

    @Test
    public void liveStreamsKeepTheirSpeedAndClipsHaveNoChannel() {
        rate = 1.5f;
        tick();
        fixture.events.verify(() -> PlayerEvents.setRate(any(), any()), never());
        bridges.when(() -> ChannelMemory.streamOf(presenter)).thenThrow(new ClassCastException("a clip's presenter"));
        bridges.when(() -> ChannelMemory.vodOf(presenter)).thenThrow(new ClassCastException("a clip's presenter"));
        assertNull(ChannelMemory.channelOf(presenter));
        assertNull(ChannelMemory.videoId(presenter));
        assertFalse(ChannelMemory.shown());
        bridges.when(() -> ChannelMemory.vodOf(presenter)).thenReturn(null);
        assertNull(ChannelMemory.channelOf(presenter));
        assertNull(ChannelMemory.videoId(presenter));
        bridges.when(() -> ChannelMemory.streamOf(presenter)).thenReturn(null);
        assertNull(ChannelMemory.channelOf(presenter));
        tick();
        bridges.when(() -> ChannelMemory.streamOf(presenter)).thenReturn(stream);
        channel = "";
        assertNull(ChannelMemory.channelOf(presenter));
    }

    @Test
    public void aVideoWithoutAnIdIsLeftAndNoPlayerIsNothing() {
        aVideo("Nightowl", null);
        tick();
        assertNull(PlayerFixture.read(ChannelMemory.class, "video"));
        ChannelMemory.tick(new Object(), fixture.context);
        bridges.verify(() -> ChannelMemory.setVolume(any(), anyFloat()), never());
    }

    @Test
    public void theRowShowsTheChannelsLevelAndItsListPicksOne() {
        assertTrue(ChannelMemory.shown());
        assertEquals("Channel memory · Volume 100%", ChannelMemory.label());
        ChannelMemory.save(store, "nightowl", 0.4f, 0f);
        assertEquals("Channel memory · Volume 40%", ChannelMemory.label());
        AtomicReference<DialogInterface.OnClickListener> listener = new AtomicReference<>();
        AtomicReference<Integer> checked = new AtomicReference<>();
        try (MockedConstruction<AlertDialog.Builder> dialogs = mockConstruction(AlertDialog.Builder.class, (builder, context) -> {
            when(builder.setTitle(any(CharSequence.class))).thenReturn(builder);
            when(builder.setSingleChoiceItems(any(CharSequence[].class), anyInt(), any())).thenAnswer(call -> {
                checked.set(call.getArgument(1));
                listener.set(call.getArgument(2));
                return builder;
            });
        })) {
            ChannelMemory.choose();
            assertEquals(1, dialogs.constructed().size());
        }
        assertEquals(4, (int) checked.get());
        listener.get().onClick(org.mockito.Mockito.mock(DialogInterface.class), 2);
        assertEquals(0.7f, volume, 0.001f);
        assertEquals(0.7f, ChannelMemory.kept(store, "nightowl")[0], 0.001f);
        // Nothing on screen: no row, and a tap does nothing.
        io.github.sabopura.violatv.Fields.noPlayer();
        assertFalse(ChannelMemory.shown());
        assertEquals("Channel memory · Volume 100%", ChannelMemory.label());
        ChannelMemory.choose();
    }

    @Test
    public void aBadOrMissingValueIs100AndNoSpeed() {
        store.values.put("a", "loud;0");
        store.values.put("b", "0.01;9");
        store.values.put("c", "0.5");
        assertArrayEquals(new float[]{1f, 0f}, ChannelMemory.kept(store, "a"), 0.001f);
        assertArrayEquals(new float[]{1f, 0f}, ChannelMemory.kept(store, "b"), 0.001f);
        assertArrayEquals(new float[]{1f, 0f}, ChannelMemory.kept(store, "c"), 0.001f);
        assertArrayEquals(new float[]{1f, 0f}, ChannelMemory.kept(store, "none"), 0.001f);
        assertEquals("55%", ChannelMemory.percent(0.55f));
    }

    /** The existing volume dialog exposes the channel actions even on a stream with no speed row. */
    private DialogInterface.OnClickListener action(String expected) {
        AtomicReference<DialogInterface.OnClickListener> click = new AtomicReference<>();
        try (MockedConstruction<AlertDialog.Builder> dialogs = mockConstruction(AlertDialog.Builder.class, (builder, context) -> {
            when(builder.setTitle(any(CharSequence.class))).thenReturn(builder);
            when(builder.setSingleChoiceItems(any(CharSequence[].class), anyInt(), any())).thenReturn(builder);
            when(builder.setPositiveButton(eq(expected), any())).thenAnswer(call -> {
                click.set(call.getArgument(1));
                return builder;
            });
            when(builder.setNeutralButton(eq(expected), any())).thenAnswer(call -> {
                click.set(call.getArgument(1));
                return builder;
            });
        })) {
            ChannelMemory.choose();
            assertEquals(1, dialogs.constructed().size());
        }
        org.junit.Assert.assertNotNull(expected, click.get());
        return click.get();
    }

    @Test
    public void resetInThePlayerForgetsOnlyThisChannelsVolumeAndSpeed() {
        aVideo("Nightowl", "v1");
        ChannelMemory.save(store, "quietfern", 0.7f, 2f);
        ChannelMemory.save(store, "nightowl", 0.55f, 1.5f);
        ChannelMemory.rememberCaptions(fixture.context, true);
        ChannelMemory.rememberTranslation(fixture.context, false);
        tick();
        assertEquals(1.5f, rate, 0.001f);
        try (Mute mute = new Mute()) {
            mute.mute();
            action("Reset volume and speed").onClick(null, 0);
            assertEquals(0f, volume, 0.001f);
            mute.unmute();
        }
        settled();
        tick();
        assertEquals(1f, volume, 0.001f);
        assertEquals(1f, rate, 0.001f);
        assertArrayEquals(new float[]{1f, 0f}, ChannelMemory.kept(store, "nightowl"), 0.001f);
        assertArrayEquals(new int[]{1, 0, -1}, ChannelMemory.overrides(store, "nightowl"));
        assertArrayEquals(new float[]{0.7f, 2f}, ChannelMemory.kept(store, "quietfern"), 0.001f);
    }

    @Test
    public void includingWhileMutedRestoresTheSavedLevelBeforeUnmute() {
        ChannelMemory.save(store, "nightowl", 0.25f, 0f);
        tick();
        try (Mute mute = new Mute()) {
            mute.mute();
            action("Exclude channel").onClick(null, 0);
            assertEquals(1f, mute.behind, 0.001f);
            action("Include channel").onClick(null, 0);
            assertEquals(0f, volume, 0.001f);
            assertEquals(0.25f, mute.behind, 0.001f);
            mute.unmute();
            assertEquals(0.25f, volume, 0.001f);
        }
    }

    @Test
    public void anExcludedChannelUsesDefaultsUntilItIsIncludedAgain() {
        aVideo("Nightowl", "v1");
        ChannelMemory.save(store, "nightowl", 0.4f, 1.5f);
        ChannelMemory.rememberCaptions(fixture.context, true);
        ChannelMemory.rememberTranslation(fixture.context, false);
        tick();
        action("Exclude channel").onClick(null, 0);
        tick();
        assertEquals(1f, rate, 0.001f);
        assertEquals(1f, volume, 0.001f);
        assertEquals("Channel memory: Excluded", ChannelMemory.label());
        assertEquals(ChannelMemory.UNSET, ChannelMemory.captionsOverride(fixture.context));
        assertEquals(ChannelMemory.UNSET, ChannelMemory.translationOverride(fixture.context));
        assertFalse(ChannelMemory.rememberCaptions(fixture.context, false));
        assertFalse(ChannelMemory.rememberTranslation(fixture.context, true));
        ChannelMemory.onDanmakuToggled(fixture.context, false, true);
        assertFalse(store.contains(ChannelMemory.META_GLOBAL_DANMAKU));
        rate = 1.75f;
        settled();
        tick();
        assertEquals(1.75f, rate, 0.001f);
        action("Include channel").onClick(null, 0);
        tick();
        assertEquals(1.5f, rate, 0.001f);
        assertEquals(0.4f, volume, 0.001f);
        assertArrayEquals(new int[]{1, 0, -1}, ChannelMemory.overrides(store, "nightowl"));
    }

    @Test
    public void theDialogCannotChangeADifferentChannelAndAnExclusionFitsTheLimit() {
        DialogInterface.OnClickListener stale = action("Exclude channel");
        channel = "Quietfern";
        stale.onClick(null, 0);
        assertTrue(store.values.isEmpty());
        for (int i = 0; i < ChannelMemory.MOST; i++) store.values.put("c" + i, "0.50;0.00;" + (1000 + i));
        action("Exclude channel").onClick(null, 0);
        assertEquals(ChannelMemory.MOST, store.values.size());
        assertFalse(store.contains("c0"));
        assertTrue(store.contains("quietfern"));
        action("Include channel").onClick(null, 0);
        assertFalse(store.contains("quietfern"));
        action("Reset volume and speed").onClick(null, 0);
        fixture.events.verify(() -> PlayerEvents.setRate(any(), any()), never());
    }

    @Test
    public void aRejectedVolumeChangeDoesNotStopTwitch() {
        bridges.when(() -> ChannelMemory.setVolume(any(), anyFloat())).thenThrow(new IllegalStateException("gone"));
        action("Reset volume and speed").onClick(null, 0);
        assertTrue(Guard.failed(Features.PLAYBACK_CHANNEL_MEMORY));
        assertFalse(Guard.failed(Features.CORE_PLAYER_HOOKS));
    }

    @Test
    public void theLongestUnusedChannelIsLetGoPastSoMany() {
        for (int i = 0; i < ChannelMemory.MOST - 1; i++) store.values.put("c" + i, "0.50;0.00;" + (1000 + i));
        store.values.put("broken", "0.5");
        ChannelMemory.save(store, "c5", 0.4f, 0f);
        assertEquals(ChannelMemory.MOST, store.values.size());
        ChannelMemory.save(store, "new", 0.4f, 0f);
        assertEquals(ChannelMemory.MOST, store.values.size());
        assertFalse("a value without a time counts as the oldest", store.contains("broken"));
        ChannelMemory.save(store, "newer", 0.4f, 0f);
        assertFalse(store.contains("c0"));
        assertTrue(store.contains("new"));
    }

    @Test
    public void anErrorAtATickTurnsTheFeatureOff() {
        bridges.when(() -> ChannelMemory.streamChannel(stream)).thenThrow(new IllegalStateException("broken"));
        tick();
        assertTrue(Guard.failed(Features.PLAYBACK_CHANNEL_MEMORY));
        assertFalse(ChannelMemory.on());
        assertFalse(ChannelMemory.shown());
    }

    @Test
    public void anErrorInTheRowTurnsTheFeatureOffNotTheMenu() {
        bridges.when(() -> ChannelMemory.streamChannel(stream)).thenThrow(new IllegalStateException("broken"));
        assertFalse(ChannelMemory.shown());
        assertTrue(Guard.failed(Features.PLAYBACK_CHANNEL_MEMORY));
        Switches.reset();
        Switches.set(Features.PLAYBACK_CHANNEL_MEMORY, true);
        assertEquals("the menu's row still reads", "Channel memory · Volume 100%", ChannelMemory.label());
        assertTrue(Guard.failed(Features.PLAYBACK_CHANNEL_MEMORY));
        assertFalse(Guard.failed(Features.CORE_PLAYER_HOOKS));
    }

    @Test
    public void anErrorOnAPickOrInTheListTurnsTheFeatureOff() {
        bridges.when(() -> ChannelMemory.setVolume(any(), anyFloat())).thenThrow(new IllegalStateException("broken"));
        ChannelMemory.picked(fixture.context, presenter, "nightowl", 0.5f);
        assertTrue(Guard.failed(Features.PLAYBACK_CHANNEL_MEMORY));
        Switches.reset();
        Switches.set(Features.PLAYBACK_CHANNEL_MEMORY, true);
        try (MockedConstruction<AlertDialog.Builder> dialogs = mockConstruction(AlertDialog.Builder.class, (builder, context) -> {
            throw new IllegalStateException("no window");
        })) {
            ChannelMemory.choose();
        }
        assertTrue(Guard.failed(Features.PLAYBACK_CHANNEL_MEMORY));
    }

    @Test
    public void thePlayerOnScreenTicksItAndTheMenuHasItsRow() {
        ChannelMemory.save(store, "nightowl", 0.4f, 0f);
        OnScreen.tick();
        assertEquals(0.4f, volume, 0.001f);
        assertTrue(PlayerMenu.rows().stream().anyMatch(row -> row.text.get().startsWith("Channel memory · Volume")));
        Switches.set(Features.PLAYBACK_CHANNEL_MEMORY, false);
        assertFalse(PlayerMenu.rows().stream().anyMatch(row -> row.text.get().startsWith("Channel memory · Volume")));
    }

    @Test
    public void aPickWithNoPlayerYetIsKeptForLater() {
        fixture.events.when(() -> PlayerEvents.wrapperOf(presenter)).thenReturn(null);
        ChannelMemory.picked(fixture.context, presenter, "nightowl", 0.4f);
        assertEquals(0.4f, ChannelMemory.kept(store, "nightowl")[0], 0.001f);
        assertEquals(1f, volume, 0.001f);
    }

    @Test
    public void theBridgesAreEmptyUntilPatched() {
        bridges.close();
        assertNull(ChannelMemory.streamOf(presenter));
        assertNull(ChannelMemory.streamChannel(stream));
        assertNull(ChannelMemory.vodOf(presenter));
        assertNull(ChannelMemory.vodChannel(video));
        assertNull(ChannelMemory.vodId(video));
        ChannelMemory.setVolume(wrapper, 1f);
        bridges = mockStatic(ChannelMemory.class, CALLS_REAL_METHODS);
    }

    @Test
    public void perChannelCaptionsDanmakuAndTranslationOverridesPersistAndRestoreGlobalDefaults() {
        Object prefsBefore = PlayerFixture.read(io.github.sabopura.violatv.core.Settings.class, "preferences");
        PlayerFixture.write(io.github.sabopura.violatv.core.Settings.class, "preferences",
                new io.github.sabopura.violatv.core.MemoryPreferences());
        try {
            // Backward compatibility with v1.5.3 semicolon and comma entries
            store.values.put("legacy_semi", "0.70;1.25;1700000");
            store.values.put("legacy_comma", "0.55,1.50");
            assertArrayEquals(new float[]{0.70f, 1.25f}, ChannelMemory.kept(store, "legacy_semi"), 0.001f);
            assertArrayEquals(new int[]{0, 0, 0}, ChannelMemory.overrides(store, "legacy_semi"));
            assertArrayEquals(new float[]{0.55f, 1.50f}, ChannelMemory.kept(store, "legacy_comma"), 0.001f);
            assertArrayEquals(new float[]{1f, 0f}, ChannelMemory.kept(null, "none"), 0.001f);
            assertArrayEquals(new int[]{0, 0, 0}, ChannelMemory.overrides(null, "none"));

            // 1. Live Captions & Translation per-channel overrides on "alpha" vs unset "beta"
            channel = "alpha";
            assertEquals(ChannelMemory.UNSET, ChannelMemory.captionsOverride(fixture.context));
            assertEquals(ChannelMemory.UNSET, ChannelMemory.captionsOverride(null));
            assertEquals(ChannelMemory.UNSET, ChannelMemory.translationOverride(null));
            assertFalse(ChannelMemory.rememberCaptions(null, true));
            assertFalse(ChannelMemory.rememberTranslation(null, true));

            assertTrue(ChannelMemory.rememberCaptions(fixture.context, false));
            assertTrue(ChannelMemory.rememberTranslation(fixture.context, true));
            assertEquals(ChannelMemory.OFF, ChannelMemory.captionsOverride(fixture.context));
            assertEquals(ChannelMemory.ON, ChannelMemory.translationOverride(fixture.context));
            // Saving volume back to 100% preserves existing toggle overrides instead of deleting the channel entry
            ChannelMemory.picked(fixture.context, presenter, "alpha", 1f);
            assertEquals(ChannelMemory.OFF, ChannelMemory.captionsOverride(fixture.context));
            assertEquals(ChannelMemory.ON, ChannelMemory.translationOverride(fixture.context));

            assertTrue(ChannelMemory.rememberCaptions(fixture.context, true));
            assertTrue(ChannelMemory.rememberTranslation(fixture.context, false));
            assertEquals(ChannelMemory.ON, ChannelMemory.captionsOverride(fixture.context));
            assertEquals(ChannelMemory.OFF, ChannelMemory.translationOverride(fixture.context));

            channel = "beta";
            assertEquals(ChannelMemory.UNSET, ChannelMemory.captionsOverride(fixture.context));
            assertEquals(ChannelMemory.UNSET, ChannelMemory.translationOverride(fixture.context));

            // 2. Danmaku per-channel override: global default is ON, viewer toggles Danmaku OFF on "alpha"
            io.github.sabopura.violatv.core.Settings.set(fixture.context, Features.DANMAKU_CHAT, true);
            assertTrue(io.github.sabopura.violatv.danmaku.DanmakuButton.danmakuOn());
            channel = "alpha";
            io.github.sabopura.violatv.danmaku.DanmakuButton.toggle(fixture.context);
            assertFalse("alpha turns danmaku off", io.github.sabopura.violatv.danmaku.DanmakuButton.danmakuOn());
            assertEquals("1", store.getString(ChannelMemory.META_GLOBAL_DANMAKU, ""));

            // Switching to "beta" (no override) automatically restores global Danmaku ON!
            channel = "beta";
            tick();
            assertTrue("beta gets global danmaku back", io.github.sabopura.violatv.danmaku.DanmakuButton.danmakuOn());
            assertFalse(store.contains(ChannelMemory.META_GLOBAL_DANMAKU));

            // Returning to "alpha" automatically re-applies alpha's Danmaku OFF!
            channel = "alpha";
            ChannelMemory.volume(presenter, fixture.context);
            assertFalse("alpha remembers danmaku off", io.github.sabopura.violatv.danmaku.DanmakuButton.danmakuOn());

            // Switching to a clip (channel == null) restores global Danmaku ON
            channel = "";
            tick();
            assertTrue("clip restores global danmaku", io.github.sabopura.violatv.danmaku.DanmakuButton.danmakuOn());

            // Turning ChannelMemory OFF or pausing ViolaTV (G6) while on "alpha" restores global Danmaku ON cleanly,
            // even while Settings.paused() masks DanmakuButton.danmakuOn() to false!
            channel = "alpha";
            tick();
            assertFalse(io.github.sabopura.violatv.danmaku.DanmakuButton.danmakuOn());
            io.github.sabopura.violatv.core.Settings.pause(fixture.context, true);
            tick();
            assertTrue("global pause restores persistent DANMAKU_CHAT switch via Settings.switched",
                    io.github.sabopura.violatv.core.Settings.switched(Features.DANMAKU_CHAT));
            assertFalse(store.contains(ChannelMemory.META_GLOBAL_DANMAKU));
            io.github.sabopura.violatv.core.Settings.pause(fixture.context, false);

            // Entering an overridden channel while Guard.failed(DANMAKU_CHAT) is true still saves true persistent switch
            tick(); // re-applies alpha's OFF override (META="1")
            assertFalse(io.github.sabopura.violatv.core.Settings.switched(Features.DANMAKU_CHAT));
            ChannelMemory.left(fixture.context);
            assertTrue("leaving player restores global Danmaku ON",
                    io.github.sabopura.violatv.core.Settings.switched(Features.DANMAKU_CHAT));

            Guard.failed(Features.DANMAKU_CHAT, new IllegalStateException("danmaku err"));
            assertFalse("danmakuOn() is masked false by Guard.failed",
                    io.github.sabopura.violatv.danmaku.DanmakuButton.danmakuOn());
            tick(); // enters alpha while DANMAKU_CHAT failed -> must still capture switched(true) into META="1"!
            assertEquals("1", store.getString(ChannelMemory.META_GLOBAL_DANMAKU, ""));
            java.util.Arrays.fill((boolean[]) PlayerFixture.read(Guard.class, "FAILED"), false);

            // ChannelMemory.left(null) falls back to App.context(), and handles null App.context() + errors cleanly
            io.github.sabopura.violatv.Fields.write(io.github.sabopura.violatv.core.App.class, "context", fixture.context);
            ChannelMemory.left(null);
            assertTrue(io.github.sabopura.violatv.core.Settings.switched(Features.DANMAKU_CHAT));
            io.github.sabopura.violatv.Fields.write(io.github.sabopura.violatv.core.App.class, "context", null);
            ChannelMemory.left(null);

            tick(); // re-applies alpha's OFF override
            assertFalse(io.github.sabopura.violatv.danmaku.DanmakuButton.danmakuOn());
            Switches.set(Features.PLAYBACK_CHANNEL_MEMORY, false);
            tick();
            assertTrue("turning ChannelMemory off restores global danmaku",
                    io.github.sabopura.violatv.danmaku.DanmakuButton.danmakuOn());
            assertNull(ChannelMemory.activeChannel(fixture.context));
            assertFalse(ChannelMemory.rememberCaptions(fixture.context, false));
            assertFalse(ChannelMemory.rememberTranslation(fixture.context, false));

            // Cold-restart recovery from persisted META_GLOBAL_DANMAKU + external Settings flip detection
            Switches.set(Features.PLAYBACK_CHANNEL_MEMORY, true);
            io.github.sabopura.violatv.core.Settings.set(fixture.context, Features.DANMAKU_CHAT, false);
            store.values.put(ChannelMemory.META_GLOBAL_DANMAKU, "1");
            PlayerFixture.write(ChannelMemory.class, "danmakuOverridden", false);
            channel = "alpha"; // has danmaku = OFF (-1), while cold-start META says global was ON ("1")
            tick();
            assertFalse(io.github.sabopura.violatv.danmaku.DanmakuButton.danmakuOn());
            // Viewer flips master Danmaku switch ON in ViolaTV Settings while on "alpha"
            io.github.sabopura.violatv.core.Settings.set(fixture.context, Features.DANMAKU_CHAT, true);
            tick();
            assertTrue(io.github.sabopura.violatv.danmaku.DanmakuButton.danmakuOn());
            assertEquals(ChannelMemory.UNSET, ChannelMemory.overrides(store, "alpha")[1]);

            // Toggling Danmaku ON for "beta" when global is OFF, plus LRU eviction ignoring META_GLOBAL_DANMAKU
            io.github.sabopura.violatv.core.Settings.set(fixture.context, Features.DANMAKU_CHAT, false);
            channel = "beta";
            io.github.sabopura.violatv.danmaku.DanmakuButton.toggle(fixture.context);
            assertTrue(io.github.sabopura.violatv.danmaku.DanmakuButton.danmakuOn());
            assertEquals("0", store.getString(ChannelMemory.META_GLOBAL_DANMAKU, ""));
            store.values.clear();
            store.values.put(ChannelMemory.META_GLOBAL_DANMAKU, "0");
            for (int i = 0; i < ChannelMemory.MOST; i++) {
                store.values.put("ch" + i, "0.85;0.00;" + (100 + i) + ";0;0;0");
            }
            ChannelMemory.save(store, "nightowl", 0.7f, 0f);
            assertTrue("meta key is never evicted as a channel", store.contains(ChannelMemory.META_GLOBAL_DANMAKU));
            assertFalse(store.contains("ch0"));

            // Unapplied DANMAKU_CHAT, null context, and exception handling in onDanmakuToggled
            ChannelMemory.onDanmakuToggled(null, false, true);
            fixture.appliedWithout("danmaku.chat");
            ChannelMemory.onDanmakuToggled(fixture.context, false, true);
            tick();
            Switches.set(Features.PLAYBACK_CHANNEL_MEMORY, false);
            tick();
            fixture.appliedWithout();
            Switches.set(Features.PLAYBACK_CHANNEL_MEMORY, true);
            io.github.sabopura.violatv.Fields.noPlayer();
            assertNull(ChannelMemory.activeChannel(fixture.context));
            fixture.onScreen(presenter, view, media, 0L);
            Context brokenCtx = org.mockito.Mockito.mock(Context.class);
            when(brokenCtx.getApplicationContext()).thenThrow(new IllegalStateException("broken"));
            ChannelMemory.onDanmakuToggled(brokenCtx, true, false);
            assertTrue(Guard.failed(Features.PLAYBACK_CHANNEL_MEMORY));
            java.util.Arrays.fill((boolean[]) PlayerFixture.read(Guard.class, "FAILED"), false);
            ChannelMemory.left(brokenCtx);
            assertTrue(Guard.failed(Features.PLAYBACK_CHANNEL_MEMORY));
        } finally {
            io.github.sabopura.violatv.Fields.write(io.github.sabopura.violatv.core.App.class, "context", null);
            io.github.sabopura.violatv.core.Settings.pause(fixture.context, false);
            PlayerFixture.write(io.github.sabopura.violatv.core.Settings.class, "preferences", prefsBefore);
        }
    }
}
