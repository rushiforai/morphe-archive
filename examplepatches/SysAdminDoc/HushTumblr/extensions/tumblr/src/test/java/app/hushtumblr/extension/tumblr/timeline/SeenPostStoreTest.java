/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.timeline;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** The list of seen posts stays small, forgets old posts and reads back what it wrote. */
public class SeenPostStoreTest {
    private static final int TODAY = 20_808;

    private static String account(int number) {
        return String.format("%064x", number);
    }

    @Test
    public void itReadsBackWhatItWrote() {
        SeenPostStore store = new SeenPostStore();
        assertTrue(store.add(account(1), "803012345678901234", TODAY));
        assertTrue(store.add(account(1), "803012345678901235", TODAY - 3));
        assertTrue(store.add(account(2), "7", TODAY));
        SeenPostStore read = SeenPostStore.decode(store.encode(), TODAY);
        assertEquals(store.encode(), read.encode());
        assertEquals(3, read.count());
        assertTrue(read.has(account(1), "803012345678901234"));
        assertFalse("another account's post", read.has(account(2), "803012345678901234"));
        assertFalse(read.has(null, "7"));
    }

    @Test
    public void aPostSeenAgainTheSameDayIsNoNews() {
        SeenPostStore store = new SeenPostStore();
        store.add(account(1), "1", TODAY);
        store.add(account(1), "2", TODAY);
        assertFalse(store.add(account(1), "1", TODAY));
        assertTrue("a day later it counts from then", store.add(account(1), "1", TODAY + 1));
        assertEquals(2, store.count());
        assertTrue(store.encode().endsWith("1 " + (TODAY + 1) + "\n"));
    }

    @Test
    public void theOldestGoWhenItsFull() {
        SeenPostStore store = new SeenPostStore();
        for (int post = 1; post <= SeenPostStore.MAX_POSTS + 1; post++) store.add(account(1), String.valueOf(post), TODAY);
        assertEquals(SeenPostStore.MAX_POSTS, store.count());
        assertFalse(store.has(account(1), "1"));
        assertTrue(store.has(account(1), "2"));
        for (int number = 2; number <= SeenPostStore.MAX_ACCOUNTS + 1; number++) store.add(account(number), "5", TODAY);
        assertFalse("the account used longest ago", store.has(account(1), "2"));
        assertTrue(store.has(account(2), "5"));
        assertTrue(store.encode().length() < SeenPostStore.MAX_BYTES);
    }

    @Test
    public void aFullListOfTheLongestIdsFitsItsFile() {
        SeenPostStore store = new SeenPostStore();
        for (int number = 1; number <= SeenPostStore.MAX_ACCOUNTS; number++) {
            for (int post = 0; post < SeenPostStore.MAX_POSTS; post++) {
                store.add(account(number), "9" + String.format("%029d", post), 999_999);
            }
        }
        assertEquals(SeenPostStore.MAX_ACCOUNTS * SeenPostStore.MAX_POSTS, store.count());
        assertTrue(store.encode().length() <= SeenPostStore.MAX_BYTES);
    }

    @Test
    public void aPostNotSeenForAMonthIsForgotten() {
        SeenPostStore store = new SeenPostStore();
        store.add(account(1), "1", TODAY - SeenPostStore.MAX_DAYS);
        store.add(account(1), "2", TODAY - SeenPostStore.MAX_DAYS + 1);
        store.add(account(1), "3", TODAY + 40);
        SeenPostStore read = SeenPostStore.decode(store.encode(), TODAY);
        assertFalse(read.has(account(1), "1"));
        assertTrue(read.has(account(1), "2"));
        assertFalse("a day the clock hasn't reached", read.has(account(1), "3"));
    }

    @Test
    public void whatIsntAPostIsNeverKept() {
        SeenPostStore store = new SeenPostStore();
        for (String post : new String[] {null, "", "0", "abc", "1 2", "1\n2"}) assertFalse(store.add(account(1), post, TODAY));
        assertFalse(store.add(null, "1", TODAY));
        assertFalse(store.add("me", "1", TODAY));
        assertEquals(0, store.count());
        assertEquals(0, SeenPostStore.decode("", TODAY).count());
        assertEquals(0, SeenPostStore.decode("something else\n@" + account(1) + "\n1 " + TODAY, TODAY).count());
        SeenPostStore read = SeenPostStore.decode("hushtumblr-seen-posts 1\n1 " + TODAY + "\n@" + account(1)
                + "\nbad\n2 x\n3 " + TODAY + "\n@bad\n4 " + TODAY + "\n5", TODAY);
        assertEquals(1, read.count());
        assertTrue(read.has(account(1), "3"));
    }
}
