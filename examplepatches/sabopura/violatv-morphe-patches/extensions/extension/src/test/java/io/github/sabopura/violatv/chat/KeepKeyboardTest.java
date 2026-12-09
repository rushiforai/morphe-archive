package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Switches;

/** chat.keep_keyboard: the keyboard stays open after a send, and closes as before on Twitch's other ways. */
public class KeepKeyboardTest {
    private final List<String> calls = new ArrayList<>();

    @Before
    @After
    public void reset() {
        Switches.reset();
    }

    /** Runs [action] with Twitch's reset calling the hiding (as it does) and failing once for "broken". */
    private void with(Runnable action) {
        try (MockedStatic<KeepKeyboard> keyboard = mockStatic(KeepKeyboard.class, CALLS_REAL_METHODS)) {
            keyboard.when(() -> KeepKeyboard.reset(any(), anyBoolean())).thenAnswer(call -> {
                if ("broken".equals(call.getArgument(0)) && !calls.contains("failed") && calls.add("failed")) throw new IllegalStateException("once");
                calls.add("reset " + call.getArgument(1));
                KeepKeyboard.hide("input");
                return null;
            });
            keyboard.when(() -> KeepKeyboard.hideKeyboard(any())).thenAnswer(call -> calls.add("hidden"));
            action.run();
        }
    }

    @Test
    public void aSendKeepsTheKeyboardAndTwitchsOtherWaysHideIt() {
        with(() -> {
            KeepKeyboard.sent("chat", true);
            KeepKeyboard.hide("input");
        });
        assertEquals(Arrays.asList("reset true", "hidden"), calls);
    }

    @Test
    public void offASendHidesItAsBefore() {
        Switches.set(Features.CHAT_KEEP_KEYBOARD, false);
        with(() -> KeepKeyboard.sent("chat", true));
        assertEquals(Arrays.asList("reset true", "hidden"), calls);
    }

    @Test
    public void aFailingResetGoesOnToTwitchOnceAndAFailingCheckHides() {
        with(() -> {
            try {
                KeepKeyboard.sent("broken", false);
                fail("Twitch's own error is Twitch's");
            } catch (IllegalStateException twitchs) {
                assertEquals("once", twitchs.getMessage());
            }
            // Reset once, as without ViolaTV, and no longer a send: Twitch's other ways hide the keyboard.
            KeepKeyboard.hide("input");
        });
        assertEquals(Arrays.asList("failed", "hidden"), calls);
        assertFalse(Guard.failed(Features.CHAT_KEEP_KEYBOARD));
        calls.clear();
        Switches.reset();
        try (MockedStatic<Settings> settings = mockStatic(Settings.class)) {
            settings.when(() -> Settings.enabled(anyInt())).thenThrow(new IllegalStateException("broken")).thenReturn(true);
            with(() -> KeepKeyboard.sent("chat", true));
        }
        assertEquals(Arrays.asList("reset true", "hidden"), calls);
    }

    @Test
    public void theBridgesAreEmptyUntilThePatchFillsThem() {
        KeepKeyboard.reset("chat", true);
        KeepKeyboard.hideKeyboard("input");
    }
}
