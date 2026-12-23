package app.ayham.extension.music.automix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

import org.junit.Test;

/** editor.md §1: every saved pair edit is kept, locked or not (no cap since 2026-12-11; 500 each until then). */
public class SavedEditsCapTest {
    private static MixOverride edit(boolean lock) {
        MixOverride o = new MixOverride();
        o.bars = 8;
        o.lock = lock;
        return o;
    }

    /** Automix.setOverride's own step (MixOverride.saveInto), without the app's storage. */
    private static String save(LinkedHashMap<String, MixOverride> saved, String key, MixOverride ov) {
        return MixOverride.saveInto(saved, key, ov, 1234);
    }

    @Test
    public void everyLockedAndUnlockedEditIsKept() {
        LinkedHashMap<String, MixOverride> saved = new LinkedHashMap<>();
        for (int i = 0; i < 700; i++) assertNull(save(saved, "l" + i + ">m" + i, edit(true)));
        for (int i = 0; i < 700; i++) assertNull(save(saved, "a" + i + ">b" + i, edit(false)));
        assertEquals(1400, saved.size());
        assertTrue(saved.containsKey("a0>b0"));
        assertTrue(saved.containsKey("l699>m699"));
        // stamped as saved
        assertFalse("no engine kept", saved.get("l699>m699").toJson().containsKey("engine"));
        assertEquals(1234, saved.get("l699>m699").savedAt);
        // nothing but Auto removes the pair
        assertNull(save(saved, "a1>b1", new MixOverride()));
        assertFalse(saved.containsKey("a1>b1"));
    }

    /** A mix file's import saves as one batch (Automix.setOverrides): every mix is kept. */
    @Test
    public void aBatchKeepsEveryMix() {
        LinkedHashMap<String, MixOverride> saved = new LinkedHashMap<>();
        for (int i = 0; i < 600; i++) assertNull(save(saved, "l" + i + ">m" + i, edit(true)));
        List<String> keys = new ArrayList<>();
        List<MixOverride> ovs = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            keys.add("x" + i + ">y" + i);
            ovs.add(edit(true));
        }
        keys.add("u>v");
        ovs.add(edit(false));
        for (String w : MixOverride.saveAllInto(saved, keys, ovs, 99)) assertNull(w);
        assertEquals(604, saved.size());
    }
}
