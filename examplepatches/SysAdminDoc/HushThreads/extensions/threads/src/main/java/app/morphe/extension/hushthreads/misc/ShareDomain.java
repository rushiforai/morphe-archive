/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * After the custom share domain in Hushfeed's ShareUrlSanitizer
 * (https://github.com/SysAdminDoc/hushfeed, GPL-3.0).
 */
package app.morphe.extension.hushthreads.misc;

import java.net.IDN;
import java.util.Locale;
import java.util.regex.Pattern;

import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.StringSetting;

/**
 * The website post links open on when you copy or share them, for people who send others to a site
 * that shows Threads posts without the app. Empty, the default, keeps Threads' own address, and
 * HushThreads names no site of its own.
 *
 * <p>Only the host changes. The path stays the post's own, so putting threads.com back in the link
 * gives the original, and a link that isn't a post's own link on Threads stays as it came. Nothing
 * here goes online.
 */
public final class ShareDomain {
    private ShareDomain() {
    }

    /**
     * The website's host, or empty for Threads' own. It isn't a switch, and {@link
     * app.morphe.extension.hushthreads.settings.Settings} holds only switches, so it's kept here
     * the way a save's choices are. Read for each link, so a change needs no restart.
     */
    public static final StringSetting DOMAIN = new StringSetting("hushthreads_share_domain", "", false);

    /** A post's own path: its author, then its code, with or without the closing slash. */
    private static final Pattern POST_PATH = Pattern.compile("/@[A-Za-z0-9._]{1,30}/post/[A-Za-z0-9_-]{1,64}/?");

    /** One label of a host: letters, digits and inner hyphens, at most 63. */
    private static final Pattern LABEL = Pattern.compile("[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?");

    private static final int MAX_HOST = 253;

    /**
     * The host in what was typed, or empty when there isn't one. A pasted address is fine: its
     * scheme and everything after the host go. A name in another script comes back the way DNS
     * writes it. A user, a port, an IP address or a name with no dot isn't a website's host.
     */
    public static String clean(String typed) {
        if (typed == null) return "";
        String host = typed.trim();
        int scheme = host.indexOf("://");
        if (scheme >= 0) host = host.substring(scheme + 3);
        for (int at = 0; at < host.length(); at++) {
            char next = host.charAt(at);
            if (next == '/' || next == '?' || next == '#') {
                host = host.substring(0, at);
                break;
            }
        }
        try {
            host = IDN.toASCII(host).toLowerCase(Locale.ROOT);
        } catch (IllegalArgumentException notAName) {
            return "";
        }
        if (host.length() > MAX_HOST) return "";
        String[] labels = host.split("\\.", -1);
        if (labels.length < 2) return "";
        for (String label : labels) {
            if (!LABEL.matcher(label).matches()) return "";
        }
        // No top level domain is a number, so this is an IP address or part of one.
        for (char digit : labels[labels.length - 1].toCharArray()) {
            if (digit < '0' || digit > '9') return host;
        }
        return "";
    }

    /** Whether [host] is one of Threads' own, which is the same as naming no website. */
    public static boolean isThreads(String host) {
        return LinkCleaner.THREADS_HOSTS.contains(host);
    }

    /**
     * [link] on the website you named, without tracking keys, or [link] itself when you named none
     * or it isn't a post's own link on Threads. Never throws.
     */
    static String moved(String link) {
        try {
            String site = clean(DOMAIN.get());
            if (site.isEmpty() || isThreads(site)) return link;
            // The keys go by host, so they come off while the link is still on Threads' own.
            String own = LinkCleaner.clean(link);
            String moved = swap(own, site);
            if (moved == null || moved.equals(own)) return link;
            HookStatus.counted(FamilyNames.SANITIZE_SHARING_LINKS, "links moved to your website");
            return moved;
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.SANITIZE_SHARING_LINKS, "website read", t);
            return link;
        }
    }

    /** [link] with [site] in place of Threads' host, or [link] itself when it isn't a post's own link there. */
    static String swap(String link, String site) {
        int path = LinkCleaner.threadsPath(link);
        if (path < 0 || !POST_PATH.matcher(link.substring(path, LinkCleaner.pathEnd(link, path))).matches()) return link;
        return link.substring(0, link.indexOf(':') + 3) + site + link.substring(path);
    }
}
