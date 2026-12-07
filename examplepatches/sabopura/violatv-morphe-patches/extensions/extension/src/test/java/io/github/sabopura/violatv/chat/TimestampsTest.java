package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import android.text.SpannableStringBuilder;
import android.text.SpannedString;
import android.text.style.ImageSpan;

import java.util.ArrayList;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** E6: a live line without Twitch's time gets the time its message was sent, the same at every bind; other lines keep Twitch's look. */
public class TimestampsTest {
    @Before
    @After
    public void reset() {
        Switches.reset();
    }

    /** Joins [text] for [group], with the bridge saying whether Twitch gave the group a time. */
    private SpannedString join(SpannedString text, Object group, List<String> appended) {
        return join(text, group, null, appended);
    }

    /** When each live message (here, its maker) was sent, in seconds. */
    private static final java.util.Map<Object, Long> SECONDS = new java.util.HashMap<>();
    /** Whether the patch hooked the live line's maker (it does on the Twitch versions ViolaTV supports). */
    private int sentKnown = 1;

    /** As join, with [made] (a maker) making [group] first. */
    private SpannedString join(SpannedString text, Object group, Object made, List<String> appended) {
        try (MockedStatic<Timestamps> stamps = mockStatic(Timestamps.class, CALLS_REAL_METHODS);
             MockedConstruction<SpannableStringBuilder> builders = mockConstruction(SpannableStringBuilder.class, (builder, context) -> {
                 when(builder.append(any(CharSequence.class))).thenAnswer(call -> {
                     appended.add(String.valueOf((Object) call.getArgument(0)));
                     return builder;
                 });
                 when(builder.append(org.mockito.ArgumentMatchers.anyChar())).thenReturn(builder);
             });
             MockedConstruction<SpannedString> texts = mockConstruction(SpannedString.class)) {
            stamps.when(() -> Timestamps.messageOf(any())).thenAnswer(call -> {
                Object maker = call.getArgument(0);
                if ("replay".equals(maker)) throw new ClassCastException("another lambda");
                return maker;
            });
            stamps.when(() -> Timestamps.secondsOf(any())).thenAnswer(call -> {
                if ("brokenMessage".equals(call.getArgument(0))) throw new IllegalStateException("a newer Twitch");
                return SECONDS.get(call.getArgument(0));
            });
            stamps.when(Timestamps::sentKnown).thenAnswer(call -> sentKnown);
            if (made != null) Timestamps.made(group, made);
            stamps.when(() -> Timestamps.timestampOf(any())).thenAnswer(call -> {
                if ("broken".equals(call.getArgument(0))) throw new IllegalStateException("a newer Twitch");
                return "history".equals(call.getArgument(0)) ? "12:00" : null;
            });
            return Timestamps.joined(text, group);
        }
    }

    private static SpannedString plain() {
        SpannedString text = mock(SpannedString.class);
        when(text.getSpans(anyInt(), anyInt(), org.mockito.ArgumentMatchers.eq(ImageSpan.class))).thenReturn(new ImageSpan[0]);
        return text;
    }

    @Test
    public void aLiveLineGetsTheTimeItsMessageWasSentAtEveryBind() {
        SpannedString text = plain();
        List<String> appended = new ArrayList<>();
        long sent = 1_796_000_000L;
        Object message = "message";
        SECONDS.put(message, sent);
        assertSame(text, join(text, new Object(), message, appended));
        assertTrue(appended.isEmpty());
        Switches.set(Features.CHAT_TIMESTAMPS, true);
        // Twitch makes the line's group anew at each bind (scrolled back, turned, a long press): the time stays the sent one.
        join(text, new Object(), message, appended);
        join(text, new Object(), message, appended);
        String time = new java.text.SimpleDateFormat("H:mm", java.util.Locale.ROOT).format(new java.util.Date(sent * 1000));
        assertEquals(java.util.Arrays.asList(time, time), appended.stream().filter(a -> a.matches("\\d{1,2}:\\d{2}")).collect(java.util.stream.Collectors.toList()));
        appended.clear();
        // Q8-10: a line no live message made (a video's chat replay) keeps Twitch's look, as one of another lambda.
        assertSame(text, join(text, new Object(), appended));
        assertSame(text, join(text, new Object(), "replay", appended));
        // A line Twitch gave a time keeps Twitch's look.
        Object history = "history";
        assertSame(text, join(text, history, message, appended));
        assertTrue(appended.isEmpty());
        assertNull(join(null, new Object(), message, appended));
        assertNull(Timestamps.made(null, message));
        assertFalse(Guard.failed(Features.CHAT_TIMESTAMPS));
    }

    @Test
    public void theViewersOwnMessageGetsTheTimeItWasFirstShownAtEveryBind() {
        // Q12-R3: the viewer's own message shows before Twitch hears it back, without its time, and got none.
        Switches.set(Features.CHAT_TIMESTAMPS, true);
        java.util.function.LongSupplier before = Timestamps.clock;
        long[] now = {1_796_000_000_000L};
        Timestamps.clock = () -> now[0];
        try {
            SpannedString text = plain();
            List<String> appended = new ArrayList<>();
            Object own = new Object();
            join(text, new Object(), own, appended);
            now[0] += 120_000;
            join(text, new Object(), own, appended);
            String time = new java.text.SimpleDateFormat("H:mm", java.util.Locale.ROOT).format(new java.util.Date(1_796_000_000_000L));
            assertEquals(java.util.Arrays.asList(time, time), appended.stream().filter(a -> a.matches("\\d{1,2}:\\d{2}")).collect(java.util.stream.Collectors.toList()));
        } finally {
            Timestamps.clock = before;
        }
        assertFalse(Guard.failed(Features.CHAT_TIMESTAMPS));
    }

    @Test
    public void twoEqualGroupsAreTwoLines() {
        // Q12-R3: Twitch's span group is a data class; a map by equality gave a line the time of another equal one.
        Switches.set(Features.CHAT_TIMESTAMPS, true);
        SpannedString text = plain();
        List<String> appended = new ArrayList<>();
        SECONDS.put("sent", 1_796_000_000L);
        join(text, new String("group"), "sent", appended);
        appended.clear();
        assertSame("an equal group no live message made keeps Twitch's look", text, join(text, new String("group"), appended));
        assertTrue(appended.isEmpty());
    }

    /**
     * A newer Twitch where the patch can't find the live line's maker: a line without a time gets the time it was first
     * joined, as in 1.0.0, rather than no time at all (QA 1.1.0, Q11).
     */
    @Test
    public void withoutTheMakerALineGetsTheTimeItWasFirstJoined() {
        Switches.set(Features.CHAT_TIMESTAMPS, true);
        sentKnown = 0;
        Timestamps.clock = () -> 1_796_000_000_000L;
        try {
            SpannedString text = plain();
            List<String> appended = new ArrayList<>();
            Object group = new Object();
            join(text, group, appended);
            Timestamps.clock = () -> 1_796_000_600_000L;
            join(text, group, appended);
            String time = new java.text.SimpleDateFormat("H:mm", java.util.Locale.ROOT).format(new java.util.Date(1_796_000_000_000L));
            assertEquals(java.util.Arrays.asList(time, time), appended.stream().filter(a -> a.matches("\\d{1,2}:\\d{2}")).collect(java.util.stream.Collectors.toList()));
            appended.clear();
            assertSame("a line Twitch gave a time keeps Twitch's look", text, join(text, "history", appended));
            assertEquals(0, Timestamps.sentKnown());
        } finally {
            Timestamps.clock = System::currentTimeMillis;
        }
    }

    /** Q11b-9: as in 1.0.0, a line Twitch gave a time takes no time of its own: nothing is noted for it. */
    @Test
    public void withoutTheMakerALineWithTwitchsTimeNotesNothing() {
        Switches.set(Features.CHAT_TIMESTAMPS, true);
        sentKnown = 0;
        int[] reads = {0};
        Timestamps.clock = () -> {
            reads[0]++;
            return 1_796_000_000_000L;
        };
        try {
            SpannedString text = plain();
            assertSame(text, join(text, "history", new ArrayList<>()));
            assertEquals("no time taken for a line that has Twitch's", 0, reads[0]);
        } finally {
            Timestamps.clock = System::currentTimeMillis;
        }
    }

    @Test
    public void aMessageWhoseTimeCannotBeReadLeavesTheLineAsTwitchMadeIt() {
        Switches.set(Features.CHAT_TIMESTAMPS, true);
        SpannedString text = plain();
        List<String> appended = new ArrayList<>();
        assertSame(text, join(text, new Object(), "brokenMessage", appended));
        assertTrue(appended.isEmpty());
        assertTrue(Guard.failed(Features.CHAT_TIMESTAMPS));
    }

    @Test
    public void aFailureShowsTheLineAsTwitchJoinedIt() {
        Switches.set(Features.CHAT_TIMESTAMPS, true);
        SpannedString text = plain();
        SECONDS.put("message", 1_796_000_000L);
        assertSame(text, join(text, "broken", "message", new ArrayList<>()));
        assertTrue(Guard.failed(Features.CHAT_TIMESTAMPS));
        assertNull(Timestamps.timestampOf("group"));
        assertNull(Timestamps.messageOf("maker"));
        assertNull(Timestamps.secondsOf("message"));
    }
}
