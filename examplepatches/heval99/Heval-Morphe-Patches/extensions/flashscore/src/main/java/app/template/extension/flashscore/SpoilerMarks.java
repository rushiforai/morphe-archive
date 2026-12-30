package app.template.extension.flashscore;

import java.util.Map;
import java.util.Set;

/**
 * The pure part of Spoiler-free mode's rules and of what it keeps with each marked match (no
 * Android or settings access, so SpoilerMarksTest runs it on the JVM).
 *
 * <p>The marks stay plain event ids in the "Marked matches" list (the old format). Next to them
 * SpoilerFree keeps one side record per marked match: its competition (the league's stage id, its
 * season's tournament id and its template id) and the last stage type a list row showed for it
 * (Flashscore's own Scheduled 1, Live 2, Finished 3; 0 = not seen yet). The record is filled when
 * the user marks the match and again whenever a list row of the marked match is bound, so marks
 * made before records existed get one at the next bind.
 *
 * <p>The rule (the same as Sofascore's and FotMob's): a marked match is hidden until it is over;
 * "Keep final scores hidden" keeps it hidden after full time too. A match that was not seen
 * finished counts as not over (a stale "Scheduled" or "Live" keeps it hidden), so a failure to
 * see the final whistle never shows a result.
 */
final class SpoilerMarks {
    /** Flashscore's stage type ids (the app's stage-type enum: Scheduled 1, Live 2, Finished 3). */
    static final int UNKNOWN = 0;
    static final int SCHEDULED = 1;
    static final int LIVE = 2;
    static final int FINISHED = 3;

    private SpoilerMarks() {
    }

    /** One record; empty strings and {@link #UNKNOWN} mean "not known". */
    static final class Meta {
        final String stage;
        final String tournament;
        final String template;
        final int stageType;

        Meta(String stage, String tournament, String template, int stageType) {
            this.stage = clean(stage);
            this.tournament = clean(tournament);
            this.template = clean(template);
            this.stageType = stageType >= SCHEDULED && stageType <= FINISHED ? stageType : UNKNOWN;
        }
    }

    /** The separator of {@link #encode}; Flashscore ids are letters, digits and '_'. */
    private static final String SEPARATOR = ",";

    private static String clean(String value) {
        if (value == null) return "";
        String trimmed = value.trim();
        return trimmed.contains(SEPARATOR) ? "" : trimmed;
    }

    /**
     * A league's stage id as the standings screens get it. The feed's header id can come as
     * "&lt;sport&gt;;&lt;stage&gt;" (the league id form), so only the part after the last ';' counts.
     */
    static String stageId(String value) {
        if (value == null) return "";
        int cut = value.lastIndexOf(';');
        return (cut >= 0 ? value.substring(cut + 1) : value).trim();
    }

    /** "stage,tournament,template,stageType". */
    static String encode(Meta meta) {
        return meta.stage + SEPARATOR + meta.tournament + SEPARATOR + meta.template + SEPARATOR + meta.stageType;
    }

    /** The record of {@link #encode}, null for null or anything malformed. */
    static Meta decode(String value) {
        if (value == null) return null;
        String[] parts = value.split(SEPARATOR, -1);
        if (parts.length != 4) return null;
        try {
            return new Meta(parts[0], parts[1], parts[2], Integer.parseInt(parts[3].trim()));
        } catch (NumberFormatException malformed) {
            return null;
        }
    }

    /**
     * {@code old} with the new values: a known new id replaces an unknown one (ids of a match never
     * change), and a known new stage type always replaces the old one (the match moved on).
     */
    static Meta merge(Meta old, String stage, String tournament, String template, int stageType) {
        Meta fresh = new Meta(stage, tournament, template, stageType);
        if (old == null) return fresh;
        return new Meta(
                fresh.stage.isEmpty() ? old.stage : fresh.stage,
                fresh.tournament.isEmpty() ? old.tournament : fresh.tournament,
                fresh.template.isEmpty() ? old.template : fresh.template,
                fresh.stageType != UNKNOWN ? fresh.stageType : old.stageType);
    }

    /**
     * Whether a match's score and result data are hidden: it is marked, and it was not seen finished
     * or the user keeps final scores hidden too.
     */
    static boolean hides(boolean marked, int stageType, boolean keepFinal) {
        if (!marked) return false;
        return keepFinal || stageType != FINISHED;
    }

    /**
     * The long-press entry of a match. {@code everything}: a mark hides its scores in lists and on its page and its
     * alerts right now. With one of those off, or a finished match whose result is shown, only the mark is promised.
     */
    static String menuTitle(boolean marked, boolean everything) {
        if (marked) return everything ? "Show score" : "Remove the spoiler-free mark";
        return everything ? "Hide score and alerts" : "Mark as spoiler-free";
    }

    /** The toast after {@link #menuTitle}'s entry; {@code marked} is the new state. */
    static String menuResult(boolean marked, boolean everything) {
        if (!marked) return everything ? "Score shown again" : "Spoiler-free mark removed";
        return everything ? "Score and alerts hidden for this match" : "Marked. Patch settings, Scores and spoilers, says what is hidden.";
    }

    /**
     * Whether a standings screen for stage {@code stage} or tournament {@code tournament} gives a
     * marked match away: a marked match ({@code marked}, the "Marked matches" ids) of the same stage
     * or season is hidden by {@link #hides}. A mark without a record (its competition is not known
     * yet) is skipped. Matching by season too covers every group and stage of that season.
     */
    static boolean hidesTable(String stage, String tournament, Set<String> marked, Map<String, String> records, boolean keepFinal) {
        String wantStage = stageId(stage);
        String wantTournament = tournament == null ? "" : tournament.trim();
        if ((wantStage.isEmpty() && wantTournament.isEmpty()) || marked == null || records == null || marked.isEmpty()) return false;
        for (String id : marked) {
            Meta meta = decode(records.get(id));
            if (meta == null) continue;
            boolean same = !wantStage.isEmpty() && wantStage.equals(stageId(meta.stage))
                    || !wantTournament.isEmpty() && wantTournament.equals(meta.tournament);
            if (same && hides(true, meta.stageType, keepFinal)) return true;
        }
        return false;
    }
}
