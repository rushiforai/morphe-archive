package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyChar;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.util.DisplayMetrics;
import android.text.SpannableStringBuilder;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;
import io.github.sabopura.violatv.chat.MentionsTest.Message;

/** chat.streamer_notes: which live messages are kept, per channel, and the bar over the live chat that shows them. */
public class StreamerNotesTest {
    private final List<List<?>> added = new ArrayList<>();
    private final View list = mock(View.class);
    private final FrameLayout parent = mock(FrameLayout.class);
    private final Context context = mock(Context.class);
    private final Configuration configuration = new Configuration();
    private final List<View> children = new ArrayList<>();

    @Before
    public void chat() {
        Switches.reset();
        forget();
        Switches.set(Features.CHAT_STREAMER_NOTES, true);
        Resources resources = mock(Resources.class);
        when(resources.getDisplayMetrics()).thenReturn(new DisplayMetrics());
        when(resources.getConfiguration()).thenReturn(configuration);
        when(context.getResources()).thenReturn(resources);
        when(list.getContext()).thenReturn(context);
        when(list.getParent()).thenReturn(parent);
        when(list.isAttachedToWindow()).thenReturn(true);
        org.mockito.Mockito.doAnswer(call -> children.add(call.getArgument(0))).when(parent).addView(any(View.class), any(ViewGroup.LayoutParams.class));
        when(parent.getChildCount()).thenAnswer(call -> children.size());
        when(parent.getChildAt(org.mockito.ArgumentMatchers.anyInt())).thenAnswer(call -> children.get((int) call.getArgument(0)));
        children.add(list);
    }

    @After
    public void reset() {
        Switches.reset();
        forget();
    }

    /** No notes, lists or channel. */
    private static void forget() {
        StreamerNotes.NOTES.clear();
        StreamerNotes.LISTS.clear();
        StreamerNotes.room = null;
        StreamerNotes.open = false;
    }

    /** A message in [room] from [from] with [badges] (and more tags as name, value pairs) that says [text]. */
    private static Message message(String id, String room, String from, String badges, String text, String... tags) {
        Message message = new Message(id, from, "TextToken(text=" + text + "" + ChatTextTest.FLAGS + ")");
        if (room != null) message.tags.put("room-id", room);
        if (badges != null) message.tags.put("badges", badges);
        for (int i = 0; i < tags.length; i += 2) message.tags.put(tags[i], tags[i + 1]);
        return message;
    }

    /** Runs [action] with the bridges reading Message objects (a row is its Message), and the adapter noting what it gets. */
    private void with(Runnable action) {
        try (MockedStatic<StreamerNotes> notes = mockStatic(StreamerNotes.class, CALLS_REAL_METHODS);
             MockedConstruction<SpannableStringBuilder> builders = mockConstruction(SpannableStringBuilder.class, (builder, made) -> {
                 StringBuilder text = new StringBuilder();
                 when(builder.append(any(CharSequence.class))).thenAnswer(call -> {
                     text.append((CharSequence) call.getArgument(0));
                     return builder;
                 });
                 when(builder.append(anyChar())).thenAnswer(call -> {
                     text.append((char) call.getArgument(0));
                     return builder;
                 });
                 when(builder.length()).thenAnswer(call -> text.length());
                 when(builder.toString()).thenAnswer(call -> text.toString());
             })) {
            notes.when(() -> StreamerNotes.add(any(), any())).thenAnswer(call -> {
                List<?> rows = call.getArgument(1);
                if (rows.contains("broken") && added.stream().noneMatch(r -> r.contains("broken"))) {
                    added.add(rows);
                    throw new IllegalStateException("once");
                }
                return added.add(rows);
            });
            notes.when(() -> StreamerNotes.makerOf(any())).thenAnswer(call -> call.getArgument(0));
            notes.when(() -> StreamerNotes.messageOf(any())).thenAnswer(call -> {
                if (!(call.getArgument(0) instanceof Message)) throw new ClassCastException("another lambda");
                return call.getArgument(0);
            });
            notes.when(() -> StreamerNotes.idOf(any())).thenAnswer(call -> ((Message) call.getArgument(0)).id);
            notes.when(() -> StreamerNotes.tagsOf(any())).thenAnswer(call -> {
                Message message = call.getArgument(0);
                if (message.tags.containsKey("throws")) throw new IllegalStateException("bad tags");
                return "no tags".equals(message.id) ? null : message.tags;
            });
            notes.when(() -> StreamerNotes.senderOf(any())).thenAnswer(call -> ((Message) call.getArgument(0)).from);
            notes.when(() -> StreamerNotes.tokensOf(any())).thenAnswer(call -> ((Message) call.getArgument(0)).tokens);
            notes.when(() -> StreamerNotes.usernameOf(any())).thenAnswer(call -> "anonymous".equals(call.getArgument(0)) ? null : call.getArgument(0));
            notes.when(() -> StreamerNotes.displayNameOf(any())).thenAnswer(call -> {
                String from = call.getArgument(0);
                return from.equals("haruka_tv") ? "はるか" : from.equals("kenji_mod") ? "" : null;
            });
            action.run();
        }
    }

    private static List<String> ids() {
        List<String> ids = new ArrayList<>();
        for (StreamerNotes.Note note : StreamerNotes.NOTES) ids.add(note.id);
        return ids;
    }

    @Test
    public void theStreamersAndModeratorsMessagesAreKeptNewestFirstAndBotsAreNot() {
        with(() -> {
            StreamerNotes.list(list, null);
            StreamerNotes.rows("adapter", Arrays.asList(
                    message("1", "77", "haruka_tv", "broadcaster/1,subscriber/12", "hello"),
                    message("2", "77", "kenji_mod", "vip/1,moderator/1", "rules in the panels"),
                    message("3", "77", "aoi", null, "hi", "mod", "1"),
                    message("4", "77", "Nightbot", "moderator/1", "!uptime"),
                    message("5", "77", "sora", "subscriber/3", "lol"),
                    message("6", "77", "sora", null, "lol"),
                    message(null, "77", "haruka_tv", "broadcaster/1", "no ID"),
                    message("no tags", "77", "haruka_tv", "broadcaster/1", "x"),
                    "a notice row"));
            assertEquals(Arrays.asList("3", "2", "1"), ids());
            assertEquals("はるか", StreamerNotes.NOTES.get(2).name);
            assertEquals("kenji_mod", StreamerNotes.NOTES.get(1).name);
            assertTrue(StreamerNotes.NOTES.get(2).streamer);
            assertFalse(StreamerNotes.NOTES.get(1).streamer);
            StreamerNotes.rows("adapter", Collections.singletonList(message("1", "77", "haruka_tv", "broadcaster/1", "hello")));
            assertEquals(3, StreamerNotes.NOTES.size());
            verify(parent, times(1)).addView(any(View.class), any(ViewGroup.LayoutParams.class));
        });
        assertEquals(2, added.size());
    }

    @Test
    public void aLongNoteIsCutAtTwitchsLimitNeverInsideAnEmoji() {
        // Q6-V10: a plain substring in place of the cut passed every test, leaving half an emoji at the end.
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < ChatText.LONGEST - 1; i++) text.append('a');
        text.append("😀😀");
        with(() -> {
            StreamerNotes.list(list, null);
            StreamerNotes.rows("adapter", Collections.singletonList(message("1", "77", "haruka_tv", "broadcaster/1", text.toString())));
            assertEquals(ChatText.LONGEST - 1, StreamerNotes.NOTES.get(0).text.length());
        });
    }

    @Test
    public void moderatorsCanBeLeftOutAndAStreamerWithoutANameIsBlank() {
        Switches.tick(Features.CHECK_CHAT_STREAMER_NOTES_MODERATORS, false);
        with(() -> {
            StreamerNotes.rows("adapter", Arrays.asList(
                    message("1", "77", "kenji_mod", "moderator/1", "rules"),
                    message("2", "77", "anonymous", "broadcaster/1", "?"),
                    message("3", null, null, "broadcaster/1", "!")));
            assertEquals(Arrays.asList("3", "2"), ids());
            assertEquals("", StreamerNotes.NOTES.get(0).name);
            assertEquals("", StreamerNotes.NOTES.get(1).name);
        });
    }

    @Test
    public void aReplyCarriesTheMessageItAnswers() {
        with(() -> {
            StreamerNotes.rows("adapter", Arrays.asList(
                    message("1", "77", "haruka_tv", "broadcaster/1", "yes!", "reply-parent-msg-body", "are you live tomorrow?",
                            "reply-parent-display-name", "sora"),
                    message("2", "77", "haruka_tv", "broadcaster/1", "ok", "reply-parent-msg-body", "gg", "reply-parent-display-name", ""),
                    message("3", "77", "haruka_tv", "broadcaster/1", "hm", "reply-parent-msg-body", "")));
            assertEquals("gg", StreamerNotes.NOTES.get(1).answers);
            assertEquals("sora: are you live tomorrow?", StreamerNotes.NOTES.get(2).answers);
            assertNull(StreamerNotes.NOTES.get(0).answers);
            StreamerNotes.Note reply = StreamerNotes.NOTES.get(2);
            assertEquals("↪ sora: are you live tomorrow?\n● haruka_tv: yes!", StreamerNotes.line(
                    new StreamerNotes.Note("1", "haruka_tv", true, "yes!", reply.answers), true, 0, 0).toString());
            assertEquals("● はるか ↪: yes!", StreamerNotes.line(reply, false, 0, 0).toString());
            assertEquals("● kenji: hi", StreamerNotes.line(new StreamerNotes.Note("9", "kenji", false, "hi", null), true, 0, 0).toString());
        });
    }

    @Test
    public void aReplyThreadsOldRepliesAreNoNewNotes() {
        with(() -> {
            for (int i = 0; i < StreamerNotes.KEPT; i++) {
                StreamerNotes.rows("adapter", Collections.singletonList(message("m" + i, "77", "haruka_tv", "broadcaster/1", "n" + i,
                        "tmi-sent-ts", String.valueOf(1_800_000_000_000L + i * 1_000L))));
            }
            // The thread's screen opens: the streamer's reply of ten minutes ago comes, older than every note kept.
            StreamerNotes.rows("adapter", Collections.singletonList(message("old", "77", "haruka_tv", "broadcaster/1", "an old reply",
                    "tmi-sent-ts", String.valueOf(1_800_000_000_000L - 600_000L))));
            assertFalse(ids().contains("old"));
            assertEquals("m" + (StreamerNotes.KEPT - 1), StreamerNotes.NOTES.get(0).id);
            // One older than the newest but newer than others takes its place among them; a new one comes first.
            StreamerNotes.rows("adapter", Collections.singletonList(message("mid", "77", "haruka_tv", "broadcaster/1", "a reply",
                    "tmi-sent-ts", String.valueOf(1_800_000_000_000L + (StreamerNotes.KEPT - 2) * 1_000L + 500))));
            assertEquals("mid", StreamerNotes.NOTES.get(1).id);
            StreamerNotes.rows("adapter", Collections.singletonList(message("new", "77", "haruka_tv", "broadcaster/1", "now",
                    "tmi-sent-ts", String.valueOf(1_800_000_000_000L + 3_600_000L))));
            assertEquals("new", StreamerNotes.NOTES.get(0).id);
        });
    }

    @Test
    public void anotherChannelEmptiesTheNotesAndOnlyTheLastOnesAreKept() {
        with(() -> {
            for (int i = 0; i < StreamerNotes.KEPT + 5; i++) {
                StreamerNotes.rows("adapter", Collections.singletonList(message("m" + i, "77", "haruka_tv", "broadcaster/1", "n" + i)));
            }
            assertEquals(StreamerNotes.KEPT, StreamerNotes.NOTES.size());
            assertEquals("m" + (StreamerNotes.KEPT + 4), StreamerNotes.NOTES.get(0).id);
            StreamerNotes.rows("adapter", Collections.singletonList(message("x", "88", "sora", null, "hi")));
            assertTrue(StreamerNotes.NOTES.isEmpty());
            StreamerNotes.rows("adapter", Collections.singletonList(message("y", "99", "aoi", null, "hi")));
            assertTrue(StreamerNotes.NOTES.isEmpty());
        });
    }

    @Test
    public void switchedOffTheNotesGoAndTheBarHides() {
        with(() -> {
            StreamerNotes.list(list, null);
            StreamerNotes.rows("adapter", Collections.singletonList(message("1", "77", "haruka_tv", "broadcaster/1", "hello")));
            Switches.set(Features.CHAT_STREAMER_NOTES, false);
            StreamerNotes.rows("adapter", Collections.singletonList(message("2", "77", "haruka_tv", "broadcaster/1", "again")));
            assertTrue(StreamerNotes.NOTES.isEmpty());
            StreamerNotes.rows("adapter", Collections.singletonList(message("3", "77", "haruka_tv", "broadcaster/1", "and again")));
            assertTrue(StreamerNotes.NOTES.isEmpty());
        });
        assertEquals(3, added.size());
    }

    @Test
    public void theBarOpensClosesAndIsAddedOnlyOverAnAttachedFrame() {
        configuration.uiMode = Configuration.UI_MODE_NIGHT_YES;
        View detached = mock(View.class);
        View unframed = mock(View.class);
        when(unframed.getParent()).thenReturn(mock(ViewGroup.class));
        when(detached.getParent()).thenReturn(parent);
        with(() -> {
            StreamerNotes.list(list, null);
            StreamerNotes.list(detached, null);
            StreamerNotes.list(unframed, null);
            StreamerNotes.show();
            verify(parent, never()).addView(any(View.class), any(ViewGroup.LayoutParams.class));
            for (int i = 0; i < StreamerNotes.SHOWN + 2; i++) {
                StreamerNotes.rows("adapter", Collections.singletonList(message("m" + i, "77", "haruka_tv", "broadcaster/1", "n" + i)));
            }
            StreamerNotes.Bar.click(StreamerNotes::toggle);
            StreamerNotes.Bar.click(StreamerNotes::toggle);
            StreamerNotes.Bar.click(StreamerNotes::toggle);
            StreamerNotes.Bar.click(StreamerNotes::close);
            assertTrue(StreamerNotes.NOTES.isEmpty());
            verify(parent, times(1)).addView(any(View.class), any(ViewGroup.LayoutParams.class));
            StreamerNotes.Bar.click(() -> {
                throw new IllegalStateException("tap");
            });
            assertTrue(Guard.failed(Features.CHAT_STREAMER_NOTES));
        });
    }

    @Test
    public void twitchsFailingCallsGoOnToTwitchOnceAndTheFeaturesFailuresStopIt() {
        View.OnTouchListener touch = mock(View.OnTouchListener.class);
        doThrow(new IllegalStateException("once")).doNothing().when(list).setOnTouchListener(touch);
        with(() -> {
            try {
                StreamerNotes.list(list, touch);
                fail("Twitch's own error is Twitch's");
            } catch (IllegalStateException twitchs) {
                assertEquals("once", twitchs.getMessage());
            }
            verify(list, times(1)).setOnTouchListener(touch);
            try {
                StreamerNotes.rows("adapter", Collections.singletonList("broken"));
                fail("Twitch's own error is Twitch's");
            } catch (IllegalStateException twitchs) {
                assertEquals("once", twitchs.getMessage());
            }
            assertEquals(1, added.size());
            assertFalse(Guard.failed(Features.CHAT_STREAMER_NOTES));
            // The feature's own failures, after Twitch's call was made once.
            View unkept = new View(context) {
                @Override
                public int hashCode() {
                    throw new IllegalStateException("no hash");
                }
            };
            StreamerNotes.list(unkept, touch);
            assertTrue(Guard.failed(Features.CHAT_STREAMER_NOTES));
            Switches.reset();
            Switches.set(Features.CHAT_STREAMER_NOTES, true);
            StreamerNotes.rows("adapter", Collections.singletonList(message("1", "77", "haruka_tv", "broadcaster/1", "boom", "throws", "")));
            assertEquals(2, added.size());
            assertTrue(Guard.failed(Features.CHAT_STREAMER_NOTES));
        });
        doNothing().when(list).setOnTouchListener(touch);
    }

    @Test
    public void inASharedChatOnlyThisChannelsStreamerAndModeratorsAreKept() {
        with(() -> {
            StreamerNotes.rows("adapter", Arrays.asList(
                    message("1", "77", "haruka_tv", "broadcaster/1", "mine", "user-id", "77", "source-room-id", "77"),
                    message("2", "77", "guest_tv", "broadcaster/1", "a guest's", "user-id", "88", "source-room-id", "88"),
                    message("3", "77", "guest_mod", "moderator/1", "a guest's moderator", "user-id", "89", "source-room-id", "88", "mod", "1"),
                    message("4", "77", "kenji_mod", "moderator/1", "this channel's moderator", "user-id", "90", "source-room-id", "77"),
                    message("5", "77", "someone", "broadcaster/1", "not the channel's", "user-id", "91"),
                    message("6", "77", "haruka_tv", null, "no badge", "user-id", "77"),
                    message("7", "77", "haruka_tv", "broadcaster/1", "no user ID")));
            assertEquals(Arrays.asList("7", "6", "4", "1"), ids());
            assertTrue(StreamerNotes.NOTES.get(0).streamer);
            assertTrue(StreamerNotes.NOTES.get(1).streamer);
            assertFalse(StreamerNotes.NOTES.get(2).streamer);
            assertEquals("77", StreamerNotes.room);
        });
    }

    @Test
    public void switchedOffTheBarHidesBeforeTheNextFrameThoughTheChatIsQuiet() {
        ViewTreeObserver observer = mock(ViewTreeObserver.class);
        with(() -> {
            StreamerNotes.list(list, null);
            StreamerNotes.rows("adapter", Collections.singletonList(message("1", "77", "haruka_tv", "broadcaster/1", "hello")));
            StreamerNotes.Bar.click(StreamerNotes::toggle);
            StreamerNotes.Bar.Card card = spy((StreamerNotes.Bar.Card) children.get(1));
            doReturn(observer).when(card).getViewTreeObserver();
            card.onAttachedToWindow();
            ArgumentCaptor<ViewTreeObserver.OnPreDrawListener> frame = ArgumentCaptor.forClass(ViewTreeObserver.OnPreDrawListener.class);
            verify(observer).addOnPreDrawListener(frame.capture());
            // On, a frame leaves the notes.
            assertTrue(frame.getValue().onPreDraw());
            assertEquals(1, StreamerNotes.NOTES.size());
            assertTrue(StreamerNotes.open);
            // Off, no message comes, and the next frame takes them away.
            Switches.set(Features.CHAT_STREAMER_NOTES, false);
            assertTrue(frame.getValue().onPreDraw());
            assertTrue(StreamerNotes.NOTES.isEmpty());
            assertFalse(StreamerNotes.open);
            assertTrue(frame.getValue().onPreDraw());
            // On again, nothing old comes back.
            Switches.set(Features.CHAT_STREAMER_NOTES, true);
            assertTrue(frame.getValue().onPreDraw());
            StreamerNotes.show();
            assertTrue(StreamerNotes.NOTES.isEmpty());
            card.onDetachedFromWindow();
            verify(observer).removeOnPreDrawListener(frame.getValue());
            // A feature that stopped lets them go too.
            StreamerNotes.rows("adapter", Collections.singletonList(message("2", "77", "haruka_tv", "broadcaster/1", "again")));
            assertEquals(1, StreamerNotes.NOTES.size());
            Guard.failed(Features.CHAT_STREAMER_NOTES, new IllegalStateException("stopped"));
            frame.getValue().onPreDraw();
            assertTrue(StreamerNotes.NOTES.isEmpty());
        });
    }

    @Test
    public void theBridgesAreEmptyUntilThePatchFillsThem() {
        StreamerNotes.add("adapter", Collections.emptyList());
        assertNull(StreamerNotes.makerOf("row"));
        assertNull(StreamerNotes.messageOf("maker"));
        assertNull(StreamerNotes.idOf("message"));
        Map<?, ?> tags = StreamerNotes.tagsOf("message");
        assertNull(tags);
        assertNull(StreamerNotes.senderOf("message"));
        assertNull(StreamerNotes.tokensOf("message"));
        assertNull(StreamerNotes.usernameOf("sender"));
        assertNull(StreamerNotes.displayNameOf("sender"));
        assertNull(StreamerNotes.message("row"));
        assertFalse(StreamerNotes.note(null));
    }
}
