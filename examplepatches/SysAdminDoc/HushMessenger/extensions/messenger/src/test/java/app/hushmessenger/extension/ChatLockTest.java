package app.hushmessenger.extension;

import android.app.Activity;
import android.app.Notification;
import android.app.Person;
import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;
import com.facebook.messaging.model.threadkey.ThreadKey;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/** Lock chosen chats (#372): a locked chat stays blank until the phone's lock says yes, and its notifications lose their words. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class ChatLockTest {
    /** Stands in for Messenger's chat fragment, which holds the chat's ThreadKey once it's made. */
    static final class FakeChatFragment {
        final ThreadKey thread;

        FakeChatFragment(ThreadKey thread) {
            this.thread = thread;
        }
    }

    private Context context;
    private final ThreadKey sam = new ThreadKey(TimeUnit.SECONDS, 100);
    private final ThreadKey alex = new ThreadKey(TimeUnit.SECONDS, 200);
    private final List<Runnable[]> asked = new ArrayList<>();

    @Before public void reset() throws Exception {
        context = RuntimeEnvironment.getApplication();
        Settings.initialize(context);
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        QuietMode.resetForTests();
        SpecialContacts.resetForTests();
        NotificationChatList.resetForTests();
        ChatLock.resetForTests();
        File folder = context.getDatabasePath(ChatLock.KEY).getParentFile();
        folder.mkdirs();
        for (File old : folder.listFiles()) old.delete();
        assertTrue(new File(folder, "msys_database_100").createNewFile());
        // Sam's chat was locked under its name; Alex's wasn't.
        Settings.preferences.edit().clear().putBoolean(ChatLock.KEY, true)
            .putString(ChatLock.SAVED + "100", String.valueOf(sam) + "\tSam").commit();
        ChatLock.canAsk = c -> true;
        ChatLock.asker = (c, title, yes, no, later) -> asked.add(new Runnable[] {yes, no, later});
    }

    @After public void restore() {
        ChatLock.resetForTests();
    }

    private Notification message(String from, String words) {
        Person person = new Person.Builder().setName(from).build();
        return new Notification.Builder(context, "messenger_orca_749_messages@test")
            .setSmallIcon(android.R.drawable.sym_action_chat)
            .setContentTitle(from)
            .setContentText(words)
            .setStyle(new Notification.MessagingStyle(new Person.Builder().setName("Me").build())
                .addMessage(words, 1_000L, person))
            .build();
    }

    private static boolean says(Notification notification, String words) {
        for (String key : notification.extras.keySet()) {
            Object value = notification.extras.get(key);
            if (value != null && String.valueOf(value).contains(words)) return true;
            if (value instanceof android.os.Parcelable[]) {
                for (android.os.Parcelable item : (android.os.Parcelable[]) value) if (String.valueOf(item).contains(words)) return true;
            }
        }
        return notification.tickerText != null && notification.tickerText.toString().contains(words);
    }

    @Test public void aLockedChatsNotificationGoesUpWithoutItsWordsWhileOthersStayAsTheyWere() {
        Notification fromSam = message("Sam", "meet me at 9 by the pier");
        Notification hidden = QuietMode.message(fromSam);
        assertNotSame(fromSam, hidden);
        assertEquals("Locked chat", String.valueOf(hidden.extras.getCharSequence(Notification.EXTRA_TITLE)));
        assertEquals("New message", String.valueOf(hidden.extras.getCharSequence(Notification.EXTRA_TEXT)));
        assertFalse("Not a word of the message is left in it", says(hidden, "pier"));
        assertFalse("Nor who sent it", says(hidden, "Sam"));
        assertNull(hidden.extras.getParcelableArray(Notification.EXTRA_MESSAGES));
        assertNull(hidden.publicVersion);
        assertTrue(hidden.extras.getBoolean(ChatLock.HIDDEN_MARK));
        assertTrue("Messenger keeps the notification it built", says(fromSam, "pier"));
        assertTrue(Settings.lastActive(ChatLock.KEY) > 0);

        Notification fromAlex = message("Alex", "lunch?");
        assertSame("Another chat's notification goes up as Messenger built it", fromAlex, QuietMode.message(fromAlex));

        Settings.preferences.edit().putBoolean(ChatLock.KEY, false).commit();
        assertSame("Off, a locked chat's notification goes up as it was", fromSam, QuietMode.message(fromSam));
    }

    private static void idle() { org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle(); }

    @Test public void aLockedChatStaysBlankUntilThePhonesLockSaysYesAndANoBacksOutOfIt() {
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup();
        Activity activity = controller.get();
        FrameLayout screen = new FrameLayout(activity);
        activity.setContentView(screen);
        controller.windowFocusChanged(true);

        View chat = new FrameLayout(activity);
        ChatJump.chatShown(new FakeChatFragment(sam), chat);
        assertEquals("Blank before Messenger draws anything", View.INVISIBLE, chat.getVisibility());
        assertTrue("Nothing is asked before the chat is on screen", asked.isEmpty());
        screen.addView(chat);
        idle();
        assertEquals(1, asked.size());
        asked.get(0)[0].run();
        assertEquals(View.VISIBLE, chat.getVisibility());

        View other = new FrameLayout(activity);
        ChatJump.chatShown(new FakeChatFragment(alex), other);
        screen.addView(other);
        idle();
        assertEquals("A chat that isn't locked opens as it always did", View.VISIBLE, other.getVisibility());
        assertEquals(1, asked.size());

        screen.removeView(chat);
        View again = new FrameLayout(activity);
        ChatJump.chatShown(new FakeChatFragment(sam), again);
        screen.addView(again);
        idle();
        assertEquals("Opening it again asks again", 2, asked.size());
        asked.get(1)[1].run();
        assertEquals(View.INVISIBLE, again.getVisibility());
        assertTrue("A no backs out of the chat", activity.isFinishing());

        Settings.preferences.edit().putBoolean(ChatLock.KEY, false).commit();
        View off = new FrameLayout(activity);
        ChatJump.chatShown(new FakeChatFragment(sam), off);
        assertEquals("Off, a locked chat opens as it always did", View.VISIBLE, off.getVisibility());
    }

    // #437: reopening Messenger from the launcher asked before it was in front, Android refused the prompt, and that read
    // as a no, so Messenger backed out every time. And a chat view Messenger put back without handing it over stayed blank.
    @Test public void theLockAsksOnlyInFrontAsksAgainWhenAndroidCallsItOffAndAsksWhenTheSameViewComesBack() {
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup();
        Activity activity = controller.get();
        FrameLayout screen = new FrameLayout(activity);
        activity.setContentView(screen);
        controller.windowFocusChanged(false);

        View chat = new FrameLayout(activity);
        ChatJump.chatShown(new FakeChatFragment(sam), chat);
        screen.addView(chat);
        idle();
        assertTrue("Nothing is asked while Messenger's window isn't in front", asked.isEmpty());
        controller.windowFocusChanged(true);
        idle();
        assertEquals(1, asked.size());

        asked.get(0)[2].run();
        assertFalse("Android calling the prompt off isn't a no", activity.isFinishing());
        assertEquals(View.INVISIBLE, chat.getVisibility());
        controller.windowFocusChanged(false);
        controller.windowFocusChanged(true);
        idle();
        assertEquals("In front again, it asks again", 2, asked.size());
        asked.get(1)[0].run();
        assertEquals(View.VISIBLE, chat.getVisibility());

        screen.removeView(chat);
        screen.addView(chat);
        idle();
        assertEquals("The same view put back is blank again", View.INVISIBLE, chat.getVisibility());
        assertEquals("and asks again", 3, asked.size());
        assertFalse(activity.isFinishing());
    }

    /** Messenger 591's back from a chat: it hides the chat's view and keeps it, to show it again on the next open. */
    public static final class HidingActivity extends Activity {
        View chat;

        @Override public void onBackPressed() {
            chat.setVisibility(View.GONE);
        }
    }

    private static void drawn(View view) throws ReflectiveOperationException {
        android.view.ViewTreeObserver.class.getMethod("dispatchOnDraw").invoke(view.getViewTreeObserver());
        idle();
    }

    // #437 on the S22: after a no backed out of a locked chat, opening it again showed it blank and asked nothing, since
    // Messenger 591 shows the same hidden view again. A chat unlocked once reopened the same way without asking.
    @Test public void aLockedChatMessengerHidesAndShowsAgainAsksEachTimeItsShownAndNothingWhileHidden() throws Exception {
        ActivityController<HidingActivity> controller = Robolectric.buildActivity(HidingActivity.class).setup();
        HidingActivity activity = controller.get();
        FrameLayout screen = new FrameLayout(activity);
        activity.setContentView(screen);
        controller.windowFocusChanged(true);

        View chat = new FrameLayout(activity);
        activity.chat = chat;
        ChatJump.chatShown(new FakeChatFragment(sam), chat);
        screen.addView(chat);
        idle();
        assertEquals(1, asked.size());
        asked.get(0)[1].run();
        assertEquals("A no backs out, which hides the chat", View.GONE, chat.getVisibility());
        drawn(chat);
        controller.windowFocusChanged(false);
        controller.windowFocusChanged(true);
        idle();
        assertEquals("Nothing is asked while the chat is hidden", 1, asked.size());

        chat.setVisibility(View.VISIBLE);
        drawn(chat);
        assertEquals("Shown again, it's blank", View.INVISIBLE, chat.getVisibility());
        assertEquals("and asks again", 2, asked.size());
        asked.get(1)[0].run();
        assertEquals(View.VISIBLE, chat.getVisibility());

        activity.onBackPressed();
        drawn(chat);
        chat.setVisibility(View.VISIBLE);
        drawn(chat);
        assertEquals("Unlocked once, it locks again when it's hidden", View.INVISIBLE, chat.getVisibility());
        assertEquals(3, asked.size());
        assertFalse(activity.isFinishing());
    }

    // The row shared Export chat's id from the start, and the menu's tap asks Export chat first, so Lock this chat
    // exported the chat with Export chat on and did nothing with it off.
    @Test public void lockThisChatInTheChatMenuLocksTheChatAndUnlockAsksFirst() throws Exception {
        ChatHiding.resetForTests();
        ChatHiding.route = ChatHiding.Route.of(ChatHidingTest.ROUTE, ChatHidingTest.class.getClassLoader());
        ChatHidingTest.Summary chat = new ChatHidingTest.Summary(String.valueOf(alex));
        chat.name = "Alex";
        assertTrue("our row is never Messenger's", ChatHiding.menuTapped(new ChatHidingTest.Menu(chat), ChatLock.ROW_ID));
        assertTrue("Alex's chat is locked", Settings.preferences.getString(ChatLock.SAVED + "100", "").contains(String.valueOf(alex) + "\tAlex"));
        assertTrue("Locking asks nothing", asked.isEmpty());

        assertTrue(ChatHiding.menuTapped(new ChatHidingTest.Menu(chat), ChatLock.ROW_ID));
        assertEquals("Unlocking asks the phone first", 1, asked.size());
        assertTrue("Still locked until it says yes", Settings.preferences.getString(ChatLock.SAVED + "100", "").contains(String.valueOf(alex)));
        asked.get(0)[0].run();
        assertFalse(Settings.preferences.getString(ChatLock.SAVED + "100", "").contains(String.valueOf(alex)));
        ChatHiding.resetForTests();
    }
}
