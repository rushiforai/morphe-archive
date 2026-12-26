/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.content.Context;

import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.regex.Pattern;

import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.SimpleJson;

/**
 * Pure, zero-allocation-fast-path Quick Reply Slash Snippets engine for Zalo X0R.
 *
 * <p>Users type {@code /stk}, {@code /dc}, {@code /baogia}, {@code /hen}, or any custom shortcut
 * in Zalo's chat composer to pop a 1-tap suggestion pill. Supports dynamic variables:
 * {@code {ngay}} (dd/MM/yyyy), {@code {gio}} (HH:mm), {@code {thu}} (Vietnamese/English weekday),
 * and {@code {nam}} (yyyy). All data is stored locally in {@link ZaxorPrefs}.
 */
public final class ZaloSlashSnippets {
    public static final int MAX_SNIPPETS = 64;
    public static final int MAX_TRIGGER_LEN = 24;
    public static final int MAX_BODY_LEN = 1000;
    private static final int MAX_JSON_LEN = 96_000;
    private static final Pattern COMBINING_MARKS = Pattern.compile("\\p{M}+");

    private static volatile List<Snippet> cached;

    private ZaloSlashSnippets() { }

    public static final class Snippet {
        public final String trigger; // lowercase without leading '/', e.g. "stk"
        public final String body;

        public Snippet(String trigger, String body) {
            this.trigger = normalizeTrigger(trigger);
            this.body = sanitizeBody(body);
        }

        public String slashTrigger() {
            return "/" + trigger;
        }
    }

    public static final class ActiveToken {
        public final int start;   // index of '/'
        public final int end;     // cursor index
        public final String query; // text after '/', e.g. "st"

        public ActiveToken(int start, int end, String query) {
            this.start = start;
            this.end = end;
            this.query = query;
        }
    }

    public static boolean isEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.SLASH_SNIPPETS_ENABLED, false);
    }

    public static void invalidateCache() {
        cached = null;
    }

    public static List<Snippet> defaults(boolean vi) {
        List<Snippet> out = new ArrayList<>(4);
        if (vi) {
            out.add(new Snippet("stk", "Số tài khoản của mình: [Nhập STK - Ngân hàng - Chủ TK]"));
            out.add(new Snippet("dc", "Địa chỉ nhận hàng: [Nhập địa chỉ chi tiết + SĐT]"));
            out.add(new Snippet("baogia", "Gửi bạn báo giá ngày {ngay} ({thu}):\n- Sản phẩm: \n- Đơn giá: \nCần thêm thông tin cứ nhắn mình nhé!"));
            out.add(new Snippet("hen", "Chào bạn, mình hẹn trao đổi lúc {gio} ngày {ngay} ({thu}) nhé!"));
        } else {
            out.add(new Snippet("bank", "My bank account: [Account No. - Bank - Account Name]"));
            out.add(new Snippet("addr", "Shipping address: [Street, City, Phone]"));
            out.add(new Snippet("quote", "Quote as of {ngay} ({thu}):\n- Item: \n- Price: \nLet me know if you need anything else!"));
            out.add(new Snippet("meet", "Hi, let's catch up at {gio} on {ngay} ({thu})!"));
        }
        return Collections.unmodifiableList(out);
    }

    public static String normalizeTrigger(String raw) {
        if (raw == null) return "";
        String s = raw.trim();
        while (s.startsWith("/")) s = s.substring(1);
        String nfd = Normalizer.normalize(s, Normalizer.Form.NFD);
        String stripped = COMBINING_MARKS.matcher(nfd).replaceAll("")
            .toLowerCase(Locale.ROOT)
            .replace('đ', 'd');
        StringBuilder sb = new StringBuilder(Math.min(stripped.length(), MAX_TRIGGER_LEN));
        for (int i = 0; i < stripped.length() && sb.length() < MAX_TRIGGER_LEN; i++) {
            char c = stripped.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '_' || c == '-') {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public static String sanitizeBody(String raw) {
        if (raw == null) return "";
        String trimmed = raw.trim();
        return trimmed.length() > MAX_BODY_LEN ? trimmed.substring(0, MAX_BODY_LEN) : trimmed;
    }

    /**
     * Fast-path O(tokenLen) detector for an active {@code /query} right before {@code cursor}.
     * Returns {@code null} immediately if the cursor is not on a slash token (zero allocations
     * on normal typing).
     */
    public static ActiveToken detectSlashQuery(CharSequence text, int cursor) {
        if (text == null || cursor <= 0 || cursor > text.length()) return null;
        int start = cursor - 1;
        int steps = 0;
        while (start >= 0 && steps <= MAX_TRIGGER_LEN + 1) {
            char c = text.charAt(start);
            if (c == '/') {
                // Trigger only at start of line/input or after whitespace so URLs (https://...) never trigger.
                if (start > 0 && !Character.isWhitespace(text.charAt(start - 1))) {
                    return null;
                }
                String q = text.subSequence(start + 1, cursor).toString();
                return new ActiveToken(start, cursor, normalizeTrigger(q));
            }
            if (Character.isWhitespace(c)) {
                return null;
            }
            start--;
            steps++;
        }
        return null;
    }

    /** Matches snippets whose trigger starts with or contains {@code query} (up to {@code limit}). */
    public static List<Snippet> matchSnippets(List<Snippet> all, String query, int limit) {
        if (all == null || all.isEmpty() || limit <= 0) return Collections.emptyList();
        String q = normalizeTrigger(query);
        List<Snippet> prefix = new ArrayList<>();
        List<Snippet> contains = new ArrayList<>();
        for (Snippet s : all) {
            if (s == null || s.trigger.isEmpty() || s.body.isEmpty()) continue;
            if (q.isEmpty() || s.trigger.startsWith(q)) {
                prefix.add(s);
            } else if (s.trigger.contains(q)) {
                contains.add(s);
            }
        }
        List<Snippet> out = new ArrayList<>(Math.min(limit, prefix.size() + contains.size()));
        for (Snippet s : prefix) {
            out.add(s);
            if (out.size() >= limit) return out;
        }
        for (Snippet s : contains) {
            out.add(s);
            if (out.size() >= limit) return out;
        }
        return out;
    }

    /** Expands dynamic template variables {@code {ngay}}, {@code {gio}}, {@code {thu}}, {@code {nam}}. */
    public static String expandVariables(String template, long epochMs, TimeZone tz, boolean vi, String name) {
        // Name goes last so braces inside a contact's name are never expanded.
        String text = expandVariables(template, epochMs, tz, vi);
        String safe = name == null ? "" : name;
        return text.replace("{name}", safe).replace("{ten}", safe);
    }

    public static String expandVariables(String template, long epochMs, TimeZone tz, boolean vi) {
        if (template == null || template.isEmpty()) return "";
        if (template.indexOf('{') < 0) return template;
        TimeZone zone = tz != null ? tz : TimeZone.getDefault();
        Date d = new Date(epochMs);
        SimpleDateFormat dateFmt = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
        dateFmt.setTimeZone(zone);
        SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm", Locale.US);
        timeFmt.setTimeZone(zone);
        SimpleDateFormat yearFmt = new SimpleDateFormat("yyyy", Locale.US);
        yearFmt.setTimeZone(zone);

        Calendar cal = Calendar.getInstance(zone);
        cal.setTimeInMillis(epochMs);
        String weekday = formatWeekday(cal.get(Calendar.DAY_OF_WEEK), vi);

        return template
            .replace("{ngay}", dateFmt.format(d))
            .replace("{date}", dateFmt.format(d))
            .replace("{gio}", timeFmt.format(d))
            .replace("{time}", timeFmt.format(d))
            .replace("{thu}", weekday)
            .replace("{day}", weekday)
            .replace("{nam}", yearFmt.format(d))
            .replace("{year}", yearFmt.format(d));
    }

    private static String formatWeekday(int dow, boolean vi) {
        switch (dow) {
            case Calendar.MONDAY: return vi ? "Thứ 2" : "Mon";
            case Calendar.TUESDAY: return vi ? "Thứ 3" : "Tue";
            case Calendar.WEDNESDAY: return vi ? "Thứ 4" : "Wed";
            case Calendar.THURSDAY: return vi ? "Thứ 5" : "Thu";
            case Calendar.FRIDAY: return vi ? "Thứ 6" : "Fri";
            case Calendar.SATURDAY: return vi ? "Thứ 7" : "Sat";
            case Calendar.SUNDAY: return vi ? "Chủ nhật" : "Sun";
            default: return "";
        }
    }

    public static String toJson(List<Snippet> list) {
        List<Map<String, Object>> arr = new ArrayList<>();
        if (list != null) {
            for (Snippet s : list) {
                if (s == null || s.trigger.isEmpty() || s.body.isEmpty()) continue;
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("t", s.trigger);
                item.put("b", s.body);
                arr.add(item);
                if (arr.size() >= MAX_SNIPPETS) break;
            }
        }
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("items", arr);
        return SimpleJson.stringify(root, false);
    }

    public static List<Snippet> fromJson(String json) {
        if (json == null || json.length() > MAX_JSON_LEN || json.trim().isEmpty()) {
            return Collections.emptyList();
        }
        try {
            Map<String, Object> root = SimpleJson.parseObject(json);
            Object rawItems = root.get("items");
            if (!(rawItems instanceof List)) return Collections.emptyList();
            List<Snippet> out = new ArrayList<>();
            for (Object item : (List<?>) rawItems) {
                if (!(item instanceof Map)) continue;
                Map<?, ?> m = (Map<?, ?>) item;
                Object t = m.get("t");
                Object b = m.get("b");
                if (t instanceof String && b instanceof String) {
                    Snippet s = new Snippet((String) t, (String) b);
                    if (!s.trigger.isEmpty() && !s.body.isEmpty()) {
                        out.add(s);
                        if (out.size() >= MAX_SNIPPETS) break;
                    }
                }
            }
            return Collections.unmodifiableList(out);
        } catch (SimpleJson.ParseException | RuntimeException ignored) {
            return Collections.emptyList();
        }
    }

    public static List<Snippet> load(Context context, boolean vi) {
        List<Snippet> snap = cached;
        if (snap != null) return snap;
        if (context == null) return defaults(vi);
        String raw = ZaxorPrefs.of(context).getString(ZaxorPrefs.SLASH_SNIPPETS_JSON, "");
        if (raw == null || raw.trim().isEmpty()) {
            List<Snippet> defs = defaults(vi);
            cached = defs;
            return defs;
        }
        List<Snippet> parsed = fromJson(raw);
        cached = parsed;
        return parsed;
    }

    public static void save(Context context, List<Snippet> list) {
        if (context == null) return;
        List<Snippet> safe = list == null ? Collections.emptyList() : list;
        ZaxorPrefs.of(context).edit().putString(ZaxorPrefs.SLASH_SNIPPETS_JSON, toJson(safe)).apply();
        cached = Collections.unmodifiableList(new ArrayList<>(safe));
    }
}
