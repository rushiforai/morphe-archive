package app.hushmessenger.extension;

import android.app.Application;
import android.app.Notification;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.Uri;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowPackageManager;
import org.robolectric.shadows.ShadowPendingIntent;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

/** Open the chat list from notifications (#400): a message notification's tap opens the chat list, not the chat. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class NotificationChatListTest {
    /** One of the launcher aliases Messenger 591 points at its main screen. */
    private static final String LAUNCHER = "com.facebook.orca.LauncherAliasFab";
    private Application app;
    private PendingIntent chat;

    @Before public void reset() {
        app = RuntimeEnvironment.getApplication();
        Settings.initialize(app);
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        QuietMode.resetForTests();
        SpecialContacts.resetForTests();
        NotificationChatList.resetForTests();
        ComponentName launcher = new ComponentName(app, LAUNCHER);
        ShadowPackageManager packages = shadowOf(app.getPackageManager());
        packages.addActivityIfNotPresent(launcher);
        IntentFilter main = new IntentFilter(Intent.ACTION_MAIN);
        main.addCategory(Intent.CATEGORY_LAUNCHER);
        packages.addIntentFilterForActivity(launcher, main);
        chat = PendingIntent.getActivity(app, 1, new Intent(Intent.ACTION_VIEW, Uri.parse("fb-messenger://thread/100"))
            .setPackage(app.getPackageName()), PendingIntent.FLAG_IMMUTABLE);
    }

    private Notification message() {
        return new Notification.Builder(app, "messenger_orca_749_messages@test")
            .setSmallIcon(android.R.drawable.sym_action_chat)
            .setContentTitle("Sam")
            .setContentText("hey")
            .setContentIntent(chat)
            .setAutoCancel(true)
            .build();
    }

    /** What a tap on the notification starts, after the check that it starts an activity. */
    private static Intent opens(Notification notification) {
        ShadowPendingIntent tap = shadowOf(notification.contentIntent);
        assertTrue("A tap opens a screen straight away, with no trampoline Android would block", tap.isActivityIntent());
        return tap.getSavedIntent();
    }

    @Test public void theTapOpensTheChatListOnlyWithTheSwitchOn() {
        Notification before = message();
        assertSame("Off, the notification goes up as Messenger built it", before, QuietMode.message(before));
        assertEquals(0, Settings.lastActive(NotificationChatList.KEY));

        Settings.preferences.edit().putBoolean(NotificationChatList.KEY, true).commit();
        Notification after = QuietMode.message(before);
        assertNotSame(before, after);
        assertSame("Messenger's own notification still opens its chat", chat, before.contentIntent);
        Intent list = opens(after);
        assertEquals(Intent.ACTION_MAIN, list.getAction());
        assertTrue(list.hasCategory(Intent.CATEGORY_LAUNCHER));
        assertEquals(LAUNCHER, list.getComponent().getClassName());
        int fresh = Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK;
        assertEquals("A fresh task, so a chat left open in the old one doesn't come back", fresh, list.getFlags() & fresh);
        assertEquals("The message itself is untouched", "Sam", after.extras.getCharSequence(Notification.EXTRA_TITLE));
        assertTrue((after.flags & Notification.FLAG_AUTO_CANCEL) != 0);
        assertTrue(Settings.lastActive(NotificationChatList.KEY) > 0);

        Settings.preferences.edit().putBoolean("paused", true).commit();
        assertSame("Paused, it's left alone", before, QuietMode.message(before));
    }

    @Test public void aQuietedNotificationOpensTheChatListToo() {
        Settings.preferences.edit().putBoolean(NotificationChatList.KEY, true).putBoolean(QuietMode.KEY, true).commit();
        Notification after = QuietMode.message(message());
        assertEquals("Quiet mode still moves it to its own channel", QuietMode.CHANNEL, after.getChannelId());
        assertEquals(LAUNCHER, opens(after).getComponent().getClassName());
    }
}
