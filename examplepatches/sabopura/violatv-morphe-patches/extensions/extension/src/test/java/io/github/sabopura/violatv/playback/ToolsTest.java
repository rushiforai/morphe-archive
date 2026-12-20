package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import java.util.Locale;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Patched;
import io.github.sabopura.violatv.core.Switches;
import io.github.sabopura.violatv.danmaku.DanmakuButton;

/** The player's tools as Clear Stage lists them: each shows with its feature, runs that feature's own action, and fails alone. */
public class ToolsTest {
    private static final int GEAR = 24;
    private PlayerFixture fixture;
    private final Object player = new Object();
    private final Object media = new Object();
    private View view;
    private ViewGroup theatre;

    @Before
    public void start() {
        fixture = new PlayerFixture();
        view = fixture.theatreView();
        theatre = (ViewGroup) view.getParent();
        when(fixture.context.getResources().getIdentifier(eq(Tools.GEAR), eq("id"), anyString())).thenReturn(GEAR);
    }

    @After
    public void stop() {
        fixture.close();
    }

    private View button(int id) {
        View button = fixture.view();
        when(theatre.findViewById(id)).thenReturn(button);
        return button;
    }

    @Test
    public void withoutAPlayerOnTheStreamScreenNoToolShows() {
        assertFalse(Tools.playerOnScreen());
        assertNull(Tools.player());
        for (String tool : Tools.ALL) assertFalse(tool, Tools.available(tool));
        assertNull(Tools.gear());
        // A player out of the window, or outside the stream screen's video container, is not on screen.
        View loose = fixture.view();
        fixture.onScreen(player, loose, media, 0);
        assertFalse(Tools.playerOnScreen());
        when(loose.isAttachedToWindow()).thenReturn(false);
        assertFalse(Tools.playerOnScreen());
        assertNull(Tools.control("mute_button"));
    }

    @Test
    public void eachToolShowsWithItsFeature() {
        fixture.onScreen(player, view, media, 0);
        assertTrue(Tools.playerOnScreen());
        assertSame(view, Tools.player());
        assertTrue(Tools.available(Tools.RELOAD));
        assertTrue(Tools.available(Tools.SLEEP));
        assertTrue(Tools.available(Tools.AUDIO_ONLY));
        assertTrue(Tools.available(Tools.CAPTIONS));
        assertTrue(Tools.available(Tools.SPEED));
        assertTrue(Tools.available(Tools.LOCK));
        assertTrue(Tools.available(Tools.DANMAKU));
        assertFalse("no mute button on the player yet", Tools.available(Tools.MUTE));
        assertFalse("no gear yet", Tools.available(Tools.QUALITY));
        assertFalse("a live stream has no chapters", Tools.available(Tools.CHAPTERS));
        fixture.kind(player, false);
        assertFalse("a video starts over when reloaded (QA 1.1.0, R1-24)", Tools.available(Tools.RELOAD));
        fixture.kind(player, true);
        assertFalse("not a tool", Tools.available("unknown"));
        button(PlayerFixture.MUTE);
        View gear = button(GEAR);
        assertTrue(Tools.available(Tools.MUTE));
        assertTrue(Tools.available(Tools.QUALITY));
        assertSame(gear, Tools.gear());
        try (MockedStatic<VodChapters> chapters = mockStatic(VodChapters.class, CALLS_REAL_METHODS)) {
            chapters.when(VodChapters::shown).thenReturn(true);
            assertTrue(Tools.available(Tools.CHAPTERS));
        }
        for (int feature : new int[] {Features.PLAYBACK_SPEED, Features.PLAYBACK_MUTE_LOCK, Features.PLAYBACK_LIVE_CAPTIONS}) Switches.set(feature, false);
        for (String tool : new String[] {Tools.SPEED, Tools.MUTE, Tools.LOCK, Tools.CAPTIONS}) assertFalse(tool, Tools.available(tool));
        Switches.set(Features.PLAYBACK_AUDIO_ONLY, false);
        assertTrue("manual audio-only works even when automatic mobile/face-down switch is off", Tools.available(Tools.AUDIO_ONLY));
        Guard.failed(Features.PLAYBACK_AUDIO_ONLY, new IllegalStateException("broken"));
        assertFalse(Tools.available(Tools.AUDIO_ONLY));
        Guard.failed(Features.DANMAKU_CHAT, new IllegalStateException("broken"));
        assertFalse(Tools.available(Tools.DANMAKU));
    }

    @Test
    public void aToolThatIsNotPatchedInDoesNotShow() {
        PlayerFixture.write(PlayerEvents.class, "patched", Patched.parse("{\"twitch\":\"32.2.0\",\"applied\":{\"core.player_hooks\":[]},\"skipped\":{}}"));
        fixture.onScreen(player, view, media, 0);
        for (String tool : new String[] {Tools.AUDIO_ONLY, Tools.CAPTIONS, Tools.RELOAD, Tools.SLEEP, Tools.SPEED, Tools.MUTE, Tools.LOCK, Tools.DANMAKU, Tools.CHAPTERS}) {
            assertFalse(tool, Tools.available(tool));
        }
        assertEquals("the quality can't be read without audio only's bridges", "Player settings", Tools.state(Tools.QUALITY));
    }

    @Test
    public void namesAndStatesInBothLanguages() {
        fixture.onScreen(player, view, media, 0);
        String[] titles = {"Quality", "Audio", "Captions", "Reload", "Sleep", "Danmaku", "Speed", "Mute", "Lock", "Chapters"};
        for (int i = 0; i < Tools.ALL.length; i++) assertEquals(titles[i], Tools.title(Tools.ALL[i]));
        assertEquals("unknown", Tools.title("unknown"));
        assertEquals("Off", Tools.state(Tools.AUDIO_ONLY));
        assertEquals("On", Tools.state(Tools.CAPTIONS));
        assertEquals("Now", Tools.state(Tools.RELOAD));
        assertEquals("Off", Tools.state(Tools.SLEEP));
        assertEquals("1x", Tools.state(Tools.SPEED));
        assertEquals("Off", Tools.state(Tools.MUTE));
        assertEquals("Touch off", Tools.state(Tools.LOCK));
        assertEquals("Jump", Tools.state(Tools.CHAPTERS));
        assertEquals("Player settings", Tools.state(Tools.QUALITY));
        assertNull(Tools.state("unknown"));
        assertTrue(Tools.flips(Tools.AUDIO_ONLY));
        assertFalse(Tools.flips(Tools.CAPTIONS));
        assertTrue(Tools.flips(Tools.DANMAKU));
        assertTrue(Tools.flips(Tools.MUTE));
        assertFalse(Tools.flips(Tools.RELOAD));
        Locale.setDefault(Locale.JAPANESE);
        String[] japanese = {"画質", "音声のみ", "字幕", "再読み込み", "スリープ", "弾幕", "速度", "消音", "ロック", "チャプター"};
        for (int i = 0; i < Tools.ALL.length; i++) assertEquals(japanese[i], Tools.title(Tools.ALL[i]));
        assertEquals("オフ", Tools.state(Tools.AUDIO_ONLY));
        assertEquals("オン", Tools.state(Tools.CAPTIONS));
        assertEquals("オフ", Tools.state(Tools.SLEEP));
        assertEquals("今すぐ", Tools.state(Tools.RELOAD));
    }

    @Test
    public void theStateIsWhatTheRowSaysAfterItsName() {
        assertEquals("1.5x", Tools.after("Playback speed: 1.5x"));
        assertEquals("15 min left", Tools.after("Sleep timer: 15 min left"));
        assertEquals("あと 15 分", Tools.after("スリープタイマー：あと 15 分"));
        assertEquals("Mute", Tools.after("Mute"));
        assertNull(Tools.after("Sleep timer: "));
        assertNull(Tools.after(null));
    }

    @Test
    public void danmakuAndMuteShowWhetherTheyAreOn() {
        fixture.onScreen(player, view, media, 0);
        try (MockedStatic<DanmakuButton> danmaku = mockStatic(DanmakuButton.class)) {
            danmaku.when(DanmakuButton::danmakuOn).thenReturn(true);
            assertTrue(Tools.active(Tools.DANMAKU));
            assertEquals("On", Tools.state(Tools.DANMAKU));
            danmaku.when(DanmakuButton::danmakuOn).thenThrow(new IllegalStateException("broken"));
            assertFalse(Tools.active(Tools.DANMAKU));
            assertTrue(Guard.failed(Features.DANMAKU_CHAT));
        }
        View mute = button(PlayerFixture.MUTE);
        Context context = fixture.context;
        when(context.getResources().getIdentifier(eq("mute_button_text"), eq("string"), anyString())).thenReturn(40);
        when(context.getString(40)).thenReturn("Mute");
        when(mute.getContentDescription()).thenReturn("Mute");
        assertTrue("Twitch's button says Mute while muted", Tools.active(Tools.MUTE));
        assertEquals("On", Tools.state(Tools.MUTE));
        assertFalse(Tools.active(Tools.RELOAD));
    }

    @Test
    public void theQualityIsReadWhereAudioOnlyCanReadIt() {
        fixture.onScreen(player, view, media, 0);
        Object quality = new Object();
        try (MockedStatic<AudioOnly> audio = mockStatic(AudioOnly.class, CALLS_REAL_METHODS)) {
            audio.when(() -> AudioOnly.quality(media)).thenReturn(quality);
            audio.when(() -> AudioOnly.name(quality)).thenReturn("1080p60");
            audio.when(() -> AudioOnly.autoQuality(media)).thenReturn(true);
            assertEquals("Auto · 1080p60", Tools.state(Tools.QUALITY));
            audio.when(() -> AudioOnly.autoQuality(media)).thenReturn(false);
            assertEquals("1080p60", Tools.state(Tools.QUALITY));
            audio.when(() -> AudioOnly.name(quality)).thenReturn("a name far too long to be a quality");
            assertEquals("Player settings", Tools.state(Tools.QUALITY));
            audio.when(() -> AudioOnly.name(quality)).thenReturn("");
            assertEquals("Player settings", Tools.state(Tools.QUALITY));
            audio.when(() -> AudioOnly.quality(media)).thenThrow(new IllegalStateException("released"));
            assertNull(Tools.state(Tools.QUALITY));
            assertTrue("quality is Clear Stage's own", Guard.failed(Features.INTERFACE_CLEAR_STAGE));
        }
    }

    @Test
    public void aTapRunsTheFeaturesOwnAction() {
        fixture.onScreen(player, view, media, 0);
        Tools.tap(Tools.RELOAD, view);
        fixture.events.verify(() -> PlayerEvents.retry(player, 0, true));
        try (MockedStatic<PickSheet> sheets = mockStatic(PickSheet.class)) {
            Tools.tap(Tools.SLEEP, view);
            Tools.tap(Tools.SPEED, view);
            // The sleep timer's and the speed's own lists, each in a sheet from the bottom.
            sheets.verify(() -> PickSheet.show(any(), org.mockito.ArgumentMatchers.anyInt(), eq("Sleep timer"), any(), org.mockito.ArgumentMatchers.anyInt(), any()));
            sheets.verify(() -> PickSheet.show(any(), org.mockito.ArgumentMatchers.anyInt(), eq("Playback speed"), any(), org.mockito.ArgumentMatchers.anyInt(), any()));
        }
        try (MockedStatic<VodChapters> chapters = mockStatic(VodChapters.class);
             MockedStatic<TouchLock> lock = mockStatic(TouchLock.class);
             MockedStatic<DanmakuButton> danmaku = mockStatic(DanmakuButton.class);
             MockedStatic<AudioOnly> audioOnly = mockStatic(AudioOnly.class);
             MockedStatic<CaptionHistorySheet> captionSheet = mockStatic(CaptionHistorySheet.class)) {
            chapters.when(VodChapters::shown).thenReturn(true);
            lock.when(TouchLock::muteShown).thenReturn(true);
            lock.when(TouchLock::on).thenReturn(true);
            audioOnly.when(AudioOnly::manualAllowed).thenReturn(true);
            audioOnly.when(AudioOnly::menuShown).thenReturn(true);
            audioOnly.when(AudioOnly::active).thenReturn(true);
            assertTrue(Tools.active(Tools.AUDIO_ONLY));
            assertEquals("On", Tools.state(Tools.AUDIO_ONLY));
            Tools.tap(Tools.AUDIO_ONLY, view);
            Tools.tap(Tools.CAPTIONS, view);
            Tools.tap(Tools.CHAPTERS, view);
            Tools.tap(Tools.MUTE, view);
            Tools.tap(Tools.LOCK, view);
            Tools.tap(Tools.DANMAKU, view);
            audioOnly.verify(AudioOnly::manualToggle);
            captionSheet.verify(CaptionHistorySheet::show);
            chapters.verify(VodChapters::choose);
            lock.verify(TouchLock::toggleMute);
            lock.verify(TouchLock::lock);
            danmaku.verify(() -> DanmakuButton.toggle(fixture.context));
        }
        View gear = button(GEAR);
        Tools.tap(Tools.QUALITY, view);
        verify(gear).performClick();
        Tools.tap("unknown", view);
    }

    @Test
    public void reloadAndTheSleepTimerWorkWithTheirSwitchesOffAndATimerTurnsItsSwitchOn() {
        Object before = PlayerFixture.read(io.github.sabopura.violatv.core.Settings.class, "preferences");
        PlayerFixture.write(io.github.sabopura.violatv.core.Settings.class, "preferences", new io.github.sabopura.violatv.core.MemoryPreferences());
        try {
            fixture.onScreen(player, view, media, 0);
            Switches.set(Features.PLAYBACK_RELOAD, false);
            Switches.set(Features.PLAYBACK_SLEEP_TIMER, false);
            assertTrue(Tools.available(Tools.RELOAD));
            assertTrue(Tools.available(Tools.SLEEP));
            assertTrue(Tools.available(Tools.AUDIO_ONLY));
            assertTrue(Tools.available(Tools.DANMAKU));
            io.github.sabopura.violatv.core.Settings.pause(fixture.context, true);
            assertFalse(Tools.available(Tools.AUDIO_ONLY));
            assertFalse(Tools.available(Tools.DANMAKU));
            io.github.sabopura.violatv.core.Settings.pause(fixture.context, false);
            Tools.tap(Tools.RELOAD, view);
            fixture.events.verify(() -> PlayerEvents.retry(player, 0, true));
            try (MockedStatic<PickSheet> sheets = mockStatic(PickSheet.class)) {
                Tools.tap(Tools.SLEEP, view);
                sheets.verify(() -> PickSheet.show(any(), org.mockito.ArgumentMatchers.anyInt(), any(), any(), org.mockito.ArgumentMatchers.anyInt(), any()));
            }
            assertTrue("the timer stops the player only with its switch on", io.github.sabopura.violatv.core.Settings.switched(Features.PLAYBACK_SLEEP_TIMER));
            Guard.failed(Features.PLAYBACK_RELOAD, new IllegalStateException("broken"));
            assertFalse(Tools.available(Tools.RELOAD));
        } finally {
            PlayerFixture.write(io.github.sabopura.violatv.core.Settings.class, "preferences", before);
        }
    }

    @Test
    public void aToolThatCannotBeUsedDoesNothingOnATap() {
        Tools.tap(Tools.RELOAD, view);
        fixture.events.verify(() -> PlayerEvents.retry(any(), any(), any(Boolean.class)), never());
        fixture.onScreen(player, view, media, 0);
        View gear = button(GEAR);
        when(theatre.findViewById(GEAR)).thenReturn(gear, (View) null);
        Tools.tap(Tools.QUALITY, view);
        verify(gear, never()).performClick();
    }

    @Test
    public void aToolThatFailsTurnsItsOwnFeatureOff() {
        fixture.onScreen(player, view, media, 0);
        fixture.events.when(() -> PlayerEvents.retry(player, 0, true)).thenThrow(new IllegalStateException("released"));
        Tools.tap(Tools.RELOAD, view);
        assertTrue(Guard.failed(Features.PLAYBACK_RELOAD));
        assertFalse(Guard.failed(Features.INTERFACE_CLEAR_STAGE));
        try (MockedStatic<Sleep> sleep = mockStatic(Sleep.class, CALLS_REAL_METHODS)) {
            sleep.when(Sleep::label).thenThrow(new IllegalStateException("broken"));
            assertNull(Tools.state(Tools.SLEEP));
            assertTrue(Guard.failed(Features.PLAYBACK_SLEEP_TIMER));
        }
        try (MockedStatic<Speed> speed = mockStatic(Speed.class, CALLS_REAL_METHODS)) {
            speed.when(Speed::on).thenThrow(new IllegalStateException("broken"));
            assertFalse(Tools.available(Tools.SPEED));
            assertTrue(Guard.failed(Features.PLAYBACK_SPEED));
        }
        assertEquals(Features.PLAYBACK_AUDIO_ONLY, Tools.featureOf(Tools.AUDIO_ONLY));
        assertEquals(Features.PLAYBACK_LIVE_CAPTIONS, Tools.featureOf(Tools.CAPTIONS));
        assertEquals(Features.PLAYBACK_VOD_CHAPTERS, Tools.featureOf(Tools.CHAPTERS));
        assertEquals(Features.PLAYBACK_MUTE_LOCK, Tools.featureOf(Tools.LOCK));
        assertEquals(Features.PLAYBACK_MUTE_LOCK, Tools.featureOf(Tools.MUTE));
        assertEquals(Features.DANMAKU_CHAT, Tools.featureOf(Tools.DANMAKU));
        assertEquals(Features.INTERFACE_CLEAR_STAGE, Tools.featureOf(Tools.QUALITY));
    }
}
