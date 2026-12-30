package app.southstar21.extension.shared.community;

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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.regex.Pattern;

/** Bug reports and suggestions: sent to the Community server, which turns them into GitHub issues. */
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
        String id, app, title, patch, url, fixedIn;
        Kind kind = Kind.BUG;
        State state = State.CHECKING;
        int issue;
        long created, updated, published, closed;
        List<Reply> replies = new ArrayList<>();

        /** From the server, or from what's kept on the phone: a report from before suggestions is a bug from Instagram. */
        static Report from(Map<String, ?> o) {
            Report r = new Report();
            r.id = Json.text(o, "id");
            r.app = Json.text(o, "app").isEmpty() ? "instagram" : Json.text(o, "app");
            r.kind = Kind.of(Json.text(o, "kind"));
            r.title = Json.text(o, "title");
            r.patch = Json.text(o, "patch");
            r.url = Json.text(o, "url");
            r.fixedIn = Json.text(o, "fixedIn");
            r.issue = Json.number(o, "issue");
            r.created = millis(Json.text(o, "created"));
            r.updated = millis(Json.text(o, "updated"));
            r.published = millis(Json.text(o, "published"));
            r.closed = millis(Json.text(o, "closed"));
            r.state = state(Json.text(o, "state"), r.issue);
            // Only ever opened in the browser, so only links to an issue on GitHub. Not only this
            // repo's: a test server makes its issues somewhere else.
            if (!githubLink(r.url)) r.url = r.issue > 0 ? REPO + "/issues/" + r.issue : "";
            for (Object one : Json.list(o.get("replies"))) {
                if (!(one instanceof Map)) continue;
                Map<String, Object> reply = Json.map(one);
                r.replies.add(new Reply(Json.text(reply, "author"), Json.text(reply, "body"),
                        Json.yes(reply, "owner"), millis(Json.text(reply, "created"))));
            }
            return r;
        }
    }

    /** What the form collected. Lists may be empty, never null; a switched-off part is null. */
    static final class Draft {
        Kind kind = Kind.BUG;
        /** What a suggestion says in {@code steps} is why; its {@code patch} may be null. */
        String patch, title, what, steps;
        /** A suggestion sends only the app's version and the patches' of it. */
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
                Map<String, Object> body = body(draft);
                requireTaken(draft.kind);
                JSONObject data = (JSONObject) Json.json(body);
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
                Report report = Report.from(Json.map(Json.plain(Api.upload("/api/community/bugs", data, files, true,
                        sending))));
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
        if (!Api.installHeaderRead()) path += (path.contains("?") ? "&" : "?") + "install=" + Api.q(install);
        return Json.plain(Api.call(method, path, null, true, install));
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
        Map<String, Object> o = Json.map(own("GET", "/api/community/bugs" + ofThisApp(null)));
        if (Json.yes(o, "installHeader")) Api.markInstallHeaderRead();
        return reports(o.get("items"));
    }

    static List<Report> reports(Object items) {
        List<Report> list = new ArrayList<>();
        for (Object item : Json.list(items)) if (item instanceof Map) list.add(Report.from(Json.map(item)));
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
                Report report = Report.from(Json.map(own("GET", "/api/community/bugs/" + Api.q(id))));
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
            String path = "/api/community/bugs/known?app=" + Api.q(CommunityApp.get().id());
            if (patchOrNull != null && !patchOrNull.isEmpty()) path += "&patch=" + Api.q(patchOrNull);
            Map<String, Object> o = Json.map(Json.plain(Api.call("GET", path, null, false)));
            String url = Json.text(o, "url");
            if (githubLink(url)) {
                synchronized (knownUrls) {
                    knownUrls.put(patchOrNull == null ? "" : patchOrNull, url);
                }
            }
            return new int[]{Json.number(o, "open")};
        }, callback);
    }

    /** An open issue on GitHub, as the Open issues list shows it. Public there already. */
    static final class OpenIssue {
        int number, comments;
        Kind kind = Kind.BUG;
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

    /** The app's open bugs and suggestions on GitHub, newest first. */
    static void open(Api.Callback<OpenList> callback) {
        run(() -> openNow(null), callback);
    }

    private static OpenList openNow(Kind kind) throws Api.Failure {
        Map<String, Object> o = Json.map(Json.plain(Api.call("GET", "/api/community/bugs/open" + ofThisApp(kind), null, false)));
        takes = Takes.from(o);
        // A server from before the other apps answers with Instagram's issues whatever it's asked for.
        if (!takes.app(CommunityApp.get().id())) throw new Api.Failure(404, notYet(Kind.BUG));
        return openList(o);
    }

    /** "?app=reddit&kind=all": both kinds, or one. A server from before suggestions leaves both unread. */
    private static String ofThisApp(Kind kind) {
        return "?app=" + Api.q(CommunityApp.get().id()) + "&kind=" + (kind == null ? "all" : kind.id);
    }

    static OpenList openList(Map<String, Object> o) {
        OpenList list = new OpenList();
        list.total = Json.number(o, "total");
        String url = Json.text(o, "url");
        list.url = githubLink(url) ? url : openUrl();
        for (Object item : Json.list(o.get("items"))) {
            if (!(item instanceof Map)) continue;
            Map<String, Object> it = Json.map(item);
            OpenIssue issue = new OpenIssue();
            issue.number = Json.number(it, "number");
            issue.kind = Kind.of(Json.text(it, "kind"));
            issue.title = Json.text(it, "title");
            String link = Json.text(it, "url");
            issue.url = githubLink(link) ? link : "";
            issue.comments = Json.number(it, "comments");
            issue.fromApp = Json.yes(it, "fromApp");
            issue.created = millis(Json.text(it, "created"));
            issue.updated = millis(Json.text(it, "updated"));
            for (Object label : Json.list(it.get("labels"))) {
                String l = label == null ? "" : String.valueOf(label);
                if (!l.isEmpty()) issue.labels.add(l);
            }
            list.items.add(issue);
        }
        return list;
    }

    /** The app's open issues on GitHub, both kinds. */
    static String openUrl() {
        String q = "is:issue is:open"; // i18n: skip
        CommunityApp app = CommunityApp.get();
        if (app != null) q += " label:\"" + app.name() + "\"";
        return REPO + "/issues?q=" + Uri.encode(q);
    }

    /** The open bugs on GitHub, for {@code patchOrNull} if given: the server's link, or one made here. */
    static String knownUrl(String patchOrNull) {
        synchronized (knownUrls) {
            String url = knownUrls.get(patchOrNull == null ? "" : patchOrNull);
            if (url != null) return url;
        }
        String q = "is:issue is:open label:bug"; // i18n: skip
        if (patchOrNull != null && !patchOrNull.isEmpty()) q += " label:\"" + patchOrNull + "\"";
        return REPO + "/issues?q=" + Uri.encode(q);
    }

    /** GitHub's own form, for builds without the Community patch and servers that don't take {@code kind} yet. */
    static String newIssueUrl(Kind kind) {
        return REPO + "/issues/new?template=" + kind.form + ".yml";
    }

    // endregion

    // region What the server takes

    /**
     * What the server says it takes. One from before suggestions and the other apps says nothing, and
     * would file a suggestion as a bug and any app's report as Instagram's: it only gets Instagram's bugs.
     */
    static final class Takes {
        final List<?> apps, kinds;

        private Takes(List<?> apps, List<?> kinds) {
            this.apps = apps;
            this.kinds = kinds;
        }

        static Takes from(Map<String, ?> answer) {
            return new Takes(Json.list(answer.get("apps")), Json.list(answer.get("kinds")));
        }

        boolean app(String app) {
            return "instagram".equals(app) || apps.contains(app);
        }

        boolean takes(String app, Kind kind) {
            return app(app) && (kind == Kind.BUG || kinds.contains(kind.id) && apps.contains(app));
        }
    }

    /** What the server last said, since the app started. Null until it has. */
    private static volatile Takes takes;

    /** Whether reports of {@code kind} can be sent: null while the server hasn't said. */
    static Boolean taken(Kind kind) {
        String app = CommunityApp.get().id();
        if (kind == Kind.BUG && "instagram".equals(app)) return true;
        Takes now = takes;
        return now == null ? null : now.takes(app, kind);
    }

    /** Asks the server whether it takes {@code kind}. Off the main thread: refuses, with the reason, unless it says so. */
    private static void requireTaken(Kind kind) throws Api.Failure {
        if (!Boolean.TRUE.equals(taken(kind))) askTaken();
        if (!Boolean.TRUE.equals(taken(kind))) throw new Api.Failure(404, notYet(kind));
    }

    private static void askTaken() throws Api.Failure {
        takes = Takes.from(Json.map(Json.plain(Api.call("GET", "/api/community/bugs/open" + ofThisApp(null), null, false))));
    }

    /** Answers whether the server takes {@code kind}, or why it couldn't be asked. */
    static void check(Kind kind, Api.Callback<Boolean> callback) {
        run(() -> {
            askTaken();
            return Boolean.TRUE.equals(taken(kind));
        }, callback);
    }

    static String notYet(Kind kind) {
        return kind == Kind.BUG ? "The server doesn't take bug reports yet. Check back after the next update."
                : "The server doesn't take suggestions yet. Check back after the next update.";
    }

    // endregion

    // region The report as sent

    /** A title has to say something: "Button" doesn't. The server asks for the same. */
    static final int TITLE_MIN_WORDS = 3, TITLE_MIN_CHARS = 12;
    static final String TITLE_TOO_VAGUE =
            "Say what goes wrong and where, in at least 3 words, like “Tab bar covers the keyboard”.";

    static final String SUGGESTION_TOO_VAGUE =
            "Say what you'd like, in at least 3 words, like “Swipe between the tabs”.";

    private static final Pattern BUG_PREFIX = Pattern.compile("^(?i)(bug\\s*:\\s*)+");
    /** On a suggestion "bug:" goes too, as on the server. */
    private static final Pattern ANY_PREFIX = Pattern.compile("^(?i)((feat|bug)\\s*:\\s*)+");

    /**
     * The title without a "bug:" typed at its start: the server starts every issue title with it,
     * as GitHub's issue form does, and the app never shows it. Only "bug" with a colon goes, so
     * "Bug when I open Reels" stays as written.
     */
    static String plainTitle(String title) {
        return plainTitle(Kind.BUG, title);
    }

    static String plainTitle(Kind kind, String title) {
        return (kind == Kind.BUG ? BUG_PREFIX : ANY_PREFIX).matcher(trim(title).replaceAll("\\s+", " ")).replaceFirst("");
    }

    /** At least 3 words (runs with a letter or digit, so "-" or "!!" don't count) and 12 characters. */
    static boolean titleSaysEnough(String title) {
        return titleSaysEnough(Kind.BUG, title);
    }

    static boolean titleSaysEnough(Kind kind, String title) {
        String t = plainTitle(kind, title);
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

    /**
     * The "data" part, checked against the server's limits so it can say what's wrong before sending. A
     * suggestion carries what was typed, the patch, and which versions it's about: whatever else the
     * draft holds stays here.
     */
    static Map<String, Object> body(Draft d) throws Api.Failure {
        boolean bug = d.kind == Kind.BUG;
        String patch = trim(d.patch), title = plainTitle(d.kind, d.title), what = trim(d.what), steps = trim(d.steps);
        if (bug && patch.isEmpty()) throw new Api.Failure(0, "Choose the patch it's about.");
        if (title.length() > 120) throw new Api.Failure(0, "Make the title shorter: 120 characters at most.");
        if (!titleSaysEnough(d.kind, title)) throw new Api.Failure(0, bug ? TITLE_TOO_VAGUE : SUGGESTION_TOO_VAGUE);
        if (what.length() < 10) {
            throw new Api.Failure(0, bug ? "Say a little more about what happened." : "Say a little more about what it should do.");
        }
        if (what.length() > 4000 || steps.length() > 4000) {
            throw new Api.Failure(0, "That's a lot of text. Keep each part under 4000 characters.");
        }
        Map<String, Object> o = new LinkedHashMap<>();
        o.put("install", Api.install());
        o.put("app", CommunityApp.get().id());
        o.put("kind", d.kind.id);
        if (bug || !patch.isEmpty()) o.put("patch", patch.length() > 60 ? patch.substring(0, 60) : patch);
        o.put("title", title);
        o.put("what", what);
        o.put("steps", steps);
        Api.Account me = Api.account();
        // Only a GitHub sign-in has a name GitHub can mention; the server checks again.
        o.put("mention", d.mention && me != null && "github".equals(me.provider));
        Map<String, Object> phone = null;
        if (d.phone != null) {
            phone = new LinkedHashMap<>();
            phone.put("app", clip(d.phone.app));
            phone.put("patches", clip(d.phone.patches));
            if (bug) {
                phone.put("model", clip(d.phone.model));
                phone.put("android", clip(d.phone.android));
            }
        }
        o.put("phone", phone);
        if (!bug) return o;
        o.put("settings", d.settings != null ? rows(d.settings, false) : null);
        List<Object> patches = null;
        if (d.patches != null) {
            patches = new ArrayList<>();
            for (int i = 0; i < d.patches.size() && i < MAX_ROWS; i++) patches.add(clip(d.patches.get(i)));
        }
        o.put("patches", patches);
        List<Object> others = new ArrayList<>();
        for (int i = 0; d.others != null && i < d.others.size() && i < MAX_ROWS; i++) {
            Diagnostics.OtherSet set = d.others.get(i);
            Map<String, Object> one = new LinkedHashMap<>();
            one.put("name", set.name);
            one.put("sent", set.sent);
            one.put("settings", set.sent ? rows(set.settings, true) : new ArrayList<>());
            others.add(one);
        }
        o.put("others", others);
        List<Object> stopped = null;
        if (d.stopped != null) {
            stopped = new ArrayList<>();
            for (int i = 0; i < d.stopped.size() && i < MAX_STOPPED; i++) {
                Diagnostics.Stopped st = d.stopped.get(i);
                List<Object> frames = new ArrayList<>();
                for (String frame : st.frames) frames.add(clip(frame, MAX_FRAME));
                Map<String, Object> one = new LinkedHashMap<>();
                one.put("feature", clip(st.feature));
                one.put("patch", clip(st.patch));
                one.put("error", clip(st.error, MAX_ERROR));
                one.put("frames", frames);
                one.put("last", st.lastSession);
                stopped.add(one);
            }
        }
        o.put("stopped", stopped);
        return o;
    }

    /** Rows of {title, value}; with {@code clash}, a third: whether it's a known clash. */
    private static List<Object> rows(List<String[]> rows, boolean clash) {
        List<Object> out = new ArrayList<>();
        for (int i = 0; rows != null && i < rows.size() && out.size() < MAX_ROWS; i++) {
            String[] row = rows.get(i);
            if (row == null || row.length < 2) continue;
            List<Object> r = new ArrayList<>();
            r.add(clip(row[0]));
            r.add(clip(row[1]));
            if (clash) r.add(row.length > 2 && "clash".equals(row[2]));
            out.add(r);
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

    private static SharedPreferences kept() {
        CommunityApp app = CommunityApp.get();
        return app != null ? app.state() : null;
    }

    /** Forgets the reports kept here: the install's id changed, or the account went. */
    static synchronized void forget() {
        cache = new ArrayList<>();
        SharedPreferences p = kept();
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
            List<Object> items = new ArrayList<>();
            for (Report r : list) items.add(toStore(r));
            SharedPreferences p = kept();
            if (p != null) p.edit().putString(KEY_CACHE, Json.json(items).toString()).apply();
        } catch (JSONException ignored) {
            // Kept in memory only.
        }
    }

    private static List<Report> restore() {
        List<Report> list = new ArrayList<>();
        SharedPreferences p = kept();
        String json = p != null ? p.getString(KEY_CACHE, null) : null;
        if (json == null) return list;
        try {
            list.addAll(reports(Json.plain(new JSONArray(json))));
        } catch (JSONException ignored) {
            // Nothing kept.
        }
        return list;
    }

    static Map<String, Object> toStore(Report r) {
        List<Object> replies = new ArrayList<>();
        for (Reply reply : r.replies) {
            Map<String, Object> one = new LinkedHashMap<>();
            one.put("author", reply.author);
            one.put("body", reply.body);
            one.put("owner", reply.owner);
            one.put("created", iso(reply.created));
            replies.add(one);
        }
        Map<String, Object> o = new LinkedHashMap<>();
        o.put("id", r.id);
        o.put("app", r.app);
        o.put("kind", r.kind.id);
        o.put("title", r.title);
        o.put("patch", r.patch);
        o.put("state", r.state.name().toLowerCase(Locale.US));
        o.put("issue", r.issue);
        o.put("url", r.url);
        o.put("fixedIn", r.fixedIn);
        o.put("created", iso(r.created));
        o.put("updated", iso(r.updated));
        o.put("published", iso(r.published));
        o.put("closed", iso(r.closed));
        o.put("replies", replies);
        return o;
    }

    private static String iso(long millis) {
        if (millis <= 0) return "";
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        f.setTimeZone(TimeZone.getTimeZone("UTC"));
        return f.format(new java.util.Date(millis));
    }

    // endregion
}
