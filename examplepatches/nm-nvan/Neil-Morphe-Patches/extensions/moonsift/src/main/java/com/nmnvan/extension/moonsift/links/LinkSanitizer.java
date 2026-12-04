package com.nmnvan.extension.moonsift.links;

import java.net.URLDecoder;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Turns a tracked outgoing link into the plain store link: unwraps affiliate redirectors
 * (Skimlinks, VigLink, digidip, ...) and strips tracking parameters.
 * <p>
 * Pure Java (no Android classes) so it can be tested on a desktop JVM. Never throws: if anything
 * goes wrong the input is returned unchanged.
 */
public final class LinkSanitizer {

    private static final int MAX_UNWRAP_DEPTH = 5;

    /** Query parameters that carry the real destination of a redirector link, in order of preference. */
    private static final String[] TARGET_PARAMS = {"url", "u", "murl", "ued", "urllink", "dest", "destination"};

    private static final Set<String> TRACKING_PARAMS = new HashSet<>(Arrays.asList(
            // Click ids.
            "gclid", "gclsrc", "dclid", "gbraid", "wbraid", "fbclid", "msclkid", "twclid", "ttclid", "yclid",
            "li_fat_id", "igshid", "epik", "mc_cid", "mc_eid", "_ga", "_gl", "clickid",
            // Affiliate networks.
            "irclickid", "irgwc", "cjevent", "cjdata", "ranmid", "raneaid", "ransiteid", "sscid", "awc",
            "xcust", "sref", "sid_skim", "affid", "afsrc"));

    private static final Set<String> AMAZON_PARAMS = new HashSet<>(Arrays.asList(
            "tag", "linkcode", "ascsubtag", "ref_", "ref", "creative", "creativeasin", "camp", "linkid",
            "hvadid", "hvpos", "hvnetw", "hvrand", "hvpone", "hvptwo", "hvqmt", "hvdev", "hvdvcmdl",
            "hvlocint", "hvlocphy", "hvtargid", "content-id", "dib", "dib_tag", "crid", "sprefix",
            "qid", "sr"));

    private LinkSanitizer() {
    }

    /**
     * @return the cleaned link, or {@code url} itself if it isn't an http(s) link or can't be parsed.
     */
    public static String sanitize(String url) {
        if (url == null) return null;
        try {
            return clean(url, 0);
        } catch (Throwable ex) {
            return url;
        }
    }

    private static String clean(String url, int depth) throws Exception {
        String lower = url.toLowerCase(Locale.ROOT);
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) return url;

        String fragment = "";
        String rest = url;
        int hash = rest.indexOf('#');
        if (hash >= 0) {
            fragment = rest.substring(hash);
            rest = rest.substring(0, hash);
        }
        String query = "";
        int question = rest.indexOf('?');
        if (question >= 0) {
            query = rest.substring(question + 1);
            rest = rest.substring(0, question);
        }

        int hostStart = rest.indexOf("://") + 3;
        int hostEnd = hostStart;
        while (hostEnd < rest.length() && "/:@".indexOf(rest.charAt(hostEnd)) < 0) hostEnd++;
        String host = rest.substring(hostStart, hostEnd).toLowerCase(Locale.ROOT);
        String path = rest.substring(hostEnd);

        // Moonsift's own links carry the login token; leave them alone.
        if (host.equals("moonsift.com") || host.endsWith(".moonsift.com")) return url;

        if (depth < MAX_UNWRAP_DEPTH && isRedirector(host, path)) {
            String target = findTarget(query);
            if (target != null) return clean(target, depth + 1);
        }

        boolean amazon = host.contains("amazon.");
        StringBuilder kept = new StringBuilder();
        if (!query.isEmpty()) {
            for (String segment : query.split("&")) {
                if (segment.isEmpty()) continue;
                int eq = segment.indexOf('=');
                String name = (eq < 0 ? segment : segment.substring(0, eq)).toLowerCase(Locale.ROOT);
                if (isTrackingParam(name, amazon)) continue;
                if (kept.length() > 0) kept.append('&');
                kept.append(segment);
            }
        }
        return rest + (kept.length() > 0 ? "?" + kept : "") + fragment;
    }

    private static boolean isTrackingParam(String name, boolean amazon) {
        if (name.startsWith("utm_") || TRACKING_PARAMS.contains(name)) return true;
        if (!amazon) return false;
        return AMAZON_PARAMS.contains(name) || name.startsWith("pd_rd_") || name.startsWith("pf_rd_")
                || name.startsWith("ref_");
    }

    private static boolean isRedirector(String host, String path) {
        switch (host) {
            case "go.skimresources.com":
            case "go.redirectingat.com":
            case "redirect.viglink.com":
            case "api.viglink.com":
            case "redirect.sovrn.com":
            case "click.linksynergy.com":
            case "www.awin1.com":
            case "awin1.com":
            case "l.facebook.com":
            case "lm.facebook.com":
            case "l.instagram.com":
            case "out.reddit.com":
                return true;
            case "www.shareasale.com":
            case "shareasale.com":
                return path.startsWith("/r.cfm");
            default:
                return host.endsWith(".digidip.net") && path.startsWith("/visit");
        }
    }

    /** @return the decoded destination in a redirector's query, or null if there is none. */
    private static String findTarget(String query) throws Exception {
        for (String wanted : TARGET_PARAMS) {
            for (String segment : query.split("&")) {
                int eq = segment.indexOf('=');
                if (eq <= 0 || !segment.substring(0, eq).equalsIgnoreCase(wanted)) continue;
                String value = URLDecoder.decode(segment.substring(eq + 1), "UTF-8");
                String lower = value.toLowerCase(Locale.ROOT);
                if (lower.startsWith("http://") || lower.startsWith("https://")) return value;
            }
        }
        return null;
    }
}
