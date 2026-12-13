/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ReadPostStoreTest {
    @Test
    public void remembersReadPosts() {
        ReadPostStore s = new ReadPostStore(10);
        assertTrue(s.add("abc"));
        assertFalse(s.add("abc"));
        assertTrue(s.contains("abc"));
        assertFalse(s.contains("xyz"));
        assertFalse(s.contains(null));
    }

    @Test
    public void dropsOldestBeyondLimit() {
        ReadPostStore s = new ReadPostStore(3);
        s.add("a");
        s.add("b");
        s.add("c");
        s.add("a"); // re-reading moves it to newest
        s.add("d"); // evicts b
        assertFalse(s.contains("b"));
        assertTrue(s.contains("a"));
        assertEquals(3, s.size());
        assertEquals("c,a,d", s.serialize());
    }

    @Test
    public void roundTripsAndIgnoresJunk() {
        ReadPostStore s = ReadPostStore.parse("a, b,,c", 10);
        assertEquals("a,b,c", s.serialize());
        assertFalse(s.add(""));
        assertFalse(s.add("x,y"));
        s.clear();
        assertEquals(0, s.size());
    }
}
