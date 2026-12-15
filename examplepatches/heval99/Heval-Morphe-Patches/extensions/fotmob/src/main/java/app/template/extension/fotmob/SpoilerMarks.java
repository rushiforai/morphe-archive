package app.template.extension.fotmob;

import java.util.Map;
import java.util.Set;

/**
 * The pure part of what Spoiler-free keeps with each marked match (no Android or settings access, so
 * SpoilerMarksTest runs it on the JVM): the match's league id, its parent league id and its kickoff
 * (epoch ms), 0 when unknown. The marks themselves stay plain match ids in the "Marked matches" list
 * (the old format); this is a side record, filled when the user marks the match and again whenever a
 * hook sees the marked Match, so marks made before it existed get it too.
 *
 * <p>It is needed for one case only: "Keep final scores hidden" with a marked match. Once the match is
 * over it leaves its league table's list of running matches, and the table still holds its result.
 */
final class SpoilerMarks {
    private SpoilerMarks() {
    }

    /** One record: league id, parent league id, kickoff in epoch ms; 0 = unknown. */
    static final class Meta {
        final int league;
        final int parent;
        final long kickoff;

        Meta(int league, int parent, long kickoff) {
            this.league = Math.max(0, league);
            this.parent = Math.max(0, parent);
            this.kickoff = Math.max(0L, kickoff);
        }
    }

    /** "47,0,1765800000000". */
    static String encode(Meta meta) {
        return meta.league + "," + meta.parent + "," + meta.kickoff;
    }

    /** The record of {@link #encode}, null for null or anything malformed. */
    static Meta decode(String value) {
        if (value == null) return null;
        String[] parts = value.split(",", -1);
        if (parts.length != 3) return null;
        try {
            return new Meta(Integer.parseInt(parts[0].trim()), Integer.parseInt(parts[1].trim()), Long.parseLong(parts[2].trim()));
        } catch (NumberFormatException malformed) {
            return null;
        }
    }

    /** {@code old} with its unknown (0) values filled from the new ones; known values are kept. */
    static Meta merge(Meta old, int league, int parent, long kickoff) {
        if (old == null) return new Meta(league, parent, kickoff);
        return new Meta(
                old.league > 0 ? old.league : league,
                old.parent > 0 ? old.parent : parent,
                kickoff > 0 ? kickoff : old.kickoff);
    }

    /**
     * The "Keep final scores hidden" rule for a league table with id {@code tableLeague}: true while a
     * marked match ({@code marked}, the "Marked matches" ids) of that league, by its league or parent
     * id, has kicked off ({@code now} at or after its kickoff). An unknown kickoff counts as kicked off,
     * so the table stays hidden rather than show a result; a mark with no record (its league is not
     * known yet) is skipped.
     */
    static boolean keepsTableHidden(int tableLeague, Set<String> marked, Map<String, String> records, long now) {
        if (tableLeague <= 0 || marked == null || records == null || marked.isEmpty()) return false;
        for (String id : marked) {
            Meta meta = decode(records.get(id));
            if (meta == null) continue;
            if (meta.league != tableLeague && meta.parent != tableLeague) continue;
            if (meta.kickoff <= 0 || now >= meta.kickoff) return true;
        }
        return false;
    }
}
