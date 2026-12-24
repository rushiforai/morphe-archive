package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Typeface;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import fr.josselinonduty.snapchat.Prefs;
import fr.josselinonduty.snapchat.ui.BC;

/**
 * BC30 unread and mentions inbox. UiChatList.bind feeds visible FeedEntry rows here; the parser
 * reads ChatItem unread counts, SnapItem unviewed counts, MENTIONED state and Viewed flag from the
 * row model, persists a bounded local index, and the inbox dialog only reads/filters it without
 * opening Snaps, marking messages read or calling any native navigation.
 */
public final class ChatFeedIndex {
    private ChatFeedIndex() {}

    public static final class Parsed {
        public int unreadChats;
        public int unviewedSnaps;
        public boolean mentioned;
        public boolean viewed = true;
        public boolean group;
    }

    public static final class Entry {
        public String conv = "";
        public String title = "";
        public boolean group;
        public int unreadChats;
        public int unviewedSnaps;
        public boolean mentioned;
        public boolean viewed = true;
        public long updatedAt;
    }

    private static final Pattern UNREAD_CHATS = Pattern.compile("mUnreadChatCount=(\\d+)");
    private static final Pattern UNVIEWED_SNAPS = Pattern.compile("mUnviewedSnapCount=(\\d+)");
    private static final Pattern VIEWED = Pattern.compile("mViewed=(true|false)");
    private static final int MAX_ENTRIES = 120;
    private static final Map<String, Entry> index = new LinkedHashMap<>();
    private static boolean loaded;

    private static synchronized void ensureLoaded() {
        if (loaded) return;
        loaded = true;
        index.clear();
        try {
            String raw = Prefs.getString(Prefs.BC_FEED_INBOX, "[]");
            if (raw == null || raw.trim().isEmpty()) return;
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                Entry e = new Entry();
                e.conv = o.optString("conv", "");
                e.title = o.optString("title", "");
                if (e.conv.isEmpty() || e.title.isEmpty()) continue;
                e.group = o.optBoolean("group", false);
                e.unreadChats = o.optInt("unreadChats", 0);
                e.unviewedSnaps = o.optInt("unviewedSnaps", 0);
                e.mentioned = o.optBoolean("mentioned", false);
                e.viewed = o.optBoolean("viewed", true);
                e.updatedAt = o.optLong("updatedAt", 0L);
                index.put(e.conv, e);
            }
        } catch (Throwable ignored) {
        }
    }

    private static synchronized void persist() {
        try {
            JSONArray arr = new JSONArray();
            for (Entry e : index.values()) {
                JSONObject o = new JSONObject();
                o.put("conv", e.conv);
                o.put("title", e.title);
                o.put("group", e.group);
                o.put("unreadChats", e.unreadChats);
                o.put("unviewedSnaps", e.unviewedSnaps);
                o.put("mentioned", e.mentioned);
                o.put("viewed", e.viewed);
                o.put("updatedAt", e.updatedAt);
                arr.put(o);
            }
            Prefs.setString(Prefs.BC_FEED_INBOX, arr.toString());
        } catch (Throwable ignored) {
        }
    }

    public static Parsed parseFeedRow(Object feedRow) {
        Parsed p = new Parsed();
        if (feedRow == null) return p;
        String raw = String.valueOf(feedRow);
        Matcher m = UNREAD_CHATS.matcher(raw);
        if (m.find()) {
            try { p.unreadChats = Integer.parseInt(m.group(1)); } catch (Throwable ignored) {}
        }
        m = UNVIEWED_SNAPS.matcher(raw);
        if (m.find()) {
            try { p.unviewedSnaps = Integer.parseInt(m.group(1)); } catch (Throwable ignored) {}
        }
        p.mentioned = raw.contains("ChatItemState.MENTIONED") || raw.contains("mState=MENTIONED")
                || raw.contains("mQuotedMessageType=MENTION");
        Matcher v = VIEWED.matcher(raw);
        if (v.find()) p.viewed = "true".equalsIgnoreCase(v.group(1));
        else p.viewed = p.unreadChats == 0 && p.unviewedSnaps == 0 && !p.mentioned;
        String up = raw.toUpperCase(Locale.US);
        p.group = up.contains("USERCREATEDGROUP") || up.contains("MConversATIONTYPE=GROUP");
        return p;
    }

    public static void record(Object feedRow, String conv, String title) {
        if (feedRow == null || conv == null || conv.trim().isEmpty() || title == null || title.trim().isEmpty()) return;
        try {
            Parsed p = parseFeedRow(feedRow);
            synchronized (ChatFeedIndex.class) {
                ensureLoaded();
                Entry old = index.get(conv);
                boolean changed = old == null || !title.equals(old.title) || old.group != p.group
                        || old.unreadChats != p.unreadChats || old.unviewedSnaps != p.unviewedSnaps
                        || old.mentioned != p.mentioned || old.viewed != p.viewed;
                Entry e = old == null ? new Entry() : old;
                e.conv = conv;
                e.title = title.trim();
                e.group = p.group;
                e.unreadChats = p.unreadChats;
                e.unviewedSnaps = p.unviewedSnaps;
                e.mentioned = p.mentioned;
                e.viewed = p.viewed;
                e.updatedAt = System.currentTimeMillis();
                index.remove(conv);
                index.put(conv, e);
                while (index.size() > MAX_ENTRIES) {
                    String first = index.keySet().iterator().next();
                    index.remove(first);
                }
                if (changed) persist();
            }
        } catch (Throwable ignored) {
        }
    }

    public static boolean isUnread(Entry e) {
        return e != null && (e.unreadChats > 0 || e.unviewedSnaps > 0 || e.mentioned || !e.viewed);
    }

    public static synchronized List<Entry> entries() {
        ensureLoaded();
        List<Entry> out = new ArrayList<>();
        for (Entry e : index.values()) {
            Entry c = new Entry();
            c.conv = e.conv; c.title = e.title; c.group = e.group; c.unreadChats = e.unreadChats;
            c.unviewedSnaps = e.unviewedSnaps; c.mentioned = e.mentioned; c.viewed = e.viewed; c.updatedAt = e.updatedAt;
            out.add(c);
        }
        return out;
    }

    public static List<Entry> filter(List<Entry> src, String mode) {
        List<Entry> out = new ArrayList<>();
        if (src == null) return out;
        String m = mode == null ? "all" : mode;
        for (Entry e : src) {
            if (!isUnread(e)) continue;
            if ("direct".equals(m) && e.group) continue;
            if ("group".equals(m) && !e.group) continue;
            if ("mention".equals(m) && !e.mentioned) continue;
            out.add(e);
        }
        Collections.sort(out, new Comparator<Entry>() {
            @Override public int compare(Entry a, Entry b) {
                boolean ma = a.mentioned, mb = b.mentioned;
                if (ma != mb) return ma ? -1 : 1;
                return Long.compare(b.updatedAt, a.updatedAt);
            }
        });
        return out;
    }

    public static String badgeText(Entry e) {
        if (e == null) return "";
        StringBuilder sb = new StringBuilder();
        if (e.unreadChats > 0) sb.append(e.unreadChats).append(e.unreadChats == 1 ? " chat" : " chats");
        if (e.unviewedSnaps > 0) {
            if (sb.length() > 0) sb.append(" \u00b7 ");
            sb.append(e.unviewedSnaps).append(e.unviewedSnaps == 1 ? " snap" : " snaps");
        }
        if (e.mentioned) {
            if (sb.length() > 0) sb.append(" \u00b7 ");
            sb.append("mentioned");
        }
        if (sb.length() == 0 && !e.viewed) sb.append("unread");
        if (sb.length() == 0) sb.append("read");
        return sb.toString();
    }

    public static void showInbox(final Activity a) {
        if (a == null) return;
        final List<Entry> all = entries();
        final String[] mode = {"all"};
        final Context c = a;
        LinearLayout box = BC.vertical(c);
        box.setPadding(BC.dp(c, 18f), BC.dp(c, 8f), BC.dp(c, 18f), BC.dp(c, 8f));
        TextView hint = BC.text(c, "Read state is unchanged. Opening this inbox does not open Snaps or mark messages read.", 11.5f, BC.dim());
        box.addView(hint);
        LinearLayout chips = BC.horizontal(c);
        chips.setPadding(0, BC.dp(c, 8f), 0, BC.dp(c, 6f));
        final LinearLayout chipRow = chips;
        final TextView status = BC.text(c, "", 11.5f, BC.dim());
        final LinearLayout list = BC.vertical(c);
        final ScrollView scroll = new ScrollView(c);
        scroll.addView(list, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        final Runnable rebuild = new Runnable() {
            @Override public void run() {
                try {
                    chipRow.removeAllViews();
                    String[][] modes = {{"all", "All"}, {"direct", "Direct"}, {"group", "Groups"}, {"mention", "Mentions"}};
                    for (final String[] m : modes) {
                        TextView chip = BC.text(c, m[1], 12f, mode[0].equals(m[0]) ? BC.onAccent(c) : BC.text(), true);
                        chip.setGravity(android.view.Gravity.CENTER);
                        chip.setPadding(BC.dp(c, 12f), BC.dp(c, 7f), BC.dp(c, 12f), BC.dp(c, 7f));
                        chip.setBackground(BC.round(mode[0].equals(m[0]) ? BC.accent(c) : BC.card(), BC.dpf(c, 14f), BC.stroke(), BC.dpf(c, 1f)));
                        chip.setClickable(true);
                        final String key = m[0];
                        chip.setOnClickListener(v -> { mode[0] = key; run(); });
                        chipRow.addView(chip, BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, BC.dp(c, 6f), 0));
                    }
                    List<Entry> shown = filter(all, mode[0]);
                    list.removeAllViews();
                    int unreadTotal = filter(all, "all").size();
                    status.setText(unreadTotal + Loc.t(" unread/mentioned recorded \u00b7 showing ") + shown.size() + Loc.t(" (") + mode[0] + Loc.t(")"));
                    if (all.isEmpty()) {
                        list.addView(BC.text(c, "No chat rows recorded yet. Open Snapchat's Chat feed once so ChapChap can read the visible row badges, then reopen this inbox.", 12.5f, BC.dim()));
                    } else if (shown.isEmpty()) {
                        list.addView(BC.text(c, "No unread or mentioned conversations in this filter.", 12.5f, BC.dim()));
                    } else {
                        for (Entry e : shown) {
                            LinearLayout row = BC.vertical(c);
                            row.setPadding(BC.dp(c, 10f), BC.dp(c, 8f), BC.dp(c, 10f), BC.dp(c, 8f));
                            row.setBackground(BC.round(BC.card(), BC.dpf(c, 12f), BC.stroke(), BC.dpf(c, 1f)));
                            TextView title = BC.text(c, e.title + (e.group ? "  [group]" : ""), 14f, BC.text(), true);
                            title.setSingleLine(true);
                            title.setEllipsize(android.text.TextUtils.TruncateAt.END);
                            row.addView(title);
                            TextView meta = BC.text(c, (e.group ? "Group" : "Direct") + " \u00b7 " + badgeText(e), 11.5f, e.mentioned ? BC.accent(c) : BC.dim(), e.mentioned);
                            meta.setPadding(0, BC.dp(c, 3f), 0, 0);
                            row.addView(meta);
                            list.addView(row, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 6f)));
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        };
        rebuild.run();
        box.addView(chipRow);
        box.addView(status);
        box.addView(scroll, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 380f)));
        new AlertDialog.Builder(c, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Unread & mentions inbox"))
                .setView(box)
                .setPositiveButton(Loc.t("Close"), null)
                .show();
    }

    private static synchronized void resetCacheForTest() {
        index.clear();
        loaded = false;
    }

    public static String runSelfTest(Context c) {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        String old = Prefs.getString(Prefs.BC_FEED_INBOX, null);
        String oldConv = "";
        try {
            Parsed direct = parseFeedRow("FeedEntryDisplayInfo{mViewed=false,mConversationType=ONEONONE,mFeedItem=FeedItem{mSnap=null,mChat=ChatItem{mState=NONE,mQuotedMessageType=null,mUnreadChatCount=3},mCall=null,mConversation=null}}");
            Parsed group = parseFeedRow("FeedEntryDisplayInfo{mViewed=false,mConversationType=USERCREATEDGROUP,mFeedItem=FeedItem{mSnap=SnapItem{mState=NONE,mUnviewedSnapCount=2},mChat=ChatItem{mState=MENTIONED,mQuotedMessageType=null,mUnreadChatCount=1},mCall=null,mConversation=null}}");
            boolean parseOk = direct.unreadChats == 3 && direct.unviewedSnaps == 0 && !direct.mentioned
                    && !direct.group && !direct.viewed
                    && group.unreadChats == 1 && group.unviewedSnaps == 2 && group.mentioned && group.group;
            sb.append((parseOk ? "PASS " : "FAIL ") + "inbox_parse_unread_mention_group_counts\n");
            if (parseOk) pass++; else fail++;

            Entry e1 = new Entry(); e1.conv = "c1"; e1.title = "Alice"; e1.unreadChats = 2; e1.updatedAt = 10;
            Entry e2 = new Entry(); e2.conv = "c2"; e2.title = "Team"; e2.group = true; e2.mentioned = true; e2.unreadChats = 1; e2.updatedAt = 20;
            Entry e3 = new Entry(); e3.conv = "c3"; e3.title = "Read chat"; e3.viewed = true; e3.updatedAt = 30;
            List<Entry> sample = new ArrayList<>();
            sample.add(e1); sample.add(e2); sample.add(e3);
            boolean filterOk = filter(sample, "all").size() == 2 && filter(sample, "direct").size() == 1
                    && filter(sample, "group").size() == 1 && filter(sample, "mention").size() == 1
                    && filter(sample, "all").get(0).conv.equals("c2");
            sb.append((filterOk ? "PASS " : "FAIL ") + "inbox_filters_direct_group_mentions\n");
            if (filterOk) pass++; else fail++;

            boolean badges = badgeText(e1).equals("2 chats") && badgeText(e2).contains("1 chat")
                    && badgeText(e2).contains("mentioned") && badgeText(e3).equals("read");
            sb.append((badges ? "PASS " : "FAIL ") + "inbox_badge_text\n");
            if (badges) pass++; else fail++;

            Prefs.setString(Prefs.BC_FEED_INBOX, "[]");
            resetCacheForTest();
            record("FeedEntryDisplayInfo{mViewed=false,mConversationType=ONEONONE,mFeedItem=FeedItem{mSnap=null,mChat=ChatItem{mState=NONE,mUnreadChatCount=4},mCall=null,mConversation=null}}",
                    "0123456789abcdef0123456789abcdef", "Test Friend");
            List<Entry> stored = entries();
            boolean persistOk = stored.size() == 1 && stored.get(0).title.equals("Test Friend")
                    && stored.get(0).unreadChats == 4 && filter(stored, "all").size() == 1;
            sb.append((persistOk ? "PASS " : "FAIL ") + "inbox_record_persist_bounded\n");
            if (persistOk) pass++; else fail++;
        } catch (Throwable e) {
            sb.append("FAIL inbox_selftest_exception_" + e.getClass().getSimpleName() + "\n");
            fail++;
        } finally {
            try {
                if (old == null) Prefs.remove(Prefs.BC_FEED_INBOX);
                else Prefs.setString(Prefs.BC_FEED_INBOX, old);
                resetCacheForTest();
            } catch (Throwable ignored) {
            }
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }
}
