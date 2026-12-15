package app.pcx.rev;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Product matching: PC Express product (brand, name) against the candidates of an outside source. Pure Java, no Android types.
 * Rule (owner, looser since v7b): the brand must match; then the core product words (flavour plus product noun) must overlap well; zero /
 * diet / sugar-free against regular, cooked against uncooked, soda against sparkling water against pop, size, pack and count are ignored.
 */
final class RevMatch {
    private RevMatch() {}

    static final int REG = 0, ZERO = 1, DIET = 2, SUGARFREE = 3;
    /** Weighted overlap (0.65 recall of PC name tokens + 0.35 precision) needed to accept a candidate. */
    static final double ACCEPT = 0.70;
    /** Share of the PC name tokens (brand, generic words and size removed) that the candidate must contain. */
    static final double MIN_RECALL = 0.60;
    /** At or above this a name match is taken. */
    static final double SURE = 0.75;
    /** A taken candidate must also cover this share of our name words and add few words of its own ("Double Stuf" is not the original OREO). */
    static final double SURE_RECALL = 0.75, SURE_PREC = 0.60;

    static final class Prod {
        String code, brand = "", name = "", size = "";
        int variant = REG;
    }

    static final class Cand {
        String name = "", brand = "", id, url, desc = "";
        double avg;
        int count;
        int variant = REG;
        double score, recall, prec, rank;
        /** Per-star counts (index 1..5) when the search already has them. */
        int[] hist;
        /** Subset rule (see subset): number of distinctive words of the candidate, and the key two entries of the same product share. */
        int dwords;
        String key = "";
        List<String> dlist = new ArrayList<>();
        /** Subset rule: how many of our distinctive words the candidate lacks, and whether its first word stood in for our brand. */
        int extras;
        boolean alias;
        /** Subset rule: the first telling word of our title (one of its first three words) is not in the candidate. */
        boolean leadMiss;
        /** A candidate that covers few of our words and lacks the word our title opens with: it may join a better entry as a duplicate listing, never stand alone. */
        boolean weak;
    }

    private static final Pattern STRIP_VARIANT = Pattern.compile(
        "zero[\\s-]*(sugar|calories?|cal)\\b|sugar[\\s-]?free|\\bno sugar\\b|\\bsans sucre\\b|\\b0\\s*sugar\\b|\\bzero\\b|\\bdiet\\b");
    private static final Pattern P_ZERO = Pattern.compile(
        "\\bzero\\b(?!\\s+(fat|trans|gluten|lactose|carbs?|waste|plastic|alcohol))|\\b0\\s*sugar\\b");
    /** Loblaw house brands: Walmart never sells them, so a brand-less Walmart candidate must not be taken for one. */
    private static final Pattern STORE_BRAND = Pattern.compile("president|no name|compliments|irresistibles|^pc\\b|blue menu|selection|organics");
    private static final Pattern P_DIET = Pattern.compile("\\bdiet\\b");
    private static final Pattern P_SUGARFREE = Pattern.compile("sugar[\\s-]?free|\\bno sugar\\b(?!\\s*added)|\\bsans sucre\\b");
    private static final Pattern SIZE = Pattern.compile(
        "\\d+(\\.\\d+)?(ml|l|g|kg|oz|lb|lbs|ct|pk|pack|x|mg|cl)?|\\d+x\\d+(\\.\\d+)?(ml|l|g|kg|oz)?|x\\d+|p\\d{2,3}");
    private static final Set<String> STOP = new HashSet<>(Arrays.asList(
        "the", "and", "of", "with", "for", "in", "a", "an", "x", "pk", "pack", "packs", "ct", "count", "ml", "l", "g", "kg", "oz", "lb",
        "can", "cans", "bottle", "bottles", "tin", "jar", "box", "bag", "each", "single", "multipack", "case"));
    /** Words that carry no flavour or product identity; a PC title like "Flavoured Soda Mandarin" keeps only "mandarin". */
    private static final Set<String> GENERIC = new HashSet<>(Arrays.asList(
        "flavoured", "flavored", "flavour", "flavor", "soda", "pop", "drink", "beverage", "original", "classic", "natural", "premium",
        "product", "style", "regular", "plain", "new", "family", "size", "value", "jumbo", "large", "small", "medium", "serve", "sparkling",
        // soda / sparkling water / pop are one thing, cooked / uncooked is no difference (owner)
        "water", "seltzer", "mineral", "carbonated", "cooked", "uncooked", "precooked", "fully", "frozen"));

    /** Precompiled: String.replaceAll / split compile their regex on every call (ICU, ~0.3 ms each on the Moto), and fold/tokens run for
     *  every index candidate of every tile while the app parses a page (test30: 121 tile lookups held the Home response 13 s). */
    private static final Pattern MARKS = Pattern.compile("\\p{M}+");
    private static final Pattern NON_ALNUM = Pattern.compile("[^a-z0-9]+");

    static String fold(String s) {
        if (s == null) return "";
        boolean ascii = true;
        for (int i = 0; i < s.length() && ascii; i++) ascii = s.charAt(i) < 128;
        // NFD of pure ASCII is the same text and has no combining marks
        s = (ascii ? s : MARKS.matcher(Normalizer.normalize(s, Normalizer.Form.NFD)).replaceAll("")).toLowerCase(Locale.ROOT);
        return s.replace("’", "").replace("'", "").replace("\uFFFD", "").replace("&", " and ");
    }

    static String stem(String t) {
        return t.length() > 3 && t.endsWith("s") && !t.endsWith("ss") ? t.substring(0, t.length() - 1) : t;
    }

    /** Variant named in a product title. */
    static int variantOf(String text) {
        String s = fold(text);
        if (P_ZERO.matcher(s).find()) return ZERO;
        if (P_DIET.matcher(s).find()) return DIET;
        if (P_SUGARFREE.matcher(s).find()) return SUGARFREE;
        return REG;
    }

    static String variantLabel(int v) {
        return v == ZERO ? "Zero Sugar" : v == DIET ? "diet" : v == SUGARFREE ? "sugar-free" : "regular";
    }

    /** Identity tokens of a title: variant words, sizes, stop words removed. Generic words removed unless keepGeneric. */
    static List<String> tokens(String raw, boolean keepGeneric) {
        // memoised: an index lookup tokenises the same candidate names (and our own brand/title) hundreds of times; the list is shared and
        // unmodifiable, so a caller that adds to it copies it first
        String k = (keepGeneric ? "1" : "0") + raw;
        List<String> m = TOKENS.get(k);
        if (m != null) return m;
        if (TOKENS.size() > 30000) TOKENS.clear();
        m = java.util.Collections.unmodifiableList(tokens0(raw, keepGeneric));
        TOKENS.put(k, m);
        return m;
    }

    private static final java.util.concurrent.ConcurrentHashMap<String, List<String>> TOKENS = new java.util.concurrent.ConcurrentHashMap<>();

    private static List<String> tokens0(String raw, boolean keepGeneric) {
        String s = STRIP_VARIANT.matcher(fold(raw)).replaceAll(" ").replace("presidents choice", "pc").replace("p.c.", "pc");
        ArrayList<String> out = new ArrayList<>();
        for (String t : NON_ALNUM.split(s)) {
            if (t.isEmpty() || STOP.contains(t) || SIZE.matcher(t).matches()) continue;
            t = stem(t);
            if (!keepGeneric && GENERIC.contains(t)) continue;
            out.add(t);
        }
        return out;
    }

    static boolean same(String a, String b) {
        if (a.equals(b)) return true;
        int m = Math.min(a.length(), b.length());
        if (m < 4) return false;
        int i = 0;
        while (i < m && a.charAt(i) == b.charAt(i)) i++;
        return i >= m - 1 && Math.abs(a.length() - b.length()) <= 2;
    }

    private static boolean has(List<String> hay, String t) {
        for (String h : hay) if (same(h, t)) return true;
        return false;
    }

    private static List<String> minus(List<String> a, List<String> b) {
        ArrayList<String> out = new ArrayList<>();
        for (String t : a) if (!has(b, t)) out.add(t);
        return out;
    }

    /** Search text: brand + the identity words of the name (variant words kept when the title names one). */
    static String query(Prod p) {
        List<String> brand = tokens(p.brand, true);
        StringBuilder sb = new StringBuilder(p.brand.trim());
        for (String t : minus(tokens(p.name, false), brand)) sb.append(' ').append(t);
        String v = variantOf(p.name) != REG ? (variantOf(p.name) == DIET ? " diet" : " zero sugar") : "";
        return sb.append(v).toString().trim();
    }

    /** Query of the community site's search: brand + the first max core words of the name (no variant words, they are ignored). */
    static String queryCore(Prod p, int max) {
        StringBuilder sb = new StringBuilder(p.brand.trim());
        int n = 0;
        for (String t : minus(tokens(p.name, false), tokens(p.brand, true))) {
            if (n++ >= max) break;
            sb.append(' ').append(t);
        }
        return sb.toString().trim();
    }

    /** Less processed fallback query: brand + the full title. */
    static String queryFull(Prod p) {
        String n = fold(p.name), b = fold(p.brand).trim();
        return (n.startsWith(b) ? p.name : p.brand + " " + p.name).trim();
    }

    /** Scores a candidate against the product; returns false when the brand does not match. Fills score, recall, variant. */
    static boolean score(Prod p, Cand c) {
        List<String> brand = tokens(p.brand, true);
        List<String> cBrand = tokens(c.brand, true);
        List<String> cAll = new ArrayList<>(tokens(c.name, true));   // tokens() lists are shared (memoised): copy before adding
        cAll.addAll(cBrand);
        boolean alias = false;
        for (String b : brand) if (!has(cAll, b)) alias = true;
        // PC files some products under another brand (OREO under "Christie"): accept when the candidate's own brand words (its brand, or the
        // first word of its name when Walmart lists no brand) all appear in our name
        List<String> own = cBrand;
        if (alias) {
            if (STORE_BRAND.matcher(fold(p.brand)).find()) return false;
            List<String> pAll = new ArrayList<>(tokens(p.name, true));
            pAll.addAll(brand);
            if (own.isEmpty()) {
                List<String> first = tokens(c.name, true);
                own = first.isEmpty() ? first : first.subList(0, 1);
            }
            if (own.isEmpty()) return false;
            for (String b : own) if (!has(pAll, b)) return false;
        }
        List<String> pn = minus(tokens(p.name, false), brand);
        if (alias) pn = minus(pn, own);
        List<String> cn = minus(minus(minus(tokens(c.name, false), brand), cBrand), own);
        c.variant = variantOf(c.name);
        if (pn.isEmpty()) {
            c.recall = 1;
            c.prec = cn.isEmpty() ? 1 : 0;
            c.score = cn.isEmpty() ? 1 : 0.5;
        } else {
            int hit = 0;
            for (String t : pn) if (has(cn, t)) hit++;
            double recall = (double) hit / pn.size();
            double prec = cn.isEmpty() ? 0 : (double) hit / cn.size();
            c.recall = recall;
            c.prec = prec;
            c.score = 0.65 * recall + 0.35 * prec;
        }
        double r = c.score;
        if (c.variant == p.variant) r += 0.10;
        if (!p.size.isEmpty() && c.name.toLowerCase(Locale.ROOT).replace(" ", "").contains(p.size.toLowerCase(Locale.ROOT).replace(" ", ""))) r += 0.02;
        if (c.count > 0) r += 0.08;
        c.rank = r;
        return true;
    }

    /** Scored candidates best first; only brand-matching ones with score of at least minScore. */
    static List<Cand> rank(Prod p, List<Cand> in, double minScore) {
        ArrayList<Cand> out = new ArrayList<>();
        for (Cand c : in) if (score(p, c) && c.score >= minScore && c.recall >= MIN_RECALL * (minScore / ACCEPT)) out.add(c);
        java.util.Collections.sort(out, new java.util.Comparator<Cand>() {
            @Override public int compare(Cand a, Cand b) {
                int c = Double.compare(b.rank, a.rank);
                return c != 0 ? c : b.count - a.count;
            }
        });
        return out;
    }

    /** A candidate that is good enough to take: well matched, brand and flavour words covered, it has reviews (the variant is ignored). */
    static boolean sure(Prod p, Cand c) {
        return c.score >= SURE && c.recall >= SURE_RECALL && c.prec >= SURE_PREC && c.count >= 1 && c.avg > 0;
    }

    private static final Pattern LOBLAW = Pattern.compile(
        "president|^pc\\b|^p\\.c\\.|no name|nonname|^compliments|^irresistibles|^selection$|^organics$|^sensations|^blue menu|^life brand|^joe fresh");

    /** Any Loblaw house brand (PC, No Name, Compliments, Irresistibles ...): the other stores never sell these. */
    static boolean loblaw(String brand) {
        return LOBLAW.matcher(fold(brand).trim()).find();
    }

    /** Share of our core words a candidate must have, and share of its core words that must be ours ("Chicken Nuggets" is not "Pub Style Strips"). */
    static final double LOOSE_RECALL = 0.50, LOOSE_PREC = 0.60;

    /**
     * Match for a candidate known only by its name (c.name): the brand must be in the name (PC and President's Choice are one brand; a title that
     * starts with another brand word, like OREO filed under Christie, counts when the candidate starts with that word too), the core words must
     * overlap (recall and precision above) and the two titles may not each have words the other lacks ("Strips" against "Nuggets", "TakeAlongs"
     * against "Brilliance" sharing only "food storage containers"): one side may differ, never both, and at most one of our words may be missing
     * ("14 Grains Whole Wheat Bread" is not "100% Whole Wheat"). Fills score, recall, prec, variant, rank.
     */
    static boolean loose(Prod p, Cand c) {
        List<String> brand = tokens(p.brand, true);
        List<String> cAll = tokens(c.name, true);
        List<String> own = new ArrayList<>(brand);
        boolean ok = !brand.isEmpty();
        for (String b : brand) if (!has(cAll, b)) ok = false;
        if (!ok) {
            List<String> pFirst = tokens(p.name, true);
            if (cAll.isEmpty() || pFirst.isEmpty() || STORE_BRAND.matcher(fold(p.brand)).find() || cAll.get(0).length() < 3 || !same(cAll.get(0), pFirst.get(0))) return false;
            own.add(cAll.get(0));
        }
        List<String> pn = minus(tokens(p.name, false), own), cn = minus(tokens(c.name, false), own);
        int hit = 0;
        for (String t : pn) if (has(cn, t)) hit++;
        c.recall = pn.isEmpty() ? 1 : (double) hit / pn.size();
        c.prec = cn.isEmpty() ? (pn.isEmpty() ? 1 : 0) : pn.isEmpty() ? 0 : (double) hit / cn.size();
        c.score = 0.65 * c.recall + 0.35 * c.prec;
        c.variant = variantOf(c.name);
        c.rank = c.score + (c.variant == p.variant ? 0.02 : 0);
        int missing = pn.size() - hit, extra = cn.size() - hit;
        return (missing == 0 || extra == 0) && missing <= 1 && c.recall >= LOOSE_RECALL && c.prec >= LOOSE_PREC;
    }

    // ---- subset rule (the star index, see RevIndex.find) ----

    /** Product nouns and descriptors that do not tell two products of one line apart; they never have to be matched and never count. */
    private static final Set<String> SUBGEN = new HashSet<>(Arrays.asList("pizza", "breast", "boneless", "skinless", "cereal"));
    /** Words that name a variety: if one of ours is missing from the candidate the candidate is another product ("OREO Double Stuf" is not "OREO"). */
    private static final Set<String> VARIETY = new HashSet<>(Arrays.asList(
        "double", "stuf", "mega", "mini", "honey", "nut", "vanilla", "strawberry", "cinnamon", "maple", "apple", "lemon", "lime",
        "orange", "cherry", "peach", "berry", "blueberry", "raspberry", "banana", "caramel", "mint", "spicy", "hot", "mild", "bbq", "ranch", "garlic", "cheddar",
        "jalapeno", "coconut", "pumpkin", "almond", "pepperoni", "hawaiian", "supreme", "margherita", "mushroom", "sausage", "bacon", "vegetarian",
        "light", "lite", "unsweetened"));
    /** Descriptive words that may open a title without naming the product (checked by the lead word rule only). */
    private static final Set<String> DESCR = new HashSet<>(Arrays.asList(
        "chocolate", "sandwich", "cookie", "cereal", "breakfast", "whole", "grain", "food", "wet", "dry", "cat", "dog", "soft", "baked", "ready", "free", "ground"));
    private static final Pattern PAREN = Pattern.compile("\\([^)]*\\)|\\[[^\\]]*\\]");

    /** The text without its parenthesised parts ("(4 Cheese)", "(340 g)"). */
    static String stripParens(String s) {
        return PAREN.matcher(s == null ? "" : s).replaceAll(" ");
    }

    /** The words and every two neighbouring words written together ("take alongs" also as "takealongs"). */
    static List<String> joins(List<String> t) {
        ArrayList<String> out = new ArrayList<>(t);
        for (int i = 0; i + 1 < t.size(); i++) out.add(t.get(i) + t.get(i + 1));
        return out;
    }

    /** First word of a name outside parentheses (stemmed, as tokens gives it), or "". */
    static String firstWord(String name) {
        List<String> t = tokens(stripParens(name), true);
        return t.isEmpty() ? "" : t.get(0);
    }

    /** The distinctive words of a title: no brand words, sizes, generic words, parenthesised parts or product nouns of SUBGEN. */
    private static List<String> distinct(String name, List<String> brandWords) {
        String s = stripParens(name);
        List<String> t = tokens(s, false);
        if (t.isEmpty()) t = tokens(name, false);
        ArrayList<String> out = new ArrayList<>();
        for (String w : minus(t, brandWords)) if (!SUBGEN.contains(w)) out.add(w);
        return out;
    }

    /**
     * The subset rule: candidate c is the product p when (1) the brand matches (our brand words are all in the candidate's name, PC and
     * President's Choice are one, "Dr Oetker" is "Dr. Oetker"; or the candidate spells no brand and its first word, a brand word of the index
     * (firstIsBrand), is one of ours: OREO under Christie, Cheerios under General Mills), and (2) every distinctive word of the candidate (its
     * name without brand, sizes, parentheses and generic words) is in our title (compounds joined: "Take Alongs" is "TakeAlongs"). Words of OURS the
     * candidate lacks are ignored ("Thin Crust", "Whole Grain Breakfast Cereal") unless one names a variety (VARIETY). A candidate with no
     * distinctive word at all is only taken for a title that has none either. Fills dwords (more is better), key, variant, score, rank.
     */
    static boolean subset(Prod p, Cand c, boolean firstIsBrand) {
        // a brand field that is really promo text ("Sale: $5.29, was ...", "Subscribe & Earn") is no brand
        if (p.brand.indexOf('$') >= 0 || p.name.indexOf('$') >= 0 || tokens(p.brand, true).size() > 4) return false;
        List<String> pb = tokens(p.brand, true);
        List<String> cAll = joins(tokens(c.name + " " + c.brand, true));
        boolean ok = !pb.isEmpty();
        for (String b : pb) if (!has(cAll, b)) ok = false;
        List<String> pAll = joins(tokens(p.brand + " " + p.name, true));
        List<String> own = new ArrayList<>(pb);
        if (!ok) {
            if (!firstIsBrand || pb.isEmpty() || STORE_BRAND.matcher(fold(p.brand)).find()) return false;
            String first = firstWord(c.name);
            if (first.length() < 3 || !has(pAll, first)) return false;
            own.add(first);
        }
        List<String> cd = distinct(c.name, own);
        List<String> pw = distinct(p.name, own);
        if (cd.isEmpty() && !pw.isEmpty()) return false;
        List<String> hay = joins(pw);
        int matched = 0;
        for (int i = 0; i < cd.size(); ) {
            String t = cd.get(i);
            if (has(hay, t)) {
                matched++;
                i++;
            } else if (i + 1 < cd.size() && has(hay, t + cd.get(i + 1))) {
                matched += 2;
                i += 2;
            } else {
                return false;
            }
        }
        int extras = 0;
        for (String w : pw) {
            if (has(cAll, w)) continue;
            extras++;
            if (VARIETY.contains(w)) return false;
        }
        c.extras = extras;
        c.leadMiss = false;
        c.weak = false;
        for (int i = 0; i < Math.min(3, pw.size()); i++) {
            if (DESCR.contains(pw.get(i))) continue;
            c.leadMiss = !has(cAll, pw.get(i));
            break;
        }
        c.weak = c.extras >= 3 && matched <= 3 && c.leadMiss;
        c.alias = !ok;
        char[] key = String.join("", cd).toCharArray();
        Arrays.sort(key);
        c.dwords = matched;
        c.dlist = cd;
        c.variant = variantOf(c.name);
        c.key = new String(key) + "/" + c.variant;
        c.recall = pw.isEmpty() ? 1 : (double) matched / pw.size();
        c.score = c.recall;
        c.rank = matched + (c.variant == p.variant ? 0.5 : 0);
        return true;
    }

    /**
     * From the candidates that passed subset(): the best one first (most distinctive words, then the same variant as ours, then most reviews), then the
     * entries of the same product, best first: those with the same distinctive-word key (one product listed twice, say "Smucker's Uncrustables" under two
     * spellings of the apostrophe) and a small duplicate listing that lacks exactly one distinctive word of the best entry ("Quattro Formaggi Frozen Pizza"
     * with 1 review next to "Ristorante Pizza Quattro Formaggi" with 10; at most a quarter of its reviews, so it cannot pull the average; a bigger
     * entry such as "Root Beer" next to "Creamy Root Beer" is another product and stays out).
     */
    static List<Cand> pickSubset(List<Cand> passed) {
        ArrayList<Cand> all = new ArrayList<>(passed);
        java.util.Collections.sort(all, new java.util.Comparator<Cand>() {
            @Override public int compare(Cand a, Cand b) {
                int c = Double.compare(b.rank, a.rank);
                return c != 0 ? c : b.count - a.count;
            }
        });
        ArrayList<Cand> out = new ArrayList<>();
        Cand top = null;
        for (Cand c : all) if (!c.weak) {
            top = c;
            break;
        }
        if (top == null) return out;
        for (Cand c : all) {
            if (out.size() >= 4) break;
            boolean dup = c == top || c.key.equals(top.key);
            if (!dup && c.variant == top.variant && c.dlist.size() >= 2 && c.dlist.size() == top.dlist.size() - 1 && c.count * 4 <= top.count) {
                dup = true;
                for (String w : c.dlist) if (!has(top.dlist, w)) dup = false;
            }
            if (dup) out.add(c);
        }
        return out;
    }
}
