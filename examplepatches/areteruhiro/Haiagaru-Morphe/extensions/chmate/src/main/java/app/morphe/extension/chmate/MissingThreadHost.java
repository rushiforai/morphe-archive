package app.morphe.extension.chmate;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.net.URLDecoder;

/** Recover missing native server information using the exact saved board identity. */
final class MissingThreadHost {
    private static final Pattern MISSING = Pattern.compile("^(https?://)null(/test/read\\.cgi/([A-Za-z0-9_]+)/(\\d{9,12})(?:/[^\\s]*)?)$");
    private static final Pattern HOST = Pattern.compile("(?i)[a-z0-9-]+\\.(?:5ch\\.(?:net|io)|bbspink\\.com)");
    private MissingThreadHost() {}

    static String repair(Object info, String value) {
        if (value == null || !value.contains("://null/")) return value;
        Matcher match = MISSING.matcher(value);
        if (!match.matches() || info == null) return value;
        Context context = Haiagaru.applicationContextForExtension();
        if (context == null) return value;
        try {
            String version = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
            if (!version.contains("191") && !version.contains("242")) return value;
            Object board = RefreshTargets.nativeBoard(info, version);
            if (board == null) return value;
            String key = board.toString();
            String host = (String) NativeFields.find(board.getClass(), version.contains("191") ? "a" : "c").get(board);
            if (!valid(host)) {
                try (SQLiteDatabase db = SQLiteDatabase.openDatabase(context.getDatabasePath("roidon.sqlite").getPath(), null, SQLiteDatabase.OPEN_READONLY);
                     Cursor rows = db.rawQuery("SELECT DISTINCT server FROM boards WHERE name=? AND server IS NOT NULL LIMIT 2", new String[]{key})) {
                    if (rows.moveToFirst()) {
                        String candidate = rows.getString(0);
                        if (!rows.moveToNext() && valid(candidate)) host = candidate;
                    }
                }
            }
            if (valid(host)) return match.group(1) + host + match.group(2);
        } catch (Exception unavailable) {
            android.util.Log.w("Haiagaru", "Missing thread server lookup failed", unavailable);
        }
        return value;
    }

    private static boolean valid(String host) { return host != null && HOST.matcher(host).matches(); }

    static String repairClipboard(Context context, String text) {
        if (context == null || text == null || !text.contains("://null/")) return text;
        Matcher url = Pattern.compile("https?://null/test/read\\.cgi/[A-Za-z0-9_]+/\\d{9,12}(?:/[^\\s<>\"')）】]*)?").matcher(text);
        StringBuffer out = new StringBuffer();
        while (url.find()) {
            Matcher match = MISSING.matcher(url.group());
            String replacement = url.group();
            if (match.matches()) {
                try (SQLiteDatabase db = SQLiteDatabase.openDatabase(context.getDatabasePath("roidon.sqlite").getPath(), null, SQLiteDatabase.OPEN_READONLY);
                     Cursor rows = db.rawQuery("SELECT DISTINCT b.name,b.server FROM bookmarks t JOIN boards b ON b.name=t.name WHERE t.created=? AND b.server IS NOT NULL", new String[]{match.group(4)})) {
                    String host = null;
                    while (rows.moveToNext()) {
                        String name = URLDecoder.decode(rows.getString(0), "UTF-8");
                        String path = name.substring(name.lastIndexOf('/') + 1);
                        String candidate = rows.getString(1);
                        if (!path.equals(match.group(3)) || !valid(candidate)) continue;
                        if (host != null && !host.equals(candidate)) { host = null; break; }
                        host = candidate;
                    }
                    if (host != null) replacement = match.group(1) + host + match.group(2);
                } catch (Exception unavailable) {
                    android.util.Log.w("Haiagaru", "Clipboard thread server lookup failed", unavailable);
                }
            }
            url.appendReplacement(out, Matcher.quoteReplacement(replacement));
        }
        url.appendTail(out);
        return out.toString();
    }
}
