package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.DisplayMetrics;
import android.view.View;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Switches;

/** chat.mentions: who is signed in, which live messages name them, the mark on their rows, and one vibration each. */
public class MentionsTest {
    private final View row = mock(View.class);
    private final Context context = mock(Context.class);
    private final Vibrator vibrator = mock(Vibrator.class);
    private final List<Object> bound = new ArrayList<>();
    private Drawable background;

    /** A live message in a test: its ID, tags, sender's user name and tokens. */
    static final class Message {
        final String id;
        final Map<String, String> tags = new HashMap<>();
        final String from;
        final List<String> tokens;

        Message(String id, String from, String... tokens) {
            this.id = id;
            this.from = from;
            this.tokens = Arrays.asList(tokens);
        }
    }

    /** A signed-in user in a test: ID, user name, display name. */
    static final class User {
        final String id, login, shown;

        User(String id, String login, String shown) {
            this.id = id;
            this.login = login;
            this.shown = shown;
        }
    }

    @Before
    public void row() {
        Switches.reset();
        forget();
        Resources resources = mock(Resources.class);
        when(resources.getDisplayMetrics()).thenReturn(new DisplayMetrics());
        when(row.getResources()).thenReturn(resources);
        when(row.getContext()).thenReturn(context);
        when(context.getSystemService(Vibrator.class)).thenReturn(vibrator);
        when(row.getBackground()).thenAnswer(call -> background);
        doAnswer(call -> background = call.getArgument(0)).when(row).setBackground(any());
    }

    @After
    public void reset() {
        Switches.reset();
        forget();
    }

    /** Nobody signed in, nothing vibrated. */
    private static void forget() {
        Mentions.login = null;
        Mentions.displayName = null;
        Mentions.lastVibration = 0;
        Mentions.VIBRATED.clear();
        SentClockTest.forget();
    }

    private static void names(String... names) throws ReflectiveOperationException {
        Field field = Settings.class.getDeclaredField("lists");
        field.setAccessible(true);
        String[][] lists = new String[Features.LIST_COUNT][0];
        lists[Features.LIST_CHAT_MENTIONS_NAMES] = names;
        field.set(null, lists);
    }

    /** Runs [action] with the bridges reading Message and User objects; a row item is its Message, "broken" fails to bind once. */
    private void with(Runnable action) {
        try (MockedStatic<Mentions> mentions = mockStatic(Mentions.class, CALLS_REAL_METHODS)) {
            mentions.when(() -> Mentions.present(any(), any(), anyBoolean())).thenAnswer(call -> {
                Object item = call.getArgument(1);
                if ("broken".equals(item) && !bound.contains("failed") && bound.add("failed")) throw new IllegalStateException("once");
                return bound.add(item);
            });
            mentions.when(() -> Mentions.itemView(any())).thenAnswer(call -> {
                if ("broken holder".equals(call.getArgument(0))) throw new IllegalStateException("no view");
                return row;
            });
            mentions.when(() -> Mentions.makerOf(any())).thenAnswer(call -> call.getArgument(0));
            mentions.when(() -> Mentions.messageOf(any())).thenAnswer(call -> {
                if (!(call.getArgument(0) instanceof Message)) throw new ClassCastException("another lambda");
                return call.getArgument(0);
            });
            mentions.when(() -> Mentions.idOf(any())).thenAnswer(call -> ((Message) call.getArgument(0)).id);
            mentions.when(() -> Mentions.tagsOf(any())).thenAnswer(call -> ((Message) call.getArgument(0)).tags);
            mentions.when(() -> Mentions.senderOf(any())).thenAnswer(call -> ((Message) call.getArgument(0)).from);
            mentions.when(() -> Mentions.tokensOf(any())).thenAnswer(call -> ((Message) call.getArgument(0)).tokens);
            mentions.when(() -> Mentions.usernameOf(any())).thenAnswer(call -> call.getArgument(0));
            mentions.when(() -> Mentions.userIdOf(any())).thenAnswer(call -> {
                if ("broken".equals(call.getArgument(0))) throw new IllegalStateException("no user");
                return ((User) call.getArgument(0)).id;
            });
            mentions.when(() -> Mentions.loginOf(any())).thenAnswer(call -> ((User) call.getArgument(0)).login);
            mentions.when(() -> Mentions.displayNameOf(any())).thenAnswer(call -> ((User) call.getArgument(0)).shown);
            action.run();
        }
    }

    private boolean marked() {
        return background instanceof RowPaint.Marked;
    }

    private static Message sent(Message message, long at) {
        message.tags.put("tmi-sent-ts", String.valueOf(at));
        return message;
    }

    @Test
    public void signedInTheViewersNamesMarkTheirRowsAndTheirOwnMessagesStayPlain() {
        with(() -> {
            assertFalse(Mentions.user(new User("123", "Kitam_TV", "きたむ")));
            Mentions.bind("holder", new Message("1", "sora", "MentionToken(text=@kitam_tv, userName=kitam_tv, isLocalUser=true)"), false);
            assertTrue(marked());
            Mentions.bind("holder", new Message("2", "sora", "TextToken(text=kitam_tv are you there" + ChatTextTest.FLAGS + ")"), false);
            assertTrue(marked());
            Mentions.bind("holder", new Message("3", "sora", "TextToken(text=きたむさん！" + ChatTextTest.FLAGS + ")"), false);
            assertTrue(marked());
            Mentions.bind("holder", new Message("4", "sora", "TextToken(text=hello all" + ChatTextTest.FLAGS + ")"), false);
            assertFalse(marked());
            Mentions.bind("holder", new Message("5", "kitam_tv", "TextToken(text=kitam_tv here" + ChatTextTest.FLAGS + ")"), false);
            assertFalse(marked());
            Mentions.bind("holder", "a notice row", false);
            assertFalse(marked());
        });
        assertEquals(6, bound.size());
    }

    @Test
    public void signedOutOnlyTheListCountsAndADisplayNameMayBeMissing() throws ReflectiveOperationException {
        names(" Kitty ", "");
        with(() -> {
            Mentions.user(new User("0", "justinfan12345", ""));
            Mentions.bind("holder", new Message("1", "sora", "MentionToken(text=@kitam, userName=kitam, isLocalUser=true)"), false);
            assertFalse(marked());
            Mentions.bind("holder", new Message("2", "sora", "TextToken(text=hi KITTY" + ChatTextTest.FLAGS + ")"), false);
            assertTrue(marked());
            Mentions.user(new User("9", "justinfan9", "x"));
            Mentions.user(new User(null, "kitam", "x"));
            Mentions.user(new User("5", null, "x"));
            Mentions.user(new User("5", "kitam", null));
            Mentions.bind("holder", new Message("3", null, "TextToken(text=kitam!" + ChatTextTest.FLAGS + ")"), false);
            assertTrue(marked());
        });
    }

    @Test
    public void switchedOffNothingIsMarkedAndAMarkComesOff() {
        with(() -> {
            Mentions.user(new User("1", "kitam", "kitam"));
            Mentions.bind("holder", new Message("1", "sora", "TextToken(text=kitam" + ChatTextTest.FLAGS + ")"), false);
            assertTrue(marked());
            Switches.set(Features.CHAT_MENTIONS, false);
            Mentions.bind("holder", new Message("1", "sora", "TextToken(text=kitam" + ChatTextTest.FLAGS + ")"), false);
            assertNull(background);
        });
    }

    @Test
    public void twitchsFailingBindGoesOnToTwitchOnceAndAFailingMarkOrUserStopsTheFeature() {
        with(() -> {
            try {
                Mentions.bind("holder", "broken", false);
                fail("Twitch's own error is Twitch's");
            } catch (IllegalStateException twitchs) {
                assertEquals("once", twitchs.getMessage());
            }
            // Bound once, as without ViolaTV: not again.
            assertEquals(Collections.singletonList("failed"), bound);
            assertFalse(Guard.failed(Features.CHAT_MENTIONS));
            Mentions.bind("broken holder", "item", false);
            assertEquals(Arrays.asList("failed", "item"), bound);
            assertTrue(Guard.failed(Features.CHAT_MENTIONS));
        });
        Switches.reset();
        with(() -> {
            assertFalse(Mentions.user("broken"));
            assertTrue(Guard.failed(Features.CHAT_MENTIONS));
            Mentions.bind("holder", new Message("1", "sora", "TextToken(text=x" + ChatTextTest.FLAGS + ")"), false);
            assertFalse(marked());
        });
    }

    @Test
    public void aMentionVibratesOnAPhoneWhoseClockIsMinutesOff() {
        long now = SentClockTest.TWITCH;
        long behind = -240_000;
        with(() -> {
            Switches.choose(Features.CHOICE_CHAT_MENTIONS_VIBRATE, "short");
            Switches.set(Features.DANMAKU_CHAT, false);
            Switches.set(Features.CHAT_LAYERS, false);
            // Before the clock is learned, by the phone's: the mention isn't done with, and vibrates once it is (QA 1.1.0, Q13b).
            Message early = sent(new Message("0", "sora"), now - 1_000);
            Mentions.vibrate(context, early, now + behind);
            verify(vibrator, never()).vibrate(ArgumentMatchers.<VibrationEffect>any());
            // chat.mentions alone on: the clock is learned all the same, from messages as chat.filters' hook makes
            // their rows (QA 1.1.0, Q13c).
            for (int i = 0; i < 12; i++) SentClockTest.came(now + i * 3_000L, now + i * 3_000L + 700, behind);
            Mentions.vibrate(context, sent(new Message("1", "sora"), now + 60_000), now + 60_000 + behind + 900);
            verify(vibrator, times(1)).vibrate(ArgumentMatchers.<VibrationEffect>any());
            assertFalse(Mentions.VIBRATED.containsKey("0"));
        });
    }

    @Test
    public void rowsBoundWhileScrollingTeachTheClockNothing() {
        // Scrolling through ten-minute-old messages at reading pace set the clock ten minutes off (QA 1.1.0, Q13b):
        // a row bound is no message coming, and only messages as they come teach it.
        long now = 1_800_000_000_000L;
        try (MockedStatic<SentClock> clock = mockStatic(SentClock.class, CALLS_REAL_METHODS)) {
            Switches.set(Features.CHAT_MENTIONS, true);
            with(() -> {
                for (int i = 0; i < 12; i++) Mentions.bind("holder", sent(new Message(String.valueOf(i), "sora"), now - 600_000 + i * 2_500L), false);
            });
            clock.verify(() -> SentClock.heard(ArgumentMatchers.any()), never());
        }
    }

    @Test
    public void aNewMentionVibratesOnceAsChosen() {
        long now = 1_800_000_000_000L;
        with(() -> {
            Mentions.user(new User("1", "kitam", "kitam"));
            Mentions.vibrate(context, sent(new Message("0", "sora"), now), now);
            verify(vibrator, never()).vibrate(ArgumentMatchers.<VibrationEffect>any());
            Switches.choose(Features.CHOICE_CHAT_MENTIONS_VIBRATE, "short");
            Message first = sent(new Message("1", "sora", "TextToken(text=kitam" + ChatTextTest.FLAGS + ")"), System.currentTimeMillis());
            Mentions.bind("holder", first, false);
            Mentions.bind("holder", first, false);
            verify(vibrator, times(1)).vibrate(ArgumentMatchers.<VibrationEffect>any());
            Switches.choose(Features.CHOICE_CHAT_MENTIONS_VIBRATE, "long");
            Mentions.vibrate(context, sent(new Message("2", "sora"), now), now);
            Mentions.vibrate(context, sent(new Message("3", "sora"), now), now + Mentions.QUIET_MS - 1);
            Mentions.vibrate(context, sent(new Message("4", "sora"), now - Mentions.RECENT_MS - 1), now + Mentions.QUIET_MS);
            Mentions.vibrate(context, new Message("5", "sora"), now + 10 * Mentions.QUIET_MS);
            Message noTime = new Message("6", "sora");
            noTime.tags.put("tmi-sent-ts", "soon");
            Mentions.vibrate(context, noTime, now + 10 * Mentions.QUIET_MS);
            Mentions.vibrate(context, sent(new Message(null, "sora"), now), now + 10 * Mentions.QUIET_MS);
            Mentions.vibrate(null, sent(new Message("7", "sora"), now), now + 10 * Mentions.QUIET_MS);
            when(context.checkSelfPermission(android.Manifest.permission.VIBRATE)).thenReturn(-1);
            Mentions.vibrate(context, sent(new Message("9", "sora"), now), now + 10 * Mentions.QUIET_MS);
            when(context.checkSelfPermission(android.Manifest.permission.VIBRATE)).thenReturn(0);
            verify(vibrator, times(2)).vibrate(ArgumentMatchers.<VibrationEffect>any());
            Message gone = sent(new Message("8", "sora"), now + 20 * Mentions.QUIET_MS);
            when(context.getSystemService(Vibrator.class)).thenReturn(null);
            Mentions.vibrate(context, gone, now + 20 * Mentions.QUIET_MS);
            verify(vibrator, times(2)).vibrate(ArgumentMatchers.<VibrationEffect>any());
        });
    }

    @Test
    public void theBridgesAreEmptyUntilThePatchFillsThem() {
        Mentions.present("holder", "item", false);
        assertNull(Mentions.itemView("holder"));
        assertNull(Mentions.makerOf("item"));
        assertNull(Mentions.messageOf("maker"));
        assertNull(Mentions.idOf("message"));
        assertNull(Mentions.tagsOf("message"));
        assertNull(Mentions.senderOf("message"));
        assertNull(Mentions.tokensOf("message"));
        assertNull(Mentions.usernameOf("sender"));
        assertNull(Mentions.userIdOf("user"));
        assertNull(Mentions.loginOf("user"));
        assertNull(Mentions.displayNameOf("user"));
        assertFalse(Mentions.mentions(Collections.emptyMap()));
    }
}
