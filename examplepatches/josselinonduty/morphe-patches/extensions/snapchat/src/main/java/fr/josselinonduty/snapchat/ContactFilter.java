package fr.josselinonduty.snapchat;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Removes accounts from the app's contact lists (new chat, send to, search, groups...) at the
 * source: the SQL queries that read the Friend table are rewritten so the account is never
 * returned, instead of being hidden once displayed.
 *
 * <p>Adding an account: a mask constant, its row in {@link #accounts()}, and a Kotlin patch that
 * calls {@link #enable(int)} (see {@code removeContactPatch}).
 */
public final class ContactFilter {
    private ContactFilter() {}

    public static final int MY_AI = 1;
    public static final int TEAM_SNAPCHAT = 2;

    // Accounts removed by the patches present in the build.
    private static volatile int enabled;

    // "FROM Friend", "FROM FriendWithUsername", "FROM Feed" (the Chat list's conversations) and
    // their "AS alias". Joins are left alone: they feed the stories and must keep working.
    private static final Pattern SOURCE = Pattern.compile(
        "(?i)\\bFROM\\s+(FriendWithUsername|Friend|Feed)\\b(?:\\s+AS\\s+(\\w+))?");

    // Lookups of one known account ("WHERE userId = ?"): never filtered, so opening a profile
    // or a conversation by id still resolves.
    private static final Pattern LOOKUP = Pattern.compile(
        "(?i)\\b(?:userId|username|_id|key)\\s*=\\s*\\?");

    public static void enable(int mask) {
        enabled |= mask;
    }

    /** Called with every SQL query before it runs. Returns it unchanged when nothing applies. */
    public static String rewrite(String sql) {
        if (sql == null || enabled == 0 || (sql.indexOf("Friend") < 0 && sql.indexOf("Feed") < 0)) return sql;
        List<String[]> removed = removedAccounts();
        if (removed.isEmpty() || LOOKUP.matcher(sql).find()) return sql;

        String usernames = quoted(removed, 1);
        String userIds = quoted(removed, 2);

        Matcher source = SOURCE.matcher(sql);
        StringBuffer out = new StringBuffer(sql.length() + 96);
        boolean changed = false;
        while (source.find()) {
            String table = source.group(1);
            String alias = source.group(2) != null ? source.group(2) : table;
            // COALESCE: a NULL username or userId must stay in the list.
            String account = "COALESCE(username, '') NOT IN (" + usernames + ")"
                + " AND COALESCE(userId, '') NOT IN (" + userIds + ")";
            // A conversation is removed with its account (NULL friendRowId: group, kept).
            String where = table.equalsIgnoreCase("Feed")
                ? "friendRowId IS NULL OR friendRowId IN (SELECT _id FROM Friend WHERE " + account + ")"
                : account;
            source.appendReplacement(out, Matcher.quoteReplacement(
                "FROM (SELECT * FROM " + table + " WHERE " + where + ") AS " + alias));
            changed = true;
        }
        if (!changed) return sql;
        source.appendTail(out);
        return out.toString();
    }

    private static List<String[]> removedAccounts() {
        List<String[]> removed = new ArrayList<>(2);
        for (Object[] account : accounts()) {
            if ((enabled & (int) account[0]) != 0 && Features.isOn((String) account[1])) {
                removed.add(new String[] {null, (String) account[2], (String) account[3]});
            }
        }
        return removed;
    }

    private static String quoted(List<String[]> accounts, int column) {
        StringBuilder out = new StringBuilder();
        for (String[] account : accounts) {
            if (out.length() > 0) out.append(',');
            out.append('\'').append(account[column]).append('\'');
        }
        return out.toString();
    }

    /** {mask, feature key, Friend.username, Friend.userId}: both are matched. */
    private static Object[][] accounts() {
        return new Object[][] {
            {MY_AI, Features.MY_AI, "myai", "b42f1f70-5a8b-4c53-8c25-34e7ec9e6781"},
            {TEAM_SNAPCHAT, Features.TEAM_SNAPCHAT, "teamsnapchat",
                "84ee8839-3911-492d-8b94-72dd80f3713a"},
        };
    }
}
