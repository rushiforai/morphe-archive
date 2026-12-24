package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * CC03 recipient change review: diffs acceptable Auto Snap recipients before/after Refresh,
 * isolates group chats from direct chats and flags duplicate display names. The dialog requires
 * an explicit Accept or Cancel choice; callers keep the previous pool on Cancel.
 */
public final class RecipientReview {
    private RecipientReview() {}

    public static final class Party {
        public String key = "";
        public String name = "";
        public boolean group;
    }

    public static final class Diff {
        public final List<Party> added = new ArrayList<>();
        public final List<Party> removed = new ArrayList<>();
        public final List<Party> unchanged = new ArrayList<>();
        public final List<Party> after = new ArrayList<>();
        public final List<Party> groups = new ArrayList<>();
        public final List<String> duplicateNames = new ArrayList<>();
    }

    public static List<Party> toParties(List<AutoStreak.Target> targets) {
        List<Party> out = new ArrayList<>();
        if (targets == null) return out;
        for (AutoStreak.Target t : targets) {
            if (t == null || t.conv == null) continue;
            Party p = new Party();
            p.key = t.conv;
            p.name = t.title == null ? MessageVault.shortId(t.conv) : t.title;
            p.group = t.isGroup;
            out.add(p);
        }
        return out;
    }

    public static Diff diff(List<Party> before, List<Party> after) {
        Diff d = new Diff();
        Map<String, Party> b = new LinkedHashMap<>();
        if (before != null) for (Party p : before) if (p != null && p.key != null) b.put(p.key, p);
        Map<String, Party> a = new LinkedHashMap<>();
        if (after != null) for (Party p : after) if (p != null && p.key != null) a.put(p.key, p);
        for (Party p : a.values()) {
            d.after.add(p);
            if (p.group) d.groups.add(p);
            if (b.containsKey(p.key)) d.unchanged.add(p);
            else d.added.add(p);
        }
        for (Party p : b.values()) {
            if (!a.containsKey(p.key)) d.removed.add(p);
        }
        Map<String, Integer> nameCounts = new LinkedHashMap<>();
        for (Party p : d.after) {
            String n = p.name == null ? "" : p.name.trim();
            if (n.isEmpty()) continue;
            String lk = n.toLowerCase(Locale.US);
            Integer c = nameCounts.get(lk);
            nameCounts.put(lk, c == null ? 1 : c + 1);
        }
        for (Map.Entry<String, Integer> e : nameCounts.entrySet()) {
            if (e.getValue() > 1) {
                String display = null;
                for (Party p : d.after) {
                    if (p.name != null && p.name.trim().toLowerCase(Locale.US).equals(e.getKey())) { display = p.name.trim(); break; }
                }
                d.duplicateNames.add((display == null ? e.getKey() : display) + " (\u00d7" + e.getValue() + ")");
            }
        }
        Collections.sort(d.added, (x, y) -> String.valueOf(x.name).compareToIgnoreCase(String.valueOf(y.name)));
        Collections.sort(d.removed, (x, y) -> String.valueOf(x.name).compareToIgnoreCase(String.valueOf(y.name)));
        Collections.sort(d.groups, (x, y) -> String.valueOf(x.name).compareToIgnoreCase(String.valueOf(y.name)));
        return d;
    }

    private static List<Party> directOnly(List<Party> in) {
        List<Party> out = new ArrayList<>();
        for (Party p : in) if (p != null && !p.group) out.add(p);
        return out;
    }

    private static void appendList(StringBuilder sb, String label, List<Party> list) {
        if (list == null || list.isEmpty()) {
            sb.append(label).append(": none\n");
            return;
        }
        sb.append(label).append(" (").append(list.size()).append("):\n");
        for (Party p : list) sb.append("  \u2022 ").append(p.name).append(p.group ? " [group]" : "").append("\n");
    }

    public static String describe(Diff d) {
        if (d == null) return "";
        StringBuilder sb = new StringBuilder();
        sb.append("Added ").append(d.added.size()).append(" \u00b7 Removed ").append(d.removed.size())
                .append(" \u00b7 Unchanged ").append(d.unchanged.size()).append(" \u00b7 Groups ").append(d.groups.size()).append("\n\n");
        appendList(sb, "Added (direct)", directOnly(d.added));
        appendList(sb, "Removed (direct)", directOnly(d.removed));
        sb.append("Groups isolated (excluded from direct lists):\n");
        if (d.groups.isEmpty()) {
            sb.append("  none\n");
        } else {
            for (Party p : d.groups) {
                String mark = "\u2022";
                for (Party x : d.added) if (x.key.equals(p.key)) mark = "+";
                for (Party x : d.removed) if (x.key.equals(p.key)) mark = "\u2212";
                sb.append("  ").append(mark).append(" ").append(p.name).append(" [group]\n");
            }
        }
        sb.append("\nDuplicate display names: ");
        if (d.duplicateNames.isEmpty()) {
            sb.append("none\n");
        } else {
            sb.append(String.join(", ", d.duplicateNames)).append("\n");
        }
        return sb.toString();
    }

    public static void show(final Activity a, final Diff d, final Runnable onAccept, final Runnable onCancel) {
        if (a == null) return;
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Recipient change review"))
                .setMessage(describe(d))
                .setPositiveButton(Loc.t("Accept changes"), (dialog, which) -> { if (onAccept != null) onAccept.run(); })
                .setNegativeButton(Loc.t("Cancel (keep previous)"), (dialog, which) -> { if (onCancel != null) onCancel.run(); })
                .setCancelable(false)
                .show();
    }

    public static void showSummary(final Activity a, final List<Party> current) {
        if (a == null) return;
        Diff d = diff(Collections.<Party>emptyList(), current);
        StringBuilder sb = new StringBuilder();
        sb.append("Current run recipients: ").append(d.after.size()).append("\n\n");
        List<Party> direct = directOnly(d.after);
        appendList(sb, "Direct chats", direct);
        sb.append("\nGroups isolated:\n");
        if (d.groups.isEmpty()) sb.append("  none\n");
        else {
            for (Party p : d.groups) sb.append("  \u2022 ").append(p.name).append(" [group]\n");
        }
        sb.append("\nDuplicate display names: ");
        if (d.duplicateNames.isEmpty()) sb.append("none\n");
        else sb.append(String.join(", ", d.duplicateNames)).append("\n");
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Recipient review"))
                .setMessage(sb.toString())
                .setPositiveButton(Loc.t("Close"), null)
                .show();
    }

    public static String runSelfTest(Activity a) {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        try {
            List<Party> before = new ArrayList<>();
            before.add(party("a", "Alice", false));
            before.add(party("b", "Bob", false));
            before.add(party("g1", "Old Group", true));
            before.add(party("g2", "Keep Group", true));
            List<Party> after = new ArrayList<>();
            after.add(party("a", "Alice", false));
            after.add(party("c", "alice", false));
            after.add(party("d", "Charlie", false));
            after.add(party("g2", "Keep Group", true));
            after.add(party("g3", "New Group", true));
            Diff d = diff(before, after);
            boolean diffOk = d.added.size() == 3 && d.removed.size() == 2 && d.unchanged.size() == 2
                    && d.added.contains(partyKey(d.added, "c")) && d.added.contains(partyKey(d.added, "d"))
                    && d.added.contains(partyKey(d.added, "g3")) && d.removed.contains(partyKey(d.removed, "b"))
                    && d.removed.contains(partyKey(d.removed, "g1"));
            sb.append((diffOk ? "PASS " : "FAIL ") + "recipient_diff_added_removed_unchanged\n");
            if (diffOk) pass++; else fail++;

            boolean groupsOk = d.groups.size() == 2 && partyKey(d.groups, "g2") != null && partyKey(d.groups, "g3") != null
                    && partyKey(d.groups, "a") == null;
            sb.append((groupsOk ? "PASS " : "FAIL ") + "groups_isolated\n");
            if (groupsOk) pass++; else fail++;

            boolean dupOk = d.duplicateNames.size() == 1 && d.duplicateNames.get(0).toLowerCase(Locale.US).startsWith("alice")
                    && d.duplicateNames.get(0).contains("2");
            sb.append((dupOk ? "PASS " : "FAIL ") + "duplicate_display_names_flagged\n");
            if (dupOk) pass++; else fail++;

            String text = describe(d);
            boolean textOk = text.contains("Groups isolated") && text.contains("[group]")
                    && text.contains("Duplicate display names") && text.contains("Added (direct)");
            sb.append((textOk ? "PASS " : "FAIL ") + "review_text_sections\n");
            if (textOk) pass++; else fail++;

            // toParties carries the learned group flag from AutoStreak targets.
            AutoStreak.Target t = new AutoStreak.Target();
            t.conv = "g9";
            t.title = "Family";
            t.isGroup = true;
            List<Party> mapped = toParties(Collections.singletonList(t));
            boolean mapOk = mapped.size() == 1 && mapped.get(0).group && "Family".equals(mapped.get(0).name);
            sb.append((mapOk ? "PASS " : "FAIL ") + "group_flag_mapping\n");
            if (mapOk) pass++; else fail++;
        } catch (Throwable e) {
            sb.append("FAIL recipient_review_selftest_exception_" + e.getClass().getSimpleName() + "\n");
            fail++;
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }

    private static Party party(String key, String name, boolean group) {
        Party p = new Party();
        p.key = key;
        p.name = name;
        p.group = group;
        return p;
    }

    private static Party partyKey(List<Party> list, String key) {
        for (Party p : list) if (key.equals(p.key)) return p;
        return null;
    }
}
