package org.classicbudget.patch;

import android.content.Context;
import android.content.SharedPreferences;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Opt-in local counterparty hints for the bank import and transaction inbox.
 */
final class MerchantStore {
    enum Record { NEW, KNOWN, SKIPPED, FAILED }
    private MerchantStore() {
    }

    static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("cb-merchant-names", Context.MODE_PRIVATE);
    }

    static synchronized List<MerchantNames.Seen> list(Context context) {
        return MerchantNames.fresh(MerchantNames.decode(prefs(context).getString("seen", "")), BankImportStore.today(0));
    }

    /** Called by the listener for every parsed notification; keeps supported transaction candidates. */
    static synchronized Record record(Context context, String source, String notificationKey, long postedAt, AlertProfile.Hit result) {
        if (result == null) return Record.SKIPPED;
        try {
            MerchantNames.Seen seen = new MerchantNames.Seen();
            seen.transferTitleHash = MerchantNames.transferTitleHash(result.memo);
            if (!result.memo.isEmpty() && seen.transferTitleHash.isEmpty()) return Record.FAILED;
            // An update of the same notification with the same content replaces it; a new payment is a new entry.
            String id = notificationKey + "|" + result.amount + "|" + result.payee;
            if ("in".equals(result.direction)) id += "|inflow";
            if (!seen.transferTitleHash.isEmpty()) id += "|" + seen.transferTitleHash;
            seen.date = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(new Date(postedAt));
            String legacyId = EnableBankingCore.sha256Hex(id).substring(0, 16);
            String datedId = EnableBankingCore.sha256Hex(id + "|" + seen.date).substring(0, 16);
            seen.id = EnableBankingCore.sha256Hex(source + "|" + result.currency + "|" + id + "|" + seen.date).substring(0, 16);
            seen.amount = result.amount;
            seen.source = source;
            seen.currency = result.currency;
            seen.name = result.payee;
            seen.inflow = "in".equals(result.direction);
            seen.accountMask = result.account;
            String today = BankImportStore.today(0);
            List<MerchantNames.Seen> previous = list(context);
            for (MerchantNames.Seen entry : previous) {
                if (!entry.date.equals(seen.date) || (!entry.id.equals(seen.id) && !(entry.source.isEmpty() && entry.currency.equals(result.currency)
                    && (entry.id.equals(datedId) || entry.id.equals(legacyId))))) continue;
                String account = entry.accountMask.isEmpty() ? seen.accountMask : seen.accountMask.isEmpty() || entry.accountMask.equals(seen.accountMask) ? entry.accountMask : "?";
                if (!entry.accountMask.equals(account)) {
                    entry.accountMask = account;
                    if (!prefs(context).edit().putString("seen", MerchantNames.encode(previous)).commit()) return Record.FAILED;
                }
                return Record.KNOWN;
            }
            List<MerchantNames.Seen> all = MerchantNames.add(previous, seen, today);
            return prefs(context).edit().putString("seen", MerchantNames.encode(all)).commit() ? Record.NEW : Record.FAILED;
        } catch (Exception ignored) {
            // A name that cannot be stored is only a missing suggestion; never log notification content.
            return Record.FAILED;
        }
    }

    /**
     * All payments of one notification. Each has its own id (amount and payee are part of it), so two payments of one
     * notification are two entries. NEW if any was new, FAILED if any could not be stored, SKIPPED for none.
     */
    static synchronized Record recordAll(Context context, String source, String notificationKey, long postedAt, List<AlertProfile.Hit> hits) {
        if (hits.isEmpty()) return Record.SKIPPED;
        Record result = Record.KNOWN;
        for (AlertProfile.Hit hit : hits) {
            Record one = record(context, source, notificationKey, postedAt, hit);
            if (one == Record.FAILED) result = Record.FAILED;
            else if (one == Record.NEW && result != Record.FAILED) result = Record.NEW;
        }
        return result;
    }

    static int count(Context context) {
        return list(context).size();
    }

    static int unread(Context context) {
        int count = 0;
        for (MerchantNames.Seen entry : list(context)) if (!entry.reviewed) count++;
        return count + UnknownAlerts.list(context).size();
    }

    private static final String IN_BUDGET = "inbudget/";

    /** Links a notification to the budget entry it turned out to be, so no second notification claims that entry. */
    static synchronized void claim(Context context, String id, String guid) {
        prefs(context).edit().putString(IN_BUDGET + id, guid).apply();
        markReviewed(context, id);
    }

    /** The budget entry a notification was linked to, or null. */
    static String claimOf(Context context, String id) {
        return prefs(context).getString(IN_BUDGET + id, null);
    }

    private static final String NOT_IN_BUDGET = "notinbudget/";

    /**
     * "Unlink": the notification is open again and that entry is not offered for it any more (a wrong match would
     * otherwise come straight back, a bank entry even closing the card again by itself).
     */
    static synchronized void unclaim(Context context, String id, String guid) {
        SharedPreferences.Editor change = prefs(context).edit().remove(IN_BUDGET + id);
        if (guid != null) change.putString(NOT_IN_BUDGET + id, guid);
        List<MerchantNames.Seen> entries = list(context);
        for (MerchantNames.Seen entry : entries) {
            if (entry.id.equals(id)) entry.reviewed = false;
        }
        change.putString("seen", MerchantNames.encode(entries)).apply();
    }

    /** The entry the person said a notification is not, or null. */
    static String refusedOf(Context context, String id) {
        return prefs(context).getString(NOT_IN_BUDGET + id, null);
    }

    /** Entries linked to the notifications still kept; links of notifications that expired are dropped. */
    static synchronized java.util.Set<String> claimed(Context context, List<MerchantNames.Seen> kept) {
        java.util.Set<String> ids = new java.util.HashSet<>();
        for (MerchantNames.Seen entry : kept) ids.add(entry.id);
        java.util.Set<String> guids = new java.util.HashSet<>();
        SharedPreferences.Editor stale = null;
        for (java.util.Map.Entry<String, ?> link : prefs(context).getAll().entrySet()) {
            if (link.getKey().startsWith(NOT_IN_BUDGET)) {
                // Refusals of notifications that expired are dropped the same way.
                if (!ids.contains(link.getKey().substring(NOT_IN_BUDGET.length()))) (stale == null ? stale = prefs(context).edit() : stale).remove(link.getKey());
                continue;
            }
            if (!link.getKey().startsWith(IN_BUDGET)) continue;
            if (ids.contains(link.getKey().substring(IN_BUDGET.length()))) guids.add(String.valueOf(link.getValue()));
            else (stale == null ? stale = prefs(context).edit() : stale).remove(link.getKey());
        }
        if (stale != null) stale.apply();
        return guids;
    }

    static synchronized void markReviewed(Context context, String id) {
        List<MerchantNames.Seen> entries = list(context);
        for (MerchantNames.Seen entry : entries) {
            if (entry.id.equals(id) && !entry.reviewed) {
                entry.reviewed = true;
                prefs(context).edit().putString("seen", MerchantNames.encode(entries)).apply();
                return;
            }
        }
    }

    static synchronized void receipt(Context context, long time, Record result, String status, String fields) {
        
        SharedPreferences store = prefs(context);
        String counter = "profile_received_" + result.name();
        int count = store.getInt(counter, 0);
        SharedPreferences.Editor change = store.edit();
        if (count < Integer.MAX_VALUE) change.putInt(counter, count + 1);
        if (time >= store.getLong("last_received", 0)) {
            change.putLong("last_received", time).putString("last_result", status).putString("last_fields", fields);
        }
        change.apply();
    }

    static final String SKIPS = "recent_skips";
    static final int MAX_SKIPS = 12;

    /** The newest skipped notifications of enabled apps (time, title, reason), kept on the phone for the status screen. */
    static synchronized void skip(Context context, long time, String why) {
        SharedPreferences store = prefs(context);
        org.json.JSONArray out = new org.json.JSONArray();
        String line = time + "\t" + why.replace('\n', ' ');
        out.put(line);
        try {
            org.json.JSONArray old = new org.json.JSONArray(store.getString(SKIPS, "[]"));
            for (int i = 0; i < old.length() && out.length() < MAX_SKIPS; i++) {
                String previous = old.optString(i);
                // An app that updates one notification many times keeps one line for it.
                if (!previous.substring(previous.indexOf('\t') + 1).equals(why.replace('\n', ' '))) out.put(previous);
            }
        } catch (org.json.JSONException malformed) {
            // start again with this line
        }
        store.edit().putString(SKIPS, out.toString()).apply();
    }

    /** "time · title · reason" lines, newest first. */
    static synchronized List<String[]> skips(Context context) {
        List<String[]> out = new java.util.ArrayList<>();
        try {
            org.json.JSONArray all = new org.json.JSONArray(prefs(context).getString(SKIPS, "[]"));
            for (int i = 0; i < all.length(); i++) {
                String line = all.optString(i);
                int tab = line.indexOf('\t');
                if (tab > 0) out.add(new String[]{line.substring(0, tab), line.substring(tab + 1)});
            }
        } catch (org.json.JSONException malformed) {
            return out;
        }
        return out;
    }

    static synchronized void rescanReceipt(Context context, String summary) {
        
        prefs(context).edit().putLong("last_rescan", System.currentTimeMillis())
            .putString("last_rescan_result", summary).apply();
    }
}
