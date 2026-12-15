package app.pcx.rev;

import java.util.Calendar;
import java.util.TimeZone;
import org.json.JSONObject;

/**
 * One outside source of ratings. find() answers for a PC product with a Src (average, count, per-star counts when the search already has them)
 * or null (no confident match); it throws when the source cannot answer now (paused after a wall, timeout), and the lookup then remembers the source as missing and asks it again later. detail() fills the per-star counts and review texts
 * that find() did not bring (done when the reviews sheet opens).
 */
abstract class RevSource {
    final char id;
    final RevNet.Gate gate;

    RevSource(char id, RevNet.Gate gate) {
        this.id = id;
        this.gate = gate;
    }

    /** True when this source can be asked about the product at all (brand rules). */
    abstract boolean eligible(RevMatch.Prod p);

    /** True when the source is only asked from the product page the owner opens, never by the background prefetch. */
    boolean pageOnly() {
        return false;
    }

    /** True when find() answers from local data without a request (the index): a result that is missing such a source is refilled as soon as it is ready. */
    boolean instant() {
        return false;
    }

    /** True when the source can answer right now (not paused). */
    boolean ready() {
        return !gate.blocked();
    }

    abstract RevResult.Src find(RevMatch.Prod p) throws Exception;

    abstract void detail(RevResult.Src s) throws Exception;

    /** Appends the next page of review texts to s.reviews (s.more says whether another is left). False when the source has no further page. */
    boolean page(RevResult.Src s) throws Exception {
        return false;
    }

    /** Lookup order (all run in parallel): the exact-code mirror first, the two community sources, Costco, Walmart last (it is only asked while its gate is open). */
    static final RevSource[] ALL = {new RevPc(), new RevChick(), new RevGcr(), new RevCostco(), new RevWalmart()};

    static RevSource byId(char id) {
        for (RevSource s : ALL) if (s.id == id) return s;
        return null;
    }

    static String str(JSONObject o, String k) {
        if (o == null || o.isNull(k)) return "";
        return o.optString(k, "");
    }

    static JSONObject obj(JSONObject o, String... path) {
        for (String k : path) {
            if (o == null) return null;
            o = o.optJSONObject(k);
        }
        return o;
    }

    /** Milliseconds of a date written "2023-05-25..." (ISO) or "9/3/2025" (month/day/year); 0 when unreadable. */
    static long time(String s) {
        try {
            if (s == null) return 0;
            s = s.trim();
            int y, m, d;
            if (s.length() >= 10 && s.charAt(4) == '-') {
                y = Integer.parseInt(s.substring(0, 4));
                m = Integer.parseInt(s.substring(5, 7));
                d = Integer.parseInt(s.substring(8, 10));
            } else {
                String[] p = s.split("/");
                m = Integer.parseInt(p[0].trim());
                d = Integer.parseInt(p[1].trim());
                y = Integer.parseInt(p[2].trim().substring(0, 4));
            }
            Calendar c = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            c.clear();
            c.set(y, m - 1, d);
            return c.getTimeInMillis();
        } catch (Throwable t) {
            return 0;
        }
    }
}
