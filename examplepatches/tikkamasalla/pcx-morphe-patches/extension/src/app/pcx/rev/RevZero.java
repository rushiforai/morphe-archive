package app.pcx.rev;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Zero sugar / Diet evidence from the product page texts. Returns RevMatch.ZERO or DIET only when the title does not already say it, and only
 * for drinks, candy, gum, syrups and similar sweet products (title or the start of the description names one: soda, drink, gum, candy ...).
 * Pure Java. Rules, strongest first:
 *  1. Diet: the description names the product "diet" (not "diet" as in healthy / keto / balanced diet);
 *  2. a claim in the description or specifications: "zero sugar", "sugar free", "no sugar", "0 g sugar", "zero calorie"
 *     ("no added sugar" is a different claim and does not count);
 *  3. a sweetener in the ingredients (sucralose, aspartame, acesulfame, stevia, monk fruit, ...) and no sugar ingredient;
 *  4. sugars = 0 in the nutrition table, for drinks, candy, gum, syrups and similar sweet products (not plain water), unless the title or
 *     description says "no sugar added" / "unsweetened".
 * Condiments and savoury or spread products (ketchup, sauces, jam, cookies ...) never get a tag.
 */
final class RevZero {
    private RevZero() {}

    private static final Pattern CLAIM = Pattern.compile(
        "zero[\\s-]*(sugar|calories?|cal\\b)|sugar[\\s-]?free|\\bno sugar\\b(?!\\s*added)|\\b0\\s*g\\s*(of\\s*)?sugars?|\\bsans sucre\\b|\\b0\\s*sugar");
    private static final Pattern SWEETENER = Pattern.compile(
        "sucralose|aspartame|acesulfame|ace-?k\\b|stevia|steviol|rebaudioside|monk fruit|luo han guo|saccharin|neotame|advantame|cyclamate");
    private static final Pattern SUGAR = Pattern.compile(
        "\\b(sugars?|glucose|fructose|dextrose|sucrose|maltose|syrup|honey|molasses|cane|nectar|juice concentrate)\\b");
    private static final Pattern SWEET_KIND = Pattern.compile(
        "\\b(soda|cola|drinks?|beverages?|juice|lemonade|tea|gum|candy|candies|mints?|syrups?|tonic|kombucha|root beer|ginger ale|spritz|seltzer|mocktail)\\b");
    /** Savoury, condiment and spread products: never tagged, whatever their nutrition table says. */
    private static final Pattern NEVER_KIND = Pattern.compile(
        "\\b(ketchup|catsup|sauces?|mustard|mayo|mayonnaise|relish|dressing|marinade|salsa|dip|soup|broth|stock|gravy|seasoning|spices?|pickles?|vinegar|jam|jelly|spread|pudding|chocolate|cookies?|yogurt|yoghurt)\\b");
    private static final Pattern NO_ADDED = Pattern.compile("no (added )?sugars? added|no added sugars?|unsweetened|sans sucre ajoute");
    private static final Pattern DIET_WORD = Pattern.compile("\\bdiet\\b");
    private static final Pattern DIET_OTHER = Pattern.compile(
        "(balanced|healthy|keto|vegan|vegetarian|paleo|special|low[- ]carb|plant[- ]based|gluten[- ]free|your|a|any|part of|weight loss)\\s+$");
    private static final Pattern NUM = Pattern.compile("^(\\d+(\\.\\d+)?)\\s*(g|gram|grams|mg)?$");

    /** ZERO or DIET when the page says so and the title does not; REG otherwise. sugarGrams is NaN when the table has no sugars row. */
    static int verdict(String title, String desc, String ingredients, String specs, double sugarGrams) {
        if (RevMatch.variantOf(title) != RevMatch.REG) return RevMatch.REG;
        String d = RevMatch.fold(desc), s = RevMatch.fold(specs), ing = RevMatch.fold(ingredients), t = RevMatch.fold(title);
        if (NEVER_KIND.matcher(t).find()) return RevMatch.REG;
        String head = d.length() > 240 ? d.substring(0, 240) : d;
        if (!SWEET_KIND.matcher(t + " " + head).find()) return RevMatch.REG;
        Matcher m = DIET_WORD.matcher(head);
        while (m.find()) {
            String before = head.substring(Math.max(0, m.start() - 22), m.start());
            if (!DIET_OTHER.matcher(before).find()) return RevMatch.DIET;
        }
        if (CLAIM.matcher(d).find() || CLAIM.matcher(s).find()) return RevMatch.ZERO;
        if (SWEETENER.matcher(ing).find() && !SUGAR.matcher(ing).find()) return RevMatch.ZERO;
        if (sugarGrams == 0.0 && !t.contains("water")
            && !NO_ADDED.matcher(t + " " + d).find()) return RevMatch.ZERO;
        return RevMatch.REG;
    }

    /** Parses "0 g", "0g", "0.0 g" style nutrient values; NaN when not a plain number. */
    static double grams(String v) {
        if (v == null) return Double.NaN;
        Matcher m = NUM.matcher(v.trim().toLowerCase(Locale.ROOT).replace(',', '.'));
        if (!m.find()) return Double.NaN;
        double x = Double.parseDouble(m.group(1));
        return "mg".equals(m.group(3)) ? x / 1000.0 : x;
    }

    /** What a free description says the product is (used for Walmart's text): ZERO on a zero-sugar claim, else REG. */
    static int claim(String text) {
        String d = RevMatch.fold(text);
        return !d.isEmpty() && CLAIM.matcher(d).find() ? RevMatch.ZERO : RevMatch.REG;
    }
}
