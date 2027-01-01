/*
 * [INPUT]: TrackSelector 的下載候選與 HTTP 回應
 * [OUTPUT]: 背景下載、格式解析與世代回呼
 * [POS]: 控制器與兩種字幕解析器的連接層
 * [PROTOCOL]: 变更时更新此头部，然后检查 CLAUDE.md
 */
package io.github.nekoouo.extension.netflix.dualsubs;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.zip.GZIPInputStream;

/**
 * Pure-Java background subtitle downloader with multi-CDN/profile fallback,
 * gzip, redirects, timeouts, and generation-token cancellation.
 */
public final class SubtitleDownloader {
    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 15_000;
    private static final int MAX_REDIRECTS = 5;
    private static final int MAX_BYTES = 8 * 1024 * 1024;

    public interface Callback {
        void onSuccess(int generation, String profile, SubtitleTimeline timeline);
        void onError(int generation, String reason);
    }

    interface Fetcher {
        String fetch(String url, int generation) throws IOException;
    }

    private final ExecutorService executor = Executors.newSingleThreadExecutor(new ThreadFactory() {
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "DualSubs-DL");
            t.setDaemon(true);
            return t;
        }
    });

    private final AtomicInteger currentGeneration = new AtomicInteger(0);

    public int nextGeneration() {
        return currentGeneration.incrementAndGet();
    }

    public int currentGeneration() {
        return currentGeneration.get();
    }

    public void cancelPending() {
        currentGeneration.incrementAndGet();
    }

    public void download(final int generation, final TrackSelector.DownloadCandidate candidate, final Callback callback) {
        if (candidate == null) {
            if (callback != null) {
                callback.onError(generation, "Invalid subtitle URL");
            }
            return;
        }
        download(generation, Collections.singletonList(candidate), callback);
    }

    public void download(final int generation, final List<TrackSelector.DownloadCandidate> candidates, final Callback callback) {
        if (candidates == null || candidates.isEmpty()) {
            if (callback != null) {
                callback.onError(generation, "No downloadable subtitle candidates");
            }
            return;
        }
        executor.execute(new Runnable() {
            @Override
            public void run() {
                downloadCandidatesSync(generation, candidates, new Fetcher() {
                    @Override
                    public String fetch(String url, int gen) throws IOException {
                        return fetchText(url, gen);
                    }
                }, callback);
            }
        });
    }

    void downloadCandidatesSync(
            int generation,
            List<TrackSelector.DownloadCandidate> candidates,
            Fetcher fetcher,
            Callback callback) {
        String lastError = "No valid subtitle candidates";
        for (int i = 0; i < candidates.size(); i++) {
            if (currentGeneration.get() != generation) {
                return;
            }
            TrackSelector.DownloadCandidate candidate = candidates.get(i);
            if (candidate == null || !TrackSelector.isValidSubtitleUrl(candidate.url)) {
                continue;
            }
            try {
                String payload = fetcher.fetch(candidate.url, generation);
                if (currentGeneration.get() != generation) {
                    return;
                }
                if (payload == null || payload.isEmpty()) {
                    lastError = "Empty subtitle payload (" + candidate.profile + ")";
                    DualSubsLog.w(lastError + ", trying next candidate");
                    continue;
                }
                SubtitleTimeline timeline = parseByProfile(candidate.profile, payload);
                if (currentGeneration.get() != generation) {
                    return;
                }
                if (timeline.isEmpty()) {
                    lastError = "No cues parsed (" + candidate.profile + ")";
                    DualSubsLog.w(lastError + ", trying next candidate");
                    continue;
                }
                if (callback != null) {
                    callback.onSuccess(generation, candidate.profile, timeline);
                }
                return;
            } catch (Exception e) {
                lastError = e.getMessage() == null ? "Download failed (" + candidate.profile + ")" : e.getMessage();
                DualSubsLog.w("Subtitle candidate failed (" + candidate.profile + "): " + lastError);
            }
        }
        if (callback != null && currentGeneration.get() == generation) {
            callback.onError(generation, lastError);
        }
    }

    private static SubtitleTimeline parseByProfile(String profile, String payload) {
        if (TrackSelector.PROFILE_WEBVTT.equalsIgnoreCase(profile)) {
            SubtitleTimeline vtt = WebVttParser.parse(payload);
            if (!vtt.isEmpty()) {
                return vtt;
            }
        }
        String trimmed = payload.trim();
        if (trimmed.startsWith("WEBVTT")
                || (trimmed.length() > 1 && trimmed.charAt(0) == '\uFEFF'
                && trimmed.substring(1).trim().startsWith("WEBVTT"))) {
            return WebVttParser.parse(payload);
        }
        return TtmlParser.parse(payload);
    }

    private String fetchText(String startUrl, int generation) throws IOException {
        String urlStr = startUrl;
        for (int redirect = 0; redirect <= MAX_REDIRECTS; redirect++) {
            if (currentGeneration.get() != generation) {
                return null;
            }
            HttpURLConnection conn = null;
            try {
                URL url = new URL(urlStr);
                conn = (HttpURLConnection) url.openConnection();
                conn.setInstanceFollowRedirects(false);
                conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
                conn.setReadTimeout(READ_TIMEOUT_MS);
                conn.setRequestProperty("Accept-Encoding", "gzip");
                conn.setRequestProperty("Accept", "text/vtt, application/ttml+xml, text/xml, */*");

                int code = conn.getResponseCode();
                if (code == HttpURLConnection.HTTP_MOVED_PERM
                        || code == HttpURLConnection.HTTP_MOVED_TEMP
                        || code == HttpURLConnection.HTTP_SEE_OTHER
                        || code == 307
                        || code == 308) {
                    String location = conn.getHeaderField("Location");
                    if (location == null || location.isEmpty()) {
                        throw new IOException("Redirect without Location header");
                    }
                    String nextStr = new URL(url, location).toString();
                    if (!TrackSelector.isValidSubtitleUrl(nextStr)) {
                        throw new IOException("Disallowed redirect URL scheme");
                    }
                    urlStr = nextStr;
                    continue;
                }
                if (code < 200 || code >= 300) {
                    throw new IOException("HTTP " + code);
                }

                String encoding = conn.getContentEncoding();
                InputStream raw = conn.getInputStream();
                InputStream in = (encoding != null && encoding.toLowerCase(Locale.US).contains("gzip"))
                        ? new GZIPInputStream(raw)
                        : raw;
                try {
                    ByteArrayOutputStream out = new ByteArrayOutputStream(16384);
                    byte[] buf = new byte[8192];
                    int total = 0;
                    int read;
                    while ((read = in.read(buf)) != -1) {
                        if (currentGeneration.get() != generation) {
                            return null;
                        }
                        total += read;
                        if (total > MAX_BYTES) {
                            throw new IOException("Subtitle file exceeds size limit");
                        }
                        out.write(buf, 0, read);
                    }
                    return out.toString("UTF-8");
                } finally {
                    try {
                        in.close();
                    } catch (IOException ignored) {
                    }
                }
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        }
        throw new IOException("Too many redirects");
    }
}
