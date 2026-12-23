/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Looper;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import app.hushtelegram.extension.telegram.settings.SettingsLockForTests;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowToast;

/** Filter these words: where the menu offers it, the box it opens, the list it saves to and what leaves the chat. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = {FilterFromMessageTest.Menu.class, FilterFromMessageTest.Filters.class, FilterFromMessageTest.Hidden.class},
        instrumentedPackages = "app.hushtelegram.extension.telegram.misc")
public class FilterFromMessageTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final int HIDE_ICON = 0x7f010005;
    private static final long GROUP = -100123L, CHANNEL = -200456L, PERSON = 42L;

    /** A message as the open chat holds it, with what Telegram's MessageObject answers for it. */
    static final class Message {
        final int id;
        final long dialog;
        final String text;
        boolean out;
        boolean live;

        Message(int id, long dialog, String text) {
            this.id = id;
            this.dialog = dialog;
            this.text = text;
        }
    }

    @Implements(value = MessageMenu.class, isInAndroidSdk = false)
    public static class Menu {
        static Object selected;
        static Activity activity;
        static ArrayList<Object> album;

        @Implementation protected static Object selected(Object chat) { return selected; }
        @Implementation protected static Activity activity(Object chat) { return activity; }
        @Implementation protected static ArrayList<?> grouped(Object chat) { return album; }
        @Implementation protected static int id(Object message) { return message instanceof Message ? ((Message) message).id : 0; }
        @Implementation protected static long dialog(Object message) { return message instanceof Message ? ((Message) message).dialog : 0L; }
    }

    /** The four stubs the keyword patch writes. */
    @Implements(value = MessageFilters.class, isInAndroidSdk = false)
    public static class Filters {
        static boolean patched = true;

        @Implementation protected static long chat(Object message) { return patched && message instanceof Message ? ((Message) message).dialog : 0L; }
        @Implementation protected static boolean out(Object message) { return patched && message instanceof Message && ((Message) message).out; }
        @Implementation protected static boolean post(Object message) { return patched && message instanceof Message && ((Message) message).dialog == CHANNEL; }
        @Implementation protected static String text(Object message) { return patched && message instanceof Message ? ((Message) message).text : null; }
    }

    @Implements(value = HiddenMessages.class, isInAndroidSdk = false)
    public static class Hidden {
        static final List<List<Integer>> vanished = new ArrayList<>();
        @Implementation protected static boolean apart(Object message) { return false; }
        @Implementation protected static boolean live(Object message) { return message instanceof Message && ((Message) message).live; }
        @Implementation protected static void vanish(Object message, ArrayList<Integer> ids) { vanished.add(new ArrayList<>(ids)); }
        @Implementation protected static int icon() { return HIDE_ICON; }
    }

    private ActivityController<Activity> controller;

    @Before public void setUp() throws Exception {
        restore();
        Settings.MESSAGE_MENU_ADD_FILTER.save(true);
        Settings.HIDE_BY_KEYWORD.save(true);
        controller = Robolectric.buildActivity(Activity.class).setup();
        Menu.activity = controller.get();
    }

    @After public void restore() throws Exception {
        settle();
        PauseForTests.resume();
        Settings.MESSAGE_MENU_ADD_FILTER.resetToDefault();
        Settings.HIDE_BY_KEYWORD.resetToDefault();
        Settings.MESSAGE_FILTERS_GROUPS.resetToDefault();
        Settings.MESSAGE_FILTERS_CHANNELS.resetToDefault();
        SettingsLockForTests.forget();
        Menu.selected = null;
        Menu.activity = null;
        Menu.album = null;
        Filters.patched = true;
        Hidden.vanished.clear();
        HookStatus.clear();
        ShadowToast.reset();
        ShadowAlertDialog.reset();
        if (controller != null) {
            controller.pause().stop().destroy();
            controller = null;
        }
    }

    private static void settle() throws Exception {
        for (int round = 0; round < 3; round++) {
            Utils.awaitBackgroundTasksForTests();
            shadowOf(Looper.getMainLooper()).idle();
        }
    }

    private static List<Object> offered(Object message, List<Object> items, List<Object> icons) {
        List<Object> options = new ArrayList<>(Collections.singletonList(MessageMenu.DETAILS));
        items.add("Message details");
        icons.add(0);
        MessageMenuTools.offer(new Object(), message, icons, items, options, false);
        return options;
    }

    private static boolean offered(Object message) {
        return offered(message, new ArrayList<>(), new ArrayList<>()).contains(MessageMenuTools.FILTER_WORDS);
    }

    /** Picks the item on the message and returns the box it opened, or null. */
    private static AlertDialog choose(Message message) throws Exception {
        ShadowAlertDialog.reset();
        Menu.selected = message;
        MessageMenu.chosen(new Object(), MessageMenuTools.FILTER_WORDS);
        settle();
        return (AlertDialog) ShadowAlertDialog.getLatestAlertDialog();
    }

    private static EditText field(AlertDialog box) {
        return box.findViewById(android.R.id.edit);
    }

    private static void save(AlertDialog box, String words) throws Exception {
        field(box).setText(words);
        box.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        settle();
    }

    /** Whether the box shows the reason under the field. */
    private static boolean says(AlertDialog box, String reason) {
        ArrayList<View> found = new ArrayList<>();
        box.getWindow().getDecorView().findViewsWithText(found, reason, View.FIND_VIEWS_WITH_TEXT);
        return found.size() == 1 && found.get(0).getVisibility() == View.VISIBLE;
    }

    private static String toast() {
        return String.valueOf(ShadowToast.getTextOfLatestToast());
    }

    private static String repeat(String text, int times) {
        StringBuilder all = new StringBuilder();
        for (int i = 0; i < times; i++) all.append(text);
        return all.toString();
    }

    // ---- The menu -----------------------------------------------------------------------------

    @Test public void itStartsOffAndNeedsTheKeywordSwitchToo() {
        Message spam = new Message(7, GROUP, "free crypto");
        assertTrue(offered(spam));
        assertTrue(MessageMenuTools.any());
        Settings.HIDE_BY_KEYWORD.save(false);
        assertFalse("a filter nothing would read", offered(spam));
        Settings.HIDE_BY_KEYWORD.save(true);
        Settings.MESSAGE_MENU_ADD_FILTER.resetToDefault();
        assertFalse(Settings.MESSAGE_MENU_ADD_FILTER.get());
        assertFalse(offered(spam));
        assertFalse(MessageMenuTools.any());
        assertEquals(Settings.MESSAGE_MENU_ADD_FILTER, MessageMenuTools.setting(MessageMenuTools.FILTER_WORDS));
        assertTrue(MessageMenuTools.owns(MessageMenuTools.FILTER_WORDS));
    }

    @Test public void someoneElsesWordsInAGroupOrChannelOfferItBeforeDetails() {
        List<Object> items = new ArrayList<>(), icons = new ArrayList<>();
        assertEquals(Arrays.asList(MessageMenuTools.FILTER_WORDS, MessageMenu.DETAILS), offered(new Message(7, GROUP, "free crypto"), items, icons));
        assertEquals(Arrays.asList("Filter these words", "Message details"), items);
        assertEquals(Arrays.asList(HIDE_ICON, 0), icons);
        assertTrue("a channel's post", offered(new Message(8, CHANNEL, "sponsored")));
    }

    @Test public void messagesNoFilterReachesNeverOfferIt() {
        Message own = new Message(7, GROUP, "free crypto");
        own.out = true;
        assertFalse("your own", offered(own));
        assertFalse("a private chat", offered(new Message(7, PERSON, "free crypto")));
        assertFalse("no text", offered(new Message(7, GROUP, null)));
        assertFalse("only spaces", offered(new Message(7, GROUP, " \n ")));
        assertFalse("not sent yet", offered(new Message(-7, GROUP, "free crypto")));
        assertFalse("something that isn't a message", offered(new Object()));
        Filters.patched = false;
        assertFalse("a build without the keyword patch", offered(new Message(7, GROUP, "free crypto")));
        Filters.patched = true;
        PauseForTests.pause(HushTelegramPause.Reason.CRASH_LOOP);
        assertFalse("paused", offered(new Message(7, GROUP, "free crypto")));
    }

    @Test public void theBoxStartsWithTheFirstLineThatSaysSomething() {
        assertEquals("Big sale", FilterFromMessage.words("  \n\n  Big sale \nmore"));
        assertEquals("one", FilterFromMessage.words("one\r\ntwo"));
        assertEquals("", FilterFromMessage.words(null));
        assertEquals("", FilterFromMessage.words("\n"));
        assertEquals(MessageFilters.MAX_FILTER_CHARS, FilterFromMessage.words(repeat("x", 900)).length());
        String face = new String(Character.toChars(0x1F600));
        String cut = FilterFromMessage.words(repeat("x", MessageFilters.MAX_FILTER_CHARS - 1) + face);
        assertEquals("never half of an emoji", repeat("x", MessageFilters.MAX_FILTER_CHARS - 1), cut);
    }

    // ---- The box ------------------------------------------------------------------------------

    @Test public void theWordsKeptJoinTheGroupsListAndTheMessageLeavesTheChat() throws Exception {
        Settings.MESSAGE_FILTERS_GROUPS.save("airdrop");
        Message spam = new Message(7, GROUP, "Get free crypto now\nsecond line");
        AlertDialog box = choose(spam);
        assertEquals("Filter these words", String.valueOf(shadowOf(box).getTitle()));
        assertEquals("Get free crypto now", field(box).getText().toString());
        assertEquals("all of it selected, to type over", 0, field(box).getSelectionStart());
        assertEquals("Get free crypto now".length(), field(box).getSelectionEnd());
        assertEquals(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE,
                box.getWindow().getAttributes().softInputMode & WindowManager.LayoutParams.SOFT_INPUT_MASK_ADJUST);
        assertTrue((field(box).getImeOptions() & EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0);
        assertEquals(View.IMPORTANT_FOR_AUTOFILL_NO, field(box).getImportantForAutofill());

        save(box, "  free crypto ");
        assertEquals("airdrop\nfree crypto", Settings.MESSAGE_FILTERS_GROUPS.savedValue());
        assertEquals("the other list stays", "", Settings.MESSAGE_FILTERS_CHANNELS.savedValue());
        assertEquals("Filter added.", toast());
        assertFalse(box.isShowing());
        assertEquals(Collections.singletonList(Collections.singletonList(7)), Hidden.vanished);
        assertTrue("and the next one never shows", MessageFilters.hides(GROUP, false, false, "FREE CRYPTO again"));
        assertTrue(String.join("\n", HookStatus.report()).contains("filter added 1"));
    }

    @Test public void aChannelsPostGoesOnTheChannelsListAndWordsItLacksLeaveItThere() throws Exception {
        AlertDialog box = choose(new Message(9, CHANNEL, "Sponsored post"));
        save(box, "advert");
        assertEquals("advert", Settings.MESSAGE_FILTERS_CHANNELS.savedValue());
        assertEquals("", Settings.MESSAGE_FILTERS_GROUPS.savedValue());
        assertEquals("the post doesn't match, so it stays", Collections.emptyList(), Hidden.vanished);
        assertEquals("Filter added.", toast());
    }

    @Test public void anAlbumLosesOnlyThePartsThatMatchAndALiveLocationStays() throws Exception {
        Message caption = new Message(7, GROUP, "free crypto"), plain = new Message(8, GROUP, null), live = new Message(9, GROUP, "free crypto");
        live.live = true;
        Menu.album = new ArrayList<>(Arrays.asList(caption, plain, live));
        save(choose(caption), "crypto");
        assertEquals(Collections.singletonList(Collections.singletonList(7)), Hidden.vanished);
    }

    @Test public void aFilterThatCantBeUsedKeepsTheBoxOpenAndSaysWhy() throws Exception {
        AlertDialog box = choose(new Message(7, GROUP, "free crypto"));
        save(box, "  ");
        assertTrue(says(box, "Type the words to hide."));
        save(box, "/(a+)+$/");
        assertTrue(says(box, "That can't be used as a filter. Take off the slashes."));
        save(box, "/(open/");
        assertTrue(says(box, "That can't be used as a filter. Take off the slashes."));
        assertTrue(box.isShowing());
        assertEquals("", Settings.MESSAGE_FILTERS_GROUPS.savedValue());
        assertEquals(Collections.emptyList(), Hidden.vanished);
        save(box, "/free\\s+crypto/");
        assertEquals("an expression that works is taken", "/free\\s+crypto/", Settings.MESSAGE_FILTERS_GROUPS.savedValue());
        assertFalse(box.isShowing());
    }

    @Test public void aFullListSaysSoAndKeepsWhatItHasButTakesAWordItAlreadyHas() throws Exception {
        List<String> full = new ArrayList<>();
        for (int i = 0; i < MessageFilters.MAX_FILTERS; i++) full.add("word" + i);
        String list = MessageFilters.join(full);
        Settings.MESSAGE_FILTERS_GROUPS.save(list);
        AlertDialog box = choose(new Message(7, GROUP, "word7 and more"));
        save(box, "another");
        assertTrue(says(box, "A list holds up to 100 filters."));
        assertTrue(box.isShowing());
        assertEquals(list, Settings.MESSAGE_FILTERS_GROUPS.savedValue());
        save(box, "WORD7");
        assertEquals("on it already, so nothing is written twice", list, Settings.MESSAGE_FILTERS_GROUPS.savedValue());
        assertEquals("Filter added.", toast());
        assertFalse(box.isShowing());
    }

    @Test public void theKeyboardsDoneSavesAndCancelSavesNothing() throws Exception {
        AlertDialog box = choose(new Message(7, GROUP, "free crypto"));
        box.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
        settle();
        assertFalse(box.isShowing());
        assertEquals("", Settings.MESSAGE_FILTERS_GROUPS.savedValue());

        box = choose(new Message(7, GROUP, "free crypto"));
        field(box).onEditorAction(EditorInfo.IME_ACTION_DONE);
        settle();
        assertEquals("free crypto", Settings.MESSAGE_FILTERS_GROUPS.savedValue());
    }

    @Test public void whileSettingsAreLockedTheBoxNeverOpens() throws Exception {
        assertTrue(SettingsLockForTests.lock());
        assertNull(choose(new Message(7, GROUP, "free crypto")));
        assertTrue(toast(), toast().startsWith("Settings are locked."));
        assertEquals("", Settings.MESSAGE_FILTERS_GROUPS.savedValue());
    }

    @Test public void aTapWithNoScreenToAskOnSaysSo() throws Exception {
        Menu.activity = null;
        Menu.selected = new Message(7, GROUP, "free crypto");
        FilterFromMessage.choose(controller.get(), new Object(), Menu.selected);
        settle();
        assertNull(ShadowAlertDialog.getLatestAlertDialog());
        assertEquals("Couldn't complete that action. Try again.", toast());
        assertEquals("", Settings.MESSAGE_FILTERS_GROUPS.savedValue());
    }
}
