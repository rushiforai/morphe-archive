package app.southstar21.extension.instagram;

import app.southstar21.extension.shared.Background;
import android.app.ActivityManager;
import android.app.ApplicationExitInfo;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Process;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.southstar21.extension.instagram.menu.Changelog;
import app.southstar21.extension.instagram.settings.BooleanSetting;

/**
 * Instagram's crashes, so a report can say what happened even when the crash took the menu with
 * it. Two kinds are caught, neither needing root or a computer:
 * <ul>
 *   <li>A Java crash: an uncaught exception, which a handler of ours sees first, writes down, and
 *       hands on to Instagram's own handler as before.</li>
 *   <li>A native crash (a SIGSEGV in the runtime, say): Android keeps how each process of an app
 *       ended, and an app may read its own ({@link ApplicationExitInfo}, Android 11 and newer).
 *       From Android 12 a native crash comes with its tombstone (see {@link Tombstone}).</li>
 * </ul>
 * Each crash is kept as a {@link Health.Failure} named {@link #FEATURE}, under the patch its stack
 * points at, so the menu, Copy details and a bug report treat it as they treat a part that stopped.
 * The last {@link #MAX_KEPT} are kept, in the app's own preferences. Nothing leaves the phone
 * unless a report is sent. Nothing here throws.
 */
public final class Crashes {
    private static final String PREFS = "southstar21_crashes";
    private static final String KEY_LIST = "list", KEY_PENDING = "pending", KEY_SEEN = "seen_exit",
            KEY_CONTEXT = "context";
    /** Sessions whose context is kept, newest first: the one that crashed is among them. */
    private static final int CONTEXTS_KEPT = 3;
    /** The name a crash has where a stopped part's feature goes. */
    public static final String FEATURE = "Instagram closed";
    /** Instagram's own frames kept from where it crashed, before only ours. */
    static final int FIRST_FRAMES = 4;
    static final int MAX_FRAMES = 14;
    static final int MAX_KEPT = 20;
    /** The full log kept for a crash, for its page in Crash logs: at most this long. */
    static final int MAX_TRACE = 24_000;
    /** A native crash's frames written into its log. */
    static final int MAX_TRACE_FRAMES = 80;
    static final int MAX_MESSAGE = 160;
    /** A crash shows in the banner and goes with a report for this long after it happened. */
    public static final long RECENT_MS = 24L * 60 * 60 * 1000;
    /** Not one of ours, or no frame of ours in it. */
    public static final String UNKNOWN_PATCH_TITLE = "Unknown patch";

    public static final BooleanSetting OFFER = new BooleanSetting("crash_report_offer",
            "Offer a report after a crash", "A banner the next time Instagram opens, to report what happened.",
            false, true);

    private static volatile Context app;
    private static boolean launched;
    /** What this session's crash would want said besides its stack (see {@link #setContext}). */
    private static volatile String context;

    private Crashes() {
    }

    // region Catching them

    /**
     * Puts our handler in front of the one that's there, once, as early as possible. Instagram may
     * set a handler of its own later; {@link #onLaunch} looks again. Never throws.
     */
    public static void install(Context context) {
        try {
            if (context == null) return;
            if (app == null) app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            Thread.UncaughtExceptionHandler current = Thread.getDefaultUncaughtExceptionHandler();
            if (current instanceof Handler) return;
            Thread.setDefaultUncaughtExceptionHandler(new Handler(current));
        } catch (Throwable t) {
            Log.e(InstagramHooks.TAG, "Crash handler not installed", t);
        }
    }

    /** Writes the crash down, then lets the handler before it do what it always did. */
    private static final class Handler implements Thread.UncaughtExceptionHandler {
        private final Thread.UncaughtExceptionHandler next;

        Handler(Thread.UncaughtExceptionHandler next) {
            this.next = next;
        }

        @Override
        public void uncaughtException(Thread thread, Throwable e) {
            try {
                Context c = app;
                if (c != null) {
                    JSONObject crash = toJson(fromThrowable(e, versionCode(c), System.currentTimeMillis()));
                    crash.put("pid", Process.myPid());
                    if (context != null) crash.put("context", context);
                    details(crash, c, "Java crash", thread != null ? thread.getName() : null, javaTrace(e));
                    // At once: the process is about to go.
                    prefs(c).edit().putString(KEY_PENDING, crash.toString()).commit();
                }
            } catch (Throwable ignored) {
                // Never in the way of the crash itself.
            } finally {
                if (next != null) {
                    next.uncaughtException(thread, e);
                } else {
                    Process.killProcess(Process.myPid());
                    System.exit(10);
                }
            }
        }
    }

    // endregion

    // region At launch

    /**
     * Once per process, off the main thread: takes the crash our handler wrote, and those Android
     * kept since the last look (only from the time this Instagram was installed on), keeps them,
     * and hands the new ones to {@code onNew} on the main thread. Never throws.
     */
    public static void onLaunch(Context context, java.util.function.Consumer<List<Health.Failure>> onNew) {
        synchronized (Crashes.class) {
            if (launched) return;
            launched = true;
        }
        install(context);
        Context c = app;
        if (c == null) return;
        Background.run(() -> {
            try {
                List<Health.Failure> found = collect(c);
                if (!found.isEmpty() && onNew != null) Background.post(() -> onNew.accept(found));
            } catch (Throwable t) {
                Log.e(InstagramHooks.TAG, "Crash check failed", t);
            }
        });
    }

    private static synchronized List<Health.Failure> collect(Context c) throws JSONException {
        SharedPreferences prefs = prefs(c);
        long build = versionCode(c);
        List<JSONObject> found = new ArrayList<>();
        JSONObject pending = null;
        String stored = prefs.getString(KEY_PENDING, null);
        if (stored != null) {
            try {
                pending = new JSONObject(stored);
            } catch (JSONException ignored) {
                // Cut off as the process went: Android's record of it is still read below.
            }
        }
        long seen = prefs.getLong(KEY_SEEN, -1);
        if (seen < 0) seen = installedAt(c);
        long newest = seen;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            ActivityManager am = (ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE);
            List<ApplicationExitInfo> exits = am != null
                    ? am.getHistoricalProcessExitReasons(c.getPackageName(), 0, 10) : Collections.emptyList();
            for (ApplicationExitInfo exit : exits) {
                newest = Math.max(newest, exit.getTimestamp());
                if (exit.getTimestamp() <= seen || !c.getPackageName().equals(exit.getProcessName())) continue;
                int reason = exit.getReason();
                if (reason != ApplicationExitInfo.REASON_CRASH && reason != ApplicationExitInfo.REASON_CRASH_NATIVE) {
                    continue;
                }
                // Our handler saw it: its stack says more than Android's record.
                if (pending != null && pending.optInt("pid", -1) == exit.getPid()) {
                    found.add(pending);
                    pending = null;
                    continue;
                }
                if (reason == ApplicationExitInfo.REASON_CRASH_NATIVE) {
                    Tombstone tomb = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ? tombstone(exit) : null;
                    JSONObject crash = toJson(fromTombstone(tomb, build, exit.getTimestamp()));
                    details(crash, c, "Native crash", tomb != null ? tomb.thread : null, nativeTrace(tomb, exit.getDescription()));
                    String ctx = contextOf(prefs, exit.getPid());
                    if (ctx != null) crash.put("context", ctx);
                    found.add(crash);
                } else {
                    // Before our handler was in place: Android only says that it crashed.
                    JSONObject crash = toJson(failure(UNKNOWN_PATCH_TITLE, "Java crash", null, null, new ArrayList<>(),
                            build, exit.getTimestamp()));
                    details(crash, c, "Java crash", null, exit.getDescription() != null
                            ? "Android's record: " + exit.getDescription() : "Android only kept that it crashed.");
                    String ctx = contextOf(prefs, exit.getPid());
                    if (ctx != null) crash.put("context", ctx);
                    found.add(crash);
                }
            }
        }
        // A crash our handler wrote that Android didn't list (Android 10, or the list moved on).
        if (pending != null && pending.optLong("time") > seen) found.add(pending);
        List<JSONObject> kept = new ArrayList<>(found);
        for (JSONObject o : readList(prefs)) {
            if (kept.size() >= MAX_KEPT) break;
            kept.add(o);
        }
        JSONArray list = new JSONArray();
        for (JSONObject o : kept) list.put(o);
        prefs.edit().putString(KEY_LIST, list.toString()).putLong(KEY_SEEN, newest).remove(KEY_PENDING).apply();
        List<Health.Failure> out = new ArrayList<>();
        for (JSONObject o : found) {
            Health.Failure f = fromJson(o);
            if (f != null) out.add(f);
        }
        return out;
    }

    /**
     * What a crash in this session should say besides its stack: which glass parts are drawing,
     * say, since a crash in Android's renderer has no frame of ours in it. A short line of our own
     * words, nothing from Instagram. Kept per process, so the next launch finds it for a native
     * crash. Never throws.
     */
    public static void setContext(String text) {
        context = text;
        Context c = app;
        if (c == null) return;
        Background.run(() -> {
            try {
                synchronized (Crashes.class) {
                    // The newest, whichever of these writes runs last.
                    String latest = context;
                    if (latest == null) return;
                    SharedPreferences prefs = prefs(c);
                    JSONArray old = contexts(prefs);
                    JSONArray kept = new JSONArray().put(new JSONObject().put("pid", Process.myPid()).put("text", latest));
                    for (int i = 0; i < old.length() && kept.length() < CONTEXTS_KEPT; i++) {
                        JSONObject o = old.optJSONObject(i);
                        if (o != null && o.optInt("pid", -1) != Process.myPid()) kept.put(o);
                    }
                    prefs.edit().putString(KEY_CONTEXT, kept.toString()).apply();
                }
            } catch (Throwable ignored) {
                // A report without it, then.
            }
        });
    }

    private static JSONArray contexts(SharedPreferences prefs) {
        try {
            String s = prefs.getString(KEY_CONTEXT, null);
            return s == null ? new JSONArray() : new JSONArray(s);
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    /** The context the process {@code pid} wrote, or null. */
    private static String contextOf(SharedPreferences prefs, int pid) {
        JSONArray all = contexts(prefs);
        for (int i = 0; i < all.length(); i++) {
            JSONObject o = all.optJSONObject(i);
            if (o != null && o.optInt("pid", -1) == pid) return o.optString("text", null);
        }
        return null;
    }

    private static Tombstone tombstone(ApplicationExitInfo exit) {
        try {
            return Tombstone.read(exit.getTraceInputStream());
        } catch (Throwable t) {
            return null;
        }
    }

    // endregion

    // region Reading them

    /** The crashes kept, newest first. Empty before Instagram has started once. Never throws. */
    public static List<Health.Failure> all() {
        List<Health.Failure> out = new ArrayList<>();
        try {
            Context c = app;
            if (c == null) return out;
            for (JSONObject o : readList(prefs(c))) {
                Health.Failure f = fromJson(o);
                if (f != null) out.add(f);
            }
        } catch (Throwable ignored) {
            // What was read.
        }
        return out;
    }

    /** One crash as Crash logs shows it: the failure a report sends, and the full log kept on the phone. */
    public static final class Entry {
        public final Health.Failure failure;
        /** "Java crash" or "Native crash". */
        public final String kind;
        /** The whole stack (or every frame of a native crash), as it was; may hold anything. */
        public final String trace;
        public final String thread, instagram, patches, phone;
        public final int android;

        Entry(Health.Failure failure, JSONObject o) {
            this.failure = failure;
            this.kind = o.optString("kind", "Crash");
            this.trace = o.optString("trace", "");
            this.thread = o.isNull("thread") ? null : o.optString("thread", null);
            this.instagram = o.optString("instagram", "");
            this.patches = o.optString("patches", "");
            this.phone = o.optString("phone", "");
            this.android = o.optInt("android");
        }

        /** The whole log, as Copy log copies it. */
        public String text(boolean clock24) {
            StringBuilder b = new StringBuilder("Instagram closed unexpectedly\n");
            b.append("When: ").append(new java.text.SimpleDateFormat(clock24 ? "d MMM yyyy, HH:mm:ss"
                    : "d MMM yyyy, h:mm:ss a", java.util.Locale.ENGLISH).format(new java.util.Date(failure.time))).append('\n');
            b.append("Kind: ").append(kind).append(", ").append(failure.typeLine()).append('\n');
            if (thread != null && !thread.isEmpty()) b.append("Thread: ").append(thread).append('\n');
            b.append("Looks involved: ").append(UNKNOWN_PATCH_TITLE.equals(failure.patch) ? "no patch" : failure.patch)
                    .append('\n');
            if (!instagram.isEmpty() || failure.build > 0) {
                b.append("Instagram: ").append(instagram).append(failure.build > 0 ? " (" + failure.build + ")" : "")
                        .append('\n');
            }
            if (!patches.isEmpty()) b.append("Patches: ").append(patches).append('\n');
            if (android > 0) b.append("Android: API ").append(android).append(phone.isEmpty() ? "" : ", " + phone).append('\n');
            if (failure.context != null) b.append("At the time: ").append(failure.context).append('\n');
            if (failure.message != null) b.append("Message: ").append(failure.message).append('\n');
            b.append('\n').append(trace.isEmpty() ? TextUtilsCompat.join(failure.frames) : trace);
            return b.toString();
        }
    }

    /** Every crash kept, newest first, with its full log. Never throws. */
    public static List<Entry> entries() {
        List<Entry> out = new ArrayList<>();
        try {
            Context c = app;
            if (c == null) return out;
            for (JSONObject o : readList(prefs(c))) {
                Health.Failure f = fromJson(o);
                if (f != null) out.add(new Entry(f, o));
            }
        } catch (Throwable ignored) {
            // What was read.
        }
        return out;
    }

    /** Forgets the crash that happened at {@code time}. */
    public static synchronized void delete(long time) {
        try {
            Context c = app;
            if (c == null) return;
            JSONArray list = new JSONArray();
            for (JSONObject o : readList(prefs(c))) if (o.optLong("time") != time) list.put(o);
            prefs(c).edit().putString(KEY_LIST, list.toString()).apply();
        } catch (Throwable ignored) {
            // Kept, then.
        }
    }

    /** The crashes of the last {@link #RECENT_MS}, newest first: what a bug report sends. */
    public static List<Health.Failure> recent() {
        List<Health.Failure> out = new ArrayList<>();
        long now = System.currentTimeMillis();
        for (Health.Failure f : all()) if (now - f.time < RECENT_MS) out.add(f);
        return out;
    }

    /** Whether {@code f} is a crash rather than a part that stopped. */
    public static boolean isCrash(Health.Failure f) {
        return f != null && FEATURE.equals(f.feature);
    }

    /** Forgets every crash kept. */
    public static void clear() {
        try {
            Context c = app;
            if (c != null) prefs(c).edit().remove(KEY_LIST).apply();
        } catch (Throwable ignored) {
            // Kept, then.
        }
    }

    private static List<JSONObject> readList(SharedPreferences prefs) {
        List<JSONObject> out = new ArrayList<>();
        String s = prefs.getString(KEY_LIST, null);
        if (s == null) return out;
        try {
            JSONArray a = new JSONArray(s);
            for (int i = 0; i < a.length() && out.size() < MAX_KEPT; i++) {
                JSONObject o = a.optJSONObject(i);
                if (o != null) out.add(o);
            }
        } catch (JSONException ignored) {
            // Nothing readable kept.
        }
        return out;
    }

    // endregion

    // region One crash

    /** What a crash's log says besides the stack: its kind, thread, and the versions it happened on. */
    private static void details(JSONObject crash, Context c, String kind, String thread, String trace) throws JSONException {
        crash.put("kind", kind).put("thread", thread).put("android", Build.VERSION.SDK_INT)
                .put("phone", Build.MANUFACTURER + " " + Build.MODEL)
                .put("instagram", versionName(c)).put("patches", patchesVersion());
        if (trace != null) crash.put("trace", trace.length() > MAX_TRACE ? trace.substring(0, MAX_TRACE) + "\n..." : trace);
    }

    /** The exception as Java prints it, causes and all. */
    static String javaTrace(Throwable e) {
        java.io.StringWriter out = new java.io.StringWriter();
        try (java.io.PrintWriter w = new java.io.PrintWriter(out)) {
            e.printStackTrace(w);
        }
        return out.toString().trim();
    }

    /** A native crash's signal, abort message and every frame, numbered as a tombstone numbers them. */
    static String nativeTrace(Tombstone t, String description) {
        if (t == null) {
            return "No crash dump: Android keeps one from Android 12 on."
                    + (description != null ? "\nAndroid's record: " + description : "");
        }
        StringBuilder b = new StringBuilder();
        if (t.signal != null) b.append("Signal ").append(t.signal).append(t.code != null ? ", " + t.code : "").append('\n');
        if (t.abortMessage != null && !t.abortMessage.isEmpty()) b.append("Abort: ").append(t.abortMessage).append('\n');
        b.append("Backtrace:");
        for (int i = 0; i < t.frames.size() && i < MAX_TRACE_FRAMES; i++) {
            b.append(String.format(java.util.Locale.ROOT, "\n  #%02d ", i)).append(t.frames.get(i));
        }
        if (t.frames.size() > MAX_TRACE_FRAMES) b.append("\n  ...");
        return b.toString();
    }

    static Health.Failure fromThrowable(Throwable e, long build, long time) {
        if (e == null) e = new IllegalStateException();
        Throwable root = e;
        for (int i = 0; i < 8 && root.getCause() != null && root.getCause() != root; i++) root = root.getCause();
        // The innermost throwable that went through our code, else where it started.
        Throwable at = root;
        for (Throwable x = e; x != null; x = x.getCause() == x ? null : x.getCause()) {
            for (StackTraceElement el : x.getStackTrace()) {
                if (el.getClassName().startsWith(Health.OURS)) {
                    at = x;
                    break;
                }
            }
            if (x == root) break;
        }
        List<String> frames = new ArrayList<>();
        for (StackTraceElement el : at.getStackTrace()) frames.add(el.toString());
        List<String> kept = keep(frames);
        return failure(patchOf(kept), e.getClass().getSimpleName(), root != e ? root.getClass().getSimpleName() : null,
                firstLine(root.getMessage()), kept, build, time);
    }

    static Health.Failure fromTombstone(Tombstone t, long build, long time) {
        if (t == null) return failure(UNKNOWN_PATCH_TITLE, "Native crash", null, null, new ArrayList<>(), build, time);
        List<String> frames = new ArrayList<>();
        for (Tombstone.Frame f : t.frames) frames.add(f.toString());
        List<String> kept = keep(frames);
        String type = t.signal != null ? t.signal + (t.code != null ? " (" + t.code + ")" : "") : "Native crash";
        return failure(patchOf(kept), type, null, firstLine(t.abortMessage), kept, build, time);
    }

    private static Health.Failure failure(String patch, String type, String cause, String message, List<String> frames,
                                          long build, long time) {
        return failure(patch, type, cause, message, frames, build, time, null);
    }

    private static Health.Failure failure(String patch, String type, String cause, String message, List<String> frames,
                                          long build, long time, String context) {
        return new Health.Failure(patch, FEATURE, type, cause, message, frames, build, time, true, context);
    }

    /** Where it crashed (the first few frames, whoever's), then only ours, a "..." where others were left out. */
    static List<String> keep(List<String> frames) {
        List<String> out = new ArrayList<>();
        boolean skipped = false;
        for (int i = 0; i < frames.size() && out.size() < MAX_FRAMES; i++) {
            String frame = frames.get(i);
            if (i < FIRST_FRAMES || frame.contains(Health.OURS)) {
                if (skipped && out.size() < MAX_FRAMES) out.add("...");
                skipped = false;
                if (out.size() < MAX_FRAMES) out.add(frame);
            } else {
                skipped = true;
            }
        }
        return out;
    }

    private static final Pattern OURS_CLASS =
            Pattern.compile("app\\.southstar21\\.extension\\.instagram\\.([a-z]+)\\.([A-Za-z0-9_$]+)");

    /** The patch the first frame of ours belongs to, by its package (and for the glass, its class). */
    static String patchOf(List<String> frames) {
        for (String frame : frames) {
            Matcher m = OURS_CLASS.matcher(frame);
            if (!m.find()) continue;
            String pkg = m.group(1), cls = m.group(2);
            switch (pkg) {
                case "liquidglass":
                    return cls.matches("(?i).*(Header|Reels|Reel|Sheet|Share|Comment|Chat|Frosted|Seek|Glass(Look|Studio)).*")
                            ? "Liquid Glass" : "Navigation bar";
                case "tabs":
                    return "Navigation bar";
                case "look":
                    return "Look";
                case "navbuttons":
                    return "Navigation buttons";
                case "reels":
                    return "Disable Reels";
                case "ads":
                    return "Hide ads";
                case "consciousgate":
                    return "Conscious gate";
                case "mascot":
                    return "Mascot";
                case "profilepicture":
                    return "View profile picture";
                case "community":
                    return "Community";
                case "menu":
                case "settings":
                case "ui":
                case "compat":
                    return "Settings menu";
                default:
                    break;
            }
        }
        return UNKNOWN_PATCH_TITLE;
    }

    private static String firstLine(String s) {
        if (s == null) return null;
        int nl = s.indexOf('\n');
        String line = (nl >= 0 ? s.substring(0, nl) : s).trim();
        if (line.isEmpty()) return null;
        return line.length() > MAX_MESSAGE ? line.substring(0, MAX_MESSAGE) : line;
    }

    static JSONObject toJson(Health.Failure f) throws JSONException {
        JSONArray frames = new JSONArray();
        for (String frame : f.frames) frames.put(frame);
        return new JSONObject().put("patch", f.patch).put("type", f.type).put("cause", f.cause)
                .put("message", f.message).put("frames", frames).put("build", f.build).put("time", f.time);
    }

    static Health.Failure fromJson(JSONObject o) {
        if (o == null || o.optString("type").isEmpty()) return null;
        List<String> frames = new ArrayList<>();
        JSONArray a = o.optJSONArray("frames");
        for (int i = 0; a != null && i < a.length() && frames.size() < MAX_FRAMES; i++) frames.add(a.optString(i));
        String patch = o.optString("patch");
        String context = o.isNull("context") ? null : o.optString("context", null);
        return failure(patch.isEmpty() ? UNKNOWN_PATCH_TITLE : patch, o.optString("type"),
                o.isNull("cause") ? null : o.optString("cause", null), o.isNull("message") ? null : o.optString("message", null),
                frames, o.optLong("build"), o.optLong("time"), context == null || context.isEmpty() ? null : context);
    }

    // endregion

    /** A log kept without its full stack: the frames that were kept, a line each. */
    private static final class TextUtilsCompat {
        static String join(List<String> lines) {
            StringBuilder b = new StringBuilder();
            for (String l : lines) {
                if (b.length() > 0) b.append('\n');
                b.append("  at ").append(l);
            }
            return b.toString();
        }
    }

    private static String versionName(Context c) {
        try {
            String name = c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionName;
            return name != null ? name : "";
        } catch (Throwable t) {
            return "";
        }
    }

    private static String patchesVersion() {
        try {
            String v = Changelog.installed();
            return v == null ? "" : v.startsWith("v") ? v : "v" + v;
        } catch (Throwable t) {
            return "";
        }
    }

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static long versionCode(Context c) {
        try {
            android.content.pm.PackageInfo info = c.getPackageManager().getPackageInfo(c.getPackageName(), 0);
            return Build.VERSION.SDK_INT >= 28 ? info.getLongVersionCode() : info.versionCode;
        } catch (Throwable t) {
            return 0;
        }
    }

    /** When this Instagram was installed or last updated: crashes before it were another build's. */
    private static long installedAt(Context c) {
        try {
            return c.getPackageManager().getPackageInfo(c.getPackageName(), 0).lastUpdateTime;
        } catch (Throwable t) {
            return System.currentTimeMillis();
        }
    }
}
