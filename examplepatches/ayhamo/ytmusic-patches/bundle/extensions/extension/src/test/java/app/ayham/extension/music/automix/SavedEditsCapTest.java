package app.ayham.extension.music.automix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

import org.junit.Test;

/** editor.md §1: the saved pair edits keep 500 unlocked and 500 locked (300 each until 2026-11-28). */
public class SavedEditsCapTest {
    private static MixOverride edit(boolean lock) {
        MixOverride o = new MixOverride();
        o.bars = 8;
        o.lock = lock;
        return o;
    }

    /** Automix.setOverride's own step (MixOverride.saveInto), without the app's storage. */
    private static String save(LinkedHashMap<String, MixOverride> saved, String key, MixOverride ov) {
        return MixOverride.saveInto(saved, key, ov, 3, 1234);
    }

    @Test
    public void fiveHundredLockedAreKeptAndTheFiveHundredAndFirstIsRefused() {
        LinkedHashMap<String, MixOverride> saved = new LinkedHashMap<>();
        for (int i = 0; i < 500; i++) assertNull(save(saved, "a" + i + ">b" + i, edit(true)));
        assertEquals(500, saved.size());
        assertEquals("500 pairs are locked already: unlock one first", save(saved, "a500>b500", edit(true)));
        assertFalse(saved.containsKey("a500>b500"));
        assertEquals(500, saved.size());
        // a pair already locked saves again; an unlocked edit still comes in; unlocking one makes room
        assertNull(save(saved, "a7>b7", edit(true)));
        assertNull(save(saved, "a500>b500", edit(false)));
        assertNull(save(saved, "a0>b0", edit(false)));
        assertNull(save(saved, "a501>b501", edit(true)));
        assertEquals(502, saved.size());
        // stamped as saved
        assertEquals(3, saved.get("a501>b501").engine);
        assertEquals(1234, saved.get("a501>b501").savedAt);
    }

    @Test
    public void fiveHundredUnlockedAreKeptOldestFirstOut() {
        LinkedHashMap<String, MixOverride> saved = new LinkedHashMap<>();
        assertNull(save(saved, "locked>one", edit(true)));
        for (int i = 0; i < 500; i++) assertNull(save(saved, "a" + i + ">b" + i, edit(false)));
        assertEquals(501, saved.size());
        assertTrue(saved.containsKey("a0>b0"));
        // the 501st unlocked: the oldest unlocked goes, the lock stays
        assertNull(save(saved, "a500>b500", edit(false)));
        assertEquals(501, saved.size());
        assertFalse(saved.containsKey("a0>b0"));
        assertTrue(saved.containsKey("a1>b1"));
        assertTrue(saved.containsKey("locked>one"));
        assertTrue(saved.containsKey("a500>b500"));
        // nothing but Auto removes the pair
        assertNull(save(saved, "a1>b1", new MixOverride()));
        assertFalse(saved.containsKey("a1>b1"));
    }

    /** A mix file's import saves as one batch (Automix.setOverrides): each mix as setOverride takes it. */
    @Test
    public void aBatchAppliesTheCapsPerMix() {
        LinkedHashMap<String, MixOverride> saved = new LinkedHashMap<>();
        for (int i = 0; i < 499; i++) assertNull(save(saved, "l" + i + ">m" + i, edit(true)));
        List<String> keys = new ArrayList<>();
        List<MixOverride> ovs = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            keys.add("x" + i + ">y" + i);
            ovs.add(edit(true));
        }
        keys.add("u>v");
        ovs.add(edit(false));
        List<String> why = MixOverride.saveAllInto(saved, keys, ovs, 2, 99);
        // the 500th lock comes in, the next two are refused, the unlocked one is kept
        assertNull(why.get(0));
        assertEquals("500 pairs are locked already: unlock one first", why.get(1));
        assertEquals("500 pairs are locked already: unlock one first", why.get(2));
        assertNull(why.get(3));
        assertTrue(saved.containsKey("x0>y0"));
        assertFalse(saved.containsKey("x1>y1"));
        assertTrue(saved.containsKey("u>v"));
        assertEquals(501, saved.size());
    }
}
