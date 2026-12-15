package app.pcx.rev;

import android.util.Log;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Walmart.ca: search (HTML with the page data in the __NEXT_DATA__ script; the rows carry average and count, so one request answers) and the
 * product page (per-star counts and review texts, read when the sheet opens). A page without data is a bot wall.
 */
final class RevWalmart extends RevSource {
    private static final String TAG = "PCXREV";
    static final String HOST = "https://www.walmart.ca";
    private static final String HTML = "text/html,application/xhtml+xml;q=0.9,*/*;q=0.8";

    RevWalmart() {
        super('w', RevNet.WALMART);
    }

    @Override boolean eligible(RevMatch.Prod p) {
        // the brand must match, so a product without one (loose produce) is not asked; the Loblaw house brands are not sold there
        return !p.brand.trim().isEmpty() && !RevMatch.loblaw(p.brand);
    }

    @Override RevResult.Src find(RevMatch.Prod p) throws Exception {
        String q1 = RevMatch.query(p);
        List<RevMatch.Cand> rk = RevMatch.rank(p, search(q1), 0.3);
        RevMatch.Cand win = pick(p, rk);
        if (win == null) {
            String q2 = RevMatch.queryFull(p);
            if (!q2.equalsIgnoreCase(q1)) {
                rk = RevMatch.rank(p, search(q2), 0.3);
                win = pick(p, rk);
            }
        }
        if (win == null) {
            Log.d(TAG, "nomatch w " + p.code + " [" + p.brand + " | " + p.name + "] pv=" + p.variant + " best=" + RevLookup.best(rk));
            return null;
        }
        RevResult.Src s = new RevResult.Src();
        s.id = id;
        s.key = win.url;
        s.avg = win.avg;
        s.count = win.count;
        Log.d(TAG, "match w " + p.code + " [" + p.brand + " | " + p.name + "] -> " + win.name + " " + win.avg + " (" + win.count + ") score=" + win.score);
        return s;
    }

    private static RevMatch.Cand pick(RevMatch.Prod p, List<RevMatch.Cand> ranked) {
        for (RevMatch.Cand c : ranked) if (RevMatch.sure(p, c)) return c;
        return null;
    }

    /** Search results as candidates (name, brand, description, rating, count, canonical URL). */
    static List<RevMatch.Cand> search(String query) throws Exception {
        return parseSearch(RevNet.fetch(RevNet.WALMART, HOST + "/en/search?q=" + URLEncoder.encode(query, "UTF-8"), HTML, "UTF-8"));
    }

    static List<RevMatch.Cand> parseSearch(String html) throws Exception {
        JSONObject res = obj(nextData(html), "props", "pageProps", "initialData", "searchResult");
        ArrayList<RevMatch.Cand> out = new ArrayList<>();
        JSONArray stacks = res == null ? null : res.optJSONArray("itemStacks");
        if (stacks == null) return out;
        for (int s = 0; s < stacks.length(); s++) {
            JSONArray items = stacks.getJSONObject(s).optJSONArray("items");
            if (items == null) continue;
            for (int i = 0; i < items.length(); i++) {
                JSONObject o = items.optJSONObject(i);
                if (o == null || !"Product".equals(str(o, "__typename")) || str(o, "name").isEmpty() || str(o, "canonicalUrl").isEmpty()) continue;
                RevMatch.Cand c = new RevMatch.Cand();
                c.name = str(o, "name");
                c.brand = str(o, "brand");
                c.desc = str(o, "shortDescription");
                c.avg = o.optDouble("averageRating", 0);
                c.count = o.optInt("numberOfReviews", 0);
                c.id = str(o, "usItemId");
                c.url = str(o, "canonicalUrl");
                out.add(c);
            }
        }
        return out;
    }

    static JSONObject nextData(String html) throws Exception {
        int i = html.indexOf("id=\"__NEXT_DATA__\"");
        if (i < 0) {
            RevNet.WALMART.wall("no page data");
            throw new java.io.IOException("paused");
        }
        int s = html.indexOf('>', i) + 1, e = html.indexOf("</script>", s);
        if (s <= 0 || e < 0) throw new java.io.IOException("page data cut off");
        return new JSONObject(html.substring(s, e));
    }

    @Override void detail(RevResult.Src r) throws Exception {
        parseDetail(RevNet.fetch(RevNet.WALMART, HOST + r.key, HTML, "UTF-8"), r);
    }

    static void parseDetail(String html, RevResult.Src r) throws Exception {
        JSONObject data = obj(nextData(html), "props", "pageProps", "initialData", "data");
        JSONObject rv = data == null ? null : data.optJSONObject("reviews");
        if (rv == null) return;
        int[] h = new int[6];
        h[5] = rv.optInt("ratingValueFiveCount");
        h[4] = rv.optInt("ratingValueFourCount");
        h[3] = rv.optInt("ratingValueThreeCount");
        h[2] = rv.optInt("ratingValueTwoCount");
        h[1] = rv.optInt("ratingValueOneCount");
        ArrayList<RevResult.Review> list = new ArrayList<>();
        int raw = cards(rv.optJSONArray("customerReviews"), list);
        int total = rv.optInt("totalReviewCount", 0);
        double avg = rv.optDouble("averageOverallRating", 0);
        if (total > 0) r.count = total;
        if (avg > 0) r.avg = avg;
        r.hist = h;
        r.reviews.clear();
        r.reviews.addAll(list);
        // the product page holds the first page of the reviews; the reviews pages (10 texts each) hold the rest
        r.next = 2;
        r.more = raw > 0 && raw < rv.optInt("reviewsWithTextCount", total);
        r.detail = true;
    }

    /** The next reviews page (/en/reviews/product/<usItemId>?page=N, the product page's "See all reviews" link), asked while the sheet scrolls. */
    @Override boolean page(RevResult.Src r) throws Exception {
        if (!r.more || r.next < 2) return false;
        String item = r.key.substring(r.key.lastIndexOf('/') + 1);
        int q = item.indexOf('?');
        if (q >= 0) item = item.substring(0, q);
        JSONObject data = obj(nextData(RevNet.fetch(RevNet.WALMART, HOST + "/en/reviews/product/" + URLEncoder.encode(item, "UTF-8") + "?page=" + r.next, HTML, "UTF-8")),
            "props", "pageProps", "initialData", "data");
        JSONObject rv = data == null ? null : data.optJSONObject("reviews");
        ArrayList<RevResult.Review> list = new ArrayList<>();
        int raw = rv == null ? 0 : cards(rv.optJSONArray("customerReviews"), list);
        r.more = raw > 0 && r.next * 10 < rv.optInt("reviewsWithTextCount", r.count) && r.next < 100;
        r.next++;
        r.reviews.addAll(list);
        return true;
    }

    /** The review cards of a page into out; returns how many entries the page had (before dropping empty ones). */
    private static int cards(JSONArray arr, List<RevResult.Review> out) {
        for (int i = 0; arr != null && i < arr.length(); i++) {
            JSONObject j = arr.optJSONObject(i);
            if (j == null) continue;
            RevResult.Review x = new RevResult.Review();
            x.stars = j.optInt("rating", 0);
            x.title = str(j, "reviewTitle").trim();
            x.text = str(j, "reviewText").trim();
            x.time = time(str(j, "reviewSubmissionTime"));
            x.who = str(j, "userNickname").trim();
            JSONArray badges = j.optJSONArray("badges");
            for (int b = 0; badges != null && b < badges.length(); b++) {
                JSONObject bj = badges.optJSONObject(b);
                if (bj != null && "verifiedPurchaser".equals(str(bj, "id"))) x.verified = true;
            }
            if (x.stars < 1 || x.stars > 5 || (x.title.isEmpty() && x.text.isEmpty())) continue;
            out.add(x);
        }
        return arr == null ? 0 : arr.length();
    }
}
