package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import fr.josselinonduty.snapchat.Prefs;
import fr.josselinonduty.snapchat.ui.BC;

/**
 * BC31 private nicknames, BC32 manually chosen friend time zone, BC35 compact friend card.
 * Everything is local, account-scoped and never inferred from location.
 */
public final class FriendExtras {
    private FriendExtras() {}

    private static final java.util.Map<String, String> feedAliases = new java.util.concurrent.ConcurrentHashMap<>();
    private static volatile long feedBindAt = 0L;

    /** BC31 feed title layer: record the current chat feed row's display name and private alias. */
    public static void noteFeedBind(String original, String alias) {
        try {
            feedBindAt = android.os.SystemClock.uptimeMillis();
            if (original == null || original.trim().isEmpty()) return;
            String k = original.trim();
            if (alias == null || alias.trim().isEmpty()) feedAliases.remove(k);
            else feedAliases.put(k, alias.trim());
        } catch (Throwable ignored) {
        }
    }

    /** Replace a StackDraw feed-row title with its private alias only during feed row binds. */
    public static CharSequence applyFeedTitleAlias(CharSequence input) {
        try {
            if (input == null || input.length() == 0) return input;
            if (android.os.SystemClock.uptimeMillis() - feedBindAt > 2600L) return input;
            if (DeletedItems.isChatScreenActive()) return input;
            String plain = input.toString();
            String alias = feedAliases.get(plain.trim());
            if (alias == null || alias.isEmpty() || alias.equals(plain)) return input;
            return alias;
        } catch (Throwable ignored) {
            return input;
        }
    }

    private static JSONObject root(String prefKey) {
        try {
            String raw = Prefs.getString(prefKey, "{}");
            return raw == null || raw.trim().isEmpty() ? new JSONObject() : new JSONObject(raw);
        } catch (Throwable ignored) {
            return new JSONObject();
        }
    }

    private static JSONObject accountMap(JSONObject root) {
        try {
            String acct = DeletedItems.accountKey();
            JSONObject accounts = root.optJSONObject("__accounts");
            if (accounts == null) { accounts = new JSONObject(); root.put("__accounts", accounts); }
            JSONObject map = accounts.optJSONObject(acct);
            if (map == null) { map = new JSONObject(); accounts.put(acct, map); }
            return map;
        } catch (Throwable ignored) {
            return new JSONObject();
        }
    }

    private static String key(String conv, String title) {
        if (conv != null && !DeletedItems.normalizeConv(conv).isEmpty()) return "c:" + DeletedItems.normalizeConv(conv);
        if (title != null && !title.trim().isEmpty()) return "t:" + title.trim().toLowerCase(Locale.US);
        return "";
    }

    private static String get(String pref, String conv, String title) {
        try {
            JSONObject map = accountMap(root(pref));
            String k = key(conv, title);
            if (!k.isEmpty()) {
                String v = map.optString(k, "");
                if (!v.isEmpty()) return v;
            }
            if (title != null && !title.trim().isEmpty()) return map.optString("t:" + title.trim().toLowerCase(Locale.US), "");
            return "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static boolean put(String pref, String conv, String title, String value) {
        try {
            JSONObject r = root(pref);
            JSONObject map = accountMap(r);
            String k = key(conv, title);
            if (k.isEmpty()) return false;
            if (value == null || value.trim().isEmpty()) map.remove(k);
            else map.put(k, value.trim());
            Prefs.setString(pref, r.toString());
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static String nicknameFor(String conv, String title) {
        return get(Prefs.BC_NICKNAMES, conv, title);
    }

    public static boolean putNickname(String conv, String title, String nickname) {
        return put(Prefs.BC_NICKNAMES, conv, title, nickname);
    }

    public static String timezoneFor(String conv, String title) {
        return get(Prefs.BC_FRIEND_TIMEZONES, conv, title);
    }

    public static boolean putTimezone(String conv, String title, String tzId) {
        try {
            if (tzId != null && !tzId.trim().isEmpty()) {
                String id = tzId.trim();
                if (!java.util.Arrays.asList(TimeZone.getAvailableIDs()).contains(id)) return false;
                return put(Prefs.BC_FRIEND_TIMEZONES, conv, title, id);
            }
            return put(Prefs.BC_FRIEND_TIMEZONES, conv, title, "");
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static String timeLabelAt(String tzId, long epochMillis) {
        try {
            SimpleDateFormat f = new SimpleDateFormat("HH:mm", Locale.US);
            f.setTimeZone(TimeZone.getTimeZone(tzId));
            return f.format(new Date(epochMillis));
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static String dateKey(String tzId, long epochMillis) {
        try {
            SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            f.setTimeZone(TimeZone.getTimeZone(tzId));
            return f.format(new Date(epochMillis));
        } catch (Throwable ignored) {
            return "";
        }
    }

    /** Day relation between friend's chosen zone and device zone at a given instant. */
    public static String dayRelation(String friendTz, long epochMillis, String deviceTz) {
        String a = dateKey(friendTz, epochMillis);
        String b = dateKey(deviceTz, epochMillis);
        if (a.isEmpty() || b.isEmpty()) return "";
        if (a.equals(b)) return "same day";
        return a.compareTo(b) > 0 ? "next day" : "previous day";
    }

    public static String localTimeSummary(String friendTz, long epochMillis) {
        if (friendTz == null || friendTz.trim().isEmpty()) return "";
        String t = timeLabelAt(friendTz, epochMillis);
        if (t.isEmpty()) return "";
        String dev = TimeZone.getDefault().getID();
        return t + " \u00b7 " + dayRelation(friendTz, epochMillis, dev);
    }

    public static int offsetMinutes(String tzId, long epochMillis) {
        try {
            return TimeZone.getTimeZone(tzId).getOffset(epochMillis) / 60000;
        } catch (Throwable ignored) {
            return Integer.MIN_VALUE;
        }
    }

    /** BC35: concatenate only non-empty enabled pieces; empty string when nothing exists. */
    public static String compactCard(String nickname, String note, String timeSummary) {
        StringBuilder sb = new StringBuilder();
        if (nickname != null && !nickname.trim().isEmpty()) sb.append(nickname.trim());
        if (note != null && !note.trim().isEmpty()) { if (sb.length() > 0) sb.append(" \u00b7 "); sb.append(note.trim()); }
        if (timeSummary != null && !timeSummary.trim().isEmpty()) { if (sb.length() > 0) sb.append(" \u00b7 "); sb.append(timeSummary.trim()); }
        return sb.toString();
    }

    public static void showConfig(final Activity a, final String prefillTitle, final String prefillConv) {
        if (a == null) return;
        String title = prefillTitle == null ? "" : prefillTitle.trim();
        String conv = DeletedItems.normalizeConv(prefillConv);
        if (conv.isEmpty() && !title.isEmpty()) {
            String found = MessageVault.findConversationHex(title);
            if (found != null) conv = found;
        }
        String curNick = nicknameFor(conv, title);
        String curTz = timezoneFor(conv, title);
        LinearLayout box = BC.vertical(a);
        box.setPadding(28, 16, 28, 8);
        final EditText name = new EditText(a);
        name.setHint(Loc.t("Friend name")); name.setSingleLine(true); name.setText(title); name.setTextColor(BC.text()); name.setHintTextColor(BC.dim());
        box.addView(name);
        final EditText nick = new EditText(a);
        nick.setHint(Loc.t("Private nickname (blank resets)")); nick.setSingleLine(true); nick.setText(curNick); nick.setTextColor(BC.text()); nick.setHintTextColor(BC.dim());
        box.addView(nick);
        final EditText tz = new EditText(a);
        tz.setHint(Loc.t("Manual time zone id, e.g. Europe/London")); tz.setSingleLine(true); tz.setText(curTz); tz.setTextColor(BC.text()); tz.setHintTextColor(BC.dim());
        box.addView(tz);
        String preview = compactCard(curNick, FriendNotesDialog.noteFor(conv, title), localTimeSummary(curTz, System.currentTimeMillis()));
        box.addView(BC.text(a, preview.isEmpty() ? "Compact friend card: empty (hidden)" : "Compact friend card: " + preview, 11.5f, BC.dim()));
        final String fTitle = title;
        final String fConv = conv;
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Friend extras"))
                .setView(box)
                .setPositiveButton(Loc.t("Save"), (d, w) -> {
                    String n = name.getText().toString().trim();
                    String c = fConv;
                    if (c.isEmpty() && !n.isEmpty()) {
                        String found = MessageVault.findConversationHex(n);
                        if (found != null) c = found;
                    }
                    if (c.isEmpty() && n.isEmpty()) { Toast.makeText(a, Loc.t("Enter a friend name"), Toast.LENGTH_SHORT).show(); return; }
                    putNickname(c, n, nick.getText().toString());
                    String zone = tz.getText().toString().trim();
                    if (!zone.isEmpty() && !putTimezone(c, n, zone)) {
                        Toast.makeText(a, Loc.t("Unknown time zone id: ") + zone, Toast.LENGTH_LONG).show();
                        return;
                    }
                    if (zone.isEmpty()) putTimezone(c, n, "");
                    Toast.makeText(a, Loc.t("Friend extras saved locally"), Toast.LENGTH_SHORT).show();
                })
                .setNeutralButton(Loc.t("Reset nickname"), (d, w) -> {
                    putNickname(fConv, title, "");
                    Toast.makeText(a, Loc.t("Private nickname reset"), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(Loc.t("Cancel"), null).show();
    }

    public static String runSelfTest(Activity c) {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        String oldNick = "", oldTz = "";
        try {
            // BC31 nickname scoped + reset restores original (store empty).
            putNickname("convA", "Alice", "");
            putNickname("convB", "Bob", "");
            boolean saved = putNickname("convA", "Alice", "Ali");
            boolean scoped = "Ali".equals(nicknameFor("convA", "Alice")) && "".equals(nicknameFor("convB", "Bob"));
            putNickname("convA", "Alice", "");
            boolean reset = "".equals(nicknameFor("convA", "Alice"));
            boolean nickOk = saved && scoped && reset;
            sb.append((nickOk ? "PASS " : "FAIL ") + "nickname_scoped_reset\n"); if (nickOk) pass++; else fail++;

            // BC32 manual zone, day relation and DST offset change.
            long epoch = 0L;
            boolean tzTime = "00:00".equals(timeLabelAt("UTC", epoch));
            String sum = localTimeSummary("UTC", epoch);
            int nySummer = offsetMinutes("America/New_York", 1720000000000L);
            int nyWinter = offsetMinutes("America/New_York", 1700000000000L);
            boolean tzOk = tzTime && sum != null && sum.startsWith("00:00") && nySummer != nyWinter;
            boolean stored = putTimezone("convA", "Alice", "Europe/London") && "Europe/London".equals(timezoneFor("convA", "Alice"));
            putTimezone("convA", "Alice", "");
            boolean tzClear = "".equals(timezoneFor("convA", "Alice"));
            sb.append((tzOk && stored && tzClear ? "PASS " : "FAIL ") + "timezone_manual_day_dst\n"); if (tzOk && stored && tzClear) pass++; else fail++;

            // BC35 compact card omits empty parts and collapses when empty.
            String card = compactCard("Ali", "", "14:30 \u00b7 same day");
            boolean cardOk = "Ali \u00b7 14:30 \u00b7 same day".equals(card) && "".equals(compactCard("", " ", ""));
            sb.append((cardOk ? "PASS " : "FAIL ") + "compact_card_omits_empty\n"); if (cardOk) pass++; else fail++;
        } catch (Throwable e) {
            sb.append("FAIL friend_selftest_exception_" + e.getClass().getSimpleName() + "\n"); fail++;
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }
}
