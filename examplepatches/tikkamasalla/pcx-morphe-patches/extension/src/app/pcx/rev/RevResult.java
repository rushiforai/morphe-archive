package app.pcx.rev;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * One cached lookup for a PC product code: "no match", or what the outside sources know about the same product. Every source that matched is a
 * Src (average, count, per-star counts, review texts); average, count, histogram and the review list the UI shows are the MERGE of all of them
 * (average weighted by review count, counts added, reviews newest first with exact duplicate texts removed). No source is named in the UI.
 */
final class RevResult {
    static final class Review {
        int stars;
        String title = "", text = "", who = "";
        long time;
        boolean verified;
    }

    /** One outside source's answer for the product. id is the provider letter (w, c, a); key identifies the product there (path or id). */
    static final class Src {
        char id;
        String key = "";
        double avg;
        int count;
        /** Per-star counts, index 1..5; all zero until known (detail = true once the histogram and reviews are in). */
        int[] hist = new int[6];
        boolean detail;
        /** When the last detail fetch failed (not saved). */
        long failedAt;
        /** When the detail (review file) was fetched; a GitHub review file ('a') older than DETAIL_TTL is fetched again when the sheet opens. */
        long detailTs;
        /** Paged sources (Costco, Walmart): where the next page of texts starts (offset or page number), and whether there is one. */
        int next;
        volatile boolean more;

        /** A GitHub review file is fetched again when it is older than DETAIL_TTL, or older than REFETCH_MS and holds fewer reviews than the count (the crawl is still adding to it). */
        boolean stale() {
            if (!detail || id != 'a') return false;
            long age = System.currentTimeMillis() - detailTs;
            return age > DETAIL_TTL || (reviews.size() < count && age > REFETCH_MS);
        }
        final ArrayList<Review> reviews = new ArrayList<>();
    }

    /** Cache life of a review file from GitHub (the crawl pushes bigger files over time). */
    static final long DETAIL_TTL = 2L * 24 * 3600 * 1000;
    /** A file with fewer reviews than its count is fetched again after this long. */
    static final long REFETCH_MS = 3600L * 1000;

    boolean none;
    long ts;
    /** Time of the last attempt to fill the sources in miss. */
    long tried;
    String code;
    /** Variant (RevMatch.REG / ZERO / DIET / SUGARFREE) the product had when this was looked up, so a later, better verdict redoes it. */
    int pv;
    /** Provider letters that could not answer when this was looked up (wall, timeout, index still building): only those are asked again later. */
    String miss = "";
    final ArrayList<Src> srcs = new ArrayList<>();

    // merged view (see merge())
    double avg;
    int count;
    int[] hist = new int[6];
    final ArrayList<Review> reviews = new ArrayList<>();

    static RevResult none(String code) {
        RevResult r = new RevResult();
        r.none = true;
        r.code = code;
        r.ts = System.currentTimeMillis();
        return r;
    }

    Src src(char id) {
        for (Src s : srcs) if (s.id == id) return s;
        return null;
    }

    /** Set while PcxRev.details fetches and merges (the sources can already say detail before merge() has run). */
    volatile boolean filling;

    /** True when some source still has to fetch its histogram and reviews (prefetched when the product page shows the row). A source whose fetch just failed is not waited for (the sheet shows what it has; the next open tries again). */
    boolean needsDetail() {
        if (filling) return true;
        long now = System.currentTimeMillis();
        for (Src s : srcs) if ((!s.detail || s.stale()) && now - s.failedAt > 60000) return true;
        return false;
    }

    /** True when a source has more review texts than it fetched so far (the sheet pages them in as it scrolls). */
    boolean hasMore() {
        for (Src s : srcs) if (s.detail && s.more) return true;
        return false;
    }

    /** Recomputes the merged numbers and the review list from the sources (locked: the open sheet copies the list while a page merges). */
    synchronized void merge() {
        double sum = 0;
        int n = 0;
        int[] h = new int[6];
        ArrayList<Review> all = new ArrayList<>();
        for (Src s : srcs) {
            if (s.count <= 0) continue;
            sum += s.avg * s.count;
            n += s.count;
            int[] sh = s.hist;
            int tot = sh[1] + sh[2] + sh[3] + sh[4] + sh[5];
            if (tot == s.count) {
                for (int i = 1; i <= 5; i++) h[i] += sh[i];
            } else if (tot > 0) {
                // histogram of a sample (or an older count): scaled to the source's count
                int left = s.count;
                for (int i = 5; i >= 1; i--) {
                    int v = i == 1 ? left : (int) Math.round((double) sh[i] * s.count / tot);
                    v = Math.min(v, left);
                    h[i] += v;
                    left -= v;
                }
            } else if (!s.reviews.isEmpty()) {
                int m = s.reviews.size(), left = s.count;
                int[] c = new int[6];
                for (Review x : s.reviews) c[x.stars]++;
                for (int i = 5; i >= 1; i--) {
                    int v = i == 1 ? left : (int) Math.round((double) c[i] * s.count / m);
                    v = Math.min(v, left);
                    h[i] += v;
                    left -= v;
                }
            }
            all.addAll(s.reviews);
        }
        avg = n == 0 ? 0 : sum / n;
        count = n;
        hist = h;
        Collections.sort(all, new Comparator<Review>() {
            @Override public int compare(Review a, Review b) {
                return Long.compare(b.time, a.time);
            }
        });
        reviews.clear();
        HashSet<String> seen = new HashSet<>();
        for (Review x : all) {
            String key = (x.title + "|" + x.text).replaceAll("\\s+", " ").trim().toLowerCase(java.util.Locale.ROOT);
            if (key.length() > 1 && !seen.add(key)) continue;
            reviews.add(x);
        }
    }

    JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("v", 3).put("ts", ts).put("tr", tried).put("code", code).put("none", none).put("pv", pv).put("miss", miss);
        JSONArray sa = new JSONArray();
        for (Src s : srcs) {
            JSONObject j = new JSONObject().put("id", String.valueOf(s.id)).put("k", s.key).put("a", s.avg).put("n", s.count).put("d", s.detail).put("dt", s.detailTs).put("nx", s.next).put("mo", s.more);
            JSONArray h = new JSONArray();
            for (int i = 1; i <= 5; i++) h.put(s.hist[i]);
            j.put("h", h);
            JSONArray rv = new JSONArray();
            for (Review x : s.reviews) {
                rv.put(new JSONObject().put("s", x.stars).put("ti", x.title).put("tx", x.text).put("t", x.time).put("u", x.who).put("vf", x.verified));
            }
            j.put("rv", rv);
            sa.put(j);
        }
        o.put("srcs", sa);
        return o;
    }

    static RevResult fromJson(JSONObject o) throws JSONException {
        RevResult r = new RevResult();
        r.ts = o.getLong("ts");
        r.code = o.optString("code");
        r.none = o.optBoolean("none");
        r.pv = o.optInt("pv");
        r.tried = o.optLong("tr", r.ts);
        r.miss = o.optString("miss", "");
        JSONArray sa = o.optJSONArray("srcs");
        for (int k = 0; sa != null && k < sa.length(); k++) {
            JSONObject j = sa.getJSONObject(k);
            Src s = new Src();
            s.id = j.getString("id").charAt(0);
            s.key = j.optString("k");
            s.avg = j.optDouble("a");
            s.count = j.optInt("n");
            s.detail = j.optBoolean("d");
            s.detailTs = j.optLong("dt", 0);
            s.next = j.optInt("nx", 0);
            s.more = j.optBoolean("mo", false);
            // a Costco or Walmart entry saved before paging holds the first page only: its texts are read again (with paging) when the sheet opens
            if ((s.id == 'c' || s.id == 'w') && !j.has("nx")) s.detail = false;
            JSONArray h = j.optJSONArray("h");
            for (int i = 1; i <= 5 && h != null; i++) s.hist[i] = h.optInt(i - 1);
            JSONArray rv = j.optJSONArray("rv");
            for (int i = 0; rv != null && i < rv.length(); i++) {
                JSONObject q = rv.getJSONObject(i);
                Review x = new Review();
                x.stars = q.optInt("s");
                x.title = q.optString("ti");
                x.text = q.optString("tx");
                x.time = q.optLong("t");
                x.who = q.optString("u");
                x.verified = q.optBoolean("vf");
                s.reviews.add(x);
            }
            r.srcs.add(s);
        }
        r.none = r.none || r.srcs.isEmpty();
        r.merge();
        return r;
    }
}
