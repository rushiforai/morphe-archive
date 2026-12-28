// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.extension.messenger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public class MessengerChatTest {
    public static final class Results {
        boolean unsent;
        public String getString(int row, int column) { return "mid." + row; }
        public boolean getBoolean(int row, int column) { return unsent; }
    }

    static final class Rows {
        final Results resultSet = new Results();
    }

    @Test public void unsentTextIsShownOnlyWhenItWasSeenBefore() {
        MessengerSettings.init(RuntimeEnvironment.getApplication());
        Rows rows = new Rows();
        assertEquals("hello", MessengerChat.text(rows, 1, "hello"));
        rows.resultSet.unsent = true;
        assertFalse(MessengerChat.unsent(rows, 1, true));
        assertEquals(MessengerChat.UNSENT_PREFIX + "hello", MessengerChat.text(rows, 1, ""));
        assertTrue(MessengerChat.unsent(rows, 2, true));
        MessengerSettings.set(MessengerChat.UNSENT, false);
        assertTrue(MessengerChat.unsent(rows, 1, true));
    }

    @Test public void onlyLockedChatsAskForUnlock() {
        MessengerSettings.init(RuntimeEnvironment.getApplication());
        MessengerSettings.setText(MessengerChat.LAST_CHAT, "a");
        MessengerChat.lockLast();
        assertTrue(MessengerChat.needsUnlock("a", 0));
        assertFalse(MessengerChat.needsUnlock("b", 0));
        MessengerChat.unlockAll();
        assertFalse(MessengerChat.needsUnlock("a", 0));
    }

    @Test public void allowingReadLetsTheAppFlagThroughForAWhile() {
        MessengerSettings.init(RuntimeEnvironment.getApplication());
        assertEquals(2, MessengerSettings.readFlag(1, 2));
        MessengerChat.allowRead();
        assertEquals(1, MessengerSettings.readFlag(1, 2));
    }
}
