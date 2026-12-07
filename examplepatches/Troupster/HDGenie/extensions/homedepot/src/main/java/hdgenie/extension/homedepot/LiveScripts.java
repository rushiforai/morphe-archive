package hdgenie.extension.homedepot;

import android.content.Context;
import android.util.Log;
import android.webkit.WebView;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Developer mode: the page scripts are read from the HDGenie repository each time they are used,
 * so a change to a script is live as soon as it is pushed, without patching the app again.
 *
 * It is on only when the "Developer mode" patch added the marker asset. A script that cannot be
 * fetched is replaced by the last one fetched, or else by the copy built into the patch.
 */
final class LiveScripts {
    private static final String TAG = "HDGenie";
    private static final String MARKER = "hdgenie/live";
    private static final String PATH = "extensions/homedepot/src/main/js/";
    /**
     * The newest commit of the main branch is read from the repository's git address, which has no
     * hourly limit; the file is then fetched for exactly that commit, an address that is never stale.
     * GitHub's API (limited per hour) and the branch's raw address (may lag a few minutes) are fallbacks.
     */
    private static final String REFS = "https://github.com/Troupster/HDGenie.git/info/refs?service=git-upload-pack";
    private static final String AT = "https://raw.githubusercontent.com/Troupster/HDGenie/";
    private static final String API = "https://api.github.com/repos/Troupster/HDGenie/contents/" + PATH;
    private static final String RAW = AT + "main/" + PATH;

    private static String head;
    private static long headChecked;

    /** A script is not asked for again within this time. */
    private static final long FRESH_MS = 3000;

    private static final class Entry {
        String text;
        String etag;
        String commit;
        long checked;
        boolean busy;
    }

    interface Ready {
        /** Called on the main thread. */
        void script(String text, boolean live);
    }

    private static final ConcurrentHashMap<String, Entry> ENTRIES = new ConcurrentHashMap<>();
    private static volatile Boolean enabled;

    private LiveScripts() {
    }

    static boolean enabled(Context context) {
        Boolean known = enabled;
        if (known != null) return known;
        boolean found = false;
        try (InputStream in = context.getAssets().open(MARKER)) {
            found = true;
        } catch (Throwable t) {
            // No marker: developer mode is off.
        }
        enabled = found;
        return found;
    }

    /** The newest script, fetched before it is handed over. Without developer mode, the built-in one at once. */
    static void load(final WebView view, final String name, final String builtIn, final Ready ready) {
        if (!enabled(view.getContext())) {
            // After the current callback, so the web view is not changed inside it.
            view.post(new Runnable() {
                @Override
                public void run() {
                    ready.script(builtIn, false);
                }
            });
            return;
        }
        new Thread(new Runnable() {
            @Override
            public void run() {
                final String text = refresh(name);
                view.post(new Runnable() {
                    @Override
                    public void run() {
                        ready.script(text != null ? text : builtIn, text != null);
                    }
                });
            }
        }, "hdgenie-live").start();
    }

    /** The last script fetched, or the built-in one; a newer one is fetched in the background for next time. */
    static String latest(Context context, final String name, String builtIn) {
        if (context == null || !enabled(context)) return builtIn;
        Entry entry = entry(name);
        boolean stale;
        synchronized (entry) {
            stale = !entry.busy && System.currentTimeMillis() - entry.checked > FRESH_MS;
        }
        if (stale) {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    refresh(name);
                }
            }, "hdgenie-live").start();
        }
        String text = entry.text;
        return text != null ? text : builtIn;
    }

    private static Entry entry(String name) {
        Entry entry = ENTRIES.get(name);
        if (entry == null) {
            ENTRIES.putIfAbsent(name, new Entry());
            entry = ENTRIES.get(name);
        }
        return entry;
    }

    /** Asks for the script when it was not asked for just now. Returns the newest text known, or null. */
    private static String refresh(String name) {
        Entry entry = entry(name);
        synchronized (entry) {
            if (entry.busy || System.currentTimeMillis() - entry.checked < FRESH_MS) return entry.text;
            entry.busy = true;
        }
        try {
            String commit = head();
            if (commit != null) {
                // Nothing new since this script was fetched.
                if (commit.equals(entry.commit) && entry.text != null) return entry.text;
                if (fetch(entry, AT + commit + "/" + PATH + name, false)) {
                    entry.commit = commit;
                    return entry.text;
                }
            }
            if (!fetch(entry, API + name, true)) fetch(entry, RAW + name, false);
        } catch (Throwable t) {
            Log.w(TAG, "Live script " + name + " could not be fetched", t);
        } finally {
            synchronized (entry) {
                entry.busy = false;
                entry.checked = System.currentTimeMillis();
            }
        }
        return entry.text;
    }

    /** The newest commit of the main branch, asked for at most every few seconds; null when it cannot be read. */
    private static synchronized String head() {
        long now = System.currentTimeMillis();
        if (now - headChecked < FRESH_MS) return head;
        headChecked = now;
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(REFS).openConnection();
            connection.setConnectTimeout(2000);
            connection.setReadTimeout(2500);
            connection.setUseCaches(false);
            connection.setRequestProperty("User-Agent", "git/2.40.0");
            if (connection.getResponseCode() != 200) return head = null;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            try (InputStream in = connection.getInputStream()) {
                byte[] buffer = new byte[8192];
                int read;
                // The branches come first; the list of a repository this small fits well within the cap.
                while ((read = in.read(buffer)) > 0 && out.size() < 200000) out.write(buffer, 0, read);
            }
            String text = out.toString("ISO-8859-1");
            int at = text.indexOf(" refs/heads/main");
            if (at < 40) return head = null;
            String commit = text.substring(at - 40, at);
            for (int i = 0; i < 40; i++) {
                if (Character.digit(commit.charAt(i), 16) < 0) return head = null;
            }
            return head = commit;
        } catch (Throwable t) {
            Log.w(TAG, "The newest commit could not be read", t);
            return head = null;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    /** True when the address answered with the script, or said that it has not changed. */
    private static boolean fetch(Entry entry, String address, boolean api) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        try {
            connection.setConnectTimeout(2000);
            connection.setReadTimeout(2500);
            connection.setUseCaches(false);
            connection.setRequestProperty("User-Agent", "HDGenie");
            if (api) {
                connection.setRequestProperty("Accept", "application/vnd.github.raw");
                if (entry.etag != null && entry.text != null) connection.setRequestProperty("If-None-Match", entry.etag);
            }
            int code = connection.getResponseCode();
            if (code == 304) return true;
            if (code != 200) return false;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            try (InputStream in = connection.getInputStream()) {
                byte[] buffer = new byte[8192];
                int read;
                while ((read = in.read(buffer)) > 0) {
                    out.write(buffer, 0, read);
                    if (out.size() > 1000000) return false;
                }
            }
            String text = out.toString("UTF-8");
            // A script of ours, not an error page: it is one function and closes no script tag.
            if (text.length() < 200 || !text.contains("(function") || text.toLowerCase().contains("</script")) return false;
            entry.text = text;
            entry.etag = api ? connection.getHeaderField("ETag") : null;
            return true;
        } finally {
            connection.disconnect();
        }
    }
}
