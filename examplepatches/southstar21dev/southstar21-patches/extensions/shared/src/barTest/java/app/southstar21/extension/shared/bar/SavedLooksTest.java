package app.southstar21.extension.shared.bar;

import static org.junit.Assert.assertEquals;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

public class SavedLooksTest {
    @Before
    public void setUp() {
        TestPreferences.install();
    }

    @After
    public void tearDown() {
        TestPreferences.uninstall();
    }

    private static void fill(int count) {
        for (int i = 0; i < count; i++) SavedLooks.add("Build " + i, "CODE" + i);
    }

    @Test
    public void addingBelowTheCapMakesNoRoom() {
        fill(SavedLooks.MAX - 1);
        List<SavedLooks.Build> added = SavedLooks.add("New", "NEW");
        assertEquals(1, added.size());
        assertEquals(SavedLooks.MAX, SavedLooks.all().size());
    }

    @Test
    public void theOldestMakesRoomAndUndoBringsItBack() {
        fill(SavedLooks.MAX);
        List<SavedLooks.Build> added = SavedLooks.add("New", "NEW");
        assertEquals(2, added.size());
        assertEquals("NEW", added.get(0).code);
        assertEquals("Build 0", added.get(1).name);
        List<SavedLooks.Build> all = SavedLooks.all();
        assertEquals(SavedLooks.MAX, all.size());
        assertEquals("NEW", all.get(0).code);

        SavedLooks.undoAdd(added);
        all = SavedLooks.all();
        assertEquals(SavedLooks.MAX, all.size());
        assertEquals("CODE" + (SavedLooks.MAX - 1), all.get(0).code);
        assertEquals("CODE0", all.get(SavedLooks.MAX - 1).code);
    }

    @Test
    public void undoOfADeleteMayGoPastTheCap() {
        fill(SavedLooks.MAX);
        SavedLooks.Build gone = SavedLooks.all().get(3);
        SavedLooks.remove(gone.code);
        SavedLooks.add("New", "NEW");
        SavedLooks.restore(4, gone);
        assertEquals(SavedLooks.MAX + 1, SavedLooks.all().size());
    }

    @Test
    public void longNamesAreNotCutInsideAnEmoji() {
        String name = "x".repeat(39) + "😀";
        assertEquals("x".repeat(39), SavedLooks.clean(name));
    }
}
