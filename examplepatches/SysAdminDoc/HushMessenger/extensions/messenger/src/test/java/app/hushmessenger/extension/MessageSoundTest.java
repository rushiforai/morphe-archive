package app.hushmessenger.extension;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.media.AudioAttributes;
import android.net.Uri;
import java.io.File;
import java.nio.file.Files;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/**
 * Your own new-message sound (#393). Android keeps the sound a channel was made with, so a message notification that
 * would ring moves to HushMessenger's copy of Messenger's channel, whose sound is the picked file.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class MessageSoundTest {
    private static final String MESSAGES = "messenger_orca_050_direct";
    private Context app;
    private NotificationManager manager;

    @Before public void reset() {
        app = RuntimeEnvironment.getApplication();
        Settings.initialize(app);
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        MessageSound.resetForTests();
        manager = app.getSystemService(NotificationManager.class);
        NotificationChannel stock = new NotificationChannel(MESSAGES, "Chats", NotificationManager.IMPORTANCE_HIGH);
        stock.setSound(Uri.parse("android.resource://com.facebook.orca/raw/new_message"),
            new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION_COMMUNICATION_INSTANT).build());
        stock.setVibrationPattern(new long[] {0, 120, 80, 120});
        manager.createNotificationChannel(stock);
        NotificationChannel quiet = new NotificationChannel("messenger_orca_quiet", "Quiet", NotificationManager.IMPORTANCE_LOW);
        manager.createNotificationChannel(quiet);
    }

    @After public void forget() {
        OwnChatSounds.file(RuntimeEnvironment.getApplication(), MessageSound.SOUND).delete();
    }

    private Notification message(String channel) {
        return new Notification.Builder(app, channel).setSmallIcon(android.R.drawable.sym_def_app_icon)
            .setContentTitle("Ana").setContentText("hey").build();
    }

    private void pick(int size) throws Exception {
        Files.write(OwnChatSounds.file(app, MessageSound.SOUND).toPath(), new byte[size]);
    }

    @Test public void aRingingMessageMovesToACopyOfItsChannelThatPlaysThePickedSound() throws Exception {
        Notification stock = message(MESSAGES);
        assertSame("Off leaves Messenger's channel", stock, QuietMode.message(stock));
        Settings.preferences.edit().putBoolean(OwnChatSounds.KEY, true).commit();
        assertSame("Nothing picked leaves it too", stock, QuietMode.message(stock));

        pick(64);
        File copy = OwnChatSounds.file(app, MessageSound.SOUND);
        Notification moved = QuietMode.message(stock);
        assertNotSame(stock, moved);
        assertEquals("Messenger keeps the one it built", MESSAGES, stock.getChannelId());
        assertTrue(moved.getChannelId().startsWith(MessageSound.CHANNEL_PREFIX));
        assertEquals("hey", moved.extras.getCharSequence(Notification.EXTRA_TEXT).toString());
        NotificationChannel made = manager.getNotificationChannel(moved.getChannelId());
        assertEquals(MessageSound.uri(app, MessageSound.signature(copy)), made.getSound());
        assertEquals(NotificationManager.IMPORTANCE_HIGH, made.getImportance());
        assertArrayEquals(new long[] {0, 120, 80, 120}, made.getVibrationPattern());
        assertEquals("Chats (your sound)", made.getName().toString());
        assertEquals(copy, SoundProvider.fileFor(app, made.getSound()));
        assertNull("The provider serves nothing else", SoundProvider.fileFor(app, Uri.parse("content://x/other/1")));
        assertEquals("A quiet channel stays quiet", "messenger_orca_quiet",
            QuietMode.message(message("messenger_orca_quiet")).getChannelId());

        // A new pick is a new channel, since Android keeps a channel's first sound, and the old copy goes.
        String first = moved.getChannelId();
        pick(128);
        String second = QuietMode.message(message(MESSAGES)).getChannelId();
        assertNotEquals(first, second);
        assertNull(manager.getNotificationChannel(first));
        assertNotNull(manager.getNotificationChannel(second));
        assertNull(Settings.hookErrors.get(OwnChatSounds.KEY));
        assertTrue(Settings.lastActive(OwnChatSounds.KEY) > 0);
    }
}
