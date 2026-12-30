package app.southstar21.extension.youtubemusic.player;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** The speeds noted per song, and how they're kept. */
public class SpeedMemoryTest {
    @Test
    public void keptAndReadBack() {
        SpeedMemory memory = new SpeedMemory();
        memory.put("one", 125);
        memory.put("two", 75);
        SpeedMemory again = SpeedMemory.of(memory.stored());
        assertEquals(125, again.get("one"));
        assertEquals(75, again.get("two"));
        assertEquals(SpeedMemory.NORMAL, again.get("three"));
        assertEquals(SpeedMemory.NORMAL, again.get(null));
    }

    @Test
    public void normalSpeedNeedsNoNote() {
        SpeedMemory memory = new SpeedMemory();
        memory.put("one", 150);
        memory.put("one", SpeedMemory.NORMAL);
        assertEquals("", memory.stored());
    }

    @Test
    public void nonsenseIsLeftOut() {
        SpeedMemory memory = SpeedMemory.of("one 150\n\nbad\ntwo x\nthree 9000\nfour 50");
        assertEquals("one 150\nfour 50", memory.stored());
        assertEquals("", SpeedMemory.of(null).stored());
    }

    @Test
    public void theOldestGoesOnceItIsFull() {
        SpeedMemory memory = new SpeedMemory();
        for (int i = 0; i < SpeedMemory.MAX; i++) memory.put("song" + i, 150);
        memory.put("song0", 175);
        memory.put("new", 125);
        assertEquals(175, memory.get("song0"));
        assertEquals(SpeedMemory.NORMAL, memory.get("song1"));
        assertEquals(125, memory.get("new"));
    }

    @Test
    public void labels() {
        assertEquals("1×", SpeedMemory.label(100));
        assertEquals("1.5×", SpeedMemory.label(150));
        assertEquals("0.75×", SpeedMemory.label(75));
        assertEquals("1.05×", SpeedMemory.label(105));
    }
}
