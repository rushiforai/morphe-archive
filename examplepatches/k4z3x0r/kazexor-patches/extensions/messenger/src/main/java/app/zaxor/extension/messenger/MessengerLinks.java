// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.extension.messenger;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import java.net.URI;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** Opens web links in the default browser, without the redirect wrapper and tracking parameters. */
public final class MessengerLinks {
    static final String KEY = "extlinks";
    private static final List<String> TRACKERS = Arrays.asList("fbclid", "gclid", "igshid", "mibextid", "__tn__", "__cft__");
    private static final List<String> IN_APP = Arrays.asList("facebook.com", "fb.com", "fb.me", "fb.watch", "messenger.com", "m.me");

    private MessengerLinks() {}

    /** True when the link was handed to a browser, so the app must not open it itself. */
    public static boolean openExternally(Context context, Uri uri) {
        if (context == null || uri == null || !MessengerSettings.on(KEY)) return false;
        String target = external(uri.toString());
        if (target == null) return false;
        try {
            context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(target))
                    .addCategory(Intent.CATEGORY_BROWSABLE)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            return true;
        } catch (RuntimeException noBrowser) {
            return false;
        }
    }

    /** The cleaned web address to open outside, or null when the app should keep the link. */
    static String external(String link) {
        try {
            URI uri = URI.create(link);
            String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
            if (("l.facebook.com".equals(host) || "l.messenger.com".equals(host) || "lm.facebook.com".equals(host))
                    && uri.getRawQuery() != null) {
                for (String pair : uri.getRawQuery().split("&")) {
                    if (pair.startsWith("u=")) {
                        uri = URI.create(URLDecoder.decode(pair.substring(2), "UTF-8"));
                        host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
                        break;
                    }
                }
            }
            String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
            if (host.isEmpty() || !(scheme.equals("http") || scheme.equals("https"))) return null;
            for (String own : IN_APP) {
                if (host.equals(own) || host.endsWith("." + own)) return null;
            }
            return clean(uri.toString());
        } catch (Exception malformed) {
            return null;
        }
    }

    private static String clean(String link) {
        int hash = link.indexOf('#');
        String fragment = hash < 0 ? "" : link.substring(hash);
        String head = hash < 0 ? link : link.substring(0, hash);
        int question = head.indexOf('?');
        if (question < 0) return link;
        List<String> kept = new ArrayList<>();
        for (String pair : head.substring(question + 1).split("&")) {
            int equals = pair.indexOf('=');
            String name = (equals < 0 ? pair : pair.substring(0, equals)).toLowerCase(Locale.ROOT);
            if (!name.startsWith("utm_") && !TRACKERS.contains(name) && !pair.isEmpty()) kept.add(pair);
        }
        return head.substring(0, question) + (kept.isEmpty() ? "" : "?" + String.join("&", kept)) + fragment;
    }
}
