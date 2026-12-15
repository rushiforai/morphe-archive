package app.pcx.rev;

import android.util.Log;
import java.io.IOException;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * canadagroceryreviews.ca: a Canadian grocery catalogue built from the PC Express catalogue itself (its product id is "prod_bulk_" + the PC
 * product number, e.g. 21543057_EA is prod_bulk_21543057), so the product is found by its number, not by a name: no matching, no wrong
 * product. The site's own reviews endpoint (/api/product-reviews.php, the one its product page calls) answers with average, count and the
 * review texts in one request; many products have 1 or 2 reviews, none is "no match". Product page only: the prefetch never asks it.
 */
final class RevGcr extends RevSource {
    private static final String TAG = "PCXREV";
    private static final String URL = "https://canadagroceryreviews.ca/api/product-reviews.php?limit=50&offset=0&productId=prod_bulk_";

    RevGcr() {
        super('g', RevNet.GCR);
    }

    /** The digits of a PC product code ("21543057_EA" -> "21543057"), empty when the code is not a PC number. */
    static String number(String code) {
        if (code == null) return "";
        int i = 0;
        while (i < code.length() && Character.isDigit(code.charAt(i))) i++;
        return i >= 6 && (i == code.length() || code.charAt(i) == '_') ? code.substring(0, i) : "";
    }

    @Override boolean pageOnly() {
        return true;
    }

    @Override boolean eligible(RevMatch.Prod p) {
        return !number(p.code).isEmpty();
    }

    @Override RevResult.Src find(RevMatch.Prod p) throws Exception {
        String n = number(p.code);
        JSONObject j = new JSONObject(RevNet.fetch(RevNet.GCR, URL + n, "application/json,*/*;q=0.5", "UTF-8"));
        if (!j.optBoolean("ok")) throw new IOException("gcr answer");
        int total = j.optInt("totalReviews", 0);
        double avg = j.optDouble("averageRating", 0);
        if (total < 1 || avg <= 0) {
            Log.d(TAG, "nomatch g " + p.code + " [" + p.brand + " | " + p.name + "]");
            return null;
        }
        RevResult.Src s = new RevResult.Src();
        s.id = id;
        s.key = n;
        s.avg = avg;
        s.count = total;
        JSONArray rv = j.optJSONArray("reviews");
        for (int i = 0; rv != null && i < rv.length(); i++) {
            JSONObject o = rv.optJSONObject(i);
            if (o == null) continue;
            RevResult.Review x = new RevResult.Review();
            x.stars = o.optInt("rating", 0);
            x.text = str(o, "text").trim();
            x.who = str(o, "authorName").trim();
            x.time = o.optLong("createdAt", 0) * 1000;
            if (x.stars < 1 || x.stars > 5 || x.text.isEmpty()) continue;
            s.reviews.add(x);
        }
        if (s.count == s.reviews.size()) for (RevResult.Review x : s.reviews) s.hist[x.stars]++;
        s.detail = true;
        Log.d(TAG, "match g " + p.code + " [" + p.brand + " | " + p.name + "] " + s.avg + " (" + s.count + ")");
        return s;
    }

    @Override void detail(RevResult.Src s) {
        s.detail = true;
    }
}
