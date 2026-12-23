/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.graphics.Typeface;
import android.os.Looper;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.StyleSpan;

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

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;

/** Several messages picked in a chat become one draft in its message box. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, shadows = MessageCombineTest.Bar.class, instrumentedPackages = "app.hushtelegram.extension.telegram.misc")
public class MessageCombineTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Implements(value = SelectBetween.class, isInAndroidSdk = false)
    public static class Bar {
        static final List<String> items = new ArrayList<>();

        @Implementation protected static Object menu(Object chat) { return new Object(); }
        @Implementation protected static void addMenuItem(Object menu, int id, int icon, String text, int width) {
            items.add(Integer.toHexString(id) + " " + text);
        }
    }

    /** Bold over part of a message, standing in for one of Telegram's entities. */
    private static final class Bold {
        int offset;
        int length;

        Bold(int offset, int length) {
            this.offset = offset;
            this.length = length;
        }
    }

    private static final class Message {
        final int id;
        final int date;
        final String text;
        final List<Bold> bold;

        Message(int id, int date, String text, Bold... bold) {
            this.id = id;
            this.date = date;
            this.text = text;
            this.bold = Arrays.asList(bold);
        }
    }

    /** One chat with a message box. */
    private static final class Chat implements MessageCombine.Chats {
        List<Object> picked = new ArrayList<>();
        CharSequence box;
        boolean secret;
        boolean restricted;
        boolean canSend = true;
        boolean hasBox = true;

        @Override public List<Object> picked(Object chat) { return picked; }
        @Override public boolean secret(Object message) { return secret; }
        @Override public boolean restricted(Object message) { return restricted; }
        @Override public boolean canSend(Object message) { return canSend; }
        @Override public int date(Object message) { return ((Message) message).date; }
        @Override public int id(Object message) { return ((Message) message).id; }
        @Override public String text(Object message) { return ((Message) message).text; }
        @Override public List<?> entities(Object message) { return ((Message) message).bold; }
        @Override public CharSequence typed(Object chat) { return box; }

        @Override public CharSequence styled(Object chat, CharSequence text, ArrayList<Object> entities) {
            if (!hasBox) return null;
            SpannableStringBuilder styled = new SpannableStringBuilder(text);
            for (Object entity : entities) {
                Bold bold = (Bold) entity;
                styled.setSpan(new StyleSpan(Typeface.BOLD), bold.offset, bold.offset + bold.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                // Telegram lengthens a mention over the space after it.
                bold.length++;
            }
            return styled;
        }

        @Override public boolean fill(Object chat, CharSequence text) {
            if (hasBox) box = text;
            return hasBox;
        }
    }

    private final MessageCombine.Chats stock = MessageCombine.chats;
    private final TranslateMarkup.Entities stockFormatting = MessageCombine.formatting;
    private final Chat chat = new Chat();

    @Before public void setUp() {
        restore();
        PatchFamilyForTests.installed(PatchFamily.Capability.MESSAGE_COMBINE);
        Settings.MESSAGE_COMBINE.save(true);
        MessageCombine.chats = chat;
        MessageCombine.formatting = new TranslateMarkup.Entities() {
            @Override public int offset(Object entity) { return ((Bold) entity).offset; }
            @Override public int length(Object entity) { return ((Bold) entity).length; }
            @Override public Object copy(Object entity, int offset, int length) { return new Bold(offset, length); }
            @Override public Object italic(int offset, int length) { throw new AssertionError("nothing is set in italics"); }
        };
    }

    @After public void restore() {
        MessageCombine.chats = stock;
        MessageCombine.formatting = stockFormatting;
        PatchFamilyForTests.resetCapabilities();
        Settings.MESSAGE_COMBINE.resetToDefault();
        Settings.MESSAGE_MENU_COPY_PROTECTED.resetToDefault();
        PauseForTests.resume();
        Bar.items.clear();
        ShadowToast.reset();
    }

    private int tap() {
        int seen = SelectBetween.clicked(chat, MessageCombine.ITEM);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        return seen;
    }

    private static String bold(CharSequence text) {
        StringBuilder bold = new StringBuilder();
        Spanned styled = (Spanned) text;
        for (StyleSpan span : styled.getSpans(0, text.length(), StyleSpan.class)) {
            bold.append('[').append(text, styled.getSpanStart(span), styled.getSpanEnd(span)).append(']');
        }
        return bold.toString();
    }

    @Test public void theMessagesGoInTheBoxOldestFirstOnePerLineWithTheirFormatting() {
        Bold bold = new Bold(4, 5);
        Message first = new Message(7, 100, "the first one", bold);
        Message photo = new Message(8, 100, null);
        Message second = new Message(9, 100, "two\nlines");
        Message last = new Message(3, 200, "end", new Bold(0, 3), new Bold(2, 40));
        chat.picked = Arrays.asList(last, second, photo, first);
        assertEquals("the bar's back arrow, which ends selection", SelectionScreenshot.BACK, tap());
        assertEquals("the first one\ntwo\nlines\nend", chat.box.toString());
        assertEquals("[first][end]", bold(chat.box));
        assertEquals("the chat's own message keeps its formatting as it was", "4+5", bold.offset + "+" + bold.length);
        assertNull("nothing to say", ShadowToast.getTextOfLatestToast());
    }

    @Test public void whatIsTypedStaysInFrontWithItsFormatting() {
        SpannableStringBuilder typed = new SpannableStringBuilder("hello you");
        typed.setSpan(new StyleSpan(Typeface.BOLD), 6, 9, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        chat.box = typed;
        chat.picked = Arrays.asList(new Message(1, 1, "again", new Bold(0, 5)), new Message(2, 2, "and again"));
        assertEquals(SelectionScreenshot.BACK, tap());
        assertEquals("hello you\nagain\nand again", chat.box.toString());
        assertEquals("[you][again]", bold(chat.box));
        chat.box = "a list:\n";
        chat.picked = Arrays.asList(new Message(1, 1, "one"), new Message(2, 2, "two"));
        tap();
        assertEquals("a new line already there is enough", "a list:\none\ntwo", chat.box.toString());
        chat.box = "  ";
        tap();
        assertEquals("spaces alone aren't a draft", "one\ntwo", chat.box.toString());
    }

    @Test public void tooMuchTextChangesNothingAndSaysSo() {
        char[] most = new char[MessageCombine.MAX_TEXT - 6];
        Arrays.fill(most, 'a');
        chat.box = "typed";
        chat.picked = Arrays.asList(new Message(1, 1, new String(most) + "b"));
        assertEquals("the selection stays", SelectBetween.TAKEN, tap());
        assertEquals("typed", chat.box.toString());
        assertEquals("That's too much text. Select fewer messages.", ShadowToast.getTextOfLatestToast());
        // An emoji is one character, as Telegram counts.
        chat.picked = Arrays.asList(new Message(1, 1, new String(most, 0, most.length - 1) + new String(Character.toChars(0x1F600))));
        assertEquals(SelectionScreenshot.BACK, tap());
        assertEquals(MessageCombine.MAX_TEXT, Character.codePointCount(chat.box, 0, chat.box.length()));
    }

    @Test public void aChatThatDoesntAllowSavingFollowsCopyTextsSwitch() {
        chat.restricted = true;
        chat.picked = Arrays.asList(new Message(1, 1, "kept"));
        assertEquals(SelectBetween.TAKEN, tap());
        assertNull(chat.box);
        assertEquals("This chat doesn't allow saving", ShadowToast.getTextOfLatestToast());
        Settings.MESSAGE_MENU_COPY_PROTECTED.save(true);
        assertEquals(SelectionScreenshot.BACK, tap());
        assertEquals("kept", chat.box.toString());
    }

    @Test public void itSaysWhyWhenThereIsNothingItCanDo() {
        chat.picked = Arrays.asList(new Message(1, 1, " "), new Message(2, 2, null));
        assertEquals(SelectBetween.TAKEN, tap());
        assertEquals("There's no text in that", ShadowToast.getTextOfLatestToast());
        chat.picked = Arrays.asList(new Message(1, 1, "hi"));
        chat.canSend = false;
        assertEquals(SelectBetween.TAKEN, tap());
        assertEquals("You can't write in this chat", ShadowToast.getTextOfLatestToast());
        chat.secret = true;
        assertEquals(SelectBetween.TAKEN, tap());
        assertEquals("Not in secret chats", ShadowToast.getTextOfLatestToast());
        chat.secret = false;
        chat.canSend = true;
        chat.hasBox = false;
        assertEquals(SelectBetween.TAKEN, tap());
        assertEquals("Couldn't complete that action. Try again.", ShadowToast.getTextOfLatestToast());
        assertNull(chat.box);
    }

    @Test public void offPausedOrWithoutItsStubsTheBarHasNoButtonAndATapDoesNothing() {
        SelectBetween.addItem(chat);
        assertEquals(Arrays.asList("48544d27 Combine into my message box"), Bar.items);
        Bar.items.clear();
        chat.picked = Arrays.asList(new Message(1, 1, "hi"));
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        nothing("paused");
        PauseForTests.resume();
        PatchFamilyForTests.installed();
        nothing("a build without the stubs");
        PatchFamilyForTests.installed(PatchFamily.Capability.MESSAGE_COMBINE);
        Settings.MESSAGE_COMBINE.resetToDefault();
        assertFalse("off until it's turned on", Settings.MESSAGE_COMBINE.get());
        nothing("off");
    }

    private void nothing(String why) {
        SelectBetween.addItem(chat);
        assertTrue(why, Bar.items.isEmpty());
        assertEquals(why + ": Telegram's handler never sees the button's number", SelectBetween.TAKEN, tap());
        assertNull(why, chat.box);
    }
}
