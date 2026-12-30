package app.template.extension.sofascore;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Which competition a match belongs to, for the surfaces that only get an event id: an alert and a
 * knockout tree (Spoiler-free mode). Learned from the Events the app shows. Everything seen is kept in
 * memory; the matches of a marked competition also go to the phone's storage, because an alert often
 * starts a new process. At most {@value #MAX_SEEN} and {@value #MAX_KEPT} matches, the least recently
 * used go first. Pure apart from {@link Disk} and {@link Later}.
 */
final class EventCompetitions {
    static final int MAX_SEEN = 16384;
    static final int MAX_KEPT = 2000;

    /** One text on the phone. */
    interface Disk {
        /** The saved text ("" when there is none), or null when the storage cannot be read yet. */
        String load();

        /** False when it was not written. */
        boolean save(String text);
    }

    /** Runs a task a moment later, so a list of matches is written once. */
    interface Later {
        void run(Runnable task);
    }

    private static final class Recent extends LinkedHashMap<Integer, Integer> {
        private final int most;

        Recent(int most) {
            super(64, 0.75f, true);
            this.most = most;
        }

        @Override
        protected boolean removeEldestEntry(Map.Entry<Integer, Integer> eldest) {
            return size() > most;
        }
    }

    private final Map<Integer, Integer> seen = new Recent(MAX_SEEN);
    private final Map<Integer, Integer> kept = new Recent(MAX_KEPT);
    private final Disk disk;
    private final Later later;
    private boolean loaded;
    private boolean unsaved;
    private boolean waiting;

    EventCompetitions(Disk disk, Later later) {
        this.disk = disk;
        this.later = later;
    }

    /** A match the app showed; {@code marked} is whether its competition is spoiler-free. */
    synchronized void note(int eventId, int competition, boolean marked) {
        if (eventId <= 0 || competition <= 0) return;
        seen.put(eventId, competition);
        if (marked) {
            load();
            Integer known = kept.put(eventId, competition);
            if (known == null || known != competition) unsaved = true;
        }
        saveLater();
    }

    /** The user just marked {@code competition}: its matches seen so far are kept too. */
    synchronized void keep(int competition) {
        load();
        for (Map.Entry<Integer, Integer> entry : seen.entrySet()) {
            if (entry.getValue() != competition) continue;
            Integer known = kept.put(entry.getKey(), competition);
            if (known == null || known != competition) unsaved = true;
        }
        saveLater();
    }

    /** The unique tournament id of a match, or null when the app has not shown that match yet. */
    synchronized Integer of(int eventId) {
        Integer competition = seen.get(eventId);
        if (competition != null) return competition;
        load();
        return kept.get(eventId);
    }

    synchronized Map<Integer, Integer> all() {
        load();
        Map<Integer, Integer> all = new HashMap<>(kept);
        all.putAll(seen);
        return all;
    }

    private void load() {
        if (loaded) return;
        String text = disk.load();
        if (text == null) return; // no Context yet: at the next call
        loaded = true;
        Map<Integer, Integer> newer = new LinkedHashMap<>(kept);
        kept.clear();
        for (String entry : text.split(",")) {
            int colon = entry.indexOf(':');
            if (colon < 0) continue;
            try {
                kept.put(Integer.valueOf(entry.substring(0, colon)), Integer.valueOf(entry.substring(colon + 1)));
            } catch (NumberFormatException unreadable) {
                // Only this match is unknown until it is seen again.
            }
        }
        kept.putAll(newer);
    }

    private void saveLater() {
        if (!unsaved || waiting) return;
        waiting = true;
        boolean asked = false;
        try {
            later.run(new Runnable() {
                @Override
                public void run() {
                    save();
                }
            });
            asked = true;
        } finally {
            if (!asked) waiting = false; // the next match asks again
        }
    }

    private synchronized void save() {
        waiting = false;
        load(); // never write over matches that were not read yet
        if (!loaded) return;
        StringBuilder text = new StringBuilder();
        for (Map.Entry<Integer, Integer> entry : kept.entrySet()) {
            if (text.length() > 0) text.append(',');
            text.append(entry.getKey()).append(':').append(entry.getValue());
        }
        if (disk.save(text.toString())) unsaved = false;
    }
}
