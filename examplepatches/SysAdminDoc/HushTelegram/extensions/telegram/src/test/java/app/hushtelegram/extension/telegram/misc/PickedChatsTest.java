/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.content.Context;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class PickedChatsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before @After public void none() {
        Utils.getContext().getSharedPreferences(PickedChats.PREFS, Context.MODE_PRIVATE).edit().clear().commit();
        PickedChats.forget();
        HookStatus.clear();
    }

    @Test public void eachListKeepsItsOwnChatsThroughARestart() {
        assertTrue(PickedChats.EDITS_KEPT.chats().isEmpty());
        assertFalse(PickedChats.EDITS_KEPT.contains(5));
        assertTrue(PickedChats.EDITS_KEPT.save(new HashSet<>(Arrays.asList(5L, -1000000000042L))));
        assertTrue(PickedChats.EDITS_LEFT_OUT.save(Collections.singleton(6L)));
        PickedChats.forget();
        assertEquals(new HashSet<>(Arrays.asList(5L, -1000000000042L)), PickedChats.EDITS_KEPT.chats());
        assertTrue(PickedChats.EDITS_KEPT.contains(-1000000000042L));
        assertFalse(PickedChats.EDITS_KEPT.contains(6));
        assertFalse("no chat at all is never a picked one", PickedChats.EDITS_KEPT.contains(0));
        assertEquals(Collections.singleton(6L), PickedChats.EDITS_LEFT_OUT.chats());
        assertTrue(PickedChats.EDITS_FOREVER.chats().isEmpty());

        assertTrue(PickedChats.EDITS_KEPT.save(Collections.emptySet()));
        PickedChats.forget();
        assertTrue(PickedChats.EDITS_KEPT.chats().isEmpty());
        assertEquals("the other lists stay", Collections.singleton(6L), PickedChats.EDITS_LEFT_OUT.chats());
    }

    /** The list of channels that missed an update, which the app keeps itself from any thread. */
    @Test public void aListTheAppKeepsTakesOneAtATime() {
        PickedChats.WAITING.add(-5);
        PickedChats.WAITING.add(-6);
        PickedChats.WAITING.add(-5);
        assertEquals(new HashSet<>(Arrays.asList(-5L, -6L)), PickedChats.WAITING.chats());
        PickedChats.WAITING.remove(-5);
        PickedChats.WAITING.remove(-7);
        PickedChats.forget();
        assertEquals("it's saved", Collections.singleton(-6L), PickedChats.WAITING.chats());
        assertTrue("the picked ones are another list", PickedChats.ESSENTIAL.chats().isEmpty());
        PickedChats.WAITING.remove(-6);
        PickedChats.forget();
        assertTrue(PickedChats.WAITING.chats().isEmpty());
    }

    @Test public void whatIsntAChatIsSkippedAndAnUnreadableListIsEmpty() {
        Context context = Utils.getContext();
        context.getSharedPreferences(PickedChats.PREFS, Context.MODE_PRIVATE).edit()
                .putStringSet("edits_kept", new HashSet<>(Arrays.asList("5", "x", ""))).putString("edits_left_out", "5").commit();
        assertEquals(Collections.singleton(5L), PickedChats.EDITS_KEPT.chats());
        assertTrue(PickedChats.EDITS_LEFT_OUT.chats().isEmpty());
        assertTrue(String.join(" ", HookStatus.report()).contains("picked chats"));
    }
}
