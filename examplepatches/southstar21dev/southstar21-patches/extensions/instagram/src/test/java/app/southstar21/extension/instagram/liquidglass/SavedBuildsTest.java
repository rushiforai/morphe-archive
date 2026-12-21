package app.southstar21.extension.instagram.liquidglass;

import static org.junit.Assert.assertEquals;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import app.southstar21.extension.instagram.settings.TestPreferences;

public class SavedBuildsTest {
    @Before
    public void setUp() {
        TestPreferences.install();
    }

    @After
    public void tearDown() {
        TestPreferences.uninstall();
    }

    private static void fill(int count) {
        for (int i = 0; i < count; i++) SavedBuilds.add("Build " + i, "CODE" + i);
    }

    @Test
    public void addingBelowTheCapMakesNoRoom() {
        fill(SavedBuilds.MAX - 1);
        List<SavedBuilds.Build> added = SavedBuilds.add("New", "NEW");
        assertEquals(1, added.size());
        assertEquals(SavedBuilds.MAX, SavedBuilds.all().size());
    }

    @Test
    public void theOldestMakesRoomAndUndoBringsItBack() {
        fill(SavedBuilds.MAX);
        List<SavedBuilds.Build> added = SavedBuilds.add("New", "NEW");
        assertEquals(2, added.size());
        assertEquals("NEW", added.get(0).code);
        assertEquals("Build 0", added.get(1).name);
        List<SavedBuilds.Build> all = SavedBuilds.all();
        assertEquals(SavedBuilds.MAX, all.size());
        assertEquals("NEW", all.get(0).code);

        SavedBuilds.undoAdd(added);
        all = SavedBuilds.all();
        assertEquals(SavedBuilds.MAX, all.size());
        assertEquals("CODE" + (SavedBuilds.MAX - 1), all.get(0).code);
        assertEquals("CODE0", all.get(SavedBuilds.MAX - 1).code);
    }

    @Test
    public void undoOfADeleteMayGoPastTheCap() {
        fill(SavedBuilds.MAX);
        SavedBuilds.Build gone = SavedBuilds.all().get(3);
        SavedBuilds.remove(gone.code);
        SavedBuilds.add("New", "NEW");
        SavedBuilds.restore(4, gone);
        assertEquals(SavedBuilds.MAX + 1, SavedBuilds.all().size());
    }

    @Test
    public void longNamesAreNotCutInsideAnEmoji() {
        String name = "x".repeat(39) + "😀";
        assertEquals("x".repeat(39), SavedBuilds.clean(name));
    }
}
