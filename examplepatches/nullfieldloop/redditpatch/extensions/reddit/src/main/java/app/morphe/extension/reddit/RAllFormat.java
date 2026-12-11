/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import java.util.Locale;

/** Pure formatting/URL helpers for the r/all screen (no Android types, unit-testable). */
public final class RAllFormat {
    private RAllFormat() {}

    /** Reddit-style compact counts: 999, 1K, 1.2K, 37K, 1.2M. */
    public static String formatCount(long n) {
        if (n < 0) return "-" + formatCount(-n);
        if (n < 1000) return String.valueOf(n);
        if (n < 1_000_000) return compact(n / 1000.0, "K");
        return compact(n / 1_000_000.0, "M");
    }

    private static String compact(double v, String suffix) {
        if (v >= 100 || Math.abs(v - Math.floor(v)) < 0.05) {
            return ((long) Math.floor(v)) + suffix;
        }
        String s = String.format(Locale.US, "%.1f", Math.floor(v * 10) / 10.0);
        if (s.endsWith(".0")) s = s.substring(0, s.length() - 2);
        return s + suffix;
    }

    /** Reddit-style relative age: now, 5m, 3h, 2d, 4mo, 1y. */
    public static String timeAgo(long createdUtcSec, long nowSec) {
        long d = Math.max(0, nowSec - createdUtcSec);
        if (d < 60) return "now";
        if (d < 3600) return (d / 60) + "m";
        if (d < 86400) return (d / 3600) + "h";
        if (d < 86400L * 30) return (d / 86400) + "d";
        if (d < 86400L * 365) return (d / (86400L * 30)) + "mo";
        return (d / (86400L * 365)) + "y";
    }

    public static String buildFeedUrl(String baseUrl, String sort, String time, String after) {
        return buildListingUrl(baseUrl, "/r/all", sort, time, after);
    }

    /** Listing URL for any path such as {@code /r/all} or {@code /r/pics}. */
    public static String buildListingUrl(String baseUrl, String path, String sort, String time, String after) {
        StringBuilder sb = new StringBuilder();
        String p = path.endsWith("/") ? path.substring(0, path.length() - 1) : path;
        if (p.startsWith("/user/")) {
            // User listings take the sort as a parameter and have no "rising".
            String s = "new".equals(sort) || "top".equals(sort) || "controversial".equals(sort) ? sort : "hot";
            sb.append(baseUrl).append(p).append(".json?raw_json=1&limit=25&sr_detail=1&sort=").append(s);
            if (time != null && !time.isEmpty() && ("top".equals(s) || "controversial".equals(s))) {
                sb.append("&t=").append(time);
            }
            if (after != null && !after.isEmpty()) sb.append("&after=").append(after);
            return sb.toString();
        }
        sb.append(baseUrl).append(p).append("/").append(sort).append(".json?raw_json=1&limit=25&sr_detail=1");
        if (time != null && !time.isEmpty() && ("top".equals(sort) || "controversial".equals(sort))) {
            sb.append("&t=").append(time);
        }
        if (after != null && !after.isEmpty()) {
            sb.append("&after=").append(after);
        }
        return sb.toString();
    }

    /** Human label for a sort + time range, e.g. "Top · This Week". */
    public static String sortLabel(String sort, String time) {
        String base = sort.isEmpty() ? sort : sort.substring(0, 1).toUpperCase(Locale.US) + sort.substring(1);
        if (!"top".equals(sort) && !"controversial".equals(sort)) return base;
        return base + " · " + timeLabel(time);
    }

    public static String timeLabel(String time) {
        if (time == null) return "Today";
        switch (time) {
            case "hour": return "Now";
            case "day": return "Today";
            case "week": return "This Week";
            case "month": return "This Month";
            case "year": return "This Year";
            case "all": return "All Time";
            default: return time;
        }
    }

    /** Strips Reddit's query string escaping leftovers from icon URLs. */
    public static String cleanUrl(String url) {
        if (url == null) return null;
        String u = url.trim().replace("&amp;", "&");
        if (u.isEmpty() || !u.startsWith("http")) return null;
        return u;
    }

    /** Comments URL for a post permalink such as {@code /r/pics/comments/abc/title/}. */
    public static String buildCommentsUrl(String baseUrl, String permalink, String sort) {
        String p = permalink.startsWith("http") ? permalink.replaceFirst("^https?://[^/]+", "") : permalink;
        if (p.endsWith("/")) p = p.substring(0, p.length() - 1);
        return baseUrl + p + ".json?raw_json=1&limit=200&depth=10&sort=" + (sort == null ? "confidence" : sort);
    }

    /** Display title for a listing path: "/r/all" -> "r/all". */
    public static String pathTitle(String path) {
        if (path == null || path.isEmpty()) return "r/all";
        String p = path.startsWith("/") ? path.substring(1) : path;
        p = p.endsWith("/") ? p.substring(0, p.length() - 1) : p;
        if (p.startsWith("user/")) {
            String rest = p.substring(5);
            int slash = rest.indexOf('/');
            return "u/" + (slash >= 0 ? rest.substring(0, slash) : rest);
        }
        return p;
    }
}
