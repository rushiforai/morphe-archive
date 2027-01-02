package org.classicbudget.patch;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

/** Version 1 exchanges literal templates only. Imported text is never compiled as a regex. */
final class AlertProfile {
    static final int LIMIT = 65536;
    static final String[] FIELDS = {"title", "body", "direction", "currency", "amount", "sign", "payee",
        "stripPayee", "account", "memo", "date", "exclude", "symbol", "digits", "decimal"};
    /** Not edited as a template: a masked example (lines) kept with a learned rule, for sharing and tests. */
    static final String EXAMPLE = "example";
    static final String[] ABOUT = {"app", "patch", "status"};
    static final String[] BODIES = {"any", "text", "bigText", "textLines", "subText"};
    static final String SLOT = "{value}";
    static final String REST = "{rest}";
    private static final Pattern MASK = Pattern.compile("([0-9]{2})?\\h*(?:\\.{2,}|…|•+|\\*+)\\h*([0-9]{4})");
    private static final Pattern MARKS = Pattern.compile("[\\u200e\\u200f\\u202a-\\u202e\\u2066-\\u2069\\ufeff]");
    private static final Pattern LABEL = Pattern.compile("^[\\p{L}][\\p{L}\\p{M} 0-9-]{0,60}[:：].*");
    /**
     * Profile features this app reads, for the catalog's "variants": 1 = first catalog release (1.0.5),
     * 2 = bankMatch.remittancePayeeStrip,
     * 3 = an account masked with a single "*" or "•" (Erste: "z konta *1234"; 1.0.7 reads it as "?"). Older apps reject unknown keys, so a catalog entry keeps a file they read
     * and lists newer files with the format they need.
     */
    static final int FORMAT = 3;
    static final String[] BANK_FIELDS = {"bank","purchaseCodes","genericPayees","blockedTransferCodes","typeLabels","remittancePayeeCodes","remittancePayeeStrip"};
    final JSONObject data;
    final String source;
    final String name;
    final JSONArray rules;

    AlertProfile(String text) throws JSONException {
        if (text.length() > LIMIT) throw new JSONException("64 KiB");
        JSONTokener input = new JSONTokener(text);
        Object root = input.nextValue();
        if (!(root instanceof JSONObject) || input.nextClean() != 0) throw new JSONException("JSON");
        data = (JSONObject) root;
        keys(data, new String[]{"version", "name", "package", "rules", "bankMatch", "about"});
        if (!(data.get("version") instanceof Integer) || data.getInt("version") != 1) throw new JSONException("version");
        name = string(data, "name", true);
        source = string(data, "package", true);
        if (!source.matches("[A-Za-z][A-Za-z0-9_]*(?:\\.[A-Za-z][A-Za-z0-9_]*)+")) throw new JSONException("package");
        if (data.has("bankMatch")) {
            JSONObject bank = data.getJSONObject("bankMatch");
            keys(bank,BANK_FIELDS);
            // Code lists and type names of one bank are longer than a notification template.
            for (String key : BANK_FIELDS) string(bank,key,false,"typeLabels".equals(key) ? 2000 : 1000);
            if (!BankProfiles.validLabels(bank.optString("typeLabels"))) throw new JSONException("typeLabels");
            String strip = bank.optString("remittancePayeeStrip").trim();
            if (strip.length() > 200 || !strip.isEmpty() && BankProfiles.stripPattern(strip) == null) throw new JSONException("remittancePayeeStrip");
        }
        if (data.has("about")) {
            JSONObject about = data.getJSONObject("about");
            keys(about, ABOUT);
            for (String key : ABOUT) string(about, key, false, 80);
        }
        rules = data.getJSONArray("rules");
        if (rules.length() < 1 || rules.length() > 32) throw new JSONException("rules (1–32)");
        for (int i = 0; i < rules.length(); i++) {
            JSONObject rule = rules.getJSONObject(i);
            String[] allowed = Arrays.copyOf(FIELDS, FIELDS.length + 1);
            allowed[FIELDS.length] = EXAMPLE;
            keys(rule, allowed);
            if (rule.has(EXAMPLE)) {
                JSONArray lines = rule.getJSONArray(EXAMPLE);
                if (lines.length() > 20) throw new JSONException(EXAMPLE);
                for (int k = 0; k < lines.length(); k++) {
                    Object line = lines.get(k);
                    if (!(line instanceof String) || ((String) line).length() > 240 || ((String) line).matches("(?s).*\\p{Cntrl}.*")) throw new JSONException(EXAMPLE);
                }
            }
            for (String key : FIELDS) string(rule, key, Arrays.asList("title","amount","payee","currency","direction").contains(key));
            if ("*".equals(rule.getString("title")) && rule.getString("amount").trim().startsWith(SLOT)) throw new JSONException("title / amount");
            choice(rule, "body", "any", BODIES);
            choice(rule, "direction", "", "out", "in");
            choice(rule, "sign", "unsigned", "unsigned", "positive", "negative", "any");
            if (!AlertMoney.supported(rule.getString("currency"))) throw new JSONException("currency");
            choice(rule,"digits","auto","auto","0","1","2","3","4");
            choice(rule,"decimal","auto","auto",".",",");
            for (String key : new String[]{"amount","payee","account","memo","date"}) {
                String pattern = rule.optString(key);
                if (pattern.isEmpty()) continue;
                if ("payee".equals(key) && "@title".equals(pattern)) continue;
                if (pattern.indexOf(SLOT) < 0 || pattern.indexOf(SLOT) != pattern.lastIndexOf(SLOT)) throw new JSONException(key + " {value}");
            }
        }
    }

    private static void keys(JSONObject obj, String[] allowed) throws JSONException {
        Set<String> valid = new HashSet<>(Arrays.asList(allowed));
        Iterator<String> keys = obj.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            if (!valid.contains(key)) throw new JSONException(key);
        }
    }

    private static String string(JSONObject obj, String key, boolean required) throws JSONException {
        return string(obj, key, required, 240);
    }

    private static String string(JSONObject obj, String key, boolean required, int limit) throws JSONException {
        if (!obj.has(key) && !required) return "";
        Object value = obj.get(key);
        if (!(value instanceof String)) throw new JSONException(key);
        String s = (String) value;
        if ((required && s.trim().isEmpty()) || s.length() > limit || s.matches("(?s).*\\p{Cntrl}.*")) throw new JSONException(key);
        return s;
    }

    private static void choice(JSONObject r, String key, String fallback, String... options) throws JSONException {
        if (!Arrays.asList(options).contains(r.optString(key, fallback))) throw new JSONException(key);
    }

    static String clean(String s) {
        return MARKS.matcher(s).replaceAll("").replace('\u00a0', ' ').replace('\u202f', ' ').replace("\r","").trim();
    }

    /** Empty prefix means the first line. Wrapped values stop at the next labeled field. */
    private static String field(String[] lines, String template, boolean wrap) {
        if (template.isEmpty()) return "";
        int pos = template.indexOf(SLOT);
        String rawStart = template.substring(0, pos), rawEnd = template.substring(pos + SLOT.length());
        // "{rest}sep{value}" / "{value}sep{rest}": the separator is kept exactly, spaces included (" w " is not
        // "w" inside "WARSZAWA"); its first occurrence counts, on any line, and the value must be on one line only.
        boolean before = rawStart.trim().startsWith(REST);
        boolean after = rawEnd.trim().endsWith(REST);
        String startSep = before ? rawStart.substring(rawStart.indexOf(REST) + REST.length()) : null;
        String endSep = after ? rawEnd.substring(0, rawEnd.lastIndexOf(REST)) : null;
        if (before && startSep.trim().isEmpty() || after && endSep.trim().isEmpty()) return null;
        String value = null;
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            String start = before ? "" : rawStart.trim();
            String end = after ? "" : rawEnd.trim();
            if (before) {
                int at = line.toLowerCase(Locale.ROOT).indexOf(startSep.toLowerCase(Locale.ROOT));
                if (at < 0) continue;
                line = line.substring(at + startSep.length());
            }
            if (after) {
                int at = line.toLowerCase(Locale.ROOT).indexOf(endSep.toLowerCase(Locale.ROOT));
                if (at < 0) continue;
                line = line.substring(0, at);
            }
            line = line.trim();
            if (!line.regionMatches(true, 0, start, 0, start.length())) continue;
            if (start.isEmpty() && !before && i != 0) continue;
            String rest = line.substring(start.length()).trim();
            if (end.length() > rest.length() || !rest.regionMatches(true, rest.length() - end.length(), end, 0, end.length())) continue;
            if (value != null) return null;
            value = rest.substring(0, rest.length() - end.length()).trim();
            if (before || after) continue;
            if (wrap && end.isEmpty()) {
                StringBuilder whole = new StringBuilder(value);
                for (int j = i + 1; j < lines.length; j++) {
                    String more = lines[j].trim();
                    if (more.isEmpty() || LABEL.matcher(more).matches()) break;
                    whole.append(' ').append(more);
                }
                value = whole.toString().trim();
            }
        }
        return value == null ? "" : value;
    }

    /**
     * The amount of "{value} suffix" is on the first line, as for every other field. Only when the first line does not
     * match, one line further down may: a loan notification has the interest on the first line and the capital on the
     * second ("-1000,00 PLN KREDYT - SPŁATA RATY"). Two such lines: nothing. Rules that read the first line read
     * exactly as before; the fallback is for the amount only (it must still parse as money).
     */
    private static String amountField(String[] lines, String template) {
        String first = field(lines, template, false);
        if (first == null || !first.isEmpty()) return first;
        if (!template.startsWith(SLOT) || template.contains(REST) || template.trim().equals(SLOT)) return first;
        String found = null;
        for (int i = 1; i < lines.length; i++) {
            String one = field(new String[] {lines[i]}, template, false);
            if (one == null || one.isEmpty()) continue;
            if (found != null) return null;
            found = one;
        }
        return found == null ? "" : found;
    }

    static final class Hit {
        String amount, currency, payee, account, memo, date, direction;
        int rule;
        boolean same(Hit b) {
            return amount.equals(b.amount) && currency.equals(b.currency) && payee.equals(b.payee)
                && direction.equals(b.direction) && compatible(memo,b.memo) && compatible(date,b.date);
        }
        private static boolean compatible(String a, String b) { return a.isEmpty() || b.isEmpty() || a.equals(b); }
        /** The same payment: amount, direction and currency (the payee may still disagree: see same()). */
        boolean payment(Hit b) {
            return amount.equals(b.amount) && currency.equals(b.currency) && direction.equals(b.direction);
        }
    }

    /** At most this many payments are taken from one notification; more means a rule reads too much. */
    static final int MAX_PAYMENTS = 4;

    /**
     * The one payment of the notification, or null if none or several (callers that show one result: the wizard's
     * own check, "Try a sample" of a single rule).
     */
    Hit read(String[] titles, String[] bodies) throws JSONException {
        java.util.List<Hit> all = readAll(titles, bodies);
        return all.size() == 1 ? all.get(0) : null;
    }

    /** Why the last readAll read nothing, in English, for the receipt ("" when it read a payment). */
    String skipped = "";
    static final String NO_RULE = "no rule for this title";

    /**
     * Every payment the notification holds. One notification may hold two (a loan instalment: interest and capital
     * on separate lines); each is read by its own rule and becomes its own entry. Readings of the same payment (the
     * same amount, direction and currency, from the short and the expanded text or from two rules) must agree,
     * otherwise nothing is read. One rule reading two different amounts, or more than MAX_PAYMENTS payments, is also
     * a broken layout: nothing is read. An exclusion word of any matching rule drops the whole notification.
     */
    java.util.List<Hit> readAll(String[] titles, String[] bodies) throws JSONException {
        noteMissing = false;
        java.util.List<Hit> found = readAll(titles, bodies, false);
        // A rule that reads the amount and the payee, but its note line is not there ("Tytuł: …" left out by the bank): the
        // payment counts, the note is an extra. Only when no rule fits whole, so what was read before is read the same.
        return found.isEmpty() && noteMissing ? readAll(titles, bodies, true) : found;
    }

    private boolean noteMissing;

    private java.util.List<Hit> readAll(String[] titles, String[] bodies, boolean withoutNote) throws JSONException {
        java.util.List<Hit> found = new java.util.ArrayList<>();
        java.util.List<Hit> none = new java.util.ArrayList<>();
        String missing = null;
        int nearest = -1;
        for (int i = 0; i < rules.length(); i++) {
            JSONObject r = rules.getJSONObject(i);
            for (String title : titles) {
                if (!"*".equals(r.getString("title")) && !clean(title).equalsIgnoreCase(r.getString("title"))) continue;
                String exclude = r.optString("exclude");
                if (!exclude.isEmpty()) {
                    for (String word : exclude.split("\\|")) {
                        if (word.trim().isEmpty()) continue;
                        String excluded = "rule " + (i + 1) + " excludes \"" + word.trim() + "\"";
                        for (String part : bodies)
                            if (clean(part).toLowerCase(Locale.ROOT).contains(word.trim().toLowerCase(Locale.ROOT))) return skip(none, excluded);
                        for (String part : titles)
                            if (clean(part).toLowerCase(Locale.ROOT).contains(word.trim().toLowerCase(Locale.ROOT))) return skip(none, excluded);
                    }
                }
                for (int k = 0; k < bodies.length; k++) {
                    String kind = r.optString("body","any");
                    if (!"any".equals(kind) && !BODIES[k + 1].equals(kind)) continue;
                    if (bodies[k].isEmpty() || bodies[k].length() > 16384) continue;
                    Hit hit = parse(r, clean(title), clean(bodies[k]), withoutNote);
                    if (hit == null) {
                        if (!withoutNote && parse(r, clean(title), clean(bodies[k]), true) != null) noteMissing = true;
                        // The reason of the rule that came nearest to reading it, not of the first one with that title.
                        String lacks = lacking(r, clean(bodies[k]));
                        int near = lacks.startsWith("amount") ? 0 : lacks.startsWith("payment") ? 1 : lacks.equals("payee") ? 2 : 3;
                        if (near > nearest) {
                            nearest = near;
                            missing = "rule " + (i + 1) + " found no " + lacks;
                        }
                        continue;
                    }
                    hit.rule = i;
                    Hit earlier = null;
                    for (Hit f : found) {
                        if (f.payment(hit)) earlier = f;
                        else if (f.rule == i) return skip(none, "rule " + (i + 1) + " read two amounts: " + f.amount + ", " + hit.amount);
                    }
                    if (earlier == null) {
                        if (found.size() >= MAX_PAYMENTS) return skip(none, "more than " + MAX_PAYMENTS + " payments");
                        found.add(hit);
                        continue;
                    }
                    if (!earlier.same(hit)) return skip(none, "rules " + (earlier.rule + 1) + " and " + (i + 1)
                        + " read " + hit.amount + " differently: " + earlier.payee + " / " + hit.payee);
                    if (!earlier.account.isEmpty() && !hit.account.isEmpty() && !earlier.account.equals(hit.account)) hit.account = "?";
                    if (hit.account.isEmpty()) hit.account = earlier.account;
                    if (hit.memo.isEmpty()) hit.memo = earlier.memo;
                    if (hit.date.isEmpty()) hit.date = earlier.date;
                    found.set(found.indexOf(earlier), hit);
                }
            }
        }
        skipped = !found.isEmpty() ? "" : missing != null ? missing : NO_RULE;
        return found;
    }

    private java.util.List<Hit> skip(java.util.List<Hit> none, String why) {
        skipped = why;
        return none;
    }

    /** The first field parse() could not read, for the receipt. */
    private static String lacking(JSONObject r, String body) throws JSONException {
        String[] lines = body.split("\\n");
        String raw = amountField(lines, r.getString("amount"));
        if (raw == null || raw.isEmpty() || raw.length() > 100) return "amount";
        String amount = AlertMoney.read(raw, r);
        if (amount == null) return "amount in \"" + (raw.length() > 40 ? raw.substring(0, 40) : raw) + "\"";
        if (new java.math.BigDecimal(amount).signum() == 0) return "payment (amount 0)";
        if (!r.getString("payee").equals("@title")) {
            String payee = field(lines, r.getString("payee"), true);
            String strip = r.optString("stripPayee");
            if (payee != null && !strip.isEmpty() && payee.regionMatches(true, 0, strip, 0, strip.length())) payee = payee.substring(strip.length()).trim();
            if (payee == null || payee.isEmpty()) return "payee";
        }
        return "payee, memo or date";
    }

    static String maskedAccount(String account) {
        if (account == null) return "?";
        if (account.isEmpty()) return "";
        Matcher mask = MASK.matcher(account);
        if (!mask.matches()) return "?";
        return (mask.group(1) == null ? "" : mask.group(1)) + ".." + mask.group(2);
    }

    private static Hit parse(JSONObject r, String title, String body, boolean withoutNote) throws JSONException {
        String[] lines = body.split("\\n");
        String raw = amountField(lines,r.getString("amount"));
        if (raw == null || raw.length() > 100) return null;
        Hit h = new Hit();
        h.currency = r.getString("currency");
        h.amount = AlertMoney.read(raw,r);
        if (h.amount == null) return null;
        // Card verification (OpenAI, Mistral...): 0.00 moves no money, nothing to enter.
        if (new java.math.BigDecimal(h.amount).signum() == 0) return null;
        h.direction = r.getString("direction");
        String template = r.getString("payee");
        h.payee = template.equals("@title") ? title : field(lines,template,true);
        if (h.payee == null) return null;
        String strip = r.optString("stripPayee");
        if (!strip.isEmpty() && h.payee.regionMatches(true,0,strip,0,strip.length())) h.payee = h.payee.substring(strip.length()).trim();
        if (h.payee.isEmpty() || h.payee.length() > 240) return null;
        String account = field(lines,r.optString("account"),false);
        h.account = maskedAccount(account);
        h.memo = field(lines,r.optString("memo"),true);
        h.date = field(lines,r.optString("date"),false);
        if (h.date == null || h.date.length() > 80) return null;
        if (h.memo == null || h.memo.length() > 512 || !r.optString("memo").isEmpty() && h.memo.isEmpty()) {
            if (!withoutNote) return null;
            h.memo = "";
        }
        return h;
    }
}
