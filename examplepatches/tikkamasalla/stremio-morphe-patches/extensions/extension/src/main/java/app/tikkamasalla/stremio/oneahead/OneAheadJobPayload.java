package app.tikkamasalla.stremio.oneahead;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * RL-14: the job Bundle to the :oneahead worker must stay small, so the growing row lists ride
 * one JSON file in the app's own storage (atomic temp + rename) and the message carries only the
 * file name plus the small header. The worker reads the file back; what it does with the data is
 * unchanged. Core is File/JSON/lists only (no android.*) so JVM self-tests run without the stub;
 * the Bundle adapters are thin and fail-soft on device.
 */
final class OneAheadJobPayload {
    static final int INLINE_LIMIT = 48 * 1024; // over this the lists ride the file (< 64 KB messages)
    static final int REFUSE_LIMIT = 256 * 1024; // a direct send over this is refused for the file
    static final long RETRY_WINDOW_MS = 2_000L; // death sooner after a job start gets one retry
    static final String KEY_FILE = "rl14file"; // Bundle key carrying the spilled file's name
    private static final String DIR = "jobpayloads", PREFIX = "rl14-";
    private static final long SWEEP_AFTER_MS = 24L * 60L * 60L * 1000L;
    /** Spilled string-list keys (transports stay inline: tiny, and needed if the file is lost). */
    static final String[] LIST_KEYS = {"dUrls", "dNames", "dTitles", "pwSeasonIds", "pwEps",
            "pwUrls", "pwNames", "pwCached", "pwSizes", "pUrls", "pNames", "pSizes"};
    private static final String K_AGE = "pwAgeMs", K_DUR = "pwMetaDur", K_NAME = "pwMetaName", K_COUNTS = "pwCounts";

    /** The large/growing half of the job message; small scalars stay in the Bundle. */
    static final class Data {
        final LinkedHashMap<String, ArrayList<String>> lists = new LinkedHashMap<String, ArrayList<String>>();
        boolean needIntro, needCredits;
        long pwAgeMs;
        double pwMetaDur;
        String pwMetaName = "";
        int[] pwCounts;
    }

    static int estimateBytes(Data d) { // parcel-ish size (strings ride the parcel as UTF-16)
        if (d == null) return 0;
        int n = 64 + strBytes(d.pwMetaName) + (d.pwCounts == null ? 4 : 16 + 4 * d.pwCounts.length) + 32;
        for (ArrayList<String> l : d.lists.values()) {
            n += 16;
            if (l != null) for (String s : l) n += strBytes(s);
        }
        return n;
    }

    private static int strBytes(String s) {
        return s == null ? 4 : 8 + 2 * s.length();
    }

    static boolean shouldSpill(int bytes) {
        return bytes < 0 || bytes > INLINE_LIMIT;
    }

    static boolean mustSpill(int bytes) {
        return bytes < 0 || bytes > REFUSE_LIMIT;
    }

    /** One retry, only for a fast death with nothing retried yet. Pure. */
    static boolean retryDue(long elapsedMs, boolean alreadyRetried) {
        return !alreadyRetried && elapsedMs >= 0 && elapsedMs < RETRY_WINDOW_MS;
    }

    static String sanitizeVid(String vid) { // file-safe stem of a video id (ids only, never a URL)
        StringBuilder b = new StringBuilder();
        String v = vid == null ? "" : vid;
        for (int i = 0; i < v.length(); i++) {
            char c = v.charAt(i);
            b.append((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') ? c : '_');
        }
        if (b.length() == 0) return "job";
        return b.length() > 64 ? b.substring(0, 64) : b.toString();
    }

    static File payloadDir(File storeDir) {
        return new File(storeDir, DIR);
    }

    /** Atomic write (temp file + rename) in the app's own storage; returns the bare name. Off-UI-thread. */
    static String write(File storeDir, String vid, Data d) throws IOException {
        File dir = payloadDir(storeDir);
        if (!dir.isDirectory() && !dir.mkdirs()) throw new IOException("no payload dir");
        sweep(dir);
        String name = PREFIX + sanitizeVid(vid) + "-" + System.currentTimeMillis()
                + "-" + (int) (Math.random() * 1_000_000) + ".json";
        byte[] body = toJson(d).getBytes(StandardCharsets.UTF_8);
        File tmp = new File(dir, name + ".tmp");
        FileOutputStream out = new FileOutputStream(tmp);
        try {
            out.write(body);
            out.getFD().sync();
        } finally {
            try { out.close(); } catch (IOException ignored) { /* rename decides */ }
        }
        if (!tmp.renameTo(new File(dir, name))) {
            tmp.delete();
            throw new IOException("rename failed");
        }
        return name;
    }

    static Data read(File storeDir, String name) { // null on any failure (fail-soft)
        try {
            if (storeDir == null || name == null || !name.startsWith(PREFIX) || name.contains("/")
                    || name.contains("\\") || name.contains("..")) return null;
            File f = new File(payloadDir(storeDir), name);
            long len = f.length();
            if (!f.isFile() || len <= 0 || len > 4 * 1024 * 1024) return null;
            byte[] body = new byte[(int) len];
            FileInputStream in = new FileInputStream(f);
            try {
                int off = 0;
                while (off < body.length) {
                    int got = in.read(body, off, body.length - off);
                    if (got <= 0) break;
                    off += got;
                }
                if (off != body.length) return null;
            } finally {
                try { in.close(); } catch (IOException ignored) { /* bytes decide */ }
            }
            return fromJson(new String(body, StandardCharsets.UTF_8));
        } catch (Throwable ignored) {
            return null;
        }
    }

    static void delete(File storeDir, String name) { // after the worker restored it; best-effort
        try {
            if (storeDir == null || name == null || !name.startsWith(PREFIX)) return;
            new File(payloadDir(storeDir), name).delete();
        } catch (Throwable ignored) { /* buildup is swept on the next spill */ }
    }

    private static void sweep(File dir) {
        try {
            long now = System.currentTimeMillis();
            File[] fs = dir.listFiles();
            if (fs == null) return;
            for (File f : fs) {
                String n = f.getName();
                if (n.startsWith(PREFIX) && (n.endsWith(".tmp") || now - f.lastModified() > SWEEP_AFTER_MS)) f.delete();
            }
        } catch (Throwable ignored) { /* sweep is optional */ }
    }

    private static String toJson(Data d) {
        JSONObject o = new JSONObject();
        try {
            JSONObject lists = new JSONObject();
            for (Map.Entry<String, ArrayList<String>> e : d.lists.entrySet()) {
                JSONArray a = new JSONArray();
                if (e.getValue() != null) for (String s : e.getValue()) a.put(s == null ? "" : s);
                lists.put(e.getKey(), a);
            }
            o.put("lists", lists);
            o.put("needIntro", d.needIntro);
            o.put("needCredits", d.needCredits);
            o.put(K_AGE, d.pwAgeMs);
            o.put(K_DUR, d.pwMetaDur);
            o.put(K_NAME, d.pwMetaName == null ? "" : d.pwMetaName);
            if (d.pwCounts != null) {
                JSONArray c = new JSONArray();
                for (int v : d.pwCounts) c.put(v);
                o.put(K_COUNTS, c);
            }
        } catch (Throwable ignored) { /* shadows never throw here */ }
        return o.toString();
    }

    private static Data fromJson(String body) {
        if (body == null || body.isEmpty()) return null;
        try {
            JSONObject o = new JSONObject(body);
            Data d = new Data();
            JSONObject lists = o.optJSONObject("lists");
            if (lists != null) {
                for (String k : LIST_KEYS) {
                    JSONArray a = lists.optJSONArray(k);
                    if (a == null) continue;
                    ArrayList<String> out = new ArrayList<String>(a.length());
                    for (int i = 0; i < a.length(); i++) out.add(a.optString(i, ""));
                    d.lists.put(k, out);
                }
            }
            d.needIntro = o.optBoolean("needIntro");
            d.needCredits = o.optBoolean("needCredits");
            d.pwAgeMs = o.optLong(K_AGE);
            d.pwMetaDur = o.optDouble(K_DUR);
            d.pwMetaName = o.optString(K_NAME, "");
            JSONArray c = o.optJSONArray(K_COUNTS);
            if (c != null) {
                d.pwCounts = new int[c.length()];
                for (int i = 0; i < c.length(); i++) d.pwCounts[i] = c.optInt(i);
            }
            return d;
        } catch (Throwable ignored) {
            return null;
        }
    }

    static int estimateBundleBytes(android.os.Bundle b) { // -1 when it cannot be measured
        try {
            if (b == null) return -1;
            int n = 64;
            for (String k : b.keySet()) {
                n += 8 + 2 * (k == null ? 0 : k.length());
                Object v;
                try { v = b.get(k); } catch (Throwable ignored) { continue; }
                n += valueBytes(v);
            }
            return n;
        } catch (Throwable ignored) {
            return -1;
        }
    }

    private static int valueBytes(Object v) {
        if (v instanceof String) return strBytes((String) v);
        if (v instanceof CharSequence) return 8 + 2 * v.toString().length();
        if (v instanceof ArrayList) {
            int n = 16;
            for (Object e : (ArrayList<?>) v) n += valueBytes(e);
            return n;
        }
        if (v instanceof String[]) {
            int n = 16;
            for (String s : (String[]) v) n += strBytes(s);
            return n;
        }
        if (v instanceof int[]) return 16 + 4 * ((int[]) v).length;
        if (v instanceof long[]) return 16 + 8 * ((long[]) v).length;
        if (v instanceof double[]) return 16 + 8 * ((double[]) v).length;
        if (v instanceof boolean[]) return 16 + ((boolean[]) v).length;
        if (v instanceof android.os.Bundle) return estimateBundleBytes((android.os.Bundle) v);
        return 16;
    }

    static String jobKindOf(android.os.Bundle job) { // playing / playing-audio / next
        try {
            if (job == null) return "next";
            if ("playing".equals(job.getString("kind"))) return "playing";
            if (job.getBoolean("playingAudio")) return "playing-audio";
            return "next";
        } catch (Throwable ignored) {
            return "next";
        }
    }

    static Data takeFromBundle(android.os.Bundle job) { // pulls the large lists out (transports stay)
        Data d = new Data();
        for (String k : LIST_KEYS) {
            try {
                ArrayList<String> l = job.getStringArrayList(k);
                if (l != null) d.lists.put(k, l);
            } catch (Throwable ignored) { /* that key simply stays inline */ }
        }
        if (d.lists.isEmpty()) return d;
        try { d.needIntro = job.getBoolean("needIntro"); } catch (Throwable ignored) { /* default */ }
        try { d.needCredits = job.getBoolean("needCredits"); } catch (Throwable ignored) { /* default */ }
        try { d.pwAgeMs = job.getLong(K_AGE); } catch (Throwable ignored) { d.pwAgeMs = 0L; }
        try { d.pwMetaDur = job.getDouble(K_DUR); } catch (Throwable ignored) { d.pwMetaDur = 0.0; }
        try { d.pwMetaName = job.getString(K_NAME); } catch (Throwable ignored) { d.pwMetaName = ""; }
        if (d.pwMetaName == null) d.pwMetaName = "";
        try { d.pwCounts = job.getIntArray(K_COUNTS); } catch (Throwable ignored) { d.pwCounts = null; }
        return d;
    }

    static void stripSpilled(android.os.Bundle job) {
        if (job == null) return;
        for (String k : LIST_KEYS) {
            try { job.remove(k); } catch (Throwable ignored) { /* best-effort */ }
        }
        for (String k : new String[]{"needIntro", "needCredits", K_AGE, K_DUR, K_NAME, K_COUNTS}) {
            try { job.remove(k); } catch (Throwable ignored) { /* best-effort */ }
        }
    }

    static boolean restoreIntoBundle(android.os.Bundle job, Data d) {
        if (job == null || d == null || d.lists.isEmpty()) return false;
        try {
            for (Map.Entry<String, ArrayList<String>> e : d.lists.entrySet()) {
                if (e.getValue() != null) job.putStringArrayList(e.getKey(), e.getValue());
            }
            job.putBoolean("needIntro", d.needIntro);
            job.putBoolean("needCredits", d.needCredits);
            job.putLong(K_AGE, d.pwAgeMs);
            job.putDouble(K_DUR, d.pwMetaDur);
            job.putString(K_NAME, d.pwMetaName == null ? "" : d.pwMetaName);
            if (d.pwCounts != null) job.putIntArray(K_COUNTS, d.pwCounts);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
