package app.hushmessenger.extension;

import android.app.Application;
import android.app.Notification;
import android.content.Intent;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Looper;
import java.time.Duration;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ServiceController;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

/** Keep voice messages playing (#308): leaving the chat keeps the clip going under a notification with Pause and Stop. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36)
public class VoiceKeepTest {
    /** Messenger's player wrapper as fQr's implementations answer it: MediaPlayer's own calls. */
    public static final class Clip {
        boolean playing = true;
        int position = 4000;
        public boolean isPlaying() { return playing; }
        public void pause() { playing = false; }
        public void start() { playing = true; }
        public int getCurrentPosition() { return position; }
        public int getDuration() { return 10000; }
        public void seekTo(int to) { position = to; }
    }

    /** The player (LX/e7N on 591), holding its wrapper. */
    static final class Player {
        Object A02;
        Player(Clip clip) { A02 = clip; }
    }

    /** The voice player manager (LX/79v): its current player and an audio focus listener. */
    static final class Manager {
        final AudioManager.OnAudioFocusChangeListener A05 = change -> { };
        final Player A02;
        Manager(Player player) { A02 = player; }
    }

    /** A bubble's controller (LX/96D): its clip's Uri and its player. */
    static final class Controller {
        final Uri A01 = Uri.parse("file:///voice.mp4");
        final Player A03;
        Controller(Player player) { A03 = player; }
    }

    /** The hooked pauses, each asking first the way the patch has it. */
    private static boolean managerPause(Manager manager) { return VoiceKeep.keep(manager); }
    private static boolean controllerPause(Controller controller) { return VoiceKeep.keep(controller); }

    /** The chat screen's onPause and a bubble leaving the screen, calling those pauses. */
    private static boolean onPause(Manager manager) { return managerPause(manager); }
    private static boolean unmount(Controller controller) { return controllerPause(controller); }
    private static boolean recordingStarts(Manager manager) { return managerPause(manager); }

    /** The manager's stop (LX/79v;->A05()V), which stops and releases its player, asking first the way the patch has it. */
    private static boolean managerStop(Manager manager) { return VoiceKeep.keep(manager); }
    private static boolean accountSwitch(Manager manager) { return managerStop(manager); }

    /**
     * The chat's fragment (LX/1uQ): its onPause goes through a visibility tracker to the chat's pause handler
     * (LX/8qK;->FD7()V), which stops the manager a few calls below onPause.
     */
    static final class ChatFragment {
        final Manager manager;
        boolean kept;
        ChatFragment(Manager manager) { this.manager = manager; }
        void onPause() { kept = tracker(); }
        private boolean tracker() { return pauseHandler(); }
        private boolean pauseHandler() { return managerStop(manager); }
    }

    private Application app;

    @Before public void reset() {
        app = RuntimeEnvironment.getApplication();
        Settings.initialize(app);
        Settings.preferences.edit().clear().commit();
        Settings.hookErrors.clear();
        VoiceKeep.resetForTests();
    }

    @Test public void leavingTheChatKeepsTheClipAndItsBubbleLeavingToo() {
        Clip clip = new Clip();
        Player player = new Player(clip);
        assertFalse("off", onPause(new Manager(player)));
        assertNull(shadowOf(app).getNextStartedService());

        Settings.preferences.edit().putBoolean(VoiceKeep.KEY, true).commit();
        assertFalse("a recording starting still pauses it", recordingStarts(new Manager(player)));
        assertFalse("a bubble scrolled away still pauses it", unmount(new Controller(player)));
        assertTrue(onPause(new Manager(player)));
        Intent started = shadowOf(app).getNextStartedService();
        assertEquals(VoiceKeepService.class.getName(), started.getComponent().getClassName());
        assertSame(clip, VoiceKeep.kept.target);
        assertTrue("its bubble going with the chat is skipped too", unmount(new Controller(player)));
        assertTrue(clip.playing);

        VoiceKeep.kept = null;
        clip.playing = false;
        assertFalse("a paused clip has nothing to keep", onPause(new Manager(player)));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /** 0.35.0 kept the clip at the composer's pause, then the chat's stop right after it killed the clip (#308). */
    @Test public void theChatsStopKeepsTheClipToo() {
        Settings.preferences.edit().putBoolean(VoiceKeep.KEY, true).commit();
        Clip clip = new Clip();
        Manager manager = new Manager(new Player(clip));
        assertFalse("a stop that isn't the chat leaving still stops it", accountSwitch(manager));
        assertNull(VoiceKeep.kept);

        assertTrue(onPause(manager));
        assertTrue("the stop after the composer's pause is skipped for the kept clip", managerStop(manager));
        assertTrue(clip.playing);

        VoiceKeep.resetForTests();
        ChatFragment chat = new ChatFragment(manager);
        chat.onPause();
        assertTrue("the chat's pause handler stopping it first keeps it", chat.kept);
        assertSame(clip, VoiceKeep.kept.target);
        assertEquals(VoiceKeepService.class.getName(), shadowOf(app).getNextStartedService().getComponent().getClassName());
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void theNotificationPausesPlaysStopsAndGoesWhenTheClipEnds() throws Exception {
        Clip clip = new Clip();
        VoiceKeep.kept = VoiceKeep.Player.of(clip);
        ServiceController<VoiceKeepService> service = Robolectric.buildService(VoiceKeepService.class, new Intent(app, VoiceKeepService.class)).create().startCommand(0, 1);
        Notification shown = shadowOf(service.get()).getLastForegroundNotification();
        assertEquals("Voice message playing", shown.extras.getCharSequence(Notification.EXTRA_TITLE).toString());
        assertEquals(2, shown.actions.length);
        assertEquals("Pause", shown.actions[0].title.toString());
        assertEquals("Stop", shown.actions[1].title.toString());

        service.withIntent(new Intent(app, VoiceKeepService.class).setAction(VoiceKeepService.PAUSE)).startCommand(0, 2);
        assertFalse(clip.playing);
        shown = shadowOf(service.get()).getLastForegroundNotification();
        assertEquals("Voice message paused", shown.extras.getCharSequence(Notification.EXTRA_TITLE).toString());
        assertEquals("Play", shown.actions[0].title.toString());
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(VoiceKeepService.CHECK_MS * 3));
        assertNotNull("paused here, it stays", VoiceKeep.kept);

        service.withIntent(new Intent(app, VoiceKeepService.class).setAction(VoiceKeepService.PLAY)).startCommand(0, 3);
        assertTrue(clip.playing);
        clip.playing = false;
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(VoiceKeepService.CHECK_MS + 100));
        assertNull("the clip ended, so the service let go", VoiceKeep.kept);
        assertTrue(shadowOf(service.get()).isStoppedBySelf());

        clip.playing = true;
        VoiceKeep.kept = VoiceKeep.Player.of(clip);
        ServiceController<VoiceKeepService> again = Robolectric.buildService(VoiceKeepService.class, new Intent(app, VoiceKeepService.class).setAction(VoiceKeepService.STOP)).create().startCommand(0, 1);
        assertEquals("Stop lets the clip reach its end", 9950, clip.position);
        assertTrue(clip.playing);
        assertNull(VoiceKeep.kept);
        assertTrue(shadowOf(again.get()).isStoppedBySelf());
        assertTrue(Settings.hookErrors.isEmpty());
    }
}
