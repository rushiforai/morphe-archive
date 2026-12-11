package org.classicbudget.patch;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.json.JSONObject;

/**
 * How one bank describes its operations in Enable Banking: which code names the operation type,
 * which types are shop purchases without a name, and which types carry the shop in the description.
 * The data lives only in imported alert profiles (bankMatch), never in the patch itself: the main
 * patch stays free of bank-specific names. Several profiles for the same bank are merged.
 */
final class BankProfiles {
    static final class Policy {
        final String bank;
        final Set<String> purchase = new LinkedHashSet<>();
        final Set<String> generic = new LinkedHashSet<>();
        final Set<String> blocked = new LinkedHashSet<>();
        final Set<String> remittancePayee = new LinkedHashSet<>();
        final Map<String, String> labels = new LinkedHashMap<>();
        /** Removed from a description payee, e.g. the country code PKO glues to card payments ("…OSTROPOLPL"). */
        final List<java.util.regex.Pattern> strip = new ArrayList<>();

        Policy(String bank) {
            this.bank = bank;
        }

        void add(JSONObject data) {
            purchase.addAll(codes(data.optString("purchaseCodes")));
            generic.addAll(codes(data.optString("genericPayees")));
            blocked.addAll(codes(data.optString("blockedTransferCodes")));
            remittancePayee.addAll(codes(data.optString("remittancePayeeCodes")));
            labels.putAll(labels(data.optString("typeLabels")));
            java.util.regex.Pattern pattern = stripPattern(data.optString("remittancePayeeStrip"));
            if (pattern != null) strip.add(pattern);
            // A type confirmed as a purchase is never a transfer, whichever file listed it first.
            blocked.removeAll(purchase);
        }

        String label(String code) {
            return labels.get(code.toUpperCase(Locale.ROOT));
        }
    }

    private final Map<String, Policy> byBank = new LinkedHashMap<>();

    static BankProfiles load(Context context) {
        List<JSONObject> installed = new ArrayList<>();
        SharedPreferences prefs = AlertProfileListener.prefs(context);
        for (Map.Entry<String, ?> entry : prefs.getAll().entrySet()) {
            if (!entry.getKey().startsWith("profile/") || !(entry.getValue() instanceof String)) continue;
            try {
                JSONObject bank = new AlertProfile((String) entry.getValue()).data.optJSONObject("bankMatch");
                if (bank != null) installed.add(bank);
            } catch (Exception broken) {
                // A damaged stored profile is ignored here; the profile screen reports it.
            }
        }
        return from(installed);
    }

    /** Merges the given bankMatch objects; also used by the contracts without Android storage. */
    static BankProfiles from(List<JSONObject> installed) {
        BankProfiles result = new BankProfiles();
        for (JSONObject data : installed) result.add(data);
        return result;
    }

    private void add(JSONObject data) {
        String bank = data.optString("bank").trim();
        if (bank.isEmpty()) return;
        String key = bank.toLowerCase(Locale.ROOT);
        Policy policy = byBank.get(key);
        if (policy == null) {
            policy = new Policy(bank);
            byBank.put(key, policy);
        }
        policy.add(data);
    }

    Policy policy(String bank) {
        return bank == null ? null : byBank.get(bank.trim().toLowerCase(Locale.ROOT));
    }

    /** Sets the type, a description payee where the profile allows it, and the purchase / no-name flags. */
    void apply(String bank, List<BankRow> rows) {
        Policy policy = policy(bank);
        for (BankRow row : rows) {
            String code = typeCode(row, policy);
            row.typeCode = code;
            dropTrailingCode(row, code);
            String label = policy == null || code.isEmpty() ? null : policy.label(code);
            row.typeLabel = label != null ? label : readableCode(code);
            if (policy != null && !code.isEmpty()) {
                String upper = code.toUpperCase(Locale.ROOT);
                if (policy.purchase.contains(upper)) row.purchase = true;
                boolean named = row.payee != null && !row.payee.trim().isEmpty();
                if (!named && policy.remittancePayee.contains(upper)) {
                    String text = cleanDescription(descriptionPayee(row), policy.strip);
                    if (!text.isEmpty()) {
                        row.payee = text;
                        row.payeeFromDescription = true;
                    }
                }
                if (row.payee != null && policy.generic.contains(row.payee.trim().toUpperCase(Locale.ROOT))) row.genericPayee = true;
            }
            // No counterparty at all: the line can be saved under its type, but never becomes a payee rule.
            if (row.payee == null || row.payee.trim().isEmpty()) row.genericPayee = true;
        }
    }

    /**
     * PKO ends the title with the operation's type code ("DAROWIZNA … | TRANSFER"). Once the profile has read the code,
     * that last line is dropped from the memo; a title made of the code alone stays as it is.
     */
    static void dropTrailingCode(BankRow row, String code) {
        if (code.isEmpty() || row.bankRemittance == null || row.bankRemittance.size() < 2) return;
        String last = row.bankRemittance.get(row.bankRemittance.size() - 1);
        if (last == null || !last.trim().equalsIgnoreCase(code)) return;
        StringBuilder memo = new StringBuilder();
        for (int i = 0; i < row.bankRemittance.size() - 1; i++) {
            if (memo.length() > 0) memo.append(" | ");
            memo.append(row.bankRemittance.get(i));
        }
        if (memo.toString().trim().isEmpty()) return;
        row.memo = memo.toString();
    }

    /** The structured code wins; otherwise the last description line that the profile knows (PKO puts it there). */
    static String typeCode(BankRow row, Policy policy) {
        if (row.typeCode != null && !row.typeCode.isEmpty()) return row.typeCode;
        if (row.bankRemittance == null) return "";
        for (int i = row.bankRemittance.size() - 1; i >= 0; i--) {
            String part = row.bankRemittance.get(i);
            if (part == null) continue;
            String upper = part.trim().toUpperCase(Locale.ROOT);
            if (policy != null && (policy.labels.containsKey(upper) || policy.purchase.contains(upper)
                || policy.blocked.contains(upper) || policy.remittancePayee.contains(upper))) return part.trim();
        }
        return "";
    }

    /** First description line that is not the type code itself, with spacing tidied. */
    static String descriptionPayee(BankRow row) {
        if (row.bankRemittance == null) return "";
        for (String part : row.bankRemittance) {
            if (part == null) continue;
            String text = part.replaceAll("[\\s\\u00a0]+", " ").trim();
            if (text.isEmpty() || text.equalsIgnoreCase(row.typeCode) || text.matches("[0-9 ]+")) continue;
            return text.length() > 60 ? text.substring(0, 60).trim() : text;
        }
        return "";
    }

    /** Null when empty or not a valid expression (the profile import rejects such files anyway). */
    static java.util.regex.Pattern stripPattern(String value) {
        if (value == null || value.trim().isEmpty()) return null;
        try {
            return java.util.regex.Pattern.compile(value.trim());
        } catch (java.util.regex.PatternSyntaxException invalid) {
            return null;
        }
    }

    /** Applies the profile's strip expressions; a result too short to name a shop keeps the original text. */
    static String cleanDescription(String text, List<java.util.regex.Pattern> strip) {
        String out = text;
        for (java.util.regex.Pattern p : strip) out = p.matcher(out).replaceAll("").replaceAll("\\s+", " ").trim();
        return out.length() >= 3 ? out : text;
    }

    /** Unknown codes are shown as written by the bank, but only when they look like a code, not free text. */
    static String readableCode(String code) {
        return code != null && code.matches("[A-Za-z0-9_-]{2,64}") ? code : "";
    }

    static List<String> codes(String value) {
        List<String> out = new ArrayList<>();
        if (value == null) return out;
        for (String part : value.split("\\|")) {
            String code = part.trim().toUpperCase(Locale.ROOT);
            if (!code.isEmpty()) out.add(code);
        }
        return out;
    }

    /** "CODE=Label|CODE=Label"; malformed parts are rejected by AlertProfile before they are stored. */
    static Map<String, String> labels(String value) {
        Map<String, String> out = new LinkedHashMap<>();
        if (value == null) return out;
        for (String part : value.split("\\|")) {
            int at = part.indexOf('=');
            if (at <= 0) continue;
            String code = part.substring(0, at).trim().toUpperCase(Locale.ROOT);
            String label = part.substring(at + 1).trim();
            if (!code.isEmpty() && !label.isEmpty()) out.put(code, label);
        }
        return out;
    }

    static boolean validLabels(String value) {
        if (value == null || value.trim().isEmpty()) return true;
        for (String part : value.split("\\|")) {
            int at = part.indexOf('=');
            if (at <= 0) return false;
            String code = part.substring(0, at).trim();
            String label = part.substring(at + 1).trim();
            if (!code.matches("[A-Za-z0-9_-]{1,64}") || label.isEmpty() || label.length() > 40) return false;
        }
        return true;
    }
}
