package app.template.extension.sofascore;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

/** The matches of marked competitions: kept over a process death, bounded, written once per list. */
public class EventCompetitionsTest {
    private String file = "";
    private boolean noContext;
    private boolean full;
    private int writes;
    private final List<Runnable> tasks = new ArrayList<>();

    private final EventCompetitions.Disk disk = new EventCompetitions.Disk() {
        @Override
        public String load() {
            return noContext ? null : file;
        }

        @Override
        public boolean save(String text) {
            if (full) return false;
            writes++;
            file = text;
            return true;
        }
    };

    private EventCompetitions process() {
        tasks.clear();
        return new EventCompetitions(disk, new EventCompetitions.Later() {
            @Override
            public void run(Runnable task) {
                tasks.add(task);
            }
        });
    }

    private void aMomentLater() {
        List<Runnable> due = new ArrayList<>(tasks);
        tasks.clear();
        for (Runnable task : due) task.run();
    }

    @Test
    public void onlyMatchesOfAMarkedCompetitionSurviveTheProcess() {
        EventCompetitions first = process();
        first.note(100, 17, true);
        first.note(200, 8, false);
        aMomentLater();
        assertEquals(Integer.valueOf(8), first.of(200));

        EventCompetitions next = process();
        assertEquals(Integer.valueOf(17), next.of(100));
        assertNull(next.of(200));
        assertNull(next.of(300));
    }

    @Test
    public void markingACompetitionKeepsTheMatchesSeenBefore() {
        EventCompetitions first = process();
        first.note(100, 17, false);
        first.note(101, 17, false);
        first.note(200, 8, false);
        assertTrue(tasks.isEmpty());
        first.keep(17);
        aMomentLater();

        EventCompetitions next = process();
        assertEquals(Integer.valueOf(17), next.of(100));
        assertEquals(Integer.valueOf(17), next.of(101));
        assertNull(next.of(200));
    }

    @Test
    public void aListIsWrittenOnceAndKnownMatchesNotAgain() {
        EventCompetitions matches = process();
        for (int id = 1; id <= 50; id++) matches.note(id, 17, true);
        assertEquals(1, tasks.size());
        aMomentLater();
        for (int id = 1; id <= 50; id++) matches.note(id, 17, true);
        assertTrue(tasks.isEmpty());
        assertEquals(1, writes);
    }

    @Test
    public void theOldestMatchesGoFirst() {
        EventCompetitions matches = process();
        for (int id = 1; id <= EventCompetitions.MAX_KEPT + 1; id++) {
            matches.note(id, 17, true);
            matches.note(1, 17, true); // still shown, so it stays
        }
        aMomentLater();
        assertEquals(EventCompetitions.MAX_KEPT, file.split(",").length);
        EventCompetitions next = process();
        assertEquals(Integer.valueOf(17), next.of(1));
        assertNull(next.of(2));
        assertEquals(Integer.valueOf(17), next.of(EventCompetitions.MAX_KEPT + 1));
    }

    @Test
    public void aStoreThatCannotBeReadYetIsNotOverwritten() {
        file = "100:17";
        noContext = true;
        EventCompetitions matches = process();
        matches.note(101, 17, true);
        aMomentLater();
        assertEquals("100:17", file);
        noContext = false;
        matches.note(102, 17, true);
        aMomentLater();
        EventCompetitions next = process();
        for (int id = 100; id <= 102; id++) assertEquals(Integer.valueOf(17), next.of(id));
    }

    @Test
    public void aFailedWriteIsTriedAgain() {
        full = true;
        EventCompetitions matches = process();
        matches.note(100, 17, true);
        aMomentLater();
        assertEquals("", file);
        full = false;
        matches.note(200, 8, false);
        aMomentLater();
        assertEquals("100:17", file);
    }

    @Test
    public void aTimerThatFailsIsAskedAgain() {
        final boolean[] broken = {true};
        EventCompetitions matches = new EventCompetitions(disk, new EventCompetitions.Later() {
            @Override
            public void run(Runnable task) {
                if (broken[0]) throw new IllegalStateException("no main thread");
                task.run();
            }
        });
        try {
            matches.note(100, 17, true);
        } catch (IllegalStateException expected) {
            // The caller reports it.
        }
        broken[0] = false;
        matches.note(100, 17, true);
        assertEquals("100:17", file);
    }

    @Test
    public void unreadableEntriesAreSkipped() {
        file = "x,100:17,7:,:8,200:abc,300:8";
        EventCompetitions matches = process();
        assertEquals(2, matches.all().size());
        assertEquals(Integer.valueOf(8), matches.of(300));
        matches.note(0, 17, true);
        matches.note(5, 0, true);
        assertFalse(matches.all().containsKey(0));
        assertFalse(matches.all().containsKey(5));
    }
}
