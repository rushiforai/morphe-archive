/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.os.Looper;
import android.util.SparseArray;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.BooleanSetting;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.misc.HiddenMessagesTest.Message;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowToast;

/** Hide for me in a chat's selection bar (#129): everything picked hides at once, kept the way Hide for me keeps one message. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = {HiddenMessagesTest.Menu.class, HiddenMessagesTest.Hidden.class, HideSelectedTest.Bar.class},
        instrumentedPackages = "app.hushtelegram.extension.telegram.misc")
public class HideSelectedTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** The open chat's selection bar: what's selected on each side of the chat, and the buttons it was given. */
    @Implements(value = SelectBetween.class, isInAndroidSdk = false)
    public static class Bar {
        static SparseArray<Object>[] selection;
        static final List<String> items = new ArrayList<>();

        @Implementation protected static SparseArray<Object>[] selected(Object chat) { return selection; }
        @Implementation protected static Object menu(Object chat) { return new Object(); }
        @Implementation protected static void addMenuItem(Object menu, int id, int icon, String text, int width) {
            items.add(Integer.toHexString(id) + " " + text);
        }
    }

    @Before public void setUp() {
        restore();
        PatchFamilyForTests.installed(PatchFamily.Capability.HIDE_FOR_ME, PatchFamily.Capability.SELECT_BETWEEN,
                PatchFamily.Capability.SELECTION_HIDE);
    }

    @After public void restore() {
        PauseForTests.resume();
        HiddenMessages.showAll();
        HiddenMessages.forgetForTests();
        for (BooleanSetting setting : Arrays.asList(Settings.SELECTION_HIDE, Settings.MESSAGE_MENU_HIDE)) {
            SettingReadsForTests.mend(setting);
            setting.resetToDefault();
        }
        PatchFamilyForTests.resetCapabilities();
        Bar.selection = null;
        Bar.items.clear();
        HiddenMessagesTest.Hidden.vanished.clear();
        HookStatus.clear();
        ShadowToast.reset();
    }

    private static void on() {
        Settings.SELECTION_HIDE.save(true);
        Settings.MESSAGE_MENU_HIDE.save(true);
    }

    /** Selects [chat]'s messages, and [migrated]'s on the old side of a group that moved. */
    @SuppressWarnings("unchecked")
    private static void select(List<Message> chat, List<Message> migrated) {
        SparseArray<Object> mine = new SparseArray<>();
        for (Message message : chat) mine.put(message.id, message);
        SparseArray<Object> old = new SparseArray<>();
        for (Message message : migrated) old.put(message.id, message);
        Bar.selection = new SparseArray[]{mine, old};
    }

    private static int tap() {
        int seen = SelectBetween.clicked(new Object(), HiddenMessages.SELECTION_ITEM);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        return seen;
    }

    @Test public void offByDefaultTheBarHasNoHideButton() {
        assertFalse(Settings.SELECTION_HIDE.get());
        Settings.MESSAGE_MENU_HIDE.save(true);
        SelectBetween.addItem(new Object());
        assertTrue(Bar.items.isEmpty());
        select(Arrays.asList(new Message(10, 100L, 0)), new ArrayList<>());
        assertEquals("Telegram's handler never sees the button's number", SelectBetween.TAKEN, tap());
        assertTrue(HiddenMessagesTest.Hidden.vanished.isEmpty());
        assertEquals(4, HiddenMessages.type(new Message(10, 100L, 0), 4));
    }

    @Test public void itNeedsHideForMeAndBothHalvesOfTheBuild() {
        Settings.SELECTION_HIDE.save(true);
        SelectBetween.addItem(new Object());
        assertTrue("Hide for me off", Bar.items.isEmpty());
        Settings.MESSAGE_MENU_HIDE.save(true);
        PatchFamilyForTests.installed(PatchFamily.Capability.HIDE_FOR_ME, PatchFamily.Capability.SELECT_BETWEEN);
        SelectBetween.addItem(new Object());
        assertTrue("a build without the selection half", Bar.items.isEmpty());
        PatchFamilyForTests.installed(PatchFamily.Capability.HIDE_FOR_ME, PatchFamily.Capability.SELECT_BETWEEN,
                PatchFamily.Capability.SELECTION_HIDE);
        SelectBetween.addItem(new Object());
        assertEquals(Arrays.asList("48544d23 Hide for me"), Bar.items);
    }

    @Test public void everySelectedMessageHidesAtOnceAndTheChatLeavesSelection() {
        on();
        Message first = new Message(10, 100L, 0);
        Message second = new Message(11, 100L, 0);
        Message third = new Message(14, 100L, 0);
        Message older = new Message(7, 50L, 0);
        select(Arrays.asList(first, second, third), Arrays.asList(older));
        assertEquals("the bar's back arrow, which ends selection", -1, tap());
        assertEquals(Arrays.asList("100 [10, 11, 14]", "50 [7]"), HiddenMessagesTest.Hidden.vanished);
        assertEquals("Hidden on this phone.", ShadowToast.getTextOfLatestToast());
        for (Message message : Arrays.asList(first, second, third, older)) assertEquals(-1, HiddenMessages.type(message, 3));
        assertEquals("one not picked", 3, HiddenMessages.type(new Message(12, 100L, 0), 3));
        HiddenMessages.forgetForTests();
        assertEquals("kept on the phone like Hide for me's", -1, HiddenMessages.type(older, 3));
        assertEquals("Show hidden messages brings them all back", 4, HiddenMessages.showAll());
        assertTrue(HookStatus.report().toString().contains(FamilyNames.MESSAGE_MENU_REPEAT));
    }

    @Test public void whatCantBeHiddenStaysAndNothingHideableSaysSo() {
        on();
        Message live = new Message(20, 100L, 0);
        live.live = true;
        Message plain = new Message(21, 100L, 0);
        select(Arrays.asList(live, plain), new ArrayList<>());
        assertEquals(-1, tap());
        assertEquals(Arrays.asList("100 [21]"), HiddenMessagesTest.Hidden.vanished);
        assertEquals("its deleted notice would end the sharing", 2, HiddenMessages.type(live, 2));
        HiddenMessagesTest.Hidden.vanished.clear();
        select(Arrays.asList(live), new ArrayList<>());
        assertEquals("the selection stays for another try", SelectBetween.TAKEN, tap());
        assertTrue(HiddenMessagesTest.Hidden.vanished.isEmpty());
        assertEquals("Couldn't complete that action. Try again.", ShadowToast.getTextOfLatestToast());
        Bar.selection = null;
        assertEquals(SelectBetween.TAKEN, tap());
    }

    @Test public void pauseAnEarlyStartOrAnUnreadableSwitchLeavesTheBarAndChatAlone() {
        on();
        Message message = new Message(30, 100L, 0);
        select(Arrays.asList(message), new ArrayList<>());
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            SelectBetween.addItem(new Object());
            assertEquals(reason.name(), SelectBetween.TAKEN, tap());
            PauseForTests.resume();
        }
        assertTrue(Bar.items.isEmpty());
        SettingsContextRule.withoutContext(() -> assertFalse(HiddenMessages.inSelection()));
        SettingReadsForTests.breakReads(Settings.SELECTION_HIDE);
        SelectBetween.addItem(new Object());
        assertEquals(SelectBetween.TAKEN, tap());
        assertTrue(Bar.items.isEmpty());
        assertTrue(HiddenMessagesTest.Hidden.vanished.isEmpty());
        assertEquals(5, HiddenMessages.type(message, 5));
    }
}
