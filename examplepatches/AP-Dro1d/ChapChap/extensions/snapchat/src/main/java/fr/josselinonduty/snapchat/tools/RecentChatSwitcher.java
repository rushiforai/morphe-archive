package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import fr.josselinonduty.snapchat.Prefs;
import fr.josselinonduty.snapchat.ui.BC;

/** BC29 recent chat switcher: bounded last-20 opened chats, search, remove, clear, previous target. */
public final class RecentChatSwitcher {
    private RecentChatSwitcher() {}

    public static final class Recent {
        public String conv = "";
        public String title = "";
        public long openedAt = 0L;
    }

    private static final int MAX = 20;

    public static synchronized List<Recent> list() {
        List<Recent> out = new ArrayList<>();
        try {
            String raw = Prefs.getString(Prefs.BC_RECENT_CHATS, "[]");
            if (raw == null || raw.trim().isEmpty()) return out;
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length() && out.size() < MAX; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                Recent r = new Recent();
                r.conv = o.optString("conv", "");
                r.title = o.optString("title", "");
                r.openedAt = o.optLong("at", 0L);
                if (!r.conv.isEmpty()) out.add(r);
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static synchronized void persist(List<Recent> list) {
        try {
            JSONArray arr = new JSONArray();
            for (int i = 0; i < list.size() && i < MAX; i++) {
                Recent r = list.get(i);
                JSONObject o = new JSONObject();
                o.put("conv", r.conv);
                o.put("title", r.title);
                o.put("at", r.openedAt);
                arr.put(o);
            }
            Prefs.setString(Prefs.BC_RECENT_CHATS, arr.toString());
        } catch (Throwable ignored) {
        }
    }

    public static synchronized void recordOpen(String conv) {
        if (conv == null || conv.trim().isEmpty()) return;
        String key = DeletedItems.normalizeConv(conv);
        if (key == null || key.isEmpty()) key = conv.trim();
        String title = null;
        try { title = AutoStreak.titleFor(key); } catch (Throwable ignored) {}
        if (title == null || title.trim().isEmpty()) {
            try { title = MessageVault.titleForConversationHex(key); } catch (Throwable ignored) {}
        }
        if (title == null || title.trim().isEmpty()) title = MessageVault.shortId(key);
        List<Recent> cur = list();
        Recent found = null;
        for (int i = 0; i < cur.size(); i++) {
            if (cur.get(i).conv.equals(key)) { found = cur.remove(i); break; }
        }
        if (found == null) found = new Recent();
        found.conv = key;
        found.title = title.trim();
        found.openedAt = System.currentTimeMillis();
        cur.add(0, found);
        while (cur.size() > MAX) cur.remove(cur.size() - 1);
        persist(cur);
    }

    public static synchronized void remove(String conv) {
        List<Recent> cur = list();
        for (int i = cur.size() - 1; i >= 0; i--) if (cur.get(i).conv.equals(conv)) cur.remove(i);
        persist(cur);
    }

    public static synchronized void clear() {
        Prefs.setString(Prefs.BC_RECENT_CHATS, "[]");
    }

    public static List<Recent> filter(List<Recent> src, String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.US);
        if (q.isEmpty()) return new ArrayList<>(src == null ? new ArrayList<Recent>() : src);
        List<Recent> out = new ArrayList<>();
        if (src != null) for (Recent r : src) {
            if (r.title != null && r.title.toLowerCase(Locale.US).contains(q)) out.add(r);
        }
        return out;
    }

    public static String previousTitle(List<Recent> src) {
        if (src == null || src.size() < 2) return "";
        return src.get(1).title;
    }

    public static void showDialog(final Activity a) {
        if (a == null) return;
        LinearLayout box = BC.vertical(a);
        box.setPadding(BC.dp(a, 18f), BC.dp(a, 8f), BC.dp(a, 18f), BC.dp(a, 8f));
        final TextView status = BC.text(a, "", 11.5f, BC.dim());
        final EditText search = new EditText(a);
        search.setHint(Loc.t("Search recent chats"));
        search.setSingleLine(true);
        final LinearLayout list = BC.vertical(a);
        final ScrollView scroll = new ScrollView(a);
        scroll.addView(list, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        final Runnable rebuild = new Runnable() {
            @Override public void run() {
                List<Recent> all = list();
                List<Recent> shown = filter(all, search.getText() == null ? "" : search.getText().toString());
                String prev = previousTitle(all);
                status.setText(all.size() + Loc.t(" recent (max 20)") + (prev.isEmpty() ? "" : (" \u00b7 previous: " + prev)));
                list.removeAllViews();
                if (shown.isEmpty()) {
                    list.addView(BC.text(a, all.isEmpty() ? "No recent chats recorded yet. Open a conversation so its messages bind, then reopen." : "No recent chat matches that search.", 12.5f, BC.dim()));
                } else {
                    SimpleDateFormat fmt = new SimpleDateFormat("MMM d, HH:mm", Locale.US);
                    for (final Recent r : shown) {
                        LinearLayout row = BC.horizontal(a);
                        row.setPadding(BC.dp(a, 10f), BC.dp(a, 8f), BC.dp(a, 6f), BC.dp(a, 8f));
                        row.setBackground(BC.round(BC.card(), BC.dpf(a, 12f), BC.stroke(), BC.dpf(a, 1f)));
                        LinearLayout col = BC.vertical(a);
                        col.addView(BC.text(a, r.title, 14f, BC.text(), true));
                        col.addView(BC.text(a, fmt.format(new Date(r.openedAt)) + " \u00b7 " + r.conv, 10.5f, BC.dim()));
                        row.addView(col, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                        TextView rm = BC.text(a, "\u00d7", 18f, BC.dim(), true);
                        rm.setContentDescription(Loc.t("Remove recent ") + r.title);
                        rm.setPadding(BC.dp(a, 12f), BC.dp(a, 6f), BC.dp(a, 12f), BC.dp(a, 6f));
                        rm.setClickable(true);
                        rm.setOnClickListener(v -> { remove(r.conv); run(); });
                        row.addView(rm);
                        list.addView(row, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(a, 5f)));
                    }
                }
            }
        };
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { rebuild.run(); }
        });
        box.addView(status);
        box.addView(search);
        box.addView(scroll, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(a, 380f)));
        rebuild.run();
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Recent chat switcher"))
                .setView(box)
                .setPositiveButton(Loc.t("Close"), null)
                .setNeutralButton(Loc.t("Clear recents"), (d, w) -> { clear(); Toast.makeText(a, Loc.t("Recent chats cleared"), Toast.LENGTH_SHORT).show(); })
                .show();
    }

    public static String runSelfTest() {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        String old = Prefs.getString(Prefs.BC_RECENT_CHATS, null);
        try {
            clear();
            for (int i = 0; i < 25; i++) {
                Recent r = new Recent();
                r.conv = String.format(Locale.US, "%032x", i + 1);
                r.title = "Chat " + i;
                r.openedAt = 1000L + i;
                List<Recent> cur = list();
                cur.add(0, r);
                while (cur.size() > MAX) cur.remove(cur.size() - 1);
                persist(cur);
            }
            List<Recent> l = list();
            boolean bounded = l.size() == 20 && "Chat 24".equals(l.get(0).title) && "Chat 5".equals(l.get(19).title);
            sb.append((bounded ? "PASS " : "FAIL ") + "recent_bounded_last_twenty\n");
            if (bounded) pass++; else fail++;

            recordOpen(l.get(5).conv);
            List<Recent> moved = list();
            boolean moveFront = moved.size() == 20 && moved.get(0).conv.equals(l.get(5).conv);
            String prev = previousTitle(moved);
            boolean prevOk = !prev.isEmpty() && prev.equals(moved.get(1).title);
            sb.append((moveFront && prevOk ? "PASS " : "FAIL ") + "recent_open_moves_front_previous\n");
            if (moveFront && prevOk) pass++; else fail++;

            boolean filtered = filter(moved, "Chat 7").size() >= 1 && filter(moved, "zzz").isEmpty();
            String victim = moved.get(0).conv;
            remove(victim);
            boolean removed = list().size() == 19 && list().get(0).conv.equals(moved.get(1).conv);
            sb.append((filtered && removed ? "PASS " : "FAIL ") + "recent_search_remove_entry\n");
            if (filtered && removed) pass++; else fail++;

            clear();
            boolean cleared = list().isEmpty() && Prefs.BC_RECENT_CHATS.equals("bc_recent_chats");
            sb.append((cleared ? "PASS " : "FAIL ") + "recent_clear_and_key_stable\n");
            if (cleared) pass++; else fail++;
        } catch (Throwable e) {
            sb.append("FAIL recent_selftest_exception_" + e.getClass().getSimpleName() + "\n");
            fail++;
        } finally {
            try {
                if (old == null) Prefs.remove(Prefs.BC_RECENT_CHATS);
                else Prefs.setString(Prefs.BC_RECENT_CHATS, old);
            } catch (Throwable ignored) {}
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }
}
