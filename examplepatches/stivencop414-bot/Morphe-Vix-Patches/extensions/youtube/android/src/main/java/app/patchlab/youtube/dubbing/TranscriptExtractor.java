package app.patchlab.youtube.dubbing;

import android.util.Xml;

import org.json.JSONArray;
import org.json.JSONObject;
import org.xmlpull.v1.XmlPullParser;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Extracts video metadata and timed caption segments directly from YouTube Innertube
 * (`ANDROID` client timedtext XML format="3"), merging overlapping ASR rolling windows
 * into clean sentence-level slots suitable for literal Spanish dubbing.
 *
 * Also checks whether a video already exposes a native/auto-dubbed Spanish audio track
 * so PatchLab can avoid unnecessary API calls.
 */
public final class TranscriptExtractor {
    private static final String INNERTUBE_PLAYER_URL =
            "https://www.youtube.com/youtubei/v1/player?prettyPrint=false";
    private static final String CLIENT_VERSION = "21.51.370";
    private static final String USER_AGENT =
            "com.google.android.youtube/" + CLIENT_VERSION + " (Linux; U; Android 14)";
    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 18_000;

    public static final class CaptionSegment {
        public final long startMs;
        public final long endMs;
        public final String text;

        public CaptionSegment(long startMs, long endMs, String text) {
            this.startMs = startMs;
            this.endMs = endMs;
            this.text = text;
        }

        public long durationMs() {
            return Math.max(800L, endMs - startMs);
        }
    }

    public static final class VideoTranscript {
        public final String videoId;
        public final String title;
        public final String author;
        public final String description;
        public final long lengthSeconds;
        public final String sourceLang;
        public final boolean hasNativeSpanishAudio;
        public final boolean isAsr;
        public final String fallbackAudioUrl;
        public final String fallbackAudioMime;
        public final String tlangEsUrl;
        public final String playabilityStatus;
        public final String playabilityReason;
        public final List<CaptionSegment> segments;

        public VideoTranscript(
                String videoId, String title, String author, String description,
                long lengthSeconds, String sourceLang, boolean hasNativeSpanishAudio,
                boolean isAsr, String fallbackAudioUrl, String fallbackAudioMime,
                List<CaptionSegment> segments) {
            this(videoId, title, author, description, lengthSeconds, sourceLang,
                    hasNativeSpanishAudio, isAsr, fallbackAudioUrl, fallbackAudioMime,
                    null, "OK", "", segments);
        }

        public VideoTranscript(
                String videoId, String title, String author, String description,
                long lengthSeconds, String sourceLang, boolean hasNativeSpanishAudio,
                boolean isAsr, String fallbackAudioUrl, String fallbackAudioMime,
                String tlangEsUrl, List<CaptionSegment> segments) {
            this(videoId, title, author, description, lengthSeconds, sourceLang,
                    hasNativeSpanishAudio, isAsr, fallbackAudioUrl, fallbackAudioMime,
                    tlangEsUrl, "OK", "", segments);
        }

        public VideoTranscript(
                String videoId, String title, String author, String description,
                long lengthSeconds, String sourceLang, boolean hasNativeSpanishAudio,
                boolean isAsr, String fallbackAudioUrl, String fallbackAudioMime,
                String tlangEsUrl, String playabilityStatus, String playabilityReason,
                List<CaptionSegment> segments) {
            this.videoId = videoId;
            this.title = title;
            this.author = author;
            this.description = description;
            this.lengthSeconds = lengthSeconds;
            this.sourceLang = sourceLang;
            this.hasNativeSpanishAudio = hasNativeSpanishAudio;
            this.isAsr = isAsr;
            this.fallbackAudioUrl = fallbackAudioUrl;
            this.fallbackAudioMime = fallbackAudioMime;
            this.tlangEsUrl = tlangEsUrl;
            this.playabilityStatus = playabilityStatus != null ? playabilityStatus : "OK";
            this.playabilityReason = playabilityReason != null ? playabilityReason : "";
            this.segments = segments;
        }

        public String buildOpeningSample(long windowMs) {
            StringBuilder sb = new StringBuilder();
            for (CaptionSegment s : segments) {
                if (s.startMs > windowMs && sb.length() > 160) break;
                if (sb.length() > 0) sb.append(' ');
                sb.append(s.text);
                if (sb.length() >= 1400) break;
            }
            return sb.toString().trim();
        }
    }

    private TranscriptExtractor() {}

    public static VideoTranscript fetch(String videoId) throws Exception {
        if (videoId == null || videoId.isEmpty()) {
            throw new IllegalArgumentException("Missing videoId");
        }
        JSONObject client = new JSONObject()
                .put("clientName", "ANDROID")
                .put("clientVersion", CLIENT_VERSION)
                .put("hl", "es")
                .put("gl", "US")
                .put("androidSdkVersion", 34);
        JSONObject body = new JSONObject()
                .put("videoId", videoId)
                .put("context", new JSONObject().put("client", client));

        byte[] playerBytes = httpPostJson(INNERTUBE_PLAYER_URL, body.toString());
        JSONObject root = new JSONObject(new String(playerBytes, StandardCharsets.UTF_8));

        JSONObject ps = root.optJSONObject("playabilityStatus");
        String playStatus = ps != null ? ps.optString("status", "OK") : "OK";
        String playReason = ps != null ? ps.optString("reason", "") : "";
        if (playReason.length() > 140) playReason = playReason.substring(0, 140);

        JSONObject vd = root.optJSONObject("videoDetails");
        String title = vd != null ? vd.optString("title", "") : "";
        String author = vd != null ? vd.optString("author", "") : "";
        String desc = vd != null ? vd.optString("shortDescription", "") : "";
        if (desc.length() > 500) desc = desc.substring(0, 500);
        long lengthSec = vd != null ? vd.optLong("lengthSeconds", 0L) : 0L;

        // Check for existing Spanish audio track and capture lowest-bitrate adaptive audio URL for optional STT fallback
        boolean hasEsAudio = false;
        String fallbackAudioUrl = null;
        String fallbackAudioMime = null;
        int bestBitrate = Integer.MAX_VALUE;
        JSONObject streaming = root.optJSONObject("streamingData");
        if (streaming != null) {
            JSONArray formats = streaming.optJSONArray("adaptiveFormats");
            if (formats != null) {
                for (int i = 0; i < formats.length(); i++) {
                    JSONObject f = formats.optJSONObject(i);
                    if (f == null) continue;
                    String mime = f.optString("mimeType", "");
                    if (!mime.startsWith("audio/")) continue;
                    JSONObject at = f.optJSONObject("audioTrack");
                    if (at != null) {
                        String id = at.optString("id", "").toLowerCase(Locale.ROOT);
                        if (id.startsWith("es")) hasEsAudio = true;
                    }
                    String url = f.optString("url", "");
                    int br = f.optInt("bitrate", Integer.MAX_VALUE);
                    if (!url.isEmpty() && br < bestBitrate) {
                        bestBitrate = br;
                        fallbackAudioUrl = url;
                        int semi = mime.indexOf(';');
                        fallbackAudioMime = semi > 0 ? mime.substring(0, semi) : mime;
                    }
                }
            }
        }

        // Select best original caption track (prefer human non-ASR, prefer English over obscure tracks)
        JSONObject capRoot = root.optJSONObject("captions");
        JSONObject trackList = capRoot != null ? capRoot.optJSONObject("playerCaptionsTracklistRenderer") : null;
        JSONArray tracks = trackList != null ? trackList.optJSONArray("captionTracks") : null;

        JSONObject chosen = null;
        if (tracks != null && tracks.length() > 0) {
            int bestScore = Integer.MIN_VALUE;
            for (int i = 0; i < tracks.length(); i++) {
                JSONObject t = tracks.optJSONObject(i);
                if (t == null) continue;
                String baseUrl = t.optString("baseUrl", "");
                if (baseUrl.isEmpty()) continue;
                String lang = t.optString("languageCode", "").toLowerCase(Locale.ROOT);
                boolean isAsr = "asr".equalsIgnoreCase(t.optString("kind", ""));
                int score = isAsr ? 10 : 50;
                if (lang.startsWith("en")) score += 20;
                else if (lang.startsWith("es")) score -= 40;
                if (score > bestScore) {
                    bestScore = score;
                    chosen = t;
                }
            }
        }

        List<CaptionSegment> segments = new ArrayList<CaptionSegment>();
        String sourceLang = "en";
        boolean isAsr = false;
        String tlangEsUrl = null;
        if (chosen != null) {
            sourceLang = chosen.optString("languageCode", "en");
            isAsr = "asr".equalsIgnoreCase(chosen.optString("kind", ""));
            String url = chosen.optString("baseUrl", "");
            if (!url.isEmpty() && !sourceLang.toLowerCase(Locale.ROOT).startsWith("es")) {
                tlangEsUrl = url.contains("tlang=") ? null
                        : (url.contains("?") ? url + "&tlang=es" : url + "?tlang=es");
            }
            byte[] xmlBytes = httpGetBytes(url, 4 * 1024 * 1024);
            List<CaptionSegment> raw = parseTimedTextXml(xmlBytes);
            segments = mergeToSentences(raw);
        }

        return new VideoTranscript(
                videoId, title, author, desc, lengthSec, sourceLang,
                hasEsAudio, isAsr, fallbackAudioUrl, fallbackAudioMime,
                tlangEsUrl, playStatus, playReason, segments);
    }

    /**
     * Best-effort fetch of YouTube auto-translated Spanish captions (`&tlang=es`).
     * Returns empty list on HTTP 429 or any error so callers fall back cleanly.
     */
    public static List<CaptionSegment> fetchTlangEs(String tlangEsUrl) {
        if (tlangEsUrl == null || tlangEsUrl.isEmpty()) return new ArrayList<CaptionSegment>();
        try {
            byte[] xmlBytes = httpGetBytes(tlangEsUrl, 4 * 1024 * 1024);
            List<CaptionSegment> raw = parseTimedTextXml(xmlBytes);
            return mergeToSentences(raw);
        } catch (Throwable ignored) {
            return new ArrayList<CaptionSegment>();
        }
    }

    /**
     * Parses YouTube timedtext XML (`format="3"` `<p t="..." d="...">`).
     * Uses Android's XmlPullParser with entity/external processing disabled.
     */
    static List<CaptionSegment> parseTimedTextXml(byte[] xmlBytes) throws Exception {
        List<CaptionSegment> raw = new ArrayList<CaptionSegment>();
        if (xmlBytes == null || xmlBytes.length == 0) return raw;

        XmlPullParser parser = Xml.newPullParser();
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false);
        parser.setInput(new ByteArrayInputStream(xmlBytes), "UTF-8");

        int event = parser.getEventType();
        boolean inP = false;
        long startMs = 0L;
        long durMs = 0L;
        StringBuilder buf = new StringBuilder();

        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && "p".equals(parser.getName())) {
                String tAttr = parser.getAttributeValue(null, "t");
                String dAttr = parser.getAttributeValue(null, "d");
                if (tAttr != null) {
                    inP = true;
                    buf.setLength(0);
                    startMs = parseLongSafe(tAttr, 0L);
                    durMs = parseLongSafe(dAttr, 3000L);
                }
            } else if (event == XmlPullParser.TEXT && inP) {
                buf.append(parser.getText());
            } else if (event == XmlPullParser.END_TAG && "p".equals(parser.getName()) && inP) {
                inP = false;
                String txt = cleanCaptionText(buf.toString());
                if (!txt.isEmpty()) {
                    raw.add(new CaptionSegment(startMs, startMs + durMs, txt));
                }
            }
            event = parser.next();
        }
        return raw;
    }

    /**
     * Merges overlapping ASR caption lines into clean, natural sentence blocks.
     * Effective slot duration uses `next.startMs - current.startMs` so rolling windows never collide.
     */
    static List<CaptionSegment> mergeToSentences(List<CaptionSegment> raw) {
        List<CaptionSegment> out = new ArrayList<CaptionSegment>();
        if (raw == null || raw.isEmpty()) return out;

        long curStart = -1L;
        long curEnd = -1L;
        StringBuilder text = new StringBuilder();

        for (int i = 0; i < raw.size(); i++) {
            CaptionSegment seg = raw.get(i);
            long nextStart = (i + 1 < raw.size()) ? raw.get(i + 1).startMs : seg.endMs;
            long effectiveEnd = Math.max(seg.startMs + 500L,
                    (nextStart > seg.startMs) ? nextStart : seg.endMs);

            if (curStart < 0L) {
                curStart = seg.startMs;
            }
            if (text.length() > 0) text.append(' ');
            text.append(seg.text);
            curEnd = effectiveEnd;

            String joined = text.toString().trim();
            long elapsed = curEnd - curStart;
            boolean endsSentence = joined.endsWith(".") || joined.endsWith("?") || joined.endsWith("!");
            boolean softClause = (joined.endsWith(",") || joined.endsWith(";") || joined.endsWith(":"))
                    && elapsed >= 4500L;
            boolean tooLong = elapsed >= 8_000L || joined.length() >= 135;
            boolean isLast = (i == raw.size() - 1);

            if ((endsSentence && elapsed >= 2200L) || softClause || tooLong || isLast) {
                out.add(new CaptionSegment(curStart, Math.max(curStart + 1000L, curEnd), joined));
                curStart = -1L;
                curEnd = -1L;
                text.setLength(0);
            }
        }
        return out;
    }

    /**
     * Optional Deepgram Nova-3 STT fallback for videos without YouTube captions.
     * Transcribes up to maxBytes of the audio stream directly via `POST /v1/listen`.
     */
    public static List<CaptionSegment> transcribeWithDeepgramStt(
            String audioUrl, String audioMime, String deepgramApiKey) throws Exception {
        if (audioUrl == null || audioUrl.isEmpty() || deepgramApiKey == null || deepgramApiKey.trim().isEmpty()) {
            return new ArrayList<CaptionSegment>();
        }
        // Cap download at 8 MB to avoid runaway data/credits on very long videos
        byte[] audio = httpGetBytes(audioUrl, 8 * 1024 * 1024);
        if (audio.length < 1024) return new ArrayList<CaptionSegment>();

        String url = "https://api.deepgram.com/v1/listen?model=nova-3&detect_language=true"
                + "&smart_format=true&punctuate=true&utterances=true";
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setInstanceFollowRedirects(false);
        conn.setRequestMethod("POST");
        conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
        conn.setReadTimeout(30_000);
        conn.setDoOutput(true);
        conn.setRequestProperty("Authorization", "Token " + deepgramApiKey.trim());
        conn.setRequestProperty("Content-Type", (audioMime != null && !audioMime.isEmpty()) ? audioMime : "audio/mp4");
        try {
            try (OutputStream os = conn.getOutputStream()) {
                os.write(audio);
            }
            if (conn.getResponseCode() < 200 || conn.getResponseCode() >= 300) {
                return new ArrayList<CaptionSegment>();
            }
            byte[] resp = readStream(conn.getInputStream(), 4 * 1024 * 1024);
            JSONObject obj = new JSONObject(new String(resp, StandardCharsets.UTF_8));
            JSONObject results = obj.optJSONObject("results");
            JSONArray utts = results != null ? results.optJSONArray("utterances") : null;
            List<CaptionSegment> out = new ArrayList<CaptionSegment>();
            if (utts != null) {
                for (int i = 0; i < utts.length(); i++) {
                    JSONObject u = utts.optJSONObject(i);
                    if (u == null) continue;
                    String txt = cleanCaptionText(u.optString("transcript", ""));
                    if (txt.isEmpty()) continue;
                    long s = Math.round(u.optDouble("start", 0.0) * 1000.0);
                    long e = Math.round(u.optDouble("end", (s / 1000.0) + 2.0) * 1000.0);
                    out.add(new CaptionSegment(s, Math.max(s + 800L, e), txt));
                }
            }
            return out;
        } finally {
            conn.disconnect();
        }
    }

    static String cleanCaptionText(String raw) {
        if (raw == null) return "";
        return raw.replace('\n', ' ')
                .replaceAll(">>+\\s*", " ")
                .replaceAll("(?i)\\[(music|applause|laughter|música|aplausos|risas|cheering|silence)\\]", " ")
                .replaceAll("♪+", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private static long parseLongSafe(String s, long fallback) {
        if (s == null || s.isEmpty()) return fallback;
        try { return Long.parseLong(s.trim()); } catch (NumberFormatException ignored) { return fallback; }
    }

    private static byte[] httpPostJson(String urlStr, String jsonBody) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        conn.setInstanceFollowRedirects(false);
        conn.setRequestMethod("POST");
        conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
        conn.setReadTimeout(READ_TIMEOUT_MS);
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
        conn.setRequestProperty("User-Agent", USER_AGENT);
        try {
            try (OutputStream os = conn.getOutputStream()) {
                os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
            }
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                throw new IllegalStateException("Innertube HTTP " + code);
            }
            return readStream(conn.getInputStream(), 4 * 1024 * 1024);
        } finally {
            conn.disconnect();
        }
    }

    private static byte[] httpGetBytes(String urlStr, int maxBytes) throws Exception {
        String current = urlStr;
        for (int hop = 0; hop < 4; hop++) {
            URL u = new URL(current);
            if (!"https".equalsIgnoreCase(u.getProtocol())) {
                throw new SecurityException("Blocked non-HTTPS URL");
            }
            HttpURLConnection conn = (HttpURLConnection) u.openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setRequestProperty("User-Agent", USER_AGENT);
            try {
                int code = conn.getResponseCode();
                if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                    String loc = conn.getHeaderField("Location");
                    if (loc == null || loc.isEmpty()) {
                        throw new IllegalStateException("HTTP " + code + " without Location");
                    }
                    current = new URL(u, loc).toString();
                    continue;
                }
                if (code < 200 || code >= 300) {
                    throw new IllegalStateException("HTTP " + code);
                }
                return readStream(conn.getInputStream(), maxBytes);
            } finally {
                conn.disconnect();
            }
        }
        throw new IllegalStateException("Too many redirects");
    }

    private static byte[] readStream(InputStream is, int maxBytes) throws Exception {
        if (is == null) return new byte[0];
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int total = 0;
        int r;
        try (InputStream in = is) {
            while ((r = in.read(buf)) != -1) {
                total += r;
                if (total > maxBytes) break;
                out.write(buf, 0, r);
            }
        }
        return out.toByteArray();
    }
}