package app.southstar21.extension.instagram.community;

import android.content.SharedPreferences;
import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.regex.Pattern;

import app.southstar21.extension.instagram.settings.Settings;

/** Bug reports: sent to the Community server, which turns them into GitHub issues. */
final class Bugs {
    static final int MAX_SHOTS = 4;
    static final long MAX_SHOT_BYTES = 10L * 1024 * 1024;

    static final String REPO = "https://github.com/southstar21dev/southstar21-patches";
    /** A repo's issue, or its issues list with a search: what the server's links may be. */
    private static final java.util.regex.Pattern GITHUB_ISSUES =
            java.util.regex.Pattern.compile("https://github\\.com/[\\w.-]+/[\\w.-]+/issues(/\\d+|\\?[^\\s]*)?");

    /** Whether the server's link is one to open: an issue, or issues, on GitHub. */
    static boolean githubLink(String url) {
        return url != null && GITHUB_ISSUES.matcher(url).matches();
    }

    /** The last list from the server, as it came, so Your reports shows something offline. */
    private static final String KEY_CACHE = "community_bugs_cache";
    /** The server's limits, kept here too so nothing is cut off there. */
    private static final int MAX_ROWS = 80, MAX_VALUE = 120;
    /** What stopped working: at most this many features, each error and frame this long, as the server takes them. */
    private static final int MAX_STOPPED = 12, MAX_ERROR = 200, MAX_FRAME = 200;

    private static List<Report> cache;
    /** The "Known issues" links the server gave, by patch ("" for none). */
    private static final Map<String, String> knownUrls = new HashMap<>();

    private Bugs() {
    }

    enum State { CHECKING, OPEN, FIXED, CLOSED, REJECTED }

    static final class Reply {
        final String author, body;
        final boolean owner;
        final long created;

        Reply(String author, String body, boolean owner, long created) {
            this.author = author;
            this.body = body;
            this.owner = owner;
            this.created = created;
        }
    }

    static final class Report {
        String id, title, patch, url, fixedIn;
        State state = State.CHECKING;
        int issue;
        long created, updated, published, closed;
        List<Reply> replies = new ArrayList<>();

        static Report from(JSONObject o) {
            Report r = new Report();
            r.id = o.optString("id");
            r.title = o.optString("title");
            r.patch = o.optString("patch");
            r.url = o.optString("url");
            r.fixedIn = o.optString("fixedIn");
            r.issue = o.optInt("issue");
            r.created = millis(o.optString("created"));
            r.updated = millis(o.optString("updated"));
            r.published = millis(o.optString("published"));
            r.closed = millis(o.optString("closed"));
            r.state = state(o.optString("state"), r.issue);
            // Only ever opened in the browser, so only links to an issue on GitHub. Not only this
            // repo's: a test server makes its issues somewhere else.
            if (!githubLink(r.url)) r.url = r.issue > 0 ? REPO + "/issues/" + r.issue : "";
            JSONArray replies = o.optJSONArray("replies");
            for (int i = 0; replies != null && i < replies.length(); i++) {
                JSONObject reply = replies.optJSONObject(i);
                if (reply == null) continue;
                r.replies.add(new Reply(reply.optString("author"), reply.optString("body"),
                        reply.optBoolean("owner"), millis(reply.optString("created"))));
            }
            return r;
        }
    }

    /** What the form collected. Lists may be empty, never null; a switched-off part is null. */
    static final class Draft {
        String patch, title, what, steps;
        Diagnostics.Phone phone;
        List<String[]> settings;
        List<String> patches;
        List<Diagnostics.OtherSet> others = new ArrayList<>();
        /** What stopped working; null when it isn't sent. */
        List<Diagnostics.Stopped> stopped;
        boolean mention;
        List<Attachments.Shot> shots = new ArrayList<>();
    }

    // region Calls

    private static final String OFFLINE = "Can't reach the server. Check your connection.";

    /** Whether a call failed for want of a connection ({@code error} is what it said), so loading again could help. */
    static boolean offline(String error) {
        return OFFLINE.equals(error);
    }

    /** A call in the background, its failures worded for bug reports rather than themes. */
    private static <T> void run(Api.Work<T> work, Api.Callback<T> callback) {
        Api.async(() -> {
            try {
                return work.run();
            } catch (Api.Failure f) {
                throw reworded(f);
            }
        }, callback);
    }

    private static Api.Failure reworded(Api.Failure f) {
        String said = f.getMessage() != null ? f.getMessage() : "";
        if (f.status == 0 && said.startsWith("Can't reach")) {
            return new Api.Failure(0, OFFLINE);
        }
        // The server answers bug report calls with 404 only when it doesn't take reports yet;
        // a report that's gone is worded where that can happen.
        if (f.status == 404 && said.contains("isn't in Community")) {
            return new Api.Failure(404, "The server doesn't take bug reports yet. Check back after the next update.");
        }
        return f;
    }

    /**
     * Sends a report with its screenshots. Answers the report as the server keeps it. The send can
     * be cancelled until the server has all of it.
     */
    static Api.Sending send(Draft draft, Api.Callback<Report> callback) {
        Api.Sending sending = new Api.Sending();
        // Up to 40 MB on a slow connection: never in the way of the other calls.
        Api.asyncLong(() -> {
            try {
                JSONObject data = json(draft);
                List<Api.FilePart> files = new ArrayList<>();
                List<Attachments.Shot> shots = draft.shots != null ? draft.shots : Collections.emptyList();
                for (int i = 0; i < shots.size() && i < MAX_SHOTS; i++) {
                    Attachments.Shot shot = shots.get(i);
                    if (shot.bytes > MAX_SHOT_BYTES) {
                        throw new Api.Failure(0, "A screenshot is too big to send. Remove it and pick a smaller one.");
                    }
                    // Never the file's own name: it could say more than the picture does.
                    String ext = "image/png".equals(shot.mime) ? "png" : "image/webp".equals(shot.mime) ? "webp" : "jpg";
                    files.add(new Api.FilePart("shot", "screenshot-" + (i + 1) + "." + ext, shot.mime, shot.uri));
                }
                Report report = Report.from((JSONObject) Api.upload("/api/community/bugs", data, files, true,
                        sending));
                Attachments.forget(shots);
                synchronized (Bugs.class) {
                    List<Report> list = cached();
                    list.add(0, report);
                    remember(list);
                }
                return report;
            } catch (Api.Failure f) {
                throw reworded(f);
            }
        }, callback);
        return sending;
    }

    /**
     * A path for the install's own reports. Its id goes in {@link Api#INSTALL_HEADER}, never in
     * the URL, once the server has said it reads it there; until then in the query too, as before.
     */
    private static Object own(String method, String path) throws Api.Failure {
        String install = Api.install();
        if (!Api.installHeaderRead()) path += "?install=" + Api.q(install);
        return Api.call(method, path, null, true, install);
    }

    /** Your reports, newest first: this install's, and your account's if you're signed in. */
    static void mine(Api.Callback<List<Report>> callback) {
        run(() -> {
            List<Report> list = listNow();
            remember(list);
            return list;
        }, callback);
    }

    private static List<Report> listNow() throws Api.Failure {
        JSONObject o = (JSONObject) own("GET", "/api/community/bugs");
        if (o != null && o.optBoolean("installHeader")) Api.markInstallHeaderRead();
        JSONArray items = o != null ? o.optJSONArray("items") : null;
        List<Report> list = new ArrayList<>();
        for (int i = 0; items != null && i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item != null) list.add(Report.from(item));
        }
        return list;
    }

    /** The last list {@link #mine} got, or the one kept from before; empty if there's none. */
    static synchronized List<Report> cached() {
        if (cache == null) cache = restore();
        return new ArrayList<>(cache);
    }

    static void get(String id, Api.Callback<Report> callback) {
        run(() -> {
            try {
                Report report = Report.from((JSONObject) own("GET", "/api/community/bugs/" + Api.q(id)));
                synchronized (Bugs.class) {
                    List<Report> list = cached();
                    for (int i = 0; i < list.size(); i++) if (id.equals(list.get(i).id)) list.set(i, report);
                    remember(list);
                }
                return report;
            } catch (Api.Failure f) {
                if (f.status != 404) throw f;
                drop(id);
                throw new Api.Failure(404, "That report isn't there any more.");
            }
        }, callback);
    }

    /** Deletes a report: it leaves the server, and its issue on GitHub says it was removed. */
    static void delete(String id, Api.Callback<Boolean> callback) {
        run(() -> {
            deleteNow(id);
            return true;
        }, callback);
    }

    private static void deleteNow(String id) throws Api.Failure {
        try {
            own("DELETE", "/api/community/bugs/" + Api.q(id));
        } catch (Api.Failure f) {
            // Already gone is what was asked for.
            if (f.status != 404) throw f;
        }
        drop(id);
    }

    /**
     * Deletes every report this phone can list (this install's, and the account's), there and
     * then: off the main thread only. A server that doesn't take reports has none to delete.
     */
    static void deleteAllNow() throws Api.Failure {
        List<Report> list;
        try {
            list = listNow();
        } catch (Api.Failure f) {
            if (f.status == 404) return;
            throw reworded(f);
        }
        try {
            for (Report r : list) if (r.id != null && !r.id.isEmpty()) deleteNow(r.id);
        } catch (Api.Failure f) {
            throw reworded(f);
        }
    }

    /** How many bugs are open on GitHub for {@code patchOrNull} (all of them for null): {open}. */
    static void known(String patchOrNull, Api.Callback<int[]> callback) {
        run(() -> {
            String path = "/api/community/bugs/known";
            if (patchOrNull != null && !patchOrNull.isEmpty()) path += "?patch=" + Api.q(patchOrNull);
            JSONObject o = (JSONObject) Api.call("GET", path, null, false);
            String url = o != null ? o.optString("url") : "";
            if (githubLink(url)) {
                synchronized (knownUrls) {
                    knownUrls.put(patchOrNull == null ? "" : patchOrNull, url);
                }
            }
            return new int[]{o != null ? o.optInt("open") : 0};
        }, callback);
    }

    /** An open bug on GitHub, as the Open issues list shows it. Public there already. */
    static final class OpenIssue {
        int number, comments;
        String title, url;
        List<String> labels = new ArrayList<>();
        boolean fromApp;
        long created, updated;
    }

    /** The open bugs: how many there are, the newest of them, and where to see them all. */
    static final class OpenList {
        int total;
        String url;
        List<OpenIssue> items = new ArrayList<>();
    }

    /** The open bugs on GitHub (with {@code patchOrNull}'s label if given), newest first. */
    static void open(String patchOrNull, Api.Callback<OpenList> callback) {
        run(() -> {
            String path = "/api/community/bugs/open";
            if (patchOrNull != null && !patchOrNull.isEmpty()) path += "?patch=" + Api.q(patchOrNull);
            JSONObject o = (JSONObject) Api.call("GET", path, null, false);
            OpenList list = new OpenList();
            if (o == null) return list;
            list.total = o.optInt("total");
            String url = o.optString("url");
            list.url = githubLink(url) ? url : knownUrl(patchOrNull);
            JSONArray items = o.optJSONArray("items");
            for (int i = 0; items != null && i < items.length(); i++) {
                JSONObject it = items.optJSONObject(i);
                if (it == null) continue;
                OpenIssue issue = new OpenIssue();
                issue.number = it.optInt("number");
                issue.title = it.optString("title");
                String link = it.optString("url");
                issue.url = githubLink(link) ? link : "";
                issue.comments = it.optInt("comments");
                issue.fromApp = it.optBoolean("fromApp");
                issue.created = millis(it.optString("created"));
                issue.updated = millis(it.optString("updated"));
                JSONArray labels = it.optJSONArray("labels");
                for (int j = 0; labels != null && j < labels.length(); j++) {
                    String l = labels.optString(j);
                    if (!l.isEmpty()) issue.labels.add(l);
                }
                list.items.add(issue);
            }
            return list;
        }, callback);
    }

    /** The open bugs on GitHub, for {@code patchOrNull} if given: the server's link, or one made here. */
    static String knownUrl(String patchOrNull) {
        synchronized (knownUrls) {
            String url = knownUrls.get(patchOrNull == null ? "" : patchOrNull);
            if (url != null) return url;
        }
        String q = "is:issue is:open label:bug";
        if (patchOrNull != null && !patchOrNull.isEmpty()) q += " label:\"" + patchOrNull + "\"";
        return REPO + "/issues?q=" + Uri.encode(q);
    }

    /** GitHub's own bug form, for builds without the Community patch. */
    static String newIssueUrl() {
        return REPO + "/issues/new?template=bug_report.yml";
    }

    // endregion

    // region The report as sent

    /** A title has to say something: "Button" doesn't. The server asks for the same. */
    static final int TITLE_MIN_WORDS = 3, TITLE_MIN_CHARS = 12;
    static final String TITLE_TOO_VAGUE =
            "Say what goes wrong and where, in at least 3 words, like “Tab bar covers the keyboard”.";

    private static final Pattern BUG_PREFIX = Pattern.compile("^(?i)(bug\\s*:\\s*)+");

    /**
     * The title without a "bug:" typed at its start: the server starts every issue title with it,
     * as GitHub's issue form does, and the app never shows it. Only "bug" with a colon goes, so
     * "Bug when I open Reels" stays as written.
     */
    static String plainTitle(String title) {
        return BUG_PREFIX.matcher(trim(title).replaceAll("\\s+", " ")).replaceFirst("");
    }

    /** At least 3 words (runs with a letter or digit, so "-" or "!!" don't count) and 12 characters. */
    static boolean titleSaysEnough(String title) {
        String t = plainTitle(title);
        if (t.length() < TITLE_MIN_CHARS) return false;
        int words = 0;
        for (String w : t.split("\\s+")) {
            for (int i = 0; i < w.length(); ) {
                int c = w.codePointAt(i);
                if (Character.isLetterOrDigit(c)) {
                    words++;
                    break;
                }
                i += Character.charCount(c);
            }
        }
        return words >= TITLE_MIN_WORDS;
    }

    /** The "data" part, checked against the server's limits so it can say what's wrong before sending. */
    static JSONObject json(Draft d) throws JSONException, Api.Failure {
        String patch = trim(d.patch), title = plainTitle(d.title), what = trim(d.what), steps = trim(d.steps);
        if (patch.isEmpty()) throw new Api.Failure(0, "Choose the patch it's about.");
        if (title.length() > 120) throw new Api.Failure(0, "Make the title shorter: 120 characters at most.");
        if (!titleSaysEnough(title)) throw new Api.Failure(0, TITLE_TOO_VAGUE);
        if (what.length() < 10) throw new Api.Failure(0, "Say a little more about what happened.");
        if (what.length() > 4000 || steps.length() > 4000) {
            throw new Api.Failure(0, "That's a lot of text. Keep each part under 4000 characters.");
        }
        JSONObject o = new JSONObject()
                .put("install", Api.install())
                .put("patch", patch.length() > 60 ? patch.substring(0, 60) : patch)
                .put("title", title)
                .put("what", what)
                .put("steps", steps);
        if (d.phone != null) {
            o.put("phone", new JSONObject().put("app", clip(d.phone.app)).put("patches", clip(d.phone.patches))
                    .put("model", clip(d.phone.model)).put("android", clip(d.phone.android)));
        } else {
            o.put("phone", JSONObject.NULL);
        }
        o.put("settings", d.settings != null ? rows(d.settings, false) : JSONObject.NULL);
        if (d.patches != null) {
            JSONArray patches = new JSONArray();
            for (int i = 0; i < d.patches.size() && i < MAX_ROWS; i++) patches.put(clip(d.patches.get(i)));
            o.put("patches", patches);
        } else {
            o.put("patches", JSONObject.NULL);
        }
        JSONArray others = new JSONArray();
        for (int i = 0; d.others != null && i < d.others.size() && i < MAX_ROWS; i++) {
            Diagnostics.OtherSet set = d.others.get(i);
            others.put(new JSONObject().put("name", set.name).put("sent", set.sent)
                    .put("settings", set.sent ? rows(set.settings, true) : new JSONArray()));
        }
        o.put("others", others);
        if (d.stopped != null) {
            JSONArray stopped = new JSONArray();
            for (int i = 0; i < d.stopped.size() && i < MAX_STOPPED; i++) {
                Diagnostics.Stopped st = d.stopped.get(i);
                JSONArray frames = new JSONArray();
                for (String frame : st.frames) frames.put(clip(frame, MAX_FRAME));
                stopped.put(new JSONObject().put("feature", clip(st.feature)).put("patch", clip(st.patch))
                        .put("error", clip(st.error, MAX_ERROR)).put("frames", frames)
                        .put("last", st.lastSession));
            }
            o.put("stopped", stopped);
        } else {
            o.put("stopped", JSONObject.NULL);
        }
        Api.Account me = Api.account();
        // Only a GitHub sign-in has a name GitHub can mention; the server checks again.
        o.put("mention", d.mention && me != null && "github".equals(me.provider));
        return o;
    }

    /** Rows of {title, value}; with {@code clash}, a third: whether it's a known clash. */
    private static JSONArray rows(List<String[]> rows, boolean clash) {
        JSONArray out = new JSONArray();
        for (int i = 0; rows != null && i < rows.size() && out.length() < MAX_ROWS; i++) {
            String[] row = rows.get(i);
            if (row == null || row.length < 2) continue;
            JSONArray r = new JSONArray().put(clip(row[0])).put(clip(row[1]));
            if (clash) r.put(row.length > 2 && "clash".equals(row[2]));
            out.put(r);
        }
        return out;
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }

    private static String clip(String s) {
        return clip(s, MAX_VALUE);
    }

    private static String clip(String s, int max) {
        s = trim(s);
        return s.length() > max ? s.substring(0, max) : s;
    }

    // endregion

    // region Reading

    private static State state(String s, int issue) {
        switch (s == null ? "" : s) {
            case "open":
                return State.OPEN;
            case "fixed":
                return State.FIXED;
            case "closed":
                return State.CLOSED;
            case "rejected":
                return State.REJECTED;
            case "checking":
            case "approved":
                // Approved is the moment before it goes out on GitHub.
                return State.CHECKING;
            default:
                return issue > 0 ? State.OPEN : State.CHECKING;
        }
    }

    /** "2026-12-06T14:02:00Z", or PocketBase's "2026-12-06 14:02:00.123Z", in milliseconds; 0 if empty. */
    static long millis(String s) {
        if (s == null) return 0;
        s = s.trim().replace(' ', 'T');
        if (s.isEmpty()) return 0;
        s = s.replaceFirst("\\.\\d+", "");
        if (s.endsWith("Z")) s = s.substring(0, s.length() - 1) + "+0000";
        else if (s.matches(".*[+-]\\d\\d:\\d\\d$")) s = s.substring(0, s.length() - 3) + s.substring(s.length() - 2);
        else if (!s.matches(".*[+-]\\d{4}$")) s += "+0000";
        for (String pattern : new String[]{"yyyy-MM-dd'T'HH:mm:ssZ", "yyyy-MM-dd'T'HH:mmZ"}) {
            try {
                SimpleDateFormat f = new SimpleDateFormat(pattern, Locale.US);
                f.setTimeZone(TimeZone.getTimeZone("UTC"));
                java.util.Date d = f.parse(s);
                if (d != null) return d.getTime();
            } catch (ParseException ignored) {
                // The next pattern.
            }
        }
        return 0;
    }

    // endregion

    // region Kept on the phone

    /** Forgets the reports kept here: the install's id changed, or the account went. */
    static synchronized void forget() {
        cache = new ArrayList<>();
        SharedPreferences p = Settings.stateOrNull();
        if (p != null) p.edit().remove(KEY_CACHE).apply();
    }

    private static synchronized void drop(String id) {
        List<Report> list = cached();
        for (int i = list.size() - 1; i >= 0; i--) if (id.equals(list.get(i).id)) list.remove(i);
        remember(list);
    }

    /** Keeps {@code list} in memory and on the phone. */
    private static void remember(List<Report> list) {
        synchronized (Bugs.class) {
            cache = new ArrayList<>(list);
        }
        try {
            JSONArray items = new JSONArray();
            for (Report r : list) items.put(toJson(r));
            SharedPreferences p = Settings.stateOrNull();
            if (p != null) p.edit().putString(KEY_CACHE, items.toString()).apply();
        } catch (JSONException ignored) {
            // Kept in memory only.
        }
    }

    private static List<Report> restore() {
        List<Report> list = new ArrayList<>();
        SharedPreferences p = Settings.stateOrNull();
        String json = p != null ? p.getString(KEY_CACHE, null) : null;
        if (json == null) return list;
        try {
            JSONArray items = new JSONArray(json);
            for (int i = 0; i < items.length(); i++) {
                JSONObject item = items.optJSONObject(i);
                if (item != null) list.add(Report.from(item));
            }
        } catch (JSONException ignored) {
            // Nothing kept.
        }
        return list;
    }

    private static JSONObject toJson(Report r) throws JSONException {
        JSONArray replies = new JSONArray();
        for (Reply reply : r.replies) {
            replies.put(new JSONObject().put("author", reply.author).put("body", reply.body)
                    .put("owner", reply.owner).put("created", iso(reply.created)));
        }
        return new JSONObject().put("id", r.id).put("title", r.title).put("patch", r.patch)
                .put("state", r.state.name().toLowerCase(Locale.US)).put("issue", r.issue).put("url", r.url)
                .put("fixedIn", r.fixedIn).put("created", iso(r.created)).put("updated", iso(r.updated))
                .put("published", iso(r.published)).put("closed", iso(r.closed)).put("replies", replies);
    }

    private static String iso(long millis) {
        if (millis <= 0) return "";
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        f.setTimeZone(TimeZone.getTimeZone("UTC"));
        return f.format(new java.util.Date(millis));
    }

    // endregion
}
