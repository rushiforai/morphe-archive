package app.pcx.rev;

import android.util.Log;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * ChickAdvisor (community reviews, almost every product, every brand), through a mirror. The star numbers (average, count) come from the index
 * that ships inside the app (RevIndex, matched with RevMatch.loose): no request, answered at once, also for tiles. The review texts of the
 * matched product are one small file on GitHub (raw.githubusercontent.com/<REPO>/main/r/<aa>/<slug>.json.gz, gzip JSON with every review the crawl has),
 * fetched when the reviews sheet opens and kept 2 days (RevResult.DETAIL_TTL); only when GitHub cannot answer is the product's own ChickAdvisor page read (its JSON-LD
 * has the same data). The brand listings and the site's search are not used any more.
 */
final class RevChick extends RevSource {
    private static final String TAG = "PCXREV";
    static final String HOST = "https://www.chickadvisor.com";
    static final String MIRROR = "https://raw.githubusercontent.com/tikkamasalla/ca-grocery-reviews/main/r/";
    private static final String HTML = "text/html,application/xhtml+xml;q=0.9,*/*;q=0.8";

    RevChick() {
        super('a', RevNet.CHICK);
    }

    @Override boolean eligible(RevMatch.Prod p) {
        return !p.brand.trim().isEmpty();
    }

    /** Answers once the index is loaded (a background thread loads it after the first tile or product page asks). */
    @Override boolean ready() {
        RevIndex.ensure();
        return RevIndex.ready();
    }

    @Override boolean instant() {
        return true;
    }

    @Override RevResult.Src find(RevMatch.Prod p) throws Exception {
        if (!ready()) throw new IOException("partial");
        RevIndex.Hit h = RevIndex.match(p);
        if (h == null) {
            Log.d(TAG, "nomatch a " + p.code + " [" + p.brand + " | " + p.name + "]");
            return null;
        }
        RevResult.Src s = new RevResult.Src();
        s.id = id;
        s.key = RevIndex.keyOf(h);
        s.avg = h.avg;
        s.count = h.count;
        Log.d(TAG, "match a " + p.code + " [" + p.brand + " | " + p.name + "] -> " + String.join(" + ", h.names) + " " + s.avg + " (" + s.count + ")");
        return s;
    }

    /** The review texts: for every merged entry (s.key lists the slugs, comma separated) the GitHub mirror file first, the live product page when that fails. */
    @Override void detail(RevResult.Src s) throws Exception {
        ArrayList<RevResult.Review> all = new ArrayList<>();
        for (String slug : s.key.split(",")) {
            if (slug.isEmpty()) continue;
            all.addAll(detailOne(slug).reviews);
        }
        s.reviews.clear();
        s.reviews.addAll(all);
        java.util.Arrays.fill(s.hist, 0);
        if (s.count < s.reviews.size()) s.count = s.reviews.size();
        if (s.count == s.reviews.size()) for (RevResult.Review x : s.reviews) s.hist[x.stars]++;
        s.detail = true;
        s.detailTs = System.currentTimeMillis();
    }

    private static RevResult.Src detailOne(String slug) throws Exception {
        RevResult.Src got = null;
        try {
            byte[] gz = RevNet.fetchBytes(RevNet.GITHUB, MIRROR + folder(slug) + "/" + slug + ".json.gz", "application/octet-stream,*/*;q=0.5");
            got = parseMirror(gz);
            Log.d(TAG, "detail a " + slug + " from mirror: " + got.reviews.size() + " reviews");
        } catch (Exception e) {
            Log.d(TAG, "detail a " + slug + " mirror failed (" + e.getMessage() + "), live page");
        }
        if (got == null) {
            got = parseProduct(RevNet.fetch(RevNet.CHICK, HOST + "/item/" + slug + "/", HTML, "windows-1252"));
            if (got == null) throw new IOException("no review data");
            Log.d(TAG, "detail a " + slug + " from live page: " + got.reviews.size() + " reviews");
        }
        return got;
    }

    /** The folder of a slug in the mirror: its first two characters. */
    static String folder(String slug) {
        return slug.length() >= 2 ? slug.substring(0, 2) : (slug + "_").substring(0, 2);
    }

    /** A mirror file (gzip JSON: name, avg, count, reviews[{author, date, rating, title, body}]). */
    static RevResult.Src parseMirror(byte[] gz) throws Exception {
        InputStream in = new GZIPInputStream(new java.io.ByteArrayInputStream(gz));
        ByteArrayOutputStream bo = new ByteArrayOutputStream(gz.length * 4);
        byte[] buf = new byte[16384];
        int n;
        while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
        JSONObject j = new JSONObject(new String(bo.toByteArray(), "UTF-8"));
        RevResult.Src s = new RevResult.Src();
        s.id = 'a';
        s.avg = j.optDouble("avg", 0);
        s.count = j.optInt("count", 0);
        JSONArray rv = j.optJSONArray("reviews");
        for (int i = 0; rv != null && i < rv.length(); i++) {
            JSONObject o = rv.optJSONObject(i);
            if (o == null) continue;
            RevResult.Review x = new RevResult.Review();
            x.stars = (int) Math.round(o.optDouble("rating", 0));
            x.title = str(o, "title").trim();
            x.text = str(o, "body").trim();
            x.time = time(str(o, "date"));
            String a = str(o, "author").trim();
            x.who = "Anonymous".equalsIgnoreCase(a) ? "" : a;
            if (x.stars < 1 || x.stars > 5 || (x.title.isEmpty() && x.text.isEmpty())) continue;
            s.reviews.add(x);
        }
        return s;
    }

    /** The Product block of a product page: average, count and the review texts it lists (null when there is none). */
    static RevResult.Src parseProduct(String html) throws Exception {
        Matcher m = Pattern.compile("<script[^>]*ld\\+json[^>]*>(.*?)</script>", Pattern.DOTALL).matcher(html);
        while (m.find()) {
            JSONObject j;
            try {
                j = new JSONObject(m.group(1).trim());
            } catch (Throwable t) {
                continue;
            }
            JSONObject ar = j.optJSONObject("aggregateRating");
            if (!"Product".equals(j.optString("@type")) || ar == null) continue;
            RevResult.Src s = new RevResult.Src();
            s.id = 'a';
            s.avg = ar.optDouble("ratingValue", 0);
            s.count = ar.optInt("reviewCount", 0);
            JSONArray rv = j.optJSONArray("review");
            for (int i = 0; rv != null && i < rv.length(); i++) {
                JSONObject o = rv.optJSONObject(i);
                if (o == null) continue;
                JSONObject rr = o.optJSONObject("reviewRating");
                RevResult.Review x = new RevResult.Review();
                x.stars = rr == null ? 0 : (int) Math.round(rr.optDouble("ratingValue", 0));
                x.title = o.optString("name", "").trim();
                x.text = o.optString("description", "").trim();
                x.time = time(o.optString("datePublished", ""));
                String a = o.optString("author", "");
                x.who = "Anonymous".equalsIgnoreCase(a) ? "" : a.trim();
                if (x.stars < 1 || x.stars > 5 || (x.title.isEmpty() && x.text.isEmpty())) continue;
                s.reviews.add(x);
            }
            if (s.count < s.reviews.size()) s.count = s.reviews.size();
            if (s.count == s.reviews.size()) for (RevResult.Review x : s.reviews) s.hist[x.stars]++;
            s.detail = true;
            return s.count > 0 && s.avg > 0 ? s : null;
        }
        return null;
    }

}
