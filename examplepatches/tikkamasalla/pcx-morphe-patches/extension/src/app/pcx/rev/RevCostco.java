package app.pcx.rev;

import android.util.Log;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Costco.ca through its Bazaarvoice review service (the public display key the site's own pages use): products.json?search= answers with
 * average, count and per-star counts in one request; reviews.json gives the review texts when the sheet opens. Costco sells no Loblaw house
 * brands, so those products are not asked.
 */
final class RevCostco extends RevSource {
    private static final String TAG = "PCXREV";
    private static final String BASE = "https://api.bazaarvoice.com/data/";
    private static final String COMMON = "apiversion=5.5&passkey=l7o783yf16tmpcr2d9dwkm783&displaycode=20040_1_0-en_ca";
    private static final String JSON = "application/json,*/*;q=0.5";

    RevCostco() {
        super('c', RevNet.COSTCO);
    }

    @Override boolean eligible(RevMatch.Prod p) {
        return !p.brand.trim().isEmpty() && !RevMatch.loblaw(p.brand);
    }

    @Override RevResult.Src find(RevMatch.Prod p) throws Exception {
        // one request: the review service's search is word based, so the identity-word query is enough (no second, wider query)
        List<RevMatch.Cand> rk = RevMatch.rank(p, search(RevMatch.query(p)), 0.3);
        RevMatch.Cand win = pick(p, rk);
        if (win == null) {
            Log.d(TAG, "nomatch c " + p.code + " [" + p.brand + " | " + p.name + "] pv=" + p.variant + " best=" + RevLookup.best(rk));
            return null;
        }
        RevResult.Src s = new RevResult.Src();
        s.id = id;
        s.key = win.id;
        s.avg = win.avg;
        s.count = win.count;
        s.hist = win.hist == null ? new int[6] : win.hist;
        Log.d(TAG, "match c " + p.code + " [" + p.brand + " | " + p.name + "] -> " + win.name + " " + win.avg + " (" + win.count + ") score=" + win.score);
        return s;
    }

    private static RevMatch.Cand pick(RevMatch.Prod p, List<RevMatch.Cand> ranked) {
        for (RevMatch.Cand c : ranked) if (RevMatch.sure(p, c)) return c;
        return null;
    }

    static List<RevMatch.Cand> search(String query) throws Exception {
        String body = RevNet.fetch(RevNet.COSTCO, BASE + "products.json?" + COMMON + "&search=" + URLEncoder.encode(query, "UTF-8")
            + "&Stats=Reviews&Filter=TotalReviewCount:gte:1&Limit=20", JSON, "UTF-8");
        return parseSearch(body);
    }

    static List<RevMatch.Cand> parseSearch(String body) throws Exception {
        JSONObject root = new JSONObject(body);
        ArrayList<RevMatch.Cand> out = new ArrayList<>();
        if (root.optBoolean("HasErrors")) {
            Log.w(TAG, "costco search errors " + root.optJSONArray("Errors"));
            return out;
        }
        JSONArray res = root.optJSONArray("Results");
        for (int i = 0; res != null && i < res.length(); i++) {
            JSONObject o = res.optJSONObject(i);
            JSONObject st = o == null ? null : o.optJSONObject("ReviewStatistics");
            if (o == null || st == null || str(o, "Name").isEmpty()) continue;
            RevMatch.Cand c = new RevMatch.Cand();
            c.name = str(o, "Name");
            JSONObject b = o.optJSONObject("Brand");
            c.brand = b == null ? "" : str(b, "Name");
            c.desc = str(o, "Description");
            c.avg = st.optDouble("AverageOverallRating", 0);
            c.count = st.optInt("TotalReviewCount", 0);
            c.id = str(o, "Id");
            int[] h = new int[6];
            JSONArray d = st.optJSONArray("RatingDistribution");
            for (int k = 0; d != null && k < d.length(); k++) {
                JSONObject e = d.optJSONObject(k);
                int v = e == null ? 0 : e.optInt("RatingValue");
                if (v >= 1 && v <= 5) h[v] = e.optInt("Count");
            }
            c.hist = h;
            if (!c.id.isEmpty()) out.add(c);
        }
        return out;
    }

    /** Reviews per request; the sheet asks for the next page when the reader nears the end of the list. */
    private static final int PAGE = 30;

    @Override void detail(RevResult.Src r) throws Exception {
        r.next = 0;
        ArrayList<RevResult.Review> list = new ArrayList<>();
        fetch(r, list);
        r.reviews.clear();
        r.reviews.addAll(list);
        r.detail = true;
    }

    @Override boolean page(RevResult.Src r) throws Exception {
        if (!r.more) return false;
        ArrayList<RevResult.Review> list = new ArrayList<>();
        fetch(r, list);
        r.reviews.addAll(list);
        return true;
    }

    /** One page of review texts from offset r.next; moves r.next past it and says in r.more whether the service has more. */
    private static void fetch(RevResult.Src r, List<RevResult.Review> list) throws Exception {
        String body = RevNet.fetch(RevNet.COSTCO, BASE + "reviews.json?" + COMMON + "&Filter=ProductId:" + URLEncoder.encode(r.key, "UTF-8")
            + "&Sort=Helpfulness:desc,SubmissionTime:desc&Offset=" + r.next + "&Limit=" + PAGE, JSON, "UTF-8");
        JSONObject root = new JSONObject(body);
        JSONArray res = root.optJSONArray("Results");
        int raw = res == null ? 0 : res.length();
        for (int i = 0; i < raw; i++) {
            JSONObject j = res.optJSONObject(i);
            if (j == null) continue;
            RevResult.Review x = new RevResult.Review();
            x.stars = j.optInt("Rating", 0);
            x.title = str(j, "Title").trim();
            x.text = str(j, "ReviewText").trim();
            x.time = time(str(j, "SubmissionTime"));
            x.who = str(j, "UserNickname").trim();
            JSONObject badges = j.optJSONObject("Badges");
            x.verified = badges != null && badges.has("verifiedPurchaser");
            if (x.stars < 1 || x.stars > 5 || (x.title.isEmpty() && x.text.isEmpty())) continue;
            list.add(x);
        }
        r.next += raw;
        r.more = raw > 0 && r.next < root.optInt("TotalResults", 0);
    }
}
