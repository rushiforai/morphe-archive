package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.text.Spanned;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.ImageSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StrikethroughSpan;
import android.text.style.StyleSpan;
import android.text.style.UnderlineSpan;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Patched;
import io.github.sabopura.violatv.core.Switches;
import io.github.sabopura.violatv.emotes.Emotes;

/** chat.search: the messages kept for one channel, what a search finds, and the menu's rows and window. */
public class ChatSearchTest {
    private final Context context = mock(Context.class);

    @Before
    public void fresh() {
        Switches.reset();
        Switches.set(Features.CHAT_SEARCH, true);
        ChatSearch.forget();
        MessageMenu.patched = Patched.parse("{\"twitch\":\"32.2.0\",\"applied\":{\"chat.message_menu\":[],\"chat.search\":[]},\"skipped\":{}}");
        Resources resources = mock(Resources.class);
        Configuration configuration = new Configuration();
        configuration.uiMode = Configuration.UI_MODE_NIGHT_YES;
        when(resources.getConfiguration()).thenReturn(configuration);
        when(resources.getDisplayMetrics()).thenReturn(new DisplayMetrics());
        when(context.getResources()).thenReturn(resources);
        when(context.getApplicationInfo()).thenReturn(new android.content.pm.ApplicationInfo());
    }

    @After
    public void back() {
        Switches.reset();
        ChatSearch.forget();
        MessageMenu.patched = null;
    }

    private static MessageMenu.Seen seen(String id, String login, String name, String text, String room) {
        return new MessageMenu.Seen(id, login, name, text, text, room, 1_700_000_000_000L);
    }

    @Test
    public void theMessagesAddedAreKeptOnceForOneChannelTheNewestSoMany() {
        try (MockedStatic<MessageMenu> menu = mockStatic(MessageMenu.class, CALLS_REAL_METHODS)) {
            menu.when(() -> MessageMenu.message(any())).thenAnswer(call -> call.getArgument(0) instanceof MessageMenu.Seen ? call.getArgument(0) : null);
            menu.when(() -> MessageMenu.seen(any())).thenAnswer(call -> call.getArgument(0));
            ChatSearch.rows(Arrays.asList(seen("1", "sora", "Sora", "hello", "42"), "a notice row", seen("1", "sora", "Sora", "hello", "42")));
            assertEquals(1, ChatSearch.KEPT_MESSAGES.size());
            ChatSearch.rows(Arrays.asList(seen("2", "aoi", "Aoi", "bonjour", "43")));
            assertEquals(1, ChatSearch.KEPT_MESSAGES.size());
            assertEquals("43", ChatSearch.room);
            for (int i = 0; i < ChatSearch.KEPT + 5; i++) ChatSearch.keep(seen("m" + i, "x", "X", "t" + i, "43"));
            ChatSearch.keep(seen(null, "x", "X", "no id", null));
            assertEquals(ChatSearch.KEPT, ChatSearch.KEPT_MESSAGES.size());
            assertEquals("t6", ChatSearch.KEPT_MESSAGES.peekFirst().text);
            // Off, they are forgotten; not patched in, nothing is kept.
            Switches.set(Features.CHAT_SEARCH, false);
            ChatSearch.rows(Arrays.asList(seen("3", "sora", "Sora", "hi", "43")));
            assertTrue(ChatSearch.KEPT_MESSAGES.isEmpty());
            Switches.set(Features.CHAT_SEARCH, true);
            MessageMenu.patched = Patched.parse("{\"twitch\":\"32.2.0\",\"applied\":{},\"skipped\":{}}");
            ChatSearch.rows(Arrays.asList(seen("4", "sora", "Sora", "hi", "43")));
            assertTrue(ChatSearch.KEPT_MESSAGES.isEmpty());
            MessageMenu.patched = Patched.parse("{\"twitch\":\"32.2.0\",\"applied\":{\"chat.search\":[]},\"skipped\":{}}");
            menu.when(() -> MessageMenu.message(any())).thenThrow(new IllegalStateException("broken"));
            ChatSearch.rows(Arrays.asList(seen("5", "sora", "Sora", "hi", "43")));
        }
        assertTrue(Guard.failed(Features.CHAT_SEARCH));
    }

    @Test
    public void everyWordMustBeInTheMessageOrTheNameNewestFirst() {
        ChatSearch.keep(seen("1", "sora", "Sora", "Good morning everyone", "42"));
        ChatSearch.keep(seen("2", "aoi", "あおい", "ＧＯＯＤ game", "42"));
        ChatSearch.keep(seen("3", "sora", "Sora", "see you", "42"));
        List<MessageMenu.Seen> good = ChatSearch.find("good", null);
        assertEquals(Arrays.asList("2", "1"), Arrays.asList(good.get(0).id, good.get(1).id));
        assertEquals(1, ChatSearch.find("good sora", null).size());
        assertEquals(1, ChatSearch.find("あおい", null).size());
        assertEquals(Arrays.asList("3", "1"), Arrays.asList(ChatSearch.find("  ", "SORA").get(0).id, ChatSearch.find("", "sora").get(1).id));
        assertTrue(ChatSearch.find("nothing", null).isEmpty());
        for (int i = 0; i < ChatSearch.SHOWN + 5; i++) ChatSearch.keep(seen("n" + i, "x", "X", "same", "42"));
        assertEquals(ChatSearch.SHOWN, ChatSearch.find("same", null).size());
    }

    @Test
    public void theMenuOffersTheSearchAndThePersonsMessagesWhileOn() {
        Switches.reset();
        assertTrue(ChatSearch.rows(seen("1", "sora", "Sora", "hi", "42"), context).isEmpty());
        Switches.set(Features.CHAT_SEARCH, true);
        List<MessageMenu.Row> rows = ChatSearch.rows(seen("1", "sora", "Sora", "hi", "42"), context);
        assertEquals(2, rows.size());
        assertTrue(rows.get(1).text.contains("Sora"));
        assertEquals(1, ChatSearch.rows(seen("1", "", "", "hi", "42"), context).size());
        // Each opens the window, which shows and searches without failing.
        ChatSearch.keep(seen("1", "sora", "Sora", "hi there", "42"));
        ChatSearch.keep(new MessageMenu.Seen("2", "aoi", "Aoi", "no time", "no time", "42", 0));
        rows.get(0).tap.run();
        rows.get(1).tap.run();
        assertTrue(!Guard.failed(Features.CHAT_SEARCH));
    }

    @Test
    public void theWindowListsAPersonAndBackEveryone() {
        ChatSearch.keep(seen("1", "sora", "Sora", "hi there", "42"));
        ChatSearch.keep(seen("2", "aoi", "Aoi", "hello", "42"));
        ChatSearch.Search search = new ChatSearch.Search(context, null, null);
        search.person("aoi", "Aoi");
        assertEquals("aoi", search.login);
        search.person(null, null);
        assertNull(search.login);
        search.person("", "");
        assertNull(search.login);
        Configuration light = new Configuration();
        light.uiMode = Configuration.UI_MODE_NIGHT_NO;
        when(context.getResources().getConfiguration()).thenReturn(light);
        // In a window of its own, it searches again at each letter, in either language.
        android.app.Dialog dialog = mock(android.app.Dialog.class);
        android.view.Window window = mock(android.view.Window.class);
        when(dialog.getWindow()).thenReturn(window);
        ChatSearch.dialogs = made -> dialog;
        java.util.Locale before = java.util.Locale.getDefault();
        try {
            java.util.Locale.setDefault(java.util.Locale.US);
            ChatSearch.Search english = new ChatSearch.Search(context, "sora", "Sora");
            english.typing.beforeTextChanged("", 0, 0, 0);
            english.typing.onTextChanged("", 0, 0, 0);
            english.typing.afterTextChanged(null);
            org.mockito.Mockito.verify(window).setLayout(android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
        } finally {
            java.util.Locale.setDefault(before);
            ChatSearch.dialogs = android.app.Dialog::new;
        }
        ChatSearch.Search.click(() -> {
            throw new IllegalStateException("broken");
        });
        assertTrue(Guard.failed(Features.CHAT_SEARCH));
    }

    @Test
    public void aResultReadsItsTimeNameAndText() {
        MessageMenu.Seen colored = seen("1", "sora", "Sora", "hi", "42");
        colored.color = 0xFF1E90FF;
        ChatSearch.line(colored, 0xFFFFFFFF, 0xFF888888);
        Switches.set(Features.CHAT_TIMESTAMPS, true);
        ChatSearch.line(colored, 0xFFFFFFFF, 0xFF888888);
        ChatSearch.line(new MessageMenu.Seen("2", "aoi", "Aoi", "x", "x", "42", 0), 0xFFFFFFFF, 0xFF888888);
    }

    @Test
    public void longUsernamesAreShortenedSoTheMenuActionStaysVisible() {
        assertEquals("Sora の発言", ChatSearch.personLabel("Sora", true));
        assertEquals("Messages from Sora", ChatSearch.personLabel("Sora", false));
        assertEquals("山田太郎 の発言", ChatSearch.personLabel("山田太郎", true));
        assertEquals("homunculus… の発言", ChatSearch.personLabel("homunculus_consummatus", true));
        assertEquals("Messages from homunculus…", ChatSearch.personLabel("homunculus_consummatus", false));
        assertEquals("とても長い… の発言", ChatSearch.personLabel("とても長い日本語の名前です", true));
        // Surrogate pair (emoji) at the boundary is never split.
        String emojiName = "abcdefghij😀klm";
        String shortened = ChatSearch.shortName(emojiName);
        assertEquals("abcdefghij…", shortened);
        assertFalse(Character.isHighSurrogate(shortened.charAt(shortened.length() - 2)));
        Locale before = Locale.getDefault();
        try {
            Locale.setDefault(Locale.JAPAN);
            List<MessageMenu.Row> rows = ChatSearch.rows(seen("1", "homunculus_consummatus", "homunculus_consummatus", "hi", "42"), context);
            assertEquals("homunculus… の発言", rows.get(1).text);
        } finally {
            Locale.setDefault(before);
        }
    }

    @Test
    public void boundRowsSnapshotLiveChatStyleSpansImagesAndReplyHeader() {
        MessageMenu.Seen first = seen("1", "sora", "Sora", "hello Kappa", "42");
        MessageMenu.Seen second = seen("2", "aoi", "Aoi", "world", "42");
        ChatSearch.keep(first);
        ChatSearch.keep(second);

        View row = mock(View.class);
        ViewGroup parent = mock(ViewGroup.class);
        ViewGroup ancestor = mock(ViewGroup.class);
        ColorDrawable transparent = mock(ColorDrawable.class);
        when(transparent.getColor()).thenReturn(0x00000000);
        ColorDrawable opaque = mock(ColorDrawable.class);
        when(opaque.getColor()).thenReturn(0xFF000000);
        when(row.getParent()).thenReturn(parent);
        when(parent.getBackground()).thenReturn(transparent);
        when(parent.getParent()).thenReturn(ancestor);
        when(ancestor.getBackground()).thenReturn(opaque);
        when(row.getPaddingLeft()).thenReturn(24);
        when(row.getPaddingTop()).thenReturn(8);
        when(row.getPaddingRight()).thenReturn(24);
        when(row.getPaddingBottom()).thenReturn(8);

        TextView msg = mock(TextView.class);
        when(msg.getTextSize()).thenReturn(42f);
        when(msg.getTypeface()).thenReturn(Typeface.SANS_SERIF);
        when(msg.getCurrentTextColor()).thenReturn(0xFFEFEFF1);
        when(msg.getLineSpacingExtra()).thenReturn(2f);
        when(msg.getLineSpacingMultiplier()).thenReturn(1.1f);

        TextView header = mock(TextView.class);
        when(header.getVisibility()).thenReturn(View.VISIBLE);
        when(header.getText()).thenReturn("Replying to @aoi: hey");
        when(header.getCurrentTextColor()).thenReturn(0xFFADADB8);
        when(header.getTextSize()).thenReturn(33f);

        when(row.findViewById(101)).thenReturn(msg);
        when(row.findViewById(102)).thenReturn(header);

        // Rich Spanned with all supported visual spans, a Twitch image span, an unknown ImageSpan, and a Translate.Mark tail.
        Spanned spanned = mock(Spanned.class);
        String full = "B Sora: hello Kappa\n↳ こんにちは";
        int cut = full.indexOf('\n');
        Translate.Mark mark = new Translate.Mark(null, null);
        ForegroundColorSpan fg = new ForegroundColorSpan(0xFF1E90FF);
        BackgroundColorSpan bg = new BackgroundColorSpan(0x33FFFFFF);
        StyleSpan style = new StyleSpan(Typeface.BOLD);
        RelativeSizeSpan size = new RelativeSizeSpan(0.9f);
        StrikethroughSpan strike = new StrikethroughSpan();
        UnderlineSpan underline = new UnderlineSpan();
        Drawable twitchDrawable = mock(Drawable.class);
        Rect bounds = mock(Rect.class);
        when(bounds.width()).thenReturn(48);
        when(bounds.height()).thenReturn(48);
        when(twitchDrawable.getBounds()).thenReturn(bounds);
        ImageSpan twitchImg = mock(ImageSpan.class);
        when(twitchImg.getDrawable()).thenReturn(twitchDrawable);
        ImageSpan nullDrawableImg = mock(ImageSpan.class);
        Drawable otherDrawable = mock(Drawable.class);
        ImageSpan otherImg = mock(ImageSpan.class);
        when(otherImg.getDrawable()).thenReturn(otherDrawable);
        Object clickable = new Object();

        when(spanned.length()).thenReturn(full.length());
        when(spanned.subSequence(0, cut)).thenReturn(full.substring(0, cut));
        when(spanned.getSpans(0, full.length(), Translate.Mark.class)).thenReturn(new Translate.Mark[] {mark});
        when(spanned.getSpanStart(mark)).thenReturn(cut);
        Object[] allSpans = new Object[] {fg, bg, style, size, strike, underline, twitchImg, nullDrawableImg, otherImg, clickable};
        when(spanned.getSpans(0, cut, Object.class)).thenReturn(allSpans);
        when(spanned.getSpanStart(fg)).thenReturn(2);
        when(spanned.getSpanEnd(fg)).thenReturn(6);
        when(spanned.getSpanStart(bg)).thenReturn(2);
        when(spanned.getSpanEnd(bg)).thenReturn(6);
        when(spanned.getSpanStart(style)).thenReturn(2);
        when(spanned.getSpanEnd(style)).thenReturn(6);
        when(spanned.getSpanStart(size)).thenReturn(0);
        when(spanned.getSpanEnd(size)).thenReturn(2);
        when(spanned.getSpanStart(strike)).thenReturn(8);
        when(spanned.getSpanEnd(strike)).thenReturn(13);
        when(spanned.getSpanStart(underline)).thenReturn(8);
        when(spanned.getSpanEnd(underline)).thenReturn(13);
        when(spanned.getSpanStart(twitchImg)).thenReturn(14);
        when(spanned.getSpanEnd(twitchImg)).thenReturn(19);
        when(spanned.getSpanStart(nullDrawableImg)).thenReturn(0);
        when(spanned.getSpanEnd(nullDrawableImg)).thenReturn(1);
        when(spanned.getSpanStart(otherImg)).thenReturn(0);
        when(spanned.getSpanEnd(otherImg)).thenReturn(1);
        when(spanned.getSpanStart(clickable)).thenReturn(-1);
        when(spanned.getSpanEnd(clickable)).thenReturn(cut + 5);
        when(msg.getText()).thenReturn(spanned);

        Drawable cloned = mock(Drawable.class);
        ImageSpan clonedSpan = mock(ImageSpan.class);
        try (MockedStatic<ChatSearch> bridges = mockStatic(ChatSearch.class, CALLS_REAL_METHODS)) {
            bridges.when(ChatSearch::messageText).thenReturn(101);
            bridges.when(ChatSearch::messageHeader).thenReturn(102);
            bridges.when(() -> ChatSearch.imageUrlOf(twitchDrawable)).thenReturn("https://static-cdn.jtvnw.net/emoticons/v2/25/default/dark/2.0");
            bridges.when(() -> ChatSearch.imageKindOf(twitchDrawable)).thenReturn("Emote");
            bridges.when(() -> ChatSearch.imageLandscapeOf(twitchDrawable)).thenReturn(false);
            bridges.when(() -> ChatSearch.imageUrlOf(otherDrawable)).thenThrow(new ClassCastException("not il60"));
            bridges.when(() -> ChatSearch.makeTwitchImage(any(), any(), anyBoolean())).thenReturn(cloned);
            bridges.when(() -> ChatSearch.makeTwitchSpan(cloned)).thenReturn(clonedSpan);
            bridges.when(() -> ChatSearch.loadTwitchImages(any(), any(), any())).thenReturn(Collections.emptyList());

            ChatSearch.bound(row, first);
            assertNotNull(ChatSearch.style);
            assertEquals(0xFF000000, ChatSearch.style.bgColor);
            ChatSearch.Snapshot snap = ChatSearch.SNAPSHOTS.get("1");
            assertNotNull(snap);
            assertEquals("B Sora: hello Kappa", snap.plain);
            assertEquals(6, snap.spans.size());
            assertEquals(1, snap.images.size());
            assertEquals("Replying to @aoi: hey", snap.header);

            // Render search results with ChatLook + Translate + Emotes on, and with full replies on.
            Switches.set(Features.CHAT_LOOK, true);
            Switches.choose(Features.CHOICE_CHAT_LOOK_ROWS, "tinted");
            Switches.set(Features.CHAT_TRANSLATE, true);
            Switches.set(Features.EMOTES_THIRD_PARTY, true);
            ChatSearch.Search search = new ChatSearch.Search(context, null, null);
            assertNotNull(search);
            verify(cloned).setBounds(0, 0, 48, 48);
            assertTrue(ChatLook.CHAT_IMAGES.containsKey(cloned));

            Switches.set(Features.CHAT_FULL_REPLIES, false);
            search.render();
            Switches.set(Features.CHAT_FULL_REPLIES, true);
            search.render();

            // Hydrate handles missing image/span factories gracefully.
            bridges.when(() -> ChatSearch.makeTwitchImage(any(), any(), anyBoolean())).thenReturn(null);
            ChatSearch.hydrate(snap);
            bridges.when(() -> ChatSearch.makeTwitchImage(any(), any(), anyBoolean())).thenReturn(cloned);
            bridges.when(() -> ChatSearch.makeTwitchSpan(cloned)).thenReturn(null);
            ChatSearch.hydrate(new ChatSearch.Snapshot("x", Collections.emptyList(),
                    Collections.singletonList(new ChatSearch.TwitchImage(0, 1, 0, "u", "Emote", false, 0, 0)), null, 0, 0));

            // Edge cases for bound & snapshot: hidden, null, off, non-TextView, empty text, mark at 0, gone header, error.
            first.hidden = true;
            ChatSearch.bound(row, first);
            first.hidden = false;
            ChatSearch.bound(row, null);
            ChatSearch.bound(row, seen("unkept", "x", "X", "hi", "42"));
            when(msg.getText()).thenReturn("");
            assertNull(ChatSearch.snapshot(row, msg));
            when(msg.getText()).thenReturn(null);
            assertNull(ChatSearch.snapshot(row, msg));
            Spanned markAtZero = mock(Spanned.class);
            when(markAtZero.length()).thenReturn(5);
            when(markAtZero.getSpans(0, 5, Translate.Mark.class)).thenReturn(new Translate.Mark[] {mark});
            when(markAtZero.getSpanStart(mark)).thenReturn(0);
            when(msg.getText()).thenReturn(markAtZero);
            assertNull(ChatSearch.snapshot(row, msg));
            when(header.getVisibility()).thenReturn(View.GONE);
            when(msg.getText()).thenReturn("plain text");
            assertNull(ChatSearch.snapshot(row, msg).header);
            Spanned replaced = mock(Spanned.class);
            Translate.Mark withOrig = new Translate.Mark("Sora: original", "replace\0x\0es");
            when(replaced.length()).thenReturn(9);
            when(replaced.getSpans(0, 9, Translate.Mark.class)).thenReturn(new Translate.Mark[] {withOrig});
            when(msg.getText()).thenReturn(replaced);
            assertEquals("Sora: original", ChatSearch.snapshot(row, msg).plain);
            when(row.findViewById(101)).thenReturn(mock(View.class));
            ChatSearch.bound(row, second);
            Switches.set(Features.CHAT_SEARCH, false);
            ChatSearch.bound(row, second);
            Switches.set(Features.CHAT_SEARCH, true);
            when(row.findViewById(101)).thenThrow(new IllegalStateException("broken"));
            ChatSearch.bound(row, second);
            assertTrue(Guard.failed(Features.CHAT_SEARCH));
        }
        // Bridge stubs execute cleanly off-device.
        assertEquals(0, ChatSearch.chatBackground(mock(View.class)));
        assertEquals(0, ChatSearch.messageText());
        assertEquals(0, ChatSearch.messageHeader());
        assertNull(ChatSearch.loadTwitchImages(context, null, null));
        assertNull(ChatSearch.imageUrlOf(null));
        assertNull(ChatSearch.imageKindOf(null));
        assertFalse(ChatSearch.imageLandscapeOf(null));
        assertNull(ChatSearch.makeTwitchImage(null, null, false));
        assertNull(ChatSearch.makeTwitchSpan(null));
        // Emotes.decorateIfOn off & on paths.
        Switches.reset();
        assertEquals("hi", Emotes.decorateIfOn(msg, "hi"));
        Switches.set(Features.EMOTES_THIRD_PARTY, true);
        assertEquals("hi", Emotes.decorateIfOn(msg, "hi"));
        ChatLook.noteImage(null);
    }

    @Test
    public void aMessageShownDeletedLeavesTheSearch() {
        ChatSearch.keep(seen("1", "sora", "Sora", "hello", "42"));
        ChatSearch.keep(seen("2", "aoi", "Aoi", "bonjour", "42"));
        ChatSearch.SNAPSHOTS.put("1", new ChatSearch.Snapshot("hello", Collections.emptyList(), Collections.emptyList(), null, 0, 0));
        ChatSearch.deleted(seen("1", "sora", "Sora", "hello", "42"));
        assertEquals(1, ChatSearch.KEPT_MESSAGES.size());
        assertNull(ChatSearch.SNAPSHOTS.get("1"));
        assertEquals("2", ChatSearch.KEPT_MESSAGES.peekFirst().id);
        ChatSearch.deleted(seen("1", "sora", "Sora", "hello", "42"));
        ChatSearch.deleted(seen(null, "x", "X", "no id", "42"));
        assertEquals(1, ChatSearch.KEPT_MESSAGES.size());
        ChatSearch.deleted(null);
        assertTrue(Guard.failed(Features.CHAT_SEARCH));
    }
}
