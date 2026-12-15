package app.pcx.rev;

import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Desktop tests of the star index matcher (RevMatch.subset / pickSubset through RevIndex.match), run against the REAL index asset.
 * usage: java -cp classes app.pcx.rev.MatchTest chick-index.bin   (exit code 1 when a test fails)
 */
public final class MatchTest {
    static int pass, fail, n;

    static RevIndex.Hit m(String brand, String name) {
        RevMatch.Prod p = new RevMatch.Prod();
        p.code = "t" + (n++);
        p.brand = brand;
        p.name = name;
        p.variant = RevMatch.variantOf(name);
        return RevIndex.match(p);
    }

    static String show(RevIndex.Hit h) {
        return h == null ? "none" : String.join(" + ", h.names) + " " + h.avg + " (" + h.count + ")";
    }

    static void check(String label, boolean ok, String detail) {
        if (ok) pass++;
        else fail++;
        System.out.println((ok ? "PASS  " : "FAIL  ") + label + "  ->  " + detail);
    }

    static boolean has(RevIndex.Hit h, String part) {
        if (h == null) return false;
        for (String s : h.names) if (s.toLowerCase().contains(part.toLowerCase())) return true;
        return false;
    }

    /** Synthetic candidate lists: the names the rule picks among them (brand rule as the index applies it). */
    static List<String> pick(String brand, String name, String... cands) {
        RevMatch.Prod p = new RevMatch.Prod();
        p.brand = brand;
        p.name = name;
        p.variant = RevMatch.variantOf(name);
        ArrayList<RevMatch.Cand> ok = new ArrayList<>();
        int i = 0;
        for (String c : cands) {
            RevMatch.Cand x = new RevMatch.Cand();
            x.name = c.replaceAll("#\\d+$", "");
            java.util.regex.Matcher mm = java.util.regex.Pattern.compile("#(\\d+)$").matcher(c);
            x.count = mm.find() ? Integer.parseInt(mm.group(1)) : 1;
            x.avg = 4;
            if (RevMatch.subset(p, x, false)) ok.add(x);
        }
        ArrayList<String> out = new ArrayList<>();
        for (RevMatch.Cand c : RevMatch.pickSubset(ok)) out.add(c.name);
        return out;
    }

    public static void main(String[] a) throws Exception {
        RevIndex x = RevIndex.parse(new FileInputStream(a[0]));
        RevIndex.use(x);
        System.out.println("index entries " + x.size());
        RevIndex.Hit h;

        // the owner's pizza: PC's title is longer than ChickAdvisor's ("Thin Crust", "(4 Cheese)")
        h = m("Dr Oetker", "Ristorante Thin Crust Quattro Formaggi (4 Cheese) Pizza (340 g)");
        check("Ristorante Quattro Formaggi matches", has(h, "Ristorante Pizza Quattro Formaggi") && h.avg >= 4.1 && h.avg <= 4.3 && h.count >= 10, show(h));
        check("Quattro Formaggi: the 1-review 'Frozen Pizza' duplicate is merged (4.2 / 11)", h != null && h.names.length == 2 && h.count == 11 && Math.abs(h.avg - 4.18) < 0.01, show(h));
        h = m("Dr. Oetker", "Dr. Oetker Ristorante Thin Crust Quattro Formaggi (4 Cheese) Pizza");
        check("same, brand spelled with a dot and repeated in the name", has(h, "Quattro Formaggi") && h.count >= 10, show(h));
        h = m("Dr Oetker", "Ristorante Thin Crust Quattro Formaggi (4 Cheese) Pizza (340 g)");
        check("Ristorante Mozzarella listing is not taken for Quattro Formaggi", h != null && !has(h, "Mozzarella"), show(h));
        h = m("Dr Oetker", "Ristorante Mozzarella Pizza 335 g");
        check("Mozzarella title gets the Mozzarella entry, not Quattro Formaggi", has(h, "Mozzarella") && !has(h, "Quattro"), show(h));
        check("synthetic: Ristorante Pizza Mozzarella rejected for Quattro Formaggi", pick("Dr Oetker", "Ristorante Thin Crust Quattro Formaggi (4 Cheese) Pizza",
            "Dr. Oetker Ristorante Pizza Mozzarella#37").isEmpty(), "ok");
        check("synthetic: more distinctive words win over more reviews", pick("Dr Oetker", "Ristorante Thin Crust Quattro Formaggi (4 Cheese) Pizza",
            "Dr. Oetker Ristorante Pizza#31", "Dr. Oetker Ristorante Pizza Quattro Formaggi#10").toString().startsWith("[Dr. Oetker Ristorante Pizza Quattro Formaggi"), "ok");

        h = m("Janes", "Pub Style Chicken Strips, Fully Cooked");
        check("Janes strips", has(h, "Janes Pub Style Chicken Breast Strips"), show(h));
        h = m("President's Choice", "Ginger Ale Flavour Sparkling Water");
        check("PC Ginger Ale sparkling water -> PC Ginger Ale Soda", has(h, "President's Choice Ginger Ale Soda"), show(h));
        h = m("PC", "Ginger Ale Soda 2 L");
        check("brand written PC", has(h, "Ginger Ale Soda"), show(h));
        h = m("General Mills", "Original Cheerios Breakfast Cereal, Family Size, Whole Grains");
        check("Cheerios whole grain -> Cheerios", has(h, "Cheerios Cereal") && !has(h, "Honey") && !has(h, "Multi") && !has(h, "Chocolate"), show(h));
        h = m("Christie", "OREO, Original Chocolate Sandwich Cookies, Packable, snackable, and forever dunk-able");
        check("OREO Original -> OREO (not Double Stuf)", has(h, "OREO") && !has(h, "Double") && !has(h, "Thins"), show(h));
        h = m("Christie", "OREO Double Stuf Chocolate Sandwich Cookies");
        check("OREO Double Stuf -> the Double Stuf entry", has(h, "Double Stuf"), show(h));
        h = m("Rubbermaid", "TakeAlongs Square Food Storage Containers, Ruby Red, 4 Pack");
        System.out.println("INFO  TakeAlongs Square (real title): " + show(h));
        h = m("Rubbermaid", "TakeAlongs Sandwich Containers, 4 Pack");
        check("Rubbermaid TakeAlongs (one word) -> Take Alongs (two words)", has(h, "Take Alongs Sandwich"), show(h));
        h = m("Rubbermaid", "Take Alongs Rectangles Food Storage, 8 Pack");
        check("Rubbermaid Take Alongs (two words) -> Take Alongs", has(h, "Take Alongs Rectangles"), show(h));
        h = m("Smuckers", "Uncrustables Peanut Butter & Grape Flavoured Spread Sandwich 4 Sandwiches");
        check("Uncrustables", has(h, "Uncrustables") && h.count >= 5, show(h));
        h = m("Zevia", "Zero Sugar Soda, Creamy Root Beer");
        check("Zevia Creamy Root Beer -> Root Beer (no Creamy entry in the index)", has(h, "Zevia Root Beer") && !has(h, "Ginger"), show(h));
        check("synthetic: Zevia prefers a Creamy Root Beer entry", pick("Zevia", "Zero Sugar Soda, Creamy Root Beer", "Zevia Root Beer#9", "Zevia Creamy Root Beer#3")
            .toString().equals("[Zevia Creamy Root Beer]"), "ok");
        h = m("No Name", "Smooth Peanut Butter");
        check("No Name Smooth Peanut Butter is not the Light one", !has(h, "Light"), show(h));
        check("synthetic: No Name prefers the non-Light entry", pick("No Name", "Smooth Peanut Butter", "No Name Light Smooth Peanut Butter#40", "No Name Smooth Peanut Butter#2")
            .toString().equals("[No Name Smooth Peanut Butter]"), "ok");

        // must not match
        h = m("Compliments", "Pub Style Chicken Strips");
        check("must not: another brand's strips are not Janes", !has(h, "Janes"), show(h));
        h = m("General Mills", "Honey Nut Cheerios Breakfast Cereal Family Size");
        check("must not: Honey Nut Cheerios is not plain Cheerios", !has(h, "Cheerios Cereal") || has(h, "Honey"), show(h));
        h = m("Dr Oetker", "Ristorante Thin Crust Hawaiian Pizza");
        check("must not: Hawaiian Ristorante is not Quattro Formaggi, Mozzarella or the plain Ristorante", h == null || (!has(h, "Quattro") && !has(h, "Mozzarella") && !has(h, "Ristorante Pizza") ), show(h));
        h = m("Compliments", "Ginger Ale Soda");
        check("must not: Compliments Ginger Ale is not President's Choice's", !has(h, "President"), show(h));
        check("synthetic must not: a brand-only entry is not taken for a product", pick("Kraft", "Peanut Butter Light", "Kraft#5").isEmpty(), "ok");
        check("synthetic must not: PC Pizza entry is not any PC pizza", pick("President's Choice", "Black Label Pepperoni Pizza", "President's Choice Pizza#5").isEmpty(), "ok");

        System.out.println("tests passed " + pass + " failed " + fail);
        System.exit(fail == 0 ? 0 : 1);
    }
}
