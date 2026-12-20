/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavinhoque33, 2026-12-19.
 */
package app.morphe.extension.youtube.patches.feed;

import androidx.annotation.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Chooses the version of a template that the converted elements get. The server sends several versions of the
 * Classic template at once, and only the ones of the feeds have the inline player wired to the video, such as
 * the Subscriptions; the related videos of the watch page have a version without it, so a card converted to it
 * never plays in the feed. A version is taken from an element only if the element carries inline commands,
 * and the versions that elements without them were seen with are left out when the cache of the app is read.
 */
final class ClassicTemplateChoice {
    /**
     * Elements of a version without inline commands to see before the version counts as not wired,
     * as single videos of a wired version, such as the ones that cannot play a preview, have none.
     */
    private static final int PLAIN_ELEMENTS_TO_COUNT = 3;

    private final Set<String> wired = new HashSet<>();
    private final Map<String, Integer> plainElements = new HashMap<>();

    /**
     * Records an element of the version.
     */
    synchronized void observe(String uri, boolean elementWired) {
        if (elementWired) {
            wired.add(uri);
            plainElements.remove(uri);
        } else if (!wired.contains(uri)) {
            plainElements.merge(uri, 1, Integer::sum);
        }
    }

    /**
     * @return Whether an element of the version can set the version in use.
     * A version without inline commands never replaces one that is not known to lack them,
     * such as the version of the cache, and only follows the versions that are known to lack them.
     */
    synchronized boolean accepts(@Nullable String current, String candidate, boolean candidateWired) {
        return current == null || candidateWired || candidate.equals(current) || isPlain(current);
    }

    /**
     * @param cached The cached versions of the template, from the oldest to the newest.
     * @return The newest version with inline commands, or else the newest that is not known to lack them,
     * or else the newest. Null if none is cached.
     */
    @Nullable
    synchronized String chooseCached(List<String> cached) {
        String newestUnknown = null;
        for (int i = cached.size() - 1; i >= 0; i--) {
            String uri = cached.get(i);
            if (wired.contains(uri)) {
                return uri;
            }
            if (newestUnknown == null && !isPlain(uri)) {
                newestUnknown = uri;
            }
        }

        return newestUnknown != null ? newestUnknown : cached.isEmpty() ? null : cached.get(cached.size() - 1);
    }

    synchronized boolean isWired(String uri) {
        return wired.contains(uri);
    }

    private boolean isPlain(String uri) {
        Integer count = plainElements.get(uri);
        return count != null && count >= PLAIN_ELEMENTS_TO_COUNT;
    }
}
