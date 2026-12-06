package org.classicbudget.patch;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Local counterparty hints for bank lines without a name. Transfers also require the same exact title.
 */
public final class MerchantNames {
    /** How long a remembered name is kept (a payment can be booked several days later). */
    public static final int KEEP_DAYS = 45;
    public static final int MAX = 300;
    /** The notification may come up to this many days before the bank date (booking after the payment)... */
    public static final int DAYS_BEFORE = 3;
    /** ...and at most this many days after it (time zone / late notification). */
    public static final int DAYS_AFTER = 1;

    private MerchantNames() {
    }

    public static final class Seen {
        /** Stable per notification content, never the notification text itself. */
        public String id;
        /** Local date when the notification arrived (YYYY-MM-DD). */
        public String date;
        /** Exact decimal amount. Old receipts are expenses unless explicitly marked as inflows. */
        String amount;
        String source = "";
        public String currency;
        public String name;
        boolean inflow;
        boolean reviewed;
        /** Empty for earlier entries and shop payments; never stores the transfer title itself. */
        String transferTitleHash = "";
        /** The bank's masked source, or no usable account when the visible fields disagree. */
        String accountMask = "";
    }

    /** Adds or replaces (same id) one name, drops entries older than KEEP_DAYS and keeps at most MAX newest. */
    public static List<Seen> add(List<Seen> list, Seen seen, String today) {
        List<Seen> out = new ArrayList<>();
        for (Seen s : list) {
            if (s.id.equals(seen.id)) continue;
            out.add(s);
        }
        out.add(seen);
        out = fresh(out, today);
        while (out.size() > MAX) out.remove(0);
        return out;
    }

    /** Entries not older than KEEP_DAYS (and not dated in the future by a wrong clock). */
    public static List<Seen> fresh(List<Seen> list, String today) {
        List<Seen> out = new ArrayList<>();
        for (Seen s : list) {
            int age = BankImportCore.dayDistance(s.date, today);
            if (s.date.compareTo(today) <= 0 && age <= KEEP_DAYS) out.add(s);
            else if (s.date.compareTo(today) > 0 && age <= DAYS_AFTER) out.add(s);
        }
        return out;
    }

    static String transferTitleHash(String title) {
        String normalized = title.replaceAll("[\\s\\u00a0\\u202f]+", " ").trim().toUpperCase(Locale.ROOT);
        if (normalized.isEmpty() || normalized.length() > 512) return "";
        try {
            return EnableBankingCore.sha256Hex(normalized);
        } catch (Exception unavailable) {
            return "";
        }
    }

    public static String encode(List<Seen> list) {
        List<Object> items = new ArrayList<>();
        for (Seen s : list) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", s.id);
            m.put("date", s.date);
            m.put("amount", s.amount);
            m.put("source", s.source);
            m.put("currency", s.currency);
            m.put("name", s.name);
            if (s.reviewed) m.put("reviewed", true);
            if (s.inflow) m.put("inflow", true);
            if (!s.transferTitleHash.isEmpty()) m.put("transferTitleHash", s.transferTitleHash);
            if (!s.accountMask.isEmpty()) m.put("accountMask", s.accountMask);
            items.add(m);
        }
        return EnableBankingCore.Json.write(items);
    }

    /** Malformed storage is dropped, never shown or partially trusted. */
    public static List<Seen> decode(String text) {
        List<Seen> out = new ArrayList<>();
        if (text == null || text.isEmpty()) return out;
        try {
            Object parsed = EnableBankingCore.Json.parse(text);
            if (!(parsed instanceof List)) return out;
            Set<String> ids = new HashSet<>();
            for (Object item : (List<?>) parsed) {
                if (!(item instanceof Map)) return new ArrayList<>();
                Map<?, ?> m = (Map<?, ?>) item;
                Seen s = new Seen();
                s.id = (String) m.get("id");
                s.date = (String) m.get("date");
                s.amount = (String) m.get("amount");
                if (s.amount == null) s.amount = java.math.BigDecimal.valueOf(Long.parseLong((String)m.get("cents")),2).toPlainString();
                if (m.get("source") instanceof String) s.source = (String)m.get("source");
                s.currency = (String) m.get("currency");
                s.name = (String) m.get("name");
                s.reviewed = Boolean.TRUE.equals(m.get("reviewed"));
                s.inflow = Boolean.TRUE.equals(m.get("inflow"));
                Object mask = m.get("accountMask");
                if (mask instanceof String && (NotificationRules.validMask((String) mask)
                    || "?".equals(mask))) s.accountMask = (String) mask;
                if (m.containsKey("transferTitleHash")) {
                    s.transferTitleHash = (String) m.get("transferTitleHash");
                    if (s.transferTitleHash == null || !s.transferTitleHash.matches("[0-9a-f]{64}")) return new ArrayList<>();
                }
                if (s.id == null || s.date == null || !s.date.matches("\\d{4}-\\d{2}-\\d{2}") || s.name == null || s.currency == null
                    || new java.math.BigDecimal(s.amount).signum() <= 0 || !ids.add(s.id)) {
                    return new ArrayList<>();
                }
                out.add(s);
            }
        } catch (Exception malformed) {
            return new ArrayList<>();
        }
        return out;
    }
}
