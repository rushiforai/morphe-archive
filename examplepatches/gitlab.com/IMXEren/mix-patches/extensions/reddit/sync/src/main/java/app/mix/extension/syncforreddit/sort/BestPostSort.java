/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.syncforreddit.sort;

import android.util.Pair;

import java.util.Locale;

public final class BestPostSort {
    private static final Pair<String, String> HOT = Pair.create("Hot", null);

    private BestPostSort() {
    }

    public static boolean supports(String route) {
        if (route == null || route.isEmpty() || route.indexOf('#') >= 0 || route.indexOf('/') >= 0) return false;
        String name = route.toLowerCase(Locale.ROOT);
        return !name.startsWith("multi_") && !"friends".equals(name) && !"list__watching".equals(name);
    }

    public static Pair<String, String> forFeed(String route, Pair<String, String> sort) {
        return "Best".equals(sort.first) && !supports(route) ? HOT : sort;
    }
}
