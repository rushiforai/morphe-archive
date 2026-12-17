/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.spotify;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.net.ssl.HttpsURLConnection;
import org.json.JSONArray;
import org.json.JSONObject;

final class PodcastSegments {
    static final String CAT_SPONSOR = "sponsor";
    static final String CAT_SELFPROMO = "selfpromo";
    static final String CAT_INTRO = "intro";
    static final String CAT_OUTRO = "outro";
    static final String CAT_INTERACTION = "interaction";

    static final List<String> SUPPORTED_CATEGORIES = Collections.unmodifiableList(Arrays.asList(
            CAT_SPONSOR, CAT_SELFPROMO, CAT_INTRO, CAT_OUTRO, CAT_INTERACTION
    ));
    static final Set<String> DEFAULT_CATEGORIES = Collections.singleton(CAT_SPONSOR);

    private static final Pattern EPISODE = Pattern.compile(
            "^(?:spotify:episode:|https://open[.]spotify[.]com/episode/)([a-zA-Z0-9]{22})(?:[?][^#]*)?$");

    static final class Segment {
        final long startMs;
        final long endMs;
        final String category;

        Segment(long startMs, long endMs, String category) {
            this.startMs = startMs;
            this.endMs = endMs;
            this.category = category != null ? category : CAT_SPONSOR;
        }
    }

    private PodcastSegments() {}

    static Set<String> sanitizeCategoriesCsv(String csv) {
        if (csv == null || csv.trim().isEmpty()) {
            return new LinkedHashSet<>(DEFAULT_CATEGORIES);
        }
        Set<String> out = new LinkedHashSet<>();
        for (String token : csv.split(",")) {
            String c = token.trim().toLowerCase(Locale.US);
            if (SUPPORTED_CATEGORIES.contains(c)) {
                out.add(c);
            }
        }
        if (out.isEmpty()) {
            out.add(CAT_SPONSOR);
        }
        return Collections.unmodifiableSet(out);
    }

    static Set<String> normalizeCategorySet(Set<String> categories) {
        if (categories == null || categories.isEmpty()) {
            return new LinkedHashSet<>(DEFAULT_CATEGORIES);
        }
        Set<String> out = new LinkedHashSet<>();
        for (String raw : categories) {
            if (raw == null) continue;
            String c = raw.trim().toLowerCase(Locale.US);
            if (SUPPORTED_CATEGORIES.contains(c)) {
                out.add(c);
            }
        }
        if (out.isEmpty()) {
            out.add(CAT_SPONSOR);
        }
        return Collections.unmodifiableSet(out);
    }

    static String episode(String raw) {
        if (raw == null) return null;
        Matcher m = EPISODE.matcher(raw);
        return m.matches() ? m.group(1) : null;
    }

    static String prefix(String id) throws Exception {
        byte[] h = MessageDigest.getInstance("SHA-256").digest(id.getBytes(StandardCharsets.UTF_8));
        return String.format(Locale.US, "%02x%02x", h[0] & 255, h[1] & 255);
    }

    private static BigDecimal milliseconds(double seconds) {
        if (!Double.isFinite(seconds) || seconds < 0 || seconds > Long.MAX_VALUE / 1000L) return null;
        return BigDecimal.valueOf(seconds).movePointRight(3);
    }

    static List<long[]> parse(String response, String id, long length) throws Exception {
        List<Segment> segs = parseSegments(response, id, length, DEFAULT_CATEGORIES);
        List<long[]> out = new ArrayList<>(segs.size());
        for (Segment s : segs) {
            out.add(new long[]{s.startMs, s.endMs});
        }
        return out;
    }

    static List<Segment> parseSegments(String response, String id, long length, Set<String> allowedCategories) throws Exception {
        List<Segment> out = new ArrayList<>();
        if (length <= 0 || response == null || response.isEmpty()) return out;
        Set<String> allowed = normalizeCategorySet(allowedCategories);
        BigDecimal duration = BigDecimal.valueOf(length);
        JSONArray rows = new JSONArray(response);
        for (int i = 0; i < rows.length(); i++) {
            JSONObject row = rows.optJSONObject(i);
            if (row == null || !id.equals(row.optString("videoID"))) continue;
            JSONArray parts = row.optJSONArray("segments");
            if (parts == null) continue;
            for (int n = 0; n < parts.length() && out.size() < 100; n++) {
                JSONObject part = parts.optJSONObject(n);
                if (part == null) continue;
                String cat = part.optString("category", "").toLowerCase(Locale.US);
                if (!allowed.contains(cat) || !"skip".equals(part.optString("actionType"))) continue;
                BigDecimal reported = milliseconds(part.optDouble("videoDuration", -1));
                if (reported == null || reported.signum() <= 0
                        || reported.subtract(duration).abs().compareTo(BigDecimal.valueOf(2000)) > 0) continue;
                JSONArray span = part.optJSONArray("segment");
                if (span == null || span.length() != 2) continue;
                BigDecimal start = milliseconds(span.optDouble(0, -1));
                BigDecimal end = milliseconds(span.optDouble(1, -1));
                if (start == null || end == null || end.compareTo(start) <= 0 || end.compareTo(duration) > 0
                        || end.subtract(start).compareTo(BigDecimal.valueOf(600000)) > 0) continue;
                long from = start.setScale(0, RoundingMode.HALF_UP).longValueExact();
                long to = end.setScale(0, RoundingMode.HALF_UP).longValueExact();
                if (from < to) out.add(new Segment(from, to, cat));
            }
        }
        return out;
    }

    static long target(List<long[]> spans, long position, long previous) {
        long end = -1;
        for (long[] span : spans) {
            if (position >= span[0] && position < span[1]) end = Math.max(end, span[1]);
        }
        return end == previous ? -1 : end;
    }

    static Segment targetSegment(List<Segment> segments, long position, long previousEnd, Set<Long> bypassedEnds) {
        Segment best = null;
        for (Segment seg : segments) {
            if (position >= seg.startMs && position < seg.endMs) {
                if (bypassedEnds != null && bypassedEnds.contains(seg.endMs)) continue;
                if (best == null || seg.endMs > best.endMs) {
                    best = seg;
                }
            }
        }
        if (best == null || best.endMs == previousEnd) return null;
        return best;
    }

    static String buildQueryParams(Set<String> categories) {
        Set<String> clean = normalizeCategorySet(categories);
        StringBuilder sb = new StringBuilder("?service=Spotify&actionType=skip");
        for (String cat : clean) {
            sb.append("&category=").append(cat);
        }
        return sb.toString();
    }

    static String lookup(String id) throws Exception {
        return lookup(id, DEFAULT_CATEGORIES);
    }

    static String lookup(String id, Set<String> categories) throws Exception {
        URL url = new URL("https://sponsor.ajay.app/api/skipSegments/" + prefix(id)
                + buildQueryParams(categories));
        HttpsURLConnection http = (HttpsURLConnection) url.openConnection();
        try {
            http.setInstanceFollowRedirects(false);
            http.setConnectTimeout(4000);
            http.setReadTimeout(5000);
            http.setUseCaches(false);
            http.setRequestProperty("User-Agent", "KazeXor-Podcast/2");
            int status = http.getResponseCode();
            if (status == 404) return "[]";
            if (status != 200) throw new IOException("SponsorBlock unavailable");
            try (InputStream input = http.getInputStream();
                 ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
                byte[] block = new byte[4096];
                int count;
                while ((count = input.read(block)) != -1) {
                    if (bytes.size() + count > 262144) throw new IOException("Response too large");
                    bytes.write(block, 0, count);
                }
                return bytes.toString("UTF-8");
            }
        } finally {
            http.disconnect();
        }
    }
}
