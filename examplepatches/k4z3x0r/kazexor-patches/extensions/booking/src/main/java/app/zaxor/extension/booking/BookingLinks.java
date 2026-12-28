// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.extension.booking;

import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.util.Locale;
import java.util.regex.Pattern;

/** Pure transformations for Booking share text and links. */
final class BookingLinks {
    private static final Pattern ATTRACTION = Pattern.compile("/attractions/[^/]+/[^/]+\\.html");
    private static final Pattern ROOM = Pattern.compile("room[1-9][0-9]*");
    private static final int MAX_INPUT = 32768;
    private BookingLinks() {}

    private static boolean supported(URI uri) {
        String host = uri.getHost();
        if (host == null || !"https".equalsIgnoreCase(uri.getScheme()) || uri.getRawUserInfo() != null
                || (uri.getPort() != -1 && uri.getPort() != 443) || uri.getRawAuthority().endsWith(":")) return false;
        host = host.toLowerCase(Locale.ROOT);
        return host.equals("booking.com") || host.endsWith(".booking.com");
    }

    static String property(String raw, boolean enabled) {
        return filter(raw, enabled, false);
    }

    static String attraction(String raw, boolean enabled) {
        return filter(raw, enabled, true);
    }

    private static String filter(String raw, boolean enabled, boolean attraction) {
        if (!enabled || raw == null || raw.length() > MAX_INPUT) return raw;
        try {
            URI uri = new URI(raw);
            if (!supported(uri)) return raw;
            String path = uri.getRawPath();
            if (path == null || path.endsWith("/hotel/") || !path.equals(uri.normalize().getRawPath())) return raw;
            if (attraction) {
                if (!"www.booking.com".equalsIgnoreCase(uri.getHost()) || !ATTRACTION.matcher(path).matches()) return raw;
            } else if (!path.startsWith("/hotel/") && !path.startsWith("/app_link/hotel/")) return raw;
            String query = uri.getRawQuery();
            if (query == null) return raw;
            StringBuilder kept = new StringBuilder();
            boolean changed = false, hasKept = false;
            for (String part : query.split("&", -1)) {
                int cut = part.indexOf('=');
                String key = URLDecoder.decode(cut < 0 ? part : part.substring(0, cut), "UTF-8").toLowerCase(Locale.ROOT);
                if (attraction ? key.equals("date") || key.equals("timeslot") : stayKey(key)) {
                    changed = true;
                    continue;
                }
                if (hasKept) kept.append('&');
                hasKept = true;
                kept.append(part);
            }
            if (!changed) return raw;
            int fragment = raw.indexOf('#');
            return raw.substring(0, raw.indexOf('?')) + (hasKept ? "?" + kept : "")
                    + (fragment < 0 ? "" : raw.substring(fragment));
        } catch (URISyntaxException | IllegalArgumentException | UnsupportedEncodingException malformed) {
            return raw;
        }
    }

    private static boolean stayKey(String key) {
        switch (key) {
            case "checkin": case "checkout": case "group_adults": case "group_children":
            case "req_adults": case "req_children": case "age": case "req_age": case "no_rooms":
                return true;
            default: return ROOM.matcher(key).matches();
        }
    }

    static String flight(String text, boolean enabled) {
        if (!enabled || text == null || text.length() > MAX_INPUT) return text;
        int start = text.length();
        while (start > 0 && !Character.isWhitespace(text.charAt(start - 1))
                && !Character.isSpaceChar(text.charAt(start - 1))) start--;
        if (start == 0 || start == text.length()) return text;
        String url = text.substring(start);
        try {
            return supported(new URI(url)) ? url : text;
        } catch (URISyntaxException | IllegalArgumentException malformed) {
            return text;
        }
    }
}
