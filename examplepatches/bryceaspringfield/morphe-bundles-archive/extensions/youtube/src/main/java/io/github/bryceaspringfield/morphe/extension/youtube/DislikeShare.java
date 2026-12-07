package io.github.bryceaspringfield.morphe.extension.youtube;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import app.morphe.extension.shared.Logger;

final class DislikeShare {

    static final int MAX_CONCURRENT = 4;
    static final int DEFAULT_PERCENT = 30;
    static final int DEFAULT_MIN_VOTES = 50;
    private static final long WAIT_MS = 400;
    private static final long RETRY_MS = 600000;
    private static final int MAX_CACHED = 4000;
    private static final String RYD_VOTES = "https://returnyoutubedislikeapi.com/votes?videoId=";

    static final class Votes {
        final long likes;
        final long dislikes;

        Votes(long likes, long dislikes) {
            this.likes = likes;
            this.dislikes = dislikes;
        }
    }

    private static final Votes ABSENT = new Votes(-1, -1);

    private static final ExecutorService POOL = Executors.newFixedThreadPool(MAX_CONCURRENT);
    private static final Map<String, Future<Votes>> PENDING = new ConcurrentHashMap<>();
    private static final Map<String, Long> FAILED_AT = new ConcurrentHashMap<>();
    private static final Map<String, Votes> CACHE = Collections.synchronizedMap(
            new LinkedHashMap<String, Votes>(256, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Votes> e) {
                    return size() > MAX_CACHED;
                }
            });

    private DislikeShare() {
    }

    static boolean hide(long likes, long dislikes, int percent, int minVotes) {
        long total = likes + dislikes;
        return total > 0 && total >= minVotes && percent >= 0 && dislikes * 100L >= percent * total;
    }

    static int parsePercent(String value) {
        try {
            int p = Integer.parseInt(value.trim());
            return Math.max(1, Math.min(100, p));
        } catch (NumberFormatException e) {
            return DEFAULT_PERCENT;
        }
    }

    static int parseMinVotes(String value) {
        try {
            int m = Integer.parseInt(value.trim());
            return Math.max(0, m);
        } catch (NumberFormatException e) {
            return DEFAULT_MIN_VOTES;
        }
    }

    static boolean hidden(String videoId) {
        if (videoId == null || !XSettings.HIDE_DISLIKE_SHARE.get()) return false;
        Votes v = lookup(videoId);
        if (v == null || v == ABSENT) return false;
        int percent = parsePercent(XSettings.DISLIKE_SHARE_PERCENT.get());
        int minVotes = parseMinVotes(XSettings.DISLIKE_SHARE_MIN_VOTES.get());
        boolean out = hide(v.likes, v.dislikes, percent, minVotes);
        if (XSettings.DEBUG.get()) {
            Logger.printDebug(() -> "YouTube Extras: dislike share " + videoId + " likes " + v.likes
                    + " dislikes " + v.dislikes + " percent " + percent + " min " + minVotes
                    + " -> " + (out ? "hidden" : "shown"));
        }
        return out;
    }

    private static Votes lookup(String videoId) {
        Votes c = CACHE.get(videoId);
        if (c != null) return c;
        Long failed = FAILED_AT.get(videoId);
        if (failed != null && System.currentTimeMillis() - failed < RETRY_MS) return null;
        Future<Votes> f = PENDING.computeIfAbsent(videoId, id -> POOL.submit(() -> {
            try {
                return fetch(id);
            } finally {
                PENDING.remove(id);
            }
        }));
        try {
            return f.get(WAIT_MS, TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            return null;
        }
    }

    private static Votes fetch(String videoId) {
        try {
            HttpURLConnection c = (HttpURLConnection) new URL(RYD_VOTES + videoId).openConnection();
            c.setConnectTimeout(5000);
            c.setReadTimeout(8000);
            c.setRequestProperty("User-Agent", "Morphe");
            int code = c.getResponseCode();
            if (code == 404) {
                CACHE.put(videoId, ABSENT);
                return ABSENT;
            }
            if (code < 400) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                try (InputStream in = c.getInputStream()) {
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                }
                JSONObject j = new JSONObject(out.toString(StandardCharsets.UTF_8.name()));
                long likes = j.optLong("likes", -1);
                long dislikes = j.optLong("dislikes", -1);
                if (likes >= 0 && dislikes >= 0) {
                    Votes v = new Votes(likes, dislikes);
                    CACHE.put(videoId, v);
                    return v;
                }
            }
            FAILED_AT.put(videoId, System.currentTimeMillis());
            Logger.printDebug(() -> "YouTube Extras: dislike share " + videoId + " answered " + code);
            return null;
        } catch (Exception e) {
            FAILED_AT.put(videoId, System.currentTimeMillis());
            Logger.printDebug(() -> "YouTube Extras: dislike share " + videoId + " failed: " + e);
            return null;
        }
    }
}
