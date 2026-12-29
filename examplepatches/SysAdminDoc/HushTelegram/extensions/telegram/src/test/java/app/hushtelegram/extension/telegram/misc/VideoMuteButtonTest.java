/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.app.Activity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

/** The video viewer's mute button (#185): where it sits, when it shows, and that a tap mutes that one video through the player. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = {VideoMuteButtonTest.Viewer.class, VideoMuteButtonTest.Player.class}, instrumentedPackages = "app.hushtelegram.extension.telegram.misc")
public class VideoMuteButtonTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** The viewer as the stubs reach it: its speed and quality button and its player. */
    static final class FakeViewer {
        View settings;
        Object player;
    }

    @Implements(value = VideoMuteButton.class, isInAndroidSdk = false)
    public static class Viewer {
        @Implementation protected static Object settingsItem(Object viewer) { return ((FakeViewer) viewer).settings; }
        @Implementation protected static Object player(Object viewer) { return ((FakeViewer) viewer).player; }
    }

    /** What the player's own mute was told, in order. */
    @Implements(value = VideoSound.class, isInAndroidSdk = false)
    public static class Player {
        static final List<String> TOLD = new ArrayList<>();

        @Implementation protected static void stockSetMute(Object player, boolean mute) { TOLD.add(player + (mute ? " muted" : " sound")); }
    }

    private Activity activity;
    private LinearLayout bar;
    private FakeViewer viewer;

    @Before public void setUp() {
        restore();
        activity = Robolectric.buildActivity(Activity.class).setup().get();
        bar = new LinearLayout(activity);
        viewer = new FakeViewer();
        viewer.settings = new FrameLayout(activity);
        int width = Math.round(48 * activity.getResources().getDisplayMetrics().density);
        bar.addView(new FrameLayout(activity), new LinearLayout.LayoutParams(width, ViewGroup.LayoutParams.MATCH_PARENT));
        bar.addView(viewer.settings, new LinearLayout.LayoutParams(width, ViewGroup.LayoutParams.MATCH_PARENT));
        bar.addView(new FrameLayout(activity), new LinearLayout.LayoutParams(width, ViewGroup.LayoutParams.MATCH_PARENT));
        activity.setContentView(bar);
    }

    @After public void restore() {
        VideoMuteButton.reset();
        VideoSound.reset();
        Player.TOLD.clear();
        PauseForTests.resume();
        Settings.VIDEO_MUTE_BUTTON.resetToDefault();
        Settings.VIDEO_STARTS_SILENT.resetToDefault();
        HookStatus.clear();
    }

    private VideoMuteButton.MuteButton button() {
        return (VideoMuteButton.MuteButton) bar.findViewWithTag(VideoMuteButton.TAG);
    }

    /** The bar laid out again, as after Telegram shows or hides a button. */
    private VideoMuteButton.MuteButton laidOut() {
        VideoMuteButton.MuteButton button = button();
        button.onGlobalLayout();
        return button;
    }

    @Test public void theButtonSitsJustBeforeTheSettingsButtonAndShowsOnlyWithItAndTheSwitch() {
        VideoMuteButton.viewer(viewer);
        VideoMuteButton.viewer(viewer);
        assertEquals("one button, however often the bar is built", 4, bar.getChildCount());
        assertSame(button(), bar.getChildAt(1));
        assertSame(viewer.settings, bar.getChildAt(2));
        assertEquals(viewer.settings.getLayoutParams().width, button().getLayoutParams().width);
        assertEquals("off by default, so the bar looks like Telegram's", View.GONE, laidOut().getVisibility());

        Settings.VIDEO_MUTE_BUTTON.save(true);
        assertEquals(View.VISIBLE, laidOut().getVisibility());
        assertEquals("a tap mutes", "Mute", String.valueOf(button().getContentDescription()));
        viewer.settings.setVisibility(View.GONE);
        assertEquals("a photo or the editor has no settings button, and no mute button", View.GONE, laidOut().getVisibility());
        viewer.settings.setVisibility(View.VISIBLE);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertEquals("paused, the bar is Telegram's", View.GONE, laidOut().getVisibility());
    }

    @Test public void aTapMutesThatVideoUntilTappedAgainAndTheNextVideoPlaysAsUsual() {
        Settings.VIDEO_MUTE_BUTTON.save(true);
        VideoMuteButton.viewer(viewer);
        Object first = "first";
        viewer.player = first;
        VideoSound.setMute(first, 0);
        assertFalse(laidOut().speaker.muted);

        button().performClick();
        assertTrue("drawn crossed out", button().speaker.muted);
        assertEquals("Unmute", String.valueOf(button().getContentDescription()));
        // Buffering and the first frame tell the player again, and the mute holds.
        VideoSound.setMute(first, 0);
        VideoSound.setMute(first, 0);
        button().performClick();
        assertFalse(button().speaker.muted);
        assertEquals(Arrays.asList("first sound", "first muted", "first muted", "first muted", "first sound"), Player.TOLD);
        assertTrue(String.join("\n", HookStatus.report()).contains(VideoMuteButton.TOGGLED + " 2"));

        button().performClick();
        Object next = "next";
        viewer.player = next;
        VideoSound.setMute(next, 0);
        assertEquals("the next video gets a new player and its sound", "next sound", Player.TOLD.get(Player.TOLD.size() - 1));
        assertFalse(button().speaker.muted);
    }

    @Test public void startVideosWithoutSoundAndTheVolumeKeysStillWorkAroundIt() {
        Settings.VIDEO_MUTE_BUTTON.save(true);
        Settings.VIDEO_STARTS_SILENT.save(true);
        VideoMuteButton.viewer(viewer);
        Object player = "video";
        viewer.player = player;
        VideoSound.setMute(player, 0);
        assertTrue("a video started without sound shows as muted", laidOut().speaker.muted);

        button().performClick();
        VideoSound.setMute(player, 0);
        assertEquals("unmuted from the button, it keeps its sound", "video sound", Player.TOLD.get(Player.TOLD.size() - 1));
        button().performClick();
        VideoSound.volumeKey(player, new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_VOLUME_UP));
        assertEquals("a volume key gives it back, as for a silent start", "video sound", Player.TOLD.get(Player.TOLD.size() - 1));
        assertFalse(button().speaker.muted);
        VideoSound.setMute(player, 0);
        assertEquals("video sound", Player.TOLD.get(Player.TOLD.size() - 1));
    }

    @Test public void withNoPlayerOrTelegramsOwnMuteATapSaysSoAndChangesNothing() {
        Settings.VIDEO_MUTE_BUTTON.save(true);
        VideoMuteButton.viewer(viewer);
        laidOut().performClick();
        ShadowLooper.idleMainLooper();
        assertEquals("Start the video first", ShadowToast.getTextOfLatestToast());
        assertTrue(Player.TOLD.isEmpty());

        Object cast = "cast";
        viewer.player = cast;
        VideoSound.setMute(cast, 1);
        button().performClick();
        ShadowLooper.idleMainLooper();
        assertEquals("Telegram keeps this video muted right now", ShadowToast.getTextOfLatestToast());
        assertEquals(Arrays.asList("cast muted"), Player.TOLD);
        assertTrue(button().speaker.muted);
    }
}
