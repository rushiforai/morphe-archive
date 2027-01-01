package app.mcpengu.extension.sbrextensions;

import android.content.Context;
import android.net.LocalSocket;
import android.net.LocalSocketAddress;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The browser's own DevTools protocol, reached from inside the app: what the extensions
 * page uses for "Inspect views", the "Errors" page and extension keyboard commands.
 *
 * Samsung Internet runs Chromium's Android DevTools server on the abstract socket
 * {@code Terrace_devtools_remote} (what {@code adb forward ... localabstract:} reaches).
 * Chromium lets the app's own uid connect, so no adb, no TCP port and no desktop are
 * involved: {@code /json/list} lists the extension's live contexts (service worker,
 * background page, extension tabs), and a WebSocket per target speaks CDP.
 *
 * - Inspect views: a {@link Session} enables Runtime/Log on one target. The V8 inspector
 *   replays the context's buffered console messages and exceptions on Runtime.enable, so
 *   the console shows what happened before it was opened, then streams new ones;
 *   expressions are evaluated with Runtime.evaluate (REPL mode, command-line API).
 * - Errors: Chromium's ErrorConsole is desktop-only (no WebUI here), so errors are
 *   collected from the same replay - uncaught exceptions, console.error and Log
 *   errors of every live context of the extension (matching Chromium's ErrorConsole:
 *   errors only, grouped by error identity) - deduplicated and kept per extension
 *   in {@code errors/<id>.json}. A sweep attaches for ~1.5 s and detaches, so it does not
 *   keep a worker alive; while developer mode is on it repeats in the background.
 * - Commands: native extension bindings expose {@code chrome.commands.onCommand.dispatch},
 *   which runs the extension's real listeners; it is called in the extension's worker
 *   with the active tab, the event Chromium's CommandService would send.
 *
 * A stopped service worker has no target. {@code ServiceWorker.startWorker} (sent through
 * any page target) starts it, as clicking "service worker (Inactive)" does on desktop.
 */
public final class SbxDevTools {
    /** The socket the patch renames libterrace.so's listener to (preferred, ours per uid). */
    private static final String SOCKET_OURS = "ssbrows_devtools_remote";
    /** The stock browser's socket name; only tried when ours is absent (un-patched lib). */
    private static final String SOCKET_STOCK = "Terrace_devtools_remote";
    private static final int MAX_LOG = 1000;
    private static final int MAX_ERRORS = 200;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static volatile String cachedSocketName;

    private SbxDevTools() { }

    // ---- targets --------------------------------------------------------------------------

    /**
     * The browser's DevTools socket name, or null when it is not listening.
     *
     * The patch renames the listener to {@link #SOCKET_OURS} so a clone never fights the
     * stock browser for the global name. Abstract socket names are netns-wide but SELinux
     * only allows connecting to a socket of the SAME uid, so trying candidates in order
     * cannot reach another browser's server: ours connects, everything else fails with
     * EACCES and the next candidate is tried.
     *
     * The preferred candidates are always PROBED DIRECTLY - never gated on a
     * {@code /proc/net/unix} pre-check, which some devices/domains cannot read (a Samsung
     * app domain on an RTL S25 Edge got EACCES and the probe was never reached).
     */
    private static String socketName() {
        for (String preferred : new String[]{SOCKET_OURS, SOCKET_STOCK}) {
            if (canConnect(preferred)) return preferred;
        }
        // Anything else listening on a devtools socket (future Samsung renames, dev builds).
        try (java.io.BufferedReader r = new java.io.BufferedReader(
                new java.io.FileReader("/proc/net/unix"))) {
            String line;
            java.util.LinkedHashSet<String> names = new java.util.LinkedHashSet<>();
            while ((line = r.readLine()) != null) {
                int at = line.lastIndexOf('@');
                if (at < 0 || !line.endsWith("_devtools_remote")) continue;
                String name = line.substring(at + 1);
                if (!name.equals(SOCKET_OURS) && !name.equals(SOCKET_STOCK)) names.add(name);
            }
            for (String name : names) {
                if (canConnect(name)) return name;
            }
        } catch (IOException ignored) {
        }
        return null;
    }

    /** A one-shot HTTP {@code /json/version} probe: true when the socket answers ours. */
    private static boolean canConnect(String name) {
        try (LocalSocket socket = new LocalSocket()) {
            socket.connect(new LocalSocketAddress(name, LocalSocketAddress.Namespace.ABSTRACT));
            if (socket.getPeerCredentials().getUid() != android.os.Process.myUid()) {
                return false;
            }
            socket.setSoTimeout(1000);
            OutputStream out = socket.getOutputStream();
            out.write("GET /json/version HTTP/1.1\r\nHost: 127.0.0.1\r\nConnection: close\r\n\r\n"
                    .getBytes(StandardCharsets.US_ASCII));
            out.flush();
            InputStream in = new BufferedInputStream(socket.getInputStream(), 4096);
            Map<String, String> headers = new HashMap<>();
            String status = readHeaders(in, headers);
            if (!status.contains(" 200")) return false;
            String cl = headers.get("content-length");
            if (cl != null) {
                int len = Integer.parseInt(cl.trim());
                if (len > 0 && len <= 65536) {
                    byte[] body = readFully(in, new byte[len]);
                    if (body.length == len) {
                        JSONObject ver = new JSONObject(new String(body, StandardCharsets.UTF_8));
                        String pkg = ver.optString("Android-Package", "");
                        String myPkg = SbxExtensionsPage.currentBrowserPackage();
                        if (!pkg.isEmpty() && !myPkg.isEmpty() && !pkg.equals(myPkg)) {
                            return false;
                        }
                    }
                }
            }
            return true;
        } catch (Throwable e) {
            return false;
        }
    }

    private static LocalSocket connect(int timeoutMs) throws IOException {
        String cached = cachedSocketName;
        if (cached != null) {
            LocalSocket socket = new LocalSocket();
            try {
                socket.connect(new LocalSocketAddress(cached, LocalSocketAddress.Namespace.ABSTRACT));
                socket.setSoTimeout(timeoutMs);
                return socket;
            } catch (IOException ignored) {
                try { socket.close(); } catch (IOException ignored2) { }
                cachedSocketName = null;
            }
        }
        String name = socketName();
        if (name == null) throw new IOException("DevTools server is not running");
        cachedSocketName = name;
        LocalSocket socket = new LocalSocket();
        socket.connect(new LocalSocketAddress(name, LocalSocketAddress.Namespace.ABSTRACT));
        socket.setSoTimeout(timeoutMs);
        return socket;
    }

    /**
     * The browser's cookie header for a domain suffix (e.g. {@code "account.samsung.com"}),
     * read with CDP {@code Storage.getCookies} over the in-process DevTools socket.
     * Returns the raw {@code name=value; ...} pairs, or null when unavailable.
     * Blocking; call off the UI thread.
     */
    public static String cookiesForDomain(String domainSuffix) {
        if (domainSuffix == null || domainSuffix.isEmpty()) return null;
        try {
            JSONArray all = list();
            JSONObject page = null;
            for (int i = 0; i < all.length() && page == null; i++) {
                JSONObject t = all.optJSONObject(i);
                if (t != null && "page".equals(t.optString("type"))
                        && t.has("webSocketDebuggerUrl")) {
                    page = t;
                }
            }
            if (page == null) return null;
            try (Ws ws = new Ws(page, 4000)) {
                JSONObject r = ws.call("Storage.getCookies", null, 4000);
                if (r == null) return null;
                JSONArray cookies = r.optJSONArray("cookies");
                if (cookies == null) return null;
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < cookies.length(); i++) {
                    JSONObject c = cookies.optJSONObject(i);
                    if (c == null) continue;
                    String domain = c.optString("domain", "");
                    if (!domain.equals(domainSuffix) && !domain.endsWith("." + domainSuffix)) {
                        continue;
                    }
                    String name = c.optString("name", "");
                    if (name.isEmpty()) continue;
                    if (sb.length() > 0) sb.append("; ");
                    sb.append(name).append('=').append(c.optString("value", ""));
                }
                return sb.length() > 0 ? sb.toString() : null;
            }
        } catch (Throwable t) {
            return null;
        }
    }

    /** True when the DevTools server answers (it can be off, e.g. without USB debugging). */
    static boolean available() {
        try {
            return list() != null;
        } catch (Throwable t) {
            return false;
        }
    }

    /** {@code /json/list}: every inspectable target. */
    static JSONArray list() throws IOException {
        try (LocalSocket socket = connect(3000)) {
            OutputStream out = socket.getOutputStream();
            out.write(("GET /json/list HTTP/1.1\r\nHost: 127.0.0.1\r\nConnection: close\r\n\r\n")
                    .getBytes(StandardCharsets.US_ASCII));
            out.flush();
            InputStream in = new BufferedInputStream(socket.getInputStream(), 8192);
            Map<String, String> headers = new HashMap<>();
            String status = readHeaders(in, headers);
            if (!status.contains(" 200")) throw new IOException("DevTools: " + status);
            String lengthText = headers.get("content-length");
            byte[] body;
            if (lengthText != null) {
                int len;
                try {
                    len = Integer.parseInt(lengthText.trim());
                } catch (NumberFormatException nfe) {
                    throw new IOException("DevTools: bad content-length");
                }
                if (len < 0 || len > 4 * 1024 * 1024) {
                    throw new IOException("DevTools: target list too large");
                }
                body = readFully(in, new byte[len]);
            } else {
                ByteArrayOutputStream all = new ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                int n;
                int total = 0;
                while ((n = in.read(buf)) > 0) {
                    total += n;
                    if (total > 4 * 1024 * 1024) {
                        throw new IOException("DevTools: target list too large");
                    }
                    all.write(buf, 0, n);
                }
                body = all.toByteArray();
            }
            return new JSONArray(new String(body, StandardCharsets.UTF_8));
        } catch (org.json.JSONException e) {
            throw new IOException("DevTools: bad target list");
        }
    }

    /** The live targets of one extension (worker, background page, its tabs and popups). */
    static JSONArray targets(String extId) throws IOException {
        String prefix = "chrome-extension://" + extId + "/";
        JSONArray all = list();
        JSONArray out = new JSONArray();
        for (int i = 0; i < all.length(); i++) {
            JSONObject t = all.optJSONObject(i);
            if (t == null || !t.optString("url").startsWith(prefix)) continue;
            out.put(t);
        }
        return out;
    }

    private static JSONObject target(String extId, String targetId) throws IOException {
        JSONArray all = targets(extId);
        for (int i = 0; i < all.length(); i++) {
            JSONObject t = all.optJSONObject(i);
            if (targetId.equals(t.optString("id"))) return t;
        }
        return null;
    }

    /** The extension's background context: its service worker or background page. */
    private static JSONObject background(String extId) throws IOException {
        JSONArray all = targets(extId);
        for (int i = 0; i < all.length(); i++) {
            JSONObject t = all.optJSONObject(i);
            String type = t.optString("type");
            if ("service_worker".equals(type) || "background_page".equals(type)) return t;
        }
        return null;
    }

    /**
     * Starts the extension's stopped service worker and returns its target, or null.
     * Sent through a page target: ServiceWorker.startWorker lives in the page domain.
     */
    static JSONObject startWorker(String extId) throws IOException {
        JSONObject running = background(extId);
        if (running != null) return running;
        JSONArray all = list();
        JSONObject page = null;
        for (int i = 0; i < all.length() && page == null; i++) {
            JSONObject t = all.optJSONObject(i);
            if ("page".equals(t.optString("type")) && t.has("webSocketDebuggerUrl")) page = t;
        }
        if (page == null) throw new IOException("no tab to start the worker from");
        try (Ws ws = new Ws(page, 4000)) {
            ws.call("ServiceWorker.enable", null, 3000);
            ws.call("ServiceWorker.startWorker", new JSONObject()
                    .put("scopeURL", "chrome-extension://" + extId + "/"), 3000);
            ws.call("ServiceWorker.disable", null, 3000);
        } catch (org.json.JSONException e) {
            throw new IOException(e.toString());
        }
        for (int i = 0; i < 20; i++) {
            JSONObject t = background(extId);
            if (t != null) return t;
            try {
                Thread.sleep(150);
            } catch (InterruptedException e) {
                return null;
            }
        }
        return null;
    }

    // ---- commands -------------------------------------------------------------------------

    /**
     * Fires {@code chrome.commands.onCommand} for a keyboard shortcut in the extension's
     * background context, with the active tab. Blocking; call off the UI thread.
     */
    static boolean dispatchCommand(String extId, String command) {
        try {
            JSONObject bg = background(extId);
            if (bg == null) {
                SbxManager.revive(extId);
                bg = startWorker(extId);
            }
            if (bg == null) {
                SbxManager.log("command: no background context for " + extId.substring(0, 5));
                return false;
            }
            // lastFocusedWindow can come back empty for a worker woken by the shortcut;
            // any active tab is the next best guess.
            String expr = "new Promise(r=>chrome.tabs.query({active:true,lastFocusedWindow:true},r))"
                    + ".then(t=>t&&t.length?t:new Promise(r=>chrome.tabs.query({active:true},r)))"
                    + ".then(t=>{chrome.commands.onCommand.dispatch(" + JSONObject.quote(command)
                    + ",t&&t[0]);return true})";
            try (Ws ws = new Ws(bg, 4000)) {
                JSONObject r = ws.call("Runtime.evaluate", new JSONObject()
                        .put("expression", expr).put("awaitPromise", true)
                        .put("returnByValue", true).put("userGesture", true), 4000);
                boolean ok = r != null && r.optJSONObject("exceptionDetails") == null;
                SbxManager.log("command " + command + " -> " + extId.substring(0, 5) + ": " + ok);
                return ok;
            }
        } catch (Throwable t) {
            SbxManager.log("command failed: " + t);
            return false;
        }
    }

    // ---- inspect sessions -----------------------------------------------------------------

    private static final Map<Integer, Session> SESSIONS = new HashMap<>();
    private static int sessionSeq;

    /**
     * Opens a console on one of the extension's targets ({@code "worker"} starts a stopped
     * service worker first). Returns the session id; the page polls {@link #poll}.
     */
    static int open(Context context, String extId, String targetId) {
        reapIdle();
        Session s;
        synchronized (SESSIONS) {
            s = new Session(++sessionSeq, context.getApplicationContext(), extId, targetId);
            SESSIONS.put(s.id, s);
        }
        new Thread(s::run, "sbx-inspect-" + s.id).start();
        return s.id;
    }

    /** Closes consoles the page stopped polling (it was closed without inspectClose). */
    private static void reapIdle() {
        List<Session> idle = new ArrayList<>();
        synchronized (SESSIONS) {
            long now = System.currentTimeMillis();
            for (Session s : SESSIONS.values()) {
                if (now - s.lastPoll > 60000) idle.add(s);
            }
            for (Session s : idle) SESSIONS.remove(s.id);
        }
        for (Session s : idle) s.close();
    }

    /**
     * A read timeout. LocalSocket reports SO_RCVTIMEO expiry as a plain IOException
     * ("Try again", EAGAIN) rather than SocketTimeoutException.
     */
    static boolean timedOut(IOException e) {
        if (e instanceof java.net.SocketTimeoutException) return true;
        String m = e.getMessage();
        return m != null && (m.contains("Try again") || m.contains("EAGAIN"));
    }

    static JSONObject poll(int sid, int since) {
        Session s;
        synchronized (SESSIONS) {
            s = SESSIONS.get(sid);
        }
        if (s == null) return null;
        return s.snapshot(since);
    }

    static boolean evaluate(int sid, String expression) {
        Session s;
        synchronized (SESSIONS) {
            s = SESSIONS.get(sid);
        }
        return s != null && s.evaluate(expression);
    }

    static boolean clear(int sid) {
        Session s;
        synchronized (SESSIONS) {
            s = SESSIONS.get(sid);
        }
        if (s == null) return false;
        s.clear();
        return true;
    }

    static void close(int sid) {
        Session s;
        synchronized (SESSIONS) {
            s = SESSIONS.remove(sid);
        }
        if (s != null) s.close();
    }

    /** One console attached to one target, read by its own thread. */
    private static final class Session {
        final int id;
        final Context context;
        final String extId;
        final String targetId;
        final List<JSONObject> log = new ArrayList<>();
        int seq;
        volatile String state = "connecting";
        volatile String title = "";
        volatile String url = "";
        volatile String type = "";
        volatile long lastPoll = System.currentTimeMillis();
        volatile Ws ws;
        volatile boolean closed;
        final Map<Integer, String> echo = new HashMap<>();

        Session(int id, Context context, String extId, String targetId) {
            this.id = id;
            this.context = context;
            this.extId = extId;
            this.targetId = targetId;
        }

        void run() {
            try {
                JSONObject t = "worker".equals(targetId) ? startWorker(extId)
                        : target(extId, targetId);
                if (t == null) {
                    add("info", "This view is not running.", null, null);
                    state = "closed";
                    return;
                }
                type = t.optString("type");
                url = t.optString("url");
                title = t.optString("title");
                ws = new Ws(t, 4000);
                // Blocking reads: close() unblocks them, and idle consoles are reaped
                // by reapIdle() (a timed read could cut a frame in half).
                ws.socket.setSoTimeout(0);
                ws.send("Runtime.enable", null);
                ws.send("Log.enable", null);
                state = "open";
                while (!closed) {
                    handle(new JSONObject(ws.recv()));
                }
            } catch (Throwable t) {
                if (!closed) add("info", "Disconnected: " + t.getMessage(), null, null);
            } finally {
                state = "closed";
                Ws w = ws;
                if (w != null) w.close();
                synchronized (SESSIONS) {
                    if (SESSIONS.get(id) == this && closed) SESSIONS.remove(id);
                }
            }
        }

        void handle(JSONObject m) {
            String method = m.optString("method", "");
            JSONObject p = m.optJSONObject("params");
            if (m.has("id")) {
                String input;
                synchronized (echo) {
                    input = echo.remove(m.optInt("id"));
                }
                if (input == null) return;
                JSONObject r = m.optJSONObject("result");
                if (r == null) {
                    JSONObject e = m.optJSONObject("error");
                    add("error", e != null ? e.optString("message") : "Evaluation failed", null, null);
                    return;
                }
                JSONObject ex = r.optJSONObject("exceptionDetails");
                if (ex != null) {
                    add("error", exceptionText(ex), null, null);
                } else {
                    add("result", format(r.optJSONObject("result"), true), null, null);
                }
                return;
            }
            if (p == null) return;
            switch (method) {
                case "Runtime.consoleAPICalled": {
                    JSONObject entry = consoleEntry(p);
                    if (entry != null) {
                        add(entry);
                        Errors.record(context, extId, url, entry);
                    }
                    break;
                }
                case "Runtime.exceptionThrown": {
                    JSONObject entry = exceptionEntry(p.optJSONObject("exceptionDetails"),
                            p.optDouble("timestamp", 0));
                    add(entry);
                    Errors.record(context, extId, url, entry);
                    break;
                }
                case "Log.entryAdded": {
                    JSONObject entry = logEntry(p.optJSONObject("entry"));
                    if (entry != null) {
                        add(entry);
                        Errors.record(context, extId, url, entry);
                    }
                    break;
                }
                case "Inspector.detached":
                case "Inspector.targetCrashed":
                    add("info", "The view was closed.", null, null);
                    closed = true;
                    break;
                default:
                    break;
            }
        }

        boolean evaluate(String expression) {
            Ws w = ws;
            if (w == null || closed || expression == null) return false;
            add("input", expression, null, null);
            try {
                int msgId = w.nextId();
                synchronized (echo) {
                    echo.put(msgId, expression);
                }
                w.send(msgId, "Runtime.evaluate", new JSONObject()
                        .put("expression", expression).put("replMode", true)
                        .put("includeCommandLineAPI", true).put("awaitPromise", true)
                        .put("generatePreview", true).put("userGesture", true)
                        .put("objectGroup", "console"));
                return true;
            } catch (Throwable t) {
                add("error", "Not sent: " + t.getMessage(), null, null);
                return false;
            }
        }

        void add(String level, String text, String source, String stack) {
            try {
                JSONObject e = new JSONObject().put("level", level).put("text", text)
                        .put("time", System.currentTimeMillis());
                if (source != null) e.put("source", source);
                if (stack != null) e.put("stack", stack);
                add(e);
            } catch (Exception ignored) {
            }
        }

        void add(JSONObject entry) {
            synchronized (log) {
                try {
                    entry.put("seq", ++seq);
                } catch (Exception ignored) {
                }
                log.add(entry);
                while (log.size() > MAX_LOG) log.remove(0);
            }
        }

        void clear() {
            synchronized (log) {
                log.clear();
            }
        }

        JSONObject snapshot(int since) {
            lastPoll = System.currentTimeMillis();
            JSONArray entries = new JSONArray();
            synchronized (log) {
                for (JSONObject e : log) {
                    if (e.optInt("seq") > since) entries.put(e);
                }
            }
            try {
                return new JSONObject().put("state", state).put("type", type).put("url", url)
                        .put("title", title).put("entries", entries).put("seq", seq);
            } catch (Exception e) {
                return new JSONObject();
            }
        }

        void close() {
            closed = true;
            Ws w = ws;
            if (w != null) w.close();
        }
    }

    // ---- CDP payload formatting -----------------------------------------------------------

    private static JSONObject entry(String level, String text, String source, String stack,
                                    double timestamp) {
        try {
            JSONObject e = new JSONObject().put("level", level).put("text", text)
                    .put("time", timestamp > 0 ? (long) timestamp : System.currentTimeMillis());
            if (source != null) e.put("source", source);
            if (stack != null && !stack.isEmpty()) e.put("stack", stack);
            return e;
        } catch (Exception e) {
            return null;
        }
    }

    private static JSONObject consoleEntry(JSONObject p) {
        String type = p.optString("type", "log");
        String level = "error".equals(type) || "assert".equals(type) ? "error"
                : "warning".equals(type) ? "warning"
                : "debug".equals(type) ? "debug"
                : "info".equals(type) ? "info" : "log";
        if ("clear".equals(type)) return null;
        JSONArray args = p.optJSONArray("args");
        JSONObject trace = p.optJSONObject("stackTrace");
        return entry(level, consoleText(args), topFrame(trace), stackText(trace),
                p.optDouble("timestamp", 0));
    }

    private static JSONObject exceptionEntry(JSONObject d, double timestamp) {
        if (d == null) return entry("error", "Uncaught exception", null, null, timestamp);
        String source = d.optString("url", "");
        if (!source.isEmpty()) {
            source += ":" + (d.optInt("lineNumber") + 1) + ":" + (d.optInt("columnNumber") + 1);
        }
        String stack = stackText(d.optJSONObject("stackTrace"));
        if (stack == null) {
            // Uncaught errors carry their stack only in the exception's description.
            JSONObject ex = d.optJSONObject("exception");
            String description = ex != null ? ex.optString("description", "") : "";
            int nl = description.indexOf('\n');
            if (nl > 0) stack = description.substring(nl + 1).trim().replaceAll("\n +", "\n");
        }
        return entry("error", exceptionText(d), source.isEmpty() ? null : source, stack,
                timestamp);
    }

    private static JSONObject logEntry(JSONObject e) {
        if (e == null) return null;
        String level = e.optString("level", "info");
        if ("verbose".equals(level)) return null;
        // Resource load failures ("Failed to load resource: net::ERR_...") arrive as
        // source=network entries. chrome://extensions does not list them as extension
        // errors - they are page network state, not bugs in the extension.
        if ("network".equals(e.optString("source", ""))) return null;
        String source = e.optString("url", "");
        if (!source.isEmpty() && e.has("lineNumber")) source += ":" + (e.optInt("lineNumber") + 1);
        return entry("warning".equals(level) ? "warning" : "error".equals(level) ? "error" : "info",
                e.optString("text"), source.isEmpty() ? null : source,
                stackText(e.optJSONObject("stackTrace")), e.optDouble("timestamp", 0));
    }

    private static String exceptionText(JSONObject d) {
        JSONObject ex = d.optJSONObject("exception");
        String description = ex != null ? ex.optString("description", "") : "";
        if (description.isEmpty() && ex != null) description = format(ex, false);
        String text = d.optString("text", "Uncaught");
        if (description.isEmpty()) return text;
        // "Error: msg\n    at ..." - the stack is shown separately.
        int nl = description.indexOf('\n');
        String first = nl > 0 ? description.substring(0, nl) : description;
        return text.startsWith("Uncaught") ? "Uncaught " + first : text + " " + first;
    }

    private static String topFrame(JSONObject trace) {
        JSONArray frames = trace != null ? trace.optJSONArray("callFrames") : null;
        if (frames == null || frames.length() == 0) return null;
        JSONObject f = frames.optJSONObject(0);
        String u = f.optString("url", "");
        if (u.isEmpty()) return null;
        return u + ":" + (f.optInt("lineNumber") + 1) + ":" + (f.optInt("columnNumber") + 1);
    }

    private static String stackText(JSONObject trace) {
        JSONArray frames = trace != null ? trace.optJSONArray("callFrames") : null;
        if (frames == null || frames.length() == 0) return null;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < frames.length() && i < 20; i++) {
            JSONObject f = frames.optJSONObject(i);
            String fn = f.optString("functionName", "");
            if (sb.length() > 0) sb.append('\n');
            sb.append("at ").append(fn.isEmpty() ? "(anonymous)" : fn).append(" (")
                    .append(f.optString("url", "")).append(':').append(f.optInt("lineNumber") + 1)
                    .append(':').append(f.optInt("columnNumber") + 1).append(')');
        }
        return sb.toString();
    }

    /** console.log arguments, with the format specifiers DevTools applies. */
    private static String consoleText(JSONArray args) {
        if (args == null || args.length() == 0) return "";
        StringBuilder sb = new StringBuilder();
        int next = 0;
        JSONObject first = args.optJSONObject(0);
        if (first != null && "string".equals(first.optString("type"))
                && first.optString("value").contains("%") && args.length() > 1) {
            String f = first.optString("value");
            next = 1;
            for (int i = 0; i < f.length(); i++) {
                char c = f.charAt(i);
                if (c == '%' && i + 1 < f.length()) {
                    char k = f.charAt(i + 1);
                    if ("sdifoOc".indexOf(k) >= 0 && next < args.length()) {
                        JSONObject a = args.optJSONObject(next++);
                        if (k != 'c') sb.append(format(a, false));
                        i++;
                        continue;
                    }
                    if (k == '%') {
                        sb.append('%');
                        i++;
                        continue;
                    }
                }
                sb.append(c);
            }
        }
        for (int i = next; i < args.length(); i++) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(format(args.optJSONObject(i), false));
        }
        return sb.toString();
    }

    /** A CDP RemoteObject as DevTools prints it on one line. */
    static String format(JSONObject o, boolean quoteStrings) {
        if (o == null) return "undefined";
        String type = o.optString("type");
        if ("string".equals(type)) {
            String v = o.optString("value");
            return quoteStrings ? JSONObject.quote(v) : v;
        }
        if (o.has("unserializableValue")) return o.optString("unserializableValue");
        if ("undefined".equals(type)) return "undefined";
        if (!"object".equals(type) && !"function".equals(type) && o.has("value")) {
            return String.valueOf(o.opt("value"));
        }
        if ("null".equals(o.optString("subtype"))) return "null";
        if ("function".equals(type)) {
            String d = o.optString("description", "function");
            int brace = d.indexOf('{');
            return brace > 0 ? d.substring(0, brace).trim() : d;
        }
        JSONObject preview = o.optJSONObject("preview");
        if (preview != null) return preview(preview, o.optString("description", ""));
        if (o.has("value")) return String.valueOf(o.opt("value"));
        return o.optString("description", type);
    }

    private static String preview(JSONObject p, String description) {
        String subtype = p.optString("subtype", "");
        if ("error".equals(subtype)) {
            int nl = description.indexOf('\n');
            return nl > 0 ? description.substring(0, nl) : description;
        }
        JSONArray props = p.optJSONArray("properties");
        boolean array = "array".equals(subtype) || "typedarray".equals(subtype);
        StringBuilder sb = new StringBuilder();
        if (array) {
            sb.append(description).append(" [");
        } else {
            if (!description.isEmpty() && !"Object".equals(description)) {
                sb.append(description).append(' ');
            }
            sb.append('{');
        }
        if (props != null) {
            for (int i = 0; i < props.length(); i++) {
                JSONObject prop = props.optJSONObject(i);
                if (i > 0) sb.append(", ");
                if (!array) sb.append(prop.optString("name")).append(": ");
                String v = prop.optString("value", prop.optString("type"));
                sb.append("string".equals(prop.optString("type")) ? JSONObject.quote(v) : v);
            }
        }
        if (p.optBoolean("overflow")) sb.append(props != null && props.length() > 0 ? ", …" : "…");
        sb.append(array ? "]" : "}");
        return sb.toString();
    }

    // ---- errors ---------------------------------------------------------------------------

    /** Collected extension errors, per extension, persisted in the store. */
    static final class Errors {
        private static final Map<String, JSONArray> CACHE = new HashMap<>();
        private static final Map<String, Long> LAST_SWEEP = new HashMap<>();
        private static volatile Thread watcher;

        private Errors() { }

        private static File file(Context context, String extId) {
            if (extId == null || !extId.matches("[a-p]{32}")) {
                throw new IllegalArgumentException("invalid extension id");
            }
            File dir = new File(SbxStore.dir(context), "errors");
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
            return new File(dir, extId + ".json");
        }

        /**
         * What the user removed: {clearedAt, keyTimes, keys}. Chromium replays a context's
         * buffered console on every attach with the original timestamps, so a removed error
         * would otherwise come straight back on the next sweep.
         */
        private static final Map<String, JSONObject> DISMISSED = new HashMap<>();

        private static String errorKey(String level, String text, String source, String context) {
            return (level == null ? "" : level) + "|" + (text == null ? "" : text) + "|"
                    + (source == null ? "" : source) + "|" + (context == null ? "" : context);
        }

        private static File dismissedFile(Context context, String extId) {
            return new File(file(context, extId).getParentFile(), extId + ".dismissed.json");
        }

        private static JSONObject dismissed(Context context, String extId) {
            JSONObject hit = DISMISSED.get(extId);
            if (hit != null) return hit;
            JSONObject stored = new JSONObject();
            File f = dismissedFile(context, extId);
            if (f.isFile()) {
                try {
                    stored = new JSONObject(new String(
                            java.nio.file.Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8));
                } catch (Exception ignored) {
                }
            }
            DISMISSED.put(extId, stored);
            return stored;
        }

        private static boolean isDismissed(Context context, String extId, String key, long time) {
            JSONObject d = dismissed(context, extId);
            if (time <= d.optLong("clearedAt", 0)) return true;
            JSONObject kt = d.optJSONObject("keyTimes");
            if (kt != null && kt.has(key) && time <= kt.optLong(key, 0)) return true;
            JSONArray keys = d.optJSONArray("keys");
            if (keys == null) return false;
            for (int i = 0; i < keys.length(); i++) {
                if (key.equals(keys.optString(i))) return true;
            }
            return false;
        }

        private static void dismiss(Context context, String extId, String key, long clearedAt) {
            JSONObject d = dismissed(context, extId);
            try {
                if (key != null) {
                    JSONObject kt = d.optJSONObject("keyTimes");
                    if (kt == null) d.put("keyTimes", kt = new JSONObject());
                    kt.put(key, Math.max(clearedAt, kt.optLong(key, 0)));
                    while (kt.length() > MAX_ERRORS) {
                        String oldestKey = null;
                        long oldestTime = Long.MAX_VALUE;
                        java.util.Iterator<String> it = kt.keys();
                        while (it.hasNext()) {
                            String k = it.next();
                            long t = kt.optLong(k, 0);
                            if (t < oldestTime) {
                                oldestTime = t;
                                oldestKey = k;
                            }
                        }
                        if (oldestKey == null) break;
                        kt.remove(oldestKey);
                    }
                } else {
                    d.put("clearedAt", Math.max(clearedAt, d.optLong("clearedAt", 0)))
                            .put("keyTimes", new JSONObject())
                            .put("keys", new JSONArray());
                }
            } catch (Exception ignored) {
            }
            try (FileOutputStream out = new FileOutputStream(dismissedFile(context, extId))) {
                out.write(d.toString().getBytes(StandardCharsets.UTF_8));
            } catch (IOException ignored) {
            }
        }

        static JSONArray get(Context context, String extId) {
            synchronized (CACHE) {
                JSONArray hit = CACHE.get(extId);
                if (hit != null) return hit;
                JSONArray stored = new JSONArray();
                File f = file(context, extId);
                if (f.isFile()) {
                    try {
                        stored = new JSONArray(new String(
                                java.nio.file.Files.readAllBytes(f.toPath()),
                                StandardCharsets.UTF_8));
                    } catch (Exception ignored) {
                    }
                }
                JSONArray normalized = new JSONArray();
                Map<String, JSONObject> byKey = new HashMap<>();
                boolean changed = false;
                for (int i = 0; i < stored.length(); i++) {
                    JSONObject e = stored.optJSONObject(i);
                    if (e == null || !"error".equals(e.optString("level"))) {
                        changed = true;
                        continue;
                    }
                    String ctx = e.optString("context", "");
                    String key = errorKey("error", e.optString("text"), e.optString("source"), ctx);
                    if (!key.equals(e.optString("key")) || !e.has("count")) changed = true;
                    JSONObject existing = byKey.get(key);
                    int count = Math.max(1, e.optInt("count", 1));
                    long time = e.optLong("time");
                    if (existing == null) {
                        try {
                            JSONObject copy = new JSONObject(e.toString());
                            copy.remove("seq");
                            copy.put("key", key).put("context", ctx).put("count", count);
                            byKey.put(key, copy);
                            normalized.put(copy);
                        } catch (Exception ignored) {
                        }
                    } else {
                        changed = true;
                        try {
                            existing.put("count", existing.optInt("count", 1) + count);
                            if (time > existing.optLong("time")) {
                                existing.put("time", time);
                                String st = e.optString("stack", "");
                                if (!st.isEmpty()) existing.put("stack", st);
                            }
                        } catch (Exception ignored) {
                        }
                    }
                }
                if (changed) save(context, extId, normalized);
                CACHE.put(extId, normalized);
                return normalized;
            }
        }

        static int count(Context context, String extId) {
            return get(context, extId).length();
        }

        /** Keeps an error entry (other levels are ignored), grouped by error identity. */
        static void record(Context context, String extId, String contextUrl, JSONObject entry) {
            if (entry == null || !SbxExtSettings.collectErrors(context, extId)) return;
            String level = entry.optString("level");
            if (!"error".equals(level)) return;
            String ctx = contextUrl == null ? "" : contextUrl;
            String key = errorKey(level, entry.optString("text"), entry.optString("source"), ctx);
            long time = entry.optLong("time");
            synchronized (CACHE) {
                if (isDismissed(context, extId, key, time)) return;
                JSONArray list = get(context, extId);
                for (int i = 0; i < list.length(); i++) {
                    JSONObject existing = list.optJSONObject(i);
                    if (existing == null || !key.equals(existing.optString("key"))) continue;
                    if (time <= existing.optLong("time")) return;
                    try {
                        existing.put("time", time);
                        existing.put("count", existing.optInt("count", 1) + 1);
                        String stack = entry.optString("stack", "");
                        if (!stack.isEmpty()) existing.put("stack", stack);
                        JSONArray rebuilt = new JSONArray();
                        for (int j = 0; j < list.length(); j++) {
                            if (j != i) rebuilt.put(list.opt(j));
                        }
                        rebuilt.put(existing);
                        CACHE.put(extId, rebuilt);
                        save(context, extId, rebuilt);
                    } catch (Exception ignored) {
                    }
                    return;
                }
                try {
                    JSONObject e = new JSONObject(entry.toString());
                    e.remove("seq");
                    e.put("key", key).put("context", ctx).put("count", 1);
                    list.put(e);
                    while (list.length() > MAX_ERRORS) list.remove(0);
                } catch (Exception ignored) {
                }
                save(context, extId, list);
            }
        }

        /** Removes one error ({@code key}) or all of them ({@code null}). */
        static void clear(Context context, String extId, String key) {
            synchronized (CACHE) {
                JSONArray list = get(context, extId);
                JSONArray kept = new JSONArray();
                long newest = 0;
                long matchedTime = 0;
                for (int i = 0; i < list.length(); i++) {
                    JSONObject e = list.optJSONObject(i);
                    if (e == null) continue;
                    long t = e.optLong("time");
                    newest = Math.max(newest, t);
                    if (key != null && key.equals(e.optString("key"))) {
                        matchedTime = Math.max(matchedTime, t);
                    } else if (key != null) {
                        kept.put(e);
                    }
                }
                // Clear all also hides anything already buffered but not yet swept.
                long cutoff = key != null
                        ? Math.max(matchedTime, System.currentTimeMillis())
                        : Math.max(newest, System.currentTimeMillis());
                dismiss(context, extId, key, cutoff);
                CACHE.put(extId, kept);
                save(context, extId, kept);
            }
        }

        static void forget(Context context, String extId) {
            synchronized (CACHE) {
                CACHE.remove(extId);
                DISMISSED.remove(extId);
                //noinspection ResultOfMethodCallIgnored
                file(context, extId).delete();
                //noinspection ResultOfMethodCallIgnored
                dismissedFile(context, extId).delete();
            }
        }

        private static void save(Context context, String extId, JSONArray list) {
            File target = file(context, extId);
            File tmp = new File(target.getParentFile(), target.getName() + ".tmp");
            byte[] bytes = list.toString().getBytes(StandardCharsets.UTF_8);
            try (FileOutputStream out = new FileOutputStream(tmp)) {
                out.write(bytes);
            } catch (IOException ignored) {
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
                return;
            }
            if (!tmp.renameTo(target)) {
                try (FileOutputStream out = new FileOutputStream(target)) {
                    out.write(bytes);
                } catch (IOException ignored) {
                }
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
            }
        }

        /**
         * Attaches briefly to every live context of the given extensions (all extension
         * targets when {@code only} is null) and records the replayed errors.
         */
        static void sweep(Context context, String only) {
            if (only != null && !SbxExtSettings.collectErrors(context, only)) return;
            JSONArray all;
            try {
                all = list();
            } catch (IOException e) {
                return;
            }
            for (int i = 0; i < all.length(); i++) {
                JSONObject t = all.optJSONObject(i);
                String u = t.optString("url");
                if (!u.startsWith("chrome-extension://") || u.length() < 51) continue;
                String extId = u.substring(19, 51);
                if (only != null && !only.equals(extId)) continue;
                if (!t.has("webSocketDebuggerUrl")) continue;
                if (!SbxExtSettings.collectErrors(context, extId)) continue;
                try (Ws ws = new Ws(t, 3000)) {
                    ws.socket.setSoTimeout(300);
                    int rtId = ws.nextId();
                    int logId = ws.nextId();
                    ws.send(rtId, "Runtime.enable", null);
                    ws.send(logId, "Log.enable", null);
                    boolean rtAck = false;
                    boolean logAck = false;
                    long end = System.currentTimeMillis() + 1500;
                    while (System.currentTimeMillis() < end) {
                        JSONObject m;
                        try {
                            m = new JSONObject(ws.recv());
                        } catch (IOException e) {
                            if (timedOut(e)) {
                                if (rtAck && logAck) break;
                                continue;
                            }
                            throw e;
                        }
                        int msgId = m.optInt("id", -1);
                        if (msgId == rtId) {
                            rtAck = true;
                            if (logAck) {
                                end = Math.min(end, System.currentTimeMillis() + 200);
                                ws.socket.setSoTimeout(200);
                            }
                            continue;
                        } else if (msgId == logId) {
                            logAck = true;
                            if (rtAck) {
                                end = Math.min(end, System.currentTimeMillis() + 200);
                                ws.socket.setSoTimeout(200);
                            }
                            continue;
                        }
                        String method = m.optString("method");
                        JSONObject p = m.optJSONObject("params");
                        if (p == null) continue;
                        if ("Runtime.consoleAPICalled".equals(method)) {
                            record(context, extId, u, consoleEntry(p));
                        } else if ("Runtime.exceptionThrown".equals(method)) {
                            record(context, extId, u, exceptionEntry(
                                    p.optJSONObject("exceptionDetails"), p.optDouble("timestamp", 0)));
                        } else if ("Log.entryAdded".equals(method)) {
                            record(context, extId, u, logEntry(p.optJSONObject("entry")));
                        }
                    }
                } catch (Throwable ignored) {
                    // A frozen tab or a worker that stopped meanwhile: try again next sweep.
                }
            }
        }

        /** A sweep of one extension on its own thread, at most every 3 s. */
        static void sweepSoon(Context context, String extId) {
            synchronized (LAST_SWEEP) {
                Long last = LAST_SWEEP.get(extId);
                long now = System.currentTimeMillis();
                if (last != null && now - last < 3000) return;
                LAST_SWEEP.put(extId, now);
            }
            new Thread(() -> sweep(context, extId), "sbx-errors").start();
        }

        /** Background sweeps every 20 s while developer mode is on and app is foregrounded. */
        static synchronized void watch(Context context) {
            if (watcher != null && watcher.isAlive()) return;
            final Context app = context.getApplicationContext();
            watcher = new Thread(() -> {
                android.app.ActivityManager.RunningAppProcessInfo info =
                        new android.app.ActivityManager.RunningAppProcessInfo();
                while (SbxPageBridge.devMode(app)) {
                    reapIdle();
                    android.app.ActivityManager.getMyMemoryState(info);
                    if (info.importance <= android.app.ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND) {
                        sweep(app, null);
                    }
                    try {
                        //noinspection BusyWait
                        Thread.sleep(20000);
                    } catch (InterruptedException e) {
                        return;
                    }
                }
            }, "sbx-errors-watch");
            watcher.setDaemon(true);
            watcher.start();
        }
    }

    // ---- HTTP / WebSocket over the local socket -------------------------------------------

    private static byte[] readFully(InputStream in, byte[] buf) throws IOException {
        int off = 0;
        while (off < buf.length) {
            int n = in.read(buf, off, buf.length - off);
            if (n < 0) break;
            off += n;
        }
        return off == buf.length ? buf : java.util.Arrays.copyOf(buf, off);
    }

    private static String readLine(InputStream in) throws IOException {
        byte[] buf = new byte[256];
        int len = 0;
        int c;
        while ((c = in.read()) >= 0) {
            if (c == '\n') break;
            if (c != '\r') {
                if (len >= 8192) throw new IOException("header line too long");
                if (len == buf.length) {
                    buf = java.util.Arrays.copyOf(buf, Math.min(8192, buf.length * 2));
                }
                buf[len++] = (byte) c;
            }
        }
        if (c < 0 && len == 0) throw new IOException("connection closed");
        return new String(buf, 0, len, StandardCharsets.ISO_8859_1);
    }

    private static String readHeaders(InputStream in, Map<String, String> headers)
            throws IOException {
        String status = readLine(in);
        String line;
        int count = 0;
        while (!(line = readLine(in)).isEmpty()) {
            if (++count > 64) throw new IOException("too many headers");
            int colon = line.indexOf(':');
            if (colon > 0) {
                headers.put(line.substring(0, colon).trim().toLowerCase(java.util.Locale.ROOT),
                        line.substring(colon + 1).trim());
            }
        }
        return status;
    }

    /** A minimal RFC 6455 client (text frames) on the DevTools socket, for one target. */
    static final class Ws implements AutoCloseable {
        final LocalSocket socket;
        private final InputStream in;
        private final OutputStream out;
        private int msgId = 1000;

        Ws(JSONObject target, int timeoutMs) throws IOException {
            String wsUrl = target.optString("webSocketDebuggerUrl", "");
            int slash = wsUrl.indexOf('/', "ws://".length());
            if (!wsUrl.startsWith("ws://") || slash < 0) {
                throw new IOException("target is not inspectable");
            }
            String path = wsUrl.substring(slash);
            for (int i = 0; i < path.length(); i++) {
                char ch = path.charAt(i);
                if (ch <= ' ' || ch == '\r' || ch == '\n') {
                    throw new IOException("invalid websocket path");
                }
            }
            socket = connect(timeoutMs);
            in = new java.io.BufferedInputStream(socket.getInputStream());
            out = socket.getOutputStream();
            byte[] nonce = new byte[16];
            RANDOM.nextBytes(nonce);
            // No Origin header: the DevTools server rejects browser origins (HTTP 403).
            out.write(("GET " + path + " HTTP/1.1\r\n"
                    + "Host: 127.0.0.1\r\nUpgrade: websocket\r\nConnection: Upgrade\r\n"
                    + "Sec-WebSocket-Key: " + android.util.Base64.encodeToString(nonce,
                    android.util.Base64.NO_WRAP) + "\r\nSec-WebSocket-Version: 13\r\n\r\n")
                    .getBytes(StandardCharsets.US_ASCII));
            out.flush();
            String status = readHeaders(in, new HashMap<>());
            if (!status.contains(" 101")) {
                close();
                throw new IOException("DevTools refused: " + status);
            }
        }

        synchronized int nextId() {
            return ++msgId;
        }

        void send(String method, JSONObject params) throws IOException {
            send(nextId(), method, params);
        }

        void send(int id, String method, JSONObject params) throws IOException {
            try {
                JSONObject m = new JSONObject().put("id", id).put("method", method);
                if (params != null) m.put("params", params);
                sendText(m.toString());
            } catch (org.json.JSONException e) {
                throw new IOException(e.toString());
            }
        }

        /** Sends a command and waits for its result, skipping events. */
        JSONObject call(String method, JSONObject params, int timeoutMs) throws IOException {
            int id = nextId();
            send(id, method, params);
            long end = System.currentTimeMillis() + timeoutMs;
            socket.setSoTimeout(timeoutMs);
            while (System.currentTimeMillis() < end) {
                try {
                    JSONObject m;
                    try {
                        m = new JSONObject(recv());
                    } catch (IOException e) {
                        if (timedOut(e)) continue;
                        throw e;
                    }
                    if (m.optInt("id", -1) != id) continue;
                    JSONObject error = m.optJSONObject("error");
                    if (error != null) throw new IOException(method + ": " + error.optString("message"));
                    return m.optJSONObject("result");
                } catch (org.json.JSONException e) {
                    throw new IOException(e.toString());
                }
            }
            throw new java.net.SocketTimeoutException(method + " timed out");
        }

        private synchronized void sendText(String text) throws IOException {
            sendFrame(0x1, text.getBytes(StandardCharsets.UTF_8));
        }

        private synchronized void sendFrame(int opcode, byte[] payload) throws IOException {
            ByteArrayOutputStream f = new ByteArrayOutputStream(payload.length + 14);
            f.write(0x80 | opcode);
            int n = payload.length;
            if (n < 126) {
                f.write(0x80 | n);
            } else if (n < 65536) {
                f.write(0x80 | 126);
                f.write(n >>> 8);
                f.write(n);
            } else {
                f.write(0x80 | 127);
                for (int i = 7; i >= 0; i--) f.write(i >= 4 ? 0 : (n >>> (8 * i)));
            }
            byte[] mask = new byte[4];
            RANDOM.nextBytes(mask);
            f.write(mask, 0, 4);
            for (int i = 0; i < n; i++) f.write(payload[i] ^ mask[i & 3]);
            out.write(f.toByteArray());
            out.flush();
        }

        /** The next complete text message. Answers pings; a close frame ends the stream. */
        String recv() throws IOException {
            ByteArrayOutputStream message = new ByteArrayOutputStream();
            while (true) {
                int b0 = readByte();
                int b1 = readByte();
                boolean fin = (b0 & 0x80) != 0;
                int opcode = b0 & 0x0f;
                long len = b1 & 0x7f;
                if (len == 126) {
                    len = (readByte() << 8) | readByte();
                } else if (len == 127) {
                    len = 0;
                    for (int i = 0; i < 8; i++) len = (len << 8) | readByte();
                }
                if (len < 0 || len > 16L * 1024 * 1024 || message.size() + len > 16L * 1024 * 1024) {
                    throw new IOException("frame too large");
                }
                byte[] mask = null;
                if ((b1 & 0x80) != 0) {
                    mask = new byte[4];
                    for (int i = 0; i < 4; i++) mask[i] = (byte) readByte();
                }
                byte[] payload = readFully(in, new byte[(int) len]);
                if (payload.length != len) throw new IOException("connection closed");
                if (mask != null) for (int i = 0; i < payload.length; i++) payload[i] ^= mask[i & 3];
                if (opcode == 0x8) throw new IOException("closed by the browser");
                if (opcode == 0x9) {
                    sendFrame(0xA, payload);
                    continue;
                }
                if (opcode == 0xA) continue;
                message.write(payload, 0, payload.length);
                if (fin) return message.toString("UTF-8");
            }
        }

        private int readByte() throws IOException {
            int b = in.read();
            if (b < 0) throw new IOException("connection closed");
            return b;
        }

        @Override
        public void close() {
            try {
                socket.close();
            } catch (IOException ignored) {
            }
        }
    }
}
