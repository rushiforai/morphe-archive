package app.morphe.extension.twitter.patches;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import app.morphe.extension.shared.Utils;

@SuppressWarnings("unused")
public final class CountryFilter {
    private static final String TAG = "PikoCountry";
    private static final String CONFIG_NAME = "country_filter.json";
    private static final String PREFS_NAME = "piko_country_cache";
    private static final String UNKNOWN = "?";
    private static final long MIN_GAP_MS = 3_000;
    private static final int MAX_PENDING = 300;

    private static final String CLS_I0 = "com.twitter.model.core.i0";
    private static final String CLS_CORE_B = "com.twitter.model.core.b";
    private static final String CLS_L0 = "com.twitter.model.core.l0";

    private static volatile boolean loaded = false;
    private static boolean enabled = false;
    private static final Set<String> blocked = new HashSet<>();
    private static String bearer, authToken, ct0;
    private static String queryId = "TzOG2twZEfhr9KmClvVVqA";

    private static final Map<String, String> cache = new ConcurrentHashMap<>();
    private static final Set<String> pending = ConcurrentHashMap.newKeySet();
    private static final java.util.concurrent.LinkedBlockingDeque<String> queue = new java.util.concurrent.LinkedBlockingDeque<>();
    private static volatile boolean workerStarted = false;
    private static boolean strict = false;
    private static boolean strictEverywhere = false;
    private static volatile long pausedUntil = 0;
    private static long lastRequest = 0;
    private static SharedPreferences prefs;

    private CountryFilter() {}

    public static boolean shouldHide(Object entry) {
        try {
            load();
            if (!enabled || entry == null) return false;

            if (!entry.getClass().getName().endsWith("JsonTimelineModuleItem")) {
                Object module = findFieldValue(entry, "JsonTimelineModule");
                if (module != null) return pruneModule(module);
            }

            for (String name : authorsOf(entry)) {
                String key = name.toLowerCase(Locale.ROOT);
                String country = cache.get(key);
                if (country == null) {
                    enqueue(key);
                    if (strict && strictScope(entry)) { rememberHidden(entry); return true; }
                } else if (blocked.contains(country.toLowerCase(Locale.ROOT))) {
                    Log.d(TAG, "hide @" + name + " (" + country + ")");
                    rememberHidden(entry);
                    return true;
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "shouldHide", t);
        }
        return false;
    }

    private static final Set<String> hiddenIds = java.util.Collections.newSetFromMap(
            new java.util.LinkedHashMap<String, Boolean>(256, 0.75f, false) {
                @Override protected boolean removeEldestEntry(Map.Entry<String, Boolean> e) { return size() > 5000; }
            });
    private static final java.util.regex.Pattern TWEET_ID = java.util.regex.Pattern.compile("tweet-(\\d+)$");
    private static int pruneLogs = 0;

    private static void rememberHidden(Object entry) {
        try {
            Object idObj = getField(entry, "a");
            if (idObj instanceof String) {
                java.util.regex.Matcher m = TWEET_ID.matcher((String) idObj);
                if (m.find()) synchronized (hiddenIds) { hiddenIds.add(m.group(1)); }
            }
            Object item = findFieldValue(entry, "JsonTimelineItem");
            Object content = item == null ? null : getField(item, "a");
            Object model = content == null ? null : getField(content, "a");
            if (model != null && model.getClass().getName().equals(CLS_R4)) {
                Object id = getField(model, "a");
                if (id instanceof String) synchronized (hiddenIds) { hiddenIds.add((String) id); }
            }
        } catch (Throwable ignored) {}
    }

    private static boolean pruneModule(Object module) {
        synchronized (hiddenIds) { if (hiddenIds.isEmpty()) return false; }
        boolean rootHidden = false;
        int removed = 0;
        try {
            List<Object> level = new ArrayList<>();
            level.add(module);
            Set<Object> seen = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
            for (int depth = 0; depth <= 3 && !level.isEmpty(); depth++) {
                List<Object> next = new ArrayList<>();
                for (Object o : level) {
                    if (o == null || !seen.add(o)) continue;
                    if (o instanceof List) {
                        List<?> list = (List<?>) o;
                        if (list.isEmpty()) continue;
                        Object first = list.get(0);
                        if (first instanceof String || first instanceof Long) {
                            boolean isHidden;
                            synchronized (hiddenIds) { isHidden = hiddenIds.contains(String.valueOf(first)); }
                            if (isHidden) rootHidden = true;
                            try {
                                java.util.Iterator<?> it = list.iterator();
                                while (it.hasNext()) {
                                    Object v = it.next();
                                    boolean h;
                                    synchronized (hiddenIds) { h = hiddenIds.contains(String.valueOf(v)); }
                                    if (h) { it.remove(); removed++; }
                                }
                            } catch (UnsupportedOperationException ignored) {}
                        } else {
                            for (Object v : list) if (v != null) next.add(v);
                        }
                        continue;
                    }
                    if (!o.getClass().getName().startsWith("com.twitter.")) continue;
                    Class<?> c = o.getClass();
                    while (c != null && c != Object.class) {
                        for (Field f : c.getDeclaredFields()) {
                            if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
                            f.setAccessible(true);
                            Object v = f.get(o);
                            if (v != null) next.add(v);
                        }
                        c = c.getSuperclass();
                    }
                }
                level = next;
            }
        } catch (Throwable t) {
            Log.e(TAG, "pruneModule", t);
        }
        if ((removed > 0 || rootHidden) && pruneLogs < 30) {
            pruneLogs++;
            Log.d(TAG, "thread: removed " + removed + " hidden ids" + (rootHidden ? ", whole thread hidden" : ""));
        }
        return rootHidden;
    }
    private static int scopeLogs = 0;

    private static boolean strictScope(Object entry) {
        try {
            Object idObj = getField(entry, "a");
            String id = idObj instanceof String ? (String) idObj : "";
            if (strictEverywhere) return true; boolean moduleItem = entry.getClass().getName().endsWith("JsonTimelineModuleItem");
            boolean scoped = moduleItem ? id.startsWith("home-") : id.startsWith("tweet-");
            if (scopeLogs < 15) { scopeLogs++; Log.d(TAG, "scope " + (moduleItem ? "item " : "entry ") + id + " strict=" + scoped); }
            return scoped;
        } catch (Throwable t) {
            return false;
        }
    }

    private static final String CLS_Q = "com.twitter.model.timeline.urt.q";
    private static final String CLS_R4 = "com.twitter.model.timeline.urt.r4";
    private static final String CLS_USER = "com.twitter.model.core.z";

    private static int dbg = 0;

    private static void dbg(String msg) {
        if (dbg < 40) { dbg++; Log.d(TAG, "dbg " + msg); }
    }

    private static String cn(Object o) {
        return o == null ? "null" : o.getClass().getName();
    }

    private static List<String> authorsOf(Object entry) throws Exception {
        List<String> out = new ArrayList<>();
        Object item = findFieldValue(entry, "JsonTimelineItem");
        if (item == null) return out;
        Object content = getField(item, "a");
        if (content == null) return out;

        Object coreB = null;
        if (content.getClass().getName().endsWith("JsonTimelineTweet")) {
            Object results = getField(content, "a");
            if (results != null) coreB = coreTweet(results);
        } else {
            Object model = getField(content, "a");
            if (model == null || !model.getClass().getName().equals(CLS_R4)) return out;
            Object id = getField(model, "a");
            if (!(id instanceof String) || ((String) id).isEmpty()) return out;
            coreB = tweetById((String) id);
            if (coreB == null) { dbg("no tweet for id " + id); return out; }
        }
        if (coreB == null) return out;

        addScreenName(coreB, out);
        Object inner = getField(coreB, coreB.getClass().getName().equals(CLS_CORE_B) ? "d" : "f");
        if (inner != null && !inner.getClass().getName().startsWith(CLS_I0)) inner = null;
        if (inner != null) {
            Object innerB = invokeStatic(CLS_I0, "b", inner);
            if (innerB != null && innerB.getClass().getName().equals(CLS_CORE_B)) addScreenName(innerB, out);
        }
        dbg("authors=" + out);
        return out;
    }

    private static Object tweetById(String id) {
        try {
            Class<?> q = Class.forName(CLS_Q);
            for (Field sf : q.getDeclaredFields()) {
                if (!Modifier.isStatic(sf.getModifiers())) continue;
                sf.setAccessible(true);
                Object holder = sf.get(null);
                if (holder instanceof ThreadLocal) holder = ((ThreadLocal<?>) holder).get();
                if (holder == null) continue;
                Object v = mapLookup(holder, id);
                if (v != null) return v;
            }
        } catch (Throwable t) {
            dbg("tweetById " + t);
        }
        return null;
    }

    private static Object mapLookup(Object holder, String id) throws Exception {
        Class<?> c = holder.getClass();
        while (c != null && c != Object.class) {
            for (Field f : c.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
                f.setAccessible(true);
                Object v = f.get(holder);
                Object hit = null;
                if (v instanceof Map) {
                    hit = ((Map<?, ?>) v).get(id);
                } else if (v != null && v.getClass().getName().startsWith("com.twitter.util.collection")) {
                    Class<?> bc = v.getClass();
                    while (bc != null && bc != Object.class && hit == null) {
                        for (Field bf : bc.getDeclaredFields()) {
                            if (Modifier.isStatic(bf.getModifiers())) continue;
                            bf.setAccessible(true);
                            Object inner = bf.get(v);
                            if (inner instanceof Map) {
                                hit = ((Map<?, ?>) inner).get(id);
                                if (hit != null) break;
                            }
                        }
                        bc = bc.getSuperclass();
                    }
                }
                if (hit != null && hit.getClass().getName().startsWith(CLS_CORE_B)) return hit;
            }
            c = c.getSuperclass();
        }
        return null;
    }

    private static Object findUser(Object root, int maxDepth) throws Exception {
        List<Object> level = new ArrayList<>();
        level.add(root);
        Set<Object> seen = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        for (int depth = 0; depth <= maxDepth && !level.isEmpty(); depth++) {
            List<Object> next = new ArrayList<>();
            for (Object o : level) {
                if (o == null || !seen.add(o)) continue;
                if (o.getClass().getName().equals(CLS_USER)) return o;
                String n = o.getClass().getName();
                if (!n.startsWith("com.twitter.")) continue;
                Class<?> c = o.getClass();
                while (c != null && c != Object.class) {
                    for (Field f : c.getDeclaredFields()) {
                        if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
                        f.setAccessible(true);
                        Object v = f.get(o);
                        if (v != null) next.add(v);
                    }
                    c = c.getSuperclass();
                }
            }
            level = next;
        }
        return null;
    }

    private static Object coreTweet(Object results) {
        try {
            Object i0 = invokeStatic(CLS_I0, "c", results);
            if (i0 != null) {
                Object b = invokeStatic(CLS_I0, "b", i0);
                if (b != null && b.getClass().getName().equals(CLS_CORE_B)) return b;
            }
        } catch (Throwable ignored) {}
        try {
            Method j = results.getClass().getMethod("j");
            Object l0 = j.invoke(results);
            if (l0 != null && l0.getClass().getName().equals(CLS_L0)) {
                Object b = getField(l0, "a");
                if (b != null && b.getClass().getName().equals(CLS_CORE_B)) return b;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static final String CLS_K1 = "com.twitter.model.core.entity.k1";

    private static void addScreenName(Object tweet, List<String> out) throws Exception {
        Object z = null;
        if (tweet.getClass().getName().equals(CLS_CORE_B)) {
            Object d = getField(tweet, "f");
            if (d != null) z = getField(d, "F");
        }
        if (z == null || !z.getClass().getName().equals(CLS_USER)) z = findUser(tweet, 3);
        if (z != null) {
            Object name = getField(z, "b");
            if (name instanceof String && !((String) name).isEmpty()) { out.add((String) name); return; }
        }
        Object k1 = getField(tweet, "a");
        if (k1 != null && k1.getClass().getName().equals(CLS_K1)) {
            String name = screenFromUser(k1);
            if (name != null) { out.add(name); return; }
        }
        builderDump(tweet, k1);
    }

    private static volatile Field k1NameField;

    private static String screenFromUser(Object k1) {
        try {
            Field f = k1NameField;
            if (f != null) {
                Object v = f.get(k1);
                return v instanceof String ? (String) v : null;
            }
            String s = String.valueOf(k1);
            for (String key : new String[]{"screenName=", "username=", "userName=", "screen_name="}) {
                int i = s.indexOf(key);
                if (i < 0) continue;
                int st = i + key.length();
                int en = st;
                while (en < s.length() && (Character.isLetterOrDigit(s.charAt(en)) || s.charAt(en) == '_')) en++;
                String name = s.substring(st, en);
                if (name.isEmpty()) continue;
                Class<?> c = k1.getClass();
                while (c != null && c != Object.class && k1NameField == null) {
                    for (Field kf : c.getDeclaredFields()) {
                        if (Modifier.isStatic(kf.getModifiers()) || kf.getType() != String.class) continue;
                        kf.setAccessible(true);
                        if (name.equals(kf.get(k1))) { k1NameField = kf; Log.i(TAG, "user name field: " + kf.getName()); break; }
                    }
                    c = c.getSuperclass();
                }
                return name;
            }
        } catch (Throwable t) {
            dbg("screenFromUser " + t);
        }
        return null;
    }

    private static int builderDumps = 0;

    private static void builderDump(Object tweet, Object k1) {
        if (builderDumps >= 2) return;
        builderDumps++;
        try {
            logLong("tweetobj " + cn(tweet) + " :: " + dumpVals(tweet));
            Object g = getField(tweet, "g");
            if (g != null) logLong("tweet.g " + cn(g) + " :: " + dumpVals(g));
            if (k1 != null) {
                logLong("k1 " + dumpVals(k1));
                logLong("k1.toString " + k1);
            }
        } catch (Throwable t) {
            Log.e(TAG, "builderDump", t);
        }
    }

    private static void logLong(String s) {
        for (int i = 0; i < s.length(); i += 900) Log.d(TAG, s.substring(i, Math.min(s.length(), i + 900)));
    }

    private static String val(Object v) {
        if (v == null) return "null";
        if (v instanceof String || v instanceof Number || v instanceof Boolean) return cn(v) + "=" + v;
        return cn(v);
    }

    private static String dumpVals(Object o) {
        StringBuilder sb = new StringBuilder();
        try {
            Class<?> c = o.getClass();
            while (c != null && c != Object.class) {
                for (Field f : c.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers())) continue;
                    f.setAccessible(true);
                    sb.append(f.getName()).append("=").append(val(f.get(o))).append(" | ");
                }
                c = c.getSuperclass();
            }
        } catch (Throwable t) { sb.append(t); }
        return sb.toString();
    }

    private static final String CLOUD_URL = "https://x-posed-cache.xaitax.workers.dev/lookup?users=";
    private static final java.util.regex.Pattern SCREEN_NAME =
            java.util.regex.Pattern.compile("\"screen_name\"\\s*:\\s*\"([A-Za-z0-9_]{1,15})\"");
    private static final java.util.ArrayDeque<Long> cloudCalls = new java.util.ArrayDeque<>();
    private static volatile long cloudBackoffUntil = 0;
    private static int prefetchLogs = 0;

    public static InputStream prefetch(InputStream in) throws java.io.IOException {
        if (in == null) return null;
        java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        byte[] buf = new byte[16384];
        int n;
        while ((n = in.read(buf)) != -1) bos.write(buf, 0, n);
        in.close();
        byte[] data = bos.toByteArray();
        try {
            load();
            if (enabled && android.os.Looper.myLooper() != android.os.Looper.getMainLooper()) {
                String body = new String(data, "UTF-8");
                if (body.indexOf("\"screen_name\"") >= 0) prefetchNames(body);
            }
        } catch (Throwable t) {
            Log.e(TAG, "prefetch", t);
        }
        return new java.io.ByteArrayInputStream(data);
    }

    private static void prefetchNames(String body) {
        java.util.LinkedHashSet<String> unknown = new java.util.LinkedHashSet<>();
        java.util.regex.Matcher m = SCREEN_NAME.matcher(body);
        int total = 0;
        while (m.find()) {
            total++;
            String key = m.group(1).toLowerCase(Locale.ROOT);
            if (!cache.containsKey(key)) unknown.add(key);
        }
        if (unknown.isEmpty()) return;
        List<String> list = new ArrayList<>(unknown);
        int hits = 0;
        for (int i = 0; i < list.size() && i < 300; i += 100) {
            List<String> batch = list.subList(i, Math.min(list.size(), i + 100));
            hits += cloudLookup(batch);
        }
        for (String name : list) {
            if (!cache.containsKey(name)) enqueue(name);
        }
        if (prefetchLogs < 30) {
            prefetchLogs++;
            Log.d(TAG, "prefetch: " + total + " names, " + list.size() + " unknown, community hits " + hits);
        }
    }

    private static synchronized boolean cloudAllowed() {
        long now = System.currentTimeMillis();
        if (now < cloudBackoffUntil) return false;
        while (!cloudCalls.isEmpty() && now - cloudCalls.peekFirst() > 60_000) cloudCalls.pollFirst();
        if (cloudCalls.size() >= 25) return false;
        cloudCalls.addLast(now);
        return true;
    }

    private static int cloudLookup(List<String> batch) {
        if (batch.isEmpty() || !cloudAllowed()) return 0;
        try {
            StringBuilder q = new StringBuilder();
            for (String b : batch) { if (q.length() > 0) q.append(','); q.append(b); }
            HttpURLConnection c = (HttpURLConnection) new URL(CLOUD_URL + q).openConnection();
            c.setConnectTimeout(2_500);
            c.setReadTimeout(3_000);
            c.setRequestProperty("Accept", "application/json");
            int code = c.getResponseCode();
            if (code != 200) {
                Log.w(TAG, "community cache HTTP " + code);
                cloudBackoffUntil = System.currentTimeMillis() + 60_000;
                return 0;
            }
            JSONObject json = new JSONObject(readAll(c.getInputStream()));
            JSONObject results = json.optJSONObject("results");
            if (results == null) return 0;
            int hits = 0;
            java.util.Iterator<String> it = results.keys();
            while (it.hasNext()) {
                String user = it.next();
                JSONObject info = results.optJSONObject(user);
                if (info == null) continue;
                String loc = info.optString("l", "").trim();
                if (loc.isEmpty() || loc.length() > 100 || "null".equals(loc)) continue;
                store(user.toLowerCase(Locale.ROOT), loc);
                hits++;
            }
            return hits;
        } catch (Throwable t) {
            Log.w(TAG, "community cache failed: " + t);
            cloudBackoffUntil = System.currentTimeMillis() + 30_000;
            return 0;
        }
    }

    private static void enqueue(String screenName) {
        if (authToken == null || !pending.add(screenName)) return;
        queue.offerFirst(screenName);
        while (queue.size() > MAX_PENDING) {
            String old = queue.pollLast();
            if (old != null) pending.remove(old);
        }
        startWorker();
    }

    private static synchronized void startWorker() {
        if (workerStarted) return;
        workerStarted = true;
        Thread t = new Thread(() -> {
            while (true) {
                String name = null;
                try {
                    name = queue.takeFirst();
                    long now = System.currentTimeMillis();
                    if (now < pausedUntil) Thread.sleep(pausedUntil - now);
                    long gap = System.currentTimeMillis() - lastRequest;
                    if (gap < MIN_GAP_MS) Thread.sleep(MIN_GAP_MS - gap);
                    lastRequest = System.currentTimeMillis();
                    String country = fetchCountry(name);
                    if (country != null) store(name, country);
                } catch (Throwable t2) {
                    Log.e(TAG, "lookup @" + name, t2);
                } finally {
                    if (name != null) pending.remove(name);
                }
            }
        }, "PikoCountryLookup");
        t.setDaemon(true);
        t.start();
    }

    private static String fetchCountry(String screenName) throws Exception {
        String vars = URLEncoder.encode("{\"screenName\":\"" + screenName + "\"}", "UTF-8");
        URL url = new URL("https://x.com/i/api/graphql/" + queryId + "/AboutAccountQuery?variables=" + vars);
        HttpURLConnection c = (HttpURLConnection) url.openConnection();
        c.setConnectTimeout(10_000);
        c.setReadTimeout(10_000);
        c.setRequestProperty("authorization", bearer.startsWith("Bearer ") ? bearer : "Bearer " + bearer);
        c.setRequestProperty("x-csrf-token", ct0);
        c.setRequestProperty("cookie", "auth_token=" + authToken + "; ct0=" + ct0);
        c.setRequestProperty("x-twitter-active-user", "yes");
        c.setRequestProperty("x-twitter-auth-type", "OAuth2Session");
        c.setRequestProperty("content-type", "application/json");
        c.setRequestProperty("user-agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0 Safari/537.36");

        int code = c.getResponseCode();
        String remaining = c.getHeaderField("x-rate-limit-remaining");
        String reset = c.getHeaderField("x-rate-limit-reset");

        if (code == 429 || (remaining != null && Integer.parseInt(remaining) <= 1)) {
            long until = reset != null ? Long.parseLong(reset) * 1000L : System.currentTimeMillis() + 15 * 60_000L;
            pausedUntil = until + 2_000;
            Log.w(TAG, "rate limit, pause until " + pausedUntil);
            if (code == 429) return null;
        }
        if (code != 200) {
            Log.w(TAG, "HTTP " + code + " for @" + screenName);
            return null;
        }

        JSONObject json = new JSONObject(readAll(c.getInputStream()));
        JSONObject result = json.optJSONObject("data") == null ? null
                : json.getJSONObject("data").optJSONObject("user_result_by_screen_name");
        result = result == null ? null : result.optJSONObject("result");
        JSONObject about = result == null ? null : result.optJSONObject("about_profile");
        String country = about == null ? "" : about.optString("account_based_in", "");
        Log.d(TAG, "@" + screenName + " -> " + (country.isEmpty() ? UNKNOWN : country));
        return country.isEmpty() ? UNKNOWN : country;
    }

    private static void store(String screenName, String country) {
        cache.put(screenName, country);
        if (prefs != null) prefs.edit().putString(screenName, country).apply();
    }

    private static synchronized void load() {
        if (loaded) return;
        loaded = true;
        try {
            Context ctx = Utils.getContext();
            if (ctx == null) { loaded = false; return; }
            prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            for (Map.Entry<String, ?> e : prefs.getAll().entrySet()) {
                if (e.getValue() instanceof String) cache.put(e.getKey(), (String) e.getValue());
            }

            File f = new File(ctx.getExternalFilesDir(null), CONFIG_NAME);
            if (!f.exists()) {
                Log.w(TAG, "config missing: " + f.getAbsolutePath());
                return;
            }
            JSONObject cfg = new JSONObject(readAll(new java.io.FileInputStream(f)));
            JSONArray arr = cfg.optJSONArray("blocked");
            if (arr != null) {
                for (int i = 0; i < arr.length(); i++) blocked.add(arr.getString(i).trim().toLowerCase(Locale.ROOT));
            }
            bearer = cfg.optString("bearer", null);
            authToken = cfg.optString("auth_token", null);
            ct0 = cfg.optString("ct0", null);
            queryId = cfg.optString("query_id", queryId);
            strict = cfg.optBoolean("strict", false);
            strictEverywhere = cfg.optBoolean("strict_everywhere", false);
            if (bearer == null || bearer.isEmpty() || ct0 == null || ct0.isEmpty()) authToken = null;
            enabled = !blocked.isEmpty();
            Log.i(TAG, "loaded: " + blocked.size() + " blocked, " + cache.size() + " cached, lookups "
                    + (authToken != null ? "on" : "OFF") + ", strict " + (strict ? "on" : "off"));
        } catch (Throwable t) {
            Log.e(TAG, "load", t);
        }
    }

    private static Object getField(Object obj, String name) throws Exception {
        Class<?> c = obj.getClass();
        while (c != null) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(obj);
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            }
        }
        return null;
    }

    private static Object findFieldValue(Object obj, String classSuffix) throws Exception {
        Class<?> c = obj.getClass();
        while (c != null) {
            for (Field f : c.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
                f.setAccessible(true);
                Object v = f.get(obj);
                if (v != null && v.getClass().getName().endsWith(classSuffix)) return v;
            }
            c = c.getSuperclass();
        }
        return null;
    }

    private static final Map<String, Method> methodCache = new ConcurrentHashMap<>();

    private static Object invokeStatic(String cls, String name, Object arg) throws Exception {
        String key = cls + "#" + name + "#" + arg.getClass().getName();
        Method m = methodCache.get(key);
        if (m == null) {
            for (Method cand : Class.forName(cls).getDeclaredMethods()) {
                if (cand.getName().equals(name) && Modifier.isStatic(cand.getModifiers())
                        && cand.getParameterTypes().length == 1
                        && cand.getParameterTypes()[0].isInstance(arg)) {
                    m = cand;
                    break;
                }
            }
            if (m == null) return null;
            m.setAccessible(true);
            methodCache.put(key, m);
        }
        return m.invoke(null, arg);
    }

    private static String readAll(InputStream in) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(in, "UTF-8"))) {
            String line;
            while ((line = r.readLine()) != null) sb.append(line);
        }
        return sb.toString();
    }
}