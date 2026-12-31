package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupWindow;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Patched;
import io.github.sabopura.violatv.core.Switches;

/** chat.message_menu: which message each row shows, and the features' rows in Twitch's menu of a long-pressed message. */
public class MessageMenuTest {
    private final View row = mock(View.class);
    private final Context context = mock(Context.class);
    private final PopupWindow popup = mock(PopupWindow.class);
    private final ViewGroup menu = mock(ViewGroup.class);
    private final List<View> children = new ArrayList<>();
    private final List<View> made = new ArrayList<>();

    /** A live message in a test. */
    static final class Message {
        final Map<String, String> tags = new HashMap<>();
        final String from;
        final List<String> tokens;

        Message(String from, String... tokens) {
            this.from = from;
            this.tokens = Arrays.asList(tokens);
        }
    }

    @Before
    public void fresh() {
        Switches.reset();
        MessageMenu.ROWS.clear();
        MessageMenu.SIZES.clear();
        MessageMenu.patched = Patched.parse("{\"twitch\":\"32.2.0\",\"applied\":{\"chat.message_menu\":[],\"chat.translate\":[]},\"skipped\":{}}");
        ChatSearch.forget();
        Translate.worker = Runnable::run;
        Translate.main = Runnable::run;
        Translate.KEPT_RESULTS.clear();
        Translate.VIEWS.clear();
        when(popup.getContentView()).thenReturn(menu);
        when(popup.getWidth()).thenReturn(600);
        when(popup.getHeight()).thenReturn(300);
        when(menu.getContext()).thenReturn(context);
        when(menu.getChildCount()).thenAnswer(call -> children.size());
        when(menu.getChildAt(anyInt())).thenAnswer(call -> children.get((int) call.getArgument(0)));
        doAnswer(call -> children.remove((int) call.getArgument(0))).when(menu).removeViewAt(anyInt());
        doAnswer(call -> children.add(call.getArgument(0))).when(menu).addView(any(View.class), any(ViewGroup.LayoutParams.class));
        when(menu.getMeasuredWidth()).thenReturn(700);
        when(menu.getMeasuredHeight()).thenReturn(420);
        when(row.getContext()).thenReturn(context);
        when(context.getApplicationContext()).thenReturn(context);
        when(row.findViewById(anyInt())).thenReturn(mock(TextView.class));
        Resources resources = mock(Resources.class);
        DisplayMetrics screen = mock(DisplayMetrics.class);
        screen.widthPixels = 1080;
        when(resources.getDisplayMetrics()).thenReturn(screen);
        when(context.getResources()).thenReturn(resources);
    }

    @After
    public void back() {
        Switches.reset();
        MessageMenu.ROWS.clear();
        MessageMenu.SIZES.clear();
        MessageMenu.patched = null;
        ChatSearch.forget();
    }

    /** Runs [action] with the bridges reading Message objects; a row item is its Message, a holder its row view. */
    private void with(Runnable action) {
        with(bridges -> {
        }, action);
    }

    /** The same, with [more] of the bridges standing in as the test says. */
    private void with(java.util.function.Consumer<MockedStatic<MessageMenu>> more, Runnable action) {
        try (MockedStatic<MessageMenu> bridges = mockStatic(MessageMenu.class, CALLS_REAL_METHODS)) {
            bridges.when(() -> MessageMenu.itemView(any())).thenAnswer(call -> "holder".equals(call.getArgument(0)) ? row : null);
            bridges.when(() -> MessageMenu.makerOf(any())).thenAnswer(call -> call.getArgument(0));
            bridges.when(() -> MessageMenu.messageOf(any())).thenAnswer(call -> {
                if (!(call.getArgument(0) instanceof Message)) throw new ClassCastException("another lambda");
                return call.getArgument(0);
            });
            bridges.when(() -> MessageMenu.idOf(any())).thenReturn("id-1");
            bridges.when(() -> MessageMenu.tagsOf(any())).thenAnswer(call -> ((Message) call.getArgument(0)).tags);
            bridges.when(() -> MessageMenu.senderOf(any())).thenAnswer(call -> ((Message) call.getArgument(0)).from);
            bridges.when(() -> MessageMenu.tokensOf(any())).thenAnswer(call -> ((Message) call.getArgument(0)).tokens);
            bridges.when(() -> MessageMenu.usernameOf(any())).thenAnswer(call -> call.getArgument(0));
            bridges.when(() -> MessageMenu.displayNameOf(any())).thenAnswer(call -> "sora".equals(call.getArgument(0)) ? "Sora" : "");
            bridges.when(() -> MessageMenu.tableRow(any())).thenAnswer(call -> {
                View view = mock(View.class);
                made.add(view);
                return view;
            });
            more.accept(bridges);
            action.run();
        }
    }

    @Test
    public void eachRowOnScreenKnowsTheMessageItShows() {
        Message message = new Message("sora", "TextToken(text=hola " + ChatTextTest.FLAGS + ")", "EmoteToken(id=25, text=Kappa)", "TextToken(text=amigos" + ChatTextTest.FLAGS + ")");
        message.tags.put("tmi-sent-ts", "1700000000000");
        message.tags.put("room-id", "42");
        with(() -> MessageMenu.bound("holder", message));
        MessageMenu.Seen seen = MessageMenu.ROWS.get(row);
        assertEquals("id-1", seen.id);
        assertEquals("sora", seen.login);
        assertEquals("Sora", seen.name);
        assertEquals("hola Kappaamigos", seen.text);
        assertEquals("hola amigos", seen.words);
        assertEquals("42", seen.room);
        assertEquals(1700000000000L, seen.sent);
        // A row of another kind shows no message.
        with(() -> MessageMenu.bound("holder", "a notice row"));
        assertFalse(MessageMenu.ROWS.containsKey(row));
        with(() -> MessageMenu.bound("another holder", message));
        assertTrue(MessageMenu.ROWS.isEmpty());
    }

    @Test
    public void theMessageIdAndTheSendersUserIdAreIndependent() {
        Message message = new Message("sora");
        message.tags.put("room-id", "42");
        message.tags.put("user-id", "11");
        Switches.set(Features.CHAT_USER_NOTES, true);
        Switches.list(Features.LIST_CHAT_USER_NOTES_NOTES, "#11 before: friend", "#42 sora: another person");
        with(() -> {
            MessageMenu.bound("holder", message);
            MessageMenu.Seen first = MessageMenu.ROWS.get(row);
            assertEquals("id-1", first.id);
            assertTrue(UserNotes.rows(first, context).get(0).text.endsWith("friend"));
            message.tags.put("user-id", "22");
            MessageMenu.bound("holder", message);
            assertEquals("id-1", MessageMenu.ROWS.get(row).id);
            assertFalse(UserNotes.rows(MessageMenu.ROWS.get(row), context).get(0).text.endsWith("friend"));
        });
    }

    @Test
    public void aMalformedSenderTagCannotBecomeAPersistedUserId() {
        Message message = new Message("sora");
        with(() -> {
            for (String invalid : new String[]{null, "", "0", "011", "+11", " 11", "11a", "１１", "1".repeat(21)}) {
                message.tags.put("user-id", invalid);
                assertNull(MessageMenu.seen(message).userId);
            }
            message.tags.put("user-id", "1".repeat(20));
            assertEquals("1".repeat(20), MessageMenu.seen(message).userId);
        });
    }

    @Test
    public void theMenuNeverHoldsTheWordTwitchStarred() {
        // Copy, search and translate read what the row shows: the stars, not the word (QA 1.1.0, Q6-W1).
        Message starred = new Message("aoi", "TextToken(text=you )", ChatTextTest.censored("badword"));
        with(() -> {
            MessageMenu.Seen seen = MessageMenu.seen(starred);
            assertEquals("you *******", seen.text);
            assertEquals("you *******", seen.words);
        });
    }

    @Test
    public void aMessageWithoutTagsOrADisplayNameIsStillKept() {
        Message nameless = new Message("aoi", "TextToken(text=hi" + ChatTextTest.FLAGS + ")");
        nameless.tags.put("tmi-sent-ts", "soon");
        with(() -> {
            MessageMenu.Seen seen = MessageMenu.seen(nameless);
            assertEquals("aoi", seen.name);
            assertEquals(0, seen.sent);
            assertNull(seen.room);
        });
        Message nobody = new Message(null, "TextToken(text=hi" + ChatTextTest.FLAGS + ")");
        try (MockedStatic<MessageMenu> bridges = mockStatic(MessageMenu.class, CALLS_REAL_METHODS)) {
            bridges.when(() -> MessageMenu.tagsOf(any())).thenReturn(null);
            bridges.when(() -> MessageMenu.senderOf(any())).thenReturn(null);
            bridges.when(() -> MessageMenu.tokensOf(any())).thenReturn(nobody.tokens);
            MessageMenu.Seen seen = MessageMenu.seen(nobody);
            assertEquals("", seen.login);
            assertEquals("", seen.name);
        }
    }

    @Test
    public void aFailureOfTheNotingStopsOnlyTheSharedHooks() {
        try (MockedStatic<MessageMenu> bridges = mockStatic(MessageMenu.class, CALLS_REAL_METHODS)) {
            bridges.when(() -> MessageMenu.itemView(any())).thenThrow(new IllegalStateException("broken"));
            MessageMenu.bound("holder", "item");
        }
        assertTrue(Guard.failed(Features.CHAT_MESSAGE_MENU));
    }

    @Test
    public void theTranslateRowGoesInTwitchsMenuWhileOnAndComesOutWhenOff() {
        Switches.set(Features.CHAT_TRANSLATE, true);
        when(context.getDrawable(anyInt())).thenReturn(mock(Drawable.class));
        View twitchs = mock(View.class);
        children.add(twitchs);
        MessageMenu.Seen seen = TranslateTest.seen("hola amigos");
        View anchor = mock(View.class);
        MessageMenu.ROWS.put(anchor, seen);
        with(() -> MessageMenu.show(popup, anchor, 0, 0, 5));
        verify(popup).showAsDropDown(eq(anchor), eq(0), anyInt(), eq(5));
        // Laid out, it settles to its rows.
        org.mockito.ArgumentCaptor<Runnable> laidOut = org.mockito.ArgumentCaptor.forClass(Runnable.class);
        verify(menu).post(laidOut.capture());
        laidOut.getValue().run();
        assertEquals(1, made.size());
        assertEquals(2, children.size());
        verify(made.get(0)).setTag(MessageMenu.MARK);
        verify(popup).setWidth(700);
        verify(popup).setHeight(420 + MessageMenu.ROOM);
        when(made.get(0).getTag()).thenReturn(MessageMenu.MARK);
        // Tapped, the menu closes and the row does its work.
        org.mockito.ArgumentCaptor<View.OnClickListener> click = org.mockito.ArgumentCaptor.forClass(View.OnClickListener.class);
        verify(made.get(0)).setOnClickListener(click.capture());
        try (MockedStatic<Translators> translators = mockStatic(Translators.class, CALLS_REAL_METHODS)) {
            translators.when(Translators::phoneLanguage).thenReturn("ja");
            translators.when(() -> Translators.detect(any(), any())).thenReturn(new String[] {"es", "classifier"});
            translators.when(() -> Translators.google(any(), any())).thenReturn(new Translators.Answer(Translators.DONE, "やあ", "es"));
            translators.when(() -> Translators.onPhone(any(), any(), any(), any())).thenReturn(new Translators.Answer(Translators.DONE, "やあ", "es"));
            click.getValue().onClick(made.get(0));
        }
        verify(popup).dismiss();
        assertEquals("↳ やあ", Translate.KEPT_RESULTS.get("hola amigos").line(false));
        // Shown again with the feature off, the row comes out and the menu gets its own size back.
        Switches.set(Features.CHAT_TRANSLATE, false);
        with(() -> MessageMenu.show(popup, anchor, 0, 0, 5));
        assertEquals(Arrays.asList(twitchs), children);
        verify(popup).setWidth(600);
        verify(popup).setHeight(300);
    }

    @Test
    public void aRowWithoutAnIconOrWhoseTapFailsStillWorks() {
        Switches.set(Features.CHAT_TRANSLATE, true);
        View anchor = mock(View.class);
        MessageMenu.ROWS.put(anchor, TranslateTest.seen("hola amigos"));
        with(() -> MessageMenu.show(popup, anchor, 1, 2, 3));
        org.mockito.ArgumentCaptor<View.OnClickListener> click = org.mockito.ArgumentCaptor.forClass(View.OnClickListener.class);
        verify(made.get(0)).setOnClickListener(click.capture());
        org.mockito.Mockito.doThrow(new IllegalStateException("broken")).when(popup).dismiss();
        click.getValue().onClick(made.get(0));
        // The row's feature stops, not the menu's other features.
        assertTrue(Guard.failed(Features.CHAT_TRANSLATE));
        assertFalse(Guard.failed(Features.CHAT_MESSAGE_MENU));
        // Stopped, the menu shows as Twitch made it.
        made.clear();
        with(() -> MessageMenu.show(popup, anchor, 1, 2, 3));
        assertTrue(made.isEmpty());
        verify(popup, org.mockito.Mockito.times(2)).showAsDropDown(anchor, 1, 2, 3);
    }

    /** A settler of the shown [popup] under [anchor], that has run once. */
    private MessageMenu.Settler settled(View anchor) {
        MessageMenu.Settler settler = new MessageMenu.Settler(popup, anchor, 0, 0);
        settler.run();
        return settler;
    }

    @Test
    public void onceLaidOutTheMenuGrowsToItsRows() {
        View anchor = mock(View.class);
        View last = mock(View.class);
        children.add(last);
        when(popup.isShowing()).thenReturn(true);
        when(popup.getHeight()).thenReturn(500);
        when(popup.getWidth()).thenReturn(700);
        when(last.getBottom()).thenReturn(560);
        settled(anchor);
        verify(popup).update(anchor, 0, 0, 700, 560 + MessageMenu.ROOM);
        when(last.getBottom()).thenReturn(400);
        org.mockito.Mockito.clearInvocations(popup);
        settled(anchor);
        verify(popup, never()).update(any(View.class), anyInt(), anyInt(), anyInt(), anyInt());
        children.clear();
        settled(anchor);
        when(popup.getContentView()).thenReturn(mock(View.class));
        settled(anchor);
        when(popup.isShowing()).thenReturn(false);
        settled(anchor);
        when(popup.isShowing()).thenThrow(new IllegalStateException("broken"));
        settled(anchor);
        assertTrue(Guard.failed(Features.CHAT_MESSAGE_MENU));
    }

    @Test
    public void aLastRowSqueezedIntoAShortMenuStillGrowsItAndALongNameWidensIt() {
        // Q8-12: six rows; the last one was laid out in what was left, its bottom the menu's, and "Add a note" was cut.
        View anchor = mock(View.class);
        View first = mock(View.class), last = mock(View.class);
        children.add(first);
        children.add(last);
        when(popup.isShowing()).thenReturn(true);
        when(popup.getHeight()).thenReturn(500);
        when(popup.getWidth()).thenReturn(700);
        when(last.getBottom()).thenReturn(500 - MessageMenu.ROOM);
        when(first.getMeasuredHeight()).thenReturn(300);
        when(last.getMeasuredHeight()).thenReturn(300);
        when(last.getMeasuredWidth()).thenReturn(900);
        settled(anchor);
        verify(popup).update(anchor, 0, 0, 900, 600 + MessageMenu.ROOM);
        // A row wider than the screen leaves the menu the screen's width, where Twitch's row ends the text in "…".
        when(last.getMeasuredWidth()).thenReturn(5000);
        org.mockito.Mockito.clearInvocations(popup);
        settled(anchor);
        verify(popup).update(anchor, 0, 0, 1080, 600 + MessageMenu.ROOM);
        // A row Twitch left out takes no room.
        when(first.getVisibility()).thenReturn(View.GONE);
        when(last.getMeasuredWidth()).thenReturn(100);
        org.mockito.Mockito.clearInvocations(popup);
        settled(anchor);
        verify(popup, never()).update(any(View.class), anyInt(), anyInt(), anyInt(), anyInt());
    }

    @Test
    public void aGoneLastRowIsNoBottomAndAWiderMenuKeepsItsHeight() {
        // Q12-R4: the bottom of a last row Twitch left out was read, and a menu only widened was placed for its rows.
        View anchor = mock(View.class);
        View shown = mock(View.class), gone = mock(View.class);
        children.add(shown);
        children.add(gone);
        when(popup.isShowing()).thenReturn(true);
        when(popup.getHeight()).thenReturn(500);
        when(popup.getWidth()).thenReturn(700);
        when(shown.getBottom()).thenReturn(300);
        when(shown.getMeasuredHeight()).thenReturn(300);
        when(gone.getVisibility()).thenReturn(View.GONE);
        when(gone.getBottom()).thenReturn(900);
        settled(anchor);
        verify(popup, never()).update(any(View.class), anyInt(), anyInt(), anyInt(), anyInt());
        when(shown.getMeasuredWidth()).thenReturn(800);
        settled(anchor);
        verify(popup).update(anchor, 0, 0, 800, 500);
        // A menu of rows Twitch all left out wants nothing.
        when(shown.getVisibility()).thenReturn(View.GONE);
        assertNull(MessageMenu.wanted(popup));
    }

    @Test
    public void aMenuTheWindowKeepsShorterIsNotAskedAgain() {
        // Q12-R4: a window too small for the menu gave it less, and each layout asked again, so it was laid out again.
        View anchor = mock(View.class);
        View last = mock(View.class);
        children.add(last);
        when(popup.isShowing()).thenReturn(true);
        when(popup.getHeight()).thenReturn(500);
        when(popup.getWidth()).thenReturn(700);
        when(last.getBottom()).thenReturn(560);
        MessageMenu.Settler settler = settled(anchor);
        settler.run();
        settler.run();
        verify(popup, org.mockito.Mockito.times(1)).update(anchor, 0, 0, 700, 560 + MessageMenu.ROOM);
        // Its rows grow again: a new size is asked for.
        when(last.getBottom()).thenReturn(600);
        settler.run();
        verify(popup).update(anchor, 0, 0, 700, 600 + MessageMenu.ROOM);
    }

    @Test
    public void theMenuSettlesAgainAsItsRowsGrowAfterItShows() {
        // Q8-12: Twitch's rows grew from 115 to 127 pixels after the menu showed; settled once, the last row was cut.
        Switches.set(Features.CHAT_TRANSLATE, true);
        View anchor = mock(View.class);
        MessageMenu.ROWS.put(anchor, TranslateTest.seen("hola amigos"));
        when(popup.isShowing()).thenReturn(true);
        with(() -> MessageMenu.show(popup, anchor, 0, 0, 5));
        org.mockito.ArgumentCaptor<View.OnLayoutChangeListener> laid = org.mockito.ArgumentCaptor.forClass(View.OnLayoutChangeListener.class);
        verify(menu).addOnLayoutChangeListener(laid.capture());
        MessageMenu.Settler settler = (MessageMenu.Settler) laid.getValue();
        org.mockito.ArgumentCaptor<Runnable> turn = org.mockito.ArgumentCaptor.forClass(Runnable.class);
        verify(menu).post(turn.capture());
        turn.getValue().run();
        View last = children.get(children.size() - 1);
        when(popup.getHeight()).thenReturn(500);
        when(popup.getWidth()).thenReturn(700);
        when(last.getBottom()).thenReturn(560);
        // Q12-R4: a layout asks for a settling on the next turn, once, and measures nothing in the layout.
        org.mockito.Mockito.clearInvocations(last, popup, menu);
        settler.onLayoutChange(menu, 0, 0, 0, 0, 0, 0, 0, 0);
        settler.onLayoutChange(menu, 0, 0, 0, 0, 0, 0, 0, 0);
        verify(last, never()).measure(anyInt(), anyInt());
        verify(popup, never()).update(any(View.class), anyInt(), anyInt(), anyInt(), anyInt());
        verify(menu, org.mockito.Mockito.times(1)).post(settler);
        settler.run();
        verify(popup).update(anchor, 0, 0, 700, 560 + MessageMenu.ROOM);
        // Shown again, the last settling stops.
        with(() -> MessageMenu.show(popup, anchor, 0, 0, 5));
        verify(menu).removeOnLayoutChangeListener(settler);
        verify(menu).removeOnAttachStateChangeListener(settler);
        // Dismissed, the menu leaves the screen: the settler lets go of it at once.
        MessageMenu.Settler now = MessageMenu.SETTLING.get(menu).get();
        now.onViewAttachedToWindow(menu);
        now.onViewDetachedFromWindow(menu);
        verify(menu).removeOnLayoutChangeListener(now);
        assertNull(MessageMenu.SETTLING.get(menu));
        // Gone without leaving the window first, the next turn lets go of it too.
        with(() -> MessageMenu.show(popup, anchor, 0, 0, 5));
        MessageMenu.Settler later = MessageMenu.SETTLING.get(menu).get();
        when(popup.isShowing()).thenReturn(false);
        later.run();
        assertNull(MessageMenu.SETTLING.get(menu));
        // A settler stopped after another took the menu leaves the newer one.
        with(() -> MessageMenu.show(popup, anchor, 0, 0, 5));
        later.stop();
        assertSame(MessageMenu.SETTLING.get(menu).get().getClass(), MessageMenu.Settler.class);
        // A menu without the features' rows doesn't settle.
        Switches.set(Features.CHAT_TRANSLATE, false);
        with(() -> MessageMenu.show(popup, anchor, 0, 0, 5));
        assertNull(MessageMenu.SETTLING.get(menu));
        // A failure in a listener stops the menu's features, not Twitch's menu.
        org.mockito.Mockito.doThrow(new IllegalStateException("broken")).when(menu).post(any());
        new MessageMenu.Settler(popup, anchor, 0, 0).onLayoutChange(menu, 0, 0, 0, 0, 0, 0, 0, 0);
        assertTrue(Guard.failed(Features.CHAT_MESSAGE_MENU));
        Switches.reset();
        org.mockito.Mockito.doThrow(new IllegalStateException("broken")).when(menu).removeOnLayoutChangeListener(any());
        new MessageMenu.Settler(popup, anchor, 0, 0).onViewDetachedFromWindow(menu);
        assertTrue(Guard.failed(Features.CHAT_MESSAGE_MENU));
    }

    @Test
    public void aMenuThatCannotSettleIsShownAsIs() {
        Switches.set(Features.CHAT_TRANSLATE, true);
        View anchor = mock(View.class);
        MessageMenu.ROWS.put(anchor, TranslateTest.seen("hola amigos"));
        when(menu.post(any())).thenThrow(new IllegalStateException("broken"));
        with(() -> MessageMenu.show(popup, anchor, 0, 0, 5));
        verify(popup).showAsDropDown(eq(anchor), eq(0), anyInt(), eq(5));
        assertTrue(Guard.failed(Features.CHAT_MESSAGE_MENU));
    }

    @Test
    public void aMenuThatWouldBeCutUnderARowOpensOverIt() {
        View anchor = mock(View.class);
        when(anchor.getHeight()).thenReturn(80);
        doAnswer(call -> {
            android.graphics.Rect frame = call.getArgument(0);
            frame.top = 0;
            frame.bottom = 2000;
            return null;
        }).when(anchor).getWindowVisibleDisplayFrame(any());
        doAnswer(call -> {
            ((int[]) call.getArgument(0))[1] = 1500;
            return null;
        }).when(anchor).getLocationOnScreen(any());
        // 420 pixels below the row: a menu of 300 fits there, one of 600 goes over the row.
        assertEquals(0, MessageMenu.lift(anchor, 300));
        assertEquals(-(80 + 600), MessageMenu.lift(anchor, 600));
        // Near the top, with less room above, it stays under the row.
        doAnswer(call -> {
            ((int[]) call.getArgument(0))[1] = 200;
            return null;
        }).when(anchor).getLocationOnScreen(any());
        assertEquals(0, MessageMenu.lift(anchor, 3000));
    }

    @Test
    public void aMenuOfAnotherKindOrARowWithoutAMessageGetsNothing() {
        Switches.set(Features.CHAT_TRANSLATE, true);
        when(popup.getContentView()).thenReturn(mock(View.class));
        with(() -> MessageMenu.show(popup, mock(View.class), 0, 0, 0));
        when(popup.getContentView()).thenReturn(menu);
        with(() -> MessageMenu.show(popup, mock(View.class), 0, 0, 0));
        assertTrue(made.isEmpty());
        MessageMenu.patched = Patched.parse("{\"twitch\":\"32.2.0\",\"applied\":{\"chat.message_menu\":[]},\"skipped\":{}}");
        View anchor = mock(View.class);
        MessageMenu.ROWS.put(anchor, TranslateTest.seen("hola amigos"));
        with(() -> MessageMenu.show(popup, anchor, 0, 0, 0));
        assertTrue(made.isEmpty());
        when(popup.getContentView()).thenThrow(new IllegalStateException("broken"));
        MessageMenu.show(popup, anchor, 0, 0, 0);
        assertTrue(Guard.failed(Features.CHAT_MESSAGE_MENU));
        verify(popup, org.mockito.Mockito.times(4)).showAsDropDown(any(), anyInt(), anyInt(), anyInt());
        // Read from the ledger itself, which names no feature off the device.
        MessageMenu.patched = null;
        assertFalse(MessageMenu.applied(Features.CHAT_TRANSLATE));
        verify(row, never()).findViewById(anyInt());
    }

    @Test
    public void aFeatureWhoseRowsFailStopsAloneAndTheOthersRowsStay() {
        MessageMenu.patched = Patched.parse("{\"twitch\":\"32.2.0\",\"applied\":{\"chat.message_menu\":[],\"chat.translate\":[],\"chat.search\":[]},\"skipped\":{}}");
        Switches.set(Features.CHAT_TRANSLATE, true);
        Switches.set(Features.CHAT_SEARCH, true);
        View twitchs = mock(View.class);
        children.add(twitchs);
        View anchor = mock(View.class);
        MessageMenu.ROWS.put(anchor, TranslateTest.seen("hola amigos"));
        // The search's rows can't be made: Translate's row still goes in.
        try (MockedStatic<ChatSearch> search = mockStatic(ChatSearch.class, CALLS_REAL_METHODS)) {
            search.when(() -> ChatSearch.rows(any(MessageMenu.Seen.class), any(Context.class))).thenThrow(new IllegalStateException("broken"));
            with(() -> MessageMenu.show(popup, anchor, 0, 0, 5));
        }
        assertTrue(Guard.failed(Features.CHAT_SEARCH));
        assertFalse(Guard.failed(Features.CHAT_TRANSLATE));
        assertFalse(Guard.failed(Features.CHAT_MESSAGE_MENU));
        assertEquals(2, children.size());
        // Stopped, the search adds nothing, and isn't asked again.
        with(() -> MessageMenu.show(popup, anchor, 0, 0, 5));
        assertEquals(2, made.size());
    }

    @Test
    public void aRowThatCannotBeMadeStopsItsFeatureAndItsOtherRows() {
        MessageMenu.patched = Patched.parse("{\"twitch\":\"32.2.0\",\"applied\":{\"chat.message_menu\":[],\"chat.translate\":[],\"chat.search\":[]},\"skipped\":{}}");
        Switches.set(Features.CHAT_TRANSLATE, true);
        Switches.set(Features.CHAT_SEARCH, true);
        View anchor = mock(View.class);
        MessageMenu.ROWS.put(anchor, TranslateTest.seen("hola amigos"));
        // Translate's row is the first made; the search's first one fails, so its second is not made.
        with(bridges -> bridges.when(() -> MessageMenu.rowText(any(), any())).thenAnswer(call -> {
            if (made.size() == 2) throw new IllegalStateException("broken");
            return null;
        }), () -> MessageMenu.show(popup, anchor, 0, 0, 5));
        assertEquals(2, made.size());
        assertEquals(1, children.size());
        assertTrue(Guard.failed(Features.CHAT_SEARCH));
        assertFalse(Guard.failed(Features.CHAT_TRANSLATE));
        assertFalse(Guard.failed(Features.CHAT_MESSAGE_MENU));
        // No feature's row going in, the menu keeps its own size.
        Guard.failed(Features.CHAT_TRANSLATE, new IllegalStateException("stopped"));
        children.clear();
        with(() -> MessageMenu.show(popup, anchor, 0, 0, 5));
        assertTrue(children.isEmpty());
        verify(popup).setWidth(600);
    }

    @Test
    public void theMenuIsNeverWiderThanTheScreen() {
        Switches.set(Features.CHAT_TRANSLATE, true);
        context.getResources().getDisplayMetrics().widthPixels = 650;
        View anchor = mock(View.class);
        MessageMenu.ROWS.put(anchor, TranslateTest.seen("hola amigos"));
        with(() -> MessageMenu.show(popup, anchor, 0, 0, 5));
        verify(popup).setWidth(650);
        // Twitch's own width stays when it is wider.
        context.getResources().getDisplayMetrics().widthPixels = 500;
        with(() -> MessageMenu.show(popup, anchor, 0, 0, 5));
        verify(popup, org.mockito.Mockito.atLeastOnce()).setWidth(600);
    }

    @Test
    public void aMenuThatCannotBePlacedOpensWhereTwitchSaysAndGetsItsOwnBackOnceStopped() {
        Switches.set(Features.CHAT_TRANSLATE, true);
        View twitchs = mock(View.class);
        children.add(twitchs);
        View anchor = mock(View.class);
        org.mockito.Mockito.doThrow(new IllegalStateException("broken")).when(anchor).getWindowVisibleDisplayFrame(any());
        MessageMenu.ROWS.put(anchor, TranslateTest.seen("hola amigos"));
        with(() -> MessageMenu.show(popup, anchor, 0, 7, 5));
        verify(popup).showAsDropDown(anchor, 0, 7, 5);
        verify(menu, never()).post(any());
        assertTrue(Guard.failed(Features.CHAT_MESSAGE_MENU));
        when(made.get(0).getTag()).thenReturn(MessageMenu.MARK);
        // Stopped, the next showing takes the rows away and gives the size back.
        with(() -> MessageMenu.show(popup, anchor, 0, 7, 5));
        assertEquals(Arrays.asList(twitchs), children);
        verify(popup).setWidth(600);
        verify(popup).setHeight(300);
        assertEquals(1, made.size());
    }

    @Test
    public void aDeletedMessageIsHiddenUnlessDeletedMessagesShowsIt() {
        MessageMenu.patched = Patched.parse("{\"twitch\":\"32.2.0\",\"applied\":{\"chat.message_menu\":[],\"chat.search\":[],\"chat.deleted_messages\":[]},\"skipped\":{}}");
        Switches.set(Features.CHAT_SEARCH, true);
        Switches.set(Features.CHAT_DELETED_MESSAGES, false);
        Message message = new Message("sora", "TextToken(text=hola" + ChatTextTest.FLAGS + ")");
        ChatSearch.keep(new MessageMenu.Seen("id-1", "sora", "Sora", "hola", "hola", null, 0));
        with(bridges -> bridges.when(() -> MessageMenu.deletedOf(any())).thenReturn(true), () -> MessageMenu.bound("holder", message));
        assertTrue(MessageMenu.ROWS.get(row).hidden);
        assertTrue(ChatSearch.KEPT_MESSAGES.isEmpty());
        // Kept by chat.deleted_messages, it shows, and stays in the search.
        Switches.set(Features.CHAT_DELETED_MESSAGES, true);
        ChatSearch.keep(new MessageMenu.Seen("id-1", "sora", "Sora", "hola", "hola", null, 0));
        with(bridges -> bridges.when(() -> MessageMenu.deletedOf(any())).thenReturn(true), () -> MessageMenu.bound("holder", message));
        assertFalse(MessageMenu.ROWS.get(row).hidden);
        assertEquals(1, ChatSearch.KEPT_MESSAGES.size());
        Guard.failed(Features.CHAT_DELETED_MESSAGES, new IllegalStateException("stopped"));
        assertFalse(MessageMenu.deletedShown());
        // Not deleted, it shows.
        with(() -> MessageMenu.bound("holder", message));
        assertFalse(MessageMenu.ROWS.get(row).hidden);
        // Without the search in, nothing is told to it.
        MessageMenu.patched = Patched.parse("{\"twitch\":\"32.2.0\",\"applied\":{\"chat.message_menu\":[]},\"skipped\":{}}");
        with(bridges -> bridges.when(() -> MessageMenu.deletedOf(any())).thenReturn(true), () -> MessageMenu.bound("holder", message));
        assertEquals(1, ChatSearch.KEPT_MESSAGES.size());
        assertFalse(MessageMenu.deletedOf("item"));
    }

    @Test
    public void stoppedOrNotInTheRowsAreNotNoted() {
        Message message = new Message("sora", "TextToken(text=hola" + ChatTextTest.FLAGS + ")");
        Guard.failed(Features.CHAT_MESSAGE_MENU, new IllegalStateException("stopped"));
        with(() -> MessageMenu.bound("holder", message));
        assertTrue(MessageMenu.ROWS.isEmpty());
        Switches.reset();
        MessageMenu.patched = Patched.parse("{\"twitch\":\"32.2.0\",\"applied\":{},\"skipped\":{}}");
        with(() -> MessageMenu.bound("holder", message));
        assertTrue(MessageMenu.ROWS.isEmpty());
    }

    @Test
    public void addedMenuRowsAllowTwoLinesAndSenderColorTagIsParsed() {
        ViewGroup group = mock(ViewGroup.class);
        TextView label = mock(TextView.class);
        View other = mock(View.class);
        ViewGroup.LayoutParams lp = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
        when(label.getLayoutParams()).thenReturn(lp);
        when(group.getChildCount()).thenReturn(2);
        when(group.getChildAt(0)).thenReturn(other);
        when(group.getChildAt(1)).thenReturn(label);
        MessageMenu.wrapRow(group);
        assertEquals(ViewGroup.LayoutParams.WRAP_CONTENT, lp.width);
        verify(label).setLayoutParams(lp);
        verify(label).setSingleLine(false);
        verify(label).setMaxLines(2);
        MessageMenu.wrapRow(other);

        assertEquals(0xFF1E90FF, MessageMenu.colorOf("#1E90FF"));
        assertEquals(0, MessageMenu.colorOf(null));
        assertEquals(0, MessageMenu.colorOf("1E90FF"));
        assertEquals(0, MessageMenu.colorOf("#GGGGGG"));
    }
}
