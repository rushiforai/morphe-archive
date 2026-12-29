package software.santodan.extension.redditblocked;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.preference.PreferenceCategory;
import android.preference.SwitchPreference;
import android.util.Log;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Comments that look deleted are looked up again on reddit.com without any login: by their id on the public
 * embed page, or, when the server sent them without an id, among the replies on their parent's page. When the
 * author and the text are still there, they were only hidden from this account, so they are filled back in.
 */
@SuppressWarnings("unused")
public final class RedditBlockedComments {
    private static final String TAG = "MorpheBlocked";
    private static final String COMMENT = "com.reddit.domain.model.Comment";
    private static final String RICH_TEXT = "com.reddit.domain.model.RichTextResponse";
    private static final String LABEL = "Blocked you";
    private static final String PREFERENCES = "santodan_blocked_comments";
    /** On by default: selecting the patch is already a choice. */
    private static final String ENABLED = "show_blocked_comments";
    private static final String ON_TAP = "load_blocked_on_tap";
    /** Only ever handled by the app; the reserved .invalid domain cannot be opened by anything else. */
    private static final String BUTTON = "https://morphe.invalid/blocked/";
    private static final String LINK_CLICK = "vt10";
    private static volatile boolean loading;
    private static final int LOOKUP_LIMIT = 20, CACHE_LIMIT = 500;
    private static final long WAIT_SECONDS = 10, MISS_MILLIS = 5 * 60 * 1000;
    private static final ExecutorService NETWORK = Executors.newFixedThreadPool(4, task -> {
        Thread thread = new Thread(task, "morphe-blocked");
        thread.setDaemon(true);
        return thread;
    });
    private static final Map<String, Found> CACHE = new LinkedHashMap<String, Found>(64, .75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Found> eldest) { return size() > CACHE_LIMIT; }
    };
    /** Ids Reddit's mapper made up for comments the server sent without one. They cannot be looked up. */
    private static final Map<String, Boolean> PLACEHOLDERS = new LinkedHashMap<String, Boolean>(64, .75f, false) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) { return size() > CACHE_LIMIT; }
    };

    /** Logged-out view of one comment; {@code author} is null when it is gone there too. */
    private static final class Found {
        final String author, body;
        final long created = System.currentTimeMillis();

        Found(String author, String body) {
            this.author = author;
            this.body = body;
        }
    }
    /** Logged-out replies per parent, so reopening a thread does not load its pages again. */
    private static final Map<String, Page> PAGES = new LinkedHashMap<String, Page>(16, .75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Page> eldest) { return size() > 100; }
    };

    private static final class Page {
        final List<RedditBrowser.Reply> replies;
        final long created = System.currentTimeMillis();

        Page(List<RedditBrowser.Reply> replies) {
            this.replies = replies;
        }
    }
    private RedditBlockedComments() {}

    /** Adds the switch to Morphe's Feed (or Layout) settings. */
    @SuppressWarnings("deprecation")
    public static void addSetting(Object category, Context context) {
        if (!(category instanceof PreferenceCategory) || context == null) return;
        PreferenceCategory section = (PreferenceCategory) category;
        addSwitch(section, context, ENABLED, "Show comments from users who blocked you",
            "Look up deleted-looking comments while logged out.");
        addSwitch(section, context, ON_TAP, "Load hidden comments only when tapped",
            "Threads open faster. A button is shown instead of the hidden comment.");
    }

    @SuppressWarnings("deprecation")
    private static void addSwitch(PreferenceCategory section, Context context, String key, String title, String summary) {
        if (section.findPreference(key) != null) return;
        SwitchPreference preference = new SwitchPreference(context);
        preference.setKey(key);
        preference.setPersistent(false);
        preference.setTitle(title);
        preference.setSummary(summary);
        preference.setChecked(preferences(context).getBoolean(key, true));
        preference.setOnPreferenceChangeListener((ignored, value) -> {
            preferences(context).edit().putBoolean(key, (Boolean) value).apply();
            return true;
        });
        section.addPreference(preference);
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    private static boolean setting(String key) {
        try {
            return preferences(application()).getBoolean(key, true);
        } catch (Throwable error) {
            Log.w(TAG, "Could not read the setting", error);
            return true;
        }
    }

    /** Called with each placeholder Reddit builds for a comment the server sent without an id. */
    public static void placeholder(Object comment) {
        try {
            Object id = get(comment, "kindWithId");
            if (!(id instanceof String)) return;
            synchronized (PLACEHOLDERS) {
                PLACEHOLDERS.put((String) id, true);
            }
        } catch (Throwable error) {
            Log.w(TAG, "Could not read a deleted comment", error);
        }
    }

    public static void reveal(List<?> comments) {
        try {
            if (comments == null || !setting(ENABLED)) return;
            Map<String, List<Object>> hidden = new LinkedHashMap<>();
            Map<String, String> posts = new LinkedHashMap<>();
            List<Object> unnamed = new ArrayList<>();
            Set<Object> known = new HashSet<>();
            for (Object comment : comments) {
                if (comment == null || !COMMENT.equals(comment.getClass().getName())) continue;
                Object id = get(comment, "kindWithId");
                if (!(id instanceof String)) continue;
                synchronized (PLACEHOLDERS) {
                    if (PLACEHOLDERS.containsKey(id)) {
                        unnamed.add(comment);
                        continue;
                    }
                }
                known.add(id);
                Object post = get(comment, "linkKindWithId");
                if (!((String) id).startsWith("t1_") || !(post instanceof String)
                    || !((String) post).startsWith("t3_") || !looksDeleted(comment)) continue;
                posts.put((String) id, ((String) post).substring(3));
                hidden.computeIfAbsent((String) id, key -> new ArrayList<>()).add(comment);
            }
            if (hidden.isEmpty() && unnamed.isEmpty()) return;

            Map<String, Found> found = hidden.isEmpty() ? new LinkedHashMap<>() : lookup(posts);
            int shown = 0;
            for (Map.Entry<String, List<Object>> entry : hidden.entrySet()) {
                Found result = found.get(entry.getKey());
                if (result == null || result.author == null) continue;
                for (Object comment : entry.getValue()) fill(comment, result);
                shown++;
            }
            boolean onTap = setting(ON_TAP);
            StringBuilder details = new StringBuilder("With an ID: " + hidden.size() + ", shown " + shown + "\n");
            int matched = unnamed.isEmpty() ? 0 : revealReplies(unnamed, known, onTap, details);
            Log.i(TAG, (shown + matched) + " of " + (hidden.size() + unnamed.size()) + " hidden shown\n" + details);
        } catch (Throwable error) {
            // Never break the comment list.
            Log.w(TAG, "Could not check deleted comments", error);
        }
    }

    /**
     * Fills in comments that have no id by matching each with a logged-out reply to the same parent posted at
     * the same second. With {@code onTap} nothing is loaded here: comments not looked up before get a button instead.
     * Returns how many were filled.
     */
    private static int revealReplies(List<Object> comments, Set<Object> known, boolean onTap,
                                     StringBuilder details) throws Exception {
        Map<String, String> parents = new LinkedHashMap<>();
        List<Object> matchable = new ArrayList<>();
        Map<String, List<RedditBrowser.Reply>> replies = new LinkedHashMap<>();
        for (Object comment : comments) {
            Object parent = get(comment, "parentKindWithId");
            Object post = get(comment, "linkKindWithId");
            if (!(post instanceof String) || !((String) post).startsWith("t3_")) {
                details.append("skipped, post is ").append(post).append('\n');
                continue;
            }
            if (!(parent instanceof String) || ((String) parent).isEmpty()) parent = post;
            String key = (String) parent;
            if (!key.startsWith("t1_") && !key.startsWith("t3_")) {
                details.append("skipped, parent is ").append(key).append('\n');
                continue;
            }
            synchronized (PLACEHOLDERS) {
                // Its parent is hidden too, so there is no page to look on.
                if (PLACEHOLDERS.containsKey(key)) {
                    details.append("skipped, its parent is hidden too\n");
                    continue;
                }
            }
            matchable.add(comment);
            synchronized (PAGES) {
                Page cached = PAGES.get(key);
                if (cached != null && (onTap || System.currentTimeMillis() - cached.created <= MISS_MILLIS))
                    replies.put(key, cached.replies);
                else parents.put(key, (String) post);
            }
        }
        if (!onTap && !parents.isEmpty()) {
            Map<String, String> notes = new LinkedHashMap<>();
            Map<String, List<RedditBrowser.Reply>> loaded = RedditBrowser.replies(application(), parents, notes);
            for (Map.Entry<String, String> note : notes.entrySet())
                details.append("page ").append(note.getKey()).append(": ").append(note.getValue()).append('\n');
            synchronized (PAGES) {
                for (Map.Entry<String, List<RedditBrowser.Reply>> entry : loaded.entrySet())
                    PAGES.put(entry.getKey(), new Page(entry.getValue()));
            }
            replies.putAll(loaded);
        }

        int shown = 0;
        Set<Object> used = new HashSet<>(known);
        for (Object comment : matchable) {
            Object parent = get(comment, "parentKindWithId");
            if (!(parent instanceof String) || ((String) parent).isEmpty()) parent = get(comment, "linkKindWithId");
            List<RedditBrowser.Reply> candidates = replies.get((String) parent);
            Object created = get(comment, "createdUtc");
            details.append("hidden under ").append(parent).append(" at ").append(created);
            if (!(created instanceof Number)) continue;
            if (candidates == null) {
                if (onTap) addButton(comment, (String) get(comment, "linkKindWithId"), (String) parent,
                    ((Number) created).longValue());
                details.append(onTap ? ": button\n" : ": not checked\n");
                continue;
            }
            long time = ((Number) created).longValue();
            boolean matched = false;
            for (RedditBrowser.Reply reply : candidates) {
                if (used.contains(reply.id) || gone(reply.author) || gone(reply.body)
                    || Math.abs(reply.created - time) > 1) continue;
                used.add(reply.id);
                fill(comment, new Found(reply.author, reply.body));
                shown++;
                matched = true;
                break;
            }
            details.append(matched ? ": shown" : ": no match, " + candidates.size() + " replies at "
                + times(candidates)).append('\n');
        }
        return shown;
    }

    private static String times(List<RedditBrowser.Reply> replies) {
        StringBuilder times = new StringBuilder();
        for (RedditBrowser.Reply reply : replies) times.append(reply.created).append(' ');
        return times.toString().trim();
    }

    private static void addButton(Object comment, String post, String parent, long created) throws Exception {
        String address = BUTTON + post + "/" + parent + "/" + created;
        JSONObject link = new JSONObject().put("e", "link").put("t", "Show hidden comment").put("u", address);
        setText(comment, "[Show hidden comment](" + address + ")", "Show hidden comment",
            new JSONArray().put(new JSONObject().put("e", "par").put("c", new JSONArray().put(link))));
    }

    /**
     * Called before Reddit handles a tap inside a comment. Returns true when it was one of our buttons, which
     * loads that single comment and shows it in a dialog.
     */
    public static boolean open(Object event, Object context) {
        try {
            if (event == null || !LINK_CLICK.equals(event.getClass().getName())) return false;
            Object link = get(event, "a");
            Object address = get(link, "b");
            if (!(address instanceof String) || !((String) address).startsWith(BUTTON)) return false;
            String[] parts = ((String) address).substring(BUTTON.length()).split("/");
            if (parts.length == 3 && context instanceof Context)
                load((Context) context, parts[0], parts[1], Long.parseLong(parts[2]));
            return true;
        } catch (Throwable error) {
            Log.w(TAG, "Could not handle the tap", error);
            return false;
        }
    }

    private static void load(Context context, String post, String parent, long created) throws Exception {
        if (loading) return;
        loading = true;
        Context application = application();
        Handler main = new Handler(Looper.getMainLooper());
        Toast.makeText(context, "Loading hidden comment", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            String title = "Hidden comment", message;
            try {
                Map<String, String> notes = new LinkedHashMap<>();
                Map<String, String> parents = new LinkedHashMap<>();
                parents.put(parent, post);
                List<RedditBrowser.Reply> replies =
                    RedditBrowser.replies(application, parents, notes).get(parent);
                RedditBrowser.Reply match = null;
                if (replies != null) {
                    synchronized (PAGES) {
                        PAGES.put(parent, new Page(replies));
                    }
                    for (RedditBrowser.Reply reply : replies)
                        if (!gone(reply.author) && !gone(reply.body) && Math.abs(reply.created - created) <= 1) {
                            match = reply;
                            break;
                        }
                }
                if (match != null) {
                    title = "u/" + match.author + " (" + LABEL.toLowerCase(Locale.ROOT) + ")";
                    message = match.body + "\n\nRefresh the thread to see it in place.";
                } else if (replies != null) {
                    message = "Not visible when logged out either, so it was really deleted or could not be matched.";
                } else {
                    message = "Could not load it: " + notes.get(parent);
                }
            } catch (Throwable error) {
                Log.w(TAG, "Could not load the hidden comment", error);
                message = "Could not load it: " + error.getMessage();
            }
            loading = false;
            show(main, context, title, message);
        }, "morphe-blocked-tap").start();
    }

    private static void show(Handler main, Context context, String title, String message) {
        main.post(() -> {
            try {
                new AlertDialog.Builder(context).setTitle(title).setMessage(message)
                    .setPositiveButton(android.R.string.ok, null).show();
            } catch (Throwable error) {
                Log.w(TAG, "Could not show the dialog", error);
                Toast.makeText(context.getApplicationContext(), title + ": " + message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private static Context application() throws Exception {
        return (Context) Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);
    }
    private static boolean looksDeleted(Object comment) throws Exception {
        String author = (String) get(comment, "author");
        String body = (String) get(comment, "body");
        return gone(author) || "[deleted]".equals(body) || "[unavailable]".equals(body);
    }

    private static boolean gone(String text) {
        return text == null || text.isEmpty() || "[deleted]".equals(text) || "[unavailable]".equals(text)
            || "[removed]".equals(text) || "u/[deleted]".equals(text);
    }

    private static Map<String, Found> lookup(Map<String, String> posts) throws Exception {
        Map<String, Found> result = new LinkedHashMap<>();
        List<String> missing = new ArrayList<>();
        synchronized (CACHE) {
            for (String id : posts.keySet()) {
                Found cached = CACHE.get(id);
                if (cached != null && (cached.author != null || System.currentTimeMillis() - cached.created <= MISS_MILLIS))
                    result.put(id, cached);
                else if (missing.size() < LOOKUP_LIMIT) missing.add(id);
            }
        }
        if (missing.isEmpty()) return result;

        // The list may be mapped on any thread, so the requests always run on our own.
        List<Callable<Found>> requests = new ArrayList<>();
        for (String id : missing) requests.add(() -> fetch(posts.get(id), id.substring(3)));
        long wait = Looper.myLooper() == Looper.getMainLooper() ? 4 : WAIT_SECONDS;
        List<Future<Found>> answers = NETWORK.invokeAll(requests, wait, TimeUnit.SECONDS);
        Exception failure = null;
        int failed = 0;
        for (int i = 0; i < answers.size(); i++) {
            try {
                Found found = answers.get(i).get();
                result.put(missing.get(i), found);
                synchronized (CACHE) {
                    CACHE.put(missing.get(i), found);
                }
            } catch (Exception error) {
                failure = error;
                failed++;
            }
        }
        if (failed == answers.size()) throw failure;
        if (failed > 0) Log.w(TAG, failed + " lookups failed", failure);
        return result;
    }

    private static Found fetch(String post, String comment) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(RedditEmbed.address(post, comment)).openConnection();
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);
        connection.setUseCaches(false);
        connection.setRequestProperty("User-Agent",
            "Reddit/Version 2026.52.0/Build 2625200/Android " + Build.VERSION.RELEASE);
        RedditEmbed page = RedditEmbed.parse(read(connection), comment);
        boolean visible = page != null && !gone(page.author) && !gone(page.body);
        return new Found(visible ? page.author : null, visible ? page.body : null);
    }

    private static String read(HttpURLConnection connection) throws Exception {
        try {
            int status = connection.getResponseCode();
            if (status != 200)
                throw new IllegalStateException("HTTP " + status + " from " + connection.getURL().getHost());
            try (InputStream input = connection.getInputStream()) {
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                for (int count; (count = input.read(buffer)) >= 0; ) output.write(buffer, 0, count);
                return new String(output.toByteArray(), StandardCharsets.UTF_8);
            }
        } finally {
            connection.disconnect();
        }
    }
    private static void fill(Object comment, Found found) throws Exception {
        JSONArray paragraphs = new JSONArray();
        for (String line : found.body.split("\n"))
            if (!line.trim().isEmpty()) paragraphs.put(paragraph(line));
        setText(comment, found.body, found.body, paragraphs);

        set(comment, "author", found.author);
        // The header prefers this over the author, and it still names the deleted account.
        set(comment, "authorRedditHandle", null);
        // Shown as a chip next to the name.
        // It repeats the name because some headers still say "Deleted".
        set(comment, "authorFlairText", "u/" + found.author + " · " + LABEL);
        set(comment, "authorFlairRichText", null);
        set(comment, "deletedAccount", Boolean.FALSE);
    }

    private static void setText(Object comment, String body, String preview, JSONArray paragraphs) throws Exception {
        set(comment, "body", body);
        set(comment, "bodyPreview", preview);
        Class<?> richText = comment.getClass().getClassLoader().loadClass(RICH_TEXT);
        set(comment, "rtjson", richText.getConstructor(String.class)
            .newInstance(new JSONObject().put("document", paragraphs).toString()));

        set(comment, "commentTombstone", null);
        set(comment, "richEntityAnnotations", null);
        set(comment, "removedByCategory", null);
        set(comment, "isDeletedByRedditor", false);
        set(comment, "collapsed", false);
    }

    private static JSONObject paragraph(String text) throws Exception {
        return new JSONObject().put("e", "par").put("c", new JSONArray().put(new JSONObject().put("e", "text").put("t", text)));
    }

    private static Field field(Object target, String name) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    private static Object get(Object target, String name) throws Exception {
        return field(target, name).get(target);
    }

    private static void set(Object target, String name, Object value) throws Exception {
        field(target, name).set(target, value);
    }
}
