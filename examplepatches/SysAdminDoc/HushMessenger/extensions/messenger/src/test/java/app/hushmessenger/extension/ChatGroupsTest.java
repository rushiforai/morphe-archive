package app.hushmessenger.extension;

import android.app.Application;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.service.notification.StatusBarNotification;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/** Group chat notifications (#317): message notifications share one group, with a summary once two chats are in it. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36)
public class ChatGroupsTest {
    private static final String MESSAGES = "messenger_orca_749_messages@test";
    private Application app;
    private NotificationManager manager;

    @Before public void reset() {
        app = RuntimeEnvironment.getApplication();
        Settings.initialize(app);
        Settings.preferences.edit().clear().commit();
        Settings.hookErrors.clear();
        QuietMode.resetForTests();
        NotificationChatList.resetForTests();
        ChatGroups.resetForTests();
        manager = app.getSystemService(NotificationManager.class);
        manager.createNotificationChannel(new NotificationChannel(MESSAGES, "Messages", NotificationManager.IMPORTANCE_HIGH));
    }

    private Notification message(String chat, String who, String text) {
        return new Notification.Builder(app, MESSAGES)
            .setSmallIcon(android.R.drawable.sym_action_chat)
            .setContentTitle(who)
            .setContentText(text)
            .setCategory(Notification.CATEGORY_MESSAGE)
            .setShortcutId(chat)
            .build();
    }

    private StatusBarNotification summary() {
        for (StatusBarNotification shown : manager.getActiveNotifications()) {
            if (ChatGroups.SUMMARY_TAG.equals(shown.getTag()) && shown.getId() == ChatGroups.SUMMARY_ID) return shown;
        }
        return null;
    }

    @Test public void twoChatsGoUpInOneGroupWithASummaryThatNeverRings() {
        Settings.preferences.edit().putBoolean(ChatGroups.KEY, true).commit();
        Notification sam = QuietMode.message(message("1", "Sam", "hey"));
        assertEquals(ChatGroups.GROUP, sam.getGroup());
        assertEquals(Notification.GROUP_ALERT_CHILDREN, sam.getGroupAlertBehavior());
        assertEquals(MESSAGES, sam.getChannelId());
        manager.notify("1", 1, sam);
        assertNull("one chat has no summary", summary());

        manager.notify("1", 1, QuietMode.message(message("1", "Sam", "you there?")));
        assertNull("the same chat again is still one chat", summary());

        manager.notify("2", 2, QuietMode.message(message("2", "Ana", "yo")));
        Notification group = summary().getNotification();
        assertTrue((group.flags & Notification.FLAG_GROUP_SUMMARY) != 0);
        assertEquals(ChatGroups.GROUP, group.getGroup());
        assertEquals(Notification.GROUP_ALERT_CHILDREN, group.getGroupAlertBehavior());
        assertEquals("2 chats", group.extras.getCharSequence(Notification.EXTRA_TITLE).toString());
        CharSequence[] lines = group.extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES);
        assertEquals("Ana: yo", lines[0].toString());
        assertEquals("Sam: you there?", lines[1].toString());
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void offOrNotAMessageLeavesTheNotificationAsItWas() {
        Notification sam = message("1", "Sam", "hey");
        assertSame(sam, QuietMode.message(sam));
        assertNull(sam.getGroup());

        Settings.preferences.edit().putBoolean(ChatGroups.KEY, true).commit();
        Notification missed = new Notification.Builder(app, MESSAGES).setSmallIcon(android.R.drawable.sym_action_chat)
            .setContentTitle("Missed call").setCategory(Notification.CATEGORY_MISSED_CALL).build();
        assertSame(missed, QuietMode.message(missed));
        assertNull(summary());
        assertTrue(Settings.hookErrors.isEmpty());
    }
}
