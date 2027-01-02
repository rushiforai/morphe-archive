package org.classicbudget.patch;

import android.content.Context;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * "Always a transfer": a bank line on one account whose text holds a pattern ("Top-Up by *0312" on the Revolut
 * account) is a transfer from or to another account (the PKO account), so the review prepares it as one. Kept with
 * the payee rules on this phone; accounts by GUID, so a renamed account keeps its rule.
 */
final class TransferRules {
    static final String KEY = "transfer_rules";
    static final int MAX = 200;

    static final class Rule {
        final String account, pattern, peer;
        /** +1 money in, -1 money out: a top-up rule does not turn a payment back to the card into a transfer. */
        final int sign;

        Rule(String account, String pattern, String peer, int sign) {
            this.account = account;
            this.pattern = pattern;
            this.peer = peer;
            this.sign = sign;
        }
    }

    private TransferRules() {}

    static List<Rule> load(Context context) {
        return decode(EnableBankingStore.prefs(context).getString(KEY, ""));
    }

    static boolean save(Context context, List<Rule> rules) {
        return EnableBankingStore.prefs(context).edit().putString(KEY, encode(rules)).commit();
    }

    static List<Rule> decode(String text) {
        List<Rule> out = new ArrayList<>();
        if (text == null || text.isEmpty()) return out;
        try {
            JSONArray all = new JSONArray(text);
            for (int i = 0; i < all.length() && out.size() < MAX; i++) {
                JSONObject o = all.optJSONObject(i);
                if (o == null) continue;
                String account = o.optString("account"), pattern = o.optString("pattern"), peer = o.optString("peer");
                int sign = o.optInt("sign");
                if (account.isEmpty() || peer.isEmpty() || account.equals(peer) || !valid(pattern) || (sign != 1 && sign != -1)) continue;
                out.add(new Rule(account, pattern.trim(), peer, sign));
            }
        } catch (JSONException malformed) {
            return new ArrayList<>();
        }
        return out;
    }

    static String encode(List<Rule> rules) {
        JSONArray all = new JSONArray();
        try {
            for (Rule r : rules) {
                all.put(new JSONObject().put("account", r.account).put("pattern", r.pattern).put("peer", r.peer).put("sign", r.sign));
            }
        } catch (JSONException impossible) {
            return "[]";
        }
        return all.toString();
    }

    static boolean valid(String pattern) {
        return pattern != null && PayeeRules.normalize(pattern).length() >= 3 && pattern.trim().length() <= 120;
    }

    /** Adds or replaces the rule for this account, pattern and direction. */
    static List<Rule> put(List<Rule> rules, Rule rule) {
        List<Rule> out = new ArrayList<>();
        out.add(rule);
        for (Rule r : rules) {
            if (out.size() >= MAX) break;
            if (r.account.equals(rule.account) && r.sign == rule.sign
                && PayeeRules.normalize(r.pattern).equals(PayeeRules.normalize(rule.pattern))) continue;
            out.add(r);
        }
        return out;
    }

    static List<Rule> remove(List<Rule> rules, Rule rule) {
        List<Rule> out = new ArrayList<>();
        for (Rule r : rules) if (r != rule) out.add(r);
        return out;
    }

    /** The rule for a line of this account, direction and bank text (payee, description), or null. */
    static Rule find(List<Rule> rules, String account, long amount, String text) {
        if (account == null || amount == 0) return null;
        String haystack = PayeeRules.normalize(text == null ? "" : text);
        int sign = amount > 0 ? 1 : -1;
        for (Rule r : rules) {
            if (!r.account.equals(account) || r.sign != sign) continue;
            if (haystack.contains(PayeeRules.normalize(r.pattern))) return r;
        }
        return null;
    }

    /**
     * The text of a bank line to offer as the pattern: the bank name when it names someone ("Revolut**8893*"),
     * else the most specific description part ("Top-Up by *0312"). The bank's kind of operation ("Zakup kartą",
     * "Przelew", "no name") is never offered: a rule on it would turn every card payment on the account into a transfer.
     */
    static String suggest(String payee, String memo) {
        if (payee != null && valid(payee) && worded(payee) && !generic(payee)) return payee.trim();
        String best = "";
        if (memo != null) {
            for (String part : memo.split(" \\| |\\n")) {
                String p = part.trim();
                // Numbers only (a reference or account number, as on the user's Revolut top-up) are never suggested.
                if (p.length() > best.length() && p.length() <= 120 && valid(p) && worded(p) && !generic(p)) best = p;
            }
        }
        return best;
    }

    private static final String[] GENERIC = {
        "zakup karta", "zakup karta debetowa", "platnosc karta", "transakcja karta", "transakcja karta debetowa",
        "card payment", "card purchase", "purchase", "payment", "zakup", "platnosc", "przelew", "przelew wychodzacy",
        "przelew przychodzacy", "przelew na telefon", "przelew blik", "przelew wlasny", "przelew zewnetrzny", "przelew krajowy",
        "transfer", "zasilenie", "wplata", "wyplata", "wyplata z bankomatu", "top-up", "topup", "blik", "zakup blik",
        "platnosc blik", "no name", "noname", "brak nazwy", "obciazenie", "uznanie" };

    /** The bank's word for the kind of operation, alone or with "no name": says nothing about the other side. */
    static boolean generic(String text) {
        String t = PayeeRules.normalize(text).replace("no name", "").replaceAll("[^\\p{L}\\p{N}* -]", " ").replaceAll("\\s+", " ").trim();
        if (t.isEmpty()) return true;
        for (String g : GENERIC) if (t.equals(g)) return true;
        // "Zasilenie Zasilenie" and the like: the same generic word repeated.
        String[] words = t.split(" ");
        for (String g : GENERIC) {
            boolean all = true;
            for (String w : words) if (!w.equals(g)) { all = false; break; }
            if (all) return true;
        }
        return false;
    }

    /** At least three letters: text a person recognises, not a reference number. */
    static boolean worded(String text) {
        int letters = 0;
        for (int i = 0; i < text.length(); i++) if (Character.isLetter(text.charAt(i))) letters++;
        return letters >= 3;
    }
}
