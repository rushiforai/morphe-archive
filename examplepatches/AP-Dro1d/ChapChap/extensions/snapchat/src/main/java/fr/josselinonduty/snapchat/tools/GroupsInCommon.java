package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.view.ViewGroup;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import fr.josselinonduty.snapchat.ui.BC;

/**
 * BC34 groups in common: only groups already visible to the active user (learned from Chat feed
 * rows via ChatFeedIndex). Prunes groups no longer present without exposing private membership.
 */
public final class GroupsInCommon {
    private GroupsInCommon() {}

    public static List<ChatFeedIndex.Entry> visibleGroups(List<ChatFeedIndex.Entry> source) {
        List<ChatFeedIndex.Entry> out = new ArrayList<>();
        if (source == null) return out;
        for (ChatFeedIndex.Entry e : source) {
            if (e != null && e.group && e.title != null && !e.title.trim().isEmpty()) out.add(e);
        }
        return out;
    }

    public static List<ChatFeedIndex.Entry> pruneLeftGroups(List<ChatFeedIndex.Entry> source, Set<String> currentlyVisibleConvs) {
        List<ChatFeedIndex.Entry> out = new ArrayList<>();
        if (source == null) return out;
        Set<String> visible = currentlyVisibleConvs == null ? new HashSet<String>() : currentlyVisibleConvs;
        for (ChatFeedIndex.Entry e : source) {
            if (e != null && e.group && visible.contains(e.conv)) out.add(e);
        }
        return out;
    }

    public static String summary(List<ChatFeedIndex.Entry> groups) {
        int n = groups == null ? 0 : groups.size();
        return n + (n == 1 ? " visible group" : " visible groups") + " \u00b7 private membership not exposed";
    }

    public static void showDialog(final Activity a) {
        if (a == null) return;
        LinearLayout box = BC.vertical(a);
        box.setPadding(BC.dp(a, 18f), BC.dp(a, 8f), BC.dp(a, 18f), BC.dp(a, 8f));
        List<ChatFeedIndex.Entry> groups = visibleGroups(ChatFeedIndex.entries());
        box.addView(BC.text(a, summary(groups), 12f, BC.dim()));
        ScrollView scroll = new ScrollView(a);
        LinearLayout list = BC.vertical(a);
        if (groups.isEmpty()) {
            list.addView(BC.text(a, "No group chats learned yet. Open Snapchat's Chat feed so group rows are recorded, then reopen.", 12.5f, BC.dim()));
        } else {
            for (ChatFeedIndex.Entry e : groups) {
                LinearLayout row = BC.vertical(a);
                row.setPadding(BC.dp(a, 10f), BC.dp(a, 8f), BC.dp(a, 10f), BC.dp(a, 8f));
                row.setBackground(BC.round(BC.card(), BC.dpf(a, 12f), BC.stroke(), BC.dpf(a, 1f)));
                row.addView(BC.text(a, e.title + "  [group]", 14f, BC.text(), true));
                row.addView(BC.text(a, "Visible to active user \u00b7 " + e.unreadChats + " unread", 11f, BC.dim()));
                list.addView(row, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(a, 5f)));
            }
        }
        scroll.addView(list, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        box.addView(scroll, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(a, 380f)));
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Groups in common"))
                .setView(box)
                .setPositiveButton(Loc.t("Close"), null)
                .show();
    }

    public static String runSelfTest() {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        try {
            ChatFeedIndex.Entry g1 = entry("g1", "Group One", true);
            ChatFeedIndex.Entry g2 = entry("g2", "Group Two", true);
            ChatFeedIndex.Entry d1 = entry("d1", "Direct Friend", false);
            List<ChatFeedIndex.Entry> source = new ArrayList<>();
            source.add(g1); source.add(d1); source.add(g2);
            List<ChatFeedIndex.Entry> groups = visibleGroups(source);
            boolean onlyGroups = groups.size() == 2 && groups.get(0).conv.equals("g1") && groups.get(1).conv.equals("g2");
            sb.append((onlyGroups ? "PASS " : "FAIL ") + "groups_only_visible_group_rows\n");
            if (onlyGroups) pass++; else fail++;

            Set<String> visible = new HashSet<>();
            visible.add("g2");
            List<ChatFeedIndex.Entry> pruned = pruneLeftGroups(source, visible);
            boolean pruneOk = pruned.size() == 1 && pruned.get(0).conv.equals("g2");
            sb.append((pruneOk ? "PASS " : "FAIL ") + "groups_pruned_after_leaving\n");
            if (pruneOk) pass++; else fail++;

            boolean none = visibleGroups(new ArrayList<ChatFeedIndex.Entry>()).isEmpty()
                    && summary(groups).contains("2 visible groups") && summary(groups).contains("membership not exposed");
            sb.append((none ? "PASS " : "FAIL ") + "groups_empty_and_summary\n");
            if (none) pass++; else fail++;
        } catch (Throwable e) {
            sb.append("FAIL groups_selftest_exception_" + e.getClass().getSimpleName() + "\n");
            fail++;
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }

    private static ChatFeedIndex.Entry entry(String conv, String title, boolean group) {
        ChatFeedIndex.Entry e = new ChatFeedIndex.Entry();
        e.conv = conv; e.title = title; e.group = group;
        return e;
    }
}
