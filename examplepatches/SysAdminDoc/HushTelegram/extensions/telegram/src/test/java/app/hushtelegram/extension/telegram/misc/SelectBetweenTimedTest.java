/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.app.Activity;
import android.os.Looper;
import android.util.SparseArray;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executor;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowToast;
import org.telegram.tgnet.TLRPC;

/** Selection bar Save to Downloads and Mark as opened on kept view-once/timed media (#120). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30,
        shadows = {SelectBetweenTimedTest.Bar.class, SelectBetweenTimedTest.Menu.class, SelectBetweenTimedTest.Hand.class},
        instrumentedPackages = "app.hushtelegram.extension.telegram.misc")
public class SelectBetweenTimedTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    @Rule public final TemporaryFolder folder = new TemporaryFolder();

    private final Executor realWork = SaveDownloads.work;
    private final OpenedMark.Telegram realOpened = OpenedMark.telegram;
    private final KeepTimedMedia.Telegram realKeep = KeepTimedMedia.telegram;
    private final GhostMode.Requests realRequests = GhostMode.requests;

    static final class Msg {
        final int id;
        final boolean timed;

        Msg(int id, boolean timed) {
            this.id = id;
            this.timed = timed;
        }
    }

    @Implements(value = SelectBetween.class, isInAndroidSdk = false)
    public static class Bar {
        static Object menu;
        static SparseArray<Object>[] selected;
        static ArrayList<Object> loaded;
        static final List<Integer> addedIds = new ArrayList<>();

        @Implementation protected static Object menu(Object chat) { return menu; }

        @Implementation protected static SparseArray<Object>[] selected(Object chat) { return selected; }

        @Implementation protected static ArrayList<Object> messages(Object chat) { return loaded; }

        @Implementation protected static int messageId(Object message) { return ((Msg) message).id; }

        @Implementation protected static int contentType(Object message) { return 0; }

        @Implementation protected static void pick(Object chat, Object message) {
            selected[0].put(((Msg) message).id, message);
        }

        @Implementation protected static void addMenuItem(Object target, int id, int icon, String text, int width) {
            addedIds.add(id);
            if (target instanceof ViewGroup) {
                View button = new View(RuntimeEnvironment.getApplication());
                button.setTag(id);
                button.setContentDescription(text);
                ((ViewGroup) target).addView(button);
            }
        }
    }

    @Implements(value = MessageMenu.class, isInAndroidSdk = false)
    public static class Menu {
        static Activity host;
        static File photo;
        static boolean secret;

        @Implementation protected static Activity activity(Object chat) { return host; }
        @Implementation protected static int id(Object message) { return ((Msg) message).id; }
        @Implementation protected static long dialog(Object message) { return 100L; }
        @Implementation protected static int account(Object message) { return 0; }
        @Implementation protected static boolean secret(long dialog) { return secret; }
        @Implementation protected static ArrayList<?> grouped(Object chat) { return null; }
        @Implementation protected static String attachPath(Object message) { return null; }
        @Implementation protected static File photoFile(Object message) { return photo; }
        @Implementation protected static String documentName(Object message) { return null; }
    }

    @Implements(value = SaveDownloads.class, isInAndroidSdk = false)
    public static class Hand {
        static final List<List<String>> saved = new ArrayList<>();

        @Implementation protected static boolean timedMedia(Object message) { return false; }

        @Implementation protected static String saveByHand(File file, String name, String document) {
            saved.add(Arrays.asList(file.getName(), name, document));
            return SaveDownloads.SAVED;
        }

        @Implementation protected static String saveKeptByHand(File file, String name, String document) {
            saved.add(Arrays.asList(file.getName(), name, document));
            return SaveDownloads.SAVED;
        }
    }

    private final List<Object> sentMarks = new ArrayList<>();
    private Object chat;
    private LinearLayout menu;

    @Before public void setUp() {
        restore();
        chat = new Object();
        menu = new LinearLayout(RuntimeEnvironment.getApplication());
        Bar.menu = menu;
        Menu.host = Robolectric.buildActivity(Activity.class).setup().get();
        SaveDownloads.work = Runnable::run;
        KeepTimedMedia.telegram = new KeepTimedMedia.Telegram() {
            @Override public boolean receivedTimedMedia(Object message) { return ((Msg) message).timed; }
            @Override public boolean secretChat(Object message) { return false; }
            @Override public boolean secretDialog(long dialogId) { return false; }
        };
        OpenedMark.telegram = new OpenedMark.Telegram() {
            @Override public boolean receivedTimedMedia(Object message) { return ((Msg) message).timed; }
            @Override public Object request(int account, long dialog, int id) {
                TLRPC.TL_messages_readMessageContents req = new TLRPC.TL_messages_readMessageContents();
                req.id.add(id);
                return req;
            }
            @Override public boolean send(int account, Object request) {
                sentMarks.add(request);
                return true;
            }
            @Override public long[] place(Object message) { return new long[] {0, 100L, ((Msg) message).id}; }
        };
        GhostMode.requests = new GhostMode.Requests() {
            @Override public int account() { return 0; }
            @Override public boolean send(int account, Object request, Object callback) { return false; }
            @Override public List<Integer> signedIn() { return Collections.singletonList(0); }
        };
    }

    @After public void restore() {
        PauseForTests.resume();
        SelectBetween.forgetTimedBars();
        OpenedMark.forgetSent();
        SaveDownloads.work = realWork;
        OpenedMark.telegram = realOpened;
        KeepTimedMedia.telegram = realKeep;
        GhostMode.requests = realRequests;
        Bar.menu = null;
        Bar.selected = null;
        Bar.loaded = null;
        Bar.addedIds.clear();
        Menu.host = null;
        Menu.photo = null;
        Menu.secret = false;
        Hand.saved.clear();
        sentMarks.clear();
        Settings.KEEP_TIMED_MEDIA.resetToDefault();
        Settings.SELECT_BETWEEN.resetToDefault();
        Settings.SELECT_ALL.resetToDefault();
        PatchFamilyForTests.resetCapabilities();
        HookStatus.clear();
        ShadowToast.reset();
    }

    @SuppressWarnings("unchecked")
    private void select(Msg... msgs) {
        SparseArray<Object> primary = new SparseArray<>();
        for (Msg m : msgs) primary.put(m.id, m);
        Bar.selected = new SparseArray[]{primary, new SparseArray<>()};
    }

    private View button(int id) {
        return menu.findViewWithTag(id);
    }

    private static void idle() {
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    @Test public void longPressingKeptViewOnceShowsSaveAndMarkAsOpenedInSelectionBar() throws IOException {
        Settings.KEEP_TIMED_MEDIA.save(true);
        Msg viewOnce = new Msg(42, true);
        Msg plain = new Msg(43, false);

        select(viewOnce);
        SelectBetween.addItem(chat);
        assertEquals(Arrays.asList(SelectBetween.TIMED_SAVE_ITEM, SelectBetween.TIMED_OPENED_ITEM), Bar.addedIds);
        assertEquals(View.VISIBLE, button(SelectBetween.TIMED_SAVE_ITEM).getVisibility());
        assertEquals(View.VISIBLE, button(SelectBetween.TIMED_OPENED_ITEM).getVisibility());

        // Not downloaded yet: Save asks to open it first.
        Menu.photo = new File(folder.getRoot(), "2_90.jpg");
        assertEquals(SelectBetween.TAKEN, SelectBetween.clicked(chat, SelectBetween.TIMED_SAVE_ITEM));
        idle();
        assertTrue(Hand.saved.isEmpty());
        assertEquals("Open it first to download it", ShadowToast.getTextOfLatestToast());

        // Once downloaded (sealed .enc copy), Save copies it to Downloads.
        folder.newFile("2_90.jpg" + SaveDownloads.ENCRYPTED);
        assertEquals(SelectBetween.TAKEN, SelectBetween.clicked(chat, SelectBetween.TIMED_SAVE_ITEM));
        idle();
        assertEquals(List.of(Arrays.asList("2_90.jpg.enc", "2_90.jpg", "2_90.jpg")), Hand.saved);
        assertEquals("Saved to Downloads", ShadowToast.getTextOfLatestToast());

        // Mark as opened sends the mark and hides only the Mark as opened button.
        assertEquals(SelectBetween.TAKEN, SelectBetween.clicked(chat, SelectBetween.TIMED_OPENED_ITEM));
        idle();
        assertEquals(1, sentMarks.size());
        assertEquals("Marked as opened.", ShadowToast.getTextOfLatestToast());
        assertEquals(View.GONE, button(SelectBetween.TIMED_OPENED_ITEM).getVisibility());
        assertEquals(View.VISIBLE, button(SelectBetween.TIMED_SAVE_ITEM).getVisibility());

        // Selecting 2 messages or a normal message hides both buttons.
        select(viewOnce, plain);
        SelectBetween.selecting(chat, plain);
        idle();
        assertEquals(View.GONE, button(SelectBetween.TIMED_SAVE_ITEM).getVisibility());
        assertEquals(View.GONE, button(SelectBetween.TIMED_OPENED_ITEM).getVisibility());

        select(plain);
        SelectBetween.selecting(chat, viewOnce);
        idle();
        assertEquals(View.GONE, button(SelectBetween.TIMED_SAVE_ITEM).getVisibility());
        assertEquals(View.GONE, button(SelectBetween.TIMED_OPENED_ITEM).getVisibility());
    }

    @Test public void offOrPausedHidesAndDisablesSelectionBarTimedActions() {
        Msg viewOnce = new Msg(50, true);
        select(viewOnce);
        // Keep off: adds nothing.
        SelectBetween.addItem(chat);
        assertTrue(Bar.addedIds.isEmpty());

        Settings.KEEP_TIMED_MEDIA.save(true);
        SelectBetween.addItem(chat);
        assertEquals(View.VISIBLE, button(SelectBetween.TIMED_SAVE_ITEM).getVisibility());
        assertEquals(View.VISIBLE, button(SelectBetween.TIMED_OPENED_ITEM).getVisibility());

        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        SelectBetween.selecting(chat, viewOnce);
        idle();
        assertEquals(View.GONE, button(SelectBetween.TIMED_SAVE_ITEM).getVisibility());
        assertEquals(View.GONE, button(SelectBetween.TIMED_OPENED_ITEM).getVisibility());
        assertEquals(SelectBetween.TAKEN, SelectBetween.clicked(chat, SelectBetween.TIMED_OPENED_ITEM));
        assertTrue(sentMarks.isEmpty());
    }

    @Test public void nonViewGroupMenuAddsNothingAndNeverDuplicates() {
        Settings.KEEP_TIMED_MEDIA.save(true);
        Msg viewOnce = new Msg(60, true);
        select(viewOnce);
        Bar.menu = new Object();
        SelectBetween.addItem(chat);
        SelectBetween.selecting(chat, viewOnce);
        idle();
        assertTrue("non-ViewGroup menu must not add untrackable buttons", Bar.addedIds.isEmpty());
    }

    @Test public void selectAllExpandingSelectionHidesTimedButtons() {
        PatchFamilyForTests.installed(PatchFamily.Capability.SELECT_ALL);
        Settings.KEEP_TIMED_MEDIA.save(true);
        Settings.SELECT_ALL.save(true);
        Msg viewOnce = new Msg(70, true);
        Msg other = new Msg(71, false);
        Bar.loaded = new ArrayList<>(Arrays.asList(other, viewOnce));
        select(viewOnce);
        SelectBetween.addItem(chat);
        assertEquals(View.VISIBLE, button(SelectBetween.TIMED_SAVE_ITEM).getVisibility());
        assertEquals(View.VISIBLE, button(SelectBetween.TIMED_OPENED_ITEM).getVisibility());

        assertEquals(SelectBetween.TAKEN, SelectBetween.clicked(chat, SelectAll.ITEM));
        assertEquals(View.GONE, button(SelectBetween.TIMED_SAVE_ITEM).getVisibility());
        assertEquals(View.GONE, button(SelectBetween.TIMED_OPENED_ITEM).getVisibility());
    }
}
