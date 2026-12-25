package app.hushmessenger.extension;

import android.app.Application;
import android.app.Notification;
import android.net.Uri;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class ChatHeadNoticeTest {
    private Application app;

    @Before public void setUp() {
        app = RuntimeEnvironment.getApplication();
        Settings.initialize(app);
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        Settings.hookErrorLogged.clear();
    }

    @SuppressWarnings("deprecation")
    private Notification messengersNotice() {
        Notification notice = new Notification.Builder(app, "messenger_orca_900_chathead_active")
            .setSmallIcon(android.R.drawable.sym_def_app_icon).setContentTitle("Chat heads active").setOngoing(true).build();
        notice.sound = Uri.parse("content://settings/system/notification_sound");
        notice.vibrate = new long[] {0, 250};
        notice.defaults = Notification.DEFAULT_ALL;
        return notice;
    }

    @SuppressWarnings("deprecation")
    @Test public void theSwitchKeepsTheNoticeOnThePhoneAndQuiet() {
        Settings.preferences.edit().putBoolean(ChatHeadNotice.KEY, true).commit();
        Notification notice = messengersNotice();
        assertSame(notice, ChatHeadNotice.quiet(notice));
        assertEquals(Notification.FLAG_LOCAL_ONLY, notice.flags & Notification.FLAG_LOCAL_ONLY);
        assertEquals(Notification.FLAG_ONLY_ALERT_ONCE, notice.flags & Notification.FLAG_ONLY_ALERT_ONCE);
        assertEquals("Still ongoing, as Android needs", Notification.FLAG_ONGOING_EVENT, notice.flags & Notification.FLAG_ONGOING_EVENT);
        assertEquals(Notification.PRIORITY_MIN, notice.priority);
        assertEquals(Notification.VISIBILITY_SECRET, notice.visibility);
        assertNull(notice.sound);
        assertNull(notice.vibrate);
        assertEquals(0, notice.defaults & (Notification.DEFAULT_SOUND | Notification.DEFAULT_VIBRATE));
        assertTrue(notice.extras.getBoolean(ChatHeadNotice.COMPAT_LOCAL_ONLY));
        assertTrue(Settings.lastActive(ChatHeadNotice.KEY) > 0);
    }

    @Test public void offLeavesMessengersNoticeAsItWas() {
        Notification notice = messengersNotice();
        int flags = notice.flags;
        assertSame(notice, ChatHeadNotice.quiet(notice));
        assertEquals(flags, notice.flags);
        assertNotNull(notice.sound);
        assertFalse(notice.extras.getBoolean(ChatHeadNotice.COMPAT_LOCAL_ONLY));
    }
}
