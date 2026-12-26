/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import org.robolectric.RuntimeEnvironment;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
public class LocketFriendBookTest {
    @Before public void reset() {
        LocketSettings.resetAllForTests();
        LocketSettings.init(RuntimeEnvironment.getApplication());
        LocketFriendBook.resetForTests();
    }

    @Test public void nicknameReplacesOnlyTheChosenPersonAndCanBeCleared() {
        LocketFriendBook.seen("u1", "Real Name", "https://example.test/a.jpg", "real");
        assertEquals("Real Name", LocketFriendBook.displayName("u1", "Real Name"));
        LocketFriendBook.setNickname("u1", "  Bestie  ");
        assertEquals("Bestie", LocketFriendBook.displayName("u1", "Real Name"));
        assertEquals("Bestie", LocketFriendBook.displayName("u1", null));
        assertEquals("Other", LocketFriendBook.displayName("u2", "Other"));
        assertNull(LocketFriendBook.displayName(null, null));
        LocketSettings.setMasterPaused(true);
        assertEquals("Real Name", LocketFriendBook.displayName("u1", "Real Name"));
        LocketSettings.setMasterPaused(false);
        LocketFriendBook.setNickname("u1", "   ");
        assertEquals("Real Name", LocketFriendBook.displayName("u1", "Real Name"));
    }

    @Test public void listReadsFetchedUsersAndKeepsOnlySecureAvatars() {
        LocketFriendBook.fetched(user("u1", "Zed", "", "Present(value=zed)", "Present(value=http://insecure.test/a.jpg)"));
        LocketFriendBook.fetched(user("u2", "Amy", "Lee", "Absent", "Present(value=https://example.test/b.jpg?t=1&k=2)"));
        LocketFriendBook.fetched(user("u1", "Zed", "", "Absent", "Absent"));
        LocketFriendBook.fetched("SomethingElse(uid=u3)");
        LocketFriendBook.fetched(null);
        assertEquals(2, LocketFriendBook.people().size());
        LocketFriendBook.Person amy = LocketFriendBook.people().get(0);
        assertEquals("Amy Lee", amy.name);
        assertNull(amy.username);
        assertEquals("https://example.test/b.jpg?t=1&k=2", amy.avatar);
        assertEquals("zed", LocketFriendBook.people().get(1).username);
        assertNull(LocketFriendBook.people().get(1).avatar);
    }

    private static String user(String uid, String first, String last, String username, String picture) {
        return "FetchedUser(uid=" + uid + ", firstName=" + first + ", lastName=" + last + ", temp=false, username="
                + username + ", profilePictureUrl=" + picture + ", celebrityInviteImageUrls=Absent, birthday=Absent)";
    }
}
