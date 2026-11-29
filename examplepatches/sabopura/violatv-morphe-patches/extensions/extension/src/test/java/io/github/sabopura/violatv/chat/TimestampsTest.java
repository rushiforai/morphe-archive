package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertEquals;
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

/** E6: a line without Twitch's time gets the time it was first joined, the same at every bind; lines with one keep it. */
public class TimestampsTest {
    @Before
    @After
    public void reset() {
        Switches.reset();
    }

    /** Joins [text] for [group], with the bridge saying whether Twitch gave the group a time. */
    private SpannedString join(SpannedString text, Object group, List<String> appended) {
        try (MockedStatic<Timestamps> stamps = mockStatic(Timestamps.class, CALLS_REAL_METHODS);
             MockedConstruction<SpannableStringBuilder> builders = mockConstruction(SpannableStringBuilder.class, (builder, context) -> {
                 when(builder.append(any(CharSequence.class))).thenAnswer(call -> {
                     appended.add(String.valueOf((Object) call.getArgument(0)));
                     return builder;
                 });
                 when(builder.append(org.mockito.ArgumentMatchers.anyChar())).thenReturn(builder);
             });
             MockedConstruction<SpannedString> made = mockConstruction(SpannedString.class)) {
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
    public void aLineWithoutATimeGetsTheTimeItArrived() {
        SpannedString text = plain();
        List<String> appended = new ArrayList<>();
        assertSame(text, join(text, "live", appended));
        Switches.set(Features.CHAT_TIMESTAMPS, true);
        Object group = new Object();
        join(text, group, appended);
        join(text, group, appended);
        assertEquals(2, appended.stream().filter(a -> a.matches("\\d{1,2}:\\d{2}")).count());
        assertEquals(appended.get(0), appended.get(2));
        appended.clear();
        assertSame(text, join(text, "history", appended));
        assertTrue(appended.isEmpty());
        assertNull(join(null, "live", appended));
    }

    @Test
    public void aFailureShowsTheLineAsTwitchJoinedIt() {
        Switches.set(Features.CHAT_TIMESTAMPS, true);
        SpannedString text = plain();
        assertSame(text, join(text, "broken", new ArrayList<>()));
        assertTrue(Guard.failed(Features.CHAT_TIMESTAMPS));
        assertNull(Timestamps.timestampOf("group"));
    }
}
