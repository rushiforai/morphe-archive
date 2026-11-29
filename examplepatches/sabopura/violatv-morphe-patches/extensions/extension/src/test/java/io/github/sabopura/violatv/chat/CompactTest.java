package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;

import android.text.SpannableString;


import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** E11: badges left out, and emotes as their code, each while its switch is on. */
public class CompactTest {
    /** Twitch's size classes of a chat image. */
    enum Size { Badge, Emote }

    @Before
    @After
    public void reset() {
        Switches.reset();
    }

    private SpannableString image(Object image, SpannableString made) {
        try (MockedStatic<Compact> compact = mockStatic(Compact.class, CALLS_REAL_METHODS)) {
            compact.when(() -> Compact.sizeOf(any())).thenAnswer(call -> {
                if ("broken".equals(call.getArgument(0))) throw new IllegalStateException("a newer Twitch");
                return "badge".equals(call.getArgument(0)) ? Size.Badge : Size.Emote;
            });
            return Compact.image(made, image);
        }
    }

    @Test
    public void badgesAreLeftOutWhileHidden() {
        try (MockedConstruction<SpannableString> made = mockConstruction(SpannableString.class)) {
            SpannableString badge = new SpannableString("b");
            assertSame(badge, image("badge", badge));
            Switches.set(Features.CHAT_HIDE_BADGES, true);
            assertNotSame(badge, image("badge", badge));
            SpannableString emote = new SpannableString("e");
            assertSame(emote, image("emote", emote));
            assertSame(emote, image("broken", emote));
        }
        assertTrue(Guard.failed(Features.CHAT_HIDE_BADGES));
        assertNull(Compact.sizeOf("image"));
    }

    @Test
    public void emotesAreTheirCodeWhileText() {
        try (MockedConstruction<SpannableString> made = mockConstruction(SpannableString.class)) {
            SpannableString kappa = new SpannableString("Kappa");
            assertSame(kappa, Compact.emote(kappa));
            Switches.set(Features.CHAT_EMOTES_AS_TEXT, true);
            assertNotSame(kappa, Compact.emote(kappa));
            assertEquals(2, made.constructed().size());
            assertNull(Compact.emote(null));
        }
    }

    @Test
    public void aFailureKeepsTheEmote() {
        Switches.set(Features.CHAT_EMOTES_AS_TEXT, true);
        try (MockedConstruction<SpannableString> made = mockConstruction(SpannableString.class, (string, context) -> {
            if (context.getCount() > 1) throw new IllegalStateException("out of memory");
        })) {
            SpannableString kappa = new SpannableString("Kappa");
            assertSame(kappa, Compact.emote(kappa));
        }
        assertTrue(Guard.failed(Features.CHAT_EMOTES_AS_TEXT));
    }
}
