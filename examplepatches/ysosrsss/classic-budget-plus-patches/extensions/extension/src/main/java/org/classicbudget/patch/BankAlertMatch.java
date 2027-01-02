package org.classicbudget.patch;

import android.content.SharedPreferences;
import org.json.JSONObject;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** One fetch can cover several external accounts mapped to the same budget account.
 * Count competitors across the complete window before suggesting a payee. */
final class BankAlertMatch {
    private static final class Scope {
        final JSONObject policy;
        final Map<String,List<MerchantNames.Seen>> byAccount = new HashMap<>();
        Scope(JSONObject policy) { this.policy = policy; }
    }

    private static final class Match {
        final MerchantNames.Seen seen;
        final String group;
        Match(MerchantNames.Seen seen, String group) { this.seen = seen; this.group = group; }
    }

    private final Map<String,Scope> scopes = new HashMap<>();
    private final Map<BankRow,List<Match>> candidates = new IdentityHashMap<>();
    private final Map<String,Integer> counts = new HashMap<>();
    private final Map<String,String> latestStart = new HashMap<>();

    static BankAlertMatch load(BankImportStore store) throws Exception {
        BankAlertMatch result = new BankAlertMatch();
        SharedPreferences prefs = AlertProfileListener.prefs(store.context);
        for (String key : prefs.getAll().keySet()) {
            if (!key.startsWith("profile/")) continue;
            String source = key.substring(8);
            if (!prefs.getBoolean("on/" + source,false) || !prefs.getBoolean("inbox/" + source,false)) continue;
            JSONObject policy;
            try { policy = new AlertProfile(prefs.getString(key,"")).data.optJSONObject("bankMatch"); }
            // A damaged stored profile must not hide the bank's transactions; the profile screen reports it.
            catch (Exception broken) { continue; }
            if (policy != null && !policy.optString("bank").isEmpty()) result.addProfile(source, policy);
        }
        for (MerchantNames.Seen seen : MerchantStore.list(store.context)) {
            if (!result.scopes.containsKey(seen.source) || seen.inflow) continue;
            BankImportStore.Account target = NotificationRules.account(store, seen);
            if (target != null) result.addReceipt(target.guid, seen);
        }
        return result;
    }

    void addProfile(String source, JSONObject policy) {
        scopes.put(source, new Scope(policy));
    }

    void addReceipt(String guid, MerchantNames.Seen seen) {
        Scope scope = scopes.get(seen.source);
        if (scope == null || seen.inflow || guid == null || guid.isEmpty()) return;
        List<MerchantNames.Seen> list = scope.byAccount.get(guid);
        if (list == null) {
            list = new ArrayList<>();
            scope.byAccount.put(guid, list);
        }
        list.add(seen);
    }

    private static boolean contains(JSONObject policy, String key, String token) {
        if (token == null || token.trim().isEmpty()) return false;
        for (String choice : policy.optString(key).split("\\|")) if (choice.trim().equalsIgnoreCase(token.trim())) return true;
        return false;
    }

    private static boolean hasCode(BankRow row, JSONObject policy, String key) {
        if (row.bankRemittance != null) for (String part : row.bankRemittance) if (contains(policy,key,part)) return true;
        return false;
    }

    void prepare(String bank, List<BankRow> rows) {
        for (Scope scope : scopes.values()) {
            if (!bank.equalsIgnoreCase(scope.policy.optString("bank"))) continue;
            for (BankRow row : rows) {
                row.purchase |= hasCode(row,scope.policy,"purchaseCodes");
                row.genericPayee |= contains(scope.policy,"genericPayees",row.payee);
            }
        }
    }

    void include(String bank, String guid, String from, List<BankImportCore.Decision> decisions) {
        for (Map.Entry<String,Scope> pair : scopes.entrySet()) {
            Scope scope = pair.getValue();
            if (!bank.equalsIgnoreCase(scope.policy.optString("bank"))) continue;
            List<MerchantNames.Seen> hints = scope.byAccount.get(guid);
            if (hints == null) continue;
            String group = pair.getKey() + "|" + guid;
            String start = latestStart.get(group);
            if (start == null || start.compareTo(from) < 0) latestStart.put(group,from);
            for (BankImportCore.Decision d : decisions) {
                if (d.amount >= 0 || d.action == BankImportCore.Action.UNSUPPORTED || d.action == BankImportCore.Action.STALE) continue;
                BankRow row = d.row;
                // The bank profile may know more purchase types than this alert profile (see BankProfiles).
                boolean purchase = row.purchase || hasCode(row,scope.policy,"purchaseCodes");
                for (MerchantNames.Seen seen : hints) {
                    if (!eligible(row,seen,purchase,scope.policy)) continue;
                    Integer previous = counts.get(seen.id);
                    counts.put(seen.id,previous == null ? 1 : previous + 1);
                    // Named and already-imported rows still compete for the same alert.
                    if (d.action == BankImportCore.Action.ALREADY || (row.payee != null && !row.payee.trim().isEmpty()
                        && !(purchase && contains(scope.policy,"genericPayees",row.payee)))) continue;
                    List<Match> matches = candidates.get(row);
                    if (matches == null) {
                        matches = new ArrayList<>();
                        candidates.put(row,matches);
                    }
                    matches.add(new Match(seen,group));
                }
            }
        }
    }

    private static boolean eligible(BankRow row, MerchantNames.Seen seen, boolean purchase, JSONObject policy) {
        if (!row.currency.equals(seen.currency) || new BigDecimal(row.amount).abs().compareTo(new BigDecimal(seen.amount)) != 0) return false;
        int window = seen.date.compareTo(row.date) <= 0 ? MerchantNames.DAYS_BEFORE : MerchantNames.DAYS_AFTER;
        if (BankImportCore.dayDistance(seen.date,row.date) > window) return false;
        if (seen.transferTitleHash.isEmpty()) return purchase;
        if (purchase || hasCode(row,policy,"blockedTransferCodes") || row.bankRemittance == null) return false;
        for (String part : row.bankRemittance) {
            if (part != null && seen.transferTitleHash.equals(MerchantNames.transferTitleHash(part))) return true;
        }
        return false;
    }

    Map<BankRow,String> resolve() {
        Map<BankRow,String> result = new IdentityHashMap<>();
        for (Map.Entry<BankRow,List<Match>> candidate : candidates.entrySet()) {
            if (candidate.getValue().size() != 1) continue;
            Match match = candidate.getValue().get(0);
            MerchantNames.Seen seen = match.seen;
            String from = latestStart.get(match.group);
            if (counts.get(seen.id) == 1 && seen.date.compareTo(from) >= 0
                && BankImportCore.dayDistance(seen.date, from) >= MerchantNames.DAYS_AFTER) {
                result.put(candidate.getKey(), seen.name);
            }
        }
        return result;
    }
}
